package com.pantrixui.android.components.elements.iconbutton

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonStyle
import com.pantrixui.android.components.elements.button.forSize
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.iconsize.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity

/**
 * One [ButtonSize]'s geometry for an icon button: how large the button is, and how large its icon.
 *
 * @property size The button's width and height, which the density scales.
 * @property iconSize The icon's size: a step of the theme's icon size scale, or a fixed size. The density does not
 *   scale it, as it does not scale type.
 */
@Immutable
public class IconButtonSizeStyle(
    public val size: Dp = Dp.Unspecified,
    public val iconSize: IconSizeSpec = IconSizeSpec.Unspecified
) : PantrixStyle<IconButtonSizeStyle> {
    override fun merge(other: IconButtonSizeStyle?): IconButtonSizeStyle = if (other == null) {
        this
    } else {
        IconButtonSizeStyle(
            size = other.size.takeOrElse { size },
            iconSize = other.iconSize.takeOrElse { iconSize }
        )
    }

    override fun scaled(scale: Float): IconButtonSizeStyle = if (scale == 1f) {
        this
    } else {
        IconButtonSizeStyle(size = size.scaledForDensity(scale), iconSize = iconSize)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is IconButtonSizeStyle && size == other.size && iconSize == other.iconSize
    }

    override fun hashCode(): Int = arrayOf<Any>(size, iconSize).contentHashCode()

    override fun toString(): String = "IconButtonSizeStyle(size=$size, iconSize=$iconSize)"
}

/**
 * [PantrixIconButton]'s geometry: for each [ButtonSize], how large the button is and how large its icon, apart from
 * [ButtonStyle], which a text button reads. A theme can so give its text buttons one look and its icon buttons another:
 * a spinner smaller than an icon, a button narrower than a text button of its height. Its corners are the icon button's
 * `shape`, fully round unless told.
 *
 * An icon button that stands in a row of text buttons, in a button group, a toolbar or a page's actions, takes their
 * [ButtonStyle] instead, so that it is as tall as they are.
 *
 * @property extraSmall [ButtonSize.ExtraSmall]'s geometry: 24 wide, its icon the scale's `md`.
 * @property small [ButtonSize.Small]'s geometry: 32 wide, its icon the scale's `lg`.
 * @property medium [ButtonSize.Medium]'s geometry: 40 wide, its icon the scale's `xl`.
 * @property large [ButtonSize.Large]'s geometry: 48 wide, its icon 28, past the scale's largest step.
 * @property extraLarge [ButtonSize.ExtraLarge]'s geometry: 56 wide, its icon 32, past the scale's largest step.
 */
@Immutable
public class IconButtonStyle(
    public val extraSmall: IconButtonSizeStyle = IconButtonSizeStyle(),
    public val small: IconButtonSizeStyle = IconButtonSizeStyle(),
    public val medium: IconButtonSizeStyle = IconButtonSizeStyle(),
    public val large: IconButtonSizeStyle = IconButtonSizeStyle(),
    public val extraLarge: IconButtonSizeStyle = IconButtonSizeStyle()
) : PantrixStyle<IconButtonStyle> {
    override fun merge(other: IconButtonStyle?): IconButtonStyle = if (other == null) {
        this
    } else {
        IconButtonStyle(
            extraSmall = extraSmall.merge(other.extraSmall),
            small = small.merge(other.small),
            medium = medium.merge(other.medium),
            large = large.merge(other.large),
            extraLarge = extraLarge.merge(other.extraLarge)
        )
    }

    override fun scaled(scale: Float): IconButtonStyle = if (scale == 1f) {
        this
    } else {
        IconButtonStyle(
            extraSmall = extraSmall.scaled(scale),
            small = small.scaled(scale),
            medium = medium.scaled(scale),
            large = large.scaled(scale),
            extraLarge = extraLarge.scaled(scale)
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is IconButtonStyle &&
            extraSmall == other.extraSmall && small == other.small && medium == other.medium &&
            large == other.large && extraLarge == other.extraLarge
    }

    override fun hashCode(): Int = arrayOf(extraSmall, small, medium, large, extraLarge).contentHashCode()

    override fun toString(): String = "IconButtonStyle(extraSmall=$extraSmall, small=$small, medium=$medium, " +
        "large=$large, extraLarge=$extraLarge)"

    /** The icon button's style key: `PantrixTheme.style(IconButtonStyle)`. */
    public companion object : PantrixStyleKey<IconButtonStyle>("iconButton") {
        override val preset: IconButtonStyle = IconButtonStyle(
            extraSmall = IconButtonSizeStyle(size = 24.dp, iconSize = IconSizeRole.Medium),
            small = IconButtonSizeStyle(size = 32.dp, iconSize = IconSizeRole.Large),
            medium = IconButtonSizeStyle(size = 40.dp, iconSize = IconSizeRole.ExtraLarge),
            large = IconButtonSizeStyle(size = 48.dp, iconSize = IconSizeSpec.Fixed(28.dp)),
            extraLarge = IconButtonSizeStyle(size = 56.dp, iconSize = IconSizeSpec.Fixed(32.dp))
        )

        override fun brandOverride(
            overrides: ComponentTokenOverrides
        ): IconButtonStyle? = if (overrides.hasOverridesFor(name)) {
            IconButtonStyle(
                extraSmall = overrides.iconButtonSize("extraSmall"),
                small = overrides.iconButtonSize("small"),
                medium = overrides.iconButtonSize("medium"),
                large = overrides.iconButtonSize("large"),
                extraLarge = overrides.iconButtonSize("extraLarge")
            )
        } else {
            null
        }

        private fun ComponentTokenOverrides.iconButtonSize(size: String) = IconButtonSizeStyle(
            size = dimension("iconButton.size.$size.size"),
            iconSize = iconSize("iconButton.size.$size.iconSize")
        )
    }
}

/** This style's geometry for [size]. */
internal fun IconButtonStyle.forSize(size: ButtonSize): IconButtonSizeStyle = when (size) {
    ButtonSize.ExtraSmall -> extraSmall
    ButtonSize.Small -> small
    ButtonSize.Medium -> medium
    ButtonSize.Large -> large
    ButtonSize.ExtraLarge -> extraLarge
}

/**
 * The geometry of an icon button that stands in a row of text buttons of this style: as tall as they are, and its
 * icon their icon size.
 */
internal fun ButtonStyle.asIconButtonStyle(): IconButtonStyle {
    fun of(size: ButtonSize) = forSize(size).let { IconButtonSizeStyle(size = it.height, iconSize = it.iconSize) }
    return IconButtonStyle(
        extraSmall = of(ButtonSize.ExtraSmall),
        small = of(ButtonSize.Small),
        medium = of(ButtonSize.Medium),
        large = of(ButtonSize.Large),
        extraLarge = of(ButtonSize.ExtraLarge)
    )
}
