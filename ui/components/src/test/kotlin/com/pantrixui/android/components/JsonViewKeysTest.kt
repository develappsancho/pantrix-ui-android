package com.pantrixui.android.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.jsonview.PantrixJsonView
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A JSON view under a keyboard: one stop for Tab, as a tree is, and from there the document's own keys, which walk
 * every line where a value starts, fold and unfold, and reach a line however far it is from the ones on the screen.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class JsonViewKeysTest {
    /** Enter and Space press the line, as they press any button. */
    @Test
    fun enter_and_space_fold_and_unfold_the_line_that_has_the_focus() = runComposeUiTest {
        setContent { TestTheme { JsonDoc() } }
        walkToJsonRow("/tags")
        press(Key.Enter)
        onNodeWithTag(jsonRow("/tags/0")).assertDoesNotExist()
        onNodeWithTag(jsonRow("/tags")).assertIsFocused()
        press(Key.Spacebar)
        onNodeWithTag(jsonRow("/tags/0")).assertIsDisplayed()
        onNodeWithTag(jsonRow("/tags")).assertIsFocused()
    }

    /**
     * The left arrow folds an open line; on the folded line it has nothing left to fold, and goes out to the line
     * that holds it. The right arrow unfolds a folded line; on the open line it goes in.
     */
    @Test
    fun the_left_arrow_folds_and_then_goes_out_and_the_right_one_unfolds_and_then_goes_in() = runComposeUiTest {
        setContent { TestTheme { JsonDoc() } }
        walkToJsonRow("/tags")
        press(Key.DirectionLeft)
        onNodeWithTag(jsonRow("/tags/0")).assertDoesNotExist()
        onNodeWithTag(jsonRow("/tags")).assertIsFocused()
        press(Key.DirectionLeft)
        onNodeWithTag(jsonRow("root")).assertIsFocused()
        onNodeWithTag(jsonRow("/id")).assertIsDisplayed()
        walkToJsonRow("/tags")
        press(Key.DirectionRight)
        onNodeWithTag(jsonRow("/tags/0")).assertIsDisplayed()
        onNodeWithTag(jsonRow("/tags")).assertIsFocused()
        press(Key.DirectionRight)
        onNodeWithTag(jsonRow("/tags/0")).assertIsFocused()
        // A line that holds no other has nothing to go in to, and goes out as any line does.
        press(Key.DirectionRight)
        onNodeWithTag(jsonRow("/tags/0")).assertIsFocused()
        press(Key.DirectionLeft)
        onNodeWithTag(jsonRow("/tags")).assertIsFocused()
    }

    /** A text that is one value is one line, and in nothing: no arrow has anywhere to take the focus from it. */
    @Test
    fun on_a_text_that_is_one_value_the_arrows_leave_the_focus_where_it_is() = runComposeUiTest {
        setContent { TestTheme { JsonDoc(json = "42", copyable = false) } }
        walkToJsonRow("root")
        listOf(Key.DirectionLeft, Key.DirectionRight, Key.DirectionUp, Key.DirectionDown).forEach { key ->
            press(key)
            onNodeWithTag(jsonRow("root")).assertIsFocused()
        }
    }

    /**
     * The down and up arrows walk the lines where a value starts, one after another, over the brackets that close
     * values. At the last of them and at the first they stay: the focus does not leave the document for what lies
     * under or over it.
     */
    @Test
    fun the_down_and_up_arrows_walk_every_line_a_value_starts_on_and_stay_in_the_document() = runComposeUiTest {
        setContent { TestTheme { Framed { JsonDoc(copyable = false) } } }
        onNodeWithTag(jsonRow("root")).requestFocus()
        press(Key.DirectionUp)
        onNodeWithTag(jsonRow("root")).assertIsFocused()
        WALKED.drop(1).forEach { path ->
            press(Key.DirectionDown)
            onNodeWithTag(jsonRow(path)).assertIsFocused()
        }
        press(Key.DirectionDown)
        onNodeWithTag(jsonRow(WALKED.last())).assertIsFocused()
        onNodeWithTag(AFTER).assertIsNotFocused()
        WALKED.reversed().drop(1).forEach { path ->
            press(Key.DirectionUp)
            onNodeWithTag(jsonRow(path)).assertIsFocused()
        }
        onNodeWithTag(BEFORE).assertIsNotFocused()
    }

    @Test
    fun home_and_end_go_to_the_first_line_and_the_last() = runComposeUiTest {
        setContent { TestTheme { Framed { JsonDoc(copyable = false) } } }
        walkToJsonRow("/name")
        press(Key.MoveEnd)
        onNodeWithTag(jsonRow("/empty")).assertIsFocused()
        press(Key.MoveEnd)
        onNodeWithTag(jsonRow("/empty")).assertIsFocused()
        onNodeWithTag(AFTER).assertIsNotFocused()
        press(Key.MoveHome)
        onNodeWithTag(jsonRow("root")).assertIsFocused()
        press(Key.MoveHome)
        onNodeWithTag(jsonRow("root")).assertIsFocused()
        onNodeWithTag(BEFORE).assertIsNotFocused()
    }

    /** A line that holds one value takes the focus as any line does, and is no button: Enter does nothing on it. */
    @Test
    fun a_line_that_holds_one_value_takes_the_focus_and_is_no_button() = runComposeUiTest {
        setContent { TestTheme { JsonDoc() } }
        walkToJsonRow("/address/city")
        onNodeWithTag(jsonRow("/address/city"))
            .assertIsFocused()
            .assert(!SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        press(Key.Enter)
        press(Key.Spacebar)
        onNodeWithTag(jsonRow("/address/city")).assertIsFocused().assertIsDisplayed()
        onNodeWithTag(jsonRow("/address/zip")).assertIsDisplayed()
    }

    /**
     * A view with a height builds the lines on its screen, and a line that is not built cannot take the focus. A key
     * reaches it all the same: the view goes to the line, and the line takes the focus when it is there. The focus
     * does not go to what lies after the view because the line is three hundred lines on.
     */
    @Test
    fun a_key_reaches_a_line_far_from_the_ones_on_the_screen() = runComposeUiTest {
        setContent { TestTheme { Framed { FarDocument() } } }
        onNodeWithTag(jsonRow("/last/a")).assertDoesNotExist()
        onNodeWithTag(jsonRow("root")).requestFocus()
        press(Key.MoveEnd)
        onNodeWithTag(jsonRow("/last/a")).assertIsFocused().assertIsDisplayed()
        onNodeWithTag(AFTER).assertIsNotFocused()
        press(Key.DirectionLeft)
        onNodeWithTag(jsonRow("/last")).assertIsFocused().assertIsDisplayed()
        // The left arrow folds the open line first, and then goes out: the line that holds this one is three
        // hundred lines back.
        press(Key.DirectionLeft)
        onNodeWithTag(jsonRow("/last")).assertIsFocused()
        onNodeWithTag(jsonRow("/last/a")).assertDoesNotExist()
        press(Key.DirectionLeft)
        onNodeWithTag(jsonRow("root")).assertIsFocused().assertIsDisplayed()
        onNodeWithTag(BEFORE).assertIsNotFocused()
        onNodeWithTag(jsonRow("/last")).assertDoesNotExist()
    }

    /**
     * A line takes the focus a key sent it once. When the focus has gone elsewhere and the line is scrolled away and
     * back, which builds it anew, it does not take the focus a second time.
     */
    @Test
    fun a_line_a_key_went_to_takes_the_focus_once() = runComposeUiTest {
        setContent { TestTheme { Framed { FarDocument() } } }
        val list = hasScrollAction() and hasAnyAncestor(hasTestTag(JSON_VIEW))
        onNodeWithTag(jsonRow("root")).requestFocus()
        press(Key.MoveEnd)
        onNodeWithTag(jsonRow("/last/a")).assertIsFocused()
        onNodeWithTag(BEFORE).requestFocus()
        onNode(list).performScrollToNode(hasTestTag(jsonRow("root")))
        waitForIdle()
        onNodeWithTag(jsonRow("/last/a")).assertDoesNotExist()
        onNode(list).performScrollToNode(hasTestTag(jsonRow("/last/a")))
        waitForIdle()
        onNodeWithTag(jsonRow("/last/a")).assertIsDisplayed().assertIsNotFocused()
        onNodeWithTag(BEFORE).assertIsFocused()
    }

    /** In a page that scrolls every line is built, and the page goes to the line that takes the focus. */
    @Test
    fun in_a_page_that_scrolls_a_key_brings_the_line_it_goes_to_on_the_screen() = runComposeUiTest {
        val page = ScrollState(0)
        setContent { TestTheme { Column(Modifier.verticalScroll(page)) { JsonDoc(json = LONG_DOCUMENT) } } }
        onNodeWithTag(jsonRow("root")).requestFocus()
        press(Key.MoveEnd)
        onNodeWithTag(jsonRow("/last/a")).assertIsFocused().assertIsDisplayed()
        assertTrue(page.value > 0, "the page did not scroll")
    }

    /**
     * The arrows, Home and End are the document's while a line has the focus, with something to do or not: what holds
     * the view is not given them, and so moves no focus by them. Every other key is passed on.
     */
    @Test
    fun the_document_s_keys_are_taken_by_the_line_and_another_key_is_passed_on() = runComposeUiTest {
        val passed = mutableListOf<Key>()
        setContent {
            TestTheme {
                val listens = Modifier.onKeyEvent { event ->
                    false.also { if (event.type == KeyEventType.KeyDown) passed += event.key }
                }
                Box(listens) { JsonDoc() }
            }
        }
        walkToJsonRow("/empty")
        passed.clear()
        // Down, End and the right arrow have nothing to do on the last line; the others go somewhere.
        val keys = listOf(
            Key.DirectionDown,
            Key.MoveEnd,
            Key.DirectionRight,
            Key.DirectionUp,
            Key.DirectionLeft,
            Key.MoveHome,
            Key.MoveHome,
            Key.DirectionUp,
            Key.DirectionLeft
        )
        keys.forEach { key -> press(key) }
        assertEquals(emptyList(), passed, "the document's keys that were passed on")
        onNodeWithTag(jsonRow("root")).assertIsFocused()
        press(Key.A)
        press(Key.B)
        assertEquals(listOf(Key.A, Key.B), passed)
    }

    /**
     * The document is one stop for Tab, however many lines it has: Tab comes to the line the focus was on last, the
     * first line before it was anywhere, and goes on to what lies after the view.
     */
    @Test
    fun the_document_is_one_stop_for_tab() = runComposeUiTest {
        setContent { TestTheme { Framed { JsonDoc(copyable = false) } } }
        onNodeWithTag(BEFORE).requestFocus()
        press(Key.Tab)
        onNodeWithTag(jsonRow("root")).assertIsFocused()
        press(Key.Tab)
        onNodeWithTag(AFTER).assertIsFocused()
        pressShiftTab()
        onNodeWithTag(jsonRow("root")).assertIsFocused()
        press(Key.DirectionDown)
        press(Key.DirectionDown)
        onNodeWithTag(jsonRow("/name")).assertIsFocused()
        press(Key.Tab)
        onNodeWithTag(AFTER).assertIsFocused()
        pressShiftTab()
        onNodeWithTag(jsonRow("/name")).assertIsFocused()
        pressShiftTab()
        onNodeWithTag(BEFORE).assertIsFocused()
    }

    /**
     * A list builds the lines on its screen, and a line that is not built cannot take the focus. Where the line Tab
     * stops on was scrolled away, Tab does not pass the document: it comes to the first line on the screen, and
     * that line is the stop from then on.
     */
    @Test
    fun tab_comes_to_a_line_on_the_screen_where_the_stop_is_scrolled_away() = runComposeUiTest {
        setContent { TestTheme { Framed { FarDocument() } } }
        val list = hasScrollAction() and hasAnyAncestor(hasTestTag(JSON_VIEW))
        onNode(list).performScrollToNode(hasTestTag(jsonRow("/numbers/150")))
        waitForIdle()
        onNodeWithTag(jsonRow("root")).assertDoesNotExist()
        onNodeWithTag(BEFORE).requestFocus()
        press(Key.Tab)
        val line = onNode(focusedJsonRow).assertIsDisplayed().fetchSemanticsNode()
        onNodeWithTag(AFTER).assertIsNotFocused()
        press(Key.Tab)
        onNodeWithTag(AFTER).assertIsFocused()
        pressShiftTab()
        assertEquals(line.id, onNode(focusedJsonRow).fetchSemanticsNode().id, "Tab came back to another line")
        pressShiftTab()
        onNodeWithTag(BEFORE).assertIsFocused()
        // The keys walk from there, as from any line.
        press(Key.Tab)
        val at = onNode(focusedJsonRow).fetchSemanticsNode().config.getOrNull(SemanticsProperties.TestTag).orEmpty()
        val number = at.substringAfterLast('/').toInt()
        press(Key.DirectionDown)
        onNodeWithTag(jsonRow("/numbers/${number + 1}")).assertIsFocused()
    }

    /** The button that copies is the view's second stop: Tab goes from the document to it, and on from it. */
    @Test
    fun tab_goes_from_the_document_to_the_button_that_copies() = runComposeUiTest {
        setKeyboardContent { TestTheme { Framed { JsonDoc() } } }
        onNodeWithTag(BEFORE).requestFocus()
        press(Key.Tab)
        onNodeWithTag(jsonRow("root")).assertIsFocused()
        press(Key.Tab)
        onNodeWithTag(JSON_COPY).assertIsFocused()
        press(Key.Tab)
        onNodeWithTag(AFTER).assertIsFocused()
    }

    /** A line that was pressed is where the reader is: Tab comes back to it. */
    @Test
    fun a_press_on_a_line_makes_it_the_stop() = runComposeUiTest {
        setContent { TestTheme { Framed { JsonDoc(copyable = false) } } }
        onNodeWithTag(jsonRow("/address")).performClick()
        onNodeWithTag(jsonRow("/address/city")).assertDoesNotExist()
        onNodeWithTag(BEFORE).requestFocus()
        press(Key.Tab)
        onNodeWithTag(jsonRow("/address")).assertIsFocused()
        press(Key.DirectionUp)
        onNodeWithTag(jsonRow("/tags/1")).assertIsFocused()
    }

    /**
     * When the line the focus was on is folded away with what held it, Tab stops on the line that folded it: the
     * nearest line before it that is still there.
     */
    @Test
    fun the_stop_goes_to_the_line_that_folded_it_away() = runComposeUiTest {
        var open by mutableStateOf(setOf("", "/tags", "/address"))
        setContent {
            TestTheme {
                Framed {
                    PantrixJsonView(
                        json = JSON_PERSON,
                        expanded = open,
                        onExpandedChange = { open = it },
                        copyable = false,
                        tagKey = "doc"
                    )
                }
            }
        }
        walkToJsonRow("/tags/1")
        onNodeWithTag(AFTER).requestFocus()
        open = setOf("", "/address")
        waitForIdle()
        onNodeWithTag(jsonRow("/tags/1")).assertDoesNotExist()
        pressShiftTab()
        onNodeWithTag(jsonRow("/tags")).assertIsFocused()
    }

    /** Presses [key] on whatever has the focus. */
    private fun ComposeUiTest.press(key: Key) {
        onNodeWithTag(JSON_VIEW).performKeyInput { pressKey(key) }
        waitForIdle()
    }

    /** Presses Tab with Shift held, which goes back a stop. */
    private fun ComposeUiTest.pressShiftTab() {
        onNodeWithTag(JSON_VIEW).performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Tab) } }
        waitForIdle()
    }

    /** A document whose last lines are far from its first, in a room that shows a few of them. */
    @Composable
    private fun FarDocument() {
        JsonDoc(json = FAR_DOCUMENT, modifier = Modifier.height(240.dp), copyable = false)
    }

    /** A page with something that takes the focus before the view and after it, to see where the focus goes. */
    @Composable
    private fun Framed(view: @Composable () -> Unit) {
        Column {
            Box(Modifier.testTag(BEFORE).size(20.dp).focusable())
            view()
            Box(Modifier.testTag(AFTER).size(20.dp).focusable())
        }
    }

    private companion object {
        const val BEFORE = "before"
        const val AFTER = "after"

        /** The lines of [JSON_PERSON] the focus can stand on, in their order. */
        val WALKED = listOf(
            "root",
            "/id",
            "/name",
            "/tags",
            "/tags/0",
            "/tags/1",
            "/address",
            "/address/city",
            "/address/zip",
            "/none",
            "/empty"
        )

        /** A document taller than a window, and of few enough lines to be built whole in a page that scrolls. */
        val LONG_DOCUMENT = """{"numbers":[${List(100) { it }.joinToString(",")}],"last":{"a":1}}"""

        /** A document whose last lines are three hundred lines from its first. */
        val FAR_DOCUMENT = """{"numbers":[${List(300) { it }.joinToString(",")}],"last":{"a":1}}"""
    }
}
