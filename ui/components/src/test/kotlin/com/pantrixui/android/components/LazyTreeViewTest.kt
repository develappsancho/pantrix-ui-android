package com.pantrixui.android.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.lazytreeview.PantrixLazyTreeView
import com.pantrixui.android.components.data.lazytreeview.TreeViewState
import com.pantrixui.android.components.data.lazytreeview.rememberTreeViewState
import com.pantrixui.android.components.data.treeview.TreeNode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * [TreeBehaviourTest] for the tree that scrolls, and what it does of its own: it composes the rows in view, brings a
 * row into view by its key and by the keys that walk to it, keeps the focus on a row scrolled away, sends Tab to a row
 * in view, and is as tall as its rows up to its room.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class LazyTreeViewTest : TreeBehaviourTest() {
    override val kind: TreeKind = LazyTree()

    /** A thousand rows, none of them a branch, and a closed branch with a row inside at their end. */
    private val many = List(ROWS) { TreeNode("n$it", "Row $it") } +
        TreeNode("closed", "Closed", listOf(TreeNode("inside", "Inside")))

    private lateinit var state: TreeViewState
    private lateinit var scope: CoroutineScope

    /** The thousand rows in a room [height] tall, given [state], with [expanded] open. */
    @Composable
    private fun Many(height: Dp = ROOM) {
        state = rememberTreeViewState()
        scope = rememberCoroutineScope()
        PantrixLazyTreeView(
            nodes = many,
            expanded = expanded,
            onExpandedChange = { expanded = it },
            modifier = Modifier.size(width = 300.dp, height = height),
            state = state,
            tagKey = KEY
        )
    }

    /** Brings the row of [key] into view, as a screen does from a press. */
    private fun ComposeUiTest.scrollTo(key: String) {
        scope.launch { state.scrollToKey(key) }
        waitForIdle()
    }

    /** How many rows are composed. */
    private fun ComposeUiTest.composed(): Int {
        val aRow = SemanticsMatcher("a row of the tree") {
            it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("$treeTag.Node_") == true
        }
        return onAllNodes(aRow, useUnmergedTree = true).fetchSemanticsNodes().size
    }

    /** A hundred thousand rows compose the dozen the room shows: 48dp each on Android, in 480dp. */
    @Test
    fun only_the_rows_in_view_are_composed() = runComposeUiTest {
        val nodes = List(HUNDRED_THOUSAND) { TreeNode("n$it", "Row $it") }
        expanded = emptySet()
        setContent {
            TestTheme {
                PantrixLazyTreeView(nodes, expanded, { expanded = it }, Modifier.size(300.dp, ROOM), tagKey = KEY)
            }
        }
        val rows = composed()
        assertTrue(rows in 10..12, "$rows rows composed")
        onNodeWithTag(row("n9")).assertIsDisplayed()
    }

    /**
     * A row below the view comes to its foot, one above to its top, one in view stays where it is, and one in a
     * closed branch is not brought, until the branch has been opened and the tree composed with it.
     */
    @Test
    fun scrolling_to_a_key_brings_its_row_into_view_by_the_shorter_way() = runComposeUiTest {
        expanded = emptySet()
        setContent { TestTheme { Many() } }
        val tree = onNodeWithTag(treeTag).getUnclippedBoundsInRoot()
        scrollTo("n500")
        assertEquals(tree.bottom, onNodeWithTag(row("n500")).getUnclippedBoundsInRoot().bottom, "below: to the foot")
        scrollTo("n100")
        assertEquals(tree.top, onNodeWithTag(row("n100")).getUnclippedBoundsInRoot().top, "above: to the top")
        val first = state.listState.firstVisibleItemIndex
        scrollTo("n105")
        assertEquals(first, state.listState.firstVisibleItemIndex, "in view: where it is")
        scrollTo("inside")
        assertEquals(first, state.listState.firstVisibleItemIndex, "closed away: not shown, not brought")
        expanded = setOf("closed")
        waitForIdle()
        scrollTo("inside")
        assertEquals(tree.bottom, onNodeWithTag(row("inside")).getUnclippedBoundsInRoot().bottom, "once shown")
    }

    /** A key asked for before the tree is first laid out, from the effect of a screen that shows it: a row in view. */
    @Test
    fun a_row_asked_for_before_the_first_layout_that_is_in_view_stays_where_it_is() = runComposeUiTest {
        expanded = emptySet()
        setContent {
            TestTheme {
                val tree = rememberTreeViewState()
                state = tree
                LaunchedEffect(Unit) { tree.scrollToKey("n3") }
                Rows(tree)
            }
        }
        assertEquals(0, state.listState.firstVisibleItemIndex)
    }

    /** A key asked for before the tree is composed at all waits for it, and its row comes into view once it is. */
    @Test
    fun a_key_asked_for_before_the_tree_is_composed_waits_for_it() = runComposeUiTest {
        expanded = emptySet()
        var shown by mutableStateOf(false)
        setContent {
            TestTheme {
                val tree = rememberTreeViewState()
                LaunchedEffect(Unit) { tree.scrollToKey("n500") }
                if (shown) Rows(tree)
            }
        }
        shown = true
        waitForIdle()
        val tree = onNodeWithTag(treeTag).getUnclippedBoundsInRoot()
        assertEquals(tree.bottom, onNodeWithTag(row("n500")).getUnclippedBoundsInRoot().bottom, "to the foot")
    }

    /** The thousand rows in a room as tall as [Many]'s, given [tree]. */
    @Composable
    private fun Rows(tree: TreeViewState) {
        PantrixLazyTreeView(
            nodes = many,
            expanded = expanded,
            onExpandedChange = { expanded = it },
            modifier = Modifier.size(width = 300.dp, height = ROOM),
            state = tree,
            tagKey = KEY
        )
    }

    /** End and Home walk to rows out of view: the tree scrolls to them, and they take the focus. */
    @Test
    fun the_keys_scroll_to_the_row_they_reach() = runComposeUiTest {
        expanded = emptySet()
        setKeyboardContent { TestTheme { Many() } }
        onNodeWithTag(row("n0")).requestFocus()
        press("n0", Key.MoveEnd)
        onNodeWithTag(row("closed")).assertIsFocused().assertIsDisplayed()
        press("closed", Key.MoveHome)
        onNodeWithTag(row("n0")).assertIsFocused().assertIsDisplayed()
        press("n0", Key.R)
        onNodeWithTag(row("n1")).assertIsFocused()
    }

    /**
     * A row that holds the focus keeps it while it is scrolled out of view: the arrow walks on from it, and the tree
     * scrolls back to the row it reaches.
     */
    @Test
    fun the_focus_stays_on_a_row_scrolled_out_of_view() = runComposeUiTest {
        expanded = emptySet()
        setKeyboardContent { TestTheme { Many() } }
        onNodeWithTag(row("n0")).requestFocus()
        press("n0", Key.DirectionDown)
        scrollTo("n500")
        // The row out of view has no place on the screen: the key goes to what has the focus, through the tree.
        onNodeWithTag(treeTag).performKeyInput { pressKey(Key.DirectionDown) }
        waitForIdle()
        onNodeWithTag(row("n2")).assertIsFocused().assertIsDisplayed()
    }

    /**
     * Tab comes back to the row it left while that row is in view, and to the first row in view once it has scrolled
     * away: the focus is not sent out of sight.
     */
    @Test
    fun tab_comes_to_a_row_in_view() = runComposeUiTest {
        expanded = emptySet()
        setKeyboardContent {
            TestTheme {
                Column {
                    Many(height = 320.dp)
                    Box(Modifier.size(10.dp).testTag(AFTER).focusable())
                }
            }
        }
        onNodeWithTag(row("n0")).requestFocus()
        press("n0", Key.DirectionDown)
        press("n1", Key.DirectionDown)
        press("n2", Key.Tab)
        onNodeWithTag(AFTER).assertIsFocused()
        backTab()
        onNodeWithTag(row("n2")).assertIsFocused()
        press("n2", Key.Tab)
        scrollTo("n500")
        backTab()
        val inView = state.listState.layoutInfo.visibleItemsInfo.map { it.key }
        val focused = onNode(isFocused()).fetchSemanticsNode().config[SemanticsProperties.TestTag]
        assertEquals(row(inView.first() as String), focused, "the first row in view, of $inView")
    }

    /** Without a height of its own the tree is as tall as its rows; given one, it is as tall as that. */
    @Test
    fun the_tree_is_as_tall_as_its_rows_up_to_its_room() = runComposeUiTest {
        var height by mutableStateOf<Dp?>(null)
        expanded = setOf("a")
        setContent {
            TestTheme {
                val room = height
                if (room == null) Tree() else Box(Modifier.size(300.dp, room)) { Many(room) }
            }
        }
        // Alpha open: Alpha, Apple, Avocado, Beta and Cherry, 48dp each on Android.
        val rows = onNodeWithTag(treeTag).getUnclippedBoundsInRoot()
        assertEquals(240.dp, rows.bottom - rows.top)
        height = 400.dp
        waitForIdle()
        val given = onNodeWithTag(treeTag).getUnclippedBoundsInRoot()
        assertEquals(400.dp, given.bottom - given.top)
    }

    private fun ComposeUiTest.backTab() {
        onNode(isFocused()).performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Tab) } }
        waitForIdle()
    }

    private companion object {
        const val ROWS = 1000
        const val HUNDRED_THOUSAND = 100_000
        val ROOM = 480.dp
    }
}
