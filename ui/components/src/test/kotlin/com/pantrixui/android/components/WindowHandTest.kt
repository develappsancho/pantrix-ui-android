package com.pantrixui.android.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.Key
import com.pantrixui.android.components.chart.common.ChartReport
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.common.WindowHand
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * What the keys, a wheel, two fingers and a mouse's drag do to the parts of a chart in view where it lays them along
 * a box: a Gantt chart's time across, a scatter chart's values across and up. The box is two hundred wide from 100
 * and a hundred tall from 50.
 */
@RunWith(RobolectricTestRunner::class)
class WindowHandTest {
    private val box = Rect(100f, 50f, 300f, 150f)
    private val analytics = RecordingAnalytics()
    private val report = ChartReport(analytics, "Gantt_t", null, "Gantt", "task")

    private fun hand(
        upToo: Boolean = false,
        zoom: ChartZoom? = ChartZoom(),
        rtl: Boolean = false,
        state: ChartState = ChartState()
    ): WindowHand = WindowHand({ box }, upToo, state, zoom, report, rtl)

    private fun assertPart(
        from: Float,
        to: Float,
        part: ClosedFloatingPointRange<Float>,
        what: String
    ) {
        val close = abs(part.start - from) < HAIR && abs(part.endInclusive - to) < HAIR
        assertTrue(close, "$what: $part, and not $from..$to")
    }

    /**
     * Plus looks closer by a half about the point told, minus as far off again, and nought shows all: each told to
     * the report. With no zoom the keys are left alone, and nought too while all is in view.
     */
    @Test
    fun the_keys_look_closer_about_a_point() {
        val hand = hand()
        assertFalse(hand.key(Key.Zero), "all is in view already")
        assertTrue(hand.key(Key.Plus, Offset(150f, 0f)))
        // A quarter of the way across: it stays a quarter of the way along the part.
        assertPart(0.25f - 0.25f / 1.5f, 0.25f + 0.75f / 1.5f, hand.state.window, "about a quarter")
        assertTrue(hand.key(Key.Minus))
        assertPart(0f, 1f, hand.state.window, "as far off again")
        hand.key(Key.Equals)
        assertPart(1f / 6f, 5f / 6f, hand.state.window, "about the middle")
        assertTrue(hand.key(Key.NumPad0))
        assertFalse(hand.state.zoomed)
        assertEquals(listOf("in", "out", "in", "all"), analytics.events.map { it.props.getValue("to") })
        assertFalse(hand(zoom = null).key(Key.Plus), "a chart given no zoom")
        assertFalse(hand.key(Key.A), "a key that is none of these")
    }

    /** Where the values are looked at closer too, a key looks closer up the box about the same point. */
    @Test
    fun the_values_are_looked_at_closer_up_the_box_too() {
        val hand = hand(upToo = true)
        // Three quarters of the way across, a quarter of the way up from the foot.
        hand.key(Key.Plus, Offset(250f, 125f))
        assertPart(0.75f - 0.75f / 1.5f, 0.75f + 0.25f / 1.5f, hand.state.window, "across")
        assertPart(0.25f - 0.25f / 1.5f, 0.25f + 0.75f / 1.5f, hand.state.valueWindow, "up")
        hand.key(Key.Zero)
        assertPart(0f, 1f, hand.state.valueWindow, "nought shows all the values again")
        assertPart(0f, 1f, hand(upToo = false).also { it.key(Key.Plus) }.state.valueWindow, "up, not looked at")
    }

    /**
     * A wheel with the key that looks closer looks closer about the pointer, across and up; with none, a turn across
     * moves what is in view, and one up the box is the page's.
     */
    @Test
    fun a_wheel_looks_closer_and_moves_along() {
        val hand = hand(upToo = true)
        assertTrue(hand.wheel(Offset(0f, -1f), Offset(200f, 100f), zooming = true))
        assertPart(0.5f - 0.5f / 1.2f, 0.5f + 0.5f / 1.2f, hand.state.window, "a notch away, about the middle")
        assertPart(0.5f - 0.5f / 1.2f, 0.5f + 0.5f / 1.2f, hand.state.valueWindow, "and up the box")
        val before = hand.state.window
        assertTrue(hand.wheel(Offset(1f, 0f), Offset(200f, 100f), zooming = false), "a turn across")
        // On by a fifth of the part, and no further than the end.
        assertPart(1f - before.share, 1f, hand.state.window, "moved on, to the end")
        assertFalse(hand.wheel(Offset(0f, 1f), Offset(200f, 100f), zooming = false), "a turn up, the page's")
        assertFalse(hand(zoom = null).wheel(Offset(0f, -1f), Offset(200f, 100f), zooming = true), "no zoom")
        // From the right, a turn towards the left goes on.
        val back = hand(rtl = true, state = ChartState().apply { zoomTo(0.25f, 0.5f) })
        back.wheel(Offset(-1f, 0f), Offset(200f, 100f), zooming = false)
        assertPart(0.25f + 0.05f, 0.5f + 0.05f, back.state.window, "from the right")
    }

    /**
     * Two fingers look closer about the point between them and take what is in view along; a mouse's drag takes it
     * along while a part is in view, across and, where the values are looked at, up.
     */
    @Test
    fun two_fingers_and_a_drag_move_what_is_in_view() {
        val hand = hand(upToo = true)
        assertFalse(hand.drag(Offset(10f, 0f)), "all in view: nowhere to go")
        assertTrue(hand.pinch(2f, Offset.Zero, Offset(200f, 100f)))
        assertPart(0.25f, 0.75f, hand.state.window, "twice as close about the middle")
        assertPart(0.25f, 0.75f, hand.state.valueWindow, "and up")
        // Dragged left by a tenth of the box and down by a tenth: what is later and what is higher come into view.
        assertTrue(hand.drag(Offset(-20f, 10f)))
        assertPart(0.3f, 0.8f, hand.state.window, "dragged left")
        assertPart(0.3f, 0.8f, hand.state.valueWindow, "dragged down")
        val right = hand(rtl = true, state = ChartState().apply { zoomTo(0.25f, 0.75f) })
        right.drag(Offset(-20f, 0f))
        assertPart(0.2f, 0.7f, right.state.window, "from the right, dragged left goes back")
        assertFalse(hand(zoom = null, state = ChartState().apply { zoomTo(0f, 0.5f) }).drag(Offset(5f, 0f)))
    }

    /**
     * From the right a point is as far across as it is from the box's right; up a part of the values, as far up
     * that part. Two fingers moved along take what is in view with them; with no zoom they are not the chart's. A
     * turn across with the key that looks closer moves nothing up, and a hand that looks at no values moves none.
     */
    @Test
    fun points_are_read_from_the_right_and_up_a_part() {
        val right = hand(rtl = true)
        right.key(Key.Plus, Offset(150f, 0f))
        assertPart(0.75f - 0.75f / 1.5f, 0.75f + 0.25f / 1.5f, right.state.window, "three quarters from the right")
        val up = hand(upToo = true, state = ChartState().apply { zoomValuesTo(0.5f, 1f) })
        // A quarter of the way up the box: five eighths of the values.
        up.key(Key.Plus, Offset(200f, 125f))
        val about = 0.625f
        assertPart(about - 0.125f / 1.5f, about + 0.375f / 1.5f, up.state.valueWindow, "up a part")
        val pan = hand(upToo = true)
        pan.pinch(2f, Offset(-20f, 10f), Offset(200f, 100f))
        assertPart(0.3f, 0.8f, pan.state.window, "closer and taken along")
        assertPart(0.3f, 0.8f, pan.state.valueWindow, "and up")
        assertFalse(hand(zoom = null).pinch(2f, Offset.Zero, Offset(200f, 100f)), "no zoom")
        val values = hand(upToo = true, state = ChartState().apply { zoomValuesTo(0.25f, 0.75f) })
        values.wheel(Offset(1f, 0f), Offset(200f, 100f), zooming = true)
        assertPart(0.25f, 0.75f, values.state.valueWindow, "a turn across, held, moves nothing up")
        val time = hand(upToo = false, state = ChartState().apply { zoomTo(0.25f, 0.75f) })
        time.drag(Offset(-20f, 10f))
        assertPart(0f, 1f, time.state.valueWindow, "a Gantt chart's drag moves no values")
    }

    /** What the keys go to is brought into view, as little as shows it: a stretch, or what is drawn at a point. */
    @Test
    fun what_the_keys_go_to_is_brought_into_view() {
        val hand = hand(upToo = true, state = ChartState().apply { zoomTo(0f, 0.25f) })
        hand.show(0.5f..0.6f)
        assertPart(0.35f, 0.6f, hand.state.window, "the stretch at the part's end")
        hand.show(0.4f..0.45f)
        assertPart(0.35f, 0.6f, hand.state.window, "already in view")
        hand.state.zoomValuesTo(0f, 0.5f)
        // Past the box's right by half its width, and over its top by its height.
        hand.showDrawn(Offset(400f, -50f).let { Rect(it, it) })
        assertPart(0.6f + 0.125f - 0.25f, 0.6f + 0.125f, hand.state.window, "across")
        assertPart(0.5f, 1f, hand.state.valueWindow, "up")
        val none = hand(zoom = null, state = ChartState().apply { zoomTo(0f, 0.25f) })
        none.show(0.5f..0.6f)
        assertPart(0f, 0.25f, none.state.window, "a chart given no zoom keeps what it is told")
    }

    private val ClosedFloatingPointRange<Float>.share: Float get() = endInclusive - start

    private companion object {
        const val HAIR = 1e-4f
    }
}
