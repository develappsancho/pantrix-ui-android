package com.pantrixui.android.components.chart.common

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.dp
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.sqrt

/**
 * What the fills of a series are cut with: the texture of the fill at each place, and what it is cut in, the colour
 * of what the chart stands on.
 */
internal class Texture(
    val ink: Color,
    val of: (index: Int) -> ChartPattern
) {
    companion object {
        /** No texture at any place. */
        val None: Texture = Texture(Color.Unspecified) { ChartPattern.None }
    }
}

/**
 * Draws [pattern] over [shape], which is filled already, in [ink]: the colour of what the chart stands on, cut into
 * the fill as grooves are. The texture is laid from the scope's top left, so that two shapes of one series side by
 * side have their lines and dots in step. [ChartPattern.None] draws nothing.
 */
internal fun DrawScope.drawPattern(
    pattern: ChartPattern,
    shape: Path,
    ink: Color
) {
    if (pattern == ChartPattern.None) return
    val room = shape.getBounds()
    if (room.width > 0f && room.height > 0f) clipPath(shape) { texture(pattern, room, ink) }
}

/** Draws [pattern] over the box [room], which is filled already, in [ink]: see the overload of a shape. */
internal fun DrawScope.drawPattern(
    pattern: ChartPattern,
    room: Rect,
    ink: Color
) {
    if (pattern == ChartPattern.None || room.width <= 0f || room.height <= 0f) return
    clipRect(room.left, room.top, room.right, room.bottom) { texture(pattern, room, ink) }
}

/** The lines, the dots or the zigzags of [pattern] over all of [room], as far as they reach into it. */
private fun DrawScope.texture(
    pattern: ChartPattern,
    room: Rect,
    ink: Color
) {
    val step = PATTERN_STEP.toPx()
    val width = PATTERN_LINE.toPx()
    val lines = Lines(room, step, width, ink)
    when (pattern) {
        ChartPattern.None -> {
            // Nothing: the callers have returned before this.
        }

        ChartPattern.Diagonal -> {
            lines.slanted(this, rising = true)
        }

        ChartPattern.Dots -> {
            dots(room, step, PATTERN_DOT.toPx(), ink)
        }

        ChartPattern.HorizontalLines -> {
            lines.across(this)
        }

        ChartPattern.Crosshatch -> {
            lines.slanted(this, rising = true)
            lines.slanted(this, rising = false)
        }

        ChartPattern.DiagonalReverse -> {
            lines.slanted(this, rising = false)
        }

        ChartPattern.VerticalLines -> {
            lines.down(this)
        }

        ChartPattern.Grid -> {
            lines.across(this)
            lines.down(this)
        }

        ChartPattern.Zigzag -> {
            zigzags(room, step, width, ink)
        }
    }
}

/**
 * Lines [step] apart, [width] wide, in [ink], over [room]: each at a whole number of steps and a half from the
 * scope's top left, as far as it reaches into the room, and a little past it, where the room cuts it.
 */
private class Lines(
    private val room: Rect,
    private val step: Float,
    private val width: Float,
    private val ink: Color
) {
    /** The steps of a way from [from] to [to] that a line stands at, a line's width past each end. */
    private fun at(
        from: Float,
        to: Float,
        apart: Float
    ): List<Float> {
        val first = ceil((from - width) / apart - HALF).toInt()
        val last = floor((to + width) / apart - HALF).toInt()
        return (first..last).map { (it + HALF) * apart }
    }

    /** Lines across the room. */
    fun across(scope: DrawScope) {
        at(room.top, room.bottom, step).forEach { y ->
            scope.drawLine(ink, Offset(room.left, y), Offset(room.right, y), width)
        }
    }

    /** Lines up and down the room. */
    fun down(scope: DrawScope) {
        at(room.left, room.right, step).forEach { x ->
            scope.drawLine(ink, Offset(x, room.top), Offset(x, room.bottom), width)
        }
    }

    /**
     * Lines a quarter of a turn from both: [rising] from the left, where x and y add up to the same, and otherwise
     * falling, where they differ by the same. They stand [step] apart across their slant, and run a line's width past
     * the room's top and bottom: an end square to a slanted line would leave a corner of it out at the room's edge.
     */
    fun slanted(
        scope: DrawScope,
        rising: Boolean
    ) {
        val apart = step * SQRT_TWO
        val top = room.top - width
        val bottom = room.bottom + width
        if (rising) {
            at(room.left + room.top, room.right + room.bottom, apart).forEach { sum ->
                scope.drawLine(ink, Offset(sum - bottom, bottom), Offset(sum - top, top), width)
            }
        } else {
            at(room.left - room.bottom, room.right - room.top, apart).forEach { gap ->
                scope.drawLine(ink, Offset(gap + top, top), Offset(gap + bottom, bottom), width)
            }
        }
    }
}

/** Dots [radius] round, [step] apart, in rows [step] apart over [room], every other row set half a step along. */
private fun DrawScope.dots(
    room: Rect,
    step: Float,
    radius: Float,
    ink: Color
) {
    for (row in floor((room.top - radius) / step).toInt()..ceil((room.bottom + radius) / step).toInt()) {
        val shift = if (row.mod(2) == 0) 0f else step / 2f
        for (column in floor((room.left - radius - shift) / step).toInt()..ceil((room.right + radius) / step).toInt()) {
            drawCircle(ink, radius, Offset(column * step + shift, row * step))
        }
    }
}

/**
 * Rows of zigzags [step] apart over [room], each going down half a step and up again every half step along, from a
 * half step before the room to one after it: a row that ended at the room's edge would end askew.
 */
private fun DrawScope.zigzags(
    room: Rect,
    step: Float,
    width: Float,
    ink: Color
) {
    val half = step / 2f
    val first = floor(room.left / step).toInt() * 2 - 1
    val last = ceil(room.right / step).toInt() * 2 + 1
    for (row in floor((room.top - half) / step).toInt()..ceil(room.bottom / step).toInt()) {
        val path = Path()
        for (turn in first..last) {
            val at = Offset(turn * half, row * step + if (turn.mod(2) == 0) 0f else half)
            if (turn == first) path.moveTo(at.x, at.y) else path.lineTo(at.x, at.y)
        }
        drawPath(path, ink, style = Stroke(width, join = StrokeJoin.Miter))
    }
}

/**
 * How much of a series' colour the texture over its tint is drawn in: a tint is too light for grooves in what the
 * chart stands on to show, and is hatched in its colour instead.
 */
internal const val HATCH = 0.5f

/** How far apart the lines and the dots of a texture are, how wide its lines, and how far round its dots. */
private val PATTERN_STEP = 6.dp
private val PATTERN_LINE = 1.25.dp
private val PATTERN_DOT = 1.25.dp

private const val HALF = 0.5f
private val SQRT_TWO = sqrt(2f)
