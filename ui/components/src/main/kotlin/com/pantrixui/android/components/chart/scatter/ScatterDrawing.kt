package com.pantrixui.android.components.chart.scatter

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.pantrixui.android.components.chart.cartesian.crisp
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.drawMarker
import com.pantrixui.android.components.chart.common.drawPattern

/**
 * The line at nought of the axis along the chart, where that axis has values on both sides of it: what the line at
 * nought of the axis up the chart is to the values up it.
 */
internal fun DrawScope.drawNoughtUp(
    geometry: ScatterGeometry,
    look: ChartLook
) {
    val width = look.style.gridWidth.toPx()
    if (width <= 0f || geometry.across.least >= 0.0 || geometry.across.most <= 0.0) return
    val x = crisp(geometry.x(0.0), width)
    drawLine(look.paint.axis, Offset(x, geometry.plot.top), Offset(x, geometry.plot.bottom), width)
}

/** Behind the points: the two lines through the middle of the one that is pointed at, across the plot and up it. */
internal fun DrawScope.drawCrosshair(
    geometry: ScatterGeometry,
    at: Offset,
    look: ChartLook
) {
    val width = look.style.gridWidth.toPx()
    if (width <= 0f) return
    val plot = geometry.plot
    val x = crisp(at.x, width)
    val y = crisp(at.y, width)
    drawLine(look.paint.crosshair, Offset(x, plot.top), Offset(x, plot.bottom), width)
    drawLine(look.paint.crosshair, Offset(plot.left, y), Offset(plot.right, y), width)
}

/**
 * The points, in the order they are given, and over them all the one that is [pointed] at, with a soft ring about
 * it. A point with no size is its series' mark, and larger while it is pointed at. A bubble is a disc in a share of
 * its series' colour, so that one under another shows through, with its edge in the whole colour; pointed at, it
 * is filled whole.
 */
internal fun DrawScope.drawDots(
    dots: List<DrawnDot>,
    pointed: ScatterAt?,
    look: ChartLook,
    colorOf: (ScatterRun) -> Color
) {
    val edge = (look.style.lineWidth.toPx() / 2f).coerceAtLeast(1f)
    val (its, others) = dots.partition { it.at == pointed }
    others.forEach { dot -> drawDot(dot, colorOf(dot.at.run), edge, look, grown = null) }
    val ring = look.style.selectedMarkerSize.toPx() / 2f
    its.forEach { dot ->
        val color = colorOf(dot.at.run)
        drawCircle(color.copy(alpha = color.alpha * RING), dot.radius + ring, dot.center)
        drawDot(dot, color, edge, look, grown = (look.style.selectedMarkerSize - look.style.markerSize).toPx())
    }
}

/**
 * One point: a bubble with its edge, cut with its series' texture, or its series' mark. The point that is pointed at
 * is [grown] pixels larger where it is a mark, and filled whole where it is a bubble; null for every other point.
 */
private fun DrawScope.drawDot(
    dot: DrawnDot,
    color: Color,
    edge: Float,
    look: ChartLook,
    grown: Float?
) {
    val run = dot.at.run
    if (run.sized) {
        val fill = if (grown != null) color else color.copy(alpha = color.alpha * BUBBLE)
        drawCircle(fill, dot.radius, dot.center)
        val disc = Path().apply { addOval(Rect(dot.center, dot.radius)) }
        drawPattern(run.patternIn(look.patterns), disc, look.paint.ground)
        // Inside the bubble's rim, so that the bubble is as large as its size says.
        drawCircle(color, (dot.radius - edge / 2f).coerceAtLeast(0f), dot.center, style = Stroke(edge))
    } else {
        drawMarker(run.shapeIn(look.patterns), dot.center, dot.radius * 2f + (grown ?: 0f), color)
    }
}

/** How much of its series' colour a bubble is filled with. */
private const val BUBBLE = 0.5f

/** How much of it the ring around the point that is pointed at has. */
private const val RING = 0.24f
