package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.area.PantrixAreaChart
import com.pantrixui.android.components.chart.bar.PantrixBarChart
import com.pantrixui.android.components.chart.cartesian.BarSeries
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.ChartStacking
import com.pantrixui.android.components.chart.cartesian.ChartValue
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.common.ChartFill
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * What a chart with bars draws, looked at in pixels: where a bar stands in its band and how far it goes, bars side
 * by side and on one another, the round of a bar's end, and how the place that is pointed at is marked.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartBarColorsTest {
    private val first = TOLD_APART.chart[0]
    private val second = TOLD_APART.chart[1]

    /** A series of bars with [values] at four places, in a stack or by itself. */
    private fun bars(
        key: String,
        values: List<Number?>,
        stack: String? = null
    ): ChartSeries = BarSeries(key, key, values.withIndex().toList(), { "P${it.index}" }, { it.value }, stack = stack)

    /** A chart of the tests' size on an axis from nought to four hundred, unless [yAxis] is another. */
    @Composable
    private fun Bars(
        series: List<ChartSeries>,
        yAxis: ChartAxis? = ChartAxis(min = 0.0, max = 400.0),
        tooltip: ChartTooltip? = null,
        state: ChartState = ChartState(),
        style: ChartStyle? = null
    ) {
        Visits(
            series = series,
            modifier = Modifier.height(TALL),
            width = WIDE,
            yAxis = yAxis,
            legend = null,
            tooltip = tooltip,
            state = state,
            style = style
        )
    }

    /**
     * A bar stands in the middle of its place's band, seven tenths of the band wide, and goes from nought up to its
     * value: the whole height of the plot for a value at the axis' top, and a quarter of it for a quarter.
     */
    @Test
    fun a_bar_goes_from_nought_to_its_value_in_the_middle_of_its_band() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Bars(listOf(bars("a", listOf(100, 400, 200, 300)))) } }
        val drawn = plot()
        val bands = (1..4).map { band(it) }
        val shown = bands.map { assertNotNull(drawn.boundsOf(first, within = it)) }
        shown.zip(bands).forEach { (bar, band) ->
            assertTrue(abs(bar.bottom - band.bottom) <= 1, "it stands on nought: $bar in $band")
            assertTrue(abs(bar.width - band.width * 0.7f) <= 2f, "seven tenths of its band: $bar in $band")
            assertTrue(abs(bar.left + bar.right - band.left - band.right) <= 2, "in the middle of it: $bar in $band")
        }
        assertTrue(abs(shown[1].top - bands[1].top) <= 1, "to the top for 400: ${shown[1]} in ${bands[1]}")
        val heights = shown.map { it.height.toFloat() / bands[0].height }
        listOf(0.25f, 1f, 0.5f, 0.75f).zip(heights).forEach { (share, height) ->
            assertTrue(abs(share - height) < 0.01f, "the bars are $heights of the plot")
        }
    }

    /**
     * An axis that is not drawn is still the axis the bars are set out by: as many values are marked along it as
     * have room, and the bar of the largest of them goes up to the plot's top as it does with the axis drawn.
     */
    @Test
    fun an_axis_that_is_not_drawn_still_sets_the_bars_out() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) { Bars(listOf(bars("a", listOf(100, 400, 200, 300))), yAxis = null) }
        }
        val tallest = assertNotNull(plot().boundsOf(first, within = band(2)))
        assertTrue(abs(tallest.top - band(2).top) <= 1, "to the top for 400: $tallest in ${band(2)}")
        val shortest = assertNotNull(plot().boundsOf(first, within = band(1)))
        assertTrue(abs(shortest.height * 4 - band(1).height) <= 4, "a quarter of it for 100: $shortest in ${band(1)}")
    }

    /** A bar is no wider than the style lets it be, however wide its band. */
    @Test
    fun a_bar_is_no_wider_than_its_style_lets_it_be() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                Bars(listOf(bars("a", listOf(100, 400, 200, 300))), style = ChartStyle(barMaxWidth = 10.dp))
            }
        }
        val bar = assertNotNull(plot().boundsOf(first, within = band(2)))
        assertEquals(10 * PIXELS, bar.width)
        assertTrue(abs(bar.left + bar.right - band(2).left - band(2).right) <= 2, "in the middle of its band: $bar")
    }

    /**
     * The bars of two series stand side by side at a place, the first where lines start, a gap apart; in a language
     * read from the right the first is at the right.
     */
    @Test
    fun the_bars_of_two_series_stand_side_by_side() = runComposeUiTest {
        var direction by mutableStateOf(LayoutDirection.Ltr)
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Bars(listOf(bars("a", listOf(100, 400, 200, 300)), bars("b", listOf(300, 200, 100, 400))))
                }
            }
        }

        fun pair(): Pair<IntRect, IntRect> = plot().let { drawn ->
            val one = assertNotNull(drawn.boundsOf(first, within = band(1)))
            one to assertNotNull(drawn.boundsOf(second, within = band(1)))
        }
        val (a, b) = pair()
        assertEquals(2 * PIXELS, b.left - a.right, "a gap of two dp between them: $a, $b")
        assertEquals(a.width, b.width)
        assertTrue(abs(a.left + b.right - band(1).left - band(1).right) <= 2, "the two about the middle of the band")
        assertTrue(abs(b.height - a.height * 3) <= 3, "each as tall as its value: $a for 100, $b for 300")
        direction = LayoutDirection.Rtl
        waitForIdle()
        val (fromTheRight, after) = pair()
        assertEquals(2 * PIXELS, fromTheRight.left - after.right, "the first at the right: $fromTheRight, $after")
    }

    /**
     * The bars of a stack stand on one another in one bar: the second from where the first ends, and as long as its
     * own value. The bar chart's `stacked` is such a stack.
     */
    @Test
    fun the_bars_of_a_stack_stand_on_one_another() = runComposeUiTest {
        var stacked by mutableStateOf(true)
        val rows = listOf("P0" to 100, "P1" to 50)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Box(Modifier.width(WIDE)) {
                    PantrixBarChart(
                        data = rows,
                        x = { it.first },
                        values = listOf(ChartValue("a", "A") { it.second }, ChartValue("b", "B") { it.second * 2 }),
                        modifier = Modifier.height(TALL),
                        stacking = if (stacked) ChartStacking.Normal else null,
                        yAxis = ChartAxis(min = 0.0, max = 400.0),
                        legend = null,
                        tooltip = null,
                        tagKey = "visits"
                    )
                }
            }
        }
        val drawn = plot()
        val a = assertNotNull(drawn.boundsOf(first, within = band(1, of = 2)))
        val b = assertNotNull(drawn.boundsOf(second, within = band(1, of = 2)))
        assertTrue(abs(b.bottom - a.top) <= 1, "the second from where the first ends: $a, $b")
        assertEquals(a.left to a.right, b.left to b.right, "in one bar")
        assertTrue(abs(b.height - a.height * 2) <= 2, "each as long as its own value: $a for 100, $b for 200")
        assertTrue(abs(a.bottom - band(1, of = 2).bottom) <= 1, "and the first on nought")
        stacked = false
        waitForIdle()
        val apart = plot()
        val beside = assertNotNull(apart.boundsOf(second, within = band(1, of = 2)))
        assertTrue(abs(beside.bottom - band(1, of = 2).bottom) <= 1, "side by side each stands on nought: $beside")
    }

    /**
     * A gap the style gives lets the ground part the parts of a stack: it is taken from the part that stands on
     * another, over nought and under it, so that the stack ends where it would, and a part too thin for it gives up a
     * quarter of itself at the most. A bar by itself gives up nothing.
     */
    @Test
    fun a_stack_s_parts_stand_apart_by_the_style_s_gap() = runComposeUiTest {
        var gap by mutableStateOf<Dp?>(null)
        var stack by mutableStateOf<String?>("s")
        setContent {
            ColorPage(colors = TOLD_APART) {
                Bars(
                    listOf(
                        bars("a", listOf(100, -100, 100, 0), stack = stack),
                        bars("b", listOf(200, -200, 4, 100), stack = stack)
                    ),
                    yAxis = ChartAxis(min = -400.0, max = 400.0),
                    style = gap?.let { ChartStyle(stackGap = it) }
                )
            }
        }

        fun parts(): List<Pair<IntRect?, IntRect?>> = plot().let { drawn ->
            (1..4).map { drawn.boundsOf(first, within = band(it)) to drawn.boundsOf(second, within = band(it)) }
        }
        val touching = parts()
        val (over, under) = touching.map { (a, b) -> assertNotNull(a ?: b) to assertNotNull(b) }
        assertTrue(abs(over.second.bottom - over.first.top) <= 1, "as it comes they touch: $over")
        gap = 3.dp
        waitForIdle()
        val apart = parts()
        assertEquals(touching.map { it.first }, apart.map { it.first }, "the part on nought is as it was")
        val (above, below) = apart.map { (a, b) -> assertNotNull(a ?: b) to assertNotNull(b) }
        assertEquals(3 * PIXELS, above.first.top - above.second.bottom, "over nought: $above")
        assertEquals(over.second.top, above.second.top, "the stack ends where it did")
        assertEquals(3 * PIXELS, below.second.top - below.first.bottom, "under nought: $below")
        assertEquals(under.second.bottom, below.second.bottom, "and ends where it did")
        val (whole, left) = listOf(touching, apart).map { assertNotNull(it[2].second).height }
        assertTrue(left > 0 && left >= whole * 3 / 4, "a thin part keeps the most of itself: $left of $whole")
        assertEquals(touching[3], apart[3], "a part that stands on nought gives up nothing")
        stack = null
        waitForIdle()
        val beside = parts()
        gap = null
        waitForIdle()
        assertEquals(beside, parts(), "nor do bars side by side")
    }

    /**
     * The areas of a stack stand on one another: the second line goes through the sums, and the room under it is
     * filled down to the first line and no further, so that under the first line there is its own tint alone.
     */
    @Test
    fun the_areas_of_a_stack_stand_on_one_another() = runComposeUiTest {
        var stacked by mutableStateOf(true)
        val rows = listOf("P0" to 100, "P1" to 100, "P2" to 100)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Box(Modifier.width(WIDE)) {
                    PantrixAreaChart(
                        data = rows,
                        x = { it.first },
                        values = listOf(ChartValue("a", "A") { it.second }, ChartValue("b", "B") { it.second }),
                        modifier = Modifier.height(TALL),
                        fill = ChartFill.Solid,
                        stacking = if (stacked) ChartStacking.Normal else null,
                        yAxis = ChartAxis(min = 0.0, max = 400.0, grid = false),
                        legend = null,
                        tooltip = null,
                        tagKey = "visits"
                    )
                }
            }
        }
        val drawn = plot()
        val lower = assertNotNull(drawn.boundsOf(first))
        val upper = assertNotNull(drawn.boundsOf(second))
        val foot = band(2, of = 3).bottom
        // The first line at 100 and the second at 200: twice as far from nought.
        assertTrue(abs((foot - upper.top) - 2 * (foot - lower.top)) <= 2 * PIXELS, "the lines: $lower, $upper")
        val x = (band(2, of = 3).left + band(2, of = 3).right) / 2
        val under = drawn[x, (lower.bottom + foot) / 2]
        assertClose(first.copy(alpha = TINT).compositeOver(COLOR_PAGE), under, "under the first line")
        val between = drawn[x, (upper.bottom + lower.top) / 2]
        assertClose(second.copy(alpha = TINT).compositeOver(COLOR_PAGE), between, "between the two lines")
        stacked = false
        waitForIdle()
        // Not stacked, the second line lies on the first, and its tint over the first's.
        assertNull(plot().boundsOf(first, within = IntRect(x - 2, 0, x + 2, drawn.height)), "the first line is covered")
    }

    /**
     * Left as they are, the bar chart's bars stand side by side, each on nought, and the area chart's lines go
     * through their own values: nothing is stacked that was not told to be.
     */
    @Test
    fun the_short_charts_stack_nothing_unless_they_are_told_to() = runComposeUiTest {
        var bars by mutableStateOf(true)
        val rows = listOf("P0" to 100, "P1" to 100, "P2" to 100)
        val values = listOf(
            ChartValue<Pair<String, Int>>("a", "A") { it.second },
            ChartValue<Pair<String, Int>>("b", "B") { it.second * 2 }
        )
        setContent {
            ColorPage(colors = TOLD_APART) {
                Box(Modifier.width(WIDE)) {
                    val axis = ChartAxis(min = 0.0, max = 400.0, grid = false)
                    val tall = Modifier.height(TALL)
                    val key = "visits"
                    if (bars) {
                        PantrixBarChart(rows, { it.first }, values, tall, yAxis = axis, legend = null, tagKey = key)
                    } else {
                        PantrixAreaChart(rows, { it.first }, values, tall, yAxis = axis, legend = null, tagKey = key)
                    }
                }
            }
        }
        val foot = band(1, of = 3).bottom
        val side = listOf(first, second).map { assertNotNull(plot().boundsOf(it, within = band(1, of = 3))) }
        assertTrue(side.all { abs(it.bottom - foot) <= 1 }, "each bar on nought: $side, nought at $foot")
        bars = false
        waitForIdle()
        // The first line at 100 and the second at 200, twice as far from nought: on the first it would be at 300.
        val lower = assertNotNull(plot().boundsOf(first))
        val upper = assertNotNull(plot().boundsOf(second))
        assertTrue(abs((foot - upper.top) - 2 * (foot - lower.top)) <= 2 * PIXELS, "the lines: $lower, $upper")
    }

    /** A value under nought goes down from nought, and its bar's round end is its lower one. */
    @Test
    fun a_bar_under_nought_goes_down_from_it() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                Bars(listOf(bars("a", listOf(200, -200, 400, -400))), yAxis = ChartAxis(min = -400.0, max = 400.0))
            }
        }
        val drawn = plot()
        val middle = (band(1).top + band(1).bottom) / 2
        val up = assertNotNull(drawn.boundsOf(first, within = band(1)))
        val down = assertNotNull(drawn.boundsOf(first, within = band(2)))
        assertTrue(abs(up.bottom - middle) <= 1 && abs(down.top - middle) <= 1, "both from nought: $up, $down")
        assertTrue(abs(up.height - down.height) <= 2 && abs(up.height * 4 - band(1).height) <= 6, "a quarter each")
        // The corner of a bar's round end is cut, and the corner of the end it stands on is not.
        assertFalse(drawn[up.left, up.top].isCloseTo(first), "the bar that goes up is round at its top")
        assertTrue(drawn[up.left, up.bottom - 1].isCloseTo(first), "and square on nought")
        assertFalse(drawn[down.left, down.bottom - 1].isCloseTo(first), "the bar that goes down is round at its foot")
        assertTrue(drawn[down.left, down.top].isCloseTo(first), "and square on nought")
    }

    /**
     * The end of a bar is as round as the style says, and of a stack only its end is round: where one series stands
     * on another, the lower one's end is square.
     */
    @Test
    fun only_the_end_of_a_stack_is_round() = runComposeUiTest {
        var style by mutableStateOf<ChartStyle?>(null)
        setContent {
            ColorPage(colors = TOLD_APART) {
                val under = bars("a", listOf(100, 100, 100, 100), stack = "s")
                Bars(listOf(under, bars("b", listOf(100, 0, null, 100), stack = "s")), style = style)
            }
        }

        fun corner(
            colour: Color,
            place: Int
        ): Boolean = plot().let { drawn ->
            val bar = assertNotNull(drawn.boundsOf(colour, within = band(place)))
            drawn[bar.left, bar.top].isCloseTo(colour)
        }
        assertTrue(corner(first, place = 1), "the series under another is square where the other stands on it")
        assertFalse(corner(second, place = 1), "and the one on top is round")
        // Nought on top of a bar, and nothing on top of it, leave the end of the stack to the bar.
        assertFalse(corner(first, place = 2), "with nought over it the lower bar is the stack's end")
        assertFalse(corner(first, place = 3), "with nothing over it too")
        style = ChartStyle(barRadius = 0.dp)
        waitForIdle()
        assertTrue(corner(second, place = 1), "a style with no round has square bars")
    }

    /**
     * The place that is pointed at is marked by a shade over its band, behind the bars, and by no line through it;
     * a tooltip that marks no place shades none.
     */
    @Test
    fun the_band_of_the_place_pointed_at_is_shaded() = runComposeUiTest {
        var tooltip by mutableStateOf<ChartTooltip?>(null)
        var series by mutableStateOf(listOf(bars("a", listOf(100, 100, 100, 100))))
        val state = ChartState()
        setContent { ColorPage(colors = TOLD_APART) { Bars(series, tooltip = tooltip, state = state) } }
        val shade = TOLD_APART.borderHover.copy(alpha = SHADE).compositeOver(COLOR_PAGE)

        fun shaded(place: Int): Boolean = plot().boundsOf(shade, within = band(place)) != null
        assertFalse(shaded(2), "nothing is pointed at")
        state.selection = ChartSelection("P1")
        waitForIdle()
        assertTrue(shaded(2), "the band of the place")
        assertFalse(shaded(1) || shaded(3), "and of no other")
        assertFalse(plot().shows(TOLD_APART.borderHover), "no line through a bar")
        // From edge to edge of the band, and the bar is drawn over it in its own colour.
        val over = assertNotNull(plot().boundsOf(shade, within = band(2)))
        assertTrue(abs(over.left - band(2).left) <= 1 && abs(over.right - band(2).right) <= 1, "$over in ${band(2)}")
        assertNotNull(plot().boundsOf(first, within = band(2)), "the bar over the shade")
        tooltip = ChartTooltip(crosshair = false)
        waitForIdle()
        assertFalse(shaded(2), "a tooltip that marks no place")
        // A chart of lines has points: a line through the place, and no shade.
        tooltip = null
        series = listOf(LineSeries("a", "a", listOf("P0", "P1", "P2", "P3"), x = { it }, y = { 100 }))
        waitForIdle()
        assertTrue(plot().shows(TOLD_APART.borderHover) && !plot().shows(shade), "a line for a chart of lines")
    }

    /**
     * Where the tooltip tells the series apart, the bar that is pointed at has a soft ring of its colour around it,
     * and no other bar has one.
     */
    @Test
    fun a_bar_pointed_at_by_itself_has_a_ring() = runComposeUiTest {
        val state = ChartState()
        setContent {
            ColorPage(colors = TOLD_APART) {
                Bars(
                    listOf(bars("a", listOf(100, 100, 100, 100)), bars("b", listOf(200, 200, 200, 200))),
                    tooltip = ChartTooltip(shared = false, crosshair = false),
                    state = state
                )
            }
        }
        val rings = listOf(first, second).map { it.copy(alpha = RING).compositeOver(COLOR_PAGE) }

        fun ringed(): List<Int> = plot().let { drawn -> rings.map(drawn::countOf) }
        val none = ringed()
        state.selection = ChartSelection("P1", series = "b")
        waitForIdle()
        val one = ringed()
        assertTrue(one[1] > none[1] + A_RING && one[0] <= none[0] + A_RING / 4, "none $none, the second series $one")
        // The ring is around the bar, half of a pointed value's mark out from each of its sides: five dp.
        val bar = assertNotNull(plot().boundsOf(second, within = band(2)))
        val ring = assertNotNull(plot().boundsOf(rings[1], within = band(2)))
        val out = listOf(bar.left - ring.left, ring.right - bar.right, bar.top - ring.top)
        assertTrue(out.all { abs(it - 5 * PIXELS) <= 1 }, "$ring around $bar: $out")
        // A bar that stands on nought stands on the axis: its ring stops there, over the places' names.
        assertTrue(abs(ring.bottom - bar.bottom) <= 2, "the ring under a bar that stands on the axis: $ring, $bar")
        // Pointed at together, the bars of a place have their band for a mark, and no rings.
        state.selection = ChartSelection("P1")
        waitForIdle()
        assertTrue(ringed().zip(none).all { (now, was) -> now <= was + A_RING / 4 }, "no ring: ${ringed()}, $none")
    }

    /**
     * A bar in the middle of a stack, pointed at by itself, has its ring all round: down over the bar under it too.
     * Its tooltip stands aside, at the top of the plot, over the empty end of a stack that stops low.
     */
    @Test
    fun a_bar_on_another_has_its_ring_all_round() = runComposeUiTest {
        val state = ChartState()
        setContent {
            ColorPage(colors = TOLD_APART) {
                val stack = listOf(
                    bars("a", listOf(100, 100, 100, 100), stack = "s"),
                    bars("b", listOf(60, 60, 60, 60), stack = "s")
                )
                Bars(stack, tooltip = ChartTooltip(shared = false, crosshair = false), state = state)
            }
        }
        state.selection = ChartSelection("P1", series = "b")
        waitForIdle()
        val ring = second.copy(alpha = RING).compositeOver(first)
        val on = assertNotNull(plot().boundsOf(second, within = band(2)))
        val under = assertNotNull(plot().boundsOf(ring, within = band(2)), "no ring over the bar under it")
        assertEquals(on.bottom, under.top, "from the foot of the bar that is pointed at: $under under $on")
        assertTrue(abs(under.height - 5 * PIXELS) <= 1, "five dp down over the bar under it: $under under $on")
    }

    /** A value that is not nought shows, however small beside the others: its bar is a pixel long at the least. */
    @Test
    fun the_smallest_value_still_has_a_bar() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                // Nought a third of the way up: whatever the plot's height, it is not halfway between two pixels,
                // where the smallest value would be a pixel long by the rounding alone.
                Bars(listOf(bars("a", listOf(10_000, 1, 0, -1))), yAxis = ChartAxis(min = -10_000.0, max = 20_000.0))
            }
        }
        val drawn = plot()
        // The bar of ten thousand stands on nought: its foot is where nought is.
        val nought = assertNotNull(drawn.boundsOf(first, within = band(1))).bottom
        val small = assertNotNull(drawn.boundsOf(first, within = band(2)), "a bar for one in ten thousand")
        assertEquals(1 to nought, small.height to small.bottom, "a pixel up from nought: $small")
        val under = assertNotNull(drawn.boundsOf(first, within = band(4)), "and for one under nought")
        assertEquals(1 to nought, under.height to under.top, "a pixel down from nought: $under")
        assertNull(drawn.boundsOf(first, within = band(3)), "nought has no bar")
    }

    /** A line in a chart with bars goes through the middles of the bands, from the first to the last. */
    @Test
    fun a_line_among_bars_goes_through_the_middles_of_the_bands() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                val line = LineSeries("b", "b", listOf("P0", "P1", "P2", "P3"), x = { it }, y = { 300 })
                Bars(listOf(bars("a", listOf(100, 100, 100, 100)), line))
            }
        }
        val line = assertNotNull(plot().boundsOf(second))
        val from = (band(1).left + band(1).right) / 2
        val to = (band(4).left + band(4).right) / 2
        // With the round of its two ends: half of a line two dp wide.
        assertTrue(abs(line.left - (from - PIXELS)) <= 2 && abs(line.right - (to + PIXELS)) <= 2, "$line, $from to $to")
    }

    private fun ComposeUiTest.plot(): PixelMap = drawnAs(CHART_PLOT)

    /** The band of the place [number] of [of], in the plot's pixels: its strip. */
    private fun ComposeUiTest.band(
        number: Int,
        of: Int = 4
    ): IntRect {
        check(number in 1..of)
        val plot = boundsOf(CHART_PLOT)
        val strip = boundsOf(chartPlace(number))
        return IntRect(
            left = ((strip.left - plot.left).value * PIXELS).roundToInt(),
            top = ((strip.top - plot.top).value * PIXELS).roundToInt(),
            right = ((strip.right - plot.left).value * PIXELS).roundToInt(),
            bottom = ((strip.bottom - plot.top).value * PIXELS).roundToInt()
        )
    }

    private companion object {
        /** How many pixels the colour page has to a dp. */
        const val PIXELS = 4

        /** A chart that fits the colour page, which is 240dp wide and, at four pixels to a dp, 192dp tall. */
        val WIDE = 200.dp
        val TALL = 150.dp

        /** How much of its colour a flat fill, the ring around a pointed bar and the shade of a pointed band have. */
        const val TINT = 0.16f
        const val RING = 0.24f
        const val SHADE = 0.16f

        /** Fewer pixels than the ring around a bar covers. */
        const val A_RING = 400
    }
}
