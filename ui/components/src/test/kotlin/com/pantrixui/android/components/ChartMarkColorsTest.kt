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
import com.pantrixui.android.components.chart.area.PantrixAreaChart
import com.pantrixui.android.components.chart.bar.PantrixBarChart
import com.pantrixui.android.components.chart.cartesian.BarSeries
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartMark
import com.pantrixui.android.components.chart.cartesian.ChartMarkLabelPosition
import com.pantrixui.android.components.chart.cartesian.ChartReferenceBand
import com.pantrixui.android.components.chart.cartesian.ChartReferenceLine
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.ChartValue
import com.pantrixui.android.components.chart.cartesian.ChartYAxis
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartDataLabelPosition
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.line.PantrixLineChart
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
 * What a chart draws besides its series, looked at in pixels: a line at a value and at a place, a band between two,
 * what is read by a second axis of values, and the values that are written at their marks.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every mark a chart draws besides its series, in pixels.
class ChartMarkColorsTest {
    private val first = TOLD_APART.chart[0]
    private val second = TOLD_APART.chart[1]

    /** What the axes are written in, and with them a mark that names no colour and a value at its mark. */
    private val ink = TOLD_APART.textSecondary

    /** A series of bars with [values] at four places. */
    private fun bars(
        key: String,
        values: List<Number?>,
        stack: String? = null,
        axis: ChartYAxis = ChartYAxis.First,
        labels: ChartDataLabels? = null,
        color: Color = Color.Unspecified
    ): ChartSeries = BarSeries(
        key = key,
        name = key,
        data = values.withIndex().toList(),
        x = { "P${it.index}" },
        y = { it.value },
        color = color,
        stack = stack,
        axis = axis,
        labels = labels
    )

    /** A line through [values] at the same four places. */
    private fun line(
        key: String,
        values: List<Number?>,
        labels: ChartDataLabels? = null
    ): ChartSeries {
        val rows = values.withIndex().toList()
        return LineSeries(key, key, rows, { "P${it.index}" }, { it.value }, labels = labels)
    }

    /** A chart of the tests' size, with no legend and no tooltip, on an axis from nought to four hundred. */
    @Composable
    private fun Marked(
        series: List<ChartSeries>,
        marks: List<ChartMark> = emptyList(),
        xAxis: ChartAxis? = ChartAxis(),
        yAxis: ChartAxis? = BARE,
        secondYAxis: ChartAxis? = ChartAxis(),
        style: ChartStyle? = null,
        colors: ChartColors? = null
    ) {
        Visits(
            series = series,
            modifier = Modifier.height(TALL),
            width = WIDE,
            xAxis = xAxis,
            yAxis = yAxis,
            secondYAxis = secondYAxis,
            marks = marks,
            legend = null,
            tooltip = null,
            style = style,
            colors = colors
        )
    }

    /**
     * A line at a value is drawn across the plot from edge to edge at that value's level, half as wide as a series'
     * line, over the series it crosses.
     */
    @Test
    fun a_line_at_a_value_is_drawn_across_the_plot_over_the_series() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                val target = ChartReferenceLine(y = 100, color = OWN_PURPLE, dash = ChartDash.Solid)
                Marked(listOf(bars("a", listOf(200, 200, 200, 200))), marks = listOf(target))
            }
        }
        val drawn = plot()
        val line = assertNotNull(drawn.boundsOf(OWN_PURPLE))
        assertTrue(abs(line.left - band(1).left) <= 1 && abs(line.right - band(4).right) <= 1, "$line across the plot")
        assertEquals(PIXELS, line.height, "a dp wide, half of a series' two")
        assertTrue(abs((line.top + line.bottom) / 2 - level(0.25f)) <= 1, "$line at a quarter, ${level(0.25f)}")
        // The bars of 200 go up past it: the line is over them, and the bar shows on either side of it.
        val x = (band(2).left + band(2).right) / 2
        assertClose(OWN_PURPLE, drawn[x, line.top + 1], "the line over the bar")
        assertClose(first, drawn[x, line.top - 2 * PIXELS], "the bar over the line")
        assertClose(first, drawn[x, line.bottom + 2 * PIXELS], "the bar under the line")
    }

    /** A line at a place is drawn up the plot where the place stands, from the plot's top to its foot. */
    @Test
    fun a_line_at_a_place_is_drawn_up_the_plot() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                val launch = ChartReferenceLine(x = "P2", color = OWN_PURPLE, dash = ChartDash.Solid)
                val unknown = ChartReferenceLine(x = "P9", color = OWN_PINK, dash = ChartDash.Solid)
                Marked(listOf(bars("a", listOf(100, 100, 100, 100))), marks = listOf(launch, unknown))
            }
        }
        val drawn = plot()
        val line = assertNotNull(drawn.boundsOf(OWN_PURPLE))
        assertEquals(PIXELS, line.width)
        assertTrue(abs(line.left + line.right - band(3).left - band(3).right) <= 2, "$line in the middle of ${band(3)}")
        assertTrue(abs(line.top - band(3).top) <= 1 && abs(line.bottom - band(3).bottom) <= 1, "$line up ${band(3)}")
        assertFalse(drawn.shows(OWN_PINK), "a place the chart does not have has no line")
    }

    /**
     * A reference line is as wide as the style's line for a mark, and none at nought: a line of a quarter of a dp is
     * one pixel here.
     */
    @Test
    fun a_reference_line_is_as_wide_as_the_style_s_line_for_a_mark() = runComposeUiTest {
        var style by mutableStateOf<ChartStyle?>(ChartStyle(markLineWidth = 3.dp))
        setContent {
            ColorPage(colors = TOLD_APART) {
                val target = ChartReferenceLine(y = 300, color = OWN_PURPLE, dash = ChartDash.Solid)
                Marked(listOf(bars("a", listOf(100, 100, 100, 100))), marks = listOf(target), style = style)
            }
        }

        fun wide(): Int = assertNotNull(plot().boundsOf(OWN_PURPLE)).height
        assertEquals(3 * PIXELS, wide(), "three dp")
        style = ChartStyle(markLineWidth = 0.25.dp)
        waitForIdle()
        assertEquals(1, wide())
        style = ChartStyle(markLineWidth = 0.dp)
        waitForIdle()
        assertFalse(plot().shows(OWN_PURPLE), "none")
    }

    /** A line in dashes is drawn in less than a whole one, and one in dots in less again. */
    @Test
    fun a_reference_line_is_whole_or_in_dashes_or_in_dots() = runComposeUiTest {
        var dash by mutableStateOf(ChartDash.Solid)
        setContent {
            ColorPage(colors = TOLD_APART) {
                val target = ChartReferenceLine(y = 300, color = OWN_PURPLE, dash = dash)
                Marked(listOf(bars("a", listOf(100, 100, 100, 100))), marks = listOf(target))
            }
        }
        val counts = ChartDash.entries.associateWith { kind ->
            dash = kind
            waitForIdle()
            plot().countOf(OWN_PURPLE)
        }
        val whole = counts.getValue(ChartDash.Solid)
        assertTrue(counts.getValue(ChartDash.Dashed) in whole / 3..whole * 3 / 4, "dashes of a whole line: $counts")
        assertTrue(counts.getValue(ChartDash.Dotted) in 1 until counts.getValue(ChartDash.Dashed), "$counts")
    }

    /**
     * A mark that names no colour is drawn in what the axes are written in, and its words in the same: over the
     * end of a line across the plot, at the side lines end.
     */
    @Test
    fun a_mark_and_its_words_are_in_what_the_axes_are_written_in() = runComposeUiTest {
        var marks by mutableStateOf(emptyList<ChartMark>())
        setContent {
            ColorPage(colors = TOLD_APART) {
                Marked(listOf(bars("a", listOf(100, 100, 100, 100))), marks = marks, xAxis = null, yAxis = UNWRITTEN)
            }
        }
        assertFalse(plot().shows(ink), "nothing is written")
        marks = listOf(ChartReferenceLine(y = 200, dash = ChartDash.Solid))
        waitForIdle()
        val bare = plot()
        val line = assertNotNull(bare.boundsOf(ink), "a line in the axes' colour")
        assertEquals(PIXELS, line.height)
        marks = listOf(ChartReferenceLine(y = 200, label = "Target", dash = ChartDash.Solid))
        waitForIdle()
        val written = plot()
        assertTrue(written.countOf(ink) > bare.countOf(ink) + A_WORD, "its words in the same colour")
        // Over the line, ending half a gap before the plot's end.
        val words = assertNotNull(written.boundsOf(ink, within = IntRect(0, 0, written.width, line.top - 1)))
        val end = band(4).right
        assertTrue(end - words.right in 3 * PIXELS..6 * PIXELS, "$words ends before the plot's end, $end")
        assertTrue(words.left > (band(1).left + end) / 2, "and stands at the end: $words")
        // A label given another colour is still written in the axes': the line's colour is the line's.
        marks = listOf(ChartReferenceLine(y = 200, label = "Target", color = OWN_PURPLE, dash = ChartDash.Solid))
        waitForIdle()
        val own = plot()
        assertEquals(PIXELS, assertNotNull(own.boundsOf(OWN_PURPLE)).height, "the line alone is in its own colour")
        assertTrue(own.countOf(ink) > A_WORD, "and the words in the axes'")
    }

    /**
     * A band between two values is a tint of its colour across the plot between their levels, behind the series:
     * a bar that stands in it is drawn over it.
     */
    @Test
    fun a_band_between_two_values_is_a_tint_behind_the_series() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                val usual = ChartReferenceBand(y1 = 100, y2 = 300, color = OWN_PURPLE)
                Marked(listOf(bars("a", listOf(200, 200, 200, 200))), marks = listOf(usual), yAxis = UNGRIDDED)
            }
        }
        val drawn = plot()
        val tint = OWN_PURPLE.copy(alpha = BAND).compositeOver(COLOR_PAGE)
        val band = assertNotNull(drawn.boundsOf(tint))
        assertTrue(abs(band.left - band(1).left) <= 1 && abs(band.right - band(4).right) <= 1, "$band across the plot")
        assertTrue(abs(band.top - level(0.75f)) <= 1 && abs(band.bottom - level(0.25f)) <= 1, "$band from 100 to 300")
        // A bar of 200 stands in the band up to its middle: there it is the bar, and over it the band.
        val x = (band(2).left + band(2).right) / 2
        assertClose(first, drawn[x, level(0.4f)], "the bar over the band")
        assertClose(tint, drawn[x, level(0.6f)], "the band over the bar's end")
        assertFalse(drawn.shows(OWN_PURPLE), "a band has no line about it")
    }

    /** A band is drawn in as much of its colour as the style says. */
    @Test
    fun a_band_s_tint_is_the_style_s() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                val usual = ChartReferenceBand(y1 = 100, y2 = 300, color = OWN_PURPLE)
                Marked(
                    listOf(bars("a", listOf(50, 50, 50, 50))),
                    marks = listOf(usual),
                    yAxis = UNGRIDDED,
                    style = ChartStyle(markBandAlpha = 0.4f)
                )
            }
        }
        assertNotNull(plot().boundsOf(OWN_PURPLE.copy(alpha = 0.4f).compositeOver(COLOR_PAGE)), "a band of four tenths")
    }

    /**
     * A band between two places goes up the whole plot: in a chart with bars from the start of the first place's
     * band to the end of the last's, and in a chart of lines from half the way to the point before the first to
     * half the way to the point after the last.
     */
    @Test
    fun a_band_between_two_places_takes_in_both() = runComposeUiTest {
        var series by mutableStateOf(listOf(bars("a", listOf(100, 100, 100, 100))))
        setContent {
            ColorPage(colors = TOLD_APART) {
                val sale = ChartReferenceBand(x1 = "P1", x2 = "P2", color = OWN_PURPLE)
                Marked(series, marks = listOf(sale), yAxis = UNGRIDDED)
            }
        }
        val tint = OWN_PURPLE.copy(alpha = BAND).compositeOver(COLOR_PAGE)
        val wide = assertNotNull(plot().boundsOf(tint))
        assertTrue(abs(wide.left - band(2).left) <= 1 && abs(wide.right - band(3).right) <= 1, "$wide over two bands")
        // To the plot's top, and down to the line under the plot, which is drawn before it.
        assertTrue(abs(wide.top - band(2).top) <= 1 && band(2).bottom - wide.bottom in 0..PIXELS, "$wide up the plot")
        series = listOf(line("a", listOf(100, 100, 100, 100)))
        waitForIdle()
        val narrow = assertNotNull(plot().boundsOf(tint))
        val first = (band(2).left + band(2).right) / 2
        val last = (band(3).left + band(3).right) / 2
        val (from, to) = first - (last - first) / 2 to last + (last - first) / 2
        assertTrue(abs(narrow.left - from) <= 1 && abs(narrow.right - to) <= 1, "$narrow from $from to $to")
    }

    /** A mark at a value past the series' own makes its axis go as far: the line is in the plot, the bars under it. */
    @Test
    fun an_axis_goes_as_far_as_a_mark_at_a_value() = runComposeUiTest {
        var marks by mutableStateOf(emptyList<ChartMark>())
        setContent {
            ColorPage(colors = TOLD_APART) {
                Marked(listOf(bars("a", listOf(100, 100, 100, 100))), marks = marks, yAxis = ChartAxis())
            }
        }

        fun tall(): Float = assertNotNull(plot().boundsOf(first, within = band(1))).height.toFloat() / band(1).height
        assertTrue(abs(tall() - 1f) < 0.02f, "by themselves the bars of a hundred fill the plot: ${tall()}")
        marks = listOf(ChartReferenceLine(y = 400, color = OWN_PURPLE, dash = ChartDash.Solid))
        waitForIdle()
        assertTrue(abs(tall() - 0.25f) < 0.02f, "under a line at four hundred they are a quarter of it: ${tall()}")
        val line = assertNotNull(plot().boundsOf(OWN_PURPLE))
        assertTrue(abs((line.top + line.bottom) / 2 - band(1).top) <= 1, "and the line is at the plot's top: $line")
        // A band's ends are taken in the same way, and a mark at a place takes in nothing.
        marks = listOf(ChartReferenceBand(y1 = 150, y2 = 200), ChartReferenceLine(x = "P1"))
        waitForIdle()
        assertTrue(abs(tall() - 0.5f) < 0.02f, "under a band that ends at two hundred, half: ${tall()}")
    }

    /**
     * A series that is read by the second axis stands by that axis' scale: its bar is as long as its value is of
     * its own axis, beside the bar of a series of the first.
     */
    @Test
    fun a_series_on_the_second_axis_stands_by_its_own_scale() = runComposeUiTest {
        var axis by mutableStateOf<ChartAxis?>(ChartAxis(min = 0.0, max = 100.0))
        setContent {
            ColorPage(colors = TOLD_APART) {
                val counts = bars("a", listOf(400, 400, 400, 400), stack = "s")
                val shares = bars("b", listOf(50, 50, 50, 50), stack = "s", axis = ChartYAxis.Second)
                Marked(listOf(counts, shares), secondYAxis = axis)
            }
        }

        fun pair(): Pair<IntRect, IntRect> = plot().let { drawn ->
            val one = assertNotNull(drawn.boundsOf(first, within = band(1)))
            one to assertNotNull(drawn.boundsOf(second, within = band(1)))
        }
        val (count, share) = pair()
        assertTrue(abs(count.height - band(1).height) <= 2, "400 of 400 is the plot's height: $count")
        assertTrue(abs(share.height * 2 - band(1).height) <= 4, "50 of 100 is half of it: $share")
        // Of one stack by name, they are read by two axes: side by side, each on nought.
        assertTrue(share.left > count.right && abs(share.bottom - count.bottom) <= 1, "$count beside $share")
        // An axis that is not drawn sets its series out all the same, by its own values and the first's lines: two
        // steps, by 25 to fifty, and fifty of fifty is the plot's height.
        axis = null
        waitForIdle()
        assertTrue(abs(pair().second.height - band(1).height) <= 2, "all of it without the axis: ${pair().second}")
    }

    /**
     * The second axis' values are written at the plot's far side: where lines end, and in a language read from the
     * right at the left. An axis that is not drawn, or writes nothing, writes none there.
     */
    @Test
    fun the_second_axis_is_written_at_the_far_side() = runComposeUiTest {
        var axis by mutableStateOf<ChartAxis?>(ChartAxis())
        var direction by mutableStateOf(LayoutDirection.Ltr)
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    val shares = bars("b", listOf(50, 50, 50, 50), axis = ChartYAxis.Second)
                    Marked(listOf(bars("a", listOf(400, 400, 400, 400)), shares), secondYAxis = axis)
                }
            }
        }

        /** What is written past the last place's band: after it, or from the right before it. */
        fun past(): IntRect? = plot().let { drawn ->
            val last = band(4)
            val beyond = if (direction == LayoutDirection.Ltr) last.right + 1..drawn.width else 0..last.left - 1
            drawn.boundsOf(ink, within = IntRect(beyond.first, 0, beyond.last, drawn.height))
        }
        assertNotNull(past(), "its values after the plot")
        axis = ChartAxis(labels = false)
        waitForIdle()
        assertNull(past(), "an axis that writes nothing")
        axis = null
        waitForIdle()
        assertNull(past(), "an axis that is not drawn")
        direction = LayoutDirection.Rtl
        axis = ChartAxis()
        waitForIdle()
        assertNotNull(past(), "from the right, its values before the plot")
        axis = null
        waitForIdle()
        assertNull(past(), "and none where it is not drawn")
    }

    /**
     * The second axis has a line along the plot's far side where it asks for one. One grid serves both axes of
     * values: the first has it unless it says otherwise, and the second where it asks for it, or where it is the
     * only one of the two that is drawn.
     */
    @Test
    fun the_second_axis_has_a_line_and_the_grid_where_it_asks() = runComposeUiTest {
        var first by mutableStateOf<ChartAxis?>(BARE)
        var second by mutableStateOf<ChartAxis?>(ChartAxis(labels = false))
        setContent {
            ColorPage(colors = TOLD_APART) {
                val shares = bars("b", listOf(50, 50, 50, 50), axis = ChartYAxis.Second)
                val series = listOf(bars("a", listOf(100, 100, 100, 100)), shares)
                Marked(series, xAxis = null, yAxis = first, secondYAxis = second)
            }
        }

        /** Whether the grid is drawn, and whether a line along an axis is. */
        fun lines(
            ofFirst: ChartAxis?,
            ofSecond: ChartAxis?
        ): Pair<Boolean, Boolean> {
            first = ofFirst
            second = ofSecond
            waitForIdle()
            return plot().run { shows(TOLD_APART.divider) to shows(TOLD_APART.border) }
        }
        val quiet = ChartAxis(labels = false)
        assertEquals(true to false, lines(BARE, quiet), "the first axis' grid, and no line")
        assertEquals(true to true, lines(BARE, ChartAxis(labels = false, line = true)), "the second axis' line")
        val line = assertNotNull(plot().boundsOf(TOLD_APART.border))
        assertTrue(abs(line.left + line.right - 2 * band(4).right) <= 2, "at the plot's far side: $line")
        assertTrue(abs(line.top - band(4).top) <= 1 && abs(line.bottom - band(4).bottom) <= 1, "up the plot: $line")
        assertEquals(false to false, lines(UNGRIDDED, quiet), "neither axis asks for the grid")
        assertEquals(true to false, lines(UNGRIDDED, ChartAxis(labels = false, grid = true)), "the second asks for it")
        assertEquals(true to false, lines(null, quiet), "the second is the only one drawn")
        assertEquals(false to false, lines(null, ChartAxis(labels = false, grid = false)), "and says it has none")
        assertEquals(false to false, lines(null, null), "neither is drawn")
    }

    /**
     * The value of a bar is written over its end, half a gap from it and about its middle, and under the end of a
     * bar that goes down. A bar at the very top of the plot has room over it for its value.
     */
    @Test
    fun a_bar_s_value_is_written_at_its_end() = runComposeUiTest {
        var labels by mutableStateOf<ChartDataLabels?>(ChartDataLabels())
        setContent {
            ColorPage(colors = TOLD_APART) {
                val series = bars("a", listOf(200, 400, -200, -300), labels = labels)
                Marked(listOf(series), xAxis = null, yAxis = ChartAxis(labels = false, min = -400.0, max = 400.0))
            }
        }
        val drawn = plot()
        (1..4).forEach { place ->
            val column = IntRect(band(place).left, 0, band(place).right, drawn.height)
            val bar = assertNotNull(drawn.boundsOf(first, within = column))
            val words = assertNotNull(drawn.boundsOf(ink, within = column), "the value of the bar $place")
            val away = if (place <= 2) bar.top - words.bottom else words.top - bar.bottom
            assertTrue(away in PIXELS..9 * PIXELS, "the bar $place: $words is $away from $bar")
            assertTrue(abs(words.left + words.right - bar.left - bar.right) <= 3 * PIXELS, "about its middle: $words")
        }
        labels = null
        waitForIdle()
        assertFalse(plot().shows(ink), "a series with no labels writes none")
    }

    /**
     * The values of a stack are written inside its bars, in white on a dark bar and in black on a light one; a bar
     * too short to hold its value has none.
     */
    @Test
    fun the_values_of_a_stack_are_written_inside_its_bars() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                val dark = bars("a", listOf(200, 200, 8, 200), "s", labels = ChartDataLabels(), color = DARK)
                val light = bars("b", listOf(200, 200, 200, 200), "s", labels = ChartDataLabels(), color = LIGHT)
                Marked(listOf(dark, light), xAxis = null, yAxis = ChartAxis(labels = false, min = 0.0, max = 400.0))
            }
        }
        val drawn = plot()

        fun inside(
            bar: Color,
            words: Color,
            place: Int
        ): IntRect? = drawn.boundsOf(words, within = assertNotNull(drawn.boundsOf(bar, within = band(place))))
        val onDark = assertNotNull(inside(DARK, Color.White, place = 1), "white on the dark bar")
        val onLight = assertNotNull(inside(LIGHT, Color.Black, place = 1), "black on the light bar")
        assertNull(inside(DARK, Color.Black, place = 1))
        assertNull(inside(LIGHT, Color.White, place = 1))
        // Each about the middle of its own bar: the dark one from nought to 200, the light one from 200 to 400.
        assertTrue(abs((onDark.top + onDark.bottom) / 2 - level(0.25f)) <= 2 * PIXELS, "$onDark in the lower bar")
        assertTrue(abs((onLight.top + onLight.bottom) / 2 - level(0.75f)) <= 2 * PIXELS, "$onLight in the upper bar")
        assertNull(inside(DARK, Color.White, place = 3), "a bar of eight in four hundred holds no words")
        assertFalse(drawn.shows(ink), "and nothing is written outside the bars")
    }

    /**
     * The value of a line's point is written over the point, clear of its mark. A label that would stand on one
     * written before it goes under its point, and one that has no room there either is left out.
     */
    @Test
    fun a_line_s_values_are_written_over_its_points_where_they_have_room() = runComposeUiTest {
        var labelled by mutableStateOf(1)
        setContent {
            ColorPage(colors = TOLD_APART) {
                val lines = listOf("a", "b", "c").mapIndexed { place, key ->
                    line(key, listOf(200, 200, 200, 200), labels = ChartDataLabels().takeIf { place < labelled })
                }
                Marked(lines, xAxis = null, yAxis = UNWRITTEN)
            }
        }
        val middle = level(0.5f)

        fun written(): Pair<Int, IntRect?> = plot().let { it.countOf(ink) to it.boundsOf(ink) }
        val (one, over) = written()
        assertNotNull(over, "the values of the first line")
        assertTrue(middle - over.bottom in PIXELS..12 * PIXELS, "over the points, which are at $middle: $over")
        labelled = 2
        waitForIdle()
        val (two, about) = written()
        assertNotNull(about)
        assertTrue(two > one + A_WORD, "the second line's values are written as well: $two, the first's $one")
        // Clear of the point's mark, eight dp under it, and a line of writing tall.
        assertTrue(about.top < middle && about.bottom - middle in 9 * PIXELS..26 * PIXELS, "under them: $about")
        labelled = 3
        waitForIdle()
        assertEquals(two, written().first, "the third line's have no room over the points nor under them")
    }

    /**
     * A value whose label has no room outside its bar's end, where the name of its place stands, is written inside
     * that end, in the colour that reads on the bar.
     */
    @Test
    fun a_value_with_no_room_outside_its_bar_is_written_inside_its_end() = runComposeUiTest {
        var labels by mutableStateOf<ChartDataLabels?>(null)
        setContent {
            ColorPage(colors = TOLD_APART) {
                val series = bars("a", listOf(-400, -400, -400, -400), labels = labels, color = DARK)
                Marked(listOf(series), yAxis = ChartAxis(labels = false, min = -400.0, max = 400.0))
            }
        }
        val names = plot().countOf(ink)
        labels = ChartDataLabels()
        waitForIdle()
        val drawn = plot()
        assertEquals(names, drawn.countOf(ink), "nothing is written on the places' names")
        val bar = assertNotNull(drawn.boundsOf(DARK, within = band(2)))
        val words = assertNotNull(drawn.boundsOf(Color.White, within = bar), "the value inside the bar")
        assertTrue(bar.bottom - words.bottom in PIXELS..9 * PIXELS, "at the end it goes down to: $words in $bar")
    }

    /**
     * A label stands half the style's gap from the end of its bar, and over a line's point by that and half of the
     * point's mark: a wider gap and a larger mark move it as far.
     */
    @Test
    fun a_label_stands_off_its_mark_by_the_style_s_measures() = runComposeUiTest {
        var style by mutableStateOf<ChartStyle?>(null)
        var asBars by mutableStateOf(true)
        setContent {
            ColorPage(colors = TOLD_APART) {
                val values = listOf(200, 200, 200, 200)
                val labels = ChartDataLabels()
                val series = if (asBars) bars("a", values, labels = labels) else line("a", values, labels)
                Marked(listOf(series), xAxis = null, yAxis = UNWRITTEN, style = style)
            }
        }

        /** How far the words are over what they are written at: the bar's end, or the point. */
        fun away(with: ChartStyle?): Int {
            style = with
            waitForIdle()
            val drawn = plot()
            val column = IntRect(band(2).left, 0, band(2).right, drawn.height)
            val mark = if (asBars) assertNotNull(drawn.boundsOf(first, within = column)).top else level(0.5f)
            return mark - assertNotNull(drawn.boundsOf(ink, within = column.copy(bottom = mark))).bottom
        }
        // Half of eight dp more of gap is four dp further from the bar's end.
        val overBar = away(null)
        assertTrue(abs(away(ChartStyle(labelGap = 16.dp)) - overBar - 4 * PIXELS) <= 1, "$overBar, then ${away(style)}")
        asBars = false
        val overPoint = away(null)
        // Over a point the same four dp, and half of sixteen dp more of mark is eight dp further.
        assertTrue(abs(away(ChartStyle(labelGap = 16.dp)) - overPoint - 4 * PIXELS) <= 1, "$overPoint, ${away(style)}")
        val larger = away(ChartStyle(markerSize = 24.dp))
        assertTrue(abs(larger - overPoint - 8 * PIXELS) <= 1, "over a point $overPoint, over a larger mark $larger")
        // And a point's label is further from it than a bar's from its end, by half of the point's mark: four dp.
        assertTrue(abs(overPoint - overBar - 4 * PIXELS) <= 1, "over a point $overPoint, over a bar $overBar")
    }

    /** A value of nought has no bar and has its label all the same, over nought as a value that goes up has. */
    @Test
    fun a_value_of_nought_is_written_over_nought() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                val series = bars("a", listOf(0, 0.5, 200, -200), labels = ChartDataLabels())
                Marked(listOf(series), xAxis = null, yAxis = ChartAxis(labels = false, min = -400.0, max = 400.0))
            }
        }
        val drawn = plot()
        val nought = level(0.5f)
        (1..2).forEach { place ->
            val column = IntRect(band(place).left, 0, band(place).right, drawn.height)
            val words = assertNotNull(drawn.boundsOf(ink, within = column), "the value at the place $place")
            assertTrue(nought - words.bottom in PIXELS..9 * PIXELS, "over nought, which is at $nought: $words")
        }
    }

    /**
     * A label keeps off what is written in the chart before it. Where the words of a mark stand over a bar's end,
     * the bar's value is written inside that end, half a gap from it; and where a value beside the axis stands
     * over a line's first point, the point's value is written under the point.
     */
    @Test
    fun a_label_keeps_off_the_words_of_a_mark_and_of_the_axis() = runComposeUiTest {
        var asBars by mutableStateOf(true)
        setContent {
            ColorPage(colors = TOLD_APART) {
                if (asBars) {
                    // The words of the line at 320 are over its end, where the last bar's value would be.
                    val series = bars("a", listOf(100, 100, 100, 300), labels = ChartDataLabels(), color = DARK)
                    val target = ChartReferenceLine(y = 320, label = "Target")
                    Marked(listOf(series), marks = listOf(target), xAxis = null, yAxis = UNWRITTEN)
                } else {
                    // The axis writes 200 beside the plot's start, where the label of a first point at 190 would be.
                    Marked(listOf(line("a", listOf(190, 190, 190, 190), ChartDataLabels())), xAxis = null)
                }
            }
        }
        val bars = plot()
        val last = assertNotNull(bars.boundsOf(DARK, within = band(4)))
        val inside = assertNotNull(bars.boundsOf(Color.White, within = last), "the last bar's value inside it")
        assertTrue(inside.top - last.top in PIXELS..9 * PIXELS, "half a gap under the bar's end: $inside in $last")
        val other = assertNotNull(bars.boundsOf(DARK, within = band(1)))
        assertNull(bars.boundsOf(Color.White, within = other), "a bar with room over its end has its value there")
        asBars = false
        waitForIdle()
        val lines = plot()
        val point = level(190f / 400f)
        // Just inside the plot's start, clear of what the axis writes.
        val start = IntRect(band(1).left + PIXELS, 0, band(1).left + 6 * PIXELS, lines.height)
        assertNull(lines.boundsOf(ink, within = start.copy(bottom = point - 2 * PIXELS)), "nothing over the point")
        assertNotNull(lines.boundsOf(ink, within = start.copy(top = point + 2 * PIXELS)), "its value under it")
        val second = IntRect(band(2).left, 0, band(2).right, point - 2 * PIXELS)
        assertNotNull(lines.boundsOf(ink, within = second), "and the next point's over it")
    }

    /**
     * The values a second axis writes at the plot's far side are kept off as the first axis' are: the label of a
     * line's last point, which would stand on one of them, is written under the point.
     */
    @Test
    fun a_label_keeps_off_what_the_second_axis_writes() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                val rows = listOf("P0", "P1", "P2", "P3")
                // A second axis from 45 to 55 beside the first's three lines: it writes 50 at the level of 200.
                val shares = LineSeries("b", "b", rows, { it }, { 50 }, axis = ChartYAxis.Second)
                Marked(listOf(line("a", listOf(190, 190, 190, 190), ChartDataLabels()), shares), xAxis = null)
            }
        }
        val drawn = plot()
        val point = level(190f / 400f)
        // Just inside the plot's end, clear of what the second axis writes.
        val end = IntRect(band(4).right - 6 * PIXELS, 0, band(4).right - PIXELS, drawn.height)
        assertNull(drawn.boundsOf(ink, within = end.copy(bottom = point - 2 * PIXELS)), "nothing over the last point")
        assertNotNull(drawn.boundsOf(ink, within = end.copy(top = point + 2 * PIXELS)), "its value under it")
        assertNotNull(drawn.boundsOf(ink, within = IntRect(band(4).right + PIXELS, 0, drawn.width, drawn.height)))
    }

    /**
     * A label at the chart's edge is moved in to stay in the chart: the first and the last point of a line have
     * theirs whole, though half of each would reach past what a mark on the point does.
     */
    @Test
    fun a_label_at_the_chart_s_edge_is_moved_in() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                val wide = ChartDataLabels(format = { "a value" })
                Marked(listOf(line("a", listOf(200, 200, 200, 200), wide)), xAxis = null, yAxis = UNWRITTEN)
            }
        }
        val drawn = plot()
        val over = level(0.5f) - PIXELS
        val atTheStart = assertNotNull(drawn.boundsOf(ink, within = IntRect(0, 0, band(1).right, over)))
        val atTheEnd = assertNotNull(drawn.boundsOf(ink, within = IntRect(band(4).left, 0, drawn.width, over)))
        // Wider than twice what a mark reaches, ten dp, which is all the room past the first and the last point.
        assertTrue(atTheStart.width > 22 * PIXELS && atTheEnd.width > 22 * PIXELS, "$atTheStart, $atTheEnd")
        assertTrue(atTheStart.left in 0..3 * PIXELS, "the first begins with the chart: $atTheStart")
        assertTrue(drawn.width - atTheEnd.right in 0..3 * PIXELS, "the last ends with it: $atTheEnd in ${drawn.width}")
    }

    /**
     * A bar holds its value inside its end where it is as long as a line of writing with half a gap over it and
     * under it, and a shorter bar does not: with no room outside it either, its value is not written.
     */
    @Test
    fun a_bar_holds_its_value_where_it_is_long_enough() = runComposeUiTest {
        var least by mutableStateOf(-400.0)
        setContent {
            ColorPage(colors = TOLD_APART) {
                // Bars down to the axis' foot: under their ends stand the names of the places. A short value: a bar
                // holds no value that is wider than it is.
                val series = bars("a", List(4) { least }, labels = ChartDataLabels(format = { "v" }), color = DARK)
                Marked(listOf(series), yAxis = ChartAxis(labels = false, min = least, max = 400.0))
            }
        }
        // The room over the plot is a line of writing and the style's gap: it tells how tall a line is.
        val line = band(1).top - 8 * PIXELS
        val plot = band(1).height

        /** Whether a bar [long] pixels long has its value inside it. */
        fun holds(long: Int): Boolean {
            least = -400.0 * long / (plot - long)
            waitForIdle()
            val drawn = plot()
            val bar = assertNotNull(drawn.boundsOf(DARK, within = band(2)))
            check(abs(bar.height - long) <= 2) { "a bar of $long is ${bar.height}" }
            return drawn.boundsOf(Color.White, within = bar) != null
        }
        val enough = line + 8 * PIXELS
        assertTrue(holds(enough + 6), "a bar six pixels longer than a line and a gap, ${enough + 6}")
        assertFalse(holds(enough - 6), "and one six pixels shorter, ${enough - 6}")
    }

    /** A chart of two hundred places writes the values that have room, and one of more writes none. */
    @Test
    fun a_chart_of_more_than_two_hundred_places_writes_no_values() = runComposeUiTest {
        var count by mutableStateOf(200)
        setContent {
            ColorPage(colors = TOLD_APART) {
                val rows = List(count) { it }
                val series = LineSeries("a", "a", rows, { it }, { 200 }, labels = ChartDataLabels())
                Marked(listOf(series), xAxis = null, yAxis = UNWRITTEN)
            }
        }
        assertTrue(plot().shows(ink), "two hundred places")
        count = 201
        waitForIdle()
        assertFalse(plot().shows(ink), "two hundred and one")
    }

    /**
     * The short charts hand their marks and their labels on to the chart they are: a line chart, an area chart
     * and a bar chart each draw the line they are given and write their values.
     */
    @Test
    @Suppress("LongMethod") // Each of the short charts, with its marks and its values.
    fun the_short_charts_draw_their_marks_and_write_their_values() = runComposeUiTest {
        var kind by mutableStateOf(0)
        var labels by mutableStateOf<ChartDataLabels?>(ChartDataLabels())
        val rows = listOf("P0" to 200, "P1" to 200, "P2" to 200, "P3" to 200)
        val values = listOf(ChartValue<Pair<String, Int>>("a", "A") { it.second })
        setContent {
            ColorPage(colors = TOLD_APART) {
                Box(Modifier.width(WIDE)) {
                    val tall = Modifier.height(TALL)
                    val marks = listOf(ChartReferenceLine(y = 300, color = OWN_PURPLE, dash = ChartDash.Solid))
                    val x: (Pair<String, Int>) -> Any = { it.first }
                    val bare = UNWRITTEN
                    if (kind == 0) {
                        PantrixLineChart(
                            data = rows,
                            x = x,
                            values = values,
                            modifier = tall,
                            labels = labels,
                            yAxis = bare,
                            marks = marks,
                            tagKey = "visits"
                        )
                    }
                    if (kind == 1) {
                        PantrixAreaChart(
                            data = rows,
                            x = x,
                            values = values,
                            modifier = tall,
                            labels = labels,
                            yAxis = bare,
                            marks = marks,
                            tagKey = "visits"
                        )
                    }
                    if (kind == 2) {
                        PantrixBarChart(
                            data = rows,
                            x = x,
                            values = values,
                            modifier = tall,
                            labels = labels,
                            yAxis = bare,
                            marks = marks,
                            tagKey = "visits"
                        )
                    }
                }
            }
        }
        (0..2).forEach { chart ->
            kind = chart
            labels = ChartDataLabels()
            waitForIdle()
            assertTrue(plot().shows(OWN_PURPLE), "the chart $chart draws its mark")
            // The names of the places are written under each of them: its values add to what is written.
            val written = plot().countOf(ink)
            labels = null
            waitForIdle()
            assertTrue(written > plot().countOf(ink) + A_WORD, "the chart $chart writes its values")
        }
    }

    /**
     * A style whose grid has no width draws no line of the frame, not a hair of one; and an axis that ends at
     * nought has no line at nought, which is its end.
     */
    @Test
    fun a_frame_with_no_width_and_an_axis_that_ends_at_nought_draw_no_line() = runComposeUiTest {
        var style by mutableStateOf<ChartStyle?>(null)
        var axis by mutableStateOf(BARE)
        setContent {
            ColorPage(colors = TOLD_APART) {
                val values = if (axis == BARE) listOf(100, 100, 100, 100) else listOf(-100, -100, -100, -100)
                Marked(listOf(bars("a", values)), xAxis = null, yAxis = axis, style = style)
            }
        }
        assertTrue(plot().shows(TOLD_APART.divider), "the grid, a dp wide")
        style = ChartStyle(gridWidth = 0.dp)
        waitForIdle()
        // At the level of two hundred, beside the first bar, there is the page alone.
        val bare = plot()
        val beside = (band(1).left + PIXELS..band(1).left + 3 * PIXELS)
        val about = (level(0.5f) - 3..level(0.5f) + 3)
        assertTrue(beside.all { x -> about.all { y -> bare[x, y].isCloseTo(COLOR_PAGE) } }, "no hair of a grid line")
        // From four hundred under nought up to nought: the bars hang from the plot's top, where no line is drawn.
        style = null
        axis = ChartAxis(labels = false, min = -400.0, max = 0.0, grid = false)
        waitForIdle()
        assertFalse(plot().shows(TOLD_APART.border), "no line at nought, where the axis ends")
    }

    /**
     * The words of a mark are written on a plate of the tooltip's colour, most of it, over the series: on a bar they
     * read on the plate, which reaches a little past them at their two sides.
     */
    @Test
    fun a_mark_s_words_stand_on_a_plate() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                val target = ChartReferenceLine(y = 200, label = "Target", color = OWN_PURPLE, dash = ChartDash.Solid)
                Marked(
                    listOf(bars("a", listOf(400, 400, 400, 400), color = DARK)),
                    marks = listOf(target),
                    xAxis = null,
                    yAxis = UNWRITTEN,
                    style = ChartStyle(barBandShare = 1f, barMaxWidth = 200.dp),
                    colors = ChartColors(tooltipContainer = OWN_PINK)
                )
            }
        }
        val drawn = plot()
        val words = assertNotNull(drawn.boundsOf(ink), "the words in the axes' colour, on the bars")
        val plate = OWN_PINK.copy(alpha = PLATE).compositeOver(DARK)
        val middle = (words.top + words.bottom) / 2
        assertClose(plate, drawn[words.left - PIXELS, middle], "the plate at the words' start")
        assertClose(plate, drawn[words.right + PIXELS, middle], "and at their end")
        assertClose(DARK, drawn[words.left - 5 * PIXELS, middle], "no further than a little past them")
    }

    /**
     * A mark's words stand along it where its label's position says: along a line across the plot and along a band
     * at its start, half-way or at its end, as lines go; along a line up the plot at its foot, half-way or at its
     * top. A line's words stand at its end unless it says otherwise, a band's at its start.
     */
    @Test
    fun a_mark_s_words_stand_where_its_position_says() = runComposeUiTest {
        var mark by mutableStateOf<ChartMark>(ChartReferenceLine(y = 200, label = "Aim", color = OWN_PURPLE))
        setContent {
            ColorPage(colors = TOLD_APART) {
                Marked(listOf(bars("a", listOf(10, 10, 10, 10))), marks = listOf(mark), xAxis = null, yAxis = UNWRITTEN)
            }
        }

        fun words(given: ChartMark): IntRect {
            mark = given
            waitForIdle()
            return assertNotNull(plot().boundsOf(ink, within = IntRect(0, 0, band(4).right, band(1).bottom - 4)))
        }
        val (start, end) = band(1).left to band(4).right
        val middle = (start + end) / 2
        val across = ChartMarkLabelPosition.entries.map {
            words(ChartReferenceLine(y = 200, label = "Aim", color = OWN_PURPLE, labelPosition = it))
        }
        assertTrue(across[0].left - start in 3 * PIXELS..6 * PIXELS, "at the start: ${across[0]}")
        assertTrue(abs(across[1].left + across[1].right - 2 * middle) <= 2 * PIXELS, "half-way: ${across[1]}")
        assertTrue(end - across[2].right in 3 * PIXELS..6 * PIXELS, "at the end: ${across[2]}")
        assertEquals(across[2], words(ChartReferenceLine(y = 200, label = "Aim", color = OWN_PURPLE)), "at its end")
        val (top, foot) = band(1).top to band(1).bottom
        val up = ChartMarkLabelPosition.entries.map {
            words(ChartReferenceLine(x = "P1", label = "Aim", color = OWN_PURPLE, labelPosition = it))
        }
        // A box of words reaches past the letters over them and under them.
        assertTrue(foot - up[0].bottom in 3 * PIXELS..8 * PIXELS, "at the foot: ${up[0]}")
        assertTrue(abs(up[1].top + up[1].bottom - top - foot) <= 2 * PIXELS, "half-way up: ${up[1]}")
        assertTrue(up[2].top - top in 3 * PIXELS..8 * PIXELS, "at the top: ${up[2]}")
        assertEquals(up[2], words(ChartReferenceLine(x = "P1", label = "Aim", color = OWN_PURPLE)), "at its top")
        val band = ChartMarkLabelPosition.entries.map { position ->
            words(ChartReferenceBand(y1 = 100, y2 = 300, label = "Aim", color = OWN_PURPLE, labelPosition = position))
        }
        assertTrue(band.all { it.top - level(0.75f) in 3 * PIXELS..8 * PIXELS }, "inside the band at its top: $band")
        assertTrue(band[0].left - start in 3 * PIXELS..6 * PIXELS, "at the start: ${band[0]}")
        assertTrue(abs(band[1].left + band[1].right - 2 * middle) <= 2 * PIXELS, "half-way: ${band[1]}")
        assertTrue(end - band[2].right in 3 * PIXELS..6 * PIXELS, "at the end: ${band[2]}")
        val plain = ChartReferenceBand(y1 = 100, y2 = 300, label = "Aim", color = OWN_PURPLE)
        assertEquals(band[0], words(plain), "a band's at its start")
    }

    /**
     * A mark stands behind the series or in front of them as it says: a line behind a bar is the bar's colour where
     * the bar is and the line's beside it, and a band in front of a bar tints the bar.
     */
    @Test
    fun a_mark_stands_behind_the_series_or_in_front_as_it_says() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                val behind = ChartReferenceLine(y = 100, color = OWN_PURPLE, dash = ChartDash.Solid, inFront = false)
                val over = ChartReferenceBand(y1 = 250, y2 = 350, color = OWN_TEAL, inFront = true)
                Marked(listOf(bars("a", listOf(300, 300, 300, 300))), marks = listOf(behind, over), yAxis = UNGRIDDED)
            }
        }
        val drawn = plot()
        val line = assertNotNull(drawn.boundsOf(OWN_PURPLE), "the line beside the bars")
        val x = (band(2).left + band(2).right) / 2
        assertClose(first, drawn[x, line.top], "the bar over the line")
        assertClose(OWN_PURPLE, drawn[band(2).left + PIXELS, line.top], "the line beside the bar")
        val tinted = OWN_TEAL.copy(alpha = BAND).compositeOver(first)
        assertClose(tinted, drawn[x, level(0.7f)], "the band over the bar")
        assertClose(OWN_TEAL.copy(alpha = BAND).compositeOver(COLOR_PAGE), drawn[x, level(0.8f)], "and over the page")
    }

    /**
     * A bar's value is written where its labels' position says: past its end, inside it at its end, in its middle
     * or inside it at its start. A bar of a stack has no outside: its value is written inside its end instead.
     */
    @Test
    fun a_bar_s_value_is_written_where_its_position_says() = runComposeUiTest {
        var position by mutableStateOf(ChartDataLabelPosition.Auto)
        var stack by mutableStateOf<String?>(null)
        setContent {
            ColorPage(colors = TOLD_APART) {
                val labels = ChartDataLabels(format = { "8" }, position = position)
                val series = bars("a", listOf(300, 300, 300, 300), stack = stack, labels = labels, color = DARK)
                Marked(listOf(series), xAxis = null, yAxis = UNWRITTEN)
            }
        }

        val column = { IntRect(band(2).left, 0, band(2).right, band(2).bottom) }

        fun written(given: ChartDataLabelPosition): Pair<IntRect?, IntRect?> {
            position = given
            waitForIdle()
            val drawn = plot()
            val bar = assertNotNull(drawn.boundsOf(DARK, within = column()))
            return drawn.boundsOf(ink, within = column()) to drawn.boundsOf(Color.White, within = bar)
        }
        val bar = assertNotNull(plot().boundsOf(DARK, within = column()))
        val (outside, none) = written(ChartDataLabelPosition.Outside)
        assertNull(none)
        assertTrue(bar.top - assertNotNull(outside).bottom in PIXELS..9 * PIXELS, "past the end: $outside")
        assertEquals(outside to null, written(ChartDataLabelPosition.Auto), "by itself, past the end where it has room")
        val atEnd = assertNotNull(written(ChartDataLabelPosition.InsideEnd).second)
        assertTrue(atEnd.top - bar.top in PIXELS..9 * PIXELS, "inside the end: $atEnd")
        val center = assertNotNull(written(ChartDataLabelPosition.Center).second)
        assertTrue(abs(center.top + center.bottom - bar.top - bar.bottom) <= 4 * PIXELS, "in the middle: $center")
        val atStart = assertNotNull(written(ChartDataLabelPosition.InsideStart).second)
        assertTrue(bar.bottom - atStart.bottom in PIXELS..9 * PIXELS, "inside the start: $atStart")
        stack = "s"
        assertEquals(null to atEnd, written(ChartDataLabelPosition.Outside), "a stack's bar inside its end")
        assertEquals(null to center, written(ChartDataLabelPosition.Auto), "and by itself in the middle")
    }

    /**
     * A bar that goes down from nought starts at its top and ends at its foot: its value is written inside it at
     * its top where its position is its start, and at its foot where it is its end.
     */
    @Test
    fun a_bar_going_down_starts_at_its_top() = runComposeUiTest {
        var position by mutableStateOf(ChartDataLabelPosition.InsideStart)
        setContent {
            ColorPage(colors = TOLD_APART) {
                val labels = ChartDataLabels(format = { "8" }, position = position)
                val series = bars("a", List(4) { -300 }, labels = labels, color = DARK)
                Marked(listOf(series), xAxis = null, yAxis = ChartAxis(labels = false, min = -400.0, max = 0.0))
            }
        }

        fun inside(): Pair<IntRect, IntRect> {
            val drawn = plot()
            val bar = assertNotNull(drawn.boundsOf(DARK, within = band(2)))
            return bar to assertNotNull(drawn.boundsOf(Color.White, within = bar), "the value inside the bar")
        }
        val (bar, atStart) = inside()
        assertTrue(atStart.top - bar.top in PIXELS..9 * PIXELS, "inside the top: $atStart in $bar")
        position = ChartDataLabelPosition.InsideEnd
        waitForIdle()
        val atEnd = inside().second
        assertTrue(bar.bottom - atEnd.bottom in PIXELS..9 * PIXELS, "inside the foot: $atEnd in $bar")
    }

    /**
     * Names that have no room side by side are drawn turned under the plot: in the colour the axes are written in,
     * reaching further down than a line of writing does, and to the left of the place each ends under.
     */
    @Test
    fun turned_names_are_drawn_under_the_plot() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                val rows = List(4) { "A long name $it" }
                val series = BarSeries("a", "a", rows, { it }, { 100 }, color = DARK)
                Marked(listOf(series), yAxis = UNWRITTEN)
            }
        }
        val drawn = plot()
        val names = assertNotNull(drawn.boundsOf(ink), "no names drawn")
        assertTrue(names.top >= band(1).bottom, "under the plot: $names")
        // Turned, thirteen letters reach down further than a line, some four dp, does.
        assertTrue(names.height > 12 * PIXELS, "turned, they reach down: $names")
        assertTrue(names.right <= band(4).right, "each ends under its place: $names")
    }

    /** A value wider than its bar is not written inside it: in the colour that reads on the bar, it would not read. */
    @Test
    fun a_value_wider_than_its_bar_is_not_written_inside_it() = runComposeUiTest {
        var position by mutableStateOf(ChartDataLabelPosition.InsideEnd)
        setContent {
            ColorPage(colors = TOLD_APART) {
                val labels = ChartDataLabels(format = { "a value wider than a bar" }, position = position)
                Marked(listOf(bars("a", listOf(300, 300, 300, 300), labels = labels, color = DARK)), yAxis = UNWRITTEN)
            }
        }
        ChartDataLabelPosition.entries.filter { it != ChartDataLabelPosition.Auto }.forEach { given ->
            position = given
            waitForIdle()
            assertFalse(plot().shows(Color.White), "nothing inside the bars at $given")
        }
    }

    /**
     * What a stack comes to is written past its end where one of its series asks for it: over the stack where it
     * comes to nought or more, and under it where it comes to less. A stack that comes to nought, a value over it
     * and one under, has it over its top; and one that comes to less than one over nought.
     */
    @Test
    fun a_stack_s_total_is_written_past_its_end() = runComposeUiTest {
        var total by mutableStateOf(true)
        setContent {
            ColorPage(colors = TOLD_APART) {
                val asking = ChartDataLabels(format = { "8" }, position = ChartDataLabelPosition.Center, total = total)
                val values = ChartDataLabels(format = { "8" })
                val a = bars("a", listOf(100, -100, 100, 0.25), stack = "s", labels = values, color = DARK)
                val b = bars("b", listOf(100, -100, -100, 0.25), stack = "s", labels = asking, color = DARK)
                Marked(listOf(a, b), xAxis = null, yAxis = ChartAxis(labels = false, min = -400.0, max = 400.0))
            }
        }
        val drawn = plot()
        (1..3).forEach { place ->
            val column = IntRect(band(place).left, 0, band(place).right, band(place).bottom)
            val stack = assertNotNull(drawn.boundsOf(DARK, within = column))
            val words = assertNotNull(drawn.boundsOf(ink, within = column), "the total at the place $place")
            val away = if (place == 2) words.top - stack.bottom else stack.top - words.bottom
            assertTrue(away in PIXELS..9 * PIXELS, "past the end of $stack: $words")
        }
        // Half a value, over nought: its bar is less than a pixel, and its total stands over the level of nought.
        val nought = level(0.5f)
        val half = assertNotNull(drawn.boundsOf(ink, within = IntRect(band(4).left, 0, band(4).right, band(4).bottom)))
        assertTrue(nought - half.bottom in PIXELS..9 * PIXELS, "over nought, at $nought: $half")
        total = false
        waitForIdle()
        assertFalse(plot().shows(ink), "no total where no series asks for it")
    }

    /**
     * A value whose label a line crosses is written on a plate of what it stands on, which covers the line there:
     * past a bar's end, a plate of the tooltip's colour over the page.
     */
    @Test
    fun a_label_a_line_crosses_is_written_on_a_plate() = runComposeUiTest {
        var marks by mutableStateOf(emptyList<ChartMark>())
        setContent {
            ColorPage(colors = TOLD_APART) {
                Marked(
                    listOf(bars("a", listOf(200, 200, 200, 200), labels = ChartDataLabels(format = { "value" }))),
                    marks = marks,
                    xAxis = null,
                    yAxis = UNWRITTEN,
                    colors = ChartColors(tooltipContainer = OWN_PINK)
                )
            }
        }
        val words = assertNotNull(plot().boundsOf(ink, within = band(2)), "the value over its bar")
        val plate = OWN_PINK.copy(alpha = PLATE).compositeOver(COLOR_PAGE)
        assertFalse(plot().shows(plate), "no plate where no line crosses a label")
        val through = (words.top + words.bottom) / 2
        // A line at the level of the words' middle.
        val value = 400.0 * (band(1).bottom - through) / band(1).height
        marks = listOf(ChartReferenceLine(y = value, color = OWN_PURPLE, dash = ChartDash.Solid))
        waitForIdle()
        val drawn = plot()
        val line = assertNotNull(drawn.boundsOf(OWN_PURPLE))
        assertTrue(abs(line.top - through) <= PIXELS, "$line through $words")
        assertEquals(words, drawn.boundsOf(ink, within = band(2)), "the value where it was")
        val covered = OWN_PINK.copy(alpha = PLATE).compositeOver(OWN_PURPLE)
        assertClose(covered, drawn[words.left - PIXELS, line.top], "on a plate that covers most of the line")
        assertClose(OWN_PURPLE, drawn[words.left - 5 * PIXELS, line.top], "and the line past the plate")
    }

    private fun ComposeUiTest.plot(): PixelMap = drawnAs(CHART_PLOT)

    /** The band of the place [number] of four, in the plot's pixels: its strip. */
    private fun ComposeUiTest.band(number: Int): IntRect {
        val plot = boundsOf(CHART_PLOT)
        val strip = boundsOf(chartPlace(number))
        return IntRect(
            left = ((strip.left - plot.left).value * PIXELS).roundToInt(),
            top = ((strip.top - plot.top).value * PIXELS).roundToInt(),
            right = ((strip.right - plot.left).value * PIXELS).roundToInt(),
            bottom = ((strip.bottom - plot.top).value * PIXELS).roundToInt()
        )
    }

    /** The level that is [share] of the way up the plot, in the plot's pixels. */
    private fun ComposeUiTest.level(share: Float): Int = band(1).let { (it.bottom - it.height * share).roundToInt() }

    private companion object {
        /** How many pixels the colour page has to a dp. */
        const val PIXELS = 4

        /** A chart that fits the colour page, which is 240dp wide and, at four pixels to a dp, 192dp tall. */
        val WIDE = 200.dp
        val TALL = 150.dp

        /** An axis from nought to four hundred: with its lines, without them, and with nothing written. */
        val BARE = ChartAxis(min = 0.0, max = 400.0)
        val UNGRIDDED = ChartAxis(min = 0.0, max = 400.0, grid = false)
        val UNWRITTEN = ChartAxis(labels = false, min = 0.0, max = 400.0, grid = false)

        /** How much of its colour a band has. */
        const val BAND = 0.12f

        /** How much of its colour the plate under a mark's words has. */
        const val PLATE = 0.8f

        /** Fewer pixels than a short word is written in. */
        const val A_WORD = 100

        /** A bar that white reads on, and one that black reads on. */
        val DARK = Color(0xFF102A43)
        val LIGHT = Color(0xFFFFE08A)
    }
}
