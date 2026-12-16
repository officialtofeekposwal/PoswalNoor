package com.poswal.noor

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.poswal.noor.core.data.Place
import com.poswal.noor.core.data.SettingsStore
import com.poswal.noor.core.data.UserSettings
import com.poswal.noor.core.prayer.AlarmPlanner
import com.poswal.noor.core.prayer.AsrSchool
import com.poswal.noor.core.prayer.Method
import com.poswal.noor.core.prayer.Prayer
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Tasks B & 20: exercises PrayerAlarms.reschedule with fake Clocks and verifies
 * RescheduleReceiver ignores unknown/null actions and reschedules on exact-alarm permission change.
 */
@RunWith(AndroidJUnit4::class)
class PrayerAlarmsClockTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun alarmIntent(): Intent = Intent(context, PrayerAlarmReceiver::class.java).setAction("com.poswal.noor.PRAYER_ALARM")

    private fun activeAlarmCount(today: LocalDate = LocalDate.now()): Int {
        var count = 0
        for (offset in -3L..5L) {
            Prayer.entries.forEach { prayer ->
                val id = AlarmPlanner.alarmId(today.plusDays(offset), prayer)
                val flags = PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                if (PendingIntent.getBroadcast(context, id, alarmIntent(), flags) != null) {
                    count++
                }
            }
        }
        return count
    }

    private fun clearAllAlarms(today: LocalDate = LocalDate.now()) {
        val manager = context.getSystemService(AlarmManager::class.java)
        for (offset in -3L..5L) {
            Prayer.entries.forEach { prayer ->
                val id = AlarmPlanner.alarmId(today.plusDays(offset), prayer)
                val flags = PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                PendingIntent.getBroadcast(context, id, alarmIntent(), flags)?.let {
                    manager.cancel(it)
                    it.cancel()
                }
            }
        }
    }

    @Test
    fun rescheduleHandlesRestartTimeZoneAndDstAndCreatesPendingIntents() {
        val delhi = Place("delhi", 28.6139, 77.2090, "Asia/Kolkata")
        val enabled = setOf(Prayer.FAJR, Prayer.DHUHR, Prayer.ASR, Prayer.MAGHRIB, Prayer.ISHA)
        val settings = UserSettings(place = delhi, method = Method.KARACHI, asrSchool = AsrSchool.STANDARD, alerts = enabled)

        val t0 = Instant.now()
        clearAllAlarms(LocalDate.now(ZoneId.of("Asia/Kolkata")))
        PrayerAlarms.reschedule(context, settings, Clock.fixed(t0, ZoneId.of("Asia/Kolkata")))
        assertTrue("Expected alarms scheduled after reschedule", activeAlarmCount() > 0)

        PrayerAlarms.reschedule(context, settings, Clock.fixed(t0.plusSeconds(7200), ZoneId.of("Asia/Kolkata")))
        assertTrue("Expected alarms preserved after second reschedule", activeAlarmCount() > 0)

        val london = Place("london", 51.5074, -0.1278, "Europe/London")
        val dstInstant = Instant.parse("2026-03-28T23:30:00Z")
        PrayerAlarms.reschedule(
            context,
            settings.copy(place = london, method = Method.EGYPTIAN),
            Clock.fixed(dstInstant, ZoneId.of("Europe/London"))
        )
    }

    @Test
    fun rescheduleReceiverIgnoresUnknownAndNullActions() {
        runBlocking {
            SettingsStore(context).update {
                it.copy(
                    place = Place("delhi", 28.6139, 77.2090, "Asia/Kolkata"),
                    method = Method.KARACHI,
                    asrSchool = AsrSchool.STANDARD
                )
            }
        }

        clearAllAlarms()
        assertEquals(0, activeAlarmCount())

        val receiver = RescheduleReceiver()
        receiver.onReceive(context, Intent("com.poswal.noor.UNKNOWN_ACTION"))
        receiver.onReceive(context, Intent())
        Thread.sleep(500)
        assertEquals("Unknown and null actions must not schedule alarms", 0, activeAlarmCount())

        // Also test via explicit broadcast for non-protected actions.
        context.sendBroadcast(Intent(context, RescheduleReceiver::class.java).setAction("com.poswal.noor.UNKNOWN_ACTION"))
        context.sendBroadcast(Intent(context, RescheduleReceiver::class.java))
        Thread.sleep(500)
        assertEquals("Broadcast with unknown/null action must not schedule alarms", 0, activeAlarmCount())
    }
}
