package com.pantrixui.android.components.data.graph

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.diagnostics.checkGraphCycles
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.typography.TypeRole
import com.pantrixui.android.foundation.token.typography.get
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Nodes and the links between them, laid out by the graph itself, on a ground that is moved and looked at closer by
 * hand: a document's structure, an organisation, what depends on what.
 *
 * **What it draws.** Each node is a card, and what is in the card is [node]'s, drawn for it inside a frame the graph
 * gives it: its fill, its edge, its shadow, the thicker edge of the chosen card and the ring of the one the keys are
 * on. A node that has a [GraphNode.size] is laid out without being composed, and composed only while it is in view,
 * which a graph of thousands of cards needs; one without is measured as large as its content asks, and again as it
 * grows or shrinks. Each link is
 * drawn from the card it comes from to the one it goes to, with its label beside the latter, over the link.
 *
 * **How it is laid out.** Each node stands in a layer after the nodes that link to it, the way [direction] goes:
 * from the start to the end, mirrored in Arabic, or from the top down. Where no node has two links coming to it, the
 * graph is a tree: each parent across from the middle of its children, and each subtree as close to the one before it
 * as their outlines allow. Where one has, the nodes are laid out in layers, in the order across each that crosses the
 * fewest links, a link that passes layers going through them beside their cards. A link that closes a circle is drawn
 * backwards, in dashes, and lays nothing out; the theme's diagnostics report it as `PantrixCheck.GraphCycle`.
 *
 * **Choosing and closing.** Which card is chosen is the caller's, as a list's selection is: give [selectedKey] and
 * act on [onSelect]. So are the cards that are open: give [expanded] and act on [onExpandedChange]; a closed card
 * hides what its links lead to, unless another open card shows it. Without them every card is open and none closes.
 * A card's [GraphFoldButton] closes and opens it. While the cards that are open change, they glide to their new
 * places with the theme's motion, and the card the change came from, or else the chosen one, stays where it is on the
 * screen.
 *
 * **Moving and looking closer.** A drag takes the ground along, a mouse's and a finger's; a wheel and a trackpad move
 * it, and the page it stands in once it can go no further that way; Ctrl or Meta with a wheel, a trackpad's pinch and
 * two fingers look closer about where they are. The ground goes no further than its edge, with the style's room
 * around the cards, and along a way where it fits the view it does not move. Its [state] holds how close it is looked
 * at and where it is moved to, and looks closer, further off, at all of it or at one card for a screen's own buttons;
 * the graph's own stand in a corner of it unless [zoomButtons] is false, and its cards are fitted over them. In a page
 * that scrolls, a finger that lands on the graph moves the graph and not the page: with [GraphPanning.TwoFingers] one
 * finger is the page's, and two move the graph.
 *
 * **With the keyboard** the graph is one stop for Tab. The keys are on the card they were on last, or else the chosen
 * one or the first. The arrow that points the way the graph goes goes on to a card's first child, opening a closed
 * card first; the one that points back goes to its parent, closing an open card first; the two across go to the cards
 * beside it in its layer. Home and End go to the first and the last card a reader reaches; Enter and Space choose the
 * card; plus and minus look closer and further off, and nought fits the graph to its view. A card the keys go to is
 * brought into view.
 *
 * **To a screen reader** each card is its node's label, whether it is chosen, its place among its siblings and its
 * level, in the order a reader goes through the graph: depth first from its first root. It is offered to be chosen,
 * and to be opened or closed, which TalkBack reads as whether it is open. A reader that comes to the last card in view
 * is brought the next ones, as a list scrolls on.
 *
 * ```
 * var chosen by remember { mutableStateOf("$") }
 * var open by remember { mutableStateOf(setOf("$", "customer")) }
 * PantrixGraph(
 *     nodes = cards,
 *     links = links,
 *     modifier = Modifier.fillMaxSize(),
 *     selectedKey = chosen,
 *     onSelect = { chosen = it },
 *     expanded = open,
 *     onExpandedChange = { open = it },
 *     tagKey = "document"
 * ) { node ->
 *     Row(Modifier.fillMaxHeight().padding(start = 10.dp), verticalAlignment = Alignment.CenterVertically) {
 *         PantrixText(text = node.label, modifier = Modifier.weight(1f))
 *         GraphFoldButton()
 *     }
 * }
 * ```
 *
 * @param nodes the graph's nodes. No two have one key.
 * @param links the links between them, by the nodes' keys. A link to a key no node has is refused.
 * @param modifier the graph's modifier. The graph fills the room it is given, which it needs: in a room without a
 *   bound it is as large as its cards at the zoom it starts at.
 * @param state where the graph is moved to and how close it is looked at.
 * @param direction which way the graph goes from a node to its children.
 * @param selectedKey the key of the chosen card, or null for none.
 * @param onSelect called with the key of the card a press or a key chose. Null: no card is chosen by the graph.
 * @param expanded the keys of the open cards, or null for a graph that does not close: every card open.
 * @param onExpandedChange called with the keys that are to be open after a card was opened or closed. The graph
 *   changes nothing by itself.
 * @param ground what the ground shows behind the cards.
 * @param zoomButtons whether the graph's own zoom buttons stand in its lower corner at the end, a
 *   [PantrixGraphZoom].
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets
 *   change.
 * @param colors this graph's own colours, where they are not the theme's: the ones set here, with the theme's for the
 *   rest.
 * @param panning what moves the graph by touch: one finger, or, in a page that scrolls, two, so that one finger on the
 *   graph scrolls the page.
 * @param tagKey the graph's automation key: the graph is `Graph_<tagKey>` and a card in it `Graph_<tagKey>.Node_<key>`,
 *   by its node's own tag key where it has one. What a press or a key does is reported as a `Graph` event: `select`,
 *   `expand` and `collapse` with the node's key, and `zoom` with where the keys took it, `in`, `out` or `fit`.
 * @param node what a card shows for its node, inside the frame the graph gives it.
 */
@PantrixComponent(
    name = "Graph",
    category = "data",
    description = "Nodes and the links between them, laid out by the graph as a tree or in layers, on a ground " +
        "that is dragged and zoomed: cards the app draws, chosen, closed and walked with the keys.",
    keywords = [
        "graph", "diagram", "node graph", "tree diagram", "org chart", "flowchart", "mind map", "dag",
        "pan and zoom", "canvas", "links", "edges"
    ]
)
@PantrixExample(
    title = "A document's structure, chosen and closed",
    code = """
var chosen by remember { mutableStateOf("${'$'}") }
var open by remember { mutableStateOf(setOf("${'$'}")) }
PantrixGraph(
    nodes = listOf(
        GraphNode(key = "${'$'}", label = "order", size = DpSize(160.dp, 32.dp)),
        GraphNode(key = "customer", label = "customer", size = DpSize(160.dp, 32.dp))
    ),
    links = listOf(GraphLink(from = "${'$'}", to = "customer", label = "customer")),
    modifier = Modifier.fillMaxWidth().height(320.dp),
    selectedKey = chosen,
    onSelect = { chosen = it },
    expanded = open,
    onExpandedChange = { open = it },
    tagKey = "document"
) { node ->
    Row(Modifier.fillMaxHeight().padding(start = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        PantrixText(text = node.label, modifier = Modifier.weight(1f))
        GraphFoldButton()
    }
}
"""
)
@PantrixExample(
    title = "Top down, with the screen's own zoom buttons",
    code = """
val graph = rememberGraphState(initialZoom = 0.7f)
Column {
    PantrixGraphZoom(state = graph, tagKey = "team")
    PantrixGraph(
        nodes = people,
        links = reports,
        modifier = Modifier.fillMaxWidth().weight(1f),
        state = graph,
        direction = GraphDirection.TopToBottom,
        zoomButtons = false,
        tagKey = "team"
    ) { node -> PantrixText(text = node.label, modifier = Modifier.padding(12.dp)) }
}
"""
)
@Composable
@Suppress("LongMethod", "LongParameterList") // A graph's parts, laid out where it measures; a new parameter goes last.
public fun PantrixGraph(
    nodes: List<GraphNode>,
    links: List<GraphLink>,
    modifier: Modifier = Modifier,
    state: GraphState = rememberGraphState(),
    direction: GraphDirection = GraphDirection.StartToEnd,
    selectedKey: String? = null,
    onSelect: ((String) -> Unit)? = null,
    expanded: Set<String>? = null,
    onExpandedChange: ((Set<String>) -> Unit)? = null,
    ground: GraphGround = GraphGround.Dots,
    zoomButtons: Boolean = true,
    style: GraphStyle? = null,
    colors: GraphColors? = null,
    panning: GraphPanning = GraphPanning.OneFinger,
    tagKey: String? = null,
    node: @Composable GraphNodeScope.(GraphNode) -> Unit
) {
    val resolved = PantrixTheme.style(GraphStyle, style)
    val paint = colors.orTheme()
    val tag = rememberPantrixTestTag(COMPONENT, tagKey)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val density = LocalDensity.current
    val labelType = PantrixTheme.typography[resolved.labelRole ?: TypeRole.Caption]
    val look = GraphLook(resolved, paint, tag, tagKey, direction, rtl, labelType)
    val pens = remember(resolved, density) { GraphPens.of(resolved, density) }
    val shape = remember(nodes, links, expanded) { graphShape(nodes, links, expanded) }
    val scope = rememberCoroutineScope()
    val hold = remember(state, scope) { GraphHold(state, scope) }
    val room = rememberGraphRoom(shape, look, density)
    val plan = rememberGraphPlan(shape, room, hold.measuredCount) { at -> hold.sizeOf(shape.nodes[at], density) }
    val acts = rememberGraphActs(COMPONENT, tag, selectedKey, onSelect, expanded, onExpandedChange)
    val chosen by rememberUpdatedState(selectedKey)
    val motion = PantrixTheme.motion
    state.glide = motion.duration(motion.normal) to motion.standardEasing.curve
    LaunchedEffect(plan) {
        val next = plan ?: return@LaunchedEffect
        val anchor = acts.anchor ?: chosen
        acts.anchor = null
        hold.motion.moveTo(next, state, anchor, state.glide.first, state.glide.second)
    }
    val call = GraphCall(
        look = look,
        acts = acts,
        room = room,
        selectedKey = selectedKey,
        zoomButtons = zoomButtons,
        words = rememberCardWords(acts),
        choose = remember(acts, hold) { hold.chooser(acts) },
        node = node
    )
    SubcomposeLayout(
        modifier = modifier
            .pantrixTestTag(tag)
            .checkContrast(COMPONENT) { paint.contrastPairs() }
            .checkGraphCycles(COMPONENT, remember(shape) { shape.cycles() })
            .graphReading(hold)
            .clipToBounds()
            .background(paint.ground)
            .graphDrawing(hold, look, pens, ground)
            .graphGestures(state, panning)
            .graphKeys(hold, look, acts) { chosen }
    ) { constraints -> measureGraph(constraints, shape, hold, call, pens) }
}

/**
 * The layout of [shape] in [room], each shown node as large as [sizeOf] says, or null where one is not known yet:
 * worked out at once for a graph of a few hundred shown cards, and away from the main thread for a larger one, while
 * the layout before it stays shown. [measuredCount] changes as nodes without a size are measured.
 */
@Composable
private fun rememberGraphPlan(
    shape: GraphShape,
    room: GraphRoom,
    measuredCount: Int,
    sizeOf: (Int) -> Pair<Float, Float>?
): GraphPlan? {
    var plan by remember { mutableStateOf<GraphPlan?>(null) }
    val sizes = remember(shape, room, measuredCount) {
        shape.reading.associateWith { sizeOf(it) }.takeIf { known -> known.values.none { it == null } }
    }
    if (sizes != null && shape.reading.size <= AT_ONCE) {
        val now = remember(shape, room, sizes) { layOut(shape, room) { checkNotNull(sizes[it]) } }
        plan = now
        return now
    }
    LaunchedEffect(shape, room, sizes) {
        if (sizes != null) plan = withContext(Dispatchers.Default) { layOut(shape, room) { checkNotNull(sizes[it]) } }
    }
    return plan
}

/** What the graph is called in its tags, its events and its findings. */
private const val COMPONENT = "Graph"

/** Up to this many shown cards, a layout is worked out at once; past it, away from the main thread. */
private const val AT_ONCE = 500
