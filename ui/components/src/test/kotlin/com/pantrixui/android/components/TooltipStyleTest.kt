package com.pantrixui.android.components

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.overlay.tooltip.TooltipStyle
import com.pantrixui.android.components.overlay.tooltip.orNoRest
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
 * A tooltip's style: its corners, the padding around its text, how wide it gets, the gap it keeps to its control and
 * the margin it keeps to the window, its shadow, and how long a pointer rests before it appears. A density scales the
 * four that are air, and a brand, a theme or a call can change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class TooltipStyleTest {
    /**
     * Material 3's plain tooltip: 8 by 4dp around the text, 200dp at the widest, 4dp from its anchor and no shadow, and
     * a pointer's rest of 400 milliseconds.
     */
    @Test
    fun the_preset_is_material_s_plain_tooltip() {
        assertEquals(ANDROID, TooltipStyle.preset)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        val base = ANDROID
        assertEquals(base.with(shape = ShapeRole.Full), base.merge(TooltipStyle(shape = ShapeRole.Full)))
        assertEquals(base.with(horizontalPadding = 12.dp), base.merge(TooltipStyle(horizontalPadding = 12.dp)))
        assertEquals(base.with(verticalPadding = 2.dp), base.merge(TooltipStyle(verticalPadding = 2.dp)))
        assertEquals(base.with(maxWidth = 320.dp), base.merge(TooltipStyle(maxWidth = 320.dp)))
        assertEquals(base.with(gap = 10.dp), base.merge(TooltipStyle(gap = 10.dp)))
        assertEquals(base.with(margin = 16.dp), base.merge(TooltipStyle(margin = 16.dp)))
        assertEquals(base.with(elevation = 1.dp), base.merge(TooltipStyle(elevation = 1.dp)))
        assertEquals(base.with(pointerRestMillis = 150), base.merge(TooltipStyle(pointerRestMillis = 150)))
        assertEquals(base, base.merge(TooltipStyle()))
        assertSame(base, base.merge(null))
    }

    /** No rest at all is a rest someone set: it goes over the one underneath, as any other does. */
    @Test
    fun a_rest_of_nothing_is_set_and_one_that_is_left_out_is_not() {
        assertEquals(0, ANDROID.merge(TooltipStyle(pointerRestMillis = 0)).pointerRestMillis)
        assertEquals(400, ANDROID.merge(TooltipStyle()).pointerRestMillis)
        assertEquals(400L, ANDROID.pointerRestMillis.orNoRest())
        // A style no preset is under names no rest, and the pointer waits for none.
        assertEquals(0L, TooltipStyle().pointerRestMillis.orNoRest())
    }

    @Test
    fun a_style_that_sets_nothing_has_nothing_set() {
        val unset = TooltipStyle()
        assertEquals(ShapeSpec.Unspecified, unset.shape)
        assertEquals(
            List(size = 6) { Dp.Unspecified },
            listOf(
                unset.horizontalPadding,
                unset.verticalPadding,
                unset.maxWidth,
                unset.gap,
                unset.margin,
                unset.elevation
            )
        )
        assertNull(unset.pointerRestMillis)
    }

    /**
     * The padding, the gap and the margin are air, and a denser screen has less of it. The widest width is a limit on
     * a line's length, the corners and the shadow are no air at all, and a wait is not a size: those hold.
     */
    @Test
    fun density_scales_the_padding_the_gap_and_the_margin_and_holds_the_rest() {
        assertSame(ANDROID, ANDROID.scaled(1f))
        // One that floats: a shadow of no height would hold whether it was scaled or not.
        val floating = ANDROID.with(elevation = 2.dp)
        assertEquals(
            floating.with(horizontalPadding = 4.dp, verticalPadding = 2.dp, gap = 2.dp, margin = 4.dp),
            floating.scaled(0.5f)
        )
        // A field that is not set stays so.
        assertEquals(TooltipStyle(), TooltipStyle().scaled(0.5f))
        PantrixDensity.entries.forEach { density ->
            assertEquals(
                ANDROID.with(
                    horizontalPadding = 8.dp * density.scale,
                    verticalPadding = 4.dp * density.scale,
                    gap = 4.dp * density.scale,
                    margin = 8.dp * density.scale
                ),
                TooltipStyle.resolve(density = density),
                "at $density"
            )
        }
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        assertEquals(ANDROID, ANDROID.with())
        assertEquals(ANDROID.hashCode(), ANDROID.with().hashCode())
        assertNotEquals(ANDROID, ANDROID.with(shape = ShapeRole.Full))
        assertNotEquals(ANDROID, ANDROID.with(horizontalPadding = 9.dp))
        assertNotEquals(ANDROID, ANDROID.with(verticalPadding = 5.dp))
        assertNotEquals(ANDROID, ANDROID.with(maxWidth = 201.dp))
        assertNotEquals(ANDROID, ANDROID.with(gap = 5.dp))
        assertNotEquals(ANDROID, ANDROID.with(margin = 9.dp))
        assertNotEquals(ANDROID, ANDROID.with(elevation = 1.dp))
        assertNotEquals(ANDROID, ANDROID.with(pointerRestMillis = 401))
        assertNotEquals<Any>(ANDROID, ShapeRole.Small)
        // No hash owes this, and a good one does it: the field that is no size tells in it as the sizes do.
        assertNotEquals(ANDROID.hashCode(), ANDROID.with(pointerRestMillis = 401).hashCode())
        assertEquals(
            "TooltipStyle(shape=Small, horizontalPadding=${8.dp}, verticalPadding=${4.dp}, maxWidth=${200.dp}, " +
                "gap=${4.dp}, margin=${8.dp}, elevation=${0.dp}, pointerRestMillis=400)",
            ANDROID.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("tooltip.shape" to ShapeRole.Full),
            dimensions = mapOf(
                "tooltip.horizontalPadding" to 12.dp,
                "tooltip.verticalPadding" to 6.dp,
                "tooltip.maxWidth" to 320.dp,
                "tooltip.gap" to 10.dp,
                "tooltip.margin" to 16.dp,
                "tooltip.elevation" to 1.dp
            )
        )
        assertEquals(
            TooltipStyle(
                shape = ShapeRole.Full,
                horizontalPadding = 12.dp,
                verticalPadding = 6.dp,
                maxWidth = 320.dp,
                gap = 10.dp,
                margin = 16.dp,
                elevation = 1.dp
            ),
            TooltipStyle.brandOverride(brand)
        )
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val shapeOnly = ComponentTokenOverrides(shapes = mapOf("tooltip.shape" to ShapeRole.Full))
        assertEquals(TooltipStyle(shape = ShapeRole.Full), TooltipStyle.brandOverride(shapeOnly))
        assertNull(TooltipStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("icon.size" to 24.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_a_fixed_shape_over_the_scale() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("tooltip.maxWidth" to 320.dp))
        val circle = ShapeSpec.Fixed(CircleShape)
        val styles = pantrixStyles(TooltipStyle.override(TooltipStyle(shape = circle, pointerRestMillis = 150)))
        assertEquals(ANDROID.with(maxWidth = 320.dp), TooltipStyle.resolve(brand))
        assertEquals(
            ANDROID.with(shape = circle, maxWidth = 320.dp, pointerRestMillis = 150),
            TooltipStyle.resolve(brand, styles)
        )
    }
}

/** The preset: every field set. */
private val ANDROID = TooltipStyle(
    shape = ShapeRole.Small,
    horizontalPadding = 8.dp,
    verticalPadding = 4.dp,
    maxWidth = 200.dp,
    gap = 4.dp,
    margin = 8.dp,
    elevation = 0.dp,
    pointerRestMillis = 400
)

/** This style with the fields given here in place of its own. */
@Suppress("LongParameterList") // One for each field of the style.
private fun TooltipStyle.with(
    shape: ShapeSpec = this.shape,
    horizontalPadding: Dp = this.horizontalPadding,
    verticalPadding: Dp = this.verticalPadding,
    maxWidth: Dp = this.maxWidth,
    gap: Dp = this.gap,
    margin: Dp = this.margin,
    elevation: Dp = this.elevation,
    pointerRestMillis: Int? = this.pointerRestMillis
): TooltipStyle = TooltipStyle(
    shape = shape,
    horizontalPadding = horizontalPadding,
    verticalPadding = verticalPadding,
    maxWidth = maxWidth,
    gap = gap,
    margin = margin,
    elevation = elevation,
    pointerRestMillis = pointerRestMillis
)
