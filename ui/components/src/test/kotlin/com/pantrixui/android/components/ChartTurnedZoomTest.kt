package com.pantrixui.android.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.ScrollWheel
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.BarSeries
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartOrientation
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.common.share
import com.pantrixui.android.foundation.platform.PantrixPointerIcons
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * A chart whose places go down its side, looked at closer: the part of the places in view fills the plot's height,
 * the keys bring the place they go to into it, a wheel, a mouse and two fingers move it up and down, the buttons go
 * up and down, the navigator stands beside the plot and is dragged down, and the axis of values is made for the
 * places in view where the zoom says so.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartTurnedZoomTest {
    /** Nine places an eighth of the way apart down the plot: the third a quarter of the way down, the fifth half. */
    private val nine = (1..9).map { "P$it" to it * 40 }

    /** The tests' chart of nine places down its side, with nothing written around its plot and no legend. */
    @Composable
    private fun Down(
        state: ChartState,
        zoom: ChartZoom? = ChartZoom(),
        series: List<ChartSeries> = listOf(LineSeries("v", "Visits", nine, x = { it.first }, y = { it.second })),
        yAxis: ChartAxis? = null
    ) {
        Visits(
            series = series,
            xAxis = null,
            yAxis = yAxis,
            orientation = ChartOrientation.Horizontal,
            legend = null,
            tooltip = null,
            zoom = zoom,
            state = state
        )
    }

    private fun assertPart(
        from: Float,
        to: Float,
        state: ChartState,
        what: String,
        within: Float = HAIR
    ) {
        val part = state.window
        val close = abs(part.start - from) < within && abs(part.endInclusive - to) < within
        assertTrue(close, "$what: $part, and not $from..$to")
    }

    /**
     * Looked at closer, the part of the places in view fills the plot's height: each place in it is as many times
     * taller, and a place out of sight has no strip. An arrow down to a place out of sight brings it into view.
     */
    @Test
    fun the_part_in_view_fills_the_height_of_a_horizontal_chart() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent { TestTheme { Down(state) } }
        val whole = strips()
        state.zoomTo(0f, 0.5f)
        waitForIdle()
        val half = strips()
        // Nine points from the plot's top to its foot: the first five are in view, each twice as tall as it was,
        // and the last four have no strip.
        (0..3).forEach { assertEquals(whole[it].value * 2, half[it].value, A_DP, "the strip of place ${it + 1}") }
        assertTrue(half.drop(5).all { it.value < A_DP }, "out of sight: $half")
        plot().requestFocus()
        repeat(6) { press(Key.DirectionDown) }
        assertEquals(ChartSelection("P6"), state.selection)
        // The sixth, five eighths of the way down, with the half of the way to the next after it: in view at the end.
        assertPart(0.1875f, 0.6875f, state, "brought into view")
    }

    /**
     * A wheel turned down a chart whose places go down its side moves the part in view down them, and one turned
     * across it moves nothing. A turn the chart takes is not the page's, and one that moves the part no further, at
     * the last place, is left to the page.
     */
    @Test
    fun a_wheel_turned_down_a_horizontal_chart_moves_the_part_in_view() = runComposeUiTest {
        val state = ChartState()
        val page = ScrollState(0)
        setContent {
            TestTheme {
                Box(Modifier.height(PAGE).verticalScroll(page)) {
                    Box(Modifier.height(PAGE * 3)) { Down(state) }
                }
            }
        }
        state.zoomTo(0.2f, 0.6f)
        waitForIdle()
        mainClock.autoAdvance = false
        wheel(1f, ScrollWheel.Vertical)
        assertPart(0.28f, 0.68f, state, "a notch down")
        wheel(1f, ScrollWheel.Horizontal)
        assertPart(0.28f, 0.68f, state, "a notch across")
        wheel(-2f, ScrollWheel.Vertical)
        assertPart(0.12f, 0.52f, state, "two notches up")
        assertEquals(0, page.value, "the page under turns the chart took")
        state.zoomTo(0.6f, 1f)
        wheel(1f, ScrollWheel.Vertical)
        assertPart(0.6f, 1f, state, "at the last place")
        assertTrue(page.value > 0, "the page under a turn that moved nothing")
    }

    /**
     * A mouse dragged down a chart whose places go down its side takes the places with it, while a part of them is
     * in view, and one dragged across it takes nothing.
     */
    @Test
    fun a_mouse_drags_a_horizontal_chart_up_and_down() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Down(state) } }
        val tall = with(density) { strips().sumOf { it.value.toDouble() }.dp.toPx() }
        drag(Offset(0f, ALONG))
        assertEquals(0f..1f, state.window, "a drag on a chart that shows all its places")
        state.zoomTo(0.5f, 1f)
        waitForIdle()
        drag(Offset(ALONG, 0f))
        assertPart(0.5f, 1f, state, "dragged across")
        drag(Offset(0f, ALONG))
        // Dragged down, the earlier places come into view: as far as the mouse went, to the little a mouse moves
        // before it drags.
        val moved = 0.5f - state.window.start
        assertTrue(abs(moved - ALONG / tall * 0.5f) < SLOP / tall, "the places went ${moved * tall * 2} of $ALONG")
        assertEquals(0.5f, state.window.share, HAIR, "as close as it was")
        drag(Offset(0f, -3 * ALONG))
        assertPart(0.5f, 1f, state, "dragged back up, and no further than the last place")
        // A finger dragged down is left to the page: two take the places along.
        plot().performTouchInput {
            down(center)
            moveBy(Offset(0f, ALONG))
            moveBy(Offset(0f, ALONG))
            up()
        }
        waitForIdle()
        assertPart(0.5f, 1f, state, "a finger dragged down")
    }

    /** A mouse dragged up or down a chart whose places go along its foot takes nothing with it. */
    @Test
    fun a_mouse_dragged_up_and_down_a_chart_of_columns_takes_nothing() = runComposeUiTest {
        val state = ChartState()
        val line = listOf(LineSeries("v", "Visits", nine, x = { it.first }, y = { it.second }))
        setContent {
            TestTheme {
                Visits(series = line, xAxis = null, yAxis = null, legend = null, zoom = ChartZoom(), state = state)
            }
        }
        state.zoomTo(0.5f, 1f)
        waitForIdle()
        drag(Offset(0f, ALONG))
        assertPart(0.5f, 1f, state, "dragged down a chart of columns")
    }

    /**
     * Two fingers moved apart down a chart whose places go down its side look closer about the point between them,
     * and moved down together take the places with them.
     */
    @Test
    fun two_fingers_look_closer_down_a_horizontal_chart_and_take_its_places_along() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Down(state) } }
        val tall = with(density) { strips().sumOf { it.value.toDouble() }.dp.toPx() }
        plot().performTouchInput {
            down(0, center - Offset(0f, NEAR))
            down(1, center + Offset(0f, NEAR))
            updatePointerTo(0, center - Offset(0f, 2 * NEAR))
            updatePointerTo(1, center + Offset(0f, 2 * NEAR))
            move()
            up(0)
            up(1)
        }
        waitForIdle()
        assertPart(0.25f, 0.75f, state, "twice as far apart, about the middle")
        plot().performTouchInput {
            down(0, center - Offset(0f, NEAR))
            down(1, center + Offset(0f, NEAR))
            updatePointerTo(0, center - Offset(0f, NEAR - ALONG))
            updatePointerTo(1, center + Offset(0f, NEAR + ALONG))
            move()
            up(0)
            up(1)
        }
        waitForIdle()
        // Down: the earlier places come into view, as far as the fingers went.
        val moved = ALONG / tall * 0.5f
        assertPart(0.25f - moved, 0.75f - moved, state, "moved down together")
    }

    /** The buttons of a chart whose places go down its side point up and down, and go down the places. */
    @Test
    fun the_buttons_of_a_horizontal_chart_go_up_and_down() = runComposeUiTest {
        val state = ChartState()
        setContent { ColorPage(colors = TOLD_APART) { Down(state) } }
        state.zoomTo(0.25f, 0.75f)
        waitForIdle()
        assertTrue(pointsUp(drawnAs(BACK)), "back points up")
        assertFalse(pointsUp(drawnAs(ON)), "on points down")
        // A chevron of an eighteen dp icon, fourteen parts of twenty-four wide: 10.5 dp.
        val chevron = assertNotNull(drawnAs(ON).boundsOfAnythingBut(COLOR_PAGE))
        assertTrue(chevron.width < 12 * PIXELS, "an icon of eighteen dp: $chevron")
        onNodeWithTag(ON).performClick()
        waitForIdle()
        assertPart(0.375f, 0.875f, state, "a quarter of the part on, down the chart")
        onNodeWithTag(BACK).performClick()
        waitForIdle()
        assertPart(0.25f, 0.75f, state, "and back up")
    }

    /**
     * The navigator of a chart whose places go down its side stands beside the plot, at the side lines end at, a
     * gap from it and as tall as its box, as wide as the strip is tall under a chart that is not turned: a chart that
     * is told no height is no taller for it.
     */
    @Test
    fun the_navigator_of_a_horizontal_chart_stands_beside_its_plot() = runComposeUiTest {
        var direction by mutableStateOf(LayoutDirection.Ltr)
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Down(ChartState(), ChartZoom(buttons = false, navigator = true))
                }
            }
        }
        listOf(LayoutDirection.Ltr, LayoutDirection.Rtl).forEach { way ->
            direction = way
            waitForIdle()
            val chart = boundsOf(CHART)
            val plot = boundsOf(CHART_PLOT)
            val strip = boundsOf(NAVIGATOR)
            assertEquals(220.dp, chart.bottom - chart.top, "no taller for it, $way")
            assertEquals(plot.top to plot.bottom, strip.top to strip.bottom, "as tall as the plot's box, $way")
            assertEquals(44.dp, strip.right - strip.left, "as wide as a phone's strip is tall, $way")
            if (way == LayoutDirection.Ltr) {
                assertEquals(plot.right + 8.dp, strip.left, "a gap after the plot")
                assertEquals(chart.right, strip.right)
            } else {
                assertEquals(strip.right + 8.dp, plot.left, "a gap after the plot, from the right")
                assertEquals(chart.left, strip.left)
            }
        }
    }

    /**
     * The navigator of a chart whose places go down its side draws its series down the strip as the plot draws them:
     * a series that climbs from its first place to its last goes along the strip from the side values start at, the
     * left, or from the right in a language read from there.
     */
    @Test
    fun the_navigator_of_a_horizontal_chart_draws_its_series_as_the_plot_does() = runComposeUiTest {
        var direction by mutableStateOf(LayoutDirection.Ltr)
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Down(ChartState(), ChartZoom(buttons = false, navigator = true))
                }
            }
        }
        listOf(LayoutDirection.Ltr, LayoutDirection.Rtl).forEach { way ->
            direction = way
            waitForIdle()
            val drawn = drawnAs(NAVIGATOR)
            val color = TOLD_APART.chart[0]
            val line = assertNotNull(drawn.boundsOf(color), "no series on the strip, $way")
            val across = { y: Int -> (0 until drawn.width).filter { drawn[it, y].isCloseTo(color) }.average() }
            val first = across(line.top + 1)
            val last = across(line.bottom - 2)
            val climbs = if (way == LayoutDirection.Ltr) first < last else first > last
            assertTrue(climbs, "from $first at the first place to $last at the last, $way")
        }
    }

    /**
     * On the navigator of a chart whose places go down its side, a mouse takes the part in view down the strip, over
     * whose ends it is a pointer that resizes up and down; a press brings the part to where it is pressed, and the
     * arrows up and down move it: those across it are not its.
     */
    @Test
    fun the_part_in_view_is_dragged_down_the_navigator_of_a_horizontal_chart() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent { TestTheme { Down(state, ChartZoom(navigator = true)) } }
        // The strip goes down beside the plot, from the first place's strip to the last's.
        val box = boundsOf(CHART_PLOT)
        val top = with(density) { (boundsOf(chartPlace(1)).top - box.top).toPx() }
        val tall = with(density) { (boundsOf(chartPlace(9)).bottom - boundsOf(chartPlace(1)).top).toPx() }
        val y = { share: Float -> top + share * tall }
        state.zoomTo(0.25f, 0.75f)
        waitForIdle()
        onNodeWithTag(NAVIGATOR).performMouseInput {
            moveTo(Offset(centerX, y(0.5f)))
            press()
            moveBy(Offset(0f, 0.05f * tall))
            moveBy(Offset(0f, 0.05f * tall))
            release()
        }
        waitForIdle()
        assertPart(0.35f, 0.85f, state, "taken down by its middle", NEAR_SHARE)
        onNodeWithTag(NAVIGATOR).performMouseInput { moveTo(Offset(centerX, y(0.85f))) }
        waitForIdle()
        assertTrue(onNodeWithTag(NAVIGATOR).showsPointer(PantrixPointerIcons.ResizeVertical), "a pointer over its end")
        assertTrue(onNodeWithTag(NAVIGATOR).showsStylusPointer(PantrixPointerIcons.ResizeVertical), "a stylus")
        onNodeWithTag(NAVIGATOR).performMouseInput { click(Offset(centerX, y(0.1f))) }
        waitForIdle()
        assertPart(0f, 0.5f, state, "a press before the part", NEAR_SHARE)
        onNodeWithTag(NAVIGATOR).requestFocus()
        stripKey(Key.DirectionDown)
        assertPart(0.125f, 0.625f, state, "an arrow down")
        stripKey(Key.DirectionRight)
        assertPart(0.125f, 0.625f, state, "an arrow across")
        stripKey(Key.DirectionUp)
        assertPart(0f, 0.5f, state, "an arrow up")
    }

    /**
     * Where the zoom says so, the axis of values of a chart whose places go down its side is made for the places in
     * view: the longest bar in view goes nearly all the way along its row.
     */
    @Test
    fun a_horizontal_chart_fits_its_values_to_the_places_in_view() = runComposeUiTest {
        val bars = listOf(BarSeries("b", "B", nine, x = { it.first }, y = { it.second }))
        var fits by mutableStateOf(false)
        val state = ChartState()
        setContent {
            ColorPage(colors = TOLD_APART) {
                Down(state, ChartZoom(fitValues = fits), series = bars, yAxis = ChartAxis(labels = false, grid = false))
            }
        }
        state.zoomTo(0f, 0.3f)
        waitForIdle()
        // The first three places are in view, the third in part: the longest of them 120, of all nine's 360.
        val long = { fill(TOLD_APART.chart[0]) }
        assertEquals(1f / 3f, long(), 0.05f, "by the axis of all the places")
        fits = true
        waitForIdle()
        assertTrue(long() > 0.8f, "by the axis of the places in view: ${long()}")
    }

    /** How much of its row the bar of the third place takes, along it. */
    private fun ComposeUiTest.fill(color: Color): Float {
        val drawn = drawnAs(CHART_PLOT)
        val box = boundsOf(CHART_PLOT)
        val strip = boundsOf(chartPlace(3))
        val row = IntRect(
            left = ((strip.left - box.left).value * PIXELS).roundToInt(),
            top = ((strip.top - box.top).value * PIXELS).roundToInt(),
            right = ((strip.right - box.left).value * PIXELS).roundToInt(),
            bottom = ((strip.bottom - box.top).value * PIXELS).roundToInt()
        )
        val bar = assertNotNull(drawn.boundsOf(color, within = row), "no bar in $row")
        return bar.width.toFloat() / row.width
    }

    /** Whether the chevron drawn in [drawn] points up: narrow at its top and wide at its foot. */
    private fun pointsUp(drawn: PixelMap): Boolean {
        val ink = assertNotNull(drawn.boundsOfAnythingBut(COLOR_PAGE), "no chevron")

        fun spread(y: Int): Int {
            val xs = (ink.left until ink.right).filter { !drawn[it, y].isCloseTo(COLOR_PAGE) }
            return xs.max() - xs.min()
        }
        return spread(ink.top + 1) < spread(ink.bottom - 2)
    }

    private fun ComposeUiTest.plot(): SemanticsNodeInteraction = onNodeWithTag(CHART_PLOT)

    private fun ComposeUiTest.press(key: Key) {
        plot().performKeyInput { pressKey(key) }
        waitForIdle()
    }

    private fun ComposeUiTest.stripKey(key: Key) {
        onNodeWithTag(NAVIGATOR).performKeyInput { pressKey(key) }
        waitForIdle()
    }

    /** How tall the strip of each of the nine places is. */
    private fun ComposeUiTest.strips(): List<Dp> = (1..9).map { number ->
        boundsOf(chartPlace(number)).let { it.bottom - it.top }
    }

    /** A mouse pressed in the middle of the plot and dragged [by], in two moves, and let go. */
    private fun ComposeUiTest.drag(by: Offset) {
        plot().performMouseInput {
            moveTo(center)
            press()
            moveBy(by / 2f)
            moveBy(by / 2f)
            release()
        }
        waitForIdle()
    }

    /** A wheel turned by [notches] over the middle of the plot, with the clock driven by hand. */
    private fun ComposeUiTest.wheel(
        notches: Float,
        wheel: ScrollWheel
    ) {
        advanceTimeByFrame()
        plot().performMouseInput {
            moveTo(center)
            scroll(notches, wheel)
        }
        advanceTimeBy(A_WHILE)
    }

    private companion object {
        const val NAVIGATOR = "$CHART.Navigator"
        const val BACK = "$CHART.Zoom_back"
        const val ON = "$CHART.Zoom_on"

        /** Floats are told apart by more than this, and shares of a strip a mouse is dragged along by this. */
        const val HAIR = 1e-3f
        const val NEAR_SHARE = 0.012f

        /** Heights in dp are told apart by more than this. */
        const val A_DP = 1f

        /** How far from the plot's middle each of two fingers goes down, and how far they go along it, in pixels. */
        const val NEAR = 40f
        const val ALONG = 60f

        /** The most a pointer moves before it drags, in pixels: more than any platform's. */
        const val SLOP = 24f

        /** How long a wheel's turn is let run, in milliseconds. */
        const val A_WHILE = 1_000L

        /** How many pixels the colour page has to a dp. */
        const val PIXELS = 4

        /** How tall the page around the chart is that scrolls. */
        val PAGE = 400.dp
    }
}
