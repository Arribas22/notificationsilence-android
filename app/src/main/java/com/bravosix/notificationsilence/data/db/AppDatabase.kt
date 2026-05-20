package com.bravosix.notificationsilence.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.bravosix.notificationsilence.data.dao.BlockLogDao
import com.bravosix.notificationsilence.data.dao.BlockedAppDao
import com.bravosix.notificationsilence.data.dao.BlockedCategoryDao
import com.bravosix.notificationsilence.data.dao.ScheduleDao
import com.bravosix.notificationsilence.data.model.BlockLog
import com.bravosix.notificationsilence.data.model.BlockedApp
import com.bravosix.notificationsilence.data.model.BlockedCategory
import com.bravosix.notificationsilence.data.model.Schedule

@Database(
    entities = [BlockedApp::class, BlockedCategory::class, Schedule::class, BlockLog::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun blockedAppDao(): BlockedAppDao
    abstract fun blockedCategoryDao(): BlockedCategoryDao
    abstract fun scheduleDao(): ScheduleDao
    abstract fun blockLogDao(): BlockLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "silence.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
