package com.pantrixui.android.components.common

import android.annotation.SuppressLint
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor

/**
 * The fill of a small control, with what a pointer over it and a press lay on it: as large as the box it stands in,
 * cut to [shape], and under what the control holds.
 *
 * A control that is cut to its shape as a whole cuts what it holds as well: a badge on the corner of its icon loses
 * the part that reaches past the fill. Here the fill alone is cut. Put it first in the box, and give the control's own
 * press no indication: this draws it.
 *
 * @param source the control's interactions, which its press and its hover are drawn from.
 * @param shape what the fill and its marks are cut to.
 * @param ink the control's content colour, which the marks are a share of.
 * @param fill draws the fill, and the edge of a control that has one.
 */
@SuppressLint("ModifierParameter") // What draws the fill: the box takes no modifier of its own.
@Composable
internal fun BoxScope.ControlFill(
    source: InteractionSource,
    shape: Shape,
    ink: Color,
    fill: Modifier
) {
    Box(
        modifier = Modifier
            .matchParentSize()
            .clip(shape)
            // A clip in a shape makes a node of the box, which holds nothing to read.
            .semantics { hideFromAccessibility() }
            .then(fill)
            .underAPointer(source, ink)
            .indication(source, pantrixPressIndicationWithColor(ink))
    )
}
