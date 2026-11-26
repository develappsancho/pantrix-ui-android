package com.pantrixui.android.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.data.pagination.DefaultPageSizes
import com.pantrixui.android.components.data.pagination.PantrixPageSize
import com.pantrixui.android.components.data.pagination.listedSizes
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.overlay.select.SelectStyle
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
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * The choice of how many rows a page shows, as its reader meets it: the words and the select beside them, what a
 * choice asks for and what it does not, which sizes the list holds and how they are written, how wide the select
 * is, and what a screen reader, automation and the app's reports are given.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PageSizeTest {
    @Test
    fun the_words_stand_before_the_select_on_one_line_as_tall_as_it() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Sizes(pageSize = 25)
                    PantrixText(text = "Per page", style = PantrixTheme.typography.label, tagKey = "probe")
                }
            }
        }
        val (row, words, select) = Triple(bounds(ROW), bounds(WORDS), bounds(SELECT))
        // The words are the theme's, set as a control's label is: as large as the same words in that type.
        val probe = bounds("Text_probe")
        assertEquals(probe.width to probe.height, words.width to words.height)
        assertEquals(row.left, words.left)
        assertEquals(words.right + GAP, select.left)
        assertEquals(row.right, select.right)
        // Android's select is 48dp tall, and the row no taller: the words are in the middle of it.
        assertEquals(48.dp to 48.dp, row.height to select.height)
        assertEquals(row.top, select.top)
        assertEquals((row.top + row.bottom) / 2, (words.top + words.bottom) / 2)
    }

    @Test
    fun where_the_language_is_read_from_the_right_the_words_stand_at_the_right_of_the_select() = runComposeUiTest {
        setContent {
            TestTheme(locale = PantrixLocale.Arabic) {
                Box(Modifier.width(600.dp)) { Sizes(pageSize = 25, modifier = Modifier.fillMaxWidth()) }
            }
        }
        val (row, words, select) = Triple(bounds(ROW), bounds(WORDS), bounds(SELECT))
        // The row starts where its place does, which is at the right here.
        assertEquals(600.dp, row.width)
        assertEquals(row.right, words.right)
        assertEquals(words.left - GAP, select.right)
        assertTrue(select.left > row.left + 300.dp, "the select is at ${select.left} in a row from ${row.left}")
    }

    @Test
    fun the_row_is_as_tall_as_a_select() = runComposeUiTest {
        setContent { TestTheme { Sizes(pageSize = 25) } }
        assertEquals(48.dp, bounds(ROW).height, "the row")
        assertEquals(48.dp, bounds(SELECT).height, "the select")
    }

    /** In a place taller than the row, the row is in the middle of it; in a wider one it starts where that does. */
    @Test
    fun in_a_place_larger_than_the_row_it_starts_at_the_start_in_the_middle_of_the_height() = runComposeUiTest {
        var filled by mutableStateOf(false)
        setContent {
            TestTheme {
                Box(Modifier.width(600.dp)) {
                    Sizes(pageSize = 25, modifier = if (filled) Modifier.fillMaxWidth().height(100.dp) else Modifier)
                }
            }
        }
        val asksFor = bounds(ROW).width
        val select = bounds(SELECT).width
        // By itself the row is as wide as its words and its select, in a place many times that.
        assertEquals(bounds(WORDS).width + GAP + select, asksFor)
        assertTrue(asksFor < 200.dp, "the row is $asksFor wide")
        filled = true
        waitForIdle()
        val row = bounds(ROW)
        assertEquals(600.dp to 100.dp, row.width to row.height)
        assertEquals(row.left, bounds(WORDS).left)
        assertEquals(row.left + asksFor, bounds(SELECT).right)
        assertEquals(row.top + 26.dp, bounds(SELECT).top)
        assertEquals(select, bounds(SELECT).width)
    }

    @Test
    fun in_a_place_too_narrow_for_the_row_the_words_give_way_and_the_select_does_not() = runComposeUiTest {
        var room by mutableStateOf(Dp.Infinity)
        setContent {
            TestTheme {
                Box(if (room == Dp.Infinity) Modifier else Modifier.width(room)) { Sizes(pageSize = 25) }
            }
        }
        val words = bounds(WORDS)
        val select = bounds(SELECT).width
        room = select + GAP + 20.dp
        waitForIdle()
        assertEquals(20.dp to words.height, bounds(WORDS).width to bounds(WORDS).height, "the words, cut on one line")
        assertEquals(select, bounds(SELECT).width)
        assertEquals(bounds(ROW).right, bounds(SELECT).right)
        // With no room for a word the select is where the row starts: the words leave no gap behind them.
        room = select
        waitForIdle()
        assertEquals(0.dp, bounds(WORDS).width)
        assertEquals(bounds(ROW).left to select, bounds(SELECT).left to bounds(SELECT).width)
    }

    /** A place that is as wide as what it holds gives no room to share out: the words are whole in it. */
    @Test
    fun in_a_place_that_scrolls_sideways_the_words_are_whole() = runComposeUiTest {
        var scrolls by mutableStateOf(false)
        setContent {
            TestTheme {
                val sideways = if (scrolls) Modifier.horizontalScroll(rememberScrollState()) else Modifier
                Box(sideways) { Sizes(pageSize = 25) }
            }
        }
        val whole = bounds(WORDS).width to bounds(ROW).width
        assertTrue(whole.first > 20.dp, "the words are ${whole.first} wide")
        scrolls = true
        waitForIdle()
        assertEquals(whole, bounds(WORDS).width to bounds(ROW).width)
    }

    /** A table's foot that is as wide and as tall as what it holds asks the row, and is answered what the row is. */
    @Test
    fun the_row_says_what_it_asks_for_to_a_place_that_sizes_by_it() = runComposeUiTest {
        var sized by mutableStateOf(false)
        setContent {
            TestTheme {
                val byWhatItHolds = Modifier.width(IntrinsicSize.Max).height(IntrinsicSize.Min)
                Box(if (sized) byWhatItHolds else Modifier) {
                    Sizes(pageSize = 25, modifier = if (sized) Modifier.fillMaxSize() else Modifier)
                }
            }
        }
        val asksFor = Triple(bounds(ROW).width to bounds(ROW).height, bounds(WORDS).width, bounds(SELECT).width)
        sized = true
        waitForIdle()
        val given = Triple(bounds(ROW).width to bounds(ROW).height, bounds(WORDS).width, bounds(SELECT).width)
        assertEquals(asksFor, given)
    }

    @Test
    fun the_select_is_as_wide_as_its_longest_size_needs_and_stands_still_as_the_choice_changes() = runComposeUiTest {
        var size by mutableIntStateOf(10)
        var sizes by mutableStateOf(DefaultPageSizes)
        setContent { TestTheme { Sizes(pageSize = size, pageSizes = sizes) } }
        val first = bounds(SELECT) to bounds(ROW)
        // A text field is 240dp wide at the least: the select of sizes is a few digits and a chevron.
        assertTrue(first.first.width < 100.dp, "the select is ${first.first.width} wide")
        listOf(25, 50, 100).forEach { now ->
            size = now
            waitForIdle()
            assertEquals(first, bounds(SELECT) to bounds(ROW), "with $now chosen")
        }
        // Longer sizes make it wider, and a size that is chosen without being one of them does too.
        sizes = listOf(10, 100000)
        waitForIdle()
        val longer = bounds(SELECT).width
        assertTrue(longer > first.first.width + 15.dp, "the select of a long size is $longer wide")
        sizes = listOf(10)
        size = 100000
        waitForIdle()
        assertEquals(longer, bounds(SELECT).width)
    }

    /**
     * The list is as wide as the box, and its chosen row holds a tick the box has no room for by itself: the
     * select is wide enough for both, where a size of one digit needs more in the row and a longer one in the box.
     * At a density that makes the paddings a share of a pixel it is so still.
     */
    @Test
    fun no_size_is_cut_in_the_box_or_in_the_list_at_any_density() = runComposeUiTest {
        var sizes by mutableStateOf(DefaultPageSizes)
        var density by mutableStateOf(PantrixDensity.Comfortable)
        setContent {
            TestTheme(density = density) {
                Sizes(pageSize = sizes.last(), pageSizes = sizes)
            }
        }
        PantrixDensity.entries.forEach { now ->
            density = now
            listOf(DefaultPageSizes, listOf(5, 8)).forEach { listed ->
                sizes = listed
                waitForIdle()
                val where = "at $now"
                assertTrue(wholeIn(SELECT, listed.last().toString()), "${listed.last()} in the box $where")
                onNodeWithTag(SELECT).performClick()
                listed.forEach { size -> assertTrue(wholeIn(option(size), "$size"), "$size in the list $where") }
                assertEquals(bounds(SELECT).width, bounds(LIST).width, "the list is as wide as the box $where")
                // The list is closed by a choice in it, of the size that is chosen already.
                onNodeWithTag(option(listed.last())).performClick()
                waitForIdle()
            }
        }
    }

    /** A product that gives its fields and its lists more room gives it to this select too: it is no preset's. */
    @Test
    fun the_select_makes_room_for_what_the_styles_around_it_ask_for() = runComposeUiTest {
        var styles by mutableStateOf(pantrixStyles())
        setContent {
            TestTheme {
                ProvidePantrixStyles(styles) { Sizes(pageSize = 100) }
            }
        }
        val preset = bounds(SELECT).width
        // A desktop's box has 12dp before its text and its list 12dp at each end of a row and 10dp before the tick.
        val roomier = listOf(
            pantrixStyles(TextFieldStyle.override(TextFieldStyle(horizontalPadding = 30.dp))) to 18.dp,
            pantrixStyles(SelectStyle.override(SelectStyle(horizontalPadding = 30.dp, iconGap = 30.dp))) to 30.dp
        )
        roomier.forEach { (own, more) ->
            styles = own
            waitForIdle()
            assertTrue(bounds(SELECT).width >= preset + more, "the select is ${bounds(SELECT).width} wide, of $preset")
            assertTrue(wholeIn(SELECT, "100"), "100 in the box")
            onNodeWithTag(SELECT).performClick()
            DefaultPageSizes.forEach { size -> assertTrue(wholeIn(option(size), "$size"), "$size in the list") }
            onNodeWithTag(option(100)).performClick()
            waitForIdle()
        }
    }

    @Test
    fun choosing_a_size_asks_for_it_and_choosing_the_chosen_one_asks_for_nothing() = runComposeUiTest {
        val asked = mutableListOf<Int>()
        setContent { TestTheme { Sizes(pageSize = 25, onChange = { asked += it }) } }
        onNodeWithTag(LIST).assertDoesNotExist()
        onNodeWithTag(SELECT).performClick()
        DefaultPageSizes.forEach { size -> onNodeWithTag(option(size)).assertExists() }
        onNodeWithTag(option(25)).assertIsSelected()
        onNodeWithTag(option(50)).performClick()
        assertEquals(listOf(50), asked)
        onNodeWithTag(LIST).assertDoesNotExist()
        // The select shows what it is given, which is the size it had: that one again is no change.
        assertEquals(listOf("25"), written(SELECT))
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(option(25)).performClick()
        onNodeWithTag(LIST).assertDoesNotExist()
        assertEquals(listOf(50), asked)
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(option(100)).performClick()
        assertEquals(listOf(50, 100), asked)
    }

    @Test
    fun a_choice_is_asked_of_the_caller_as_it_is_now_from_the_size_as_it_is_now() = runComposeUiTest {
        var size by mutableIntStateOf(25)
        val first = mutableListOf<Int>()
        val second = mutableListOf<Int>()
        var asks by mutableStateOf<(Int) -> Unit>({ first += it })
        setContent { TestTheme { Sizes(pageSize = size, onChange = asks) } }
        onNodeWithTag(SELECT).performClick()
        size = 50
        asks = { second += it }
        waitForIdle()
        // The list was open as the size and the caller changed: 50 is the chosen one now, and 25 another.
        onNodeWithTag(option(50)).performClick()
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(option(25)).performClick()
        assertEquals(emptyList<Int>() to listOf(25), first to second)
    }

    /** What a page has now is a choice whatever the sizes are: it is shown, and listed where its size puts it. */
    @Test
    fun a_size_that_is_none_of_the_sizes_is_shown_as_the_choice_and_listed_among_them() = runComposeUiTest {
        var size by mutableIntStateOf(30)
        val asked = mutableListOf<Int>()
        setContent { TestTheme { Sizes(pageSize = size, onChange = { asked += it }) } }
        listOf(30 to listOf(10, 25, 30, 50, 100), 500 to listOf(10, 25, 50, 100, 500)).forEach { (now, listed) ->
            size = now
            waitForIdle()
            assertEquals(listOf(now.toString()), written(SELECT))
            onNodeWithTag(SELECT).performClick()
            onNodeWithTag(option(now)).assertIsSelected()
            val tops = listed.map { bounds(option(it)).top }
            assertEquals(tops.sorted(), tops, "the sizes from the top with $now chosen")
            assertEquals(listed.size, tops.toSet().size)
            // One of the sizes can be chosen from it, and it is no longer listed once it is not the choice.
            onNodeWithTag(option(50)).performClick()
        }
        assertEquals(listOf(50, 50), asked)
        size = 50
        waitForIdle()
        onNodeWithTag(SELECT).performClick()
        listOf(30, 500).forEach { gone -> onNodeWithTag(option(gone)).assertDoesNotExist() }
    }

    @Test
    fun the_sizes_listed_are_each_once_in_their_order_with_the_chosen_one_before_the_first_larger() {
        assertEquals(listOf(10, 25, 50, 100), listedSizes(DefaultPageSizes, 25))
        assertEquals(listOf(5, 10, 25, 50, 100), listedSizes(DefaultPageSizes, 5))
        assertEquals(listOf(10, 25, 26, 50, 100), listedSizes(DefaultPageSizes, 26))
        assertEquals(listOf(10, 25, 50, 100, 101), listedSizes(DefaultPageSizes, 101))
        // The caller's order is kept as it is, and a size that is given twice is listed once.
        assertEquals(listOf(100, 50, 10), listedSizes(listOf(100, 50, 100, 10, 50), 50))
        assertEquals(listOf(60, 100, 50, 10), listedSizes(listOf(100, 50, 10), 60))
        assertEquals(listOf(10), listedSizes(listOf(10, 10), 10))
    }

    @Test
    fun a_size_that_is_given_twice_is_listed_once() = runComposeUiTest {
        setContent {
            TestTheme { Sizes(pageSize = 20, pageSizes = listOf(10, 20, 10, 20)) }
        }
        onNodeWithTag(SELECT).performClick()
        listOf(10, 20).forEach { size -> onAllNodesWithTag(option(size)).assertCountEquals(1) }
    }

    @Test
    fun the_sizes_it_offers_by_itself_are_ten_twenty_five_fifty_and_a_hundred() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixPageSize(pageSize = 10, onPageSizeChange = {}, tagKey = "orders")
            }
        }
        assertEquals(listOf(10, 25, 50, 100), DefaultPageSizes)
        onNodeWithTag(SELECT).performClick()
        val listed = onNodeWithTag(LIST).fetchSemanticsNode().config
        assertEquals("Per page", listed.getOrNull(SemanticsProperties.PaneTitle))
        listOf(10, 25, 50, 100).forEach { size -> assertEquals(listOf("$size"), written(option(size))) }
        onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)).assertCountEquals(4)
    }

    @Test
    fun no_sizes_to_choose_from_are_refused_as_the_row_is_composed() = runComposeUiTest {
        val refused = assertFailsWith<IllegalArgumentException> {
            setContent { TestTheme { Sizes(pageSize = 25, pageSizes = emptyList()) } }
        }
        assertEquals(
            "A page size is chosen from one size at the least, each of one row or more: pageSizes was []",
            refused.message
        )
    }

    @Test
    fun a_size_of_less_than_a_row_is_refused_as_the_row_is_composed() = runComposeUiTest {
        val refused = assertFailsWith<IllegalArgumentException> {
            setContent { TestTheme { Sizes(pageSize = 25, pageSizes = listOf(10, 0, 25)) } }
        }
        assertEquals(
            "A page size is chosen from one size at the least, each of one row or more: pageSizes was [10, 0, 25]",
            refused.message
        )
    }

    /** A language writes its numbers in its own digits; what a test and a report know a size by is the same in all. */
    @Test
    fun the_sizes_are_written_in_the_language_s_digits_and_known_by_the_same_keys() = runComposeUiTest {
        val asked = mutableListOf<Int>()
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(locale = PantrixLocale.Arabic, analytics = analytics) {
                Sizes(pageSize = 25, onChange = { asked += it })
            }
        }
        assertEquals(listOf("٢٥"), written(SELECT))
        assertEquals(listOf("لكل صفحة"), named(SELECT))
        onNodeWithTag(SELECT).performClick()
        assertEquals(listOf("١٠", "٢٥", "٥٠", "١٠٠"), DefaultPageSizes.flatMap { written(option(it)) })
        onNodeWithTag(option(100)).performClick()
        assertEquals(listOf(100), asked)
        assertEquals(listOf(mapOf("size" to "100")), analytics.events.filter { it.action == "select" }.map { it.props })
    }

    /** One control, named by the words: the words themselves are for the eye, and are not read a second time. */
    @Test
    fun a_screen_reader_is_given_a_drop_down_list_named_by_the_words_and_not_the_words() = runComposeUiTest {
        var label by mutableStateOf<String?>(null)
        var locale by mutableStateOf(PantrixLocale.English)
        setContent {
            TestTheme(locale = locale) {
                Sizes(pageSize = 25, label = label ?: PantrixTheme.strings.perPage)
            }
        }
        listOf(
            Triple(PantrixLocale.English, null, "Per page"),
            Triple(PantrixLocale.Turkish, null, "Sayfa başına"),
            Triple(PantrixLocale.English, "Rows", "Rows")
        ).forEach { (language, given, name) ->
            locale = language
            label = given
            waitForIdle()
            assertEquals(listOf(name), named(SELECT))
            assertEquals(listOf("25"), written(SELECT))
            onNodeWithTag(SELECT).assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.DropdownList))
            val words = onNodeWithTag(WORDS).fetchSemanticsNode().config
            assertTrue(words.contains(SemanticsProperties.HideFromAccessibility), "the words \"$name\" are hidden")
            assertEquals(null, words.getOrNull(SemanticsProperties.Text), "the words \"$name\" say nothing")
            // The row itself is no control and has no name: nothing is read for it.
            assertEquals(null, onNodeWithTag(ROW).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Role))
        }
    }

    /** Words of the caller's own are drawn as they are given: as large as the same words in the label's type. */
    @Test
    fun words_of_its_own_are_drawn_before_the_select() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Sizes(pageSize = 25, label = "Cards on a page")
                    PantrixText(text = "Cards on a page", style = PantrixTheme.typography.label, tagKey = "probe")
                }
            }
        }
        val probe = bounds("Text_probe")
        assertEquals(probe.width to probe.height, bounds(WORDS).width to bounds(WORDS).height)
        assertEquals(bounds(WORDS).right + GAP, bounds(SELECT).left)
    }

    @Test
    fun a_row_that_is_not_enabled_opens_no_list_and_takes_no_focus() = runComposeUiTest {
        val asked = mutableListOf<Int>()
        setKeyboardContent {
            TestTheme {
                Sizes(pageSize = 25, onChange = { asked += it }, enabled = false)
            }
        }
        onNodeWithTag(SELECT).assertIsNotEnabled()
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        onNodeWithTag(LIST).assertDoesNotExist()
        onNode(isFocused()).assertDoesNotExist()
        assertEquals(emptyList(), asked)
        // It is still the row it was: its words, its choice and its name.
        assertEquals(listOf("25") to listOf("Per page"), written(SELECT) to named(SELECT))
        assertTrue(bounds(WORDS).width > 20.dp)
    }

    /**
     * A choice is reported once, as the row's own, with the size and what screen it is on. The select the row is
     * built on is not heard beside it: that its list opened is the row's report too, under the row's tag, and its
     * own report of a choice is dropped, the size that was chosen already among them.
     */
    @Test
    fun a_choice_is_reported_with_its_size_and_the_chosen_size_again_is_not() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                TestScope("Orders") { Sizes(pageSize = 25) }
            }
        }
        onNodeWithTag("Orders.$SELECT").performClick()
        onNodeWithTag("Orders.${option(50)}").performClick()
        onNodeWithTag("Orders.$SELECT").performClick()
        onNodeWithTag("Orders.${option(25)}").performClick()
        waitForIdle()
        val opened = Told("PageSize", "open", "Orders.$ROW", emptyMap())
        assertEquals(
            listOf(opened, Told("PageSize", "select", "Orders.$ROW", mapOf("size" to "50")), opened),
            analytics.events.map { Told(it.component, it.action, it.testTag, it.props) }
        )
        assertEquals(List(3) { "Orders" }, analytics.events.map { it.screen })
    }

    /**
     * A key longer than a tag carries is cut, and the select's key is cut in the row's key and not in its own name:
     * joined by hand, `_page_size` was what the cut took, and the select of a row had the key its field would have.
     */
    @Test
    fun a_long_key_keeps_the_name_of_the_select_whole() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixPageSize(pageSize = 25, onPageSizeChange = {}, tagKey = LONG_KEY)
            }
        }
        onNodeWithTag("PageSize_quarterly_orders_of_the_northern").assertExists()
        onNodeWithTag("Select_quarterly_orders_of_th_page_size").assertExists().performClick()
        onNodeWithTag("SelectList_quarterly_orders_of_th_page_size").assertExists()
        onNodeWithTag("Select_quarterly_orders_of_th_page_size.SelectOption_50").assertExists()
    }

    @Test
    fun a_row_without_a_key_tags_its_parts_by_their_own_names() = runComposeUiTest {
        setContent {
            TestTheme { PantrixPageSize(pageSize = 25, onPageSizeChange = {}) }
        }
        onNodeWithTag("Text_label").assertExists()
        listOf(ROW, WORDS, SELECT).forEach { keyed -> onNodeWithTag(keyed).assertDoesNotExist() }
        onNode(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.DropdownList)).performClick()
        DefaultPageSizes.forEach { size -> onNodeWithTag("SelectOption_$size").assertExists() }
    }

    @Composable
    private fun Sizes(
        pageSize: Int,
        modifier: Modifier = Modifier,
        onChange: (Int) -> Unit = {},
        pageSizes: List<Int> = DefaultPageSizes,
        label: String = PantrixTheme.strings.perPage,
        enabled: Boolean = true
    ) {
        PantrixPageSize(
            pageSize = pageSize,
            onPageSizeChange = onChange,
            modifier = modifier,
            pageSizes = pageSizes,
            label = label,
            enabled = enabled,
            tagKey = "orders"
        )
    }

    private fun ComposeUiTest.bounds(tag: String): DpRect = onNodeWithTag(tag).getBoundsInRoot()

    /** What the node tagged [tag] says of what it holds: its texts, as a screen reader is told them. */
    private fun ComposeUiTest.written(tag: String): List<String> =
        onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }

    /** What the node tagged [tag] is called. */
    private fun ComposeUiTest.named(tag: String): List<String> =
        onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()

    /**
     * Whether [text] is drawn whole inside the node tagged [tag]: on its one line, in no less room than it asks for.
     * A text of one sign that is given less is neither broken nor cut short with an ellipsis: it is drawn over its
     * edge, and only its room tells.
     */
    private fun ComposeUiTest.wholeIn(
        tag: String,
        text: String
    ): Boolean {
        val layout = onNode(hasText(text) and hasAnyAncestor(hasTestTag(tag)), useUnmergedTree = true).textLayout()
        val hasItsRoom = layout.multiParagraph.maxIntrinsicWidth <= layout.size.width
        return hasItsRoom && layout.lineCount == 1 && !layout.isLineEllipsized(0)
    }

    private companion object {
        const val ROW = "PageSize_orders"
        const val WORDS = "$ROW.Text_label"
        const val SELECT = "Select_orders_page_size"
        const val LIST = "SelectList_orders_page_size"

        /** Between the words and the select: the theme's small step. */
        val GAP = 8.dp

        /** A key longer than the thirty-two characters a tag carries of one. */
        const val LONG_KEY = "quarterly_orders_of_the_northern_region"

        fun option(size: Int): String = "$SELECT.SelectOption_$size"
    }
}
