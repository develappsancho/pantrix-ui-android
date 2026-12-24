package com.pantrixui.android.components.chart.statustracker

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
import com.pantrixui.android.components.chart.common.ChartReport
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.StillMouse
import com.pantrixui.android.components.chart.common.wholeOf

/**
 * The block of [count] that a point [x] along a row [width] wide is on, counted from nought: from where lines start,
 * which with [rtl] is the right. Null in a row with no blocks or of no width.
 */
internal fun blockAt(
    x: Float,
    width: Float,
    count: Int,
    rtl: Boolean
): Int? {
    if (count <= 0 || width <= 0f) return null
    val along = (if (rtl) width - x else x).coerceIn(0f, width)
    return (along / width * count).toInt().coerceAtMost(count - 1)
}

/**
 * The block the selection [selection] points at in a row of [count] blocks, or null where it points at none. A place
 * is a whole number of whatever kind, two and nought as much as two.
 */
internal fun pointedBlock(
    selection: ChartSelection?,
    count: Int
): Int? = wholeOf(selection?.x)?.takeIf { it in 0 until count }

/**
 * What pointing at a tracker does.
 *
 * @property state Where the block that is pointed at is kept.
 * @property onSelect What a press on a block calls, with the block's place counted from nought.
 * @property report Where a press is reported.
 */
@Stable
internal class TrackerPointing(
    val state: ChartState,
    val onSelect: ((Int) -> Unit)?,
    val report: ChartReport
)

/**
 * What a pointer, a finger and the keys do to a status tracker: they point at a block, let go of it, and press it.
 *
 * @property count How many blocks the row has now.
 * @property width How wide the row was last laid out, in pixels.
 * @property rtl Whether the row is laid out from the right.
 * @property pointing What pointing at it does.
 */
@Stable
internal class TrackerHand(var pointing: TrackerPointing) {
    var count: Int = 0
    var width: Float = 0f
    var rtl: Boolean = false

    /** Whether the pointer last seen is a mouse: one points by being over a block, and a finger by touching it. */
    var mouse: Boolean = false

    /** What this hand last pointed at, and whether the keys went there: a hand lets go only of its own. */
    private var mine: ChartSelection? = null
    private var byKeys: Boolean by mutableStateOf(false)

    /** What the keys have gone to and still point at, which a screen reader is told: null where nothing is. */
    val goneTo: ChartSelection? get() = state.selection?.takeIf { byKeys && it == mine }

    private val state: ChartState get() = pointing.state

    private fun under(at: Offset): ChartSelection? = blockAt(at.x, width, count, rtl)?.let { ChartSelection(it) }

    /** Where the mouse last moved to, and what it found there. */
    private val still = StillMouse()

    /** A mouse at [at]: the block under it is pointed at, unless the move is its last sent again. */
    fun hover(at: Offset) {
        val over = under(at)
        if (still.moved(at, over)) over?.let { pointAt(it, keys = false) }
    }

    /** The pointer has left the row: what it pointed at is let go of, and what the keys went to is kept. */
    fun left() {
        still.left()
        if (!byKeys && mine != null && state.selection == mine) state.selection = null
    }

    /** The focus has left the row: what the keys went to is let go of, and what a pointer points at is kept. */
    fun leftByFocus() {
        if (byKeys && state.selection == mine) state.selection = null
    }

    /**
     * A press at [at]: the block under it is pointed at and handed to whoever asked for presses. A finger on the
     * block it already points at lets go of it instead.
     */
    fun press(at: Offset) {
        val pressed = under(at) ?: return
        if (!mouse && state.selection == pressed) {
            state.selection = null
        } else {
            pointAt(pressed, keys = false)
            hand(pressed)
        }
    }

    /**
     * A key: the arrows go to the block the way they point, Home and End to the first and the last, Escape lets go,
     * and Enter and Space press. True where the key was the tracker's.
     */
    fun key(event: KeyEvent): Boolean {
        if (event.type != KeyEventType.KeyDown) return false
        val at = pointedBlock(state.selection, count) ?: -1
        val onwards = if (rtl) -1 else 1
        return when (event.key) {
            Key.DirectionRight -> goTo(blockAfter(at, onwards, count))
            Key.DirectionLeft -> goTo(blockAfter(at, -onwards, count))
            Key.MoveHome -> goTo(minOf(0, count - 1))
            Key.MoveEnd -> goTo(count - 1)
            Key.Escape -> letGo(state)
            Key.Enter, Key.NumPadEnter, Key.Spacebar -> pressByKey()
            else -> false
        }
    }

    private fun goTo(index: Int): Boolean {
        if (index >= 0) pointAt(ChartSelection(index), keys = true)
        return index >= 0
    }

    private fun pointAt(
        selection: ChartSelection,
        keys: Boolean
    ) {
        mine = selection
        byKeys = keys
        state.selection = selection
    }

    private fun pressByKey(): Boolean {
        val selection = state.selection
        if (selection != null) hand(selection)
        return selection != null
    }

    /** Hands the block at [selection] to whoever asked for presses, and reports the press by the block's number. */
    private fun hand(selection: ChartSelection) {
        val call = pointing.onSelect ?: return
        val index = pointedBlock(selection, count) ?: return
        call(index)
        pointing.report.selected("${index + 1}")
    }
}

/** Lets go of what is pointed at. True where there was something to let go of: Escape is the row's only then. */
private fun letGo(state: ChartState): Boolean {
    val had = state.selection != null
    state.selection = null
    return had
}

/**
 * The block the arrows go to from the block [at], [by] one onwards or one back, in a row of [count]: they stop at
 * the row's two ends. From no block, which is -1, they go to the first, or to the last where they go backwards; -1
 * in a row with none.
 */
internal fun blockAfter(
    at: Int,
    by: Int,
    count: Int
): Int = when {
    count <= 0 -> -1
    at < 0 -> if (by > 0) 0 else count - 1
    else -> (at + by).coerceIn(0, count - 1)
}
