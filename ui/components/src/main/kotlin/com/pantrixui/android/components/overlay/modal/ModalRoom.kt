package com.pantrixui.android.components.overlay.modal

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.components.overlay.common.FoldHalves
import com.pantrixui.android.components.overlay.common.LocalOverlayScale
import com.pantrixui.android.components.overlay.common.drawnAt
import com.pantrixui.android.components.overlay.common.movedBy
import com.pantrixui.android.components.overlay.common.rounded
import com.pantrixui.android.foundation.adaptive.OverlayWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindowFrame
import com.pantrixui.android.foundation.adaptive.WindowPosture

/**
 * Which edges of its window a modal's content reaches. It keeps clear of the insets along those, and lies under the
 * system bars there; along the others it is clear of them already. All four where it has the whole window, fewer where
 * it keeps to a half of a fold, and none over a frame, which is a window drawn inside the app's and has no bars.
 */
@Immutable
internal data class ModalReach(
    val left: Boolean,
    val top: Boolean,
    val right: Boolean,
    val bottom: Boolean
) {
    /**
     * The sides of the window the content does not reach, left and right as they are whatever the direction; null
     * where it reaches every side.
     */
    val sidesNotReached: WindowInsetsSides?
        get() = listOfNotNull(
            WindowInsetsSides.Left.takeUnless { left },
            WindowInsetsSides.Top.takeUnless { top },
            WindowInsetsSides.Right.takeUnless { right },
            WindowInsetsSides.Bottom.takeUnless { bottom }
        ).reduceOrNull { sides, side -> sides + side }

    companion object {
        /** The whole window. */
        val All: ModalReach = ModalReach(left = true, top = true, right = true, bottom = true)
    }
}

/** What the modal the content is in reaches of its window; all of it outside a modal. */
internal val LocalModalReach: ProvidableCompositionLocal<ModalReach> = staticCompositionLocalOf { ModalReach.All }

/**
 * The part of [room] a modal's content is placed in, where a fold divides the room into [halves]; the whole room where
 * none does.
 *
 * Beside an upright fold, as a foldable held like a book has it, a side sheet takes the half of its edge, the end or
 * the start one, and every other modal the half it was opened from ([openedFrom]), the start one where that is not
 * known. Above a fold that lies across, as a foldable on a table has it, a command palette takes the upper half, where
 * its list is looked at; a dialog the half it was opened from, the lower one where that is not known, which is where
 * the hands are; and the sheets the lower half.
 */
internal fun ModalPlacement.partOf(
    room: Rect,
    halves: FoldHalves?,
    openedFrom: Offset?,
    layoutDirection: LayoutDirection
): Rect {
    if (halves == null) return room
    val from = openedFrom?.let(halves::holding)
    return if (halves.upright) {
        when (this) {
            ModalPlacement.End -> halves.end(layoutDirection)
            ModalPlacement.Start -> halves.start(layoutDirection)
            else -> from ?: halves.start(layoutDirection)
        }
    } else {
        when (this) {
            ModalPlacement.Top -> {
                halves.first
            }

            ModalPlacement.Center -> {
                from ?: halves.second
            }

            ModalPlacement.Bottom, ModalPlacement.BottomUnderStatusBar, ModalPlacement.End, ModalPlacement.Start -> {
                halves.second
            }
        }
    }
}

/** Which edges of the modal's window, [layer] large, [part] reaches; none over a frame ([inFrame]). */
internal fun reachOf(
    part: Rect,
    layer: Size,
    inFrame: Boolean
): ModalReach = if (inFrame) {
    ModalReach(left = false, top = false, right = false, bottom = false)
} else {
    ModalReach(
        left = part.left <= EDGE,
        top = part.top <= EDGE,
        right = part.right >= layer.width - EDGE,
        bottom = part.bottom >= layer.height - EDGE
    )
}

/**
 * The room a modal's scrim covers and its content is placed in: over the frame it was opened in, as [overlay] tells
 * it, or over the whole window. What it holds is told of the window it is shown over, a frame's or the app's, with its
 * folds where they are in the room, and is drawn as much smaller as the frame is: the room is a window of its own.
 *
 * @param room where it is in the modal's window, which lies where the app's window does, in pixels.
 */
@Composable
internal fun ModalRoomFrame(
    overlay: OverlayWindow,
    room: Rect,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    // Drawn as much smaller as the frame, by its density; already, where an overlay it is opened in has done that.
    val scale = overlay.scale / LocalOverlayScale.current
    val window = overlay.window
    val folds = overlay.folds
    val topLeft = room.topLeft
    val told = remember(window, folds, topLeft) {
        PantrixWindow(
            size = window.size,
            posture = WindowPosture(folds.map { it.movedBy(-topLeft) }),
            breakpoints = window.breakpoints
        )
    }
    val drawn = remember(density, scale) { density.drawnAt(scale) }
    Box(Modifier.placedAt(room.rounded())) {
        // The room is a frame of its own, not drawn smaller: an overlay opened in it is drawn by the density alone.
        CompositionLocalProvider(LocalDensity provides drawn, LocalOverlayScale provides 1f) {
            PantrixWindowFrame(window = told, modifier = Modifier.fillMaxSize(), content = content)
        }
    }
}

/**
 * Has what this is put on take exactly [rect] of the room its parent gives, in the parent's pixels: it is measured at
 * that size and placed at that corner, whatever the layout direction. The node itself fills the room.
 *
 * A room with no bound is a window that has no size yet ([fillingTheWindow]): the node then reaches the far corner of
 * [rect].
 */
internal fun Modifier.placedAt(rect: IntRect): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(Constraints.fixed(rect.width.coerceAtLeast(0), rect.height.coerceAtLeast(0)))
    val width = if (constraints.hasBoundedWidth) constraints.maxWidth else rect.right.coerceAtLeast(0)
    val height = if (constraints.hasBoundedHeight) constraints.maxHeight else rect.bottom.coerceAtLeast(0)
    layout(width, height) { placeable.place(rect.left, rect.top) }
}

/**
 * Has what this is put on fill the room its parent gives, or the window, [window] large, where that room has no bound.
 * A dialog's window gives its content the window's room; the window's own size stands in for a room that comes with
 * no bound, so that the scrim always covers the window and the content's room is never larger than it.
 */
internal fun Modifier.fillingTheWindow(window: IntSize): Modifier = layout { measurable, constraints ->
    val width = if (constraints.hasBoundedWidth) constraints.maxWidth else window.width
    val height = if (constraints.hasBoundedHeight) constraints.maxHeight else window.height
    val placeable = measurable.measure(Constraints.fixed(width, height))
    layout(width, height) { placeable.place(0, 0) }
}

/** A part that reaches this close to the window's edge reaches the edge: places are whole pixels or halves. */
private const val EDGE = 0.5f
