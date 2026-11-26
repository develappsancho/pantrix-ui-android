package com.pantrixui.android.components

import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.graph.GraphColors
import com.pantrixui.android.components.data.graph.GraphGround
import com.pantrixui.android.components.data.graph.GraphLink
import com.pantrixui.android.components.data.graph.GraphNode
import com.pantrixui.android.components.data.graph.PantrixGraph
import com.pantrixui.android.components.data.graph.orTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * What a graph is drawn in, in [TOLD_APART]: a colour that is left out stays the theme's, the background's ground,
 * the divider's dots, the surface's cards in the border's edges, the primary colour around the chosen card, the
 * disabled text's links and the secondary text's labels; and one that is set changes only itself.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class GraphColorsTest {
    @Test
    fun a_colour_that_is_left_out_stays_the_theme_s_and_one_that_is_set_changes_only_itself() = runComposeUiTest {
        lateinit var none: GraphColors
        lateinit var changed: List<GraphColors>
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: GraphColors? = null
                none = nothing.orTheme()
                changed = CHANGES.map { change -> change(GraphColors()).orTheme() }
            }
        }
        val theme = GraphColors(
            ground = TOLD_APART.background,
            dots = TOLD_APART.divider,
            node = TOLD_APART.surface,
            content = TOLD_APART.textPrimary,
            border = TOLD_APART.border,
            selectedBorder = TOLD_APART.primary.color,
            link = TOLD_APART.textDisabled,
            linkLabel = TOLD_APART.textSecondary,
            focusRing = TOLD_APART.focusRing
        )
        assertEquals(theme, none)
        assertEquals(CHANGES.map { change -> change(theme) }, changed)
    }

    /**
     * Left to the theme, the ground is the background, a card the surface edged in the border, the chosen card edged
     * in the primary colour, a link the disabled text and its label the secondary text.
     */
    @Test
    fun left_to_the_theme_a_graph_is_drawn_in_the_theme_s_roles() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Graph(GraphGround.Plain) } }
        val graph = drawnAs(GRAPH)
        assertClose(TOLD_APART.background, graph[BETWEEN_DOTS, BETWEEN_DOTS], "the ground")
        val a = boxOf("a")
        val b = boxOf("b")
        assertClose(TOLD_APART.surface, graph[a.center], "a card's fill")
        assertClose(TOLD_APART.border, graph[a.left.toInt() + 1, a.center.y.toInt()], "a card's edge")
        assertClose(TOLD_APART.primary.color, graph[b.left.toInt() + 1, b.center.y.toInt()], "the chosen card's edge")
        assertTrue(graph.shows(TOLD_APART.textDisabled), "the link")
        assertTrue(graph.shows(TOLD_APART.textSecondary), "the link's label")
        assertTrue(!graph.shows(TOLD_APART.divider), "no dots on a plain ground")
    }

    @Test
    fun the_dots_of_the_ground_are_the_divider() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Graph(GraphGround.Dots) } }
        assertTrue(drawnAs(GRAPH).shows(TOLD_APART.divider), "the dots")
    }

    /** Given colours of its own, a graph is drawn in them and in none of the theme's. */
    @Test
    fun given_its_own_colours_a_graph_is_drawn_in_them() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Graph(GraphGround.Dots, OWN) } }
        val graph = drawnAs(GRAPH)
        val a = boxOf("a")
        val b = boxOf("b")
        assertClose(OWN_AMBER, graph[BETWEEN_DOTS, BETWEEN_DOTS], "its own ground")
        assertClose(OWN_PURPLE, graph[a.center], "its own fill")
        assertClose(OWN_TEAL, graph[a.left.toInt() + 1, a.center.y.toInt()], "its own edge")
        assertClose(OWN_ORANGE, graph[b.left.toInt() + 1, b.center.y.toInt()], "its own mark of the chosen")
        assertTrue(graph.shows(OWN_BROWN), "its own links")
        assertTrue(graph.shows(OWN_PINK), "its own dots")
        assertTrue(!graph.shows(TOLD_APART.background), "the theme's ground")
    }

    @androidx.compose.runtime.Composable
    private fun Graph(
        ground: GraphGround,
        colors: GraphColors? = null
    ) {
        PantrixGraph(
            nodes = listOf(GraphNode("a", "A", CARD), GraphNode("b", "B", CARD)),
            links = listOf(GraphLink("a", "b", "key")),
            modifier = Modifier.size(width = 200.dp, height = 60.dp),
            selectedKey = "b",
            onSelect = {},
            ground = ground,
            zoomButtons = false,
            colors = colors,
            tagKey = KEY
        ) {}
    }

    /** Where the card of [key] is drawn in the graph's picture, in its pixels. */
    private fun ComposeUiTest.boxOf(key: String): Rect {
        val graph = onNodeWithTag(GRAPH).getUnclippedBoundsInRoot()
        val card = onNodeWithTag("$GRAPH.Node_$key").getUnclippedBoundsInRoot()
        return Rect(
            left = (card.left - graph.left).value * PIXELS,
            top = (card.top - graph.top).value * PIXELS,
            right = (card.right - graph.left).value * PIXELS,
            bottom = (card.bottom - graph.top).value * PIXELS
        )
    }

    private operator fun androidx.compose.ui.graphics.PixelMap.get(at: androidx.compose.ui.geometry.Offset) =
        this[at.x.toInt(), at.y.toInt()]

    private companion object {
        const val KEY = "g"
        const val GRAPH = "Graph_g"

        /** The page has four pixels to a dp. */
        const val PIXELS = 4

        /** Halfway between two dots of the ground, which stand 16dp apart from the room around the cards. */
        const val BETWEEN_DOTS = 8 * PIXELS

        val CARD = DpSize(40.dp, 24.dp)

        /** Every colour of the graph, each one no theme has. */
        val OWN = GraphColors(
            ground = OWN_AMBER,
            dots = OWN_PINK,
            node = OWN_PURPLE,
            border = OWN_TEAL,
            selectedBorder = OWN_ORANGE,
            link = OWN_BROWN
        )

        /** One colour set at a time, each to a colour of the tests' own: a card's fill brings what reads on it. */
        val CHANGES: List<(GraphColors) -> GraphColors> = listOf(
            { it.copy(ground = OWN_AMBER) },
            { it.copy(dots = OWN_PINK) },
            { it.copy(content = OWN_PURPLE) },
            { it.copy(border = OWN_TEAL) },
            { it.copy(selectedBorder = OWN_ORANGE) },
            { it.copy(link = OWN_BROWN) },
            { it.copy(linkLabel = OWN_PURPLE) },
            { it.copy(focusRing = OWN_TEAL) }
        )
    }
}
