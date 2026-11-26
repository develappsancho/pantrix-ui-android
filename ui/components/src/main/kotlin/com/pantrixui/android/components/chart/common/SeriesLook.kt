package com.pantrixui.android.components.chart.common

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope

/** How a line goes from one point to the next. */
public enum class ChartCurve {
    /** Straight from point to point. */
    Linear,

    /**
     * Rounded through the points, and never past them: between two points the line stays between their values, so
     * it shows no peak and no dip that the values do not have.
     */
    Smooth,

    /** Level at each point's value, and stepping to the next halfway between the two. */
    Step,

    /** Stepping to a point's value at the point before it: level before each point. */
    StepBefore,

    /** Level after each point, until the next: a value that holds until it changes. */
    StepAfter
}

/** What the room between a line and nought is filled with. */
public enum class ChartFill {
    /** Nothing: a line. */
    None,

    /** A soft tint of the series' colour, the same from the line down. */
    Solid,

    /** The series' colour, fading from the line down to nothing at nought. */
    Gradient
}

/** Whether a line is drawn whole or broken. */
public enum class ChartDash {
    /** A whole line. */
    Solid,

    /** A line of dashes. */
    Dashed,

    /** A line of dots. */
    Dotted
}

/** What marks a point of a line. Shapes tell series apart where colours alone would not. */
public enum class ChartMarker {
    /** No mark, but for a point that stands alone. */
    None,

    /** A round mark. */
    Circle,

    /** A square mark. */
    Square,

    /** A square mark stood on one of its corners. */
    Diamond,

    /** A triangular mark. */
    Triangle
}

/** What a line does at a row that has no value. */
public enum class ChartMissing {
    /** The line stops before it and starts again after it. */
    Gap,

    /** The line goes on from the point before it to the point after it. */
    Connect,

    /** The row is taken to have the value nought. */
    Zero
}

/**
 * Draws this mark with its middle at [center], as large as a circle [size] across: the shapes cover the same area,
 * so that none of them weighs more on the eye than another. No mark is a point that stands alone, and a circle.
 */
internal fun DrawScope.drawMarker(
    marker: ChartMarker,
    center: Offset,
    size: Float,
    color: Color
) {
    when (marker) {
        ChartMarker.None, ChartMarker.Circle -> {
            drawCircle(color = color, radius = size / 2f, center = center)
        }

        ChartMarker.Square -> {
            val side = size * SQUARE_SIDE
            drawRect(color, Offset(center.x - side / 2f, center.y - side / 2f), Size(side, side))
        }

        ChartMarker.Diamond -> {
            val reach = size * DIAMOND_REACH
            val diamond = Path().apply {
                moveTo(center.x, center.y - reach)
                lineTo(center.x + reach, center.y)
                lineTo(center.x, center.y + reach)
                lineTo(center.x - reach, center.y)
                close()
            }
            drawPath(diamond, color)
        }

        ChartMarker.Triangle -> {
            val half = size * TRIANGLE_SIDE / 2f
            val triangle = Path().apply {
                moveTo(center.x, center.y - size * TRIANGLE_RISE)
                lineTo(center.x + half, center.y + size * TRIANGLE_FALL)
                lineTo(center.x - half, center.y + size * TRIANGLE_FALL)
                close()
            }
            drawPath(triangle, color)
        }
    }
}

/**
 * What breaks a line [width] wide into this kind's dashes or dots, for a line that is drawn with round ends: a
 * dash is as long as two of the line's widths between the rounds of its ends, and a dot is the two rounds alone.
 * Null for a line that is drawn whole.
 */
internal fun ChartDash.effect(width: Float): PathEffect? =
    intervals(width)?.let { PathEffect.dashPathEffect(it.toFloatArray()) }

/**
 * The dashes of this kind for a line [width] wide: how long a dash is and how much room comes after it. Null for a
 * line that is drawn whole.
 */
internal fun ChartDash.intervals(width: Float): List<Float>? = when (this) {
    ChartDash.Solid -> null
    ChartDash.Dashed -> listOf(width * DASH, width * DASH_GAP)
    ChartDash.Dotted -> listOf(DOT, width * DOT_GAP)
}

/** The side of a square that covers what a circle one across does. */
private const val SQUARE_SIDE = 0.886f

/** How far a diamond of that area reaches from its middle to each of its corners. */
private const val DIAMOND_REACH = 0.627f

/** The side of a triangle of that area, and how far over and under its middle its top and its foot are. */
private const val TRIANGLE_SIDE = 1.347f
private const val TRIANGLE_RISE = 0.778f
private const val TRIANGLE_FALL = 0.389f

/** A dash and the room after it, in widths of the line: the round ends take a width of the room. */
private const val DASH = 2f
private const val DASH_GAP = 3f

/** A dot is a line of no length with its two round ends, and the room after it in widths of the line. */
private const val DOT = 0.01f
private const val DOT_GAP = 2.5f
