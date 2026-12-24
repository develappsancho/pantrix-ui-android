package com.pantrixui.android.components.chart.common

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.pantrixui.android.components.common.Said

/**
 * Says politely to a screen reader what the keys have gone to in a chart, [words] of it, each time they go on: a chart
 * is one stop for Tab, so its description is all a reader hears of it, and what the arrows point at is otherwise only
 * drawn in the tooltip.
 *
 * It is in the tree from when the chart has the keys' focus, which its [source] tells, and says nothing until they go
 * somewhere: words that come into a place a reader knows already are said, where a place that comes with its words in
 * it is passed over by some.
 */
@Composable
internal fun SaidByKeys(
    source: InteractionSource,
    words: () -> String?
) {
    val focused by source.collectIsFocusedAsState()
    if (focused) Said(words().orEmpty())
}
