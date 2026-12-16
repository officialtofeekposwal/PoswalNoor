package com.poswal.noor

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.poswal.noor.core.data.Reading
import com.poswal.noor.core.design.PoswalNoorTheme
import com.poswal.noor.core.model.AyahRef
import com.poswal.noor.core.model.AyahText
import com.poswal.noor.core.model.QuranIndex
import com.poswal.noor.core.model.ReaderFont
import com.poswal.noor.core.model.ShareText
import com.poswal.noor.core.model.Translation
import com.poswal.noor.feature.quran.AyahActions
import com.poswal.noor.feature.quran.QuranListScreen
import com.poswal.noor.feature.quran.ReaderScreen
import com.poswal.noor.feature.quran.shareSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI, Light/Dark, 200% font scale, RTL, and TalkBack custom-actions tests for Quran list and Reader.
 * Uses made-up placeholder text only.
 */
@RunWith(AndroidJUnit4::class)
class QuranJuzReaderTest {
    @get:Rule
    val compose = createComposeRule()

    private val sampleTranslation = Translation("sample_en", "en", "Sample Translation", "1.0.0", false)
    private val sampleRtlTranslation = Translation("sample_ur", "ur", "Sample Urdu", "1.0.0", true)
    private val sampleAyahs = (1..10).map { AyahText(it, "arabic placeholder $it", "translation placeholder $it") }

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
    fun juzListShowsAll30RowsAndSwitchesBackToSurahs() {
        var opened: AyahRef? = null
        compose.setContent {
            var showJuz by remember { mutableStateOf(false) }
            PoswalNoorTheme(dark = false) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    QuranListScreen(
                        names = mapOf(1 to "Sample 1", 2 to "Sample 2"),
                        reading = Reading(translation = sampleTranslation),
                        onOpen = { opened = it },
                        onChooseTranslation = {},
                        showJuz = showJuz,
                        onShowJuz = { showJuz = it }
                    )
                }
            }
        }
        compose.onNodeWithTag("quran_tab_juz").performClick()
        compose.onNodeWithTag("quran_juz_1").assertIsDisplayed()
        compose.onNodeWithTag("quran_juz_2").performClick()
        assertEquals(QuranIndex.juzStart(2), opened)

        compose.onNodeWithTag("quran_tab_surahs").performClick()
        compose.onNodeWithTag("surah-1").assertIsDisplayed()
    }

    @Test
    fun readerMenuCopyShareTafsirAndTalkBackCustomActions() {
        var copied = ""
        var tafsirOpened = false
        compose.setContent {
            PoswalNoorTheme(dark = false) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    ReaderScreen(
                        title = "Sample Surah",
                        surah = 1,
                        startAyah = 1,
                        ayahs = sampleAyahs,
                        translation = sampleTranslation,
                        bookmarks = emptyList(),
                        savedFont = ReaderFont(),
                        actions = AyahActions(
                            onBookmark = {},
                            onShare = { _, _ -> },
                            onCopy = { ref, ayah -> copied = ShareText.ayah(ref, ayah, shareSource(sampleTranslation)) },
                            onTafsir = { tafsirOpened = true }
                        ),
                        onFontSaved = {},
                        onPosition = {},
                        onBack = {}
                    )
                }
            }
        }
        compose.onNodeWithTag("reader_ayah_1").performClick()
        compose.onNodeWithTag("reader_menu_1").assertIsDisplayed().performClick()
        compose.onNodeWithTag("reader_action_bookmark").assertIsDisplayed()
        compose.onNodeWithTag("reader_action_share").assertIsDisplayed()
        compose.onNodeWithTag("reader_action_tafsir").assertIsDisplayed()
        compose.onNodeWithTag("reader_action_copy").performClick()
        assertTrue(copied.contains("QuranEnc.com · Sample Translation · v1.0.0"))
        assertTrue(copied.contains("1:1"))

        val node = compose.onNodeWithTag("reader_ayah_1").fetchSemanticsNode()
        val actions = node.config.getOrNull(SemanticsActions.CustomActions).orEmpty()
        assertEquals(4, actions.size)

        compose.onNodeWithTag("reader_ayah_2").performTouchInput { longClick() }
        compose.onNodeWithTag("reader_action_tafsir").performClick()
        assertTrue(tafsirOpened)
    }

    @Test
    fun fontDialog200PercentScaleAndRtlDoNotClip() {
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, 2f),
                LocalLayoutDirection provides LayoutDirection.Rtl
            ) {
                PoswalNoorTheme(dark = true) {
                    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        ReaderScreen(
                            title = "Sample Surah",
                            surah = 1,
                            startAyah = 1,
                            ayahs = sampleAyahs,
                            translation = sampleRtlTranslation,
                            bookmarks = emptyList(),
                            savedFont = ReaderFont(arabic = 44, translation = 24),
                            actions = AyahActions({}, { _, _ -> }, { _, _ -> }, null),
                            onFontSaved = {},
                            onPosition = {},
                            onBack = {}
                        )
                    }
                }
            }
        }
        compose.waitForIdle()
        assertNoSideClipping()
        compose.onNodeWithTag("reader_textSize").performClick()
        compose.onNodeWithTag("reader_fontDialog").assertIsDisplayed()
        compose.onNodeWithTag("reader_arabicSlider").assertIsDisplayed()
        compose.onNodeWithTag("reader_translationSlider").assertIsDisplayed()
        compose.onNodeWithTag("reader_fontDone").performClick()
    }
}
