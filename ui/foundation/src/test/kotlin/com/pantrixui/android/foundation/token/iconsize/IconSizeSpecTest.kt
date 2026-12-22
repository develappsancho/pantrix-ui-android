package com.pantrixui.android.foundation.token.iconsize

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

/**
 * The icon size scale and how a style asks for a step of it: a role is read on the theme's scale, a fixed size stays
 * what it is, and an unset size leaves the field to the style underneath.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class IconSizeSpecTest {
    @Test
    fun pantrix_s_own_scale_steps_from_12dp_to_24dp() {
        val own = PantrixIconSizes()
        assertEquals(listOf(12.dp, 14.dp, 16.dp, 20.dp, 24.dp), listOf(own.xs, own.sm, own.md, own.lg, own.xl))
    }

    @Test
    fun each_role_is_its_step_of_the_scale_it_is_read_on() {
        val sizes = PantrixIconSizes(xs = 11.dp, sm = 13.dp, md = 17.dp, lg = 21.dp, xl = 27.dp)
        assertEquals(
            listOf(11.dp, 13.dp, 17.dp, 21.dp, 27.dp),
            IconSizeRole.entries.map { it.resolve(sizes) }
        )
    }

    @Test
    fun a_fixed_size_is_the_same_on_every_scale_and_an_unset_one_is_none() {
        val fixed = IconSizeSpec.Fixed(30.dp)
        assertEquals(30.dp, fixed.resolve(PantrixIconSizes()))
        assertEquals(30.dp, fixed.resolve(PantrixIconSizes(xl = 40.dp)))
        assertEquals(Dp.Unspecified, IconSizeSpec.Unspecified.resolve(PantrixIconSizes()))
    }

    @Test
    fun an_unset_size_takes_the_other_and_a_set_one_keeps_its_own() {
        assertEquals(IconSizeRole.Large, IconSizeSpec.Unspecified.takeOrElse { IconSizeRole.Large })
        assertEquals(IconSizeRole.Small, IconSizeRole.Small.takeOrElse { IconSizeRole.Large })
        assertEquals(IconSizeSpec.Fixed(18.dp), IconSizeSpec.Fixed(18.dp).takeOrElse { IconSizeRole.Large })
    }

    @Test
    fun fixed_sizes_of_the_same_size_are_equal_and_say_their_size() {
        assertEquals(IconSizeSpec.Fixed(18.dp), IconSizeSpec.Fixed(18.dp))
        assertEquals(IconSizeSpec.Fixed(18.dp).hashCode(), IconSizeSpec.Fixed(18.dp).hashCode())
        assertNotEquals(IconSizeSpec.Fixed(18.dp), IconSizeSpec.Fixed(20.dp))
        assertNotEquals<IconSizeSpec>(IconSizeSpec.Fixed(16.dp), IconSizeRole.Medium)
        assertEquals("IconSizeSpec.Fixed(${18.dp})", IconSizeSpec.Fixed(18.dp).toString())
    }

    @Test
    fun a_size_is_read_on_the_scale_of_the_theme_it_is_drawn_in() = runComposeUiTest {
        var own: Dp? = null
        var larger: Dp? = null
        setContent {
            own = IconSizeRole.Large.toDp()
            PantrixTheme(iconSizes = PantrixIconSizes(lg = 26.dp)) { larger = IconSizeRole.Large.toDp() }
        }
        waitForIdle()
        assertEquals(20.dp, own)
        assertEquals(26.dp, larger)
    }

    @Test
    fun a_brand_s_icon_size_is_a_fixed_size_and_one_it_does_not_set_is_unset() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("icon.size" to 22.dp))
        assertEquals(IconSizeSpec.Fixed(22.dp), brand.iconSize("icon.size"))
        assertEquals(IconSizeSpec.Unspecified, brand.iconSize("tag.iconSize"))
    }
}
