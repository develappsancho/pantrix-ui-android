package com.pantrixui.android.components.overlay.common

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.foundation.adaptive.FoldOrientation
import com.pantrixui.android.foundation.adaptive.WindowFold
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * The two halves a fold divides an overlay's room into: what an overlay keeps to one of, and never lies across.
 *
 * Each half reaches from an edge of the room to the fold: the fold's own bounds, a line in one screen and the gap of
 * a hinge between two, are in neither.
 *
 * @property first the left half beside an upright fold, and the upper one above a fold that lies across.
 * @property second the right half, or the lower one.
 * @property upright whether the fold runs from the top of the room to its bottom, with the halves side by side, as a
 *   foldable held like a book has it.
 */
internal class FoldHalves(
    val first: Rect,
    val second: Rect,
    val upright: Boolean
) {
    /** The half the layout starts in: the left one, the right one in a right-to-left layout, and the upper one. */
    fun start(layoutDirection: LayoutDirection): Rect =
        if (upright && layoutDirection == LayoutDirection.Rtl) second else first

    /** The half the layout ends in: the right one, the left one in a right-to-left layout, and the lower one. */
    fun end(layoutDirection: LayoutDirection): Rect =
        if (upright && layoutDirection == LayoutDirection.Rtl) first else second

    /** The half [point] is in, and null for a point in neither: on the fold's strip, or outside the room. */
    fun holding(point: Offset): Rect? = when {
        first.contains(point) -> first
        second.contains(point) -> second
        else -> null
    }

    /**
     * The half that holds the most of [rect], across the fold: the first where both hold as much of it, and null
     * where neither holds any.
     */
    fun holdingMostOf(rect: Rect): Rect? {
        val inFirst = overlap(rect, first)
        val inSecond = overlap(rect, second)
        return when {
            inFirst <= 0f && inSecond <= 0f -> null
            inSecond > inFirst -> second
            else -> first
        }
    }

    /** How far [rect] reaches into [half], across the fold. */
    private fun overlap(
        rect: Rect,
        half: Rect
    ): Float = if (upright) {
        minOf(rect.right, half.right) - maxOf(rect.left, half.left)
    } else {
        minOf(rect.bottom, half.bottom) - maxOf(rect.top, half.top)
    }
}

/**
 * The halves of [room] at the first of [folds] that separates the window and crosses the room, and null where none
 * does: an overlay then has the whole room. [room] and [folds] are in the same coordinates.
 *
 * A fold opened flat divides nothing, and neither does one that only touches the room's edge or lies outside it.
 */
internal fun foldHalvesOf(
    room: Rect,
    folds: List<WindowFold>
): FoldHalves? = folds.firstNotNullOfOrNull { fold ->
    if (!fold.isSeparating) return@firstNotNullOfOrNull null
    val bounds = fold.bounds
    val strip = fold.bounds
    if (fold.orientation == FoldOrientation.Vertical) {
        val crosses = bounds.left > room.left && bounds.right < room.right &&
            bounds.top < room.bottom && bounds.bottom > room.top
        FoldHalves(
            first = Rect(room.left, room.top, strip.left.coerceAtLeast(room.left), room.bottom),
            second = Rect(strip.right.coerceAtMost(room.right), room.top, room.right, room.bottom),
            upright = true
        ).takeIf { crosses }
    } else {
        val crosses = bounds.top > room.top && bounds.bottom < room.bottom &&
            bounds.left < room.right && bounds.right > room.left
        FoldHalves(
            first = Rect(room.left, room.top, room.right, strip.top.coerceAtLeast(room.top)),
            second = Rect(room.left, strip.bottom.coerceAtMost(room.bottom), room.right, room.bottom),
            upright = false
        ).takeIf { crosses }
    }
}

/**
 * The share of its own size what an overlay holds is drawn at already, by the density of the overlay it is in: an
 * anchored overlay opened in a frame drawn smaller is drawn as much smaller, and so is one opened from inside it, but
 * not a second time. 1 outside an overlay, and in a modal's room, which is a frame of its own.
 */
internal val LocalOverlayScale: ProvidableCompositionLocal<Float> = staticCompositionLocalOf { 1f }

/** This fold moved by [offset]. */
internal fun WindowFold.movedBy(offset: Offset): WindowFold = copy(bounds = bounds.translate(offset))

/** This density with everything drawn at [scale] of its size; this one at 1. */
internal fun Density.drawnAt(scale: Float): Density = if (scale == 1f) this else Density(density * scale, fontScale)

/** This rectangle in whole pixels, its edges at the nearest. */
internal fun Rect.rounded(): IntRect =
    IntRect(left.roundToInt(), top.roundToInt(), right.roundToInt(), bottom.roundToInt())

/**
 * This rectangle in whole pixels and inside itself: a half of a fold ends a fraction of a pixel short of the fold's
 * strip, and not on it.
 */
internal fun Rect.inward(): IntRect =
    IntRect(ceil(left).toInt(), ceil(top).toInt(), floor(right).toInt(), floor(bottom).toInt())
