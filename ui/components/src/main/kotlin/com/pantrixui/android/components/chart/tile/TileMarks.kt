package com.pantrixui.android.components.chart.tile

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartWriting
import com.pantrixui.android.components.chart.common.drawOnPlate
import com.pantrixui.android.components.chart.export.drawWords
import com.pantrixui.android.components.elements.divider.DividerDash
import kotlin.math.roundToInt

/**
 * A shape of a chart of rectangles that stands for no value of its own and is not pointed at: the bar of a Gantt
 * chart's group, which sums its tasks up, and what a funnel's stage lost against the one before it.
 *
 * @property outline Its corners, one after another around it.
 * @property color What it is filled with.
 * @property border The colour of the line around it, a hairline wide, or `Color.Unspecified` for none.
 * @property dash How that line is broken into dashes, or null for a solid line.
 * @property foot The side a rectangle of a mark stands on, where it is rounded at its other end as a bar is: a funnel's
 *   loss over a standing bar. Null for a mark drawn with the corners it is given.
 */
@Immutable
internal class TileMark(
    val outline: List<Offset>,
    val color: Color,
    val border: Color = Color.Unspecified,
    val dash: DividerDash? = null,
    val foot: TileFoot? = null
)

/**
 * An arrow of a chart of rectangles, from one of them to another: a Gantt chart's task to the one that follows it.
 *
 * @property points Where it runs, turn after turn, from where it starts to the point of its head.
 * @property head How long its head is, and as wide.
 */
@Immutable
internal class TileArrow(
    val points: List<Offset>,
    val head: Float
)

/**
 * [mark], filled in its colour, as much of it as [shown] says: it comes in with the rectangles. A rectangle that stands
 * on a [TileMark.foot] is rounded at its other end by [radius].
 */
internal fun DrawScope.drawMark(
    mark: TileMark,
    shown: Float,
    radius: Float = 0f
) {
    if (mark.outline.isEmpty()) return
    val rounded = mark.foot?.takeIf { mark.outline.size == RECTANGLE_CORNERS }?.let { foot ->
        roundedAwayFrom(boundsOf(mark.outline), foot, CornerRadius(radius))
    }
    val path = Path().apply {
        if (rounded != null) {
            addRoundRect(rounded)
        } else {
            mark.outline.forEachIndexed { place, corner ->
                if (place == 0) moveTo(corner.x, corner.y) else lineTo(corner.x, corner.y)
            }
            close()
        }
    }
    val seen = shown.coerceIn(0f, 1f)
    drawPath(path, mark.color.copy(alpha = mark.color.alpha * seen))
    if (mark.border.isSpecified && mark.border.alpha > 0f) {
        val width = MARK_EDGE.toPx()
        val dashes = mark.dash?.let { PathEffect.dashPathEffect(floatArrayOf(it.dash.toPx(), it.gap.toPx())) }
        // Inside the shape: an edge half outside it would stand over what is next to it.
        val inside = Path().apply {
            val inset = width / 2f
            val box = boundsOf(mark.outline).deflate(inset)
            val foot = mark.foot
            val corner = CornerRadius((radius - inset).coerceAtLeast(0f))
            if (foot == null) addRect(box) else addRoundRect(roundedAwayFrom(box, foot, corner))
        }
        drawPath(
            path = if (mark.outline.size == RECTANGLE_CORNERS) inside else path,
            color = mark.border.copy(alpha = mark.border.alpha * seen),
            style = Stroke(width = width, pathEffect = dashes)
        )
    }
}

/** The rectangle around [corners]. */
private fun boundsOf(corners: List<Offset>): Rect =
    Rect(corners.minOf { it.x }, corners.minOf { it.y }, corners.maxOf { it.x }, corners.maxOf { it.y })

/** How wide the line around a mark is: a hairline, as a dashed chip's edge. */
private val MARK_EDGE = 1.dp

/** How many corners a mark that is a rectangle has. */
private const val RECTANGLE_CORNERS = 4

/**
 * [arrow] in [color]: a line as wide as the chart's grid lines, a pixel at the least, along its points to the foot
 * of its head, and the head a filled triangle that points the way the line's last stretch goes.
 */
internal fun DrawScope.drawArrow(
    arrow: TileArrow,
    color: Color,
    look: ChartLook
) {
    if (arrow.points.size < 2) return
    val tip = arrow.points.last()
    val way = (tip - arrow.points[arrow.points.size - 2]).let { it / it.getDistance().coerceAtLeast(A_HAIR) }
    val foot = tip - way * arrow.head
    val line = Path().apply {
        moveTo(arrow.points.first().x, arrow.points.first().y)
        arrow.points.subList(1, arrow.points.size - 1).forEach { lineTo(it.x, it.y) }
        lineTo(foot.x, foot.y)
    }
    drawPath(line, color, style = Stroke(look.style.gridWidth.toPx().coerceAtLeast(1f)))
    val across = Offset(-way.y, way.x) * (arrow.head / 2f)
    val head = Path().apply {
        moveTo(tip.x, tip.y)
        (foot + across).let { lineTo(it.x, it.y) }
        (foot - across).let { lineTo(it.x, it.y) }
        close()
    }
    drawPath(head, color)
}

/**
 * Draws [draw] cut at the two sides of [window] where a part of the chart is in view in it, from the top of the
 * chart to its foot, and whole otherwise: what is written beside and under the box is drawn outside it.
 */
internal inline fun DrawScope.cutAt(
    window: TileWindow?,
    draw: DrawScope.() -> Unit
) {
    if (window != null && window.cut) {
        clipRect(window.box.left, 0f, window.box.right, size.height) { draw() }
    } else {
        draw()
    }
}

/**
 * A band from one rectangle to another: it leaves the one level and arrives at the other level, bending halfway between
 * them, and goes level past what stands between the two. It is fainter than the rectangles; while a value is pointed
 * at, the bands of that value are drawn stronger and every other one fainter still. It comes in with the rectangles, by
 * growing clearer.
 */
internal fun DrawScope.drawRibbon(
    ribbon: Ribbon,
    pointed: Int,
    shown: Float
) {
    val share = when {
        pointed == NONE -> RIBBON
        ribbon.from == pointed || ribbon.to == pointed || ribbon.index == pointed -> RIBBON_POINTED
        else -> RIBBON_ASIDE
    }
    val foot = ribbon.width
    val band = Path().apply {
        ribbon.bends.forEachIndexed { place, bend ->
            val (start, end) = bend.start to bend.end
            val halfway = (start.x + end.x) / 2f
            if (place == 0) moveTo(start.x, start.y) else lineTo(start.x, start.y)
            cubicTo(halfway, start.y, halfway, end.y, end.x, end.y)
        }
        ribbon.bends.asReversed().forEach { bend ->
            val (start, end) = bend.start to bend.end
            val halfway = (start.x + end.x) / 2f
            lineTo(end.x, end.y + foot)
            cubicTo(halfway, end.y + foot, halfway, start.y + foot, start.x, start.y + foot)
        }
        close()
    }
    drawPath(band, ribbon.color.copy(alpha = ribbon.color.alpha * share * shown))
}

/** What is written about a chart's rectangles, on a plate of the tooltip's fill where [TileGeometry.plated]. */
internal fun DrawScope.drawWordsOf(
    geometry: TileGeometry,
    look: ChartLook,
    writing: ChartWriting
) {
    geometry.words.forEach { words ->
        val at = Offset(words.x.roundToInt().toFloat(), words.y.roundToInt().toFloat())
        val weight = words.weight
        val laid = if (weight == null) {
            writing.layout(words.text)
        } else {
            writing.layout(words.text, weight, smaller = false)
        }
        val ink = words.color.takeOrElse { look.paint.label }
        if (geometry.plated) {
            drawOnPlate(laid, at, ink, look.paint.tooltipContainer)
        } else {
            drawWords(laid, ink, at)
        }
    }
}

/**
 * How much of its colour a band between two rectangles is drawn in: as it is, where it is of the value that is
 * pointed at, and where another value is.
 */
private const val RIBBON = 0.35f
private const val RIBBON_POINTED = 0.6f
private const val RIBBON_ASIDE = 0.15f

/** Less than which a stretch of an arrow has no way of its own. */
private const val A_HAIR = 0.001f
