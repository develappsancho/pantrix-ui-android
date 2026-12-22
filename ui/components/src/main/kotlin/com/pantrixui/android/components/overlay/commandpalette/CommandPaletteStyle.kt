package com.pantrixui.android.components.overlay.commandpalette

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.elements.divider.asLineOnAFill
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

/**
 * [PantrixCommandPalette]'s geometry: the panel, where it stands, and the rows of its list.
 *
 * Android has no command palette of its own. The panel is a dialog's, its corners and its shadow as Android's dialog
 * has them, and the rows are Android's list rows, 48dp high. A row is never lower than Android's touch target.
 *
 * The panel stands at the top of the window, [topSpace] below the margin, where a field that is typed in stays while
 * the list under it grows and shrinks.
 *
 * The room, the rows' height and the gaps follow the density. The panel's size, its corners, its shadow and the icons
 * do not.
 *
 * @property shape The panel's corners: a step of the brand's shape scale, or a fixed shape.
 * @property maxWidth The widest the panel grows in a wide window.
 * @property maxHeight The tallest the panel grows in a tall window. A narrower window, and the keyboard, make it less.
 * @property elevation The panel's shadow.
 * @property margin The least room between the panel and the window's safe area.
 * @property topSpace The room above the panel, past [margin].
 * @property itemHeight The least height of a command's row. A larger type makes it taller.
 * @property itemHorizontalPadding The room between a row's sides and what it holds, and a heading's.
 * @property iconSize The width and height of a command's icon.
 * @property iconGap Between a command's icon, its label and its shortcut.
 */
@Immutable
public class CommandPaletteStyle(
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val maxWidth: Dp = Dp.Unspecified,
    public val maxHeight: Dp = Dp.Unspecified,
    public val elevation: Dp = Dp.Unspecified,
    public val margin: Dp = Dp.Unspecified,
    public val topSpace: Dp = Dp.Unspecified,
    public val itemHeight: Dp = Dp.Unspecified,
    public val itemHorizontalPadding: Dp = Dp.Unspecified,
    public val iconSize: IconSizeSpec = IconSizeSpec.Unspecified,
    public val iconGap: Dp = Dp.Unspecified
) : PantrixStyle<CommandPaletteStyle> {
    override fun merge(other: CommandPaletteStyle?): CommandPaletteStyle = if (other == null) {
        this
    } else {
        CommandPaletteStyle(
            shape = other.shape.takeOrElse { shape },
            maxWidth = other.maxWidth.takeOrElse { maxWidth },
            maxHeight = other.maxHeight.takeOrElse { maxHeight },
            elevation = other.elevation.takeOrElse { elevation },
            margin = other.margin.takeOrElse { margin },
            topSpace = other.topSpace.takeOrElse { topSpace },
            itemHeight = other.itemHeight.takeOrElse { itemHeight },
            itemHorizontalPadding = other.itemHorizontalPadding.takeOrElse { itemHorizontalPadding },
            iconSize = other.iconSize.takeOrElse { iconSize },
            iconGap = other.iconGap.takeOrElse { iconGap }
        )
    }

    override fun scaled(scale: Float): CommandPaletteStyle = if (scale == 1f) {
        this
    } else {
        CommandPaletteStyle(
            shape = shape,
            maxWidth = maxWidth,
            maxHeight = maxHeight,
            elevation = elevation,
            margin = margin.scaledForDensity(scale),
            topSpace = topSpace.scaledForDensity(scale),
            itemHeight = itemHeight.scaledForDensity(scale),
            itemHorizontalPadding = itemHorizontalPadding.scaledForDensity(scale),
            iconSize = iconSize,
            iconGap = iconGap.scaledForDensity(scale)
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is CommandPaletteStyle &&
            shape == other.shape && maxWidth == other.maxWidth && maxHeight == other.maxHeight &&
            elevation == other.elevation && margin == other.margin && topSpace == other.topSpace &&
            itemHeight == other.itemHeight && itemHorizontalPadding == other.itemHorizontalPadding &&
            iconSize == other.iconSize && iconGap == other.iconGap
    }

    override fun hashCode(): Int = arrayOf(
        shape,
        maxWidth,
        maxHeight,
        elevation,
        margin,
        topSpace,
        itemHeight,
        itemHorizontalPadding,
        iconSize,
        iconGap
    ).contentHashCode()

    override fun toString(): String = "CommandPaletteStyle(shape=$shape, maxWidth=$maxWidth, maxHeight=$maxHeight, " +
        "elevation=$elevation, margin=$margin, topSpace=$topSpace, itemHeight=$itemHeight, " +
        "itemHorizontalPadding=$itemHorizontalPadding, iconSize=$iconSize, iconGap=$iconGap)"

    /** The command palette's style key: `PantrixTheme.style(CommandPaletteStyle)`. */
    public companion object : PantrixStyleKey<CommandPaletteStyle>("commandPalette") {
        // Android's dialog for the panel and its list rows for the commands: large corners at level 3, rows of 48dp
        // with 16dp at their sides and a 24dp icon 12dp from the label.
        override val preset: CommandPaletteStyle = CommandPaletteStyle(
            shape = ShapeRole.Large,
            maxWidth = 560.dp,
            maxHeight = 420.dp,
            elevation = 6.dp,
            margin = 24.dp,
            topSpace = 0.dp,
            itemHeight = 48.dp,
            itemHorizontalPadding = 16.dp,
            iconSize = IconSizeRole.ExtraLarge,
            iconGap = 12.dp
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): CommandPaletteStyle? {
            return if (overrides.hasOverridesFor(name)) {
                CommandPaletteStyle(
                    shape = overrides.shape("commandPalette.shape"),
                    maxWidth = overrides.dimension("commandPalette.maxWidth"),
                    maxHeight = overrides.dimension("commandPalette.maxHeight"),
                    elevation = overrides.dimension("commandPalette.elevation"),
                    margin = overrides.dimension("commandPalette.margin"),
                    topSpace = overrides.dimension("commandPalette.topSpace"),
                    itemHeight = overrides.dimension("commandPalette.itemHeight"),
                    itemHorizontalPadding = overrides.dimension("commandPalette.itemHorizontalPadding"),
                    iconSize = overrides.iconSize("commandPalette.iconSize"),
                    iconGap = overrides.dimension("commandPalette.iconGap")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What a [PantrixCommandPalette] is painted with, in place of the theme's colours: a colour that is set is used, and
 * one that is left out stays the theme's.
 *
 * A [container] given here that is one of the theme's role colours brings the colour the theme pairs with it for
 * what is written on the panel, unless [content] is given too, and a [highlightedContainer] brings its pair for the
 * highlighted row, unless [highlightedContent] is given. A fill no role has does not: what reads on it is the
 * caller's to give.
 *
 * @property container The panel's fill. The theme's `surface`.
 * @property content A command's label and its icon, and what is typed. The theme's `textPrimary`, or the colour a
 *   role's fill given as [container] gives what stands on it.
 * @property highlightedContainer The fill behind the command Enter runs. The primary role's `container`.
 * @property highlightedContent That command's label, icon and shortcut: the colour that reads on
 *   [highlightedContainer]. The primary role's `onContainer`.
 * @property heading A group's heading, a shortcut and what stands in the list's place when nothing matches. The
 *   theme's `textSecondary` on the theme's own grounds, and [content] on another fill.
 * @property scrim The dimming laid over the app behind the palette, with its own alpha. The theme's `scrim`.
 */
@Immutable
public data class CommandPaletteColors(
    public val container: Color = Color.Unspecified,
    public val content: Color = Color.Unspecified,
    public val highlightedContainer: Color = Color.Unspecified,
    public val highlightedContent: Color = Color.Unspecified,
    public val heading: Color = Color.Unspecified,
    public val scrim: Color = Color.Unspecified
)

/**
 * What a palette is drawn in: the caller's colours, the theme's where one is not set, and what follows from them.
 *
 * @property disabled A command that cannot be run now.
 * @property line The line between the field and the list, and a keycap's edge.
 */
@Immutable
internal data class CommandPalettePaint(
    val container: Color,
    val content: Color,
    val highlightedContainer: Color,
    val highlightedContent: Color,
    val heading: Color,
    val scrim: Color,
    val disabled: Color,
    val line: Color
)

/** These colours with the theme's where one is not set. */
@Composable
@ReadOnlyComposable
internal fun CommandPaletteColors?.orTheme(): CommandPalettePaint {
    val theme = PantrixTheme.colors
    val own = this ?: CommandPaletteColors()
    val primary = theme.primary
    val container = own.container.takeOrElse { theme.surface }
    val content = own.content.takeOrElse {
        theme.contentOn(own.container, usual = theme.surface, otherwise = theme.textPrimary)
    }
    // The theme writes its quieter texts and draws its lines for its own grounds. On another fill they are told by
    // what is written there.
    val onAGround = container == theme.surface || container == theme.background
    return CommandPalettePaint(
        container = container,
        content = content,
        highlightedContainer = own.highlightedContainer.takeOrElse { primary.container },
        highlightedContent = own.highlightedContent.takeOrElse {
            theme.contentOn(own.highlightedContainer, usual = primary.container, otherwise = primary.onContainer)
        },
        heading = own.heading.takeOrElse { if (onAGround) theme.textSecondary else content },
        scrim = own.scrim.takeOrElse { theme.scrim },
        disabled = if (onAGround) theme.textDisabled else content.copy(alpha = content.alpha * DISABLED_ON_A_FILL),
        line = if (onAGround) theme.divider else content.asLineOnAFill()
    )
}

/** How much of the content's colour a command that cannot be run keeps on a fill, as a tree's row does. */
private const val DISABLED_ON_A_FILL = 0.38f
