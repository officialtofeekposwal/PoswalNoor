package com.poswal.noor.core.data

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.poswal.noor.core.prayer.AsrSchool
import com.poswal.noor.core.prayer.HijriCalendar
import com.poswal.noor.core.prayer.Method
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsFile by preferencesDataStore(
    name = "settings",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

/** Settings stay on the device; backup rules include only user.db. */
class SettingsStore(context: Context) {
    private val store = context.applicationContext.settingsFile

    val settings: Flow<UserSettings> = store.data.map(::read)

    suspend fun update(change: (UserSettings) -> UserSettings) {
        store.edit { write(it, change(read(it))) }
    }

    private fun read(prefs: Preferences): UserSettings {
        val latitude = prefs[LATITUDE]
        val longitude = prefs[LONGITUDE]
        val zone = prefs[ZONE]
        return UserSettings(
            place = if (latitude != null && longitude != null && zone != null) {
                Place(prefs[CITY], latitude, longitude, zone)
            } else {
                null
            },
            method = SettingsCodec.enumOr(prefs[METHOD], Method.KARACHI),
            asrSchool = SettingsCodec.enumOr(prefs[ASR], AsrSchool.STANDARD),
            hijriAdjustment = (prefs[HIJRI] ?: 0).coerceIn(HijriCalendar.ADJUSTMENT_RANGE),
            adjustmentMinutes = SettingsCodec.decodeAdjustments(prefs[ADJUSTMENTS]),
            alerts = SettingsCodec.decodeAlerts(prefs[ALERTS]),
            darkTheme = prefs[DARK],
            // People who set a place before this setting existed have already started.
            onboarded = prefs[ONBOARDED] ?: (latitude != null),
            alertsPrompted = prefs[ALERTS_PROMPTED] ?: false,
            allowMobileData = prefs[MOBILE_DATA] ?: false
        )
    }

    private fun write(prefs: MutablePreferences, value: UserSettings) {
        val place = value.place
        if (place == null) {
            listOf(CITY, LATITUDE, LONGITUDE, ZONE).forEach { prefs.remove(it) }
        } else {
            if (place.cityId == null) prefs.remove(CITY) else prefs[CITY] = place.cityId
            prefs[LATITUDE] = place.latitude
            prefs[LONGITUDE] = place.longitude
            prefs[ZONE] = place.zoneId
        }
        prefs[METHOD] = value.method.name
        prefs[ASR] = value.asrSchool.name
        prefs[HIJRI] = value.hijriAdjustment
        prefs[ADJUSTMENTS] = SettingsCodec.encodeAdjustments(value.adjustmentMinutes)
        prefs[ALERTS] = SettingsCodec.encodeAlerts(value.alerts)
        if (value.darkTheme == null) prefs.remove(DARK) else prefs[DARK] = value.darkTheme
        prefs[ONBOARDED] = value.onboarded
        prefs[ALERTS_PROMPTED] = value.alertsPrompted
        prefs[MOBILE_DATA] = value.allowMobileData
    }

    private companion object {
        val CITY = stringPreferencesKey("city")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val ZONE = stringPreferencesKey("zone")
        val METHOD = stringPreferencesKey("method")
        val ASR = stringPreferencesKey("asr")
        val HIJRI = intPreferencesKey("hijri")
        val ADJUSTMENTS = stringPreferencesKey("adjustments")
        val ALERTS = stringPreferencesKey("alerts")
        val DARK = booleanPreferencesKey("dark")
        val ONBOARDED = booleanPreferencesKey("onboarded")
        val ALERTS_PROMPTED = booleanPreferencesKey("alerts_prompted")
        val MOBILE_DATA = booleanPreferencesKey("mobile_data")
    }
}
