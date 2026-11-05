package com.pantrixui.android.foundation.primitives

import androidx.compose.foundation.background
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * The press overlay answers each interaction when it comes, not once the animation before it has run its course.
 *
 * The overlay is opaque black over white here, so a pixel's darkness is how far the press has come: 0 untouched, 1
 * fully pressed. Its spring takes about 170ms to settle either way.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PantrixPressIndicationTest {
    private val source = MutableInteractionSource()

    /** A cancelled press is no tap, so there is nothing to finish showing. */
    @Test
    fun a_cancelled_press_fades_at_once() = runComposeUiTest {
        showPressable()
        val press = PressInteraction.Press(Offset.Zero)
        source.tryEmit(press)
        mainClock.advanceTimeByFrame()
        source.tryEmit(PressInteraction.Cancel(press))
        mainClock.advanceTimeBy(150)
        val pressed = pressed()
        assertTrue(pressed < 0.1f, "the overlay is at $pressed 150ms after the press was cancelled")
    }

    /** The other way to get it wrong: a release that fades at once would leave the quickest tap unseen. */
    @Test
    fun a_quick_tap_is_seen() = runComposeUiTest {
        showPressable()
        val press = PressInteraction.Press(Offset.Zero)
        source.tryEmit(press)
        source.tryEmit(PressInteraction.Release(press))
        mainClock.advanceTimeBy(50)
        val pressed = pressed()
        assertTrue(pressed > 0.25f, "a tap shows only $pressed of the press 50ms in")
    }

    @Test
    fun a_press_during_a_fade_shows_at_once() = runComposeUiTest {
        showPressable()
        val first = PressInteraction.Press(Offset.Zero)
        source.tryEmit(first)
        mainClock.advanceTimeBy(400)
        source.tryEmit(PressInteraction.Release(first))
        mainClock.advanceTimeBy(50)
        source.tryEmit(PressInteraction.Press(Offset.Zero))
        mainClock.advanceTimeBy(100)
        val pressed = pressed()
        assertTrue(pressed > 0.5f, "the second press shows only $pressed 100ms in")
    }

    /**
     * The tap's fade waits for the tap's press to finish, and the second press cuts that press short: the fade must not
     * then start over the press being held.
     */
    @Test
    fun a_press_held_right_after_a_tap_stays_pressed() = runComposeUiTest {
        showPressable()
        val tap = PressInteraction.Press(Offset.Zero)
        source.tryEmit(tap)
        source.tryEmit(PressInteraction.Release(tap))
        mainClock.advanceTimeBy(50)
        source.tryEmit(PressInteraction.Press(Offset.Zero))
        mainClock.advanceTimeBy(400)
        val pressed = pressed()
        assertTrue(pressed > 0.9f, "a press held right after a tap is at $pressed")
    }

    private fun ComposeUiTest.showPressable() {
        mainClock.autoAdvance = false
        setContent {
            Box(
                Modifier
                    .testTag(TAG)
                    .size(24.dp)
                    .background(Color.White)
                    .indication(source, PantrixPressIndication(pressColor = Color.Black, pressAlpha = 1f))
            )
        }
        mainClock.advanceTimeByFrame()
    }

    /** How far the press has come, read off the middle pixel. */
    private fun ComposeUiTest.pressed(): Float {
        val pixels = onNodeWithTag(TAG).captureToImage().toPixelMap()
        return 1f - pixels[pixels.width / 2, pixels.height / 2].red
    }

    private companion object {
        const val TAG = "pressable"
    }
}
