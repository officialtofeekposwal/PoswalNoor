package com.poswal.noor.feature.quran

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poswal.noor.core.design.SourceLine
import com.poswal.noor.core.model.AyahRef
import com.poswal.noor.core.model.AyahText
import com.poswal.noor.core.model.Note
import com.poswal.noor.core.model.ReaderFont
import com.poswal.noor.core.model.ShareText
import com.poswal.noor.core.model.Translation
import kotlin.math.roundToInt

private const val PUBLISHER = ShareText.QURAN_PUBLISHER
private const val ARABIC_LINE_HEIGHT = 1.8f
private const val TRANSLATION_LINE_HEIGHT = 1.5f

/** What the reader can do with one ayah. Everything except reading lives in the ayah's menu. */
class AyahActions(
    val onBookmark: (AyahRef) -> Unit,
    val onShare: (AyahRef, AyahText) -> Unit,
    val onCopy: (AyahRef, AyahText) -> Unit,
    /** Null when the language has no tafsir: the menu item is then hidden. */
    val onTafsir: ((AyahRef) -> Unit)?,
    /** Null hides the note item. */
    val onNote: ((AyahRef) -> Unit)? = null
)

/** Text is shown exactly as received. Every card carries its source. */
@Composable
fun ReaderScreen(
    title: String,
    surah: Int,
    startAyah: Int,
    ayahs: List<AyahText>,
    translation: Translation,
    bookmarks: List<AyahRef>,
    savedFont: ReaderFont,
    actions: AyahActions,
    onFontSaved: (ReaderFont) -> Unit,
    onPosition: (AyahRef) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    notes: Map<Int, Note> = emptyMap()
) {
    val list = rememberLazyListState(initialFirstVisibleItemIndex = (startAyah - 1).coerceIn(0, ayahs.lastIndex))
    LaunchedEffect(list, surah) {
        snapshotFlow { list.firstVisibleItemIndex }.collect { onPosition(AyahRef(surah, it + 1)) }
    }
    var font by remember(savedFont) { mutableStateOf(savedFont) }
    var sizing by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable { mutableStateOf(0) }
    var menuAyah by rememberSaveable { mutableStateOf(0) }

    Column(modifier = modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onBack, modifier = Modifier.testTag("reader_back")) { Text(stringResource(R.string.back)) }
            TextButton(onClick = { sizing = true }, modifier = Modifier.testTag("reader_textSize")) {
                Text(stringResource(R.string.text_size))
            }
        }
        Heading(title)
        LazyColumn(state = list, modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(ayahs, key = { it.ayah }) { ayah ->
                val ref = AyahRef(surah, ayah.ayah)
                AyahCard(
                    surahTitle = title,
                    ref = ref,
                    ayah = ayah,
                    translation = translation,
                    font = font,
                    bookmarked = ref in bookmarks,
                    note = notes[ayah.ayah],
                    selected = selected == ayah.ayah,
                    menuOpen = menuAyah == ayah.ayah,
                    actions = actions,
                    onSelect = { selected = if (selected == ayah.ayah) 0 else ayah.ayah },
                    onOpenMenu = {
                        selected = ayah.ayah
                        menuAyah = ayah.ayah
                    },
                    onCloseMenu = { menuAyah = 0 }
                )
            }
        }
    }
    if (sizing) {
        FontDialog(font = font, onChange = { font = it }, onDone = {
            onFontSaved(font)
            sizing = false
        })
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AyahCard(
    surahTitle: String,
    ref: AyahRef,
    ayah: AyahText,
    translation: Translation,
    font: ReaderFont,
    bookmarked: Boolean,
    note: Note?,
    selected: Boolean,
    menuOpen: Boolean,
    actions: AyahActions,
    onSelect: () -> Unit,
    onOpenMenu: () -> Unit,
    onCloseMenu: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val bookmarkLabel = stringResource(if (bookmarked) R.string.remove_bookmark else R.string.bookmark)
    val noteLabel = stringResource(if (note == null) R.string.note_add else R.string.note_edit)
    val shareLabel = stringResource(R.string.share)
    val copyLabel = stringResource(R.string.copy)
    val tafsirLabel = stringResource(R.string.tafsir)
    val reference = stringResource(R.string.ayah_description, surahTitle, ref.ayah)
    // Long-press has a button alternative (the ⋮) and TalkBack actions, so no action depends on a gesture.
    val talkBackActions = buildList {
        add(
            CustomAccessibilityAction(bookmarkLabel) {
                actions.onBookmark(ref)
                true
            }
        )
        add(
            CustomAccessibilityAction(shareLabel) {
                actions.onShare(ref, ayah)
                true
            }
        )
        add(
            CustomAccessibilityAction(copyLabel) {
                actions.onCopy(ref, ayah)
                true
            }
        )
        actions.onNote?.let { openNote ->
            add(
                CustomAccessibilityAction(noteLabel) {
                    openNote(ref)
                    true
                }
            )
        }
        actions.onTafsir?.let { openTafsir ->
            add(
                CustomAccessibilityAction(tafsirLabel) {
                    openTafsir(ref)
                    true
                }
            )
        }
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reader_ayah_${ref.ayah}")
            .semantics { customActions = talkBackActions }
            .combinedClickable(
                onClick = onSelect,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onOpenMenu()
                }
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = "${ref.surah}:${ref.ayah}",
                    modifier = Modifier.semantics { contentDescription = reference },
                    style = MaterialTheme.typography.labelLarge
                )
                if (selected) {
                    AyahMenu(
                        ref = ref,
                        ayah = ayah,
                        bookmarkLabel = bookmarkLabel,
                        noteLabel = noteLabel,
                        open = menuOpen,
                        actions = actions,
                        onOpen = onOpenMenu,
                        onClose = onCloseMenu
                    )
                }
            }
            Text(
                text = ayah.arabic,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = font.arabic.sp,
                    lineHeight = (font.arabic * ARABIC_LINE_HEIGHT).sp,
                    textDirection = TextDirection.Rtl,
                    textAlign = TextAlign.Start
                )
            )
            val direction = if (translation.rightToLeft) TextDirection.Rtl else TextDirection.Ltr
            Text(
                text = ayah.translation,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = font.translation.sp,
                    lineHeight = (font.translation * TRANSLATION_LINE_HEIGHT).sp,
                    textDirection = direction,
                    textAlign = TextAlign.Start
                )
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
            if (note != null) {
                Text(
                    text = stringResource(R.string.note_label, note.text),
                    modifier = Modifier.fillMaxWidth().testTag("reader_note_${ref.ayah}"),
                    style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Content, textAlign = TextAlign.Start)
                )
            }
        }
    }
}

@Composable
private fun AyahMenu(
    ref: AyahRef,
    ayah: AyahText,
    bookmarkLabel: String,
    noteLabel: String,
    open: Boolean,
    actions: AyahActions,
    onOpen: () -> Unit,
    onClose: () -> Unit
) {
    val label = stringResource(R.string.more_options)
    Box {
        IconButton(
            onClick = onOpen,
            modifier = Modifier.size(48.dp).testTag("reader_menu_${ref.ayah}").semantics { contentDescription = label }
        ) {
            Text(text = "⋮", style = MaterialTheme.typography.titleLarge)
        }
        DropdownMenu(expanded = open, onDismissRequest = onClose) {
            MenuEntry(bookmarkLabel, "reader_action_bookmark", onClose) { actions.onBookmark(ref) }
            MenuEntry(stringResource(R.string.share), "reader_action_share", onClose) { actions.onShare(ref, ayah) }
            MenuEntry(stringResource(R.string.copy), "reader_action_copy", onClose) { actions.onCopy(ref, ayah) }
            actions.onNote?.let { openNote ->
                MenuEntry(noteLabel, "reader_action_note", onClose) { openNote(ref) }
            }
            actions.onTafsir?.let { openTafsir ->
                MenuEntry(stringResource(R.string.tafsir), "reader_action_tafsir", onClose) { openTafsir(ref) }
            }
        }
    }
}

@Composable
private fun MenuEntry(text: String, tag: String, close: () -> Unit, action: () -> Unit) {
    DropdownMenuItem(
        text = { Text(text) },
        modifier = Modifier.testTag(tag),
        onClick = {
            close()
            action()
        }
    )
}

@Composable
private fun FontDialog(font: ReaderFont, onChange: (ReaderFont) -> Unit, onDone: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDone,
        modifier = Modifier.testTag("reader_fontDialog"),
        title = { Text(stringResource(R.string.text_size)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val arabicLabel = stringResource(R.string.arabic_size, font.arabic)
                Text(arabicLabel)
                Slider(
                    value = font.arabic.toFloat(),
                    onValueChange = { onChange(font.withArabic(it.roundToInt())) },
                    valueRange = ReaderFont.ARABIC_RANGE.first.toFloat()..ReaderFont.ARABIC_RANGE.last.toFloat(),
                    steps = ReaderFont.ARABIC_RANGE.last - ReaderFont.ARABIC_RANGE.first - 1,
                    modifier = Modifier.testTag("reader_arabicSlider").semantics { contentDescription = arabicLabel }
                )
                val translationLabel = stringResource(R.string.translation_size, font.translation)
                Text(translationLabel)
                Slider(
                    value = font.translation.toFloat(),
                    onValueChange = { onChange(font.withTranslation(it.roundToInt())) },
                    valueRange = ReaderFont.TRANSLATION_RANGE.first.toFloat()..ReaderFont.TRANSLATION_RANGE.last.toFloat(),
                    steps = ReaderFont.TRANSLATION_RANGE.last - ReaderFont.TRANSLATION_RANGE.first - 1,
                    modifier = Modifier.testTag("reader_translationSlider").semantics { contentDescription = translationLabel }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDone, modifier = Modifier.testTag("reader_fontDone")) { Text(stringResource(R.string.done)) }
        }
    )
}

/** The source line used in shared text. */
fun shareSource(translation: Translation): String = ShareText.source(translation)
