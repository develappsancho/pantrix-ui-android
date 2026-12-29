package com.pantrixui.android.components.navigation.navigationrail

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.navigation.common.NavigationIndicator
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
 * [PantrixNavigationRail]'s geometry, and how it marks the destination the app is at.
 *
 * The rail's destinations are a navigation bar's: the rail is 80dp wide beside a hairline, with a pill of 56dp by 28dp
 * behind the current destination's icon, an icon of the icon size scale's `lg` and 4dp over the label. The destinations
 * stand one under another from the top, 56dp tall each and 4dp apart, under a header 8dp over them.
 *
 * The pill's room takes the press and the focus ring, where a pill is drawn and where none is. With
 * [indicatorHoldsLabel] it is the room of the icon and the label together. The width, the heights and the gaps follow
 * the density; the pill and the icon do not.
 *
 * @property width How wide the rail is, beside the insets it keeps clear.
 * @property indicatorWidth How wide the pill behind the current destination's icon is, and the room a press is
 *   drawn in.
 * @property indicatorHeight How tall that pill is.
 * @property iconSize A destination's icon.
 * @property labelGap Between the pill's room and the label under it.
 * @property itemMinHeight The least a destination is tall. It is never lower than Android's touch target, and
 *   grows with a larger type.
 * @property itemSpacing Between one destination and the next.
 * @property headerGap Between the header and the first destination.
 * @property verticalPadding Over the header, or the first destination, and under the last.
 * @property indicator What marks the current destination.
 * @property divider Whether a hairline runs along the rail's end edge, inside its width.
 * @property indicatorShape The pill's shape, and that of the press and the focus ring drawn in its room: fully round
 *   unless given.
 * @property indicatorHoldsLabel Whether the pill goes round the icon and the label under it, and not behind the icon
 *   alone. It is then [indicatorWidth] and [indicatorHeight] large at the least, and the label is written in the
 *   icon's colour, the one that reads on the pill.
 */
@Immutable
public class NavigationRailStyle(
    public val width: Dp = Dp.Unspecified,
    public val indicatorWidth: Dp = Dp.Unspecified,
    public val indicatorHeight: Dp = Dp.Unspecified,
    public val iconSize: IconSizeSpec = IconSizeSpec.Unspecified,
    public val labelGap: Dp = Dp.Unspecified,
    public val itemMinHeight: Dp = Dp.Unspecified,
    public val itemSpacing: Dp = Dp.Unspecified,
    public val headerGap: Dp = Dp.Unspecified,
    public val verticalPadding: Dp = Dp.Unspecified,
    public val indicator: NavigationIndicator? = null,
    public val divider: Boolean? = null,
    public val indicatorShape: ShapeSpec = ShapeSpec.Unspecified,
    public val indicatorHoldsLabel: Boolean? = null
) : PantrixStyle<NavigationRailStyle> {
    override fun merge(other: NavigationRailStyle?): NavigationRailStyle = if (other == null) {
        this
    } else {
        NavigationRailStyle(
            width = other.width.takeOrElse { width },
            indicatorWidth = other.indicatorWidth.takeOrElse { indicatorWidth },
            indicatorHeight = other.indicatorHeight.takeOrElse { indicatorHeight },
            iconSize = other.iconSize.takeOrElse { iconSize },
            labelGap = other.labelGap.takeOrElse { labelGap },
            itemMinHeight = other.itemMinHeight.takeOrElse { itemMinHeight },
            itemSpacing = other.itemSpacing.takeOrElse { itemSpacing },
            headerGap = other.headerGap.takeOrElse { headerGap },
            verticalPadding = other.verticalPadding.takeOrElse { verticalPadding },
            indicator = other.indicator ?: indicator,
            divider = other.divider ?: divider,
            indicatorShape = other.indicatorShape.takeOrElse { indicatorShape },
            indicatorHoldsLabel = other.indicatorHoldsLabel ?: indicatorHoldsLabel
        )
    }

    override fun scaled(scale: Float): NavigationRailStyle = if (scale == 1f) {
        this
    } else {
        NavigationRailStyle(
            width = width.scaledForDensity(scale),
            indicatorWidth = indicatorWidth,
            indicatorHeight = indicatorHeight,
            iconSize = iconSize,
            labelGap = labelGap.scaledForDensity(scale),
            itemMinHeight = itemMinHeight.scaledForDensity(scale),
            itemSpacing = itemSpacing.scaledForDensity(scale),
            headerGap = headerGap.scaledForDensity(scale),
            verticalPadding = verticalPadding.scaledForDensity(scale),
            indicator = indicator,
            divider = divider,
            indicatorShape = indicatorShape,
            indicatorHoldsLabel = indicatorHoldsLabel
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is NavigationRailStyle && fields().contentEquals(other.fields())
    }

    override fun hashCode(): Int = fields().contentHashCode()

    private fun fields(): Array<Any?> = arrayOf(
        width,
        indicatorWidth,
        indicatorHeight,
        iconSize,
        labelGap,
        itemMinHeight,
        itemSpacing,
        headerGap,
        verticalPadding,
        indicator,
        divider,
        indicatorShape,
        indicatorHoldsLabel
    )

    override fun toString(): String = "NavigationRailStyle(width=$width, indicatorWidth=$indicatorWidth, " +
        "indicatorHeight=$indicatorHeight, iconSize=$iconSize, labelGap=$labelGap, itemMinHeight=$itemMinHeight, " +
        "itemSpacing=$itemSpacing, headerGap=$headerGap, verticalPadding=$verticalPadding, " +
        "indicator=$indicator, divider=$divider, indicatorShape=$indicatorShape, " +
        "indicatorHoldsLabel=$indicatorHoldsLabel)"

    /** The navigation rail's style key: `PantrixTheme.style(NavigationRailStyle)`. */
    public companion object : PantrixStyleKey<NavigationRailStyle>("navigationRail") {
        override val preset: NavigationRailStyle = NavigationRailStyle(
            width = 80.dp,
            indicatorWidth = 56.dp,
            indicatorHeight = 28.dp,
            iconSize = IconSizeRole.Large,
            labelGap = 4.dp,
            itemMinHeight = 56.dp,
            itemSpacing = 4.dp,
            headerGap = 8.dp,
            verticalPadding = 8.dp,
            indicator = NavigationIndicator.Pill,
            divider = true,
            indicatorShape = ShapeRole.Full,
            indicatorHoldsLabel = false
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): NavigationRailStyle? {
            return if (overrides.hasOverridesFor(name)) {
                NavigationRailStyle(
                    width = overrides.dimension("navigationRail.width"),
                    indicatorWidth = overrides.dimension("navigationRail.indicatorWidth"),
                    indicatorHeight = overrides.dimension("navigationRail.indicatorHeight"),
                    iconSize = overrides.iconSize("navigationRail.iconSize"),
                    labelGap = overrides.dimension("navigationRail.labelGap"),
                    itemMinHeight = overrides.dimension("navigationRail.itemMinHeight"),
                    itemSpacing = overrides.dimension("navigationRail.itemSpacing"),
                    headerGap = overrides.dimension("navigationRail.headerGap"),
                    verticalPadding = overrides.dimension("navigationRail.verticalPadding"),
                    divider = overrides.flag("navigationRail.divider"),
                    indicatorShape = overrides.shape("navigationRail.indicatorShape"),
                    indicatorHoldsLabel = overrides.flag("navigationRail.indicatorHoldsLabel")
                )
            } else {
                null
            }
        }
    }
}
