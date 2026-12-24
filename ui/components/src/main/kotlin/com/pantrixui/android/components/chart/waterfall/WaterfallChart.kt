package com.pantrixui.android.components.chart.waterfall

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartMark
import com.pantrixui.android.components.chart.cartesian.ChartOrientation
import com.pantrixui.android.components.chart.cartesian.PantrixChart
import com.pantrixui.android.components.chart.cartesian.WaterfallSeries
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.common.rememberChartState
import com.pantrixui.android.components.chart.export.ChartExport

/**
 * A waterfall chart: how an amount comes about, step by step. Each bar starts where the one before it ended, going
 * up for what a row adds and down for what it takes away, and a total stands on nought and shows what the steps
 * before it come to.
 *
 * It is a [PantrixChart] with one [WaterfallSeries], written shorter: it does everything a chart does. A step that adds
 * is drawn in the chart's `rising` colour and one that takes away in its `falling` colour, the theme's `success` and
 * `danger` unless [colors] says otherwise; a total is drawn in [color]. A thin line leads from the end of each bar to
 * where the next begins. Horizontal, as the [orientation] has it, the places go down the chart's side, one under the
 * other, and the bars along it, each starting where the one over it ended.
 *
 * **Totals.** A row that [total] says is a total needs no value: it shows the count so far. A total that does have
 * a value is where the count starts again, as an opening amount before the first step is. A row that is no total
 * and has no value is a step of nothing, and has no bar.
 *
 * In the tooltip and to a screen reader a step is what it adds, with its sign, and a total what it comes to. A
 * press is handed the step as the point's `value` and the level it starts from as its `from`.
 *
 * ```
 * PantrixWaterfallChart(
 *     data = moves,
 *     x = { it.name },
 *     y = { it.amount },
 *     name = "Cash",
 *     total = { it.isTotal },
 *     tagKey = "cash"
 * )
 * ```
 *
 * @param data the rows, in the order their steps are counted.
 * @param x where a row stands along the chart: a name, a day, anything that is equal to itself.
 * @param y what a row adds, under nought what it takes away, or null where it has no value. For a total, the amount
 *   the count starts again from, or null for what the steps before it come to.
 * @param name what the amounts are of: what the tooltip calls them, and a screen reader the chart where it has no
 *   [description].
 * @param modifier the chart's modifier. A height here is the chart's.
 * @param total whether a row is a total. `null`, the chart has none.
 * @param connectors whether a line leads from the end of each bar to the next.
 * @param color the colour the totals are drawn in. Left out, it is the first of the chart's colours.
 * @param orientation which way the places go: along the chart's foot, with the bars standing on it, or down its side,
 *   with the bars along it.
 * @param labels what each bar stands for written at its end, a step with its sign and a total as it is, where it
 *   has room. `null` writes none.
 * @param xAxis the axis of the places, under the chart, or beside it where the places go down its side. `null` draws
 *   nothing of it.
 * @param yAxis the axis of the values, beside the chart, or under it where the places go down its side. `null` draws
 *   nothing of it.
 * @param marks the lines and the bands drawn in the plot besides the steps: a target, a limit.
 * @param tooltip what is shown for the place that is pointed at. `null` shows none.
 * @param zoom what lets the reader look closer at a part of the places and move along the rest. `null`, which it
 *   is unless the chart is given one, shows all the places and no more.
 * @param export what lets the reader take the chart out of the app as a file: a picture, or a drawing that is
 *   sharp at any size. `null`, which it is unless the chart is given one, and the chart has no such button.
 * @param empty what the chart shows in its plot while it has no value to draw, in the place of the theme's words
 *   for it ("No data"), which a screen reader is then not told either. `null` writes the words. A file the chart is
 *   exported as says them.
 * @param state what the reader points at: the chart's own where none is given.
 * @param description what the chart shows, in a few words, for a screen reader.
 * @param onSelect called with the step or the total that is pressed.
 * @param style this chart's own geometry.
 * @param colors this chart's own colours, where they are not the theme's: `rising` and `falling` among them.
 * @param tagKey the chart's automation key. The chart is tagged as the [PantrixChart] it is, `Chart_<tagKey>`, and
 *   its parts and events are that chart's; its one series has the key `steps`.
 */
@PantrixComponent(
    name = "WaterfallChart",
    category = "chart",
    description = "How an amount comes about, step by step: each bar starts where the one before it ended, up for " +
        "what is added and down for what is taken away, with totals that stand on nought. The short way to a chart " +
        "of one waterfall.",
    keywords = ["bridge chart", "cascade", "variance", "running total", "profit and loss"]
)
@PantrixExample(
    title = "From the opening amount to the closing one",
    code = """
PantrixWaterfallChart(
    data = moves,
    x = { it.name },
    y = { it.amount },
    name = stringResource(R.string.cash),
    total = { it.isTotal },
    description = stringResource(R.string.cash_of_the_quarter),
    tagKey = "cash"
)
"""
)
@PantrixExample(
    title = "Each step written at its bar, in the brand's own colours",
    code = """
PantrixWaterfallChart(
    data = moves,
    x = { it.name },
    y = { it.amount },
    name = stringResource(R.string.cash),
    total = { it.isTotal },
    labels = ChartDataLabels(),
    colors = ChartColors(rising = brand.gain, falling = brand.loss),
    tagKey = "cash_labelled"
)
"""
)
@Composable
public fun <T> PantrixWaterfallChart(
    data: List<T>,
    x: (T) -> Any,
    y: (T) -> Number?,
    name: String,
    modifier: Modifier = Modifier,
    total: ((T) -> Boolean)? = null,
    connectors: Boolean = true,
    color: Color = Color.Unspecified,
    orientation: ChartOrientation = ChartOrientation.Vertical,
    labels: ChartDataLabels? = null,
    xAxis: ChartAxis? = ChartAxis(),
    yAxis: ChartAxis? = ChartAxis(),
    marks: List<ChartMark> = emptyList(),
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
    val series = remember(data, x, y, name, total, connectors, color, labels) {
        listOf(WaterfallSeries(STEPS, name, data, x, y, total, color, connectors, labels = labels))
    }
    PantrixChart(
        series = series,
        modifier = modifier,
        xAxis = xAxis,
        yAxis = yAxis,
        marks = marks,
        orientation = orientation,
        legend = null,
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

/** The key of the chart's one series. */
private const val STEPS = "steps"
