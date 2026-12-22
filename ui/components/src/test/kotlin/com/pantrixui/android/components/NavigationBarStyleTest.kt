package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.navigation.common.NavigationIndicator
import com.pantrixui.android.components.navigation.navigationbar.NavigationBarStyle
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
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
 * A navigation bar's style: how tall it is, the pill behind the current destination's icon and whether there is one,
 * the icon's size, the room over the label and the line along the top, which Android's preset sets, of which density
 * scales the room and leaves the marks, and which a brand, a theme or a call can change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class NavigationBarStyleTest {
    /**
     * A bar 64dp tall under a hairline, with a pill of 56dp by 28dp behind a 20dp icon. Material 3's 80dp bar is not
     * the preset.
     */
    @Test
    fun the_preset_is_a_bar_of_64dp_with_a_pill() {
        assertEquals(ALL, NavigationBarStyle.preset)
        assertEquals(64.dp, ALL.height)
        assertEquals(NavigationIndicator.Pill, ALL.indicator)
    }

    /**
     * The icon is inside the pill's room, and the pill, the gap and a line of a label stand in the bar with room
     * over and under them: a bar as tall as what it holds looks crowded.
     */
    @Test
    fun what_a_destination_holds_has_room_over_and_under_it() {
        val preset = NavigationBarStyle.preset
        assertTrue(preset.iconSize.onOwnScale <= preset.indicatorHeight, "the icon in the pill's room")
        assertTrue(preset.indicatorHeight < preset.indicatorWidth, "a pill is wider than tall")
        val stack = preset.indicatorHeight + preset.labelGap + LABEL_LINE
        assertEquals(ROOM * 2, preset.height - stack, "the room over and under a destination")
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        CHANGES.forEach { (name, one) ->
            val expected = one(ALL)
            assertNotEquals(ALL, expected, "$name is changed to what it was")
            assertEquals(expected, ALL.merge(one(NavigationBarStyle())), "$name alone")
        }
        assertEquals(ALL, ALL.merge(NavigationBarStyle()))
        assertSame(ALL, ALL.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        val unset = NavigationBarStyle()
        assertEquals(List(DIMENSIONS) { Dp.Unspecified }, unset.dimensions())
        assertNull(unset.indicator)
        assertNull(unset.divider)
    }

    /** The bar's height and the room over the label are air. A pill and an icon are marks, the same when denser. */
    @Test
    fun density_scales_the_height_and_the_gap_and_leaves_the_marks() {
        assertSame(ALL, ALL.scaled(1f))
        val scaled = ALL.scaled(1.5f)
        assertEquals(
            listOf(96.dp, 56.dp, 28.dp, 20.dp, 6.dp, Dp.Unspecified, Dp.Unspecified),
            scaled.dimensions()
        )
        val line = NavigationBarStyle(underlineWidth = 34.dp, underlineThickness = 3.dp)
        assertEquals(line, line.scaled(1.5f), "the line is a mark")
        assertEquals(ALL.indicator, scaled.indicator)
        assertEquals(ALL.divider, scaled.divider)
        PantrixDensity.entries.forEach { density ->
            val resolved = NavigationBarStyle.resolve(density = density)
            assertEquals(ALL.scaled(density.scale), resolved, "at $density")
        }
    }

    /** A style that sets one field is still a style that sets one field after it is scaled. */
    @Test
    fun what_a_style_does_not_set_stays_unset_when_it_is_scaled() {
        assertEquals(NavigationBarStyle(height = 96.dp), NavigationBarStyle(height = 64.dp).scaled(1.5f))
        assertEquals(NavigationBarStyle(labelGap = 6.dp), NavigationBarStyle(labelGap = 4.dp).scaled(1.5f))
        assertEquals(
            NavigationBarStyle(iconSize = IconSizeRole.Large),
            NavigationBarStyle(iconSize = IconSizeRole.Large).scaled(1.5f)
        )
        val pill = NavigationBarStyle(indicatorWidth = 48.dp, indicatorHeight = 24.dp)
        assertEquals(pill, pill.scaled(1.5f))
        val marked = NavigationBarStyle(indicator = NavigationIndicator.None, divider = true)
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
            "NavigationBarStyle(height=${64.dp}, indicatorWidth=${56.dp}, indicatorHeight=${28.dp}, " +
                "iconSize=${IconSizeRole.Large}, labelGap=${4.dp}, indicator=Pill, divider=true, " +
                "underlineWidth=${Dp.Unspecified}, underlineThickness=${Dp.Unspecified})",
            ALL.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            dimensions = mapOf(
                "navigationBar.height" to 72.dp,
                "navigationBar.indicatorWidth" to 60.dp,
                "navigationBar.indicatorHeight" to 30.dp,
                "navigationBar.iconSize" to 22.dp,
                "navigationBar.labelGap" to 6.dp
            )
        )
        val branded = NavigationBarStyle(
            height = 72.dp,
            indicatorWidth = 60.dp,
            indicatorHeight = 30.dp,
            iconSize = IconSizeSpec.Fixed(22.dp),
            labelGap = 6.dp
        )
        assertEquals(branded, NavigationBarStyle.brandOverride(brand))
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val heightOnly = ComponentTokenOverrides(dimensions = mapOf("navigationBar.height" to 72.dp))
        assertEquals(NavigationBarStyle(height = 72.dp), NavigationBarStyle.brandOverride(heightOnly))
        val anothers = ComponentTokenOverrides(dimensions = mapOf("card.elevation" to 4.dp))
        assertNull(NavigationBarStyle.brandOverride(anothers))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_the_density_over_both() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("navigationBar.height" to 72.dp))
        // A theme can mark the current destination by its colour alone.
        val styles = pantrixStyles(
            NavigationBarStyle.override(NavigationBarStyle(labelGap = 6.dp, indicator = NavigationIndicator.None))
        )
        val branded = ALL.with(height = 72.dp)
        assertEquals(branded, NavigationBarStyle.resolve(brand))
        val themed = branded.with(labelGap = 6.dp, indicator = NavigationIndicator.None)
        assertEquals(themed, NavigationBarStyle.resolve(brand, styles))
        assertEquals(
            themed.scaled(PantrixDensity.Spacious.scale),
            NavigationBarStyle.resolve(brand, styles, PantrixDensity.Spacious)
        )
    }
}

/** Android's preset, which the tests change a field at a time. */
private val ALL = NavigationBarStyle(
    height = 64.dp,
    indicatorWidth = 56.dp,
    indicatorHeight = 28.dp,
    iconSize = IconSizeRole.Large,
    labelGap = 4.dp,
    indicator = NavigationIndicator.Pill,
    divider = true
)

/** A line of the type a label is set in unless it is given another: the theme's footnote. */
private val LABEL_LINE = 16.dp

/** The room over a destination's pill and under its label, in a bar of the preset's height. */
private val ROOM = 8.dp

/** How many of a style's fields are sizes: all but what marks the current destination and the line. */
private const val DIMENSIONS = 7

/** Each field changed by itself, by its name. */
private val CHANGES: List<Pair<String, (NavigationBarStyle) -> NavigationBarStyle>> = listOf(
    "height" to { it.with(height = 72.dp) },
    "indicatorWidth" to { it.with(indicatorWidth = 60.dp) },
    "indicatorHeight" to { it.with(indicatorHeight = 30.dp) },
    "iconSize" to { it.with(iconSize = IconSizeSpec.Fixed(22.dp)) },
    "labelGap" to { it.with(labelGap = 6.dp) },
    "indicator" to { it.with(indicator = NavigationIndicator.None) },
    "divider" to { it.with(divider = false) },
    "underlineWidth" to { it.with(underlineWidth = 34.dp) },
    "underlineThickness" to { it.with(underlineThickness = 3.dp) }
)

private fun NavigationBarStyle.dimensions(): List<Dp> =
    listOf(
        height,
        indicatorWidth,
        indicatorHeight,
        iconSize.onOwnScale,
        labelGap,
        underlineWidth,
        underlineThickness
    )

/** [this] with the fields given changed, and the rest as they are. */
@Suppress("LongParameterList") // Each of the style's fields, as a data class's copy takes them.
private fun NavigationBarStyle.with(
    height: Dp = this.height,
    indicatorWidth: Dp = this.indicatorWidth,
    indicatorHeight: Dp = this.indicatorHeight,
    iconSize: IconSizeSpec = this.iconSize,
    labelGap: Dp = this.labelGap,
    indicator: NavigationIndicator? = this.indicator,
    divider: Boolean? = this.divider,
    underlineWidth: Dp = this.underlineWidth,
    underlineThickness: Dp = this.underlineThickness
): NavigationBarStyle = NavigationBarStyle(
    height = height,
    indicatorWidth = indicatorWidth,
    indicatorHeight = indicatorHeight,
    iconSize = iconSize,
    labelGap = labelGap,
    indicator = indicator,
    divider = divider,
    underlineWidth = underlineWidth,
    underlineThickness = underlineThickness
)
