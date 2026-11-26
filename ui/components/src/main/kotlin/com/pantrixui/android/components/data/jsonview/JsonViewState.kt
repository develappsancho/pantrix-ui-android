package com.pantrixui.android.components.data.jsonview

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
 * What a [PantrixJsonView] holds from one composition to the next, for a screen that reads it or moves it: where its
 * lines are scrolled to, and the way to bring the line of a value into view.
 *
 * ```
 * val view = rememberJsonViewState()
 * PantrixJsonView(json = json, selectedPath = path, onSelect = { path = it }, state = view)
 * // The value the caret stands in, in the text beside the view, brought into view as the caret moves.
 * LaunchedEffect(path) { path?.let { view.scrollToPath(it) } }
 * ```
 *
 * One state is one view's: two views given the same one would scroll each other.
 *
 * @property listState The state of the list the lines scroll in: how far they are scrolled, and which are in view.
 */
@Stable
public class JsonViewState(public val listState: LazyListState = LazyListState()) {
    /** The view as it was last composed: where [scrollToPath] finds a line, and how it opens the way to one. */
    private var shown: JsonViewShown? by mutableStateOf(null)

    /**
     * Brings the line of the value at [path] into view, by the shorter way and no further than it has to go: a line
     * above comes to the top, one below to the foot, and one in view already stays where it is. A view that is as
     * tall as its lines, in a page that scrolls, asks the page to bring the line into its view, as little as that.
     *
     * A line folded away inside an object or an array is shown first: the view that keeps what is open by itself
     * opens the way to it, as its reader would; the view that takes `expanded` asks its `onExpandedChange` for the
     * way, with the paths that lead to the value added, as a press asks, and the line is brought once the view is
     * composed with them.
     *
     * A path asked for before the view was first laid out, from the effect of the screen that first shows it, waits
     * for that.
     *
     * @param path the value's path, as [jsonViewPaths] writes one: the empty string for the text's own value,
     *   `/user/tags/0` for the first of `user`'s `tags`.
     * @return whether the line is in view: false where [path] leads to nothing in the document, and in a text that is
     *   not JSON.
     */
    public suspend fun scrollToPath(path: String): Boolean {
        val first = snapshotFlow { shown?.takeIf { listState.layoutInfo.totalItemsCount > 0 } }.filterNotNull().first()
        val way = first.root?.wayTo(path)
        val view = if (way != null && first.indexOf(path) < 0) first.opened(way) else first
        val index = if (way == null) -1 else view.indexOf(path)
        if (index >= 0) bring(view, index + view.before)
        return index >= 0
    }

    /** The view composed after [way] was asked to be open in this one. */
    private suspend fun JsonViewShown.opened(way: Set<String>): JsonViewShown {
        open(way)
        return snapshotFlow { shown }.filterNotNull().first { it !== this }
    }

    /** Brings what is at [item] of [view]'s list into view: in the list, and in what the view stands in. */
    private suspend fun bring(
        view: JsonViewShown,
        item: Int
    ) {
        // The list holds the lines it was composed with once it has been laid out with them.
        snapshotFlow { listState.layoutInfo.totalItemsCount }.first { it == view.lines.size + view.before }
        listState.reveal(item)
        listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == item }?.let { placed ->
            view.bring(placed.offset, placed.offset + placed.size)
        }
    }

    /** Takes the view as it is composed now. */
    internal fun shows(view: JsonViewShown) {
        shown = view
    }
}

/**
 * A [JsonViewState] that is kept over what a saved state is kept over, as its list's is: a turn of the screen, a visit
 * to another screen and back.
 *
 * @param listState the state of the list the lines scroll in, for a screen that holds that one itself.
 */
@Composable
public fun rememberJsonViewState(listState: LazyListState = rememberLazyListState()): JsonViewState =
    remember(listState) { JsonViewState(listState) }

/**
 * A view as it was composed, for its state to find a line in and to open the way to one.
 *
 * @property root The document's value, or null for a text that is not JSON.
 * @property lines The lines the view shows.
 * @property before How many things the list holds over the lines: the note over a text that is not JSON.
 * @property open Asks for these paths to be open, beside what is open already.
 * @property bring Asks what the view stands in to bring a part of its list into its view, the list's whole width, from
 *   where it starts to where it ends below the start of the list's lines, in pixels, as the list's items are placed.
 */
internal class JsonViewShown(
    val root: JsonNode?,
    val lines: List<JsonLine>,
    val before: Int,
    val open: (Set<String>) -> Unit,
    val bring: suspend (top: Int, bottom: Int) -> Unit
) {
    /** The place among [lines] of the line a value at [path] starts on, or -1 where it is folded away or nowhere. */
    fun indexOf(path: String): Int = lines.indexOfFirst { it.walked && it.path == path }
}
