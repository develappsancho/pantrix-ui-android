package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPaint
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.sankey.PantrixSankeyChart
import com.pantrixui.android.components.chart.sankey.SankeyAlign
import com.pantrixui.android.components.chart.sankey.SankeyLink
import com.pantrixui.android.components.chart.sankey.SankeyModel
import com.pantrixui.android.components.chart.sankey.SankeyNode
import com.pantrixui.android.components.chart.sankey.SankeyNodes
import com.pantrixui.android.components.chart.sankey.SankeyOrder
import com.pantrixui.android.components.chart.sankey.SankeyParts
import com.pantrixui.android.components.chart.sankey.SankeyWords
import com.pantrixui.android.components.chart.tile.Ribbon
import com.pantrixui.android.components.chart.tile.Tile
import com.pantrixui.android.components.chart.tile.TileGeometry
import com.pantrixui.android.components.chart.tile.TileRoom
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A sankey's options: which column a node stands in and in what order, a flow pointed at by itself, and how its
 * nodes are drawn.
 */
@RunWith(RobolectricTestRunner::class)
class SankeyOptionsTest {
    private val look = ChartLook(
        style = ChartStyle(),
        paint = ChartPaint(
            series = listOf(Color.Blue, Color.Red, Color.Green, Color.Yellow),
            grid = Color.Gray,
            axis = Color.Gray,
            label = Color.Black,
            crosshair = Color.Black,
            tooltipContainer = Color.White,
            tooltipBorder = Color.Gray,
            tooltipText = Color.Black,
            tooltipLabel = Color.Black,
            disabled = Color.Gray,
            ring = Color.Black
        ),
        tag = null,
        patterns = true
    )

    /** A sankey of the nodes with the keys [keys], each called by its key in capitals, and the [links] between them. */
    private fun model(
        keys: String,
        vararg links: Pair<String, Int>,
        align: SankeyAlign = SankeyAlign.Justify,
        order: SankeyOrder = SankeyOrder.Given
    ): SankeyModel = SankeyModel(
        keys.map { SankeyNode(it.toString(), it.uppercase()) },
        links.map { (ends, value) -> SankeyLink(ends.substringBefore('>'), ends.substringAfter('>'), value) },
        align,
        order
    )

    private fun SankeyModel.keys(): List<String> = columns.map { column -> column.joinToString("") { nodes[it].key } }

    /**
     * A node stands a column past the nodes that flow into it; where it could stand in more than one, as the
     * alignment says: one nothing flows out of in the last column or as early as it can be, one nothing flows into
     * as late as it can be or a column before those it flows into.
     */
    @Test
    fun a_node_stands_in_the_column_the_alignment_says() {
        val graph = arrayOf("a>b" to 10, "b>c" to 10, "d>c" to 5, "a>e" to 5)
        assertEquals(listOf("ad", "b", "ce"), model("abcde", *graph, align = SankeyAlign.Justify).keys())
        assertEquals(listOf("ad", "be", "c"), model("abcde", *graph, align = SankeyAlign.Start).keys())
        assertEquals(listOf("a", "bd", "ce"), model("abcde", *graph, align = SankeyAlign.End).keys())
        assertEquals(listOf("a", "bde", "c"), model("abcde", *graph, align = SankeyAlign.Center).keys())
        // Centred, a node that something flows into stands where it can first: x a column after a, though the node
        // it flows to stands three past it.
        val long = arrayOf("a>b" to 10, "b>c" to 10, "c>d" to 10, "a>x" to 5, "x>d" to 5)
        assertEquals(listOf("a", "bx", "c", "d"), model("abcdx", *long, align = SankeyAlign.Center).keys())
    }

    /** In a column, the nodes stand in the order that keeps their flows from crossing, or as they were given. */
    @Test
    fun the_nodes_of_a_column_stand_untangled_or_as_given() {
        val crossing = arrayOf("a>y" to 10, "b>x" to 10)
        assertEquals(listOf("ab", "yx"), model("abxy", *crossing, order = SankeyOrder.Untangled).keys())
        assertEquals(listOf("ab", "xy"), model("abxy", *crossing, order = SankeyOrder.Given).keys())
    }

    /**
     * A point is on a band where it is between its two ends, and between its top and its foot there: its top bends
     * halfway, the same either way the band goes.
     */
    @Test
    fun a_point_is_on_a_band_between_its_top_and_its_foot() {
        val on = Ribbon(0, 1, Offset(0f, 0f), Offset(100f, 50f), 10f, Color.Blue, index = 5)
        assertEquals(Offset(50f, 25f), on.middle)
        assertTrue(on.holds(Offset(50f, 30f)) && on.holds(Offset(50f, 25.5f)) && on.holds(Offset(50f, 34.5f)))
        assertTrue(!on.holds(Offset(50f, 24f)) && !on.holds(Offset(50f, 36f)), "over and under it")
        assertTrue(!on.holds(Offset(101f, 50f)) && !on.holds(Offset(-1f, 0f)), "past its ends")
        assertTrue(on.holds(Offset(1f, 0.5f)) && on.holds(Offset(99f, 55f)), "at its ends")
        assertTrue(on.holds(Offset(0f, 5f)) && on.holds(Offset(100f, 55f)), "at the very ends")
        val back = Ribbon(0, 1, Offset(100f, 0f), Offset(0f, 50f), 10f, Color.Blue, index = 5)
        assertTrue(back.holds(Offset(50f, 30f)) && back.holds(Offset(99f, 0.5f)) && !back.holds(Offset(99f, 30f)))
        val flat = Ribbon(0, 1, Offset(10f, 0f), Offset(10f, 50f), 10f, Color.Blue, index = 5)
        assertTrue(!flat.holds(Offset(10f, 5f)), "a band with no length")
        val level = Ribbon(0, 1, Offset(0f, 0f), Offset(100f, 0f), 10f, Color.Blue, index = 5)
        assertTrue(level.holds(Offset(50f, 0f)) && level.holds(Offset(50f, 10f)), "at its very top and foot")
        val lower = Ribbon(0, 1, Offset(0f, 20f), Offset(100f, 60f), 10f, Color.Blue, index = 5)
        assertEquals(Offset(50f, 40f), lower.middle)
    }

    /** Each flow's band stands for the flow: counted after the nodes, in the order the flows were given. */
    @Test
    fun each_band_stands_for_its_flow() {
        val sankey = parts(model("abxy", "a>x" to 30, "a>y" to 20, "b>y" to 50))
        val room = TileRoom({ IntSize(it.length * 6, 10) }, gap = 2f, labelGap = 4f, pad = 3f, rtl = false)
        val laid = sankey.lay(IntSize(200, 100), room)
        assertEquals(listOf(4, 5, 6), laid.ribbons.map { it.index })
        assertEquals(listOf(0 to 2, 0 to 3, 1 to 3), laid.ribbons.map { it.from to it.to })
    }

    /**
     * A pointer points at the rectangle it is on, and off them at the band of a value it is on; a band that stands
     * for no value is never pointed at. A band's tooltip stands by a rectangle a pixel wide across its middle.
     */
    @Test
    fun a_pointer_points_at_a_rectangle_and_off_them_at_a_band() {
        val node = Tile(0, Rect(0f, 0f, 10f, 60f), Color.Blue)
        val flow = Ribbon(0, 1, Offset(10f, 0f), Offset(110f, 50f), 10f, Color.Blue, index = 5)
        val plain = Ribbon(0, 1, Offset(10f, 60f), Offset(110f, 60f), 10f, Color.Blue)
        val geometry = TileGeometry(listOf(node), ribbons = listOf(flow, plain))
        val points = listOf(Offset(5f, 5f), Offset(60f, 30f), Offset(60f, 50f), Offset(60f, 65f))
        assertEquals(listOf(0, 5, -1, -1), points.map(geometry::valueAt))
        assertEquals(Rect(59.5f, 25f, 60.5f, 35f), geometry.anchorOf(5)?.rect)
        assertEquals(node, geometry.anchorOf(0))
        assertNull(geometry.anchorOf(9))
        assertNull(geometry.anchorOf(-1), "the band of no value")
    }

    /**
     * A flow, counted after the nodes, is handed over by the node it leaves as its `series` and the one it reaches as
     * its `x`, called by the two the way it flows, in the colour and the texture of the node it leaves; its tooltip
     * is the flow alone, it is pointed at by its two nodes' keys, and a press on it is reported by them.
     */
    @Test
    fun a_flow_is_handed_over_by_its_two_nodes() {
        val sankey = parts(model("abxy", "a>x" to 30, "a>y" to 20, "b>y" to 50))
        val flow = assertNotNull(sankey.pointAt(4))
        assertEquals(
            listOf<Any>("a", "x", "A → X", 30.0, "30", Color.Blue),
            listOf(flow.series, flow.x, flow.name, flow.value, flow.text, flow.color)
        )
        assertEquals(listOf(flow), sankey.rowsOf(4))
        assertEquals("A → X: 30", sankey.said(4))
        assertEquals(ChartSelection("y", series = "a"), sankey.selectionOf(5))
        val pairs = listOf("a" to "y", "b" to "y", "b" to "x", null to "a")
        assertEquals(listOf(5, 6, -1, 0), pairs.map { (from, to) -> sankey.indexOf(ChartSelection(to, series = from)) })
        assertEquals("b>y" to "a", sankey.reported(6) to sankey.reported(0))
        assertEquals(sankey.patternOf(1), sankey.patternOf(6))
        assertEquals(ChartPattern.Diagonal, sankey.patternOf(6))
        val back = parts(model("abxy", "a>x" to 30), rtl = true)
        assertEquals("A ← X", back.pointAt(4)?.name)
        assertNull(sankey.pointAt(7), "past the flows")
        assertEquals(1.0, parts(model("ab", "a>b" to 1)).pointAt(0)?.value, "a node that counts for one")
    }

    /** The parts of [model], its nodes twelve pixels wide and eight apart. */
    private fun parts(
        model: SankeyModel,
        rtl: Boolean = false
    ): SankeyParts =
        SankeyParts(model, look, SankeyWords(PantrixStrings.English, null, names = true, rtl), SankeyNodes(12f, 8f))
}

/** A sankey's flows and nodes as the chart draws them and hands them over. */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class SankeyOptionsChartTest {
    private val nodes = listOf(SankeyNode("search", "Search"), SankeyNode("signup", "Sign-up"))
    private val links = listOf(SankeyLink("search", "signup", 300))

    /**
     * A pointer on a flow points at it: the tooltip names its two nodes the way it flows, and a press on it hands it
     * over and reports it by its two nodes' keys.
     */
    @Test
    fun a_flow_is_pointed_at_and_pressed() = runComposeUiTest {
        val state = ChartState()
        val pressed = mutableListOf<ChartPoint>()
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                Box(Modifier.width(TILES_WIDTH)) {
                    PantrixSankeyChart(nodes, links, state = state, onSelect = { pressed += it }, tagKey = "flows")
                }
            }
        }
        // The one flow fills the room between the two nodes: the plot's middle is on it.
        val plot = onNodeWithTag(PLOT)
        plot.performMouseInput { moveTo(center) }
        waitForIdle()
        assertEquals(ChartSelection("signup", series = "search"), state.selection)
        assertTrue(textsUnder(TOOLTIP).any { it == "Search → Sign-up" }, "${textsUnder(TOOLTIP)}")
        plot.performMouseInput { click(center) }
        waitForIdle()
        assertEquals(listOf("search" to "signup"), pressed.map { it.series to it.x })
        assertEquals(
            listOf(PantrixUiEvent("Sankey", "select", SANKEY, null, mapOf("node" to "search>signup"))),
            analytics.events
        )
    }

    /** A node is as wide as the style's `nodeWidth`. */
    @Test
    fun a_node_is_as_wide_as_the_style_says() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.width(TILES_WIDTH)) {
                    PantrixSankeyChart(nodes, links, style = ChartStyle(nodeWidth = 20.dp), tagKey = "flows")
                }
            }
        }
        val node = onNodeWithTag("$SANKEY.Node_1").getUnclippedBoundsInRoot()
        assertEquals(20.dp, node.right - node.left)
    }

    private companion object {
        const val SANKEY = "Sankey_flows"
        const val PLOT = "$SANKEY.Plot"
        const val TOOLTIP = "$SANKEY.Tooltip"
    }
}
