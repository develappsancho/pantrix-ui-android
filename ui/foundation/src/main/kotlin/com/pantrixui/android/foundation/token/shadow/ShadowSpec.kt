package com.pantrixui.android.foundation.token.shadow

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset

/**
 * The shadow a component style asks for: a step of the theme's shadow scale, or a shadow of its own.
 *
 * A style that gives one draws it in place of the elevation it would otherwise take, so that a design which writes
 * its shadows as a page does, offset, blurred and coloured, has them as it writes them.
 */
@Immutable
public sealed interface ShadowSpec {
    /**
     * The concrete shadow on [shadows], the theme's scale.
     *
     * @param shadows the shadow scale the step is read from.
     */
    public fun resolve(shadows: PantrixShadows): PantrixShadow

    /**
     * A shadow that does not follow the theme's scale.
     *
     * @property shadow The shadow, the same in every theme.
     */
    @Immutable
    public class Fixed(public val shadow: PantrixShadow) : ShadowSpec {
        override fun resolve(shadows: PantrixShadows): PantrixShadow = shadow

        override fun equals(other: Any?): Boolean = this === other || (other is Fixed && shadow == other.shadow)

        override fun hashCode(): Int = shadow.hashCode()

        override fun toString(): String = "ShadowSpec.Fixed($shadow)"
    }

    /**
     * No shadow given. In a style used as an override it leaves the field to the style underneath; a style that ends
     * with it draws its elevation, as it did before shadows were a style's to give. Resolved on its own it is no
     * shadow.
     */
    public data object Unspecified : ShadowSpec {
        override fun resolve(shadows: PantrixShadows): PantrixShadow = PantrixShadow.None
    }
}

/**
 * This shadow, or [block]'s when this one is [ShadowSpec.Unspecified].
 *
 * @param block the shadow to take in this one's place.
 */
public inline fun ShadowSpec.takeOrElse(block: () -> ShadowSpec): ShadowSpec =
    if (this == ShadowSpec.Unspecified) block() else this

/** This shadow on the scale of the theme in effect. */
@Composable
@ReadOnlyComposable
public fun ShadowSpec.toShadow(): PantrixShadow = resolve(LocalPantrixShadows.current)

/**
 * A step of [PantrixShadows], the theme's shadow scale.
 *
 * A component's style stores the step rather than the shadow, so one style serves every theme: a brand that draws its
 * shadows softer gives the theme a softer scale, and every component that asks for a step follows it.
 */
public enum class ShadowRole : ShadowSpec {
    /** No shadow, on any scale. */
    None,

    /** The scale's `xs`. */
    ExtraSmall,

    /** The scale's `sm`. */
    Small,

    /** The scale's `md`. */
    Medium,

    /** The scale's `lg`. */
    Large,

    /** The scale's largest step, `xl`. */
    ExtraLarge;

    override fun resolve(shadows: PantrixShadows): PantrixShadow = when (this) {
        None -> PantrixShadow.None
        ExtraSmall -> shadows.xs
        Small -> shadows.sm
        Medium -> shadows.md
        Large -> shadows.lg
        ExtraLarge -> shadows.xl
    }
}

/**
 * Draws [shadow] under what follows, in [shape], each layer as a page's `box-shadow` draws it and the first on top. It
 * does not clip and takes no room: a shadow that falls past the element falls on what is around it. No shadow draws
 * nothing.
 *
 * ```
 * Box(Modifier.pantrixShadow(PantrixTheme.shadows.sm, shape).background(colors.surface, shape))
 * ```
 *
 * @param shadow the shadow to draw.
 * @param shape the shape the shadow takes, the surface's own.
 */
public fun Modifier.pantrixShadow(shadow: PantrixShadow, shape: Shape): Modifier {
    return shadow.layers.asReversed().fold(this) { drawn, layer ->
        if (layer.color.isSpecified && layer.color.alpha > 0f) {
            drawn.dropShadow(
                shape = shape,
                shadow = Shadow(
                    radius = layer.blur,
                    color = layer.color,
                    spread = layer.spread,
                    offset = DpOffset(layer.offsetX, layer.offsetY)
                )
            )
        } else {
            drawn
        }
    }
}
