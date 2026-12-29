package com.pantrixui.android.components.chart.cartesian

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartDecimation
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLegendEntries
import com.pantrixui.android.components.chart.common.ChartLegendPosition
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.ChartWriting
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.common.ExportButton
import com.pantrixui.android.components.chart.common.LegendEntry
import com.pantrixui.android.components.chart.common.TOOL_GAP
import com.pantrixui.android.components.chart.common.ValuesInMotion
import com.pantrixui.android.components.chart.common.chartOf
import com.pantrixui.android.components.chart.common.checkChartContrast
import com.pantrixui.android.components.chart.common.drawsPatterns
import com.pantrixui.android.components.chart.common.orTheme
import com.pantrixui.android.components.chart.common.rememberChartReport
import com.pantrixui.android.components.chart.common.rememberChartState
import com.pantrixui.android.components.chart.common.rememberChartWriting
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.foundation.date.LocalPantrixClock
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * A chart of values along a run of places: lines and filled areas through the values each series has at each place,
 * and bars up to them, with an axis of the places under them and an axis of the values beside them.
 *
 * The chart is given its [series], and each of them carries its own rows: what the series is drawn from, where a row
 * stands and what its value is. The chart sets out every place any of them names, in the order they are first named.
 * Series of different kinds are drawn in one chart, a line over bars, and need not be read from the same rows. The
 * series that name the same `stack` stand on one another: as their values, or, as [stacking] says, as their shares
 * of what the stack comes to at each place, every stack as tall as every other.
 *
 * Around the series stand the chart's parts, each given by what describes it and taken away by `null`: the two
 * axes, the [legend] and the [tooltip]. Left as they are, the axes write the places and round values with lines
 * across the chart at them, the legend lists the series from the second on, and the tooltip shows the values at the
 * place that is pointed at.
 *
 * **A second axis of values.** A series that says it is read by the second axis is set out by a scale of its own,
 * written at the chart's other side: an amount and a share of it, a count and a price, in one chart. Its marks
 * stand on the first axis' lines, so that one grid serves both. Each value is written as its own axis writes it, in
 * the tooltip and to a screen reader too.
 *
 * **Ranges, steps and candles.** A [RangeSeries] has two values at each place and draws what lies between them,
 * as a band from place to place or as a bar that stands on no axis. A [WaterfallSeries] draws each of its values as
 * a step from where the one before it ended, and its totals on nought. A [CandlestickSeries] has four values at
 * each place: what it opened and closed at, and the highest and the lowest between.
 *
 * **Places that are moments.** Where every place of the chart is a `kotlin.time.Instant`, the places are set out
 * by time: in the order of time whatever the order of the rows, as far from each other as their moments are, so
 * that a day with no row is a gap. The axis is marked at round moments, hours, days, months, as many as have room,
 * and a place is written as a date. Both are read by the screen's clock ([LocalPantrixClock]) and written in the
 * theme's language,
 * unless the axis of places says otherwise by its `time`: see [ChartTime]. A name among the moments, and the
 * places are names again, at even steps. Places that are gapless stand at even steps all the same, with no gap for
 * the days a market is closed, and the axis is marked at the first place of each day, week or month.
 *
 * **Places that are numbers.** Numbers are names like any other, at even steps in the order the rows name them,
 * unless the axis of places is `numeric`: then the places are set out by their numbers, in their order and as far
 * apart as they are, the axis is marked at round numbers that have room, and a mark stands at any number.
 *
 * **Marks.** A line at a value or at a place, and a band between two, are drawn with the series for them to be read
 * by: a target, a limit, the weeks of a campaign. In a chart whose places are moments a mark stands at any moment,
 * a row's or not. See [ChartMark].
 *
 * **Pointing at a place.** A pointer over the chart points at the place nearest it; a finger does by a tap, or drawn
 * along the chart, and a tap on the place it points at lets go of it. With the keyboard the chart is one stop for
 * Tab: the arrows along the chart go from place to place, Home and End to the first and the last, and Escape lets
 * go. Where the tooltip tells the series apart, the arrows up and down go from one series' value to the next. The
 * place is marked, the tooltip shown for it, and it is told to [state]. A press, Enter or Space on it calls
 * [onSelect].
 *
 * **To a screen reader** the chart is its [description], then each place with the values the series have there, in the
 * places' order, which a finger also finds by touching the chart; the legend's entries are switches. A chart of more
 * than two hundred places is told by its description alone. What the keys go to is said as they go to it. Looked at
 * closer, the chart says which part of it is in view, and what is out of view is not read.
 *
 * **Its size.** The chart is as wide as it is given room. A height on its modifier is the whole chart's, the legend's
 * with it; given none, the plot is as tall as the chart's style says and a legend above or under it adds its own.
 * The places that have no room to be written are left out by a rule, every second, every third: the chart's values
 * stay where they are.
 *
 * In a language read from the right the places run from the right and the values are written at the right.
 *
 * ```
 * PantrixChart(
 *     series = listOf(
 *         LineSeries("visits", "Visits", days, x = { it.day }, y = { it.visits }),
 *         LineSeries("orders", "Orders", days, x = { it.day }, y = { it.orders }, dash = ChartDash.Dashed)
 *     ),
 *     modifier = Modifier.height(240.dp),
 *     description = "Visits and orders of the last thirty days",
 *     tagKey = "traffic"
 * )
 * ```
 *
 * @param series the series, in the order they are drawn and listed: a later one is drawn over an earlier. Their
 *   keys tell them apart, and two with one key are refused.
 * @param modifier the chart's modifier. A height here is the chart's, the legend's with it.
 * @param xAxis the axis of the places, under the chart, or beside it in a horizontal chart. `null` draws nothing of it.
 * @param yAxis the axis of the values, beside the chart, or under it in a horizontal chart. `null` draws nothing of it.
 * @param secondYAxis the second axis of the values, at the chart's other side, or over it in a horizontal chart:
 *   drawn where a series, or a mark at a value, is read by it, and not otherwise. `null` draws nothing of it, and
 *   what is read by it is set out by it all the same.
 * @param marks the lines and the bands drawn in the plot besides the series.
 * @param stacking how the series of a stack stand on one another: as their values, or as their shares of the stack.
 * @param orientation which way the places go: along the chart's foot, as columns, or down its side, as horizontal
 *   bars, each name written across in the room of a line. Horizontal, a chart that is looked at closer moves up and
 *   down its places, and its navigator stands beside the plot.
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
 * @param description what the chart shows, in a few words, for a screen reader: the first thing it says of the
 *   chart. Left out, the chart is announced by the names of its series.
 * @param onSelect called with the value that is pressed: the one pointed at, or of the series nearest the press
 *   where the place's values are pointed at together.
 * @param style this chart's own geometry: the fields set here, with the theme's for the rest.
 * @param colors this chart's own colours, where they are not the theme's.
 * @param tagKey the chart's automation key: the chart is `Chart_<tagKey>`, its plot `Chart_<tagKey>.Plot`, a place
 *   of it `Chart_<tagKey>.Point_<number>` counted from one, the legend's entry of a series
 *   `Chart_<tagKey>.Legend_<series' key>` and the tooltip `Chart_<tagKey>.Tooltip`. A press on a value is reported
 *   as a `Chart` `select` event with the series' key, and a press on a legend's entry as a `toggle` event with the
 *   key and whether the series is shown. Nothing of the values is reported.
 */
@PantrixComponent(
    name = "Chart",
    category = "chart",
    description = "Values along a run of places as lines, filled areas and bars, side by side or stacked, with " +
        "axes, a second axis of values, lines and bands to read the series by, values written at their marks, a " +
        "legend that takes series out and brings them back, a tooltip for the place pointed at, and every place " +
        "reachable by keys and by a screen reader.",
    keywords = ["graph", "plot", "combo chart", "time series", "axis chart", "mixed chart"]
)
@PantrixExample(
    title = "Two series read from the same rows",
    code = """
PantrixChart(
    series = listOf(
        LineSeries("visits", stringResource(R.string.visits), days, x = { it.day }, y = { it.visits }),
        LineSeries("orders", stringResource(R.string.orders), days, x = { it.day }, y = { it.orders })
    ),
    modifier = Modifier.height(240.dp),
    description = stringResource(R.string.traffic_of_the_month),
    tagKey = "traffic"
)
"""
)
@PantrixExample(
    title = "A filled area with its values written short, and no legend",
    code = """
val strings = PantrixTheme.strings
PantrixChart(
    series = listOf(
        LineSeries(
            key = "revenue",
            name = stringResource(R.string.revenue),
            data = months,
            x = { it.name },
            y = { it.revenue },
            curve = ChartCurve.Smooth,
            fill = ChartFill.Gradient
        )
    ),
    yAxis = ChartAxis(format = { strings.compact(it) }),
    legend = null,
    tagKey = "revenue"
)
"""
)
@PantrixExample(
    title = "A count and a rate on two axes, with a target line",
    code = """
val strings = PantrixTheme.strings
PantrixChart(
    series = listOf(
        BarSeries("orders", stringResource(R.string.orders), months, x = { it.name }, y = { it.orders }),
        LineSeries(
            key = "returned",
            name = stringResource(R.string.return_rate),
            data = months,
            x = { it.name },
            y = { it.returnRate },
            axis = ChartYAxis.Second
        )
    ),
    secondYAxis = ChartAxis(format = { strings.percent(it) }),
    marks = listOf(ChartReferenceLine(y = 400, label = stringResource(R.string.target))),
    tagKey = "orders"
)
"""
)
@Composable
public fun PantrixChart(
    series: List<ChartSeries>,
    modifier: Modifier = Modifier,
    xAxis: ChartAxis? = ChartAxis(),
    yAxis: ChartAxis? = ChartAxis(),
    secondYAxis: ChartAxis? = ChartAxis(),
    marks: List<ChartMark> = emptyList(),
    stacking: ChartStacking = ChartStacking.Normal,
    orientation: ChartOrientation = ChartOrientation.Vertical,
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
    val tag = rememberPantrixTestTag("Chart", tagKey = tagKey)
    val resolved = PantrixTheme.style(ChartStyle, style)
    val paint = colors.orTheme()
    val patterns = resolved.drawsPatterns()
    val look = remember(resolved, paint, tag, decimation, patterns) {
        ChartLook(resolved, paint, tag, decimation, patterns)
    }
    val strings = PantrixTheme.strings
    val numeric = xAxis?.numeric == true
    val model = remember(series, numeric) { cartesianModel(series, numeric) }
    val percent = stacking == ChartStacking.Percent
    val utcOffset = LocalPantrixClock.current.utcOffset
    val reading = remember(model, xAxis, yAxis, secondYAxis, tooltip?.format, strings, percent, utcOffset) {
        ChartReading(model, xAxis, yAxis, secondYAxis, tooltip?.format, strings, model.sharesOn(percent), utcOffset)
    }
    val shown = remember(model, state.hidden) { model.shown(state.hidden) }
    val chart = remember(model, shown, reading, look, marks, percent) {
        ChartParts(model, shown, reading, look, marks, percent)
    }
    val axes = remember(xAxis, yAxis, secondYAxis, orientation) { ChartAxes(xAxis, yAxis, secondYAxis, orientation) }
    val entries = legend?.takeIf { it.always || model.runs.size > 1 }?.let {
        remember(model, state.hidden, look) { model.entries(state.hidden, look) }
    }
    ChartBox(
        chart = chart,
        axes = axes,
        legend = legend.takeIf { entries != null },
        entries = entries.orEmpty(),
        tooltip = tooltip,
        tools = ChartTools(zoom, export),
        empty = empty,
        state = state,
        description = description ?: strings.chartOf(model.runs.map { it.series.name }),
        onSelect = onSelect,
        modifier = modifier
    )
}

/** The axes that read a stack, where the stacks stand as their shares: by [percent], or none. */
internal fun CartesianModel.sharesOn(percent: Boolean): Set<ChartYAxis> =
    if (percent) runs.mapNotNull { it.series.pile?.first }.toSet() else emptySet()

/**
 * The legend's entries for the series of this chart: each in its colour, and faint where it is taken out. A series
 * of candles is in the two colours of the ways a candle goes, the way down with its texture where the chart draws
 * patterns.
 */
internal fun CartesianModel.entries(
    hidden: Set<String>,
    look: ChartLook
): List<LegendEntry> = runs.map { run ->
    val candles = run.series is CandlestickSeries<*>
    LegendEntry(
        key = run.series.key,
        name = run.series.name,
        color = if (candles) look.paint.rising else look.paint.of(run.place, run.series.color),
        swatch = run.swatchIn(look).let { swatch ->
            if (candles) swatch.copy(split = look.paint.falling, pattern = fallingPattern(look)) else swatch
        },
        shown = run.series.key !in hidden
    )
}

/** The chart itself: its legend, its plot, the strips a screen reader finds its places by, and its tooltip. */
@Composable
private fun ChartBox(
    chart: ChartParts,
    axes: ChartAxes,
    legend: ChartLegend?,
    entries: List<LegendEntry>,
    tooltip: ChartTooltip?,
    tools: ChartTools,
    empty: (@Composable () -> Unit)?,
    state: ChartState,
    description: String,
    onSelect: ((ChartPoint) -> Unit)?,
    modifier: Modifier
) {
    val look = chart.look
    val zoom = tools.zoom
    val export = tools.export
    val holder = remember { PlotHolder() }
    val motion = PantrixTheme.motion
    val moving = remember { ValuesInMotion(still = motion.reduceMotion) }
    LaunchedEffect(moving, motion) { moving.comeIn(motion) }
    LaunchedEffect(chart.shown, chart.model.places, motion) { moving.moveTo(chart.shown, chart.model.places, motion) }
    val report = rememberChartReport(look.tag)
    val writing = rememberChartWriting()
    val policy = rememberChartPolicy(chart, axes, legend, PlotPlace(holder, writing, state, tooltip, zoom))
    val told = remember(chart, description, empty == null) { chart.told(description, saysNoData = empty == null) }
    // A screen reader goes through the chart's parts in the order they are built, as the keys go through them in
    // the order they are placed (ChartMeasurePolicy): the legend before the plot where it stands above it or where
    // lines start, and after it where it stands under it or where lines end.
    val legendFirst = legend?.position == ChartLegendPosition.Top || legend?.position == ChartLegendPosition.Start
    val legendEntries: @Composable () -> Unit = {
        if (legend != null) {
            ChartLegendEntries(
                entries = entries,
                legend = legend,
                look = look,
                onToggle = { key ->
                    state.toggle(key)
                    report.toggled(key, shown = key !in state.hidden)
                },
                modifier = Modifier.layoutId(ChartSlot.Legend)
            )
        }
    }
    val pointing = Pointing(state, tooltip, onSelect, report, zoom)
    val scene = PlotScene(holder, axes.lines(chart.twoAxes), writing, moving, saysNoData = empty == null)
    Layout(
        content = {
            if (legendFirst) legendEntries()
            if (zoom?.buttons == true || export != null) {
                // The chart's own buttons, in one row: those that look closer at it, and the one that takes it out.
                Row(Modifier.layoutId(ChartSlot.Zoom), horizontalArrangement = Arrangement.spacedBy(TOOL_GAP)) {
                    if (zoom?.buttons == true) ZoomButtons(zoom, state, report, look, axes.turned)
                    if (export != null) {
                        ExportButton(export, ChartExporter(chart, scene, entries)::picture, look, report)
                    }
                }
            }
            PlotCanvas(
                chart = chart,
                scene = scene,
                pointing = pointing,
                description = told,
                empty = empty,
                modifier = Modifier.layoutId(ChartSlot.Plot)
            )
            PlotStrips(chart, state, pointing.shared, onSelect, report)
            if (zoom?.navigator == true) PlotNavigator(chart, holder, pointing, Modifier.layoutId(ChartSlot.Navigator))
            if (!legendFirst) legendEntries()
            if (tooltip != null) PlotTooltip(chart, state, tooltip, holder)
        },
        modifier = modifier.pantrixTestTag(look.tag).checkChartContrast(look.paint)
            .semantics { isTraversalGroup = true },
        measurePolicy = policy
    )
}

/**
 * What a chart has among its own buttons, where it is given them.
 *
 * @property zoom What lets the reader look closer at the chart.
 * @property export What lets them take it out of the app as a file.
 */
@Immutable
internal class ChartTools(
    val zoom: ChartZoom?,
    val export: ChartExport?
)

/**
 * What a chart's layout goes by besides the chart itself.
 *
 * @property holder Where the plot's layout is kept.
 * @property writing What is written around the plot.
 * @property state Where the place that is pointed at is kept.
 * @property tooltip What is shown for the place that is pointed at: whether it shows the place's series together.
 * @property zoom What lets the reader look closer: whether the axes of values are made for the places in view.
 */
@Stable
private data class PlotPlace(
    val holder: PlotHolder,
    val writing: ChartWriting,
    val state: ChartState,
    val tooltip: ChartTooltip?,
    val zoom: ChartZoom?
) {
    /** Whether the tooltip shows a place's series together: it does where the chart has none. */
    val shared: Boolean get() = tooltip?.shared ?: true
}

/** What lays [chart] out, kept while what it goes by stays the same. */
@Composable
private fun rememberChartPolicy(
    chart: ChartParts,
    axes: ChartAxes,
    legend: ChartLegend?,
    place: PlotPlace
): ChartMeasurePolicy {
    val density = LocalDensity.current
    return remember(chart, axes, legend, place, density) {
        val words = chart.words(axes)
        val metrics = density.plotMetrics(chart.look.style)
        val scale = chart.scaleFor(axes)
        val second = chart.secondFor(axes)
        // A plot whose places go down its side is laid out turned, and the same way otherwise.
        val lay = if (axes.turned) ::turnedPlotGeometry else ::plotGeometry
        ChartMeasurePolicy(
            legend = legend,
            style = chart.look.style,
            holder = place.holder,
            pointed = { chart.pointedBy(place.state.selection, place.shared) },
            drawnAt = chart::drawnAt,
            turned = axes.turned,
            plot = { size, rtl ->
                val write: (ValueScale, Double) -> String = { axis, value -> chart.reading.mark(axis, value) }
                // The part in view is read as the plot is laid out: looking closer lays it out again, and no more.
                val inView = words.copy(window = place.state.window)
                val laid = lay(size, inView, metrics, rtl, place.writing::size, scale, write, second, null)
                // Axes made for the places in view are made once the plot says which those are: laid out again by
                // them, it may have a place more or less at a side, as its marks are written narrower or wider.
                val seen = laid.inPlot.takeIf { place.zoom?.fitValues == true && laid.windowed && !it.isEmpty() }
                if (seen == null) {
                    laid
                } else {
                    val fitted = chart.scaleFor(axes, seen)
                    val beside = chart.secondFor(axes, seen)
                    val overall = laid.scale to laid.second
                    lay(size, inView, metrics, rtl, place.writing::size, fitted, write, beside, overall)
                }
            }
        )
    }
}
