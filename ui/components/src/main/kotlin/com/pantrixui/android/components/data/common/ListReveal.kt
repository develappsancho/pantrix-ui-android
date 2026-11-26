package com.pantrixui.android.components.data.common

import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState

/**
 * Brings the item at [index] into view by the shorter way: one above the view to its top, one below to its foot, and
 * one partly in view no further than all of it shows. The top and the foot are inside the room a list leaves before
 * and after its items, where the list scrolls them to its first and its last.
 */
internal suspend fun LazyListState.reveal(index: Int) {
    val info = layoutInfo
    val start = info.viewportStartOffset + info.beforeContentPadding
    val end = info.viewportEndOffset - info.afterContentPadding
    val item = info.visibleItemsInfo.firstOrNull { it.index == index }
    val first = info.visibleItemsInfo.firstOrNull()?.index
    if (item != null) {
        // In view, or partly: no further than all of it shows.
        val past = (item.offset - start).coerceAtMost(0) + (item.offset + item.size - end).coerceAtLeast(0)
        if (past != 0) scrollBy(past.toFloat())
    } else if (first == null || index < first) {
        scrollToItem(index)
    } else {
        scrollToItem(index)
        // At the top where the list goes on far enough below it, and at the foot of a list that ends: to the foot.
        val now = layoutInfo
        val placed = now.visibleItemsInfo.firstOrNull { it.index == index } ?: return
        scrollBy((placed.offset + placed.size - (now.viewportEndOffset - now.afterContentPadding)).toFloat())
    }
}
