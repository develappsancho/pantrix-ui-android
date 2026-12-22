package com.pantrixui.android.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.inputs.textfield.forLines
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
 * A text field's style: its box's shape, its least height and width, the room around its text, its icons and its
 * border, of which density scales the air, and which a brand, a theme or a call can change one at a time.
 *
 * Only the first test holds the preset's numbers. The others hold what has to be true of any numbers, or work on a
 * style of their own, so that the preset can be tuned without a test about merging going red.
 */
@RunWith(RobolectricTestRunner::class)
class TextFieldStyleTest {
    /** A box of 48dp with the medium corner and a 44dp icon slot, typed in the body. */
    @Test
    fun the_preset_is_a_box_of_48dp() {
        assertEquals(
            TextFieldStyle(
                shape = ShapeRole.Medium,
                height = 48.dp,
                minWidth = 280.dp,
                horizontalPadding = 14.dp,
                verticalPadding = 11.dp,
                iconPadding = 10.dp,
                iconSize = IconSizeRole.ExtraLarge,
                borderWidth = 1.dp,
                focusedBorderWidth = 2.dp,
                textRole = TypeRole.Body
            ),
            TextFieldStyle.preset
        )
    }

    /**
     * The padding above and below the text leaves at least the body's line, 24dp, of the box's height, and leaves the
     * same at every density. With less left, a field of one line is taller than its style says.
     */
    @Test
    fun the_padding_leaves_a_line_of_body_text_of_the_box_at_every_density() {
        val preset = TextFieldStyle.preset
        val room = preset.height - preset.verticalPadding * 2
        assertTrue(room >= BODY_LINE, "the preset leaves $room for the line")
        PantrixDensity.entries.forEach { density ->
            val style = TextFieldStyle.resolve(density = density)
            val scaled = style.height - style.verticalPadding * 2
            assertTrue(abs((scaled - room).value) < ROUNDING, "at $density it leaves $scaled, not $room")
        }
    }

    /** A slot is the icon and its padding each way. It stays inside the box, and the text beside it stays clear. */
    @Test
    fun an_icon_s_slot_fits_inside_the_box() {
        val style = TextFieldStyle.preset
        val slot = style.iconSize.onOwnScale + style.iconPadding * 2
        assertTrue(slot <= style.height, "a slot of $slot in a box ${style.height} high")
        assertTrue(style.horizontalPadding >= style.iconPadding, "the text beside a slot")
        assertTrue(style.focusedBorderWidth > style.borderWidth, "the focus is a thicker border")
    }

    /** A capsule's curve runs into the first line of several, so only a field of one line is a pill. */
    @Test
    fun a_pill_is_for_one_line_and_several_lines_take_the_large_corner() {
        assertEquals(ShapeRole.Full, ShapeRole.Full.forLines(singleLine = true))
        assertEquals(ShapeRole.Large, ShapeRole.Full.forLines(singleLine = false))
        val fixed = ShapeSpec.Fixed(RoundedCornerShape(6.dp))
        listOf(ShapeRole.ExtraSmall, ShapeRole.Small, ShapeRole.Medium, ShapeRole.Large, fixed).forEach { shape ->
            assertEquals(shape, shape.forLines(singleLine = true), "$shape for one line")
            assertEquals(shape, shape.forLines(singleLine = false), "$shape for several lines")
        }
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        assertEquals(ShapeRole.Small, BOX.merge(TextFieldStyle(shape = ShapeRole.Small)).shape)
        assertEquals(56.dp, BOX.merge(TextFieldStyle(height = 56.dp)).height)
        assertEquals(200.dp, BOX.merge(TextFieldStyle(minWidth = 200.dp)).minWidth)
        assertEquals(20.dp, BOX.merge(TextFieldStyle(horizontalPadding = 20.dp)).horizontalPadding)
        assertEquals(16.dp, BOX.merge(TextFieldStyle(verticalPadding = 16.dp)).verticalPadding)
        assertEquals(6.dp, BOX.merge(TextFieldStyle(iconPadding = 6.dp)).iconPadding)
        assertEquals(20.dp, BOX.merge(TextFieldStyle(iconSize = IconSizeSpec.Fixed(20.dp))).iconSize.onOwnScale)
        assertEquals(2.dp, BOX.merge(TextFieldStyle(borderWidth = 2.dp)).borderWidth)
        assertEquals(3.dp, BOX.merge(TextFieldStyle(focusedBorderWidth = 3.dp)).focusedBorderWidth)
        assertEquals(TypeRole.Callout, BOX.merge(TextFieldStyle(textRole = TypeRole.Callout)).textRole)
        assertEquals(TypeRole.Footnote, BOX.merge(TextFieldStyle(labelRole = TypeRole.Footnote)).labelRole)
        assertEquals(FontWeight.Bold, BOX.merge(TextFieldStyle(labelWeight = FontWeight.Bold)).labelWeight)
        assertEquals(8.dp, BOX.merge(TextFieldStyle(labelGap = 8.dp)).labelGap)
        // One field at a time: the rest stay the base's.
        assertEquals(
            TextFieldStyle(
                shape = ShapeRole.Medium,
                height = 56.dp,
                minWidth = 280.dp,
                horizontalPadding = 16.dp,
                verticalPadding = 12.dp,
                iconPadding = 12.dp,
                iconSize = IconSizeRole.ExtraLarge,
                borderWidth = 1.dp,
                focusedBorderWidth = 2.dp,
                textRole = TypeRole.Body
            ),
            BOX.merge(TextFieldStyle(height = 56.dp))
        )
        assertEquals(BOX, BOX.merge(TextFieldStyle()))
        assertSame(BOX, BOX.merge(null))
        assertEquals(Dp.Unspecified to ShapeSpec.Unspecified, TextFieldStyle().height to TextFieldStyle().shape)
    }

    /**
     * The height, the least width and the room beside the text and around an icon are air. The shape, an icon and
     * the border are not: a denser screen has the same icon in the same border, with less room around it. The room
     * above and below the text gives up half of what the height loses, and not a share of itself.
     */
    @Test
    fun density_scales_the_air_and_leaves_the_shape_the_icon_and_the_border() {
        assertSame(BOX, BOX.scaled(1f))
        listOf(HALF, DOUBLE).forEach { scale ->
            assertEquals(
                TextFieldStyle(
                    shape = ShapeRole.Medium,
                    height = 48.dp * scale,
                    minWidth = 280.dp * scale,
                    horizontalPadding = 16.dp * scale,
                    verticalPadding = 12.dp + (48.dp * scale - 48.dp) / 2,
                    iconPadding = 12.dp * scale,
                    iconSize = IconSizeRole.ExtraLarge,
                    borderWidth = 1.dp,
                    focusedBorderWidth = 2.dp,
                    textRole = TypeRole.Body
                ),
                BOX.scaled(scale),
                "at $scale"
            )
        }
        // A theme's density is that scale: the preset comes out of the theme scaled by it.
        PantrixDensity.entries.forEach { density ->
            assertEquals(TextFieldStyle.preset.scaled(density.scale), TextFieldStyle.resolve(density = density))
        }
        // An override that sets one field has nothing else to scale, and a padding with no height to follow is scaled.
        assertEquals(TextFieldStyle(height = 80.dp), TextFieldStyle(height = 40.dp).scaled(DOUBLE))
        assertEquals(TextFieldStyle(verticalPadding = 20.dp), TextFieldStyle(verticalPadding = 10.dp).scaled(DOUBLE))
        // A box too short for its padding to follow is left with none, and never with less.
        assertEquals(0.dp, TextFieldStyle(height = 20.dp, verticalPadding = 2.dp).scaled(HALF).verticalPadding)
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val same = TextFieldStyle().merge(BOX)
        assertEquals(BOX, same)
        assertEquals(BOX.hashCode(), same.hashCode())
        listOf(
            TextFieldStyle(shape = ShapeRole.Full),
            TextFieldStyle(height = 44.dp),
            TextFieldStyle(minWidth = 200.dp),
            TextFieldStyle(horizontalPadding = 20.dp),
            TextFieldStyle(verticalPadding = 16.dp),
            TextFieldStyle(iconPadding = 6.dp),
            TextFieldStyle(iconSize = IconSizeRole.Large),
            TextFieldStyle(borderWidth = 2.dp),
            TextFieldStyle(focusedBorderWidth = 3.dp),
            TextFieldStyle(textRole = TypeRole.Callout),
            TextFieldStyle(labelRole = TypeRole.Footnote),
            TextFieldStyle(labelWeight = FontWeight.Bold),
            TextFieldStyle(labelGap = 8.dp),
            TextFieldStyle(textWeight = FontWeight.SemiBold)
        ).forEach { change ->
            assertNotEquals(BOX, BOX.merge(change), "after $change")
            assertNotEquals(BOX.hashCode(), BOX.merge(change).hashCode(), "the hash after $change")
        }
        assertNotEquals<Any>(BOX, 48.dp)
        assertEquals(
            "TextFieldStyle(shape=Medium, height=${48.dp}, minWidth=${280.dp}, horizontalPadding=${16.dp}, " +
                "verticalPadding=${12.dp}, iconPadding=${12.dp}, iconSize=${IconSizeRole.ExtraLarge}, " +
                "borderWidth=${1.dp}, focusedBorderWidth=${2.dp}, textRole=Body, labelRole=null, labelWeight=null, " +
                "labelGap=${Dp.Unspecified}, supportingRole=null, errorWeight=null, textWeight=null, " +
                "countPlacement=null, labelPlacement=null, labelWidth=${Dp.Unspecified})",
            BOX.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("textField.shape" to ShapeRole.Small),
            dimensions = mapOf(
                "textField.height" to 48.dp,
                "textField.minWidth" to 200.dp,
                "textField.horizontalPadding" to 14.dp,
                "textField.verticalPadding" to 12.dp,
                "textField.iconPadding" to 10.dp,
                "textField.iconSize" to 20.dp,
                "textField.borderWidth" to 2.dp,
                "textField.focusedBorderWidth" to 3.dp
            )
        )
        assertEquals(
            TextFieldStyle(
                shape = ShapeRole.Small,
                height = 48.dp,
                minWidth = 200.dp,
                horizontalPadding = 14.dp,
                verticalPadding = 12.dp,
                iconPadding = 10.dp,
                iconSize = IconSizeSpec.Fixed(20.dp),
                borderWidth = 2.dp,
                focusedBorderWidth = 3.dp
            ),
            TextFieldStyle.brandOverride(brand)
        )
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val shapeOnly = ComponentTokenOverrides(shapes = mapOf("textField.shape" to ShapeRole.Small))
        assertEquals(TextFieldStyle(shape = ShapeRole.Small), TextFieldStyle.brandOverride(shapeOnly))
        val button = ComponentTokenOverrides(shapes = mapOf("button.shape" to ShapeRole.Small))
        assertNull(TextFieldStyle.brandOverride(button))
    }

    /** A brand that makes every box a pill makes this one, and a theme can round it its own way over the brand. */
    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_a_fixed_shape_over_the_scale() {
        val brand = ComponentTokenOverrides(shapes = mapOf("textField.shape" to ShapeRole.Full))
        val rounded = ShapeSpec.Fixed(RoundedCornerShape(10.dp))
        val styles = pantrixStyles(TextFieldStyle.override(TextFieldStyle(shape = rounded, borderWidth = 2.dp)))
        val preset = TextFieldStyle.preset
        assertEquals(preset.merge(TextFieldStyle(shape = ShapeRole.Full)), TextFieldStyle.resolve(brand))
        assertEquals(
            preset.merge(TextFieldStyle(shape = rounded, borderWidth = 2.dp)),
            TextFieldStyle.resolve(brand, styles)
        )
    }
}

/**
 * A style with every field set, which is not the preset: what the tests about merging, scaling and equality work
 * on.
 */
private val BOX = TextFieldStyle(
    shape = ShapeRole.Medium,
    height = 48.dp,
    minWidth = 280.dp,
    horizontalPadding = 16.dp,
    verticalPadding = 12.dp,
    iconPadding = 12.dp,
    iconSize = IconSizeRole.ExtraLarge,
    borderWidth = 1.dp,
    focusedBorderWidth = 2.dp,
    textRole = TypeRole.Body
)

/** The body role's line height, the tallest the preset types in. */
private val BODY_LINE = 24.dp

/** What multiplying a height by a density's scale leaves of a whole number of dp. */
private const val ROUNDING = 0.001f

/** Two scales with exact halves and doubles, so that what is expected can be written as arithmetic. */
private const val HALF = 0.5f
private const val DOUBLE = 2f
