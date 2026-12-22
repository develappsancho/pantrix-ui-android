package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.segmentbutton.SegmentButtonStyle
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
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
import kotlin.test.assertTrue

/**
 * A segment button's style: the track's shape and height, the padding around the pill, the room beside a label, and
 * an icon's gap and size, of which density scales the room and leaves the rest, and which a brand, a theme or a call
 * can change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class SegmentButtonStyleTest {
    /**
     * Material 3's segmented button, a pill 40dp tall. An icon goes by the buttons': a small button's 20dp in the pill
     * of 32dp.
     */
    @Test
    fun the_control_is_material_s() {
        val material = SegmentButtonStyle(ShapeRole.Full, 40.dp, 4.dp, 12.dp, 8.dp, IconSizeRole.Large)
        assertEquals(material, SegmentButtonStyle.preset)
    }

    /** The pill's height is the track's less its padding: a pointer's 24dp at the least. */
    @Test
    fun the_pill_of_the_preset_is_a_pointer_s_target() {
        val preset = SegmentButtonStyle.preset
        assertTrue(preset.height - preset.trackPadding * 2 >= POINTER_TARGET, "the pill")
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        assertEquals(BASE.with(shape = ShapeRole.Large), BASE.merge(SegmentButtonStyle(shape = ShapeRole.Large)))
        assertEquals(BASE.with(height = 48.dp), BASE.merge(SegmentButtonStyle(height = 48.dp)))
        assertEquals(BASE.with(trackPadding = 6.dp), BASE.merge(SegmentButtonStyle(trackPadding = 6.dp)))
        assertEquals(BASE.with(segmentPadding = 16.dp), BASE.merge(SegmentButtonStyle(segmentPadding = 16.dp)))
        assertEquals(BASE.with(iconGap = 4.dp), BASE.merge(SegmentButtonStyle(iconGap = 4.dp)))
        assertEquals(
            BASE.with(iconSize = IconSizeSpec.Fixed(24.dp)),
            BASE.merge(SegmentButtonStyle(iconSize = IconSizeSpec.Fixed(24.dp)))
        )
        assertEquals(BASE, BASE.merge(SegmentButtonStyle()))
        assertSame(BASE, BASE.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        val unset = SegmentButtonStyle()
        assertEquals(ShapeSpec.Unspecified, unset.shape)
        assertEquals(
            List(DIMENSIONS) { Dp.Unspecified },
            listOf(unset.height, unset.trackPadding, unset.segmentPadding, unset.iconGap, unset.iconSize.onOwnScale)
        )
    }

    /** The room around the labels is air. An icon and a shape are marks, and a denser screen has the same ones. */
    @Test
    fun density_scales_the_height_the_paddings_and_the_gap_and_leaves_the_icon_and_the_shape() {
        assertSame(BASE, BASE.scaled(1f))
        assertEquals(
            SegmentButtonStyle(ShapeRole.Full, 60.dp, 6.dp, 18.dp, 12.dp, IconSizeRole.Large),
            BASE.scaled(1.5f)
        )
        PantrixDensity.entries.forEach { density ->
            val resolved = SegmentButtonStyle.resolve(density = density)
            assertEquals(BASE.scaled(density.scale), resolved, "at $density")
        }
    }

    /** A style that sets one field is still a style that sets one field after it is scaled. */
    @Test
    fun what_a_style_does_not_set_stays_unset_when_it_is_scaled() {
        val partial = SegmentButtonStyle(height = 20.dp).scaled(1.5f)
        assertEquals(SegmentButtonStyle(height = 30.dp), partial)
        assertEquals(ShapeSpec.Unspecified, partial.shape)
        assertEquals(
            List(DIMENSIONS - 1) { Dp.Unspecified },
            listOf(partial.trackPadding, partial.segmentPadding, partial.iconGap, partial.iconSize.onOwnScale)
        )
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val same = SegmentButtonStyle(ShapeRole.Full, 40.dp, 4.dp, 12.dp, 8.dp, IconSizeRole.Large)
        assertEquals(BASE, same)
        assertEquals(BASE.hashCode(), same.hashCode())
        assertNotEquals(BASE, BASE.with(shape = ShapeRole.Medium))
        assertNotEquals(BASE, BASE.with(height = 32.dp))
        assertNotEquals(BASE, BASE.with(trackPadding = 2.dp))
        assertNotEquals(BASE, BASE.with(segmentPadding = 10.dp))
        assertNotEquals(BASE, BASE.with(iconGap = 6.dp))
        assertNotEquals(BASE, BASE.with(iconSize = IconSizeSpec.Fixed(16.dp)))
        assertNotEquals<Any>(BASE, 40.dp)
        assertEquals(
            "SegmentButtonStyle(shape=Full, height=${40.dp}, trackPadding=${4.dp}, segmentPadding=${12.dp}, " +
                "iconGap=${8.dp}, iconSize=${IconSizeRole.Large}, borderWidth=${Dp.Unspecified}, " +
                "segmentGap=${Dp.Unspecified}, pillShadow=Unspecified, labelRole=null, labelWeight=null)",
            BASE.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("segmentButton.shape" to ShapeRole.Large),
            dimensions = mapOf(
                "segmentButton.height" to 44.dp,
                "segmentButton.trackPadding" to 5.dp,
                "segmentButton.segmentPadding" to 14.dp,
                "segmentButton.iconGap" to 7.dp,
                "segmentButton.iconSize" to 20.dp
            )
        )
        assertEquals(
            SegmentButtonStyle(ShapeRole.Large, 44.dp, 5.dp, 14.dp, 7.dp, IconSizeSpec.Fixed(20.dp)),
            SegmentButtonStyle.brandOverride(brand)
        )
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val shapeOnly = ComponentTokenOverrides(shapes = mapOf("segmentButton.shape" to ShapeRole.Full))
        assertEquals(SegmentButtonStyle(shape = ShapeRole.Full), SegmentButtonStyle.brandOverride(shapeOnly))
        val chipOnly = ComponentTokenOverrides(dimensions = mapOf("chip.height" to 32.dp))
        assertNull(SegmentButtonStyle.brandOverride(chipOnly))
    }

    /** A brand that wants a rounded rectangle says so in one token, and the rest stays Material's. */
    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_the_density_over_both() {
        val brand = ComponentTokenOverrides(shapes = mapOf("segmentButton.shape" to ShapeRole.Medium))
        val themed = SegmentButtonStyle(segmentPadding = 16.dp, height = 36.dp)
        val styles = pantrixStyles(SegmentButtonStyle.override(themed))
        assertEquals(BASE.with(shape = ShapeRole.Medium), SegmentButtonStyle.resolve(brand))
        val resolved = BASE.with(shape = ShapeRole.Medium, height = 36.dp, segmentPadding = 16.dp)
        assertEquals(resolved, SegmentButtonStyle.resolve(brand, styles))
        assertEquals(
            resolved.scaled(PantrixDensity.Spacious.scale),
            SegmentButtonStyle.resolve(brand, styles, PantrixDensity.Spacious)
        )
    }
}

/** [this] with the fields given, and its own for the rest. */
private fun SegmentButtonStyle.with(
    shape: ShapeSpec = this.shape,
    height: Dp = this.height,
    trackPadding: Dp = this.trackPadding,
    segmentPadding: Dp = this.segmentPadding,
    iconGap: Dp = this.iconGap,
    iconSize: IconSizeSpec = this.iconSize
): SegmentButtonStyle = SegmentButtonStyle(shape, height, trackPadding, segmentPadding, iconGap, iconSize)

/** The preset: Material 3's segmented button, with a small button's icon. */
private val BASE = SegmentButtonStyle(
    shape = ShapeRole.Full,
    height = 40.dp,
    trackPadding = 4.dp,
    segmentPadding = 12.dp,
    iconGap = 8.dp,
    iconSize = IconSizeRole.Large
)

/** The fields of a style that are sizes: all but its shape. */
private const val DIMENSIONS = 5

/** What a pointer needs of a target at the least, as WCAG 2.2 has it (2.5.8). */
private val POINTER_TARGET = 24.dp
