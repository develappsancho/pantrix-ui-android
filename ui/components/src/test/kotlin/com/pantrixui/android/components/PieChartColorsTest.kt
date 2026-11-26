package com.pantrixui.android.components

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.pie.PieSlice
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * What a pie draws, looked at in pixels: each slice in its colour and as much of the pie as its share, the gap
 * between two slices, the hole of a ring, the slice that stands out, what is written on the slices, a pie with
 * nothing in it, and how a pie comes in.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PieChartColorsTest {
    private val colors = TOLD_APART.chart.take(4)

    /** A pie of the tests' size with no legend, which the page's four pixels to a dp make 800 wide and 600 tall. */
    @Composable
    private fun Pie(
        slices: List<PieSlice> = FOUR_SOURCES,
        hole: Float = 0f,
        labels: ChartDataLabels? = null,
        state: ChartState = ChartState(),
        style: ChartStyle? = null,
        colors: ChartColors? = null
    ) {
        Sources(
            slices = slices,
            modifier = Modifier.height(TALL),
            width = WIDE,
            hole = hole,
            labels = labels,
            legend = null,
            tooltip = null,
            state = state,
            style = style,
            colors = colors
        )
    }

    /**
     * Each slice is drawn in the theme's chart colour for its place, and is as much of the pie as its value is of
     * the whole: a half, three tenths, fifteen hundredths and a twentieth of a disc as large as its box has room
     * for.
     */
    @Test
    fun a_slice_is_as_much_of_the_pie_as_its_share() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Pie(style = ChartStyle(sliceGap = 0.dp)) } }
        val drawn = pie()
        FOUR_MIDDLES.forEachIndexed { index, turn -> assertClose(colors[index], drawn.at(turn), "the slice $index") }
        val counts = colors.map { drawn.countOf(it) }
        val whole = counts.sum()
        // All of the disc but its soft rim and the seams between its slices, and nothing past it.
        val disc = PI * OUTER * OUTER
        assertTrue(whole <= disc && whole > disc * 0.98, "a disc $OUTER pixels in radius: $whole pixels of $disc")
        listOf(0.5f, 0.3f, 0.15f, 0.05f).zip(counts).forEach { (share, count) ->
            assertTrue(abs(count.toFloat() / whole - share) < 0.004f, "the shares are of $whole: $counts")
        }
    }

    /** The first slice starts at twelve o'clock and the others follow it clockwise, the last ending at twelve. */
    @Test
    fun the_slices_go_clockwise_from_twelve_o_clock() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Pie() } }
        val drawn = pie()
        val turns = listOf(5f, 175f, 185f, 283f, 293f, 337f, 347f, 355f)
        val expected = listOf(0, 0, 1, 1, 2, 2, 3, 3).map { colors[it] }
        turns.zip(expected).forEach { (turn, color) -> assertClose(color, drawn.at(turn, far = 0.9f), "at $turn") }
    }

    /** The pie turns the same way in a language read from the right: it is no line of text to be mirrored. */
    @Test
    fun a_pie_turns_clockwise_in_a_language_read_from_the_right() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { Pie() }
            }
        }
        val drawn = pie()
        FOUR_MIDDLES.forEachIndexed { index, turn -> assertClose(colors[index], drawn.at(turn), "the slice $index") }
    }

    /**
     * Two slices that lie side by side are a gap apart, and the gap is as wide by the rim as it is near the
     * middle: the page shows through it. A style with no gap closes it, and one with a wider gap widens it.
     */
    @Test
    fun two_slices_are_a_gap_apart_from_the_middle_to_the_rim() = runComposeUiTest {
        var style by mutableStateOf<ChartStyle?>(null)
        setContent { ColorPage(colors = TOLD_APART) { Pie(style = style) } }

        // Along the upright under the middle, where the first slice ends and the second begins.
        fun gaps(): List<Int> = pie().let { drawn -> listOf(60, 150, 260).map { drawn.pageAcross(MIDDLE_Y + it) } }
        gaps().forEach { gap -> assertTrue(gap in 7..9, "two dp of the page between them: ${gaps()}") }
        style = ChartStyle(sliceGap = 6.dp)
        waitForIdle()
        gaps().forEach { gap -> assertTrue(gap in 23..25, "six dp of the page between them: ${gaps()}") }
        style = ChartStyle(sliceGap = 0.dp)
        waitForIdle()
        assertEquals(listOf(0, 0, 0), gaps())
    }

    /**
     * The gap is kept all along a slice's two sides: by the hole of a ring as by its rim, and in a whole pie down
     * to the point its slices end in, across the level through the middle as across the upright.
     */
    @Test
    fun the_gap_is_as_wide_by_the_hole_and_by_the_point_of_a_wedge() = runComposeUiTest {
        var hole by mutableStateOf(0.5f)
        val quarters = List(4) { PieSlice("q$it", "Q$it", value = 1) }
        setContent { ColorPage(colors = TOLD_APART) { Pie(slices = quarters, hole = hole) } }
        // The hole's edge is 142 pixels from the middle: just outside it, halfway across the ring, and by the rim.
        val ring = pie()
        val byTheHole = listOf(150, 210, 270).flatMap { far ->
            listOf(ring.pageAcross(MIDDLE_Y + far), ring.pageDown(MIDDLE_X + far))
        }
        byTheHole.forEach { gap -> assertTrue(gap in 7..9, "two dp between the slices of a ring: $byTheHole") }
        hole = 0f
        waitForIdle()
        val whole = pie()
        val byThePoint = listOf(24, 60, 270).flatMap { far ->
            listOf(
                whole.pageAcross(MIDDLE_Y + far),
                whole.pageAcross(MIDDLE_Y - far),
                whole.pageDown(MIDDLE_X + far),
                whole.pageDown(MIDDLE_X - far)
            )
        }
        byThePoint.forEach { gap -> assertTrue(gap in 7..9, "two dp between the wedges of a pie: $byThePoint") }
    }

    /** A slice too thin for the gap is still drawn: it keeps half of its own width at the rim. */
    @Test
    fun a_slice_thinner_than_the_gap_is_still_drawn() = runComposeUiTest {
        val slices = listOf(PieSlice("most", "Most", value = 995), PieSlice("thin", "Thin", value = 5, OWN_PINK))
        setContent { ColorPage(colors = TOLD_APART) { Pie(slices = slices) } }
        val thin = pie().countOf(OWN_PINK)
        assertTrue(thin > A_SLIVER, "a two hundredth of the pie is a sliver of it: $thin pixels")
    }

    /** A pie of one slice is a whole disc: a slice that goes all the way round has no sides, and no gap. */
    @Test
    fun a_pie_of_one_slice_is_a_whole_disc() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Pie(slices = FOUR_SOURCES.take(1)) } }
        val drawn = pie()
        listOf(0f, 1f, 180f, 359f).forEach { turn -> assertClose(colors[0], drawn.at(turn, far = 0.9f), "at $turn") }
        assertClose(colors[0], drawn[MIDDLE_X, MIDDLE_Y], "and its middle")
        val disc = PI * OUTER * OUTER
        val whole = drawn.countOf(colors[0])
        assertTrue(whole <= disc && whole > disc * 0.99, "the whole disc: $whole pixels of $disc")
    }

    /** A whole pie's slices meet a gap short of its middle, and with no gap they meet in it. */
    @Test
    fun the_slices_of_a_whole_pie_stop_a_gap_short_of_its_middle() = runComposeUiTest {
        var style by mutableStateOf<ChartStyle?>(null)
        setContent { ColorPage(colors = TOLD_APART) { Pie(style = style) } }
        assertClose(COLOR_PAGE, pie()[MIDDLE_X, MIDDLE_Y], "the middle of a pie with gaps")
        style = ChartStyle(sliceGap = 0.dp)
        waitForIdle()
        assertFalse(pie()[MIDDLE_X + 3, MIDDLE_Y].isCloseTo(COLOR_PAGE), "the middle of a pie with none is drawn")
    }

    /**
     * A ring has a hole as much of its radius as it is told: what is behind the pie shows in it, and the slices
     * begin at its edge.
     */
    @Test
    fun the_hole_of_a_ring_shows_what_is_behind_it() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Pie(hole = 0.5f) } }
        val drawn = pie()
        assertClose(COLOR_PAGE, drawn[MIDDLE_X, MIDDLE_Y], "the middle of the hole")
        assertClose(COLOR_PAGE, drawn.at(FOUR_MIDDLES[0], far = 0.45f), "just inside the hole's edge")
        assertClose(colors[0], drawn.at(FOUR_MIDDLES[0], far = 0.55f), "just outside it")
        assertClose(colors[1], drawn.at(FOUR_MIDDLES[1], far = 0.55f), "and round the ring")
        // The first slice's own edge of the hole, along the level through the middle.
        val edge = assertNotNull(drawn.columnsOf(colors[0], MIDDLE_Y)).first - MIDDLE_X
        assertTrue(abs(edge - OUTER / 2) <= 2, "the hole is half the radius: $edge of $OUTER")
        val ring = PI * OUTER * OUTER * 0.75
        val all = colors.sumOf { drawn.countOf(it) }
        assertTrue(abs(all - ring) / ring < 0.04, "three quarters of the disc are left: $all, not $ring")
    }

    /**
     * The slice that is pointed at stands out past the rim, by what the style says, into the room the pie keeps
     * about itself; the other slices stay where they were.
     */
    @Test
    fun the_slice_that_is_pointed_at_stands_out_past_the_rim() = runComposeUiTest {
        val state = ChartState()
        var style by mutableStateOf<ChartStyle?>(null)
        setContent { ColorPage(colors = TOLD_APART) { Pie(state = state, style = style) } }

        fun reaches(): List<Int> = pie().let { drawn ->
            listOf(
                assertNotNull(drawn.boundsOf(colors[0])).right - MIDDLE_X,
                MIDDLE_X - assertNotNull(drawn.boundsOf(colors[1])).left
            )
        }
        reaches().forEach { reach -> assertTrue(abs(reach - OUTER) <= 1, "to the rim: ${reaches()}") }
        state.selection = ChartSelection("direct")
        waitForIdle()
        assertTrue(abs(reaches()[0] - (OUTER + OFFSET)) <= 1, "four dp past the rim: ${reaches()}")
        assertTrue(abs(reaches()[1] - OUTER) <= 1, "the others stay: ${reaches()}")
        state.selection = ChartSelection("search")
        waitForIdle()
        assertTrue(abs(reaches()[0] - OUTER) <= 1, "it goes back when another is pointed at: ${reaches()}")
        assertTrue(abs(reaches()[1] - (OUTER + OFFSET)) <= 1, "and that one stands out: ${reaches()}")
        // A style of its own: ten dp of room about the pie, and ten dp for the slice to stand out by.
        style = ChartStyle(selectedSliceOffset = 10.dp)
        waitForIdle()
        assertTrue(abs(reaches()[0] - (MIDDLE_Y - 40)) <= 1, "a smaller pie: ${reaches()}")
        assertTrue(abs(reaches()[1] - MIDDLE_Y) <= 1, "and its slice out to the box's edge: ${reaches()}")
        // A selection that is no slice of this pie moves nothing.
        state.selection = ChartSelection("elsewhere")
        waitForIdle()
        reaches().forEach { reach -> assertTrue(abs(reach - (MIDDLE_Y - 40)) <= 1, "to the rim: ${reaches()}") }
    }

    /** A slice that names its colour is drawn in it, and the others keep the colours of their places. */
    @Test
    fun a_slice_that_names_its_colour_is_drawn_in_it() = runComposeUiTest {
        val slices = FOUR_SOURCES.mapIndexed { index, slice ->
            if (index == 1) PieSlice(slice.key, slice.name, slice.value, OWN_PURPLE) else slice
        }
        setContent { ColorPage(colors = TOLD_APART) { Pie(slices = slices) } }
        val drawn = pie()
        val expected = listOf(colors[0], OWN_PURPLE, colors[2], colors[3])
        FOUR_MIDDLES.forEachIndexed { index, turn -> assertClose(expected[index], drawn.at(turn), "the slice $index") }
        assertFalse(drawn.shows(colors[1]), "nothing is in the colour of the second place")
    }

    /** A chart's own colours are its slices': the list given is gone through from its start. */
    @Test
    fun a_chart_s_own_colours_are_its_slices() = runComposeUiTest {
        val own = listOf(OWN_TEAL, OWN_ORANGE, OWN_BROWN)
        setContent { ColorPage(colors = TOLD_APART) { Pie(colors = ChartColors(series = own)) } }
        val drawn = pie()
        val expected = listOf(OWN_TEAL, OWN_ORANGE, OWN_BROWN, OWN_TEAL)
        FOUR_MIDDLES.forEachIndexed { index, turn ->
            assertClose(expected[index], drawn.at(turn, far = 0.8f), "the slice $index")
        }
    }

    /**
     * A slice the legend has taken out leaves the pie to the others, which keep their colours: the second slice
     * is now the first of the turn, and is still in the colour of the second place.
     */
    @Test
    fun a_slice_that_is_taken_out_leaves_the_pie_to_the_others() = runComposeUiTest {
        val state = ChartState(hidden = setOf("direct"))
        setContent { ColorPage(colors = TOLD_APART) { Pie(state = state) } }
        val drawn = pie()
        assertFalse(drawn.shows(colors[0]), "nothing of the slice that is taken out")
        // Three tenths, fifteen hundredths and a twentieth of a thousand are six, three and one tenth of the rest.
        listOf(108f to 1, 270f to 2, 342f to 3).forEach { (turn, place) ->
            assertClose(colors[place], drawn.at(turn), "at $turn")
        }
        state.hidden = emptySet()
        waitForIdle()
        assertClose(colors[0], pie().at(FOUR_MIDDLES[0]), "and it comes back")
    }

    /**
     * A pie with nothing in it is not a blank: a faint ring is drawn where its slices would lie, in the colour of
     * the chart's grid, with its hole where the pie's would be.
     */
    @Test
    fun a_pie_with_nothing_in_it_is_a_faint_ring() = runComposeUiTest {
        var hole by mutableStateOf(0.5f)
        var colors by mutableStateOf<ChartColors?>(null)
        val nothing = listOf(PieSlice("a", "A", null), PieSlice("b", "B", 0))
        setContent { ColorPage(colors = TOLD_APART) { Pie(slices = nothing, hole = hole, colors = colors) } }
        val themed = pie()
        listOf(0f, 100f, 200f, 300f).forEach { turn ->
            assertClose(TOLD_APART.divider, themed.at(turn, far = 0.75f), "the ring at $turn")
        }
        assertClose(COLOR_PAGE, themed[MIDDLE_X, MIDDLE_Y], "the hole")
        val ring = PI * OUTER * OUTER * 0.75
        val drawn = themed.countOf(TOLD_APART.divider)
        assertTrue(abs(drawn - ring) / ring < 0.02, "a whole ring with no gaps: $drawn, not $ring")
        colors = ChartColors(grid = OWN_PINK)
        hole = 0f
        waitForIdle()
        val own = pie()
        assertClose(OWN_PINK, own[MIDDLE_X, MIDDLE_Y], "a disc in the chart's own colour")
        assertFalse(own.shows(TOLD_APART.divider))
    }

    /**
     * What is written on a slice is written about its middle, in black on a light slice and in white on a dark
     * one: whichever reads on it.
     */
    @Test
    fun a_label_is_written_in_black_or_white_whichever_reads_on_its_slice() = runComposeUiTest {
        var labels by mutableStateOf<ChartDataLabels?>(ChartDataLabels())
        val halves = listOf(PieSlice("dark", "Dark", 500, OWN_PURPLE), PieSlice("light", "Light", 500, OWN_AMBER))
        setContent { ColorPage(colors = TOLD_APART) { Pie(slices = halves, labels = labels) } }
        val drawn = pie()
        val white = assertNotNull(drawn.boundsOf(Color.White), "white on the dark slice")
        val black = assertNotNull(drawn.boundsOf(Color.Black), "black on the light slice")
        // The middles of the two halves: at three o'clock and at nine, 0.62 of the radius out.
        val far = (OUTER * 0.62f).roundToInt()
        assertTrue(abs((white.left + white.right) / 2 - (MIDDLE_X + far)) <= 8, "about the dark slice's middle: $white")
        assertTrue(abs((black.left + black.right) / 2 - (MIDDLE_X - far)) <= 8, "about the light slice's: $black")
        listOf(white, black).forEach { words ->
            assertTrue(abs((words.top + words.bottom) / 2 - MIDDLE_Y) <= 6, "at the middle's height: $words")
        }
        labels = null
        waitForIdle()
        val bare = pie()
        assertNull(bare.boundsOf(Color.White), "nothing is written on a pie with no labels")
        assertNull(bare.boundsOf(Color.Black))
    }

    /** A slice too small to hold its words has none, and the others have theirs. */
    @Test
    fun a_slice_too_small_for_its_words_has_no_label() = runComposeUiTest {
        var small by mutableStateOf(20)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Pie(
                    slices = listOf(
                        PieSlice("dark", "Dark", 1000 - small, OWN_PURPLE),
                        PieSlice("light", "Light", small, OWN_AMBER)
                    ),
                    labels = ChartDataLabels()
                )
            }
        }
        assertNotNull(pie().boundsOf(Color.White), "the large slice has its label")
        assertNull(pie().boundsOf(Color.Black), "a fiftieth of the pie has no room for two digits and a sign")
        small = 250
        waitForIdle()
        assertNotNull(pie().boundsOf(Color.Black), "a quarter of it has")
    }

    /** The legend's sample of a slice is a patch of the slice's colour, its own where it names one. */
    @Test
    fun the_legend_s_sample_is_in_the_slice_s_colour() = runComposeUiTest {
        val slices = listOf(FOUR_SOURCES[0], PieSlice("search", "Search", 300, OWN_PURPLE))
        setContent {
            ColorPage(colors = TOLD_APART) {
                Sources(slices = slices, modifier = Modifier.height(TALL), width = WIDE, legend = ChartLegend())
            }
        }
        assertTrue(drawnAs(pieLegend("direct")).shows(colors[0]), "the first slice's sample")
        assertTrue(drawnAs(pieLegend("search")).shows(OWN_PURPLE), "the sample of a slice with its own colour")
        assertFalse(drawnAs(pieLegend("search")).shows(colors[1]))
    }

    /**
     * The tooltip's sample of the slice it tells is a patch of the slice's colour. The card stands over the pie,
     * whose slices show past its round corners: what is counted is how much more of a colour the card has when it
     * tells that colour's slice than when it tells another.
     */
    @Test
    fun the_tooltip_s_sample_is_in_the_slice_s_colour() = runComposeUiTest {
        val state = ChartState()
        setContent {
            ColorPage(colors = TOLD_APART) {
                Sources(modifier = Modifier.height(TALL), width = WIDE, legend = null, state = state)
            }
        }

        fun card(key: String): PixelMap {
            state.selection = ChartSelection(key)
            waitForIdle()
            return drawnAs(PIE_TOOLTIP)
        }
        val direct = card("direct")
        val search = card("search")
        val blue = direct.countOf(colors[0]) - search.countOf(colors[0])
        val orange = search.countOf(colors[1]) - direct.countOf(colors[1])
        assertTrue(blue > A_SAMPLE, "the first slice's card has a sample in its colour: $blue pixels more")
        assertTrue(orange > A_SAMPLE, "and the second's in its own: $orange pixels more")
    }

    /**
     * A pie comes in like a fan that opens from twelve o'clock: nothing of it in its first frame, a part of the
     * turn partway in with every slice in it, and the whole of it once it is in. Its labels are written then.
     */
    @Test
    fun a_pie_opens_from_twelve_o_clock() = runComposeUiTest {
        mainClock.autoAdvance = false
        val halves = listOf(PieSlice("dark", "Dark", 500, OWN_PURPLE), PieSlice("light", "Light", 500, OWN_TEAL))
        setContent {
            ColorPage(motion = PantrixMotion(), colors = TOLD_APART) {
                Pie(slices = halves, labels = ChartDataLabels())
            }
        }
        advanceTimeByFrame()
        val first = pie()
        assertFalse(first.shows(OWN_PURPLE) || first.shows(OWN_TEAL), "nothing of the pie in its first frame")
        advanceTimeBy(COMING_IN / 8)
        val part = pie()
        val disc = PI * OUTER * OUTER
        val open = (part.countOf(OWN_PURPLE) + part.countOf(OWN_TEAL)) / disc
        assertTrue(open > 0.1 && open < 0.9, "a part of the turn: $open of it")
        assertClose(OWN_PURPLE, part.at(4f, far = 0.8f), "it opens from twelve o'clock")
        assertClose(COLOR_PAGE, part.at(350f, far = 0.8f), "and has not come round yet")
        val shares = part.countOf(OWN_TEAL).toFloat() / part.countOf(OWN_PURPLE)
        assertTrue(abs(shares - 1f) < 0.05f, "every slice by the same share: the two halves are $shares of each other")
        assertNull(part.boundsOf(Color.White), "nothing is written on a pie that is still opening")
        advanceTimeBy(COMING_IN)
        val whole = pie()
        assertClose(OWN_TEAL, whole.at(350f, far = 0.8f), "the whole turn once it is in")
        assertNotNull(whole.boundsOf(Color.White), "and its labels")
    }

    /**
     * When its values change a pie's slices go from where they lay to where they lie: partway there, the edge
     * between two of them is between where it was and where it will be.
     */
    @Test
    fun the_slices_go_from_what_they_were_to_what_they_are() = runComposeUiTest {
        mainClock.autoAdvance = false
        var first by mutableStateOf(500)
        setContent {
            ColorPage(motion = PantrixMotion(), colors = TOLD_APART) {
                Pie(
                    slices = listOf(PieSlice("a", "A", first), PieSlice("b", "B", 1000 - first)),
                    style = ChartStyle(sliceGap = 0.dp)
                )
            }
        }
        advanceTimeByFrame()
        advanceTimeBy(COMING_IN)

        fun share(): Float = pie().let { drawn ->
            drawn.countOf(colors[0]).toFloat() / (drawn.countOf(colors[0]) + drawn.countOf(colors[1]))
        }
        assertTrue(abs(share() - 0.5f) < 0.01f, "a half to begin with: ${share()}")
        first = 900
        advanceTimeByFrame()
        advanceTimeBy(CHANGING / 3)
        val between = share()
        assertTrue(between > 0.55f && between < 0.85f, "on its way from a half to nine tenths: $between")
        advanceTimeBy(CHANGING + 2 * FRAME)
        assertTrue(abs(share() - 0.9f) < 0.01f, "and it arrives: ${share()}")
    }

    /** With the system's reduced motion a pie is whole from its first frame, and a change is drawn as it is. */
    @Test
    fun with_reduced_motion_a_pie_is_whole_at_once() = runComposeUiTest {
        mainClock.autoAdvance = false
        var first by mutableStateOf(500)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Pie(
                    slices = listOf(PieSlice("a", "A", first), PieSlice("b", "B", 1000 - first)),
                    style = ChartStyle(sliceGap = 0.dp)
                )
            }
        }
        advanceTimeByFrame()
        val whole = pie()
        assertClose(colors[0], whole.at(10f), "the first half in the first frame")
        assertClose(colors[1], whole.at(350f), "and the second")
        first = 900
        advanceTimeByFrame()
        advanceTimeByFrame()
        assertClose(colors[0], pie().at(300f), "the change at once")
    }

    /** The tests' pie as it is drawn: its box, with the pie in the middle of it. */
    private fun ComposeUiTest.pie(): PixelMap = drawnAs(PIE_PLOT)

    /** The colour at [turn] degrees clockwise from twelve o'clock, [far] of the way from the middle to the rim. */
    private fun PixelMap.at(
        turn: Float,
        far: Float = 0.6f
    ): Color {
        val point = pointOn(IntSize(width, height), turn, far, OFFSET.toFloat())
        return this[point.x.roundToInt(), point.y.roundToInt()]
    }

    /** How many pixels of the page show across the pixel row [y] in the strip about the upright through the middle. */
    private fun PixelMap.pageAcross(y: Int): Int =
        (MIDDLE_X - STRIP until MIDDLE_X + STRIP).count { x -> this[x, y].isCloseTo(COLOR_PAGE) }

    /** How many pixels of the page show down the pixel column [x] in the strip about the level through the middle. */
    private fun PixelMap.pageDown(x: Int): Int =
        (MIDDLE_Y - STRIP until MIDDLE_Y + STRIP).count { y -> this[x, y].isCloseTo(COLOR_PAGE) }

    private companion object {
        val WIDE = 200.dp
        val TALL = 150.dp

        /** The middle of a box of that size at four pixels to a dp. */
        const val MIDDLE_X = 400
        const val MIDDLE_Y = 300

        /** The pointed slice's reach of four dp, in pixels, and the pie's radius: half the box's height less it. */
        const val OFFSET = 16
        const val OUTER = 284

        /** Half the width of the strip a gap is looked for in. */
        const val STRIP = 30

        /** Fewer pixels than a sample has, and more than a card's round corners leave of what is behind it. */
        const val A_SAMPLE = 800

        /** Fewer pixels than the thinnest slice of the tests has wholly in its colour, and more than a hairline. */
        const val A_SLIVER = 40

        /** Longer than a pie takes to come in, and than its values take to change, in milliseconds; and a frame. */
        const val COMING_IN = 1000L
        const val CHANGING = 350L
        const val FRAME = 16L
    }
}
