package com.pantrixui.android.components.chart.polar

import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pantrixui.android.components.chart.cartesian.patternIn
import com.pantrixui.android.components.chart.common.drawPattern
import com.pantrixui.android.components.chart.common.flatSlice
import com.pantrixui.android.components.chart.common.ringSlice
import com.pantrixui.android.components.chart.radial.FEWEST_CORNERS
import com.pantrixui.android.components.chart.radial.RadialDrawn

/**
 * The series of a polar chart: for each a bar in each of its places' sectors, from the level it stands on out to
 * the level its value reaches, in as much of the series' colour as [fills] says by its key, cut with the series'
 * texture. The bars of a place share its sector, each a part of its sweep, a gap from the next; the series of a
 * stack share one bar. Behind them the sector of the place that is pointed at is shaded, or the part of it that the
 * one series pointed at has. Where the rings are not [round], a bar's two ends are straight, on the web's lines,
 * and so is the shade; a chart of fewer places than a web has corners for has round rings either way.
 */
internal fun DrawScope.drawPolar(
    drawn: RadialDrawn,
    fills: Map<String, Float>,
    round: Boolean
) {
    val geometry = drawn.geometry
    val slots = drawn.stand.slots
    if (slots.count == 0) return
    val part = geometry.step / slots.count
    val flat = !round && geometry.count >= FEWEST_CORNERS

    // A slice of the sector of [index], [sweep] degrees on from [start]: round, or straight at its two ends.
    fun slice(
        index: Int,
        near: Float,
        far: Float,
        start: Float,
        sweep: Float,
        gap: Float
    ): Path = if (flat) {
        flatSlice(geometry.center, near, far, start, sweep, gap, geometry.step * index..geometry.step * (index + 1))
    } else {
        ringSlice(geometry.center, near, far, start, sweep, gap)
    }

    drawn.pointed?.takeIf { it.crosshair }?.let { pointed ->
        val own = pointed.series?.let(slots::of)
        val start = geometry.step * pointed.index + part * (own ?: 0)
        val shade = drawn.look.paint.crosshair.copy(alpha = drawn.look.paint.crosshair.alpha * SHADE)
        val sweep = if (own == null) geometry.step else part
        drawPath(slice(pointed.index, geometry.inner, geometry.outer, start, sweep, gap = 0f), shade)
    }
    val gap = drawn.look.style.sliceGap.toPx()
    drawn.stand.levels.forEachIndexed { place, levels ->
        val key = levels.run.series.key
        val slot = slots.of(key)
        val pattern = levels.run.patternIn(drawn.look)
        val color = drawn.runs[place].color.let { it.copy(alpha = it.alpha * fills.getValue(key)) }
        if (slot != null) {
            levels.to.forEachIndexed { index, to ->
                val from = levels.from[index]
                if (to != null && to != from) {
                    val near = drawn.far(minOf(from, to))
                    val far = drawn.far(maxOf(from, to))
                    val bar = slice(index, near, far, geometry.step * index + part * slot, part, gap)
                    drawPath(bar, color)
                    drawPattern(pattern, bar, drawn.look.paint.ground)
                }
            }
        }
    }
}

/** How much of the crosshair's colour the shade over the sector of the place that is pointed at has. */
private const val SHADE = 0.16f
