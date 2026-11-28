package com.kongjjj.mypasswordslocker.data

import android.content.Context
import com.kongjjj.mypasswordslocker.security.KeystoreManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStream
import java.io.OutputStream

class BackupManager(private val context: Context) {

    private val db = AppDatabase.getDatabase(context)
    private val passwordDao = db.passwordDao()
    private val categoryDao = db.categoryDao()

    data class ImportResult(
        val categoriesImported: Int,
        val entriesImported: Int
    )

    /**
     * Exports encrypted vault database to SAF Uri stream.
     */
    suspend fun exportBackup(outputStream: OutputStream): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            val categoriesList = categoryDao.getAllCategories().first()
            val entriesList = passwordDao.getAllEntries().first()

            val rootJson = JSONObject().apply {
                put("app", "MyPasswordLocker")
                put("version", 1)
                put("exportTimestamp", System.currentTimeMillis())

                // Categories Array
                val categoriesArr = JSONArray()
                categoriesList.forEach { cat ->
                    val catObj = JSONObject().apply {
                        put("name", cat.name)
                        put("iconName", cat.iconName)
                        put("colorHex", cat.colorHex)
                        put("isSystem", cat.isSystem)
                    }
                    categoriesArr.put(catObj)
                }
                put("categories", categoriesArr)

                // Entries Array (Ciphertext + IVs remain strongly encrypted)
                val entriesArr = JSONArray()
                entriesList.forEach { entry ->
                    val entryObj = JSONObject().apply {
                        put("title", entry.title)
                        put("categoryName", entry.categoryName)
                        put("encryptedUsername", entry.encryptedUsername)
                        put("usernameIv", entry.usernameIv)
                        put("encryptedPassword", entry.encryptedPassword)
                        put("passwordIv", entry.passwordIv)
                        put("encryptedWebsite", entry.encryptedWebsite)
                        put("websiteIv", entry.websiteIv)
                        put("encryptedNotes", entry.encryptedNotes)
                        put("notesIv", entry.notesIv)
                        put("isFavorite", entry.isFavorite)
                        put("colorHex", entry.colorHex)
                        put("createdAt", entry.createdAt)
                        put("updatedAt", entry.updatedAt)
                    }
                    entriesArr.put(entryObj)
                }
                put("entries", entriesArr)
            }

            outputStream.use { stream ->
                stream.write(rootJson.toString(2).toByteArray(Charsets.UTF_8))
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Imports encrypted vault database from SAF Uri stream.
     */
    suspend fun importBackup(inputStream: InputStream): ImportResult = withContext(Dispatchers.IO) {
        var importedCatCount = 0
        var importedEntryCount = 0

        try {
            val jsonString = inputStream.use { stream ->
                stream.bufferedReader(Charsets.UTF_8).readText()
            }

            val rootJson = JSONObject(jsonString)
            if (!rootJson.has("app") || rootJson.getString("app") != "MyPasswordLocker") {
                return@withContext ImportResult(0, 0)
            }

            // Import Categories
            if (rootJson.has("categories")) {
                val categoriesArr = rootJson.getJSONArray("categories")
                val existingCats = categoryDao.getAllCategories().first().map { it.name.lowercase() }.toSet()

                for (i in 0 until categoriesArr.length()) {
                    val catObj = categoriesArr.getJSONObject(i)
                    val catName = catObj.getString("name")

                    if (!existingCats.contains(catName.lowercase())) {
                        val newCat = CategoryEntity(
                            name = catName,
                            iconName = catObj.optString("iconName", "ic_category_other"),
                            colorHex = catObj.optString("colorHex", "#78909C"),
                            isSystem = catObj.optBoolean("isSystem", false)
                        )
                        categoryDao.insertCategory(newCat)
                        importedCatCount++
                    }
                }
            }

            // Import Password Entries
            if (rootJson.has("entries")) {
                val entriesArr = rootJson.getJSONArray("entries")

                for (i in 0 until entriesArr.length()) {
                    val entryObj = entriesArr.getJSONObject(i)

                    val newEntry = PasswordEntity(
                        title = entryObj.getString("title"),
                        categoryName = entryObj.optString("categoryName", "其他"),
                        encryptedUsername = entryObj.optString("encryptedUsername", ""),
                        usernameIv = entryObj.optString("usernameIv", ""),
                        encryptedPassword = entryObj.optString("encryptedPassword", ""),
                        passwordIv = entryObj.optString("passwordIv", ""),
                        encryptedWebsite = entryObj.optString("encryptedWebsite", ""),
                        websiteIv = entryObj.optString("websiteIv", ""),
                        encryptedNotes = entryObj.optString("encryptedNotes", ""),
                        notesIv = entryObj.optString("notesIv", ""),
                        isFavorite = entryObj.optBoolean("isFavorite", false),
                        colorHex = entryObj.optString("colorHex", "#FFFFFF"),
                        createdAt = entryObj.optLong("createdAt", System.currentTimeMillis()),
                        updatedAt = entryObj.optLong("updatedAt", System.currentTimeMillis())
                    )

                    passwordDao.insertEntry(newEntry)
                    importedEntryCount++
                }
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }

        return@withContext ImportResult(importedCatCount, importedEntryCount)
    }
}
