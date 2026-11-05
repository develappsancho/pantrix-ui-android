package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.spinner.SpinnerStyle
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

/** A spinner's style: one size, 18dp, which density leaves alone and a brand can change. */
@RunWith(RobolectricTestRunner::class)
class SpinnerStyleTest {
    @Test
    fun a_spinner_is_18dp() {
        assertEquals(18.dp, SpinnerStyle.preset.size)
    }

    @Test
    fun a_merged_style_takes_a_size_the_other_sets_and_keeps_its_own_otherwise() {
        val base = SpinnerStyle(size = 18.dp)
        assertEquals(SpinnerStyle(size = 24.dp), base.merge(SpinnerStyle(size = 24.dp)))
        assertEquals(base, base.merge(SpinnerStyle()))
        assertSame(base, base.merge(null))
        assertEquals(Dp.Unspecified, SpinnerStyle().size)
    }

    @Test
    fun density_leaves_the_size_alone() {
        val style = SpinnerStyle(size = 18.dp)
        assertSame(style, style.scaled(1.5f))
    }

    @Test
    fun styles_of_the_same_size_are_equal_and_say_their_size() {
        assertEquals(SpinnerStyle(size = 18.dp), SpinnerStyle(size = 18.dp))
        assertEquals(SpinnerStyle(size = 18.dp).hashCode(), SpinnerStyle(size = 18.dp).hashCode())
        assertNotEquals(SpinnerStyle(size = 18.dp), SpinnerStyle(size = 24.dp))
        assertEquals("SpinnerStyle(size=${18.dp})", SpinnerStyle(size = 18.dp).toString())
    }

    @Test
    fun a_brand_s_token_becomes_a_style_and_without_it_there_is_none() {
        assertEquals(
            SpinnerStyle(size = 24.dp),
            SpinnerStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("spinner.size" to 24.dp)))
        )
        assertNull(SpinnerStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("icon.size" to 24.dp))))
    }
}
