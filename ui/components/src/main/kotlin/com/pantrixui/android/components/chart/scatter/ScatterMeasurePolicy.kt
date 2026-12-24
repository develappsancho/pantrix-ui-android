package com.pantrixui.android.components.chart.scatter

import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.LegendSide
import com.pantrixui.android.components.chart.common.UNBOUNDED_CHART_WIDTH
import com.pantrixui.android.components.chart.common.chartHeightIn
import com.pantrixui.android.components.chart.common.chartIntrinsicHeight
import com.pantrixui.android.components.chart.common.chartWidthIn
import kotlin.math.roundToInt

/** The parts a scatter chart is laid out from, besides the boxes on its points, which are numbered. */
internal enum class ScatterSlot {
    Legend,
    Plot,
    Tooltip
}

/**
 * Lays a scatter chart out: the legend at its side, the plot in what is left, a box on each point for a screen
 * reader, and the tooltip beside the point that is pointed at.
 *
 * The chart is as wide as it is let be, and as tall as it is told or as its style says with a legend above or under
 * it, as a chart with places is. Asked how tall it is before it is laid out, by a row as tall as its tallest child,
 * it answers that height, the legend's at the width it is asked for.
 *
 * @property legend The legend, where the chart has one.
 * @property style The chart's style.
 * @property holder Where the plot's layout is kept for what draws it and points at it.
 * @property plot Lays the plot out in a box of a size, from the left or from the right.
 * @property boxed The points a screen reader has boxes for, as they stand in a plot, in the boxes' order: read as
 *   the boxes are placed.
 * @property hides Whether a point, as it stands in a plot, is out of view: its box is as large as nothing then.
 * @property pointed The point that is pointed at, as it stands in a plot, or null: read as the tooltip is placed,
 *   so that a pointer going from point to point moves the tooltip and lays nothing out again.
 */
internal class ScatterMeasurePolicy(
    private val legend: ChartLegend?,
    private val style: ChartStyle,
    private val holder: ScatterHolder,
    private val plot: (IntSize, Boolean) -> ScatterGeometry,
    private val boxed: (ScatterGeometry) -> List<DrawnDot>,
    private val hides: (DrawnDot, ScatterGeometry) -> Boolean,
    private val pointed: (ScatterGeometry) -> DrawnDot?
) : MeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<Measurable>,
        constraints: Constraints
    ): MeasureResult {
        val width = chartWidthIn(constraints)
        val rtl = layoutDirection == LayoutDirection.Rtl
        val side = LegendSide(legend?.position, rtl)
        val entries = measurables.firstOrNull { it.layoutId == ScatterSlot.Legend }
            ?.measure(side.room(width, constraints.maxHeight))
        val taken = entries?.let { (if (side.beside) it.width else it.height) + style.legendGap.roundToPx() } ?: 0
        val height = chartHeightIn(constraints, style, over = if (side.beside) 0 else taken)
        val canvas = side.plotIn(IntSize(width, height), taken)
        val geometry = plot(canvas, rtl)
        holder.geometry = geometry
        holder.box = canvas
        val origin = side.plotAt(taken)
        val drawn = measurables.first { it.layoutId == ScatterSlot.Plot }
            .measure(Constraints.fixed(canvas.width, canvas.height))
        val dots = boxed(geometry)
        val smallest = SMALLEST_BOX.toPx()
        val boxes = measurables.filter { it.layoutId is Int }.mapNotNull { box ->
            dots.getOrNull(box.layoutId as Int)?.let { dot -> box.over(dot, origin, smallest, hides(dot, geometry)) }
        }
        val tooltip = measurables.firstOrNull { it.layoutId == ScatterSlot.Tooltip }
            ?.measure(Constraints(maxWidth = canvas.width, maxHeight = canvas.height))
        val legendAt = entries?.let {
            side.legendAt(IntSize(it.width, it.height), IntSize(width, height), legend?.alignment)
        }
        return layout(width, height) {
            // The keys go through a layout's children in the order they are placed in: the legend before the plot
            // where it stands above it or where lines start, and after it otherwise.
            if (legendAt != null && side.leads) entries.place(legendAt)
            drawn.place(origin)
            boxes.forEach { (box, at) -> box.place(at) }
            if (legendAt != null && !side.leads) entries.place(legendAt)
            val at = pointed(geometry)
            if (tooltip != null && at != null) tooltip.place(origin + tooltipAt(tooltip, at, rtl, canvas))
        }
    }

    /**
     * The box of a point: as large as the point, and no smaller than [smallest], which a finger that feels for the
     * point can find, with its middle on the point's. That of a point out of view, [hidden], is as large as nothing, so
     * that a screen reader has no stop there.
     */
    private fun Measurable.over(
        dot: DrawnDot,
        origin: IntOffset,
        smallest: Float,
        hidden: Boolean
    ): Pair<Placeable, IntOffset> {
        if (hidden) return measure(Constraints.fixed(0, 0)) to origin
        val side = maxOf(dot.radius * 2f, smallest).roundToInt().coerceAtLeast(1)
        val at = IntOffset((dot.center.x - side / 2f).roundToInt(), (dot.center.y - side / 2f).roundToInt())
        return measure(Constraints.fixed(side, side)) to origin + at
    }

    /**
     * Where the tooltip stands in the plot's box: beside the point that is pointed at, a gap past its edge, on the
     * side lines go on to where it has room there and on the other where it has not, with its middle at the
     * point's height. Where it has room on neither side it stands over the point, a gap above it, or a gap under
     * it where the box has no room above. Where it has room about the point nowhere, it stands in the corner of the
     * box furthest from the point, which covers the point the least. It stays inside the box.
     */
    private fun MeasureScope.tooltipAt(
        tooltip: Placeable,
        dot: DrawnDot,
        rtl: Boolean,
        canvas: IntSize
    ): IntOffset {
        val reach = dot.radius + style.tooltipGap.toPx()
        val furthest = canvas.width - tooltip.width
        val lowest = (canvas.height - tooltip.height).coerceAtLeast(0)
        val after = (dot.center.x + reach).roundToInt()
        val before = (dot.center.x - reach).roundToInt() - tooltip.width
        // The side lines go on to first, and the other where the card has no room there.
        val beside = (if (rtl) listOf(before, after) else listOf(after, before)).firstOrNull { it in 0..furthest }
        return if (beside != null) {
            IntOffset(beside, (dot.center.y - tooltip.height / 2f).roundToInt().coerceIn(0, lowest))
        } else {
            val above = (dot.center.y - reach).roundToInt() - tooltip.height
            val under = (dot.center.y + reach).roundToInt()
            val over = (dot.center.x - tooltip.width / 2f).roundToInt().coerceIn(0, furthest.coerceAtLeast(0))
            when {
                above >= 0 -> {
                    IntOffset(over, above)
                }

                under <= lowest -> {
                    IntOffset(over, under)
                }

                else -> {
                    val x = if (dot.center.x > canvas.width / 2f) 0 else furthest.coerceAtLeast(0)
                    IntOffset(x, if (dot.center.y > canvas.height / 2f) 0 else lowest)
                }
            }
        }
    }

    override fun IntrinsicMeasureScope.minIntrinsicWidth(
        measurables: List<IntrinsicMeasurable>,
        height: Int
    ): Int = 0

    override fun IntrinsicMeasureScope.maxIntrinsicWidth(
        measurables: List<IntrinsicMeasurable>,
        height: Int
    ): Int = UNBOUNDED_CHART_WIDTH.roundToPx()

    override fun IntrinsicMeasureScope.minIntrinsicHeight(
        measurables: List<IntrinsicMeasurable>,
        width: Int
    ): Int = chartIntrinsicHeight(measurables, width, legend, ScatterSlot.Legend, style, IntrinsicSize.Min)

    override fun IntrinsicMeasureScope.maxIntrinsicHeight(
        measurables: List<IntrinsicMeasurable>,
        width: Int
    ): Int = chartIntrinsicHeight(measurables, width, legend, ScatterSlot.Legend, style, IntrinsicSize.Max)
}

/** The smallest the box of a point is: what a finger that feels for the point finds it by. */
private val SMALLEST_BOX = 24.dp
