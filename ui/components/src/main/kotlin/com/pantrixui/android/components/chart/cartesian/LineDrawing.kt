package com.pantrixui.android.components.chart.cartesian

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.pantrixui.android.components.chart.common.ChartCurve
import com.pantrixui.android.components.chart.common.ChartFill
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartMissing
import com.pantrixui.android.components.chart.common.HATCH
import com.pantrixui.android.components.chart.common.drawMarker
import com.pantrixui.android.components.chart.common.drawPattern
import com.pantrixui.android.components.chart.export.Fade
import com.pantrixui.android.components.chart.export.Flat
import com.pantrixui.android.components.chart.export.Ink
import com.pantrixui.android.components.chart.export.dashed
import com.pantrixui.android.components.chart.export.fillPath
import kotlin.math.abs

/** A point of a line as it stands in the plot: where its value is, and under it where the series starts from. */
private class Stood(
    val top: Offset,
    val foot: Offset
)

/**
 * A series of a line: the room under it where that is filled, the line through its points, cut or joined where a
 * value is missing, and the marks on its points.
 *
 * Only the points in sight are drawn. Where they are more than the chart's decimation lets be, [DENSE] to a pixel of
 * the plot's width unless it says, the line goes through those of them the decimation keeps, straight from one to the
 * next, and the points have no marks: the line is traced in a fraction of the time. A chart with no decimation
 * draws every point.
 *
 * The room under a series of a stack goes down to the line of the series it stands on, drawn as [floor] says: the
 * curve of that series, so that the two meet with no gap and no overlap.
 */
@Suppress("LongParameterList") // The series, where it stands and on what, and what it is drawn with.
internal fun DrawScope.drawLineSeries(
    geometry: PlotGeometry,
    series: LineSeries<*>,
    color: Color,
    levels: RunLevels,
    look: ChartLook,
    floor: ChartCurve? = null
) {
    val stood = geometry.inSight.map { index ->
        geometry.point(index, levels.to[index])?.let { top ->
            Stood(top, Offset(top.x, geometry.yWithin(levels.from[index])))
        }
    }
    val width = look.style.lineWidth.toPx()
    val mark = look.style.markerSize.toPx()
    val dense = look.decimation.thins(stood.size, geometry.plot.width)
    val run = levels.run
    val dash = run.dashIn(look)
    val pattern = run.patternIn(look)
    stretchesOf(stood, connect = series.missing == ChartMissing.Connect).forEach { all ->
        val stretch = look.decimation.thin(all, geometry.plot.width) { it.top }
        val curve = if (dense) ChartCurve.Linear else series.curve
        val under = if (dense) ChartCurve.Linear else floor ?: series.curve
        val tops = stretch.map { it.top }
        if (series.fill != ChartFill.None && stretch.size > 1) {
            val atTheLine = look.style.areaAlpha.takeUnless { it.isNaN() } ?: FILL_AT_THE_LINE
            val fill = fillOf(series, color, stretch, atTheLine)
            val area = areaUnder(stretch, series.stack, curve to under, geometry.base)
            fillPath(area, fill.brush, fill.ink)
            drawPattern(pattern, area, color.copy(alpha = HATCH))
        }
        if (stretch.size > 1) {
            val line = PathTracer().apply { trace(tops, curve) }.path
            val stroke = Stroke(
                width = width,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
                pathEffect = dashed(dash, width)
            )
            drawPath(line, color, style = stroke)
        } else {
            // A point with none before it and none after: a line through it would be nothing at all.
            drawMarker(ChartMarker.Circle, tops.first(), mark, color)
        }
    }
    val marker = run.markerIn(look)
    if (marker != ChartMarker.None && !dense) {
        stood.filterNotNull().forEach { point -> drawMarker(marker, point.top, mark, color) }
    }
}

/**
 * The room under the line that goes through [stretch]: down to [base] for a series that stands on nought, and for a
 * series of a [stack] down to the line of the series it stands on. [curves] are how the line is drawn and how the
 * line under it is.
 */
private fun areaUnder(
    stretch: List<Stood>,
    stack: String?,
    curves: Pair<ChartCurve, ChartCurve>,
    base: Float
): Path {
    val tops = stretch.map { it.top }
    return PathTracer().apply {
        if (stack == null) {
            traceArea(tops, curves.first, base)
        } else {
            traceBetween(tops, stretch.map { it.foot }, curves.first, curves.second)
        }
    }.path
}

/**
 * What the room under a line is filled with: a tint of [color], or [color] fading from the point of the line that
 * is furthest from what it stands on, where it is strongest at [atTheLine] of it, down to that. Mirrored past nought
 * for a line that crosses it; a series of a stack fades to the lowest of the line it stands on, and no further.
 */
private fun fillOf(
    series: LineSeries<*>,
    color: Color,
    stretch: List<Stood>,
    atTheLine: Float
): AreaFill = if (series.fill == ChartFill.Gradient) {
    val furthest = stretch.maxBy { abs(it.top.y - it.foot.y) }
    val down = furthest.top.y <= furthest.foot.y
    val colors = listOf(color.copy(alpha = atTheLine), color.copy(alpha = 0f))
    val startY = furthest.top.y
    val endY = if (down) stretch.maxOf { it.foot.y } else stretch.minOf { it.foot.y }
    val mirrored = series.stack == null
    AreaFill(
        brush = Brush.verticalGradient(colors, startY, endY, if (mirrored) TileMode.Mirror else TileMode.Clamp),
        ink = Fade(Offset(0f, startY), Offset(0f, endY), colors, mirrored)
    )
} else {
    val tint = color.copy(alpha = FILL_TINT)
    AreaFill(Brush.verticalGradient(listOf(tint, tint)), Flat(tint))
}

/** What the room under a line is filled with: as a screen is told it, and as a file is. */
private class AreaFill(
    val brush: Brush,
    val ink: Ink
)

/** How much of a series' colour its fill has at the line, where it fades, and all over, where it is a tint. */
private const val FILL_AT_THE_LINE = 0.32f
internal const val FILL_TINT = 0.16f
