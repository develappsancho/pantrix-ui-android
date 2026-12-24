package com.pantrixui.android.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.PlacedWords
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPaint
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.funnel.FunnelModel
import com.pantrixui.android.components.chart.funnel.FunnelParts
import com.pantrixui.android.components.chart.funnel.FunnelStage
import com.pantrixui.android.components.chart.funnel.FunnelWords
import com.pantrixui.android.components.chart.funnel.colorOf
import com.pantrixui.android.components.chart.tile.Tile
import com.pantrixui.android.components.chart.tile.TileRoom
import com.pantrixui.android.components.chart.tile.tileTooltipAt
import com.pantrixui.android.components.chart.tile.tooltipBy
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * How a funnel's stages are counted, what each is to a tooltip and a screen reader, and where they are laid out:
 * in a writing of six pixels to a letter and ten to a line, so that every place is a sum. Two stages are two
 * pixels apart, what is written beside a stage stands four from it, and what is written in one three from its
 * sides.
 */
@RunWith(RobolectricTestRunner::class)
class FunnelLayoutTest {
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

    /** A funnel of stages called S0, S1 and so on, with the keys s0, s1, that count for [values]. */
    private fun funnel(
        vararg values: Number,
        labels: ChartDataLabels? = ChartDataLabels(),
        format: ((Double) -> String)? = null
    ): FunnelParts = FunnelParts(
        model = FunnelModel(values.mapIndexed { place, value -> FunnelStage("s$place", "S$place", value) }),
        look = look,
        words = FunnelWords(PantrixStrings.English, format, labels)
    )

    /**
     * A stage counts for its value, and for nothing where that is no number, has no end or is under nought. The
     * largest is what the widest stage is as wide as, and the first what the others are shares of.
     */
    @Test
    fun a_stage_counts_for_its_value_or_for_nothing() {
        val model = funnel(40, 100, -5, Double.NaN, Double.POSITIVE_INFINITY, 0, 2.5).model
        assertEquals(listOf(40.0, 100.0, 0.0, 0.0, 0.0, 0.0, 2.5), model.amounts)
        assertEquals(100.0, model.most)
        assertEquals(40.0, model.first)
        assertEquals(listOf(1.0, 2.5, 0.0), (0..2).map { model.shareOf(it) })
        assertNull(model.shareOf(7))
        // Of nothing there is no share, and a funnel of no stages counts for nothing.
        assertNull(funnel(0, 5).model.shareOf(1))
        assertEquals(0.0 to 0.0, funnel().model.let { it.most to it.first })
        assertEquals(listOf(1, 0, -1, -1), listOf<Any?>("s1", "s0", "s9", 1).map(model::indexOf))
    }

    /** Two stages with one key cannot be told apart, and are refused. */
    @Test
    fun two_stages_with_one_key_are_refused() {
        val twice = listOf(FunnelStage("a", "A", 2), FunnelStage("b", "B", 1), FunnelStage("a", "C", 1))
        val refused = assertFailsWith<IllegalArgumentException> { FunnelModel(twice) }
        assertTrue("[a]" in refused.message.orEmpty(), refused.message)
    }

    /** Two stages built alike are one stage, and each thing a stage is built from tells it from another. */
    @Test
    fun a_stage_is_what_it_was_built_from() {
        val one = FunnelStage("a", "A", 2)
        assertEquals(one, FunnelStage("a", "A", 2.0))
        assertEquals(one.hashCode(), FunnelStage("a", "A", 2.0).hashCode())
        val others = listOf(
            FunnelStage("b", "A", 2),
            FunnelStage("a", "B", 2),
            FunnelStage("a", "A", 3),
            FunnelStage("a", "A", 2, Color.Red)
        )
        others.forEach { assertNotEquals(one, it) }
        assertEquals("FunnelStage(key=a, name=A, value=2)", one.toString())
    }

    /**
     * A stage is handed over with its value as the funnel writes it and its share of the first stage after it, in
     * the colour of its place or its own; a screen reader is told its name and the same.
     */
    @Test
    fun a_stage_is_handed_over_with_its_share_of_the_first() {
        val parts = funnel(3000, 1240, 0)
        val expected = listOf(
            ChartPoint("s0", "S0", "s0", "S0", 3000.0, "3,000 (100%)", Color.Blue),
            ChartPoint("s1", "S1", "s1", "S1", 1240.0, "1,240 (41.3%)", Color.Red),
            ChartPoint("s2", "S2", "s2", "S2", 0.0, "0 (0%)", Color.Green)
        )
        assertEquals(expected, (0..2).map { parts.pointAt(it) })
        assertNull(parts.pointAt(3))
        assertEquals("S1: 1,240 (41.3%)", parts.said(1))
        assertNull(parts.said(3))
        assertNull(parts.headingOf(1))
        assertEquals(listOf(0, 1, 2), parts.indexes)
        assertEquals("s1" to ChartSelection("s1"), parts.reported(1) to parts.selectionOf(1))
        assertEquals(listOf(1, -1, -1), listOf(ChartSelection("s1"), ChartSelection("x"), null).map(parts::indexOf))
        // As the tooltip says, where it says; and with no share where the first stage counts for nothing.
        assertEquals("1240u (41.3%)", funnel(3000, 1240, format = { "${it.toInt()}u" }).pointAt(1)?.text)
        assertEquals("5", funnel(0, 5).pointAt(1)?.text)
        val own = FunnelModel(listOf(FunnelStage("a", "A", 1), FunnelStage("b", "B", 1, Color.Magenta)))
        val coloured = FunnelParts(own, look, FunnelWords(PantrixStrings.English, null, null))
        assertEquals(listOf(Color.Blue, Color.Magenta), listOf(coloured.colorOf(0), coloured.colorOf(1)))
    }

    /**
     * The stages lie one under another, each as tall as the others and two apart, each a row as wide as the box.
     * A stage is as wide at its top as it counts for, the largest as wide as the box, and narrows to the width of
     * the stage after it; the last keeps its width. All of them stand in the middle.
     */
    @Test
    fun the_stages_narrow_from_one_to_the_next() {
        val geometry = funnel(100, 50, 25, 10, labels = null).lay(IntSize(200, 98), room())
        val rows = listOf(0f to 23f, 25f to 48f, 50f to 73f, 75f to 98f)
            .map { (top, foot) -> Rect(0f, top, 200f, foot) }
        assertEquals(rows, geometry.tiles.map { it.rect })
        assertEquals(listOf(0, 1, 2, 3), geometry.tiles.map { it.index })
        val first = listOf(Offset(0f, 0f), Offset(200f, 0f), Offset(150f, 23f), Offset(50f, 23f))
        assertEquals(first, geometry.tiles[0].outline)
        val second = listOf(Offset(50f, 25f), Offset(150f, 25f), Offset(125f, 48f), Offset(75f, 48f))
        assertEquals(second, geometry.tiles[1].outline)
        val last = listOf(Offset(90f, 75f), Offset(110f, 75f), Offset(110f, 98f), Offset(90f, 98f))
        assertEquals(last, geometry.tiles[3].outline)
        assertEquals(listOf(Color.Blue, Color.Red, Color.Green, Color.Blue), geometry.tiles.map { it.color })
        assertTrue(geometry.words.isEmpty() && geometry.tiles.all { it.lines.isEmpty() }, "nothing is written")
    }

    /**
     * A stage that is larger than the one before it widens the funnel instead of narrowing it, and a funnel in
     * which nothing counts has stages of no width, each still in its row.
     */
    @Test
    fun a_stage_larger_than_the_one_before_it_widens() {
        val widening = funnel(50, 100, labels = null).lay(IntSize(200, 48), room())
        val first = listOf(Offset(50f, 0f), Offset(150f, 0f), Offset(200f, 23f), Offset(0f, 23f))
        assertEquals(first, widening.tiles[0].outline)
        val none = funnel(0, 0, labels = null).lay(IntSize(200, 48), room())
        assertEquals(listOf(Rect(0f, 0f, 200f, 23f), Rect(0f, 25f, 200f, 48f)), none.tiles.map { it.rect })
        assertTrue(none.tiles.all { tile -> tile.outline.all { it.x == 100f } }, "of no width, in the middle")
        assertTrue(funnel().lay(IntSize(200, 48), room()).tiles.isEmpty())
    }

    /**
     * A stage's name and its value are written in it one over the other where it has room for two lines across
     * its narrowest, and on one line where it has room for one alone.
     */
    @Test
    fun a_stage_has_its_name_and_its_value_written_in_it() {
        // Two lines are twenty high in a row of twenty-three, and the longer of them sixty wide and six of pads.
        val two = funnel(100, 50).lay(IntSize(200, 48), room())
        assertEquals(listOf("S0", "100 (100%)"), two.tiles[0].lines)
        // A row of fifteen has room for one line: the two with two spaces between them.
        val one = funnel(100).lay(IntSize(200, 15), room())
        assertEquals(listOf("S0  100 (100%)"), one.tiles[0].lines)
        assertTrue(two.words.isEmpty() && one.words.isEmpty())
        // The value is written as the labels say.
        val told = funnel(100, labels = ChartDataLabels(format = { "${it.toInt()}v" })).lay(IntSize(200, 48), room())
        assertEquals(listOf("S0", "100v (100%)"), told.tiles[0].lines)
    }

    /**
     * A stage too narrow for its words has them beside it, on one line: four past where the stage is widest across
     * the line, halfway up its row, at the side lines go on to.
     */
    @Test
    fun a_stage_too_narrow_for_its_words_has_them_beside_it() {
        // The second stage is twenty wide, top and foot: its words start ten and four past the middle.
        val geometry = funnel(100, 10).lay(IntSize(200, 46), room())
        assertEquals(emptyList(), geometry.tiles[1].lines)
        assertEquals(listOf(PlacedWords("S1  10 (10%)", 114f, 30f)), geometry.words)
        val mirrored = funnel(100, 10).lay(IntSize(200, 46), room(rtl = true))
        assertEquals(listOf(PlacedWords("S1  10 (10%)", 14f, 30f)), mirrored.words)
        // A stage that narrows to nothing in a row as low as a line has no room in it, and none beside it where it is
        // as wide as the box; the stage under it, of no width, has its words four past the middle.
        val narrowing = funnel(100, 0).lay(IntSize(200, 22), room())
        assertEquals(emptyList(), narrowing.tiles[0].lines)
        assertEquals(listOf(PlacedWords("S1  0 (0%)", 104f, 12f)), narrowing.words)
    }

    /**
     * The tooltip of a stage stands beside the stage's shape, a gap past its widest and halfway up it, at the side
     * lines go on to, where the box has room for the card there; where it has none, and by a rectangle, the card
     * stands over the row or under it. It stays inside the box.
     */
    @Test
    fun the_tooltip_of_a_stage_stands_beside_its_shape() {
        val row = Rect(0f, 100f, 400f, 140f)
        // A hundred wide at its top and sixty at its foot, in the middle of a box of four hundred.
        val shape = listOf(Offset(150f, 100f), Offset(250f, 100f), Offset(230f, 140f), Offset(170f, 140f))
        val stage = Tile(0, row, Color.Blue, outline = shape)
        val box = IntSize(400, 300)
        assertEquals(IntOffset(260, 105), tooltipBy(IntSize(80, 30), stage, gap = 10, canvas = box, rtl = false))
        assertEquals(IntOffset(60, 105), tooltipBy(IntSize(80, 30), stage, gap = 10, canvas = box, rtl = true))
        // To the very edge of the box, and no further.
        assertEquals(IntOffset(260, 105), tooltipBy(IntSize(140, 30), stage, 10, box, rtl = false))
        assertEquals(IntOffset(0, 105), tooltipBy(IntSize(140, 30), stage, 10, box, rtl = true))
        // A card with no room beside it stands over the row, as it does by a rectangle.
        val over = tileTooltipAt(IntSize(141, 30), row, 10, box)
        assertEquals(IntOffset(130, 60), over)
        assertEquals(over, tooltipBy(IntSize(141, 30), stage, 10, box, rtl = false))
        assertEquals(over, tooltipBy(IntSize(141, 30), stage, 10, box, rtl = true))
        assertEquals(IntOffset(160, 60), tooltipBy(IntSize(80, 30), Tile(0, row, Color.Blue), 10, box, rtl = false))
        // Halfway up a low stage at the box's top or foot would be out of the box: the card is moved in.
        val low = listOf(Offset(150f, 0f), Offset(250f, 0f), Offset(230f, 20f), Offset(170f, 20f))
        val top = Tile(0, Rect(0f, 0f, 400f, 20f), Color.Blue, outline = low)
        assertEquals(IntOffset(260, 0), tooltipBy(IntSize(80, 30), top, 10, box, rtl = false))
        val foot = Tile(0, Rect(0f, 280f, 400f, 300f), Color.Blue, outline = low.map { it.copy(y = it.y + 280f) })
        assertEquals(IntOffset(260, 270), tooltipBy(IntSize(80, 30), foot, 10, box, rtl = false))
    }

    /**
     * Where a stage's name and its value have room neither in it nor beside it, its name is written by itself: in
     * the stage where it has room, or else beside it; then as much of the name as the stage has room for, with
     * three dots after it; and where that has no room either, nothing.
     */
    @Test
    fun a_stage_with_no_room_for_both_has_its_name_alone() {
        // Forty-eight wide: the value's fifty-four and the line's seventy-eight do not fit, the name's eighteen do.
        val inside = funnel(100, 60).lay(IntSize(80, 46), room())
        assertEquals(listOf("S1"), inside.tiles[1].lines)
        assertTrue(inside.words.isEmpty())
        // Three wide, in a box of sixty: beside it the line's sixty-six do not fit, the name's twelve do.
        val beside = funnel(100, 5).lay(IntSize(60, 46), room())
        assertEquals(emptyList(), beside.tiles[1].lines)
        assertEquals(listOf(PlacedWords("S1", 35.5f, 30f)), beside.words)
        // And in a box of thirty not even that.
        val nothing = funnel(100, 5).lay(IntSize(30, 46), room())
        assertTrue(nothing.tiles[1].lines.isEmpty() && nothing.words.isEmpty())
        // A name of ten letters in a stage forty-eight wide and a box with no room beside: six letters and the dots.
        val named = FunnelModel(listOf(FunnelStage("a", "First", 100), FunnelStage("b", "Purchasers", 60)))
        val words = FunnelWords(PantrixStrings.English, null, ChartDataLabels())
        val cut = FunnelParts(named, look, words).lay(IntSize(80, 46), room())
        assertEquals(listOf("Purcha\u2026"), cut.tiles[1].lines)
        assertTrue(cut.words.isEmpty())
        // Fifty-one wide, and a pad at each side: forty-five, which seven letters fill and eight do not.
        val wider = FunnelParts(named, look, words).lay(IntSize(85, 46), room())
        assertEquals(listOf("Purcha\u2026"), wider.tiles[1].lines)
        // A row lower than a line has nothing written in it or beside it.
        val low = funnel(100, 10).lay(IntSize(200, 18), room())
        assertTrue(low.tiles.all { it.lines.isEmpty() } && low.words.isEmpty())
    }
}
