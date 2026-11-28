package com.kongjjj.mypasswordslocker.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Android Keystore + AES-256 GCM Encryption Manager.
 * Securely generates and stores an AES-256 key in Android KeyStore hardware-backed vault
 * to encrypt/decrypt password vault items.
 */
object KeystoreManager {

    private const val KEY_ALIAS = "MyPasswordLockerMasterKey"
    private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_TAG_LENGTH = 128

    data class EncryptedResult(
        val ciphertext: String,
        val iv: String
    )

    private fun getSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply {
            load(null)
        }

        if (keyStore.containsAlias(KEY_ALIAS)) {
            val entry = keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry
            if (entry != null) {
                return entry.secretKey
            }
        }

        // Generate a new AES-256 key inside Android Keystore
        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            KEYSTORE_PROVIDER
        )

        val keySpec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setRandomizedEncryptionRequired(true)
            .build()

        keyGenerator.init(keySpec)
        return keyGenerator.generateKey()
    }

    /**
     * Encrypts plaintext string using AES-256-GCM.
     * Returns pair of Base64 encoded (ciphertext, iv).
     */
    fun encrypt(plainText: String): EncryptedResult {
        if (plainText.isEmpty()) {
            return EncryptedResult("", "")
        }
        val secretKey = getSecretKey()
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey)

        val encryptedBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        val ivBytes = cipher.iv

        val ciphertextBase64 = Base64.encodeToString(encryptedBytes, Base64.NO_WRAP)
        val ivBase64 = Base64.encodeToString(ivBytes, Base64.NO_WRAP)

        return EncryptedResult(ciphertextBase64, ivBase64)
    }

    /**
     * Decrypts ciphertext Base64 string using AES-256-GCM with stored IV.
     */
    fun decrypt(encryptedResult: EncryptedResult): String {
        if (encryptedResult.ciphertext.isEmpty() || encryptedResult.iv.isEmpty()) {
            return ""
        }
        return try {
            val secretKey = getSecretKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            val cipherTextBytes = Base64.decode(encryptedResult.ciphertext, Base64.NO_WRAP)
            val ivBytes = Base64.decode(encryptedResult.iv, Base64.NO_WRAP)

            val gcmSpec = GCMParameterSpec(GCM_TAG_LENGTH, ivBytes)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, gcmSpec)

            val plainTextBytes = cipher.doFinal(cipherTextBytes)
            String(plainTextBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }
}
