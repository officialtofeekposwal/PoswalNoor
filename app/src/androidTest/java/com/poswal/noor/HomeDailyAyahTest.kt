package com.poswal.noor

import android.content.Context
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.poswal.noor.core.data.QuranRepository
import com.poswal.noor.core.data.ReadingStore
import com.poswal.noor.core.design.PoswalNoorTheme
import com.poswal.noor.core.model.AyahRef
import com.poswal.noor.core.model.DailyAyah
import com.poswal.noor.core.model.QuranIndex
import com.poswal.noor.core.model.Translation
import com.poswal.noor.core.prayer.AsrSchool
import com.poswal.noor.core.prayer.Method
import com.poswal.noor.core.prayer.PrayerSettings
import com.poswal.noor.feature.home.DailyAyahCard
import com.poswal.noor.feature.home.HomeScreen
import com.poswal.noor.feature.home.homeUiState
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Tasks 5-10: Home daily ayah card states, date change, long ayah (2:282),
 * Light/Dark, 200% font scale, RTL, TalkBack labels, and 48dp touch target.
 * Uses made-up placeholder text only.
 */
@RunWith(AndroidJUnit4::class)
class HomeDailyAyahTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val state = homeUiState(
        now = Instant.parse("2026-12-17T09:00:00Z"),
        city = "New Delhi",
        zone = ZoneId.of("Asia/Kolkata"),
        settings = PrayerSettings(28.6139, 77.2090, Method.KARACHI, AsrSchool.STANDARD)
    )

    private fun writePlaceholderSurahCache(translation: Translation, surah: Int, longTextForAyah: Int? = null) {
        val dir = File(QuranRepository.cacheDir(context.filesDir), "${translation.key}/${translation.version}")
        dir.mkdirs()
        val count = QuranIndex.ayahCount(surah)
        val rows = (1..count).joinToString(",") { aya ->
            val arabic = if (aya == longTextForAyah) "عربي ".repeat(200).trim() else "placeholder arabic $surah:$aya"
            val trans = if (aya == longTextForAyah) "placeholder long translation ".repeat(60).trim() else "placeholder trans $surah:$aya"
            """{"aya":"$aya","arabic_text":"$arabic","translation":"$trans"}"""
        }
        File(dir, "$surah.json").writeText("""{"result":[$rows]}""")
    }

    private fun findDateFor(target: AyahRef): LocalDate {
        val base = LocalDate.of(2026, 1, 1)
        for (d in 0L until QuranIndex.totalAyahs.toLong()) {
            val candidate = base.plusDays(d)
            if (DailyAyah.refFor(candidate) == target) return candidate
        }
        error("Target $target not found in 6236-day cycle")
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

    private fun showHome(date: LocalDate, dark: Boolean, fontScale: Float = 1f, rtl: Boolean = false) {
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale),
                LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr
            ) {
                PoswalNoorTheme(dark = dark) {
                    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        HomeScreen(
                            state = state,
                            onOpenTimes = {},
                            onOpenSettings = {},
                            onOpenLocation = {},
                            dailyAyah = { DailyAyahCard(date) }
                        )
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun readyStateDateChangeTalkBackAndLightDarkWorkWithCachedPlaceholder() {
        val date1 = LocalDate.of(2026, 12, 17)
        val date2 = date1.plusDays(1)
        val ref1 = DailyAyah.refFor(date1)
        val ref2 = DailyAyah.refFor(date2)

        val translation = Translation("sample_daily_en", "en", "Sample Daily", "1.0.0", false)
        writePlaceholderSurahCache(translation, ref1.surah)
        writePlaceholderSurahCache(translation, ref2.surah)
        runBlocking { ReadingStore(context).choose(translation) }

        var activeDate by mutableStateOf(date1)
        var activeDark by mutableStateOf(false)
        compose.setContent {
            PoswalNoorTheme(dark = activeDark) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    HomeScreen(
                        state = state,
                        onOpenTimes = {},
                        onOpenSettings = {},
                        onOpenLocation = {},
                        dailyAyah = { DailyAyahCard(activeDate) }
                    )
                }
            }
        }
        compose.waitUntil(5_000L) {
            runCatching { compose.onNodeWithTag("home_dailyAyahArabic").fetchSemanticsNode() }.isSuccess
        }
        compose.onNodeWithTag("home_dailyAyah").assertIsDisplayed()
        compose.onNodeWithTag("home_dailyAyahArabic").assertTextEquals("placeholder arabic ${ref1.surah}:${ref1.ayah}")
        compose.onNodeWithTag("home_dailyAyahTranslation").assertTextEquals("placeholder trans ${ref1.surah}:${ref1.ayah}")
        compose.onNodeWithText("QuranEnc.com · Sample Daily · v1.0.0", substring = true).assertExists()
        compose.onNodeWithContentDescription("Daily ayah, ${ref1.surah}:${ref1.ayah}").assertExists()
        compose.onNodeWithTag("home_dailyAyahShare").performScrollTo().assertIsDisplayed()
        assertNoSideClipping()

        // Date +1 day changes the ayah deterministically and renders cleanly in Dark mode too.
        compose.runOnUiThread {
            activeDate = date2
            activeDark = true
        }
        compose.waitUntil(5_000L) {
            runCatching {
                compose.onNodeWithTag("home_dailyAyahArabic").assertTextEquals("placeholder arabic ${ref2.surah}:${ref2.ayah}")
                true
            }.getOrDefault(false)
        }
        assertNoSideClipping()
    }

    @Test
    fun longAyah2_282At200PercentFontAndRtlDoesNotClipAndShareIs48dp() {
        val date282 = findDateFor(AyahRef(2, 282))
        val rtlTranslation = Translation("sample_daily_ur", "ur", "Sample Urdu", "1.0.0", true)
        writePlaceholderSurahCache(rtlTranslation, 2, longTextForAyah = 282)
        runBlocking { ReadingStore(context).choose(rtlTranslation) }

        showHome(date282, dark = true, fontScale = 2f, rtl = true)
        compose.waitUntil(5_000L) {
            runCatching { compose.onNodeWithTag("home_dailyAyahArabic").fetchSemanticsNode() }.isSuccess
        }
        assertNoSideClipping()
        val shareNode = compose.onNodeWithTag("home_dailyAyahShare").performScrollTo().assertIsDisplayed().fetchSemanticsNode()
        val minPx = 48 * context.resources.displayMetrics.density - 1f
        assertTrue("Share touch height ${shareNode.size.height} < $minPx", shareNode.size.height >= minPx)
    }

    @Test
    fun missingUncachedTranslationShowsRetryButton() {
        val badTranslation = Translation("nonexistent_test_key_000", "en", "Missing", "1.0.0", false)
        File(QuranRepository.cacheDir(context.filesDir), badTranslation.key).deleteRecursively()
        runBlocking { ReadingStore(context).choose(badTranslation) }

        showHome(LocalDate.of(2026, 12, 17), dark = false)
        compose.waitUntil(15_000L) {
            runCatching { compose.onNodeWithTag("home_dailyAyahRetry").fetchSemanticsNode() }.isSuccess
        }
        compose.onNodeWithTag("home_dailyAyahRetry").performScrollTo().assertIsDisplayed()
    }
}
