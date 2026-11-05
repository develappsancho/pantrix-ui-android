package com.pantrixui.android.foundation.a11y

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates

/** How far past each edge of a rectangle room is asked for, in pixels. */
internal class Room(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
)

/**
 * [rect], which is given in these coordinates, and past each of its edges as much of [room] as what is scrolled has
 * there.
 *
 * A scroller that is asked for more than it holds scrolls nothing and hands the rest on as a drag of the user's: a
 * sheet over it would be moved by it, and a list that is pulled to refresh would show its mark. So no more is asked
 * for than can be scrolled to. What is scrolled is found by its size: it is larger than the place it is in, as the
 * content of a row or a column that scrolls is. The nearest one is taken, each way by itself: what scrolls sideways
 * says how much room there is to the left and to the right, what scrolls up and down says it for over and under.
 *
 * A lazy list places its items one by one in a place of its own size, and content that fits its scroller is no
 * larger than it either: how far they go on cannot be told. That way [unmeasured] says what is asked for: all of
 * [room] where the caller knows it to be there, as one that was told a list's content padding does, and nothing
 * where it does not.
 */
internal fun LayoutCoordinates.withRoom(
    rect: Rect,
    room: Room,
    unmeasured: Boolean
): Rect {
    var sideways: ClosedFloatingPointRange<Float>? = null
    var upAndDown: ClosedFloatingPointRange<Float>? = null
    var held = this
    var holder = held.parentCoordinates
    while (holder != null && (sideways == null || upAndDown == null)) {
        if (sideways == null && held.size.width > holder.size.width) {
            val within = rect.translate(held.localBoundingBoxOf(this, clipBounds = false).topLeft)
            sideways = within.left.coerceIn(0f, room.left)..(held.size.width - within.right).coerceIn(0f, room.right)
        }
        if (upAndDown == null && held.size.height > holder.size.height) {
            val within = rect.translate(held.localBoundingBoxOf(this, clipBounds = false).topLeft)
            upAndDown = within.top.coerceIn(0f, room.top)..(held.size.height - within.bottom).coerceIn(0f, room.bottom)
        }
        held = holder
        holder = held.parentCoordinates
    }
    val across = sideways ?: if (unmeasured) room.left..room.right else NONE
    val along = upAndDown ?: if (unmeasured) room.top..room.bottom else NONE
    return Rect(
        left = rect.left - across.start,
        top = rect.top - along.start,
        right = rect.right + across.endInclusive,
        bottom = rect.bottom + along.endInclusive
    )
}

/** No room before and none after. */
private val NONE = 0f..0f

/**
 * The ring and the gap between it and the element, each as wide as the ring: how many times its width a ring reaches
 * past its element.
 */
internal const val RING_AND_GAP = 2
