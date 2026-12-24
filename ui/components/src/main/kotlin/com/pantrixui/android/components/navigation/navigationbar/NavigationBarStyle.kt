package com.pantrixui.android.components.navigation.navigationbar

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.navigation.common.NavigationIndicator
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.iconsize.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity

/**
 * [PantrixNavigationBar]'s geometry, and how it marks the destination the app is at.
 *
 * The bar is 64dp tall under a hairline, with a pill of 56dp by 28dp behind the current destination's icon, an icon of
 * the icon size scale's `lg` and 4dp over the label. A pill, a gap and a line of a label leave 8dp over and under them.
 * Material 3's bar is 80dp with a larger pill; it is not the preset here, and a style of the app's can ask for it.
 *
 * The pill's room takes the press and the focus ring, where a pill is drawn and where none is. The height and the
 * gap follow the density; the pill and the icon do not.
 *
 * @property height How tall the bar is, over the insets it keeps clear. A destination is never lower than Android's
 *   touch target, and grows with a larger type.
 * @property indicatorWidth How wide the pill behind the current destination's icon is, and the room a press is
 *   drawn in.
 * @property indicatorHeight How tall that pill is.
 * @property iconSize A destination's icon.
 * @property labelGap Between the pill's room and the label under it.
 * @property indicator What marks the current destination.
 * @property divider Whether a hairline runs along the bar's top edge, inside its height.
 * @property underlineWidth How wide the line under the current destination's label is, where the [indicator] is
 *   `NavigationIndicator.Underline`: unspecified in the preset, which is 24dp.
 * @property underlineThickness How thick that line is, its ends round: unspecified in the preset, which is 3dp.
 */
@Immutable
public class NavigationBarStyle(
    public val height: Dp = Dp.Unspecified,
    public val indicatorWidth: Dp = Dp.Unspecified,
    public val indicatorHeight: Dp = Dp.Unspecified,
    public val iconSize: IconSizeSpec = IconSizeSpec.Unspecified,
    public val labelGap: Dp = Dp.Unspecified,
    public val indicator: NavigationIndicator? = null,
    public val divider: Boolean? = null,
    public val underlineWidth: Dp = Dp.Unspecified,
    public val underlineThickness: Dp = Dp.Unspecified
) : PantrixStyle<NavigationBarStyle> {
    override fun merge(other: NavigationBarStyle?): NavigationBarStyle = if (other == null) {
        this
    } else {
        NavigationBarStyle(
            height = other.height.takeOrElse { height },
            indicatorWidth = other.indicatorWidth.takeOrElse { indicatorWidth },
            indicatorHeight = other.indicatorHeight.takeOrElse { indicatorHeight },
            iconSize = other.iconSize.takeOrElse { iconSize },
            labelGap = other.labelGap.takeOrElse { labelGap },
            indicator = other.indicator ?: indicator,
            divider = other.divider ?: divider,
            underlineWidth = other.underlineWidth.takeOrElse { underlineWidth },
            underlineThickness = other.underlineThickness.takeOrElse { underlineThickness }
        )
    }

    override fun scaled(scale: Float): NavigationBarStyle = if (scale == 1f) {
        this
    } else {
        NavigationBarStyle(
            height = height.scaledForDensity(scale),
            indicatorWidth = indicatorWidth,
            indicatorHeight = indicatorHeight,
            iconSize = iconSize,
            labelGap = labelGap.scaledForDensity(scale),
            indicator = indicator,
            divider = divider,
            underlineWidth = underlineWidth,
            underlineThickness = underlineThickness
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is NavigationBarStyle && fields().contentEquals(other.fields())
    }

    override fun hashCode(): Int = fields().contentHashCode()

    /** Every field of the style, in their order: what two styles are compared and hashed by. */
    private fun fields(): Array<Any?> = arrayOf(
        height,
        indicatorWidth,
        indicatorHeight,
        iconSize,
        labelGap,
        indicator,
        divider,
        underlineWidth,
        underlineThickness
    )

    override fun toString(): String = "NavigationBarStyle(height=$height, indicatorWidth=$indicatorWidth, " +
        "indicatorHeight=$indicatorHeight, iconSize=$iconSize, labelGap=$labelGap, indicator=$indicator, " +
        "divider=$divider, underlineWidth=$underlineWidth, underlineThickness=$underlineThickness)"

    /** The navigation bar's style key: `PantrixTheme.style(NavigationBarStyle)`. */
    public companion object : PantrixStyleKey<NavigationBarStyle>("navigationBar") {
        override val preset: NavigationBarStyle = NavigationBarStyle(
            height = 64.dp,
            indicatorWidth = 56.dp,
            indicatorHeight = 28.dp,
            iconSize = IconSizeRole.Large,
            labelGap = 4.dp,
            indicator = NavigationIndicator.Pill,
            divider = true
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): NavigationBarStyle? {
            return if (overrides.hasOverridesFor(name)) {
                NavigationBarStyle(
                    height = overrides.dimension("navigationBar.height"),
                    indicatorWidth = overrides.dimension("navigationBar.indicatorWidth"),
                    indicatorHeight = overrides.dimension("navigationBar.indicatorHeight"),
                    iconSize = overrides.iconSize("navigationBar.iconSize"),
                    labelGap = overrides.dimension("navigationBar.labelGap"),
                    divider = overrides.flag("navigationBar.divider")
                )
            } else {
                null
            }
        }
    }
}
