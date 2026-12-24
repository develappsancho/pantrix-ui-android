package com.pantrixui.android.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.PlacedWords
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPaint
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.sankey.Flow
import com.pantrixui.android.components.chart.sankey.SankeyLink
import com.pantrixui.android.components.chart.sankey.SankeyModel
import com.pantrixui.android.components.chart.sankey.SankeyNode
import com.pantrixui.android.components.chart.sankey.SankeyNodes
import com.pantrixui.android.components.chart.sankey.SankeyParts
import com.pantrixui.android.components.chart.sankey.SankeyWords
import com.pantrixui.android.components.chart.tile.Ribbon
import com.pantrixui.android.components.chart.tile.TileRoom
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * How a sankey's links are counted and its nodes set out in columns, what a node is to a tooltip and a screen
 * reader, and where the nodes, their bands and their names are laid out: in a writing of six pixels to a letter
 * and ten to a line, so that every place is a sum. A node is six wide, two nodes of a column are four apart, and
 * a name stands four from its node.
 */
@RunWith(RobolectricTestRunner::class)
class SankeyModelTest {
    private val measure: (String) -> IntSize = { IntSize(it.length * 6, 10) }
    private val look = ChartLook(
        style = ChartStyle(),
        paint = ChartPaint(
            series = listOf(Color.Blue, Color.Red, Color.Green),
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

    private fun room(rtl: Boolean = false): TileRoom = TileRoom(measure, gap = 2f, labelGap = 4f, pad = 3f, rtl = rtl)

    /** A sankey of the nodes with the keys [keys], each called by its key in capitals, and the [links] between them. */
    private fun model(
        keys: String,
        vararg links: SankeyLink
    ): SankeyModel = SankeyModel(keys.map { SankeyNode(it.toString(), it.uppercase()) }, links.toList())

    private fun parts(
        model: SankeyModel,
        names: Boolean = true,
        format: ((Double) -> String)? = null
    ): SankeyParts {
        val words = SankeyWords(PantrixStrings.English, format, names, rtl = false)
        return SankeyParts(model, look, words, SankeyNodes(6f, 4f))
    }

    private fun link(
        ends: String,
        value: Number
    ): SankeyLink = SankeyLink(ends.substringBefore('>'), ends.substringAfter('>'), value)

    /** Two sources and two ends: A sends thirty to X and twenty to Y, and B fifty to Y. */
    private val twoByTwo: SankeyModel get() = model("abxy", link("a>x", 30), link("a>y", 20), link("b>y", 50))

    /**
     * Links between the same two nodes are one flow, of what they come to together, in the order the pairs are
     * first named; a link whose value is no number, has no end or is not over nought is no flow.
     */
    @Test
    fun links_between_the_same_two_nodes_are_one_flow() {
        val counted = model(
            "abxy",
            link("b>y", Double.NaN),
            link("a>x", 30),
            link("a>y", 20),
            link("b>y", -2),
            link("a>x", 5),
            link("b>y", 0),
            link("b>y", Double.POSITIVE_INFINITY),
            link("b>y", 50)
        )
        assertEquals(listOf(Flow(0, 2, 35.0), Flow(0, 3, 20.0), Flow(1, 3, 50.0)), counted.flows)
        // A node counts for the greater of what flows into it and out of it, and for nothing where no flow names it.
        assertEquals(listOf(55.0, 50.0, 35.0, 70.0), counted.totals)
        val through = model("abcz", link("a>b", 10), link("b>c", 4))
        assertEquals(listOf(10.0, 10.0, 4.0, 0.0), through.totals)
        assertEquals(listOf(0, 1, 2, -1, -1, -1), listOf<Any?>("a", "b", "c", "z", "q", 1).map(through::indexOf))
        // However little flows, the nodes it flows between have their place; a link of nothing gives them none.
        val little = model("ab", link("a>b", 0.5))
        assertEquals(listOf(0, 1), listOf("a", "b").map(little::indexOf))
        val nothing = model("ab", link("a>b", 0))
        assertEquals(emptyList(), nothing.flows)
        assertEquals(emptyList(), nothing.columns)
        assertEquals(listOf(-1, -1), listOf("a", "b").map(nothing::indexOf))
    }

    /**
     * A link has to lead from a node of the chart to another node of it, and the links one way: a node the chart
     * does not have, a link from a node to itself, links that lead back, and two nodes with one key are refused.
     */
    @Test
    fun links_that_lead_nowhere_or_back_are_refused() {
        fun refused(make: () -> SankeyModel): String =
            assertFailsWith<IllegalArgumentException> { make() }.message.orEmpty()
        assertTrue("from a node of it: q" in refused { model("ab", link("q>b", 1)) })
        assertTrue("to a node of it: q" in refused { model("ab", link("a>q", 1)) })
        assertTrue("from one node to another: a" in refused { model("ab", link("a>a", 1)) })
        assertTrue("[a, b]" in refused { model("ab", link("a>b", 1), link("b>a", 1)) })
        // The node that leads into a ring is no part of it.
        val ring = arrayOf(link("s>a", 1), link("a>b", 1), link("b>c", 1), link("c>a", 1))
        assertTrue("[a, b, c]" in refused { model("sabc", *ring) })
        assertTrue("[a]" in refused { SankeyModel(listOf(SankeyNode("a", "A"), SankeyNode("a", "B")), emptyList()) })
        // A link that counts for nothing is still a link of the chart's nodes, and of two different ones.
        assertTrue("another: a" in refused { model("ab", link("a>a", 0)) })
    }

    /**
     * A node nothing flows into stands in the first column, every other a column past the last of the nodes that
     * flow into it, and a node nothing flows out of in the last. A node no flow names stands in none.
     */
    @Test
    fun a_node_stands_a_column_past_those_that_flow_into_it() {
        assertEquals(listOf(listOf(0, 1), listOf(2, 3)), twoByTwo.columns)
        assertEquals(listOf(listOf(0), listOf(1), listOf(2)), model("abc", link("a>b", 1), link("b>c", 1)).columns)
        // D ends what flows into it, and stands with C in the last column though it is a step from A.
        val ended = model("abcdz", link("a>b", 2), link("b>c", 2), link("a>d", 1))
        assertEquals(listOf(listOf(0), listOf(1), listOf(2, 3)), ended.columns)
        // A node two ways lead to stands past the longer of them.
        val longer = model("abc", link("a>c", 1), link("a>b", 1), link("b>c", 1))
        assertEquals(listOf(listOf(0), listOf(1), listOf(2)), longer.columns)
        assertEquals(emptyList(), model("ab").columns)
    }

    /**
     * In a column the nodes stand in the order that keeps their flows level: where the nodes they flow from stand,
     * on average, weighed by how much flows. Nodes that would stand at one height keep the order they were given in.
     */
    @Test
    fun the_nodes_of_a_column_are_put_where_their_flows_come_from() {
        // A flows to Y and B to X: the two ends change places, and the sources stay.
        assertEquals(listOf(listOf(0, 1), listOf(3, 2)), model("abxy", link("a>y", 1), link("b>x", 1)).columns)
        // X has a little from A, at the top, and much from B, under it: it stands under Y, which has A alone.
        val weighed = model("abxy", link("a>x", 1), link("a>y", 100), link("b>x", 100))
        assertEquals(listOf(listOf(0, 1), listOf(3, 2)), weighed.columns)
        // The sources are put by where they flow to: C holds Y under X, and B, which flows to X, goes over A.
        val back = model("abcxy", link("a>y", 10), link("b>x", 10), link("c>y", 100))
        assertEquals(listOf(listOf(1, 0, 2), listOf(3, 4)), back.columns)
        // Two ends that one source feeds alike keep the order they were given in.
        assertEquals(listOf(listOf(0), listOf(1, 2)), model("axy", link("a>y", 1), link("a>x", 1)).columns)
        // Where a node stands is how far down its own column it is, whatever the size of that column: Y stands by P,
        // the first of three, and X by what S sends it past the three of them.
        val middles = arrayOf(link("s>p", 1), link("s>q", 1), link("s>r", 1), link("q>y", 0.01), link("s>x", 1))
        val underTheFirst = model("spqrxy", *middles, link("p>y", 10), link("r>y", 0.01))
        assertEquals(listOf(listOf(0), listOf(1, 2, 3), listOf(5, 4)), underTheFirst.columns)
        // What S sends to X goes past them under the last, where it comes among nodes that stand as high as it: X
        // stands under Y though Y has nearly all of its own from R.
        val underTheLast = model("spqryx", *middles, link("r>y", 10), link("p>y", 0.01))
        assertEquals(listOf(listOf(0), listOf(1, 2, 3), listOf(4, 5)), underTheLast.columns)
    }

    /**
     * A node is handed over with what it counts for; its tooltip has a row for the node, then for each flow into
     * it and each out of it, called by the node at the other end and in that node's colour. A screen reader is
     * told the same, one after another.
     */
    @Test
    fun a_node_is_told_with_where_its_flows_come_from_and_go_to() {
        val told = parts(twoByTwo)
        assertEquals(ChartPoint("y", "Y", "y", "Y", 70.0, "70", Color.Blue), told.pointAt(3))
        val ofY = listOf(
            ChartPoint("y", "Y", "y", "Y", 70.0, "70", Color.Blue),
            ChartPoint("a", "From A", "a", "A", 20.0, "20", Color.Blue),
            ChartPoint("b", "From B", "b", "B", 50.0, "50", Color.Red)
        )
        assertEquals(ofY, told.rowsOf(3))
        val ofA = listOf(
            ChartPoint("a", "A", "a", "A", 50.0, "50", Color.Blue),
            ChartPoint("x", "To X", "x", "X", 30.0, "30", Color.Green),
            ChartPoint("y", "To Y", "y", "Y", 20.0, "20", Color.Blue)
        )
        assertEquals(ofA, told.rowsOf(0))
        assertEquals("Y: 70. From A: 20. From B: 50", told.said(3))
        assertEquals("A: 50. To X: 30. To Y: 20", told.said(0))
        assertNull(told.headingOf(3))
        assertEquals(listOf(0, 1, 2, 3), told.indexes)
        assertEquals("b" to ChartSelection("b"), told.reported(1) to told.selectionOf(1))
        assertEquals(listOf(1, -1, -1), listOf(ChartSelection("b"), ChartSelection("q"), null).map(told::indexOf))
        // As the tooltip says, where it says.
        val units = parts(twoByTwo, format = { "${it.toInt()}u" })
        assertEquals(listOf("70u", "20u", "50u"), units.rowsOf(3).map { it.text })
        // A node no flow names has no place in the chart, and nothing is told of it.
        val alone = parts(model("abz", link("a>b", 3)))
        assertNull(alone.pointAt(2))
        assertEquals(emptyList(), alone.rowsOf(2))
        assertNull(alone.said(2))
        assertNull(alone.pointAt(9))
        assertEquals(listOf(0, 1), alone.indexes)
        // A node in the middle has both: what flows in before what flows out.
        val middle = parts(model("abc", link("a>b", 4), link("b>c", 4)))
        assertEquals(listOf("B", "From A", "To C"), middle.rowsOf(1).map { it.name })
        val own = SankeyModel(listOf(SankeyNode("a", "A", Color.Magenta), SankeyNode("b", "B")), listOf(link("a>b", 1)))
        assertEquals(listOf(Color.Magenta, Color.Red), listOf(parts(own).colorOf(0), parts(own).colorOf(1)))
    }

    /**
     * The columns stand at the box's two sides, each in the middle of its height; a node is six wide and as tall
     * as it counts for, on the scale of the fullest column, with four between two nodes of a column.
     */
    @Test
    fun the_nodes_stand_in_columns_as_tall_as_they_count_for() {
        val geometry = parts(twoByTwo).lay(IntSize(212, 100), room())
        val rects = listOf(
            Rect(0f, 0f, 6f, 48f),
            Rect(0f, 52f, 6f, 100f),
            Rect(206f, 0f, 212f, 29f),
            Rect(206f, 33f, 212f, 100f)
        )
        assertEquals(rects, geometry.tiles.map { it.rect })
        assertEquals(listOf(0, 1, 2, 3), geometry.tiles.map { it.index })
        assertEquals(listOf(Color.Blue, Color.Red, Color.Green, Color.Blue), geometry.tiles.map { it.color })
        assertTrue(geometry.tiles.all { it.outline.isEmpty() && it.lines.isEmpty() }, "a node is its rectangle")
        // Laid out from the right the first column stands at the right.
        val mirrored = parts(twoByTwo).lay(IntSize(212, 100), room(rtl = true))
        assertEquals(listOf(206f, 206f, 0f, 0f), mirrored.tiles.map { it.rect.left })
        assertEquals(rects.map { it.top to it.bottom }, mirrored.tiles.map { it.rect.top to it.rect.bottom })
        // A column with room to spare stands in the middle of the box's height.
        val spare = parts(model("abx", link("a>x", 10), link("b>x", 10))).lay(IntSize(212, 104), room())
        val spared = listOf(Rect(0f, 0f, 6f, 50f), Rect(0f, 54f, 6f, 104f), Rect(206f, 2f, 212f, 102f))
        assertEquals(spared, spare.tiles.map { it.rect })
        // Three columns share the width between the first and the last: the middle one stands halfway.
        val three = parts(model("abc", link("a>b", 10), link("b>c", 10)))
        assertEquals(listOf(0f, 103f, 206f), three.lay(IntSize(212, 100), room()).tiles.map { it.rect.left })
        assertEquals(listOf(206f, 103f, 0f), three.lay(IntSize(212, 100), room(rtl = true)).tiles.map { it.rect.left })
        // A node of next to nothing is a pixel tall, and the node under it stands a pixel and a gap further down.
        val tiny = parts(model("sab", link("s>a", 0.001), link("s>b", 1000))).lay(IntSize(212, 104), room())
        assertEquals(0f to 1f, tiny.tiles[1].rect.let { it.top to it.bottom })
        assertEquals(5f, tiny.tiles[2].rect.top)
        // No flows, or no box, and there is nothing to lay out.
        assertTrue(parts(model("ab")).lay(IntSize(212, 100), room()).tiles.isEmpty())
        assertTrue(parts(twoByTwo).lay(IntSize(0, 100), room()).tiles.isEmpty())
        assertTrue(parts(twoByTwo).lay(IntSize(212, 0), room()).tiles.isEmpty())
    }

    /**
     * A flow is a band as wide as what flows, from the side of its node that faces onwards to the side of the
     * other that faces back, under the bands that leave or reach the same node higher up, in the colour of the
     * node it leaves.
     */
    @Test
    fun a_flow_is_a_band_as_wide_as_what_flows() {
        fun told(ribbon: Ribbon): List<Any> = listOf(
            ribbon.from to ribbon.to,
            ribbon.start.tenths(),
            ribbon.end.tenths(),
            (ribbon.width * 10).roundToInt(),
            ribbon.color
        )
        val bands = parts(twoByTwo).lay(IntSize(212, 100), room()).ribbons.map(::told)
        val expected = listOf(
            listOf(0 to 2, Offset(6f, 0f).tenths(), Offset(206f, 0f).tenths(), 288, Color.Blue),
            listOf(0 to 3, Offset(6f, 28.8f).tenths(), Offset(206f, 33f).tenths(), 192, Color.Blue),
            listOf(1 to 3, Offset(6f, 52f).tenths(), Offset(206f, 52.2f).tenths(), 480, Color.Red)
        )
        assertEquals(expected, bands)
        // Laid out from the right a band leaves its node at the left and reaches the other at its right.
        val mirrored = parts(twoByTwo).lay(IntSize(212, 100), room(rtl = true)).ribbons
        assertEquals(listOf(206f to 6f, 206f to 6f, 206f to 6f), mirrored.map { it.start.x to it.end.x })
        // A node's bands leave it in the order of the nodes they lead to, whatever the order of the links.
        val crossed = model("axy", link("a>y", 10), link("a>x", 10))
        val leaving = parts(crossed).lay(IntSize(212, 104), room()).ribbons.associate { it.to to it.start.y }
        assertTrue(leaving.getValue(1) < leaving.getValue(2), "the band to the upper node leaves first: $leaving")
    }

    /** A node's name is written on a plate of the tooltip's fill, which the words of the other kinds have not. */
    @Test
    fun a_node_s_name_is_written_on_a_plate() {
        assertTrue(parts(twoByTwo).lay(IntSize(212, 100), room()).plated, "a name can lie over a band of any colour")
    }

    /**
     * A node's name stands beside it, halfway up it: four after the node, and for the nodes of the last column
     * four before it. A name that has no room between two columns is cut short to it, one that would stand on the
     * name over it is left out, and a chart that writes no names has none.
     */
    @Test
    fun a_node_s_name_stands_beside_it() {
        val names = parts(twoByTwo).lay(IntSize(212, 100), room()).words
        val expected = listOf(
            PlacedWords("A", 10f, 19f),
            PlacedWords("B", 10f, 71f),
            PlacedWords("X", 196f, 9.5f),
            PlacedWords("Y", 196f, 61.5f)
        )
        assertEquals(expected, names)
        val mirrored = parts(twoByTwo).lay(IntSize(212, 100), room(rtl = true)).words
        assertEquals(listOf(196f, 196f, 10f, 10f), mirrored.map { it.x })
        assertTrue(parts(twoByTwo, names = false).lay(IntSize(212, 100), room()).words.isEmpty())

        // Two hundred between the columns, and a B across from it: a name of thirty letters has room beside it, the
        // three gaps with them, and one of thirty-one is cut to twenty-nine and three dots.
        fun long(letters: Int): SankeyModel = SankeyModel(
            listOf(SankeyNode("a", "N".repeat(letters)), SankeyNode("b", "B")),
            listOf(link("a>b", 1))
        )
        assertEquals(listOf("N".repeat(30), "B"), parts(long(30)).lay(IntSize(212, 100), room()).words.map { it.text })
        val cut = parts(long(31)).lay(IntSize(212, 100), room()).words.map { it.text }
        assertEquals(listOf("N".repeat(29) + "\u2026", "B"), cut)
        // Three nodes three high and four apart: the second name would stand on the first, and the third is clear.
        val small = model("axyz", link("a>x", 1), link("a>y", 1), link("a>z", 1))
        assertEquals(listOf("A", "X", "Z"), parts(small).lay(IntSize(212, 17), room()).words.map { it.text })
    }

    /**
     * The last two columns write into one room, from its two sides: two names that stand beside each other there
     * share it and never lie on each other, a short one whole and a long one in what it leaves. A name with none
     * across from it has all of the room.
     */
    @Test
    fun two_names_across_from_each_other_share_the_room() {
        fun facing(
            first: Int,
            second: Int,
            rtl: Boolean = false
        ): List<PlacedWords> {
            val nodes = listOf(SankeyNode("a", "N".repeat(first)), SankeyNode("b", "M".repeat(second)))
            return parts(SankeyModel(nodes, listOf(link("a>b", 1)))).lay(IntSize(212, 100), room(rtl)).words
        }
        // Three gaps of four: a hundred and eighty-eight for the two, thirty-one letters.
        assertEquals(listOf(15, 15), facing(40, 40).map { it.text.length }, "half of it each")
        assertEquals(listOf(10, 21), facing(10, 40).map { it.text.length }, "what the first leaves")
        assertEquals(listOf(21, 10), facing(40, 10).map { it.text.length }, "what the second leaves")
        listOf(false, true).forEach { rtl ->
            val (one, other) = facing(40, 40, rtl).sortedBy { it.x }
            assertTrue(one.x + one.text.length * 6 + 4 <= other.x, "$one lies on $other")
        }
        // Across from nothing: X stands at the top and the long name in the middle of both.
        val nodes = listOf(SankeyNode("a", "N".repeat(32)), SankeyNode("x", "X"), SankeyNode("y", "Y"))
        val apart = SankeyModel(nodes, listOf(link("a>x", 1), link("a>y", 1)))
        assertEquals(32, parts(apart).lay(IntSize(212, 100), room()).words.first().text.length)
    }

    /** Two nodes, and two links, built alike are one; each thing one is built from tells it from another. */
    @Test
    fun a_node_and_a_link_are_what_they_were_built_from() {
        val node = SankeyNode("a", "A")
        assertEquals(node, SankeyNode("a", "A"))
        assertEquals(node.hashCode(), SankeyNode("a", "A").hashCode())
        val nodes = listOf(SankeyNode("b", "A"), SankeyNode("a", "B"), SankeyNode("a", "A", Color.Red))
        nodes.forEach { assertNotEquals(node, it) }
        assertEquals("SankeyNode(key=a, name=A)", node.toString())
        val one = SankeyLink("a", "b", 2)
        assertEquals(one, SankeyLink("a", "b", 2.0))
        assertEquals(one.hashCode(), SankeyLink("a", "b", 2.0).hashCode())
        val links = listOf(SankeyLink("c", "b", 2), SankeyLink("a", "c", 2), SankeyLink("a", "b", 3))
        links.forEach { assertNotEquals(one, it) }
        assertEquals("SankeyLink(from=a, to=b, value=2)", one.toString())
    }

    /** A point to a tenth of a pixel: what a product of floats is told apart by. */
    private fun Offset.tenths(): Pair<Int, Int> = (x * 10).roundToInt() to (y * 10).roundToInt()
}
