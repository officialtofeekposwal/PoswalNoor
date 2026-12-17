package com.poswal.noor.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.poswal.noor.core.design.LocalPoswalExtras
import com.poswal.noor.core.prayer.PrayerTime

@Composable
fun HomeScreen(
    state: HomeUiState,
    onOpenTimes: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLocation: () -> Unit,
    modifier: Modifier = Modifier,
    alertsMayBeLate: Boolean = false,
    onFixAlerts: () -> Unit = {},
    showAlertPrompt: Boolean = false,
    onEnableAlerts: () -> Unit = {},
    onDismissAlertPrompt: () -> Unit = {},
    dailyAyah: @Composable () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(text = state.city, style = MaterialTheme.typography.headlineSmall)
            Text(
                text = hijriDate(state.date, state.hijriAdjustment),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        NextPrayerCard(state, onOpenTimes, onOpenSettings, onOpenLocation)
        if (showAlertPrompt) {
            AlertPrompt(onEnableAlerts, onDismissAlertPrompt)
        }
        if (alertsMayBeLate) {
            Text(text = stringResource(R.string.alerts_may_be_late), style = MaterialTheme.typography.bodyMedium)
            OutlinedButton(onClick = onFixAlerts) { Text(stringResource(R.string.allow_exact_alarms)) }
        }
        PrayerList(state.today, PrayerTime(state.nextPrayer, state.nextTime), state.zone)
        dailyAyah()
        Text(
            text = settingsSummary(state.settings),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun NextPrayerCard(state: HomeUiState, onOpenTimes: () -> Unit, onOpenSettings: () -> Unit, onOpenLocation: () -> Unit) {
    val extras = LocalPoswalExtras.current
    Card(
        onClick = onOpenTimes,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = extras.surfaceTeal)
    ) {
        Row(modifier = Modifier.padding(start = 20.dp, top = 12.dp, end = 4.dp, bottom = 20.dp)) {
            Column(modifier = Modifier.weight(1f).padding(top = 8.dp)) {
                Text(
                    text = stringResource(R.string.next_prayer),
                    style = MaterialTheme.typography.labelLarge,
                    color = extras.onSurfaceTealSecondary
                )
                Text(
                    text = prayerName(state.nextPrayer),
                    style = MaterialTheme.typography.headlineMedium,
                    color = extras.onSurfaceTeal
                )
                Text(
                    text = clockTime(state.nextTime, state.zone),
                    style = MaterialTheme.typography.displaySmall,
                    color = extras.onSurfaceTeal
                )
                Text(
                    text = timeLeft(state.minutesLeft),
                    style = MaterialTheme.typography.bodyLarge,
                    color = extras.onSurfaceTealSecondary
                )
            }
            Box(modifier = Modifier.align(Alignment.Top)) {
                CardMenu(onOpenSettings, onOpenLocation)
            }
        }
    }
}

@Composable
private fun CardMenu(onOpenSettings: () -> Unit, onOpenLocation: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    val label = stringResource(R.string.more_options)
    IconButton(
        onClick = { open = true },
        modifier = Modifier.size(48.dp).semantics { contentDescription = label }
    ) {
        Text(text = "⋮", style = MaterialTheme.typography.titleLarge, color = LocalPoswalExtras.current.onSurfaceTeal)
    }
    DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
        listOf(
            R.string.menu_alarm to onOpenSettings,
            R.string.menu_adjust to onOpenSettings,
            R.string.menu_method to onOpenSettings,
            R.string.menu_location to onOpenLocation
        ).forEach { (item, action) ->
            DropdownMenuItem(
                text = { Text(stringResource(item)) },
                onClick = {
                    open = false
                    action()
                }
            )
        }
    }
}

/** Shown instead of prayer times until a place is chosen. */
@Composable
fun NoLocationScreen(onOpenLocation: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = stringResource(R.string.location_needed), style = MaterialTheme.typography.bodyLarge)
        Button(onClick = onOpenLocation) { Text(stringResource(R.string.set_location)) }
    }
}

@Composable
private fun AlertPrompt(onEnable: () -> Unit, onDismiss: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = stringResource(R.string.alerts_prompt), style = MaterialTheme.typography.bodyLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onEnable) { Text(stringResource(R.string.alerts_turn_on)) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.not_now)) }
            }
        }
    }
}
