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
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.poswal.noor.core.data.OfflineDownloads
import com.poswal.noor.core.data.QuranRepository
import com.poswal.noor.core.data.ReadingStore
import com.poswal.noor.core.design.PoswalNoorTheme
import com.poswal.noor.core.model.QuranIndex
import com.poswal.noor.core.model.Translation
import com.poswal.noor.feature.quran.QuranTab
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
 * Tasks 5, 8, 9: Offline download block UI states, 200% font, RTL, Light/Dark,
 * 48dp touch target, and TalkBack labels. Uses made-up placeholder text only.
 */
@RunWith(AndroidJUnit4::class)
class OfflineDownloadTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val cacheRoot = QuranRepository.cacheDir(context.filesDir)
    private val sampleTranslation = Translation("sample_offline", "ur", "Sample Urdu", "1.0.0", true)
    private val fallbackTranslation = Translation("english_saheeh", "en", "Saheeh International", "1.0.0", false)
    private var previousTranslation: Translation? = null

    @Before
    fun saveReading() {
        previousTranslation = runBlocking { ReadingStore(context).reading.first().translation }
    }

    @After
    fun cleanup() {
        OfflineDownloads.cancel(context, sampleTranslation)
        File(cacheRoot, sampleTranslation.key).deleteRecursively()
        runBlocking { ReadingStore(context).choose(previousTranslation ?: fallbackTranslation) }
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
    fun offerStartsWorkShowsStatusAndProgressAndCancelReturnsToOffer() {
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
            compose.onAllNodesWithTag("quran_download_offer").fetchSemanticsNodes().isNotEmpty()
        }
        val offerNode = compose.onNodeWithTag("quran_download_offer").assertIsDisplayed().fetchSemanticsNode()
        val minPx = 48 * context.resources.displayMetrics.density - 1f
        assertTrue("Offer touch height ${offerNode.touchBoundsInRoot.height} < $minPx", offerNode.touchBoundsInRoot.height >= minPx)
        assertTrue("Offer missing label", offerNode.config.getOrNull(SemanticsProperties.Text)?.isNotEmpty() == true)

        compose.onNodeWithTag("quran_download_offer").performClick()
        compose.waitUntil(5_000L) {
            compose.onAllNodesWithTag("quran_download_cancel").fetchSemanticsNodes().isNotEmpty()
        }
        val statusNode = compose.onNodeWithTag("quran_download_status").assertIsDisplayed().fetchSemanticsNode()
        assertTrue("Status missing text", statusNode.config.getOrNull(SemanticsProperties.Text)?.isNotEmpty() == true)
        compose.onNodeWithTag("quran_download_progress").assertIsDisplayed()

        val cancelNode = compose.onNodeWithTag("quran_download_cancel").assertIsDisplayed().fetchSemanticsNode()
        assertTrue("Cancel touch height ${cancelNode.touchBoundsInRoot.height} < $minPx", cancelNode.touchBoundsInRoot.height >= minPx)
        assertTrue("Cancel missing label", cancelNode.config.getOrNull(SemanticsProperties.Text)?.isNotEmpty() == true)

        compose.onNodeWithTag("quran_download_cancel").performClick()
        compose.waitUntil(5_000L) {
            compose.onAllNodesWithTag("quran_download_offer").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun savedState200PercentFontRtlAndDarkDoNotClip() {
        val dir = File(cacheRoot, "${sampleTranslation.key}/${sampleTranslation.version}")
        dir.mkdirs()
        for (s in 1..QuranIndex.SURAH_COUNT) {
            File(dir, "$s.json").writeText("{}")
        }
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
            compose.onAllNodesWithTag("quran_download_saved").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("quran_download_saved").assertIsDisplayed()
        assertTrue(compose.onAllNodesWithTag("quran_download_mobile").fetchSemanticsNodes().isEmpty())
        compose.onNodeWithTag("quran_download_size").assertIsDisplayed()
        compose.onNodeWithTag("quran_download_delete").assertIsDisplayed()
        assertNoSideClipping()
    }
}
