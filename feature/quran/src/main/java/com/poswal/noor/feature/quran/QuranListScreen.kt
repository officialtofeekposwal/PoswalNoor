package com.poswal.noor.feature.quran

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.poswal.noor.core.data.Reading
import com.poswal.noor.core.model.AyahRef
import com.poswal.noor.core.model.QuranIndex

@Composable
fun QuranListScreen(
    names: Map<Int, String>,
    reading: Reading,
    onOpen: (AyahRef) -> Unit,
    onChooseTranslation: () -> Unit,
    showJuz: Boolean,
    onShowJuz: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    downloadSection: (@Composable () -> Unit)? = null,
    onSearch: (() -> Unit)? = null
) {
    LazyColumn(modifier = modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Column {
                Heading(stringResource(R.string.quran))
                TextButton(onClick = onChooseTranslation, modifier = Modifier.testTag("quran_chooseTranslation")) {
                    Text(reading.translation?.title ?: stringResource(R.string.choose_translation))
                }
                downloadSection?.invoke()
                onSearch?.let { open ->
                    TextButton(onClick = open, modifier = Modifier.testTag("quran_search")) { Text(stringResource(R.string.search)) }
                }
                reading.lastRead?.let { ref ->
                    TextButton(onClick = { onOpen(ref) }, modifier = Modifier.testTag("quran_continueReading")) {
                        Text(stringResource(R.string.continue_reading, ref.surah, ref.ayah))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !showJuz,
                        onClick = { onShowJuz(false) },
                        label = { Text(stringResource(R.string.surahs)) },
                        modifier = Modifier.testTag("quran_tab_surahs")
                    )
                    FilterChip(
                        selected = showJuz,
                        onClick = { onShowJuz(true) },
                        label = { Text(stringResource(R.string.juz)) },
                        modifier = Modifier.testTag("quran_tab_juz")
                    )
                }
            }
        }
        if (reading.bookmarks.isNotEmpty()) {
            item { Heading(stringResource(R.string.bookmarks)) }
            items(reading.bookmarks, key = { "bookmark-${it.surah}-${it.ayah}" }) { ref ->
                Entry("${surahName(names, ref.surah)} ${ref.surah}:${ref.ayah}", null, Modifier) { onOpen(ref) }
            }
        }
        if (showJuz) {
            item { Heading(stringResource(R.string.juz)) }
            items((1..QuranIndex.JUZ_COUNT).toList(), key = { "juz-$it" }) { juz ->
                val start = QuranIndex.juzStart(juz)
                Entry(
                    title = stringResource(R.string.juz_number, juz),
                    detail = stringResource(R.string.juz_starts, surahName(names, start.surah), start.surah, start.ayah),
                    modifier = Modifier.testTag("quran_juz_$juz")
                ) { onOpen(start) }
            }
        } else {
            item { Heading(stringResource(R.string.surahs)) }
            // The tag "surah-N" is older than the naming scheme and is used by an existing test; do not rename it.
            items((1..QuranIndex.SURAH_COUNT).toList(), key = { it }) { surah ->
                Entry(
                    title = "$surah. ${surahName(names, surah)}",
                    detail = stringResource(R.string.ayah_count, QuranIndex.ayahCount(surah)),
                    modifier = Modifier.testTag("surah-$surah")
                ) { onOpen(AyahRef(surah, 1)) }
            }
        }
    }
}

@Composable
internal fun surahName(names: Map<Int, String>, surah: Int): String = names[surah] ?: stringResource(R.string.surah_number, surah)

@Composable
internal fun Heading(text: String) {
    Text(
        text = text,
        modifier = Modifier.semantics { heading() }.padding(vertical = 8.dp),
        style = MaterialTheme.typography.titleLarge
    )
}

@Composable
internal fun Entry(title: String, detail: String?, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick).heightIn(min = 48.dp).padding(vertical = 8.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyLarge)
        if (detail != null) {
            Text(text = detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
