package com.pantrixui.android.components.container.topbar

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Velocity
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * How far a [PantrixTopBar] with a collapsing title has collapsed, and the scroll that collapses it.
 *
 * A bar given a state is [TopBarStyle.expandedHeight] tall, with its title in a large type in a band under the
 * navigation icon and the actions. As the content under it scrolls up the band closes, the title comes into the row,
 * and the bar is [TopBarStyle.height] tall. The content hands the bar its scroll with [topBarScroll]: the bar
 * collapses before the content moves, and opens again only once the content is back at its top, so the large title
 * does not come back in the middle of a list. A finger that leaves the bar between its two heights is followed by
 * the bar going on to the nearer, and a mouse wheel by the bar going on the way the wheel was last turned.
 *
 * The state is the app's, as a scroll state is: keep it with [rememberPantrixTopBarState], which survives a
 * configuration change, and read [collapsedFraction] for anything else that follows the bar.
 *
 * @param collapsedFraction how far the bar is collapsed to begin with: 0, all open, unless it is told.
 */
@Stable
public class PantrixTopBarState(collapsedFraction: Float = 0f) {
    private var fraction by mutableFloatStateOf(collapsedFraction.coerceIn(0f, 1f))

    /**
     * 0 while the bar is all open, 1 once it has collapsed. Set, it is kept between the two: set to 0, as a screen
     * that has just gone back to its top does, it opens the bar.
     */
    public var collapsedFraction: Float
        get() = fraction
        set(value) {
            fraction = value.coerceIn(0f, 1f)
        }

    /**
     * The pixels between the bar's two heights, which the bar sets as it is measured. None before that, and none for
     * a bar whose style has no band: a state with no range collapses nothing, and takes nothing of a scroll.
     */
    internal var collapseRange: Float by mutableFloatStateOf(0f)

    /**
     * What takes the bar on to the nearer height from between the two, or null to be there at once: the theme's
     * motion in a state that is remembered, and none where motion is reduced.
     */
    internal var settleSpec: AnimationSpec<Float>? = null

    private var settling: Job? = null

    /** How many scrolls the content has handed the bar: what a wheel waits on to know that its scroll is over. */
    private var scrolls = 0

    internal val nestedScrollConnection: NestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(
            available: Offset,
            source: NestedScrollSource
        ): Offset {
            scrolls++
            // A finger back on the content takes over from a bar that is still on its way.
            if (source == NestedScrollSource.UserInput) settling?.cancel()
            // Collapsing comes first: the content moves once the title is out of its way.
            return if (available.y >= 0f) Offset.Zero else take(available.y)
        }

        // Opening waits for what is left over, which the content has only at its top.
        override fun onPostScroll(
            consumed: Offset,
            available: Offset,
            source: NestedScrollSource
        ): Offset = if (available.y <= 0f) Offset.Zero else take(available.y)

        override suspend fun onPostFling(
            consumed: Velocity,
            available: Velocity
        ): Velocity {
            settle()
            return Velocity.Zero
        }
    }

    /**
     * Collapses or opens the bar by as much of [delta] as it has left to go, and says how much that was.
     *
     * A scroll it takes all of is said as it was given, to the last digit. Worked back from the fraction it would
     * come out a hair short, and content that is told a hair of its scroll is left over takes itself to be at its
     * end: its overscroll then stretches it by the rest of the pull, and hands the bar no more of it.
     */
    private fun take(delta: Float): Offset {
        val range = collapseRange
        val before = fraction
        val wanted = if (range > 0f) before - delta / range else before
        fraction = wanted.coerceIn(0f, 1f)
        // All of it was taken where it did not take the bar past one of its ends.
        val whole = range > 0f && wanted >= 0f && wanted <= 1f
        return Offset(x = 0f, y = if (whole) delta else (before - fraction) * range)
    }

    /** Goes on to the nearer of the two heights from between them. A bar at one of its heights stays. */
    internal suspend fun settle() {
        goTo(if (fraction < HALF_WAY) 0f else 1f)
    }

    /**
     * What a turn of a mouse wheel is followed by. A wheel has no finger to lift, and nothing says that its scroll
     * is over: once the content has handed the bar nothing for a moment, a bar left between its heights goes on the
     * way the wheel was turned, [up] to open and down to collapsed. A turn up that the content had no use for,
     * being at its top, opens the bar [atOnce]: the content hands the bar none of such a turn to open with.
     */
    internal suspend fun afterTheWheel(
        up: Boolean,
        atOnce: Boolean
    ) {
        if (!atOnce) {
            do {
                val seen = scrolls
                delay(WHEEL_QUIET_MS)
            } while (scrolls != seen)
        }
        if (atOnce || (fraction > 0f && fraction < 1f)) goTo(if (up) 0f else 1f)
    }

    /**
     * Goes on to [to], over the theme's motion or at once where there is none, and stops where a new scroll takes
     * over.
     */
    private suspend fun goTo(to: Float) {
        val from = fraction
        val spec = settleSpec
        if (from == to) return
        if (spec == null) {
            fraction = to
        } else {
            coroutineScope {
                settling = launch { animate(from, to, animationSpec = spec) { value, _ -> fraction = value } }
            }
        }
    }

    /** Holds the state's [Saver]. */
    public companion object {
        /** Keeps how far the bar had collapsed across a configuration change. */
        public val Saver: Saver<PantrixTopBarState, Float> = Saver(
            save = { it.collapsedFraction },
            restore = { PantrixTopBarState(it) }
        )
    }
}

/** A [PantrixTopBarState] that survives a configuration change, for a [PantrixTopBar] with a collapsing title. */
@Composable
public fun rememberPantrixTopBarState(): PantrixTopBarState {
    val state = rememberSaveable(saver = PantrixTopBarState.Saver) { PantrixTopBarState() }
    val motion = PantrixTheme.motion
    val duration = motion.duration(motion.normal)
    val easing = motion.standardEasing
    // Reduced motion leaves no way to go: the bar is at the nearer height at once.
    val spec = remember(duration, easing) { if (duration == 0) null else tween<Float>(duration, easing = easing.curve) }
    SideEffect { state.settleSpec = spec }
    return state
}

/**
 * Hands the scroll of the content this is on to [state], so that the top bar over it collapses as the content
 * scrolls up, and opens again once the content is back at its top. It watches a mouse wheel over the content too:
 * a wheel says nothing of when its scroll is over, and content at its top has no use for a wheel turned up.
 *
 * ```
 * val topBar = rememberPantrixTopBarState()
 * LazyColumn(modifier = Modifier.topBarScroll(topBar), contentPadding = padding) { ... }
 * ```
 */
public fun Modifier.topBarScroll(state: PantrixTopBarState): Modifier =
    nestedScroll(state.nestedScrollConnection).pointerInput(state) { followTheWheel(state) }

/**
 * Follows each turn of a mouse wheel over the content with what a lifted finger is followed by. A turn up that the
 * content has not taken, while the bar is not all open, is the bar's: it is taken here, so that nothing around the
 * content scrolls by it too.
 */
private suspend fun PointerInputScope.followTheWheel(state: PantrixTopBarState) {
    coroutineScope {
        var going: Job? = null
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent()
                val turned = event.changes.firstOrNull()?.scrollDelta?.y ?: 0f
                if (event.type == PointerEventType.Scroll && turned != 0f) {
                    val up = turned < 0f
                    val refused = up && state.collapsedFraction > 0f && event.changes.none { it.isConsumed }
                    if (refused) event.changes.forEach { it.consume() }
                    going?.cancel()
                    going = launch { state.afterTheWheel(up = up, atOnce = refused) }
                }
            }
        }
    }
}

/** A bar less than half collapsed opens when it is let go, and one half collapsed or more collapses. */
private const val HALF_WAY = 0.5f

/** How long the content hands the bar nothing before a wheel's scroll is taken to be over. */
private const val WHEEL_QUIET_MS = 150L
