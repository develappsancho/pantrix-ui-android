package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.keycaps.KeycapSizeStyle
import com.pantrixui.android.components.elements.keycaps.KeycapsStyle
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

/**
 * The keycaps' style: a cap's shape, edge and the room between caps, and each size's least width and padding, of which
 * density scales the room and leaves the edge, and which a brand, a theme or a call can change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class KeycapsStyleTest {
    @Test
    fun the_preset_is_a_key_s_slight_rounding_a_hairline_and_two_sizes() {
        val preset = KeycapsStyle(
            shape = ShapeRole.Small,
            borderWidth = 1.dp,
            gap = 4.dp,
            small = KeycapSizeStyle(minWidth = 18.dp, horizontalPadding = 5.dp, verticalPadding = 1.dp),
            medium = KeycapSizeStyle(minWidth = 22.dp, horizontalPadding = 6.dp, verticalPadding = 2.dp)
        )
        assertEquals(preset, KeycapsStyle.preset)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        val base = KeycapsStyle.preset
        val merged = base.merge(KeycapsStyle(gap = 6.dp, medium = KeycapSizeStyle(minWidth = 24.dp)))
        assertEquals(6.dp, merged.gap)
        assertEquals(KeycapSizeStyle(minWidth = 24.dp, horizontalPadding = 6.dp, verticalPadding = 2.dp), merged.medium)
        assertEquals(base.small, merged.small)
        assertEquals(base.shape, merged.shape)
        assertEquals(base, base.merge(KeycapsStyle()))
        assertSame(base, base.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        val unset = KeycapsStyle()
        assertEquals(ShapeSpec.Unspecified, unset.shape)
        assertEquals(listOf(Dp.Unspecified, Dp.Unspecified), listOf(unset.borderWidth, unset.gap))
        assertEquals(KeycapSizeStyle(), unset.small)
        val medium = unset.medium
        assertEquals(
            listOf(Dp.Unspecified, Dp.Unspecified, Dp.Unspecified),
            listOf(medium.minWidth, medium.horizontalPadding, medium.verticalPadding)
        )
    }

    /** The room in and between caps follows the density; a cap's edge stays a hairline. */
    @Test
    fun density_scales_the_room_and_leaves_the_edge() {
        val style = KeycapsStyle.preset
        assertSame(style, style.scaled(1f))
        val scaled = style.scaled(1.5f)
        assertEquals(1.dp, scaled.borderWidth)
        assertEquals(6.dp, scaled.gap)
        assertEquals(KeycapSizeStyle(minWidth = 33.dp, horizontalPadding = 9.dp, verticalPadding = 3.dp), scaled.medium)
        PantrixDensity.entries.forEach { density ->
            val resolved = KeycapsStyle.resolve(density = density)
            assertEquals(style.scaled(density.scale), resolved, "at $density")
        }
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val style = KeycapsStyle.preset
        val same = style.merge(KeycapsStyle())
        assertEquals(style, same)
        assertEquals(style.hashCode(), same.hashCode())
        assertNotEquals(style, style.merge(KeycapsStyle(borderWidth = 2.dp)))
        assertNotEquals(style, style.merge(KeycapsStyle(small = KeycapSizeStyle(verticalPadding = 3.dp))))
        assertEquals(
            "KeycapSizeStyle(minWidth=${22.dp}, horizontalPadding=${6.dp}, verticalPadding=${2.dp})",
            style.medium.toString()
        )
        assertEquals(
            "KeycapsStyle(shape=${style.shape}, borderWidth=${1.dp}, gap=${4.dp}, small=${style.small}, " +
                "medium=${style.medium})",
            style.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            dimensions = mapOf(
                "keycaps.gap" to 3.dp,
                "keycaps.borderWidth" to 2.dp,
                "keycaps.size.medium.minWidth" to 26.dp,
                "keycaps.size.small.verticalPadding" to 2.dp
            )
        )
        val style = KeycapsStyle.brandOverride(brand)
        assertEquals(3.dp, style?.gap)
        assertEquals(2.dp, style?.borderWidth)
        assertEquals(26.dp, style?.medium?.minWidth)
        assertEquals(2.dp, style?.small?.verticalPadding)
        assertNull(KeycapsStyle.brandOverride(ComponentTokenOverrides()))
    }
}
