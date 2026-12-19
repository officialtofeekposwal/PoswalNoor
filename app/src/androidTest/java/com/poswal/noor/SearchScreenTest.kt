package com.poswal.noor

import android.content.Context
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.poswal.noor.core.data.QuranRepository
import com.poswal.noor.core.data.ReadingStore
import com.poswal.noor.core.design.PoswalNoorTheme
import com.poswal.noor.core.model.QuranIndex
import com.poswal.noor.core.model.Translation
import com.poswal.noor.feature.quran.QuranTab
import com.poswal.noor.feature.quran.R as QuranR
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Task 4: Search screen UI tests using made-up placeholder text only.
 */
@RunWith(AndroidJUnit4::class)
class SearchScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val cacheRoot = QuranRepository.cacheDir(context.filesDir)
    private val sampleTranslation = Translation("sample_search_ui", "ur", "Sample Urdu Search", "1.0", true)
    private val fallbackTranslation = Translation("english_rwwad", "en", "English Translation - Rowwad Translation Center", "1.0.22", false)
    private var previousTranslation: Translation? = null

    @Before
    fun saveReading() {
        previousTranslation = runBlocking { ReadingStore(context).reading.first().translation }
    }

    @After
    fun cleanup() {
        File(cacheRoot, sampleTranslation.key).deleteRecursively()
        runBlocking { ReadingStore(context).choose(previousTranslation ?: fallbackTranslation) }
    }

    private fun writePlaceholderSurah112(translation: Translation) {
        val dir = File(cacheRoot, "${translation.key}/${translation.version}")
        dir.mkdirs()
        val rows = (1..QuranIndex.ayahCount(112)).joinToString(",") { aya ->
            val text = if (aya == 1) "mercy unique token one" else "other placeholder $aya"
            """{"aya":"$aya","arabic_text":"ٱلرَّحْمَـٰنِ","translation":"$text"}"""
        }
        File(dir, "112.json").writeText("""{"result":[$rows]}""")
    }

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
    fun nothingSavedShowsNothingSavedStatusAndNoRetry() {
        File(cacheRoot, sampleTranslation.key).deleteRecursively()
        runBlocking { ReadingStore(context).choose(sampleTranslation) }
        compose.setContent {
            PoswalNoorTheme(dark = false) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    QuranTab()
                }
            }
        }

        compose.waitUntil(5_000L) {
            compose.onAllNodesWithTag("quran_search").fetchSemanticsNodes().isNotEmpty()
        }
        val searchBtn = compose.onNodeWithTag("quran_search").assertIsDisplayed().fetchSemanticsNode()
        val minPx = 48 * context.resources.displayMetrics.density - 1f
        assertTrue("quran_search touch height ${searchBtn.touchBoundsInRoot.height} < $minPx", searchBtn.touchBoundsInRoot.height >= minPx)

        compose.onNodeWithTag("quran_search").performClick()
        compose.waitUntil(5_000L) {
            compose.onAllNodesWithTag("search_input").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("search_input").assertIsEnabled()
        val expected = context.getString(QuranR.string.search_nothing_saved)
        compose.waitUntil(5_000L) {
            val txt = compose.onNodeWithTag("search_status").fetchSemanticsNode()
                .config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty()
            txt == expected
        }
        assertTrue(compose.onAllNodesWithTag("search_retry").fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodesWithTag("search_partial").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun partialIndexSearchOpensReaderAtAyahAndHandles200PercentFontRtlDark() {
        File(cacheRoot, sampleTranslation.key).deleteRecursively()
        writePlaceholderSurah112(sampleTranslation)
        runBlocking { ReadingStore(context).choose(sampleTranslation) }

        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, 2f),
                LocalLayoutDirection provides LayoutDirection.Rtl
            ) {
                PoswalNoorTheme(dark = true) {
                    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        QuranTab()
                    }
                }
            }
        }

        compose.waitUntil(5_000L) {
            compose.onAllNodesWithTag("quran_search").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("quran_search").performClick()
        compose.waitUntil(10_000L) {
            compose.onAllNodesWithTag("search_partial").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("search_partial").assertIsDisplayed()
        assertTrue(compose.onAllNodesWithTag("search_retry").fetchSemanticsNodes().isEmpty())
        assertNoSideClipping()

        compose.onNodeWithTag("search_input").performTextInput("mercy")
        compose.waitUntil(5_000L) {
            compose.onAllNodesWithTag("search_result_112_1").fetchSemanticsNodes().isNotEmpty()
        }
        val resultNode = compose.onNodeWithTag("search_result_112_1").assertIsDisplayed().fetchSemanticsNode()
        val minPx = 48 * context.resources.displayMetrics.density - 1f
        assertTrue("result touch height ${resultNode.touchBoundsInRoot.height} < $minPx", resultNode.touchBoundsInRoot.height >= minPx)

        compose.onNodeWithTag("search_result_112_1").performClick()
        compose.waitUntil(5_000L) {
            compose.onAllNodesWithTag("reader_ayah_1").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("reader_ayah_1").assertIsDisplayed()
    }
}
