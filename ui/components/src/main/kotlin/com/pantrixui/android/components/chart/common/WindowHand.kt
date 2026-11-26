package com.pantrixui.android.components.chart.common

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.drag
import androidx.compose.runtime.Stable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.positionChanged

/**
 * What the keys, a wheel, two fingers and a mouse's drag do to the parts of a chart in view, where the chart lays
 * them along a box, [box]: the part of its state's `window` across the box's width and, where [upToo], the part of
 * its `valueWindow` up the box's height. A Gantt chart's time is the one, a scatter chart's two values both.
 *
 * It goes by where the box was last laid out, and by the parts in view as they are at this moment. In a chart that
 * is given no zoom it does nothing, and a key or a turn is left to what the chart stands in.
 *
 * @property state Where the parts in view are kept.
 * @property zoom What lets the reader look closer, or null.
 * @property report Where a key's change is reported.
 * @property rtl Whether the box is laid out from the right: the start of the window is then at its right.
 */
@Stable
internal class WindowHand(
    private val box: () -> Rect?,
    private val upToo: Boolean,
    var state: ChartState,
    var zoom: ChartZoom?,
    var report: ChartReport,
    var rtl: Boolean
) {
    /**
     * A key: plus looks closer and minus further off, about [at] in the box where it is told, and else about the
     * middle of what is in view; nought shows all again. True where the key was the chart's: a chart that shows all
     * has nothing to show again.
     */
    fun key(
        key: Key,
        at: Offset? = null
    ): Boolean {
        val zoom = zoom ?: return false
        return when (key) {
            Key.Plus, Key.Equals, Key.NumPadAdd -> told(ZOOMED_IN) { zoomBy(zoom, ZOOM_STEP, at) }
            Key.Minus, Key.NumPadSubtract -> told(ZOOMED_OUT) { zoomBy(zoom, 1f / ZOOM_STEP, at) }
            Key.Zero, Key.NumPad0 -> state.zoomed && told(ZOOMED_ALL, state::resetZoom)
            else -> false
        }
    }

    /** A key as it comes to the chart: [key] for a key going down, about the point [at] where one is told. */
    fun keyOf(
        event: KeyEvent,
        at: Offset?
    ): Boolean = event.type == KeyEventType.KeyDown && key(event.key, at)

    /** Changes the parts in view, and reports that a key did. */
    private inline fun told(
        to: String,
        change: () -> Unit
    ): Boolean {
        change()
        report.zoomed(to)
        return true
    }

    /** Looks [by] times closer, or under one that many times further off, about [at] in the box or its middle. */
    fun zoomBy(
        zoom: ChartZoom,
        by: Float,
        at: Offset? = null
    ) {
        val box = box()
        state.zoomBy(zoom, by, if (at != null && box != null) state.window.acrossAt(at.x, box, rtl) else null)
        if (upToo) {
            val up = if (at != null && box != null) state.valueWindow.upAt(at.y, box) else null
            state.zoomValuesBy(zoom, by, up)
        }
    }

    /**
     * A wheel turned over the box at [at], on the screen, by [delta]. Held with the key that [zooming] is true for,
     * a turn away from the reader looks closer about the point under the pointer, and one towards them further off;
     * a turn across the box, while a part is in view, moves along it. True where the turn was the chart's: any
     * other is left to what the chart stands in, a page that scrolls.
     */
    fun wheel(
        delta: Offset,
        at: Offset,
        zooming: Boolean
    ): Boolean {
        val zoom = zoom
        val box = box()
        if (zoom == null || box == null) return false
        // A turn towards the side lines end at goes on along the window.
        val along = if (rtl) -delta.x else delta.x
        val across = state.window.turnedBy(along, delta.y, state.window.acrossAt(at.x, box, rtl), zooming, zoom.least)
        val acrossGoes = across != null && (zooming || across != state.window)
        if (acrossGoes) state.show(checkNotNull(across))
        val up = if (zooming && upToo) {
            val about = state.valueWindow.upAt(at.y, box)
            state.valueWindow.turnedBy(0f, delta.y, about, zooming = true, least = zoom.least)
        } else {
            null
        }
        if (up != null) state.showValues(up)
        return acrossGoes || up != null
    }

    /**
     * Two fingers on the box: moved [apart] times as far apart as they were, they look that many times closer about
     * the point [at] between them, and moved by [pan] they take what is in view with them. True where the chart can
     * be looked at closer.
     */
    fun pinch(
        apart: Float,
        pan: Offset,
        at: Offset
    ): Boolean {
        val zoom = zoom ?: return false
        zoomBy(zoom, apart, at)
        carry(pan)
        return true
    }

    /**
     * A mouse dragged [by] so far over the box takes what is in view with it, while a part is: across, and up and
     * down too where the values are looked at closer. True where it did.
     */
    fun drag(by: Offset): Boolean {
        val goes = zoom != null && state.zoomed
        if (goes) carry(by)
        return goes
    }

    /**
     * Moves the parts in view as little as brings the stretch [across] of the whole, and [up] of the values, into
     * them: the keys go to nothing that is out of sight.
     */
    fun show(
        across: ClosedFloatingPointRange<Float>?,
        up: ClosedFloatingPointRange<Float>? = null
    ) {
        if (zoom == null) return
        if (across != null) state.show(state.window.showing(across.start, across.endInclusive))
        if (up != null && upToo) state.showValues(state.valueWindow.showing(up.start, up.endInclusive))
    }

    /**
     * Moves the parts in view as little as brings what is drawn in [drawn] into them, where it lies out of view: a
     * stretch of the box, as a task's bar, or a point of it, as a point of a scatter chart. The keys go to nothing
     * that is out of sight.
     */
    fun showDrawn(drawn: Rect) {
        val box = box() ?: return
        if (zoom == null || box.width <= 0f || box.height <= 0f) return
        val one = state.window.acrossAt(drawn.left, box, rtl, within = false)
        val other = state.window.acrossAt(drawn.right, box, rtl, within = false)
        val low = state.valueWindow.upAt(drawn.bottom, box, within = false)
        val high = state.valueWindow.upAt(drawn.top, box, within = false)
        show(minOf(one, other)..maxOf(one, other), if (upToo) low..high else null)
    }

    /** Moves the parts in view as takes what is drawn [by] so far over the box, with what drags it. */
    private fun carry(by: Offset) {
        val box = box() ?: return
        if (box.width > 0f) {
            // Dragged towards the side lines start at, what is drawn goes that way, and what is later comes into view.
            val onwards = if (rtl) by.x else -by.x
            state.show(state.window.movedBy(onwards / box.width * state.window.share))
        }
        if (upToo && box.height > 0f) {
            // Dragged down, what is drawn goes down, and the higher values come into view.
            state.showValues(state.valueWindow.movedBy(by.y / box.height * state.valueWindow.share))
        }
    }
}

/**
 * How far across the whole the point [x] of [box] is, by this part in view, from the box's right where [rtl]: within
 * the part, or past it where [within] is false and the point lies outside the box.
 */
private fun ChartWindow.acrossAt(
    x: Float,
    box: Rect,
    rtl: Boolean,
    within: Boolean = true
): Float {
    val along = if (box.width <= 0f) HALF else (if (rtl) box.right - x else x - box.left) / box.width
    return start + (if (within) along.coerceIn(0f, 1f) else along) * (endInclusive - start)
}

/** How far up all the values the point [y] of [box] is, by this part in view, within it or, past it, as [acrossAt]. */
private fun ChartWindow.upAt(
    y: Float,
    box: Rect,
    within: Boolean = true
): Float {
    val up = if (box.height <= 0f) HALF else (box.bottom - y) / box.height
    return start + (if (within) up.coerceIn(0f, 1f) else up) * (endInclusive - start)
}

/**
 * Looks [by] times closer at the values up the chart's side, or under one that many times further off, as [zoom]
 * lets it: about the share [at] of them, or about the middle of the part in view where none is told.
 */
internal fun ChartState.zoomValuesBy(
    zoom: ChartZoom,
    by: Float,
    at: Float? = null
) {
    showValues(valueWindow.zoomedBy(by, at ?: ((valueWindow.start + valueWindow.endInclusive) / 2f), zoom.least))
}

/**
 * A mouse's wheel over the chart: turned while Ctrl is held it looks closer, and turned across it moves along what
 * is in view. A turn that is not the chart's is left to the page.
 */
internal suspend fun PointerInputScope.followWheel(hand: () -> WindowHand) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull() ?: continue
            if (event.type == PointerEventType.Scroll && change.type == PointerType.Mouse) {
                val zooming = event.keyboardModifiers.isCtrlPressed
                if (hand().wheel(change.scrollDelta, change.position, zooming)) change.consume()
            }
        }
    }
}

/**
 * A mouse dragged over the chart takes what is in view with it, while a part is; a finger is left to the page, and
 * two of them look closer and move along together.
 */
internal suspend fun PointerInputScope.followMouseDrag(hand: () -> WindowHand) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        if (down.type != PointerType.Mouse || !hand().state.zoomed) return@awaitEachGesture
        val moved = awaitTouchSlopOrCancellation(down.id) { change, over ->
            if (hand().drag(over)) change.consume()
        }
        if (moved != null) drag(moved.id) { change -> if (hand().drag(change.positionChange())) change.consume() }
    }
}

/**
 * Two fingers on the chart look closer and further off, and take what is in view along with them, in a chart that
 * can be looked at closer: in any other they are left to what the chart stands in. [letGo] is told when they take
 * over from one that was pointing.
 */
internal suspend fun PointerInputScope.followTwoFingers(
    hand: () -> WindowHand,
    letGo: () -> Unit
) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false)
        do {
            val event = awaitPointerEvent()
            val fingers = event.changes.count { it.pressed }
            if (fingers > 1 && hand().pinch(event.calculateZoom(), event.calculatePan(), event.calculateCentroid())) {
                letGo()
                event.changes.forEach { if (it.positionChanged()) it.consume() }
            }
        } while (event.changes.any { it.pressed })
    }
}

private const val HALF = 0.5f
