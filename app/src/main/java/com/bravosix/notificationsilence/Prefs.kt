package com.bravosix.notificationsilence

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

// Extensión de nivel de paquete — un único DataStore por proceso
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ns_prefs")

class Prefs(private val context: Context) {

    companion object {
        val IS_PREMIUM = booleanPreferencesKey("is_premium")
        val TEMP_PREMIUM_UNTIL = longPreferencesKey("temp_premium_until")
        val REWARDED_DAY = stringPreferencesKey("rewarded_day")
        val REWARDED_COUNT = intPreferencesKey("rewarded_count")
    }

    val isPremium: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[IS_PREMIUM] ?: false
    }

    val tempPremiumUntil: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[TEMP_PREMIUM_UNTIL] ?: 0L
    }

    val rewardedCountToday: Flow<Int> = context.dataStore.data.map { prefs ->
        val today = LocalDate.now().toString()
        if ((prefs[REWARDED_DAY] ?: "") == today) prefs[REWARDED_COUNT] ?: 0 else 0
    }

    suspend fun setIsPremium(value: Boolean) {
        context.dataStore.edit { it[IS_PREMIUM] = value }
    }

    suspend fun grantTempPremiumByReward(hours: Int, maxAdsPerDay: Int): RewardGrantResult {
        var granted = false
        var until = 0L
        var countToday = 0

        context.dataStore.edit { prefs ->
            val today = LocalDate.now().toString()
            val storedDay = prefs[REWARDED_DAY] ?: ""
            var currentCount = if (storedDay == today) prefs[REWARDED_COUNT] ?: 0 else 0

            if (currentCount < maxAdsPerDay) {
                val now = System.currentTimeMillis()
                val currentUntil = (prefs[TEMP_PREMIUM_UNTIL] ?: 0L).coerceAtLeast(now)
                val nextUntil = currentUntil + hours * 60L * 60L * 1000L

                currentCount += 1
                prefs[REWARDED_DAY] = today
                prefs[REWARDED_COUNT] = currentCount
                prefs[TEMP_PREMIUM_UNTIL] = nextUntil

                granted = true
                until = nextUntil
                countToday = currentCount
            } else {
                granted = false
                until = prefs[TEMP_PREMIUM_UNTIL] ?: 0L
                countToday = currentCount
            }
        }

        return RewardGrantResult(
            granted = granted,
            premiumUntilMs = until,
            rewardedCountToday = countToday,
            maxAdsPerDay = maxAdsPerDay
        )
    }
}

data class RewardGrantResult(
    val granted: Boolean,
    val premiumUntilMs: Long,
    val rewardedCountToday: Int,
    val maxAdsPerDay: Int
)
