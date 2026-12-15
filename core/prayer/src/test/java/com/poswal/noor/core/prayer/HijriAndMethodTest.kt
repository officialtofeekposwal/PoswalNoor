package com.poswal.noor.core.prayer

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class HijriAndMethodTest {
    private val date = LocalDate.of(2026, 12, 15)

    @Test
    fun adjustmentShiftsByOneDay() {
        assertEquals(HijriCalendar.dayFor(date.plusDays(1)), HijriCalendar.dayFor(date, 1))
        assertEquals(HijriCalendar.dayFor(date.minusDays(1)), HijriCalendar.dayFor(date, -1))
        assertThrows(IllegalArgumentException::class.java) { HijriCalendar.dayFor(date, 2) }
    }

    @Test
    fun countryPicksAMethod() {
        assertEquals(Method.KARACHI, MethodDefaults.forCountry("in"))
        assertEquals(Method.UMM_AL_QURA, MethodDefaults.forCountry("SA"))
        assertEquals(Method.MUSLIM_WORLD_LEAGUE, MethodDefaults.forCountry("GB"))
        assertEquals(Method.MUSLIM_WORLD_LEAGUE, MethodDefaults.forCountry(""))
    }
}
