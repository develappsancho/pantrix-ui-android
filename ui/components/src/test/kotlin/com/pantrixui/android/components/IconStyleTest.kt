package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.icon.IconStyle
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

/** An icon's style: one size, 24dp, which density leaves alone and a brand can change. */
@RunWith(RobolectricTestRunner::class)
class IconStyleTest {
    @Test
    fun an_icon_is_24dp() {
        assertEquals(24.dp, IconStyle.preset.size)
    }

    @Test
    fun a_merged_style_takes_a_size_the_other_sets_and_keeps_its_own_otherwise() {
        val base = IconStyle(size = 24.dp)
        assertEquals(IconStyle(size = 20.dp), base.merge(IconStyle(size = 20.dp)))
        assertEquals(base, base.merge(IconStyle()))
        assertSame(base, base.merge(null))
        assertEquals(Dp.Unspecified, IconStyle().size)
    }

    @Test
    fun density_leaves_the_size_alone() {
        val style = IconStyle(size = 24.dp)
        assertSame(style, style.scaled(1.5f))
    }

    @Test
    fun styles_of_the_same_size_are_equal_and_say_their_size() {
        assertEquals(IconStyle(size = 24.dp), IconStyle(size = 24.dp))
        assertEquals(IconStyle(size = 24.dp).hashCode(), IconStyle(size = 24.dp).hashCode())
        assertNotEquals(IconStyle(size = 24.dp), IconStyle(size = 20.dp))
        assertEquals("IconStyle(size=${24.dp})", IconStyle(size = 24.dp).toString())
    }

    @Test
    fun a_brand_s_token_becomes_a_style_and_without_it_there_is_none() {
        assertEquals(
            IconStyle(size = 20.dp),
            IconStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("icon.size" to 20.dp)))
        )
        assertNull(IconStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("spinner.size" to 20.dp))))
    }
}
