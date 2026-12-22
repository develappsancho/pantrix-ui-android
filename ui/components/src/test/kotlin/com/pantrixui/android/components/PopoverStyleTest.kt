package com.pantrixui.android.components

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.overlay.popover.PopoverStyle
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
 * A popover's style: its corners, how narrow, how wide and how tall it gets, its shadow, the gap it keeps to its
 * anchor and the margin it keeps to the window. A density scales the three that are air, and a brand, a theme or a
 * call can change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class PopoverStyleTest {
    /** Material 3's menu, the nearest anchored layer it specifies: 112dp at the least, at level 2. */
    @Test
    fun the_preset_is_material_s_menu_with_a_line_that_reads_on_a_phone() {
        assertEquals(STYLE, PopoverStyle.preset)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        val base = STYLE
        assertEquals(base.with(shape = ShapeRole.Full), base.merge(PopoverStyle(shape = ShapeRole.Full)))
        assertEquals(base.with(minWidth = 200.dp), base.merge(PopoverStyle(minWidth = 200.dp)))
        assertEquals(base.with(maxWidth = 480.dp), base.merge(PopoverStyle(maxWidth = 480.dp)))
        assertEquals(base.with(maxHeight = 240.dp), base.merge(PopoverStyle(maxHeight = 240.dp)))
        assertEquals(base.with(elevation = 1.dp), base.merge(PopoverStyle(elevation = 1.dp)))
        assertEquals(base.with(gap = 4.dp), base.merge(PopoverStyle(gap = 4.dp)))
        assertEquals(base.with(margin = 16.dp), base.merge(PopoverStyle(margin = 16.dp)))
        assertEquals(base, base.merge(PopoverStyle()))
        assertSame(base, base.merge(null))
    }

    @Test
    fun a_style_that_sets_nothing_has_nothing_set() {
        val unset = PopoverStyle()
        assertEquals(ShapeSpec.Unspecified, unset.shape)
        assertEquals(
            List(size = 6) { Dp.Unspecified },
            listOf(unset.minWidth, unset.maxWidth, unset.maxHeight, unset.elevation, unset.gap, unset.margin)
        )
    }

    /**
     * The gap, the margin and the narrowest width are air, and a denser screen has less of it. The widest width and
     * the tallest height are limits on a line's length and on how much shows at once, and the corners and the shadow
     * are no air at all: those hold.
     */
    @Test
    fun density_scales_the_gap_the_margin_and_the_narrowest_width_and_holds_the_rest() {
        assertSame(STYLE, STYLE.scaled(1f))
        assertEquals(STYLE.with(minWidth = 56.dp, gap = 4.dp, margin = 4.dp), STYLE.scaled(0.5f))
        // A field that is not set stays so.
        assertEquals(PopoverStyle(), PopoverStyle().scaled(0.5f))
        PantrixDensity.entries.forEach { density ->
            assertEquals(
                PopoverStyle.preset.with(
                    minWidth = 112.dp * density.scale,
                    gap = 8.dp * density.scale,
                    margin = 8.dp * density.scale
                ),
                PopoverStyle.resolve(density = density),
                "at $density"
            )
        }
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        assertEquals(STYLE, STYLE.with())
        assertEquals(STYLE.hashCode(), STYLE.with().hashCode())
        assertNotEquals(STYLE, STYLE.with(shape = ShapeRole.Full))
        assertNotEquals(STYLE, STYLE.with(minWidth = 113.dp))
        assertNotEquals(STYLE, STYLE.with(maxWidth = 321.dp))
        assertNotEquals(STYLE, STYLE.with(maxHeight = 321.dp))
        assertNotEquals(STYLE, STYLE.with(elevation = 4.dp))
        assertNotEquals(STYLE, STYLE.with(gap = 9.dp))
        assertNotEquals(STYLE, STYLE.with(margin = 9.dp))
        assertNotEquals<Any>(STYLE, ShapeRole.Medium)
        assertEquals(
            "PopoverStyle(shape=Medium, minWidth=${112.dp}, maxWidth=${320.dp}, maxHeight=${320.dp}, " +
                "elevation=${3.dp}, gap=${8.dp}, margin=${8.dp}, padding=${Dp.Unspecified}, shadow=Unspecified)",
            STYLE.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("popover.shape" to ShapeRole.Full),
            dimensions = mapOf(
                "popover.minWidth" to 200.dp,
                "popover.maxWidth" to 480.dp,
                "popover.maxHeight" to 240.dp,
                "popover.elevation" to 1.dp,
                "popover.gap" to 4.dp,
                "popover.margin" to 16.dp
            )
        )
        assertEquals(
            PopoverStyle(
                shape = ShapeRole.Full,
                minWidth = 200.dp,
                maxWidth = 480.dp,
                maxHeight = 240.dp,
                elevation = 1.dp,
                gap = 4.dp,
                margin = 16.dp
            ),
            PopoverStyle.brandOverride(brand)
        )
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val shapeOnly = ComponentTokenOverrides(shapes = mapOf("popover.shape" to ShapeRole.Full))
        assertEquals(PopoverStyle(shape = ShapeRole.Full), PopoverStyle.brandOverride(shapeOnly))
        assertNull(PopoverStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("icon.size" to 24.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_a_fixed_shape_over_the_scale() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("popover.maxWidth" to 480.dp))
        val circle = ShapeSpec.Fixed(CircleShape)
        val styles = pantrixStyles(PopoverStyle.override(PopoverStyle(shape = circle, elevation = 0.dp)))
        val preset = PopoverStyle.preset
        assertEquals(preset.with(maxWidth = 480.dp), PopoverStyle.resolve(brand))
        assertEquals(
            preset.with(shape = circle, maxWidth = 480.dp, elevation = 0.dp),
            PopoverStyle.resolve(brand, styles)
        )
    }
}

/** The preset: every field set. */
private val STYLE = PopoverStyle(
    shape = ShapeRole.Medium,
    minWidth = 112.dp,
    maxWidth = 320.dp,
    maxHeight = 320.dp,
    elevation = 3.dp,
    gap = 8.dp,
    margin = 8.dp
)

/** This style with the fields given here in place of its own. */
private fun PopoverStyle.with(
    shape: ShapeSpec = this.shape,
    minWidth: Dp = this.minWidth,
    maxWidth: Dp = this.maxWidth,
    maxHeight: Dp = this.maxHeight,
    elevation: Dp = this.elevation,
    gap: Dp = this.gap,
    margin: Dp = this.margin
): PopoverStyle = PopoverStyle(shape, minWidth, maxWidth, maxHeight, elevation, gap, margin)
