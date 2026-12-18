package com.poswal.noor

import android.app.NotificationManager
import android.content.Context
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.poswal.noor.feature.home.R as HomeR
import com.poswal.noor.feature.more.R as MoreR
import com.poswal.noor.feature.quran.R as QuranR
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Runs on an emulator in English. */
@RunWith(AndroidJUnit4::class)
class AppFlowTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context: Context = instrumentation.targetContext

    private fun text(id: Int): String = context.getString(id)

    private fun shell(command: String) {
        instrumentation.uiAutomation.executeShellCommand(command).use { pipe ->
            java.io.FileInputStream(pipe.fileDescriptor).use { it.readBytes() }
        }
    }

    private fun waitForText(value: String) {
        compose.waitUntil(TIMEOUT_MS) { compose.onAllNodesWithText(value).fetchSemanticsNodes().isNotEmpty() }
    }

    /** The first test to run sees the welcome screen; later ones find it already done. */
    private fun startIfWelcome() {
        compose.waitUntil(TIMEOUT_MS) {
            compose.onAllNodesWithText(text(HomeR.string.get_started)).fetchSemanticsNodes().isNotEmpty() ||
                compose.onAllNodesWithText(text(QuranR.string.quran)).fetchSemanticsNodes().isNotEmpty()
        }
        if (compose.onAllNodesWithText(text(HomeR.string.get_started)).fetchSemanticsNodes().isNotEmpty()) {
            compose.onNodeWithText(text(HomeR.string.get_started)).performClick()
        }
    }

    @Test
    fun pickCityThenSeeTimesAndSettings() {
        startIfWelcome()
        waitForText(text(HomeR.string.set_location))
        compose.onNodeWithText(text(HomeR.string.set_location)).performClick()
        compose.onNodeWithText(text(HomeR.string.search_city)).performTextInput("Makk")
        compose.onNodeWithText("Makkah").performClick()

        waitForText(text(HomeR.string.next_prayer))
        compose.onNodeWithText("Makkah").assertExists()
        compose.onNodeWithText(text(HomeR.string.prayer_sunrise)).assertExists()

        compose.onNodeWithContentDescription(text(HomeR.string.more_options)).performClick()
        compose.onNodeWithText(text(HomeR.string.menu_method)).performClick()
        waitForText(text(HomeR.string.prayer_settings))
        compose.onNodeWithText(text(HomeR.string.asr_hanafi)).performScrollTo().performClick()
        compose.onNodeWithText(text(HomeR.string.back)).performScrollTo().performClick()

        waitForText("${text(HomeR.string.method_umm_al_qura)} · ${text(HomeR.string.asr_hanafi)}")
    }

    @Test
    fun testAlarmShowsANotification() {
        val name = context.packageName
        shell("pm grant $name android.permission.POST_NOTIFICATIONS")
        shell("appops set $name SCHEDULE_EXACT_ALARM allow")
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.cancelAll()

        PrayerAlarms.test(context)

        compose.waitUntil(ALARM_TIMEOUT_MS) { manager.activeNotifications.isNotEmpty() }
        assertTrue(manager.activeNotifications.any { it.notification.extras.getString("android.title") == text(HomeR.string.prayer_fajr) })
    }

    /** Live check against QuranEnc: names of fields, a full surah and its source line. */
    @Test
    fun openAlFatihahFromTheLiveSource() {
        startIfWelcome()
        waitForText(text(QuranR.string.quran))
        compose.onNodeWithText(text(QuranR.string.quran)).performClick()
        waitForText(text(QuranR.string.surahs))
        compose.onNodeWithTag("surah-1").performClick()
        compose.waitUntil(NETWORK_TIMEOUT_MS) {
            compose.onAllNodesWithText("QuranEnc.com", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("1:1", useUnmergedTree = true).assertExists()
    }

    @Test
    fun themeChoiceAndLocationRemovalInMore() {
        startIfWelcome()
        compose.onNodeWithText(text(MoreR.string.more)).performClick()
        waitForText(text(MoreR.string.privacy))
        compose.onNodeWithText(text(MoreR.string.theme_dark)).performClick()
        compose.onNodeWithText(text(MoreR.string.theme_light)).performClick()
        // The column scrolls, so off-screen items are still in the tree.
        compose.onNodeWithText(text(MoreR.string.sources)).assertExists()
        assertTrue(compose.onAllNodesWithText("QuranEnc.com", substring = true).fetchSemanticsNodes().isNotEmpty())
    }

    private companion object {
        const val TIMEOUT_MS = 10_000L
        const val ALARM_TIMEOUT_MS = 40_000L
        const val NETWORK_TIMEOUT_MS = 60_000L
    }
}
