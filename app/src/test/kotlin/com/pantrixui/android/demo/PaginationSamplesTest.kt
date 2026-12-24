package com.pantrixui.android.demo

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import com.pantrixui.android.demo.catalog.DemoLanguage
import com.pantrixui.android.demo.catalog.LocalDemoLanguage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.ComponentExamples
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixPalette
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.leaveTouchModeAsAKeyDoes
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * The page "Pagination". A row is read by its parts, which are tagged inside it: a page's number is
 * `Pagination_<tagKey>.Page_<number>`, the two arrows `Step_previous` and `Step_next`, the two buttons of the ends
 * `Step_first` and `Step_last`, and the words of a row without numbers `Text_position`. Which layout a row is in is
 * told by which of them are there, and the page on screen by the one number that says it is selected.
 *
 * The page is drawn as Android draws it: an item is 40dp, and the room kept around it is the touch target of 48dp.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PaginationSamplesTest {
    /**
     * Ten pages with the first on screen: the first five and the last, the others folded into one gap. A number says
     * the page it opens, the one on screen says that it is the current page and is no button, and the row is a group
     * with the theme's name for it. Nothing has been asked for yet.
     */
    @Test
    fun the_plain_row_shows_ten_pages_folded_around_the_first_and_says_what_each_part_is() = runComposeUiTest {
        setContent { Page() }
        assertEquals(listOf(1, 2, 3, 4, 5, 10), pagesOf("plain"))
        assertEquals(1, onScreenIn("plain"))
        onNodeWithTag("Pagination_plain").assertContentDescriptionEquals("Sayfalama")
        part("plain", "Step_previous").assertContentDescriptionEquals("Önceki sayfa")
        part("plain", "Step_next").assertContentDescriptionEquals("Sonraki sayfa")
        part("plain", "Page_4").assertContentDescriptionEquals("Sayfa 4")
        assertEquals(Role.Button, part("plain", "Page_4").config().getOrNull(SemanticsProperties.Role))
        val current = part("plain", "Page_1").assertContentDescriptionEquals("Sayfa 1").config()
        assertEquals("Geçerli sayfa", current.getOrNull(SemanticsProperties.StateDescription))
        assertEquals(null, current.getOrNull(SemanticsProperties.Role), "the role of the page on screen")
        assertEquals("Son olay: henüz yok", result(of = "PaginationPlain"))
    }

    /** A number, next and previous each ask for a page; the card's line says which, and the row shows it. */
    @Test
    fun a_number_and_both_arrows_ask_for_a_page_and_the_card_says_which() = runComposeUiTest {
        setContent { Page() }
        part("plain", "Page_4").performScrollTo().performClick()
        waitForIdle()
        assertEquals("Son olay: 4. sayfa istendi", result(of = "PaginationPlain"))
        assertEquals(4, onScreenIn("plain"))

        part("plain", "Step_next").performClick()
        waitForIdle()
        assertEquals("Son olay: 5. sayfa istendi", result(of = "PaginationPlain"))
        assertEquals(5, onScreenIn("plain"))
        // In the middle the pages on both sides are folded away: the first, the last, and one on each side.
        assertEquals(listOf(1, 4, 5, 6, 10), pagesOf("plain"))

        part("plain", "Step_previous").performClick()
        waitForIdle()
        assertEquals("Son olay: 4. sayfa istendi", result(of = "PaginationPlain"))
        assertEquals(4, onScreenIn("plain"))
    }

    /** The page on screen is no button: a press on it reports nothing, at the start and after another was opened. */
    @Test
    fun a_press_on_the_page_on_screen_asks_for_nothing() = runComposeUiTest {
        setContent { Page() }
        part("plain", "Page_1").performScrollTo().performClick()
        waitForIdle()
        assertEquals("Son olay: henüz yok", result(of = "PaginationPlain"))

        part("plain", "Page_3").performClick()
        part("plain", "Step_next").performClick()
        waitForIdle()
        assertEquals("Son olay: 4. sayfa istendi", result(of = "PaginationPlain"))
        part("plain", "Page_4").performClick()
        waitForIdle()
        assertEquals("Son olay: 4. sayfa istendi", result(of = "PaginationPlain"))
        assertEquals(4, onScreenIn("plain"))
    }

    /**
     * Whichever page is on screen the row has nine items: the two arrows, and seven pages and gaps between them. At
     * an end one gap stands for the far pages; in the middle there is one on each side.
     */
    @Test
    fun the_plain_row_has_as_many_items_whichever_page_is_on_screen() = runComposeUiTest {
        setContent { Page() }
        part("plain", "Page_1").performScrollTo()
        assertEquals(ITEMS to 1, itemsAndGapsOf("plain"), "with the first page on screen")
        part("plain", "Page_5").performClick()
        waitForIdle()
        assertEquals(ITEMS to 2, itemsAndGapsOf("plain"), "with the fifth page on screen")
        part("plain", "Page_10").performClick()
        waitForIdle()
        assertEquals(ITEMS to 1, itemsAndGapsOf("plain"), "with the last page on screen")
        assertEquals(listOf(1, 6, 7, 8, 9, 10), pagesOf("plain"))
    }

    /** Previous cannot be pressed on the first page, nor next on the last: a press there asks for nothing. */
    @Test
    fun at_an_end_of_the_row_the_arrow_that_leads_out_of_it_cannot_be_pressed() = runComposeUiTest {
        setContent { Page() }
        part("plain", "Step_previous").performScrollTo().assertIsNotEnabled()
        part("plain", "Step_next").assertIsEnabled()
        part("plain", "Step_previous").performClick()
        waitForIdle()
        assertEquals("Son olay: henüz yok", result(of = "PaginationPlain"))

        part("plain", "Page_10").performClick()
        waitForIdle()
        part("plain", "Step_next").assertIsNotEnabled()
        part("plain", "Step_previous").assertIsEnabled()
        part("plain", "Step_next").performClick()
        waitForIdle()
        assertEquals("Son olay: 10. sayfa istendi", result(of = "PaginationPlain"))
    }

    /**
     * The keyboard alone: Tab goes from a number to the one after it, and Enter and Space ask for the page that has
     * the focus. Next keeps the focus while it can be pressed; at the last page it cannot, and the page on screen
     * takes the focus it had.
     */
    @Test
    fun the_keyboard_walks_the_row_and_the_page_on_screen_takes_the_focus_of_an_arrow_at_the_end() = runComposeUiTest {
        setContent { Page() }
        leaveTouchModeAsAKeyDoes()
        part("plain", "Page_2").performScrollTo().requestFocus()
        focused().performKeyInput { pressKey(Key.Tab) }
        part("plain", "Page_3").assertIsFocused()
        focused().performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        assertEquals("Son olay: 3. sayfa istendi", result(of = "PaginationPlain"))
        focused().performKeyInput { pressKey(Key.Tab) }
        focused().performKeyInput { pressKey(Key.Spacebar) }
        waitForIdle()
        assertEquals("Son olay: 4. sayfa istendi", result(of = "PaginationPlain"))

        part("plain", "Page_10").performClick()
        part("plain", "Step_previous").performClick()
        waitForIdle()
        assertEquals(9, onScreenIn("plain"))
        part("plain", "Step_next").requestFocus()
        focused().performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        assertEquals(10, onScreenIn("plain"))
        part("plain", "Step_next").assertIsNotEnabled()
        part("plain", "Page_10").assertIsFocused()
    }

    /**
     * Forty-eight orders, five to a page. The list shows the orders of the page on screen and the text under it says
     * which they are; a page that is asked for brings its own.
     */
    @Test
    fun the_list_shows_the_orders_of_the_page_that_is_asked_for() = runComposeUiTest {
        setContent { Page() }
        assertEquals(listOf(1, 2, 3, 4, 5, 10), pagesOf("orders"))
        assertEquals((1..5).toList(), ordersShown())
        onNodeWithTag("Text_order_1").assertTextEquals("Sipariş #4801")
        onNodeWithTag("Text_orders_shown").assertTextEquals("48 siparişten 1–5 arası")

        part("orders", "Page_3").performScrollTo().performClick()
        waitForIdle()
        assertEquals((11..15).toList(), ordersShown())
        onNodeWithTag("Text_order_11").assertTextEquals("Sipariş #4811")
        onNodeWithTag("Text_orders_shown").assertTextEquals("48 siparişten 11–15 arası")

        part("orders", "Step_next").performScrollTo().performClick()
        waitForIdle()
        assertEquals((16..20).toList(), ordersShown())
        onNodeWithTag("Text_orders_shown").assertTextEquals("48 siparişten 16–20 arası")
    }

    /** The last of the ten pages holds the three orders that are left, and next cannot be pressed there. */
    @Test
    fun the_last_page_of_the_list_holds_the_three_orders_that_are_left() = runComposeUiTest {
        setContent { Page() }
        part("orders", "Page_10").performScrollTo().performClick()
        waitForIdle()
        assertEquals(listOf(46, 47, 48), ordersShown())
        onNodeWithTag("Text_orders_shown").assertTextEquals("48 siparişten 46–48 arası")
        part("orders", "Step_next").performScrollTo().assertIsNotEnabled()
    }

    /**
     * Twenty pages with the tenth on screen, four times: one page on each side and at each end where nothing is
     * given, two on each side, two at each end, and none of either, which leaves the page on screen alone.
     */
    @Test
    fun each_of_the_four_rows_shows_as_many_pages_beside_the_one_on_screen_and_at_its_ends_as_it_is_asked() =
        runComposeUiTest {
            setContent { Page() }
            assertEquals(listOf(1, 9, 10, 11, 20), pagesOf("around_usual"))
            assertEquals(listOf(1, 8, 9, 10, 11, 12, 20), pagesOf("around_siblings"))
            assertEquals(listOf(1, 2, 9, 10, 11, 19, 20), pagesOf("around_boundaries"))
            assertEquals(listOf(10), pagesOf("around_none"))
            ROWS_AROUND.forEach { row -> assertEquals(10, onScreenIn(row), "the page on screen in $row") }
        }

    /**
     * The four rows show one page: a press in one of them moves them all. At an end each has as many items as it had
     * in the middle: the gap of that end is gone and pages stand in its place, in the last row the second page.
     */
    @Test
    fun the_four_rows_go_together_and_each_has_as_many_items_at_an_end_as_in_the_middle() = runComposeUiTest {
        setContent { Page() }
        val inTheMiddle = ROWS_AROUND.associateWith { row -> itemsAndGapsOf(row).first }
        assertEquals(listOf(9, 11, 11, 5), inTheMiddle.values.toList())

        shown("Pagination_around_usual.Page_1").performClick()
        waitForIdle()
        ROWS_AROUND.forEach { row -> assertEquals(1, onScreenIn(row), "the page on screen in $row") }
        assertEquals(listOf(1, 2, 3, 4, 5, 20), pagesOf("around_usual"))
        assertEquals(listOf(1, 2, 3, 4, 5, 6, 7, 20), pagesOf("around_siblings"))
        assertEquals(listOf(1, 2, 3, 4, 5, 6, 19, 20), pagesOf("around_boundaries"))
        assertEquals(listOf(1, 2), pagesOf("around_none"))
        assertEquals(inTheMiddle, ROWS_AROUND.associateWith { row -> itemsAndGapsOf(row).first })

        // In the row of no pages around, the others are reached by the arrows alone.
        shown("Pagination_around_none.Step_next").performClick()
        shown("Pagination_around_none.Step_next").performClick()
        waitForIdle()
        assertEquals(listOf(3), pagesOf("around_none"))
        assertEquals(3, onScreenIn("around_usual"))
    }

    /**
     * The same row three times. As wide as the example it has its numbers as they are asked for. In the first frame,
     * too narrow for those seven items, it gives up the pages beside the page on screen and has five. In the second,
     * too narrow for these as well, it is previous, where it is among its pages in words, and next. Neither is wider
     * than its frame.
     */
    @Test
    fun in_the_frames_the_row_shows_fewer_pages_and_then_the_page_s_place_in_words() = runComposeUiTest {
        setContent { Page() }
        assertEquals(listOf(1, 2, 3, 4, 5, 10), pagesOf("roomy"))
        assertEquals(3, onScreenIn("roomy"))
        part("roomy", "Text_position").assertDoesNotExist()

        part("fewer", "Page_3").performScrollTo()
        assertEquals(listOf(1, 2, 3, 10), pagesOf("fewer"))
        assertEquals(FOLDED_ITEMS to 1, itemsAndGapsOf("fewer"))
        assertEquals(3, onScreenIn("fewer"))
        part("fewer", "Text_position").assertDoesNotExist()
        val fewer = widthOf("Pagination_fewer")
        assertTrue(fewer < WIDER_FRAME, "the row of fewer numbers is $fewer wide, in a frame of $WIDER_FRAME")
        // The row as it is asked for is wider than the frame.
        assertTrue(widthOf("Pagination_roomy") > WIDER_FRAME, "the row of numbers is ${widthOf("Pagination_roomy")} wide")

        assertEquals(emptyList(), pagesOf("narrow"))
        part("narrow", "Text_position").performScrollTo().assertTextEquals("Sayfa 3 / 10")
        part("narrow", "Step_previous").assertContentDescriptionEquals("Önceki sayfa").assertIsEnabled()
        part("narrow", "Step_next").assertContentDescriptionEquals("Sonraki sayfa").assertIsEnabled()
        val short = widthOf("Pagination_narrow")
        assertTrue(short < FRAME, "the short row is $short wide, in a frame of $FRAME")
        assertTrue(widthOf("Pagination_roomy") > FRAME, "the row of numbers is ${widthOf("Pagination_roomy")} wide")
    }

    /**
     * The three rows show one page: next in the narrow frame fills the next number of the rows above, and a number
     * pressed there changes the frame's words. A row is folded alike on every page: the one in the wider frame has
     * five items wherever it is.
     */
    @Test
    fun the_short_row_and_the_rows_of_numbers_show_one_page_whichever_is_pressed() = runComposeUiTest {
        setContent { Page() }
        // The frames scroll sideways: their card is brought into the window, as a scroll to a row in them does not.
        onNodeWithTag("Card_paginationnarrow").performScrollTo()
        part("narrow", "Step_next").performClick()
        waitForIdle()
        part("narrow", "Text_position").assertTextEquals("Sayfa 4 / 10")
        assertEquals(4, onScreenIn("roomy"))
        assertEquals(4, onScreenIn("fewer"))
        assertEquals(listOf(1, 4, 10), pagesOf("fewer"))
        assertEquals(FOLDED_ITEMS to 2, itemsAndGapsOf("fewer"))

        part("roomy", "Page_10").performScrollTo().performClick()
        waitForIdle()
        part("narrow", "Text_position").assertTextEquals("Sayfa 10 / 10")
        part("narrow", "Step_next").assertIsNotEnabled()
        part("narrow", "Step_previous").performClick()
        waitForIdle()
        assertEquals(9, onScreenIn("roomy"))
    }

    /**
     * The row asked to be short is short where its five numbers would fit. Next steps to the last page and can then
     * no longer be pressed: by the keyboard, the focus it had goes to previous, the other button.
     */
    @Test
    fun the_row_asked_to_be_short_is_short_where_its_numbers_would_fit() = runComposeUiTest {
        setContent { Page() }
        assertEquals(emptyList(), pagesOf("compact"))
        part("compact", "Text_position").performScrollTo().assertTextEquals("Sayfa 1 / 5")
        part("compact", "Step_previous").assertIsNotEnabled()
        // Its card is as wide as the plain row's, which has room for the numbers of ten pages: five would fit here.
        assertEquals(widthOf("Card_paginationplain"), widthOf("Card_paginationcompact"))
        assertEquals(listOf(1, 2, 3, 4, 5, 10), pagesOf("plain"))

        leaveTouchModeAsAKeyDoes()
        part("compact", "Step_next").requestFocus()
        repeat(LAST - 1) {
            focused().performKeyInput { pressKey(Key.Enter) }
            waitForIdle()
        }
        part("compact", "Text_position").assertTextEquals("Sayfa 5 / 5")
        part("compact", "Step_next").assertIsNotEnabled()
        part("compact", "Step_previous").assertIsEnabled().assertIsFocused()
    }

    /**
     * While the switch says the list is loading no part of the row can be pressed, and a press asks for nothing; the
     * page on screen is still the one that says so. With the switch off the same press asks for its page.
     */
    @Test
    fun while_the_list_loads_no_part_of_the_row_can_be_pressed() = runComposeUiTest {
        setContent { Page() }
        part("while_loading", "Page_5").performScrollTo()
        listOf("Step_previous", "Page_1", "Page_3", "Page_4", "Page_5", "Page_10", "Step_next").forEach { name ->
            part("while_loading", name).assertIsNotEnabled()
        }
        assertEquals(4, onScreenIn("while_loading"))
        part("while_loading", "Page_5").performClick()
        part("while_loading", "Step_next").performClick()
        waitForIdle()
        assertEquals("Son olay: henüz yok", result(of = "PaginationDisabled"))
        assertEquals(4, onScreenIn("while_loading"))

        onNodeWithTag("SwitchButton_list_loading").performScrollTo().performClick()
        waitForIdle()
        part("while_loading", "Page_5").assertIsEnabled().performClick()
        waitForIdle()
        assertEquals("Son olay: 5. sayfa istendi", result(of = "PaginationDisabled"))
        assertEquals(5, onScreenIn("while_loading"))

        onNodeWithTag("SwitchButton_list_loading").performClick()
        waitForIdle()
        part("while_loading", "Step_next").assertIsNotEnabled()
    }

    /**
     * The row with colours of its own fills the page on screen with the app's purple, and no other page. On the fill
     * no colour is given: the page on screen has a fill there that the others have not, and it is not the purple.
     */
    @Test
    fun the_page_on_screen_is_filled_with_the_colour_that_is_given_and_on_a_fill_with_one_of_its_own() =
        runComposeUiTest {
            setContent { Page() }
            part("own", "Page_2").performScrollTo()
            val purple = PantrixPalette.Violet.shade600
            assertEquals(purple, fillOf("own", page = 2), "the fill of the page on screen")
            assertNotEquals(purple, fillOf("own", page = 1), "the fill of a page that is not on screen")

            part("filled", "Page_2").performScrollTo()
            val around = fillOf("filled", page = 1)
            assertEquals(around, fillOf("filled", page = 3), "what the two pages that are not on screen stand on")
            assertNotEquals(around, fillOf("filled", page = 2), "the fill of the page on screen")
            assertNotEquals(purple, fillOf("filled", page = 2))

            // The two rows show one page.
            part("filled", "Page_3").performClick()
            waitForIdle()
            assertEquals(3, onScreenIn("own"))
            assertEquals(purple, fillOf("own", page = 3))
            assertEquals(around, fillOf("filled", page = 2), "the page that was on screen has no fill any more")
        }

    /**
     * The three rows are as large as their styles say: an item of 24dp, of the preset's 40dp, and of 48dp. The small
     * items are no closer than the room kept around each, Android's touch target of 48dp, though no gap is asked for
     * between them; the usual ones keep the gap of 4dp between their rooms, and the large ones are 8dp apart.
     */
    @Test
    fun the_three_rows_are_as_large_as_their_styles_say() = runComposeUiTest {
        setContent { Page() }
        part("small", "Page_1").performScrollTo().assertWidthIsEqualTo(24.dp)
        part("small", "Step_next").assertWidthIsEqualTo(24.dp)
        part("usual", "Page_1").assertWidthIsEqualTo(40.dp)
        part("large", "Page_1").assertWidthIsEqualTo(48.dp)
        part("large", "Step_previous").assertWidthIsEqualTo(48.dp)

        assertEquals(TOUCH, stepOf("small"), "from one small item to the next")
        assertEquals(TOUCH + 4.dp, stepOf("usual"), "from one item to the next with nothing given")
        assertEquals(48.dp + 8.dp, stepOf("large"), "from one large item to the next")
        // A row is as tall as the room kept around an item at the least, and as its items where they are larger.
        assertEquals(TOUCH, heightOf("Pagination_small"))
        assertEquals(TOUCH, heightOf("Pagination_usual"))
        assertEquals(TOUCH, heightOf("Pagination_large"))
    }

    /** In English the rows speak the theme's English and the card's line the page's. */
    @Test
    fun in_english_the_rows_and_the_card_speak_english() = runComposeUiTest {
        setContent { Page(language = DemoLanguage.English) }
        onNodeWithTag("Pagination_plain").assertContentDescriptionEquals("Pagination")
        part("plain", "Step_next").assertContentDescriptionEquals("Next page")
        part("plain", "Page_4").assertContentDescriptionEquals("Page 4").performScrollTo().performClick()
        waitForIdle()
        assertEquals("Last event: Page 4 was asked for", result(of = "PaginationPlain"))
        val current = part("plain", "Page_4").config()
        assertEquals("Current page", current.getOrNull(SemanticsProperties.StateDescription))

        part("narrow", "Text_position").assertTextEquals("Page 3 of 10")
        onNodeWithTag("Text_order_1").assertTextEquals("Order #4801")
        onNodeWithTag("Text_orders_shown").assertTextEquals("1–5 of 48 orders")

        part("ends", "Step_first").assertContentDescriptionEquals("First page")
        part("ends", "Step_last").assertContentDescriptionEquals("Last page")
        onNodeWithTag("Select_foot_page_size").assertContentDescriptionEquals("Per page")
        onNodeWithTag("TextField_foot_page_jump").assertContentDescriptionEquals("Go to page")
        chooseSize(10)
        assertEquals("Last event: 10 orders to a page: page 1 was opened", result(of = "PaginationFoot"))
        onNodeWithTag("Text_foot_shown").assertTextEquals("1–10 of 48 orders")
    }

    /**
     * A window too narrow for the seven items of ten pages: the plain row gives up the pages beside the page on
     * screen, as the page says of a phone. The four rows of the frame that scrolls sideways keep their numbers, since
     * their room has no end there.
     */
    @Test
    fun in_a_window_too_narrow_for_its_numbers_the_plain_row_shows_fewer_and_the_rows_in_the_frame_keep_theirs() =
        runSizedComposeUiTest(width = NARROW_WINDOW, height = WINDOW_HEIGHT) {
            setContent { Page() }
            assertEquals(listOf(1, 2, 3, 10), pagesOf("plain"))
            part("plain", "Text_position").assertDoesNotExist()
            assertEquals(listOf(1, 2, 3, 10), pagesOf("roomy"))

            assertEquals(listOf(1, 9, 10, 11, 20), pagesOf("around_usual"))
            assertEquals(listOf(1, 8, 9, 10, 11, 12, 20), pagesOf("around_siblings"))
            part("around_usual", "Text_position").assertDoesNotExist()
            // The frame draws its bar once what it holds is wider than it is.
            onNodeWithTag("ScrollBar_around").assertExists()
        }

    /** A window too narrow for any row of numbers: the plain row is the short one, as is the one of four buttons. */
    @Test
    fun in_a_window_too_narrow_for_any_numbers_the_plain_row_is_short() =
        runSizedComposeUiTest(width = NARROWEST_WINDOW, height = WINDOW_HEIGHT) {
            setContent { Page() }
            assertEquals(emptyList(), pagesOf("plain"))
            part("plain", "Text_position").assertTextEquals("Sayfa 1 / 10")
            part("roomy", "Text_position").assertTextEquals("Sayfa 3 / 10")
            part("ends", "Text_position").assertTextEquals("Sayfa 12 / 40")
            part("ends", "Step_first").assertIsEnabled()
            part("ends", "Step_last").assertIsEnabled()
            assertEquals(listOf(1, 9, 10, 11, 20), pagesOf("around_usual"))
        }

    /**
     * The row with two buttons more: one goes to the first page and one to the last, each named for a screen reader,
     * outside previous and next. At an end neither of that end's two buttons can be pressed.
     */
    @Test
    fun the_buttons_at_the_ends_go_to_the_first_page_and_to_the_last() = runComposeUiTest {
        setContent { Page() }
        assertEquals(listOf(1, 11, 12, 13, 40), pagesOf("ends"))
        part("ends", "Step_first").performScrollTo().assertContentDescriptionEquals("İlk sayfa").assertIsEnabled()
        part("ends", "Step_last").assertContentDescriptionEquals("Son sayfa").assertIsEnabled()
        val names = partsOf("ends").map { it.config.getOrNull(SemanticsProperties.TestTag)?.substringAfterLast('.') }
        assertEquals(listOf("Step_first", "Step_previous"), names.take(2))
        assertEquals(listOf("Step_next", "Step_last"), names.takeLast(2))

        part("ends", "Step_last").performClick()
        waitForIdle()
        assertEquals("Son olay: 40. sayfa istendi", result(of = "PaginationFirstLast"))
        assertEquals(40, onScreenIn("ends"))
        part("ends", "Step_next").assertIsNotEnabled()
        part("ends", "Step_last").assertIsNotEnabled()

        part("ends", "Step_first").performClick()
        waitForIdle()
        assertEquals("Son olay: 1. sayfa istendi", result(of = "PaginationFirstLast"))
        assertEquals(1, onScreenIn("ends"))
        part("ends", "Step_first").assertIsNotEnabled()
        part("ends", "Step_previous").assertIsNotEnabled()
        part("ends", "Step_last").assertIsEnabled()
    }

    /**
     * A table's foot: the choice of a page's size, the row and the field stand on one line where there is room, in
     * that order and by their middles, and the two beside the row are each one control named by its words.
     */
    @Test
    fun the_foot_of_the_table_has_the_size_the_row_and_the_field_side_by_side() = runComposeUiTest {
        setContent { Page() }
        onNodeWithTag("PageSize_foot").performScrollTo()
        val size = onNodeWithTag("PageSize_foot").getUnclippedBoundsInRoot()
        val row = onNodeWithTag("Pagination_foot").getUnclippedBoundsInRoot()
        val jump = onNodeWithTag("PageJump_foot").getUnclippedBoundsInRoot()
        assertTrue(size.right < row.left && row.right < jump.left, "from the start: $size, $row, $jump")
        val middles = listOf(size, row, jump).map { (it.top + it.bottom) / 2 }
        assertTrue(middles.all { abs((it - middles.first()).value) <= 1f }, "the middles of the three: $middles")

        onNodeWithTag("Select_foot_page_size").assertContentDescriptionEquals("Sayfa başına")
        onNodeWithTag("TextField_foot_page_jump").assertContentDescriptionEquals("Sayfaya git")
        assertEquals(listOf(1, 2, 3, 4, 5, 10), pagesOf("foot"))
        assertEquals((1..5).toList(), ordersShown(key = "row"))
        onNodeWithTag("Text_foot_shown").assertTextEquals("48 siparişten 1–5 arası")
    }

    /**
     * Another size of page keeps the first order that was shown on screen: from the fourth page of five orders, ten
     * to a page open the second page, and three to a page the fourth of sixteen. The row has the pages of the new
     * count, and the card says what was opened.
     */
    @Test
    fun another_size_of_page_opens_the_page_that_holds_the_first_order_shown() = runComposeUiTest {
        setContent { Page() }
        part("foot", "Page_4").performScrollTo().performClick()
        waitForIdle()
        onNodeWithTag("Text_foot_shown").assertTextEquals("48 siparişten 16–20 arası")

        chooseSize(10)
        assertEquals("Son olay: Sayfada 10 sipariş: 2. sayfa açıldı", result(of = "PaginationFoot"))
        onNodeWithTag("Text_foot_shown").assertTextEquals("48 siparişten 11–20 arası")
        assertEquals((11..20).toList(), ordersShown(key = "row"))
        assertEquals(listOf(1, 2, 3, 4, 5), pagesOf("foot"))
        assertEquals(2, onScreenIn("foot"))

        chooseSize(3)
        assertEquals("Son olay: Sayfada 3 sipariş: 4. sayfa açıldı", result(of = "PaginationFoot"))
        onNodeWithTag("Text_foot_shown").assertTextEquals("48 siparişten 10–12 arası")
        assertEquals(listOf(1, 2, 3, 4, 5, 16), pagesOf("foot"))
        assertEquals(4, onScreenIn("foot"))
    }

    /**
     * A number typed in the field and Enter: that page is opened, the field is empty again and has the focus still.
     * A number past the last page is the last page, and what is no digit is not taken.
     */
    @Test
    fun a_number_typed_in_the_field_opens_its_page_and_leaves_the_field_ready_for_the_next() = runComposeUiTest {
        setContent { Page() }
        val field = onNodeWithTag("TextField_foot_page_jump")
        field.performScrollTo().performTextInput("7")
        field.performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        assertEquals("Son olay: 7. sayfa istendi", result(of = "PaginationFoot"))
        assertEquals(7, onScreenIn("foot"))
        onNodeWithTag("Text_foot_shown").assertTextEquals("48 siparişten 31–35 arası")
        field.assertIsFocused()
        assertEquals("", field.config()[SemanticsProperties.EditableText].text)

        field.performTextInput("9x9")
        assertEquals("99", field.config()[SemanticsProperties.EditableText].text)
        field.performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        assertEquals("Son olay: 10. sayfa istendi", result(of = "PaginationFoot"))
        assertEquals(10, onScreenIn("foot"))
        assertEquals(listOf(46, 47, 48), ordersShown(key = "row"))
    }

    /**
     * In the Arabic section both rows start at the right and speak Arabic, in Arabic digits: previous is at the
     * right of next and the numbers grow towards the left. What the card writes is the app's language and digits.
     */
    @Test
    fun in_the_arabic_section_the_rows_start_at_the_right_and_write_arabic_digits() = runComposeUiTest {
        setContent { Page() }
        val arabic = PantrixStrings.Arabic
        part("arabic", "Page_4").performScrollTo().assertContentDescriptionEquals(arabic.page(4))
        assertTrue(arabic.digits[4] in arabic.page(4) && '4' !in arabic.page(4), "a page's name: ${arabic.page(4)}")
        onNodeWithTag("Pagination_arabic").assertContentDescriptionEquals(arabic.pagination)
        part("arabic", "Step_previous").assertContentDescriptionEquals(arabic.previousPage)
        part("arabic_short", "Text_position").assertTextEquals(arabic.pageOf(3, 10))

        // From the left: the last page first, and next before previous.
        assertEquals(listOf(10, 5, 4, 3, 2, 1), pagesOf("arabic"))
        val names = partsOf("arabic").map { it.config.getOrNull(SemanticsProperties.TestTag)?.substringAfterLast('.') }
        assertEquals("Step_next" to "Step_previous", names.first() to names.last())

        part("arabic", "Page_4").performClick()
        waitForIdle()
        assertEquals("Son olay: 4. sayfa istendi", result(of = "PaginationArabic"))
        assertEquals(4, onScreenIn("arabic"))
        part("arabic_short", "Text_position").assertTextEquals(arabic.pageOf(4, 10))
    }

    /** The part [name] of the row [row]: `Page_4`, `Step_previous`, `Step_next` or `Text_position`. */
    private fun ComposeUiTest.part(
        row: String,
        name: String
    ): SemanticsNodeInteraction = onNodeWithTag("Pagination_$row.$name")

    /** What has the keyboard's focus. */
    private fun ComposeUiTest.focused(): SemanticsNodeInteraction = onNode(isFocused())

    /** What the node says of itself. */
    private fun SemanticsNodeInteraction.config() = fetchSemanticsNode().config

    /** The parts of the row [row], from its start to its end: a gap is the one part that has no tag. */
    private fun ComposeUiTest.partsOf(row: String): List<SemanticsNode> =
        onNodeWithTag("Pagination_$row").fetchSemanticsNode().children.sortedBy { it.boundsInRoot.left }

    /** The numbers the row [row] shows, from its start to its end; none where the row has no numbers. */
    private fun ComposeUiTest.pagesOf(row: String): List<Int> = partsOf(row)
        .mapNotNull { it.config.getOrNull(SemanticsProperties.TestTag) }
        .filter { ".Page_" in it }
        .map { it.substringAfterLast('_').toInt() }

    /** How many items the row [row] has, its two arrows among them, and how many of them are gaps. */
    private fun ComposeUiTest.itemsAndGapsOf(row: String): Pair<Int, Int> {
        val parts = partsOf(row)
        return parts.size to parts.count { SemanticsProperties.TestTag !in it.config }
    }

    /** The page the row of numbers [row] says is on screen: the one number of it that is selected. */
    private fun ComposeUiTest.onScreenIn(row: String): Int = partsOf(row)
        .single { it.config.getOrNull(SemanticsProperties.Selected) == true }
        .config[SemanticsProperties.TestTag]
        .substringAfterLast('_')
        .toInt()

    /**
     * The orders a list shows, by their place among the forty-eight: the list of the example of orders, or with
     * [key] `row` the one above the table's foot.
     */
    private fun ComposeUiTest.ordersShown(key: String = "order"): List<Int> = (1..ORDERS).filter { order ->
        onAllNodes(hasTestTag("Text_${key}_$order")).fetchSemanticsNodes().isNotEmpty()
    }

    /** Chooses [size] orders to a page in the table's foot: opens the choice of sizes and presses that one. */
    private fun ComposeUiTest.chooseSize(size: Int) {
        onNodeWithTag("Select_foot_page_size").performScrollTo().performClick()
        waitForIdle()
        onNodeWithTag("Select_foot_page_size.SelectOption_$size").performClick()
        waitForIdle()
    }

    /**
     * What the number [page] of the row [row] is filled with: read at the middle of its top edge, inside its corners
     * and above its digits. Of a page that has no fill it is what the row stands on.
     */
    private fun ComposeUiTest.fillOf(
        row: String,
        page: Int
    ): Color {
        val pixels = part(row, "Page_$page").captureToImage().toPixelMap()
        return pixels[pixels.width / 2, EDGE]
    }

    /** How far the start of the second number of the row [row] is from the start of its first. */
    private fun ComposeUiTest.stepOf(row: String): Dp =
        part(row, "Page_2").getUnclippedBoundsInRoot().left - part(row, "Page_1").getUnclippedBoundsInRoot().left

    private fun ComposeUiTest.widthOf(tag: String): Dp = onNodeWithTag(tag).getUnclippedBoundsInRoot().width

    private fun ComposeUiTest.heightOf(tag: String): Dp =
        onNodeWithTag(tag).getUnclippedBoundsInRoot().run { bottom - top }

    /**
     * The node tagged [tag], with the page scrolled until it is in view. `performScrollTo` asks the nearest scroller
     * alone: for a row in the frame that scrolls sideways that is the frame, and the page would stay where it is.
     */
    private fun ComposeUiTest.shown(tag: String): SemanticsNodeInteraction {
        val node = onNodeWithTag(tag).fetchSemanticsNode()
        val page = generateSequence(node.parent) { it.parent }
            .first { SemanticsProperties.VerticalScrollAxisRange in it.config }
        val viewport = page.boundsInRoot
        val top = node.positionInRoot.y
        val bottom = top + node.size.height
        val down = if (top < viewport.top) top - viewport.top else (bottom - viewport.bottom).coerceAtLeast(0f)
        if (down != 0f) runOnIdle { page.config[SemanticsActions.ScrollBy].action?.invoke(0f, down) }
        return onNodeWithTag(tag)
    }

    /**
     * What the "Son olay" line of the example [of] says. The line is its card's, tagged with `log_` and the name of
     * the example's composable: a tag keeps the first [TAG_KEY_LENGTH] characters of its key, in lower case.
     */
    private fun ComposeUiTest.result(of: String): String {
        val line = "Text_" + "log_${of.lowercase()}".take(TAG_KEY_LENGTH)
        val said = onNodeWithTag(line).fetchSemanticsNode().config[SemanticsProperties.Text]
        return said.joinToString(separator = "") { it.text }
    }

    private companion object {
        /** The rows of the example of pages around the one on screen, in their order. */
        val ROWS_AROUND = listOf("around_usual", "around_siblings", "around_boundaries", "around_none")

        /** The items of a row of ten pages with nothing given: two arrows, and seven pages and gaps. */
        const val ITEMS = 9

        /** The orders of the list. */
        const val ORDERS = 48

        /** The last page of the row that is asked to be short. */
        const val LAST = 5

        /** The items of a row that has given up the pages beside the page on screen: two arrows, and five. */
        const val FOLDED_ITEMS = 7

        /** The frame of the narrow row, and the wider one of the row that shows fewer numbers. */
        val FRAME = 320.dp
        val WIDER_FRAME = 440.dp

        /** The room Android keeps around what is pressed. */
        val TOUCH = 48.dp

        /** How far under an item's top edge its fill is read. */
        const val EDGE = 2

        /** How many characters of its key a tag keeps: the library cuts a longer key there. */
        const val TAG_KEY_LENGTH = 32

        /**
         * A window narrower than the seven items of ten pages are and wide enough for five, and one too narrow for
         * those as well: a phone held upright.
         */
        const val NARROW_WINDOW = 420
        const val NARROWEST_WINDOW = 360
        const val WINDOW_HEIGHT = 900
    }
}

/** The page as the app shows it: light, in Turkish unless another [language] is asked for, and with motion off. */
@Composable
private fun Page(language: DemoLanguage = DemoLanguage.Turkish) {
    CompositionLocalProvider(LocalDemoLanguage provides language) {
        PantrixTheme(darkTheme = false, motion = PantrixMotion(reduceMotion = true), locale = language.locale) {
            ComponentExamples(DemoComponent.Pagination, Modifier.verticalScroll(rememberScrollState()))
        }
    }
}
