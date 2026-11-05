package com.pantrixui.android.foundation.adaptive

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Keeps the content no wider than `PantrixTheme.layout.maxContentWidth`: on a large tablet on its side a page's text
 * stays a width that is read, and the rest of the room is left beside it. Below the class that bounds it, the content
 * takes all the room it is given.
 *
 * Where the content is narrower than its room, this takes the room and lays the content in it by [alignment]: at the
 * start, under a title that starts there, or in the middle.
 * ```
 * Column(
 *     Modifier
 *         .verticalScroll(scroll)
 *         .padding(horizontal = PantrixTheme.layout.margin)
 *         .maxContentWidth()
 * ) { … }
 * ```
 * The bound is that of the window in effect, or of a component's own box handed on as the window, and follows the
 * window as its class changes. Without a bounded width to fill, the content is measured as it is.
 *
 * @param alignment where the content stands in a room wider than it may be: at the start by default.
 */
@Composable
public fun Modifier.maxContentWidth(alignment: Alignment.Horizontal = Alignment.Start): Modifier =
    this then MaxContentWidthElement(PantrixTheme.layout.maxContentWidth, alignment)

/** The bound is read where the modifier is made: a theme's measures are not followed by a node that reads them. */
private data class MaxContentWidthElement(
    val widest: Dp,
    val alignment: Alignment.Horizontal
) : ModifierNodeElement<MaxContentWidthNode>() {
    override fun create(): MaxContentWidthNode = MaxContentWidthNode(widest, alignment)

    /** A node is measured again when its element changes: a new bound or alignment needs nothing more. */
    override fun update(node: MaxContentWidthNode) {
        node.widest = widest
        node.alignment = alignment
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "maxContentWidth"
        properties["widest"] = widest
        properties["alignment"] = alignment
    }
}

/** Measures the content no wider than [widest], and lays it in its room by [alignment]. */
private class MaxContentWidthNode(
    var widest: Dp,
    var alignment: Alignment.Horizontal
) : Modifier.Node(), LayoutModifierNode {
    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        val bound = if (widest == Dp.Infinity) Constraints.Infinity else widest.roundToPx()
        if (!constraints.hasBoundedWidth || bound >= constraints.maxWidth) {
            val placeable = measurable.measure(constraints)
            return layout(placeable.width, placeable.height) { placeable.placeRelative(0, 0) }
        }
        val placeable = measurable.measure(
            constraints.copy(minWidth = minOf(constraints.minWidth, bound), maxWidth = bound)
        )
        val room = constraints.maxWidth
        return layout(room, placeable.height) {
            placeable.place(alignment.align(placeable.width, room, layoutDirection), 0)
        }
    }
}
