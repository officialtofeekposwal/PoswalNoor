package com.poswal.noor

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.poswal.noor.core.data.SettingsStore
import com.poswal.noor.core.data.UserSettings
import com.poswal.noor.core.prayer.AlarmPlanner
import com.poswal.noor.core.prayer.Prayer
import com.poswal.noor.core.prayer.PrayerCalculator
import com.poswal.noor.feature.home.prayerNameRes
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private const val ACTION_PRAYER = "com.poswal.noor.PRAYER_ALARM"
private const val EXTRA_PRAYER = "prayer"
private const val CHANNEL = "prayer_alerts"
private const val TEST_ALARM_ID = 1
private const val TEST_DELAY_MS = 10_000L

/** The same actions as the receiver's intent filter in AndroidManifest.xml. Keep the two lists equal. */
private val RESCHEDULE_ACTIONS = setOf(
    Intent.ACTION_BOOT_COMPLETED,
    Intent.ACTION_MY_PACKAGE_REPLACED,
    Intent.ACTION_TIME_CHANGED,
    Intent.ACTION_TIMEZONE_CHANGED,
    AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED
)

/** True only for the five system actions above; null and every other action are ignored. */
internal fun shouldReschedule(action: String?): Boolean = action in RESCHEDULE_ACTIONS

/** Schedules the next 48 hours. Every run first clears its own earlier alarms, so it is safe to repeat. */
object PrayerAlarms {
    fun canBeExact(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

    /** [clock] is only replaced by tests, so alarms can be planned for any moment without waiting. */
    fun reschedule(context: Context, settings: UserSettings, clock: Clock = Clock.systemDefaultZone()) {
        cancelAll(context, LocalDate.now(clock))
        val place = settings.place ?: return
        val prayerSettings = settings.prayerSettings() ?: return
        AlarmPlanner.plan(clock.instant(), ZoneId.of(place.zoneId), settings.alerts) { PrayerCalculator.timesFor(it, prayerSettings) }
            .forEach { set(context, it.id, it.prayer, it.time.toEpochMilli()) }
    }

    fun test(context: Context, clock: Clock = Clock.systemDefaultZone()) {
        set(context, TEST_ALARM_ID, Prayer.FAJR, clock.millis() + TEST_DELAY_MS)
    }

    private fun set(context: Context, id: Int, prayer: Prayer, atMillis: Long) {
        val manager = context.getSystemService(AlarmManager::class.java)
        val intent = intent(context).putExtra(EXTRA_PRAYER, prayer.name)
        val pending = PendingIntent.getBroadcast(context, id, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        if (canBeExact(context)) {
            manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pending)
        } else {
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pending)
        }
    }

    private fun cancelAll(context: Context, today: LocalDate) {
        val manager = context.getSystemService(AlarmManager::class.java)
        for (offset in -3L..5L) {
            Prayer.entries.forEach { prayer ->
                val id = AlarmPlanner.alarmId(today.plusDays(offset), prayer)
                val flags = PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                PendingIntent.getBroadcast(context, id, intent(context), flags)?.let { manager.cancel(it) }
            }
        }
    }

    private fun intent(context: Context) = Intent(context, PrayerAlarmReceiver::class.java).setAction(ACTION_PRAYER)
}

private fun BroadcastReceiver.rescheduleInBackground(context: Context) {
    val result = goAsync()
    val app = context.applicationContext
    CoroutineScope(Dispatchers.Default).launch {
        try {
            PrayerAlarms.reschedule(app, SettingsStore(app).settings.first())
        } finally {
            result.finish()
        }
    }
}

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayer = Prayer.entries.firstOrNull { it.name == intent.getStringExtra(EXTRA_PRAYER) } ?: return
        notify(context, prayer)
        // Keeps the 48 hour window full even if the app is not opened.
        rescheduleInBackground(context)
    }

    private fun notify(context: Context, prayer: Prayer) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelName = context.getString(R.string.alerts_channel)
            manager.createNotificationChannel(NotificationChannel(CHANNEL, channelName, NotificationManager.IMPORTANCE_HIGH))
            Notification.Builder(context, CHANNEL)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context).setPriority(Notification.PRIORITY_HIGH).setDefaults(Notification.DEFAULT_ALL)
        }
        val open = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val notification = builder
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle(context.getString(prayerNameRes(prayer)))
            .setContentText(context.getString(R.string.prayer_time_now))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        manager.notify(prayer.ordinal, notification)
    }
}

/** Restart, clock, time zone, app update and exact-alarm permission changes. */
class RescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (!shouldReschedule(intent.action)) return
        rescheduleInBackground(context)
    }
}
