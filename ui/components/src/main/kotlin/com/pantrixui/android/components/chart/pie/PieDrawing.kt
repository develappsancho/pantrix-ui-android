package com.pantrixui.android.components.chart.pie

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pantrixui.android.components.chart.common.Texture
import com.pantrixui.android.components.chart.common.drawPattern
import com.pantrixui.android.components.chart.common.ringSlice

/**
 * The slices of a pie, each in the colour [colorOf] gives its place among the pie's slices and cut with the [texture]
 * it has there. The slice at [pointed] stands out past the rim by what the pie keeps room for.
 *
 * [shown] is how much of the pie has come in, nought to one: it opens from where its slices begin like a fan, every
 * slice by the same share.
 */
internal fun DrawScope.drawPie(
    geometry: PieGeometry,
    arcs: List<PieArc>,
    pointed: Int,
    shown: Float,
    texture: Texture,
    colorOf: (Int) -> Color
) {
    val origin = geometry.turn.start
    arcs.forEach { arc ->
        val outer = geometry.outer + if (arc.index == pointed) geometry.reach else 0f
        // While the pie comes in every slice begins and ends at the same share of its turn: it opens like a fan.
        val start = origin + (arc.start - origin) * shown
        val slice = ringSlice(geometry.center, geometry.inner, outer, start, arc.sweep * shown, geometry.gap)
        drawPath(slice, colorOf(arc.index))
        drawPattern(texture.of(arc.index), slice, texture.ink)
    }
}

/**
 * A pie with nothing in it: a faint ring where its slices would lie, as much of a turn as they would take, so that
 * the chart is not a blank.
 */
internal fun DrawScope.drawEmptyPie(
    geometry: PieGeometry,
    color: Color
) {
    val turn = geometry.turn
    drawPath(ringSlice(geometry.center, geometry.inner, geometry.outer, turn.start, turn.sweep, 0f), color)
}
