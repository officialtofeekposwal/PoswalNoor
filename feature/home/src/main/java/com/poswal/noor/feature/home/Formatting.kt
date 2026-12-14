package com.poswal.noor.feature.home

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import com.poswal.noor.core.prayer.AsrSchool
import com.poswal.noor.core.prayer.Method
import com.poswal.noor.core.prayer.Prayer
import com.poswal.noor.core.prayer.PrayerSettings
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField

@Composable
internal fun prayerName(prayer: Prayer): String = stringResource(
    when (prayer) {
        Prayer.FAJR -> R.string.prayer_fajr
        Prayer.SUNRISE -> R.string.prayer_sunrise
        Prayer.DHUHR -> R.string.prayer_dhuhr
        Prayer.ASR -> R.string.prayer_asr
        Prayer.MAGHRIB -> R.string.prayer_maghrib
        Prayer.ISHA -> R.string.prayer_isha
    }
)

@Composable
internal fun clockTime(time: Instant, zone: ZoneId): String {
    val pattern = if (DateFormat.is24HourFormat(LocalContext.current)) "HH:mm" else "h:mm a"
    return DateTimeFormatter.ofPattern(pattern).format(time.atZone(zone))
}

/** Calculated (Umm al-Qura based) date. Local moon sighting can differ. */
@Composable
internal fun hijriDate(date: LocalDate): String {
    val hijri = HijrahDate.from(date)
    val months = stringArrayResource(R.array.hijri_months)
    return stringResource(
        R.string.hijri_date,
        hijri.get(ChronoField.DAY_OF_MONTH),
        months[hijri.get(ChronoField.MONTH_OF_YEAR) - 1],
        hijri.get(ChronoField.YEAR_OF_ERA)
    )
}

@Composable
internal fun timeLeft(minutes: Long): String {
    val hours = (minutes / 60).toInt()
    val rest = (minutes % 60).toInt()
    return if (hours > 0) {
        stringResource(R.string.time_left_hours, hours, rest)
    } else {
        stringResource(R.string.time_left_minutes, rest)
    }
}

@Composable
internal fun settingsSummary(settings: PrayerSettings): String {
    val method = stringResource(
        when (settings.method) {
            Method.KARACHI -> R.string.method_karachi
            Method.MUSLIM_WORLD_LEAGUE -> R.string.method_mwl
            Method.UMM_AL_QURA -> R.string.method_umm_al_qura
            Method.EGYPTIAN -> R.string.method_egyptian
            Method.NORTH_AMERICA -> R.string.method_north_america
        }
    )
    val asr = stringResource(
        when (settings.asrSchool) {
            AsrSchool.STANDARD -> R.string.asr_standard
            AsrSchool.HANAFI -> R.string.asr_hanafi
        }
    )
    return stringResource(R.string.settings_summary, method, asr)
}
