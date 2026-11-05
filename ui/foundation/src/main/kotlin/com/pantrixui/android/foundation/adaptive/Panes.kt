package com.pantrixui.android.foundation.adaptive

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.toSize

/**
 * How many panes a layout lays side by side in this window, at most [maxPanes]: one in a Compact window and in a
 * Medium one, two from Expanded on, three from Large on. A window that a fold divides upright, a foldable held like a
 * book or a hinge between two screens, takes two at any width: one on each side of the fold.
 *
 * ```
 * if (PantrixTheme.window.paneCount() >= 2) InboxAndMessage() else Inbox()
 * ```
 *
 * The gap between the panes is the layout's gutter, `PantrixTheme.layout.gutter`, and where a fold divides the window
 * the panes meet at it: the fold's bounds are the gap there.
 *
 * @param maxPanes the most panes the layout has: two for a list and its detail, three with a pane beside them.
 */
public fun PantrixWindow.paneCount(maxPanes: Int = 2): Int {
    require(maxPanes >= 1) { "A layout has at least one pane: $maxPanes" }
    val byWidth = when (widthClass) {
        WindowWidthClass.Compact, WindowWidthClass.Medium -> 1
        WindowWidthClass.Expanded -> 2
        WindowWidthClass.Large, WindowWidthClass.ExtraLarge -> THREE_PANES
    }
    val divided = posture.separatingFold?.orientation == FoldOrientation.Vertical
    return (if (divided) maxOf(byWidth, 2) else byWidth).coerceAtMost(maxPanes)
}

/**
 * A box that is a window of its own: its content is told [window] as the window it is in, and the folds of [window]
 * are where they are in this box, its top start corner the window's. What a preview of a screen at a size, a frame of
 * a design tool or a catalogue's window picker draws a window in.
 *
 * ```
 * val book = PantrixWindow(DpSize(951.dp, 669.dp), posture = WindowPosture(listOf(fold)))
 * PantrixWindowFrame(book, Modifier.size(951.dp, 669.dp)) { Inbox() }
 * ```
 *
 * The folds of the window the app is in are in that window's coordinates; within a frame they are in the frame's. A
 * layout that splits at a fold finds it with [rememberFoldsInNode], wherever it is drawn. A frame drawn smaller or
 * larger, in a scaled layer, keeps its content's folds where they are in the content: the fold is scaled with them.
 *
 * @param window the window the content is told of; null for the window the box is in, so that a picker offering the
 *   real window beside made-up ones keeps the content where it is in the composition, its state with it, whichever is
 *   chosen.
 * @param modifier the box's modifier. The window's top start corner is where its content starts, inside the modifier's
 *   padding and border.
 * @param content what the window holds.
 */
@Composable
public fun PantrixWindowFrame(
    window: PantrixWindow?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val given = rememberUpdatedState(window ?: LocalPantrixWindow.current)
    val own = remember { WindowFrame(given) }
    val frame = if (window == null) LocalWindowFrame.current else own
    Box(modifier = modifier.onPlaced { own.coordinates = it }) {
        CompositionLocalProvider(
            LocalPantrixWindow provides (window ?: LocalPantrixWindow.current),
            LocalWindowFrame provides frame,
            content = content
        )
    }
}

/**
 * The window's folds where they cross one node, in the node's own coordinates and in pixels: what a layout that
 * splits its room at a fold measures by. Put [modifier] on the node; [folds] follows the node as it moves and is
 * resized, the window as it changes and the device as it is folded.
 *
 * A node the fold does not cross has none. Until the node is first placed the folds are where they would be in a node
 * that starts at the window's corner, as one filling the window does.
 */
@Stable
public class FoldsInNode internal constructor(
    private val window: State<PantrixWindow>,
    private val frame: WindowFrame?
) {
    private var origin by mutableStateOf(Offset.Zero)
    private var size by mutableStateOf<Size?>(null)

    /**
     * Placed on the node whose folds are asked. It follows where the node is in the window, and so a node a page
     * scrolls past the fold is measured again as it goes.
     */
    public val modifier: Modifier = Modifier.onGloballyPositioned { node ->
        val at = node.positionInItsWindow(frame)
        if (at != origin) origin = at
        val measured = node.size.toSize()
        if (measured != size) size = measured
    }

    /** The folds crossing the node, their bounds in its coordinates. */
    public val folds: List<WindowFold>
        get() {
            val room = size
            return window.value.posture.folds.mapNotNull { fold ->
                val moved = fold.copy(bounds = fold.bounds.translate(-origin))
                moved.takeIf { room == null || it.bounds.crosses(room) }
            }
        }

    /** The fold that divides the node, if one does: the first of [folds] that separates. */
    public val separatingFold: WindowFold?
        get() = folds.firstOrNull { it.isSeparating }
}

/**
 * The folds of [window] where they cross the node [FoldsInNode.modifier] is put on.
 *
 * @param window the window whose folds are asked: the one the content is told of unless given.
 */
@Composable
public fun rememberFoldsInNode(window: PantrixWindow = LocalPantrixWindow.current): FoldsInNode {
    val current = rememberUpdatedState(window)
    val frame = LocalWindowFrame.current
    return remember(frame) { FoldsInNode(current, frame) }
}

/** The box a [PantrixWindowFrame] draws a window in: the window it is given, and its layout coordinates once placed. */
@Stable
internal class WindowFrame(given: State<PantrixWindow>) {
    val window: PantrixWindow by given
    var coordinates: LayoutCoordinates? = null
}

/** The frame the content's window is drawn in, or null where it is the window the app is in. */
internal val LocalWindowFrame = staticCompositionLocalOf<WindowFrame?> { null }

/**
 * Where this node stands in the window [frame] draws, or in the window the app is in where it is in no frame.
 *
 * A node of a window of its own, a dialog or a popup opened over the frame, is in no layout the frame is in: where it
 * stands in the frame is found by the screen, and where no place on the screen is told it stands at the frame's
 * corner.
 */
internal fun LayoutCoordinates.positionInItsWindow(frame: WindowFrame?): Offset {
    val inFrame = frame?.coordinates?.takeIf { it.isAttached }
    return when {
        inFrame == null -> positionInWindow()
        inFrame.findRootCoordinates() === findRootCoordinates() -> inFrame.localPositionOf(this, Offset.Zero)
        else -> positionInByTheScreen(inFrame)
    }
}

/** Where this stands in [frame], a layout of another window, found by the screen; at the frame's corner without one. */
private fun LayoutCoordinates.positionInByTheScreen(frame: LayoutCoordinates): Offset {
    val onScreen = localToScreen(Offset.Zero).takeIf { it.isSpecified }
    return onScreen?.let(frame::screenToLocal)?.takeIf { it.isSpecified } ?: Offset.Zero
}

/**
 * Whether this fold lies across a node of [room], from its top start corner: a strip that overlaps it, or a line that
 * runs through it. A line along the node's edge divides nothing in it.
 */
internal fun Rect.crosses(room: Size): Boolean =
    left < room.width && right > 0f && top < room.height && bottom > 0f

/** The most panes [paneCount] gives: a list, its detail and a pane beside them. */
private const val THREE_PANES = 3
