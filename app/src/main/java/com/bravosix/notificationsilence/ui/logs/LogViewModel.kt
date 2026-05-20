package com.bravosix.notificationsilence.ui.logs

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bravosix.notificationsilence.App
import com.bravosix.notificationsilence.data.model.BlockLog
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class LogStats(
    val total: Int = 0,
    val today: Int = 0,
    val thisWeek: Int = 0,
    val topAppLabel: String = "-"
)

class LogViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = (application as App).repository

    val logs: StateFlow<List<BlockLog>> = repo.logs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val stats: StateFlow<LogStats> = logs.map { logsList ->
        if (logsList.isEmpty()) return@map LogStats()

        val now = Calendar.getInstance()

        val startOfDay = now.clone() as Calendar
        startOfDay.set(Calendar.HOUR_OF_DAY, 0)
        startOfDay.set(Calendar.MINUTE, 0)
        startOfDay.set(Calendar.SECOND, 0)
        startOfDay.set(Calendar.MILLISECOND, 0)

        val startOfWeek = now.clone() as Calendar
        startOfWeek.firstDayOfWeek = Calendar.MONDAY
        startOfWeek.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        startOfWeek.set(Calendar.HOUR_OF_DAY, 0)
        startOfWeek.set(Calendar.MINUTE, 0)
        startOfWeek.set(Calendar.SECOND, 0)
        startOfWeek.set(Calendar.MILLISECOND, 0)

        val dayMs = startOfDay.timeInMillis
        val weekMs = startOfWeek.timeInMillis

        val topApp = logsList
            .groupingBy { it.appLabel }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key
            ?: "-"

        LogStats(
            total = logsList.size,
            today = logsList.count { it.cancelledAt >= dayMs },
            thisWeek = logsList.count { it.cancelledAt >= weekMs },
            topAppLabel = topApp
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LogStats())

    fun clearAll() = viewModelScope.launch { repo.clearLogs() }
}
