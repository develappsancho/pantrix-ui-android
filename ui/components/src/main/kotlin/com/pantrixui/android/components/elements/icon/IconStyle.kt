package com.pantrixui.android.components.elements.icon

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey

/**
 * [PantrixIcon]'s geometry.
 *
 * @property size The icon's width and height: 24dp, unless a brand or a theme sets another.
 */
@Immutable
public class IconStyle(
    public val size: Dp = Dp.Unspecified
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
        override val preset: IconStyle = IconStyle(size = 24.dp)

        override fun brandOverride(
            overrides: ComponentTokenOverrides
        ): IconStyle? = if (overrides.hasOverridesFor(name)) {
            IconStyle(size = overrides.dimension("icon.size"))
        } else {
            null
        }
    }
}
