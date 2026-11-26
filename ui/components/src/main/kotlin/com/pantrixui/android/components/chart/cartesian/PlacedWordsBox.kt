package com.pantrixui.android.components.chart.cartesian

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.IntSize
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Where the box of these words, written [size] large, begins before they are turned about their point: its left and
 * its top. Words turned back end at their point, and words turned on from the right begin there, their middle at it.
 */
internal fun PlacedWords.start(size: IntSize): Offset = when {
    turn == 0f -> Offset(x, y)
    turn < 0f -> Offset(x - size.width, y - size.height / 2f)
    else -> Offset(x, y - size.height / 2f)
}

/**
 * The box these words cover, written [size] large: their own box, or, turned, the box around them as they are
 * turned about their point.
 */
internal fun PlacedWords.room(size: IntSize): Rect {
    val start = start(size)
    if (turn == 0f) return Rect(start, Size(size.width.toFloat(), size.height.toFloat()))
    val corners = listOf(start.x, start.x + size.width).flatMap { across ->
        listOf(start.y, start.y + size.height).map { down -> turned(across - x, down - y) }
    }
    return Rect(corners.minOf { it.x }, corners.minOf { it.y }, corners.maxOf { it.x }, corners.maxOf { it.y })
}

/** The point [across] and [down] from these words' point, turned about it as they are. */
private fun PlacedWords.turned(
    across: Float,
    down: Float
): Offset {
    val angle = turn / HALF_TURN * PI
    val turnedAcross = across * cos(angle) - down * sin(angle)
    val turnedDown = across * sin(angle) + down * cos(angle)
    return Offset(x + turnedAcross.toFloat(), y + turnedDown.toFloat())
}

/** Half a turn, in degrees. */
private const val HALF_TURN = 180.0
