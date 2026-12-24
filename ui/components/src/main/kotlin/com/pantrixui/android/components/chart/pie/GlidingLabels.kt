package com.pantrixui.android.components.chart.pie

import androidx.compose.runtime.Stable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp

/**
 * Where the words outside a pie stand while its values change: each goes from where it was to where it will be, as the
 * slices do, and does not jump there. Words that were not there stand in their place at once.
 *
 * It keeps where it last had them, so that a change that comes while they are on their way takes them from there.
 */
@Stable
internal class GlidingLabels {
    private var from: Map<Int, Offset> = emptyMap()
    private var to: Map<Int, Offset> = emptyMap()
    private var last: Map<Int, Offset> = emptyMap()

    /**
     * Where the words of each of [labels] start at this moment, by its slice: [share] of the way there, nought to one.
     * Null for a change the pie has not set out on yet: they are where they were.
     */
    fun at(
        labels: List<OutsideLabel>,
        share: Float?
    ): Map<Int, Offset> {
        val next = labels.associate { it.index to it.box.topLeft }
        if (next != to) {
            from = last
            to = next
        }
        last = next.mapValues { (index, place) -> from[index]?.let { lerp(it, place, share ?: 0f) } ?: place }
        return last
    }
}
