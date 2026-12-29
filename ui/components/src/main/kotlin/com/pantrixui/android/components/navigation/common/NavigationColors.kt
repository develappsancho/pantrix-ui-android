package com.pantrixui.android.components.navigation.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import com.pantrixui.android.components.common.disabledOnAFill
import com.pantrixui.android.components.elements.divider.asLineOnAFill
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.contentOn
import com.pantrixui.android.foundation.token.opacity.PantrixOpacity

/** What marks the destination the app is at, in a navigation bar or a navigation rail. */
public enum class NavigationIndicator {
    /** A pill behind the destination's icon, in the primary role's container: Android's own bar and rail. */
    Pill,

    /**
     * No shape: the destination's icon and its label are in the brand's colour alone. A style that asks for it gets
     * it; Android's own bar and rail mark the destination with a pill.
     */
    None,

    /**
     * No shape behind the icon, as with [None], and a short line under the current destination's label in the same
     * colour, as a design that marks its tabs with a bar under them does: a bar's alone, which a rail draws as [None].
     */
    Underline
}

/**
 * What a navigation bar or a navigation rail is painted with, where it does not take the theme's colours: a colour
 * that is set is used, and one that is left out stays the theme's. The two take the same colours, so a screen that
 * shows one or the other by the window's width paints both with one set.
 *
 * ```
 * // The current destination in the success role, the rest as the theme has it.
 * val colors = NavigationColors(selectedContainer = PantrixTheme.colors.success.container)
 * PantrixNavigationBar(…, colors = colors)
 * ```
 *
 * A [container] given here that is one of the theme's role colours brings the colour the theme pairs with it for the
 * destinations, unless [content] is given too, and a [selectedContainer] brings its pair for the icon on it, unless
 * [selectedContent] is given. A fill no role has does not: what reads on it is the caller's to give.
 *
 * The current destination is marked with a pill, or by colour alone where the style says so, and each has its own
 * colours here: [selectedContainer] and [selectedContent] are the pill and what is on it, and [selectedTint] the
 * colour where there is no pill. Giving the one changes nothing where the other is drawn.
 *
 * @property container The fill, which runs behind the insets that are kept clear. The theme's `surface`.
 * @property content What is written on the fill: the label of the destination the app is at, under its pill, and the
 *   icons and labels of the others. On the theme's own fill the first is the theme's `textPrimary` and the others
 *   its `textSecondary`. On a fill of the caller's, and where this is given, all of them are this colour, and where
 *   no pill marks the current destination, the others are a share of it.
 * @property selectedContainer The pill behind the current destination's icon, where the style draws one. The primary
 *   role's `container`.
 * @property selectedContent The current destination's icon on its pill: the colour that reads on [selectedContainer].
 *   The primary role's `onContainer`.
 * @property selectedTint The current destination's icon and its label where the style draws no pill, and colour
 *   alone marks it: a colour that reads on [container]. The primary role's `color` on the theme's own fill where no
 *   [content] is given, and [content] where it is given or on a fill of the caller's, where nothing says that the
 *   brand's colour reads.
 * @property divider The hairline along a bar's top edge or a rail's end edge, where the style draws one. The theme's
 *   `divider` on the theme's own grounds. On a fill, where that line would not read, a share of [content]: the edge
 *   a subtle button has.
 */
@Immutable
public data class NavigationColors(
    public val container: Color = Color.Unspecified,
    public val content: Color = Color.Unspecified,
    public val selectedContainer: Color = Color.Unspecified,
    public val selectedContent: Color = Color.Unspecified,
    public val selectedTint: Color = Color.Unspecified,
    public val divider: Color = Color.Unspecified
)

/** What one destination is drawn in: the fill behind its icon, or transparent for none, its icon and its label. */
@Immutable
internal data class DestinationPaint(
    val pill: Color,
    val icon: Color,
    val label: Color
)

/**
 * What a bar or a rail and its destinations are drawn in: the caller's colours, the theme's where one is not set,
 * and what follows from them.
 *
 * @property quiet A destination the app is not at.
 * @property pill The fill behind the current destination's icon, transparent where the style draws none.
 * @property disabled A destination that cannot be pressed.
 * @property slots What a rail's header is given for what it holds: none on the theme's own grounds, where a text and
 *   an icon have their own colours, and what is written on the fill elsewhere and where the caller gave a colour.
 * @property disabledPill The pill of a current destination that cannot be pressed, and [disabledOnPill] the icon on
 *   it: the theme's disabled pair, whatever the caller's colours are.
 * @property ring The focus ring around a destination's icon: the theme's on the theme's grounds, and on a fill what
 *   is written there.
 * @property holdsLabel Whether the pill goes round the label too, which is then written in the colour of the icon.
 */
@Immutable
internal data class NavigationPaint(
    val container: Color,
    val quiet: Color,
    val pill: Color,
    val selectedIcon: Color,
    val selectedLabel: Color,
    val disabled: Color,
    val divider: Color,
    val slots: Color,
    val disabledPill: Color,
    val disabledOnPill: Color,
    val ring: Color,
    val holdsLabel: Boolean = false
) {
    /**
     * A destination's colours. [current] is where the app is, and [enabled] whether the destination can be pressed:
     * one that cannot keeps the shape of what it is in the theme's disabled colours, so that a current destination
     * that cannot be pressed still says where the app is.
     */
    fun destination(
        current: Boolean,
        enabled: Boolean
    ): DestinationPaint = when {
        current && enabled -> DestinationPaint(pill, selectedIcon, selectedLabel)

        current && pill != Color.Transparent ->
            DestinationPaint(disabledPill, disabledOnPill, if (holdsLabel) disabledOnPill else disabled)

        enabled -> DestinationPaint(Color.Transparent, quiet, quiet)

        else -> DestinationPaint(Color.Transparent, disabled, disabled)
    }
}

/**
 * These colours with the theme's where one is not set: what a bar or a rail is drawn in. [pill] says whether the
 * style marks the current destination with a pill, or by colour alone, and [holdsLabel] whether that pill has the
 * label in it as well as the icon.
 */
@Composable
@ReadOnlyComposable
internal fun NavigationColors?.orTheme(
    pill: Boolean,
    holdsLabel: Boolean = false
): NavigationPaint {
    val theme = PantrixTheme.colors
    val primary = theme.primary
    val own = this ?: NavigationColors()
    // On a fill the caller gave, what the theme pairs with it; a text's own colour on the theme's grounds, and on a
    // fill no role has.
    val content = own.content.takeOrElse {
        theme.contentOn(own.container, usual = theme.surface, otherwise = theme.textPrimary)
    }
    // The theme writes a second and a disabled text, and draws its line, for its own grounds alone. On another fill,
    // and where the caller chose a colour, the destinations are told by the one.
    val onAGround = !own.container.isSpecified || own.container == theme.surface || own.container == theme.background
    val themes = onAGround && !own.content.isSpecified
    val onPill = own.selectedContent.takeOrElse {
        theme.contentOn(own.selectedContainer, usual = primary.container, otherwise = primary.onContainer)
    }
    // Colour alone marks the current destination where there is no pill: the brand's own on the theme's grounds,
    // where it reads, and what is written on the fill elsewhere.
    val tint = own.selectedTint.takeOrElse { if (themes) primary.color else content }
    return NavigationPaint(
        container = own.container.takeOrElse { theme.surface },
        quiet = if (themes) theme.textSecondary else content.asTheOthers(pill),
        pill = if (pill) own.selectedContainer.takeOrElse { primary.container } else Color.Transparent,
        selectedIcon = if (pill) onPill else tint,
        selectedLabel = if (pill) labelWithAPill(holdsLabel, onPill, content) else tint,
        disabled = if (onAGround) theme.textDisabled else content.disabledOnAFill(),
        divider = own.divider.takeOrElse { if (onAGround) theme.divider else content.asLineOnAFill() },
        slots = if (themes) Color.Unspecified else content,
        disabledPill = theme.disabledContainer,
        disabledOnPill = theme.disabledContent,
        // The ring goes around the pill's room, on the bar's own fill: the theme's on the theme's grounds, and on a
        // fill what is written there.
        ring = if (onAGround) theme.focusRing else content,
        holdsLabel = holdsLabel
    )
}

/** What the current destination's label is written in where there is a pill: [onPill] in it, and [content] under it. */
private fun labelWithAPill(
    holdsLabel: Boolean,
    onPill: Color,
    content: Color
): Color = if (holdsLabel) onPill else content

/**
 * What the destinations the app is not at are drawn in, where this is what is written on the fill and the theme
 * names no second text for it. A [pill] says where the app is, and the others can be written as it is. Without one
 * colour alone says it, and the others are a share of it.
 */
private fun Color.asTheOthers(pill: Boolean): Color =
    if (pill) this else copy(alpha = alpha * PantrixOpacity.QuietOnFill)
