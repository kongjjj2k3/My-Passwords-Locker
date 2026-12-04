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

    private fun encryptItem(item: VaultItem): PasswordEntity {
        val uEnc = KeystoreManager.encrypt(item.username)
        val pEnc = KeystoreManager.encrypt(item.password)
        val wEnc = KeystoreManager.encrypt(item.website)
        val nEnc = KeystoreManager.encrypt(item.notes)

        return PasswordEntity(
            id = item.id,
            title = item.title,
            categoryName = item.categoryName,
            encryptedUsername = uEnc.ciphertext,
            usernameIv = uEnc.iv,
            encryptedPassword = pEnc.ciphertext,
            passwordIv = pEnc.iv,
            encryptedWebsite = wEnc.ciphertext,
            websiteIv = wEnc.iv,
            encryptedNotes = nEnc.ciphertext,
            notesIv = nEnc.iv,
            isFavorite = item.isFavorite,
            colorHex = item.colorHex,
            createdAt = item.createdAt,
            updatedAt = item.updatedAt,
        )
    }

    private fun decryptEntity(entity: PasswordEntity): VaultItem {
        return VaultItem(
            id = entity.id,
            title = entity.title,
            categoryName = entity.categoryName,
            username = KeystoreManager.decrypt(KeystoreManager.EncryptedResult(entity.encryptedUsername, entity.usernameIv)),
            password = KeystoreManager.decrypt(KeystoreManager.EncryptedResult(entity.encryptedPassword, entity.passwordIv)),
            website = KeystoreManager.decrypt(KeystoreManager.EncryptedResult(entity.encryptedWebsite, entity.websiteIv)),
            notes = KeystoreManager.decrypt(KeystoreManager.EncryptedResult(entity.encryptedNotes, entity.notesIv)),
            isFavorite = entity.isFavorite,
            colorHex = entity.colorHex,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt,
        )
    }
}
