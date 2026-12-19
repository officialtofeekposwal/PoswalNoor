package com.poswal.noor.feature.more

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

@Composable
fun MoreScreen(
    darkTheme: Boolean,
    onTheme: (Boolean) -> Unit,
    hasLocation: Boolean,
    onRemoveLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Heading(stringResource(R.string.more))

        Heading(stringResource(R.string.theme), MaterialTheme.typography.titleMedium)
        ThemeChoice(stringResource(R.string.theme_light), selected = !darkTheme) { onTheme(false) }
        ThemeChoice(stringResource(R.string.theme_dark), selected = darkTheme) { onTheme(true) }

        Heading(stringResource(R.string.privacy), MaterialTheme.typography.titleMedium)
        Text(text = stringResource(R.string.privacy_body), style = MaterialTheme.typography.bodyMedium)
        if (hasLocation) {
            OutlinedButton(onClick = onRemoveLocation) { Text(stringResource(R.string.remove_location)) }
        }

        Heading(stringResource(R.string.sources), MaterialTheme.typography.titleMedium)
        Text(text = stringResource(R.string.sources_body), style = MaterialTheme.typography.bodyMedium)
        Text(
            text = stringResource(R.string.hijri_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Heading(stringResource(R.string.about), MaterialTheme.typography.titleMedium)
        listOf(
            R.string.about_body,
            R.string.about_quran,
            R.string.about_prayer,
            R.string.about_juz,
            R.string.about_libs,
            R.string.about_errors
        ).forEach { Text(text = stringResource(it), style = MaterialTheme.typography.bodyMedium) }
    }
}

@Composable
private fun Heading(text: String, style: TextStyle = MaterialTheme.typography.titleLarge) {
    Text(text = text, modifier = Modifier.semantics { heading() }.padding(vertical = 8.dp), style = style)
}

@Composable
private fun ThemeChoice(label: String, selected: Boolean, onSelect: () -> Unit) {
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
