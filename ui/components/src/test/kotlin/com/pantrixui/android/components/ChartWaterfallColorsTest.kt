package com.pantrixui.android.components

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.WaterfallSeries
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * What a waterfall draws, looked at in pixels: each bar from where the one before it ended, in the colour of the
 * way it goes, a total on nought in the series' own colour, the lines between the bars, and what is written at them.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartWaterfallColorsTest {
    private val own = TOLD_APART.chart[0]
    private val rising = TOLD_APART.success.color
    private val falling = TOLD_APART.danger.color
    private val line = TOLD_APART.border
    private val ink = TOLD_APART.textSecondary

    /** Steps with [amounts] at the places P0, P1 and so on, where `null` is a total of what came before. */
    private fun steps(
        vararg amounts: Number?,
        connectors: Boolean = true,
        color: Color = Color.Unspecified,
        labels: ChartDataLabels? = null
    ): ChartSeries = WaterfallSeries(
        key = "w",
        name = "w",
        data = amounts.withIndex().toList(),
        x = { "P${it.index}" },
        y = { it.value },
        total = { it.value == null },
        color = color,
        connectors = connectors,
        labels = labels
    )

    /** A chart of the tests' size on an axis from nought to four hundred with no grid, unless [yAxis] is another. */
    @Composable
    private fun Falls(
        series: ChartSeries,
        yAxis: ChartAxis? = AXIS,
        tooltip: ChartTooltip? = null,
        state: ChartState = ChartState(),
        style: ChartStyle? = null,
        colors: ChartColors? = null
    ) {
        Visits(
            series = listOf(series),
            modifier = Modifier.height(TALL),
            width = WIDE,
            yAxis = yAxis,
            legend = null,
            tooltip = tooltip,
            state = state,
            style = style,
            colors = colors
        )
    }

    /**
     * Each bar of a waterfall starts where the one before it ended: a step that adds goes up from there in the
     * colour of what goes up, a step that takes away goes down in the colour of what goes down, and a total stands
     * on nought in the series' own colour, as tall as what the steps before it come to.
     */
    @Test
    fun each_bar_starts_where_the_one_before_it_ended() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Falls(steps(200, -100, null, 300)) } }
        val drawn = plot()
        listOf(own, rising, falling).zipWithNext().forEach { (one, other) ->
            assertFalse(one.isCloseTo(other), "the tests' colours are told apart: $one, $other")
        }
        val expected = listOf(
            Triple(rising, 200, 0),
            Triple(falling, 200, 100),
            Triple(own, 100, 0),
            Triple(rising, 400, 100)
        )
        expected.forEachIndexed { index, (colour, top, bottom) ->
            val bar = assertNotNull(drawn.boundsOf(colour, within = band(index + 1)), "the bar of place $index")
            assertTrue(abs(bar.top - level(top)) <= 1, "place $index up to $top: $bar")
            assertTrue(abs(bar.bottom - level(bottom)) <= 1, "place $index down to $bottom: $bar")
            // And in no other of the three colours.
            listOf(own, rising, falling).filter { it != colour }.forEach { other ->
                assertNull(drawn.boundsOf(other, within = band(index + 1)), "place $index in another colour")
            }
        }
    }

    /**
     * A bar is round at the end it reaches and square where it starts: a step that goes up at its top, and one that
     * goes down at its foot.
     */
    @Test
    fun a_bar_is_round_at_the_end_it_reaches() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Falls(steps(300, -200)) } }
        val drawn = plot()
        val up = assertNotNull(drawn.boundsOf(rising, within = band(1, of = 2)))
        assertClose(COLOR_PAGE, drawn[up.left, up.top], "the top of a bar that goes up, which is round")
        assertClose(rising, drawn[up.left, up.bottom - 1], "its foot, which is square")
        val down = assertNotNull(drawn.boundsOf(falling, within = band(2, of = 2)))
        assertClose(falling, drawn[down.left, down.top], "the top of a bar that goes down, which is square")
        assertClose(COLOR_PAGE, drawn[down.left, down.bottom - 1], "its foot, which is round")
    }

    /**
     * A thin line in the colour of an axis leads from the end of each bar to where the next begins, between the two
     * and no further, at the level the first has reached. A series that asks for none has none, and a chart whose
     * lines have no width draws none.
     */
    @Test
    fun a_line_leads_from_each_bar_to_the_next() = runComposeUiTest {
        var connectors by mutableStateOf(true)
        var style by mutableStateOf<ChartStyle?>(null)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Falls(steps(200, -100, null, 300, connectors = connectors), style = style)
            }
        }
        val drawn = plot()
        val bars = listOf(rising, falling, own, rising).mapIndexed { index, colour ->
            assertNotNull(drawn.boundsOf(colour, within = band(index + 1)))
        }
        assertEquals(bars[0].right..(bars[1].left - 1), drawn.columnsOf(line, level(200)), "the first to the second")
        // At a hundred: from the second bar to the total, and on from the total to the last.
        assertEquals(bars[1].right..(bars[3].left - 1), drawn.columnsOf(line, level(100)), "past the total")
        assertClose(own, drawn[(bars[2].left + bars[2].right) / 2, bars[2].top + 1], "the total itself")
        // A line a dp wide, and nothing over it or under it.
        val gap = (bars[0].right + bars[1].left) / 2
        assertClose(COLOR_PAGE, drawn[gap, level(200) - PIXELS], "over the line")
        assertClose(COLOR_PAGE, drawn[gap, level(200) + PIXELS], "under the line")
        connectors = false
        waitForIdle()
        assertNull(plot().columnsOf(line, level(200)), "a series that asks for no lines")
        connectors = true
        style = ChartStyle(gridWidth = 0.dp)
        waitForIdle()
        // Not a hairline either, which a line of no width is to a canvas: between the bars there is the page alone.
        (-2..2).forEach { off -> assertClose(COLOR_PAGE, plot()[gap, level(200) + off], "no line, $off rows off") }
        // And a line a pixel wide is a line: it is drawn, on one row of pixels.
        style = ChartStyle(gridWidth = 0.25.dp)
        waitForIdle()
        val rows = (-2..2).filter { plot().columnsOf(line, level(200) + it) != null }
        assertEquals(1, rows.size, "a line a pixel wide, on the rows $rows about its level")
    }

    /** Laid out from the right the bars run from the right, and the lines between them with them. */
    @Test
    fun laid_out_from_the_right_the_lines_run_between_the_bars_as_they_stand() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { Falls(steps(200, -100)) }
            }
        }
        val drawn = plot()
        // The first place is at the right: its band is the strip of the place counted first.
        val first = assertNotNull(drawn.boundsOf(rising, within = band(1, of = 2)))
        val second = assertNotNull(drawn.boundsOf(falling, within = band(2, of = 2)))
        assertTrue(second.right < first.left, "the second bar is to the left of the first: $second, $first")
        assertEquals(second.right..(first.left - 1), drawn.columnsOf(line, level(200)))
    }

    /**
     * A total that names its own value stands on nought and is as tall as that value, and the count goes on from
     * it: no line leads to it, and one leads on from it to the step after.
     */
    @Test
    fun a_total_with_a_value_of_its_own_starts_the_count_again() = runComposeUiTest {
        val rows = listOf("A" to 200, "B" to 300, "C" to -100)
        val series = WaterfallSeries("w", "w", rows, x = { it.first }, y = { it.second }, total = { it.first == "B" })
        setContent { ColorPage(colors = TOLD_APART) { Falls(series) } }
        val drawn = plot()
        val total = assertNotNull(drawn.boundsOf(own, within = band(2, of = 3)))
        assertTrue(abs(total.top - level(300)) <= 1 && abs(total.bottom - level(0)) <= 1, "from nought to 300: $total")
        val last = assertNotNull(drawn.boundsOf(falling, within = band(3, of = 3)))
        assertTrue(abs(last.top - level(300)) <= 1 && abs(last.bottom - level(200)) <= 1, "on from 300: $last")
        assertNull(drawn.columnsOf(line, level(200)), "no line leads to the total")
        assertEquals(total.right..(last.left - 1), drawn.columnsOf(line, level(300)), "one leads on from it")
    }

    /**
     * The colours of the two ways a step goes are the chart's own where it is given them, and the totals' colour is
     * the series' own where it names one.
     */
    @Test
    fun a_chart_s_own_colours_for_the_steps_and_a_series_own_for_its_totals() = runComposeUiTest {
        val colors = ChartColors(rising = OWN_TEAL, falling = OWN_PINK)
        setContent {
            ColorPage(colors = TOLD_APART) { Falls(steps(200, -100, null, color = OWN_ORANGE), colors = colors) }
        }
        val drawn = plot()
        assertNotNull(drawn.boundsOf(OWN_TEAL, within = band(1, of = 3)), "a step that adds")
        assertNotNull(drawn.boundsOf(OWN_PINK, within = band(2, of = 3)), "a step that takes away")
        assertNotNull(drawn.boundsOf(OWN_ORANGE, within = band(3, of = 3)), "the total")
        listOf(rising, falling, own).forEach { assertFalse(drawn.shows(it), "none of the theme's: $it") }
    }

    /** A step that is pointed at by itself has a soft ring around it in the colour it is drawn in. */
    @Test
    fun a_step_pointed_at_by_itself_has_a_ring_in_its_own_colour() = runComposeUiTest {
        val state = ChartState()
        setContent {
            ColorPage(colors = TOLD_APART) {
                Falls(steps(300, -200), tooltip = ChartTooltip(shared = false), state = state)
            }
        }
        val bar = assertNotNull(plot().boundsOf(falling, within = band(2, of = 2)))
        state.selection = ChartSelection("P1", series = "w")
        waitForIdle()
        val shade = TOLD_APART.borderHover.copy(alpha = SHADE).compositeOver(COLOR_PAGE)
        val beside = plot()[bar.left - 2, (bar.top + bar.bottom) / 2]
        assertClose(falling.copy(alpha = RING).compositeOver(shade), beside, "the ring around a step that goes down")
    }

    /**
     * What each bar stands for is written at the end it reaches: over a step that goes up and over a total, under a
     * step that goes down. A step that adds has a plus before it, which makes it the wider of two that are written
     * alike.
     */
    @Test
    fun what_a_bar_stands_for_is_written_at_the_end_it_reaches() = runComposeUiTest {
        val labels = ChartDataLabels(format = { "8" })
        setContent { ColorPage(colors = TOLD_APART) { Falls(steps(200, -100, null, labels = labels)) } }
        val drawn = plot()
        val bands = (1..3).map { band(it, of = 3) }
        val added = assertNotNull(drawn.boundsOf(ink, within = bands[0].copy(bottom = level(200))), "over the first")
        assertNull(drawn.boundsOf(ink, within = bands[0].copy(top = level(200))), "and nothing under its top")
        val taken = assertNotNull(drawn.boundsOf(ink, within = bands[1].copy(top = level(100))), "under the second")
        assertNull(drawn.boundsOf(ink, within = bands[1].copy(bottom = level(100))), "and nothing over its foot")
        val total = assertNotNull(drawn.boundsOf(ink, within = bands[2].copy(bottom = level(100))), "over the total")
        assertTrue(added.width > total.width + PIXELS, "a plus before what is added: $added, and the total $total")
        assertTrue(abs(taken.width - total.width) <= 2, "none before what is taken away: $taken, $total")
    }

    /** The axis of a waterfall takes nought in: its first step stands on the plot's foot, however large it is. */
    @Test
    fun the_axis_of_a_waterfall_takes_nought_in() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Falls(steps(900, 50), yAxis = ChartAxis(grid = false)) } }
        val whole = band(1, of = 2)
        val bar = assertNotNull(plot().boundsOf(rising, within = whole))
        assertTrue(abs(bar.bottom - whole.bottom) <= 1, "it stands on the plot's foot: $bar in $whole")
        assertTrue(bar.height > whole.height / 2, "and is most of the plot's height: $bar in $whole")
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

    private companion object {
        /** How many pixels the colour page has to a dp. */
        const val PIXELS = 4

        /** A chart that fits the colour page, which is 240dp wide and, at four pixels to a dp, 192dp tall. */
        val WIDE = 200.dp
        val TALL = 150.dp

        /** The tests' axis: from nought to four hundred, with no lines across the plot. */
        const val AXIS_TOP = 400f
        val AXIS = ChartAxis(min = 0.0, max = 400.0, grid = false)

        /** How much of its colour the ring around a pointed bar and the shade of its band have. */
        const val RING = 0.24f
        const val SHADE = 0.16f
    }
}
