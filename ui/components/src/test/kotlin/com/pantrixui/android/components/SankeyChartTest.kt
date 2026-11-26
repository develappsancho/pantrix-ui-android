package com.pantrixui.android.components

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.inkOn
import com.pantrixui.android.components.chart.common.rememberChartState
import com.pantrixui.android.components.chart.sankey.PantrixSankeyChart
import com.pantrixui.android.components.chart.sankey.SankeyLink
import com.pantrixui.android.components.chart.sankey.SankeyNode
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A sankey on the screen: what a screen reader is told, what the tooltip says, how a pointer, a finger and the keys
 * point at its nodes and press them, and what it draws, looked at in pixels.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SankeyChartTest {
    private val nodes = listOf(
        SankeyNode("search", "Search"),
        SankeyNode("social", "Social"),
        SankeyNode("signup", "Sign-up"),
        SankeyNode("left", "Left")
    )

    private val links = listOf(
        SankeyLink("search", "signup", 300),
        SankeyLink("search", "left", 200),
        SankeyLink("social", "signup", 100),
        SankeyLink("social", "left", 400)
    )

    /** The tests' sankey, in a box of a width, tagged `Sankey_flows`. */
    @SuppressLint("ModifierParameter") // The helper's own modifier, given by name where a test needs it.
    @Composable
    private fun Sankey(
        of: List<SankeyLink> = links,
        modifier: Modifier = Modifier,
        tooltip: ChartTooltip? = ChartTooltip(),
        state: ChartState = rememberChartState(),
        description: String? = null,
        onSelect: ((ChartPoint) -> Unit)? = null
    ) {
        Box(Modifier.width(TILES_WIDTH)) {
            PantrixSankeyChart(
                nodes = nodes,
                links = of,
                modifier = modifier,
                tooltip = tooltip,
                state = state,
                description = description,
                onSelect = onSelect,
                tagKey = "flows"
            )
        }
    }

    /**
     * A screen reader is told the chart, by its description or by its nodes' names, and then each node, column by
     * column: what it counts for, and each of its flows with where it comes from or goes to.
     */
    @Test
    fun a_screen_reader_is_told_the_chart_and_then_each_node() = runComposeUiTest {
        var description by mutableStateOf<String?>(null)
        setContent { TestTheme { Sankey(description = description) } }
        assertEquals("Chart: Search, Social, Sign-up, Left", saidOf(PLOT))
        val said = listOf(
            "Search: 500. To Sign-up: 300. To Left: 200",
            "Social: 500. To Sign-up: 100. To Left: 400",
            "Sign-up: 400. From Search: 300. From Social: 100",
            "Left: 600. From Search: 200. From Social: 400"
        )
        assertEquals(said, (1..4).map { saidOf(node(it)) })
        description = "Where visitors go"
        waitForIdle()
        assertEquals("Where visitors go", saidOf(PLOT))
        onNodeWithTag(SANKEY).assertExists()
    }

    /** In another language a flow is called in that language. */
    @Test
    fun a_flow_is_called_in_the_theme_s_language() = runComposeUiTest {
        setContent { TestTheme(locale = PantrixLocale.Turkish) { Sankey() } }
        assertEquals("Sign-up: 400. Kaynak: Search: 300. Kaynak: Social: 100", saidOf(node(3)))
        assertEquals("Search: 500. Hedef: Sign-up: 300. Hedef: Left: 200", saidOf(node(1)))
    }

    /**
     * The nodes stand in two columns, at the chart's two sides: the sources where lines start, one under the other,
     * and the ends where lines end. Each is as tall as it counts for.
     */
    @Test
    fun the_nodes_stand_in_columns_at_the_chart_s_sides() = runComposeUiTest {
        setContent { TestTheme { Sankey(modifier = Modifier.height(208.dp)) } }
        val plot = boundsOf(PLOT)
        val boxes = (1..4).map { boundsOf(node(it)) }
        assertTrue(boxes.take(2).all { abs((it.left - plot.left).value) < 0.5f }, "the sources at the start: $boxes")
        assertTrue(boxes.drop(2).all { abs((it.right - plot.right).value) < 0.5f }, "the ends at the end: $boxes")
        assertTrue(boxes[0].bottom < boxes[1].top && boxes[2].bottom < boxes[3].top, "one under the other: $boxes")
        // Two hundred dp for a thousand, less the eight between two nodes: a node of five hundred is a hundred tall.
        val heights = boxes.map { (it.bottom - it.top).value }
        listOf(100f, 100f, 80f, 120f).zip(heights).forEach { (expected, height) ->
            assertTrue(abs(expected - height) <= 1f, "as tall as it counts for: $heights")
        }
        assertTrue(boxes.all { abs((it.right - it.left).value - 12f) < 0.5f }, "twelve dp wide: $boxes")
    }

    /**
     * The tooltip has a row for the node that is pointed at, then one for each flow into it and out of it, called
     * by the node at its other end; it has no heading.
     */
    @Test
    fun the_tooltip_tells_the_node_and_its_flows() = runComposeUiTest {
        val state = ChartState()
        var tooltip by mutableStateOf<ChartTooltip?>(ChartTooltip())
        setContent { TestTheme { Sankey(tooltip = tooltip, state = state) } }
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        state.selection = ChartSelection("signup")
        waitForIdle()
        assertEquals(listOf("Sign-up", "400", "From Search", "300", "From Social", "100"), textsUnder(TOOLTIP))
        state.selection = ChartSelection("search")
        tooltip = ChartTooltip(format = { "${it.toInt()} v" })
        waitForIdle()
        assertEquals(listOf("Search", "500 v", "To Sign-up", "300 v", "To Left", "200 v"), textsUnder(TOOLTIP))
        state.selection = ChartSelection("nowhere")
        waitForIdle()
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        state.selection = ChartSelection("left")
        tooltip = null
        waitForIdle()
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
    }

    /**
     * A node too tall for the tooltip to stand over it or under it has it beside it, and stays in sight itself:
     * after a node of the first column, and before one of the last.
     */
    @Test
    fun the_tooltip_of_a_tall_node_stands_beside_it() = runComposeUiTest {
        val state = ChartState()
        // Search is all but as tall as the chart, and the two ends half of it each.
        val tall = listOf(SankeyLink("search", "signup", 1000), SankeyLink("search", "left", 1000)) +
            SankeyLink("social", "left", 1)
        setContent { TestTheme { Sankey(of = tall, modifier = Modifier.height(90.dp), state = state) } }
        val plot = boundsOf(PLOT)
        state.selection = ChartSelection("search")
        waitForIdle()
        val source = boundsOf(node(1))
        val after = boundsOf(TOOLTIP)
        assertTrue(after.left > source.right && after.right <= plot.right, "after the node: $after by $source")
        assertTrue(after.top >= plot.top && after.bottom <= plot.bottom, "in the chart: $after in $plot")
        state.selection = ChartSelection("left")
        waitForIdle()
        val end = boundsOf(node(4))
        val before = boundsOf(TOOLTIP)
        assertTrue(before.right < end.left && before.left >= plot.left, "before the node: $before by $end")
    }

    /** A mouse points at the node it is over, and lets go between the nodes and as it leaves the chart. */
    @Test
    fun a_mouse_points_at_the_node_it_is_over() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Sankey(state = state) } }
        listOf(1 to "search", 4 to "left", 2 to "social", 3 to "signup").forEach { (number, key) ->
            plot().performMouseInput { moveTo(over(number)) }
            waitForIdle()
            assertEquals(ChartSelection(key), state.selection, "over the node $number")
        }
        // On a flow, between two columns: the flow is pointed at, by the node it leaves and the one it reaches.
        plot().performMouseInput { moveTo(Offset((over(1).x + over(3).x) / 2f, over(1).y)) }
        waitForIdle()
        assertEquals("search", state.selection?.series, "between the columns")
        plot().performMouseInput { moveTo(over(2)) }
        waitForIdle()
        plot().performMouseInput { exit() }
        waitForIdle()
        assertNull(state.selection)
    }

    /**
     * A press hands the node over and reports it by its key; a finger on the node it points at lets go of it, and
     * a screen reader presses a node by its box.
     */
    @Test
    fun a_press_hands_the_node_over_and_reports_it() = runComposeUiTest {
        val state = ChartState()
        val pressed = mutableListOf<ChartPoint>()
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                Sankey(state = state, onSelect = { pressed += it })
            }
        }
        plot().performTouchInput { click(over(3)) }
        waitForIdle()
        assertEquals(ChartSelection("signup"), state.selection)
        val told = pressed.map { listOf(it.series, it.name, it.x, it.label, it.value, it.text) }
        assertEquals(listOf(listOf<Any>("signup", "Sign-up", "signup", "Sign-up", 400.0, "400")), told)
        assertEquals(
            listOf(PantrixUiEvent("Sankey", "select", SANKEY, null, mapOf("node" to "signup"))),
            analytics.events
        )
        plot().performTouchInput { click(over(3)) }
        waitForIdle()
        assertNull(state.selection, "a finger on the node it points at lets go of it")
        onNodeWithTag(node(2)).performSemanticsAction(SemanticsActions.OnClick)
        waitForIdle()
        assertEquals(ChartSelection("social"), state.selection)
        assertEquals(listOf("signup", "social"), pressed.map { it.series })
    }

    /**
     * An arrow goes to the nearest node the way it points: down a column, and across to the column beside it.
     * Home and End go to the first node and the last, Escape lets go, and Enter presses.
     */
    @Test
    fun an_arrow_goes_to_the_nearest_node_the_way_it_points() = runComposeUiTest {
        val state = ChartState()
        val pressed = mutableListOf<ChartPoint>()
        setKeyboardContent {
            TestTheme { Sankey(state = state, onSelect = { pressed += it }) }
        }
        plot().requestFocus()
        waitForIdle()
        val steps = listOf(
            Key.MoveHome to "search",
            Key.DirectionDown to "social",
            Key.DirectionDown to "social",
            Key.DirectionRight to "left",
            Key.DirectionUp to "signup",
            Key.DirectionLeft to "search",
            Key.MoveEnd to "left"
        )
        steps.forEach { (key, at) ->
            press(key)
            assertEquals(ChartSelection(at), state.selection, "after $key")
        }
        press(Key.Enter)
        assertEquals(listOf("left"), pressed.map { it.series })
        press(Key.Escape)
        assertNull(state.selection)
    }

    /** Links that lead back to where they came from have no columns to stand in: the chart refuses them. */
    @Test
    fun links_that_lead_back_are_refused() = runComposeUiTest {
        val back = listOf(SankeyLink("search", "signup", 1), SankeyLink("signup", "search", 1))
        assertFailsWith<IllegalArgumentException> { setContent { TestTheme { Sankey(of = back) } } }
    }

    /**
     * A node is drawn in the colour of its place, or its own; a flow in the colour of the node it leaves, fainter
     * than the nodes, from the one to the other. Where nothing flows there is the page.
     */
    @Test
    fun a_flow_is_drawn_in_the_colour_of_the_node_it_leaves() = runComposeUiTest {
        val two = listOf(SankeyNode("a", "A"), SankeyNode("b", "B", OWN_PINK), SankeyNode("x", "X"))
        val flows = listOf(SankeyLink("a", "x", 100), SankeyLink("b", "x", 100))
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixSankeyChart(two, flows, Modifier.width(200.dp).height(100.dp), names = false, tagKey = "flows")
            }
        }
        val drawn = drawnAs(PLOT)
        val first = TOLD_APART.chart[0]
        assertEquals(800 to 400, drawn.width to drawn.height)
        // Twelve dp wide, at the chart's two sides: the sources a hundred and eighty-four pixels each, and
        // thirty-two apart.
        assertClose(first, drawn[24, 90], "the first source")
        assertClose(OWN_PINK, drawn[24, 310], "the second, in its own colour")
        assertClose(COLOR_PAGE, drawn[24, 200], "between the two")
        assertClose(TOLD_APART.chart[2], drawn[776, 200], "the node they flow to, in the colour of its place")
        assertClose(first.faint(FLOW), drawn[100, 90], "the flow out of the first source")
        assertClose(OWN_PINK.faint(FLOW), drawn[100, 310], "the flow out of the second")
        assertClose(first.faint(FLOW), drawn[700, 100], "the first flow where it arrives")
        assertClose(first.faint(FLOW), drawn[400, 50], "the first flow halfway, over the middle of its band")
        assertClose(first.faint(FLOW), drawn[400, 140], "and under it")
        assertClose(OWN_PINK.faint(FLOW), drawn[700, 300], "the second where it arrives")
        assertClose(COLOR_PAGE, drawn[100, 200], "between the two flows, where they leave")
    }

    /**
     * A node's name is written on a plate of the tooltip's fill, most of it, so that it reads over a flow of any
     * colour: the plate reaches a little before the name, and the flow shows through it faintly. Over and under the
     * plate is the flow itself.
     */
    @Test
    fun a_name_is_written_on_a_plate() = runComposeUiTest {
        val two = listOf(SankeyNode("a", "A"), SankeyNode("b", "B", OWN_PINK), SankeyNode("x", "X"))
        val flows = listOf(SankeyLink("a", "x", 100), SankeyLink("b", "x", 100))
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixSankeyChart(two, flows, Modifier.width(200.dp).height(100.dp), tagKey = "flows")
            }
        }
        val drawn = drawnAs(PLOT)
        val flow = TOLD_APART.chart[0].faint(FLOW)
        // The first node is twelve dp wide, its name eight dp past it and halfway up it, and the plate begins three
        // dp before the name: at 68 pixels.
        assertClose(TOLD_APART.surface.copy(alpha = 0.8f).compositeOver(flow), drawn[72, 92], "the plate")
        assertClose(flow, drawn[72, 170], "the flow under it")
        assertClose(flow, drawn[60, 92], "and before it")
    }

    /**
     * While a node is pointed at, its flows are drawn stronger and every other fainter still, and the node has a
     * ring inside it, in the one of black and white that reads on its colour.
     */
    @Test
    fun the_flows_of_the_node_pointed_at_are_drawn_stronger() = runComposeUiTest {
        val state = ChartState()
        val two = listOf(SankeyNode("a", "A"), SankeyNode("b", "B"), SankeyNode("x", "X"))
        val flows = listOf(SankeyLink("a", "x", 100), SankeyLink("b", "x", 100))
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixSankeyChart(
                    nodes = two,
                    links = flows,
                    modifier = Modifier.width(200.dp).height(100.dp),
                    names = false,
                    tooltip = null,
                    state = state,
                    tagKey = "flows"
                )
            }
        }
        val first = TOLD_APART.chart[0]
        val second = TOLD_APART.chart[1]
        state.selection = ChartSelection("a")
        waitForIdle()
        val one = drawnAs(PLOT)
        assertClose(first.faint(POINTED), one[100, 90], "the flow of the node that is pointed at")
        assertClose(second.faint(ASIDE), one[100, 310], "the other flow")
        assertClose(inkOn(first.compositeOver(TOLD_APART.surface)), one[2, 90], "the ring inside the node")
        assertClose(first, one[24, 90], "the node inside its ring")
        assertClose(second, one[2, 310], "the other node has no ring")
        // The node both flow to: both are its flows.
        state.selection = ChartSelection("x")
        waitForIdle()
        val both = drawnAs(PLOT)
        assertClose(first.faint(POINTED), both[100, 90], "the first flow of the node they reach")
        assertClose(second.faint(POINTED), both[100, 310], "and the second")
    }

    /** This colour as a flow is drawn in it: so much of it over the page. */
    private fun Color.faint(share: Float): Color = copy(alpha = share).compositeOver(COLOR_PAGE)

    private fun ComposeUiTest.plot(): SemanticsNodeInteraction = onNodeWithTag(PLOT)

    private fun ComposeUiTest.over(number: Int): Offset = middleOf(node(number), within = PLOT)

    private fun ComposeUiTest.press(key: Key) {
        plot().performKeyInput { pressKey(key) }
        waitForIdle()
    }

    private companion object {
        const val SANKEY = "Sankey_flows"
        const val PLOT = "$SANKEY.Plot"
        const val TOOLTIP = "$SANKEY.Tooltip"

        /** How much of its colour a flow has: as it is, of the node that is pointed at, and of another. */
        const val FLOW = 0.35f
        const val POINTED = 0.6f
        const val ASIDE = 0.15f

        fun node(number: Int): String = "$SANKEY.Node_$number"
    }
}
