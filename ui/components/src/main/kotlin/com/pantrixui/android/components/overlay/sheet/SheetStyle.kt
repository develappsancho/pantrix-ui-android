package com.pantrixui.android.components.overlay.sheet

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
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.contentColorFor
import com.pantrixui.android.foundation.token.shadow.ShadowSpec
import com.pantrixui.android.foundation.token.shadow.takeOrElse
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.shape.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity

/** The edge of the window a [PantrixSheet] lies along. */
public enum class SheetEdge {
    /**
     * The bottom edge. The sheet is as wide as the window up to the style's `maxWidth` and as tall as what it holds,
     * and a drag down closes it.
     */
    Bottom,

    /**
     * The end edge, the left one in a right-to-left layout. The sheet is as tall as the window and the style's
     * `sideWidth` wide, and a drag towards the edge closes it.
     */
    End,

    /**
     * The start edge, the right one in a right-to-left layout: an app's menu, which a narrow window keeps in a sheet
     * rather than beside its content. The sheet is as tall as the window and the style's `sideWidth` wide, and a drag
     * towards the edge closes it.
     */
    Start,

    /**
     * The bottom edge in a narrow window, the `Compact` width class, as a full-screen sheet, and the end edge in every
     * wider one: a form or the details of what was pressed, which fill a phone and stand beside the content on a
     * tablet. The window is the one the sheet is shown over, and it is asked as the sheet opens: one that is open stays
     * as it is when the window changes.
     */
    Adaptive
}

/**
 * [PantrixSheet]'s geometry.
 *
 * The space between the handle, the title and the content comes from the theme's spacing, so it follows density, and so
 * do the room around the handle and the one at the title's sides. The margin, which is a target for a tap, the widths,
 * the corners, the shadow and the handle itself do not. A sheet's colours are not part of its style: they are the
 * theme's, and [SheetColors] where a call has its own.
 */
@Immutable
public class SheetStyle(
    /**
     * The corners that face the app: the top two of a sheet along the bottom edge, the start two of one along the end
     * edge. The corners at the window's edge are square. Large.
     */
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    /** The widest a sheet along the bottom edge gets; in a wider window it stays in the middle of the edge. */
    public val maxWidth: Dp = Dp.Unspecified,
    /** How wide a sheet along the end edge is, where the window leaves it that room. */
    public val sideWidth: Dp = Dp.Unspecified,
    /**
     * Kept clear between the sheet and the far side of the window, so that the scrim still shows there and a tap on it
     * closes the sheet: above a tall sheet along the bottom edge, beside a sheet along the end edge in a narrow window.
     * It is a target for a tap, so it is Android's smallest touch target.
     */
    public val margin: Dp = Dp.Unspecified,
    /** How high the sheet floats over the scrim, which is how large its shadow is. */
    public val elevation: Dp = Dp.Unspecified,
    /** How long the drag handle is, which a sheet along the bottom edge draws while a drag can move it. */
    public val handleWidth: Dp = Dp.Unspecified,
    /** How thick the drag handle is: [handleWidth] is how long it is. */
    public val handleHeight: Dp = Dp.Unspecified,
    /** Above and below the handle. */
    public val handlePadding: Dp = Dp.Unspecified,
    /** The sheet's shadow, drawn as a page draws one, in place of [elevation]. Unspecified keeps the elevation. */
    public val shadow: ShadowSpec = ShadowSpec.Unspecified,
    /**
     * How far the title and the close button stand from the sheet's sides: the theme's `lg` spacing unless given. What
     * the sheet holds has its own.
     */
    public val horizontalPadding: Dp = Dp.Unspecified,
    /**
     * The shape of the button the cross of a sheet along a side edge stands in, drawn as an outlined
     * `PantrixIconButton` and as large as the theme's. Unspecified draws the cross alone.
     */
    public val closeButtonShape: ShapeSpec = ShapeSpec.Unspecified
) : PantrixStyle<SheetStyle> {
    override fun merge(other: SheetStyle?): SheetStyle = if (other == null) {
        this
    } else {
        SheetStyle(
            shape = other.shape.takeOrElse { shape },
            maxWidth = other.maxWidth.takeOrElse { maxWidth },
            sideWidth = other.sideWidth.takeOrElse { sideWidth },
            margin = other.margin.takeOrElse { margin },
            elevation = other.elevation.takeOrElse { elevation },
            handleWidth = other.handleWidth.takeOrElse { handleWidth },
            handleHeight = other.handleHeight.takeOrElse { handleHeight },
            handlePadding = other.handlePadding.takeOrElse { handlePadding },
            shadow = other.shadow.takeOrElse { shadow },
            horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding },
            closeButtonShape = other.closeButtonShape.takeOrElse { closeButtonShape }
        )
    }

    override fun scaled(scale: Float): SheetStyle = if (scale == 1f) {
        this
    } else {
        SheetStyle(
            shape = shape,
            maxWidth = maxWidth,
            sideWidth = sideWidth,
            margin = margin,
            elevation = elevation,
            handleWidth = handleWidth,
            handleHeight = handleHeight,
            handlePadding = handlePadding.scaledForDensity(scale),
            shadow = shadow,
            horizontalPadding = horizontalPadding.scaledForDensity(scale),
            closeButtonShape = closeButtonShape
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is SheetStyle &&
            shape == other.shape && maxWidth == other.maxWidth && sideWidth == other.sideWidth &&
            margin == other.margin && elevation == other.elevation && handleWidth == other.handleWidth &&
            handleHeight == other.handleHeight && handlePadding == other.handlePadding &&
            shadow == other.shadow && horizontalPadding == other.horizontalPadding &&
            closeButtonShape == other.closeButtonShape
    }

    override fun hashCode(): Int = arrayOf(
        shape,
        maxWidth,
        sideWidth,
        margin,
        elevation,
        handleWidth,
        handleHeight,
        handlePadding,
        shadow,
        horizontalPadding,
        closeButtonShape
    ).contentHashCode()

    override fun toString(): String = "SheetStyle(shape=$shape, maxWidth=$maxWidth, sideWidth=$sideWidth, " +
        "margin=$margin, elevation=$elevation, handleWidth=$handleWidth, handleHeight=$handleHeight, " +
        "handlePadding=$handlePadding, shadow=$shadow, horizontalPadding=$horizontalPadding, " +
        "closeButtonShape=$closeButtonShape)"

    /** The sheet's style key: `PantrixTheme.style(SheetStyle)`. */
    public companion object : PantrixStyleKey<SheetStyle>("sheet") {
        // Material 3's bottom sheet: 640dp at the widest, at level 1, a handle of 32 by 4dp. Its row is 24dp, closer
        // than Material's 48dp: the handle is decorative, no touch target. Its side sheet is 400dp at the widest. The
        // strip of scrim is a touch target: 48dp.
        override val preset: SheetStyle = SheetStyle(
            shape = ShapeRole.Large,
            maxWidth = 640.dp,
            sideWidth = 400.dp,
            margin = 48.dp,
            elevation = 1.dp,
            handleWidth = 32.dp,
            handleHeight = 4.dp,
            handlePadding = 10.dp
        )

        override fun brandOverride(
            overrides: ComponentTokenOverrides
        ): SheetStyle? = if (overrides.hasOverridesFor(name)) {
            SheetStyle(
                shape = overrides.shape("sheet.shape"),
                maxWidth = overrides.dimension("sheet.maxWidth"),
                sideWidth = overrides.dimension("sheet.sideWidth"),
                margin = overrides.dimension("sheet.margin"),
                elevation = overrides.dimension("sheet.elevation"),
                handleWidth = overrides.dimension("sheet.handleWidth"),
                handleHeight = overrides.dimension("sheet.handleHeight"),
                handlePadding = overrides.dimension("sheet.handlePadding"),
                horizontalPadding = overrides.dimension("sheet.horizontalPadding"),
                closeButtonShape = overrides.shape("sheet.closeButtonShape")
            )
        } else {
            null
        }
    }
}

/**
 * What a [PantrixSheet] is painted with, for a call that does not take the theme's colours: a colour that is set is
 * used, and one that is left out stays the theme's.
 *
 * ```
 * PantrixSheet(…, colors = SheetColors(container = PantrixTheme.colors.background))
 * ```
 *
 * A [container] given here that is one of the theme's role colours brings the colour the theme pairs with it for the
 * title, the handle and the close icon, unless those are given too. A fill no role has does not: what reads on it is
 * the caller's to give.
 *
 * @property container The sheet's fill. The theme's `surface`.
 * @property title The title. The theme's `textPrimary`.
 * @property handle The drag handle of a sheet along the bottom edge, as it is drawn, with its own alpha. The theme's
 *   `textSecondary` at 40%: faint, and seen on any surface.
 * @property closeIcon The icon of the close button of a sheet along the end edge. The theme's `onSurface`.
 * @property scrim The dimming laid over the app behind the sheet, with its own alpha. The theme's `scrim`.
 * @property content What the sheet holds is written in, where it gives no colour of its own. On the theme's own grounds
 *   each thing in it keeps the theme's default; on a fill, the colour the theme pairs with it, and the [title]'s where
 *   no role has that fill.
 * @property closeContainer The fill of the button the cross stands in, where the style has a `closeButtonShape`: none
 *   unless given.
 * @property closeBorder The edge of that button. The theme's `border`, or the colour the theme pairs with a [container]
 *   that is one of its role colours.
 */
@Immutable
public data class SheetColors(
    public val container: Color = Color.Unspecified,
    public val title: Color = Color.Unspecified,
    public val handle: Color = Color.Unspecified,
    public val closeIcon: Color = Color.Unspecified,
    public val scrim: Color = Color.Unspecified,
    public val content: Color = Color.Unspecified,
    public val closeContainer: Color = Color.Unspecified,
    public val closeBorder: Color = Color.Unspecified
)

/** These colours with the theme's where one is not set: what a sheet is drawn in. */
@Composable
@ReadOnlyComposable
internal fun SheetColors?.orTheme(): SheetColors {
    val theme = PantrixTheme.colors
    val own = this ?: SheetColors()
    // What reads on a fill the caller gave, where the theme pairs a colour with it. There is none on the theme's own
    // grounds, where a text and an icon have their own colours, and none on a fill no role has.
    val onGiven = if (own.container.isSpecified) theme.contentColorFor(own.container) else Color.Unspecified
    val title = own.title.takeOrElse { onGiven.takeOrElse { theme.textPrimary } }
    return SheetColors(
        container = own.container.takeOrElse { theme.surface },
        title = title,
        handle = own.handle.takeOrElse { onGiven.takeOrElse { theme.textSecondary }.copy(alpha = SHEET_HANDLE_ALPHA) },
        closeIcon = own.closeIcon.takeOrElse { onGiven.takeOrElse { theme.onSurface } },
        scrim = own.scrim.takeOrElse { theme.scrim },
        content = own.content.takeOrElse { theme.writtenIn(own.container, title) },
        closeContainer = own.closeContainer.takeOrElse { Color.Transparent },
        closeBorder = own.closeBorder.takeOrElse { onGiven.takeOrElse { theme.border } }
    )
}

/**
 * How far a sheet along the bottom edge must be dragged down to close when it is let go: Material 3's threshold for
 * its bottom sheet. A shorter drag settles back.
 */
internal val SheetDismissDistance: Dp = 56.dp

/** How fast, per second, a fling down closes a sheet along the bottom edge however short it was: Material 3's. */
internal val SheetDismissVelocity: Dp = 125.dp

/**
 * How much of its width a drag must carry a sheet along the end edge towards that edge to close it when it is let go:
 * half, as Material 3's drawer. It is a wide panel, and a drag across it is rarely meant to close it.
 */
internal const val SIDE_SHEET_DISMISS_FRACTION: Float = 0.5f

/** How fast, per second, a fling towards the end edge closes a sheet along it: Material 3's for its drawer. */
internal val SideSheetDismissVelocity: Dp = 400.dp

/** The drag handle is the secondary text's colour at this alpha: faint, and seen on any surface. */
internal const val SHEET_HANDLE_ALPHA: Float = 0.4f

/** A half-open sheet shows this share of its window: Material 3 opens its bottom sheet half way up the screen. */
internal const val SHEET_HALF_OPEN_FRACTION: Float = 0.5f
