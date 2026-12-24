package com.pantrixui.android.components.overlay.popover

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.common.writtenIn
import com.pantrixui.android.components.elements.divider.asLineOnAFill
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.contentOn
import com.pantrixui.android.foundation.token.shadow.ShadowSpec
import com.pantrixui.android.foundation.token.shadow.takeOrElse
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.shape.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity

/** Which side of its anchor a popover prefers. It takes the opposite side where the window has no room for it. */
public enum class PopoverSide {
    /** Over the anchor. */
    Top,

    /** Under the anchor. */
    Bottom,

    /** The start edge: the left in a left-to-right layout, the right in a right-to-left one. */
    Start,

    /** The end edge: the right in a left-to-right layout, the left in a right-to-left one. */
    End
}

/** How a popover lines up with its anchor along the side it sits on. */
public enum class PopoverAlignment {
    /** Their start edges meet, or their top edges where the popover is beside its anchor. */
    Start,

    /** Centred on the anchor. */
    Center,

    /** Their end edges meet, or their bottom edges where the popover is beside its anchor. */
    End
}

/**
 * [PantrixPopover]'s geometry: how wide and tall it gets, how far it sits from its anchor and how close it comes to
 * the edges of the window.
 *
 * The gaps between what it holds come from the theme's spacing, so they follow density, and so do the padding inside
 * it, the gap, the margin and the narrowest width. The widest width, the tallest height, the corners and the shadow
 * do not. A popover's colours are not part of its style: they are the theme's, and [PopoverColors] where a call has
 * its own.
 */
@Immutable
public class PopoverStyle(
    /** The popover's corners: medium. */
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    /** The narrowest the popover gets, however little it holds. */
    public val minWidth: Dp = Dp.Unspecified,
    /** The widest the popover gets: longer text wraps. */
    public val maxWidth: Dp = Dp.Unspecified,
    /** The tallest the popover gets: what it holds scrolls beyond this, under the title. */
    public val maxHeight: Dp = Dp.Unspecified,
    /** How high the popover floats over the app, which is how large its shadow is. */
    public val elevation: Dp = Dp.Unspecified,
    /** Between the anchor and the popover. */
    public val gap: Dp = Dp.Unspecified,
    /**
     * Kept clear between the popover and the edges of the window, and of what covers the window there: a system bar,
     * a cutout, the keyboard.
     */
    public val margin: Dp = Dp.Unspecified,
    /**
     * The room inside the popover's edge, around its title and what it holds: the theme's `lg` where it is
     * unspecified. A popover that holds a list of its own, as a picker of projects, takes less.
     */
    public val padding: Dp = Dp.Unspecified,
    /**
     * The popover's shadow, drawn as a page draws one, in place of [elevation], as a menu's and a sheet's are: a theme
     * whose layers share one shadow gives it here too. Unspecified keeps the elevation.
     */
    public val shadow: ShadowSpec = ShadowSpec.Unspecified
) : PantrixStyle<PopoverStyle> {
    override fun merge(other: PopoverStyle?): PopoverStyle = if (other == null) {
        this
    } else {
        PopoverStyle(
            shape = other.shape.takeOrElse { shape },
            minWidth = other.minWidth.takeOrElse { minWidth },
            maxWidth = other.maxWidth.takeOrElse { maxWidth },
            maxHeight = other.maxHeight.takeOrElse { maxHeight },
            elevation = other.elevation.takeOrElse { elevation },
            gap = other.gap.takeOrElse { gap },
            margin = other.margin.takeOrElse { margin },
            padding = other.padding.takeOrElse { padding },
            shadow = other.shadow.takeOrElse { shadow }
        )
    }

    override fun scaled(scale: Float): PopoverStyle = if (scale == 1f) {
        this
    } else {
        PopoverStyle(
            shape = shape,
            minWidth = minWidth.scaledForDensity(scale),
            maxWidth = maxWidth,
            maxHeight = maxHeight,
            elevation = elevation,
            gap = gap.scaledForDensity(scale),
            margin = margin.scaledForDensity(scale),
            padding = padding.scaledForDensity(scale),
            shadow = shadow
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is PopoverStyle &&
            shape == other.shape && minWidth == other.minWidth && maxWidth == other.maxWidth &&
            maxHeight == other.maxHeight && elevation == other.elevation && gap == other.gap &&
            margin == other.margin && padding == other.padding && shadow == other.shadow
    }

    override fun hashCode(): Int =
        arrayOf(shape, minWidth, maxWidth, maxHeight, elevation, gap, margin, padding, shadow).contentHashCode()

    override fun toString(): String = "PopoverStyle(shape=$shape, minWidth=$minWidth, maxWidth=$maxWidth, " +
        "maxHeight=$maxHeight, elevation=$elevation, gap=$gap, margin=$margin, padding=$padding, shadow=$shadow)"

    /** The popover's style key: `PantrixTheme.style(PopoverStyle)`. */
    public companion object : PantrixStyleKey<PopoverStyle>("popover") {
        // Material 3's menu is the nearest anchored layer it specifies: 112dp at the least, at level 2. The widest
        // width and the tallest height are a line that reads on a phone, and what a phone's window leaves.
        override val preset: PopoverStyle = PopoverStyle(
            shape = ShapeRole.Medium,
            minWidth = 112.dp,
            maxWidth = 320.dp,
            maxHeight = 320.dp,
            elevation = 3.dp,
            gap = 8.dp,
            margin = 8.dp
        )

        override fun brandOverride(
            overrides: ComponentTokenOverrides
        ): PopoverStyle? = if (overrides.hasOverridesFor(name)) {
            PopoverStyle(
                shape = overrides.shape("popover.shape"),
                minWidth = overrides.dimension("popover.minWidth"),
                maxWidth = overrides.dimension("popover.maxWidth"),
                maxHeight = overrides.dimension("popover.maxHeight"),
                elevation = overrides.dimension("popover.elevation"),
                gap = overrides.dimension("popover.gap"),
                margin = overrides.dimension("popover.margin"),
                padding = overrides.dimension("popover.padding")
            )
        } else {
            null
        }
    }
}

/**
 * What a [PantrixPopover] is painted with, for a call that does not take the theme's colours: a colour that is set is
 * used, and one that is left out stays the theme's.
 *
 * ```
 * PantrixPopover(…, colors = PopoverColors(container = PantrixTheme.colors.info.container))
 * ```
 *
 * A [container] given here that is one of the theme's role colours brings the colour the theme pairs with it for what
 * the popover holds, and for the title unless a title colour is given too. A fill no role has does not: what reads
 * on it is the caller's to give, in [content].
 *
 * @property container The popover's fill. The theme's `surface`.
 * @property title The title. The theme's `textPrimary`.
 * @property border The hairline around the popover, which tells it from a surface of its own colour under it, as in
 *   the dark theme, where a shadow shows little. The theme's `divider` on the theme's own grounds. On a fill, where
 *   that line would not read, a share of [title]: the edge a subtle button has. A transparent colour draws none.
 * @property content What the popover holds is written in, where it gives no colour of its own: a text, an icon, and the
 *   colour a line between them is a share of. On the theme's own grounds each thing in it keeps the theme's default; on
 *   a fill, the colour the theme pairs with it, and the [title]'s where no role has that fill.
 */
@Immutable
public data class PopoverColors(
    public val container: Color = Color.Unspecified,
    public val title: Color = Color.Unspecified,
    public val border: Color = Color.Unspecified,
    public val content: Color = Color.Unspecified
)

/** These colours with the theme's where one is not set: what a popover is drawn in. */
@Composable
@ReadOnlyComposable
internal fun PopoverColors?.orTheme(): PopoverColors {
    val theme = PantrixTheme.colors
    val own = this ?: PopoverColors()
    // On a fill the caller gave, what the theme pairs with it; a text's own colour on the theme's grounds, and on a
    // fill no role has.
    val title = own.title.takeOrElse {
        own.content.takeOrElse {
            theme.contentOn(own.container, usual = theme.surface, otherwise = theme.textPrimary)
        }
    }
    val onAGround = !own.container.isSpecified || own.container == theme.surface || own.container == theme.background
    return PopoverColors(
        container = own.container.takeOrElse { theme.surface },
        title = title,
        // The divider, not the border colour: the edge is decoration around what the popover holds, not a control's.
        // The theme draws that line for its own grounds. On a fill it is told by what is written there.
        border = own.border.takeOrElse { if (onAGround) theme.divider else title.asLineOnAFill() },
        // On a ground each child draws in its own default. On a fill what it holds is written as the title is, unless
        // the fill has a pair of its own.
        content = own.content.takeOrElse { theme.writtenIn(own.container, title) }
    )
}
