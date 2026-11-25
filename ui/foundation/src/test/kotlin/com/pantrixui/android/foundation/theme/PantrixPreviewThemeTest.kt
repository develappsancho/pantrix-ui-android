package com.pantrixui.android.foundation.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import com.pantrixui.android.foundation.a11y.PantrixPlatform
import com.pantrixui.android.foundation.adaptive.OverlayWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.adaptive.rememberOverlayWindow
import com.pantrixui.android.foundation.date.PantrixClock
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.date.rememberToday
import com.pantrixui.android.foundation.theme.preset.DesignPreset
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.shape.PantrixShapes
import com.pantrixui.android.foundation.token.shape.rememberPantrixShapes
import com.pantrixui.android.foundation.token.typography.PantrixTypography
import com.pantrixui.android.foundation.token.typography.buildPantrixTypography
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * The theme a preview shows a screen in: the dark or the light, the window and the clock it is given, Android's
 * conventions, and the app's own theme inside it, which keeps them.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PantrixPreviewThemeTest {
    /** The screen is in the dark given, with Android's conventions and motion reduced. */
    @Test
    fun the_screen_is_in_the_dark_it_is_given() = runComposeUiTest {
        var dark by mutableStateOf(true)
        val seen = mutableListOf<String>()
        setContent {
            PantrixPreviewTheme(dark = dark) {
                val written = when (PantrixTheme.colors) {
                    PantrixColors.Dark -> "dark"
                    PantrixColors.Light -> "light"
                    else -> "?"
                }
                val conventions = if (PantrixTheme.platform == PantrixPlatform.of()) "Android's" else "?"
                seen += "$written $conventions ${PantrixTheme.motion.reduceMotion}"
            }
        }
        waitForIdle()
        dark = false
        waitForIdle()
        assertEquals(listOf("dark Android's true", "light Android's true"), seen.distinct())
    }

    /** The app's own theme inside keeps the dark, with colours of its own preset. */
    @Test
    fun the_app_s_theme_inside_keeps_the_dark() = runComposeUiTest {
        var colors: PantrixColors? = null
        var platform: PantrixPlatform? = null
        setContent {
            PantrixPreviewTheme(dark = true) {
                PantrixTheme(preset = TestPreset) {
                    colors = PantrixTheme.colors
                    platform = PantrixTheme.platform
                }
            }
        }
        waitForIdle()
        assertEquals(TestPreset.colors(dark = true), colors, "the preset's dark colours")
        assertEquals(PantrixPlatform.of(), platform)
    }

    /** The screen reads the clock given, and the window given, which stands over the whole preview. */
    @Test
    fun the_screen_reads_the_clock_and_the_window_it_is_given() = runComposeUiTest {
        val noon = Instant.parse("2026-10-24T12:00:00Z")
        val clock = PantrixClock(object : Clock {
            override fun now(): Instant = noon
        }) { Duration.ZERO }
        var today: PantrixDate? = null
        var width: WindowWidthClass? = null
        lateinit var overlay: OverlayWindow
        setContent {
            PantrixPreviewTheme(window = PantrixWindow(DpSize(1440.dp, 900.dp)), clock = clock) {
                today = rememberToday()
                width = PantrixTheme.window.widthClass
                overlay = rememberOverlayWindow()
            }
        }
        waitForIdle()
        assertEquals(PantrixDate(2026, 10, 24), today)
        assertTrue(width != WindowWidthClass.Compact, "the window's class is $width")
        val frame = assertNotNull(overlay.frame, "the frame is placed")
        assertEquals(with(density) { onRoot().getBoundsInRoot().width.toPx() }, frame.width, 1f, "the frame's width")
    }
}

/** An app's preset, told from Pantrix's own colours by its scrim. */
private object TestPreset : DesignPreset {
    override val name: String = "Test"

    override fun colors(dark: Boolean): PantrixColors =
        (if (dark) PantrixColors.Dark else PantrixColors.Light).copy(scrim = Color.Green)

    @Composable
    override fun typography(): PantrixTypography = buildPantrixTypography()

    @Composable
    override fun shapes(): PantrixShapes = rememberPantrixShapes()
}
