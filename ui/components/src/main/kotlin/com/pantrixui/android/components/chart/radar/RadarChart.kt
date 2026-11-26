package com.pantrixui.android.components.chart.radar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.chart.cartesian.ChartAxes
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartParts
import com.pantrixui.android.components.chart.cartesian.ChartReading
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.cartesian.cartesianModel
import com.pantrixui.android.components.chart.cartesian.entries
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartFill
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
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
 * How the rings of a [PantrixRadarChart] are drawn: the lines that mark its values about its middle.
 */
public enum class RadarGrid {
    /** Straight from one spoke to the next: a web. */
    Polygon,

    /** Round. */
    Circle
}

/**
 * One web of a [PantrixRadarChart]: the rows it is read from, the spoke each of them stands on and its value there.
 *
 * ```
 * RadarSeries("ada", "Ada", skills, x = { it.skill }, y = { it.ada })
 * ```
 *
 * [x] says which spoke a row stands on: a name, anything that is equal to itself; the chart writes it with its
 * axis' `label`, and as it writes itself where that is left out. [y] is the row's value there, and null where it
 * has none: the web goes from the value before it straight to the one after. A value that is no number, or has no
 * end, is taken as none.
 *
 * Two series are the same series where everything they were built from is the same, the two functions among them.
 *
 * @param T what a row is.
 * @property key What tells the series from the others of its chart, and stays the same while its values change:
 *   what the legend keeps a hidden series by, what a selection names, and what an event reports. Written as a test
 *   tag's key is, in small letters and digits.
 * @property name What the series is called: in the legend, in the tooltip and to a screen reader.
 * @property data The rows.
 * @property x The spoke a row stands on.
 * @property y A row's value, or null where it has none.
 * @property color The colour the series is drawn in. Left out, it is the theme's chart colour for its place among
 *   the series of the chart: the first of them for the first.
 * @property filled Whether the web is filled with a share of its colour, or is its outline alone.
 * @property marker What marks each of its values. Shapes tell series apart where colours alone would not.
 * @property dash Whether its outline is drawn whole, in dashes or in dots: what a target is told from what was
 *   measured by. Null, whole, and where the chart's patterns are on (`ChartStyle.patterns`), as its turn among the
 *   chart's series says.
 * @property pattern The texture its fill is hatched with besides its colour, where it is filled. Null, none, and
 *   where the chart's patterns are on, its turn among the chart's series.
 * @property fillAlpha How much of its colour the web is filled with, where it is filled: nought to one. At a fifth,
 *   the default, webs that lie over each other show through each other; more sets a web apart from the rest. Every
 *   fill still lies under every outline.
 */
@Immutable
@Suppress("LongParameterList") // One series in one call: all but its key, its name and its rows are options.
public class RadarSeries<T>(
    public val key: String,
    public val name: String,
    public val data: List<T>,
    public val x: (T) -> Any,
    public val y: (T) -> Number?,
    public val color: Color = Color.Unspecified,
    public val filled: Boolean = true,
    public val marker: ChartMarker = ChartMarker.Circle,
    public val dash: ChartDash? = null,
    public val pattern: ChartPattern? = null,
    public val fillAlpha: Float = 0.2f
) {
    init {
        require(fillAlpha in 0f..1f) { "A web is filled with none of its colour to all of it: $fillAlpha" }
    }

    /** The series as a chart with places has it: a line through its values, filled or not. */
    internal fun asLine(): LineSeries<T> = LineSeries(
        key = key,
        name = name,
        data = data,
        x = x,
        y = y,
        color = color,
        fill = if (filled) ChartFill.Solid else ChartFill.None,
        marker = marker,
        dash = dash,
        pattern = pattern
    )

    /** Everything a series is: two that agree in all of it are one series. */
    private val all: List<Any?> get() = listOf(key, name, data, x, y, color, filled, marker, dash, pattern, fillAlpha)

    override fun equals(other: Any?): Boolean = this === other || (other is RadarSeries<*> && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String = "RadarSeries(key=$key, name=$name, points=${data.size})"
}

/**
 * A radar chart: several measures of one thing set out on spokes about a middle, and joined into a web, so that its
 * shape is read at a glance and two things are told apart by theirs. The skills of two people, a product against
 * its rival, this year against the last.
 *
 * The chart is given its [series], and each of them carries its own rows: the spoke a row stands on and its value
 * there. The chart sets out every spoke any of them names, in the order they are first named, clockwise from twelve
 * o'clock. All the spokes are read by one axis of values, which goes out from the middle: from nought, unless the
 * axis says otherwise, to a round number over the most of the values.
 *
 * Around the webs stand the parts a chart with places has, each given by what describes it and taken away by
 * `null`: the two axes, the [legend], which lists the series and takes one out of the chart when its entry is
 * pressed, and the [tooltip], which shows the values at the spoke that is pointed at.
 *
 * **Pointing at a spoke.** A pointer over the chart points at the spoke nearest it; a finger does by a tap, and a
 * tap on the spoke it points at lets go of it. With the keyboard the chart is one stop for Tab: the arrows go from
 * spoke to spoke round the chart, and past the last to the first again, Home and End to the first and the last, and
 * Escape lets go. Where the tooltip tells the series apart, the arrows up and down go from one series' value to the
 * next. The spoke is marked, the tooltip shown for it, and it is told to [state]. A press, Enter or Space on it
 * calls [onSelect].
 *
 * **To a screen reader** the chart is its [description], then each spoke with the values the series have there, in
 * the spokes' order; the legend's entries are switches.
 *
 * **Its size.** The chart is as wide as it is given room. A height on its modifier is the whole chart's, the
 * legend's with it; given none, it is as tall as the chart's style says and a legend above or under it adds its
 * own. The web is the largest that has room in what the legend leaves, with the spokes' names about it.
 *
 * The chart turns the same way in a language read from the right; its legend and its tooltip follow the reading
 * direction.
 *
 * ```
 * PantrixRadarChart(
 *     series = listOf(
 *         RadarSeries("ada", "Ada", skills, x = { it.skill }, y = { it.ada }),
 *         RadarSeries("lin", "Lin", skills, x = { it.skill }, y = { it.lin })
 *     ),
 *     yAxis = ChartAxis(max = 10.0),
 *     description = "Skills of Ada and Lin",
 *     tagKey = "skills"
 * )
 * ```
 *
 * @param series the series, in the order they are drawn and listed: a later one is drawn over an earlier. Their
 *   keys tell them apart, and two with one key are refused.
 * @param modifier the chart's modifier. A height here is the chart's, the legend's with it.
 * @param xAxis the spokes: whether their names are written about the chart (`labels`), how a name is written
 *   (`label`), and whether the spokes are drawn (`line`). `null` draws nothing of them.
 * @param yAxis the axis of the values, out from the chart's middle: its ends, about how many values it marks, how
 *   a value is written, whether the marked values are written (`labels`) and whether a ring is drawn at each
 *   (`grid`). It starts at nought unless `startFromZero` or `min` says otherwise. `null` draws nothing of it.
 * @param grid whether a ring goes straight from spoke to spoke, as a web, or round.
 * @param legend where the names of the series stand. `null` shows none.
 * @param tooltip what is shown for the spoke that is pointed at. `null` shows none.
 * @param empty what the chart shows while it has no value to draw, in the place of the theme's words for it ("No
 *   data"), which a screen reader is then not told either. `null` writes the words.
 * @param state what the reader has hidden and what they point at: the chart's own where none is given.
 * @param description what the chart shows, in a few words, for a screen reader: the first thing it says of the
 *   chart. Left out, the chart is announced by the names of its series.
 * @param onSelect called with the value that is pressed: the one pointed at, or of the series nearest the press
 *   where the spoke's values are pointed at together.
 * @param style this chart's own geometry: the fields set here, with the theme's for the rest.
 * @param colors this chart's own colours, where they are not the theme's.
 * @param export what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the
 *   chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such
 *   button.
 * @param tagKey the chart's automation key: the chart is `RadarChart_<tagKey>`, its plot `RadarChart_<tagKey>.Plot`,
 *   a spoke of it `RadarChart_<tagKey>.Point_<number>` counted from one, the legend's entry of a series
 *   `RadarChart_<tagKey>.Legend_<series' key>` and the tooltip `RadarChart_<tagKey>.Tooltip`. A press on a value is
 *   reported as a `RadarChart` `select` event with the series' key, and a press on a legend's entry as a `toggle`
 *   event with the key and whether the series is shown. Nothing of the values is reported.
 */
@PantrixComponent(
    name = "RadarChart",
    category = "chart",
    description = "Several measures of one thing on spokes about a middle, joined into a web, with a web for each " +
        "series, a legend that takes series out and brings them back, a tooltip for the spoke pointed at, and " +
        "every spoke reachable by keys and by a screen reader.",
    keywords = ["spider chart", "web chart", "star chart", "polar line", "skills chart"]
)
@PantrixExample(
    title = "Two people's skills",
    code = """
PantrixRadarChart(
    series = listOf(
        RadarSeries("ada", "Ada", skills, x = { it.skill }, y = { it.ada }),
        RadarSeries("lin", "Lin", skills, x = { it.skill }, y = { it.lin })
    ),
    yAxis = ChartAxis(max = 10.0),
    description = stringResource(R.string.skills_of_the_team),
    tagKey = "skills"
)
"""
)
@PantrixExample(
    title = "A target as a dashed outline, on round rings",
    code = """
PantrixRadarChart(
    series = listOf(
        RadarSeries("now", stringResource(R.string.now), scores, x = { it.area }, y = { it.now }),
        RadarSeries(
            key = "target",
            name = stringResource(R.string.target),
            data = scores,
            x = { it.area },
            y = { it.target },
            filled = false,
            marker = ChartMarker.None,
            dash = ChartDash.Dashed
        )
    ),
    grid = RadarGrid.Circle,
    tagKey = "scores"
)
"""
)
@Composable
public fun PantrixRadarChart(
    series: List<RadarSeries<*>>,
    modifier: Modifier = Modifier,
    xAxis: ChartAxis? = ChartAxis(),
    yAxis: ChartAxis? = ChartAxis(),
    grid: RadarGrid = RadarGrid.Polygon,
    legend: ChartLegend? = ChartLegend(),
    tooltip: ChartTooltip? = ChartTooltip(),
    empty: (@Composable () -> Unit)? = null,
    state: ChartState = rememberChartState(),
    description: String? = null,
    onSelect: ((ChartPoint) -> Unit)? = null,
    style: ChartStyle? = null,
    colors: ChartColors? = null,
    export: ChartExport? = null,
    tagKey: String? = null
) {
    val tag = rememberPantrixTestTag("RadarChart", tagKey = tagKey)
    val resolved = PantrixTheme.style(ChartStyle, style)
    val paint = colors.orTheme()
    val patterns = resolved.drawsPatterns()
    val look = remember(resolved, paint, tag, patterns) { ChartLook(resolved, paint, tag, patterns = patterns) }
    val strings = PantrixTheme.strings
    val model = remember(series) { cartesianModel(series.map { it.asLine() }) }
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
            hole = 0f,
            round = grid == RadarGrid.Circle,
            component = "RadarChart",
            empty = empty,
            export = export
        ),
        entries = entries.orEmpty(),
        state = state,
        description = description ?: strings.chartOf(model.runs.map { it.series.name }),
        onSelect = onSelect,
        modifier = modifier
    ) { drawn -> drawRadar(drawn, fills) }
}
