package com.poswal.noor.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.poswal.noor.core.data.MAX_ADJUSTMENT_MINUTES
import com.poswal.noor.core.data.UserSettings
import com.poswal.noor.core.prayer.AsrSchool
import com.poswal.noor.core.prayer.HijriCalendar
import com.poswal.noor.core.prayer.Method
import com.poswal.noor.core.prayer.Prayer

data class AlertStatus(val notificationsAllowed: Boolean, val exactAllowed: Boolean)

@Composable
fun SettingsScreen(
    settings: UserSettings,
    status: AlertStatus,
    onChange: ((UserSettings) -> UserSettings) -> Unit,
    onToggleAlert: (Prayer, Boolean) -> Unit,
    onTestAlarm: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onAllowExact: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
        Heading(stringResource(R.string.prayer_settings))

        Heading(stringResource(R.string.adjust_and_alerts))
        if (!status.notificationsAllowed) {
            Text(text = stringResource(R.string.notifications_off), color = MaterialTheme.colorScheme.error)
            OutlinedButton(onClick = onOpenNotificationSettings) { Text(stringResource(R.string.open_notification_settings)) }
        }
        if (!status.exactAllowed) {
            Text(text = stringResource(R.string.alerts_may_be_late))
            OutlinedButton(onClick = onAllowExact) { Text(stringResource(R.string.allow_exact_alarms)) }
        }
        Prayer.entries.forEach { prayer -> PrayerSetting(prayer, settings, onChange, onToggleAlert) }
        OutlinedButton(onClick = onTestAlarm) { Text(stringResource(R.string.test_alarm)) }
        HorizontalDivider()

        Heading(stringResource(R.string.calculation_method))
        Method.entries.forEach { method ->
            Choice(stringResource(methodNameRes(method)), settings.method == method) { onChange { it.copy(method = method) } }
        }
        Heading(stringResource(R.string.asr_method))
        AsrSchool.entries.forEach { school ->
            Choice(stringResource(asrNameRes(school)), settings.asrSchool == school) { onChange { it.copy(asrSchool = school) } }
        }
        Heading(stringResource(R.string.hijri_adjustment))
        HijriCalendar.ADJUSTMENT_RANGE.forEach { days ->
            val label = if (days > 0) "+$days" else days.toString()
            Choice(label, settings.hijriAdjustment == days) { onChange { it.copy(hijriAdjustment = days) } }
        }
        Text(text = stringResource(R.string.hijri_note), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun Heading(text: String) {
    Text(text = text, modifier = Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
}

@Composable
private fun Choice(label: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun PrayerSetting(
    prayer: Prayer,
    settings: UserSettings,
    onChange: ((UserSettings) -> UserSettings) -> Unit,
    onToggleAlert: (Prayer, Boolean) -> Unit
) {
    val name = prayerName(prayer)
    val minutes = settings.adjustmentMinutes[prayer] ?: 0
    fun adjust(step: Int) = onChange {
        val next = ((it.adjustmentMinutes[prayer] ?: 0) + step).coerceIn(-MAX_ADJUSTMENT_MINUTES, MAX_ADJUSTMENT_MINUTES)
        it.copy(adjustmentMinutes = it.adjustmentMinutes + (prayer to next))
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = name, style = MaterialTheme.typography.bodyLarge)
            Text(text = stringResource(R.string.minutes_value, minutes), style = MaterialTheme.typography.bodySmall)
        }
        StepButton("−", stringResource(R.string.one_minute_earlier, name)) { adjust(-1) }
        StepButton("+", stringResource(R.string.one_minute_later, name)) { adjust(1) }
        if (prayer.isSalah) {
            val alertLabel = stringResource(R.string.alert_for, name)
            Switch(
                checked = prayer in settings.alerts,
                onCheckedChange = { onToggleAlert(prayer, it) },
                modifier = Modifier.semantics { contentDescription = alertLabel }
            )
        }
    }
}

@Composable
private fun StepButton(symbol: String, label: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = Modifier.semantics { contentDescription = label }) {
        Text(text = symbol, style = MaterialTheme.typography.titleLarge)
    }
}
