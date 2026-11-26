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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.CandleKind
import com.pantrixui.android.components.chart.cartesian.CandlestickSeries
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartStyle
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
 * What a series of candles draws, looked at in pixels: a body from the opening to the close with a thin wick
 * through its middle, in the colour of the way the place closed, and the line and the two ticks of an OHLC bar.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartCandlestickColorsTest {
    private val own = TOLD_APART.chart[0]
    private val rising = TOLD_APART.success.color
    private val falling = TOLD_APART.danger.color

    /** A row of candles: its opening, its highest, its lowest and its close. */
    private class Day(
        val open: Int,
        val high: Int,
        val low: Int,
        val close: Int
    )

    /** One that closed over its opening, one that closed under it, and one that closed where it opened. */
    private val three = listOf(Day(100, 360, 60, 300), Day(300, 320, 80, 100), Day(200, 240, 160, 200))

    private fun candles(
        days: List<Day> = three,
        kind: CandleKind = CandleKind.Candle,
        color: Color = Color.Unspecified
    ): ChartSeries = CandlestickSeries(
        key = "c",
        name = "c",
        data = days.withIndex().toList(),
        x = { "P${it.index}" },
        open = { it.value.open },
        high = { it.value.high },
        low = { it.value.low },
        close = { it.value.close },
        color = color,
        kind = kind
    )

    /** A chart of the tests' size on an axis from nought to four hundred with no grid. */
    @Composable
    private fun Candles(
        series: ChartSeries,
        style: ChartStyle? = null,
        colors: ChartColors? = null
    ) {
        Visits(
            series = listOf(series),
            modifier = Modifier.height(TALL),
            width = WIDE,
            yAxis = AXIS,
            legend = null,
            tooltip = null,
            style = style,
            colors = colors
        )
    }

    /**
     * A candle is drawn in the colour of the way it closed, and in no other: from its highest down to its lowest,
     * with a body between its opening and its close that is far wider than the wick over it and under it, and the
     * wick in the body's middle.
     */
    @Test
    fun a_candle_is_a_body_with_a_wick_through_its_middle() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Candles(candles()) } }
        val drawn = plot()
        listOf(own, rising, falling).zipWithNext().forEach { (one, other) ->
            assertFalse(one.isCloseTo(other), "the tests' colours are told apart: $one, $other")
        }
        listOf(rising, falling).forEachIndexed { index, colour ->
            val day = three[index]
            val band = band(index + 1, of = 3)
            val all = assertNotNull(drawn.boundsOf(colour, within = band), "the candle of place $index")
            assertTrue(abs(all.top - level(day.high)) <= 1, "place $index up to its highest: $all")
            assertTrue(abs(all.bottom - level(day.low)) <= 1, "place $index down to its lowest: $all")
            listOf(own, rising, falling).filter { it != colour }.forEach { other ->
                assertNull(drawn.boundsOf(other, within = band), "place $index in another colour")
            }
            // The body, between the opening and the close; over it and under it the wick alone, a dp wide.
            val body = drawn.across(colour, band, level((day.open + day.close) / 2))
            val over = drawn.across(colour, band, (level(day.high) + level(maxOf(day.open, day.close))) / 2)
            val under = drawn.across(colour, band, (level(day.low) + level(minOf(day.open, day.close))) / 2)
            assertEquals(body.width, all.width, "the body is the widest of the candle of place $index")
            assertTrue(body.width >= 20 * PIXELS, "a body as wide as a bar: $body")
            listOf(over, under).forEach { wick ->
                assertTrue(abs(wick.width - PIXELS) <= 1, "a wick a dp wide: $wick")
                assertTrue(abs(wick.center.x - body.center.x) <= 1, "in the middle of the body: $wick in $body")
            }
            val top = level(maxOf(day.open, day.close))
            val foot = level(minOf(day.open, day.close))
            assertTrue(drawn.across(colour, band, top + 2).width == body.width, "the body's top at $top")
            assertTrue(drawn.across(colour, band, top - 2).width < body.width, "and the wick alone over it")
            assertTrue(drawn.across(colour, band, foot - 2).width == body.width, "the body's foot at $foot")
            assertTrue(drawn.across(colour, band, foot + 2).width < body.width, "and the wick alone under it")
        }
    }

    /**
     * A candle that closed where it opened is a line across, as thick as its wick, in its series' own colour, with
     * its wick over it and under it; and that colour is the series' `color` where it has one.
     */
    @Test
    fun a_candle_that_closed_where_it_opened_is_a_line_across() = runComposeUiTest {
        var color by mutableStateOf(Color.Unspecified)
        setContent { ColorPage(colors = TOLD_APART) { Candles(candles(color = color)) } }
        val band = band(3, of = 3)
        val all = assertNotNull(plot().boundsOf(own, within = band), "the candle in the series' colour")
        assertTrue(abs(all.top - level(240)) <= 1 && abs(all.bottom - level(160)) <= 1, "its wick: $all")
        val wide = (all.top until all.bottom).filter { row -> plot().across(own, band, row).width == all.width }
        assertEquals(PIXELS, wide.size, "a line across as thick as the wick, a dp: $wide")
        assertTrue(abs(wide.average() - level(200)) <= 1, "at the level it opened and closed at: $wide")
        assertTrue(all.width >= 20 * PIXELS, "as wide as a bar: $all")
        color = OWN_PURPLE
        waitForIdle()
        assertNull(plot().boundsOf(own, within = band), "the theme's colour, once the series has its own")
        assertEquals(all, plot().boundsOf(OWN_PURPLE, within = band))
        // The series' colour is of that candle alone: the two that went a way keep the colours of their ways.
        assertNotNull(plot().boundsOf(rising, within = band(1, of = 3)))
        assertNotNull(plot().boundsOf(falling, within = band(2, of = 3)))
    }

    /** The two ways a candle closes are drawn in the chart's own colours, where it has them. */
    @Test
    fun the_two_ways_are_drawn_in_the_chart_s_own_colours() = runComposeUiTest {
        val colors = ChartColors(rising = OWN_PURPLE, falling = OWN_BROWN)
        setContent { ColorPage(colors = TOLD_APART) { Candles(candles(), colors = colors) } }
        val drawn = plot()
        assertNotNull(drawn.boundsOf(OWN_PURPLE, within = band(1, of = 3)), "what closed higher")
        assertNotNull(drawn.boundsOf(OWN_BROWN, within = band(2, of = 3)), "what closed lower")
        assertFalse(drawn.shows(rising) || drawn.shows(falling), "the theme's two colours")
    }

    /**
     * A wick is as wide as the grid's lines: a pixel wide where they are, and where they have no width there is
     * no wick at all, not a hairline either.
     */
    @Test
    fun a_wick_is_as_thin_as_the_grid_s_lines() = runComposeUiTest {
        var style by mutableStateOf(ChartStyle(gridWidth = 0.25.dp))
        setContent { ColorPage(colors = TOLD_APART) { Candles(candles(), style = style) } }
        val band = band(1, of = 3)
        val over = (level(360) + level(300)) / 2
        assertEquals(1, plot().across(rising, band, over).width, "a wick a pixel wide")
        val level = band(3, of = 3)
        val drawn = plot()
        val line = assertNotNull(drawn.boundsOf(own, within = level), "the candle that closed where it opened")
        val rows = (line.top until line.bottom).count { row -> drawn.across(own, level, row).width == line.width }
        assertEquals(1, rows, "its line across as thin as the wick, a pixel")
        style = ChartStyle(gridWidth = 0.dp)
        waitForIdle()
        val all = assertNotNull(plot().boundsOf(rising, within = band))
        assertTrue(abs(all.top - level(300)) <= 1 && abs(all.bottom - level(100)) <= 1, "the body alone: $all")
        val column = all.center.x
        (level(360)..(level(300) - 3)).forEach { row ->
            assertClose(COLOR_PAGE, plot()[column, row], "over the body, where the wick was, at row $row")
        }
    }

    /**
     * An OHLC bar is a line from the highest to the lowest, two dp wide, with a tick at the opening on the side
     * lines come from and one at the close on the side they go to; laid out from the right, the other way about.
     */
    @Test
    fun an_ohlc_bar_is_a_line_with_a_tick_at_each_side() = runComposeUiTest {
        var direction by mutableStateOf(LayoutDirection.Ltr)
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Candles(candles(listOf(Day(100, 360, 60, 300)), kind = CandleKind.Ohlc))
                }
            }
        }
        val band = band(1, of = 1)
        val all = assertNotNull(plot().boundsOf(rising, within = band), "the bar")
        assertTrue(abs(all.top - level(360)) <= 1 && abs(all.bottom - level(60)) <= 1, "highest to lowest: $all")
        val line = plot().across(rising, band, level(200))
        assertTrue(abs(line.width - 2 * PIXELS) <= 1, "a line two dp wide: $line")
        assertTrue(abs(line.center.x - all.center.x) <= 1, "in the middle of the two ticks: $line in $all")
        val opening = plot().across(rising, band, level(100))
        val close = plot().across(rising, band, level(300))
        assertEquals(all.left to line.right, opening.left to opening.right, "the opening's tick, before the line")
        assertEquals(line.left to all.right, close.left to close.right, "the close's tick, after the line")
        assertTrue(opening.width >= 10 * PIXELS && abs(opening.width - close.width) <= 1, "two ticks alike")
        direction = LayoutDirection.Rtl
        waitForIdle()
        val mirror = band(1, of = 1)
        val turned = assertNotNull(plot().boundsOf(rising, within = mirror))
        val through = plot().across(rising, mirror, level(200))
        val opened = plot().across(rising, mirror, level(100))
        val closed = plot().across(rising, mirror, level(300))
        assertEquals(through.left to turned.right, opened.left to opened.right, "the opening's tick, at the right")
        assertEquals(turned.left to through.right, closed.left to closed.right, "the close's tick, at the left")
    }

    /** An OHLC bar is drawn with the chart's lines: where they have no width, it is not drawn. */
    @Test
    fun an_ohlc_bar_of_lines_with_no_width_is_not_drawn() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                Candles(candles(listOf(Day(100, 360, 60, 300)), kind = CandleKind.Ohlc), ChartStyle(lineWidth = 0.dp))
            }
        }
        assertFalse(plot().shows(rising))
    }

    /** The pixels of [band] in [color] along the row [row]: where they start and end, or an empty stretch. */
    private fun PixelMap.across(
        color: Color,
        band: IntRect,
        row: Int
    ): IntRect = boundsOf(color, within = IntRect(band.left, row, band.right, row + 1)) ?: IntRect(0, row, 0, row)

    private fun ComposeUiTest.plot(): PixelMap = drawnAs(CHART_PLOT)

    /** The band of the place [number] of [of], in the plot's pixels: its strip. */
    private fun ComposeUiTest.band(
        number: Int,
        of: Int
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
    }
}
