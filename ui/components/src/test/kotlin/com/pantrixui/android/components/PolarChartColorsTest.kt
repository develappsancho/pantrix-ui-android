package com.pantrixui.android.components

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.polar.PolarSeries
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A polar chart in pixels: its bars side by side and on one another, its hole, the gap between two bars, the
 * sector that is pointed at and the values written over the bars.
 *
 * The chart is 200dp by 140dp at four pixels to a dp, with nothing written about it unless a test says: its middle
 * is at (400, 280) and its rim 240 pixels from it. The north has the first quarter of the turn, from twelve
 * o'clock on: the day's bar its first half and the night's its second.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PolarChartColorsTest {
    private val first = TOLD_APART.chart[0]
    private val second = TOLD_APART.chart[1]

    /**
     * The bars of two series stand side by side in a sector, each in its series' colour, as long from the middle
     * out as its value is of the axis.
     */
    @Test
    fun the_bars_of_a_sector_stand_side_by_side() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Bare() } }
        val drawn = plot()
        assertEquals(800 to 560, drawn.width to drawn.height)
        // At twenty-two and a half degrees, and at sixty-seven and a half: the middles of the north's two bars.
        assertClose(first, drawn[476, 95], "the day's bar, out to the rim")
        assertClose(first, drawn[415, 243], "from the middle")
        assertClose(second, drawn[492, 242], "the night's bar, halfway out")
        assertClose(COLOR_PAGE, drawn[585, 203], "and no further")
        // To the east the day is halfway out and the night at the rim.
        assertClose(COLOR_PAGE, drawn[585, 357], "past the day's bar to the east")
        assertClose(second, drawn[476, 465], "the night's, out to the rim")
    }

    /** The series of a stack share one bar in a sector, each further out than the one before it. */
    @Test
    fun the_series_of_a_stack_share_a_bar() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Bare(series = windBars(stack = "all")) } }
        val drawn = plot()
        // A hundred and fifty of an axis to a hundred and fifty: the day out to 160 pixels, the night on to the rim.
        assertClose(first, drawn[442, 238], "the day's part, at sixty pixels along the sector's middle")
        assertClose(first, drawn[410, 220], "which has all of the sector's sweep")
        assertClose(first, drawn[506, 174], "and goes out to a hundred and sixty")
        assertClose(second, drawn[520, 160], "the night's part from there")
        assertClose(second, drawn[541, 139], "out to the rim")
    }

    /** A hole leaves the plot's middle free, and the bars start at its edge. */
    @Test
    fun the_bars_start_at_the_hole_s_edge() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Bare(hole = 0.5f) } }
        val drawn = plot()
        assertClose(COLOR_PAGE, drawn[400, 280], "the middle")
        assertClose(COLOR_PAGE, drawn[438, 188], "inside the hole, in the day's part")
        assertClose(first, drawn[476, 95], "the day's bar past it, to the rim")
        // Fifty of a hundred is halfway from the hole's edge to the rim: 180 pixels out.
        assertClose(second, drawn[539, 223], "the night's, at a hundred and fifty")
        assertClose(COLOR_PAGE, drawn[585, 203], "and not at two hundred")
    }

    /** Two bars that stand side by side are a gap apart, as wide as the style says. */
    @Test
    fun two_bars_are_a_gap_apart() = runComposeUiTest {
        var style by mutableStateOf<ChartStyle?>(null)
        setContent { ColorPage(colors = TOLD_APART) { Bare(style = style) } }
        // On the line between the north's two bars, a hundred pixels out.
        assertClose(COLOR_PAGE, plot()[470, 209], "two dp of the page between two bars")
        style = ChartStyle(sliceGap = 0.dp)
        waitForIdle()
        assertTrue(!plot()[470, 209].isCloseTo(COLOR_PAGE), "and none where the style has no gap")
    }

    /**
     * The sector that is pointed at is shaded behind its bars, from the middle to the rim; a tooltip that asks for
     * no mark has none.
     */
    @Test
    fun the_sector_that_is_pointed_at_is_shaded() = runComposeUiTest {
        val state = ChartState()
        var tooltip by mutableStateOf<ChartTooltip?>(null)
        setContent { ColorPage(colors = TOLD_APART) { Bare(tooltip = tooltip, state = state) } }
        assertClose(COLOR_PAGE, plot()[585, 203], "no shade where nothing is pointed at")
        state.selection = ChartSelection("North")
        waitForIdle()
        // Past the night's bar, at sixty-seven and a half degrees and at fifty-five.
        assertClose(SHADE, plot()[585, 203], "past the night's bar, in the sector")
        assertClose(SHADE, plot()[580, 154], "out to the rim")
        assertClose(second, plot()[492, 242], "the bars over the shade")
        assertClose(COLOR_PAGE, plot()[585, 357], "and no shade in the next sector")
        // The sector's first side is the upright through the middle: the shade shows in the gap before its first bar.
        assertClose(SHADE, plot()[400, 60], "from the sector's very side")
        assertClose(COLOR_PAGE, plot()[399, 60], "and no further")
        // The card stands under the sector's heart, which is at (505, 175): clear of what is asked here.
        tooltip = ChartTooltip(crosshair = false)
        waitForIdle()
        assertClose(COLOR_PAGE, plot()[580, 154], "no shade where the tooltip asks for none")
    }

    /** Where one series is pointed at, the part of the sector that its bar has is shaded, and no more. */
    @Test
    fun the_part_of_the_one_series_pointed_at_is_shaded() = runComposeUiTest {
        val state = ChartState()
        // To the east both bars are short: the sector is free past them, in the day's half and in the night's.
        val calm = FOUR_WINDS.map { if (it.from == "East") Wind("East", day = 50, night = 50) else it }
        setContent { ColorPage(colors = TOLD_APART) { Bare(series = windBars(calm), state = state) } }
        state.selection = ChartSelection("East", "day")
        waitForIdle()
        assertClose(SHADE, plot()[585, 357], "the day's half of the sector")
        assertClose(COLOR_PAGE, plot()[476, 465], "and not the night's")
        state.selection = ChartSelection("East", "night")
        waitForIdle()
        assertClose(SHADE, plot()[476, 465], "the night's half")
        assertClose(COLOR_PAGE, plot()[585, 357], "and not the day's")
        state.selection = ChartSelection("East")
        waitForIdle()
        assertClose(SHADE, plot()[585, 357], "both where the place is pointed at")
        assertClose(SHADE, plot()[476, 465], "from side to side")
    }

    /**
     * The marked values are written over the bars, on the line between the last sector and the first, each on a
     * plate of the tooltip's fill; an axis that writes none leaves the bars as they are.
     */
    @Test
    fun the_marked_values_are_written_on_plates_over_the_bars() = runComposeUiTest {
        var values by mutableStateOf<ChartAxis?>(ChartAxis(labels = false))
        setContent { ColorPage(colors = TOLD_APART) { Bare(yAxis = values) } }
        val plate = TOLD_APART.surface.copy(alpha = 0.8f)
        // Just west of twelve o'clock, under the rim: in the west's second bar, which reaches the rim by night.
        assertClose(second, plot()[388, 60], "the night's bar to the west")
        assertTrue(!plot().shows(plate.compositeOver(second)), "no plate where no value is written")
        values = ChartAxis()
        waitForIdle()
        assertTrue(!plot()[388, 60].isCloseTo(second), "a plate over it where the rim's value is written")
        assertTrue(plot().shows(plate.compositeOver(second)), "of the tooltip's fill, over the night's bar")
        assertTrue(plot().shows(plate.compositeOver(first)), "and over the day's, on the other side of the line")
        assertClose(second, plot()[330, 100], "and the bar as it was beside the plate")
    }

    /**
     * The rings are round, as the ends of the bars are that are read against them, and an axis of values that draws
     * no grid has none.
     */
    @Test
    fun the_rings_are_round() = runComposeUiTest {
        var values by mutableStateOf<ChartAxis?>(ChartAxis(labels = false))
        setContent { ColorPage(colors = TOLD_APART) { Bare(series = windBars(NO_EAST).take(1), yAxis = values) } }
        val line = TOLD_APART.divider
        // The east has no bar: its sector shows the rings, the rim's at 240 pixels along the sector's middle and
        // the one at half the axis at 120.
        assertClose(line, plot()[569, 449], "the ring at the rim")
        assertClose(line, plot()[484, 364], "and the one halfway out")
        assertClose(COLOR_PAGE, plot()[519, 400], "none straight from one side of the sector to the other")
        values = ChartAxis(labels = false, grid = false)
        waitForIdle()
        assertClose(COLOR_PAGE, plot()[569, 449], "no rings where the axis draws no grid")
        values = null
        waitForIdle()
        assertClose(COLOR_PAGE, plot()[569, 449], "nor where there is no axis")
    }

    /** With a hole, the least of the axis has its ring at the hole's edge: what the bars start from. */
    @Test
    fun the_hole_s_edge_is_a_ring() = runComposeUiTest {
        var values by mutableStateOf<ChartAxis?>(ChartAxis(labels = false))
        setContent {
            ColorPage(colors = TOLD_APART) { Bare(series = windBars(NO_EAST).take(1), hole = 0.5f, yAxis = values) }
        }
        val line = TOLD_APART.divider
        // The east has no bar. Along its sector's middle the hole's edge is 120 pixels out, and half the axis 180.
        assertClose(line, plot()[484, 364], "the ring at the hole's edge")
        assertClose(line, plot()[527, 407], "and the next, halfway to the rim")
        assertClose(COLOR_PAGE, plot()[450, 330], "nothing in the hole")
        values = ChartAxis(labels = false, grid = false)
        waitForIdle()
        assertClose(COLOR_PAGE, plot()[484, 364], "no ring there where the axis draws no grid")
    }

    /**
     * The sides of the sectors are lines from the edge of the hole to the rim, unless the axis of the places says
     * otherwise.
     */
    @Test
    fun the_sides_of_the_sectors_are_lines_from_the_hole_to_the_rim() = runComposeUiTest {
        var places by mutableStateOf<ChartAxis?>(ChartAxis(labels = false))
        setContent {
            ColorPage(colors = TOLD_APART) { Bare(series = windBars(NO_EAST).take(1), hole = 0.5f, xAxis = places) }
        }
        val line = TOLD_APART.divider
        // The line between the north's sector and the east's, which has no bar: from (520, 280) to (640, 280).
        assertClose(line, plot()[600, 281], "the side of the east's sector")
        assertClose(line, plot()[526, 281], "from the edge of the hole")
        assertClose(COLOR_PAGE, plot()[500, 281], "and not in the hole")
        assertClose(COLOR_PAGE, plot()[600, 290], "nothing beside it")
        places = ChartAxis(labels = false, line = false)
        waitForIdle()
        assertClose(COLOR_PAGE, plot()[600, 281], "no sides where the axis draws no line")
        places = null
        waitForIdle()
        assertClose(COLOR_PAGE, plot()[600, 281], "nor where there is no axis")
    }

    /** The bars come in from the plot's middle: nothing of them at the rim until the chart is in. */
    @Test
    fun the_bars_come_in_from_the_middle() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent { ColorPage(motion = PantrixMotion(), colors = TOLD_APART) { Bare() } }
        advanceTimeByFrame()
        assertTrue(!plot().shows(first), "nothing of the bars in the first frame")
        advanceTimeBy(COMING_IN / 4)
        assertClose(COLOR_PAGE, plot()[476, 95], "not at the rim partway in")
        assertTrue(plot().shows(first), "but the bars are on their way")
        advanceTimeBy(COMING_IN)
        assertClose(first, plot()[476, 95], "at the rim once the chart is in")
    }

    /** The tests' chart with nothing written about it, 200dp by 140dp. */
    @Composable
    private fun Bare(
        series: List<PolarSeries<*>> = windBars(),
        hole: Float = 0f,
        xAxis: ChartAxis? = null,
        yAxis: ChartAxis? = null,
        tooltip: ChartTooltip? = null,
        state: ChartState = ChartState(),
        style: ChartStyle? = null
    ) {
        Rose(
            series = series,
            modifier = Modifier.height(140.dp),
            width = 200.dp,
            hole = hole,
            xAxis = xAxis,
            yAxis = yAxis,
            legend = null,
            tooltip = tooltip,
            state = state,
            style = style
        )
    }

    private fun ComposeUiTest.plot(): PixelMap = drawnAs(POLAR_PLOT)

    private companion object {
        /** Long enough for a chart to have come in. */
        const val COMING_IN = 1000L

        /** What the sector that is pointed at is shaded with, on the page. */
        val SHADE = TOLD_APART.borderHover.copy(alpha = 0.16f).compositeOver(COLOR_PAGE)

        /** Winds with none from the east, and a strong one from the north only: the east's sector is free. */
        val NO_EAST = listOf(
            Wind("North", day = 100, night = null),
            Wind("East", day = null, night = null),
            Wind("South", day = 10, night = null),
            Wind("West", day = 10, night = null)
        )
    }
}
