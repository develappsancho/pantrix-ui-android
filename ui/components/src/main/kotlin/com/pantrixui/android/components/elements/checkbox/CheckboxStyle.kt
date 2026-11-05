package com.pantrixui.android.components.elements.checkbox

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.contentOn
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.shape.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey

/**
 * [PantrixCheckbox]'s box: its size, its corners and its edge.
 *
 * The box is a square of 18dp, as Android's own checkbox is, with the small step of the shape scale for its corners,
 * 4dp by default. It is not round: a circle is a radio button, and an empty one would say that only one of the boxes
 * can be chosen.
 *
 * None of the three follows the density: a box, its corners and its edge are not air. The space between the box and
 * its label does, since it comes from the theme's spacing. A checkbox's colours are not part of its style: they come
 * from its state, and from [CheckboxColors] where a checkbox has its own.
 *
 * @property size The box's width and height, its edge included.
 * @property shape The box's corners: a step of the brand's shape scale, so a brand with square corners has square
 *   boxes.
 * @property strokeWidth How thick the box's edge is, and the tick's and the dash's line.
 */
@Immutable
public class CheckboxStyle(
    public val size: Dp = Dp.Unspecified,
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val strokeWidth: Dp = Dp.Unspecified
) : PantrixStyle<CheckboxStyle> {
    override fun merge(other: CheckboxStyle?): CheckboxStyle = if (other == null) {
        this
    } else {
        CheckboxStyle(
            size = other.size.takeOrElse { size },
            shape = other.shape.takeOrElse { shape },
            strokeWidth = other.strokeWidth.takeOrElse { strokeWidth }
        )
    }

    /** Nothing here is air: the box, its corners and its edge stay as they are. */
    override fun scaled(scale: Float): CheckboxStyle = this

    override fun equals(other: Any?): Boolean = this === other ||
        (other is CheckboxStyle && size == other.size && shape == other.shape && strokeWidth == other.strokeWidth)

    override fun hashCode(): Int = arrayOf(size, shape, strokeWidth).contentHashCode()

    override fun toString(): String = "CheckboxStyle(size=$size, shape=$shape, strokeWidth=$strokeWidth)"

    /** The checkbox's style key: `PantrixTheme.style(CheckboxStyle)`. */
    public companion object : PantrixStyleKey<CheckboxStyle>("checkbox") {
        override val preset: CheckboxStyle = CheckboxStyle(size = 18.dp, shape = ShapeRole.Small, strokeWidth = 2.dp)

        override fun brandOverride(overrides: ComponentTokenOverrides): CheckboxStyle? {
            return if (overrides.hasOverridesFor(name)) {
                CheckboxStyle(
                    size = overrides.dimension("checkbox.size"),
                    shape = overrides.shape("checkbox.shape"),
                    strokeWidth = overrides.dimension("checkbox.strokeWidth")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What [PantrixCheckbox] is painted with, for a checkbox that does not take the theme's: a colour that is set is used,
 * and one that is left out stays the theme's role. A product gives the colours it changes and no others:
 *
 * ```
 * PantrixCheckbox(
 *     checked = accepted,
 *     onCheckedChange = { accepted = it },
 *     label = stringResource(R.string.accept_terms),
 *     colors = CheckboxColors(checked = brand, checkmark = onBrand)
 * )
 * ```
 *
 * They are the colours of a checkbox that can be toggled and is not in error. A disabled one is drawn in the theme's
 * disabled roles and one in error in its danger role, whatever is given here, so that both look the same across a
 * product.
 *
 * A fill given here that is one of the theme's own colours brings the colour the theme pairs with it for what is drawn
 * on it, unless that is given too. A fill no role has does not: what reads on it is the caller's to give.
 *
 * @property checked The box's fill when it is checked or indeterminate. The theme's `primary`.
 * @property checkmark The tick and the dash on the fill: the colour that reads on [checked]. The primary role's
 *   `onColor`.
 * @property border The box's edge when it is not checked. The theme's `borderStrong`: an empty box is nothing but
 *   its edge.
 */
@Immutable
public data class CheckboxColors(
    public val checked: Color = Color.Unspecified,
    public val checkmark: Color = Color.Unspecified,
    public val border: Color = Color.Unspecified
)

/** These colours with the theme's roles where one is not set: what a checkbox is drawn in. */
@Composable
@ReadOnlyComposable
internal fun CheckboxColors?.orTheme(): CheckboxColors {
    val theme = PantrixTheme.colors
    val own = this ?: CheckboxColors()
    return CheckboxColors(
        checked = own.checked.takeOrElse { theme.primary.color },
        checkmark = own.checkmark.takeOrElse {
            theme.contentOn(own.checked, usual = theme.primary.color, otherwise = theme.primary.onColor)
        },
        border = own.border.takeOrElse { theme.borderStrong }
    )
}
