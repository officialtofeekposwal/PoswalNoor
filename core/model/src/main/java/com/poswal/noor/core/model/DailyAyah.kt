package com.poswal.noor.core.model

import java.time.LocalDate

/**
 * The daily ayah depends only on the date, so it needs no network to choose and is the same all day.
 * Stepping by 1009 (a prime that shares no factor with 6,236 = 2 x 2 x 1559) spreads the ayahs
 * and shows every ayah once before any repeats.
 */
object DailyAyah {
    private const val STEP = 1009L

    fun refFor(date: LocalDate): AyahRef {
        val position = (date.toEpochDay() * STEP).mod(QuranIndex.totalAyahs.toLong()).toInt()
        return QuranIndex.ayahAt(position)
    }
}
