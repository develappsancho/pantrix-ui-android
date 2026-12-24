package com.pantrixui.android.components.chart.range

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartMark
import com.pantrixui.android.components.chart.cartesian.ChartOrientation
import com.pantrixui.android.components.chart.cartesian.FILL_TINT
import com.pantrixui.android.components.chart.cartesian.PantrixChart
import com.pantrixui.android.components.chart.cartesian.RangeKind
import com.pantrixui.android.components.chart.cartesian.RangeSeries
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartCurve
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.common.rememberChartState
import com.pantrixui.android.components.chart.export.ChartExport

/**
 * A chart of what lies between two values at each place: the coldest and the warmest of a day, the least and the
 * most a price went to, the hours a shift starts and ends at.
 *
 * It is a [PantrixChart] with one [RangeSeries], written shorter: it does everything a chart does. As an
 * [Area][RangeKind.Area] the range is a band from place to place between two lines; as a [Bar][RangeKind.Bar] it is
 * a bar at each place, from the one value to the other. A band with a line over it, a forecast within the bounds it
 * is trusted within, or two ranges in one chart, is a [PantrixChart] given the series for it. Where the [orientation]
 * is horizontal the places go down the chart's side, one under the other, and the ranges along it: the shifts of a
 * timetable.
 *
 * Its axis of values does not start at nought unless the axis says so: nothing of a range stands on nought, and
 * what is read is how far apart its two values are and where they lie. A row with no [low] or no [high] has
 * neither.
 *
 * The tooltip and a screen reader are given both values with a dash between them. A press is handed the higher as
 * the point's `value` and the lower as its `from`.
 *
 * ```
 * PantrixRangeChart(
 *     data = days,
 *     x = { it.name },
 *     low = { it.coldest },
 *     high = { it.warmest },
 *     name = "Temperature",
 *     tagKey = "temperature"
 * )
 * ```
 *
 * @param data the rows.
 * @param x where a row stands along the chart: a name, a day, anything that is equal to itself.
 * @param low a row's lower value, or null where it has none.
 * @param high a row's higher value, or null where it has none.
 * @param name what the two values are of: what the tooltip calls them, and a screen reader the chart where it has
 *   no [description].
 * @param modifier the chart's modifier. A height here is the chart's.
 * @param kind whether the range is a band from place to place or a bar at each place.
 * @param curve how the two lines of a band go from a point to the next. A bar has no line.
 * @param lines whether the two lines of a band are drawn, or the tint between them alone.
 * @param dash whether the two lines are drawn whole, in dashes or in dots. `null` draws them whole, and dashed where
 *   the chart's patterns are on (`ChartStyle.patterns`).
 * @param marker the mark drawn on each point of the two lines. None by default.
 * @param fillAlpha how much of the range's colour the tint between the lines has, from none to all of it. Left
 *   out, about a sixth.
 * @param pattern the texture the band or the bars are drawn with besides their colour. `null` draws none, and
 *   where the chart's patterns are on, none too: a chart of one range has nothing to tell it from.
 * @param color the colour the range is drawn in. Left out, it is the first of the chart's colours.
 * @param orientation which way the places go: along the chart's foot, with the range up it, or down its side, with the
 *   range along it.
 * @param labels the two values written at the range's ends, the higher over it and the lower under it, where they
 *   have room. `null` writes none.
 * @param xAxis the axis of the places, under the chart, or beside it where the places go down its side. `null` draws
 *   nothing of it.
 * @param yAxis the axis of the values, beside the chart, or under it where the places go down its side. `null` draws
 *   nothing of it.
 * @param marks the lines and the bands drawn in the plot besides the range: a limit, a stretch of places.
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
 * @param onSelect called with the range that is pressed.
 * @param style this chart's own geometry.
 * @param colors this chart's own colours, where they are not the theme's.
 * @param tagKey the chart's automation key. The chart is tagged as the [PantrixChart] it is, `Chart_<tagKey>`, and
 *   its parts and events are that chart's; its one series has the key `range`.
 */
@PantrixComponent(
    name = "RangeChart",
    category = "chart",
    description = "What lies between two values at each place, as a band between two lines or as a bar from the " +
        "one to the other: the least and the most of a day, the bounds of a forecast. The short way to a chart of " +
        "one range.",
    keywords = ["band chart", "range bar", "min max", "error band", "high low", "floating bar"]
)
@PantrixExample(
    title = "The coldest and the warmest of each day, as a band",
    code = """
PantrixRangeChart(
    data = days,
    x = { it.name },
    low = { it.coldest },
    high = { it.warmest },
    name = stringResource(R.string.temperature),
    curve = ChartCurve.Smooth,
    description = stringResource(R.string.temperature_of_the_week),
    tagKey = "temperature"
)
"""
)
@PantrixExample(
    title = "The hours each shift starts and ends at, as bars with their values",
    code = """
PantrixRangeChart(
    data = shifts,
    x = { it.team },
    low = { it.start },
    high = { it.end },
    name = stringResource(R.string.hours),
    kind = RangeKind.Bar,
    labels = ChartDataLabels(),
    tagKey = "shifts"
)
"""
)
@Composable
public fun <T> PantrixRangeChart(
    data: List<T>,
    x: (T) -> Any,
    low: (T) -> Number?,
    high: (T) -> Number?,
    name: String,
    modifier: Modifier = Modifier,
    kind: RangeKind = RangeKind.Area,
    curve: ChartCurve = ChartCurve.Linear,
    lines: Boolean = true,
    dash: ChartDash? = null,
    marker: ChartMarker = ChartMarker.None,
    fillAlpha: Float = FILL_TINT,
    pattern: ChartPattern? = null,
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
    val series = remember(
        data,
        x,
        low,
        high,
        name,
        kind,
        curve,
        lines,
        dash,
        marker,
        fillAlpha,
        pattern,
        color,
        labels
    ) {
        val range = RangeSeries(
            key = RANGE,
            name = name,
            data = data,
            x = x,
            low = low,
            high = high,
            color = color,
            kind = kind,
            curve = curve,
            lines = lines,
            dash = dash,
            marker = marker,
            fillAlpha = fillAlpha,
            labels = labels,
            pattern = pattern
        )
        listOf(range)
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
private const val RANGE = "range"
