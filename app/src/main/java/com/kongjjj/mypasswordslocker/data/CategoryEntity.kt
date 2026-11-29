package com.kongjjj.mypasswordslocker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val iconName: String = "emoji:📁",
    val colorHex: String = "#78909C",
    val isSystem: Boolean = false,
    val sortOrder: Int = 0
)
