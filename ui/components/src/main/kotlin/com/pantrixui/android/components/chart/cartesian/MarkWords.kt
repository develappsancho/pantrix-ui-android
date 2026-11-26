package com.pantrixui.android.components.chart.cartesian

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt

/**
 * A mark's words as they are written in a plot.
 *
 * @property text What they say.
 * @property room The box they are written in.
 */
@Immutable
internal class MarkWords(
    val text: String,
    val room: Rect
)

/**
 * The words of [marks] as they are written in this plot, in the marks' order: each at the first of its places where
 * no words written before them stand, and at the first of them where they would stand on others at every one.
 * [measure] is how much room a piece of writing takes.
 */
internal fun PlotGeometry.wordsOf(
    marks: List<LaidMark>,
    measure: (String) -> IntSize
): List<MarkWords> {
    val written = ArrayList<MarkWords>()
    marks.forEach { laid ->
        laid.mark.label?.let { label ->
            val size = measure(label)
            val boxes = wordPlaces(laid, size).map { Rect(it, Size(size.width.toFloat(), size.height.toFloat())) }
            val free = boxes.firstOrNull { box -> written.none { it.room.overlaps(box) } }
            written += MarkWords(label, free ?: boxes.first())
        }
    }
    return written
}

/**
 * The places the words of [laid], which take [words] of room, may begin at in this plot, the one they are written
 * at by themselves first. Along the mark they stand where its label's position says.
 *
 * A line across the plot has them over it, and under it where it is too near the plot's top; the other of the two
 * is their second place. A line up the plot has them beside it: after it, as lines go, or before it where they
 * have no room after, and the other side second. A second place is one only where the words are inside the plot
 * there. A band has them inside it, at its top.
 */
internal fun PlotGeometry.wordPlaces(
    laid: LaidMark,
    words: IntSize
): List<Offset> {
    val pad = metrics.labelGap / 2f
    val room = laid.room
    val along = laid.mark.labelPosition
    val places = when {
        laid.mark !is ChartReferenceLine -> {
            listOf(Offset(alongWidth(room, words.width, pad, along), room.top + pad))
        }

        laid.across -> {
            val x = alongWidth(plot, words.width, pad, along)
            val over = Offset(x, room.top - pad - words.height)
            val under = Offset(x, room.top + pad)
            if (over.y < plot.top) listOf(under, over) else listOf(over, under)
        }

        else -> {
            val y = when (along) {
                ChartMarkLabelPosition.Start -> plot.bottom - pad - words.height
                ChartMarkLabelPosition.Center -> plot.center.y - words.height / 2f
                ChartMarkLabelPosition.End -> plot.top + pad
            }
            besideLineUp(room.left, words.width, pad).map { Offset(it, y) }
        }
    }
    val whole = places.map { Offset(it.x.roundToInt().toFloat(), it.y.roundToInt().toFloat()) }
    // The first is where the words go by themselves. The second is a place only where it is inside the plot.
    return whole.take(1) + whole.drop(1).filter { at ->
        Rect(at, Size(words.width.toFloat(), words.height.toFloat())).isWithin(plot)
    }
}

/**
 * Where words [wide] begin along the width of [room], [pad] inside its sides, at the [position] given: at the side
 * lines start at, half-way, or at the side they end at.
 */
private fun PlotGeometry.alongWidth(
    room: Rect,
    wide: Int,
    pad: Float,
    position: ChartMarkLabelPosition
): Float {
    val start = if (rtl) room.right - pad - wide else room.left + pad
    val end = if (rtl) room.left + pad else room.right - pad - wide
    return when (position) {
        ChartMarkLabelPosition.Start -> start
        ChartMarkLabelPosition.Center -> room.center.x - wide / 2f
        ChartMarkLabelPosition.End -> end
    }
}

/**
 * Where words [wide] begin beside a line up the plot at [line]: after it, as lines go, and before it, the side
 * they have room at first.
 */
private fun PlotGeometry.besideLineUp(
    line: Float,
    wide: Int,
    pad: Float
): List<Float> {
    val after = if (rtl) line - pad - wide else line + pad
    val before = if (rtl) line + pad else line - pad - wide
    val hasRoom = after >= plot.left && after + wide <= plot.right
    return if (hasRoom) listOf(after, before) else listOf(before, after)
}
