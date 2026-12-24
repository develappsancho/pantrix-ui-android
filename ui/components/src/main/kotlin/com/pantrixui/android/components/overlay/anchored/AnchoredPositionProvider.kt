package com.pantrixui.android.components.overlay.anchored

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.PopupPositionProvider
import com.pantrixui.android.components.overlay.popover.PopoverAlignment
import com.pantrixui.android.components.overlay.popover.PopoverSide

/**
 * Places an overlay beside its anchor, inside the room the window has for it.
 *
 * It takes the side it was asked for while there is room for the overlay and the [gap] there, and the opposite side
 * otherwise; with room on neither it keeps the side it was asked for and slides inside the room, over its anchor.
 * Along the other axis it lines up as [alignment] says and shifts to keep [margin] from the room's edges.
 * [PopoverSide.Start] and [PopoverSide.End], and the alignments, resolve against the layout direction.
 *
 * One that keeps its side ([keepsItsSide]) never takes the opposite one: its side was chosen by the room there and
 * not by its size ([roomBeside]), so that an overlay which gets shorter as it is used, as a list that is searched
 * does, is not moved to the other side by it.
 *
 * The room is [room]: the part of the window no system bar, cutout or keyboard covers. The size the popup is told is
 * not asked: Android tells the height its bars leave and counts the anchor from the top of the window all the same,
 * so an overlay placed by it could slide under the status bar.
 *
 * The anchor is where [anchor] says it is. A popup is told the bounds of the layout it is composed in, which is not
 * always what the overlay is placed against: the anchor tells its own place. Until it has, and where nothing tells
 * one, the bounds the popup is told stand for it.
 *
 * The room and the anchor are on the screen, where [layer] tells where the layout the popup is composed in stands
 * there; the place worked out is handed back in the terms the popup told those bounds in. Those are the window's, and
 * the screen's for a popup in a popup, which is a window of its own: a field's list in a popover is placed by the
 * screen. Without [layer] the room, the anchor and the place are all in the popup's own terms.
 *
 * It is plain arithmetic with nothing of a composition in it, so that it is tested without a window.
 *
 * @param gap between the anchor and the overlay, in pixels.
 * @param margin kept clear between the overlay and the room's edges, in pixels.
 * @param room where the overlay may be, in pixels.
 * @param keepsItsSide whether the overlay stays on [side] where it does not fit there: it slides inside the room,
 *   and does not take the opposite side.
 * @param tallest how tall the overlay gets while it is open, in pixels, or nought for one that keeps its height.
 * @param anchor where the anchor is, and null while that is not known.
 * @param layer where the layout the popup is composed in stands on the screen, and null while that is not known.
 */
@Suppress("LongParameterList") // Where the overlay is asked for, the room it has, and what it hangs from.
internal class AnchoredPositionProvider(
    private val side: PopoverSide,
    private val alignment: PopoverAlignment,
    private val gap: Int,
    private val margin: Int,
    private val room: IntRect,
    private val keepsItsSide: Boolean = false,
    private val tallest: Int = 0,
    private val anchor: () -> IntRect? = { null },
    private val layer: () -> IntOffset? = { null }
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize
    ): IntOffset {
        // From the popup's terms to the screen's: the bounds it tells are those of what the popup is composed in.
        val toScreen = layer()?.let { it - anchorBounds.topLeft } ?: IntOffset.Zero
        val stands = anchor() ?: anchorBounds.translate(toScreen)
        return placeBeside(stands, layoutDirection, popupContentSize) - toScreen
    }

    private fun placeBeside(
        anchorBounds: IntRect,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize
    ): IntOffset {
        val across = Span(room.left, room.right)
        val down = Span(room.top, room.bottom)
        val size = popupContentSize
        val leftToRight = layoutDirection == LayoutDirection.Ltr
        return if (side == PopoverSide.Top || side == PopoverSide.Bottom) {
            val below = anchorBounds.bottom + gap
            val above = anchorBounds.top - gap - size.height
            val under = (side == PopoverSide.Bottom) != isBetterTurned(anchorBounds, down)
            IntOffset(
                x = align(Span(anchorBounds.left, anchorBounds.right), size.width, across, towardsEnd = leftToRight),
                y = place(if (under) below else above, if (under) above else below, size.height, down)
            )
        } else {
            val left = anchorBounds.left - gap - size.width
            val right = anchorBounds.right + gap
            val onLeft = (side == PopoverSide.Start) == leftToRight
            IntOffset(
                x = place(if (onLeft) left else right, if (onLeft) right else left, size.width, across),
                y = align(Span(anchorBounds.top, anchorBounds.bottom), size.height, down, towardsEnd = true)
            )
        }
    }

    /**
     * Whether an overlay that gets [tallest] while it is open is to open on the other side of its anchor than the one
     * asked for, which has no room for that where the other has. It then does not change sides as it grows.
     */
    private fun isBetterTurned(
        anchorBounds: IntRect,
        down: Span
    ): Boolean {
        if (tallest == 0 || keepsItsSide) return false
        val below = down.to - margin - anchorBounds.bottom - gap
        val above = anchorBounds.top - gap - down.from - margin
        val (asked, other) = if (side == PopoverSide.Bottom) below to above else above to below
        return asked < tallest && other >= tallest
    }

    /**
     * [preferred] while it fits between the margins, [other] when that does and the overlay may go there; otherwise
     * [preferred], slid inside.
     */
    private fun place(
        preferred: Int,
        other: Int,
        size: Int,
        room: Span
    ): Int = when {
        fits(preferred, size, room) -> preferred
        !keepsItsSide && fits(other, size, room) -> other
        else -> preferred.inside(size, room)
    }

    private fun fits(
        position: Int,
        size: Int,
        room: Span
    ): Boolean = position >= room.from + margin && position + size <= room.to - margin

    /**
     * Where the overlay sits along the axis it is not placed on: at the anchor's start or end edge, or centred on it,
     * then shifted to keep the margin from both ends of the room. [towardsEnd] is false where the start edge is the
     * far one, as it is across a right-to-left layout.
     */
    private fun align(
        anchor: Span,
        size: Int,
        room: Span,
        towardsEnd: Boolean
    ): Int {
        val atStart = if (towardsEnd) anchor.from else anchor.to - size
        val atEnd = if (towardsEnd) anchor.to - size else anchor.from
        val position = when (alignment) {
            PopoverAlignment.Start -> atStart
            PopoverAlignment.Center -> anchor.from + (anchor.to - anchor.from - size) / 2
            PopoverAlignment.End -> atEnd
        }
        return position.inside(size, room)
    }

    /**
     * This position moved to keep the margin from both ends of [room]; where the overlay is longer than the room
     * between the margins, it starts at the first margin and runs past the other.
     */
    private fun Int.inside(
        size: Int,
        room: Span
    ): Int = coerceIn(room.from + margin, maxOf(room.from + margin, room.to - margin - size))
}

/**
 * The room an overlay has beside its anchor.
 *
 * @property height The tallest the overlay can be there, in pixels.
 * @property under Whether it is the room under the anchor, and not the room above it.
 */
internal data class Beside(
    val height: Int,
    val under: Boolean
)

/**
 * The least an overlay that keeps beside its anchor can be, in pixels.
 *
 * @property toTakeASide The least room a side of the anchor has for the overlay to open there.
 * @property toStay The least room the side it is on has for it to stay there. It counts for no more than
 *   [toTakeASide].
 */
internal data class LeastBeside(
    val toTakeASide: Int,
    val toStay: Int
)

/**
 * Where an overlay that hangs under [anchor] is beside it, and how tall it can be there, or null where it cannot be
 * beside it at all.
 *
 * The room a side has is what [room] has there, less the [clear] pixels kept for the gap and the margin. An overlay
 * that is not beside its anchor yet ([wasUnder] is null) goes under it while the room there holds what it takes to
 * take a side, and above it while only the room there does. It is the room that decides, and not how tall the
 * overlay is at the time.
 *
 * One that is beside its anchor already stays on its side while the room there holds what it takes to stay, which is
 * less: the room changes while an overlay is open, as the keyboard comes up or the window is made smaller, and an
 * overlay that gets shorter where it is can be followed, as one that jumps to the other side cannot. With less than
 * that on its side it goes to the other for as little.
 *
 * @param wasUnder the side the overlay was on when this was last asked: under its anchor, above it, or null for
 *   neither.
 */
internal fun roomBeside(
    anchor: IntRect,
    room: IntRect,
    clear: Int,
    least: LeastBeside,
    wasUnder: Boolean?
): Beside? {
    val under = room.bottom - anchor.bottom - clear
    val above = anchor.top - room.top - clear
    val needed = if (wasUnder == null) least.toTakeASide else minOf(least.toTakeASide, least.toStay)
    return when {
        wasUnder == false && above >= needed -> Beside(height = above, under = false)
        under >= needed -> Beside(height = under, under = true)
        above >= needed -> Beside(height = above, under = false)
        else -> null
    }
}

/** A stretch along one axis, in pixels: an anchor's two edges, or the room's. */
private class Span(
    val from: Int,
    val to: Int
)
