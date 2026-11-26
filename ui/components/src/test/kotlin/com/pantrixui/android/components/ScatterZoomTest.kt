package com.pantrixui.android.components

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ValueScale
import com.pantrixui.android.components.chart.cartesian.windowed
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.ChartExportFile
import com.pantrixui.android.components.chart.export.ChartExportFormat
import com.pantrixui.android.components.chart.scatter.PantrixScatterChart
import com.pantrixui.android.components.chart.scatter.ScatterSeries
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * Looking closer at a scatter chart's values, across and up alike: what the keys, its buttons, the arrows and a
 * mouse's drag do to the parts in view, the marks of an axis's part, and what its file shows. Its three points stand
 * from nought to ten across and from nought to a hundred up, the last at the top of the plot's far corner.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ScatterZoomTest {
    private val points = listOf(0 to 0, 5 to 50, 10 to 100)
    private val files = mutableListOf<ChartExportFile>()

    @Composable
    private fun Scatter(
        state: ChartState,
        zoom: ChartZoom? = ChartZoom(),
        export: ChartExport? = null
    ) {
        PantrixScatterChart(
            series = listOf(ScatterSeries("s", "Shots", points, x = { it.first }, y = { it.second })),
            modifier = Modifier.width(400.dp).height(300.dp),
            state = state,
            tagKey = KEY,
            export = export,
            zoom = zoom
        )
    }

    private fun assertParts(
        from: Float,
        to: Float,
        state: ChartState,
        what: String
    ) {
        listOf(state.window, state.valueWindow).forEach { part ->
            val close = abs(part.start - from) < HAIR && abs(part.endInclusive - to) < HAIR
            assertTrue(close, "$what: $part, and not $from..$to")
        }
    }

    private fun ComposeUiTest.plot(): SemanticsNodeInteraction = onNodeWithTag("ScatterChart_$KEY.Plot")

    private fun ComposeUiTest.press(key: Key) {
        plot().performKeyInput { pressKey(key) }
        waitForIdle()
    }

    /**
     * The part of an axis has its ends where the part's are, and marks at round values between them; the whole of
     * it is the axis itself.
     */
    @Test
    fun the_part_of_an_axis_is_marked_anew() {
        val axis = ValueScale(0.0, 100.0, 20.0, listOf(0.0, 20.0, 40.0, 60.0, 80.0, 100.0))
        assertSame(axis, axis.windowed(0f..1f, about = 5))
        val part = axis.windowed(0.25f..0.75f, about = 5)
        assertEquals(listOf(25.0, 75.0, 10.0), listOf(part.least, part.most, part.step))
        assertEquals(listOf(30.0, 40.0, 50.0, 60.0, 70.0), part.marks)
        assertEquals(0.0, part.room, "no room past the ends of a part")
        // An axis drawn with room past its ends is cut as it is drawn: the room is part of the way.
        val roomy = ValueScale(0.0, 100.0, 20.0, axis.marks, room = 10.0).windowed(0.5f..1f, about = 6)
        assertEquals(50.0 to 110.0, roomy.least to roomy.most)
        // Told one step, the part has one; ends on round values are marked.
        assertEquals(listOf(50.0), axis.windowed(0.25f..0.75f, about = 1).marks)
        val eighty = ValueScale(0.0, 80.0, 20.0, listOf(0.0, 20.0, 40.0, 60.0, 80.0)).windowed(0.25f..0.75f, about = 4)
        assertEquals(listOf(20.0, 30.0, 40.0, 50.0, 60.0), eighty.marks)
    }

    /**
     * Looked at closer, a pointer points at a point in view; a point cut off past the plot's edge, beside it, is not
     * pointed at from inside the plot however near it is.
     */
    @Test
    fun a_pointer_points_at_what_is_in_view() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Scatter(state) } }
        // The middle point, five across and fifty up, in the middle of what is in view.
        state.zoomTo(0.25f, 0.75f)
        state.zoomValuesTo(0.25f, 0.75f)
        waitForIdle()
        plot().performMouseInput { moveTo(middleOf("ScatterChart_$KEY.Point_s_2", within = "ScatterChart_$KEY.Plot")) }
        waitForIdle()
        assertEquals(1, state.selection?.x, "the point in view")
        // The last point, ten across and a hundred up: at the top of the upper half, and a hair past its right.
        state.selection = null
        state.zoomTo(0.4f, 0.99f)
        state.zoomValuesTo(0.5f, 1f)
        waitForIdle()
        plot().performMouseInput { moveTo(middleOf("ScatterChart_$KEY.Point_s_3", within = "ScatterChart_$KEY.Plot")) }
        waitForIdle()
        assertEquals(null, state.selection, "a point cut off beside the plot")
    }

    /**
     * A state keeps the part of the values up the side as it keeps the part across: told in any order, saved with
     * the screen, shown again with all the rest.
     */
    @Test
    fun a_state_keeps_the_part_of_the_values_up_the_side() {
        val state = ChartState()
        state.zoomValuesTo(0.75f, 0.25f)
        assertEquals(0.25f..0.75f, state.valueWindow)
        assertTrue(state.zoomed, "a part of the values in view")
        val saved = with(ChartState.Saver) { SaverScope { true }.save(state.apply { zoomTo(0.5f, 1f) }) }
        val kept = checkNotNull(ChartState.Saver.restore(checkNotNull(saved)))
        assertEquals(0.5f..1f to 0.25f..0.75f, kept.window to kept.valueWindow)
        kept.resetZoom()
        assertEquals(0f..1f to 0f..1f, kept.window to kept.valueWindow)
        assertFalse(kept.zoomed)
    }

    /** Plus looks closer across and up alike, about the middle while no point is pointed at; nought shows all. */
    @Test
    fun the_keys_look_closer_at_both_values() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent { TestTheme { Scatter(state) } }
        plot().requestFocus()
        press(Key.Equals)
        assertParts(1f / 6f, 5f / 6f, state, "about the middle")
        press(Key.Zero)
        assertFalse(state.zoomed)
    }

    /** A zoom given after the chart was first drawn is the chart's, and so is a state given anew. */
    @Test
    fun a_zoom_and_a_state_given_later_are_the_chart_s() = runComposeUiTest {
        var state by mutableStateOf(ChartState())
        var zoom by mutableStateOf<ChartZoom?>(null)
        setKeyboardContent { TestTheme { Scatter(state, zoom = zoom) } }
        zoom = ChartZoom(buttons = false)
        waitForIdle()
        plot().requestFocus()
        press(Key.Equals)
        assertParts(1f / 6f, 5f / 6f, state, "a zoom given later")
        state = ChartState()
        waitForIdle()
        plot().requestFocus()
        press(Key.Equals)
        assertParts(1f / 6f, 5f / 6f, state, "a state given anew")
    }

    /** The buttons look closer at both values, and show all of them again. */
    @Test
    fun the_buttons_look_closer_at_both_values() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Scatter(state) } }
        onNodeWithTag("ScatterChart_$KEY.Zoom_in").performClick()
        waitForIdle()
        assertParts(1f / 6f, 5f / 6f, state, "closer")
        onNodeWithTag("ScatterChart_$KEY.Zoom_all").performClick()
        waitForIdle()
        assertFalse(state.zoomed)
    }

    /** The arrows go to no point out of view: the parts move as little as show it, across and up. */
    @Test
    fun the_arrows_bring_the_point_they_go_to_into_view() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent { TestTheme { Scatter(state) } }
        state.zoomTo(0f, 0.25f)
        state.zoomValuesTo(0f, 0.25f)
        waitForIdle()
        plot().requestFocus()
        press(Key.MoveEnd)
        assertParts(0.75f, 1f, state, "the last point, at the far corner")
    }

    /** Two fingers moved apart look closer at both values about the point between them. */
    @Test
    fun two_fingers_look_closer_at_both_values() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Scatter(state) } }
        plot().performTouchInput {
            down(0, center - Offset(ALONG, 0f))
            down(1, center + Offset(ALONG, 0f))
            updatePointerTo(0, center - Offset(2 * ALONG, 0f))
            updatePointerTo(1, center + Offset(2 * ALONG, 0f))
            move()
            up(0)
            up(1)
        }
        waitForIdle()
        assertTrue(state.window.endInclusive - state.window.start < 0.6f, "across: ${state.window}")
        assertTrue(state.valueWindow.endInclusive - state.valueWindow.start < 0.6f, "up: ${state.valueWindow}")
    }

    /** A mouse dragged over the plot takes both values along, while a part of them is in view. */
    @Test
    fun a_drag_moves_both_values() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Scatter(state) } }
        state.zoomTo(0.25f, 0.75f)
        state.zoomValuesTo(0.25f, 0.75f)
        waitForIdle()
        plot().performMouseInput {
            moveTo(center)
            press()
            moveBy(Offset(-ALONG, ALONG))
            moveBy(Offset(-ALONG, ALONG))
            release()
        }
        waitForIdle()
        assertTrue(state.window.start > 0.25f, "dragged left, larger values across: ${state.window}")
        assertTrue(state.valueWindow.start > 0.25f, "dragged down, larger values up: ${state.valueWindow}")
    }

    /** The file of a chart looked at closer is of the parts in view, cut at the plot's edges. */
    @Test
    fun the_file_is_of_the_parts_in_view() = runComposeUiTest {
        val state = ChartState()
        setContent {
            TestTheme { Scatter(state, export = ChartExport(formats = listOf(ChartExportFormat.Svg)) { files += it }) }
        }

        fun made(): String {
            files.clear()
            onNodeWithTag("ScatterChart_$KEY.Export").performClick()
            waitForIdle()
            return files.single().bytes.decodeToString()
        }
        val whole = made()
        state.zoomTo(0f, 0.5f)
        state.zoomValuesTo(0f, 0.5f)
        waitForIdle()
        val half = made()
        assertTrue("<clipPath" in half && "<clipPath" !in whole, "cut only while a part is in view")
        assertTrue(">100<" in whole && ">100<" !in half, "the marks of the part up the side")
    }

    private companion object {
        const val KEY = "zoom"
        const val HAIR = 1e-3f
        const val ALONG = 30f
    }
}
