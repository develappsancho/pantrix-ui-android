package com.pantrixui.android.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.BarSeries
import com.pantrixui.android.components.chart.cartesian.CandlestickSeries
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.ColumnMark
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.cartesian.RangeSeries
import com.pantrixui.android.components.chart.cartesian.WaterfallSeries
import com.pantrixui.android.components.chart.cartesian.drawTraced
import com.pantrixui.android.components.chart.cartesian.roomOfDense
import com.pantrixui.android.components.chart.cartesian.seenOf
import com.pantrixui.android.components.chart.cartesian.shapeOfDense
import com.pantrixui.android.components.chart.cartesian.thinBand
import com.pantrixui.android.components.chart.common.ChartCurve
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartDecimation
import com.pantrixui.android.components.chart.common.ChartFill
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.common.LatelyUsed
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.ChartExportFile
import com.pantrixui.android.components.chart.export.ChartExportFormat
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A chart with more places than its plot has columns of pixels draws what is seen and no more: the picture is the one
 * all of its marks would make.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class ChartCrowdedTest {
    private val files = mutableListOf<ChartExportFile>()

    /** What a column of pixels [ROOM] tall is once [marks] are painted on it, the later over the earlier. */
    private fun painted(
        marks: List<ColumnMark>,
        ink: (ColumnMark) -> Int
    ): List<Int> {
        val pixels = MutableList(ROOM) { 0 }
        marks.forEach { mark ->
            for (at in mark.top.toInt() until mark.foot.toInt()) pixels[at] = ink(mark)
        }
        return pixels
    }

    /**
     * The marks of a column that lie whole under those drawn after them are left out, and the column is painted as it
     * would be with them: whatever their colours, and in any order where they are alike. Marks that let what is under
     * them show hide nothing, and neither do marks beside them.
     */
    @Test
    fun what_lies_under_the_marks_after_it_is_left_out() {
        val random = Random(SEED)
        repeat(200) {
            val marks = List(40) { index ->
                val top = random.nextInt(0, ROOM - 1)
                val foot = random.nextInt(top + 1, ROOM + 1)
                ColumnMark(index, left = 3f, wide = 1f, top.toFloat(), foot.toFloat(), hides = true)
            }
            val seen = seenOf(marks, alike = false)
            assertEquals(seen.sorted(), seen, "in the order they are drawn")
            assertEquals(painted(marks) { it.index + 1 }, painted(seen.map(marks::get)) { it.index + 1 })
            val alike = seenOf(marks, alike = true)
            assertEquals(painted(marks) { 1 }, painted(alike.map(marks::get)) { 1 }, "of one colour")
            assertTrue(maxOf(alike.size, seen.size) < marks.size / 2, "${alike.size}, ${seen.size}")
        }
        val clear = List(5) { ColumnMark(it, 3f, 1f, top = 0f, foot = 10f, hides = false) }
        assertEquals(listOf(0, 1, 2, 3, 4), seenOf(clear, alike = false))
        val beside = List(5) { ColumnMark(it, left = it * 2f, wide = 2f, top = 0f, foot = 10f, hides = true) }
        assertEquals(listOf(0, 1, 2, 3, 4), seenOf(beside, alike = true))
        // Through the round corners of the one on top the one under it is seen.
        val round = List(2) { ColumnMark(it, 3f, 1f, top = 0f, foot = 10f, hides = true, roundTop = 1f) }
        assertEquals(listOf(0, 1), seenOf(round, alike = false))
        assertEquals(emptyList(), seenOf(emptyList(), alike = true))
    }

    /** One page whose chart is given other series, and what its file has in it once it has them. */
    private fun files(
        state: ChartState = ChartState(),
        check: ComposeUiTest.((ChartSeries) -> String) -> Unit
    ) = runComposeUiTest {
        var series by mutableStateOf(emptyList<ChartSeries>())
        setContent {
            TestTheme {
                Visits(
                    series = series,
                    modifier = Modifier.height(240.dp),
                    width = 300.dp,
                    xAxis = null,
                    yAxis = null,
                    legend = null,
                    tooltip = null,
                    zoom = ChartZoom(buttons = false),
                    state = state,
                    export = ChartExport(formats = listOf(ChartExportFormat.Svg)) { files += it }
                )
            }
        }
        check { given ->
            series = listOf(given)
            waitForIdle()
            files.clear()
            onNodeWithTag("$CHART.Export").performClick()
            waitForIdle()
            files.single().bytes.decodeToString()
        }
    }

    /**
     * Six thousand bars, steps and candles across three hundred pixels are a few shapes to a pixel in the chart's
     * file, and not six thousand; a band of as many places is thinned as a line is, and its points have no marks.
     */
    @Test
    fun a_crowded_chart_draws_a_few_marks_to_a_pixel() = files { file ->
        val random = Random(SEED)
        val rows = List(MANY) { it to random.nextInt(100, 400) }
        val drawn = mapOf(
            "bars" to file(BarSeries("v", "V", rows, { it.first }, { it.second })),
            "steps" to file(WaterfallSeries("v", "V", rows, { it.first }, { it.second - 250 })),
            "candles" to file(
                CandlestickSeries(
                    key = "v",
                    name = "V",
                    data = rows,
                    x = { it.first },
                    open = { it.second },
                    high = { it.second + 40 },
                    low = { it.second - 30 },
                    close = { it.second + it.first % 5 * 10 - 20 }
                )
            )
        ).mapValues { (_, svg) -> Regex("<(path|rect|line)").findAll(svg).count() }
        // A bar is one shape, and a candle two; the steps and the candles are of two colours, which lie on each other.
        assertTrue(drawn.getValue("bars") in 300..900, "$drawn")
        assertTrue(drawn.getValue("steps") < MANY * 2 / 3 && drawn.getValue("candles") < MANY, "$drawn")
        val band = { places: Int ->
            file(
                RangeSeries(
                    "v",
                    "V",
                    rows.take(places),
                    { it.first },
                    { it.second - 50 },
                    { it.second },
                    marker = ChartMarker.Square
                )
            )
        }
        val shapes = listOf(20, MANY).map { places -> Regex("<(path|rect|line)").findAll(band(places)).count() }
        assertTrue(shapes[0] > 40 && shapes[1] < 10, "two marks at each of twenty places, and none of $MANY: $shapes")
        assertTrue(band(MANY).length < 200_000, "the band goes through a few points of a pixel")
    }

    /**
     * A thinned band keeps the places its two lines need: the highest and the lowest of each in a column of pixels, and
     * both ends at each place it keeps. One of few places, and one of a chart that thins nothing, is as it is.
     */
    @Test
    fun a_band_is_thinned_by_both_of_its_lines() {
        val places = List(100) { index -> Offset(index / 10f, 50f) to Offset(index / 10f, 80f) }.toMutableList()
        places[33] = places[33].copy(first = Offset(3.3f, 5f))
        places[36] = places[36].copy(second = Offset(3.6f, 95f))
        val kept = ChartDecimation(threshold = 10).thinBand(places, width = 10f)
        assertTrue(places[33] in kept && places[36] in kept, "the peak of the one line and the dip of the other")
        assertTrue(kept.size < 50, "${kept.size}")
        assertEquals(kept.sortedBy { it.first.x }, kept)
        assertEquals(places, ChartDecimation(threshold = 100).thinBand(places, width = 10f))
        assertEquals(places, null.thinBand(places, width = 10f))
    }

    /**
     * A line that jumps about in every column of pixels is drawn as the one shape its stroke covers: the two pictures
     * are the same but for a hair at its edge. A calm line, one with dashes and one with no length have no such shape.
     */
    @Test
    fun a_line_that_jumps_about_is_the_shape_its_stroke_covers() = runComposeUiTest {
        val random = Random(SEED)
        val points = List(MANY) { Offset(it * WIDE / MANY, 40f + random.nextFloat() * 120f) }
        setContent {
            Column {
                listOf(false, true).forEach { dense ->
                    Canvas(Modifier.size(200.dp, 200.dp).testTag("$dense")) {
                        // The same pixels whatever a dp is worth here.
                        drawRect(Color.White)
                        drawTraced(points, ChartCurve.Linear, Color.Black, width = 5f, ChartDash.Solid, dense)
                    }
                }
            }
        }
        val (stroke, shape) = listOf(false, true).map { drawnAs("$it") }
        var off = 0
        var dark = 0
        for (x in 0 until minOf(stroke.width, WIDE.toInt() + 4)) {
            for (y in 0 until stroke.height) {
                if (stroke[x, y].red < 0.5f) dark++
                if (abs(stroke[x, y].red - shape[x, y].red) > 0.5f) off++
            }
        }
        assertTrue(dark > WIDE * 60, "the line is drawn: $dark")
        assertTrue(off < dark / 100, "$off of $dark pixels are another colour")
        assertNotNull(shapeOfDense(points, width = 5f))
        assertNull(shapeOfDense(List(MANY) { Offset(it * WIDE / MANY, 100f + it / 100f) }, width = 5f), "a calm line")
        assertNull(shapeOfDense(listOf(Offset(3f, 4f)), width = 5f), "a point")
    }

    /**
     * The room between two lines of which one jumps about reaches from the highest of either to the lowest in each
     * column of pixels; between two calm ones, and between two that do not lie over each other, there is no such shape.
     */
    @Test
    fun the_room_between_lines_that_jump_about_goes_by_the_column() {
        val up = List(MANY) { Offset(it * WIDE / MANY, if (it % 2 == 0) 20f else 60f) }
        val level = listOf(Offset(0f, 90f), Offset(up.last().x, 90f))
        val room = assertNotNull(roomOfDense(up, level, width = 5f)).getBounds()
        assertEquals(20f to 90f, room.top to room.bottom)
        assertEquals(assertNotNull(roomOfDense(level, up, width = 5f)).getBounds(), room, "whichever is told first")
        val calm = up.map { it.copy(y = 40f) }
        assertNull(roomOfDense(calm, level, width = 5f), "two calm lines")
        assertNull(roomOfDense(up, listOf(Offset(0f, 90f), Offset(50f, 90f)), width = 5f), "one ends before the other")
        assertNull(roomOfDense(up, listOf(Offset(0f, 90f)), width = 5f), "a point")
    }

    /**
     * The fill under a line fades from the same height to the same height however a part of the chart in view is moved
     * along: its peak is on the first place, and out of view in both parts.
     */
    @Test
    fun a_fill_keeps_its_colours_while_the_chart_is_moved_along() {
        val state = ChartState()
        val rows = List(20) { it to if (it == 0) 1000 else 100 + it * 10 }
        val series = LineSeries("v", "V", rows, { it.first }, { it.second }, fill = ChartFill.Gradient)
        files(state) { file ->
            val fades = listOf(0f to 1f, 0.2f to 0.6f, 0.5f to 0.9f).map { (from, to) ->
                state.zoomTo(from, to)
                val svg = file(series)
                assertNotNull(Regex("y1=\"[^>]*").find(svg), "no fade in $from..$to").value
            }
            assertEquals(1, fades.distinct().size, "$fades")
        }
    }

    /**
     * What was made lately is kept, and at most twice as much as was asked for: what is asked for all the time is never
     * made again, however much else goes by.
     */
    @Test
    fun what_is_asked_for_all_the_time_is_made_once() {
        val made = ArrayList<Int>()
        val kept = LatelyUsed<Int, String>(most = 10)
        val of = { key: Int ->
            kept.of(key) {
                made += key
                "$key"
            }
        }
        repeat(100) { at ->
            assertEquals("0", of(0))
            assertEquals("${at + 1}", of(at + 1))
        }
        assertEquals((0..100).toList(), made)
        assertEquals("100", of(100))
        assertEquals(101, made.size, "the last is kept")
        assertEquals("1", of(1))
        assertEquals(102, made.size, "the first of a hundred is gone")
    }

    private companion object {
        const val SEED = 11
        const val ROOM = 60
        const val MANY = 6000
        const val WIDE = 150f
    }
}
