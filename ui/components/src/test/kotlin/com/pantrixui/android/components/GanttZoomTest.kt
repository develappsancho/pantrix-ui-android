package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.pantrixui.android.components.chart.cartesian.ChartTime
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.ChartExportFile
import com.pantrixui.android.components.chart.export.ChartExportFormat
import com.pantrixui.android.components.chart.gantt.GanttTask
import com.pantrixui.android.components.chart.gantt.PantrixGanttChart
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.advanceTimeBy
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * Looking closer at a Gantt chart's time: what the keys, its buttons, the arrows, a mouse's drag and two fingers do
 * to the part of it in view, and what its file shows of it. The tasks run from the first of October to the
 * twenty-first: A to the fifth, B from the fifth to the eleventh, C from the thirteenth, its middle four fifths of
 * the way.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class GanttZoomTest {
    private fun day(number: Int): Instant = Instant.parse("2026-10-${number.toString().padStart(2, '0')}T00:00:00Z")

    private val tasks = listOf(
        GanttTask("a", "A", day(1), day(5)),
        GanttTask("b", "B", day(5), day(11)),
        GanttTask("c", "C", day(13), day(21))
    )

    private val files = mutableListOf<ChartExportFile>()

    @Composable
    private fun Gantt(
        state: ChartState,
        zoom: ChartZoom? = ChartZoom(),
        export: ChartExport? = null
    ) {
        PantrixGanttChart(
            tasks = tasks,
            modifier = Modifier.width(400.dp),
            time = ChartTime(offset = { Duration.ZERO }),
            state = state,
            tagKey = KEY,
            export = export,
            zoom = zoom
        )
    }

    private fun assertPart(
        from: Float,
        to: Float,
        state: ChartState,
        what: String,
        hair: Float = HAIR
    ) {
        val part = state.window
        val close = abs(part.start - from) < hair && abs(part.endInclusive - to) < hair
        assertTrue(close, "$what: $part, and not $from..$to")
    }

    private fun ComposeUiTest.plot(): SemanticsNodeInteraction = onNodeWithTag("Gantt_$KEY.Plot")

    private fun ComposeUiTest.press(key: Key) {
        plot().performKeyInput { pressKey(key) }
        waitForIdle()
    }

    /**
     * Plus looks closer about the task that is pointed at, minus further off, nought shows all again; each told as
     * the chart's own. A chart given no zoom leaves the keys alone.
     */
    @Test
    fun the_keys_look_closer_at_the_time() = runComposeUiTest {
        val state = ChartState()
        val analytics = RecordingAnalytics()
        setKeyboardContent {
            TestTheme(analytics = analytics) { Gantt(state) }
        }
        plot().requestFocus()
        press(Key.Equals)
        assertPart(1f / 6f, 5f / 6f, state, "about the middle")
        press(Key.Zero)
        assertFalse(state.zoomed)
        // C, the last, pointed at by End: its bar runs from three fifths of the time to its end.
        press(Key.MoveEnd)
        press(Key.Plus)
        // About C's middle, four fifths of the way: a later part than about the middle.
        assertPart(0.8f - 0.8f / 1.5f, 0.8f + 0.2f / 1.5f, state, "about C", hair = A_PIXEL)
        press(Key.Minus)
        assertPart(0f, 1f, state, "as far off again")
        assertEquals(
            listOf("in", "all", "in", "out"),
            analytics.events.filter { it.action == "zoom" }.map { it.props["to"] }
        )
        assertTrue(analytics.events.all { it.component == "Gantt" })
    }

    /** A key the chart takes is taken as it goes down: what the chart stands in does not hear it. */
    @Test
    fun the_keys_the_chart_takes_are_not_heard_beside_it() = runComposeUiTest {
        val state = ChartState()
        val heard = mutableListOf<Key>()
        setKeyboardContent {
            TestTheme {
                Box(
                    Modifier.onKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown) heard += event.key
                        false
                    }
                ) {
                    Gantt(state)
                }
            }
        }
        plot().requestFocus()
        press(Key.Equals)
        press(Key.A)
        assertTrue(state.zoomed)
        assertEquals(listOf(Key.A), heard)
    }

    /** A chart that is as tall as its rows need is taller by the row of its buttons where it has one. */
    @Test
    fun the_row_of_buttons_adds_to_the_chart_s_height() = runComposeUiTest {
        var zoom by mutableStateOf<ChartZoom?>(null)
        setContent { TestTheme { Gantt(ChartState(), zoom = zoom) } }
        val bare = boundsOf("Gantt_$KEY").height
        zoom = ChartZoom()
        waitForIdle()
        val button = boundsOf("Gantt_$KEY.Zoom_in")
        assertTrue(boundsOf("Gantt_$KEY").height >= bare + button.height, "no room was made for the buttons")
        assertEquals(bare, boundsOf("Gantt_$KEY.Plot").height, "its rows as tall as they were")
        zoom = ChartZoom(buttons = false)
        waitForIdle()
        assertEquals(bare, boundsOf("Gantt_$KEY").height, "no buttons, no row")
    }

    /**
     * A Gantt chart looks closer at its time alone, a zoom given after it was first drawn, and a state given anew;
     * one finger moves nothing; a wheel turned across moves along the time; two fingers let go of the task pointed at.
     */
    @Test
    fun the_time_alone_is_looked_at_closer_as_it_is_told() = runComposeUiTest {
        var state by mutableStateOf(ChartState())
        var zoom by mutableStateOf<ChartZoom?>(null)
        setKeyboardContent { TestTheme { Gantt(state, zoom = zoom) } }
        // With no buttons the chart stands as it stood: only its keys and its pointers are told the zoom.
        zoom = ChartZoom(buttons = false)
        waitForIdle()
        plot().requestFocus()
        press(Key.Equals)
        assertPart(1f / 6f, 5f / 6f, state, "a zoom given later")
        assertEquals(0f..1f, state.valueWindow, "no values looked at")
        state = ChartState()
        waitForIdle()
        plot().requestFocus()
        press(Key.Equals)
        assertTrue(state.zoomed, "a state given anew")
        val before = state.window
        plot().performTouchInput {
            down(center)
            moveBy(Offset(-ALONG, 0f))
            moveBy(Offset(-ALONG, 0f))
            up()
        }
        waitForIdle()
        assertEquals(before, state.window, "one finger moved the time")
        mainClock.autoAdvance = false
        plot().performMouseInput {
            moveTo(center)
            scroll(1f, ScrollWheel.Horizontal)
        }
        advanceTimeBy(A_WHILE)
        assertTrue(state.window.start > before.start, "a turn across moves on: ${state.window}")
        mainClock.autoAdvance = true
        // A finger on A's row points at it; two fingers let go of what a finger pointed at.
        plot().performTouchInput { click(Offset(centerX, ROW / 2f)) }
        waitForIdle()
        assertTrue(state.selection != null, "a finger on A")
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
        assertEquals(null, state.selection, "two fingers point at nothing")
    }

    /** With no zoom, plus is not the chart's key, and nothing is in view but all. */
    @Test
    fun a_chart_given_no_zoom_shows_all_its_time() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent { TestTheme { Gantt(state, zoom = null) } }
        plot().requestFocus()
        press(Key.Equals)
        assertFalse(state.zoomed)
        onNodeWithTag("Gantt_$KEY.Zoom_in").assertDoesNotExist()
    }

    /** The arrows go to no task out of view: the part in view moves as little as shows it. */
    @Test
    fun the_arrows_bring_the_task_they_go_to_into_view() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent { TestTheme { Gantt(state) } }
        state.zoomTo(0f, 0.25f)
        waitForIdle()
        plot().requestFocus()
        press(Key.MoveEnd)
        // C is longer than the part: the part moves to its start, three fifths of the way.
        assertPart(0.6f, 0.85f, state, "to C's start")
        press(Key.MoveHome)
        assertPart(0f, 0.25f, state, "back to A")
    }

    /** The buttons look closer and further off, move along the time, and show all again, over the chart's end. */
    @Test
    fun the_buttons_look_closer_and_move_along() = runComposeUiTest {
        val state = ChartState()
        setContent {
            TestTheme {
                Gantt(state, export = ChartExport(formats = listOf(ChartExportFormat.Svg)) { files += it })
            }
        }
        onNodeWithTag("Gantt_$KEY.Zoom_in").performClick()
        waitForIdle()
        assertPart(1f / 6f, 5f / 6f, state, "closer")
        onNodeWithTag("Gantt_$KEY.Zoom_on").performClick()
        waitForIdle()
        assertPart(1f / 6f + 1f / 6f, 1f, state, "on a quarter of the part")
        onNodeWithTag("Gantt_$KEY.Zoom_all").performClick()
        waitForIdle()
        assertFalse(state.zoomed)
        // The buttons and the one that takes the chart out stand in one row, over the chart, at its end.
        val chart = boundsOf("Gantt_$KEY")
        assertEquals(chart.right, boundsOf("Gantt_$KEY.Export").right)
        assertEquals(boundsOf("Gantt_$KEY.Export").top, boundsOf("Gantt_$KEY.Zoom_in").top)
    }

    /**
     * A mouse dragged over the time takes it along while a part is in view; two fingers look closer about the point
     * between them.
     */
    @Test
    fun a_drag_and_two_fingers_move_the_time() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Gantt(state) } }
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
        assertTrue(state.window.endInclusive - state.window.start < 0.6f, "twice as close: ${state.window}")
        val before = state.window
        plot().performMouseInput {
            moveTo(center)
            press()
            moveBy(Offset(-ALONG, 0f))
            moveBy(Offset(-ALONG, 0f))
            release()
        }
        waitForIdle()
        assertTrue(state.window.start > before.start, "dragged left, the later time came into view: ${state.window}")
    }

    /** The file of a chart looked at closer is of the part in view, cut at the time's ends. */
    @Test
    fun the_file_is_of_the_part_in_view() = runComposeUiTest {
        val state = ChartState()
        setContent {
            TestTheme {
                val svg = ChartExport(formats = listOf(ChartExportFormat.Svg), padding = 0.dp) { files += it }
                Gantt(state, export = svg)
            }
        }

        fun made(): String {
            files.clear()
            onNodeWithTag("Gantt_$KEY.Export").performClick()
            waitForIdle()
            return files.single().bytes.decodeToString()
        }
        val whole = made()
        state.zoomTo(0.5f, 1f)
        waitForIdle()
        val half = made()
        assertTrue("<clipPath" in half && "<clipPath" !in whole, "cut only while a part is in view")
        listOf(">A<", ">B<", ">C<").forEach { assertTrue(it in half, "the names stay: $it") }
        // All the time is marked a week apart; its later half, closer, two days apart from the eleventh.
        val marks = { made: String -> Regex(">(Oct \\d+)</text>").findAll(made).map { it.groupValues[1] }.toList() }
        assertEquals(listOf("Oct 5", "Oct 12", "Oct 19"), marks(whole))
        assertEquals(listOf("Oct 11", "Oct 13", "Oct 15", "Oct 17", "Oct 19", "Oct 21"), marks(half))
    }

    private companion object {
        const val KEY = "zoom"
        const val HAIR = 1e-3f

        /** A pixel of the time, and more: a bar's middle is on a whole pixel. */
        const val A_PIXEL = 0.01f
        const val NEAR = 40f
        const val ALONG = 40f
        const val A_WHILE = 500L

        /** How tall a row is, in pixels: thirty-two dp at the tests' one pixel to a dp. */
        const val ROW = 32f
    }
}
