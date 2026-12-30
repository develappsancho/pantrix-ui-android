package com.pantrixui.android.components.data.datatable

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.LayoutModifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.rememberLead
import com.pantrixui.android.components.data.common.scrolledByKeys
import com.pantrixui.android.components.data.common.scrollsSideways
import com.pantrixui.android.components.elements.scrollbar.SCROLLBAR_ROOM
import com.pantrixui.android.components.elements.scrollbar.scrollBars
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import com.pantrixui.android.foundation.token.style.toShape

/**
 * Rows of records in columns: a header that orders them, boxes that choose them, rows that open, columns that stay
 * in place while the others scroll, and a list of records where there is no room for a table.
 *
 * ```
 * var sort by remember { mutableStateOf(listOf(DataTableSort("total", descending = true))) }
 * var chosen by remember { mutableStateOf(emptySet<String>()) }
 * val columns = remember {
 *     listOf(
 *         DataTableColumn.text<Order>(key = "customer", header = customer, sortable = true) { it.customer },
 *         DataTableColumn.text(key = "total", header = total, alignment = Alignment.End, sortable = true) { it.total }
 *     )
 * }
 * PantrixDataTable(
 *     rows = remember(orders, sort) { orders.sortedWith(sort.comparator(columns)) },
 *     columns = columns,
 *     rowKey = { it.id },
 *     sort = sort,
 *     onSortChange = { sort = it },
 *     selected = chosen,
 *     onSelectionChange = { chosen = it },
 *     tagKey = "orders"
 * )
 * ```
 *
 * **The rows are the caller's.** The table shows [rows] in the order they are given and changes nothing by itself:
 * a press on a header asks for an order with [onSortChange], a box for a choice with [onSelectionChange], a chevron
 * for a row to be opened with [onExpandedChange]. That is what lets one table show rows a screen holds and orders
 * itself, with [comparator][List.comparator], and rows a server orders and sends a page at a time. The rows given
 * are the page: the box in the header chooses those, and keeps what was chosen on other pages.
 *
 * **Columns.** A [DataTableColumn] says how wide it is, or shares what is left. Where the columns do not fit at
 * their least widths the table scrolls sideways: by a drag, and by the keyboard, which brings the cell with the
 * focus into view. A column pinned to an edge stays there while the others pass under it. The end of a resizable
 * column's header is moved with the arrow keys once Tab has come to it, and a screen reader sets its width. Which
 * columns there are, and in which order, is the list itself: a screen that lets its reader hide a column or move one
 * gives the table another list.
 *
 * **Height.** A table told no height is as tall as its rows and builds them all: that is for a page of rows, in a
 * screen that scrolls, and its header goes up with the page as the rows do. A table told a height keeps its header
 * in place, scrolls its rows under it and builds only the ones in view, so that it holds thousands: a table whose
 * header is to stay is told a height. A height it may not pass is a height too: a table laid straight in a window,
 * with nothing around it that scrolls, is no taller than the window, and one that shares a column with other
 * things is given `Modifier.weight`, as a lazy list is.
 *
 * **State.** Where the rows are scrolled to, how far the columns are and the widths they were dragged to are kept
 * in a [DataTableState], which a screen holds itself to read them, to keep them and to scroll to a column.
 *
 * **Narrow.** A table of [DataTableLayout.Auto] narrower than the style's `compactWidth` is a list of records:
 * each row a block, a column's name before each of its values. The boxes, the chevrons and the order stay: the
 * names of the columns that sort stand in a strip over the list, each the button it is in the header. Where the
 * names do not fit, the strip scrolls sideways, fades towards the end it goes on past, and shows the name of the
 * column the records are ordered by. A column that is not in the list has no name there.
 *
 * **Groups.** Rows that fall into groups, by a state, a day or a level, have a heading over each: [rowGroup] says
 * which [DataTableGroup] a row is in, and the heading stands over the first of the rows that follow one another in it,
 * across the columns. The rows are the caller's to put in order, their groups together first:
 * `rows.sortedWith(compareBy<Alert> { it.closed }.then(sort.comparator(columns)))`. A heading is no row. It is not
 * chosen, pressed, counted or measured for a column that fits its content, and where the rows scroll it stands in the
 * place of the row under it, so that a row's place in `DataTableState.listState` stays its place in [rows].
 *
 * **Keyboard and screen readers.** Tab goes through the headers that sort, the boxes, the chevrons, the rows that
 * can be pressed and whatever the cells hold, and the arrow keys move the focus to the nearest of them that way. A
 * cell that holds nothing to press is no stop: this is a table to read and to act on, and not a grid of cells to
 * walk. A header says that it is one, as a heading, and how its column is ordered; a box says which row it chooses
 * where [rowLabel] names the rows, and a cell which row and column it is in. A cell is read as one thing, all it
 * shows together, and so is a record's line in the list, its column's name with its value; what a cell holds to
 * press is read on its own. So a table of many rows keeps a screen reader's tree small. A test finds a tag given to
 * something inside a cell in the tree that is not merged (`useUnmergedTree = true`).
 *
 * @param rows the rows, in the order they are shown.
 * @param columns the columns, in the order they are shown. No two of them have one key. Keep the list in a
 *   `remember`: a table given its columns anew at every composition lays every row out again.
 * @param modifier the table's modifier. The table is as wide as the room it is given.
 * @param rowKey what tells a row from the others, the same while the row is the same: what [selected] and
 *   [expanded] hold, and the row's automation key. Rows that are chosen or opened need one. Without it a row is
 *   known by its place.
 * @param rowLabel what a screen reader calls a row by: `Select Ada Lovelace` in place of twenty boxes that all say
 *   `Select row`.
 * @param rowEnabled whether a row can be chosen and pressed. One that cannot is drawn fainter, its box is closed,
 *   and the box in the header neither chooses it nor lets it go. Its chevron opens it all the same, and what its
 *   cells hold stays the caller's to close. A table whose every row is closed is given `{ false }`.
 * @param rowTone what a row means, or null for a row like the others: the row lies on the soft fill of the tone's
 *   role, over any stripe, and what it shows is written in the colour the theme pairs with that fill.
 * @param sort the order the rows are in: the columns it goes by, the first one first. It is drawn in the headers.
 * @param onSortChange called with the order a press on a sortable column's header asks for: smallest first, then
 *   largest first, then no order. Null leaves the headers as names.
 * @param multiSort whether a press adds its column to the order, to settle the rows the columns before it hold
 *   equal, in place of ordering by that column alone.
 * @param selected the keys of the rows that are chosen.
 * @param onSelectionChange called with the keys that are to be chosen after a box was pressed. Null leaves the
 *   table without boxes.
 * @param selection whether many rows are chosen or one.
 * @param expanded the keys of the rows that are open.
 * @param onExpandedChange called with the keys that are to be open after a chevron was pressed. Null leaves the
 *   rows without chevrons: the rows named in [expanded] are open all the same.
 * @param expansion whether many rows are open at a time or one. Where it is one, a chevron that opens a row asks
 *   for that row alone, and the row that was open closes; the rows named in [expanded] are open as they are given.
 * @param rowDetail what an open row shows under itself, as wide as the table.
 * @param onRowClick called with a row that was pressed. It makes every row a button.
 * @param loading whether the rows are still on their way: blocks stand in their place, in the table's columns.
 * @param loadingRows how many rows of blocks stand there.
 * @param empty what a table without rows shows in their place, in place of the theme's words for it.
 * @param toolbar what stands over the header inside the table's edge: a title, a search field, what is done with
 *   the chosen rows.
 * @param footer what stands under the rows inside the table's edge: a `PantrixPagination`, a count.
 * @param listContent what a record of the list shows, in place of its columns' names and values.
 * @param variant how much is drawn around the rows.
 * @param striped whether every other row is laid on a faint fill, to keep the eye on its line.
 * @param layout whether this is a table, a list, or whichever its width has room for.
 * @param headerTextStyle what the columns' names are written in: the control label's type, a little heavier. A
 *   table whose headers are small capitals set apart gives that type here, and writes its headers in capitals.
 * @param state where the rows and the columns are scrolled to and the widths the columns were dragged to.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets
 *   change.
 * @param colors this table's own colours, where they are not the theme's: the ones set here, with the theme's for
 *   the rest.
 * @param selectedCell the one cell that is chosen, by its row's key and its column's, or null for none: the place a
 *   reader's caret is at in the text a table shows. It has a frame round the whole of it in the theme's primary
 *   colour, and a screen reader is told that it is the chosen one, and reads it on its own where its row is one
 *   button; in the list, the record's line of that column has the frame. It is drawn alone, and the arrows do not walk
 *   the cells.
 * @param rowQuiet whether a row is drawn fainter, as one closed by [rowEnabled] is, and still chosen and pressed as
 *   the others are: a record that stands aside, an inactive project, a paused campaign, that opens all the same.
 * @param rowFill the fill a row lies on, or `Color.Unspecified` for the table's own: a record set apart by a fill of
 *   the app's own, a device that is no phone, a draft. It takes the stripe's place, the tint of a chosen row is laid
 *   over it, and a row with a [rowTone] lies on the tone's fill. What the row shows is written as the table is: a fill
 *   it reads on is the caller's to choose.
 * @param sortedHeaderTextStyle what the name of a column the rows are in the order of is written in, laid over
 *   [headerTextStyle]: only what it sets changes, as a design that sets the sorting column's name heavier gives it.
 * @param rowAccent what the mark at a row's start edge means, or null for a row without one: a thin bar in the tone's
 *   role colour down the row's start, before its boxes, as wide and as far from the row's top and foot as the style's
 *   `accentWidth` and `accentInset` say. A record of the list has it at its start too, and what an open row shows
 *   under it has none. It marks a row narrower than [rowTone] does: a crashed session among the others, the health of
 *   each screen. The mark says nothing to someone who cannot see it, and a screen reader is told nothing of it: what
 *   it means stands in the row as words too.
 * @param rowGroup the group a row is in, or null for a row in none: each run of rows in one group has the group's
 *   heading over it, at least as tall as a row unless the style's `groupMinHeight` says otherwise. Rows in no group
 *   stand under no heading of their own, and go first, or they are read as the last group's.
 * @param groupHeader what a group's heading shows, in place of the group's name and count: it is given the group and
 *   the rows that stand under the heading, and is read as a heading as they are.
 * @param tagKey the table's automation key: the table is `DataTable_<tagKey>`, and in it a header is
 *   `Header_<column>`, a row `Row_<row>`, a cell `Cell_<row>/<column>`, a row's box `Select_<row>`, its chevron
 *   `Toggle_<row>`, what it opens `Detail_<row>` and a group's heading `Group_<group>`. A press is reported as a
 *   `DataTable` event: `sort`, `select`, `selectAll`, `expand`, `collapse` and `open`.
 */
@PantrixComponent(
    name = "DataTable",
    category = "data",
    description = "Rows of records in columns: sorting, selection, rows that open, pinned and resizable columns, " +
        "sideways scrolling, loading and empty states, and a list of records on a narrow screen.",
    keywords = ["data grid", "grid", "records", "rows and columns", "tabular data", "sortable columns"]
)
@PantrixExample(
    title = "Sorted by a press on a header",
    code = """
var sort by remember { mutableStateOf(listOf(DataTableSort("total", descending = true))) }
val columns = remember {
    listOf(
        DataTableColumn.text<Order>(key = "customer", header = customer, sortable = true) { it.customer },
        DataTableColumn.text(key = "total", header = total, alignment = Alignment.End, sortable = true) { it.total }
    )
}
PantrixDataTable(
    rows = remember(orders, sort) { orders.sortedWith(sort.comparator(columns)) },
    columns = columns,
    sort = sort,
    onSortChange = { sort = it },
    tagKey = "orders"
)
"""
)
@PantrixExample(
    title = "Rows that are chosen, with what is done with them over the header",
    code = """
var chosen by remember { mutableStateOf(emptySet<String>()) }
PantrixDataTable(
    rows = orders,
    columns = columns,
    rowKey = { it.id },
    rowLabel = { it.customer },
    selected = chosen,
    onSelectionChange = { chosen = it },
    toolbar = { PantrixText(PantrixTheme.strings.selectedCount(chosen.size)) },
    variant = DataTableVariant.Bordered,
    tagKey = "orders"
)
"""
)
@PantrixExample(
    title = "A page of rows from a server, with its pages under it",
    code = """
PantrixDataTable(
    rows = page.orders,
    columns = columns,
    rowKey = { it.id },
    sort = sort,
    onSortChange = { viewModel.orderBy(it) },
    loading = page.loading,
    footer = { PantrixPagination(page = page.number, pageCount = page.count, onPageChange = viewModel::open) },
    modifier = Modifier.height(480.dp),
    tagKey = "orders"
)
"""
)
@Composable
public fun <T> PantrixDataTable(
    rows: List<T>,
    columns: List<DataTableColumn<T>>,
    modifier: Modifier = Modifier,
    rowKey: ((row: T) -> String)? = null,
    rowLabel: ((row: T) -> String)? = null,
    rowEnabled: ((row: T) -> Boolean)? = null,
    rowTone: ((row: T) -> DataTableTone?)? = null,
    sort: List<DataTableSort> = emptyList(),
    onSortChange: ((List<DataTableSort>) -> Unit)? = null,
    multiSort: Boolean = false,
    selected: Set<String> = emptySet(),
    onSelectionChange: ((Set<String>) -> Unit)? = null,
    selection: DataTableSelection = DataTableSelection.Multiple,
    expanded: Set<String> = emptySet(),
    onExpandedChange: ((Set<String>) -> Unit)? = null,
    expansion: DataTableExpansion = DataTableExpansion.Multiple,
    rowDetail: (@Composable (row: T) -> Unit)? = null,
    onRowClick: ((row: T) -> Unit)? = null,
    loading: Boolean = false,
    loadingRows: Int = DEFAULT_LOADING_ROWS,
    empty: (@Composable () -> Unit)? = null,
    toolbar: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    listContent: (@Composable (row: T) -> Unit)? = null,
    variant: DataTableVariant = DataTableVariant.Plain,
    striped: Boolean = false,
    layout: DataTableLayout = DataTableLayout.Auto,
    headerTextStyle: TextStyle = PantrixTheme.typography.label.copy(fontWeight = FontWeight.SemiBold),
    state: DataTableState = rememberDataTableState(),
    style: DataTableStyle? = null,
    colors: DataTableColors? = null,
    selectedCell: DataTableCell? = null,
    rowQuiet: ((row: T) -> Boolean)? = null,
    rowFill: ((row: T) -> Color)? = null,
    sortedHeaderTextStyle: TextStyle? = null,
    rowAccent: ((row: T) -> DataTableTone?)? = null,
    rowGroup: ((row: T) -> DataTableGroup?)? = null,
    groupHeader: (@Composable (group: DataTableGroup, rows: List<T>) -> Unit)? = null,
    tagKey: String? = null
) {
    requireOneKeyEach(columns)
    val keyed = onSelectionChange != null || rowDetail != null
    val keys = remember(rows, rowKey, keyed) { rowKeys(rows, rowKey, needed = keyed) }
    val resolved = PantrixTheme.style(DataTableStyle, style)
    val paint = colors.orTheme()
    val tag = rememberPantrixTestTag("DataTable", tagKey = tagKey)
    val kind = TableKind(
        variant = variant,
        striped = striped,
        selects = selection.takeIf { onSelectionChange != null },
        opens = rowDetail != null && onExpandedChange != null
    )
    val look = rememberLook(resolved, paint, kind, headerTextStyle, sortedHeaderTextStyle, TableTags(tag, tagKey))
    // The rows a box in the header chooses and lets go: all of them but the ones that are closed. What closes a row
    // may be a state the caller holds: the list is made again when that changes, and not at every composition.
    val open by remember(rows, keys, rowEnabled) { derivedStateOf { keys.ofRowsThat(rows, rowEnabled) } }
    val asked = Asked(
        keys = open,
        sorting = Sorting(sort, onSortChange, multiSort),
        choosing = Choosing(selected, onSelectionChange, selection),
        opening = Opening(expanded, onExpandedChange, expansion),
        onRowClick = onRowClick
    )
    val actions = rememberActions(asked, tag)
    val groups = rememberGroups(rows, rowGroup)
    val slots = Slots(detail = rowDetail, record = listContent, empty = empty, heading = groupHeader)
    val traits = RowTraits(rowLabel, rowEnabled, rowTone, selectedCell, rowQuiet, rowFill, rowAccent, groups)
    val content = TableContent(rows, keys, traits, asked, slots, loading, loadingRows, state)
    val edged = variant != DataTableVariant.Plain
    val focus = LocalFocusManager.current
    BoxWithConstraints(
        modifier = modifier
            .pantrixTestTag(tag).checkContrast("DataTable") { paint.readablePairs(grouped = groups.isNotEmpty()) }
            .then(
                AsksForItsColumns(
                    width = columns.leastWidth(resolved) + look.boxWidth * look.boxes + look.edge * 2,
                    height = if (loading) look.leastHeight(loadingRows) else look.leastHeight(rows.size, groups.size)
                )
            )
            .thenIf(edged) { edged(resolved.shape.toShape(), paint, resolved.borderWidth) }
            .thenIf(!edged) { background(paint.container) }
    ) {
        // The table's own width decides, with the edge around it: what is inside the edge is the columns' room.
        val own = if (edged) maxWidth + resolved.borderWidth * 2 else maxWidth
        val asList = when (layout) {
            DataTableLayout.Auto -> own < resolved.compactWidth
            DataTableLayout.Table -> false
            DataTableLayout.List -> true
        }
        val room = Room(
            width = constraints.maxWidth,
            scrolls = constraints.hasBoundedHeight,
            fills = constraints.hasFixedHeight
        )
        Column(modifier = Modifier.fillMaxWidth().arrowsMoveTheFocus(focus)) {
            if (toolbar != null) Slot(look, part = "toolbar", lineOnTop = false, content = toolbar)
            Body(look, columns, content, actions, room, asList)
            if (footer != null) Slot(look, part = "footer", lineOnTop = true, content = footer)
        }
    }
}

/** What every part of the table is drawn with, kept while none of it changes: a row is not laid out again for it. */
@Composable
private fun rememberLook(
    style: DataTableStyle,
    paint: DataTablePaint,
    kind: TableKind,
    headerType: TextStyle,
    sortedHeaderType: TextStyle?,
    tags: TableTags
): TableLook {
    val target = PantrixTheme.platform.minTouchTarget
    return remember(style, paint, kind, headerType, sortedHeaderType, tags, target) {
        // The sorting header's type is laid over the others': only what it sets changes.
        val sorted = sortedHeaderType?.let { headerType.merge(it) } ?: headerType
        TableLook(style, paint, kind, headerType, sorted, tags, target)
    }
}

/**
 * The room a table is laid out in.
 *
 * @property width How wide it is, in pixels, or `Constraints.Infinity` where it is told no width.
 * @property scrolls Whether the table is told a height: its rows then scroll in it, under a header that stays.
 * @property fills Whether that height is one the table has to fill, and not only one it may not pass.
 */
@Immutable
private data class Room(
    val width: Int,
    val scrolls: Boolean,
    val fills: Boolean
)

/**
 * What the caller says of each row.
 *
 * @property label What a screen reader calls the row by.
 * @property enabled Whether the row can be chosen and pressed: every row can where this is null.
 * @property tone What the row means, or null for a row like the others.
 * @property quiet Whether the row is drawn fainter and opens all the same: no row is where this is null.
 * @property fill The fill of the caller's own a row lies on: none is where this is null.
 * @property accent What the mark at a row's start edge means: no row has one where this is null.
 * @property groups What stands under a heading, by the place of its first row: see [groupRuns].
 */
@Immutable
private class RowTraits<T>(
    val label: ((row: T) -> String)?,
    val enabled: ((row: T) -> Boolean)?,
    val tone: ((row: T) -> DataTableTone?)?,
    val chosenCell: DataTableCell?,
    val quiet: ((row: T) -> Boolean)?,
    val fill: ((row: T) -> Color)?,
    val accent: ((row: T) -> DataTableTone?)?,
    val groups: Map<Int, GroupRun<T>>
)

/**
 * What a table shows, as the caller gave it.
 *
 * @property keys The key of each of [rows], in their order.
 * @property loadingRows How many rows of blocks stand for the rows while they are [loading].
 * @property state Where the rows and the columns are scrolled to, and the widths the columns were dragged to.
 */
@Immutable
private class TableContent<T>(
    val rows: List<T>,
    val keys: List<String>,
    val traits: RowTraits<T>,
    val asked: Asked<T>,
    val slots: Slots<T>,
    val loading: Boolean,
    val loadingRows: Int,
    val state: DataTableState
) {
    val sort: List<DataTableSort> get() = asked.sorting.sort

    /** What stands under a heading, by the place of its first row. */
    val groups: Map<Int, GroupRun<T>> get() = traits.groups

    /** Whether the rows are in the order of several columns, or a press can put them so. */
    val bySeveral: Boolean get() = asked.sorting.multiple || sort.size > 1

    /** What a lazy list is told its item at [index] is: a row, or a row under a heading. */
    fun kindOf(index: Int): String = if (index in groups) HEADED_ROW else ROW

    /** Whether there is a row for the box in the header to choose. */
    val hasRowsToChoose: Boolean get() = asked.keys.isNotEmpty()

    /** The row at [index] among the others, and how it is now. */
    fun at(index: Int): RowAt {
        val row = rows[index]
        return RowAt(
            key = keys[index],
            label = traits.label?.invoke(row),
            index = index,
            selected = keys[index] in asked.choosing.selected,
            open = slots.detail != null && keys[index] in asked.opening.expanded,
            enabled = traits.enabled?.invoke(row) ?: true,
            tone = traits.tone?.invoke(row),
            chosenColumn = traits.chosenCell?.takeIf { it.row == keys[index] }?.column,
            quiet = traits.quiet?.invoke(row) ?: false,
            fill = traits.fill?.invoke(row) ?: Color.Unspecified,
            accent = traits.accent?.invoke(row),
            lined = index > 0 || index in groups
        )
    }

    /**
     * How many of the rows that can be chosen are: all of them, some, or none. A table without such rows has none
     * chosen.
     */
    fun all(): ToggleableState {
        val chosen = asked.keys.count { it in asked.choosing.selected }
        return when (chosen) {
            0 -> ToggleableState.Off
            asked.keys.size -> ToggleableState.On
            else -> ToggleableState.Indeterminate
        }
    }
}

/**
 * What the caller puts in the table's own places.
 *
 * @property detail What an open row shows under itself.
 * @property record What a record of the list shows, in place of its columns' names and values.
 * @property empty What a table without rows shows in their place.
 * @property heading What a group's heading shows, in place of the group's name and count.
 */
@Immutable
private class Slots<T>(
    val detail: (@Composable (row: T) -> Unit)?,
    val record: (@Composable (row: T) -> Unit)?,
    val empty: (@Composable () -> Unit)?,
    val heading: (@Composable (group: DataTableGroup, rows: List<T>) -> Unit)?
)

/** The rows: as a list of records where the table is [asList], and as the table proper with its columns fitted. */
@Composable
private fun <T> ColumnScope.Body(
    look: TableLook,
    columns: List<DataTableColumn<T>>,
    content: TableContent<T>,
    actions: TableActions<T>,
    room: Room,
    asList: Boolean
) {
    if (asList) {
        Records(look, columns, content, actions, room)
    } else {
        FittingColumns(look, columns, content.rows, content.bySeveral, room.scrolls, room.fills) { fitted ->
            Table(look, columns, content, actions, room, fitted)
        }
    }
}

/**
 * The table proper: its header, and under it the rows, the blocks of rows on their way, or what stands for none. A
 * column that fits its content is as wide as [fitted] says, in pixels.
 */
@Composable
private fun <T> ColumnScope.Table(
    look: TableLook,
    columns: List<DataTableColumn<T>>,
    content: TableContent<T>,
    actions: TableActions<T>,
    room: Room,
    fitted: Map<String, Int>
) {
    val density = LocalDensity.current
    val state = content.state
    val widths = state.columnWidths
    val asks = remember(columns, look.style, widths, fitted, density) {
        columns.map { it.ask(look.style, dragged = widths[it.key], fitted = fitted[it.key], density) }
    }
    val box = with(density) { look.boxWidth.roundToPx() }
    val edge = with(density) { look.edge.roundToPx() }
    val geometry = remember(asks, room.width, box, look.startBoxes, look.endBoxes, edge) {
        tableGeometry(
            asks,
            room.width,
            controls = box * look.startBoxes,
            endControls = box * look.endBoxes,
            edge = edge
        )
    }
    val scroll = state.scroll
    // Before anything below reads it: the header and the rows are placed by it.
    state.shows(geometry)
    val frame = remember(look, columns, geometry, scroll) { TableFrame(look, columns, geometry, scroll) }
    val bars = rememberSidewaysScrollBars(scroll, state.listState.takeIf { room.scrolls })
    val lead = rememberLead()
    val resize: (String, Float) -> Unit = { column, by ->
        val least = asks.first { it.key == column }.min
        // From the width it was last given, which is kept finer than a pixel and read as it is now: two moves of
        // one drag may come between two compositions. Or from where the column stands.
        val now = state.columnWidths
        val from = now[column]?.let { it.value * density.density }
            ?: geometry.columns.first { it.key == column }.width.toFloat()
        state.columnWidths = now + (column to ((from + by).coerceAtLeast(least.toFloat()) / density.density).dp)
    }
    Column(
        modifier = Modifier
            .thenIf(room.scrolls) { weight(1f, fill = room.fills) }
            .scrollsSideways(scroll)
            .then(lead.watched)
    ) {
        val all = content.all().takeIf { look.selects == DataTableSelection.Multiple }
        HeaderRow(frame, content.sort, all, hasRows = content.hasRowsToChoose, actions, Resizing(lead.pointer, resize))
        // While a mouse leads, the bar the columns are scrolled by has a strip of its own under the rows: over the last
        // row it would take the presses meant for the row.
        val strip = geometry.scrollRange > 0 && lead.pointer
        Column(
            modifier = Modifier
                .thenIf(room.scrolls) { weight(1f, fill = room.fills) }
                .scrollBars(bars.first, bars.second, look.paint.ink, topRoom = 0.dp)
                .scrolledByKeys(
                    tag = look.tagOf("Rows", "window"),
                    ring = look.paint.ring,
                    rowStep = look.rowMinHeight,
                    rows = state.listState.takeIf { room.scrolls },
                    scroll = scroll
                )
        ) {
            Rows(frame, content, actions, room)
            if (strip) Spacer(Modifier.height(SCROLLBAR_ROOM))
        }
    }
}

/**
 * What stands under a table's header: the rows, the blocks of rows on their way, or what stands for none. A screen
 * reader is told how many rows and columns the table has, in place of the one column a list of rows would tell.
 */
@Composable
private fun <T> ColumnScope.Rows(
    frame: TableFrame<T>,
    content: TableContent<T>,
    actions: TableActions<T>,
    room: Room
) {
    val place = Modifier.thenIf(room.scrolls) { weight(1f, fill = room.fills) }
    val told = place.semantics {
        collectionInfo = CollectionInfo(rowCount = content.keys.size, columnCount = frame.columns.size)
    }
    when {
        content.loading -> LoadingRows(frame, content.loadingRows, place)

        content.keys.isEmpty() -> NoRows(frame.look, place, content.slots.empty)

        room.scrolls -> LazyColumn(modifier = told, state = content.state.listState) {
            items(content.rows.size, key = { content.keys[it] }, contentType = content::kindOf) { index ->
                HeadingOver(index, content, frame.look, edge = frame.look.edge)
                BodyRow(frame, content.rows[index], content.at(index), actions, content.slots.detail)
            }
        }

        else -> Column(modifier = told) {
            content.rows.forEachIndexed { index, row ->
                key(content.keys[index]) {
                    HeadingOver(index, content, frame.look, edge = frame.look.edge)
                    BodyRow(frame, row, content.at(index), actions, content.slots.detail)
                }
            }
        }
    }
}

/** The list a narrow table becomes: what orders and chooses its records, and under that the records. */
@Composable
private fun <T> ColumnScope.Records(
    look: TableLook,
    columns: List<DataTableColumn<T>>,
    content: TableContent<T>,
    actions: TableActions<T>,
    room: Room
) {
    val all = content.all().takeIf { look.selects == DataTableSelection.Multiple }
    ListHead(look, columns, content.sort, all, hasRows = content.hasRowsToChoose, actions)
    val bar = rememberRowsScrollBar(content.state.listState.takeIf { room.scrolls })
    val blocks = columns.size.coerceAtMost(MOST_LINES)
    val body = Modifier
        .thenIf(room.scrolls) { weight(1f, fill = room.fills) }
        .scrollBars(bar, across = null, look.paint.ink, topRoom = 0.dp)
    when {
        content.loading -> LoadingRecords(look, content.loadingRows, lines = blocks, body)

        content.keys.isEmpty() -> NoRows(look, body, content.slots.empty)

        room.scrolls -> LazyColumn(modifier = body, state = content.state.listState) {
            items(content.rows.size, key = { content.keys[it] }, contentType = content::kindOf) { index ->
                val slots = content.slots
                HeadingOver(index, content, look, edge = 0.dp)
                Record(look, columns, content.rows[index], content.at(index), actions, slots.detail, slots.record)
            }
        }

        else -> Column(modifier = body) {
            content.rows.forEachIndexed { index, row ->
                key(content.keys[index]) {
                    HeadingOver(index, content, look, edge = 0.dp)
                    Record(look, columns, row, content.at(index), actions, content.slots.detail, content.slots.record)
                }
            }
        }
    }
}

/**
 * The heading of the group that starts with the row at [index], where one does. It is part of that row's item and has
 * none of its own, so that the items of the list are the rows, and its state counts them.
 */
@Composable
private fun <T> HeadingOver(
    index: Int,
    content: TableContent<T>,
    look: TableLook,
    edge: Dp
) {
    val run = content.groups[index] ?: return
    GroupHeading(look, run, below = index > 0, edge = edge, content = content.slots.heading)
}

/**
 * What stands over the header or under the rows, inside the table's edge and as wide as it, with a cell's room at
 * its sides and a line between it and the rows.
 */
@Composable
private fun Slot(
    look: TableLook,
    part: String,
    lineOnTop: Boolean,
    content: @Composable () -> Unit
) {
    ProvidePantrixContentColor(look.paint.slots) {
        Box(
            modifier = Modifier
                .pantrixTestTag(look.tagOf("Slot", part))
                .fillMaxWidth()
                .lineAlong(look, top = lineOnTop)
                .padding(horizontal = look.style.cellPadding, vertical = look.style.cellVerticalPadding),
            contentAlignment = Alignment.CenterStart
        ) {
            content()
        }
    }
}

/**
 * What the caller asks for and holds now: what a press reads when it happens, so that a row is not built again when
 * one of them changes.
 *
 * @property keys The keys of the rows that can be chosen: what the box in the header chooses and lets go.
 */
@Immutable
private class Asked<T>(
    val keys: List<String>,
    val sorting: Sorting,
    val choosing: Choosing,
    val opening: Opening,
    val onRowClick: ((row: T) -> Unit)?
)

/** The order the rows are in, what is told when a header asks for another, and whether a press adds to it. */
@Immutable
private class Sorting(
    val sort: List<DataTableSort>,
    val onChange: ((List<DataTableSort>) -> Unit)?,
    val multiple: Boolean
)

/** The rows that are chosen, what is told when a box is pressed, and how many can be chosen. */
@Immutable
private class Choosing(
    val selected: Set<String>,
    val onChange: ((Set<String>) -> Unit)?,
    val selection: DataTableSelection
)

/** The rows that are open, what is told when a chevron is pressed, and how many can be open. */
@Immutable
private class Opening(
    val expanded: Set<String>,
    val onChange: ((Set<String>) -> Unit)?,
    val expansion: DataTableExpansion
)

/**
 * What each press on the table does: it tells the theme's analytics, under the table's own name and tag, and then
 * asks the caller. A thing the caller does not ask for has no press.
 */
@Composable
private fun <T> rememberActions(
    asked: Asked<T>,
    tag: String?
): TableActions<T> {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    val now by rememberUpdatedState(asked)
    val sorts = asked.sorting.onChange != null
    val chooses = asked.choosing.onChange != null
    val many = asked.choosing.selection == DataTableSelection.Multiple
    val opens = asked.opening.onChange != null
    val presses = asked.onRowClick != null
    return remember(analytics, screen, tag, sorts, chooses, many, opens, presses) {
        fun report(
            action: String,
            vararg props: Pair<String, String>
        ) = analytics.track(PantrixUiEvent("DataTable", action, tag, screen, mapOf(*props)))
        val sort: (String) -> Unit = { column ->
            val next = now.sorting.sort.pressed(column, now.sorting.multiple)
            val way = next.firstOrNull { it.columnKey == column }
            report("sort", "column" to column, "direction" to way.direction())
            now.sorting.onChange?.invoke(next)
        }
        val select: (String) -> Unit = { row ->
            val chosen = now.choosing.selected
            val next = when {
                now.choosing.selection == DataTableSelection.Single -> setOf(row)
                row in chosen -> chosen - row
                else -> chosen + row
            }
            report("select", "row" to row, "selected" to (row in next).toString())
            now.choosing.onChange?.invoke(next)
        }
        val selectAll: () -> Unit = {
            val chosen = now.choosing.selected
            val all = now.keys.isNotEmpty() && chosen.containsAll(now.keys)
            report("selectAll", "selected" to (!all).toString(), "rows" to now.keys.size.toString())
            now.choosing.onChange?.invoke(if (all) chosen - now.keys.toSet() else chosen + now.keys)
        }
        val toggle: (String) -> Unit = { row ->
            val expanded = now.opening.expanded
            val open = row in expanded
            val next = when {
                open -> expanded - row
                now.opening.expansion == DataTableExpansion.Single -> setOf(row)
                else -> expanded + row
            }
            report(if (open) "collapse" else "expand", "row" to row)
            now.opening.onChange?.invoke(next)
        }
        val open: (T, String) -> Unit = { row, key ->
            report("open", "row" to key)
            now.onRowClick?.invoke(row)
        }
        TableActions(
            sort = sort.takeIf { sorts },
            select = select.takeIf { chooses },
            selectAll = selectAll.takeIf { chooses && many },
            toggle = toggle.takeIf { opens },
            open = open.takeIf { presses }
        )
    }
}

/** How an event names the way a column orders the rows. */
private fun DataTableSort?.direction(): String = when {
    this == null -> "none"
    descending -> "descending"
    else -> "ascending"
}

/**
 * The key of each row: the caller's, or its place where the caller names none. No two rows have one key, and rows
 * that are chosen or opened, where keys are [needed], have the caller's: a place is another row's after a sort.
 */
internal fun <T> rowKeys(
    rows: List<T>,
    rowKey: ((row: T) -> String)?,
    needed: Boolean
): List<String> {
    require(rowKey != null || !needed) {
        "Rows that are chosen or opened are told apart by their keys: give the table a rowKey"
    }
    val keys = if (rowKey == null) rows.indices.map { it.toString() } else rows.map(rowKey)
    val twice = keys.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
    require(twice.isEmpty()) { "No two rows of a table have one key: $twice" }
    return keys
}

/** These keys without those of the rows [enabled] says are closed: every key where it says nothing. */
private fun <T> List<String>.ofRowsThat(
    rows: List<T>,
    enabled: ((row: T) -> Boolean)?
): List<String> = if (enabled == null) this else filterIndexed { index, _ -> enabled(rows[index]) }

/**
 * What the table needs to know of this column to give it a width: [dragged] is the width it was dragged to, and
 * [fitted] the width of what it holds in pixels, where it fits its content.
 */
private fun DataTableColumn<*>.ask(
    style: DataTableStyle,
    dragged: Dp?,
    fitted: Int?,
    density: Density
): ColumnAsk = with(density) {
    ColumnAsk(
        key = key,
        fixed = dragged?.roundToPx() ?: fitted ?: width.takeIf { it.isSpecified }?.roundToPx(),
        min = minWidth.takeOrElse { style.columnMinWidth }.roundToPx(),
        weight = weight,
        pin = pin
    )
}

/** How tall a header, [rows] rows under it and the headings of their [groups] are at their least. */
private fun TableLook.leastHeight(
    rows: Int,
    groups: Int = 0
): Dp = headerMinHeight + rowMinHeight * rows + groupMinHeight * groups

/** How wide these columns are at their least: what a table that is told no width is as wide as. */
private fun List<DataTableColumn<*>>.leastWidth(style: DataTableStyle): Dp = fold(0.dp) { sum, column ->
    sum + column.width.takeOrElse { column.minWidth.takeOrElse { style.columnMinWidth } }
}

/**
 * Answers what the table asks for by itself. The table is composed as it is measured, since what it is depends on
 * how wide it is, and such a layout cannot be asked: here the question is answered before it reaches the table.
 *
 * It asks for as much width as its columns need at their least, and can be as narrow as it is made, where it
 * scrolls or becomes a list. For its height it asks what its header and its rows are at their least: what it shows
 * may be taller, and a table that scrolls its rows can be lower.
 */
private data class AsksForItsColumns(
    private val width: Dp,
    private val height: Dp
) : LayoutModifier {
    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }

    override fun IntrinsicMeasureScope.minIntrinsicWidth(
        measurable: IntrinsicMeasurable,
        height: Int
    ): Int = 0

    override fun IntrinsicMeasureScope.maxIntrinsicWidth(
        measurable: IntrinsicMeasurable,
        height: Int
    ): Int = width.roundToPx()

    override fun IntrinsicMeasureScope.minIntrinsicHeight(
        measurable: IntrinsicMeasurable,
        width: Int
    ): Int = height.roundToPx()

    override fun IntrinsicMeasureScope.maxIntrinsicHeight(
        measurable: IntrinsicMeasurable,
        width: Int
    ): Int = height.roundToPx()
}

/**
 * Lets the arrow keys move the focus among what the table holds, to the nearest thing that way: down a column of
 * boxes, along a row. A cell that uses the arrows itself, as a text field does, has them first.
 */
private fun Modifier.arrowsMoveTheFocus(focus: FocusManager): Modifier = onKeyEvent { event ->
    val way = when (event.key) {
        Key.DirectionUp -> FocusDirection.Up
        Key.DirectionDown -> FocusDirection.Down
        Key.DirectionLeft -> FocusDirection.Left
        Key.DirectionRight -> FocusDirection.Right
        else -> null
    }
    way != null && event.type == KeyEventType.KeyDown && focus.moveFocus(way)
}

/**
 * The fill, the edge and the clip of a table that has an edge around it. What it holds starts inside the edge, so
 * that a row's focus ring is not drawn under it.
 */
private fun Modifier.edged(
    shape: Shape,
    paint: DataTablePaint,
    width: Dp
): Modifier = clip(shape)
    .background(paint.container)
    // A border of no width is drawn a hairline wide.
    .thenIf(width > 0.dp) { border(width, paint.divider, shape) }
    .padding(width)

/** How many rows of blocks a table that is loading shows unless told. */
private const val DEFAULT_LOADING_ROWS = 5

/** How many lines of blocks a record that is loading has at the most. */
private const val MOST_LINES = 3

/** What a lazy list is told its items are, so that it uses one row's nodes for another. */
private const val ROW = "row"

/** The same of a row that has its group's heading over it. */
private const val HEADED_ROW = "headedRow"

/**
 * What a data table in these colours is read by: its cells' words and marks, its header's words, its rows, and where
 * its rows are [grouped] what their headings say.
 */
private fun DataTablePaint.readablePairs(grouped: Boolean): List<ContrastPair> = listOfNotNull(
    ContrastPair("content on container", ink, container, ContrastNeed.Text),
    ContrastPair("quiet text on container", quiet, container, ContrastNeed.Text),
    ContrastPair("slots on container", slots, container, ContrastNeed.Mark),
    ContrastPair("headerContent on headerContainer", headerInk, header, ContrastNeed.Text),
    ContrastPair("sortedHeaderContent on headerContainer", sortedHeaderInk, header, ContrastNeed.Text),
    ContrastPair("content on stripe", ink, stripe, ContrastNeed.Text),
    ContrastPair("content on selected", ink, selected, ContrastNeed.Text),
    ContrastPair("quiet text on stripe", quiet, stripe, ContrastNeed.Text).takeIf { grouped }
)
