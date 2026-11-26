package com.pantrixui.android.components.chart.cartesian

import androidx.compose.runtime.Stable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ZOOMED_ALL
import com.pantrixui.android.components.chart.common.ZOOMED_IN
import com.pantrixui.android.components.chart.common.ZOOMED_OUT
import com.pantrixui.android.components.chart.common.ZOOM_STEP
import com.pantrixui.android.components.chart.common.movedBy
import com.pantrixui.android.components.chart.common.share
import com.pantrixui.android.components.chart.common.showing
import com.pantrixui.android.components.chart.common.turnedBy

/**
 * What the keys, a wheel, two fingers and a mouse's drag do to the part of a plot's places that is in view, in a
 * chart that can be looked at closer: in one that cannot, nothing, and the key or the turn is left to what the
 * chart stands in.
 *
 * It goes by where the plot was last laid out, and by the part in view as it is at this moment: the layout is a
 * frame behind the fingers, and the part in view is not.
 *
 * @property pointing What pointing at the chart does, as it is now: its state, its zoom and where it reports.
 */
@Stable
internal class ZoomHand(
    private val holder: PlotHolder,
    private val pointing: () -> Pointing
) {
    private val state: ChartState get() = pointing().state

    /**
     * A key: plus looks closer and minus further off, about the place [pointed], counted from nought, where it is
     * in view, and else about the middle of what is; nought shows all the places again. True where the key was the
     * chart's: a chart that shows all its places has nothing to show again.
     */
    fun key(
        key: Key,
        pointed: Int
    ): Boolean {
        val zoom = pointing().zoom ?: return false
        return when (key) {
            Key.Plus, Key.Equals, Key.NumPadAdd -> told(ZOOMED_IN) { state.zoomBy(zoom, ZOOM_STEP, shareOf(pointed)) }
            Key.Minus, Key.NumPadSubtract -> told(ZOOMED_OUT) { state.zoomBy(zoom, 1f / ZOOM_STEP, shareOf(pointed)) }
            Key.Zero, Key.NumPad0 -> state.zoomed && told(ZOOMED_ALL, state::resetZoom)
            else -> false
        }
    }

    /** Changes the part in view, and reports that a key did. */
    private inline fun told(
        to: String,
        change: () -> Unit
    ): Boolean {
        change()
        pointing().report.zoomed(to)
        return true
    }

    /** How far along all the places the place [index] stands, where it is in view. */
    private fun shareOf(index: Int): Float? {
        val geometry = holder.geometry ?: return null
        return geometry.xs.getOrNull(index)?.takeIf(geometry::inView)?.let(geometry::shareAt)
    }

    /**
     * A wheel turned over the plot at [at], on the screen, by [delta]. Held with the key that [zooming] is true for,
     * a turn away from the reader looks closer about the place under the pointer, and one towards them further off;
     * a turn along the places, while a part of them is in view, moves along them: across a plot whose places go
     * along its foot, and up and down one whose places go down its side. True where the turn was the chart's: any
     * other is left to what the chart stands in, a page that scrolls, and so is a turn along the places that moves
     * them no further, at an end of them.
     */
    fun wheel(
        delta: Offset,
        at: Offset,
        zooming: Boolean
    ): Boolean {
        val zoom = pointing().zoom
        val geometry = holder.geometry
        if (zoom == null || geometry == null) return false
        val down = geometry.turn != null
        // A turn towards the side lines end at goes on to the later places, and down a turned plot a turn down does.
        val along = when {
            down -> delta.y
            geometry.rtl -> -delta.x
            else -> delta.x
        }
        // Down a turned plot, a turn across it is not one along the places.
        val away = if (down && !zooming) delta.x else delta.y
        val share = shareAt(geometry.fromScreen(at).x, geometry)
        val part = state.window.turnedBy(along, away, share, zooming, zoom.least)
        val goes = part != null && (zooming || part != state.window)
        if (goes) state.show(checkNotNull(part))
        return goes
    }

    /**
     * Two fingers on the plot: moved [apart] times as far apart as they were, they look that many times closer
     * about the point [at] between them, on the screen, and moved by [pan] they take the places with them, as far
     * as they went along the places. True where the chart can be looked at closer.
     */
    fun pinch(
        apart: Float,
        pan: Offset,
        at: Offset
    ): Boolean {
        val zoom = pointing().zoom
        val geometry = holder.geometry
        if (zoom == null || geometry == null) return false
        state.zoomBy(zoom, apart, shareAt(geometry.fromScreen(at).x, geometry))
        // Down a turned plot the places go as the screen goes down.
        carry(if (geometry.turn != null) pan.y else pan.x, geometry)
        return true
    }

    /**
     * A mouse dragged [by] so far along the plot, in its frame, takes the places with it, while a part of them is in
     * view. True where it did: a chart that shows all its places, or that cannot be looked at closer, has nowhere to
     * go.
     */
    fun drag(by: Float): Boolean {
        val geometry = holder.geometry
        val goes = geometry != null && pointing().zoom != null && state.zoomed
        if (goes) carry(by, checkNotNull(geometry))
        return goes
    }

    /**
     * Where a part of the places is in view, moves it as little as brings the place [index] into it, with the half
     * band at each of its sides: the keys go to no place that is out of sight.
     */
    fun show(index: Int) {
        val geometry = holder.geometry?.takeIf { it.windowed } ?: return
        val at = geometry.shareAt(geometry.xs.getOrNull(index) ?: return)
        val half = geometry.band / 2f / geometry.whole.width
        state.show(state.window.showing((at - half).coerceAtLeast(0f), (at + half).coerceAtMost(1f)))
    }

    /** Moves the part in view as takes the places [by] so far along the plot, with what drags them. */
    private fun carry(
        by: Float,
        geometry: PlotGeometry
    ) {
        if (geometry.plot.width <= 0f) return
        // Dragged towards the side lines start at, the places go that way, and the later ones come into view.
        val onwards = if (geometry.rtl) by else -by
        state.show(state.window.movedBy(onwards / geometry.plot.width * state.window.share))
    }

    /** How far along all the places the point [x] of the plot is, by the part that is in view at this moment. */
    private fun shareAt(
        x: Float,
        geometry: PlotGeometry
    ): Float {
        val plot = geometry.plot
        val along = if (plot.width <= 0f) HALF else (if (geometry.rtl) plot.right - x else x - plot.left) / plot.width
        return state.window.start + along * state.window.share
    }
}

private const val HALF = 0.5f
