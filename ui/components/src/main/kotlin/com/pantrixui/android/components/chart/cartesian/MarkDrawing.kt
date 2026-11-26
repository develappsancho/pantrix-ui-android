package com.pantrixui.android.components.chart.cartesian

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.takeOrElse
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartWriting
import com.pantrixui.android.components.chart.common.drawOnPlate
import com.pantrixui.android.components.chart.export.dashed

/**
 * The marks among [marks] that are drawn [inFront] of the series, or behind them: each band in a tint of its
 * colour, as much of it as the style says, and each line as wide as the style's `markLineWidth`, and none where that
 * is nought. Bands first: a line is drawn over a band.
 */
internal fun DrawScope.drawMarks(
    marks: List<LaidMark>,
    look: ChartLook,
    inFront: Boolean
) {
    val drawn = marks.filter { it.mark.inFront == inFront }
    drawn.filter { it.mark is ChartReferenceBand }.forEach { laid ->
        val color = laid.mark.color.takeOrElse { look.paint.label }
        drawRect(color.copy(alpha = color.alpha * look.style.markBandAlpha), laid.room.topLeft, laid.room.size)
    }
    val width = look.style.markLineWidth.toPx()
    drawn.forEach { laid ->
        val mark = laid.mark
        if (mark is ChartReferenceLine && width > 0f) {
            val room = laid.room
            val from = when {
                laid.across -> Offset(room.left, crisp(room.top, width))
                else -> Offset(crisp(room.left, width), room.top)
            }
            val to = if (laid.across) Offset(room.right, from.y) else Offset(from.x, room.bottom)
            // Dashes and dots are measured for a line with round ends; a whole line ends where the plot does.
            val cap = if (mark.dash == ChartDash.Solid) StrokeCap.Butt else StrokeCap.Round
            drawLine(mark.color.takeOrElse { look.paint.label }, from, to, width, cap, dashed(mark.dash, width))
        }
    }
}

/**
 * Over the series: what is written at each of [marks], in the colour the axes are written in, on a plate of the
 * tooltip's colour, and clear of the words of the marks before it.
 */
internal fun DrawScope.drawMarkWords(
    geometry: PlotGeometry,
    marks: List<LaidMark>,
    look: ChartLook,
    writing: ChartWriting
) {
    geometry.wordsOf(marks) { geometry.across(writing.size(it)) }.forEach { words ->
        upright(geometry, words.room) { at ->
            drawOnPlate(writing.layout(words.text), at, look.paint.label, look.paint.tooltipContainer)
        }
    }
}
