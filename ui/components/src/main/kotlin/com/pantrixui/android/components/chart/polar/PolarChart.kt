package com.pantrixui.android.components.chart.polar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.chart.cartesian.BarSeries
import com.pantrixui.android.components.chart.cartesian.ChartAxes
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartParts
import com.pantrixui.android.components.chart.cartesian.ChartReading
import com.pantrixui.android.components.chart.cartesian.cartesianModel
import com.pantrixui.android.components.chart.cartesian.entries
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.RadialGrid
import com.pantrixui.android.components.chart.common.chartOf
import com.pantrixui.android.components.chart.common.drawsPatterns
import com.pantrixui.android.components.chart.common.orTheme
import com.pantrixui.android.components.chart.common.rememberChartState
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.radial.RadialBox
import com.pantrixui.android.components.chart.radial.RadialFrame
import com.pantrixui.android.foundation.date.LocalPantrixClock
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * One series of bars in a [PantrixPolarChart]: the rows it is read from, the sector each of them stands in and its
 * value there.
 *
 * ```
 * PolarSeries("north", "North", months, x = { it.name }, y = { it.north })
 * ```
 *
 * [x] says which sector a row stands in: a name, a month, anything that is equal to itself; the chart writes it
 * with its axis' `label`, and as it writes itself where that is left out. [y] is the row's value, and null where it
 * has none: a row with no value has no bar. A value that is no number, or has no end, is taken as none.
 *
 * Two series are the same series where everything they were built from is the same, the two functions among them.
 *
 * @param T what a row is.
 * @property key What tells the series from the others of its chart, and stays the same while its values change:
 *   what the legend keeps a hidden series by, what a selection names, and what an event reports. Written as a test
 *   tag's key is, in small letters and digits.
 * @property name What the series is called: in the legend, in the tooltip and to a screen reader.
 * @property data The rows.
 * @property x The sector a row stands in.
 * @property y A row's value, or null where it has none.
 * @property color The colour the series is drawn in. Left out, it is the theme's chart colour for its place among
 *   the series of the chart: the first of them for the first.
 * @property stack What the series is stacked with. The series that name the same stack share one bar in each
 *   sector, each further out than the one before it. Null, a series has a bar of its own beside the others'.
 * @property pattern The texture its bars are drawn with besides its colour. Null, none, and where the chart's
 *   patterns are on (`ChartStyle.patterns`), its turn by its place among the chart's series.
 * @property fillAlpha How much of its colour its bars are filled with: nought to one, all of it by default. Less
 *   lets the rings behind its bars show through them; the legend and the tooltip keep the whole colour.
 */
@Immutable
@Suppress("LongParameterList") // One series in one call: all but its key, its name and its rows are options.
public class PolarSeries<T>(
    public val key: String,
    public val name: String,
    public val data: List<T>,
    public val x: (T) -> Any,
    public val y: (T) -> Number?,
    public val color: Color = Color.Unspecified,
    public val stack: String? = null,
    public val pattern: ChartPattern? = null,
    public val fillAlpha: Float = 1f
) {
    init {
        require(fillAlpha in 0f..1f) { "A series' bars are filled with none of its colour to all of it: $fillAlpha" }
    }

    /** The series as a chart with places has it: bars, side by side or in a stack. */
    internal fun asBars(): BarSeries<T> = BarSeries(key, name, data, x, y, color, stack = stack, pattern = pattern)

    /** Everything a series is: two that agree in all of it are one series. */
    private val all: List<Any?> get() = listOf(key, name, data, x, y, color, stack, pattern, fillAlpha)

    override fun equals(other: Any?): Boolean = this === other || (other is PolarSeries<*> && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String = "PolarSeries(key=$key, name=$name, points=${data.size})"
}

/**
 * A polar chart: bars set out round a middle, each as long from the middle out as its value: a rose. It suits what
 * comes round again, the hours of a day, the months of a year, the points of a compass, and what is to be compared
 * at a glance by how far each reaches.
 *
 * The chart is given its [series], and each of them carries its own rows: the sector a row stands in and its value
 * there. The chart sets out every sector any of them names, in the order they are first named, clockwise from
 * twelve o'clock, each an equal part of the turn. The bars of several series stand side by side in a sector, and
 * the series that name the same `stack` share one bar there. One axis of values goes out from the middle: from
 * nought, unless the axis says otherwise, to a round number over the most of the values. Its rings are round, as
 * the ends of the bars are that are read against them; with a [grid] of polygons they are straight from one
 * sector's side to the next, and so are the bars' ends. With a [hole] the bars start from a ring, and the shortest
 * of them still shows.
 *
 * Around the bars stand the parts a chart with places has, each given by what describes it and taken away by
 * `null`: the two axes, the [legend], which lists the series and takes one out of the chart when its entry is
 * pressed, and the [tooltip], which shows the values in the sector that is pointed at.
 *
 * **Pointing at a sector.** A pointer over a sector points at it; a finger does by a tap, and a tap on the sector
 * it points at lets go of it. With the keyboard the chart is one stop for Tab: the arrows go from sector to sector
 * round the chart, and past the last to the first again, Home and End to the first and the last, and Escape lets
 * go. Where the tooltip tells the series apart, the arrows up and down go from one series' bar to the next. The
 * sector is shaded, the tooltip shown for it, and it is told to [state]. A press, Enter or Space on it calls
 * [onSelect].
 *
 * **To a screen reader** the chart is its [description], then each sector with the values the series have there, in the
 * sectors' order; the legend's entries are switches. What the keys go to is said as they go to it.
 *
 * **Its size.** The chart is as wide as it is given room. A height on its modifier is the whole chart's, the
 * legend's with it; given none, it is as tall as the chart's style says and a legend above or under it adds its
 * own. The rose is the largest that has room in what the legend leaves, with the sectors' names about it.
 *
 * The chart turns the same way in a language read from the right; its legend and its tooltip follow the reading
 * direction.
 *
 * ```
 * PantrixPolarChart(
 *     series = listOf(PolarSeries("visits", "Visits", hours, x = { it.hour }, y = { it.visits })),
 *     hole = 0.3f,
 *     description = "Visits by the hour of the day",
 *     tagKey = "hours"
 * )
 * ```
 *
 * @param series the series, in the order they are drawn and listed. Their keys tell them apart, and two with one
 *   key are refused.
 * @param modifier the chart's modifier. A height here is the chart's, the legend's with it.
 * @param hole how much of the chart's radius is cut out of its middle: nought for bars that start at the middle. No
 *   more than nine tenths.
 * @param xAxis the sectors: whether their names are written about the chart (`labels`), how a name is written
 *   (`label`), and whether a line is drawn between one sector and the next (`line`). `null` draws nothing of them.
 * @param yAxis the axis of the values, out from the chart's middle: its ends, about how many values it marks, how
 *   a value is written, whether the marked values are written (`labels`) and whether a ring is drawn at each
 *   (`grid`). It starts at nought unless `startFromZero` or `min` says otherwise. `null` draws nothing of it.
 * @param grid how the rings are drawn: round, or straight from one side of a sector to the next, a web, whose bars
 *   end straight on its lines and are read against them. A chart of fewer than three sectors has round rings
 *   either way.
 * @param legend where the names of the series stand. `null` shows none.
 * @param tooltip what is shown for the sector that is pointed at. `null` shows none.
 * @param export what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the
 *   chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such
 *   button.
 * @param empty what the chart shows while it has no value to draw, in the place of the theme's words for it ("No
 *   data"), which a screen reader is then not told either. `null` writes the words.
 * @param state what the reader has hidden and what they point at: the chart's own where none is given.
 * @param description what the chart shows, in a few words, for a screen reader: the first thing it says of the
 *   chart. Left out, the chart is announced by the names of its series.
 * @param onSelect called with the value that is pressed: the one pointed at, or of the series whose bar is nearest
 *   the press where the sector's values are pointed at together.
 * @param style this chart's own geometry: the fields set here, with the theme's for the rest.
 * @param colors this chart's own colours, where they are not the theme's.
 * @param tagKey the chart's automation key: the chart is `PolarChart_<tagKey>`, its plot `PolarChart_<tagKey>.Plot`,
 *   a sector of it `PolarChart_<tagKey>.Point_<number>` counted from one, the legend's entry of a series
 *   `PolarChart_<tagKey>.Legend_<series' key>` and the tooltip `PolarChart_<tagKey>.Tooltip`. A press on a value is
 *   reported as a `PolarChart` `select` event with the series' key, and a press on a legend's entry as a `toggle`
 *   event with the key and whether the series is shown. Nothing of the values is reported.
 */
@PantrixComponent(
    name = "PolarChart",
    category = "chart",
    description = "Bars set out round a middle, each as long from the middle out as its value, side by side or " +
        "stacked, with a legend that takes series out and brings them back, a tooltip for the sector pointed at, " +
        "and every sector reachable by keys and by a screen reader.",
    keywords = ["polar area", "rose chart", "nightingale", "radial bar", "coxcomb"]
)
@PantrixExample(
    title = "The hours of a day",
    code = """
PantrixPolarChart(
    series = listOf(
        PolarSeries("visits", stringResource(R.string.visits), hours, x = { it.hour }, y = { it.visits })
    ),
    hole = 0.3f,
    description = stringResource(R.string.visits_by_hour),
    tagKey = "hours"
)
"""
)
@PantrixExample(
    title = "Two series stacked in each sector",
    code = """
PantrixPolarChart(
    series = listOf(
        PolarSeries("new", stringResource(R.string.new_visitors), months, { it.name }, { it.new }, stack = "all"),
        PolarSeries("back", stringResource(R.string.returning), months, { it.name }, { it.back }, stack = "all")
    ),
    tagKey = "visitors"
)
"""
)
@Composable
public fun PantrixPolarChart(
    series: List<PolarSeries<*>>,
    modifier: Modifier = Modifier,
    hole: Float = 0f,
    xAxis: ChartAxis? = ChartAxis(),
    yAxis: ChartAxis? = ChartAxis(),
    grid: RadialGrid = RadialGrid.Circle,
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
    require(hole in 0f..MOST_HOLE) { "A polar chart's hole is from nought to nine tenths of its radius: $hole" }
    val tag = rememberPantrixTestTag("PolarChart", tagKey = tagKey)
    val resolved = PantrixTheme.style(ChartStyle, style)
    val paint = colors.orTheme()
    val patterns = resolved.drawsPatterns()
    val look = remember(resolved, paint, tag, patterns) { ChartLook(resolved, paint, tag, patterns = patterns) }
    val strings = PantrixTheme.strings
    val model = remember(series) { cartesianModel(series.map { it.asBars() }) }
    val fills = remember(series) { series.associate { it.key to it.fillAlpha } }
    val utcOffset = LocalPantrixClock.current.utcOffset
    val reading = remember(model, xAxis, yAxis, tooltip?.format, strings, utcOffset) {
        ChartReading(model, xAxis, yAxis, null, tooltip?.format, strings, utcOffset = utcOffset)
    }
    val shown = remember(model, state.hidden) { model.shown(state.hidden) }
    val chart = remember(model, shown, reading, look) { ChartParts(model, shown, reading, look) }
    val entries = legend?.takeIf { it.always || model.runs.size > 1 }?.let {
        remember(model, state.hidden, look) { model.entries(state.hidden, look) }
    }
    val axes = remember(xAxis, yAxis) { ChartAxes(xAxis, yAxis) }
    RadialBox(
        chart = chart,
        frame = RadialFrame(
            axes = axes,
            legend = legend.takeIf { entries != null },
            tooltip = tooltip,
            hole = hole,
            round = grid == RadialGrid.Circle,
            component = "PolarChart",
            empty = empty,
            export = export
        ),
        entries = entries.orEmpty(),
        state = state,
        description = description ?: strings.chartOf(model.runs.map { it.series.name }),
        onSelect = onSelect,
        modifier = modifier
    ) { drawn -> drawPolar(drawn, fills, round = grid == RadialGrid.Circle) }
}

/** The most of a polar chart's radius that its hole takes: bars shorter than a tenth of it are no chart. */
private const val MOST_HOLE = 0.9f
