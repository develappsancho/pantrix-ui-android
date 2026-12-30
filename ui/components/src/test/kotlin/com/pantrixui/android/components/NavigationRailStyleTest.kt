package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.navigation.common.NavigationIndicator
import com.pantrixui.android.components.navigation.navigationbar.NavigationBarStyle
import com.pantrixui.android.components.navigation.navigationrail.NavigationRailStyle
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.pantrixStyles
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * A navigation rail's style: how wide it is, the pill behind the current destination's icon and whether there is
 * one, the icon's size, how tall a destination is and how far apart they stand, the room around the header and the
 * line along the end, which Android's preset sets, of which density scales the room and leaves the marks, and which
 * a brand, a theme or a call can change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class NavigationRailStyleTest {
    /** A rail 80dp wide beside a hairline, its destinations 56dp tall and 4dp apart. */
    @Test
    fun the_preset_is_a_rail_of_80dp() {
        assertEquals(ALL, NavigationRailStyle.preset)
        assertEquals(80.dp, ALL.width)
        assertEquals(NavigationIndicator.Pill, ALL.indicator)
    }

    /**
     * A rail's destination is a bar's, stood under the next: the pill, the icon, the gap over the label and what
     * marks the current one are the bar's own, so that a screen which shows one or the other by the window's width
     * shows the same destinations.
     */
    @Test
    fun a_rail_s_destination_is_a_bar_s() {
        val rail = NavigationRailStyle.preset
        val bar = NavigationBarStyle.preset
        assertEquals(
            listOf(bar.indicatorWidth, bar.indicatorHeight, bar.iconSize, bar.labelGap),
            listOf(rail.indicatorWidth, rail.indicatorHeight, rail.iconSize, rail.labelGap),
            "the pill, the icon and the gap"
        )
        assertEquals(bar.indicator, rail.indicator, "what marks the current destination")
        assertTrue(rail.indicatorWidth < rail.width, "the pill inside the rail")
        val stack = rail.indicatorHeight + rail.labelGap + LABEL_LINE
        assertTrue(stack <= rail.itemMinHeight, "the pill and a label in a destination")
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        CHANGES.forEach { (name, one) ->
            val expected = one(ALL)
            assertNotEquals(ALL, expected, "$name is changed to what it was")
            assertEquals(expected, ALL.merge(one(NavigationRailStyle())), "$name alone")
        }
        assertEquals(ALL, ALL.merge(NavigationRailStyle()))
        assertSame(ALL, ALL.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        val unset = NavigationRailStyle()
        assertEquals(List(DIMENSIONS) { Dp.Unspecified }, unset.dimensions())
        assertNull(unset.indicator)
        assertNull(unset.divider)
        assertEquals(ShapeSpec.Unspecified, unset.indicatorShape)
        assertNull(unset.indicatorHoldsLabel)
    }

    /** The rail's width, a destination's height and the gaps are air. A pill and an icon are marks. */
    @Test
    fun density_scales_the_width_the_heights_and_the_gaps_and_leaves_the_marks() {
        assertSame(ALL, ALL.scaled(1f))
        val scaled = ALL.scaled(1.5f)
        assertEquals(listOf(120.dp, 56.dp, 28.dp, 20.dp, 6.dp, 84.dp, 6.dp, 12.dp, 12.dp), scaled.dimensions())
        assertEquals(ALL.indicator, scaled.indicator)
        assertEquals(ALL.divider, scaled.divider)
        assertEquals(ALL.indicatorShape, scaled.indicatorShape)
        assertEquals(ALL.indicatorHoldsLabel, scaled.indicatorHoldsLabel)
        PantrixDensity.entries.forEach { density ->
            val resolved = NavigationRailStyle.resolve(density = density)
            assertEquals(ALL.scaled(density.scale), resolved, "at $density")
        }
    }

    /** A style that sets one field is still a style that sets one field after it is scaled. */
    @Test
    fun what_a_style_does_not_set_stays_unset_when_it_is_scaled() {
        assertEquals(NavigationRailStyle(width = 120.dp), NavigationRailStyle(width = 80.dp).scaled(1.5f))
        assertEquals(NavigationRailStyle(labelGap = 6.dp), NavigationRailStyle(labelGap = 4.dp).scaled(1.5f))
        assertEquals(
            NavigationRailStyle(itemMinHeight = 84.dp),
            NavigationRailStyle(itemMinHeight = 56.dp).scaled(1.5f)
        )
        assertEquals(NavigationRailStyle(itemSpacing = 6.dp), NavigationRailStyle(itemSpacing = 4.dp).scaled(1.5f))
        assertEquals(NavigationRailStyle(headerGap = 12.dp), NavigationRailStyle(headerGap = 8.dp).scaled(1.5f))
        assertEquals(
            NavigationRailStyle(verticalPadding = 12.dp),
            NavigationRailStyle(verticalPadding = 8.dp).scaled(1.5f)
        )
        val marks = NavigationRailStyle(indicatorWidth = 48.dp, indicatorHeight = 24.dp, iconSize = IconSizeRole.Large)
        assertEquals(marks, marks.scaled(1.5f))
        val marked = NavigationRailStyle(indicator = NavigationIndicator.None, divider = false)
        assertEquals(marked, marked.scaled(1.5f))
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val same = ALL.with()
        assertEquals(ALL, same)
        assertEquals(ALL.hashCode(), same.hashCode())
        val others = CHANGES.map { (_, one) -> one(ALL) }
        others.forEach { other -> assertNotEquals(ALL, other) }
        assertEquals(others.size + 1, (others + ALL).map { it.hashCode() }.toSet().size, "two of them hash alike")
        assertNotEquals<Any>(ALL, NavigationIndicator.Pill)
        assertEquals(
            "NavigationRailStyle(width=${80.dp}, indicatorWidth=${56.dp}, indicatorHeight=${28.dp}, " +
                "iconSize=${IconSizeRole.Large}, labelGap=${4.dp}, itemMinHeight=${56.dp}, itemSpacing=${4.dp}, " +
                "headerGap=${8.dp}, verticalPadding=${8.dp}, indicator=Pill, divider=true, " +
                "indicatorShape=Full, indicatorHoldsLabel=false)",
            ALL.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            dimensions = mapOf(
                "navigationRail.width" to 88.dp,
                "navigationRail.indicatorWidth" to 60.dp,
                "navigationRail.indicatorHeight" to 30.dp,
                "navigationRail.iconSize" to 22.dp,
                "navigationRail.labelGap" to 6.dp,
                "navigationRail.itemMinHeight" to 60.dp,
                "navigationRail.itemSpacing" to 2.dp,
                "navigationRail.headerGap" to 10.dp,
                "navigationRail.verticalPadding" to 12.dp
            ),
            shapes = mapOf("navigationRail.indicatorShape" to ShapeRole.Medium),
            flags = mapOf("navigationRail.divider" to false, "navigationRail.indicatorHoldsLabel" to true)
        )
        val branded = NavigationRailStyle(
            width = 88.dp,
            indicatorWidth = 60.dp,
            indicatorHeight = 30.dp,
            iconSize = IconSizeSpec.Fixed(22.dp),
            labelGap = 6.dp,
            itemMinHeight = 60.dp,
            itemSpacing = 2.dp,
            headerGap = 10.dp,
            verticalPadding = 12.dp,
            divider = false,
            indicatorShape = ShapeRole.Medium,
            indicatorHoldsLabel = true
        )
        assertEquals(branded, NavigationRailStyle.brandOverride(brand))
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val widthOnly = ComponentTokenOverrides(dimensions = mapOf("navigationRail.width" to 88.dp))
        assertEquals(NavigationRailStyle(width = 88.dp), NavigationRailStyle.brandOverride(widthOnly))
        // A bar's tokens are a bar's: the rail has none of them.
        val bars = ComponentTokenOverrides(dimensions = mapOf("navigationBar.height" to 72.dp))
        assertNull(NavigationRailStyle.brandOverride(bars))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_the_density_over_both() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("navigationRail.width" to 88.dp))
        // A theme can mark the current destination by its colour alone.
        val styles = pantrixStyles(
            NavigationRailStyle.override(NavigationRailStyle(itemSpacing = 8.dp, indicator = NavigationIndicator.None))
        )
        val branded = ALL.with(width = 88.dp)
        assertEquals(branded, NavigationRailStyle.resolve(brand))
        val themed = branded.with(itemSpacing = 8.dp, indicator = NavigationIndicator.None)
        assertEquals(themed, NavigationRailStyle.resolve(brand, styles))
        assertEquals(
            themed.scaled(PantrixDensity.Spacious.scale),
            NavigationRailStyle.resolve(brand, styles, PantrixDensity.Spacious)
        )
    }
}

/** Android's preset, which the tests change a field at a time. */
private val ALL = NavigationRailStyle(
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

/** A line of the type a label is set in unless it is given another: the theme's footnote. */
private val LABEL_LINE = 16.dp

/** How many of a style's fields are sizes: all but what marks the current destination, its shape and the line. */
private const val DIMENSIONS = 9

/** Each field changed by itself, by its name. */
private val CHANGES: List<Pair<String, (NavigationRailStyle) -> NavigationRailStyle>> = listOf(
    "width" to { it.with(width = 88.dp) },
    "indicatorWidth" to { it.with(indicatorWidth = 60.dp) },
    "indicatorHeight" to { it.with(indicatorHeight = 30.dp) },
    "iconSize" to { it.with(iconSize = IconSizeSpec.Fixed(22.dp)) },
    "labelGap" to { it.with(labelGap = 6.dp) },
    "itemMinHeight" to { it.with(itemMinHeight = 60.dp) },
    "itemSpacing" to { it.with(itemSpacing = 2.dp) },
    "headerGap" to { it.with(headerGap = 10.dp) },
    "verticalPadding" to { it.with(verticalPadding = 12.dp) },
    "indicator" to { it.with(indicator = NavigationIndicator.None) },
    "divider" to { it.with(divider = false) },
    "indicatorShape" to { it.with(indicatorShape = ShapeRole.Medium) },
    "indicatorHoldsLabel" to { it.with(indicatorHoldsLabel = true) }
)

private fun NavigationRailStyle.dimensions(): List<Dp> = listOf(
    width,
    indicatorWidth,
    indicatorHeight,
    iconSize.onOwnScale,
    labelGap,
    itemMinHeight,
    itemSpacing,
    headerGap,
    verticalPadding
)

/** [this] with the fields given changed, and the rest as they are. */
@Suppress("LongParameterList") // One for each field of the style.
private fun NavigationRailStyle.with(
    width: Dp = this.width,
    indicatorWidth: Dp = this.indicatorWidth,
    indicatorHeight: Dp = this.indicatorHeight,
    iconSize: IconSizeSpec = this.iconSize,
    labelGap: Dp = this.labelGap,
    itemMinHeight: Dp = this.itemMinHeight,
    itemSpacing: Dp = this.itemSpacing,
    headerGap: Dp = this.headerGap,
    verticalPadding: Dp = this.verticalPadding,
    indicator: NavigationIndicator? = this.indicator,
    divider: Boolean? = this.divider,
    indicatorShape: ShapeSpec = this.indicatorShape,
    indicatorHoldsLabel: Boolean? = this.indicatorHoldsLabel
): NavigationRailStyle = NavigationRailStyle(
    width = width,
    indicatorWidth = indicatorWidth,
    indicatorHeight = indicatorHeight,
    iconSize = iconSize,
    labelGap = labelGap,
    itemMinHeight = itemMinHeight,
    itemSpacing = itemSpacing,
    headerGap = headerGap,
    verticalPadding = verticalPadding,
    indicator = indicator,
    divider = divider,
    indicatorShape = indicatorShape,
    indicatorHoldsLabel = indicatorHoldsLabel
)
