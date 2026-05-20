package com.bravosix.notificationsilence.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * App que el usuario quiere silenciar durante los horarios activos.
 */
@Entity(tableName = "blocked_apps")
data class BlockedApp(
    @PrimaryKey
    val packageName: String,
    val label: String,
    val isEnabled: Boolean = true
)
