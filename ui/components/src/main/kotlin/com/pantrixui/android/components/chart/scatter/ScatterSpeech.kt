package com.pantrixui.android.components.chart.scatter

import com.pantrixui.android.components.chart.cartesian.ChartMark
import com.pantrixui.android.components.chart.cartesian.ChartReferenceBand
import com.pantrixui.android.components.chart.cartesian.ChartReferenceLine
import com.pantrixui.android.components.chart.cartesian.saidOfMark
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.WHOLE

/**
 * What a screen reader is told the chart is: its [description], and after it each mark that has a label, with the
 * value it stands at, or the two it goes between.
 */
internal fun ScatterParts.told(description: String): String = (listOf(description) + marks.mapNotNull(::said))
    .joinToString(reading.strings.sentenceSeparator)

/**
 * The parts of the chart's values that are in view in [geometry], each by what its axis is called, from its least to
 * its most as the axis writes them: those of the two that [state] shows a part of. Null where all of both are in view.
 */
internal fun ScatterParts.seenIn(
    geometry: ScatterGeometry?,
    state: ChartState
): String? {
    if (geometry == null || !state.zoomed) return null
    val strings = reading.strings
    val across = geometry.across
    val up = geometry.frame.scale
    val along = strings.range(reading.markX(across, across.least), reading.markX(across, across.most))
    val high = strings.range(reading.markY(up, up.least), reading.markY(up, up.most))
    return listOfNotNull(
        "${reading.xName} $along".takeIf { state.window != WHOLE },
        "${reading.yName} $high".takeIf { state.valueWindow != WHOLE }
    ).joinToString(strings.listSeparator)
}

/** What [mark] is to a screen reader: its label and where it stands. Null for a mark with no label. */
private fun ScatterParts.said(mark: ChartMark): String? = mark.label?.let { label ->
    val along = when (mark) {
        is ChartReferenceLine -> listOf(mark.x)
        is ChartReferenceBand -> listOf(mark.x1, mark.x2)
    }
    val at = mark.levels.map(reading::y) + along.mapNotNull { (it as? Number)?.toDouble() }.map(reading::x)
    reading.strings.saidOfMark(label, at)
}
