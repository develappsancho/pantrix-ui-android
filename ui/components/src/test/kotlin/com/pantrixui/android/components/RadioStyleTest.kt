package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.radiobutton.RadioStyle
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
 * A radio button's style: its ring's size, its dot's and its line's, which density leaves alone, and which a brand, a
 * theme or a call can change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class RadioStyleTest {
    /** Material 3's radio button. */
    @Test
    fun the_ring_is_twenty_around_a_dot_of_ten() {
        assertEquals(RadioStyle(size = 20.dp, dotSize = 10.dp, strokeWidth = 2.dp), RadioStyle.preset)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        val base = RadioStyle(size = 20.dp, dotSize = 10.dp, strokeWidth = 2.dp)
        assertEquals(
            RadioStyle(size = 24.dp, dotSize = 10.dp, strokeWidth = 2.dp),
            base.merge(RadioStyle(size = 24.dp))
        )
        assertEquals(
            RadioStyle(size = 20.dp, dotSize = 8.dp, strokeWidth = 2.dp),
            base.merge(RadioStyle(dotSize = 8.dp))
        )
        assertEquals(
            RadioStyle(size = 20.dp, dotSize = 10.dp, strokeWidth = 1.dp),
            base.merge(RadioStyle(strokeWidth = 1.dp))
        )
        assertEquals(base, base.merge(RadioStyle()))
        assertSame(base, base.merge(null))
        assertEquals(Dp.Unspecified to Dp.Unspecified, RadioStyle().size to RadioStyle().dotSize)
    }

    /** A ring, its dot and its line are not air: a denser screen has the same ring, with less room around it. */
    @Test
    fun density_leaves_the_style_alone() {
        val style = RadioStyle.preset
        assertSame(style, style.scaled(1.5f))
        PantrixDensity.entries.forEach { density ->
            val resolved = RadioStyle.resolve(density = density)
            assertEquals(style, resolved, "at $density")
        }
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val style = RadioStyle(size = 20.dp, dotSize = 10.dp, strokeWidth = 2.dp)
        val same = RadioStyle(size = 20.dp, dotSize = 10.dp, strokeWidth = 2.dp)
        assertEquals(style, same)
        assertEquals(style.hashCode(), same.hashCode())
        assertNotEquals(style, RadioStyle(size = 22.dp, dotSize = 10.dp, strokeWidth = 2.dp))
        assertNotEquals(style, RadioStyle(size = 20.dp, dotSize = 12.dp, strokeWidth = 2.dp))
        assertNotEquals(style, RadioStyle(size = 20.dp, dotSize = 10.dp, strokeWidth = 1.dp))
        assertNotEquals<Any>(style, 20.dp)
        assertEquals("RadioStyle(size=${20.dp}, dotSize=${10.dp}, strokeWidth=${2.dp})", style.toString())
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            dimensions = mapOf("radio.size" to 24.dp, "radio.dotSize" to 12.dp, "radio.strokeWidth" to 1.dp)
        )
        assertEquals(RadioStyle(size = 24.dp, dotSize = 12.dp, strokeWidth = 1.dp), RadioStyle.brandOverride(brand))
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val dotOnly = ComponentTokenOverrides(dimensions = mapOf("radio.dotSize" to 8.dp))
        assertEquals(RadioStyle(dotSize = 8.dp), RadioStyle.brandOverride(dotOnly))
        assertNull(RadioStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("checkbox.size" to 24.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("radio.dotSize" to 8.dp))
        val styles = pantrixStyles(RadioStyle.override(RadioStyle(strokeWidth = 1.dp, size = 24.dp)))
        assertEquals(RadioStyle(size = 20.dp, dotSize = 8.dp, strokeWidth = 2.dp), RadioStyle.resolve(brand))
        assertEquals(RadioStyle(size = 24.dp, dotSize = 8.dp, strokeWidth = 1.dp), RadioStyle.resolve(brand, styles))
    }
}
