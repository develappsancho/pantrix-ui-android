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
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.candlestick.PantrixCandlestickChart
import com.pantrixui.android.components.chart.cartesian.BarSeries
import com.pantrixui.android.components.chart.cartesian.CandlestickSeries
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.PantrixChart
import com.pantrixui.android.components.chart.cartesian.RangeSeries
import com.pantrixui.android.components.chart.common.ChartCurve
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.range.PantrixRangeChart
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
 * What the options of a range, a series of candles and a series of bars draw, looked at in pixels: a band with no
 * lines, with dashes, with marks and with a tint of its own, candles that are hollow or of colours of their own and
 * their sample in the legend, and bars that stand behind the others.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartSeriesLookTest {
    private val first = TOLD_APART.chart[0]
    private val second = TOLD_APART.chart[1]
    private val third = TOLD_APART.chart[2]
    private val tint = first.copy(alpha = TINT).compositeOver(COLOR_PAGE)
    private val rising = TOLD_APART.success.color
    private val falling = TOLD_APART.danger.color

    /** Four places of a band from a hundred to three hundred. */
    private val flat = List(4) { 100 to 300 }

    /** A range drawn as a band through [ends], the lower and the higher value at each place. */
    @Suppress("LongParameterList") // A band and each of its options.
    private fun band(
        ends: List<Pair<Int, Int>> = flat,
        lines: Boolean = true,
        dash: ChartDash = ChartDash.Solid,
        marker: ChartMarker = ChartMarker.None,
        fillAlpha: Float = TINT
    ): ChartSeries = RangeSeries(
        key = "a",
        name = "a",
        data = ends.withIndex().toList(),
        x = { "P${it.index}" },
        low = { it.value.first },
        high = { it.value.second },
        lines = lines,
        dash = dash,
        marker = marker,
        fillAlpha = fillAlpha
    )

    /** Three days: one that closed over its opening, one that closed under it, and one that closed level. */
    private val days = listOf(listOf(100, 360, 60, 300), listOf(300, 320, 80, 100), listOf(200, 240, 160, 200))

    private fun candles(
        hollow: Boolean = false,
        colorOf: ((IndexedValue<List<Int>>) -> Color)? = null
    ): ChartSeries = CandlestickSeries(
        key = "c",
        name = "c",
        data = days.withIndex().toList(),
        x = { "P${it.index}" },
        open = { it.value[0] },
        high = { it.value[1] },
        low = { it.value[2] },
        close = { it.value[3] },
        hollow = hollow,
        colorOf = colorOf
    )

    /** A series of bars of [value] at three places, behind the others where it says so. */
    private fun bars(
        key: String,
        value: Int,
        behind: Boolean = false
    ): ChartSeries = BarSeries(key, key, listOf(0, 1, 2), x = { "P$it" }, y = { value }, behind = behind)

    /** A chart of the tests' size on an axis from nought to four hundred with no grid. */
    @Composable
    private fun Drawn(
        series: List<ChartSeries>,
        legend: ChartLegend? = null,
        tooltip: ChartTooltip? = null,
        state: ChartState = ChartState()
    ) {
        Visits(
            series = series,
            modifier = Modifier.height(TALL),
            width = WIDE,
            yAxis = AXIS,
            legend = legend,
            tooltip = tooltip,
            state = state
        )
    }

    /** A band whose lines are not drawn is its tint alone, up to where its lines would have been and no further. */
    @Test
    fun a_band_with_no_lines_is_its_tint_alone() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Drawn(listOf(band(lines = false))) } }
        val drawn = plot()
        val x = placeX(2, of = 4)
        assertFalse(drawn.shows(first), "nothing in the series' own colour")
        assertClose(tint, drawn[x, level(200)], "the tint between where the lines would be")
        assertClose(tint, drawn[x, level(300) + 2], "up to the middle of the upper one")
        assertClose(COLOR_PAGE, drawn[x, level(300) - 2], "and no further")
        assertClose(tint, drawn[x, level(100) - 2], "down to the middle of the lower one")
        assertClose(COLOR_PAGE, drawn[x, level(100) + 2], "and no further")
    }

    /** A band's tint is as much of its colour as it says, none of it too, and its lines are drawn as they are. */
    @Test
    fun a_band_s_tint_is_as_much_of_its_colour_as_it_says() = runComposeUiTest {
        var alpha by mutableStateOf(0.5f)
        setContent { ColorPage(colors = TOLD_APART) { Drawn(listOf(band(fillAlpha = alpha))) } }
        val x = placeX(2, of = 4)
        assertClose(first.copy(alpha = 0.5f).compositeOver(COLOR_PAGE), plot()[x, level(200)], "half of its colour")
        assertClose(first, plot()[x, level(300)], "the upper line")
        alpha = 0f
        waitForIdle()
        assertClose(COLOR_PAGE, plot()[x, level(200)], "none of it")
        assertClose(first, plot()[x, level(100)], "the lower line all the same")
    }

    /** The two lines of a band are whole, or broken into dashes or dots, as the band says. */
    @Test
    fun a_band_s_lines_are_broken_as_its_dash_says() = runComposeUiTest {
        var dash by mutableStateOf(ChartDash.Solid)
        setContent { ColorPage(colors = TOLD_APART) { Drawn(listOf(band(dash = dash))) } }

        fun along(row: Int): List<Boolean> {
            val drawn = plot()
            return (placeX(1, of = 4) + CLEAR..placeX(4, of = 4) - CLEAR).map { drawn[it, row].isCloseTo(first) }
        }
        listOf(300, 100).forEach { value -> assertTrue(along(level(value)).all { it }, "a whole line at $value") }
        listOf(ChartDash.Dashed, ChartDash.Dotted).forEach { kind ->
            dash = kind
            waitForIdle()
            listOf(300, 100).forEach { value ->
                val line = along(level(value))
                assertTrue(line.any { it } && !line.all { it }, "a $kind line at $value, broken: $line")
            }
        }
    }

    /** A band's mark stands on each of its points, on both of its lines, where the lines are not drawn as well. */
    @Test
    fun a_band_has_its_mark_on_each_point_of_its_two_lines() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) { Drawn(listOf(band(lines = false, marker = ChartMarker.Circle))) }
        }
        val drawn = plot()
        listOf(2, 3).forEach { number ->
            val x = placeX(number, of = 4)
            listOf(100, 300).forEach { value ->
                val around = IntRect(x - MARK, level(value) - MARK, x + MARK, level(value) + MARK)
                val mark = assertNotNull(drawn.boundsOf(first, within = around), "a mark at place $number, $value")
                assertTrue(abs(mark.width - MARK) <= 2 && abs(mark.height - MARK) <= 2, "eight dp across: $mark")
                assertTrue(abs(mark.center.x - x) <= 1 && abs(mark.center.y - level(value)) <= 1, "on it: $mark")
            }
        }
        val between = (placeX(2, of = 4) + placeX(3, of = 4)) / 2
        assertNull(drawn.boundsOf(first, within = IntRect(between - 2, 0, between + 2, level(0))), "none between")
    }

    /** A band of one place with no lines is the line from its lower value to its higher, in its tint. */
    @Test
    fun a_band_of_one_place_with_no_lines_is_a_line_in_its_tint() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Drawn(listOf(band(listOf(100 to 300), lines = false))) } }
        val drawn = plot()
        assertFalse(drawn.shows(first), "nothing in the series' own colour")
        val line = assertNotNull(drawn.boundsOf(tint), "the line, in the tint")
        assertTrue(abs(line.width - LINE) <= 1, "as wide as a line: $line")
        assertTrue(abs(line.top - (level(300) - LINE / 2)) <= 1 && abs(line.bottom - (level(100) + LINE / 2)) <= 1)
    }

    /**
     * Of a hollow series a candle that closed over its opening is the outline of its body, a dp wide as its wick
     * is, with nothing inside it and the wick over it and under it; one that closed under its opening is filled.
     */
    @Test
    fun a_hollow_candle_is_the_outline_of_its_body() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Drawn(listOf(candles(hollow = true))) } }
        val drawn = plot()
        val band = band(1, of = 3)
        val middle = level(200)
        val body = drawn.across(rising, band, middle)
        assertTrue(body.width >= 20 * PIXELS, "a body as wide as a bar: $body")
        assertClose(rising, drawn[body.left + 1, middle], "its left side")
        assertClose(COLOR_PAGE, drawn[body.left + PIXELS + 1, middle], "a dp wide")
        assertClose(COLOR_PAGE, drawn[body.center.x, middle], "nothing inside it, no wick either")
        assertClose(rising, drawn[body.right - 2, middle], "its right side")
        assertEquals(body.width, drawn.across(rising, band, level(300) + 1).width, "its top, a line across")
        assertEquals(body.width, drawn.across(rising, band, level(100) - 2).width, "its foot, a line across")
        assertClose(COLOR_PAGE, drawn[body.center.x, level(300) + PIXELS + 1], "under its top")
        listOf((level(360) + level(300)) / 2, (level(100) + level(60)) / 2).forEach { row ->
            val wick = drawn.across(rising, band, row)
            assertTrue(abs(wick.width - PIXELS) <= 1, "the wick outside it at $row")
            assertTrue(abs(wick.center.x - body.center.x) <= 1, "in the middle of the outline: $wick, $body")
        }
        val filled = drawn.across(falling, band(2, of = 3), middle)
        assertEquals(filled.width, body.width, "the outline as wide as a filled body")
        assertClose(falling, drawn[filled.center.x + 3 * PIXELS, middle], "a falling candle is filled")
    }

    /** A candle of a colour of its own is drawn in that, and the others in the colours of their ways. */
    @Test
    fun a_candle_of_its_own_colour_is_drawn_in_it() = runComposeUiTest {
        val series = candles(colorOf = { if (it.index == 1) third else Color.Unspecified })
        setContent { ColorPage(colors = TOLD_APART) { Drawn(listOf(series)) } }
        val drawn = plot()
        assertNotNull(drawn.boundsOf(rising, within = band(1, of = 3)), "the first in the rising colour")
        assertNotNull(drawn.boundsOf(third, within = band(2, of = 3)), "the second in its own")
        assertNull(drawn.boundsOf(falling), "and none in the falling colour")
    }

    /**
     * In the legend a series of candles is a patch of two halves: the rising colour first, at the left or, laid
     * out from the right, at the right, and the falling one after it. Taken out of the chart, it is faint.
     */
    @Test
    fun the_legend_s_sample_of_candles_is_of_the_two_ways() = runComposeUiTest {
        val state = ChartState()
        var direction by mutableStateOf(LayoutDirection.Ltr)
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Drawn(listOf(candles()), legend = ChartLegend(always = true), state = state)
                }
            }
        }

        fun halves(): Pair<IntRect, IntRect> {
            val sample = drawnAs(chartLegend("c"))
            return assertNotNull(sample.boundsOf(rising)) to assertNotNull(sample.boundsOf(falling))
        }
        val (up, down) = halves()
        assertTrue(up.right <= down.left + 1, "rising, then falling: $up, $down")
        assertTrue(abs(up.width - down.width) <= 1 && up.top == down.top && up.bottom == down.bottom, "$up, $down")
        direction = LayoutDirection.Rtl
        waitForIdle()
        val (right, left) = halves()
        assertTrue(left.right <= right.left + 1, "laid out from the right: $right, $left")
        state.toggle("c")
        waitForIdle()
        val out = drawnAs(chartLegend("c"))
        assertFalse(out.shows(rising) || out.shows(falling), "not in the colours of the ways")
        assertTrue(out.shows(TOLD_APART.textDisabled), "faint")
    }

    /**
     * A series of bars behind the others is as wide as all of them and the gap between, and is drawn under them
     * though it is given last; where it is longer, it shows over them.
     */
    @Test
    fun bars_behind_the_others_are_as_wide_as_all_of_them_and_under_them() = runComposeUiTest {
        val series = listOf(bars("a", 200), bars("b", 100), bars("v", 300, behind = true))
        setContent { ColorPage(colors = TOLD_APART) { Drawn(series) } }
        val drawn = plot()
        val band = band(1, of = 3)
        val a = assertNotNull(drawn.boundsOf(first, within = band))
        val b = assertNotNull(drawn.boundsOf(second, within = band))
        val v = assertNotNull(drawn.boundsOf(third, within = band))
        assertEquals(a.left to b.right, v.left to v.right, "as wide as the two and the gap between them")
        assertTrue(b.left - a.right >= 2, "a gap between the two: $a, $b")
        assertClose(first, drawn[a.center.x, level(50)], "the first over it")
        assertClose(second, drawn[b.center.x, level(50)], "the second over it")
        assertClose(third, drawn[(a.right + b.left) / 2, level(50)], "it in the gap between them")
        assertClose(third, drawn[a.center.x, level(250)], "and over the first, which is shorter")
    }

    /** A series of bars behind the others with none beside it is drawn as a bar by itself would be. */
    @Test
    fun a_series_behind_with_none_beside_it_is_a_bar_by_itself() = runComposeUiTest {
        var behind by mutableStateOf(false)
        setContent { ColorPage(colors = TOLD_APART) { Drawn(listOf(bars("v", 300, behind = behind))) } }
        val alone = plot()
        behind = true
        waitForIdle()
        assertSamePixels(alone, plot(), "the bars, behind none")
    }

    /**
     * Where the series are told apart a pointer on a bar in front of one behind it is on the bar in front, which is
     * drawn over the other; on the one behind alone it is on that.
     */
    @Test
    fun a_pointer_on_a_bar_in_front_of_one_behind_is_on_the_bar_in_front() = runComposeUiTest {
        val state = ChartState()
        val series = listOf(bars("a", 200), bars("b", 100), bars("v", 300, behind = true))
        setContent {
            ColorPage(colors = TOLD_APART) {
                Drawn(series, tooltip = ChartTooltip(shared = false), state = state)
            }
        }
        val drawn = plot()
        val a = assertNotNull(drawn.boundsOf(first, within = band(2, of = 3)))
        val b = assertNotNull(drawn.boundsOf(second, within = band(2, of = 3)))

        fun nearestAt(
            x: Int,
            y: Int
        ): String? {
            onNodeWithTag(CHART_PLOT).performMouseInput { moveTo(Offset(x.toFloat(), y.toFloat())) }
            waitForIdle()
            return state.selection?.series
        }
        assertEquals("a", nearestAt(a.center.x, level(50)))
        assertEquals("b", nearestAt(b.center.x, level(50)))
        assertEquals("v", nearestAt((a.right + b.left) / 2, level(50)))
        assertEquals("v", nearestAt(a.center.x, level(250)))
    }

    /**
     * The short range chart draws what a chart of the one range it stands for draws: with nothing said of how, with
     * its lines smooth, dotted and marked over a tint of its own and its values written, and with no lines.
     */
    @Test
    fun the_short_range_chart_draws_as_its_range_would() = runComposeUiTest {
        val looks = listOf(
            RangeLook(),
            RangeLook(
                curve = ChartCurve.Smooth,
                dash = ChartDash.Dotted,
                marker = ChartMarker.Circle,
                alpha = 0.5f,
                labels = ChartDataLabels()
            ),
            RangeLook(lines = false, color = OWN)
        )
        var look by mutableStateOf(looks.first())
        var short by mutableStateOf(true)
        setContent { ColorPage(colors = TOLD_APART) { Box(Modifier.width(WIDE)) { RangeAs(look, short) } } }
        looks.forEach { one ->
            look = one
            short = true
            waitForIdle()
            val drawn = plot()
            short = false
            waitForIdle()
            assertSamePixels(drawn, plot(), "the short chart and its range, $one")
        }
    }

    /**
     * The short candlestick chart draws what a chart of the one series of candles it stands for draws: with nothing
     * said of how, and hollow with a candle of its own colour.
     */
    @Test
    @Suppress("LongMethod") // The short chart and its candles, drawn and then laid side by side.
    fun the_short_candlestick_chart_draws_as_its_candles_would() = runComposeUiTest {
        val own: (IndexedValue<List<Int>>) -> Color = { if (it.index == 1) OWN else Color.Unspecified }
        var said by mutableStateOf(false)
        var short by mutableStateOf(true)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Box(Modifier.width(WIDE)) {
                    val data = days.withIndex().toList()
                    if (short && !said) {
                        PantrixCandlestickChart(
                            data = data,
                            x = { "P${it.index}" },
                            open = { it.value[0] },
                            high = { it.value[1] },
                            low = { it.value[2] },
                            close = { it.value[3] },
                            name = "c",
                            modifier = Modifier.height(TALL),
                            yAxis = AXIS,
                            tagKey = "visits"
                        )
                    } else if (short) {
                        PantrixCandlestickChart(
                            data = data,
                            x = { "P${it.index}" },
                            open = { it.value[0] },
                            high = { it.value[1] },
                            low = { it.value[2] },
                            close = { it.value[3] },
                            name = "c",
                            modifier = Modifier.height(TALL),
                            hollow = true,
                            colorOf = own,
                            yAxis = AXIS,
                            tagKey = "visits"
                        )
                    } else {
                        PantrixChart(
                            series = listOf(
                                CandlestickSeries(
                                    key = "candles",
                                    name = "c",
                                    data = data,
                                    x = { "P${it.index}" },
                                    open = { it.value[0] },
                                    high = { it.value[1] },
                                    low = { it.value[2] },
                                    close = { it.value[3] },
                                    hollow = said,
                                    colorOf = own.takeIf { said }
                                )
                            ),
                            modifier = Modifier.height(TALL),
                            yAxis = AXIS,
                            tagKey = "visits"
                        )
                    }
                }
            }
        }
        listOf(false, true).forEach { saying ->
            said = saying
            short = true
            waitForIdle()
            val drawn = plot()
            short = false
            waitForIdle()
            assertSamePixels(drawn, plot(), "the short chart and its candles, hollow and coloured: $saying")
        }
    }

    /** How a range is drawn, where it is said: null leaves an option to the default of the call it is given to. */
    private data class RangeLook(
        val curve: ChartCurve? = null,
        val lines: Boolean? = null,
        val dash: ChartDash? = null,
        val marker: ChartMarker? = null,
        val alpha: Float? = null,
        val color: Color? = null,
        val labels: ChartDataLabels? = null
    )

    /**
     * A range that goes up and down as the short range chart draws it where it is [short], and as a chart of it
     * otherwise.
     */
    @Composable
    @Suppress("CyclomaticComplexMethod") // One branch for each kind of range a chart draws.
    private fun RangeAs(
        look: RangeLook,
        short: Boolean
    ) {
        val data = listOf(100 to 300, 150 to 250, 100 to 300, 150 to 250).withIndex().toList()
        if (short && look == RangeLook()) {
            PantrixRangeChart(
                data = data,
                x = { "P${it.index}" },
                low = { it.value.first },
                high = { it.value.second },
                name = "a",
                modifier = Modifier.height(TALL),
                yAxis = AXIS,
                tagKey = "visits"
            )
        } else if (short) {
            PantrixRangeChart(
                data = data,
                x = { "P${it.index}" },
                low = { it.value.first },
                high = { it.value.second },
                name = "a",
                modifier = Modifier.height(TALL),
                curve = look.curve ?: ChartCurve.Linear,
                lines = look.lines ?: true,
                dash = look.dash ?: ChartDash.Solid,
                marker = look.marker ?: ChartMarker.None,
                fillAlpha = look.alpha ?: TINT,
                color = look.color ?: Color.Unspecified,
                labels = look.labels,
                yAxis = AXIS,
                tagKey = "visits"
            )
        } else {
            val range = if (look == RangeLook()) {
                RangeSeries("range", "a", data, { "P${it.index}" }, { it.value.first }, { it.value.second })
            } else {
                RangeSeries(
                    key = "range",
                    name = "a",
                    data = data,
                    x = { "P${it.index}" },
                    low = { it.value.first },
                    high = { it.value.second },
                    color = look.color ?: Color.Unspecified,
                    curve = look.curve ?: ChartCurve.Linear,
                    lines = look.lines ?: true,
                    dash = look.dash ?: ChartDash.Solid,
                    marker = look.marker ?: ChartMarker.None,
                    fillAlpha = look.alpha ?: TINT,
                    labels = look.labels
                )
            }
            PantrixChart(series = listOf(range), modifier = Modifier.height(TALL), yAxis = AXIS, tagKey = "visits")
        }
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

        /** A colour of the tests' own, told apart from the theme's. */
        val OWN = Color(0xFFAA3366)

        /** How much of its colour a band's tint has where it says nothing. */
        const val TINT = 0.16f

        /** A line two dp wide, and a mark eight dp across, in pixels. */
        const val LINE = 8
        const val MARK = 32

        /** Clear of a line, measured from its middle: more than half its width and the soft edge. */
        const val CLEAR = 12
    }
}
