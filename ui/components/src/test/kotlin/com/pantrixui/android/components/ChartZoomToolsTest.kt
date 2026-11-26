package com.pantrixui.android.components

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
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
import com.pantrixui.android.components.chart.area.PantrixAreaChart
import com.pantrixui.android.components.chart.bar.PantrixBarChart
import com.pantrixui.android.components.chart.candlestick.PantrixCandlestickChart
import com.pantrixui.android.components.chart.cartesian.BarSeries
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.ChartStacking
import com.pantrixui.android.components.chart.cartesian.ChartValue
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.cartesian.PART_TINT
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.line.PantrixLineChart
import com.pantrixui.android.components.chart.range.PantrixRangeChart
import com.pantrixui.android.components.chart.waterfall.PantrixWaterfallChart
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.platform.PantrixPointerIcons
import com.pantrixui.android.testing.RecordingAnalytics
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
 * What a chart that can be looked at closer has beside its plot: the row of buttons that look closer and move
 * along, and the navigator, the strip under the plot on which the part in view is marked and moved.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every tool beside a plot that looks closer: its row of buttons and its navigator.
class ChartZoomToolsTest {
    /** Nine places an eighth of the way apart: the third a quarter of the way along, the fifth half. */
    private val nine = (1..9).map { "P$it" to it * 40 }

    private fun line(): List<ChartSeries> =
        listOf(LineSeries("v", "Visits", nine, x = { it.first }, y = { it.second }))

    /** The tests' chart of nine places, with nothing written around its plot and no legend. */
    @SuppressLint("ModifierParameter") // The helper's own modifier, given by name where a test needs it.
    @Composable
    private fun Nine(
        state: ChartState,
        zoom: ChartZoom? = ChartZoom(),
        modifier: Modifier = Modifier,
        width: Dp = CHART_WIDTH
    ) {
        Visits(
            series = line(),
            modifier = modifier,
            width = width,
            xAxis = null,
            yAxis = null,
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

    /** A chart has the buttons and the navigator its zoom says, and one with no zoom has neither. */
    @Test
    fun a_chart_has_the_buttons_and_the_navigator_its_zoom_says() = runComposeUiTest {
        var zoom by mutableStateOf<ChartZoom?>(null)
        setContent { TestTheme { Nine(ChartState(), zoom) } }
        onNodeWithTag(ROW).assertDoesNotExist()
        onNodeWithTag(NAVIGATOR).assertDoesNotExist()
        zoom = ChartZoom()
        waitForIdle()
        onNodeWithTag(ROW).assertExists()
        onNodeWithTag(NAVIGATOR).assertDoesNotExist()
        zoom = ChartZoom(buttons = false, navigator = true)
        waitForIdle()
        onNodeWithTag(ROW).assertDoesNotExist()
        onNodeWithTag(NAVIGATOR).assertExists()
        zoom = ChartZoom(navigator = true)
        waitForIdle()
        onNodeWithTag(ROW).assertExists()
        onNodeWithTag(NAVIGATOR).assertExists()
    }

    /**
     * The buttons stand above the plot's box, a gap from it, at the side lines end at. A chart that is told no
     * height is as much taller as they are; one that is told its height gives them of its own.
     */
    @Test
    fun the_buttons_stand_above_the_plot_at_the_side_lines_end_at() = runComposeUiTest {
        var tall by mutableStateOf<Dp?>(null)
        var locale by mutableStateOf(PantrixLocale.English)
        setContent {
            TestTheme(locale = locale) { Nine(ChartState(), modifier = tall?.let { Modifier.height(it) } ?: Modifier) }
        }
        val chart = boundsOf(CHART)
        val row = boundsOf(ROW)
        val plot = boundsOf(CHART_PLOT)
        // A phone's chart is 220 tall where it is told nothing, its buttons 28, and the gap 8.
        assertEquals(256.dp, chart.bottom - chart.top, "the chart")
        assertEquals(220.dp, plot.bottom - plot.top, "the plot's box")
        assertEquals(28.dp, row.bottom - row.top, "the row")
        assertEquals(chart.top, row.top)
        assertEquals(row.bottom + 8.dp, plot.top, "a gap between the row and the plot")
        assertEquals(chart.right, row.right, "at the end of the lines")
        // Five buttons, 28 each and 4 between them.
        assertEquals(156.dp, row.right - row.left)
        tall = 300.dp
        waitForIdle()
        val told = boundsOf(CHART_PLOT)
        assertEquals(264.dp, told.bottom - told.top, "the plot's box in a chart of 300")
        locale = PantrixLocale.Arabic
        waitForIdle()
        assertEquals(boundsOf(CHART).left, boundsOf(ROW).left, "from the right, at the left")
    }

    /**
     * The navigator lies under the plot's box, a gap from it and as wide as it, as tall as the style says: a
     * chart that is told no height is as much taller.
     */
    @Test
    fun the_navigator_lies_under_the_plot_as_wide_as_its_box() = runComposeUiTest {
        var zoom by mutableStateOf(ChartZoom(navigator = true))
        setContent { TestTheme { Nine(ChartState(), zoom) } }
        val chart = boundsOf(CHART)
        val plot = boundsOf(CHART_PLOT)
        val strip = boundsOf(NAVIGATOR)
        // The buttons and their gap, the plot's box, a gap and the strip.
        assertEquals((36 + 220 + 8 + 44).dp, chart.bottom - chart.top, "the chart")
        assertEquals(220.dp, plot.bottom - plot.top, "the plot's box")
        assertEquals(plot.bottom + 8.dp, strip.top, "a gap between the plot and the strip")
        assertEquals(44.dp, strip.bottom - strip.top, "the strip")
        assertEquals(chart.bottom, strip.bottom)
        assertEquals(plot.left to plot.right, strip.left to strip.right, "as wide as the plot's box")
        zoom = ChartZoom(buttons = false, navigator = true)
        waitForIdle()
        assertEquals((220 + 8 + 44).dp, boundsOf(CHART).let { it.bottom - it.top }, "with no buttons")
        assertEquals(boundsOf(CHART).top, boundsOf(CHART_PLOT).top)
    }

    /**
     * Asked how tall it would be, as a row that is as tall as its tallest does, a chart says its plot with its
     * buttons and its navigator: each with its gap, and neither where its zoom has none.
     */
    @Test
    fun a_chart_says_how_tall_it_would_be_with_what_looks_closer_at_it() = runComposeUiTest {
        var zoom by mutableStateOf<ChartZoom?>(null)
        setContent {
            TestTheme {
                Row(Modifier.width(CHART_WIDTH).height(IntrinsicSize.Min).testTag(ROW_OF_ONE)) {
                    Nine(ChartState(), zoom)
                }
            }
        }

        fun tall(): Dp = boundsOf(ROW_OF_ONE).let { it.bottom - it.top }
        assertEquals(220.dp, tall(), "a chart with no zoom")
        zoom = ChartZoom()
        waitForIdle()
        assertEquals((220 + 28 + 8).dp, tall(), "with its buttons")
        zoom = ChartZoom(buttons = false, navigator = true)
        waitForIdle()
        assertEquals((220 + 44 + 8).dp, tall(), "with its navigator")
        zoom = ChartZoom(navigator = true)
        waitForIdle()
        assertEquals((220 + 28 + 8 + 44 + 8).dp, tall(), "with both")
        assertEquals(tall(), boundsOf(CHART).let { it.bottom - it.top }, "and the chart is as tall as it said")
    }

    /** A zoom button that has the focus shows the focus ring, as any button does. */
    @Test
    fun a_zoom_button_with_the_focus_shows_its_ring() = runComposeUiTest {
        setKeyboardContent {
            ColorPage(colors = TOLD_APART) {
                Nine(ChartState(), modifier = Modifier.height(SMALL_TALL), width = SMALL_WIDE)
            }
        }
        val among = listOf(TOLD_APART.focusRing, TOLD_APART.textSecondary, TOLD_APART.borderHover)
        assertEquals(setOf(TOLD_APART.focusRing), ringOf(stand = IN, focus = IN, among = among))
    }

    /**
     * Each button says what it does, in the reader's language, and one that has nothing to do says that it is
     * disabled: at first all but the one that looks closer.
     */
    @Test
    fun the_buttons_say_what_they_do_and_which_have_nothing_to_do() = runComposeUiTest {
        val state = ChartState()
        var locale by mutableStateOf(PantrixLocale.English)
        setContent { TestTheme(locale = locale) { Nine(state) } }
        val english = listOf("Scroll back", "Scroll forward", "Zoom out", "Zoom in", "Reset zoom")
        assertEquals(english, BUTTONS.map(::saidOf))
        assertEquals(setOf(BACK, ON, OUT, ALL), disabled(), "while all the places are in view")
        state.zoomTo(0.25f, 0.75f)
        waitForIdle()
        assertEquals(emptySet(), disabled(), "a part in the middle")
        // A twentieth of the places is as close as the chart is looked at.
        state.zoomTo(0f, 0.05f)
        waitForIdle()
        assertEquals(setOf(BACK, IN), disabled(), "the closest part, at the start")
        state.zoomTo(0.9f, 1f)
        waitForIdle()
        assertEquals(setOf(ON), disabled(), "a part at the end")
        locale = PantrixLocale.Turkish
        waitForIdle()
        val turkish = listOf("Geri kaydır", "İleri kaydır", "Uzaklaştır", "Yakınlaştır", "Yakınlaştırmayı sıfırla")
        assertEquals(turkish, BUTTONS.map(::saidOf))
    }

    /**
     * The buttons look closer and further off by a half, about the middle of what is in view, move it a quarter
     * of itself along the places, and show all the places again. Each press is reported, and a press on a button
     * that has nothing to do is none.
     */
    @Test
    fun the_buttons_look_closer_and_move_along() = runComposeUiTest {
        val state = ChartState()
        val analytics = RecordingAnalytics()
        setContent { TestTheme(analytics = analytics) { Nine(state) } }
        press(OUT)
        press(BACK)
        press(ALL)
        assertEquals(0f..1f, state.window, "buttons with nothing to do")
        assertEquals(emptyList(), analytics.events)
        press(IN)
        assertPart(1f / 6f, 5f / 6f, state, "closer")
        press(IN)
        assertPart(0.5f - 2f / 9f, 0.5f + 2f / 9f, state, "closer again")
        press(BACK)
        assertPart(0.5f - 3f / 9f, 0.5f + 1f / 9f, state, "back by a quarter of four ninths")
        press(ON)
        press(ON)
        assertPart(0.5f - 1f / 9f, 0.5f + 3f / 9f, state, "on by two quarters")
        press(OUT)
        // Two thirds of the places about the middle of the part, which is eleven eighteenths of the way along.
        assertPart(11f / 18f - 1f / 3f, 11f / 18f + 1f / 3f, state, "further off")
        press(ALL)
        assertEquals(0f..1f, state.window, "all the places")
        val told = listOf("in", "in", "back", "on", "on", "out", "all")
        assertEquals(told.map { PantrixUiEvent("Chart", "zoom", CHART, null, mapOf("to" to it)) }, analytics.events)
    }

    /**
     * A button that has nothing left to do stays where the keys found it: the one that looks closer keeps the
     * focus at the closest, and a press of it does nothing more.
     */
    @Test
    fun a_button_with_nothing_left_to_do_keeps_the_focus() = runComposeUiTest {
        val state = ChartState()
        val analytics = RecordingAnalytics()
        setKeyboardContent {
            TestTheme(analytics = analytics) {
                Nine(state, zoom = ChartZoom(closest = 2f))
            }
        }
        onNodeWithTag(IN).requestFocus()
        repeat(3) {
            onNodeWithTag(IN).performKeyInput { pressKey(Key.Enter) }
            waitForIdle()
        }
        assertPart(0.25f, 0.75f, state, "twice as close and no closer")
        assertEquals(setOf(IN), disabled())
        onNodeWithTag(IN).assertIsFocused()
        // By a half to two thirds of the places, and then to the half that is the closest: the third did nothing.
        assertEquals(2, analytics.events.size, "the presses that did something: ${analytics.events}")
    }

    /** A button is drawn in what the axes are written in, and faint while it has nothing to do. */
    @Test
    fun a_button_with_nothing_to_do_is_drawn_faint() = runComposeUiTest {
        val state = ChartState()
        setContent {
            ColorPage(colors = TOLD_APART) { Nine(state, modifier = Modifier.height(SMALL_TALL), width = SMALL_WIDE) }
        }
        val ink = TOLD_APART.textSecondary
        val faint = TOLD_APART.textDisabled
        assertTrue(drawnAs(IN).shows(ink) && !drawnAs(IN).shows(faint), "the button that looks closer")
        assertTrue(drawnAs(OUT).shows(faint) && !drawnAs(OUT).shows(ink), "the one that looks further off")
        state.zoomTo(0.25f, 0.75f)
        waitForIdle()
        assertTrue(BUTTONS.all { drawnAs(it).shows(ink) && !drawnAs(it).shows(faint) }, "with a part in view")
    }

    /** The navigator is the range in view to a screen reader, from the first place in view to the last. */
    @Test
    fun the_navigator_says_which_places_are_in_view() = runComposeUiTest {
        val state = ChartState()
        var locale by mutableStateOf(PantrixLocale.English)
        setContent { TestTheme(locale = locale) { Nine(state, ChartZoom(navigator = true)) } }
        assertEquals("Range in view", saidOf(NAVIGATOR))
        assertEquals("P1 to P9", stateOf(NAVIGATOR))
        state.zoomTo(0.25f, 0.75f)
        waitForIdle()
        assertEquals("P3 to P7", stateOf(NAVIGATOR))
        state.zoomTo(0.45f, 0.55f)
        waitForIdle()
        assertEquals("P5 to P5", stateOf(NAVIGATOR), "one place in view")
        locale = PantrixLocale.Turkish
        state.zoomTo(0f, 0.5f)
        waitForIdle()
        assertEquals("Görünen aralık", saidOf(NAVIGATOR))
        assertEquals("P1 – P5", stateOf(NAVIGATOR))
    }

    /**
     * On the navigator a mouse takes the part in view by its middle and moves it, takes it by an end and makes it
     * wider or narrower, no narrower than the chart is looked at closest, and where it starts outside the part
     * the part comes to it first.
     */
    @Test
    fun the_part_in_view_is_dragged_along_the_navigator() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Nine(state, ChartZoom(navigator = true)) } }
        val strip = strip()
        state.zoomTo(0.25f, 0.75f)
        waitForIdle()
        drag(strip, from = 0.5f, by = 0.1f)
        assertPart(0.35f, 0.85f, state, "taken by its middle", NEAR)
        drag(strip, from = 0.35f, by = -0.1f)
        assertPart(0.25f, 0.85f, state, "its start taken back", NEAR)
        drag(strip, from = 0.85f, by = -0.3f)
        assertPart(0.25f, 0.55f, state, "its end taken back", NEAR)
        drag(strip, from = 0.55f, by = -0.9f)
        assertPart(0.25f, 0.3f, state, "its end taken past its start: a twentieth is left", NEAR)
        drag(strip, from = 0.25f, by = 0.9f)
        assertPart(0.25f, 0.3f, state, "its start taken past its end", NEAR)
        drag(strip, from = 0.8f, by = 0.05f)
        // The part comes to the pointer, its middle under it, and goes on with it.
        assertPart(0.825f, 0.875f, state, "taken from outside it", NEAR)
        drag(strip, from = 0.85f, by = -2f)
        assertPart(0f, 0.05f, state, "taken past the first place", NEAR)
    }

    /**
     * A pointer over an end of the part in view on the navigator is one that resizes, so that the ends are found
     * before one is taken, and stays one while an end is dragged; over the middle of the part and outside it, it is
     * the arrow.
     */
    @Test
    fun a_pointer_over_an_end_of_the_part_in_view_is_one_that_resizes() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Nine(state, ChartZoom(navigator = true)) } }
        val strip = strip()
        state.zoomTo(0.25f, 0.75f)
        waitForIdle()

        fun over(at: Float): PointerIcon {
            onNodeWithTag(NAVIGATOR).performMouseInput { moveTo(Offset(strip.x(at), centerY)) }
            waitForIdle()
            val resizes = onNodeWithTag(NAVIGATOR).showsPointer(PantrixPointerIcons.ResizeHorizontal)
            assertTrue(resizes || onNodeWithTag(NAVIGATOR).showsPointer(PointerIcon.Default), "one of the two at $at")
            return if (resizes) PantrixPointerIcons.ResizeHorizontal else PointerIcon.Default
        }
        assertEquals(PantrixPointerIcons.ResizeHorizontal, over(0.25f), "over its start")
        assertEquals(PantrixPointerIcons.ResizeHorizontal, over(0.76f), "near its end")
        assertEquals(PointerIcon.Default, over(0.5f), "over its middle")
        assertEquals(PointerIcon.Default, over(0.05f), "outside it")
        // Held by its end, it stays one that resizes past where the end can follow, until it is let go.
        val way = strip.x(0.1f) - strip.x(0.75f)
        onNodeWithTag(NAVIGATOR).performMouseInput {
            moveTo(Offset(strip.x(0.75f), centerY))
            press()
            moveBy(Offset(way / 2f, 0f))
            moveBy(Offset(way / 2f, 0f))
        }
        waitForIdle()
        assertTrue(onNodeWithTag(NAVIGATOR).showsPointer(PantrixPointerIcons.ResizeHorizontal), "held past its start")
        onNodeWithTag(NAVIGATOR).performMouseInput { release() }
        waitForIdle()
        assertTrue(onNodeWithTag(NAVIGATOR).showsPointer(PointerIcon.Default), "let go outside the part")
    }

    /** A press on the navigator outside the part in view brings the part there, and one in it does nothing. */
    @Test
    fun a_press_on_the_navigator_brings_the_part_there() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Nine(state, ChartZoom(navigator = true)) } }
        val strip = strip()
        state.zoomTo(0f, 0.2f)
        waitForIdle()
        tap(strip, at = 0.7f)
        assertPart(0.6f, 0.8f, state, "a press after the part", NEAR)
        tap(strip, at = 0.65f)
        assertPart(0.6f, 0.8f, state, "a press in the part", NEAR)
        tap(strip, at = 0.98f)
        assertPart(0.8f, 1f, state, "a press near the last place", NEAR)
        tap(strip, at = 0.05f)
        assertPart(0f, 0.2f, state, "a press near the first", NEAR)
    }

    /** In a language read from the right the first place is at the strip's right, and a drag goes the other way. */
    @Test
    fun the_navigator_runs_from_the_right_in_a_language_read_from_there() = runComposeUiTest {
        val state = ChartState()
        setContent {
            TestTheme(locale = PantrixLocale.Arabic) {
                Nine(state, ChartZoom(navigator = true))
            }
        }
        val strip = strip()
        state.zoomTo(0f, 0.5f)
        waitForIdle()
        // A quarter of the way along the places is three quarters of the way from the strip's left.
        drag(strip.copy(turned = true), from = 0.25f, by = 0.1f)
        assertPart(0.1f, 0.6f, state, "taken towards the left, which is onwards", NEAR)
        drag(strip.copy(turned = true), from = 0.1f, by = -0.1f)
        assertPart(0f, 0.6f, state, "its start, at the right, taken back", NEAR)
        onNodeWithTag(NAVIGATOR).performMouseInput {
            moveTo(Offset(strip.copy(turned = true).x(0.9f), centerY))
            press()
            release()
        }
        waitForIdle()
        // Six tenths of the places, brought as near nine tenths of the way as the last place lets them.
        assertPart(0.4f, 1f, state, "a press near the strip's left", NEAR)
    }

    /** A finger drags the part in view along the navigator as a mouse does, once it has gone far enough to drag. */
    @Test
    fun a_finger_drags_the_part_in_view_too() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Nine(state, ChartZoom(navigator = true)) } }
        val strip = strip()
        state.zoomTo(0.25f, 0.75f)
        waitForIdle()
        onNodeWithTag(NAVIGATOR).performTouchInput {
            down(Offset(strip.x(0.5f), centerY))
            repeat(4) { moveBy(Offset(strip.wide * 0.05f, 0f)) }
            up()
        }
        waitForIdle()
        val moved = state.window.start - 0.25f
        assertTrue(moved > 0.1f && moved <= 0.2f + HAIR, "the part went $moved of the way, of a fifth")
        assertEquals(0.5f, state.window.endInclusive - state.window.start, HAIR, "as wide as it was")
    }

    /**
     * On the navigator the arrows move the part in view a quarter of itself, Home and End take it to the first
     * place and to the last, and plus, minus and nought do what they do on the plot. While all the places are in
     * view the arrows are left to what the chart stands in.
     */
    @Test
    fun the_keys_move_the_part_on_the_navigator() = runComposeUiTest {
        val state = ChartState()
        val heard = mutableListOf<Key>()
        val analytics = RecordingAnalytics()
        setKeyboardContent {
            TestTheme(analytics = analytics) {
                KeysHeard(heard::add) { Nine(state, ChartZoom(navigator = true)) }
            }
        }
        onNodeWithTag(NAVIGATOR).requestFocus()
        listOf(Key.DirectionRight, Key.DirectionLeft, Key.MoveHome, Key.MoveEnd).forEach { key(it) }
        assertEquals(4, heard.size, "the keys a navigator with all its places in view took: $heard")
        state.zoomTo(0.4f, 0.6f)
        waitForIdle()
        key(Key.DirectionRight)
        assertPart(0.45f, 0.65f, state, "an arrow onwards")
        key(Key.DirectionLeft)
        key(Key.DirectionLeft)
        assertPart(0.35f, 0.55f, state, "two arrows back")
        key(Key.MoveEnd)
        assertPart(0.8f, 1f, state, "End")
        key(Key.MoveHome)
        assertPart(0f, 0.2f, state, "Home")
        key(Key.Equals)
        assertPart(0.1f - 0.2f / 3f, 0.1f + 0.2f / 3f, state, "plus, about the part's middle")
        key(Key.Zero)
        assertEquals(0f..1f, state.window, "nought")
        assertEquals(4, heard.size, "the keys the navigator did not take: $heard")
        val told = listOf("on", "back", "back", "on", "back", "in", "all")
        assertEquals(told.map { PantrixUiEvent("Chart", "zoom", CHART, null, mapOf("to" to it)) }, analytics.events)
    }

    /** From the right, the arrow to the right goes back along the places. */
    @Test
    fun the_arrows_on_the_navigator_go_as_the_eye_sees_them() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent {
            TestTheme(locale = PantrixLocale.Arabic) {
                Nine(state, ChartZoom(navigator = true))
            }
        }
        state.zoomTo(0.4f, 0.6f)
        waitForIdle()
        onNodeWithTag(NAVIGATOR).requestFocus()
        key(Key.DirectionRight)
        assertPart(0.35f, 0.55f, state, "the arrow to the right")
        key(Key.DirectionLeft)
        key(Key.DirectionLeft)
        assertPart(0.45f, 0.65f, state, "two arrows to the left")
    }

    /**
     * The navigator draws the series over all the places, a tint over the part of them that is in view, and a grip
     * on each of the part's two ends.
     */
    @Test
    fun the_navigator_marks_the_part_in_view() = runComposeUiTest {
        val state = ChartState()
        setContent {
            ColorPage(colors = TOLD_APART) {
                Nine(state, ChartZoom(buttons = false, navigator = true), Modifier.height(SMALL_TALL), SMALL_WIDE)
            }
        }
        // The strip in the picture's pixels: where the first place's strip begins, and as wide as all nine.
        val box = boundsOf(CHART_PLOT)
        val left = (boundsOf(chartPlace(1)).left - box.left).value * PIXELS
        val wide = (boundsOf(chartPlace(9)).right - boundsOf(chartPlace(1)).left).value * PIXELS

        fun at(share: Float): Int = (left + share * wide).roundToInt()
        state.zoomTo(0.25f, 0.75f)
        waitForIdle()
        val drawn = drawnAs(NAVIGATOR)
        val mark = TOLD_APART.borderHover
        val tint = mark.copy(alpha = PART_TINT).compositeOver(COLOR_PAGE)
        val middle = drawn.height / 2
        // Near the strip's top, where the line of a series that climbs from its foot has not got to yet.
        assertClose(tint, drawn[at(0.4f), NEAR_THE_TOP], "over the part in view")
        assertClose(tint, drawn[at(0.3f), NEAR_THE_TOP], "over the part in view, near its start")
        assertClose(COLOR_PAGE, drawn[at(0.15f), NEAR_THE_TOP], "before the part")
        assertClose(mark, drawn[at(0.25f), middle], "the grip on the part's start")
        assertClose(mark, drawn[at(0.75f), middle], "the grip on its end")
        assertClose(mark, drawn[at(0.5f), 1], "the line around the part, along its top")
        // The series over all the places: from the strip's start to its end, whatever is in view.
        val line = assertNotNull(drawn.boundsOf(TOLD_APART.chart[0]), "no series on the strip")
        assertTrue(abs(line.left - at(0f)) <= 3 && abs(line.right - at(1f)) <= 3, "the series: $line")
        assertFalse(drawn.shows(TOLD_APART.textSecondary), "something is written on the strip")
        // Up the strip the series stands by its axis, from nought to four hundred, four dp from the strip's top and
        // from its foot: the first value is 40 and the last 360.
        val room = drawn.height - 2 * INSET
        val lowest = drawn.height - INSET - room * 40 / 400
        val highest = drawn.height - INSET - room * 360 / 400
        assertTrue(abs(line.bottom - lowest) <= 3 && abs(line.top - highest) <= 3, "from $lowest up to $highest: $line")
        // A grip is four dp wide and sixteen tall, about the middle of its end of the part, and round at its ends.
        // Its half outside the part is looked at: the line around the part runs through the other, in its colour.
        val outside = IntRect(at(0.25f) - 3 * PIXELS, 2 * PIXELS, at(0.25f), drawn.height - 2 * PIXELS)
        val grip = assertNotNull(drawn.boundsOf(mark, outside), "no grip on the part's start")
        // Its round ends are soft: a pixel of each is not its colour. Sixty-two of its sixty-four, give or take two.
        val tall = 16 * PIXELS - 2
        assertTrue(abs(grip.width - 2 * PIXELS) <= 1 && abs(grip.height - tall) <= 2, "half the grip: $grip")
        assertTrue(abs(grip.right - at(0.25f)) <= 1 && abs(grip.center.y - middle) <= 1, "where it is: $grip")
        assertFalse(drawn[grip.left, grip.top].isCloseTo(mark), "a grip with a square corner")
        // The frame is a hairline around the strip, in the colour of the grid: at its two sides and along its foot.
        val frame = TOLD_APART.divider
        assertClose(frame, drawn[at(0f) + 1, NEAR_THE_TOP], "the frame at the strip's start")
        assertClose(frame, drawn[at(1f) - 2, NEAR_THE_TOP], "the frame at its end")
        assertClose(frame, drawn[at(0.1f), drawn.height - 2], "the frame along its foot")
        assertClose(frame, drawn[at(0.9f), 1], "and along its top, outside the part")
        assertClose(COLOR_PAGE, drawn[at(0.9f), 2 * PIXELS], "inside the frame")
    }

    /**
     * The navigator draws a series of a stack that stands as shares through its shares, by the axis of shares: a
     * quarter and three quarters of the way up, and not at the strip's top, where values of a hundred times as much
     * would stand.
     */
    @Test
    fun the_navigator_draws_a_stack_by_shares_as_its_shares() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                val rows = List(9) { it }
                Visits(
                    series = listOf(
                        BarSeries("a", "a", rows, { it }, { 100 }, stack = "s"),
                        BarSeries("b", "b", rows, { it }, { 300 }, stack = "s")
                    ),
                    modifier = Modifier.height(SMALL_TALL),
                    width = SMALL_WIDE,
                    xAxis = null,
                    yAxis = ChartAxis(labels = false, min = 0.0, max = 1.0),
                    legend = null,
                    tooltip = null,
                    zoom = ChartZoom(buttons = false, navigator = true),
                    stacking = ChartStacking.Percent
                )
            }
        }
        val drawn = drawnAs(NAVIGATOR)
        val room = drawn.height - 2 * INSET

        fun level(share: Float): Int = drawn.height - INSET - (room * share).roundToInt()
        // All the places are in view: the part's tint lies over the whole strip.
        val tinted = { color: Color -> TOLD_APART.borderHover.copy(alpha = PART_TINT).compositeOver(color) }
        val quarter = assertNotNull(drawn.boundsOf(tinted(TOLD_APART.chart[0])), "no first series on the strip")
        val most = assertNotNull(drawn.boundsOf(tinted(TOLD_APART.chart[1])), "no second series on the strip")
        assertTrue(abs(quarter.center.y - level(0.25f)) <= 3, "a quarter up, ${level(0.25f)}: $quarter")
        assertTrue(abs(most.center.y - level(0.75f)) <= 3, "three quarters up, ${level(0.75f)}: $most")
    }

    /** From the right the part in view is marked from the right: the first quarter of the places at that end. */
    @Test
    fun the_navigator_marks_the_part_in_view_from_the_right() = runComposeUiTest {
        val state = ChartState()
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Nine(state, ChartZoom(buttons = false, navigator = true), Modifier.height(SMALL_TALL), SMALL_WIDE)
                }
            }
        }
        val box = boundsOf(CHART_PLOT)
        val ends = listOf(1, 9).flatMap { listOf(boundsOf(chartPlace(it)).left, boundsOf(chartPlace(it)).right) }
        val left = (ends.min() - box.left).value * PIXELS
        val wide = (ends.max() - ends.min()).value * PIXELS

        fun at(share: Float): Int = (left + wide - share * wide).roundToInt()
        state.zoomTo(0f, 0.25f)
        waitForIdle()
        val drawn = drawnAs(NAVIGATOR)
        val tint = TOLD_APART.borderHover.copy(alpha = PART_TINT).compositeOver(COLOR_PAGE)
        assertClose(tint, drawn[at(0.1f), NEAR_THE_TOP], "over the first quarter, at the right")
        assertClose(tint, drawn[at(0.2f), NEAR_THE_TOP], "over the first quarter, near its end")
        assertClose(COLOR_PAGE, drawn[at(0.4f), NEAR_THE_TOP], "after the part, towards the left")
        assertClose(TOLD_APART.borderHover, drawn[at(0.25f), drawn.height / 2], "the grip on the part's end")
    }

    /**
     * The charts of rows that are given once take a zoom as the chart itself does and hand it on: each has the
     * buttons and the navigator its zoom says, and none without one.
     */
    @Test
    fun the_short_charts_take_a_zoom_too() = runComposeUiTest {
        var zoom by mutableStateOf<ChartZoom?>(null)
        val rows = (1..9).toList()
        val values = listOf(ChartValue<Int>("v", "V", y = { it * 10 }))
        val low = Modifier.height(SMALL_TALL)
        setContent {
            TestTheme {
                Column(Modifier.width(CHART_WIDTH)) {
                    PantrixLineChart(rows, x = { it }, values = values, modifier = low, zoom = zoom, tagKey = "line")
                    PantrixAreaChart(rows, x = { it }, values = values, modifier = low, zoom = zoom, tagKey = "area")
                    PantrixBarChart(rows, x = { it }, values = values, modifier = low, zoom = zoom, tagKey = "bar")
                    PantrixRangeChart(
                        data = rows,
                        x = { it },
                        low = { it },
                        high = { it * 2 },
                        name = "Range",
                        modifier = low,
                        zoom = zoom,
                        tagKey = "range"
                    )
                    PantrixWaterfallChart(
                        data = rows,
                        x = { it },
                        y = { it },
                        name = "Steps",
                        modifier = low,
                        zoom = zoom,
                        tagKey = "waterfall"
                    )
                    PantrixCandlestickChart(
                        data = rows,
                        x = { it },
                        open = { it },
                        high = { it + 2 },
                        low = { it - 1 },
                        close = { it + 1 },
                        name = "Price",
                        modifier = low,
                        zoom = zoom,
                        tagKey = "candles"
                    )
                }
            }
        }
        val charts = listOf("line", "area", "bar", "range", "waterfall", "candles")
        charts.forEach { chart ->
            onNodeWithTag("Chart_$chart.Zoom").assertDoesNotExist()
            onNodeWithTag("Chart_$chart.Navigator").assertDoesNotExist()
        }
        zoom = ChartZoom(navigator = true)
        waitForIdle()
        charts.forEach { chart ->
            onNodeWithTag("Chart_$chart.Zoom").assertExists()
            onNodeWithTag("Chart_$chart.Navigator").assertExists()
        }
    }

    /**
     * A key the plot of a chart that zooms has no use for is left to what the chart stands in, and a press on the
     * navigator leaves the focus where it is, as one on the plot does. A button of the row is a button to a screen
     * reader.
     */
    @Test
    fun the_plot_leaves_other_keys_and_a_press_leaves_the_focus() = runComposeUiTest {
        val heard = mutableListOf<Key>()
        setKeyboardContent {
            TestTheme {
                KeysHeard(heard::add) { Nine(ChartState(), ChartZoom(navigator = true)) }
            }
        }
        onNodeWithTag(CHART_PLOT).requestFocus()
        onNodeWithTag(CHART_PLOT).performKeyInput { pressKey(Key.A) }
        waitForIdle()
        assertEquals(listOf(Key.A), heard, "a key the plot does not take")
        onNodeWithTag(NAVIGATOR).performMouseInput { click(center) }
        waitForIdle()
        onNodeWithTag(CHART_PLOT).assertIsFocused()
        assertEquals(Role.Button, onNodeWithTag(IN).fetchSemanticsNode().config[SemanticsProperties.Role])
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

    /** The navigator's strip, in the navigator's pixels: where it begins and how wide it is. */
    private data class Strip(
        val left: Float,
        val wide: Float,
        val turned: Boolean = false
    ) {
        /** Where the share [share] of all the places is. */
        fun x(share: Float): Float = if (turned) left + wide - share * wide else left + share * wide
    }

    /** The strip while all the places are in view: from where the first place's strip begins to the last's end. */
    private fun ComposeUiTest.strip(): Strip {
        val box = boundsOf(CHART_PLOT)
        val first = boundsOf(chartPlace(1))
        val last = boundsOf(chartPlace(9))
        val ends = listOf(first.left, first.right, last.left, last.right)
        return with(density) { Strip((ends.min() - box.left).toPx(), (ends.max() - ends.min()).toPx()) }
    }

    /** A mouse pressed on the navigator at the share [from] of its strip and taken [by] of the way onwards. */
    private fun ComposeUiTest.drag(
        strip: Strip,
        from: Float,
        by: Float
    ) {
        val way = strip.x(from + by) - strip.x(from)
        onNodeWithTag(NAVIGATOR).performMouseInput {
            moveTo(Offset(strip.x(from), centerY))
            press()
            moveBy(Offset(way / 2f, 0f))
            moveBy(Offset(way / 2f, 0f))
            release()
        }
        waitForIdle()
    }

    private fun ComposeUiTest.tap(
        strip: Strip,
        at: Float
    ) {
        onNodeWithTag(NAVIGATOR).performTouchInput { click(Offset(strip.x(at), centerY)) }
        waitForIdle()
    }

    private fun ComposeUiTest.press(button: String) {
        onNodeWithTag(button).performClick()
        waitForIdle()
    }

    private fun ComposeUiTest.key(key: Key) {
        onNodeWithTag(NAVIGATOR).performKeyInput { pressKey(key) }
        waitForIdle()
    }

    /** The buttons that say they have nothing to do. */
    private fun ComposeUiTest.disabled(): Set<String> = BUTTONS.filter { button ->
        SemanticsProperties.Disabled in onNodeWithTag(button).fetchSemanticsNode().config
    }.toSet()

    /** What a screen reader says the node tagged [tag] is at now. */
    private fun ComposeUiTest.stateOf(tag: String): String =
        onNodeWithTag(tag).fetchSemanticsNode().config[SemanticsProperties.StateDescription]

    private companion object {
        const val ROW = "$CHART.Zoom"
        const val ROW_OF_ONE = "row"
        const val NAVIGATOR = "$CHART.Navigator"
        const val BACK = "$CHART.Zoom_back"
        const val ON = "$CHART.Zoom_on"
        const val OUT = "$CHART.Zoom_out"
        const val IN = "$CHART.Zoom_in"
        const val ALL = "$CHART.Zoom_all"

        /** The buttons in the order they stand in. */
        val BUTTONS = listOf(BACK, ON, OUT, IN, ALL)

        /** Floats are told apart by more than this, and where a pointer was it is to this. */
        const val HAIR = 1e-3f
        const val NEAR = 0.012f

        /** How many pixels the colour page has to a dp, and a chart that fits it. */
        const val PIXELS = 4
        val SMALL_WIDE = 200.dp
        val SMALL_TALL = 150.dp

        /** A row of the navigator's picture under the line along its top. */
        const val NEAR_THE_TOP = 10

        /** How far from the strip's top and foot the series stays, in the picture's pixels. */
        const val INSET = 4 * PIXELS
    }
}
