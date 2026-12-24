package com.pantrixui.android.components.chart.scatter

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartMark
import com.pantrixui.android.components.chart.cartesian.PlotLines
import com.pantrixui.android.components.chart.cartesian.ZoomButtons
import com.pantrixui.android.components.chart.cartesian.drawFrame
import com.pantrixui.android.components.chart.cartesian.drawMarkWords
import com.pantrixui.android.components.chart.cartesian.drawMarks
import com.pantrixui.android.components.chart.cartesian.inView
import com.pantrixui.android.components.chart.cartesian.plotMetrics
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartEmpty
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLegendEntries
import com.pantrixui.android.components.chart.common.ChartLegendPosition
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartReport
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.ChartTooltipCard
import com.pantrixui.android.components.chart.common.ChartWithTools
import com.pantrixui.android.components.chart.common.ChartWriting
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.common.LegendEntry
import com.pantrixui.android.components.chart.common.SaidByKeys
import com.pantrixui.android.components.chart.common.Swatch
import com.pantrixui.android.components.chart.common.ValuesInMotion
import com.pantrixui.android.components.chart.common.WindowHand
import com.pantrixui.android.components.chart.common.chartOf
import com.pantrixui.android.components.chart.common.checkChartContrast
import com.pantrixui.android.components.chart.common.drawNoData
import com.pantrixui.android.components.chart.common.drawsPatterns
import com.pantrixui.android.components.chart.common.exportTools
import com.pantrixui.android.components.chart.common.followMouseDrag
import com.pantrixui.android.components.chart.common.followTwoFingers
import com.pantrixui.android.components.chart.common.followWheel
import com.pantrixui.android.components.chart.common.orTheme
import com.pantrixui.android.components.chart.common.rememberChartReport
import com.pantrixui.android.components.chart.common.rememberChartState
import com.pantrixui.android.components.chart.common.rememberChartWriting
import com.pantrixui.android.components.chart.common.toolsOf
import com.pantrixui.android.components.chart.common.zoomValuesBy
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.PictureLegend
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * One group of points in a [PantrixScatterChart]: the rows it is read from, where each of them stands along the
 * chart and up it, and, for bubbles, how large each is.
 *
 * ```
 * ScatterSeries("europe", "Europe", countries, x = { it.income }, y = { it.lifeExpectancy })
 * ```
 *
 * [x] and [y] are numbers, and a row stands where the two put it. A row that has no number for either, or one with
 * no end, has no point. With [size] each point is a bubble: its area is as much of the largest bubble's as its size
 * is of the largest size in the chart, so that a value twice another's is twice its area. [label] is what a point
 * is called, a country, a product: the heading of its tooltip, and what a screen reader says of it.
 *
 * Two series are the same series where everything they were built from is the same, the functions among them: a
 * chart whose caller builds its series anew each time is not drawn anew for it.
 *
 * @param T what a row is.
 * @property key What tells the series from the others of its chart, and stays the same while its rows change: what
 *   the legend keeps a hidden series by, what a selection names, and what an event reports. Written as a test tag's
 *   key is, in small letters and digits.
 * @property name What the series is called: in the legend, in the tooltip and to a screen reader.
 * @property data The rows.
 * @property x Where a row stands along the chart.
 * @property y Where it stands up the chart.
 * @property size How large a row's point is, for a chart of bubbles. Left out, the series' points are marks of one
 *   size. A row whose size is no number, or is not over nought, is the smallest bubble.
 * @property label What a row's point is called. Left out, a point goes by its series' name.
 * @property color The colour the series is drawn in. Left out, it is the theme's chart colour for its place among
 *   the series of the chart: the first of them for the first.
 * @property marker What a point of the series is drawn as. Shapes tell series apart where colours alone would not.
 *   A bubble is a circle whatever this says. Null, a circle, and where the chart's patterns are on
 *   (`ChartStyle.patterns`), a circle, a square, a diamond or a triangle by its place among the chart's series.
 * @property pattern The texture its bubbles are drawn with besides their colour. Null, none, and where the chart's
 *   patterns are on, its turn by its place among the chart's series. A point that is a mark has none.
 */
@Immutable
@Suppress("LongParameterList") // One series in one call: all but its key, its name and its rows are options.
public class ScatterSeries<T>(
    public val key: String,
    public val name: String,
    public val data: List<T>,
    public val x: (T) -> Number?,
    public val y: (T) -> Number?,
    public val size: ((T) -> Number?)? = null,
    public val label: ((T) -> String?)? = null,
    public val color: Color = Color.Unspecified,
    public val marker: ChartMarker? = null,
    public val pattern: ChartPattern? = null
) {
    /** The points the rows give: each row that has a number for both of its places. */
    internal fun dots(): List<ScatterDot> = data.mapIndexedNotNull { index, row ->
        val along = x(row).finite()
        val up = y(row).finite()
        if (along == null || up == null) {
            null
        } else {
            ScatterDot(index, along, up, size?.invoke(row).finite(), label?.invoke(row))
        }
    }

    /** Everything a series is: two that agree in all of it are one series. */
    private val all: List<Any?> get() = listOf(key, name, data, x, y, size, label, color, marker, pattern)

    override fun equals(other: Any?): Boolean = this === other || (other is ScatterSeries<*> && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String = "ScatterSeries(key=$key, name=$name, points=${data.size})"
}

/** This as a number that has an end, or null where it is none. */
private fun Number?.finite(): Double? = this?.toDouble()?.takeIf(Double::isFinite)

/**
 * A scatter chart: points set out by two values, one along the chart and one up it, to show how the two go
 * together. With a third value for the size of each point it is a bubble chart.
 *
 * The chart is given its [series], and each of them carries its own rows: where a row stands along the chart, where
 * up it, and, for bubbles, how large it is. Both of its axes are of values: each goes from a round number under the
 * least of its values to one over the most, and marks round values between. A chart with bubbles keeps room at the
 * ends of its axes for the largest of them, so that none is cut by the plot's edge.
 *
 * Around the points stand the parts a chart with places has, each given by what describes it and taken away by
 * `null`: the two axes, the [legend], which lists the series and takes one out of the chart when its entry is
 * pressed, and the [tooltip], which shows the values of the point that is pointed at.
 *
 * **Marks.** A line at a value of either axis, and a band between two, are drawn with the points for them to be
 * read by: an average, a limit, the quarter of the chart that matters. A mark's `x` is here a value of the axis
 * along the chart. See [ChartMark].
 *
 * **Pointing at a point.** A pointer over a point, or near it, points at it; a finger does by a tap, and a tap on
 * the point it points at lets go of it. Where points lie on one another, the smallest under the pointer is the one
 * pointed at. With the keyboard the chart is one stop for Tab: the arrows along the chart go from point to point of
 * a series, as they stand along the chart, the arrows up and down go to the series before and after, Home and End
 * to the series' first point and its last, and Escape lets go. The point is marked, the tooltip shown for it, and
 * it is told to [state], as a selection whose `x` is its place among its series' rows, counted from nought, and
 * whose `series` is its series' key. A press, Enter or Space on it calls [onSelect].
 *
 * **To a screen reader** the chart is its [description], then each point with what it is called and its values, series
 * by series; the legend's entries are switches. A chart of more than two hundred points is told by its description
 * alone. What the keys go to is said as they go to it. Looked at closer, the chart says which part of it is in view,
 * and what is out of view is not read.
 *
 * **Its size.** The chart is as wide as it is given room. A height on its modifier is the whole chart's, the
 * legend's with it; given none, the plot is as tall as the chart's style says and a legend above or under it adds
 * its own.
 *
 * In a language read from the right the values along the chart run from the right, and those up it are written at
 * the right.
 *
 * ```
 * PantrixScatterChart(
 *     series = listOf(
 *         ScatterSeries("europe", "Europe", europe, x = { it.income }, y = { it.lifeExpectancy }),
 *         ScatterSeries("asia", "Asia", asia, x = { it.income }, y = { it.lifeExpectancy })
 *     ),
 *     xAxis = ChartAxis(title = "Income"),
 *     yAxis = ChartAxis(title = "Life expectancy"),
 *     description = "Life expectancy by income",
 *     tagKey = "countries"
 * )
 * ```
 *
 * @param series the series, in the order they are listed. Their keys tell them apart, and two with one key are
 *   refused.
 * @param modifier the chart's modifier. A height here is the chart's, the legend's with it.
 * @param xAxis the axis of the values along the chart, under it. Its title is what those values are called in the
 *   tooltip and to a screen reader. `null` draws nothing of it.
 * @param yAxis the axis of the values up the chart, beside it. `null` draws nothing of it.
 * @param sizes what the bubbles' sizes measure: what a size is called in the tooltip and to a screen reader, how one is
 *   written, and which the largest bubble stands for. `null` leaves all three to the chart.
 * @param marks the lines and the bands drawn in the plot besides the points.
 * @param legend where the names of the series stand. `null` shows none.
 * @param tooltip what is shown for the point that is pointed at: its heading is what the point is called, and under
 *   it a row for each of its values. Its `crosshair` is a line across the plot and one up it through the point, and
 *   its `format` writes the value up the chart; a point has no place to share, and `shared` is not read. A tooltip's
 *   own `content` is given the point's values, the one along the chart first. `null` shows none.
 * @param zoom what lets the reader look closer at a part of the chart's values, across it and up it alike (see
 *   `ChartZoom`): a wheel with Ctrl and two fingers look closer about the point between them, plus and
 *   minus on the chart about the point that is pointed at, and the buttons about the middle; a drag of the mouse
 *   moves what is in view every way, the buttons along it, and the arrows bring the point they go to into view.
 *   Both axes are marked anew for the values in view, and what lies past the plot's edges is cut off. The parts
 *   are kept in [state], as its `window` and its `valueWindow`. A scatter chart has no navigator: its `navigator`
 *   is not read, nor is its `fitValues`. `null`, the chart shows all its values.
 * @param export what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the
 *   chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such
 *   button.
 * @param empty what the chart shows while it has no value to draw, in the place of the theme's words for it ("No
 *   data"), which a screen reader is then not told either. `null` writes the words.
 * @param state what the reader has hidden and what they point at: the chart's own where none is given.
 * @param description what the chart shows, in a few words, for a screen reader: the first thing it says of the
 *   chart. Left out, the chart is announced by the names of its series.
 * @param onSelect called with the point that is pressed: its `x` is its place among its series' rows, counted from
 *   nought, its `label` what it is called, and its `value` its value up the chart.
 * @param style this chart's own geometry: the fields set here, with the theme's for the rest.
 * @param colors this chart's own colours, where they are not the theme's.
 * @param tagKey the chart's automation key: the chart is `ScatterChart_<tagKey>`, its plot
 *   `ScatterChart_<tagKey>.Plot`, a point `ScatterChart_<tagKey>.Point_<series' key>_<number>`, the number being
 *   its row's counted from one, the legend's entry of a series `ScatterChart_<tagKey>.Legend_<series' key>` and
 *   the tooltip `ScatterChart_<tagKey>.Tooltip`. A press on a point is reported as a `ScatterChart` `select` event
 *   with the series' key, and a press on a legend's entry as a `toggle` event with the key and whether the series
 *   is shown. Nothing of the values is reported.
 */
@PantrixComponent(
    name = "ScatterChart",
    category = "chart",
    description = "Points set out by two values, and bubbles sized by a third, with two axes of values, lines and " +
        "bands to read them by, a legend that takes series out and brings them back, a tooltip for the point " +
        "pointed at, and every point reachable by keys and by a screen reader.",
    keywords = ["scatter plot", "bubble chart", "xy chart", "correlation", "point cloud"]
)
@PantrixExample(
    title = "Two groups of points",
    code = """
PantrixScatterChart(
    series = listOf(
        ScatterSeries("trial", stringResource(R.string.trial), trial, x = { it.dose }, y = { it.response }),
        ScatterSeries("control", stringResource(R.string.control), control, x = { it.dose }, y = { it.response })
    ),
    xAxis = ChartAxis(title = stringResource(R.string.dose)),
    yAxis = ChartAxis(title = stringResource(R.string.response)),
    tagKey = "study"
)
"""
)
@PantrixExample(
    title = "Bubbles, each called by its name, with a line at the average",
    code = """
val strings = PantrixTheme.strings
PantrixScatterChart(
    series = listOf(
        ScatterSeries(
            key = "countries",
            name = stringResource(R.string.countries),
            data = countries,
            x = { it.income },
            y = { it.lifeExpectancy },
            size = { it.population },
            label = { it.name }
        )
    ),
    xAxis = ChartAxis(title = stringResource(R.string.income), format = { strings.compact(it) }),
    yAxis = ChartAxis(title = stringResource(R.string.life_expectancy)),
    sizes = BubbleSizes(title = stringResource(R.string.population), format = { strings.compact(it) }),
    marks = listOf(ChartReferenceLine(y = 72, label = stringResource(R.string.world_average))),
    legend = null,
    tagKey = "countries"
)
"""
)
@Composable
public fun PantrixScatterChart(
    series: List<ScatterSeries<*>>,
    modifier: Modifier = Modifier,
    xAxis: ChartAxis? = ChartAxis(),
    yAxis: ChartAxis? = ChartAxis(),
    sizes: BubbleSizes? = null,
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
    val tag = rememberPantrixTestTag("ScatterChart", tagKey = tagKey)
    val resolved = PantrixTheme.style(ChartStyle, style)
    val paint = colors.orTheme()
    val patterns = resolved.drawsPatterns()
    val look = remember(resolved, paint, tag, patterns) { ChartLook(resolved, paint, tag, patterns = patterns) }
    val strings = PantrixTheme.strings
    val density = LocalDensity.current
    val model = remember(series) { scatterModel(series) }
    val axes = remember(xAxis, yAxis, sizes) { ScatterAxesGiven(xAxis, yAxis, sizes) }
    val reading = remember(axes, tooltip?.format, strings) { ScatterReading(axes, tooltip?.format, strings) }
    val dots = remember(resolved, density, model, sizes?.max) {
        with(density) {
            DotSizes(
                marker = resolved.markerSize.toPx(),
                least = resolved.bubbleMinSize.toPx(),
                most = resolved.bubbleMaxSize.toPx(),
                largest = sizes?.max ?: model.largest
            )
        }
    }
    val shown = remember(model, state.hidden) { model.shown(state.hidden) }
    val parts = remember(model, shown, reading, look, dots, marks) {
        ScatterParts(model, shown, reading, look, dots, marks)
    }
    val entries = legend?.takeIf { it.always || model.runs.size > 1 }?.let {
        remember(parts, state.hidden) { parts.entries(state.hidden) }
    }
    ScatterBox(
        parts = parts,
        frame = ScatterFrame(axes, legend.takeIf { entries != null }, tooltip, empty, export, zoom),
        entries = entries.orEmpty(),
        state = state,
        description = description ?: strings.chartOf(model.runs.map { it.series.name }),
        onSelect = onSelect,
        modifier = modifier
    )
}

/**
 * What stands about a scatter chart's points.
 *
 * @property axes Its axes, as they were given.
 * @property legend The legend, where the chart has one.
 * @property tooltip The tooltip, where it has one.
 * @property empty What the chart shows while it has no value to draw, in the place of the theme's words for it.
 * @property export What lets the reader take the chart out of the app as a file, where it can be.
 * @property zoom What lets the reader look closer at a part of its values, across and up, where it can be.
 */
@Stable
private class ScatterFrame(
    val axes: ScatterAxesGiven,
    val legend: ChartLegend?,
    val tooltip: ChartTooltip?,
    val empty: (@Composable () -> Unit)? = null,
    val export: ChartExport? = null,
    val zoom: ChartZoom? = null
)

/**
 * What a scatter plot is drawn with.
 *
 * @property holder Where the plot was last laid out.
 * @property lines Which of its lines are drawn.
 * @property writing What is written around it.
 * @property moving Its values, on their way where they are changing.
 * @property state Where the parts in view are kept: what is drawn is cut at the plot's edges while a part is.
 */
@Stable
private class ScatterScene(
    val holder: ScatterHolder,
    val lines: PlotLines,
    val writing: ChartWriting,
    val moving: ValuesInMotion,
    val state: ChartState? = null
)

/** The chart itself: its legend, its plot, the boxes a screen reader finds its points by, and its tooltip. */
@Composable
private fun ScatterBox(
    parts: ScatterParts,
    frame: ScatterFrame,
    entries: List<LegendEntry>,
    state: ChartState,
    description: String,
    onSelect: ((ChartPoint) -> Unit)?,
    modifier: Modifier
) {
    val look = parts.look
    val legend = frame.legend
    val holder = remember { ScatterHolder() }
    val motion = PantrixTheme.motion
    val moving = remember { ValuesInMotion(still = motion.reduceMotion) }
    LaunchedEffect(moving, motion) { moving.comeIn(motion) }
    LaunchedEffect(parts.shown, motion) { moving.moveTo(parts.shown.values(), parts.shown.places(), motion) }
    val report = rememberChartReport(look.tag, component = "ScatterChart")
    val writing = rememberChartWriting()
    val policy = rememberScatterPolicy(parts, frame, holder, state, writing)
    val told = remember(parts, description) { parts.told(description) }
    // A screen reader goes through the chart's parts in the order they are built, as the keys go through them in
    // the order they are placed (ScatterMeasurePolicy): the legend before the plot where it stands above it or
    // where lines start, and after it otherwise.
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
                modifier = Modifier.layoutId(ScatterSlot.Legend)
            )
        }
    }
    val noData = PantrixTheme.strings.noData.takeIf { parts.model.runs.all { it.dots.isEmpty() } }
    val scene = ScatterScene(holder, frame.axes.lines, writing, moving, state)
    val tools = scatterTools(parts, frame, scene, entries, report, noData)
    val whole = modifier.pantrixTestTag(look.tag).checkChartContrast(look.paint).semantics { isTraversalGroup = true }
    ChartWithTools(tools, look.style.labelGap, whole) { laid ->
        Layout(
            content = {
                if (legendFirst) legendEntries()
                ScatterCanvas(
                    parts = parts,
                    scene = ScatterScene(holder, frame.axes.lines, writing, moving, state),
                    pointing = ScatterPointing(state, frame.tooltip, onSelect, report),
                    description = told,
                    empty = frame.empty,
                    zoom = frame.zoom,
                    modifier = Modifier.layoutId(ScatterSlot.Plot)
                )
                ScatterDots(parts, state, onSelect, report)
                if (!legendFirst) legendEntries()
                frame.tooltip?.let { ScatterTooltip(parts, state, it) }
            },
            modifier = laid,
            measurePolicy = policy
        )
    }
}

/** What lays the chart out, kept while what it goes by stays the same. */
@Composable
private fun rememberScatterPolicy(
    parts: ScatterParts,
    frame: ScatterFrame,
    holder: ScatterHolder,
    state: ChartState,
    writing: ChartWriting
): ScatterMeasurePolicy {
    val density = LocalDensity.current
    return remember(parts, frame.axes, frame.legend, holder, state, writing, density) {
        val metrics = density.plotMetrics(parts.look.style)
        ScatterMeasurePolicy(
            legend = frame.legend,
            style = parts.look.style,
            holder = holder,
            plot = { size, rtl ->
                // The parts in view are read as the chart is laid out: looking closer lays it out again.
                val axes = parts.axesFor(frame.axes, metrics.labelGap, state.window, state.valueWindow)
                scatterGeometry(size, frame.axes.words, metrics, rtl, writing::size, axes)
            },
            boxed = { geometry -> parts.told.map { parts.place(it, geometry) } },
            // A point past the plot's edges is out of view only where a part of the values is in it.
            hides = { dot, geometry -> state.zoomed && !dot.center.inside(geometry.plot) },
            pointed = { geometry -> parts.find(state.selection)?.let { parts.place(it, geometry) } }
        )
    }
}

/**
 * The chart's own buttons, where it has any: those that look closer at both its values, and the one that takes it
 * out of the app as a file of what [scene] draws, with the legend's [entries] under it.
 */
@Suppress("LongParameterList") // The chart, what stands about it, what draws it, its legend, its report, its words.
private fun scatterTools(
    parts: ScatterParts,
    frame: ScatterFrame,
    scene: ScatterScene,
    entries: List<LegendEntry>,
    report: ChartReport,
    noData: String?
): (@Composable () -> Unit)? {
    val state = checkNotNull(scene.state)
    val zoom = frame.zoom?.takeIf { it.buttons }
    return toolsOf(
        zoom?.let { given ->
            // Closer and further off across and up the plot alike.
            val both = { by: Float ->
                state.zoomBy(given, by)
                state.zoomValuesBy(given, by)
            }
            { ZoomButtons(given, state, report, parts.look, turned = false, zoomBy = both) }
        },
        exportTools(frame.export, parts.look, report) { of ->
            // The values as they are: a picture is of the chart, not of a moment of its coming in.
            val still = ScatterScene(scene.holder, scene.lines, scene.writing, ValuesInMotion(still = true), state)
            scene.holder.geometry?.let { geometry ->
                of.picture(scene.holder.box, PictureLegend(entries, parts.look, scene.writing)) {
                    drawScatter(parts, still, geometry, null, noData)
                }
            }
        }
    )
}

/**
 * The plot: the grid, the axes, the marks and the points, drawn where the chart laid them out, and what points at
 * them. One stop for Tab, and to a screen reader the chart's [description], with the parts of its values in view
 * where the chart is looked at closer.
 */
@Composable
@Suppress("LongParameterList") // The chart, what draws it, what points at it, what it says, and what looks closer.
private fun ScatterCanvas(
    parts: ScatterParts,
    scene: ScatterScene,
    pointing: ScatterPointing,
    description: String,
    empty: (@Composable () -> Unit)?,
    zoom: ChartZoom?,
    modifier: Modifier = Modifier
) {
    val look = parts.look
    val platform = PantrixTheme.platform
    val source = remember { MutableInteractionSource() }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    // A chart with no point to show says so, in the middle of its plot and to a screen reader, unless its caller
    // shows their own there.
    val none = parts.model.runs.all { it.dots.isEmpty() }
    val strings = PantrixTheme.strings
    val noData = strings.noData.takeIf { none && empty == null }
    val slack = with(LocalDensity.current) { DotSlack(mouse = NEAR_A_MOUSE.toPx(), finger = NEAR_A_FINGER.toPx()) }
    val hand = remember(scene.holder) { ScatterHand(scene.holder, parts, pointing, slack) }
    val seen by remember(parts, scene.holder, pointing.state) {
        derivedStateOf { parts.seenIn(scene.holder.geometry, pointing.state) }
    }
    val window = remember(scene.holder) {
        WindowHand({ scene.holder.geometry?.plot }, true, pointing.state, zoom, pointing.report, rtl)
    }
    SideEffect {
        hand.parts = parts
        hand.pointing = pointing
        hand.slack = slack
        window.state = pointing.state
        window.zoom = zoom
        window.report = pointing.report
        window.rtl = rtl
        // The keys go to no point that is out of view: one they go to is brought into it.
        hand.bring = { at -> window.showDrawn(Rect(at, at)) }
    }
    Box(
        modifier = modifier
            .pantrixTestTag(look.tag?.let { "$it.Plot" })
            .focusRing(source, PantrixTheme.shapes.sm, look.paint.ring, platform.focusRingWidth)
            .onFocusChanged { if (!it.isFocused) hand.leftByFocus() }
            .focusable(interactionSource = source)
            .onKeyEvent { window.keyOf(it, pointedAt(parts, scene, pointing)) || hand.key(it, rtl) }
            .pointerInput(hand) { followPointer(hand) }
            .pointerInput(hand) { detectTapGestures { hand.press(it) } }
            .thenIf(zoom != null) {
                pointerInput(window) { followWheel { window } }
                    .pointerInput(window) { followMouseDrag { window } }
                    // After the drag, so that it is asked first: what two fingers do is theirs.
                    .pointerInput(window) { followTwoFingers({ window }) { hand.left() } }
            }
            .semantics {
                contentDescription = listOfNotNull(description, noData).joinToString(strings.sentenceSeparator)
                role = Role.Image
                seen?.let { stateDescription = strings.inView(it) }
            }
            .drawBehind {
                val geometry = scene.holder.geometry ?: return@drawBehind
                val pointed = parts.find(pointing.state.selection)
                drawScatter(parts, scene, geometry, pointed?.let { Crossed(it, pointing.crosshair) }, noData)
            }
    ) {
        if (empty != null && none) ChartEmpty({ scene.holder.geometry?.plot?.center }, look, empty)
        SaidByKeys(source) { hand.goneTo?.let(parts::find)?.let(parts::said) }
    }
}

/**
 * The point that is pointed at, and whether the lines across the plot through it are drawn.
 *
 * @property at The point.
 * @property crosshair Whether the lines are drawn.
 */
private class Crossed(
    val at: ScatterAt,
    val crosshair: Boolean
)

/**
 * The plot laid out as [geometry]: the grid and the axes, the theme's words for having no data, [noData], in its
 * middle where it has none, the marks, and the points, the one [pointed] at, where there is one, ringed.
 */
private fun DrawScope.drawScatter(
    parts: ScatterParts,
    scene: ScatterScene,
    geometry: ScatterGeometry,
    pointed: Crossed?,
    noData: String?
) {
    val look = parts.look
    drawFrame(geometry.frame, scene.lines, look, scene.writing)
    noData?.let { drawNoData(scene.writing, it, look.paint.label, geometry.plot.center) }
    drawNoughtUp(geometry, look)
    val marks = parts.marks.mapNotNull(geometry::lay)
    // Of a chart looked at closer, what lies past the plot's edges is out of view.
    cutTo(geometry.plot.takeIf { scene.state?.zoomed == true }) {
        drawMarks(marks, look, inFront = false)
        val crossed = pointed?.takeIf { it.crosshair }?.let { parts.place(it.at, geometry).center }
        if (crossed != null) drawCrosshair(geometry, crossed, look)
        // As they stand at this moment, with the values that are on their way where they are changing.
        drawDots(parts.dotsNow(geometry, scene.moving), pointed?.at, look, parts::colorOf)
        drawMarks(marks, look, inFront = true)
    }
    drawMarkWords(geometry.frame, marks, look, scene.writing)
}

/** Where the point that is pointed at is drawn, or null where none is. */
private fun pointedAt(
    parts: ScatterParts,
    scene: ScatterScene,
    pointing: ScatterPointing
): Offset? = parts.find(pointing.state.selection)?.let { at ->
    scene.holder.geometry?.let { parts.place(at, it).center }
}

/** Draws [draw] cut at the edges of [box], or whole where there is none. */
private inline fun DrawScope.cutTo(
    box: Rect?,
    draw: DrawScope.() -> Unit
) {
    if (box != null) clipRect(box.left, box.top, box.right, box.bottom) { draw() } else draw()
}

/** A mouse over the plot points at the point under it, and lets go of it as it leaves the point. */
private suspend fun PointerInputScope.followPointer(hand: ScatterHand) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull() ?: continue
            hand.mouse = change.type == PointerType.Mouse
            if (hand.mouse) {
                when (event.type) {
                    PointerEventType.Move, PointerEventType.Enter -> hand.hover(change.position)
                    PointerEventType.Exit -> hand.left()
                }
            }
        }
    }
}

/**
 * The boxes a screen reader finds a chart's points by: one on each point, which says the point's series, what it is
 * called and its values. They are drawn as nothing and take no press of a pointer, which goes through them to the
 * plot.
 */
@Composable
private fun ScatterDots(
    parts: ScatterParts,
    state: ChartState,
    onSelect: ((ChartPoint) -> Unit)?,
    report: ChartReport
) {
    val tag = parts.look.tag
    parts.told.forEachIndexed { place, at ->
        val series = at.run.series.key
        key(series, at.dot.index) {
            val said = remember(parts, at) { parts.said(at) }
            Box(
                Modifier
                    .layoutId(place)
                    .pantrixTestTag(tag?.let { "$it.Point_${series}_${at.dot.index + 1}" })
                    .semantics {
                        contentDescription = said
                        if (onSelect != null) {
                            onClick {
                                state.selection = at.selection
                                onSelect(parts.point(at))
                                report.selected(series)
                                true
                            }
                        }
                    }
            )
        }
    }
}

/** The tooltip of the point that is pointed at, while one is and its series is drawn. */
@Composable
private fun ScatterTooltip(
    parts: ScatterParts,
    state: ChartState,
    tooltip: ChartTooltip
) {
    val at = parts.find(state.selection) ?: return
    val rows = remember(parts, at) { parts.rows(at) }
    ChartTooltipCard(
        heading = parts.heading(at),
        points = rows,
        // The series' mark stands beside the first row alone: the rows are of one point.
        swatches = rows.indices.map { if (it == 0) at.run.swatchIn(parts.look.patterns) else Swatch.None },
        content = tooltip.content,
        look = parts.look,
        modifier = Modifier.layoutId(ScatterSlot.Tooltip),
        onClose = { state.selection = null }.takeIf { state.holds(tooltip.pin) }
    )
}

/** How far from a point's edge a mouse still points at it, and a finger. */
private val NEAR_A_MOUSE = 8.dp
private val NEAR_A_FINGER = 20.dp
