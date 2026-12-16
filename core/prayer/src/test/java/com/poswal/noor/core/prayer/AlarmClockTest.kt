package com.poswal.noor.core.prayer

import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Task 20: fake Clock tests for restart, time change, timezone change, and DST. */
class AlarmClockTest {
    private val settings = PrayerSettings(28.6139, 77.2090, Method.KARACHI, AsrSchool.STANDARD)

    private fun planWith(clock: Clock, zone: ZoneId): List<PlannedAlarm> = AlarmPlanner.plan(
        now = clock.instant(),
        zone = zone,
        enabled = setOf(Prayer.FAJR, Prayer.DHUHR, Prayer.ASR, Prayer.MAGHRIB, Prayer.ISHA)
    ) { date -> PrayerCalculator.timesFor(date, settings) }

    @Test
    fun restartRebuilds48HourWindowWithoutDuplicates() {
        val zone = ZoneId.of("Asia/Kolkata")
        val t0 = Instant.parse("2026-12-16T06:00:00Z")
        val first = planWith(Clock.fixed(t0, zone), zone)
        val afterRestart = planWith(Clock.fixed(t0.plus(Duration.ofHours(2)), zone), zone)

        assertEquals(first.size, first.map { it.id }.toSet().size)
        assertEquals(afterRestart.size, afterRestart.map { it.id }.toSet().size)
        val overlap = afterRestart.filter { a -> first.any { it.time == a.time } }
        assertTrue(overlap.isNotEmpty())
        assertTrue(overlap.all { it in first })
    }

    @Test
    fun timeChangeShiftsWindowAndCancelsOldWindow() {
        val zone = ZoneId.of("Asia/Kolkata")
        val before = planWith(Clock.fixed(Instant.parse("2026-12-16T06:00:00Z"), zone), zone)
        val jumped = planWith(Clock.fixed(Instant.parse("2026-12-19T06:00:00Z"), zone), zone)

        assertTrue(before.none { it in jumped })
        assertTrue(jumped.all { it.time > Instant.parse("2026-12-19T06:00:00Z") })
    }

    @Test
    fun timezoneAndDstChangePreserveValid48HourWindow() {
        val london = ZoneId.of("Europe/London")
        // Spring forward DST weekend in London (2026-03-29).
        val dstInstant = Instant.parse("2026-03-28T23:30:00Z")
        val londonAlarms = planWith(Clock.fixed(dstInstant, london), london)
        assertEquals(10, londonAlarms.size)
        assertTrue(londonAlarms.all { it.time > dstInstant && it.time <= dstInstant.plus(Duration.ofHours(48)) })
        assertEquals(londonAlarms.sortedBy { it.time }, londonAlarms)

        // Switching timezone to New York at the same instant.
        val ny = ZoneId.of("America/New_York")
        val nyAlarms = planWith(Clock.fixed(dstInstant, ny), ny)
        assertTrue(nyAlarms.all { it.time > dstInstant && it.time <= dstInstant.plus(Duration.ofHours(48)) })
        assertEquals(nyAlarms.size, nyAlarms.map { it.id }.toSet().size)
    }
}
