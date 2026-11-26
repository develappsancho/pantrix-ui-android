package com.pantrixui.android.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import com.pantrixui.android.components.date.timepicker.PantrixTimePicker
import com.pantrixui.android.components.date.timepicker.TimePickerColors
import com.pantrixui.android.components.date.timepicker.TimePickerPaint
import com.pantrixui.android.components.date.timepicker.orTheme
import com.pantrixui.android.foundation.date.PantrixTime
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * What a time picker is drawn in, in colours told apart: a chosen value, the others, the ones it does not take, the
 * columns' names, the value under a pointer and the one with the focus; colours of its own and a role's fill with its
 * pair, and a picker that takes no choice.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TimePickerColorsTest {
    /** A chosen value is the primary role's pill, its number in the role's own colour for what stands on it. */
    @Test
    fun a_chosen_value_is_the_primary_role_s() = runComposeUiTest {
        setContent { Page { Picker(selected = AT) } }
        val drawn = drawnAs(hour(9))
        assertTrue(drawn.shows(TOLD_APART.primary.color), "the pill")
        assertTrue(drawn.shows(TOLD_APART.primary.onColor), "the number")
        assertFalse(drawn.shows(TOLD_APART.textPrimary), "not the theme's text")
        assertTrue(drawnAs(minute(30)).shows(TOLD_APART.primary.color), "and the chosen minute")
        // At two pixels to a dp: a row of 36dp, 72 pixels, a pill of 32dp in the middle of it, most of 54dp wide.
        assertTrue(drawn[drawn.width / 2, 10].isCloseTo(TOLD_APART.primary.color), "the pill at its top")
        assertTrue(drawn[drawn.width / 2, 2].isCloseTo(COLOR_PAGE), "the row above the pill")
        assertTrue(drawn[3, drawn.height / 2].isCloseTo(COLOR_PAGE), "the column beside it")
        assertTrue(drawn[drawn.width / 2, drawn.height - 3].isCloseTo(COLOR_PAGE), "the row under it")
    }

    /** Any other value is written in the theme's text, on what is under the picker: it paints no ground. */
    @Test
    fun a_value_is_the_theme_s_text_on_the_page() = runComposeUiTest {
        setContent { Page { Picker(selected = AT) } }
        val drawn = drawnAs(hour(10))
        assertTrue(drawn.shows(TOLD_APART.textPrimary), "the number")
        assertTrue(drawn.shows(COLOR_PAGE), "the page under it")
        assertFalse(drawn.shows(TOLD_APART.surface), "no ground of its own")
        assertFalse(drawn.shows(TOLD_APART.primary.color))
    }

    /** The values it does not take are written in the theme's text for what is disabled. */
    @Test
    fun a_value_it_does_not_take_is_faint() = runComposeUiTest {
        setContent { Page { Picker(selected = AT, minTime = PantrixTime(9, 0)) } }
        val early = drawnAs(hour(8))
        assertTrue(early.shows(TOLD_APART.textDisabled), "an hour before the first")
        assertFalse(early.shows(TOLD_APART.textPrimary))
        assertTrue(drawnAs(hour(10)).shows(TOLD_APART.textPrimary), "an hour after it")
    }

    /** The columns' names over them are the theme's quieter text, and the mark between them the values' colour. */
    @Test
    fun the_names_over_the_columns_are_quieter() = runComposeUiTest {
        setContent { Page { Picker(selected = AT) } }
        val picker = drawnAs(ROOT)
        assertTrue(picker.shows(TOLD_APART.textSecondary), "the names")
    }

    /** The value under a pointer is marked in the hover colour, and not once the pointer has gone. */
    @Test
    fun the_value_under_a_pointer_is_marked_in_the_hover_colour() = runComposeUiTest {
        setContent { Page { Picker(selected = AT, colors = TimePickerColors(hover = OWN_AMBER)) } }
        assertFalse(drawnAs(hour(10)).shows(OWN_AMBER))
        onNodeWithTag(hour(10)).performMouseInput { moveTo(center) }
        waitForIdle()
        assertTrue(drawnAs(hour(10)).shows(OWN_AMBER))
        onNodeWithTag(hour(10)).performMouseInput { moveTo(Offset(-1f, -1f)) }
        waitForIdle()
        assertFalse(drawnAs(hour(10)).shows(OWN_AMBER), "and not once it has gone")
    }

    /** Under a pointer, a value it does not take is not marked: a press there chooses nothing. */
    @Test
    fun a_value_it_does_not_take_is_not_marked_under_a_pointer() = runComposeUiTest {
        setContent {
            Page { Picker(selected = AT, minTime = PantrixTime(9, 0), colors = TimePickerColors(hover = OWN_AMBER)) }
        }
        onNodeWithTag(hour(8)).performMouseInput { moveTo(center) }
        waitForIdle()
        assertFalse(drawnAs(hour(8)).shows(OWN_AMBER))
    }

    /** The theme's hover colour is a share of the values' colour, as a calendar's day is. */
    @Test
    fun the_hover_colour_is_a_share_of_the_values_colour() = runComposeUiTest {
        var paint: TimePickerPaint? = null
        setContent {
            TestTheme(colors = TOLD_APART) {
                paint = TimePickerColors(content = OWN_BROWN).orTheme()
            }
        }
        waitForIdle()
        assertEquals(OWN_BROWN.copy(alpha = 0.08f), paint?.hover)
    }

    @Test
    fun colours_of_its_own_go_over_the_theme_s() = runComposeUiTest {
        val own = TimePickerColors(
            content = OWN_BROWN,
            heading = OWN_ORANGE,
            selectedContainer = OWN_PURPLE,
            selectedContent = OWN_AMBER,
            disabled = OWN_PINK
        )
        setContent { Page { Picker(selected = AT, minTime = PantrixTime(9, 0), colors = own) } }
        assertTrue(drawnAs(hour(9)).let { it.shows(OWN_PURPLE) && it.shows(OWN_AMBER) }, "the chosen hour")
        assertTrue(drawnAs(hour(10)).shows(OWN_BROWN), "an hour")
        assertTrue(drawnAs(hour(8)).shows(OWN_PINK), "an hour it does not take")
        assertTrue(drawnAs(ROOT).shows(OWN_ORANGE), "the names")
        assertFalse(drawnAs(ROOT).shows(TOLD_APART.primary.color), "nothing of the theme's role is left")
    }

    /** A role's colour given as a fill brings the colour the theme writes on it. */
    @Test
    fun a_role_s_fill_brings_its_pair() = runComposeUiTest {
        val success = TOLD_APART.success
        setContent { Page { Picker(selected = AT, colors = TimePickerColors(selectedContainer = success.color)) } }
        assertTrue(drawnAs(hour(9)).let { it.shows(success.color) && it.shows(success.onColor) })
    }

    /** A fill no role has brings nothing: the number stays the role's colour for what stands on its own fill. */
    @Test
    fun a_fill_no_role_has_keeps_the_usual_number() = runComposeUiTest {
        setContent { Page { Picker(selected = AT, colors = TimePickerColors(selectedContainer = OWN_PURPLE)) } }
        assertTrue(drawnAs(hour(9)).let { it.shows(OWN_PURPLE) && it.shows(TOLD_APART.primary.onColor) })
    }

    /** A picker that takes no choice is written faint, and its chosen value is the disabled fill. */
    @Test
    fun a_picker_that_takes_no_choice_is_faint() = runComposeUiTest {
        setContent { Page { Picker(selected = AT, enabled = false) } }
        val chosen = drawnAs(hour(9))
        assertTrue(chosen.shows(TOLD_APART.disabledContainer) && chosen.shows(TOLD_APART.textDisabled))
        assertFalse(chosen.shows(TOLD_APART.primary.color))
        assertTrue(drawnAs(hour(10)).shows(TOLD_APART.textDisabled))
        assertFalse(drawnAs(ROOT).shows(TOLD_APART.textSecondary), "and the names")
    }

    /** A value that has the focus is ringed in the theme's focus ring. */
    @Test
    fun a_focused_value_is_ringed() = runComposeUiTest {
        setKeyboardContent { Page { Picker(selected = AT) } }
        val ring = ringOf(stand = ROOT, focus = hour(9), among = listOf(TOLD_APART.focusRing))
        assertTrue(TOLD_APART.focusRing in ring, "$ring")
    }

    /** A colour page at two pixels to a dp, where the picker is whole, as a calendar's is. */
    @Composable
    private fun Page(content: @Composable () -> Unit) {
        ColorPage(colors = TOLD_APART) {
            CompositionLocalProvider(LocalDensity provides Density(2f)) { content() }
        }
    }

    @Composable
    private fun Picker(
        selected: PantrixTime?,
        minTime: PantrixTime? = null,
        enabled: Boolean = true,
        colors: TimePickerColors? = null
    ) {
        PantrixTimePicker(
            selected = selected,
            onSelect = {},
            minTime = minTime,
            is24Hour = true,
            enabled = enabled,
            colors = colors,
            tagKey = KEY
        )
    }
}

private val AT = PantrixTime(9, 30)
private const val KEY = "at"
private const val ROOT = "TimePicker_at"

private fun hour(value: Int): String = "$ROOT.Hour_$value"

private fun minute(value: Int): String = "$ROOT.Minute_$value"
