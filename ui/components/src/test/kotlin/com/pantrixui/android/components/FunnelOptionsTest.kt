package com.pantrixui.android.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.PlacedWords
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPaint
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.Swatch
import com.pantrixui.android.components.chart.funnel.FunnelDrawn
import com.pantrixui.android.components.chart.funnel.FunnelModel
import com.pantrixui.android.components.chart.funnel.FunnelParts
import com.pantrixui.android.components.chart.funnel.FunnelRate
import com.pantrixui.android.components.chart.funnel.FunnelStage
import com.pantrixui.android.components.chart.funnel.FunnelWords
import com.pantrixui.android.components.chart.funnel.textOf
import com.pantrixui.android.components.chart.tile.TileGeometry
import com.pantrixui.android.components.chart.tile.TileRoom
import com.pantrixui.android.components.chart.tile.tooltipBy
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * A funnel's options: its stages drawn as bars, a funnel on its side, and the shares a stage's value is written with,
 * in a writing of six pixels to a letter and ten to a line. Two stages are two pixels apart, what is written beside a
 * stage stands four from it, and what is written in one three from its sides.
 */
@RunWith(RobolectricTestRunner::class)
class FunnelOptionsTest {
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
        drawn: FunnelDrawn = FunnelDrawn(bars = false, horizontal = false),
        rate: FunnelRate = FunnelRate.First
    ): FunnelParts = FunnelParts(
        model = FunnelModel(values.mapIndexed { place, value -> FunnelStage("s$place", "S$place", value) }),
        look = look,
        words = FunnelWords(PantrixStrings.English, null, ChartDataLabels(), rate),
        drawn = drawn
    )

    /** A stage drawn as a bar is as wide as it counts for all along its row, in the middle of the box. */
    @Test
    fun a_bar_keeps_its_size_all_along_its_row() {
        val bars = funnel(100, 50, drawn = FunnelDrawn(bars = true, horizontal = false)).lay(IntSize(200, 42), room())
        assertEquals(
            listOf(
                listOf(Offset(0f, 0f), Offset(200f, 0f), Offset(200f, 20f), Offset(0f, 20f)),
                listOf(Offset(50f, 22f), Offset(150f, 22f), Offset(150f, 42f), Offset(50f, 42f))
            ),
            bars.tiles.map { it.outline }
        )
    }

    /**
     * On its side, a funnel's stages stand side by side from where lines start, each as tall as it counts for and
     * narrowing to the next; the last keeps its height. From the right, the first stands at the right.
     */
    @Test
    fun a_funnel_on_its_side_lays_its_stages_from_where_lines_start() {
        val turned = FunnelDrawn(bars = false, horizontal = true)
        val laid = funnel(100, 50, drawn = turned).lay(IntSize(202, 100), room())
        assertEquals(
            listOf(
                listOf(Offset(0f, 0f), Offset(100f, 25f), Offset(100f, 75f), Offset(0f, 100f)),
                listOf(Offset(102f, 25f), Offset(202f, 25f), Offset(202f, 75f), Offset(102f, 75f))
            ),
            laid.tiles.map { it.outline }
        )
        assertEquals(listOf("S0", "100 (100%)"), laid.tiles.first().lines)
        val fromTheRight = funnel(100, 50, drawn = turned).lay(IntSize(202, 100), room(rtl = true))
        assertEquals(listOf(102f, 0f), fromTheRight.tiles.map { it.rect.left })
        // A turned bar is as tall as it counts for all along its column.
        val bars = funnel(100, 50, drawn = FunnelDrawn(bars = true, horizontal = true)).lay(IntSize(202, 100), room())
        val column = listOf(Offset(0f, 0f), Offset(100f, 0f), Offset(100f, 100f), Offset(0f, 100f))
        assertEquals(column, bars.tiles[0].outline)
    }

    /**
     * A stage on its side too low for its words has them under it, on one line, in the middle of its column; where
     * the column is too narrow for that, the name over the value, each line in the middle of the column.
     */
    @Test
    fun a_stage_on_its_side_too_low_for_its_words_has_them_under_it() {
        val turned = FunnelDrawn(bars = false, horizontal = true)
        val laid = funnel(100, 5, drawn = turned).lay(IntSize(202, 100), room())
        assertEquals(emptyList(), laid.tiles[1].lines)
        assertEquals(listOf(PlacedWords("S1  5 (5%)", 122f, 56.5f)), laid.words)
        // Fifty wide, the column has room for the name and the value one over the other alone; the first stage has
        // its name in it.
        val narrow = funnel(100, 5, drawn = turned).lay(IntSize(102, 100), room())
        assertEquals(listOf(PlacedWords("S1", 71f, 56.5f), PlacedWords("5 (5%)", 59f, 66.5f)), narrow.words)
        assertEquals(listOf(listOf("S0"), emptyList()), narrow.tiles.map { it.lines })
        // Beside a stage of a funnel that goes down, the two stand on one line or not at all: the name alone, where
        // the name over the value would have room.
        val down = funnel(100, 5).lay(IntSize(100, 42), room())
        assertEquals(listOf(PlacedWords("S1", 56.5f, 27f)), down.words)
    }

    /**
     * The tooltip of a stage on its side, which is as wide as its column, stands in its column: a gap over the stage's
     * shape, which stands in the column's middle. Beside it, it would stand on the next stage. A stage that fills its
     * column has it on itself, a gap over its foot.
     */
    @Test
    fun the_tooltip_of_a_stage_on_its_side_stands_in_its_column() {
        val laid = funnel(100, 50, drawn = FunnelDrawn(bars = false, horizontal = true)).lay(IntSize(202, 100), room())
        val at = laid.tiles.map { tooltipBy(IntSize(60, 20), it, gap = 4, canvas = IntSize(202, 100), rtl = false) }
        assertEquals(listOf(IntOffset(20, 76), IntOffset(122, 1)), at)
    }

    /**
     * A stage's value is written with its share of the first stage, of the one before it, or both: at the stage bare,
     * the two apart by a dot, and to a tooltip and a screen reader each saying which it is but the first's alone.
     */
    @Test
    fun a_stage_s_value_is_written_with_the_shares_the_funnel_says() {
        val first = funnel(200, 100, 50)
        assertEquals("100 (50%)" to "100 (50%)", first.textOf(1, null) to first.textOf(1, null, said = true))
        val previous = funnel(200, 100, 50, rate = FunnelRate.Previous)
        assertEquals(listOf("200", "100 (50%)", "50 (50%)"), (0..2).map { previous.textOf(it, null) })
        assertEquals("50 (50% of the previous)", previous.textOf(2, null, said = true))
        assertEquals("520 (41.9%)", funnel(3000, 1240, 520, rate = FunnelRate.Previous).textOf(2, null))
        assertEquals("200", previous.textOf(0, null, said = true))
        val both = funnel(200, 100, 50, rate = FunnelRate.Both)
        assertEquals("50 (25% · 50%)", both.textOf(2, null))
        assertEquals("50 (25% of the first, 50% of the previous)", both.textOf(2, null, said = true))
        assertEquals("200 (100% of the first)", both.textOf(0, null, said = true))
        assertEquals("S2: 50 (25% of the first, 50% of the previous)", both.said(2))
    }

    /**
     * With both shares, a stage's tooltip has its value alone on the stage's row and each share on a row of its own
     * under it: the stage named by the share as it is said, with the share as its value, no text and no sample. With
     * one share, the stage's row is all.
     */
    @Test
    fun with_both_shares_each_share_is_a_row_of_the_tooltip() {
        val both = funnel(200, 100, 50, rate = FunnelRate.Both)
        val rows = both.rowsOf(2)
        assertEquals(
            listOf("S2" to "50", "25% of the first" to "", "50% of the previous" to ""),
            rows.map { it.name to it.text }
        )
        assertEquals(listOf(50.0, 0.25, 0.5), rows.map { it.value })
        assertEquals(listOf<Any>("s2"), rows.map { it.series }.distinct())
        assertEquals(listOf("S0" to "200", "100% of the first" to ""), both.rowsOf(0).map { it.name to it.text })
        val samples = rows.mapIndexed { place, row -> both.swatchOf(row, place) }
        assertEquals(listOf(Swatch(patch = true), Swatch.None, Swatch.None), samples)
        assertEquals(emptyList(), both.rowsOf(3))
        // The shares as the stage has them, to a tenth.
        val tenths = funnel(3000, 1240, 520, rate = FunnelRate.Both).rowsOf(2).drop(1).map { it.name }
        assertEquals(listOf("17.3% of the first", "41.9% of the previous"), tenths)
        // A stage's own texture, the first's too, is its row's.
        val own = FunnelParts(
            FunnelModel(listOf(FunnelStage("s0", "S0", 10, pattern = ChartPattern.Dots))),
            look,
            FunnelWords(PantrixStrings.English, null, ChartDataLabels(), FunnelRate.Both)
        )
        assertEquals(Swatch(patch = true, pattern = ChartPattern.Dots), own.swatchOf(own.rowsOf(0)[0], 0))
        val previous = funnel(200, 100, 50, rate = FunnelRate.Previous)
        assertEquals(listOf(previous.pointAt(2)), previous.rowsOf(2))
        assertEquals(listOf(Swatch(patch = true)), previous.rowsOf(2).map { previous.swatchOf(it, 0) })
    }

    /** After a stage that counts for nothing there is no share of the one before. */
    @Test
    fun after_a_stage_of_nothing_there_is_no_share_of_the_one_before() {
        val model = funnel(10, 0, 5).model
        assertEquals(listOf(null, 0.0, null), (0..2).map { model.shareOfPrevious(it) })
        assertNull(model.shareOfPrevious(3))
    }
}

/**
 * Where a funnel's words fit, to the pixel: in a writing of a pixel to a letter and ten to a line, what is written in a
 * stage three in from its sides, what is written beside it or under it four from it, and no gap between two stages. A
 * stage's value is as many letters as a test says, and its share of the stage before it after that: the first stage
 * has none.
 */
@RunWith(RobolectricTestRunner::class)
class FunnelFitTest {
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

    /** The stages of [values], each value written [value] letters long, laid out in [size] as [drawn]. */
    private fun laid(
        size: IntSize,
        vararg values: Number,
        value: Int,
        horizontal: Boolean = false,
        rtl: Boolean = false,
        first: String = "S0"
    ): TileGeometry = FunnelParts(
        model = FunnelModel(
            values.mapIndexed { place, value -> FunnelStage("s$place", if (place == 0) first else "S$place", value) }
        ),
        look = look,
        words = FunnelWords(
            strings = PantrixStrings.English,
            format = null,
            labels = ChartDataLabels(format = { "v".repeat(value) }),
            rate = FunnelRate.Previous
        ),
        drawn = FunnelDrawn(bars = false, horizontal = horizontal)
    ).lay(size, TileRoom({ IntSize(it.length, 10) }, gap = 0f, labelGap = 4f, pad = 3f, rtl = rtl))

    /**
     * A stage that widens from 24 to 240 in a row of 20 is 78 across where a line in its middle is narrowest, a
     * quarter of the way down: a line 72 wide has room in it, one 73 wide has not. In a row as low as a line, the
     * line is as tall as the row and as wide as the stage's top less its pads.
     */
    @Test
    fun a_line_has_room_in_a_stage_where_the_stage_is_narrowest_across_it() {
        val v = "v"
        assertEquals(listOf("S0  " + v.repeat(68)), laid(IntSize(240, 40), 10, 100, value = 68).tiles[0].lines)
        assertEquals(listOf("S0"), laid(IntSize(240, 40), 10, 100, value = 69).tiles[0].lines)
        assertEquals(listOf("S0  " + v.repeat(14)), laid(IntSize(240, 20), 10, 100, value = 14).tiles[0].lines)
    }

    /**
     * On its side, the lines in a stage are as wide as its column less its pads at the most, and as tall as the
     * stage is where it is narrowest across them.
     */
    @Test
    fun lines_in_a_stage_on_its_side_are_as_wide_as_its_column_at_the_most() {
        val v = "v"
        val column = laid(IntSize(60, 100), 100, 100, value = 24, horizontal = true).tiles[0].lines
        assertEquals(listOf("S0", v.repeat(24)), column)
        assertEquals(listOf("S0"), laid(IntSize(60, 100), 100, 100, value = 25, horizontal = true).tiles[0].lines)
        val low = laid(IntSize(60, 20), 100, 100, value = 22, horizontal = true).tiles[0].lines
        assertEquals(listOf("S0", v.repeat(22)), low)
        // Narrowing from 30 to nothing, the stage is 7 tall under a line ten wide and 11 under its name alone.
        assertEquals(listOf("S0"), laid(IntSize(60, 30), 100, 0, value = 6, horizontal = true).tiles[0].lines)
        // A name too wide for its column is cut to the column less its pads, with three dots.
        val long = "Abcdefghijklmnopqrstuvwxyz0123456789ABCD"
        val cut = laid(IntSize(60, 100), 100, 100, value = 60, horizontal = true, first = long).tiles[0].lines
        assertEquals(listOf(long.take(23) + "\u2026"), cut)
    }

    /**
     * Under a stage on its side, a line as wide as its column has room, down to the box's foot; where it has none,
     * the name is written in the stage.
     */
    @Test
    fun under_a_stage_on_its_side_a_line_has_room_down_to_the_foot() {
        val text = "S1  " + "v".repeat(41) + " (5%)"
        val wide = laid(IntSize(100, 100), 100, 5, value = 41, horizontal = true).words
        assertEquals(listOf(PlacedWords(text, 50f, 56.5f)), wide)
        val foot = laid(IntSize(100, 100), 100, 72, value = 40, horizontal = true)
        assertEquals(listOf(PlacedWords("S1  " + "v".repeat(40) + " (72%)", 50f, 90f)), foot.words)
        val past = laid(IntSize(100, 100), 100, 80, value = 40, horizontal = true)
        assertEquals(emptyList(), past.words)
        assertEquals(listOf("S1"), past.tiles[1].lines)
    }

    /** Beside a stage, a line has room to the very side of the box, at either side lines go on to. */
    @Test
    fun beside_a_stage_a_line_has_room_to_the_side_of_the_box() {
        val text = "S1  " + "v".repeat(76) + " (10%)"
        val beside = { rtl: Boolean -> laid(IntSize(200, 46), 100, 10, value = 76, rtl = rtl).words }
        assertEquals(listOf(PlacedWords(text, 114f, 29.5f)), beside(false))
        assertEquals(listOf(PlacedWords(text, 0f, 29.5f)), beside(true))
    }
}
