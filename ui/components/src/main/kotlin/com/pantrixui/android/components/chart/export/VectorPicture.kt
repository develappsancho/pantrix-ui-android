package com.pantrixui.android.components.chart.export

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.text.TextLayoutResult
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

/**
 * A picture as what was drawn, not as the pixels it came to: lines, shapes and words, in the order they were drawn,
 * which a file of lines and shapes is written from. It is as large as what was drawn on, in that thing's pixels,
 * and [scale] says how many of those make one unit of the file: a chart drawn at three pixels to a dp is written
 * a third as large, in dp.
 *
 * @property width How wide what was drawn on is.
 * @property height How tall it is.
 * @property scale How many of its pixels make a unit of the file.
 * @property steps What was drawn, in order.
 */
internal class VectorPicture(
    val width: Float,
    val height: Float,
    val scale: Float,
    val steps: List<VectorStep>
)

/** One thing a picture's drawing did. */
internal sealed interface VectorStep

/** Everything from here to the [Restore] that answers it is undone there: what is cut off, and what is turned. */
internal data object Save : VectorStep

/** Undoes what was cut off and turned since the [Save] it answers. */
internal data object Restore : VectorStep

/**
 * What is drawn from here on is moved, turned or sized: a point at x and y is drawn at `a·x + c·y + e` and
 * `b·x + d·y + f`.
 */
internal data class Turn(
    val a: Float,
    val b: Float,
    val c: Float,
    val d: Float,
    val e: Float,
    val f: Float
) : VectorStep

/** What is drawn from here on is cut off outside [path]. */
internal data class Cut(val path: VectorPath) : VectorStep

/** [path] filled with [ink]: by the even-odd rule where [evenOdd] says so, and else by the winding of its lines. */
internal data class Filled(
    val path: VectorPath,
    val ink: Ink,
    val evenOdd: Boolean = false
) : VectorStep

/**
 * A line along [path], [width] wide, with its ends and its corners as [cap] and [join] say, and broken into
 * [dash], a dash and the room after it and so on, where it is not whole.
 */
internal data class Stroked(
    val path: VectorPath,
    val color: Color,
    val width: Float,
    val cap: StrokeCap = StrokeCap.Butt,
    val join: StrokeJoin = StrokeJoin.Miter,
    val dash: List<Float>? = null
) : VectorStep

/**
 * A line of writing: [text] with its left at [x] and its letters standing on [baseline], [size] tall as a type's
 * size is told, [width] wide as it was measured where it was laid out, in [color], and heavier where [bold]. Its
 * box begins at [top] and is [height] tall.
 *
 * @property laid The line as it was laid out: what a file that has no letters for this text draws it from, as a
 *   picture. Null for words that were not laid out.
 */
internal data class Words(
    val text: String,
    val x: Float,
    val baseline: Float,
    val size: Float,
    val width: Float,
    val color: Color,
    val bold: Boolean = false,
    val top: Float = baseline,
    val height: Float = 0f,
    val laid: TextLayoutResult? = null
) : VectorStep

/** What a shape is filled with. */
internal sealed interface Ink

/** One colour all over. */
internal data class Flat(val color: Color) : Ink

/**
 * A run of [colors] from [from] to [to], evenly apart. Past the two ends the colour at that end goes on, or where
 * [mirrored] the run turns back and goes the other way.
 */
internal data class Fade(
    val from: Offset,
    val to: Offset,
    val colors: List<Color>,
    val mirrored: Boolean = false
) : Ink

/** A step of a path: where it moves to, the line or the curve it draws, or that it closes. */
internal sealed interface PathStep

internal data class MoveTo(
    val x: Float,
    val y: Float
) : PathStep

internal data class LineTo(
    val x: Float,
    val y: Float
) : PathStep

/** A curve to [x] and [y] that is pulled towards two points on its way. */
internal data class CurveTo(
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float,
    val x: Float,
    val y: Float
) : PathStep

internal data object ClosePath : PathStep

/** A path as its steps. */
internal data class VectorPath(val steps: List<PathStep>)

/** Builds a path step by step, and knows where it stands: a curve by one point needs where it began. */
internal class PathBuilder {
    private val steps = ArrayList<PathStep>()
    private var at = Offset.Zero
    private var start = Offset.Zero

    fun moveTo(
        x: Float,
        y: Float
    ): PathBuilder = apply {
        steps += MoveTo(x, y)
        at = Offset(x, y)
        start = at
    }

    fun lineTo(
        x: Float,
        y: Float
    ): PathBuilder = apply {
        steps += LineTo(x, y)
        at = Offset(x, y)
    }

    @Suppress("LongParameterList") // A curve is two points that pull it and the point it ends at.
    fun curveTo(
        x1: Float,
        y1: Float,
        x2: Float,
        y2: Float,
        x: Float,
        y: Float
    ): PathBuilder = apply {
        steps += CurveTo(x1, y1, x2, y2, x, y)
        at = Offset(x, y)
    }

    /** A curve pulled towards one point, as the curve by two points that draws the same line. */
    fun quadTo(
        x1: Float,
        y1: Float,
        x: Float,
        y: Float
    ): PathBuilder = curveTo(
        x1 = at.x + (x1 - at.x) * TWO_THIRDS,
        y1 = at.y + (y1 - at.y) * TWO_THIRDS,
        x2 = x + (x1 - x) * TWO_THIRDS,
        y2 = y + (y1 - y) * TWO_THIRDS,
        x = x,
        y = y
    )

    /**
     * Closes the path, back to where it last moved to. A line that was drawn there just before is taken out:
     * closing draws it, and a path may say it or not.
     */
    fun close(): PathBuilder = apply {
        if (steps.lastOrNull() == LineTo(start.x, start.y)) steps.removeAt(steps.lastIndex)
        steps += ClosePath
        at = start
    }

    fun build(): VectorPath = VectorPath(steps.toList())
}

/** The path around [rect]. */
internal fun rectPath(rect: Rect): VectorPath = PathBuilder()
    .moveTo(rect.left, rect.top)
    .lineTo(rect.right, rect.top)
    .lineTo(rect.right, rect.bottom)
    .lineTo(rect.left, rect.bottom)
    .close()
    .build()

/** The straight line from [from] to [to]. */
internal fun linePath(
    from: Offset,
    to: Offset
): VectorPath = PathBuilder().moveTo(from.x, from.y).lineTo(to.x, to.y).build()

/**
 * The path around [rect] with its corners rounded by [radiusX] and [radiusY], neither more than half the side it
 * rounds: a circle, where both are half the sides of a square. A side its two corners leave nothing of is not
 * drawn: an oval is four curves.
 */
internal fun roundRectPath(
    rect: Rect,
    radiusX: Float,
    radiusY: Float
): VectorPath {
    val rx = radiusX.coerceIn(0f, rect.width / 2f)
    val ry = radiusY.coerceIn(0f, rect.height / 2f)
    if (rx <= 0f || ry <= 0f) return rectPath(rect)
    // How far from a corner the two points stand that pull a quarter of a circle round.
    val kx = rx * (1f - QUARTER)
    val ky = ry * (1f - QUARTER)
    val across = rx < rect.width / 2f
    val down = ry < rect.height / 2f
    val path = PathBuilder().moveTo(rect.left + rx, rect.top)
    if (across) path.lineTo(rect.right - rx, rect.top)
    path.curveTo(rect.right - kx, rect.top, rect.right, rect.top + ky, rect.right, rect.top + ry)
    if (down) path.lineTo(rect.right, rect.bottom - ry)
    path.curveTo(rect.right, rect.bottom - ky, rect.right - kx, rect.bottom, rect.right - rx, rect.bottom)
    if (across) path.lineTo(rect.left + rx, rect.bottom)
    path.curveTo(rect.left + kx, rect.bottom, rect.left, rect.bottom - ky, rect.left, rect.bottom - ry)
    if (down) path.lineTo(rect.left, rect.top + ry)
    path.curveTo(rect.left, rect.top + ky, rect.left + kx, rect.top, rect.left + rx, rect.top)
    return path.close().build()
}

/** The oval that [rect] holds. */
internal fun ovalPath(rect: Rect): VectorPath = roundRectPath(rect, rect.width / 2f, rect.height / 2f)

/**
 * The arc of the oval that [rect] holds, from [start] degrees, counted from three o'clock the way a clock goes,
 * over [sweep] degrees: with the two lines to the oval's middle that make it a slice where [toCentre] says so. In
 * pieces of a quarter turn at the most, each a curve.
 */
internal fun arcPath(
    rect: Rect,
    start: Float,
    sweep: Float,
    toCentre: Boolean
): VectorPath {
    val middle = rect.center
    val rx = rect.width / 2f
    val ry = rect.height / 2f

    fun on(degrees: Float): Offset {
        val turn = degrees * PI.toFloat() / HALF_TURN
        return Offset(middle.x + rx * cos(turn), middle.y + ry * sin(turn))
    }
    val pieces = ceil(abs(sweep) / QUARTER_TURN).toInt().coerceAtLeast(1)
    val step = sweep / pieces
    // How far along its tangent each of the two points stands that pull a piece of this many degrees round.
    val pull = FOUR_THIRDS * tan(step * PI.toFloat() / HALF_TURN / A_QUARTER)
    val first = on(start)
    val path = PathBuilder()
    if (toCentre) path.moveTo(middle.x, middle.y).lineTo(first.x, first.y) else path.moveTo(first.x, first.y)
    repeat(pieces) { piece ->
        val from = start + step * piece
        val to = from + step
        val a = on(from)
        val b = on(to)
        val turnA = from * PI.toFloat() / HALF_TURN
        val turnB = to * PI.toFloat() / HALF_TURN
        path.curveTo(
            x1 = a.x - pull * rx * sin(turnA),
            y1 = a.y + pull * ry * cos(turnA),
            x2 = b.x + pull * rx * sin(turnB),
            y2 = b.y - pull * ry * cos(turnB),
            x = b.x,
            y = b.y
        )
    }
    if (toCentre) path.close()
    return path.build()
}

/** How far along a quarter of a circle's side the points stand that pull it round: four thirds of √2 − 1. */
private const val QUARTER = 0.5522848f
private const val TWO_THIRDS = 2f / 3f
private const val FOUR_THIRDS = 4f / 3f

/** A piece of an arc is pulled round by the tangent of a quarter of its angle. */
private const val A_QUARTER = 4f
private const val HALF_TURN = 180f
private const val QUARTER_TURN = 90f
