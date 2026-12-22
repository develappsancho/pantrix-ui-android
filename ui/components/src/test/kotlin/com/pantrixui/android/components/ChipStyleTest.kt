package com.pantrixui.android.components

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.chip.ChipStyle
import com.pantrixui.android.components.elements.divider.DividerDash
import com.pantrixui.android.foundation.a11y.PantrixPlatform
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.pantrixStyles
import com.pantrixui.android.foundation.token.typography.TypeRole
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * A chip's style: its shape, its height, the room beside its label and its icons, the icons' size and its edge, of
 * which density scales the room and leaves the rest, and which a brand, a theme or a call can change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class ChipStyleTest {
    /**
     * Material 3's chip: 32dp tall, corners of 8dp, 16dp beside the label and 8dp beside an icon, and the icon a small
     * button's, 20dp.
     */
    @Test
    fun a_chip_is_material_s() {
        val material = ChipStyle(ShapeRole.Medium, 32.dp, 16.dp, 8.dp, iconSize = IconSizeRole.Large, 1.dp)
        assertEquals(material, ChipStyle.preset)
    }

    /** An icon stands nearer the edge than text does: the rule the two paddings are there for. */
    @Test
    fun an_icon_s_padding_is_smaller_than_the_label_s() {
        val preset = ChipStyle.preset
        assertTrue(preset.iconPadding < preset.horizontalPadding, "the icon's padding")
        // The remove button is the cross with this room on both of its sides: a pointer's 24dp at the least.
        assertTrue(preset.iconSize.onOwnScale + preset.iconPadding * 2 >= POINTER_TARGET, "the remove button")
        assertTrue(preset.height >= POINTER_TARGET, "the chip's height")
    }

    /**
     * The remove button's focus ring goes around its cross, inside the chip, which cuts off what is drawn outside
     * it. The ring stands a gap as wide as itself away from the cross, and is at its widest in high contrast: an
     * icon larger than that leaves room for is a ring that is cut.
     */
    @Test
    fun the_ring_around_the_cross_fits_in_the_chip_in_high_contrast_too() {
        val preset = ChipStyle.preset
        val ring = PantrixPlatform.of(highContrast = true).focusRingWidth
        val around = preset.iconSize.onOwnScale + ring * RING_AND_GAP * 2
        assertTrue(around <= preset.height, "the ring around the cross is $around across")
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        assertEquals(BASE.with(shape = ShapeRole.Small), BASE.merge(ChipStyle(shape = ShapeRole.Small)))
        assertEquals(BASE.with(height = 40.dp), BASE.merge(ChipStyle(height = 40.dp)))
        assertEquals(BASE.with(horizontalPadding = 20.dp), BASE.merge(ChipStyle(horizontalPadding = 20.dp)))
        assertEquals(BASE.with(iconPadding = 10.dp), BASE.merge(ChipStyle(iconPadding = 10.dp)))
        assertEquals(
            BASE.with(iconSize = IconSizeSpec.Fixed(24.dp)),
            BASE.merge(ChipStyle(iconSize = IconSizeSpec.Fixed(24.dp)))
        )
        assertEquals(BASE.with(borderWidth = 2.dp), BASE.merge(ChipStyle(borderWidth = 2.dp)))
        assertEquals(TypeRole.Footnote, BASE.merge(ChipStyle(labelRole = TypeRole.Footnote)).labelRole)
        assertEquals(FontWeight.Bold, BASE.merge(ChipStyle(labelWeight = FontWeight.Bold)).labelWeight)
        assertEquals(TypeRole.Caption, BASE.merge(ChipStyle(countRole = TypeRole.Caption)).countRole)
        assertEquals(BASE, BASE.merge(ChipStyle()))
        assertSame(BASE, BASE.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        val unset = ChipStyle()
        assertEquals(ShapeSpec.Unspecified, unset.shape)
        assertEquals(
            List(DIMENSIONS) { Dp.Unspecified },
            listOf(
                unset.height,
                unset.horizontalPadding,
                unset.iconPadding,
                unset.iconSize.onOwnScale,
                unset.borderWidth
            )
        )
    }

    /** The room around the label is air. An icon, an edge and a shape are marks, and a denser screen has the same. */
    @Test
    fun density_scales_the_height_and_the_paddings_and_leaves_the_icon_the_edge_and_the_shape() {
        assertSame(BASE, BASE.scaled(1f))
        assertEquals(
            ChipStyle(
                ShapeRole.Medium,
                height = 48.dp,
                24.dp,
                iconPadding = 12.dp,
                iconSize = IconSizeRole.Large,
                1.dp
            ),
            BASE.scaled(1.5f)
        )
        PantrixDensity.entries.forEach { density ->
            val resolved = ChipStyle.resolve(density = density)
            assertEquals(BASE.scaled(density.scale), resolved, "at $density")
        }
    }

    /** A style that sets one field is still a style that sets one field after it is scaled. */
    @Test
    fun what_a_style_does_not_set_stays_unset_when_it_is_scaled() {
        val partial = ChipStyle(height = 20.dp).scaled(1.5f)
        assertEquals(ChipStyle(height = 30.dp), partial)
        assertEquals(ShapeSpec.Unspecified, partial.shape)
        assertEquals(
            List(DIMENSIONS - 1) { Dp.Unspecified },
            listOf(
                partial.horizontalPadding,
                partial.iconPadding,
                partial.iconSize.onOwnScale,
                partial.borderWidth
            )
        )
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val same = ChipStyle(ShapeRole.Medium, 32.dp, 16.dp, 8.dp, IconSizeRole.Large, 1.dp)
        assertEquals(BASE, same)
        assertEquals(BASE.hashCode(), same.hashCode())
        assertNotEquals(BASE, BASE.with(shape = ShapeRole.Full))
        assertNotEquals(BASE, BASE.with(height = 28.dp))
        assertNotEquals(BASE, BASE.with(horizontalPadding = 12.dp))
        assertNotEquals(BASE, BASE.with(iconPadding = 6.dp))
        assertNotEquals(BASE, BASE.with(iconSize = IconSizeSpec.Fixed(16.dp)))
        assertNotEquals(BASE, BASE.with(borderWidth = 2.dp))
        listOf(
            ChipStyle(labelRole = TypeRole.Footnote),
            ChipStyle(labelWeight = FontWeight.Bold),
            ChipStyle(countRole = TypeRole.Caption),
            ChipStyle(reservesTouchTarget = false)
        ).forEach { change ->
            assertNotEquals(BASE, BASE.merge(change), "after $change")
            assertNotEquals(BASE.hashCode(), BASE.merge(change).hashCode(), "the hash after $change")
        }
        assertNotEquals<Any>(BASE, 32.dp)
        assertEquals(
            "ChipStyle(shape=Medium, height=${32.dp}, horizontalPadding=${16.dp}, iconPadding=${8.dp}, " +
                "iconSize=${IconSizeRole.Large}, borderWidth=${1.dp}, labelRole=null, " +
                "labelWeight=null, countRole=null, reservesTouchTarget=null, borderDash=null)",
            BASE.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("chip.shape" to ShapeRole.Full),
            dimensions = mapOf(
                "chip.height" to 36.dp,
                "chip.horizontalPadding" to 14.dp,
                "chip.iconPadding" to 10.dp,
                "chip.iconSize" to 20.dp,
                "chip.borderWidth" to 2.dp
            )
        )
        assertEquals(
            ChipStyle(
                ShapeRole.Full,
                36.dp,
                14.dp,
                iconPadding = 10.dp,
                iconSize = IconSizeSpec.Fixed(20.dp),
                borderWidth = 2.dp
            ),
            ChipStyle.brandOverride(brand)
        )
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val shapeOnly = ComponentTokenOverrides(shapes = mapOf("chip.shape" to ShapeRole.Full))
        assertEquals(ChipStyle(shape = ShapeRole.Full), ChipStyle.brandOverride(shapeOnly))
        assertNull(ChipStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("icon.size" to 24.dp))))
    }

    /** A brand that wants a pill says so in one token, and the rest stays Material's. */
    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_the_density_over_both() {
        val brand = ComponentTokenOverrides(shapes = mapOf("chip.shape" to ShapeRole.Full))
        val styles = pantrixStyles(ChipStyle.override(ChipStyle(horizontalPadding = 20.dp)))
        assertEquals(BASE.with(shape = ShapeRole.Full), ChipStyle.resolve(brand))
        val themed = BASE.with(shape = ShapeRole.Full, horizontalPadding = 20.dp)
        assertEquals(themed, ChipStyle.resolve(brand, styles))
        assertEquals(
            themed.scaled(PantrixDensity.Spacious.scale),
            ChipStyle.resolve(brand, styles, PantrixDensity.Spacious)
        )
    }

    /**
     * A dashed edge is a style's choice like any other field: none in the preset, set by a call, kept where an
     * enclosing style leaves it out, and left as it is by the density, as a divider's dashes are.
     */
    @Test
    fun a_dashed_edge_is_set_merged_and_left_by_the_density() {
        val dash = DividerDash(dash = 3.dp)
        assertNull(ChipStyle.preset.borderDash)
        assertEquals(dash, ChipStyle().merge(ChipStyle(borderDash = dash)).borderDash)
        assertEquals(dash, ChipStyle(borderDash = dash).merge(ChipStyle(height = 28.dp)).borderDash)
        assertEquals(dash, ChipStyle(borderDash = dash).scaled(1.5f).borderDash)
        assertNotEquals(ChipStyle(), ChipStyle(borderDash = dash))
    }
}

/** [this] with the fields given, and its own for the rest. */
private fun ChipStyle.with(
    shape: ShapeSpec = this.shape,
    height: Dp = this.height,
    horizontalPadding: Dp = this.horizontalPadding,
    iconPadding: Dp = this.iconPadding,
    iconSize: IconSizeSpec = this.iconSize,
    borderWidth: Dp = this.borderWidth
): ChipStyle = ChipStyle(shape, height, horizontalPadding, iconPadding, iconSize, borderWidth)

/** The preset: Material 3's chip, with a small button's icon. */
private val BASE = ChipStyle(
    shape = ShapeRole.Medium,
    height = 32.dp,
    horizontalPadding = 16.dp,
    iconPadding = 8.dp,
    iconSize = IconSizeRole.Large,
    borderWidth = 1.dp
)

/** The fields of a style that are sizes: all but its shape. */
private const val DIMENSIONS = 5

/** What a pointer needs of a target at the least, as WCAG 2.2 has it (2.5.8). */
private val POINTER_TARGET = 24.dp

/** How many of its widths a focus ring reaches past what it goes around: a gap as wide as itself, and itself. */
private const val RING_AND_GAP = 2
