package com.pantrixui.android.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * How a chart moves: it comes in from where its places start, its values go from what they were to what they are,
 * and with the system's reduced motion nothing moves at all. Looked at with a clock the test drives by hand.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartMotionTest {
    private val colour = LIGHT_THEME.chart.first()

    /** A level line at [value], on an axis from nought to four hundred: where it is drawn is how high it stands. */
    private fun level(value: Int): List<ChartSeries> =
        listOf(LineSeries("a", "A", FOUR_MONTHS, x = { it.name }, y = { value }))

    private val axis = ChartAxis(min = 0.0, max = 400.0)

    /**
     * A chart comes in from where its places start: nothing of its series in its first frame, and all of them once
     * it is in.
     */
    @Test
    fun a_chart_comes_in_from_where_its_places_start() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent { ColorPage(motion = PantrixMotion()) { Visits(series = level(200), yAxis = axis) } }
        advanceTimeByFrame()
        assertNull(line(), "nothing of the line in the first frame")
        advanceTimeBy(COMING_IN)
        val whole = assertNotNull(line(), "the line once the chart is in")
        assertTrue(whole.width > boundsOfPlot().width / 2, "the whole line: $whole")
        // From the first place to the last, with the round of its two ends: nothing of it is cut off once it is in.
        val (from, to) = ends(pixels = COLOR_PAGE_PIXELS)
        assertTrue(abs(whole.left - (from - COLOR_PAGE_PIXELS)) <= 2, "the line starts at $from: $whole")
        assertTrue(abs(whole.right - (to + COLOR_PAGE_PIXELS)) <= 2, "the line ends at $to: $whole")
    }

    /**
     * A chart comes in over twice the theme's long transition, along its emphasized curve: halfway through that
     * time it has come as far as the curve has, and at its end it is in.
     */
    @Test
    fun a_chart_comes_in_over_twice_the_long_transition() = runComposeUiTest {
        mainClock.autoAdvance = false
        val motion = PantrixMotion()
        setContent { ColorPage(motion = motion) { Visits(series = level(200), yAxis = axis) } }
        advanceTimeByFrame()
        advanceTimeBy(TWICE_SLOW / 2)
        val part = assertNotNull(line(), "a part of the line, halfway through")
        val (from, to) = ends(pixels = COLOR_PAGE_PIXELS)
        // What is drawn is cut from a mark's reach before the first place, as far along as the chart has come in.
        val reach = MARK_REACH * COLOR_PAGE_PIXELS

        fun cutAt(millis: Long): Int {
            val come = motion.emphasizedEasing.curve.transform(millis.toFloat() / TWICE_SLOW)
            return (from - reach + (to - from + 2 * reach) * come).toInt()
        }
        val soonest = cutAt(TWICE_SLOW / 2 - 2 * FRAME) - 2
        val latest = cutAt(TWICE_SLOW / 2 + 2 * FRAME) + 2
        assertTrue(part.right in soonest..latest, "halfway the line ends at ${part.right}, of $soonest to $latest")
        advanceTimeBy(TWICE_SLOW / 2 + 2 * FRAME)
        val whole = assertNotNull(line())
        advanceTimeBy(TWICE_SLOW)
        assertEquals(whole, line(), "at its end it was in")
    }

    /** In a language read from the right the places start at the right, and the chart comes in from there. */
    @Test
    fun a_chart_read_from_the_right_comes_in_from_the_right() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent {
            TestTheme(motion = PantrixMotion(), locale = PantrixLocale.Arabic) {
                Visits(series = level(200), yAxis = axis)
            }
        }
        advanceTimeByFrame()
        advanceTimeBy(COMING_IN / 4)
        val part = assertNotNull(line(), "a part of the line")
        advanceTimeBy(COMING_IN)
        val whole = assertNotNull(line())
        assertEquals(whole.right, part.right, "it starts where the line starts, at the right")
        assertTrue(part.left > whole.left + A_FEW, "and has not reached its end: $part of $whole")
        // This chart is on a page of one pixel to a dp: its line is two pixels wide.
        val (from, to) = ends(pixels = 1)
        assertTrue(abs(whole.left - (from - 1)) <= 2, "the line ends at $from: $whole")
        assertTrue(abs(whole.right - (to + 1)) <= 2, "the line starts at $to: $whole")
    }

    /** Partway in, what is drawn starts where the places start and has not reached where they end. */
    @Test
    fun partway_in_a_chart_is_drawn_from_its_start() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent { ColorPage(motion = PantrixMotion()) { Visits(series = level(200), yAxis = axis) } }
        advanceTimeByFrame()
        advanceTimeBy(COMING_IN / 4)
        val part = assertNotNull(line(), "a part of the line")
        advanceTimeBy(COMING_IN)
        val whole = assertNotNull(line())
        assertEquals(whole.left, part.left, "it starts where the line starts")
        assertTrue(part.right < whole.right - A_FEW, "and has not reached its end: $part of $whole")
    }

    /** With the system's reduced motion a chart is whole from its first frame, and a change is drawn as it is. */
    @Test
    fun with_reduced_motion_nothing_moves() = runComposeUiTest {
        mainClock.autoAdvance = false
        var series by mutableStateOf(level(100))
        setContent {
            ColorPage(motion = PantrixMotion(reduceMotion = true)) { Visits(series = series, yAxis = axis) }
        }
        advanceTimeByFrame()
        val first = assertNotNull(line(), "the line in the first frame")
        assertTrue(first.width > boundsOfPlot().width / 2, "the whole line: $first")
        series = level(300)
        advanceTimeByFrame()
        advanceTimeByFrame()
        val moved = assertNotNull(line())
        advanceTimeBy(COMING_IN)
        assertEquals(moved, line(), "it is where it stays")
        assertTrue(moved.top < first.top - A_FEW, "the line went up at once: from $first to $moved")
    }

    /** When a chart's values change, each goes from what it was to what it is: partway there partway through. */
    @Test
    fun a_value_goes_from_what_it_was_to_what_it_is() = runComposeUiTest {
        mainClock.autoAdvance = false
        var series by mutableStateOf(level(100))
        setContent { ColorPage(motion = PantrixMotion()) { Visits(series = series, yAxis = axis) } }
        advanceTimeByFrame()
        advanceTimeBy(COMING_IN)
        val low = assertNotNull(line())
        series = level(300)
        advanceTimeByFrame()
        // It sets out from where it was: no frame shows it where it is going before it has gone.
        val first = assertNotNull(line())
        assertTrue(abs(first.top - low.top) <= A_FEW, "the first frame of the way: $first, and it was at $low")
        advanceTimeBy(CHANGING / 2)
        val between = assertNotNull(line())
        advanceTimeBy(CHANGING)
        val high = assertNotNull(line())
        assertTrue(high.top < low.top - A_FEW, "the line went up: from $low to $high")
        assertTrue(between.top in (high.top + A_FEW)..(low.top - A_FEW), "partway at $between, from $low to $high")
        // All along: the line on its way is as long as the line that has arrived, to a pixel of its soft ends.
        assertTrue(between.width in (low.width - 2)..(low.width + 2), "the whole line moves: $between of $low")
    }

    /** A change that comes while values are on their way goes on from where they are drawn, not where they began. */
    @Test
    fun a_change_on_the_way_goes_on_from_what_is_drawn() = runComposeUiTest {
        mainClock.autoAdvance = false
        var series by mutableStateOf(level(100))
        setContent { ColorPage(motion = PantrixMotion()) { Visits(series = series, yAxis = axis) } }
        advanceTimeByFrame()
        advanceTimeBy(COMING_IN)
        val low = assertNotNull(line())
        series = level(300)
        advanceTimeByFrame()
        advanceTimeBy(CHANGING / 2)
        val between = assertNotNull(line())
        assertTrue(between.top < low.top - A_FEW, "on its way up: $between from $low")
        series = level(350)
        advanceTimeByFrame()
        advanceTimeByFrame()
        val after = assertNotNull(line())
        assertTrue(abs(after.top - between.top) < (low.top - between.top) / 2, "on from $between, not $low: $after")
        advanceTimeBy(CHANGING + 2 * FRAME)
        val high = assertNotNull(line())
        assertTrue(high.top < between.top - A_FEW, "and it arrives: $high")
    }

    /** A chart given other places while its values are on their way is drawn as it is, at once. */
    @Test
    fun other_places_on_the_way_are_drawn_as_they_are() = runComposeUiTest {
        mainClock.autoAdvance = false
        var series by mutableStateOf(level(300))
        val state = ChartState()
        setContent {
            ColorPage(motion = PantrixMotion()) { Visits(series = series, yAxis = axis, tooltip = null, state = state) }
        }
        advanceTimeByFrame()
        advanceTimeBy(COMING_IN)
        val high = assertNotNull(line())
        series = level(100)
        advanceTimeByFrame()
        advanceTimeBy(CHANGING / 2)
        assertTrue(assertNotNull(line()).top > high.top + A_FEW, "on its way down")
        // The first level again, at three of the four places: other places, and nowhere for a value to come from.
        series = listOf(LineSeries("a", "A", FOUR_MONTHS.drop(1), x = { it.name }, y = { 300 }))
        advanceTimeByFrame()
        advanceTimeByFrame()
        // Drawn once more, as it is when a pointer passes over it: what is drawn the second time is what holds.
        state.selection = ChartSelection("Mar")
        advanceTimeByFrame()
        state.selection = null
        advanceTimeByFrame()
        val there = assertNotNull(line())
        assertEquals(high.top, there.top, "at its level at once")
        advanceTimeBy(COMING_IN)
        assertEquals(there, line(), "and there it stays")
    }

    /** A series that comes back from being out of sight rises from nought. */
    @Test
    fun a_series_that_was_not_there_comes_up_from_nought() = runComposeUiTest {
        mainClock.autoAdvance = false
        var series by mutableStateOf(emptyList<ChartSeries>())
        setContent { ColorPage(motion = PantrixMotion()) { Visits(series = series, yAxis = axis, legend = null) } }
        advanceTimeByFrame()
        advanceTimeBy(COMING_IN)
        series = level(300)
        advanceTimeByFrame()
        // A chart whose places are new draws them as they are: there is nowhere for a value to come from.
        advanceTimeByFrame()
        val whole = assertNotNull(line(), "a chart of new places is drawn at once")
        series = level(300) + LineSeries("b", "B", FOUR_MONTHS, x = { it.name }, y = { 200 }, color = OWN_PURPLE)
        advanceTimeByFrame()
        advanceTimeBy(CHANGING / 2)
        val rising = assertNotNull(drawnAs(CHART_PLOT).boundsOf(OWN_PURPLE), "the second line on its way")
        advanceTimeBy(CHANGING)
        val risen = assertNotNull(drawnAs(CHART_PLOT).boundsOf(OWN_PURPLE))
        assertTrue(rising.top > risen.top + A_FEW, "it is on its way up: $rising, then $risen")
        assertEquals(whole, line(), "and the line that was there has not moved")
    }

    /** A chart that is given another width is drawn in it at once: what moves is a value, not where it is drawn. */
    @Test
    fun a_chart_given_another_size_is_drawn_in_it_at_once() = runComposeUiTest {
        mainClock.autoAdvance = false
        // Narrower than the page, which at four pixels to a dp is 240dp wide: a width that is the chart's own.
        var width by mutableStateOf(200.dp)
        setContent {
            ColorPage(motion = PantrixMotion()) { Visits(series = level(200), width = width, yAxis = axis) }
        }
        advanceTimeByFrame()
        advanceTimeBy(COMING_IN)
        val wide = assertNotNull(line())
        width = 120.dp
        advanceTimeByFrame()
        advanceTimeByFrame()
        val narrow = assertNotNull(line())
        advanceTimeBy(COMING_IN)
        assertEquals(narrow, line(), "it is where it stays")
        assertTrue(narrow.width < wide.width - A_FEW, "the line is the narrower chart's: $narrow, was $wide")
    }

    /** Where the first series' line is drawn in the plot, or null where nothing of it is. */
    private fun ComposeUiTest.line(): IntRect? = drawnAs(CHART_PLOT).boundsOf(colour)

    private fun ComposeUiTest.boundsOfPlot(): IntRect = drawnAs(CHART_PLOT).let { IntRect(0, 0, it.width, it.height) }

    /**
     * Where the plot's places start and end, from the left, in the plot's pixels: the outer edges of the strips of
     * the first place and the last, whichever way the places run. The page has [pixels] to a dp.
     */
    private fun ComposeUiTest.ends(pixels: Int): Pair<Int, Int> {
        val plot = boundsOf(CHART_PLOT)
        val strips = listOf(boundsOf(chartPlace(1)), boundsOf(chartPlace(FOUR_MONTHS.size)))
        val left = strips.minOf { it.left } - plot.left
        val right = strips.maxOf { it.right } - plot.left
        return (left.value * pixels).roundToInt() to (right.value * pixels).roundToInt()
    }

    private companion object {
        /** Longer than a chart takes to come in, and than its values take to change, in milliseconds. */
        const val COMING_IN = 1000L
        const val CHANGING = 350L

        /** Twice the theme's long transition, which is what a chart comes in over, and a frame of the test's clock. */
        const val TWICE_SLOW = 700L
        const val FRAME = 16L

        /** How many pixels the colour page has to a dp: half of a line two dp wide, too. */
        const val COLOR_PAGE_PIXELS = 4

        /** How far, in dp, what is drawn on a point reaches past it: the mark of a value that is pointed at. */
        const val MARK_REACH = 10

        /** More pixels than a line's soft edge. */
        const val A_FEW = 8
    }
}
