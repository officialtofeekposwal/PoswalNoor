package com.poswal.noor

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.poswal.noor.core.data.Place
import com.poswal.noor.core.data.SettingsStore
import com.poswal.noor.core.data.UserSettings
import com.poswal.noor.core.data.roundCoordinate
import com.poswal.noor.core.model.Cities
import com.poswal.noor.core.prayer.MethodDefaults
import com.poswal.noor.core.prayer.Prayer
import com.poswal.noor.feature.home.AlertStatus
import com.poswal.noor.feature.home.DailyAyahCard
import com.poswal.noor.feature.home.HomeScreen
import com.poswal.noor.feature.home.LocationScreen
import com.poswal.noor.feature.home.NoLocationScreen
import com.poswal.noor.feature.home.PrayerTimesScreen
import com.poswal.noor.feature.home.SettingsScreen
import com.poswal.noor.feature.home.cityName
import com.poswal.noor.feature.home.homeUiState
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.launch

private enum class Screen { HOME, TIMES, SETTINGS, LOCATION }

@Composable
internal fun PoswalNoorApp(store: SettingsStore, saved: UserSettings, now: Instant, status: AlertStatus) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var screen by rememberSaveable { mutableStateOf(Screen.HOME) }
    var locationFailed by remember { mutableStateOf(false) }
    val change: ((UserSettings) -> UserSettings) -> Unit = { transform -> scope.launch { store.update(transform) } }

    // Any change that moves an alarm time, and every app start, reschedules.
    LaunchedEffect(saved, status.exactAllowed) { PrayerAlarms.reschedule(context, saved) }

    val useDeviceLocation: () -> Unit = {
        scope.launch {
            val location = coarseLocation(context)
            if (location == null) {
                locationFailed = true
            } else {
                val latitude = roundCoordinate(location.latitude)
                val longitude = roundCoordinate(location.longitude)
                val country = Cities.nearest(latitude, longitude)?.country.orEmpty()
                store.update {
                    it.copy(
                        place = Place(null, latitude, longitude, ZoneId.systemDefault().id),
                        method = MethodDefaults.forCountry(country)
                    )
                }
                screen = Screen.HOME
            }
        }
    }
    val locationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) useDeviceLocation() else locationFailed = true
    }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}

    BackHandler(enabled = screen != Screen.HOME) { screen = Screen.HOME }
    val modifier = Modifier.safeDrawingPadding()
    val back = { screen = Screen.HOME }
    val openLocation = {
        locationFailed = false
        screen = Screen.LOCATION
    }

    val place = saved.place
    val prayerSettings = saved.prayerSettings()
    val state = if (place != null && prayerSettings != null) {
        val name = Cities.byId(place.cityId)?.let { cityName(it) } ?: stringResource(com.poswal.noor.feature.home.R.string.my_location)
        homeUiState(now, name, ZoneId.of(place.zoneId), prayerSettings, saved.hijriAdjustment)
    } else {
        null
    }

    when {
        screen == Screen.LOCATION -> LocationScreen(
            locationFailed = locationFailed,
            onUseMyLocation = {
                locationFailed = false
                val permission = Manifest.permission.ACCESS_COARSE_LOCATION
                if (context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED) {
                    useDeviceLocation()
                } else {
                    locationPermission.launch(permission)
                }
            },
            onPick = { city ->
                change {
                    it.copy(
                        place = Place(city.id, city.latitude, city.longitude, city.zoneId),
                        method = MethodDefaults.forCountry(city.country)
                    )
                }
                screen = Screen.HOME
            },
            onBack = back,
            modifier = modifier
        )
        screen == Screen.SETTINGS -> SettingsScreen(
            settings = saved,
            status = status,
            onChange = change,
            onToggleAlert = { prayer, on ->
                change { it.copy(alerts = if (on) it.alerts + prayer else it.alerts - prayer) }
                if (on && !status.notificationsAllowed && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
            onTestAlarm = { PrayerAlarms.test(context) },
            onOpenNotificationSettings = { context.openNotificationSettings() },
            onAllowExact = { context.openExactAlarmSettings() },
            onBack = back,
            modifier = modifier
        )
        state == null -> NoLocationScreen(onOpenLocation = openLocation, modifier = modifier)
        screen == Screen.TIMES -> PrayerTimesScreen(state, onBack = back, modifier = modifier)
        else -> HomeScreen(
            state = state,
            onOpenTimes = { screen = Screen.TIMES },
            onOpenSettings = { screen = Screen.SETTINGS },
            onOpenLocation = openLocation,
            modifier = modifier,
            alertsMayBeLate = saved.alerts.isNotEmpty() && !status.exactAllowed,
            onFixAlerts = { context.openExactAlarmSettings() },
            showAlertPrompt = !saved.alertsPrompted && saved.alerts.isEmpty(),
            onEnableAlerts = {
                change { it.copy(alerts = Prayer.entries.filter(Prayer::isSalah).toSet(), alertsPrompted = true) }
                if (!status.notificationsAllowed && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
            onDismissAlertPrompt = { change { it.copy(alertsPrompted = true) } },
            dailyAyah = { DailyAyahCard(state.date) }
        )
    }
}
