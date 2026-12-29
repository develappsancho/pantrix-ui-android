package com.pantrixui.android.components.chart.radial

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.pantrixui.android.components.chart.cartesian.ChartAxes
import com.pantrixui.android.components.chart.cartesian.ChartParts
import com.pantrixui.android.components.chart.cartesian.ChartSlot
import com.pantrixui.android.components.chart.cartesian.DrawnRun
import com.pantrixui.android.components.chart.cartesian.PlotStrips
import com.pantrixui.android.components.chart.cartesian.PlotTooltip
import com.pantrixui.android.components.chart.cartesian.Pointed
import com.pantrixui.android.components.chart.cartesian.Pointing
import com.pantrixui.android.components.chart.cartesian.Stand
import com.pantrixui.android.components.chart.cartesian.extentOf
import com.pantrixui.android.components.chart.cartesian.moveTo
import com.pantrixui.android.components.chart.cartesian.plotMetrics
import com.pantrixui.android.components.chart.cartesian.saidAt
import com.pantrixui.android.components.chart.cartesian.standOf
import com.pantrixui.android.components.chart.cartesian.valueScale
import com.pantrixui.android.components.chart.cartesian.valuesOf
import com.pantrixui.android.components.chart.common.ChartEmpty
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLegendEntries
import com.pantrixui.android.components.chart.common.ChartLegendPosition
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.ChartWithTools
import com.pantrixui.android.components.chart.common.ChartWriting
import com.pantrixui.android.components.chart.common.LegendEntry
import com.pantrixui.android.components.chart.common.SaidByKeys
import com.pantrixui.android.components.chart.common.ValuesInMotion
import com.pantrixui.android.components.chart.common.checkChartContrast
import com.pantrixui.android.components.chart.common.drawNoData
import com.pantrixui.android.components.chart.common.exportTools
import com.pantrixui.android.components.chart.common.rememberChartReport
import com.pantrixui.android.components.chart.common.rememberChartWriting
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.PictureLegend
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * What stands about a round chart's plot, and what the chart is.
 *
 * @property axes Its axes, as they were given: of the places about it and of the values out from its middle.
 * @property legend The legend, where the chart has one.
 * @property tooltip The tooltip, where it has one.
 * @property hole How much of the plot's radius is cut out of its middle.
 * @property round Whether its rings are round, and not straight from one place to the next.
 * @property component The name the chart is reported under.
 * @property empty What the chart shows while it has no value to draw, in the place of the theme's words for it.
 * @property export What lets the reader take the chart out of the app as a file, where it can be.
 */
@Stable
internal class RadialFrame(
    val axes: ChartAxes,
    val legend: ChartLegend?,
    val tooltip: ChartTooltip?,
    val hole: Float,
    val round: Boolean,
    val component: String,
    val empty: (@Composable () -> Unit)? = null,
    val export: ChartExport? = null
) {
    /** Which of the plot's lines are drawn: its rings and its spokes, unless the axes say otherwise. */
    val lines: RadialLines
        get() = RadialLines(
            rings = axes.values != null && axes.values.grid ?: true,
            spokes = axes.places != null && axes.places.line ?: true,
            round = round
        )
}

/**
 * A round plot as its series are drawn in it at a moment.
 *
 * @property geometry Where the plot is.
 * @property runs The series, each with its colour and the values it has now, on their way or arrived.
 * @property stand How they stand: the levels each starts from and reaches, and the bars of a place shared out.
 * @property pointed The place that is pointed at, where one of this chart's is.
 * @property look The style and the colours.
 * @property shown How much of the chart has come in: nought to one.
 */
internal class RadialDrawn(
    val geometry: RadialGeometry,
    val runs: List<DrawnRun>,
    val stand: Stand,
    val pointed: Pointed?,
    val look: ChartLook,
    val shown: Float
) {
    /**
     * Where the value [value] of the place [index] is drawn now: as far from the plot's middle as it stands, by
     * as much as the chart has come in from the edge of its hole.
     */
    fun far(value: Double): Float = geometry.inner + (geometry.far(value) - geometry.inner) * shown
}

/**
 * What a round plot is drawn with.
 *
 * @property holder Where the plot was last laid out.
 * @property lines Which of its lines are drawn.
 * @property writing What is written about it.
 * @property moving Its values, on their way where they are changing.
 */
@Stable
private class RadialScene(
    val holder: RadialHolder,
    val lines: RadialLines,
    val writing: ChartWriting,
    val moving: ValuesInMotion
)

/**
 * A round chart: its legend, its plot, the boxes a screen reader finds its places by, and its tooltip. [series]
 * draws the chart's series in the plot: a web's corners, a rose's bars.
 */
@Composable
@Suppress("LongParameterList") // A chart's parts, what is done with it and what draws it.
internal fun RadialBox(
    chart: ChartParts,
    frame: RadialFrame,
    entries: List<LegendEntry>,
    state: ChartState,
    description: String,
    onSelect: ((ChartPoint) -> Unit)?,
    modifier: Modifier,
    series: DrawScope.(RadialDrawn) -> Unit
) {
    val look = chart.look
    val legend = frame.legend
    val holder = remember { RadialHolder() }
    val motion = PantrixTheme.motion
    val moving = remember { ValuesInMotion(still = motion.reduceMotion) }
    LaunchedEffect(moving, motion) { moving.comeIn(motion) }
    LaunchedEffect(chart.shown, chart.model.places, motion) { moving.moveTo(chart.shown, chart.model.places, motion) }
    val report = rememberChartReport(look.tag, component = frame.component)
    val writing = rememberChartWriting()
    val policy = rememberRadialPolicy(chart, frame, RadialPlace(holder, writing, state))
    // A screen reader goes through the chart's parts in the order they are built, as the keys go through them in
    // the order they are placed (RadialMeasurePolicy): the legend before the plot where it stands above it or where
    // lines start, and after it otherwise.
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
    val noData = PantrixTheme.strings.noData.takeIf { chart.empty }
    val tools = exportTools(frame.export, look, report) { of ->
        // The values as they are: a picture is of the chart, not of a moment of its coming in.
        val still = RadialScene(holder, frame.lines, writing, ValuesInMotion(still = true))
        holder.geometry?.let { geometry ->
            of.picture(holder.box, PictureLegend(entries, look, writing)) {
                drawRadialPlot(chart, still, geometry, null, noData, series)
            }
        }
    }
    val whole = modifier.pantrixTestTag(look.tag).checkChartContrast(look.paint).semantics { isTraversalGroup = true }
    val pointing = Pointing(state, frame.tooltip, onSelect, report)
    ChartWithTools(tools, look.style.labelGap, whole) { laid ->
        Layout(
            content = {
                if (legendFirst) legendEntries()
                RadialCanvas(
                    chart = chart,
                    scene = RadialScene(holder, frame.lines, writing, moving),
                    pointing = pointing,
                    description = description,
                    empty = frame.empty,
                    series = series
                )
                PlotStrips(chart, state, pointing.shared, onSelect, report)
                if (!legendFirst) legendEntries()
                frame.tooltip?.let { PlotTooltip(chart, state, it) }
            },
            modifier = laid,
            measurePolicy = policy
        )
    }
}

/**
 * What a round chart's layout goes by besides the chart itself.
 *
 * @property holder Where the plot's layout is kept.
 * @property writing What is written about the plot.
 * @property state Where the place that is pointed at is kept.
 */
@Stable
private data class RadialPlace(
    val holder: RadialHolder,
    val writing: ChartWriting,
    val state: ChartState
)

/** What lays [chart] out, kept while what it goes by stays the same. */
@Composable
private fun rememberRadialPolicy(
    chart: ChartParts,
    frame: RadialFrame,
    place: RadialPlace
): RadialMeasurePolicy {
    val density = LocalDensity.current
    return remember(chart, frame.axes, frame.hole, frame.round, frame.legend, place, density) {
        val metrics = density.plotMetrics(chart.look.style)
        val values = frame.axes.values
        val words = RadialWords(
            places = chart.reading.places,
            placeLabels = frame.axes.places?.labels ?: false,
            valueLabels = values?.labels ?: false,
            marks = values?.ticks ?: 0,
            banded = chart.banded,
            round = frame.round
        )
        RadialMeasurePolicy(
            legend = frame.legend,
            style = chart.look.style,
            holder = place.holder,
            plot = { size ->
                radialGeometry(
                    size = size,
                    words = words,
                    metrics = metrics,
                    hole = frame.hole,
                    measure = place.writing::size,
                    // From nought unless the axis says otherwise: how far out a value stands is read as an amount.
                    scale = { about ->
                        valueScale(extentOf(chart.shown), values, about, fromNought = values?.startFromZero ?: true)
                    },
                    write = { scale, value -> chart.reading.mark(scale, value) }
                )
            },
            pointed = { place.state.selection?.let { chart.model.indexOf(it.x) } ?: -1 }
        )
    }
}

/**
 * The plot: the rings, the spokes and the series, drawn where the chart laid them out, and what points at them. One
 * stop for Tab, and to a screen reader the chart's [description].
 */
@Composable
private fun RadialCanvas(
    chart: ChartParts,
    scene: RadialScene,
    pointing: Pointing,
    description: String,
    empty: (@Composable () -> Unit)?,
    series: DrawScope.(RadialDrawn) -> Unit
) {
    val look = chart.look
    val platform = PantrixTheme.platform
    // A chart with no value to show says so, in its middle and to a screen reader, unless its caller shows their
    // own there.
    val strings = PantrixTheme.strings
    val noData = strings.noData.takeIf { chart.empty && empty == null }
    val source = remember { MutableInteractionSource() }
    val hand = remember(scene.holder) { RadialHand(scene.holder, chart, pointing) }
    SideEffect {
        hand.chart = chart
        hand.pointing = pointing
    }
    Box(
        modifier = Modifier
            .layoutId(ChartSlot.Plot)
            .pantrixTestTag(look.tag?.let { "$it.Plot" })
            .focusRing(source, PantrixTheme.shapes.sm, look.paint.ring, platform.focusRingWidth)
            .onFocusChanged { if (!it.isFocused) hand.left(focus = true) }
            .focusable(interactionSource = source)
            .onKeyEvent(hand::key)
            .pointerInput(hand) { followPointer(hand) }
            .pointerInput(hand) { detectTapGestures { hand.press(it) } }
            .semantics {
                contentDescription = listOfNotNull(description, noData).joinToString(strings.sentenceSeparator)
                role = Role.Image
            }
            .drawBehind {
                val geometry = scene.holder.geometry ?: return@drawBehind
                val pointed = pointing.state.selection
                    ?.let { Pointed(chart.model.indexOf(it.x), it.series, pointing.crosshair) }
                    ?.takeIf { it.index >= 0 }
                drawRadialPlot(chart, scene, geometry, pointed, noData, series)
            }
    ) {
        if (empty != null && chart.empty) ChartEmpty({ scene.holder.geometry?.center }, look, empty)
        SaidByKeys(source) { hand.goneTo?.let { chart.saidAt(it, pointing.shared) } }
    }
}

/**
 * The plot laid out as [geometry]: its rings and spokes, the theme's words for having no data, [noData], in its
 * middle where it has none, the series as [series] draws them, with the place [pointed] at, where there is one, and
 * the values written up its axis.
 */
@Suppress("LongParameterList") // What is drawn, with what, where, and what draws the series.
private fun DrawScope.drawRadialPlot(
    chart: ChartParts,
    scene: RadialScene,
    geometry: RadialGeometry,
    pointed: Pointed?,
    noData: String?,
    series: DrawScope.(RadialDrawn) -> Unit
) {
    val look = chart.look
    drawRadialFrame(geometry, scene.lines, look, scene.writing)
    noData?.let { drawNoData(scene.writing, it, look.paint.label, geometry.center) }
    val runs = chart.shown.map { run ->
        DrawnRun(run, look.paint.of(run.place, run.series.color), scene.moving.valuesOf(run))
    }
    // As they stand at this moment, with the values that are on their way where they are changing.
    val stand = standOf(chart.shown, runs.map { it.values })
    series(RadialDrawn(geometry, runs, stand, pointed, look, scene.moving.shown.value))
    drawRadialValues(geometry, look, scene.writing)
}

/** A mouse over the plot points at the place under it, and lets go of it as it leaves the plot. */
private suspend fun PointerInputScope.followPointer(hand: RadialHand) {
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
