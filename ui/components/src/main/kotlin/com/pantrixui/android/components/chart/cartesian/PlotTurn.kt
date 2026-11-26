package com.pantrixui.android.components.chart.cartesian

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.IntSize

/**
 * How a plot that is laid out as one whose places go along and whose values go up stands on the screen turned, its
 * places going down and its values along: a chart of horizontal bars.
 *
 * Turned, a plot is laid out and drawn in a frame of its own, [plot]: as long as the plot on the [screen] is tall,
 * and as tall as it is wide. The frame's left is the screen's top, and its foot, where the values start, the
 * screen's left, or its right in a language read from the right. What is drawn is drawn in the frame, and turned
 * onto the screen as it is drawn; what is written is written upright where the frame has it.
 *
 * @property screen The plot where it stands on the screen.
 * @property rtl Whether the values go from the right, as lines do in a language read from there.
 */
@Immutable
internal class PlotTurn(
    val screen: Rect,
    val rtl: Boolean
) {
    /** The plot in its own frame. */
    val plot: Rect get() = Rect(0f, 0f, screen.height, screen.width)

    /** Where the point [at] of the frame stands on the screen. */
    fun toScreen(at: Offset): Offset = Offset(if (rtl) screen.left + at.y else screen.right - at.y, screen.top + at.x)

    /** Where the point [at] of the screen stands in the frame. */
    fun toPlot(at: Offset): Offset = Offset(at.y - screen.top, if (rtl) at.x - screen.left else screen.right - at.x)

    /** Where the box [room] of the frame stands on the screen. */
    fun toScreen(room: Rect): Rect = boxOf(toScreen(room.topLeft), toScreen(room.bottomRight))

    /** Where the box [room] of the screen stands in the frame. */
    fun toPlot(room: Rect): Rect = boxOf(toPlot(room.topLeft), toPlot(room.bottomRight))

    /** What the frame is turned onto the screen by. */
    val matrix: Matrix
        get() = Matrix().apply {
            values[Matrix.ScaleX] = 0f
            values[Matrix.SkewX] = if (rtl) 1f else -1f
            values[Matrix.TranslateX] = if (rtl) screen.left else screen.right
            values[Matrix.SkewY] = 1f
            values[Matrix.ScaleY] = 0f
            values[Matrix.TranslateY] = screen.top
        }

    /** What the screen is turned back into the frame by. */
    val back: Matrix
        get() = Matrix().apply {
            values[Matrix.ScaleX] = 0f
            values[Matrix.SkewX] = 1f
            values[Matrix.TranslateX] = -screen.top
            values[Matrix.SkewY] = if (rtl) 1f else -1f
            values[Matrix.ScaleY] = 0f
            values[Matrix.TranslateY] = if (rtl) -screen.left else screen.right
        }
}

/** The box with the two corners [one] and [other], whichever way about they are. */
private fun boxOf(
    one: Offset,
    other: Offset
): Rect = Rect(minOf(one.x, other.x), minOf(one.y, other.y), maxOf(one.x, other.x), maxOf(one.y, other.y))

/** The plot where it stands on the screen: turned, as it is turned onto it. */
internal val PlotGeometry.onScreen: Rect get() = turn?.screen ?: plot

/** Where the point [at] of the screen stands in this plot's frame: where it is, for a plot that is not turned. */
internal fun PlotGeometry.fromScreen(at: Offset): Offset = turn?.toPlot(at) ?: at

/** The box [room] of the screen in this plot's frame. */
internal fun PlotGeometry.fromScreen(room: Rect): Rect = turn?.toPlot(room) ?: room

/**
 * How much room writing that takes [size] on the screen takes in this plot's frame: as wide as it is tall, and as
 * tall as it is wide, where the plot is turned.
 */
internal fun PlotGeometry.across(size: IntSize): IntSize = if (turn == null) size else IntSize(size.height, size.width)

/** Draws [content] in this plot's frame: turned onto the screen, where the plot is turned. */
internal inline fun DrawScope.inFrameOf(
    geometry: PlotGeometry,
    crossinline content: DrawScope.() -> Unit
) {
    val turn = geometry.turn
    if (turn == null) content() else withTransform({ transform(turn.matrix) }) { content() }
}

/**
 * Writes what [write] writes at the box [room] of [geometry]'s frame, upright: at the box's top left, and where the
 * plot is turned, drawn in the frame, at the top left of where the box stands on the screen.
 */
internal inline fun DrawScope.upright(
    geometry: PlotGeometry,
    room: Rect,
    crossinline write: DrawScope.(Offset) -> Unit
) {
    val turn = geometry.turn
    if (turn == null) {
        write(room.topLeft)
    } else {
        withTransform({ transform(turn.back) }) { write(turn.toScreen(room).topLeft) }
    }
}
