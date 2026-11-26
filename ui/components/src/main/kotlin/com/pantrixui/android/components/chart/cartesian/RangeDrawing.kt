package com.pantrixui.android.components.chart.cartesian

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.pantrixui.android.components.chart.common.ChartDash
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
 * marks as the series says.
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
        stretchesOf(geometry.endsOf(levels), connect = false).forEach { stretch ->
            drawBand(stretch, series, drawing)
            drawBandMarks(stretch, run.markerIn(look), color, look.style.markerSize.toPx())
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
 * nothing at all.
 */
private fun DrawScope.drawBand(
    stretch: List<Pair<Offset, Offset>>,
    series: RangeSeries<*>,
    drawing: BandDrawing
) {
    val color = drawing.color
    val width = drawing.width
    val tint = color.copy(alpha = series.fillAlpha)
    if (stretch.size > 1) {
        val reached = stretch.map { it.first }
        val started = stretch.map { it.second }
        val band = PathTracer().apply { traceBetween(reached, started, series.curve) }.path
        drawPath(band, tint)
        drawPattern(drawing.pattern, band, color.copy(alpha = HATCH))
        if (series.lines) {
            val effect = dashed(drawing.dash, width)
            val stroke = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = effect)
            listOf(reached, started).forEach { edge ->
                drawPath(PathTracer().apply { trace(edge, series.curve) }.path, color, style = stroke)
            }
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
 * Where the two ends of a range stand at each place of the plot: the value it reaches, and under or over it the
 * value it starts from. Null at a place where it has none.
 */
internal fun PlotGeometry.endsOf(levels: RunLevels): List<Pair<Offset, Offset>?> = levels.to.mapIndexed { index, to ->
    point(index, to)?.let { reached -> reached to Offset(reached.x, y(levels.from[index])) }
}
