package com.pantrixui.android.components.data.lazytreeview

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import com.pantrixui.android.components.data.common.TreeShape
import com.pantrixui.android.components.data.common.reveal
import kotlinx.coroutines.flow.first

/**
 * What a [PantrixLazyTreeView] holds from one composition to the next, for a screen that reads it or moves it: where
 * its rows are scrolled to, and the way to bring a row into view.
 *
 * ```
 * val tree = rememberTreeViewState()
 * PantrixLazyTreeView(nodes = document, expanded = open, onExpandedChange = { open = it }, state = tree)
 * // The row the reader chose in the text, brought into view once the tree shows it.
 * LaunchedEffect(chosen) { tree.scrollToKey(chosen) }
 * ```
 *
 * One state is one tree's: two trees given the same one would scroll each other.
 *
 * @property listState The state of the list the rows scroll in: how far they are scrolled, and which are in view.
 */
@Stable
public class TreeViewState(public val listState: LazyListState = LazyListState()) {
    /** The tree as it was last composed: where [scrollToKey] finds a row. */
    private var shown: TreeShape? by mutableStateOf(null)

    /**
     * Brings the row of [key] into view at once, by the shorter way and no further than it has to go: a row above
     * comes to the top, one below to the foot. Nothing happens for a row in view already, and for a node that is not
     * shown: one in a closed branch, or one a filter leaves out.
     *
     * A row whose branches were opened in the same moment is shown once the tree has been composed with them: a
     * screen brings it into view from an effect of that change, as `LaunchedEffect(key) { state.scrollToKey(key) }`.
     * Which rows are in view is known once the tree has been laid out: a key asked for before that, from the effect
     * of the screen that first shows the tree, waits for the tree to be composed and laid out, and a row in view then
     * stays where it is.
     */
    public suspend fun scrollToKey(key: String) {
        snapshotFlow { shown?.let { shape -> shape.indexOf(key) < 0 || listState.layoutInfo.visibleItemsInfo.any() } }
            .first { it == true }
        val index = shown?.indexOf(key) ?: -1
        if (index >= 0) listState.reveal(index)
    }

    /** Takes the tree as it is composed now. */
    internal fun shows(shape: TreeShape) {
        shown = shape
    }
}

/**
 * A [TreeViewState] that is kept over what a saved state is kept over, as its list's is: a turn of the screen, a
 * visit to another screen and back.
 *
 * @param listState the state of the list the rows scroll in, for a screen that holds that one itself.
 */
@Composable
public fun rememberTreeViewState(listState: LazyListState = rememberLazyListState()): TreeViewState =
    remember(listState) { TreeViewState(listState) }
