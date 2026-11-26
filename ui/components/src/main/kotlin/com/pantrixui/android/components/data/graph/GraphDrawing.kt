package com.pantrixui.android.components.data.graph

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.Placeable
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.min
import kotlin.math.sign

/**
 * Draws the dots of the ground, [spacing] apart at the graph's own size and moved and grown with it, in [look]'s
 * colour: twice as far apart, and twice again, where they would stand closer than half [spacing] on the screen, so
 * that a graph looked at from far off is not drawn on a grey of dots.
 */
internal fun DrawScope.drawDots(
    look: GraphLook,
    pan: Offset,
    zoom: Float,
    spacing: Float,
    dot: Float
) {
    if (spacing <= 0f || dot <= 0f) return
    var step = spacing
    while (step * zoom < spacing / 2f) step *= 2f
    val apart = step * zoom
    val points = ArrayList<Offset>()
    val firstX = pan.x + ceil(-pan.x / apart) * apart
    val firstY = pan.y + ceil(-pan.y / apart) * apart
    var y = firstY
    while (y <= size.height) {
        var x = firstX
        while (x <= size.width) {
            points += Offset(x, y)
            x += apart
        }
        y += apart
    }
    drawPoints(points, PointMode.Points, look.paint.dots, strokeWidth = dot, cap = StrokeCap.Round)
}

/**
 * Draws the shown links of [motion]'s layout whose ways pass [area] of the ground, where they are at this point of
 * its move, seen [zoom] times their size with the ground's corner at [pan]: each as [GraphStyle.linkShape] has it, a
 * link that closes a circle in dashes, its turns at right angles rounded at the graph's own size, and with a head at
 * the card it goes to where [pens] give it one.
 */
internal fun DrawScope.drawLinks(
    motion: GraphMotion,
    look: GraphLook,
    area: Rect,
    pan: Offset,
    zoom: Float,
    pens: GraphPens
) {
    val width = pens.linkWidth
    val corner = pens.corner
    val arrow = pens.arrow
    val plan = motion.to ?: return
    val across = look.direction == GraphDirection.StartToEnd
    val shape = look.style.linkShape ?: GraphLinkShape.Curve
    val stroke = (width * zoom).coerceAtLeast(1f)
    val dashes = PathEffect.dashPathEffect(floatArrayOf(stroke * DASH, stroke * DASH))
    plan.linksIn(area).forEach { link ->
        val (way, alpha) = motion.wayOf(link) ?: return@forEach
        val points = List(way.size / 2) { Offset(way[it * 2] * zoom + pan.x, way[it * 2 + 1] * zoom + pan.y) }
        val path = Path()
        path.moveTo(points[0].x, points[0].y)
        for (at in 1 until points.size) path.segment(points[at - 1], points[at], shape, across, corner * zoom)
        val back = plan.shape.back[link]
        drawPath(
            path = path,
            color = look.paint.link,
            alpha = alpha,
            style = Stroke(width = stroke, cap = StrokeCap.Round, pathEffect = if (back) dashes else null)
        )
        if (arrow > 0f) drawHead(points, shape, across, arrow * zoom, look, alpha)
    }
}

/**
 * Goes on from [from] to [to] as [shape] draws a link: a curve that leaves and comes along the way the graph goes,
 * lines at right angles with corners rounded [corner] wide, or a straight line. Two points as far across as each other
 * are joined straight, as a link goes through a layer it passes.
 */
private fun Path.segment(
    from: Offset,
    to: Offset,
    shape: GraphLinkShape,
    across: Boolean,
    corner: Float
) {
    val along = if (across) to.x - from.x else to.y - from.y
    val aside = if (across) to.y - from.y else to.x - from.x
    if (shape == GraphLinkShape.Straight || abs(aside) < HAIR) {
        lineTo(to.x, to.y)
        return
    }
    if (shape == GraphLinkShape.Curve) {
        val half = along / 2f
        if (across) {
            cubicTo(from.x + half, from.y, to.x - half, to.y, to.x, to.y)
        } else {
            cubicTo(from.x, from.y + half, to.x, to.y - half, to.x, to.y)
        }
        return
    }
    // At right angles: along to the middle of the way, across, and along again, each turn rounded.
    val round = min(corner, min(abs(aside) / 2f, abs(along) / 2f))
    val alongSign = sign(along)
    val asideSign = sign(aside)
    if (across) {
        val middle = from.x + along / 2f
        lineTo(middle - alongSign * round, from.y)
        quadraticTo(middle, from.y, middle, from.y + asideSign * round)
        lineTo(middle, to.y - asideSign * round)
        quadraticTo(middle, to.y, middle + alongSign * round, to.y)
    } else {
        val middle = from.y + along / 2f
        lineTo(from.x, middle - alongSign * round)
        quadraticTo(from.x, middle, from.x + asideSign * round, middle)
        lineTo(to.x - asideSign * round, middle)
        quadraticTo(to.x, middle, to.x, middle + alongSign * round)
    }
    lineTo(to.x, to.y)
}

/**
 * Draws the head at the end of a link, [length] long, pointing the way the link comes to the card it goes to: along
 * the way the graph goes for a curve and lines at right angles, and along its last stretch for a straight line.
 */
private fun DrawScope.drawHead(
    points: List<Offset>,
    shape: GraphLinkShape,
    across: Boolean,
    length: Float,
    look: GraphLook,
    alpha: Float
) {
    val end = points.last()
    val before = points[points.size - 2]
    val towards = if (shape == GraphLinkShape.Straight) {
        val run = end - before
        val far = run.getDistance()
        if (far < HAIR) return
        run / far
    } else {
        val along = if (across) end.x - before.x else end.y - before.y
        val sign = if (along < 0f) -1f else 1f
        if (across) Offset(sign, 0f) else Offset(0f, sign)
    }
    val side = Offset(-towards.y, towards.x) * (length * HEAD_WIDTH / 2f)
    val base = end - towards * length
    val head = Path().apply {
        moveTo(end.x, end.y)
        lineTo(base.x + side.x, base.y + side.y)
        lineTo(base.x - side.x, base.y - side.y)
        close()
    }
    drawPath(head, look.paint.link, alpha = alpha)
}

/** How long a dash of a link that closes a circle is, and the gap after it, in widths of the link. */
private const val DASH = 3f

/** How wide a link's head is, for its length. */
private const val HEAD_WIDTH = 0.8f

/** Less than this apart, two numbers of a way are the same. */
private const val HAIR = 0.5f

/** A link's label: written on a patch of the ground, over the link, and told to no screen reader. */
@Composable
internal fun LinkLabel(
    text: String,
    look: GraphLook
) {
    PantrixText(
        text = text,
        modifier = Modifier
            .background(look.paint.ground, RoundedCornerShape(LABEL_CORNER))
            .padding(horizontal = LABEL_PADDING),
        style = look.labelType,
        color = look.paint.linkLabel,
        maxLines = 1,
        role = TextRole.Decorative
    )
}

/**
 * Where the corner of a link's [label] stands on the ground for the link to end at [point]: beside the card it comes
 * to, before it, and over the link, as far from them as [pens] say, along the way the graph goes and across it. A
 * link that closes a circle comes to its card from the other side, and its label stands after it.
 */
internal fun labelCorner(
    point: Offset,
    label: Placeable,
    look: GraphLook,
    back: Boolean,
    pens: GraphPens
): Offset {
    val along = pens.labelAlong
    val across = pens.labelAcross
    return if (look.direction == GraphDirection.StartToEnd) {
        val onTheLeft = look.rtl == back
        val x = if (onTheLeft) point.x - along - label.width else point.x + along
        Offset(x, point.y - across - label.height)
    } else {
        val x = if (look.rtl) point.x - across - label.width else point.x + across
        Offset(x, if (back) point.y + across else point.y - across - label.height)
    }
}
