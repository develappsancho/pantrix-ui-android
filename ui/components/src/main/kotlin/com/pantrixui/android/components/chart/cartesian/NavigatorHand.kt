package com.pantrixui.android.components.chart.cartesian

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ZOOMED_BACK
import com.pantrixui.android.components.chart.common.ZOOMED_ON
import com.pantrixui.android.components.chart.common.about
import com.pantrixui.android.components.chart.common.endMovedBy
import com.pantrixui.android.components.chart.common.movedBy
import com.pantrixui.android.components.chart.common.share
import com.pantrixui.android.components.chart.common.startMovedBy
import kotlin.math.abs

/**
 * The strip all the places of a chart lie on, from [left] to [right] of its box: the first place at its start,
 * which is its right in a language read from the right, and the last at its end. The strip of a chart whose places
 * go down its side goes down too, and is a strip of its frame, from its top, whichever way lines go.
 */
internal class Track(
    val left: Float,
    val right: Float,
    val rtl: Boolean
) {
    val wide: Float get() = right - left

    /** Where the share [share] of all the places is along the strip. */
    fun x(share: Float): Float = if (rtl) right - share * wide else left + share * wide

    /** How far along all the places the point [x] of the strip is: nought before its start, one past its end. */
    fun share(x: Float): Float = if (wide <= 0f) 0f else ((if (rtl) right - x else x - left) / wide).coerceIn(0f, 1f)
}

/** What of the part in view a pointer has hold of on the strip: one of its two ends, or all of it. */
internal enum class Grip {
    Start,
    End,
    Part
}

/**
 * The grip a pointer takes at the share [at] of the strip, where the part in view runs from [start] to [end]: an
 * end, where the pointer is no further from it than [reach] and, inside the part, no further than a third of the
 * part, so that a narrow part can still be taken hold of by its middle; the part itself anywhere else in it; and
 * null outside it, where there is nothing to take hold of.
 */
internal fun gripAt(
    at: Float,
    start: Float,
    end: Float,
    reach: Float
): Grip? {
    val inside = at in start..end
    val near = if (inside) minOf(reach, (end - start) / THIRD) else reach
    val toStart = abs(at - start)
    val toEnd = abs(at - end)
    return when {
        toStart <= near && toStart <= toEnd -> Grip.Start
        toEnd <= near -> Grip.End
        inside -> Grip.Part
        else -> null
    }
}

/**
 * What a pointer and the keys do on a chart's navigator: they take hold of the part in view by an end or by its
 * middle and move it, bring it to where the strip is pressed, and move it by the arrows.
 *
 * @property reach How near an end of the part a pointer takes hold of it, in pixels.
 */
@Stable
internal class NavigatorHand(
    private val holder: PlotHolder,
    private val pointing: () -> Pointing,
    var reach: Float = 0f
) {
    private val state: ChartState get() = pointing().state
    private val zoom = ZoomHand(holder, pointing)

    /** What a pointer's drag has hold of, from the drag's start to its end; null while nothing is dragged. */
    var held: Grip? by mutableStateOf(null)
        private set

    /**
     * Where the pointer last went down on the strip. A drag is known for one only once the pointer has gone some
     * way, and what it has hold of is what it went down on, not what it has got to by then.
     */
    var pressedAt: Float = 0f

    /**
     * The strip, as the chart's plot was last laid out: as long as the plot, and under it; or beside it, from the
     * plot's top to its foot, where the places go down its side.
     */
    fun track(): Track? = holder.geometry?.let { geometry ->
        geometry.turn?.let { Track(it.screen.top, it.screen.bottom, rtl = false) }
            ?: Track(geometry.plot.left, geometry.plot.right, geometry.rtl)
    }

    /** A press at [x] along the strip outside the part in view brings the part there, its middle under the press. */
    fun tap(x: Float) {
        val track = track() ?: return
        val at = track.share(x)
        if (at !in state.window) state.show(state.window.about(at))
    }

    /**
     * A drag begins, of a pointer that went down at [pressedAt]: on an end of the part in view, which it then
     * moves; in the part, which it takes along; or outside it, and then the part comes to where it went down first.
     */
    fun grab() {
        val track = track() ?: return
        held = gripUnder(pressedAt)
        if (held == null) {
            state.show(state.window.about(track.share(pressedAt)))
            held = Grip.Part
        }
    }

    /** The drag has ended, or was given up: nothing is held. */
    fun release() {
        held = null
    }

    /**
     * What a pointer at [x] along the strip would take hold of, were it to go down there: an end of the part in
     * view, the part, or null outside it.
     */
    fun gripUnder(x: Float): Grip? {
        val track = track() ?: return null
        val part = state.window
        val near = if (track.wide > 0f) reach / track.wide else 0f
        return gripAt(track.share(x), part.start, part.endInclusive, near)
    }

    /** The pointer went [by] so far along the strip: what it has hold of goes with it. */
    fun drag(by: Float) {
        val track = track()?.takeIf { it.wide > 0f } ?: return
        val least = pointing().zoom?.least ?: return
        val along = (if (track.rtl) -by else by) / track.wide
        val part = state.window
        state.show(
            when (held) {
                Grip.Start -> part.startMovedBy(along, least)
                Grip.End -> part.endMovedBy(along, least)
                Grip.Part -> part.movedBy(along)
                null -> part
            }
        )
    }

    /**
     * A key: the arrows the strip goes along move the part in view a quarter of itself along the places, as the eye
     * sees them, Home and End take it to the first place and to the last, and plus, minus and nought do what they do
     * on the plot. True where the key was the strip's: while all the places are in view the part has nowhere to go.
     */
    fun key(
        event: KeyEvent,
        rtl: Boolean
    ): Boolean {
        if (event.type != KeyEventType.KeyDown) return false
        // Down a strip that goes down the chart, whichever way lines go; along one under it, as lines go.
        val down = holder.geometry?.turn != null
        val onwards = if (rtl && !down) -1f else 1f
        val next = if (down) Key.DirectionDown else Key.DirectionRight
        val back = if (down) Key.DirectionUp else Key.DirectionLeft
        return when (event.key) {
            next -> moved(onwards * state.window.share * STEP)
            back -> moved(-onwards * state.window.share * STEP)
            Key.MoveHome -> moved(-1f)
            Key.MoveEnd -> moved(1f)
            else -> zoom.key(event.key, pointed = -1)
        }
    }

    private fun moved(by: Float): Boolean {
        if (!state.zoomed) return false
        state.show(state.window.movedBy(by))
        pointing().report.zoomed(if (by < 0f) ZOOMED_BACK else ZOOMED_ON)
        return true
    }
}

private const val THIRD = 3f

/** How much of itself an arrow moves the part in view: what a button moves it by. */
private const val STEP = 0.25f
