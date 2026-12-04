package com.kongjjj.mypasswordslocker.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PasswordDao {

    @Query("SELECT * FROM password_entries ORDER BY isFavorite DESC, title ASC")
    fun getAllEntries(): Flow<List<PasswordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: PasswordEntity): Long

    @Update
    suspend fun updateEntry(entry: PasswordEntity)

    @Query("DELETE FROM password_entries WHERE id = :id")
    suspend fun deleteEntryById(id: Long)
}
