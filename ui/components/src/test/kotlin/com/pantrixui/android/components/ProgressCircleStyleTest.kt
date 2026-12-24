package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.progresscircle.ProgressCircleStyle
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
 * A progress circle's style: its size and how thick its ring is, which density leaves alone and a brand, a theme or
 * a call can change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class ProgressCircleStyleTest {
    private val preset = ProgressCircleStyle(size = 56.dp, strokeWidth = 6.dp)

    @Test
    fun a_circle_is_56dp_with_a_ring_of_6dp() {
        assertEquals(preset, ProgressCircleStyle.preset)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        assertEquals(ProgressCircleStyle(72.dp, 6.dp), preset.merge(ProgressCircleStyle(size = 72.dp)))
        assertEquals(ProgressCircleStyle(56.dp, 9.dp), preset.merge(ProgressCircleStyle(strokeWidth = 9.dp)))
        assertEquals(preset, preset.merge(ProgressCircleStyle()))
        assertSame(preset, preset.merge(null))
        val unset = ProgressCircleStyle()
        assertEquals(listOf(Dp.Unspecified, Dp.Unspecified), listOf(unset.size, unset.strokeWidth))
    }

    /** The circle is a mark, not room between things: a denser screen has the same circle. */
    @Test
    fun density_leaves_both_sizes_alone() {
        assertSame(preset, preset.scaled(1.5f))
        PantrixDensity.entries.forEach { density ->
            assertEquals(preset, ProgressCircleStyle.resolve(density = density))
        }
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        assertEquals(preset, ProgressCircleStyle(56.dp, 6.dp))
        assertEquals(preset.hashCode(), ProgressCircleStyle(56.dp, 6.dp).hashCode())
        val others = listOf(
            ProgressCircleStyle(57.dp, 6.dp),
            ProgressCircleStyle(56.dp, 7.dp),
            ProgressCircleStyle(6.dp, 56.dp)
        )
        others.forEach { other -> assertNotEquals(preset, other) }
        assertEquals(others.size + 1, (others + preset).map { it.hashCode() }.toSet().size, "two of them hash alike")
        assertNotEquals<Any>(preset, 56.dp)
        assertEquals("ProgressCircleStyle(size=${56.dp}, strokeWidth=${6.dp})", preset.toString())
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val both = mapOf("progressCircle.size" to 64.dp, "progressCircle.strokeWidth" to 8.dp)
        assertEquals(
            ProgressCircleStyle(64.dp, 8.dp),
            ProgressCircleStyle.brandOverride(ComponentTokenOverrides(dimensions = both))
        )
        // One token is enough: the other field stays unset, and the preset keeps it.
        val one = ComponentTokenOverrides(dimensions = mapOf("progressCircle.strokeWidth" to 8.dp))
        assertEquals(ProgressCircleStyle(strokeWidth = 8.dp), ProgressCircleStyle.brandOverride(one))
        val another = ComponentTokenOverrides(dimensions = mapOf("spinner.size" to 24.dp))
        assertNull(ProgressCircleStyle.brandOverride(another))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("progressCircle.size" to 64.dp))
        val styles = pantrixStyles(ProgressCircleStyle.override(ProgressCircleStyle(strokeWidth = 4.dp)))
        assertEquals(ProgressCircleStyle(64.dp, 6.dp), ProgressCircleStyle.resolve(brand))
        assertEquals(ProgressCircleStyle(64.dp, 4.dp), ProgressCircleStyle.resolve(brand, styles))
    }
}
