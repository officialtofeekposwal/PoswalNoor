package com.poswal.noor.core.data

import com.poswal.noor.core.prayer.AsrSchool
import com.poswal.noor.core.prayer.Method
import com.poswal.noor.core.prayer.Prayer
import com.poswal.noor.core.prayer.PrayerSettings
import java.util.Locale
import kotlin.math.roundToInt

/** [cityId] is null for a device location. */
data class Place(val cityId: String?, val latitude: Double, val longitude: Double, val zoneId: String)

data class UserSettings(
    val place: Place? = null,
    val method: Method = Method.KARACHI,
    val asrSchool: AsrSchool = AsrSchool.STANDARD,
    val hijriAdjustment: Int = 0,
    val adjustmentMinutes: Map<Prayer, Int> = emptyMap(),
    val alerts: Set<Prayer> = emptySet(),
    /** null follows the phone until the user picks Light or Dark. */
    val darkTheme: Boolean? = null,
    val onboarded: Boolean = false,
    val alertsPrompted: Boolean = false,
    /** Offline download may also use mobile data. Off means Wi-Fi (unmetered) only. */
    val allowMobileData: Boolean = false
) {
    fun prayerSettings(): PrayerSettings? = place?.let { PrayerSettings(it.latitude, it.longitude, method, asrSchool, adjustmentMinutes) }
}

/** Location is kept to two decimals (about 1 km). */
fun roundCoordinate(value: Double): Double = (value * 100).roundToInt() / 100.0

const val MAX_ADJUSTMENT_MINUTES = 30

/** Text forms for stored values. Unknown or damaged entries are dropped, never a crash. */
object SettingsCodec {
    inline fun <reified E : Enum<E>> enumOr(name: String?, fallback: E): E = enumValues<E>().firstOrNull { it.name == name } ?: fallback

    fun encodeAdjustments(values: Map<Prayer, Int>): String = values.filterValues { it != 0 }
        .entries
        .joinToString(",") { String.format(Locale.ROOT, "%s:%d", it.key.name, it.value) }

    fun decodeAdjustments(text: String?): Map<Prayer, Int> = text.orEmpty().split(",").mapNotNull { entry ->
        val prayer = Prayer.entries.firstOrNull { it.name == entry.substringBefore(":") }
        val minutes = entry.substringAfter(":", "").toIntOrNull()
        if (prayer == null || minutes == null) {
            null
        } else {
            prayer to minutes.coerceIn(-MAX_ADJUSTMENT_MINUTES, MAX_ADJUSTMENT_MINUTES)
        }
    }.toMap()

    fun encodeAlerts(values: Set<Prayer>): String = values.joinToString(",") { it.name }

    fun decodeAlerts(text: String?): Set<Prayer> =
        text.orEmpty().split(",").mapNotNull { name -> Prayer.entries.firstOrNull { it.name == name && it.isSalah } }.toSet()
}
