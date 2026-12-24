package com.pantrixui.android.components.chart.radial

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
import com.pantrixui.android.components.chart.cartesian.CartesianModel
import com.pantrixui.android.components.chart.cartesian.ChartParts
import com.pantrixui.android.components.chart.cartesian.Pointing
import com.pantrixui.android.components.chart.cartesian.RunLevels
import com.pantrixui.android.components.chart.cartesian.SeriesRun
import com.pantrixui.android.components.chart.cartesian.Stand
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.Polar
import com.pantrixui.android.components.chart.common.StillMouse
import com.pantrixui.android.components.chart.common.placeRound
import com.pantrixui.android.components.chart.common.polarOf
import kotlin.math.abs

/**
 * What a pointer, a finger and the keys do to a round plot: they point at a place, let go of it, and press it.
 *
 * It goes by the chart as it is now and by where the plot was last laid out, so that what answers a pointer is what
 * is on the screen.
 *
 * @property chart The chart as it is drawn now.
 * @property pointing What pointing at it does.
 */
@Stable
internal class RadialHand(
    private val holder: RadialHolder,
    var chart: ChartParts,
    var pointing: Pointing
) {
    /** Whether the pointer last seen is a mouse: one points by being over the plot, and a finger by touching it. */
    var mouse: Boolean = false

    /**
     * What this hand last pointed at, and whether it was the keys that went there. A hand lets go only of what it
     * pointed at itself: a place that another chart with the same state points at is not this plot's to let go of.
     */
    private var mine: ChartSelection? = null
    private var byKeys: Boolean by mutableStateOf(false)

    /** What the keys have gone to and still point at, which a screen reader is told: null where nothing is. */
    val goneTo: ChartSelection? get() = state.selection?.takeIf { byKeys && it == mine }

    private val state: ChartState get() = pointing.state
    private val model: CartesianModel get() = chart.model

    /**
     * What a pointer at [at] points at: the place it is at, and, where the series are told apart, the series whose
     * value there is drawn nearest it. Null off the plot.
     */
    private fun under(at: Offset): Under? = holder.geometry?.let { geometry ->
        val index = geometry.placeAt(at)
        model.places.getOrNull(index)?.let { place ->
            val nearest = nearestSeries(index, polarOf(geometry.center, at), geometry, chart.stand)
            Under(ChartSelection(place, nearest.takeUnless { pointing.shared }), nearest)
        }
    }

    /** Where the mouse last moved to, and what it found there. */
    private val still = StillMouse()

    /**
     * A mouse at [at]: the place under it is pointed at, and off the plot what it pointed at is let go of, unless
     * the move is its last sent again.
     */
    fun hover(at: Offset) {
        // A place held by a press stays where it is under a mouse that moves on.
        if (state.holds(pointing.pin)) return
        val over = under(at)
        if (!still.moved(at, over?.selection)) return
        if (over != null) {
            pointAt(over.selection, keys = false)
            state.hovered = over.selection
        } else {
            left()
        }
    }

    /**
     * The pointer has left the plot, or with [focus] the focus has: what a pointer pointed at is let go of when
     * the pointer leaves, and what the keys went to when the focus does. The other's is kept.
     */
    fun left(focus: Boolean = false) {
        if (!focus) still.left()
        val held = !focus && state.holds(pointing.pin)
        val ours = mine != null && state.selection == mine
        if (byKeys == focus && ours && !held) state.selection = null
    }

    /**
     * A press at [at]: the place under it is pointed at, and its value handed to whoever asked for presses. A
     * finger on the place it already points at lets go of it instead, and so does a finger off the plot.
     */
    fun press(at: Offset) {
        val pressed = under(at)
        val letsGo = !mouse && state.selection == (pressed?.selection ?: mine)
        when {
            letsGo -> {
                state.selection = null
            }

            pressed != null -> {
                pointAt(pressed.selection, keys = false)
                state.hovered = null
                hand(pressed.selection, pressed.nearest)
            }
        }
    }

    /**
     * A key: the arrows go to the next place round the plot and to the one before, and past the last place to the
     * first again; where the series are told apart the arrows up and down go from one series to the next at the
     * place. Home and End go to the first place and the last, Escape lets go, and Enter and Space press. True where
     * the key was the chart's.
     */
    fun key(event: KeyEvent): Boolean {
        if (event.type != KeyEventType.KeyDown) return false
        val at = state.selection?.let { model.indexOf(it.x) } ?: -1
        val count = model.places.size
        return when (event.key) {
            Key.DirectionRight -> goTo(placeRound(at, 1, count))
            Key.DirectionLeft -> goTo(placeRound(at, -1, count))
            Key.DirectionDown -> otherSeries(at, 1)
            Key.DirectionUp -> otherSeries(at, -1)
            Key.MoveHome -> goTo(minOf(0, count - 1))
            Key.MoveEnd -> goTo(count - 1)
            Key.Escape -> letGo(state)
            Key.Enter, Key.NumPadEnter, Key.Spacebar -> pressByKey(at)
            else -> false
        }
    }

    private fun goTo(index: Int): Boolean {
        val place = model.places.getOrNull(index)
        if (place != null) {
            val series = if (pointing.shared) null else seriesAt(chart.shown, index, was = state.selection?.series)
            pointAt(ChartSelection(place, series), keys = true)
        }
        return place != null
    }

    private fun pressByKey(index: Int): Boolean {
        val selection = state.selection
        if (selection != null) hand(selection, nearest = seriesAt(chart.shown, index, was = selection.series))
        return selection != null
    }

    /**
     * An arrow up or down: where the series are told apart, from the series that is pointed at the place [index]
     * to the one [by] after it that has a value there, and where they are not, on round the plot as the arrows
     * along it go.
     */
    private fun otherSeries(
        index: Int,
        by: Int
    ): Boolean {
        if (pointing.shared) return goTo(placeRound(index, by, model.places.size))
        val selection = state.selection
        val there = chart.shown.filter { it.values.getOrNull(index) != null }.map { it.series.key }
        val next = there.getOrNull(there.indexOf(selection?.series) + by)
        if (selection != null && next != null) pointAt(selection.copy(series = next), keys = true)
        // The key is the chart's while a place is pointed at, at the first series and the last too.
        return selection != null
    }

    private fun pointAt(
        selection: ChartSelection,
        keys: Boolean
    ) {
        mine = selection
        byKeys = keys
        state.selection = selection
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
        val point = chart.pointsAt(model.indexOf(selection.x), selection.series ?: nearest).firstOrNull() ?: return
        call(point)
        pointing.report.selected(point.series)
    }
}

/**
 * What is under a pointer.
 *
 * @property selection The place, with the series nearest the pointer where the series are told apart.
 * @property nearest The series whose value at the place is drawn nearest the pointer, whether they are or not.
 */
private class Under(
    val selection: ChartSelection,
    val nearest: String?
)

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

/** Lets go of what is pointed at. True where there was something to let go of: Escape is the chart's only then. */
private fun letGo(state: ChartState): Boolean {
    val had = state.selection != null
    state.selection = null
    return had
}

/**
 * The key of the series whose value at the place [index] is drawn nearest a pointer at [where] about the plot's
 * middle. A corner of a web is as far as it is nearer the middle or further from it than the pointer; a bar is no
 * way at all from a pointer that is on it, and as far as its nearer end from one that is in its part of the
 * sector, its ends on the rings where the pointer is: straight on a web. Of two that are as near, it is the one
 * drawn later, which is on top.
 */
internal fun nearestSeries(
    index: Int,
    where: Polar,
    geometry: RadialGeometry,
    stand: Stand
): String? = stand.levels.asReversed()
    .mapNotNull { levels ->
        val to = levels.to.getOrNull(index)
        to?.let { levels.run.series.key to geometry.wayTo(where, levels, index, it, stand) }
    }
    .minByOrNull { it.second }
    ?.first

/** How far a pointer at [where] is from what is drawn for the value that reaches [to] at the place [index]. */
private fun RadialGeometry.wayTo(
    where: Polar,
    levels: RunLevels,
    index: Int,
    to: Double,
    stand: Stand
): Float {
    val slot = stand.slots.of(levels.run.series.key)
    val ends = listOf(far(levels.from[index]), far(to)).map { ringAt(it, where.turn) }
    return if (slot == null) {
        abs(far(to) - where.far)
    } else {
        // The bars of a place share its sector, each a part of its sweep: a bar in another part is a turn away.
        val part = step / stand.slots.count
        val inItsPart = ((where.turn - step * index) / part).toInt() == slot
        val along = maxOf(ends.min() - where.far, where.far - ends.max(), 0f)
        if (inItsPart) along else along + outer
    }
}
