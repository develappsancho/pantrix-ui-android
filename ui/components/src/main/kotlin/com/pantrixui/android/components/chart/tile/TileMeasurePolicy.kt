package com.pantrixui.android.components.chart.tile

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
import com.pantrixui.android.components.chart.cartesian.ChartSlot
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.LegendSide
import com.pantrixui.android.components.chart.common.UNBOUNDED_CHART_WIDTH
import com.pantrixui.android.components.chart.common.chartHeightIn
import com.pantrixui.android.components.chart.common.chartIntrinsicHeight
import com.pantrixui.android.components.chart.common.chartWidthIn
import kotlin.math.roundToInt

/**
 * Lays a chart of rectangles out: what stands at its side, the legend's place, the plot in what is left, a box on
 * each rectangle for a screen reader, and the tooltip of the rectangle that is pointed at, over it or under it, or
 * beside a rectangle that is drawn in a narrower shape of its own. Its parts go by the
 * slots of a chart with axes.
 *
 * The chart is as wide as it is let be, and as tall as it is told or as its style says with what stands above or
 * under it, as a chart with axes is. Asked how tall it is before it is laid out, by a row as tall as its tallest
 * child, it answers that height, what stands above or under it at the width it is asked for.
 *
 * @property legend Where what stands at the chart's side stands, where anything does.
 * @property style The chart's style.
 * @property holder Where the layout is kept for what draws the chart and points at it.
 * @property plot Lays the rectangles out in a box of a size, from the left or with `rtl` from the right.
 * @property pointed The value that is pointed at, or -1: read as the tooltip is placed, so that a pointer going
 *   over the chart moves the tooltip and lays nothing out again.
 * @property ends What stands at the rectangles' ends outside the plot, where anything does: the plot gives it room.
 */
internal class TileMeasurePolicy(
    private val legend: ChartLegend?,
    private val style: ChartStyle,
    private val holder: TileHolder,
    private val plot: (size: IntSize, rtl: Boolean) -> TileGeometry,
    private val pointed: () -> Int,
    private val ends: TileEnds? = null
) : MeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<Measurable>,
        constraints: Constraints
    ): MeasureResult {
        val width = chartWidthIn(constraints)
        val rtl = layoutDirection == LayoutDirection.Rtl
        val side = LegendSide(legend?.position, rtl)
        // What stands beside the rectangles is no taller than the chart, whose height it has no part in.
        val tallest = if (side.beside) chartHeightIn(constraints, style, over = 0) else constraints.maxHeight
        val entries = measurables.firstOrNull { it.layoutId == ChartSlot.Legend }?.measure(side.room(width, tallest))
        val taken = entries?.let { (if (side.beside) it.width else it.height) + style.legendGap.roundToPx() } ?: 0
        val height = chartHeightIn(constraints, style, over = if (side.beside) 0 else taken)
        val whole = side.plotIn(IntSize(width, height), taken)
        val laidEnds = ends.lay(measurables, whole, style.labelGap.roundToPx(), rtl) { plot(whole, rtl) }
        val canvas = laidEnds.canvas
        val geometry = plot(canvas, rtl)
        holder.geometry = geometry
        holder.box = canvas
        val origin = side.plotAt(taken) + laidEnds.offset
        val drawn = measurables.first { it.layoutId == ChartSlot.Plot }
            .measure(Constraints.fixed(canvas.width, canvas.height))
        val boxes = boxesOn(geometry, measurables)
        val tooltip = measurables.firstOrNull { it.layoutId == ChartSlot.Tooltip }
            ?.measure(Constraints(maxWidth = canvas.width, maxHeight = canvas.height))
        val legendAt = entries?.let {
            side.legendAt(IntSize(it.width, it.height), IntSize(width, height), legend?.alignment)
        }
        val gap = style.tooltipGap.roundToPx()
        return layout(width, height) {
            // The keys go through a layout's children in the order they are placed in: what stands before the
            // plot where it stands above it or where lines start, and after it otherwise.
            if (legendAt != null && side.leads) entries.place(legendAt)
            placeEnds(laidEnds, geometry, origin, head = true)
            drawn.place(origin)
            boxes.forEach { (at, placed) -> placed.place(origin + at) }
            placeEnds(laidEnds, geometry, origin, head = false)
            if (legendAt != null && !side.leads) entries.place(legendAt)
            geometry.anchorOf(pointed())?.let { by ->
                tooltip?.place(origin + tooltipBy(IntSize(tooltip.width, tooltip.height), by, gap, canvas, rtl))
            }
        }
    }

    /** Places the heads, or the feet, at their rectangles' ends: before the plot, or after it, for the keys. */
    private fun Placeable.PlacementScope.placeEnds(
        laid: EndsLaid,
        geometry: TileGeometry,
        origin: IntOffset,
        head: Boolean
    ) {
        (if (head) laid.heads else laid.feet).forEach { (index, end) ->
            geometry.of(index)?.rect?.let { rect -> end.place(laid.placeOf(end, head, rect, origin)) }
        }
    }

    /**
     * The boxes a screen reader finds the rectangles by, each as large as its rectangle and where it is; a box
     * whose value has no rectangle is left out. One whose value is out of view, where a part of the chart is in it, is
     * as wide as nothing: a screen reader has no stop there, as it has none at a place out of an axis chart's view.
     */
    private fun boxesOn(
        geometry: TileGeometry,
        measurables: List<Measurable>
    ): List<Pair<IntOffset, Placeable>> = measurables.mapNotNull { box ->
        geometry.of(box.layoutId as? Int ?: NONE)?.let { tile ->
            val rect = tile.rect
            val seen = geometry.window?.shows(tile) != false
            val across = if (seen) rect.width.roundToInt().coerceAtLeast(1) else 0
            val down = rect.height.roundToInt().coerceAtLeast(1)
            IntOffset(rect.left.roundToInt(), rect.top.roundToInt()) to box.measure(Constraints.fixed(across, down))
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
    ): Int = chartIntrinsicHeight(measurables, width, legend, ChartSlot.Legend, style, IntrinsicSize.Min)

    override fun IntrinsicMeasureScope.maxIntrinsicHeight(
        measurables: List<IntrinsicMeasurable>,
        width: Int
    ): Int = chartIntrinsicHeight(measurables, width, legend, ChartSlot.Legend, style, IntrinsicSize.Max)
}
