package com.pantrixui.android.components.chart.cartesian

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.drawMarker

/**
 * Behind the series: the band of the place that is pointed at, shaded, in a chart whose places have bands. A line
 * through the middle of a bar would mark no better and hide more.
 */
internal fun DrawScope.drawPointedBand(
    geometry: PlotGeometry,
    pointed: Pointed,
    look: ChartLook
) {
    if (!pointed.crosshair || !geometry.banded || pointed.index !in geometry.xs.indices) return
    val band = geometry.bandAt(pointed.index)
    drawRect(look.paint.crosshair.copy(alpha = BAND), band.topLeft, band.size)
}

/**
 * Over the series, the place that is pointed at: the line through it where its places are points, and on each of
 * its values that is pointed at a larger mark with a soft ring around it, at both ends of a band. A bar that is
 * pointed at by itself has the ring around it.
 */
internal fun DrawScope.drawPointed(
    geometry: PlotGeometry,
    runs: List<DrawnRun>,
    stand: Stand,
    pointed: Pointed,
    look: ChartLook
) {
    val x = geometry.xs.getOrNull(pointed.index) ?: return
    val width = look.style.gridWidth.toPx()
    if (pointed.crosshair && width > 0f && !geometry.banded) {
        val line = crisp(x, width)
        drawLine(look.paint.crosshair, Offset(line, geometry.plot.top), Offset(line, geometry.plot.bottom), width)
    }
    runs.forEachIndexed { place, drawn ->
        val its = pointed.series == null || drawn.run.series.key == pointed.series
        if (its) drawPointedValue(geometry, drawn, stand.levels[place], stand.slots, pointed, look)
    }
}

/**
 * A series' value at the place that is pointed at, where it has one: its mark, one at each end of a band, or the
 * ring around its bar.
 */
@Suppress("LongParameterList") // What is drawn, where it stands, and what it is drawn with.
private fun DrawScope.drawPointedValue(
    geometry: PlotGeometry,
    drawn: DrawnRun,
    levels: RunLevels,
    slots: BarSlots,
    pointed: Pointed,
    look: ChartLook
) {
    val index = pointed.index
    val to = levels.to.getOrNull(index) ?: return
    // Where the value stands goes by the axis its series is read by.
    val own = geometry.readBy(drawn.run.series.axis)
    val mark = look.style.selectedMarkerSize.toPx()
    val slot = slots.of(drawn.run.series.key)
    if (slot == null) {
        val marker = drawn.run.markerIn(look)
        // A band has an end over the place and an end under it, and a mark on each.
        val ends = listOfNotNull(to, levels.from[index].takeIf { drawn.run.bases != null })
        ends.forEach { value ->
            val point = Offset(own.xs[index], own.y(value))
            drawCircle(drawn.color.copy(alpha = RING), radius = mark, center = point)
            drawMarker(marker, point, mark, drawn.color)
        }
    } else if (pointed.series != null) {
        // Every bar of a place that is pointed at stands in its shaded band; one that is pointed at by itself is
        // told from its neighbours by a ring, in the colour the bar is drawn in.
        val bar = own.bar(index, slot, slots.count, levels.from[index], to)
        // A bar that stands on nought stands on the axis: its ring stops there, and the places' names under it
        // stay clear. A bar in the middle of a stack has it all round.
        val base = when {
            levels.from[index] != 0.0 -> null
            to >= 0.0 -> bar.bottom
            else -> bar.top
        }
        drawRing(bar, mark / 2f, look.paint.at(levels, index), base)
    }
}

/** A soft ring of [color], [reach] wide, around [bar], and on the side of [base] no further than it. */
private fun DrawScope.drawRing(
    bar: Rect,
    reach: Float,
    color: Color,
    base: Float?
) {
    val around = bar.inflate(reach)
    val kept = when (base) {
        null -> around
        bar.bottom -> around.copy(bottom = base)
        else -> around.copy(top = base)
    }
    clipRect(kept.left, kept.top, kept.right, kept.bottom) {
        drawRoundRect(color.copy(alpha = RING), around.topLeft, around.size, CornerRadius(reach))
    }
}

/** How much of a series' colour the ring around the value that is pointed at has. */
private const val RING = 0.24f

/** How much of the crosshair's colour the shade over the band of the place that is pointed at has. */
private const val BAND = 0.16f
