package com.poswal.noor.feature.home

import com.poswal.noor.core.prayer.Prayer
import com.poswal.noor.core.prayer.PrayerCalculator
import com.poswal.noor.core.prayer.PrayerSettings
import com.poswal.noor.core.prayer.PrayerTime
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class HomeUiState(
    val city: String,
    val date: LocalDate,
    val zone: ZoneId,
    val settings: PrayerSettings,
    val today: List<PrayerTime>,
    val nextPrayer: Prayer,
    val nextTime: Instant,
    val minutesLeft: Long,
    val hijriAdjustment: Int = 0
)

fun homeUiState(now: Instant, city: String, zone: ZoneId, settings: PrayerSettings, hijriAdjustment: Int = 0): HomeUiState {
    val date = now.atZone(zone).toLocalDate()
    val next = PrayerCalculator.nextPrayer(now, zone, settings)
    return HomeUiState(
        city = city,
        date = date,
        zone = zone,
        settings = settings,
        today = PrayerCalculator.timesFor(date, settings),
        nextPrayer = next.prayer,
        nextTime = next.time,
        minutesLeft = PrayerCalculator.minutesUntil(now, next.time),
        hijriAdjustment = hijriAdjustment
    )
}
