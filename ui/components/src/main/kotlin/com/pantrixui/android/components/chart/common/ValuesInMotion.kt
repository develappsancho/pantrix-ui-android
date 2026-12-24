package com.pantrixui.android.components.chart.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Stable
import com.pantrixui.android.foundation.token.motion.PantrixMotion

/**
 * The values a chart draws while they are on their way: a chart comes in from where its places start, and when its
 * values change each goes from what it was to what it is.
 *
 * What moves is the value and not where it is drawn: a chart that is given another size is drawn in it at once,
 * and a value that has not changed stands where the chart has it.
 *
 * The values are kept by a key, a run of them for each: a series of a chart with axes, the slices of a pie. With
 * the system's reduced motion nothing moves: the chart is whole from its first frame, and a change is drawn as it
 * is.
 */
@Stable
internal class ValuesInMotion(still: Boolean) {
    /** How much of the chart has come in: nought to one. */
    val shown = Animatable(if (still) 1f else 0f)

    /** How far the values are from what they were to what they are: nought to one. */
    private val arrived = Animatable(1f)
    private var places: List<Any> = emptyList()
    private var from: Map<String, List<Double?>> = emptyMap()
    private var to: Map<String, List<Double?>> = emptyMap()

    /**
     * The [values] kept under [key] as they are drawn now: on their way where they are changing, and themselves
     * otherwise.
     */
    fun valuesOf(
        key: String,
        values: List<Double?>
    ): List<Double?> {
        val share = arrived.value
        val target = to[key]
        if (share >= 1f || target != values) return values
        val before = from[key]
        return values.mapIndexed { index, value ->
            // A value that was not there comes up from nought.
            value?.let { (before?.getOrNull(index) ?: 0.0).let { was -> was + (it - was) * share } }
        }
    }

    /**
     * How far the values under [key] are on their way to [values]: nought to one, and one once they are there. Null
     * where they have not set out for them: the chart has been given them and not told of it yet.
     */
    fun shareOf(
        key: String,
        values: List<Double?>
    ): Float? = arrived.value.takeIf { to[key] == values }

    /** Brings the chart in, once. */
    suspend fun comeIn(motion: PantrixMotion) {
        if (shown.value >= 1f) return
        val millis = motion.duration(motion.slow * COMING_IN)
        val easing = motion.emphasizedEasing.curve
        if (millis == 0) shown.snapTo(1f) else shown.animateTo(1f, tween(millis, easing = easing))
    }

    /**
     * Takes [next], the values under each key, at the places [at] for what the chart shows from now on. Where the
     * places are those it had, each value goes there from what is drawn at the moment; a chart of other places is
     * drawn as it is, since a value has no place to come from.
     */
    suspend fun moveTo(
        next: Map<String, List<Double?>>,
        at: List<Any>,
        motion: PantrixMotion
    ) {
        if (next == to && at == places) return
        val known = to.isNotEmpty() && at == places
        val drawn = next.keys.associateWith { key -> to[key]?.let { was -> between(key, was) } ?: emptyList() }
        places = at
        from = drawn
        to = next
        val millis = motion.duration(motion.slow)
        if (!known || millis == 0) {
            arrived.snapTo(1f)
        } else {
            arrived.snapTo(0f)
            arrived.animateTo(1f, tween(millis, easing = motion.standardEasing.curve))
        }
    }

    /** What is drawn at the moment for the values under [key], which were on their way to [was]. */
    private fun between(
        key: String,
        was: List<Double?>
    ): List<Double?> {
        val share = arrived.value
        val before = from[key]
        return was.mapIndexed { index, value ->
            value?.let { (before?.getOrNull(index) ?: 0.0).let { old -> old + (it - old) * share } }
        }
    }

    private companion object {
        /** A chart comes in over twice the theme's long transition: it is the largest thing that moves. */
        const val COMING_IN = 2
    }
}
