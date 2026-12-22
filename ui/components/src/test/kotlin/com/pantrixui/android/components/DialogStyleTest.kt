package com.pantrixui.android.components

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.overlay.dialog.DialogStyle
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

/**
 * A dialog's style: its corners, how narrow and how wide it gets, the margin it keeps, its shadow and its icon. A
 * density scales the two that are air, and a brand, a theme or a call can change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class DialogStyleTest {
    /** Material 3's dialog: 280 to 560dp wide, at level 3, with the large corners. */
    @Test
    fun the_preset_is_material_s_dialog() {
        assertEquals(STYLE, DialogStyle.preset)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        val base = STYLE
        assertEquals(base.with(shape = ShapeRole.Full), base.merge(DialogStyle(shape = ShapeRole.Full)))
        assertEquals(base.with(minWidth = 300.dp), base.merge(DialogStyle(minWidth = 300.dp)))
        assertEquals(base.with(maxWidth = 480.dp), base.merge(DialogStyle(maxWidth = 480.dp)))
        assertEquals(base.with(margin = 16.dp), base.merge(DialogStyle(margin = 16.dp)))
        assertEquals(base.with(elevation = 1.dp), base.merge(DialogStyle(elevation = 1.dp)))
        assertEquals(
            base.with(iconSize = IconSizeSpec.Fixed(32.dp)),
            base.merge(DialogStyle(iconSize = IconSizeSpec.Fixed(32.dp)))
        )
        assertEquals(base, base.merge(DialogStyle()))
        assertSame(base, base.merge(null))
    }

    @Test
    fun a_style_that_sets_nothing_has_nothing_set() {
        val unset = DialogStyle()
        assertEquals(ShapeSpec.Unspecified, unset.shape)
        assertEquals(
            List(size = 5) { Dp.Unspecified },
            listOf(unset.minWidth, unset.maxWidth, unset.margin, unset.elevation, unset.iconSize.onOwnScale)
        )
    }

    /**
     * The margin and the narrowest width are air, and a denser screen has less of it. The widest width is a limit on
     * a line's length, and the corners, the shadow and the icon are no air at all: those hold.
     */
    @Test
    fun density_scales_the_margin_and_the_narrowest_width_and_holds_the_rest() {
        assertSame(STYLE, STYLE.scaled(1f))
        assertEquals(STYLE.with(minWidth = 140.dp, margin = 12.dp), STYLE.scaled(0.5f))
        // A field that is not set stays so.
        assertEquals(DialogStyle(), DialogStyle().scaled(0.5f))
        PantrixDensity.entries.forEach { density ->
            val android = DialogStyle.preset
            assertEquals(
                android.with(minWidth = 280.dp * density.scale, margin = 24.dp * density.scale),
                DialogStyle.resolve(density = density),
                "at $density"
            )
        }
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        assertEquals(STYLE, STYLE.with())
        assertEquals(STYLE.hashCode(), STYLE.with().hashCode())
        assertNotEquals(STYLE, STYLE.with(shape = ShapeRole.Full))
        assertNotEquals(STYLE, STYLE.with(minWidth = 281.dp))
        assertNotEquals(STYLE, STYLE.with(maxWidth = 561.dp))
        assertNotEquals(STYLE, STYLE.with(margin = 25.dp))
        assertNotEquals(STYLE, STYLE.with(elevation = 7.dp))
        assertNotEquals(STYLE, STYLE.with(iconSize = IconSizeSpec.Fixed(25.dp)))
        listOf(
            DialogStyle(iconContainerSize = 44.dp),
            DialogStyle(iconShape = ShapeRole.Large),
            DialogStyle(headerAlignment = Alignment.Start)
        ).forEach { change ->
            assertNotEquals(STYLE, STYLE.merge(change), "after $change")
            assertNotEquals(STYLE.hashCode(), STYLE.merge(change).hashCode(), "the hash after $change")
            assertEquals(STYLE.merge(change), STYLE.merge(change).merge(DialogStyle()), "kept under an empty style")
            assertEquals(STYLE.merge(change).scaled(2f), STYLE.scaled(2f).merge(change), "not scaled: $change")
        }
        assertNotEquals<Any>(STYLE, ShapeRole.Large)
        assertEquals(
            "DialogStyle(shape=Large, minWidth=${280.dp}, maxWidth=${560.dp}, margin=${24.dp}, " +
                "elevation=${6.dp}, iconSize=${IconSizeRole.ExtraLarge}, shadow=Unspecified, " +
                "iconContainerSize=${Dp.Unspecified}, iconShape=Unspecified, headerAlignment=null)",
            STYLE.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("dialog.shape" to ShapeRole.Full),
            dimensions = mapOf(
                "dialog.minWidth" to 300.dp,
                "dialog.maxWidth" to 480.dp,
                "dialog.margin" to 16.dp,
                "dialog.elevation" to 1.dp,
                "dialog.iconSize" to 32.dp
            )
        )
        assertEquals(
            DialogStyle(
                shape = ShapeRole.Full,
                minWidth = 300.dp,
                maxWidth = 480.dp,
                margin = 16.dp,
                elevation = 1.dp,
                iconSize = IconSizeSpec.Fixed(32.dp)
            ),
            DialogStyle.brandOverride(brand)
        )
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val shapeOnly = ComponentTokenOverrides(shapes = mapOf("dialog.shape" to ShapeRole.Full))
        assertEquals(DialogStyle(shape = ShapeRole.Full), DialogStyle.brandOverride(shapeOnly))
        assertNull(DialogStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("icon.size" to 24.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_a_fixed_shape_over_the_scale() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("dialog.maxWidth" to 480.dp))
        val circle = ShapeSpec.Fixed(CircleShape)
        val styles = pantrixStyles(DialogStyle.override(DialogStyle(shape = circle, elevation = 0.dp)))
        val preset = DialogStyle.preset
        assertEquals(preset.with(maxWidth = 480.dp), DialogStyle.resolve(brand))
        assertEquals(
            preset.with(shape = circle, maxWidth = 480.dp, elevation = 0.dp),
            DialogStyle.resolve(brand, styles)
        )
    }
}

/** The preset: every field set. */
private val STYLE = DialogStyle(
    shape = ShapeRole.Large,
    minWidth = 280.dp,
    maxWidth = 560.dp,
    margin = 24.dp,
    elevation = 6.dp,
    iconSize = IconSizeRole.ExtraLarge
)

/** This style with the fields given here in place of its own. */
private fun DialogStyle.with(
    shape: ShapeSpec = this.shape,
    minWidth: Dp = this.minWidth,
    maxWidth: Dp = this.maxWidth,
    margin: Dp = this.margin,
    elevation: Dp = this.elevation,
    iconSize: IconSizeSpec = this.iconSize
): DialogStyle = DialogStyle(shape, minWidth, maxWidth, margin, elevation, iconSize)
