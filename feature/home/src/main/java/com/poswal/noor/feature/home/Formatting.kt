package com.poswal.noor.feature.home

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import com.poswal.noor.core.prayer.AsrSchool
import com.poswal.noor.core.prayer.HijriCalendar
import com.poswal.noor.core.prayer.Method
import com.poswal.noor.core.prayer.Prayer
import com.poswal.noor.core.prayer.PrayerSettings
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun prayerNameRes(prayer: Prayer): Int = when (prayer) {
    Prayer.FAJR -> R.string.prayer_fajr
    Prayer.SUNRISE -> R.string.prayer_sunrise
    Prayer.DHUHR -> R.string.prayer_dhuhr
    Prayer.ASR -> R.string.prayer_asr
    Prayer.MAGHRIB -> R.string.prayer_maghrib
    Prayer.ISHA -> R.string.prayer_isha
}

@Composable
internal fun prayerName(prayer: Prayer): String = stringResource(prayerNameRes(prayer))

@Composable
internal fun clockTime(time: Instant, zone: ZoneId): String {
    val pattern = if (DateFormat.is24HourFormat(LocalContext.current)) "HH:mm" else "h:mm a"
    return DateTimeFormatter.ofPattern(pattern).format(time.atZone(zone))
}

/** Calculated (Umm al-Qura based) date. Local moon sighting can differ. */
@Composable
internal fun hijriDate(date: LocalDate, adjustmentDays: Int): String {
    val hijri = HijriCalendar.dayFor(date, adjustmentDays)
    val months = stringArrayResource(R.array.hijri_months)
    return stringResource(R.string.hijri_date, hijri.day, months[hijri.month - 1], hijri.year)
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

internal fun methodNameRes(method: Method): Int = when (method) {
    Method.KARACHI -> R.string.method_karachi
    Method.MUSLIM_WORLD_LEAGUE -> R.string.method_mwl
    Method.UMM_AL_QURA -> R.string.method_umm_al_qura
    Method.EGYPTIAN -> R.string.method_egyptian
    Method.NORTH_AMERICA -> R.string.method_north_america
}

internal fun asrNameRes(school: AsrSchool): Int = when (school) {
    AsrSchool.STANDARD -> R.string.asr_standard
    AsrSchool.HANAFI -> R.string.asr_hanafi
}

@Composable
internal fun settingsSummary(settings: PrayerSettings): String = stringResource(
    R.string.settings_summary,
    stringResource(methodNameRes(settings.method)),
    stringResource(asrNameRes(settings.asrSchool))
)
