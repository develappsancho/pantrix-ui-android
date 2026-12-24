package com.pantrixui.android.components.chart.cartesian

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pantrixui.android.components.chart.common.ChartCurve
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartDecimation
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.HATCH
import com.pantrixui.android.components.chart.common.Texture
import com.pantrixui.android.components.chart.common.drawMarker
import com.pantrixui.android.components.chart.common.drawPattern
import com.pantrixui.android.components.chart.export.dashed

/**
 * A range: a bar at each place from the one of its two values to the other, or a band from place to place between
 * the line through the values it reaches and the line through those it starts from, with the two lines and their
 * marks as the series says. A band of more places in view than the chart's decimation lets be is thinned as a line is,
 * by both of its lines, drawn straight from one place to the next, and has no marks.
 */
@Suppress("LongParameterList") // What is drawn, where it stands among the chart's bars, and what it is drawn with.
internal fun DrawScope.drawRangeSeries(
    geometry: PlotGeometry,
    series: RangeSeries<*>,
    color: Color,
    levels: RunLevels,
    slots: BarSlots,
    look: ChartLook
) {
    val run = levels.run
    val pattern = run.patternIn(look)
    if (series.kind == RangeKind.Bar) {
        val texture = Texture(look.paint.ground) { pattern }
        drawBarSeries(geometry, levels, slots, floats = true, texture = texture) { color }
    } else {
        val width = look.style.lineWidth.toPx()
        val drawing = BandDrawing(color, width, run.dashIn(look), pattern)
        val ends = geometry.endsOf(levels)
        val dense = look.decimation.thins(ends.size, geometry.plot.width)
        stretchesOf(ends, connect = false).forEach { stretch ->
            drawBand(look.decimation.thinBand(stretch, geometry.plot.width), series, drawing, dense)
            if (!dense) drawBandMarks(stretch, run.markerIn(look), color, look.style.markerSize.toPx())
        }
    }
}

/** The [marker], [size] wide, on each point of both lines of a [stretch] of a band. */
private fun DrawScope.drawBandMarks(
    stretch: List<Pair<Offset, Offset>>,
    marker: ChartMarker,
    color: Color,
    size: Float
) {
    if (marker == ChartMarker.None) return
    stretch.forEach { (reached, started) ->
        drawMarker(marker, reached, size, color)
        drawMarker(marker, started, size, color)
    }
}

/**
 * What a band is drawn with: its colour, how wide its lines are and with what dashes, and the texture its tint is
 * hatched with in its colour.
 */
private class BandDrawing(
    val color: Color,
    val width: Float,
    val dash: ChartDash,
    val pattern: ChartPattern
)

/**
 * One stretch of a band, through the places that follow one another with none missing between them: the tint
 * between its two lines as much of the colour as the [series] says, hatched with its texture, and the two lines,
 * each as wide as [drawing] says, where it draws them. A stretch of one place is a line from the value it starts
 * from to the value it reaches, in the tint where the series draws no lines: a band through one place would be
 * nothing at all. A [dense] one, which was thinned, goes straight from one place to the next.
 */
private fun DrawScope.drawBand(
    stretch: List<Pair<Offset, Offset>>,
    series: RangeSeries<*>,
    drawing: BandDrawing,
    dense: Boolean
) {
    val color = drawing.color
    val width = drawing.width
    val tint = color.copy(alpha = series.fillAlpha)
    if (stretch.size > 1) {
        val reached = stretch.map { it.first }
        val started = stretch.map { it.second }
        val curve = if (dense) ChartCurve.Linear else series.curve
        val band = roomOfDense(reached, started, width).takeIf { dense }
            ?: PathTracer().apply { traceBetween(reached, started, curve) }.path
        drawPath(band, tint)
        drawPattern(drawing.pattern, band, color.copy(alpha = HATCH))
        if (series.lines) {
            listOf(reached, started).forEach { drawTraced(it, curve, color, width, drawing.dash, dense) }
        }
    } else {
        val (reached, started) = stretch.single()
        if (series.lines) {
            drawLine(color, started, reached, width, StrokeCap.Round, dashed(drawing.dash, width))
        } else {
            drawLine(tint, started, reached, width, StrokeCap.Round)
        }
    }
}

/**
 * Where the two ends of a range stand at each place of the plot that is in sight: the value it reaches, and under or
 * over it the value it starts from. Null at a place where it has none.
 */
internal fun PlotGeometry.endsOf(levels: RunLevels): List<Pair<Offset, Offset>?> = inSight.map { index ->
    point(index, levels.to[index])?.let { reached -> reached to Offset(reached.x, y(levels.from[index])) }
}

/**
 * The places of [stretch] that this decimation keeps on a plot [width] pixels wide: those it keeps of the line through
 * the values the band reaches, and those it keeps of the line through the values it starts from.
 */
internal fun ChartDecimation?.thinBand(
    stretch: List<Pair<Offset, Offset>>,
    width: Float
): List<Pair<Offset, Offset>> {
    if (!thins(stretch.size, width)) return stretch
    val places = stretch.indices.toList()
    val kept = thin(places, width) { stretch[it].first } + thin(places, width) { stretch[it].second }
    return kept.toHashSet().sorted().map(stretch::get)
}
