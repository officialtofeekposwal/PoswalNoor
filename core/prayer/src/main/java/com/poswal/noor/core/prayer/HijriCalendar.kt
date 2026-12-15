package com.poswal.noor.core.prayer

import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

data class HijriDay(val year: Int, val month: Int, val day: Int)

/** Calculated Umm al-Qura date. The user can shift it to match local moon sighting. */
object HijriCalendar {
    val ADJUSTMENT_RANGE = -1..1

    fun dayFor(date: LocalDate, adjustmentDays: Int = 0): HijriDay {
        require(adjustmentDays in ADJUSTMENT_RANGE) { "Adjustment must be in $ADJUSTMENT_RANGE" }
        val hijri = HijrahDate.from(date.plusDays(adjustmentDays.toLong()))
        return HijriDay(
            hijri.get(ChronoField.YEAR_OF_ERA),
            hijri.get(ChronoField.MONTH_OF_YEAR),
            hijri.get(ChronoField.DAY_OF_MONTH)
        )
    }
}
