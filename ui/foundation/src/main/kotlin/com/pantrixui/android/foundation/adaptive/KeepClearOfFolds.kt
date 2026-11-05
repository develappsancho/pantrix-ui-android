package com.pantrixui.android.foundation.adaptive

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.offset
import androidx.compose.ui.unit.toSize
import kotlin.math.ceil

/**
 * Keeps what this node holds off a hinge that hides a strip of the window, where one crosses the node: the side of
 * the hinge where the node has less room is left empty, and what the node holds is laid out on the other.
 *
 * A device of two screens has such a hinge between them ([WindowFold.isOccluding]), and what is drawn under it is not
 * seen. A node that reaches a little past it, a list a little wider than one screen or a bar along a whole edge, puts
 * what it holds on the screen it mostly lies on. A fold that hides nothing, a foldable's, which is one screen however
 * it is held, is not kept clear of: what is drawn across it is seen.
 *
 * ```
 * Box(Modifier.fillMaxSize()) {
 *     Inbox()
 *     // A bar along the whole bottom edge keeps to one screen of the two.
 *     Toolbar(Modifier.align(Alignment.BottomCenter).fillMaxWidth().keepClearOfFolds())
 * }
 * ```
 *
 * Where a hinge runs through the middle of a node, keeping clear of it halves the node: `PantrixTwoPane` lays out
 * what a node holds on both sides of it instead. Here the node keeps to one side, the start one where both have as
 * much room.
 *
 * The node is measured by the place it was given when it was last placed: as it is placed again after moving,
 * across a hinge or off it, it is measured again. Along the axis a hinge it keeps clear of crosses, it takes all the
 * room it is given, whatever its content's size: otherwise the empty side would make it larger, and so further across
 * the hinge, at each pass. In a room that is not bounded along that axis, as in a row that scrolls, it keeps clear of
 * nothing.
 */
public fun Modifier.keepClearOfFolds(): Modifier = this then KeepClearOfFoldsElement

/**
 * What is left empty along each edge of a node to keep what it holds off the hinges [folds] says cross it, in pixels:
 * the room on the side of each hinge where the node has less, and the hinge's own strip.
 *
 * @param folds the window's folds, in the coordinates of the window the node is in. Only those that hide a strip of
 *   the window count.
 * @param node where the node stands in that window, and how large it is.
 */
internal fun keptClearOf(
    folds: List<WindowFold>,
    node: Rect,
    layoutDirection: LayoutDirection
): KeptClear {
    var kept = KeptClear.None
    val size = node.size
    folds.filter { it.isOccluding }.forEach { fold ->
        val strip = fold.bounds.translate(-node.topLeft)
        if (!strip.crosses(size)) return@forEach
        kept = if (fold.orientation == FoldOrientation.Vertical) {
            val left = strip.left
            val right = size.width - strip.right
            val keepsTheLeft = if (left == right) layoutDirection == LayoutDirection.Ltr else left > right
            if (keepsTheLeft) {
                kept.copy(right = maxOf(kept.right, size.width - strip.left))
            } else {
                kept.copy(left = maxOf(kept.left, strip.right))
            }
        } else {
            if (strip.top >= size.height - strip.bottom) {
                kept.copy(bottom = maxOf(kept.bottom, size.height - strip.top))
            } else {
                kept.copy(top = maxOf(kept.top, strip.bottom))
            }
        }
    }
    return kept
}

/**
 * What a node leaves empty along each of its edges, in pixels and whatever the layout direction: left is left.
 */
internal data class KeptClear(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    companion object {
        val None: KeptClear = KeptClear(0f, 0f, 0f, 0f)
    }
}

private data object KeepClearOfFoldsElement : ModifierNodeElement<KeepClearOfFoldsNode>() {
    override fun create(): KeepClearOfFoldsNode = KeepClearOfFoldsNode()

    override fun update(node: KeepClearOfFoldsNode) = Unit

    override fun InspectorInfo.inspectableProperties() {
        name = "keepClearOfFolds"
    }
}

/**
 * Pads what it holds by [keptClearOf], for the folds of the window the node is in and where the node was last
 * placed. A fold that moves, as a device is turned, or a node that is placed elsewhere, measures it again.
 */
private class KeepClearOfFoldsNode :
    Modifier.Node(),
    LayoutModifierNode,
    GlobalPositionAwareModifierNode,
    CompositionLocalConsumerModifierNode {
    /** Where the node stands in its window and how large it is, as it was last placed; null before. */
    private var placed: Rect? by mutableStateOf(null)

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        val node = placed
        val window = currentValueOf(LocalPantrixWindow)
        val kept = if (node == null) KeptClear.None else keptClearOf(window.posture.folds, node, layoutDirection)
        // Whole pixels, and never less than the strip: what the node holds starts after the hinge, not on its edge.
        // Only along an axis whose room is bounded, which the node then fills.
        val across = constraints.hasBoundedWidth && kept.left + kept.right > 0f
        val down = constraints.hasBoundedHeight && kept.top + kept.bottom > 0f
        val left = if (across) ceil(kept.left).toInt() else 0
        val right = if (across) ceil(kept.right).toInt() else 0
        val top = if (down) ceil(kept.top).toInt() else 0
        val bottom = if (down) ceil(kept.bottom).toInt() else 0
        val placeable = measurable.measure(constraints.offset(horizontal = -(left + right), vertical = -(top + bottom)))
        val width = if (across) constraints.maxWidth else constraints.constrainWidth(placeable.width)
        val height = if (down) constraints.maxHeight else constraints.constrainHeight(placeable.height)
        return layout(width, height) { placeable.place(left, top) }
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        val rect = Rect(coordinates.positionInItsWindow(currentValueOf(LocalWindowFrame)), coordinates.size.toSize())
        if (rect != placed) placed = rect
    }
}
