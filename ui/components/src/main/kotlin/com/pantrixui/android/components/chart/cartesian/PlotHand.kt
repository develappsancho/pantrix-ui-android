package com.pantrixui.android.components.chart.cartesian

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
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.StillMouse

/**
 * What a pointer, a finger and the keys do to a plot: they point at a place, let go of it, and press it.
 *
 * It goes by the chart as it is now and by where the plot was last laid out, so that what answers a pointer is what
 * is on the screen.
 *
 * @property chart The chart as it is drawn now.
 * @property pointing What pointing at it does.
 */
@Stable
internal class PlotHand(
    private val holder: PlotHolder,
    var chart: ChartParts,
    var pointing: Pointing
) {
    /** Whether the pointer last seen is a mouse: one points by being over the plot, and a finger by touching it. */
    var mouse: Boolean = false

    /**
     * What this hand last pointed at, and whether it was the keys that went there. A hand lets go only of what it
     * pointed at itself: a place that another chart with the same state points at, or that the screen has set, is
     * not this plot's to let go of.
     */
    private var mine: ChartSelection? = null
    private var byKeys: Boolean by mutableStateOf(false)

    /** What the keys have gone to and still point at, which a screen reader is told: null where nothing is. */
    val goneTo: ChartSelection? get() = state.selection?.takeIf { byKeys && it == mine }

    private val state: ChartState get() = pointing.state
    private val model: CartesianModel get() = chart.model

    /** What changes the part of the places that is in view, in a chart that can be looked at closer. */
    val zoom: ZoomHand = ZoomHand(holder) { pointing }

    /** Whether the plot was last laid out with its places down its side: turned onto the screen. */
    val turned: Boolean get() = holder.geometry?.turn != null

    /** Where the mouse last moved to over the plot, and what it pointed at there. */
    private val still = StillMouse()

    /**
     * Points at the place under [at], on the screen. A mouse that [hovers] there points at it unless the move is its
     * last sent again.
     */
    fun point(
        at: Offset,
        hovers: Boolean = false
    ) {
        val geometry = holder.geometry ?: return
        // A place held by a press stays where it is under a mouse that moves on.
        if (hovers && state.holds(pointing.pin)) return
        val now = selectionAt(geometry.fromScreen(at), geometry, model.places, chart.stand, pointing.shared)
        if (!hovers || still.moved(at, now)) {
            pointAt(now, keys = false)
            state.hovered = if (hovers) now else null
        }
    }

    /** The pointer has left the plot: what it pointed at is let go of, and what the keys went to is kept. */
    fun left() {
        still.left()
        if (!byKeys && state.selection == mine && !state.holds(pointing.pin)) state.selection = null
    }

    /** The focus has left the plot: what the keys went to is let go of, and what a pointer points at is kept. */
    fun leftByFocus() {
        if (byKeys && state.selection == mine) state.selection = null
    }

    /**
     * A press [on] the screen: the place under it is pointed at, and its value handed to whoever asked for presses. A
     * finger on the place it already points at lets go of it instead; a mouse is over what it presses either way.
     */
    fun press(on: Offset) {
        val geometry = holder.geometry ?: return
        val at = geometry.fromScreen(on)
        val pressed = selectionAt(at, geometry, model.places, chart.stand, pointing.shared) ?: return
        if (!mouse && state.selection == pressed) {
            state.selection = null
        } else {
            pointAt(pressed, keys = false)
            state.hovered = null
            hand(pressed, nearest = nearestSeries(model.indexOf(pressed.x), at, geometry, chart.stand))
        }
    }

    /**
     * A key: the arrows along the chart go to the next place and the one before, as the eye sees them, Home and End
     * to the first and the last, the arrows up and down to the next higher and the next lower value where the
     * series are told apart, Escape lets go, and Enter and Space press. In a chart that can be looked at closer,
     * plus looks closer and minus further off, and nought shows all the places again. A chart whose places go down
     * its side takes the arrows the other way about: down and up go along the places, and the arrows along it to the
     * value next higher the way the values go and the next lower. True where the key was the chart's.
     */
    fun key(
        event: KeyEvent,
        rtl: Boolean
    ): Boolean {
        if (event.type != KeyEventType.KeyDown) return false
        val onwards = if (rtl) -1 else 1
        val at = state.selection?.let { model.indexOf(it.x) } ?: -1
        val last = model.places.lastIndex
        return when (alongKey(event.key, turned = holder.geometry?.turn != null, rtl)) {
            Key.DirectionRight -> goTo(placeAfter(at, onwards, last))
            Key.DirectionLeft -> goTo(placeAfter(at, -onwards, last))
            Key.MoveHome -> goTo(0)
            Key.MoveEnd -> goTo(last)
            Key.DirectionUp -> otherSeries(-1)
            Key.DirectionDown -> otherSeries(1)
            Key.Escape -> letGo(state)
            Key.Enter, Key.NumPadEnter, Key.Spacebar -> pressByKey()
            else -> zoom.key(event.key, pointed = at)
        }
    }

    private fun goTo(index: Int): Boolean {
        val place = model.places.getOrNull(index) ?: return false
        val series = if (pointing.shared) null else seriesAt(chart.shown, index, was = state.selection?.series)
        pointAt(ChartSelection(place, series), keys = true)
        zoom.show(index)
        return true
    }

    private fun otherSeries(by: Int): Boolean {
        val selection = state.selection?.takeUnless { pointing.shared }
        val index = selection?.let { model.indexOf(it.x) } ?: -1
        // From the highest down, as they stand in the plot, each by its own axis: up is the value next above, and
        // down the one next under.
        val geometry = holder.geometry
        val ordered = chart.stand.levels.filter { it.to.getOrNull(index) != null }.sortedBy { levels ->
            val to = levels.to[index] ?: 0.0
            geometry?.readBy(levels.run.series.axis)?.y(to) ?: -to.toFloat()
        }
        val next = ordered.getOrNull(ordered.indexOfFirst { it.run.series.key == selection?.series } + by)
        if (selection != null && next != null) pointAt(selection.copy(series = next.run.series.key), keys = true)
        // The key is the chart's while a series is pointed at, at the highest and the lowest value too.
        return selection != null
    }

    private fun pointAt(
        selection: ChartSelection?,
        keys: Boolean
    ) {
        mine = selection
        byKeys = keys
        state.selection = selection
    }

    private fun pressByKey(): Boolean {
        val selection = state.selection ?: return false
        hand(selection, nearest = seriesAt(chart.shown, model.indexOf(selection.x), was = selection.series))
        return true
    }

    /**
     * Hands the value at [selection] to whoever asked for presses, and reports the press: the value of the series
     * that is pointed at, or of [nearest] where the place's series are pointed at together.
     */
    private fun hand(
        selection: ChartSelection,
        nearest: String?
    ) {
        val call = pointing.onSelect ?: return
        val index = model.indexOf(selection.x)
        val series = selection.series ?: nearest
        val point = chart.pointsAt(index, series).firstOrNull() ?: return
        call(point)
        pointing.report.selected(point.series)
    }
}

/**
 * [key] as a chart whose places go along its foot takes it: where they go down its side, [turned], down is the arrow
 * the places go on with and up the one they go back with, and the arrow the values grow towards is up.
 */
private fun alongKey(
    key: Key,
    turned: Boolean,
    rtl: Boolean
): Key = if (!turned) {
    key
} else {
    when (key) {
        Key.DirectionDown -> if (rtl) Key.DirectionLeft else Key.DirectionRight
        Key.DirectionUp -> if (rtl) Key.DirectionRight else Key.DirectionLeft
        Key.DirectionRight -> if (rtl) Key.DirectionDown else Key.DirectionUp
        Key.DirectionLeft -> if (rtl) Key.DirectionUp else Key.DirectionDown
        else -> key
    }
}

/** Lets go of what is pointed at. True where there was something to let go of: Escape is the chart's only then. */
private fun letGo(state: ChartState): Boolean {
    val had = state.selection != null
    state.selection = null
    return had
}

/**
 * The place the arrows go to from the place [at], [by] one onwards or one back, in a chart whose last place is
 * [last]. From no place, which is -1, they go to the first, or to the last where they go backwards.
 */
private fun placeAfter(
    at: Int,
    by: Int,
    last: Int
): Int = if (at < 0) (if (by > 0) 0 else last) else (at + by).coerceIn(0, maxOf(last, 0))

/**
 * The series pointed at the place [index] of the series [shown]: [was], the one that was pointed at, where it has a
 * value there, or the first that has.
 */
private fun seriesAt(
    shown: List<SeriesRun>,
    index: Int,
    was: String?
): String? {
    val there = shown.filter { it.values.getOrNull(index) != null }.map { it.series.key }
    return was?.takeIf { it in there } ?: there.firstOrNull()
}
