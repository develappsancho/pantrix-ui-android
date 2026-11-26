package com.pantrixui.android.components.container.tab

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.common.writtenOnAFill
import com.pantrixui.android.components.elements.divider.lineWhereItStands
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.contentOn
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity

/** How [PantrixTabs] marks the selected tab. */
public enum class TabIndicator {
    /** A line along the selected tab's bottom edge, over the hairline under the row. The default. */
    Underline,

    /** The same line along the tab's top edge, for a row that sits below what it switches. */
    Top,

    /**
     * A pill in the primary role's container behind the selected tab, inset by the style's `indicatorPadding`. A row
     * of pills draws no hairline: it is a control of its own, not a heading over the content.
     */
    Pill,

    /** No indicator: the selected tab is marked by its colour alone. */
    None
}

/**
 * [PantrixTabs]' geometry, and how it marks the selected tab.
 *
 * Fixed tabs share the row's width. Scrollable tabs are as wide as their labels, at least [minTabWidth], with
 * [edgePadding] before the first and after the last. The air follows the density: [height], [horizontalPadding],
 * [edgePadding], [iconGap] and [indicatorPadding]. The indicator's thickness, the icon's size and the least a tab is
 * wide do not. The tabs' colours are not part of the style: they come from the theme, and from [TabsColors] where a
 * row has its own.
 *
 * The preset follows Material 3's primary tabs, with the icon before the label.
 *
 * @property height The least a tab is tall: 48dp. A tab is never shorter than Android's touch target, whatever this
 *   says.
 * @property horizontalPadding Inside a tab, before its icon or label and after its label.
 * @property indicatorHeight How thick a [TabIndicator.Underline] or a [TabIndicator.Top] line is.
 * @property minTabWidth The least a scrollable tab is wide.
 * @property edgePadding Before the first scrollable tab and after the last.
 * @property iconSize The size of a tab's icon.
 * @property iconGap Between a tab's icon and its label, and between its label and its badge.
 * @property indicator What marks the selected tab.
 * @property indicatorPadding Between a [TabIndicator.Pill] and the edges of the tab it marks.
 * @property dividerWidth How thick the hairline under the row is: 1dp, and nought for none, as for tabs that stand in
 *   a bar whose own edge is under them.
 */
@Immutable
public class TabsStyle(
    public val height: Dp = Dp.Unspecified,
    public val horizontalPadding: Dp = Dp.Unspecified,
    public val indicatorHeight: Dp = Dp.Unspecified,
    public val minTabWidth: Dp = Dp.Unspecified,
    public val edgePadding: Dp = Dp.Unspecified,
    public val iconSize: Dp = Dp.Unspecified,
    public val iconGap: Dp = Dp.Unspecified,
    public val indicator: TabIndicator? = null,
    public val indicatorPadding: Dp = Dp.Unspecified,
    public val dividerWidth: Dp = Dp.Unspecified
) : PantrixStyle<TabsStyle> {
    override fun merge(other: TabsStyle?): TabsStyle = if (other == null) {
        this
    } else {
        TabsStyle(
            height = other.height.takeOrElse { height },
            horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding },
            indicatorHeight = other.indicatorHeight.takeOrElse { indicatorHeight },
            minTabWidth = other.minTabWidth.takeOrElse { minTabWidth },
            edgePadding = other.edgePadding.takeOrElse { edgePadding },
            iconSize = other.iconSize.takeOrElse { iconSize },
            iconGap = other.iconGap.takeOrElse { iconGap },
            indicator = other.indicator ?: indicator,
            indicatorPadding = other.indicatorPadding.takeOrElse { indicatorPadding },
            dividerWidth = other.dividerWidth.takeOrElse { dividerWidth }
        )
    }

    override fun scaled(scale: Float): TabsStyle = if (scale == 1f) {
        this
    } else {
        TabsStyle(
            height = height.scaledForDensity(scale),
            horizontalPadding = horizontalPadding.scaledForDensity(scale),
            indicatorHeight = indicatorHeight,
            minTabWidth = minTabWidth,
            edgePadding = edgePadding.scaledForDensity(scale),
            iconSize = iconSize,
            iconGap = iconGap.scaledForDensity(scale),
            indicator = indicator,
            indicatorPadding = indicatorPadding.scaledForDensity(scale),
            dividerWidth = dividerWidth
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is TabsStyle &&
            height == other.height && horizontalPadding == other.horizontalPadding &&
            indicatorHeight == other.indicatorHeight && minTabWidth == other.minTabWidth &&
            edgePadding == other.edgePadding && iconSize == other.iconSize && iconGap == other.iconGap &&
            indicator == other.indicator && indicatorPadding == other.indicatorPadding &&
            dividerWidth == other.dividerWidth
    }

    override fun hashCode(): Int = arrayOf(
        height,
        horizontalPadding,
        indicatorHeight,
        minTabWidth,
        edgePadding,
        iconSize,
        iconGap,
        indicator,
        indicatorPadding,
        dividerWidth
    ).contentHashCode()

    override fun toString(): String = "TabsStyle(height=$height, horizontalPadding=$horizontalPadding, " +
        "indicatorHeight=$indicatorHeight, minTabWidth=$minTabWidth, edgePadding=$edgePadding, " +
        "iconSize=$iconSize, iconGap=$iconGap, indicator=$indicator, indicatorPadding=$indicatorPadding, " +
        "dividerWidth=$dividerWidth)"

    /** The tabs' style key: `PantrixTheme.style(TabsStyle)`. */
    public companion object : PantrixStyleKey<TabsStyle>("tabs") {
        override val preset: TabsStyle = TabsStyle(
            height = 48.dp,
            horizontalPadding = 16.dp,
            indicatorHeight = 3.dp,
            minTabWidth = 90.dp,
            edgePadding = 52.dp,
            iconSize = 24.dp,
            iconGap = 8.dp,
            indicator = TabIndicator.Underline,
            indicatorPadding = 4.dp,
            dividerWidth = 1.dp
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): TabsStyle? {
            return if (overrides.hasOverridesFor(name)) {
                TabsStyle(
                    height = overrides.dimension("tabs.height"),
                    horizontalPadding = overrides.dimension("tabs.horizontalPadding"),
                    indicatorHeight = overrides.dimension("tabs.indicatorHeight"),
                    minTabWidth = overrides.dimension("tabs.minTabWidth"),
                    edgePadding = overrides.dimension("tabs.edgePadding"),
                    iconSize = overrides.dimension("tabs.iconSize"),
                    iconGap = overrides.dimension("tabs.iconGap"),
                    indicatorPadding = overrides.dimension("tabs.indicatorPadding"),
                    dividerWidth = overrides.dimension("tabs.dividerWidth")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What [PantrixTabs] is painted with, for a row that does not take the theme's: a colour that is set is used, and one
 * that is left out stays the theme's role.
 *
 * ```
 * PantrixTabs(
 *     tabs = views,
 *     selectedIndex = view,
 *     onSelect = { view = it },
 *     colors = TabsColors(selectedContent = brand, indicator = brand)
 * )
 * ```
 *
 * They are the colours of tabs that can be selected. A disabled tab is drawn in the theme's disabled text colour
 * whatever is given here.
 *
 * @property selectedContent The label and the icon of the selected tab. The theme's `primary`, and on a pill the
 *   primary role's `onContainer`, the colour paired with the pill's fill. A pill given an [indicator] that is one of
 *   the theme's own colours brings the colour the theme pairs with it; for one no role has, give this with it.
 * @property unselectedContent The label and the icon of the other tabs. The theme's `textSecondary`.
 * @property indicator What marks the selected tab: the line under or over it, or the pill behind it. The theme's
 *   `primary`, and for a pill the primary role's `container`.
 * @property divider The hairline under the row, which a row of pills does not draw. The theme's `divider` on the
 *   theme's own grounds. A row of tabs has no fill of its own: on a fill, where that line would not read, a share of
 *   what is written there.
 */
@Immutable
public data class TabsColors(
    public val selectedContent: Color = Color.Unspecified,
    public val unselectedContent: Color = Color.Unspecified,
    public val indicator: Color = Color.Unspecified,
    public val divider: Color = Color.Unspecified
)

/**
 * These colours with the theme's roles where one is not set: what a row of tabs is drawn in. With a [pill] for its
 * mark, the selected label sits on the primary role's container and takes the colour paired with it.
 *
 * On a fill that says what is written on it, a top bar of the brand's colour, the selected tab and its line are
 * written as it is and the others in a share of it, as a navigation bar's are: the theme's `primary` would hardly be
 * told from the fill.
 */
@Composable
@ReadOnlyComposable
internal fun TabsColors?.orTheme(pill: Boolean): TabsColors {
    val theme = PantrixTheme.colors
    val primary = theme.primary
    val own = this ?: TabsColors()
    val written = writtenOnAFill()
    return TabsColors(
        selectedContent = own.selectedContent.takeOrElse {
            if (pill) {
                theme.contentOn(own.indicator, usual = primary.container, otherwise = primary.onContainer)
            } else {
                written ?: primary.color
            }
        },
        unselectedContent = own.unselectedContent.takeOrElse {
            written?.let { it.copy(alpha = it.alpha * QUIET_ON_A_FILL) } ?: theme.textSecondary
        },
        indicator = own.indicator.takeOrElse { if (pill) primary.container else written ?: primary.color },
        // The tabs stand on what is behind them, and their line is drawn as a divider's is there.
        divider = own.divider.takeOrElse { lineWhereItStands() }
    )
}

/** How much of what is written on a fill the tabs that are not selected keep, as a navigation bar's destinations do. */
private const val QUIET_ON_A_FILL = 0.6f
