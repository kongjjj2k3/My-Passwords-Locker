package com.kongjjj.mypasswordslocker.data

import android.content.Context
import android.util.Base64
import com.kongjjj.mypasswordslocker.model.CategoryItem
import com.kongjjj.mypasswordslocker.model.VaultItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStream
import java.io.OutputStream
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

class BackupManager(private val context: Context) {

    private val db = AppDatabase.getDatabase(context)
    private val passwordRepository = PasswordRepository(db.passwordDao())
    private val categoryRepository = CategoryRepository(db.categoryDao())

    data class ImportResult(
        val success: Boolean,
        val categoriesImported: Int = 0,
        val entriesImported: Int = 0,
        val errorMessage: String = ""
    )

    private object BackupCrypto {
        private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"
        private const val PBKDF2_ITERATIONS = 10000
        private const val KEY_SIZE = 256
        private const val GCM_TAG_LENGTH = 128

        private fun deriveKey(password: String, salt: ByteArray): SecretKey {
            val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_SIZE)
            val factory = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM)
            val keyBytes = factory.generateSecret(spec).encoded
            return SecretKeySpec(keyBytes, "AES")
        }

        fun encryptPayload(plainTextJson: String, password: String): JSONObject {
            val random = SecureRandom()
            val salt = ByteArray(16)
            random.nextBytes(salt)

            val iv = ByteArray(12)
            random.nextBytes(iv)

            val secretKey = deriveKey(password, salt)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_LENGTH, iv))

            val cipherBytes = cipher.doFinal(plainTextJson.toByteArray(Charsets.UTF_8))

            return JSONObject().apply {
                put("app", "MyPasswordLocker")
                put("version", 2)
                put("salt", Base64.encodeToString(salt, Base64.NO_WRAP))
                put("iv", Base64.encodeToString(iv, Base64.NO_WRAP))
                put("payload", Base64.encodeToString(cipherBytes, Base64.NO_WRAP))
            }
        }

        fun decryptPayload(backupJson: JSONObject, password: String): String {
            val salt = Base64.decode(backupJson.getString("salt"), Base64.NO_WRAP)
            val iv = Base64.decode(backupJson.getString("iv"), Base64.NO_WRAP)
            val cipherBytes = Base64.decode(backupJson.getString("payload"), Base64.NO_WRAP)

            val secretKey = deriveKey(password, salt)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_LENGTH, iv))

            val plainBytes = cipher.doFinal(cipherBytes)
            return String(plainBytes, Charsets.UTF_8)
        }
    }

    /**
     * Exports vault database to SAF Uri stream encrypted with user backup password.
     */
    suspend fun exportBackup(outputStream: OutputStream, backupPassword: String): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            val categoriesList = categoryRepository.getAllCategories().first()
            val entriesList = passwordRepository.getAllVaultItems().first()

            val plainJson = JSONObject().apply {
                // Categories Array
                val categoriesArr = JSONArray()
                categoriesList.forEach { cat ->
                    if (cat.id != -1L) {
                        val catObj = JSONObject().apply {
                            put("name", cat.name)
                            put("iconName", cat.iconName)
                            put("colorHex", cat.colorHex)
                            put("isSystem", cat.isSystem)
                        }
                        categoriesArr.put(catObj)
                    }
                }
                put("categories", categoriesArr)

                // Decrypted Plain Text Entries Array
                val entriesArr = JSONArray()
                entriesList.forEach { item ->
                    val entryObj = JSONObject().apply {
                        put("title", item.title)
                        put("categoryName", item.categoryName)
                        put("username", item.username)
                        put("password", item.password)
                        put("website", item.website)
                        put("notes", item.notes)
                        put("isFavorite", item.isFavorite)
                        put("colorHex", item.colorHex)
                        put("createdAt", item.createdAt)
                        put("updatedAt", item.updatedAt)
                    }
                    entriesArr.put(entryObj)
                }
                put("entries", entriesArr)
            }

            // Encrypt plain JSON payload with PBKDF2 + AES-256-GCM using backupPassword
            val encryptedBackupJson = BackupCrypto.encryptPayload(plainJson.toString(), backupPassword)

            outputStream.use { stream ->
                stream.write(encryptedBackupJson.toString(2).toByteArray(Charsets.UTF_8))
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Imports encrypted vault database from SAF Uri stream and re-encrypts entries with local KeyStore key.
     */
    suspend fun importBackup(inputStream: InputStream, backupPassword: String): ImportResult = withContext(Dispatchers.IO) {
        var importedCatCount = 0
        var importedEntryCount = 0

        try {
            val jsonString = inputStream.use { stream ->
                stream.bufferedReader(Charsets.UTF_8).readText()
            }

            val rootJson = JSONObject(jsonString)
            if (!rootJson.has("app") || rootJson.getString("app") != "MyPasswordLocker") {
                return@withContext ImportResult(false, 0, 0, "無效的備份檔案格式！")
            }

            val decryptedJsonString = try {
                if (rootJson.has("payload")) {
                    BackupCrypto.decryptPayload(rootJson, backupPassword)
                } else {
                    jsonString
                }
            } catch (e: Exception) {
                return@withContext ImportResult(false, 0, 0, "解密密碼錯誤或檔案已損毀！")
            }

            val decryptedJson = JSONObject(decryptedJsonString)

            // Import Categories
            if (decryptedJson.has("categories")) {
                val categoriesArr = decryptedJson.getJSONArray("categories")
                val existingCats = categoryRepository.getAllCategories().first().map { it.name.lowercase() }.toSet()

                for (i in 0 until categoriesArr.length()) {
                    val catObj = categoriesArr.getJSONObject(i)
                    val catName = catObj.getString("name")

                    if (!existingCats.contains(catName.lowercase())) {
                        val newCat = CategoryItem(
                            name = catName,
                            iconName = catObj.optString("iconName", "ic_category_other"),
                            colorHex = catObj.optString("colorHex", "#78909C"),
                            isSystem = catObj.optBoolean("isSystem", false)
                        )
                        categoryRepository.saveCategory(newCat)
                        importedCatCount++
                    }
                }
            }

            // Import Password Entries (re-encrypt using Device B's Keystore Key)
            if (decryptedJson.has("entries")) {
                val entriesArr = decryptedJson.getJSONArray("entries")

                for (i in 0 until entriesArr.length()) {
                    val entryObj = entriesArr.getJSONObject(i)

                    val vaultItem = VaultItem(
                        id = 0L, // New entry on Device B
                        title = entryObj.getString("title"),
                        categoryName = entryObj.optString("categoryName", "其他"),
                        username = entryObj.optString("username", entryObj.optString("encryptedUsername", "")),
                        password = entryObj.optString("password", entryObj.optString("encryptedPassword", "")),
                        website = entryObj.optString("website", entryObj.optString("encryptedWebsite", "")),
                        notes = entryObj.optString("notes", entryObj.optString("encryptedNotes", "")),
                        isFavorite = entryObj.optBoolean("isFavorite", false),
                        colorHex = entryObj.optString("colorHex", "#FFFFFF"),
                        createdAt = entryObj.optLong("createdAt", System.currentTimeMillis()),
                        updatedAt = entryObj.optLong("updatedAt", System.currentTimeMillis())
                    )

                    passwordRepository.saveVaultItem(vaultItem)
                    importedEntryCount++
                }
            }

            return@withContext ImportResult(true, importedCatCount, importedEntryCount, "")

        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext ImportResult(false, 0, 0, "匯入失敗: ${e.message}")
        }
    }
}
