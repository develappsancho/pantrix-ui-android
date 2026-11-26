package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.date.datepicker.DatePickerStyle
import com.pantrixui.android.foundation.token.density.PantrixDensity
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
 * A calendar's style: a day's room is Android's touch target; density scales the room around the month and the gap
 * under its title and leaves the days; a brand, a theme or a call changes one field at a time.
 */
@RunWith(RobolectricTestRunner::class)
class DatePickerStyleTest {
    @Test
    fun a_day_s_room_is_android_s_touch_target() {
        assertEquals(ANDROID, DatePickerStyle.preset)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        CHANGES.forEach { (name, one) ->
            val expected = one(ANDROID)
            assertNotEquals(ANDROID, expected, "$name is changed to what it was")
            assertEquals(expected, ANDROID.merge(one(DatePickerStyle())), "$name alone")
        }
        assertEquals(ANDROID, ANDROID.merge(DatePickerStyle()))
        assertSame(ANDROID, ANDROID.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        assertEquals(List(5) { Dp.Unspecified }, DatePickerStyle().dimensions())
    }

    /**
     * The room around the month and the gap are air; a day's room is a touch target, its mark goes with it, and so
     * does the widest a column grows to.
     */
    @Test
    fun density_scales_the_room_around_the_month_and_leaves_the_days() {
        assertSame(ANDROID, ANDROID.scaled(1f))
        assertEquals(listOf(48.dp, 40.dp, 18.dp, 6.dp, 72.dp), ANDROID.scaled(1.5f).dimensions())
        assertEquals(listOf(48.dp, 40.dp, 9.dp, 3.dp, 72.dp), ANDROID.scaled(0.75f).dimensions())
        PantrixDensity.entries.forEach { density ->
            assertEquals(ANDROID.scaled(density.scale), DatePickerStyle.resolve(density = density))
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
            "DatePickerStyle(cellSize=${48.dp}, daySize=${40.dp}, padding=${12.dp}, gap=${4.dp}, " +
                "maxCellWidth=${72.dp})",
            ANDROID.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            dimensions = mapOf(
                "datePicker.cellSize" to 50.dp,
                "datePicker.daySize" to 44.dp,
                "datePicker.padding" to 16.dp,
                "datePicker.gap" to 8.dp,
                "datePicker.maxCellWidth" to 80.dp
            )
        )
        assertEquals(DatePickerStyle(50.dp, 44.dp, 16.dp, 8.dp, 80.dp), DatePickerStyle.brandOverride(brand))
        assertNull(DatePickerStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("menu.gap" to 4.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_the_density_over_both() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("datePicker.cellSize" to 40.dp))
        val styles = pantrixStyles(DatePickerStyle.override(DatePickerStyle(gap = 2.dp)))
        val branded = ANDROID.with(cellSize = 40.dp)
        assertEquals(branded, DatePickerStyle.resolve(brand))
        assertEquals(branded.with(gap = 2.dp), DatePickerStyle.resolve(brand, styles))
    }
}

private val ANDROID = DatePickerStyle(48.dp, daySize = 40.dp, padding = 12.dp, gap = 4.dp, maxCellWidth = 72.dp)

private val CHANGES: List<Pair<String, (DatePickerStyle) -> DatePickerStyle>> = listOf(
    "cellSize" to { it.with(cellSize = 50.dp) },
    "daySize" to { it.with(daySize = 30.dp) },
    "padding" to { it.with(padding = 20.dp) },
    "gap" to { it.with(gap = 9.dp) },
    "maxCellWidth" to { it.with(maxCellWidth = 90.dp) }
)

private fun DatePickerStyle.dimensions(): List<Dp> = listOf(cellSize, daySize, padding, gap, maxCellWidth)

private fun DatePickerStyle.with(
    cellSize: Dp = this.cellSize,
    daySize: Dp = this.daySize,
    padding: Dp = this.padding,
    gap: Dp = this.gap,
    maxCellWidth: Dp = this.maxCellWidth
): DatePickerStyle = DatePickerStyle(cellSize, daySize, padding, gap, maxCellWidth)
