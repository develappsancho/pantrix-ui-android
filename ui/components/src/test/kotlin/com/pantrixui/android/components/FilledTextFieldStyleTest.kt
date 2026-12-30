package com.pantrixui.android.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.inputs.filledtextfield.FilledTextFieldStyle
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
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * A filled text field's style: its box's shape, its least height and width, the room around its label and its text,
 * its icons and its outline, of which density scales the air, and which a brand, a theme or a call can change one at
 * a time.
 *
 * Only the first test holds the preset's numbers. The others hold what has to be true of any numbers, or work on a
 * style of their own, so that the preset can be tuned without a test about merging going red.
 */
@RunWith(RobolectricTestRunner::class)
class FilledTextFieldStyleTest {
    /** A box of 56dp with the large corner, typed in the body. */
    @Test
    fun the_preset_is_a_box_of_56dp() {
        assertEquals(
            FilledTextFieldStyle(
                shape = ShapeRole.Large,
                height = 56.dp,
                minWidth = 280.dp,
                horizontalPadding = 16.dp,
                verticalPadding = 8.dp,
                iconPadding = 12.dp,
                iconSize = IconSizeRole.ExtraLarge,
                borderWidth = 1.dp,
                textRole = TypeRole.Body
            ),
            FilledTextFieldStyle.preset
        )
    }

    /**
     * The padding above and below leaves at least the label's line and the text's, 16dp and 24dp, of the box's
     * height, and leaves the same at every density. With less left, a field of one line is taller than its style
     * says.
     */
    @Test
    fun the_padding_leaves_the_label_s_line_and_the_text_s_of_the_box_at_every_density() {
        val preset = FilledTextFieldStyle.preset
        val room = preset.height - preset.verticalPadding * 2
        assertTrue(room >= TWO_LINES, "the preset leaves $room for the two lines")
        PantrixDensity.entries.forEach { density ->
            val style = FilledTextFieldStyle.resolve(density = density)
            val scaled = style.height - style.verticalPadding * 2
            assertTrue(abs((scaled - room).value) < ROUNDING, "at $density it leaves $scaled, not $room")
        }
    }

    /** A slot is the icon and its padding each way. It stays inside the box, and what is beside it stays clear. */
    @Test
    fun an_icon_s_slot_fits_inside_the_box() {
        val style = FilledTextFieldStyle.preset
        val slot = style.iconSize.onOwnScale + style.iconPadding * 2
        assertTrue(slot <= style.height, "a slot of $slot in a box ${style.height} high")
        assertTrue(style.horizontalPadding >= style.iconPadding, "the text beside a slot")
        assertTrue(style.borderWidth > 0.dp, "the outline that shows the focus and the error")
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        assertEquals(ShapeRole.Small, BOX.merge(FilledTextFieldStyle(shape = ShapeRole.Small)).shape)
        assertEquals(64.dp, BOX.merge(FilledTextFieldStyle(height = 64.dp)).height)
        assertEquals(200.dp, BOX.merge(FilledTextFieldStyle(minWidth = 200.dp)).minWidth)
        assertEquals(20.dp, BOX.merge(FilledTextFieldStyle(horizontalPadding = 20.dp)).horizontalPadding)
        assertEquals(12.dp, BOX.merge(FilledTextFieldStyle(verticalPadding = 12.dp)).verticalPadding)
        assertEquals(6.dp, BOX.merge(FilledTextFieldStyle(iconPadding = 6.dp)).iconPadding)
        assertEquals(20.dp, BOX.merge(FilledTextFieldStyle(iconSize = IconSizeSpec.Fixed(20.dp))).iconSize.onOwnScale)
        assertEquals(2.dp, BOX.merge(FilledTextFieldStyle(borderWidth = 2.dp)).borderWidth)
        assertEquals(TypeRole.Callout, BOX.merge(FilledTextFieldStyle(textRole = TypeRole.Callout)).textRole)
        // One field at a time: the rest stay the base's.
        assertEquals(
            FilledTextFieldStyle(
                shape = ShapeRole.Large,
                height = 64.dp,
                minWidth = 280.dp,
                horizontalPadding = 16.dp,
                verticalPadding = 8.dp,
                iconPadding = 12.dp,
                iconSize = IconSizeRole.ExtraLarge,
                borderWidth = 1.dp,
                textRole = TypeRole.Body
            ),
            BOX.merge(FilledTextFieldStyle(height = 64.dp))
        )
        assertEquals(BOX, BOX.merge(FilledTextFieldStyle()))
        assertSame(BOX, BOX.merge(null))
        // The fields no preset sets: each is taken where the other gives it, and stays where the other does not.
        val light = FilledTextFieldStyle(placeholderWeight = FontWeight.Light)
        val rest = FilledTextFieldStyle(textWeight = FontWeight.Bold, keepsLabelRaised = true)
        assertEquals(WRITTEN, light.merge(rest))
        assertEquals(WRITTEN, WRITTEN.merge(FilledTextFieldStyle()))
        val empty = FilledTextFieldStyle()
        assertEquals(Dp.Unspecified to ShapeSpec.Unspecified, empty.height to empty.shape)
    }

    /**
     * The height, the least width and the room beside the text and around an icon are air. The shape, an icon and
     * the outline are not. The room above and below gives up half of what the height loses, and not a share of
     * itself, so that the two lines keep their room.
     */
    @Test
    fun density_scales_the_air_and_leaves_the_shape_the_icon_and_the_outline() {
        assertSame(BOX, BOX.scaled(1f))
        listOf(HALF, DOUBLE).forEach { scale ->
            assertEquals(
                FilledTextFieldStyle(
                    shape = ShapeRole.Large,
                    height = 56.dp * scale,
                    minWidth = 280.dp * scale,
                    horizontalPadding = 16.dp * scale,
                    verticalPadding = (8.dp + (56.dp * scale - 56.dp) / 2).coerceAtLeast(0.dp),
                    iconPadding = 12.dp * scale,
                    iconSize = IconSizeRole.ExtraLarge,
                    borderWidth = 1.dp,
                    textRole = TypeRole.Body
                ),
                BOX.scaled(scale),
                "at $scale"
            )
        }
        // A theme's density is that scale: the preset comes out of the theme scaled by it.
        PantrixDensity.entries.forEach { density ->
            val preset = FilledTextFieldStyle.preset
            assertEquals(preset.scaled(density.scale), FilledTextFieldStyle.resolve(density = density), "at $density")
        }
        // An override that sets one field has nothing else to scale, and a padding with no height to follow is scaled.
        assertEquals(FilledTextFieldStyle(height = 80.dp), FilledTextFieldStyle(height = 40.dp).scaled(DOUBLE))
        assertEquals(WRITTEN, WRITTEN.scaled(DOUBLE), "a weight and where the label stands are no air")
        val padding = FilledTextFieldStyle(verticalPadding = 10.dp)
        assertEquals(FilledTextFieldStyle(verticalPadding = 20.dp), padding.scaled(DOUBLE))
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val same = FilledTextFieldStyle().merge(BOX)
        assertEquals(BOX, same)
        assertEquals(BOX.hashCode(), same.hashCode())
        listOf(
            FilledTextFieldStyle(shape = ShapeRole.Full),
            FilledTextFieldStyle(height = 64.dp),
            FilledTextFieldStyle(minWidth = 200.dp),
            FilledTextFieldStyle(horizontalPadding = 20.dp),
            FilledTextFieldStyle(verticalPadding = 12.dp),
            FilledTextFieldStyle(iconPadding = 6.dp),
            FilledTextFieldStyle(iconSize = IconSizeRole.Large),
            FilledTextFieldStyle(borderWidth = 2.dp),
            FilledTextFieldStyle(textRole = TypeRole.Callout),
            FilledTextFieldStyle(textWeight = FontWeight.Bold),
            FilledTextFieldStyle(placeholderWeight = FontWeight.Bold),
            FilledTextFieldStyle(keepsLabelRaised = true)
        ).forEach { change ->
            assertNotEquals(BOX, BOX.merge(change), "after $change")
            assertNotEquals(BOX.hashCode(), BOX.merge(change).hashCode(), "the hash after $change")
        }
        assertNotEquals<Any>(BOX, 56.dp)
        assertEquals(
            "FilledTextFieldStyle(shape=Large, height=${56.dp}, minWidth=${280.dp}, horizontalPadding=${16.dp}, " +
                "verticalPadding=${8.dp}, iconPadding=${12.dp}, iconSize=${IconSizeRole.ExtraLarge}, " +
                "borderWidth=${1.dp}, textRole=Body, textWeight=null, placeholderWeight=null, keepsLabelRaised=null)",
            BOX.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("filledTextField.shape" to ShapeRole.Medium),
            dimensions = mapOf(
                "filledTextField.height" to 64.dp,
                "filledTextField.minWidth" to 200.dp,
                "filledTextField.horizontalPadding" to 20.dp,
                "filledTextField.verticalPadding" to 12.dp,
                "filledTextField.iconPadding" to 10.dp,
                "filledTextField.iconSize" to 20.dp,
                "filledTextField.borderWidth" to 2.dp
            ),
            flags = mapOf("filledTextField.keepsLabelRaised" to true)
        )
        assertEquals(
            FilledTextFieldStyle(
                shape = ShapeRole.Medium,
                height = 64.dp,
                minWidth = 200.dp,
                horizontalPadding = 20.dp,
                verticalPadding = 12.dp,
                iconPadding = 10.dp,
                iconSize = IconSizeSpec.Fixed(20.dp),
                borderWidth = 2.dp,
                keepsLabelRaised = true
            ),
            FilledTextFieldStyle.brandOverride(brand)
        )
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val shapeOnly = ComponentTokenOverrides(shapes = mapOf("filledTextField.shape" to ShapeRole.Medium))
        assertEquals(FilledTextFieldStyle(shape = ShapeRole.Medium), FilledTextFieldStyle.brandOverride(shapeOnly))
        // The other text field's tokens are its own.
        val other = ComponentTokenOverrides(shapes = mapOf("textField.shape" to ShapeRole.Medium))
        assertNull(FilledTextFieldStyle.brandOverride(other))
    }

    /** A brand that rounds every box less rounds this one, and a theme can round it its own way over the brand. */
    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_a_fixed_shape_over_the_scale() {
        val brand = ComponentTokenOverrides(shapes = mapOf("filledTextField.shape" to ShapeRole.Medium))
        val rounded = ShapeSpec.Fixed(RoundedCornerShape(10.dp))
        val styles = pantrixStyles(
            FilledTextFieldStyle.override(FilledTextFieldStyle(shape = rounded, borderWidth = 2.dp))
        )
        val preset = FilledTextFieldStyle.preset
        assertEquals(preset.merge(FilledTextFieldStyle(shape = ShapeRole.Medium)), FilledTextFieldStyle.resolve(brand))
        assertEquals(
            preset.merge(FilledTextFieldStyle(shape = rounded, borderWidth = 2.dp)),
            FilledTextFieldStyle.resolve(brand, styles)
        )
    }
}

/**
 * A style with every field set, which the tests about merging, scaling and equality work on. It is not the preset by
 * intent, though it may hold the preset's numbers.
 */
private val BOX = FilledTextFieldStyle(
    shape = ShapeRole.Large,
    height = 56.dp,
    minWidth = 280.dp,
    horizontalPadding = 16.dp,
    verticalPadding = 8.dp,
    iconPadding = 12.dp,
    iconSize = IconSizeRole.ExtraLarge,
    borderWidth = 1.dp,
    textRole = TypeRole.Body
)

/** The fields a preset leaves to the theme, all of them set. */
private val WRITTEN = FilledTextFieldStyle(
    textWeight = FontWeight.Bold,
    placeholderWeight = FontWeight.Light,
    keepsLabelRaised = true
)

/** The footnote role's line, which the label is set in above the text, and the body role's, which the text is in. */
private val TWO_LINES = 16.dp + 24.dp

/** What multiplying a height by a density's scale leaves of a whole number of dp. */
private const val ROUNDING = 0.001f

/** Two scales with exact halves and doubles, so that what is expected can be written as arithmetic. */
private const val HALF = 0.5f
private const val DOUBLE = 2f
