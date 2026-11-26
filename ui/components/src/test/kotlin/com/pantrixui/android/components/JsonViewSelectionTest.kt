package com.pantrixui.android.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.jsonview.JsonViewState
import com.pantrixui.android.components.data.jsonview.PantrixJsonView
import com.pantrixui.android.testing.RecordingAnalytics
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A JSON view whose lines are selected, as a tree's rows are chosen: a press and Enter select a line, its chevron and
 * Space fold it, the line its caller says is shown selected, Tab comes to it, and the view's state brings the line of
 * a value into view by the shorter way, opening the way to it.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class JsonViewSelectionTest {
    private var selected by mutableStateOf<String?>(null)
    private val asked = mutableListOf<String>()
    private val select: (String) -> Unit = { path ->
        asked += path
        selected = path
    }
    private lateinit var scope: CoroutineScope
    private lateinit var page: ScrollState

    /** A press on a line asks for its path, and the line is selected once that is the path the view is given. */
    @Test
    fun a_press_on_a_line_selects_it_and_no_other() = runComposeUiTest {
        setContent { TestTheme { JsonDoc(selectedPath = selected, onSelect = select) } }
        onNodeWithTag(jsonRow("/name")).performClick()
        waitForIdle()
        assertEquals(listOf("/name"), asked)
        onNodeWithTag(jsonRow("/name")).assertIsSelected()
        onNodeWithTag(jsonRow("/id")).assertIsNotSelected()
        // A line that folds is selected by a press away from its chevron, and stays open.
        onNodeWithTag(jsonRow("/tags")).performClick()
        waitForIdle()
        assertEquals(listOf("/name", "/tags"), asked)
        onNodeWithTag(jsonRow("/tags")).assertIsSelected()
        onNodeWithTag(jsonRow("/name")).assertIsNotSelected()
        onNodeWithTag(jsonRow("/tags/0")).assertIsDisplayed()
    }

    /** The view changes nothing by itself: the line selected is the one its caller says, a press or no press. */
    @Test
    fun the_line_selected_is_the_one_the_caller_says() = runComposeUiTest {
        setContent { TestTheme { JsonDoc(selectedPath = selected, onSelect = { asked += it }) } }
        onNodeWithTag(jsonRow("/name")).performClick()
        waitForIdle()
        assertEquals(listOf("/name"), asked)
        onNodeWithTag(jsonRow("/name")).assertIsNotSelected()
        selected = "/address/city"
        waitForIdle()
        onNodeWithTag(jsonRow("/address/city")).assertIsSelected()
        selected = ""
        waitForIdle()
        onNodeWithTag(jsonRow("root")).assertIsSelected()
        onNodeWithTag(jsonRow("/address/city")).assertIsNotSelected()
    }

    /**
     * A press on the chevron of a line that folds, or a little past it, folds the line and selects nothing; a press
     * a little further on the line selects it.
     */
    @Test
    fun the_chevron_folds_a_line_and_the_rest_of_it_selects_it() = runComposeUiTest {
        setContent { TestTheme { JsonDoc(selectedPath = selected, onSelect = select) } }
        val chevron = jsonChevronOf("/tags")
        val middle = (chevron.top + chevron.bottom) / 2
        pressAt(chevron.left + JSON_CHEVRON / 2, middle)
        onNodeWithTag(jsonRow("/tags/0")).assertDoesNotExist()
        assertEquals(emptyList(), asked, "the chevron selected the line")
        // Half the gap after the chevron is the chevron's still.
        pressAt(chevron.right + JSON_GAP / 2 - 1.dp, middle)
        onNodeWithTag(jsonRow("/tags/0")).assertIsDisplayed()
        assertEquals(emptyList(), asked, "the room past the chevron selected the line")
        pressAt(chevron.right + JSON_GAP + 4.dp, middle)
        assertEquals(listOf("/tags"), asked)
        onNodeWithTag(jsonRow("/tags/0")).assertIsDisplayed()
    }

    /**
     * Enter selects the line the focus is on and Space folds it, where a press would take Space for Enter; on a line
     * that does not fold Space selects. The arrows walk and fold as they do in a view that does not select.
     */
    @Test
    fun enter_selects_space_folds_and_the_arrows_walk() = runComposeUiTest {
        setContent { TestTheme { JsonDoc(selectedPath = selected, onSelect = select) } }
        walkToJsonRow("/tags")
        press(Key.Enter)
        assertEquals(listOf("/tags"), asked)
        onNodeWithTag(jsonRow("/tags/0")).assertIsDisplayed()
        press(Key.Spacebar)
        onNodeWithTag(jsonRow("/tags/0")).assertDoesNotExist()
        onNodeWithTag(jsonRow("/tags")).assertIsFocused()
        press(Key.Spacebar)
        onNodeWithTag(jsonRow("/tags/0")).assertIsDisplayed()
        assertEquals(listOf("/tags"), asked, "Space selected a line that folds")
        press(Key.DirectionLeft)
        onNodeWithTag(jsonRow("/tags/0")).assertDoesNotExist()
        press(Key.DirectionDown)
        onNodeWithTag(jsonRow("/address")).assertIsFocused()
        walkToJsonRow("/id")
        press(Key.Spacebar)
        assertEquals(listOf("/tags", "/id"), asked)
    }

    /** Before the focus has been in the document, Tab comes to the selected line; afterwards, where the focus was. */
    @Test
    fun tab_comes_to_the_selected_line() = runComposeUiTest {
        selected = "/address/city"
        setContent { TestTheme { Framed { JsonDoc(selectedPath = selected, onSelect = select, copyable = false) } } }
        onNodeWithTag(BEFORE).requestFocus()
        press(Key.Tab)
        onNodeWithTag(jsonRow("/address/city")).assertIsFocused()
        press(Key.DirectionUp)
        press(Key.Tab)
        onNodeWithTag(AFTER).assertIsFocused()
        onNodeWithTag(BEFORE).requestFocus()
        press(Key.Tab)
        onNodeWithTag(jsonRow("/address")).assertIsFocused()
    }

    /**
     * A view that does not select still shows the line it is given as selected, and a screen reader is told so; a
     * press on a line that folds folds it, and no line is offered as one that is selected.
     */
    @Test
    fun a_view_that_does_not_select_shows_the_line_it_is_given() = runComposeUiTest {
        setContent { TestTheme { JsonDoc(selectedPath = "/name") } }
        onNodeWithTag(jsonRow("/name")).assertIsSelected()
        val id = onNodeWithTag(jsonRow("/id")).fetchSemanticsNode()
        assertNull(id.config.getOrNull(SemanticsProperties.Selected), "a line that is not selected is offered as one")
        onNodeWithTag(jsonRow("/tags")).performClick()
        waitForIdle()
        onNodeWithTag(jsonRow("/tags/0")).assertDoesNotExist()
    }

    /** A selection is reported as the view's `select`, with the level of the line and nothing of the document. */
    @Test
    fun a_selection_is_reported_with_the_line_s_level() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setContent { TestTheme(analytics = analytics) { JsonDoc(selectedPath = selected, onSelect = select) } }
        onNodeWithTag(jsonRow("/tags/0")).performClick()
        waitForIdle()
        val told = analytics.events.map { Told(it.component, it.action, it.testTag, it.props) }
        assertEquals(listOf(Told("JsonView", "select", JSON_VIEW, mapOf("level" to "2"))), told)
    }

    /**
     * A line below the view comes to its foot, one above to its top, one in view stays where it is; a path that
     * leads to nothing brings nothing and says so.
     */
    @Test
    fun a_line_is_brought_into_view_by_the_shorter_way() = runComposeUiTest {
        val state = JsonViewState()
        setContent { TestTheme { Room(state) } }
        val view = onNodeWithTag(JSON_VIEW).getUnclippedBoundsInRoot()
        assertTrue(scrollTo(state, "/numbers/150"))
        // The top and the foot are inside the room over the first line and under the last.
        assertEquals(view.bottom - JSON_EDGE - JSON_OVER, lineOf("/numbers/150").bottom, "below: to the foot")
        assertTrue(scrollTo(state, "/numbers/100"))
        assertEquals(view.top + JSON_EDGE + JSON_OVER, lineOf("/numbers/100").top, "above: to the top")
        val first = state.listState.firstVisibleItemIndex
        assertTrue(scrollTo(state, "/numbers/103"))
        assertEquals(first, state.listState.firstVisibleItemIndex, "in view: where it is")
        assertEquals(false, scrollTo(state, "/numbers/900"), "a path to nothing")
        assertEquals(false, scrollTo(state, "numbers"), "a path that is not one")
        assertEquals(first, state.listState.firstVisibleItemIndex, "a path to nothing scrolled the view")
    }

    /** A line folded away is shown first: the view that keeps what is open opens the way to it, as a reader would. */
    @Test
    fun the_way_to_a_folded_line_is_opened() = runComposeUiTest {
        val state = JsonViewState()
        setContent { TestTheme { Room(state, depth = 1) } }
        onNodeWithTag(jsonRow("/last/a")).assertDoesNotExist()
        assertTrue(scrollTo(state, "/last/a"))
        onNodeWithTag(jsonRow("/last/a")).assertIsDisplayed()
        // Only the way to it: what lies beside it stays as it was.
        onNodeWithTag(jsonRow("/numbers/0")).assertDoesNotExist()
    }

    /** The view that takes `expanded` asks its caller for the way, with the paths that lead to the value added. */
    @Test
    fun a_view_that_takes_expanded_asks_for_the_way() = runComposeUiTest {
        val state = JsonViewState()
        var open by mutableStateOf(setOf(""))
        val askedFor = mutableListOf<Set<String>>()
        setContent {
            TestTheme {
                scope = rememberCoroutineScope()
                PantrixJsonView(
                    json = FAR_DOCUMENT,
                    expanded = open,
                    onExpandedChange = {
                        askedFor += it
                        open = it
                    },
                    modifier = Modifier.height(ROOM),
                    copyable = false,
                    state = state,
                    tagKey = "doc"
                )
            }
        }
        assertTrue(scrollTo(state, "/numbers/250"))
        assertEquals(listOf(setOf("", "/numbers")), askedFor)
        onNodeWithTag(jsonRow("/numbers/250")).assertIsDisplayed()
    }

    /** A view as tall as its lines, in a page that scrolls, asks the page to bring the line into its view. */
    @Test
    fun in_a_page_that_scrolls_the_page_brings_the_line() = runComposeUiTest {
        val state = JsonViewState()
        setContent {
            TestTheme {
                scope = rememberCoroutineScope()
                page = rememberScrollState()
                Column(Modifier.testTag(PAGE).height(ROOM).verticalScroll(page)) {
                    JsonDoc(json = LONG_DOCUMENT, copyable = false, state = state)
                }
            }
        }
        assertTrue(scrollTo(state, "/numbers/60"))
        val room = onNodeWithTag(PAGE).getUnclippedBoundsInRoot()
        val line = lineOf("/numbers/60")
        assertTrue(line.top >= room.top && line.bottom <= room.bottom, "the line $line is not in the page's view $room")
        assertTrue(page.value > 0, "the page did not scroll")
    }

    /** Brings the line of [path] into view as a screen does, from a coroutine of its own, and says what it said. */
    private fun ComposeUiTest.scrollTo(
        state: JsonViewState,
        path: String
    ): Boolean {
        var brought: Boolean? = null
        scope.launch { brought = state.scrollToPath(path) }
        waitForIdle()
        return brought ?: error("the line of $path was not brought")
    }

    private fun ComposeUiTest.lineOf(path: String) = onNodeWithTag(jsonRow(path)).getUnclippedBoundsInRoot()

    /** Presses the screen at a point given in dp from the root's corner. */
    private fun ComposeUiTest.pressAt(
        x: Dp,
        y: Dp
    ) {
        onRoot().performTouchInput { click(Offset(x.toPx(), y.toPx())) }
        waitForIdle()
    }

    private fun ComposeUiTest.press(key: Key) {
        onNodeWithTag(JSON_VIEW).performKeyInput { pressKey(key) }
        waitForIdle()
    }

    /** [FAR_DOCUMENT] in a room that shows a few of its lines, given [state], open down to [depth]. */
    @Composable
    private fun Room(
        state: JsonViewState,
        depth: Int = Int.MAX_VALUE
    ) {
        scope = rememberCoroutineScope()
        JsonDoc(json = FAR_DOCUMENT, modifier = Modifier.height(ROOM), depth = depth, copyable = false, state = state)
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
        const val PAGE = "page"
        val ROOM = 240.dp

        /** A document of few enough lines to be built whole in a page that scrolls, and taller than the page. */
        val LONG_DOCUMENT = """{"numbers":[${List(100) { it }.joinToString(",")}]}"""

        /** A document whose last lines are three hundred lines from its first. */
        val FAR_DOCUMENT = """{"numbers":[${List(300) { it }.joinToString(",")}],"last":{"a":1}}"""
    }
}
