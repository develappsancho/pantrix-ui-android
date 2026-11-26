package com.pantrixui.android.components

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartMark
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.rememberChartState
import com.pantrixui.android.components.chart.scatter.PantrixScatterChart
import com.pantrixui.android.components.chart.scatter.ScatterSeries
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The scatter chart of the tests, and its parts. */
internal const val SCATTER = "ScatterChart_study"
internal const val SCATTER_PLOT = "$SCATTER.Plot"
internal const val SCATTER_TOOLTIP = "$SCATTER.Tooltip"

/** The box of the point of the row [number], counted from one, of the series with the key [series]. */
internal fun scatterPoint(
    series: String,
    number: Int
): String = "$SCATTER.Point_${series}_$number"

/** The legend's entry of the series with the key [series]. */
internal fun scatterLegend(series: String): String = "$SCATTER.Legend_$series"

/** A row of the tests' chart: a dose and its effect, and for bubbles who it was given to and what they weigh. */
internal data class Reading(
    val dose: Number?,
    val effect: Number?,
    val weight: Number? = null,
    val name: String? = null
)

/**
 * The treated: five readings at round places, from nought to a hundred both ways. The first stands at the plot's
 * foot where lines start, the second at its top where they end, the third in its middle, and the last two at its
 * other two corners.
 */
@Suppress("MagicNumber") // The numbers are the data the tests say things of.
internal val THE_TREATED = listOf(Reading(0, 0), Reading(100, 100), Reading(50, 50), Reading(0, 100), Reading(100, 0))

/** The control: two readings a quarter of the way up, a quarter and three quarters of the way along. */
@Suppress("MagicNumber") // The numbers are the data the tests say things of.
internal val THE_CONTROL = listOf(Reading(25, 25), Reading(75, 25))

/** The two series of the tests' chart. */
internal fun studySeries(
    treated: List<Reading> = THE_TREATED,
    control: List<Reading> = THE_CONTROL
): List<ScatterSeries<Reading>> = listOf(
    ScatterSeries("treated", "Treated", treated, x = { it.dose }, y = { it.effect }),
    ScatterSeries("control", "Control", control, x = { it.dose }, y = { it.effect })
)

/** One series of bubbles: the readings with their weights for sizes and their names for labels. */
internal fun weighed(readings: List<Reading>): List<ScatterSeries<Reading>> = listOf(
    ScatterSeries(
        key = "treated",
        name = "Treated",
        data = readings,
        x = { it.dose },
        y = { it.effect },
        size = { it.weight },
        label = { it.name }
    )
)

/** The tests' chart: [series] in a box [width] wide, tagged [SCATTER]. */
@SuppressLint("ModifierParameter") // The helper's own modifier, given by name where a test needs it.
@Composable
internal fun Study(
    series: List<ScatterSeries<*>> = studySeries(),
    modifier: Modifier = Modifier,
    width: Dp = SCATTER_WIDTH,
    xAxis: ChartAxis? = ChartAxis(),
    yAxis: ChartAxis? = ChartAxis(),
    sizeAxis: ChartAxis? = null,
    marks: List<ChartMark> = emptyList(),
    legend: ChartLegend? = ChartLegend(),
    tooltip: ChartTooltip? = ChartTooltip(),
    state: ChartState = rememberChartState(),
    description: String? = null,
    onSelect: ((ChartPoint) -> Unit)? = null,
    style: ChartStyle? = null,
    colors: ChartColors? = null
) {
    Box(Modifier.width(width)) {
        PantrixScatterChart(
            series = series,
            modifier = modifier,
            xAxis = xAxis,
            yAxis = yAxis,
            sizeAxis = sizeAxis,
            marks = marks,
            legend = legend,
            tooltip = tooltip,
            state = state,
            description = description,
            onSelect = onSelect,
            style = style,
            colors = colors,
            tagKey = "study"
        )
    }
}

/**
 * Where the point of the row [number] of [series] is drawn, in the plot's own pixels: the middle of the box a
 * screen reader finds it by.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.overPoint(
    series: String,
    number: Int
): Offset {
    val plot = boundsOf(SCATTER_PLOT)
    val box = boundsOf(scatterPoint(series, number))
    val x = (box.left + box.right) / 2 - plot.left
    val y = (box.top + box.bottom) / 2 - plot.top
    return with(density) { Offset(x.toPx(), y.toPx()) }
}

/** How wide the tests' chart is. */
internal val SCATTER_WIDTH = 400.dp
