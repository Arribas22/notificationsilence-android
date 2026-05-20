package com.bravosix.notificationsilence.data.repository

import com.bravosix.notificationsilence.data.db.AppDatabase
import com.bravosix.notificationsilence.data.model.BlockLog
import com.bravosix.notificationsilence.data.model.BlockedApp
import com.bravosix.notificationsilence.data.model.BlockedCategory
import com.bravosix.notificationsilence.data.model.Schedule
import kotlinx.coroutines.flow.Flow

class SilenceRepository(private val db: AppDatabase) {

    // --- Streams para la UI ---
    val blockedApps: Flow<List<BlockedApp>> = db.blockedAppDao().getAll()
    val blockedCategories: Flow<List<BlockedCategory>> = db.blockedCategoryDao().getAll()
    val schedules: Flow<List<Schedule>>     = db.scheduleDao().getAll()
    val logs: Flow<List<BlockLog>>          = db.blockLogDao().getRecent()

    // --- Consultas puntuales (usadas desde el Service) ---
    suspend fun getBlockedApp(packageName: String): BlockedApp? =
        db.blockedAppDao().getByPackage(packageName)

    suspend fun getEnabledBlockedCategoryKeys(): Set<String> =
        db.blockedCategoryDao().getEnabledKeys().toSet()

    suspend fun getEnabledSchedules(): List<Schedule> =
        db.scheduleDao().getEnabled()

    // --- Mutaciones ---
    suspend fun setBlockedApp(app: BlockedApp)         = db.blockedAppDao().upsert(app)
    suspend fun removeBlockedApp(packageName: String)  = db.blockedAppDao().deleteByPackage(packageName)
    suspend fun setBlockedCategory(category: BlockedCategory) = db.blockedCategoryDao().upsert(category)
    suspend fun removeBlockedCategory(key: String)            = db.blockedCategoryDao().deleteByKey(key)
    suspend fun upsertSchedule(schedule: Schedule)     = db.scheduleDao().upsert(schedule)
    suspend fun deleteSchedule(schedule: Schedule)     = db.scheduleDao().delete(schedule)
    suspend fun insertLog(log: BlockLog)               = db.blockLogDao().insert(log)
    suspend fun clearLogs()                            = db.blockLogDao().clearAll()
}
