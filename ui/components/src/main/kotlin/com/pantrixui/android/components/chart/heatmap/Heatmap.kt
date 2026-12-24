package com.pantrixui.android.components.chart.heatmap

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.common.ChartColorScale
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.chartOf
import com.pantrixui.android.components.chart.common.drawsPatterns
import com.pantrixui.android.components.chart.common.orTheme
import com.pantrixui.android.components.chart.common.rememberChartState
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.tile.TileBox
import com.pantrixui.android.components.chart.tile.TileFrame
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * A heatmap: a grid of cells, each in a shade that says how much its value is. It suits what has two names and a
 * number: the hours of the days of a week, the months of several years, one list set against another. What is
 * much and what is little is seen at a glance, where a table of the same numbers would have to be read.
 *
 * The chart is given its [data] and three ways to read a datum: the column it stands in ([x]), its row ([y]) and
 * its [value]. The columns and the rows are those the data name, each once, in the order it is first named. A
 * datum whose value is no number fills no cell, and a cell that no datum fills is drawn faint; of two that name
 * the same cell, the later is the cell's.
 *
 * Around the cells stand the parts a chart has, each given by what describes it and taken away by `null`: the
 * names of the columns and of the rows, the [legend], which here is the scale of shades with its least and its
 * most, and the [tooltip], which shows the value of the cell that is pointed at.
 *
 * **Pointing at a cell.** A pointer over a cell points at it; a finger does by a tap, and a tap on the cell it
 * points at lets go of it. With the keyboard the chart is one stop for Tab: the arrows go from cell to cell, past
 * the cells that nothing fills, Home and End to the first cell and the last, and Escape lets go. The cell is
 * ringed, the tooltip shown for it, and it is told to [state], as a selection whose `x` is the datum's place among
 * [data], counted from nought. A press, Enter or Space on it calls [onSelect].
 *
 * **To a screen reader** the chart is its [description], then each cell with its column, its row and its value, row
 * after row. A chart of more than two hundred cells is told by its description alone. What the keys go to is said as
 * they go to it.
 *
 * **Its size.** The chart is as wide as it is given room. A height on its modifier is the whole chart's, the
 * scale's with it; given none, the cells are as tall as the chart's style says and a scale above or under them
 * adds its own. Every column is as wide as the next and every row as tall. A name that has no room to be written
 * is left out by a rule, every second, every third.
 *
 * In a language read from the right the columns run from the right, and the rows' names are written at the right.
 *
 * ```
 * PantrixHeatmap(
 *     data = visits,
 *     x = { it.hour },
 *     y = { it.day },
 *     value = { it.count },
 *     description = "Visits by day and hour",
 *     tagKey = "visits"
 * )
 * ```
 *
 * @param data the data, a datum for each cell that has a value.
 * @param x the column a datum stands in: a name, an hour, anything that is equal to itself.
 * @param y its row, in the same way.
 * @param value its value, or null where it has none.
 * @param modifier the chart's modifier. A height here is the chart's, the scale's with it.
 * @param xAxis the columns: whether their names are written under the cells (`labels`) and how a name is written
 *   (`label`). Nothing else of it is read. `null` writes none.
 * @param yAxis the rows: whether their names are written beside the cells, and how. `null` writes none.
 * @param scale how a value becomes a shade.
 * @param plainColumns the columns whose cells are not shaded, as [x] names them: a figure that is no part of the
 *   scale, as how large each cohort of a retention grid was. Their cells stand on what the chart stands on, with their
 *   values written in them whether the chart writes its values or not, and their values are left out of the scale's
 *   least and most.
 * @param labels the values written in the cells, each in the one of black and white that reads better on its
 *   shade, where the cell has room for it. `null` writes none.
 * @param legend where the scale of shades stands. `null` shows none. A scale has nothing to take out of the chart:
 *   only where it stands is read.
 * @param tooltip what is shown for the cell that is pointed at: its column as the heading, and under it its row
 *   and its value, written as `format` says. A cell has no place to share and no line through it: `shared` and
 *   `crosshair` are not read. `null` shows none.
 * @param export what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the
 *   chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such
 *   button. The scale of shades stands under the cells in the file.
 * @param empty what the chart shows while it has no value to draw, in the place of the theme's words for it ("No
 *   data"), which a screen reader is then not told either. `null` writes the words.
 * @param state what the reader points at: the chart's own where none is given.
 * @param description what the chart shows, in a few words, for a screen reader: the first thing it says of the
 *   chart. Left out, the chart is announced by the names of its rows.
 * @param onSelect called with the cell that is pressed: its `x` is the datum's place among [data], counted from
 *   nought, its `label` its column, its `name` its row, and its `value` its value.
 * @param style this chart's own geometry: the fields set here, with the theme's for the rest. Two cells are a
 *   `sliceGap` apart, and their corners as round as `barRadius` says.
 * @param colors this chart's own colours, where they are not the theme's.
 * @param tagKey the chart's automation key: the chart is `Heatmap_<tagKey>`, its cells together
 *   `Heatmap_<tagKey>.Plot`, a cell `Heatmap_<tagKey>.Cell_<number>`, counted from one row after row among the
 *   cells that are filled, the scale `Heatmap_<tagKey>.Legend` and the tooltip `Heatmap_<tagKey>.Tooltip`. A press
 *   on a cell is reported as a `Heatmap` `select` event with the datum's number. Nothing of the values is
 *   reported.
 * @param T what a datum is.
 */
@PantrixComponent(
    name = "Heatmap",
    category = "chart",
    description = "A grid of cells shaded by their values, with the names of its columns and rows, a scale of " +
        "shades, a tooltip for the cell pointed at, and every cell reachable by keys and by a screen reader.",
    keywords = ["heat map", "matrix", "correlation matrix", "grid chart", "density"]
)
@PantrixExample(
    title = "A week by the hour",
    code = """
PantrixHeatmap(
    data = visits,
    x = { it.hour },
    y = { it.day },
    value = { it.count },
    description = stringResource(R.string.visits_by_day_and_hour),
    tagKey = "visits"
)
"""
)
@PantrixExample(
    title = "Five shades, with the values written",
    code = """
PantrixHeatmap(
    data = scores,
    x = { it.subject },
    y = { it.student },
    value = { it.score },
    scale = ChartColorScale(min = 0.0, max = 100.0, steps = 5),
    labels = ChartDataLabels(),
    tagKey = "scores"
)
"""
)
@Composable
@Suppress("LongParameterList") // One chart in one call: all but its data and how to read them are options.
public fun <T> PantrixHeatmap(
    data: List<T>,
    x: (T) -> Any,
    y: (T) -> Any,
    value: (T) -> Number?,
    modifier: Modifier = Modifier,
    xAxis: ChartAxis? = ChartAxis(),
    yAxis: ChartAxis? = ChartAxis(),
    scale: ChartColorScale = ChartColorScale(),
    plainColumns: Set<Any> = emptySet(),
    labels: ChartDataLabels? = null,
    legend: ChartLegend? = ChartLegend(),
    tooltip: ChartTooltip? = ChartTooltip(),
    export: ChartExport? = null,
    empty: (@Composable () -> Unit)? = null,
    state: ChartState = rememberChartState(),
    description: String? = null,
    onSelect: ((ChartPoint) -> Unit)? = null,
    style: ChartStyle? = null,
    colors: ChartColors? = null,
    tagKey: String? = null
) {
    val tag = rememberPantrixTestTag("Heatmap", tagKey = tagKey)
    val resolved = PantrixTheme.style(ChartStyle, style)
    val paint = colors.orTheme()
    val patterns = resolved.drawsPatterns()
    val look = remember(resolved, paint, tag, patterns) { ChartLook(resolved, paint, tag, patterns = patterns) }
    val strings = PantrixTheme.strings
    val model = remember(data, x, y, value) { heatmapModel(data, x, y, value) }
    val words = remember(strings, xAxis, yAxis, tooltip?.format, labels) {
        HeatmapWords(strings, xAxis, yAxis, tooltip?.format, labels)
    }
    val parts = remember(model, scale, look, words, plainColumns) {
        HeatmapParts(model, scale, look, words, plainColumns)
    }
    val named = remember(model, words) { model.rows.map { words.name(it, yAxis) } }
    TileBox(
        parts = parts,
        frame = TileFrame(
            legend = legend,
            side = legend?.takeIf { model.filled.isNotEmpty() }?.let { shown ->
                { at -> HeatmapScaleBar(parts.shades, words::value, shown, at) }
            },
            tooltip = tooltip,
            component = "Heatmap",
            part = "Cell",
            empty = empty,
            export = export,
            pictured = legend?.takeIf { model.filled.isNotEmpty() }?.let {
                { writing -> HeatmapScalePicture(parts.shades, words::value, writing) }
            }
        ),
        state = state,
        description = description ?: strings.chartOf(named),
        onSelect = onSelect,
        modifier = modifier
    )
}
