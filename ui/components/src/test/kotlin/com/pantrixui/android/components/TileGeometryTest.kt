package com.pantrixui.android.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.heatmap.bands
import com.pantrixui.android.components.chart.heatmap.heatmapModel
import com.pantrixui.android.components.chart.heatmap.shareAlong
import com.pantrixui.android.components.chart.tile.Tile
import com.pantrixui.android.components.chart.tile.TileGeometry
import com.pantrixui.android.components.chart.tile.tileTooltipAt
import com.pantrixui.android.components.chart.tile.tooltipBy
import com.pantrixui.android.components.chart.treemap.TreemapItem
import com.pantrixui.android.components.chart.treemap.TreemapModel
import com.pantrixui.android.components.chart.treemap.amountOf
import com.pantrixui.android.components.chart.treemap.squarify
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * What a chart of rectangles is laid out and pointed at by: the rectangle under a pointer, the one an arrow goes
 * to, where a rectangle's tooltip stands, the bands of a heatmap's columns, the cutting of a treemap's box, and
 * how the two charts read what they are given.
 */
@RunWith(RobolectricTestRunner::class)
class TileGeometryTest {
    private fun tile(
        index: Int,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float
    ): Tile = Tile(index, Rect(left, top, right, bottom), Color.Black)

    /**
     * Three rectangles of a grid of two by two, ten apart, whose fourth is blank; they are counted 7, 8 and 9, as
     * a chart counts its values and not as they lie.
     */
    private val grid = TileGeometry(
        tiles = listOf(tile(7, 0f, 0f, 100f, 50f), tile(8, 110f, 0f, 210f, 50f), tile(9, 110f, 60f, 210f, 110f)),
        blanks = listOf(Rect(0f, 60f, 100f, 110f))
    )

    /** A pointer is on the rectangle it is inside, its left and its top edges with it, and on none between two. */
    @Test
    fun a_pointer_is_on_the_rectangle_it_is_inside() {
        assertEquals(7, grid.tileAt(Offset(50f, 25f)))
        assertEquals(9, grid.tileAt(Offset(150f, 100f)))
        assertEquals(-1, grid.tileAt(Offset(105f, 25f)), "between two")
        assertEquals(-1, grid.tileAt(Offset(50f, 100f)), "on a blank one")
        assertEquals(listOf(8, -1), listOf(110f, 210f).map { grid.tileAt(Offset(it, 0f)) }, "its left, not its right")
        assertEquals(listOf(8, -1), listOf(0f, 50f).map { grid.tileAt(Offset(150f, it)) }, "its top, not its foot")
        assertEquals(listOf(8, null), listOf(8, 3).map { grid.of(it)?.index })
    }

    /**
     * An arrow goes to the nearest rectangle the way it points of those that lie beside the one it comes from; it
     * stays where there is none, and from no rectangle it goes to the first, or backwards to the last.
     */
    @Test
    fun an_arrow_goes_to_the_nearest_rectangle_that_way() {
        assertEquals(8, grid.next(7, across = 1, down = 0))
        assertEquals(7, grid.next(8, across = -1, down = 0))
        assertEquals(9, grid.next(8, across = 0, down = 1))
        assertEquals(8, grid.next(9, across = 0, down = -1))
        assertEquals(7, grid.next(7, across = 0, down = 1), "under it is a blank: it stays")
        assertEquals(9, grid.next(9, across = -1, down = 0), "and beside this one")
        assertEquals(8, grid.next(8, across = 1, down = 0), "at the chart's side")
        val ways = listOf(1 to 0, 0 to 1, -1 to 0, 0 to -1)
        assertEquals(listOf(7, 7, 9, 9), ways.map { (across, down) -> grid.next(-1, across, down) }, "from none")
        assertEquals(-1, TileGeometry(emptyList()).next(-1, across = 1, down = 0), "a chart with none")
        // Of two that are as near, the one that lies beside more of where the arrow comes from; and a nearer one
        // before a further one, however much of it lies beside.
        val uneven = TileGeometry(
            listOf(
                tile(0, 0f, 0f, 100f, 100f),
                tile(1, 100f, 0f, 200f, 30f),
                tile(2, 100f, 30f, 200f, 100f),
                tile(3, 200f, 0f, 300f, 100f)
            )
        )
        assertEquals(2, uneven.next(0, across = 1, down = 0))
        assertEquals(0, uneven.next(1, across = -1, down = 0))
        assertEquals(3, uneven.next(2, across = 1, down = 0))
        assertEquals(2, uneven.next(1, across = 0, down = 1), "what lies beside is told from what lies under")
        // Three in a row: from the last, the one before it is nearer than the first.
        val row = TileGeometry(List(3) { tile(it, it * 110f, 0f, it * 110f + 100f, 50f) })
        assertEquals(listOf(1, 0), listOf(row.next(2, across = -1, down = 0), row.next(1, across = -1, down = 0)))
        assertEquals(listOf(1, 2), listOf(row.next(0, across = 1, down = 0), row.next(1, across = 1, down = 0)))

        // One beside another: how much of the first the second lies beside, and how far the second lies on the first.
        fun fromTheFirst(
            top: Float,
            left: Float = 110f
        ): Int = TileGeometry(listOf(tile(0, 0f, 0f, 100f, 50f), tile(1, left, top, left + 100f, top + 50f)))
            .next(0, across = 1, down = 0)
        assertEquals(listOf(1, 0), listOf(49f, 50f).map { fromTheFirst(top = it) }, "a pixel of it, and none")
        val onIt = listOf(99.5f, 99.4f).map { fromTheFirst(top = 0f, left = it) }
        assertEquals(listOf(1, 0), onIt, "half a pixel on it, and more")
    }

    /**
     * A rectangle's tooltip stands over it, a gap above with its middle over the rectangle's; under it where the
     * box has no room above; and on the rectangle itself, a gap over its foot, where it has room at neither: what is
     * written at the rectangle's top stays in sight. It stays inside the box.
     */
    @Test
    fun a_tooltip_stands_over_its_rectangle_or_under_it() {
        val card = IntSize(80, 40)
        val box = IntSize(400, 300)

        fun at(by: Rect): IntOffset = tileTooltipAt(card, by, gap = 8, canvas = box)
        assertEquals(IntOffset(110, 52), at(Rect(100f, 100f, 200f, 150f)), "over it")
        assertEquals(IntOffset(110, 0), at(Rect(100f, 48f, 200f, 150f)), "with just the room")
        assertEquals(IntOffset(110, 158), at(Rect(100f, 47f, 200f, 150f)), "under it where there is none")
        assertEquals(IntOffset(110, 260), at(Rect(100f, 40f, 200f, 252f)), "with just the room under it")
        assertEquals(IntOffset(110, 205), at(Rect(100f, 40f, 200f, 253f)), "on the rectangle, a gap over its foot")
        // A rectangle shorter than the card has it a gap under its top: no higher up it than that.
        val low = tileTooltipAt(card, Rect(100f, 40f, 200f, 90f), gap = 8, canvas = IntSize(400, 92))
        assertEquals(IntOffset(110, 48), low, "a gap under the top of a rectangle shorter than the card")
        assertEquals(IntOffset(0, 52), at(Rect(0f, 100f, 40f, 150f)), "kept inside at the left")
        assertEquals(IntOffset(320, 52), at(Rect(380f, 100f, 400f, 150f)), "and at the right")
        assertEquals(IntOffset.Zero, tileTooltipAt(IntSize(500, 400), Rect(100f, 100f, 200f, 150f), 8, box))
    }

    /**
     * A rectangle narrower than the card that leaves it no room over it or under it has the card beside it, a gap
     * away and halfway up: at the side lines go on to, or at the other where that side has no room. A rectangle
     * with room over it or under it, one as wide as the card, and a box with room at neither side have the card as
     * any rectangle has.
     */
    @Test
    fun a_narrow_rectangle_with_no_room_over_or_under_has_the_card_beside_it() {
        val card = IntSize(80, 60)
        val box = IntSize(400, 100)

        fun by(
            rect: Rect,
            rtl: Boolean = false,
            canvas: IntSize = box
        ): IntOffset = tooltipBy(card, Tile(0, rect, Color.Blue), gap = 10, canvas = canvas, rtl = rtl)
        // Twenty wide, from ten down to ninety of a hundred: the card stands after it, as lines run.
        val tall = Rect(100f, 10f, 120f, 90f)
        assertEquals(IntOffset(130, 20), by(tall))
        assertEquals(IntOffset(10, 20), by(tall, rtl = true))
        // To the very edge of the box, and past it the card stands at the other side.
        assertEquals(IntOffset(320, 20), by(Rect(300f, 10f, 310f, 90f)), "with just the room after it")
        assertEquals(IntOffset(211, 20), by(Rect(301f, 10f, 311f, 90f)), "before it where there is none")
        assertEquals(IntOffset(0, 20), by(Rect(90f, 10f, 100f, 90f), rtl = true), "with just the room before it")
        assertEquals(IntOffset(109, 20), by(Rect(89f, 10f, 99f, 90f), rtl = true), "after it where there is none")
        // Halfway up a rectangle at the box's top or foot would be out of the box: the card is moved in.
        assertEquals(IntOffset(130, 0), by(Rect(100f, 0f, 120f, 50f)))
        assertEquals(IntOffset(130, 40), by(Rect(100f, 50f, 120f, 100f)))
        // With just the room over it, or under it, the card stands there, as by any rectangle.
        assertEquals(IntOffset(70, 0), by(Rect(100f, 70f, 120f, 100f)), "over it")
        assertEquals(IntOffset(130, 40), by(Rect(100f, 69f, 120f, 100f)), "a pixel short of the room over it")
        assertEquals(IntOffset(70, 40), by(Rect(100f, 0f, 120f, 30f)), "under it")
        assertEquals(IntOffset(130, 0), by(Rect(100f, 0f, 120f, 31f)), "a pixel short of the room under it")
        // A rectangle as wide as the card has it on itself, a gap under its top; a pixel narrower, beside it.
        assertEquals(IntOffset(100, 20), by(Rect(100f, 10f, 180f, 90f)))
        assertEquals(IntOffset(189, 20), by(Rect(100f, 10f, 179f, 90f)))
        // A box with room at neither side: on the rectangle, as before.
        assertEquals(IntOffset(35, 20), by(Rect(65f, 10f, 85f, 90f), canvas = IntSize(150, 100)))
    }

    /**
     * The bands of a stretch are each as long as the next, a gap apart, on whole pixels, the first at the
     * stretch's start or, reversed, at its end; and the gap is no more than a quarter of a band's share.
     */
    @Test
    fun the_bands_of_a_stretch_are_even_and_a_gap_apart() {
        assertEquals(listOf(0f to 96f, 104f to 200f), bands(0f, 200f, 2, gap = 8f, reversed = false))
        assertEquals(listOf(104f to 200f, 0f to 96f), bands(0f, 200f, 2, gap = 8f, reversed = true))
        assertEquals(listOf(50f to 80f, 85f to 115f, 120f to 150f), bands(50f, 100f, 3, gap = 5f, reversed = false))
        // Three bands of a stretch of a hundred, two apart: each thirty-two long, on whole pixels.
        assertEquals(listOf(0f to 32f, 34f to 66f, 68f to 100f), bands(0f, 100f, 3, gap = 2f, reversed = false))
        // Ten bands in forty pixels have four each: the gap is one, not the eight asked for.
        val many = bands(0f, 40f, 10, gap = 8f, reversed = false)
        assertEquals(listOf(0f to 3f, 4f to 7f), many.take(2))
        assertEquals(40f, many.last().second)
        assertEquals(emptyList(), bands(0f, 100f, 0, gap = 8f, reversed = false))
    }

    /**
     * A box is cut into a rectangle for each value, as much of its area as the value is of them all, and as near
     * a square as the cutting lets it be: a strip along the shorter side for as long as one more makes it squarer.
     */
    @Test
    fun a_box_is_cut_into_rectangles_as_large_as_their_values() {
        val box = Rect(0f, 0f, 800f, 560f)
        // Three quarters and a quarter of a box wider than it is tall: a column, and what is left beside it.
        assertEquals(listOf(Rect(0f, 0f, 600f, 560f), Rect(600f, 0f, 800f, 560f)), squarify(listOf(75.0, 25.0), box))
        // Four of a kind in a square are four squares: two in the first strip, two in the next.
        val four = squarify(List(4) { 1.0 }, Rect(0f, 0f, 100f, 100f))
        val squares = listOf(0f to 0f, 0f to 50f, 50f to 0f, 50f to 50f).map { (x, y) -> Rect(x, y, x + 50f, y + 50f) }
        assertEquals(squares, four)
        // The classic case: six by four, and 6, 6, 4, 3, 2, 2, 1.
        val classic = squarify(listOf(6.0, 6.0, 4.0, 3.0, 2.0, 2.0, 1.0), Rect(0f, 0f, 6f, 4f))
        assertEquals(listOf(Rect(0f, 0f, 3f, 2f), Rect(0f, 2f, 3f, 4f)), classic.take(2))
        assertNear(Rect(3f, 0f, 4.714f, 2.333f), classic[2])
        assertNear(Rect(4.714f, 0f, 6f, 2.333f), classic[3])
        classic.zip(listOf(6f, 6f, 4f, 3f, 2f, 2f, 1f)).forEach { (rect, area) ->
            assertTrue(abs(rect.width * rect.height - area) < 0.001f, "$rect is as large as $area")
        }
        // A box taller than it is wide is cut along its width first; a box moved is cut where it stands.
        val tall = squarify(listOf(3.0, 1.0), Rect(10f, 20f, 110f, 220f))
        assertEquals(listOf(Rect(10f, 20f, 110f, 170f), Rect(10f, 170f, 110f, 220f)), tall)
        // What counts for nothing, and a box of no size, give rectangles of no size at the box's corner.
        assertEquals(listOf(Rect(5f, 5f, 5f, 5f)), squarify(listOf(0.0), Rect(5f, 5f, 50f, 50f)))
        val none = Rect(5f, 5f, 5f, 5f)
        assertEquals(listOf(none, none), squarify(listOf(2.0, 1.0), Rect(5f, 5f, 5f, 50f)))
        assertEquals(emptyList(), squarify(emptyList(), box))
        // Values under one count as any do, and a box half a pixel wide is still a box.
        val small = squarify(listOf(0.3, 0.1), Rect(0f, 0f, 40f, 10f))
        assertNear(Rect(0f, 0f, 30f, 10f), small[0])
        assertNear(Rect(30f, 0f, 40f, 10f), small[1])
        assertEquals(listOf(Rect(0f, 0f, 0.5f, 10f)), squarify(listOf(1.0), Rect(0f, 0f, 0.5f, 10f)))
        assertEquals(listOf(Rect(0f, 0f, 10f, 0.5f)), squarify(listOf(1.0), Rect(0f, 0f, 10f, 0.5f)))
        assertEquals(listOf(none, none), squarify(listOf(2.0, 1.0), Rect(5f, 5f, 50f, 5f)), "a box of no height")
    }

    /**
     * A treemap's items are counted once: a group counts for its items together, the blocks and in each its tiles
     * lie the largest first, and what counts for nothing has no tile.
     */
    @Test
    fun a_treemap_s_items_are_counted_into_blocks_and_tiles() {
        val items = listOf(
            TreemapItem("small", "Small", 5),
            TreemapItem(
                key = "group",
                name = "Group",
                value = 1000,
                children = listOf(
                    TreemapItem("b", "B", 10),
                    TreemapItem("a", "A", 30, children = listOf(TreemapItem("a1", "1", 12), TreemapItem("a2", "2", 8))),
                    TreemapItem("none", "None", null),
                    TreemapItem("under", "Under", -4)
                )
            ),
            TreemapItem("nothing", "Nothing", Double.NaN),
            TreemapItem("empty", "Empty", children = emptyList())
        )
        val model = TreemapModel(items)
        assertEquals(listOf("Group" to 30.0, "Small" to 5.0), model.groups.map { it.name to it.total })
        assertEquals(listOf(1, 0), model.groups.map { it.place }, "each keeps its place among the items given")
        assertEquals(listOf(true, false), model.groups.map { it.headed })
        // A child with children of its own is one tile, which counts for all of them: twenty, and not its thirty.
        assertEquals(listOf("a" to 20.0, "b" to 10.0, "small" to 5.0), model.leaves.map { it.key to it.value })
        assertEquals(listOf(listOf(0, 1), listOf(2)), model.groups.map { it.leaves })
        assertEquals(listOf(0, 0, 1), model.leaves.map { it.group })
        assertEquals(35.0, model.total)
        assertEquals(listOf(1, -1, -1), listOf<Any?>("b", "group", null).map(model::indexOf))
        assertEquals(listOf(5.0, 30.0, 0.0, 0.0), items.map(::amountOf))
        assertEquals(0.0, amountOf(TreemapItem("endless", "Endless", Double.POSITIVE_INFINITY)))
        val other = TreemapItem("g", "G", children = listOf(TreemapItem("x", "Other", 2)))
        val twice = listOf(TreemapItem("x", "One", 1), other, TreemapItem("y", "By itself", 3))
        val refused = assertFailsWith<IllegalArgumentException> { TreemapModel(twice) }
        assertEquals("Each tile of a treemap has a key of its own: [x]", refused.message)
        assertEquals(emptyList(), TreemapModel(emptyList()).leaves)
    }

    private class Cell(
        val column: String,
        val row: Int,
        val value: Number?
    )

    /**
     * A heatmap's data are read once: its columns and rows in the order they are first named, the datum that
     * fills each cell, and the least and the most of what fills one.
     */
    @Test
    fun a_heatmap_s_data_are_read_into_columns_rows_and_cells() {
        val data = listOf(
            Cell("b", 2, 10),
            Cell("a", 2, 40),
            Cell("b", 1, null),
            Cell("a", 1, Double.NaN),
            Cell("c", 1, -5.5),
            Cell("b", 2, 30)
        )
        val model = heatmapModel(data, x = { it.column }, y = { it.row }, value = { it.value })
        assertEquals(listOf<Any>("b", "a", "c"), model.columns)
        assertEquals(listOf<Any>(2, 1), model.rows)
        assertEquals(listOf(10.0, 40.0, null, null, -5.5, 30.0), model.values.map { it.takeUnless(Double::isNaN) })
        // Row after row: of the two that name the first cell the later is the cell's, and three cells are blank.
        assertEquals(listOf(5, 1, 4), model.filled)
        assertEquals(listOf(5, 1, -1, -1, -1, 4), listOf(0, 1).flatMap { row -> (0..2).map { model.owner(it, row) } })
        assertEquals(listOf(-5.5, 40.0), listOf(model.least, model.most))
        assertEquals(listOf(0 to 0, 1 to 0, 2 to 1), listOf(5, 1, 4).map(model::cellOf))
        assertEquals(listOf(null, null, null, null), listOf(0, 2, 6, -1).map(model::cellOf), "what fills no cell")
        val none = heatmapModel(emptyList<Cell>(), x = { it.column }, y = { it.row }, value = { it.value })
        assertEquals(listOf(emptyList(), emptyList()), listOf(none.columns, none.filled))
        assertNull(none.least)
    }

    /**
     * A value is as far along its scale as it lies between the scale's two ends, and no further than either; on a
     * scale of steps it has the place of its range among the ranges.
     */
    @Test
    fun a_value_is_as_far_along_its_scale_as_it_lies_between_its_ends() {
        assertEquals(listOf(0f, 0.25f, 1f), listOf(10.0, 20.0, 50.0).map { shareAlong(it, 10.0, 50.0, steps = 0) })
        assertEquals(listOf(0f, 1f), listOf(-5.0, 99.0).map { shareAlong(it, 10.0, 50.0, steps = 0) }, "no further")
        // Five steps of twenty: the first range at nought, the last at one, and a hundred in the last.
        val fives = listOf(0.0, 19.9, 20.0, 59.0, 80.0, 100.0).map { shareAlong(it, 0.0, 100.0, steps = 5) }
        assertEquals(listOf(0f, 0f, 0.25f, 0.5f, 1f, 1f), fives)
        assertEquals(listOf(0f, 1f), listOf(49.0, 50.0).map { shareAlong(it, 0.0, 100.0, steps = 2) })
        assertEquals(listOf(1f, 1f), listOf(0.0, 100.0).map { shareAlong(it, 0.0, 100.0, steps = 1) }, "one shade")
        assertEquals(listOf(1f, 1f), listOf(5.0, 7.0).map { shareAlong(it, 7.0, 7.0, steps = 0) }, "one value")
        assertEquals(1f, shareAlong(3.0, 9.0, 2.0, steps = 3), "ends the wrong way round")
    }

    private fun assertNear(
        expected: Rect,
        actual: Rect
    ) {
        val sides = listOf(expected.left, expected.top, expected.right, expected.bottom)
            .zip(listOf(actual.left, actual.top, actual.right, actual.bottom))
        assertTrue(sides.all { abs(it.first - it.second) < 0.001f }, "$actual is $expected")
    }
}
