package com.pantrixui.android.foundation.a11y

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.requireDensity
import androidx.compose.ui.node.requireLayoutCoordinates
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.relocation.bringIntoView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 * Whether a focus ring should be visible right now: the element is focused, no modal overlay is shown over it, and
 * the focus came by the keyboard, or the theme shows the ring for every focus
 * ([PantrixPlatform.showFocusRingOnlyForKeyboard]).
 *
 * How the focus came is Compose's own `androidx.compose.ui.input.InputMode`, Touch or Keyboard: a key press puts the
 * window in keyboard mode and a touch takes it out. It says nothing of how precise the pointing device is.
 *
 * Under a modal overlay the focus stays where it was, to be there again when the overlay closes, but no key reaches
 * it: the ring is not shown there until the overlay has closed ([PantrixModalLayer]).
 *
 * @param interactionSource the element's interaction source: the ring follows the focus it reports.
 */
@Composable
public fun rememberFocusRingVisible(interactionSource: InteractionSource): Boolean {
    val focused by interactionSource.collectIsFocusedAsState()
    val keyboardDriven = LocalInputModeManager.current.inputMode == InputMode.Keyboard
    val onlyKeyboard = LocalPantrixPlatform.current.showFocusRingOnlyForKeyboard
    // The overlays are asked after only where the focus is: nothing else is composed again when one opens or closes.
    return focused && !isUnderModalLayer() && (!onlyKeyboard || keyboardDriven)
}

/**
 * Draws the focus ring around the element, outside its bounds.
 *
 * The ring is [width] wide and leaves a gap as wide between itself and the element, so it stays apart from the
 * element's own fill and border: a button filled in the ring's colour is still told apart from its ring. Its corners
 * follow [shape], grown by the gap and the ring, so a rounded element gets a ring with the same centre of curvature.
 * A [width] of nothing draws no ring.
 *
 * The ring is drawn, not laid out, so it takes no space. Put the modifier before any `clip` or layer in the element's
 * own chain, which would cut it off, and leave the element room: an ancestor that clips cuts it off as well. [inset]
 * draws it inside the bounds instead, for an element as wide or as tall as its container — a list row, a pane
 * divider — whose ring outside would run past the container's edges.
 *
 * Whatever scrolls the element brings it into view when it takes the focus, and no further than its own edge. As the
 * ring appears it asks for the room it is drawn in as well, so that a row or a column that scrolls shows the ring
 * whole and not the element with a side of its ring cut. Only what can be scrolled to is asked for: at the very end
 * of what a scroller holds there is nothing past the element, and the scroller's content needs that room as
 * padding, the ring and its gap, twice [width] ([PantrixPlatform.focusRingReach]). A lazy list is asked for the
 * element alone: how far its items go on cannot be told from an item. There the room is the list's content padding,
 * and each item says so with [scrollPadding].
 *
 * @param interactionSource the element's interaction source, whose focus decides whether the ring is drawn.
 * @param color the ring's colour: the theme's `focusRing`, or on a fill what is written on that fill, so that the ring
 *   reads there as the text does.
 */
@Composable
public fun Modifier.focusRing(
    interactionSource: InteractionSource,
    shape: Shape,
    color: Color,
    width: Dp,
    inset: Boolean = false
): Modifier {
    val visible = rememberFocusRingVisible(interactionSource)
    // A ring of no width is none: Compose would draw it a hairline wide.
    return if (!visible || width <= 0.dp) {
        this
    } else {
        val shown = if (inset) this else then(RingInViewElement(width))
        shown.drawWithCache {
            val stroke = width.toPx()
            // How far the middle of the stroke lies outside the bounds: past a gap as wide as the ring, and half the
            // ring. Inset, it lies half the ring inside them, so the stroke ends at the bounds.
            val grow = if (inset) -stroke / 2 else stroke + stroke / 2
            val outline = ringShape(shape, grow).createOutline(
                size = Size(size.width + grow * 2, size.height + grow * 2),
                layoutDirection = layoutDirection,
                density = this
            )
            onDrawWithContent {
                drawContent()
                translate(left = -grow, top = -grow) { drawOutline(outline, color, style = Stroke(stroke)) }
            }
        }
    }
}

/**
 * [shape] with each corner grown by [grow] pixels, so the ring's corners share the element's centres of curvature. A
 * shape without corners of its own keeps its outline, drawn at the ring's size.
 */
private fun CacheDrawScope.ringShape(
    shape: Shape,
    grow: Float
): Shape {
    if (shape !is CornerBasedShape) return shape

    fun CornerSize.grown(): CornerSize = CornerSize((toPx(size, this@ringShape) + grow).coerceAtLeast(0f))
    return shape.copy(
        topStart = shape.topStart.grown(),
        topEnd = shape.topEnd.grown(),
        bottomEnd = shape.bottomEnd.grown(),
        bottomStart = shape.bottomStart.grown()
    )
}

/**
 * Asks whatever scrolls the element to show its ring with it: the element's bounds and, around them, the gap and
 * the ring, each [width] wide, as far as there is something to scroll to. It is on the element only while the ring
 * is drawn, so the asking is done as it comes on, which is when the ring appears.
 *
 * Compose has asked for the element's own bounds by then, as the focus came. A request that holds an earlier one is
 * answered in its place, and the scroller goes the little further.
 */
private data class RingInViewElement(val width: Dp) : ModifierNodeElement<RingInViewNode>() {
    override fun create(): RingInViewNode = RingInViewNode(width)

    override fun update(node: RingInViewNode) {
        node.width = width
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "focusRingInView"
        properties["width"] = width
    }
}

private class RingInViewNode(var width: Dp) : Modifier.Node() {
    override fun onAttach() {
        coroutineScope.launch { bringIntoView { roomOfTheRing() } }
    }

    /**
     * The element's bounds, and past each of its edges as much of the ring's reach as what is scrolled has there
     * ([withRoom]). Where nothing that is scrolled is found, the element's own bounds are asked for, which is what
     * Compose asks by itself: a lazy list places its items one by one in a place of its own size, and how far they
     * go on cannot be told from here.
     */
    private fun roomOfTheRing(): Rect? {
        // Asked for as long as a scroller is scrolling for it, which may be after the ring has gone.
        if (!isAttached) return null
        val own = requireLayoutCoordinates()
        val reach = with(requireDensity()) { width.toPx() } * RING_AND_GAP
        val bounds = Rect(left = 0f, top = 0f, right = own.size.width.toFloat(), bottom = own.size.height.toFloat())
        return own.withRoom(bounds, Room(left = reach, top = reach, right = reach, bottom = reach), unmeasured = false)
    }
}
