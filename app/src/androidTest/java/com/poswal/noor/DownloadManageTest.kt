package com.poswal.noor

import android.content.Context
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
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
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.poswal.noor.core.data.OfflineDownloads
import com.poswal.noor.core.data.QuranRepository
import com.poswal.noor.core.data.ReadingStore
import com.poswal.noor.core.data.SearchRepository
import com.poswal.noor.core.data.SearchResult
import com.poswal.noor.core.data.SettingsStore
import com.poswal.noor.core.database.ContentDatabase
import com.poswal.noor.core.database.SearchAyahEntity
import com.poswal.noor.core.design.PoswalNoorTheme
import com.poswal.noor.core.model.QuranIndex
import com.poswal.noor.core.model.SearchQuery
import com.poswal.noor.core.model.SearchText
import com.poswal.noor.core.model.Translation
import com.poswal.noor.feature.quran.QuranTab
import com.poswal.noor.feature.quran.R as QuranR
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Tasks 2 & 3: SettingsStore.allowMobileData, SearchRepository.forget / SearchDao.deleteTranslation,
 * mobile data switch UI, and delete/keep dialog UI tests using made-up placeholder text only.
 */
@RunWith(AndroidJUnit4::class)
class DownloadManageTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val cacheRoot = QuranRepository.cacheDir(context.filesDir)
    private val sampleTranslation = Translation("sample_manage", "ur", "Sample Manage", "1.0", true)
    private val fallbackTranslation = Translation("english_rwwad", "en", "English Translation - Rowwad Translation Center", "1.0.22", false)
    private var previousTranslation: Translation? = null
    private var previousMobileData = false

    @Before
    fun saveState() {
        runBlocking {
            previousTranslation = ReadingStore(context).reading.first().translation
            previousMobileData = SettingsStore(context).settings.first().allowMobileData
            SettingsStore(context).update { it.copy(allowMobileData = false) }
        }
    }

    @After
    fun restoreState() {
        OfflineDownloads.cancel(context, sampleTranslation)
        File(cacheRoot, sampleTranslation.key).deleteRecursively()
        runBlocking {
            ReadingStore(context).choose(previousTranslation ?: fallbackTranslation)
            SettingsStore(context).update { it.copy(allowMobileData = previousMobileData) }
        }
    }

    private fun writePlaceholderSurah(root: File, translation: Translation, surah: Int, text: String) {
        val dir = File(root, "${translation.key}/${translation.version}").apply { mkdirs() }
        val count = QuranIndex.ayahCount(surah)
        val rows = (1..count).joinToString(",") { aya ->
            """{"aya":"$aya","arabic_text":"نور","translation":"$text $aya"}"""
        }
        File(dir, "$surah.json").writeText("""{"result":[$rows]}""")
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
    fun settingsStoreAllowMobileDataDefaultsFalseAndRoundTrips() = runBlocking {
        val store = SettingsStore(context)
        assertFalse(store.settings.first().allowMobileData)

        store.update { it.copy(allowMobileData = true) }
        assertTrue(store.settings.first().allowMobileData)

        store.update { it.copy(allowMobileData = false) }
        assertFalse(store.settings.first().allowMobileData)
    }

    @Test
    fun searchDaoDeleteTranslationAndRepositoryForgetOnlyRemoveTargetTranslation() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, ContentDatabase::class.java).allowMainThreadQueries().build()
        try {
            val dao = db.search()
            dao.replaceSurah(
                "t1",
                "1.0",
                1,
                listOf(SearchAyahEntity(0, "t1", "1.0", 1, 1, "نور", SearchText.forIndex("targettoken"))),
                10L
            )
            dao.replaceSurah(
                "t2",
                "1.0",
                1,
                listOf(SearchAyahEntity(0, "t2", "1.0", 1, 1, "نور", SearchText.forIndex("keeptoken"))),
                10L
            )
            dao.deleteTranslation("t1", "1.0")
            assertTrue(dao.indexedSurahs("t1", "1.0").isEmpty())
            assertTrue(dao.search("t1", "1.0", SearchQuery.match("targettoken")!!, 10).isEmpty())
            assertEquals(listOf(1), dao.indexedSurahs("t2", "1.0"))
            assertEquals(1, dao.search("t2", "1.0", SearchQuery.match("keeptoken")!!, 10).size)
        } finally {
            db.close()
        }

        val tempDir = File(context.cacheDir, "forget_repo_${System.currentTimeMillis()}")
        val t1 = Translation("forget_t1", "en", "Forget One", "1.0", false)
        val t2 = Translation("forget_t2", "en", "Forget Two", "1.0", false)
        try {
            writePlaceholderSurah(tempDir, t1, 112, "alphaforget")
            writePlaceholderSurah(tempDir, t2, 112, "betakeep")
            val quran = QuranRepository(tempDir)
            val search = SearchRepository.create(context, quran)
            search.sync(t1)
            search.sync(t2)

            search.forget(t1)
            assertTrue((search.search(t1, "alphaforget") as SearchResult.Found).hits.isEmpty())
            assertEquals(4, (search.search(t2, "betakeep") as SearchResult.Found).hits.size)
        } finally {
            tempDir.deleteRecursively()
            context.deleteDatabase(ContentDatabase.FILE_NAME)
        }
    }

    @Test
    fun mobileDataSwitchTogglesOfferLabelHas48dpRoleAndLabelAndDeleteKeepConfirmWorks() {
        File(cacheRoot, sampleTranslation.key).deleteRecursively()
        writePlaceholderSurah(cacheRoot, sampleTranslation, 112, "deleteui")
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
            compose.onAllNodesWithTag("quran_download_mobile").fetchSemanticsNodes().isNotEmpty()
        }
        val switchNode = compose.onNodeWithTag("quran_download_mobile").assertIsDisplayed().fetchSemanticsNode()
        val minPx = 48 * context.resources.displayMetrics.density - 1f
        assertTrue("Switch touch height ${switchNode.touchBoundsInRoot.height} < $minPx", switchNode.touchBoundsInRoot.height >= minPx)
        assertEquals(Role.Switch, switchNode.config.getOrNull(SemanticsProperties.Role))
        assertTrue(switchNode.config.getOrNull(SemanticsProperties.Text)?.isNotEmpty() == true)
        assertNoSideClipping()

        val offerWifi = context.getString(QuranR.string.download_offer)
        val offerAny = context.getString(QuranR.string.download_offer_any)
        val offerNode1 = compose.onNodeWithTag("quran_download_offer").fetchSemanticsNode()
        assertEquals(offerWifi, offerNode1.config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text })

        compose.onNodeWithTag("quran_download_mobile").performClick()
        compose.waitUntil(5_000L) {
            compose.onNodeWithTag("quran_download_offer").fetchSemanticsNode()
                .config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text } == offerAny
        }

        compose.onNodeWithTag("quran_download_mobile").performClick()
        compose.waitUntil(5_000L) {
            compose.onNodeWithTag("quran_download_offer").fetchSemanticsNode()
                .config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text } == offerWifi
        }

        // Size & Delete dialog: Keep retains file, Confirm deletes file.
        compose.onNodeWithTag("quran_download_size").assertIsDisplayed()
        compose.onNodeWithTag("quran_download_delete").assertIsDisplayed().performClick()
        compose.waitUntil(5_000L) {
            compose.onAllNodesWithTag("quran_download_delete_keep").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("quran_download_delete_keep").performClick()
        compose.waitUntil(5_000L) {
            compose.onAllNodesWithTag("quran_download_size").fetchSemanticsNodes().isNotEmpty()
        }

        compose.onNodeWithTag("quran_download_delete").performClick()
        compose.waitUntil(5_000L) {
            compose.onAllNodesWithTag("quran_download_delete_confirm").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("quran_download_delete_confirm").performClick()
        compose.waitUntil(5_000L) {
            compose.onAllNodesWithTag("quran_download_size").fetchSemanticsNodes().isEmpty()
        }
        assertTrue(compose.onAllNodesWithTag("quran_download_saved").fetchSemanticsNodes().isEmpty())
    }
}
