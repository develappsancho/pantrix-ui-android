package com.pantrixui.android.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasParent
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.data.pagination.PaginationLayout
import com.pantrixui.android.components.data.pagination.PaginationStyle
import com.pantrixui.android.components.data.pagination.PantrixPagination
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * A pagination as its reader meets it: the row of numbers and the short row it becomes where the numbers do not
 * fit, what a press asks for, what a keyboard and a screen reader are given, and where the row stands.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every behaviour of the row: its numbers, its folding, its presses, its keys and its sizes.
class PaginationTest {
    @Test
    fun the_row_of_numbers_is_previous_the_pages_with_their_gaps_and_next() = runComposeUiTest {
        setContent { TestTheme { Pages(page = 5) } }
        val parts = listOf(PREVIOUS, page(1), page(4), page(5), page(6), page(20), NEXT).map { bounds(it) }
        // Under a finger an item is 40dp in a touch target of 48dp: the targets are 4dp apart, and a gap is an item.
        val lefts = listOf(0, 1, 3, 4, 5, 7, 8).map { place -> parts.first().left + (TARGET + GAP) * place }
        assertEquals(lefts, parts.map { it.left })
        parts.forEach { part -> assertEquals(ITEM to ITEM, part.width to part.height) }
        listOf(2, 3, 7, 19).forEach { folded -> onNodeWithTag(page(folded)).assertDoesNotExist() }
        val row = bounds(ROW)
        assertEquals(TARGET * 9 + GAP * 8 to TARGET, row.width to row.height)
        assertEquals(row.left + INSET to row.right - INSET, parts.first().left to parts.last().right)
    }

    /** The icon in previous, in next and in a gap is half an item and 4dp, as a button's is to its height. */
    @Test
    fun the_icons_are_half_an_item_and_4dp_in_the_middle_of_their_items() = runComposeUiTest {
        val sizes = 24.dp
        setContent { TestTheme { Pages(page = 5) } }
        val row = bounds(ROW)
        val steps = listOf(PREVIOUS, NEXT).map { step ->
            val icons = onAllNodes(hiddenFromScreenReaders and hasAnyAncestor(hasTestTag(step)), true)
            bounds(step) to icons.fetchSemanticsNodes().indices.map { icons[it].getBoundsInRoot() }.single()
        }
        // A gap has nothing around its mark that a screen reader is given: the mark is the row's own child.
        val marks = onAllNodes(hiddenFromScreenReaders and hasParent(hasTestTag(ROW)), true)
        val gaps = marks.fetchSemanticsNodes().indices.map { marks[it].getBoundsInRoot() }
        assertEquals(2, gaps.size, "the gaps")
        val size = sizes
        (steps.map { it.second } + gaps).forEach { icon ->
            assertEquals(size to size, icon.width to icon.height, "an icon")
            // A gap is lower than the row where the touch target is larger than an item, and stands in its middle.
            assertEquals((row.top + row.bottom) / 2, (icon.top + icon.bottom) / 2, "an icon's middle")
        }
        steps.forEach { (step, icon) ->
            assertEquals((step.left + step.right) / 2, (icon.left + icon.right) / 2, "in its button")
        }
        // Between the first page and the fourth, and between the sixth and the last, in the middle of its room.
        val between = (bounds(page(1)).right + bounds(page(4)).left) / 2
        assertEquals(between, (gaps.first().left + gaps.first().right) / 2, "the first gap")
    }

    /** In a place taller than the row, the row is in the middle of it; in a wider one it starts where that does. */
    @Test
    fun in_a_place_larger_than_the_row_the_row_starts_at_its_start_in_the_middle_of_its_height() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.width(600.dp)) { Pages(page = 5, modifier = Modifier.fillMaxWidth().height(100.dp)) }
            }
        }
        val row = bounds(ROW)
        assertEquals(600.dp to 100.dp, row.width to row.height)
        val (previous, next) = bounds(PREVIOUS) to bounds(NEXT)
        assertEquals(row.left + INSET to row.top + 30.dp, previous.left to previous.top)
        assertEquals(row.left + TARGET * 9 + GAP * 8 - INSET to row.top + 30.dp, next.right to next.top)
    }

    @Test
    fun a_row_takes_no_focus_by_itself() = runComposeUiTest {
        var page by mutableIntStateOf(1)
        setKeyboardContent { TestTheme { Pages(page = page) } }
        // Previous cannot be pressed on the first page, and next on the last: neither sends a focus anywhere.
        listOf(1, PAGES, 1).forEach { now ->
            page = now
            waitForIdle()
            onNode(isFocused()).assertDoesNotExist()
        }
    }

    /** What a search found nothing for has one page, an empty one: the row is drawn, and goes nowhere. */
    @Test
    fun a_list_of_nothing_has_one_page() = runComposeUiTest {
        var pages by mutableIntStateOf(0)
        var layout by mutableStateOf(PaginationLayout.Numbered)
        setContent {
            TestTheme {
                Pages(page = 1, pageCount = pages, style = PaginationStyle(layout = layout))
            }
        }
        listOf(0, -4).forEach { count ->
            pages = count
            layout = PaginationLayout.Numbered
            waitForIdle()
            onNodeWithTag(page(1)).assertIsSelected()
            onNodeWithTag(page(2)).assertDoesNotExist()
            onNodeWithTag(PREVIOUS).assertIsNotEnabled()
            onNodeWithTag(NEXT).assertIsNotEnabled()
            layout = PaginationLayout.Compact
            waitForIdle()
            onNodeWithTag(POSITION).assertTextEquals("Page 1 of 1")
        }
    }

    @Test
    fun counts_of_pages_to_show_under_nought_are_refused_as_the_row_is_composed() = runComposeUiTest {
        val refused = assertFailsWith<IllegalArgumentException> {
            setContent {
                TestTheme { PantrixPagination(page = 1, pageCount = 9, onPageChange = {}, siblingCount = -1) }
            }
        }
        assertEquals(
            "A pagination shows no fewer than no pages: siblingCount was -1 and boundaryCount 1",
            refused.message
        )
    }

    /** An item is the style's size, and the room kept around it is the platform's touch target. */
    @Test
    fun an_item_keeps_the_platform_s_touch_target_around_it() = runComposeUiTest {
        // Nine items, of which two are gaps: a gap is not pressed, and has the room of an item that is.
        val sizes = (40.dp to 48.dp)
        setContent { TestTheme { Pages(page = 5) } }
        val (item, target) = sizes
        val row = bounds(ROW)
        assertEquals(target * 9 + GAP * 8 to target, row.width to row.height, "the row")
        val number = bounds(page(4))
        assertEquals(item to item, number.width to number.height, "a page")
        // The first page stands a gap after the room of previous, in the middle of its own.
        val left = row.left + target + GAP + (target - item) / 2
        assertEquals(left, bounds(page(1)).left, "the first page")
    }

    /** With one gap or with two, under a finger or a pointer: next is where it was after every press. */
    @Test
    fun the_row_stands_still_as_the_page_moves() = runComposeUiTest {
        var page by mutableIntStateOf(1)
        setContent { TestTheme { Pages(page = page) } }
        page = 1
        waitForIdle()
        val first = bounds(ROW) to bounds(NEXT)
        (1..PAGES).forEach { now ->
            page = now
            waitForIdle()
            assertEquals(first, bounds(ROW) to bounds(NEXT), "on page $now")
            onNodeWithTag(page(now)).assertIsSelected()
        }
    }

    @Test
    fun a_number_previous_and_next_ask_for_their_pages_and_say_what_asked() = runComposeUiTest {
        val asked = mutableListOf<Int>()
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                TestScope("Orders") { Pages(page = 5, onPageChange = { asked += it }) }
            }
        }
        onNodeWithTag("Orders.${page(6)}").performClick()
        onNodeWithTag("Orders.$PREVIOUS").performClick()
        onNodeWithTag("Orders.$NEXT").performClick()
        onNodeWithTag("Orders.${page(20)}").performClick()
        // The row shows what it is told: nothing moved, and previous and next count from the fifth page still.
        assertEquals(listOf(6, 4, 6, 20), asked)
        assertEquals(
            listOf("6" to "page", "4" to "previous", "6" to "next", "20" to "page").map { (page, via) ->
                Told("Pagination", "select", "Orders.$ROW", mapOf("page" to page, "via" to via))
            },
            analytics.events.map { Told(it.component, it.action, it.testTag, it.props) }
        )
        assertEquals(List(4) { "Orders" }, analytics.events.map { it.screen })
    }

    /** The page on screen is where the row is: it says so, and a press on it asks for nothing. */
    @Test
    fun the_page_on_screen_is_no_button_says_that_it_is_current_and_asks_for_nothing() = runComposeUiTest {
        val asked = mutableListOf<Int>()
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                Pages(page = 5, onPageChange = { asked += it })
            }
        }
        onNodeWithTag(page(5)).assertIsSelected()
        assertEquals(Said("Page 5", "Current page", role = null), said(page(5)))
        // A screen reader is offered no press on it; a press that comes all the same is nothing.
        onNodeWithTag(page(5)).assertHasNoClickAction()
        onNodeWithTag(page(5)).performClick()
        waitForIdle()
        assertEquals(emptyList(), asked)
        assertEquals(emptyList(), analytics.events)
        // Every other page is a button, named by what it opens and not by its number alone.
        listOf(1, 4, 6, 20).forEach { other ->
            // Such a page says nothing of being chosen or not: a screen reader would read "not selected" after each.
            val chosen = onNodeWithTag(page(other)).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Selected)
            assertEquals(null, chosen, "page $other")
            assertEquals(Said("Page $other", state = null, role = Role.Button), said(page(other)))
            onNodeWithTag(page(other)).assertHasClickAction()
        }
        assertEquals(Said("Previous page", state = null, role = Role.Button), said(PREVIOUS))
        assertEquals(Said("Next page", state = null, role = Role.Button), said(NEXT))
    }

    /** What a screen reader presses is what a finger presses: the press it is offered on a page asks for that page. */
    @Test
    fun the_press_a_screen_reader_is_offered_on_a_page_asks_for_that_page() = runComposeUiTest {
        var enabled by mutableStateOf(true)
        val asked = mutableListOf<Int>()
        setContent {
            TestTheme {
                Pages(page = 5, onPageChange = { asked += it }, enabled = enabled)
            }
        }
        onNodeWithTag(page(6)).performSemanticsAction(SemanticsActions.OnClick)
        onNodeWithTag(page(20)).performSemanticsAction(SemanticsActions.OnClick)
        assertEquals(listOf(6, 20), asked)
        // In a row that cannot be pressed the page says so, and a press that comes all the same asks for nothing.
        enabled = false
        waitForIdle()
        onNodeWithTag(page(6)).assertIsNotEnabled()
        onNodeWithTag(page(6)).performSemanticsAction(SemanticsActions.OnClick)
        assertEquals(listOf(6, 20), asked)
    }

    /** The digits are for the eye: an item says what its number means, and a gap says nothing. */
    @Test
    fun a_screen_reader_is_given_the_items_and_neither_their_digits_nor_the_gaps() = runComposeUiTest {
        setContent { TestTheme { Pages(page = 5) } }
        val (named, silent) = onNodeWithTag(ROW).fetchSemanticsNode().children.partition { part ->
            part.config.contains(SemanticsProperties.ContentDescription)
        }
        val heard = named.map { part -> part.config[SemanticsProperties.ContentDescription].single() }
        assertEquals(listOf("Previous page", "Page 1", "Page 4", "Page 5", "Page 6", "Page 20", "Next page"), heard)
        // The two gaps are marks a screen reader is told to pass over.
        assertEquals(2, silent.size)
        silent.forEach { gap -> assertTrue(gap.config.contains(SemanticsProperties.HideFromAccessibility)) }
        onNodeWithText("5", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun the_row_is_a_group_named_a_pagination_and_has_no_name_on_ios() = runComposeUiTest {
        val names = "Pagination"
        setContent { TestTheme { Pages(page = 5) } }
        val config = onNodeWithTag(ROW).fetchSemanticsNode().config
        val named = config.getOrNull(SemanticsProperties.ContentDescription)?.single()
        assertEquals(names, named, "on")
        assertEquals(true, config.getOrNull(SemanticsProperties.IsTraversalGroup), "on")
    }

    @Test
    fun previous_and_next_cannot_be_pressed_at_the_row_s_ends() = runComposeUiTest {
        var page by mutableIntStateOf(1)
        var pages by mutableIntStateOf(PAGES)
        setContent { TestTheme { Pages(page = page, pageCount = pages) } }
        onNodeWithTag(PREVIOUS).assertIsNotEnabled()
        onNodeWithTag(NEXT).assertIsEnabled()
        page = 2
        waitForIdle()
        onNodeWithTag(PREVIOUS).assertIsEnabled()
        page = PAGES - 1
        waitForIdle()
        onNodeWithTag(NEXT).assertIsEnabled()
        page = PAGES
        waitForIdle()
        onNodeWithTag(PREVIOUS).assertIsEnabled()
        onNodeWithTag(NEXT).assertIsNotEnabled()
        // A row of one page has nowhere to go.
        pages = 1
        waitForIdle()
        onNodeWithTag(PREVIOUS).assertIsNotEnabled()
        onNodeWithTag(NEXT).assertIsNotEnabled()
        onNodeWithTag(page(1)).assertIsSelected()
    }

    @Test
    fun a_row_that_is_not_enabled_is_pressed_nowhere() = runComposeUiTest {
        val asked = mutableListOf<Int>()
        var layout by mutableStateOf(PaginationLayout.Numbered)
        setContent {
            TestTheme {
                Pages(
                    page = 5,
                    onPageChange = { asked += it },
                    enabled = false,
                    style = PaginationStyle(layout = layout)
                )
            }
        }
        listOf(PREVIOUS, page(1), page(5), page(6), NEXT).forEach { part ->
            onNodeWithTag(part).assertIsNotEnabled()
            onNodeWithTag(part).performClick()
        }
        // The page on screen is still said to be that.
        onNodeWithTag(page(5)).assertIsSelected()
        layout = PaginationLayout.Compact
        waitForIdle()
        listOf(PREVIOUS, NEXT).forEach { part ->
            onNodeWithTag(part).assertIsNotEnabled()
            onNodeWithTag(part).performClick()
        }
        assertEquals(emptyList(), asked)
    }

    @Test
    fun a_page_that_is_not_one_of_the_pages_is_the_nearest_of_them() = runComposeUiTest {
        var page by mutableIntStateOf(0)
        val asked = mutableListOf<Int>()
        setContent { TestTheme { Pages(page = page, onPageChange = { asked += it }) } }
        onNodeWithTag(page(1)).assertIsSelected()
        onNodeWithTag(PREVIOUS).assertIsNotEnabled()
        onNodeWithTag(NEXT).performClick()
        page = -7
        waitForIdle()
        onNodeWithTag(page(1)).assertIsSelected()
        page = PAGES + 30
        waitForIdle()
        onNodeWithTag(page(PAGES)).assertIsSelected()
        onNodeWithTag(NEXT).assertIsNotEnabled()
        onNodeWithTag(PREVIOUS).performClick()
        // Next from the first page and previous from the last: counted from the page the row took it for.
        assertEquals(listOf(2, PAGES - 1), asked)
    }

    /**
     * A row that has not the room for the pages it is asked to show shows fewer: first fewer beside the page on
     * screen, then fewer at its ends, down to one, and only then the short row. To the pixel: a row in exactly what
     * it asks for, and the next one in a pixel less.
     */
    @Test
    fun a_row_that_has_not_the_room_shows_fewer_pages_and_then_its_place_in_words() = runComposeUiTest {
        var room by mutableStateOf(Dp.Infinity)
        setContent {
            TestTheme {
                Box(if (room == Dp.Infinity) Modifier else Modifier.width(room)) {
                    PantrixPagination(
                        page = 10,
                        pageCount = PAGES,
                        onPageChange = {},
                        siblingCount = 2,
                        boundaryCount = 2,
                        tagKey = "pages"
                    )
                }
            }
        }
        // Two at each end, two on each side, the page and two gaps: eleven items between the two buttons.
        val steps = listOf(
            listOf(1, 2, 8, 9, 10, 11, 12, 19, 20),
            listOf(1, 2, 9, 10, 11, 19, 20),
            listOf(1, 2, 10, 19, 20),
            listOf(1, 10, 20)
        )
        steps.forEach { pages ->
            // Each page, the two gaps and the two buttons, 48dp each and 4dp apart.
            val asksFor = TARGET * (pages.size + 4) + GAP * (pages.size + 3)
            room = asksFor
            waitForIdle()
            assertEquals(pages, shownPages(), "in $asksFor")
            assertEquals(asksFor, bounds(ROW).width)
            room = asksFor + 35.dp
            waitForIdle()
            assertEquals(pages, shownPages(), "in a little more, which is no room for two more items")
            room = asksFor - 1.dp
            waitForIdle()
            assertTrue(shownPages().size < pages.size, "a pixel under $asksFor the row shows ${shownPages()}")
        }
        // Under the row of one page at each end there is no row of numbers left.
        onNodeWithTag(POSITION).assertTextEquals("Page 10 of 20")
        assertEquals(emptyList(), shownPages())
    }

    /**
     * The same to the pixel where a row holds all its pages, where it is asked for one page at each end, and under a
     * finger, where an item keeps the touch target around it: a row in exactly what it asks for is whole, and a
     * pixel less folds it one step.
     */
    @Test
    fun a_row_is_whole_in_exactly_what_it_asks_for_and_folded_in_a_pixel_less() = runComposeUiTest {
        var room by mutableStateOf(Dp.Infinity)
        var pages by mutableIntStateOf(6)
        setContent {
            TestTheme {
                Box(if (room == Dp.Infinity) Modifier else Modifier.width(room)) {
                    Pages(page = 3, pageCount = pages)
                }
            }
        }
        // Six pages are all shown: fewer than a folded row of seven items holds. Under a finger an item has 48dp of
        // room around its 40dp: the row asks for that room.
        room = TARGET * 8 + GAP * 7
        waitForIdle()
        assertEquals(listOf(1, 2, 3, 4, 5, 6), shownPages())
        room -= 1.dp
        waitForIdle()
        assertEquals(listOf(1, 2, 3, 6), shownPages(), "six pages a pixel under what they ask for")
        // One page at each end and none beside the page on screen is the least a row of numbers is.
        pages = PAGES
        room = TARGET * 7 + GAP * 6
        waitForIdle()
        assertEquals(listOf(1, 2, 3, 20), shownPages(), "five items and no gap before the third page")
        room -= 1.dp
        waitForIdle()
        assertEquals(emptyList(), shownPages())
        onNodeWithTag(POSITION).assertTextEquals("Page 3 of 20")
        room = TARGET * 9 + GAP * 8
        waitForIdle()
        assertEquals(listOf(1, 2, 3, 4, 5, 20), shownPages())
        room -= 1.dp
        waitForIdle()
        assertEquals(listOf(1, 2, 3, 20), shownPages(), "a pixel under what the row asks for")
    }

    /**
     * A number wider than a touch target widens its item, as five digits do, and a row of such numbers is wider on some
     * pages than on others. The room is asked for the row as wide as it can be, every item a number as long as the last
     * page's: a row is folded as far on one page as on every other, and does not change as the page moves.
     */
    @Test
    fun the_row_is_folded_alike_on_every_page() = runComposeUiTest {
        var room by mutableStateOf(Dp.Infinity)
        var page by mutableIntStateOf(21000)
        setContent {
            TestTheme {
                Box(if (room == Dp.Infinity) Modifier else Modifier.width(room)) {
                    Pages(page = page, pageCount = 42000)
                }
            }
        }
        val long = bounds(page(42000)).width
        assertTrue(long > ITEM, "the item of page 42000 is $long wide")
        assertEquals(ITEM, bounds(page(1)).width)
        // Previous and next, and seven items between them, each with the room of the last page's.
        val widest = TARGET * 2 + maxOf(long, TARGET) * 7 + GAP * 8
        assertTrue(bounds(ROW).width < widest, "the row on page 21000 is ${bounds(ROW).width} wide, under $widest")
        listOf(widest to 5, widest - 1.dp to 3).forEach { (given, pages) ->
            room = given
            listOf(1, 2, 21000, 41999, 42000).forEach { now ->
                page = now
                waitForIdle()
                onNodeWithTag(page(now)).assertIsSelected()
                // With no gap at an end a row shows a page in its place: as many items, and one page more.
                val gaps = if (now in 3..41998) 2 else 1
                assertEquals(pages + 2 - gaps, shownPages().size, "on page $now in $given")
            }
        }
    }

    @Test
    fun the_short_row_says_where_it_is_between_its_two_buttons() = runComposeUiTest {
        var page by mutableIntStateOf(3)
        val asked = mutableListOf<Int>()
        setContent {
            TestTheme {
                Pages(
                    page = page,
                    pageCount = 10,
                    onPageChange = { asked += it },
                    style = PaginationStyle(layout = PaginationLayout.Compact)
                )
            }
        }
        // The style asks for it in all the room there is.
        onNodeWithTag(page(3)).assertDoesNotExist()
        val words = bounds(POSITION)
        val row = bounds(ROW)
        val (previous, next) = bounds(PREVIOUS) to bounds(NEXT)
        // A button's room is the touch target's, 48dp, the words stand a gap from each, and the row is no wider.
        assertEquals(row.left + 48.dp + GAP, words.left)
        assertEquals(words.right + GAP + 4.dp, next.left)
        assertEquals(row.right - 4.dp, next.right)
        assertEquals(row.left + 4.dp, previous.left)
        assertEquals(48.dp, row.height)
        // The row is as wide as its two buttons and its words, in a window many times that, and the words are in
        // the middle of its height.
        assertEquals(48.dp * 2 + GAP * 2 + words.width, row.width)
        assertTrue(row.width < 300.dp, "the short row is ${row.width} wide")
        val middle = ((words.top + words.bottom) / 2 - (row.top + row.bottom) / 2).value
        assertTrue(middle > -1f && middle < 1f, "the words are $middle from the middle of the row")
        onNodeWithTag(POSITION).assertTextEquals("Page 3 of 10")
        val live = onNodeWithTag(POSITION).fetchSemanticsNode().config.getOrNull(SemanticsProperties.LiveRegion)
        assertEquals(LiveRegionMode.Polite, live)
        onNodeWithTag(NEXT).performClick()
        onNodeWithTag(PREVIOUS).performClick()
        assertEquals(listOf(4, 2), asked)
        // The words have the room they need on the last page, where they are longest: next does not move.
        page = 10
        waitForIdle()
        onNodeWithTag(POSITION).assertTextEquals("Page 10 of 10")
        assertEquals(words to next, bounds(POSITION) to bounds(NEXT))
        onNodeWithTag(NEXT).assertIsNotEnabled()
        onNodeWithTag(PREVIOUS).assertIsEnabled()
    }

    /**
     * A place that scrolls sideways has no width to share out: both rows are there as wide as they ask to be, the
     * short one with all of its words.
     */
    @Test
    fun in_a_place_that_scrolls_sideways_a_row_is_as_wide_as_it_asks_to_be() = runComposeUiTest {
        var layout by mutableStateOf(PaginationLayout.Compact)
        var scrolls by mutableStateOf(false)
        var count by mutableStateOf(2)
        setContent {
            TestTheme {
                val place = if (scrolls) Modifier.width(120.dp).horizontalScroll(rememberScrollState()) else Modifier
                Box(place) { Pages(page = 2, pageCount = count, style = PaginationStyle(layout = layout)) }
            }
        }
        // Of two pages first: a row of their numbers would be narrower than the words are, and is not what is given.
        listOf(2, 20).forEach { pages ->
            scrolls = false
            count = pages
            waitForIdle()
            val words = bounds(POSITION).width
            val short = onNodeWithTag(ROW).getUnclippedBoundsInRoot().width
            scrolls = true
            waitForIdle()
            val said = "of $pages pages, where it scrolls"
            assertEquals(words, onNodeWithTag(POSITION).getUnclippedBoundsInRoot().width, "the words $said")
            assertEquals(short, onNodeWithTag(ROW).getUnclippedBoundsInRoot().width, "the row $said")
        }
        layout = PaginationLayout.Numbered
        waitForIdle()
        assertEquals(TARGET * 9 + GAP * 8, onNodeWithTag(ROW).getUnclippedBoundsInRoot().width)
        assertEquals(listOf(1, 2, 3, 4, 5, 20), shownPages())
    }

    /** Too narrow even for the words, the row keeps its two buttons whole and cuts the words. */
    @Test
    fun in_a_row_too_narrow_for_its_words_the_words_give_way() = runComposeUiTest {
        var room by mutableStateOf(400.dp)
        setContent {
            TestTheme {
                Box(Modifier.width(room)) {
                    Pages(page = 3, pageCount = 10, style = PaginationStyle(layout = PaginationLayout.Compact))
                }
            }
        }
        val whole = bounds(POSITION).width
        val line = bounds(POSITION).height
        val asksFor = bounds(ROW).width
        assertEquals(TARGET * 2 + GAP * 2 + whole, asksFor)
        assertTrue(asksFor < 300.dp, "the short row is $asksFor wide in a place of 400dp")
        room = asksFor
        waitForIdle()
        assertEquals(whole, bounds(POSITION).width, "in what the row asks for")
        room = 140.dp
        waitForIdle()
        assertEquals(140.dp, bounds(ROW).width)
        assertEquals(ITEM to ITEM, bounds(PREVIOUS).width to bounds(NEXT).width)
        assertEquals(140.dp - TARGET * 2 - GAP * 2, bounds(POSITION).width)
        assertEquals(line, bounds(POSITION).height, "the words are still one line")
        assertEquals(bounds(ROW).right - INSET, bounds(NEXT).right)
        // Narrower than its two buttons and what parts them, the row is drawn smaller: both are whole and in it.
        room = HALF_ROW
        waitForIdle()
        val row = bounds(ROW)
        val (previous, next) = bounds(PREVIOUS) to bounds(NEXT)
        assertEquals(HALF_ROW, row.width)
        assertEquals(ITEM / 2, previous.width)
        assertEquals(previous.width to previous.height, next.width to next.height)
        assertEquals(row.left + INSET / 2, previous.left)
        assertEquals(row.right - INSET / 2, next.right)
    }

    /** A place that asks the row what it would be is answered without the row being composed. */
    @Test
    fun the_row_says_what_it_asks_for_to_a_place_that_sizes_by_it() = runComposeUiTest {
        var width by mutableStateOf<IntrinsicSize?>(null)
        setContent {
            TestTheme {
                val asked = width
                if (asked == null) {
                    // In all the room there is, the short row a style asks for: its words whole.
                    Pages(page = 5, style = PaginationStyle(layout = PaginationLayout.Compact))
                } else {
                    Box(Modifier.width(asked)) { Pages(page = 5, modifier = Modifier.fillMaxWidth()) }
                }
            }
        }
        val whole = bounds(POSITION).width
        width = IntrinsicSize.Max
        waitForIdle()
        assertEquals(TARGET * 9 + GAP * 8, bounds(ROW).width, "at its widest, the numbers")
        onNodeWithTag(page(5)).assertIsSelected()
        width = IntrinsicSize.Min
        waitForIdle()
        onNodeWithTag(POSITION).assertTextEquals("Page 5 of 20")
        onNodeWithTag(page(5)).assertDoesNotExist()
        // At its narrowest the row is the short one with all of its words.
        assertEquals(whole, bounds(POSITION).width)
        assertEquals(TARGET * 2 + GAP * 2 + whole, bounds(ROW).width, "at its narrowest, the short row")
    }

    @Test
    fun tab_stops_on_every_item_and_enter_opens_a_page() = runComposeUiTest {
        var page by mutableIntStateOf(5)
        setKeyboardContent { TestTheme { Pages(page = page, onPageChange = { page = it }) } }
        onNodeWithTag(PREVIOUS).requestFocus()
        // The page on screen is a stop too: it is where the row is.
        listOf(page(1), page(4), page(5), page(6), page(20), NEXT).forEach { stop ->
            pressTab()
            onNodeWithTag(stop).assertIsFocused()
        }
        onNodeWithTag(page(6)).requestFocus()
        press(Key.Enter)
        assertEquals(6, page)
        // The page that was opened has moved a place in the row and has the focus still.
        onNodeWithTag(page(6)).assertIsFocused()
        onNodeWithTag(page(6)).assertIsSelected()
        press(Key.Enter)
        assertEquals(6, page)
        pressTab()
        onNodeWithTag(page(7)).assertIsFocused()
        press(Key.Spacebar)
        assertEquals(7, page)
        onNodeWithTag(page(7)).assertIsFocused()
    }

    /** A button that has taken the row to its end cannot be pressed again, and would drop the focus it has. */
    @Test
    fun at_the_row_s_end_the_focus_of_previous_or_next_goes_to_the_page_on_screen() = runComposeUiTest {
        var page by mutableIntStateOf(PAGES - 1)
        setKeyboardContent { TestTheme { Pages(page = page, onPageChange = { page = it }) } }
        onNodeWithTag(NEXT).requestFocus()
        press(Key.Enter)
        assertEquals(PAGES, page)
        onNodeWithTag(NEXT).assertIsNotEnabled()
        onNodeWithTag(page(PAGES)).assertIsFocused()
        page = 2
        waitForIdle()
        onNodeWithTag(PREVIOUS).requestFocus()
        press(Key.Enter)
        assertEquals(1, page)
        onNodeWithTag(page(1)).assertIsFocused()
        // A button that still has somewhere to go keeps its focus.
        onNodeWithTag(NEXT).requestFocus()
        press(Key.Enter)
        assertEquals(2, page)
        onNodeWithTag(NEXT).assertIsFocused()
    }

    @Test
    fun in_the_short_row_the_focus_of_a_button_at_the_end_goes_to_the_other() = runComposeUiTest {
        var page by mutableIntStateOf(2)
        setKeyboardContent {
            TestTheme {
                Pages(
                    page = page,
                    pageCount = 3,
                    onPageChange = { page = it },
                    style = PaginationStyle(layout = PaginationLayout.Compact)
                )
            }
        }
        onNodeWithTag(NEXT).requestFocus()
        press(Key.Enter)
        assertEquals(3, page)
        onNodeWithTag(PREVIOUS).assertIsFocused()
        press(Key.Enter)
        onNodeWithTag(PREVIOUS).assertIsFocused()
        press(Key.Enter)
        assertEquals(1, page)
        onNodeWithTag(NEXT).assertIsFocused()
    }

    /**
     * A row that stops being pressed while a keyboard is on it, as one whose list is loading, leaves the focus where
     * it is: on an item that does nothing, until the row can be pressed again.
     */
    @Test
    fun a_row_that_stops_being_pressed_leaves_the_focus_on_the_item_that_has_it() = runComposeUiTest {
        var enabled by mutableStateOf(true)
        var layout by mutableStateOf(PaginationLayout.Numbered)
        val asked = mutableListOf<Int>()
        setKeyboardContent {
            TestTheme {
                Pages(
                    page = 5,
                    onPageChange = { asked += it },
                    enabled = enabled,
                    style = PaginationStyle(layout = layout)
                )
            }
        }
        listOf(NEXT to 6, page(4) to 4, PREVIOUS to 4, page(5) to null).forEach { (part, asks) ->
            enabled = true
            waitForIdle()
            asked.clear()
            onNodeWithTag(part).requestFocus()
            enabled = false
            waitForIdle()
            onNodeWithTag(part).assertIsFocused()
            onNodeWithTag(part).assertIsNotEnabled()
            press(Key.Enter)
            assertEquals(emptyList(), asked, "$part in a row that cannot be pressed")
            enabled = true
            waitForIdle()
            onNodeWithTag(part).assertIsFocused()
            press(Key.Enter)
            assertEquals(listOfNotNull(asks), asked, "$part once the row can be pressed again")
        }
        layout = PaginationLayout.Compact
        enabled = true
        waitForIdle()
        onNodeWithTag(NEXT).requestFocus()
        enabled = false
        waitForIdle()
        onNodeWithTag(NEXT).assertIsFocused()
    }

    /** A row that cannot be pressed is no stop for Tab: only an item that had the focus already keeps it. */
    @Test
    fun a_row_that_cannot_be_pressed_has_no_stops_for_tab() = runComposeUiTest {
        var layout by mutableStateOf(PaginationLayout.Numbered)
        setKeyboardContent {
            TestTheme {
                Column {
                    Box(Modifier.testTag("before").size(20.dp).focusable())
                    Pages(page = 5, enabled = false, style = PaginationStyle(layout = layout))
                    Box(Modifier.testTag("after").size(20.dp).focusable())
                }
            }
        }
        listOf(PaginationLayout.Numbered, PaginationLayout.Compact).forEach { now ->
            layout = now
            waitForIdle()
            onNodeWithTag("before").requestFocus()
            pressTab()
            onNodeWithTag("after").assertIsFocused()
        }
    }

    /** The numbers and the words are set in the type the caller gives: a larger one makes neither item larger. */
    @Test
    fun the_numbers_and_the_words_are_set_in_the_type_that_is_given() = runComposeUiTest {
        var type by mutableStateOf<TextStyle?>(null)
        var layout by mutableStateOf(PaginationLayout.Compact)
        setContent {
            TestTheme {
                val given = type ?: PantrixTheme.typography.label
                PantrixPagination(
                    page = 2100,
                    pageCount = 4200,
                    onPageChange = {},
                    textStyle = given,
                    style = PaginationStyle(layout = layout),
                    tagKey = "pages"
                )
            }
        }
        val words = bounds(POSITION)
        layout = PaginationLayout.Numbered
        waitForIdle()
        val number = bounds(page(2100)).width
        type = TextStyle(fontSize = 24.sp)
        waitForIdle()
        assertTrue(bounds(page(2100)).width > number + 10.dp, "the item of a number set larger")
        assertEquals(ITEM, bounds(PREVIOUS).width)
        // A number set taller than an item makes its item taller, and the buttons stand in the middle of the row.
        type = TextStyle(fontSize = 48.sp)
        waitForIdle()
        val tall = bounds(page(2100))
        assertTrue(tall.height > ITEM + 10.dp, "the item of a number set at 48sp is ${tall.height} tall")
        val previous = bounds(PREVIOUS)
        val off = ((tall.top + tall.bottom) / 2 - (previous.top + previous.bottom) / 2).value
        assertTrue(off > -1f && off < 1f, "previous is $off from the middle of the row")
        type = TextStyle(fontSize = 24.sp)
        layout = PaginationLayout.Compact
        waitForIdle()
        val larger = bounds(POSITION)
        assertTrue(larger.width > words.width + 20.dp && larger.height > words.height, "the words set larger")
    }

    /**
     * A row can go to its two ends: a button before previous for the first page and one after next for the last,
     * named, told apart in what they report, and dead where the row is at that end already.
     */
    @Test
    fun a_row_can_have_buttons_that_go_to_its_first_page_and_to_its_last() = runComposeUiTest {
        var page by mutableIntStateOf(5)
        var layout by mutableStateOf(PaginationLayout.Numbered)
        val analytics = RecordingAnalytics()
        setKeyboardContent {
            TestTheme(analytics = analytics) {
                PantrixPagination(
                    page = page,
                    pageCount = PAGES,
                    onPageChange = { page = it },
                    firstAndLast = true,
                    style = PaginationStyle(layout = layout),
                    tagKey = "pages"
                )
            }
        }
        val parts = listOf(FIRST, PREVIOUS, page(1), page(4), page(5), page(6), page(20), NEXT, LAST)
        // Two buttons, the seven items of the row and two buttons: eleven places, 48dp each and 4dp apart.
        val lefts = listOf(0, 1, 2, 4, 5, 6, 8, 9, 10).map { place ->
            bounds(ROW).left + INSET + (TARGET + GAP) * place
        }
        assertEquals(lefts, parts.map { bounds(it).left })
        assertEquals(TARGET * 11 + GAP * 10, bounds(ROW).width)
        assertEquals(Said("First page", state = null, role = Role.Button), said(FIRST))
        assertEquals(Said("Last page", state = null, role = Role.Button), said(LAST))
        // The focus of a button that has taken the row to its end goes to the page on screen, as previous's does.
        onNodeWithTag(LAST).requestFocus()
        press(Key.Enter)
        assertEquals(PAGES, page)
        listOf(NEXT, LAST).forEach { onNodeWithTag(it).assertIsNotEnabled() }
        listOf(FIRST, PREVIOUS).forEach { onNodeWithTag(it).assertIsEnabled() }
        onNodeWithTag(page(PAGES)).assertIsFocused()
        onNodeWithTag(FIRST).performClick()
        waitForIdle()
        assertEquals(1, page)
        listOf(FIRST, PREVIOUS).forEach { onNodeWithTag(it).assertIsNotEnabled() }
        listOf(NEXT, LAST).forEach { onNodeWithTag(it).assertIsEnabled() }
        assertEquals(
            listOf("20" to "last", "1" to "first"),
            analytics.events.map { it.props["page"] to it.props["via"] }
        )
        // The short row has them too, outside previous and next, and the focus of one at an end goes across.
        layout = PaginationLayout.Compact
        waitForIdle()
        val short = listOf(FIRST, PREVIOUS, POSITION, NEXT, LAST).map { bounds(it).left }
        assertEquals(short.sorted(), short)
        val row = bounds(ROW)
        assertEquals(row.left + INSET to row.right - INSET, bounds(FIRST).left to bounds(LAST).right)
        onNodeWithTag(LAST).requestFocus()
        press(Key.Enter)
        assertEquals(PAGES, page)
        onNodeWithTag(PREVIOUS).assertIsFocused()
        onNodeWithTag(POSITION).assertTextEquals("Page 20 of 20")
    }

    /** With four buttons the numbers have less room: the row counts them in what it asks for. */
    @Test
    fun a_row_with_four_buttons_folds_where_the_four_and_its_numbers_no_longer_fit() = runComposeUiTest {
        var room by mutableStateOf(TARGET * 11 + GAP * 10)
        setContent {
            TestTheme {
                Box(Modifier.width(room)) {
                    PantrixPagination(
                        page = 10,
                        pageCount = PAGES,
                        onPageChange = {},
                        firstAndLast = true,
                        tagKey = "pages"
                    )
                }
            }
        }
        assertEquals(listOf(1, 9, 10, 11, 20), shownPages())
        room -= 1.dp
        waitForIdle()
        assertEquals(listOf(1, 10, 20), shownPages())
        // Four buttons, five items, and what parts them; a pixel less is the short row with its four buttons.
        room = TARGET * 9 + GAP * 8 - 1.dp
        waitForIdle()
        assertEquals(emptyList(), shownPages())
        listOf(FIRST, PREVIOUS, POSITION, NEXT, LAST).forEach { onNodeWithTag(it).assertExists() }
    }

    /** A language writes numbers in its own digits: the row's numbers and its words are written in them. */
    @Test
    fun the_row_s_numbers_are_written_in_the_digits_of_the_theme_s_language() = runComposeUiTest {
        var layout by mutableStateOf(PaginationLayout.Numbered)
        setContent {
            TestTheme(locale = PantrixLocale.Arabic) {
                Pages(page = 3, pageCount = 10, style = PaginationStyle(layout = layout))
            }
        }
        assertEquals("الصفحة ٤", said(page(4)).name)
        assertEquals("الصفحة ٣", said(page(3)).name)
        layout = PaginationLayout.Compact
        waitForIdle()
        onNodeWithTag(POSITION).assertTextEquals("الصفحة ٣ من ١٠")
    }

    @Test
    fun the_row_s_words_are_in_the_theme_s_language() = runComposeUiTest {
        var layout by mutableStateOf(PaginationLayout.Numbered)
        setContent {
            TestTheme(locale = PantrixLocale.Turkish) {
                Pages(page = 3, pageCount = 10, style = PaginationStyle(layout = layout))
            }
        }
        val named = onNodeWithTag(ROW).fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription)
        assertEquals(listOf("Sayfalama"), named)
        assertEquals(Said("Sayfa 3", "Geçerli sayfa", role = null), said(page(3)))
        assertEquals(Said("Sayfa 4", state = null, role = Role.Button), said(page(4)))
        assertEquals(Said("Önceki sayfa", state = null, role = Role.Button), said(PREVIOUS))
        assertEquals(Said("Sonraki sayfa", state = null, role = Role.Button), said(NEXT))
        layout = PaginationLayout.Compact
        waitForIdle()
        onNodeWithTag(POSITION).assertTextEquals("Sayfa 3 / 10")
    }

    @Test
    fun where_the_language_is_read_from_the_right_the_row_starts_at_the_right() = runComposeUiTest {
        var layout by mutableStateOf(PaginationLayout.Numbered)
        setContent {
            TestTheme(locale = PantrixLocale.Arabic) {
                Box(Modifier.width(600.dp)) {
                    Pages(page = 5, style = PaginationStyle(layout = layout))
                }
            }
        }
        val rights = listOf(PREVIOUS, page(1), page(4), page(5), page(6), page(20), NEXT).map { bounds(it).right }
        assertEquals(rights.sortedDescending(), rights)
        // The row starts where its place does, which is at the right here.
        assertEquals(bounds(ROW).right - INSET, bounds(PREVIOUS).right)
        assertEquals(TARGET * 9 + GAP * 8, bounds(ROW).width)
        layout = PaginationLayout.Compact
        waitForIdle()
        assertTrue(bounds(PREVIOUS).left > bounds(POSITION).right, "previous is at the right of the words")
        assertTrue(bounds(NEXT).right < bounds(POSITION).left, "next is at the left of them")
    }

    /** A row drawn smaller is drawn from the side it starts at: in a language read from the right, from the right. */
    @Test
    fun a_row_narrower_than_its_buttons_is_drawn_smaller_from_where_it_starts() = runComposeUiTest {
        var locale by mutableStateOf(PantrixLocale.English)
        setContent {
            TestTheme(locale = locale) {
                Box(Modifier.width(HALF_ROW)) {
                    Pages(page = 3, pageCount = 10, style = PaginationStyle(layout = PaginationLayout.Compact))
                }
            }
        }
        listOf(PantrixLocale.English, PantrixLocale.Arabic).forEach { now ->
            locale = now
            waitForIdle()
            val row = bounds(ROW)
            // Previous at the side the row starts at, next at its other side, each half its size and whole.
            val (first, last) = if (now == PantrixLocale.Arabic) NEXT to PREVIOUS else PREVIOUS to NEXT
            assertEquals(HALF_ROW, row.width, "in ${now.language}")
            val ends = row.left + INSET / 2 to row.right - INSET / 2
            assertEquals(ends, bounds(first).left to bounds(last).right, "in ${now.language}")
            // Smaller both ways, and in the middle of the row's height still.
            listOf(first, last).forEach { button ->
                val drawn = bounds(button)
                assertEquals(ITEM / 2 to ITEM / 2, drawn.width to drawn.height, "$button in ${now.language}")
                assertEquals((row.top + row.bottom) / 2, (drawn.top + drawn.bottom) / 2, "$button in ${now.language}")
            }
        }
    }

    /** A page that has the focus keeps it while the row around it is folded further, as a window is made narrower. */
    @Test
    fun a_page_keeps_the_focus_as_the_row_is_folded_around_it() = runComposeUiTest {
        var room by mutableStateOf(470.dp)
        setKeyboardContent {
            TestTheme { Box(Modifier.width(room)) { Pages(page = 10) } }
        }
        onNodeWithTag(page(20)).requestFocus()
        assertEquals(listOf(1, 9, 10, 11, 20), shownPages())
        room = 380.dp
        waitForIdle()
        assertEquals(listOf(1, 10, 20), shownPages())
        onNodeWithTag(page(20)).assertIsFocused()
        room = 470.dp
        waitForIdle()
        assertEquals(listOf(1, 9, 10, 11, 20), shownPages())
        onNodeWithTag(page(20)).assertIsFocused()
    }

    @Test
    fun a_row_without_a_key_tags_its_parts_by_their_own_names() = runComposeUiTest {
        var layout by mutableStateOf(PaginationLayout.Numbered)
        setContent {
            TestTheme {
                PantrixPagination(page = 2, pageCount = 3, onPageChange = {}, style = PaginationStyle(layout = layout))
            }
        }
        listOf("Step_previous", "Page_1", "Page_2", "Page_3", "Step_next").forEach { onNodeWithTag(it).assertExists() }
        layout = PaginationLayout.Compact
        waitForIdle()
        listOf("Step_previous", "Text_position", "Step_next").forEach { onNodeWithTag(it).assertExists() }
    }

    /** The room between two items is air and follows the density; an item is a mark and does not. */
    @Test
    fun density_scales_the_room_between_the_items_and_the_room_around_them() = runComposeUiTest {
        var density by mutableStateOf(PantrixDensity.Comfortable)
        setContent { TestTheme(density = density) { Pages(page = 5) } }
        PantrixDensity.entries.forEach { now ->
            density = now
            waitForIdle()
            // Denser, the touch target is no smaller than the platform's own.
            val target = 48.dp * maxOf(now.scale, 1f)
            val item = bounds(page(4))
            assertEquals(40.dp to 40.dp, item.width to item.height, "an item at $now")
            val apart = (bounds(page(5)).left - item.left).value
            val expected = (maxOf(target, 40.dp) + GAP * now.scale).value
            val close = apart > expected - 1f && apart < expected + 1f
            assertTrue(close, "two pages are $apart apart at $now, of $expected")
        }
    }

    @Composable
    private fun Pages(
        page: Int,
        modifier: Modifier = Modifier,
        pageCount: Int = PAGES,
        onPageChange: (Int) -> Unit = {},
        enabled: Boolean = true,
        style: PaginationStyle? = null
    ) {
        PantrixPagination(
            page = page,
            pageCount = pageCount,
            onPageChange = onPageChange,
            modifier = modifier,
            enabled = enabled,
            style = style,
            tagKey = "pages"
        )
    }

    /** The pages the row of numbers shows, from its start: none where the row is the short one. */
    private fun ComposeUiTest.shownPages(): List<Int> = onNodeWithTag(ROW).fetchSemanticsNode().children
        .mapNotNull { part -> part.config.getOrNull(SemanticsProperties.TestTag) }
        .filter { tag -> ".Page_" in tag }
        .map { tag -> tag.substringAfterLast('_').toInt() }

    /** Where the node tagged [tag] is drawn: an item's own square, not the room kept around it. */
    private fun ComposeUiTest.bounds(tag: String): DpRect = onNodeWithTag(tag).getBoundsInRoot()

    /** What a screen reader is given of the node tagged [tag]. */
    private fun ComposeUiTest.said(tag: String): Said {
        val config = onNodeWithTag(tag).fetchSemanticsNode().config
        return Said(
            name = config.getOrNull(SemanticsProperties.ContentDescription)?.single(),
            state = config.getOrNull(SemanticsProperties.StateDescription),
            role = config.getOrNull(SemanticsProperties.Role)
        )
    }

    private fun ComposeUiTest.press(key: Key) {
        onNode(isFocused()).performKeyInput { pressKey(key) }
        waitForIdle()
    }

    private fun ComposeUiTest.pressTab() = press(Key.Tab)

    /** What an item says of itself: its name, its state where it has one, and what kind of thing it is. */
    private data class Said(
        val name: String?,
        val state: String?,
        val role: Role?
    )

    private companion object {
        const val PAGES = 20
        const val ROW = "Pagination_pages"
        const val PREVIOUS = "$ROW.Step_previous"
        const val NEXT = "$ROW.Step_next"
        const val FIRST = "$ROW.Step_first"
        const val LAST = "$ROW.Step_last"
        const val POSITION = "$ROW.Text_position"

        /** An item, drawn: 40dp under a finger, and the room between two items' touch targets. */
        val ITEM = 40.dp
        val GAP = 4.dp

        /** The room an item has under a finger: Android's touch target around its 40dp. */
        val TARGET = 48.dp

        /** How far an item stands in from the edge of its touch target. */
        val INSET = (TARGET - ITEM) / 2

        /** Half what the short row's two buttons and what parts them ask for: a row drawn at half its size. */
        val HALF_ROW = (TARGET * 2 + GAP * 2) / 2

        fun page(number: Int): String = "$ROW.Page_$number"
    }
}
