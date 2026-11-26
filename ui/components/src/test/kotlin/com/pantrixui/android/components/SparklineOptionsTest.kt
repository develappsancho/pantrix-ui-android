package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartCurve
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.ChartExportFile
import com.pantrixui.android.components.chart.export.ChartExportFormat
import com.pantrixui.android.components.chart.sparkline.PantrixSparkline
import com.pantrixui.android.components.chart.sparkline.SparklineKind
import com.pantrixui.android.components.chart.sparkline.levelOf
import com.pantrixui.android.components.chart.sparkline.sparkEnds
import com.pantrixui.android.components.chart.sparkline.sparkPoints
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A sparkline's options: the ends of its height, how its line goes from value to value, the mark of its last value,
 * its reference line and its own style; where its values stand, how it is drawn, and what its file holds.
 *
 * On the colour page a sparkline is 384 pixels wide and 128 tall, its line 8 pixels thick and kept 8 from the box's
 * edges, the mark of its last value 32 across, its reference line 4 thick.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SparklineOptionsTest {
    private val ink = TOLD_APART.chart[0]
    private val label = TOLD_APART.textSecondary
    private val files = mutableListOf<ChartExportFile>()

    /**
     * The height goes from the ends given, and else from the least of the values to the most, the reference line
     * among them and nought too for bars. An end given past every value leaves the other anywhere past it.
     */
    @Test
    fun the_height_goes_from_the_ends_given_or_from_the_values() {
        val values = listOf(10.0, null, 30.0)
        assertEquals(10.0..30.0, sparkEnds(values))
        assertEquals(10.0..50.0, sparkEnds(values, reference = 50.0), "a reference over the values")
        assertEquals(5.0..30.0, sparkEnds(values, reference = 5.0), "and one under them")
        assertEquals(0.0..30.0, sparkEnds(values, fromNought = true), "bars, from nought")
        assertEquals(-20.0..30.0, sparkEnds(listOf(-20.0, 30.0), fromNought = true), "nought among the values")
        assertEquals(0.0..100.0, sparkEnds(values, min = 0.0, max = 100.0, reference = 150.0), "the ends given")
        assertEquals(0.0..30.0, sparkEnds(values, min = 0.0), "the foot given")
        assertEquals(10.0..20.0, sparkEnds(values, max = 20.0), "the top given")
        assertEquals(40.0..41.0, sparkEnds(values, min = 40.0), "a foot over every value")
        assertEquals(4.0..5.0, sparkEnds(values, max = 5.0), "a top under every value")
        assertEquals(10.0..11.0, sparkEnds(listOf(10.0, 10.0), min = 10.0), "every value at the foot given")
        assertEquals(9.0..10.0, sparkEnds(listOf(10.0, 10.0), max = 10.0), "every value at the top given")
        assertEquals(30.0..30.0, sparkEnds(listOf(30.0, 30.0)), "values all one: no height between them")
        assertNull(sparkEnds(listOf(null, null), min = 0.0, max = 1.0, reference = 0.5), "nothing to show")
        assertNull(sparkEnds(emptyList()))
    }

    /** Ends and a reference that are no numbers are refused, and so are ends that do not go up. */
    @Test
    fun ends_that_are_no_numbers_or_do_not_go_up_are_refused() {
        assertFailsWith<IllegalArgumentException> { sparkEnds(listOf(1.0), min = 5.0, max = 5.0) }
        assertFailsWith<IllegalArgumentException> { sparkEnds(listOf(1.0), min = 6.0, max = 5.0) }
        assertFailsWith<IllegalArgumentException> { sparkEnds(listOf(1.0), max = Double.NaN) }
        assertFailsWith<IllegalArgumentException> { sparkEnds(listOf(1.0), min = Double.NEGATIVE_INFINITY) }
        assertFailsWith<IllegalArgumentException> { sparkEnds(listOf(1.0), reference = Double.POSITIVE_INFINITY) }
        // With nothing to show too: what the caller gave is wrong whatever the values.
        assertFailsWith<IllegalArgumentException> { sparkEnds(emptyList(), min = 2.0, max = 1.0) }
    }

    /** A value stands between the ends as far up as it is of the way from one to the other, and past them outside. */
    @Test
    fun a_value_stands_between_the_ends_and_past_them_out_of_the_box() {
        val box = Size(104f, 44f)
        assertEquals(42f, levelOf(0.0, 0.0..100.0, box, inset = 2f), "the foot")
        assertEquals(2f, levelOf(100.0, 0.0..100.0, box, inset = 2f), "the top")
        assertEquals(32f, levelOf(25.0, 0.0..100.0, box, inset = 2f), "a quarter of the way up")
        assertEquals(-8f, levelOf(125.0, 0.0..100.0, box, inset = 2f), "past the top")
        assertEquals(22f, levelOf(7.0, 7.0..7.0, box, inset = 2f), "ends that are one: halfway")
        val points = sparkPoints(listOf(25.0, 75.0), box, inset = 2f, rtl = false, ends = 0.0..100.0)
        assertEquals(listOf(Offset(2f, 32f), Offset(102f, 12f)), points)
        assertEquals(listOf(null), sparkPoints(listOf(5.0), box, inset = 2f, rtl = false, ends = null))
    }

    /** Given ends, a line stands as high as its values are between them, not from the foot of the box to its top. */
    @Test
    fun a_line_stands_between_the_ends_it_is_given() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) { PantrixSparkline(listOf(25, 75), tagKey = KEY, min = 0, max = 100) }
        }
        // Twenty-five is three quarters of the way down the 112 pixels inside the edges, seventy-five a quarter.
        val line = assertNotNull(spark().boundsOf(ink))
        assertTrue(line.top in 30..34 && line.bottom in 94..98, "from 36 down to 92, as thick as the line: $line")
    }

    /** A value past an end given goes out of the box, and is cut off at its edge; nothing is drawn past it. */
    @Test
    fun a_value_past_an_end_is_cut_off_at_the_box_s_edge() = runComposeUiTest {
        var kind by mutableStateOf(SparklineKind.Line)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Box(Modifier.testTag(AROUND).padding(top = 16.dp)) {
                    PantrixSparkline(listOf(50, 150), kind = kind, tagKey = KEY, max = 100)
                }
            }
        }
        // There are 64 pixels of the page over the sparkline.
        val around = drawnAs(AROUND)
        assertNull(around.boundsOf(ink, within = IntRect(0, 0, around.width, 64)), "nothing over the box")
        val line = assertNotNull(around.boundsOf(ink, within = IntRect(0, 64, around.width, around.height)))
        assertEquals(64, line.top, "up to the box's top: $line")
        kind = SparklineKind.Bar
        waitForIdle()
        val bars = drawnAs(AROUND)
        assertNull(bars.boundsOf(ink, within = IntRect(0, 0, bars.width, 64)), "no bar over the box")
        val tall = assertNotNull(bars.boundsOf(ink, within = IntRect(bars.width / 2, 0, bars.width, bars.height)))
        assertEquals(64 until 192, tall.top until tall.bottom, "the bar past the top as tall as the box")
    }

    /** Bars stand from the foot where nought is under it: a foot over nought is where they start. */
    @Test
    fun bars_stand_from_a_foot_over_nought() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixSparkline(listOf(50, 100), kind = SparklineKind.Bar, tagKey = KEY, min = 40)
            }
        }
        val drawn = spark()
        val half = drawn.width / 2
        val low = assertNotNull(drawn.boundsOf(ink, within = IntRect(0, 0, half, drawn.height)))
        val high = assertNotNull(drawn.boundsOf(ink, within = IntRect(half, 0, drawn.width, drawn.height)))
        // Fifty is a sixth of the way from forty to a hundred.
        assertTrue(low.bottom == drawn.height && low.height in 20..23, "a sixth of the box, on its foot: $low")
        assertEquals(0 until drawn.height, high.top until high.bottom, "the most, the whole box")
    }

    /**
     * A reference line is dashed across the box in the colour charts write in, and taken into the height: under
     * it, values over half of it stand halfway down.
     */
    @Test
    fun a_reference_line_is_dashed_across_and_taken_into_the_height() = runComposeUiTest {
        var width by mutableStateOf(1.dp)
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixSparkline(
                    listOf(10, 20),
                    tagKey = KEY,
                    style = ChartStyle(markLineWidth = width),
                    reference = 30
                )
            }
        }
        val drawn = spark()
        // Thirty is the most: the line at the top, inside the edges, on whole pixels.
        val line = assertNotNull(drawn.boundsOf(label))
        assertEquals(6 until 10, line.top until line.bottom, "four pixels thick at the top: $line")
        val dashes = (0 until drawn.width).count { drawn[it, 8].isCloseTo(label) }
        assertTrue(dashes in drawn.width / 4..drawn.width * 3 / 4, "dashed: $dashes of ${drawn.width}")
        val values = assertNotNull(drawn.boundsOf(ink))
        assertTrue(values.top in 58..62, "twenty halfway down between ten and thirty: $values")
        width = 0.dp
        waitForIdle()
        assertTrue(!spark().shows(label), "none as wide as nothing")
    }

    /**
     * Bars stand over the reference line: it shows beside a bar that is lower and not through a higher one, and at
     * a bar's value it runs along the bar's top.
     */
    @Test
    fun bars_stand_over_the_reference_line() = runComposeUiTest {
        var level by mutableStateOf(20)
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixSparkline(listOf(10, 30, 40), kind = SparklineKind.Bar, tagKey = KEY, reference = level)
            }
        }
        val drawn = spark()
        // Twenty is half of forty: the line halfway down, over the bar of ten and behind the bar of forty.
        val third = drawn.width / 3
        assertNotNull(drawn.boundsOf(label, within = IntRect(0, 60, third, 68)), "beside the low bar")
        assertNull(drawn.boundsOf(label, within = IntRect(third * 2 + 8, 60, drawn.width - 8, 68)), "behind the high")
        level = 30
        waitForIdle()
        // Thirty is a quarter of the way down: the bar of thirty's top at 32, the line four thick about it.
        val bar = assertNotNull(spark().boundsOf(ink, within = IntRect(third, 0, third * 2, 128)))
        assertEquals(32, bar.top, "the bar of thirty")
        val line = assertNotNull(spark().boundsOf(label, within = IntRect(0, 0, 4, 128)), "in the gap at the start")
        assertEquals(30 until 34, line.top until line.bottom, "along the bar's top")
    }

    /** The last value is marked with a dot as large as the style's marker: the last that is a number. */
    @Test
    fun the_last_value_is_marked_with_a_dot() = runComposeUiTest {
        var marked by mutableStateOf(false)
        var values by mutableStateOf(listOf<Number?>(5, 5, 5, 5))
        setContent {
            ColorPage(colors = TOLD_APART) { PantrixSparkline(values, tagKey = KEY, markLast = marked) }
        }
        val end = IntRect(spark().width - 32, 0, spark().width, spark().height)
        val plain = assertNotNull(spark().boundsOf(ink, within = end))
        assertTrue(plain.height <= 10, "a line alone, eight pixels thick: $plain")
        marked = true
        waitForIdle()
        val dot = assertNotNull(spark().boundsOf(ink, within = end))
        // A dot 32 pixels across, halfway down the box, its middle half of it in from the box's end: whole in it.
        assertTrue(dot.height in 30..33, "the dot: $dot")
        // Over the line, which is eight pixels about the middle, there is the dot alone: its middle 16 in from the end.
        val cap = assertNotNull(spark().boundsOf(ink, within = IntRect(end.left, 0, end.right, 58)))
        assertTrue((cap.left + cap.right) / 2 in 367..369, "kept in the box, as far in as half of it: $cap")
        values = listOf(5, 5, 5, null)
        waitForIdle()
        assertNull(spark().boundsOf(ink, within = end), "no value at the end")
        // The third of four values, two thirds of the way along the 352 pixels inside the edges.
        val third = assertNotNull(spark().boundsOf(ink, within = IntRect(234, 0, 268, spark().height)))
        assertTrue(third.height in 30..33, "the dot on the last value that is a number: $third")
    }

    /** On bars the last value's bar is drawn in the colour and the others in a quieter share of it. */
    @Test
    fun the_last_bar_is_marked_by_its_colour() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixSparkline(listOf(10, 20, 30, null), kind = SparklineKind.Bar, tagKey = KEY, markLast = true)
            }
        }
        val drawn = spark()
        val band = drawn.width / 4
        val quiet = ink.copy(alpha = 0.5f).compositeOver(COLOR_PAGE)
        assertClose(quiet, drawn[band / 2, drawn.height - 2], "the first bar")
        assertClose(quiet, drawn[band + band / 2, drawn.height - 2], "the second")
        assertClose(ink, drawn[band * 2 + band / 2, drawn.height - 2], "the last that has a value")
    }

    /**
     * A line goes from value to value as its curve says: a step after each holds it until the next, and a smooth
     * one rounds the rise into a peak, higher than a straight one halfway up it.
     */
    @Test
    fun a_line_goes_from_value_to_value_as_its_curve_says() = runComposeUiTest {
        var curve by mutableStateOf(ChartCurve.Linear)
        var values by mutableStateOf(listOf(0, 10))
        setContent {
            ColorPage(colors = TOLD_APART) { PantrixSparkline(values, tagKey = KEY, curve = curve) }
        }
        val middle = spark().width / 2
        assertClose(ink, spark()[middle, 64], "straight, halfway up halfway along")
        curve = ChartCurve.StepAfter
        waitForIdle()
        assertClose(COLOR_PAGE, spark()[middle, 64], "not there when it steps")
        assertClose(ink, spark()[middle, 120], "it holds nought until the last value")
        values = listOf(0, 10, 0)
        curve = ChartCurve.Linear
        waitForIdle()
        val column = IntRect(98, 0, 102, 128)
        val straight = assertNotNull(spark().boundsOf(ink, within = column))
        curve = ChartCurve.Smooth
        waitForIdle()
        val smooth = assertNotNull(spark().boundsOf(ink, within = column))
        assertTrue(smooth.top < straight.top - 10, "rounded over the straight line: $smooth, $straight")
    }

    /** The style's line width and bar gap are the sparkline's. */
    @Test
    fun the_style_gives_the_line_s_width_and_the_bars_gap() = runComposeUiTest {
        var kind by mutableStateOf(SparklineKind.Line)
        var style by mutableStateOf<ChartStyle?>(null)
        setContent {
            ColorPage(colors = TOLD_APART) { PantrixSparkline(listOf(5, 5), kind = kind, tagKey = KEY, style = style) }
        }
        assertTrue(assertNotNull(spark().boundsOf(ink)).height in 7..9, "the theme's two dp")
        style = ChartStyle(lineWidth = 4.dp)
        waitForIdle()
        assertTrue(assertNotNull(spark().boundsOf(ink)).height in 15..17, "four dp")
        kind = SparklineKind.Bar
        style = null
        waitForIdle()
        val half = spark().width / 2
        val gapped = assertNotNull(spark().boundsOf(ink, within = IntRect(0, 0, half, spark().height)))
        assertEquals(half - 4, gapped.right, "a dp from the middle, half the theme's gap")
        style = ChartStyle(barGap = 0.dp)
        waitForIdle()
        assertEquals(half, assertNotNull(spark().boundsOf(ink, within = IntRect(0, 0, half, 128))).right, "no gap")
    }

    /** The file of a sparkline holds its dashed reference line, and is cut at the box only where an end is given. */
    @Test
    fun the_file_holds_the_reference_line_and_is_cut_where_an_end_is_given() = runComposeUiTest {
        var reference by mutableStateOf<Number?>(null)
        var max by mutableStateOf<Number?>(null)
        setContent {
            TestTheme {
                PantrixSparkline(
                    listOf(1, 3, 2),
                    tagKey = KEY,
                    export = ChartExport(formats = listOf(ChartExportFormat.Svg)) { files += it },
                    reference = reference,
                    max = max
                )
            }
        }
        val plain = made()
        assertTrue("stroke-dasharray" !in plain && "<clipPath" !in plain, "a line alone: $plain")
        reference = 2.5
        max = 2.5
        waitForIdle()
        val both = made()
        assertTrue("stroke-dasharray" in both, "the reference line, dashed")
        assertTrue("<clipPath" in both, "cut at the top given")
    }

    private fun ComposeUiTest.spark(): PixelMap = drawnAs(SPARK)

    /** Presses the sparkline's button and gives back the file it makes, as text. */
    private fun ComposeUiTest.made(): String {
        files.clear()
        onNodeWithTag("$SPARK.Export").performClick()
        waitForIdle()
        return files.single().bytes.decodeToString()
    }

    private companion object {
        const val KEY = "options"
        const val SPARK = "Sparkline_options"
        const val AROUND = "around"
    }
}
