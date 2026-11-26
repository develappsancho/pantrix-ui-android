package com.pantrixui.android.components.chart.common

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.Layout
import com.pantrixui.android.foundation.testing.pantrixTestTag
import kotlin.math.roundToInt

/**
 * What a chart with no value to show shows in its plot in the place of the theme's words for it: the caller's own
 * [content], with its middle where the words' middle would be, [middle] as the plot's last layout has it, and the
 * plot's middle before there is one. It has the plot's room at the most, and is found by a screen reader after the
 * plot, which then says nothing of having no data: the content says what it says.
 */
@Composable
internal fun ChartEmpty(
    middle: () -> Offset?,
    look: ChartLook,
    content: @Composable () -> Unit
) {
    Layout(
        content = { Box { content() } },
        modifier = Modifier.pantrixTestTag(look.tag?.let { "$it.Empty" })
    ) { measurables, constraints ->
        val placeable = measurables.first().measure(constraints.copy(minWidth = 0, minHeight = 0))
        layout(constraints.maxWidth, constraints.maxHeight) {
            // Where the plot's geometry puts it, as it is drawn: from the left, whichever way lines run.
            val at = middle() ?: Offset(constraints.maxWidth / 2f, constraints.maxHeight / 2f)
            placeable.place((at.x - placeable.width / 2f).roundToInt(), (at.y - placeable.height / 2f).roundToInt())
        }
    }
}
