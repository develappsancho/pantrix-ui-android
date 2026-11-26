package com.pantrixui.android.components.container.common

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

/** What the first pane takes where no fold says: a share of the room, or a size of its own in pixels. */
internal sealed interface FirstPane {
    /** A share of the room past the gap. */
    data class Share(val fraction: Float) : FirstPane

    /** A size of its own, in pixels. */
    data class Pixels(val pixels: Int) : FirstPane
}

/**
 * The whole pixels a strip from [start] to [end] keeps clear: a pixel it covers in part is kept clear too, so that no
 * pane reaches into the strip, and a strip in the middle of a window leaves its two sides as wide as each other.
 */
internal fun clearStrip(
    start: Float,
    end: Float
): Span = Span(floor(start).toInt(), ceil(end).toInt())

/** A stretch along the split, in pixels, from [start] to [end]. */
internal data class Span(
    val start: Int,
    val end: Int
) {
    val length: Int get() = (end - start).coerceAtLeast(0)
}

/** Where the two panes are along the split, on the screen. */
internal data class PaneSpans(
    val first: Span,
    val second: Span
)

/**
 * Where two panes are in a room [length] pixels long, on the screen: each on one side of [fold] where one divides the
 * room, or the first as large as [firstSize] and the second past [gap] where none does. [reversed] puts the first at
 * the end, for panes beside each other in a language read from right to left.
 */
internal fun twoPaneSpans(
    length: Int,
    firstSize: FirstPane,
    gap: Int,
    fold: Span?,
    reversed: Boolean
): PaneSpans {
    if (fold != null) {
        val before = Span(0, fold.start.coerceIn(0, length))
        val after = Span(fold.end.coerceIn(0, length), length)
        return if (reversed) PaneSpans(first = after, second = before) else PaneSpans(first = before, second = after)
    }
    val room = (length - gap).coerceAtLeast(0)
    val firstLength = when (firstSize) {
        is FirstPane.Share -> (room * firstSize.fraction).roundToInt()
        is FirstPane.Pixels -> firstSize.pixels
    }.coerceIn(0, room)
    val secondLength = room - firstLength
    return if (reversed) {
        PaneSpans(first = Span(length - firstLength, length), second = Span(0, secondLength))
    } else {
        PaneSpans(first = Span(0, firstLength), second = Span(length - secondLength, length))
    }
}

/**
 * How wide a pane beside another is and may be made, in whatever unit the room is given in.
 *
 * @property least The narrowest a drag makes it.
 * @property most As wide as leaves the other pane its least width, and a third pane its room where it is beside them.
 */
internal data class PaneSpan(
    val width: Float,
    val least: Float,
    val most: Float
)

/**
 * A pane's width beside another in a room [room] wide: [wanted], kept from [least] to where the other pane would be
 * narrower than [otherLeast] past the [gap] and the [extra] room a third pane takes. A room too narrow for both least
 * widths gives the pane what the other leaves; a [wanted] that is not a number is the least.
 */
internal fun paneSpan(
    room: Float,
    wanted: Float,
    gap: Float,
    least: Float,
    otherLeast: Float,
    extra: Float
): PaneSpan {
    val most = (room - gap - otherLeast - extra).coerceAtLeast(0f)
    val narrowest = least.coerceAtMost(most)
    val width = if (wanted.isNaN()) narrowest else wanted.coerceIn(narrowest, most)
    return PaneSpan(width = width, least = narrowest, most = most)
}

/** How a scaffold's parts are stacked where they overlap: a handle over the panes, a sheet over its scrim. */
internal const val HANDLE_LAYER = 1f
internal const val SCRIM_LAYER = 2f
internal const val SHEET_LAYER = 3f
