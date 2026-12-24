package com.pantrixui.android.components.chart.cartesian

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.stylusHoverIcon
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartCurve
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartWindow
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.platform.PantrixPointerIcons
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.math.max
import kotlin.math.min

/**
 * A chart's navigator: a strip under the plot, as wide as the plot, that all the chart's places lie on, with each
 * series drawn small along it and the part of the places that is in view marked. The part is dragged along the
 * strip, made wider and narrower by its two ends, and brought to where the strip is pressed. Where the places go
 * down the chart's side, as the plot was laid out, the strip stands beside the plot and goes down with them, its
 * series drawn small as the plot draws them, turned.
 *
 * It is one stop for Tab: the arrows move the part, Home and End take it to the first place and the last, and
 * plus, minus and nought do what they do on the plot. To a screen reader it is the range in view, from the first
 * place in view to the last.
 */
@Composable
internal fun PlotNavigator(
    chart: ChartParts,
    holder: PlotHolder,
    pointing: Pointing,
    modifier: Modifier = Modifier
) {
    val look = chart.look
    val strings = PantrixTheme.strings
    val platform = PantrixTheme.platform
    val source = remember { MutableInteractionSource() }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val now by rememberUpdatedState(pointing)
    val hand = remember(holder) { NavigatorHand(holder, { now }) }
    val overview = remember { Kept<List<Pair<Path, Color>>>() }
    val seen = holder.geometry?.seen
    val turned = holder.geometry?.turn != null
    val places = chart.reading.places
    var hovered by remember { mutableStateOf<Grip?>(null) }
    val icon = navigatorIcon(hand.held ?: hovered, turned)
    val said = if (seen == null || seen.isEmpty()) "" else strings.range(places[seen.first], places[seen.last])
    Box(
        modifier = modifier
            .pantrixTestTag(look.tag?.let { "$it.Navigator" })
            .focusRing(source, PantrixTheme.shapes.sm, look.paint.ring, platform.focusRingWidth)
            .focusable(interactionSource = source)
            .onKeyEvent { hand.key(it, rtl) }
            .navigatorPointer(hand, turned) { hovered = it }
            .pointerHoverIcon(icon)
            .stylusHoverIcon(icon)
            .semantics {
                contentDescription = strings.rangeInView
                stateDescription = said
            }
            .drawBehind {
                val track = hand.track() ?: return@drawBehind
                // Turned, the strip is drawn in a frame of its own as long as it is tall, as the plot is.
                val turn = PlotTurn(Rect(Offset.Zero, size), rtl).takeIf { turned }
                val room = turn?.plot?.size ?: size
                withTransform({ if (turn != null) transform(turn.matrix) }) {
                    drawOverview(chart, holder, track, room, overview)
                    drawPart(track, room, pointing.state.window, look)
                }
            }
    )
}

/**
 * What a pointer does on the navigator: a press brings the part in view to it, a drag takes along what it went down
 * on, and where it hovers, [onHover] is told the grip it would take there.
 */
private fun Modifier.navigatorPointer(
    hand: NavigatorHand,
    turned: Boolean,
    onHover: (Grip?) -> Unit
): Modifier =
    this
        .pointerInput(hand, turned) {
            hand.reach = GRIP_REACH.toPx()
            detectTapGestures { hand.tap(if (turned) it.y else it.x) }
        }
        .pointerInput(hand, turned) {
            awaitEachGesture {
                val at = awaitFirstDown(requireUnconsumed = false).position
                hand.pressedAt = if (turned) at.y else at.x
            }
        }
        .pointerInput(hand, turned) {
            if (turned) {
                detectVerticalDragGestures(
                    onDragStart = { hand.grab() },
                    onDragEnd = hand::release,
                    onDragCancel = hand::release
                ) { _, by -> hand.drag(by) }
            } else {
                detectHorizontalDragGestures(
                    onDragStart = { hand.grab() },
                    onDragEnd = hand::release,
                    onDragCancel = hand::release
                ) { _, by -> hand.drag(by) }
            }
        }
        .pointerInput(hand, turned) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent()
                    val at = event.changes.first().position
                    val along = if (turned) at.y else at.x
                    onHover(if (event.type == PointerEventType.Exit) null else hand.gripUnder(along))
                }
            }
        }

/**
 * The pointer over the navigator's strip: one that resizes, along the strip, over an end of the part in view and
 * while an end is dragged, so that a pointer finds the ends before it takes hold of one; the arrow elsewhere.
 */
internal fun navigatorIcon(
    grip: Grip?,
    turned: Boolean
): PointerIcon =
    when (grip) {
        Grip.Start, Grip.End -> if (turned) PantrixPointerIcons.ResizeVertical else PantrixPointerIcons.ResizeHorizontal
        Grip.Part, null -> PointerIcon.Default
    }

/**
 * What is made once and kept until what it was made from changes: the series drawn small along the strip, which
 * are the same lines however the part in view moves over them.
 */
internal class Kept<T : Any> {
    private var key: Any? = null
    private var made: T? = null

    /** What [make] made for [key], made anew only when [key] is another than the last. */
    fun of(
        key: Any,
        make: () -> T
    ): T {
        val had = made
        if (had != null && key == this.key) return had
        return make().also {
            made = it
            this.key = key
        }
    }
}

/**
 * The frame of the strip, [room] large, and each series that is drawn as a line through its values over all the
 * places: by the axis the series is read by, from the strip's foot to its top. A series of a stack that stands as
 * shares goes through its shares, which its axis reads.
 */
private fun DrawScope.drawOverview(
    chart: ChartParts,
    holder: PlotHolder,
    track: Track,
    room: Size,
    overview: Kept<List<Pair<Path, Color>>>
) {
    val geometry = holder.geometry ?: return
    val look = chart.look
    val hair = look.style.gridWidth.toPx()
    val inset = hair / 2f
    drawRect(
        color = look.paint.grid,
        topLeft = Offset(track.left + inset, inset),
        size = Size((track.wide - hair).coerceAtLeast(0f), (room.height - hair).coerceAtLeast(0f)),
        style = Stroke(hair)
    )
    val tall = room.height - 2 * OVERVIEW_INSET.toPx()
    val foot = room.height - OVERVIEW_INSET.toPx()
    val key = listOf(chart.shown, look.paint, track.left, track.right, track.rtl, room.height)
    val lines = overview.of(key) {
        chart.shown.map { run ->
            // All the places are on the strip, and the axes of all their values with them.
            val second = run.series.axis == ChartYAxis.Second
            val own = geometry.overallSecond?.takeIf { second } ?: geometry.overall
            val points = run.values.mapIndexed { index, value ->
                value?.let { chart.shareOf(run.series, index) ?: it }?.let {
                    Offset(track.x(geometry.shareAt(geometry.xs[index])), foot - own.share(it).coerceIn(0f, 1f) * tall)
                }
            }
            val path = Path()
            stretchesOf(points, connect = false).forEach { stretch ->
                val few = thinned(stretch, most = (track.wide * DENSE).toInt()) { it }
                PathTracer(path).trace(few, ChartCurve.Linear)
            }
            path to look.paint.of(run.place, run.series.color)
        }
    }
    val stroke = Stroke(OVERVIEW_LINE.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    lines.forEach { (path, color) -> drawPath(path, color, style = stroke) }
}

/** The part in view on a strip [room] large: a tint over it, a line around it, and a grip on each of its two ends. */
private fun DrawScope.drawPart(
    track: Track,
    room: Size,
    part: ChartWindow,
    look: ChartLook
) {
    val ends = listOf(track.x(part.start), track.x(part.endInclusive))
    val left = min(ends[0], ends[1])
    val right = max(ends[0], ends[1])
    val ink = look.paint.crosshair
    val hair = look.style.gridWidth.toPx()
    drawRect(ink.copy(alpha = ink.alpha * PART_TINT), Offset(left, 0f), Size(right - left, room.height))
    drawRect(
        color = ink,
        topLeft = Offset(left + hair / 2f, hair / 2f),
        size = Size((right - left - hair).coerceAtLeast(0f), (room.height - hair).coerceAtLeast(0f)),
        style = Stroke(hair)
    )
    val wide = GRIP_WIDTH.toPx()
    val tall = min(GRIP_HEIGHT.toPx(), room.height)
    listOf(left, right).forEach { x ->
        drawRoundRect(
            color = ink,
            topLeft = Offset(x - wide / 2f, (room.height - tall) / 2f),
            size = Size(wide, tall),
            cornerRadius = CornerRadius(wide / 2f)
        )
    }
}

/** How near an end of the part in view a pointer takes hold of it. */
private val GRIP_REACH: Dp = 12.dp

/** The grip on an end of the part in view. */
private val GRIP_WIDTH: Dp = 4.dp
private val GRIP_HEIGHT: Dp = 16.dp

/** How thick a series is drawn on the strip, and how far from the strip's top and foot its values stay. */
private val OVERVIEW_LINE: Dp = 1.dp
private val OVERVIEW_INSET: Dp = 4.dp

/** How much of its colour the tint over the part in view has. */
internal const val PART_TINT = 0.14f
