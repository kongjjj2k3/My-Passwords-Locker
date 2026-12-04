package com.kongjjj.mypasswordslocker.data

import android.content.Context
import android.util.Base64
import com.kongjjj.mypasswordslocker.R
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
    private val passwordDao = db.passwordDao()
    private val categoryDao = db.categoryDao()
    private val passwordRepository = PasswordRepository(passwordDao)
    private val categoryRepository = CategoryRepository(context, categoryDao)

    data class ImportResult(
        val success: Boolean,
        val categoriesImported: Int = 0,
        val entriesImported: Int = 0,
        val errorMessage: String = "",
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
     * Automatically merges categories by name into existing categories without creating duplicates.
     */
    suspend fun importBackup(inputStream: InputStream, backupPassword: String): ImportResult = withContext(Dispatchers.IO) {
        var importedCatCount = 0
        var importedEntryCount = 0

        try {
            val jsonString = inputStream.use { stream ->
                stream.bufferedReader(Charsets.UTF_8).readText()
            }

            val rootJson = JSONObject(jsonString)
            if (!rootJson.has("app") || (rootJson.getString("app") != "MyPasswordLocker")) {
                return@withContext ImportResult(
                    success = false,
                    categoriesImported = 0,
                    entriesImported = 0,
                    errorMessage = context.getString(R.string.import_err_invalid_format),
                )
            }

            val decryptedJsonString = try {
                if (rootJson.has("payload")) {
                    BackupCrypto.decryptPayload(rootJson, backupPassword)
                } else {
                    jsonString
                }
            } catch (_: Exception) {
                return@withContext ImportResult(
                    success = false,
                    categoriesImported = 0,
                    entriesImported = 0,
                    errorMessage = context.getString(R.string.import_err_decrypt_failed),
                )
            }

            val decryptedJson = JSONObject(decryptedJsonString)

            // 1. Build a mutable map of existing categories by lowercased name for fast merging
            val existingCategoryMap = categoryDao.getAllCategories().first()
                .associateBy { it.name.trim().lowercase() }
                .toMutableMap()

            // 2. Import & Merge Categories
            if (decryptedJson.has("categories")) {
                val categoriesArr = decryptedJson.getJSONArray("categories")

                for (i in 0 until categoriesArr.length()) {
                    val catObj = categoriesArr.getJSONObject(i)
                    val catName = catObj.getString("name").trim()
                    if (catName.isBlank()) continue

                    val key = catName.lowercase()
                    val iconName = catObj.optString("iconName", "emoji:📁")
                    val colorHex = catObj.optString("colorHex", "#78909C")
                    val isSystem = catObj.optBoolean("isSystem", false)

                    if (existingCategoryMap.containsKey(key)) {
                        // MERGE: Category ALREADY exists in app database -> update icon/color if needed, do NOT duplicate
                        val existingEntity = existingCategoryMap[key]!!
                        if (!existingEntity.iconName.startsWith("emoji:") && iconName.startsWith("emoji:")) {
                            val updated = existingEntity.copy(iconName = iconName, colorHex = colorHex)
                            categoryDao.updateCategory(updated)
                            existingCategoryMap[key] = updated
                        }
                    } else {
                        // NEW Category -> insert into DB and record in existingCategoryMap
                        val newEntity = CategoryEntity(
                            id = 0L,
                            name = catName,
                            iconName = iconName,
                            colorHex = colorHex,
                            isSystem = isSystem,
                        )
                        val insertedId = categoryDao.insertCategory(newEntity)
                        val savedEntity = newEntity.copy(id = insertedId)
                        existingCategoryMap[key] = savedEntity
                        importedCatCount++
                    }
                }
            }

            // 3. Import Password Entries
            if (decryptedJson.has("entries")) {
                val entriesArr = decryptedJson.getJSONArray("entries")

                for (i in 0 until entriesArr.length()) {
                    val entryObj = entriesArr.getJSONObject(i)
                    val rawCategoryName = entryObj.optString("categoryName", "其他").trim()
                    val key = rawCategoryName.lowercase()

                    // Ensure entry maps to an existing category name
                    val finalCategoryName = if (existingCategoryMap.containsKey(key)) {
                        existingCategoryMap[key]!!.name
                    } else {
                        // If category doesn't exist yet, auto-create it
                        val newEntity = CategoryEntity(
                            id = 0L,
                            name = rawCategoryName,
                            iconName = "emoji:📁",
                            colorHex = "#78909C",
                            isSystem = false,
                        )
                        val insertedId = categoryDao.insertCategory(newEntity)
                        val savedEntity = newEntity.copy(id = insertedId)
                        existingCategoryMap[key] = savedEntity
                        importedCatCount++
                        rawCategoryName
                    }

                    val vaultItem = VaultItem(
                        id = 0L, // New entry on this device
                        title = entryObj.getString("title").trim(),
                        categoryName = finalCategoryName,
                        username = entryObj.optString("username", entryObj.optString("encryptedUsername", "")),
                        password = entryObj.optString("password", entryObj.optString("encryptedPassword", "")),
                        website = entryObj.optString("website", entryObj.optString("encryptedWebsite", "")),
                        notes = entryObj.optString("notes", entryObj.optString("encryptedNotes", "")),
                        isFavorite = entryObj.optBoolean("isFavorite", false),
                        colorHex = entryObj.optString("colorHex", "#FFFFFF"),
                        createdAt = entryObj.optLong("createdAt", System.currentTimeMillis()),
                        updatedAt = entryObj.optLong("updatedAt", System.currentTimeMillis()),
                    )

                    passwordRepository.saveVaultItem(vaultItem)
                    importedEntryCount++
                }
            }

            return@withContext ImportResult(true, importedCatCount, importedEntryCount, "")

        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext ImportResult(
                success = false,
                categoriesImported = 0,
                entriesImported = 0,
                errorMessage = context.getString(R.string.import_failed_format, e.message ?: ""),
            )
        }
    }
}
