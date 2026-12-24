package com.pantrixui.android.components.chart.cartesian

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.Texture

/**
 * A waterfall: the lines that lead from the end of each bar to where the next begins, where the series has them,
 * and over them its bars, a step in the colour of the way it goes and a total in the series' own; where the chart
 * draws patterns, a step that takes away cut with a texture.
 */
internal fun DrawScope.drawWaterfallSeries(
    geometry: PlotGeometry,
    series: WaterfallSeries<*>,
    levels: RunLevels,
    slots: BarSlots,
    look: ChartLook
) {
    val slot = slots.of(series.key) ?: return
    val width = look.style.gridWidth.toPx()
    if (series.connectors && width > 0f) {
        geometry.connectorsOf(levels, slot, slots.count).forEach { (from, to) ->
            val level = crisp(from.y, width)
            drawLine(look.paint.axis, Offset(from.x, level), Offset(to.x, level), width)
        }
    }
    val falling = fallingPattern(look)
    val texture = Texture(look.paint.ground) { index -> if (levels.falls(index)) falling else ChartPattern.None }
    drawBarSeries(geometry, levels, slots, texture = texture, alike = false) { look.paint.at(levels, it) }
}

/**
 * The lines between the bars of a waterfall: each from the side of a bar that faces the next bar to the side of
 * that bar which faces it, at the level the first has reached, which is where a step after it starts and what a
 * total after it comes to.
 *
 * Only a bar that is drawn has a line to it or from it: a step of nothing is passed over. No line leads to a total
 * that names its own value, since the count does not go on to it; one leads on from it.
 *
 * They are the lines that are in sight, those that come from a bar before what is in view or lead to one after it among
 * them. Bars that stand in one column of pixels have none between them: there is nothing to go over.
 */
internal fun PlotGeometry.connectorsOf(
    levels: RunLevels,
    slot: Int,
    slots: Int
): List<Pair<Offset, Offset>> {
    val drawnAt = { index: Int -> levels.to.getOrNull(index)?.takeIf { it != levels.from[index] }?.let { index to it } }
    val sight = inSight
    val before = (sight.first - 1 downTo 0).firstNotNullOfOrNull(drawnAt)
    val after = (sight.last + 1..xs.lastIndex).firstNotNullOfOrNull(drawnAt)
    val drawn = listOfNotNull(before) + sight.mapNotNull(drawnAt) + listOfNotNull(after)
    return drawn.zipWithNext()
        .filter { (_, next) -> levels.run.tallies?.getOrNull(next.first) != Tally.Reset }
        .map { (one, next) ->
            val first = bar(one.first, slot, slots, levels.from[one.first], one.second)
            val second = bar(next.first, slot, slots, levels.from[next.first], next.second)
            val level = yWithin(one.second)
            Offset(if (rtl) first.left else first.right, level) to Offset(if (rtl) second.right else second.left, level)
        }
        .filter { (from, to) -> if (rtl) from.x > to.x else from.x < to.x }
}
