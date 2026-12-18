package com.poswal.noor.feature.quran

import android.database.sqlite.SQLiteException
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.poswal.noor.core.data.SearchHit
import com.poswal.noor.core.data.SearchRepository
import com.poswal.noor.core.data.SearchResult
import com.poswal.noor.core.design.SourceLine
import com.poswal.noor.core.model.AyahRef
import com.poswal.noor.core.model.QuranIndex
import com.poswal.noor.core.model.ShareText
import com.poswal.noor.core.model.Translation
import kotlinx.coroutines.delay

private const val DEBOUNCE_MS = 250L

/**
 * Search in the Arabic and in the chosen translation, over the surahs saved on this phone.
 * The index is brought up to date each time the screen opens; nothing is downloaded here.
 */
@Composable
internal fun SearchScreen(
    translation: Translation?,
    search: SearchRepository,
    names: Map<Int, String>,
    onOpen: (AyahRef) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }
    var attempt by rememberSaveable { mutableStateOf(0) }
    var index by remember { mutableStateOf<IndexState>(IndexState.Busy(0)) }

    LaunchedEffect(translation, attempt) {
        if (translation != null) {
            index = IndexState.Busy(0)
            index = try {
                IndexState.Ready(search.sync(translation) { index = IndexState.Busy(it) })
            } catch (ignored: SQLiteException) {
                IndexState.Failed
            }
        }
    }

    val ready = index as? IndexState.Ready
    val result: SearchResult? by produceState<SearchResult?>(null, translation, query, ready) {
        value = null
        if (translation != null && ready != null && ready.report.indexed > 0) {
            if (query.isNotBlank()) delay(DEBOUNCE_MS)
            value = search.search(translation, query)
        }
    }
    val found = result as? SearchResult.Found
    val status = searchStatus(translation != null, index, result)

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onBack, modifier = Modifier.testTag("search_back")) { Text(stringResource(R.string.back)) }
                Heading(stringResource(R.string.search_title))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth().testTag("search_input"),
                    enabled = translation != null,
                    label = { Text(stringResource(R.string.search_hint)) },
                    textStyle = LocalTextStyle.current.copy(textDirection = TextDirection.Content),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
                )
                Text(
                    text = statusText(status),
                    modifier = Modifier.testTag("search_status").semantics { liveRegion = LiveRegionMode.Polite },
                    style = MaterialTheme.typography.bodyMedium
                )
                val report = ready?.report
                if (report != null && report.indexed in 1 until QuranIndex.SURAH_COUNT) {
                    Text(
                        text = stringResource(R.string.search_partial, report.indexed, QuranIndex.SURAH_COUNT),
                        modifier = Modifier.testTag("search_partial"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (status == SearchStatus.IndexFailed || status == SearchStatus.QueryFailed) {
                    Button(onClick = { attempt++ }, modifier = Modifier.testTag("search_retry")) { Text(stringResource(R.string.retry)) }
                }
            }
        }
        if (translation != null && found != null) {
            items(found.hits, key = { "${it.ref.surah}:${it.ref.ayah}" }) { hit -> HitCard(hit, translation, names, onOpen) }
        }
    }
}

@Composable
private fun statusText(status: SearchStatus): String = when (status) {
    SearchStatus.NoTranslation -> stringResource(R.string.search_pick_translation)
    is SearchStatus.Preparing -> stringResource(R.string.search_preparing, status.done, QuranIndex.SURAH_COUNT)
    SearchStatus.IndexFailed -> stringResource(R.string.search_index_failed)
    SearchStatus.NothingSaved -> stringResource(R.string.search_nothing_saved)
    SearchStatus.TypeMore -> stringResource(R.string.search_type_more)
    SearchStatus.Searching -> stringResource(R.string.search_searching)
    SearchStatus.QueryFailed -> stringResource(R.string.search_failed)
    SearchStatus.NoResults -> stringResource(R.string.search_no_results)
    is SearchStatus.Results ->
        stringResource(if (status.hasMore) R.string.search_results_more else R.string.search_results, status.shown)
}

/** One hit: reference, the Arabic and the translation as saved, and the source line. Tap opens the reader at this ayah. */
@Composable
private fun HitCard(hit: SearchHit, translation: Translation, names: Map<Int, String>, onOpen: (AyahRef) -> Unit) {
    val ref = hit.ref
    Card(onClick = { onOpen(ref) }, modifier = Modifier.fillMaxWidth().testTag("search_result_${ref.surah}_${ref.ayah}")) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "${surahName(names, ref.surah)} ${ref.surah}:${ref.ayah}", style = MaterialTheme.typography.labelLarge)
            Text(
                text = hit.arabic,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.headlineSmall.copy(textDirection = TextDirection.Rtl, textAlign = TextAlign.Start)
            )
            val direction = if (translation.rightToLeft) TextDirection.Rtl else TextDirection.Ltr
            Text(
                text = hit.translation,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodyLarge.copy(textDirection = direction, textAlign = TextAlign.Start)
            )
            SourceLine(publisher = ShareText.QURAN_PUBLISHER, title = translation.title, version = translation.version)
        }
    }
}
