package com.kongjjj.mypasswordslocker.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PasswordDao {

    @Query("SELECT * FROM password_entries ORDER BY isFavorite DESC, title ASC")
    fun getAllEntries(): Flow<List<PasswordEntity>>

    @Query("SELECT * FROM password_entries WHERE id = :id")
    suspend fun getEntryById(id: Long): PasswordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: PasswordEntity): Long

    @Update
    suspend fun updateEntry(entry: PasswordEntity)

    @Delete
    suspend fun deleteEntry(entry: PasswordEntity)

    @Query("DELETE FROM password_entries WHERE id = :id")
    suspend fun deleteEntryById(id: Long)
}
