package com.pantrixui.android.components.chart.pie

import androidx.compose.foundation.layout.IntrinsicSize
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
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.LegendSide
import com.pantrixui.android.components.chart.common.UNBOUNDED_CHART_WIDTH
import com.pantrixui.android.components.chart.common.chartHeightIn
import com.pantrixui.android.components.chart.common.chartIntrinsicHeight
import com.pantrixui.android.components.chart.common.chartWidthIn
import com.pantrixui.android.components.chart.common.roundTooltipAt
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** The parts a pie is laid out from, besides the boxes a screen reader finds its slices by, which are numbered. */
internal enum class PieSlot {
    Legend,
    Plot,
    Center,
    Tooltip
}

/**
 * Lays a pie out: the legend at its side, the pie in the middle of what is left, what its hole holds in the hole,
 * a box on each slice for a screen reader, and the tooltip of the slice that is pointed at.
 *
 * The chart is as wide as it is let be, and as tall as it is told or as its style says with a legend above or under
 * it, as a chart with axes is; the pie is the largest circle that has room in it. Asked how tall it is before it is
 * laid out, by a row as tall as its tallest child, it answers that height, the legend's at the width it is asked
 * for.
 *
 * @property legend The legend, where the pie has one.
 * @property style The chart's style.
 * @property hole How much of the pie's radius is cut out of its middle.
 * @property holder Where the pie's layout is kept for what draws it and points at it.
 * @property laid The slices as they lie in the pie, the turn they take and the words written about them: read as
 *   the pie is laid out.
 * @property pointed Which slice is pointed at, counted from nought, or -1: read as the tooltip is placed.
 */
internal class PieMeasurePolicy(
    private val legend: ChartLegend?,
    private val style: ChartStyle,
    private val hole: Float,
    private val holder: PieHolder,
    private val laid: () -> PieLaid,
    private val pointed: () -> Int
) : MeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<Measurable>,
        constraints: Constraints
    ): MeasureResult {
        val width = chartWidthIn(constraints)
        val side = LegendSide(legend?.position, layoutDirection == LayoutDirection.Rtl)
        val entries = measurables.firstOrNull { it.layoutId == PieSlot.Legend }
            ?.measure(side.room(width, constraints.maxHeight))
        val taken = entries?.let { (if (side.beside) it.width else it.height) + style.legendGap.roundToPx() } ?: 0
        val height = chartHeightIn(constraints, style, over = if (side.beside) 0 else taken)
        val canvas = side.plotIn(IntSize(width, height), taken)
        val pie = laid()
        val geometry = geometryIn(canvas, pie)
        holder.geometry = geometry
        holder.box = canvas
        val origin = side.plotAt(taken)
        val drawn = measurables.first { it.layoutId == PieSlot.Plot }
            .measure(Constraints.fixed(canvas.width, canvas.height))
        // The largest box the hole holds, as much of it as is drawn: what stands in the middle of a ring.
        val inHole = geometry.hole()
        val middle = measurables.firstOrNull { it.layoutId == PieSlot.Center }?.measure(
            Constraints(
                maxWidth = (inHole.width * SQUARE_IN_A_CIRCLE).toInt(),
                maxHeight = (inHole.height * SQUARE_IN_A_CIRCLE).toInt()
            )
        )
        val box = ((geometry.outer - geometry.inner) * BOX_OF_A_SLICE).roundToInt().coerceAtLeast(1)
        val boxes = measurables.filter { it.layoutId is Int }
            .map { it.layoutId as Int to it.measure(Constraints.fixed(box, box)) }
        val tooltip = measurables.firstOrNull { it.layoutId == PieSlot.Tooltip }
            ?.measure(Constraints(maxWidth = canvas.width, maxHeight = canvas.height))
        val legendAt = entries?.let {
            side.legendAt(IntSize(it.width, it.height), IntSize(width, height), legend?.alignment)
        }
        return layout(width, height) {
            // The keys go through a layout's children in the order they are placed in: the legend before the pie
            // where it stands above it or where lines start, and after it otherwise.
            if (legendAt != null && side.leads) entries.place(legendAt)
            drawn.place(origin)
            val lying = pie.arcs
            boxes.forEach { (index, slice) ->
                val arc = lying.firstOrNull { it.index == index }
                if (arc != null) slice.place(origin + geometry.middleOf(arc).about(slice))
            }
            middle?.place(origin + inHole.center.about(middle))
            if (legendAt != null && !side.leads) entries.place(legendAt)
            val at = lying.firstOrNull { it.index == pointed() }
            if (tooltip != null && at != null) tooltip.place(origin + tooltipAt(tooltip, geometry, at, canvas))
        }
    }

    /**
     * The pie in [canvas]: with room about it for the words written outside it, where any are and the pie keeps no
     * less than half its size with that room kept; otherwise without, and those words are not written.
     */
    private fun MeasureScope.geometryIn(
        canvas: IntSize,
        pie: PieLaid
    ): PieGeometry {
        val gap = style.sliceGap.toPx()
        val reach = style.selectedSliceOffset.toPx()
        val plain = pieGeometry(canvas, hole, gap, reach, pie.turn)
        val roomy = pie.labels?.takeIf { it.anyOutside(plain, pie.arcs) }
            ?.let { pieGeometry(canvas, hole, gap, reach, pie.turn, it.room(this)) }
        return roomy?.takeIf { it.outer >= plain.outer * SMALLEST_WITH_WORDS } ?: plain
    }

    /**
     * Where the tooltip stands in the pie's box: beside the pie where the box has room, a gap past where the slice
     * that is pointed at reaches, and otherwise across the pie's middle from the slice and a gap past the hole, as
     * a radar's and a polar chart's does: it covers neither the slice nor what a ring holds in its hole.
     */
    private fun MeasureScope.tooltipAt(
        tooltip: Placeable,
        geometry: PieGeometry,
        arc: PieArc,
        canvas: IntSize
    ): IntOffset {
        val gap = style.tooltipGap.roundToPx()
        return roundTooltipAt(
            tooltip = IntSize(tooltip.width, tooltip.height),
            by = geometry.middleOf(arc),
            center = geometry.center,
            past = geometry.outer + geometry.reach + gap,
            gap = gap,
            canvas = canvas,
            hole = geometry.inner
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
    ): Int = chartIntrinsicHeight(measurables, width, legend, PieSlot.Legend, style, IntrinsicSize.Min)

    override fun IntrinsicMeasureScope.maxIntrinsicHeight(
        measurables: List<IntrinsicMeasurable>,
        width: Int
    ): Int = chartIntrinsicHeight(measurables, width, legend, PieSlot.Legend, style, IntrinsicSize.Max)
}

/** Where [box] stands with its middle on this point. */
private fun Offset.about(box: Placeable): IntOffset =
    IntOffset((x - box.width / 2f).roundToInt(), (y - box.height / 2f).roundToInt())

/**
 * The slices as they lie in a pie, the turn they take, and how large the words written about them are, where any
 * are.
 */
internal class PieLaid(
    val arcs: List<PieArc>,
    val turn: PieTurn,
    val labels: PieLabelSizes?
)

/** How much of the ring's width the box of a slice is: what a screen reader finds the slice by. */
private const val BOX_OF_A_SLICE = 0.6f

/** How much of a circle's width the largest square in it is. */
private val SQUARE_IN_A_CIRCLE = sqrt(2f) / 2f

/**
 * How large a pie stays, at the least, as a share of its size with no room kept about it, with room kept for the
 * words written outside it: smaller, they are not written.
 */
private const val SMALLEST_WITH_WORDS = 0.5f
