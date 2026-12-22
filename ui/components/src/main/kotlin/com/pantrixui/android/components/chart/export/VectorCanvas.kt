package com.pantrixui.android.components.chart.export

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.PathSegment
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.Vertices
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

/**
 * A canvas that keeps what is drawn on it as lines, shapes and words: what a chart draws on a screen is drawn on
 * it by the same code, and written into a file from what it kept.
 *
 * It keeps what a chart draws: paths and the shapes that are paths, filled or stroked in a colour, cut off and
 * turned. Three things reach a canvas only as what Android made of them, and are told to this one beside the
 * drawing: a line of writing ([words]), the dashes of a broken line ([dashed]) and a run of colours ([fill]).
 * Pictures, a layer drawn faint as a whole, and what is cut out rather than cut off are not kept.
 */
@Suppress("TooManyFunctions") // A canvas has the functions its interface asks of it.
internal class VectorCanvas : Canvas {
    private val kept = ArrayList<VectorStep>()
    private val dashes = ArrayList<Pair<PathEffect, List<Float>>>()

    /** What was drawn so far, in order. */
    val steps: List<VectorStep> get() = kept

    /** Says that [effect] breaks a line into [intervals]: a dash, the room after it, and so on. */
    fun dashed(
        effect: PathEffect,
        intervals: List<Float>
    ) {
        dashes += effect to intervals
    }

    /** [path] filled with [ink]: a run of colours, which a paint does not say, or one colour. */
    fun fill(
        path: Path,
        ink: Ink
    ) {
        kept += Filled(path.kept(), ink, path.fillType == PathFillType.EvenOdd)
    }

    /**
     * A line of writing as it was laid out, its box beginning at [topLeft], in [color]: kept as its text, where it
     * stands and how large it is, for a file that writes it in a typeface of its own.
     */
    fun words(
        laid: TextLayoutResult,
        color: Color,
        topLeft: Offset
    ) {
        val style = laid.layoutInput.style
        val size = with(laid.layoutInput.density) { style.fontSize.toPx() }
        kept += Words(
            text = laid.layoutInput.text.text,
            x = topLeft.x,
            baseline = topLeft.y + laid.firstBaseline,
            size = size,
            width = laid.size.width.toFloat(),
            color = color,
            bold = (style.fontWeight ?: FontWeight.Normal) >= FontWeight.SemiBold,
            top = topLeft.y,
            height = laid.size.height.toFloat(),
            laid = laid
        )
    }

    override fun save() {
        kept += Save
    }

    override fun restore() {
        kept += Restore
    }

    /** A layer is kept as what is drawn in it: what the layer's paint would do to it as a whole is not. */
    override fun saveLayer(
        bounds: Rect,
        paint: Paint
    ) = save()

    override fun translate(
        dx: Float,
        dy: Float
    ) {
        // A move of nothing is none: nothing is written for it.
        if (dx == 0f && dy == 0f) return
        kept += Turn(a = 1f, b = 0f, c = 0f, d = 1f, e = dx, f = dy)
    }

    override fun scale(
        sx: Float,
        sy: Float
    ) {
        kept += Turn(a = sx, b = 0f, c = 0f, d = sy, e = 0f, f = 0f)
    }

    override fun rotate(degrees: Float) {
        val turn = degrees * PI.toFloat() / HALF_TURN
        kept += Turn(a = cos(turn), b = sin(turn), c = -sin(turn), d = cos(turn), e = 0f, f = 0f)
    }

    override fun skew(
        sx: Float,
        sy: Float
    ) {
        kept += Turn(a = 1f, b = tan(sy), c = tan(sx), d = 1f, e = 0f, f = 0f)
    }

    /** Of a matrix of four by four, what moves, turns and sizes a flat picture. */
    override fun concat(matrix: Matrix) {
        val v = matrix.values
        kept += Turn(
            a = v[Matrix.ScaleX],
            b = v[Matrix.SkewY],
            c = v[Matrix.SkewX],
            d = v[Matrix.ScaleY],
            e = v[Matrix.TranslateX],
            f = v[Matrix.TranslateY]
        )
    }

    override fun clipRect(
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        clipOp: ClipOp
    ) {
        if (clipOp == ClipOp.Intersect) kept += Cut(rectPath(Rect(left, top, right, bottom)))
    }

    override fun clipPath(
        path: Path,
        clipOp: ClipOp
    ) {
        if (clipOp == ClipOp.Intersect) kept += Cut(path.kept())
    }

    override fun drawLine(
        p1: Offset,
        p2: Offset,
        paint: Paint
    ) = stroke(linePath(p1, p2), paint)

    override fun drawRect(
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        paint: Paint
    ) = draw(rectPath(Rect(left, top, right, bottom)), paint)

    override fun drawRoundRect(
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        radiusX: Float,
        radiusY: Float,
        paint: Paint
    ) = draw(roundRectPath(Rect(left, top, right, bottom), radiusX, radiusY), paint)

    override fun drawOval(
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        paint: Paint
    ) = draw(ovalPath(Rect(left, top, right, bottom)), paint)

    override fun drawCircle(
        center: Offset,
        radius: Float,
        paint: Paint
    ) = draw(ovalPath(Rect(center, radius)), paint)

    override fun drawArc(
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        startAngle: Float,
        sweepAngle: Float,
        useCenter: Boolean,
        paint: Paint
    ) = draw(arcPath(Rect(left, top, right, bottom), startAngle, sweepAngle, useCenter), paint)

    override fun drawPath(
        path: Path,
        paint: Paint
    ) = draw(path.kept(), paint, path.fillType == PathFillType.EvenOdd)

    /** Points are kept as the short lines and the dots they are drawn as; what is drawn between them is. */
    override fun drawPoints(
        pointMode: PointMode,
        points: List<Offset>,
        paint: Paint
    ) {
        when (pointMode) {
            PointMode.Lines -> points.chunked(2).forEach { if (it.size == 2) stroke(linePath(it[0], it[1]), paint) }
            PointMode.Polygon -> points.zipWithNext().forEach { (from, to) -> stroke(linePath(from, to), paint) }
            else -> points.forEach { stroke(linePath(it, it), paint) }
        }
    }

    override fun drawRawPoints(
        pointMode: PointMode,
        points: FloatArray,
        paint: Paint
    ) = drawPoints(pointMode, points.toList().chunked(2).filter { it.size == 2 }.map { Offset(it[0], it[1]) }, paint)

    /** A picture of pixels has no lines to keep. */
    override fun drawImage(
        image: ImageBitmap,
        topLeftOffset: Offset,
        paint: Paint
    ) = Unit

    override fun drawImageRect(
        image: ImageBitmap,
        srcOffset: IntOffset,
        srcSize: IntSize,
        dstOffset: IntOffset,
        dstSize: IntSize,
        paint: Paint
    ) = Unit

    override fun drawVertices(
        vertices: Vertices,
        blendMode: BlendMode,
        paint: Paint
    ) = Unit

    override fun enableZ() = Unit

    override fun disableZ() = Unit

    private fun draw(
        path: VectorPath,
        paint: Paint,
        evenOdd: Boolean = false
    ) {
        if (paint.style == PaintingStyle.Stroke) {
            stroke(path, paint)
        } else {
            kept += Filled(path, Flat(paint.color), evenOdd)
        }
    }

    private fun stroke(
        path: VectorPath,
        paint: Paint
    ) {
        val effect = paint.pathEffect
        val dash = effect?.let { asked -> dashes.firstOrNull { it.first === asked }?.second }
        kept += Stroked(path, paint.color, paint.strokeWidth, paint.strokeCap, paint.strokeJoin, dash)
    }
}

/**
 * This path as its steps: a curve that is pulled towards one point is kept as the same curve by two. A segment
 * holds its points in a row, x and then y, the point it starts from first. Each step is read into that one row, and no
 * object is made for it: a chart of many points is a path of many steps.
 */
@Suppress("MagicNumber") // The places of a segment's points in that row, and its length.
internal fun Path.kept(): VectorPath {
    val path = PathBuilder()
    val segments = iterator()
    val p = FloatArray(8)
    while (segments.hasNext()) {
        // A path is asked for its conics as curves by one point, and has no more to say when it is done.
        when (segments.next(p)) {
            PathSegment.Type.Move -> path.moveTo(p[0], p[1])
            PathSegment.Type.Line -> path.lineTo(p[2], p[3])
            PathSegment.Type.Quadratic -> path.quadTo(p[2], p[3], p[4], p[5])
            PathSegment.Type.Cubic -> path.curveTo(p[2], p[3], p[4], p[5], p[6], p[7])
            PathSegment.Type.Close -> path.close()
            PathSegment.Type.Conic, PathSegment.Type.Done -> Unit
        }
    }
    return path.build()
}

private const val HALF_TURN = 180f
