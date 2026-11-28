package com.kongjjj.mypasswordslocker.data

import com.kongjjj.mypasswordslocker.model.VaultItem
import com.kongjjj.mypasswordslocker.security.KeystoreManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repository responsible for seamlessly encrypting data using KeystoreManager before
 * persisting to Room, and decrypting data when reading from Room.
 */
class PasswordRepository(private val dao: PasswordDao) {

    fun getAllVaultItems(): Flow<List<VaultItem>> {
        return dao.getAllEntries().map { list ->
            list.map { entity -> decryptEntity(entity) }
        }
    }

    suspend fun getVaultItemById(id: Long): VaultItem? {
        val entity = dao.getEntryById(id) ?: return null
        return decryptEntity(entity)
    }

    suspend fun saveVaultItem(item: VaultItem): Long {
        val entity = encryptItem(item)
        return if (item.id == 0L) {
            dao.insertEntry(entity)
        } else {
            dao.updateEntry(entity)
            item.id
        }
    }

    suspend fun deleteVaultItem(id: Long) {
        dao.deleteEntryById(id)
    }

    private fun decryptEntity(entity: PasswordEntity): VaultItem {
        val username = KeystoreManager.decrypt(
            KeystoreManager.EncryptedResult(entity.encryptedUsername, entity.usernameIv)
        )
        val password = KeystoreManager.decrypt(
            KeystoreManager.EncryptedResult(entity.encryptedPassword, entity.passwordIv)
        )
        val website = KeystoreManager.decrypt(
            KeystoreManager.EncryptedResult(entity.encryptedWebsite, entity.websiteIv)
        )
        val notes = KeystoreManager.decrypt(
            KeystoreManager.EncryptedResult(entity.encryptedNotes, entity.notesIv)
        )

        return VaultItem(
            id = entity.id,
            title = entity.title,
            categoryName = entity.categoryName,
            username = username,
            password = password,
            website = website,
            notes = notes,
            isFavorite = entity.isFavorite,
            colorHex = entity.colorHex,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    private fun encryptItem(item: VaultItem): PasswordEntity {
        val encUsername = KeystoreManager.encrypt(item.username)
        val encPassword = KeystoreManager.encrypt(item.password)
        val encWebsite = KeystoreManager.encrypt(item.website)
        val encNotes = KeystoreManager.encrypt(item.notes)

        return PasswordEntity(
            id = item.id,
            title = item.title,
            categoryName = item.categoryName,
            encryptedUsername = encUsername.ciphertext,
            usernameIv = encUsername.iv,
            encryptedPassword = encPassword.ciphertext,
            passwordIv = encPassword.iv,
            encryptedWebsite = encWebsite.ciphertext,
            websiteIv = encWebsite.iv,
            encryptedNotes = encNotes.ciphertext,
            notesIv = encNotes.iv,
            isFavorite = item.isFavorite,
            colorHex = item.colorHex,
            createdAt = item.createdAt,
            updatedAt = System.currentTimeMillis()
        )
    }
}
