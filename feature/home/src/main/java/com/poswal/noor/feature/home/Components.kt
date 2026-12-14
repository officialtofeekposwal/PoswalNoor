package com.poswal.noor.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.poswal.noor.core.prayer.PrayerTime
import java.time.ZoneId

@Composable
internal fun PrayerList(times: List<PrayerTime>, highlighted: PrayerTime?, zone: ZoneId, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            times.forEach { PrayerRow(it, it == highlighted, zone) }
        }
    }
}

@Composable
private fun PrayerRow(item: PrayerTime, isNext: Boolean, zone: ZoneId) {
    val nextLabel = stringResource(R.string.next_prayer)
    val background = if (isNext) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
    val content = if (isNext) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(background)
            .semantics(mergeDescendants = true) { if (isNext) stateDescription = nextLabel }
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = prayerName(item.prayer),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            color = content
        )
        Text(text = clockTime(item.time, zone), style = MaterialTheme.typography.bodyLarge, color = content)
    }
}
