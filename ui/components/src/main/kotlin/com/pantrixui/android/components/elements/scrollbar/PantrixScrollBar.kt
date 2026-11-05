package com.pantrixui.android.components.elements.scrollbar

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Scrolls this content up and down by [state], as `Modifier.verticalScroll` does, with Pantrix's scroll bar along its
 * side: a page of text, a form, a settings screen that is taller than its window.
 *
 * The bar is the one Pantrix's own views of documents draw. Its thumb is as long as the share of the content on the
 * screen, and stands where that share is. It shows while the content moves and fades after, since a finger scrolls
 * the content itself; a mouse over it shows it darker, and can drag it. It stands at the end of the content, at the
 * left where the layout is read from the right, and is drawn over the content rather than beside it: the content
 * keeps its width.
 *
 * The scroll and the bar come together, so that the bar stands over the window the content scrolls in, not on the
 * content that scrolls under it:
 * ```
 * val scroll = rememberScrollState()
 * Column(Modifier.fillMaxSize().pantrixVerticalScroll(scroll)) {
 *     Article()
 * }
 * ```
 * A lazy list scrolls by itself, and takes its bar with [pantrixScrollBar].
 *
 * @param state how far the content is scrolled, as `rememberScrollState()` gives it.
 * @param enabled whether a drag and the bar scroll the content: the bar is drawn either way, while the content moves.
 * @param color what the thumb is drawn in, at a share of its strength: the theme's `textSecondary` where it is not
 *   given. On a fill, the colour written on it.
 */
@Composable
public fun Modifier.pantrixVerticalScroll(
    state: ScrollState,
    enabled: Boolean = true,
    color: Color = Color.Unspecified
): Modifier {
    val bar = remember(state) {
        ScrollBar(
            span = { state.span() },
            scrollBy = { state.dispatchRawDelta(it) },
            moving = { state.isScrollInProgress }
        )
    }
    val thumb = color.takeOrElse { PantrixTheme.colors.textSecondary }
    // The bar before the scroll: it is drawn over the window the content scrolls in, and does not move with it.
    return this
        .scrollBars(down = bar, across = null, color = thumb, topRoom = 0.dp)
        .verticalScroll(state, enabled = enabled)
}

/**
 * Pantrix's scroll bar along the side of a lazy list, which scrolls by its own [state]: the one
 * [pantrixVerticalScroll] draws, on the list's own modifier.
 *
 * A lazy list knows the rows on the screen and how many there are, not how tall the others are: the thumb takes them
 * to be as tall as the ones it sees, which the rows of a list mostly are. Where they are not, the thumb's length
 * changes a little as they come by.
 *
 * ```
 * val list = rememberLazyListState()
 * LazyColumn(modifier = Modifier.fillMaxSize().pantrixScrollBar(list), state = list) {
 *     items(orders, key = { it.id }) { order -> OrderRow(order) }
 * }
 * ```
 *
 * @param state the list's state, the one the list is given.
 * @param color what the thumb is drawn in, at a share of its strength: the theme's `textSecondary` where it is not
 *   given.
 */
@Composable
public fun Modifier.pantrixScrollBar(
    state: LazyListState,
    color: Color = Color.Unspecified
): Modifier {
    val bar = remember(state) {
        ScrollBar(
            span = { state.span() },
            scrollBy = { state.dispatchRawDelta(it) },
            moving = { state.isScrollInProgress }
        )
    }
    val thumb = color.takeOrElse { PantrixTheme.colors.textSecondary }
    return scrollBars(down = bar, across = null, color = thumb, topRoom = 0.dp)
}
