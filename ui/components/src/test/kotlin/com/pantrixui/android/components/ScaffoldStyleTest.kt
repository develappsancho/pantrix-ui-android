package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.scaffold.ScaffoldStyle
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
 * A scaffold's style: the one width its adaptive navigation moves at, 600dp on every platform, which density leaves
 * alone and a brand, a theme or a call can change.
 */
@RunWith(RobolectricTestRunner::class)
class ScaffoldStyleTest {
    @Test
    fun navigation_moves_to_the_start_edge_at_600dp() {
        assertEquals(600.dp, ScaffoldStyle.preset.sideNavigationMinWidth)
    }

    @Test
    fun a_merged_style_takes_a_width_the_other_sets_and_keeps_its_own_otherwise() {
        val base = ScaffoldStyle(sideNavigationMinWidth = 600.dp)
        val later = ScaffoldStyle(sideNavigationMinWidth = 840.dp)
        assertEquals(later, base.merge(later))
        assertEquals(base, base.merge(ScaffoldStyle()))
        assertSame(base, base.merge(null))
        assertEquals(Dp.Unspecified, ScaffoldStyle().sideNavigationMinWidth)
    }

    /** A breakpoint is not air: a denser screen has the same room for a rail as a roomier one of the same width. */
    @Test
    fun density_leaves_the_width_alone() {
        val style = ScaffoldStyle(sideNavigationMinWidth = 600.dp)
        assertSame(style, style.scaled(1.5f))
        PantrixDensity.entries.forEach { density ->
            val resolved = ScaffoldStyle.resolve(density = density)
            assertEquals(600.dp, resolved.sideNavigationMinWidth, "at $density")
        }
    }

    @Test
    fun styles_of_the_same_width_are_equal_and_say_their_width() {
        val style = ScaffoldStyle(sideNavigationMinWidth = 600.dp)
        assertEquals(style, ScaffoldStyle(sideNavigationMinWidth = 600.dp))
        assertEquals(style.hashCode(), ScaffoldStyle(sideNavigationMinWidth = 600.dp).hashCode())
        assertNotEquals(style, ScaffoldStyle(sideNavigationMinWidth = 840.dp))
        assertNotEquals<Any>(style, 600.dp)
        assertEquals("ScaffoldStyle(sideNavigationMinWidth=${600.dp})", style.toString())
    }

    @Test
    fun a_brand_s_token_becomes_a_style_and_without_it_there_is_none() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("scaffold.sideNavigationMinWidth" to 720.dp))
        assertEquals(ScaffoldStyle(sideNavigationMinWidth = 720.dp), ScaffoldStyle.brandOverride(brand))
        assertNull(ScaffoldStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("icon.size" to 24.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("scaffold.sideNavigationMinWidth" to 720.dp))
        val styles = pantrixStyles(ScaffoldStyle.override(ScaffoldStyle(sideNavigationMinWidth = 840.dp)))
        assertEquals(720.dp, ScaffoldStyle.resolve(brand).sideNavigationMinWidth)
        assertEquals(840.dp, ScaffoldStyle.resolve(brand, styles).sideNavigationMinWidth)
    }
}
