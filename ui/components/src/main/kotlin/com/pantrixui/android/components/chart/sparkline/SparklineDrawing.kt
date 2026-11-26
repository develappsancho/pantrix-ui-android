package com.pantrixui.android.components.chart.sparkline

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.pantrixui.android.components.chart.cartesian.PathTracer
import com.pantrixui.android.components.chart.cartesian.crisp
import com.pantrixui.android.components.chart.cartesian.trace
import com.pantrixui.android.components.chart.cartesian.traceArea
import com.pantrixui.android.components.chart.common.ChartCurve
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.bandRect
import com.pantrixui.android.components.chart.export.dashed
import kotlin.math.abs

/**
 * The values a sparkline's height goes from and to: [min] and [max] where they are given, and else the least and
 * the most of [values] and of the [reference] line, with nought among them where [fromNought], as bars stand from
 * it. Null where none of the values is known: such a sparkline draws nothing. Ends and a reference that are no
 * numbers are refused, and so are ends that go down.
 */
internal fun sparkEnds(
    values: List<Double?>,
    min: Double? = null,
    max: Double? = null,
    reference: Double? = null,
    fromNought: Boolean = false
): ClosedFloatingPointRange<Double>? {
    require(listOfNotNull(min, max, reference).all(Double::isFinite)) {
        "A sparkline's ends and its reference line are numbers: $min to $max, $reference"
    }
    require(min == null || max == null || min < max) { "A sparkline goes from its least up to its most: $min to $max" }
    val known = values.filterNotNull()
    if (known.isEmpty()) return null
    val all = known + listOfNotNull(reference, 0.0.takeIf { fromNought })
    val low = min ?: all.min()
    val high = max ?: all.max()
    return when {
        high > low || (min == null && max == null) -> low..high

        // One end given, and every value at it or past it: they stand at that edge of the box or out of it, so the
        // other end is anywhere past the one given.
        max == null -> low..(low + 1.0)

        else -> (high - 1.0)..high
    }
}

/**
 * How far down a box of [size] the value [value] stands, [inset] in from its top and its foot: the least of [ends]
 * at the foot and the most at the top, and halfway up where the two are one. A value past them stands past the
 * box's edges.
 */
internal fun levelOf(
    value: Double,
    ends: ClosedFloatingPointRange<Double>,
    size: Size,
    inset: Float
): Float {
    val tall = (size.height - inset * 2f).coerceAtLeast(0f)
    val span = ends.endInclusive - ends.start
    val up = if (span > 0.0) ((value - ends.start) / span).toFloat() else HALF
    return inset + tall * (1f - up)
}

/**
 * Where the values of a sparkline stand in a box of [size], from where lines start to where they end, [inset] in
 * from the box's edges so that a line's width is not cut: between [ends], as [levelOf] puts them, the least and the
 * most of the values where nothing else is said. A value that is none has no place.
 */
internal fun sparkPoints(
    values: List<Double?>,
    size: Size,
    inset: Float,
    rtl: Boolean,
    ends: ClosedFloatingPointRange<Double>? = sparkEnds(values)
): List<Offset?> {
    if (ends == null) return values.map { null }
    val wide = (size.width - inset * 2f).coerceAtLeast(0f)
    return values.mapIndexed { index, value ->
        value?.let {
            val along = if (values.size > 1) index.toFloat() / (values.size - 1) else HALF
            val x = inset + wide * along
            Offset(if (rtl) size.width - x else x, levelOf(it, ends, size, inset))
        }
    }
}

/** The runs of [points] that follow one another with no gap between them: a line is drawn through each. */
internal fun runsOf(points: List<Offset?>): List<List<Offset>> {
    val runs = mutableListOf<MutableList<Offset>>()
    var open: MutableList<Offset>? = null
    points.forEach { point ->
        if (point == null) {
            open = null
        } else {
            val run = open ?: mutableListOf<Offset>().also { runs += it }
            run += point
            open = run
        }
    }
    return runs
}

/**
 * A line through each run of [points], [width] thick, in [color], from point to point as [curve] says; with
 * [filled] what is under it is filled down to the box's foot in a faint share of the colour. A value with none
 * before it and none after it is a dot.
 */
internal fun DrawScope.drawSparkLine(
    points: List<Offset?>,
    width: Float,
    color: Color,
    filled: Boolean,
    curve: ChartCurve = ChartCurve.Linear
) {
    val (dots, runs) = runsOf(points).partition { it.size == 1 }
    dots.forEach { drawCircle(color, radius = width, center = it.single()) }
    runs.forEach { run ->
        if (filled) {
            val under = PathTracer().apply { traceArea(run, curve, size.height) }.path
            drawPath(under, color.copy(alpha = color.alpha * FAINT))
        }
        val line = PathTracer().apply { trace(run, curve) }.path
        drawPath(line, color, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/**
 * A bar for each of [values] in its share of the box's width, a [gap] from the next: up from nought to a value over
 * nought and down from it to one under, the box's foot at the least of [ends] and its top at the most, and no bar
 * past them. Where [markLast], the bar of the last value is drawn in [color] and the rest in a quieter share of it.
 */
internal fun DrawScope.drawSparkBars(
    values: List<Double?>,
    ends: ClosedFloatingPointRange<Double>,
    gap: Float,
    color: Color,
    rtl: Boolean,
    markLast: Boolean
) {
    // No values, or none but noughts: no bar has a height.
    if (ends.endInclusive <= ends.start) return
    val nought = barLevel(0.0, ends)
    val last = values.indexOfLast { it != null }
    values.forEachIndexed { index, value ->
        if (value != null) {
            val to = barLevel(value, ends)
            val band = bandRect(index, values.size, size, gap, rtl)
            val ink = if (markLast && index != last) color.copy(alpha = color.alpha * QUIET) else color
            drawRect(ink, Offset(band.left, minOf(nought, to)), Size(band.width, abs(nought - to)))
        }
    }
}

/** How far down the box a bar's end at [value] is, between [ends]: in the box, at its edge for a value past them. */
private fun DrawScope.barLevel(
    value: Double,
    ends: ClosedFloatingPointRange<Double>
): Float = levelOf(value, ends, size, inset = 0f).coerceIn(0f, size.height)

/**
 * The reference line of a sparkline across its box at [y], [width] wide, dashed, in [color]: none where [width] is
 * nought.
 */
internal fun DrawScope.drawSparkReference(
    y: Float,
    width: Float,
    color: Color
) {
    if (width <= 0f) return
    val at = crisp(y, width)
    drawLine(color, Offset(0f, at), Offset(size.width, at), width, StrokeCap.Round, dashed(ChartDash.Dashed, width))
}

private const val HALF = 0.5f

/** How much of its colour the fill under a line is drawn in. */
private const val FAINT = 0.2f

/** How much of its colour a bar is drawn in beside the bar of the last value, where that is marked. */
private const val QUIET = 0.5f
