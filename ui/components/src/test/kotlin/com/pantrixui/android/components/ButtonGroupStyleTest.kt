package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.ButtonStyle
import com.pantrixui.android.components.elements.buttongroup.ButtonGroupStyle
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
 * A button group's style: the shape of the group, the line between two attached buttons and the room between two that
 * are apart, of which density scales the room and leaves the rest, and which a brand, a theme or a call can change one
 * at a time.
 */
@RunWith(RobolectricTestRunner::class)
class ButtonGroupStyleTest {
    /** A hairline between the buttons, and a finger's gap between buttons apart. */
    @Test
    fun the_group_is_a_pill_as_the_button_is_one() {
        assertEquals(ButtonGroupStyle(ShapeRole.Full, 1.dp, 8.dp), ButtonGroupStyle.preset)
    }

    /** A group and a button beside it have the same corners: buttons set apart in a group are buttons like any. */
    @Test
    fun the_group_s_shape_is_the_button_s_own() {
        assertEquals(ButtonStyle.preset.shape, ButtonGroupStyle.preset.shape)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        assertEquals(BASE.with(shape = ShapeRole.Large), BASE.merge(ButtonGroupStyle(shape = ShapeRole.Large)))
        assertEquals(BASE.with(dividerWidth = 2.dp), BASE.merge(ButtonGroupStyle(dividerWidth = 2.dp)))
        assertEquals(BASE.with(gap = 12.dp), BASE.merge(ButtonGroupStyle(gap = 12.dp)))
        assertEquals(BASE, BASE.merge(ButtonGroupStyle()))
        assertSame(BASE, BASE.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        val unset = ButtonGroupStyle()
        assertEquals(ShapeSpec.Unspecified, unset.shape)
        assertEquals(listOf(Dp.Unspecified, Dp.Unspecified), listOf(unset.dividerWidth, unset.gap))
    }

    /** The gap is air. A line and a shape are marks, and a denser screen has the same ones. */
    @Test
    fun density_scales_the_gap_and_leaves_the_line_and_the_shape() {
        assertSame(BASE, BASE.scaled(1f))
        assertEquals(ButtonGroupStyle(ShapeRole.Full, 1.dp, 12.dp), BASE.scaled(1.5f))
        PantrixDensity.entries.forEach { density ->
            val resolved = ButtonGroupStyle.resolve(density = density)
            assertEquals(BASE.scaled(density.scale), resolved, "at $density")
        }
    }

    /** A style that sets one field is still a style that sets one field after it is scaled. */
    @Test
    fun what_a_style_does_not_set_stays_unset_when_it_is_scaled() {
        val partial = ButtonGroupStyle(gap = 4.dp).scaled(1.5f)
        assertEquals(ButtonGroupStyle(gap = 6.dp), partial)
        assertEquals(ShapeSpec.Unspecified, partial.shape)
        assertEquals(Dp.Unspecified, partial.dividerWidth)
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val same = ButtonGroupStyle(ShapeRole.Full, 1.dp, 8.dp)
        assertEquals(BASE, same)
        assertEquals(BASE.hashCode(), same.hashCode())
        assertNotEquals(BASE, BASE.with(shape = ShapeRole.Medium))
        assertNotEquals(BASE, BASE.with(dividerWidth = 2.dp))
        assertNotEquals(BASE, BASE.with(gap = 6.dp))
        assertNotEquals<Any>(BASE, 8.dp)
        assertEquals("ButtonGroupStyle(shape=Full, dividerWidth=${1.dp}, gap=${8.dp})", BASE.toString())
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("buttonGroup.shape" to ShapeRole.Small),
            dimensions = mapOf("buttonGroup.dividerWidth" to 2.dp, "buttonGroup.gap" to 10.dp)
        )
        assertEquals(ButtonGroupStyle(ShapeRole.Small, 2.dp, 10.dp), ButtonGroupStyle.brandOverride(brand))
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val gapOnly = ComponentTokenOverrides(dimensions = mapOf("buttonGroup.gap" to 4.dp))
        assertEquals(ButtonGroupStyle(gap = 4.dp), ButtonGroupStyle.brandOverride(gapOnly))
        // The button's tokens are the button's: a group does not take them for its own.
        val buttonOnly = ComponentTokenOverrides(shapes = mapOf("button.shape" to ShapeRole.Small))
        assertNull(ButtonGroupStyle.brandOverride(buttonOnly))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_the_density_over_both() {
        val brand = ComponentTokenOverrides(shapes = mapOf("buttonGroup.shape" to ShapeRole.Small))
        val styles = pantrixStyles(ButtonGroupStyle.override(ButtonGroupStyle(dividerWidth = 2.dp, gap = 12.dp)))
        assertEquals(BASE.with(shape = ShapeRole.Small), ButtonGroupStyle.resolve(brand))
        val themed = BASE.with(shape = ShapeRole.Small, dividerWidth = 2.dp, gap = 12.dp)
        assertEquals(themed, ButtonGroupStyle.resolve(brand, styles))
        assertEquals(
            themed.scaled(PantrixDensity.Spacious.scale),
            ButtonGroupStyle.resolve(brand, styles, PantrixDensity.Spacious)
        )
    }
}

/** [this] with the fields given, and its own for the rest. */
private fun ButtonGroupStyle.with(
    shape: ShapeSpec = this.shape,
    dividerWidth: Dp = this.dividerWidth,
    gap: Dp = this.gap
): ButtonGroupStyle = ButtonGroupStyle(shape, dividerWidth, gap)

/** The preset: a pill, as Material's buttons are. */
private val BASE = ButtonGroupStyle(shape = ShapeRole.Full, dividerWidth = 1.dp, gap = 8.dp)
