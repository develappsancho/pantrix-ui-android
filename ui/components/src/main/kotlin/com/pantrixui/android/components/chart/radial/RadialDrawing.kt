package com.pantrixui.android.components.chart.radial

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartWriting
import com.pantrixui.android.components.chart.common.drawOnPlate
import com.pantrixui.android.components.chart.common.pointAbout
import com.pantrixui.android.components.chart.export.drawWords
import kotlin.math.roundToInt

/**
 * Which of a round plot's lines are drawn.
 *
 * @property rings A ring at each marked value.
 * @property spokes A line from the plot's middle to its rim between one place and the next: the spokes the places
 *   stand on, or the sides of their sectors.
 * @property round Whether a ring is a circle, and not straight from one spoke to the next.
 */
@Immutable
internal data class RadialLines(
    val rings: Boolean,
    val spokes: Boolean,
    val round: Boolean
)

/**
 * The rings, the spokes and what is written about a round plot: its places' names. The marked values are written
 * over the series, by [drawRadialValues].
 */
internal fun DrawScope.drawRadialFrame(
    geometry: RadialGeometry,
    lines: RadialLines,
    look: ChartLook,
    writing: ChartWriting
) {
    val width = look.style.gridWidth.toPx()
    if (width > 0f) {
        // Every marked value has its ring but one at the plot's very middle, which is a point. With a hole the
        // least of the axis has its ring at the hole's edge: what the bars start from.
        val rings = geometry.scale.marks.map(geometry::far).filter { lines.rings && it > 0f }
        rings.forEach { far -> drawRing(geometry, far, lines.round, look, width) }
        val spokes = if (lines.spokes) geometry.count else 0
        repeat(spokes) { index ->
            val turn = geometry.step * index
            drawLine(
                color = look.paint.grid,
                start = pointAbout(geometry.center, geometry.inner, turn),
                end = pointAbout(geometry.center, geometry.outer, turn),
                strokeWidth = width
            )
        }
    }
    geometry.placeLabels.forEach { words ->
        drawWords(writing.layout(words.text), look.paint.label, Offset(words.x.roundToInt().toFloat(), words.y))
    }
}

/** One ring, [far] from the plot's middle: a circle, or straight from one spoke to the next. */
private fun DrawScope.drawRing(
    geometry: RadialGeometry,
    far: Float,
    round: Boolean,
    look: ChartLook,
    width: Float
) {
    if (round || geometry.count < FEWEST_CORNERS) {
        drawCircle(look.paint.grid, far, geometry.center, style = Stroke(width))
    } else {
        val web = Path().apply {
            repeat(geometry.count) { index ->
                val corner = pointAbout(geometry.center, far, geometry.step * index)
                if (index == 0) moveTo(corner.x, corner.y) else lineTo(corner.x, corner.y)
            }
            close()
        }
        drawPath(web, look.paint.grid, style = Stroke(width))
    }
}

/**
 * Over the series: the marked values, each at its ring, beside the first spoke or, where the plot's places have
 * sectors, on the line between the last sector and the first. Each is written on a plate of the tooltip's fill, so
 * that it reads on a bar of any colour and with a web's line under it.
 */
internal fun DrawScope.drawRadialValues(
    geometry: RadialGeometry,
    look: ChartLook,
    writing: ChartWriting
) {
    geometry.valueLabels.forEach { words ->
        val at = Offset(words.x.roundToInt().toFloat(), words.y.roundToInt().toFloat())
        drawOnPlate(writing.layout(words.text), at, look.paint.label, look.paint.tooltipContainer)
    }
}

/** The fewest places a web has corners for: with two, a ring from one to the other would be a line. */
internal const val FEWEST_CORNERS = 3
