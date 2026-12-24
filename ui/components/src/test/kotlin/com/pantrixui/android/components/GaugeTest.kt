package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.gauge.GaugeBand
import com.pantrixui.android.components.chart.gauge.GaugeDial
import com.pantrixui.android.components.chart.gauge.GaugeReading
import com.pantrixui.android.components.chart.gauge.GaugeScale
import com.pantrixui.android.components.chart.gauge.GaugeSegment
import com.pantrixui.android.components.chart.gauge.PantrixGauge
import com.pantrixui.android.components.chart.gauge.at
import com.pantrixui.android.components.chart.gauge.bandsOf
import com.pantrixui.android.components.chart.gauge.gaugeGeometry
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A gauge as it is counted, told and laid out: where a value is along its scale, how its segments lie, where its
 * arc is in its box, what a screen reader hears of it, and where what stands in its middle stands.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class GaugeTest {
    /** A value is as far along the scale as it is from the least to the most, and past an end it is at that end. */
    @Test
    fun a_value_is_as_far_along_the_scale_as_it_is_between_its_ends() {
        val scale = GaugeScale(0.0, 100.0)
        assertEquals(listOf(0f, 0.25f, 0.5f, 1f), listOf(0.0, 25.0, 50.0, 100.0).map { scale.shareOf(it) })
        val past = listOf(-5.0, -1e9, 100.5, Double.POSITIVE_INFINITY)
        assertEquals(listOf(0f, 0f, 1f, 1f), past.map { scale.shareOf(it) })
        val below = GaugeScale(-20.0, 40.0)
        assertEquals(listOf(0f, 0.25f, 1f / 3f, 1f), listOf(-20.0, -5.0, 0.0, 40.0).map { below.shareOf(it) })
    }

    /** A scale ends past where it begins, at numbers: the refusal says both. */
    @Test
    fun a_scale_that_does_not_end_past_where_it_begins_is_refused() {
        val unsound = listOf(
            5.0 to 5.0,
            9.0 to 3.0,
            0.0 to Double.NaN,
            Double.NEGATIVE_INFINITY to 1.0,
            0.0 to Double.POSITIVE_INFINITY
        )
        unsound.forEach { (min, max) ->
            val refused = assertFailsWith<IllegalArgumentException>("$min to $max") { GaugeScale(min, max) }
            assertTrue("$min to $max" in refused.message.orEmpty(), "the refusal says the scale: ${refused.message}")
        }
    }

    /**
     * The segments lie one after the other from where the scale begins, each up to its own value. One that ends
     * past the scale is cut off at the scale's end, and one that ends before the scale begins has no part of it.
     */
    @Test
    fun the_segments_lie_one_after_the_other_along_the_scale() {
        val scale = GaugeScale(0.0, 100.0)
        val three = bandsOf(listOf(GaugeSegment(60), GaugeSegment(85), GaugeSegment(100)), scale)
        assertEquals(listOf(GaugeBand(0, 0f, 0.6f), GaugeBand(1, 0.6f, 0.85f), GaugeBand(2, 0.85f, 1f)), three)
        // What is left after the last segment is no segment's.
        assertEquals(listOf(GaugeBand(0, 0f, 0.5f)), bandsOf(listOf(GaugeSegment(50)), scale))
        val cut = bandsOf(listOf(GaugeSegment(-10), GaugeSegment(40), GaugeSegment(250), GaugeSegment(300)), scale)
        assertEquals(listOf(GaugeBand(1, 0f, 0.4f), GaugeBand(2, 0.4f, 1f)), cut)
        val open = bandsOf(listOf(GaugeSegment(30), GaugeSegment(Double.POSITIVE_INFINITY)), scale)
        assertEquals(listOf(GaugeBand(0, 0f, 0.3f), GaugeBand(1, 0.3f, 1f)), open)
        assertEquals(emptyList(), bandsOf(emptyList(), scale))
    }

    /** A value is in the first segment that reaches it: the value a segment ends at is that segment's. */
    @Test
    fun a_value_is_in_the_first_segment_that_reaches_it() {
        val bands = listOf(GaugeBand(0, 0f, 0.6f), GaugeBand(1, 0.6f, 0.85f))
        assertEquals(listOf(0, 0, 0, 1, 1), listOf(0f, 0.3f, 0.6f, 0.61f, 0.85f).map { bands.at(it)?.index })
        assertNull(bands.at(0.86f), "past them all")
        assertNull(emptyList<GaugeBand>().at(0.5f))
    }

    /** The segments are given in the order they lie: each ends past where the one before it does. */
    @Test
    fun segments_that_are_not_in_their_order_are_refused() {
        listOf(listOf(60, 60), listOf(60, 40), listOf(10, 20, 15)).forEach { ends ->
            val refused = assertFailsWith<IllegalArgumentException>("$ends") {
                GaugeDial(0.0, 100.0, ends.map { GaugeSegment(it) })
            }
            assertTrue("${ends.map { it.toDouble() }}" in refused.message.orEmpty(), "it says them: ${refused.message}")
        }
        assertEquals(2, GaugeDial(0.0, 100.0, listOf(GaugeSegment(1), GaugeSegment(2))).bands.size)
    }

    @Test
    fun segments_with_the_same_values_are_equal() {
        val segment = GaugeSegment(60, OWN_TEAL, "Normal")
        assertEquals(segment, segment)
        assertEquals(segment, GaugeSegment(60.0, OWN_TEAL, "Normal"))
        assertEquals(segment.hashCode(), GaugeSegment(60L, OWN_TEAL, "Normal").hashCode())
        val others = listOf(
            GaugeSegment(61, OWN_TEAL, "Normal"),
            GaugeSegment(60, OWN_PINK, "Normal"),
            GaugeSegment(60, OWN_TEAL, "High"),
            GaugeSegment(60, OWN_TEAL),
            GaugeSegment(60)
        )
        others.forEach { other -> assertNotEquals(segment, other) }
        assertEquals(others.size + 1, (others + segment).map { it.hashCode() }.toSet().size, "two of them hash alike")
        assertNotEquals<Any>(segment, 60)
        assertEquals("GaugeSegment(upTo=60, name=Normal)", segment.toString())
    }

    /**
     * A reading is written as the gauge's format says, and said with what the gauge measures before it and the name
     * of its segment after it. Past an end of the scale it stands at the end and is written as it is.
     */
    @Test
    fun a_reading_is_said_with_what_it_measures_and_the_segment_it_is_in() {
        val segments = listOf(GaugeSegment(60, name = "Normal"), GaugeSegment(85), GaugeSegment(100, name = "Critical"))
        val dial = GaugeDial(0.0, 100.0, segments)
        val write = { value: Double -> "${value.toInt()}%" }
        val normal = GaugeReading(dial, 42.0, write)
        assertEquals(listOf("42%", "0%" to "100%", 0.42f), listOf(normal.text, normal.ends, normal.share))
        assertEquals("Load: 42%, Normal", normal.said("Load", PantrixStrings.English))
        assertEquals("42%, Normal", normal.said(null, PantrixStrings.English))
        // The value a segment ends at is that segment's, and a segment with no name adds nothing.
        assertEquals("60%, Normal", GaugeReading(dial, 60.0, write).said(null, PantrixStrings.English))
        assertEquals("Load: 72%", GaugeReading(dial, 72.0, write).said("Load", PantrixStrings.English))
        val over = GaugeReading(dial, 130.0, write)
        assertEquals(
            listOf("130%", 1f, "130%, Critical"),
            listOf(over.text, over.share, over.said(null, PantrixStrings.English))
        )
        val none = GaugeReading(dial, null, write)
        assertEquals(
            listOf(null, 0f, "Load", ""),
            listOf(
                none.text,
                none.share,
                none.said("Load", PantrixStrings.English),
                none.said(null, PantrixStrings.English)
            )
        )
    }

    /**
     * A gauge's arc is the largest its box holds with room under its two ends: two radii wide, and a radius and
     * what its ends hang under its middle tall. Its scale begins at the lower left and ends at the lower right.
     */
    @Test
    fun the_arc_is_the_largest_its_box_holds() {
        val low = sqrt(0.5f)
        val wide = gaugeGeometry(IntSize(400, 220), width = 16f, under = 20f)
        val radius = 200f / (1f + low)
        assertNear(Offset(200f, radius), wide.center)
        assertNear(radius, wide.outer)
        assertNear(radius - 16f, wide.inner)
        assertNear(radius * (1f + low), wide.foot)
        // A box narrower than its arc could be tall: the arc is in the middle of it.
        val tall = gaugeGeometry(IntSize(100, 300), width = 16f, under = 20f)
        assertNear(50f, tall.outer)
        assertNear(Offset(50f, (300f - 50f * (1f + low) - 20f) / 2f + 50f), tall.center)
        // An arc is no thicker than half its radius, and a box with no room has an arc of no size.
        assertNear(25f, gaugeGeometry(IntSize(100, 300), width = 80f, under = 20f).inner)
        assertEquals(0f, gaugeGeometry(IntSize(100, 10), width = 16f, under = 20f).outer)
        assertEquals(listOf(225f, 360f, 495f), listOf(0f, 0.5f, 1f).map { wide.turnOf(it) })
        assertEquals(135f, wide.sweepOf(0.25f, 0.75f))
        val first = wide.end(last = false)
        val last = wide.end(last = true)
        assertTrue(first.x < 200f && last.x > 200f, "the scale begins at the left and ends at the right: $first, $last")
        assertNear(first.y, last.y)
        assertNear(radius + (radius - 8f) * low, first.y)
        assertNear(400f, first.x + last.x)
    }

    /**
     * To a screen reader a gauge is one picture: what it measures, its reading as it is written, and the segment
     * the reading is in. The reading written in its middle is for the eye, and is not read a second time.
     */
    @Test
    fun a_screen_reader_is_told_the_gauge_as_one_thing() = runComposeUiTest {
        var value by mutableStateOf<Number?>(72)
        var description by mutableStateOf<String?>("Processor load")
        setContent { TestTheme { Load(value = value, description = description) } }
        assertEquals("Processor load: 72%, High", saidOf(GAUGE))
        assertEquals(Role.Image, onNodeWithTag(GAUGE).fetchSemanticsNode().config[SemanticsProperties.Role])
        onAllNodes(hasText("72%", substring = true), useUnmergedTree = true).fetchSemanticsNodes().let { read ->
            assertTrue(read.isEmpty(), "the reading in the middle is read by itself")
        }
        value = 30
        waitForIdle()
        assertEquals("Processor load: 30%, Normal", saidOf(GAUGE))
        description = null
        waitForIdle()
        assertEquals("30%, Normal", saidOf(GAUGE))
        value = null
        waitForIdle()
        assertEquals("Chart", saidOf(GAUGE))
        value = Double.NaN
        description = "Processor load"
        waitForIdle()
        assertEquals("Processor load", saidOf(GAUGE))
    }

    /** Where no format is given a reading is written as a number in the theme's language. */
    @Test
    fun a_reading_is_written_in_the_theme_s_language() = runComposeUiTest {
        var locale by mutableStateOf(PantrixLocale.English)
        setContent {
            TestTheme(locale = locale) {
                Box(Modifier.width(WIDE)) { PantrixGauge(value = 1234.5, max = 2000, tagKey = "load") }
            }
        }
        assertEquals("1,234.5", saidOf(GAUGE))
        locale = PantrixLocale.Turkish
        waitForIdle()
        assertEquals("1.234,5", saidOf(GAUGE))
    }

    /**
     * A gauge is as wide as it has room and as tall as the chart's style says; a height on its modifier is its own.
     */
    @Test
    fun a_gauge_is_as_tall_as_the_style_says_unless_it_is_told() = runComposeUiTest {
        var tall by mutableStateOf<Dp?>(null)
        setContent { TestTheme { Load(modifier = tall?.let { Modifier.height(it) } ?: Modifier) } }
        assertEquals(DpRect(0.dp, 0.dp, WIDE, 220.dp), boundsOf(GAUGE))
        tall = 150.dp
        waitForIdle()
        assertEquals(DpRect(0.dp, 0.dp, WIDE, 150.dp), boundsOf(GAUGE))
    }

    /**
     * What is given for the gauge's middle stands in the middle of the arc, with the largest square its inner
     * circle holds; with a needle it stands between the arc's two ends, about their level, where the hand never
     * comes.
     */
    @Test
    fun what_stands_in_the_middle_is_in_the_arc_s_middle_or_between_its_ends() = runComposeUiTest {
        var needle by mutableStateOf(false)
        var fills by mutableStateOf(false)
        setContent {
            TestTheme {
                Load(
                    needle = needle,
                    center = {
                        Box((if (fills) Modifier.fillMaxSize() else Modifier.size(30.dp, 20.dp)).testTag(CENTER))
                    }
                )
            }
        }
        // The page has a pixel to a dp. In a box wider than its arc the arc's top is the box's, so its middle is a
        // radius down: what is left under a radius and what the ends hang is kept for the scale's two ends, a line
        // of small writing and half a gap.
        val content = boundsOf(CENTER)
        val radius = (content.top + content.bottom).value / 2f
        val under = 220f - radius * (1f + sqrt(0.5f))
        assertTrue(under > 12f && under < 32f, "a line of writing and half a gap under the ends: $under")
        val geometry = gaugeGeometry(IntSize(400, 220), width = 16f, under = under)
        assertTrue(abs((content.left + content.right).value / 2f - 200f) <= 0.5f, "in the middle across: $content")
        assertTrue(abs(geometry.center.y - radius) <= 0.5f && abs(geometry.outer - radius) <= 0.5f, "$content")
        fills = true
        waitForIdle()
        // The radius is read from a box that is laid on whole pixels: what is worked out from it is a pixel out.
        val filled = boundsOf(CENTER)
        val square = geometry.inner * sqrt(2f)
        assertTrue(abs((filled.right - filled.left).value - square) <= 1.5f, "the square in the arc: $filled")
        assertEquals(filled.right - filled.left, filled.bottom - filled.top, "as tall as it is wide")
        assertTrue(abs((filled.top + filled.bottom).value / 2f - radius) <= 1.5f, "about the arc's middle: $filled")
        needle = true
        waitForIdle()
        val strip = boundsOf(CENTER)
        assertTrue(abs((strip.right - strip.left).value - geometry.inner * 1.2f) <= 1.5f, "the strip's width: $strip")
        assertTrue(abs((strip.bottom - strip.top).value - under * 2f) <= 2.5f, "twice what is under the ends: $strip")
        val level = (strip.top + strip.bottom).value / 2f
        assertTrue(abs(level - geometry.foot) <= 1.5f, "about the level of the ends: $strip, not ${geometry.foot}")
        assertTrue(abs((strip.left + strip.right).value / 2f - 200f) <= 0.5f, "in the middle across: $strip")
        assertTrue(strip.bottom <= boundsOf(GAUGE).bottom, "and inside the gauge's box: $strip")
    }

    /** A gauge whose scale does not end past where it begins is refused, as it is drawn. */
    @Test
    fun a_gauge_with_no_scale_is_refused() = runComposeUiTest {
        val refused = assertFailsWith<IllegalArgumentException> {
            setContent { TestTheme { PantrixGauge(value = 3, min = 10, max = 10) } }
        }
        // The scale as the refusal writes it, with the fraction a number of its kind is written with.
        assertTrue("${10.0} to ${10.0}" in refused.message.orEmpty(), "the refusal says the scale: ${refused.message}")
    }

    /** The tests' gauge: a load of a hundred with three ranges, written as a share of a hundred. */
    @Composable
    private fun Load(
        modifier: Modifier = Modifier,
        value: Number? = 72,
        needle: Boolean = false,
        center: (@Composable () -> Unit)? = null,
        description: String? = null,
        style: ChartStyle? = null
    ) {
        Box(Modifier.width(WIDE)) {
            PantrixGauge(
                value = value,
                modifier = modifier,
                segments = listOf(
                    GaugeSegment(upTo = 60, name = "Normal"),
                    GaugeSegment(upTo = 85, name = "High"),
                    GaugeSegment(upTo = 100, name = "Critical")
                ),
                needle = needle,
                format = { "${it.toInt()}%" },
                center = center,
                description = description,
                style = style,
                tagKey = "load"
            )
        }
    }

    private fun assertNear(
        expected: Float,
        actual: Float
    ) {
        assertTrue(abs(expected - actual) < 0.01f, "$actual, not $expected")
    }

    private fun assertNear(
        expected: Offset,
        actual: Offset
    ) {
        assertTrue((expected - actual).getDistance() < 0.01f, "$actual, not $expected")
    }

    private companion object {
        const val GAUGE = "Gauge_load"
        const val CENTER = "center"
        val WIDE = 400.dp
    }
}
