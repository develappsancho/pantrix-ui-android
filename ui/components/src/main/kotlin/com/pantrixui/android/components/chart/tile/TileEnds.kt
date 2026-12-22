package com.pantrixui.android.components.chart.tile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt

/**
 * What a chart of rectangles has of the caller's own at each rectangle's two ends, outside its plot: a funnel's
 * stage's reach over its column and its name under it.
 *
 * @property turned Whether the rectangles stand side by side, each a column with its head over it and its foot under
 *   it; else they stand one under another, each a row with its head before it and its foot after it.
 * @property head What stands at the start of the rectangle of a place, or null for nothing.
 * @property foot What stands at its end, or null for nothing.
 */
@Immutable
internal class TileEnds(
    val turned: Boolean,
    val head: (@Composable (index: Int) -> Unit)?,
    val foot: (@Composable (index: Int) -> Unit)?
)

/** The part of a chart's layout that holds what stands at the end of the rectangle [index]: its head or its foot. */
internal data class TileEnd(
    val index: Int,
    val head: Boolean
)

/**
 * What stands at the rectangles' ends, measured, and the plot that is left them.
 *
 * @property canvas The plot's size once the ends have their room.
 * @property offset How far the plot is moved in by the ends that stand before it.
 * @property heads The heads by their places, and [feet] the feet.
 */
internal class EndsLaid(
    val canvas: IntSize,
    val offset: IntOffset,
    val heads: Map<Int, Placeable>,
    val feet: Map<Int, Placeable>,
    private val ends: TileEnds,
    private val gap: Int,
    private val rtl: Boolean
) {
    /**
     * Where the end of the rectangle [rect], laid in the plot at [origin], stands: its head over its column with its
     * foot on the plot's edge, or before its row in its middle; its foot under the column or after the row.
     */
    fun placeOf(
        end: Placeable,
        head: Boolean,
        rect: Rect,
        origin: IntOffset
    ): IntOffset = if (ends.turned) {
        val x = origin.x + (rect.left + (rect.width - end.width) / 2f).roundToInt()
        val y = if (head) origin.y - gap - end.height else origin.y + canvas.height + gap
        IntOffset(x, y)
    } else {
        val y = origin.y + (rect.center.y - end.height / 2f).roundToInt()
        val before = head != rtl
        val x = if (before) origin.x - gap - end.width else origin.x + canvas.width + gap
        IntOffset(x, y)
    }
}

/**
 * Measures what stands at the rectangles' ends, where anything does, and gives the plot what is left of [canvas].
 * Where the rectangles stand side by side each end is as wide as its column, as [columns] lays them; where they
 * stand one under another each is no wider than a third of the chart, and the plot is narrowed by the widest head and
 * the widest foot. With no ends the plot has all of [canvas].
 */
internal fun TileEnds?.lay(
    measurables: List<Measurable>,
    canvas: IntSize,
    gap: Int,
    rtl: Boolean,
    columns: () -> TileGeometry
): EndsLaid = when {
    this == null -> EndsLaid(canvas, IntOffset.Zero, emptyMap(), emptyMap(), TileEnds(false, null, null), gap, rtl)
    turned -> layOverAndUnder(measurables, canvas, gap, rtl, columns())
    else -> layBeforeAndAfter(measurables, canvas, gap, rtl)
}

/** The ends over and under columns that stand side by side, each as wide as its column in [laid]. */
private fun TileEnds.layOverAndUnder(
    measurables: List<Measurable>,
    canvas: IntSize,
    gap: Int,
    rtl: Boolean,
    laid: TileGeometry
): EndsLaid {
    fun measured(head: Boolean) = endsOf(measurables, head).mapNotNull { end ->
        val index = (end.layoutId as TileEnd).index
        laid.of(index)?.rect?.let { rect ->
            index to end.measure(Constraints(maxWidth = rect.width.roundToInt().coerceAtLeast(0)))
        }
    }.toMap()
    val heads = measured(head = true)
    val feet = measured(head = false)
    val over = heads.values.maxOfOrNull { it.height }?.let { it + gap } ?: 0
    val under = feet.values.maxOfOrNull { it.height }?.let { it + gap } ?: 0
    val height = (canvas.height - over - under).coerceAtLeast(0)
    return EndsLaid(IntSize(canvas.width, height), IntOffset(0, over), heads, feet, this, gap, rtl)
}

/** The ends before and after rows that stand one under another, each no wider than a third of the chart. */
private fun TileEnds.layBeforeAndAfter(
    measurables: List<Measurable>,
    canvas: IntSize,
    gap: Int,
    rtl: Boolean
): EndsLaid {
    val most = Constraints(maxWidth = (canvas.width / ENDS_SHARE).coerceAtLeast(0))

    fun measured(head: Boolean) = endsOf(measurables, head).associate {
        (it.layoutId as TileEnd).index to it.measure(most)
    }
    val heads = measured(head = true)
    val feet = measured(head = false)
    val before = heads.values.maxOfOrNull { it.width }?.let { it + gap } ?: 0
    val after = feet.values.maxOfOrNull { it.width }?.let { it + gap } ?: 0
    val width = (canvas.width - before - after).coerceAtLeast(0)
    val offset = IntOffset(if (rtl) after else before, 0)
    return EndsLaid(IntSize(width, canvas.height), offset, heads, feet, this, gap, rtl)
}

/** The parts of the layout that hold the heads, or the feet. */
private fun endsOf(
    measurables: List<Measurable>,
    head: Boolean
): List<Measurable> = measurables.filter { (it.layoutId as? TileEnd)?.head == head }

/** The most of a chart's width the ends at one side of rows take: a third. */
private const val ENDS_SHARE = 3
