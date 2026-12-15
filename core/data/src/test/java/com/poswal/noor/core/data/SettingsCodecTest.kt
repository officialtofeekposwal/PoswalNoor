package com.poswal.noor.core.data

import com.poswal.noor.core.prayer.Method
import com.poswal.noor.core.prayer.Prayer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SettingsCodecTest {
    @Test
    fun adjustmentsSurviveARoundTrip() {
        val values = mapOf(Prayer.FAJR to 2, Prayer.ISHA to -5)
        assertEquals(values, SettingsCodec.decodeAdjustments(SettingsCodec.encodeAdjustments(values + (Prayer.ASR to 0))))
    }

    @Test
    fun damagedValuesAreDropped() {
        assertEquals(mapOf(Prayer.ASR to 30), SettingsCodec.decodeAdjustments("X:1,FAJR,ASR:999,DHUHR:a"))
        assertEquals(emptyMap<Prayer, Int>(), SettingsCodec.decodeAdjustments(null))
        assertEquals(setOf(Prayer.FAJR), SettingsCodec.decodeAlerts("FAJR,SUNRISE,nope"))
        assertEquals(Method.EGYPTIAN, SettingsCodec.enumOr("nope", Method.EGYPTIAN))
    }

    @Test
    fun noPlaceMeansNoPrayerSettings() {
        assertNull(UserSettings().prayerSettings())
        assertEquals(28.61, roundCoordinate(28.613912), 0.0)
    }
}
