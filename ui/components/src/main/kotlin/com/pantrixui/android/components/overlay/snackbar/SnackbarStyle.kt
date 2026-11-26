package com.pantrixui.android.components.overlay.snackbar

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.shape.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity

/** Where a [PantrixSnackbarHost] shows its snackbars. */
public enum class SnackbarPlacement {
    /** Along the top edge, in the middle. */
    Top,

    /** In the bottom corner where lines start: bottom left, and bottom right in a right-to-left layout. */
    BottomStart,

    /** Along the bottom edge, in the middle. */
    BottomCenter,

    /**
     * In the bottom corner where lines end: bottom right, and bottom left in a right-to-left layout. In a wide window
     * it keeps clear of navigation along the start edge, such as a sidebar.
     */
    BottomEnd
}

/**
 * [PantrixSnackbarHost]'s placement and its snackbars' geometry.
 *
 * The padding inside a snackbar comes from the theme's spacing, and its height and margin scale with the density as
 * well; the width limit and the elevation do not. A snackbar's colours are not part of its style: they come from its
 * [SnackbarTone]'s colour role, and from [SnackbarColors] where a host has its own.
 */
@Immutable
public class SnackbarStyle(
    /** Where the host shows its snackbars: in the middle of the bottom edge. */
    public val placement: SnackbarPlacement? = null,
    /** The snackbar's corners: extra small. */
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    /** The widest a snackbar gets. In a narrower host it spans the host, less the margin. */
    public val maxWidth: Dp = Dp.Unspecified,
    /** The height of a snackbar whose message fits on one line. */
    public val minHeight: Dp = Dp.Unspecified,
    /** Kept clear between a snackbar and the host's edges, inside the window's safe area. */
    public val margin: Dp = Dp.Unspecified,
    /** How high the snackbar floats over the app, which is how large its shadow is. */
    public val elevation: Dp = Dp.Unspecified
) : PantrixStyle<SnackbarStyle> {
    override fun merge(other: SnackbarStyle?): SnackbarStyle = if (other == null) {
        this
    } else {
        SnackbarStyle(
            placement = other.placement ?: placement,
            shape = other.shape.takeOrElse { shape },
            maxWidth = other.maxWidth.takeOrElse { maxWidth },
            minHeight = other.minHeight.takeOrElse { minHeight },
            margin = other.margin.takeOrElse { margin },
            elevation = other.elevation.takeOrElse { elevation }
        )
    }

    override fun scaled(scale: Float): SnackbarStyle = if (scale == 1f) {
        this
    } else {
        SnackbarStyle(
            placement = placement,
            shape = shape,
            maxWidth = maxWidth,
            minHeight = minHeight.scaledForDensity(scale),
            margin = margin.scaledForDensity(scale),
            elevation = elevation
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is SnackbarStyle &&
            placement == other.placement && shape == other.shape && maxWidth == other.maxWidth &&
            minHeight == other.minHeight && margin == other.margin && elevation == other.elevation
    }

    override fun hashCode(): Int = arrayOf(placement, shape, maxWidth, minHeight, margin, elevation).contentHashCode()

    override fun toString(): String = "SnackbarStyle(placement=$placement, shape=$shape, maxWidth=$maxWidth, " +
        "minHeight=$minHeight, margin=$margin, elevation=$elevation)"

    /** The snackbar's style key: `PantrixTheme.style(SnackbarStyle)`. */
    public companion object : PantrixStyleKey<SnackbarStyle>("snackbar") {
        override val preset: SnackbarStyle = SnackbarStyle(
            placement = SnackbarPlacement.BottomCenter,
            shape = ShapeRole.ExtraSmall,
            maxWidth = 600.dp,
            minHeight = 48.dp,
            margin = 12.dp,
            elevation = 6.dp
        )

        override fun brandOverride(
            overrides: ComponentTokenOverrides
        ): SnackbarStyle? = if (overrides.hasOverridesFor(name)) {
            SnackbarStyle(
                shape = overrides.shape("snackbar.shape"),
                maxWidth = overrides.dimension("snackbar.maxWidth"),
                minHeight = overrides.dimension("snackbar.minHeight"),
                margin = overrides.dimension("snackbar.margin"),
                elevation = overrides.dimension("snackbar.elevation")
            )
        } else {
            null
        }
    }
}

/**
 * How long a [SnackbarDuration.Short] snackbar stays: Material 3's short snackbar, before Android's accessibility
 * settings lengthen it.
 */
internal const val SNACKBAR_SHORT_MILLIS: Long = 4_000L

/**
 * How long a [SnackbarDuration.Long] snackbar stays: Material 3's long snackbar, before Android's accessibility
 * settings lengthen it.
 */
internal const val SNACKBAR_LONG_MILLIS: Long = 10_000L

/** How far sideways a released snackbar must have been dragged to go: Material 3's swipe-to-dismiss threshold. */
internal val SnackbarSwipeDistance: Dp = 56.dp

/**
 * How fast, per second, a sideways fling takes a snackbar away however short it was: Material 3's velocity threshold.
 */
internal val SnackbarSwipeVelocity: Dp = 125.dp

/**
 * What the snackbars of a [PantrixSnackbarHost] are painted with, for a host that does not take their tones' colours:
 * a colour that is set is used on every snackbar of the host, and one that is left out stays the tone's.
 *
 * ```
 * PantrixSnackbarHost(snackbars, colors = SnackbarColors(container = brand.color, content = brand.onColor))
 * ```
 *
 * A tone still gives a snackbar its icon and the way it is announced: only what it is painted in is the host's.
 *
 * A fill given here that is one of the theme's own colours brings the colour the theme pairs with it for what is drawn
 * on it, unless that is given too. A fill no role has does not: what reads on it is the caller's to give.
 *
 * @property container The snackbar's fill. The `color` of its tone's role.
 * @property content The message, the icon, the action's label and the close button's cross: the colour that reads on
 *   [container]. The `onColor` of its tone's role.
 */
@Immutable
public data class SnackbarColors(
    public val container: Color = Color.Unspecified,
    public val content: Color = Color.Unspecified
)
