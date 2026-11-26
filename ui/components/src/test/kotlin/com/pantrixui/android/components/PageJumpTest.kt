package com.pantrixui.android.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.data.pagination.PantrixPageJump
import com.pantrixui.android.components.data.pagination.pageTyped
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.inputs.textfield.typed
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.style.ProvidePantrixStyles
import com.pantrixui.android.foundation.token.style.pantrixStyles
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The field that goes to a page by its number, as its reader meets it: the words and the short field beside them,
 * what the field lets in, what Enter asks for and what it does not, how wide the field is, and what a screen reader,
 * automation and the app's reports are given.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PageJumpTest {
    @Test
    fun the_words_stand_before_the_field_on_one_line_as_tall_as_it() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Jump(pageCount = 20)
                    PantrixText(text = "Go to page", style = PantrixTheme.typography.label, tagKey = "probe")
                }
            }
        }
        val (row, words, field) = Triple(bounds(ROW), bounds(WORDS), bounds(FIELD))
        // The words are the theme's, set as a control's label is: as large as the same words in that type.
        val probe = bounds("Text_probe")
        assertEquals(probe.width to probe.height, words.width to words.height)
        assertEquals(row.left, words.left)
        assertEquals(words.right + GAP, field.left)
        assertEquals(row.right, field.right)
        // Android's field is 48dp tall, and the row no taller: the words are in the middle of it.
        assertEquals(48.dp to 48.dp, row.height to field.height)
        assertEquals(row.top, field.top)
        assertEquals((row.top + row.bottom) / 2, (words.top + words.bottom) / 2)
    }

    @Test
    fun where_the_language_is_read_from_the_right_the_words_stand_at_the_right_of_the_field() = runComposeUiTest {
        setContent {
            TestTheme(locale = PantrixLocale.Arabic) {
                Box(Modifier.width(600.dp)) { Jump(pageCount = 20, modifier = Modifier.fillMaxWidth()) }
            }
        }
        val (row, words, field) = Triple(bounds(ROW), bounds(WORDS), bounds(FIELD))
        // The row starts where its place does, which is at the right here.
        assertEquals(600.dp, row.width)
        assertEquals(row.right, words.right)
        assertEquals(words.left - GAP, field.right)
        assertTrue(field.left > row.left + 300.dp, "the field is at ${field.left} in a row from ${row.left}")
        assertEquals(listOf("الانتقال إلى الصفحة"), named(FIELD))
    }

    /**
     * A field holds the last page's number in the widest of the ten digits, and has the room of a digit more. It is
     * a few digits wide and not a text field's width, and no narrower than Android's touch target or than its box is
     * tall.
     */
    @Test
    fun the_field_is_as_wide_as_the_last_page_s_number_needs_and_a_digit_more() = runComposeUiTest {
        var pages by mutableIntStateOf(20)
        // The padding at each end of a field's box, and the least a field is wide: the touch target.
        val padding = 14.dp
        val least = 48.dp
        setContent {
            TestTheme {
                Column {
                    Jump(pageCount = pages)
                    // A digit more than the last page's number has, in each of the ten.
                    val digits = pages.toString().length + 1
                    (0..9).forEach { digit ->
                        PantrixText(
                            text = digit.toString().repeat(digits),
                            style = PantrixTheme.style(TextFieldStyle).typed(),
                            maxLines = 1,
                            tagKey = "digit$digit"
                        )
                    }
                }
            }
        }
        val widths = listOf(5, 20, 99, 100, 4200, 1000000).map { count ->
            pages = count
            waitForIdle()
            val widest = (0..9).maxOf { digit -> bounds("Text_digit$digit").width }
            assertEquals(max(widest + padding * 2, least), bounds(FIELD).width, "of $count pages")
            bounds(FIELD).width
        }
        // As wide for twenty pages as for ninety-nine, wider for a hundred, and never a text field's 240dp.
        assertEquals(widths[1], widths[2])
        assertTrue(widths[3] > widths[2] && widths[4] > widths[3], "the widths are $widths")
        assertTrue(widths[5] < 140.dp, "the field of a million pages is ${widths[5]} wide")
    }

    /** Both are typed where a language has digits of its own, and the field has room for the wider of the two. */
    @Test
    fun where_the_language_has_digits_of_its_own_the_field_has_room_for_the_wider_ones() = runComposeUiTest {
        setContent {
            TestTheme(locale = PantrixLocale.Arabic) {
                Column {
                    Jump(pageCount = 500)
                    // A digit more than the last page's number has, in the ten Western digits and Arabic's ten.
                    (WESTERN + PantrixTheme.strings.digits).forEachIndexed { place, digit ->
                        PantrixText(
                            text = digit.toString().repeat(4),
                            style = PantrixTheme.style(TextFieldStyle).typed(),
                            maxLines = 1,
                            tagKey = "digit$place"
                        )
                    }
                }
            }
        }
        // Where the typeface draws the two as wide as each other, this holds and tells nothing of the two.
        val widest = (0 until 20).maxOf { place -> bounds("Text_digit$place").width }
        assertEquals(widest + 28.dp, bounds(FIELD).width)
    }

    /**
     * A product whose fields have less room beside their text has a shorter field here too, down to a square: a
     * field is no narrower than its box is tall, nor than the touch target Android keeps around a control.
     */
    @Test
    fun a_field_of_a_few_digits_is_no_narrower_than_it_is_tall_or_than_the_touch_target() = runComposeUiTest {
        var pages by mutableIntStateOf(5)
        var density by mutableStateOf(PantrixDensity.Comfortable)
        val tight = pantrixStyles(TextFieldStyle.override(TextFieldStyle(horizontalPadding = 4.dp)))
        setContent {
            TestTheme(density = density) {
                ProvidePantrixStyles(tight) {
                    Column {
                        Jump(pageCount = pages)
                        val typed = PantrixTheme.style(TextFieldStyle).typed()
                        PantrixText("00", style = typed, maxLines = 1, tagKey = "two")
                        PantrixText("000000", style = typed, maxLines = 1, tagKey = "six")
                    }
                }
            }
        }
        // Two digits and 4dp at each end are less than the box is tall, and than the touch target.
        assertTrue(bounds("Text_two").width + 8.dp < 48.dp, "two digits are ${bounds("Text_two").width} wide")
        assertEquals(48.dp to 48.dp, bounds(FIELD).width to bounds(FIELD).height)
        // A longer number has the padding of the fields around it, and not a preset's.
        pages = 42000
        waitForIdle()
        assertEquals(bounds("Text_six").width + 8.dp, bounds(FIELD).width)
        // Denser, the box is shorter than its touch target, which stays what it was: the field is as wide.
        pages = 5
        density = PantrixDensity.Compact
        waitForIdle()
        assertEquals(48.dp, bounds(FIELD).width)
    }

    @Test
    fun the_row_is_as_tall_as_a_field() = runComposeUiTest {
        setContent { TestTheme { Jump(pageCount = 20) } }
        assertEquals(48.dp, bounds(ROW).height, "the row")
        assertEquals(48.dp, bounds(FIELD).height, "the field")
    }

    @Test
    fun enter_asks_for_the_page_that_was_typed_empties_the_field_and_keeps_the_focus() = runComposeUiTest {
        val asked = mutableListOf<Int>()
        setKeyboardContent { TestTheme { Jump(pageCount = 20, onChange = { asked += it }) } }
        type("12")
        assertEquals("12", typed())
        assertEquals(emptyList(), asked)
        enter()
        assertEquals(listOf(12), asked)
        assertEquals("", typed())
        onNodeWithTag(FIELD).assertIsFocused()
        // The next number is typed without another press.
        type("7")
        enter()
        assertEquals(listOf(12, 7), asked)
        assertEquals("", typed())
        onNodeWithTag(FIELD).assertIsFocused()
    }

    /** A keyboard on the screen has no Enter: its action key is "go", and does what Enter does. */
    @Test
    fun the_keyboard_s_action_is_go_and_asks_for_the_page_as_enter_does() = runComposeUiTest {
        val asked = mutableListOf<Int>()
        setContent { TestTheme { Jump(pageCount = 20, onChange = { asked += it }) } }
        val action = onNodeWithTag(FIELD).fetchSemanticsNode().config.getOrNull(SemanticsProperties.ImeAction)
        assertEquals(ImeAction.Go, action)
        type("3")
        onNodeWithTag(FIELD).performImeAction()
        waitForIdle()
        assertEquals(listOf(3), asked)
        assertEquals("", typed())
        onNodeWithTag(FIELD).assertIsFocused()
    }

    @Test
    fun an_empty_field_asks_for_nothing() = runComposeUiTest {
        val asked = mutableListOf<Int>()
        val analytics = RecordingAnalytics()
        setKeyboardContent {
            TestTheme(analytics = analytics) {
                Jump(pageCount = 20, onChange = { asked += it })
            }
        }
        onNodeWithTag(FIELD).requestFocus()
        enter()
        onNodeWithTag(FIELD).performImeAction()
        // What was typed and taken out again leaves the field as empty as it was.
        type("4")
        onNodeWithTag(FIELD).performTextClearance()
        enter()
        waitForIdle()
        assertEquals(emptyList(), asked)
        assertEquals(listOf("focus"), analytics.events.map { it.action }, "what the row reported")
        onNodeWithTag(FIELD).assertIsFocused()
    }

    @Test
    fun a_number_that_is_no_page_s_is_taken_as_the_nearest_page() = runComposeUiTest {
        var pages by mutableIntStateOf(20)
        val asked = mutableListOf<Int>()
        setContent {
            TestTheme { Jump(pageCount = pages, onChange = { asked += it }) }
        }
        listOf("0" to 1, "00" to 1, "1" to 1, "20" to 20, "21" to 20, "99" to 20, "07" to 7).forEach { (number, page) ->
            asked.clear()
            type(number)
            enter()
            assertEquals(listOf(page), asked, "\"$number\" of 20 pages")
        }
        // A list of nothing has one page, as its pagination says, and so has a count that is under nought.
        listOf(0, -4).forEach { count ->
            pages = count
            waitForIdle()
            asked.clear()
            listOf("5", "0").forEach { number ->
                type(number)
                enter()
            }
            assertEquals(listOf(1, 1), asked, "of $count pages")
        }
    }

    @Test
    fun the_field_takes_digits_alone_and_drops_every_other_sign() = runComposeUiTest {
        setContent { TestTheme { Jump(pageCount = 99999) } }
        // Letter by letter, as they are typed.
        val keys = listOf("a" to "", "1" to "1", "x" to "1", " " to "1", "2" to "12", "-" to "12", "." to "12")
        keys.forEach { (key, has) ->
            type(key)
            assertEquals(has, typed(), "after \"$key\"")
        }
        // Several at once, as a paste puts them in: the digits among them stay.
        val texts = listOf("1a2b3" to "123", " 4-2. " to "42", "page 7" to "7", "abc" to "", "+1e3" to "13")
        texts.forEach { (text, has) ->
            onNodeWithTag(FIELD).performTextClearance()
            type(text)
            assertEquals(has, typed(), "of \"$text\"")
        }
        // The digits of a language that is not the theme's are no digits here.
        onNodeWithTag(FIELD).performTextClearance()
        type("٣۴४")
        assertEquals("", typed())
    }

    /** What is dropped leaves the caret where the digits before it put it: the next digit goes in after them. */
    @Test
    fun a_sign_that_is_dropped_in_the_middle_of_a_number_leaves_the_caret_after_what_was_kept() = runComposeUiTest {
        setContent { TestTheme { Jump(pageCount = 99999) } }
        type("15")
        onNodeWithTag(FIELD).performTextInputSelection(TextRange(1))
        type("a2b")
        assertEquals("125", typed())
        type("3")
        assertEquals("1235", typed())
        type("x")
        type("4")
        assertEquals("12345", typed())
    }

    /** Arabic writes its numbers in its own digits: the field takes them and the Western ones, and counts both. */
    @Test
    fun the_field_takes_the_language_s_own_digits_and_reads_the_number_they_write() = runComposeUiTest {
        val asked = mutableListOf<Int>()
        setContent {
            TestTheme(locale = PantrixLocale.Arabic) {
                Jump(pageCount = 500, onChange = { asked += it })
            }
        }
        listOf("١٢" to "١٢", "ب٣ص٤" to "٣٤", "1٢٠" to "1٢٠", "۴۵" to "", "٩٩٩" to "٩٩٩").forEach { (text, has) ->
            type(text)
            assertEquals(has, typed(), "of \"$text\"")
            enter()
            assertEquals("", typed())
        }
        // The third is twelve tens written in both, the fourth is in Persian digits, and the last is past the end.
        assertEquals(listOf(12, 34, 120, 500), asked)
    }

    @Test
    fun a_number_is_read_in_western_digits_in_the_language_s_and_in_both() {
        val arabic = "٠١٢٣٤٥٦٧٨٩"
        assertEquals(null, pageTyped("", WESTERN))
        assertEquals(0, pageTyped("0", WESTERN))
        assertEquals(42, pageTyped("42", WESTERN))
        assertEquals(42, pageTyped("042", arabic))
        assertEquals(42, pageTyped("٤٢", arabic))
        assertEquals(407, pageTyped("٤0٧", arabic))
        // A number that no count holds is the largest one that there is, and past any last page.
        assertEquals(Int.MAX_VALUE, pageTyped("2147483647", WESTERN))
        assertEquals(Int.MAX_VALUE, pageTyped("2147483648", WESTERN))
        assertEquals(Int.MAX_VALUE, pageTyped("99999999999999999999999999", WESTERN))
        // Only digits are counted, and a text with none in it is no number.
        assertEquals(12, pageTyped("1 2", WESTERN))
        assertEquals(null, pageTyped("٤٢", WESTERN))
    }

    /** A number is never longer than the field: it takes as many digits as the last page's number has. */
    @Test
    fun the_field_takes_no_more_digits_than_the_last_page_s_number_has() = runComposeUiTest {
        var pages by mutableIntStateOf(20)
        val asked = mutableListOf<Int>()
        setContent {
            TestTheme { Jump(pageCount = pages, onChange = { asked += it }) }
        }
        listOf(20 to "12", 4200 to "1234", 7 to "1", 0 to "1").forEach { (count, has) ->
            pages = count
            waitForIdle()
            onNodeWithTag(FIELD).performTextClearance()
            "12345".forEach { digit -> type(digit.toString()) }
            assertEquals(has, typed(), "of $count pages")
            val limit = onNodeWithTag(FIELD).fetchSemanticsNode().config.getOrNull(SemanticsProperties.MaxTextLength)
            assertEquals(has.length, limit, "of $count pages")
        }
        // The limit is of the digits that are let in: the signs dropped from a text do not count against it.
        pages = 20
        waitForIdle()
        onNodeWithTag(FIELD).performTextClearance()
        type("a1-9b")
        assertEquals("19", typed())
        enter()
        assertEquals(listOf(19), asked)
        // A number with more digits than that, put in at once, is turned down whole: half of it is another page.
        type("123")
        assertEquals("", typed())
        // No count is written under a field that is this short.
        assertEquals(48.dp, bounds(ROW).height)
    }

    /** One control, named by the words: the words themselves are for the eye, and are not read a second time. */
    @Test
    fun a_screen_reader_is_given_a_field_named_by_the_words_and_not_the_words() = runComposeUiTest {
        var label by mutableStateOf<String?>(null)
        var locale by mutableStateOf(PantrixLocale.English)
        setContent {
            TestTheme(locale = locale) {
                Jump(pageCount = 20, label = label ?: PantrixTheme.strings.goToPage)
            }
        }
        listOf(
            Triple(PantrixLocale.English, null, "Go to page"),
            Triple(PantrixLocale.Turkish, null, "Sayfaya git"),
            Triple(PantrixLocale.English, "Open issue", "Open issue")
        ).forEach { (language, given, name) ->
            locale = language
            label = given
            waitForIdle()
            assertEquals(listOf(name), named(FIELD))
            onNodeWithTag(FIELD).assert(hasSetTextAction())
            val words = onNodeWithTag(WORDS).fetchSemanticsNode().config
            assertTrue(words.contains(SemanticsProperties.HideFromAccessibility), "the words \"$name\" are hidden")
            assertEquals(null, words.getOrNull(SemanticsProperties.Text), "the words \"$name\" say nothing")
            // The field holds nothing but what is typed: no text of its own is read with its name.
            assertEquals(null, onNodeWithTag(FIELD).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text))
        }
    }

    /** Words of the caller's own are drawn as they are given: as large as the same words in the label's type. */
    @Test
    fun words_of_its_own_are_drawn_before_the_field() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Jump(pageCount = 20, label = "Open issue")
                    PantrixText(text = "Open issue", style = PantrixTheme.typography.label, tagKey = "probe")
                }
            }
        }
        val probe = bounds("Text_probe")
        assertEquals(probe.width to probe.height, bounds(WORDS).width to bounds(WORDS).height)
        assertEquals(bounds(WORDS).right + GAP, bounds(FIELD).left)
    }

    @Test
    fun a_row_that_is_not_enabled_takes_no_focus_and_no_number() = runComposeUiTest {
        var enabled by mutableStateOf(false)
        val asked = mutableListOf<Int>()
        setKeyboardContent {
            TestTheme {
                Column {
                    Box(Modifier.testTag("before").size(20.dp).focusable())
                    Jump(pageCount = 20, onChange = { asked += it }, enabled = enabled)
                    Box(Modifier.testTag("after").size(20.dp).focusable())
                }
            }
        }
        onNodeWithTag(FIELD).assertIsNotEnabled()
        onNodeWithTag(FIELD).performClick()
        waitForIdle()
        onNode(isFocused()).assertDoesNotExist()
        // It is no stop for Tab, and is still the row it was: its words and its name.
        onNodeWithTag("before").requestFocus()
        onNodeWithTag("before").performKeyInput { pressKey(Key.Tab) }
        waitForIdle()
        onNodeWithTag("after").assertIsFocused()
        assertEquals(listOf("Go to page"), named(FIELD))
        assertTrue(bounds(WORDS).width > 20.dp)
        assertEquals(emptyList(), asked)
        // Enabled again, it is a stop between the two.
        enabled = true
        waitForIdle()
        onNodeWithTag("before").requestFocus()
        onNodeWithTag("before").performKeyInput { pressKey(Key.Tab) }
        waitForIdle()
        onNodeWithTag(FIELD).assertIsFocused()
    }

    /**
     * A page is reported as the row's own, by the page it was taken as and never by what was typed, with what
     * screen it is on. The field the row is built on is not heard beside it: that it took the focus is the row's
     * report too, under the row's tag.
     */
    @Test
    fun a_page_that_is_asked_for_is_reported_by_its_number() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setKeyboardContent {
            TestTheme(analytics = analytics) {
                TestScope("Orders") { Jump(pageCount = 20) }
            }
        }
        listOf("12", "99").forEach { number ->
            onNodeWithTag("Orders.$FIELD").performTextInput(number)
            waitForIdle()
            onNodeWithTag("Orders.$FIELD").performKeyInput { pressKey(Key.Enter) }
            waitForIdle()
        }
        assertEquals(
            listOf(
                Told("PageJump", "focus", "Orders.$ROW", emptyMap()),
                Told("PageJump", "select", "Orders.$ROW", mapOf("page" to "12")),
                Told("PageJump", "select", "Orders.$ROW", mapOf("page" to "20"))
            ),
            analytics.events.map { Told(it.component, it.action, it.testTag, it.props) }
        )
        assertEquals(List(3) { "Orders" }, analytics.events.map { it.screen })
    }

    @Test
    fun a_page_is_asked_of_the_caller_as_it_is_now_among_the_pages_there_are_now() = runComposeUiTest {
        var pages by mutableIntStateOf(20)
        val first = mutableListOf<Int>()
        val second = mutableListOf<Int>()
        var asks by mutableStateOf<(Int) -> Unit>({ first += it })
        setKeyboardContent { TestTheme { Jump(pageCount = pages, onChange = asks) } }
        type("50")
        // The number was typed before there were pages enough for it, and before the caller changed.
        pages = 100
        asks = { second += it }
        waitForIdle()
        assertEquals("50", typed())
        enter()
        assertEquals(emptyList<Int>() to listOf(50), first to second)
        onNodeWithTag(FIELD).assertIsFocused()
    }

    /** A key longer than a tag carries is cut in the row's key, and the field keeps its own name whole. */
    @Test
    fun a_long_key_keeps_the_name_of_the_field_whole() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixPageJump(pageCount = 20, onPageChange = {}, tagKey = LONG_KEY)
            }
        }
        onNodeWithTag("PageJump_quarterly_orders_of_the_northern").assertExists()
        onNodeWithTag("TextField_quarterly_orders_of_th_page_jump").assertExists()
    }

    @Test
    fun a_row_without_a_key_tags_its_words_by_their_own_name() = runComposeUiTest {
        setKeyboardContent { TestTheme { PantrixPageJump(pageCount = 20, onPageChange = {}) } }
        onNodeWithTag("Text_label").assertExists()
        listOf(ROW, WORDS, FIELD).forEach { keyed -> onNodeWithTag(keyed).assertDoesNotExist() }
        onNode(hasSetTextAction()).assertExists()
    }

    @Composable
    private fun Jump(
        pageCount: Int,
        modifier: Modifier = Modifier,
        onChange: (Int) -> Unit = {},
        label: String = PantrixTheme.strings.goToPage,
        enabled: Boolean = true
    ) {
        PantrixPageJump(
            pageCount = pageCount,
            onPageChange = onChange,
            modifier = modifier,
            label = label,
            enabled = enabled,
            tagKey = "orders"
        )
    }

    private fun ComposeUiTest.bounds(tag: String): DpRect = onNodeWithTag(tag).getBoundsInRoot()

    /** What the field holds now. */
    private fun ComposeUiTest.typed(): String =
        onNodeWithTag(FIELD).fetchSemanticsNode().config[SemanticsProperties.EditableText].text

    /** What the node tagged [tag] is called. */
    private fun ComposeUiTest.named(tag: String): List<String> =
        onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()

    /** Puts [text] in at the caret, as typing a key does and as a paste does with a longer one. */
    private fun ComposeUiTest.type(text: String) {
        onNodeWithTag(FIELD).performTextInput(text)
        waitForIdle()
    }

    private fun ComposeUiTest.enter() {
        onNodeWithTag(FIELD).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
    }

    private companion object {
        const val ROW = "PageJump_orders"
        const val WORDS = "$ROW.Text_label"
        const val FIELD = "TextField_orders_page_jump"
        const val WESTERN = "0123456789"

        /** A key longer than the thirty-two characters a tag carries of one. */
        const val LONG_KEY = "quarterly_orders_of_the_northern_region"

        /** Between the words and the field: the theme's small step. */
        val GAP = 8.dp
    }
}
