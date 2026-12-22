package com.pantrixui.android.components.elements.avatar

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.shape.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey

/**
 * [PantrixAvatar]'s geometry: how large it is, what its corners are, and how much of it the initials or the icon take.
 *
 * An avatar is a circle 40dp across, as Material 3 has it beside a list's row. The initials are four tenths of it and
 * the icon six: an icon fills its box less than a capital letter fills its line, and at these shares the two look
 * alike.
 *
 * The two shares are fractions of the avatar and not sizes of their own, so an avatar given a size, a large one at
 * the top of a profile or a small one in a comment, keeps its proportions without a second style.
 *
 * None of them follows the density: an avatar is a row's identity, and a denser row does not make it smaller.
 *
 * @property size The avatar's width and height.
 * @property shape The avatar's corners: the round end of the brand's shape scale, a circle, unless a brand or a theme
 *   asks for a step of it or a shape of its own.
 * @property initialsScale The height the initials are set in, as a fraction of the avatar's shorter side.
 * @property iconScale The icon's width and height, as a fraction of the avatar's shorter side.
 * @property borderWidth The width of the edge drawn around an avatar whose [AvatarColors.border] gives it a colour: a
 *   picture on a fill of its own, as a logo on the card's ground, stands inside it. 1dp unless given.
 * @property initialsWeight The weight the initials are set in: the theme's `label` weight unless given, as a brand
 *   whose marks are heavier gives it.
 */
@Immutable
public class AvatarStyle(
    public val size: Dp = Dp.Unspecified,
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val initialsScale: Float = Float.NaN,
    public val iconScale: Float = Float.NaN,
    public val borderWidth: Dp = Dp.Unspecified,
    public val initialsWeight: FontWeight? = null
) : PantrixStyle<AvatarStyle> {
    override fun merge(other: AvatarStyle?): AvatarStyle = if (other == null) {
        this
    } else {
        AvatarStyle(
            size = other.size.takeOrElse { size },
            shape = other.shape.takeOrElse { shape },
            initialsScale = if (other.initialsScale.isNaN()) initialsScale else other.initialsScale,
            iconScale = if (other.iconScale.isNaN()) iconScale else other.iconScale,
            borderWidth = other.borderWidth.takeOrElse { borderWidth },
            initialsWeight = other.initialsWeight ?: initialsWeight
        )
    }

    /** Nothing here is air: the avatar, its corners, its edge and the shares of what is inside it stay as they are. */
    override fun scaled(scale: Float): AvatarStyle = this

    // A share is compared with equals and not with ==: an unset one is NaN, which == never finds equal to itself.
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is AvatarStyle &&
            size == other.size && shape == other.shape &&
            initialsScale.equals(other.initialsScale) && iconScale.equals(other.iconScale) &&
            borderWidth == other.borderWidth && initialsWeight == other.initialsWeight
    }

    override fun hashCode(): Int =
        arrayOf(size, shape, initialsScale, iconScale, borderWidth, initialsWeight).contentHashCode()

    override fun toString(): String = "AvatarStyle(size=$size, shape=$shape, initialsScale=$initialsScale, " +
        "iconScale=$iconScale, borderWidth=$borderWidth, initialsWeight=$initialsWeight)"

    /** The avatar's style key: `PantrixTheme.style(AvatarStyle)`. */
    public companion object : PantrixStyleKey<AvatarStyle>("avatar") {
        override val preset: AvatarStyle = AvatarStyle(
            size = 40.dp,
            shape = ShapeRole.Full,
            initialsScale = 0.4f,
            iconScale = 0.6f,
            borderWidth = 1.dp
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): AvatarStyle? {
            return if (overrides.hasOverridesFor(name)) {
                AvatarStyle(
                    size = overrides.dimension("avatar.size"),
                    shape = overrides.shape("avatar.shape"),
                    borderWidth = overrides.dimension("avatar.borderWidth")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What [PantrixAvatar] is painted with, for an avatar that does not take its tone's colours: a colour that is set is
 * used, and one that is left out stays the tone's.
 *
 * ```
 * PantrixAvatar(
 *     contentDescription = team.name,
 *     initials = team.initials,
 *     colors = AvatarColors(container = team.color, content = team.onColor)
 * )
 * ```
 *
 * A fill given here that is one of the theme's own colours brings the colour the theme pairs with it for what is drawn
 * on it, unless that is given too. A fill no role has does not: what reads on it is the caller's to give.
 *
 * @property container The fill under the initials or the icon, which a picture covers. The `color` of the tone's role.
 * @property content The initials or the icon: the colour that reads on [container]. The `onColor` of the tone's role.
 * @property border The edge around the avatar, over its picture, [AvatarStyle.borderWidth] wide: none unless given.
 */
@Immutable
public data class AvatarColors(
    public val container: Color = Color.Unspecified,
    public val content: Color = Color.Unspecified,
    public val border: Color = Color.Unspecified
)
