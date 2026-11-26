package com.pantrixui.android.components.chart.line

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartMark
import com.pantrixui.android.components.chart.cartesian.ChartValue
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.cartesian.PantrixChart
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartCurve
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartDecimation
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartMissing
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.common.rememberChartState
import com.pantrixui.android.components.chart.export.ChartExport

/**
 * A line chart of rows that are given once: a line for each of the [values] read from them, along the places [x]
 * reads from them.
 *
 * It is a [PantrixChart] whose series are all lines and all read from the same rows, written shorter: everything a
 * chart does, it does. A chart whose series come from different lists, or are of different kinds, is a
 * [PantrixChart] with a `LineSeries` for each.
 *
 * ```
 * PantrixLineChart(
 *     data = months,
 *     x = { it.name },
 *     values = listOf(
 *         ChartValue("desktop", "Desktop") { it.desktop },
 *         ChartValue("mobile", "Mobile") { it.mobile }
 *     ),
 *     tagKey = "visits"
 * )
 * ```
 *
 * @param data the rows, in the order the lines go through them.
 * @param x where a row stands along the chart: a name, a day, anything that is equal to itself.
 * @param values the series: what each reads from a row, and how it is called and drawn.
 * @param modifier the chart's modifier. A height here is the chart's, the legend's with it.
 * @param curve how each line goes from a point to the next.
 * @param missing what a line does at a row that has no value.
 * @param labels the values written over the points of every line, where they have room. `null` writes none.
 * @param xAxis the axis of the places, under the chart. `null` draws nothing of it.
 * @param yAxis the axis of the values, beside the chart. `null` draws nothing of it.
 * @param secondYAxis the second axis of the values, at the chart's other side: drawn where a value is read by it
 *   (`ChartValue.axis`), and not otherwise. `null` draws nothing of it.
 * @param marks the lines and the bands drawn in the plot besides the series: a target, a limit, a stretch of places.
 * @param legend where the names of the series stand. `null` shows none.
 * @param tooltip what is shown for the place that is pointed at. `null` shows none.
 * @param zoom what lets the reader look closer at a part of the places and move along the rest. `null`, which it
 *   is unless the chart is given one, shows all the places and no more.
 * @param decimation how a line with more points in view than the plot has room for is drawn through fewer of them.
 *   `null` draws every point, as many as there are.
 * @param export what lets the reader take the chart out of the app as a file: a picture, or a drawing that is
 *   sharp at any size. `null`, which it is unless the chart is given one, and the chart has no such button.
 * @param empty what the chart shows in its plot while it has no value to draw, in the place of the theme's words
 *   for it ("No data"), which a screen reader is then not told either. `null` writes the words. A file the chart is
 *   exported as says them.
 * @param state what the reader has hidden and what they point at: the chart's own where none is given.
 * @param description what the chart shows, in a few words, for a screen reader.
 * @param onSelect called with the value that is pressed.
 * @param style this chart's own geometry.
 * @param colors this chart's own colours, where they are not the theme's.
 * @param tagKey the chart's automation key. The chart is tagged as the [PantrixChart] it is, `Chart_<tagKey>`, and
 *   its parts and events are that chart's.
 */
@PantrixComponent(
    name = "LineChart",
    category = "chart",
    description = "A line for each value read from one list of rows, along the places the rows name: the short " +
        "way to a chart whose series are all lines.",
    keywords = ["line graph", "trend", "time series", "plot", "line plot"]
)
@PantrixExample(
    title = "Two values of each month",
    code = """
PantrixLineChart(
    data = months,
    x = { it.name },
    values = listOf(
        ChartValue("desktop", stringResource(R.string.desktop)) { it.desktop },
        ChartValue("mobile", stringResource(R.string.mobile)) { it.mobile }
    ),
    description = stringResource(R.string.visits_by_device),
    tagKey = "visits"
)
"""
)
@PantrixExample(
    title = "A measured line and a forecast, told apart by more than colour",
    code = """
PantrixLineChart(
    data = weeks,
    x = { it.week },
    values = listOf(
        ChartValue("actual", stringResource(R.string.actual), marker = ChartMarker.Circle) { it.actual },
        ChartValue("forecast", stringResource(R.string.forecast), dash = ChartDash.Dashed) { it.forecast }
    ),
    curve = ChartCurve.Smooth,
    tagKey = "forecast"
)
"""
)
@Composable
public fun <T> PantrixLineChart(
    data: List<T>,
    x: (T) -> Any,
    values: List<ChartValue<T>>,
    modifier: Modifier = Modifier,
    curve: ChartCurve = ChartCurve.Linear,
    missing: ChartMissing = ChartMissing.Gap,
    labels: ChartDataLabels? = null,
    xAxis: ChartAxis? = ChartAxis(),
    yAxis: ChartAxis? = ChartAxis(),
    secondYAxis: ChartAxis? = ChartAxis(),
    marks: List<ChartMark> = emptyList(),
    legend: ChartLegend? = ChartLegend(),
    tooltip: ChartTooltip? = ChartTooltip(),
    zoom: ChartZoom? = null,
    decimation: ChartDecimation? = ChartDecimation(),
    export: ChartExport? = null,
    empty: (@Composable () -> Unit)? = null,
    state: ChartState = rememberChartState(),
    description: String? = null,
    onSelect: ((ChartPoint) -> Unit)? = null,
    style: ChartStyle? = null,
    colors: ChartColors? = null,
    tagKey: String? = null
) {
    val series = remember(data, x, values, curve, missing, labels) {
        values.map { value ->
            LineSeries(
                key = value.key,
                name = value.name,
                data = data,
                x = x,
                y = value.y,
                color = value.color,
                curve = curve,
                marker = value.marker,
                dash = value.dash,
                missing = missing,
                labels = labels,
                axis = value.axis
            )
        }
    }
    PantrixChart(
        series = series,
        modifier = modifier,
        xAxis = xAxis,
        yAxis = yAxis,
        secondYAxis = secondYAxis,
        marks = marks,
        legend = legend,
        tooltip = tooltip,
        zoom = zoom,
        decimation = decimation,
        export = export,
        empty = empty,
        state = state,
        description = description,
        onSelect = onSelect,
        style = style,
        colors = colors,
        tagKey = tagKey
    )
}
