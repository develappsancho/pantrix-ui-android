package com.pantrixui.android.components

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.RadialGrid
import com.pantrixui.android.components.chart.radar.RadarSeries
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * A radar chart in pixels: its webs, their fill and their marks, its rings and its spokes, and the spoke that is
 * pointed at.
 *
 * The chart is 200dp by 140dp at four pixels to a dp, with nothing written about it unless a test says: its middle
 * is at (400, 280) and its rim 240 pixels from it. A hundred stands on the rim: the day's web has its corners at
 * (400, 40), (520, 280), (400, 520) and (280, 280), and the night's at (400, 160), (640, 280), (400, 400) and
 * (160, 280).
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class RadarChartColorsTest {
    private val first = TOLD_APART.chart[0]
    private val second = TOLD_APART.chart[1]

    /**
     * Each series is a web in the chart colour of its place: an outline through its values on the spokes, a mark on
     * each, and inside it a fifth of its colour. The fill of a web that lies over another dulls nothing of the
     * other's outline and marks.
     */
    @Test
    fun each_series_is_a_web_in_its_colour() = runComposeUiTest {
        var filled by mutableStateOf(true)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Bare(series = windWebs().map { RadarSeries(it.key, it.name, it.data, it.x, it.y, filled = filled) })
            }
        }
        val drawn = plot()
        assertEquals(800 to 560, drawn.width to drawn.height)
        assertClose(first, drawn[400, 44], "the day's mark on the north spoke, at the rim")
        assertClose(second, drawn[636, 280], "the night's on the east one")
        assertClose(first, drawn[460, 160], "the day's outline, from the north to the east")
        assertClose(second, drawn[520, 220], "the night's")
        assertClose(first.copy(alpha = 0.2f).compositeOver(COLOR_PAGE), drawn[400, 100], "inside the day's web alone")
        assertClose(COLOR_PAGE, drawn[700, 100], "nothing outside both")
        assertClose(first, drawn[500, 240], "the day's outline where the night's web lies over it")
        assertClose(first, drawn[520, 266], "and its mark there")
        filled = false
        waitForIdle()
        assertClose(COLOR_PAGE, plot()[400, 100], "a web that is not filled is its outline")
        assertClose(first, plot()[460, 160], "which is still there")
    }

    /**
     * A web of three spokes is closed, from its last corner back to its first; and a series with one value has its
     * mark there whatever it asks for, since a web through one corner has nothing else to show.
     */
    @Test
    fun a_web_of_three_spokes_is_closed_and_one_value_is_marked() = runComposeUiTest {
        var winds by mutableStateOf(listOf(Wind("North", 100, null), Wind("East", 100, null), Wind("West", 100, null)))
        setContent {
            ColorPage(colors = TOLD_APART) {
                val x: (Wind) -> Any = { it.from }
                val y: (Wind) -> Number? = { it.day }
                Bare(series = listOf(RadarSeries("day", "Day", winds, x, y, filled = false, marker = ChartMarker.None)))
            }
        }
        // Three spokes stand a third of a turn apart: the last corner is at (192, 400), and the first at (400, 40).
        assertClose(first, plot()[296, 220], "the side from the last corner back to the first")
        assertClose(COLOR_PAGE, plot()[410, 40], "and no marks, as the series asks")
        winds = listOf(Wind("North", 100, null), Wind("East", null, null), Wind("West", null, null))
        waitForIdle()
        assertClose(first, plot()[410, 40], "a value that stands alone is marked")
        winds = listOf(Wind("North", 100, null), Wind("East", 100, null), Wind("West", null, null))
        waitForIdle()
        assertClose(COLOR_PAGE, plot()[410, 40], "two values are a line, with no marks")
        assertClose(first, plot()[504, 220], "from the one to the other")
    }

    /** A value is marked as its series says, and a series that asks for no marks has none. */
    @Test
    fun a_value_is_marked_as_its_series_says() = runComposeUiTest {
        var marker by mutableStateOf(ChartMarker.Circle)
        setContent {
            ColorPage(colors = TOLD_APART) {
                val day = windWebs().first()
                val bare = RadarSeries(day.key, day.name, day.data, day.x, day.y, filled = false, marker = marker)
                Bare(series = listOf(bare))
            }
        }
        // Ten pixels west of the west corner: inside a mark thirty-two across, and outside the outline. And up and
        // to the west of it: past the rim of a circle, and inside the corner of a square of the same weight.
        assertClose(first, plot()[270, 280], "a circle on the west corner")
        assertClose(COLOR_PAGE, plot()[267, 267], "past its rim")
        marker = ChartMarker.Square
        waitForIdle()
        assertClose(first, plot()[267, 267], "inside a square's corner")
        marker = ChartMarker.None
        waitForIdle()
        assertClose(COLOR_PAGE, plot()[270, 280], "no mark where the series asks for none")
        assertClose(first, plot()[340, 160], "the outline alone")
    }

    /**
     * The rings go straight from spoke to spoke unless the chart asks for round ones, and an axis of values that
     * draws no grid has none.
     */
    @Test
    fun the_rings_are_a_web_or_round() = runComposeUiTest {
        var grid by mutableStateOf(RadialGrid.Polygon)
        var values by mutableStateOf<ChartAxis?>(ChartAxis(labels = false))
        setContent { ColorPage(colors = TOLD_APART) { Bare(yAxis = values, grid = grid) } }
        val line = TOLD_APART.divider
        // In the plot's very middle the two webs lie on one another, and the least of the axis has no ring there.
        val middle = second.copy(alpha = 0.2f).compositeOver(first.copy(alpha = 0.2f).compositeOver(COLOR_PAGE))
        // Halfway from the north corner of the rim to the east one, and the rim's own point at half past one.
        assertClose(line, plot()[520, 160], "the web's edge, straight from spoke to spoke")
        assertClose(COLOR_PAGE, plot()[570, 110], "and nothing on the circle through its corners")
        assertClose(middle, plot()[400, 280], "no ring in the plot's very middle")
        grid = RadialGrid.Circle
        waitForIdle()
        assertClose(line, plot()[570, 110], "a round ring")
        assertClose(COLOR_PAGE, plot()[520, 160], "and no straight one")
        assertClose(middle, plot()[400, 280], "nor a round one in the middle")
        values = ChartAxis(labels = false, grid = false)
        waitForIdle()
        assertClose(COLOR_PAGE, plot()[570, 110], "no rings where the axis draws no grid")
        values = null
        waitForIdle()
        assertClose(COLOR_PAGE, plot()[570, 110], "nor where there is no axis")
    }

    /**
     * The marked values are written beside the first spoke, each at its ring on a plate of the tooltip's fill, a gap
     * from the spoke: clear of a mark that stands on the spoke at that value.
     */
    @Test
    fun the_marked_values_are_written_on_plates_beside_the_first_spoke() = runComposeUiTest {
        var values by mutableStateOf<ChartAxis?>(ChartAxis(labels = false, grid = false))
        setContent { ColorPage(colors = TOLD_APART) { Bare(series = windWebs().take(1), yAxis = values) } }
        val plate = TOLD_APART.surface.copy(alpha = 0.8f)
        val web = first.copy(alpha = 0.2f).compositeOver(COLOR_PAGE)
        // Thirty pixels east of the north spoke, at the ring halfway out: in the day's web, which is sixty wide
        // there on that side.
        assertClose(web, plot()[424, 160], "the web, with nothing written")
        values = ChartAxis(grid = false)
        waitForIdle()
        assertClose(plate.compositeOver(web), plot()[424, 160], "the plate of the value halfway out")
        assertClose(first, plot()[414, 40], "and the mark at the rim whole beside the plate of the rim's value")
        assertClose(plate.compositeOver(COLOR_PAGE), plot()[424, 40], "which begins a gap from the spoke")
        // The rim's plate lies on the page: three dp of it before its value and as much after, its corners round.
        val drawn = plot()
        val onThePage = plate.compositeOver(COLOR_PAGE)
        val box = assertNotNull(drawn.boundsOf(onThePage, within = IntRect(0, 0, 800, 100)), "the rim's plate")
        val ink = assertNotNull(drawn.boundsOf(TOLD_APART.textSecondary, within = box), "its value, written on it")
        assertEquals(420, box.left, "three dp before where the value begins")
        assertTrue(ink.left - box.left in 10..20 && box.right - ink.right in 10..20, "as much after it: $ink in $box")
        assertTrue(!drawn[box.left, box.top].isCloseTo(onThePage), "and its corners round")
    }

    /** The spokes' names are written about the plot, past its rim, unless their axis writes none. */
    @Test
    fun the_spokes_names_are_written_about_the_plot() = runComposeUiTest {
        var names by mutableStateOf<ChartAxis?>(ChartAxis(line = false))
        setContent { ColorPage(colors = TOLD_APART) { Bare(series = windWebs().take(1), xAxis = names) } }
        val ink = TOLD_APART.textSecondary
        val north = assertNotNull(plot().boundsOf(ink, within = IntRect(300, 0, 500, 140)), "the first, over the plot")
        val east = assertNotNull(plot().boundsOf(ink, within = IntRect(400, 200, 800, 360)), "the second, beside it")
        assertTrue(abs((north.left + north.right) / 2 - 400) <= 6, "its middle over the first spoke: $north")
        assertTrue(east.left > 400 && abs((east.top + east.bottom) / 2 - 280) <= 16, "at its spoke's height: $east")
        names = ChartAxis(labels = false, line = false)
        waitForIdle()
        assertTrue(!plot().shows(ink), "no names where the axis writes none")
    }

    /** A ring of a plot of three spokes is a triangle, as straight from spoke to spoke as any. */
    @Test
    fun a_ring_of_three_spokes_is_a_triangle() = runComposeUiTest {
        val three = listOf(Wind("North", 50, null), Wind("East", 50, null), Wind("West", 50, null))
        setContent {
            ColorPage(colors = TOLD_APART) { Bare(series = windWebs(three).take(1), yAxis = ChartAxis(labels = false)) }
        }
        // The rim's side from the north corner to the next, a third of a turn on, and the rim's own point between.
        assertClose(TOLD_APART.divider, plot()[504, 220], "straight from spoke to spoke")
        assertClose(COLOR_PAGE, plot()[607, 160], "and not round")
    }

    /** A series' outline is drawn whole, or in dashes where the series asks for them. */
    @Test
    fun an_outline_is_drawn_in_dashes_where_the_series_asks() = runComposeUiTest {
        var dash by mutableStateOf(ChartDash.Solid)
        setContent {
            ColorPage(colors = TOLD_APART) {
                val day = RadarSeries(
                    key = "day",
                    name = "Day",
                    data = FOUR_WINDS,
                    x = { it.from },
                    y = { it.day },
                    filled = false,
                    marker = ChartMarker.None,
                    dash = dash
                )
                Bare(series = listOf(day))
            }
        }

        // Along the side from the north corner to the east one, a pixel in every four.
        fun along(): List<Color> = plot().let { drawn -> (60..260 step 4).map { y -> drawn[400 + (y - 40) / 2, y] } }
        assertTrue(along().all { it.isCloseTo(first) }, "a whole line")
        dash = ChartDash.Dashed
        waitForIdle()
        assertTrue(along().any { it.isCloseTo(first) } && along().any { it.isCloseTo(COLOR_PAGE) }, "dashes and gaps")
    }

    /** The spokes are drawn from the middle to the rim unless their axis says otherwise. */
    @Test
    fun the_spokes_are_drawn_to_the_rim() = runComposeUiTest {
        var spokes by mutableStateOf<ChartAxis?>(ChartAxis(labels = false))
        setContent { ColorPage(colors = TOLD_APART) { Bare(series = windWebs().take(1), xAxis = spokes) } }
        val line = TOLD_APART.divider
        // The west spoke past the day's corner on it, which is halfway out.
        assertClose(line, plot()[220, 280], "the west spoke, out to the rim")
        assertClose(COLOR_PAGE, plot()[220, 270], "and nothing beside it")
        spokes = ChartAxis(labels = false, line = false)
        waitForIdle()
        assertClose(COLOR_PAGE, plot()[220, 280], "no spokes where the axis draws no line")
        spokes = null
        waitForIdle()
        assertClose(COLOR_PAGE, plot()[220, 280], "nor where there is no axis")
    }

    /**
     * The spoke that is pointed at is drawn over the webs from the middle to the rim, and each value on it has a
     * larger mark with a soft ring about it; a tooltip that asks for no line has the marks alone.
     */
    @Test
    fun the_spoke_that_is_pointed_at_is_marked() = runComposeUiTest {
        val state = ChartState()
        var tooltip by mutableStateOf<ChartTooltip?>(null)
        setContent { ColorPage(colors = TOLD_APART) { Bare(tooltip = tooltip, state = state) } }
        assertClose(COLOR_PAGE, plot()[418, 40], "past the mark of a value at rest")
        state.selection = ChartSelection("North")
        waitForIdle()
        val line = TOLD_APART.borderHover
        val pointed = plot()
        assertClose(line, pointed[400, 100], "the spoke, over the day's web")
        assertClose(line, pointed[400, 230], "down to the middle")
        assertClose(first, pointed[418, 40], "the day's mark, ten dp across now")
        assertClose(second, pointed[418, 160], "and the night's")
        assertClose(first.copy(alpha = 0.24f).compositeOver(COLOR_PAGE), pointed[428, 22], "the ring about the day's")
        // Eighteen pixels east of the day's corner on the east spoke: past a mark at rest, inside a larger one.
        assertClose(first, pointed[520, 266], "the marks on the other spokes as they were")
        assertClose(second.copy(alpha = 0.2f).compositeOver(COLOR_PAGE), pointed[538, 280], "no larger")
        state.selection = ChartSelection("North", "night")
        waitForIdle()
        assertClose(second, plot()[418, 160], "the mark of the one series where one is pointed at")
        assertClose(COLOR_PAGE, plot()[418, 40], "and not the other's")
        state.selection = ChartSelection("North")
        waitForIdle()
        // With a tooltip that asks for no line: the card stands under the plot's middle, clear of the spoke.
        tooltip = ChartTooltip(crosshair = false)
        waitForIdle()
        assertClose(first.copy(alpha = 0.2f).compositeOver(COLOR_PAGE), plot()[400, 100], "no line through the web")
        assertClose(first, plot()[418, 40], "and the larger mark still")
    }

    /** A chart whose lines have no width draws none: no rings, no spokes, and no line on the spoke pointed at. */
    @Test
    fun lines_of_no_width_are_not_drawn() = runComposeUiTest {
        val state = ChartState().also { it.selection = ChartSelection("North") }
        var style by mutableStateOf<ChartStyle?>(null)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Webs(
                    series = windWebs().take(1),
                    modifier = Modifier.height(140.dp),
                    width = 200.dp,
                    xAxis = ChartAxis(labels = false),
                    yAxis = ChartAxis(labels = false),
                    legend = null,
                    tooltip = null,
                    state = state,
                    style = style
                )
            }
        }
        val web = first.copy(alpha = 0.2f).compositeOver(COLOR_PAGE)
        assertClose(TOLD_APART.borderHover, plot()[400, 100], "the line on the spoke that is pointed at")
        assertClose(TOLD_APART.divider, plot()[220, 280], "a spoke")
        assertClose(TOLD_APART.divider, plot()[520, 160], "a ring")
        // A line a pixel wide is drawn, thin as it is: half of it in the pixel to either side of where it runs. The
        // north spoke has the line of the spoke pointed at over its own, and the south spoke its own alone.
        style = ChartStyle(gridWidth = 0.25.dp)
        waitForIdle()
        assertTrue(listOf(279, 280).all { !plot()[220, it].isCloseTo(COLOR_PAGE) }, "a spoke, a pixel wide")
        assertTrue(!plot()[400, 460].isCloseTo(web), "and another, through the web")
        assertTrue(!plot()[400, 100].isCloseTo(plot()[400, 460]), "the line on the spoke that is pointed at over it")
        style = ChartStyle(gridWidth = 0.dp)
        waitForIdle()
        // A line of no width is a hair's on a canvas: a pixel to either side of where each ran shows none.
        listOf(399, 400).forEach { x -> assertClose(web, plot()[x, 100], "no line on the spoke, at $x") }
        listOf(279, 280).forEach { y -> assertClose(COLOR_PAGE, plot()[220, y], "no spoke, at $y") }
        listOf(519, 520, 521).forEach { x -> assertClose(COLOR_PAGE, plot()[x, 160], "no ring, at $x") }
    }

    /**
     * The webs come in from the plot's middle, their marks growing with them: nothing of them in the first frame,
     * and whole once the chart is in.
     */
    @Test
    fun the_webs_come_in_from_the_middle() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent { ColorPage(motion = PantrixMotion(), colors = TOLD_APART) { Bare(series = windWebs().take(1)) } }
        advanceTimeByFrame()
        assertTrue(!plot().shows(first), "nothing of the web in the first frame, nor of its marks")
        advanceTimeBy(COMING_IN / 10)
        assertClose(COLOR_PAGE, plot()[400, 44], "nothing at the rim partway in")
        val part = assertNotNull(plot().boundsOf(first), "but the web is on its way")
        // Whole, the day's web is 240 pixels across and 480 down, and a mark thirty-two: all of it is as much
        // smaller as the chart has still to come in, the marks with the web.
        val shown = part.width / 272f
        assertTrue(shown in 0.1f..0.9f, "partway in: $part")
        assertTrue(abs(part.height - 512f * shown) <= 4f, "the marks as much smaller as the web: $part")
        advanceTimeBy(COMING_IN)
        assertClose(first, plot()[400, 44], "at the rim once the chart is in")
    }

    /** The larger marks on the spoke that is pointed at grow with the web as the chart comes in. */
    @Test
    fun the_marks_on_the_spoke_pointed_at_grow_with_the_chart() = runComposeUiTest {
        mainClock.autoAdvance = false
        val state = ChartState().also { it.selection = ChartSelection("North") }
        setContent {
            ColorPage(motion = PantrixMotion(), colors = TOLD_APART) {
                Bare(series = windWebs().take(1), state = state)
            }
        }
        advanceTimeByFrame()
        advanceTimeBy(COMING_IN / 10)
        val part = assertNotNull(plot().boundsOf(first), "the web on its way")
        // Whole, the web is 240 pixels across with half a mark of thirty-two at each side; and from the top of
        // the larger mark on its north corner, forty across, to the foot of the mark on its south one it is 516.
        val shown = part.width / 272f
        assertTrue(shown in 0.1f..0.9f, "partway in: $part")
        assertTrue(abs(part.height - 516f * shown) <= 4f, "the larger mark as much smaller as the web: $part")
    }

    /** The tests' chart with nothing written about it, 200dp by 140dp. */
    @Composable
    private fun Bare(
        series: List<RadarSeries<*>> = windWebs(),
        xAxis: ChartAxis? = null,
        yAxis: ChartAxis? = null,
        grid: RadialGrid = RadialGrid.Polygon,
        tooltip: ChartTooltip? = null,
        state: ChartState = ChartState()
    ) {
        Webs(
            series = series,
            modifier = Modifier.height(140.dp),
            width = 200.dp,
            xAxis = xAxis,
            yAxis = yAxis,
            grid = grid,
            legend = null,
            tooltip = tooltip,
            state = state
        )
    }

    private fun ComposeUiTest.plot(): PixelMap = drawnAs(RADAR_PLOT)

    private companion object {
        /** Long enough for a chart to have come in. */
        const val COMING_IN = 1000L
    }
}
