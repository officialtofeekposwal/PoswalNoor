package com.poswal.noor.core.prayer

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AlarmPlannerTest {
    private val zone = ZoneOffset.UTC
    private val now = Instant.parse("2026-12-15T12:00:00Z")

    // Made-up timetable: the same clock times every day.
    private fun times(date: LocalDate): List<PrayerTime> = Prayer.entries.mapIndexed { index, prayer ->
        PrayerTime(prayer, date.atTime(listOf(5, 7, 12, 15, 18, 20)[index], 0).toInstant(zone))
    }

    private fun plan(enabled: Set<Prayer> = Prayer.entries.toSet(), at: Instant = now) = AlarmPlanner.plan(at, zone, enabled, ::times)

    @Test
    fun coversOnlyTheNext48Hours() {
        val alarms = plan()
        assertEquals(10, alarms.size)
        assertTrue(alarms.all { it.time > now && it.time <= now.plus(Duration.ofHours(48)) })
        assertEquals(alarms.sortedBy { it.time }, alarms)
    }

    @Test
    fun neverAlarmsSunriseOrDisabledPrayers() {
        assertTrue(plan().none { it.prayer == Prayer.SUNRISE })
        assertEquals(setOf(Prayer.FAJR), plan(setOf(Prayer.FAJR)).map { it.prayer }.toSet())
        assertTrue(plan(emptySet()).isEmpty())
    }

    @Test
    fun replanningKeepsTheSameIds() {
        val first = plan()
        val later = plan(at = now.plusSeconds(3600 * 4))
        val common = later.filter { alarm -> first.any { it.time == alarm.time } }
        assertTrue(common.isNotEmpty())
        assertTrue(common.all { it in first })
        assertEquals(first.size, first.map { it.id }.toSet().size)
    }

    @Test
    fun keepsYesterdaysIshaThatFallsAfterMidnight() {
        val afterMidnight = Instant.parse("2026-12-15T00:10:00Z")
        val alarms = AlarmPlanner.plan(afterMidnight, zone, setOf(Prayer.ISHA)) { date ->
            listOf(PrayerTime(Prayer.ISHA, date.plusDays(1).atTime(0, 30).toInstant(zone)))
        }
        assertEquals(Instant.parse("2026-12-15T00:30:00Z"), alarms.first().time)
    }
}
