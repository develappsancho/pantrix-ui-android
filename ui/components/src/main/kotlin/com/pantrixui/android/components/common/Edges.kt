package com.pantrixui.android.components.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.divider.DividerDash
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

/**
 * A border of [width] in [color] around [shape], broken into dashes by [dash] from the shape's start, or the solid
 * [edge] where [dash] is null. It is drawn inside the shape, as a solid border is, so that a dashed edge takes no more
 * room than a solid one.
 */
internal fun Modifier.edge(
    width: Dp,
    color: Color,
    shape: Shape,
    dash: DividerDash?
): Modifier = when {
    dash == null -> edge(width, color, shape)

    width <= 0.dp -> this

    else -> drawWithCache {
        val stroke = width.toPx()
        val inset = stroke / 2
        val outline = shape.createOutline(Size(size.width - stroke, size.height - stroke), layoutDirection, this)
        val dashes = PathEffect.dashPathEffect(floatArrayOf(dash.dash.toPx(), dash.gap.toPx()))
        val line = Stroke(width = stroke, pathEffect = dashes)
        onDrawBehind { translate(inset, inset) { drawOutline(outline, color, style = line) } }
    }
}
