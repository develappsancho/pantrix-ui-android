package com.pantrixui.android.components.overlay.dialog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.common.writtenIn
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.contentColorFor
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

/**
 * [PantrixDialog]'s geometry.
 *
 * The padding and the gaps between the title, the message and the actions come from the theme's spacing, so they
 * follow density, and so do the narrowest width and the margin. The widest width, the corners, the shadow and the icon
 * do not. A dialog's colours are not part of its style: they are the theme's, and [DialogColors] where a call has its
 * own.
 */
@Immutable
public class DialogStyle(
    /** The dialog's corners: large. */
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    /** The narrowest the dialog gets, however short its title, its message and its actions are. */
    public val minWidth: Dp = Dp.Unspecified,
    /** The widest the dialog gets: longer text wraps. A dialog that holds content of the caller's is this wide. */
    public val maxWidth: Dp = Dp.Unspecified,
    /**
     * Kept clear between the dialog and the window's edges, so the scrim still shows around it in a small window. A
     * window narrower than [minWidth] and two margins gives the dialog what is left.
     */
    public val margin: Dp = Dp.Unspecified,
    /** How high the dialog floats over the scrim, which is how large its shadow is. */
    public val elevation: Dp = Dp.Unspecified,
    /** The size of the icon above the title. */
    public val iconSize: IconSizeSpec = IconSizeSpec.Unspecified,
    /** The dialog's shadow, drawn as a page draws one, in place of [elevation]. Unspecified keeps the elevation. */
    public val shadow: ShadowSpec = ShadowSpec.Unspecified,
    /**
     * The tile the icon stands in the middle of, its width and its height, in [DialogColors.iconContainer]: unspecified
     * in the preset, which is none, the icon standing bare.
     */
    public val iconContainerSize: Dp = Dp.Unspecified,
    /** The corners of that tile: unspecified, the medium step of the shape scale. */
    public val iconShape: ShapeSpec = ShapeSpec.Unspecified,
    /**
     * Where the icon, the title and the message stand across the dialog: unspecified, the title in the middle under an
     * icon and at the start without one; `Alignment.Start` sets the three at the start, as a design that reads a
     * question from its edge does.
     */
    public val headerAlignment: Alignment.Horizontal? = null
) : PantrixStyle<DialogStyle> {
    override fun merge(other: DialogStyle?): DialogStyle = if (other == null) {
        this
    } else {
        DialogStyle(
            shape = other.shape.takeOrElse { shape },
            minWidth = other.minWidth.takeOrElse { minWidth },
            maxWidth = other.maxWidth.takeOrElse { maxWidth },
            margin = other.margin.takeOrElse { margin },
            elevation = other.elevation.takeOrElse { elevation },
            iconSize = other.iconSize.takeOrElse { iconSize },
            shadow = other.shadow.takeOrElse { shadow },
            iconContainerSize = other.iconContainerSize.takeOrElse { iconContainerSize },
            iconShape = other.iconShape.takeOrElse { iconShape },
            headerAlignment = other.headerAlignment ?: headerAlignment
        )
    }

    override fun scaled(scale: Float): DialogStyle = if (scale == 1f) {
        this
    } else {
        DialogStyle(
            shape = shape,
            minWidth = minWidth.scaledForDensity(scale),
            maxWidth = maxWidth,
            margin = margin.scaledForDensity(scale),
            elevation = elevation,
            iconSize = iconSize,
            shadow = shadow,
            iconContainerSize = iconContainerSize,
            iconShape = iconShape,
            headerAlignment = headerAlignment
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is DialogStyle && fields().contentEquals(other.fields())
    }

    override fun hashCode(): Int = fields().contentHashCode()

    /** Every field of the style, in their order: what two styles are compared and hashed by. */
    private fun fields(): Array<Any?> = arrayOf(
        shape,
        minWidth,
        maxWidth,
        margin,
        elevation,
        iconSize,
        shadow,
        iconContainerSize,
        iconShape,
        headerAlignment
    )

    override fun toString(): String = "DialogStyle(shape=$shape, minWidth=$minWidth, maxWidth=$maxWidth, " +
        "margin=$margin, elevation=$elevation, iconSize=$iconSize, shadow=$shadow, " +
        "iconContainerSize=$iconContainerSize, iconShape=$iconShape, headerAlignment=$headerAlignment)"

    /** The dialog's style key: `PantrixTheme.style(DialogStyle)`. */
    public companion object : PantrixStyleKey<DialogStyle>("dialog") {
        // Material 3's dialog: 280 to 560dp wide, at level 3.
        override val preset: DialogStyle = DialogStyle(
            shape = ShapeRole.Large,
            minWidth = 280.dp,
            maxWidth = 560.dp,
            margin = 24.dp,
            elevation = 6.dp,
            iconSize = IconSizeRole.ExtraLarge
        )

        override fun brandOverride(
            overrides: ComponentTokenOverrides
        ): DialogStyle? = if (overrides.hasOverridesFor(name)) {
            DialogStyle(
                shape = overrides.shape("dialog.shape"),
                minWidth = overrides.dimension("dialog.minWidth"),
                maxWidth = overrides.dimension("dialog.maxWidth"),
                margin = overrides.dimension("dialog.margin"),
                elevation = overrides.dimension("dialog.elevation"),
                iconSize = overrides.iconSize("dialog.iconSize")
            )
        } else {
            null
        }
    }
}

/**
 * What a [PantrixDialog] is painted with, for a call that does not take the theme's colours: a colour that is set is
 * used, and one that is left out stays the theme's.
 *
 * ```
 * PantrixDialog(…, colors = DialogColors(icon = PantrixTheme.colors.danger.color))
 * ```
 *
 * A [container] given here that is one of the theme's role colours brings the colour the theme pairs with it for the
 * title, the message and the icon, unless those are given too. A fill no role has does not: what reads on it is the
 * caller's to give.
 *
 * @property container The dialog's fill. The theme's `surface`.
 * @property title The title. The theme's `textPrimary`.
 * @property message The message under the title. The theme's `textSecondary`.
 * @property icon The icon above the title. The primary role's `color`.
 * @property scrim The dimming laid over the app behind the dialog, with its own alpha. The theme's `scrim`.
 * @property iconContainer The tile under the icon, where the style gives one. The primary role's `container`: a
 *   question of another tone gives that tone's, with its colour as [icon].
 * @property content What the dialog holds is written in, where it gives no colour of its own. On the theme's own
 *   grounds each thing in it keeps the theme's default; on a fill, the colour the theme pairs with it, and the
 *   [title]'s where no role has that fill.
 */
@Immutable
public data class DialogColors(
    public val container: Color = Color.Unspecified,
    public val title: Color = Color.Unspecified,
    public val message: Color = Color.Unspecified,
    public val icon: Color = Color.Unspecified,
    public val scrim: Color = Color.Unspecified,
    public val iconContainer: Color = Color.Unspecified,
    public val content: Color = Color.Unspecified
)

/** These colours with the theme's where one is not set: what a dialog is drawn in. */
@Composable
@ReadOnlyComposable
internal fun DialogColors?.orTheme(): DialogColors {
    val theme = PantrixTheme.colors
    val own = this ?: DialogColors()
    // What reads on a fill the caller gave, where the theme pairs a colour with it. There is none on the theme's own
    // grounds, where a text has its own colours, and none on a fill no role has.
    val onGiven = if (own.container.isSpecified) theme.contentColorFor(own.container) else Color.Unspecified
    val title = own.title.takeOrElse { onGiven.takeOrElse { theme.textPrimary } }
    return DialogColors(
        container = own.container.takeOrElse { theme.surface },
        title = title,
        message = own.message.takeOrElse { onGiven.takeOrElse { theme.textSecondary } },
        icon = own.icon.takeOrElse { onGiven.takeOrElse { theme.primary.color } },
        scrim = own.scrim.takeOrElse { theme.scrim },
        iconContainer = own.iconContainer.takeOrElse { theme.primary.container },
        content = own.content.takeOrElse { theme.writtenIn(own.container, title) }
    )
}
