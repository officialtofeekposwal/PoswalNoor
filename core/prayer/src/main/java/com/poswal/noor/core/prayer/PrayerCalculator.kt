package com.poswal.noor.core.prayer

import com.batoulapps.adhan2.CalculationMethod
import com.batoulapps.adhan2.Coordinates
import com.batoulapps.adhan2.Madhab
import com.batoulapps.adhan2.PrayerTimes
import com.batoulapps.adhan2.data.DateComponents
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

object PrayerCalculator {
    fun timesFor(date: LocalDate, settings: PrayerSettings): List<PrayerTime> {
        val method = when (settings.method) {
            Method.KARACHI -> CalculationMethod.KARACHI
            Method.MUSLIM_WORLD_LEAGUE -> CalculationMethod.MUSLIM_WORLD_LEAGUE
            Method.UMM_AL_QURA -> CalculationMethod.UMM_AL_QURA
            Method.EGYPTIAN -> CalculationMethod.EGYPTIAN
            Method.NORTH_AMERICA -> CalculationMethod.NORTH_AMERICA
        }
        val madhab = when (settings.asrSchool) {
            AsrSchool.STANDARD -> Madhab.SHAFI
            AsrSchool.HANAFI -> Madhab.HANAFI
        }
        val times = PrayerTimes(
            Coordinates(settings.latitude, settings.longitude),
            DateComponents(date.year, date.monthValue, date.dayOfMonth),
            method.parameters.copy(madhab = madhab)
        )
        val calculated = mapOf(
            Prayer.FAJR to times.fajr.toEpochMilliseconds(),
            Prayer.SUNRISE to times.sunrise.toEpochMilliseconds(),
            Prayer.DHUHR to times.dhuhr.toEpochMilliseconds(),
            Prayer.ASR to times.asr.toEpochMilliseconds(),
            Prayer.MAGHRIB to times.maghrib.toEpochMilliseconds(),
            Prayer.ISHA to times.isha.toEpochMilliseconds()
        )
        return Prayer.entries.map { prayer ->
            val adjustment = settings.adjustmentMinutes[prayer] ?: 0
            val time = Instant.ofEpochMilli(calculated.getValue(prayer)).plus(Duration.ofMinutes(adjustment.toLong()))
            PrayerTime(prayer, time)
        }
    }

    /** The first prayer after [now]. After Isha this is the next day's Fajr. */
    fun nextPrayer(now: Instant, zone: ZoneId, settings: PrayerSettings): PrayerTime {
        val today = now.atZone(zone).toLocalDate()
        // Yesterday is included because at high latitudes Isha can fall after midnight.
        return listOf(today.minusDays(1), today, today.plusDays(1))
            .asSequence()
            .flatMap { timesFor(it, settings).asSequence() }
            .first { it.prayer.isSalah && it.time.isAfter(now) }
    }

    /** Whole minutes left, rounded up so it never shows 0 before the time arrives. */
    fun minutesUntil(now: Instant, time: Instant): Long {
        val millis = Duration.between(now, time).toMillis()
        return if (millis <= 0) 0 else (millis + MILLIS_PER_MINUTE - 1) / MILLIS_PER_MINUTE
    }

    private const val MILLIS_PER_MINUTE = 60_000L
}
