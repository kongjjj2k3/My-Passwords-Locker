package com.kongjjj.mypasswordslocker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [PasswordEntity::class, CategoryEntity::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun passwordDao(): PasswordDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "password_locker_database"
                )
                    .fallbackToDestructiveMigration(true)
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateDefaultCategories(database.categoryDao())
                    }
                }
            }
        }

        private suspend fun populateDefaultCategories(dao: CategoryDao) {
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
            dao.insertCategories(defaultCategories)
        }
    }
}
