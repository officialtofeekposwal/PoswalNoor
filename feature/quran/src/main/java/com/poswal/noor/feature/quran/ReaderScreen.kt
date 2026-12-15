package com.poswal.noor.feature.quran

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poswal.noor.core.design.SourceLine
import com.poswal.noor.core.model.AyahRef
import com.poswal.noor.core.model.AyahText
import com.poswal.noor.core.model.Translation

private const val PUBLISHER = "QuranEnc.com"

/** Text is shown exactly as received. Every card carries its source. */
@Composable
fun ReaderScreen(
    title: String,
    surah: Int,
    startAyah: Int,
    ayahs: List<AyahText>,
    translation: Translation,
    bookmarks: List<AyahRef>,
    onPosition: (AyahRef) -> Unit,
    onBookmark: (AyahRef) -> Unit,
    onShare: (AyahRef, AyahText) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val list = rememberLazyListState(initialFirstVisibleItemIndex = (startAyah - 1).coerceIn(0, ayahs.lastIndex))
    LaunchedEffect(list, surah) {
        snapshotFlow { list.firstVisibleItemIndex }.collect { onPosition(AyahRef(surah, it + 1)) }
    }
    Column(modifier = modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
        Heading(title)
        LazyColumn(state = list, modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(ayahs, key = { it.ayah }) { ayah ->
                val ref = AyahRef(surah, ayah.ayah)
                AyahCard(ref, ayah, translation, ref in bookmarks, { onBookmark(ref) }, { onShare(ref, ayah) })
            }
        }
    }
}

@Composable
private fun AyahCard(
    ref: AyahRef,
    ayah: AyahText,
    translation: Translation,
    bookmarked: Boolean,
    onBookmark: () -> Unit,
    onShare: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "${ref.surah}:${ref.ayah}", style = MaterialTheme.typography.labelLarge)
            Text(
                text = ayah.arabic,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 28.sp,
                    lineHeight = 50.sp,
                    textDirection = TextDirection.Rtl,
                    textAlign = TextAlign.Start
                )
            )
            val direction = if (translation.rightToLeft) TextDirection.Rtl else TextDirection.Ltr
            Text(
                text = ayah.translation,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodyLarge.copy(textDirection = direction, textAlign = TextAlign.Start)
            )
            if (ayah.footnotes.isNotBlank()) {
                Text(
                    text = ayah.footnotes,
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.bodySmall.copy(textDirection = direction, textAlign = TextAlign.Start),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            SourceLine(publisher = PUBLISHER, title = translation.title, version = translation.version)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onBookmark) {
                    Text(stringResource(if (bookmarked) R.string.remove_bookmark else R.string.bookmark))
                }
                TextButton(onClick = onShare) { Text(stringResource(R.string.share)) }
            }
        }
    }
}

/** The source line used in shared text. */
fun shareSource(translation: Translation): String = "$PUBLISHER · ${translation.title} · v${translation.version}"
