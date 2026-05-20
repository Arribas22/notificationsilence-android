package com.bravosix.notificationsilence.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Horario de bloqueo.
 *
 * [days] es una máscara de bits usando Calendar.DAY_OF_WEEK:
 *   bit 0 (1)  = Domingo  (Calendar.SUNDAY   = 1)
 *   bit 1 (2)  = Lunes    (Calendar.MONDAY   = 2)
 *   bit 2 (4)  = Martes   (Calendar.TUESDAY  = 3)
 *   bit 3 (8)  = Miércoles(Calendar.WEDNESDAY= 4)
 *   bit 4 (16) = Jueves   (Calendar.THURSDAY = 5)
 *   bit 5 (32) = Viernes  (Calendar.FRIDAY   = 6)
 *   bit 6 (64) = Sábado   (Calendar.SATURDAY = 7)
 *
 *   ALL_DAYS = 0b1111111 = 127
 */
@Entity(tableName = "schedules")
data class Schedule(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val label: String = "",
    val startHour: Int = 22,
    val startMinute: Int = 0,
    val endHour: Int = 8,
    val endMinute: Int = 0,
    val days: Int = ALL_DAYS,
    val isEnabled: Boolean = true
) {
    companion object {
        const val ALL_DAYS = 127       // 0b1111111
        const val WEEKDAYS = 62        // Mon–Fri: bits 1-5
        const val WEEKENDS = 65        // Sat+Sun:  bits 6+0
    }
}

/** Calcula si el instante actual cae dentro de este horario. */
fun Schedule.isActiveNow(): Boolean {
    val cal = java.util.Calendar.getInstance()
    val dayBit = 1 shl (cal.get(java.util.Calendar.DAY_OF_WEEK) - 1)
    if (days and dayBit == 0) return false

    val nowMinutes = cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 +
            cal.get(java.util.Calendar.MINUTE)
    val startMinutes = startHour * 60 + startMinute
    val endMinutes = endHour * 60 + endMinute

    return if (startMinutes <= endMinutes) {
        // Horario dentro del mismo día (ej. 09:00–17:00)
        nowMinutes in startMinutes..endMinutes
    } else {
        // Horario nocturno (ej. 22:00–08:00)
        nowMinutes >= startMinutes || nowMinutes <= endMinutes
    }
}

/** Devuelve los días activos como texto abreviado (ej. "L, M, X"). */
fun Schedule.daysLabel(): String {
    val names = listOf("D", "L", "M", "X", "J", "V", "S")
    val active = (0..6).filter { bit -> (days shr bit) and 1 == 1 }.map { names[it] }
    return if (active.size == 7) "Todos los días" else active.joinToString(", ")
}

/** Formato "22:00 – 08:00". */
fun Schedule.timeRangeLabel(): String =
    "%02d:%02d – %02d:%02d".format(startHour, startMinute, endHour, endMinute)
