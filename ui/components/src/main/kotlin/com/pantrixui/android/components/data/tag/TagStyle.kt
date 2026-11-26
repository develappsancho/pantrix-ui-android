package com.pantrixui.android.components.data.tag

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColor
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.contentColorFor
import com.pantrixui.android.foundation.token.color.contentOn
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.shape.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity

/**
 * [PantrixTag]'s geometry: a label small enough to stand inside a row without taking it over.
 *
 * A tag is lower than a chip, as a chip is pressed and a tag is read: 24dp. Its corners part it from a chip too.
 *
 * The height and the room around the words follow the density. The icon, the dot, the edge and the corners do not.
 *
 * @property shape The tag's corners: a step of the brand's shape scale, or a fixed shape.
 * @property height The least height of a tag. A larger type makes it taller.
 * @property horizontalPadding The room between the tag's sides and what it holds.
 * @property iconPadding Between the icon or the dot and the words.
 * @property iconSize The width and height of the icon.
 * @property borderWidth The width of the edge of [TagVariant.Outline], and of an edge given in [TagColors].
 * @property dotSize The width and height of the dot.
 */
@Immutable
public class TagStyle(
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val height: Dp = Dp.Unspecified,
    public val horizontalPadding: Dp = Dp.Unspecified,
    public val iconPadding: Dp = Dp.Unspecified,
    public val iconSize: Dp = Dp.Unspecified,
    public val borderWidth: Dp = Dp.Unspecified,
    public val dotSize: Dp = Dp.Unspecified
) : PantrixStyle<TagStyle> {
    override fun merge(other: TagStyle?): TagStyle = if (other == null) {
        this
    } else {
        TagStyle(
            shape = other.shape.takeOrElse { shape },
            height = other.height.takeOrElse { height },
            horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding },
            iconPadding = other.iconPadding.takeOrElse { iconPadding },
            iconSize = other.iconSize.takeOrElse { iconSize },
            borderWidth = other.borderWidth.takeOrElse { borderWidth },
            dotSize = other.dotSize.takeOrElse { dotSize }
        )
    }

    override fun scaled(scale: Float): TagStyle = if (scale == 1f) {
        this
    } else {
        TagStyle(
            shape = shape,
            height = height.scaledForDensity(scale),
            horizontalPadding = horizontalPadding.scaledForDensity(scale),
            iconPadding = iconPadding.scaledForDensity(scale),
            iconSize = iconSize,
            borderWidth = borderWidth,
            dotSize = dotSize
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is TagStyle &&
            shape == other.shape && height == other.height && horizontalPadding == other.horizontalPadding &&
            iconPadding == other.iconPadding && iconSize == other.iconSize && borderWidth == other.borderWidth &&
            dotSize == other.dotSize
    }

    override fun hashCode(): Int =
        arrayOf(shape, height, horizontalPadding, iconPadding, iconSize, borderWidth, dotSize).contentHashCode()

    override fun toString(): String = "TagStyle(shape=$shape, height=$height, horizontalPadding=$horizontalPadding, " +
        "iconPadding=$iconPadding, iconSize=$iconSize, borderWidth=$borderWidth, dotSize=$dotSize)"

    /** The tag's style key: `PantrixTheme.style(TagStyle)`. */
    public companion object : PantrixStyleKey<TagStyle>("tag") {
        override val preset: TagStyle = TagStyle(
            shape = ShapeRole.ExtraSmall,
            height = 24.dp,
            horizontalPadding = 8.dp,
            iconPadding = 4.dp,
            iconSize = 14.dp,
            borderWidth = 1.dp,
            dotSize = 6.dp
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): TagStyle? {
            return if (overrides.hasOverridesFor(name)) {
                TagStyle(
                    shape = overrides.shape("tag.shape"),
                    height = overrides.dimension("tag.height"),
                    horizontalPadding = overrides.dimension("tag.horizontalPadding"),
                    iconPadding = overrides.dimension("tag.iconPadding"),
                    iconSize = overrides.dimension("tag.iconSize"),
                    borderWidth = overrides.dimension("tag.borderWidth"),
                    dotSize = overrides.dimension("tag.dotSize")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What a [PantrixTag] is painted with, in place of its tone's colours: a colour that is set is used, and one that is
 * left out stays the tone's.
 *
 * ```
 * // A campaign's own colours, which no role of the theme has.
 * PantrixTag(text = campaign.name, colors = TagColors(container = campaign.color, content = campaign.onColor))
 * ```
 *
 * A [container] given here that is one of the theme's role colours brings the colour the theme pairs with it for the
 * words, the icon and the dot, unless those are given too. A fill no role has does not: what reads on it is the
 * caller's to give.
 *
 * @property container The tag's fill. The role's `container` in [TagVariant.Soft], its `color` in
 *   [TagVariant.Solid], and none in [TagVariant.Outline].
 * @property content The words and the icon: the colour that reads on [container]. The role's `onContainer` in
 *   [TagVariant.Soft], its `onColor` in [TagVariant.Solid], and its `color` in [TagVariant.Outline], which reads on
 *   the theme's grounds. An outlined tag on a fill that is not the theme's ground is written in what is written
 *   there.
 * @property border The tag's edge: that of [TagVariant.Outline], in [content]. A tag of another variant has one where
 *   it is given here.
 * @property dot The dot: the role's `color`, and on the role's full colour its `onColor`. On a fill that is not the
 *   theme's ground, an outlined tag's dot is in [content].
 */
@Immutable
public data class TagColors(
    public val container: Color = Color.Unspecified,
    public val content: Color = Color.Unspecified,
    public val border: Color = Color.Unspecified,
    public val dot: Color = Color.Unspecified
)

/**
 * What a tag is drawn in: the caller's colours, its tone's where one is not set.
 *
 * @property container The fill, or transparent where the tag has none.
 * @property border The edge, or [Color.Unspecified] where the tag has none.
 */
@Immutable
internal data class TagPaint(
    val container: Color,
    val content: Color,
    val border: Color,
    val dot: Color
)

/** These colours with the colours of [tone]'s role where one is not set: what a tag of [variant] is drawn in. */
@Composable
@ReadOnlyComposable
internal fun TagColors?.orToneOf(
    tone: TagTone,
    variant: TagVariant
): TagPaint {
    val theme = PantrixTheme.colors
    val role = tone.role(theme)
    val own = this ?: TagColors()
    val usual = role.fillOf(variant)
    val (written, mark) = role.inksOf(variant, around = LocalPantrixContentColor.current)
    val content = own.content.takeOrElse { theme.contentOn(own.container, usual = usual, otherwise = written) }
    // On another fill the role's own colour may not read: the dot takes the colour that fill is paired with.
    val given = own.container
    val paired = if (given.isSpecified && given != usual) theme.contentColorFor(given) else Color.Unspecified
    return TagPaint(
        container = own.container.takeOrElse { usual },
        content = content,
        border = own.border.takeOrElse { if (variant == TagVariant.Outline) content else Color.Unspecified },
        dot = own.dot.takeOrElse { paired.takeOrElse { mark } }
    )
}

/** The fill of a tag of [variant] in this role: none for an outlined one. */
private fun PantrixColor.fillOf(variant: TagVariant): Color = when (variant) {
    TagVariant.Soft -> container
    TagVariant.Solid -> color
    TagVariant.Outline -> Color.Transparent
}

/**
 * What a tag of [variant] in this role is written in, and what its dot is: [around] is what is written where the tag
 * stands, or nothing on the theme's grounds.
 *
 * The dot is the role's full colour, which cannot stand on itself: on that fill it is what is written there. An
 * outlined tag is written in the role's full colour, which the theme makes read on its grounds in both of its modes:
 * the colour it writes on the pale fill is nearly white in the dark one, and every tone would look alike. It has no
 * fill and stands on what is behind it, so on a fill that is not the theme's ground, where the role's colours may not
 * read, it is written as what is written there.
 */
private fun PantrixColor.inksOf(
    variant: TagVariant,
    around: Color
): Pair<Color, Color> = when {
    variant == TagVariant.Outline && around.isSpecified -> around to around
    variant == TagVariant.Soft -> onContainer to color
    variant == TagVariant.Solid -> onColor to onColor
    else -> color to color
}

/** The role of the theme this tone is drawn in. */
internal fun TagTone.role(colors: PantrixColors): PantrixColor = when (this) {
    TagTone.Primary -> colors.primary
    TagTone.Info -> colors.info
    TagTone.Success -> colors.success
    TagTone.Warning -> colors.warning
    TagTone.Danger -> colors.danger
    TagTone.Neutral -> colors.neutral
}
