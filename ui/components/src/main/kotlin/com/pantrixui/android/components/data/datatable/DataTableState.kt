package com.pantrixui.android.components.data.datatable

import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.common.SidewaysScroll

/**
 * What a [PantrixDataTable] holds from one composition to the next, for a screen that reads it, keeps it or changes
 * it: where the rows are scrolled to, how far the columns are scrolled sideways, and the widths the columns were
 * given at the ends of their headers.
 *
 * ```
 * val table = rememberDataTableState()
 * val scope = rememberCoroutineScope()
 * PantrixDataTable(rows = orders, columns = columns, state = table)
 * PantrixButton(text = total, onClick = { scope.launch { table.animateScrollToColumn("total") } })
 * PantrixButton(text = reset, onClick = { table.columnWidths = emptyMap() })
 * ```
 *
 * One state is one table's: two tables given the same one would scroll each other's columns.
 *
 * @property listState The state of the list the rows scroll in, where the table is told a height.
 */
@Stable
public class DataTableState(public val listState: LazyListState = LazyListState()) {
    /**
     * The widths columns were given after the table laid them out, by their keys: by the arrow keys at the end of a
     * resizable column's header, by a screen reader there, or by the screen itself, which may write them. A width
     * kept from the last visit goes in here, and an empty map gives every column back the width the table makes it.
     * A column that is not named is as wide as the table makes it.
     */
    public var columnWidths: Map<String, Dp> by mutableStateOf(emptyMap())

    /** How far the columns are scrolled, which the header and every row are placed by. */
    internal val scroll: SidewaysScroll = SidewaysScroll()

    /** The table as it was last laid out: where [scrollToColumn] finds a column. */
    private var shown: TableGeometry? = null

    /**
     * How far the columns are scrolled from their start, in pixels: nought at rest. Their start is at the right
     * where the table is read from there.
     */
    public val columnScroll: Float get() = scroll.value

    /** How far the columns can be scrolled, in pixels: nought while every column fits the table. */
    public val columnScrollRange: Float get() = scroll.range.toFloat()

    /**
     * Scrolls the columns [pixels] further from their start at once, or back towards it by a negative distance, no
     * further than their two ends. Returns how far they went.
     */
    public suspend fun scrollColumnsBy(pixels: Float): Float = scroll.scrollable.scrollBy(pixels)

    /**
     * Scrolls the columns as [scrollColumnsBy] does, with the motion a fling has.
     *
     * @param pixels how far the columns scroll, in pixels: further from their start, or back towards it where it is
     *   less than nought.
     */
    public suspend fun animateScrollColumnsBy(pixels: Float): Float = scroll.scrollable.animateScrollBy(pixels)

    /**
     * Brings the column with [columnKey] into view at once, by the shorter way, and no further than it has to go.
     * Nothing happens for a column that is in view already, one that is pinned, or one the table does not have.
     */
    public suspend fun scrollToColumn(columnKey: String) {
        scrollColumnsBy(awayFrom(columnKey))
    }

    /** Brings the column with [columnKey] into view as [scrollToColumn] does, with a motion. */
    public suspend fun animateScrollToColumn(columnKey: String) {
        animateScrollColumnsBy(awayFrom(columnKey))
    }

    /** Takes the table as it is laid out now, and brings the columns back inside what they can scroll. */
    internal fun shows(geometry: TableGeometry) {
        shown = geometry
        scroll.limitTo(geometry.scrollRange, geometry.middleViewport)
    }

    /** How far the columns have to go for the column with [columnKey] to be in their window. */
    private fun awayFrom(columnKey: String): Float {
        val table = shown
        val column = table?.columns?.firstOrNull { it.key == columnKey && it.zone == Zone.Middle }
        return if (table == null || column == null) {
            0f
        } else {
            val left = column.x - scroll.value
            awayFromTheWindow(left, left + column.width, table.middleViewport.toFloat())
        }
    }

    /** Holds [saver]. */
    public companion object {
        /**
         * Keeps how far the columns are scrolled and the widths they were given, for a state that is to come back
         * as it was: `rememberSaveable(saver = DataTableState.saver(listState)) { DataTableState(listState) }`.
         * Where the rows are is [listState]'s own to keep.
         */
        public fun saver(listState: LazyListState): Saver<DataTableState, Any> = listSaver(
            save = { state ->
                listOf<Any>(state.scroll.value) + state.columnWidths.flatMap { listOf(it.key, it.value.value) }
            },
            restore = { saved ->
                DataTableState(listState).apply {
                    scroll.startAt(saved.first() as Float)
                    columnWidths = saved.drop(1).chunked(2).associate { (key, width) ->
                        key as String to (width as Float).dp
                    }
                }
            }
        )
    }
}

/**
 * A [DataTableState] that is kept over what a saved state is kept over: a turn of the screen, a visit to another
 * screen and back.
 *
 * @param listState the state of the list the rows scroll in, for a screen that holds that one itself.
 */
@Composable
public fun rememberDataTableState(listState: LazyListState = rememberLazyListState()): DataTableState =
    rememberSaveable(listState, saver = DataTableState.saver(listState)) { DataTableState(listState) }
