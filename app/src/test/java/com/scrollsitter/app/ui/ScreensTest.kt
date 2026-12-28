package com.scrollsitter.app.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.Density
import com.scrollsitter.app.data.Day
import com.scrollsitter.app.data.UserSettings
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate

/** Also saves a picture of each screen to build/screens for a visual check. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h860dp-xhdpi")
class ScreensTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val today = LocalDate.of(2026, 3, 4)
    private val settings = UserSettings(goal = "fitness")
    private val counts = listOf(38, 51, 22, null, 47, 30)

    private fun show(name: String, fontScale: Float = 1f, content: @Composable () -> Unit) {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                ScrollsitterTheme(content)
            }
        }
        val file = File("build/screens/$name.png").apply { parentFile!!.mkdirs() }
        compose.waitForIdle()
        val view = compose.activity.window.decorView
        val picture = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        compose.runOnUiThread { view.draw(Canvas(picture)) }
        file.outputStream().use { picture.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Composable
    private fun Home(shorts: Int, off: Boolean = false, onTurnOn: () -> Unit = {}) {
        val days = (counts + shorts).mapIndexedNotNull { i, count ->
            count?.let { Day(today.minusDays(6L - i).toEpochDay(), it, 50) }
        }
        HomeScreen(days, today, 50, off, onTurnOn, {}, {})
    }

    @Test fun homeCosy() {
        show("home-cosy") { Home(12) }
        compose.onNodeWithContentDescription("12 Shorts watched today. Your limit is 50.").assertIsDisplayed()
        compose.onNodeWithContentDescription("Nook the armchair, smiling").assertIsDisplayed()
        compose.onNodeWithContentDescription("Sunday: counting was off").assertExists()
        compose.onNodeWithText("5 days within your limit").assertDoesNotExist()
        compose.onNodeWithText("4 days within your limit").assertExists()
    }

    @Test fun homeCurious() = show("home-curious") { Home(30) }

    @Config(qualifiers = "+night")
    @Test fun homeDrowsyDark() = show("home-drowsy-dark") { Home(44) }

    @Test fun homeOff() {
        var tapped = false
        show("home-off") { Home(50, off = true) { tapped = true } }
        compose.onNodeWithText("Turn on counting").performClick()
        assertEquals(true, tapped)
    }

    @Test fun homeLargeText() = show("home-large-text", 2f) { Home(123) }

    @Test fun welcome() = show("welcome") { WelcomeScreen {} }

    @Test fun goalIsRequired() {
        show("goal") { GoalScreen(UserSettings()) { _, _ -> } }
        compose.onNodeWithText("Next").assertIsNotEnabled()
    }

    @Test fun limitMustBeANumberInRange() {
        var saved = 0
        show("limit") { LimitScreen(settings) { saved = it } }
        compose.onNodeWithText("50").performTextReplacement("0")
        compose.onNodeWithText("Next").assertIsNotEnabled()
        compose.onNodeWithContentDescription("5 more").performClick()
        compose.onNodeWithText("Next").performClick()
        assertEquals(5, saved)
    }

    @Test fun disclosureOffersBothChoicesWithLargeText() {
        show("disclosure-large-text", 2f) { DisclosureScreen({}, {}) }
        compose.onNodeWithText("I agree").assertIsDisplayed()
        compose.onNodeWithText("Not now").assertIsDisplayed()
    }

    @Test fun disclosure() = show("disclosure") { DisclosureScreen({}, {}) }

    @Test fun enable() = show("enable") { EnableScreen(false, 0, {}, {}, {}) }

    @Test fun liveCount() = show("live-count") { EnableScreen(true, 3, {}, {}, {}) }

    @Test fun pause() {
        show("pause") { PauseScreen(settings, 2, {}, {}, {}) }
        compose.onNodeWithText("15 minutes for fitness?").assertIsDisplayed()
        compose.onNodeWithText("5 more minutes").assertIsDisplayed()
    }

    @Config(qualifiers = "+night")
    @Test fun pauseWithoutExtraTimeStillLeadsBackToYouTube() {
        show("pause-none-left-dark") { PauseScreen(settings, 0, {}, {}, {}) }
        compose.onNodeWithText("5 more minutes").assertDoesNotExist()
        compose.onNodeWithText("Back to YouTube").assertIsDisplayed()
    }
}
