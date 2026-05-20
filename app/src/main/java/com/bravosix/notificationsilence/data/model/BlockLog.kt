package com.bravosix.notificationsilence.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entrada de registro: notificación que fue bloqueada.
 */
@Entity(tableName = "block_logs")
data class BlockLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val packageName: String,
    val appLabel: String,
    val cancelledAt: Long = System.currentTimeMillis()
)
