package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.date.common.DatePickerPresentation
import com.pantrixui.android.components.date.elasticdatepicker.ElasticDatePicker
import com.pantrixui.android.components.date.elasticdatepicker.ElasticDatePickerLayout
import com.pantrixui.android.components.date.elasticdatepicker.ElasticDatePickerStyle
import com.pantrixui.android.components.date.elasticdatepicker.ElasticDatePickerUpdateButton
import com.pantrixui.android.components.date.elasticdatepicker.ElasticOptions
import com.pantrixui.android.components.date.elasticdatepicker.ElasticQuickMenuScope
import com.pantrixui.android.components.date.elasticdatepicker.ElasticQuickPanel
import com.pantrixui.android.components.date.elasticdatepicker.ElasticTimeWindowButtons
import com.pantrixui.android.components.date.elasticdatepicker.PantrixAutoRefresh
import com.pantrixui.android.components.date.elasticdatepicker.PantrixElasticDatePicker
import com.pantrixui.android.components.date.elasticdatepicker.PantrixQuickRange
import com.pantrixui.android.components.date.elasticdatepicker.utcName
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.date.PantrixTimePoint.Absolute
import com.pantrixui.android.foundation.date.PantrixTimePoint.Now
import com.pantrixui.android.foundation.date.PantrixTimePoint.Relative
import com.pantrixui.android.foundation.date.PantrixTimeRange
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Days
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Minutes
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

/**
 * What an elastic date picker's field and quick menu are made of beyond the range, after Elastic UI's: the quick
 * menu's button alone, the time window buttons and what they hand over, panels of the caller's own and a menu in its
 * order, the time zone named in the ends' panels and the difference the moments are in, and the words of a picker
 * that takes no choice.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ElasticDatePickerLayoutTest {
    private val changes = mutableListOf<PantrixTimeRange>()

    @Composable
    private fun Picker(
        range: PantrixTimeRange = LAST_QUARTER,
        enabled: Boolean = true,
        layout: ElasticDatePickerLayout = ElasticDatePickerLayout.Full,
        timeWindowButtons: ElasticTimeWindowButtons? = null,
        customQuickPanels: List<ElasticQuickPanel> = emptyList(),
        quickMenu: (@Composable ElasticQuickMenuScope.() -> Unit)? = null,
        timeZoneName: String? = null,
        disabledText: String? = null
    ) {
        ElasticDatePicker(
            range = range,
            onRangeChange = { changes += it },
            modifier = Modifier,
            options = ElasticOptions(
                commonlyUsed = PantrixQuickRange.commonlyUsed(PantrixTheme.strings),
                recentlyUsed = null,
                updateButton = ElasticDatePickerUpdateButton.Text,
                presentation = DatePickerPresentation.Popover,
                loading = false,
                enabled = enabled,
                minDate = null,
                maxDate = null,
                roundRelativeUnits = true,
                firstDayOfWeek = null,
                is24Hour = true,
                layout = layout,
                timeWindowButtons = timeWindowButtons,
                customQuickPanels = customQuickPanels,
                quickMenu = quickMenu,
                timeZoneName = timeZoneName,
                disabledText = disabledText
            ),
            onRefresh = null,
            style = null,
            colors = null,
            tagKey = KEY,
            clock = CLOCK,
            offsetAt = { 3.hours }
        )
    }

    private fun ComposeUiTest.show(content: @Composable () -> Unit) {
        setContent { TestTheme(content = content) }
    }

    private fun ComposeUiTest.part(name: String) = onNodeWithTag("$ROOT.$name")

    /** The quick menu's button alone, with the button beside it: no range in the field, and the menu opens. */
    @Test
    fun a_field_of_the_quick_menu_s_button_alone() = runComposeUiTest {
        show { Picker(layout = ElasticDatePickerLayout.QuickSelectOnly) }
        part("Button_name").assertDoesNotExist()
        part("Button_start").assertDoesNotExist()
        onNodeWithTag("Button_${KEY}_update").assertExists()
        assertTrue(onNodeWithTag(ROOT).getUnclippedBoundsInRoot().width < 200.dp, "as wide as it needs")
        part("Button_quick_menu").performClick()
        onNodeWithTag("Button_${KEY}_quick_apply").assertExists()
    }

    /**
     * A field the style does not let fill its width is as wide as the quick menu's button and the range's name, and
     * grows with the name; one that fills it takes its whole room, up to the style's widest.
     */
    @Test
    fun a_field_that_does_not_fill_its_width_is_as_wide_as_what_it_shows() = runComposeUiTest {
        var fills by mutableStateOf<Boolean?>(null)
        var range by mutableStateOf(LAST_QUARTER)
        show {
            Box(Modifier.width(600.dp)) {
                PantrixElasticDatePicker(
                    range = range,
                    onRangeChange = {},
                    updateButton = ElasticDatePickerUpdateButton.None,
                    style = ElasticDatePickerStyle(fillsWidth = fills),
                    tagKey = KEY
                )
            }
        }

        fun width(): Dp = onNodeWithTag(ROOT).getUnclippedBoundsInRoot().width
        assertEquals(560.dp, width(), "a field that fills its room up to the style's widest")
        fills = false
        waitForIdle()
        val quarter = width()
        assertTrue(quarter < 300.dp, "a field as wide as the quick menu's button and the range's name: $quarter")
        val name = part("Button_name").getUnclippedBoundsInRoot()
        assertTrue(name.right <= onNodeWithTag(ROOT).getUnclippedBoundsInRoot().right, "the name, whole in the field")
        range = PantrixTimeRange(Relative(0, Days, Days), Relative(0, Days, Days))
        waitForIdle()
        assertTrue(width() != quarter, "a field that follows its name: ${width()} after $quarter")
    }

    /** By default ‹, zoom out and ›, in that order after the button beside the field; zoom in where asked for. */
    @Test
    fun the_time_window_buttons_stand_in_elastic_ui_s_order() = runComposeUiTest {
        show { Picker(timeWindowButtons = ElasticTimeWindowButtons(zoomIn = true)) }
        val update = onNodeWithTag("Button_${KEY}_update").getUnclippedBoundsInRoot()
        val lefts = listOf("previous", "zoom_in", "zoom_out", "next").map {
            part("Button_window_$it").getUnclippedBoundsInRoot().left
        }
        assertTrue(lefts.first() >= update.right, "after the button beside the field")
        assertEquals(lefts.sorted(), lefts)
        part("Button_window_zoom_out").assert(
            SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf("Zoom out"))
        )
    }

    /** They go under a field they would leave no room, and stay beside a wide one and one that shows no range. */
    @Test
    fun the_time_window_buttons_go_under_a_field_they_would_leave_no_room() = runComposeUiTest {
        var width by mutableStateOf(320.dp)
        var layout by mutableStateOf(ElasticDatePickerLayout.Full)
        show {
            Box(Modifier.width(width)) { Picker(layout = layout, timeWindowButtons = ElasticTimeWindowButtons()) }
        }

        fun menu() = part("Button_quick_menu").getUnclippedBoundsInRoot()

        fun buttons() = part("Button_window_previous").getUnclippedBoundsInRoot()

        fun update(kind: String) = onNodeWithTag("${kind}_${KEY}_update").getUnclippedBoundsInRoot()
        assertTrue(buttons().top >= menu().bottom, "under the field: ${buttons()} and ${menu()}")
        assertTrue(update("IconButton").left - menu().right > 150.dp, "the range has the room they had")
        width = 700.dp
        waitForIdle()
        assertTrue(buttons().top < menu().bottom && buttons().left >= update("Button").right, "beside a wide field")
        width = 320.dp
        layout = ElasticDatePickerLayout.QuickSelectOnly
        waitForIdle()
        assertTrue(buttons().top < menu().bottom && buttons().left >= update("IconButton").right, "with no range")
    }

    @Test
    fun zoom_in_is_left_out_unless_asked_for_and_none_at_all_without_the_buttons() = runComposeUiTest {
        show { Picker(timeWindowButtons = ElasticTimeWindowButtons()) }
        part("Button_window_zoom_in").assertDoesNotExist()
        part("Button_window_previous").assertExists()
        assertFailsWith<IllegalArgumentException> { ElasticTimeWindowButtons(zoomFactor = 0.0) }
        assertEquals(1.0, ElasticTimeWindowButtons(zoomFactor = 1.0).zoomFactor, "all of the range at most")
        assertFailsWith<IllegalArgumentException> { ElasticTimeWindowButtons(zoomFactor = 1.5) }
    }

    /**
     * The last 15 minutes, from 11:10:30.250 to 11:25:30.250: ‹ hands over the quarter of an hour before as moments,
     * zoom out adds a quarter of the length at each end, and zoom in takes as much from them.
     */
    @Test
    fun the_time_window_buttons_move_and_zoom_the_range_as_moments() = runComposeUiTest {
        show { Picker(timeWindowButtons = ElasticTimeWindowButtons(zoomIn = true)) }
        part("Button_window_previous").performClick()
        part("Button_window_zoom_out").performClick()
        part("Button_window_zoom_in").performClick()
        part("Button_window_next").performClick()
        assertEquals(
            listOf(
                between("2026-10-17T10:55:30.250Z", "2026-10-17T11:10:30.250Z"),
                between("2026-10-17T11:06:45.250Z", "2026-10-17T11:29:15.250Z"),
                between("2026-10-17T11:14:15.250Z", "2026-10-17T11:21:45.250Z"),
                between("2026-10-17T11:25:30.250Z", "2026-10-17T11:40:30.250Z")
            ),
            changes
        )
        part("Button_window_next").assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
    }

    /** A range of no length is not moved or narrowed, and is widened by half a second at each end. */
    @Test
    fun a_range_of_no_length_is_only_widened() = runComposeUiTest {
        show { Picker(range = PantrixTimeRange(Now, Now), timeWindowButtons = ElasticTimeWindowButtons(zoomIn = true)) }
        part("Button_window_previous").assertIsNotEnabled()
        part("Button_window_zoom_in").assertIsNotEnabled()
        part("Button_window_zoom_out").assertIsEnabled().performClick()
        assertEquals(listOf(between("2026-10-17T11:25:29.750Z", "2026-10-17T11:25:30.750Z")), changes)
    }

    /** Ends out of order are neither moved nor zoomed. */
    @Test
    fun ends_out_of_order_take_no_time_window_button() = runComposeUiTest {
        val backwards = PantrixTimeRange(Relative(-10, Minutes), Relative(-30, Minutes))
        show { Picker(range = backwards, timeWindowButtons = ElasticTimeWindowButtons(zoomIn = true)) }
        for (button in listOf("previous", "zoom_in", "zoom_out", "next")) {
            part("Button_window_$button").assertIsNotEnabled()
        }
    }

    /** A panel of the caller's own stands after the ranges offered by name, its title over what it holds. */
    @Test
    fun a_panel_of_the_caller_s_own_comes_after_the_menu_s_ranges() = runComposeUiTest {
        show { Picker(customQuickPanels = listOf(ElasticQuickPanel("Saved") { PantrixText(text = "My range") })) }
        part("Button_quick_menu").performClick()
        val saved = onNodeWithText("Saved").getUnclippedBoundsInRoot()
        val lastRange = onNodeWithTag("Link_${KEY}_commonly_used_7").getUnclippedBoundsInRoot()
        assertTrue(saved.top > lastRange.bottom, "after the ranges: $lastRange, $saved")
        assertTrue(onNodeWithText("My range").getUnclippedBoundsInRoot().top > saved.bottom, "under its title")
    }

    /**
     * A menu in the caller's order has its parts where they are called and nothing it leaves out, the menu's gap and
     * a line between each two.
     */
    @Test
    fun a_menu_in_the_caller_s_order() = runComposeUiTest {
        var gap = 0.dp
        show {
            gap = PantrixTheme.spacing.md
            Picker(
                customQuickPanels = listOf(ElasticQuickPanel("Saved") { PantrixText(text = "My range") }),
                quickMenu = {
                    CustomPanels()
                    Panel("Own") { PantrixText(text = "Of my own") }
                    QuickSelect()
                }
            )
        }
        part("Button_quick_menu").performClick()
        val saved = onNodeWithText("My range").getUnclippedBoundsInRoot()
        val own = onNodeWithText("Own").getUnclippedBoundsInRoot()
        val quick = onNodeWithTag("Select_${KEY}_direction").getUnclippedBoundsInRoot()
        assertTrue(saved.bottom < own.top && own.bottom < quick.top, "in the caller's order")
        onNodeWithTag("Link_${KEY}_commonly_used_0").assertDoesNotExist()
        // The menu's gap, a line, and the gap again between the panel's last words and the next part's heading.
        assertEquals(gap + 1.dp + gap, own.top - saved.bottom)
    }

    /** The ends' panels name the time zone with its difference from UTC now, and it changes nothing of the range. */
    @Test
    fun the_ends_panels_name_the_time_zone() = runComposeUiTest {
        show { Picker(timeZoneName = "Europe/Istanbul") }
        part("Button_name").performClick()
        part("Text_start_time_zone").assert(hasText("Time zone: Europe/Istanbul (UTC+03:00)"))
    }

    @Test
    fun a_difference_from_utc_is_written_with_its_sign_hours_and_minutes() {
        assertEquals("UTC+03:00", PantrixStrings.English.utcName(3.hours))
        assertEquals("UTC-05:30", PantrixStrings.English.utcName(-(5.hours + 30.minutes)))
        assertEquals("UTC+00:00", PantrixStrings.English.utcName(Duration.ZERO))
        assertEquals("UTC+10:00", PantrixStrings.English.utcName(10.hours))
        assertEquals("UTC-09:30", PantrixStrings.English.utcName(-(9.hours + 30.minutes)))
        assertEquals("UTC+٠٣:٠٠", PantrixStrings.Arabic.utcName(3.hours))
    }

    /** The moments are read and written in the difference the picker is given, and in the device's without one. */
    @Test
    fun the_moments_are_in_the_difference_given() = runComposeUiTest {
        val morning = between("2026-10-15T06:30:00Z", "2026-10-15T07:30:00Z")
        show {
            PantrixElasticDatePicker(range = morning, onRangeChange = {}, utcOffset = { Duration.ZERO }, tagKey = KEY)
        }
        val words = part("Button_start").fetchSemanticsNode().config[SemanticsProperties.ContentDescription].single()
        assertTrue("06:30" in words, words)
    }

    /**
     * The public call hands each of its later parameters on: the refresh by itself and its change and least, the time
     * window buttons, panels of its own and the time zone's name.
     */
    @Test
    fun the_public_call_hands_on_the_refresh_the_buttons_the_panels_and_the_zone() = runComposeUiTest {
        val set = mutableListOf<PantrixAutoRefresh>()
        show {
            PantrixElasticDatePicker(
                range = LAST_QUARTER,
                onRangeChange = {},
                tagKey = KEY,
                autoRefresh = PantrixAutoRefresh(every = 45, paused = false),
                onAutoRefreshChange = { set += it },
                minAutoRefresh = 30.seconds,
                timeWindowButtons = ElasticTimeWindowButtons(),
                customQuickPanels = listOf(ElasticQuickPanel("Saved") { PantrixText(text = "My range") }),
                timeZoneName = "Europe/Istanbul"
            )
        }
        part("Button_auto_refresh").assertExists()
        part("Button_window_previous").assertExists()
        part("Button_quick_menu").performClick()
        onNodeWithText("Saved").assertExists()
        onNodeWithTag("TextField_${KEY}_auto_refresh_amount").performTextReplacement("10")
        assertEquals(emptyList(), set, "shorter than the least")
        onNodeWithTag("TextField_${KEY}_auto_refresh_amount").performTextReplacement("50")
        assertEquals(listOf(PantrixAutoRefresh(every = 50, paused = false)), set)
        part("Button_name").performClick()
        part("Text_start_time_zone").assertExists()
    }

    /** The public call hands on its layout, its order of the quick menu, and the words of a picker that takes none. */
    @Test
    fun the_public_call_hands_on_the_layout_the_menu_s_order_and_the_disabled_words() = runComposeUiTest {
        var enabled by mutableStateOf(true)
        show {
            PantrixElasticDatePicker(
                range = LAST_QUARTER,
                onRangeChange = {},
                enabled = enabled,
                tagKey = KEY,
                layout = if (enabled) ElasticDatePickerLayout.QuickSelectOnly else ElasticDatePickerLayout.Full,
                quickMenu = { QuickSelect() },
                disabledText = "All time"
            )
        }
        part("Button_name").assertDoesNotExist()
        part("Button_quick_menu").performClick()
        onNodeWithTag("Select_${KEY}_direction").assertExists()
        onNodeWithTag("Link_${KEY}_commonly_used_0").assertDoesNotExist()
        enabled = false
        waitForIdle()
        part("Text_disabled").assert(hasAnyDescendant(hasText("All time")))
    }

    /** A picker that takes no choice shows its own words in the place of the range, where it was given them. */
    @Test
    fun a_picker_that_takes_no_choice_shows_its_own_words() = runComposeUiTest {
        show { Picker(enabled = false, disabledText = "All time") }
        part("Text_disabled").assert(hasAnyDescendant(hasText("All time")))
        part("Button_name").assertDoesNotExist()
        part("Button_quick_menu").assertIsNotEnabled()
    }
}

private fun between(
    start: String,
    end: String
) = PantrixTimeRange(Absolute(Instant.parse(start)), Absolute(Instant.parse(end)))

private const val KEY = "range"
private const val ROOT = "ElasticDatePicker_range"
private val LAST_QUARTER = PantrixTimeRange(Relative(-15, Minutes), Now)
private val CLOCK = object : Clock {
    override fun now(): Instant = Instant.parse("2026-10-17T11:25:30.250Z")
}
