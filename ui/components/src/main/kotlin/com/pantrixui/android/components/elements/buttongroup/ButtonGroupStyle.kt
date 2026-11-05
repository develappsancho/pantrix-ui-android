package com.pantrixui.android.components.elements.buttongroup

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.shape.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity

/**
 * [PantrixButtonGroup]'s geometry: the shape of the group, the line between two buttons that are attached, and the
 * room between two that are not.
 *
 * The shape is the button's own, a pill, so that a group and a button beside it have the same corners. Attached, it
 * is the shape of the whole group, and each button keeps the corners at its own end of it. Apart, every button has it
 * whole.
 *
 * Only the gap follows the density, since it is the room between the buttons. The line and the shape do not.
 *
 * @property shape The group's shape: a step of the brand's shape scale, or a fixed shape.
 * @property dividerWidth The width of the line between two attached buttons.
 * @property gap The room between two buttons that are not attached.
 */
@Immutable
public class ButtonGroupStyle(
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val dividerWidth: Dp = Dp.Unspecified,
    public val gap: Dp = Dp.Unspecified
) : PantrixStyle<ButtonGroupStyle> {
    override fun merge(other: ButtonGroupStyle?): ButtonGroupStyle = if (other == null) {
        this
    } else {
        ButtonGroupStyle(
            shape = other.shape.takeOrElse { shape },
            dividerWidth = other.dividerWidth.takeOrElse { dividerWidth },
            gap = other.gap.takeOrElse { gap }
        )
    }

    override fun scaled(scale: Float): ButtonGroupStyle = if (scale == 1f) {
        this
    } else {
        ButtonGroupStyle(shape = shape, dividerWidth = dividerWidth, gap = gap.scaledForDensity(scale))
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is ButtonGroupStyle &&
            shape == other.shape && dividerWidth == other.dividerWidth && gap == other.gap
    }

    override fun hashCode(): Int = arrayOf(shape, dividerWidth, gap).contentHashCode()

    override fun toString(): String = "ButtonGroupStyle(shape=$shape, dividerWidth=$dividerWidth, gap=$gap)"

    /** The group's style key: `PantrixTheme.style(ButtonGroupStyle)`. */
    public companion object : PantrixStyleKey<ButtonGroupStyle>("buttonGroup") {
        override val preset: ButtonGroupStyle =
            ButtonGroupStyle(shape = ShapeRole.Full, dividerWidth = 1.dp, gap = 8.dp)

        override fun brandOverride(overrides: ComponentTokenOverrides): ButtonGroupStyle? {
            return if (overrides.hasOverridesFor(name)) {
                ButtonGroupStyle(
                    shape = overrides.shape("buttonGroup.shape"),
                    dividerWidth = overrides.dimension("buttonGroup.dividerWidth"),
                    gap = overrides.dimension("buttonGroup.gap")
                )
            } else {
                null
            }
        }
    }
}
