package com.kongjjj.mypasswordslocker.security

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * Manages Master Password authentication, BCrypt verification, and vault lock state.
 */
class SecurityManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "security_vault_prefs"
        private const val KEY_MASTER_HASH = "master_password_bcrypt_hash"
        private const val KEY_IS_SETUP = "is_vault_setup"
        private const val KEY_BIOMETRIC_ENABLED = "is_biometric_enabled"
    }

    var isUnlocked: Boolean = false
        private set

    var isBiometricEnabled: Boolean
        get() = prefs.getBoolean(KEY_BIOMETRIC_ENABLED, false)
        set(value) {
            prefs.edit { putBoolean(KEY_BIOMETRIC_ENABLED, value) }
        }

    fun unlockWithBiometric() {
        isUnlocked = true
    }

    fun isVaultSetUp(): Boolean {
        return prefs.getBoolean(KEY_IS_SETUP, false) && getStoredHash().isNotBlank()
    }

    private fun getStoredHash(): String {
        return prefs.getString(KEY_MASTER_HASH, "") ?: ""
    }

    /**
     * First time setup of master password. Hashes with BCrypt and saves.
     */
    fun setupMasterPassword(password: String): Boolean {
        if (password.length < 4) return false
        val hash = BcryptHasher.hashPassword(password)
        prefs.edit {
            putString(KEY_MASTER_HASH, hash)
            putBoolean(KEY_IS_SETUP, true)
        }
        isUnlocked = true
        return true
    }

    /**
     * Verifies master password input against saved BCrypt hash.
     */
    fun login(password: String): Boolean {
        val storedHash = getStoredHash()
        val isValid = BcryptHasher.verifyPassword(password, storedHash)
        if (isValid) {
            isUnlocked = true
        }
        return isValid
    }

    /**
     * Changes master password after verifying current password.
     */
    fun changeMasterPassword(oldPassword: String, newPassword: String): Boolean {
        if (!login(oldPassword)) return false
        if (newPassword.length < 4) return false

        val newHash = BcryptHasher.hashPassword(newPassword)
        prefs.edit {
            putString(KEY_MASTER_HASH, newHash)
        }
        return true
    }

    fun lockVault() {
        isUnlocked = false
    }
}
