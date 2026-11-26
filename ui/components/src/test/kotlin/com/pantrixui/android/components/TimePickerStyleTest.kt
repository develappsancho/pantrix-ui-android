package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.date.timepicker.TimePickerStyle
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
 * A time picker's style: a row is Android's touch target; density scales the room around the columns and the gap under
 * their names and leaves the rows, their pills and the columns' width; a brand, a theme or a call changes one field at
 * a time.
 */
@RunWith(RobolectricTestRunner::class)
class TimePickerStyleTest {
    @Test
    fun a_row_is_android_s_touch_target() {
        assertEquals(ANDROID, TimePickerStyle.preset)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        CHANGES.forEach { (name, one) ->
            val expected = one(ANDROID)
            assertNotEquals(ANDROID, expected, "$name is changed to what it was")
            assertEquals(expected, ANDROID.merge(one(TimePickerStyle())), "$name alone")
        }
        assertEquals(ANDROID, ANDROID.merge(TimePickerStyle()))
        assertSame(ANDROID, ANDROID.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        assertEquals(List(5) { Dp.Unspecified }, TimePickerStyle().dimensions())
    }

    /**
     * The room around the columns and the gap are air; a row is a touch target, its pill goes with it, and so does a
     * column's width.
     */
    @Test
    fun density_scales_the_room_around_the_columns_and_leaves_the_rows() {
        assertSame(ANDROID, ANDROID.scaled(1f))
        assertEquals(listOf(48.dp, 40.dp, 72.dp, 18.dp, 6.dp), ANDROID.scaled(1.5f).dimensions())
        assertEquals(listOf(48.dp, 40.dp, 72.dp, 9.dp, 3.dp), ANDROID.scaled(0.75f).dimensions())
        PantrixDensity.entries.forEach { density ->
            assertEquals(ANDROID.scaled(density.scale), TimePickerStyle.resolve(density = density))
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
            "TimePickerStyle(cellSize=${48.dp}, markHeight=${40.dp}, columnWidth=${72.dp}, padding=${12.dp}, " +
                "gap=${4.dp})",
            ANDROID.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            dimensions = mapOf(
                "timePicker.cellSize" to 50.dp,
                "timePicker.markHeight" to 44.dp,
                "timePicker.columnWidth" to 80.dp,
                "timePicker.padding" to 16.dp,
                "timePicker.gap" to 8.dp
            )
        )
        assertEquals(TimePickerStyle(50.dp, 44.dp, 80.dp, 16.dp, 8.dp), TimePickerStyle.brandOverride(brand))
        assertNull(TimePickerStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("menu.gap" to 4.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_the_density_over_both() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("timePicker.cellSize" to 40.dp))
        val styles = pantrixStyles(TimePickerStyle.override(TimePickerStyle(gap = 2.dp)))
        val branded = ANDROID.with(cellSize = 40.dp)
        assertEquals(branded, TimePickerStyle.resolve(brand))
        assertEquals(branded.with(gap = 2.dp), TimePickerStyle.resolve(brand, styles))
    }
}

private val ANDROID = TimePickerStyle(48.dp, markHeight = 40.dp, columnWidth = 72.dp, padding = 12.dp, gap = 4.dp)

private val CHANGES: List<Pair<String, (TimePickerStyle) -> TimePickerStyle>> = listOf(
    "cellSize" to { it.with(cellSize = 50.dp) },
    "markHeight" to { it.with(markHeight = 30.dp) },
    "columnWidth" to { it.with(columnWidth = 90.dp) },
    "padding" to { it.with(padding = 20.dp) },
    "gap" to { it.with(gap = 9.dp) }
)

private fun TimePickerStyle.dimensions(): List<Dp> = listOf(cellSize, markHeight, columnWidth, padding, gap)

private fun TimePickerStyle.with(
    cellSize: Dp = this.cellSize,
    markHeight: Dp = this.markHeight,
    columnWidth: Dp = this.columnWidth,
    padding: Dp = this.padding,
    gap: Dp = this.gap
): TimePickerStyle = TimePickerStyle(cellSize, markHeight, columnWidth, padding, gap)
