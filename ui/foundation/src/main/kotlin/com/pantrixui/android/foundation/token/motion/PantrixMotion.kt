package com.pantrixui.android.foundation.token.motion

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import com.pantrixui.android.foundation.platform.systemReduceMotion

/**
 * Durations and easings.
 *
 * `EnterTransition`/`ExitTransition` are deliberately absent: they cannot honour the `@Immutable`
 * contract's equality requirement, and putting them here would break the stability discipline the
 * library enforces elsewhere.
 *
 * @property fast A quick transition, in milliseconds: a button's press.
 * @property normal The usual transition, in milliseconds.
 * @property slow A long transition, in milliseconds.
 * @property standardEasing The curve most transitions follow: a button's press.
 * @property emphasizedEasing The curve for a transition meant to be noticed.
 * @property reduceMotion Whether the system's accessibility setting asks for less motion, as [rememberSystemMotion]
 *   reads it. [duration] is then 0, and a spinner or a skeleton stops moving.
 */
@Immutable
public data class PantrixMotion(
    public val fast: Int = 100,
    public val normal: Int = 200,
    public val slow: Int = 350,
    public val standardEasing: PantrixEasing = PantrixEasing.Standard,
    public val emphasizedEasing: PantrixEasing = PantrixEasing.Emphasized,
    public val reduceMotion: Boolean = false
) {
    /**
     * Every animation in the library takes its duration from here, so honouring
     * "reduce motion" is one branch instead of a rule each component has to remember.
     *
     * @param ms the duration an animation is written with, in milliseconds.
     */
    public fun duration(ms: Int): Int = if (reduceMotion) 0 else ms
}

/**
 * Compose's `Easing` is a `fun interface`, so it gives no stable identity and cannot sit in an
 * `@Immutable` data class. Binding the curves to an enum restores equality; call sites use [curve].
 *
 * @property curve The Compose easing the entry stands for.
 */
public enum class PantrixEasing(public val curve: Easing) {
    /** The curve most transitions follow: quick to start, gentle to stop. */
    Standard(CubicBezierEasing(0.4f, 0.0f, 0.2f, 1.0f)),

    /** The curve of a transition meant to be noticed. */
    Emphasized(CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)),

    /** An even pace from start to end: for what moves along with something else, such as a progress bar. */
    Linear(CubicBezierEasing(0.0f, 0.0f, 1.0f, 1.0f))
}

/**
 * The durations and easings in effect, which `PantrixTheme` provides: what `PantrixTheme.motion` reads. Outside a
 * theme, Pantrix's own.
 */
public val LocalPantrixMotion: ProvidableCompositionLocal<PantrixMotion> =
    staticCompositionLocalOf { PantrixMotion() }

/** Pantrix's motion, with every duration collapsed to zero while the system asks for reduced motion. */
@Composable
public fun rememberSystemMotion(): PantrixMotion {
    val reduce = systemReduceMotion()
    return remember(reduce) { PantrixMotion(reduceMotion = reduce) }
}
