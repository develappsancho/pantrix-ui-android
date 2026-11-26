package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.pointAbout
import com.pantrixui.android.components.chart.gauge.GaugeSegment
import com.pantrixui.android.components.chart.gauge.PantrixGauge
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * What a gauge draws, looked at in pixels: its arc filled up to its value, its segments faint under that or in full
 * under a needle, the needle and its hub, the scale's ends written under the arc's, and how the arc goes to a value.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class GaugeColorsTest {
    private val bar = TOLD_APART.chart[0]
    private val track = TOLD_APART.divider
    private val ink = TOLD_APART.textSecondary

    /** A gauge of the tests' size, which the page's four pixels to a dp make 800 wide and 600 tall. */
    @Composable
    private fun Dial(
        value: Number?,
        segments: List<GaugeSegment> = emptyList(),
        needle: Boolean = false,
        style: ChartStyle? = null,
        colors: ChartColors? = null
    ) {
        Box(Modifier.width(WIDE)) {
            PantrixGauge(
                value = value,
                modifier = Modifier.height(TALL),
                segments = segments,
                needle = needle,
                style = style,
                colors = colors,
                tagKey = "load"
            )
        }
    }

    /**
     * The arc goes three quarters of the way round, open at the bottom, and is filled from where the scale begins
     * up to the value: half of it for a half, a quarter for a quarter, none for nought and all of it for the most.
     */
    @Test
    fun the_arc_is_filled_from_where_the_scale_begins_up_to_the_value() = runComposeUiTest {
        var value by mutableStateOf<Number?>(50)
        setContent { ColorPage(colors = TOLD_APART) { Dial(value) } }
        val half = gauge()
        val dial = half.dial(bar, track)
        listOf(0.05f, 0.25f, 0.45f).forEach { share -> assertClose(bar, half.on(dial, share), "filled at $share") }
        listOf(0.55f, 0.75f, 0.95f).forEach { share -> assertClose(track, half.on(dial, share), "bare at $share") }
        // Straight under the middle the arc is open, and inside it is the page.
        assertClose(COLOR_PAGE, half[dial.x, dial.y + dial.outer - WIDTH / 2], "the open foot of the arc")
        assertClose(COLOR_PAGE, half[dial.x + dial.outer / 2, dial.y], "inside the arc")
        // Its two ends are as low as each other, an eighth of a turn under the level through the middle.
        val low = (dial.outer * sqrt(0.5f)).roundToInt()
        assertTrue(abs(assertNotNull(half.boundsOf(bar)).bottom - (dial.y + low)) <= 2, "where the scale begins")
        assertTrue(abs(assertNotNull(half.boundsOf(track)).bottom - (dial.y + low)) <= 2, "and where it ends")
        listOf(25 to 0.25f, 0 to 0f, 100 to 1f, 150 to 1f, -10 to 0f).forEach { (given, share) ->
            value = given
            waitForIdle()
            val drawn = gauge()
            val filled = drawn.countOf(bar).toFloat() / (drawn.countOf(bar) + drawn.countOf(track))
            assertTrue(abs(filled - share) < 0.01f, "$given of a hundred fills $filled of the arc")
        }
    }

    /** The arc is as thick as the style says, and in the colours a chart is given. */
    @Test
    fun the_arc_is_as_thick_as_the_style_says() = runComposeUiTest {
        var style by mutableStateOf<ChartStyle?>(null)
        var colors by mutableStateOf<ChartColors?>(null)
        setContent { ColorPage(colors = TOLD_APART) { Dial(value = 100, style = style, colors = colors) } }

        // Down the upright through the middle, from the arc's top.
        fun thick(color: Color): Int = gauge().let { drawn ->
            val dial = drawn.dial(color)
            (0 until dial.y).count { y -> drawn[dial.x, y].isCloseTo(color) }
        }
        assertTrue(abs(thick(bar) - WIDTH) <= 1, "sixteen dp: ${thick(bar)} pixels")
        style = ChartStyle(gaugeWidth = 8.dp)
        waitForIdle()
        assertTrue(abs(thick(bar) - WIDTH / 2) <= 1, "eight dp: ${thick(bar)} pixels")
        colors = ChartColors(series = listOf(OWN_PURPLE), grid = OWN_PINK)
        waitForIdle()
        assertTrue(abs(thick(OWN_PURPLE) - WIDTH / 2) <= 1, "in the chart's own colour")
        assertFalse(gauge().shows(bar))
    }

    /**
     * A gauge with segments fills its arc in the colour of the segment the value has reached, over the segments in
     * a faint shade of their own colours.
     */
    @Test
    fun the_arc_is_filled_in_the_colour_of_the_segment_the_value_has_reached() = runComposeUiTest {
        var value by mutableStateOf(72)
        setContent { ColorPage(colors = TOLD_APART) { Dial(value, segments = THREE) } }
        val faint = { color: Color -> color.copy(alpha = 0.25f).compositeOver(COLOR_PAGE) }
        val high = gauge()
        val dial = high.dial(OWN_ORANGE, faint(OWN_ORANGE), faint(OWN_BROWN))
        listOf(0.1f, 0.4f, 0.7f).forEach { share -> assertClose(OWN_ORANGE, high.on(dial, share), "filled at $share") }
        assertClose(faint(OWN_ORANGE), high.on(dial, 0.8f), "the rest of the segment it is in, faint")
        assertClose(faint(OWN_BROWN), high.on(dial, 0.93f), "the segment after it, faint")
        assertFalse(high.shows(OWN_TEAL), "the arc is in one colour, not in each segment's")
        value = 40
        waitForIdle()
        val normal = gauge()
        assertClose(OWN_TEAL, normal.on(dial, 0.2f), "filled in the first segment's colour")
        assertClose(faint(OWN_TEAL), normal.on(dial, 0.5f), "the rest of it faint")
        assertClose(faint(OWN_ORANGE), normal.on(dial, 0.7f), "and the next")
        // The value a segment ends at is that segment's.
        value = 60
        waitForIdle()
        assertClose(OWN_TEAL, gauge().on(dial, 0.3f), "sixty is still the first segment's")
    }

    /** A segment that names no colour is drawn in the chart colour of its place, and the scale it leaves is plain. */
    @Test
    fun a_segment_takes_the_chart_colour_of_its_place() = runComposeUiTest {
        val two = listOf(GaugeSegment(upTo = 40), GaugeSegment(upTo = 70))
        setContent { ColorPage(colors = TOLD_APART) { Dial(value = 20, segments = two, needle = true) } }
        val drawn = gauge()
        val dial = drawn.dial(TOLD_APART.chart[0], TOLD_APART.chart[1], track)
        assertClose(TOLD_APART.chart[0], drawn.on(dial, 0.2f), "the first segment")
        assertClose(TOLD_APART.chart[1], drawn.on(dial, 0.55f), "the second")
        assertClose(track, drawn.on(dial, 0.85f), "what no segment covers")
    }

    /**
     * A needle is read against the segments: they are drawn in their full colours, a gap apart, with no filled arc,
     * and the hand points from its hub at the value.
     */
    @Test
    fun a_needle_is_read_against_the_segments_in_their_full_colours() = runComposeUiTest {
        var value by mutableStateOf(50)
        setContent { ColorPage(colors = TOLD_APART) { Dial(value, segments = THREE, needle = true) } }
        val drawn = gauge()
        val dial = drawn.dial(OWN_TEAL, OWN_ORANGE, OWN_BROWN)
        listOf(0.3f to OWN_TEAL, 0.7f to OWN_ORANGE, 0.93f to OWN_BROWN).forEach { (share, color) ->
            assertClose(color, drawn.on(dial, share), "the segment at $share")
        }
        assertClose(COLOR_PAGE, drawn.on(dial, 0.6f), "the gap between two segments")
        assertClose(COLOR_PAGE, drawn.on(dial, 0.85f), "and the next gap")
        // At half the scale the hand points straight up: its hub on the middle, its tip just short of the arc.
        assertClose(ink, drawn[dial.x, dial.y], "the hub")
        assertClose(ink, drawn[dial.x, dial.y - dial.outer / 2], "the hand, halfway up")
        // A slim hand: its foot is two fifths of the arc's width across, and it is narrower than that halfway up.
        listOf(-1, 1).forEach { side ->
            val beside = dial.x + side * WIDTH * 2 / 5
            assertClose(COLOR_PAGE, drawn[beside, dial.y - dial.outer / 2], "nothing beside the hand, halfway up")
            assertClose(COLOR_PAGE, drawn[dial.x + side * WIDTH, dial.y - WIDTH / 8], "nor beside its hub")
        }
        assertClose(COLOR_PAGE, drawn[dial.x, dial.y - (dial.outer - WIDTH) + 6], "it stops short of the arc")
        assertClose(COLOR_PAGE, drawn[dial.x, dial.y + dial.outer / 3], "and has no tail")
        // The hub is round about the middle, two fifths of the arc's width in radius: under the middle too.
        assertClose(ink, drawn[dial.x, dial.y + WIDTH / 4], "the hub under the middle")
        assertClose(COLOR_PAGE, drawn[dial.x, dial.y + WIDTH / 2 + 4], "and no further than its radius")
        value = 100
        waitForIdle()
        val most = gauge()
        val toTheEnd = pointAbout(Offset(dial.x.toFloat(), dial.y.toFloat()), dial.outer / 2f, 135f)
        assertClose(ink, most[toTheEnd.x.roundToInt(), toTheEnd.y.roundToInt()], "the hand at the scale's end")
        assertClose(COLOR_PAGE, most[dial.x, dial.y - dial.outer / 2], "and no longer straight up")
    }

    /** A gauge has a needle where it is asked for one: left to itself it has its reading in its middle. */
    @Test
    fun a_gauge_has_no_needle_unless_it_is_asked_for() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                Box(Modifier.width(WIDE)) {
                    PantrixGauge(value = 50, modifier = Modifier.height(TALL), tagKey = "load")
                }
            }
        }
        val drawn = gauge()
        val dial = drawn.dial(bar, track)
        val half = dial.outer / 2
        val inside = IntRect(dial.x - half, dial.y - half, dial.x + half, dial.y + half)
        assertNull(drawn.boundsOf(ink, within = inside), "no hand and no hub in the arc's middle")
        assertNotNull(drawn.boundsOfAnythingBut(COLOR_PAGE, within = inside), "its reading is written there")
    }

    /**
     * The scale's two ends are written half the style's gap under the arc's ends, and inside the gauge's box: in a
     * box too narrow for them to stand under the ends they are kept in, each whole.
     */
    @Test
    fun the_scale_s_ends_are_written_a_little_under_the_arc_and_inside_the_box() = runComposeUiTest {
        var narrow by mutableStateOf(false)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Box(Modifier.width(if (narrow) 160.dp else WIDE)) {
                    PantrixGauge(
                        value = 100,
                        modifier = Modifier.height(TALL),
                        format = if (narrow) ({ "8888888888" }) else ({ "8" }),
                        center = {},
                        tagKey = "load"
                    )
                }
            }
        }
        val wide = gauge()
        val dial = wide.dial(bar)
        val foot = dial.y + (dial.outer * sqrt(0.5f)).roundToInt()
        val ends = assertNotNull(wide.boundsOf(ink), "the two ends of the scale")
        // Four dp under the arc's ends, and what a line of writing leaves over its digits.
        assertTrue(ends.top - foot in 12..40, "half the label gap under the arc: ${ends.top - foot} pixels")
        narrow = true
        waitForIdle()
        val tight = gauge()
        val middle = tight.width / 2
        val least = assertNotNull(tight.boundsOf(ink, within = IntRect(0, foot, middle, tight.height)))
        val most = assertNotNull(tight.boundsOf(ink, within = IntRect(middle, foot, tight.width, tight.height)))
        assertTrue(least.left <= 12 && most.right >= tight.width - 12, "kept at the box's two sides: $least, $most")
        assertTrue(abs(least.width - most.width) <= 6, "and each written whole: $least, $most")
    }

    /** A needle with no segments points over the filled arc. */
    @Test
    fun a_needle_with_no_segments_points_over_the_filled_arc() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Dial(value = 50, needle = true) } }
        val drawn = gauge()
        val dial = drawn.dial(bar, track)
        assertClose(bar, drawn.on(dial, 0.3f), "the filled arc")
        assertClose(track, drawn.on(dial, 0.7f), "the rest of the scale")
        assertClose(ink, drawn[dial.x, dial.y], "the hub")
    }

    /** A gauge with no reading shows its scale and nothing on it: no filled arc, no hand, no words in its middle. */
    @Test
    fun a_gauge_with_no_reading_shows_its_scale_alone() = runComposeUiTest {
        var segments by mutableStateOf(emptyList<GaugeSegment>())
        setContent { ColorPage(colors = TOLD_APART) { Dial(value = null, segments = segments, needle = true) } }
        val plain = gauge()
        val dial = plain.dial(track)
        assertFalse(plain.shows(bar), "nothing is filled")
        listOf(0.1f, 0.5f, 0.9f).forEach { share -> assertClose(track, plain.on(dial, share), "the scale at $share") }
        val half = dial.outer / 2
        val inside = IntRect(dial.x - half, dial.y - half, dial.x + half, dial.y + half)
        assertNull(plain.boundsOfAnythingBut(COLOR_PAGE, within = inside), "no hand and no words inside the arc")
        segments = THREE
        waitForIdle()
        val ranged = gauge()
        assertClose(OWN_TEAL, ranged.on(dial, 0.3f), "its segments are there")
        assertNull(ranged.boundsOfAnythingBut(COLOR_PAGE, within = inside), "and still no hand")
    }

    /**
     * The least and the most of the scale are written under the arc's two ends, in the colour of a chart's small
     * writing, and the reading in the middle of the arc.
     */
    @Test
    fun the_scale_s_ends_are_written_under_the_arc_s_ends_and_the_reading_in_its_middle() = runComposeUiTest {
        var needle by mutableStateOf(false)
        setContent { ColorPage(colors = TOLD_APART) { Dial(value = 50, needle = needle) } }
        val drawn = gauge()
        val dial = drawn.dial(bar, track)
        val foot = dial.y + (dial.outer * sqrt(0.5f)).roundToInt()
        val ends = assertNotNull(drawn.boundsOf(ink), "the two ends of the scale")
        assertTrue(ends.top >= foot, "under the arc's ends: $ends under $foot")
        assertTrue(ends.bottom <= drawn.height, "and inside the gauge's box")
        // Each under the middle of the arc's width at its end.
        val out = ((dial.outer - WIDTH / 2) * sqrt(0.5f)).roundToInt()
        val least = assertNotNull(drawn.boundsOf(ink, within = IntRect(0, foot, dial.x, drawn.height)))
        val most = assertNotNull(drawn.boundsOf(ink, within = IntRect(dial.x, foot, drawn.width, drawn.height)))
        assertTrue(abs((least.left + least.right) / 2 - (dial.x - out)) <= 6, "the least under the first end: $least")
        assertTrue(abs((most.left + most.right) / 2 - (dial.x + out)) <= 8, "the most under the last: $most")
        // The reading: whatever is drawn inside the arc, about its middle.
        val reach = dial.outer - WIDTH - 8
        val inside = IntRect(dial.x - reach, dial.y - reach / 2, dial.x + reach, dial.y + reach / 2)
        val reading = assertNotNull(drawn.boundsOfAnythingBut(COLOR_PAGE, within = inside), "the reading")
        assertTrue(abs((reading.left + reading.right) / 2 - dial.x) <= 6, "in the middle across: $reading")
        assertTrue(abs((reading.top + reading.bottom) / 2 - dial.y) <= 10, "and down: $reading")
        // Under a needle it is written between the arc's two ends, about their level, clear of the hand.
        needle = true
        waitForIdle()
        val between = IntRect(dial.x - reach / 3, dial.y + reach / 3, dial.x + reach / 3, drawn.height)
        val lower = assertNotNull(gauge().boundsOfAnythingBut(COLOR_PAGE, within = between), "the reading there")
        assertTrue(abs((lower.top + lower.bottom) / 2 - foot) <= 12, "about the level of the ends: $lower, not $foot")
        assertTrue(abs((lower.left + lower.right) / 2 - dial.x) <= 6, "in the middle across: $lower")
    }

    /** The scale runs the same way in a language read from the right: a dial is no line of text. */
    @Test
    fun the_scale_runs_the_same_way_in_a_language_read_from_the_right() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { Dial(value = 30) }
            }
        }
        val drawn = gauge()
        val dial = drawn.dial(bar, track)
        assertClose(bar, drawn.on(dial, 0.1f), "it begins at the lower left")
        assertClose(track, drawn.on(dial, 0.9f), "and ends at the lower right")
    }

    /**
     * A gauge's arc goes to its value: from where the scale begins when the gauge comes in, and from where it was
     * when the value changes. Partway there it is partway filled.
     */
    @Test
    fun the_arc_goes_to_its_value() = runComposeUiTest {
        mainClock.autoAdvance = false
        var value by mutableStateOf(60)
        setContent { ColorPage(motion = PantrixMotion(), colors = TOLD_APART) { Dial(value) } }

        fun filled(): Float = gauge().let { it.countOf(bar).toFloat() / (it.countOf(bar) + it.countOf(track)) }
        advanceTimeByFrame()
        assertTrue(filled() < 0.02f, "nothing is filled in its first frame: ${filled()}")
        advanceTimeBy(MOVING / 4)
        val coming = filled()
        assertTrue(coming > 0.05f && coming < 0.58f, "on its way to six tenths: $coming")
        advanceTimeBy(MOVING * 2)
        assertTrue(abs(filled() - 0.6f) < 0.01f, "and it arrives: ${filled()}")
        value = 20
        advanceTimeByFrame()
        advanceTimeBy(MOVING / 4)
        val going = filled()
        assertTrue(going > 0.22f && going < 0.58f, "on its way back to two tenths: $going")
        advanceTimeBy(MOVING * 2)
        assertTrue(abs(filled() - 0.2f) < 0.01f, "and it arrives: ${filled()}")
    }

    /** With the system's reduced motion a gauge stands at its value from its first frame, and at a new one at once. */
    @Test
    fun with_reduced_motion_a_gauge_stands_at_its_value_at_once() = runComposeUiTest {
        mainClock.autoAdvance = false
        var value by mutableStateOf(60)
        setContent { ColorPage(colors = TOLD_APART) { Dial(value) } }

        fun filled(): Float = gauge().let { it.countOf(bar).toFloat() / (it.countOf(bar) + it.countOf(track)) }
        advanceTimeByFrame()
        assertTrue(abs(filled() - 0.6f) < 0.01f, "at its value in its first frame: ${filled()}")
        value = 20
        advanceTimeByFrame()
        advanceTimeByFrame()
        assertTrue(abs(filled() - 0.2f) < 0.01f, "and at the new one at once: ${filled()}")
    }

    /** The tests' gauge as it is drawn. */
    private fun ComposeUiTest.gauge(): PixelMap = drawnAs("Gauge_load")

    /** Where a gauge's arc is in its picture: the middle it turns about, and its outer radius. */
    private class Found(
        val x: Int,
        val y: Int,
        val outer: Int
    )

    /**
     * The arc that is drawn in [one] colour, [another] and a [third], which between them reach its two sides and
     * its top: as wide as two radii, with its top a radius over its middle.
     */
    private fun PixelMap.dial(
        one: Color,
        another: Color = one,
        third: Color = one
    ): Found {
        val boxes = listOf(one, another, third).mapNotNull { boundsOf(it) }
        assertTrue(boxes.isNotEmpty(), "nothing of the arc is drawn in $one, $another or $third")
        val left = boxes.minOf { it.left }
        val right = boxes.maxOf { it.right }
        val outer = (right - left + 1) / 2
        return Found((left + right) / 2, boxes.minOf { it.top } + outer, outer)
    }

    /** The colour in the middle of the arc's width, [share] of the way along the scale. */
    private fun PixelMap.on(
        dial: Found,
        share: Float
    ): Color {
        val far = dial.outer - WIDTH / 2f
        val point = pointAbout(Offset(dial.x.toFloat(), dial.y.toFloat()), far, 225f + 270f * share)
        return this[point.x.roundToInt(), point.y.roundToInt()]
    }

    private companion object {
        val WIDE = 200.dp
        val TALL = 150.dp

        /** The arc's sixteen dp, in pixels. */
        const val WIDTH = 64

        /** Longer than a gauge's arc takes to go to a value, in milliseconds. */
        const val MOVING = 400L

        /** Three ranges of a scale of a hundred, each in a colour of its own. */
        val THREE = listOf(
            GaugeSegment(upTo = 60, color = OWN_TEAL),
            GaugeSegment(upTo = 85, color = OWN_ORANGE),
            GaugeSegment(upTo = 100, color = OWN_BROWN)
        )
    }
}
