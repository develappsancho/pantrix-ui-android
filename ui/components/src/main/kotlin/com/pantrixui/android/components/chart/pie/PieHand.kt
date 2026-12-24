package com.pantrixui.android.components.chart.pie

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
import com.pantrixui.android.components.chart.common.placeRound

/**
 * What pointing at a pie does.
 *
 * @property state Where the slice that is pointed at is kept.
 * @property onSelect What a press on a slice calls.
 * @property report Where a press is reported.
 * @property pin Whether a press holds the tooltip open.
 */
@Stable
internal class PiePointing(
    val state: ChartState,
    val onSelect: ((ChartPoint) -> Unit)?,
    val report: ChartReport,
    val pin: Boolean = false
)

/**
 * What a pointer, a finger and the keys do to a pie: they point at a slice, let go of it, and press it.
 *
 * It goes by the pie as it is now and by where it was last laid out, so that what answers a pointer is what is on
 * the screen.
 *
 * @property pie The pie as it is drawn now.
 * @property pointing What pointing at it does.
 */
@Stable
internal class PieHand(
    private val holder: PieHolder,
    var pie: PieParts,
    var pointing: PiePointing
) {
    /** Whether the pointer last seen is a mouse: one points by being over a slice, and a finger by touching it. */
    var mouse: Boolean = false

    /**
     * What this hand last pointed at, and whether it was the keys that went there. A hand lets go only of what it
     * pointed at itself: a slice that another chart with the same state points at is not this pie's to let go of.
     */
    private var mine: ChartSelection? = null
    private var byKeys: Boolean by mutableStateOf(false)

    /** What the keys have gone to and still point at, which a screen reader is told: null where nothing is. */
    val goneTo: ChartSelection? get() = state.selection?.takeIf { byKeys && it == mine }

    private val state: ChartState get() = pointing.state

    /** The slice under [at], as what a state is told is pointed at, or null where there is none. */
    private fun under(at: Offset): ChartSelection? =
        holder.geometry?.arcAt(at, pie.arcs)?.let { ChartSelection(pie.model.keys[it.index]) }

    /** Where the mouse last moved to, and what it found there. */
    private val still = StillMouse()

    /**
     * A mouse at [at]: the slice under it is pointed at, and off every slice what it pointed at is let go of, unless
     * the move is its last sent again.
     */
    fun hover(at: Offset) {
        // A slice held by a press stays where it is under a mouse that moves on.
        if (state.holds(pointing.pin)) return
        val over = under(at)
        if (!still.moved(at, over)) return
        if (over != null) {
            pointAt(over, keys = false)
            state.hovered = over
        } else {
            left()
        }
    }

    /** The pointer has left the pie: what it pointed at is let go of, and what the keys went to is kept. */
    fun left() {
        still.left()
        val ours = mine != null && state.selection == mine
        if (!byKeys && ours && !state.holds(pointing.pin)) state.selection = null
    }

    /** The focus has left the pie: what the keys went to is let go of, and what a pointer points at is kept. */
    fun leftByFocus() {
        if (byKeys && state.selection == mine) state.selection = null
    }

    /**
     * A press at [at]: the slice under it is pointed at, and handed to whoever asked for presses. A finger on the
     * slice it already points at lets go of it instead, and so does a finger off every slice.
     */
    fun press(at: Offset) {
        val pressed = under(at)
        val letsGo = !mouse && state.selection == (pressed ?: mine)
        when {
            letsGo -> {
                state.selection = null
            }

            pressed != null -> {
                pointAt(pressed, keys = false)
                state.hovered = null
                hand(pressed)
            }
        }
    }

    /**
     * A key: the arrows go to the next slice round the pie and to the one before, and past the last slice to the
     * first again, Home and End to the first and the last, Escape lets go, and Enter and Space press. True where
     * the key was the pie's.
     */
    fun key(event: KeyEvent): Boolean {
        if (event.type != KeyEventType.KeyDown) return false
        // The slices that have a part of the pie, in their order round it: what the arrows go through.
        val drawn = pie.arcs.map { it.index }
        val at = drawn.indexOf(state.selection?.let { pie.model.indexOf(it.x) } ?: -1)
        return when (event.key) {
            Key.DirectionRight, Key.DirectionDown -> goTo(drawn.getOrNull(placeRound(at, 1, drawn.size)))
            Key.DirectionLeft, Key.DirectionUp -> goTo(drawn.getOrNull(placeRound(at, -1, drawn.size)))
            Key.MoveHome -> goTo(drawn.firstOrNull())
            Key.MoveEnd -> goTo(drawn.lastOrNull())
            Key.Escape -> letGo(state)
            Key.Enter, Key.NumPadEnter, Key.Spacebar -> pressByKey()
            else -> false
        }
    }

    private fun goTo(index: Int?): Boolean {
        if (index != null) pointAt(ChartSelection(pie.model.keys[index]), keys = true)
        return index != null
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

    /** Hands the slice at [selection] to whoever asked for presses, and reports the press. */
    private fun hand(selection: ChartSelection) {
        val call = pointing.onSelect ?: return
        val point = pie.pointAt(pie.model.indexOf(selection.x)) ?: return
        call(point)
        pointing.report.selected(point.series)
    }
}

/** Lets go of what is pointed at. True where there was something to let go of: Escape is the pie's only then. */
private fun letGo(state: ChartState): Boolean {
    val had = state.selection != null
    state.selection = null
    return had
}
