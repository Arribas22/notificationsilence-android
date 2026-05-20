package com.bravosix.notificationsilence

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary          = Color(0xFF9575CD),   // Deep Purple 300
    onPrimary        = Color(0xFF1A0050),
    primaryContainer = Color(0xFF4527A0),
    onPrimaryContainer = Color(0xFFEDE7F6),
    secondary        = Color(0xFF80CBC4),   // Teal 200
    background       = Color(0xFF0F0F17),
    surface          = Color(0xFF1C1B2E),
    surfaceVariant   = Color(0xFF2A2840),
    onSurface        = Color(0xFFE8E5F0),
    onSurfaceVariant = Color(0xFFB0ACC8),
    outline          = Color(0xFF5A5870),
    error            = Color(0xFFCF6679),
)

@Composable
fun NotificationSilenceTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = content
    )
}
