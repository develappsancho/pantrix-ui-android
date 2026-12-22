package com.pantrixui.android.components.data.tag

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.elements.divider.DividerDash
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColor
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.contentColorFor
import com.pantrixui.android.foundation.token.color.contentOn
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.iconsize.takeOrElse
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.shape.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity
import com.pantrixui.android.foundation.token.typography.TypeRole
import com.pantrixui.android.foundation.token.typography.get

/**
 * How large a [PantrixTag] is: its height, the room around its words, its icon and dot, and its words' type.
 *
 * [Medium] is a tag in a list's row or a table's cell. [ExtraSmall] and [Small] stand beside a name, a count or a role
 * in a line of their own, and [Large] stands alone, over a pane or beside a page's title.
 */
public enum class TagSize {
    /** The smallest tag: a state set in capitals beside a name. */
    ExtraSmall,

    /** A small tag: a role or a count beside a name. */
    Small,

    /** The tag of a row or a cell: what a tag is unless told. */
    Medium,

    /** A large tag, which stands alone over a pane or beside a page's title. */
    Large
}

/**
 * One [TagSize]'s geometry and type.
 *
 * The height and the room around the words follow the density. The icon, the dot and the type do not.
 *
 * @property height The least height of a tag. A larger type makes it taller.
 * @property horizontalPadding The room between the tag's sides and what it holds.
 * @property iconPadding Between the icon or the dot and the words.
 * @property iconSize The width and height of the icon: a step of the icon size scale, or a fixed size.
 * @property dotSize The width and height of the dot.
 * @property textRole The step of the type scale the words are set in: `caption` at [TagSize.ExtraSmall] and
 *   [TagSize.Small], `footnote` at [TagSize.Medium] and `label` at [TagSize.Large], unless a brand or a theme gives
 *   another.
 * @property textWeight The words' weight: their role's own unless given, as a brand whose tags are bold gives it.
 */
@Immutable
public class TagSizeStyle(
    public val height: Dp = Dp.Unspecified,
    public val horizontalPadding: Dp = Dp.Unspecified,
    public val iconPadding: Dp = Dp.Unspecified,
    public val iconSize: IconSizeSpec = IconSizeSpec.Unspecified,
    public val dotSize: Dp = Dp.Unspecified,
    public val textRole: TypeRole? = null,
    public val textWeight: FontWeight? = null
) : PantrixStyle<TagSizeStyle> {
    override fun merge(other: TagSizeStyle?): TagSizeStyle = if (other == null) {
        this
    } else {
        TagSizeStyle(
            height = other.height.takeOrElse { height },
            horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding },
            iconPadding = other.iconPadding.takeOrElse { iconPadding },
            iconSize = other.iconSize.takeOrElse { iconSize },
            dotSize = other.dotSize.takeOrElse { dotSize },
            textRole = other.textRole ?: textRole,
            textWeight = other.textWeight ?: textWeight
        )
    }

    override fun scaled(scale: Float): TagSizeStyle = if (scale == 1f) {
        this
    } else {
        TagSizeStyle(
            height = height.scaledForDensity(scale),
            horizontalPadding = horizontalPadding.scaledForDensity(scale),
            iconPadding = iconPadding.scaledForDensity(scale),
            iconSize = iconSize,
            dotSize = dotSize,
            textRole = textRole,
            textWeight = textWeight
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is TagSizeStyle &&
            height == other.height && horizontalPadding == other.horizontalPadding &&
            iconPadding == other.iconPadding && iconSize == other.iconSize && dotSize == other.dotSize &&
            textRole == other.textRole && textWeight == other.textWeight
    }

    override fun hashCode(): Int =
        arrayOf(height, horizontalPadding, iconPadding, iconSize, dotSize, textRole, textWeight).contentHashCode()

    override fun toString(): String = "TagSizeStyle(height=$height, horizontalPadding=$horizontalPadding, " +
        "iconPadding=$iconPadding, iconSize=$iconSize, dotSize=$dotSize, textRole=$textRole, textWeight=$textWeight)"
}

/**
 * [PantrixTag]'s geometry: its corners, its edge, and a height, room, icon, dot and type for each [TagSize].
 *
 * A tag is lower than a chip, as a chip is pressed and a tag is read: a [TagSize.Medium] tag is 24dp. Its corners part
 * it from a chip too.
 *
 * Each size's height and room follow the density. The icon, the dot, the type, the edge and the corners do not.
 *
 * @property shape The tag's corners: a step of the brand's shape scale, or a fixed shape.
 * @property borderWidth The width of the edge of [TagVariant.Outline], and of an edge given in [TagColors].
 * @property extraSmall [TagSize.ExtraSmall]'s geometry and type.
 * @property small [TagSize.Small]'s geometry and type.
 * @property medium [TagSize.Medium]'s geometry and type.
 * @property large [TagSize.Large]'s geometry and type.
 * @property borderDash How the edge is broken into dashes: a solid edge unless given. A tag that marks what is not
 *   quite the real thing, a device that is an emulator, a draft, is drawn dashed where a design sets it apart so.
 *   Neither length follows the density, as a divider's dashes do not.
 */
@Immutable
public class TagStyle(
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val borderWidth: Dp = Dp.Unspecified,
    public val extraSmall: TagSizeStyle = TagSizeStyle(),
    public val small: TagSizeStyle = TagSizeStyle(),
    public val medium: TagSizeStyle = TagSizeStyle(),
    public val large: TagSizeStyle = TagSizeStyle(),
    public val borderDash: DividerDash? = null
) : PantrixStyle<TagStyle> {
    override fun merge(other: TagStyle?): TagStyle = if (other == null) {
        this
    } else {
        TagStyle(
            shape = other.shape.takeOrElse { shape },
            borderWidth = other.borderWidth.takeOrElse { borderWidth },
            extraSmall = extraSmall.merge(other.extraSmall),
            small = small.merge(other.small),
            medium = medium.merge(other.medium),
            large = large.merge(other.large),
            borderDash = other.borderDash ?: borderDash
        )
    }

    override fun scaled(scale: Float): TagStyle = if (scale == 1f) {
        this
    } else {
        TagStyle(
            shape = shape,
            borderWidth = borderWidth,
            extraSmall = extraSmall.scaled(scale),
            small = small.scaled(scale),
            medium = medium.scaled(scale),
            large = large.scaled(scale),
            borderDash = borderDash
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is TagStyle &&
            shape == other.shape && borderWidth == other.borderWidth && extraSmall == other.extraSmall &&
            small == other.small && medium == other.medium && large == other.large && borderDash == other.borderDash
    }

    override fun hashCode(): Int =
        arrayOf(shape, borderWidth, extraSmall, small, medium, large, borderDash).contentHashCode()

    override fun toString(): String = "TagStyle(shape=$shape, borderWidth=$borderWidth, extraSmall=$extraSmall, " +
        "small=$small, medium=$medium, large=$large, borderDash=$borderDash)"

    /** The tag's style key: `PantrixTheme.style(TagStyle)`. */
    public companion object : PantrixStyleKey<TagStyle>("tag") {
        override val preset: TagStyle = TagStyle(
            shape = ShapeRole.ExtraSmall,
            borderWidth = 1.dp,
            extraSmall = TagSizeStyle(
                height = 20.dp,
                horizontalPadding = 6.dp,
                iconPadding = 4.dp,
                iconSize = IconSizeRole.ExtraSmall,
                dotSize = 5.dp,
                textRole = TypeRole.Caption
            ),
            small = TagSizeStyle(
                height = 22.dp,
                horizontalPadding = 6.dp,
                iconPadding = 4.dp,
                iconSize = IconSizeRole.ExtraSmall,
                dotSize = 5.dp,
                textRole = TypeRole.Caption
            ),
            medium = TagSizeStyle(
                height = 24.dp,
                horizontalPadding = 8.dp,
                iconPadding = 4.dp,
                iconSize = IconSizeRole.Small,
                dotSize = 6.dp,
                textRole = TypeRole.Footnote
            ),
            large = TagSizeStyle(
                height = 32.dp,
                horizontalPadding = 12.dp,
                iconPadding = 6.dp,
                iconSize = IconSizeRole.Medium,
                dotSize = 8.dp,
                textRole = TypeRole.Label
            )
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): TagStyle? {
            return if (overrides.hasOverridesFor(name)) {
                TagStyle(
                    shape = overrides.shape("tag.shape"),
                    borderWidth = overrides.dimension("tag.borderWidth"),
                    extraSmall = overrides.tagSize("extraSmall"),
                    small = overrides.tagSize("small"),
                    medium = overrides.tagSize("medium"),
                    large = overrides.tagSize("large")
                )
            } else {
                null
            }
        }

        private fun ComponentTokenOverrides.tagSize(size: String) = TagSizeStyle(
            height = dimension("tag.size.$size.height"),
            horizontalPadding = dimension("tag.size.$size.horizontalPadding"),
            iconPadding = dimension("tag.size.$size.iconPadding"),
            iconSize = iconSize("tag.size.$size.iconSize"),
            dotSize = dimension("tag.size.$size.dotSize")
        )
    }
}

/** This style's geometry and type for [size]. */
internal fun TagStyle.forSize(size: TagSize): TagSizeStyle = when (size) {
    TagSize.ExtraSmall -> extraSmall
    TagSize.Small -> small
    TagSize.Medium -> medium
    TagSize.Large -> large
}

/** The type a tag of this size's words are set in: its role, in its weight where one is given. */
@Composable
@ReadOnlyComposable
internal fun TagSizeStyle.type(): TextStyle {
    val type = PantrixTheme.typography[textRole ?: TypeRole.Footnote]
    return if (textWeight == null) type else type.copy(fontWeight = textWeight)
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
