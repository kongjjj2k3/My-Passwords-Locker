package com.kongjjj.mypasswordslocker.model

enum class PasswordStrength(val label: String, val colorHex: String, val scorePercent: Int) {
    WEAK("弱", "#E53935", 25),
    MEDIUM("中等", "#FB8C00", 50),
    STRONG("強", "#43A047", 75),
    VERY_STRONG("非常強", "#1E88E5", 100)
}
