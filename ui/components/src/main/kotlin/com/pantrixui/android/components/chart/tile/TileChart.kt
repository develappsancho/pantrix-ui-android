package com.pantrixui.android.components.chart.tile

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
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
import com.pantrixui.android.components.chart.cartesian.ChartSlot
import com.pantrixui.android.components.chart.cartesian.ZoomButtons
import com.pantrixui.android.components.chart.cartesian.inView
import com.pantrixui.android.components.chart.common.ChartEmpty
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLegendPosition
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartReport
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.ChartTooltipCard
import com.pantrixui.android.components.chart.common.ChartWithTools
import com.pantrixui.android.components.chart.common.ChartWriting
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.common.SaidByKeys
import com.pantrixui.android.components.chart.common.ValuesInMotion
import com.pantrixui.android.components.chart.common.WindowHand
import com.pantrixui.android.components.chart.common.checkChartContrast
import com.pantrixui.android.components.chart.common.drawNoData
import com.pantrixui.android.components.chart.common.exportTools
import com.pantrixui.android.components.chart.common.followMouseDrag
import com.pantrixui.android.components.chart.common.followTwoFingers
import com.pantrixui.android.components.chart.common.followWheel
import com.pantrixui.android.components.chart.common.patternOf
import com.pantrixui.android.components.chart.common.rememberChartReport
import com.pantrixui.android.components.chart.common.rememberChartWriting
import com.pantrixui.android.components.chart.common.toolsOf
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.ChartPicture
import com.pantrixui.android.components.chart.export.PictureOf
import com.pantrixui.android.components.chart.export.PicturePart
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import com.pantrixui.android.foundation.token.typography.ProvidePantrixTextStyle

/**
 * What stands about a chart of rectangles, and what the chart is.
 *
 * @property legend Where what stands at the chart's side stands.
 * @property side What stands there, where anything does: a heatmap's scale of colours.
 * @property tooltip The tooltip, where the chart has one.
 * @property component The name the chart is reported under.
 * @property part What a rectangle is called in the chart's tags, and in small letters in its reports: a `Cell`, a
 *   `Tile`.
 * @property empty What the chart shows while it has no value to draw, in the place of the theme's words for it.
 * @property export What lets the reader take the chart out of the app as a file, where it can be.
 * @property pictured What stands under the rectangles in the chart's file, made with what it is written with:
 *   the scale of a heatmap's colours, where it shows one.
 * @property zoom What lets the reader look closer at a part of the chart, where it can be: a Gantt chart's time.
 * @property ends What the caller has at the rectangles' ends, outside the plot: a funnel's stage's head and foot.
 */
@Stable
@Suppress("LongParameterList") // What stands about the chart, what it is, and the parts it may have.
internal class TileFrame(
    val legend: ChartLegend?,
    val side: (@Composable (Modifier) -> Unit)?,
    val tooltip: ChartTooltip?,
    val component: String,
    val part: String,
    val empty: (@Composable () -> Unit)? = null,
    val export: ChartExport? = null,
    val pictured: ((ChartWriting) -> PicturePart)? = null,
    val zoom: ChartZoom? = null,
    val ends: TileEnds? = null
)

/**
 * What a chart of rectangles is drawn with.
 *
 * @property holder Where its rectangles were last laid out.
 * @property writing What is written in them and about them.
 * @property moving How much of the chart has come in.
 * @property noData What the chart writes in its middle where it has no value to show, and null where it has.
 */
@Stable
private class TileScene(
    val holder: TileHolder,
    val writing: ChartWriting,
    val moving: ValuesInMotion,
    val noData: String?
)

/**
 * A chart of rectangles: what stands at its side, the rectangles, the boxes a screen reader finds them by, and the
 * tooltip of the one that is pointed at.
 */
@Composable
internal fun TileBox(
    parts: TileParts,
    frame: TileFrame,
    state: ChartState,
    description: String,
    onSelect: ((ChartPoint) -> Unit)?,
    modifier: Modifier
) {
    val look = parts.look
    val holder = remember { TileHolder() }
    val motion = PantrixTheme.motion
    val moving = remember { ValuesInMotion(still = motion.reduceMotion) }
    LaunchedEffect(moving, motion) { moving.comeIn(motion) }
    val report = rememberChartReport(look.tag, component = frame.component, what = frame.part.lowercase())
    val writing = rememberChartWriting()
    val density = LocalDensity.current
    val legend = frame.legend.takeIf { frame.side != null }
    val ends = frame.ends
    val policy = remember(parts, legend, holder, state, writing, density, ends) {
        val gap = with(density) { look.style.sliceGap.toPx() }
        val labelGap = with(density) { look.style.labelGap.toPx() }
        val pad = with(density) { TILE_PAD.toPx() }
        TileMeasurePolicy(
            legend = legend,
            style = look.style,
            holder = holder,
            plot = { size, rtl -> parts.lay(size, TileRoom(writing::size, gap, labelGap, pad, rtl)) },
            pointed = { parts.indexOf(state.selection) },
            ends = ends
        )
    }
    // A screen reader goes through the chart's parts in the order they are built, as the keys go through them in
    // the order they are placed (TileMeasurePolicy): what stands at the chart's side before the rectangles where
    // it stands above them or where lines start, and after them otherwise.
    val sideFirst = legend?.position == ChartLegendPosition.Top || legend?.position == ChartLegendPosition.Start
    val side: @Composable () -> Unit = { if (legend != null) frame.side?.invoke(Modifier.layoutId(ChartSlot.Legend)) }
    val tools = tileTools(parts, frame, TileScene(holder, writing, moving, PantrixTheme.strings.noData), state, report)
    val chart = modifier.pantrixTestTag(look.tag).checkChartContrast(look.paint).semantics { isTraversalGroup = true }
    ChartWithTools(tools, look.style.labelGap, chart) { laid ->
        Layout(
            content = {
                if (sideFirst) side()
                // A chart with no value to show says so, in the middle of its box and to a screen reader, unless its
                // caller shows their own there.
                val empty = frame.empty?.takeIf { parts.indexes.isEmpty() }
                val noData = PantrixTheme.strings.noData.takeIf { parts.indexes.isEmpty() && frame.empty == null }
                val told = listOfNotNull(description, noData).joinToString(PantrixTheme.strings.sentenceSeparator)
                val scene = TileScene(holder, writing, moving, noData)
                val pin = frame.tooltip?.pin ?: false
                TileCanvas(parts, scene, TilePointing(state, onSelect, report, pin), told, empty, frame.zoom)
                TileBoxes(parts, frame.part, TilePointing(state, onSelect, report, pin))
                ends?.let { TileEndsOf(parts, it) }
                if (!sideFirst) side()
                frame.tooltip?.let { TileTooltip(parts, state, it) }
            },
            modifier = laid,
            measurePolicy = policy
        )
    }
}

/**
 * The chart's own buttons, where it has any: those that look closer at it, and the one that takes it out of the app
 * as a file of what [scene] draws, where it says nothing in its middle of having no data unless it has none.
 */
private fun tileTools(
    parts: TileParts,
    frame: TileFrame,
    scene: TileScene,
    state: ChartState,
    report: ChartReport
): (@Composable () -> Unit)? {
    val zoom = frame.zoom?.takeIf { it.buttons }
    return toolsOf(
        zoom?.let { { ZoomButtons(it, state, report, parts.look, turned = false) } },
        exportTools(frame.export, parts.look, report) { of ->
            val noData = scene.noData.orEmpty()
            parts.picture(scene.holder, of, frame.pictured?.invoke(scene.writing), scene.writing, noData)
        }
    )
}

/**
 * The chart's picture, as it was last laid out in [holder]: its rectangles as they are, with none pointed at,
 * [under] them what stands there, and in their middle the theme's words for no data, [noData], where it has none.
 * Null for a chart that has not been laid out yet.
 */
private fun TileParts.picture(
    holder: TileHolder,
    of: PictureOf,
    under: PicturePart?,
    writing: ChartWriting,
    noData: String
): ChartPicture? {
    val geometry = holder.geometry ?: return null
    return of.picture(holder.box, under) {
        drawTiles(geometry, NONE, 1f, look, writing) { index -> patternOf(index) }
        if (indexes.isEmpty()) drawNoData(writing, noData, look.paint.label, center)
    }
}

/**
 * The rectangles, drawn where the chart laid them out, and what points at them. One stop for Tab, and to a screen
 * reader the chart's [description], with the part in view where the chart is looked at closer.
 */
@Composable
@Suppress("LongParameterList") // The chart, what draws it, what points at it, what it says, and what looks closer.
private fun TileCanvas(
    parts: TileParts,
    scene: TileScene,
    pointing: TilePointing,
    description: String,
    empty: (@Composable () -> Unit)?,
    zoom: ChartZoom?
) {
    val look = parts.look
    val platform = PantrixTheme.platform
    val source = remember { MutableInteractionSource() }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val hand = remember(scene.holder) { TileHand(scene.holder, parts, pointing) }
    val strings = PantrixTheme.strings
    val seen by remember(scene.holder) { derivedStateOf { scene.holder.geometry?.window?.said } }
    val window = remember(scene.holder) {
        WindowHand({ scene.holder.geometry?.window?.box }, false, pointing.state, zoom, pointing.report, rtl)
    }
    SideEffect {
        hand.parts = parts
        hand.pointing = pointing
        window.state = pointing.state
        window.zoom = zoom
        window.report = pointing.report
        window.rtl = rtl
        // The keys go to no task that is out of view: one they go to is brought into it.
        hand.bring = { index -> scene.holder.geometry?.of(index)?.drawn?.let(window::showDrawn) }
    }
    Box(
        modifier = Modifier
            .layoutId(ChartSlot.Plot)
            .pantrixTestTag(look.tag?.let { "$it.Plot" })
            .focusRing(source, PantrixTheme.shapes.sm, look.paint.ring, platform.focusRingWidth)
            .onFocusChanged { if (!it.isFocused) hand.left(focus = true) }
            .focusable(interactionSource = source)
            .onKeyEvent { event -> window.keyOf(event, hand.pointedAt()) || hand.key(event) }
            .pointerInput(hand) { followPointer(hand) }
            .pointerInput(hand) { detectTapGestures { hand.press(it) } }
            .thenIf(zoom != null) {
                pointerInput(window) { followWheel { window } }
                    .pointerInput(window) { followMouseDrag { window } }
                    // After the drag, so that it is asked first: what two fingers do is theirs.
                    .pointerInput(window) { followTwoFingers({ window }) { hand.left() } }
            }
            .semantics {
                contentDescription = description
                role = Role.Image
                seen?.let { stateDescription = strings.inView(it) }
            }
            .drawBehind {
                val geometry = scene.holder.geometry ?: return@drawBehind
                val pointed = parts.indexOf(pointing.state.selection)
                drawTiles(geometry, pointed, scene.moving.shown.value, look, scene.writing, parts::patternOf)
                scene.noData?.let { drawNoData(scene.writing, it, look.paint.label, center) }
            }
    ) {
        // In the middle of the box, where the words would be.
        if (empty != null) ChartEmpty({ null }, look, empty)
        SaidByKeys(source) { hand.goneTo?.let { parts.said(parts.indexOf(it)) } }
    }
}

/** A mouse over the chart points at the rectangle under it, and lets go of it as it leaves the rectangles. */
private suspend fun PointerInputScope.followPointer(hand: TileHand) {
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
 * The boxes a screen reader finds the rectangles by: one on each, which says what the rectangle stands for. They
 * are drawn as nothing and take no press of a pointer, which goes through them to the chart. A chart of more than
 * two hundred rectangles has none, and is told by its description alone.
 */
@Composable
private fun TileBoxes(
    parts: TileParts,
    part: String,
    pointing: TilePointing
) {
    val tag = parts.look.tag
    val onSelect = pointing.onSelect
    parts.indexes.takeIf { it.size <= MOST_SAID }.orEmpty().forEachIndexed { place, index ->
        key(index) {
            val said = remember(parts, index) { parts.said(index).orEmpty() }
            Box(
                Modifier
                    .layoutId(index)
                    .pantrixTestTag(tag?.let { "$it.${part}_${place + 1}" })
                    .semantics {
                        contentDescription = said
                        if (onSelect != null) {
                            onClick {
                                parts.pointAt(index)?.let { point ->
                                    pointing.state.selection = parts.selectionOf(index)
                                    onSelect(point)
                                    pointing.report.selected(parts.reported(index))
                                }
                                true
                            }
                        }
                    }
            )
        }
    }
}

/**
 * What the caller has at each rectangle's two ends, each in a part of the layout of its own: given the chart's label
 * colour and the caption type, which it may set otherwise.
 */
@Composable
private fun TileEndsOf(
    parts: TileParts,
    ends: TileEnds
) {
    val type = PantrixTheme.typography.caption
    ProvidePantrixContentColor(parts.look.paint.label) {
        ProvidePantrixTextStyle(type) {
            parts.indexes.forEach { index ->
                key(index) {
                    ends.head?.let { head -> Box(Modifier.layoutId(TileEnd(index, head = true))) { head(index) } }
                    ends.foot?.let { foot -> Box(Modifier.layoutId(TileEnd(index, head = false))) { foot(index) } }
                }
            }
        }
    }
}

/** The tooltip of the rectangle that is pointed at, while one is. */
@Composable
private fun TileTooltip(
    parts: TileParts,
    state: ChartState,
    tooltip: ChartTooltip
) {
    val index = parts.indexOf(state.selection)
    val rows = remember(parts, index) { parts.rowsOf(index) }
    if (rows.isEmpty()) return
    ChartTooltipCard(
        heading = parts.headingOf(index),
        points = rows,
        swatches = rows.mapIndexed { place, row -> parts.swatchOf(row, place) },
        content = tooltip.content,
        look = parts.look,
        modifier = Modifier.layoutId(ChartSlot.Tooltip),
        onClose = { state.selection = null }.takeIf { state.holds(tooltip.pin) }
    )
}

/** The most rectangles a chart tells a screen reader one by one. */
private const val MOST_SAID = 200
