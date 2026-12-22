package com.pantrixui.android.components.elements.button

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.common.writtenOnAFill
import com.pantrixui.android.components.elements.divider.DividerDash
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColor
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.iconsize.takeOrElse
import com.pantrixui.android.foundation.token.shadow.ShadowSpec
import com.pantrixui.android.foundation.token.shadow.takeOrElse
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
 * How prominent a button is.
 *
 * Four of them are a ladder rather than a menu, each one quieter than the one above it: [Solid] is filled in the
 * role's colour, [Soft] in the role's pale container, [Outline] has no fill and an edge, and [Text] has neither.
 * Reading them in that order, which is not the order they are declared in, is how to pick one: go down until the
 * button stops competing with what is around it.
 *
 * [Subtle] stands on [Soft]'s rung: the same pale fill, with a faint edge in its content colour that keeps the
 * button's shape where the fill alone barely parts from the background.
 *
 * [Destructive] is not a rung. It says what the button *does*, which is why it is the only variant
 * that changes the colour role, and why it sits at the bottom out of the ladder's reach.
 */
public enum class ButtonVariant {
    /** The one primary action on a screen. The default. */
    Solid,

    /** Secondary on a busy surface, where a filled shape would compete. */
    Outline,

    /** Secondary, still clearly a button: a pale fill in the role's container colour. */
    Soft,

    /**
     * [Soft] with a faint edge, so the shape still shows where the pale fill alone would fade into what is
     * around it.
     */
    Subtle,

    /** Tertiary: toolbar actions, "cancel". No surface at all. */
    Text,

    /** Destructive and irreversible. Never the only action in a dialog. */
    Destructive
}

/**
 * Five heights, stepping by 8dp from 24 to 56.
 *
 * [Medium] is the default and the one to reach for. The two ends are for the places a default would
 * be wrong rather than for a general sense of scale: [ExtraSmall] inside a dense table row or beside
 * a field, [ExtraLarge] as the single action a phone screen is built around.
 */
public enum class ButtonSize {
    /** 24dp tall: inside a dense table row, or beside a field. */
    ExtraSmall,

    /** 32dp tall. */
    Small,

    /** 40dp tall: the default, and the one to reach for. */
    Medium,

    /** 48dp tall. */
    Large,

    /** 56dp tall: the single action a phone screen is built around. */
    ExtraLarge
}

/**
 * What a button is painted with. [ButtonVariant.colors] gives a variant's in `primary`, and `PantrixColor.buttonColors`
 * the same prominences in any role.
 *
 * @property container The fill; transparent for an outline or a text button.
 * @property content The label's and the icon's colour.
 * @property border The edge's colour, or `Color.Unspecified` for a button without an edge.
 */
@Immutable
public data class ButtonColors(
    public val container: Color,
    public val content: Color,
    public val border: Color = Color.Unspecified
)

/**
 * The variant's colours, from the theme's `primary` role, and `danger` for [ButtonVariant.Destructive]. The default
 * `colors` of [PantrixButton]; [ButtonColors] of your own override it for one button.
 *
 * [ButtonVariant.Outline] and [ButtonVariant.Text] have no fill of their own. On a fill that says what is written on
 * it, a top bar of the brand's colour, they are written as it is, their edge too, where the theme's `primary` would
 * hardly be told from the fill. On the theme's own grounds they keep `primary`.
 */
@Composable
@ReadOnlyComposable
public fun ButtonVariant.colors(): ButtonColors {
    val colors = PantrixTheme.colors
    val written = writtenOnAFill()
    return when (this) {
        ButtonVariant.Solid -> ButtonColors(container = colors.primary.color, content = colors.primary.onColor)

        ButtonVariant.Outline -> ButtonColors(
            container = Color.Transparent,
            content = written ?: colors.primary.color,
            border = written ?: colors.primary.color
        )

        ButtonVariant.Soft -> ButtonColors(container = colors.primary.container, content = colors.primary.onContainer)

        ButtonVariant.Subtle -> ButtonColors(
            container = colors.primary.container,
            content = colors.primary.onContainer,
            border = colors.primary.onContainer.copy(alpha = 0.3f)
        )

        ButtonVariant.Text -> ButtonColors(container = Color.Transparent, content = written ?: colors.primary.color)

        ButtonVariant.Destructive -> ButtonColors(container = colors.danger.color, content = colors.danger.onColor)
    }
}

/**
 * The same prominences, drawn from any role instead of from `primary`.
 *
 * `ButtonVariant.Destructive.colors()` stays the way to say "this deletes something", and it keeps
 * its own meaning: a variant is what the button *is*. This is only what it is *painted with*, for a
 * button that carries a status — "Mark as paid" in `success`, "Retry" in `warning` — so
 * [ButtonVariant.Destructive] here paints exactly like [ButtonVariant.Solid] rather than quietly
 * ignoring the role it was handed.
 *
 * [ButtonVariant.Subtle] is [ButtonVariant.Soft] with an edge here too, and the edge is all that
 * tells the two apart. It is drawn in the role's own colour at full strength, where the default
 * draws `primary.onContainer` at 30%.
 *
 * ```
 * PantrixButton(
 *     text = stringResource(R.string.mark_paid),
 *     onClick = onMarkPaid,
 *     colors = PantrixTheme.colors.success.buttonColors(),
 *     tagKey = "mark_paid"
 * )
 * ```
 *
 * @param variant the prominence the colours are for: [ButtonVariant.Solid] unless told.
 */
public fun PantrixColor.buttonColors(variant: ButtonVariant = ButtonVariant.Solid): ButtonColors = when (variant) {
    ButtonVariant.Solid, ButtonVariant.Destructive -> ButtonColors(container = color, content = onColor)

    ButtonVariant.Soft -> ButtonColors(container = container, content = onContainer)

    // The edge is what keeps Subtle from being Soft under another name.
    ButtonVariant.Subtle -> ButtonColors(container = container, content = onContainer, border = color)

    ButtonVariant.Outline -> ButtonColors(container = Color.Transparent, content = color, border = color)

    ButtonVariant.Text -> ButtonColors(container = Color.Transparent, content = color)
}

/**
 * One [ButtonSize]'s height, horizontal padding, icon size and label's type.
 *
 * @property height The button's height.
 * @property horizontalPadding The space between the button's sides and its content.
 * @property iconSize The size of a button's spinner while it loads, and of the icon of an icon button that stands
 *   among text buttons of this style, in a group, a toolbar or a page's actions: a step of the icon size scale, or a
 *   fixed size. An icon put in a button's own slot is as large as it is made, and an icon button that stands on its
 *   own takes [com.pantrixui.android.components.elements.iconbutton.IconButtonStyle].
 * @property labelRole The step of the type scale the label takes its size and line from: `caption` at
 *   [ButtonSize.ExtraSmall], `footnote`, `label`, `body`, and `callout` at [ButtonSize.ExtraLarge], unless a brand or a
 *   theme gives another.
 * @property labelWeight The label's weight: the theme's `label` weight at every size unless given, as a brand whose
 *   buttons are written in bold gives it.
 */
@Immutable
public class ButtonSizeStyle(
    public val height: Dp = Dp.Unspecified,
    public val horizontalPadding: Dp = Dp.Unspecified,
    public val iconSize: IconSizeSpec = IconSizeSpec.Unspecified,
    public val labelRole: TypeRole? = null,
    public val labelWeight: FontWeight? = null
) : PantrixStyle<ButtonSizeStyle> {
    override fun merge(other: ButtonSizeStyle?): ButtonSizeStyle = if (other == null) {
        this
    } else {
        ButtonSizeStyle(
            height = other.height.takeOrElse { height },
            horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding },
            iconSize = other.iconSize.takeOrElse { iconSize },
            labelRole = other.labelRole ?: labelRole,
            labelWeight = other.labelWeight ?: labelWeight
        )
    }

    override fun scaled(scale: Float): ButtonSizeStyle = if (scale == 1f) {
        this
    } else {
        ButtonSizeStyle(
            height = height.scaledForDensity(scale),
            horizontalPadding = horizontalPadding.scaledForDensity(scale),
            iconSize = iconSize,
            labelRole = labelRole,
            labelWeight = labelWeight
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is ButtonSizeStyle &&
            height == other.height && horizontalPadding == other.horizontalPadding && iconSize == other.iconSize &&
            labelRole == other.labelRole && labelWeight == other.labelWeight
    }

    override fun hashCode(): Int =
        arrayOf(height, horizontalPadding, iconSize, labelRole, labelWeight).contentHashCode()

    override fun toString(): String = "ButtonSizeStyle(height=$height, horizontalPadding=$horizontalPadding, " +
        "iconSize=$iconSize, labelRole=$labelRole, labelWeight=$labelWeight)"
}

/**
 * The label's type for [size] in this style.
 *
 * A button four heights apart from another should not be set in the same 14sp: the text is part of
 * the size, not a fixed thing the size happens to surround. So the size and the line height come
 * from the step of Pantrix's own scale that suits the height — `caption` at 24dp through `callout` at
 * 56dp, or the size's [ButtonSizeStyle.labelRole] — while the weight and the tracking stay `label`'s,
 * because all five are still button labels and a lighter small button would read as a caption that
 * happens to be tappable. A brand whose labels are heavier gives [ButtonSizeStyle.labelWeight].
 *
 * Borrowing a step rather than the whole role is the point. `PantrixText`'s rule that a type role is
 * three things holds for text that *is* that role; a button's label is a label at every size.
 *
 * Nothing here moves with the density. Type is its own scale, and somebody who asked for a tighter
 * layout has not asked for smaller words.
 */
@Composable
@ReadOnlyComposable
internal fun ButtonStyle.labelOf(size: ButtonSize): TextStyle {
    val typography = PantrixTheme.typography
    val geometry = forSize(size)
    return typography[geometry.labelRole ?: size.labelRole].copy(
        fontWeight = geometry.labelWeight ?: typography.label.fontWeight,
        letterSpacing = typography.label.letterSpacing
    )
}

/** The label's type for this size in the theme's button style. */
@Composable
@ReadOnlyComposable
internal fun ButtonSize.labelStyle(): TextStyle = PantrixTheme.style(ButtonStyle).labelOf(this)

/** The step of the type scale a label of this size takes where its style gives none. */
private val ButtonSize.labelRole: TypeRole
    get() = when (this) {
        ButtonSize.ExtraSmall -> TypeRole.Caption
        ButtonSize.Small -> TypeRole.Footnote
        ButtonSize.Medium -> TypeRole.Label
        ButtonSize.Large -> TypeRole.Body
        ButtonSize.ExtraLarge -> TypeRole.Callout
    }

@Composable
@ReadOnlyComposable
internal fun ButtonSize.geometry(): ButtonSizeStyle = PantrixTheme.style(ButtonStyle).forSize(this)

/** This style's height, padding and icon size for [size]. */
internal fun ButtonStyle.forSize(size: ButtonSize): ButtonSizeStyle = when (size) {
    ButtonSize.ExtraSmall -> extraSmall
    ButtonSize.Small -> small
    ButtonSize.Medium -> medium
    ButtonSize.Large -> large
    ButtonSize.ExtraLarge -> extraLarge
}

/**
 * [PantrixButton]'s geometry: its shape, its press feedback, and a height, padding, icon size and label's type for
 * each [ButtonSize]. [com.pantrixui.android.components.elements.iconbutton.PantrixIconButton] has a style of its own,
 * [com.pantrixui.android.components.elements.iconbutton.IconButtonStyle]; an icon button in a row of text buttons, in a
 * group, a toolbar or a page's actions, takes this one's sizes, so that it is as tall as they are.
 *
 * @property shape The button's shape: [ShapeRole.Full], a pill.
 * @property pressedScale Scale while pressed. `1f` means none, the preset's: the state layer carries the feedback.
 * @property extraSmall [ButtonSize.ExtraSmall]'s geometry.
 * @property small [ButtonSize.Small]'s geometry.
 * @property medium [ButtonSize.Medium]'s geometry.
 * @property large [ButtonSize.Large]'s geometry.
 * @property extraLarge [ButtonSize.ExtraLarge]'s geometry.
 * @property solidShadow The shadow under a [ButtonVariant.Solid] button that can be pressed, drawn as a page draws one,
 *   in the button's own fill at the alpha of each layer's colour: unspecified, which draws none, unless given. A design
 *   whose main buttons glow in their colour gives it.
 * @property outlineShadow The shadow under a [ButtonVariant.Outline] button that can be pressed, in its layers' own
 *   colours: unspecified, which draws none, unless given.
 * @property borderDash How the edge of a button that has one is broken into dashes: a solid edge unless given. A
 *   button that offers to add something, "+ Add step" under the steps it adds to, is drawn dashed where a design sets
 *   it apart so, as a chip's `ChipStyle.borderDash` is. Neither length follows the density.
 */
@Immutable
public class ButtonStyle(
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val pressedScale: Float = Float.NaN,
    public val extraSmall: ButtonSizeStyle = ButtonSizeStyle(),
    public val small: ButtonSizeStyle = ButtonSizeStyle(),
    public val medium: ButtonSizeStyle = ButtonSizeStyle(),
    public val large: ButtonSizeStyle = ButtonSizeStyle(),
    public val extraLarge: ButtonSizeStyle = ButtonSizeStyle(),
    public val solidShadow: ShadowSpec = ShadowSpec.Unspecified,
    public val outlineShadow: ShadowSpec = ShadowSpec.Unspecified,
    public val borderDash: DividerDash? = null
) : PantrixStyle<ButtonStyle> {
    override fun merge(other: ButtonStyle?): ButtonStyle = if (other == null) {
        this
    } else {
        ButtonStyle(
            shape = other.shape.takeOrElse { shape },
            pressedScale = if (other.pressedScale.isNaN()) pressedScale else other.pressedScale,
            extraSmall = extraSmall.merge(other.extraSmall),
            small = small.merge(other.small),
            medium = medium.merge(other.medium),
            large = large.merge(other.large),
            extraLarge = extraLarge.merge(other.extraLarge),
            solidShadow = other.solidShadow.takeOrElse { solidShadow },
            outlineShadow = other.outlineShadow.takeOrElse { outlineShadow },
            borderDash = other.borderDash ?: borderDash
        )
    }

    override fun scaled(scale: Float): ButtonStyle = if (scale == 1f) {
        this
    } else {
        ButtonStyle(
            shape = shape,
            pressedScale = pressedScale,
            extraSmall = extraSmall.scaled(scale),
            small = small.scaled(scale),
            medium = medium.scaled(scale),
            large = large.scaled(scale),
            extraLarge = extraLarge.scaled(scale),
            solidShadow = solidShadow,
            outlineShadow = outlineShadow,
            borderDash = borderDash
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is ButtonStyle &&
            shape == other.shape && pressedScale.equals(other.pressedScale) &&
            extraSmall == other.extraSmall && small == other.small && medium == other.medium &&
            large == other.large && extraLarge == other.extraLarge && solidShadow == other.solidShadow &&
            outlineShadow == other.outlineShadow && borderDash == other.borderDash
    }

    override fun hashCode(): Int = arrayOf(
        shape,
        pressedScale,
        extraSmall,
        small,
        medium,
        large,
        extraLarge,
        solidShadow,
        outlineShadow,
        borderDash
    ).contentHashCode()

    override fun toString(): String = "ButtonStyle(shape=$shape, pressedScale=$pressedScale, " +
        "extraSmall=$extraSmall, small=$small, medium=$medium, large=$large, extraLarge=$extraLarge, " +
        "solidShadow=$solidShadow, outlineShadow=$outlineShadow, borderDash=$borderDash)"

    /** The button's style key: `PantrixTheme.style(ButtonStyle)`. */
    public companion object : PantrixStyleKey<ButtonStyle>("button") {
        override val preset: ButtonStyle = ButtonStyle(
            shape = ShapeRole.Full,
            pressedScale = 1f,
            extraSmall = ButtonSizeStyle(
                height = 24.dp,
                horizontalPadding = 8.dp,
                iconSize = IconSizeRole.Medium,
                labelRole = TypeRole.Caption
            ),
            small = ButtonSizeStyle(
                height = 32.dp,
                horizontalPadding = 12.dp,
                iconSize = IconSizeRole.Large,
                labelRole = TypeRole.Footnote
            ),
            medium = ButtonSizeStyle(
                height = 40.dp,
                horizontalPadding = 16.dp,
                iconSize = IconSizeRole.ExtraLarge,
                labelRole = TypeRole.Label
            ),
            large = ButtonSizeStyle(
                height = 48.dp,
                horizontalPadding = 20.dp,
                iconSize = IconSizeSpec.Fixed(28.dp),
                labelRole = TypeRole.Body
            ),
            extraLarge = ButtonSizeStyle(
                height = 56.dp,
                horizontalPadding = 24.dp,
                iconSize = IconSizeSpec.Fixed(32.dp),
                labelRole = TypeRole.Callout
            )
        )

        override fun brandOverride(
            overrides: ComponentTokenOverrides
        ): ButtonStyle? = if (overrides.hasOverridesFor(name)) {
            ButtonStyle(
                shape = overrides.shape("button.shape"),
                extraSmall = overrides.buttonSize("extraSmall"),
                small = overrides.buttonSize("small"),
                medium = overrides.buttonSize("medium"),
                large = overrides.buttonSize("large"),
                extraLarge = overrides.buttonSize("extraLarge")
            )
        } else {
            null
        }

        private fun ComponentTokenOverrides.buttonSize(size: String) = ButtonSizeStyle(
            height = dimension("button.size.$size.height"),
            horizontalPadding = dimension("button.size.$size.horizontalPadding"),
            iconSize = iconSize("button.size.$size.iconSize")
        )
    }
}
