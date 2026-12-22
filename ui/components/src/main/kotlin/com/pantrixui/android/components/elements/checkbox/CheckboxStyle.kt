package com.pantrixui.android.components.elements.checkbox

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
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
import com.pantrixui.android.foundation.token.typography.TypeRole
import com.pantrixui.android.foundation.token.typography.get

/**
 * [PantrixCheckbox]'s box: its size, its corners, its edge and its tick, and the type of the words beside it.
 *
 * The box is a square of 18dp, as Android's own checkbox is, with the small step of the shape scale for its corners,
 * 4dp by default. It is not round: a circle is a radio button, and an empty one would say that only one of the boxes
 * can be chosen.
 *
 * None of them follows the density: a box, its corners, its edge and its tick are not air, and its words are set in
 * roles of the theme's type, which scale by themselves. The space between the box and its label does, since it comes
 * from the theme's spacing. A checkbox's colours are not part of its style: they come from its state, and from
 * [CheckboxColors] where a checkbox has its own.
 *
 * @property size The box's width and height, its edge included.
 * @property shape The box's corners: a step of the brand's shape scale, so a brand with square corners has square
 *   boxes.
 * @property strokeWidth How thick the box's edge is, and the tick's and the dash's line unless [checkStrokeWidth] is
 *   given.
 * @property checkStrokeWidth How thick the tick's and the dash's line is: [strokeWidth] unless given, as a design
 *   whose box has a thin edge and a bolder tick gives it.
 * @property labelRole The role of the type scale the label is set in: the label's role unless given.
 * @property labelWeight The label's weight: its role's own unless given, as a design whose checkbox has a title in
 *   bold gives it.
 * @property supportingRole The role the help under the label and an error's message are set in: the footnote's unless
 *   given.
 */
@Immutable
public class CheckboxStyle(
    public val size: Dp = Dp.Unspecified,
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val strokeWidth: Dp = Dp.Unspecified,
    public val checkStrokeWidth: Dp = Dp.Unspecified,
    public val labelRole: TypeRole? = null,
    public val labelWeight: FontWeight? = null,
    public val supportingRole: TypeRole? = null
) : PantrixStyle<CheckboxStyle> {
    override fun merge(other: CheckboxStyle?): CheckboxStyle = if (other == null) {
        this
    } else {
        CheckboxStyle(
            size = other.size.takeOrElse { size },
            shape = other.shape.takeOrElse { shape },
            strokeWidth = other.strokeWidth.takeOrElse { strokeWidth },
            checkStrokeWidth = other.checkStrokeWidth.takeOrElse { checkStrokeWidth },
            labelRole = other.labelRole ?: labelRole,
            labelWeight = other.labelWeight ?: labelWeight,
            supportingRole = other.supportingRole ?: supportingRole
        )
    }

    /** Nothing here is air: the box, its corners, its edge and its tick stay, and the type scales by itself. */
    override fun scaled(scale: Float): CheckboxStyle = this

    override fun equals(other: Any?): Boolean = this === other ||
        (other is CheckboxStyle && fields().contentEquals(other.fields()))

    override fun hashCode(): Int = fields().contentHashCode()

    /** Every field of the style, in their order: what two styles are compared and hashed by. */
    private fun fields(): Array<Any?> =
        arrayOf(size, shape, strokeWidth, checkStrokeWidth, labelRole, labelWeight, supportingRole)

    override fun toString(): String = "CheckboxStyle(size=$size, shape=$shape, strokeWidth=$strokeWidth, " +
        "checkStrokeWidth=$checkStrokeWidth, labelRole=$labelRole, labelWeight=$labelWeight, " +
        "supportingRole=$supportingRole)"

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

/** What this style's label is set in: its [CheckboxStyle.labelRole], the label's where unset, in its weight. */
@Composable
@ReadOnlyComposable
internal fun CheckboxStyle.labelled(): TextStyle {
    val type = PantrixTheme.typography[labelRole ?: TypeRole.Label]
    return if (labelWeight == null) type else type.copy(fontWeight = labelWeight)
}

/** What this style's help is set in: its [CheckboxStyle.supportingRole], the footnote's where unset. */
@Composable
@ReadOnlyComposable
internal fun CheckboxStyle.supporting(): TextStyle = PantrixTheme.typography[supportingRole ?: TypeRole.Footnote]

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
