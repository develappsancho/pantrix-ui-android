package com.pantrixui.android.components.chart.common

import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.LayoutIdParentData
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/** How wide a chart is where nothing says: in a row that scrolls sideways, or a window with no end. */
internal val UNBOUNDED_CHART_WIDTH = 320.dp

/** As wide as a chart is let be, and where nothing bounds its width as wide as [UNBOUNDED_CHART_WIDTH]. */
internal fun MeasureScope.chartWidthIn(constraints: Constraints): Int = if (constraints.hasBoundedWidth) {
    constraints.maxWidth
} else {
    UNBOUNDED_CHART_WIDTH.roundToPx().coerceAtLeast(constraints.minWidth)
}

/**
 * As tall as a chart is told, or as its [style] says with [over], what a legend above or under it takes: a chart is
 * not squeezed by the names of its series.
 */
internal fun MeasureScope.chartHeightIn(
    constraints: Constraints,
    style: ChartStyle,
    over: Int
): Int = if (constraints.hasFixedHeight) {
    constraints.maxHeight
} else {
    (style.height.roundToPx() + over).coerceIn(constraints.minHeight, constraints.maxHeight)
}

/**
 * How tall a chart [width] wide says it is before it is laid out: as tall as [chartHeightIn] makes it where nothing
 * tells it its height. That is its [style]'s height, with [over], what else it has above or under its plot, and the
 * legend's entries where they stand above or under the plot, as tall as they say they are at the chart's width, the
 * least or the most as [size] asks, with the legend's gap. Entries beside the plot make it no taller. A row as tall
 * as its tallest child asks this of a chart before it lays it out, and a chart that answered less than it is would
 * have its foot cut off there.
 *
 * @param measurables The chart's parts, of which the one laid out as [slot] is the legend's entries, where it has
 *   them.
 * @param legend Where the legend stands, where the chart has one.
 */
internal fun IntrinsicMeasureScope.chartIntrinsicHeight(
    measurables: List<IntrinsicMeasurable>,
    width: Int,
    legend: ChartLegend?,
    slot: Any,
    style: ChartStyle,
    size: IntrinsicSize,
    over: Int = 0
): Int {
    val entries = measurables.firstOrNull { (it.parentData as? LayoutIdParentData)?.layoutId == slot }
    val side = LegendSide(legend?.position, layoutDirection == LayoutDirection.Rtl)
    // As wide as the chart is laid out (chartWidthIn): where nothing bounds its width, as wide as a chart is where
    // nothing says.
    val wide = if (width == Constraints.Infinity) UNBOUNDED_CHART_WIDTH.roundToPx() else width
    val gap = style.legendGap.roundToPx()
    val taken = when {
        entries == null || side.beside -> 0
        size == IntrinsicSize.Min -> entries.minIntrinsicHeight(wide) + gap
        else -> entries.maxIntrinsicHeight(wide) + gap
    }
    return style.height.roundToPx() + over + taken
}

/**
 * Where a legend stands by the plot, for a legend at [position] in a chart laid out from the left or, with [rtl],
 * from the right. A chart with no legend has one that takes no room.
 *
 * @property beside Whether it stands beside the plot, and not above or under it.
 * @property first Whether it is before the plot from the left or from the top: above it, or at its left.
 * @property leads Whether a reader comes to it before the plot: above it, or where lines start, whichever side
 *   that is.
 */
internal class LegendSide(
    position: ChartLegendPosition?,
    rtl: Boolean
) {
    val beside: Boolean = position == ChartLegendPosition.Start || position == ChartLegendPosition.End
    val first: Boolean = position == ChartLegendPosition.Top ||
        position == (if (rtl) ChartLegendPosition.End else ChartLegendPosition.Start)
    val leads: Boolean = position == ChartLegendPosition.Top || position == ChartLegendPosition.Start

    /**
     * What the legend may take of a chart [width] wide. Beside the chart it is as wide as it needs, up to a share
     * of the chart; above and under it it has the chart's width, in which its entries are set to one side or in the
     * middle.
     */
    fun room(
        width: Int,
        maxHeight: Int
    ): Constraints = if (beside) {
        Constraints(maxWidth = (width * LEGEND_SHARE).roundToInt(), maxHeight = maxHeight)
    } else {
        Constraints(minWidth = width, maxWidth = width, maxHeight = maxHeight)
    }

    /** The box left for the plot in a [chart] of which the legend, with its gap, has [taken] so much. */
    fun plotIn(
        chart: IntSize,
        taken: Int
    ): IntSize = if (beside) {
        IntSize((chart.width - taken).coerceAtLeast(0), chart.height)
    } else {
        IntSize(chart.width, (chart.height - taken).coerceAtLeast(0))
    }

    /** Where that box begins: after the legend where the legend comes first. */
    fun plotAt(taken: Int): IntOffset = when {
        !first -> IntOffset.Zero
        beside -> IntOffset(taken, 0)
        else -> IntOffset(0, taken)
    }

    /**
     * Where a legend of the size [entries] stands in a [chart]: before the plot or after it, and beside the chart
     * at its top, its middle or its foot as [alignment] says. Above and under the chart it is as wide as the chart,
     * and sets its entries out itself.
     */
    fun legendAt(
        entries: IntSize,
        chart: IntSize,
        alignment: ChartLegendAlignment?
    ): IntOffset {
        val along = when (alignment) {
            ChartLegendAlignment.Center -> (chart.height - entries.height) / 2
            ChartLegendAlignment.End -> chart.height - entries.height
            else -> 0
        }
        return when {
            beside -> IntOffset(if (first) 0 else chart.width - entries.width, along.coerceAtLeast(0))
            first -> IntOffset.Zero
            else -> IntOffset(0, chart.height - entries.height)
        }
    }
}

/** The most of a chart's width a legend beside it takes. */
private const val LEGEND_SHARE = 0.4f
