package com.pantrixui.android.components

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.checkbox.CheckboxStyle
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.pantrixStyles
import com.pantrixui.android.foundation.token.typography.TypeRole
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

/**
 * A checkbox's style: its box's size, corners and edge, which density leaves alone, and which a brand, a theme or a
 * call can change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class CheckboxStyleTest {
    /**
     * A square with the small step of the shape scale for its corners: a circle is a radio button, and would say that
     * only one of the boxes can be chosen.
     */
    @Test
    fun the_box_is_a_rounded_square() {
        assertEquals(CheckboxStyle(size = 18.dp, shape = ShapeRole.Small, strokeWidth = 2.dp), CheckboxStyle.preset)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        val base = CheckboxStyle(size = 18.dp, shape = ShapeRole.ExtraSmall, strokeWidth = 2.dp)
        assertEquals(
            CheckboxStyle(size = 24.dp, shape = ShapeRole.ExtraSmall, strokeWidth = 2.dp),
            base.merge(CheckboxStyle(size = 24.dp))
        )
        assertEquals(
            CheckboxStyle(size = 18.dp, shape = ShapeRole.Small, strokeWidth = 2.dp),
            base.merge(CheckboxStyle(shape = ShapeRole.Small))
        )
        assertEquals(
            CheckboxStyle(size = 18.dp, shape = ShapeRole.ExtraSmall, strokeWidth = 1.dp),
            base.merge(CheckboxStyle(strokeWidth = 1.dp))
        )
        val words = CheckboxStyle(
            checkStrokeWidth = 1.5.dp,
            labelRole = TypeRole.Footnote,
            labelWeight = FontWeight.Bold,
            supportingRole = TypeRole.Caption
        )
        assertEquals(
            CheckboxStyle(
                size = 18.dp,
                shape = ShapeRole.ExtraSmall,
                strokeWidth = 2.dp,
                checkStrokeWidth = 1.5.dp,
                labelRole = TypeRole.Footnote,
                labelWeight = FontWeight.Bold,
                supportingRole = TypeRole.Caption
            ),
            base.merge(words)
        )
        assertEquals(base.merge(words), base.merge(words).merge(CheckboxStyle()))
        assertEquals(base, base.merge(CheckboxStyle()))
        assertSame(base, base.merge(null))
        assertEquals(Dp.Unspecified to ShapeSpec.Unspecified, CheckboxStyle().size to CheckboxStyle().shape)
    }

    /** A box, its corners and its edge are not air: a denser screen has the same box, with less room around it. */
    @Test
    fun density_leaves_the_style_alone() {
        val style = CheckboxStyle.preset
        assertSame(style, style.scaled(1.5f))
        PantrixDensity.entries.forEach { density ->
            val resolved = CheckboxStyle.resolve(density = density)
            assertEquals(style, resolved, "at $density")
        }
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val style = CheckboxStyle(size = 18.dp, shape = ShapeRole.ExtraSmall, strokeWidth = 2.dp)
        val same = CheckboxStyle(size = 18.dp, shape = ShapeRole.ExtraSmall, strokeWidth = 2.dp)
        assertEquals(style, same)
        assertEquals(style.hashCode(), same.hashCode())
        assertNotEquals(style, CheckboxStyle(size = 20.dp, shape = ShapeRole.ExtraSmall, strokeWidth = 2.dp))
        assertNotEquals(style, CheckboxStyle(size = 18.dp, shape = ShapeRole.Small, strokeWidth = 2.dp))
        assertNotEquals(style, CheckboxStyle(size = 18.dp, shape = ShapeRole.ExtraSmall, strokeWidth = 1.dp))
        listOf(
            CheckboxStyle(checkStrokeWidth = 1.5.dp),
            CheckboxStyle(labelRole = TypeRole.Footnote),
            CheckboxStyle(labelWeight = FontWeight.Bold),
            CheckboxStyle(supportingRole = TypeRole.Caption)
        ).forEach { change ->
            assertNotEquals(style, style.merge(change), "after $change")
            assertNotEquals(style.hashCode(), style.merge(change).hashCode(), "the hash after $change")
        }
        assertNotEquals<Any>(style, ShapeRole.ExtraSmall)
        assertEquals(
            "CheckboxStyle(size=${18.dp}, shape=ExtraSmall, strokeWidth=${2.dp}, checkStrokeWidth=${Dp.Unspecified}, " +
                "labelRole=null, labelWeight=null, supportingRole=null)",
            style.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("checkbox.shape" to ShapeRole.Small),
            dimensions = mapOf("checkbox.size" to 20.dp, "checkbox.strokeWidth" to 1.dp)
        )
        assertEquals(
            CheckboxStyle(size = 20.dp, shape = ShapeRole.Small, strokeWidth = 1.dp),
            CheckboxStyle.brandOverride(brand)
        )
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val shapeOnly = ComponentTokenOverrides(shapes = mapOf("checkbox.shape" to ShapeRole.Small))
        assertEquals(CheckboxStyle(shape = ShapeRole.Small), CheckboxStyle.brandOverride(shapeOnly))
        assertNull(CheckboxStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("icon.size" to 24.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_a_fixed_shape_over_the_scale() {
        val brand = ComponentTokenOverrides(shapes = mapOf("checkbox.shape" to ShapeRole.Medium))
        val circle = ShapeSpec.Fixed(CircleShape)
        assertEquals(
            CheckboxStyle(size = 18.dp, shape = ShapeRole.Medium, strokeWidth = 2.dp),
            CheckboxStyle.resolve(brand)
        )
        val thin = pantrixStyles(CheckboxStyle.override(CheckboxStyle(strokeWidth = 1.dp)))
        assertEquals(
            CheckboxStyle(size = 18.dp, shape = ShapeRole.Medium, strokeWidth = 1.dp),
            CheckboxStyle.resolve(brand, thin)
        )
        val round = pantrixStyles(CheckboxStyle.override(CheckboxStyle(strokeWidth = 1.dp, shape = circle)))
        assertEquals(
            CheckboxStyle(size = 18.dp, shape = circle, strokeWidth = 1.dp),
            CheckboxStyle.resolve(brand, round)
        )
    }
}
