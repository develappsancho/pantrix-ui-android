package com.pantrixui.android.components.chart.cartesian

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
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
import com.pantrixui.android.components.chart.export.fillPath

/**
 * A point of a line as it stands in the plot: the place it is at, where its value is, and under it where the series
 * starts from.
 */
private class Stood(
    val index: Int,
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
            Stood(index, top, Offset(top.x, geometry.yWithin(levels.from[index])))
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
            val fill = fillOf(series, color, geometry.fadeOf(levels, all.first().index), atTheLine)
            val area = areaOfDense(stretch, series.stack, geometry.base, width).takeIf { dense }
                ?: areaUnder(stretch, series.stack, curve to under, geometry.base)
            fillPath(area, fill.brush, fill.ink)
            drawPattern(pattern, area, color.copy(alpha = HATCH))
        }
        if (stretch.size > 1) {
            drawTraced(tops, curve, color, width, dash, dense)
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

/** [areaUnder] of a line that was thinned, where its values jump about in every column of pixels: see [roomOfDense]. */
private fun areaOfDense(
    stretch: List<Stood>,
    stack: String?,
    base: Float,
    width: Float
): Path? {
    val tops = stretch.map { it.top }
    val feet = if (stack == null) {
        listOf(Offset(tops.first().x, base), Offset(tops.last().x, base))
    } else {
        stretch.map { it.foot }
    }
    return roomOfDense(tops, feet, width)
}

/**
 * Where the fill of a stretch of a line fades: from [strong], the height of the point of the stretch that is furthest
 * from what it stands on, to [gone], the lowest of what it stands on, or the highest where the point is under it.
 */
private class Fading(
    val strong: Float,
    val gone: Float
)

/**
 * Where the fill of the stretch of the series [levels] fades that goes through the place [index]. It goes by all of the
 * stretch, the places out of view too: a chart that is looked at closer and moved along has the same colours at the
 * same heights all the way.
 */
private fun PlotGeometry.fadeOf(
    levels: RunLevels,
    index: Int
): Fading {
    val stretch = levels.stretchAt(index)
    val strong = y(stretch.furthest)
    val down = strong <= yWithin(stretch.standsAt)
    return Fading(strong, yWithin(if (down) stretch.leastFoot else stretch.mostFoot))
}

/**
 * What the room under a line is filled with: a tint of [color], or [color] fading as [fade] says, from where it is
 * strongest, [atTheLine] of it, to nothing. Mirrored past nought for a line that crosses it; a series of a stack fades
 * to the lowest of the line it stands on, and no further.
 */
private fun fillOf(
    series: LineSeries<*>,
    color: Color,
    fade: Fading,
    atTheLine: Float
): AreaFill = if (series.fill == ChartFill.Gradient) {
    val colors = listOf(color.copy(alpha = atTheLine), color.copy(alpha = 0f))
    val mirrored = series.stack == null
    val beyond = if (mirrored) TileMode.Mirror else TileMode.Clamp
    AreaFill(
        brush = Brush.verticalGradient(colors, fade.strong, fade.gone, beyond),
        ink = Fade(Offset(0f, fade.strong), Offset(0f, fade.gone), colors, mirrored)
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
