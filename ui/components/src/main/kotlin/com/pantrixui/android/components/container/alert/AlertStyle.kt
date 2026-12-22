package com.pantrixui.android.components.container.alert

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColor
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.contentColorFor
import com.pantrixui.android.foundation.token.color.contentOn
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.iconsize.takeOrElse
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.shape.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity

/**
 * [PantrixAlert]'s geometry: its corners, the room around what it holds and between its parts, and the two lines its
 * variants draw, an edge all the way round or a bar down the leading edge.
 *
 * The room follows the density; the corners and the lines do not: they are not air. An alert's colours are not part
 * of its style: they come from its [AlertTone] and its [AlertVariant], and from [AlertColors] where an alert has its
 * own.
 *
 * @property shape The alert's corners: medium.
 * @property padding The room between the alert's edge and what it holds: 12dp.
 * @property contentGap The room between the icon and the text, and between the text and the close button: 8dp.
 * @property borderWidth How thick the edge of [AlertVariant.Outline] is: 1dp.
 * @property accentWidth How wide the bar of [AlertVariant.Accent] is: 4dp.
 * @property horizontalPadding The room between the alert's start and end edges and what it holds, where it is not
 *   [padding]: unspecified in the preset, which takes [padding].
 * @property verticalPadding The room between the alert's top and bottom edges and what it holds, where it is not
 *   [padding]: unspecified in the preset, which takes [padding].
 * @property iconSize How large the icon is, and how tall the text's first line, which the icon and the close button
 *   stand on: unspecified in the preset, which takes an icon's own size (`IconStyle`), the icon size scale's largest
 *   step. An alert in a small type takes a smaller step. It is a mark and not air: the density leaves it as it is.
 */
@Immutable
public class AlertStyle(
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val padding: Dp = Dp.Unspecified,
    public val contentGap: Dp = Dp.Unspecified,
    public val borderWidth: Dp = Dp.Unspecified,
    public val accentWidth: Dp = Dp.Unspecified,
    public val horizontalPadding: Dp = Dp.Unspecified,
    public val verticalPadding: Dp = Dp.Unspecified,
    public val iconSize: IconSizeSpec = IconSizeSpec.Unspecified
) : PantrixStyle<AlertStyle> {
    override fun merge(other: AlertStyle?): AlertStyle {
        return if (other == null) {
            this
        } else {
            AlertStyle(
                shape = other.shape.takeOrElse { shape },
                padding = other.padding.takeOrElse { padding },
                contentGap = other.contentGap.takeOrElse { contentGap },
                borderWidth = other.borderWidth.takeOrElse { borderWidth },
                accentWidth = other.accentWidth.takeOrElse { accentWidth },
                horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding },
                verticalPadding = other.verticalPadding.takeOrElse { verticalPadding },
                iconSize = other.iconSize.takeOrElse { iconSize }
            )
        }
    }

    /** The room is air, and follows the density. The corners, the two lines and the icon stay as they are. */
    override fun scaled(scale: Float): AlertStyle = if (scale == 1f) {
        this
    } else {
        AlertStyle(
            shape = shape,
            padding = padding.scaledForDensity(scale),
            contentGap = contentGap.scaledForDensity(scale),
            borderWidth = borderWidth,
            accentWidth = accentWidth,
            horizontalPadding = horizontalPadding.scaledForDensity(scale),
            verticalPadding = verticalPadding.scaledForDensity(scale),
            iconSize = iconSize
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is AlertStyle &&
            shape == other.shape && padding == other.padding && contentGap == other.contentGap &&
            borderWidth == other.borderWidth && accentWidth == other.accentWidth &&
            horizontalPadding == other.horizontalPadding && verticalPadding == other.verticalPadding &&
            iconSize == other.iconSize
    }

    override fun hashCode(): Int =
        arrayOf(shape, padding, contentGap, borderWidth, accentWidth, horizontalPadding, verticalPadding, iconSize)
            .contentHashCode()

    override fun toString(): String = "AlertStyle(shape=$shape, padding=$padding, contentGap=$contentGap, " +
        "borderWidth=$borderWidth, accentWidth=$accentWidth, horizontalPadding=$horizontalPadding, " +
        "verticalPadding=$verticalPadding, iconSize=$iconSize)"

    /** The alert's style key: `PantrixTheme.style(AlertStyle)`. */
    public companion object : PantrixStyleKey<AlertStyle>("alert") {
        override val preset: AlertStyle = AlertStyle(
            shape = ShapeRole.Medium,
            padding = 12.dp,
            contentGap = 8.dp,
            borderWidth = 1.dp,
            accentWidth = 4.dp
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): AlertStyle? {
            return if (overrides.hasOverridesFor(name)) {
                AlertStyle(
                    shape = overrides.shape("alert.shape"),
                    padding = overrides.dimension("alert.padding"),
                    contentGap = overrides.dimension("alert.contentGap"),
                    borderWidth = overrides.dimension("alert.borderWidth"),
                    accentWidth = overrides.dimension("alert.accentWidth"),
                    horizontalPadding = overrides.dimension("alert.horizontalPadding"),
                    verticalPadding = overrides.dimension("alert.verticalPadding"),
                    iconSize = overrides.iconSize("alert.iconSize")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What [PantrixAlert] is painted with, for an alert that does not take its tone's colours: a colour that is set is
 * used, and one that is left out stays the tone's.
 *
 * ```
 * PantrixAlert(
 *     message = stringResource(R.string.new_version_ready),
 *     colors = AlertColors(container = brand.container, content = brand.onContainer, accent = brand.color)
 * )
 * ```
 *
 * A tone still gives an alert its icon and the way it is announced: only what it is painted in changes.
 *
 * A fill given here that is a role's own brings the colour the theme pairs with it, for what is written on it and
 * for the icon and the lines, unless those are given too. A fill no role has does not: what reads on it is the
 * caller's to give.
 *
 * @property container The alert's fill. The `container` of its tone's role; none in [AlertVariant.Outline], which
 *   shows what the alert stands on.
 * @property content The title and the message, what the action is drawn in unless it has a colour of its own, and
 *   the close button's cross: the colour that reads on [container]. The `onContainer` of its tone's role. None in
 *   [AlertVariant.Outline], where the alert has no fill: its text is drawn as a text is where the alert stands,
 *   `textPrimary` on the page and the content colour of a fill around it.
 * @property accent What marks the tone: the icon, the edge of [AlertVariant.Outline] unless [border] is given, and
 *   the bar of [AlertVariant.Accent]. The `color` of its tone's role.
 * @property border The edge all the way round the alert, at the style's `borderWidth`, where it is not the icon's
 *   colour: an alert of any variant given one draws it, over its fill and beside the bar of [AlertVariant.Accent].
 *   Left out, [AlertVariant.Outline]'s edge is [accent] and the other two variants draw none.
 * @property title The title, where it is written in a colour of its own: [content] unless given. A design that sets
 *   its titles in the page's darkest text over a quieter message gives that colour.
 */
@Immutable
public data class AlertColors(
    public val container: Color = Color.Unspecified,
    public val content: Color = Color.Unspecified,
    public val accent: Color = Color.Unspecified,
    public val border: Color = Color.Unspecified,
    public val title: Color = Color.Unspecified
)

/**
 * These colours with the colours of [tone]'s role where one is not set: what an alert of [variant] is drawn in.
 *
 * An outlined alert has no fill, so it gives what it holds no colour: its text is a text on whatever it stands on.
 * The other two are the role's container, with the colour the role pairs with it.
 */
@Composable
@ReadOnlyComposable
internal fun AlertColors?.orToneOf(
    tone: AlertTone,
    variant: AlertVariant
): AlertColors {
    val theme = PantrixTheme.colors
    val role = tone.role(theme)
    val own = this ?: AlertColors()
    val filled = variant != AlertVariant.Outline
    val container = if (filled) role.container else Color.Transparent
    val written = if (filled) role.onContainer else Color.Unspecified
    val content = own.content.takeOrElse { theme.contentOn(own.container, usual = container, otherwise = written) }
    // On another role's fill the tone's own colour may not read: the marks take the colour that fill is paired with.
    val given = own.container
    val marks = if (given.isSpecified && given != container) theme.contentColorFor(given) else Color.Unspecified
    val accent = own.accent.takeOrElse { marks.takeOrElse { role.color } }
    return AlertColors(
        container = own.container.takeOrElse { container },
        content = content,
        accent = accent,
        // Unspecified draws no edge: only an outlined alert has one of its own, in the colour that marks its tone.
        border = own.border.takeOrElse { if (variant == AlertVariant.Outline) accent else Color.Unspecified },
        // Unspecified writes the title as the message is, in what the alert gives what it holds.
        title = own.title
    )
}

/** The theme role this tone names. */
private fun AlertTone.role(colors: PantrixColors): PantrixColor = when (this) {
    AlertTone.Info -> colors.info
    AlertTone.Success -> colors.success
    AlertTone.Warning -> colors.warning
    AlertTone.Danger -> colors.danger
    AlertTone.Primary -> colors.primary
    AlertTone.Neutral -> colors.neutral
}
