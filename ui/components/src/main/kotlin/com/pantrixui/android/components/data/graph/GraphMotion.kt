package com.pantrixui.android.components.data.graph

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.geometry.lerp

/**
 * The move of a graph's cards from where one layout put them to where the next does: a card that is in both glides
 * from its old box to its new one, one that is new comes in as the move goes on, and one that went away is gone at
 * once. While they move, the view moves with the card the change came from, so that it stays where it was on the
 * screen.
 */
@Stable
internal class GraphMotion {
    /** The layout the cards move from, or null where they stand where [to] puts them. */
    private var from: GraphPlan? by mutableStateOf(null)

    /** The layout the cards move to: the graph's as it is now. */
    var to: GraphPlan? by mutableStateOf(null)
        private set

    /** How far along the move is: nought where it starts, one where it is over. */
    var progress: Float by mutableFloatStateOf(1f)
        private set

    /** Whether the cards are moving. */
    val moving: Boolean get() = from != null && progress < 1f

    /** Where [node]'s card stands on the ground at this point of the move. */
    fun boxOf(node: Int): Rect {
        val plan = checkNotNull(to)
        val target = plan.boxOf(node)
        val old = from?.takeIf { moving }?.let { before -> before.shownAs(plan.shape.nodes[node].key) } ?: return target
        return lerp(old, target, progress)
    }

    /** How much of [node]'s card is drawn: all of one there before the move, and more of a new one as it goes. */
    fun alphaOf(node: Int): Float {
        val before = from?.takeIf { moving } ?: return 1f
        return if (before.shownAs(checkNotNull(to).shape.nodes[node].key) != null) 1f else progress
    }

    /** The box of the card of [key] in this layout, or null where it is not shown in it. */
    private fun GraphPlan.shownAs(key: String): Rect? = shape.keys[key]?.takeIf(shape::isShown)?.let(::boxOf)

    /**
     * The way of the shown link [link] at this point of the move, and how much of it is drawn: a link that was there
     * before goes from its old way to its new one, and a new one comes in.
     */
    fun wayOf(link: Int): Pair<FloatArray, Float>? {
        val plan = to
        val target = plan?.ways?.get(link) ?: return null
        // A link is the same link in both where the caller gave the same links.
        val old = from?.takeIf { moving && it.shape.links === plan.shape.links }?.ways?.get(link)
        return when {
            old != null && old.size == target.size -> {
                FloatArray(target.size) { old[it] + (target[it] - old[it]) * progress } to 1f
            }

            moving -> {
                target to progress
            }

            else -> {
                target to 1f
            }
        }
    }

    /**
     * Moves from what is shown now to [plan], in [millis] with [easing], keeping the card of [anchor] where it is on
     * the screen of [state]: at once where [millis] is nought or nothing was shown before.
     */
    suspend fun moveTo(
        plan: GraphPlan,
        state: GraphState,
        anchor: String?,
        millis: Int,
        easing: Easing
    ) {
        val before = to
        to = plan
        val panFrom = state.pan
        val panTo = before?.let { anchored(it, plan, state, anchor) }
        if (before == null || millis == 0) {
            from = null
            progress = 1f
            if (panTo != null) state.pan = state.bounded(panTo)
            return
        }
        from = before
        progress = 0f
        try {
            animate(0f, 1f, animationSpec = tween(millis, easing = easing)) { share, _ ->
                progress = share
                if (panTo != null && panFrom.isSpecified) state.pan = lerp(panFrom, panTo, share)
            }
        } finally {
            progress = 1f
            from = null
            if (panTo != null) state.pan = state.bounded(panTo)
        }
    }

    /**
     * Where the view is to be moved for [anchor]'s card to stand where it stood on the screen when [old] was shown,
     * now that [new] is: null where there is nothing to keep, no anchor, or a card that is not in both.
     */
    private fun anchored(
        old: GraphPlan,
        new: GraphPlan,
        state: GraphState,
        anchor: String?
    ): Offset? {
        val was = anchor?.let { old.shownAs(it) }
        val now = anchor?.let { new.shownAs(it) }
        return if (was == null || now == null || !state.pan.isSpecified) {
            null
        } else {
            state.pan + (was.topLeft - now.topLeft) * state.zoom
        }
    }
}
