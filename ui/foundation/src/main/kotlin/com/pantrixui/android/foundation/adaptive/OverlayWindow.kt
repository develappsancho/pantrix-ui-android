package com.pantrixui.android.foundation.adaptive

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInWindow
import com.pantrixui.android.foundation.overlay.LocalOpeners
import com.pantrixui.android.foundation.overlay.Openers

/**
 * The window an overlay opened here is shown over, as an overlay that keeps off a fold places itself by: where that
 * window is, its folds, and where the overlay was opened from.
 *
 * It is the window the app is in, or the [PantrixWindowFrame] the content is drawn in. An overlay opened inside a
 * frame takes the frame for its window, as a dialog opened in a preview of a foldable opens in that preview: its scrim
 * covers the frame, a sheet comes in from the frame's edges and a fold is the frame's. The room a scaffold tells one
 * of its panes as its window is not such a window: a dialog opened in a pane is shown over the window the pane is in.
 *
 * Pantrix's own overlays place themselves by it. An overlay of the app's own, a `Dialog` or a `Popup` it shows itself,
 * does as well:
 * ```
 * val overlay = rememberOverlayWindow()
 * // Asked as the dialog opens: where it was opened from, and the fold the window is in two pieces at.
 * val openedFrom = remember { overlay.openedFrom() }
 * val fold = overlay.folds.firstOrNull { it.isSeparating }
 * val onTheLeft = fold != null && openedFrom != null && openedFrom.x < fold.bounds.center.x
 * ```
 *
 * Its places are in the coordinates of the window the app is in, and in pixels: where a `Dialog` that fills that
 * window places what it holds. An overlay that is a window of its own beside the app's, as a popup is, moves them by
 * where the app's window is on the screen.
 */
@Stable
public class OverlayWindow internal constructor(
    private val inFrame: WindowFrame?,
    private val root: WindowRoot?,
    private val openers: Openers?,
    private val around: PantrixWindow
) {
    /**
     * The window the overlay is shown over, as what the overlay shows is to be told of it: the frame's, and otherwise
     * the one the outermost `PantrixTheme` stands for. Not the room of a pane the overlay was opened in.
     */
    public val window: PantrixWindow
        get() = inFrame?.window ?: root?.window ?: around

    /**
     * Where the frame is seen, as it is drawn: its bounds in the window the app is in, in pixels, cut to what of it is
     * in view. A frame partly scrolled out of its page is the part still seen, and an overlay over it covers no more:
     * not what the page's bar stands over. Null over the window the app is in, which an overlay covers whole, and
     * until the frame has been placed.
     *
     * It is where the frame is now: an overlay that follows the frame as it moves asks again.
     */
    public val frame: Rect?
        get() = placedFrame?.let { frame ->
            val seen = frame.boundsInWindow()
            if (!seen.isEmpty) seen else Rect(frame.localToWindow(Offset.Zero), frame.drawnSize())
        }

    /**
     * How large the frame is drawn: the share of its own size it is drawn at, less than 1 in a layer that draws it
     * smaller. An overlay over it is drawn as much smaller, as what the frame holds is. It is 1 over the window the
     * app is in.
     */
    public val scale: Float
        get() = placedFrame?.drawnAt() ?: 1f

    /**
     * The window's folds, where they are in the window the app is in: their bounds in pixels, drawn as much smaller as
     * a frame drawn smaller is. A frame that has not been placed has none yet.
     */
    public val folds: List<WindowFold>
        get() {
            val folds = window.posture.folds
            if (inFrame == null || folds.isEmpty()) return folds
            val frame = placedFrame ?: return emptyList()
            // From the frame's own corner, which a frame partly scrolled out of view has out of view.
            val origin = frame.localToWindow(Offset.Zero)
            val scale = frame.drawnAt()
            return folds.map { fold -> fold.copy(bounds = fold.bounds.drawnAt(origin, scale)) }
        }

    /**
     * Where an overlay opened now is opened from, in the window the app is in and in pixels: where the last press in
     * the window landed, and where a key was pressed after it, the middle of the control that has the focus. Null where
     * neither is known, as for an overlay that opens before anything has been pressed.
     *
     * It is asked once, as the overlay opens: a press inside the overlay is where the next one is opened from. It is
     * heard at the roots of the window's layers: the outermost `PantrixTheme`'s, and the node of an overlay that
     * carries `pantrixTransientsRoot`.
     */
    public fun openedFrom(): Offset? {
        val onScreen = openers?.openedFrom() ?: return null
        return root?.fromScreen(onScreen) ?: onScreen
    }

    /** The layout coordinates of the frame, once it is placed and while it is; null over the app's window. */
    private val placedFrame: LayoutCoordinates?
        get() = inFrame?.coordinates?.takeIf { it.isAttached }
}

/**
 * The window an overlay opened here is shown over: the [PantrixWindowFrame] the content is drawn in, or the window the
 * app is in.
 */
@Composable
public fun rememberOverlayWindow(): OverlayWindow {
    val frame = LocalWindowFrame.current
    val root = LocalWindowRoot.current
    val openers = LocalOpeners.current
    val around = LocalPantrixWindow.current
    return remember(frame, root, openers, around) { OverlayWindow(frame, root, openers, around) }
}

/**
 * The window the outermost `PantrixTheme` stands for, and the layout coordinates of the node it draws its content in:
 * how a place on the screen is found in that window.
 */
@Stable
internal class WindowRoot(given: State<PantrixWindow>) {
    val window: PantrixWindow by given
    var coordinates: LayoutCoordinates? = null

    /** [onScreen], a place on the screen, in the window's coordinates; as it is where the window is not known. */
    fun fromScreen(onScreen: Offset): Offset {
        val root = coordinates?.takeIf { it.isAttached } ?: return onScreen
        return onScreen - (root.toScreen(Offset.Zero) - root.positionInWindow())
    }
}

/** The window the outermost theme stands for, and null outside a theme. */
internal val LocalWindowRoot = staticCompositionLocalOf<WindowRoot?> { null }

/** Tells [root] the layout coordinates of this node, the one the outermost theme draws its content in. */
internal fun Modifier.standingForTheWindow(root: WindowRoot): Modifier = onPlaced { root.coordinates = it }

/** Where [local] in this layout is on the screen; in its window where no place on the screen is told. */
internal fun LayoutCoordinates.toScreen(local: Offset): Offset {
    val onScreen = localToScreen(local)
    return if (onScreen.isSpecified) onScreen else localToWindow(local)
}

/**
 * The share of its own size this layout is drawn at in its window: less than 1 in a layer that draws it smaller. Read
 * along its width; 1 for a layout of no width.
 */
private fun LayoutCoordinates.drawnAt(): Float {
    val width = size.width
    if (width == 0) return 1f
    return (localToWindow(Offset(width.toFloat(), 0f)).x - localToWindow(Offset.Zero).x) / width
}

/** How large this layout is drawn in its window, at [drawnAt]. */
private fun LayoutCoordinates.drawnSize(): Size = Size(size.width * drawnAt(), size.height * drawnAt())

/** This rectangle, in a frame's own pixels, where it is drawn: from [origin], at [scale]. */
private fun Rect.drawnAt(
    origin: Offset,
    scale: Float
): Rect = Rect(
    left = origin.x + left * scale,
    top = origin.y + top * scale,
    right = origin.x + right * scale,
    bottom = origin.y + bottom * scale
)
