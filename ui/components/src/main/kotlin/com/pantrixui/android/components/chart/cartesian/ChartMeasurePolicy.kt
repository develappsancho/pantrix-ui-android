package com.pantrixui.android.components.chart.cartesian

import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.LayoutIdParentData
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.roundToIntRect
import androidx.compose.ui.unit.toRect
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.LegendSide
import com.pantrixui.android.components.chart.common.UNBOUNDED_CHART_WIDTH
import com.pantrixui.android.components.chart.common.ZOOM_BUTTON
import com.pantrixui.android.components.chart.common.chartHeightIn
import com.pantrixui.android.components.chart.common.chartIntrinsicHeight
import com.pantrixui.android.components.chart.common.chartWidthIn
import kotlin.math.roundToInt

/**
 * Lays a chart out: the legend at its side, the plot in what is left, a strip over each place for a screen reader,
 * and the tooltip beside the place that is pointed at. A chart that can be looked at closer has the row of its
 * buttons above the plot, at the side lines end at, and its navigator under the plot, as wide as the plot's box; or,
 * where its places go down its side, [turned], beside the plot at the side lines end at, as tall as the plot's box.
 *
 * The chart is as wide as it is let be, and where nothing bounds its width as wide as [UNBOUNDED_CHART_WIDTH]. It
 * is as tall as it is told. Told nothing, its plot with its axes is as tall as its style says, and a legend above
 * or under it, the buttons and the navigator add their own heights: a chart is not squeezed by the names of its
 * series, nor by what looks closer at it. Asked how tall it is before it is laid out, by a row as tall as its
 * tallest child, it answers that height, the legend's at the width it is asked for.
 *
 * @property legend The legend, where the chart has one.
 * @property style The chart's style.
 * @property holder Where the plot's layout is kept for what draws it and points at it.
 * @property pointed The place that is pointed at, or null: read as the tooltip is placed, so that a pointer moving
 *   along the chart moves the tooltip and lays nothing out again.
 * @property drawnAt What is drawn at a place, each as the levels it goes between: what the tooltip keeps clear of.
 * @property plot Lays the plot out in a box of a size, from the left or from the right.
 * @property turned Whether the chart's places go down its side.
 */
internal class ChartMeasurePolicy(
    private val legend: ChartLegend?,
    private val style: ChartStyle,
    private val holder: PlotHolder,
    private val pointed: () -> PointedLevels?,
    private val drawnAt: (Int) -> List<List<Level>>,
    private val plot: (IntSize, Boolean) -> PlotGeometry,
    private val turned: Boolean
) : MeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<Measurable>,
        constraints: Constraints
    ): MeasureResult {
        val width = chartWidthIn(constraints)
        val rtl = layoutDirection == LayoutDirection.Rtl
        val side = LegendSide(legend?.position, rtl)
        val entries = measurables.firstOrNull { it.layoutId == ChartSlot.Legend }
            ?.measure(side.room(width, constraints.maxHeight))
        val taken = entries?.let { (if (side.beside) it.width else it.height) + style.legendGap.roundToPx() } ?: 0
        val tools = toolsOf(measurables, width)
        val height = chartHeightIn(constraints, style, over = (if (side.beside) 0 else taken) + tools.tall)
        val box = side.plotIn(IntSize(width, height), taken)
        val canvas = IntSize((box.width - tools.beside).coerceAtLeast(0), (box.height - tools.tall).coerceAtLeast(0))
        val geometry = plot(canvas, rtl)
        holder.geometry = geometry
        holder.box = canvas
        // Laid out from the right, a navigator beside the plot stands at its left, the side lines end at.
        val origin = side.plotAt(taken) + IntOffset(if (rtl) tools.beside else 0, tools.above)
        val navigator = tools.navigator?.measure(
            if (turned) {
                Constraints.fixed(tools.strip.coerceAtMost(box.width), canvas.height)
            } else {
                Constraints.fixed(canvas.width, tools.strip.coerceAtMost(box.height))
            }
        )
        val whole = Constraints.fixed(canvas.width, canvas.height)
        val drawn = measurables.first { it.layoutId == ChartSlot.Plot }.measure(whole)
        val strips = measurables.filter { it.layoutId is Int }.map { strip -> strip.over(geometry, origin) }
        val tooltip = measurables.firstOrNull { it.layoutId == ChartSlot.Tooltip }?.measure(
            Constraints(maxWidth = canvas.width, maxHeight = canvas.height)
        )
        val legendAt = entries?.let {
            side.legendAt(IntSize(it.width, it.height), IntSize(width, height), legend?.alignment)
        }
        return layout(width, height) {
            // The keys go through a layout's children in the order they are placed in: the legend before the plot
            // where it stands above it or where lines start, and after it where it stands under it or where they end.
            if (legendAt != null && side.leads) entries.place(legendAt)
            tools.buttons?.place(side.plotAt(taken) + IntOffset(tools.buttonsAlong(box.width, rtl), 0))
            drawn.place(origin)
            strips.forEach { (strip, at) -> strip.place(at) }
            navigator?.place(origin + tools.navigatorAt(canvas, rtl))
            if (legendAt != null && !side.leads) entries.place(legendAt)
            if (pointedInView(geometry)) tooltip?.place(origin + tooltipAt(tooltip, geometry, canvas))
        }
    }

    /**
     * Whether the place that is pointed at is in view. The tooltip of a place that has just gone out of sight is not
     * there after this pass (PlotTooltip), and is not placed in it.
     */
    private fun pointedInView(geometry: PlotGeometry): Boolean =
        pointed()?.let { geometry.xs.getOrNull(it.index) }?.let(geometry::inView) ?: false

    /**
     * What looks closer at a chart that can be: the row of its buttons, measured, and its navigator, with the room
     * each takes above the plot's box and under it.
     */
    private fun MeasureScope.toolsOf(
        measurables: List<Measurable>,
        width: Int
    ): Tools {
        val gap = style.labelGap.roundToPx()
        val buttons = measurables.firstOrNull { it.layoutId == ChartSlot.Zoom }?.measure(Constraints(maxWidth = width))
        val navigator = measurables.firstOrNull { it.layoutId == ChartSlot.Navigator }
        val strip = if (navigator != null) style.navigatorHeight.roundToPx() else 0
        return Tools(buttons, navigator, gap, strip, turned)
    }

    /**
     * The strip of a place, as large as the place's share of the plot, and where it stands in the chart: across the
     * plot where it is turned.
     */
    private fun Measurable.over(
        geometry: PlotGeometry,
        origin: IntOffset
    ): Pair<Placeable, IntOffset> {
        // No further than the plot's sides: the strip of a place that is out of sight, before or after the part in
        // view, is as wide as nothing, and a screen reader has no stop there.
        val sides = geometry.plot.left..geometry.plot.right
        val room = geometry.strip(layoutId as Int)
        val turn = geometry.turn
        if (turn != null) {
            val screen = turn.toScreen(room.copy(left = room.left.coerceIn(sides), right = room.right.coerceIn(sides)))
            val at = IntOffset(screen.left.roundToInt(), screen.top.roundToInt())
            val size = IntSize(screen.right.roundToInt() - at.x, screen.bottom.roundToInt() - at.y)
            return measure(Constraints.fixed(size.width.coerceAtLeast(0), size.height.coerceAtLeast(0))) to origin + at
        }
        val left = room.left.coerceIn(sides).roundToInt()
        val wide = (room.right.coerceIn(sides).roundToInt() - left).coerceAtLeast(0)
        val tall = room.height.roundToInt().coerceAtLeast(0)
        return measure(Constraints.fixed(wide, tall)) to IntOffset(origin.x + left, origin.y + room.top.roundToInt())
    }

    /**
     * Where the tooltip stands in the plot's box: beside the place that is pointed at, a gap away, on the side lines
     * go on to where it has room there and on the other where it has not, at the plot's top or at its foot,
     * whichever covers less of what is drawn at the places it stands over: the top where both cover as little.
     * Where it has room on neither side it stands over the place, at the end of the plot that the place's values
     * are not at. It stays inside the box. A turned plot has it so in its own frame: under the place, or over it,
     * at the plot's far end or at the side the values start at, and turned onto the screen upright.
     */
    private fun MeasureScope.tooltipAt(
        tooltip: Placeable,
        geometry: PlotGeometry,
        canvas: IntSize
    ): IntOffset {
        val place = pointed()
        val at = place?.let { geometry.xs.getOrNull(it.index) } ?: return IntOffset.Zero
        val turn = geometry.turn
        // The box and the card as the plot's frame has them.
        val box = geometry.fromScreen(Rect(0f, 0f, canvas.width.toFloat(), canvas.height.toFloat())).roundToIntRect()
        val card = geometry.across(IntSize(tooltip.width, tooltip.height))
        val gap = style.tooltipGap.roundToPx()
        val after = (at + gap).roundToInt()
        val before = (at - gap).roundToInt() - card.width
        val furthest = box.right - card.width
        // The side lines go on to first, and the other where the card has no room there.
        val sides = if (geometry.rtl) listOf(before, after) else listOf(after, before)
        val beside = sides.firstOrNull { it in box.left..furthest }
        val lowest = (box.bottom - card.height).coerceAtLeast(box.top)
        val top = geometry.plot.top.roundToInt().coerceIn(box.top, lowest)
        val foot = (geometry.plot.bottom.roundToInt() - card.height).coerceIn(box.top, lowest)
        val placed = if (beside != null) {
            val spans = coveredBy(beside.toFloat()..(beside + card.width).toFloat(), geometry, drawnAt)
            IntOffset(beside, clearestOf(listOf(top, foot), card.height, spans, geometry.metrics.reach))
        } else {
            val values = place.levels.map { geometry.readBy(it.axis).y(it.value) }
            val over = (at - card.width / 2f).roundToInt().coerceIn(box.left, furthest.coerceAtLeast(box.left))
            IntOffset(over, clearest(listOf(top, foot), card.height, values, geometry.metrics.reach))
        }
        val onScreen = turn?.toScreen(IntRect(placed, card).toRect())
        return onScreen?.let { IntOffset(it.left.roundToInt(), it.top.roundToInt()) } ?: placed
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
    ): Int = chartIntrinsicHeight(
        measurables,
        width,
        legend,
        ChartSlot.Legend,
        style,
        IntrinsicSize.Min,
        over = toolsIn(measurables)
    )

    override fun IntrinsicMeasureScope.maxIntrinsicHeight(
        measurables: List<IntrinsicMeasurable>,
        width: Int
    ): Int = chartIntrinsicHeight(
        measurables,
        width,
        legend,
        ChartSlot.Legend,
        style,
        IntrinsicSize.Max,
        over = toolsIn(measurables)
    )

    /** How much taller the row of buttons and the navigator make a chart that has them, each with its gap. */
    private fun IntrinsicMeasureScope.toolsIn(measurables: List<IntrinsicMeasurable>): Int {
        val gap = style.labelGap.roundToPx()
        val slots = measurables.map { (it.parentData as? LayoutIdParentData)?.layoutId }
        // A navigator beside the plot makes the chart no taller.
        return (if (ChartSlot.Zoom in slots) ZOOM_BUTTON.roundToPx() + gap else 0) +
            (if (ChartSlot.Navigator in slots && !turned) style.navigatorHeight.roundToPx() + gap else 0)
    }
}

/**
 * What looks closer at a chart, as the chart is laid out.
 *
 * @property buttons The row of buttons, measured.
 * @property navigator The navigator, which is measured once the plot's box is known.
 * @property gap Between each of them and the plot's box.
 * @property strip How tall the navigator is, or, [turned], how wide.
 * @property turned Whether the navigator stands beside the plot's box, where the places go down the chart's side.
 */
private class Tools(
    val buttons: Placeable?,
    val navigator: Measurable?,
    val gap: Int,
    val strip: Int,
    val turned: Boolean
) {
    /** The room the buttons take above the plot's box, with their gap. */
    val above: Int get() = buttons?.let { it.height + gap } ?: 0

    /** The room the navigator takes under it, with its gap. */
    val under: Int get() = if (navigator != null && !turned) strip + gap else 0

    /** The room the navigator takes beside it, with its gap. */
    val beside: Int get() = if (navigator != null && turned) strip + gap else 0

    /**
     * Where the navigator stands from the top left of the plot's box, [canvas] large: under it, or beside it at
     * the side lines end at, which laid out from the right is the left.
     */
    fun navigatorAt(
        canvas: IntSize,
        rtl: Boolean
    ): IntOffset = when {
        !turned -> IntOffset(0, canvas.height + gap)
        rtl -> IntOffset(-beside, 0)
        else -> IntOffset(canvas.width + gap, 0)
    }

    /** How much of the chart's height the two take together. */
    val tall: Int get() = above + under

    /**
     * How far along a box [wide] wide the row of buttons begins: at the side lines end at, which laid out from the
     * right is the left.
     */
    fun buttonsAlong(
        wide: Int,
        rtl: Boolean
    ): Int = if (rtl) 0 else (wide - (buttons?.width ?: 0)).coerceAtLeast(0)
}

/**
 * The place that is pointed at, as the tooltip is stood by it.
 *
 * @property index The place, counted from nought.
 * @property levels The levels the values that are pointed at reach there.
 */
internal class PointedLevels(
    val index: Int,
    val levels: List<Level>
)

/** A level of the plot: a [value] of the axis of values it is read by. */
internal class Level(
    val value: Double,
    val axis: ChartYAxis
)

/**
 * What is drawn at the places a card that stands [across] the plot's box stands over, each as the heights it goes
 * between: at the places whose band it overlaps, or whose point it is within a mark of. [drawnAt] is what is drawn
 * at a place, as the levels it goes between.
 */
internal fun coveredBy(
    across: ClosedFloatingPointRange<Float>,
    geometry: PlotGeometry,
    drawnAt: (Int) -> List<List<Level>>
): List<ClosedFloatingPointRange<Float>> {
    val mark = geometry.metrics.reach / 2f
    return geometry.inSight.filter { index ->
        val room = if (geometry.banded) {
            geometry.bandAt(index).let { it.left..it.right }
        } else {
            (geometry.xs[index] - mark)..(geometry.xs[index] + mark)
        }
        room.start < across.endInclusive && room.endInclusive > across.start
    }.flatMap { index ->
        drawnAt(index).map { levels ->
            val heights = levels.map { geometry.readBy(it.axis).y(it.value) }
            heights.min()..heights.max()
        }
    }
}

/**
 * The height, of those in [heights], at which a card [tall] high covers the fewest of the [values], each of which
 * is drawn as a mark [mark] across about where it stands: the first of them where two cover as few. A mark that
 * only touches the card's edge is not covered.
 */
internal fun clearest(
    heights: List<Int>,
    tall: Int,
    values: List<Float>,
    mark: Float
): Int = clearestOf(heights, tall, values.map { it..it }, mark)

/**
 * The height, of those in [heights], at which a card [tall] high covers the fewest of the [spans], each of which is
 * drawn from one of its ends to the other and a mark [mark] across about each: the first of them where two cover as
 * few. A span that only touches the card's edge is not covered.
 */
internal fun clearestOf(
    heights: List<Int>,
    tall: Int,
    spans: List<ClosedFloatingPointRange<Float>>,
    mark: Float
): Int {
    val reach = mark / 2f
    return heights.minBy { top -> spans.count { it.endInclusive + reach > top && it.start - reach < top + tall } }
}
