package com.pantrixui.android.components

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.BarSeries
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.RangeKind
import com.pantrixui.android.components.chart.cartesian.RangeSeries
import com.pantrixui.android.components.chart.common.ChartCurve
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * What a range draws, looked at in pixels: a band between its two lines that stands on nothing, a bar from the one
 * value to the other that is round at both ends, the marks of the place that is pointed at, and its two values
 * written at its two ends.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartRangeColorsTest {
    private val first = TOLD_APART.chart[0]
    private val tint = first.copy(alpha = TINT).compositeOver(COLOR_PAGE)
    private val ink = TOLD_APART.textSecondary

    /** A range with the lower and the higher values [ends] at the places P0, P1 and so on. */
    private fun range(
        ends: List<Pair<Number?, Number?>>,
        kind: RangeKind = RangeKind.Area,
        curve: ChartCurve = ChartCurve.Linear,
        labels: ChartDataLabels? = null
    ): ChartSeries = RangeSeries(
        key = "a",
        name = "a",
        data = ends.withIndex().toList(),
        x = { "P${it.index}" },
        low = { it.value.first },
        high = { it.value.second },
        kind = kind,
        curve = curve,
        labels = labels
    )

    /** A chart of the tests' size on an axis from nought to four hundred with no grid, unless [yAxis] is another. */
    @Composable
    private fun Ranges(
        series: ChartSeries,
        yAxis: ChartAxis? = AXIS,
        tooltip: ChartTooltip? = null,
        state: ChartState = ChartState(),
        style: ChartStyle? = null
    ) {
        Visits(
            series = listOf(series),
            modifier = Modifier.height(TALL),
            width = WIDE,
            yAxis = yAxis,
            legend = null,
            tooltip = tooltip,
            state = state,
            style = style
        )
    }

    /**
     * A band lies between the line through its higher values and the line through its lower ones: both lines in the
     * series' colour, a tint of it between them, and the page over the one and under the other, down to the plot's
     * foot. A band stands on nothing.
     */
    @Test
    fun a_band_lies_between_its_two_lines_and_stands_on_nothing() = runComposeUiTest {
        val ends = listOf(100 to 300, 150 to 250, 100 to 300, 150 to 250)
        setContent { ColorPage(colors = TOLD_APART) { Ranges(range(ends)) } }
        val drawn = plot()
        val x = placeX(2, of = 4)
        assertClose(first, drawn[x, level(250)], "the line through the higher values")
        assertClose(first, drawn[x, level(150)], "the line through the lower values")
        assertClose(tint, drawn[x, level(200)], "between the two")
        assertClose(tint, drawn[x, level(230)], "between the two, near the upper")
        assertClose(COLOR_PAGE, drawn[x, level(250) - CLEAR], "over the upper line")
        assertClose(COLOR_PAGE, drawn[x, level(150) + CLEAR], "under the lower line")
        assertClose(COLOR_PAGE, drawn[x, level(20)], "near the plot's foot")
        // From place to place: halfway between two places the band is as tall as halfway between their ranges.
        val between = (placeX(2, of = 4) + placeX(3, of = 4)) / 2
        assertClose(first, drawn[between, level(275)], "the upper line between two places")
        assertClose(first, drawn[between, level(125)], "the lower line between two places")
        assertClose(tint, drawn[between, level(200)], "the band between two places")
    }

    /** Which of a row's two values is the greater does not matter to what is drawn. */
    @Test
    fun a_band_whose_values_are_given_the_other_way_about_is_drawn_alike() = runComposeUiTest {
        var ends by mutableStateOf(listOf(100 to 300, 150 to 250, 100 to 300))
        setContent { ColorPage(colors = TOLD_APART) { Ranges(range(ends)) } }
        val one = plot()
        ends = ends.map { it.second to it.first }
        waitForIdle()
        assertSamePixels(one, plot(), "the band, its values the other way about")
    }

    /**
     * A band with one place is a line from its lower value to its higher, as wide as the band's lines are and round
     * at its two ends: a band through one place would be nothing at all.
     */
    @Test
    fun a_band_of_one_place_is_a_line_from_its_low_to_its_high() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Ranges(range(listOf(100 to 300))) } }
        val line = assertNotNull(plot().boundsOf(first))
        val whole = band(1, of = 1)
        assertTrue(abs(line.width - LINE) <= 1, "as wide as a line, to the pixel its soft edge is: $line")
        assertTrue(abs(line.left + line.right - whole.left - whole.right) <= 2, "in the middle of the plot: $line")
        assertTrue(abs(line.top - (level(300) - LINE / 2)) <= 1, "to its higher value, and the round of its end: $line")
        assertTrue(abs(line.bottom - (level(100) + LINE / 2)) <= 1, "from its lower value: $line")
    }

    /**
     * A band stops before a row that has no values and starts again after it; a place with none before it and none
     * after is a line.
     */
    @Test
    fun a_band_stops_where_a_row_has_no_values() = runComposeUiTest {
        val ends = listOf<Pair<Number?, Number?>>(100 to 300, 100 to 300, null to null, 100 to 300)
        setContent { ColorPage(colors = TOLD_APART) { Ranges(range(ends)) } }
        val drawn = plot()
        val places = (1..4).map { placeX(it, of = 4) }
        assertClose(tint, drawn[(places[0] + places[1]) / 2, level(200)], "between the first two places")
        assertClose(COLOR_PAGE, drawn[(places[1] + places[2]) / 2, level(200)], "before the row with no values")
        assertClose(COLOR_PAGE, drawn[places[2], level(200)], "at the row with no values")
        assertClose(COLOR_PAGE, drawn[(places[2] + places[3]) / 2, level(200)], "after it")
        // The last place stands alone: a line from its lower value to its higher, at the plot's very end.
        assertClose(first, drawn[places[3] - 1, level(200)], "the place that stands alone")
    }

    /**
     * The two lines of a band go from point to point as the series' curve says: stepping, each holds its level
     * until the next place, where a straight one would be halfway to the next level.
     */
    @Test
    fun the_lines_of_a_band_go_as_its_curve_says() = runComposeUiTest {
        val ends = listOf(100 to 200, 200 to 300, 100 to 200)
        setContent { ColorPage(colors = TOLD_APART) { Ranges(range(ends, curve = ChartCurve.StepAfter)) } }
        val drawn = plot()
        val between = (placeX(1, of = 3) + placeX(2, of = 3)) / 2
        assertClose(first, drawn[between, level(200)], "the upper line holds the first place's level")
        assertClose(first, drawn[between, level(100)], "the lower line holds the first place's level")
        assertClose(tint, drawn[between, level(150)], "the band between them")
        assertClose(COLOR_PAGE, drawn[between, level(250)], "over the upper line, where a straight one would pass")
    }

    /**
     * A range of bars has a bar at each place from its lower value to its higher, in the middle of the place's
     * band, whichever of the two is given as the higher. Both of its ends are round: it stands on nothing.
     */
    @Test
    fun a_bar_of_a_range_goes_from_its_low_to_its_high() = runComposeUiTest {
        val ends = listOf(100 to 300, 0 to 400, 300 to 100, 200 to 250)
        setContent { ColorPage(colors = TOLD_APART) { Ranges(range(ends, kind = RangeKind.Bar)) } }
        val drawn = plot()
        val bars = (1..4).map { assertNotNull(drawn.boundsOf(first, within = band(it))) }
        listOf(300 to 100, 400 to 0, 300 to 100, 250 to 200).zip(bars).forEach { (levels, bar) ->
            assertTrue(abs(bar.top - level(levels.first)) <= 1, "to ${levels.first}: $bar")
            assertTrue(abs(bar.bottom - level(levels.second)) <= 1, "from ${levels.second}: $bar")
        }
        bars.zip((1..4).map { band(it) }).forEach { (bar, band) ->
            assertTrue(abs(bar.width - band.width * 0.7f) <= 2f, "seven tenths of its band: $bar in $band")
            assertTrue(abs(bar.left + bar.right - band.left - band.right) <= 2, "in the middle of it: $bar in $band")
        }
        val bar = bars.first()
        assertClose(first, drawn[bar.left, (bar.top + bar.bottom) / 2], "the bar's side, halfway up")
        listOf(bar.top, bar.bottom - 1).forEach { y ->
            assertClose(COLOR_PAGE, drawn[bar.left, y], "a corner of the bar, which is round, at $y")
            assertClose(COLOR_PAGE, drawn[bar.right - 1, y], "the corner across from it, at $y")
        }
    }

    /**
     * A bar that stands on nought is round at its end alone; and where the two values of a range are one value, its
     * bar is a pixel long there: a place that has a range shows it.
     */
    @Test
    fun a_bar_from_nought_is_square_at_its_foot_and_a_range_of_one_value_is_a_pixel_long() = runComposeUiTest {
        var series by mutableStateOf<ChartSeries>(BarSeries("a", "a", listOf(300), x = { "P0" }, y = { it }))
        setContent { ColorPage(colors = TOLD_APART) { Ranges(series) } }
        val standing = assertNotNull(plot().boundsOf(first))
        assertClose(first, plot()[standing.left, standing.bottom - 1], "the foot of a bar that stands on nought")
        series = range(listOf(200 to 200), kind = RangeKind.Bar)
        waitForIdle()
        val thin = assertNotNull(plot().boundsOf(first))
        assertEquals(1, thin.height, "a pixel long: $thin")
        assertTrue(abs(thin.top - level(200)) <= 1, "at its value: $thin")
    }

    /**
     * A bar that stands on nothing is as round as it can be where its style asks for more: its two round ends
     * share its length between them, half each, and across the bar a corner takes half its width.
     */
    @Test
    fun a_bar_of_a_range_is_as_round_as_its_length_and_its_width_let_it_be() = runComposeUiTest {
        val ends = listOf(100 to 300, 190 to 210)
        val style = ChartStyle(barRadius = 100.dp, barMaxWidth = 10.dp)
        setContent { ColorPage(colors = TOLD_APART) { Ranges(range(ends, kind = RangeKind.Bar), style = style) } }
        val drawn = plot()
        // A long bar ten dp wide: its corners are half its width across, twenty pixels.
        val long = assertNotNull(drawn.boundsOf(first, within = band(1, of = 2)))
        assertEquals(10 * PIXELS, long.width, "as wide as its style lets it be: $long")
        assertClose(COLOR_PAGE, drawn[long.left + 4, long.top + 4], "outside a corner of twenty pixels, at the top")
        assertClose(COLOR_PAGE, drawn[long.left + 4, long.bottom - 5], "and at the foot")
        assertClose(first, drawn[long.left + 8, long.top + 8], "inside it")
        // A short bar, some twenty-four pixels long: its corners are half its length, and a third would fill this.
        val short = assertNotNull(drawn.boundsOf(first, within = band(2, of = 2)))
        assertTrue(short.height in 20..28, "a bar of twenty of the axis' four hundred: $short")
        assertClose(COLOR_PAGE, drawn[short.left + 2, short.top + 2], "outside a corner of half the bar's length")
        assertClose(first, drawn[short.left + 2, (short.top + short.bottom) / 2], "its side, halfway along")
    }

    /**
     * The axis of a range is about its values and does not go down to nought for it: a range far from nought fills
     * the plot's height, where a bar from nought to the same value would leave it a sliver.
     */
    @Test
    fun the_axis_of_a_range_does_not_go_down_to_nought() = runComposeUiTest {
        val far = range(listOf(1000 to 1100, 1010 to 1090), kind = RangeKind.Bar)
        setContent { ColorPage(colors = TOLD_APART) { Ranges(far, yAxis = ChartAxis(grid = false)) } }
        val bar = assertNotNull(plot().boundsOf(first, within = band(1, of = 2)))
        assertTrue(bar.height > band(1, of = 2).height / 2, "most of the plot's height: $bar in ${band(1, of = 2)}")
    }

    /**
     * The place of a band that is pointed at has a mark at each of its two ends, where a line has one; a place that
     * is not pointed at has none.
     */
    @Test
    fun the_place_pointed_at_has_a_mark_at_each_end_of_the_band() = runComposeUiTest {
        val state = ChartState()
        val ends = listOf(100 to 300, 150 to 250, 100 to 300)
        setContent { ColorPage(colors = TOLD_APART) { Ranges(range(ends), state = state) } }
        val x = placeX(2, of = 3)
        val over = level(250) - INSIDE_A_MARK
        val under = level(150) + INSIDE_A_MARK
        assertClose(COLOR_PAGE, plot()[x, over], "over the upper line, before")
        assertClose(COLOR_PAGE, plot()[x, under], "under the lower line, before")
        state.selection = ChartSelection("P1")
        waitForIdle()
        assertClose(first, plot()[x, over], "the mark on the higher value")
        assertClose(first, plot()[x, under], "the mark on the lower value")
        // And nothing at the place before it.
        assertClose(COLOR_PAGE, plot()[placeX(1, of = 3) + LINE, level(300) - INSIDE_A_MARK], "another place")
    }

    /**
     * A bar of a range that is pointed at by itself has a soft ring of its colour around it, on the shade of its
     * place's band.
     */
    @Test
    fun a_bar_of_a_range_pointed_at_by_itself_has_a_ring() = runComposeUiTest {
        val state = ChartState()
        val ends = listOf(100 to 300, 100 to 300)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Ranges(range(ends, kind = RangeKind.Bar), tooltip = ChartTooltip(shared = false), state = state)
            }
        }
        val bar = assertNotNull(plot().boundsOf(first, within = band(1, of = 2)))
        val beside = bar.left - 2 to (bar.top + bar.bottom) / 2
        assertClose(COLOR_PAGE, plot()[beside.first, beside.second], "beside the bar, before")
        state.selection = ChartSelection("P0", series = "a")
        waitForIdle()
        val shade = TOLD_APART.borderHover.copy(alpha = SHADE).compositeOver(COLOR_PAGE)
        assertClose(first.copy(alpha = RING).compositeOver(shade), plot()[beside.first, beside.second], "the ring")
    }

    /**
     * The two values of a range are written at its two ends: the higher over the upper end and the lower under the
     * lower one, for a bar and for a band. Here the lower is written long and the higher short, to tell them apart.
     */
    @Test
    fun the_two_values_of_a_range_are_written_at_its_two_ends() = runComposeUiTest {
        var kind by mutableStateOf(RangeKind.Bar)
        val labels = ChartDataLabels(format = { if (it > 200) "8" else "8888888" })
        val ends = listOf(100 to 300, 100 to 300, 100 to 300)
        setContent { ColorPage(colors = TOLD_APART) { Ranges(range(ends, kind, labels = labels)) } }
        RangeKind.entries.forEach { now ->
            kind = now
            waitForIdle()
            val drawn = plot()
            // The middle place of three: its strip has the place in its middle, for bars and for points alike.
            val whole = band(2, of = 3)
            val over = assertNotNull(drawn.boundsOf(ink, within = whole.copy(bottom = level(300))), "$now: over it")
            val under = assertNotNull(drawn.boundsOf(ink, within = whole.copy(top = level(100))), "$now: under it")
            assertTrue(over.width * 3 < under.width, "$now: the higher over it and the lower under it: $over, $under")
            assertNull(drawn.boundsOf(ink, within = whole.copy(top = level(280), bottom = level(120))), "$now: inside")
        }
    }

    /** A range with no labels writes nothing in the plot. */
    @Test
    fun a_range_with_no_labels_writes_nothing() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Ranges(range(listOf(100 to 300, 100 to 300), RangeKind.Bar)) } }
        val whole = band(1, of = 2).let { IntRect(it.left, it.top, band(2, of = 2).right, it.bottom) }
        assertNull(plot().boundsOf(ink, within = whole), "no value is written in the plot")
    }

    /**
     * When the values of a range change, both of its ends go from what they were to what they are: partway through,
     * the lower end is on its way as much as the higher.
     */
    @Test
    fun both_ends_of_a_range_go_from_what_they_were_to_what_they_are() = runComposeUiTest {
        mainClock.autoAdvance = false
        var ends by mutableStateOf(listOf(0 to 100, 0 to 100))
        setContent {
            ColorPage(motion = PantrixMotion(), colors = TOLD_APART) { Ranges(range(ends, kind = RangeKind.Bar)) }
        }
        advanceTimeByFrame()
        advanceTimeBy(COMING_IN)
        val before = assertNotNull(plot().boundsOf(first, within = band(1, of = 2)))
        ends = listOf(200 to 400, 200 to 400)
        advanceTimeByFrame()
        advanceTimeBy(CHANGING / 2)
        val between = assertNotNull(plot().boundsOf(first, within = band(1, of = 2)))
        advanceTimeBy(CHANGING)
        val after = assertNotNull(plot().boundsOf(first, within = band(1, of = 2)))
        assertTrue(abs(after.bottom - level(200)) <= 1 && abs(after.top - level(400)) <= 1, "it arrives: $after")
        assertTrue(between.top in (after.top + A_FEW)..(before.top - A_FEW), "its higher end on its way: $between")
        assertTrue(between.bottom in (after.bottom + A_FEW)..(before.bottom - A_FEW), "and its lower: $between")
    }

    private fun ComposeUiTest.plot(): PixelMap = drawnAs(CHART_PLOT)

    /** The band of the place [number] of [of], in the plot's pixels: its strip. */
    private fun ComposeUiTest.band(
        number: Int,
        of: Int = 4
    ): IntRect {
        check(number in 1..of)
        val plot = boundsOf(CHART_PLOT)
        val strip = boundsOf(chartPlace(number))
        return IntRect(
            left = ((strip.left - plot.left).value * PIXELS).roundToInt(),
            top = ((strip.top - plot.top).value * PIXELS).roundToInt(),
            right = ((strip.right - plot.left).value * PIXELS).roundToInt(),
            bottom = ((strip.bottom - plot.top).value * PIXELS).roundToInt()
        )
    }

    /** The row of the plot's pixels at which [value] stands, on the tests' axis from nought to four hundred. */
    private fun ComposeUiTest.level(value: Int): Int {
        // The first strip, which every chart with a place has, is as tall as the plot.
        val whole = band(1, of = 1)
        return (whole.bottom - (whole.bottom - whole.top) * value / AXIS_TOP).roundToInt()
    }

    /**
     * The column of the plot's pixels at which the place [number] of [of] stands, in a chart whose places are
     * points: the first at the plot's start and the last at its end.
     */
    private fun ComposeUiTest.placeX(
        number: Int,
        of: Int
    ): Int {
        val start = band(1, of).left
        val end = band(of, of).right
        return (start + (end - start) * (number - 1f) / (of - 1f)).roundToInt()
    }

    private companion object {
        /** How many pixels the colour page has to a dp. */
        const val PIXELS = 4

        /** A chart that fits the colour page, which is 240dp wide and, at four pixels to a dp, 192dp tall. */
        val WIDE = 200.dp
        val TALL = 150.dp

        /** The tests' axis: from nought to four hundred, with no lines across the plot. */
        const val AXIS_TOP = 400f
        val AXIS = ChartAxis(min = 0.0, max = 400.0, grid = false)

        /** How much of its colour a band's tint, the ring around a pointed bar and the shade of its band have. */
        const val TINT = 0.16f
        const val RING = 0.24f
        const val SHADE = 0.16f

        /** A line two dp wide, in pixels. */
        const val LINE = 8

        /** Clear of a line, measured from its middle: more than half its width and the soft edge. */
        const val CLEAR = 12

        /** Past a line and still on the mark of a value that is pointed at, which is twenty pixels about its middle. */
        const val INSIDE_A_MARK = 14

        /** Longer than a chart takes to come in, and than its values take to change, in milliseconds. */
        const val COMING_IN = 1000L
        const val CHANGING = 350L

        /** More pixels than a bar's edge slips by. */
        const val A_FEW = 8
    }
}
