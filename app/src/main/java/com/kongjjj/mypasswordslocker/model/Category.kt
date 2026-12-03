package com.kongjjj.mypasswordslocker.model

import android.content.Context
import com.kongjjj.mypasswordslocker.R
import java.io.Serializable

data class CategoryItem(
    val id: Long = 0,
    val name: String,
    val iconName: String = "emoji:📁",
    val colorHex: String = "#78909C",
    val isSystem: Boolean = false,
    val sortOrder: Int = 0,
    val itemCount: Int = 0
) : Serializable {

    val emojiText: String
        get() {
            if (iconName.startsWith("emoji:")) {
                val emoji = iconName.removePrefix("emoji:")
                return if (emoji.isNotBlank()) emoji else "📁"
            }
            return when (iconName) {
                "ic_category_all" -> "📂"
                "ic_category_social" -> "💬"
                "ic_category_banking" -> "💳"
                "ic_category_work" -> "💼"
                "ic_category_email" -> "📧"
                "ic_category_shopping" -> "🛒"
                "ic_category_entertainment" -> "🎮"
                "ic_category_wifi" -> "📶"
                "ic_category_note" -> "📝"
                else -> "📁"
            }
        }

    fun getLocalizedName(context: Context): String {
        return when (name.trim().lowercase()) {
            "全部", "all" -> context.getString(R.string.cat_all)
            "社交", "social" -> context.getString(R.string.cat_social)
            "金融", "banking" -> context.getString(R.string.cat_banking)
            "工作", "work" -> context.getString(R.string.cat_work)
            "郵件", "email" -> context.getString(R.string.cat_email)
            "購物", "shopping" -> context.getString(R.string.cat_shopping)
            "娛樂", "entertainment" -> context.getString(R.string.cat_entertainment)
            "wi-fi", "wifi" -> context.getString(R.string.cat_wifi)
            "筆記", "notes" -> context.getString(R.string.cat_notes)
            "其他", "other" -> context.getString(R.string.cat_other)
            else -> name
        }
    }

    companion object {
        val ALL = CategoryItem(
            id = -1L,
            name = "全部",
            iconName = "emoji:📂",
            colorHex = "#2196F3",
            isSystem = true,
            sortOrder = -1
        )

        fun getLocalizedDefaultCategoryName(context: Context, rawName: String): String {
            return when (rawName.trim().lowercase()) {
                "全部", "all" -> context.getString(R.string.cat_all)
                "社交", "social" -> context.getString(R.string.cat_social)
                "金融", "banking" -> context.getString(R.string.cat_banking)
                "工作", "work" -> context.getString(R.string.cat_work)
                "郵件", "email" -> context.getString(R.string.cat_email)
                "購物", "shopping" -> context.getString(R.string.cat_shopping)
                "娛樂", "entertainment" -> context.getString(R.string.cat_entertainment)
                "wi-fi", "wifi" -> context.getString(R.string.cat_wifi)
                "筆記", "notes" -> context.getString(R.string.cat_notes)
                "其他", "other" -> context.getString(R.string.cat_other)
                else -> rawName
            }
        }

        val DEFAULT_EMOJIS = listOf(
            "🔑", "💬", "💳", "💼", "📧", "🛒", "🎮", "📶", "📝", "📁",
            "🌐", "🔒", "👤", "🚗", "🏠", "✈️", "🍔", "📱", "🏦", "🎓",
            "💡", "🎁", "⭐", "❤️", "⚡", "⚙️", "🔑", "📌", "📦", "🏷️"
        )

        val AVAILABLE_COLORS = listOf(
            "#000000", // 黑色
            "#FFFFFF", // 白色
            "#FDD835", // 黃色
            "#2196F3", // 藍色
            "#4CAF50", // 綠色
            "#FF9800", // 橘色
            "#00ACC1", // 青色
            "#9C27B0", // 紫色
            "#E53935", // 紅色
            "#3F51B5", // 靛藍
            "#795548", // 棕色
            "#E91E63", // 粉紅
            "#009688", // 藍綠
            "#78909C"  // 灰色
        )
    }
}
