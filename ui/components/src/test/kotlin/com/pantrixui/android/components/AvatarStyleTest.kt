package com.pantrixui.android.components

import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.avatar.AvatarStyle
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
import kotlin.test.assertTrue

/**
 * An avatar's style: its size, its corners and the shares its initials and its icon take of it, which density leaves
 * alone, and which a brand, a theme or a call can change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class AvatarStyleTest {
    /** A circle 40dp across, as a list's row a finger tall has it. */
    @Test
    fun an_avatar_is_a_circle_as_wide_as_a_row_has_it() {
        assertEquals(
            AvatarStyle(size = 40.dp, shape = ShapeRole.Full, initialsScale = 0.4f, iconScale = 0.6f),
            AvatarStyle.preset
        )
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        val base = AvatarStyle(size = 40.dp, shape = ShapeRole.Full, initialsScale = 0.4f, iconScale = 0.6f)
        assertEquals(
            AvatarStyle(size = 64.dp, shape = ShapeRole.Full, initialsScale = 0.4f, iconScale = 0.6f),
            base.merge(AvatarStyle(size = 64.dp))
        )
        assertEquals(
            AvatarStyle(size = 40.dp, shape = ShapeRole.Medium, initialsScale = 0.4f, iconScale = 0.6f),
            base.merge(AvatarStyle(shape = ShapeRole.Medium))
        )
        assertEquals(
            AvatarStyle(size = 40.dp, shape = ShapeRole.Full, initialsScale = 0.5f, iconScale = 0.6f),
            base.merge(AvatarStyle(initialsScale = 0.5f))
        )
        assertEquals(
            AvatarStyle(size = 40.dp, shape = ShapeRole.Full, initialsScale = 0.4f, iconScale = 0.7f),
            base.merge(AvatarStyle(iconScale = 0.7f))
        )
        assertEquals(base, base.merge(AvatarStyle()))
        assertSame(base, base.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        val unset = AvatarStyle()
        assertEquals(Dp.Unspecified to ShapeSpec.Unspecified, unset.size to unset.shape)
        assertTrue(unset.initialsScale.isNaN() && unset.iconScale.isNaN(), "a share is set in an empty style")
    }

    /** An avatar is a row's identity, and not the room around it: a denser row has the same avatar. */
    @Test
    fun density_leaves_the_style_alone() {
        val style = AvatarStyle.preset
        assertSame(style, style.scaled(1.5f))
        PantrixDensity.entries.forEach { density ->
            val resolved = AvatarStyle.resolve(density = density)
            assertEquals(style, resolved, "at $density")
        }
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val style = AvatarStyle(size = 40.dp, shape = ShapeRole.Full, initialsScale = 0.4f, iconScale = 0.6f)
        val same = AvatarStyle(size = 40.dp, shape = ShapeRole.Full, initialsScale = 0.4f, iconScale = 0.6f)
        assertEquals(style, same)
        assertEquals(style.hashCode(), same.hashCode())
        assertNotEquals(style, style.merge(AvatarStyle(size = 32.dp)))
        assertNotEquals(style, style.merge(AvatarStyle(shape = ShapeRole.Medium)))
        assertNotEquals(style, style.merge(AvatarStyle(initialsScale = 0.5f)))
        assertNotEquals(style, style.merge(AvatarStyle(iconScale = 0.5f)))
        assertNotEquals<Any>(style, ShapeRole.Full)
        assertEquals("AvatarStyle(size=${40.dp}, shape=Full, initialsScale=0.4, iconScale=0.6)", style.toString())
    }

    /** An unset share is not a number, which is equal to nothing by `==`: two empty styles are still the same style. */
    @Test
    fun styles_that_set_no_share_are_equal_too() {
        assertEquals(AvatarStyle(), AvatarStyle())
        assertEquals(AvatarStyle().hashCode(), AvatarStyle().hashCode())
        assertEquals(AvatarStyle(size = 40.dp), AvatarStyle(size = 40.dp))
        assertNotEquals(AvatarStyle(), AvatarStyle(initialsScale = 0.4f))
        assertNotEquals(AvatarStyle(), AvatarStyle(iconScale = 0.6f))
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("avatar.shape" to ShapeRole.Large),
            dimensions = mapOf("avatar.size" to 48.dp)
        )
        assertEquals(AvatarStyle(size = 48.dp, shape = ShapeRole.Large), AvatarStyle.brandOverride(brand))
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val sizeOnly = ComponentTokenOverrides(dimensions = mapOf("avatar.size" to 48.dp))
        assertEquals(AvatarStyle(size = 48.dp), AvatarStyle.brandOverride(sizeOnly))
        assertNull(AvatarStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("icon.size" to 24.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_a_fixed_shape_over_the_scale() {
        val brand = ComponentTokenOverrides(shapes = mapOf("avatar.shape" to ShapeRole.Large))
        val square = ShapeSpec.Fixed(RectangleShape)
        assertEquals(
            AvatarStyle(size = 40.dp, shape = ShapeRole.Large, initialsScale = 0.4f, iconScale = 0.6f),
            AvatarStyle.resolve(brand)
        )
        val shares = pantrixStyles(AvatarStyle.override(AvatarStyle(initialsScale = 0.5f)))
        assertEquals(
            AvatarStyle(size = 40.dp, shape = ShapeRole.Large, initialsScale = 0.5f, iconScale = 0.6f),
            AvatarStyle.resolve(brand, shares)
        )
        val squared = pantrixStyles(AvatarStyle.override(AvatarStyle(initialsScale = 0.5f, shape = square)))
        assertEquals(
            AvatarStyle(size = 40.dp, shape = square, initialsScale = 0.5f, iconScale = 0.6f),
            AvatarStyle.resolve(brand, squared)
        )
    }
}
