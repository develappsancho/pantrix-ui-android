package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.progresscircle.PantrixProgressCircle
import com.pantrixui.android.components.elements.progresscircle.ProgressCircleStyle
import com.pantrixui.android.components.elements.progresscircle.progressOf
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A progress circle: how much of its whole a value is, what a screen reader hears of it, how large it is and where
 * what stands in its middle stands, and, in pixels, how far round its ring is filled and in what.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ProgressCircleTest {
    private val ring = TOLD_APART.primary.color
    private val trail = ring.copy(alpha = 0.2f).compositeOver(COLOR_PAGE)

    /** A value is a share of its whole: nought under nought, the whole past the whole, and nought for no number. */
    @Test
    fun a_value_is_a_share_of_its_whole() {
        val shares = listOf(0.0, 25.0, 50.0, 100.0, 130.0, -4.0, Double.NaN, Double.POSITIVE_INFINITY)
        assertEquals(listOf(0f, 0.25f, 0.5f, 1f, 1f, 0f, 0f, 1f), shares.map { progressOf(it, whole = 100.0) })
        assertEquals(listOf(0.375f, 1f), listOf(3.0, 8.0).map { progressOf(it, whole = 8.0) })
    }

    /** To a screen reader it is a progress bar with a name and the share it has reached, nought to one. */
    @Test
    fun a_screen_reader_is_told_a_progress_bar_with_its_share() = runComposeUiTest {
        var value by mutableStateOf(72)
        var name by mutableStateOf<String?>("Uploaded")
        setContent { TestTheme { PantrixProgressCircle(value, contentDescription = name, tagKey = "upload") } }
        val node = { onNodeWithTag(CIRCLE).fetchSemanticsNode().config }
        assertEquals(ProgressBarRangeInfo(0.72f, 0f..1f), node()[SemanticsProperties.ProgressBarRangeInfo])
        assertEquals("Uploaded", saidOf(CIRCLE))
        value = 130
        name = null
        waitForIdle()
        assertEquals(ProgressBarRangeInfo(1f, 0f..1f), node()[SemanticsProperties.ProgressBarRangeInfo])
        assertTrue(SemanticsProperties.ContentDescription !in node(), "a circle with no name says none")
    }

    /** The share is of the whole that is given: three of eight steps, a quarter of a half. */
    @Test
    fun the_share_is_of_the_whole_that_is_given() = runComposeUiTest {
        var steps by mutableStateOf<Pair<Number, Number>>(3 to 8)
        setContent { TestTheme { PantrixProgressCircle(value = steps.first, max = steps.second, tagKey = "upload") } }
        val info = { onNodeWithTag(CIRCLE).fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo] }
        assertEquals(ProgressBarRangeInfo(0.375f, 0f..1f), info())
        // A whole of one, or of less, is a whole.
        steps = 0.25 to 0.5
        waitForIdle()
        assertEquals(ProgressBarRangeInfo(0.5f, 0f..1f), info())
    }

    /** A whole of nothing, or of less, is refused, and the refusal says what it was given. */
    @Test
    fun a_whole_of_nothing_is_refused() = runComposeUiTest {
        val refused = assertFailsWith<IllegalArgumentException> {
            setContent { TestTheme { PantrixProgressCircle(value = 3, max = 0) } }
        }
        assertEquals("The whole a progress circle fills is more than nought: 0", refused.message)
    }

    /**
     * A circle is as large as its style says, 56dp where nothing says otherwise, and a size on its modifier is its
     * own. What stands in its middle is in its middle, with the room the ring leaves inside itself.
     */
    @Test
    fun a_circle_is_as_large_as_its_style_says_with_its_content_in_its_middle() = runComposeUiTest {
        var style by mutableStateOf<ProgressCircleStyle?>(null)
        var size by mutableStateOf<Dp?>(null)
        var fills by mutableStateOf(false)
        setContent {
            TestTheme {
                PantrixProgressCircle(
                    value = 40,
                    modifier = size?.let { Modifier.size(it) } ?: Modifier,
                    style = style,
                    tagKey = "upload"
                ) {
                    Box((if (fills) Modifier.fillMaxSize() else Modifier.size(10.dp, 6.dp)).testTag(CONTENT))
                }
            }
        }
        assertEquals(DpRect(0.dp, 0.dp, 56.dp, 56.dp), boundsOf(CIRCLE))
        assertEquals(DpRect(23.dp, 25.dp, 33.dp, 31.dp), boundsOf(CONTENT))
        fills = true
        waitForIdle()
        assertEquals(DpRect(6.dp, 6.dp, 50.dp, 50.dp), boundsOf(CONTENT), "inside a ring of 6dp")
        style = ProgressCircleStyle(size = 96.dp, strokeWidth = 10.dp)
        waitForIdle()
        assertEquals(DpRect(0.dp, 0.dp, 96.dp, 96.dp), boundsOf(CIRCLE))
        assertEquals(DpRect(10.dp, 10.dp, 86.dp, 86.dp), boundsOf(CONTENT))
        size = 40.dp
        waitForIdle()
        assertEquals(DpRect(0.dp, 0.dp, 40.dp, 40.dp), boundsOf(CIRCLE), "a size on the modifier is the circle's")
    }

    /**
     * The ring is filled clockwise from twelve o'clock as far round as the share, in the brand's colour over a
     * faint ring of the same that shows the whole: none of it for nought, and all of it for the whole.
     */
    @Test
    fun the_ring_is_filled_clockwise_from_twelve_o_clock() = runComposeUiTest {
        var value by mutableStateOf(50)
        setContent { ColorPage(colors = TOLD_APART) { PantrixProgressCircle(value, tagKey = "upload") } }
        val half = circle()
        assertClose(ring, half.at(90f), "filled at three o'clock")
        assertClose(ring, half.at(170f), "and nearly to six")
        assertClose(trail, half.at(270f), "the track at nine o'clock")
        assertClose(trail, half.at(350f), "and nearly back at twelve")
        assertClose(COLOR_PAGE, half[MIDDLE, MIDDLE], "the page in its middle")
        assertClose(COLOR_PAGE, half[2, 2], "and outside it")
        value = 0
        waitForIdle()
        assertFalse(circle().shows(ring), "nothing is filled at nought")
        assertClose(trail, circle().at(10f), "the track is whole")
        value = 100
        waitForIdle()
        listOf(10f, 100f, 190f, 280f, 350f).forEach { turn -> assertClose(ring, circle().at(turn), "whole at $turn") }
    }

    /**
     * The filled part has round ends: at a quarter its two ends go half the ring's width past twelve and past
     * three o'clock, and no further.
     */
    @Test
    fun the_filled_part_has_round_ends() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { PantrixProgressCircle(value = 25, tagKey = "upload") } }
        val drawn = circle()
        // The ring is 24 pixels thick, its middle 100 from the circle's: the round of an end reaches 12 past it.
        assertClose(ring, drawn[MIDDLE - 7, MIDDLE - 100], "just before twelve o'clock, in the round of the end")
        assertClose(trail, drawn[MIDDLE - 18, MIDDLE - 99], "and the track past it")
        assertClose(ring, drawn[MIDDLE + 100, MIDDLE + 7], "just past three o'clock, in the round of the end")
        assertClose(trail, drawn[MIDDLE + 99, MIDDLE + 18], "and the track past it")
    }

    /**
     * The ring is the largest circle its box holds, in the middle of it: in a box wider than it is tall it leaves
     * the same room on both sides.
     */
    @Test
    fun the_ring_is_in_the_middle_of_its_box() = runComposeUiTest {
        var wide by mutableStateOf(false)
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixProgressCircle(
                    value = 100,
                    modifier = if (wide) Modifier.size(80.dp, 56.dp) else Modifier,
                    tagKey = "upload"
                )
            }
        }
        val square = circle().boundsOf(ring)
        assertEquals(listOf(0, 0, 2 * MIDDLE, 2 * MIDDLE), square?.let { listOf(it.left, it.top, it.right, it.bottom) })
        wide = true
        waitForIdle()
        val inBox = circle().boundsOf(ring)
        // The box is 320 pixels wide and 224 tall: 48 are left at each side of the ring.
        assertEquals(listOf(48, 0, 272, 2 * MIDDLE), inBox?.let { listOf(it.left, it.top, it.right, it.bottom) })
    }

    /** The ring is as thick as the style says, and no thicker than a quarter of its circle. */
    @Test
    fun the_ring_is_as_thick_as_the_style_says_and_keeps_its_hole() = runComposeUiTest {
        var stroke by mutableStateOf(6.dp)
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixProgressCircle(value = 100, style = ProgressCircleStyle(strokeWidth = stroke), tagKey = "upload")
            }
        }

        // Along the level through the middle, from the circle's edge at three o'clock inwards.
        fun thick(): Int = circle().let { drawn ->
            (MIDDLE until 2 * MIDDLE).count { x -> drawn[x, MIDDLE].isCloseTo(ring) }
        }
        assertTrue(thick() in 23..24, "six dp: ${thick()} pixels")
        stroke = 12.dp
        waitForIdle()
        assertTrue(thick() in 47..48, "twelve dp: ${thick()} pixels")
        stroke = 40.dp
        waitForIdle()
        assertTrue(thick() in 55..56, "no thicker than a quarter of the circle: ${thick()} pixels")
        assertClose(COLOR_PAGE, circle()[MIDDLE, MIDDLE], "half the circle's width is left for its hole")
    }

    /**
     * The ring is in the colour it is given and its track in a faint share of that, or in a track colour of its
     * own; on a fill it is drawn in what is written there.
     */
    @Test
    fun the_ring_takes_its_colour_or_the_colour_written_where_it_stands() = runComposeUiTest {
        var color by mutableStateOf(OWN_PURPLE)
        var track by mutableStateOf(Color.Unspecified)
        var onFill by mutableStateOf(false)
        setContent {
            ColorPage(colors = TOLD_APART) {
                if (onFill) {
                    PantrixSurface(color = TOLD_APART.primary.color) {
                        PantrixProgressCircle(value = 50, tagKey = "upload")
                    }
                } else {
                    PantrixProgressCircle(value = 50, color = color, trackColor = track, tagKey = "upload")
                }
            }
        }
        assertClose(OWN_PURPLE, circle().at(90f), "its own colour")
        assertClose(OWN_PURPLE.copy(alpha = 0.2f).compositeOver(COLOR_PAGE), circle().at(270f), "a fifth of it")
        track = OWN_AMBER
        waitForIdle()
        assertClose(OWN_AMBER, circle().at(270f), "its own track")
        assertClose(OWN_PURPLE, circle().at(90f), "under its own ring")
        onFill = true
        waitForIdle()
        val written = TOLD_APART.primary.onColor
        assertClose(written, circle().at(90f), "on the brand's fill, what is written there")
        assertClose(written.copy(alpha = 0.2f).compositeOver(TOLD_APART.primary.color), circle().at(270f), "a fifth")
    }

    /** The ring fills the same way in a language read from the right, as a clock's hand goes. */
    @Test
    fun the_ring_fills_clockwise_in_a_language_read_from_the_right() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    PantrixProgressCircle(value = 25, tagKey = "upload")
                }
            }
        }
        assertClose(ring, circle().at(45f), "between twelve and three")
        assertClose(trail, circle().at(315f), "not between nine and twelve")
    }

    /** A change of the value moves the ring to it, and with the system's reduced motion it is there at once. */
    @Test
    fun the_ring_goes_to_a_new_value_unless_motion_is_reduced() = runComposeUiTest {
        mainClock.autoAdvance = false
        var value by mutableStateOf(0)
        var motion by mutableStateOf(PantrixMotion())
        setContent {
            ColorPage(motion = motion, colors = TOLD_APART) { PantrixProgressCircle(value, tagKey = "upload") }
        }
        advanceTimeByFrame()
        value = 100
        advanceTimeByFrame()
        advanceTimeBy(MOVING / 3)
        val between = circle()
        assertClose(ring, between.at(20f), "it has left twelve o'clock")
        assertClose(trail, between.at(340f), "and has not come round")
        advanceTimeBy(MOVING * 2)
        assertClose(ring, circle().at(340f), "and it arrives")
        motion = PantrixMotion(reduceMotion = true)
        advanceTimeByFrame()
        value = 0
        advanceTimeByFrame()
        advanceTimeByFrame()
        assertFalse(circle().shows(ring), "with reduced motion it is at its value at once")
    }

    /** The tests' circle as it is drawn: 224 pixels across on the colour page. */
    private fun ComposeUiTest.circle(): PixelMap = drawnAs(CIRCLE)

    /** The colour in the middle of the ring's width at [turn] degrees clockwise from twelve o'clock. */
    private fun PixelMap.at(turn: Float): Color {
        val point = pointOn(IntSize(width, height), turn, far = 1f, reach = STROKE / 2f)
        return this[point.x.roundToInt(), point.y.roundToInt()]
    }

    private companion object {
        const val CIRCLE = "ProgressCircle_upload"
        const val CONTENT = "content"

        /** The middle of a circle of 56dp at four pixels to a dp, and its ring's 6dp. */
        const val MIDDLE = 112
        const val STROKE = 24

        /** Longer than the ring takes to go to a value, in milliseconds. */
        const val MOVING = 300L
    }
}
