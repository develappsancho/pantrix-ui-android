package com.pantrixui.android.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.pantrixui.android.components.date.common.DatePickerPresentation
import com.pantrixui.android.components.date.elasticdatepicker.PantrixElasticDatePicker
import com.pantrixui.android.components.date.elasticdatepicker.PantrixQuickRange
import com.pantrixui.android.components.date.elasticdatepicker.PantrixRecentRanges
import com.pantrixui.android.components.date.elasticdatepicker.squeezed
import com.pantrixui.android.foundation.date.PantrixTimePoint.Now
import com.pantrixui.android.foundation.date.PantrixTimePoint.Relative
import com.pantrixui.android.foundation.date.PantrixTimeRange
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Hours
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Minutes
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The quick menu as close as Elastic UI's: the quick select in one row on any phone, Apply its tick alone where the
 * four do not have what they need, and the ranges a line of their words and a gap apart.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ElasticQuickSelectTest {
    private val changes = mutableListOf<PantrixTimeRange>()

    /**
     * On a Turkish phone 360 wide, a Galaxy S10e's, the four keep one row: the last fifteen minutes stand whole, "Son"
     * and "dakika", beside the tick. Only the tick is composed: a screen reader hears one Apply.
     */
    @Test
    @Config(qualifiers = "w360dp-h900dp-mdpi")
    fun a_turkish_phone_360_wide_keeps_the_quick_select_in_one_row() = runComposeUiTest {
        openTheMenu(PantrixLocale.Turkish)
        val unit = bounds("Select_${KEY}_unit")
        val tick = bounds("Button_${KEY}_quick_apply")
        assertTrue(tick.left >= unit.right, "beside the unit: $unit, $tick")
        assertEquals((unit.top + unit.bottom) / 2, (tick.top + tick.bottom) / 2)
        onAllNodes(hasTestTag("Button_${KEY}_quick_apply"), useUnmergedTree = true).assertCountEquals(1)
        onNodeWithTag("Button_${KEY}_quick_apply").assertExists().let {
            assertTrue(hasContentDescription("Uygula").matches(it.fetchSemanticsNode()))
        }
        assertFalse(layoutOf("Son").hasVisualOverflow, "Son whole")
        assertFalse(layoutOf("dakika").hasVisualOverflow, "dakika whole")
    }

    /** The longest direction, "Önümüzdeki", is the one that is cut where the row has less: the unit stays whole. */
    @Test
    @Config(qualifiers = "w360dp-h900dp-mdpi")
    fun the_direction_s_words_are_cut_before_the_unit_s() = runComposeUiTest {
        val next = PantrixTimeRange(Now, Relative(15, Minutes))
        openTheMenu(PantrixLocale.Turkish, range = next)
        assertTrue(layoutOf("Önümüzdeki").hasVisualOverflow, "the direction cut")
        assertFalse(layoutOf("dakika").hasVisualOverflow, "the unit whole")
    }

    /** Where the four have what they need, in English in the menu's whole 400, Apply says its word. */
    @Test
    fun apply_says_its_word_where_the_four_fit() = runComposeUiTest {
        openTheMenu(PantrixLocale.English)
        assertTrue(hasText("Apply").matches(onNodeWithTag("Button_${KEY}_quick_apply").fetchSemanticsNode()))
    }

    /**
     * The ranges by name stand two to a row: a name on two lines, Turkish "Haftanın başından bugüne" on a phone 360
     * wide, makes its row taller, and the one beside it and the next two stay level with it.
     */
    @Test
    @Config(qualifiers = "w360dp-h900dp-mdpi")
    fun a_name_on_two_lines_keeps_the_ranges_level() = runComposeUiTest {
        openTheMenu(PantrixLocale.Turkish)
        val week = bounds("Link_${KEY}_commonly_used_1")
        val toDate = bounds("Link_${KEY}_commonly_used_5")
        assertTrue(toDate.height > 28.dp, "two lines: $toDate")
        assertEquals(week.top, toDate.top, "level with the one beside it")
        assertEquals(bounds("Link_${KEY}_commonly_used_2").top, bounds("Link_${KEY}_commonly_used_6").top)
        assertEquals(toDate.bottom, bounds("Link_${KEY}_commonly_used_6").top, "the next row under the taller one")
    }

    /** A link is laid out as tall as its row, and a touch in its row under its words still reaches it. */
    @Test
    @Config(qualifiers = "w411dp-h900dp-mdpi")
    fun a_touch_under_a_range_s_words_reaches_it() = runComposeUiTest {
        openTheMenu(PantrixLocale.English)
        val words = onNode(hasText("Last 30 minutes") and hasLayout(), useUnmergedTree = true)
        val row = bounds("Link_${KEY}_recently_used_0")
        val text = words.getUnclippedBoundsInRoot()
        assertTrue(row.bottom - text.bottom >= 3.dp, "room under the words: $row, $text")
        words.performTouchInput { click(Offset(centerX, height + 3.dp.toPx())) }
        waitForIdle()
        assertEquals(listOf(PantrixTimeRange(Relative(-30, Minutes), Now)), changes.takeLast(1))
        onNodeWithTag("Popover_${KEY}_quick_menu").assertDoesNotExist()
    }

    /** An odd number of ranges by name leaves the last row with one, and the place beside it empty. */
    @Test
    @Config(qualifiers = "w411dp-h900dp-mdpi")
    fun an_odd_number_of_ranges_leaves_the_last_row_with_one() = runComposeUiTest {
        openTheMenu(PantrixLocale.English, commonlyUsed = 7)
        val first = bounds("Link_${KEY}_commonly_used_0")
        val last = bounds("Link_${KEY}_commonly_used_6")
        assertTrue(last.left > first.left, "in the second column: $first, $last")
        onNodeWithTag("Link_${KEY}_commonly_used_3", useUnmergedTree = true).assertExists()
        onNodeWithTag("Link_${KEY}_commonly_used_7", useUnmergedTree = true).assertDoesNotExist()
    }

    /**
     * The row is as tall as its tallest part: on Android a field keeps 48 for its touch target round its box of 40, as
     * the header's ‹ does round its 40, so the box stands 4 under the header's 4, and the gap of 8 between: 16.
     */
    @Test
    @Config(qualifiers = "w411dp-h900dp-mdpi")
    fun the_row_holds_the_room_its_fields_keep() = runComposeUiTest {
        openTheMenu(PantrixLocale.English)
        val header = bounds("IconButton_${KEY}_previous")
        val unit = bounds("Select_${KEY}_unit")
        val tick = bounds("Button_${KEY}_quick_apply")
        assertEquals(16.dp, unit.top - header.bottom)
        assertEquals(unit.top, tick.top, "Apply in the middle of the row as well")
    }

    /**
     * Less room than the three want: the amount keeps its own, each select what its words take, the unit's first, and
     * the two share what is over in the measure of what each wants past that.
     */
    @Test
    fun the_selects_keep_their_words_as_the_room_shrinks() {
        // 185 and 130 wanted, 88 and 112 shown: 275 left of 315 by the amount's 40 is 75 over the words, shared by the
        // 97 and 18 wanted past them: 63 and 12.
        assertEquals(listOf(151, 40, 124), squeezed(intArrayOf(185, 40, 130), intArrayOf(88, 112), room = 315).toList())
        // 160 left: less than the words' 200, and the unit's 112 first.
        assertEquals(listOf(48, 40, 112), squeezed(intArrayOf(185, 40, 130), intArrayOf(88, 112), room = 200).toList())
        // Less than the amount: it has the room, and the selects none.
        assertEquals(listOf(0, 30, 0), squeezed(intArrayOf(185, 40, 130), intArrayOf(88, 112), room = 30).toList())
        // Words wider than the select wants are no more than what it wants.
        assertEquals(listOf(100, 40, 60), squeezed(intArrayOf(100, 40, 80), intArrayOf(150, 60), room = 200).toList())
    }

    private fun ComposeUiTest.openTheMenu(
        locale: PantrixLocale,
        range: PantrixTimeRange = PantrixTimeRange(Relative(-15, Minutes), Now),
        commonlyUsed: Int = 8
    ) {
        val recent = PantrixRecentRanges().apply {
            record(PantrixTimeRange(Relative(-2, Hours), Relative(-1, Hours)))
            record(PantrixTimeRange(Relative(-30, Minutes), Now))
        }
        setContent {
            TestTheme(locale = locale) {
                PantrixElasticDatePicker(
                    range = range,
                    onRangeChange = { changes += it },
                    commonlyUsed = PantrixQuickRange.commonlyUsed(PantrixTheme.strings).take(commonlyUsed),
                    recentlyUsed = recent,
                    // The quick menu as a popover on a phone's width: how it lays its four out in that room.
                    presentation = DatePickerPresentation.Popover,
                    tagKey = KEY
                )
            }
        }
        onNodeWithTag("ElasticDatePicker_$KEY.Button_quick_menu").performClick()
        waitForIdle()
    }

    private fun ComposeUiTest.bounds(tag: String): DpRect =
        onNodeWithTag(tag, useUnmergedTree = true).getUnclippedBoundsInRoot()

    private fun ComposeUiTest.layoutOf(words: String): TextLayoutResult =
        onNode(hasText(words) and hasLayout(), useUnmergedTree = true).textLayout()

    private fun hasLayout() = SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult)
}

private const val KEY = "range"
