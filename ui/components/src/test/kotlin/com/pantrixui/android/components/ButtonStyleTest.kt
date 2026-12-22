package com.pantrixui.android.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.ButtonSizeStyle
import com.pantrixui.android.components.elements.button.ButtonStyle
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.buttonColors
import com.pantrixui.android.components.elements.divider.DividerDash
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.typography.TypeRole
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
        val base = ButtonSizeStyle(height = 40.dp, horizontalPadding = 16.dp, iconSize = IconSizeRole.ExtraLarge)
        val merged = base.merge(ButtonSizeStyle(horizontalPadding = 32.dp))
        assertEquals(
            ButtonSizeStyle(height = 40.dp, horizontalPadding = 32.dp, iconSize = IconSizeRole.ExtraLarge),
            merged
        )
        assertSame(base, base.merge(null))
        val typed = base.merge(ButtonSizeStyle(labelRole = TypeRole.Body, labelWeight = FontWeight.Bold))
        assertEquals(TypeRole.Body to FontWeight.Bold, typed.labelRole to typed.labelWeight, "the label's type")
        assertEquals(typed, typed.merge(ButtonSizeStyle()), "a size that sets no type keeps the label's")
    }

    @Test
    fun density_scales_a_size_s_height_and_padding_but_not_its_icon_or_its_label() {
        val size = ButtonSizeStyle(
            height = 40.dp,
            horizontalPadding = 16.dp,
            iconSize = IconSizeRole.ExtraLarge,
            labelRole = TypeRole.Label,
            labelWeight = FontWeight.Bold
        )
        assertEquals(
            ButtonSizeStyle(
                height = 50.dp,
                horizontalPadding = 20.dp,
                iconSize = IconSizeRole.ExtraLarge,
                labelRole = TypeRole.Label,
                labelWeight = FontWeight.Bold
            ),
            size.scaled(1.25f)
        )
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

    /** A dash the other style sets is taken, one it leaves out keeps the base's, and density leaves it as it is. */
    @Test
    fun a_merged_style_takes_a_dash_the_other_sets_and_density_keeps_it() {
        val dash = DividerDash(dash = 4.dp, gap = 3.dp)
        val base = ButtonStyle.preset
        assertEquals(null, base.borderDash, "solid on every platform")
        val dashed = base.merge(ButtonStyle(borderDash = dash))
        assertEquals(dash, dashed.borderDash)
        assertEquals(dash, dashed.merge(ButtonStyle(shape = ShapeRole.Small)).borderDash)
        assertEquals(dash, dashed.scaled(1.5f).borderDash)
        assertNotEquals(base, dashed)
        assertNotEquals(base.hashCode(), dashed.hashCode())
        assertTrue("borderDash=$dash" in dashed.toString(), dashed.toString())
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
     * and 4dp, so the larger the button, the less of it its icon takes. The label takes a step of the type scale for
     * each, from the caption up to the callout, in the label's own weight.
     */
    @Test
    fun the_five_sizes_step_by_8dp_in_height_and_by_4dp_in_padding_and_icon() {
        val preset = ButtonStyle.preset
        assertEquals(
            listOf(
                size(24.dp, 8.dp, IconSizeRole.Medium, TypeRole.Caption),
                size(32.dp, 12.dp, IconSizeRole.Large, TypeRole.Footnote),
                size(40.dp, 16.dp, IconSizeRole.ExtraLarge, TypeRole.Label),
                size(48.dp, 20.dp, IconSizeSpec.Fixed(28.dp), TypeRole.Body),
                size(56.dp, 24.dp, IconSizeSpec.Fixed(32.dp), TypeRole.Callout)
            ),
            listOf(preset.extraSmall, preset.small, preset.medium, preset.large, preset.extraLarge)
        )
        assertTrue(listOf(preset.extraSmall, preset.medium, preset.extraLarge).all { it.labelWeight == null })
    }

    private fun size(height: Dp, padding: Dp, icon: IconSizeSpec, label: TypeRole) =
        ButtonSizeStyle(height = height, horizontalPadding = padding, iconSize = icon, labelRole = label)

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
        val medium = ButtonSizeStyle(height = 40.dp, horizontalPadding = 16.dp, iconSize = IconSizeRole.ExtraLarge)
        val text = ButtonStyle(shape = ShapeRole.Medium, pressedScale = 0.5f, medium = medium).toString()
        assertTrue(text.startsWith("ButtonStyle("), text)
        listOf("shape=", "pressedScale=0.5", "extraSmall=", "small=", "large=", "extraLarge=", "medium=$medium")
            .forEach { field -> assertTrue(field in text, "$field is missing from $text") }
        assertEquals(
            "ButtonSizeStyle(height=${40.dp}, horizontalPadding=${16.dp}, iconSize=${IconSizeRole.ExtraLarge}, " +
                "labelRole=null, labelWeight=null)",
            "$medium"
        )
        assertNotEquals(ButtonSizeStyle(labelRole = TypeRole.Body), ButtonSizeStyle(labelRole = TypeRole.Label))
        assertNotEquals(ButtonSizeStyle(labelWeight = FontWeight.Bold), ButtonSizeStyle())
        assertNotEquals(
            ButtonSizeStyle(labelWeight = FontWeight.Bold).hashCode(),
            ButtonSizeStyle(labelWeight = FontWeight.Black).hashCode()
        )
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
        assertEquals(24.dp, style.large.iconSize.onOwnScale)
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
