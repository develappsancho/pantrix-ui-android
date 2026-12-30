package com.pantrixui.android.components.data.datatable

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.theme.PantrixTheme

/** Where a column of a [PantrixDataTable] stands while the others scroll sideways. */
public enum class DataTablePin {
    /** With the others: it scrolls sideways where the columns do not fit the table. */
    None,

    /**
     * At the table's start, before every column that scrolls: the column that names a row. It stays there while the
     * others scroll under its edge. The right edge in a right-to-left layout.
     */
    Start,

    /** At the table's end, after every column that scrolls: a row's actions. */
    End
}

/**
 * One column of a [PantrixDataTable]: its header, how wide it is, and what a row shows in it.
 *
 * ```
 * DataTableColumn(key = "state", header = stringResource(R.string.state), width = 120.dp) { order ->
 *     PantrixTag(text = order.state.label)
 * }
 * ```
 *
 * A column of plain text is written shorter with [DataTableColumn.text], which cuts a long text with an ellipsis and
 * orders the rows by it.
 *
 * **Width.** A column given a [width] is that wide. One given none shares what the fixed columns leave, by its
 * [weight], and is no narrower than [minWidth]. One that [fitsContent] is as wide as what it holds: its header, with
 * the place of its order's arrow, and the widest of its rows' cells. Where the columns do not fit the table at their
 * least widths, they keep those and the table scrolls sideways.
 *
 * @property key What tells this column from the others, the same in every language: what a [DataTableSort] names,
 *   and the column's automation key. No two columns of a table have one key.
 * @property header The column's name, written once over the rows and before each value in the list a narrow table
 *   becomes. It is written as given: a header is a word of a language before it is a style, and the table does not
 *   turn it to capitals.
 * @property width A fixed width, or [Dp.Unspecified] for a share of what is left.
 * @property weight This column's share of what the fixed columns leave, where [width] is unspecified.
 * @property minWidth The least width of a column that shares, or [Dp.Unspecified] for the style's
 *   `columnMinWidth`.
 * @property alignment Where the header and what a row shows stand in the column. Numbers end at its end, so that
 *   their digits line up.
 * @property sortable Whether a press on the header asks for the rows in this column's order. A column with a
 *   [comparator] is sortable without it. The header of a column that sorts keeps the place of the order's arrow
 *   beside its name, whether the rows are in its order or not: a [width] that just fits the name cuts it.
 * @property comparator How two rows compare by this column, smallest first, for a screen that holds all its rows
 *   and orders them itself with [comparator][List.comparator]. A table whose order is made elsewhere, as by a
 *   server, names none.
 * @property pin Whether the column stays at an edge while the others scroll sideways.
 * @property resizable Whether the column's width can be changed at the end of its header: by the arrow keys once Tab
 *   has come there, and by a screen reader, which sets it. The table keeps the width it was given.
 * @property showInList Whether the column is in the list a narrow table becomes: one of a record's lines, and,
 *   where it sorts, one of the names over the list that order it. A column that is there for the table's shape, as
 *   a row's actions are, is left out. So is one that a record drawn its own way does not show: it sorts in the
 *   table, and the list is not ordered by what it does not show.
 * @property tone What the column's header is tinted with, or null for a header like the others: the soft fill of one
 *   of the theme's roles behind the column's name, which is written in the colour the theme pairs with it. It marks
 *   the header alone. What the rows show under it is [cell]'s to colour.
 * @property subtitle A second, smaller line under the header in the table, or null for none: what kind of values the
 *   column holds, as `"date"` or `"number"`. A screen reader reads it after the header. The list a narrow table becomes
 *   writes the header alone before each value.
 * @property span How many columns a row's cell here stands across: itself and the ones drawn after it, or null for
 *   one. A row that says why it has no figures writes that across their columns, as a table's `colspan` does; the
 *   cells it covers are not drawn in that row, and in the list a narrow table becomes they have no line in its record.
 *   A span stays within the columns pinned to the same edge, or within the ones that scroll.
 * @property fitsContent Whether the column is as wide as what it holds, in place of a [width] or a share: its header,
 *   whether the rows are in its order or not and with the place of its order's arrow where it sorts, and the widest of
 *   its rows' cells, with the cell's room at their sides, and no narrower than [minWidth] where that is given. A column
 *   of counts and dates is no wider than its words in every language, and leaves the rest to the columns that share.
 *   The table composes each row's cell once more to measure it, never placed and hidden from a screen reader, though a
 *   test that reads the unmerged tree finds its texts there: a column for a page of rows, not for thousands, whose
 *   cells start nothing as they are composed.
 * @property cell What a row shows in this column. A screen reader reads it as one thing, apart from what it holds to
 *   press.
 */
@Immutable
@Suppress("LongParameterList") // One column in one call: all but its key, its header and its cell are options.
public class DataTableColumn<T>(
    public val key: String,
    public val header: String,
    public val width: Dp = Dp.Unspecified,
    public val weight: Float = 1f,
    public val minWidth: Dp = Dp.Unspecified,
    public val alignment: Alignment.Horizontal = Alignment.Start,
    public val sortable: Boolean = false,
    public val comparator: Comparator<T>? = null,
    public val pin: DataTablePin = DataTablePin.None,
    public val resizable: Boolean = false,
    public val showInList: Boolean = true,
    public val tone: DataTableTone? = null,
    public val subtitle: String? = null,
    public val span: ((row: T) -> Int)? = null,
    public val fitsContent: Boolean = false,
    public val cell: @Composable (row: T) -> Unit
) {
    init {
        require(weight > 0f) { "A column's weight is its share of the table's width, more than nothing: $weight" }
    }

    /** Whether a press on the header asks for the rows in this column's order. */
    internal val sorts: Boolean get() = sortable || comparator != null

    /** Everything a column is: two columns that agree in all of it are one column. */
    private val parts: List<Any?>
        get() = listOf(
            key,
            header,
            width,
            weight,
            minWidth,
            alignment,
            sortable,
            comparator,
            pin,
            resizable,
            showInList,
            tone,
            subtitle,
            span,
            fitsContent,
            cell
        )

    override fun equals(other: Any?): Boolean =
        this === other || (other is DataTableColumn<*> && parts == other.parts)

    override fun hashCode(): Int = parts.hashCode()

    override fun toString(): String = "DataTableColumn(key=$key, header=$header, width=$width, weight=$weight, " +
        "minWidth=$minWidth, alignment=$alignment, sortable=$sortable, pin=$pin, resizable=$resizable, " +
        "showInList=$showInList, tone=$tone, subtitle=$subtitle, fitsContent=$fitsContent)"

    /** Holds [text], which builds a column of plain text. */
    public companion object {
        /**
         * A column of plain text: [text] says what a row shows, on [maxLines] lines at the most, cut with an
         * ellipsis where it is longer, in the control label's type.
         *
         * ```
         * DataTableColumn.text(key = "customer", header = stringResource(R.string.customer)) { it.customer }
         * ```
         *
         * Given `sortable = true` and no [comparator], it orders the rows by that text, without regard to case. A
         * column of numbers written as text names its own [comparator]: as texts, `10` comes before `9`.
         *
         * Unless told, the texts are compared letter by letter as Unicode numbers the letters: the same on every
         * device, and not as any language's alphabet has them, so that `ç` comes after `z`. Names that a reader
         * looks up by their alphabet are given the language's own order with [textOrder]:
         *
         * ```
         * val order = rememberTextOrder()
         * val columns = remember(order) {
         *     listOf(
         *         DataTableColumn.text<Order>(key = "name", header = name, sortable = true, textOrder = order) {
         *             it.customer
         *         }
         *     )
         * }
         * ```
         *
         * @param key what tells this column from the others, the same in every language: what a [DataTableSort] names,
         *   and the column's automation key. No two columns of a table have one key.
         * @param header the column's name, written once over the rows and before each value in the list a narrow table
         *   becomes. It is written as given: the table does not turn it to capitals.
         * @param width a fixed width, or [Dp.Unspecified] for a share of what is left.
         * @param weight this column's share of what the fixed columns leave, where [width] is unspecified.
         * @param minWidth the least width of a column that shares, or [Dp.Unspecified] for the style's
         *   `columnMinWidth`.
         * @param alignment where the header and what a row shows stand in the column. Numbers end at its end, so that
         *   their digits line up.
         * @param sortable whether a press on the header asks for the rows in this column's order. A column with a
         *   [comparator] is sortable without it. The header of a column that sorts keeps the place of the order's arrow
         *   beside its name: a [width] that just fits the name cuts it.
         * @param pin whether the column stays at an edge while the others scroll sideways.
         * @param resizable whether the column's width can be changed at the end of its header, by the arrow keys and
         *   by a screen reader. The table keeps the width it was given.
         * @param showInList whether the column is in the list a narrow table becomes: one of a record's lines, and,
         *   where it sorts, one of the names over the list that order it.
         * @param tone what the column's header is tinted with, or null for a header like the others: the soft fill of
         *   one of the theme's roles behind the column's name, which is written in the colour the theme pairs with it.
         *   It marks the header alone.
         * @param maxLines how many lines a row's text has at the most.
         * @param textOrder how two texts compare, for a column that orders the rows by its text: the order of a
         *   language, as `PantrixLocale.textOrder` and `rememberTextOrder` give it.
         * @param subtitle a second, smaller line under the header in the table, or null for none: what kind of values
         *   the column holds, as `"date"`. A screen reader reads it after the header.
         * @param fitsContent whether the column is as wide as its header and its widest text, in place of a [width] or
         *   a share, as [DataTableColumn.fitsContent] says.
         * @param text what a row shows in this column.
         */
        public fun <T> text(
            key: String,
            header: String,
            width: Dp = Dp.Unspecified,
            weight: Float = 1f,
            minWidth: Dp = Dp.Unspecified,
            alignment: Alignment.Horizontal = Alignment.Start,
            sortable: Boolean = false,
            comparator: Comparator<T>? = null,
            pin: DataTablePin = DataTablePin.None,
            resizable: Boolean = false,
            showInList: Boolean = true,
            tone: DataTableTone? = null,
            maxLines: Int = 1,
            textOrder: Comparator<String>? = null,
            subtitle: String? = null,
            fitsContent: Boolean = false,
            text: (row: T) -> String
        ): DataTableColumn<T> = DataTableColumn(
            key = key,
            header = header,
            width = width,
            weight = weight,
            minWidth = minWidth,
            alignment = alignment,
            sortable = sortable,
            comparator = comparator ?: if (sortable) byText(textOrder, text) else null,
            pin = pin,
            resizable = resizable,
            showInList = showInList,
            tone = tone,
            subtitle = subtitle,
            fitsContent = fitsContent,
            cell = { row -> CellText(text = text(row), alignment = alignment, maxLines = maxLines) }
        )
    }
}

/**
 * How two rows compare by the texts [text] gives them: in [order] where there is one, and otherwise by their
 * letters without regard to case. Not by `String.CASE_INSENSITIVE_ORDER`, which holds `İ` and `i` equal.
 */
private fun <T> byText(
    order: Comparator<String>?,
    text: (row: T) -> String
): Comparator<T> = if (order == null) {
    compareBy { text(it).lowercase() }
} else {
    Comparator { first, second -> order.compare(text(first), text(second)) }
}

/** A row's text in a column of plain text: the control label's type, cut with an ellipsis where it is too long. */
@Composable
private fun CellText(
    text: String,
    alignment: Alignment.Horizontal,
    maxLines: Int
) {
    PantrixText(
        text = text,
        style = PantrixTheme.typography.label,
        textAlign = alignment.asTextAlign(),
        maxLines = maxLines
    )
}

/** How a text of several lines is set in a column that stands at this side. */
internal fun Alignment.Horizontal.asTextAlign(): TextAlign = when (this) {
    Alignment.End -> TextAlign.End
    Alignment.CenterHorizontally -> TextAlign.Center
    else -> TextAlign.Start
}

/**
 * One cell of a [PantrixDataTable]: the value of one row in one column, as a place in a document's text points at
 * `$.orders[2].total`.
 *
 * @property row The key of the row, as the table's `rowKey` gives it.
 * @property column The [DataTableColumn.key] of the column.
 */
@Immutable
public data class DataTableCell(
    public val row: String,
    public val column: String
)

/**
 * Which column the rows of a [PantrixDataTable] are in the order of, and which way round.
 *
 * @property columnKey The [DataTableColumn.key] of the column.
 * @property descending Whether the largest comes first. Smallest first unless set.
 */
@Immutable
public data class DataTableSort(
    public val columnKey: String,
    public val descending: Boolean = false
)

/**
 * How two rows compare in this order: by the first column named, and where that says they are equal by the next.
 * Each column compares by its own [DataTableColumn.comparator], turned round where the order is descending; a column
 * that has none, or that is not among [columns], says nothing. With no order at all every two rows are equal, and a
 * sort that keeps equal rows as they were, as `sortedWith` does, leaves the list as it is.
 *
 * ```
 * PantrixDataTable(rows = remember(orders, sort) { orders.sortedWith(sort.comparator(columns)) }, …)
 * ```
 */
public fun <T> List<DataTableSort>.comparator(columns: List<DataTableColumn<T>>): Comparator<T> {
    val each = mapNotNull { sort ->
        val by = columns.firstOrNull { it.key == sort.columnKey }?.comparator
        if (sort.descending) by?.reversed() else by
    }
    return Comparator { first, second ->
        each.firstNotNullOfOrNull { by -> by.compare(first, second).takeIf { it != 0 } } ?: 0
    }
}

/**
 * The order a press on the header of [columnKey] asks for. A column that is not in the order comes into it smallest
 * first; pressed again it is turned round, largest first; pressed a third time it leaves the order, and the rows are
 * as they were given.
 *
 * With [multiple] the other columns of the order stay as they are, and a column that comes in is the last to say:
 * the rows are in the first column's order, and the next settles the rows the first holds equal. Without it the
 * pressed column is the whole order.
 */
internal fun List<DataTableSort>.pressed(
    columnKey: String,
    multiple: Boolean
): List<DataTableSort> {
    val now = firstOrNull { it.columnKey == columnKey }
    val next = when {
        now == null -> DataTableSort(columnKey)
        !now.descending -> now.copy(descending = true)
        else -> null
    }
    return when {
        !multiple -> listOfNotNull(next)
        now == null -> this + listOfNotNull(next)
        else -> mapNotNull { if (it.columnKey == columnKey) next else it }
    }
}

/** Refuses columns that share a key: an order could not say which of the two it names. */
internal fun requireOneKeyEach(columns: List<DataTableColumn<*>>) {
    val twice = columns.groupingBy { it.key }.eachCount().filterValues { it > 1 }.keys
    require(twice.isEmpty()) { "No two columns of a table have one key: $twice" }
}
