package com.poswal.noor.core.prayer

import java.time.Instant

/** SUNRISE is shown in the list but is not a prayer. */
enum class Prayer(val isSalah: Boolean = true) {
    FAJR,
    SUNRISE(isSalah = false),
    DHUHR,
    ASR,
    MAGHRIB,
    ISHA
}

enum class Method {
    KARACHI,
    MUSLIM_WORLD_LEAGUE,
    UMM_AL_QURA,
    EGYPTIAN,
    NORTH_AMERICA
}

enum class AsrSchool {
    STANDARD,
    HANAFI
}

data class PrayerSettings(
    val latitude: Double,
    val longitude: Double,
    val method: Method,
    val asrSchool: AsrSchool,
    val adjustmentMinutes: Map<Prayer, Int> = emptyMap()
)

data class PrayerTime(val prayer: Prayer, val time: Instant)
