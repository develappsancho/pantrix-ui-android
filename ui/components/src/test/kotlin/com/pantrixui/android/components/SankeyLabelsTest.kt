package com.pantrixui.android.components

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.PlacedWords
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPaint
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.sankey.PantrixSankeyChart
import com.pantrixui.android.components.chart.sankey.SankeyLink
import com.pantrixui.android.components.chart.sankey.SankeyModel
import com.pantrixui.android.components.chart.sankey.SankeyNode
import com.pantrixui.android.components.chart.sankey.SankeyNodes
import com.pantrixui.android.components.chart.sankey.SankeyParts
import com.pantrixui.android.components.chart.sankey.SankeyWords
import com.pantrixui.android.components.chart.tile.TileRoom
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * What a sankey's nodes count for, written beside them, and flows in colours of their own.
 *
 * Every letter is six pixels wide and a line ten tall, so that each place is a sum. A node is six wide, two nodes of a
 * column are four apart, and words stand four from their node.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SankeyLabelsTest {
    /** A sends thirty to X and twenty to Y, and B fifty to Y. */
    private val nodes = listOf("a", "b", "x", "y").map { SankeyNode(it, it.uppercase()) }
    private val links = listOf(SankeyLink("a", "x", 30), SankeyLink("a", "y", 20), SankeyLink("b", "y", 50))

    /**
     * A node's value stands after its name as the labels write it, or short in the theme's language, and not as the
     * tooltip writes it. A name stands alone without labels, and where they write nothing for its node.
     */
    @Test
    fun what_a_node_counts_for_stands_after_its_name() {
        assertEquals(listOf("A 50", "B 50", "X 30", "Y 70"), written(parts()))
        val thousands = parts(links = listOf(SankeyLink("a", "x", 12_000)), format = { "as the tooltip writes it" })
        assertEquals(listOf("A 12K", "X 12K"), written(thousands))
        val shares = ChartDataLabels(format = { if (it < 50) "" else "${it.toInt()}%" })
        assertEquals(listOf("A 50%", "B 50%", "X", "Y 70%"), written(parts(labels = shares)))
        assertEquals(listOf("A", "B", "X", "Y"), written(parts(labels = null)))
    }

    /** The words stand where a name does: a gap after a node, and before one of the last column, read either way. */
    @Test
    fun the_words_stand_beside_their_node() {
        val words = parts().lay(BOX, room()).words.sortedBy { it.text }
        val expected = listOf(
            PlacedWords("A 50", 10f, 19f),
            PlacedWords("B 50", 10f, 71f),
            PlacedWords("X 30", 178f, 9.5f),
            PlacedWords("Y 70", 178f, 61.5f)
        )
        assertEquals(expected, words)
        val fromTheRight = parts().lay(BOX, room(rtl = true)).words.sortedBy { it.text }
        assertEquals(listOf(178f, 178f, 10f, 10f), fromTheRight.map { it.x })
    }

    /**
     * Where a name and its value have no room together the name is cut short and the value kept, and the words across
     * from them are counted with their value. Where not a letter of the name has room beside the value the name stands
     * alone. A chart without names writes a value whole or not at all.
     */
    @Test
    fun a_name_is_cut_short_and_what_it_counts_for_is_kept() {
        // The two have thirty-one letters between them: "B 1234" takes six, and " 1234" five.
        assertEquals(listOf("N".repeat(20) + " 1234", "B 1234"), twoAcross("N".repeat(20)))
        assertEquals(listOf("N".repeat(19) + "\u2026 1234", "B 1234"), twoAcross("N".repeat(21)))
        // Two long ones have half each, fifteen letters: a value of twelve leaves the name one, and of thirteen none.
        val long = "N".repeat(40)
        val twelve = "1".repeat(12)
        assertEquals(List(2) { "N\u2026 $twelve" }, twoAcross(long, other = long, value = twelve))
        assertEquals(List(2) { "N".repeat(14) + "\u2026" }, twoAcross(long, other = long, value = "1".repeat(13)))
        assertEquals(listOf("1234", "1234"), twoAcross(long, names = false))
        val fifteen = "1".repeat(15)
        assertEquals(listOf(fifteen, fifteen), twoAcross("N", names = false, value = fifteen))
        assertEquals(emptyList(), twoAcross("N", names = false, value = "1".repeat(16)))
    }

    /**
     * A flow given a colour has it as its band, where it is handed over and on its row in the tooltips of both its
     * nodes. The others have the colour of the node they leave, and on a row that of the node at the other end.
     */
    @Test
    fun a_flow_has_the_colour_it_is_given() {
        val told = parts(links = listOf(links[0], SankeyLink("a", "y", 20, Color.Magenta), links[2]))
        val drawn = listOf(Color.Blue, Color.Magenta, Color.Red)
        assertEquals(drawn, told.lay(BOX, room()).ribbons.map { it.color })
        assertEquals(drawn, (4..6).map { told.pointAt(it)?.color })
        assertEquals(listOf(Color.Blue, Color.Green, Color.Magenta), told.rowsOf(0).map { it.color })
        assertEquals(listOf(Color.Yellow, Color.Magenta, Color.Red), told.rowsOf(3).map { it.color })
    }

    /** Links between the same two nodes are one flow, in the colour of the first of them that flows and gives one. */
    @Test
    fun a_flow_of_several_links_has_the_first_colour_given() {
        val several = listOf(Color.Cyan to 0, Color.Unspecified to 10, Color.Magenta to 10, Color.Red to 10)
        val links = several.map { (color, value) -> SankeyLink("a", "x", value, color) }
        val flow = SankeyModel(nodes, links).flows.single()
        assertEquals(30.0 to Color.Magenta, flow.amount to flow.color)
    }

    @Test
    fun a_link_is_told_from_another_by_its_colour() {
        val red = SankeyLink("a", "x", 1, Color.Red)
        assertEquals(red, SankeyLink("a", "x", 1.0, Color.Red))
        assertEquals(red.hashCode(), SankeyLink("a", "x", 1.0, Color.Red).hashCode())
        assertNotEquals(red, SankeyLink("a", "x", 1))
    }

    /** On the screen a flow is drawn in its colour, as faint as the others, and the node it leaves in the node's. */
    @Test
    fun a_flow_is_drawn_in_the_colour_it_is_given() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Flows(listOf(SankeyLink("a", "x", 100, OWN_PINK), FROM_B)) } }
        val drawn = drawnAs(PLOT)
        assertClose(TOLD_APART.chart[0], drawn[24, 90], "the node it leaves")
        assertClose(OWN_PINK.faint(), drawn[100, 90], "the flow where it leaves")
        assertClose(OWN_PINK.faint(), drawn[700, 100], "and where it arrives")
        assertClose(TOLD_APART.chart[1].faint(), drawn[100, 310], "the flow given none, in its node's")
    }

    /** A value is written on the plate a name has, in the colour the chart writes in, and only with labels. */
    @Test
    fun what_a_node_counts_for_is_written_where_the_chart_has_labels() = runComposeUiTest {
        var labels by mutableStateOf<ChartDataLabels?>(null)
        setContent {
            ColorPage(colors = TOLD_APART) { Flows(listOf(SankeyLink("a", "x", 100), FROM_B), labels) }
        }
        val flow = TOLD_APART.chart[0].faint()
        assertClose(flow, plot()[72, 92], "the flow, with nothing written on it")
        labels = ChartDataLabels(format = { "8" })
        // The plate begins three dp before the words, which stand eight past a node of twelve: at 68 pixels.
        val drawn = plot()
        assertClose(TOLD_APART.surface.copy(alpha = 0.8f).compositeOver(flow), drawn[72, 92], "the plate")
        assertClose(flow, drawn[72, 170], "the flow under it")
        val words = (68 until 130).flatMap { x -> (60 until 124).map { y -> drawn[x, y] } }
        assertTrue(words.any { it.isAsGoodAs(TOLD_APART.textSecondary) }, "in the colour the chart writes in")
    }

    private fun ComposeUiTest.plot() = waitForIdle().let { drawnAs(PLOT) }

    /** This colour as a flow is drawn in it: so much of it over the page. */
    private fun Color.faint(): Color = copy(alpha = 0.35f).compositeOver(COLOR_PAGE)

    /** Whether this is [other], as far as a drawing rounds a colour. */
    private fun Color.isAsGoodAs(other: Color): Boolean =
        listOf(red - other.red, green - other.green, blue - other.blue).all { abs(it) < 0.03f }

    private fun room(rtl: Boolean = false): TileRoom =
        TileRoom({ IntSize(it.length * 6, 10) }, gap = 2f, labelGap = 4f, pad = 3f, rtl = rtl)

    private fun parts(
        nodes: List<SankeyNode> = this.nodes,
        links: List<SankeyLink> = this.links,
        names: Boolean = true,
        labels: ChartDataLabels? = ChartDataLabels(),
        format: ((Double) -> String)? = null
    ): SankeyParts {
        val words = SankeyWords(PantrixStrings.English, format, names, rtl = false, labels = labels)
        return SankeyParts(SankeyModel(nodes, links), LOOK, words, SankeyNodes(width = 6f, gap = 4f))
    }

    private fun written(parts: SankeyParts): List<String> = parts.lay(BOX, room()).words.map { it.text }.sorted()

    /** What is written of a node called [name] and one across from it, in the room between them: 192 pixels. */
    private fun twoAcross(
        name: String,
        other: String = "B",
        value: String = "1234",
        names: Boolean = true
    ): List<String> {
        val labels = ChartDataLabels(format = { value })
        val nodes = listOf(SankeyNode("a", name), SankeyNode("b", other))
        val two = parts(nodes, listOf(SankeyLink("a", "b", 1)), names, labels)
        return two.lay(BOX, room()).words.map { it.text }
    }

    private companion object {
        val BOX = IntSize(212, 100)
        const val PLOT = "Sankey_flows.Plot"
        val FROM_B = SankeyLink("b", "x", 100)
        val LOOK = ChartLook(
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
            tag = null
        )
    }
}

/** A sankey of A and B flowing into X, 200 by 100 dp, with no names. */
@Composable
private fun Flows(
    links: List<SankeyLink>,
    labels: ChartDataLabels? = null
) {
    PantrixSankeyChart(
        nodes = listOf(SankeyNode("a", "A"), SankeyNode("b", "B"), SankeyNode("x", "X")),
        links = links,
        modifier = Modifier.width(200.dp).height(100.dp),
        names = false,
        labels = labels,
        tagKey = "flows"
    )
}
