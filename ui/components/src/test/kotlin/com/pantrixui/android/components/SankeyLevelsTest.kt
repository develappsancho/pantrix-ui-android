package com.pantrixui.android.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.sankey.SankeyLink
import com.pantrixui.android.components.chart.sankey.SankeyModel
import com.pantrixui.android.components.chart.sankey.SankeyNode
import com.pantrixui.android.components.chart.sankey.SankeyNodes
import com.pantrixui.android.components.chart.sankey.SankeyOrder
import com.pantrixui.android.components.chart.sankey.SankeyParts
import com.pantrixui.android.components.chart.sankey.SankeyWords
import com.pantrixui.android.components.chart.tile.Ribbon
import com.pantrixui.android.components.chart.tile.TileGeometry
import com.pantrixui.android.components.chart.tile.TileRoom
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Where a sankey's nodes stand down its columns: as level with what they are tied to as their column lets them be, and
 * clear of the flows that go past them to a column further on.
 */
@RunWith(RobolectricTestRunner::class)
class SankeyLevelsTest {
    /** The nodes of the letters [keys] with links such as `a>b` to 10. */
    private fun model(
        keys: String,
        vararg links: Pair<String, Number>,
        order: SankeyOrder = SankeyOrder.Untangled
    ): SankeyModel = SankeyModel(
        nodes = keys.map { SankeyNode(it.toString(), it.uppercase()) },
        links = links.map { (ends, value) -> SankeyLink(ends.substringBefore('>'), ends.substringAfter('>'), value) },
        order = order
    )

    private fun SankeyModel.laid(
        tall: Int = 200,
        gap: Float = 4f,
        rtl: Boolean = false
    ): TileGeometry {
        val words = SankeyWords(PantrixStrings.English, null, names = false, rtl = rtl)
        val room = TileRoom({ IntSize(it.length * 6, 10) }, gap = 2f, labelGap = 4f, pad = 3f, rtl = rtl)
        return SankeyParts(this, PLAIN_LOOK, words, SankeyNodes(6f, gap)).lay(IntSize(306, tall), room)
    }

    private fun TileGeometry.node(place: Int): Rect = tiles.first { it.index == place }.rect

    /** The flow of [model] between the nodes [from] and [to] as it is laid out here. */
    private fun TileGeometry.flow(
        from: Int,
        to: Int
    ): Ribbon = ribbons.first { it.from == from && it.to == to }

    /**
     * A flow that goes past a column goes through it level, in room of its own among the column's nodes: over them,
     * under them or between them, and never behind one. A flow to the next column goes past nothing.
     */
    @Test
    fun a_flow_goes_past_a_column_beside_its_nodes() {
        val graph = arrayOf("a>b" to 40, "a>c" to 30, "b>d" to 40, "c>d" to 10, "c>e" to 20, "a>e" to 30, "a>d" to 5)
        SankeyOrder.entries.forEach { order ->
            listOf(false, true).forEach { rtl ->
                val laid = model("abcde", *graph, order = order).laid(rtl = rtl)
                assertTrue(laid.flow(0, 1).by.isEmpty() && laid.flow(1, 3).by.isEmpty(), "to the next column")
                laid.assertPast(laid.flow(0, 4), order, rtl)
                laid.assertPast(laid.flow(0, 3), order, rtl)
            }
        }
    }

    /** [flow] goes past the column of B and C level and beside both, whichever of them is on top. */
    private fun TileGeometry.assertPast(
        flow: Ribbon,
        order: SankeyOrder,
        rtl: Boolean
    ) {
        val (enters, leaves) = flow.by.single()
        assertEquals(enters.y, leaves.y, "it lies level there")
        val beside = tiles.map { it.rect }.filter { it.left == minOf(enters.x, leaves.x) }
        assertEquals(2, beside.size, "it goes past the column of B and C")
        beside.forEach { node ->
            val clear = enters.y + flow.width <= node.top + A_PIXEL || enters.y >= node.bottom - A_PIXEL
            assertTrue(clear, "$order: behind ${node.top}..${node.bottom}: ${enters.y}, ${flow.width}")
        }
        // It goes the way the columns go: in at the side it comes from.
        assertEquals(rtl, enters.x > leaves.x)
    }

    /**
     * A node with room to move stands where what it is tied to is: here a chain beside a tall one, level all the way,
     * where a column in the middle of the box would have had it climb and fall again.
     */
    @Test
    fun a_node_stands_level_with_what_it_is_tied_to() {
        // A of ninety flows on through B to C; D of ten, under A, to E and F, which are in the next columns alone.
        val laid = model("abcdef", "a>b" to 90, "b>c" to 45, "d>e" to 10, "e>f" to 10).laid()
        val (a, b, d) = Triple(laid.node(0), laid.node(1), laid.node(3))
        assertTrue(abs(a.top - b.top) <= A_PIXEL, "A and B stand level: $a, $b")
        assertTrue(abs(d.top - laid.node(4).top) <= A_PIXEL && abs(d.top - laid.node(5).top) <= A_PIXEL, "$d and E, F")
        assertTrue(laid.tiles.all { it.rect.top >= 0f && it.rect.bottom <= 200f }, "in the box")
        // C counts for half of what B does: level with the band that comes to it, and not in the middle of the box.
        assertTrue(abs(laid.node(2).top - b.top) <= A_PIXEL, "${laid.node(2)} beside $b")
    }

    /**
     * A column keeps the order and the gaps of its nodes however they are drawn to one another: two that would stand in
     * one another share the way between them.
     */
    @Test
    fun nodes_drawn_to_one_place_stand_beside_each_other() {
        val laid = model("sabct", "s>a" to 1, "s>b" to 1, "s>c" to 1, "a>t" to 1, "b>t" to 1, "c>t" to 1).laid()
        val column = listOf(1, 2, 3).map { laid.node(it) }
        assertTrue(column.zipWithNext().all { (one, next) -> next.top - one.bottom >= 4f - A_PIXEL }, "$column")
        val (source, end) = laid.node(0) to laid.node(4)
        assertEquals(source.center.y, column[1].center.y, 1f, "the middle one is level with the source")
        assertEquals(source.center.y, end.center.y, 1f)
        assertEquals(100f, source.center.y, 1.5f, "and all of it in the middle of the box")
    }

    /**
     * Many flows past a column leave its nodes their height: the gaps between them take less than the style says where
     * they would fill the box.
     */
    @Test
    fun many_flows_past_a_column_leave_its_nodes_room() {
        val ends = ('0'..'9').toList() + ('A'..'J').toList()
        val links = ends.map { "a>$it" to 1 } + listOf("a>m" to 5, "m>n" to 5)
        val model = model("amn" + ends.joinToString(""), *links.toTypedArray(), "n>0" to 5)
        val laid = model.laid(tall = 200, gap = 12f)
        // Twenty flows go past the columns of M and N: their gaps of twelve alone would be taller than the box.
        assertTrue(laid.node(1).height > 20f, "M stands ${laid.node(1).height} tall")
        assertTrue(laid.tiles.all { it.rect.top >= 0f && it.rect.bottom <= 201f }, "in the box")
        // Without a flow past a column the gaps are the style's.
        val plain = model("abxy", "a>x" to 1, "b>y" to 1).laid(gap = 12f)
        assertEquals(12f, plain.node(1).top - plain.node(0).bottom)
    }

    /** A band that goes past a column is pointed at all the way, and its tooltip stands in the middle of its way. */
    @Test
    fun a_band_past_a_column_is_pointed_at_all_the_way() {
        val passes = listOf(Offset(100f, 40f) to Offset(110f, 40f))
        val band = Ribbon(0, 1, Offset(0f, 0f), Offset(210f, 80f), 10f, Color.Blue, index = 5, by = passes)
        assertEquals(Offset(105f, 40f), band.middle)
        val on = listOf(Offset(1f, 5f), Offset(50f, 25f), Offset(105f, 41f), Offset(105f, 49f), Offset(160f, 65f))
        assertEquals(on.map { true }, on.map(band::holds))
        val off = listOf(Offset(105f, 39f), Offset(105f, 51f), Offset(50f, 45f), Offset(211f, 85f))
        assertEquals(off.map { false }, off.map(band::holds))
        // Past two columns its middle is in the bend between them.
        val two = Ribbon(
            0,
            1,
            Offset(0f, 0f),
            Offset(320f, 90f),
            10f,
            Color.Blue,
            index = 5,
            by = listOf(Offset(100f, 30f) to Offset(110f, 30f), Offset(210f, 60f) to Offset(220f, 60f))
        )
        assertEquals(Offset(160f, 45f), two.middle)
        assertEquals(3, two.bends.size)
    }

    private companion object {
        /** What laying a node on whole pixels moves it by, and the bands with it. */
        const val A_PIXEL = 1f
    }
}
