package com.pantrixui.android.components

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.CandlestickSeries
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.ChartYAxis
import com.pantrixui.android.components.chart.cartesian.Extent
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.cartesian.PlotGeometry
import com.pantrixui.android.components.chart.cartesian.PlotMetrics
import com.pantrixui.android.components.chart.cartesian.PlotWords
import com.pantrixui.android.components.chart.cartesian.RangeSeries
import com.pantrixui.android.components.chart.cartesian.SeriesRun
import com.pantrixui.android.components.chart.cartesian.ValueScale
import com.pantrixui.android.components.chart.cartesian.cartesianModel
import com.pantrixui.android.components.chart.cartesian.extentOf
import com.pantrixui.android.components.chart.cartesian.plotGeometry
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartZoom
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * A chart looked at closer whose axes of values are made for the places in view: which places those are, what
 * their values reach, and how the plot and the navigator are drawn by them.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartZoomFitTest {
    private val colour = TOLD_APART.chart[0]

    private fun runs(vararg series: ChartSeries): List<SeriesRun> = cartesianModel(series.toList()).runs

    /** A zoom fits its axes to the values in view where it says so, and is told apart from one that does not. */
    @Test
    fun a_zoom_says_whether_it_fits_its_axes() {
        assertFalse(ChartZoom().fitValues, "the axes hold still unless the zoom says")
        assertEquals(ChartZoom(fitValues = true), ChartZoom(fitValues = true))
        assertEquals(ChartZoom(fitValues = true).hashCode(), ChartZoom(fitValues = true).hashCode())
        assertNotEquals(ChartZoom(), ChartZoom(fitValues = true))
        assertNotEquals(ChartZoom(), ChartZoom(navigator = true))
        assertNotEquals(ChartZoom(), ChartZoom(buttons = false))
        assertNotEquals<Any>(ChartZoom(), "ChartZoom")
        assertEquals(
            "ChartZoom(closest=4.0, buttons=false, navigator=true, fitValues=true)".replace("4.0", "${4f}"),
            ChartZoom(closest = 4f, buttons = false, navigator = true, fitValues = true).toString()
        )
    }

    /**
     * What the values at some of the places reach: of a line, of the two ends of a range and of the wicks of
     * candles, there and nowhere else, with what else is drawn against the axis.
     */
    @Test
    fun the_extent_of_some_places_is_of_their_values_alone() {
        val line = LineSeries("l", "l", listOf(0, 900, 500, 520, 510), { "P$it" }, { it })
        val values = runs(line)
        assertEquals(Extent(0.0, 900.0), extentOf(values))
        assertEquals(Extent(500.0, 520.0), extentOf(values, within = 2..4))
        assertEquals(Extent(500.0, 600.0), extentOf(values, also = listOf(600.0), within = 2..4))
        assertEquals(Extent(900.0, 900.0), extentOf(values, within = 1..1))
        val ends = listOf(100 to 300, 10 to 20, 400 to 800)
        val range = RangeSeries(
            key = "r",
            name = "r",
            data = ends.withIndex().toList(),
            x = { "P${it.index}" },
            low = { it.value.first },
            high = { it.value.second }
        )
        assertEquals(Extent(10.0, 20.0), extentOf(runs(range), within = 1..1), "the range's two ends at one place")
        assertEquals(Extent(10.0, 800.0), extentOf(runs(range), within = 1..2))
        val days = listOf(listOf(10, 90, 5, 50), listOf(50, 60, 40, 45), listOf(45, 300, 1, 200))
        val candles = CandlestickSeries(
            key = "c",
            name = "c",
            data = days.withIndex().toList(),
            x = { "P${it.index}" },
            open = { it.value[0] },
            high = { it.value[1] },
            low = { it.value[2] },
            close = { it.value[3] }
        )
        assertEquals(Extent(40.0, 60.0), extentOf(runs(candles), within = 1..1), "the wick of one candle")
        assertEquals(Extent(1.0, 300.0), extentOf(runs(candles), within = 1..2))
        assertEquals(null, extentOf(values, within = 7..9), "places it has no values at")
    }

    /**
     * The places in the plot: those whose band reaches into it, if only in part, where the places have bands, and
     * those that stand in it otherwise; laid out from the right, the same places.
     */
    @Test
    fun the_places_in_the_plot_are_those_that_reach_into_it() {
        // Four bands of four hundred pixels in all of 1600, from 480 before the plot's start: the second's band
        // is all in it, the third's from 320 on.
        val banded = geometry(listOf("A", "B", "C", "D"), banded = true, window = 0.3f..0.55f)
        assertEquals(1..2, banded.inPlot)
        assertEquals(1..1, banded.seen, "the third's middle is past the plot's end")
        assertEquals(1..2, geometry(listOf("A", "B", "C", "D"), true, 0.3f..0.55f, rtl = true).inPlot)
        // Five points of 800 pixels, from 200 before the plot's start: the second, the third and the fourth.
        val points = geometry(listOf("A", "B", "C", "D", "E"), banded = false, window = 0.25f..0.75f)
        assertEquals(1..3, points.inPlot)
        assertEquals(points.seen, points.inPlot)
        // Laid out from 440 before: the third band, from 360 on, reaches forty pixels into the plot, its middle 160
        // past its end.
        assertEquals(1..2, geometry(listOf("A", "B", "C", "D"), banded = true, window = 0.275f..0.525f).inPlot)
        // A part so narrow that no band's middle is in it still has the band it is in.
        val narrow = geometry(listOf("A", "B", "C"), banded = true, window = 0.1f..0.12f)
        assertTrue(narrow.seen.isEmpty(), "no middle in view: ${narrow.seen}")
        assertEquals(0..0, narrow.inPlot)
        assertEquals(0..3, geometry(listOf("A", "B", "C", "D"), banded = true, window = 0f..1f).inPlot)
    }

    /** A plot keeps the axes of all the values it is told of, and its own where it is told of none. */
    @Test
    fun a_plot_keeps_the_axes_of_all_the_values() {
        val own = geometry(listOf("A", "B"), banded = false, window = 0f..1f)
        assertSame(own.scale, own.overall)
        assertEquals(null, own.overallSecond)
        val all = ValueScale(0.0, 1000.0, 250.0, listOf(0.0, 250.0, 500.0, 750.0, 1000.0))
        val told = geometry(listOf("A", "B"), banded = false, window = 0f..1f, overall = all to SECOND)
        assertEquals(all to SECOND, told.overall to told.overallSecond)
        assertEquals(SCALE, told.scale, "laid out by its own axis")
    }

    /**
     * Looked at closer about a stretch where the values change little, a chart that fits its axes to them draws
     * the line from near the plot's foot to near its top; one that does not draws it in a thin strip.
     */
    @Test
    fun a_chart_that_fits_its_axes_fills_its_plot_with_the_values_in_view() = runComposeUiTest {
        var fit by mutableStateOf(true)
        val state = ChartState().also { it.zoomTo(0.5f, 1f) }
        setContent {
            ColorPage(colors = TOLD_APART) {
                Visits(
                    series = listOf(line()),
                    modifier = Modifier.height(TALL),
                    width = WIDE,
                    legend = null,
                    tooltip = null,
                    zoom = ChartZoom(buttons = false, fitValues = fit),
                    state = state
                )
            }
        }
        val plot = drawnAs(CHART_PLOT)
        val fitted = assertNotNull(plot.boundsOf(colour), "no line")
        assertTrue(fitted.height > plot.height / 2, "a line from near the foot to near the top: $fitted")
        fit = false
        waitForIdle()
        val held = assertNotNull(drawnAs(CHART_PLOT).boundsOf(colour), "no line")
        assertTrue(held.height < plot.height / 8, "a line in a thin strip: $held in ${plot.height}")
        state.resetZoom()
        fit = true
        waitForIdle()
        val whole = assertNotNull(drawnAs(CHART_PLOT).boundsOf(colour), "no line")
        assertTrue(whole.height > plot.height / 2, "all the places, on the axis of all the values: $whole")
    }

    /**
     * The navigator shows all the places on the axes of all their values, whatever the plot's axes are made for: the
     * stretch between 500 and 520 is a thin strip in the middle of it either way. (The strip is as wide as the plot,
     * whose side moves as the axis' marks are written wider or narrower.)
     */
    @Test
    fun the_navigator_keeps_the_axes_of_all_the_values() = runComposeUiTest {
        var fit by mutableStateOf(true)
        val state = ChartState().also { it.zoomTo(0.5f, 1f) }
        setContent {
            ColorPage(colors = TOLD_APART) {
                // A new chart for each, so that the navigator draws its lines again.
                key(fit) {
                    Visits(
                        series = listOf(line()),
                        modifier = Modifier.height(TALL),
                        width = WIDE,
                        legend = null,
                        tooltip = null,
                        zoom = ChartZoom(buttons = false, navigator = true, fitValues = fit),
                        state = state
                    )
                }
            }
        }

        fun flat(): Pair<IntRect, Int> {
            val strip = drawnAs(NAVIGATOR)
            // Before the part in view, which is tinted, and well past the first two places, which are far apart: the
            // strip starts where the plot does, past the axis' marks.
            val before = IntRect(strip.width * 3 / 10, 0, strip.width / 2, strip.height)
            return assertNotNull(strip.boundsOf(colour, within = before), "no line in the navigator") to strip.height
        }

        val (fitted, tall) = flat()
        assertTrue(fitted.height < tall / 3, "a thin strip: $fitted in $tall")
        fit = false
        waitForIdle()
        val held = flat().first
        assertEquals(held.top to held.bottom, fitted.top to fitted.bottom, "its plot's axes fitted or not")
    }

    /**
     * Looked at closer between two points, with none of them in the plot, a chart that fits its axes keeps the axis
     * of all the values: the line between the two crosses the plot.
     */
    @Test
    fun a_part_with_no_place_in_it_keeps_the_axis_of_all_the_values() = runComposeUiTest {
        val state = ChartState().also { it.zoomTo(0.4f, 0.6f) }
        val two = LineSeries("v", "V", listOf(100, 300), x = { "P$it" }, y = { it })
        setContent {
            ColorPage(colors = TOLD_APART) {
                Visits(
                    series = listOf(two),
                    modifier = Modifier.height(TALL),
                    width = WIDE,
                    legend = null,
                    tooltip = null,
                    zoom = ChartZoom(buttons = false, fitValues = true),
                    state = state
                )
            }
        }
        val plot = drawnAs(CHART_PLOT)
        val line = assertNotNull(plot.boundsOf(colour), "no line in the plot")
        assertTrue(line.height > plot.height / 8, "the stretch of the line between the two: $line")
    }

    /**
     * Each axis of values is fitted to what is read by it, the second one too; and in the navigator each series
     * stands by the axis of all the values it is read by.
     */
    @Test
    fun a_chart_fits_both_of_its_axes_and_its_navigator_keeps_both() = runComposeUiTest {
        var fit by mutableStateOf(true)
        val state = ChartState().also { it.zoomTo(0.5f, 1f) }
        // Read by the second axis, low where the first series is in the middle: the one is not drawn over the other.
        val tenths = listOf(0.0, 9.0) + List(18) { 2.0 + it % 2 * 0.2 }
        val second = LineSeries(
            key = "w",
            name = "W",
            data = tenths.withIndex().toList(),
            x = { it.index },
            y = { it.value },
            axis = ChartYAxis.Second
        )
        setContent {
            ColorPage(colors = TOLD_APART) {
                key(fit) {
                    Visits(
                        series = listOf(line(), second),
                        modifier = Modifier.height(TALL),
                        width = WIDE,
                        legend = null,
                        tooltip = null,
                        zoom = ChartZoom(buttons = false, navigator = true, fitValues = fit),
                        state = state
                    )
                }
            }
        }
        val other = TOLD_APART.chart[1]
        val plot = drawnAs(CHART_PLOT)
        val fitted = assertNotNull(plot.boundsOf(other), "no line read by the second axis")
        assertTrue(fitted.height > plot.height / 2, "the second axis fitted: $fitted")

        fun flat(): List<IntRect> {
            val strip = drawnAs(NAVIGATOR)
            val before = IntRect(strip.width * 3 / 10, 0, strip.width / 2, strip.height)
            return listOf(colour, other).map { assertNotNull(strip.boundsOf(it, within = before), "no line") }
        }

        val inStrip = flat()
        // The first series between 500 and 520 of a thousand, about the strip's middle; the other at two tenths of
        // ten, low in it.
        val tall = drawnAs(NAVIGATOR).height
        assertTrue(abs(inStrip[0].center.y - tall / 2) < tall / 6, "the first series in the middle: ${inStrip[0]}")
        assertTrue(inStrip[1].center.y > tall * 3 / 5, "the other low: ${inStrip[1]} in $tall")
        fit = false
        waitForIdle()
        val held = flat()
        assertEquals(held.map { it.top to it.bottom }, inStrip.map { it.top to it.bottom }, "both, fitted or not")
    }

    /** Twenty places: nought, nine hundred, and then between 500 and 520, up and down. */
    private fun line(): ChartSeries {
        val values = listOf(0, 900) + List(18) { 500 + it % 2 * 20 }
        return LineSeries("v", "V", values.withIndex().toList(), x = { it.index }, y = { it.value })
    }

    /** A plot of four hundred pixels by two hundred, with nothing written around it, laid out by [SCALE]. */
    private fun geometry(
        places: List<String>,
        banded: Boolean,
        window: ClosedFloatingPointRange<Float>,
        rtl: Boolean = false,
        overall: Pair<ValueScale, ValueScale?>? = null
    ): PlotGeometry = plotGeometry(
        size = IntSize(400, 200),
        words = PlotWords(places, placeLabels = false, valueLabels = false, banded = banded, window = window),
        metrics = PlotMetrics(labelGap = 0f, tickSpacing = 40f, reach = 0f),
        rtl = rtl,
        measure = { text -> IntSize(text.length * 6, 10) },
        scale = { SCALE },
        write = { _, value -> value.toInt().toString() },
        overall = overall
    )

    private companion object {
        /** A chart that fits the colour page, which has four pixels to a dp. */
        val WIDE = 200.dp
        val TALL = 150.dp

        /** The navigator of the tests' chart. */
        const val NAVIGATOR = "$CHART.Navigator"

        /** The axes a plot of the tests is laid out by, and a second one for what all the values reach. */
        val SCALE = ValueScale(0.0, 400.0, 100.0, listOf(0.0, 100.0, 200.0, 300.0, 400.0))
        val SECOND = ValueScale(0.0, 10.0, 5.0, listOf(0.0, 5.0, 10.0))
    }
}
