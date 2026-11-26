package com.pantrixui.android.components

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.common.SourceKnowledge
import com.pantrixui.android.components.data.common.SourcedTreeShape
import com.pantrixui.android.components.data.common.moveFor
import com.pantrixui.android.components.data.lazytreeview.PantrixLazyTreeView
import com.pantrixui.android.components.data.lazytreeview.TreeSource
import com.pantrixui.android.components.data.lazytreeview.TreeViewState
import com.pantrixui.android.components.data.lazytreeview.rememberTreeViewState
import com.pantrixui.android.components.data.treeview.TreeNode
import com.pantrixui.android.components.data.treeview.TreeSelection
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * [TreeBehaviourTest] for the tree that scrolls given a source, and what it does of its own: it lays out the rows of
 * its open branches in order, makes the nodes of the rows asked for alone, finds a row by its key from the source,
 * and the keys walk it as they walk a tree of nodes.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SourcedLazyTreeViewTest : TreeBehaviourTest() {
    override val kind: TreeKind = SourcedTree()

    /** The rows of the open branches stand in order, each at its depth and under its branch. */
    @Test
    fun a_source_s_rows_stand_in_order_under_their_branches() {
        val source = Numbers(HUNDRED_THOUSAND)
        val shape = SourcedTreeShape(source, setOf("$", "$[3]"), SourceKnowledge())
        assertEquals(1 + HUNDRED_THOUSAND + 2, shape.size)
        val first = (0..7).map { shape.rowAt(it) }
        assertEquals(listOf("$", "$[0]", "$[1]", "$[2]", "$[3]", "$[3].a", "$[3].b", "$[4]"), first.map { it.node.key })
        assertEquals(listOf(0, 1, 1, 1, 1, 2, 2, 1), first.map { it.depth })
        assertEquals(listOf(null, "$", "$", "$", "$", "$[3]", "$[3]", "$"), first.map { it.parent?.key })
        assertEquals("$[99999]", shape.rowAt(shape.size - 1).node.key)
        assertTrue(source.asked < 20, "nodes made: ${source.asked}")
    }

    /**
     * A row is found by its key: an open branch's and a row met at once, any other by the source's own answer, or by
     * walking the branch's nodes where the source has none; a key nowhere is no row.
     */
    @Test
    fun a_source_s_row_is_found_by_its_key() {
        val fast = Numbers(HUNDRED_THOUSAND)
        val shape = SourcedTreeShape(fast, setOf("$", "$[3]"), SourceKnowledge())
        assertEquals(4, shape.indexOf("$[3]"))
        assertEquals(6, shape.indexOf("$[3].b"))
        assertEquals(50_003, shape.indexOf("$[50000]"))
        assertEquals(-1, shape.indexOf("nowhere"))
        assertTrue(fast.asked < 10, "nodes made: ${fast.asked}")
        val walked = SourcedTreeShape(Numbers(1_000, fast = false), setOf("$", "$[3]"), SourceKnowledge())
        assertEquals(503, walked.indexOf("$[500]"))
        assertEquals(-1, walked.indexOf("nowhere"))
    }

    /** The keys walk a source's rows: down into an open branch, out to it and closed, in to its first child, home. */
    @Test
    fun the_keys_walk_a_source_s_rows() {
        val shape = SourcedTreeShape(Numbers(10), setOf("$", "$[3]"), SourceKnowledge())
        assertEquals("$[3].a", shape.moveFor(Key.DirectionDown, "$[3]", rtl = false)?.to)
        assertEquals("$[3]", shape.moveFor(Key.DirectionLeft, "$[3].a", rtl = false)?.to)
        assertEquals("$[3]", shape.moveFor(Key.DirectionLeft, "$[3]", rtl = false)?.closes)
        assertEquals("$[3].a", shape.moveFor(Key.DirectionRight, "$[3]", rtl = false)?.to)
        assertEquals("$[9]", shape.moveFor(Key.MoveEnd, "$", rtl = false)?.to)
        assertEquals("$", shape.moveFor(Key.MoveHome, "$[9]", rtl = false)?.to)
    }

    /**
     * Tab comes to the branch a row was closed away in, as the tree learnt where the row stood; and else to the first
     * chosen row that is shown.
     */
    @Test
    fun tab_comes_to_the_branch_a_source_s_row_was_closed_away_in() {
        val knowledge = SourceKnowledge()
        val source = Numbers(10)
        assertEquals(5, SourcedTreeShape(source, setOf("$", "$[3]"), knowledge).indexOf("$[3].a"))
        val closed = SourcedTreeShape(source, setOf("$"), knowledge)
        assertEquals("$[3]", closed.stopFor("$[3].a", emptySet()))
        assertEquals("$[7]", closed.stopFor(null, setOf("$[9]", "$[7]")))
    }

    /** A branch of a hundred thousand children makes the nodes of the rows in view, and brings one far down by key. */
    @Test
    fun a_branch_of_a_hundred_thousand_makes_the_rows_in_view() = runComposeUiTest {
        val source = Numbers(HUNDRED_THOUSAND)
        lateinit var state: TreeViewState
        lateinit var scope: CoroutineScope
        setContent {
            TestTheme {
                state = rememberTreeViewState()
                scope = rememberCoroutineScope()
                PantrixLazyTreeView(
                    source = source,
                    expanded = setOf("$"),
                    onExpandedChange = {},
                    modifier = Modifier.size(300.dp, 480.dp),
                    state = state,
                    tagKey = KEY
                )
            }
        }
        onNodeWithTag(row("item0")).assertIsDisplayed()
        val shown = source.asked
        assertTrue(shown < 200, "nodes made for the first rows: $shown")
        scope.launch { state.scrollToKey("$[50000]") }
        waitForIdle()
        onNodeWithTag(row("item50000")).assertIsDisplayed()
        assertTrue(source.asked - shown < 400, "nodes made to go there: ${source.asked - shown}")
    }

    /** A tree of a source has no checkboxes: they would say what stands under a branch, which it does not read. */
    @Test
    fun a_source_s_tree_refuses_checkboxes() = runComposeUiTest {
        val refused = assertFailsWith<IllegalArgumentException> {
            setContent {
                TestTheme {
                    PantrixLazyTreeView(
                        source = Numbers(10),
                        expanded = emptySet(),
                        onExpandedChange = {},
                        selection = TreeSelection.Checkbox
                    )
                }
            }
        }
        assertTrue("checkbox" in refused.message.orEmpty(), refused.message)
    }

    /**
     * A document's values as a source: `$` at the top, [count] items under it, and two fields under the fourth, the
     * one branch among them, each item tagged by its number. [asked] counts the nodes it made; it finds a key from its
     * words, unless [fast] is false.
     */
    private class Numbers(
        private val count: Int,
        private val fast: Boolean = true
    ) : TreeSource {
        var asked = 0
            private set

        override fun childCount(parent: TreeNode?): Int = when (parent?.key) {
            null -> 1
            "$" -> count
            "$[3]" -> 2
            else -> 0
        }

        override fun childAt(
            parent: TreeNode?,
            index: Int
        ): TreeNode {
            asked++
            return when (val key = parent?.key) {
                null -> TreeNode("$", "$", hasChildren = true)
                "$" -> TreeNode("$[$index]", "Item $index", hasChildren = index == 3, tagKey = "item$index")
                else -> TreeNode("$key.${FIELDS[index]}", "Field ${FIELDS[index]}")
            }
        }

        override fun indexOf(
            parent: TreeNode?,
            key: String
        ): Int = if (!fast) {
            super.indexOf(parent, key)
        } else {
            when (parent?.key) {
                null -> if (key == "$") 0 else -1
                "$" -> key.removeSurrounding("$[", "]").toIntOrNull()?.takeIf { it in 0 until count } ?: -1
                "$[3]" -> FIELDS.indexOf(key.removePrefix("$[3].").singleOrNull() ?: ' ')
                else -> -1
            }
        }
    }

    private companion object {
        const val HUNDRED_THOUSAND = 100_000
        const val FIELDS = "ab"
    }
}
