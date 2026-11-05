package com.pantrixui.android.components.common

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color

/**
 * Fills the control faintly in [color] while a pointer is over it, under what it holds: what a press would choose. A
 * mouse or a stylus hovers over a control; a finger hovers over nothing, and a control that cannot be pressed reports
 * no pointer over it. Put it after the control's clip and fill, so that it is drawn on the fill and in its shape.
 */
internal fun Modifier.underAPointer(
    source: InteractionSource,
    color: Color
): Modifier = composed {
    val hovered by source.collectIsHoveredAsState()
    drawBehind {
        if (hovered) drawRect(color.copy(alpha = color.alpha * HOVER_ALPHA))
    }
}

/** How much of a control's colour is laid under it while a pointer is over it. */
private const val HOVER_ALPHA = 0.08f
