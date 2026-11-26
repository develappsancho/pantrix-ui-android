package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.BarSeries
import com.pantrixui.android.components.chart.cartesian.CandlestickSeries
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.cartesian.RangeSeries
import com.pantrixui.android.components.chart.cartesian.WaterfallSeries
import com.pantrixui.android.components.chart.cartesian.cartesianModel
import com.pantrixui.android.components.chart.cartesian.fallingPattern
import com.pantrixui.android.components.chart.cartesian.swatchIn
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartFill
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.Swatch
import com.pantrixui.android.components.chart.common.dashOf
import com.pantrixui.android.components.chart.common.drawOnPatch
import com.pantrixui.android.components.chart.common.drawPattern
import com.pantrixui.android.components.chart.common.drawSwatch
import com.pantrixui.android.components.chart.common.markerOf
import com.pantrixui.android.components.chart.common.patternOf
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * The textures a chart's fills are cut with and the dashes its lines are broken into, where its patterns are on or a
 * series names its own: what tells two series apart for a reader who cannot tell their colours apart.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartPatternTest {
    private val surface = TOLD_APART.surface

    /**
     * Where the patterns are on, the first series has no texture and each one after it the next, starting again
     * after the eighth; lines are whole, dashed and dotted in turn, and from the fourth on marked in turn. What a
     * series names of its own it has, whether the patterns are on or off.
     */
    @Test
    fun series_take_textures_dashes_and_marks_in_turn() {
        val textures = (0..9).map { patternOf(it, null, draws = true) }
        assertEquals(
            listOf(
                ChartPattern.None,
                ChartPattern.Diagonal,
                ChartPattern.Dots,
                ChartPattern.HorizontalLines,
                ChartPattern.Crosshatch,
                ChartPattern.DiagonalReverse,
                ChartPattern.VerticalLines,
                ChartPattern.Grid,
                ChartPattern.Zigzag,
                ChartPattern.Diagonal
            ),
            textures
        )
        assertTrue((0..9).all { patternOf(it, null, draws = false) == ChartPattern.None }, "with the patterns off")
        assertEquals(ChartPattern.Grid, patternOf(0, ChartPattern.Grid, draws = false), "a series' own")
        assertEquals(ChartPattern.None, patternOf(1, ChartPattern.None, draws = true), "kept plain")
        val dashes = (0..3).map { dashOf(it, null, draws = true) }
        assertEquals(listOf(ChartDash.Solid, ChartDash.Dashed, ChartDash.Dotted, ChartDash.Solid), dashes)
        assertEquals(ChartDash.Solid, dashOf(1, null, draws = false))
        assertEquals(ChartDash.Dotted, dashOf(1, ChartDash.Dotted, draws = false))
        assertEquals(ChartDash.Solid, dashOf(1, ChartDash.Solid, draws = true), "kept whole")
        val marks = listOf(0, 2, 3, 5, 6, 9, 12, 15).map { markerOf(it, ChartMarker.None, draws = true) }
        assertEquals(
            listOf(
                ChartMarker.None,
                ChartMarker.None,
                ChartMarker.Circle,
                ChartMarker.Circle,
                ChartMarker.Square,
                ChartMarker.Diamond,
                ChartMarker.Triangle,
                ChartMarker.Circle
            ),
            marks
        )
        assertEquals(ChartMarker.None, markerOf(3, ChartMarker.None, draws = false))
        assertEquals(ChartPattern.Diagonal, fallingPattern(PLAIN_LOOK.copy(patterns = true)), "the way down")
        assertEquals(ChartPattern.None, fallingPattern(PLAIN_LOOK))
        assertEquals(ChartMarker.Square, markerOf(3, ChartMarker.Square, draws = true), "a line's own mark")
    }

    /**
     * A series' sample in the legend and the tooltip has its texture, its dashes and its mark as the chart draws
     * them: a filled line its texture too, and a line that is not filled none.
     */
    @Test
    fun a_series_sample_is_as_the_series_is_drawn() {
        val rows = listOf(1)
        val lines = (0..3).map { LineSeries("l$it", "L$it", rows, x = { it }, y = { it }) } +
            LineSeries("f", "F", rows, x = { it }, y = { it }, fill = ChartFill.Solid)
        val runs = cartesianModel(lines).runs
        val on = PLAIN_LOOK.copy(patterns = true)
        val swatches = runs.map { it.swatchIn(on) }
        val dashes = listOf(ChartDash.Solid, ChartDash.Dashed, ChartDash.Dotted, ChartDash.Solid)
        assertEquals(dashes, swatches.take(4).map { it.dash })
        assertEquals(ChartMarker.Circle, swatches[3].marker)
        val filled = Swatch(true, ChartDash.Dashed, ChartMarker.Circle, pattern = ChartPattern.Crosshatch)
        assertEquals(filled, swatches[4])
        assertEquals(Swatch(patch = false), runs[1].swatchIn(PLAIN_LOOK), "with the patterns off")
        val bars = cartesianModel(listOf(bar("a", null), bar("b", null), bar("c", ChartPattern.Grid))).runs
        assertEquals(
            listOf(ChartPattern.None, ChartPattern.Diagonal, ChartPattern.Grid),
            bars.map { it.swatchIn(on).pattern }
        )
        assertEquals(ChartPattern.Grid, bars[2].swatchIn(PLAIN_LOOK).pattern, "its own with the patterns off")
    }

    /**
     * Where the patterns are on, the bars of the second series are cut with lines of what the chart stands on and
     * those of the first are not; off, neither is, but for a series that names a texture of its own.
     */
    @Test
    fun bars_are_cut_with_their_textures_where_the_patterns_are_on() = runComposeUiTest {
        var patterns by mutableStateOf<Boolean?>(null)
        var series by mutableStateOf(listOf(bar("a", null), bar("b", null)))
        setContent {
            ColorPage(colors = TOLD_APART) { Visits(series = series, legend = null, style = style(patterns)) }
        }
        assertEquals(0 to 0, grooves(), "left to the system, which says nothing in a test")
        patterns = true
        waitForIdle()
        val (first, second) = grooves()
        assertEquals(0, first, "the first series is plain")
        assertTrue(second > 0, "the second has its texture")
        patterns = false
        series = listOf(bar("a", ChartPattern.Dots), bar("b", null))
        waitForIdle()
        val own = grooves()
        assertTrue(own.first > 0 && own.second == 0, "a series' own texture, with the patterns off: $own")
    }

    /**
     * The room under a filled line, and a range's band, are hatched in their colour, half of it, a tint being too
     * light for grooves to show on.
     */
    @Test
    fun a_filled_line_and_a_band_are_hatched_in_their_colour() = runComposeUiTest {
        var pattern by mutableStateOf<ChartPattern?>(null)
        var band by mutableStateOf(false)
        setContent {
            ColorPage(colors = TOLD_APART) {
                val months = FOUR_MONTHS
                val fill = ChartFill.Solid
                val series = if (band) {
                    RangeSeries("a", "A", months, { it.name }, { it.mobile }, { it.desktop }, pattern = pattern)
                } else {
                    LineSeries("a", "A", months, { it.name }, { it.desktop }, fill = fill, pattern = pattern)
                }
                Visits(series = listOf(series), legend = null)
            }
        }
        val plain = drawnAs(CHART_PLOT)
        pattern = ChartPattern.HorizontalLines
        waitForIdle()
        val hatched = drawnAs(CHART_PLOT)
        val line = TOLD_APART.chart[0]
        // Under the line, where the room is a tint, the hatching is darker than the tint: half the series' colour.
        val darker = (0 until hatched.width).sumOf { x ->
            (0 until hatched.height).count { y -> nearer(hatched[x, y], plain[x, y], line) }
        }
        assertTrue(darker > 0, "no hatching under the line")
        val half = line.copy(alpha = 0.5f).compositeOver(line.copy(alpha = 0.16f).compositeOver(COLOR_PAGE))
        assertTrue(hatched.count(half) > 0, "the hatching is half the series' colour over the tint")
        band = true
        pattern = null
        waitForIdle()
        val plainBand = drawnAs(CHART_PLOT)
        pattern = ChartPattern.HorizontalLines
        waitForIdle()
        val hatchedBand = drawnAs(CHART_PLOT)
        val banded = (0 until hatchedBand.width).sumOf { x ->
            (0 until hatchedBand.height).count { y -> nearer(hatchedBand[x, y], plainBand[x, y], line) }
        }
        assertTrue(banded > 0, "no hatching in the band")
    }

    /** Where the patterns are on, a line after the first is broken: along it, what is under it shows between dashes. */
    @Test
    fun lines_are_broken_in_turn_where_the_patterns_are_on() = runComposeUiTest {
        var patterns by mutableStateOf(false)
        val flat = listOf(100 to 300, 100 to 300)
        val rows = flat.withIndex().toList()
        val lines = listOf("a" to { row: Pair<Int, Int> -> row.first }, "b" to { row: Pair<Int, Int> -> row.second })
            .map { (key, y) -> LineSeries(key, key, rows, x = { "P${it.index}" }, y = { y(it.value) }) }
        setContent {
            ColorPage(colors = TOLD_APART) { Visits(series = lines, legend = null, style = style(patterns)) }
        }
        val whole = runsOf(TOLD_APART.chart[1])
        patterns = true
        waitForIdle()
        assertEquals(1, runsOf(TOLD_APART.chart[0]), "the first line is whole")
        assertTrue(runsOf(TOLD_APART.chart[1]) > whole + 2, "the second is broken: ${runsOf(TOLD_APART.chart[1])}")
    }

    /**
     * Where the patterns are on, a step of a waterfall that takes away and a candle that falls are cut with a texture,
     * and what goes up is not: the two ways are told apart by more than their colours.
     */
    @Test
    fun what_goes_down_is_cut_with_a_texture() = runComposeUiTest {
        var series by mutableStateOf<List<ChartSeries>>(listOf(steps()))
        val colors = ChartColors(rising = OWN_BROWN, falling = OWN_PINK)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Visits(series = series, legend = null, style = ChartStyle(patterns = true), colors = colors)
            }
        }
        listOf(listOf(steps()), listOf(candles())).forEach { shown ->
            series = shown
            waitForIdle()
            val drawn = drawnAs(CHART_PLOT)
            // The first place goes up and the second down.
            assertEquals(0, drawn.count(surface, within = strip(1)), "up, $shown")
            assertTrue(drawn.count(surface, within = strip(2)) > 0, "down, $shown")
        }
    }

    /**
     * The legend's sample and the tooltip's of the second series show its texture, and the first's none: as soon as
     * the patterns are turned on.
     */
    @Test
    fun the_legend_and_the_tooltip_show_a_series_texture() = runComposeUiTest {
        val state = ChartState()
        var patterns by mutableStateOf(false)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Visits(
                    series = listOf(bar("a", null), bar("b", null)),
                    tooltip = ChartTooltip(),
                    state = state,
                    style = ChartStyle(patterns = patterns)
                )
            }
        }
        assertEquals(0, drawnAs(chartLegend("b")).count(surface), "the patterns off")
        patterns = true
        waitForIdle()
        assertEquals(0, drawnAs(chartLegend("a")).count(surface), "the first series' sample")
        assertTrue(drawnAs(chartLegend("b")).count(surface) > 0, "the second series' sample")
        state.selection = ChartSelection("P1")
        waitForIdle()
        val card = drawnAs(CHART_TOOLTIP)
        listOf(TOLD_APART.chart[0] to false, TOLD_APART.chart[1] to true).forEach { (color, textured) ->
            val patch = assertNotNull(card.boundsOf(color), "no sample in $color")
            // Inside the patch's round corners: what is the card's colour there is a groove.
            val inside = IntRect(patch.left + CORNER, patch.top + CORNER, patch.right - CORNER, patch.bottom - CORNER)
            assertEquals(textured, card.count(surface, within = inside) > 0, "the sample in $color")
        }
    }

    /**
     * How many pixels of the surface, the grooves' colour, the bars of the two series have at the second place: the
     * first series' in the band's first half, the second's in its other.
     */
    private fun ComposeUiTest.grooves(): Pair<Int, Int> {
        val drawn = drawnAs(CHART_PLOT)
        val band = strip(2)
        val middle = (band.left + band.right) / 2
        val first = drawn.count(surface, within = band.copy(right = middle))
        return first to drawn.count(surface, within = band.copy(left = middle))
    }

    /** The strip of the place [number], in the plot's pixels. */
    private fun ComposeUiTest.strip(number: Int): IntRect {
        val plot = boundsOf(CHART_PLOT)
        val strip = boundsOf(chartPlace(number))
        return IntRect(
            left = ((strip.left - plot.left).value * PIXELS).roundToInt(),
            top = ((strip.top - plot.top).value * PIXELS).roundToInt(),
            right = ((strip.right - plot.left).value * PIXELS).roundToInt(),
            bottom = ((strip.bottom - plot.top).value * PIXELS).roundToInt()
        )
    }

    /** How many runs of [color] the middle row of the line in it has: one for a whole line, more for a broken one. */
    private fun ComposeUiTest.runsOf(color: Color): Int {
        val drawn = drawnAs(CHART_PLOT)
        val line = assertNotNull(drawn.boundsOf(color), "no line in $color")
        val y = (line.top + line.bottom) / 2
        val on = (line.left until line.right).map { drawn[it, y].isCloseTo(color) }
        return on.zipWithNext().count { (one, next) -> !one && next } + if (on.firstOrNull() == true) 1 else 0
    }

    private fun bar(
        key: String,
        pattern: ChartPattern?
    ): BarSeries<IndexedValue<Int>> = BarSeries(
        key,
        key.uppercase(),
        listOf(100, 300, 200, 400).withIndex().toList(),
        x = { "P${it.index}" },
        y = { it.value },
        pattern = pattern
    )

    /** Steps that add 200, take away 100, add 100, and a total. */
    private fun steps(): ChartSeries = WaterfallSeries(
        "w",
        "W",
        listOf(200, -100, 100, null).withIndex().toList(),
        { "P${it.index}" },
        { it.value },
        { it.value == null }
    )

    /** A candle that rises and one that falls. */
    private fun candles(): ChartSeries = CandlestickSeries(
        key = "c",
        name = "C",
        data = listOf(listOf(100, 360, 60, 300), listOf(300, 320, 80, 100)).withIndex().toList(),
        x = { "P${it.index}" },
        open = { it.value[0] },
        high = { it.value[1] },
        low = { it.value[2] },
        close = { it.value[3] }
    )

    private fun style(patterns: Boolean?): ChartStyle = ChartStyle(patterns = patterns)

    /** Whether [hatched] is nearer [line] than [plain] is, by more than a little: a hatch over a tint. */
    private fun nearer(
        hatched: Color,
        plain: Color,
        line: Color
    ): Boolean = distance(hatched, line) + NEAR < distance(plain, line)

    private fun distance(
        one: Color,
        other: Color
    ): Float = kotlin.math.abs(one.red - other.red) + kotlin.math.abs(one.green - other.green) +
        kotlin.math.abs(one.blue - other.blue)

    private companion object {
        /** How many pixels the colour page has to a dp. */
        const val PIXELS = 4

        /** How many pixels in from its edges a sample's round corners reach. */
        const val CORNER = 8

        /** How much nearer a colour is, summed over its three parts, to count. */
        const val NEAR = 0.1f
    }
}

/** How many pixels of [within] are [color]. */
internal fun PixelMap.count(
    color: Color,
    within: IntRect = IntRect(0, 0, width, height)
): Int = (within.left until within.right).sumOf { x ->
    (within.top until within.bottom).count { y -> this[x, y].isCloseTo(color) }
}

/**
 * Each texture as it is drawn over a box of 48 dp, 192 pixels on the colour page: its lines 6 dp, 24 pixels, apart
 * and 1.25 dp, 5 pixels, wide, the first half a step in from the box's top left; its dots 1.25 dp round.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class ChartTextureTest {
    @Test
    @Suppress("CyclomaticComplexMethod") // Each texture, by name, in its own branch of what it draws.
    fun each_texture_is_drawn_as_it_is_named() = runComposeUiTest {
        var pattern by mutableStateOf(ChartPattern.None)
        setContent {
            ColorPage {
                Box(
                    Modifier.size(48.dp).testTag(TEXTURE).drawBehind {
                        drawRect(OWN_TEAL)
                        drawPattern(pattern, Rect(Offset.Zero, size), OWN_AMBER)
                    }
                )
            }
        }

        fun drawn(shown: ChartPattern): (Int, Int) -> Boolean {
            pattern = shown
            waitForIdle()
            val map = drawnAs(TEXTURE)
            return { x, y -> map[x, y].isCloseTo(OWN_AMBER) }
        }
        val none = drawn(ChartPattern.None)
        assertTrue((0 until SIDE).none { x -> (0 until SIDE).any { y -> none(x, y) } }, "no texture")
        // Lines across: the rows 10 to 13, 34 to 37 and so on, whole, and nothing between.
        val across = drawn(ChartPattern.HorizontalLines)
        listOf(0, SIDE / 2, SIDE - 1).forEach { x ->
            assertEquals(LINES, (0 until SIDE).filter { across(x, it) }, "x $x")
        }
        val down = drawn(ChartPattern.VerticalLines)
        listOf(0, SIDE / 2, SIDE - 1).forEach { y ->
            assertEquals(LINES, (0 until SIDE).filter { down(it, y) }, "y $y")
        }
        val grid = drawn(ChartPattern.Grid)
        // Between two lines up and down, those across; and the other way about.
        assertEquals(LINES, (0 until SIDE).filter { grid(SIDE / 2, it) }, "the grid's lines across")
        assertEquals(LINES, (0 until SIDE).filter { grid(it, SIDE / 2) }, "and up and down")
        // Slanted lines, 24 apart across their slant: x and y add up to 17, 51, 85 and so on, or differ by them.
        val rising = drawn(ChartPattern.Diagonal)
        assertSlanted(rising, rising = true)
        val falling = drawn(ChartPattern.DiagonalReverse)
        assertSlanted(falling, rising = false)
        val both = drawn(ChartPattern.Crosshatch)
        assertSlanted(both, rising = true, alone = false)
        assertSlanted(both, rising = false, alone = false)
        // Dots 5 round about every 24 along a row, rows 24 apart, every other one set 12 along.
        val dots = drawn(ChartPattern.Dots)
        assertTrue(dots(48, 48) && dots(36, 24) && dots(48 + 3, 48), "the dots: at 48, 48 and at 36, 24")
        assertTrue(!dots(48, 24) && !dots(48, 36) && !dots(48 + 7, 48), "between the dots")
        // Zigzags: down from each row to half a step under it and up again, every half step along.
        val zigzag = drawn(ChartPattern.Zigzag)
        assertTrue(zigzag(24, 48) && zigzag(36, 60) && zigzag(30, 54) && zigzag(42, 54), "along a zigzag")
        assertTrue(zigzag(168, 48) && zigzag(180, 60) && zigzag(174, 54), "along it at the right")
        assertTrue(!zigzag(36, 48) && !zigzag(24, 60) && !zigzag(180, 48), "beside it")
    }

    /**
     * A texture over a part of the box is the texture over the whole box, cut to the part: its lines, dots and
     * zigzags stand where they do over the whole, whole up to the part's edges, wherever the part begins and ends.
     */
    @Test
    fun a_texture_over_a_part_is_the_whole_s_cut_to_it() = runComposeUiTest {
        var pattern by mutableStateOf(ChartPattern.None)
        var room by mutableStateOf<Rect?>(null)
        setContent {
            ColorPage {
                Box(
                    Modifier.size(48.dp).testTag(TEXTURE).drawBehind {
                        drawRect(OWN_TEAL)
                        drawPattern(pattern, room ?: Rect(Offset.Zero, size), OWN_AMBER)
                    }
                )
            }
        }
        ChartPattern.entries.forEach { shown ->
            pattern = shown
            room = null
            waitForIdle()
            val whole = drawnAs(TEXTURE)
            room = PART
            waitForIdle()
            val part = drawnAs(TEXTURE)
            // A soft pixel at an edge is drawn a little lighter or darker in a part, whose clip Skia draws through
            // another way: what is compared is how much of the ink a pixel has, up to two fifths.
            val wrong = (0 until SIDE).flatMap { x -> (0 until SIDE).map { y -> x to y } }.filter { (x, y) ->
                val inside = x >= PART.left && x < PART.right && y >= PART.top && y < PART.bottom
                abs(inkOf(part[x, y]) - if (inside) inkOf(whole[x, y]) else 0f) > SOFT
            }
            assertEquals(emptyList(), wrong.take(FEW), "$shown: ${wrong.size} pixels not as over the whole")
        }
    }

    /**
     * A sample is cut with its texture where it is filled: a bubble's circle, to its edge and no further, and a run
     * of a line, which has no fill, nowhere.
     */
    @Test
    fun a_sample_is_cut_with_its_texture_where_it_is_filled() = runComposeUiTest {
        var swatch by mutableStateOf(Swatch.None)
        setContent {
            ColorPage {
                Box(
                    Modifier.size(48.dp).testTag(TEXTURE).drawBehind {
                        drawRect(OWN_TEAL)
                        drawSwatch(swatch, OWN_BROWN, line = SAMPLE, mark = SAMPLE, ground = OWN_AMBER)
                    }
                )
            }
        }
        val pattern = ChartPattern.HorizontalLines
        swatch = Swatch(patch = false, marker = ChartMarker.Circle, line = false, pattern = pattern)
        waitForIdle()
        val bubble = drawnAs(TEXTURE)
        // The circle is 160 pixels across: the lines whose rows are well inside it at its middle are cut in it.
        val cut = (0 until SIDE).filter { bubble[SIDE / 2, it].isCloseTo(OWN_AMBER) }
        assertEquals(LINES.filter { it in 24..168 }, cut, "the lines in the circle")
        assertTrue(bubble[SIDE / 2, SIDE / 2 - 4].isCloseTo(OWN_BROWN), "the circle between its lines")
        assertEquals(0, bubble.count(OWN_AMBER, within = IntRect(0, 0, 12, SIDE)), "nothing beside the circle")
        swatch = Swatch(patch = false, pattern = pattern)
        waitForIdle()
        val line = drawnAs(TEXTURE)
        assertTrue(line.count(OWN_BROWN) > 0, "no line")
        assertEquals(0, line.count(OWN_AMBER), "a line is not cut")
    }

    /**
     * Words on a fill that is cut with a texture stand on a patch of the fill's colour, which reaches a little past
     * them at their sides but no further than the fill: words wider than a narrow fill leave what is beside it as it
     * is.
     */
    @Test
    fun a_patch_under_words_reaches_no_further_than_its_fill() = runComposeUiTest {
        setContent {
            ColorPage {
                val measurer = rememberTextMeasurer()
                Box(
                    Modifier.size(48.dp).testTag(TEXTURE).drawBehind {
                        drawRect(OWN_TEAL)
                        drawRect(OWN_AMBER, NARROW.topLeft, NARROW.size)
                        val laid = measurer.measure("Wide")
                        val at = Offset(NARROW.center.x - laid.size.width / 2f, NARROW.top)
                        drawOnPatch(laid, at, OWN_BROWN, OWN_AMBER, Path().apply { addRect(NARROW) })
                    }
                )
            }
        }
        val drawn = drawnAs(TEXTURE)
        val (left, top) = NARROW.left.toInt() to NARROW.top.toInt()
        val (right, bottom) = NARROW.right.toInt() to NARROW.bottom.toInt()
        assertTrue(drawn.count(OWN_AMBER, within = IntRect(left, top, right, bottom)) > 0, "no fill")
        assertEquals(0, drawn.count(OWN_AMBER, within = IntRect(0, top, left, bottom)), "on the left")
        assertEquals(0, drawn.count(OWN_AMBER, within = IntRect(right, top, SIDE, bottom)), "on the right")
    }

    /** How much of the ink a pixel of the box is drawn in, from nought for the box's colour to one for the ink's. */
    private fun inkOf(pixel: Color): Float = (pixel.red - OWN_TEAL.red) / (OWN_AMBER.red - OWN_TEAL.red)

    /**
     * That the slanted lines of [ink] stand where they do: on the line whose x and y add up to, or differ by, a half
     * step and so many whole steps across the slant; and, where they are [alone], not on the other slant.
     */
    @Suppress("NestedBlockDepth") // Each pixel of the box, on one slant or the other.
    private fun assertSlanted(
        ink: (Int, Int) -> Boolean,
        rising: Boolean,
        alone: Boolean = true
    ) {
        val apart = STEP * sqrt(2f)
        (1..4).forEach { k ->
            val at = (k + 0.5f) * apart
            // The pixel whose middle is on the line, and one a quarter of the way to the next line.
            val y = SIDE / 2
            val x = if (rising) (at - y - 1f).roundToInt() else (at + y).roundToInt()
            val between = x + (apart / 2f).roundToInt()
            if (x in 0 until SIDE - 10) {
                assertTrue(ink(x, y), "on the line at $at, $rising: $x, $y")
                if (between < SIDE) assertTrue(!ink(between, y), "between the lines, $rising: $between, $y")
                // Along the line, ten pixels on; and where it is alone, across it.
                val along = if (rising) ink(x + 10, y - 10) else ink(x + 10, y + 10)
                assertTrue(along, "along the line, $rising")
                if (alone) {
                    val across = if (rising) ink(x + 10, y + 10) else ink(x + 10, y - 10)
                    assertTrue(!across, "across it, $rising")
                }
            }
        }
    }

    private companion object {
        const val TEXTURE = "texture"

        /** How many pixels the box is to a side, and the texture's step. */
        const val SIDE = 192
        const val STEP = 24

        /** The pixels the lines of a texture cover across them: five about each half step and whole step after. */
        val LINES = (0 until SIDE / STEP).flatMap { k -> (k * STEP + 10..k * STEP + 13).toList() }

        /**
         * A part of the box whose top and left are just before a line's middle, and whose bottom and right just past
         * another's, so that each of them cuts a line; its left is past the third zigzag's first turn.
         */
        val PART = Rect(58f, 34f, 181f, 181f)

        /** A fill narrower than the words written on it, in the middle of the box. */
        val NARROW = Rect(80f, 40f, 112f, 150f)

        /** How many pixels a sample's box is across, and so its line's width and its mark's size: 40 dp. */
        const val SAMPLE = 160f

        /** How much more or less of the ink a soft pixel of a part may have than the whole's. */
        const val SOFT = 0.4f

        /** How many of the pixels not as they should be a failure names. */
        const val FEW = 5
    }
}
