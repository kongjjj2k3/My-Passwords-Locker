package com.kongjjj.mypasswordslocker.security

import at.favre.lib.crypto.bcrypt.BCrypt

/**
 * BCrypt Hasher for Master Password authentication.
 * Uses 12 rounds of hashing cost factor for strong protection.
 */
object BcryptHasher {

    private const val COST_FACTOR = 12

    /**
     * Hashes a raw password string using BCrypt.
     */
    fun hashPassword(password: String): String {
        return BCrypt.withDefaults().hashToString(COST_FACTOR, password.toCharArray())
    }

    /**
     * Verifies an input password against a stored BCrypt hash.
     */
    fun verifyPassword(password: String, storedHash: String): Boolean {
        if (storedHash.isBlank() || password.isBlank()) return false
        val result = BCrypt.verifyer().verify(password.toCharArray(), storedHash.toCharArray())
        return result.verified
    }
}
