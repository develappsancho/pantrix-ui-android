package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.graph.GraphDirection
import com.pantrixui.android.components.data.graph.GraphFoldButton
import com.pantrixui.android.components.data.graph.GraphLink
import com.pantrixui.android.components.data.graph.GraphNode
import com.pantrixui.android.components.data.graph.GraphState
import com.pantrixui.android.components.data.graph.PantrixGraph
import com.pantrixui.android.components.data.graph.PantrixGraphZoom
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * What a graph does with its cards: one is chosen by a press, the keys and a screen reader; one is opened and closed
 * by its button, the keys and a screen reader; the keys walk the way the graph goes; the zoom keeps to its range and
 * fits the graph; the ground goes no further than its edge; only the cards in view are composed; and a card asked
 * for is brought into view.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class GraphTest {
    private val analytics = RecordingAnalytics()
    private var chosen: String? by mutableStateOf(null)
    private var open: Set<String> by mutableStateOf(setOf("root", "a", "b"))

    /** A press on a card chooses it, a second press on it is no news, and the chosen card is selected to a reader. */
    @Test
    fun a_press_chooses_a_card() = runComposeUiTest {
        setContent { Graph() }
        onNodeWithTag(card("a")).performClick()
        assertEquals("a", chosen)
        onNodeWithTag(card("a")).assertIsSelected()
        onNodeWithTag(card("a")).performClick()
        assertEquals(listOf("select a"), told())
    }

    /** A reader hears a card's label, its place among its siblings and its level, and can open or close it. */
    @Test
    fun a_reader_hears_a_card_s_place_and_opens_and_closes_it() = runComposeUiTest {
        setContent { Graph() }
        onNodeWithTag(card("b")).assertContentDescriptionEquals("Beta")
        val words = onNodeWithTag(card("b")).fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription)
        assertEquals("2 of 2, Level 2", words, "on Android the open state is told by the action")
        onNodeWithTag(card("b")).performSemanticsAction(SemanticsActions.Collapse)
        assertEquals(setOf("root", "a"), open)
        assertTrue(onAllCards().none { it == card("b1") }, "Beta's child closed away")
        onNodeWithTag(card("b")).performSemanticsAction(SemanticsActions.Expand)
        assertEquals(setOf("root", "a", "b"), open)
        assertEquals(listOf("collapse b", "expand b"), told())
    }

    /** The card's own button closes it and opens it again, and chooses nothing. */
    @Test
    fun the_fold_button_closes_and_opens_a_card_without_choosing_it() = runComposeUiTest {
        setContent { Graph() }
        // The button stands at the end of the card's head.
        onNodeWithTag(card("a")).performTouchInput { click(centerRight.copy(x = right - FOLD_INSET)) }
        assertEquals(setOf("root", "b"), open)
        assertNull(chosen)
    }

    /**
     * The arrow that points on goes to a card's first child, opening a closed card first; the one that points back
     * goes to its parent, closing an open card first; down goes to the card beside it; Enter chooses.
     */
    @Test
    fun the_arrows_walk_the_way_the_graph_goes() = runComposeUiTest {
        open = setOf("root")
        setContent { Graph() }
        onNodeWithTag(GRAPH).requestFocus()
        press(listOf(Key.DirectionRight, Key.Enter))
        assertEquals("a", chosen, "on from the root to its first child")
        press(listOf(Key.DirectionRight))
        assertEquals(setOf("root", "a"), open, "on, on a closed card, opens it")
        press(listOf(Key.DirectionDown, Key.Enter))
        assertEquals("b", chosen, "down to the card beside")
        press(listOf(Key.DirectionLeft, Key.Enter))
        assertEquals("root", chosen, "back to the parent")
        press(listOf(Key.DirectionLeft))
        assertEquals(setOf("a"), open, "back, on an open card, closes it")
    }

    /** A press on a card puts the focus on the graph: the arrows go on from the card that was pressed. */
    @Test
    fun a_press_on_a_card_puts_the_keys_on_it() = runComposeUiTest {
        setContent { Graph() }
        onNodeWithTag(card("a")).performClick()
        press(listOf(Key.DirectionDown, Key.Enter))
        assertEquals("b", chosen)
    }

    /** Plus and minus keep to the zoom's range, and nought fits a graph larger than its view in it. */
    @Test
    fun the_zoom_keeps_to_its_range_and_fits_the_graph() = runComposeUiTest {
        val state = GraphState(zoomRange = 0.5f..1.5f)
        setContent { Graph(state = state) }
        onNodeWithTag(GRAPH).requestFocus()
        press(listOf(Key.Plus, Key.Plus, Key.Plus, Key.Plus))
        assertEquals(1.5f, state.zoom)
        assertTrue(!state.canZoomIn)
        state.fit()
        waitForIdle()
        assertTrue(state.zoom < 1f, "a graph wider than its view is fitted at less than its size: ${state.zoom}")
        val graph = onNodeWithTag(GRAPH).getUnclippedBoundsInRoot()
        val first = onNodeWithTag(card("root")).getUnclippedBoundsInRoot()
        assertTrue(first.left >= graph.left && first.right <= graph.right, "the root in view: $first in $graph")
        assertTrue(told().contains("zoom in"))
    }

    /** A swipe takes the ground along, as far as its edge allows. */
    @Test
    fun a_swipe_takes_the_ground_along_up_to_its_edge() = runComposeUiTest {
        setContent { Graph() }
        val before = onNodeWithTag(card("root")).getUnclippedBoundsInRoot()
        onNodeWithTag(GRAPH).performTouchInput { swipe(center, center.copy(x = center.x - SWIPE)) }
        val after = onNodeWithTag(card("root")).getUnclippedBoundsInRoot()
        assertTrue(after.left < before.left, "moved towards the start: $before to $after")
        // As far again and more, it stops where the last layer's end reaches the view's, the room around it within.
        repeat(3) { onNodeWithTag(GRAPH).performTouchInput { swipe(center, center.copy(x = center.x - SWIPE)) } }
        val graph = onNodeWithTag(GRAPH).getUnclippedBoundsInRoot()
        val last = onNodeWithTag(card("b1")).getUnclippedBoundsInRoot()
        assertEquals(graph.right - 16.dp, last.right, "the end at the view's end")
    }

    /** Moving the graph places its cards again and composes none of them again, nor a press on a card's button lost. */
    @Test
    fun moving_the_graph_composes_no_card_again() = runComposeUiTest {
        var composed = 0
        setContent {
            TestTheme {
                PantrixGraph(
                    nodes = NODES,
                    links = LINKS,
                    modifier = Modifier.size(width = 360.dp, height = 300.dp),
                    expanded = open,
                    onExpandedChange = { open = it },
                    tagKey = KEY
                ) { node ->
                    composed++
                    Row(modifier = Modifier.padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        PantrixText(text = node.label, modifier = Modifier.weight(1f))
                        GraphFoldButton()
                    }
                }
            }
        }
        val first = composed
        onNodeWithTag(GRAPH).performTouchInput { swipe(center, center.copy(x = center.x - SWIPE)) }
        assertEquals(first, composed, "cards composed again as the graph moved")
        onNodeWithTag(card("a")).performTouchInput { click(centerRight.copy(x = right - FOLD_INSET)) }
        assertEquals(setOf("root", "b"), open)
    }

    /** Of a long chain in a small view, only the cards in it and near it are composed. */
    @Test
    fun only_the_cards_in_view_are_composed() = runComposeUiTest {
        val chain = List(CHAIN) { GraphNode("n$it", "Node $it", SIZE) }
        val links = List(CHAIN - 1) { GraphLink("n$it", "n${it + 1}") }
        setContent {
            TestTheme {
                PantrixGraph(nodes = chain, links = links, modifier = Modifier.size(300.dp), tagKey = KEY) {
                    PantrixText(text = it.label)
                }
            }
        }
        val composed = onAllCards().size
        assertTrue(composed in 1..CHAIN / 4, "cards composed: $composed of $CHAIN")
    }

    /** A card asked for is brought into view by the shorter way. */
    @Test
    fun a_card_asked_for_is_brought_into_view() = runComposeUiTest {
        val state = GraphState()
        val chain = List(CHAIN) { GraphNode("n$it", "Node $it", SIZE) }
        val links = List(CHAIN - 1) { GraphLink("n$it", "n${it + 1}") }
        var asked by mutableStateOf<String?>(null)
        setContent {
            TestTheme {
                PantrixGraph(chain, links, Modifier.size(300.dp), state = state, tagKey = KEY) {
                    PantrixText(text = it.label)
                }
                asked?.let { key -> LaunchedEffect(key) { state.bringIntoView(key) } }
            }
        }
        asked = "n30"
        waitForIdle()
        val graph = onNodeWithTag(GRAPH).getUnclippedBoundsInRoot()
        val card = onNodeWithTag(card("n30")).getUnclippedBoundsInRoot()
        assertTrue(card.left >= graph.left && card.right <= graph.right, "n30 in view: $card in $graph")
    }

    /** A card without a size of its own is as large as what it draws. */
    @Test
    fun a_card_without_a_size_is_as_large_as_its_content() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixGraph(
                    nodes = listOf(GraphNode("a", "A"), GraphNode("b", "B")),
                    links = listOf(GraphLink("a", "b")),
                    modifier = Modifier.size(400.dp),
                    tagKey = KEY
                ) { Box(Modifier.size(width = 120.dp, height = 50.dp)) }
            }
        }
        val a = onNodeWithTag(card("a")).getUnclippedBoundsInRoot()
        val b = onNodeWithTag(card("b")).getUnclippedBoundsInRoot()
        assertEquals(120.dp, a.right - a.left)
        assertEquals(50.dp, a.bottom - a.top)
        assertEquals(a.right + 64.dp, b.left, "a layer's gap after it")
    }

    /** A card without a size of its own whose content grows when it is closed is laid out at its new size. */
    @Test
    fun a_card_that_grows_with_its_state_is_laid_out_again() = runComposeUiTest {
        open = setOf("root")
        setContent {
            TestTheme {
                PantrixGraph(
                    nodes = listOf(GraphNode("root", "Root"), GraphNode("a", "A")),
                    links = listOf(GraphLink("root", "a")),
                    modifier = Modifier.size(400.dp),
                    expanded = open,
                    onExpandedChange = { open = it },
                    tagKey = KEY
                ) { Box(Modifier.size(width = if (expanded) 60.dp else 120.dp, height = 30.dp)) }
            }
        }
        val before = onNodeWithTag(card("root")).getUnclippedBoundsInRoot()
        assertEquals(60.dp, before.right - before.left)
        open = emptySet()
        waitForIdle()
        val after = onNodeWithTag(card("root")).getUnclippedBoundsInRoot()
        assertEquals(120.dp, after.right - after.left)
    }

    /** The zoom row's buttons look closer, further off and at all of it, and the graph's own row stands in it. */
    @Test
    fun the_zoom_row_moves_the_state_it_is_given() = runComposeUiTest {
        val state = GraphState()
        setContent {
            TestTheme {
                Box {
                    PantrixGraphZoom(state = state, modifier = Modifier.testTag("row"), tagKey = "own")
                }
            }
        }
        onNodeWithTag("own.IconButton_zoom_in").performClick()
        assertEquals(GraphState.STEP, state.zoom)
        onNodeWithTag("own.IconButton_zoom_out").performClick()
        onNodeWithTag("own.IconButton_zoom_out").performClick()
        assertEquals(1f / GraphState.STEP, state.zoom, 1e-4f)
    }

    /**
     * In a room that sets no bound, as a column that scrolls gives, the graph is as tall as its cards, and as its own
     * zoom buttons under them where it has them.
     */
    @Test
    fun in_a_room_without_a_bound_the_graph_is_as_large_as_its_cards() = runComposeUiTest {
        var buttons by mutableStateOf(false)
        setContent {
            TestTheme {
                Box(Modifier.size(500.dp).verticalScroll(rememberScrollState())) {
                    PantrixGraph(
                        nodes = listOf(GraphNode("a", "A", SIZE)),
                        links = emptyList(),
                        zoomButtons = buttons,
                        tagKey = KEY
                    ) { PantrixText(text = it.label) }
                }
            }
        }
        val alone = onNodeWithTag(GRAPH).getUnclippedBoundsInRoot()
        assertEquals(SIZE.height + 32.dp, alone.bottom - alone.top)
        buttons = true
        waitForIdle()
        val row = onNodeWithTag("$KEY.IconButton_zoom_in").getUnclippedBoundsInRoot()
        val card = onNodeWithTag(card("a")).getUnclippedBoundsInRoot()
        val graph = onNodeWithTag(GRAPH).getUnclippedBoundsInRoot()
        assertTrue(row.top >= card.bottom, "the buttons at ${row.top} are over the card, which ends at ${card.bottom}")
        assertTrue(row.bottom <= graph.bottom, "the buttons end at ${row.bottom}, the graph at ${graph.bottom}")
    }

    /** A reader that comes to the last card in view is brought the next one, as a list scrolls on. */
    @Test
    fun a_reader_is_brought_the_next_cards() = runComposeUiTest {
        val chain = List(CHAIN) { GraphNode("n$it", "Node $it", SIZE) }
        val links = List(CHAIN - 1) { GraphLink("n$it", "n${it + 1}") }
        setContent {
            TestTheme {
                PantrixGraph(chain, links, Modifier.size(300.dp), tagKey = KEY) { PantrixText(text = it.label) }
            }
        }
        val before = onAllCards()
        onNodeWithTag(GRAPH).performSemanticsAction(SemanticsActions.ScrollBy) { assertTrue(it(0f, 300f)) }
        waitForIdle()
        val after = onAllCards()
        assertTrue(after.any { it !in before }, "a card that was not there: $before then $after")
    }

    /** From the top down, the arrow down goes on and the arrows across go to the cards beside. */
    @Test
    fun from_the_top_down_the_arrows_turn_with_it() = runComposeUiTest {
        setContent { Graph(direction = GraphDirection.TopToBottom) }
        onNodeWithTag(GRAPH).requestFocus()
        press(listOf(Key.DirectionDown, Key.DirectionRight, Key.Enter))
        assertEquals("b", chosen)
    }

    private fun androidx.compose.ui.test.ComposeUiTest.press(keys: List<Key>) {
        keys.forEach { key -> onNodeWithTag(GRAPH).performKeyInput { pressKey(key) } }
    }

    @Composable
    private fun Graph(
        state: GraphState = GraphState(),
        direction: GraphDirection = GraphDirection.StartToEnd
    ) {
        TestTheme(analytics = analytics) {
            PantrixGraph(
                nodes = NODES,
                links = LINKS,
                modifier = Modifier.size(width = 360.dp, height = 300.dp),
                state = state,
                direction = direction,
                selectedKey = chosen,
                onSelect = { chosen = it },
                expanded = open,
                onExpandedChange = { open = it },
                tagKey = KEY
            ) { node ->
                Row(modifier = Modifier.padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    PantrixText(text = node.label, modifier = Modifier.weight(1f))
                    GraphFoldButton()
                }
            }
        }
    }

    private fun androidx.compose.ui.test.SemanticsNodeInteractionsProvider.onAllCards(): List<String> =
        onAllNodes(SemanticsMatcher("a card") { it.config.getOrNull(SemanticsProperties.TestTag).isCard() })
            .fetchSemanticsNodes()
            .mapNotNull { it.config.getOrNull(SemanticsProperties.TestTag) }

    private fun String?.isCard(): Boolean = this?.startsWith(CARDS) == true

    private fun told(): List<String> = analytics.events.filter { it.component == "Graph" }.map { event ->
        "${event.action} ${event.props["node"] ?: event.props["to"]}"
    }

    private companion object {
        const val KEY = "g"
        const val GRAPH = "Graph_g"
        const val CARDS = "Graph_g.Node_"
        const val CHAIN = 60
        const val SWIPE = 200f
        const val FOLD_INSET = 12f

        val SIZE = DpSize(120.dp, 40.dp)

        fun card(key: String) = "$CARDS$key"

        val NODES = listOf(
            GraphNode("root", "Root", SIZE),
            GraphNode("a", "Alpha", SIZE),
            GraphNode("b", "Beta", SIZE),
            GraphNode("a1", "Apple", SIZE),
            GraphNode("b1", "Banana", SIZE)
        )
        val LINKS = listOf(
            GraphLink("root", "a", "a"),
            GraphLink("root", "b", "b"),
            GraphLink("a", "a1"),
            GraphLink("b", "b1")
        )
    }
}
