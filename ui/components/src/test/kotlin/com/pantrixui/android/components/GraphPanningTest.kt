package com.pantrixui.android.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.graph.GraphDirection
import com.pantrixui.android.components.data.graph.GraphLink
import com.pantrixui.android.components.data.graph.GraphNode
import com.pantrixui.android.components.data.graph.GraphPanning
import com.pantrixui.android.components.data.graph.GraphState
import com.pantrixui.android.components.data.graph.PantrixGraph
import com.pantrixui.android.components.elements.text.PantrixText
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Whose a finger is that lands on a graph in a page that scrolls: the graph's, or, where two move the graph, the
 * page's. The graph is taller than its view, so that it can go where the finger does.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class GraphPanningTest {
    private val graph = GraphState()
    private val page = ScrollState(0)

    @Test
    fun one_finger_moves_the_graph_unless_told_otherwise() = runComposeUiTest {
        setContent { Page(GraphPanning.OneFinger) }
        val before = graph.pan
        swipeUp()
        assertTrue(graph.pan.y < before.y, "the graph stayed at $before")
        assertEquals(0, page.value, "the page scrolled")
    }

    @Test
    fun one_finger_scrolls_the_page_where_two_move_the_graph() = runComposeUiTest {
        setContent { Page(GraphPanning.TwoFingers) }
        val before = graph.pan
        swipeUp()
        assertTrue(page.value > 0, "the page stayed")
        assertEquals(before, graph.pan)
        // The page may have flung the graph out of sight, and a finger lands on what is seen.
        runOnIdle { page.dispatchRawDelta(-page.value.toFloat()) }
        onNodeWithTag(GRAPH).performTouchInput {
            down(0, center + Offset(-40f, 40f))
            down(1, center + Offset(40f, 40f))
            repeat(STEPS) {
                updatePointerBy(0, Offset(0f, -STEP_PX))
                updatePointerBy(1, Offset(0f, -STEP_PX))
                move()
            }
            up(0)
            up(1)
        }
        waitForIdle()
        assertTrue(graph.pan.y < before.y, "two fingers left the graph at $before")
    }

    /** A wheel moves the graph with either, on a platform of fingers too, once a pointer has come. */
    @Test
    fun a_wheel_moves_the_graph_where_two_fingers_do() = runComposeUiTest {
        setContent { Page(GraphPanning.TwoFingers) }
        val before = graph.pan
        onNodeWithTag(GRAPH).performMouseInput { moveTo(center) }
        waitForIdle()
        // The clock is moved by hand: a page in a browser is not idle while a wheel's scroll goes on.
        mainClock.autoAdvance = false
        onNodeWithTag(GRAPH).performMouseInput { repeat(3) { scroll(1f) } }
        mainClock.advanceTimeBy(1_000L)
        assertTrue(graph.pan.y < before.y, "the wheel left the graph at $before")
    }

    private fun ComposeUiTest.swipeUp() {
        onNodeWithTag(GRAPH).performTouchInput { swipe(center + Offset(0f, 60f), center - Offset(0f, 60f)) }
        waitForIdle()
    }

    @Composable
    private fun Page(panning: GraphPanning) {
        TestTheme {
            Column(Modifier.size(width = 300.dp, height = 300.dp).verticalScroll(page)) {
                PantrixGraph(
                    nodes = List(CARDS) { GraphNode(key = "$it", label = "Card $it", size = DpSize(120.dp, 40.dp)) },
                    links = List(CARDS - 1) { GraphLink(from = "$it", to = "${it + 1}") },
                    modifier = Modifier.fillMaxWidth().height(240.dp),
                    state = graph,
                    direction = GraphDirection.TopToBottom,
                    zoomButtons = false,
                    panning = panning,
                    tagKey = "page"
                ) { node -> PantrixText(text = node.label) }
                Box(Modifier.fillMaxWidth().height(600.dp))
            }
        }
    }
}

private const val GRAPH = "Graph_page"
private const val CARDS = 12
private const val STEPS = 6
private const val STEP_PX = 10f
