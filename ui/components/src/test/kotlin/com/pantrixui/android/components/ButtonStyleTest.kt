package com.pantrixui.android.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.ButtonSizeStyle
import com.pantrixui.android.components.elements.button.ButtonStyle
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.buttonColors
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * A button's style: a partial style changes only what it sets, density scales the air and nothing else, the shape is a
 * pill that is not shrunk by a press, and a brand's tokens become a style.
 */
@RunWith(RobolectricTestRunner::class)
class ButtonStyleTest {
    @Test
    fun a_merged_size_takes_what_the_other_sets_and_keeps_the_rest() {
        val base = ButtonSizeStyle(height = 40.dp, horizontalPadding = 16.dp, iconSize = 24.dp)
        val merged = base.merge(ButtonSizeStyle(horizontalPadding = 32.dp))
        assertEquals(ButtonSizeStyle(height = 40.dp, horizontalPadding = 32.dp, iconSize = 24.dp), merged)
        assertSame(base, base.merge(null))
    }

    @Test
    fun density_scales_a_size_s_height_and_padding_but_not_its_icon() {
        val size = ButtonSizeStyle(height = 40.dp, horizontalPadding = 16.dp, iconSize = 24.dp)
        assertEquals(ButtonSizeStyle(height = 50.dp, horizontalPadding = 20.dp, iconSize = 24.dp), size.scaled(1.25f))
        assertSame(size, size.scaled(1f))
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        val base = ButtonStyle.preset.merge(ButtonStyle(shape = ShapeRole.Medium, pressedScale = 0.97f))
        val merged = base.merge(ButtonStyle(large = ButtonSizeStyle(horizontalPadding = 32.dp)))
        assertEquals(base.shape, merged.shape)
        assertEquals(base.pressedScale, merged.pressedScale, "a style that sets no pressed scale keeps the base's")
        assertEquals(32.dp, merged.large.horizontalPadding)
        assertEquals(base.large.height, merged.large.height)
        assertEquals(base.medium, merged.medium)
        assertSame(base, base.merge(null))
    }

    @Test
    fun a_merged_style_takes_a_shape_and_a_pressed_scale_the_other_sets() {
        val merged = ButtonStyle.preset.merge(
            ButtonStyle(shape = ShapeRole.Small, pressedScale = 0.9f)
        )
        assertEquals(ShapeRole.Small, merged.shape)
        assertEquals(0.9f, merged.pressedScale)
    }

    @Test
    fun density_scales_every_size_but_not_the_shape_or_the_press() {
        val style = ButtonStyle.preset
        val scaled = style.scaled(1.5f)
        assertEquals(style.shape, scaled.shape)
        assertEquals(style.pressedScale, scaled.pressedScale)
        assertEquals(style.extraSmall.scaled(1.5f), scaled.extraSmall)
        assertEquals(style.small.scaled(1.5f), scaled.small)
        assertEquals(style.medium.scaled(1.5f), scaled.medium)
        assertEquals(style.large.scaled(1.5f), scaled.large)
        assertEquals(style.extraLarge.scaled(1.5f), scaled.extraLarge)
        assertSame(style, style.scaled(1f))
    }

    /**
     * Five sizes: the height steps by 8dp, and the padding and the icon by 4dp. An icon is half its button's height
     * and 4dp, so the larger the button, the less of it its icon takes.
     */
    @Test
    fun the_five_sizes_step_by_8dp_in_height_and_by_4dp_in_padding_and_icon() {
        val preset = ButtonStyle.preset
        assertEquals(
            listOf(
                ButtonSizeStyle(height = 24.dp, horizontalPadding = 8.dp, iconSize = 16.dp),
                ButtonSizeStyle(height = 32.dp, horizontalPadding = 12.dp, iconSize = 20.dp),
                ButtonSizeStyle(height = 40.dp, horizontalPadding = 16.dp, iconSize = 24.dp),
                ButtonSizeStyle(height = 48.dp, horizontalPadding = 20.dp, iconSize = 28.dp),
                ButtonSizeStyle(height = 56.dp, horizontalPadding = 24.dp, iconSize = 32.dp)
            ),
            listOf(preset.extraSmall, preset.small, preset.medium, preset.large, preset.extraLarge)
        )
    }

    @Test
    fun the_button_is_a_pill_that_a_press_does_not_shrink() {
        val preset = ButtonStyle.preset
        assertEquals(ShapeRole.Full to 1f, preset.shape to preset.pressedScale)
    }

    @Test
    fun styles_with_the_same_values_are_equal_even_without_a_pressed_scale() {
        assertEquals(ButtonStyle(), ButtonStyle(), "an unset pressed scale is NaN, and must still equal itself")
        assertEquals(ButtonStyle().hashCode(), ButtonStyle().hashCode())
        val preset = ButtonStyle.preset
        assertEquals(preset, preset.merge(ButtonStyle()))
        assertEquals(preset.hashCode(), preset.merge(ButtonStyle()).hashCode())
        assertNotEquals(ButtonStyle(pressedScale = 0.9f), ButtonStyle(pressedScale = 0.95f))
        assertNotEquals(ButtonSizeStyle(height = 40.dp), ButtonSizeStyle(height = 48.dp))
        assertNotEquals<Any>(ButtonStyle(), ButtonSizeStyle())
    }

    @Test
    fun a_style_names_every_field_it_holds() {
        val medium = ButtonSizeStyle(height = 40.dp, horizontalPadding = 16.dp, iconSize = 24.dp)
        val text = ButtonStyle(shape = ShapeRole.Medium, pressedScale = 0.5f, medium = medium).toString()
        assertTrue(text.startsWith("ButtonStyle("), text)
        listOf("shape=", "pressedScale=0.5", "extraSmall=", "small=", "large=", "extraLarge=", "medium=$medium")
            .forEach { field -> assertTrue(field in text, "$field is missing from $text") }
        assertEquals("ButtonSizeStyle(height=${40.dp}, horizontalPadding=${16.dp}, iconSize=${24.dp})", "$medium")
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val tokens = ComponentTokenOverrides(
            shapes = mapOf("button.shape" to ShapeRole.Small),
            dimensions = mapOf("button.size.medium.height" to 44.dp, "button.size.large.iconSize" to 24.dp)
        )
        val style = assertNotNull(ButtonStyle.brandOverride(tokens))
        assertEquals(ShapeRole.Small, style.shape)
        assertEquals(44.dp, style.medium.height)
        assertEquals(Dp.Unspecified, style.medium.horizontalPadding)
        assertEquals(24.dp, style.large.iconSize)
        assertTrue(style.pressedScale.isNaN(), "tokens carry no pressed scale")
        assertNull(ButtonStyle.brandOverride(ComponentTokenOverrides.None))
        assertNull(ButtonStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("icon.size" to 20.dp))))
    }

    @Test
    fun a_role_s_button_colours_follow_the_variant_s_prominence() {
        val role = PantrixColors.Light.success
        assertEquals(ButtonColors(container = role.color, content = role.onColor), role.buttonColors())
        assertEquals(role.buttonColors(ButtonVariant.Solid), role.buttonColors(ButtonVariant.Destructive))
        assertEquals(
            ButtonColors(container = role.container, content = role.onContainer),
            role.buttonColors(ButtonVariant.Soft)
        )
        assertEquals(
            ButtonColors(container = role.container, content = role.onContainer, border = role.color),
            role.buttonColors(ButtonVariant.Subtle)
        )
        assertEquals(
            ButtonColors(container = Color.Transparent, content = role.color, border = role.color),
            role.buttonColors(ButtonVariant.Outline)
        )
        assertEquals(
            ButtonColors(container = Color.Transparent, content = role.color),
            role.buttonColors(ButtonVariant.Text)
        )
    }
}
