package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.date.elasticdatepicker.ElasticDatePickerStyle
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
 * An elastic date picker's field: a text field's height and corners and Elastic UI's restricted width; density scales
 * the height, the room and the gap and leaves the corners and the width; a brand, a theme or a call changes one field
 * at a time.
 */
@RunWith(RobolectricTestRunner::class)
class ElasticDatePickerStyleTest {
    @Test
    fun the_field_is_as_tall_as_a_text_field() {
        assertEquals(ANDROID, ElasticDatePickerStyle.preset)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        CHANGES.forEach { (name, one) ->
            val expected = one(ANDROID)
            assertNotEquals(ANDROID, expected, "$name is changed to what it was")
            assertEquals(expected, ANDROID.merge(one(ElasticDatePickerStyle())), "$name alone")
        }
        assertEquals(ANDROID, ANDROID.merge(ElasticDatePickerStyle()))
        assertSame(ANDROID, ANDROID.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        val none = ElasticDatePickerStyle()
        assertEquals(List(4) { Dp.Unspecified }, none.dimensions())
        assertEquals(ShapeSpec.Unspecified, none.shape)
        assertNull(none.fillsWidth)
    }

    /** The preset's field is not as wide as what it shows: that is a design's own choice, left alone by the density. */
    @Test
    fun the_field_fills_its_width_unless_a_style_says_it_does_not() {
        assertNull(ElasticDatePickerStyle.preset.fillsWidth)
        val hugging = ElasticDatePickerStyle(fillsWidth = false)
        val styles = pantrixStyles(ElasticDatePickerStyle.override(hugging))
        val resolved = ElasticDatePickerStyle.resolve(styles = styles)
        assertEquals(ANDROID.with(fillsWidth = false), resolved)
        assertEquals(hugging, hugging.scaled(1.5f))
    }

    @Test
    fun density_scales_the_height_and_the_room_and_leaves_the_corners_and_the_width() {
        assertSame(ANDROID, ANDROID.scaled(1f))
        assertEquals(listOf(72.dp, 12.dp, 12.dp, 560.dp), ANDROID.scaled(1.5f).dimensions())
        assertEquals(listOf(36.dp, 6.dp, 6.dp, 560.dp), ANDROID.scaled(0.75f).dimensions())
        assertEquals(ShapeRole.Medium, ANDROID.scaled(1.5f).shape)
        PantrixDensity.entries.forEach { density ->
            assertEquals(ANDROID.scaled(density.scale), ElasticDatePickerStyle.resolve(density = density))
        }
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        assertEquals(ANDROID, ANDROID.with())
        assertEquals(ANDROID.hashCode(), ANDROID.with().hashCode())
        val changed = CHANGES.map { (_, one) -> one(ANDROID) }
        changed.forEach { assertNotEquals(ANDROID, it) }
        assertEquals(changed.size + 1, (changed + ANDROID).map { it.hashCode() }.toSet().size, "two hash alike")
        assertNotEquals<Any>(ANDROID, 48.dp)
        assertEquals(
            "ElasticDatePickerStyle(height=${48.dp}, shape=${ShapeRole.Medium}, padding=${8.dp}, gap=${8.dp}, " +
                "maxWidth=${560.dp}, fillsWidth=null)",
            ANDROID.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            dimensions = mapOf(
                "elasticDatePicker.height" to 52.dp,
                "elasticDatePicker.padding" to 16.dp,
                "elasticDatePicker.gap" to 10.dp,
                "elasticDatePicker.maxWidth" to 720.dp
            ),
            shapes = mapOf("elasticDatePicker.shape" to ShapeRole.Full)
        )
        assertEquals(
            ElasticDatePickerStyle(52.dp, ShapeRole.Full, 16.dp, 10.dp, 720.dp),
            ElasticDatePickerStyle.brandOverride(brand)
        )
        assertNull(
            ElasticDatePickerStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("menu.gap" to 4.dp)))
        )
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_the_density_over_both() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("elasticDatePicker.height" to 36.dp))
        val styles = pantrixStyles(ElasticDatePickerStyle.override(ElasticDatePickerStyle(gap = 2.dp)))
        val branded = ANDROID.with(height = 36.dp)
        assertEquals(branded, ElasticDatePickerStyle.resolve(brand))
        assertEquals(branded.with(gap = 2.dp), ElasticDatePickerStyle.resolve(brand, styles))
    }
}

private val ANDROID = ElasticDatePickerStyle(48.dp, ShapeRole.Medium, padding = 8.dp, gap = 8.dp, maxWidth = 560.dp)

private val CHANGES: List<Pair<String, (ElasticDatePickerStyle) -> ElasticDatePickerStyle>> = listOf(
    "height" to { it.with(height = 56.dp) },
    "shape" to { it.with(shape = ShapeRole.Small) },
    "padding" to { it.with(padding = 20.dp) },
    "gap" to { it.with(gap = 9.dp) },
    "maxWidth" to { it.with(maxWidth = Dp.Infinity) },
    "fillsWidth" to { it.with(fillsWidth = false) }
)

private fun ElasticDatePickerStyle.dimensions(): List<Dp> = listOf(height, padding, gap, maxWidth)

private fun ElasticDatePickerStyle.with(
    height: Dp = this.height,
    shape: ShapeSpec = this.shape,
    padding: Dp = this.padding,
    gap: Dp = this.gap,
    maxWidth: Dp = this.maxWidth,
    fillsWidth: Boolean? = this.fillsWidth
): ElasticDatePickerStyle = ElasticDatePickerStyle(height, shape, padding, gap, maxWidth, fillsWidth)
