package com.pantrixui.android.components.overlay.sheet

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.gestures.DraggableState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Velocity
import com.pantrixui.android.components.overlay.modal.ModalPointer
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.math.abs
import kotlin.math.roundToInt

/** Where a sheet rests. */
internal enum class SheetStop {
    /** Fully open. */
    Full,

    /** Its top at the middle of the window. A sheet along the bottom edge only. */
    Half
}

/**
 * How far from where it rested a sheet must be let go, or how fast, to move on to the next stop that way.
 *
 * @property distance in pixels, from how much of the window the sheet covers along the way it moves.
 * @property velocity in pixels a second.
 */
internal class SheetThresholds(
    val distance: (sheetExtent: Float) -> Float,
    val velocity: Float
)

/**
 * Where a sheet sits, and the drags that move it.
 *
 * [offset] is how far the sheet is from its fully open place, towards the edge it lies along: below it for a sheet
 * along the bottom edge, nearer the end edge for one along that. The sheet follows a drag and never goes past fully
 * open. Let go farther from where it rested than [thresholds] say, or flung faster, it moves on to the next stop that
 * way, and otherwise settles back. How fast it was flung is [releaseVelocity], towards the sheet's edge being
 * positive: the speed the modal's window measured, not the one a drag on the sheet is told, which is the speed of a
 * finger the sheet does not see move.
 *
 * A sheet along the bottom edge rests fully open or, when [halfOpen] allows and what it holds is taller than half the
 * window, half open, where it first opens; from half open, or without that stop, the next stop down is closed, which
 * calls [onDismiss]. A sheet along the end edge has the one stop, and past it is closed.
 *
 * A drag reaches a sheet along the bottom edge anywhere on it: directly on the handle and the title, and through
 * nested scrolling from what it holds. A drag up on the content opens a half-open sheet before the content scrolls; a
 * drag down on content that is already at its top moves the sheet down only while [overscrollMovesSheet] allows.
 */
@Stable
internal class SheetDragState(
    private val thresholds: SheetThresholds,
    private val releaseVelocity: () -> Float,
    private val settleSpec: () -> AnimationSpec<Float>,
    private val isVisible: () -> Boolean,
    private val halfOpen: () -> Boolean,
    private val dismissible: () -> Boolean,
    private val overscrollMovesSheet: () -> Boolean,
    private val onDismiss: () -> Unit
) {
    /** How far from its fully open place the sheet is, towards its edge, in pixels. */
    var offset: Float by mutableFloatStateOf(0f)
        private set

    /** Where the sheet rests, or the stop it is on its way to. */
    var stop: SheetStop by mutableStateOf(SheetStop.Full)
        private set

    /** Whether the sheet has a half-open stop: [halfOpen] allows it and the content is taller than half the window. */
    var hasHalfStop: Boolean by mutableStateOf(false)
        private set

    private var halfPosition = 0f
    private var sheetExtent = 0f
    private var measured = false
    private var moving = false

    /** Moves the sheet for a drag on it; settling goes through it too, so a new drag stops a settle. */
    val draggable: DraggableState = DraggableState { delta -> move(delta) }

    /** Moves a sheet along the bottom edge for a drag that its scrollable content passes on. */
    val nestedScroll: NestedScrollConnection = object : NestedScrollConnection {
        // The finger moves up: a sheet below its fully open place rises before the content scrolls.
        override fun onPreScroll(
            available: Offset,
            source: NestedScrollSource
        ): Offset = if (available.y < 0f && source == NestedScrollSource.UserInput) {
            Offset(0f, move(available.y))
        } else {
            Offset.Zero
        }

        // The finger moves down past the content's top: the sheet follows, when it may.
        override fun onPostScroll(
            consumed: Offset,
            available: Offset,
            source: NestedScrollSource
        ): Offset = if (available.y > 0f && source == NestedScrollSource.UserInput && overscrollMovesSheet()) {
            Offset(0f, move(available.y))
        } else {
            Offset.Zero
        }

        // Only a gesture that moved the sheet settles it; a fling of the content alone is the content's.
        override suspend fun onPreFling(available: Velocity): Velocity = if (!restsOn(stop)) {
            settle()
            available
        } else {
            Velocity.Zero
        }
    }

    /**
     * Takes how much of the window the sheet covers along the way it moves, its height along the bottom edge and its
     * width along the end edge, and as much of the window, and places the stops.
     */
    fun updateStops(
        sheetExtent: Float,
        windowExtent: Float
    ) {
        this.sheetExtent = sheetExtent
        val halfVisible = windowExtent * SHEET_HALF_OPEN_FRACTION
        hasHalfStop = halfOpen() && sheetExtent > halfVisible
        halfPosition = if (hasHalfStop) sheetExtent - halfVisible else 0f
        if (!hasHalfStop && stop == SheetStop.Half) stop = SheetStop.Full
        if (!measured) {
            measured = true
            stop = if (hasHalfStop) SheetStop.Half else SheetStop.Full
            offset = positionOf(stop)
        } else if (!moving) {
            // The content or the window changed size: stay on the same stop.
            offset = positionOf(stop)
        }
    }

    /** Forgets the last opening, so the next one starts at its first stop. */
    fun reset() {
        offset = 0f
        stop = SheetStop.Full
        hasHalfStop = false
        measured = false
        moving = false
    }

    /** Moves the sheet [delta] pixels, between fully open and the farthest it may go, and returns how far it moved. */
    fun move(delta: Float): Float {
        val farthest = if (dismissible()) sheetExtent else positionOf(SheetStop.Half)
        val before = offset
        offset = (offset + delta).coerceIn(0f, farthest.coerceAtLeast(0f))
        if (offset != before) moving = true
        return offset - before
    }

    /** Once the finger lifts: moves on to the next stop, or settles back. */
    suspend fun settle() {
        val velocity = releaseVelocity()
        val from = positionOf(stop)
        if (restsOn(stop)) {
            offset = from
            moving = false
            return
        }
        val away = offset > from
        val far = abs(offset - from) > thresholds.distance(sheetExtent)
        val passed = far || (if (away) velocity else -velocity) > thresholds.velocity
        if (passed && away && closesNext) {
            onDismiss()
            // The sheet never hides itself: the caller hides it, and it leaves from where it was dragged to. Two
            // frames let that recomposition happen; a caller that keeps the sheet gets it back.
            withFrameNanos {}
            withFrameNanos {}
            if (!isVisible()) return
        } else if (passed) {
            stop = if (away) SheetStop.Half else SheetStop.Full
        }
        animateTo(positionOf(stop), velocity)
        moving = false
    }

    /** Opens a half-open sheet fully. */
    suspend fun expand() {
        if (stop != SheetStop.Half) return
        stop = SheetStop.Full
        animateAndRest(0f)
    }

    /** Brings a fully open sheet back to its half-open stop. */
    suspend fun collapse() {
        if (stop != SheetStop.Full || !hasHalfStop) return
        stop = SheetStop.Half
        animateAndRest(halfPosition)
    }

    /** Whether the next stop away from where the sheet is now is closed, and not half open. */
    private val closesNext: Boolean
        get() = dismissible() && (stop == SheetStop.Half || !hasHalfStop || offset > halfPosition)

    private fun positionOf(stop: SheetStop): Float = if (stop == SheetStop.Half && hasHalfStop) halfPosition else 0f

    /**
     * Whether the sheet is on [stop]'s place. Within half a pixel it is: the sheet is placed at whole pixels, and a
     * sheet a hair off its stop would take every fling of its content for a drag of the sheet.
     */
    private fun restsOn(stop: SheetStop): Boolean = abs(offset - positionOf(stop)) < REST_TOLERANCE

    private suspend fun animateAndRest(target: Float) {
        moving = true
        try {
            animateTo(target, velocity = 0f)
        } finally {
            moving = false
        }
    }

    private suspend fun animateTo(
        target: Float,
        velocity: Float
    ) {
        draggable.drag(MutatePriority.Default) {
            var previous = offset
            animate(
                initialValue = offset,
                targetValue = target,
                initialVelocity = velocity,
                animationSpec = settleSpec()
            ) { value, _ ->
                dragBy(value - previous)
                previous = value
            }
            // The animation's steps add up to the target only to within a hair; the sheet rests exactly on it.
            offset = target
        }
    }
}

@Composable
internal fun rememberSheetDragState(
    visible: Boolean,
    edge: SheetEdge,
    pointer: ModalPointer,
    halfOpen: Boolean,
    dismissible: Boolean,
    overscrollMovesSheet: Boolean,
    onDismiss: () -> Unit
): SheetDragState {
    val density = LocalDensity.current
    val settleSpec = with(PantrixTheme.motion) { tween<Float>(duration(normal), easing = standardEasing.curve) }
    val currentVisible by rememberUpdatedState(visible)
    val currentHalfOpen by rememberUpdatedState(halfOpen)
    val currentDismissible by rememberUpdatedState(dismissible)
    val currentOverscrollMovesSheet by rememberUpdatedState(overscrollMovesSheet)
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val currentSettleSpec by rememberUpdatedState(settleSpec)
    // Towards the end edge counts up: in a right-to-left layout that is against x.
    val towardsTheEnd by rememberUpdatedState(if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f)
    return remember(density, edge, pointer) {
        val bottom = edge == SheetEdge.Bottom
        // Towards the edge counts up: for the start edge that is towards the end's opposite.
        val towardsTheEdge = if (edge == SheetEdge.Start) -1f else 1f
        val distance = with(density) { SheetDismissDistance.toPx() }
        SheetDragState(
            thresholds = SheetThresholds(
                distance = { extent -> if (bottom) distance else extent * SIDE_SHEET_DISMISS_FRACTION },
                velocity = with(density) { (if (bottom) SheetDismissVelocity else SideSheetDismissVelocity).toPx() }
            ),
            releaseVelocity = {
                with(pointer.releaseVelocity) { if (bottom) y else x * towardsTheEnd * towardsTheEdge }
            },
            settleSpec = { currentSettleSpec },
            isVisible = { currentVisible },
            halfOpen = { currentHalfOpen },
            dismissible = { currentDismissible },
            overscrollMovesSheet = { currentOverscrollMovesSheet },
            onDismiss = { currentOnDismiss() }
        )
    }
}

/**
 * Places a sheet where [state] has it, and tells [state] how much of the window the sheet covers along the way it
 * moves. It goes on the box that holds the sheet and the [margin] of scrim kept clear beside it, above a sheet along
 * the bottom edge and on the side away from the edge of one along a side, before what keeps presses from the scrim:
 * the scrim takes every press beside the sheet wherever the sheet is.
 */
internal fun Modifier.sheetPlacement(
    state: SheetDragState,
    edge: SheetEdge,
    margin: Dp
): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val bottom = edge == SheetEdge.Bottom
    val across = if (bottom) placeable.height else placeable.width
    val bounded = if (bottom) constraints.hasBoundedHeight else constraints.hasBoundedWidth
    val window = if (bottom) constraints.maxHeight else constraints.maxWidth
    state.updateStops(
        sheetExtent = (across - margin.roundToPx()).toFloat(),
        windowExtent = (if (bounded) window else across).toFloat()
    )
    layout(placeable.width, placeable.height) {
        val offset = state.offset.roundToInt()
        // Relative, so that the end edge is the left one in a right-to-left layout; a sheet along the start edge moves
        // the other way as it closes.
        when {
            bottom -> placeable.place(0, offset)
            edge == SheetEdge.Start -> placeable.placeRelative(-offset, 0)
            else -> placeable.placeRelative(offset, 0)
        }
    }
}

/**
 * Lets scrollable content inside a sheet along the bottom edge move it, when [enabled]: up before the content
 * scrolls, and down past its top when [SheetDragState] allows.
 */
internal fun Modifier.sheetNestedScroll(
    state: SheetDragState,
    enabled: Boolean
): Modifier = if (enabled) nestedScroll(state.nestedScroll) else this

/**
 * Lets a drag on this part of the sheet move it, when [enabled]: down for a sheet along the bottom edge, towards its
 * edge for one along a side, the end edge to the left and the start edge to the right where the layout is
 * [rightToLeft].
 *
 * A scroll area that is already at its top takes no drag down, which then reaches this; so where content must not
 * move the sheet down, this goes on the handle and the title only.
 */
internal fun Modifier.sheetDraggable(
    state: SheetDragState,
    edge: SheetEdge,
    rightToLeft: Boolean,
    enabled: Boolean
): Modifier = if (enabled) {
    draggable(
        state = state.draggable,
        orientation = if (edge == SheetEdge.Bottom) Orientation.Vertical else Orientation.Horizontal,
        // Towards the edge counts up: for the end edge of a right-to-left layout and the start edge of a left-to-right
        // one that is against x.
        reverseDirection = (edge == SheetEdge.End && rightToLeft) || (edge == SheetEdge.Start && !rightToLeft),
        // The speed told here is not the one the sheet settles by: see SheetDragState.
        onDragStopped = { state.settle() }
    )
} else {
    this
}

/** How close to a stop, in pixels, the sheet has to be to rest on it. */
private const val REST_TOLERANCE = 0.5f
