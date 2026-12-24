package com.pantrixui.android.components.overlay.tooltip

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
import com.pantrixui.android.foundation.token.style.scaledForDensity

/**
 * [PantrixTooltip]'s geometry: how large the label is, how far it sits from what it names, how close it comes to the
 * edges of the window, and how long a pointer rests on a control before its tooltip appears.
 *
 * The padding around the text, the gap and the margin follow density. The widest width, the corners, the shadow and
 * the pointer's rest do not. A tooltip's colours are not part of its style: they are the theme's, and [TooltipColors]
 * where a call has its own.
 */
@Immutable
public class TooltipStyle(
    /** The label's corners. */
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    /** Between the text and the label's start and end edges. */
    public val horizontalPadding: Dp = Dp.Unspecified,
    /** Between the text and the label's top and bottom edges. */
    public val verticalPadding: Dp = Dp.Unspecified,
    /** The widest the label gets: longer text wraps. */
    public val maxWidth: Dp = Dp.Unspecified,
    /** Between what the tooltip names and the tooltip. */
    public val gap: Dp = Dp.Unspecified,
    /**
     * Kept clear between the tooltip and the edges of the window, and of what covers the window there: a system bar,
     * a cutout, the keyboard.
     */
    public val margin: Dp = Dp.Unspecified,
    /** How high the label floats over the app, which is how large its shadow is. */
    public val elevation: Dp = Dp.Unspecified,
    /**
     * How long a pointer rests on a control before its tooltip appears, in milliseconds. Keyboard focus shows it at
     * once, and a finger's long press as long as Android takes one to be: this is the pointer's wait alone. `null`
     * leaves the value of the style underneath in place.
     */
    public val pointerRestMillis: Int? = null
) : PantrixStyle<TooltipStyle> {
    override fun merge(other: TooltipStyle?): TooltipStyle = if (other == null) {
        this
    } else {
        TooltipStyle(
            shape = other.shape.takeOrElse { shape },
            horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding },
            verticalPadding = other.verticalPadding.takeOrElse { verticalPadding },
            maxWidth = other.maxWidth.takeOrElse { maxWidth },
            gap = other.gap.takeOrElse { gap },
            margin = other.margin.takeOrElse { margin },
            elevation = other.elevation.takeOrElse { elevation },
            pointerRestMillis = other.pointerRestMillis ?: pointerRestMillis
        )
    }

    override fun scaled(scale: Float): TooltipStyle = if (scale == 1f) {
        this
    } else {
        TooltipStyle(
            shape = shape,
            horizontalPadding = horizontalPadding.scaledForDensity(scale),
            verticalPadding = verticalPadding.scaledForDensity(scale),
            maxWidth = maxWidth,
            gap = gap.scaledForDensity(scale),
            margin = margin.scaledForDensity(scale),
            elevation = elevation,
            pointerRestMillis = pointerRestMillis
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is TooltipStyle &&
            shape == other.shape && horizontalPadding == other.horizontalPadding &&
            verticalPadding == other.verticalPadding && maxWidth == other.maxWidth && gap == other.gap &&
            margin == other.margin && elevation == other.elevation && pointerRestMillis == other.pointerRestMillis
    }

    override fun hashCode(): Int = arrayOf(
        shape,
        horizontalPadding,
        verticalPadding,
        maxWidth,
        gap,
        margin,
        elevation,
        pointerRestMillis
    ).contentHashCode()

    override fun toString(): String = "TooltipStyle(shape=$shape, horizontalPadding=$horizontalPadding, " +
        "verticalPadding=$verticalPadding, maxWidth=$maxWidth, gap=$gap, margin=$margin, elevation=$elevation, " +
        "pointerRestMillis=$pointerRestMillis)"

    /** The tooltip's style key: `PantrixTheme.style(TooltipStyle)`. */
    public companion object : PantrixStyleKey<TooltipStyle>("tooltip") {
        // Material 3's plain tooltip: 8 by 4dp around the text, 200dp at the widest, 4dp from its anchor and no
        // shadow. The margin and the pointer's rest are not in its specification.
        override val preset: TooltipStyle = TooltipStyle(
            shape = ShapeRole.Small,
            horizontalPadding = 8.dp,
            verticalPadding = 4.dp,
            maxWidth = 200.dp,
            gap = 4.dp,
            margin = 8.dp,
            elevation = 0.dp,
            pointerRestMillis = 400
        )

        override fun brandOverride(
            overrides: ComponentTokenOverrides
        ): TooltipStyle? = if (overrides.hasOverridesFor(name)) {
            TooltipStyle(
                shape = overrides.shape("tooltip.shape"),
                horizontalPadding = overrides.dimension("tooltip.horizontalPadding"),
                verticalPadding = overrides.dimension("tooltip.verticalPadding"),
                maxWidth = overrides.dimension("tooltip.maxWidth"),
                gap = overrides.dimension("tooltip.gap"),
                margin = overrides.dimension("tooltip.margin"),
                elevation = overrides.dimension("tooltip.elevation"),
                pointerRestMillis = overrides.millis("tooltip.pointerRestMillis")
            )
        } else {
            null
        }
    }
}

/**
 * What a [PantrixTooltip] is painted with, for a call that does not take the theme's colours: a colour that is set is
 * used, and one that is left out stays the theme's.
 *
 * ```
 * PantrixTooltip(text = name, colors = TooltipColors(container = PantrixTheme.colors.primary.color)) { … }
 * ```
 *
 * A [container] given here that is one of the theme's role colours brings the colour the theme pairs with it for the
 * text, unless a [content] colour is given too. A fill no role has does not: what reads on it is the caller's to give.
 *
 * @property container The label's fill. The theme's `onSurface`: the tone opposite the theme's grounds, so that the
 *   label stands out over whatever the page shows under it, in the light theme and the dark.
 * @property content The label's text. The theme's `textInverse`, which is what reads on that tone.
 */
@Immutable
public data class TooltipColors(
    public val container: Color = Color.Unspecified,
    public val content: Color = Color.Unspecified
)

/** These colours with the theme's where one is not set: what a tooltip is drawn in. */
@Composable
@ReadOnlyComposable
internal fun TooltipColors?.orTheme(): TooltipColors {
    val theme = PantrixTheme.colors
    val own = this ?: TooltipColors()
    return TooltipColors(
        container = own.container.takeOrElse { theme.onSurface },
        // On a fill the caller gave, what the theme pairs with it; the inverse text on the tooltip's own fill, and on
        // a fill no role has.
        content = own.content.takeOrElse {
            theme.contentOn(own.container, usual = theme.onSurface, otherwise = theme.textInverse)
        }
    )
}
