package com.poswal.noor

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.poswal.noor.core.design.PoswalNoorTheme
import com.poswal.noor.core.prayer.AsrSchool
import com.poswal.noor.core.prayer.Method
import com.poswal.noor.core.prayer.PrayerSettings
import com.poswal.noor.feature.home.HomeScreen
import com.poswal.noor.feature.home.R as HomeR
import com.poswal.noor.feature.home.homeUiState
import java.time.Instant
import java.time.ZoneId
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Renders Home in Light and Dark, at 200% font and in right-to-left, and checks what a person would see. */
@RunWith(AndroidJUnit4::class)
class RenderingTest {
    @get:Rule
    val compose = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val state = homeUiState(
        now = Instant.parse("2026-12-15T09:00:00Z"),
        city = "New Delhi",
        zone = ZoneId.of("Asia/Kolkata"),
        settings = PrayerSettings(28.6139, 77.2090, Method.KARACHI, AsrSchool.STANDARD)
    )

    private fun show(dark: Boolean, fontScale: Float = 1f, rtl: Boolean = false) {
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale),
                LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr
            ) {
                PoswalNoorTheme(dark = dark) {
                    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        HomeScreen(state, onOpenTimes = {}, onOpenSettings = {}, onOpenLocation = {})
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    private fun backgroundLuminance(): Float {
        val pixels = compose.onRoot().captureToImage().toPixelMap()
        return pixels[2, 2].luminance()
    }

    private fun textNodes(node: SemanticsNode): List<SemanticsNode> =
        (if (node.config.getOrNull(SemanticsProperties.Text) != null) listOf(node) else emptyList()) +
            node.children.flatMap(::textNodes)

    /** Nothing may be cut off at the left or right edge. Scrolling down is fine. */
    private fun assertNoSideClipping() {
        val root = compose.onRoot().fetchSemanticsNode()
        val width = root.size.width
        val bad = textNodes(root).filter { it.boundsInRoot.left < -1f || it.boundsInRoot.right > width + 1f }
        assertTrue("Text outside the screen: ${bad.map { it.config.getOrNull(SemanticsProperties.Text) }}", bad.isEmpty())
    }

    private fun assertLastPrayerReachable() {
        compose.onNodeWithText(context.getString(HomeR.string.prayer_isha)).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun lightIsLight() {
        show(dark = false)
        assertTrue(backgroundLuminance() > 0.5f)
        compose.onNodeWithText("New Delhi").assertIsDisplayed()
    }

    @Test
    fun darkIsDark() {
        show(dark = true)
        assertTrue(backgroundLuminance() < 0.2f)
        compose.onNodeWithText("New Delhi").assertIsDisplayed()
    }

    @Test
    fun largeFontLightKeepsEverythingReachable() {
        show(dark = false, fontScale = 2f)
        assertNoSideClipping()
        assertLastPrayerReachable()
    }

    @Test
    fun largeFontDarkKeepsEverythingReachable() {
        show(dark = true, fontScale = 2f)
        assertNoSideClipping()
        assertLastPrayerReachable()
    }

    @Test
    fun rightToLeftMirrorsTheLayout() {
        show(dark = false, rtl = true)
        assertNoSideClipping()
        val root = compose.onRoot().fetchSemanticsNode()
        // English text keeps its own direction, so the mirrored layout is checked with the menu button: end of the card is the left side.
        val menu = compose.onNodeWithContentDescription(context.getString(HomeR.string.more_options)).fetchSemanticsNode()
        assertTrue("Menu button should sit on the left", menu.boundsInRoot.center.x < root.size.width / 2f)
    }

    @Test
    fun menuButtonIsLabelledAndBigEnough() {
        show(dark = false, fontScale = 2f)
        val button = compose.onNodeWithContentDescription(context.getString(HomeR.string.more_options)).fetchSemanticsNode()
        val minimum = 48 * context.resources.displayMetrics.density - 1f
        assertTrue("Touch target ${button.size}", button.size.width >= minimum && button.size.height >= minimum)
    }
}
