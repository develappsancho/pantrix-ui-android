package com.pantrixui.android.components.elements.scrollbar

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * How far a scroller is along what it holds.
 *
 * @property shown The share of what it holds that is on the screen: what a scroll bar's thumb is long by.
 * @property before The share of what is off the screen that lies before what is on it: where the thumb stands.
 * @property hidden How much is off the screen, in pixels: what a thumb dragged from one end to the other scrolls by.
 */
internal data class ScrollSpan(
    val shown: Float,
    val before: Float,
    val hidden: Float
) {
    /**
     * Where the thumb starts along a track of [track] pixels, and how long it is there: never shorter than [least],
     * so that a long document's thumb can still be caught.
     */
    fun thumb(
        track: Float,
        least: Float
    ): Pair<Float, Float> {
        val length = (track * shown).coerceIn(minOf(least, track), track)
        return before * (track - length) to length
    }

    /** How long the screen is, in the pixels of [hidden]: what a scroll counts as far when it is longer. */
    val viewport: Float get() = if (shown < 1f) hidden * shown / (1f - shown) else 0f
}

/**
 * How far this list is along its lines, or null while it has nothing to scroll. A list knows the lines on the screen
 * and how many there are in all, not how tall the others are: they are taken to be as tall as the ones it sees, which
 * a document's lines nearly are.
 */
internal fun LazyListState.span(): ScrollSpan? {
    val info = layoutInfo
    val seen = info.visibleItemsInfo
    val scrolls = canScrollForward || canScrollBackward
    if (seen.isEmpty() || !scrolls) return null
    val viewport = (info.viewportEndOffset - info.viewportStartOffset).toFloat()
    val average = seen.sumOf { it.size }.toFloat() / seen.size
    val hidden = average * info.totalItemsCount + info.beforeContentPadding + info.afterContentPadding - viewport
    return if (hidden > 0f) {
        val before = when {
            !canScrollBackward -> 0f
            !canScrollForward -> 1f
            else -> ((seen.first().index * average - seen.first().offset) / hidden).coerceIn(0f, 1f)
        }
        ScrollSpan(shown = viewport / (viewport + hidden), before = before, hidden = hidden)
    } else {
        null
    }
}

/**
 * Puts this list straight at the place [before] of the way along what is off the screen, as [span] counts it: at the
 * row there, the rows taken to be as tall as the ones on the screen. A list scrolled by pixels builds every row it
 * passes, to learn how tall it is; one far drag of a long list's thumb would build thousands of them in one frame.
 */
internal fun LazyListState.jumpTo(before: Float) {
    val info = layoutInfo
    val seen = info.visibleItemsInfo
    if (seen.isEmpty() || info.totalItemsCount == 0) return
    val viewport = (info.viewportEndOffset - info.viewportStartOffset).toFloat()
    val average = seen.sumOf { it.size }.toFloat() / seen.size
    if (average <= 0f) return
    val hidden = average * info.totalItemsCount + info.beforeContentPadding + info.afterContentPadding - viewport
    val top = before.coerceIn(0f, 1f) * hidden.coerceAtLeast(0f)
    val index = (top / average).toInt().coerceIn(0, info.totalItemsCount - 1)
    requestScrollToItem(index, (top - index * average).roundToInt())
}

/** The bar of a lazy list: moved by pixels for a short drag of its thumb, and put straight where a far one asks. */
internal fun LazyListState.scrollBar(): ScrollBar = ScrollBar(
    span = { span() },
    scrollBy = { dispatchRawDelta(it) },
    moving = { isScrollInProgress },
    jumpTo = { jumpTo(it) }
)

/** How far this scroller is along what it holds, or null while it has nothing to scroll. */
internal fun ScrollState.span(): ScrollSpan? {
    if (maxValue <= 0 || maxValue == Int.MAX_VALUE) return null
    val viewport = viewportSize.toFloat()
    return ScrollSpan(
        shown = viewport / (viewport + maxValue),
        before = value.toFloat() / maxValue,
        hidden = maxValue.toFloat()
    )
}

/**
 * One scroll bar of a view: how far its scroller is, and how to move it.
 *
 * @property span How far the scroller is along what it holds, or null while it has nothing to scroll: asked each
 *   time the bar is drawn.
 * @property scrollBy Moves the document by so many pixels: what a mouse that drags the thumb a little asks for.
 * @property moving Whether the document is being scrolled now.
 * @property jumpTo Puts the document straight at the place that is a share of the way along what is off the screen,
 *   as [span]'s `before` says it, or null where scrolling by pixels is as good: what a drag of the thumb farther than
 *   a screen asks for. A lazy list scrolled by pixels builds every row it passes, and a far drag of a long one's thumb
 *   would build thousands in one frame.
 */
internal class ScrollBar(
    val span: () -> ScrollSpan?,
    val scrollBy: (Float) -> Unit,
    val moving: () -> Boolean,
    val jumpTo: ((Float) -> Unit)? = null
)

/**
 * The view's scroll bars: a thumb along its side for [down] and, where the document scrolls sideways, one along its
 * foot for [across]. A thumb is as long as the share of the document on the screen, and stands where that share is.
 * The side's bar stands at the end of what the view holds: at the left where that is read from the right, as
 * Android has its own. A screen's own content takes the same bar through `pantrixVerticalScroll` and
 * `pantrixScrollBar`.
 *
 * Under a finger a thumb shows while the document moves and fades after: a finger scrolls the document itself, and the
 * bar only says where it is. While a mouse points at the view a thumb is there as long as there is something to
 * scroll, darker under the mouse, which can drag it.
 *
 * The bars are drawn over what the view holds and listen before it, as the view itself: a strip of their own over
 * the lines would take the finger from the list under it. Only a mouse that presses a thumb's strip is kept from the
 * lines.
 *
 * @param color what a thumb is drawn in, at a share of its strength.
 * @param topRoom room left free at the top of the side's bar, for what stands in the view's corner.
 * @param direction the direction what the view holds is read in: the one around it, unless the view sets its own,
 *   as a document of code does.
 */
@Composable
internal fun Modifier.scrollBars(
    down: ScrollBar,
    across: ScrollBar?,
    color: Color,
    topRoom: Dp,
    direction: LayoutDirection = LocalLayoutDirection.current
): Modifier {
    val motion = PantrixTheme.motion
    var mouse by remember { mutableStateOf(false) }
    val atLeft = direction == LayoutDirection.Rtl
    // The bar under the mouse or in its grip: the side's, the foot's, or neither.
    var held by remember { mutableStateOf<ScrollBar?>(null) }
    val fade = tween<Float>(motion.duration(motion.normal), easing = motion.standardEasing.curve)
    val downStrength by animateFloatAsState(strengthOf(down, held, mouse), fade, label = "ScrollBarDown")
    val acrossStrength by animateFloatAsState(strengthOf(across, held, mouse), fade, label = "ScrollBarAcross")
    return drawWithContent {
        drawContent()
        val bars = BarGeometry(size, topRoom.toPx(), THUMB_LEAST.toPx(), SCROLLBAR_ROOM.toPx(), atLeft)
        val thick = THUMB_WIDTH.toPx()
        val inset = THUMB_INSET.toPx()
        down.span()?.let { span ->
            val (start, length) = bars.thumb(span, vertical = true)
            val corner = Offset(if (atLeft) inset else size.width - inset - thick, bars.top + start)
            drawRoundRect(color.faded(downStrength), corner, Size(thick, length), CornerRadius(thick / 2))
        }
        across?.span()?.let { span ->
            val (start, length) = bars.thumb(span, vertical = false)
            val corner = Offset(start, size.height - inset - thick)
            drawRoundRect(color.faded(acrossStrength), corner, Size(length, thick), CornerRadius(thick / 2))
        }
    }.pointerInput(down, across, topRoom, atLeft) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.first()
                mouse = change.type == PointerType.Mouse
                val room = SCROLLBAR_ROOM.toPx()
                val bars = BarGeometry(size.toSize(), topRoom.toPx(), THUMB_LEAST.toPx(), room, atLeft)
                val over = bars.barAt(change.position, down, across).takeIf { change.type == PointerType.Mouse }
                if (event.type == PointerEventType.Press && over != null) {
                    change.consume()
                    dragThumb(over, vertical = over === down, bars)
                }
                held = over.takeIf { event.type != PointerEventType.Exit }
            }
        }
    }
}

/** How strongly a bar is drawn: darker in the mouse's grip, at rest while it has a use, and not at all otherwise. */
private fun strengthOf(
    bar: ScrollBar?,
    held: ScrollBar?,
    mouse: Boolean
): Float = when {
    bar == null -> 0f
    held === bar -> HELD
    mouse || bar.moving() -> AT_REST
    else -> 0f
}

private fun Color.faded(strength: Float): Color = copy(alpha = alpha * strength)

/**
 * Follows a mouse that pressed [bar]'s strip until it lets go, moving the document as far as the thumb is moved: by
 * pixels, or straight to its place where that is farther than a screen and the bar can put it there. The lines under
 * the strip are told nothing of it.
 */
private suspend fun AwaitPointerEventScope.dragThumb(
    bar: ScrollBar,
    vertical: Boolean,
    bars: BarGeometry
) {
    while (true) {
        val change = awaitPointerEvent(PointerEventPass.Initial).changes.first()
        if (!change.pressed) return
        val along = change.positionChange().let { if (vertical) it.y else it.x }
        bar.span()?.let { span ->
            val by = span.scrolledBy(along, bars.track(vertical), bars.least)
            val jumpTo = bar.jumpTo
            if (jumpTo != null && abs(by) > span.viewport && span.hidden > 0f) {
                jumpTo((span.before + by / span.hidden).coerceIn(0f, 1f))
            } else {
                bar.scrollBy(by)
            }
        }
        change.consume()
    }
}

/**
 * Where a view's scroll bars are, in the view's own pixels.
 *
 * @property top Where the side's bar starts: under what stands in the view's corner.
 * @property least The shortest a thumb is drawn.
 * @property room How wide the strip along an edge is that a mouse catches a thumb by.
 * @property atLeft Whether the side's bar stands along the view's left edge: where the view is read from the right.
 */
internal class BarGeometry(
    private val size: Size,
    val top: Float,
    val least: Float,
    private val room: Float,
    private val atLeft: Boolean = false
) {
    /** How long the track of the side's bar is, or of the foot's. */
    fun track(vertical: Boolean): Float = if (vertical) (size.height - top).coerceAtLeast(0f) else size.width

    /** Where the thumb of a bar that is at [span] starts along its track, and how long it is. */
    fun thumb(
        span: ScrollSpan,
        vertical: Boolean
    ): Pair<Float, Float> = span.thumb(track(vertical), least)

    /**
     * The bar whose strip [position] is in, of those that have something to scroll: the side's along the view's end,
     * under [top], and the foot's along its bottom. Where the two strips meet, the side's.
     */
    fun barAt(
        position: Offset,
        down: ScrollBar,
        across: ScrollBar?
    ): ScrollBar? {
        val atTheSide = if (atLeft) position.x <= room else position.x >= size.width - room
        return when {
            atTheSide && position.y >= top && down.span() != null -> down
            position.y >= size.height - room && across?.span() != null -> across
            else -> null
        }
    }
}

/**
 * How far the document moves, in pixels, when the thumb is dragged [along] a track of [track] pixels: the thumb goes
 * from one end of the track to the other while the document goes from its start to its end.
 */
internal fun ScrollSpan.scrolledBy(
    along: Float,
    track: Float,
    least: Float
): Float {
    val free = track - thumb(track, least).second
    return if (free > 0f) along * hidden / free else 0f
}

/** How wide the strip along the edge is that a scroll bar is drawn in and a mouse catches it by. */
internal val SCROLLBAR_ROOM = 12.dp

private val THUMB_WIDTH = 4.dp
private val THUMB_INSET = 2.dp
private val THUMB_LEAST = 24.dp
private const val AT_REST = 0.4f
private const val HELD = 0.7f
