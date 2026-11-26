package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.overlay.snackbar.SnackbarPlacement
import com.pantrixui.android.components.overlay.snackbar.SnackbarStyle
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
 * A snackbar's style: a partial style changes only what it sets, density scales the height and the margin, the preset
 * sits in the middle of the bottom edge, and a brand's tokens become a style.
 */
@RunWith(RobolectricTestRunner::class)
class SnackbarStyleTest {
    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        val base = SnackbarStyle.preset
        val merged = base.merge(SnackbarStyle(placement = SnackbarPlacement.BottomStart, margin = 24.dp))
        assertEquals(SnackbarPlacement.BottomStart, merged.placement)
        assertEquals(24.dp, merged.margin)
        assertEquals(base.shape, merged.shape)
        assertEquals(base.maxWidth, merged.maxWidth)
        assertEquals(base.minHeight, merged.minHeight)
        assertEquals(base.elevation, merged.elevation)
        assertEquals(base.placement, base.merge(SnackbarStyle(elevation = 2.dp)).placement)
        assertSame(base, base.merge(null))
    }

    @Test
    fun density_scales_the_height_and_the_margin_and_nothing_else() {
        val style = SnackbarStyle.preset
        val scaled = style.scaled(1.5f)
        assertEquals(style.minHeight * 1.5f, scaled.minHeight)
        assertEquals(style.margin * 1.5f, scaled.margin)
        assertEquals(style.maxWidth, scaled.maxWidth)
        assertEquals(style.elevation, scaled.elevation)
        assertEquals(style.placement, scaled.placement)
        assertEquals(style.shape, scaled.shape)
        assertSame(style, style.scaled(1f))
    }

    /** Material 3's snackbar: in the middle of the bottom edge, 48dp tall, 600dp at the widest, at level 3. */
    @Test
    fun the_preset_sits_in_the_middle_of_the_bottom_edge() {
        assertEquals(
            SnackbarStyle(
                placement = SnackbarPlacement.BottomCenter,
                shape = ShapeRole.ExtraSmall,
                maxWidth = 600.dp,
                minHeight = 48.dp,
                margin = 12.dp,
                elevation = 6.dp
            ),
            SnackbarStyle.preset
        )
    }

    @Test
    fun styles_with_the_same_values_are_equal() {
        val preset = SnackbarStyle.preset
        assertEquals(preset, preset.merge(SnackbarStyle()))
        assertEquals(preset.hashCode(), preset.merge(SnackbarStyle()).hashCode())
        assertEquals(SnackbarStyle(), SnackbarStyle())
        assertNotEquals(preset, preset.merge(SnackbarStyle(margin = 20.dp)))
        assertNotEquals<Any>(preset, "a snackbar")
    }

    @Test
    fun a_style_names_every_field_it_holds() {
        val text = SnackbarStyle(placement = SnackbarPlacement.Top, margin = 12.dp).toString()
        assertTrue(text.startsWith("SnackbarStyle("), text)
        listOf("placement=Top", "shape=", "maxWidth=", "minHeight=", "margin=${12.dp}", "elevation=")
            .forEach { field -> assertTrue(field in text, "$field is missing from $text") }
    }

    @Test
    fun a_brand_s_tokens_become_a_style_but_never_move_the_snackbar() {
        val tokens = ComponentTokenOverrides(
            shapes = mapOf("snackbar.shape" to ShapeRole.Medium),
            dimensions = mapOf("snackbar.margin" to 16.dp, "snackbar.maxWidth" to 480.dp)
        )
        val style = assertNotNull(SnackbarStyle.brandOverride(tokens))
        assertEquals(ShapeRole.Medium, style.shape)
        assertEquals(16.dp, style.margin)
        assertEquals(480.dp, style.maxWidth)
        assertEquals(Dp.Unspecified, style.minHeight)
        assertNull(style.placement, "tokens carry sizes and shapes, not a place on screen")
        assertNull(SnackbarStyle.brandOverride(ComponentTokenOverrides.None))
    }
}
