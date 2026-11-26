package com.pantrixui.android.components.chart.bar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.chart.cartesian.BarSeries
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartMark
import com.pantrixui.android.components.chart.cartesian.ChartOrientation
import com.pantrixui.android.components.chart.cartesian.ChartStacking
import com.pantrixui.android.components.chart.cartesian.ChartValue
import com.pantrixui.android.components.chart.cartesian.PantrixChart
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.common.rememberChartState
import com.pantrixui.android.components.chart.export.ChartExport

/**
 * A bar chart of rows that are given once: at each place the rows name, a bar for each of the [values] read from
 * them, side by side, or on one another where they are [stacked].
 *
 * It is a [PantrixChart] whose series are all bars read from the same rows, written shorter: it does everything a
 * chart does. Its axis of values starts at nought unless the axis says otherwise: a bar's length is read as an
 * amount. A chart of bars with a line over them, or of bars from different lists, is a [PantrixChart] given a
 * [BarSeries] for each run of bars and a `LineSeries` for the line.
 *
 * Side by side suits a few values that are compared at each place; stacked suits parts that make up a whole, where
 * the whole is read as well. A value under nought goes down from nought, and in a stack under the others that do.
 * Where the parts matter more than the whole, the [stacking] by their shares makes every bar as tall as the others.
 * [horizontal] bars go along the chart from its side, one place under the other: a ranking, or places with long
 * names, each written across in the room of a line.
 *
 * ```
 * PantrixBarChart(
 *     data = months,
 *     x = { it.name },
 *     values = listOf(
 *         ChartValue("online", "Online") { it.online },
 *         ChartValue("stores", "Stores") { it.stores }
 *     ),
 *     stacked = true,
 *     tagKey = "sales"
 * )
 * ```
 *
 * @param data the rows.
 * @param x where a row stands along the chart: a name, a day, anything that is equal to itself.
 * @param values the series: what each reads from a row, and how it is called and coloured. A bar has neither the
 *   dashes nor the mark a value may name.
 * @param modifier the chart's modifier. A height here is the chart's, the legend's with it.
 * @param stacked whether the bars of a place stand on one another, in the order of [values], and not side by side.
 * @param stacking how the stacked bars stand on one another: as their values, or as their shares of the stack. Bars
 *   that are not [stacked] have no stack for it to go by.
 * @param horizontal whether the places go down the chart's side and the bars along it, and not along its foot and
 *   up.
 * @param labels the values written at the ends of the bars, or inside the bars of a stack, where they have room.
 *   `null` writes none.
 * @param xAxis the axis of the places, under the chart, or beside it where it is [horizontal]. `null` draws nothing of
 *   it.
 * @param yAxis the axis of the values, beside the chart, or under it where it is [horizontal]. `null` draws nothing of
 *   it.
 * @param secondYAxis the second axis of the values, at the chart's other side, or over it where it is [horizontal]:
 *   drawn where a value is read by it (`ChartValue.axis`), and not otherwise. `null` draws nothing of it.
 * @param marks the lines and the bands drawn in the plot besides the series: a target, a limit, a stretch of places.
 * @param legend where the names of the series stand. `null` shows none.
 * @param tooltip what is shown for the place that is pointed at. `null` shows none.
 * @param zoom what lets the reader look closer at a part of the places and move along the rest. `null`, which it
 *   is unless the chart is given one, shows all the places and no more.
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
    name = "BarChart",
    category = "chart",
    description = "A bar for each value read from one list of rows, side by side or stacked, for amounts that are " +
        "compared place by place: the short way to a chart whose series are all bars.",
    keywords = ["column chart", "bar graph", "histogram", "stacked bar", "grouped bar"]
)
@PantrixExample(
    title = "One amount for each month",
    code = """
PantrixBarChart(
    data = months,
    x = { it.name },
    values = listOf(ChartValue("orders", stringResource(R.string.orders)) { it.orders }),
    description = stringResource(R.string.orders_of_the_year),
    tagKey = "orders"
)
"""
)
@PantrixExample(
    title = "Parts of a whole, stacked",
    code = """
PantrixBarChart(
    data = quarters,
    x = { it.name },
    values = listOf(
        ChartValue("online", stringResource(R.string.online)) { it.online },
        ChartValue("stores", stringResource(R.string.stores)) { it.stores }
    ),
    stacked = true,
    tagKey = "sales"
)
"""
)
@Composable
public fun <T> PantrixBarChart(
    data: List<T>,
    x: (T) -> Any,
    values: List<ChartValue<T>>,
    modifier: Modifier = Modifier,
    stacked: Boolean = false,
    stacking: ChartStacking = ChartStacking.Normal,
    horizontal: Boolean = false,
    labels: ChartDataLabels? = null,
    xAxis: ChartAxis? = ChartAxis(),
    yAxis: ChartAxis? = ChartAxis(),
    secondYAxis: ChartAxis? = ChartAxis(),
    marks: List<ChartMark> = emptyList(),
    legend: ChartLegend? = ChartLegend(),
    tooltip: ChartTooltip? = ChartTooltip(),
    zoom: ChartZoom? = null,
    export: ChartExport? = null,
    empty: (@Composable () -> Unit)? = null,
    state: ChartState = rememberChartState(),
    description: String? = null,
    onSelect: ((ChartPoint) -> Unit)? = null,
    style: ChartStyle? = null,
    colors: ChartColors? = null,
    tagKey: String? = null
) {
    val series = remember(data, x, values, stacked, labels) {
        values.map { value ->
            BarSeries(
                key = value.key,
                name = value.name,
                data = data,
                x = x,
                y = value.y,
                color = value.color,
                stack = STACK.takeIf { stacked },
                labels = labels,
                axis = value.axis,
                pattern = value.pattern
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
        stacking = stacking,
        orientation = if (horizontal) ChartOrientation.Horizontal else ChartOrientation.Vertical,
        legend = legend,
        tooltip = tooltip,
        zoom = zoom,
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

/** The one stack of a chart whose bars are stacked. */
private const val STACK = "all"
