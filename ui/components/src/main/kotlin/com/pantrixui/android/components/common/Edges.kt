package com.pantrixui.android.components.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.primitives.thenIf

/**
 * A border of [width] in [color] around [shape], or none where [width] is none: Compose draws a border of no width a
 * hairline wide, and a style that sets a component's edge to nothing means no line.
 */
internal fun Modifier.edge(
    width: Dp,
    color: Color,
    shape: Shape
): Modifier = thenIf(width > 0.dp) { border(width, color, shape) }

/** [stroke] around [shape], or none where its width is none, as the other [edge]. */
internal fun Modifier.edge(
    stroke: BorderStroke,
    shape: Shape
): Modifier = thenIf(stroke.width > 0.dp) { border(stroke, shape) }
