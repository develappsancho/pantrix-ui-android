package com.pantrixui.android.components.chart.common

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size

/**
 * Where the band [index] of [count] stands in a row of [size], for what sets its values side by side with no axis
 * under them: a tracker's blocks, a sparkline's bars. A band has an even share of the row's width, counted from
 * where lines start, which with [rtl] is the right. Half of [gap] is taken in from each side of it, and the gap is
 * no more than a quarter of that share, so that a row of very many keeps most of each. It is as tall as the row.
 */
internal fun bandRect(
    index: Int,
    count: Int,
    size: Size,
    gap: Float,
    rtl: Boolean
): Rect {
    val band = size.width / count
    val between = minOf(gap, band / WIDEST_GAP)
    val left = band * index + between / 2f
    val x = if (rtl) size.width - left - (band - between) else left
    return Rect(Offset(x, 0f), Size(band - between, size.height))
}

/** The gap between two bands is no more than their share of the width over this. */
private const val WIDEST_GAP = 4f
