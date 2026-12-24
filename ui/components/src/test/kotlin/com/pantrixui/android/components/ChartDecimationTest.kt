package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.area.PantrixAreaChart
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartValue
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.cartesian.PantrixChart
import com.pantrixui.android.components.chart.cartesian.largestTriangles
import com.pantrixui.android.components.chart.cartesian.thin
import com.pantrixui.android.components.chart.cartesian.thinned
import com.pantrixui.android.components.chart.cartesian.thins
import com.pantrixui.android.components.chart.common.ChartDecimation
import com.pantrixui.android.components.chart.common.ChartDecimationAlgorithm
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.line.PantrixLineChart
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * How a chart thins a line that has more points in view than its plot has room for: as its decimation says, to the
 * first, the highest, the lowest and the last of a column of pixels, or to the points that make the largest
 * triangles; past a count it is told, or past twice the plot's width; and not at all where it is given none.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartDecimationTest {
    private val colour = TOLD_APART.chart[0]

    /** A decimation is what it was built from, and is thinned past no count under nought. */
    @Test
    fun a_decimation_is_what_it_was_built_from() {
        val lttb = ChartDecimation(threshold = 500, algorithm = ChartDecimationAlgorithm.Lttb)
        assertEquals(lttb, ChartDecimation(500, ChartDecimationAlgorithm.Lttb))
        assertEquals(lttb.hashCode(), ChartDecimation(500, ChartDecimationAlgorithm.Lttb).hashCode())
        assertNotEquals(lttb, ChartDecimation(threshold = 500))
        assertNotEquals(lttb, ChartDecimation(threshold = 501, algorithm = ChartDecimationAlgorithm.Lttb))
        assertNotEquals<Any>(lttb, "ChartDecimation")
        assertEquals("ChartDecimation(threshold=500, algorithm=Lttb)", lttb.toString())
        assertEquals("ChartDecimation(threshold=null, algorithm=MinMax)", ChartDecimation().toString())
        assertEquals(0, ChartDecimation(threshold = 0).threshold)
        assertFailsWith<IllegalArgumentException> { ChartDecimation(threshold = -1) }
    }

    /**
     * The largest triangles keep the first point and the last, and of each share of the rest the one that stands
     * furthest from the line between the point kept before it and the middle of the next share: here a peak and a
     * dip, where every other point lies on one level.
     */
    @Test
    fun the_largest_triangles_keep_the_ends_and_what_stands_out() {
        val levels = listOf(0f, 0f, 5f, 0f, 0f, 0f, 0f, -7f, 0f, 0f)
        val points = levels.mapIndexed { index, level -> Offset(index.toFloat(), level) }
        assertEquals(listOf(0, 2, 7, 9).map(points::get), largestTriangles(points, samples = 4) { it })
        assertSame(points, largestTriangles(points, samples = 10) { it }, "no more points than it may keep")
        assertSame(points, largestTriangles(points, samples = 12) { it })
        // Fewer than three would lose an end or all between them.
        assertEquals(listOf(0, 7, 9).map(points::get), largestTriangles(points, samples = 1) { it })
        // Of two that stand as far out, the first.
        val twins = listOf(0f, 3f, 3f, 0f).mapIndexed { index, level -> Offset(index.toFloat(), level) }
        assertEquals(listOf(0, 1, 3).map(twins::get), largestTriangles(twins, samples = 3) { it })
        // Two that make as large a triangle with the middle of the next share as it is, and not with one a little
        // past it, along the chart or up it: the middle is where the points of the share are.
        val along = listOf(Offset(0f, 0f), Offset(4f, 7f), Offset(6f, 9f), Offset(10f, 10f))
        assertEquals(listOf(0, 1, 3).map(along::get), largestTriangles(along, samples = 3) { it })
        val up = listOf(Offset(0f, 0f), Offset(4f, -3f), Offset(6f, -3f), Offset(10f, 0f))
        assertEquals(listOf(0, 1, 3).map(up::get), largestTriangles(up, samples = 3) { it })
    }

    /**
     * Of a hundred and sixty-two points going up and down, twenty-two are kept, as the triangles of the method as it
     * was first written down pick them: here worked out again from the description, in doubles. In shares of eight
     * points every middle is a whole number of eighths, which floats and doubles hold alike, so that two triangles
     * that are as large are as large in both.
     */
    @Test
    fun the_largest_triangles_are_those_the_method_picks() {
        val levels = List(162) { ((it * 37 + 11) % 101 + (it * it) % 17).toDouble() }
        val points = levels.mapIndexed { index, level -> Offset(index.toFloat(), level.toFloat()) }
        val kept = largestTriangles(points, samples = 22) { it }
        assertEquals(trianglesOf(levels, 22).map(points::get), kept)
    }

    /**
     * Which of [levels], one at each whole step along, Largest-Triangle-Three-Buckets keeps when it keeps [samples]
     * of them: the first, the last, and of each share of the rest the one whose triangle with the one kept before it
     * and the middle of the next share is the largest.
     */
    private fun trianglesOf(
        levels: List<Double>,
        samples: Int
    ): List<Int> {
        val every = (levels.size - 2).toDouble() / (samples - 2)
        val kept = mutableListOf(0)
        for (share in 0 until samples - 2) {
            val nextFrom = ((share + 1) * every).toInt() + 1
            val nextTo = minOf(((share + 2) * every).toInt() + 1, levels.size)
            val middleX = (nextFrom until nextTo).average()
            val middleY = (nextFrom until nextTo).map { levels[it] }.average()
            val a = kept.last()
            val from = (share * every).toInt() + 1
            val to = ((share + 1) * every).toInt() + 1
            kept += (from until to).maxBy { b ->
                abs((a - middleX) * (levels[b] - levels[a]) - (a - b) * (middleY - levels[a]))
            }
        }
        return kept + (levels.size - 1)
    }

    /**
     * A decimation thins as its algorithm says: the first, the highest, the lowest and the last of each column of
     * pixels, or as many points as the plot has columns; and no line of no more points than it lets be, which is
     * its threshold, or twice the plot's width where it has none. A chart with no decimation thins nothing.
     */
    @Test
    fun a_decimation_thins_as_its_algorithm_says() {
        // A hundred points, ten to each of ten columns, going up and down.
        val points = List(100) { Offset(it / 10f, (it * 7 % 13).toFloat()) }
        val minMax = ChartDecimation(threshold = 50)
        assertEquals(thinned(points, most = 50) { it }, minMax.thin(points, width = 10f) { it })
        assertTrue(minMax.thin(points, width = 10f) { it }.size <= 40, "four to a column at the most")
        assertSame(points, ChartDecimation(threshold = 100).thin(points, width = 10f) { it })
        val lttb = ChartDecimation(threshold = 50, algorithm = ChartDecimationAlgorithm.Lttb)
        assertEquals(largestTriangles(points, samples = 10) { it }, lttb.thin(points, width = 10f) { it })
        val most = ChartDecimation(threshold = 99, algorithm = ChartDecimationAlgorithm.Lttb)
        assertEquals(10, most.thin(points, width = 10f) { it }.size, "as many as the plot has columns")
        val all = ChartDecimation(threshold = 100, algorithm = ChartDecimationAlgorithm.Lttb)
        assertSame(points, all.thin(points, width = 10f) { it }, "no more points than it lets be")
        // Told no threshold, twice the plot's width: a hundred points are too many for forty pixels, not for fifty.
        assertEquals(thinned(points, most = 80) { it }, ChartDecimation().thin(points, width = 40f) { it })
        assertSame(points, ChartDecimation().thin(points, width = 50f) { it })
        assertSame(points, (null as ChartDecimation?).thin(points, width = 1f) { it }, "no decimation")
        assertTrue(ChartDecimation().thins(41, width = 20f))
        assertFalse(ChartDecimation().thins(40, width = 20f))
        assertTrue(ChartDecimation(threshold = 5).thins(6, width = 1000f))
        assertFalse(ChartDecimation(threshold = 5).thins(5, width = 1000f))
        assertFalse((null as ChartDecimation?).thins(1_000_000, width = 1f))
    }

    /**
     * A line of three thousand points on a plot seven hundred pixels wide is thinned to the largest triangles where
     * the chart says so, and still reaches up to the one point at 400 and down to the one at nought.
     */
    @Test
    fun a_line_thinned_to_its_largest_triangles_reaches_what_stands_out() = runComposeUiTest {
        var values by mutableStateOf(listOf(0, 400, 0, 400))
        val lttb = ChartDecimation(algorithm = ChartDecimationAlgorithm.Lttb)
        setContent { ColorPage(colors = TOLD_APART) { Line(values, lttb) } }
        // The plot, in the picture's pixels: the strip of a chart of four places, which is as tall as the plot.
        val box = boundsOf(CHART_PLOT)
        val strip = boundsOf(chartPlace(1))
        val top = ((strip.top - box.top).value * PIXELS).roundToInt()
        val bottom = ((strip.bottom - box.top).value * PIXELS).roundToInt()
        values = List(MANY) { 150 + it * 37 % 100 }.toMutableList().also {
            it[777] = 400
            it[2222] = 0
        }
        waitForIdle()
        val drawn = assertNotNull(drawnAs(CHART_PLOT).boundsOf(colour), "no line")
        assertTrue(abs(drawn.top - top) <= NEAR && abs(drawn.bottom - bottom) <= NEAR, "$drawn from $top to $bottom")
    }

    /**
     * A chart given no decimation draws every point of a dense line with its mark; one told a count thins a line of
     * more points than that, however few, and its points have no marks.
     */
    @Test
    fun a_chart_thins_as_its_decimation_says_or_not_at_all() = runComposeUiTest {
        var values by mutableStateOf(List(MANY) { 200 })
        var decimation by mutableStateOf<ChartDecimation?>(null)
        setContent { ColorPage(colors = TOLD_APART) { Line(values, decimation, ChartMarker.Circle) } }
        val marked = assertNotNull(drawnAs(CHART_PLOT).boundsOf(colour), "no line")
        assertTrue(abs(marked.height - MARK) <= 2, "three thousand points, each with its mark: $marked")
        values = List(30) { 200 }
        decimation = ChartDecimation(threshold = 29)
        waitForIdle()
        val plain = assertNotNull(drawnAs(CHART_PLOT).boundsOf(colour), "no thinned line")
        assertTrue(abs(plain.height - LINE) <= 2, "thirty points, more than twenty-nine: $plain")
        decimation = ChartDecimation(threshold = 30)
        waitForIdle()
        val few = assertNotNull(drawnAs(CHART_PLOT).boundsOf(colour), "no line of few points")
        assertTrue(abs(few.height - MARK) <= 2, "thirty points, no more than thirty: $few")
    }

    /**
     * The short line and area charts hand their decimation on: told none, a dense line has every mark; told nothing,
     * the line is thinned and has none.
     */
    @Test
    fun the_short_line_and_area_charts_hand_on_their_decimation() = runComposeUiTest {
        var area by mutableStateOf(false)
        var decimation by mutableStateOf<ChartDecimation?>(null)
        var told by mutableStateOf(true)
        setContent { ColorPage(colors = TOLD_APART) { Short(area, decimation.takeIf { told }, told) } }
        listOf(false, true).forEach { filled ->
            area = filled
            told = true
            decimation = null
            waitForIdle()
            val marked = assertNotNull(drawnAs(CHART_PLOT).boundsOf(colour), "no line, area $filled")
            assertTrue(abs(marked.height - MARK) <= 2, "every mark, area $filled: $marked")
            told = false
            waitForIdle()
            val plain = assertNotNull(drawnAs(CHART_PLOT).boundsOf(colour), "no thinned line, area $filled")
            assertTrue(abs(plain.height - LINE) <= 2, "thinned, area $filled: $plain")
        }
    }

    /**
     * A dense line as the short line chart or, where it is an [area], the short area chart draws it: with the
     * [decimation] it is given where it is [told] one, and with the one it has unless told otherwise.
     */
    @Composable
    private fun Short(
        area: Boolean,
        decimation: ChartDecimation?,
        told: Boolean
    ) {
        val rows = List(MANY) { it }
        val values = listOf(ChartValue<Int>("v", "V", marker = ChartMarker.Circle) { 200 })
        Box(Modifier.width(WIDE)) {
            val tall = Modifier.height(TALL)
            when {
                area && told -> {
                    PantrixAreaChart(rows, { it }, values, tall, yAxis = AXIS, decimation = decimation, tagKey = KEY)
                }

                area -> {
                    PantrixAreaChart(rows, { it }, values, tall, yAxis = AXIS, tagKey = KEY)
                }

                told -> {
                    PantrixLineChart(rows, { it }, values, tall, yAxis = AXIS, decimation = decimation, tagKey = KEY)
                }

                else -> {
                    PantrixLineChart(rows, { it }, values, tall, yAxis = AXIS, tagKey = KEY)
                }
            }
        }
    }

    /** A line through [values], one at each place, on a chart of the tests' size with nothing around its plot. */
    @Composable
    private fun Line(
        values: List<Int>,
        decimation: ChartDecimation?,
        marker: ChartMarker = ChartMarker.None
    ) {
        Box(Modifier.width(WIDE)) {
            PantrixChart(
                series = listOf(
                    LineSeries("v", "V", values.withIndex().toList(), { it.index }, { it.value }, marker = marker)
                ),
                modifier = Modifier.height(TALL),
                xAxis = null,
                yAxis = null,
                legend = null,
                tooltip = null,
                decimation = decimation,
                tagKey = "visits"
            )
        }
    }

    private companion object {
        /** How many pixels the colour page has to a dp, and a chart that fits it. */
        const val PIXELS = 4
        val WIDE = 200.dp
        val TALL = 150.dp

        /** The tests' chart's key. */
        const val KEY = "visits"

        /** An axis of values from nought to four hundred, with no lines across the plot. */
        val AXIS = ChartAxis(min = 0.0, max = 400.0, grid = false, labels = false)

        /** More points than two to each of the plot's pixels. */
        const val MANY = 3_000

        /** A mark eight dp across and a line two dp thick, in pixels. */
        const val MARK = 32
        const val LINE = 8

        /** Half a line's width, and a pixel of soft edge more. */
        const val NEAR = 6
    }
}
