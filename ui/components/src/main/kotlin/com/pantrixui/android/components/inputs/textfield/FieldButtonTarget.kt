package com.pantrixui.android.components.inputs.textfield

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp

/**
 * A button in a field's box that keeps a touch target's width beside the text, in its middle, and only its own
 * height: the height a finger needs reaches into the room over and under the box, as Compose gives a small node its
 * target, so that the box keeps the height its style says.
 */
internal fun Modifier.wideAsATouchTarget(min: Dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints.copy(minWidth = 0))
    val width = maxOf(placeable.width, min.roundToPx()).coerceIn(constraints.minWidth, constraints.maxWidth)
    layout(width, placeable.height) { placeable.place((width - placeable.width) / 2, 0) }
}
