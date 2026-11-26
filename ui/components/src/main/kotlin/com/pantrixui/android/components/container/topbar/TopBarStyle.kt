package com.pantrixui.android.components.container.topbar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.elements.divider.asLineOnAFill
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.contentOn
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity

/** Where a [PantrixTopBar] puts its title. */
public enum class TopBarTitleAlignment {
    /** At the start, after the navigation icon: Android's top bars. */
    Start,

    /** In the middle of the bar, whatever stands beside it, while it fits there. */
    Center
}

/** The icon a [PantrixBackButton] draws. */
public enum class BackButtonIcon {
    /** An arrow: Android's back button. */
    Arrow,

    /** A chevron, for a brand whose bars go back by one. */
    Chevron
}

/**
 * [PantrixTopBar]'s geometry, and the icon [PantrixBackButton] draws.
 *
 * [titleInset] keeps the title clear of an edge that has nothing beside it; next to a navigation icon or the actions
 * the title is [titleGap] away from them. The bar is taller than [height] only where what it holds needs it. The
 * heights and the room in the bar follow the density; where the title stands and which icon goes back do not. A top
 * bar's colours are not part of its style: they are the theme's, and [TopBarColors] where a bar has its own.
 *
 * @property height How tall the bar is, under the insets it keeps clear: 54dp.
 * @property expandedHeight How tall a bar with a collapsing title is before it collapses: [height], and under it the
 *   band that holds the title in a large type. 106dp: a band of 52dp. A band is taller only where its lines need it,
 *   and a style that sets this no higher than [height] has no band: its bar is of one height, with a state or
 *   without.
 * @property horizontalPadding The room between the bar's edges and the navigation icon and the actions: 8dp.
 * @property titleInset How far the title stands from the bar's start edge where there is no navigation icon, and from
 *   its end edge where there are no actions: 16dp. The title is never nearer an edge than [horizontalPadding].
 * @property titleGap The room between the navigation icon and the title, and between the title and the actions: 8dp.
 * @property titleAlignment Where the title stands: at the start.
 * @property backIcon What a [PantrixBackButton] draws: an arrow.
 */
@Immutable
public class TopBarStyle(
    public val height: Dp = Dp.Unspecified,
    public val expandedHeight: Dp = Dp.Unspecified,
    public val horizontalPadding: Dp = Dp.Unspecified,
    public val titleInset: Dp = Dp.Unspecified,
    public val titleGap: Dp = Dp.Unspecified,
    public val titleAlignment: TopBarTitleAlignment? = null,
    public val backIcon: BackButtonIcon? = null
) : PantrixStyle<TopBarStyle> {
    override fun merge(other: TopBarStyle?): TopBarStyle {
        return if (other == null) {
            this
        } else {
            TopBarStyle(
                height = other.height.takeOrElse { height },
                expandedHeight = other.expandedHeight.takeOrElse { expandedHeight },
                horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding },
                titleInset = other.titleInset.takeOrElse { titleInset },
                titleGap = other.titleGap.takeOrElse { titleGap },
                titleAlignment = other.titleAlignment ?: titleAlignment,
                backIcon = other.backIcon ?: backIcon
            )
        }
    }

    /** The heights and the room in the bar are air, and follow the density. The rest stays as it is. */
    override fun scaled(scale: Float): TopBarStyle = if (scale == 1f) {
        this
    } else {
        TopBarStyle(
            height = height.scaledForDensity(scale),
            expandedHeight = expandedHeight.scaledForDensity(scale),
            horizontalPadding = horizontalPadding.scaledForDensity(scale),
            titleInset = titleInset.scaledForDensity(scale),
            titleGap = titleGap.scaledForDensity(scale),
            titleAlignment = titleAlignment,
            backIcon = backIcon
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is TopBarStyle &&
            height == other.height && expandedHeight == other.expandedHeight &&
            horizontalPadding == other.horizontalPadding && titleInset == other.titleInset &&
            titleGap == other.titleGap && titleAlignment == other.titleAlignment && backIcon == other.backIcon
    }

    override fun hashCode(): Int = arrayOf(
        height,
        expandedHeight,
        horizontalPadding,
        titleInset,
        titleGap,
        titleAlignment,
        backIcon
    ).contentHashCode()

    override fun toString(): String = "TopBarStyle(height=$height, expandedHeight=$expandedHeight, " +
        "horizontalPadding=$horizontalPadding, titleInset=$titleInset, titleGap=$titleGap, " +
        "titleAlignment=$titleAlignment, backIcon=$backIcon)"

    /** The top bar's style key: `PantrixTheme.style(TopBarStyle)`. */
    public companion object : PantrixStyleKey<TopBarStyle>("topBar") {
        override val preset: TopBarStyle = TopBarStyle(
            height = 54.dp,
            expandedHeight = 106.dp,
            horizontalPadding = 8.dp,
            titleInset = 16.dp,
            titleGap = 8.dp,
            titleAlignment = TopBarTitleAlignment.Start,
            backIcon = BackButtonIcon.Arrow
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): TopBarStyle? {
            return if (overrides.hasOverridesFor(name)) {
                TopBarStyle(
                    height = overrides.dimension("topBar.height"),
                    expandedHeight = overrides.dimension("topBar.expandedHeight"),
                    horizontalPadding = overrides.dimension("topBar.horizontalPadding"),
                    titleInset = overrides.dimension("topBar.titleInset"),
                    titleGap = overrides.dimension("topBar.titleGap")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What a [PantrixTopBar] is painted with, for a bar that does not take the theme's colours: a colour that is set is
 * used, and one that is left out stays the theme's.
 *
 * ```
 * // A bar in the brand's own colour, written in what the theme pairs with it.
 * PantrixTopBar(title = title, colors = TopBarColors(container = PantrixTheme.colors.primary.color))
 * ```
 *
 * A [container] given here that is one of the theme's role colours brings the colour the theme pairs with it for
 * what the bar holds, unless [content] is given too. A fill no role has does not: what reads on it is the caller's
 * to give.
 *
 * @property container The bar's fill, which runs behind the insets the bar keeps clear. The theme's `surface`.
 * @property content The title, the subtitle, and the icons of the navigation icon and the actions that give no colour
 *   of their own. On the theme's own fill the title is the theme's `textPrimary`, the subtitle its `textSecondary`,
 *   and an icon its own default.
 * @property divider The line along the bar's bottom edge while content is scrolled under it. The theme's `divider` on
 *   the theme's own grounds. On a fill, where that line would not read, a share of [content]: the edge a subtle
 *   button has.
 */
@Immutable
public data class TopBarColors(
    public val container: Color = Color.Unspecified,
    public val content: Color = Color.Unspecified,
    public val divider: Color = Color.Unspecified
)

/**
 * What a top bar is drawn in: the caller's colours, the theme's where one is not set, and what follows from them.
 *
 * @property slots What the navigation icon and the actions are given for what they hold: none on the theme's own
 *   grounds, where a text and an icon have their own colours, and the bar's content colour on a fill or where the
 *   caller gave one.
 */
@Immutable
internal data class TopBarPaint(
    val container: Color,
    val title: Color,
    val subtitle: Color,
    val slots: Color,
    val divider: Color
)

/** These colours with the theme's where one is not set: what a top bar is drawn in. */
@Composable
@ReadOnlyComposable
internal fun TopBarColors?.orTheme(): TopBarPaint {
    val theme = PantrixTheme.colors
    val own = this ?: TopBarColors()
    // On a fill the caller gave, what the theme pairs with it; a text's own colour on the theme's grounds, and on a
    // fill no role has.
    val content = own.content.takeOrElse {
        theme.contentOn(own.container, usual = theme.surface, otherwise = theme.textPrimary)
    }
    // The theme writes a second text, and draws an icon, in colours of their own on its grounds alone. On another
    // fill, and where the caller chose a colour, all of the bar is written in the one.
    val onAGround = !own.container.isSpecified || own.container == theme.surface || own.container == theme.background
    val themes = onAGround && !own.content.isSpecified
    return TopBarPaint(
        container = own.container.takeOrElse { theme.surface },
        title = content,
        subtitle = if (themes) theme.textSecondary else content,
        slots = if (themes) Color.Unspecified else content,
        // The theme draws its line for its own grounds. On a fill the line is told by what is written there.
        divider = own.divider.takeOrElse { if (onAGround) theme.divider else content.asLineOnAFill() }
    )
}
