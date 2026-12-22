package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.tab.TabIndicator
import com.pantrixui.android.components.container.tab.TabsStyle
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

/**
 * The tabs' style: measures that Android's preset sets, of which density scales the air and nothing else, and which a
 * brand, a theme or a call can change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class TabsStyleTest {
    /** Material 3's primary tabs, marked by a line under the selected one. */
    @Test
    fun the_preset_is_material_s_primary_tabs() {
        assertEquals(
            TabsStyle(
                height = 48.dp,
                horizontalPadding = 16.dp,
                indicatorHeight = 3.dp,
                minTabWidth = 90.dp,
                edgePadding = 52.dp,
                iconSize = IconSizeRole.ExtraLarge,
                iconGap = 8.dp,
                indicator = TabIndicator.Underline,
                indicatorPadding = 4.dp,
                dividerWidth = 1.dp
            ),
            TabsStyle.preset
        )
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        val base = TabsStyle.preset
        val pills = base.merge(TabsStyle(indicator = TabIndicator.Pill, indicatorPadding = 6.dp))
        assertEquals(TabIndicator.Pill to 6.dp, pills.indicator to pills.indicatorPadding)
        assertEquals(base, pills.merge(TabsStyle(indicator = TabIndicator.Underline, indicatorPadding = 4.dp)))
        assertEquals(base, base.merge(TabsStyle()))
        assertSame(base, base.merge(null))
        assertEquals(Dp.Unspecified to null, TabsStyle().height to TabsStyle().indicator)
    }

    /** A denser row has less air in it: its line is as thick, its icons as large, and its tabs no narrower. */
    @Test
    fun density_scales_the_air_and_leaves_the_line_the_icon_and_the_least_width() {
        val style = TabsStyle.preset
        val scale = PantrixDensity.Compact.scale
        assertEquals(
            TabsStyle(
                height = 48.dp * scale,
                horizontalPadding = 16.dp * scale,
                indicatorHeight = 3.dp,
                minTabWidth = 90.dp,
                edgePadding = 52.dp * scale,
                iconSize = IconSizeRole.ExtraLarge,
                iconGap = 8.dp * scale,
                indicator = TabIndicator.Underline,
                indicatorPadding = 4.dp * scale,
                dividerWidth = 1.dp
            ),
            TabsStyle.resolve(density = PantrixDensity.Compact)
        )
        assertSame(style, style.scaled(1f))
        assertEquals(style, TabsStyle.resolve())
    }

    @Test
    fun a_style_that_sets_one_field_still_sets_only_that_one_when_it_is_scaled() {
        val scaled = TabsStyle(height = 40.dp).scaled(PantrixDensity.Spacious.scale)
        assertEquals(TabsStyle(height = 40.dp * PantrixDensity.Spacious.scale), scaled)
        assertEquals(Dp.Unspecified, scaled.horizontalPadding)
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val style = TabsStyle(height = 40.dp, indicator = TabIndicator.Top)
        assertEquals(style, TabsStyle(height = 40.dp, indicator = TabIndicator.Top))
        assertEquals(style.hashCode(), TabsStyle(height = 40.dp, indicator = TabIndicator.Top).hashCode())
        assertNotEquals(style, TabsStyle(height = 44.dp, indicator = TabIndicator.Top))
        assertNotEquals(style, TabsStyle(height = 40.dp, indicator = TabIndicator.Pill))
        assertNotEquals<Any>(style, TabIndicator.Top)
        val none = Dp.Unspecified
        assertEquals(
            "TabsStyle(height=${40.dp}, horizontalPadding=$none, indicatorHeight=$none, minTabWidth=$none, " +
                "edgePadding=$none, iconSize=${IconSizeSpec.Unspecified}, iconGap=$none, indicator=Top, " +
                "indicatorPadding=$none, dividerWidth=$none, indicatorWidth=null, labelRole=null, labelWeight=null, " +
                "selectedLabelWeight=null, gap=$none)",
            style.toString()
        )
    }

    @Test
    fun each_field_tells_two_styles_apart() {
        val base = TabsStyle.preset
        val changes = listOf(
            TabsStyle(height = 1.dp),
            TabsStyle(horizontalPadding = 1.dp),
            TabsStyle(indicatorHeight = 1.dp),
            TabsStyle(minTabWidth = 1.dp),
            TabsStyle(edgePadding = 1.dp),
            TabsStyle(iconSize = IconSizeSpec.Fixed(1.dp)),
            TabsStyle(iconGap = 1.dp),
            TabsStyle(indicator = TabIndicator.None),
            TabsStyle(indicatorPadding = 1.dp),
            TabsStyle(dividerWidth = 0.dp)
        )
        changes.forEach { change -> assertNotEquals(base, base.merge(change), "merged with $change") }
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            dimensions = mapOf(
                "tabs.height" to 56.dp,
                "tabs.horizontalPadding" to 20.dp,
                "tabs.indicatorHeight" to 4.dp,
                "tabs.minTabWidth" to 96.dp,
                "tabs.edgePadding" to 24.dp,
                "tabs.iconSize" to 18.dp,
                "tabs.iconGap" to 4.dp,
                "tabs.indicatorPadding" to 2.dp,
                "tabs.dividerWidth" to 0.dp
            )
        )
        assertEquals(
            TabsStyle(
                height = 56.dp,
                horizontalPadding = 20.dp,
                indicatorHeight = 4.dp,
                minTabWidth = 96.dp,
                edgePadding = 24.dp,
                iconSize = IconSizeSpec.Fixed(18.dp),
                iconGap = 4.dp,
                indicatorPadding = 2.dp,
                dividerWidth = 0.dp
            ),
            TabsStyle.brandOverride(brand)
        )
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val heightOnly = ComponentTokenOverrides(dimensions = mapOf("tabs.height" to 56.dp))
        assertEquals(TabsStyle(height = 56.dp), TabsStyle.brandOverride(heightOnly))
        assertNull(TabsStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("icon.size" to 24.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("tabs.height" to 56.dp))
        val styles = pantrixStyles(TabsStyle.override(TabsStyle(indicator = TabIndicator.Top)))
        val themed = TabsStyle.resolve(brand, styles)
        assertEquals(56.dp to TabIndicator.Top, themed.height to themed.indicator)
        assertEquals(TabIndicator.Underline, TabsStyle.resolve(brand).indicator)
    }
}
