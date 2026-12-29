package com.pantrixui.android.components.data.graph

import androidx.compose.foundation.focusable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.semantics.ScrollAxisRange
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.scrollBy
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.verticalScrollAxisRange
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * How the graph is laid out for [shape]: the style's gaps, and from the start to the end, the room the labels of the
 * links that come to each layer need before it.
 */
@Composable
internal fun rememberGraphRoom(
    shape: GraphShape,
    look: GraphLook,
    density: Density
): GraphRoom {
    val measurer = rememberTextMeasurer()
    val style = look.style
    val labels = remember(shape, look.direction, look.labelType, density, style.layerGap) {
        if (look.direction != GraphDirection.StartToEnd) {
            emptyList()
        } else {
            val around = with(density) { (LABEL_ALONG * LABEL_SIDES + LABEL_PADDING * 2).toPx() }
            val most = with(density) { (style.layerGap * LABEL_GAP_MOST).toPx() }
            labelGapsOf(shape, measurer, look.labelType, around, most)
        }
    }
    return with(density) { GraphRoom(look.direction, style.layerGap.toPx(), style.siblingGap.toPx(), look.rtl, labels) }
}

/**
 * How much room before each layer the labels of the links that come to it need, written in [type] as [measurer]
 * measures them, with [around] for the room about a label, and [most] at the most: a longer label is cut short.
 */
private fun labelGapsOf(
    shape: GraphShape,
    measurer: TextMeasurer,
    type: TextStyle,
    around: Float,
    most: Float
): List<Float> {
    val need = FloatArray(shape.layers)
    val widths = HashMap<String, Int>()
    shape.shownLinks.forEach { link ->
        val text = shape.links[link].label ?: return@forEach
        val width = widths.getOrPut(text) { measurer.measure(text, type, maxLines = 1).size.width }
        // A link that closes a circle comes to its card from the other side: its label stands in the gap after it.
        val layer = shape.layer[shape.to[link]] + if (shape.back[link]) 1 else 0
        if (layer < need.size) need[layer] = minOf(maxOf(need[layer], width + around), most)
    }
    return need.toList()
}

/**
 * What a screen reader is told of a card of a shape besides its label: its place among its siblings and its level.
 * Whether it is open is told by the action it is offered, which TalkBack reads as the state, and not in words.
 */
@Composable
internal fun rememberCardWords(acts: GraphActs): (GraphShape, Int) -> String {
    val strings = PantrixTheme.strings
    return remember(strings, acts) {
        { shape, at -> strings.cardWords(shape, at) }
    }
}

/** The words of the card at [at] of [shape]: its place among its siblings and its level. */
private fun PantrixStrings.cardWords(
    shape: GraphShape,
    at: Int
): String = listOf(
    itemPosition(shape.position[at] + 1, shape.siblings[at]),
    level(shape.layer[at] + 1)
).joinToString(listSeparator)

/**
 * The graph to a screen reader: one thing to walk through, in the order a reader goes through it; the cards past
 * those in view are brought to it a step at a time, as a list's are.
 */
internal fun Modifier.graphReading(hold: GraphHold): Modifier = semantics {
    isTraversalGroup = true
    verticalScrollAxisRange = ScrollAxisRange(
        value = { hold.motion.to?.readerSpan(hold.state)?.first?.toFloat() ?: 0f },
        maxValue = { hold.motion.to?.readerSpan(hold.state)?.let { it.second - it.first }?.toFloat() ?: 0f }
    )
    scrollBy { x, y -> hold.readOn(forward = x + y > 0f) }
}

/** Brings the card after the last in view, or before the first, into view: true where there is one. */
private fun GraphHold.readOn(forward: Boolean): Boolean {
    val shown = motion.to
    val span = shown?.readerSpan(state)
    val next = span?.let { if (forward) it.second + 1 else it.first - 1 }
    val node = next?.let { shown.shape.reading.getOrNull(it) }
    node?.let(::show)
    return node != null
}

/**
 * The first and the last card, in the order a reader goes through the graph, of those wholly in [state]'s view; null
 * where none is.
 */
private fun GraphPlan.readerSpan(state: GraphState): Pair<Int, Int>? {
    val view = state.groundIn(state.view)
    val inView = shape.reading.indices.filter { at ->
        val box = boxOf(shape.reading[at])
        box.left >= view.left && box.top >= view.top && box.right <= view.right && box.bottom <= view.bottom
    }
    return if (inView.isEmpty()) null else inView.first() to inView.last()
}

/** Draws the ground's dots where [ground] has them, and the links, under the cards. */
internal fun Modifier.graphDrawing(
    hold: GraphHold,
    look: GraphLook,
    pens: GraphPens,
    ground: GraphGround
): Modifier = drawBehind {
    val state = hold.state
    val pan = state.pan.takeIf { it.isSpecified } ?: return@drawBehind
    if (ground == GraphGround.Dots) drawDots(look, pan, state.zoom, pens.dotSpacing, pens.dotSize)
    drawLinks(hold.motion, look, state.groundIn(size), pan, state.zoom, pens)
}

/**
 * The graph as a stop of Tab: it takes the focus, puts the keys on the card they were on last, or else on the chosen
 * one or the first, and answers the keys.
 */
@Composable
internal fun Modifier.graphKeys(
    hold: GraphHold,
    look: GraphLook,
    acts: GraphActs,
    chosen: () -> String?
): Modifier = onFocusChanged { focused ->
    hold.focused = focused.isFocused
    val shown = hold.motion.to
    if (focused.isFocused && shown != null) {
        val start = hold.activeIn(shown)
            ?: chosen()?.let(shown.shape.keys::get)?.takeIf(shown.shape::isShown)
            ?: shown.shape.reading.firstOrNull()
        start?.let {
            hold.active = shown.shape.nodes[it].key
            hold.show(it)
        }
    }
}.onKeyEvent { event ->
    val shown = hold.motion.to
    val at = shown?.let(hold::activeIn)
    at != null && shown.keyed(event, at, look, acts, hold.state) { target ->
        hold.active = shown.shape.nodes[target].key
        hold.show(target)
    }
}.focusRequester(hold.requester).focusable(interactionSource = hold.focus)
