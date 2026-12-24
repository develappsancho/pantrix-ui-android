package com.pantrixui.android.components.data.graph

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.SubcomposeMeasureScope
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * What a graph keeps from one composition to the next to lay its cards out, move them and walk them: the move of its
 * cards, what each slot was composed of, the sizes its nodes without one measured as, the focus, and the card the keys
 * are on.
 *
 * @property state Where the graph is moved to and how close it is looked at.
 * @property scope Where its glides into view run.
 */
@Stable
internal class GraphHold(
    val state: GraphState,
    private val scope: CoroutineScope
) {
    val motion = GraphMotion()
    val contents = SlotContents()
    val focus = MutableInteractionSource()

    /** What puts the focus on the graph when a card is pressed. */
    val requester = FocusRequester()

    /** What each node without a size of its own measured as. */
    val measured = mutableStateMapOf<GraphNode, IntSize>()

    /** How many nodes have been measured, which lays the graph out again as it changes. */
    var measuredCount by mutableIntStateOf(0)

    /** The key of the card the keys are on, or null before they have been on any. */
    var active: String? by mutableStateOf(null)

    /** Whether the graph has the focus: what the ring of the card the keys are on follows. */
    var focused: Boolean by mutableStateOf(false)

    /** [node]'s size in pixels: its own, or what it measured as, or null where it has not been measured yet. */
    fun sizeOf(
        node: GraphNode,
        density: Density
    ): Pair<Float, Float>? = if (node.size.isSpecified) {
        with(density) { node.size.width.toPx() to node.size.height.toPx() }
    } else {
        measured[node]?.let { it.width.toFloat() to it.height.toFloat() }
    }

    /** The card the keys are on in [plan], where it is shown there. */
    fun activeIn(plan: GraphPlan): Int? = active?.let(plan.shape.keys::get)?.takeIf(plan.shape::isShown)

    /** Brings the card at [at] of the shown layout into view, gliding there. */
    fun show(at: Int) {
        val shown = motion.to ?: return
        scope.launch { state.glideTo(state.panShowing(shown.boxOf(at))) }
    }

    /**
     * What a press on a card does: chooses it through [acts], and puts the keys on it and the focus on the graph, so
     * that the arrows go on from it. Null where none is chosen.
     */
    fun chooser(acts: GraphActs): ((String) -> Unit)? = if (acts.canChoose) {
        { key ->
            active = key
            acts.choose(key)
            requester.requestFocus()
        }
    } else {
        null
    }
}

/**
 * A graph's style in pixels, for the density it is drawn at.
 *
 * @property padding The room around the cards.
 * @property zoomRoom How far the zoom buttons stand from the view's corner.
 * @property dotSpacing How far apart the ground's dots stand.
 * @property dotSize How wide a dot is.
 * @property linkWidth How wide a link is.
 * @property corner How round a link's turns at right angles are.
 * @property arrow How long a link's head is.
 * @property labelAlong How far a label stands from its card along the way the graph goes.
 * @property labelAcross How far it stands over the link.
 */
internal data class GraphPens(
    val padding: Float,
    val zoomRoom: Float,
    val dotSpacing: Float,
    val dotSize: Float,
    val linkWidth: Float,
    val corner: Float,
    val arrow: Float,
    val labelAlong: Float,
    val labelAcross: Float
) {
    companion object {
        /** [style]'s pens at [density]. */
        fun of(
            style: GraphStyle,
            density: Density
        ): GraphPens = with(density) {
            GraphPens(
                padding = style.contentPadding.toPx(),
                zoomRoom = style.zoomPadding.toPx(),
                dotSpacing = style.dotSpacing.toPx(),
                dotSize = style.dotSize.toPx(),
                linkWidth = style.linkWidth.toPx(),
                corner = LINK_CORNER.toPx(),
                arrow = style.arrowSize.toPx(),
                labelAlong = LABEL_ALONG.toPx(),
                labelAcross = LABEL_ACROSS.toPx()
            )
        }
    }
}

/**
 * What a graph's call holds, as the measuring of its cards needs it.
 *
 * @property words How a screen reader is told of a card, made by [rememberCardWords].
 * @property choose What a press on a card does, or null where none is chosen.
 * @property node What a card shows for its node.
 */
internal class GraphCall(
    val look: GraphLook,
    val acts: GraphActs,
    val room: GraphRoom,
    val selectedKey: String?,
    val zoomButtons: Boolean,
    val words: (GraphShape, Int) -> String,
    val choose: ((String) -> Unit)?,
    val node: @Composable GraphNodeScope.(GraphNode) -> Unit
)

/**
 * Measures the graph: the nodes without a size of their own once, then, in a view as large as [constraints] allow, the
 * cards and the labels in view and a little past it, and the zoom buttons; and places them as the state moves and
 * zooms the ground.
 */
internal fun SubcomposeMeasureScope.measureGraph(
    constraints: Constraints,
    shape: GraphShape,
    hold: GraphHold,
    call: GraphCall,
    pens: GraphPens
): MeasureResult {
    val state = hold.state
    state.padding = pens.padding
    state.rtl = call.look.rtl
    val unsized = measureUnsized(shape, hold, call)
    val shown = hold.motion.to
    val width = if (constraints.hasBoundedWidth) constraints.maxWidth else unbounded(shown?.width, state, pens)
    val zoomRow = if (call.zoomButtons) measureZoom(hold, call.look) else null
    val foot = if (zoomRow == null) 0f else zoomRow.height + pens.zoomRoom
    val height = if (constraints.hasBoundedHeight) {
        constraints.maxHeight
    } else {
        unbounded(shown?.height, state, pens) + foot.roundToInt()
    }
    if (shown == null) return layout(width, height) {}
    state.laidOut(shown, Size(width.toFloat(), height.toFloat()), foot)
    val pan = state.pan
    val zoom = state.zoom
    val view = state.groundIn(Size(width.toFloat(), height.toFloat()))
    val area = view.inflate(maxOf(view.width, view.height) * MARGIN)
    val cards = measureCards(shown, area, hold, call, unsized)
    val labels = measureLabels(shown, area, hold, call, pens)
    hold.contents.keepOnly(cards.size + labels.size + unsized.size + 1)
    return layout(width, height) {
        labels.forEach { (placeable, corner, alpha) -> placeScaled(placeable, corner, pan, zoom, alpha) }
        cards.forEach { (placeable, box, alpha) -> placeScaled(placeable, box.topLeft, pan, zoom, alpha) }
        zoomRow?.place(
            x = if (call.look.rtl) pens.zoomRoom.roundToInt() else width - zoomRow.width - pens.zoomRoom.roundToInt(),
            y = height - zoomRow.height - pens.zoomRoom.roundToInt()
        )
    }
}

/** How long a view without a bound is along a way the ground is [size] long: as long as the ground and its room. */
private fun unbounded(
    size: Float?,
    state: GraphState,
    pens: GraphPens
): Int = ((size ?: 0f) * state.zoom + pens.padding * 2).roundToInt()

/**
 * Measures the card of each shown node of [shape] without a size of its own, as it stands, chosen, open or closed, as
 * large as it asks to be: a card whose content grows with its state, a button that says "Open" where it said "Close",
 * is laid out again at its new size. Each is composed once, in the slot it is drawn in, and is drawn as it is measured
 * here, by its key. What it was composed of is kept while it stands the same, so a pass composes nothing.
 */
private fun SubcomposeMeasureScope.measureUnsized(
    shape: GraphShape,
    hold: GraphHold,
    call: GraphCall
): Map<String, Placeable> {
    val placeables = HashMap<String, Placeable>()
    shape.reading.forEach { at ->
        val unsized = shape.nodes[at]
        if (!unsized.size.isSpecified) {
            val placeable = subcompose(unsized.key, cardContent(shape, at, hold, call)).first().measure(Constraints())
            placeables[unsized.key] = placeable
            val size = IntSize(placeable.width, placeable.height)
            if (hold.measured[unsized] != size) {
                hold.measured[unsized] = size
                hold.measuredCount++
            }
        }
    }
    return placeables
}

/**
 * What the slot of the card of the node at [at] of [shape] is composed of: the same card, said and drawn the same,
 * keeps what it was composed of, so moving the graph composes none.
 */
private fun cardContent(
    shape: GraphShape,
    at: Int,
    hold: GraphHold,
    call: GraphCall
): @Composable () -> Unit {
    val card = shape.nodes[at]
    val said = CardWords(cardTag(call.look, card), call.words(shape, at), shape.readingIndex[at])
    val scope = scopeOf(shape, at, hold, call)
    return hold.contents.of(card.key, listOf(card, said, scope, call.node)) {
        { GraphCard(card, said, scope, hold.focus, call.choose, call.node) }
    }
}

/** What the card of the node at [at] of [shape] knows of itself: whether it is chosen, focused and open. */
private fun scopeOf(
    shape: GraphShape,
    at: Int,
    hold: GraphHold,
    call: GraphCall
): CardScope {
    val key = shape.nodes[at].key
    return CardScope(
        selected = key == call.selectedKey,
        focused = hold.focused && key == hold.active,
        expanded = shape.isOpen(at),
        hasChildren = shape.hasChildren[at],
        key = key,
        look = call.look,
        acts = call.acts
    )
}

/**
 * The cards in [area] of the ground, and the one the keys are on: each laid out, with its box and how much shows. A
 * card without a size of its own is drawn as [unsized] measured it.
 */
private fun SubcomposeMeasureScope.measureCards(
    shown: GraphPlan,
    area: Rect,
    hold: GraphHold,
    call: GraphCall,
    unsized: Map<String, Placeable>
): List<Triple<Placeable, Rect, Float>> {
    val inView = shown.nodesIn(area).toMutableSet()
    hold.activeIn(shown)?.let(inView::add)
    return inView.map { at ->
        val card = shown.shape.nodes[at]
        val box = hold.motion.boxOf(at)
        val placeable = unsized[card.key] ?: subcompose(card.key, cardContent(shown.shape, at, hold, call))
            .first().measure(Constraints.fixed(box.width.roundToInt(), box.height.roundToInt()))
        Triple(placeable, box, hold.motion.alphaOf(at))
    }
}

/** The labels of the links in [area] of the ground: each laid out, with its corner and how much shows. */
private fun SubcomposeMeasureScope.measureLabels(
    shown: GraphPlan,
    area: Rect,
    hold: GraphHold,
    call: GraphCall,
    pens: GraphPens
): List<Triple<Placeable, Offset, Float>> = shown.linksIn(area).mapNotNull { link ->
    val text = shown.shape.links[link].label
    val moving = hold.motion.wayOf(link)
    if (text == null || moving == null) return@mapNotNull null
    val (way, alpha) = moving
    val back = shown.shape.back[link]
    // Before its card, a label has the layer's gap less its room from the card and half that from the other.
    val gap = call.room.gapBefore(shown.shape.layer[shown.shape.to[link]] + if (back) 1 else 0)
    val most = if (call.look.direction == GraphDirection.StartToEnd) {
        gap - pens.labelAlong * LABEL_SIDES
    } else {
        shown.boxOf(shown.shape.to[link]).width
    }
    val slot = LabelSlot(link)
    val content = hold.contents.of(slot, listOf(text, call.look)) { { LinkLabel(text, call.look) } }
    val placeable = subcompose(slot, content).first()
        .measure(Constraints(maxWidth = most.roundToInt().coerceAtLeast(0)))
    val point = Offset(way[way.size - 2], way[way.size - 1])
    Triple(placeable, labelCorner(point, placeable, call.look, back, pens), alpha)
}

/** The graph's own zoom buttons, laid out. */
private fun SubcomposeMeasureScope.measureZoom(
    hold: GraphHold,
    look: GraphLook
): Placeable = subcompose(ZoomSlot, hold.contents.of(ZoomSlot, look) { { CornerZoom(hold.state, look) } })
    .first().measure(Constraints())

/** The part of the ground a view of [size] shows, as the state moves and zooms it. */
internal fun GraphState.groundIn(size: Size): Rect {
    val pan = pan.takeIf { it.isSpecified } ?: Offset.Zero
    return Rect(-pan.x / zoom, -pan.y / zoom, (size.width - pan.x) / zoom, (size.height - pan.y) / zoom)
}

/** Places this, laid out at the graph's own size, at [corner] of the ground, as the view moves and zooms it. */
private fun Placeable.PlacementScope.placeScaled(
    placeable: Placeable,
    corner: Offset,
    pan: Offset,
    zoom: Float,
    alpha: Float
) {
    placeable.placeWithLayer((corner.x * zoom + pan.x).roundToInt(), (corner.y * zoom + pan.y).roundToInt()) {
        scaleX = zoom
        scaleY = zoom
        transformOrigin = TransformOrigin(0f, 0f)
        this.alpha = alpha
    }
}

/**
 * What each slot of the layout was last composed of, with what it was made from: a slot made from the same as before
 * is given the same content, which Compose does not compose again. Only the slots of the last pass are kept.
 */
internal class SlotContents {
    private val kept = LinkedHashMap<Any, Pair<Any, @Composable () -> Unit>>()
    private val used = HashSet<Any>()

    /** The content of [slot] for [inputs]: what it was where they are the same as before, and else [make]'s. */
    fun of(
        slot: Any,
        inputs: Any,
        make: () -> @Composable () -> Unit
    ): @Composable () -> Unit {
        used += slot
        val was = kept[slot]
        if (was != null && was.first == inputs) return was.second
        return make().also { kept[slot] = inputs to it }
    }

    /** Forgets the slots this pass did not ask for, once more are kept than [about] the pass's own. */
    fun keepOnly(about: Int) {
        if (kept.size > about * 2) kept.keys.retainAll(used)
        used.clear()
    }
}

/** A slot of the layout besides a card's, which is its node's key: a link's label, and the graph's own zoom buttons. */
private data class LabelSlot(val link: Int)

private data object ZoomSlot

/** How far past the view, in shares of its size, cards are composed, so that a drag does not show them coming. */
internal const val MARGIN = 0.25f

/** How round the turns of a link at right angles are, at the graph's own size. */
internal val LINK_CORNER = 8.dp

/** How far a link's label stands from the card it comes to, along the way the graph goes, and over the link. */
internal val LABEL_ALONG = 8.dp
internal val LABEL_ACROSS = 6.dp

/** How many times [LABEL_ALONG] a label keeps from the cards on its sides: all from one, half from the other. */
internal const val LABEL_SIDES = 1.5f

/** How many layer gaps a label may make its gap at the most. */
internal const val LABEL_GAP_MOST = 3

/** The patch of ground a label is written on: its room on each side, and its corners. */
internal val LABEL_PADDING = 3.dp
internal val LABEL_CORNER = 3.dp
