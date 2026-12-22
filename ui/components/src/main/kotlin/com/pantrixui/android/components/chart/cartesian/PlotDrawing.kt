package com.pantrixui.android.components.chart.cartesian

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import com.pantrixui.android.components.chart.common.ChartCurve
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartWriting
import com.pantrixui.android.components.chart.common.Texture
import com.pantrixui.android.components.chart.export.drawWords
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * Which of a plot's lines are drawn.
 *
 * @property valueGrid A line across the plot at each marked value.
 * @property placeGrid A line up the plot at each place.
 * @property placeLine The line along the plot's foot.
 * @property valueLine The line along the side the values are written at.
 * @property secondLine The line along the far side, where a second axis of values is written.
 * @property secondGrid A line across the plot at each value the second axis marks: where it has a grid and the
 *   first has none.
 */
@Immutable
internal data class PlotLines(
    val valueGrid: Boolean,
    val placeGrid: Boolean,
    val placeLine: Boolean,
    val valueLine: Boolean,
    val secondLine: Boolean = false,
    val secondGrid: Boolean = false
)

/**
 * The place that is pointed at, as the plot marks it.
 *
 * @property index The place, counted from nought.
 * @property series The key of the one series that is pointed at there, or null for every series.
 * @property crosshair Whether a line is drawn through the plot at the place.
 */
@Immutable
internal data class Pointed(
    val index: Int,
    val series: String?,
    val crosshair: Boolean
)

/**
 * A series as it is drawn: its run, the colour it is drawn in, and the values it has now, on their way or arrived.
 * A range has its lower values with them, as they are now, and a run of candles its openings and the ends of its
 * wicks.
 */
internal class DrawnRun(
    val run: SeriesRun,
    val color: Color,
    val values: List<Double?>,
    val bases: List<Double?>? = null,
    val highs: List<Double?>? = null,
    val lows: List<Double?>? = null
)

/** The grid, the lines along the axes and what is written beside them. */
internal fun DrawScope.drawFrame(
    geometry: PlotGeometry,
    lines: PlotLines,
    look: ChartLook,
    writing: ChartWriting
) {
    val width = look.style.gridWidth.toPx()
    if (width > 0f) drawFrameLines(geometry, lines, look, width)
    drawFrameWords(geometry, look, writing)
}

/** What is written beside the axes: the places, the marked values and the titles, where they stand on the screen. */
internal fun DrawScope.drawFrameWords(
    geometry: PlotGeometry,
    look: ChartLook,
    writing: ChartWriting
) {
    val paint = look.paint
    val along = geometry.valueLabels + geometry.secondLabels + geometry.placeLabels + listOfNotNull(geometry.placeTitle)
    along.forEach { words ->
        val name = styledName(words.text)
        if (name != null) {
            drawName(words, name, paint.label, writing)
            return@forEach
        }
        val laid = writing.layout(words.text)
        if (words.turn == 0f) {
            drawWords(laid, paint.label, Offset(words.x.roundToInt().toFloat(), words.y))
        } else {
            // Turned about the middle of the end the words stand by: their end, or from the right their start.
            rotate(degrees = words.turn, pivot = Offset(words.x, words.y)) {
                drawWords(laid, paint.label, words.start(laid.size))
            }
        }
    }
    listOfNotNull(geometry.valueTitle, geometry.secondTitle).forEach { title ->
        // Turned a quarter to read up the side: about the middle of the box it has there.
        val laid = writing.layout(title.text)
        val middle = Offset(title.x + laid.size.height / 2f, title.y + laid.size.width / 2f)
        rotate(degrees = QUARTER_BACK, pivot = middle) {
            drawWords(laid, paint.label, Offset(middle.x - laid.size.width / 2f, middle.y - laid.size.height / 2f))
        }
    }
}

/**
 * The lines of the frame, each [width] wide: the grid, and over it the lines along the axes. The line of the values
 * stands at the side they are written at: in a turned plot, under it, which is the far end of its places.
 */
internal fun DrawScope.drawFrameLines(
    geometry: PlotGeometry,
    lines: PlotLines,
    look: ChartLook,
    width: Float
) {
    val plot = geometry.plot
    val stroke = FrameStroke(look.paint.grid, width, gridDash(look))
    if (lines.valueGrid) geometry.markLevels.forEach { lineAcross(plot, it, stroke) }
    if (lines.secondGrid) geometry.readBy(ChartYAxis.Second).markLevels.forEach { lineAcross(plot, it, stroke) }
    if (lines.placeGrid) geometry.placeMarks.forEach { lineUp(plot, it, stroke) }
    val axis = FrameStroke(look.paint.axis, width)
    if (lines.placeLine) lineAcross(plot, plot.bottom, axis)
    val far = geometry.rtl != (geometry.turn != null)
    if (lines.valueLine) lineUp(plot, if (far) plot.right else plot.left, axis)
    if (lines.secondLine) lineUp(plot, if (far) plot.left else plot.right, axis)
    // An axis with values on both sides of nought has a line at nought, where its bars and filled areas stand.
    ChartYAxis.entries.map(geometry::readBy).distinct()
        .filter { it.scale.least < 0.0 && it.scale.most > 0.0 }
        .forEach { lineAcross(plot, it.base, axis) }
}

/** The dash the grid is drawn in, where the chart's style gives one. */
private fun DrawScope.gridDash(look: ChartLook): PathEffect? {
    val dash = look.style.gridDash ?: return null
    return PathEffect.dashPathEffect(floatArrayOf(dash.dash.toPx(), dash.gap.toPx()))
}

/** What a line of the frame is drawn with: its colour, its width and its dash, if it has one. */
private class FrameStroke(
    val color: Color,
    val width: Float,
    val dash: PathEffect? = null
)

/** A line across [plot] at [level], on whole pixels. */
private fun DrawScope.lineAcross(
    plot: Rect,
    level: Float,
    stroke: FrameStroke
) {
    val y = crisp(level, stroke.width)
    drawLine(stroke.color, Offset(plot.left, y), Offset(plot.right, y), stroke.width, pathEffect = stroke.dash)
}

/** A line up [plot] at [place], on whole pixels. */
private fun DrawScope.lineUp(
    plot: Rect,
    place: Float,
    stroke: FrameStroke
) {
    val x = crisp(place, stroke.width)
    drawLine(stroke.color, Offset(x, plot.top), Offset(x, plot.bottom), stroke.width, pathEffect = stroke.dash)
}

/**
 * How the line is drawn that the series at [place] of [runs] stands on, where it is of a stack: that of the series
 * of its stack drawn before it, straight where that is no line. Null for a series that stands on nought.
 */
private fun floorOf(
    runs: List<DrawnRun>,
    place: Int
): ChartCurve? {
    val pile = runs[place].run.series.pile
    val under = runs.subList(0, place).lastOrNull { pile != null && it.run.series.pile == pile }
    return under?.let { (it.run.series as? LineSeries<*>)?.curve ?: ChartCurve.Linear }
}

/**
 * The series: for each, its bars, or the room under its line where that is filled, the line, and the marks on its
 * points; the band or the bars of a range; the steps of a waterfall; the candles.
 *
 * [shown] is how much of the plot is drawn, from where the places start: nought to one, as the chart comes in.
 */
internal fun DrawScope.drawSeries(
    geometry: PlotGeometry,
    runs: List<DrawnRun>,
    stand: Stand,
    look: ChartLook,
    shown: Float
) {
    asFarAsShown(geometry, look, shown) {
        // The bars behind the others first, and each series after those before it: what is later is on top.
        runs.indices.sortedBy { !runs[it].run.series.standsBehind }.forEach { place ->
            val drawn = runs[place]
            val levels = stand.levels[place]
            // Each series by the axis it is read by.
            val own = geometry.readBy(drawn.run.series.axis)
            when (val series = drawn.run.series) {
                is LineSeries<*> -> {
                    drawLineSeries(own, series, drawn.color, levels, look, floorOf(runs, place))
                }

                is BarSeries<*> -> {
                    val pattern = drawn.run.patternIn(look)
                    val texture = Texture(look.paint.ground) { pattern }
                    drawBarSeries(own, levels, stand.slots, texture = texture) { drawn.color }
                }

                is RangeSeries<*> -> {
                    drawRangeSeries(own, series, drawn.color, levels, stand.slots, look)
                }

                is WaterfallSeries<*> -> {
                    drawWaterfallSeries(own, series, levels, stand.slots, look)
                }

                is CandlestickSeries<*> -> {
                    drawCandleSeries(own, series, drawn, levels, stand.slots, look)
                }
            }
        }
    }
}

/**
 * Draws [content] in as much of the plot as has come in: [shown] of it, nought to one, from where the places start.
 * What is drawn on a point reaches past the plot, and is cut only by how much of the chart has come in: across the
 * places, it reaches as far as the chart's box.
 */
internal inline fun DrawScope.asFarAsShown(
    geometry: PlotGeometry,
    look: ChartLook,
    shown: Float,
    content: DrawScope.() -> Unit
) {
    if (shown <= 0f || geometry.xs.isEmpty()) return
    val plot = geometry.plot
    val reach = look.style.selectedMarkerSize.toPx()
    val across = (plot.width + reach * 2f) * shown
    val start = if (geometry.rtl) plot.right + reach - across else plot.left - reach
    val box = geometry.fromScreen(Rect(Offset.Zero, size))
    clipRect(left = start, top = box.top, right = start + across, bottom = box.bottom) { content() }
}

/**
 * Where a line [width] wide is drawn so that it covers whole pixels: on a pixel's middle where it is an odd number
 * of them wide, and between two pixels where it is an even number. A hairline drawn across two pixels is a grey
 * smear twice as wide.
 */
internal fun crisp(
    at: Float,
    width: Float
): Float = if (width.roundToInt() % 2 == 1) floor(at) + HALF_A_PIXEL else at.roundToInt().toFloat()

private const val HALF_A_PIXEL = 0.5f

/** A quarter turn against the clock: what is written along the side reads from the foot up. */
private const val QUARTER_BACK = -90f
