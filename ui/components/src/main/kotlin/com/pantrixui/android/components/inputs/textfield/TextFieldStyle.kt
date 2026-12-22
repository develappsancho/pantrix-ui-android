package com.pantrixui.android.components.inputs.textfield

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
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
 * [PantrixTextField]'s box: its shape, how tall and how wide it is at the least, the room around its text, its icons
 * and its border.
 *
 * [height] is the box alone. The label sits above the box and not inside it, so one height serves a field with a label
 * and one without. It is a minimum: a field of several lines, or a large font scale, makes the box taller and never
 * cuts the text. The preset's [verticalPadding] leaves at least the body's line of its height, at every density, so a
 * field of one line is exactly as tall as its style says.
 *
 * An icon sits in a slot of `iconSize + 2 × iconPadding`, flush with the box's edge, and the text beside a slot starts
 * `horizontalPadding − iconPadding` from it: a 44dp slot with the icon 10dp from the edge and the text 48dp from it.
 *
 * The box has the medium step of the shape scale for its corners.
 *
 * @property shape The box's shape. A fully round one, [ShapeRole.Full], is a pill only while the field holds one
 *   line: a field of several lines takes [ShapeRole.Large] instead, since a capsule's curve runs into the first line
 *   of its text.
 * @property height The least the box is tall.
 * @property minWidth The least the box is wide, which keeps an empty field from growing as the user types into it.
 * @property horizontalPadding The room between the box's edge and its text, where no icon is.
 * @property verticalPadding The room above the first line of the text and below the last.
 * @property iconPadding The room around an icon in its slot.
 * @property iconSize The size an icon in a slot should take. A slot does not size what is put in it.
 * @property borderWidth How thick the box's border is.
 * @property focusedBorderWidth How thick the border is while the field has the focus: the border is what shows it.
 * @property textRole The role of the type scale the text is typed in, and its placeholder set in: the body's, 16sp, as
 *   Material 3 types a field. A select's box and the fields made on this style take it as well.
 * @property labelRole The role of the type scale the label is set in: the label's role unless given.
 * @property labelWeight The label's weight: its role's own unless given, as a design whose labels are bold gives it.
 * @property labelGap The room between the label and the box: the theme's `xs` step unless given, the room between the
 *   box and what is under it.
 * @property supportingRole The role the help under the box and an error's message are set in: the footnote's unless
 *   given.
 * @property errorWeight The weight of an error's message under the box: its role's own unless given, as a design
 *   whose errors are written heavier than its help gives it.
 * @property textWeight The weight of the typed text, and of what a select's or a picker's box shows: its role's own
 *   unless given, as a design that types its fields a step heavier than its body gives it. The placeholder keeps its
 *   role's weight, so that what is typed and what only stands for it are told apart.
 * @property countPlacement Where the count of a field with a limit stands: under the box at its end unless given, or
 *   at the label's end, over the box, as a form that writes "Optional" there writes the count too. A field with no
 *   label keeps it under the box.
 * @property labelPlacement Where the label stands: over the box unless given, or in a column at the box's start, the
 *   box beside it, as a wide form lines its names up. The word for a field that may stay empty and a count at the
 *   label stand under the label in that column.
 * @property labelWidth How wide the column at the box's start is, where the label stands there: 160dp unless given.
 *   The label wraps inside it.
 */
@Immutable
public class TextFieldStyle(
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val height: Dp = Dp.Unspecified,
    public val minWidth: Dp = Dp.Unspecified,
    public val horizontalPadding: Dp = Dp.Unspecified,
    public val verticalPadding: Dp = Dp.Unspecified,
    public val iconPadding: Dp = Dp.Unspecified,
    public val iconSize: IconSizeSpec = IconSizeSpec.Unspecified,
    public val borderWidth: Dp = Dp.Unspecified,
    public val focusedBorderWidth: Dp = Dp.Unspecified,
    public val textRole: TypeRole? = null,
    public val labelRole: TypeRole? = null,
    public val labelWeight: FontWeight? = null,
    public val labelGap: Dp = Dp.Unspecified,
    public val supportingRole: TypeRole? = null,
    public val errorWeight: FontWeight? = null,
    public val textWeight: FontWeight? = null,
    public val countPlacement: FieldCountPlacement? = null,
    public val labelPlacement: FieldLabelPlacement? = null,
    public val labelWidth: Dp = Dp.Unspecified
) : PantrixStyle<TextFieldStyle> {
    override fun merge(other: TextFieldStyle?): TextFieldStyle = if (other == null) {
        this
    } else {
        TextFieldStyle(
            shape = other.shape.takeOrElse { shape },
            height = other.height.takeOrElse { height },
            minWidth = other.minWidth.takeOrElse { minWidth },
            horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding },
            verticalPadding = other.verticalPadding.takeOrElse { verticalPadding },
            iconPadding = other.iconPadding.takeOrElse { iconPadding },
            iconSize = other.iconSize.takeOrElse { iconSize },
            borderWidth = other.borderWidth.takeOrElse { borderWidth },
            focusedBorderWidth = other.focusedBorderWidth.takeOrElse { focusedBorderWidth },
            textRole = other.textRole ?: textRole,
            labelRole = other.labelRole ?: labelRole,
            labelWeight = other.labelWeight ?: labelWeight,
            labelGap = other.labelGap.takeOrElse { labelGap },
            supportingRole = other.supportingRole ?: supportingRole,
            errorWeight = other.errorWeight ?: errorWeight,
            textWeight = other.textWeight ?: textWeight,
            countPlacement = other.countPlacement ?: countPlacement,
            labelPlacement = other.labelPlacement ?: labelPlacement,
            labelWidth = other.labelWidth.takeOrElse { labelWidth }
        )
    }

    /**
     * The air scales: the height, the least width, and the room beside the text and around an icon. The shape, an
     * icon and the border do not.
     *
     * The room above and below the text follows the height and not the scale: it gives up, or takes, half of what
     * the height loses or gains. A line of text is not air, so what the two paddings leave of the height for it
     * stays what it was, and a field of one line is as tall as its style says at every density. Material's dense
     * text fields are drawn the same way. A style that sets no height has nothing to follow, and its padding is
     * scaled.
     */
    override fun scaled(scale: Float): TextFieldStyle = if (scale == 1f) {
        this
    } else {
        val scaledHeight = height.scaledForDensity(scale)
        TextFieldStyle(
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
            focusedBorderWidth = focusedBorderWidth,
            textRole = textRole,
            labelRole = labelRole,
            labelWeight = labelWeight,
            labelGap = labelGap.scaledForDensity(scale),
            supportingRole = supportingRole,
            errorWeight = errorWeight,
            textWeight = textWeight,
            countPlacement = countPlacement,
            labelPlacement = labelPlacement,
            labelWidth = labelWidth.scaledForDensity(scale)
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is TextFieldStyle && fields().contentEquals(other.fields())
    }

    override fun hashCode(): Int = fields().contentHashCode()

    /** Every field of the style, in their order: what two styles are compared and hashed by. */
    private fun fields(): Array<Any?> = arrayOf(
        shape,
        height,
        minWidth,
        horizontalPadding,
        verticalPadding,
        iconPadding,
        iconSize,
        borderWidth,
        focusedBorderWidth,
        textRole,
        labelRole,
        labelWeight,
        labelGap,
        supportingRole,
        errorWeight,
        textWeight,
        countPlacement,
        labelPlacement,
        labelWidth
    )

    override fun toString(): String = "TextFieldStyle(shape=$shape, height=$height, minWidth=$minWidth, " +
        "horizontalPadding=$horizontalPadding, verticalPadding=$verticalPadding, iconPadding=$iconPadding, " +
        "iconSize=$iconSize, borderWidth=$borderWidth, focusedBorderWidth=$focusedBorderWidth, textRole=$textRole, " +
        "labelRole=$labelRole, labelWeight=$labelWeight, labelGap=$labelGap, supportingRole=$supportingRole, " +
        "errorWeight=$errorWeight, textWeight=$textWeight, countPlacement=$countPlacement, " +
        "labelPlacement=$labelPlacement, labelWidth=$labelWidth)"

    /** The text field's style key: `PantrixTheme.style(TextFieldStyle)`. */
    public companion object : PantrixStyleKey<TextFieldStyle>("textField") {
        override val preset: TextFieldStyle = TextFieldStyle(
            shape = ShapeRole.Medium,
            height = 48.dp,
            minWidth = 280.dp,
            horizontalPadding = 14.dp,
            verticalPadding = 11.dp,
            iconPadding = 10.dp,
            iconSize = IconSizeRole.ExtraLarge,
            borderWidth = 1.dp,
            focusedBorderWidth = 2.dp,
            textRole = TypeRole.Body
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): TextFieldStyle? {
            return if (overrides.hasOverridesFor(name)) {
                TextFieldStyle(
                    shape = overrides.shape("textField.shape"),
                    height = overrides.dimension("textField.height"),
                    minWidth = overrides.dimension("textField.minWidth"),
                    horizontalPadding = overrides.dimension("textField.horizontalPadding"),
                    verticalPadding = overrides.dimension("textField.verticalPadding"),
                    iconPadding = overrides.dimension("textField.iconPadding"),
                    iconSize = overrides.iconSize("textField.iconSize"),
                    borderWidth = overrides.dimension("textField.borderWidth"),
                    focusedBorderWidth = overrides.dimension("textField.focusedBorderWidth"),
                    labelGap = overrides.dimension("textField.labelGap"),
                    labelWidth = overrides.dimension("textField.labelWidth")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What a field of this style types in: its [TextFieldStyle.textRole] on the theme's scale, the body's where unset, in
 * its [TextFieldStyle.textWeight].
 */
@Composable
@ReadOnlyComposable
internal fun TextFieldStyle.typed(): TextStyle {
    val type = placeholderType()
    return if (textWeight == null) type else type.copy(fontWeight = textWeight)
}

/** What a field of this style sets its placeholder in: its [TextFieldStyle.textRole], in the role's own weight. */
@Composable
@ReadOnlyComposable
internal fun TextFieldStyle.placeholderType(): TextStyle = PantrixTheme.typography[textRole ?: TypeRole.Body]

/** What this style's label is set in: its [TextFieldStyle.labelRole], the label's where unset, in its weight. */
@Composable
@ReadOnlyComposable
internal fun TextFieldStyle.labelled(): TextStyle {
    val type = PantrixTheme.typography[labelRole ?: TypeRole.Label]
    return if (labelWeight == null) type else type.copy(fontWeight = labelWeight)
}

/**
 * What [PantrixTextField] is painted with, for a field that does not take the theme's: a colour that is set is used,
 * and one that is left out stays the theme's role. A product gives the colours it changes and no others:
 *
 * ```
 * PantrixTextField(
 *     state = state,
 *     label = stringResource(R.string.email),
 *     colors = TextFieldColors(focusedBorder = brand, cursor = brand)
 * )
 * ```
 *
 * They are the colours of an enabled field, read-only or not. A disabled one is drawn in the theme's disabled roles
 * whatever is given here, so that a disabled field looks the same across a product.
 *
 * @property container The box's fill. The theme's `surface`.
 * @property border The box's border at rest. The theme's `border`.
 * @property hoveredBorder The border under a pointer. The theme's `borderHover`, a notch stronger than [border].
 * @property focusedBorder The border while the field has the focus. The theme's `primary`.
 * @property error What says the text is wrong: the border, the label, the message under the box, the caret, and the
 *   count once it is past its limit. The theme's `danger`.
 * @property text The typed text. The theme's `textPrimary`.
 * @property label The label above the box. Left out, it is drawn as any text is where the field stands, since it is
 *   outside the box on whatever the field is put on: in `textPrimary` on the theme's own ground, and in the content
 *   colour of a fill.
 * @property placeholder The placeholder. The theme's `textSecondary`.
 * @property supportingText The help under the box, and the count. The theme's `textSecondary`.
 * @property icon What an icon in a slot is drawn in unless it sets a tint of its own, and the clear button's cross.
 *   The theme's `textSecondary`.
 * @property cursor The caret, and with it the handles and the highlight of a selection. The theme's `primary`.
 * @property scrollBar The bar that shows how far the text of a box of several lines is scrolled. The theme's
 *   `borderStrong`: it is a mark beside the text, and the box's soft edge would not be seen there.
 * @property errorLabel The label of a field whose text is wrong. [error], unless given: a design that says the error
 *   with the border and the message alone gives the label's own colour.
 */
@Immutable
public data class TextFieldColors(
    public val container: Color = Color.Unspecified,
    public val border: Color = Color.Unspecified,
    public val hoveredBorder: Color = Color.Unspecified,
    public val focusedBorder: Color = Color.Unspecified,
    public val error: Color = Color.Unspecified,
    public val text: Color = Color.Unspecified,
    public val label: Color = Color.Unspecified,
    public val placeholder: Color = Color.Unspecified,
    public val supportingText: Color = Color.Unspecified,
    public val icon: Color = Color.Unspecified,
    public val cursor: Color = Color.Unspecified,
    public val scrollBar: Color = Color.Unspecified,
    public val errorLabel: Color = Color.Unspecified
)

/**
 * The colours every field takes where it is given none of its own: those of the nearest [ProvideTextFieldColors], and
 * outside one none, which leaves the theme's roles.
 */
public val LocalTextFieldColors: ProvidableCompositionLocal<TextFieldColors> =
    staticCompositionLocalOf { TextFieldColors() }

/**
 * Gives every field in [content] that sets no colours of its own [colors]: a brand whose placeholders, help or error
 * labels are drawn otherwise than the theme's roles gives them once, around its screens, where it would otherwise
 * give them to every field.
 *
 * ```
 * ProvideTextFieldColors(TextFieldColors(placeholder = brand.quiet, errorLabel = PantrixTheme.colors.textPrimary)) {
 *     content()
 * }
 * ```
 *
 * @param colors the colours, the ones it sets over those around; what it leaves out stays as it was.
 * @param content what takes them.
 */
@Composable
public fun ProvideTextFieldColors(colors: TextFieldColors, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalTextFieldColors provides colors.over(LocalTextFieldColors.current), content = content)
}

/** These colours, with [under]'s where one is not set. */
private fun TextFieldColors.over(under: TextFieldColors): TextFieldColors = TextFieldColors(
    container = container.takeOrElse { under.container },
    border = border.takeOrElse { under.border },
    hoveredBorder = hoveredBorder.takeOrElse { under.hoveredBorder },
    focusedBorder = focusedBorder.takeOrElse { under.focusedBorder },
    error = error.takeOrElse { under.error },
    text = text.takeOrElse { under.text },
    label = label.takeOrElse { under.label },
    placeholder = placeholder.takeOrElse { under.placeholder },
    supportingText = supportingText.takeOrElse { under.supportingText },
    icon = icon.takeOrElse { under.icon },
    cursor = cursor.takeOrElse { under.cursor },
    scrollBar = scrollBar.takeOrElse { under.scrollBar },
    errorLabel = errorLabel.takeOrElse { under.errorLabel }
)

/**
 * These colours with those around and then the theme's roles where one is not set: what a field is drawn in. The label
 * is the one colour that can stay unset, which leaves it to what a text is drawn in where the field stands.
 */
@Composable
@ReadOnlyComposable
internal fun TextFieldColors?.orTheme(): TextFieldColors {
    val theme = PantrixTheme.colors
    val own = (this ?: TextFieldColors()).over(LocalTextFieldColors.current)
    val error = own.error.takeOrElse { theme.danger.color }
    return TextFieldColors(
        container = own.container.takeOrElse { theme.surface },
        border = own.border.takeOrElse { theme.border },
        hoveredBorder = own.hoveredBorder.takeOrElse { theme.borderHover },
        focusedBorder = own.focusedBorder.takeOrElse { theme.primary.color },
        error = error,
        text = own.text.takeOrElse { theme.textPrimary },
        label = own.label,
        placeholder = own.placeholder.takeOrElse { theme.textSecondary },
        supportingText = own.supportingText.takeOrElse { theme.textSecondary },
        icon = own.icon.takeOrElse { theme.textSecondary },
        cursor = own.cursor.takeOrElse { theme.primary.color },
        scrollBar = own.scrollBar.takeOrElse { theme.borderStrong },
        errorLabel = own.errorLabel.takeOrElse { error }
    )
}

/** The help's, the message's and the count's type: the style's role, the footnote's unless it gives one. */
@Composable
@ReadOnlyComposable
internal fun TextFieldStyle.supporting(): TextStyle = PantrixTheme.typography[supportingRole ?: TypeRole.Footnote]

/** An error's message: the help's type at the style's error weight, if it gives one. */
@Composable
@ReadOnlyComposable
internal fun TextFieldStyle.erring(): TextStyle {
    val type = supporting()
    return if (errorWeight == null) type else type.copy(fontWeight = errorWeight)
}

/**
 * The shape a field draws for its line count. [ShapeRole.Full] would turn a box of several lines into a capsule whose
 * curve runs into the first line of text, so such a field takes [ShapeRole.Large]. Every other shape, a fixed one
 * included, is drawn as it is given.
 */
internal fun ShapeSpec.forLines(singleLine: Boolean): ShapeSpec = if (!singleLine && this == ShapeRole.Full) {
    ShapeRole.Large
} else {
    this
}

/** Where a field's count of its limit stands. */
public enum class FieldCountPlacement {
    /** Under the box, at its end, after the help. The default. */
    Below,

    /** At the label's end, over the box, where a field that may stay empty writes the word for it. */
    Label
}

/** Where a field's label stands. */
public enum class FieldLabelPlacement {
    /** Over the box. The default. */
    Above,

    /** In a column at the box's start, as wide as the style's `labelWidth`, the box beside it. */
    Start
}

/** How wide the column at a field's start is, where its label stands there and its style gives no width. */
internal val LABEL_COLUMN_WIDTH = 160.dp
