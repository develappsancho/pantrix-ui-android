package com.pantrixui.android.components.data.datatable

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.MultiContentMeasurePolicy
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.data.common.SidewaysScroll
import com.pantrixui.android.components.elements.divider.drawDashesAcross
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.elements.selection.rememberPartTestTagAsWritten
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * The table's own tag and the key it was given, which its parts are named in.
 *
 * @property table The table's tag, which its parts are named in.
 * @property key The table's own key, or null where it has none.
 */
@Immutable
internal data class TableTags(
    val table: String?,
    val key: String?
)

/**
 * What kind of table this is: what is drawn around its rows, and which boxes a row has.
 *
 * @property selects How the rows are chosen, or null for a table whose rows are not.
 * @property opens Whether a row has a button that opens what belongs to it.
 */
@Immutable
internal data class TableKind(
    val variant: DataTableVariant,
    val striped: Boolean,
    val selects: DataTableSelection?,
    val opens: Boolean
)

/**
 * What every part of a table is drawn with, and which boxes a row has before its first column and after its last.
 *
 * @property headerType What the columns' names are written in.
 * @property sortedHeaderType What the name of a column the rows are in the order of is written in.
 * @param target Android's touch target: the least a box is wide, and a row that holds one is tall.
 */
@Immutable
internal class TableLook(
    val style: DataTableStyle,
    val paint: DataTablePaint,
    private val kind: TableKind,
    val headerType: TextStyle,
    val sortedHeaderType: TextStyle,
    private val tags: TableTags,
    target: Dp
) {
    val variant: DataTableVariant get() = kind.variant
    val striped: Boolean get() = kind.striped

    /** How the rows are chosen, or null for a table whose rows are not. */
    val selects: DataTableSelection? get() = kind.selects

    /** Whether a row has a button that opens what belongs to it. */
    val opens: Boolean get() = kind.opens

    /** Whether that button stands after the last column: at the row's end unless the style says the start. */
    val opensAtEnd: Boolean = kind.opens && style.expander != DataTableExpander.Start

    /** How wide the box that chooses a row is, and the one that opens it: room for a finger. */
    val boxWidth: Dp = max(target, BOX_LEAST)

    /**
     * The room at each of the table's sides besides the cells' own: what the style's `edgePadding` asks past the
     * `cellPadding` the cells nearest the sides have already, or less than nothing where it asks for less than that.
     */
    val edge: Dp = style.edgePadding.takeOrElse { style.cellPadding } - style.cellPadding

    /** The least height of a row: the style's, and the touch target where a row holds a box. */
    val rowMinHeight: Dp = if (selects != null || opens) max(style.rowMinHeight, target) else style.rowMinHeight

    /** The least height of a group's heading: the style's, or a row's by the style where it gives none. */
    val groupMinHeight: Dp = style.groupMinHeight.takeOrElse { style.rowMinHeight }

    /** The same of the header, which holds a box where many rows can be chosen. */
    val headerMinHeight: Dp = if (selects == DataTableSelection.Multiple) {
        max(style.headerMinHeight, target)
    } else {
        style.headerMinHeight
    }

    /** How many boxes a row has before its first column: the one that chooses it, and the one that opens it there. */
    val startBoxes: Int = (if (selects != null) 1 else 0) + (if (opens && !opensAtEnd) 1 else 0)

    /** How many it has after its last column: the one that opens it, where that stands at the row's end. */
    val endBoxes: Int = if (opensAtEnd) 1 else 0

    /** How many boxes a row has in all. */
    val boxes: Int get() = startBoxes + endBoxes

    /** The tag of a part named by a developer's key: a column's header. */
    @Composable
    fun tagOf(
        part: String,
        key: String
    ): String? = rememberPartTestTag(tags.table, tags.key, part = part, key = key)

    /** The tag of a part named by the data's own key, which is kept as it is written: a row. */
    @Composable
    fun tagAsWritten(
        part: String,
        key: String
    ): String? = rememberPartTestTagAsWritten(tags.table, tags.key, part = part, key = key)
}

/**
 * A table at one width: its columns, where each of them stands, and how far they are scrolled.
 *
 * @property columns The columns as the caller gave them. A row draws them in the order of [geometry].
 */
@Immutable
internal class TableFrame<T>(
    val look: TableLook,
    val columns: List<DataTableColumn<T>>,
    val geometry: TableGeometry,
    val scroll: SidewaysScroll,
    val start: List<PlacedColumn> = geometry.of(Zone.Start),
    val middle: List<PlacedColumn> = geometry.of(Zone.Middle),
    val end: List<PlacedColumn> = geometry.of(Zone.End)
) {
    private val byKey: Map<String, IndexedValue<DataTableColumn<T>>> = columns.withIndex().associateBy { it.value.key }

    /** How many columns each column's cell stands across in [row], for the columns whose cell there spans more. */
    fun spansOf(row: T): Map<String, Int> = columns.mapNotNull { column ->
        column.span?.invoke(row)?.takeIf { it > 1 }?.let { column.key to it }
    }.toMap()

    /**
     * This frame for a row whose cells stand across [spans]: each spanning column as wide as the ones it covers in its
     * part of the row, and the ones it covers gone. The frame itself where nothing spans.
     */
    fun spanned(spans: Map<String, Int>): TableFrame<T> = if (spans.isEmpty()) {
        this
    } else {
        TableFrame(look, columns, geometry, scroll, start.spanned(spans), middle.spanned(spans), end.spanned(spans))
    }

    /** The column that stands at [placed]. */
    fun column(placed: PlacedColumn): DataTableColumn<T> = byKey.getValue(placed.key).value

    /** Where the column at [placed] is among the columns as the caller gave them: what a screen reader counts by. */
    fun indexOf(placed: PlacedColumn): Int = byKey.getValue(placed.key).index
}

/**
 * One row of a table, or its header: the boxes, the columns that stay at the start, the ones that scroll in a
 * window of their own, the ones that stay at the end, and the box after them. Each column is as wide as the
 * table's [TableFrame] says, and the row is as tall as the tallest thing in it and no lower than [minHeight].
 *
 * The columns that scroll are placed by how far the table is scrolled, which is read as they are placed: a drag
 * moves them and builds nothing again.
 *
 * @param boxes what stands before the first column: as many things as [TableLook.startBoxes].
 * @param endBoxes what stands after the last column: as many things as [TableLook.endBoxes].
 * @param cell what stands in a column: one thing for each.
 */
@Composable
internal fun TableRow(
    frame: TableFrame<*>,
    minHeight: Dp,
    modifier: Modifier = Modifier,
    boxes: @Composable () -> Unit,
    endBoxes: @Composable () -> Unit,
    cell: @Composable (PlacedColumn) -> Unit
) {
    val least = with(LocalDensity.current) { minHeight.roundToPx() }
    val policy = remember(frame, least) { RowPolicy(frame, least) }
    Layout(
        contents = listOf(
            boxes,
            { frame.start.forEach { cell(it) } },
            { Scrolled(frame, cell) },
            { frame.end.forEach { cell(it) } },
            endBoxes
        ),
        modifier = modifier.linesDown(frame),
        measurePolicy = policy
    )
}

/** Lays a row out: what stays at its two edges first, and the window of the columns that scroll as tall as that. */
private class RowPolicy(
    private val frame: TableFrame<*>,
    private val least: Int
) : MultiContentMeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<List<Measurable>>,
        constraints: Constraints
    ): MeasureResult {
        val geometry = frame.geometry
        val boxNodes = measurables[BOXES]
        val boxWidth = if (boxNodes.isEmpty()) 0 else geometry.controls / boxNodes.size
        val boxes = boxNodes.map { it.measure(Constraints.fixedWidth(boxWidth)) }
        val lastNodes = measurables[AT_LAST]
        val lastWidth = if (lastNodes.isEmpty()) 0 else geometry.endControls / lastNodes.size
        val lasts = lastNodes.map { it.measure(Constraints.fixedWidth(lastWidth)) }
        val starts = measurables[AT_START].mapIndexed { index, node ->
            node.measure(cellOf(frame.start[index].width, least))
        }
        val ends = measurables[AT_END].mapIndexed { index, node ->
            node.measure(cellOf(frame.end[index].width, least))
        }
        // The window is told the height of what stands beside it, so that the row is measured once.
        val beside = max(least, (boxes + starts + ends + lasts).maxOfOrNull { it.height } ?: 0)
        val middle = measurables[WINDOW].first().measure(cellOf(geometry.middleViewport, beside))
        val height = max(beside, middle.height)
        return layout(geometry.viewport, height) {
            boxes.forEachIndexed { index, box ->
                box.placeRelative(geometry.edge + index * boxWidth, box.centredIn(height))
            }
            starts.forEachIndexed { index, cell -> cell.placeRelative(frame.start[index].x, cell.centredIn(height)) }
            middle.placeRelative(geometry.startWidth, 0)
            val endsAt = geometry.viewport - geometry.endWidth
            ends.forEachIndexed { index, cell ->
                cell.placeRelative(endsAt + frame.end[index].x, cell.centredIn(height))
            }
            val lastAt = geometry.viewport - geometry.endControls - geometry.edge
            lasts.forEachIndexed { index, box -> box.placeRelative(lastAt + index * lastWidth, box.centredIn(height)) }
        }
    }
}

/**
 * The window the columns that scroll are seen through: as wide as what the pinned columns leave, and it cuts what is
 * drawn and what is pressed to that. A cell that takes the focus outside it is scrolled into it.
 */
@Composable
private fun Scrolled(
    frame: TableFrame<*>,
    cell: @Composable (PlacedColumn) -> Unit
) {
    val columns = frame.middle
    val scroll = frame.scroll
    Layout(
        content = { columns.forEach { cell(it) } },
        modifier = Modifier.clipToBounds().sidewaysIntoView(scroll).linesBetween(frame)
    ) { measurables, constraints ->
        val cells = measurables.mapIndexed { index, node ->
            node.measure(cellOf(columns[index].width, constraints.minHeight))
        }
        val height = max(constraints.minHeight, cells.maxOfOrNull { it.height } ?: 0)
        layout(constraints.maxWidth, height) {
            // Read here and not as the row is measured: scrolling places the cells again and measures none.
            val gone = scroll.value.roundToInt()
            cells.forEachIndexed { index, placeable ->
                placeable.placeRelative(columns[index].x - gone, placeable.centredIn(height))
            }
        }
    }
}

/** These columns of one part of a row with each spanning one as wide as the ones it covers, and those left out. */
private fun List<PlacedColumn>.spanned(spans: Map<String, Int>): List<PlacedColumn> {
    val placed = mutableListOf<PlacedColumn>()
    var index = 0
    while (index < size) {
        val first = this[index]
        val across = (spans[first.key] ?: 1).coerceIn(1, size - index)
        val last = this[index + across - 1]
        placed += if (across == 1) first else first.copy(width = last.x + last.width - first.x)
        index += across
    }
    return placed
}

/** The keys of the columns whose cells in [row] are covered by a cell before them that spans them. */
internal fun <T> List<DataTableColumn<T>>.coveredIn(row: T): Set<String> {
    val covered = mutableSetOf<String>()
    forEachIndexed { index, column ->
        val across = column.span?.invoke(row) ?: 1
        for (next in index + 1 until minOf(size, index + across)) covered += this[next].key
    }
    return covered
}

/** The least width of the box that chooses a row and of the one that opens it. */
private val BOX_LEAST = 40.dp

/** Where each part of a row is among what the row is given to lay out. */
private const val BOXES = 0
private const val AT_START = 1
private const val WINDOW = 2
private const val AT_END = 3
private const val AT_LAST = 4

/** What a cell is measured in: as wide as its column, and no lower than the row. */
private fun cellOf(
    width: Int,
    minHeight: Int
): Constraints = Constraints(minWidth = width, maxWidth = width, minHeight = minHeight)

internal fun Placeable.centredIn(height: Int): Int = (height - this.height) / 2

/** Draws the lines down a row that stand outside the columns that scroll: [TableGeometry.linesDown]. */
private fun Modifier.linesDown(frame: TableFrame<*>): Modifier {
    val look = frame.look
    return if (look.style.borderWidth <= 0.dp) {
        this
    } else {
        drawWithContent {
            drawContent()
            val stroke = look.style.borderWidth.toPx()
            val grid = look.variant == DataTableVariant.Grid
            frame.geometry.linesDown(grid, gone = frame.scroll.value).forEach { x ->
                lineDown(x.toFloat(), look.paint.divider, stroke)
            }
        }
    }
}

/**
 * Draws a grid's lines between the columns that scroll, which move with them. The last column's line is the edge of
 * what stands after it, or the table's own, unless the columns end short of their window.
 */
private fun Modifier.linesBetween(frame: TableFrame<*>): Modifier {
    val look = frame.look
    return if (look.variant != DataTableVariant.Grid || look.style.borderWidth <= 0.dp) {
        this
    } else {
        drawBehind {
            val stroke = look.style.borderWidth.toPx()
            val gone = frame.scroll.value.roundToInt()
            val short = frame.geometry.middleWidth < frame.geometry.middleViewport
            frame.middle.forEachIndexed { index, column ->
                if (index < frame.middle.lastIndex || short) {
                    lineDown((column.x + column.width - gone).toFloat(), look.paint.divider, stroke)
                }
            }
        }
    }
}

/** A line down the row that ends [x] pixels from the row's start, which is at the right where it is read from there. */
internal fun DrawScope.lineDown(
    x: Float,
    color: Color,
    stroke: Float
) {
    val left = if (layoutDirection == LayoutDirection.Ltr) x - stroke else size.width - x
    drawRect(color, Offset(left, 0f), Size(stroke, size.height))
}

/**
 * A line along the row's top, between it and the row before, or along its foot. A line [between] two rows is broken
 * into the style's `rowDash` where it has one.
 */
internal fun Modifier.lineAlong(
    look: TableLook,
    top: Boolean,
    between: Boolean = false
): Modifier = if (look.style.borderWidth <= 0.dp) {
    this
} else {
    drawWithContent {
        drawContent()
        val stroke = look.style.borderWidth.toPx()
        val y = if (top) 0f else size.height - stroke
        val dash = look.style.rowDash?.takeIf { between }
        if (dash == null) {
            drawRect(look.paint.divider, Offset(0f, y), Size(size.width, stroke))
        } else {
            drawDashesAcross(look.paint.divider, dash, top = y, stroke = stroke)
        }
    }
}

/** Where what a cell shows stands in it: at the column's side, and half way down the row. */
internal fun Alignment.Horizontal.inACell(): Alignment = when (this) {
    Alignment.End -> Alignment.CenterEnd
    Alignment.CenterHorizontally -> Alignment.Center
    else -> Alignment.CenterStart
}
