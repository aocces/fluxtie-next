package com.huanchengfly.tieba.post.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.huanchengfly.tieba.post.models.database.LocalFavoriteThread
import kotlinx.coroutines.flow.Flow

@Dao
interface LocalFavoriteThreadDao {
    @Query("SELECT * FROM local_favorite_thread ORDER BY savedAt DESC")
    fun getAllFlow(): Flow<List<LocalFavoriteThread>>

    @Query("SELECT threadId FROM local_favorite_thread")
    fun getAllIdsFlow(): Flow<List<Long>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: LocalFavoriteThread)

    @Query("DELETE FROM local_favorite_thread WHERE threadId = :threadId")
    suspend fun deleteByThreadId(threadId: Long)
}
