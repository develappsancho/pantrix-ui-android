package com.pantrixui.android.components.elements.chip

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
import com.pantrixui.android.components.elements.divider.DividerDash
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.contentOn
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
 * [PantrixChip]'s geometry.
 *
 * An icon stands nearer the chip's edge than text does: on a side that has one, [iconPadding] is the room to the edge
 * in place of [horizontalPadding]. It is Material 3's rule.
 *
 * The numbers are Material 3's: 32dp tall with corners of 8dp, the medium step of the shape scale.
 *
 * An icon goes by the buttons': a small button's, the icon size scale's `lg`, since the chip is as tall as one. That is
 * the largest the chip has room for: the remove button's focus ring goes around the cross, inside the chip, and in high
 * contrast it reaches 6dp past it.
 *
 * The height and the two paddings follow the density, since they are the room around the label. The icon's size, the
 * edge's width and the shape do not.
 *
 * @property shape The chip's shape: a step of the brand's shape scale, or a fixed shape.
 * @property height The chip's height. A label set larger than it has room for, at a large font scale, makes the chip
 *   taller.
 * @property horizontalPadding The room between the label and the chip's edge, on a side that has no icon.
 * @property iconPadding The room between an icon and the chip's edge, and between an icon and the label.
 * @property iconSize The width and height of the leading icon, of a selected chip's tick and of the remove button's
 *   cross.
 * @property borderWidth The width of the edge of a chip that is not selected. The edge is drawn inside the chip, which
 *   is as large with it as without.
 * @property labelRole The role of the type scale the label is set in: the label's role unless given.
 * @property labelWeight The label's weight and a count's: their roles' own unless given, as a design whose controls are
 *   bold gives it.
 * @property countRole The role text in what follows a chip's label is set in, a count: the label's unless given, as a
 *   design that writes the count smaller than its label gives it.
 * @property reservesTouchTarget Whether a chip lower than the theme's touch target takes the whole target in the
 *   layout: yes unless given. Set to false, the chip takes its own size, and a press in the target around it still
 *   reaches it, as an inline button's does: rows of chips stand as close as a design draws them, a few points apart.
 * @property borderDash How the edge is broken into dashes: a solid edge unless given. A chip that offers to add
 *   something, "+ Add rule" after the rules it adds to, is drawn dashed where a design sets it apart so. Neither length
 *   follows the density, as a divider's dashes do not.
 */
@Immutable
public class ChipStyle(
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val height: Dp = Dp.Unspecified,
    public val horizontalPadding: Dp = Dp.Unspecified,
    public val iconPadding: Dp = Dp.Unspecified,
    public val iconSize: IconSizeSpec = IconSizeSpec.Unspecified,
    public val borderWidth: Dp = Dp.Unspecified,
    public val labelRole: TypeRole? = null,
    public val labelWeight: FontWeight? = null,
    public val countRole: TypeRole? = null,
    public val reservesTouchTarget: Boolean? = null,
    public val borderDash: DividerDash? = null
) : PantrixStyle<ChipStyle> {
    override fun merge(other: ChipStyle?): ChipStyle = if (other == null) {
        this
    } else {
        ChipStyle(
            shape = other.shape.takeOrElse { shape },
            height = other.height.takeOrElse { height },
            horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding },
            iconPadding = other.iconPadding.takeOrElse { iconPadding },
            iconSize = other.iconSize.takeOrElse { iconSize },
            borderWidth = other.borderWidth.takeOrElse { borderWidth },
            labelRole = other.labelRole ?: labelRole,
            labelWeight = other.labelWeight ?: labelWeight,
            countRole = other.countRole ?: countRole,
            reservesTouchTarget = other.reservesTouchTarget ?: reservesTouchTarget,
            borderDash = other.borderDash ?: borderDash
        )
    }

    override fun scaled(scale: Float): ChipStyle = if (scale == 1f) {
        this
    } else {
        ChipStyle(
            shape = shape,
            height = height.scaledForDensity(scale),
            horizontalPadding = horizontalPadding.scaledForDensity(scale),
            iconPadding = iconPadding.scaledForDensity(scale),
            iconSize = iconSize,
            borderWidth = borderWidth,
            labelRole = labelRole,
            labelWeight = labelWeight,
            countRole = countRole,
            reservesTouchTarget = reservesTouchTarget,
            borderDash = borderDash
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is ChipStyle && fields().contentEquals(other.fields())
    }

    override fun hashCode(): Int = fields().contentHashCode()

    override fun toString(): String = "ChipStyle(shape=$shape, height=$height, horizontalPadding=$horizontalPadding, " +
        "iconPadding=$iconPadding, iconSize=$iconSize, borderWidth=$borderWidth, " +
        "labelRole=$labelRole, labelWeight=$labelWeight, countRole=$countRole, " +
        "reservesTouchTarget=$reservesTouchTarget, borderDash=$borderDash)"

    private fun fields(): Array<Any?> = arrayOf(
        shape,
        height,
        horizontalPadding,
        iconPadding,
        iconSize,
        borderWidth,
        labelRole,
        labelWeight,
        countRole,
        reservesTouchTarget,
        borderDash
    )

    /** The chip's style key: `PantrixTheme.style(ChipStyle)`. */
    public companion object : PantrixStyleKey<ChipStyle>("chip") {
        override val preset: ChipStyle = ChipStyle(
            shape = ShapeRole.Medium,
            height = 32.dp,
            horizontalPadding = 16.dp,
            iconPadding = 8.dp,
            iconSize = IconSizeRole.Large,
            borderWidth = 1.dp
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): ChipStyle? {
            return if (overrides.hasOverridesFor(name)) {
                ChipStyle(
                    shape = overrides.shape("chip.shape"),
                    height = overrides.dimension("chip.height"),
                    horizontalPadding = overrides.dimension("chip.horizontalPadding"),
                    iconPadding = overrides.dimension("chip.iconPadding"),
                    iconSize = overrides.iconSize("chip.iconSize"),
                    borderWidth = overrides.dimension("chip.borderWidth"),
                    reservesTouchTarget = overrides.flag("chip.reservesTouchTarget")
                )
            } else {
                null
            }
        }
    }
}

/** The label's type: its role, the label's unless the style gives one, at the style's weight if it gives one. */
@Composable
@ReadOnlyComposable
internal fun ChipStyle.labelText(): TextStyle {
    val type = PantrixTheme.typography[labelRole ?: TypeRole.Label]
    return if (labelWeight == null) type else type.copy(fontWeight = labelWeight)
}

/** A count's type: its own role, or the label's, at the label's weight. */
@Composable
@ReadOnlyComposable
internal fun ChipStyle.countText(): TextStyle {
    val type = PantrixTheme.typography[countRole ?: labelRole ?: TypeRole.Label]
    return if (labelWeight == null) type else type.copy(fontWeight = labelWeight)
}

/**
 * What [PantrixChip] is painted with, for a chip that does not take the theme's: a colour that is set is used, and
 * one that is left out stays the theme's role. A product gives the colours it changes and no others:
 *
 * ```
 * PantrixChip(
 *     label = stringResource(R.string.in_stock),
 *     selected = inStock,
 *     onSelectedChange = { inStock = it },
 *     colors = ChipColors(selectedContainer = brand, selectedContent = onBrand)
 * )
 * ```
 *
 * They are the colours of a chip that can be pressed. A disabled one is drawn in the theme's disabled roles whatever
 * is given here, so that a disabled chip looks the same across a product.
 *
 * A fill given here that is one of the theme's own colours brings the colour the theme pairs with it for what is drawn
 * on it, unless that is given too. A fill no role has does not: what reads on it is the caller's to give.
 *
 * @property container The chip's fill while it is not selected. None by default: the chip is its edge and its label.
 * @property content The label while the chip is not selected. The theme's `textPrimary`.
 * @property icon The icon before the label and the cross of the remove button, while the chip is not selected. The
 *   theme's `textSecondary`.
 * @property border The chip's edge while it is not selected. The theme's `border`.
 * @property selectedContainer The fill of a filter that is on, and of a choice that is chosen. The primary role's
 *   `container`.
 * @property selectedContent The label and the tick of a filter that is on, and the label of a choice that is chosen:
 *   the colour that reads on [selectedContainer]. The primary role's `onContainer`.
 * @property selectedBorder The edge of a filter that is on and of a choice that is chosen: none, by default, as the
 *   fill marks it; a product whose chosen chip is outlined gives one.
 */
@Immutable
public data class ChipColors(
    public val container: Color = Color.Unspecified,
    public val content: Color = Color.Unspecified,
    public val icon: Color = Color.Unspecified,
    public val border: Color = Color.Unspecified,
    public val selectedContainer: Color = Color.Unspecified,
    public val selectedContent: Color = Color.Unspecified,
    public val selectedBorder: Color = Color.Unspecified
)

/** These colours with the theme's roles where one is not set: what a chip is drawn in. */
@Composable
@ReadOnlyComposable
internal fun ChipColors?.orTheme(): ChipColors {
    val theme = PantrixTheme.colors
    val primary = theme.primary
    val own = this ?: ChipColors()
    return ChipColors(
        container = own.container.takeOrElse { Color.Transparent },
        content = own.content.takeOrElse {
            theme.contentOn(own.container, usual = Color.Transparent, otherwise = theme.textPrimary)
        },
        icon = own.icon.takeOrElse {
            theme.contentOn(own.container, usual = Color.Transparent, otherwise = theme.textSecondary)
        },
        border = own.border.takeOrElse { theme.border },
        selectedContainer = own.selectedContainer.takeOrElse { primary.container },
        selectedContent = own.selectedContent.takeOrElse {
            theme.contentOn(own.selectedContainer, usual = primary.container, otherwise = primary.onContainer)
        },
        selectedBorder = own.selectedBorder.takeOrElse { Color.Transparent }
    )
}
