package com.hotaro.mascot.utils

import com.hotaro.mascot.data.AlarmEntity
import java.util.Calendar

object AlarmUtils {

    private val dayMap = mapOf(
        // English legacy
        "Sun" to Calendar.SUNDAY,
        "Mon" to Calendar.MONDAY,
        "Tue" to Calendar.TUESDAY,
        "Wed" to Calendar.WEDNESDAY,
        "Thu" to Calendar.THURSDAY,
        "Fri" to Calendar.FRIDAY,
        "Sat" to Calendar.SATURDAY,
        // Turkish Stitch tags
        "Paz" to Calendar.SUNDAY,
        "Pzt" to Calendar.MONDAY,
        "Sal" to Calendar.TUESDAY,
        "Çar" to Calendar.WEDNESDAY,
        "Per" to Calendar.THURSDAY,
        "Cum" to Calendar.FRIDAY,
        "Cts" to Calendar.SATURDAY
    )

    fun isOneTime(daysOfWeek: String): Boolean {
        val normalized = daysOfWeek.trim()
        return normalized.isEmpty() ||
            normalized.equals("Never", ignoreCase = true) ||
            normalized.equals("Tek Seferlik", ignoreCase = true)
    }

    fun getNextTriggerTime(
        alarm: AlarmEntity,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, alarm.timeHour)
            set(Calendar.MINUTE, alarm.timeMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val normalized = alarm.daysOfWeek.trim()
        if (isOneTime(normalized) ||
            normalized.equals("Daily", ignoreCase = true) ||
            normalized.equals("Her Gün", ignoreCase = true)
        ) {
            if (calendar.timeInMillis <= nowMillis) {
                calendar.add(Calendar.DAY_OF_YEAR, 1)
            }
            return calendar.timeInMillis
        }

        val targetDays = mutableSetOf<Int>()
        when {
            normalized.equals("Mon-Fri", ignoreCase = true) ||
                normalized.equals("Hafta İçi", ignoreCase = true) -> {
                targetDays.addAll(
                    listOf(
                        Calendar.MONDAY,
                        Calendar.TUESDAY,
                        Calendar.WEDNESDAY,
                        Calendar.THURSDAY,
                        Calendar.FRIDAY
                    )
                )
            }
            normalized.equals("Sat-Sun", ignoreCase = true) ||
                normalized.equals("Hafta Sonu", ignoreCase = true) -> {
                targetDays.addAll(listOf(Calendar.SATURDAY, Calendar.SUNDAY))
            }
            else -> {
                normalized.split(",").map { it.trim() }.forEach { token ->
                    dayMap[token]?.let { targetDays.add(it) }
                }
            }
        }

        if (targetDays.isEmpty()) {
            if (calendar.timeInMillis <= nowMillis) {
                calendar.add(Calendar.DAY_OF_YEAR, 1)
            }
            return calendar.timeInMillis
        }

        for (i in 0..7) {
            val checkCalendar = (calendar.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, i)
            }
            if (targetDays.contains(checkCalendar.get(Calendar.DAY_OF_WEEK)) &&
                checkCalendar.timeInMillis > nowMillis
            ) {
                return checkCalendar.timeInMillis
            }
        }

        return calendar.timeInMillis
    }

    fun formatTimeUntilTr(
        targetTime: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): String {
        val diff = targetTime - nowMillis
        if (diff <= 60_000L) return "1 dk'dan az kaldı"

        val days = diff / (1000L * 60 * 60 * 24)
        val hours = (diff / (1000L * 60 * 60)) % 24
        val minutes = (diff / (1000L * 60)) % 60

        val parts = mutableListOf<String>()
        if (days > 0) parts.add("$days gün")
        if (hours > 0) parts.add("$hours sa")
        if (minutes > 0) parts.add("$minutes dk")
        return if (parts.isEmpty()) "1 dk'dan az kaldı" else parts.joinToString(" ") + " kaldı"
    }

    fun formatDaysSummaryTr(daysOfWeek: String): String {
        val normalized = daysOfWeek.trim()
        return when {
            isOneTime(normalized) -> "Tek Seferlik"
            normalized.equals("Daily", ignoreCase = true) || normalized.equals("Her Gün", ignoreCase = true) -> "Her Gün"
            normalized.equals("Mon-Fri", ignoreCase = true) || normalized.equals("Hafta İçi", ignoreCase = true) -> "Hafta İçi"
            normalized.equals("Sat-Sun", ignoreCase = true) || normalized.equals("Hafta Sonu", ignoreCase = true) -> "Hafta Sonu"
            else -> normalized
        }
    }
}