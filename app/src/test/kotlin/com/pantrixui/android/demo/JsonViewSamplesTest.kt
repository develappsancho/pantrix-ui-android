package com.pantrixui.android.demo

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasParent
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.demo.catalog.DemoLanguage
import com.pantrixui.android.demo.catalog.LocalDemoLanguage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.ComponentExamples
import com.pantrixui.android.foundation.platform.ClipboardTraits
import com.pantrixui.android.foundation.platform.LocalClipboardTraits
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.leaveTouchModeAsAKeyDoes
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The page "JsonView". A document is read by what is open in it, so each test looks at which lines are there: a line
 * is found by its tag, `JsonView_<tagKey>.Row_<path>` with the path as it is written, and the line of a member is
 * there only while what holds it is open. A line that folds says which way it is by the one action it offers a screen
 * reader, to collapse or to expand.
 *
 * Every view of the page has a button that copies, so the clipboard is the test's own in every test: the machine's
 * belongs to whoever runs the tests.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class JsonViewSamplesTest {
    /** Foundation's shortcuts on Android are on Control, whatever machine the tests run on. */
    private val shortcutKey = Key.CtrlLeft

    /** What a screen reader skips: the node is in the tree, and marked to be passed over. */
    private val passedOverByAScreenReader = SemanticsMatcher.keyIsDefined(SemanticsProperties.HideFromAccessibility)

    /** As it comes, a document is open to its last level, and it is written as its text wrote it. */
    @Test
    fun the_response_is_open_to_its_last_level_and_keeps_what_its_text_wrote() = runComposeUiTest {
        setContent { Page() }
        assertOpen(view = "response", path = "root")
        assertOpen(view = "response", path = "/items/1")
        line(view = "response", path = "/items/1/sku").assertExists()
        // The quotes, the comma that ends a line, and a number to its last digit: `249.90` and not `249.9`.
        onNode(hasTestTag("JsonView_response.Row_/total") and hasText("\"total\": 249.90,")).assertExists()
        onNode(hasTestTag("JsonView_response.Row_/coupon") and hasText("\"coupon\": null,")).assertExists()
        // The line that closes an open value is there while the value is open.
        onNodeWithTag("JsonView_response.End_/items").assertExists()
    }

    /**
     * A press folds a line onto itself and another opens it. Folded, the line says its name, how many things it holds
     * and how deep it is, the last two in the theme's words; open, it has nothing folded away and counts nothing. The
     * text's own value has no name to say.
     */
    @Test
    fun a_press_folds_a_line_of_the_response_and_another_opens_it() = runComposeUiTest {
        setContent { Page() }
        line(view = "response", path = "/items").performScrollTo().performClick()
        waitForIdle()
        assertFolded(view = "response", path = "/items")
        line(view = "response", path = "/items/0").assertDoesNotExist()
        onNodeWithTag("JsonView_response.End_/items").assertDoesNotExist()
        line(view = "response", path = "/items").assertContentDescriptionEquals("items, Öğe sayısı: 2, Düzey 2")

        line(view = "response", path = "/items").performClick()
        waitForIdle()
        assertOpen(view = "response", path = "/items")
        line(view = "response", path = "/items/0/sku").assertExists()
        line(view = "response", path = "/items").assertContentDescriptionEquals("items, Düzey 2")
        line(view = "response", path = "root").assertContentDescriptionEquals("Düzey 1")
    }

    /** `1` opens the text's own value alone, `2` what that one holds too, and without a depth every level is open. */
    @Test
    fun choosing_a_depth_opens_the_document_that_far_and_no_further() = runComposeUiTest {
        setContent { Page() }
        assertOpen(view = "by_depth", path = "root")
        assertFolded(view = "by_depth", path = "/customer")
        assertFolded(view = "by_depth", path = "/items")
        line(view = "by_depth", path = "/customer/name").assertDoesNotExist()

        onNodeWithTag("SegmentButton_depth.Segment_two").performScrollTo().performClick()
        waitForIdle()
        assertOpen(view = "by_depth", path = "/customer")
        assertOpen(view = "by_depth", path = "/items")
        assertFolded(view = "by_depth", path = "/items/0")
        line(view = "by_depth", path = "/items/0/sku").assertDoesNotExist()

        onNodeWithTag("SegmentButton_depth.Segment_all").performScrollTo().performClick()
        waitForIdle()
        assertOpen(view = "by_depth", path = "/items/0")
        line(view = "by_depth", path = "/items/0/sku").assertExists()

        onNodeWithTag("SegmentButton_depth.Segment_one").performScrollTo().performClick()
        waitForIdle()
        assertOpen(view = "by_depth", path = "root")
        assertFolded(view = "by_depth", path = "/customer")
        line(view = "by_depth", path = "/items/0").assertDoesNotExist()
    }

    /**
     * The view keeps what its reader pressed: a line opened under a depth that folds it stays open, and one folded
     * under a depth that opens it stays folded. Another depth starts again from itself.
     */
    @Test
    fun what_the_reader_pressed_is_kept_until_another_depth_is_chosen() = runComposeUiTest {
        setContent { Page() }
        line(view = "by_depth", path = "/customer").performScrollTo().performClick()
        waitForIdle()
        assertOpen(view = "by_depth", path = "/customer")
        line(view = "by_depth", path = "/customer/name").assertExists()
        // The other line of its level is as the depth has it.
        assertFolded(view = "by_depth", path = "/items")

        onNodeWithTag("SegmentButton_depth.Segment_two").performScrollTo().performClick()
        waitForIdle()
        line(view = "by_depth", path = "/customer").performScrollTo().performClick()
        waitForIdle()
        assertFolded(view = "by_depth", path = "/customer")
        assertOpen(view = "by_depth", path = "/items")

        onNodeWithTag("SegmentButton_depth.Segment_all").performScrollTo().performClick()
        waitForIdle()
        assertOpen(view = "by_depth", path = "/customer")
        line(view = "by_depth", path = "/customer/name").assertExists()
    }

    /**
     * Sixty readings of six lines each, between the two brackets of their array. The view is as tall as its modifier
     * says, builds the lines that are in that room and no others, and scrolls to the last of them inside it.
     */
    @Test
    fun the_long_document_is_as_tall_as_its_modifier_says_and_scrolls_inside_it() = runComposeUiTest {
        setContent { Page() }
        onNodeWithTag("JsonView_readings").performScrollTo().assertHeightIsEqualTo(280.dp)
        line(view = "readings", path = "root").assertIsDisplayed()
        val built = onAllNodes(aLineOf(view = "readings")).fetchSemanticsNodes().size
        assertTrue(built in 1 until LINES / 4, "$built of the $LINES lines are built")
        line(view = "readings", path = "/59/ok").assertDoesNotExist()

        onNode(theListOf(view = "readings")).performScrollToIndex(LINES - 1)
        waitForIdle()
        line(view = "readings", path = "/59/ok").assertIsDisplayed()
        onNodeWithTag("JsonView_readings.End_root").assertIsDisplayed()
        line(view = "readings", path = "root").assertDoesNotExist()
        onNodeWithTag("JsonView_readings").assertHeightIsEqualTo(280.dp)
    }

    /**
     * Forty-eight orders, each folded onto its line, in a room that shows the first few of them. A search marks what
     * it looks for, opens the orders that hold it and no other, and brings the first of them on the screen: the
     * twelfth order, which was under the foot of the room. Emptied, it leaves no mark, and what it opened folds again.
     */
    @Test
    fun a_search_marks_what_it_finds_opens_what_holds_it_and_brings_the_first_of_it_on_the_screen() = runComposeUiTest {
        setContent { Page() }
        onNodeWithTag("JsonView_orders").performScrollTo().assertHeightIsEqualTo(240.dp)
        assertFolded(view = "orders", path = "/0")
        line(view = "orders", path = "/11").assertDoesNotExist()

        onNodeWithTag("TextField_order_search").performTextInput("returned")
        waitForIdle()
        // The view went to the first line that shows it: the status of the twelfth order, inside the view's room.
        line(view = "orders", path = "root").assertDoesNotExist()
        val view = onNodeWithTag("JsonView_orders").performScrollTo().getUnclippedBoundsInRoot()
        val found = line(view = "orders", path = "/11/status").assertIsDisplayed().getUnclippedBoundsInRoot()
        assertTrue(found.top >= view.top && found.bottom <= view.bottom, "the line is at $found, and the view at $view")
        assertEquals(listOf("returned"), markedOn(view = "orders", path = "/11/status"))
        assertEquals(emptyList(), markedOn(view = "orders", path = "/11/total"))
        // The order after it holds none of it, and is folded as the depth has it.
        assertFolded(view = "orders", path = "/12")
        // Every order that holds it is open, down to the last of the document.
        listOf("/23", "/35", "/47").forEach { order ->
            onNode(theListOf(view = "orders")).performScrollToNode(hasTestTag("JsonView_orders.Row_$order/status"))
            assertEquals(listOf("returned"), markedOn(view = "orders", path = "$order/status"), "the order at $order")
        }

        onNodeWithTag("TextField_order_search").performTextClearance()
        waitForIdle()
        onNode(theListOf(view = "orders")).performScrollToNode(hasTestTag("JsonView_orders.Row_/11"))
        assertFolded(view = "orders", path = "/11")
        line(view = "orders", path = "/11/status").assertDoesNotExist()
        // Opened by a press now, the order's lines carry no mark.
        line(view = "orders", path = "/11").performScrollTo().performClick()
        waitForIdle()
        onNode(theListOf(view = "orders")).performScrollToNode(hasTestTag("JsonView_orders.Row_/11/status"))
        assertEquals(emptyList(), markedOn(view = "orders", path = "/11/status"))
    }

    /**
     * What is looked for is found in a name as in a value, in capitals or in small letters: every order has a member
     * called `status`, and one that is looked for in capitals opens them all and is marked in each.
     */
    @Test
    fun a_search_looks_in_the_names_as_in_the_values_in_capitals_or_in_small_letters() = runComposeUiTest {
        setContent { Page() }
        onNodeWithTag("JsonView_orders").performScrollTo()
        onNodeWithTag("TextField_order_search").performTextInput("STATUS")
        waitForIdle()
        assertOpen(view = "orders", path = "/0")
        assertEquals(listOf("status"), markedOn(view = "orders", path = "/0/status"))
        assertEquals(emptyList(), markedOn(view = "orders", path = "/0/id"))
        assertOpen(view = "orders", path = "/1")
        assertEquals(listOf("status"), markedOn(view = "orders", path = "/1/status"))

        onNodeWithTag("TextField_order_search").performTextReplacement("Returned")
        waitForIdle()
        assertEquals(listOf("returned"), markedOn(view = "orders", path = "/11/status"))
    }

    /**
     * Every line starts with its number in the open document, which a screen reader passes over: eleven lines, so the
     * last two numbers are a digit wider than the others, and all of them end under one another. A folded value keeps
     * its number and the lines after it keep theirs: the sixth line on the screen is still the tenth of the document.
     */
    @Test
    fun every_line_carries_its_number_and_keeps_it_when_a_value_before_it_is_folded() = runComposeUiTest {
        setContent { Page() }
        onNodeWithTag("JsonView_webhook").performScrollTo()
        // A line's number is one part of it that a screen reader passes over. A line that folds has two more, its
        // own words and its chevron, and no other line has any.
        val folding = listOf("Row_root", "Row_/request")
        val passedOver = WEBHOOK_LINES.associateWith { line ->
            val parts = hasParent(hasTestTag("JsonView_webhook.$line")) and passedOverByAScreenReader
            onAllNodes(parts, useUnmergedTree = true).fetchSemanticsNodes().size
        }
        assertEquals(WEBHOOK_LINES.associateWith { line -> if (line in folding) 3 else 1 }, passedOver)
        val third = numberOf(view = "webhook", path = "/order")
        val ninth = numberOf(view = "webhook", path = "/signature")
        val tenth = numberOf(view = "webhook", path = "/handled")
        assertTrue(third.right <= wordsOf(view = "webhook", path = "/order").left, "a number stands before its line")
        assertEquals(third.width, ninth.width, "the third line's number and the ninth's are one digit wide")
        val widths = "the tenth line's number is ${tenth.width} wide, and the ninth's ${ninth.width}"
        assertTrue(tenth.width > ninth.width * WIDER_BY_A_DIGIT, widths)
        assertEquals(listOf(ninth.right, ninth.right), listOf(third.right, tenth.right), "where the numbers end")

        line(view = "webhook", path = "/request").performScrollTo().performClick()
        waitForIdle()
        assertFolded(view = "webhook", path = "/request")
        line(view = "webhook", path = "/request/method").assertDoesNotExist()
        assertEquals(ninth.width, numberOf(view = "webhook", path = "/signature").width, "the ninth line's number")
        assertEquals(tenth.width, numberOf(view = "webhook", path = "/handled").width, "the tenth line's number")
    }

    /**
     * The signature is too long for the card. At first its line goes on under itself, inside the view, and is one
     * line of the document with one number. With the switch off the value is on one line of text, wider than the
     * view, which keeps its width, and the document scrolls sideways under a finger.
     */
    @Test
    fun the_switch_keeps_the_long_value_on_one_line_and_lets_the_document_scroll_sideways() = runComposeUiTest {
        setContent { Page() }
        val view = onNodeWithTag("JsonView_webhook").performScrollTo().getUnclippedBoundsInRoot()
        val short = wordsOf(view = "webhook", path = "/order")
        val wrapped = wordsOf(view = "webhook", path = "/signature")
        assertTrue(wrapped.height >= short.height * 2, "the long value is ${wrapped.height} tall")
        assertTrue(wrapped.right <= view.right, "the long value ends at ${wrapped.right}, the view at ${view.right}")
        assertEquals(wrapped.top, numberOf(view = "webhook", path = "/signature").top, "where its one number stands")

        onNodeWithTag("SwitchButton_soft_wrap").performScrollTo().performClick()
        waitForIdle()
        val whole = onNodeWithTag("JsonView_webhook").performScrollTo().getUnclippedBoundsInRoot()
        val long = wordsOf(view = "webhook", path = "/signature")
        assertEquals(short.height, long.height, "the long value is on one line of text")
        assertTrue(long.width > whole.width, "the long value is ${long.width} wide, and the view ${whole.width}")
        assertEquals(view.width, whole.width, "the view keeps its width")
        onNodeWithTag("JsonView_webhook").performTouchInput {
            swipe(start = Offset(width * 0.8f, centerY), end = Offset(width * 0.2f, centerY))
        }
        waitForIdle()
        val moved = wordsOf(view = "webhook", path = "/signature")
        assertTrue(moved.left < long.left, "the long value is at ${moved.left}, and was at ${long.left}")
        assertEquals(whole, onNodeWithTag("JsonView_webhook").getUnclippedBoundsInRoot(), "the view itself stays")

        // Switched on again, no line is wider than the view.
        onNodeWithTag("SwitchButton_soft_wrap").performScrollTo().performClick()
        waitForIdle()
        assertEquals(wrapped.height, wordsOf(view = "webhook", path = "/signature").height)
    }

    /**
     * The button copies the whole document as an open view writes it, a value to a line and two spaces a level,
     * whatever is folded on the screen. The card's line says that it was copied, in the words the code's own copy
     * button has for it, and the button says so itself for two seconds.
     */
    @Test
    fun the_button_copies_the_whole_document_and_the_card_says_that_it_was_copied() = runComposeUiTest {
        val clipboard = RecordingClipboard()
        setContent { Page(clipboard = clipboard) }
        assertEquals("Son olay: henüz yok", result(of = "JsonViewCopy"))
        // One level is open: what the shortcuts hold is folded away, and is copied all the same.
        assertFolded(view = "copyable", path = "/shortcuts")
        line(view = "copyable", path = "/shortcuts/0").assertDoesNotExist()
        onNodeWithTag(COPY).performScrollTo().assertContentDescriptionEquals("Kopyala")
        // The clock is driven by hand from here: left to itself it runs on to the end of the two seconds.
        mainClock.autoAdvance = false
        onNodeWithTag(COPY).performClick()
        mainClock.advanceTimeBy(A_MOMENT)
        assertEquals(listOf(SETTINGS_WRITTEN), clipboard.texts)
        assertEquals("Son olay: Belge panoya kopyalandı", result(of = "JsonViewCopy"))
        onNodeWithTag(COPY).assertContentDescriptionEquals("Kopyalandı")
        mainClock.advanceTimeBy(TICK_MILLIS - A_MOMENT * 3)
        onNodeWithTag(COPY).assertContentDescriptionEquals("Kopyalandı")
        mainClock.advanceTimeBy(A_MOMENT * 4)
        onNodeWithTag(COPY).assertContentDescriptionEquals("Kopyala")
    }

    /** A clipboard that refuses, as a browser may: the card's line says that nothing was copied, and no tick lies. */
    @Test
    fun a_copy_that_does_not_get_to_the_clipboard_is_told_to_the_card_as_one() = runComposeUiTest {
        val clipboard = RecordingClipboard(refuses = true)
        setContent { Page(clipboard = clipboard) }
        onNodeWithTag(COPY).performScrollTo().performClick()
        waitForIdle()
        assertEquals(emptyList(), clipboard.texts)
        assertEquals("Son olay: Belge panoya kopyalanamadı", result(of = "JsonViewCopy"))
        onNodeWithTag(COPY).assertContentDescriptionEquals("Kopyala")
    }

    /**
     * The view under it shows the same document and was asked for neither: it has no button, and a mouse drawn over
     * one of its lines selects nothing for the keys that copy. Drawn over the same line of the view above, it selects
     * what the line says, and the keys copy that.
     */
    @Test
    fun the_view_asked_for_no_button_and_no_selection_has_neither() = runComposeUiTest {
        val clipboard = RecordingClipboard()
        setContent { Page(clipboard = clipboard) }
        onNodeWithTag("JsonView_not_copyable").performScrollTo().assertIsDisplayed()
        onNodeWithTag("JsonView_not_copyable.Button_copy").assertDoesNotExist()
        onNodeWithTag(COPY).assertExists()
        assertFolded(view = "not_copyable", path = "/shortcuts")
        onNode(hasTestTag("JsonView_not_copyable.Row_/theme") and hasText("\"theme\": \"dark\",")).assertExists()

        drawOver(view = "not_copyable", path = "/theme")
        copyByKeys()
        assertEquals(emptyList(), clipboard.texts, "what the keys copied from a view that is not selectable")
        drawOver(view = "copyable", path = "/theme")
        copyByKeys()
        // Foundation answers the keys that copy as they go down and as they come up: the same text, put there twice.
        assertEquals(listOf("\"theme\": \"dark\","), clipboard.texts.distinct())
    }

    /**
     * What is open is the example's own state. It starts as `jsonViewPaths(json, depth = 1)` gives it, the text's own
     * value alone; each button puts another set there, and a press on a line asks for the set with that line's path
     * added or taken out. The "Son olay" line of the card says how many paths are open after each.
     */
    @Test
    fun both_buttons_and_a_press_on_a_line_change_what_is_open_and_the_card_says_how_much_is() = runComposeUiTest {
        setContent { Page() }
        assertEquals("Son olay: henüz yok", result(of = "JsonViewControlled"))
        assertOpen(view = "settings", path = "root")
        assertFolded(view = "settings", path = "/notifications")
        assertFolded(view = "settings", path = "/shortcuts")

        onNodeWithTag("Button_json_open_all").performScrollTo().performClick()
        waitForIdle()
        assertEquals("Son olay: Hepsi açıldı, açık yol: 6", result(of = "JsonViewControlled"))
        assertOpen(view = "settings", path = "/notifications/quietHours")
        line(view = "settings", path = "/notifications/quietHours/from").assertExists()
        line(view = "settings", path = "/shortcuts/1/action").assertExists()

        // A line that is open is folded by a press: its path is taken out, and the paths under it stay in the set.
        line(view = "settings", path = "/shortcuts").performScrollTo().performClick()
        waitForIdle()
        assertEquals("Son olay: Satıra basıldı, açık yol: 5", result(of = "JsonViewControlled"))
        assertFolded(view = "settings", path = "/shortcuts")
        line(view = "settings", path = "/shortcuts/0").assertDoesNotExist()
        assertOpen(view = "settings", path = "/notifications")

        onNodeWithTag("Button_json_close_all").performScrollTo().performClick()
        waitForIdle()
        assertEquals("Son olay: Hepsi kapatıldı, açık yol: 0", result(of = "JsonViewControlled"))
        // Nothing is open: the document is the one line of its own value, folded.
        assertFolded(view = "settings", path = "root")
        line(view = "settings", path = "/theme").assertDoesNotExist()
        assertEquals(1, onAllNodes(aLineOf(view = "settings")).fetchSemanticsNodes().size)

        line(view = "settings", path = "root").performScrollTo().performClick()
        waitForIdle()
        assertEquals("Son olay: Satıra basıldı, açık yol: 1", result(of = "JsonViewControlled"))
        assertOpen(view = "settings", path = "root")
        line(view = "settings", path = "/theme").assertExists()
        assertFolded(view = "settings", path = "/notifications")
    }

    /**
     * With the screen's own state a search marks and the screen opens: the paths `jsonViewSearchPaths` gives are
     * added to the screen's set, in capitals or in small letters. Without the search what is open is the screen's set
     * again.
     */
    @Test
    fun with_the_screen_s_own_state_a_search_opens_what_the_screen_adds_to_its_set() = runComposeUiTest {
        setContent { Page() }
        onNodeWithTag("JsonView_searched_settings").performScrollTo()
        assertOpen(view = "searched_settings", path = "root")
        assertFolded(view = "searched_settings", path = "/notifications")
        assertFolded(view = "searched_settings", path = "/shortcuts")

        onNodeWithTag("TextField_settings_search").performTextInput("ctrl")
        waitForIdle()
        listOf("/shortcuts", "/shortcuts/0", "/shortcuts/1").forEach { path ->
            assertOpen(view = "searched_settings", path = path)
        }
        assertEquals(listOf("Ctrl"), markedOn(view = "searched_settings", path = "/shortcuts/0/keys"))
        assertEquals(listOf("Ctrl"), markedOn(view = "searched_settings", path = "/shortcuts/1/keys"))
        assertEquals(emptyList(), markedOn(view = "searched_settings", path = "/shortcuts/1/action"))
        // What holds none of it is as the screen's set has it.
        assertFolded(view = "searched_settings", path = "/notifications")

        onNodeWithTag("TextField_settings_search").performTextClearance()
        waitForIdle()
        assertOpen(view = "searched_settings", path = "root")
        assertFolded(view = "searched_settings", path = "/shortcuts")
        line(view = "searched_settings", path = "/shortcuts/0").assertDoesNotExist()
        assertFolded(view = "searched_settings", path = "/notifications")
    }

    /**
     * While a search is there, a press asks the screen as it always does: a line the search does not hold opens, and
     * its path is the screen's from then on. A line the search holds stays open under a press: the press takes its
     * path out of the screen's set, and the search's paths are added to the set again.
     */
    @Test
    fun a_line_the_search_holds_open_stays_open_under_a_press_while_the_search_is_there() = runComposeUiTest {
        setContent { Page() }
        onNodeWithTag("TextField_settings_search").performScrollTo().performTextInput("ctrl")
        waitForIdle()
        line(view = "searched_settings", path = "/notifications").performScrollTo().performClick()
        waitForIdle()
        assertOpen(view = "searched_settings", path = "/notifications")

        line(view = "searched_settings", path = "/shortcuts").performScrollTo().performClick()
        waitForIdle()
        assertOpen(view = "searched_settings", path = "/shortcuts")
        line(view = "searched_settings", path = "/shortcuts/0/keys").assertExists()

        onNodeWithTag("TextField_settings_search").performTextClearance()
        waitForIdle()
        // What is open is the screen's set alone: the line that was pressed open, and not the one whose path the
        // press took out of it.
        assertOpen(view = "searched_settings", path = "root")
        assertOpen(view = "searched_settings", path = "/notifications")
        assertFolded(view = "searched_settings", path = "/shortcuts")
        line(view = "searched_settings", path = "/shortcuts/0").assertDoesNotExist()
    }

    /**
     * A comma after the last member: the reading stops at the bracket that follows it, the first character of the
     * fourth line. The note says so in the theme's language, and the text stands under it line by line, as it is.
     */
    @Test
    fun a_text_that_is_not_json_is_shown_as_it_is_under_a_note_of_where_the_reading_stopped() = runComposeUiTest {
        setContent { Page() }
        val note = hasParent(hasTestTag("JsonView_not_json.Note_fault"))
        onNode(note and hasText("JSON okunamadı: satır 4, sütun 1")).assertExists()

        val inTheView = hasAnyAncestor(hasTestTag("JsonView_not_json"))
        onNode(inTheView and hasText("{")).assertExists()
        onNode(inTheView and hasText("  \"id\": 4821,")).assertExists()
        onNode(inTheView and hasText("  \"status\": \"shipped\",")).assertExists()
        onNode(inTheView and hasText("}")).assertExists()
        // Nothing of it folds: none of its lines is a line of a document.
        assertEquals(0, onAllNodes(aLineOf(view = "not_json")).fetchSemanticsNodes().size)
    }

    @Test
    fun the_note_over_a_text_that_is_not_json_is_in_the_theme_s_language() = runComposeUiTest {
        setContent { Page(language = DemoLanguage.English) }
        val note = hasParent(hasTestTag("JsonView_not_json.Note_fault"))
        onNode(note and hasText("JSON could not be read: line 4, column 1")).assertExists()
    }

    /** In English the card's line says of a copy what the page's English says, and a folded line what the theme's. */
    @Test
    fun in_english_a_copy_and_a_folded_line_are_told_in_english() = runComposeUiTest {
        setContent { Page(language = DemoLanguage.English) }
        onNodeWithTag(COPY).performScrollTo().assertContentDescriptionEquals("Copy").performClick()
        waitForIdle()
        assertEquals("Last event: Document copied to the clipboard", result(of = "JsonViewCopy"))
        line(view = "copyable", path = "/shortcuts").assertContentDescriptionEquals("shortcuts, Items: 2, Level 2")
    }

    /**
     * In the card the view has a style of its own: 24dp for each level, and no room between its sides and its lines,
     * which a view with the platform's style has.
     */
    @Test
    fun the_view_in_the_card_sets_its_lines_in_as_its_own_style_says() = runComposeUiTest {
        setContent { Page() }
        val own = wordsOf(view = "in_a_card", path = "root").left
        val member = wordsOf(view = "in_a_card", path = "/customer").left
        val inner = wordsOf(view = "in_a_card", path = "/customer/name").left
        assertEquals(24.dp, member - own)
        assertEquals(24.dp, inner - member)

        val fromItsSide = own - onNodeWithTag("JsonView_in_a_card").getUnclippedBoundsInRoot().left
        val usual = wordsOf(view = "response", path = "root").left -
            onNodeWithTag("JsonView_response").getUnclippedBoundsInRoot().left
        assertTrue(fromItsSide < usual, "the first line starts $fromItsSide from the side, and $usual without a style")
    }

    /**
     * The line at [path] of the view [view]: a path as it is written, `/items/0`, and `root` for the text's own
     * value.
     */
    private fun ComposeUiTest.line(
        view: String,
        path: String
    ): SemanticsNodeInteraction = onNodeWithTag("JsonView_$view.Row_$path")

    /** The line at [path] of the view [view] is open: a press folds it. */
    private fun ComposeUiTest.assertOpen(
        view: String,
        path: String
    ) = assertEquals(listOf("collapse"), offeredBy(view, path), "what a press does on the line $path of $view")

    /** The line at [path] of the view [view] is folded: a press opens it. */
    private fun ComposeUiTest.assertFolded(
        view: String,
        path: String
    ) = assertEquals(listOf("expand"), offeredBy(view, path), "what a press does on the line $path of $view")

    /** What the line at [path] of the view [view] offers a screen reader for a press: one action, and never both. */
    private fun ComposeUiTest.offeredBy(
        view: String,
        path: String
    ): List<String> {
        val config = line(view, path).fetchSemanticsNode().config
        return listOfNotNull(
            "collapse".takeIf { config.getOrNull(SemanticsActions.Collapse) != null },
            "expand".takeIf { config.getOrNull(SemanticsActions.Expand) != null }
        )
    }

    /**
     * Where the words of the line at [path] of the view [view] stand, from the corner of the window. A line that
     * folds says what it is in words, and its own words are no text of the tree any more: they are found by where
     * they stand, after the line's number and its chevron, as the last of the line's parts.
     */
    private fun ComposeUiTest.wordsOf(
        view: String,
        path: String
    ): DpRect {
        val parts = onAllNodes(hasParent(hasTestTag("JsonView_$view.Row_$path")), useUnmergedTree = true)
        return parts.fetchSemanticsNodes().indices.map { parts[it].getUnclippedBoundsInRoot() }.maxBy { it.left }
    }

    /**
     * Where the number of the line at [path] of the view [view] stands: of a line that holds one value, whose number
     * is the one part of it a screen reader passes over. What the number says is drawn and not told to the tree, so a
     * test knows it by how wide it is.
     */
    private fun ComposeUiTest.numberOf(
        view: String,
        path: String
    ): DpRect {
        val number = hasParent(hasTestTag("JsonView_$view.Row_$path")) and passedOverByAScreenReader
        return onNode(number, useUnmergedTree = true).getUnclippedBoundsInRoot()
    }

    /**
     * The letters of the line at [path] of the view [view] that a search marked, each run of them: read from the text
     * the line is drawn from, where a mark is a fill behind the letters. Of a line that holds one value: the words of
     * a line that folds are not in the tree.
     */
    private fun ComposeUiTest.markedOn(
        view: String,
        path: String
    ): List<String> {
        val words = hasParent(hasTestTag("JsonView_$view.Row_$path")) and
            SemanticsMatcher.keyIsDefined(SemanticsProperties.Text)
        val layouts = mutableListOf<TextLayoutResult>()
        onNode(words, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { assertTrue(it(layouts)) }
        val written = layouts.single().layoutInput.text
        val marks = written.spanStyles.filter { it.item.background.isSpecified }
        return marks.map { written.text.substring(it.start, it.end) }
    }

    /**
     * Presses the mouse at the start of the words of the line at [path] of the view [view] and lets it go past their
     * end: what a reader does to select the line.
     */
    private fun ComposeUiTest.drawOver(
        view: String,
        path: String
    ) {
        // A mouse takes the screen out of touch mode, as a key does: the view can take the focus, and the keys.
        leaveTouchModeAsAKeyDoes()
        val whole = onNodeWithTag("JsonView_$view").performScrollTo().getUnclippedBoundsInRoot()
        val words = wordsOf(view, path)
        val middle = (words.top + words.bottom) / 2 - whole.top
        onNodeWithTag("JsonView_$view").performMouseInput {
            moveTo(Offset((words.left - whole.left).toPx() + 1f, middle.toPx()))
            press()
            moveTo(Offset((words.right - whole.left).toPx() + PAST, middle.toPx()))
            release()
        }
        waitForIdle()
    }

    /** Presses the keys that copy on whatever has the focus. */
    private fun ComposeUiTest.copyByKeys() {
        onNodeWithTag(COPY).performKeyInput { withKeyDown(shortcutKey) { pressKey(Key.C) } }
        waitForIdle()
    }

    /** A line of the document the view [view] shows, whichever it is. */
    private fun aLineOf(view: String) = SemanticsMatcher("a line of $view") { node ->
        node.config.getOrNull(SemanticsProperties.TestTag).orEmpty().startsWith("JsonView_$view.Row_")
    }

    /** The list inside the view [view], which is what scrolls. */
    private fun theListOf(view: String) = hasScrollToIndexAction() and hasAnyAncestor(hasTestTag("JsonView_$view"))

    /**
     * What the "Son olay" line of the example [of] says. The line is its card's, tagged with `log_` and the name of
     * the example's composable: a tag keeps the first [TAG_KEY_LENGTH] characters of its key, in lower case.
     */
    private fun ComposeUiTest.result(of: String): String {
        val line = "Text_" + "log_${of.lowercase()}".take(TAG_KEY_LENGTH)
        val said = onNodeWithTag(line).fetchSemanticsNode().config[SemanticsProperties.Text]
        return said.joinToString(separator = "") { it.text }
    }
}

/**
 * The page as the app shows it: light, in Turkish unless another [language] is asked for, and with motion off. Its
 * clipboard is [clipboard], which can be written to whatever the machine the tests run on has, and is never the
 * machine's own.
 */
@Composable
private fun Page(
    language: DemoLanguage = DemoLanguage.Turkish,
    clipboard: Clipboard = remember { RecordingClipboard() }
) {
    CompositionLocalProvider(
        LocalDemoLanguage provides language,
        LocalClipboard provides clipboard,
        LocalClipboardTraits provides ClipboardTraits()
    ) {
        PantrixTheme(darkTheme = false, motion = PantrixMotion(reduceMotion = true), locale = language.locale) {
            ComponentExamples(DemoComponent.JsonView, Modifier.verticalScroll(rememberScrollState()))
        }
    }
}

/** A clipboard that keeps the plain text of what is put on it, or refuses every write. It is not the machine's. */
private class RecordingClipboard(private val refuses: Boolean = false) : Clipboard {
    val texts = mutableListOf<String>()

    override suspend fun getClipEntry(): ClipEntry? = null

    @OptIn(ExperimentalComposeUiApi::class)
    override suspend fun setClipEntry(clipEntry: ClipEntry?) {
        check(!refuses) { "NotAllowedError: Write permission denied." }
        texts += clipEntry?.clipData?.getItemAt(0)?.text.toString()
    }
}

/** The lines of the long document: sixty readings of six lines each, and the two brackets of their array. */
private const val LINES = 60 * 6 + 2

/** How many characters of its key a tag keeps: the library cuts a longer key there. */
private const val TAG_KEY_LENGTH = 32

/** The lines of the webhook document, open, by what their tags end with and in their order: eleven of them. */
private val WEBHOOK_LINES = listOf(
    "Row_root",
    "Row_/event",
    "Row_/order",
    "Row_/request",
    "Row_/request/method",
    "Row_/request/url",
    "Row_/request/attempts",
    "End_/request",
    "Row_/signature",
    "Row_/handled",
    "End_root"
)

/** The button that copies the document of the copying example's first view. */
private const val COPY = "JsonView_copyable.Button_copy"

/** How long the button that copies shows that it did. */
private const val TICK_MILLIS = 2000L

/** Long enough for a press to be taken and what it changed to be drawn. */
private const val A_MOMENT = 100L

/** How far past the end of a line's words the mouse is let go: still on the line. */
private const val PAST = 24f

/** A number of two digits is twice as wide as one of one in the code type; a pixel's rounding is far from this. */
private const val WIDER_BY_A_DIGIT = 1.5f

/** The settings document as an open view writes it: a value to a line, and two spaces a level. */
private val SETTINGS_WRITTEN =
    """
    {
      "theme": "dark",
      "fontScale": 1.15,
      "notifications": {
        "email": true,
        "push": false,
        "quietHours": {
          "from": "22:00",
          "to": "07:00"
        }
      },
      "shortcuts": [
        {
          "keys": "Ctrl+K",
          "action": "search"
        },
        {
          "keys": "Ctrl+S",
          "action": "save"
        }
      ]
    }
    """.trimIndent()
