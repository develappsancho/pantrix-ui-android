package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.data.jsonview.JsonViewStyle
import com.pantrixui.android.components.data.jsonview.PantrixJsonView
import com.pantrixui.android.components.data.jsonview.jsonViewSearchPaths
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.platform.ClipboardTraits
import com.pantrixui.android.foundation.platform.LocalClipboardTraits
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.advanceTimeBy
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * What a JSON view has beside its lines: a search that marks and opens what it finds, numbers before the lines, lines
 * that do not go on under themselves, a button that copies the document, and bars that say how far it is scrolled.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every tool of the view: its search, its button that copies, its numbers and its keys.
class JsonViewToolsTest {
    /**
     * What a search looks for is marked where a name or a value has it, in capitals or in small letters: laid on the
     * theme's soft warning fill and written in what the theme pairs with it. Without a search nothing is marked.
     */
    @Test
    fun what_a_search_looks_for_is_marked_in_the_names_and_the_values() = runComposeUiTest {
        var search by mutableStateOf("")
        setContent { TestTheme { JsonDoc(search = search) } }
        assertEquals(emptyList(), marked("\"city\": \"London\","), "with no search")
        search = "lond"
        waitForIdle()
        assertEquals(listOf("Lond"), marked("\"city\": \"London\","))
        assertEquals(emptyList(), marked("\"id\": 42,"))
        search = "I"
        waitForIdle()
        assertEquals(listOf("i"), marked("\"id\": 42,"), "in a name")
        assertEquals(listOf("i", "i"), marked("\"city\": \"London\",").filter { it == "i" } + marked("\"zip\": null"))
        search = "4"
        waitForIdle()
        assertEquals(listOf("4"), marked("\"id\": 42,"), "in a number")
        search = "null"
        waitForIdle()
        assertEquals(listOf("null"), marked("\"zip\": null"), "in a word that is no string")
    }

    /**
     * A search opens the values that hold what it looks for, however the depth leaves them, and no other. What the
     * reader then folds stays folded while the search is there, and after it has gone.
     */
    @Test
    fun a_search_opens_the_values_that_hold_what_it_looks_for() = runComposeUiTest {
        var search by mutableStateOf("")
        setContent { TestTheme { JsonDoc(depth = 1, search = search) } }
        onNodeWithTag(jsonRow("/address/city")).assertDoesNotExist()
        search = "london"
        waitForIdle()
        onNodeWithTag(jsonRow("/address/city")).assertIsDisplayed()
        onNodeWithTag(jsonRow("/tags/0")).assertDoesNotExist()
        onNodeWithTag(jsonRow("/address")).performClick()
        onNodeWithTag(jsonRow("/address/city")).assertDoesNotExist()
        search = ""
        waitForIdle()
        onNodeWithTag(jsonRow("/address/city")).assertDoesNotExist()
        search = "london"
        waitForIdle()
        onNodeWithTag(jsonRow("/address/city")).assertDoesNotExist()
        // A line the reader did not press goes by the search again when it is gone: it folds as the depth says.
        search = "true"
        waitForIdle()
        onNodeWithTag(jsonRow("/tags/1")).assertIsDisplayed()
        search = ""
        waitForIdle()
        onNodeWithTag(jsonRow("/tags/1")).assertDoesNotExist()
    }

    /**
     * In a view that scrolls in its own height, what a search finds may be hundreds of lines on: the view goes to the
     * first line that shows it. A search that finds its first line on the screen moves nothing.
     */
    @Test
    fun a_search_brings_the_first_thing_it_finds_on_the_screen() = runComposeUiTest {
        var search by mutableStateOf("")
        setContent { TestTheme { JsonDoc(json = NUMBERS, modifier = Modifier.height(200.dp), search = search) } }
        onNodeWithTag(jsonRow("/150")).assertDoesNotExist()
        search = "150"
        waitForIdle()
        onNodeWithTag(jsonRow("/150")).assertIsDisplayed()
        onNodeWithTag(jsonRow("/0")).assertDoesNotExist()
        search = "151"
        waitForIdle()
        val where = onNodeWithTag(jsonRow("/150")).assertIsDisplayed().getUnclippedBoundsInRoot().top
        search = "15"
        waitForIdle()
        // The first of it is the fifteenth number, far above: the view goes back to it.
        onNodeWithTag(jsonRow("/15")).assertIsDisplayed()
        search = "16"
        waitForIdle()
        onNodeWithTag(jsonRow("/16")).assertIsDisplayed()
        assertTrue(where > 0.dp)
    }

    /**
     * A line the view's foot cuts is not on the screen: a search that finds its first match there brings the line
     * to the top, whole. One that is whole on the screen is left where it is.
     */
    @Test
    fun a_search_brings_a_line_the_view_s_foot_cuts_whole_on_the_screen() = runComposeUiTest {
        var search by mutableStateOf("")
        // Seven lines and a half of a phone's 28dp, between the room over the first and the view's edges.
        val room = JSON_LINE * 7 + JSON_LINE / 2 + JSON_OVER + JSON_EDGE * 2
        setContent { TestTheme { JsonDoc(json = NUMBERS, modifier = Modifier.height(room), search = search) } }
        val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        // The bracket and six numbers are whole; the seventh number, 6, is cut by the foot.
        val cut = onNodeWithTag(jsonRow("/6")).getUnclippedBoundsInRoot()
        assertTrue(cut.top < view.bottom && cut.bottom > view.bottom, "the line of 6 is not cut: $cut in $view")
        search = "5"
        waitForIdle()
        assertEquals(view.top + JSON_EDGE + JSON_OVER + JSON_LINE * 6, topOf("/5"), "a line that was whole")
        search = "6"
        waitForIdle()
        assertEquals(view.top + JSON_EDGE + JSON_OVER, topOf("/6"), "the line the foot cut")
    }

    /**
     * What a search opens may stand over the lines on the screen and push them down the list: the view goes to what
     * was found where it is after that, and not where the lines were before.
     */
    @Test
    fun a_search_goes_to_what_it_found_in_a_value_it_opened_over_the_screen() = runComposeUiTest {
        var search by mutableStateOf("")
        val json = """{"x":{"needle":1},"a":[${List(100) { it }.joinToString(",")}]}"""
        setContent {
            TestTheme { JsonDoc(json = json, modifier = Modifier.height(200.dp), depth = 1, search = search) }
        }
        onNodeWithTag(jsonRow("/a")).performClick()
        // The line that opens the array is the first on the screen, over the first of its numbers: it is the third
        // of the list, where what the search finds is going to be once it has opened the value over it.
        onNode(hasScrollAction() and hasAnyAncestor(hasTestTag(JSON_VIEW))).performScrollToIndex(3)
        waitForIdle()
        onNodeWithTag(jsonRow("/x")).assertDoesNotExist()
        search = "needle"
        waitForIdle()
        onNodeWithTag(jsonRow("/x/needle")).assertIsDisplayed()
    }

    /**
     * A text that is not JSON is looked in as it is, under its note: the view goes to the first of its lines that
     * has what is looked for, and that line is the first on the screen. The text's own first line is gone to as any.
     */
    @Test
    fun a_search_goes_to_a_line_of_a_text_that_is_not_json() = runComposeUiTest {
        var search by mutableStateOf("")
        val text = (listOf("first line") + List(NEEDLE_AT - 2) { "line $it" } + "needle here" + List(60) { "tail $it" })
            .joinToString("\n")
        setContent { TestTheme { JsonDoc(json = text, modifier = Modifier.height(200.dp), search = search) } }
        val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        val first = view.top + JSON_EDGE + JSON_OVER
        onNodeWithText("needle here").assertDoesNotExist()
        search = "needle"
        waitForIdle()
        assertEquals(first, onNodeWithText("needle here").getUnclippedBoundsInRoot().top, "what was found")
        assertEquals(listOf("needle"), marked("needle here"))
        search = "first"
        waitForIdle()
        assertEquals(first, onNodeWithText("first line").getUnclippedBoundsInRoot().top, "the text's first line")
        // What is found on the screen already is left where it is: here the second line of the screen.
        search = ""
        onNode(hasScrollAction() and hasAnyAncestor(hasTestTag(JSON_VIEW))).performScrollToIndex(NEEDLE_AT - 1)
        waitForIdle()
        search = "needle"
        waitForIdle()
        val second = onNodeWithText("needle here").getUnclippedBoundsInRoot().top
        assertEquals(first + JSON_LINE, second, "a line that was on the screen")
    }

    /**
     * A line that is found is left where it is while the whole of it is on the screen, to the pixel: a line whose
     * foot is the view's own, and a line whose top is the view's own, over the room the view leaves above its lines.
     */
    @Test
    fun a_search_leaves_a_line_that_ends_or_begins_where_the_view_does() = runComposeUiTest {
        var search by mutableStateOf("")
        // The view's edges, the room over the first line, and six lines: the bracket and the numbers up to four.
        val sixLines = JSON_EDGE * 2 + JSON_OVER + JSON_LINE * SIX
        setContent { TestTheme { JsonDoc(json = NUMBERS, modifier = Modifier.height(sixLines), search = search) } }
        val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        val list = onNode(hasScrollAction() and hasAnyAncestor(hasTestTag(JSON_VIEW)))
        assertEquals(view.bottom - JSON_EDGE, onNodeWithTag(jsonRow("/4")).getUnclippedBoundsInRoot().bottom)
        search = "4"
        waitForIdle()
        assertEquals(listOf("4"), marked("4,"))
        assertEquals(view.top + JSON_EDGE + JSON_OVER, onNodeWithTag(jsonRow("root")).getUnclippedBoundsInRoot().top)
        search = ""
        // Scrolled by a line and by the room over the lines: the second line begins where the view does.
        val up = with(density) { (JSON_LINE + JSON_OVER).toPx() }
        list.performSemanticsAction(SemanticsActions.ScrollBy) { assertTrue(it(0f, up)) }
        waitForIdle()
        assertEquals(view.top + JSON_EDGE, onNodeWithTag(jsonRow("/0")).getUnclippedBoundsInRoot().top)
        search = "0"
        waitForIdle()
        assertEquals(listOf("0"), marked("0,"))
        assertEquals(view.top + JSON_EDGE, onNodeWithTag(jsonRow("/0")).getUnclippedBoundsInRoot().top)
    }

    /** With the caller's state the view marks what is found and opens nothing: the caller opens, with the paths. */
    @Test
    fun with_the_caller_s_state_a_search_marks_and_the_caller_opens() = runComposeUiTest {
        var open by mutableStateOf(setOf(""))
        setContent {
            TestTheme {
                PantrixJsonView(
                    json = JSON_PERSON,
                    expanded = open,
                    onExpandedChange = { open = it },
                    search = "london",
                    tagKey = "doc"
                )
            }
        }
        onNodeWithTag(jsonRow("/address/city")).assertDoesNotExist()
        open = open + jsonViewSearchPaths(JSON_PERSON, "london")
        waitForIdle()
        assertEquals(setOf("", "/address"), open)
        assertEquals(listOf("London"), marked("\"city\": \"London\","))
    }

    /**
     * Lines that carry numbers leave the numbers' room before everything else of them: as wide as the widest number
     * the document has, and a level's indent after it. A document of a hundred lines leaves a digit more than one of
     * ten.
     */
    @Test
    fun a_line_s_number_stands_before_everything_else_of_the_line() = runComposeUiTest {
        var numbered by mutableStateOf(false)
        var json by mutableStateOf(JSON_PERSON)
        setContent { TestTheme { Box(Modifier.width(300.dp)) { JsonDoc(json = json, lineNumbers = numbered) } } }

        fun chevron(): Dp = jsonChevronOf("root").left - onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot().left
        val plain = chevron()
        assertEquals(JSON_EDGE + JSON_SIDE, plain)
        val ofALine = hiddenFromScreenReaders and hasAnyAncestor(hasTestTag(jsonRow("/id")))
        assertEquals(0, onAllNodes(ofALine, true).fetchSemanticsNodes().size, "a line that carries no number has one")
        numbered = true
        waitForIdle()
        val two = chevron() - plain
        assertTrue(two > JSON_INDENT + 10.dp, "the room of two digits and an indent is $two")
        // The number is passed over by a screen reader, with the chevron and the line's own words.
        val passedOver = onAllNodes(hiddenFromScreenReaders and hasAnyAncestor(hasTestTag(jsonRow("root"))), true)
        assertEquals(3, passedOver.fetchSemanticsNodes().size, "the words, the chevron and the number")
        val number = onAllNodes(hiddenFromScreenReaders and hasAnyAncestor(hasTestTag(jsonRow("/id"))), true)
        assertEquals(1, number.fetchSemanticsNodes().size, "the number of a line that holds one value")
        val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        val digits = number[0].getUnclippedBoundsInRoot()
        assertTrue(digits.left >= view.left + JSON_EDGE + JSON_SIDE, "the number starts inside the view")
        assertEquals(view.left + plain + two - JSON_INDENT, digits.right, "a number ends where its room does")
        val line = onNodeWithTag(jsonRow("/id")).getUnclippedBoundsInRoot()
        assertEquals(line.top + JSON_LINE_ROOM, digits.top, "a number stands on its line's first line of words")
        json = List(120) { it }.joinToString(prefix = "[", postfix = "]", separator = ",")
        waitForIdle()
        val three = chevron() - plain
        // Each room is cut to whole pixels, so a digit of the one is a digit of the other to within a pixel.
        val digit = (two - JSON_INDENT) / 2
        val apart = ((three - JSON_INDENT) / 3 - digit).value
        assertTrue(apart > -1f && apart < 1f, "a digit of two is $digit, and three digits are ${three - JSON_INDENT}")
        assertTrue(three > two + digit / 2, "a third digit leaves no more room: $two and $three")
    }

    /**
     * With soft wrap off a value stays on one line however long it is, the view keeps the width it was given, and
     * the document scrolls sideways under a finger. A short line is then as wide as the longest: a pointer's mark
     * reaches as far on it.
     */
    @Test
    fun with_soft_wrap_off_no_line_goes_on_under_itself_and_the_document_scrolls_sideways() = runComposeUiTest {
        val long = "word ".repeat(40).trim()
        val json = """{"a":["$long"],"b":1}"""
        setContent { TestTheme { Box(Modifier.width(240.dp)) { JsonDoc(json = json, softWrap = false) } } }
        val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        assertEquals(240.dp, view.width)
        val words = onNodeWithText("\"$long\"", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertEquals(JSON_TEXT_LINE, words.height, "the long value is on one line")
        assertTrue(words.width > 1000.dp, "the long value is ${words.width} wide")
        val longest = onNodeWithTag(jsonRow("/a/0")).getUnclippedBoundsInRoot()
        val short = onNodeWithTag(jsonRow("/b")).getUnclippedBoundsInRoot()
        assertEquals(longest.width, short.width, "a short line is as wide as the longest")
        assertEquals(JSON_LINE, short.height)
        onNodeWithTag(JSON_VIEW).performTouchInput {
            swipe(start = Offset(width * 0.8f, centerY), end = Offset(width * 0.2f, centerY))
        }
        waitForIdle()
        val moved = onNodeWithText("\"$long\"", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue(moved.left < words.left, "the long value is at ${moved.left}, and was at ${words.left}")
        assertEquals(view, onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot(), "the view itself stays")
        // A finger that starts on the strip of the bar at the view's side moves the document as any other does.
        onNodeWithTag(JSON_VIEW).performTouchInput {
            swipe(start = Offset(right - 4f, centerY), end = Offset(width * 0.5f, centerY))
        }
        waitForIdle()
        val further = onNodeWithText("\"$long\"", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue(further.left < moved.left, "the long value is at ${further.left}, and was at ${moved.left}")
    }

    /** A line that does not wrap is not held back at half the view's width: it has all the width it wants. */
    @Test
    fun with_soft_wrap_off_a_deep_line_is_set_in_by_its_whole_indent() = runComposeUiTest {
        val levels = 12
        val json = "[".repeat(levels) + "1" + "]".repeat(levels)
        var wraps by mutableStateOf(false)
        setContent { TestTheme { Box(Modifier.width(240.dp)) { JsonDoc(json = json, softWrap = wraps) } } }
        val deepest = "/0".repeat(levels - 1)
        val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        val free = jsonChevronOf(deepest).left
        assertEquals(view.left + JSON_EDGE + JSON_SIDE + JSON_INDENT * (levels - 1), free)
        wraps = true
        waitForIdle()
        assertTrue(jsonChevronOf(deepest).left < free, "a line that wraps is held back")
    }

    /**
     * A line is set in by no more than half the room it has, and the numbers' room is no part of that room: a line
     * too deep for the view starts half way between the numbers and the view's other side.
     */
    @Test
    fun a_deep_line_that_carries_a_number_is_set_in_by_half_of_what_the_numbers_leave() = runComposeUiTest {
        val levels = 12
        val json = "[".repeat(levels) + "1" + "]".repeat(levels)
        setContent { TestTheme { Box(Modifier.width(240.dp)) { JsonDoc(json = json, lineNumbers = true) } } }
        val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        val first = jsonChevronOf("root").left
        val numbers = first - view.left - JSON_EDGE - JSON_SIDE
        val room = view.width - (JSON_EDGE + JSON_SIDE) * 2 - numbers
        val deepest = jsonChevronOf("/0".repeat(levels - 1)).left
        val apart = (deepest - first - room / 2).value
        assertTrue(apart > -1f && apart < 1f, "the deepest line is $deepest, the first $first, the room $room")
    }

    /**
     * With soft wrap off a document of short lines still reaches from side to side of the view, where a pointer's
     * mark and a ring are drawn; each line stands where it does in a view that wraps.
     */
    @Test
    fun with_soft_wrap_off_short_lines_are_as_wide_as_the_view() = runComposeUiTest {
        setContent { TestTheme { Box(Modifier.width(240.dp)) { JsonDoc(json = """{"a":1}""", softWrap = false) } } }
        val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        val line = onNodeWithTag(jsonRow("/a")).getUnclippedBoundsInRoot()
        assertEquals(view.left + JSON_EDGE, line.left)
        assertEquals(view.width - JSON_EDGE * 2, line.width)
        assertEquals(view.top + JSON_EDGE + JSON_OVER + JSON_LINE, line.top)
    }

    /**
     * In a view that is made narrower the short lines are as wide as the view is now, and there is nothing to scroll
     * sideways across: how wide the lines were in the wider view is nothing they keep.
     */
    @Test
    fun with_soft_wrap_off_short_lines_follow_a_view_that_is_made_narrower() = runComposeUiTest {
        var width by mutableStateOf(400.dp)
        setContent { TestTheme { Box(Modifier.width(width)) { JsonDoc(json = """{"a":1}""", softWrap = false) } } }
        listOf(400.dp, 240.dp, 320.dp).forEach { given ->
            width = given
            waitForIdle()
            assertEquals(given - JSON_EDGE * 2, onNodeWithTag(jsonRow("/a")).getUnclippedBoundsInRoot().width)
        }
    }

    /**
     * The document is as wide as its widest line was, while its lines are scrolled out and in; a line that is
     * folded away is no part of that any more. With the long value folded the lines are as wide as the view again,
     * and there is nothing to scroll sideways across.
     */
    @Test
    fun with_soft_wrap_off_a_folded_line_no_longer_widens_the_document() = runComposeUiTest {
        val json = """{"wide":{"a":"$LONG_WORDS"},"b":1}"""
        setContent { TestTheme { Box(Modifier.width(240.dp)) { JsonDoc(json = json, softWrap = false) } } }
        val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        val wide = onNodeWithTag(jsonRow("/b")).getUnclippedBoundsInRoot().width
        assertTrue(wide > view.width * 2, "the short line is $wide wide beside the long one")
        onNodeWithTag(jsonRow("/wide")).performSemanticsAction(SemanticsActions.Collapse)
        waitForIdle()
        assertEquals(view.width - JSON_EDGE * 2, onNodeWithTag(jsonRow("/b")).getUnclippedBoundsInRoot().width)
        // Unfolded, the document is as wide as the long value again.
        onNodeWithTag(jsonRow("/wide")).performSemanticsAction(SemanticsActions.Expand)
        waitForIdle()
        assertEquals(wide, onNodeWithTag(jsonRow("/b")).getUnclippedBoundsInRoot().width)
    }

    /** The same in a view that begins folded: the long value widens the document while it is open, and no longer. */
    @Test
    fun with_soft_wrap_off_a_value_unfolded_and_folded_again_leaves_the_document_as_it_was() = runComposeUiTest {
        val json = """{"wide":{"a":"$LONG_WORDS"},"b":1}"""
        setContent {
            TestTheme { Box(Modifier.width(240.dp)) { JsonDoc(json = json, depth = 1, softWrap = false) } }
        }
        val narrow = onNodeWithTag(jsonRow("/b")).getUnclippedBoundsInRoot().width
        onNodeWithTag(jsonRow("/wide")).performSemanticsAction(SemanticsActions.Expand)
        waitForIdle()
        val wide = onNodeWithTag(jsonRow("/b")).getUnclippedBoundsInRoot().width
        assertTrue(wide > narrow * 2, "the short line is $wide wide beside the long one, and was $narrow")
        onNodeWithTag(jsonRow("/wide")).performSemanticsAction(SemanticsActions.Collapse)
        waitForIdle()
        assertEquals(narrow, onNodeWithTag(jsonRow("/b")).getUnclippedBoundsInRoot().width)
    }

    /**
     * The document stays as wide as its widest line was when that line is scrolled off the screen. It does so after
     * a fold too: a value that did not hold the widest line is folded away, the document is as wide as before, and
     * it is still that wide with the widest line scrolled away.
     */
    @Test
    fun with_soft_wrap_off_the_document_keeps_its_width_with_its_widest_line_scrolled_away() = runComposeUiTest {
        val numbers = List(60) { "\"n$it\":$it" }.joinToString(",")
        val json = """{"wide":"$LONG_WORDS","small":{"a":1},$numbers}"""
        setContent {
            TestTheme {
                Box(Modifier.width(240.dp)) {
                    JsonDoc(json = json, modifier = Modifier.height(200.dp), softWrap = false)
                }
            }
        }
        val list = onNode(hasScrollAction() and hasAnyAncestor(hasTestTag(JSON_VIEW)))
        val wide = onNodeWithTag(jsonRow("/small")).getUnclippedBoundsInRoot().width
        assertTrue(wide > 480.dp, "a short line is $wide wide beside the long one")
        list.performScrollToIndex(FAR_DOWN)
        waitForIdle()
        onNodeWithTag(jsonRow("/wide")).assertDoesNotExist()
        assertEquals(wide, onNodeWithTag(jsonRow("/n30")).getUnclippedBoundsInRoot().width)
        list.performScrollToIndex(0)
        waitForIdle()
        onNodeWithTag(jsonRow("/small")).performSemanticsAction(SemanticsActions.Collapse)
        waitForIdle()
        assertEquals(wide, onNodeWithTag(jsonRow("/small")).getUnclippedBoundsInRoot().width)
        list.performScrollToIndex(FAR_DOWN)
        waitForIdle()
        onNodeWithTag(jsonRow("/wide")).assertDoesNotExist()
        assertEquals(wide, onNodeWithTag(jsonRow("/n30")).getUnclippedBoundsInRoot().width)
    }

    /**
     * The first line ends before the button in the view's corner: by the button's room less the view's own side,
     * and by nothing where the side is wider than that room. Read where lines do not wrap, where a line is as wide
     * as what it holds.
     */
    @Test
    fun the_first_line_leaves_the_button_what_the_view_s_side_does_not() = runComposeUiTest {
        var side by mutableStateOf(JSON_SIDE)
        setContent {
            TestTheme {
                Box(Modifier.width(240.dp)) {
                    JsonDoc(json = "\"$LONG_WORDS\"", softWrap = false, style = JsonViewStyle(horizontalPadding = side))
                }
            }
        }
        // The button, the room between it and the edge, and the room between it and the line.
        val button = COPY_SIZE + COPY_INSET * 2
        listOf(JSON_SIDE to button - JSON_SIDE, 40.dp to 0.dp, button to 0.dp).forEach { (given, room) ->
            side = given
            waitForIdle()
            val words = onNodeWithText("\"$LONG_WORDS\"", useUnmergedTree = true).getUnclippedBoundsInRoot()
            val line = onNodeWithTag(jsonRow("root")).getUnclippedBoundsInRoot()
            assertEquals(given * 2 + JSON_CHEVRON + JSON_GAP + words.width + room, line.width, "with a side of $given")
        }
    }

    /**
     * The button in the view's corner puts the document on the clipboard, tells the caller that it did, and says so
     * itself for a moment: to the eye by a tick, and to a screen reader in the theme's words.
     */
    @Test
    fun the_button_copies_the_document_and_says_that_it_did() = runComposeUiTest {
        val clipboard = CountingClipboard()
        val heard = mutableListOf<Boolean>()
        var locale by mutableStateOf(PantrixLocale.English)
        setContent { TestTheme(locale = locale) { OnA(clipboard) { JsonDoc(onCopy = { heard += it }) } } }
        onNodeWithTag(JSON_COPY).assertContentDescriptionEquals("Copy")
        assertEquals(null, liveRegionOf(JSON_COPY))
        // The clock is driven by hand from here: left to itself it runs on to the end of the moment.
        mainClock.autoAdvance = false
        onNodeWithTag(JSON_COPY).performClick()
        advanceTimeBy(A_MOMENT)
        assertEquals(1, clipboard.writes)
        assertEquals(listOf(true), heard)
        onNodeWithTag(JSON_COPY).assertContentDescriptionEquals("Copied")
        assertEquals(LiveRegionMode.Polite, liveRegionOf(JSON_COPY))
        locale = PantrixLocale.Turkish
        advanceTimeBy(A_MOMENT)
        onNodeWithTag(JSON_COPY).assertContentDescriptionEquals("Kopyalandı")
        advanceTimeBy(COPIED_MILLIS - A_MOMENT * 4)
        onNodeWithTag(JSON_COPY).assertContentDescriptionEquals("Kopyalandı")
        advanceTimeBy(A_MOMENT * 4)
        onNodeWithTag(JSON_COPY).assertContentDescriptionEquals("Kopyala")
        assertEquals(null, liveRegionOf(JSON_COPY))
    }

    /** A second copy while the button still says the first starts its moment again: the button says it as long. */
    @Test
    fun a_second_copy_starts_the_button_s_moment_again() = runComposeUiTest {
        val clipboard = CountingClipboard()
        setContent { TestTheme { OnA(clipboard) { JsonDoc() } } }
        mainClock.autoAdvance = false
        onNodeWithTag(JSON_COPY).performSemanticsAction(SemanticsActions.OnClick)
        advanceTimeBy(COPIED_MILLIS - A_MOMENT * 2)
        onNodeWithTag(JSON_COPY).assertContentDescriptionEquals("Copied")
        onNodeWithTag(JSON_COPY).performSemanticsAction(SemanticsActions.OnClick)
        advanceTimeBy(COPIED_MILLIS - A_MOMENT * 2)
        assertEquals(2, clipboard.writes)
        onNodeWithTag(JSON_COPY).assertContentDescriptionEquals("Copied")
        // The button had its own name for two moments between the two copies.
        advanceTimeBy(A_MOMENT * 5)
        onNodeWithTag(JSON_COPY).assertContentDescriptionEquals("Copy")
    }

    /**
     * Where the system shows every copy itself, as Android does from 13 on, the button still shows that it copied
     * and does not say it to a screen reader a second time.
     */
    @Test
    fun where_the_system_shows_a_copy_the_button_does_not_say_it_again() = runComposeUiTest {
        val clipboard = CountingClipboard()
        setContent {
            TestTheme { OnA(clipboard, ClipboardTraits(announcedBySystem = true)) { JsonDoc() } }
        }
        mainClock.autoAdvance = false
        onNodeWithTag(JSON_COPY).performSemanticsAction(SemanticsActions.OnClick)
        advanceTimeBy(A_MOMENT)
        assertEquals(1, clipboard.writes)
        onNodeWithTag(JSON_COPY).assertContentDescriptionEquals("Copied")
        assertEquals(null, liveRegionOf(JSON_COPY))
    }

    /**
     * Where there is no clipboard to write to, or the platform refuses, the caller hears that nothing was copied and
     * the button says nothing: a tick would be a lie.
     */
    @Test
    fun a_copy_that_does_not_get_there_is_told_and_not_ticked() = runComposeUiTest {
        val clipboard = CountingClipboard()
        val heard = mutableListOf<Boolean>()
        var traits by mutableStateOf(ClipboardTraits(writable = false))
        setContent { TestTheme { OnA(clipboard, traits) { JsonDoc(onCopy = { heard += it }) } } }
        onNodeWithTag(JSON_COPY).performClick()
        waitForIdle()
        assertEquals(0, clipboard.writes, "a clipboard that cannot be written to was written to")
        assertEquals(listOf(false), heard)
        onNodeWithTag(JSON_COPY).assertContentDescriptionEquals("Copy")
        traits = ClipboardTraits()
        clipboard.refuses = true
        waitForIdle()
        onNodeWithTag(JSON_COPY).performClick()
        waitForIdle()
        assertEquals(listOf(false, false), heard, "a clipboard that refused")
        onNodeWithTag(JSON_COPY).assertContentDescriptionEquals("Copy")
    }

    /** A view that was not asked for the button has none, and its first line has all its width. */
    @Test
    fun a_view_that_is_not_copyable_has_no_button() = runComposeUiTest {
        var copyable by mutableStateOf(false)
        val long = "word ".repeat(30).trim()
        setContent { TestTheme { Box(Modifier.width(240.dp)) { JsonDoc(json = "\"$long\"", copyable = copyable) } } }
        onNodeWithTag(JSON_COPY).assertDoesNotExist()
        val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        val words = onNodeWithText("\"$long\"", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue(words.right > view.right - JSON_EDGE - JSON_SIDE - 20.dp, "the first line ends at ${words.right}")
        copyable = true
        waitForIdle()
        // The button stands in the corner, over the end of the first line, and the line ends before it.
        val button = onNodeWithTag(JSON_COPY).assertIsDisplayed().getUnclippedBoundsInRoot()
        assertEquals(COPY_SIZE to COPY_SIZE, button.width to button.height)
        assertEquals(view.right - JSON_EDGE - COPY_INSET, button.right)
        assertEquals(view.top + JSON_EDGE + COPY_INSET, button.top)
        val shorter = onNodeWithText("\"$long\"", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val ends = "the first line ends at ${shorter.right}, and the button is $button"
        assertTrue(shorter.right <= button.left - COPY_INSET, ends)
        assertTrue(shorter.height > words.height || shorter.width < words.width, "the first line gave no room")
    }

    /** A copy is reported with whether it got there, and nothing of the document. */
    @Test
    fun a_copy_is_reported_with_whether_it_got_there() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val clipboard = CountingClipboard()
        setContent { TestTheme(analytics = analytics) { OnA(clipboard) { JsonDoc() } } }
        onNodeWithTag(JSON_COPY).performClick()
        waitForIdle()
        clipboard.refuses = true
        onNodeWithTag(JSON_COPY).performClick()
        waitForIdle()
        assertEquals(
            listOf(
                Told("JsonView", "copy", JSON_VIEW, mapOf("copied" to "true")),
                Told("JsonView", "copy", JSON_VIEW, mapOf("copied" to "false"))
            ),
            analytics.events.map { Told(it.component, it.action, it.testTag, it.props) }
        )
    }

    /** A mouse drags the bar at the view's side, and the document goes with it. */
    @Test
    fun a_mouse_drags_the_bar_at_the_view_s_side() = runComposeUiTest {
        setContent {
            TestTheme { JsonDoc(json = NUMBERS, modifier = Modifier.height(200.dp)) }
        }
        onNodeWithTag(jsonRow("/0")).assertIsDisplayed()
        onNodeWithTag(JSON_VIEW).performMouseInput {
            moveTo(Offset(width - 6f, 60f))
            press()
            moveBy(Offset(0f, 60f))
            release()
        }
        waitForIdle()
        onNodeWithTag(jsonRow("/0")).assertDoesNotExist()
        // A press on the bar's strip is the bar's alone: the line under it was not pressed.
        onNodeWithTag(jsonRow("root")).assertDoesNotExist()
    }

    /**
     * A mouse that presses the bar's strip and lets go has pressed the bar and nothing under it: the line that folds
     * there stays open. The same press beside the strip folds it.
     */
    @Test
    fun a_press_on_the_bar_s_strip_does_not_reach_the_line_under_it() = runComposeUiTest {
        val json = List(60) { "[$it]" }.joinToString(prefix = "[", postfix = "]", separator = ",")
        setContent {
            TestTheme { JsonDoc(json = json, modifier = Modifier.height(200.dp)) }
        }
        val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        val line = onNodeWithTag(jsonRow("/1")).getUnclippedBoundsInRoot()
        val middle = (line.top + line.bottom) / 2 - view.top
        onNodeWithTag(JSON_VIEW).performMouseInput {
            moveTo(Offset(width - 6f, middle.toPx()))
            press()
            release()
        }
        waitForIdle()
        onNodeWithTag(jsonRow("/1/0")).assertIsDisplayed()
        onNodeWithTag(JSON_VIEW).performMouseInput {
            moveTo(Offset(width - 40f, middle.toPx()))
            press()
            release()
        }
        waitForIdle()
        onNodeWithTag(jsonRow("/1/0")).assertDoesNotExist()
    }

    /**
     * The button shows the mark of a copy at rest and a tick for the moment after one: each is the library's own
     * icon, drawn here beside the view to be compared with.
     */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun the_button_shows_a_tick_for_the_moment_after_a_copy() = runComposeUiTest {
        val clipboard = CountingClipboard()
        setContent {
            TestTheme {
                OnA(clipboard) {
                    Column {
                        JsonDoc()
                        Reference(PantrixIcons.Copy, "copy")
                        Reference(PantrixIcons.Check, "tick")
                    }
                }
            }
        }
        assertSameMark(markOf("copy"), markOnTheButton(), "the button at rest")
        mainClock.autoAdvance = false
        // Pressed as a screen reader presses it: a pointer would leave its own mark over the button's.
        onNodeWithTag(JSON_COPY).performSemanticsAction(SemanticsActions.OnClick)
        advanceTimeBy(A_MOMENT)
        assertSameMark(markOf("tick"), markOnTheButton(), "the button after a copy")
        advanceTimeBy(COPIED_MILLIS)
        assertSameMark(markOf("copy"), markOnTheButton(), "the button when the moment has passed")
        // A copy that did not get there shows no tick.
        clipboard.refuses = true
        onNodeWithTag(JSON_COPY).performSemanticsAction(SemanticsActions.OnClick)
        advanceTimeBy(A_MOMENT)
        assertSameMark(markOf("copy"), markOnTheButton(), "the button after a copy that was refused")
    }

    /** A mouse drags the bar along the view's foot, and the document goes sideways with it, and further. */
    @Test
    fun a_mouse_drags_the_bar_along_the_view_s_foot() = runComposeUiTest {
        val json = """{"a":"$LONG_WORDS"}"""
        setContent {
            TestTheme {
                Box(Modifier.width(240.dp)) { JsonDoc(json = json, softWrap = false) }
            }
        }

        val written = "\"a\": \"$LONG_WORDS\""

        fun words(): Dp = onNodeWithText(written, useUnmergedTree = true).getUnclippedBoundsInRoot().left
        val before = words()
        val line = onNodeWithTag(jsonRow("/a")).getUnclippedBoundsInRoot().top
        onNodeWithTag(JSON_VIEW).performMouseInput {
            moveTo(Offset(20f, height - 6f))
            press()
            moveBy(Offset(DRAG, 0f))
            release()
        }
        waitForIdle()
        // The thumb is a small share of its track: the document moves many times as far as the mouse.
        assertTrue(before - words() > DRAG.dp * 2, "the long value was at $before and is at ${words()}")
        assertEquals(line, onNodeWithTag(jsonRow("/a")).getUnclippedBoundsInRoot().top, "the document moved down")
    }

    /**
     * The bar is drawn over the lines and takes nothing from them: a finger put on the view's edge scrolls the
     * document, and a wheel turned there does too.
     */
    @Test
    fun a_finger_and_a_wheel_on_the_bar_s_strip_scroll_the_document() = runComposeUiTest {
        setContent {
            TestTheme { JsonDoc(json = NUMBERS, modifier = Modifier.height(200.dp)) }
        }
        val before = onNodeWithTag(jsonRow("/3")).getUnclippedBoundsInRoot().top
        onNodeWithTag(JSON_VIEW).performTouchInput { swipeUp(startY = bottom - 10f, endY = bottom - 60f) }
        waitForIdle()
        val byFinger = topOf("/3")
        assertTrue(byFinger == null || byFinger < before, "a finger in the middle moved the fourth line to $byFinger")
        onNodeWithTag(JSON_VIEW).performTouchInput {
            swipe(start = Offset(right - 4f, bottom - 10f), end = Offset(right - 4f, bottom - 60f))
        }
        waitForIdle()
        // How far it moves is the platform's: iOS keeps its touch slop of each swipe, and a line just past the top
        // may stay built, unplaced, so the line that moved is looked at rather than the one that went.
        val byStrip = topOf("/3")?.takeIf { it.isSpecified }
        assertTrue(
            byFinger == null || byStrip == null || byStrip < byFinger,
            "a finger on the strip moved the fourth line from $byFinger to $byStrip"
        )
        val at = topOf("/8")
        // The clock is moved by hand from here: in a browser a test that waits to be idle after a wheel never is.
        mainClock.autoAdvance = false
        onNodeWithTag(JSON_VIEW).performMouseInput {
            moveTo(Offset(width - 4f, 100f))
            scroll(WHEEL)
        }
        advanceTimeBy(A_MOMENT)
        val byWheel = topOf("/8")
        val moved = at != null && (byWheel == null || byWheel < at)
        assertTrue(moved, "a wheel on the strip moved the ninth line from $at to $byWheel")
    }

    /**
     * A page whose clipboard is [clipboard], with [traits] for it: a clipboard that can be written to unless a test
     * says otherwise, whatever the machine the tests run on has. It stands inside the test theme, whose own clipboard
     * it takes the place of.
     */
    @Composable
    private fun OnA(
        clipboard: Clipboard,
        traits: ClipboardTraits = ClipboardTraits(),
        content: @Composable () -> Unit
    ) {
        CompositionLocalProvider(
            LocalClipboard provides clipboard,
            LocalClipboardTraits provides traits,
            content = content
        )
    }

    /** An icon as the button draws its mark: as large, in the same colour, on the same fill. */
    @Composable
    private fun Reference(
        icon: ImageVector,
        tag: String
    ) {
        Box(Modifier.testTag(tag).background(PantrixTheme.colors.surface)) {
            PantrixIcon(
                imageVector = icon,
                contentDescription = null,
                size = JSON_CHEVRON,
                tint = PantrixTheme.colors.textSecondary
            )
        }
    }

    /** The pixels of the icon tagged [tag]. */
    private fun ComposeUiTest.markOf(tag: String): List<Color> = onNodeWithTag(tag).captureToImage().toPixelMap().all()

    /** The pixels of the button's mark: the middle of the button, as large as an icon. */
    private fun ComposeUiTest.markOnTheButton(): List<Color> {
        val button = onNodeWithTag(JSON_COPY).captureToImage().toPixelMap()
        val mark = with(density) { JSON_CHEVRON.roundToPx() }
        val from = (button.width - mark) / 2
        return (from until from + mark).flatMap { y -> (from until from + mark).map { x -> button[x, y] } }
    }

    /** [actual] is the mark [expected] is, pixel by pixel: Android's edges may be a step of a colour apart. */
    private fun assertSameMark(
        expected: List<Color>,
        actual: List<Color>,
        message: String
    ) {
        val same = expected.size == actual.size && expected.zip(actual).all { (one, other) -> one.isCloseTo(other) }
        assertTrue(same, message)
    }

    private fun PixelMap.all(): List<Color> = (0 until height).flatMap { y -> (0 until width).map { x -> this[x, y] } }

    /** Where the line of the value at [path] starts, or null when it is not built. */
    private fun ComposeUiTest.topOf(path: String): Dp? =
        runCatching { onNodeWithTag(jsonRow(path)).getUnclippedBoundsInRoot().top }.getOrNull()

    private fun ComposeUiTest.liveRegionOf(tag: String): LiveRegionMode? =
        onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.LiveRegion)

    /**
     * The letters of [line] that are marked as found, each run of them: read from the text the line is drawn from,
     * where a mark is the fill behind the letters. Every mark is the theme's, fill and letters.
     */
    private fun ComposeUiTest.marked(line: String): List<String> {
        val text = onNodeWithText(line, useUnmergedTree = true).textLayout().layoutInput.text
        val marks = text.spanStyles.filter { it.item.background.isSpecified }
        val warning = PantrixColors.Light.warning
        marks.forEach { mark ->
            val drawn = mark.item.background to mark.item.color
            assertEquals(warning.container to warning.onContainer, drawn, "a mark of $line")
        }
        return marks.map { text.text.substring(it.start, it.end) }
    }

    /** A clipboard that counts what is put on it, and can refuse. What a clip holds is each platform's to read. */
    private class CountingClipboard : Clipboard {
        var writes = 0
        var refuses = false

        override suspend fun getClipEntry(): ClipEntry? = null

        override suspend fun setClipEntry(clipEntry: ClipEntry?) {
            check(!refuses) { "the clipboard refused" }
            writes++
        }
    }

    private companion object {
        /** An array of numbers, a number to a line: far more lines than a window shows. */
        val NUMBERS = List(200) { it }.joinToString(prefix = "[", postfix = "]", separator = ",")

        /** Where the line that is looked for stands in a list of a note and the lines of a text: its place there. */
        const val NEEDLE_AT = 62

        /** A value far too long for any view of the tests. */
        val LONG_WORDS = "word ".repeat(40).trim()

        /** A line far enough down a document of some sixty lines for its first lines to be off the screen. */
        const val FAR_DOWN = 30

        /** How many lines a view shows that is made as tall as six of them. */
        const val SIX = 6

        /** How far a mouse drags a bar, in pixels. */
        const val DRAG = 40f

        val COPY_SIZE = 28.dp
        val COPY_INSET = 4.dp
        const val COPIED_MILLIS = 2000L

        /** Long enough for a press to be taken and what it changed to be drawn. */
        const val A_MOMENT = 100L

        /** A wheel turned towards the reader by a few notches: tens of pixels on a desktop, a few in a browser. */
        const val WHEEL = 5f
    }
}
