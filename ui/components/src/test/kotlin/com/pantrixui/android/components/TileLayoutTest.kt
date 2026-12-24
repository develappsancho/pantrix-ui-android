package com.pantrixui.android.components

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.PlacedWords
import com.pantrixui.android.components.chart.common.ChartColorScale
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPaint
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.heatmap.HeatmapParts
import com.pantrixui.android.components.chart.heatmap.HeatmapWords
import com.pantrixui.android.components.chart.heatmap.heatmapModel
import com.pantrixui.android.components.chart.tile.TileGeometry
import com.pantrixui.android.components.chart.tile.TileRoom
import com.pantrixui.android.components.chart.treemap.TreemapItem
import com.pantrixui.android.components.chart.treemap.TreemapModel
import com.pantrixui.android.components.chart.treemap.TreemapParts
import com.pantrixui.android.components.chart.treemap.TreemapWords
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/**
 * Where a heatmap's cells and a treemap's tiles are laid out, what is written in them and about them, and what
 * has no room and is left out: in a writing of six pixels to a letter and ten to a line, so that every place is a
 * sum. Two rectangles are two pixels apart, what is written beside the cells stands four from them, and what is
 * written in a tile three from its sides.
 */
@RunWith(RobolectricTestRunner::class)
class TileLayoutTest {
    private val measure: (String) -> IntSize = { IntSize(it.length * 6, 10) }
    private val blue = Color.Blue
    private val red = Color.Red
    private val look = ChartLook(
        style = ChartStyle(),
        paint = ChartPaint(
            series = listOf(blue, red),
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

    private fun heatmap(
        data: List<Slot> = SLOTS,
        named: ChartAxis? = ChartAxis(),
        labels: ChartDataLabels? = null,
        scale: ChartColorScale = ChartColorScale(),
        look: ChartLook = this.look
    ): HeatmapParts = HeatmapParts(
        model = heatmapModel(data, x = { it.hour }, y = { it.day }, value = { it.count }),
        scale = scale,
        look = look,
        words = HeatmapWords(PantrixStrings.English, named, named, null, labels)
    )

    private fun treemap(
        items: List<TreemapItem>,
        labels: ChartDataLabels? = ChartDataLabels()
    ): TreemapParts =
        TreemapParts(TreemapModel(items), look, TreemapWords(PantrixStrings.English, null, labels), scale = null)

    private fun TileGeometry.rects(): List<Pair<Int, Rect>> = tiles.map { it.index to it.rect }

    private fun TileGeometry.written(): List<List<String>> = tiles.map { it.lines }

    /**
     * A heatmap's cells have what the names leave: the rows' names where lines start, as wide as the widest and a
     * gap, and a line of the columns' names and a gap under the cells. Every column is as wide as the next and
     * every row as tall, two apart, row after row; the cell that nothing fills is a blank.
     */
    @Test
    fun a_heatmap_s_cells_have_what_its_names_leave() {
        val geometry = heatmap().lay(IntSize(200, 100), room())
        // Twenty-two for "Mon" and its gap, fourteen for a line and its gap: the cells from 22 to 200 and 0 to 86.
        val cells = listOf(
            0 to Rect(22f, 0f, 80f, 42f),
            1 to Rect(82f, 0f, 140f, 42f),
            2 to Rect(142f, 0f, 200f, 42f),
            3 to Rect(22f, 44f, 80f, 86f),
            5 to Rect(142f, 44f, 200f, 86f)
        )
        assertEquals(cells, geometry.rects())
        assertEquals(listOf(Rect(82f, 44f, 140f, 86f)), geometry.blanks, "Tuesday at twelve")
        assertEquals(true, geometry.centred)
        // The columns' names with their middles under their columns, a gap under the cells; the rows' ending a
        // gap before the cells, each at its row's height.
        val names = listOf(
            PlacedWords("9", 48f, 90f),
            PlacedWords("12", 105f, 90f),
            PlacedWords("15", 165f, 90f),
            PlacedWords("Mon", 0f, 16f),
            PlacedWords("Tue", 0f, 60f)
        )
        assertEquals(names, geometry.words)
        // With no names the cells have the box: three columns of sixty-five and a third, on whole pixels.
        val bare = heatmap(named = null).lay(IntSize(200, 100), room())
        val ends = listOf(bare.tiles.first().rect, bare.tiles.last().rect)
        assertEquals(listOf(Rect(0f, 0f, 65f, 49f), Rect(135f, 51f, 200f, 100f)), ends)
        assertEquals(emptyList(), bare.words)
        // The widest of the rows' names decides their room: seven letters and a gap, whatever the others are.
        val uneven = listOf(Slot("Mo", "9", 1), Slot("Tuesday", "9", 2))
        val wide = heatmap(data = uneven).lay(IntSize(200, 100), room())
        assertEquals(listOf(46f, 30f, 0f), listOf(wide.tiles[0].rect.left, wide.words[1].x, wide.words[2].x))
        val words = HeatmapWords(PantrixStrings.English, ChartAxis(), null, null, null)
        val columnsOnly = HeatmapParts(heatmap().model, ChartColorScale(), look, words).lay(IntSize(200, 100), room())
        assertEquals(Rect(0f, 0f, 65f, 42f), columnsOnly.tiles.first().rect, "no rows' names: the cells from the side")
    }

    /** With lines that start at the right the first column is at the right, and the rows' names past it. */
    @Test
    fun a_heatmap_is_laid_out_from_the_right() {
        val geometry = heatmap().lay(IntSize(200, 100), room(rtl = true))
        val first = listOf(0 to Rect(120f, 0f, 178f, 42f), 1 to Rect(60f, 0f, 118f, 42f), 2 to Rect(0f, 0f, 58f, 42f))
        assertEquals(first, geometry.rects().take(3))
        val names = listOf(PlacedWords("9", 146f, 90f), PlacedWords("Mon", 182f, 16f))
        assertEquals(names, listOf(geometry.words[0], geometry.words[3]))
    }

    /**
     * A name that has no room is left out by a rule: the columns' where the widest and a gap are wider than a
     * column's share, the rows' where a row is lower than a line. A box that leaves the cells no room has nothing.
     */
    @Test
    fun a_heatmap_s_names_are_left_out_where_they_have_no_room() {
        // Thirty-eight for three columns: twelve and two thirds each, and "12" with its gap is sixteen.
        val narrow = heatmap().lay(IntSize(60, 100), room())
        assertEquals(listOf("9", "15", "Mon", "Tue"), narrow.words.map { it.text })
        // Forty-eight for three columns is sixteen each: just the room.
        val just = heatmap().lay(IntSize(70, 100), room())
        assertEquals(listOf("9", "12", "15"), just.words.map { it.text }.take(3))
        // Sixteen for two rows: eight each, under a line of ten; twenty, and each has its line.
        val low = heatmap().lay(IntSize(200, 30), room())
        assertEquals(listOf("9", "12", "15", "Mon"), low.words.map { it.text })
        assertEquals(5, heatmap().lay(IntSize(200, 34), room()).words.size)
        assertEquals(emptyList(), heatmap().lay(IntSize(22, 100), room()).tiles, "no room across")
        assertEquals(emptyList(), heatmap().lay(IntSize(200, 14), room()).tiles, "nor down")
        assertEquals(5, heatmap().lay(IntSize(23, 15), room()).tiles.size, "a pixel of each, and they are there")
    }

    /**
     * A value is written in its cell where the cell is as wide as the value and a gap at each side, and as tall
     * as a line; data with no values at all are a grid of blanks under their names.
     */
    @Test
    fun a_heatmap_s_values_are_written_where_they_have_room() {
        val labelled = heatmap(labels = ChartDataLabels())
        val all = listOf(listOf("0"), listOf("50"), listOf("100"), listOf("100"), listOf("20"))
        assertEquals(all, labelled.lay(IntSize(200, 100), room()).written())
        assertEquals(List(5) { emptyList<String>() }, heatmap().lay(IntSize(200, 100), room()).written(), "no labels")
        // Columns of twenty-two: "100" and its two gaps are just that, and of twenty-one it has no room.
        val bare = heatmap(named = null, labels = ChartDataLabels())
        assertEquals(all, bare.lay(IntSize(70, 100), room()).written())
        val tight = bare.lay(IntSize(67, 100), room()).written()
        assertEquals(listOf(listOf("0"), listOf("50"), emptyList()), tight.take(3))
        // Rows of ten are a line tall, and rows of nine are not.
        assertEquals(all, bare.lay(IntSize(70, 22), room()).written())
        assertEquals(List(5) { emptyList<String>() }, bare.lay(IntSize(70, 20), room()).written())
        val own = heatmap(labels = ChartDataLabels(format = { "${it.toInt()}%" })).lay(IntSize(200, 100), room())
        assertEquals(listOf("0%"), own.written().first(), "as the labels say")
        val none = heatmap(data = SLOTS.map { it.copy(count = null) }).lay(IntSize(200, 100), room())
        assertEquals(listOf(0, 6, 5), listOf(none.tiles.size, none.blanks.size, none.words.size))
    }

    /** A cell has the shade of its value: the more of the scale's colour the further along the scale it is. */
    @Test
    fun a_heatmap_s_cells_have_the_shades_of_their_values() {
        assertFalse(heatmap().lay(IntSize(200, 100), room()).plated, "the names along a heatmap's sides need no plate")
        val shades = heatmap().lay(IntSize(200, 100), room()).tiles.map { it.color }

        fun shade(share: Float): Color = blue.copy(alpha = 0.12f + 0.88f * share).compositeOver(Color.White)
        assertEquals(listOf(shade(0f), shade(0.5f), shade(1f), shade(1f), shade(0.2f)), shades)
        val own = heatmap(scale = ChartColorScale(min = 0.0, max = 200.0, color = red)).lay(IntSize(200, 100), room())
        assertEquals(red.copy(alpha = 0.12f + 0.88f * 0.5f).compositeOver(Color.White), own.tiles[2].color)
        val grounded = heatmap(look = look.copy(paint = look.paint.copy(ground = Color.Black)))
        val dark = grounded.lay(IntSize(200, 100), room()).tiles.first().color
        assertEquals(blue.copy(alpha = 0.12f).compositeOver(Color.Black), dark, "laid on the paint's ground")
    }

    /**
     * A treemap's tiles are as large as their values, the largest first, each half a gap in from its sides on
     * whole pixels; and a tile has its name, cut short where it is too wide, and under it its value where it has
     * room for them inside its pad.
     */
    @Test
    fun a_treemap_s_tiles_are_as_large_as_their_values() {
        val two = treemap(TWO_BOXES).lay(IntSize(200, 100), room())
        assertEquals(listOf(0 to Rect(1f, 1f, 149f, 99f), 1 to Rect(151f, 1f, 199f, 99f)), two.rects())
        assertEquals(listOf(listOf("Big", "75"), listOf("Small", "25")), two.written())
        assertEquals(listOf(blue, red), two.tiles.map { it.color })
        assertEquals(listOf(false, emptyList<PlacedWords>(), false), listOf(two.centred, two.words, two.plated))
        val flipped = treemap(TWO_BOXES).lay(IntSize(200, 100), room(rtl = true))
        assertEquals(listOf(0 to Rect(51f, 1f, 199f, 99f), 1 to Rect(1f, 1f, 49f, 99f)), flipped.rects())

        // A tile of forty-eight has forty-two for its writing: "Small" is thirty, and seven letters just fit.
        fun small(name: String): List<String> =
            treemap(listOf(TWO_BOXES[0], TreemapItem("small", name, 25))).lay(IntSize(200, 100), room()).written()[1]
        assertEquals(listOf("Sevenly", "25"), small("Sevenly"))
        assertEquals(listOf("Eightf\u2026", "25"), small("Eightful"), "a name too wide: six letters and three dots")
        // A tile of fifty has forty-four: eight letters are forty-eight, and still have no room inside its pad.
        val fifty = treemap(listOf(TWO_BOXES[0], TreemapItem("small", "Eightful", 25))).lay(IntSize(208, 100), room())
        assertEquals(listOf(50f, listOf("Eightf\u2026", "25")), listOf(fifty.tiles[1].rect.width, fifty.tiles[1].lines))
        // Down: a tile of twenty-six has twenty for two lines, and one of twenty-five has room for the name alone.
        assertEquals(listOf("Big", "75"), treemap(TWO_BOXES).lay(IntSize(200, 28), room()).written()[0])
        assertEquals(listOf("Big"), treemap(TWO_BOXES).lay(IntSize(200, 27), room()).written()[0])
        assertEquals(listOf("Big"), treemap(TWO_BOXES).lay(IntSize(200, 18), room()).written()[0])
        assertEquals(emptyList(), treemap(TWO_BOXES).lay(IntSize(200, 17), room()).written()[0])
        val bare = treemap(TWO_BOXES, labels = null).lay(IntSize(200, 100), room())
        assertEquals(listOf(emptyList(), emptyList<String>()), bare.written())
        val own = treemap(TWO_BOXES, ChartDataLabels(format = { "${it.toInt()} kg" })).lay(IntSize(200, 100), room())
        assertEquals(listOf("Big", "75 kg"), own.written()[0])
    }

    /**
     * A group's tiles lie in its block under its name, which takes a line and a gap of it and is written where
     * the block's lines start; the tiles have the group's colour, or their own.
     */
    @Test
    fun a_treemap_s_group_has_its_name_over_its_tiles() {
        val geometry = treemap(GROUPED_BOXES).lay(IntSize(200, 100), room())
        // The group has the first hundred and twenty of the width: its name's line and a gap, then its two tiles.
        val apple = Rect(1f, 13f, 79f, 99f)
        val pear = Rect(81f, 13f, 119f, 99f)
        val nuts = Rect(121f, 1f, 199f, 99f)
        assertEquals(listOf(0 to apple, 1 to pear, 2 to nuts), geometry.rects())
        assertEquals(listOf(PlacedWords("Fruit", 1f, 0f)), geometry.words)
        assertEquals(listOf(red, red, blue), geometry.tiles.map { it.color }, "a block by its place among those given")
        assertEquals(listOf(listOf("Apple", "40"), listOf("Pear", "20"), listOf("Nuts", "40")), geometry.written())
        val flipped = treemap(GROUPED_BOXES).lay(IntSize(200, 100), room(rtl = true))
        val mirrored = listOf(Rect(121f, 13f, 199f, 99f), Rect(81f, 13f, 119f, 99f), Rect(1f, 1f, 79f, 99f))
        assertEquals(mirrored, flipped.tiles.map { it.rect })
        assertEquals(listOf(PlacedWords("Fruit", 169f, 0f)), flipped.words)
        val own = listOf(TreemapItem("pear", "Pear", 20), TreemapItem("apple", "Apple", 40, Color.Green))
        val coloured = listOf(GROUPED_BOXES[0], TreemapItem("fruit", "Fruit", color = Color.Cyan, children = own))
        val colours = treemap(coloured).lay(IntSize(200, 100), room()).tiles.map { it.color }
        assertEquals(listOf(Color.Green, Color.Cyan, blue), colours)
    }

    /**
     * A group's name is written where its block is three lines tall at the least, cut short to the block's width
     * less a gap; a block with no room for it has its tiles from its top.
     */
    @Test
    fun a_group_s_name_is_left_out_where_its_block_has_no_room() {
        fun laid(
            name: String,
            tall: Int
        ): TileGeometry {
            val group = TreemapItem("fruit", name, children = GROUPED_BOXES[1].children)
            return treemap(listOf(GROUPED_BOXES[0], group)).lay(IntSize(200, tall), room())
        }
        val tall = laid("Fruit", 30)
        assertEquals(listOf<Any>(listOf("Fruit"), 13f), listOf(tall.words.map { it.text }, tall.tiles[0].rect.top))
        val low = laid("Fruit", 29)
        assertEquals(listOf<Any>(emptyList<String>(), 1f), listOf(low.words.map { it.text }, low.tiles[0].rect.top))
        // A hundred and twenty across: nineteen letters and a gap are a hundred and sixteen, twenty are too many and
        // are eighteen and three dots.
        assertEquals(listOf("A".repeat(19)), laid("A".repeat(19), 100).words.map { it.text })
        assertEquals(listOf("A".repeat(18) + "\u2026"), laid("A".repeat(20), 100).words.map { it.text })
    }

    /** A tile that has no room between its gaps has no size, and is where it would have been. */
    @Test
    fun a_tile_thinner_than_its_gap_has_no_size() {
        val items = listOf(TreemapItem("all", "All", 999), TreemapItem("least", "Least", 1))
        val geometry = treemap(items).lay(IntSize(200, 100), room())
        assertEquals(Rect(1f, 1f, 199f, 99f), geometry.tiles[0].rect)
        val least = geometry.tiles[1].rect
        assertEquals(listOf(0f, 0f), listOf(least.width, least.height))
        assertEquals(emptyList(), geometry.tiles[1].lines)
    }
}
