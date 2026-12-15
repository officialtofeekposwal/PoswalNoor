package com.poswal.noor.core.prayer

import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Compares with third-party timetables read on 2026-12-14 (truecalendar.com for Delhi and London, edarabia.com for Saudi Arabia, which matches Riyadh and not Makkah).
 * These are calculated tables, not official ones, rounded to the minute, so the tolerance is 3 minutes (one Riyadh Asr value differs by 3, the other 53 by 2 or less).
 */
class PublishedTimetableTest {
    private class Row(val date: LocalDate, vararg val times: String)

    private fun check(zone: String, settings: PrayerSettings, rows: List<Row>) {
        val prayers = listOf(Prayer.FAJR, Prayer.SUNRISE, Prayer.DHUHR, Prayer.ASR, Prayer.MAGHRIB, Prayer.ISHA)
        val problems = mutableListOf<String>()
        rows.forEach { row ->
            val calculated = PrayerCalculator.timesFor(row.date, settings).associate { it.prayer to it.time.atZone(ZoneId.of(zone)) }
            prayers.forEachIndexed { index, prayer ->
                val expected = row.date.atTime(LocalTime.parse(row.times[index])).atZone(ZoneId.of(zone))
                val minutes = Duration.between(expected, calculated.getValue(prayer)).abs().toMinutes()
                if (minutes > TOLERANCE) {
                    problems += "${row.date} $prayer expected ${row.times[index]} got ${calculated.getValue(prayer).toLocalTime()}"
                }
            }
        }
        assertTrue(problems.joinToString("; "), problems.isEmpty())
    }

    @Test
    fun delhiMwl() = check(
        "Asia/Kolkata",
        PrayerSettings(28.6139, 77.2090, Method.MUSLIM_WORLD_LEAGUE, AsrSchool.STANDARD),
        listOf(
            Row(LocalDate.of(2026, 12, 1), "05:33", "06:56", "12:10", "15:05", "17:25", "18:43"),
            Row(LocalDate.of(2026, 12, 15), "05:42", "07:06", "12:16", "15:08", "17:26", "18:46"),
            Row(LocalDate.of(2026, 12, 28), "05:48", "07:12", "12:22", "15:13", "17:32", "18:52")
        )
    )

    @Test
    fun londonMwl() = check(
        "Europe/London",
        PrayerSettings(51.5074, -0.1278, Method.MUSLIM_WORLD_LEAGUE, AsrSchool.STANDARD),
        listOf(
            Row(LocalDate.of(2026, 12, 1), "05:42", "07:43", "11:50", "13:38", "15:56", "17:51"),
            Row(LocalDate.of(2026, 12, 15), "05:55", "07:59", "11:56", "13:36", "15:52", "17:49"),
            Row(LocalDate.of(2026, 12, 28), "06:02", "08:06", "12:02", "13:41", "15:57", "17:55")
        )
    )

    @Test
    fun riyadhUmmAlQura() = check(
        "Asia/Riyadh",
        PrayerSettings(24.7136, 46.6753, Method.UMM_AL_QURA, AsrSchool.STANDARD),
        listOf(
            Row(LocalDate.of(2026, 12, 1), "04:59", "06:22", "11:44", "14:46", "17:05", "18:35"),
            Row(LocalDate.of(2026, 12, 15), "05:08", "06:31", "11:50", "14:49", "17:08", "18:38"),
            Row(LocalDate.of(2026, 12, 28), "05:14", "06:38", "11:56", "14:55", "17:15", "18:45")
        )
    )

    private companion object {
        const val TOLERANCE = 3L
    }
}
