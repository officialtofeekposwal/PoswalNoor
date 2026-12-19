package com.poswal.noor.feature.quran

import android.database.sqlite.SQLiteException
import android.text.format.Formatter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.poswal.noor.core.data.DownloadState
import com.poswal.noor.core.data.OfflineDownloads
import com.poswal.noor.core.data.QuranRepository
import com.poswal.noor.core.data.SearchRepository
import com.poswal.noor.core.data.SettingsStore
import com.poswal.noor.core.model.QuranIndex
import com.poswal.noor.core.model.Translation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** What is really on the phone for the chosen translation: surah files and the bytes they use. */
private data class OnPhone(val surahs: Int, val bytes: Long)

/**
 * Download the chosen translation for offline use, with progress, cancel, the choice to also use mobile data,
 * the space it uses, and a way to delete it. Wi-Fi only until the person turns mobile data on.
 * [search] (when given) also drops the search rows of a deleted download.
 */
@Composable
internal fun DownloadSection(
    translation: Translation,
    repository: QuranRepository,
    modifier: Modifier = Modifier,
    search: SearchRepository? = null
) {
    val viewContext = LocalContext.current
    val context = viewContext.applicationContext
    val scope = rememberCoroutineScope()
    val settingsStore = remember { SettingsStore(context) }
    val allowMobile by remember { settingsStore.settings.map { it.allowMobileData } }.collectAsState(initial = false)
    val state by remember(translation) { OfflineDownloads.state(context, translation) }.collectAsState(initial = DownloadState.Idle)
    var changes by remember { mutableIntStateOf(0) }
    val onPhone by produceState(OnPhone(0, 0L), translation, state, changes) {
        value = withContext(Dispatchers.IO) { OnPhone(repository.cachedCount(translation), repository.cachedBytes(translation)) }
    }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    val total = QuranIndex.SURAH_COUNT
    val card = downloadCard(state, onPhone.surahs)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        when (card) {
            is DownloadCard.Offer -> {
                val offer = if (allowMobile) R.string.download_offer_any else R.string.download_offer
                Button(
                    onClick = { OfflineDownloads.start(context, translation, wifiOnly = !allowMobile) },
                    modifier = Modifier.testTag("quran_download_offer")
                ) {
                    Text(stringResource(offer))
                }
                if (card.saved > 0) {
                    Text(
                        text = stringResource(R.string.download_saved_count, card.saved, total),
                        modifier = Modifier.testTag("quran_download_status"),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            is DownloadCard.Progress -> {
                val label = when {
                    !card.waitingForWifi -> R.string.download_running
                    allowMobile -> R.string.download_waiting_network
                    else -> R.string.download_waiting
                }
                Text(
                    text = stringResource(label, card.saved, total),
                    modifier = Modifier.testTag("quran_download_status"),
                    style = MaterialTheme.typography.bodyMedium
                )
                LinearProgressIndicator(
                    progress = { card.saved.toFloat() / total },
                    modifier = Modifier.fillMaxWidth().testTag("quran_download_progress")
                )
                TextButton(
                    onClick = { OfflineDownloads.cancel(context, translation) },
                    modifier = Modifier.testTag("quran_download_cancel")
                ) {
                    Text(stringResource(R.string.download_cancel))
                }
            }
            is DownloadCard.Stopped -> {
                Text(
                    text = stringResource(R.string.download_stopped, card.saved, total),
                    modifier = Modifier.testTag("quran_download_status"),
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(
                    onClick = { OfflineDownloads.start(context, translation, wifiOnly = !allowMobile) },
                    modifier = Modifier.testTag("quran_download_retry")
                ) {
                    Text(stringResource(R.string.retry))
                }
            }
            DownloadCard.Saved -> Text(
                text = stringResource(R.string.download_done),
                modifier = Modifier.testTag("quran_download_saved"),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (card != DownloadCard.Saved) {
            MobileDataRow(checked = allowMobile) { allow ->
                scope.launch { settingsStore.update { it.copy(allowMobileData = allow) } }
                // A job that is waiting or running keeps the old network rule, so it is started again with the new one.
                // Already saved surahs are skipped, so nothing is downloaded twice.
                if (card is DownloadCard.Progress) OfflineDownloads.start(context, translation, wifiOnly = !allow, replace = true)
            }
        }

        if (onPhone.surahs > 0) {
            Text(
                text = stringResource(R.string.download_size, Formatter.formatShortFileSize(viewContext, onPhone.bytes)),
                modifier = Modifier.testTag("quran_download_size"),
                style = MaterialTheme.typography.bodySmall
            )
            if (card !is DownloadCard.Progress) {
                TextButton(onClick = { confirmDelete = true }, modifier = Modifier.testTag("quran_download_delete")) {
                    Text(stringResource(R.string.download_delete))
                }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.download_delete_title)) },
            text = { Text(stringResource(R.string.download_delete_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        scope.launch {
                            OfflineDownloads.forget(context, translation)
                            try {
                                search?.forget(translation)
                            } catch (ignored: SQLiteException) {
                                // Rows left behind are harmless: a hit whose saved file is gone is skipped.
                            }
                            repository.deleteCached(translation)
                            changes++
                        }
                    },
                    modifier = Modifier.testTag("quran_download_delete_confirm")
                ) {
                    Text(stringResource(R.string.download_delete_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }, modifier = Modifier.testTag("quran_download_delete_keep")) {
                    Text(stringResource(R.string.download_delete_keep))
                }
            }
        )
    }
}

/** One row, one touch target of at least 48 dp: the whole row toggles, and TalkBack reads the label with the switch. */
@Composable
private fun MobileDataRow(checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .testTag("quran_download_mobile"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.download_mobile),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium
        )
        Switch(checked = checked, onCheckedChange = null)
    }
}
