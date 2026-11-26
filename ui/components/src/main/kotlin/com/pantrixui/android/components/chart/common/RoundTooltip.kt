package com.pantrixui.android.components.chart.common

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt

/**
 * Where the tooltip of a round chart stands in the chart's box, which is [canvas] large, for a card of the size
 * [tooltip] that is about a place that reaches from the chart's middle out to its rim, a spoke, a sector or a slice,
 * whose heart is [by].
 *
 * Where the box has room for it beside the chart, it stands there, [past] from the chart's [center], which is past
 * the chart's rim and a gap, on the side of the chart the place is on and at its heart's height: it covers nothing
 * of the chart. A chart as wide as its box has no such room, and a card is far wider than it is tall: there the card
 * stands across the chart's middle from the place, a [gap] past the [hole] over the middle for a place under it,
 * and a gap past the hole under the middle for a place over it or level with it, as far along as the place's heart.
 * What is drawn for the place lies on its own side of the middle, the values on a spoke anywhere from the middle to
 * the rim, and the card covers none of it; nor what a ring holds in its hole. Either way it stays inside the box.
 *
 * A place is level with the middle to half a pixel: a spoke that goes straight to a side has its heart a hair over
 * the middle or under it, as the arithmetic of its turn leaves it.
 */
@Suppress("LongParameterList") // A card, the place it is about, the chart it stands by and the box it stays in.
internal fun roundTooltipAt(
    tooltip: IntSize,
    by: Offset,
    center: Offset,
    past: Float,
    gap: Int,
    canvas: IntSize,
    hole: Float = 0f
): IntOffset {
    val across = if (by.y > center.y + LEVEL) {
        center.y - hole - gap - tooltip.height
    } else {
        center.y + hole + gap
    }
    val over = Offset(by.x - tooltip.width / 2f, across)
    return (besideTheChart(tooltip, by, center, past, canvas) ?: over).within(tooltip, canvas)
}

/**
 * Where a card stands beside the chart: [past] from the chart's [center] on the side the point [by] is on, with
 * its middle at the point's height. A point on the upright through the chart's middle, to half a pixel, has its
 * card on the right. Null where the box has no room for it there.
 */
private fun besideTheChart(
    tooltip: IntSize,
    by: Offset,
    center: Offset,
    past: Float,
    canvas: IntSize
): Offset? {
    val beside = if (by.x >= center.x - LEVEL) center.x + past else center.x - past - tooltip.width
    return Offset(beside, by.y - tooltip.height / 2f).takeIf { beside >= 0f && beside <= canvas.width - tooltip.width }
}

/** This place for a card of the size [tooltip], moved no further than keeps the card inside a box of [canvas]. */
private fun Offset.within(
    tooltip: IntSize,
    canvas: IntSize
): IntOffset {
    val furthest = (canvas.width - tooltip.width).coerceAtLeast(0)
    val lowest = (canvas.height - tooltip.height).coerceAtLeast(0)
    return IntOffset(x.roundToInt().coerceIn(0, furthest), y.roundToInt().coerceIn(0, lowest))
}

/**
 * How far to a side of the chart's middle a point is at the least before it counts as on that side: under the
 * middle's height, or left of the upright through it. Less is what the arithmetic of a turn leaves.
 */
private const val LEVEL = 0.5f
