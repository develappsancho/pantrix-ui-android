package com.pantrixui.android.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.treeview.TreeNode
import com.pantrixui.android.components.data.treeview.TreeRowAction
import com.pantrixui.android.components.data.treeview.TreeSelection
import com.pantrixui.android.components.data.treeview.TreeViewStyle
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.typography.TypeRole
import com.pantrixui.android.testing.RecordingAnalytics
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A tree on the screen, either of the two of one kind of row: what a press does in each way of choosing, what a
 * screen reader is told and offered, the keys, a branch that loads, a filter, what a row holds, and the rows' sizes.
 * The tree is Alpha with Apple and Avocado, Avocado with Ash under it; Beta with Banana; and Cherry. Alpha is open.
 */
@OptIn(ExperimentalTestApi::class)
abstract class TreeBehaviourTest {
    /** The tree under test. */
    internal abstract val kind: TreeKind

    protected val tree = listOf(
        TreeNode(
            "a",
            "Alpha",
            listOf(TreeNode("a1", "Apple"), TreeNode("a2", "Avocado", listOf(TreeNode("a2x", "Ash"))))
        ),
        TreeNode("b", "Beta", listOf(TreeNode("b1", "Banana"))),
        TreeNode("c", "Cherry")
    )
    protected val analytics = RecordingAnalytics()
    protected var expanded by mutableStateOf(setOf("a"))
    protected var selected by mutableStateOf(emptySet<String>())

    @Composable
    protected fun Tree(
        selection: TreeSelection = TreeSelection.None,
        nodes: List<TreeNode> = tree,
        loading: Set<String> = emptySet(),
        filter: String = "",
        choosing: Boolean = true,
        trailing: (@Composable RowScope.(TreeNode) -> Unit)? = null,
        style: TreeViewStyle? = null,
        rowAction: ((TreeNode) -> TreeRowAction?)? = null
    ) {
        kind.Draw(
            nodes = nodes,
            expanded = expanded,
            onExpandedChange = { expanded = it },
            selection = selection,
            selected = selected,
            onSelectionChange = if (choosing) ({ selected = it }) else null,
            loading = loading,
            filter = filter,
            trailing = trailing,
            style = style,
            tagKey = KEY,
            rowAction = rowAction
        )
    }

    protected fun ComposeUiTest.press(key: String) {
        onNodeWithTag(row(key)).performClick()
        waitForIdle()
    }

    protected fun ComposeUiTest.shows(key: String): Boolean =
        onAllNodesWithTagCount(row(key)) > 0

    private fun ComposeUiTest.onAllNodesWithTagCount(tag: String): Int =
        onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().size

    protected fun ComposeUiTest.press(
        on: String,
        key: Key
    ) {
        onNodeWithTag(row(on)).performKeyInput { pressKey(key) }
        waitForIdle()
    }

    private fun told(): List<String> {
        assertTrue(
            analytics.events.all { it.component == kind.component && it.testTag == treeTag },
            "the tree's own events: ${analytics.events}"
        )
        return analytics.events.map { "${it.action} ${it.props["node"]}" }
    }

    /**
     * Where nothing is chosen, a press on a branch opens it, and on an open one closes it; a press on a leaf does
     * nothing. Each is reported with the node's key.
     */
    @Test
    fun a_press_on_a_branch_opens_it_and_on_an_open_one_closes_it() = runComposeUiTest {
        setContent { TestTheme(analytics = analytics) { Tree() } }
        press("b")
        assertEquals(setOf("a", "b"), expanded)
        assertTrue(shows("b1"), "Banana under Beta")
        press("a")
        assertEquals(setOf("b"), expanded)
        assertTrue(!shows("a1"), "Apple closed away")
        press("c")
        assertEquals(setOf("b"), expanded, "a leaf")
        assertEquals(listOf("expand b", "collapse a"), told())
    }

    /**
     * Where one row is chosen, a press chooses it and its twisty opens it: a press on the chosen row again is no
     * news. The chosen row is selected to a screen reader.
     */
    @Test
    fun a_press_chooses_a_row_and_its_twisty_opens_it() = runComposeUiTest {
        setContent { TestTheme(analytics = analytics) { Tree(TreeSelection.Single) } }
        press("b")
        assertEquals(setOf("b"), selected)
        assertEquals(setOf("a"), expanded, "chosen, not opened")
        onNodeWithTag(twisty("b"), useUnmergedTree = true).performClick()
        waitForIdle()
        assertEquals(setOf("a", "b"), expanded)
        assertEquals(setOf("b"), selected, "opened, chosen as it was")
        press("b")
        assertEquals(true, configOf(row("b"))[SemanticsProperties.Selected])
        assertEquals(false, configOf(row("c"))[SemanticsProperties.Selected])
        assertEquals(listOf("select b", "expand b"), told())
    }

    /**
     * Where rows are chosen, the room at a row's start up to its twisty and half a gap past it opens and closes the
     * branch, all the row's height and from the right too: a finger's room around a small chevron. Past it, a press
     * chooses the row.
     */
    @Test
    fun the_row_s_start_opens_the_branch_where_rows_are_chosen() = runComposeUiTest {
        var direction by mutableStateOf(LayoutDirection.Ltr)
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides direction) { Tree(TreeSelection.Single) }
            }
        }

        // On Android the padding is 8dp, the twisty 20dp and the gap 8dp: the room ends 32dp in.
        fun tap(dpIn: Float) {
            onNodeWithTag(row("b")).performTouchInput {
                val x = dpIn.dp.toPx()
                click(Offset(if (direction == LayoutDirection.Rtl) width - x else x, height - 2f))
            }
            waitForIdle()
        }
        tap(2f)
        assertEquals(setOf("a", "b"), expanded, "at the row's very start, near its foot")
        assertEquals(emptySet(), selected)
        tap(31f)
        assertEquals(setOf("a"), expanded, "half a gap past the twisty")
        tap(40f)
        assertEquals(setOf("b"), selected, "past it, the row is chosen")
        // A level down the room is a level's indent wider: Avocado's ends 56dp in.
        onNodeWithTag(row("a2")).performTouchInput { click(Offset(50.dp.toPx(), height / 2f)) }
        waitForIdle()
        assertEquals(setOf("a", "a2"), expanded, "Avocado opened a level down")
        // A leaf has no such room: a press at its start chooses it.
        onNodeWithTag(row("c")).performTouchInput { click(Offset(2.dp.toPx(), height / 2f)) }
        waitForIdle()
        assertEquals(setOf("c"), selected, "Cherry chosen")
        assertEquals(setOf("a", "a2"), expanded, "and nothing opened")
        expanded = setOf("a")
        direction = LayoutDirection.Rtl
        waitForIdle()
        tap(10f)
        assertEquals(setOf("a", "b"), expanded, "from the right")
    }

    /**
     * With checkboxes a press checks what is under the row, and the row says how it is checked; a branch with some
     * of its children checked is neither.
     */
    @Test
    fun a_press_checks_a_row_and_what_is_under_it() = runComposeUiTest {
        if (!kind.readsEveryNode) return@runComposeUiTest
        setContent { TestTheme(analytics = analytics) { Tree(TreeSelection.Checkbox) } }
        press("a")
        assertEquals(setOf("a", "a1", "a2", "a2x"), selected)
        assertEquals(ToggleableState.On, configOf(row("a"))[SemanticsProperties.ToggleableState])
        assertEquals(ToggleableState.Off, configOf(row("b"))[SemanticsProperties.ToggleableState])
        press("a1")
        assertEquals(setOf("a2", "a2x"), selected)
        assertEquals(ToggleableState.Indeterminate, configOf(row("a"))[SemanticsProperties.ToggleableState])
        assertEquals(listOf("check a", "uncheck a1"), told())
    }

    /**
     * A node that cannot be chosen cannot be pressed to be, and its twisty still opens it; where nothing is chosen
     * its press opens it as any branch's does. A tree that is given no way to tell a choice opens and closes too.
     */
    @Test
    fun a_node_that_cannot_be_chosen_still_opens() = runComposeUiTest {
        val locked = listOf(TreeNode("b", "Beta", listOf(TreeNode("b1", "Banana")), enabled = false))
        var selection by mutableStateOf(TreeSelection.Single)
        var choosing by mutableStateOf(true)
        setContent { TestTheme { Tree(selection, nodes = locked, choosing = choosing) } }
        onNodeWithTag(row("b")).assertIsNotEnabled()
        press("b")
        assertEquals(emptySet(), selected)
        onNodeWithTag(twisty("b"), useUnmergedTree = true).performClick()
        waitForIdle()
        assertTrue("b" in expanded, "its twisty opens it")
        selection = TreeSelection.None
        waitForIdle()
        press("b")
        assertTrue("b" !in expanded, "a press closes it where nothing is chosen")
        if (kind.readsEveryNode) {
            selection = TreeSelection.Checkbox
            waitForIdle()
            onNodeWithTag(row("b")).assertIsNotEnabled()
            press("b")
            assertEquals(emptySet(), selected, "nor checked")
        }
        choosing = false
        waitForIdle()
        press("b")
        assertTrue("b" in expanded, "and where the caller takes no choice")
    }

    /**
     * A screen reader is told a row's label and what stands at its end as they are written, with no name of the
     * row's own to read them twice; and in its state how many children a closed branch has and how deep the row
     * stands, while the act a branch offers, to be opened or closed, says whether it is open.
     */
    @Test
    fun a_screen_reader_hears_the_label_the_count_and_the_level() = runComposeUiTest {
        val files = tree + TreeNode("f", "App.kt", trailing = "4 KB")
        setContent { TestTheme { Tree(nodes = files) } }

        fun state(key: String): String? = configOf(row(key)).getOrNull(SemanticsProperties.StateDescription)
        assertEquals("Level 1", state("a"), "its act says it is open")
        assertEquals("Items: 1, Level 2", state("a2"))
        assertEquals("Level 2", state("a1"), "a leaf is neither open nor closed")
        assertEquals(listOf("App.kt", "4 KB"), configOf(row("f"))[SemanticsProperties.Text].map { it.text })
        assertNull(configOf(row("f")).getOrNull(SemanticsProperties.ContentDescription), "no name of its own")
        assertNull(configOf(row("c")).getOrNull(SemanticsActions.Expand), "a leaf does not open")
        onNodeWithTag(row("b")).performSemanticsAction(SemanticsActions.Expand)
        waitForIdle()
        assertTrue("b" in expanded)
        onNodeWithTag(row("a")).performSemanticsAction(SemanticsActions.Collapse)
        waitForIdle()
        assertTrue("a" !in expanded)
    }

    /** A branch whose children load has a spinner in its twisty's place, which a screen reader hears with the row. */
    @Test
    fun a_branch_that_loads_has_a_spinner_for_its_twisty() = runComposeUiTest {
        val later = listOf(TreeNode("l", "Later", hasChildren = true))
        var loading by mutableStateOf(setOf("l"))
        setContent { TestTheme { Tree(nodes = later, loading = loading) } }
        val spinner = hasAnyAncestor(hasTestTag(twisty("l"))) and hasContentDescription("Loading")
        assertEquals(1, onAllNodes(spinner, useUnmergedTree = true).fetchSemanticsNodes().size)
        assertTrue("Loading" in heard(row("l")), heard(row("l")))
        assertEquals("Level 1", configOf(row("l"))[SemanticsProperties.StateDescription], "no count of what is to come")
        loading = emptySet()
        waitForIdle()
        assertEquals(0, onAllNodes(spinner, useUnmergedTree = true).fetchSemanticsNodes().size)
        press("l")
        assertTrue("l" in expanded, "a branch with nothing in it yet opens")
    }

    /**
     * A branch whose children are still to come says how many it will have where its node knows, and a node's own
     * count goes before the one of what stands under it.
     */
    @Test
    fun a_branch_still_to_come_says_how_many_children_it_will_have() = runComposeUiTest {
        val later = listOf(
            TreeNode("l", "Later", hasChildren = true, childCount = 26_795),
            TreeNode("o", "Own", listOf(TreeNode("o1", "One")), childCount = 4)
        )
        setContent { TestTheme { Tree(nodes = later) } }
        assertEquals("Items: 26795, Level 1", configOf(row("l"))[SemanticsProperties.StateDescription])
        assertEquals("Items: 4, Level 1", configOf(row("o"))[SemanticsProperties.StateDescription])
    }

    /**
     * The arrows walk the rows: down and up, out to the branch a row stands in and closed, open and in again, to the
     * end and home; the number pad's star opens the branches beside the row.
     */
    @Test
    fun the_keys_walk_the_rows_and_open_and_close_them() = runComposeUiTest {
        setKeyboardContent { TestTheme { Tree() } }
        onNodeWithTag(row("a")).requestFocus()
        press("a", Key.DirectionDown)
        onNodeWithTag(row("a1")).assertIsFocused()
        press("a1", Key.DirectionLeft)
        onNodeWithTag(row("a")).assertIsFocused()
        press("a", Key.DirectionLeft)
        assertEquals(emptySet(), expanded, "closed")
        press("a", Key.DirectionRight)
        assertEquals(setOf("a"), expanded, "open again")
        press("a", Key.DirectionRight)
        onNodeWithTag(row("a1")).assertIsFocused()
        press("a1", Key.MoveEnd)
        onNodeWithTag(row("c")).assertIsFocused()
        press("c", Key.MoveHome)
        onNodeWithTag(row("a")).assertIsFocused()
        press("a", Key.NumPadMultiply)
        assertEquals(setOf("a", "b"), expanded, "every branch beside Alpha")
    }

    /** A letter goes to the next row whose label starts with it; with Ctrl held it is not the tree's. */
    @Test
    fun a_letter_goes_to_the_row_it_starts() = runComposeUiTest {
        setKeyboardContent { TestTheme { Tree() } }
        onNodeWithTag(row("a")).requestFocus()
        press("a", Key.B)
        onNodeWithTag(row("b")).assertIsFocused()
        onNodeWithTag(row("b")).performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.C) } }
        waitForIdle()
        onNodeWithTag(row("b")).assertIsFocused()
        press("b", Key.C)
        onNodeWithTag(row("c")).assertIsFocused()
    }

    /**
     * Keys pressed faster than the frames come go on from where the ones before them lead, and not from the row the
     * focus still stands on: each is one step.
     */
    @Test
    fun keys_faster_than_the_frames_each_take_a_step() = runComposeUiTest {
        setContent { TestTheme { Tree() } }
        onNodeWithTag(row("a")).requestFocus()
        waitForIdle()
        val events = onNodeWithTag(row("a"))
        mainClock.autoAdvance = false
        events.performKeyInput { repeat(2) { pressKey(Key.DirectionDown) } }
        mainClock.autoAdvance = true
        waitForIdle()
        onNodeWithTag(row("a2")).assertIsFocused()
    }

    /** A key walks the tree as it goes down, once: as it comes up again it is not the tree's. */
    @Test
    fun a_key_walks_the_tree_as_it_goes_down() = runComposeUiTest {
        setKeyboardContent { TestTheme { Tree() } }
        onNodeWithTag(row("a")).requestFocus()
        onNodeWithTag(row("a")).performKeyInput { keyDown(Key.DirectionDown) }
        waitForIdle()
        onNodeWithTag(row("a1")).assertIsFocused()
        onNodeWithTag(row("a1")).performKeyInput { keyUp(Key.DirectionDown) }
        waitForIdle()
        onNodeWithTag(row("a1")).assertIsFocused()
    }

    /**
     * Tab comes back to the row the focus stood on, though what is chosen changed since; and a row the keys sent
     * the focus to takes it once: built again later, it does not take it back.
     */
    @Test
    fun tab_comes_back_to_where_the_focus_stood() = runComposeUiTest {
        selected = setOf("b")
        setKeyboardContent {
            TestTheme {
                Column {
                    Tree(TreeSelection.Single)
                    Box(Modifier.size(10.dp).testTag(AFTER).focusable())
                }
            }
        }
        onNodeWithTag(row("b")).requestFocus()
        press("b", Key.Tab)
        onNodeWithTag(AFTER).assertIsFocused()
        selected = setOf("c")
        waitForIdle()
        onNodeWithTag(AFTER).performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Tab) } }
        waitForIdle()
        onNodeWithTag(row("b")).assertIsFocused()
        // Sent down to Apple, the focus leaves the tree; Apple closed away and shown again keeps it where it is.
        press("b", Key.MoveHome)
        press("a", Key.DirectionDown)
        press("a1", Key.Tab)
        onNodeWithTag(AFTER).assertIsFocused()
        onNodeWithTag(row("a")).performSemanticsAction(SemanticsActions.Collapse)
        waitForIdle()
        onNodeWithTag(row("a")).performSemanticsAction(SemanticsActions.Expand)
        waitForIdle()
        onNodeWithTag(AFTER).assertIsFocused()
    }

    /** The tree is one thing for a screen reader to walk through. */
    @Test
    fun a_tree_is_one_traversal_group() = runComposeUiTest {
        setContent { TestTheme { Tree() } }
        assertEquals(true, configOf(treeTag)[SemanticsProperties.IsTraversalGroup])
    }

    /** Two nodes with one key are refused where the tree is called, however deep, and the tree says which key. */
    @Test
    fun two_nodes_with_one_key_are_refused_as_the_tree_is_composed() = runComposeUiTest {
        if (!kind.readsEveryNode) return@runComposeUiTest
        val twice = listOf(TreeNode("x", "X"), TreeNode("y", "Y", listOf(TreeNode("x", "Z"))))
        val refused = assertFailsWith<IllegalArgumentException> { setContent { TestTheme { Tree(nodes = twice) } } }
        assertEquals("No two nodes of a tree have one key: [x]", refused.message)
    }

    /** From the right, the left arrow opens a branch and the right one closes it. */
    @Test
    fun from_the_right_the_arrows_along_the_row_change_places() = runComposeUiTest {
        expanded = emptySet()
        setKeyboardContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { Tree() }
            }
        }
        onNodeWithTag(row("a")).requestFocus()
        press("a", Key.DirectionLeft)
        assertEquals(setOf("a"), expanded)
        press("a", Key.DirectionLeft)
        onNodeWithTag(row("a1")).assertIsFocused()
        press("a1", Key.DirectionRight)
        press("a", Key.DirectionRight)
        assertEquals(emptySet(), expanded)
    }

    /**
     * The tree is one stop for Tab: the first row, or the chosen one, and after the keys walked it the row they
     * stopped on. Tab goes on past the tree from there, and back into it to the same row.
     */
    @Test
    fun the_tree_is_one_stop_for_tab() = runComposeUiTest {
        selected = setOf("b")
        setKeyboardContent {
            TestTheme {
                Column {
                    Box(Modifier.size(10.dp).testTag(BEFORE).focusable())
                    Tree(TreeSelection.Single)
                    Box(Modifier.size(10.dp).testTag(AFTER).focusable())
                }
            }
        }
        onNodeWithTag(BEFORE).requestFocus()
        onNodeWithTag(BEFORE).performKeyInput { pressKey(Key.Tab) }
        waitForIdle()
        onNodeWithTag(row("b")).assertIsFocused()
        press("b", Key.DirectionDown)
        onNodeWithTag(row("c")).assertIsFocused()
        press("c", Key.Tab)
        onNodeWithTag(AFTER).assertIsFocused()
        onNodeWithTag(AFTER).performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Tab) } }
        waitForIdle()
        onNodeWithTag(row("c")).assertIsFocused()
    }

    /**
     * A filter shows what holds it and the branches it stands in, with the letters that hold it marked; a branch it
     * opened closes for the reader, and opens again, and a new filter opens it anew.
     */
    @Test
    fun a_filter_marks_what_it_found_and_a_branch_it_opened_closes_for_the_reader() = runComposeUiTest {
        if (!kind.readsEveryNode) return@runComposeUiTest
        expanded = emptySet()
        var filter by mutableStateOf("an")
        setContent { TestTheme(analytics = analytics) { Tree(filter = filter) } }
        assertTrue(shows("b") && shows("b1") && !shows("a") && !shows("c"))
        val marks = onNodeWithText("Banana", useUnmergedTree = true).fetchSemanticsNode()
            .config[SemanticsProperties.Text].single().spanStyles.map { it.start until it.end }
        assertEquals(listOf(1 until 3, 3 until 5), marks)
        press("b")
        assertTrue(!shows("b1"), "closed for the reader")
        assertEquals(emptySet(), expanded, "nothing asked of the caller")
        press("b")
        assertTrue(shows("b1"), "open again")
        assertEquals(emptySet(), expanded, "and nothing asked of the caller again")
        press("b")
        filter = "ban"
        waitForIdle()
        assertTrue(shows("b1"), "a new filter opens it anew")
        filter = ""
        waitForIdle()
        assertTrue(shows("a") && !shows("b1"), "no filter: as the caller has it")
        assertEquals(listOf("collapse b", "expand b", "collapse b"), told())
    }

    /**
     * A row is as tall as Android's list row and its touch target, and each level steps in by Android's indent.
     */
    @Test
    fun rows_are_android_s_and_step_in_a_level_at_a_time() = runComposeUiTest {
        val nodes = tree + listOf(
            TreeNode("f", "Folder", icon = PantrixIcons.Folder),
            TreeNode("s", "Sizes", trailing = "9 KB"),
            TreeNode("long", "A label long enough to want two lines in a box this narrow, and more")
        )
        setContent { TestTheme { Box(Modifier.width(300.dp).testTag(BOX)) { Tree(nodes = nodes) } } }
        val height = 48.dp
        val indent = 24.dp
        val alpha = boundsOf(row("a"))
        assertEquals(height, alpha.bottom - alpha.top, "a row")
        val step = leftOf("Apple") - leftOf("Alpha")
        assertEquals(indent.value, step.value, 0.5f, "a level in")
        assertEquals(boundsOf(treeTag).left, boundsOf(row("a1")).left, "a row's fill spans the tree")
        assertEquals(boundsOf(treeTag).right, boundsOf(row("a1")).right, "to its end")
        assertEquals(boundsOf(BOX).right, boundsOf(treeTag).right, "as wide as its room")
        val gap = 8.dp
        val twistyBox = boundsOf(twisty("a"))
        assertEquals(gap.value, (leftOf("Alpha") - twistyBox.right).value, 0.5f, "the gap")
        val middle = (alpha.top + alpha.bottom) / 2
        assertEquals(middle.value, ((twistyBox.top + twistyBox.bottom) / 2).value, 0.5f, "in the middle")
        val icon = 20.dp
        assertEquals((icon + gap).value, (leftOf("Folder") - leftOf("Cherry")).value, 0.5f, "an icon")
        val sizes = onNodeWithText("9 KB", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val pad = 8.dp
        val end = (boundsOf(treeTag).right - pad).value
        assertEquals(end, sizes.right.value, 0.5f, "at the row's end")
        val long = boundsOf(row("long"))
        assertEquals(height, long.bottom - long.top, "a long label on one line")
    }

    /**
     * A node's styled label is drawn in its own styles, and what a filter finds is marked over them; a screen reader
     * reads the label. A styled label that is not the label's text is refused as the node is made.
     */
    @Test
    fun a_styled_label_keeps_its_styles_under_what_a_filter_marks() = runComposeUiTest {
        if (!kind.readsEveryNode) return@runComposeUiTest
        val key = SpanStyle(color = Color(0xFF0055AA))
        val styled = TreeNode(
            "n",
            "name: 1",
            styledLabel = buildAnnotatedString {
                withStyle(key) { append("name") }
                append(": 1")
            }
        )
        var filter by mutableStateOf("")
        setContent { TestTheme { Tree(nodes = listOf(styled), filter = filter) } }

        fun spans() = onNodeWithText("name: 1", useUnmergedTree = true).fetchSemanticsNode()
            .config[SemanticsProperties.Text].single().spanStyles
        assertEquals(listOf(key to (0 until 4)), spans().map { it.item to (it.start until it.end) })
        filter = "me"
        waitForIdle()
        val marked = spans().map { it.start until it.end }
        assertEquals(listOf(0 until 4, 2 until 4), marked, "its own style, and the mark over it")
        assertEquals(listOf("name: 1"), configOf(row("n"))[SemanticsProperties.Text].map { it.text })
        val refused = assertFailsWith<IllegalArgumentException> {
            TreeNode("x", "name", styledLabel = AnnotatedString("nom"))
        }
        assertEquals("A node's styledLabel is its label in styles: 'nom' is not 'name'", refused.message)
    }

    /** The labels are set in the style's type: the body's by default, and the code's where the style says so. */
    @Test
    fun the_labels_are_set_in_the_style_s_type() = runComposeUiTest {
        var style by mutableStateOf<TreeViewStyle?>(null)
        var body: TextStyle? = null
        var code: TextStyle? = null
        setContent {
            TestTheme {
                body = PantrixTheme.typography.body
                code = PantrixTheme.typography.code
                Tree(style = style)
            }
        }

        fun written() = onNodeWithText("Alpha", useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(body?.fontFamily, written().fontFamily)
        assertEquals(body?.fontSize, written().fontSize)
        style = TreeViewStyle(labelRole = TypeRole.Code)
        waitForIdle()
        assertEquals(code?.fontFamily, written().fontFamily)
        assertEquals(code?.fontSize, written().fontSize)
    }

    /**
     * What the tree draws at a row's end stands there, after the node's own trailing text, and is read with the row:
     * one thing to a screen reader.
     */
    @Test
    fun what_the_tree_draws_at_a_row_s_end_is_read_with_the_row() = runComposeUiTest {
        val files = listOf(TreeNode("f", "App.kt", trailing = "4 KB"))
        setContent {
            TestTheme {
                Box(Modifier.width(300.dp).testTag(BOX)) {
                    Tree(nodes = files, trailing = { node -> PantrixText(text = "kind of ${node.key}") })
                }
            }
        }
        val heard = configOf(row("f"))[SemanticsProperties.Text].map { it.text }
        assertEquals(listOf("App.kt", "4 KB", "kind of f"), heard)
        val kind = onNodeWithText("kind of f", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val size = onNodeWithText("4 KB", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue(kind.left >= size.right, "after the node's own text")
        // On Android a row's padding is 8dp.
        assertEquals((boundsOf(treeTag).right - 8.dp).value, kind.right.value, 0.5f, "at the row's end")
    }

    /**
     * A row's action stands at its end: a press runs it, reported as the tree's `action` with the node's key, and
     * leaves the row unchosen. A row with none has no button.
     */
    @Test
    fun a_press_on_a_row_s_action_runs_it_and_does_not_choose_the_row() = runComposeUiTest {
        val opened = mutableListOf<String>()
        setContent {
            TestTheme(analytics = analytics) { Tree(selection = TreeSelection.Single, rowAction = linksOf(opened)) }
        }
        onNodeWithTag(action("a1"), useUnmergedTree = true).performClick()
        waitForIdle()
        assertEquals(listOf("a1"), opened)
        assertEquals(emptySet(), selected, "the row is not chosen")
        assertEquals(listOf("action a1"), told())
        assertEquals(0, onAllNodesWithTagCount(action("c")), "a row with no action has no button")
        val button = onNodeWithTag(action("a1"), useUnmergedTree = true).getUnclippedBoundsInRoot()
        val label = onNodeWithText("Apple", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue((button.left + button.right) / 2 > label.right, "the button stands after the label")
    }

    /**
     * A row's action ends where what the row ends with ends, 8dp in on Android, and a finger is taken by it as far as
     * the platform's 48dp target around its icon: into the row's end padding, and over the gap before it. Past that,
     * a press is the row's.
     */
    @Test
    fun a_row_s_action_ends_with_the_row_and_is_pressed_in_the_touch_target() = runComposeUiTest {
        val opened = mutableListOf<String>()
        setContent {
            TestTheme {
                Box(Modifier.width(300.dp)) { Tree(selection = TreeSelection.Single, rowAction = linksOf(opened)) }
            }
        }
        val button = onNodeWithTag(action("a1"), useUnmergedTree = true).getUnclippedBoundsInRoot()
        val end = boundsOf(row("a1")).right
        assertEquals(end.value, button.right.value, 0.5f, "the button's end")
        assertEquals(48f, (button.right - button.left).value, 0.5f, "the button's width")
        // The icon draws a little inside its 20dp, and ends where the row's padding begins.
        val drawn = onNodeWithTag(row("a1")).captureToImage().toPixelMap()
        val ink = assertNotNull(drawn.boundsOfAnythingBut(drawn[drawn.width - 1, 0]), "nothing drawn in the row")
        val iconEnd = with(density) { ink.right.toDp() } + boundsOf(row("a1")).left
        assertTrue(iconEnd in (end - 12.dp)..(end - 8.dp), "the icon ends at $iconEnd, the row at $end")

        fun touch(fromTheEnd: Dp) = onNodeWithTag(row("a1")).performTouchInput {
            click(Offset(width - fromTheEnd.toPx(), height / 2f))
        }
        touch(1.dp)
        touch(46.dp)
        waitForIdle()
        assertEquals(listOf("a1", "a1"), opened, "a touch in the padding and one over the gap")
        assertEquals(emptySet(), selected, "the row is not chosen")
        touch(52.dp)
        waitForIdle()
        assertEquals(listOf("a1", "a1"), opened, "a touch past the target")
        assertEquals(setOf("a1"), selected, "chooses the row")
    }

    /** Shift+Enter on the row that has the focus runs its action without choosing it; Enter still chooses it. */
    @Test
    fun shift_and_enter_run_a_row_s_action() = runComposeUiTest {
        val opened = mutableListOf<String>()
        setKeyboardContent {
            TestTheme {
                Tree(selection = TreeSelection.Single, rowAction = linksOf(opened))
            }
        }
        onNodeWithTag(row("a")).requestFocus()
        onNodeWithTag(row("a")).performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Enter) } }
        waitForIdle()
        assertEquals(listOf("a"), opened)
        assertEquals(emptySet(), selected, "Shift+Enter does not choose the row")
        onNodeWithTag(row("a")).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        assertEquals(setOf("a"), selected, "Enter still does")
        assertEquals(listOf("a"), opened, "and runs no action")
    }

    /** A screen reader is offered a row's action among the row's own, under its label, and is not given the button. */
    @Test
    fun a_screen_reader_is_offered_a_row_s_action_under_its_label() = runComposeUiTest {
        val opened = mutableListOf<String>()
        setContent { TestTheme { Tree(rowAction = linksOf(opened)) } }
        val actions = configOf(row("a1"))[SemanticsActions.CustomActions]
        assertEquals(listOf(OPEN_LINK), actions.map { it.label })
        assertTrue(actions.single().action())
        assertEquals(listOf("a1"), opened)
        onNodeWithTag(action("a1"), useUnmergedTree = true)
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.HideFromAccessibility))
        assertTrue(SemanticsActions.CustomActions !in configOf(row("c")), "a row with no action offers none")
    }

    /** A link's action on Alpha and on Apple, which [opened] is told of; the other rows have none. */
    private fun linksOf(opened: MutableList<String>): (TreeNode) -> TreeRowAction? = { node ->
        if (node.key in LINKED) TreeRowAction(PantrixIcons.ExternalLink, OPEN_LINK) { opened += node.key } else null
    }

    /** The tag of the button of the row of [key]'s action. */
    private fun action(key: String): String = "$treeTag.Action_$key"

    private fun ComposeUiTest.leftOf(text: String): Dp =
        onNodeWithText(text, useUnmergedTree = true).getUnclippedBoundsInRoot().left

    /** Where the node tagged [tag] is, in the tests' root. */
    private fun ComposeUiTest.boundsOf(tag: String): DpRect =
        onNodeWithTag(tag, useUnmergedTree = true).getUnclippedBoundsInRoot()

    /** What a screen reader is told of the node tagged [tag], with all it holds. */
    private fun ComposeUiTest.heard(tag: String): String =
        configOf(tag)[SemanticsProperties.ContentDescription].joinToString(" ")

    protected fun ComposeUiTest.configOf(tag: String) = onNodeWithTag(tag).fetchSemanticsNode().config

    /** The tree's tag. */
    protected val treeTag: String get() = "${kind.component}_$KEY"

    /** The tag of the row of [key]. */
    protected fun row(key: String): String = "$treeTag.Node_$key"

    private fun twisty(key: String): String = "$treeTag.Twisty_$key"

    protected companion object {
        const val KEY = "t"
        const val BEFORE = "before"
        const val AFTER = "after"
        const val BOX = "box"
        const val OPEN_LINK = "Open link"
        val LINKED = setOf("a", "a1")
    }
}
