package com.kongjjj.mypasswordslocker.model

import java.io.Serializable

data class VaultItem(
    val id: Long = 0,
    val title: String,
    val categoryName: String = "其他",
    val username: String = "",
    val password: String = "",
    val website: String = "",
    val notes: String = "",
    val isFavorite: Boolean = false,
    val colorHex: String = "#FFFFFF",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) : Serializable
