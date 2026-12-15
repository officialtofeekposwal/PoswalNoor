package com.poswal.noor.core.prayer

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** [id] depends only on the calculation date and prayer, so scheduling again replaces instead of duplicating. */
data class PlannedAlarm(val id: Int, val prayer: Prayer, val time: Instant)

object AlarmPlanner {
    val WINDOW: Duration = Duration.ofHours(48)

    fun plan(now: Instant, zone: ZoneId, enabled: Set<Prayer>, timesFor: (LocalDate) -> List<PrayerTime>): List<PlannedAlarm> {
        val today = now.atZone(zone).toLocalDate()
        val end = now.plus(WINDOW)
        // Yesterday is included because at high latitudes Isha can fall after midnight.
        return (-1L..3L)
            .map { today.plusDays(it) }
            .flatMap { date ->
                timesFor(date)
                    .filter { it.prayer.isSalah && it.prayer in enabled && it.time > now && it.time <= end }
                    .map { PlannedAlarm(alarmId(date, it.prayer), it.prayer, it.time) }
            }
            .sortedBy { it.time }
    }

    fun alarmId(date: LocalDate, prayer: Prayer): Int = Math.toIntExact(date.toEpochDay() * 10 + prayer.ordinal)
}
