package com.pantrixui.android.components.container.common

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.stylusHoverIcon
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.platform.PantrixPointerIcons
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.math.abs
import kotlin.math.sign

/**
 * A pane handle's looks, from the scaffold's style: the mark it draws in the gap, [width] by [height], and the strip
 * [target] wide that a finger or a pointer catches it by.
 */
internal class HandleLook(
    val width: Dp,
    val height: Dp,
    val target: Dp
)

/**
 * The handle in the gap between two panes, by which one of them is made wider and narrower: the pane at the start
 * where it [growsTowardsEnd], the one at the end otherwise. [span] is that pane's width and the least and most it may
 * be, in dp, read at each move, and [onWidth] sets the width a move makes of it, already kept within them. [room] is
 * the width of the panes' room, in dp, of which a screen reader is told the pane's share. Where the panes are
 * [stacked], one above the other, the handle lies across the gap, and the pane's width is its height: the pane above
 * where it [growsTowardsEnd], downwards.
 *
 * A finger, a stylus and a mouse drag it, and it shows a short bar in [colors] that darkens under the pointer and in
 * the drag; the pointer over it is one that resizes. Its strip is a finger's width, and where the gap is narrower it
 * lies over the panes' edges: a touch on it reaches the pane under it too, so that a tap there goes to what the pane
 * has there, and only a drag along the handle's way moves it. A mouse on the strip is the handle's alone.
 *
 * A keyboard comes to it after the pane before it: the arrow that points to the other pane makes the pane a step
 * wider, the other a step narrower, Home and End as narrow and as wide as it may be, and the bar is then in the
 * focused colour. TalkBack is told the pane's share of the room, under [name], as a value that can be set.
 */
@Composable
internal fun PaneHandle(
    span: () -> PaneSpan,
    onWidth: (Float) -> Unit,
    room: () -> Float,
    growsTowardsEnd: Boolean,
    name: String,
    look: HandleLook,
    tag: String?,
    colors: PaneHandleColors,
    stacked: Boolean = false
) {
    val rightToLeft = LocalLayoutDirection.current == LayoutDirection.Rtl
    val density = LocalDensity.current
    val source = remember { MutableInteractionSource() }
    val color = barColor(source, colors)
    val spanNow by rememberUpdatedState(span)
    val setOnWidth by rememberUpdatedState(onWidth)
    // The width is read at each move, so that moves that come faster than the frames add up.
    val setWidth = { to: Float ->
        val now = spanNow()
        setOnWidth(to.coerceIn(now.least, now.most))
    }
    // The pane grows towards the other: to the right for one at the start of a row read from the left, and down for
    // the one above.
    val widerIsForward = if (stacked) growsTowardsEnd else growsTowardsEnd != rightToLeft
    val forward by rememberUpdatedState(widerIsForward)
    val grip: (Float) -> Unit = remember(density) {
        { moved ->
            val by = with(density) { moved.toDp().value }
            setWidth(spanNow().width + if (forward) by else -by)
        }
    }
    val icon = if (stacked) PantrixPointerIcons.ResizeVertical else PantrixPointerIcons.ResizeHorizontal
    val now = span()
    val share = PantrixTheme.strings.percent(now.width / room().coerceAtLeast(1f))
    // The strip it is caught by runs along the gap: as tall as the panes, or as wide where they are stacked.
    val strip = if (stacked) {
        Modifier.fillMaxWidth().height(look.target)
    } else {
        Modifier.width(look.target).fillMaxHeight()
    }
    Box(
        modifier = Modifier
            .pantrixTestTag(tag)
            .then(strip)
            .then(SharedWithPanes)
            .hoverable(source)
            .pointerHoverIcon(icon)
            .stylusHoverIcon(icon)
            .dragAlong(
                orientation = if (stacked) Orientation.Vertical else Orientation.Horizontal,
                source = source,
                onDelta = grip
            )
            .onKeyEvent { event ->
                val move = event.handleMove(widerIsForward, stacked)
                if (move != null && event.type == KeyEventType.KeyDown) setWidth(move.from(spanNow()))
                move != null
            }
            .focusable(interactionSource = source)
            .semantics {
                contentDescription = name
                stateDescription = share
                progressBarRangeInfo = ProgressBarRangeInfo(now.width, now.least..now.most)
                setProgress { to ->
                    setWidth(to)
                    true
                }
            }
            .drawHandle(look, color, stacked)
    )
}

/** The colour of the handle's bar in [colors]: focused in the focus, hovered under the pointer and in a drag. */
@Composable
private fun barColor(
    source: MutableInteractionSource,
    colors: PaneHandleColors
): Color {
    val hovered by source.collectIsHoveredAsState()
    val dragged by source.collectIsDraggedAsState()
    val focused by source.collectIsFocusedAsState()
    return when {
        focused -> colors.focusedBar
        hovered || dragged -> colors.hoveredBar
        else -> colors.bar
    }
}

/**
 * Drags the handle along [orientation] by a pointer that went down on its strip, telling [onDelta] each move along it,
 * in pixels, and [source] that a drag started and ended.
 *
 * The handle hears the pointer before a pane under its strip does: Compose puts what lies under a layout that shares a
 * pointer with its siblings below it in the pointer's path, and those below are told of a move first in the main pass
 * (`HitPathTracker.addHitPath`). So the drag is found in the first pass, and once the pointer has moved past the slop
 * along the handle's way the handle takes each move, and a pane that scrolls the same way does not. A tap, and a
 * pointer that a pane took first by a move across the handle's way, are the pane's. The slop is Compose's own
 * (`DragGestureDetector`): a touch's, and a small share of it for a mouse.
 */
private fun Modifier.dragAlong(
    orientation: Orientation,
    source: MutableInteractionSource,
    onDelta: (Float) -> Unit
): Modifier = pointerInput(orientation, source, onDelta) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        val slop = viewConfiguration.touchSlop * if (down.type == PointerType.Mouse) MOUSE_SLOP_SHARE else 1f
        val past = awaitSlopAlong(down.id, orientation, slop) ?: return@awaitEachGesture
        val start = DragInteraction.Start()
        source.tryEmit(start)
        var ended = false
        try {
            onDelta(past)
            while (!ended) {
                val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id }
                ended = change == null || !change.pressed
                if (!ended && change != null) {
                    val moved = change.positionChange().along(orientation)
                    change.consume()
                    onDelta(moved)
                }
            }
        } finally {
            source.tryEmit(if (ended) DragInteraction.Stop(start) else DragInteraction.Cancel(start))
        }
    }
}

/**
 * Waits in the first pass for the pointer [pointer] to move past [slop] along [orientation], and takes that move: the
 * part past the slop, or null where the pointer is lifted or another took it first.
 */
private suspend fun AwaitPointerEventScope.awaitSlopAlong(
    pointer: PointerId,
    orientation: Orientation,
    slop: Float
): Float? {
    var moved = 0f
    var past: Float? = null
    var lost = false
    while (past == null && !lost) {
        val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == pointer }
        lost = change == null || !change.pressed || change.isConsumed
        if (!lost && change != null) {
            moved += change.positionChange().along(orientation)
            if (abs(moved) > slop) {
                change.consume()
                past = moved - slop * sign(moved)
            } else {
                // What a pane under the strip took, by a move across the handle's way, stays the pane's.
                awaitPointerEvent(PointerEventPass.Final)
                lost = change.isConsumed
            }
        }
    }
    return past
}

/** How far this move goes along [orientation]. */
private fun Offset.along(orientation: Orientation): Float = if (orientation == Orientation.Horizontal) x else y

/**
 * Shares a touch on the handle's strip with the pane under it: the handle hears it first and takes it once it drags
 * along its way, and what the pane has there hears it next, so that a tap on a strip wider than the gap is the pane's.
 *
 * A mouse is not shared. A pane under the strip would be told that the mouse is over it too, and a pane with a pointer
 * icon of its own, a text's, would leave the default one in its place as the mouse goes on into it: Compose shows a
 * node's icon as the pointer comes onto it, and the default one as the pointer leaves the handle. A touch is shared
 * until a pointer on the strip says it is a mouse.
 */
private data object SharedWithPanes : ModifierNodeElement<SharingNode>() {
    override fun create(): SharingNode = SharingNode()

    override fun update(node: SharingNode) = Unit
}

/** A node that lets the layout it is on share a pointer with the siblings under it, unless it is a mouse. */
private class SharingNode :
    Modifier.Node(),
    PointerInputModifierNode {
    private var mouse = false

    override fun onPointerEvent(
        pointerEvent: PointerEvent,
        pass: PointerEventPass,
        bounds: IntSize
    ) {
        // Whether a pointer is shared is asked as it is found, before it is heard: the last one heard answers.
        if (pass == PointerEventPass.Initial) mouse = pointerEvent.changes.any { it.type == PointerType.Mouse }
    }

    override fun onCancelPointerInput() = Unit

    override fun sharePointerInputWithSiblings(): Boolean = !mouse
}

/** The handle's bar in the middle of its strip, with round ends: upright, or lying across where it is [stacked]. */
private fun Modifier.drawHandle(
    look: HandleLook,
    color: Color,
    stacked: Boolean
): Modifier = drawBehind {
    val thick = look.width.toPx()
    val mark = if (stacked) {
        Size(minOf(look.height.toPx(), size.width), thick)
    } else {
        Size(thick, minOf(look.height.toPx(), size.height))
    }
    drawRoundRect(
        color = color,
        topLeft = Offset((size.width - mark.width) / 2, (size.height - mark.height) / 2),
        size = mark,
        cornerRadius = CornerRadius(thick / 2)
    )
}

/** What a key does to a pane's width at its handle. */
private enum class HandleMove {
    Wider,
    Narrower,
    Narrowest,
    Widest;

    /** The width this move makes of [span]'s, in dp: a step wider or narrower, or one of its ends. */
    fun from(span: PaneSpan): Float = when (this) {
        Wider -> span.width + HANDLE_STEP.value
        Narrower -> span.width - HANDLE_STEP.value
        Narrowest -> span.least
        Widest -> span.most
    }
}

/**
 * What this key does to the pane's width: the arrow that points to the other pane widens it, the right one or, where
 * the panes are [stacked], the down one where [widerIsForward]; Home makes it as narrow as it may be and End as wide.
 */
private fun KeyEvent.handleMove(
    widerIsForward: Boolean,
    stacked: Boolean
): HandleMove? {
    val forward = if (stacked) Key.DirectionDown else Key.DirectionRight
    val back = if (stacked) Key.DirectionUp else Key.DirectionLeft
    return when (key) {
        forward -> if (widerIsForward) HandleMove.Wider else HandleMove.Narrower
        back -> if (widerIsForward) HandleMove.Narrower else HandleMove.Wider
        Key.MoveHome -> HandleMove.Narrowest
        Key.MoveEnd -> HandleMove.Widest
        else -> null
    }
}

/** The share of a touch's slop a mouse is let move before it drags the handle: Compose's, 0.125dp of 18dp. */
private const val MOUSE_SLOP_SHARE = 1f / 144

/** How much wider or narrower an arrow key makes the pane. */
private val HANDLE_STEP = 16.dp
