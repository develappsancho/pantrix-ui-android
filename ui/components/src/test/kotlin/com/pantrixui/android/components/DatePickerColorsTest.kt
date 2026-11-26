package com.pantrixui.android.components

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.date.datepicker.DatePickerColors
import com.pantrixui.android.components.date.datepicker.DatePickerPaint
import com.pantrixui.android.components.date.datepicker.PantrixDatePicker
import com.pantrixui.android.components.date.datepicker.orTheme
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.date.PantrixDateRange
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * What a calendar is drawn in, in colours told apart: a chosen day, today, a stretch and the lighter band of one being
 * chosen, the days it does not take, the heads over its columns, the day under a pointer and the year on show;
 * colours of its own and a role's fill with its pair, and a calendar that takes no choice.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class DatePickerColorsTest {
    /** A chosen day is the primary role's round mark, its number in the role's own colour for what stands on it. */
    @Test
    fun a_chosen_day_is_the_primary_role_s() = runComposeUiTest {
        setContent { Page { Day(selected = OCT_5) } }
        val drawn = drawnAs(day(5))
        assertTrue(drawn.shows(TOLD_APART.primary.color), "the mark")
        assertTrue(drawn.shows(TOLD_APART.primary.onColor), "the number")
        assertFalse(drawn.shows(TOLD_APART.textPrimary), "not the theme's text")
    }

    /** A calendar given a width has wider columns, and its marks stay round and as large as they were. */
    @Test
    fun a_wider_calendar_keeps_its_marks_round() = runComposeUiTest {
        setContent {
            Page {
                PantrixDatePicker(
                    selected = OCT_5,
                    onSelect = {},
                    modifier = Modifier.width(388.dp),
                    today = TODAY,
                    tagKey = KEY
                )
            }
        }
        val drawn = drawnAs(day(5))
        // At two pixels to a dp: a column of (388 - 24) / 7 = 52dp is 104 pixels, in a room 48dp, 96 pixels, tall; the
        // mark 40dp, 80 pixels round.
        assertEquals(104, drawn.width)
        val mark = assertNotNull(drawn.boundsOfAnythingBut(COLOR_PAGE))
        assertEquals(listOf(12, 8, 92, 88), listOf(mark.left, mark.top, mark.right, mark.bottom))
    }

    /** Any other day is written in the theme's text, on what is under the calendar: it paints no ground. */
    @Test
    fun a_day_is_the_theme_s_text_on_the_page() = runComposeUiTest {
        setContent { Page { Day(selected = OCT_5) } }
        val drawn = drawnAs(day(20))
        assertTrue(drawn.shows(TOLD_APART.textPrimary), "the number")
        assertTrue(drawn.shows(COLOR_PAGE), "the page under it")
        assertFalse(drawn.shows(TOLD_APART.surface), "no ground of its own")
        assertFalse(drawn.shows(TOLD_APART.primary.color))
    }

    /** Today is ringed and written in the primary role's colour, and filled where it is chosen. */
    @Test
    fun today_is_ringed_in_the_primary_role_s_colour() = runComposeUiTest {
        setContent { Page { Day(selected = OCT_5) } }
        val drawn = drawnAs(day(17))
        assertTrue(drawn.shows(TOLD_APART.primary.color), "the ring and the number")
        assertFalse(drawn.shows(TOLD_APART.textPrimary), "not the theme's text")
        assertTrue(drawn.shows(COLOR_PAGE), "inside the ring as outside it: no fill")
    }

    /** The days it does not take are written in the theme's text for what is disabled. */
    @Test
    fun a_day_it_does_not_take_is_faint() = runComposeUiTest {
        setContent { Page { Day(selected = null, isDateEnabled = { it.dayOfWeek <= 5 }) } }
        val saturday = drawnAs(day(24))
        assertTrue(saturday.shows(TOLD_APART.textDisabled), "a Saturday")
        assertFalse(saturday.shows(TOLD_APART.textPrimary))
        assertTrue(drawnAs(day(23)).shows(TOLD_APART.textPrimary), "a Friday")
    }

    /** The heads over the columns are the theme's quieter text. */
    @Test
    fun the_heads_over_the_columns_are_quieter() = runComposeUiTest {
        setContent { Page { Day(selected = null) } }
        assertTrue(drawnAs(ROOT).shows(TOLD_APART.textSecondary))
    }

    /** A stretch's ends are marked as a chosen day is; the days between lie on the role's pale band. */
    @Test
    fun a_stretch_lies_on_the_primary_role_s_pale_band() = runComposeUiTest {
        setContent { Page { Stretch(PantrixDateRange(PantrixDate(2026, 10, 12), PantrixDate(2026, 10, 15))) } }
        val between = drawnAs(day(13))
        assertTrue(between.shows(TOLD_APART.primary.container), "the band")
        assertTrue(between.shows(TOLD_APART.primary.onContainer), "the number on it")
        assertFalse(between.shows(TOLD_APART.textPrimary))
        val first = drawnAs(day(12))
        assertTrue(first.shows(TOLD_APART.primary.color), "the first day's mark")
        assertTrue(first.shows(TOLD_APART.primary.container), "the band running on from it")
        assertFalse(drawnAs(day(16)).shows(TOLD_APART.primary.container), "no band after the last")
    }

    /** While the last day is chosen under a pointer, the band to it is drawn in half of the band's colour. */
    @Test
    fun the_band_to_the_day_under_a_pointer_is_lighter() = runComposeUiTest {
        setContent { Page { Stretch(null) } }
        onNodeWithTag(day(12)).performClick()
        onNodeWithTag(day(15)).performMouseInput { moveTo(center) }
        waitForIdle()
        val lighter = TOLD_APART.primary.container.copy(alpha = 0.5f).compositeOver(COLOR_PAGE)
        val between = drawnAs(day(13))
        assertTrue(between.shows(lighter), "the lighter band")
        assertFalse(between.shows(TOLD_APART.primary.container), "and not the chosen one")
        assertTrue(between.shows(TOLD_APART.textPrimary), "written as a day off the band")
        onNodeWithTag(ROOT).performMouseInput { moveTo(Offset(-1f, -1f)) }
        waitForIdle()
        assertFalse(drawnAs(day(13)).shows(lighter), "gone with the pointer")
    }

    /**
     * The band is as tall as a day's mark, in the middle of the room's height; it runs across the days between and
     * from the middle of the first day towards the day after, which right to left is to its left.
     */
    @Test
    fun the_band_runs_through_the_middle_of_the_rooms_towards_the_days_after() = runComposeUiTest {
        var rtl by mutableStateOf(false)
        setContent {
            Page {
                val direction = if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Stretch(PantrixDateRange(PantrixDate(2026, 10, 12), PantrixDate(2026, 10, 15)))
                }
            }
        }
        val band = TOLD_APART.primary.container
        // At two pixels to a dp: a room of 96 pixels, a mark of 80, 8 above it and 8 under. The pixels looked at are
        // by the room's sides, away from the number.
        val between = drawnAs(day(13))
        assertEquals(
            listOf(false, true, true, true, false),
            listOf(2, 10, 48, 86, 93).map { between[1, it].isCloseTo(band) },
            "the band's height"
        )
        assertTrue(between[between.width - 2, 48].isCloseTo(band), "across the room")
        val first = drawnAs(day(12))
        assertEquals(false to true, first[1, 48].isCloseTo(band) to first[first.width - 2, 48].isCloseTo(band))
        rtl = true
        waitForIdle()
        val turned = drawnAs(day(12))
        val sides = turned[1, 48].isCloseTo(band) to turned[turned.width - 2, 48].isCloseTo(band)
        assertEquals(true to false, sides, "right to left, the day after is to the left")
    }

    /** With the keys, the lighter band runs to the day that has the focus, while the focus is on the days. */
    @Test
    fun the_band_to_the_focused_day_is_lighter() = runComposeUiTest {
        setContent { Page { Stretch(null) } }
        onNodeWithTag(day(17)).requestFocus()
        onNodeWithTag(day(17)).performKeyInput { pressKey(Key.Enter) }
        onNodeWithTag(day(17)).performKeyInput { pressKey(Key.DirectionDown) }
        waitForIdle()
        val lighter = TOLD_APART.primary.container.copy(alpha = 0.5f).compositeOver(COLOR_PAGE)
        assertTrue(drawnAs(day(20)).shows(lighter), "the days between")
        assertTrue(drawnAs(day(24)).shows(lighter), "and the focused one")
        assertFalse(drawnAs(day(25)).shows(lighter), "and none after it")
    }

    /** The day under a pointer is marked in the hover colour: a share of the colour it is written in. */
    @Test
    fun the_day_under_a_pointer_is_marked_in_the_hover_colour() = runComposeUiTest {
        setContent { Page { Day(selected = null, colors = DatePickerColors(hover = OWN_AMBER)) } }
        assertFalse(drawnAs(day(20)).shows(OWN_AMBER))
        onNodeWithTag(day(20)).performMouseInput { moveTo(center) }
        waitForIdle()
        assertTrue(drawnAs(day(20)).shows(OWN_AMBER))
        onNodeWithTag(day(20)).performMouseInput { moveTo(Offset(-1f, -1f)) }
        waitForIdle()
        assertFalse(drawnAs(day(20)).shows(OWN_AMBER), "and not once it has gone")
    }

    /** The theme's hover colour is a share of the days' colour, as a menu's row is. */
    @Test
    fun the_hover_colour_is_a_share_of_the_days_colour() = runComposeUiTest {
        var paint: DatePickerPaint? = null
        setContent {
            TestTheme(colors = TOLD_APART) {
                paint = DatePickerColors(content = OWN_BROWN).orTheme()
            }
        }
        waitForIdle()
        assertEquals(OWN_BROWN.copy(alpha = 0.08f), paint?.hover)
        assertEquals(paint?.rangeContainer?.copy(alpha = 0.5f), paint?.previewContainer)
    }

    /** The year on show is the primary role's pill; this year, where it is not on show, is ringed. */
    @Test
    fun the_year_on_show_is_the_primary_role_s() = runComposeUiTest {
        setContent { Page { Day(selected = PantrixDate(2028, 3, 1)) } }
        onNodeWithTag(TITLE).performClick()
        waitForIdle()
        val shown = drawnAs(year(2028))
        assertTrue(shown.shows(TOLD_APART.primary.color))
        assertTrue(shown.shows(TOLD_APART.primary.onColor))
        val now = drawnAs(year(2026))
        assertTrue(now.shows(TOLD_APART.primary.color), "this year's ring and number")
        assertFalse(now.shows(TOLD_APART.primary.onColor), "not filled")
        assertTrue(drawnAs(year(2027)).shows(TOLD_APART.textPrimary))
    }

    @Test
    fun colours_of_its_own_go_over_the_theme_s() = runComposeUiTest {
        val own = DatePickerColors(
            content = OWN_BROWN,
            weekday = OWN_ORANGE,
            selectedContainer = OWN_PURPLE,
            selectedContent = OWN_AMBER,
            today = OWN_TEAL,
            disabled = OWN_PINK
        )
        setContent { Page { Day(selected = OCT_5, isDateEnabled = { it.dayOfWeek <= 5 }, colors = own) } }
        assertTrue(drawnAs(day(5)).let { it.shows(OWN_PURPLE) && it.shows(OWN_AMBER) }, "the chosen day")
        assertTrue(drawnAs(day(20)).shows(OWN_BROWN), "a day")
        assertTrue(drawnAs(day(24)).shows(OWN_PINK), "a day it does not take")
        assertTrue(drawnAs(day(17)).shows(OWN_TEAL), "today, a Saturday it does not take, keeps its ring")
        assertTrue(drawnAs(ROOT).shows(OWN_ORANGE), "the heads")
        assertFalse(drawnAs(ROOT).shows(TOLD_APART.primary.color), "nothing of the theme's role is left")
    }

    /** An arrow that cannot be pressed is drawn in the calendar's own colour for what cannot be chosen. */
    @Test
    fun an_arrow_that_cannot_be_pressed_is_the_disabled_colour() = runComposeUiTest {
        setContent {
            Page {
                PantrixDatePicker(
                    selected = OCT_5,
                    onSelect = {},
                    minDate = PantrixDate(2026, 10, 1),
                    today = TODAY,
                    colors = DatePickerColors(content = OWN_BROWN, disabled = OWN_PINK),
                    tagKey = KEY
                )
            }
        }
        assertTrue(drawnAs("$ROOT.IconButton_previous").shows(OWN_PINK), "the first month's back arrow")
        assertTrue(drawnAs("$ROOT.IconButton_next").shows(OWN_BROWN), "and the arrow that can be pressed")
    }

    @Test
    fun a_stretch_s_own_colours_go_over_the_theme_s() = runComposeUiTest {
        val own = DatePickerColors(rangeContainer = OWN_AMBER, rangeContent = OWN_PURPLE)
        setContent {
            Page { Stretch(PantrixDateRange(PantrixDate(2026, 10, 12), PantrixDate(2026, 10, 15)), colors = own) }
        }
        val between = drawnAs(day(13))
        assertTrue(between.shows(OWN_AMBER) && between.shows(OWN_PURPLE))
    }

    /** A role's colour given as a fill brings the colour the theme writes on it. */
    @Test
    fun a_role_s_fill_brings_its_pair() = runComposeUiTest {
        val success = TOLD_APART.success
        val own = DatePickerColors(selectedContainer = success.color, rangeContainer = success.container)
        setContent {
            Page { Stretch(PantrixDateRange(PantrixDate(2026, 10, 12), PantrixDate(2026, 10, 15)), colors = own) }
        }
        assertTrue(drawnAs(day(12)).let { it.shows(success.color) && it.shows(success.onColor) })
        assertTrue(drawnAs(day(13)).let { it.shows(success.container) && it.shows(success.onContainer) })
    }

    /** A fill no role has brings nothing: the number stays the role's colour for what stands on its own fill. */
    @Test
    fun a_fill_no_role_has_keeps_the_usual_number() = runComposeUiTest {
        setContent { Page { Day(selected = OCT_5, colors = DatePickerColors(selectedContainer = OWN_PURPLE)) } }
        assertTrue(drawnAs(day(5)).let { it.shows(OWN_PURPLE) && it.shows(TOLD_APART.primary.onColor) })
    }

    /** A calendar that takes no choice is written faint, and its chosen day is the disabled fill. */
    @Test
    fun a_calendar_that_takes_no_choice_is_faint() = runComposeUiTest {
        setContent { Page { Day(selected = OCT_5, enabled = false) } }
        val chosen = drawnAs(day(5))
        assertTrue(chosen.shows(TOLD_APART.disabledContainer) && chosen.shows(TOLD_APART.textDisabled))
        assertFalse(chosen.shows(TOLD_APART.primary.color))
        assertTrue(drawnAs(day(20)).shows(TOLD_APART.textDisabled))
        assertFalse(drawnAs(day(17)).shows(TOLD_APART.primary.color), "today too")
        assertFalse(drawnAs(ROOT).shows(TOLD_APART.textSecondary), "and the heads")
    }

    /** A day that has the focus is ringed in the theme's focus ring. */
    @Test
    fun a_focused_day_is_ringed() = runComposeUiTest {
        setKeyboardContent { Page { Day(selected = OCT_5) } }
        val ring = ringOf(stand = ROOT, focus = day(5), among = listOf(TOLD_APART.focusRing))
        assertTrue(TOLD_APART.focusRing in ring, "$ring")
    }

    /**
     * A colour page at two pixels to a dp: at four, which a colour page has for the edges of smaller things, a month is
     * taller than the test's window.
     */
    @Composable
    private fun Page(content: @Composable () -> Unit) {
        ColorPage(colors = TOLD_APART) {
            CompositionLocalProvider(LocalDensity provides Density(2f)) { content() }
        }
    }

    @Composable
    private fun Day(
        selected: PantrixDate?,
        isDateEnabled: ((PantrixDate) -> Boolean)? = null,
        enabled: Boolean = true,
        colors: DatePickerColors? = null
    ) {
        PantrixDatePicker(
            selected = selected,
            onSelect = {},
            isDateEnabled = isDateEnabled,
            enabled = enabled,
            today = TODAY,
            colors = colors,
            tagKey = KEY
        )
    }

    @Composable
    private fun Stretch(
        selected: PantrixDateRange?,
        colors: DatePickerColors? = null
    ) {
        PantrixDatePicker(
            selectedRange = selected,
            onRangeSelect = {},
            today = TODAY,
            colors = colors,
            tagKey = KEY
        )
    }
}

private val TODAY = PantrixDate(2026, 10, 17)
private val OCT_5 = PantrixDate(2026, 10, 5)
private const val KEY = "due"
private const val ROOT = "DatePicker_due"
private const val TITLE = "$ROOT.Button_years"

private fun day(day: Int): String = "$ROOT.Day_2026_10_${day.toString().padStart(2, '0')}"

private fun year(year: Int): String = "$ROOT.Year_$year"
