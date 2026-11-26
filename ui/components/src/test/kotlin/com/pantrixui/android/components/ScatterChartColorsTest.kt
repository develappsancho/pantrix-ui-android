package com.pantrixui.android.components

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartMark
import com.pantrixui.android.components.chart.cartesian.ChartReferenceBand
import com.pantrixui.android.components.chart.cartesian.ChartReferenceLine
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.scatter.ScatterSeries
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * A scatter chart in pixels: its points and its bubbles in their series' colours where their values put them, the
 * point that is pointed at, the lines of its frame, its marks and the legend's samples.
 *
 * The chart is 200dp by 140dp at four pixels to a dp, with no axes written unless a test says: its plot is then the
 * box less forty pixels at each side, from (40, 40) to (760, 520).
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ScatterChartColorsTest {
    private val first = TOLD_APART.chart[0]
    private val second = TOLD_APART.chart[1]

    /**
     * Each series is drawn in the chart colour of its place, a mark of eight dp at each of its points: nought at
     * the plot's foot where lines start, a hundred at its top where they end.
     */
    @Test
    fun each_series_is_drawn_in_its_colour_where_its_values_put_it() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Bare() } }
        val drawn = plot()
        assertEquals(800 to 560, drawn.width to drawn.height)
        val middle = drawn.boundsOf(first, within = IntRect(300, 200, 500, 360))
        assertNear(IntRect(384, 264, 416, 296), middle, "a mark of thirty-two pixels in the plot's middle")
        listOf(42 to 518, 758 to 42, 42 to 42, 758 to 518).forEach { (x, y) ->
            assertClose(first, drawn[x, y], "the point at the plot's corner by ($x, $y)")
        }
        listOf(220, 580).forEach { x ->
            val low = drawn.boundsOf(second, within = IntRect(x - 60, 300, x + 60, 500))
            assertNear(IntRect(x - 16, 384, x + 16, 416), low, "the control's point at $x")
        }
        assertClose(COLOR_PAGE, drawn[300, 150], "nothing where there is no point")
    }

    /** A series is drawn as its mark: a square reaches where a circle of the same weight does not, and so on. */
    @Test
    fun a_series_is_drawn_as_its_mark() = runComposeUiTest {
        var marker by mutableStateOf(ChartMarker.Circle)
        setContent {
            ColorPage(colors = TOLD_APART) {
                val x: (Reading) -> Number? = { it.dose }
                val y: (Reading) -> Number? = { it.effect }
                Bare(series = listOf(ScatterSeries("treated", "Treated", THE_TREATED, x, y, marker = marker)))
            }
        }
        assertClose(COLOR_PAGE, plot()[412, 292], "past a circle's rim")
        assertClose(COLOR_PAGE, plot()[418, 280], "and beside it")
        marker = ChartMarker.Square
        waitForIdle()
        assertClose(first, plot()[412, 292], "inside a square's corner")
        assertClose(COLOR_PAGE, plot()[418, 280], "and past its side")
        marker = ChartMarker.Diamond
        waitForIdle()
        assertClose(first, plot()[418, 280], "inside a diamond's corner")
        assertClose(COLOR_PAGE, plot()[412, 292], "and past its side")
    }

    /**
     * A bubble is a disc filled with half of its series' colour, with its edge in the whole colour. The largest is
     * forty dp across, one of a quarter of its size half as wide, and one of next to nothing as small as a mark.
     * The axes keep room for the largest at their ends: it is drawn whole.
     */
    @Test
    fun a_bubble_is_as_large_as_its_size_and_drawn_whole() = runComposeUiTest {
        val readings = listOf(Reading(0, 0, weight = 1), Reading(100, 100, weight = 100), Reading(50, 50, weight = 25))
        setContent { ColorPage(colors = TOLD_APART) { Bare(series = weighed(readings)) } }
        val drawn = plot()
        val half = first.copy(alpha = 0.5f).compositeOver(COLOR_PAGE)
        // Eighty pixels from the largest's middle to its rim, of which the plot keeps thirty-two free about itself:
        // the axes' ends stand forty-eight in from the plot's.
        assertClose(half, drawn[712, 88], "the largest bubble's fill")
        assertClose(first, drawn[790, 88], "and its edge")
        assertClose(first, drawn[788, 88], "a dp wide, inside its rim")
        assertClose(half, drawn[786, 88], "and no wider")
        val largest = drawn.boundsOf(first, within = IntRect(600, 0, 800, 200))
        assertNear(IntRect(632, 8, 792, 168), largest, "a hundred and sixty pixels across, and all of it drawn")
        val quarter = drawn.boundsOf(first, within = IntRect(300, 200, 500, 360))
        assertNear(IntRect(360, 240, 440, 320), quarter, "a quarter of the size is half as wide")
        val least = drawn.boundsOf(first, within = IntRect(0, 400, 200, 560))
        assertNear(IntRect(72, 456, 104, 488), least, "the smallest is as large as a mark")
        assertClose(half, drawn[88, 472], "and filled as the others are")
        // Nought is the end of each axis here, not a value inside it: no line marks it.
        assertClose(COLOR_PAGE, drawn[88, 300], "no line up the plot at nought")
        assertClose(COLOR_PAGE, drawn[400, 472], "and none across it")
    }

    /**
     * The point that is pointed at is a larger mark with a soft ring about it, and two lines go through it, across
     * the plot and up it; a tooltip that asks for no lines has none.
     */
    @Test
    fun the_point_that_is_pointed_at_is_marked() = runComposeUiTest {
        val state = ChartState()
        var tooltip by mutableStateOf<ChartTooltip?>(null)
        setContent { ColorPage(colors = TOLD_APART) { Bare(tooltip = tooltip, state = state) } }
        assertClose(COLOR_PAGE, plot()[418, 280], "past the mark of a point at rest")
        state.selection = ChartSelection(2, "treated")
        waitForIdle()
        val line = TOLD_APART.borderHover
        val ring = first.copy(alpha = 0.24f).compositeOver(COLOR_PAGE)
        val pointed = plot()
        assertClose(first, pointed[418, 280], "the mark, ten dp across now")
        assertClose(first, pointed[400, 262], "up as well as along")
        assertClose(ring, pointed[421, 301], "the ring about it")
        assertClose(COLOR_PAGE, pointed[430, 310], "and nothing past the ring")
        assertClose(line, pointed[100, 280], "the line across the plot")
        assertClose(line, pointed[400, 100], "and the line up it")
        assertClose(COLOR_PAGE, pointed[20, 280], "which end where the plot does")
        assertClose(COLOR_PAGE, pointed[400, 540], "at its foot too")
        assertClose(first, pointed[42, 518], "the other points as they were")
        // The tooltip stands on what is under it: its lines are looked for at the point in the plot's corner,
        // whose tooltip stands beside it and clear of them.
        tooltip = ChartTooltip()
        state.selection = ChartSelection(0, "treated")
        waitForIdle()
        assertClose(line, plot()[700, 520], "a tooltip asks for the lines unless it says otherwise")
        assertClose(line, plot()[40, 100], "both of them")
        tooltip = ChartTooltip(crosshair = false)
        waitForIdle()
        assertClose(COLOR_PAGE, plot()[700, 520], "no line where the tooltip asks for none")
        assertClose(COLOR_PAGE, plot()[40, 100], "neither of them")
        assertClose(ring, plot()[61, 499], "and the ring still")
    }

    /** A bubble that is pointed at is filled whole, with the ring about it. */
    @Test
    fun a_bubble_that_is_pointed_at_is_filled_whole() = runComposeUiTest {
        val state = ChartState()
        val readings = listOf(Reading(0, 0, weight = 1), Reading(100, 100, weight = 100), Reading(50, 50, weight = 25))
        val bubbles = weighed(readings)
        setContent { ColorPage(colors = TOLD_APART) { Bare(series = bubbles, tooltip = null, state = state) } }
        state.selection = ChartSelection(2, "treated")
        waitForIdle()
        val drawn = plot()
        assertClose(first, drawn[410, 290], "filled with the whole colour")
        assertClose(first, drawn[400, 280], "over the lines that go through it")
        val ring = first.copy(alpha = 0.24f).compositeOver(COLOR_PAGE)
        assertClose(ring, drawn[435, 315], "the ring, twenty past its rim")
        assertClose(COLOR_PAGE, drawn[445, 325], "and nothing past the ring")
        assertClose(first.copy(alpha = 0.5f).compositeOver(COLOR_PAGE), drawn[712, 88], "the others as they were")
    }

    /**
     * Both axes draw the lines of their marks across the plot unless they say otherwise, and an axis that is not
     * given draws none.
     */
    @Test
    fun both_axes_draw_their_grid() = runComposeUiTest {
        var across by mutableStateOf<ChartAxis?>(ChartAxis())
        var up by mutableStateOf<ChartAxis?>(ChartAxis())
        setContent { ColorPage(colors = TOLD_APART) { Bare(xAxis = across, yAxis = up) } }
        val grid = TOLD_APART.divider

        fun lines(): Int = plot().countOf(grid)
        val both = lines()
        across = ChartAxis(grid = false)
        waitForIdle()
        val acrossAlone = lines()
        across = ChartAxis()
        up = ChartAxis(grid = false)
        waitForIdle()
        val upAlone = lines()
        val each = listOf(acrossAlone, upAlone)
        assertTrue(each.all { it in 1 until both }, "each axis has its own lines: $each of $both")
        across = ChartAxis(grid = false)
        waitForIdle()
        assertEquals(0, lines(), "and none where neither draws any")
        across = null
        up = null
        waitForIdle()
        assertEquals(0, lines(), "nor where no axis is given")
    }

    /**
     * The axes write their marked values beside the plot and under it, in the colour the axes are written in; an
     * axis that is not given writes none.
     */
    @Test
    fun the_axes_write_their_values() = runComposeUiTest {
        var axis by mutableStateOf<ChartAxis?>(ChartAxis(grid = false))
        setContent { ColorPage(colors = TOLD_APART) { Bare(xAxis = axis, yAxis = axis) } }
        assertTrue(plot().countOf(TOLD_APART.textSecondary) > 0, "the marked values are written")
        axis = null
        waitForIdle()
        assertEquals(0, plot().countOf(TOLD_APART.textSecondary), "and none with no axes")
    }

    /** An axis along the chart that has values on both sides of nought has a line at nought, up the plot. */
    @Test
    fun nought_along_the_chart_has_a_line() = runComposeUiTest {
        var from by mutableStateOf(-50)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Bare(series = studySeries(listOf(Reading(from, 0), Reading(50, 100)), control = emptyList()))
            }
        }
        val axis = TOLD_APART.border
        assertClose(axis, plot()[400, 100], "the line at nought, in the plot's middle")
        assertClose(axis, plot()[400, 500], "from its top to its foot")
        from = 0
        waitForIdle()
        assertTrue(!plot().shows(axis), "no line where nought is the axis' end")
    }

    /** Nought is no more inside an axis that ends at it, and a chart that draws lines of no width draws none. */
    @Test
    fun nought_at_the_end_of_the_axis_has_no_line() = runComposeUiTest {
        var style by mutableStateOf<ChartStyle?>(null)
        var readings by mutableStateOf(listOf(Reading(-50, 0), Reading(0, 100)))
        setContent {
            ColorPage(colors = TOLD_APART) {
                Study(
                    series = studySeries(readings, control = emptyList()),
                    modifier = Modifier.height(140.dp),
                    width = 200.dp,
                    xAxis = null,
                    yAxis = null,
                    legend = null,
                    style = style
                )
            }
        }
        val axis = TOLD_APART.border
        assertTrue(!plot().shows(axis), "no line where the axis ends at nought")
        readings = listOf(Reading(-50, 0), Reading(50, 100))
        waitForIdle()
        assertTrue(plot().shows(axis), "a line where nought is inside it")
        readings = listOf(Reading(-1, 0), Reading(1, 100))
        waitForIdle()
        assertTrue(plot().shows(axis), "inside an axis of one each way too")
        style = ChartStyle(gridWidth = 0.25.dp)
        waitForIdle()
        assertTrue(plot().shows(axis), "a line a pixel wide is a line")
        style = ChartStyle(gridWidth = 0.dp)
        waitForIdle()
        // A line of no width is a hairline to the canvas, in no colour of its own: nothing but the page is there.
        val none = plot()
        listOf(399, 400).forEach { x -> assertClose(COLOR_PAGE, none[x, 300], "no line of no width at $x") }
    }

    /** The lines through the point that is pointed at are as wide as the chart's lines are, and none at no width. */
    @Test
    fun the_lines_through_a_point_are_as_wide_as_the_chart_s_lines() = runComposeUiTest {
        var style by mutableStateOf<ChartStyle?>(ChartStyle(gridWidth = 0.25.dp))
        val state = ChartState().apply { selection = ChartSelection(2, "treated") }
        setContent {
            ColorPage(colors = TOLD_APART) {
                Study(
                    modifier = Modifier.height(140.dp),
                    width = 200.dp,
                    xAxis = null,
                    yAxis = null,
                    legend = null,
                    tooltip = null,
                    state = state,
                    style = style
                )
            }
        }
        val line = TOLD_APART.borderHover
        assertTrue(plot().shows(line), "a line a pixel wide is a line")
        style = ChartStyle(gridWidth = 0.dp)
        waitForIdle()
        // A line of no width is a hairline to the canvas, in no colour of its own: nothing but the page is there.
        val none = plot()
        listOf(279, 280).forEach { y -> assertClose(COLOR_PAGE, none[100, y], "no line across at $y") }
        listOf(399, 400).forEach { x -> assertClose(COLOR_PAGE, none[x, 100], "no line up at $x") }
    }

    /**
     * The tooltip's rows are of one point: the series' mark stands beside the first of them alone, and the others
     * have its place with nothing in it.
     */
    @Test
    fun the_tooltip_has_the_series_mark_beside_its_first_row() = runComposeUiTest {
        val state = ChartState().apply { selection = ChartSelection(0, "treated") }
        val readings = listOf(Reading(0, 0, weight = 1), Reading(100, 100, weight = 100), Reading(50, 50, weight = 25))
        setContent { ColorPage(colors = TOLD_APART) { Bare(series = weighed(readings), state = state) } }
        val card = drawnAs(SCATTER_TOOLTIP)
        val mark = assertNotNull(card.boundsOf(first), "the series' mark in the card")
        assertTrue(abs(mark.width - 32) <= 2 && abs(mark.height - 32) <= 2, "one mark of eight dp, and no more: $mark")
        // A heading and three rows: the first row is the second quarter of the card.
        val middle = (mark.top + mark.bottom) / 2
        assertTrue(middle > card.height / 4 && middle < card.height / 2, "beside the first row: $mark")
    }

    /**
     * The points come in by growing: nothing of them in the chart's first frame, smaller than they are partway in,
     * and whole once the chart is in.
     */
    @Test
    fun the_points_come_in_by_growing() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent { ColorPage(motion = PantrixMotion(), colors = TOLD_APART) { Bare() } }
        advanceTimeByFrame()
        assertTrue(!plot().shows(first), "nothing of the points in the first frame")

        fun middle(): IntRect? = plot().boundsOf(first, within = IntRect(300, 200, 500, 360))
        advanceTimeBy(COMING_IN / 4)
        val part = assertNotNull(middle(), "a point partway in")
        assertTrue(part.width in 4..26, "smaller than it is: $part")
        advanceTimeBy(COMING_IN)
        assertNear(IntRect(384, 264, 416, 296), middle(), "whole once the chart is in")
    }

    /** A point whose values change goes from where it was to where it is, and is there once it has arrived. */
    @Test
    fun a_point_goes_from_where_it_was_to_where_it_is() = runComposeUiTest {
        mainClock.autoAdvance = false
        var along by mutableStateOf(25)
        setContent {
            ColorPage(motion = PantrixMotion(), colors = TOLD_APART) {
                val readings = listOf(Reading(0, 0), Reading(100, 100), Reading(along, 50))
                Bare(series = studySeries(readings, control = emptyList()))
            }
        }
        advanceTimeByFrame()
        advanceTimeBy(COMING_IN)

        // A quarter of the way along is at 220, three quarters at 580, halfway up the plot.
        fun moving(): IntRect? = plot().boundsOf(first, within = IntRect(150, 240, 650, 320))
        assertNear(IntRect(204, 264, 236, 296), moving(), "where it starts")
        along = 75
        advanceTimeByFrame()
        advanceTimeBy(ON_THE_WAY)
        val between = assertNotNull(moving(), "the point on its way")
        assertTrue(between.left > 214 && between.right < 586, "between where it was and where it is: $between")
        advanceTimeBy(COMING_IN)
        assertNear(IntRect(564, 264, 596, 296), moving(), "where it is")
    }

    /** A band is shaded in a tint of the colour the axes are written in, and a line is drawn in its own colour. */
    @Test
    fun a_mark_is_drawn_at_the_values_it_names() = runComposeUiTest {
        val marks = listOf(
            ChartReferenceBand(x1 = 50),
            ChartReferenceLine(x = 25, color = OWN_PURPLE, dash = ChartDash.Solid),
            ChartReferenceLine(y = 75, color = OWN_TEAL, dash = ChartDash.Solid)
        )
        setContent { ColorPage(colors = TOLD_APART) { Bare(marks = marks) } }
        val drawn = plot()
        val tint = TOLD_APART.textSecondary.copy(alpha = 0.12f).compositeOver(COLOR_PAGE)
        assertClose(tint, drawn[600, 300], "the band from the middle on")
        assertClose(tint, drawn[758, 100], "to the plot's end")
        assertClose(COLOR_PAGE, drawn[300, 300], "and not before it")
        assertClose(OWN_PURPLE, drawn[220, 300], "the line up the plot at a quarter")
        assertClose(OWN_TEAL, drawn[300, 160], "the line across it at three quarters")
    }

    /** The legend's sample of a series is its mark alone: no line goes through it. */
    @Test
    fun the_legend_s_sample_is_the_series_mark() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Bare(legend = ChartLegend()) } }
        val sample = assertNotNull(drawnAs(scatterLegend("control")).boundsOf(second), "the mark in its colour")
        assertTrue(abs(sample.width - 32) <= 2 && abs(sample.height - 32) <= 2, "a mark of eight dp: $sample")
    }

    /** The tests' chart with nothing written about it, 200dp by 140dp. */
    @Composable
    private fun Bare(
        series: List<ScatterSeries<*>> = studySeries(),
        xAxis: ChartAxis? = null,
        yAxis: ChartAxis? = null,
        marks: List<ChartMark> = emptyList(),
        legend: ChartLegend? = null,
        tooltip: ChartTooltip? = ChartTooltip(),
        state: ChartState = ChartState()
    ) {
        Study(
            series = series,
            modifier = Modifier.height(140.dp),
            width = 200.dp,
            xAxis = xAxis,
            yAxis = yAxis,
            marks = marks,
            legend = legend,
            tooltip = tooltip,
            state = state
        )
    }

    private fun ComposeUiTest.plot(): PixelMap = drawnAs(SCATTER_PLOT)

    private companion object {
        /** Long enough for a chart to have come in, and for a value to have arrived. */
        const val COMING_IN = 1000L

        /** Partway through the time a value takes to arrive. */
        const val ON_THE_WAY = 150L
    }

    /** [actual] is [expected] to a pixel at each edge: what the soft edge of a round shape leaves. */
    private fun assertNear(
        expected: IntRect,
        actual: IntRect?,
        what: String
    ) {
        val edges = { box: IntRect -> listOf(box.left, box.top, box.right, box.bottom) }
        val near = actual != null && edges(expected).zip(edges(actual)).all { (one, other) -> abs(one - other) <= 1 }
        assertTrue(near, "$what: $actual, not $expected")
    }
}
