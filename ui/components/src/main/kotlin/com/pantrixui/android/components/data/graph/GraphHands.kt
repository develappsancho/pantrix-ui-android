package com.pantrixui.android.components.data.graph

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.gestures.rememberScrollable2DState
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.gestures.scrollable2D
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.isMetaPressed
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.positionChanged
import kotlin.math.pow

/**
 * What moves a graph and looks closer at it by hand: a wheel, a trackpad and a finger move it, as far as it can go
 * that way and the page it stands in the rest of the way; Ctrl or Meta with a wheel, a trackpad's pinch and two
 * fingers look closer about where they are; and a mouse dragged over it takes it along. With [panning] by two fingers
 * one finger is the page's.
 */
@Composable
internal fun Modifier.graphGestures(
    state: GraphState,
    panning: GraphPanning
): Modifier {
    // What scrolls takes a finger as it takes a wheel, and is told apart by what was put down last. A finger is what it
    // waits for, and a mouse that comes is let in as it comes.
    var byFinger by remember { mutableStateOf(true) }
    val scrolls = panning == GraphPanning.OneFinger || !byFinger
    val down = rememberScrollableState { delta -> state.panBy(Offset(0f, delta)).y }
    val across = rememberScrollableState { delta -> state.panBy(Offset(delta, 0f)).x }
    val both = rememberScrollable2DState { delta -> state.panBy(delta) }
    return this
        // A wheel and a trackpad, one way at a time, as the larger part of each turn goes.
        .scrollable(down, Orientation.Vertical, enabled = scrolls)
        .scrollable(across, Orientation.Horizontal, enabled = scrolls)
        // A finger, both ways at once, with a fling.
        .scrollable2D(both, enabled = scrolls)
        .pointerInput(panning) {
            if (panning == GraphPanning.TwoFingers) followWhatPoints { finger -> byFinger = finger }
        }
        .pointerInput(state) { followZoomWheel(state) }
        .pointerInput(state) { followMouseDrag(state) }
        .pointerInput(state) { followTwoFingers(state) }
}

/** Tells [onFinger], before anything else sees an event, whether what points is a finger. */
private suspend fun PointerInputScope.followWhatPoints(onFinger: (Boolean) -> Unit) {
    awaitPointerEventScope {
        while (true) {
            val type = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull()?.type
            if (type != null) onFinger(type == PointerType.Touch)
        }
    }
}

/**
 * A wheel turned while Ctrl or Meta is held looks a step closer for each notch away from the reader, and further off
 * towards them, about the pointer; a trackpad's pinch, as far as it opens or closes. Both are taken before the wheel's
 * own scrolling sees them.
 */
private suspend fun PointerInputScope.followZoomWheel(state: GraphState) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            val change = event.changes.firstOrNull() ?: continue
            val keys = event.keyboardModifiers
            when {
                event.type == PointerEventType.Scroll && (keys.isCtrlPressed || keys.isMetaPressed) -> {
                    val notches = change.scrollDelta.y.coerceIn(-MOST_NOTCHES, MOST_NOTCHES)
                    if (notches != 0f) state.zoomBy(GraphState.STEP.pow(-notches), change.position)
                    event.changes.forEach { it.consume() }
                }

                event.type == PointerEventType.ScaleChange -> {
                    state.zoomBy(change.scaleFactor, change.position)
                    event.changes.forEach { it.consume() }
                }
            }
        }
    }
}

/** A mouse dragged over the graph with its main button takes the graph with it, a card under it or not. */
private suspend fun PointerInputScope.followMouseDrag(state: GraphState) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        if (down.type != PointerType.Mouse || !currentEvent.buttons.isPrimaryPressed) return@awaitEachGesture
        val moved = awaitTouchSlopOrCancellation(down.id) { change, over ->
            state.panBy(over)
            change.consume()
        }
        if (moved != null) {
            drag(moved.id) { change ->
                state.panBy(change.positionChange())
                change.consume()
            }
        }
    }
}

/** Two fingers look closer as they move apart, about the point between them, and take the graph along as they move. */
private suspend fun PointerInputScope.followTwoFingers(state: GraphState) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false)
        do {
            val event = awaitPointerEvent()
            if (event.changes.count { it.pressed } > 1) {
                state.zoomBy(event.calculateZoom(), event.calculateCentroid())
                state.panBy(event.calculatePan())
                event.changes.forEach { if (it.positionChanged()) it.consume() }
            }
        } while (event.changes.any { it.pressed })
    }
}

/** Where an arrow takes the keys from a card: on to its first child, back to its parent, or to a card beside it. */
internal enum class GraphStep {
    Onward,
    Back,
    Before,
    After
}

/**
 * Which step [key] takes in a graph that goes [direction], laid out from the right where [rtl]: the arrow that points
 * the way the graph goes goes on, the one that points back goes back, and the two across it go to the cards beside.
 */
internal fun stepFor(
    key: Key,
    direction: GraphDirection,
    rtl: Boolean
): GraphStep? {
    val forward = if (rtl) Key.DirectionLeft else Key.DirectionRight
    val backward = if (rtl) Key.DirectionRight else Key.DirectionLeft
    val steps = if (direction == GraphDirection.StartToEnd) {
        mapOf(
            forward to GraphStep.Onward,
            backward to GraphStep.Back,
            Key.DirectionUp to GraphStep.Before,
            Key.DirectionDown to GraphStep.After
        )
    } else {
        mapOf(
            Key.DirectionDown to GraphStep.Onward,
            Key.DirectionUp to GraphStep.Back,
            backward to GraphStep.Before,
            forward to GraphStep.After
        )
    }
    return steps[key]
}

/**
 * The shown card a [step] goes to from [node]: its first child, its parent, or the card before or after it across
 * its layer. Null where there is none.
 */
internal fun GraphPlan.stepFrom(
    node: Int,
    step: GraphStep
): Int? = when (step) {
    GraphStep.Onward -> {
        shape.childLinksOf(node).firstOrNull()?.let { shape.to[it] }
    }

    GraphStep.Back -> {
        shape.parent[node].takeIf { it >= 0 }
    }

    GraphStep.Before, GraphStep.After -> {
        val layer = layerOrder[shape.layer[node]]
        val at = layer.indexOf(node) + if (step == GraphStep.After) 1 else -1
        layer.getOrNull(at)
    }
}

/**
 * What a key going down on the graph does, with the keys on the card [active]: an arrow goes from card to card, and
 * on a card that can be opened or closed, the one that goes on opens it first and the one that goes back closes it
 * first; Home and End go to the first and the last card a reader reaches; Enter and Space choose the card; plus and
 * minus look closer and further off, and nought fits the graph to its view. True where the key was the graph's.
 *
 * @param goTo moves the keys to a card, by its place, and brings it into view.
 */
internal fun GraphPlan.keyed(
    event: KeyEvent,
    active: Int,
    look: GraphLook,
    acts: GraphActs,
    state: GraphState,
    goTo: (Int) -> Unit
): Boolean {
    val held = event.isCtrlPressed || event.isMetaPressed || event.isAltPressed
    if (event.type != KeyEventType.KeyDown || held) return false
    return walked(event.key, active, look, acts, goTo) || zoomedBy(event.key, acts, state) ||
        chose(event.key, active, acts)
}

/** An arrow, Home or End on the card [active]: true where it went somewhere, or opened or closed the card. */
private fun GraphPlan.walked(
    key: Key,
    active: Int,
    look: GraphLook,
    acts: GraphActs,
    goTo: (Int) -> Unit
): Boolean {
    val step = stepFor(key, look.direction, look.rtl)
    val turnable = acts.folds && shape.hasChildren[active]
    val opening = step == GraphStep.Onward && !shape.isOpen(active)
    val closing = step == GraphStep.Back && shape.isOpen(active)
    val turns = turnable && (opening || closing)
    if (turns) acts.toggle(shape.nodes[active].key)
    val target = when {
        turns -> null
        step != null -> stepFrom(active, step)
        key == Key.MoveHome -> shape.reading.first()
        key == Key.MoveEnd -> shape.reading.last()
        else -> null
    }
    target?.let(goTo)
    return turns || target != null
}

/** Plus, minus or nought: looks closer, further off or at all of the graph, and reports it. */
private fun zoomedBy(
    key: Key,
    acts: GraphActs,
    state: GraphState
): Boolean {
    val to = when (key) {
        Key.Plus, Key.Equals, Key.NumPadAdd -> GraphActs.ZOOMED_IN.also { state.zoomIn() }
        Key.Minus, Key.NumPadSubtract -> GraphActs.ZOOMED_OUT.also { state.zoomOut() }
        Key.Zero, Key.NumPad0 -> GraphActs.ZOOMED_FIT.also { state.fit() }
        else -> null
    }
    to?.let(acts::zoomed)
    return to != null
}

/** Enter or Space: chooses the card [active], where cards are chosen. */
private fun GraphPlan.chose(
    key: Key,
    active: Int,
    acts: GraphActs
): Boolean {
    val enter = key == Key.Enter || key == Key.NumPadEnter || key == Key.Spacebar
    if (enter) acts.choose(shape.nodes[active].key)
    return enter && acts.canChoose
}

/** The most notches one event of a wheel counts for: a flick of a trackpad is not a leap. */
private const val MOST_NOTCHES = 3f
