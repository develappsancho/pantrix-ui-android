package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.date.common.DatePickerPresentation
import com.pantrixui.android.components.date.elasticdatepicker.ElasticDatePicker
import com.pantrixui.android.components.date.elasticdatepicker.ElasticDatePickerUpdateButton
import com.pantrixui.android.components.date.elasticdatepicker.ElasticOptions
import com.pantrixui.android.components.date.elasticdatepicker.PantrixElasticDatePicker
import com.pantrixui.android.components.date.elasticdatepicker.PantrixQuickRange
import com.pantrixui.android.components.date.elasticdatepicker.PantrixRecentRanges
import com.pantrixui.android.components.date.elasticdatepicker.nowAsItPasses
import com.pantrixui.android.components.date.elasticdatepicker.shares
import com.pantrixui.android.components.date.elasticdatepicker.stepOf
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.foundation.adaptive.LocalPantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.date.LocalPantrixClock
import com.pantrixui.android.foundation.date.PantrixClock
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.date.PantrixTimePoint
import com.pantrixui.android.foundation.date.PantrixTimePoint.Absolute
import com.pantrixui.android.foundation.date.PantrixTimePoint.Now
import com.pantrixui.android.foundation.date.PantrixTimePoint.Relative
import com.pantrixui.android.foundation.date.PantrixTimeRange
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Days
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Hours
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Minutes
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.pressBesideThePopup
import com.pantrixui.android.testing.untilShown
import kotlinx.coroutines.CompletableDeferred
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

/**
 * An elastic date picker, as Elastic UI's works: the range's name in the field until it is pressed, the ends and their
 * tabs, the quick menu that hands a range over at once, an edit that waits for Update and one that takes nothing,
 * Refresh, the states that hold it, a sheet in place of a popover, and the button that is its icon in a narrow place.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every behaviour of the picker: its field, its panels, its quick menu and its presses.
class ElasticDatePickerTest {
    private val analytics = RecordingAnalytics()
    private val changes = mutableListOf<PantrixTimeRange>()

    /** The theme's `md` where a test reads it: the quick menu's gap between its parts. */
    private var gap = 0.dp

    @Composable
    private fun Picker(
        range: PantrixTimeRange,
        recentlyUsed: PantrixRecentRanges? = null,
        updateButton: ElasticDatePickerUpdateButton = ElasticDatePickerUpdateButton.Text,
        presentation: DatePickerPresentation = DatePickerPresentation.Popover,
        loading: Boolean = false,
        enabled: Boolean = true,
        onRefresh: (suspend () -> Unit)? = null,
        firstDayOfWeek: Int? = null,
        is24Hour: Boolean = true,
        width: Dp = Dp.Unspecified,
        minDate: PantrixDate? = null,
        maxDate: PantrixDate? = null,
        onRangeChange: (PantrixTimeRange) -> Unit = { changes += it }
    ) {
        CompositionLocalProvider(LocalPantrixWindow provides PantrixWindow(DpSize(1000.dp, 900.dp))) {
            ElasticDatePicker(
                range = range,
                onRangeChange = onRangeChange,
                modifier = if (width == Dp.Unspecified) Modifier else Modifier.width(width),
                options = ElasticOptions(
                    commonlyUsed = PantrixQuickRange.commonlyUsed(PantrixTheme.strings),
                    recentlyUsed = recentlyUsed,
                    updateButton = updateButton,
                    presentation = presentation,
                    loading = loading,
                    enabled = enabled,
                    minDate = minDate,
                    maxDate = maxDate,
                    roundRelativeUnits = true,
                    firstDayOfWeek = firstDayOfWeek,
                    is24Hour = is24Hour
                ),
                onRefresh = onRefresh,
                style = null,
                colors = null,
                tagKey = KEY,
                clock = CLOCK,
                offsetAt = ISTANBUL
            )
        }
    }

    /**
     * What is written of an end that moves with the clock stays true on a screen that is left open: it is written anew
     * as each minute passes, and as each second does while a panel shows the moment the end falls on. A picker of two
     * moments asks for the time no more.
     */
    @Test
    fun the_words_of_a_moving_end_follow_the_clock() = runComposeUiTest {
        val start = CLOCK.now()
        var now = start
        val clock = object : Clock {
            override fun now(): Instant = now
        }
        val seen = mutableListOf<Instant>()
        var step by mutableStateOf<Duration?>(1.minutes)
        setContent { seen += nowAsItPasses(clock, step) }
        waitForIdle()
        assertEquals(listOf(start), seen)
        now += 61.seconds
        mainClock.advanceTimeBy(61_000)
        waitForIdle()
        assertEquals(now, seen.last())
        step = null
        waitForIdle()
        val asked = seen.size
        now += 5.minutes
        mainClock.advanceTimeBy(300_000)
        waitForIdle()
        assertEquals(asked, seen.size)
    }

    @Test
    fun a_picker_asks_the_time_as_often_as_what_it_shows_changes() {
        val moment = PantrixTimePoint.Absolute(CLOCK.now())
        assertEquals(1.minutes, stepOf(LAST_QUARTER, isOpen = false))
        assertEquals(1.seconds, stepOf(LAST_QUARTER, isOpen = true))
        assertEquals(null, stepOf(PantrixTimeRange(moment, moment), isOpen = false))
    }

    private fun ComposeUiTest.show(content: @Composable () -> Unit) {
        setContent { TestTheme(analytics = analytics, content = content) }
    }

    private fun ComposeUiTest.part(name: String) = onNodeWithTag("$ROOT.$name")

    private fun ComposeUiTest.control(tag: String) = onNodeWithTag(tag)

    private fun ComposeUiTest.said(
        name: String,
        words: String
    ) = part(name).assert(SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf(words)))

    private fun ComposeUiTest.state(
        name: String,
        state: String?
    ) = part(name).assert(
        if (state == null) {
            SemanticsMatcher.keyNotDefined(SemanticsProperties.StateDescription)
        } else {
            SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, state)
        }
    )

    /** Escape on what has the focus in an open panel: the panel closes, and an edit made in it still waits. */
    private fun ComposeUiTest.closeWith(tag: String) {
        control(tag).requestFocus()
        control(tag).performKeyInput { pressKey(Key.Escape) }
    }

    private val actions get() = analytics.eventsOf("ElasticDatePicker").map { it.action }

    /** A range with a name stands in the field by it; Refresh with no `onRefresh` hands the same range over. */
    @Test
    fun the_field_shows_the_range_s_name_and_refreshes() = runComposeUiTest {
        show { Picker(LAST_QUARTER) }
        part("Button_name").assert(hasText("Last 15 minutes"))
        part("Button_start").assertDoesNotExist()
        said("Button_quick_menu", "Date quick select")
        control("Button_${KEY}_update").assert(hasText("Refresh")).performClick()
        assertEquals(listOf(LAST_QUARTER), changes)
        assertEquals(listOf("refresh"), actions)
        onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion)).assertCountEquals(0)
    }

    /** A range with no name is its two ends in the field, each a button by its name and its words. */
    @Test
    fun a_range_with_no_name_shows_its_ends() = runComposeUiTest {
        show { Picker(PantrixTimeRange(Relative(-90, Minutes), Relative(-30, Minutes))) }
        part("Button_name").assertDoesNotExist()
        said("Button_start", "Start date, ~ 2 hours ago")
        said("Button_end", "End date, ~ 30 minutes ago")
        state("Button_start", null)
    }

    /** A press on the name shows the two ends and opens the start's panel; closing it brings the name back. */
    @Test
    fun the_name_opens_the_start_and_comes_back_when_it_closes() = runComposeUiTest {
        show { Picker(LAST_QUARTER) }
        part("Button_name").performClick()
        said("Button_start", "Start date, ~ 15 minutes ago")
        said("Button_end", "End date, now")
        control("TextField_${KEY}_start_amount").assert(hasText("15"))
        closeWith("TextField_${KEY}_start_amount")
        waitForIdle()
        part("Button_name").assert(hasText("Last 15 minutes"))
        part("Button_start").assertDoesNotExist()
        assertEquals(listOf("open"), actions)
    }

    /**
     * A press outside an open panel does what it presses as well, as Elastic UI's does: one press on the other end
     * opens that end's panel in the place of the first.
     */
    @Test
    fun one_press_on_the_other_end_opens_its_panel() = runComposeUiTest {
        show { Picker(UNNAMED) }
        part("Button_start").performClick()
        control("Popover_${KEY}_start").assertExists()
        part("Button_end").performClick()
        waitForIdle()
        control("Popover_${KEY}_start").assertDoesNotExist()
        control("TextField_${KEY}_end_amount").assert(hasText("30"))
        assertEquals(listOf("open", "open"), actions)
    }

    /**
     * A range with a name keeps its ends in the field while the press that closes a panel is on it: the end pressed
     * is still there when the press is done, and its panel opens.
     */
    @Test
    fun a_named_range_keeps_its_ends_under_the_press() = runComposeUiTest {
        show { Picker(LAST_QUARTER) }
        part("Button_name").performClick()
        pressBesideThePopup("$ROOT.Button_end")
        control("Popover_${KEY}_start").assertDoesNotExist()
        control("Button_${KEY}_end_to_now").assertExists()
        part("Button_name").assertDoesNotExist()
    }

    /** One press on the button of the panel that is open closes it, and does not open it again. */
    @Test
    fun one_press_on_the_open_panel_s_button_closes_it() = runComposeUiTest {
        show { Picker(UNNAMED) }
        part("Button_start").performClick()
        pressBesideThePopup("$ROOT.Button_start")
        control("Popover_${KEY}_start").assertDoesNotExist()
        part("Button_quick_menu").performClick()
        control("Popover_${KEY}_quick_menu").assertExists()
        pressBesideThePopup("$ROOT.Button_quick_menu")
        control("Popover_${KEY}_quick_menu").assertDoesNotExist()
        assertEquals(listOf("open", "open"), actions)
    }

    /** With the quick menu open, one press on the name opens the start's panel in the menu's place. */
    @Test
    fun one_press_on_the_name_goes_from_the_quick_menu_to_the_start() = runComposeUiTest {
        show { Picker(LAST_QUARTER) }
        part("Button_quick_menu").performClick()
        pressBesideThePopup("$ROOT.Button_name")
        control("Popover_${KEY}_quick_menu").assertDoesNotExist()
        control("TextField_${KEY}_start_amount").assert(hasText("15"))
    }

    /** One press on the button beside the field while a panel is open: Refresh refreshes, Update takes the edit. */
    @Test
    fun one_press_on_update_takes_the_edit_and_closes_the_panel() = runComposeUiTest {
        var range by mutableStateOf(LAST_QUARTER)
        show {
            Picker(range, onRangeChange = {
                changes += it
                range = it
            })
        }
        part("Button_name").performClick()
        pressBesideThePopup("Button_${KEY}_update")
        assertEquals(listOf(LAST_QUARTER), changes)
        control("Popover_${KEY}_start").assertDoesNotExist()
        part("Button_name").performClick()
        control("TextField_${KEY}_start_amount").performTextReplacement("30")
        pressBesideThePopup("Button_${KEY}_update")
        assertEquals(listOf(LAST_QUARTER, PantrixTimeRange(Relative(-30, Minutes), Now)), changes)
        control("Popover_${KEY}_start").assertDoesNotExist()
        part("Button_name").assert(hasText("Last 30 minutes"))
    }

    /** A press beside the picker closes its panel and presses what it lands on; the edit made in the panel waits. */
    @Test
    fun a_press_beside_the_picker_closes_the_panel_and_is_the_app_s_too() = runComposeUiTest {
        var pressed = 0
        show {
            // Over the picker: its panels open under it.
            Column {
                PantrixButton(text = "Elsewhere", onClick = { pressed++ }, tagKey = "elsewhere")
                Picker(LAST_QUARTER)
            }
        }
        part("Button_name").performClick()
        control("TextField_${KEY}_start_amount").performTextReplacement("30")
        pressBesideThePopup("Button_elsewhere")
        assertEquals(1, pressed)
        control("Popover_${KEY}_start").assertDoesNotExist()
        state("Button_start", "Needs updating")
    }

    /** Apply in an end's panel takes the edit that waits and closes the panel, as Update would. */
    @Test
    fun apply_in_an_end_s_panel_takes_the_edit_and_closes_it() = runComposeUiTest {
        var range by mutableStateOf(LAST_QUARTER)
        show {
            Picker(range, onRangeChange = {
                changes += it
                range = it
            })
        }
        part("Button_name").performClick()
        control("TextField_${KEY}_start_amount").performTextReplacement("30")
        control("Button_${KEY}_start_apply").assertIsEnabled().performClick()
        waitForIdle()
        assertEquals(listOf(PantrixTimeRange(Relative(-30, Minutes), Now)), changes)
        control("Popover_${KEY}_start").assertDoesNotExist()
        part("Button_name").assert(hasText("Last 30 minutes"))
    }

    /** With no edit waiting, Apply closes the panel and hands nothing over; with the ends out of order it is off. */
    @Test
    fun apply_closes_a_panel_with_no_edit_and_takes_no_ends_out_of_order() = runComposeUiTest {
        show { Picker(UNNAMED) }
        part("Button_start").performClick()
        control("Button_${KEY}_start_apply").assertIsEnabled().performClick()
        waitForIdle()
        control("Popover_${KEY}_start").assertDoesNotExist()
        assertEquals(emptyList(), changes)
        part("Button_end").performClick()
        control("TextField_${KEY}_end_amount").performTextReplacement("120")
        control("Button_${KEY}_end_apply").assertIsNotEnabled()
    }

    /** Now's tab has no Apply: its button makes the end now, hands the range over and closes the panel. */
    @Test
    fun now_s_button_makes_the_end_now_and_takes_it() = runComposeUiTest {
        show { Picker(UNNAMED) }
        part("Button_end").performClick()
        control("Tabs_${KEY}_end_tab.Tab_end_now").performClick()
        waitForIdle()
        control("Button_${KEY}_end_apply").assertDoesNotExist()
        control("Button_${KEY}_end_to_now").performClick()
        waitForIdle()
        assertEquals(listOf(PantrixTimeRange(Relative(-90, Minutes), Now)), changes)
        control("Popover_${KEY}_end").assertDoesNotExist()
    }

    /** A start made now, after an end half an hour ago, cannot be taken: the panel stays and the field says so. */
    @Test
    fun now_s_button_takes_no_ends_out_of_order() = runComposeUiTest {
        show { Picker(UNNAMED) }
        part("Button_start").performClick()
        control("Tabs_${KEY}_start_tab.Tab_start_now").performClick()
        control("Button_${KEY}_start_to_now").performClick()
        waitForIdle()
        assertEquals(emptyList(), changes)
        control("Popover_${KEY}_start").assertExists()
        state("Button_start", "Invalid date")
        control("Button_${KEY}_update").assertIsNotEnabled()
    }

    /** The end's name before a moment keeps the field's own room from the field's edge, as its text does elsewhere. */
    @Test
    fun the_end_s_name_keeps_the_field_s_room_from_its_edge() = runComposeUiTest {
        var room = 0.dp
        show {
            room = PantrixTheme.style(TextFieldStyle).horizontalPadding
            Picker(UNNAMED)
        }
        part("Button_start").performClick()
        val field = control("TextField_${KEY}_start_falls").getUnclippedBoundsInRoot()
        val name = onNodeWithText("Start date", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertEquals(room, name.left - field.left)
    }

    /**
     * On a phone 411 wide the quick select's four controls share one row, Apply after the unit: it is the room that
     * decides.
     */
    @Test
    @Config(qualifiers = PHONE_411)
    fun the_quick_select_is_one_row_where_its_four_controls_fit() = runComposeUiTest {
        openTheQuickMenuOnAPhone()
        val unit = control("Select_${KEY}_unit").getUnclippedBoundsInRoot()
        val apply = control("Button_${KEY}_quick_apply").getUnclippedBoundsInRoot()
        val menu = control("Popover_${KEY}_quick_menu").getUnclippedBoundsInRoot()
        assertTrue(apply.left >= unit.right, "beside the unit: $unit, $apply")
        assertEquals((unit.top + unit.bottom) / 2, (apply.top + apply.bottom) / 2, "on the same line")
        assertTrue(apply.right <= menu.right, "inside the menu: $menu, $apply")
        val next = control("Link_${KEY}_commonly_used_0").getUnclippedBoundsInRoot()
        assertTrue(next.top >= unit.bottom, "the row as tall as its tallest control: $unit, $next")
    }

    /**
     * A range offered by name is a row of a line of its words and the theme's `sm`, 28 tall, on a phone as under a
     * pointer, as close as Elastic UI sets its links; Android's touch target is 48.
     */
    @Test
    @Config(qualifiers = PHONE_411)
    fun the_quick_menu_s_ranges_are_28_tall_on_a_phone() = runComposeUiTest {
        openTheQuickMenuOnAPhone()
        assertEquals(28.dp, control("Link_${KEY}_commonly_used_0").getUnclippedBoundsInRoot().height)
        assertEquals(28.dp, control("Link_${KEY}_commonly_used_7").getUnclippedBoundsInRoot().height)
    }

    /** A range used lately is a row 28 tall on Android as well. */
    @Test
    @Config(qualifiers = PHONE_411)
    fun the_ranges_used_lately_are_28_tall_on_a_phone() = runComposeUiTest {
        val recent = PantrixRecentRanges().apply { record(PantrixTimeRange(Relative(-30, Minutes), Now)) }
        openTheQuickMenuOnAPhone(recentlyUsed = recent)
        assertEquals(28.dp, control("Link_${KEY}_recently_used_0").getUnclippedBoundsInRoot().height)
    }

    /** With a mouse a range's row is the same 28. */
    @Test
    fun the_quick_menu_s_ranges_are_28_tall_under_a_pointer() = runComposeUiTest {
        show { Picker(LAST_QUARTER) }
        part("Button_quick_menu").performClick()
        assertEquals(28.dp, control("Link_${KEY}_commonly_used_0").getUnclippedBoundsInRoot().height)
    }

    /**
     * On a phone 360 wide the four do not have what they need: Apply is its tick alone, named Apply, on the same line,
     * and the selects keep their words whole.
     */
    @Test
    @Config(qualifiers = PHONE_360)
    fun apply_is_its_tick_alone_where_the_four_do_not_fit() = runComposeUiTest {
        openTheQuickMenuOnAPhone()
        val unit = control("Select_${KEY}_unit").getUnclippedBoundsInRoot()
        val apply = control("Button_${KEY}_quick_apply")
        apply.assert(hasContentDescription("Apply"))
        onAllNodes(hasText("Apply", substring = true), useUnmergedTree = true).assertCountEquals(0)
        val tick = apply.getUnclippedBoundsInRoot()
        assertEquals(tick.height, tick.width, "a square")
        assertTrue(tick.left >= unit.right, "beside the unit: $unit, $tick")
        assertEquals((unit.top + unit.bottom) / 2, (tick.top + tick.bottom) / 2, "on the same line")
        listOf("Last", "minutes").forEach { words ->
            val laidOut = SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult)
            val shown = onNode(hasText(words) and laidOut, useUnmergedTree = true).textLayout()
            assertFalse(shown.hasVisualOverflow, "$words whole")
        }
    }

    /**
     * The quick menu of a picker on the last 15 minutes open, on the phone the test's qualifiers give: one 411 wide by
     * 800, [PHONE_411], or 360 wide, [PHONE_360].
     */
    private fun ComposeUiTest.openTheQuickMenuOnAPhone(recentlyUsed: PantrixRecentRanges? = null) {
        setContent {
            TestTheme {
                gap = PantrixTheme.spacing.md
                Picker(LAST_QUARTER, recentlyUsed = recentlyUsed)
            }
        }
        part("Button_quick_menu").performClick()
        waitForIdle()
    }

    /** A select in the quick menu opens its list beside its own box, and not somewhere else in the window. */
    @Test
    fun a_select_in_a_panel_opens_its_list_at_its_box() = runComposeUiTest {
        show { Picker(LAST_QUARTER) }
        part("Button_quick_menu").performClick()
        control("Select_${KEY}_direction").performClick()
        waitForIdle()
        // The box is in the menu's window and the list in a window of its own: they are found on the screen, at a pixel
        // to a dp.
        val box = control("Select_${KEY}_direction").fetchSemanticsNode().boundsOnTheScreen
        val list = control("SelectList_${KEY}_direction").fetchSemanticsNode().boundsOnTheScreen
        assertTrue(list.top >= box.bottom || list.bottom <= box.top, "beside the box: $box, $list")
        assertTrue(list.top - box.bottom < 16f || box.top - list.bottom < 16f, "next to it: $box, $list")
    }

    /** The three controls before Apply share the row in the measure of what each wants, more of it or less. */
    @Test
    fun the_quick_select_s_controls_share_the_row() {
        // 400 for the 291 wanted: 98 · 400 / 291 is 134 and 129 · 400 / 291 is 177, the amount what is left.
        assertEquals(listOf(134, 89, 177), shares(intArrayOf(98, 64, 129), room = 400).toList())
        // 265 of the 291: 98 · 265 / 291 is 89 and 129 · 265 / 291 is 117.
        assertEquals(listOf(89, 59, 117), shares(intArrayOf(98, 64, 129), room = 265).toList())
        assertEquals(listOf(0, 0, 0), shares(intArrayOf(98, 64, 129), room = 0).toList())
    }

    /** A named range is handed over at once, closes the menu and is recorded; the menu then lists it by its name. */
    @Test
    fun the_quick_menu_hands_a_range_over_at_once() = runComposeUiTest {
        val recent = PantrixRecentRanges()
        var range by mutableStateOf(LAST_QUARTER)
        show {
            Picker(range, recentlyUsed = recent, onRangeChange = {
                changes += it
                range = it
            })
        }
        part("Button_quick_menu").performClick()
        control("Link_${KEY}_recently_used_0").assertDoesNotExist()
        control("Link_${KEY}_commonly_used_0").assert(hasText("Today")).performClick()
        assertEquals(listOf(TODAY), changes)
        assertEquals(listOf(TODAY), recent.ranges)
        assertEquals(listOf("open", "select"), actions)
        control("Link_${KEY}_commonly_used_0").assertDoesNotExist()
        part("Button_name").assert(hasText("Today"))
        part("Button_quick_menu").performClick()
        control("Link_${KEY}_commonly_used_4").assert(hasText("Yesterday"))
        control("Link_${KEY}_recently_used_0").assert(hasText("Today")).performClick()
        assertEquals(listOf(TODAY, TODAY), changes)
        assertEquals(listOf(TODAY), recent.ranges, "a range used again is listed once")
    }

    /** The quick select hands over the last or next amount it is given, digits only, and takes no amount of nought. */
    @Test
    fun a_quick_select_hands_over_its_amount() = runComposeUiTest {
        show { Picker(PantrixTimeRange(Now, Relative(2, Hours))) }
        part("Button_quick_menu").performClick()
        val next = hasText("Next")
        control("Select_${KEY}_direction").assert(next or hasAnyDescendant(next))
        // The unit's words are the longest of the row's: it has the most of it, the amount the least.
        val direction = control("Select_${KEY}_direction").getUnclippedBoundsInRoot().width
        val unit = control("Select_${KEY}_unit").getUnclippedBoundsInRoot().width
        val typed = control("TextField_${KEY}_amount").getUnclippedBoundsInRoot().width
        assertTrue(typed < direction && direction < unit, "$typed, $direction, $unit")
        val amount = control("TextField_${KEY}_amount")
        amount.assert(hasText("2"))
        amount.performTextReplacement("0")
        control("Button_${KEY}_quick_apply").assertIsNotEnabled()
        amount.performTextReplacement("4x5")
        amount.assert(hasText("45"))
        control("Button_${KEY}_quick_apply").assertIsEnabled().performClick()
        assertEquals(listOf(PantrixTimeRange(Now, Relative(45, Hours))), changes, "the next amount, as on show")
        control("TextField_${KEY}_amount").assertDoesNotExist()
    }

    /** ‹ and › move the range by its own length as moments, and keep the menu open: today one back is yesterday. */
    @Test
    fun the_window_buttons_move_the_range_by_its_length() = runComposeUiTest {
        var range by mutableStateOf(LAST_QUARTER)
        show {
            Picker(range, onRangeChange = {
                changes += it
                range = it
            })
        }
        part("Button_quick_menu").performClick()
        control("IconButton_${KEY}_previous").performClick()
        assertEquals(between("2026-10-17T10:55:30.250Z", "2026-10-17T11:10:30.250Z"), changes.last())
        control("IconButton_${KEY}_next").performClick()
        control("IconButton_${KEY}_next").performClick()
        assertEquals(between("2026-10-17T11:25:30.250Z", "2026-10-17T11:40:30.250Z"), changes.last())
        range = TODAY
        waitForIdle()
        control("IconButton_${KEY}_previous").performClick()
        assertEquals(between("2026-10-15T21:00:00Z", "2026-10-16T20:59:59.999Z"), changes.last())
    }

    /**
     * An edit waits: the end says so, the button says Update, a screen reader is told, and it stays after its panel
     * closes. Update hands it over and the field shows the new range's name.
     */
    @Test
    fun an_edit_of_an_end_waits_for_update() = runComposeUiTest {
        var range by mutableStateOf(LAST_QUARTER)
        show {
            Picker(range, onRangeChange = {
                changes += it
                range = it
            })
        }
        part("Button_name").performClick()
        control("TextField_${KEY}_start_amount").performTextReplacement("30")
        assertEquals(emptyList(), changes)
        said("Button_start", "Start date, ~ 30 minutes ago")
        state("Button_start", "Needs updating")
        state("Button_end", null)
        control("Button_${KEY}_update").assert(hasText("Update"))
        onAllNodes(
            SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite) and
                SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf("Needs updating"))
        ).assertCountEquals(1)
        closeWith("TextField_${KEY}_start_amount")
        waitForIdle()
        state("Button_start", "Needs updating")
        part("Button_name").assertDoesNotExist()
        control("Button_${KEY}_update").performClick()
        assertEquals(listOf(PantrixTimeRange(Relative(-30, Minutes), Now)), changes)
        part("Button_name").assert(hasText("Last 30 minutes"))
        assertEquals(listOf("open", "select"), actions)
    }

    /** An end before the start marks both ends as invalid, and Update takes nothing. */
    @Test
    fun an_end_before_the_start_takes_nothing() = runComposeUiTest {
        show { Picker(PantrixTimeRange(Relative(-90, Minutes), Relative(-30, Minutes))) }
        part("Button_end").performClick()
        control("TextField_${KEY}_end_amount").assert(hasText("30")).performTextReplacement("120")
        state("Button_start", "Invalid date")
        state("Button_end", "Invalid date")
        control("Button_${KEY}_update").assertIsNotEnabled()
        assertEquals(emptyList(), changes)
    }

    /** With no button beside the field, each edit that can be taken is handed over at once. */
    @Test
    fun with_no_update_button_each_edit_is_handed_over() = runComposeUiTest {
        var range by mutableStateOf(PantrixTimeRange(Relative(-90, Minutes), Now))
        show {
            Picker(range, updateButton = ElasticDatePickerUpdateButton.None, onRangeChange = {
                changes += it
                range = it
            })
        }
        control("Button_${KEY}_update").assertDoesNotExist()
        part("Button_name").performClick()
        control("TextField_${KEY}_start_amount").performTextReplacement("30")
        assertEquals(listOf(PantrixTimeRange(Relative(-30, Minutes), Now)), changes)
        control("Tabs_${KEY}_start_tab.Tab_start_now").performClick()
        assertEquals(1, changes.size, "the tab of now changes nothing until its button")
        control("Button_${KEY}_start_to_now").assert(hasText("Set start date and time to now")).performClick()
        assertEquals(PantrixTimeRange(Now, Now), changes.last())
    }

    /** `onRefresh` runs on Refresh, the button held and spinning until it ends; the range is not handed over. */
    @Test
    fun a_refresh_runs_on_refresh_while_the_button_spins() = runComposeUiTest {
        val gate = CompletableDeferred<Unit>()
        var calls = 0
        show {
            Picker(LAST_QUARTER, onRefresh = {
                calls++
                gate.await()
            })
        }
        control("Button_${KEY}_update").performClick()
        waitForIdle()
        assertEquals(1, calls)
        control("Button_${KEY}_update").assertIsNotEnabled()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Loading"))
        gate.complete(Unit)
        waitForIdle()
        control("Button_${KEY}_update").assertIsEnabled()
        assertEquals(emptyList(), changes)
    }

    /** An `onRefresh` that throws stops the spinning and goes no further: the picker is there to press again. */
    @Test
    fun a_refresh_that_fails_stops_spinning_and_the_app_goes_on() = runComposeUiTest {
        var calls = 0
        show {
            Picker(LAST_QUARTER, onRefresh = {
                calls++
                error("The server is away")
            })
        }
        control("Button_${KEY}_update").performClick()
        waitForIdle()
        control("Button_${KEY}_update").assertIsEnabled().performClick()
        waitForIdle()
        assertEquals(2, calls)
        assertEquals(emptyList(), changes)
    }

    /** A picker that loads holds its button; one that takes no choice holds every part and opens nothing. */
    @Test
    fun loading_holds_the_button_and_disabled_holds_every_part() = runComposeUiTest {
        var loading by mutableStateOf(true)
        var enabled by mutableStateOf(true)
        show { Picker(LAST_QUARTER, loading = loading, enabled = enabled) }
        control("Button_${KEY}_update").assertIsNotEnabled()
        part("Button_name").assertIsEnabled()
        loading = false
        enabled = false
        waitForIdle()
        for (name in listOf("Button_quick_menu", "Button_name")) part(name).assertIsNotEnabled()
        control("Button_${KEY}_update").assertIsNotEnabled()
    }

    /** A new range from the caller drops the edit that waits. */
    @Test
    fun a_new_range_drops_the_edit_that_waits() = runComposeUiTest {
        var range by mutableStateOf(PantrixTimeRange(Relative(-90, Minutes), Relative(-30, Minutes)))
        show { Picker(range) }
        part("Button_start").performClick()
        control("TextField_${KEY}_start_amount").performTextReplacement("300")
        state("Button_start", "Needs updating")
        range = PantrixTimeRange(Relative(-2, Hours), Relative(-1, Hours))
        waitForIdle()
        said("Button_start", "Start date, ~ 2 hours ago")
        state("Button_start", null)
        control("Button_${KEY}_update").assert(hasText("Refresh"))
    }

    /**
     * The calendar's tab: a day keeps the end's time, a time of the list keeps its day, and a moment typed in either
     * form is taken; one that cannot be read is drawn as wrong and changes nothing.
     */
    @Test
    fun the_absolute_tab_takes_a_day_a_time_and_a_typed_moment() = runComposeUiTest {
        show { Picker(PantrixTimeRange(Absolute(Instant.parse("2026-10-15T11:15:00Z")), Now)) }
        said("Button_start", "Start date, Oct 15, 2026 14:15")
        part("Button_start").performClick()
        control("DatePicker_${KEY}_start_calendar.Day_2026_10_16").performClick()
        said("Button_start", "Start date, Oct 16, 2026 14:15")
        part("Time_start_14_0").assert(SemanticsMatcher.expectValue(SemanticsProperties.Selected, true))
        part("Time_start_15_30").performClick()
        said("Button_start", "Start date, Oct 16, 2026 15:30")
        // The time chosen is the half hour it falls in, the second half of its hour.
        part("Time_start_15_30").assert(SemanticsMatcher.expectValue(SemanticsProperties.Selected, true))
        part("Time_start_14_30").assert(SemanticsMatcher.expectValue(SemanticsProperties.Selected, false))
        // A time's row is 8 under Android's touch target, 40dp, as wide as its column, 80dp, its fill 4dp in at the
        // sides and 2dp above and below: the button is the fill, and the next one starts 4dp under it.
        val slot = part("Time_start_15_30").getUnclippedBoundsInRoot()
        val after = part("Time_start_16_0").getUnclippedBoundsInRoot()
        assertEquals(72.dp, slot.width, "a time fills its column")
        assertEquals(36.dp, slot.height)
        assertEquals(4.dp, after.top - slot.bottom)
        val tabs = control("Tabs_${KEY}_start_tab").getUnclippedBoundsInRoot()
        assertEquals(tabs.right, part("Times_start").getUnclippedBoundsInRoot().right, "the times stand at the edge")
        val typed = control("TextField_${KEY}_start_moment")
        typed.assert(hasText("Oct 16, 2026 15:30"))
        typed.performTextReplacement("Oct 16, 2026 08:05:09")
        said("Button_start", "Start date, Oct 16, 2026 08:05:09")
        typed.performTextReplacement("2026-10-16T07:00:00Z")
        said("Button_start", "Start date, Oct 16, 2026 10:00")
        typed.performTextReplacement("the day after")
        typed.assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Error))
        said("Button_start", "Start date, Oct 16, 2026 10:00")
        closeWith("TextField_${KEY}_start_moment")
        waitForIdle()
        control("Popover_${KEY}_start").assertDoesNotExist()
        control("Button_${KEY}_update").performClick()
        assertEquals(listOf(PantrixTimeRange(Absolute(Instant.parse("2026-10-16T07:00:00Z")), Now)), changes)
    }

    /**
     * Moving to a tab makes the end what it shows: the calendar's tab the moment to the second, the relative tab that
     * moment's distance in the unit that reads best, which brings back the range it was.
     */
    @Test
    fun a_tab_makes_the_end_what_it_shows() = runComposeUiTest {
        show { Picker(LAST_QUARTER) }
        part("Button_name").performClick()
        control("Tabs_${KEY}_start_tab.Tab_start_absolute").performClick()
        said("Button_start", "Start date, Oct 17, 2026 14:10:30")
        state("Button_start", "Needs updating")
        control("Tabs_${KEY}_start_tab.Tab_start_relative").performClick()
        said("Button_start", "Start date, ~ 15 minutes ago")
        state("Button_start", null)
        control("Button_${KEY}_update").assert(hasText("Refresh"))
    }

    /** The calendar of an end offers only the days between `minDate` and `maxDate`. */
    @Test
    fun the_calendar_offers_the_days_between_the_bounds() = runComposeUiTest {
        show {
            Picker(
                PantrixTimeRange(Absolute(Instant.parse("2026-10-15T11:15:00Z")), Now),
                minDate = PantrixDate(2026, 10, 10),
                maxDate = PantrixDate(2026, 10, 20)
            )
        }
        part("Button_start").performClick()
        val day = { d: Int -> control("DatePicker_${KEY}_start_calendar.Day_2026_10_${d.toString().padStart(2, '0')}") }
        day(9).assertIsNotEnabled()
        day(10).assertIsEnabled()
        day(20).assertIsEnabled()
        day(21).assertIsNotEnabled()
    }

    /**
     * The calendar's weeks start on the picker's first day: on Monday, Sunday the 4th ends a row and the 5th starts
     * one.
     */
    @Test
    fun the_calendar_s_weeks_start_on_the_picker_s_day() = runComposeUiTest {
        show { Picker(PantrixTimeRange(Absolute(Instant.parse("2026-10-15T11:15:00Z")), Now), firstDayOfWeek = 1) }
        part("Button_start").performClick()
        val sunday = control("DatePicker_${KEY}_start_calendar.Day_2026_10_04").getUnclippedBoundsInRoot()
        val monday = control("DatePicker_${KEY}_start_calendar.Day_2026_10_05").getUnclippedBoundsInRoot()
        assertTrue(sunday.left > monday.left && sunday.top < monday.top, "$sunday, $monday")
    }

    /** A moment that is now, to the second, is no distance: the relative tab leaves it as it is. */
    @Test
    fun a_moment_at_now_is_not_turned_into_no_distance() = runComposeUiTest {
        show { Picker(PantrixTimeRange(Absolute(Instant.parse("2026-10-17T11:25:30Z")), Now)) }
        part("Button_start").performClick()
        control("Tabs_${KEY}_start_tab.Tab_start_relative").performClick()
        said("Button_start", "Start date, Oct 17, 2026 14:25:30")
        state("Button_start", null)
    }

    /** An end rounded to its unit becomes, on the calendar's tab, the unit's last moment: to the second. */
    @Test
    fun a_rounded_end_becomes_its_unit_s_last_moment() = runComposeUiTest {
        show { Picker(PantrixTimeRange(Relative(-1, Days), Relative(0, Days, Days))) }
        part("Button_end").performClick()
        control("Tabs_${KEY}_end_tab.Tab_end_absolute").performClick()
        said("Button_end", "End date, Oct 17, 2026 23:59:59")
    }

    /** By a clock of twelve hours a moment and the times of the list are written with the half of the day. */
    @Test
    fun a_twelve_hour_clock_writes_the_half_of_the_day() = runComposeUiTest {
        show { Picker(PantrixTimeRange(Absolute(Instant.parse("2026-10-15T11:15:00Z")), Now), is24Hour = false) }
        said("Button_start", "Start date, Oct 15, 2026 2:15 PM")
        part("Button_start").performClick()
        part("Time_start_15_30").assert(hasText("3:30 PM")).performClick()
        said("Button_start", "Start date, Oct 15, 2026 3:30 PM")
    }

    /** The round switch rounds the end to its unit. */
    @Test
    fun the_relative_tab_rounds_an_end_to_its_unit() = runComposeUiTest {
        show { Picker(PantrixTimeRange(Relative(-2, Days), Now)) }
        part("Button_name").assert(hasText("Last 2 days")).performClick()
        control("SwitchButton_${KEY}_start_round").performClick()
        said("Button_start", "Start date, ~ 3 days ago")
        closeWith("SwitchButton_${KEY}_start_round")
        waitForIdle()
        control("Button_${KEY}_update").performClick()
        assertEquals(listOf(PantrixTimeRange(Relative(-2, Days, Days), Now)), changes)
    }

    /** With `Sheet`, each panel opens in a sheet with no title over it. */
    @Test
    fun the_panels_open_in_a_sheet_where_asked() = runComposeUiTest {
        show { Picker(LAST_QUARTER, presentation = DatePickerPresentation.Sheet) }
        control("Sheet_${KEY}_start").assertDoesNotExist()
        part("Button_name").performClick()
        untilShown()
        control("Sheet_${KEY}_start").assertExists()
        // The sheet's content spans its width: the panel keeps a form's room at its sides, as a sheet's title would.
        val sheet = control("Sheet_${KEY}_start").getUnclippedBoundsInRoot()
        val tabs = control("Tabs_${KEY}_start_tab").getUnclippedBoundsInRoot()
        assertEquals(16.dp, tabs.left - sheet.left)
        assertEquals(16.dp, sheet.right - tabs.right)
        val amount = control("TextField_${KEY}_start_amount").getUnclippedBoundsInRoot()
        // The theme's sm between the panel's parts, and the 4 a field keeps over its box of 40 for its touch target.
        assertEquals(12.dp, amount.top - tabs.bottom, "the panel's parts the theme's sm apart")
        control("TextField_${KEY}_start_amount").performTextReplacement("30")
        state("Button_start", "Needs updating")
    }

    /** In a narrow place the button in words is its icon alone, named by its words. */
    @Test
    fun a_narrow_picker_has_its_button_as_an_icon() = runComposeUiTest {
        show { Picker(LAST_QUARTER, width = 300.dp) }
        control("Button_${KEY}_update").assertDoesNotExist()
        control("IconButton_${KEY}_update").assert(hasContentDescription("Refresh")).performClick()
        assertEquals(listOf(LAST_QUARTER), changes)
    }

    /** At 400dp, the narrowest a field takes with its words and a button in words, the button keeps its words. */
    @Test
    fun at_four_hundred_dp_the_button_keeps_its_words() = runComposeUiTest {
        show { Picker(LAST_QUARTER, width = 400.dp) }
        control("Button_${KEY}_update").assert(hasText("Refresh"))
        control("IconButton_${KEY}_update").assertDoesNotExist()
    }

    /** Each control of the quick select and of an end's amount is named for a screen reader by what it chooses. */
    @Test
    fun each_control_is_named_by_what_it_chooses() = runComposeUiTest {
        show { Picker(LAST_QUARTER) }
        part("Button_quick_menu").performClick()
        control("Select_${KEY}_direction").assert(hasContentDescription("Time tense", substring = true))
        control("TextField_${KEY}_amount").assert(hasContentDescription("Time value", substring = true))
        control("Select_${KEY}_unit").assert(hasContentDescription("Time unit", substring = true))
        closeWith("TextField_${KEY}_amount")
        waitForIdle()
        part("Button_name").performClick()
        control("TextField_${KEY}_start_amount")
            .assert(hasContentDescription("Start date, Time value", substring = true))
        control("Select_${KEY}_start_unit").assert(hasContentDescription("Start date, Time unit", substring = true))
    }

    /** The public picker's defaults: Refresh in words, a picker that takes a choice, rounded units, 24 hours. */
    @Test
    fun the_picker_s_defaults() = runComposeUiTest {
        show {
            PantrixElasticDatePicker(
                range = PantrixTimeRange(Relative(-90, Minutes), Relative(-30, Minutes)),
                onRangeChange = { changes += it },
                tagKey = KEY
            )
        }
        said("Button_start", "Start date, ~ 2 hours ago")
        part("Button_quick_menu").assertIsEnabled()
        control("Button_${KEY}_update").assertIsEnabled().assert(hasText("Refresh"))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.StateDescription))
        part("Button_quick_menu").performClick()
        control("Popover_${KEY}_quick_menu").assertExists()
        control("Link_${KEY}_commonly_used_7").assert(hasText("Year to date"))
        control("Link_${KEY}_recently_used_0").assertDoesNotExist()
        closeWith("TextField_${KEY}_amount")
        waitForIdle()
        part("Button_start").performClick()
        control("Tabs_${KEY}_start_tab.Tab_start_absolute").performClick()
        // The public picker reads the device's clock: whichever times are on show, none has a half of the day.
        onAllNodes(hasText("AM", substring = true) or hasText("PM", substring = true)).assertCountEquals(0)
        onAllNodes(hasText(":30", substring = true)).fetchSemanticsNodes().let { assertTrue(it.isNotEmpty()) }
    }

    /**
     * The public picker reads the screen's clock: a relative end is the moment the clock a test sets puts it at, in
     * that clock's time, here New York's. Its own `utcOffset` comes before the screen's.
     */
    @Test
    fun the_public_picker_reads_the_screen_s_clock() = runComposeUiTest {
        var utcOffset by mutableStateOf<((Instant) -> Duration)?>(null)
        show {
            CompositionLocalProvider(LocalPantrixClock provides PantrixClock(CLOCK) { (-4).hours }) {
                PantrixElasticDatePicker(
                    range = LAST_QUARTER,
                    onRangeChange = { changes += it },
                    tagKey = KEY,
                    utcOffset = utcOffset
                )
            }
        }
        part("Button_name").performClick()
        control("Tabs_${KEY}_start_tab.Tab_start_absolute").performClick()
        said("Button_start", "Start date, Oct 17, 2026 07:10:30")
        utcOffset = { Duration.ZERO }
        waitForIdle()
        said("Button_start", "Start date, Oct 17, 2026 11:10:30")
    }

    /** A week starts on one of its days. */
    @Test
    fun a_week_starts_on_a_day_of_the_week() = runComposeUiTest {
        assertFailsWith<IllegalArgumentException> { show { Picker(LAST_QUARTER, firstDayOfWeek = 8) } }
    }
}

private fun between(
    start: String,
    end: String
) = PantrixTimeRange(Absolute(Instant.parse(start)), Absolute(Instant.parse(end)))

private const val KEY = "range"
private const val ROOT = "ElasticDatePicker_range"
private val LAST_QUARTER = PantrixTimeRange(Relative(-15, Minutes), Now)
private val TODAY = PantrixTimeRange(Relative(0, Days, Days), Relative(0, Days, Days))

/** From 90 to 30 minutes ago: a range with no name, whose two ends stand in the field. */
private val UNNAMED = PantrixTimeRange(Relative(-90, Minutes), Relative(-30, Minutes))
private val ISTANBUL: (Instant) -> Duration = { 3.hours }
private val CLOCK = object : Clock {
    override fun now(): Instant = Instant.parse("2026-10-17T11:25:30.250Z")
}

/** A phone 411 wide by 800. */
private const val PHONE_411 = "w411dp-h800dp-mdpi"

/** A phone 360 wide by 800. */
private const val PHONE_360 = "w360dp-h800dp-mdpi"
