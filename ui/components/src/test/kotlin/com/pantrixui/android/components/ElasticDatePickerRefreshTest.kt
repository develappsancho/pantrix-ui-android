package com.pantrixui.android.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.date.common.DatePickerPresentation
import com.pantrixui.android.components.date.elasticdatepicker.AutoRefreshUnit
import com.pantrixui.android.components.date.elasticdatepicker.ElasticDatePicker
import com.pantrixui.android.components.date.elasticdatepicker.ElasticDatePickerLayout
import com.pantrixui.android.components.date.elasticdatepicker.ElasticDatePickerUpdateButton
import com.pantrixui.android.components.date.elasticdatepicker.ElasticOptions
import com.pantrixui.android.components.date.elasticdatepicker.PantrixAutoRefresh
import com.pantrixui.android.components.date.elasticdatepicker.PantrixQuickRange
import com.pantrixui.android.components.date.elasticdatepicker.inWords
import com.pantrixui.android.components.date.elasticdatepicker.short
import com.pantrixui.android.components.date.elasticdatepicker.startingRefresh
import com.pantrixui.android.foundation.date.PantrixTimePoint.Now
import com.pantrixui.android.foundation.date.PantrixTimePoint.Relative
import com.pantrixui.android.foundation.date.PantrixTimeRange
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Minutes
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.advanceTimeBy
import kotlinx.coroutines.CompletableDeferred
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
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
 * An elastic date picker's refresh by itself, as Elastic UI's refresh interval: the turns it counts and what it does
 * at each, a refresh that fails, the quick menu's part that sets it and its least, the field's mark while it runs,
 * and the field that is the refresh alone. The turns are counted on a clock the test moves by hand.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ElasticDatePickerRefreshTest {
    private val changes = mutableListOf<PantrixTimeRange>()
    private val set = mutableListOf<PantrixAutoRefresh>()
    private val analytics = RecordingAnalytics()

    @Composable
    private fun Picker(
        autoRefresh: PantrixAutoRefresh?,
        onRefresh: (suspend () -> Unit)? = null,
        takesAChange: Boolean = true,
        least: Duration = Duration.ZERO,
        layout: ElasticDatePickerLayout = ElasticDatePickerLayout.Full
    ) {
        ElasticDatePicker(
            range = LAST_QUARTER,
            onRangeChange = { changes += it },
            modifier = Modifier,
            options = ElasticOptions(
                commonlyUsed = PantrixQuickRange.commonlyUsed(PantrixTheme.strings),
                recentlyUsed = null,
                updateButton = ElasticDatePickerUpdateButton.Text,
                presentation = DatePickerPresentation.Popover,
                loading = false,
                enabled = true,
                minDate = null,
                maxDate = null,
                roundRelativeUnits = true,
                firstDayOfWeek = null,
                is24Hour = true,
                autoRefresh = autoRefresh,
                minAutoRefresh = least,
                layout = layout
            ),
            onRefresh = onRefresh,
            style = null,
            colors = null,
            tagKey = KEY,
            clock = CLOCK,
            offsetAt = { 3.hours },
            onAutoRefreshChange = if (takesAChange) { refresh -> set += refresh } else null
        )
    }

    private fun ComposeUiTest.show(content: @Composable () -> Unit) {
        setContent { TestTheme(analytics = analytics, content = content) }
    }

    /** Every five seconds Refresh is done: `onRefresh`, as the button beside the field does it. */
    @Test
    fun a_refresh_by_itself_runs_on_refresh_at_each_turn() = runComposeUiTest {
        var refreshed = 0
        mainClock.autoAdvance = false
        show { Picker(PantrixAutoRefresh(every = 5, paused = false), onRefresh = { refreshed++ }) }
        advanceTimeBy(4_900)
        assertEquals(0, refreshed, "before the first turn")
        advanceTimeBy(200)
        assertEquals(1, refreshed)
        advanceTimeBy(5_000)
        assertEquals(2, refreshed)
        assertEquals(emptyList(), changes, "with onRefresh the range is not handed over")
    }

    /** With no `onRefresh` a turn hands the same range over, as Refresh does; a paused one counts nothing. */
    @Test
    fun without_on_refresh_a_turn_hands_the_range_over_and_a_paused_one_waits() = runComposeUiTest {
        var refresh by mutableStateOf(PantrixAutoRefresh(every = 1, unit = AutoRefreshUnit.Minutes, paused = false))
        mainClock.autoAdvance = false
        show { Picker(refresh) }
        advanceTimeBy(60_100)
        assertEquals(listOf(LAST_QUARTER), changes)
        advanceTimeBy(60_000)
        assertEquals(listOf(LAST_QUARTER, LAST_QUARTER), changes, "and at the next turn")
        assertEquals(2, analytics.events.count { it.action == "autoRefresh" }, "each turn is told")
        refresh = refresh.copy(paused = true)
        advanceTimeBy(300_000)
        assertEquals(2, changes.size, "paused")
    }

    /** The next turn is counted once the refresh has ended: one that takes longer than the turns is not run twice. */
    @Test
    fun the_next_turn_is_counted_once_the_refresh_has_ended() = runComposeUiTest {
        val gate = CompletableDeferred<Unit>()
        var started = 0
        mainClock.autoAdvance = false
        show {
            Picker(PantrixAutoRefresh(every = 5, paused = false), onRefresh = {
                started++
                gate.await()
            })
        }
        advanceTimeBy(5_100)
        assertEquals(1, started)
        advanceTimeBy(20_000)
        assertEquals(1, started, "the first still runs")
        gate.complete(Unit)
        advanceTimeBy(5_100)
        assertEquals(2, started)
    }

    /** A refresh that fails stops the turns and pauses the refresh, as Elastic UI's interval stops. */
    @Test
    fun a_refresh_that_fails_pauses_it() = runComposeUiTest {
        var started = 0
        mainClock.autoAdvance = false
        show {
            Picker(PantrixAutoRefresh(every = 5, paused = false), onRefresh = {
                started++
                error("The server is away")
            })
        }
        advanceTimeBy(5_100)
        assertEquals(listOf(PantrixAutoRefresh(every = 5, paused = true)), set)
        advanceTimeBy(20_000)
        assertEquals(1, started)
    }

    /**
     * The quick menu's part sets it, each change handed over at once: the switch turns it on at what it shows, one
     * second where it was given none, then an amount and a unit.
     */
    @Test
    fun the_quick_menu_sets_the_refresh() = runComposeUiTest {
        var refresh by mutableStateOf<PantrixAutoRefresh?>(null)
        setContent {
            TestTheme {
                ElasticDatePicker(
                    range = LAST_QUARTER,
                    onRangeChange = {},
                    modifier = Modifier,
                    options = options(autoRefresh = refresh),
                    onRefresh = null,
                    style = null,
                    colors = null,
                    tagKey = KEY,
                    clock = CLOCK,
                    offsetAt = { 3.hours },
                    onAutoRefreshChange = {
                        set += it
                        refresh = it
                    }
                )
            }
        }
        part("Button_quick_menu").performClick()
        onNodeWithTag("SwitchButton_${KEY}_auto_refresh").performClick()
        assertEquals(PantrixAutoRefresh(every = 1, paused = false), set.last())
        onNodeWithTag("TextField_${KEY}_auto_refresh_amount").performTextReplacement("10")
        assertEquals(PantrixAutoRefresh(every = 10, paused = false), set.last())
        onNodeWithTag("Select_${KEY}_auto_refresh_unit").performClick()
        onNodeWithTag("SelectList_${KEY}_auto_refresh_unit").assertExists()
        onNode(hasText("minutes") and hasAnyAncestor(hasTestTag("SelectList_${KEY}_auto_refresh_unit"))).performClick()
        assertEquals(PantrixAutoRefresh(every = 10, unit = AutoRefreshUnit.Minutes, paused = false), set.last())
        onNodeWithTag("SwitchButton_${KEY}_auto_refresh").performClick()
        assertEquals(PantrixAutoRefresh(every = 10, unit = AutoRefreshUnit.Minutes, paused = true), set.last())
    }

    /** A picker that takes no change of it has no such part; one with a least takes nothing shorter, and the least. */
    @Test
    fun the_part_is_there_only_for_a_change_and_takes_nothing_shorter_than_the_least() = runComposeUiTest {
        var takes by mutableStateOf(false)
        show { Picker(PantrixAutoRefresh(every = 45), takesAChange = takes, least = 30.seconds) }
        part("Button_quick_menu").performClick()
        onNodeWithTag("SwitchButton_${KEY}_auto_refresh").assertDoesNotExist()
        takes = true
        waitForIdle()
        val amount = onNodeWithTag("TextField_${KEY}_auto_refresh_amount")
        amount.performTextReplacement("10")
        amount.assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Error))
        assertEquals(emptyList(), set, "ten seconds is shorter than thirty")
        amount.performTextReplacement("30")
        assertEquals(listOf(PantrixAutoRefresh(every = 30)), set, "thirty seconds is the least, and taken")
        amount.assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
    }

    /** One of a unit is an amount; nought is none. */
    @Test
    fun one_is_an_amount_and_nought_is_none() = runComposeUiTest {
        show { Picker(PantrixAutoRefresh(every = 5)) }
        part("Button_quick_menu").performClick()
        val amount = onNodeWithTag("TextField_${KEY}_auto_refresh_amount")
        amount.performTextReplacement("0")
        amount.assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Error))
        amount.performTextReplacement("1")
        assertEquals(listOf(PantrixAutoRefresh(every = 1)), set)
        amount.assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
    }

    /**
     * A unit chosen that makes a refresh too short is kept in the part and not handed over; the amount typed after it
     * is counted in it: thirty seconds is shorter than half an hour, and 3600 of them are not.
     */
    @Test
    fun a_unit_chosen_is_kept_for_the_amount_typed_after_it() = runComposeUiTest {
        show { Picker(PantrixAutoRefresh(every = 30, unit = AutoRefreshUnit.Minutes), least = 30.minutes) }
        part("Button_quick_menu").performClick()
        onNodeWithTag("Select_${KEY}_auto_refresh_unit").performClick()
        onNode(hasText("seconds") and hasAnyAncestor(hasTestTag("SelectList_${KEY}_auto_refresh_unit"))).performClick()
        assertEquals(emptyList(), set)
        onNodeWithTag("TextField_${KEY}_auto_refresh_amount").performTextReplacement("3600")
        assertEquals(listOf(PantrixAutoRefresh(every = 3600, unit = AutoRefreshUnit.Seconds)), set)
    }

    /** A unit that makes the refresh exactly the least is taken: thirty seconds as minutes are half an hour. */
    @Test
    fun a_unit_that_makes_the_least_is_taken() = runComposeUiTest {
        show { Picker(PantrixAutoRefresh(every = 30), least = 30.minutes) }
        part("Button_quick_menu").performClick()
        onNodeWithTag("Select_${KEY}_auto_refresh_unit").performClick()
        onNode(hasText("minutes") and hasAnyAncestor(hasTestTag("SelectList_${KEY}_auto_refresh_unit"))).performClick()
        assertEquals(listOf(PantrixAutoRefresh(every = 30, unit = AutoRefreshUnit.Minutes)), set)
    }

    /** A picker that takes no choice cannot be pressed where it is its refresh alone. */
    @Test
    fun a_field_of_the_refresh_alone_that_takes_no_choice_is_not_pressed() = runComposeUiTest {
        setContent {
            TestTheme {
                ElasticDatePicker(
                    range = LAST_QUARTER,
                    onRangeChange = {},
                    modifier = Modifier,
                    options = options(autoRefresh = PantrixAutoRefresh(every = 5)).let {
                        ElasticOptions(
                            commonlyUsed = it.commonlyUsed,
                            recentlyUsed = null,
                            updateButton = it.updateButton,
                            presentation = it.presentation,
                            loading = false,
                            enabled = false,
                            minDate = null,
                            maxDate = null,
                            roundRelativeUnits = true,
                            firstDayOfWeek = null,
                            is24Hour = true,
                            autoRefresh = it.autoRefresh,
                            layout = ElasticDatePickerLayout.AutoRefreshOnly
                        )
                    },
                    onRefresh = null,
                    style = null,
                    colors = null,
                    tagKey = KEY,
                    clock = CLOCK,
                    offsetAt = { 3.hours },
                    onAutoRefreshChange = { set += it }
                )
            }
        }
        part("Button_auto_refresh").assertIsNotEnabled()
    }

    /** The switch, the amount and the unit are named for a screen reader by what each sets. */
    @Test
    fun the_part_s_controls_are_named_by_what_they_set() = runComposeUiTest {
        show { Picker(PantrixAutoRefresh(every = 5)) }
        part("Button_quick_menu").performClick()
        onNodeWithTag("SwitchButton_${KEY}_auto_refresh").assert(hasText("Refresh every"))
        onNodeWithTag("TextField_${KEY}_auto_refresh_amount").assert(named("Refresh every, Time value"))
        onNodeWithTag("Select_${KEY}_auto_refresh_unit").assert(named("Refresh every, Time unit"))
    }

    /** In a wide menu the switch, the amount and the unit share a line, centred on it. */
    @Test
    fun the_part_is_one_line_where_it_fits() = runComposeUiTest {
        openTheMenu()
        val (switch, amount, unit) = theParts()
        assertTrue(switch.right <= amount.left && amount.right <= unit.left, "in a line: $switch, $amount, $unit")
        assertEquals((switch.top + switch.bottom) / 2, (amount.top + amount.bottom) / 2, "centred on the line")
        assertEquals((unit.top + unit.bottom) / 2, (amount.top + amount.bottom) / 2)
        val menu = onNodeWithTag("Popover_${KEY}_quick_menu").getUnclippedBoundsInRoot()
        assertTrue(unit.right <= menu.right, "inside the menu: $menu, $unit")
    }

    /**
     * On a phone 320 wide the amount and the unit go under the switch, side by side at the line's start. At 360 the
     * three stand at the edge of one line, since the menu's padding is 8.
     */
    @Test
    @Config(qualifiers = "w320dp-h800dp-mdpi")
    fun the_part_is_two_lines_where_it_does_not_fit() = runComposeUiTest {
        openTheMenu()
        val (switch, amount, unit) = theParts()
        assertTrue(amount.top >= switch.bottom, "under the switch: $switch, $amount")
        assertEquals(switch.left, amount.left, "at the line's start")
        assertTrue(amount.right <= unit.left && amount.top == unit.top, "the two side by side: $amount, $unit")
        val menu = onNodeWithTag("Popover_${KEY}_quick_menu").getUnclippedBoundsInRoot()
        // The menu's own padding under the second line: the part is as tall as its two lines and the gap.
        assertTrue(menu.bottom - unit.bottom >= 8.dp, "the menu holds both lines: $menu, $unit")
    }

    /** The quick menu open of a picker that takes a change of its refresh. */
    private fun ComposeUiTest.openTheMenu() {
        setContent { TestTheme { Picker(PantrixAutoRefresh(every = 5)) } }
        part("Button_quick_menu").performClick()
        waitForIdle()
    }

    /** Where the switch, the amount and the unit of the refresh's part stand. */
    private fun ComposeUiTest.theParts() = listOf("SwitchButton", "TextField", "Select").zip(
        listOf("auto_refresh", "auto_refresh_amount", "auto_refresh_unit")
    ).map { (kind, key) -> onNodeWithTag("${kind}_${KEY}_$key").getUnclippedBoundsInRoot() }

    /** While it runs the field ends in how often, written short and named in words; a press opens the quick menu. */
    @Test
    fun the_field_ends_in_how_often_while_it_runs() = runComposeUiTest {
        var refresh by mutableStateOf(PantrixAutoRefresh(every = 5, paused = false))
        show { Picker(refresh) }
        val badge = part("Button_auto_refresh")
        badge.assert(named("Auto refresh, 5 seconds"))
        badge.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        onNode(hasText("5 s"), useUnmergedTree = true).assertExists()
        badge.performClick()
        onNodeWithTag("Popover_${KEY}_quick_menu").assertExists()
        refresh = refresh.copy(paused = true)
        waitForIdle()
        part("Button_auto_refresh").assertDoesNotExist()
    }

    /** A picker that is its refresh alone says "Auto refresh" and how often or off, and its menu sets that alone. */
    @Test
    fun a_field_of_the_refresh_alone() = runComposeUiTest {
        var refresh by mutableStateOf(PantrixAutoRefresh(every = 5))
        show { Picker(refresh, layout = ElasticDatePickerLayout.AutoRefreshOnly) }
        val field = part("Button_auto_refresh")
        field.assert(named("Auto refresh, Off"))
        field.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        part("Button_name").assertDoesNotExist()
        onNodeWithTag("Button_${KEY}_update").assertDoesNotExist()
        refresh = refresh.copy(paused = false)
        waitForIdle()
        field.assert(
            SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf("Auto refresh, 5 seconds"))
        )
        field.performClick()
        onNodeWithTag("SwitchButton_${KEY}_auto_refresh").assertExists()
        onNodeWithTag("Button_${KEY}_quick_apply").assertDoesNotExist()
    }

    /** Where it was given none, the menu starts at one second, or at the least in the largest unit it is a whole of. */
    @Test
    fun the_refresh_the_menu_starts_at() {
        assertEquals(PantrixAutoRefresh(every = 1), startingRefresh(Duration.ZERO))
        assertEquals(PantrixAutoRefresh(every = 30), startingRefresh(30.seconds))
        assertEquals(PantrixAutoRefresh(every = 2, unit = AutoRefreshUnit.Minutes), startingRefresh(90.seconds))
        assertEquals(PantrixAutoRefresh(every = 2, unit = AutoRefreshUnit.Hours), startingRefresh(61.minutes))
        // At a whole unit, the larger one: a minute, not sixty seconds; an hour, not sixty minutes.
        assertEquals(PantrixAutoRefresh(every = 1), startingRefresh(1.seconds))
        assertEquals(PantrixAutoRefresh(every = 1, unit = AutoRefreshUnit.Minutes), startingRefresh(1.minutes))
        assertEquals(PantrixAutoRefresh(every = 1, unit = AutoRefreshUnit.Hours), startingRefresh(1.hours))
    }

    /** How often, written short and in words, in each language's own words and digits. */
    @Test
    fun how_often_is_written_in_each_language() {
        val five = PantrixAutoRefresh(every = 5, unit = AutoRefreshUnit.Minutes)
        assertEquals("5 m", PantrixStrings.English.short(five))
        assertEquals("5 dk", PantrixStrings.Turkish.short(five))
        assertEquals("٥ د", PantrixStrings.Arabic.short(five))
        assertEquals("5 minutes", PantrixStrings.English.inWords(five))
        assertEquals("1 second", PantrixStrings.English.inWords(PantrixAutoRefresh(every = 1)))
        assertEquals("5 dakika", PantrixStrings.Turkish.inWords(five))
        assertEquals(5.minutes, five.interval)
        assertFailsWith<IllegalArgumentException> { PantrixAutoRefresh(every = 0) }
    }

    private fun ComposeUiTest.part(name: String) = onNodeWithTag("$ROOT.$name")

    private fun named(words: String) =
        SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf(words))

    private fun options(autoRefresh: PantrixAutoRefresh?) = ElasticOptions(
        commonlyUsed = PantrixQuickRange.commonlyUsed(PantrixStrings.English),
        recentlyUsed = null,
        updateButton = ElasticDatePickerUpdateButton.Text,
        presentation = DatePickerPresentation.Popover,
        loading = false,
        enabled = true,
        minDate = null,
        maxDate = null,
        roundRelativeUnits = true,
        firstDayOfWeek = null,
        is24Hour = true,
        autoRefresh = autoRefresh
    )
}

private const val KEY = "range"
private const val ROOT = "ElasticDatePicker_range"
private val LAST_QUARTER = PantrixTimeRange(Relative(-15, Minutes), Now)
private val CLOCK = object : Clock {
    override fun now(): Instant = Instant.parse("2026-10-17T11:25:30.250Z")
}
