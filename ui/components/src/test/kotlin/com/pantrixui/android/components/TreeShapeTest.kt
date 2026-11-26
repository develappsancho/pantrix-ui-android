package com.pantrixui.android.components

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.AnnotatedString
import com.pantrixui.android.components.common.folded
import com.pantrixui.android.components.data.common.NodeTreeShape
import com.pantrixui.android.components.data.common.TreeMove
import com.pantrixui.android.components.data.common.checkStates
import com.pantrixui.android.components.data.common.checkToggled
import com.pantrixui.android.components.data.common.checkedIn
import com.pantrixui.android.components.data.common.moveFor
import com.pantrixui.android.components.data.common.treeShape
import com.pantrixui.android.components.data.common.typedOn
import com.pantrixui.android.components.data.treeview.TreeNode
import com.pantrixui.android.components.data.treeview.requireOneKeyEach
import com.pantrixui.android.foundation.icons.PantrixIcons
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A tree as it is shown, walked and checked, with no screen: its rows by what is open and by a filter, where the keys
 * send the focus, where Tab comes, and what a checkbox checks. The tree is Alpha with Apple and Avocado, Avocado with
 * Ash under it; Beta with Banana; and Cherry.
 */
@RunWith(RobolectricTestRunner::class)
class TreeShapeTest {
    private fun node(
        key: String,
        label: String,
        vararg children: TreeNode
    ): TreeNode = TreeNode(key, label, children.toList())

    private val tree = listOf(
        node("a", "Alpha", node("a1", "Apple"), node("a2", "Avocado", node("a2x", "Ash"))),
        node("b", "Beta", node("b1", "Banana")),
        node("c", "Cherry")
    )

    private fun shape(
        expanded: Set<String> = setOf("a"),
        filter: String = "",
        closed: Set<String> = emptySet(),
        language: String = "en",
        nodes: List<TreeNode> = tree
    ): NodeTreeShape = treeShape(nodes, expanded, filter, closed, language)

    private val NodeTreeShape.keys: List<String> get() = rows.map { it.node.key }

    private fun TreeMove?.said(): String = when {
        this == null -> "nothing"
        to != null -> "to $to"
        closes != null -> "closes $closes"
        else -> "opens ${opens.joinToString()}"
    }

    /** The rows are the nodes at the top and, under each open branch, its children, each a level deeper. */
    @Test
    fun the_rows_follow_the_open_branches() {
        val shown = shape()
        assertEquals(listOf("a", "a1", "a2", "b", "c"), shown.keys)
        assertEquals(listOf(0, 1, 1, 0, 0), shown.rows.map { it.depth })
        assertEquals(listOf(null, "a", "a", null, null), shown.rows.map { it.parent?.key })
        assertEquals(listOf("a", "a1", "a2", "a2x", "b", "c"), shape(setOf("a", "a2")).keys)
        assertEquals(listOf("a", "b", "c"), shape(setOf("a2")).keys, "under a closed branch, nothing")
        assertEquals(listOf("a", "a1", "a2", "b", "c"), shape(setOf("a", "c", "z")).keys, "a leaf, and no node")
        val parents = shown.parents.mapValues { it.value.key }
        assertEquals(mapOf("a1" to "a", "a2" to "a", "a2x" to "a2", "b1" to "b"), parents)
    }

    /**
     * A filter keeps the nodes whose labels hold it and what stands over them, which it opens; where each holds it
     * is found, every time. Spaces alone are no filter, and a filter nothing holds shows nothing.
     */
    @Test
    fun a_filter_keeps_what_holds_it_and_opens_what_stands_over_it() {
        val banana = shape(expanded = emptySet(), filter = "an")
        assertEquals(listOf("b", "b1"), banana.keys)
        assertEquals(mapOf("b1" to listOf(1..2, 3..4)), banana.found)
        assertEquals(setOf("b"), banana.forced)
        val ash = shape(expanded = emptySet(), filter = " ASH ")
        assertEquals(listOf("a", "a2", "a2x"), ash.keys, "what stands over it, and nothing beside it")
        assertEquals(setOf("a", "a2"), ash.forced)
        assertEquals(listOf("a", "a1", "a2", "b", "c"), shape(filter = "  ").keys, "spaces: no filter")
        val none = shape(filter = "xyz")
        assertTrue(none.rows.isEmpty() && none.roots.isEmpty(), "nothing holds it")
    }

    /**
     * Under a node that holds the filter itself, everything shows, its branches open as the caller has them; a branch
     * the filter opened that the reader closed since is closed.
     */
    @Test
    fun under_what_holds_the_filter_everything_shows() {
        assertEquals(listOf("a"), shape(expanded = emptySet(), filter = "alp").keys, "Alpha is found, and closed")
        assertEquals(listOf("a", "a1", "a2"), shape(expanded = setOf("a"), filter = "alp").keys)
        val av = shape(expanded = emptySet(), filter = "avo")
        assertEquals(listOf("a", "a2"), av.keys, "Avocado found, Ash under it closed with it")
        assertEquals(listOf("a", "a2", "a2x"), shape(expanded = setOf("a2"), filter = "avo").keys)
        val closed = shape(expanded = emptySet(), filter = "ash", closed = setOf("a2"))
        assertEquals(listOf("a", "a2"), closed.keys, "the reader closed Avocado")
        assertTrue("a2" !in closed.open && "a2" in closed.forced)
    }

    /**
     * A search folds a letter for a letter, so that what it finds stands where the text has it: the dotted and the
     * dotless I as the language has them.
     */
    @Test
    fun a_search_folds_the_i_as_the_language_has_it() {
        assertEquals("ışık", "Işık".folded("tr"))
        assertEquals("işık", "Işık".folded("en"))
        assertEquals("izmir", "İzmir".folded("en"))
        assertEquals("izmir", "İzmir".folded("az"))
        assertEquals("İstanbul".length, "İstanbul".folded("en").length, "a letter for a letter")
        val lights = listOf(node("l", "Işıklandırma"))
        assertEquals(mapOf("l" to listOf(0..3)), shape(nodes = lights, filter = "ışık", language = "tr").found)
        assertTrue(shape(nodes = lights, filter = "ışık", language = "en").rows.isEmpty(), "in English it is işık")
        assertEquals(listOf("l"), shape(nodes = lights, filter = "IŞIK", language = "tr").keys)
    }

    /** Down and up go to the row after and before; Home and End to the first and the last. */
    @Test
    fun the_arrows_go_from_row_to_row() {
        val shown = shape()
        assertEquals("to a1", shown.moveFor(Key.DirectionDown, "a", rtl = false).said())
        assertEquals("nothing", shown.moveFor(Key.DirectionUp, "a", rtl = false).said())
        assertEquals("to a", shown.moveFor(Key.DirectionUp, "a1", rtl = false).said())
        assertEquals("nothing", shown.moveFor(Key.DirectionDown, "c", rtl = false).said())
        assertEquals("to a", shown.moveFor(Key.MoveHome, "b", rtl = false).said())
        assertEquals("nothing", shown.moveFor(Key.MoveHome, "a", rtl = false).said())
        assertEquals("to c", shown.moveFor(Key.MoveEnd, "a", rtl = false).said())
        assertEquals("nothing", shown.moveFor(Key.MoveEnd, "c", rtl = false).said())
        assertEquals("nothing", shown.moveFor(Key.A, "a", rtl = false).said(), "another key")
        assertEquals("nothing", shown.moveFor(Key.DirectionDown, "a2x", rtl = false).said(), "a row not shown")
    }

    /**
     * The arrow along the row opens a closed branch and goes into an open one; the other closes an open branch and
     * goes out of any other row. From the right the two change places.
     */
    @Test
    fun the_arrows_along_the_row_open_close_and_go_in_and_out() {
        val shown = shape()
        assertEquals("to a1", shown.moveFor(Key.DirectionRight, "a", rtl = false).said())
        assertEquals("opens b", shown.moveFor(Key.DirectionRight, "b", rtl = false).said())
        assertEquals("opens a2", shown.moveFor(Key.DirectionRight, "a2", rtl = false).said())
        assertEquals("nothing", shown.moveFor(Key.DirectionRight, "c", rtl = false).said(), "a leaf")
        assertEquals("closes a", shown.moveFor(Key.DirectionLeft, "a", rtl = false).said())
        assertEquals("to a", shown.moveFor(Key.DirectionLeft, "a1", rtl = false).said())
        assertEquals("to a", shown.moveFor(Key.DirectionLeft, "a2", rtl = false).said(), "a closed branch goes out")
        assertEquals("nothing", shown.moveFor(Key.DirectionLeft, "b", rtl = false).said(), "a closed root")
        assertEquals("opens b", shown.moveFor(Key.DirectionLeft, "b", rtl = true).said())
        assertEquals("closes a", shown.moveFor(Key.DirectionRight, "a", rtl = true).said())
        assertEquals("to a", shown.moveFor(Key.DirectionRight, "a1", rtl = true).said())
        // An open branch whose children are still to come has nothing to go into.
        val loading = listOf(TreeNode("l", "Later", hasChildren = true))
        assertEquals("nothing", shape(setOf("l"), nodes = loading).moveFor(Key.DirectionRight, "l", false).said())
        assertEquals("opens l", shape(emptySet(), nodes = loading).moveFor(Key.DirectionRight, "l", false).said())
    }

    /**
     * A letter goes to the next row whose label starts with it, round from the top again; a star opens every closed
     * branch beside the row.
     */
    @Test
    fun a_letter_goes_to_the_next_row_it_starts_and_a_star_opens_the_branches_beside() {
        val shown = shape()
        assertEquals("to b", shown.typedOn('b', "a", "en").said())
        assertEquals("to a1", shown.typedOn('A', "a", "en").said(), "after the row itself")
        assertEquals("to a", shown.typedOn('a', "c", "en").said(), "round from the top")
        assertEquals("nothing", shown.typedOn('z', "a", "en").said())
        assertEquals("nothing", shown.typedOn('c', "c", "en").said(), "only the row itself")
        assertEquals("opens a2", shown.typedOn('*', "a1", "en").said(), "beside Apple, in Alpha")
        assertEquals("opens b", shown.typedOn('*', "c", "en").said(), "beside Cherry, at the top")
        assertEquals("nothing", shape(setOf("a", "b")).typedOn('*', "c", "en").said(), "all open")
        assertEquals("nothing", shown.typedOn('b', "a2x", "en").said(), "a row not shown")
        val lights = shape(nodes = listOf(node("x", "Xenon"), node("l", "Işık")))
        assertEquals("to l", lights.typedOn('ı', "x", "tr").said())
        assertEquals("to l", lights.typedOn('i', "x", "en").said())
        assertEquals("nothing", lights.typedOn('i', "x", "tr").said(), "in Turkish I is ı")
    }

    /**
     * Tab comes to the row the focus was on last, the nearest branch over it shown where it was closed away, and
     * else the first chosen row shown, or the first row.
     */
    @Test
    fun tab_comes_to_the_row_the_focus_was_on_last() {
        val shown = shape()
        assertEquals("a2", shown.stopFor("a2", emptySet()))
        assertEquals("a", shown.stopFor("a", setOf("b")), "the first row, where the focus was, before what is chosen")
        assertEquals("a2", shown.stopFor("a2x", emptySet()), "closed away under Avocado")
        assertEquals("b", shown.stopFor(null, setOf("b1", "b")), "the first chosen that is shown")
        assertEquals("a", shown.stopFor(null, setOf("a2x")), "a chosen row closed away: the first")
        assertNull(shape(filter = "xyz").stopFor(null, emptySet()), "no row")
    }

    /**
     * What is checked is every node given, everything under one, and every branch all of whose children are; a
     * branch with some of them checked shows a dash.
     */
    @Test
    fun a_branch_is_checked_where_all_its_children_are() {
        assertEquals(setOf("a", "a1", "a2", "a2x"), checkedIn(tree, setOf("a")))
        assertEquals(setOf("a", "a1", "a2", "a2x"), checkedIn(tree, setOf("a1", "a2x")))
        assertEquals(setOf("b", "b1"), checkedIn(tree, setOf("b1")))
        assertEquals(emptySet(), checkedIn(tree, setOf("z")))
        val states = checkStates(tree, setOf("a1"))
        assertEquals(ToggleableState.On, states["a1"])
        assertEquals(ToggleableState.Indeterminate, states["a"])
        assertEquals(listOf(ToggleableState.Off), listOf("a2", "a2x", "b", "b1", "c").map { states[it] }.distinct())
        assertEquals(ToggleableState.Indeterminate, checkStates(tree, setOf("a2x"))["a"], "deeper down")
    }

    /**
     * A branch's checkbox checks everything under it, or where all of it is checked clears it; a child's clears what
     * stands over it, and checks it where it was the last one left.
     */
    @Test
    fun a_branch_s_checkbox_checks_what_is_under_it() {
        val alpha = tree[0]
        val apple = alpha.children[0]
        val ash = alpha.children[1].children[0]
        assertEquals(setOf("a", "a1", "a2", "a2x"), checkToggled(alpha, tree, emptySet()))
        assertEquals(emptySet(), checkToggled(alpha, tree, setOf("a")))
        assertEquals(setOf("a", "a1", "a2", "a2x"), checkToggled(alpha, tree, setOf("a1")), "a dash checks all")
        assertEquals(setOf("a", "a1", "a2", "a2x"), checkToggled(ash, tree, setOf("a1")), "the last one left")
        assertEquals(setOf("a2", "a2x", "b", "b1"), checkToggled(apple, tree, setOf("a", "b")))
        assertEquals(setOf("c"), checkToggled(tree[2], tree, emptySet()))
        assertEquals(setOf("a1"), checkToggled(ash, tree, setOf("a")), "all that stands over Ash, two deep, clears")
    }

    /** Two nodes are one where everything they were built from is the same, and they say what they are. */
    @Test
    fun nodes_built_alike_are_equal() {
        fun built(): TreeNode = TreeNode("k", "Key", listOf(node("c", "C")), trailing = "1", tagKey = "t")
        val one = built()
        assertEquals(one, built())
        assertEquals(one.hashCode(), built().hashCode())
        val others = listOf(
            TreeNode("x", "Key", listOf(node("c", "C")), trailing = "1", tagKey = "t"),
            TreeNode("k", "Other", listOf(node("c", "C")), trailing = "1", tagKey = "t"),
            TreeNode("k", "Key", emptyList(), trailing = "1", tagKey = "t", hasChildren = true),
            TreeNode("k", "Key", listOf(node("c", "C")), icon = PantrixIcons.Folder, trailing = "1", tagKey = "t"),
            TreeNode("k", "Key", listOf(node("c", "C")), trailing = "2", tagKey = "t"),
            TreeNode("k", "Key", listOf(node("c", "C")), trailing = "1", enabled = false, tagKey = "t"),
            TreeNode("k", "Key", listOf(node("c", "C")), trailing = "1", hasChildren = false, tagKey = "t"),
            TreeNode("k", "Key", listOf(node("c", "C")), trailing = "1", tagKey = "u"),
            TreeNode(
                "k",
                "Key",
                listOf(node("c", "C")),
                trailing = "1",
                tagKey = "t",
                styledLabel = AnnotatedString("Key")
            ),
            TreeNode("k", "Key", listOf(node("c", "C")), trailing = "1", childCount = 4, tagKey = "t")
        )
        others.forEach { assertTrue(it != one, "$it") }
        assertTrue(one != Any() as Any?)
        val said = "TreeNode(key=k, label=Key, children=1, trailing=1, enabled=true, hasChildren=true, styled=false, " +
            "childCount=null, tagKey=t)"
        assertEquals(said, "$one")
    }

    /**
     * What cannot be checked keeps as it is, with what stands under it: a branch over it checks the rest, and then
     * clears it, never all checked itself.
     */
    @Test
    fun what_cannot_be_checked_keeps_as_it_is() {
        val avocado = TreeNode("a2", "Avocado", listOf(node("a2x", "Ash")), enabled = false)
        val locked = listOf(node("a", "Alpha", node("a1", "Apple"), avocado))
        assertEquals(setOf("a1"), checkToggled(locked[0], locked, emptySet()))
        assertEquals(emptySet(), checkToggled(locked[0], locked, setOf("a1")), "all it can check is checked")
        assertEquals(setOf("a", "a1", "a2", "a2x"), checkToggled(locked[0], locked, setOf("a2x")))
        assertEquals(setOf("a2", "a2x"), checkToggled(locked[0], locked, setOf("a", "a1", "a2", "a2x")))
    }

    /** No two nodes of a tree have one key, however deep the two stand. */
    @Test
    fun no_two_nodes_have_one_key() {
        requireOneKeyEach(tree)
        val twice = assertFailsWith<IllegalArgumentException> {
            requireOneKeyEach(listOf(node("a", "A", node("x", "X")), node("b", "B", node("x", "Y"))))
        }
        assertEquals("No two nodes of a tree have one key: [x]", twice.message)
    }
}
