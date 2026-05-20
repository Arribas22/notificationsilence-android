package com.bravosix.notificationsilence.data.model

import android.content.pm.ApplicationInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blocked_categories")
data class BlockedCategory(
    @PrimaryKey
    val key: String,
    val label: String,
    val isEnabled: Boolean = true
)

object CategoryKeys {
    const val SOCIAL = "social"
    const val GAMES = "games"
    const val WORK = "work"
    const val OTHER = "other"
}

fun keyToCategoryLabel(key: String): String = when (key) {
    CategoryKeys.SOCIAL -> "Social"
    CategoryKeys.GAMES -> "Juegos"
    CategoryKeys.WORK -> "Trabajo"
    else -> "Otras"
}

fun appCategoryToKey(category: Int): String = when (category) {
    ApplicationInfo.CATEGORY_SOCIAL -> CategoryKeys.SOCIAL
    ApplicationInfo.CATEGORY_GAME -> CategoryKeys.GAMES
    ApplicationInfo.CATEGORY_PRODUCTIVITY,
    ApplicationInfo.CATEGORY_NEWS,
    ApplicationInfo.CATEGORY_MAPS -> CategoryKeys.WORK
    else -> CategoryKeys.OTHER
}
