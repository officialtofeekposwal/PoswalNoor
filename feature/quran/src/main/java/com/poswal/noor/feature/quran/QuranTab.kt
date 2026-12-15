package com.poswal.noor.feature.quran

import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.poswal.noor.core.data.QuranRepository
import com.poswal.noor.core.data.Reading
import com.poswal.noor.core.data.ReadingStore
import com.poswal.noor.core.model.ShareText
import java.io.File
import java.io.IOException
import kotlinx.coroutines.launch

private val LANGUAGES = listOf("en" to "English", "hi" to "हिन्दी", "ur" to "اردو")

private sealed interface Load<out T> {
    data object Busy : Load<Nothing>

    data object Failed : Load<Nothing>

    data class Done<T>(val value: T) : Load<T>
}

/** Loads again when any key changes. */
@Composable
private fun <T> load(vararg keys: Any?, block: suspend () -> T): Load<T> = produceState<Load<T>>(Load.Busy, *keys) {
    value = Load.Busy
    value = try {
        Load.Done(block())
    } catch (ignored: IOException) {
        Load.Failed
    }
}.value

/** The whole Quran tab: list, translation chooser and reader. */
@Composable
fun QuranTab(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember { QuranRepository(File(context.filesDir, "quran")) }
    val store = remember { ReadingStore(context) }
    val reading: Reading = remember(store) { store.reading }.collectAsState(initial = null).value ?: return

    val deviceLanguage = LocalConfiguration.current.locales[0].language
    val language = if (LANGUAGES.any { it.first == deviceLanguage }) deviceLanguage else "en"

    var openSurah by rememberSaveable { mutableStateOf(0) }
    var openAyah by rememberSaveable { mutableStateOf(1) }
    var choosing by rememberSaveable { mutableStateOf(false) }
    var chooserLanguage by rememberSaveable { mutableStateOf(language) }
    var attempt by rememberSaveable { mutableStateOf(0) }

    BackHandler(enabled = choosing || openSurah != 0) { if (choosing) choosing = false else openSurah = 0 }

    val names = load(language, attempt) { repository.surahNames(language) }
    val surahNames = (names as? Load.Done)?.value.orEmpty()

    // First visit: take the first translation the source lists for the phone's language.
    LaunchedEffect(reading.translation == null, attempt) {
        if (reading.translation == null) {
            try {
                store.choose(repository.translations(language).first())
            } catch (ignored: IOException) {
                // The reader and the chooser show the retry button.
            }
        }
    }

    val translation = reading.translation
    when {
        choosing -> {
            val choices = load(chooserLanguage, attempt) { repository.translations(chooserLanguage) }
            LazyColumn(modifier = modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                item {
                    Column {
                        TextButton(onClick = { choosing = false }) { Text(stringResource(R.string.back)) }
                        Heading(stringResource(R.string.choose_translation))
                        LANGUAGES.forEach { (code, label) ->
                            TextButton(onClick = { chooserLanguage = code }, enabled = code != chooserLanguage) { Text(label) }
                        }
                    }
                }
                when (choices) {
                    Load.Busy -> item { Text(stringResource(R.string.loading)) }
                    Load.Failed -> item { Retry { attempt++ } }
                    is Load.Done -> items(choices.value, key = { it.key }) { item ->
                        Entry(item.title, "v${item.version}", Modifier) {
                            scope.launch { store.choose(item) }
                            choosing = false
                        }
                    }
                }
            }
        }
        openSurah == 0 -> QuranListScreen(
            names = surahNames,
            reading = reading,
            onOpen = {
                openSurah = it.surah
                openAyah = it.ayah
            },
            onChooseTranslation = { choosing = true },
            modifier = modifier
        )
        else -> {
            val surah = openSurah
            val ayahs = if (translation == null) Load.Busy else load(translation, surah, attempt) { repository.surah(translation, surah) }
            if (ayahs is Load.Done && translation != null) {
                ReaderScreen(
                    title = surahName(surahNames, surah),
                    surah = surah,
                    startAyah = openAyah,
                    ayahs = ayahs.value,
                    translation = translation,
                    bookmarks = reading.bookmarks,
                    onPosition = {
                        openAyah = it.ayah
                        scope.launch { store.setLastRead(it) }
                    },
                    onBookmark = { scope.launch { store.toggleBookmark(it) } },
                    onShare = { ref, ayah -> context.share(ShareText.ayah(ref, ayah, shareSource(translation))) },
                    onBack = { openSurah = 0 },
                    modifier = modifier
                )
            } else {
                Column(
                    modifier = modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Without a chosen translation a failed first download would otherwise wait forever.
                    if (ayahs == Load.Busy && translation != null) {
                        Text(stringResource(R.string.loading), style = MaterialTheme.typography.bodyLarge)
                    } else {
                        Retry { attempt++ }
                    }
                    TextButton(onClick = { openSurah = 0 }) { Text(stringResource(R.string.back)) }
                }
            }
        }
    }
}

@Composable
private fun Retry(onRetry: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(stringResource(R.string.load_failed))
        Button(onClick = onRetry) { Text(stringResource(R.string.retry)) }
    }
}

private fun Context.share(text: String) {
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    startActivity(Intent.createChooser(send, null))
}
