package com.pantrixui.android.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.data.jsonview.JsonViewStyle
import com.pantrixui.android.components.data.jsonview.PantrixJsonView
import com.pantrixui.android.components.data.jsonview.jsonViewPaths
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A JSON view: a text set out a value to a line, whose objects and arrays fold behind their first line by a press
 * and a screen reader's action; what is open is the view's own or its caller's; it scrolls in a height it is given
 * and is as tall as its lines without one; and a text that is not JSON is shown as it is, under a note.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every behaviour of the view: its document, its folding, its lines and what it says.
class JsonViewTest {
    @Test
    fun an_open_document_shows_a_value_to_a_line_one_under_another() = runComposeUiTest {
        setContent { TestTheme { JsonDoc() } }
        val tops = PERSON_ROWS.map { tag -> onNodeWithTag(tag).assertIsDisplayed().getUnclippedBoundsInRoot().top }
        assertEquals(tops.sorted(), tops, "the lines from the first to the last")
        assertEquals(tops.size, tops.toSet().size, "two lines stand at one height")
        // A line that holds one value, and one that closes a value, are read as they are written.
        PERSON_WORDS.forEach { (tag, words) ->
            val said = onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)
            assertEquals(listOf(words), said?.map { it.text }, "what $tag says")
        }
    }

    /**
     * A view given its text and nothing else is open to its last level, wraps its lines, carries no numbers and has
     * the button that copies: the view that keeps what is open by itself, and the one whose caller does.
     */
    @Test
    fun a_view_given_only_its_text_wraps_its_lines_carries_no_numbers_and_has_the_button() = runComposeUiTest {
        val long = "word ".repeat(40).trim()
        val json = """{"long":"$long","in":{"deep":[1]}}"""
        var byTheCaller by mutableStateOf(false)
        setContent {
            TestTheme {
                Box(Modifier.width(240.dp)) {
                    if (byTheCaller) {
                        val open = remember { jsonViewPaths(json) }
                        PantrixJsonView(json = json, expanded = open, onExpandedChange = {}, tagKey = "doc")
                    } else {
                        PantrixJsonView(json = json, tagKey = "doc")
                    }
                }
            }
        }
        listOf(false, true).forEach { held ->
            byTheCaller = held
            waitForIdle()
            val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
            val words = onNodeWithText("\"long\": \"$long\",", useUnmergedTree = true).getUnclippedBoundsInRoot()
            assertTrue(words.height > JSON_TEXT_LINE, "the long value does not go on under itself: $words")
            assertTrue(words.right <= view.right - JSON_EDGE - JSON_SIDE, "the long value runs past the view: $words")
            assertEquals(view.left + JSON_EDGE + JSON_SIDE, jsonChevronOf("root").left, "room was left for numbers")
            onNodeWithTag(JSON_COPY).assertIsDisplayed()
            onNodeWithTag(jsonRow("/in/deep/0")).assertIsDisplayed()
        }
    }

    /** The view keeps what is open by itself: all of it at first, and then what its reader folds and unfolds. */
    @Test
    fun a_press_folds_what_a_line_opens_and_a_second_one_unfolds_it() = runComposeUiTest {
        setContent { TestTheme { JsonDoc() } }
        onNodeWithTag(jsonRow("/tags")).performClick()
        val held = listOf(jsonRow("/tags/0"), jsonRow("/tags/1"), jsonEnd("/tags"))
        held.forEach { onNodeWithTag(it).assertDoesNotExist() }
        onNodeWithText("\"a\",").assertDoesNotExist()
        onNodeWithTag(jsonRow("/address/city")).assertIsDisplayed()
        onNodeWithTag(jsonRow("/tags")).performClick()
        held.forEach { onNodeWithTag(it).assertIsDisplayed() }
    }

    @Test
    fun the_document_s_own_value_folds_to_one_line() = runComposeUiTest {
        setContent { TestTheme { JsonDoc() } }
        val open = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot().height
        onNodeWithTag(jsonRow("root")).performClick()
        listOf(jsonRow("/id"), jsonRow("/tags"), jsonEnd("root")).forEach { onNodeWithTag(it).assertDoesNotExist() }
        val folded = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot().height
        assertEquals(JSON_LINE + JSON_FRAME, folded, "the height of a view of one line")
        assertEquals(JSON_LINE * PERSON_ROWS.size + JSON_FRAME, open, "the height of the open view")
    }

    /** A depth is how many levels are open at first; none folds the document itself, and one shows what it holds. */
    @Test
    fun a_depth_says_how_many_levels_are_open_at_first() = runComposeUiTest {
        var depth by mutableStateOf(1)
        setContent { TestTheme { JsonDoc(depth = depth) } }
        onNodeWithTag(jsonRow("/id")).assertIsDisplayed()
        onNodeWithTag(jsonRow("/tags/0")).assertDoesNotExist()
        onNodeWithTag(jsonRow("/address/city")).assertDoesNotExist()
        onNodeWithTag(jsonRow("/tags")).assertContentDescriptionEquals("tags, Items: 2, Level 2")
        depth = 0
        waitForIdle()
        onNodeWithTag(jsonRow("/id")).assertDoesNotExist()
        onNodeWithTag(jsonRow("root")).assertContentDescriptionEquals("Items: 6, Level 1")
        depth = 2
        waitForIdle()
        onNodeWithTag(jsonRow("/tags/0")).assertIsDisplayed()
        onNodeWithTag(jsonRow("/address/city")).assertIsDisplayed()
    }

    /** A line the depth leaves folded opens by a press, and one it leaves open folds: the depth is where it starts. */
    @Test
    fun a_press_turns_a_line_from_what_the_depth_says() = runComposeUiTest {
        setContent { TestTheme { JsonDoc(depth = 1) } }
        onNodeWithTag(jsonRow("/tags")).performClick()
        onNodeWithTag(jsonRow("/tags/0")).assertIsDisplayed()
        onNodeWithTag(jsonRow("/address/city")).assertDoesNotExist()
        onNodeWithTag(jsonRow("/tags")).performClick()
        onNodeWithTag(jsonRow("/tags/0")).assertDoesNotExist()
    }

    /** Another depth is a new start: what the reader turned under the old one is forgotten. */
    @Test
    fun another_depth_starts_again_from_it() = runComposeUiTest {
        var depth by mutableStateOf(Int.MAX_VALUE)
        setContent { TestTheme { JsonDoc(depth = depth) } }
        onNodeWithTag(jsonRow("/tags")).performClick()
        onNodeWithTag(jsonRow("/tags/0")).assertDoesNotExist()
        depth = 2
        waitForIdle()
        onNodeWithTag(jsonRow("/tags/0")).assertIsDisplayed()
    }

    /** A view that is polled keeps its reader's place: what was folded stays folded in the text that comes next. */
    @Test
    fun what_the_reader_folded_stays_folded_while_the_text_changes() = runComposeUiTest {
        var json by mutableStateOf(JSON_PERSON)
        setContent { TestTheme { JsonDoc(json = json) } }
        onNodeWithTag(jsonRow("/tags")).performClick()
        json = """{"id":43,"tags":["x","y","z"],"more":[1]}"""
        waitForIdle()
        onNodeWithText("\"id\": 43,").assertIsDisplayed()
        onNodeWithTag(jsonRow("/tags/0")).assertDoesNotExist()
        onNodeWithTag(jsonRow("/tags")).assertContentDescriptionEquals("tags, Items: 3, Level 2")
        onNodeWithTag(jsonRow("/more/0")).assertIsDisplayed()
    }

    /** What the reader turned is saved with the screen: the view is there again as it was left. */
    @Test
    fun what_the_reader_folded_is_there_again_when_the_view_comes_back() = runComposeUiTest {
        var there by mutableStateOf(true)
        setContent {
            TestTheme {
                val kept = rememberSaveableStateHolder()
                if (there) kept.SaveableStateProvider("doc") { JsonDoc() }
            }
        }
        onNodeWithTag(jsonRow("/tags")).performClick()
        onNodeWithTag(jsonRow("/address")).performClick()
        there = false
        waitForIdle()
        onNodeWithTag(JSON_VIEW).assertDoesNotExist()
        there = true
        waitForIdle()
        onNodeWithTag(jsonRow("/id")).assertIsDisplayed()
        onNodeWithTag(jsonRow("/tags/0")).assertDoesNotExist()
        onNodeWithTag(jsonRow("/address/city")).assertDoesNotExist()
    }

    /** The state is the caller's: a press says which paths are to be open, and the view stays as it is told. */
    @Test
    fun with_the_caller_s_state_a_press_asks_and_changes_nothing_by_itself() = runComposeUiTest {
        val asked = mutableListOf<Set<String>>()
        var open by mutableStateOf(setOf("", "/address"))
        setContent { TestTheme { Held(open = open, onChange = { asked += it }) } }
        onNodeWithTag(jsonRow("/address/city")).assertIsDisplayed()
        onNodeWithTag(jsonRow("/tags/0")).assertDoesNotExist()
        onNodeWithTag(jsonRow("/tags")).performClick()
        assertEquals(listOf(setOf("", "/address", "/tags")), asked)
        onNodeWithTag(jsonRow("/tags/0")).assertDoesNotExist()
        onNodeWithTag(jsonRow("/address")).performClick()
        assertEquals(setOf(""), asked.last(), "a press on an open line")
        onNodeWithTag(jsonRow("/address/city")).assertIsDisplayed()
        open = setOf("", "/tags")
        waitForIdle()
        onNodeWithTag(jsonRow("/tags/0")).assertIsDisplayed()
        onNodeWithTag(jsonRow("/address/city")).assertDoesNotExist()
        onNodeWithTag(jsonRow("/address")).performClick()
        assertEquals(setOf("", "/tags", "/address"), asked.last(), "a press, after what is open changed")
    }

    /** The view calls what its caller asks for now: a line is not built again for another callback. */
    @Test
    fun a_press_calls_what_the_caller_asks_for_now() = runComposeUiTest {
        val asked = mutableListOf<String>()
        var later by mutableStateOf(false)
        val first: (Set<String>) -> Unit = { asked += "first" }
        val second: (Set<String>) -> Unit = { asked += "second" }
        setContent { TestTheme { Held(open = setOf(""), onChange = if (later) second else first) } }
        onNodeWithTag(jsonRow("/tags")).performClick()
        later = true
        waitForIdle()
        onNodeWithTag(jsonRow("/tags")).performClick()
        assertEquals(listOf("first", "second"), asked)
    }

    /** A path that leads to nothing, or to a value that cannot fold, is carried along and changes nothing. */
    @Test
    fun a_path_that_leads_to_nothing_that_folds_changes_nothing() = runComposeUiTest {
        val asked = mutableListOf<Set<String>>()
        val open = setOf("", "/nowhere", "/id", "/none")
        setContent { TestTheme { Held(open = open, onChange = { asked += it }) } }
        onNodeWithTag(jsonRow("/id")).assertIsDisplayed()
        onNodeWithTag(jsonRow("/tags/0")).assertDoesNotExist()
        onNodeWithTag(jsonRow("/tags")).performClick()
        assertEquals(listOf(open + "/tags"), asked)
    }

    /** What `jsonViewPaths` gives is what `expanded` takes: every level of it opens the whole document. */
    @Test
    fun the_paths_of_a_text_open_it_from_the_caller_s_own_button() = runComposeUiTest {
        var open by mutableStateOf(jsonViewPaths(JSON_PERSON, depth = 1))
        setContent { TestTheme { Held(open = open, onChange = { open = it }) } }
        onNodeWithTag(jsonRow("/tags/0")).assertDoesNotExist()
        open = jsonViewPaths(JSON_PERSON)
        waitForIdle()
        PERSON_ROWS.forEach { onNodeWithTag(it).assertIsDisplayed() }
        open = emptySet()
        waitForIdle()
        onNodeWithTag(jsonRow("/id")).assertDoesNotExist()
        onNodeWithTag(jsonRow("root")).performClick()
        waitForIdle()
        onNodeWithTag(jsonRow("/id")).assertIsDisplayed()
    }

    /**
     * A line that folds is a button. A screen reader is offered what a press does, to unfold or to fold, and never
     * both; a line that holds one value is no button and offers nothing.
     */
    @Test
    fun a_line_that_folds_is_a_button_that_says_what_a_press_does() = runComposeUiTest {
        setContent { TestTheme { JsonDoc(depth = 1) } }
        val expands = SemanticsMatcher.keyIsDefined(SemanticsActions.Expand)
        val collapses = SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse)
        val button = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)
        onNodeWithTag(jsonRow("root")).assert(button).assert(collapses).assert(!expands)
        onNodeWithTag(jsonRow("/tags")).assert(button).assert(expands).assert(!collapses)
        listOf(jsonRow("/id"), jsonRow("/none"), jsonRow("/empty"), jsonEnd("root")).forEach { tag ->
            onNodeWithTag(tag).assert(!button).assert(!expands).assert(!collapses)
        }
        onNodeWithTag(jsonRow("/tags")).performSemanticsAction(SemanticsActions.Expand)
        waitForIdle()
        onNodeWithTag(jsonRow("/tags/0")).assertIsDisplayed()
        onNodeWithTag(jsonRow("/tags")).assert(collapses).assert(!expands)
        onNodeWithTag(jsonRow("/tags")).performSemanticsAction(SemanticsActions.Collapse)
        waitForIdle()
        onNodeWithTag(jsonRow("/tags/0")).assertDoesNotExist()
    }

    /**
     * Whether a line is open is told by the action it offers, which TalkBack says in its own words: the line says no
     * words of its own, in any language.
     */
    @Test
    fun a_line_says_whether_it_is_open_by_its_action() = runComposeUiTest {
        var locale by mutableStateOf(PantrixLocale.English)

        fun said(): List<String?> = listOf("root", "/tags").map { path ->
            onNodeWithTag(jsonRow(path)).fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription)
        }
        setContent { TestTheme(locale = locale) { JsonDoc(depth = 1) } }
        assertEquals(listOf(null, null), said(), "what the lines say")
        locale = PantrixLocale.Turkish
        waitForIdle()
        assertEquals(listOf(null, null), said(), "in the theme's language")
    }

    /**
     * A line that folds says what the eye is told by its look: its name without the quotes, how many things it holds
     * where they are folded away, and how deep it is, which is the indent. All in the theme's language, and in place
     * of the line's own words, which are not read a second time.
     */
    @Test
    fun a_line_that_folds_says_its_name_what_it_holds_and_how_deep_it_is() = runComposeUiTest {
        var locale by mutableStateOf(PantrixLocale.English)
        val json = """{"list":[[1,2]],"user":{"tags":["a","b","c"]}}"""
        setContent { TestTheme(locale = locale) { JsonDoc(json = json, depth = 2) } }
        onNodeWithTag(jsonRow("/user/tags")).assertContentDescriptionEquals("tags, Items: 3, Level 3")
        // An item of an array has no name: what it holds and how deep it is are all there is to say.
        onNodeWithTag(jsonRow("/list/0")).assertContentDescriptionEquals("Items: 2, Level 3")
        // An open line holds nothing folded away, and counts nothing.
        onNodeWithTag(jsonRow("/list")).assertContentDescriptionEquals("list, Level 2")
        onNodeWithTag(jsonRow("root")).assertContentDescriptionEquals("Level 1")
        listOf("/user/tags", "/list", "root").forEach { path ->
            val words = onNodeWithTag(jsonRow(path)).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)
            assertEquals(null, words, "the own words of $path, which its description replaces")
        }
        locale = PantrixLocale.Turkish
        waitForIdle()
        onNodeWithTag(jsonRow("/user/tags")).assertContentDescriptionEquals("tags, Öğe sayısı: 3, Düzey 3")
    }

    /** A screen reader hears a name as it is: not the backslashes JSON writes a quote and a tab with. */
    @Test
    fun a_line_s_name_is_said_as_it_is_and_not_as_json_writes_it() = runComposeUiTest {
        setContent { TestTheme { JsonDoc(json = """{"say \"hi\"":[1],"a/b":{"c":2}}""", depth = 1) } }
        onNodeWithTag(jsonRow("/say \"hi\"")).assertContentDescriptionEquals("say \"hi\", Items: 1, Level 2")
        onNodeWithTag(jsonRow("/a~1b")).assertContentDescriptionEquals("a/b, Items: 1, Level 2")
    }

    /** The bracket that closes a value says nothing a screen reader has not heard where the value opens. */
    @Test
    fun a_closing_line_is_passed_over_by_a_screen_reader_and_no_other_line_is() = runComposeUiTest {
        setContent { TestTheme { JsonDoc() } }
        listOf(jsonEnd("root"), jsonEnd("/tags"), jsonEnd("/address")).forEach { tag ->
            onNodeWithTag(tag).assert(hiddenFromScreenReaders)
        }
        listOf(jsonRow("root"), jsonRow("/id"), jsonRow("/tags"), jsonRow("/tags/0"), jsonRow("/none")).forEach { tag ->
            onNodeWithTag(tag).assert(!hiddenFromScreenReaders)
        }
    }

    /** A report says that a line was folded or unfolded and how deep it is, and nothing of what the document says. */
    @Test
    fun a_press_is_reported_with_the_line_s_level_and_nothing_of_the_document() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setContent { TestTheme(analytics = analytics) { TestScope("Order") { JsonDoc() } } }
        onNodeWithTag("Order.$JSON_VIEW.Row_/tags").performClick()
        onNodeWithTag("Order.$JSON_VIEW.Row_/tags").performClick()
        onNodeWithTag("Order.$JSON_VIEW.Row_root").performSemanticsAction(SemanticsActions.Collapse)
        val told = analytics.events.map { Told(it.component, it.action, it.testTag, it.props) }
        assertEquals(
            listOf(
                Told("JsonView", "collapse", "Order.$JSON_VIEW", mapOf("level" to "1")),
                Told("JsonView", "expand", "Order.$JSON_VIEW", mapOf("level" to "1")),
                Told("JsonView", "collapse", "Order.$JSON_VIEW", mapOf("level" to "0"))
            ),
            told
        )
        assertEquals(listOf("Order", "Order", "Order"), analytics.events.map { it.screen })
    }

    /**
     * A line is tagged by its path as the path is written, in any letters and at any length: no two values of a
     * document share a tag but two members of one name, which share a path. The text's own value is `root`, which no
     * path is, a member of that name among them.
     */
    @Test
    fun a_line_is_tagged_by_its_path_as_it_is_written() = runComposeUiTest {
        var keyed by mutableStateOf(true)
        val long = "a path that goes on for longer than a tag a developer writes may be"
        val json = """{"a/b":{"User Name":[1]},"root":[2],"şehir":{"İl":3},"$long":{"x":4,"$long":5}}"""
        setContent { TestTheme { PantrixJsonView(json = json, tagKey = if (keyed) "doc" else null) } }
        val rows = listOf(
            "root",
            "/a~1b",
            "/a~1b/User Name",
            "/a~1b/User Name/0",
            "/root",
            "/root/0",
            "/şehir",
            "/şehir/İl",
            "/$long",
            "/$long/x",
            "/$long/$long"
        )
        rows.forEach { path -> onNodeWithTag(jsonRow(path)).assertIsDisplayed() }
        listOf("root", "/a~1b", "/a~1b/User Name", "/root", "/şehir", "/$long").forEach { path ->
            onNodeWithTag(jsonEnd(path)).assertIsDisplayed()
        }
        keyed = false
        waitForIdle()
        listOf("Row_root", "Row_/a~1b", "Row_/a~1b/User Name/0", "Row_/root", "End_/a~1b", "End_root").forEach { tag ->
            onNodeWithTag(tag).assertIsDisplayed()
        }
    }

    /** A view in a screen that is named carries the screen's name before its lines' tags, with a key or without. */
    @Test
    fun a_line_s_tag_starts_with_the_screen_it_is_on() = runComposeUiTest {
        var keyed by mutableStateOf(true)
        setContent {
            TestTheme { TestScope("Order") { PantrixJsonView(json = "[1]", tagKey = if (keyed) "doc" else null) } }
        }
        onNodeWithTag("Order.$JSON_VIEW.Row_/0").assertIsDisplayed()
        onNodeWithTag("Order.$JSON_VIEW.End_root").assertIsDisplayed()
        keyed = false
        waitForIdle()
        onNodeWithTag("Order.Row_/0").assertIsDisplayed()
        onNodeWithTag("Order.End_root").assertIsDisplayed()
    }

    /** A document is code: its lines start at the left in a language that is written from the right too. */
    @Test
    fun a_document_is_written_from_left_to_right_in_every_language() = runComposeUiTest {
        var locale by mutableStateOf(PantrixLocale.English)
        setContent { TestTheme(locale = locale) { Box(Modifier.width(300.dp)) { JsonDoc() } } }

        // From the view's own left: the view itself stands at the other side of the window in such a language.
        fun lefts(): List<Dp> {
            val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot().left
            val words = listOf("\"id\": 42,", "\"a\",", "}").map { line ->
                onNodeWithText(line, useUnmergedTree = true).getUnclippedBoundsInRoot().left - view
            }
            return words + (jsonChevronOf("/tags").left - view)
        }
        val english = lefts()
        assertEquals(JSON_EDGE + JSON_SIDE + JSON_INDENT, english.last(), "where a chevron stands")
        locale = PantrixLocale.forLanguageTag("ar")
        waitForIdle()
        assertEquals(english, lefts(), "where the lines and a chevron start in Arabic")
    }

    /**
     * A line is laid out from the left whatever letters it holds and whatever the app's language is: a name stays
     * before its value, and the comma that ends the line stays at its end.
     */
    @Test
    fun a_line_s_words_run_from_the_left_whatever_letters_they_hold() = runComposeUiTest {
        val greeting = "\u0645\u0631\u062d\u0628\u0627"
        var locale by mutableStateOf(PantrixLocale.English)
        setContent { TestTheme(locale = locale) { JsonDoc(json = "{\"name\":\"$greeting\",\"n\":1}") } }
        listOf(PantrixLocale.English, PantrixLocale.forLanguageTag("ar")).forEach { language ->
            locale = language
            waitForIdle()
            listOf("\"name\": \"$greeting\",", "\"n\": 1").forEach { line ->
                val layout = onNodeWithText(line, useUnmergedTree = true).textLayout()
                assertEquals(ResolvedTextDirection.Ltr, layout.getParagraphDirection(0), "$line in $language")
                val first = layout.getBoundingBox(1)
                val last = layout.getBoundingBox(line.lastIndex)
                assertTrue(first.left < last.left, "the name of $line starts at ${first.left}, its end at ${last.left}")
            }
        }
    }

    /**
     * A line's words are set in by its level, after the room of a chevron that every line leaves: the names of one
     * level start under one another, and the bracket that closes a value stands under the name that opened it.
     */
    @Test
    fun a_line_is_set_in_by_its_level_after_the_chevron_s_room() = runComposeUiTest {
        setContent { TestTheme { Box(Modifier.width(300.dp)) { JsonDoc() } } }
        val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        val start = view.left + JSON_EDGE + JSON_SIDE + JSON_CHEVRON + JSON_GAP

        fun left(line: String): Dp = onNodeWithText(line, useUnmergedTree = true).getUnclippedBoundsInRoot().left
        assertEquals(start, left("}"), "the line that closes the document")
        listOf("\"id\": 42,", "],", "},", "\"none\": {},").forEach { line ->
            assertEquals(start + JSON_INDENT, left(line), "the first level: $line")
        }
        listOf("\"a\",", "true", "\"zip\": null").forEach { line ->
            assertEquals(start + JSON_INDENT * 2, left(line), "the second level: $line")
        }
    }

    /** The chevron stands in the room before the words, half way up the line, and is as large as the style says. */
    @Test
    fun a_chevron_stands_before_the_words_of_a_line_that_folds() = runComposeUiTest {
        setContent { TestTheme { Box(Modifier.width(300.dp)) { JsonDoc() } } }
        val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        val line = onNodeWithTag(jsonRow("/tags")).getUnclippedBoundsInRoot()
        val chevron = jsonChevronOf("/tags")
        assertEquals(JSON_CHEVRON to JSON_CHEVRON, chevron.width to chevron.height)
        assertEquals(view.left + JSON_EDGE + JSON_SIDE + JSON_INDENT, chevron.left)
        assertEquals(line.top + (JSON_LINE - JSON_CHEVRON) / 2, chevron.top)
        val root = jsonChevronOf("root")
        assertEquals(view.left + JSON_EDGE + JSON_SIDE, root.left)
    }

    /**
     * Every line of text is as tall as the type's line height, the first and the last too, with the style's room
     * over and under it: lines of one value are all one height, and a pointer's mark reaches from side to side.
     */
    @Test
    fun a_line_is_as_tall_as_the_type_s_line_and_the_room_around_it() = runComposeUiTest {
        setContent { TestTheme { Box(Modifier.width(300.dp)) { JsonDoc() } } }
        val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        assertEquals(300.dp, view.width)
        val rows = listOf("root", "/id", "/tags", "/tags/0", "/none").map(::jsonRow)
        val tags = rows + jsonEnd("/tags") + jsonEnd("root")
        tags.forEach { tag ->
            val line = onNodeWithTag(tag).getUnclippedBoundsInRoot()
            assertEquals(JSON_LINE, line.height, "the height of $tag")
            assertEquals(view.left + JSON_EDGE to view.right - JSON_EDGE, line.left to line.right, "the sides of $tag")
        }
        assertEquals(view.top + JSON_EDGE + JSON_OVER, onNodeWithTag(jsonRow("root")).getUnclippedBoundsInRoot().top)
        val last = onNodeWithTag(jsonEnd("root")).getUnclippedBoundsInRoot()
        assertEquals(view.bottom - JSON_EDGE - JSON_OVER, last.bottom)
        // The words stand in the middle of the room over and under them.
        val written = listOf("\"id\": 42," to jsonRow("/id"), "}" to jsonEnd("root"), "]," to jsonEnd("/tags"))
        written.forEach { (words, tag) ->
            val line = onNodeWithTag(tag).getUnclippedBoundsInRoot()
            val text = onNodeWithText(words, useUnmergedTree = true).getUnclippedBoundsInRoot()
            assertEquals(line.top + JSON_LINE_ROOM to JSON_TEXT_LINE, text.top to text.height, "the words of $tag")
        }
    }

    /** A value too long for its line goes on under itself, from where it started, and its line grows by whole lines. */
    @Test
    fun a_value_too_long_for_its_line_goes_on_under_itself() = runComposeUiTest {
        val long = "word ".repeat(30).trim()
        setContent { TestTheme { Box(Modifier.width(240.dp)) { JsonDoc(json = """{"note":"$long","n":1}""") } } }
        val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        val line = onNodeWithTag(jsonRow("/note")).getUnclippedBoundsInRoot()
        val words = onNodeWithText("\"note\": \"$long\",", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val textLines = ((line.height - JSON_LINE_ROOM * 2) / JSON_TEXT_LINE).toInt()
        assertTrue(textLines >= 3, "the value is on $textLines lines")
        assertEquals(JSON_LINE_ROOM * 2 + JSON_TEXT_LINE * textLines, line.height, "whole lines of text")
        assertEquals(view.left + JSON_EDGE + JSON_SIDE + JSON_CHEVRON + JSON_GAP + JSON_INDENT, words.left)
        val side = view.right - JSON_EDGE - JSON_SIDE
        assertTrue(words.right <= side, "the words end at ${words.right}, inside the view")
        assertEquals(line.bottom, onNodeWithTag(jsonRow("/n")).getUnclippedBoundsInRoot().top, "the next line follows")
    }

    /**
     * Told no width, in a row that scrolls sideways, a line is as wide as its indent, the chevron's room and its
     * words, and none goes on under itself: the view is then as wide as its widest line.
     */
    @Test
    fun told_no_width_a_line_is_as_wide_as_its_words() = runComposeUiTest {
        val long = "word ".repeat(40).trim()
        val json = """{"a":["$long"],"b":1}"""
        setContent { TestTheme { Box(Modifier.horizontalScroll(rememberScrollState())) { JsonDoc(json = json) } } }
        val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        val widths = listOf("\"$long\"" to jsonRow("/a/0"), "\"b\": 1" to jsonRow("/b")).map { (words, tag) ->
            val line = onNodeWithTag(tag).getUnclippedBoundsInRoot()
            val text = onNodeWithText(words, useUnmergedTree = true).getUnclippedBoundsInRoot()
            assertEquals(JSON_TEXT_LINE, text.height, "$tag is on one line")
            assertEquals(text.left + text.width + JSON_SIDE, line.right, "$tag ends where its words do")
            line.width - text.width
        }
        assertEquals(JSON_SIDE * 2 + JSON_INDENT * 2 + JSON_CHEVRON + JSON_GAP, widths[0], "the deeper line")
        assertEquals(JSON_SIDE * 2 + JSON_INDENT + JSON_CHEVRON + JSON_GAP, widths[1], "the shallower line")
        val widest = onNodeWithTag(jsonRow("/a/0")).getUnclippedBoundsInRoot().width
        assertEquals(widest + JSON_EDGE * 2, view.width, "the view is as wide as its widest line")
        assertTrue(widest > 1000.dp, "the long line is $widest wide")
    }

    /**
     * However deep a line is, it is set in by no more than half the width it has: a document that nests further than
     * the screen is wide keeps half of it for its words.
     */
    @Test
    fun a_line_is_set_in_by_half_the_width_at_the_most() = runComposeUiTest {
        val levels = 10
        val json = "[".repeat(levels) + "\"deep\"" + "]".repeat(levels)
        setContent { TestTheme { Box(Modifier.width(240.dp)) { JsonDoc(json = json) } } }
        val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        val room = view.width - (JSON_EDGE + JSON_SIDE) * 2
        val deep = onNodeWithText("\"deep\"", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val held = view.left + JSON_EDGE + JSON_SIDE + room / 2
        assertEquals(held + JSON_CHEVRON + JSON_GAP, deep.left, "the deepest line")
        assertTrue(deep.width > 20.dp, "the deepest line's words are ${deep.width} wide")
        val third = jsonChevronOf("/0/0/0")
        assertEquals(view.left + JSON_EDGE + JSON_SIDE + JSON_INDENT * 3, third.left, "a line that is not that deep")
        assertEquals(held, jsonChevronOf("/0/0/0/0/0/0/0/0/0").left, "the chevron of a line that is held back")
    }

    /** Given a height, the view scrolls in it, and builds the lines on the screen and no other. */
    @Test
    fun in_a_height_the_view_scrolls_and_builds_only_the_lines_on_the_screen() = runComposeUiTest {
        setContent { TestTheme { JsonDoc(json = NUMBERS, modifier = Modifier.height(200.dp)) } }
        assertEquals(200.dp, onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot().height)
        onNodeWithTag(jsonRow("/0")).assertIsDisplayed()
        onNodeWithTag(jsonRow("/150")).assertDoesNotExist()
        onNode(JSON_LIST).performScrollToNode(hasTestTag(jsonRow("/150")))
        onNodeWithTag(jsonRow("/150")).assertIsDisplayed()
        onNodeWithTag(jsonRow("/0")).assertDoesNotExist()
    }

    @Test
    fun a_finger_scrolls_a_view_that_has_a_height() = runComposeUiTest {
        setContent { TestTheme { JsonDoc(json = NUMBERS, modifier = Modifier.height(200.dp)) } }
        val before = onNodeWithTag(jsonRow("/5")).getUnclippedBoundsInRoot().top
        onNodeWithTag(JSON_VIEW).performTouchInput { swipeUp(startY = bottom - 10f, endY = top + 10f) }
        waitForIdle()
        val moved = runCatching { onNodeWithTag(jsonRow("/5")).getUnclippedBoundsInRoot().top }.getOrNull()
        assertTrue(moved == null || moved < before, "the sixth line is at $moved, and was at $before")
    }

    /** A view shorter than the height it is given fills it with its own fill, and has nothing to scroll. */
    @Test
    fun a_view_shorter_than_its_height_does_not_scroll() = runComposeUiTest {
        setContent { TestTheme { JsonDoc(modifier = Modifier.height(600.dp)) } }
        assertEquals(600.dp, onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot().height)
        val before = onNodeWithTag(jsonRow("/id")).getUnclippedBoundsInRoot().top
        onNodeWithTag(JSON_VIEW).performTouchInput { swipeUp() }
        waitForIdle()
        assertEquals(before, onNodeWithTag(jsonRow("/id")).getUnclippedBoundsInRoot().top)
    }

    /**
     * In a page that scrolls the view is told no height. It is then as tall as all its lines, which are all on the
     * page, and takes no drag: the page scrolls under a finger that is put on the view.
     */
    @Test
    fun in_a_page_that_scrolls_the_view_is_as_tall_as_its_lines_and_the_page_scrolls() = runComposeUiTest {
        val page = ScrollState(0)
        setContent {
            TestTheme {
                Column(Modifier.testTag(PAGE).verticalScroll(page)) {
                    JsonDoc(json = NUMBERS)
                    Box(Modifier.testTag(AFTER).size(40.dp))
                }
            }
        }
        val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        assertEquals(JSON_LINE * (NUMBERS_COUNT + 2) + JSON_FRAME, view.height)
        onNodeWithTag(jsonRow("/${NUMBERS_COUNT - 1}")).assertExists()
        assertEquals(view.bottom, onNodeWithTag(AFTER).getUnclippedBoundsInRoot().top)
        onNodeWithTag(PAGE).performTouchInput { swipeUp(startY = centerY, endY = centerY - 300f) }
        waitForIdle()
        assertTrue(page.value > 0, "the page did not scroll")
        val scrolled = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        val first = onNodeWithTag(jsonRow("root")).getUnclippedBoundsInRoot()
        assertEquals(scrolled.top + JSON_EDGE + JSON_OVER, first.top, "the lines stay where they are in the view")
    }

    /**
     * A document of more than three hundred lines is not built whole where it is told no height: it takes the
     * window's height and scrolls in it, and builds the lines on the screen. One of three hundred lines is still as
     * tall as its lines.
     */
    @Test
    fun a_document_of_many_lines_takes_the_window_s_height_in_a_page_that_scrolls() = runComposeUiTest {
        var count by mutableStateOf(MANY - 2)
        var window = 0.dp
        setContent {
            window = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() }
            TestTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    JsonDoc(json = List(count) { it }.joinToString(prefix = "[", postfix = "]", separator = ","))
                }
            }
        }
        assertEquals(JSON_LINE * MANY + JSON_FRAME, onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot().height)
        onNodeWithTag(jsonRow("/${MANY - 3}")).assertExists()
        count = MANY - 1
        waitForIdle()
        assertEquals(window, onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot().height, "a line more than many")
        onNodeWithTag(jsonRow("/${MANY - 2}")).assertDoesNotExist()
        onNode(JSON_LIST).performScrollToNode(hasTestTag(jsonRow("/${MANY - 2}")))
        onNodeWithTag(jsonRow("/${MANY - 2}")).assertIsDisplayed()
    }

    /**
     * The three hundred are the document's own lines, all open, and not the lines a view shows: a long document
     * that is partly folded is still no taller than the window, so that the view does not change its height, and
     * move the page, when its reader unfolds one line more.
     */
    @Test
    fun a_long_document_is_no_taller_than_the_window_however_much_of_it_is_folded() = runComposeUiTest {
        val numbers = List(MANY - 51) { it }.joinToString(prefix = "[", postfix = "]", separator = ",")
        val json = "[$numbers,$numbers]"
        var open by mutableStateOf(setOf("", "/0"))
        var window = 0.dp
        setContent {
            window = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() }
            TestTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    PantrixJsonView(json = json, expanded = open, onExpandedChange = {}, tagKey = "doc")
                }
            }
        }
        // Two hundred and fifty-four lines are shown, of five hundred and four: fewer than three hundred.
        assertEquals(window, onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot().height, "half of it folded")
        open = setOf("", "/0", "/1")
        waitForIdle()
        assertEquals(window, onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot().height, "all of it open")
        // Folded to a few lines it is as tall as they are: the window is the most it takes, not what it takes.
        open = setOf("")
        waitForIdle()
        assertEquals(JSON_LINE * 4 + JSON_FRAME, onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot().height)
    }

    /**
     * A parent that sizes its children by what they ask for cannot ask a lazy list. The view answers for it, and asks
     * for nothing: the row is as tall as its other child, and the view scrolls in that height.
     */
    @Test
    fun a_parent_that_asks_what_the_view_takes_is_answered() = runComposeUiTest {
        setContent {
            TestTheme {
                Row(Modifier.testTag(PAGE).height(IntrinsicSize.Min).width(300.dp)) {
                    Box(Modifier.size(60.dp))
                    JsonDoc(modifier = Modifier.weight(1f))
                }
            }
        }
        assertEquals(60.dp, onNodeWithTag(PAGE).getUnclippedBoundsInRoot().height)
        val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        assertEquals(240.dp to 60.dp, view.width to view.height)
        onNodeWithTag(jsonRow("root")).assertIsDisplayed()
    }

    /**
     * Asked what it takes, the view asks for its edge and the button in its corner and nothing of its lines, in width
     * and in height, at the least and at the most: it fills the width it is given and scrolls in the height it gets,
     * whatever they are. Without the button it asks for the edge alone.
     */
    @Test
    fun asked_what_it_takes_the_view_asks_for_its_edge_and_its_button_alone() = runComposeUiTest {
        var copyable by mutableStateOf(false)
        setContent {
            TestTheme {
                Column {
                    Box(Modifier.testTag("least width").width(IntrinsicSize.Min).height(40.dp)) {
                        JsonDoc(copyable = copyable)
                    }
                    Box(Modifier.testTag("most width").width(IntrinsicSize.Max).height(40.dp)) {
                        JsonDoc(copyable = copyable)
                    }
                    Box(Modifier.testTag("least height").height(IntrinsicSize.Min).width(200.dp)) {
                        JsonDoc(copyable = copyable)
                    }
                    Box(Modifier.testTag("most height").height(IntrinsicSize.Max).width(200.dp)) {
                        JsonDoc(copyable = copyable)
                    }
                }
            }
        }
        // The button, the room around it and the view's edge on both sides.
        val button = 28.dp + 4.dp * 2
        listOf(0.dp, button).forEach { asked ->
            copyable = asked > 0.dp
            waitForIdle()
            listOf("least width", "most width").forEach { tag ->
                val width = onNodeWithTag(tag).getUnclippedBoundsInRoot().width
                assertEquals(asked + JSON_EDGE * 2, width, "the $tag, with a button of $asked")
            }
            listOf("least height", "most height").forEach { tag ->
                val height = onNodeWithTag(tag).getUnclippedBoundsInRoot().height
                assertEquals(asked + JSON_EDGE * 2, height, "the $tag, with a button of $asked")
            }
        }
    }

    /**
     * A text that is not JSON is shown as it is, a line of the text to a line of the view, under a note that says
     * where the reading stopped. Nothing of it folds, and no line of it takes the focus.
     */
    @Test
    fun a_text_that_is_not_json_is_shown_as_it_is_under_a_note() = runComposeUiTest {
        var json by mutableStateOf("{\n  \"a\": 1,\n}")
        var locale by mutableStateOf(PantrixLocale.English)
        setContent { TestTheme(locale = locale) { JsonDoc(json = json, copyable = false) } }
        onNodeWithTag(JSON_NOTE).assertIsDisplayed()
        onNodeWithText("JSON could not be read: line 3, column 1").assertIsDisplayed()
        val tops = listOf("{", "  \"a\": 1,", "}").map { line ->
            onNodeWithText(line).assertIsDisplayed().getUnclippedBoundsInRoot().top
        }
        assertEquals(tops.sorted(), tops)
        val note = onNodeWithTag(JSON_NOTE).getUnclippedBoundsInRoot()
        assertTrue(note.bottom <= tops.first(), "the note is over the text")
        onNodeWithTag(jsonRow("root")).assertDoesNotExist()
        onNode(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)).assertDoesNotExist()
        onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.Focused)).assertDoesNotExist()
        locale = PantrixLocale.Turkish
        waitForIdle()
        onNodeWithText("JSON okunamadı: satır 3, sütun 1").assertIsDisplayed()
        json = "{\n  \"a\": 1\n}"
        waitForIdle()
        onNodeWithTag(JSON_NOTE).assertDoesNotExist()
        onNodeWithTag(jsonRow("/a")).assertIsDisplayed()
    }

    /** The note is the app's own words: in a language written from the right, its mark is at the right of them. */
    @Test
    fun the_note_is_laid_out_in_the_app_s_direction() = runComposeUiTest {
        var locale by mutableStateOf(PantrixLocale.English)
        setContent {
            TestTheme(locale = locale) { Box(Modifier.width(360.dp)) { JsonDoc(json = "nope", copyable = false) } }
        }
        val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        val (mark, words) = noteMarkAndWords()
        assertEquals(view.left + JSON_EDGE + JSON_SIDE, mark.left)
        assertEquals(mark.right + JSON_GAP, words.left, "the words stand where a line's do")
        assertEquals(JSON_CHEVRON to JSON_CHEVRON, mark.width to mark.height)
        locale = PantrixLocale.forLanguageTag("ar")
        waitForIdle()
        val arabic = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        val (arabicMark, arabicWords) = noteMarkAndWords()
        assertEquals(arabic.right - JSON_EDGE - JSON_SIDE, arabicMark.right)
        assertEquals(arabicMark.left - JSON_GAP, arabicWords.right)
        // The text itself is still a document's, from the left.
        val text = onNodeWithText("nope", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertEquals(arabic.left + JSON_EDGE + JSON_SIDE + JSON_CHEVRON + JSON_GAP, text.left)
    }

    /**
     * The button that copies stands at the view's right in every language, where the document's lines end, and the
     * note leaves its room there: its words end before the button where the app is written from the left, and its
     * mark stands before the button where the app is written from the right.
     */
    @Test
    fun the_note_leaves_the_button_s_room_at_the_right_in_either_direction() = runComposeUiTest {
        var locale by mutableStateOf(PantrixLocale.English)
        var copyable by mutableStateOf(true)
        setContent {
            TestTheme(locale = locale) { Box(Modifier.width(200.dp)) { JsonDoc(json = "nope", copyable = copyable) } }
        }
        val gap = 4.dp
        val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        val button = onNodeWithTag(JSON_COPY).getUnclippedBoundsInRoot()
        val (_, words) = noteMarkAndWords()
        assertTrue(words.right <= button.left - gap, "the words end at ${words.right}, and the button is $button")
        locale = PantrixLocale.forLanguageTag("ar")
        waitForIdle()
        assertEquals(button, onNodeWithTag(JSON_COPY).getUnclippedBoundsInRoot(), "the button stays at the right")
        val (arabicMark, _) = noteMarkAndWords()
        assertEquals(button.left - gap, arabicMark.right, "the mark stands before the button")
        // Without the button the note has all the view's width, to its side.
        copyable = false
        waitForIdle()
        assertEquals(view.right - JSON_EDGE - JSON_SIDE, noteMarkAndWords().first.right)
    }

    /** This call's own style goes over the platform's: each field moves what it names. */
    @Test
    fun a_call_s_own_style_changes_what_it_names() = runComposeUiTest {
        val own = JsonViewStyle(
            horizontalPadding = 20.dp,
            verticalPadding = 10.dp,
            linePadding = 7.dp,
            indent = 30.dp,
            chevronSize = IconSizeSpec.Fixed(12.dp),
            chevronGap = 9.dp,
            borderWidth = 3.dp
        )
        setContent { TestTheme { Box(Modifier.width(300.dp)) { JsonDoc(style = own) } } }
        val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        val root = onNodeWithTag(jsonRow("root")).getUnclippedBoundsInRoot()
        assertEquals(view.top + 3.dp + 10.dp, root.top)
        assertEquals(JSON_TEXT_LINE + 7.dp * 2, root.height)
        assertEquals(view.left + 3.dp, root.left)
        val chevron = jsonChevronOf("/tags")
        assertEquals(12.dp to 12.dp, chevron.width to chevron.height)
        assertEquals(view.left + 3.dp + 20.dp + 30.dp, chevron.left)
        val tags = onNodeWithTag(jsonRow("/tags")).getUnclippedBoundsInRoot()
        assertEquals(tags.top + 7.dp + (JSON_TEXT_LINE - 12.dp) / 2, chevron.top)
        val words = onNodeWithText("\"a\",", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertEquals(view.left + 3.dp + 20.dp + 30.dp * 2 + 12.dp + 9.dp, words.left)
    }

    /** A view with no edge is as large as its lines and the room around them, with no hairline in place of the edge. */
    @Test
    fun a_style_with_no_edge_leaves_no_room_for_one() = runComposeUiTest {
        setContent { TestTheme { Box(Modifier.width(300.dp)) { JsonDoc(style = JsonViewStyle(borderWidth = 0.dp)) } } }
        val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        assertEquals(view.top + JSON_OVER, onNodeWithTag(jsonRow("root")).getUnclippedBoundsInRoot().top)
        assertEquals(JSON_LINE * PERSON_ROWS.size + JSON_OVER * 2, view.height)
    }

    /**
     * The preset is the style. A line is as tall as WCAG asks of what a finger has to hit, 24dp, and as wide as the
     * view.
     */
    @Test
    fun the_preset_sets_the_lines_and_none_is_lower_than_a_target_may_be() = runComposeUiTest {
        setContent { TestTheme { Box(Modifier.width(300.dp)) { JsonDoc() } } }
        val preset = JsonViewStyle.preset
        val line = onNodeWithTag(jsonRow("/tags")).getUnclippedBoundsInRoot()
        assertEquals(JSON_TEXT_LINE + preset.linePadding * 2, line.height, "a line's height")
        assertTrue(line.height >= LEAST_TARGET, "a line that folds is ${line.height} tall")
        val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        assertEquals(view.width - JSON_EDGE * 2, line.width, "a line that folds is pressed from side to side")
        val chevron = jsonChevronOf("/tags")
        val indent = view.left + JSON_EDGE + JSON_SIDE + preset.indent
        assertEquals(indent, chevron.left, "a level's indent")
    }

    /** A denser screen has less room around the same words: the paddings and the indent are scaled, the type is not. */
    @Test
    fun density_scales_the_room_around_the_lines() = runComposeUiTest {
        val scale = PantrixDensity.Compact.scale
        var pixels = Density(1f)
        setContent {
            pixels = LocalDensity.current
            TestTheme(density = PantrixDensity.Compact) { Box(Modifier.width(300.dp)) { JsonDoc() } }
        }

        // A size that is scaled is laid out in whole pixels, each by itself.
        fun Dp.scaled(): Dp = with(pixels) { (this@scaled * scale).roundToPx().toDp() }
        assertTrue(scale < 1f, "the compact density is no denser than the default")
        val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        val root = onNodeWithTag(jsonRow("root")).getUnclippedBoundsInRoot()
        assertClose(view.top + JSON_EDGE + JSON_OVER.scaled(), root.top, "the room over the first line")
        assertClose(JSON_TEXT_LINE + JSON_LINE_ROOM.scaled() * 2, root.height, "a line's height")
        val chevron = jsonChevronOf("/tags")
        assertEquals(JSON_CHEVRON, chevron.width, "the chevron is a mark")
        assertEquals(view.left + JSON_EDGE, root.left, "the edge is a mark")
        assertClose(view.left + JSON_EDGE + JSON_SIDE.scaled() + JSON_INDENT.scaled(), chevron.left, "a level's indent")
        val words = onNodeWithText("\"a\",", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val afterTheChevron = chevron.left + JSON_INDENT.scaled() + JSON_CHEVRON + JSON_GAP.scaled()
        assertClose(afterTheChevron, words.left, "the chevron's room")
    }

    private fun assertClose(
        expected: Dp,
        actual: Dp,
        what: String
    ) {
        assertTrue((expected - actual).value in -A_HAIR..A_HAIR, "$what is $actual, not $expected")
    }

    @Composable
    private fun Held(
        open: Set<String>,
        onChange: (Set<String>) -> Unit
    ) {
        val json = remember { JSON_PERSON }
        PantrixJsonView(json = json, expanded = open, onExpandedChange = onChange, tagKey = "doc")
    }

    /** The mark of the note over a text that is not JSON, which a screen reader passes over, and the note's words. */
    private fun ComposeUiTest.noteMarkAndWords(): Pair<DpRect, DpRect> {
        val inTheNote = hasAnyAncestor(hasTestTag(JSON_NOTE))
        val mark = onNode(hiddenFromScreenReaders and inTheNote, useUnmergedTree = true)
        val words = onNode(inTheNote and !hiddenFromScreenReaders, useUnmergedTree = true)
        return mark.getUnclippedBoundsInRoot() to words.getUnclippedBoundsInRoot()
    }

    private companion object {
        const val PAGE = "page"
        const val AFTER = "after"

        /** The lines of [JSON_PERSON], open, by their tags and in their order. */
        val PERSON_ROWS = listOf(
            jsonRow("root"),
            jsonRow("/id"),
            jsonRow("/name"),
            jsonRow("/tags"),
            jsonRow("/tags/0"),
            jsonRow("/tags/1"),
            jsonEnd("/tags"),
            jsonRow("/address"),
            jsonRow("/address/city"),
            jsonRow("/address/zip"),
            jsonEnd("/address"),
            jsonRow("/none"),
            jsonRow("/empty"),
            jsonEnd("root")
        )

        /** What the lines that are read as they are written say. */
        val PERSON_WORDS = listOf(
            jsonRow("/id") to "\"id\": 42,",
            jsonRow("/name") to "\"name\": \"Ada\",",
            jsonRow("/tags/0") to "\"a\",",
            jsonRow("/tags/1") to "true",
            jsonEnd("/tags") to "],",
            jsonRow("/address/city") to "\"city\": \"London\",",
            jsonRow("/address/zip") to "\"zip\": null",
            jsonEnd("/address") to "},",
            jsonRow("/none") to "\"none\": {},",
            jsonRow("/empty") to "\"empty\": []",
            jsonEnd("root") to "}"
        )

        /** An array of numbers, a number to a line: far more lines than a window shows. */
        const val NUMBERS_COUNT = 200
        val NUMBERS = List(NUMBERS_COUNT) { it }.joinToString(prefix = "[", postfix = "]", separator = ",")

        /** How many lines a view builds at once where it is told no height. */
        const val MANY = 300

        /** The least a target may be across, by WCAG 2.5.8. */
        val LEAST_TARGET = 24.dp

        /** What two sums of the same pixels may differ by, counted in dp. */
        const val A_HAIR = 0.01f

        /** The list inside the view, which is what scrolls. */
        val JSON_LIST = hasScrollAction() and hasAnyAncestor(hasTestTag(JSON_VIEW))
    }
}
