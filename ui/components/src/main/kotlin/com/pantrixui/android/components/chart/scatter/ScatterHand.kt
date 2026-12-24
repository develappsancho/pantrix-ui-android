package com.pantrixui.android.components.chart.scatter

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartReport
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.StillMouse

/**
 * What pointing at a scatter chart does.
 *
 * @property state Where the point that is pointed at is kept.
 * @property tooltip The chart's tooltip, which says whether lines mark the point. A chart with none marks it.
 * @property onSelect What a press on a point calls.
 * @property report Where a press is reported.
 */
@Stable
internal class ScatterPointing(
    val state: ChartState,
    val tooltip: ChartTooltip?,
    val onSelect: ((ChartPoint) -> Unit)?,
    val report: ChartReport
) {
    val crosshair: Boolean get() = tooltip?.crosshair ?: true
    val pin: Boolean get() = tooltip?.pin ?: false
}

/**
 * How far from a point's edge a pointer still points at it, in pixels.
 *
 * @property mouse Under a mouse, which is aimed.
 * @property finger Under a finger, which covers what it aims at.
 */
@Stable
internal class DotSlack(
    val mouse: Float,
    val finger: Float
)

/**
 * What a pointer, a finger and the keys do to a scatter chart: they point at a point, let go of it, and press it.
 *
 * It goes by the chart as it is now and by where it was last laid out, so that what answers a pointer is what is on
 * the screen.
 *
 * @property parts The chart as it is drawn now.
 * @property pointing What pointing at it does.
 * @property slack How near a pointer has to be.
 */
@Stable
internal class ScatterHand(
    private val holder: ScatterHolder,
    var parts: ScatterParts,
    var pointing: ScatterPointing,
    var slack: DotSlack
) {
    /** Whether the pointer last seen is a mouse: one points by being over a point, and a finger by touching it. */
    var mouse: Boolean = false

    /**
     * What this hand last pointed at, and whether it was the keys that went there. A hand lets go only of what it
     * pointed at itself: a point that another chart with the same state points at is not this chart's to let go of.
     */
    private var mine: ChartSelection? = null
    private var byKeys: Boolean by mutableStateOf(false)

    /** What the keys have gone to and still point at, which a screen reader is told: null where nothing is. */
    val goneTo: ChartSelection? get() = state.selection?.takeIf { byKeys && it == mine }

    private val state: ChartState get() = pointing.state

    /** Brings the point the keys have gone to into view, where only a part of the chart's values is. */
    var bring: (Offset) -> Unit = {}

    /**
     * The point under [at], or near enough to it, or null where there is none. Of a chart looked at closer, only a
     * point in view: one that is cut off at the plot's side is not pointed at from inside it.
     */
    private fun under(at: Offset): ScatterAt? = holder.geometry?.let { geometry ->
        val plot = geometry.plot
        val dots = parts.dotsIn(geometry).filter { !state.zoomed || it.center.inside(plot) }
        nearestDot(at, dots, if (mouse) slack.mouse else slack.finger)?.at
    }

    /** Where the mouse last moved to, and what it found there. */
    private val still = StillMouse()

    /**
     * A mouse at [at]: the point under it is pointed at, and off every point what it pointed at is let go of, unless
     * the move is its last sent again.
     */
    fun hover(at: Offset) {
        // A point held by a press stays where it is under a mouse that moves on.
        if (state.holds(pointing.pin)) return
        val over = under(at)
        if (!still.moved(at, over)) return
        if (over != null) {
            pointAt(over, keys = false)
            state.hovered = state.selection
        } else {
            left()
        }
    }

    /** The pointer has left the points: what it pointed at is let go of, and what the keys went to is kept. */
    fun left() {
        still.left()
        val ours = mine != null && state.selection == mine
        if (!byKeys && ours && !state.holds(pointing.pin)) state.selection = null
    }

    /** The focus has left the chart: what the keys went to is let go of, and what a pointer points at is kept. */
    fun leftByFocus() {
        if (byKeys && state.selection == mine) state.selection = null
    }

    /**
     * A press at [at]: the point under it is pointed at, and handed to whoever asked for presses. A finger on the
     * point it already points at lets go of it instead, and so does a finger off every point.
     */
    fun press(at: Offset) {
        val pressed = under(at)
        val pointed = parts.find(state.selection)
        val letsGo = !mouse && if (pressed == null) state.selection == mine else pressed == pointed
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
     * A key: the arrows along the chart go to the next point of the series and to the one before, as its points
     * stand along the chart and, laid out from the [rtl], the way the arrow points; the arrows up and down go to
     * the series before and after, to its point nearest the one they come from; Home and End go to the series'
     * first point and its last, Escape lets go, and Enter and Space press. True where the key was the chart's.
     */
    fun key(
        event: KeyEvent,
        rtl: Boolean
    ): Boolean {
        if (event.type != KeyEventType.KeyDown) return false
        val from = parts.find(state.selection)
        val onwards = if (rtl) -1 else 1
        return when (event.key) {
            Key.DirectionRight -> goTo(parts.shown.beside(from, onwards))
            Key.DirectionLeft -> goTo(parts.shown.beside(from, -onwards))
            Key.DirectionDown -> goTo(parts.shown.inSeries(from, 1, ::way))
            Key.DirectionUp -> goTo(parts.shown.inSeries(from, -1, ::way))
            Key.MoveHome -> goTo(parts.shown.endOf(from, last = false))
            Key.MoveEnd -> goTo(parts.shown.endOf(from, last = true))
            Key.Escape -> letGo(state)
            Key.Enter, Key.NumPadEnter, Key.Spacebar -> from?.let(::hand) != null
            else -> false
        }
    }

    /** How far [one] is drawn from [other]: what the nearest point of another series is found by. */
    private fun way(
        one: ScatterDot,
        other: ScatterDot
    ): Float = holder.geometry?.let { (it.at(one.x, one.y) - it.at(other.x, other.y)).getDistance() } ?: 0f

    private fun goTo(at: ScatterAt?): Boolean {
        if (at != null) {
            pointAt(at, keys = true)
            holder.geometry?.let { bring(parts.place(at, it).center) }
        }
        return at != null
    }

    private fun pointAt(
        at: ScatterAt,
        keys: Boolean
    ) {
        mine = at.selection
        byKeys = keys
        state.selection = at.selection
    }

    /** Hands the point [at] to whoever asked for presses, and reports the press by the point's series. */
    private fun hand(at: ScatterAt) {
        val call = pointing.onSelect ?: return
        call(parts.point(at))
        pointing.report.selected(at.run.series.key)
    }
}

/** Lets go of what is pointed at. True where there was something to let go of: Escape is the chart's only then. */
private fun letGo(state: ChartState): Boolean {
    val had = state.selection != null
    state.selection = null
    return had
}

/** Whether this point is in [box], its edges too: a point at the most of an axis stands on its edge. */
internal fun Offset.inside(box: Rect): Boolean = x in box.left..box.right && y in box.top..box.bottom
