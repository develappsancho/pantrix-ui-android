package com.pantrixui.android.components

import androidx.compose.ui.geometry.Rect
import com.pantrixui.android.components.data.graph.GraphDirection
import com.pantrixui.android.components.data.graph.GraphLink
import com.pantrixui.android.components.data.graph.GraphNode
import com.pantrixui.android.components.data.graph.GraphPlan
import com.pantrixui.android.components.data.graph.GraphRoom
import com.pantrixui.android.components.data.graph.graphShape
import com.pantrixui.android.components.data.graph.inOrder
import com.pantrixui.android.components.data.graph.layOut
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * How a graph is laid out before it is drawn: what is shown and in what order, a tree's cards each across from the
 * middle of its children and its subtrees as close as their outlines allow, a graph of nodes with two parents in
 * layers, a link that closes a circle drawn backwards, and all of it turned the graph's way and mirrored from the
 * right.
 */
@RunWith(RobolectricTestRunner::class)
class GraphLayoutTest {
    /** The order of Formatico's boards: an object of seven values and four that nest, laid out from the start. */
    @Test
    fun a_tree_stands_each_parent_across_from_its_children_and_each_subtree_as_close_as_it_can() {
        val plan = plan(ORDER, ORDER_LINKS, sizes = ORDER_SIZES)
        assertEquals(Rect(0f, 141f, 200f, 347f), plan.box("$"))
        assertEquals(Rect(264f, 0f, 464f, 134f), plan.box("customer"))
        assertEquals(Rect(264f, 150f, 464f, 212f), plan.box("theme"))
        assertEquals(Rect(264f, 228f, 464f, 260f), plan.box("items"))
        // The items' children rise beside the cards before them, which stand a layer nearer the root.
        assertEquals(Rect(528f, 102f, 728f, 236f), plan.box("items0"))
        assertEquals(Rect(528f, 252f, 728f, 386f), plan.box("items1"))
        // Shipping stands past the items' children, which reach further than the items do.
        assertEquals(Rect(264f, 402f, 464f, 488f), plan.box("shipping"))
        assertEquals(Rect(528f, 402f, 728f, 488f), plan.box("address"))
        assertEquals(728f, plan.width)
        assertEquals(488f, plan.height)
        // A link leaves the middle of the end of its parent and comes to the middle of the start of its child.
        assertContentEquals(floatArrayOf(200f, 244f, 264f, 67f), plan.way("$", "customer"))
    }

    @Test
    fun from_the_top_down_the_layers_go_down_and_the_cards_stand_side_by_side() {
        val plan = plan(
            listOf(node("a"), node("b"), node("c")),
            listOf(GraphLink("a", "b"), GraphLink("a", "c")),
            direction = GraphDirection.TopToBottom
        )
        assertEquals(Rect(0f, 104f, 100f, 144f), plan.box("b"))
        assertEquals(Rect(116f, 104f, 216f, 144f), plan.box("c"))
        assertEquals(Rect(58f, 0f, 158f, 40f), plan.box("a"))
        assertContentEquals(floatArrayOf(108f, 40f, 50f, 104f), plan.way("a", "b"))
    }

    /** From the right, the graph is seen in a mirror: the root at the right, its children to its left. */
    @Test
    fun laid_out_from_the_right_the_graph_is_mirrored() {
        val plan = plan(ORDER, ORDER_LINKS, sizes = ORDER_SIZES, rtl = true)
        assertEquals(Rect(528f, 141f, 728f, 347f), plan.box("$"))
        assertEquals(Rect(264f, 0f, 464f, 134f), plan.box("customer"))
        assertEquals(Rect(0f, 102f, 200f, 236f), plan.box("items0"))
        assertContentEquals(floatArrayOf(528f, 244f, 464f, 67f), plan.way("$", "customer"))
    }

    @Test
    fun a_closed_node_shows_none_of_what_its_links_lead_to_and_no_link_out_of_it() {
        val shape = graphShape(ORDER, ORDER_LINKS, expanded = setOf("$", "customer", "items"))
        val shown = shape.reading.map { ORDER[it].key }
        assertEquals(listOf("$", "customer", "theme", "items", "items0", "items1", "shipping"), shown)
        assertTrue(shape.hasChildren[ORDER.indexOfFirst { it.key == "shipping" }])
        assertTrue(shape.shownLinks.none { ORDER_LINKS[it].from == "shipping" })
        // Nothing open shows the roots alone.
        assertEquals(listOf("$"), graphShape(ORDER, ORDER_LINKS, expanded = emptySet()).reading.map { ORDER[it].key })
    }

    /** The reader goes depth first, and each node knows its depth, its parent and its place among its siblings. */
    @Test
    fun a_reader_goes_depth_first_and_each_node_knows_its_level_and_its_place() {
        val shape = graphShape(ORDER, ORDER_LINKS, expanded = null)
        val order = shape.reading.map { ORDER[it].key }
        assertEquals(listOf("$", "customer", "theme", "items", "items0", "items1", "shipping", "address"), order)
        val items1 = ORDER.indexOfFirst { it.key == "items1" }
        assertEquals(2, shape.layer[items1])
        assertEquals("items", ORDER[shape.parent[items1]].key)
        assertEquals(1, shape.position[items1])
        assertEquals(2, shape.siblings[items1])
        assertTrue(shape.isTree)
    }

    /** Two parents put a node in the layer after both, across from their middle. */
    @Test
    fun a_node_with_two_parents_is_laid_out_in_layers_between_them() {
        val nodes = listOf(node("a"), node("b"), node("c"), node("d"))
        val links = listOf(GraphLink("a", "b"), GraphLink("a", "c"), GraphLink("b", "d"), GraphLink("c", "d"))
        val plan = plan(nodes, links)
        assertFalse(plan.shape.isTree)
        assertEquals(listOf(0, 1, 1, 2), nodes.indices.map { plan.shape.layer[it] })
        val a = plan.box("a")
        val b = plan.box("b")
        val c = plan.box("c")
        val d = plan.box("d")
        assertClose(c.top, b.bottom + 16f, "b and c a gap apart")
        assertClose(a.center.y, (b.center.y + c.center.y) / 2f, "a across from the middle of b and c")
        assertClose(d.center.y, a.center.y, "d across from a")
        assertEquals(0f, minOf(a.top, b.top, c.top, d.top))
    }

    /** A link that passes a layer goes through it at a point of its own, beside the cards of that layer. */
    @Test
    fun a_link_that_passes_a_layer_goes_through_it() {
        val nodes = listOf(node("a"), node("b"), node("c"))
        val links = listOf(GraphLink("a", "b"), GraphLink("b", "c"), GraphLink("a", "c"))
        val plan = plan(nodes, links)
        assertEquals(2, plan.shape.layer[2])
        val way = plan.way("a", "c")
        assertEquals(8, way.size, "from a, into the middle layer, out of it, and to c")
        assertEquals(164f, way[2], "where the middle layer starts")
        assertEquals(264f, way[4], "where it ends")
        assertEquals(way[3], way[5], "straight through it")
        val b = plan.box("b")
        assertTrue(way[3] >= b.bottom + 16f || way[3] <= b.top - 16f, "beside b, a gap away: ${way[3]} by $b")
    }

    /** A circle is broken at the link that closes it, which is drawn from its start back to the end of the other. */
    @Test
    fun a_link_that_closes_a_circle_is_drawn_backwards_and_lays_nothing_out() {
        val nodes = listOf(node("a"), node("b"))
        val links = listOf(GraphLink("a", "b"), GraphLink("b", "a"), GraphLink("b", "b"))
        val plan = plan(nodes, links)
        assertTrue(plan.shape.back[1])
        assertTrue(plan.shape.back[2], "a link to its own node closes a circle")
        assertTrue(plan.shape.hasCircle)
        assertEquals(listOf(0, 1), nodes.indices.map { plan.shape.layer[it] })
        assertContentEquals(intArrayOf(0, 1), plan.shape.shownLinks, "a link to its own node is not drawn")
        assertContentEquals(floatArrayOf(164f, 20f, 100f, 20f), plan.ways.getValue(1))
    }

    @Test
    fun nodes_that_share_a_key_and_links_to_no_node_are_refused() {
        assertFailsWith<IllegalArgumentException> { graphShape(listOf(node("a"), node("a")), emptyList(), null) }
        assertFailsWith<IllegalArgumentException> { graphShape(listOf(node("a")), listOf(GraphLink("a", "z")), null) }
    }

    /** A chain far deeper than any document is laid out without a call for each node on a stack. */
    @Test
    fun a_chain_thousands_of_nodes_deep_and_a_wide_tree_are_laid_out() {
        val chain = List(DEEP) { node("n$it") }
        val chainLinks = List(DEEP - 1) { GraphLink("n$it", "n${it + 1}") }
        val deep = plan(chain, chainLinks)
        assertEquals(DEEP - 1, deep.shape.layer[DEEP - 1])
        assertEquals(0f, deep.box("n${DEEP - 1}").top)
        val wide = List(WIDE) { node("w$it") }
        val wideLinks = List(WIDE - 1) { GraphLink("w${it / BRANCHES}", "w${it + 1}") }
        val tree = plan(wide, wideLinks)
        assertEquals(WIDE, tree.shape.reading.size)
        assertTrue(tree.shape.isTree)
    }

    /** The values nearest a wish that never go down: those out of order meet at their weighed mean. */
    @Test
    fun wishes_out_of_order_meet_at_their_weighed_mean() {
        assertContentEquals(floatArrayOf(1f, 2f, 3f), inOrder(floatArrayOf(1f, 2f, 3f), floatArrayOf(1f, 1f, 1f)))
        assertContentEquals(floatArrayOf(2f, 2f, 5f), inOrder(floatArrayOf(3f, 1f, 5f), floatArrayOf(1f, 1f, 1f)))
        assertContentEquals(floatArrayOf(2.5f, 2.5f), inOrder(floatArrayOf(3f, 1f), floatArrayOf(3f, 1f)))
    }

    private fun plan(
        nodes: List<GraphNode>,
        links: List<GraphLink>,
        direction: GraphDirection = GraphDirection.StartToEnd,
        rtl: Boolean = false,
        sizes: Map<String, Pair<Float, Float>> = emptyMap()
    ): GraphPlan = layOut(
        graphShape(nodes, links, expanded = null),
        GraphRoom(direction, layerGap = 64f, siblingGap = 16f, rtl = rtl)
    ) { sizes[nodes[it].key] ?: (WIDTH to HEIGHT) }

    private fun GraphPlan.box(key: String): Rect = boxOf(shape.nodes.indexOfFirst { it.key == key })

    private fun GraphPlan.way(
        from: String,
        to: String
    ): FloatArray = ways.getValue(shape.links.indexOfFirst { it.from == from && it.to == to })

    private fun assertClose(
        expected: Float,
        actual: Float,
        what: String
    ) {
        assertTrue(abs(expected - actual) < 0.5f, "$what: $expected and $actual")
    }

    private companion object {
        const val WIDTH = 100f
        const val HEIGHT = 40f
        const val DEEP = 3000
        const val WIDE = 2000
        const val BRANCHES = 3

        fun node(key: String) = GraphNode(key = key, label = key)

        /** The cards of the boards' order.json, each 200 wide and as tall as its head and its rows. */
        val ORDER = listOf("$", "customer", "theme", "items", "items0", "items1", "shipping", "address").map(::node)
        val ORDER_LINKS = listOf(
            GraphLink("$", "customer", "customer"),
            GraphLink("$", "theme", "theme"),
            GraphLink("$", "items", "items"),
            GraphLink("$", "shipping", "shipping"),
            GraphLink("items", "items0", "[0]"),
            GraphLink("items", "items1", "[1]"),
            GraphLink("shipping", "address", "address")
        )

        /** A card's height: its head, its rows and the room under them. */
        fun rows(count: Int) = 200f to 32f + count * 24f + if (count > 0) 6f else 0f

        val ORDER_SIZES = mapOf(
            "$" to rows(7),
            "customer" to rows(4),
            "theme" to rows(1),
            "items" to rows(0),
            "items0" to rows(4),
            "items1" to rows(4),
            "shipping" to rows(2),
            "address" to rows(2)
        )
    }
}
