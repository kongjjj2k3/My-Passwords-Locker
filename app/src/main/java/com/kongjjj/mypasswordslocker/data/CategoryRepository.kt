package com.kongjjj.mypasswordslocker.data

import com.kongjjj.mypasswordslocker.model.CategoryItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CategoryRepository(private val categoryDao: CategoryDao) {

    fun getAllCategories(): Flow<List<CategoryItem>> {
        return categoryDao.getAllCategories().map { list ->
            list.map { entity ->
                CategoryItem(
                    id = entity.id,
                    name = entity.name,
                    iconName = entity.iconName,
                    colorHex = entity.colorHex,
                    isSystem = entity.isSystem
                )
            }
        }
    }

    suspend fun ensureDefaultCategories() {
        if (categoryDao.getCategoryCount() == 0) {
            val defaultCategories = listOf(
                CategoryEntity(name = "社交", iconName = "ic_category_social", colorHex = "#2196F3", isSystem = true),
                CategoryEntity(name = "金融", iconName = "ic_category_banking", colorHex = "#4CAF50", isSystem = true),
                CategoryEntity(name = "工作", iconName = "ic_category_work", colorHex = "#FF9800", isSystem = true),
                CategoryEntity(name = "郵件", iconName = "ic_category_email", colorHex = "#00ACC1", isSystem = true),
                CategoryEntity(name = "購物", iconName = "ic_category_shopping", colorHex = "#9C27B0", isSystem = true),
                CategoryEntity(name = "娛樂", iconName = "ic_category_entertainment", colorHex = "#E53935", isSystem = true),
                CategoryEntity(name = "Wi-Fi", iconName = "ic_category_wifi", colorHex = "#3F51B5", isSystem = true),
                CategoryEntity(name = "筆記", iconName = "ic_category_note", colorHex = "#795548", isSystem = true),
                CategoryEntity(name = "其他", iconName = "ic_category_other", colorHex = "#78909C", isSystem = true)
            )
            categoryDao.insertCategories(defaultCategories)
        }
    }

    suspend fun saveCategory(categoryItem: CategoryItem): Long {
        val entity = CategoryEntity(
            id = categoryItem.id,
            name = categoryItem.name,
            iconName = categoryItem.iconName,
            colorHex = categoryItem.colorHex,
            isSystem = categoryItem.isSystem
        )
        return if (entity.id == 0L) {
            categoryDao.insertCategory(entity)
        } else {
            categoryDao.updateCategory(entity)
            entity.id
        }
    }

    suspend fun deleteCategory(id: Long) {
        categoryDao.deleteCategoryById(id)
    }
}
