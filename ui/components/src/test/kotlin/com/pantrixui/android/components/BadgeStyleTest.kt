package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.badge.BadgeStyle
import com.pantrixui.android.foundation.token.density.PantrixDensity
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
 * A badge's style: its dot's size, and its pill's height, least width and padding, of which density scales the pill's
 * and leaves the dot's, and which a brand, a theme or a call can change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class BadgeStyleTest {
    /** Material 3's small and large badge. */
    @Test
    fun a_badge_is_material_s() {
        assertEquals(
            BadgeStyle(dotSize = 6.dp, height = 16.dp, minWidth = 16.dp, horizontalPadding = 4.dp),
            BadgeStyle.preset
        )
    }

    /** As wide as tall at the least: one digit sits in a circle. */
    @Test
    fun the_least_width_of_the_preset_is_its_height() {
        assertEquals(BadgeStyle.preset.height, BadgeStyle.preset.minWidth)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        val base = BadgeStyle(dotSize = 6.dp, height = 16.dp, minWidth = 16.dp, horizontalPadding = 4.dp)
        assertEquals(
            BadgeStyle(dotSize = 10.dp, height = 16.dp, minWidth = 16.dp, horizontalPadding = 4.dp),
            base.merge(BadgeStyle(dotSize = 10.dp))
        )
        assertEquals(
            BadgeStyle(dotSize = 6.dp, height = 20.dp, minWidth = 16.dp, horizontalPadding = 4.dp),
            base.merge(BadgeStyle(height = 20.dp))
        )
        assertEquals(
            BadgeStyle(dotSize = 6.dp, height = 16.dp, minWidth = 24.dp, horizontalPadding = 4.dp),
            base.merge(BadgeStyle(minWidth = 24.dp))
        )
        assertEquals(
            BadgeStyle(dotSize = 6.dp, height = 16.dp, minWidth = 16.dp, horizontalPadding = 6.dp),
            base.merge(BadgeStyle(horizontalPadding = 6.dp))
        )
        assertEquals(base, base.merge(BadgeStyle()))
        assertSame(base, base.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        val unset = BadgeStyle()
        assertEquals(
            listOf(Dp.Unspecified, Dp.Unspecified, Dp.Unspecified, Dp.Unspecified),
            listOf(unset.dotSize, unset.height, unset.minWidth, unset.horizontalPadding)
        )
    }

    /** The room around a number is air. A dot is a mark, and a denser screen has the same one. */
    @Test
    fun density_scales_the_pill_and_leaves_the_dot() {
        val style = BadgeStyle.preset
        assertSame(style, style.scaled(1f))
        assertEquals(
            BadgeStyle(dotSize = 6.dp, height = 24.dp, minWidth = 24.dp, horizontalPadding = 6.dp),
            style.scaled(1.5f)
        )
        PantrixDensity.entries.forEach { density ->
            val resolved = BadgeStyle.resolve(density = density)
            assertEquals(style.scaled(density.scale), resolved, "at $density")
        }
    }

    /** A style that sets one field is still a style that sets one field after it is scaled. */
    @Test
    fun what_a_style_does_not_set_stays_unset_when_it_is_scaled() {
        val partial = BadgeStyle(height = 20.dp).scaled(1.5f)
        assertEquals(BadgeStyle(height = 30.dp), partial)
        assertEquals(listOf(Dp.Unspecified, Dp.Unspecified), listOf(partial.minWidth, partial.horizontalPadding))
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val style = BadgeStyle(dotSize = 6.dp, height = 16.dp, minWidth = 16.dp, horizontalPadding = 4.dp)
        val same = BadgeStyle(dotSize = 6.dp, height = 16.dp, minWidth = 16.dp, horizontalPadding = 4.dp)
        assertEquals(style, same)
        assertEquals(style.hashCode(), same.hashCode())
        assertNotEquals(style, style.merge(BadgeStyle(dotSize = 8.dp)))
        assertNotEquals(style, style.merge(BadgeStyle(height = 18.dp)))
        assertNotEquals(style, style.merge(BadgeStyle(minWidth = 18.dp)))
        assertNotEquals(style, style.merge(BadgeStyle(horizontalPadding = 5.dp)))
        assertNotEquals<Any>(style, 16.dp)
        assertEquals(
            "BadgeStyle(dotSize=${6.dp}, height=${16.dp}, minWidth=${16.dp}, horizontalPadding=${4.dp})",
            style.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            dimensions = mapOf(
                "badge.dotSize" to 10.dp,
                "badge.height" to 20.dp,
                "badge.minWidth" to 22.dp,
                "badge.horizontalPadding" to 6.dp
            )
        )
        assertEquals(
            BadgeStyle(dotSize = 10.dp, height = 20.dp, minWidth = 22.dp, horizontalPadding = 6.dp),
            BadgeStyle.brandOverride(brand)
        )
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val heightOnly = ComponentTokenOverrides(dimensions = mapOf("badge.height" to 20.dp))
        assertEquals(BadgeStyle(height = 20.dp), BadgeStyle.brandOverride(heightOnly))
        assertNull(BadgeStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("icon.size" to 24.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_the_density_over_both() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("badge.height" to 20.dp, "badge.dotSize" to 10.dp))
        val styles = pantrixStyles(BadgeStyle.override(BadgeStyle(horizontalPadding = 6.dp, height = 22.dp)))
        assertEquals(
            BadgeStyle(dotSize = 10.dp, height = 20.dp, minWidth = 16.dp, horizontalPadding = 4.dp),
            BadgeStyle.resolve(brand)
        )
        val themed = BadgeStyle(dotSize = 10.dp, height = 22.dp, minWidth = 16.dp, horizontalPadding = 6.dp)
        assertEquals(themed, BadgeStyle.resolve(brand, styles))
        assertEquals(
            themed.scaled(PantrixDensity.Spacious.scale),
            BadgeStyle.resolve(brand, styles, PantrixDensity.Spacious)
        )
    }
}
