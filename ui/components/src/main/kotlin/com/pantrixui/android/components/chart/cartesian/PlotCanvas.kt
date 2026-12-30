package com.pantrixui.android.components.chart.cartesian

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitVerticalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.verticalDrag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.components.chart.common.ChartEmpty
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartReport
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.ChartTooltipCard
import com.pantrixui.android.components.chart.common.ChartWriting
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.common.SaidByKeys
import com.pantrixui.android.components.chart.common.Swatch
import com.pantrixui.android.components.chart.common.ValuesInMotion
import com.pantrixui.android.components.chart.common.drawNoData
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/** The parts a chart is laid out from, besides the strips of its places, which are numbered from nought. */
internal enum class ChartSlot {
    Legend,
    Plot,
    Tooltip,
    Zoom,
    Navigator
}

/**
 * What a plot is drawn with.
 *
 * @property holder Where the plot was last laid out.
 * @property lines Which of its lines are drawn.
 * @property writing What is written around it.
 * @property moving Its values, on their way where they are changing.
 * @property saysNoData Whether the plot writes the theme's words for having no data where it has none: not on a
 *   screen where the caller shows their own in its place. A file the chart is exported as says them.
 */
@Stable
internal class PlotScene(
    val holder: PlotHolder,
    val lines: PlotLines,
    val writing: ChartWriting,
    val moving: ValuesInMotion,
    val saysNoData: Boolean = true
)

/**
 * What pointing at a chart does.
 *
 * @property state Where the place that is pointed at is kept.
 * @property tooltip The chart's tooltip, which says whether a place's series are pointed at together and whether a
 *   line marks the place. A chart with none points at them together, and marks the place.
 * @property onSelect What a press on a value calls.
 * @property report Where a press is reported.
 * @property zoom What lets the reader look closer at a part of the chart, where the chart has it.
 */
@Stable
internal class Pointing(
    val state: ChartState,
    val tooltip: ChartTooltip?,
    val onSelect: ((ChartPoint) -> Unit)?,
    val report: ChartReport,
    val zoom: ChartZoom? = null
) {
    val shared: Boolean get() = tooltip?.shared ?: true
    val crosshair: Boolean get() = tooltip?.crosshair ?: true
    val pin: Boolean get() = tooltip?.pin ?: false
}

/** The measures a plot is laid out by, from a chart's style. */
internal fun Density.plotMetrics(style: ChartStyle): PlotMetrics = PlotMetrics(
    labelGap = style.labelGap.toPx(),
    tickSpacing = style.tickSpacing.toPx(),
    // The ring around a value that is pointed at is as far from it as that value's mark is wide.
    reach = style.selectedMarkerSize.toPx(),
    barGap = style.barGap.toPx(),
    barMaxWidth = style.barMaxWidth.toPx(),
    barRadius = style.barRadius.toPx(),
    barBandShare = style.barBandShare,
    stackGap = style.stackGap.toPx()
)

/**
 * The plot: the grid, the axes and the series, drawn where the chart laid them out, and what points at them. One
 * stop for Tab, and to a screen reader the chart's [description], with the places in view where a part of them is: a
 * chart that has a navigator has them said there.
 */
@Composable
internal fun PlotCanvas(
    chart: ChartParts,
    scene: PlotScene,
    pointing: Pointing,
    description: String,
    empty: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier
) {
    val look = chart.look
    val platform = PantrixTheme.platform
    val source = remember { MutableInteractionSource() }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val hand = remember(scene.holder) { PlotHand(scene.holder, chart, pointing) }
    val seen by remember(chart, scene.holder) { derivedStateOf { chart.seenIn(scene.holder.geometry) } }
    val part = seen.takeUnless { pointing.zoom?.navigator == true }
    SideEffect {
        hand.chart = chart
        hand.pointing = pointing
    }
    Box(
        modifier = modifier
            .pantrixTestTag(look.tag?.let { "$it.Plot" })
            .focusRing(source, PantrixTheme.shapes.sm, look.paint.ring, platform.focusRingWidth)
            .onFocusChanged { if (!it.isFocused) hand.leftByFocus() }
            .focusable(interactionSource = source)
            .onKeyEvent { hand.key(it, rtl) }
            .pointerInput(hand) { followPointer(hand) }
            .pointerInput(hand) { detectTapGestures { hand.press(it) } }
            .pointerInput(hand) {
                // A mouse, which points by being over the plot, takes the places of a part in view with it; a finger
                // points at the place it is on, as it does in a chart that shows all of them.
                detectHorizontalDragGestures(onDragStart = { hand.point(it) }) { change, by ->
                    if (!(hand.mouse && !hand.turned && hand.zoom.drag(by))) hand.point(change.position)
                }
            }
            .pointerInput(hand) { followMouseDown(hand) }
            // After the drag, so that it is asked first: what two fingers do is theirs, and no drag of one.
            .pointerInput(hand) { followTwoFingers(hand) }
            .semantics {
                contentDescription = description
                role = Role.Image
                part?.let { stateDescription = chart.reading.strings.inView(it) }
            }
            .drawBehind {
                val geometry = scene.holder.geometry ?: return@drawBehind
                val pointed = pointing.state.selection?.let { selection ->
                    Pointed(chart.model.indexOf(selection.x), selection.series, pointing.crosshair)
                }
                drawChart(chart, scene, geometry, pointed)
            }
    ) {
        if (empty != null && chart.empty) ChartEmpty({ scene.holder.geometry?.onScreen?.center }, look, empty)
        SaidByKeys(source) { hand.goneTo?.let { chart.saidAt(it, pointing.shared) } }
    }
}

/**
 * Everything a chart's plot draws, as [geometry] laid it out: the grid, the axes and what is written beside them,
 * and in the plot the series, the marks and the place that is [pointed] at. On a screen and, with no place pointed
 * at, in a file the chart is exported as. A turned plot is drawn in its own frame and turned onto the screen, and
 * what is written stays upright.
 */
internal fun DrawScope.drawChart(
    chart: ChartParts,
    scene: PlotScene,
    geometry: PlotGeometry,
    pointed: Pointed?
) {
    val width = chart.look.style.gridWidth.toPx()
    if (width > 0f) inFrameOf(geometry) { drawFrameLines(geometry, scene.lines, chart.look, width) }
    drawFrameWords(geometry, chart.look, scene.writing)
    inFrameOf(geometry) {
        if (geometry.windowed) {
            // A part of the places is in view: what stands before it and after it is cut at the plot's sides, and
            // nothing else of the box is, which a turned plot has across its frame.
            val box = geometry.fromScreen(Rect(Offset.Zero, size))
            clipRect(left = geometry.plot.left, top = box.top, right = geometry.plot.right, bottom = box.bottom) {
                drawPlot(chart, scene, geometry, pointed)
            }
        } else {
            drawPlot(chart, scene, geometry, pointed)
        }
    }
    if (chart.empty && scene.saysNoData) {
        drawNoData(scene.writing, chart.reading.noData, chart.look.paint.label, geometry.onScreen.center)
    }
}

/**
 * What is drawn in the plot: the marks that stand behind the series, the series, the marks in front of them, the
 * marks' words, the values written at the series, and what is pointed at.
 */
private fun DrawScope.drawPlot(
    chart: ChartParts,
    scene: PlotScene,
    geometry: PlotGeometry,
    pointed: Pointed?
) {
    val look = chart.look
    val runs = chart.shown.map { run ->
        val color = look.paint.of(run.place, run.series.color)
        val moving = scene.moving
        val ends = moving.highsOf(run) to moving.lowsOf(run)
        DrawnRun(run, color, moving.valuesOf(run), moving.basesOf(run), ends.first, ends.second)
    }
    // As they stand at this moment, with the values that are on their way where they are changing: as the chart
    // knows them to stand already, while none is on its way.
    val still = runs.all { it.values === it.run.values && it.bases === it.run.bases }
    val stand = when {
        still -> chart.stand
        else -> standOf(chart.shown, runs.map { it.values }, runs.map { it.bases }, chart.percent)
    }
    val marks = chart.marks.mapNotNull { geometry.lay(it, chart.model::indexOf) }
    drawMarks(marks, look, inFront = false)
    if (pointed != null) drawPointedBand(geometry, pointed, look)
    drawSeries(geometry, runs, stand, look, scene.moving.shown.value)
    drawMarks(marks, look, inFront = true)
    drawMarkWords(geometry, marks, look, scene.writing)
    if (chart.labelled) {
        val keepOff = keptOff(geometry, marks, look, scene.writing)
        asFarAsShown(geometry, look, scene.moving.shown.value) {
            drawDataLabels(geometry, runs, stand, look, scene.writing, keepOff, chart.labelWords)
        }
    }
    if (pointed != null) drawPointed(geometry, runs, stand, pointed, look)
}

/** A mouse over the plot points at the place under it, and lets go of it as it leaves. */
private suspend fun PointerInputScope.followPointer(hand: PlotHand) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull() ?: continue
            hand.mouse = change.type == PointerType.Mouse
            if (hand.mouse) {
                when (event.type) {
                    PointerEventType.Move, PointerEventType.Enter -> {
                        hand.point(change.position, hovers = true)
                    }

                    PointerEventType.Exit -> {
                        hand.left()
                    }

                    PointerEventType.Scroll -> {
                        // A mouse's wheel turned while Ctrl is held looks closer.
                        val zooming = event.keyboardModifiers.isCtrlPressed
                        if (hand.zoom.wheel(change.scrollDelta, change.position, zooming)) change.consume()
                    }
                }
            }
        }
    }
}

/**
 * A mouse dragged up or down a plot whose places go down its side takes the places of a part in view with it, as one
 * dragged along a plot whose places go along its foot does. A finger is left to what the chart stands in, a page that
 * scrolls: two of them take the places with them.
 */
private suspend fun PointerInputScope.followMouseDown(hand: PlotHand) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        if (down.type == PointerType.Mouse && hand.turned) {
            val moved = awaitVerticalTouchSlopOrCancellation(down.id) { change, over ->
                if (hand.zoom.drag(over)) change.consume()
            }
            if (moved != null) {
                verticalDrag(moved.id) { change -> if (hand.zoom.drag(change.positionChange().y)) change.consume() }
            }
        }
    }
}

/**
 * Two fingers on the plot look closer and further off, and take the places along with them, in a chart that can be
 * looked at closer: in any other they are left to what the chart stands in.
 */
private suspend fun PointerInputScope.followTwoFingers(hand: PlotHand) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false)
        do {
            val event = awaitPointerEvent()
            val fingers = event.changes.count { it.pressed }
            val between = event.calculateCentroid()
            if (fingers > 1 && hand.zoom.pinch(event.calculateZoom(), event.calculatePan(), between)) {
                // What the first finger pointed at before the second came down is let go of.
                hand.left()
                event.changes.forEach { if (it.positionChanged()) it.consume() }
            }
        } while (event.changes.any { it.pressed })
    }
}

/**
 * The strips a screen reader finds a chart's places by: one over each place, as tall as the plot, that says the
 * place and the values the series have there. They are drawn as nothing and take no press of a pointer, which goes
 * through them to the plot.
 *
 * A strip is pressed for the first of the series that have a value there. A finger presses the others by being nearest
 * to them; here each is an action of the strip, called by its series' name. The press points at the place, and at the
 * one series there where the tooltip tells the series apart: where it is not [shared].
 *
 * A chart of more places than [MOST_STRIPS] has none: that many stops are no way to read a chart.
 */
@Composable
internal fun PlotStrips(
    chart: ChartParts,
    state: ChartState,
    shared: Boolean,
    onSelect: ((ChartPoint) -> Unit)?,
    report: ChartReport
) {
    val places = chart.model.places
    if (places.size > MOST_STRIPS) return
    val tag = chart.look.tag
    places.forEachIndexed { index, place ->
        key(index) {
            val points = remember(chart, index) { chart.pointsAt(index, series = null) }
            val said = remember(chart, index) {
                chart.reading.strings.spoken(chart.reading.places[index], chart.rowsAt(index, series = null))
            }
            Box(
                Modifier
                    .layoutId(index)
                    .pantrixTestTag(tag?.let { "$it.Point_${index + 1}" })
                    .semantics {
                        contentDescription = said
                        if (onSelect != null && points.isNotEmpty()) {
                            fun pressed(point: ChartPoint): Boolean {
                                state.selection = ChartSelection(place, series = point.series.takeUnless { shared })
                                onSelect(point)
                                report.selected(point.series)
                                return true
                            }
                            onClick { pressed(points.first()) }
                            if (points.size > 1) {
                                customActions = points.drop(1).map { point ->
                                    CustomAccessibilityAction(point.name) { pressed(point) }
                                }
                            }
                        }
                    }
            )
        }
    }
}

/**
 * The tooltip of the place that is pointed at, while one is and a series has a value there. A place that is out of
 * sight, before or after the part of the places that [holder]'s plot has in view, has none: it has nothing to
 * stand beside, and a card that is only not placed would still be found by a screen reader. A chart that shows all
 * its places always, as a radar does, gives no holder.
 */
@Composable
internal fun PlotTooltip(
    chart: ChartParts,
    state: ChartState,
    tooltip: ChartTooltip,
    holder: PlotHolder? = null
) {
    val selection = state.selection ?: return
    val index = chart.model.indexOf(selection.x)
    val geometry = holder?.geometry
    val outOfSight = geometry != null && geometry.xs.getOrNull(index)?.let(geometry::inView) == false
    val points = remember(chart, selection, tooltip.shared) {
        val series = selection.series.takeUnless { tooltip.shared }
        chart.rowsAt(index, series)
    }
    if (points.isEmpty() || outOfSight) return
    ChartTooltipCard(
        heading = chart.reading.places[index],
        points = points,
        // A stack's total is of no series, and has no sample.
        // A step that takes away and a candle that falls have the texture of the way down.
        swatches = points.map { point ->
            val levels = chart.stand.levels.firstOrNull { it.run.series.key == point.series }
            val swatch = levels?.run?.swatchIn(chart.look) ?: Swatch.None
            if (levels?.falls(index) == true) swatch.copy(pattern = fallingPattern(chart.look)) else swatch
        },
        content = tooltip.content,
        look = chart.look,
        modifier = Modifier.layoutId(ChartSlot.Tooltip),
        onClose = { state.selection = null }.takeIf { state.holds(tooltip.pin) }
    )
}

/** How many places a chart can have and still give a screen reader a stop for each. */
internal const val MOST_STRIPS = 200
