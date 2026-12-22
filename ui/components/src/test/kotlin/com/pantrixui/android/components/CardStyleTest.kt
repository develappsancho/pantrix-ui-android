package com.pantrixui.android.components

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.card.CardStyle
import com.pantrixui.android.foundation.token.density.PantrixDensity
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

/**
 * A card's style: its corners and its shadow, which Android's preset sets, which density leaves alone, and which a
 * brand, a theme or a call can change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class CardStyleTest {
    @Test
    fun the_preset_has_medium_corners_and_a_shadow_of_2dp() {
        assertEquals(CardStyle(shape = ShapeRole.Medium, elevation = 2.dp), CardStyle.preset)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        val base = CardStyle(shape = ShapeRole.Medium, elevation = 2.dp)
        assertEquals(
            CardStyle(shape = ShapeRole.Large, elevation = 2.dp),
            base.merge(CardStyle(shape = ShapeRole.Large))
        )
        assertEquals(CardStyle(shape = ShapeRole.Medium, elevation = 6.dp), base.merge(CardStyle(elevation = 6.dp)))
        assertEquals(base, base.merge(CardStyle()))
        assertSame(base, base.merge(null))
        assertEquals(ShapeSpec.Unspecified to Dp.Unspecified, CardStyle().shape to CardStyle().elevation)
    }

    /** A corner and a shadow are not air: a denser screen has the same card, with less room in it. */
    @Test
    fun density_leaves_the_style_alone() {
        val style = CardStyle(shape = ShapeRole.Medium, elevation = 2.dp)
        assertSame(style, style.scaled(1.5f))
        PantrixDensity.entries.forEach { density ->
            assertEquals(style, CardStyle.resolve(density = density), "at $density")
        }
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val style = CardStyle(shape = ShapeRole.Medium, elevation = 2.dp)
        assertEquals(style, CardStyle(shape = ShapeRole.Medium, elevation = 2.dp))
        assertEquals(style.hashCode(), CardStyle(shape = ShapeRole.Medium, elevation = 2.dp).hashCode())
        assertNotEquals(style, CardStyle(shape = ShapeRole.Large, elevation = 2.dp))
        assertNotEquals(style, CardStyle(shape = ShapeRole.Medium, elevation = 1.dp))
        assertNotEquals<Any>(style, ShapeRole.Medium)
        assertEquals("CardStyle(shape=Medium, elevation=${2.dp}, shadow=Unspecified, hairline=null)", style.toString())
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("card.shape" to ShapeRole.Large),
            dimensions = mapOf("card.elevation" to 4.dp)
        )
        assertEquals(CardStyle(shape = ShapeRole.Large, elevation = 4.dp), CardStyle.brandOverride(brand))
        // One token is enough: the other field stays unset, and the preset keeps it.
        val shapeOnly = ComponentTokenOverrides(shapes = mapOf("card.shape" to ShapeRole.Large))
        assertEquals(CardStyle(shape = ShapeRole.Large), CardStyle.brandOverride(shapeOnly))
        assertNull(CardStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("icon.size" to 24.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_a_fixed_shape_over_the_scale() {
        val brand = ComponentTokenOverrides(shapes = mapOf("card.shape" to ShapeRole.Large))
        val circle = ShapeSpec.Fixed(CircleShape)
        val styles = pantrixStyles(CardStyle.override(CardStyle(shape = circle, elevation = 0.dp)))
        assertEquals(
            CardStyle(shape = ShapeRole.Large, elevation = 2.dp),
            CardStyle.resolve(brand)
        )
        assertEquals(CardStyle(shape = circle, elevation = 0.dp), CardStyle.resolve(brand, styles))
    }
}
