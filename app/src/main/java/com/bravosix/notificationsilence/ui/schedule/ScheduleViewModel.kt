package com.bravosix.notificationsilence.ui.schedule

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bravosix.notificationsilence.App
import com.bravosix.notificationsilence.data.model.Schedule
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ScheduleViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = (application as App).repository

    val schedules: StateFlow<List<Schedule>> = repo.schedules
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun save(schedule: Schedule) = viewModelScope.launch { repo.upsertSchedule(schedule) }

    fun delete(schedule: Schedule) = viewModelScope.launch { repo.deleteSchedule(schedule) }

    fun toggle(schedule: Schedule) = viewModelScope.launch {
        repo.upsertSchedule(schedule.copy(isEnabled = !schedule.isEnabled))
    }
}
