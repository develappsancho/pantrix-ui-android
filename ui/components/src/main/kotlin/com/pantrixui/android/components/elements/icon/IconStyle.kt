package com.pantrixui.android.components.elements.icon

import androidx.compose.runtime.Immutable
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.iconsize.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey

/**
 * [PantrixIcon]'s geometry.
 *
 * @property size The icon's width and height: the icon size scale's `xl`, 24dp on Pantrix's own, unless a brand or a
 *   theme sets another.
 */
@Immutable
public class IconStyle(
    public val size: IconSizeSpec = IconSizeSpec.Unspecified
) : PantrixStyle<IconStyle> {
    override fun merge(other: IconStyle?): IconStyle = if (other == null) {
        this
    } else {
        IconStyle(size = other.size.takeOrElse { size })
    }

    /** Nothing here is air: its size is fixed. */
    override fun scaled(scale: Float): IconStyle = this

    override fun equals(other: Any?): Boolean = this === other || (other is IconStyle && size == other.size)

    override fun hashCode(): Int = size.hashCode()

    override fun toString(): String = "IconStyle(size=$size)"

    /** The icon's style key: `PantrixTheme.style(IconStyle)`. */
    public companion object : PantrixStyleKey<IconStyle>("icon") {
        override val preset: IconStyle = IconStyle(size = IconSizeRole.ExtraLarge)

        override fun brandOverride(
            overrides: ComponentTokenOverrides
        ): IconStyle? = if (overrides.hasOverridesFor(name)) {
            IconStyle(size = overrides.iconSize("icon.size"))
        } else {
            null
        }
    }
}
