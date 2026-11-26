package com.pantrixui.android.components.chart.cartesian

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartWriting

/**
 * What the labels of a chart's values keep off.
 *
 * @property written What is written in the chart already: where no label is written.
 * @property lines The lines drawn through the plot to read the values by. A label is written on one all the same,
 *   on a plate of what it stands on, which covers most of the line there.
 */
internal class LabelsKeepOff(
    val written: List<Rect>,
    val lines: List<Rect>
)

/**
 * What the labels of a chart's values keep off: what is written in it before them, the names of its places, the
 * values beside its axes and the words of the [marks], and the lines among the marks, each as wide as it is drawn.
 */
internal fun DrawScope.keptOff(
    geometry: PlotGeometry,
    marks: List<LaidMark>,
    look: ChartLook,
    writing: ChartWriting
): LabelsKeepOff {
    val along = geometry.placeLabels + geometry.valueLabels + geometry.secondLabels
    val ofMarks = geometry.wordsOf(marks) { geometry.across(writing.size(it)) }.map { it.room }
    val lines = linesOf(marks, look.style.markLineWidth.toPx())
    // What is written beside the axes stands where it is on the screen: in a turned plot's frame, turned with it.
    return LabelsKeepOff(along.map { geometry.fromScreen(it.room(writing.size(it.text))) } + ofMarks, lines)
}

/** What the lines among [marks] cover, drawn [width] wide: none where they are drawn no width at all. */
internal fun linesOf(
    marks: List<LaidMark>,
    width: Float
): List<Rect> {
    val half = width / 2f
    return marks.filter { it.mark is ChartReferenceLine && half > 0f }.map { laid ->
        val room = laid.room
        if (laid.across) room.copy(top = room.top - half, bottom = room.top + half) else room.inflate(half)
    }
}
