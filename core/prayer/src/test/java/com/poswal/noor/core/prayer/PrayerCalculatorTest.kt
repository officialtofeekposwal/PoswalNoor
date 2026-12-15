package com.poswal.noor.core.prayer

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Behaviour tests. Comparison with published timetables is still to be added. */
class PrayerCalculatorTest {
    private val zone = ZoneId.of("Asia/Kolkata")
    private val date = LocalDate.of(2026, 12, 14)
    private val delhi = PrayerSettings(28.6139, 77.2090, Method.KARACHI, AsrSchool.STANDARD)

    private fun timeOf(prayer: Prayer, settings: PrayerSettings = delhi, day: LocalDate = date): Instant =
        PrayerCalculator.timesFor(day, settings).first { it.prayer == prayer }.time

    @Test
    fun timesAreInOrder() {
        val times = PrayerCalculator.timesFor(date, delhi).map { it.time }
        assertEquals(Prayer.entries.size, times.size)
        assertEquals(times.sorted(), times)
    }

    @Test
    fun delhiDhuhrIsAroundMidday() {
        val dhuhr = timeOf(Prayer.DHUHR).atZone(zone).toLocalTime()
        assertTrue("Dhuhr was $dhuhr", dhuhr.isAfter(LocalTime.of(12, 0)) && dhuhr.isBefore(LocalTime.of(12, 40)))
    }

    @Test
    fun hanafiAsrIsLater() {
        val hanafi = delhi.copy(asrSchool = AsrSchool.HANAFI)
        assertTrue(timeOf(Prayer.ASR, hanafi).isAfter(timeOf(Prayer.ASR)))
    }

    @Test
    fun adjustmentMovesOnlyThatPrayer() {
        val adjusted = delhi.copy(adjustmentMinutes = mapOf(Prayer.FAJR to 3))
        assertEquals(Duration.ofMinutes(3), Duration.between(timeOf(Prayer.FAJR), timeOf(Prayer.FAJR, adjusted)))
        assertEquals(timeOf(Prayer.ISHA), timeOf(Prayer.ISHA, adjusted))
    }

    @Test
    fun sunriseIsNeverTheNextPrayer() {
        val justAfterFajr = timeOf(Prayer.FAJR).plusSeconds(1)
        assertEquals(Prayer.DHUHR, PrayerCalculator.nextPrayer(justAfterFajr, zone, delhi).prayer)
    }

    @Test
    fun afterIshaComesTomorrowsFajr() {
        val next = PrayerCalculator.nextPrayer(timeOf(Prayer.ISHA).plusSeconds(1), zone, delhi)
        assertEquals(Prayer.FAJR, next.prayer)
        assertEquals(timeOf(Prayer.FAJR, day = date.plusDays(1)), next.time)
    }

    @Test
    fun minutesAreRoundedUp() {
        val now = Instant.parse("2026-12-14T06:00:00Z")
        assertEquals(1L, PrayerCalculator.minutesUntil(now, now.plusSeconds(1)))
        assertEquals(2L, PrayerCalculator.minutesUntil(now, now.plusSeconds(61)))
        assertEquals(0L, PrayerCalculator.minutesUntil(now, now.minusSeconds(5)))
    }
}
