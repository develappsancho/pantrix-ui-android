package com.pantrixui.android.components.data.graph

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import kotlinx.coroutines.flow.first

/**
 * What a [PantrixGraph] holds from one composition to the next, for a screen that reads it or moves it: how close the
 * graph is looked at, where it is moved to, and the way to look closer, further off, at all of it or at one card.
 *
 * ```
 * val graph = rememberGraphState(initialZoom = 0.7f)
 * PantrixGraph(nodes = cards, links = links, state = graph) { node -> Card(node) }
 * // The card the reader chose in the text, brought into view once the graph shows it.
 * LaunchedEffect(chosen) { graph.bringIntoView(chosen) }
 * PantrixText(text = "${(graph.zoom * 100).roundToInt()}%")
 * ```
 *
 * One state is one graph's: two graphs given the same one would move each other.
 *
 * @param initialZoom how close the graph is looked at when it is first shown: one is its own size.
 * @property zoomRange How far off and how close the graph can be looked at: from a quarter of its size to twice it by
 *   default.
 */
@Stable
@Suppress("TooManyFunctions") // A view's moves and zooms, each by its name.
public class GraphState(
    initialZoom: Float = 1f,
    @Suppress("MagicNumber") // The range is written out, so that the signature shows it.
    public val zoomRange: ClosedFloatingPointRange<Float> = 0.25f..2f
) {
    /** How close the graph is looked at: one is its own size, a half half of it. */
    public var zoom: Float by mutableFloatStateOf(initialZoom.coerceIn(zoomRange))
        private set

    /** Whether the graph can be looked at closer than it is. */
    public val canZoomIn: Boolean get() = zoom < zoomRange.endInclusive * (1f - CLOSE)

    /** Whether it can be looked at from further off than it is. */
    public val canZoomOut: Boolean get() = zoom > zoomRange.start * (1f + CLOSE)

    /**
     * Where the corner of the graph's ground stands in its view, in pixels: unspecified until the graph is first laid
     * out, which puts it at the view's start, within the room around the cards.
     */
    internal var pan: Offset by mutableStateOf(Offset.Unspecified)

    /** How large the view is, in pixels, as it was last laid out. */
    internal var view: Size by mutableStateOf(Size.Zero)

    /** How the graph was last laid out, or null before it was. */
    internal var plan: GraphPlan? by mutableStateOf(null)

    /** The room around the cards, in pixels. */
    internal var padding: Float = 0f

    /**
     * How much of the view's bottom the graph's own zoom buttons take, in pixels, and nought without them. The cards
     * are fitted over it, and can be moved out from under it.
     */
    internal var foot: Float = 0f

    /** How much of the view's height is the cards': what the zoom buttons leave, in a view that is not all buttons. */
    private val open: Float get() = (view.height - foot).takeIf { it > padding * 2 } ?: view.height

    /** Whether the graph is laid out from the right, as Arabic is: it starts at the view's right then. */
    internal var rtl: Boolean = false

    /** How long a move into view takes, in milliseconds, nought where the system asks for less motion; its easing. */
    internal var glide: Pair<Int, Easing> = 0 to LinearEasing

    /** Whether a fit was asked for before the graph was laid out, to be done once it is. */
    private var fitAsked = false

    /** Looks a step closer, about the middle of the view, as far as [zoomRange] allows. */
    public fun zoomIn() {
        zoomBy(STEP)
    }

    /** Looks a step further off, about the middle of the view, as far as [zoomRange] allows. */
    public fun zoomOut() {
        zoomBy(1f / STEP)
    }

    /** Looks at the graph [zoom] times its size, about the middle of the view, within [zoomRange]. */
    public fun zoomTo(zoom: Float) {
        zoomBy(zoom / this.zoom)
    }

    /**
     * Fits the shown cards to the view, with the room around them, and sets them in its middle: a graph larger than
     * its view is looked at from as far off as that takes, within [zoomRange], and a smaller one at its own size.
     * Asked before the graph is laid out, it is done once it is.
     */
    public fun fit() {
        val plan = plan
        if (plan == null || view.width <= 0f || view.height <= 0f) {
            fitAsked = true
            return
        }
        fitAsked = false
        val room = Size(view.width - padding * 2, open - padding * 2)
        val fits = minOf(room.width / plan.width.coerceAtLeast(1f), room.height / plan.height.coerceAtLeast(1f), 1f)
        zoom = fits.coerceIn(zoomRange)
        pan = Offset((view.width - plan.width * zoom) / 2f, (open - plan.height * zoom) / 2f)
        pan = bounded(pan)
    }

    /**
     * Brings the card of [key] into view, with the room around the cards, by the shorter way and no further than it
     * has to go, gliding there with the theme's motion: a card in view stays where it is, and one larger than the
     * view shows its start. Nothing happens for a node that is not shown: one under a closed node.
     *
     * A card that was opened to in the same moment is shown once the graph has been laid out with it: a screen brings
     * it into view from an effect of that change, as `LaunchedEffect(key) { state.bringIntoView(key) }`. Asked before
     * the graph is laid out, it waits for that.
     */
    public suspend fun bringIntoView(key: String) {
        snapshotFlow { plan?.takeIf { view.width > 0f && pan.isSpecified } }.first { it != null }
        val plan = plan ?: return
        val node = plan.shape.keys[key]
        if (node == null || !plan.shape.isShown(node)) return
        glideTo(panShowing(plan.boxOf(node)))
    }

    /** Moves the view to [target] with the theme's motion, or at once where it asks for none. */
    internal suspend fun glideTo(target: Offset) {
        val (millis, easing) = glide
        if (millis == 0 || target == pan) {
            pan = bounded(target)
            return
        }
        val from = pan
        animate(0f, 1f, animationSpec = tween(millis, easing = easing)) { share, _ ->
            pan = bounded(Offset(from.x + (target.x - from.x) * share, from.y + (target.y - from.y) * share))
        }
    }

    /** Where the view is moved to as little as shows [box] of the ground, with the room around it. */
    internal fun panShowing(box: Rect): Offset {
        val shown = Rect(
            left = box.left * zoom + pan.x,
            top = box.top * zoom + pan.y,
            right = box.right * zoom + pan.x,
            bottom = box.bottom * zoom + pan.y
        )

        // Laid out from the right, a card larger than the view shows its right side, where it starts.
        fun moveFor(
            start: Float,
            end: Float,
            size: Float,
            fromEnd: Boolean
        ): Float = when {
            end - start > size - padding * 2 -> if (fromEnd) size - padding - end else padding - start
            start < padding -> padding - start
            end > size - padding -> size - padding - end
            else -> 0f
        }
        val x = moveFor(shown.left, shown.right, view.width, fromEnd = rtl)
        return Offset(pan.x + x, pan.y + moveFor(shown.top, shown.bottom, open, fromEnd = false))
    }

    /**
     * Looks [by] times closer, or under one that many times further off, within [zoomRange], keeping the point
     * [about] of the view where it is: the view's middle where none is told.
     */
    internal fun zoomBy(
        by: Float,
        about: Offset? = null
    ) {
        val next = (zoom * by).coerceIn(zoomRange)
        if (!pan.isSpecified) {
            zoom = next
            return
        }
        val pivot = about ?: Offset(view.width / 2f, view.height / 2f)
        val ratio = next / zoom
        zoom = next
        pan = bounded(Offset(pivot.x - (pivot.x - pan.x) * ratio, pivot.y - (pivot.y - pan.y) * ratio))
    }

    /**
     * Moves the ground [by] so far in the view, as far as its bounds allow: a graph larger than its view along a way
     * moves until its edge, with the room around it, reaches the view's, and one that fits does not move along it.
     * Gives how far it moved.
     */
    internal fun panBy(by: Offset): Offset {
        if (!pan.isSpecified) return Offset.Zero
        val before = pan
        pan = bounded(pan + by, moving = true)
        return pan - before
    }

    /**
     * [pan] kept within the ground's bounds: where the ground is larger than its view along a way, between its end at
     * the view's end and its start at the view's start, the room around it within; and where it fits, within the
     * view. [moving] the ground by a drag or a wheel, along a way it fits it stays where it was.
     */
    internal fun bounded(
        pan: Offset,
        moving: Boolean = false
    ): Offset {
        val plan = plan ?: return pan
        val was = this.pan.takeIf { moving && it.isSpecified }
        return Offset(
            boundedAlong(pan.x, plan.width * zoom, view.width, was?.x),
            boundedAlong(pan.y, plan.height * zoom, open, was?.y)
        )
    }

    /** [at] along one way, for ground [size] long in a view [room] long, as [bounded] keeps it. */
    private fun boundedAlong(
        at: Float,
        size: Float,
        room: Float,
        was: Float?
    ): Float = if (size + padding * 2 > room) {
        at.coerceIn(room - size - padding, padding)
    } else {
        (was ?: at).coerceIn(minOf(padding, room - size - padding), maxOf(padding, room - size - padding))
    }

    /**
     * Takes the graph as it was laid out last, in a view of [size], and puts the ground at the view's start the first
     * time, or fits it where a fit was asked for before. Nothing changes where neither the layout nor the view did:
     * a move of the cards from one layout to the next moves the view by itself. [foot] is how much of the view's bottom
     * the graph's own zoom buttons take.
     */
    internal fun laidOut(
        plan: GraphPlan,
        size: Size,
        foot: Float = 0f
    ) {
        val asBefore = plan === this.plan && size == view && foot == this.foot
        if (asBefore && pan.isSpecified) return
        this.plan = plan
        this.foot = foot
        view = size
        pan = if (pan.isSpecified) {
            bounded(pan)
        } else {
            bounded(Offset(if (rtl) size.width - plan.width * zoom - padding else padding, padding))
        }
        if (fitAsked) fit()
    }

    internal companion object {
        /** How many times closer a step of [zoomIn] looks, and a step of [zoomOut] further off. */
        internal const val STEP = 1.2f

        /** How near an end of the zoom's range counts as at it. */
        private const val CLOSE = 0.001f

        /** A saver of the zoom and where the ground stands, for a state of [zoomRange]. */
        internal fun saver(zoomRange: ClosedFloatingPointRange<Float>): Saver<GraphState, List<Float>> = Saver(
            save = { listOf(it.zoom, it.pan.x, it.pan.y) },
            restore = { saved ->
                GraphState(saved[0], zoomRange).also { state ->
                    if (!saved[1].isNaN()) state.pan = Offset(saved[1], saved[2])
                }
            }
        )
    }
}

/**
 * A [GraphState] that is kept over what a saved state is kept over: a turn of the screen, a visit to another screen
 * and back.
 *
 * @param initialZoom how close the graph is looked at when it is first shown: one is its own size.
 * @param zoomRange how far off and how close the graph can be looked at: from a quarter of its size to twice it by
 *   default.
 */
@Composable
@Suppress("MagicNumber") // The range is written out, so that the signature shows it.
public fun rememberGraphState(
    initialZoom: Float = 1f,
    zoomRange: ClosedFloatingPointRange<Float> = 0.25f..2f
): GraphState = rememberSaveable(zoomRange, saver = GraphState.saver(zoomRange)) {
    GraphState(initialZoom, zoomRange)
}
