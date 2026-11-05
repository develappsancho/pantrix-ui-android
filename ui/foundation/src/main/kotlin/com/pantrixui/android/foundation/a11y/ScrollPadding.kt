package com.pantrixui.android.foundation.a11y

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.requireDensity
import androidx.compose.ui.node.requireLayoutCoordinates
import androidx.compose.ui.node.requireLayoutDirection
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.relocation.BringIntoViewModifierNode
import androidx.compose.ui.relocation.bringIntoView

/**
 * Says what the content of a scroller keeps free at its ends, so that what is asked to be shown is shown inside it:
 * clear of a bar the content scrolls beneath, and not at the scroller's very edge.
 *
 * Whatever scrolls an element brings it into view when it takes the focus, and no further than the scroller's own
 * edge. Where the content scrolls beneath a bar, as a scaffold's content does that is padded by the bars' share,
 * that edge is behind the bar: the focus of a keyboard goes where it cannot be seen, and the page fails WCAG 2.2's
 * 2.4.11, Focus Not Obscured. With this on the content, every asking to show something in it, the focus's own and
 * any other, is made larger by [padding] as it passes, and the scroller shows the element that far from its edge:
 * above the bar.
 *
 * It goes on what is scrolled, inside the scroller, and adds no padding of its own: it says what the content has.
 * - On the content of a row or a column that scrolls, after the scroll and before the padding it speaks of:
 *   `Modifier.verticalScroll(state).scrollPadding(padding).padding(padding)`.
 * - On each item of a lazy list or grid whose `contentPadding` is [padding].
 *
 * A scroller that is asked for more than it holds scrolls nothing and hands the rest on as a drag of the user's,
 * which moves a sheet it stands in. So in a row or a column no more is asked for than the content reaches: what is
 * scrolled is found by its size, larger than its place, and the last element is shown as far from the edge as there
 * is content after it. In a lazy list, and where the content fits its scroller, how far the content goes cannot be
 * told, and all of [padding] is asked for: the content has to have that much at its ends, as it does where it was
 * given the same padding. A scroller inside is not touched by this: it shows the element as it does by itself, and
 * what is asked of the one around it comes through here.
 *
 * A focus ring asks for its own room where the content reaches that far ([focusRing]). In a lazy list it cannot:
 * there the list's content padding and this have the ring's room in them, [PantrixPlatform.focusRingReach].
 *
 * docs/guide/scroll-padding/SCROLL_PADDING_GUIDE.md has the whole of it, and the same for a project without this
 * library.
 *
 * @param padding what the content has at each end, inside the scroller: the bars' share a scaffold hands its
 *   content, a lazy list's `contentPadding`. Start and end follow the layout's direction. Where the scroller itself
 *   ends above the keyboard, as with `imePadding`, a bar at its foot is behind the keyboard and covers none of it:
 *   there the keyboard's inset is taken off, `padding - WindowInsets.ime.asPaddingValues()`, or what is typed is
 *   shown a bar's height too high.
 */
public fun Modifier.scrollPadding(padding: PaddingValues): Modifier = this then ScrollPaddingElement(padding)

private data class ScrollPaddingElement(val padding: PaddingValues) : ModifierNodeElement<ScrollPaddingNode>() {
    override fun create(): ScrollPaddingNode = ScrollPaddingNode(padding)

    override fun update(node: ScrollPaddingNode) {
        node.padding = padding
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "scrollPadding"
        properties["padding"] = padding
    }
}

/**
 * Stands between what asks to be shown and what scrolls it: an asking comes here first, from the element or from a
 * scroller inside that has shown it as far as it could, and goes on larger. The padding is read as the asking is
 * answered, so one that changes, as a bar's height does, is the one in force.
 */
private class ScrollPaddingNode(var padding: PaddingValues) :
    Modifier.Node(),
    BringIntoViewModifierNode {
    override suspend fun bringIntoView(
        childCoordinates: LayoutCoordinates,
        boundsProvider: () -> Rect?
    ) {
        bringIntoView { withPadding(childCoordinates, boundsProvider) }
    }

    /**
     * What [from] asked for, in this node's own coordinates and with the padding around it, or null once this node
     * or the one that asked is gone: an asking is answered for as long as its scroller is scrolling for it.
     */
    private fun withPadding(
        from: LayoutCoordinates,
        asked: () -> Rect?
    ): Rect? {
        val rect = if (isAttached && from.isAttached) asked() else null
        return rect?.let { theirs ->
            val own = requireLayoutCoordinates()
            val here = theirs.translate(own.localBoundingBoxOf(from, clipBounds = false).topLeft)
            own.withRoom(here, room(), unmeasured = true)
        }
    }

    /** The padding in pixels, each side where the layout's direction puts it, rounded as a padding is laid out. */
    private fun room(): Room {
        val direction = requireLayoutDirection()
        return with(requireDensity()) {
            Room(
                left = padding.calculateLeftPadding(direction).roundToPx().toFloat(),
                top = padding.calculateTopPadding().roundToPx().toFloat(),
                right = padding.calculateRightPadding(direction).roundToPx().toFloat(),
                bottom = padding.calculateBottomPadding().roundToPx().toFloat()
            )
        }
    }
}
