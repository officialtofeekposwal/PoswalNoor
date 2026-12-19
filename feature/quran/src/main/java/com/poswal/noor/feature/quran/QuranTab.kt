package com.poswal.noor.feature.quran

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.poswal.noor.core.data.QuranRepository
import com.poswal.noor.core.data.Reading
import com.poswal.noor.core.data.ReadingStore
import com.poswal.noor.core.data.RoomNoteStore
import com.poswal.noor.core.data.SearchRepository
import com.poswal.noor.core.design.SourceLine
import com.poswal.noor.core.model.AyahRef
import com.poswal.noor.core.model.ShareText
import com.poswal.noor.core.model.Translation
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
    val copiedLabel = stringResource(R.string.copied)
    val scope = rememberCoroutineScope()
    val repository = remember { QuranRepository(QuranRepository.cacheDir(context.filesDir)) }
    val store = remember { ReadingStore(context) }
    val noteStore = remember { RoomNoteStore.create(context) }
    val searchRepository = remember { SearchRepository.create(context, repository) }
    val reading: Reading = remember(store) { store.reading }.collectAsState(initial = null).value ?: return

    val deviceLanguage = LocalConfiguration.current.locales[0].language
    val language = if (LANGUAGES.any { it.first == deviceLanguage }) deviceLanguage else "en"

    var openSurah by rememberSaveable { mutableStateOf(0) }
    var openAyah by rememberSaveable { mutableStateOf(1) }
    var choosing by rememberSaveable { mutableStateOf(false) }
    var chooserLanguage by rememberSaveable { mutableStateOf(language) }
    var attempt by rememberSaveable { mutableStateOf(0) }
    var showJuz by rememberSaveable { mutableStateOf(false) }
    var searching by rememberSaveable { mutableStateOf(false) }
    var tafsirSurah by rememberSaveable { mutableStateOf(0) }
    var tafsirAyah by rememberSaveable { mutableStateOf(1) }
    var noteSurah by rememberSaveable { mutableStateOf(0) }
    var noteAyah by rememberSaveable { mutableStateOf(1) }

    BackHandler(enabled = choosing || searching || openSurah != 0) {
        when {
            choosing -> choosing = false
            searching -> searching = false
            else -> openSurah = 0
        }
    }

    val names = load(language, attempt) { repository.surahNames(language) }
    val surahNames = (names as? Load.Done)?.value.orEmpty()
    val notes = remember(noteStore, openSurah) { noteStore.observeSurah(openSurah) }.collectAsState(initial = emptyMap()).value

    // Null while loading, when offline without a cache, or when the language has no tafsir: the menu item stays hidden.
    val tafsirSource = (load(language, attempt) { repository.tafsir(language) } as? Load.Done)?.value

    // First visit: take the first translation the source lists for the phone's language.
    var firstChoiceFailed by remember { mutableStateOf(false) }
    LaunchedEffect(reading.translation == null, attempt) {
        if (reading.translation == null) {
            firstChoiceFailed = false
            try {
                store.choose(repository.translations(language).first())
            } catch (ignored: IOException) {
                firstChoiceFailed = true
            }
        }
    }

    val translation = reading.translation
    val downloadSection: (@Composable () -> Unit)? = translation?.let { chosen ->
        val section: @Composable () -> Unit = { DownloadSection(chosen, repository, search = searchRepository) }
        section
    }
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
        searching -> SearchScreen(
            translation = translation,
            search = searchRepository,
            names = surahNames,
            onOpen = {
                searching = false
                openSurah = it.surah
                openAyah = it.ayah
            },
            onBack = { searching = false },
            modifier = modifier
        )
        openSurah == 0 -> QuranListScreen(
            names = surahNames,
            reading = reading,
            onOpen = {
                openSurah = it.surah
                openAyah = it.ayah
            },
            onChooseTranslation = { choosing = true },
            showJuz = showJuz,
            onShowJuz = { showJuz = it },
            modifier = modifier,
            downloadSection = downloadSection,
            onSearch = { searching = true }
        )
        else -> {
            val surah = openSurah
            val ayahs = if (translation == null) Load.Busy else load(translation, surah, attempt) { repository.surah(translation, surah) }
            if (ayahs is Load.Done && translation != null) {
                val openTafsir: (AyahRef) -> Unit = { ref ->
                    tafsirSurah = ref.surah
                    tafsirAyah = ref.ayah
                }
                val actions = AyahActions(
                    onBookmark = { scope.launch { store.toggleBookmark(it) } },
                    onShare = { ref, ayah -> context.share(ShareText.ayah(ref, ayah, shareSource(translation))) },
                    onCopy = { ref, ayah -> context.copyText(ShareText.ayah(ref, ayah, shareSource(translation)), copiedLabel) },
                    onTafsir = openTafsir.takeIf { tafsirSource != null },
                    onNote = { ref ->
                        noteSurah = ref.surah
                        noteAyah = ref.ayah
                    }
                )
                ReaderScreen(
                    title = surahName(surahNames, surah),
                    surah = surah,
                    startAyah = openAyah,
                    ayahs = ayahs.value,
                    translation = translation,
                    bookmarks = reading.bookmarks,
                    savedFont = reading.font,
                    actions = actions,
                    onFontSaved = { scope.launch { store.setFont(it) } },
                    onPosition = {
                        openAyah = it.ayah
                        scope.launch { store.setLastRead(it) }
                    },
                    onBack = { openSurah = 0 },
                    modifier = modifier,
                    notes = notes
                )
            } else {
                Column(
                    modifier = modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (ayahs == Load.Busy && !(translation == null && firstChoiceFailed)) {
                        Text(stringResource(R.string.loading), style = MaterialTheme.typography.bodyLarge)
                    } else {
                        Retry { attempt++ }
                    }
                    TextButton(onClick = { openSurah = 0 }) { Text(stringResource(R.string.back)) }
                }
            }
        }
    }

    if (tafsirSurah != 0 && tafsirSource != null) {
        TafsirDialog(repository, tafsirSource, tafsirSurah, tafsirAyah) { tafsirSurah = 0 }
    }

    if (noteSurah != 0 && noteSurah == openSurah) {
        val ref = AyahRef(noteSurah, noteAyah)
        val existing = notes[noteAyah]?.text.orEmpty()
        val saveNote: (String) -> Unit = { text ->
            scope.launch { noteStore.save(ref, text) }
            noteSurah = 0
        }
        val deleteNote: () -> Unit = {
            scope.launch { noteStore.delete(ref) }
            noteSurah = 0
        }
        NoteDialog(ref, existing, saveNote, deleteNote.takeIf { existing.isNotEmpty() }) { noteSurah = 0 }
    }
}

@Composable
private fun Retry(onRetry: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(stringResource(R.string.load_failed))
        Button(onClick = onRetry) { Text(stringResource(R.string.retry)) }
    }
}

private fun Context.copyText(text: String, confirmation: String) {
    getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText("ayah", text))
    // Android 13 and newer show their own "copied" confirmation.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) Toast.makeText(this, confirmation, Toast.LENGTH_SHORT).show()
}

private fun Context.share(text: String) {
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    startActivity(Intent.createChooser(send, null))
}

/** One ayah of the tafsir, shown exactly as received with its source line. */
@Composable
private fun TafsirDialog(repository: QuranRepository, source: Translation, surah: Int, ayah: Int, onClose: () -> Unit) {
    var attempt by remember { mutableStateOf(0) }
    val loaded = load(source, surah, attempt) { repository.surah(source, surah).firstOrNull { it.ayah == ayah } }
    AlertDialog(
        onDismissRequest = onClose,
        modifier = Modifier.testTag("tafsir_dialog"),
        title = { Text(stringResource(R.string.tafsir_title, surah, ayah)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                when (loaded) {
                    Load.Busy -> Text(stringResource(R.string.loading))
                    Load.Failed -> Retry { attempt++ }
                    is Load.Done -> {
                        val item = loaded.value
                        if (item == null) {
                            Text(stringResource(R.string.load_failed))
                        } else {
                            val direction = if (source.rightToLeft) TextDirection.Rtl else TextDirection.Ltr
                            val style = MaterialTheme.typography.bodyLarge.copy(textDirection = direction, textAlign = TextAlign.Start)
                            Text(text = item.translation, modifier = Modifier.testTag("tafsir_text"), style = style)
                            if (item.footnotes.isNotBlank()) Text(text = item.footnotes, style = style)
                            SourceLine(publisher = "QuranEnc.com", title = source.title, version = source.version)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose, modifier = Modifier.testTag("tafsir_close")) { Text(stringResource(R.string.done)) }
        }
    )
}
