package com.pantrixui.android.foundation.token.iconsize

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.unit.Dp

/**
 * The size a component style asks for an icon at: a step of the theme's icon size scale, or a fixed size.
 *
 * Presets use an [IconSizeRole], because a preset serves every theme and the theme decides how large each step is. A
 * size off the scale, such as the large icon of an empty state, is [Fixed].
 */
@Immutable
public sealed interface IconSizeSpec {
    /**
     * The concrete size on [sizes], the theme's scale.
     *
     * @param sizes the icon size scale the step is read from.
     */
    public fun resolve(sizes: PantrixIconSizes): Dp

    /**
     * A size that does not follow the theme's scale.
     *
     * @property size The size, the same in every theme.
     */
    @Immutable
    public class Fixed(public val size: Dp) : IconSizeSpec {
        override fun resolve(sizes: PantrixIconSizes): Dp = size

        override fun equals(other: Any?): Boolean = this === other || (other is Fixed && size == other.size)

        override fun hashCode(): Int = size.hashCode()

        override fun toString(): String = "IconSizeSpec.Fixed($size)"
    }

    /**
     * No size. In a style used as an override it leaves the field to the style underneath. Presets never use it;
     * resolved on its own it gives `Dp.Unspecified`.
     */
    public data object Unspecified : IconSizeSpec {
        override fun resolve(sizes: PantrixIconSizes): Dp = Dp.Unspecified
    }
}

/**
 * This size, or [block]'s when this one is [IconSizeSpec.Unspecified].
 *
 * @param block the size to take in this one's place.
 */
public inline fun IconSizeSpec.takeOrElse(block: () -> IconSizeSpec): IconSizeSpec =
    if (this == IconSizeSpec.Unspecified) block() else this

/** This size on the scale of the theme in effect. */
@Composable
@ReadOnlyComposable
public fun IconSizeSpec.toDp(): Dp = resolve(LocalPantrixIconSizes.current)

/**
 * A step of [PantrixIconSizes], the theme's icon size scale.
 *
 * A component preset stores the step rather than a concrete size, so one preset serves every theme: an app that draws
 * its icons larger gives the theme a larger scale, and every component's icons follow it.
 */
public enum class IconSizeRole : IconSizeSpec {
    /** The scale's smallest step, `xs`: 12dp on Pantrix's own scale. */
    ExtraSmall,

    /** The scale's `sm`: 14dp on Pantrix's own scale. */
    Small,

    /** The scale's `md`: 16dp on Pantrix's own scale. */
    Medium,

    /** The scale's `lg`: 20dp on Pantrix's own scale. */
    Large,

    /** The scale's largest step, `xl`: 24dp on Pantrix's own scale. */
    ExtraLarge;

    override fun resolve(sizes: PantrixIconSizes): Dp = when (this) {
        ExtraSmall -> sizes.xs
        Small -> sizes.sm
        Medium -> sizes.md
        Large -> sizes.lg
        ExtraLarge -> sizes.xl
    }
}
