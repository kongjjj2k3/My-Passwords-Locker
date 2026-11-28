package com.kongjjj.mypasswordslocker.model

import com.kongjjj.mypasswordslocker.R
import java.io.Serializable

data class CategoryItem(
    val id: Long = 0,
    val name: String,
    val iconName: String = "ic_category_other",
    val colorHex: String = "#78909C",
    val isSystem: Boolean = false,
    val itemCount: Int = 0
) : Serializable {

    val iconRes: Int
        get() = getIconDrawableByName(iconName)

    companion object {
        val ALL = CategoryItem(
            id = -1L,
            name = "全部",
            iconName = "ic_category_all",
            colorHex = "#2196F3",
            isSystem = true
        )

        fun getIconDrawableByName(name: String): Int {
            return when (name) {
                "ic_category_all" -> R.drawable.ic_category_all
                "ic_category_social" -> R.drawable.ic_category_social
                "ic_category_banking" -> R.drawable.ic_category_banking
                "ic_category_work" -> R.drawable.ic_category_work
                "ic_category_email" -> R.drawable.ic_category_email
                "ic_category_shopping" -> R.drawable.ic_category_shopping
                "ic_category_entertainment" -> R.drawable.ic_category_entertainment
                "ic_category_wifi" -> R.drawable.ic_category_wifi
                "ic_category_note" -> R.drawable.ic_category_note
                else -> R.drawable.ic_category_other
            }
        }

        val AVAILABLE_ICONS = listOf(
            "ic_category_social",
            "ic_category_banking",
            "ic_category_work",
            "ic_category_email",
            "ic_category_shopping",
            "ic_category_entertainment",
            "ic_category_wifi",
            "ic_category_note",
            "ic_category_other"
        )

        val AVAILABLE_COLORS = listOf(
            "#2196F3", // Blue
            "#4CAF50", // Green
            "#FF9800", // Orange
            "#00ACC1", // Cyan
            "#9C27B0", // Purple
            "#E53935", // Red
            "#3F51B5", // Indigo
            "#795548", // Brown
            "#E91E63", // Pink
            "#009688", // Teal
            "#78909C"  // Grey
        )
    }
}
