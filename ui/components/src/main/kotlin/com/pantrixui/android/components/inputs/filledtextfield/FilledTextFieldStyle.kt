package com.pantrixui.android.components.inputs.filledtextfield

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.foundation.theme.PantrixTheme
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
 * [PantrixFilledTextField]'s box: its shape, how tall and how wide it is at the least, the room around what it holds,
 * its icons and its outline.
 *
 * The box holds two lines between its paddings: the label's, in the footnote role, and the text's under it, in its
 * [textRole]. [height] is a minimum: a field of several lines, or a large font scale, makes the box taller and never
 * cuts the text. The preset's [verticalPadding] leaves those two lines of its height, at every density, so a field of
 * one line is exactly as tall as its style says.
 *
 * An icon sits in a slot of `iconSize + 2 × iconPadding`, flush with the box's edge, and the label and the text beside
 * a slot start `horizontalPadding − iconPadding` from it.
 *
 * @property shape The box's shape. A fully round one, [ShapeRole.Full], is a pill only while the field holds one
 *   line: a field of several lines takes [ShapeRole.Large] instead, since a capsule's curve runs into the first line
 *   of its text.
 * @property height The least the box is tall.
 * @property minWidth The least the box is wide, which keeps an empty field from growing as the user types into it.
 * @property horizontalPadding The room between the box's edge and its label and text, where no icon is.
 * @property verticalPadding The room above the label's line and below the last line of the text.
 * @property iconPadding The room around an icon in its slot.
 * @property iconSize The size an icon in a slot should take. A slot does not size what is put in it.
 * @property borderWidth How thick the outline is that the box takes with the focus, in error and under a pointer. At
 *   rest it has none, unless the field's colours have an `outline`.
 * @property textRole The role of the type scale the text is typed in, the label rests in and the placeholder is set in:
 *   the body's, 16sp, as Material 3 types a field.
 * @property textWeight The weight of the typed text: medium unless given, whatever a typography of an app's own gives
 *   the [textRole], so that the text stands out from its label.
 * @property placeholderWeight The weight of the placeholder: its role's own unless given. The label at rest keeps its
 *   role's.
 * @property keepsLabelRaised Whether the label stays on its own line over an empty field too, with the placeholder
 *   under it, and does not rest in the text's place. A design whose labels are always small gives it.
 */
@Immutable
public class FilledTextFieldStyle(
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val height: Dp = Dp.Unspecified,
    public val minWidth: Dp = Dp.Unspecified,
    public val horizontalPadding: Dp = Dp.Unspecified,
    public val verticalPadding: Dp = Dp.Unspecified,
    public val iconPadding: Dp = Dp.Unspecified,
    public val iconSize: IconSizeSpec = IconSizeSpec.Unspecified,
    public val borderWidth: Dp = Dp.Unspecified,
    public val textRole: TypeRole? = null,
    public val textWeight: FontWeight? = null,
    public val placeholderWeight: FontWeight? = null,
    public val keepsLabelRaised: Boolean? = null
) : PantrixStyle<FilledTextFieldStyle> {
    override fun merge(other: FilledTextFieldStyle?): FilledTextFieldStyle = if (other == null) {
        this
    } else {
        FilledTextFieldStyle(
            shape = other.shape.takeOrElse { shape },
            height = other.height.takeOrElse { height },
            minWidth = other.minWidth.takeOrElse { minWidth },
            horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding },
            verticalPadding = other.verticalPadding.takeOrElse { verticalPadding },
            iconPadding = other.iconPadding.takeOrElse { iconPadding },
            iconSize = other.iconSize.takeOrElse { iconSize },
            borderWidth = other.borderWidth.takeOrElse { borderWidth },
            textRole = other.textRole ?: textRole,
            textWeight = other.textWeight ?: textWeight,
            placeholderWeight = other.placeholderWeight ?: placeholderWeight,
            keepsLabelRaised = other.keepsLabelRaised ?: keepsLabelRaised
        )
    }

    /**
     * The air scales: the height, the least width, and the room beside the text and around an icon. The shape, an
     * icon and the outline do not.
     *
     * The room above and below follows the height and not the scale: it gives up, or takes, half of what the height
     * loses or gains. The label's line and the text's are not air, so what the two paddings leave of the height for
     * them stays what it was, and a field of one line is as tall as its style says at every density. A style that
     * sets no height has nothing to follow, and its padding is scaled.
     */
    override fun scaled(scale: Float): FilledTextFieldStyle = if (scale == 1f) {
        this
    } else {
        val scaledHeight = height.scaledForDensity(scale)
        FilledTextFieldStyle(
            shape = shape,
            height = scaledHeight,
            minWidth = minWidth.scaledForDensity(scale),
            horizontalPadding = horizontalPadding.scaledForDensity(scale),
            verticalPadding = if (height.isSpecified && verticalPadding.isSpecified) {
                (verticalPadding + (scaledHeight - height) / 2).coerceAtLeast(0.dp)
            } else {
                verticalPadding.scaledForDensity(scale)
            },
            iconPadding = iconPadding.scaledForDensity(scale),
            iconSize = iconSize,
            borderWidth = borderWidth,
            textRole = textRole,
            textWeight = textWeight,
            placeholderWeight = placeholderWeight,
            keepsLabelRaised = keepsLabelRaised
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is FilledTextFieldStyle &&
            shape == other.shape &&
            height == other.height &&
            minWidth == other.minWidth &&
            horizontalPadding == other.horizontalPadding &&
            verticalPadding == other.verticalPadding &&
            iconPadding == other.iconPadding &&
            iconSize == other.iconSize &&
            borderWidth == other.borderWidth &&
            textRole == other.textRole &&
            textWeight == other.textWeight &&
            placeholderWeight == other.placeholderWeight &&
            keepsLabelRaised == other.keepsLabelRaised
    }

    override fun hashCode(): Int = arrayOf(
        shape,
        height,
        minWidth,
        horizontalPadding,
        verticalPadding,
        iconPadding,
        iconSize,
        borderWidth,
        textRole,
        textWeight,
        placeholderWeight,
        keepsLabelRaised
    ).contentHashCode()

    override fun toString(): String = "FilledTextFieldStyle(shape=$shape, height=$height, minWidth=$minWidth, " +
        "horizontalPadding=$horizontalPadding, verticalPadding=$verticalPadding, iconPadding=$iconPadding, " +
        "iconSize=$iconSize, borderWidth=$borderWidth, textRole=$textRole, textWeight=$textWeight, " +
        "placeholderWeight=$placeholderWeight, keepsLabelRaised=$keepsLabelRaised)"

    /** The filled text field's style key: `PantrixTheme.style(FilledTextFieldStyle)`. */
    public companion object : PantrixStyleKey<FilledTextFieldStyle>("filledTextField") {
        override val preset: FilledTextFieldStyle = FilledTextFieldStyle(
            shape = ShapeRole.Large,
            height = 56.dp,
            minWidth = 280.dp,
            horizontalPadding = 16.dp,
            verticalPadding = 8.dp,
            iconPadding = 12.dp,
            iconSize = IconSizeRole.ExtraLarge,
            borderWidth = 1.dp,
            textRole = TypeRole.Body
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): FilledTextFieldStyle? {
            return if (overrides.hasOverridesFor(name)) {
                FilledTextFieldStyle(
                    shape = overrides.shape("filledTextField.shape"),
                    height = overrides.dimension("filledTextField.height"),
                    minWidth = overrides.dimension("filledTextField.minWidth"),
                    horizontalPadding = overrides.dimension("filledTextField.horizontalPadding"),
                    verticalPadding = overrides.dimension("filledTextField.verticalPadding"),
                    iconPadding = overrides.dimension("filledTextField.iconPadding"),
                    iconSize = overrides.iconSize("filledTextField.iconSize"),
                    borderWidth = overrides.dimension("filledTextField.borderWidth"),
                    keepsLabelRaised = overrides.flag("filledTextField.keepsLabelRaised")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What a field of this style types in: its [FilledTextFieldStyle.textRole] on the theme's scale, the body's where it
 * names none.
 */
@Composable
@ReadOnlyComposable
internal fun FilledTextFieldStyle.typed(): TextStyle = PantrixTheme.typography[textRole ?: TypeRole.Body]

/** [type], a placeholder's, in the weight this style gives it, or in its own where the style gives none. */
internal fun FilledTextFieldStyle.placeholderIn(type: TextStyle): TextStyle =
    placeholderWeight?.let { type.copy(fontWeight = it) } ?: type

/**
 * What [PantrixFilledTextField] is painted with, for a field that does not take the theme's: a colour that is set is
 * used, and one that is left out stays the theme's role. A product gives the colours it changes and no others:
 *
 * ```
 * PantrixFilledTextField(
 *     state = state,
 *     label = stringResource(R.string.iban),
 *     colors = FilledTextFieldColors(focusedOutline = brand, cursor = brand)
 * )
 * ```
 *
 * They are the colours of an enabled field, read-only or not. A disabled one has no fill and is drawn in the theme's
 * disabled text colour whatever is given here, so that a disabled field looks the same across a product.
 *
 * @property container The box's fill at rest. The theme's neutral container.
 * @property focusedContainer The box's fill under an outline: with the focus, and in error. The theme's `surface`.
 * @property hoveredOutline The outline under a pointer. The theme's `borderHover`.
 * @property focusedOutline The outline while the field has the focus. The theme's `primary`.
 * @property error What says the text is wrong: the outline, the message under the box, the caret, and the count once
 *   it is past its limit. The theme's `danger`.
 * @property text The typed text. The theme's `textPrimary`.
 * @property label The label, at rest in the text's place and on its own line above the text. The theme's
 *   `textSecondary`.
 * @property placeholder The placeholder. The theme's `textSecondary`.
 * @property supportingText The help under the box, and the count. The theme's `textSecondary`.
 * @property icon What an icon in a slot is drawn in unless it sets a tint of its own, and the clear button's cross.
 *   The theme's `textSecondary`.
 * @property cursor The caret, and with it the handles and the highlight of a selection. The theme's `primary`.
 * @property scrollBar The bar that shows how far the text of a box of several lines is scrolled. The theme's
 *   `borderStrong`: it is a mark on the box's fill, and a box's soft edge would not be seen there.
 * @property outline The outline at rest: none unless given. The other outlines take its place under a pointer, with the
 *   focus and in error.
 */
@Immutable
public data class FilledTextFieldColors(
    public val container: Color = Color.Unspecified,
    public val focusedContainer: Color = Color.Unspecified,
    public val hoveredOutline: Color = Color.Unspecified,
    public val focusedOutline: Color = Color.Unspecified,
    public val error: Color = Color.Unspecified,
    public val text: Color = Color.Unspecified,
    public val label: Color = Color.Unspecified,
    public val placeholder: Color = Color.Unspecified,
    public val supportingText: Color = Color.Unspecified,
    public val icon: Color = Color.Unspecified,
    public val cursor: Color = Color.Unspecified,
    public val scrollBar: Color = Color.Unspecified,
    public val outline: Color = Color.Unspecified
)

/** These colours with the theme's roles where one is not set: what a field is drawn in. */
@Composable
@ReadOnlyComposable
internal fun FilledTextFieldColors?.orTheme(): FilledTextFieldColors {
    val theme = PantrixTheme.colors
    val own = this ?: FilledTextFieldColors()
    return FilledTextFieldColors(
        container = own.container.takeOrElse { theme.neutral.container },
        focusedContainer = own.focusedContainer.takeOrElse { theme.surface },
        hoveredOutline = own.hoveredOutline.takeOrElse { theme.borderHover },
        focusedOutline = own.focusedOutline.takeOrElse { theme.primary.color },
        error = own.error.takeOrElse { theme.danger.color },
        text = own.text.takeOrElse { theme.textPrimary },
        label = own.label.takeOrElse { theme.textSecondary },
        placeholder = own.placeholder.takeOrElse { theme.textSecondary },
        supportingText = own.supportingText.takeOrElse { theme.textSecondary },
        icon = own.icon.takeOrElse { theme.textSecondary },
        cursor = own.cursor.takeOrElse { theme.primary.color },
        scrollBar = own.scrollBar.takeOrElse { theme.borderStrong },
        // No role stands for it: a box has no outline at rest unless its caller gives one.
        outline = own.outline
    )
}
