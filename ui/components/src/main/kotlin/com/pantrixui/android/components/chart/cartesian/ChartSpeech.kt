package com.pantrixui.android.components.chart.cartesian

import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.foundation.l10n.PantrixStrings

/**
 * What a mark is to a screen reader: its [label], and [at], what it stands at or the two it goes between, each as it
 * is written. Its label alone where it stands at nothing that can be written.
 */
internal fun PantrixStrings.saidOfMark(
    label: String,
    at: List<String>
): String = when (at.size) {
    0 -> label
    1 -> named(label, at.single())
    else -> named(label, valueRange(at.first(), at.last()))
}

/**
 * The part of the places that [geometry]'s plot has in view, from the first of them to the last as they are said. Null
 * for a chart that shows all of them, and for one that has none in view.
 */
internal fun ChartParts.seenIn(geometry: PlotGeometry?): String? {
    val seen = geometry?.takeIf { it.windowed }?.seen?.takeIf { !it.isEmpty() } ?: return null
    return reading.strings.range(reading.places[seen.first], reading.places[seen.last])
}

/** What a chart that is looked at closer says of itself after its description: that [part] of it is in view. */
internal fun PantrixStrings.inView(part: String): String = named(rangeInView, part)

/**
 * What the place [selection] points at is said as when the keys go to it: as its own box says it, where the place's
 * series are pointed at together, [shared], and otherwise with the one series that is pointed at, by name. Null for a
 * place the chart does not have.
 */
internal fun ChartParts.saidAt(
    selection: ChartSelection,
    shared: Boolean
): String? {
    val index = model.indexOf(selection.x)
    val label = reading.places.getOrNull(index) ?: return null
    val series = selection.series.takeUnless { shared }
    val rows = rowsAt(index, series)
    val alone = rows.singleOrNull().takeIf { series != null }
    return if (alone == null) {
        reading.strings.spoken(label, rows)
    } else {
        reading.strings.named(label, "${alone.name} ${alone.text}")
    }
}

/** What a place is to a screen reader: its name, and each value there with the name of its series. */
internal fun PantrixStrings.spoken(
    label: String,
    points: List<ChartPoint>
): String = when (points.size) {
    0 -> label
    1 -> named(label, points.single().text)
    else -> named(label, points.joinToString(listSeparator) { "${it.name} ${it.text}" })
}
