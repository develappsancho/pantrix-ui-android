package com.pantrixui.android.components.elements.spinner

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey

/**
 * [PantrixSpinner]'s geometry.
 *
 * @property size The spinner's width and height: 18dp, unless a brand or a theme sets another.
 */
@Immutable
public class SpinnerStyle(
    public val size: Dp = Dp.Unspecified
) : PantrixStyle<SpinnerStyle> {
    override fun merge(other: SpinnerStyle?): SpinnerStyle {
        return if (other == null) {
            this
        } else {
            SpinnerStyle(size = other.size.takeOrElse { size })
        }
    }

    /** Nothing here is air: its size is fixed. */
    override fun scaled(scale: Float): SpinnerStyle = this

    override fun equals(other: Any?): Boolean = this === other || (other is SpinnerStyle && size == other.size)

    override fun hashCode(): Int = size.hashCode()

    override fun toString(): String = "SpinnerStyle(size=$size)"

    /** The spinner's style key: `PantrixTheme.style(SpinnerStyle)`. */
    public companion object : PantrixStyleKey<SpinnerStyle>("spinner") {
        override val preset: SpinnerStyle = SpinnerStyle(size = 18.dp)

        override fun brandOverride(overrides: ComponentTokenOverrides): SpinnerStyle? {
            return if (overrides.hasOverridesFor(name)) {
                SpinnerStyle(size = overrides.dimension("spinner.size"))
            } else {
                null
            }
        }
    }
}
