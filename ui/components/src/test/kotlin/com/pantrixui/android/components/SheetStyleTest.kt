package com.pantrixui.android.components

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.overlay.sheet.SheetStyle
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
 * A sheet's style: its corners, how wide it gets along each edge, the strip of scrim it keeps clear, its shadow and
 * its drag handle. A density scales the two that are air, and a brand, a theme or a call can change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class SheetStyleTest {
    /**
     * Material 3's bottom sheet: 640dp at the widest, at level 1, a handle of 32 by 4dp, and its side sheet 400dp at
     * the widest. The strip of scrim is Android's touch target, 48dp, and the handle's row is 10 + 4 + 10.
     */
    @Test
    fun the_preset_is_material_s_sheets_with_a_strip_a_finger_can_press() {
        assertEquals(STYLE, SheetStyle.preset)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        val base = STYLE
        assertEquals(base.with(shape = ShapeRole.Full), base.merge(SheetStyle(shape = ShapeRole.Full)))
        assertEquals(base.with(maxWidth = 480.dp), base.merge(SheetStyle(maxWidth = 480.dp)))
        assertEquals(base.with(sideWidth = 320.dp), base.merge(SheetStyle(sideWidth = 320.dp)))
        assertEquals(base.with(margin = 16.dp), base.merge(SheetStyle(margin = 16.dp)))
        assertEquals(base.with(elevation = 3.dp), base.merge(SheetStyle(elevation = 3.dp)))
        assertEquals(base.with(handleWidth = 40.dp), base.merge(SheetStyle(handleWidth = 40.dp)))
        assertEquals(base.with(handleHeight = 6.dp), base.merge(SheetStyle(handleHeight = 6.dp)))
        assertEquals(base.with(handlePadding = 8.dp), base.merge(SheetStyle(handlePadding = 8.dp)))
        assertEquals(base, base.merge(SheetStyle()))
        assertSame(base, base.merge(null))
    }

    @Test
    fun a_style_that_sets_nothing_has_nothing_set() {
        val unset = SheetStyle()
        assertEquals(ShapeSpec.Unspecified, unset.shape)
        assertEquals(
            List(size = 7) { Dp.Unspecified },
            listOf(
                unset.maxWidth,
                unset.sideWidth,
                unset.margin,
                unset.elevation,
                unset.handleWidth,
                unset.handleHeight,
                unset.handlePadding
            )
        )
    }

    /**
     * The strip of scrim and the room around the handle are air, and a denser screen has less of it. The widths are
     * limits, and the corners, the shadow and the handle itself are no air at all: those hold.
     */
    @Test
    fun density_scales_the_margin_and_the_room_around_the_handle_and_holds_the_rest() {
        assertSame(STYLE, STYLE.scaled(1f))
        assertEquals(STYLE.with(margin = 24.dp, handlePadding = 5.dp), STYLE.scaled(0.5f))
        // A field that is not set stays so.
        assertEquals(SheetStyle(), SheetStyle().scaled(0.5f))
        PantrixDensity.entries.forEach { density ->
            assertEquals(
                STYLE.with(margin = 48.dp * density.scale, handlePadding = 10.dp * density.scale),
                SheetStyle.resolve(density = density),
                "at $density"
            )
        }
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        assertEquals(STYLE, STYLE.with())
        assertEquals(STYLE.hashCode(), STYLE.with().hashCode())
        assertNotEquals(STYLE, STYLE.with(shape = ShapeRole.Full))
        assertNotEquals(STYLE, STYLE.with(maxWidth = 641.dp))
        assertNotEquals(STYLE, STYLE.with(sideWidth = 401.dp))
        assertNotEquals(STYLE, STYLE.with(margin = 49.dp))
        assertNotEquals(STYLE, STYLE.with(elevation = 2.dp))
        assertNotEquals(STYLE, STYLE.with(handleWidth = 33.dp))
        assertNotEquals(STYLE, STYLE.with(handleHeight = 5.dp))
        assertNotEquals(STYLE, STYLE.with(handlePadding = 11.dp))
        assertNotEquals<Any>(STYLE, ShapeRole.Large)
        assertEquals(
            "SheetStyle(shape=Large, maxWidth=${640.dp}, sideWidth=${400.dp}, margin=${48.dp}, " +
                "elevation=${1.dp}, handleWidth=${32.dp}, handleHeight=${4.dp}, handlePadding=${10.dp}, " +
                "shadow=Unspecified)",
            STYLE.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("sheet.shape" to ShapeRole.Full),
            dimensions = mapOf(
                "sheet.maxWidth" to 480.dp,
                "sheet.sideWidth" to 320.dp,
                "sheet.margin" to 16.dp,
                "sheet.elevation" to 3.dp,
                "sheet.handleWidth" to 40.dp,
                "sheet.handleHeight" to 6.dp,
                "sheet.handlePadding" to 8.dp
            )
        )
        assertEquals(
            SheetStyle(
                shape = ShapeRole.Full,
                maxWidth = 480.dp,
                sideWidth = 320.dp,
                margin = 16.dp,
                elevation = 3.dp,
                handleWidth = 40.dp,
                handleHeight = 6.dp,
                handlePadding = 8.dp
            ),
            SheetStyle.brandOverride(brand)
        )
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val shapeOnly = ComponentTokenOverrides(shapes = mapOf("sheet.shape" to ShapeRole.Full))
        assertEquals(SheetStyle(shape = ShapeRole.Full), SheetStyle.brandOverride(shapeOnly))
        assertNull(SheetStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("dialog.margin" to 24.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_a_fixed_shape_over_the_scale() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("sheet.maxWidth" to 480.dp))
        val circle = ShapeSpec.Fixed(CircleShape)
        val styles = pantrixStyles(SheetStyle.override(SheetStyle(shape = circle, elevation = 0.dp)))
        assertEquals(STYLE.with(maxWidth = 480.dp), SheetStyle.resolve(brand))
        assertEquals(STYLE.with(shape = circle, maxWidth = 480.dp, elevation = 0.dp), SheetStyle.resolve(brand, styles))
    }
}

/** The preset: every field set. */
private val STYLE = SheetStyle(
    shape = ShapeRole.Large,
    maxWidth = 640.dp,
    sideWidth = 400.dp,
    margin = 48.dp,
    elevation = 1.dp,
    handleWidth = 32.dp,
    handleHeight = 4.dp,
    handlePadding = 10.dp
)

/** This style with the fields given here in place of its own. */
@Suppress("LongParameterList") // One for each field of the style.
private fun SheetStyle.with(
    shape: ShapeSpec = this.shape,
    maxWidth: Dp = this.maxWidth,
    sideWidth: Dp = this.sideWidth,
    margin: Dp = this.margin,
    elevation: Dp = this.elevation,
    handleWidth: Dp = this.handleWidth,
    handleHeight: Dp = this.handleHeight,
    handlePadding: Dp = this.handlePadding
): SheetStyle = SheetStyle(shape, maxWidth, sideWidth, margin, elevation, handleWidth, handleHeight, handlePadding)
