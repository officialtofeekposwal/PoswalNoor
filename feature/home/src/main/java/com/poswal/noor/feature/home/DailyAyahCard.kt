package com.poswal.noor.feature.home

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poswal.noor.core.data.QuranRepository
import com.poswal.noor.core.data.ReadingStore
import com.poswal.noor.core.design.SourceLine
import com.poswal.noor.core.model.AyahText
import com.poswal.noor.core.model.DailyAyah
import com.poswal.noor.core.model.ShareText
import java.io.IOException
import java.time.LocalDate

private const val ARABIC_LINE_HEIGHT = 1.8f
private const val TRANSLATION_LINE_HEIGHT = 1.5f

private sealed interface Daily {
    data object Busy : Daily
    data object Failed : Daily
    data object NoTranslation : Daily
    data class Ready(val ayah: AyahText) : Daily
}

/**
 * Today's ayah, chosen by [DailyAyah] from the date alone. It uses the translation chosen in the Quran tab and the
 * same cache, so it also shows offline once that surah was read. The text is shown exactly as received.
 */
@Composable
fun DailyAyahCard(date: LocalDate, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repository = remember { QuranRepository(QuranRepository.cacheDir(context.filesDir)) }
    val store = remember { ReadingStore(context) }
    val reading = remember(store) { store.reading }.collectAsState(initial = null).value
    val ref = remember(date) { DailyAyah.refFor(date) }
    var attempt by rememberSaveable { mutableStateOf(0) }
    val translation = reading?.translation

    val daily = produceState<Daily>(Daily.Busy, translation, ref, attempt) {
        value = Daily.Busy
        value = if (translation == null) {
            Daily.NoTranslation
        } else {
            try {
                repository.ayah(translation, ref)?.let { Daily.Ready(it) } ?: Daily.Failed
            } catch (ignored: IOException) {
                Daily.Failed
            }
        }
    }.value
    if (reading == null) return

    val reference = stringResource(R.string.daily_ayah_description, ref.surah, ref.ayah)
    Card(modifier = modifier.fillMaxWidth().testTag("home_dailyAyah")) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = stringResource(R.string.daily_ayah), style = MaterialTheme.typography.titleMedium)
            when (val state = daily) {
                Daily.Busy -> Text(stringResource(R.string.daily_ayah_loading))
                Daily.NoTranslation -> Text(
                    text = stringResource(R.string.daily_ayah_choose),
                    modifier = Modifier.testTag("home_dailyAyahChoose")
                )
                Daily.Failed -> {
                    Text(stringResource(R.string.daily_ayah_failed))
                    OutlinedButton(onClick = { attempt++ }, modifier = Modifier.testTag("home_dailyAyahRetry")) {
                        Text(stringResource(R.string.daily_ayah_retry))
                    }
                }
                is Daily.Ready -> if (translation != null) {
                    val direction = if (translation.rightToLeft) TextDirection.Rtl else TextDirection.Ltr
                    Text(
                        text = "${ref.surah}:${ref.ayah}",
                        modifier = Modifier.semantics { contentDescription = reference },
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = state.ayah.arabic,
                        modifier = Modifier.fillMaxWidth().testTag("home_dailyAyahArabic"),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = reading.font.arabic.sp,
                            lineHeight = (reading.font.arabic * ARABIC_LINE_HEIGHT).sp,
                            textDirection = TextDirection.Rtl,
                            textAlign = TextAlign.Start
                        )
                    )
                    Text(
                        text = state.ayah.translation,
                        modifier = Modifier.fillMaxWidth().testTag("home_dailyAyahTranslation"),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = reading.font.translation.sp,
                            lineHeight = (reading.font.translation * TRANSLATION_LINE_HEIGHT).sp,
                            textDirection = direction,
                            textAlign = TextAlign.Start
                        )
                    )
                    SourceLine(publisher = ShareText.QURAN_PUBLISHER, title = translation.title, version = translation.version)
                    TextButton(
                        onClick = { context.share(ShareText.ayah(ref, state.ayah, ShareText.source(translation))) },
                        modifier = Modifier.testTag("home_dailyAyahShare")
                    ) { Text(stringResource(R.string.daily_ayah_share)) }
                }
            }
        }
    }
}

private fun Context.share(text: String) {
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    startActivity(Intent.createChooser(send, null))
}
