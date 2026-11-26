package com.pantrixui.android.components

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.common.ChartMarker
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * A line of many more points than the plot has pixels across: it is drawn through a few of them, and covers what
 * the whole line would.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartDenseTest {
    private val colour = TOLD_APART.chart[0]

    /** A line through [values], one at each place, with [marker] on its points. */
    private fun line(
        values: List<Int>,
        marker: ChartMarker = ChartMarker.None
    ): List<ChartSeries> = listOf(
        LineSeries("v", "V", values.withIndex().toList(), x = { it.index }, y = { it.value }, marker = marker)
    )

    /**
     * Three thousand points across seven hundred pixels, between 150 and 250 but for one at 400 and one at nought:
     * the line reaches from the plot's one side to its other, up to the one and down to the other. A line that
     * went through every fourth point, or through the first of each pixel, would miss them.
     */
    @Test
    fun a_line_of_many_points_reaches_its_highest_and_its_lowest() = runComposeUiTest {
        var values by mutableStateOf(listOf(0, 400, 0, 400))
        setContent {
            ColorPage(colors = TOLD_APART) {
                Visits(
                    series = line(values),
                    modifier = Modifier.height(TALL),
                    width = WIDE,
                    xAxis = null,
                    yAxis = null,
                    legend = null,
                    tooltip = null
                )
            }
        }
        // The plot, in the picture's pixels: the strip of a chart of four places, which is as tall as the plot.
        val box = boundsOf(CHART_PLOT)
        val first = boundsOf(chartPlace(1))
        val last = boundsOf(chartPlace(4))
        val plot = IntRect(
            left = ((first.left - box.left).value * PIXELS).roundToInt(),
            top = ((first.top - box.top).value * PIXELS).roundToInt(),
            right = ((last.right - box.left).value * PIXELS).roundToInt(),
            bottom = ((first.bottom - box.top).value * PIXELS).roundToInt()
        )
        values = List(MANY) { 150 + it * 37 % 100 }.toMutableList().also {
            it[777] = 400
            it[2222] = 0
        }
        waitForIdle()
        val drawn = assertNotNull(drawnAs(CHART_PLOT).boundsOf(colour), "no line")
        // To half the line's width past where the values stand, and a pixel of soft edge.
        assertTrue(abs(drawn.top - plot.top) <= NEAR && abs(drawn.bottom - plot.bottom) <= NEAR, "$drawn in $plot")
        assertTrue(abs(drawn.left - plot.left) <= NEAR && abs(drawn.right - plot.right) <= NEAR, "$drawn in $plot")
        // Between the two it is where the others are: a column of the picture far from both.
        val column = plot.left + plot.width / 2
        val strip = IntRect(column, 0, column + 1, plot.bottom + NEAR)
        val there = assertNotNull(drawnAs(CHART_PLOT).boundsOf(colour, strip), "no line in the middle")
        val high = plot.bottom - plot.height * 250 / 400
        val low = plot.bottom - plot.height * 150 / 400
        assertTrue(there.top >= high - NEAR && there.bottom <= low + NEAR, "the middle of the line: $there")
        assertTrue(there.height > (low - high) / 2, "the line fills its band from 150 to 250: $there")
    }

    /**
     * The points of a line have their marks while they have room for them. Many to a pixel have none: they would
     * be one smear, and each of them is a shape to draw.
     */
    @Test
    fun the_points_of_a_dense_line_have_no_marks() = runComposeUiTest {
        var values by mutableStateOf(List(30) { 200 })
        setContent {
            ColorPage(colors = TOLD_APART) {
                Visits(
                    series = line(values, ChartMarker.Circle),
                    modifier = Modifier.height(TALL),
                    width = WIDE,
                    xAxis = null,
                    yAxis = null,
                    legend = null,
                    tooltip = null
                )
            }
        }
        val marked = assertNotNull(drawnAs(CHART_PLOT).boundsOf(colour), "no line")
        // A mark is eight dp across, and the line two thick.
        assertTrue(abs(marked.height - 8 * PIXELS) <= 2, "a line of thirty points with its marks: $marked")
        values = List(MANY) { 200 }
        waitForIdle()
        val plain = assertNotNull(drawnAs(CHART_PLOT).boundsOf(colour), "no dense line")
        assertTrue(abs(plain.height - 2 * PIXELS) <= 2, "a line of three thousand points: $plain")
        assertTrue(plain.width > marked.width - 8 * PIXELS - 2, "as long as the other, less the two marks at its ends")
    }

    private companion object {
        /** How many pixels the colour page has to a dp, and a chart that fits it. */
        const val PIXELS = 4
        val WIDE = 200.dp
        val TALL = 150.dp

        /** More points than two to each of the plot's pixels. */
        const val MANY = 3_000

        /** Half a line's width, and a pixel of soft edge more. */
        const val NEAR = 6
    }
}
