package com.pantrixui.android.components.data.diffview

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import com.pantrixui.android.components.data.common.reveal
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

/**
 * What a [PantrixDiffView] holds from one composition to the next, for a screen that reads it or moves it: the
 * changes it shows, the one that is shown to its reader, and where its rows are scrolled to.
 *
 * ```
 * val compare = rememberDiffViewState()
 * PantrixDiffView(before = saved, after = edited, state = compare)
 * // The screen's own list of the changes, each a button that brings its change into view.
 * compare.changes.forEachIndexed { at, change ->
 *     PantrixButton(text = "Lines ${change.afterLines}", onClick = { scope.launch { compare.scrollToChange(at) } })
 * }
 * ```
 *
 * One state is one view's: two views given the same one would scroll each other.
 *
 * @property listState The state of the list the rows scroll in: how far they are scrolled, and which are in view.
 */
@Stable
public class DiffViewState(public val listState: LazyListState = LazyListState()) {
    /** The changes of what the view shows now, in their order: none before it has compared its texts. */
    public var changes: List<DiffChange> by mutableStateOf(emptyList())
        private set

    /**
     * The place among [changes] of the change shown to the reader, drawn with a bar down its start, or null for none.
     * [scrollToChange] sets it, and so do Alt and the down and up arrows in the view; a screen sets it itself to mark
     * a change without moving the view, and to null to take the mark away. A place no change has marks nothing.
     */
    public var shownChange: Int? by mutableStateOf(null)

    /** The view as it was last composed: where a change's rows are. */
    private var shown: DiffViewShown? by mutableStateOf(null)

    /**
     * Shows the change at [index] of [changes] and brings it into view, by the shorter way and no further than it has
     * to go: a change above comes to the top, one below to the foot, one taller than the view with its first row at
     * the top, and one in view already stays where it is. A change asked for before the view has compared its texts
     * and been laid out waits for that.
     *
     * @return whether there is such a change: false for a place [changes] has not.
     */
    public suspend fun scrollToChange(index: Int): Boolean {
        val view = snapshotFlow { shown?.takeIf { listState.layoutInfo.totalItemsCount > 0 } }.filterNotNull().first()
        val rows = view.rowsOf.getOrNull(index)
        if (rows != null) {
            shownChange = index
            snapshotFlow { listState.layoutInfo.totalItemsCount }.first { it == view.rowCount }
            listState.reveal(rows.last)
            listState.reveal(rows.first)
        }
        return rows != null
    }

    /** Takes the view as it is composed now. */
    internal fun shows(view: DiffViewShown) {
        shown = view
        changes = view.changes
    }
}

/**
 * A [DiffViewState] that is kept over what a saved state is kept over, as its list's is: a turn of the screen, a visit
 * to another screen and back. Which change is shown is not kept: the texts may be others by then.
 *
 * @param listState the state of the list the rows scroll in, for a screen that holds that one itself.
 */
@Composable
public fun rememberDiffViewState(listState: LazyListState = rememberLazyListState()): DiffViewState =
    remember(listState) { DiffViewState(listState) }

/**
 * A view as it was composed, for its state to find a change's rows in.
 *
 * @property changes The changes it shows.
 * @property rowsOf For each change, the places of its rows in the view's list: the rows it is drawn on.
 * @property rowCount How many things the view's list holds.
 */
internal class DiffViewShown(
    val changes: List<DiffChange>,
    val rowsOf: List<IntRange>,
    val rowCount: Int
)
