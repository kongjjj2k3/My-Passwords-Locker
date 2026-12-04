package com.kongjjj.mypasswordslocker.data

import android.content.Context
import androidx.core.content.edit
import com.kongjjj.mypasswordslocker.model.CategoryItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class CategoryRepository(
    private val context: Context,
    private val categoryDao: CategoryDao,
) {

    fun getAllCategories(): Flow<List<CategoryItem>> {
        return categoryDao.getAllCategories().map { list ->
            list.map { entity ->
                CategoryItem(
                    id = entity.id,
                    name = entity.name,
                    iconName = entity.iconName,
                    colorHex = entity.colorHex,
                    isSystem = entity.isSystem,
                    sortOrder = entity.sortOrder,
                )
            }
        }
    }

    /**
     * Ensures default categories exist on first app run and removes any duplicate categories by name.
     */
    suspend fun ensureDefaultCategories() {
        val prefs = context.getSharedPreferences("category_setup_prefs", Context.MODE_PRIVATE)
        val isInitialized = prefs.getBoolean("is_default_categories_initialized", false)

        if (!isInitialized) {
            val defaultCategories = listOf(
                CategoryEntity(id = 1L, name = "社交", iconName = "emoji:💬", colorHex = "#2196F3", isSystem = true, sortOrder = 0),
                CategoryEntity(id = 2L, name = "金融", iconName = "emoji:💳", colorHex = "#4CAF50", isSystem = true, sortOrder = 1),
                CategoryEntity(id = 3L, name = "工作", iconName = "emoji:💼", colorHex = "#FF9800", isSystem = true, sortOrder = 2),
                CategoryEntity(id = 4L, name = "郵件", iconName = "emoji:📧", colorHex = "#00ACC1", isSystem = true, sortOrder = 3),
                CategoryEntity(id = 5L, name = "購物", iconName = "emoji:🛒", colorHex = "#9C27B0", isSystem = true, sortOrder = 4),
                CategoryEntity(id = 6L, name = "娛樂", iconName = "emoji:🎮", colorHex = "#E53935", isSystem = true, sortOrder = 5),
                CategoryEntity(id = 7L, name = "Wi-Fi", iconName = "emoji:📶", colorHex = "#3F51B5", isSystem = true, sortOrder = 6),
                CategoryEntity(id = 8L, name = "筆記", iconName = "emoji:📝", colorHex = "#795548", isSystem = true, sortOrder = 7),
                CategoryEntity(id = 9L, name = "其他", iconName = "emoji:📁", colorHex = "#78909C", isSystem = true, sortOrder = 8),
            )
            categoryDao.insertCategories(defaultCategories)
            prefs.edit { putBoolean("is_default_categories_initialized", true) }
        }

        // Deduplicate existing categories by name
        val existingEntities = categoryDao.getAllCategories().first()
        val grouped = existingEntities.groupBy { it.name.trim().lowercase() }
        grouped.forEach { (_, entities) ->
            if (entities.size > 1) {
                for (i in 1 until entities.size) {
                    categoryDao.deleteCategoryById(entities[i].id)
                }
            }
        }
    }

    suspend fun saveCategory(categoryItem: CategoryItem): Long {
        val iconName = if (categoryItem.iconName.startsWith("emoji:")) {
            categoryItem.iconName
        } else {
            "emoji:${categoryItem.iconName}"
        }

        val entity = CategoryEntity(
            id = categoryItem.id,
            name = categoryItem.name,
            iconName = iconName,
            colorHex = categoryItem.colorHex,
            isSystem = categoryItem.isSystem,
            sortOrder = categoryItem.sortOrder,
        )
        return if (entity.id == 0L) {
            categoryDao.insertCategory(entity)
        } else {
            categoryDao.updateCategory(entity)
            entity.id
        }
    }

    suspend fun saveCategoryOrders(categories: List<CategoryItem>) {
        val updatedEntities = categories.mapIndexed { index, item ->
            CategoryEntity(
                id = item.id,
                name = item.name,
                iconName = item.iconName,
                colorHex = item.colorHex,
                isSystem = item.isSystem,
                sortOrder = index,
            )
        }
        categoryDao.updateCategories(updatedEntities)
    }

    suspend fun deleteCategory(id: Long) {
        categoryDao.deleteCategoryById(id)
    }
}
