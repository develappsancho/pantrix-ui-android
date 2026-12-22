package com.pantrixui.android.foundation.token.style

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Shape
import com.pantrixui.android.foundation.token.shape.LocalPantrixShapes
import com.pantrixui.android.foundation.token.shape.ShapeSpec

/**
 * Style overrides for any number of components.
 *
 * Give them to `PantrixTheme(styles = …)` for the whole app, or to [ProvidePantrixStyles] for part of it.
 * A component's style is its preset with the brand's overrides on top, then the theme's,
 * then each enclosing [ProvidePantrixStyles] from the outside in. A parameter such as
 * `PantrixButton(shape = …)` still wins over all of them.
 *
 * ```
 * PantrixTheme(
 *     styles = pantrixStyles(
 *         ButtonStyle.override(ButtonStyle(shape = ShapeRole.Medium)),
 *         IconStyle.override(IconStyle(size = IconSizeRole.Large))
 *     )
 * ) { App() }
 * ```
 *
 * @param overrides Each component's override, by its style's key.
 */
@Immutable
public class PantrixStyles internal constructor(
    private val overrides: Map<PantrixStyleKey<*>, PantrixStyle<*>>
) {
    /** [key]'s override, or null when these overrides leave it alone. */
    public fun <S : PantrixStyle<S>> overrideFor(key: PantrixStyleKey<S>): S? {
        @Suppress("UNCHECKED_CAST")
        return overrides[key] as S?
    }

    /** These overrides with [other]'s on top: where both set a field, [other] wins. */
    public operator fun plus(other: PantrixStyles): PantrixStyles = when {
        other.overrides.isEmpty() -> this
        overrides.isEmpty() -> other
        else -> PantrixStyles(mergedWith(other))
    }

    /** Each key's override, with [other]'s on top of this one's where both have one. */
    private fun mergedWith(other: PantrixStyles): Map<PantrixStyleKey<*>, PantrixStyle<*>> {
        val combined = LinkedHashMap<PantrixStyleKey<*>, PantrixStyle<*>>(overrides)
        other.overrides.forEach { (key, override) ->
            combined[key] = combined[key].mergedWithAny(override)
        }
        return combined
    }

    override fun equals(other: Any?): Boolean = this === other ||
        (other is PantrixStyles && overrides == other.overrides)

    override fun hashCode(): Int = overrides.hashCode()

    override fun toString(): String = "PantrixStyles($overrides)"

    /** Holds [None], the empty set of overrides. */
    public companion object {
        /** No overrides: every component keeps its preset and its brand's overrides. */
        public val None: PantrixStyles = PantrixStyles(emptyMap())
    }
}

/**
 * One component's style override, as [PantrixStyleKey.override] builds it.
 *
 * @property key The style it overrides.
 * @property style The fields it changes.
 */
@Immutable
public class PantrixStyleOverride<S : PantrixStyle<S>> internal constructor(
    public val key: PantrixStyleKey<S>,
    internal val style: S
) {
    override fun equals(other: Any?): Boolean = this === other ||
        (other is PantrixStyleOverride<*> && key == other.key && style == other.style)

    override fun hashCode(): Int = 31 * key.hashCode() + style.hashCode()

    override fun toString(): String = "PantrixStyleOverride(${key.name}, $style)"
}

/**
 * Style overrides, one per component. A component given twice gets the later override on top of the
 * earlier one.
 *
 * @param overrides the overrides, each made by a style's `override`: `ButtonStyle.override(ButtonStyle(shape =
 *   ShapeRole.Medium))`.
 */
public fun pantrixStyles(vararg overrides: PantrixStyleOverride<*>): PantrixStyles {
    val combined = LinkedHashMap<PantrixStyleKey<*>, PantrixStyle<*>>()
    overrides.forEach { entry ->
        combined[entry.key] = combined[entry.key].mergedWithAny(entry.style)
    }
    return PantrixStyles(combined)
}

/**
 * Overrides styles for [content] alone: denser rows on one settings screen, pill buttons in one
 * dialog. The overrides add to those already in effect, the theme's and any enclosing call's, and
 * win where both set a field.
 *
 * @param styles the overrides for [content], made by [pantrixStyles].
 */
@Composable
public fun ProvidePantrixStyles(
    styles: PantrixStyles,
    content: @Composable () -> Unit
) {
    val inherited = LocalPantrixStyles.current
    val combined = remember(inherited, styles) { inherited + styles }
    CompositionLocalProvider(LocalPantrixStyles provides combined, content = content)
}

/** This shape on the active brand's scale. */
@Composable
@ReadOnlyComposable
public fun ShapeSpec.toShape(): Shape = resolve(LocalPantrixShapes.current)

/** The theme's style overrides and every enclosing [ProvidePantrixStyles]'s, combined. */
internal val LocalPantrixStyles: ProvidableCompositionLocal<PantrixStyles> =
    staticCompositionLocalOf { PantrixStyles.None }

internal val LocalComponentTokenOverrides: ProvidableCompositionLocal<ComponentTokenOverrides> =
    staticCompositionLocalOf { ComponentTokenOverrides.None }

/** [top] over this; either may be missing. Both styles belong to the same key, so they are the same type. */
@Suppress("UNCHECKED_CAST")
private fun PantrixStyle<*>?.mergedWithAny(top: PantrixStyle<*>): PantrixStyle<*> = when (this) {
    null -> top
    else -> (this as PantrixStyle<Any?>).merge(top) as PantrixStyle<*>
}
