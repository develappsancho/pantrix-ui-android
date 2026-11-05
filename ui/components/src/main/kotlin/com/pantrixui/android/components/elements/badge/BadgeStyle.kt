package com.pantrixui.android.components.elements.badge

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity

/**
 * [PantrixBadge]'s geometry: a dot where there is nothing to count, and otherwise a pill that grows with its number.
 *
 * The pill is 16dp tall and the dot 6dp across, as Material 3 has its large and its small badge. The pill is as wide
 * as it is tall at the least, so one digit sits in a circle.
 *
 * The pill's height, its least width and its padding follow the density, since they are the room around the number.
 * The dot does not: it is a mark, and a mark that shrank with a denser screen would be harder to see where there is
 * more to look at.
 *
 * @property dotSize The dot's width and height.
 * @property height The pill's height. A number set larger than it has room for, at a large font scale, makes the pill
 *   taller.
 * @property minWidth The pill's least width. The pill is never narrower than it is tall, whatever this says.
 * @property horizontalPadding The room on each side of the number, which is what makes the pill wider than it is tall
 *   as the number grows.
 */
@Immutable
public class BadgeStyle(
    public val dotSize: Dp = Dp.Unspecified,
    public val height: Dp = Dp.Unspecified,
    public val minWidth: Dp = Dp.Unspecified,
    public val horizontalPadding: Dp = Dp.Unspecified
) : PantrixStyle<BadgeStyle> {
    override fun merge(other: BadgeStyle?): BadgeStyle = if (other == null) {
        this
    } else {
        BadgeStyle(
            dotSize = other.dotSize.takeOrElse { dotSize },
            height = other.height.takeOrElse { height },
            minWidth = other.minWidth.takeOrElse { minWidth },
            horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding }
        )
    }

    override fun scaled(scale: Float): BadgeStyle = if (scale == 1f) {
        this
    } else {
        BadgeStyle(
            dotSize = dotSize,
            height = height.scaledForDensity(scale),
            minWidth = minWidth.scaledForDensity(scale),
            horizontalPadding = horizontalPadding.scaledForDensity(scale)
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is BadgeStyle &&
            dotSize == other.dotSize && height == other.height &&
            minWidth == other.minWidth && horizontalPadding == other.horizontalPadding
    }

    override fun hashCode(): Int = arrayOf(dotSize, height, minWidth, horizontalPadding).contentHashCode()

    override fun toString(): String =
        "BadgeStyle(dotSize=$dotSize, height=$height, minWidth=$minWidth, horizontalPadding=$horizontalPadding)"

    /** The badge's style key: `PantrixTheme.style(BadgeStyle)`. */
    public companion object : PantrixStyleKey<BadgeStyle>("badge") {
        override val preset: BadgeStyle =
            BadgeStyle(dotSize = 6.dp, height = 16.dp, minWidth = 16.dp, horizontalPadding = 4.dp)

        override fun brandOverride(overrides: ComponentTokenOverrides): BadgeStyle? {
            return if (overrides.hasOverridesFor(name)) {
                BadgeStyle(
                    dotSize = overrides.dimension("badge.dotSize"),
                    height = overrides.dimension("badge.height"),
                    minWidth = overrides.dimension("badge.minWidth"),
                    horizontalPadding = overrides.dimension("badge.horizontalPadding")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What [PantrixBadge] is painted with, for a badge that does not take its tone's colours: a colour that is set is
 * used, and one that is left out stays the tone's.
 *
 * ```
 * PantrixBadge(count = offers, colors = BadgeColors(container = brand, content = onBrand))
 * ```
 *
 * A fill given here that is one of the theme's own colours brings the colour the theme pairs with it for what is drawn
 * on it, unless that is given too. A fill no role has does not: what reads on it is the caller's to give.
 *
 * @property container The badge's fill, and the whole of a dot. The `color` of the tone's role.
 * @property content The number: the colour that reads on [container]. The `onColor` of the tone's role.
 */
@Immutable
public data class BadgeColors(
    public val container: Color = Color.Unspecified,
    public val content: Color = Color.Unspecified
)
