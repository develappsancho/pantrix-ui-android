package com.pantrixui.android.components.data.datatable

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.isSpecified
import com.pantrixui.android.components.common.MeasuredCopy
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor

/**
 * Draws [table] with the widths of the [columns] that fit their content, in pixels by their keys: each as wide as
 * its header, whether the rows are in its order or not, with the place of its order's arrow, and the widest cell of
 * [rows], with the cell's room at its sides, and no narrower than the column's least width where it names one. A table
 * of no such column is drawn at once, as it always was.
 *
 * Either type of the header may be the wider, the sorting one or the others', so it is measured in both, and in the
 * order of [several] columns, where the rows can be in one, with its place in it after the arrow. The column then keeps
 * its width as the order changes, and its name is never cut.
 *
 * The header and each row's cell are composed once more, in a part of the layout that is measured and never placed,
 * as a [MeasuredCopy]: a screen reader and a test do not meet them, their tags are not counted, and an overlay in a
 * cell, a row's menu that is open, stays closed there. A column's cell is measured as wide as it would be with all
 * the room it asks for. A cell that stands across the
 * columns after it is left out of its column's width. The table itself is composed after, with the widths, and
 * [scrolls] and [fills] say how the room it was given holds it, as they say for the table where nothing is measured.
 */
@Composable
internal fun <T> ColumnScope.FittingColumns(
    look: TableLook,
    columns: List<DataTableColumn<T>>,
    rows: List<T>,
    several: Boolean,
    scrolls: Boolean,
    fills: Boolean,
    table: @Composable ColumnScope.(fitted: Map<String, Int>) -> Unit
) {
    val fitting = columns.filter { it.fitsContent }
    if (fitting.isEmpty()) {
        table(emptyMap())
        return
    }
    SubcomposeLayout(modifier = Modifier.thenIf(scrolls) { weight(1f, fill = fills) }) { constraints ->
        val fitted = fitting.associate { column ->
            val header = subcompose(FitSlot(column.key, header = true)) {
                sortsOf(column, columns, several).forEach { sort ->
                    MeasuredCopy { HeaderLabel(look = look, column = column, sort = sort, onSort = null) }
                }
            }
            val cells = subcompose(FitSlot(column.key, header = false)) {
                rows.filter { row -> (column.span?.invoke(row) ?: 1) <= 1 }.forEach { row ->
                    MeasuredCopy {
                        Box(Modifier.padding(horizontal = look.style.cellPadding)) {
                            ProvidePantrixContentColor(look.paint.slots) { column.cell(row) }
                        }
                    }
                }
            }
            val least = column.minWidth.takeIf { it.isSpecified }?.roundToPx() ?: 0
            column.key to maxOf(least, (header + cells).maxOfOrNull { it.widest() } ?: 0)
        }
        val drawn = subcompose(TableSlot) {
            Column(modifier = Modifier.fillMaxWidth().thenIf(fills) { fillMaxHeight() }) { table(fitted) }
        }.map { it.measure(constraints) }
        val width = drawn.maxOfOrNull { it.width } ?: constraints.minWidth
        val height = drawn.maxOfOrNull { it.height } ?: constraints.minHeight
        layout(width, height) { drawn.forEach { it.place(0, 0) } }
    }
}

/**
 * The orders the header of [column] is measured in: none, the column's own, and where the rows can be in the order of
 * [several] of the [columns], the one it is the last of, since no other place in an order has more digits.
 */
private fun sortsOf(
    column: DataTableColumn<*>,
    columns: List<DataTableColumn<*>>,
    several: Boolean
): List<List<DataTableSort>> = buildList {
    val own = DataTableSort(column.key)
    add(emptyList())
    add(listOf(own))
    if (several) add(columns.filter { it.sorts && it.key != own.columnKey }.map { DataTableSort(it.key) } + own)
}

/**
 * How wide this part is with all the room it asks for: its widest by its intrinsic width, which a row of a name that
 * gives way and a mark beside it answers whole, or as it is measured with no bound where it cannot be asked, as a part
 * composed as it is measured cannot.
 */
private fun Measurable.widest(): Int = runCatching { maxIntrinsicWidth(Constraints.Infinity) }
    .getOrElse { measure(Constraints()).width }

/** The part of the layout a column's header or its cells are measured in. */
private data class FitSlot(
    val column: String,
    val header: Boolean
)

/** The part of the layout the table is drawn in, once its columns are measured. */
private data object TableSlot
