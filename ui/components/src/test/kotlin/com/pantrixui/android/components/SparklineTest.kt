package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.sparkline.PantrixSparkline
import com.pantrixui.android.components.chart.sparkline.SparklineKind
import com.pantrixui.android.components.chart.sparkline.runsOf
import com.pantrixui.android.components.chart.sparkline.sparkPoints
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A sparkline: where its values stand in its box, how large it is and what a screen reader hears of it, and, in
 * pixels, its line, its area and its bars.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SparklineTest {
    private val ink = TOLD_APART.chart[0]

    /**
     * The values stand at even steps from where lines start, the least of them at the foot and the most at the top,
     * a little in from the box's edges; a value that is none has no place.
     */
    @Test
    fun the_values_stand_at_even_steps_between_the_least_and_the_most() {
        val points = sparkPoints(listOf(10.0, 30.0, null, 20.0, 30.0), Size(104f, 44f), inset = 2f, rtl = false)
        assertEquals(
            listOf(Offset(2f, 42f), Offset(27f, 2f), null, Offset(77f, 22f), Offset(102f, 2f)),
            points
        )
        val mirrored = sparkPoints(listOf(10.0, 30.0), Size(104f, 44f), inset = 2f, rtl = true)
        assertEquals(listOf(Offset(102f, 42f), Offset(2f, 2f)), mirrored)
        // Values that are all one are a level line halfway up, and one alone stands in the middle.
        assertEquals(listOf(22f, 22f, 22f), sparkPoints(List(3) { 5.0 }, Size(104f, 44f), 2f, false).map { it?.y })
        assertEquals(listOf(Offset(52f, 22f)), sparkPoints(listOf(7.0), Size(104f, 44f), 2f, false))
        assertEquals(listOf(null, null), sparkPoints(listOf(null, null), Size(104f, 44f), 2f, false))
        assertEquals(emptyList(), sparkPoints(emptyList(), Size(104f, 44f), 2f, false))
        // A box with no room inside its edges holds every value at one point.
        val cramped = sparkPoints(listOf(1.0, 2.0), Size(3f, 3f), inset = 2f, rtl = false)
        assertEquals(listOf(Offset(2f, 2f), Offset(2f, 2f)), cramped)
    }

    /** A line is drawn through each run of values with no gap in it: a value that is none parts two runs. */
    @Test
    fun a_value_that_is_none_parts_the_line() {
        val a = Offset(0f, 0f)
        val b = Offset(1f, 1f)
        val c = Offset(2f, 2f)
        assertEquals(listOf(listOf(a, b), listOf(c)), runsOf(listOf(a, b, null, null, c)))
        assertEquals(listOf(listOf(a, b, c)), runsOf(listOf(null, a, b, c, null)))
        assertEquals(emptyList(), runsOf(listOf(null, null)))
    }

    /**
     * A sparkline is 96dp by 32dp unless its modifier says otherwise. It is a picture with a name to a screen
     * reader, and with no name it is not read at all.
     */
    @Test
    fun a_sparkline_is_a_small_picture_with_a_name_or_nothing() = runComposeUiTest {
        var sized by mutableStateOf(false)
        var name by mutableStateOf<String?>("Visits")
        setContent {
            TestTheme {
                PantrixSparkline(
                    values = RISING,
                    modifier = if (sized) Modifier.size(160.dp, 48.dp) else Modifier,
                    contentDescription = name,
                    tagKey = "visits"
                )
            }
        }
        assertEquals(DpRect(0.dp, 0.dp, 96.dp, 32.dp), boundsOf(SPARK))
        val node = { onNodeWithTag(SPARK, useUnmergedTree = true).fetchSemanticsNode().config }
        assertEquals("Visits", saidOf(SPARK))
        assertEquals(Role.Image, node()[SemanticsProperties.Role])
        sized = true
        name = null
        waitForIdle()
        assertEquals(DpRect(0.dp, 0.dp, 160.dp, 48.dp), boundsOf(SPARK))
        assertTrue(SemanticsProperties.ContentDescription !in node(), "a sparkline with no name says nothing")
        assertTrue(SemanticsProperties.Role !in node(), "and is no picture to a screen reader")
    }

    /**
     * A line goes from the first value at the foot to the last at the top, in the first of the theme's chart
     * colours or in its own, two dp thick, with nothing under it.
     */
    @Test
    fun a_line_runs_from_the_first_value_to_the_last() = runComposeUiTest {
        var color by mutableStateOf(Color.Unspecified)
        setContent {
            ColorPage(colors = TOLD_APART) { PantrixSparkline(RISING, color = color, tagKey = "visits") }
        }
        val drawn = spark()
        val line = assertNotNull(drawn.boundsOf(ink), "the line in the chart's first colour")
        assertTrue(line.left <= 8 && line.right >= drawn.width - 8, "from one side of the box to the other: $line")
        assertTrue(line.top <= 8 && line.bottom >= drawn.height - 8, "from its foot to its top: $line")
        // It rises: at the left it is low, at the right it is high.
        val low = assertNotNull(drawn.boundsOf(ink, within = IntRect(0, 0, 24, drawn.height)))
        val high = assertNotNull(drawn.boundsOf(ink, within = IntRect(drawn.width - 24, 0, drawn.width, drawn.height)))
        assertTrue(low.top > high.bottom, "low where it begins and high where it ends: $low, $high")
        // Under the line there is the page: a line is no area.
        assertClose(COLOR_PAGE, drawn[drawn.width - 30, drawn.height - 6], "nothing under a line")
        color = OWN_PURPLE
        waitForIdle()
        assertTrue(spark().shows(OWN_PURPLE) && !spark().shows(ink), "in its own colour")
    }

    /** An area is a line with what is under it filled, down to the box's foot, in a faint share of its colour. */
    @Test
    fun an_area_is_filled_under_its_line() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) { PantrixSparkline(RISING, kind = SparklineKind.Area, tagKey = "visits") }
        }
        val drawn = spark()
        val faint = ink.copy(alpha = 0.2f).compositeOver(COLOR_PAGE)
        assertClose(faint, drawn[drawn.width - 30, drawn.height - 6], "filled under the line")
        assertClose(faint, drawn[drawn.width - 30, drawn.height / 2], "all the way up to it")
        assertClose(COLOR_PAGE, drawn[30, 6], "and not over it")
        assertTrue(drawn.shows(ink), "with its line")
    }

    /** Under a line that begins high the fill goes down to the box's foot too, from the line's first value on. */
    @Test
    fun an_area_under_a_falling_line_is_filled_to_the_foot() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixSparkline(RISING.reversed(), kind = SparklineKind.Area, tagKey = "visits")
            }
        }
        val drawn = spark()
        val faint = ink.copy(alpha = 0.2f).compositeOver(COLOR_PAGE)
        assertClose(faint, drawn[30, drawn.height - 6], "filled to the foot where the line begins")
        assertClose(COLOR_PAGE, drawn[drawn.width - 30, 6], "and not over the line where it ends")
    }

    /** A value that is none is a gap in the line, and a value with none beside it is a dot. */
    @Test
    fun a_gap_in_the_values_is_a_gap_in_the_line() = runComposeUiTest {
        val gapped = listOf(10, 10, null, null, 10, 10, null, 10)
        setContent { ColorPage(colors = TOLD_APART) { PantrixSparkline(gapped, tagKey = "visits") } }
        val drawn = spark()
        // All one value: the line is level, halfway up. Eight values stand a seventh of the width apart.
        val step = (drawn.width - 16) / 7f
        val y = drawn.height / 2

        fun at(place: Float): Color = drawn[(8 + step * place).toInt(), y]
        assertClose(ink, at(0.5f), "the first run")
        assertClose(COLOR_PAGE, at(2f), "the gap")
        assertClose(COLOR_PAGE, at(3f), "the gap")
        assertClose(ink, at(4.5f), "the second run")
        assertClose(COLOR_PAGE, at(6f), "the second gap")
        assertClose(ink, at(7f), "the last value, alone: a dot")
    }

    /**
     * Bars stand from nought: each as tall as its value is of the most, in its share of the width with a gap to the
     * next; a value that is none has no bar.
     */
    @Test
    fun bars_stand_from_nought_each_in_its_share_of_the_width() = runComposeUiTest {
        val values = listOf(40, 20, null, 10)
        setContent {
            ColorPage(colors = TOLD_APART) { PantrixSparkline(values, kind = SparklineKind.Bar, tagKey = "visits") }
        }
        val drawn = spark()
        val band = drawn.width / 4
        val bars = (0..3).map { drawn.boundsOf(ink, within = IntRect(band * it, 0, band * (it + 1), drawn.height)) }
        assertNull(bars[2], "no bar where there is no value")
        val tall = listOf(bars[0], bars[1], bars[3]).map { assertNotNull(it) }
        tall.forEach { bar -> assertTrue(abs(bar.bottom - drawn.height) <= 1, "on the foot: $bar") }
        assertTrue(abs(tall[0].height - drawn.height) <= 1, "the most is as tall as the box: ${tall[0]}")
        assertTrue(abs(tall[1].height - drawn.height / 2) <= 1, "a half is half as tall: ${tall[1]}")
        assertTrue(abs(tall[2].height - drawn.height / 4) <= 1, "a quarter a quarter: ${tall[2]}")
        // Two dp between two bars: a dp, four pixels, at each side of a bar.
        assertTrue(abs(tall[0].left - 4) <= 1 && abs(tall[0].right - (band - 4)) <= 1, "a gap between: ${tall[0]}")
    }

    /** Values that are all less than one fill the box as any others do: the most of them is as tall as it. */
    @Test
    fun bars_of_values_under_one_fill_the_box_too() = runComposeUiTest {
        val values = listOf(0.5, 0.25)
        setContent {
            ColorPage(colors = TOLD_APART) { PantrixSparkline(values, kind = SparklineKind.Bar, tagKey = "visits") }
        }
        val drawn = spark()
        val half = drawn.width / 2
        val most = assertNotNull(drawn.boundsOf(ink, within = IntRect(0, 0, half, drawn.height)))
        val less = assertNotNull(drawn.boundsOf(ink, within = IntRect(half, 0, drawn.width, drawn.height)))
        assertTrue(abs(most.height - drawn.height) <= 1, "the most is as tall as the box: $most")
        assertTrue(abs(less.height - drawn.height / 2) <= 1, "and half of it half as tall: $less")
    }

    /** A bar stays in the sparkline's box: one that goes down from nought ends at the box's foot. */
    @Test
    fun a_bar_does_not_leave_the_sparkline_s_box() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                Box(Modifier.testTag(AROUND).padding(bottom = 16.dp)) {
                    PantrixSparkline(listOf(30, -10), kind = SparklineKind.Bar, tagKey = "visits")
                }
            }
        }
        val around = drawnAs(AROUND)
        // The sparkline is 128 pixels tall, and there are 64 of the page under it.
        assertNotNull(around.boundsOf(ink, within = IntRect(0, 0, around.width, 128)), "the bars in the box")
        assertNull(around.boundsOf(ink, within = IntRect(0, 128, around.width, around.height)), "nothing under it")
    }

    /** A value under nought has a bar that goes down from nought, and nought stands between the two kinds. */
    @Test
    fun a_bar_under_nought_goes_down_from_it() = runComposeUiTest {
        val values = listOf(30, -10)
        setContent {
            ColorPage(colors = TOLD_APART) { PantrixSparkline(values, kind = SparklineKind.Bar, tagKey = "visits") }
        }
        val drawn = spark()
        val half = drawn.width / 2
        val up = assertNotNull(drawn.boundsOf(ink, within = IntRect(0, 0, half, drawn.height)))
        val down = assertNotNull(drawn.boundsOf(ink, within = IntRect(half, 0, drawn.width, drawn.height)))
        // Thirty over nought and ten under it: nought is three quarters of the way down.
        val nought = drawn.height * 3 / 4
        assertTrue(abs(up.top) <= 1 && abs(up.bottom - nought) <= 1, "up from nought to the top: $up")
        assertTrue(abs(down.top - nought) <= 1 && abs(down.bottom - drawn.height) <= 1, "down from it: $down")
    }

    /** In a language read from the right the first value stands at the right, for a line and for bars. */
    @Test
    fun the_first_value_stands_at_the_right_in_a_language_read_from_the_right() = runComposeUiTest {
        var kind by mutableStateOf(SparklineKind.Line)
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    PantrixSparkline(listOf(10, 20, 40), kind = kind, tagKey = "visits")
                }
            }
        }
        val line = spark()
        val right = assertNotNull(line.boundsOf(ink, within = IntRect(line.width - 24, 0, line.width, line.height)))
        val left = assertNotNull(line.boundsOf(ink, within = IntRect(0, 0, 24, line.height)))
        assertTrue(right.top > left.bottom, "low at the right where it begins: $right, $left")
        kind = SparklineKind.Bar
        waitForIdle()
        val bars = spark()
        val third = bars.width / 3
        val first = assertNotNull(bars.boundsOf(ink, within = IntRect(third * 2, 0, bars.width, bars.height)))
        val last = assertNotNull(bars.boundsOf(ink, within = IntRect(0, 0, third, bars.height)))
        assertTrue(first.height < last.height / 2, "the shortest bar at the right: $first, $last")
    }

    /** A sparkline with no values, or with none that is a number, draws nothing. */
    @Test
    fun a_sparkline_with_nothing_to_show_draws_nothing() = runComposeUiTest {
        var values by mutableStateOf<List<Number?>>(emptyList())
        var kind by mutableStateOf(SparklineKind.Line)
        setContent { ColorPage(colors = TOLD_APART) { PantrixSparkline(values, kind = kind, tagKey = "visits") } }
        assertFalse(spark().shows(ink))
        values = listOf(null, Double.NaN, Double.POSITIVE_INFINITY)
        waitForIdle()
        assertFalse(spark().shows(ink), "what is no number is no value")
        kind = SparklineKind.Bar
        waitForIdle()
        assertFalse(spark().shows(ink))
        // Bars of nothing but noughts have no height.
        values = listOf(0, 0.0, 0)
        waitForIdle()
        assertFalse(spark().shows(ink), "noughts are bars of no height")
    }

    private fun ComposeUiTest.spark(): PixelMap = drawnAs(SPARK)

    private companion object {
        const val SPARK = "Sparkline_visits"
        const val AROUND = "around"

        /** Five values that rise from the least to the most. */
        val RISING = listOf(10, 14, 20, 26, 40)
    }
}
