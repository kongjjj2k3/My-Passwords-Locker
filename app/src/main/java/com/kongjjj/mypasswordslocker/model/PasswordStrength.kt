package com.kongjjj.mypasswordslocker.model

import android.content.Context
import com.kongjjj.mypasswordslocker.R

enum class PasswordStrength(val colorHex: String, val scorePercent: Int) {
    WEAK("#E53935", 25),
    MEDIUM("#FB8C00", 50),
    STRONG("#43A047", 75),
    VERY_STRONG("#1E88E5", 100);

    fun getLocalizedLabel(context: Context): String {
        return when (this) {
            WEAK -> context.getString(R.string.strength_weak)
            MEDIUM -> context.getString(R.string.strength_medium)
            STRONG -> context.getString(R.string.strength_strong)
            VERY_STRONG -> context.getString(R.string.strength_very_strong)
        }
    }
}
