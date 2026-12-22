package com.pantrixui.android.components.chart.heatmap

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.chart.cartesian.ChartAxis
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
 * How a [PantrixHeatmap] turns a value into a shade: the two ends of its scale, how many shades it has, and its
 * colours. A [PantrixTreemap][com.pantrixui.android.components.chart.treemap.PantrixTreemap] given one shades its
 * tiles by it.
 *
 * ```
 * HeatmapScale(min = 0.0, max = 100.0, steps = 5)
 * HeatmapScale(low = Color(0xFFFFF3B0), color = Color(0xFFB3261E))
 * ```
 *
 * A cell is drawn in [color], the more of it the further its value is along the scale: a little of it for the
 * least, and all of it for the most. The colour lies on what the chart stands on, so that a scale reads in a light
 * theme and in a dark one. Given a [low] colour, the scale goes from it to [color] instead: the two are mixed in
 * Oklab, where each step along looks as large as the next, and the least is drawn in [low] itself. Such a scale is
 * the same in a light theme and a dark one: the two colours are the caller's to choose for both. A value under
 * [min] is drawn as the least, and one over [max] as the most.
 *
 * Two scales are the same where all six are.
 *
 * @property min The value the lightest shade stands for. Left out, it is the least of the chart's values.
 * @property max The value the full colour stands for. Left out, it is the most of them.
 * @property steps How many shades the scale has: with five, the scale is cut into five even ranges and every value
 *   of a range has that range's shade. Nought, every value has a shade of its own.
 * @property color The colour of the most. Left out, it is the first of the theme's chart colours.
 * @property low The colour of the least. Left out, the least is a little of [color] on what the chart stands on.
 * @property bands Ranges of a colour and a name each, in place of the shades: on target, watch, breach. A value has
 *   the colour of the last band whose [HeatmapBand.from] it reaches, and of the first where it reaches none, and the
 *   legend writes each band's name by its colour. Given bands, the five above say nothing. Empty for the shades.
 */
@Immutable
public class HeatmapScale(
    public val min: Double? = null,
    public val max: Double? = null,
    public val steps: Int = 0,
    public val color: Color = Color.Unspecified,
    public val low: Color = Color.Unspecified,
    public val bands: List<HeatmapBand> = emptyList()
) {
    init {
        require(steps >= 0) { "A scale has no fewer shades than none: $steps" }
        require(min == null || max == null || min < max) { "A scale goes from its least up to its most: $min to $max" }
        require(listOfNotNull(min, max).all(Double::isFinite)) { "A scale ends at a number: $min to $max" }
        require(bands.zipWithNext().all { (one, next) -> one.from < next.from }) {
            "A scale's bands go up from one to the next: ${bands.map { it.from }}"
        }
    }

    private val all: List<Any?> get() = listOf(min, max, steps, color, low, bands)

    override fun equals(other: Any?): Boolean = this === other || (other is HeatmapScale && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String =
        "HeatmapScale(min=$min, max=$max, steps=$steps, color=$color, low=$low, bands=$bands)"
}

/**
 * A range of a [HeatmapScale] cut into bands: the values from [from] up to the next band's, in [color], called
 * [name] in the legend. A band's colour is the caller's to choose for the light theme and the dark one, as a
 * project's state is drawn: on target in the success role, watch in the warning role, breach in the danger role.
 *
 * ```
 * HeatmapScale(
 *     bands = listOf(
 *         HeatmapBand(from = 0.0, color = colors.success.container, name = "On target"),
 *         HeatmapBand(from = 0.95, color = colors.warning.container, name = "Watch"),
 *         HeatmapBand(from = 0.99, color = colors.danger.container, name = "Breach")
 *     )
 * )
 * ```
 *
 * @property from The least value of the band.
 * @property color What a cell of the band is filled with.
 * @property name What the legend calls the band.
 */
@Immutable
public class HeatmapBand(
    public val from: Double,
    public val color: Color,
    public val name: String
) {
    init {
        require(from.isFinite()) { "A band starts at a number: $from" }
    }

    override fun equals(other: Any?): Boolean =
        this === other || (other is HeatmapBand && from == other.from && color == other.color && name == other.name)

    override fun hashCode(): Int = listOf(from, color, name).hashCode()

    override fun toString(): String = "HeatmapBand(from=$from, color=$color, name=$name)"
}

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
 * **To a screen reader** the chart is its [description], then each cell with its column, its row and its value,
 * row after row. A chart of more than two hundred cells is told by its description alone.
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
 * @param T what a datum is.
 * @param data the data, a datum for each cell that has a value.
 * @param x the column a datum stands in: a name, an hour, anything that is equal to itself.
 * @param y its row, in the same way.
 * @param value its value, or null where it has none.
 * @param modifier the chart's modifier. A height here is the chart's, the scale's with it.
 * @param xAxis the columns: whether their names are written under the cells (`labels`) and how a name is written
 *   (`label`). Nothing else of it is read. `null` writes none.
 * @param yAxis the rows: whether their names are written beside the cells, and how. `null` writes none.
 * @param scale how a value becomes a shade.
 * @param labels the values written in the cells, each in the one of black and white that reads better on its
 *   shade, where the cell has room for it. `null` writes none.
 * @param legend where the scale of shades stands. `null` shows none. A scale has nothing to take out of the chart:
 *   only where it stands is read.
 * @param tooltip what is shown for the cell that is pointed at: its column as the heading, and under it its row
 *   and its value, written as `format` says. A cell has no place to share and no line through it: `shared` and
 *   `crosshair` are not read. `null` shows none.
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
 * @param export what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the
 *   chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such
 *   button. The scale of shades stands under the cells in the file.
 * @param plainColumns the columns whose cells are not shaded, as [x] names them: a figure that is no part of the
 *   scale, as how large each cohort of a retention grid was. Their cells stand on what the chart stands on, with their
 *   values written in them whether the chart writes its values or not, and their values are left out of the scale's
 *   least and most.
 * @param tagKey the chart's automation key: the chart is `Heatmap_<tagKey>`, its cells together
 *   `Heatmap_<tagKey>.Plot`, a cell `Heatmap_<tagKey>.Cell_<number>`, counted from one row after row among the
 *   cells that are filled, the scale `Heatmap_<tagKey>.Legend` and the tooltip `Heatmap_<tagKey>.Tooltip`. A press
 *   on a cell is reported as a `Heatmap` `select` event with the datum's number. Nothing of the values is
 *   reported.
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
    scale = HeatmapScale(min = 0.0, max = 100.0, steps = 5),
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
    scale: HeatmapScale = HeatmapScale(),
    labels: ChartDataLabels? = null,
    legend: ChartLegend? = ChartLegend(),
    tooltip: ChartTooltip? = ChartTooltip(),
    empty: (@Composable () -> Unit)? = null,
    state: ChartState = rememberChartState(),
    description: String? = null,
    onSelect: ((ChartPoint) -> Unit)? = null,
    style: ChartStyle? = null,
    colors: ChartColors? = null,
    export: ChartExport? = null,
    plainColumns: Set<Any> = emptySet(),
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
