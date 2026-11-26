package com.pantrixui.android.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.ScrollWheel
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.cartesian.PantrixChart
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.common.WHOLE
import com.pantrixui.android.components.chart.common.share
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Looking closer at a chart: the part of its places that is in view, as its state keeps it, and what the keys, a
 * wheel, two fingers and a mouse's drag do to it.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartZoomTest {
    /** Nine places an eighth of the way apart: the third a quarter of the way along, the fifth half. */
    private val nine = (1..9).map { "P$it" to it * 40 }

    private fun line(): List<ChartSeries> =
        listOf(LineSeries("v", "Visits", nine, x = { it.first }, y = { it.second }))

    /** The tests' chart of nine places, with nothing written around its plot and no legend. */
    @Composable
    private fun Nine(
        state: ChartState,
        zoom: ChartZoom? = ChartZoom(),
        tooltip: ChartTooltip? = null
    ) {
        Visits(
            series = line(),
            xAxis = null,
            yAxis = null,
            legend = null,
            tooltip = tooltip,
            zoom = zoom,
            state = state
        )
    }

    private fun assertPart(
        from: Float,
        to: Float,
        state: ChartState,
        what: String
    ) {
        val part = state.window
        val close = abs(part.start - from) < HAIR && abs(part.endInclusive - to) < HAIR
        assertTrue(close, "$what: $part, and not $from..$to")
    }

    /** A state shows all its places until it is told a part of them, and takes any two ends for one. */
    @Test
    fun a_state_keeps_the_part_in_view() {
        val state = ChartState(setOf("a"))
        assertEquals(0f..1f, state.window)
        assertFalse(state.zoomed, "a new state is looked at closer")
        state.zoomTo(0.75f, 0.25f)
        assertPart(0.25f, 0.75f, state, "two ends the other way round")
        assertTrue(state.zoomed, "a state with a part in view")
        assertEquals(setOf("a"), state.hidden, "looking closer hides nothing")
        state.zoomTo(-1f, 2f)
        assertEquals(0f..1f, state.window, "more than the whole is the whole")
        assertFalse(state.zoomed)
        state.zoomTo(0.3f, 0.3f)
        assertEquals(0.001f, state.window.share, HAIR / 10, "a point is a thousandth of the places")
        state.resetZoom()
        assertEquals(0f..1f, state.window)
        assertFalse(state.zoomed, "a state that was reset")
    }

    /** The part in view outlives the screen with the hidden series, and a state that shows all comes back so. */
    @Test
    fun the_part_in_view_outlives_the_screen() {
        fun kept(state: ChartState): ChartState {
            val saved = with(ChartState.Saver) { SaverScope { true }.save(state) }
            return checkNotNull(ChartState.Saver.restore(checkNotNull(saved)))
        }
        val part = kept(ChartState(setOf("desktop", "0.5")).apply { zoomTo(0.25f, 0.5f) })
        assertPart(0.25f, 0.5f, part, "the part")
        assertEquals(setOf("desktop", "0.5"), part.hidden, "the hidden series, one of them named like a number")
        val all = kept(ChartState(setOf("mobile")))
        assertEquals(0f..1f, all.window)
        assertFalse(all.zoomed, "a state that showed all its places")
        assertEquals(setOf("mobile"), all.hidden)
        assertNull(kept(ChartState()).selection, "what is pointed at is of the moment")
        assertEquals(emptySet(), kept(ChartState()).hidden)
    }

    /** A zoom says how close a chart may be looked at: once, which is not at all, or closer. */
    @Test
    fun a_zoom_says_how_close() {
        assertEquals(0.05f, ChartZoom().least, HAIR / 10, "told nothing, twenty times: a twentieth")
        assertEquals(0.25f, ChartZoom(closest = 4f).least)
        assertEquals(1f, ChartZoom(closest = 1f).least)
        assertFailsWith<IllegalArgumentException> { ChartZoom(closest = 0.5f) }
        assertEquals(ChartZoom(closest = 4f), ChartZoom(closest = 4f))
        assertEquals(ChartZoom(closest = 4f).hashCode(), ChartZoom(closest = 4f).hashCode())
        assertNotEquals(ChartZoom(closest = 4f), ChartZoom(closest = 5f))
        assertTrue("closest=4.0" in ChartZoom(closest = 4f).toString() || "closest=4" in ChartZoom(4f).toString())
    }

    /** A chart that is given no zoom takes no key for looking closer: they are left to what it stands in. */
    @Test
    fun a_chart_given_no_zoom_leaves_the_keys_alone() = runComposeUiTest {
        val state = ChartState()
        val heard = mutableListOf<Key>()
        setKeyboardContent { TestTheme { KeysHeard(heard::add) { Nine(state, zoom = null) } } }
        plot().requestFocus()
        val keys = listOf(Key.Equals, Key.Plus, Key.NumPadAdd, Key.Minus, Key.NumPadSubtract, Key.Zero, Key.NumPad0)
        keys.forEach { press(it) }
        assertEquals(0f..1f, state.window)
        assertEquals(keys, heard, "the keys a chart with no zoom left alone")
    }

    /**
     * Plus looks closer and minus further off, by a half each press, about the place that is pointed at: it stays
     * where it is on the screen. Nought shows all the places again. Each press is reported.
     */
    @Test
    fun the_keys_look_closer_about_the_place_that_is_pointed_at() = runComposeUiTest {
        val state = ChartState()
        val heard = mutableListOf<Key>()
        val analytics = RecordingAnalytics()
        setKeyboardContent {
            TestTheme(analytics = analytics) {
                KeysHeard(heard::add) { Nine(state) }
            }
        }
        plot().requestFocus()
        // A chart that shows all its places has nothing to show again: nought is not its key then.
        press(Key.Zero)
        assertEquals(listOf(Key.Zero), heard)
        repeat(3) { press(Key.DirectionRight) }
        assertEquals(ChartSelection("P3"), state.selection)
        press(Key.Equals)
        // Two thirds of the places, the third of them a quarter of the way along the part as along the whole.
        assertPart(1f / 12f, 0.75f, state, "a press of plus")
        press(Key.NumPadAdd)
        assertPart(0.25f - 1f / 9f, 0.25f + 1f / 3f, state, "another")
        press(Key.Minus)
        assertPart(1f / 12f, 0.75f, state, "a press of minus")
        press(Key.NumPadSubtract)
        assertEquals(0f..1f, state.window, "as far off as it was to begin with")
        assertFalse(state.zoomed, "in twice and out twice leaves a part in view")
        press(Key.Plus)
        press(Key.NumPad0)
        assertEquals(0f..1f, state.window, "nought shows all the places")
        press(Key.Equals)
        press(Key.Zero)
        assertEquals(0f..1f, state.window)
        assertEquals(listOf(Key.Zero), heard, "the keys the chart did not take")
        val told = listOf("in", "in", "out", "out", "in", "all", "in", "all")
        assertEquals(told.map { PantrixUiEvent("Chart", "zoom", CHART, null, mapOf("to" to it)) }, analytics.events)
    }

    /** With no place pointed at, or with one that is out of view, the keys look closer about the middle. */
    @Test
    fun the_keys_look_closer_about_the_middle_of_what_is_in_view() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent { TestTheme { Nine(state) } }
        plot().requestFocus()
        press(Key.Equals)
        assertPart(1f / 6f, 5f / 6f, state, "no place pointed at")
        state.zoomTo(0.5f, 1f)
        state.selection = ChartSelection("P1")
        waitForIdle()
        press(Key.Equals)
        assertPart(0.75f - 1f / 6f, 0.75f + 1f / 6f, state, "a place out of view pointed at")
    }

    /** A chart is looked at no closer than its zoom lets it. */
    @Test
    fun a_chart_is_looked_at_no_closer_than_its_zoom_says() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent { TestTheme { Nine(state, zoom = ChartZoom(closest = 2f)) } }
        plot().requestFocus()
        repeat(4) { press(Key.Equals) }
        assertPart(0.25f, 0.75f, state, "twice as close and no closer")
    }

    /** The arrows go to no place that is out of sight: the part in view moves as little as shows the place. */
    @Test
    fun the_arrows_bring_the_place_they_go_to_into_view() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent { TestTheme { Nine(state) } }
        state.zoomTo(0f, 0.25f)
        waitForIdle()
        plot().requestFocus()
        press(Key.MoveEnd)
        assertEquals(ChartSelection("P9"), state.selection)
        assertPart(0.75f, 1f, state, "the last place")
        press(Key.MoveHome)
        assertPart(0f, 0.25f, state, "the first place")
        press(Key.DirectionRight)
        assertPart(0f, 0.25f, state, "the second place, which is in view")
        press(Key.DirectionRight)
        // The third place is at the part's end, with half of its band past it: a sixteenth of the places.
        assertPart(0.0625f, 0.3125f, state, "the third place, half of which is not")
        press(Key.DirectionLeft)
        assertPart(0.0625f, 0.3125f, state, "back to the second, which is in view still")
        press(Key.DirectionLeft)
        assertPart(0f, 0.25f, state, "back to the first")
    }

    /**
     * The strips a screen reader finds the places by stay inside the plot: a place that is out of sight has a
     * strip as wide as nothing, and those in view share the plot between them.
     */
    @Test
    fun a_place_out_of_sight_has_no_strip() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Nine(state) } }
        val all = strips()
        state.zoomTo(0.25f, 0.75f)
        waitForIdle()
        val part = strips()
        val plot = all.sumOf { it.value.toDouble() }.toFloat()
        assertEquals(listOf(0f, 0f), listOf(part[0].value, part[1].value), "the first two places")
        assertEquals(listOf(0f, 0f), listOf(part[7].value, part[8].value), "the last two")
        // Five places in view: three with a quarter of the plot each, and the two at its sides with half of that.
        assertEquals(plot / 4f, part[4].value, A_DP)
        assertEquals(plot / 8f, part[2].value, A_DP)
        assertEquals(plot / 8f, part[6].value, A_DP)
        assertEquals(plot, part.sumOf { it.value.toDouble() }.toFloat(), A_DP, "the strips in view fill the plot")
    }

    /**
     * What stands before the part in view and after it is cut at the plot's sides: the line goes on to the places
     * that are out of sight, and ends where the plot does.
     */
    @Test
    fun what_is_out_of_view_is_cut_at_the_plots_sides() = runComposeUiTest {
        val state = ChartState()
        setContent {
            ColorPage(colors = TOLD_APART) {
                Visits(
                    series = line(),
                    modifier = Modifier.height(SMALL_TALL),
                    width = SMALL_WIDE,
                    xAxis = null,
                    yAxis = null,
                    legend = null,
                    tooltip = null,
                    zoom = ChartZoom(),
                    state = state
                )
            }
        }
        val colour = TOLD_APART.chart[0]
        // The plot's sides, in the picture's pixels: where the strip of the first place begins and the last's ends.
        val box = boundsOf(CHART_PLOT)
        val left = ((boundsOf(chartPlace(1)).left - box.left).value * PIXELS).roundToInt()
        val right = ((boundsOf(chartPlace(9)).right - box.left).value * PIXELS).roundToInt()
        val all = assertNotNull(drawnAs(CHART_PLOT).boundsOf(colour), "no line")
        // The marks on the first place and the last stand half past the plot's sides, in the room it keeps there.
        assertTrue(all.left < left - 1 && all.right > right + 1, "all the places: $all in $left..$right")
        state.zoomTo(0.25f, 0.75f)
        waitForIdle()
        val part = assertNotNull(drawnAs(CHART_PLOT).boundsOf(colour), "no line of the part in view")
        assertTrue(abs(part.left - left) <= 1 && abs(part.right - right) <= 1, "a part: $part in $left..$right")
        // The line climbs from place to place: at the plot's sides it is where the third and the seventh are.
        assertTrue(part.height < all.height * 0.7f, "a part of a climbing line is not as tall: $part of $all")
    }

    /** The tooltip of a place that is pointed at and out of sight is not shown: it has nothing to stand beside. */
    @Test
    fun the_tooltip_of_a_place_out_of_sight_is_not_shown() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Nine(state, tooltip = ChartTooltip()) } }
        state.zoomTo(0f, 0.25f)
        state.selection = ChartSelection("P9")
        waitForIdle()
        onNodeWithTag(CHART_TOOLTIP).assertDoesNotExist()
        state.selection = ChartSelection("P2")
        waitForIdle()
        onNodeWithTag(CHART_TOOLTIP).assertExists()
        state.zoomTo(0.75f, 1f)
        waitForIdle()
        onNodeWithTag(CHART_TOOLTIP).assertDoesNotExist()
    }

    /**
     * Two fingers moved apart look closer about the point between them, and moved along the plot together they
     * take the places with them. One finger points, as it does in any chart.
     */
    @Test
    fun two_fingers_look_closer_and_take_the_places_along() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Nine(state) } }
        val wide = with(density) { strips().sumOf { it.value.toDouble() }.dp.toPx() }
        plot().performTouchInput {
            down(0, center - Offset(NEAR, 0f))
            down(1, center + Offset(NEAR, 0f))
            updatePointerTo(0, center - Offset(2 * NEAR, 0f))
            updatePointerTo(1, center + Offset(2 * NEAR, 0f))
            move()
            up(0)
            up(1)
        }
        waitForIdle()
        assertPart(0.25f, 0.75f, state, "twice as far apart, about the middle")
        assertNull(state.selection, "two fingers point at nothing")
        plot().performTouchInput {
            down(0, center - Offset(NEAR, 0f))
            down(1, center + Offset(NEAR, 0f))
            updatePointerTo(0, center - Offset(NEAR - ALONG, 0f))
            updatePointerTo(1, center + Offset(NEAR + ALONG, 0f))
            move()
            up(0)
            up(1)
        }
        waitForIdle()
        // Towards the plot's end: the earlier places come into view, as far as the fingers went.
        val moved = ALONG / wide * 0.5f
        assertPart(0.25f - moved, 0.75f - moved, state, "moved along together")
        // One finger still points at the place it is on, and moves nothing.
        val before = state.window
        val place = overPlace(5)
        plot().performTouchInput {
            down(place)
            moveBy(Offset(ALONG, 0f))
            moveBy(Offset(ALONG, 0f))
            up()
        }
        waitForIdle()
        assertEquals(before, state.window, "a finger moved the places")
        assertTrue(state.selection != null, "a finger dragged along the plot points at nothing")
    }

    /**
     * From the right the places run the other way, and the point between two fingers is as far along them as it
     * is from the plot's right: looked at closer about a quarter of the way from there, that place stays.
     */
    @Test
    fun two_fingers_look_closer_about_the_point_between_them_from_the_right() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme(locale = PantrixLocale.Arabic) { Nine(state) } }
        val wide = with(density) { strips().sumOf { it.value.toDouble() }.dp.toPx() }
        plot().performTouchInput {
            // A quarter of the plot from its middle towards the right: a quarter of the way along the places.
            val between = center + Offset(wide / 4f, 0f)
            down(0, between - Offset(NEAR, 0f))
            down(1, between + Offset(NEAR, 0f))
            updatePointerTo(0, between - Offset(2 * NEAR, 0f))
            updatePointerTo(1, between + Offset(2 * NEAR, 0f))
            move()
            up(0)
            up(1)
        }
        waitForIdle()
        assertPart(0.125f, 0.625f, state, "twice as close about a quarter of the way")
    }

    /**
     * A part that is in view already is looked at closer about the place under the fingers, by where that place
     * is among all the places and not among those in view.
     */
    @Test
    fun two_fingers_look_closer_at_a_part_that_is_in_view() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Nine(state) } }
        state.zoomTo(0.5f, 1f)
        waitForIdle()
        plot().performTouchInput {
            down(0, center - Offset(NEAR, 0f))
            down(1, center + Offset(NEAR, 0f))
            updatePointerTo(0, center - Offset(2 * NEAR, 0f))
            updatePointerTo(1, center + Offset(2 * NEAR, 0f))
            move()
            up(0)
            up(1)
        }
        waitForIdle()
        // The middle of the later half is three quarters of the way along the places.
        assertPart(0.625f, 0.875f, state, "twice as close about the middle of the later half")
    }

    /**
     * A chart that is given no zoom shows the part its state says, which a screen can set, and no pointer and no
     * key of its own changes it.
     */
    @Test
    fun a_chart_with_no_zoom_shows_the_part_its_state_says_and_keeps_it() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent { TestTheme { Nine(state, zoom = null) } }
        state.zoomTo(0.5f, 1f)
        waitForIdle()
        val part = strips()
        assertEquals(0f, part[0].value, "the first place of a chart whose state shows its later half")
        assertTrue(part[8].value > 0f, "and its last")
        drag(by = ALONG)
        assertPart(0.5f, 1f, state, "a mouse's drag")
        plot().requestFocus()
        press(Key.Equals)
        press(Key.Zero)
        assertPart(0.5f, 1f, state, "the keys")
        mainClock.autoAdvance = false
        wheel(1f, ScrollWheel.Horizontal)
        assertPart(0.5f, 1f, state, "a wheel turned along the places")
    }

    /**
     * A wheel's turn that is the chart's is not the page's too: a page that scrolls sideways stays where it is
     * while the chart moves along its places, and scrolls when the chart has nowhere to go.
     */
    @Test
    fun a_turn_the_chart_takes_is_not_the_pages_too() = runComposeUiTest {
        val state = ChartState()
        val page = ScrollState(0)
        setContent {
            TestTheme {
                Box(Modifier.width(CHART_WIDTH).horizontalScroll(page)) {
                    Box(Modifier.width(CHART_WIDTH * 3)) { Nine(state) }
                }
            }
        }
        state.zoomTo(0.2f, 0.6f)
        waitForIdle()
        mainClock.autoAdvance = false
        wheel(1f, ScrollWheel.Horizontal)
        assertPart(0.28f, 0.68f, state, "the chart moved along its places")
        assertEquals(0, page.value, "the page under a turn the chart took")
        state.resetZoom()
        wheel(1f, ScrollWheel.Horizontal)
        assertEquals(0f..1f, state.window)
        assertTrue(page.value > 0, "the page under a turn the chart left alone")
    }

    /** Two fingers on a chart that is given no zoom do nothing to it. */
    @Test
    fun two_fingers_do_nothing_to_a_chart_with_no_zoom() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Nine(state, zoom = null) } }
        plot().performTouchInput {
            down(0, center - Offset(NEAR, 0f))
            down(1, center + Offset(NEAR, 0f))
            updatePointerTo(0, center - Offset(2 * NEAR, 0f))
            updatePointerTo(1, center + Offset(2 * NEAR, 0f))
            move()
            up(0)
            up(1)
        }
        waitForIdle()
        assertEquals(0f..1f, state.window)
    }

    /**
     * A mouse, which points by being over the plot, takes the places with it as it drags a chart that has a part
     * in view. One that shows all its places has nowhere to go.
     */
    @Test
    fun a_mouse_drags_the_places_of_a_part_in_view() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Nine(state) } }
        val wide = with(density) { strips().sumOf { it.value.toDouble() }.dp.toPx() }
        drag(by = ALONG)
        assertEquals(0f..1f, state.window, "a drag on a chart that shows all its places")
        state.zoomTo(0.5f, 1f)
        waitForIdle()
        drag(by = ALONG)
        // Dragged towards the plot's end, the earlier places come into view: as far as the mouse went, to the
        // little a mouse moves before it drags.
        val moved = 0.5f - state.window.start
        assertTrue(abs(moved - ALONG / wide * 0.5f) < SLOP / wide, "the places went ${moved * wide * 2} of $ALONG")
        assertEquals(0.5f, state.window.share, HAIR, "as close as it was")
        drag(by = -3 * ALONG)
        assertPart(0.5f, 1f, state, "dragged back, and no further than the last place")
    }

    /** In a language read from the right the later places are at the left, and a drag goes the other way. */
    @Test
    fun a_mouse_drags_the_places_from_the_right() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme(locale = PantrixLocale.Arabic) { Nine(state) } }
        val wide = with(density) { strips().sumOf { it.value.toDouble() }.dp.toPx() }
        state.zoomTo(0f, 0.5f)
        waitForIdle()
        drag(by = ALONG)
        val moved = state.window.start
        assertTrue(abs(moved - ALONG / wide * 0.5f) < SLOP / wide, "the places went ${moved * wide * 2} of $ALONG")
    }

    /**
     * A wheel turned along the places moves a part that is in view along them, and one turned down the page, with
     * no key held, is left to the page.
     */
    @Test
    fun a_wheel_turned_along_the_places_moves_the_part_in_view() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Nine(state) } }
        state.zoomTo(0.2f, 0.6f)
        waitForIdle()
        mainClock.autoAdvance = false
        wheel(1f, ScrollWheel.Horizontal)
        assertPart(0.28f, 0.68f, state, "a notch onwards")
        wheel(-2f, ScrollWheel.Horizontal)
        assertPart(0.12f, 0.52f, state, "two notches back")
        wheel(1f, ScrollWheel.Vertical)
        assertPart(0.12f, 0.52f, state, "a notch down the page")
        state.resetZoom()
        wheel(1f, ScrollWheel.Horizontal)
        assertEquals(0f..1f, state.window, "a chart that shows all its places")
    }

    /** From the right, a turn towards the right goes back along the places. */
    @Test
    fun a_wheel_turned_along_the_places_goes_the_other_way_from_the_right() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme(locale = PantrixLocale.Arabic) { Nine(state) } }
        state.zoomTo(0.2f, 0.6f)
        waitForIdle()
        mainClock.autoAdvance = false
        wheel(1f, ScrollWheel.Horizontal)
        assertPart(0.12f, 0.52f, state, "a notch towards the right")
    }

    /**
     * Two charts that are given one state are looked at closer together: the part of its places that one shows
     * is the part the other shows.
     */
    @Test
    fun two_charts_with_one_state_are_looked_at_closer_together() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent {
            TestTheme {
                Column {
                    Nine(state)
                    Box(Modifier.width(CHART_WIDTH).height(OTHER_TALL)) {
                        PantrixChart(line(), legend = null, zoom = ChartZoom(), state = state, tagKey = "other")
                    }
                }
            }
        }

        fun other(number: Int): Dp = boundsOf("Chart_other.Point_$number").let { it.right - it.left }
        assertTrue(other(1) > 0.dp, "the other chart's first place to begin with")
        plot().requestFocus()
        press(Key.MoveEnd)
        repeat(3) { press(Key.Equals) }
        assertTrue(state.window.start > 0.5f, "looked at closer about the last place: ${state.window}")
        assertEquals(0.dp, other(1), "the other chart's first place")
        assertTrue(other(9) > 0.dp, "and its last")
        onNodeWithTag("Chart_other.Plot").requestFocus()
        onNodeWithTag("Chart_other.Plot").performKeyInput { pressKey(Key.Zero) }
        waitForIdle()
        assertEquals(0f..1f, state.window, "nought on the other chart")
        assertTrue(strips().first() > 0.dp, "the first chart's first place")
    }

    /** Hears the keys that what it holds did not take: what is left for a page around a chart. */
    @Composable
    private fun KeysHeard(
        onKey: (Key) -> Unit,
        content: @Composable () -> Unit
    ) {
        Box(
            Modifier.onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) onKey(event.key)
                false
            }
        ) {
            content()
        }
    }

    private fun ComposeUiTest.plot(): SemanticsNodeInteraction = onNodeWithTag(CHART_PLOT)

    private fun ComposeUiTest.press(key: Key) {
        plot().performKeyInput { pressKey(key) }
        waitForIdle()
    }

    /** How wide the strip of each of the nine places is. */
    private fun ComposeUiTest.strips(): List<Dp> = (1..9).map { number ->
        boundsOf(chartPlace(number)).let { it.right - it.left }
    }

    /** A mouse pressed in the middle of the plot and dragged [by] along it, in two moves, and let go. */
    private fun ComposeUiTest.drag(by: Float) {
        plot().performMouseInput {
            moveTo(center)
            press()
            moveBy(Offset(by / 2f, 0f))
            moveBy(Offset(by / 2f, 0f))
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
        /** Floats are told apart by more than this. */
        const val HAIR = 1e-3f

        /** Widths in dp are told apart by more than this. */
        const val A_DP = 1f

        /** How far from the plot's middle each of two fingers goes down, and how far they go along it, in pixels. */
        const val NEAR = 40f
        const val ALONG = 60f

        /** The most a pointer moves before it drags, in pixels: more than any platform's. */
        const val SLOP = 24f

        /** Long enough for a wheel's turn to be done with. */
        const val A_WHILE = 1_000L

        /** How tall the second of two charts is. */
        val OTHER_TALL = 160.dp

        /** How many pixels the colour page has to a dp, and a chart that fits it. */
        const val PIXELS = 4
        val SMALL_WIDE = 200.dp
        val SMALL_TALL = 150.dp
    }
}
