package com.poswal.noor.core.model

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyAyahTest {
    @Test
    fun cyclesThroughAll6236AyahsWithoutRepeatingUntilDay6236() {
        val start = LocalDate.of(2026, 1, 1)
        val seen = HashSet<AyahRef>(QuranIndex.totalAyahs)
        for (day in 0L until QuranIndex.totalAyahs.toLong()) {
            val ref = DailyAyah.refFor(start.plusDays(day))
            assertTrue("Invalid ref $ref on day $day", QuranIndex.isValid(ref))
            seen.add(ref)
        }
        assertEquals(QuranIndex.totalAyahs, seen.size)
        assertEquals(DailyAyah.refFor(start), DailyAyah.refFor(start.plusDays(QuranIndex.totalAyahs.toLong())))
    }

    @Test
    fun isDeterministicAndHandlesPreEpochAndFutureDates() {
        val date = LocalDate.of(2026, 12, 17)
        assertEquals(DailyAyah.refFor(date), DailyAyah.refFor(date))

        val preEpoch = LocalDate.of(1969, 12, 31)
        val earlier = LocalDate.of(1969, 1, 1)
        val future = LocalDate.of(2100, 12, 31)
        assertTrue(QuranIndex.isValid(DailyAyah.refFor(preEpoch)))
        assertTrue(QuranIndex.isValid(DailyAyah.refFor(earlier)))
        assertTrue(QuranIndex.isValid(DailyAyah.refFor(future)))
    }
}
