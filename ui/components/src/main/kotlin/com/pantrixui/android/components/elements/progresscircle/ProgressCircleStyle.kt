package com.pantrixui.android.components.elements.progresscircle

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey

/**
 * [PantrixProgressCircle]'s geometry.
 *
 * The circle is a mark and not room between things: neither of its sizes follows the density.
 *
 * @property size The circle's width and height: 56dp, unless a brand or a theme sets another.
 * @property strokeWidth How thick the ring is: 6dp. A ring is no thicker than a quarter of its circle.
 */
@Immutable
public class ProgressCircleStyle(
    public val size: Dp = Dp.Unspecified,
    public val strokeWidth: Dp = Dp.Unspecified
) : PantrixStyle<ProgressCircleStyle> {
    override fun merge(other: ProgressCircleStyle?): ProgressCircleStyle = if (other == null) {
        this
    } else {
        ProgressCircleStyle(
            size = other.size.takeOrElse { size },
            strokeWidth = other.strokeWidth.takeOrElse { strokeWidth }
        )
    }

    /** Nothing here is air: both sizes are the circle's own. */
    override fun scaled(scale: Float): ProgressCircleStyle = this

    override fun equals(other: Any?): Boolean =
        this === other || (other is ProgressCircleStyle && size == other.size && strokeWidth == other.strokeWidth)

    override fun hashCode(): Int = listOf(size, strokeWidth).hashCode()

    override fun toString(): String = "ProgressCircleStyle(size=$size, strokeWidth=$strokeWidth)"

    /** The progress circle's style key: `PantrixTheme.style(ProgressCircleStyle)`. */
    public companion object : PantrixStyleKey<ProgressCircleStyle>("progressCircle") {
        override val preset: ProgressCircleStyle = ProgressCircleStyle(size = 56.dp, strokeWidth = 6.dp)

        override fun brandOverride(overrides: ComponentTokenOverrides): ProgressCircleStyle? =
            if (overrides.hasOverridesFor(name)) {
                ProgressCircleStyle(
                    size = overrides.dimension("progressCircle.size"),
                    strokeWidth = overrides.dimension("progressCircle.strokeWidth")
                )
            } else {
                null
            }
    }
}
