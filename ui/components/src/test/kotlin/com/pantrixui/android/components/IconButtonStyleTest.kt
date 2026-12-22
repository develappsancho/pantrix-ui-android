package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonSizeStyle
import com.pantrixui.android.components.elements.button.ButtonStyle
import com.pantrixui.android.components.elements.iconbutton.IconButtonSizeStyle
import com.pantrixui.android.components.elements.iconbutton.IconButtonStyle
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.iconbutton.asIconButtonStyle
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.ProvidePantrixStyles
import com.pantrixui.android.foundation.token.style.pantrixStyles
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

/**
 * An icon button's own geometry, apart from a text button's: how large it is at each size and how large its icon, a
 * step of the icon size scale up to its largest and a fixed size past it.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class IconButtonStyleTest {
    @Test
    fun the_preset_is_five_sizes() {
        assertEquals(PRESET, IconButtonStyle.preset, "the icon button")
    }

    @Test
    fun an_icon_is_a_step_of_the_scale_up_to_the_largest_and_fixed_past_it() {
        assertEquals(
            listOf(IconSizeRole.Medium, IconSizeRole.Large, IconSizeRole.ExtraLarge),
            listOf(PRESET.extraSmall.iconSize, PRESET.small.iconSize, PRESET.medium.iconSize)
        )
        assertEquals(IconSizeSpec.Fixed(28.dp), PRESET.large.iconSize)
        assertEquals(IconSizeSpec.Fixed(32.dp), PRESET.extraLarge.iconSize)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        val merged = PRESET.merge(IconButtonStyle(small = IconButtonSizeStyle(iconSize = IconSizeRole.Medium)))
        assertEquals(IconButtonSizeStyle(size = 32.dp, iconSize = IconSizeRole.Medium), merged.small)
        assertEquals(PRESET.medium, merged.medium)
        assertSame(PRESET, PRESET.merge(null))
        assertEquals(IconSizeSpec.Unspecified, IconButtonSizeStyle().iconSize)
    }

    @Test
    fun density_scales_the_button_and_leaves_its_icon() {
        val scaled = PRESET.scaled(1.5f)
        assertEquals(IconButtonSizeStyle(size = 60.dp, iconSize = IconSizeRole.ExtraLarge), scaled.medium)
        assertSame(PRESET, PRESET.scaled(1f))
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val same = IconButtonStyle(medium = IconButtonSizeStyle(size = 40.dp, iconSize = IconSizeRole.ExtraLarge))
        assertEquals(
            same,
            IconButtonStyle(medium = IconButtonSizeStyle(size = 40.dp, iconSize = IconSizeRole.ExtraLarge))
        )
        assertEquals(same.hashCode(), IconButtonStyle(medium = same.medium).hashCode())
        assertNotEquals(
            same,
            IconButtonStyle(medium = IconButtonSizeStyle(size = 40.dp, iconSize = IconSizeRole.Large))
        )
        assertEquals("IconButtonSizeStyle(size=${40.dp}, iconSize=ExtraLarge)", same.medium.toString())
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            dimensions = mapOf("iconButton.size.small.size" to 36.dp, "iconButton.size.small.iconSize" to 18.dp)
        )
        assertEquals(
            IconButtonStyle(small = IconButtonSizeStyle(size = 36.dp, iconSize = IconSizeSpec.Fixed(18.dp))),
            IconButtonStyle.brandOverride(brand)
        )
        assertNull(IconButtonStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("button.x" to 1.dp))))
    }

    @Test
    fun an_icon_button_among_text_buttons_takes_their_height_and_icon_size() {
        val buttons = ButtonStyle(small = ButtonSizeStyle(height = 36.dp, iconSize = IconSizeRole.Small))
        assertEquals(
            IconButtonSizeStyle(size = 36.dp, iconSize = IconSizeRole.Small),
            buttons.asIconButtonStyle().small
        )
    }

    @Test
    fun a_theme_sizes_its_icon_buttons_apart_from_its_text_buttons() = runComposeUiTest {
        setContent {
            TestTheme {
                ProvidePantrixStyles(
                    pantrixStyles(
                        IconButtonStyle.override(IconButtonStyle(medium = IconButtonSizeStyle(size = 52.dp))),
                        ButtonStyle.override(ButtonStyle(medium = ButtonSizeStyle(height = 30.dp)))
                    )
                ) {
                    Column {
                        PantrixIconButton(
                            imageVector = PantrixIcons.Check,
                            contentDescription = "Confirm",
                            onClick = {},
                            size = ButtonSize.Medium
                        )
                    }
                }
            }
        }
        onNodeWithContentDescription("Confirm").assertWidthIsEqualTo(52.dp).assertHeightIsEqualTo(52.dp)
    }
}

private val PRESET = IconButtonStyle(
    extraSmall = IconButtonSizeStyle(size = 24.dp, iconSize = IconSizeRole.Medium),
    small = IconButtonSizeStyle(size = 32.dp, iconSize = IconSizeRole.Large),
    medium = IconButtonSizeStyle(size = 40.dp, iconSize = IconSizeRole.ExtraLarge),
    large = IconButtonSizeStyle(size = 48.dp, iconSize = IconSizeSpec.Fixed(28.dp)),
    extraLarge = IconButtonSizeStyle(size = 56.dp, iconSize = IconSizeSpec.Fixed(32.dp))
)
