package com.poswal.noor.feature.quran

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.poswal.noor.core.data.DownloadState
import com.poswal.noor.core.data.OfflineDownloads
import com.poswal.noor.core.data.QuranRepository
import com.poswal.noor.core.model.QuranIndex
import com.poswal.noor.core.model.Translation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Download the chosen translation for offline use (Wi-Fi only), with progress and cancel. */
@Composable
internal fun DownloadSection(translation: Translation, repository: QuranRepository, modifier: Modifier = Modifier) {
    val context = LocalContext.current.applicationContext
    val state by remember(translation) { OfflineDownloads.state(context, translation) }.collectAsState(initial = DownloadState.Idle)
    val onPhone by produceState(0, translation, state) { value = withContext(Dispatchers.IO) { repository.cachedCount(translation) } }
    val total = QuranIndex.SURAH_COUNT

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        when (val card = downloadCard(state, onPhone)) {
            is DownloadCard.Offer -> {
                Button(onClick = { OfflineDownloads.start(context, translation) }, modifier = Modifier.testTag("quran_download_offer")) {
                    Text(stringResource(R.string.download_offer))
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
                val label = if (card.waitingForWifi) R.string.download_waiting else R.string.download_running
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
                Button(onClick = { OfflineDownloads.start(context, translation) }, modifier = Modifier.testTag("quran_download_retry")) {
                    Text(stringResource(R.string.retry))
                }
            }
            DownloadCard.Saved -> Text(
                text = stringResource(R.string.download_done),
                modifier = Modifier.testTag("quran_download_saved"),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
