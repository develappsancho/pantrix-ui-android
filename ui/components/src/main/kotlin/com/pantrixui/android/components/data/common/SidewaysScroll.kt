package com.pantrixui.android.components.data.common

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.overscroll
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ScrollAxisRange
import androidx.compose.ui.semantics.horizontalScrollAxisRange
import androidx.compose.ui.semantics.scrollBy
import androidx.compose.ui.semantics.semantics
import com.pantrixui.android.components.elements.scrollbar.ScrollSpan
import kotlinx.coroutines.launch

/**
 * How far the parts of a view that stand side by side are scrolled sideways: one number for everything that moves
 * together, which each part reads as it is placed, so that a drag moves them all at once and builds none of them
 * again. A table has one for its header and every row, and a code block for its lines.
 *
 * Such a view scrolls its parts itself, and not with a `horizontalScroll` around them, because not all of it moves:
 * a table's pinned columns stay and the others pass under them, and a code block's line numbers stay while its lines
 * pass.
 */
@Stable
internal class SidewaysScroll {
    /** How far the parts are from their start, in pixels: nought at rest, [range] at their end. */
    var value: Float by mutableFloatStateOf(0f)
        private set

    /** How far they can go: what the parts that scroll are wider than their window by. */
    var range: Int by mutableIntStateOf(0)
        private set

    /** How wide the window is that they scroll in. */
    var window: Int by mutableIntStateOf(0)
        private set

    /** What a drag, a wheel and a fling move: no further than the two ends, and it says how much it took. */
    val scrollable: ScrollableState = ScrollableState { delta -> moveBy(delta) }

    /**
     * Puts the parts where a view that was on screen before had them. The view brings them inside its range when it
     * is laid out.
     */
    fun startAt(value: Float) {
        this.value = value
    }

    /** Moves the parts by [delta] pixels, no further than their two ends, and returns how far they went. */
    fun moveBy(delta: Float): Float {
        val to = (value + delta).coerceIn(0f, range.toFloat())
        val moved = to - value
        value = to
        return moved
    }

    /**
     * Takes the [range] and the [window] of a view whose parts were given their widths anew, and brings the parts
     * back inside them.
     */
    fun limitTo(
        range: Int,
        window: Int
    ) {
        this.range = range
        this.window = window
        if (value > range) value = range.toFloat()
    }

    /**
     * How far the parts are, as a scroll bar draws it, or null while they all fit. [fromTheRight] is a view read
     * from the right: its parts start there, and the thumb of a view at rest stands at the right end.
     */
    fun span(fromTheRight: Boolean): ScrollSpan? = if (range <= 0) {
        null
    } else {
        val gone = value / range
        ScrollSpan(
            shown = window.toFloat() / (window + range),
            before = if (fromTheRight) 1f - gone else gone,
            hidden = range.toFloat()
        )
    }
}

/**
 * Lets a drag, a fling and a wheel turned sideways scroll what [scroll] holds, and tells a screen reader and a test
 * how far it is and how to move it.
 *
 * A drag past an end is answered as Android answers one: it stretches what is dragged. It is the whole view that
 * stretches, the parts that stay in place with it: the effect is one for everything a drag holds, and a table whose
 * header stretched without its rows would come apart. What it moves is cut at the view's own edges.
 *
 * @param pastItsEnds whether a drag past an end is answered so. A view whose fixed parts are not to move at all, as
 *   the numbers and the bands of a code block, stops at its ends.
 */
@Composable
internal fun Modifier.scrollsSideways(
    scroll: SidewaysScroll,
    pastItsEnds: Boolean = true
): Modifier {
    val direction = LocalLayoutDirection.current
    val scope = rememberCoroutineScope()
    val overscroll = rememberOverscrollEffect().takeIf { pastItsEnds }
    val scrolls = scroll.range > 0
    return clipToBounds().overscroll(overscroll).scrollable(
        state = scroll.scrollable,
        orientation = Orientation.Horizontal,
        overscrollEffect = overscroll,
        enabled = scrolls,
        reverseDirection = ScrollableDefaults.reverseDirection(direction, Orientation.Horizontal, false)
    ).semantics {
        if (!scrolls) return@semantics
        horizontalScrollAxisRange = ScrollAxisRange(value = { scroll.value }, maxValue = { scroll.range.toFloat() })
        scrollBy { x, _ ->
            scope.launch { scroll.scrollable.animateScrollBy(x) }
            true
        }
    }
}
