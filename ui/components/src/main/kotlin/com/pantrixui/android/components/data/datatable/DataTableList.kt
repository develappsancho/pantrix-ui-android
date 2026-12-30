package com.pantrixui.android.components.data.datatable

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.common.SidewaysScroll
import com.pantrixui.android.components.data.common.scrollsSideways
import com.pantrixui.android.components.elements.scrollbar.scrollBars
import com.pantrixui.android.components.elements.skeleton.PantrixSkeletonText
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * What stands over the list a narrow table becomes: the box that chooses every record, and the names of the columns
 * the records can be ordered by, each the button it is in the table's header. The other columns' names stand in the
 * records themselves, before their values. A table that has neither a box nor an order has no strip.
 *
 * A column that is not in the list, by its `showInList`, has no name here though it sorts: a list is not ordered by
 * what it does not show.
 *
 * The box stays at the strip's start and the names scroll sideways beside it where they do not fit. A line at the
 * box's end tells that names have passed under it, as a table's does at the edge of what stays in place.
 */
@Composable
internal fun <T> ListHead(
    look: TableLook,
    columns: List<DataTableColumn<T>>,
    sort: List<DataTableSort>,
    all: ToggleableState?,
    hasRows: Boolean,
    actions: TableActions<T>
) {
    val sorting = if (actions.sort == null) emptyList() else columns.filter { it.sorts && it.showInList }
    if (all != null || sorting.isNotEmpty()) {
        val scroll = remember { SidewaysScroll() }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(look.paint.header)
                .lineAlong(look, top = false)
                .thenIf(all != null) { lineWhereNamesPass(look, scroll) },
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (all != null) SelectAll(look, all, hasRows, actions.selectAll, Modifier.width(look.boxWidth))
            if (sorting.isNotEmpty()) Names(look, sorting, sort, actions.sort, scroll, Modifier.weight(1f))
        }
    }
}

/**
 * The names the records can be ordered by, side by side in a window that scrolls sideways where they do not fit it:
 * by a drag, by a wheel turned sideways, by the bar along the strip's foot, which a mouse drags, and by the keyboard,
 * which brings the name with the focus into view. Towards an end they go on past, the names fade out under a soft
 * shade at the window's edge: it tells that there are more that way.
 *
 * The name of the column the records are ordered by is in view when the list is first shown, and so is the name of
 * a column that comes into the order, or is turned round, later. The names are moved at once, by the shorter way and
 * no further than it takes, and a column that leaves the order moves nothing.
 *
 * The window is the scroller itself, so it is Compose that brings a name with the focus into it, and it follows the
 * name while it does. A press with a mouse gives a name the focus and puts its column in the order at once: a
 * distance worked out when the focus came, as the table works one out for a cell, would be added to the move the
 * order makes, and the names would go too far.
 */
@Composable
private fun <T> Names(
    look: TableLook,
    columns: List<DataTableColumn<T>>,
    sort: List<DataTableSort>,
    onSort: ((columnKey: String) -> Unit)?,
    scroll: SidewaysScroll,
    modifier: Modifier = Modifier
) {
    val keys = columns.map { it.key }
    val answered = remember { Answered() }
    val policy = remember(scroll, keys, sort, answered) { NamesPolicy(scroll, keys, sort, answered) }
    // A mouse whose wheel turns up and down alone has no other way along the names than a thumb to drag.
    val bars = rememberSidewaysScrollBars(scroll, rows = null)
    Layout(
        content = {
            columns.forEach { column ->
                HeaderLabel(
                    look = look,
                    column = column,
                    sort = sort,
                    onSort = onSort,
                    modifier = Modifier
                        .pantrixTestTag(look.tagOf("Header", column.key))
                        .heightIn(min = look.headerMinHeight),
                    fitted = false
                )
            }
        },
        modifier = modifier
            .scrollBars(bars.first, bars.second, look.paint.ink, topRoom = 0.dp)
            .marksWhereNamesGoOn(look, scroll)
            .scrollsSideways(scroll),
        measurePolicy = policy
    )
}

/** The order the strip last brought a name into view for: what tells a new order from the one it has answered. */
private class Answered {
    var order: List<DataTableSort>? = null
}

/**
 * Lays the names out side by side, each as wide as it is written, and places them by how far the strip is scrolled,
 * which is read as they are placed: a drag moves them and measures none again.
 *
 * It is here that the strip is told how far it can go, since only here is it known how wide the names are, and here
 * that the name of a new [order] is brought into the window, before anything is placed: the list is never drawn
 * with that name out of view.
 *
 * @property keys The key of each name, in the order they stand in.
 */
private class NamesPolicy(
    private val scroll: SidewaysScroll,
    private val keys: List<String>,
    private val order: List<DataTableSort>,
    private val answered: Answered
) : MeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<Measurable>,
        constraints: Constraints
    ): MeasureResult {
        val asked = Constraints(minHeight = constraints.minHeight, maxHeight = constraints.maxHeight)
        val names = measurables.map { it.measure(asked) }
        val width = names.sumOf { it.width }
        val window = if (constraints.hasBoundedWidth) constraints.maxWidth else width
        val height = max(constraints.minHeight, names.maxOfOrNull { it.height } ?: 0)
        scroll.limitTo(range = max(0, width - window), window = window)
        // A window of no width is one that has not been given its room yet: the order is answered when it has.
        // An order that was answered already names no column again, and moves nothing.
        if (window > 0) {
            show(names, nameToShow(order.filter { it.columnKey in keys }, answered.order), window)
            answered.order = order
        }
        return layout(window, height) {
            var x = -scroll.value.roundToInt()
            names.forEach { name ->
                name.placeRelative(x, name.centredIn(height))
                x += name.width
            }
        }
    }

    /** Brings the name of the column with [key] into a window [window] pixels wide, where it is one of the names. */
    private fun show(
        names: List<Placeable>,
        key: String?,
        window: Int
    ) {
        val index = keys.indexOf(key)
        if (index >= 0) {
            // Counted from the names' start, as the strip's own number is: at the right where a row is read from
            // there.
            val start = names.take(index).sumOf { it.width } - scroll.value
            scroll.moveBy(awayFromTheWindow(start, start + names[index].width, window.toFloat()))
        }
    }
}

/**
 * The column whose name the strip brings into view when the records' order becomes [now], or null where it brings
 * none. For a strip that has answered no order yet, where [before] is null, it is the first column of the order.
 * After that it is the first column that was not in the order as it is now: one that came into it, or was turned
 * round. An order that only lost a column moves nothing: the name that was pressed is where the eye is.
 */
internal fun nameToShow(
    now: List<DataTableSort>,
    before: List<DataTableSort>?
): String? = if (before == null) now.firstOrNull()?.columnKey else now.firstOrNull { it !in before }?.columnKey

/**
 * Marks an end of the names' window that the names go on past, and leaves the one they stop at as it is: the names
 * fade out towards it, and a soft shade of the header's ink stands at the edge itself.
 *
 * A name cut at the edge tells that there are more only where the cut falls on a letter, and the fade only where
 * there is a letter to fade: the edge can fall in the room between two names. The shade is there whatever is under
 * it.
 */
private fun Modifier.marksWhereNamesGoOn(
    look: TableLook,
    scroll: SidewaysScroll
): Modifier = this
    // What is drawn is faded by what is drawn over it, and that takes a layer of its own: only while the names
    // scroll.
    .graphicsLayer {
        compositingStrategy = if (scroll.range > 0) CompositingStrategy.Offscreen else CompositingStrategy.Auto
    }
    .drawWithContent {
        drawContent()
        val fade = FADE.toPx()
        val ink = look.paint.headerInk
        val shade = ink.copy(alpha = ink.alpha * SHADE)
        val before = scroll.value > 0f
        val after = scroll.value < scroll.range
        // The names start at the right where the row is read from there.
        val fromTheLeft = layoutDirection == LayoutDirection.Ltr
        val atTheLeft = if (fromTheLeft) before else after
        val atTheRight = if (fromTheLeft) after else before
        if (atTheLeft) goesOn(edge = 0f, whole = fade, shade = shade)
        if (atTheRight) goesOn(edge = size.width, whole = size.width - fade, shade = shade)
    }

/**
 * Draws the mark of an end that what is drawn goes on past. From [whole], where it is all there, it fades to nothing
 * at the [edge]; over the half of that way nearest the edge a [shade] comes in, at its most at the edge.
 *
 * Each is drawn over the whole row: past its two ends a gradient is the colour it ends in, which keeps what is
 * drawn there as it is.
 */
private fun DrawScope.goesOn(
    edge: Float,
    whole: Float,
    shade: Color
) {
    drawRect(
        brush = Brush.horizontalGradient(listOf(Color.Black, Color.Transparent), startX = whole, endX = edge),
        blendMode = BlendMode.DstIn
    )
    drawRect(Brush.horizontalGradient(listOf(shade, Color.Transparent), startX = edge, endX = (edge + whole) / 2))
}

/**
 * Draws a line at the end of the box that stays at the strip's start while names have passed under it: it tells
 * that there is more to that side.
 */
private fun Modifier.lineWhereNamesPass(
    look: TableLook,
    scroll: SidewaysScroll
): Modifier = if (look.style.borderWidth <= 0.dp) {
    this
} else {
    drawWithContent {
        drawContent()
        if (scroll.value > 0f) lineDown(look.boxWidth.toPx(), look.paint.divider, look.style.borderWidth.toPx())
    }
}

/**
 * One record of the list: the box that chooses it, its values one under another with each column's name before
 * its own, and the button that opens it, which stands at a record's end wherever the table has it. [content] takes
 * the place of the names and values, for a screen that draws a record its own way.
 */
@Composable
internal fun <T> Record(
    look: TableLook,
    columns: List<DataTableColumn<T>>,
    row: T,
    at: RowAt,
    actions: TableActions<T>,
    detail: (@Composable (row: T) -> Unit)?,
    content: (@Composable (row: T) -> Unit)?
) {
    val open = actions.open
    val room = look.style.cellPadding
    val paint = look.paintOf(at)
    Column(modifier = Modifier.thenIf(at.lined) { lineAlong(look, top = true, between = true) }) {
        Row(
            modifier = Modifier
                .pantrixTestTag(look.tagAsWritten("Row", at.key))
                .fillMaxWidth()
                .heightIn(min = look.rowMinHeight)
                .asARow(look, at, paint, onPress = open?.let { press -> { press(row, at.key) } }),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (look.selects != null) SelectBox(look, at, actions.select, Modifier.width(look.boxWidth))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .thenIf(at.faint) { alpha(CLOSED_SHARE) }
                    .padding(
                        start = if (look.selects == null) room else 0.dp,
                        end = if (look.opens) 0.dp else room,
                        top = look.style.cellVerticalPadding,
                        bottom = look.style.cellVerticalPadding
                    ),
                verticalArrangement = Arrangement.spacedBy(LINE_GAP)
            ) {
                ProvidePantrixContentColor(paint.slots) {
                    if (content == null) {
                        val covered = columns.coveredIn(row)
                        columns.forEach { column ->
                            if (column.showInList && column.key !in covered) {
                                RecordLine(look, at, column, row, paint.quiet, merged = open != null)
                            }
                        }
                    } else {
                        content(row)
                    }
                }
            }
            if (look.opens) Expander(look, at, paint, actions.toggle, Modifier.width(look.boxWidth))
        }
        if (detail != null) {
            Detail(look, at, indent = if (look.selects == null) 0.dp else look.boxWidth) { detail(row) }
        }
    }
}

/**
 * One value of a record: the column's name, quieter and narrower, and what the row shows in that column. It is the
 * cell of the table, and has its tag, `Cell_<row>/<column>`. A screen reader reads the name and the value as one
 * thing, unless the record is one button, which holds its lines. The line of the chosen cell has a frame round it,
 * and a screen reader reads it on its own and is told that it is the chosen one.
 *
 * @param at where the record stands, and which of its cells is the chosen one.
 * @param quiet what the name is written in: the table's quiet colour, or what reads on the record's tone.
 * @param merged whether the record is one button, and its lines are read as a part of it.
 */
@Composable
private fun <T> RecordLine(
    look: TableLook,
    at: RowAt,
    column: DataTableColumn<T>,
    row: T,
    quiet: Color,
    merged: Boolean
) {
    val chosen = at.chosenColumn == column.key
    Row(
        modifier = Modifier
            .pantrixTestTag(look.tagAsWritten("Cell", "${at.key}/${column.key}"))
            .thenIf(!merged || chosen) { semantics(mergeDescendants = true) { if (chosen) selected = true } }
            // It reaches no further up and down than the room between two lines, and leaves the words there alone.
            .thenIf(chosen) { framedAround(look.paint.cellFrame, look.style.cellPadding / 2, over = LINE_GAP) },
        horizontalArrangement = Arrangement.spacedBy(look.style.cellPadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixText(
            text = column.header,
            modifier = Modifier.weight(NAME_SHARE),
            style = PantrixTheme.typography.footnote,
            color = quiet,
            maxLines = 2
        )
        Box(modifier = Modifier.weight(1f - NAME_SHARE), contentAlignment = Alignment.CenterStart) {
            column.cell(row)
        }
    }
}

/**
 * The records of a list that is waiting for its own: a few lines of blocks for each, which say once, together, that
 * the list is loading.
 */
@Composable
internal fun LoadingRecords(
    look: TableLook,
    count: Int,
    lines: Int,
    modifier: Modifier = Modifier
) {
    val loading = PantrixTheme.strings.loading
    Column(
        modifier = modifier
            .pantrixTestTag(look.tagOf("State", "loading"))
            .fillMaxWidth()
            .semantics { contentDescription = loading }
    ) {
        repeat(count) { record ->
            PantrixSkeletonText(
                lines = lines,
                modifier = Modifier
                    .thenIf(record > 0) { lineAlong(look, top = true, between = true) }
                    .fillMaxWidth()
                    .padding(look.style.cellPadding),
                contentDescription = null
            )
        }
    }
}

/** The room between two values of a record. */
private val LINE_GAP = 4.dp

/** How far from an end of the strip the names fade, where they go on past it. */
private val FADE = 24.dp

/** How much of the header's ink the shade at such an end is, at the edge itself. */
private const val SHADE = 0.16f

/** How much of a record's width a column's name takes before its value. */
private const val NAME_SHARE = 0.38f
