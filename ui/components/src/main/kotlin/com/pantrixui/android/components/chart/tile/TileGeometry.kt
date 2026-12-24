package com.pantrixui.android.components.chart.tile

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.PlacedWords
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.Swatch
import com.pantrixui.android.components.chart.common.patternOf
import com.pantrixui.android.components.chart.common.shortenedTo
import kotlin.math.roundToInt

/**
 * One rectangle of a chart that is made of rectangles: a cell of a heatmap, a tile of a treemap, a stage of a
 * funnel, a node of a sankey, a task of a Gantt chart.
 *
 * @property index Which of the chart's values it is of, as the chart counts them.
 * @property rect Where it is, in the plot's pixels: what a pointer is on, and what an arrow goes by.
 * @property color What it is filled with.
 * @property lines What is written in it, a line each, where it has room for any.
 * @property outline The corners of the shape it is drawn as, one after another around it, where that is another
 *   than its rectangle: the stage of a funnel, which narrows. Empty for one that is drawn as its rectangle.
 * @property shape The rectangle it is drawn as, where that is smaller than what it is pointed at by: a task of a
 *   Gantt chart is pointed at by its whole row, and drawn as a bar in it. Null for one drawn as its rectangle.
 * @property share How much of it, from where lines start, is drawn in its full colour, nought to one, the rest
 *   fainter: the part of a task that is done.
 * @property foot The side it stands on, whose corners are square while the others are rounded: a funnel's standing
 *   bar. Null for one rounded at every corner.
 * @property round Whether its corners are rounded at all: a standing bar with a mark standing on it, a funnel's loss
 *   over its stage, is square, and the mark is rounded in its place.
 */
@Immutable
@Suppress("LongParameterList") // A rectangle's parts, each but three with a default: a chart gives those it has.
internal class Tile(
    val index: Int,
    val rect: Rect,
    val color: Color,
    val lines: List<String> = emptyList(),
    val outline: List<Offset> = emptyList(),
    val shape: Rect? = null,
    val share: Float = 1f,
    val foot: TileFoot? = null,
    val round: Boolean = true
) {
    /** What is drawn of it, and what its ring lies in and its tooltip stands by: its shape, or its rectangle. */
    val drawn: Rect get() = shape ?: rect

    /** From where to where across it is drawn: its outline, where it has one, may lie in a part of its rectangle. */
    val drawnAcross: ClosedFloatingPointRange<Float>
        get() = if (outline.isEmpty()) drawn.left..drawn.right else outline.minOf { it.x }..outline.maxOf { it.x }

    /**
     * The shape it is drawn in: its outline, where it has one, or what is drawn of it with corners of [radius]. Its
     * texture is cut to it, and what is written in it stands on a patch no larger than it.
     */
    fun shapeOf(radius: Float): Path = Path().apply {
        if (outline.isEmpty()) {
            addRoundRect(roundedAwayFrom(drawn, foot, CornerRadius(if (round) radius else 0f)))
        } else {
            outline.forEachIndexed { place, corner ->
                if (place == 0) moveTo(corner.x, corner.y) else lineTo(corner.x, corner.y)
            }
            close()
        }
    }
}

/** The side a rectangle stands on: the chart's bottom, or its left or its right. */
internal enum class TileFoot {
    Bottom,
    Left,
    Right
}

/** [rect] with [round] corners, square where it stands on its [foot]. */
internal fun roundedAwayFrom(
    rect: Rect,
    foot: TileFoot?,
    round: CornerRadius
): RoundRect = RoundRect(
    rect = rect,
    topLeft = if (foot == TileFoot.Left) CornerRadius.Zero else round,
    topRight = if (foot == TileFoot.Right) CornerRadius.Zero else round,
    bottomRight = if (foot == TileFoot.Bottom || foot == TileFoot.Right) CornerRadius.Zero else round,
    bottomLeft = if (foot == TileFoot.Bottom || foot == TileFoot.Left) CornerRadius.Zero else round
)

/**
 * A line of a chart of rectangles, from a point to another: a mark of a Gantt chart's time, drawn up the chart.
 *
 * @property over Whether it is drawn over the rectangles, stronger than the lines under them: the moment a Gantt
 *   chart is read at.
 * @property axis Whether it is the line the rectangles stand on, drawn over them in the axis' colour: a funnel's
 *   standing bars'.
 */
@Immutable
internal class TileRule(
    val from: Offset,
    val to: Offset,
    val over: Boolean,
    val axis: Boolean = false
)

/**
 * A band that leads from one rectangle of a chart to another: a flow of a sankey.
 *
 * @property from The value whose rectangle it leaves.
 * @property to The value whose rectangle it reaches.
 * @property start The top of its end where it leaves: its foot there is [width] under it.
 * @property end The top of its end where it arrives.
 * @property width How wide it is, from its top to its foot.
 * @property color What it is drawn in, before it is made fainter than the rectangles.
 * @property index The value it stands for, as the chart counts its values, where a pointer points at it by itself:
 *   -1 where none does.
 * @property by The columns it goes past on its way, each as the stretch of its top across that column: it lies level
 *   there, beside the column's rectangles, and bends between.
 */
@Immutable
@Suppress("LongParameterList") // Its ends, how wide it is and in what, what it stands for, and what it goes past.
internal class Ribbon(
    val from: Int,
    val to: Int,
    val start: Offset,
    val end: Offset,
    val width: Float,
    val color: Color,
    val index: Int = NONE,
    val by: List<Pair<Offset, Offset>> = emptyList()
) {
    /** Its bends, one after another: from its start, or the end of a level stretch, to the next of those or its end. */
    val bends: List<RibbonBend> by lazy(LazyThreadSafetyMode.NONE) {
        val ends = listOf(start) + by.flatMap { (enters, leaves) -> listOf(enters, leaves) } + end
        ends.chunked(2) { (from, to) -> RibbonBend(from, to) }
    }

    /**
     * Halfway between its two ends, counted in the columns it crosses: where its middle is across, and how far down its
     * top is there.
     */
    val middle: Offset
        get() = if (by.size % 2 == 0) {
            bends[by.size / 2].topAt(HALF)
        } else {
            by[by.size / 2].let { (enters, leaves) -> (enters + leaves) / 2f }
        }

    /** Whether [at] is on the band: between its two ends, and between its top and its foot there. */
    fun holds(at: Offset): Boolean {
        val level = by.firstOrNull { (enters, leaves) -> at.x in minOf(enters.x, leaves.x)..maxOf(enters.x, leaves.x) }
        val top = level?.first?.y ?: bends.firstNotNullOfOrNull { it.topOver(at.x) }
        return top != null && at.y >= top && at.y <= top + width
    }
}

/**
 * A bend of a [Ribbon]: its top from [start] to [end], a curve that leaves the one level and arrives at the other,
 * halfway between them.
 */
@Immutable
internal class RibbonBend(
    val start: Offset,
    val end: Offset
) {
    /**
     * How far down its top is at [x] across, or null where it does not reach there: it bends as it is drawn, so that
     * its top is found where it is at that place.
     */
    fun topOver(x: Float): Float? {
        val (near, far) = minOf(start.x, end.x) to maxOf(start.x, end.x)
        if (x < near || x > far || near == far) return null
        // The top's way across only goes one way: the place along it that is at [x], found by halving.
        var low = 0f
        var high = 1f
        repeat(HALVINGS) {
            val mid = (low + high) / 2f
            val ahead = (topAt(mid).x - x) * (end.x - start.x) > 0f
            if (ahead) high = mid else low = mid
        }
        return topAt((low + high) / 2f).y
    }

    /** The point of its top [along] of the way from its start to its end: as the band is drawn, a cubic curve. */
    fun topAt(along: Float): Offset {
        val back = 1f - along
        val halfway = (start.x + end.x) / 2f
        val x = back * back * back * start.x + BEND * back * back * along * halfway +
            BEND * back * along * along * halfway + along * along * along * end.x
        val y = back * back * back * start.y + BEND * back * back * along * start.y +
            BEND * back * along * along * end.y + along * along * along * end.y
        return Offset(x, y)
    }
}

/** The weight of each of the two points a cubic curve bends towards. */
private const val BEND = 3f

/**
 * Where everything of a chart of rectangles is, in the box it has under or beside its legend.
 *
 * @property tiles The rectangles a reader points at, in the order the chart goes through them: Home is the first
 *   of them and End the last.
 * @property blanks The rectangles that stand for no value: the cells of a heatmap that nothing fills. They are
 *   drawn, and not pointed at.
 * @property words What is written about the rectangles: the names along a heatmap's sides, a group's name over its
 *   tiles.
 * @property plated Whether what is written about the rectangles is written on a plate of the tooltip's fill: words
 *   that can lie over a band of any colour, as a sankey's names do.
 * @property centred Whether what is written in a rectangle stands in its middle, and not at its top where lines
 *   start.
 * @property ribbons The bands that lead from one rectangle to another, drawn under them: a sankey's flows.
 * @property rules The lines drawn up or across the chart, under the rectangles or over them.
 * @property shades The stretches of the chart drawn faint under everything else: a Gantt chart's weekends.
 * @property marks The shapes that stand for no value and are drawn with the rectangles: a Gantt chart's groups.
 * @property arrows The arrows from one rectangle to another, drawn over them: a Gantt chart's tasks to those that
 *   follow them.
 * @property window The box a part of the chart is in view in, where the chart can be looked at closer: a Gantt
 *   chart's time.
 */
@Immutable
@Suppress("LongParameterList") // Each kind of thing a chart of rectangles draws; a chart gives those it has.
internal class TileGeometry(
    val tiles: List<Tile>,
    val blanks: List<Rect> = emptyList(),
    val words: List<PlacedWords> = emptyList(),
    val plated: Boolean = false,
    val centred: Boolean = true,
    val ribbons: List<Ribbon> = emptyList(),
    val rules: List<TileRule> = emptyList(),
    val shades: List<Rect> = emptyList(),
    val marks: List<TileMark> = emptyList(),
    val arrows: List<TileArrow> = emptyList(),
    val window: TileWindow? = null
) {
    /** The rectangle of the value [index], or null where it has none. */
    fun of(index: Int): Tile? = tiles.firstOrNull { it.index == index }

    /** The value whose rectangle a pointer at [at] is on, or -1 where it is on none. */
    fun tileAt(at: Offset): Int = tiles.firstOrNull { it.rect.contains(at) }?.index ?: NONE

    /**
     * The value a pointer at [at] points at: the rectangle it is on, and off them all the band it is on, of those
     * that stand for a value of their own; the one drawn last of two that lie over each other. -1 where it is on none.
     */
    fun valueAt(at: Offset): Int = tileAt(at).takeIf { it >= 0 }
        ?: ribbons.lastOrNull { it.index != NONE && it.holds(at) }?.index
        ?: NONE

    /**
     * What the tooltip of the value [index] stands by: its rectangle, or for a band that stands for a value of its
     * own, a rectangle a pixel wide across the band's middle, as tall as the band is wide. Null where it has neither.
     */
    fun anchorOf(index: Int): Tile? = of(index) ?: ribbons.firstOrNull { it.index == index && index != NONE }?.let {
        val middle = it.middle
        Tile(index, Rect(middle.x - HALF_A_PIXEL, middle.y, middle.x + HALF_A_PIXEL, middle.y + it.width), it.color)
    }

    /**
     * The value an arrow goes to from the value [index]: [across] one to the right or one to the left, or [down]
     * one down or one up. It is the nearest rectangle that way of those that lie beside the one it comes from,
     * and of two as near the one that lies beside more of it; where there is none that way, the arrow stays. From
     * no value, which is -1, an arrow to the right or down goes to the first and one to the left or up to the
     * last. -1 in a chart with no rectangles.
     */
    fun next(
        index: Int,
        across: Int,
        down: Int
    ): Int {
        val from = of(index)?.rect
        val ends = if (across + down > 0) tiles.firstOrNull() else tiles.lastOrNull()
        if (from == null) return ends?.index ?: NONE
        return tiles
            .filter { it.index != index && from.gapTo(it.rect, across, down) >= -HALF_A_PIXEL }
            .filter { from.besideOf(it.rect, sideways = across != 0) > 0f }
            .minWithOrNull(
                compareBy<Tile> { from.gapTo(it.rect, across, down) }
                    .thenByDescending { from.besideOf(it.rect, sideways = across != 0) }
            )
            ?.index
            ?: index
    }
}

/** How far [other] is from this rectangle the way an arrow goes: under nought where it does not lie that way. */
private fun Rect.gapTo(
    other: Rect,
    across: Int,
    down: Int
): Float = when {
    across > 0 -> other.left - right
    across < 0 -> left - other.right
    down > 0 -> other.top - bottom
    else -> top - other.bottom
}

/**
 * How much of this rectangle [other] lies beside: of its height for an arrow that goes [sideways], and of its
 * width for one that goes up or down. Nought or less where it lies beside none of it.
 */
private fun Rect.besideOf(
    other: Rect,
    sideways: Boolean
): Float = if (sideways) {
    minOf(bottom, other.bottom) - maxOf(top, other.top)
} else {
    minOf(right, other.right) - maxOf(left, other.left)
}

/**
 * Where the tooltip of a rectangle stands in the plot's box, which is [canvas] large, for a card of the size
 * [tooltip]: over the rectangle [by], a [gap] above it with its middle over the rectangle's, or a gap under it
 * where the box has no room above. A rectangle that leaves no room over it or under it has the card on itself, a
 * gap over its foot: what a rectangle has written in it is at its top, its name and its value, and stays in sight.
 * Either way the card stays inside the box.
 */
internal fun tileTooltipAt(
    tooltip: IntSize,
    by: Rect,
    gap: Int,
    canvas: IntSize
): IntOffset {
    val above = by.top - gap - tooltip.height
    val under = by.bottom + gap
    val y = when {
        above >= 0f -> above
        under + tooltip.height <= canvas.height -> under
        else -> maxOf(by.bottom - gap - tooltip.height, by.top + gap)
    }
    val furthest = (canvas.width - tooltip.width).coerceAtLeast(0)
    val lowest = (canvas.height - tooltip.height).coerceAtLeast(0)
    val x = by.center.x - tooltip.width / 2f
    return IntOffset(x.roundToInt().coerceIn(0, furthest), y.roundToInt().coerceIn(0, lowest))
}

/**
 * Where the tooltip of [by] stands in the plot's box, which is [canvas] large, for a card of the size [tooltip].
 *
 * A rectangle has the card over it or under it, as [tileTooltipAt] says: over or under what is drawn of it, which
 * for a task of a Gantt chart is its bar and not its row, and for a stage of a funnel its shape. Two kinds have it
 * beside them instead, a [gap] away and halfway up. One is drawn in a shape of its own, narrower than its rectangle:
 * the card stands past where the shape ends, so that beside a stage of a funnel it covers no other stage. A stage as
 * wide as its row, as one of a funnel on its side is, has it over or under its shape, in its row. The other is
 * narrower than the card and leaves it no room over it or under it, as a tall node of a sankey does: the card would
 * stand on the very thing it tells of.
 *
 * Beside is at the side lines go on to, or at the other where that side has no room. Where the box has room at
 * neither, the card stands as it does by a rectangle.
 */
internal fun tooltipBy(
    tooltip: IntSize,
    by: Tile,
    gap: Int,
    canvas: IntSize,
    rtl: Boolean
): IntOffset {
    val rect = by.drawn
    // What is drawn reaches as far as a shape of its own does, by its corners.
    val box = by.outline.takeIf { it.isNotEmpty() }?.let { corners ->
        Rect(corners.minOf { it.x }, corners.minOf { it.y }, corners.maxOf { it.x }, corners.maxOf { it.y })
    } ?: rect
    val clear = box.top - gap - tooltip.height >= 0f || box.bottom + gap + tooltip.height <= canvas.height
    val aside = (by.outline.isNotEmpty() && box.width < rect.width) || (!clear && box.width < tooltip.width)
    val after = (box.right + gap).roundToInt()
    val before = (box.left - gap - tooltip.width).roundToInt()
    val beside = listOf(if (rtl) before else after, if (rtl) after else before)
        .firstOrNull { aside && it >= 0 && it + tooltip.width <= canvas.width }
    val lowest = (canvas.height - tooltip.height).coerceAtLeast(0)
    return if (beside != null) {
        IntOffset(beside, (box.center.y - tooltip.height / 2f).roundToInt().coerceIn(0, lowest))
    } else {
        tileTooltipAt(tooltip, box, gap, canvas)
    }
}

/** Where a chart of rectangles was last laid out: what the drawing, the pointer and the keys go by. */
@Stable
internal class TileHolder {
    var geometry: TileGeometry? by mutableStateOf(null)

    /** How large the box the rectangles were laid out in is. */
    var box: IntSize = IntSize.Zero
}

/**
 * What a chart's rectangles are laid out by, besides the chart itself.
 *
 * @property measure How much room a piece of the chart's writing takes.
 * @property gap Between two rectangles, in pixels.
 * @property labelGap Between the rectangles and what is written beside them and under them, in pixels.
 * @property pad Between a rectangle's sides and what is written in it, in pixels.
 * @property rtl Whether the chart is laid out from the right.
 */
@Immutable
internal class TileRoom(
    val measure: (String) -> IntSize,
    val gap: Float,
    val labelGap: Float,
    val pad: Float,
    val rtl: Boolean
) {
    /** How tall a line of the chart's writing is. */
    val line: Float get() = measure(A_DIGIT).height.toFloat()

    /** How wide [text] is written. */
    fun wide(text: String): Float = measure(text).width.toFloat()

    /**
     * [text] as it is written [across] a room: itself where it fits, and otherwise as many of its first letters as
     * fit with three dots after them, never half of a letter that is written with two. Null where not one letter
     * fits. A tooltip and a screen reader have the whole of it.
     */
    fun shortened(
        text: String,
        across: Float
    ): String? = shortenedTo(text, across, ::wide)
}

/**
 * A chart of rectangles as its parts are asked for: what lays its rectangles out, and what each value is to a
 * tooltip, a press, a selection and a screen reader.
 */
@Stable
internal interface TileParts {
    /** The style, the colours and the tag. */
    val look: ChartLook

    /** The values that have a rectangle, as the chart counts them, in the order a screen reader goes through them. */
    val indexes: List<Int>

    /** Lays the chart out in a box of [size]. */
    fun lay(
        size: IntSize,
        room: TileRoom
    ): TileGeometry

    /** The value [index] as it is handed to a tooltip and to a press. Null where it has no rectangle. */
    fun pointAt(index: Int): ChartPoint?

    /** The texture of the value [index]'s rectangle: none, unless the chart says. */
    fun patternOf(index: Int): ChartPattern = ChartPattern.None

    /**
     * The rows of the tooltip of the value [index]: the value itself, and after it what else the chart has to say
     * of it, as a sankey says where a node's flows come from and go to.
     */
    fun rowsOf(index: Int): List<ChartPoint> = listOfNotNull(pointAt(index))

    /**
     * The sample of the tooltip's [row] at [place] among the rows: the texture of the rectangle of what the row is
     * of, by its `series`, as a node's own and for a flow the node it leaves.
     */
    fun swatchOf(
        row: ChartPoint,
        place: Int
    ): Swatch {
        val of = indexOf(ChartSelection(row.series))
        return Swatch(patch = true, pattern = if (of >= 0) patternOf(of) else ChartPattern.None)
    }

    /** The heading of the tooltip of the value [index], where it has one. */
    fun headingOf(index: Int): String?

    /** What the value [index] is to a screen reader. */
    fun said(index: Int): String?

    /** What a press on the value [index] is reported by: a key or a number, and nothing of the value. */
    fun reported(index: Int): String

    /** The selection that points at the value [index]. */
    fun selectionOf(index: Int): ChartSelection

    /** The value [selection] points at, or -1 where it points at none of this chart's. */
    fun indexOf(selection: ChartSelection?): Int
}

/**
 * The box a part of a chart is in view in, where the chart can be looked at closer: what the wheel, the fingers and
 * the drag of a mouse go by.
 *
 * @property box Where the part lies across: a Gantt chart's time, from its start to its end, up all its rows.
 * @property cut Whether what is drawn is cut at the box's two sides, as it is while a part is in view: all of it
 *   is drawn whole, a diamond at its very end too.
 * @property said The part in view as it is said, from its start to its end: null while all of the chart is in view.
 */
@Immutable
internal class TileWindow(
    val box: Rect,
    val cut: Boolean,
    val said: String? = null
) {
    /** Whether anything of [tile] is in view: all that the chart has is, but where a part of it is cut out. */
    fun shows(tile: Tile): Boolean {
        val across = tile.drawnAcross
        return !cut || (across.start <= box.right && across.endInclusive >= box.left)
    }
}

/** What a line of the chart's writing is as tall as. */
private const val A_DIGIT = "0"

/** What a pointer that is on no rectangle is told its value is. */
internal const val NONE = -1

/** How far two rectangles that touch may lie on one another by what rounding to pixels leaves. */
private const val HALF_A_PIXEL = 0.5f

/** Halfway along a band. */
private const val HALF = 0.5f

/** How many times the place along a band's top is halved to find it at a pointer's: to a millionth of the way. */
private const val HALVINGS = 20
