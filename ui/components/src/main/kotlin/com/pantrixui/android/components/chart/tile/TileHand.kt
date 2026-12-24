package com.pantrixui.android.components.chart.tile

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartReport
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.StillMouse

/**
 * What pointing at a chart of rectangles does.
 *
 * @property state Where the value that is pointed at is kept.
 * @property onSelect What a press on a value calls.
 * @property report Where a press is reported.
 * @property pin Whether a press holds the tooltip open.
 */
@Stable
internal class TilePointing(
    val state: ChartState,
    val onSelect: ((ChartPoint) -> Unit)?,
    val report: ChartReport,
    val pin: Boolean = false
)

/**
 * What a pointer, a finger and the keys do to a chart of rectangles: they point at a rectangle, let go of it, and
 * press it.
 *
 * It goes by the chart as it is now and by where its rectangles were last laid out, so that what answers a pointer
 * is what is on the screen.
 *
 * @property parts The chart as it is drawn now.
 * @property pointing What pointing at it does.
 */
@Stable
internal class TileHand(
    private val holder: TileHolder,
    var parts: TileParts,
    var pointing: TilePointing
) {
    /** Whether the pointer last seen is a mouse: one points by being over a rectangle, and a finger by touching it. */
    var mouse: Boolean = false

    /**
     * What this hand last pointed at, and whether it was the keys that went there. A hand lets go only of what it
     * pointed at itself: a value that another chart with the same state points at is not this chart's to let go of.
     */
    private var mine: ChartSelection? = null
    private var byKeys: Boolean by mutableStateOf(false)

    /** What the keys have gone to and still point at, which a screen reader is told: null where nothing is. */
    val goneTo: ChartSelection? get() = state.selection?.takeIf { byKeys && it == mine }

    private val state: ChartState get() = pointing.state

    /** Brings the value the keys have gone to into view, where only a part of the chart is. */
    var bring: (Int) -> Unit = {}

    /** Where what is pointed at is drawn: the middle of its shape, or null where nothing is. */
    fun pointedAt(): Offset? = holder.geometry?.of(parts.indexOf(state.selection))?.drawn?.center

    /** Where the mouse last moved to, and what it found there. */
    private val still = StillMouse()

    /**
     * A mouse at [at]: the rectangle under it is pointed at, or the band of a value of its own, and off them all
     * what it pointed at is let go of, unless the move is its last sent again.
     */
    fun hover(at: Offset) {
        // A value held by a press stays where it is under a mouse that moves on.
        if (state.holds(pointing.pin)) return
        val over = holder.geometry?.valueAt(at) ?: NONE
        if (!still.moved(at, over)) return
        if (over >= 0) {
            pointAt(over, keys = false)
            state.hovered = state.selection
        } else {
            left()
        }
    }

    /**
     * The pointer has left the chart, or with [focus] the focus has: what a pointer pointed at is let go of when
     * the pointer leaves, and what the keys went to when the focus does. The other's is kept.
     */
    fun left(focus: Boolean = false) {
        if (!focus) still.left()
        val held = !focus && state.holds(pointing.pin)
        val ours = mine != null && state.selection == mine
        if (byKeys == focus && ours && !held) state.selection = null
    }

    /**
     * A press at [at]: the rectangle under it is pointed at, and its value handed to whoever asked for presses. A
     * finger on the rectangle it already points at lets go of it instead, and so does a finger on none.
     */
    fun press(at: Offset) {
        val pressed = holder.geometry?.valueAt(at) ?: NONE
        val there = if (pressed >= 0) parts.selectionOf(pressed) else mine
        when {
            !mouse && state.selection == there -> {
                state.selection = null
            }

            pressed >= 0 -> {
                pointAt(pressed, keys = false)
                state.hovered = null
                hand(pressed)
            }
        }
    }

    /**
     * A key: an arrow goes to the nearest rectangle the way it points, Home and End to the first and the last,
     * Escape lets go, and Enter and Space press. True where the key was the chart's.
     */
    fun key(event: KeyEvent): Boolean {
        val geometry = holder.geometry
        if (event.type != KeyEventType.KeyDown || geometry == null) return false
        val at = parts.indexOf(state.selection)
        return when (event.key) {
            Key.DirectionRight -> goTo(geometry.next(at, across = 1, down = 0))
            Key.DirectionLeft -> goTo(geometry.next(at, across = -1, down = 0))
            Key.DirectionDown -> goTo(geometry.next(at, across = 0, down = 1))
            Key.DirectionUp -> goTo(geometry.next(at, across = 0, down = -1))
            Key.MoveHome -> goTo(geometry.tiles.firstOrNull()?.index ?: NONE)
            Key.MoveEnd -> goTo(geometry.tiles.lastOrNull()?.index ?: NONE)
            Key.Escape -> letGo(state)
            Key.Enter, Key.NumPadEnter, Key.Spacebar -> pressByKey(at)
            else -> false
        }
    }

    private fun goTo(index: Int): Boolean {
        if (index >= 0) {
            pointAt(index, keys = true)
            bring(index)
        }
        return index >= 0
    }

    private fun pressByKey(index: Int): Boolean {
        if (index >= 0) hand(index)
        return index >= 0
    }

    private fun pointAt(
        index: Int,
        keys: Boolean
    ) {
        val selection = parts.selectionOf(index)
        mine = selection
        byKeys = keys
        state.selection = selection
    }

    /** Hands the value [index] to whoever asked for presses, and reports the press. */
    private fun hand(index: Int) {
        val call = pointing.onSelect ?: return
        val point = parts.pointAt(index) ?: return
        call(point)
        pointing.report.selected(parts.reported(index))
    }
}

/** Lets go of what is pointed at. True where there was something to let go of: Escape is the chart's only then. */
private fun letGo(state: ChartState): Boolean {
    val had = state.selection != null
    state.selection = null
    return had
}
