package com.pantrixui.android.components

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.RadialGrid
import com.pantrixui.android.components.chart.common.flatSlice
import com.pantrixui.android.components.chart.polar.PolarSeries
import com.pantrixui.android.components.chart.radar.RadarSeries
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The outline of a slice of a ring whose rings are straight from one side of its sector to the next. */
@RunWith(RobolectricTestRunner::class)
class FlatSliceTest {
    /** [actual] is [expected], each of its sides within [hair] of it. */
    private fun assertNear(
        expected: Rect,
        actual: Rect,
        hair: Float = 0.05f
    ) {
        val sides = listOf(expected.left - actual.left, expected.top - actual.top) +
            listOf(expected.right - actual.right, expected.bottom - actual.bottom)
        assertTrue(sides.all { abs(it) <= hair }, "$actual, not $expected")
    }

    /**
     * The first half of a quarter's sector, from the middle out to a hundred, ends straight on the web's line: a
     * hundred out at twelve o'clock, where the line meets the sector's side, and seventy-one at forty-five degrees,
     * the line's middle. The whole quarter is a triangle. From a ring at fifty, the slice's inner end lies on that
     * ring's line as its outer end does on its own.
     */
    @Test
    fun a_slice_of_a_web_ends_straight_on_its_rings() {
        val middle = Offset(0f, 0f)
        assertNear(Rect(0f, -100f, 50f, 0f), flatSlice(middle, 0f, 100f, 0f, 45f, 0f, 0f..90f).getBounds())
        assertNear(Rect(0f, -100f, 100f, 0f), flatSlice(middle, 0f, 100f, 0f, 90f, 0f, 0f..90f).getBounds())
        assertNear(Rect(0f, -100f, 50f, -25f), flatSlice(middle, 50f, 100f, 0f, 45f, 0f, 0f..90f).getBounds())
        // The second half, from the line's middle to the sector's other side, and back to the middle.
        assertNear(Rect(0f, -50f, 100f, 0f), flatSlice(middle, 0f, 100f, 45f, 45f, 0f, 0f..90f).getBounds())
    }

    /**
     * Half a gap of ten is kept free along each of the slice's sides, and from the middle its two sides meet in a
     * point, five off each of them: thirteen out along the slice's middle.
     */
    @Test
    fun a_slice_keeps_half_a_gap_along_each_side() {
        val bounds = flatSlice(Offset(0f, 0f), 0f, 100f, 0f, 45f, 10f, 0f..90f).getBounds()
        assertNear(Rect(4.77f, -95.23f, 46.46f, -12.07f), bounds, hair = 0.1f)
    }

    /**
     * Wherever a slice stands in its sector, each of its corners lies on its ring's line, a half gap in from its
     * side: a slice off the sector's middle, and one from a ring with a gap. A slice too thin for its gap keeps half
     * its own width at the rim, and its sides meet fifty out.
     */
    @Test
    fun a_slice_s_corners_lie_on_its_rings_lines_wherever_it_stands() {
        val middle = Offset(0f, 0f)
        val off = flatSlice(middle, 50f, 100f, 10f, 30f, 0f, 0f..90f).getBounds()
        assertNear(Rect(7.49f, -85.01f, 45.63f, -27.19f), off, hair = 0.1f)
        val gapped = flatSlice(middle, 50f, 100f, 0f, 45f, 10f, 0f..90f).getBounds()
        assertNear(Rect(4.57f, -95.23f, 46.46f, -28.57f), gapped, hair = 0.1f)
        val thin = flatSlice(middle, 0f, 100f, 0f, 10f, 20f, 0f..90f).getBounds()
        assertNear(Rect(4.18f, -95.82f, 11.08f, -49.81f), thin, hair = 0.1f)
    }

    /** A slice of no sweep, or out to nothing, has no outline; one of half a degree, or half a pixel out, has. */
    @Test
    fun a_slice_of_nothing_has_no_outline() {
        assertTrue(flatSlice(Offset(0f, 0f), 0f, 100f, 0f, 0f, 0f, 0f..90f).isEmpty)
        assertTrue(flatSlice(Offset(0f, 0f), 0f, 0f, 0f, 45f, 0f, 0f..90f).isEmpty)
        assertNear(Rect(0f, -100f, 0.87f, 0f), flatSlice(Offset(0f, 0f), 0f, 100f, 0f, 0.5f, 0f, 0f..90f).getBounds())
        assertNear(Rect(0f, -0.5f, 0.25f, 0f), flatSlice(Offset(0f, 0f), 0f, 0.5f, 0f, 45f, 0f, 0f..90f).getBounds())
    }
}

/**
 * A polar chart's web and a round chart's fill in pixels. The charts are 200dp by 140dp at four pixels to a dp, with
 * nothing written about them: the middle at (400, 280) and the rim 240 pixels from it. In the polar chart the
 * north has the first quarter of the turn: the day's bar, out to the rim, its first half, and the night's, halfway
 * out, its second. On a web of four sectors, a ring meets the sectors' sides as far out as its value stands, and is
 * nearest the middle halfway between them: seventy-one in a hundred.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class RadialOptionsColorsTest {
    private val first = TOLD_APART.chart[0]
    private val second = TOLD_APART.chart[1]

    /**
     * On a web, a bar ends straight on the line of the ring its value reaches: a point that a round bar reaches,
     * past that line, is no bar's. The bars still start from the middle and reach the rim at the sectors' sides.
     */
    @Test
    fun on_a_web_a_bar_ends_straight_on_its_ring() = runComposeUiTest {
        var grid by mutableStateOf(RadialGrid.Circle)
        setContent { ColorPage(colors = TOLD_APART) { Bare(grid = grid) } }
        assertClose(first, at(22.5f, 220f), "round: the day's bar, near the rim")
        assertClose(second, at(67.5f, 100f), "the night's, near its end")
        grid = RadialGrid.Polygon
        waitForIdle()
        assertClose(COLOR_PAGE, at(22.5f, 220f), "a web: past the rim's line")
        assertClose(first, at(22.5f, 150f), "inside it")
        assertClose(first, at(4f, 215f), "near the rim at the sector's side")
        assertClose(COLOR_PAGE, at(67.5f, 100f), "past the night's line")
        assertClose(second, at(67.5f, 80f), "inside it")
    }

    /** With a hole, a bar on a web starts on the line of the hole's ring: nearer the middle than a round one. */
    @Test
    fun on_a_web_a_bar_starts_on_the_hole_s_line() = runComposeUiTest {
        var grid by mutableStateOf(RadialGrid.Circle)
        setContent { ColorPage(colors = TOLD_APART) { Bare(grid = grid, hole = 0.5f) } }
        assertClose(COLOR_PAGE, at(22.5f, 105f), "round: in the hole")
        grid = RadialGrid.Polygon
        waitForIdle()
        assertClose(first, at(22.5f, 105f), "a web: past the hole's line")
        assertClose(COLOR_PAGE, at(22.5f, 85f), "and not before it")
    }

    /**
     * A chart of two sectors has no web to draw: its rings and its bars are round either way. Three sectors make a
     * web, a triangle whose line is half the rim's distance from the middle halfway along a side.
     */
    @Test
    fun a_chart_of_two_sectors_is_round_either_way() = runComposeUiTest {
        var winds by mutableStateOf(FOUR_WINDS.take(2))
        setContent { ColorPage(colors = TOLD_APART) { Bare(series = windBars(winds), grid = RadialGrid.Polygon) } }
        assertClose(first, at(45f, 225f), "the day's bar, out to the rim halfway along its slot")
        winds = FOUR_WINDS.take(3)
        waitForIdle()
        assertClose(COLOR_PAGE, at(30f, 200f), "three: past the web's line, a hundred and thirty-nine out there")
        assertClose(first, at(30f, 120f), "and inside it")
    }

    /** On a web, the sector that is pointed at is shaded out to the rim's line, and no further. */
    @Test
    fun on_a_web_the_sector_pointed_at_is_shaded_to_the_rim_s_line() = runComposeUiTest {
        val state = ChartState().also { it.selection = ChartSelection("East") }
        val shade = TOLD_APART.borderHover.copy(alpha = 0.16f).compositeOver(COLOR_PAGE)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Bare(series = windBars(NO_EAST).take(1), grid = RadialGrid.Polygon, state = state)
            }
        }
        waitForIdle()
        assertClose(shade, at(135f, 150f), "inside the rim's line")
        assertClose(COLOR_PAGE, at(135f, 220f), "past it")
    }

    /**
     * A series of bars filled with a share of its colour lets what is behind them show; a web's fill has the
     * share its series says, a fifth unless it says.
     */
    @Test
    fun a_series_is_filled_with_the_share_it_says() = runComposeUiTest {
        var bars by mutableStateOf(1f)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Bare(series = windBars().map { PolarSeries(it.key, it.name, it.data, it.x, it.y, fillAlpha = bars) })
            }
        }
        assertClose(first, at(22.5f, 150f), "whole by default")
        bars = 0.5f
        waitForIdle()
        assertClose(first.copy(alpha = 0.5f).compositeOver(COLOR_PAGE), at(22.5f, 150f), "half")
    }

    /**
     * A radar's pointer points at the nearest spoke where the web is drawn: on rings of a web, past its rim's line
     * and the room the rim leaves a pointer, it points at nothing, as a round rim would still reach it.
     */
    @Test
    fun a_radar_s_pointer_points_where_its_web_is_drawn() = runComposeUiTest {
        val state = ChartState()
        var grid by mutableStateOf(RadialGrid.Circle)
        setContent {
            ColorPage {
                Webs(
                    modifier = Modifier.height(140.dp),
                    width = 200.dp,
                    xAxis = null,
                    yAxis = null,
                    grid = grid,
                    legend = null,
                    tooltip = null,
                    state = state
                )
            }
        }

        fun pointAt(far: Float): ChartSelection? {
            onNodeWithTag(RADAR_PLOT).performMouseInput { moveTo(aboutTheMiddle(RADAR_PLOT, 40f, far)) }
            waitForIdle()
            return state.selection
        }
        assertEquals(ChartSelection("North"), pointAt(230f), "round: the nearest spoke, inside the rim")
        grid = RadialGrid.Polygon
        waitForIdle()
        onNodeWithTag(RADAR_PLOT).performMouseInput { exit() }
        waitForIdle()
        // At forty degrees the rim's line is a hundred and seventy out.
        assertNull(pointAt(230f), "a web: past the rim's line and its room")
        assertEquals(ChartSelection("North"), pointAt(200f), "within its room")
    }

    /** A web filled with a share of its colour that it names has that share, over the page. */
    @Test
    fun a_web_is_filled_with_the_share_it_says() = runComposeUiTest {
        var fill by mutableStateOf(0.2f)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Webs(
                    series = windWebs().map { RadarSeries(it.key, it.name, it.data, it.x, it.y, fillAlpha = fill) },
                    modifier = Modifier.height(140.dp),
                    width = 200.dp,
                    xAxis = null,
                    yAxis = null,
                    legend = null,
                    tooltip = null
                )
            }
        }

        fun web(): PixelMap = drawnAs(RADAR_PLOT)
        assertClose(first.copy(alpha = 0.2f).compositeOver(COLOR_PAGE), web()[400, 100], "a fifth")
        fill = 0.6f
        waitForIdle()
        assertClose(first.copy(alpha = 0.6f).compositeOver(COLOR_PAGE), web()[400, 100], "three fifths")
    }

    /**
     * On a web, a pointer points at the plot where the plot is drawn: past the rim's straight line and the room the
     * rim leaves a pointer, it points at nothing, though a round rim would reach it; and past the hole's straight
     * line it points at its sector, though a round hole would still hold it.
     */
    @Test
    fun on_a_web_a_pointer_points_where_the_web_is_drawn() = runComposeUiTest {
        val state = ChartState()
        var grid by mutableStateOf(RadialGrid.Circle)
        var winds by mutableStateOf(FOUR_WINDS)
        setContent {
            ColorPage {
                Bare(series = windBars(winds), grid = grid, hole = 0.5f, state = state)
            }
        }

        fun pointAt(
            turn: Float,
            far: Float
        ): ChartSelection? {
            onNodeWithTag(POLAR_PLOT).performMouseInput { moveTo(aboutTheMiddle(POLAR_PLOT, turn, far)) }
            waitForIdle()
            return state.selection
        }
        assertEquals(ChartSelection("North"), pointAt(45f, 230f), "round: inside the rim")
        assertNull(pointAt(45f, 100f), "and in the hole")
        grid = RadialGrid.Polygon
        waitForIdle()
        // Halfway between two spokes the rim's line is a hundred and seventy out, and the hole's eighty-five.
        assertNull(pointAt(45f, 230f), "a web: past the rim's line and its room")
        assertEquals(ChartSelection("North"), pointAt(45f, 175f), "within the room past the line")
        assertEquals(ChartSelection("North"), pointAt(45f, 100f), "past the hole's line")
        assertNull(pointAt(45f, 80f), "but not before it")
        // Three sectors make a web too: halfway along the first, its rim's line is a hundred and twenty out.
        winds = FOUR_WINDS.take(3)
        waitForIdle()
        assertNull(pointAt(60f, 200f), "three: past the rim's line and its room")
        assertEquals(ChartSelection("North"), pointAt(60f, 150f), "within them")
    }

    /**
     * On a web, of the bars of a stack the pointer points at the one it is on as the bars are drawn, their ends on
     * the web's lines: a hundred by day and fifty on it by night, of an axis to a hundred and fifty. A hundred and
     * forty out at twenty-two and a half degrees is past the day's straight end, on the night's bar, though a round
     * end would still be the day's.
     */
    @Test
    fun on_a_web_a_pointer_points_at_the_bar_it_is_on_as_drawn() = runComposeUiTest {
        val state = ChartState()
        var grid by mutableStateOf(RadialGrid.Circle)
        setContent {
            ColorPage {
                val apart = ChartTooltip(shared = false)
                Bare(series = windBars(stack = "all"), grid = grid, state = state, tooltip = apart)
            }
        }

        fun pointAt(): ChartSelection? {
            onNodeWithTag(POLAR_PLOT).performMouseInput { moveTo(aboutTheMiddle(POLAR_PLOT, 22.5f, 140f)) }
            waitForIdle()
            return state.selection
        }
        assertEquals(ChartSelection("North", "day"), pointAt(), "round: the day's bar")
        grid = RadialGrid.Polygon
        waitForIdle()
        onNodeWithTag(POLAR_PLOT).performMouseInput { exit() }
        waitForIdle()
        assertEquals(ChartSelection("North", "night"), pointAt(), "a web: the night's")
    }

    /** What the polar chart draws at [turn] degrees from twelve o'clock, [far] pixels from its middle. */
    private fun ComposeUiTest.at(
        turn: Float,
        far: Float
    ): Color {
        val point = aboutTheMiddle(POLAR_PLOT, turn, far)
        return drawnAs(POLAR_PLOT)[point.x.roundToInt(), point.y.roundToInt()]
    }

    /** The tests' polar chart, 200dp by 140dp, with nothing written about it. */
    @Composable
    private fun Bare(
        series: List<PolarSeries<*>> = windBars(),
        grid: RadialGrid = RadialGrid.Circle,
        hole: Float = 0f,
        state: ChartState = ChartState(),
        tooltip: ChartTooltip? = null
    ) {
        Rose(
            series = series,
            modifier = Modifier.height(140.dp),
            width = 200.dp,
            hole = hole,
            xAxis = null,
            yAxis = null,
            grid = grid,
            legend = null,
            tooltip = tooltip,
            state = state
        )
    }

    private companion object {
        /** Winds with none from the east: the east's sector is free. */
        val NO_EAST = listOf(
            Wind("North", day = 100, night = null),
            Wind("East", day = null, night = null),
            Wind("South", day = 10, night = null),
            Wind("West", day = 10, night = null)
        )
    }
}

/** A series' fill is from none of its colour to all of it, and is part of what the series is. */
@RunWith(RobolectricTestRunner::class)
class RadialFillTest {
    private val x = { wind: Wind -> wind.from }
    private val y = { wind: Wind -> wind.day }

    private fun web(fill: Float = 0.2f): RadarSeries<Wind> = RadarSeries("a", "A", FOUR_WINDS, x, y, fillAlpha = fill)

    private fun bars(fill: Float = 1f): PolarSeries<Wind> = PolarSeries("a", "A", FOUR_WINDS, x, y, fillAlpha = fill)

    @Test
    fun a_fill_is_a_share_of_the_colour() {
        assertFailsWith<IllegalArgumentException> { web(1.5f) }
        assertFailsWith<IllegalArgumentException> { web(-0.1f) }
        assertFailsWith<IllegalArgumentException> { bars(-0.1f) }
        assertFailsWith<IllegalArgumentException> { bars(1.01f) }
        assertEquals(web(0.5f), web(0.5f))
        assertNotEquals(web(), web(0.5f))
        assertNotEquals(bars(), bars(0.5f))
        val plain = RadarSeries("a", "A", FOUR_WINDS, x, y) to PolarSeries("a", "A", FOUR_WINDS, x, y)
        assertEquals(0.2f to 1f, plain.first.fillAlpha to plain.second.fillAlpha, "a fifth, and all of it")
        assertEquals(web(0f).fillAlpha to bars(0f).fillAlpha, 0f to 0f, "none is a share too")
    }
}
