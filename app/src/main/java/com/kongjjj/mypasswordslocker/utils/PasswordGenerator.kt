package com.kongjjj.mypasswordslocker.utils

import com.kongjjj.mypasswordslocker.model.PasswordStrength
import java.security.SecureRandom

object PasswordGenerator {

    private const val UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private const val LOWERCASE = "abcdefghijklmnopqrstuvwxyz"
    private const val DIGITS = "0123456789"
    private const val SYMBOLS = "!@#$%^&*()_+-=[]{}|;:,.<>?"

    private val random = SecureRandom()

    fun generate(
        length: Int = 16,
        includeUpper: Boolean = true,
        includeLower: Boolean = true,
        includeDigits: Boolean = true,
        includeSymbols: Boolean = true
    ): String {
        val charPool = StringBuilder()
        if (includeUpper) charPool.append(UPPERCASE)
        if (includeLower) charPool.append(LOWERCASE)
        if (includeDigits) charPool.append(DIGITS)
        if (includeSymbols) charPool.append(SYMBOLS)

        if (charPool.isEmpty()) {
            charPool.append(LOWERCASE)
        }

        val passwordLength = length.coerceIn(4, 64)
        val password = StringBuilder(passwordLength)

        // Ensure at least one character from each selected category
        val mandatoryChars = mutableListOf<Char>()
        if (includeUpper) mandatoryChars.add(UPPERCASE[random.nextInt(UPPERCASE.length)])
        if (includeLower) mandatoryChars.add(LOWERCASE[random.nextInt(LOWERCASE.length)])
        if (includeDigits) mandatoryChars.add(DIGITS[random.nextInt(DIGITS.length)])
        if (includeSymbols) mandatoryChars.add(SYMBOLS[random.nextInt(SYMBOLS.length)])

        for (ch in mandatoryChars) {
            password.append(ch)
        }

        while (password.length < passwordLength) {
            val randomIndex = random.nextInt(charPool.length)
            password.append(charPool[randomIndex])
        }

        // Shuffle the characters for randomness
        val charList = password.toString().toCharArray().toList().shuffled(random)
        return charList.joinToString("")
    }

    fun calculateStrength(password: String): PasswordStrength {
        if (password.isBlank()) return PasswordStrength.WEAK

        var score = 0
        if (password.length >= 8) score += 2
        if (password.length >= 12) score += 2
        if (password.length >= 16) score += 2

        if (password.any { it.isUpperCase() }) score += 1
        if (password.any { it.isLowerCase() }) score += 1
        if (password.any { it.isDigit() }) score += 1
        if (password.any { !it.isLetterOrDigit() }) score += 2

        return when {
            score < 4 -> PasswordStrength.WEAK
            score < 6 -> PasswordStrength.MEDIUM
            score < 8 -> PasswordStrength.STRONG
            else -> PasswordStrength.VERY_STRONG
        }
    }
}
