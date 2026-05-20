package com.bravosix.notificationsilence.data.dao

import androidx.room.*
import com.bravosix.notificationsilence.data.model.Schedule
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleDao {

    @Query("SELECT * FROM schedules ORDER BY startHour ASC, startMinute ASC")
    fun getAll(): Flow<List<Schedule>>

    @Query("SELECT * FROM schedules WHERE isEnabled = 1")
    suspend fun getEnabled(): List<Schedule>

    @Upsert
    suspend fun upsert(schedule: Schedule)

    @Delete
    suspend fun delete(schedule: Schedule)
}
