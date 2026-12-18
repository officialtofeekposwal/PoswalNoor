package com.poswal.noor

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.poswal.noor.core.data.InMemoryNoteStore
import com.poswal.noor.core.design.PoswalNoorTheme
import com.poswal.noor.core.model.AyahRef
import com.poswal.noor.core.model.AyahText
import com.poswal.noor.core.model.NoteRules
import com.poswal.noor.core.model.ReaderFont
import com.poswal.noor.core.model.Translation
import com.poswal.noor.feature.quran.AyahActions
import com.poswal.noor.feature.quran.NoteDialog
import com.poswal.noor.feature.quran.ReaderScreen
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Tasks 6, 7, 8, 9, 11: Reader note add/edit/delete/blank-delete, surah isolation,
 * Light/Dark, 200% font, RTL, and TalkBack semantics. Uses made-up placeholder text only.
 */
@RunWith(AndroidJUnit4::class)
class NotesTest {
    @get:Rule
    val compose = createComposeRule()

    private val translation = Translation("sample_en", "en", "Sample", "1.0.0", false)
    private val rtlTranslation = Translation("sample_ur", "ur", "Sample Urdu", "1.0.0", true)
    private val ayahs = (1..5).map { AyahText(it, "arabic placeholder $it", "translation placeholder $it") }

    private fun textNodes(node: SemanticsNode): List<SemanticsNode> =
        (if (node.config.getOrNull(SemanticsProperties.Text) != null) listOf(node) else emptyList()) +
            node.children.flatMap(::textNodes)

    private fun assertNoSideClipping() {
        val root = compose.onRoot().fetchSemanticsNode()
        val width = root.size.width
        val bad = textNodes(root).filter { it.boundsInRoot.left < -1f || it.boundsInRoot.right > width + 1f }
        assertTrue("Clipped text: ${bad.map { it.config.getOrNull(SemanticsProperties.Text) }}", bad.isEmpty())
    }

    @Test
    fun addEditDeleteBlankDeleteAndSurahIsolation() {
        val store = InMemoryNoteStore()
        var currentSurah by mutableStateOf(1)
        compose.setContent {
            val scope = rememberCoroutineScope()
            val notes by remember(currentSurah) { store.observeSurah(currentSurah) }.collectAsState(emptyMap())
            var editing by remember { mutableStateOf<AyahRef?>(null) }
            PoswalNoorTheme(dark = false) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    ReaderScreen(
                        title = "Surah $currentSurah",
                        surah = currentSurah,
                        startAyah = 1,
                        ayahs = ayahs,
                        translation = translation,
                        bookmarks = emptyList(),
                        savedFont = ReaderFont(),
                        notes = notes,
                        actions = AyahActions({}, { _, _ -> }, { _, _ -> }, null, onNote = { editing = it }),
                        onFontSaved = {},
                        onPosition = {},
                        onBack = {}
                    )
                    editing?.let { ref ->
                        val existing = notes[ref.ayah]
                        val deleteAction: (() -> Unit)? = if (existing == null) {
                            null
                        } else {
                            {
                                scope.launch { store.delete(ref) }
                                editing = null
                            }
                        }
                        NoteDialog(
                            ref = ref,
                            initial = existing?.text.orEmpty(),
                            onSave = { text ->
                                scope.launch { store.save(ref, text) }
                                editing = null
                            },
                            onDelete = deleteAction,
                            onClose = { editing = null }
                        )
                    }
                }
            }
        }

        // Verify TalkBack custom action includes Add note (5 total: Bookmark, Share, Copy, Add note; no Tafsir here)
        val initialActions = compose.onNodeWithTag("reader_ayah_1").fetchSemanticsNode()
            .config.getOrNull(SemanticsActions.CustomActions).orEmpty()
        assertEquals(4, initialActions.size)
        assertTrue(initialActions.any { it.label == "Add note" })

        // Add note
        compose.onNodeWithTag("reader_ayah_1").performClick()
        compose.onNodeWithTag("reader_menu_1").performClick()
        compose.onNodeWithTag("reader_action_note").assertIsDisplayed().performClick()
        compose.onNodeWithTag("note_dialog").assertIsDisplayed()
        compose.onNodeWithTag("note_delete").assertDoesNotExist()
        compose.onNodeWithTag("note_input").performTextInput("first placeholder note")
        compose.onNodeWithText("22/${NoteRules.MAX_LENGTH}").assertExists()
        compose.onNodeWithTag("note_save").performClick()

        compose.onNodeWithTag("reader_note_1", useUnmergedTree = true).assertIsDisplayed()
            .assertTextContains("first placeholder note", substring = true)

        // TalkBack label updates to Edit note
        val updatedActions = compose.onNodeWithTag("reader_ayah_1").fetchSemanticsNode()
            .config.getOrNull(SemanticsActions.CustomActions).orEmpty()
        assertTrue(updatedActions.any { it.label == "Edit note" })

        // Edit and delete via note_delete
        compose.onNodeWithTag("reader_menu_1").performClick()
        compose.onNodeWithTag("reader_action_note").performClick()
        compose.onNodeWithTag("note_delete").assertIsDisplayed().performClick()
        compose.onNodeWithTag("reader_note_1", useUnmergedTree = true).assertDoesNotExist()

        // Blank save deletes existing note
        compose.onNodeWithTag("reader_menu_1").performClick()
        compose.onNodeWithTag("reader_action_note").performClick()
        compose.onNodeWithTag("note_input").performTextInput("to clear")
        compose.onNodeWithTag("note_save").performClick()
        compose.onNodeWithTag("reader_note_1", useUnmergedTree = true).assertIsDisplayed()

        compose.onNodeWithTag("reader_menu_1").performClick()
        compose.onNodeWithTag("reader_action_note").performClick()
        compose.onNodeWithTag("note_input").performTextClearance()
        compose.onNodeWithTag("note_input").performTextInput("   ")
        compose.onNodeWithTag("note_save").performClick()
        compose.onNodeWithTag("reader_note_1", useUnmergedTree = true).assertDoesNotExist()

        // Surah 2 vs Surah 1 isolation
        compose.runOnUiThread { currentSurah = 2 }
        compose.waitForIdle()
        compose.onNodeWithTag("reader_ayah_2").performClick()
        compose.onNodeWithTag("reader_menu_2").performClick()
        compose.onNodeWithTag("reader_action_note").performClick()
        compose.onNodeWithTag("note_input").performTextInput("surah 2 only")
        compose.onNodeWithTag("note_save").performClick()
        compose.onNodeWithTag("reader_note_2", useUnmergedTree = true).assertIsDisplayed()

        compose.runOnUiThread { currentSurah = 1 }
        compose.waitForIdle()
        compose.onNodeWithTag("reader_note_2", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun longNote2000Chars200PercentFontAndRtlInDarkDoNotClip() {
        val longText = "ملاحظة ".repeat(280).take(NoteRules.MAX_LENGTH)
        val store = InMemoryNoteStore()
        compose.setContent {
            val density = LocalDensity.current
            val scope = rememberCoroutineScope()
            val notes by remember { store.observeSurah(1) }.collectAsState(emptyMap())
            var editing by remember { mutableStateOf<AyahRef?>(null) }
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, 2f),
                LocalLayoutDirection provides LayoutDirection.Rtl
            ) {
                PoswalNoorTheme(dark = true) {
                    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        ReaderScreen(
                            title = "Sample",
                            surah = 1,
                            startAyah = 1,
                            ayahs = ayahs,
                            translation = rtlTranslation,
                            bookmarks = emptyList(),
                            savedFont = ReaderFont(),
                            notes = notes,
                            actions = AyahActions({}, { _, _ -> }, { _, _ -> }, null, onNote = { editing = it }),
                            onFontSaved = {},
                            onPosition = {},
                            onBack = {}
                        )
                        editing?.let { ref ->
                            NoteDialog(
                                ref = ref,
                                initial = notes[ref.ayah]?.text.orEmpty(),
                                onSave = {
                                    scope.launch { store.save(ref, it) }
                                    editing = null
                                },
                                onDelete = null,
                                onClose = { editing = null }
                            )
                        }
                    }
                }
            }
        }
        compose.onNodeWithTag("reader_ayah_1").performClick()
        compose.onNodeWithTag("reader_menu_1").performClick()
        compose.onNodeWithTag("reader_action_note").performClick()
        compose.onNodeWithTag("note_input").performTextReplacement(longText)
        compose.onNodeWithTag("note_save").performClick()
        compose.onNodeWithTag("reader_note_1", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        assertNoSideClipping()
    }
}
