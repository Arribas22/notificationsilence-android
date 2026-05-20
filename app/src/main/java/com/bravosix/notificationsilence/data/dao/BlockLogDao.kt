package com.bravosix.notificationsilence.data.dao

import androidx.room.*
import com.bravosix.notificationsilence.data.model.BlockLog
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockLogDao {

    @Query("SELECT * FROM block_logs ORDER BY cancelledAt DESC LIMIT 500")
    fun getRecent(): Flow<List<BlockLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: BlockLog)

    @Query("DELETE FROM block_logs")
    suspend fun clearAll()
}
