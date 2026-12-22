package com.pantrixui.android.components.chart.radial

import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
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
import com.pantrixui.android.components.chart.cartesian.ChartSlot
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.LegendSide
import com.pantrixui.android.components.chart.common.UNBOUNDED_CHART_WIDTH
import com.pantrixui.android.components.chart.common.chartHeightIn
import com.pantrixui.android.components.chart.common.chartIntrinsicHeight
import com.pantrixui.android.components.chart.common.chartWidthIn
import com.pantrixui.android.components.chart.common.pointAbout
import com.pantrixui.android.components.chart.common.roundTooltipAt
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/** Where a round plot was last laid out: what the drawing, the pointer and the keys go by. */
@Stable
internal class RadialHolder {
    var geometry: RadialGeometry? by mutableStateOf(null)

    /** How large the box the plot was laid out in is. */
    var box: IntSize = IntSize.Zero
}

/**
 * Lays a round chart out: the legend at its side, the plot in the middle of what is left, a box on each place for
 * a screen reader, and the tooltip of the place that is pointed at. Its parts go by the slots of a chart with
 * axes, whose boxes and tooltip serve it as they are.
 *
 * The chart is as wide as it is let be, and as tall as it is told or as its style says with a legend above or under
 * it, as a chart with axes is. Asked how tall it is before it is laid out, by a row as tall as its tallest child, it
 * answers that height, the legend's at the width it is asked for.
 *
 * @property legend The legend, where the chart has one.
 * @property style The chart's style.
 * @property holder Where the plot's layout is kept for what draws it and points at it.
 * @property plot Lays the plot out in a box of a size.
 * @property pointed The place that is pointed at, counted from nought, or -1: read as the tooltip is placed, so
 *   that a pointer going round the plot moves the tooltip and lays nothing out again.
 */
internal class RadialMeasurePolicy(
    private val legend: ChartLegend?,
    private val style: ChartStyle,
    private val holder: RadialHolder,
    private val plot: (IntSize) -> RadialGeometry,
    private val pointed: () -> Int
) : MeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<Measurable>,
        constraints: Constraints
    ): MeasureResult {
        val width = chartWidthIn(constraints)
        val side = LegendSide(legend?.position, layoutDirection == LayoutDirection.Rtl)
        val entries = measurables.firstOrNull { it.layoutId == ChartSlot.Legend }
            ?.measure(side.room(width, constraints.maxHeight))
        val taken = entries?.let { (if (side.beside) it.width else it.height) + style.legendGap.roundToPx() } ?: 0
        val height = chartHeightIn(constraints, style, over = if (side.beside) 0 else taken)
        val canvas = side.plotIn(IntSize(width, height), taken)
        val geometry = plot(canvas)
        holder.geometry = geometry
        holder.box = canvas
        val origin = side.plotAt(taken)
        val drawn = measurables.first { it.layoutId == ChartSlot.Plot }
            .measure(Constraints.fixed(canvas.width, canvas.height))
        val box = geometry.boxOfAPlace(SMALLEST_BOX.toPx())
        val boxes = measurables.filter { it.layoutId is Int }
            .map { it.layoutId as Int to it.measure(Constraints.fixed(box, box)) }
        val tooltip = measurables.firstOrNull { it.layoutId == ChartSlot.Tooltip }
            ?.measure(Constraints(maxWidth = canvas.width, maxHeight = canvas.height))
        val legendAt = entries?.let {
            side.legendAt(IntSize(it.width, it.height), IntSize(width, height), legend?.alignment)
        }
        return layout(width, height) {
            // The keys go through a layout's children in the order they are placed in: the legend before the plot
            // where it stands above it or where lines start, and after it otherwise.
            if (legendAt != null && side.leads) entries.place(legendAt)
            drawn.place(origin)
            boxes.forEach { (index, placed) -> placed.place(origin + geometry.heartOf(index).about(placed)) }
            if (legendAt != null && !side.leads) entries.place(legendAt)
            val at = pointed()
            if (tooltip != null && at in 0 until geometry.count) {
                tooltip.place(origin + tooltipAt(tooltip, geometry, at, canvas))
            }
        }
    }

    /**
     * Where the tooltip stands in the plot's box: beside the plot where the box has room, a gap past its rim and
     * the names written about it, on the side the place that is pointed at is on, and otherwise across the plot's
     * middle from the place, where it covers nothing of the place's spoke or sector.
     */
    private fun MeasureScope.tooltipAt(
        tooltip: Placeable,
        geometry: RadialGeometry,
        index: Int,
        canvas: IntSize
    ): IntOffset {
        val gap = style.tooltipGap.roundToPx()
        return roundTooltipAt(
            tooltip = IntSize(tooltip.width, tooltip.height),
            by = geometry.heartOf(index),
            center = geometry.center,
            past = geometry.outer + geometry.named + gap,
            gap = gap,
            canvas = canvas
        )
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

/**
 * The middle of the place [index]: where its box for a screen reader stands, and what its tooltip stands by. Well
 * out from the plot's middle, where one place is far enough from the next, and short of the rim.
 */
internal fun RadialGeometry.heartOf(index: Int): Offset =
    pointAbout(center, inner + (outer - inner) * HEART, turn(index))

/**
 * How large the box of a place is: as far as from one place to the next where their hearts are, and no smaller
 * than [smallest], which a finger that feels for the place can find.
 */
internal fun RadialGeometry.boxOfAPlace(smallest: Float): Int {
    val far = inner + (outer - inner) * HEART
    val apart = 2f * far * sin(PI.toFloat() / count.coerceAtLeast(2))
    return maxOf(minOf(apart, far), smallest).roundToInt()
}

/** Where [box] stands with its middle on this point. */
private fun Offset.about(box: Placeable): IntOffset =
    IntOffset((x - box.width / 2f).roundToInt(), (y - box.height / 2f).roundToInt())

/** How far out the heart of a place is, as a share of the way from the hole to the rim. */
private const val HEART = 0.62f

/** The smallest the box of a place is. */
private val SMALLEST_BOX = 24.dp
