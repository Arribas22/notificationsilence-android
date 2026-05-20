package com.bravosix.notificationsilence.data.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.bravosix.notificationsilence.data.model.BlockedCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockedCategoryDao {

    @Query("SELECT * FROM blocked_categories ORDER BY label ASC")
    fun getAll(): Flow<List<BlockedCategory>>

    @Query("SELECT * FROM blocked_categories WHERE key = :key LIMIT 1")
    suspend fun getByKey(key: String): BlockedCategory?

    @Query("SELECT key FROM blocked_categories WHERE isEnabled = 1")
    suspend fun getEnabledKeys(): List<String>

    @Upsert
    suspend fun upsert(category: BlockedCategory)

    @Query("DELETE FROM blocked_categories WHERE key = :key")
    suspend fun deleteByKey(key: String)
}
