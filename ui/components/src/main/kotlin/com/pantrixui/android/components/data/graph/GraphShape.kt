package com.pantrixui.android.components.data.graph

/**
 * What of a graph is shown and in what order, before any of it is laid out: which links close a circle and are drawn
 * backwards, which nodes the open ones show, in what order a reader goes through them, and in which layer each
 * stands.
 *
 * The nodes are told by their place in [nodes] and the links by theirs in [links]: an index stands for one wherever a
 * list here holds an `Int`.
 *
 * @property nodes The graph's nodes, as the caller gave them.
 * @property links The graph's links, as the caller gave them.
 * @property keys Each node's place in [nodes], by its key.
 * @property from The node each link comes from.
 * @property to The node each link goes to.
 * @property back Whether each link closes a circle: it is drawn backwards and lays nothing out. A link from a node to
 *   itself is one.
 * @property hasChildren Whether each node has a link of its own that lays a node out after it, and so can be closed.
 * @property reading The shown nodes in the order a reader goes through them: each root, in the order the nodes are
 *   given, and under it what its links show, depth first, each node the first time it is reached.
 * @property readingIndex Each node's place in [reading], or -1 where it is not shown.
 * @property parent Each shown node's parent on the way [reading] first reached it, or -1 for a root.
 * @property position Each shown node's place among the nodes its [parent] reached first, from nought.
 * @property siblings How many nodes each shown node's [parent] reached first, itself among them.
 * @property layer How many links lie on the longest way down to each shown node from a root, or -1 where it is not
 *   shown: the layer it stands in.
 * @property shownLinks The links drawn: from a shown node that is open to a shown node.
 * @property isTree Whether no shown node has two shown links coming to it that lay it out: the graph is laid out as a
 *   tree, and else in layers.
 */
@Suppress("LongParameterList") // What of a graph is shown, each part by its name.
internal class GraphShape(
    val nodes: List<GraphNode>,
    val links: List<GraphLink>,
    val keys: Map<String, Int>,
    val from: IntArray,
    val to: IntArray,
    val back: BooleanArray,
    val hasChildren: BooleanArray,
    private val opens: BooleanArray,
    val reading: IntArray,
    val readingIndex: IntArray,
    val parent: IntArray,
    val position: IntArray,
    val siblings: IntArray,
    val layer: IntArray,
    val shownLinks: IntArray,
    val isTree: Boolean
) {
    /** How many layers the shown nodes stand in. */
    val layers: Int = (layer.maxOrNull() ?: -1) + 1

    /** Whether [node] is open: its links show what they lead to. */
    fun isOpen(node: Int): Boolean = opens[node]

    /** Whether [node] is shown. */
    fun isShown(node: Int): Boolean = readingIndex[node] >= 0

    /** Whether the links of the graph run in a circle somewhere. */
    val hasCircle: Boolean get() = back.any { it }

    /** The links that close a circle, each as `from → to` by the nodes' keys: what the diagnostics are told. */
    fun cycles(): List<String> = links.indices.filter { back[it] }.map { "${links[it].from} → ${links[it].to}" }

    /** The shown links that lay [node]'s children out after it, in the order they are given. */
    fun childLinksOf(node: Int): List<Int> = shownLinks.filter { !back[it] && from[it] == node }
}

/**
 * The keys of the nodes to open for a [PantrixGraph] to show its nodes down to [level] links from its roots: each
 * node that stands fewer than [level] layers down, which shows the layer after it. Nought opens nothing and shows the
 * roots alone; one opens the roots; a level past the deepest node opens them all. What "Open to 1, 2, 3, All" sets.
 *
 * ```
 * PantrixButton(text = "2", onClick = { open = expandedToLevel(cards, links, level = 2) })
 * ```
 *
 * @param nodes the graph's nodes, as it is given them.
 * @param links its links, as it is given them.
 * @param level how many layers after the roots are to be shown.
 */
public fun expandedToLevel(
    nodes: List<GraphNode>,
    links: List<GraphLink>,
    level: Int
): Set<String> {
    val all = graphShape(nodes, links, expanded = null)
    return all.reading.filter { all.layer[it] < level && all.hasChildren[it] }.map { nodes[it].key }.toSet()
}

/**
 * Works out what of [nodes] and [links] is shown and in what order, with the nodes whose keys are in [expanded] open,
 * or all of them where it is null.
 *
 * Refuses nodes that share a key, and links that name a key no node has: the graph could not say which is meant.
 */
internal fun graphShape(
    nodes: List<GraphNode>,
    links: List<GraphLink>,
    expanded: Set<String>?
): GraphShape {
    val count = nodes.size
    val index = HashMap<String, Int>(count * 2)
    nodes.forEachIndexed { at, node ->
        require(index.put(node.key, at) == null) { "No two nodes of a graph have one key: ${node.key}" }
    }

    fun nodeOf(key: String): Int = requireNotNull(index[key]) { "No node of the graph has the key $key" }
    val from = IntArray(links.size) { nodeOf(links[it].from) }
    val to = IntArray(links.size) { nodeOf(links[it].to) }
    val outs = Array(count) { ArrayList<Int>() }
    links.indices.forEach { outs[from[it]] += it }
    val back = backLinks(count, from, to, outs)
    val hasChildren = BooleanArray(count) { node -> outs[node].any { !back[it] } }
    val opens = BooleanArray(count) { expanded == null || nodes[it].key in expanded }
    val walk = ReadingWalk(count, to, back, outs, opens)
    walk.from(roots(count, to, back, links.indices))
    val shownLinks = links.indices.filter { walk.readingIndex[from[it]] >= 0 && walk.readingIndex[to[it]] >= 0 }
        .filter { opens[from[it]] && from[it] != to[it] }
        .toIntArray()
    val layer = layersOf(count, walk.reading, shownLinks, from, to, back)
    val incoming = IntArray(count)
    shownLinks.forEach { if (!back[it]) incoming[to[it]]++ }
    return GraphShape(
        nodes = nodes,
        links = links,
        keys = index,
        from = from,
        to = to,
        back = back,
        hasChildren = hasChildren,
        opens = opens,
        reading = walk.reading,
        readingIndex = walk.readingIndex,
        parent = walk.parent,
        position = walk.position,
        siblings = walk.siblings,
        layer = layer,
        shownLinks = shownLinks,
        isTree = incoming.all { it <= 1 }
    )
}

/**
 * The links that close a circle: going depth first from the nodes no link comes to, in the order the nodes are
 * given, and then from each node not yet reached, a link to a node still on the way down is one. A link from a node
 * to itself is one too.
 */
private fun backLinks(
    count: Int,
    from: IntArray,
    to: IntArray,
    outs: Array<ArrayList<Int>>
): BooleanArray {
    val back = BooleanArray(from.size) { from[it] == to[it] }
    val comingTo = IntArray(count)
    from.indices.forEach { if (!back[it]) comingTo[to[it]]++ }
    // Nought for a node not reached, and else on the way down or done.
    val state = IntArray(count)
    val starts = (0 until count).filter { comingTo[it] == 0 } + (0 until count)
    val stack = ArrayList<Int>()
    val next = IntArray(count)
    for (start in starts) {
        if (state[start] == 0) {
            state[start] = ON_THE_WAY
            stack += start
        }
        while (stack.isNotEmpty()) {
            val node = stack.last()
            val links = outs[node]
            if (next[node] == links.size) {
                state[node] = DONE
                stack.removeAt(stack.lastIndex)
            } else {
                stepDown(links[next[node]++], to, back, state, stack)
            }
        }
    }
    return back
}

/**
 * Follows [link] down from the node on top of [stack]: a node not reached yet goes on the stack, and one still on
 * the way down makes the link one that closes a circle.
 */
private fun stepDown(
    link: Int,
    to: IntArray,
    back: BooleanArray,
    state: IntArray,
    stack: ArrayList<Int>
) {
    if (back[link]) return
    val target = to[link]
    if (state[target] == ON_THE_WAY) back[link] = true
    if (state[target] == 0) {
        state[target] = ON_THE_WAY
        stack += target
    }
}

/**
 * The nodes no link that lays out comes to, in the order the nodes are given. A graph in which every node has one,
 * which circles alone could make, would have none: there every node is reached from these.
 */
private fun roots(
    count: Int,
    to: IntArray,
    back: BooleanArray,
    links: IntRange
): List<Int> {
    val reached = BooleanArray(count)
    links.forEach { if (!back[it]) reached[to[it]] = true }
    return (0 until count).filter { !reached[it] }
}

/**
 * The reader's way through the shown nodes: depth first from each root, a node's links in the order they are given,
 * each node the first time it is reached, and through a node's links only while it is open.
 */
private class ReadingWalk(
    count: Int,
    private val to: IntArray,
    private val back: BooleanArray,
    private val outs: Array<ArrayList<Int>>,
    private val opens: BooleanArray
) {
    private val order = ArrayList<Int>()
    val readingIndex = IntArray(count) { -1 }
    val parent = IntArray(count) { -1 }
    val position = IntArray(count)
    val siblings = IntArray(count)

    val reading: IntArray get() = order.toIntArray()

    fun from(roots: List<Int>) {
        roots.forEachIndexed { at, root -> visit(Visit(root, parent = -1, position = at, siblings = roots.size)) }
    }

    /** Reaches the node of [visit], and puts the children an open one shows on [stack], its first child on top. */
    private fun reach(
        visit: Visit,
        stack: ArrayList<Visit>
    ) {
        val node = visit.node
        readingIndex[node] = order.size
        order += node
        parent[node] = visit.parent
        position[node] = visit.position
        siblings[node] = visit.siblings
        if (!opens[node]) return
        val children = outs[node].filter { !back[it] }.map { to[it] }.filter { readingIndex[it] < 0 }.distinct()
        // Depth first: the first child is read next, before its siblings, which wait under it on the stack.
        for (at in children.indices.reversed()) stack += Visit(children[at], node, at, children.size)
    }

    private fun visit(root: Visit) {
        val stack = arrayListOf(root)
        while (stack.isNotEmpty()) {
            val visit = stack.removeAt(stack.lastIndex)
            if (readingIndex[visit.node] < 0) reach(visit, stack)
        }
    }
}

/** A node on the reader's way, with the parent it is reached from and its place among that parent's children. */
private class Visit(
    val node: Int,
    val parent: Int,
    val position: Int,
    val siblings: Int
)

/**
 * Each shown node's layer: nought for a node no shown link comes to, and else one more than the deepest node a shown
 * link that lays out comes to it from.
 */
private fun layersOf(
    count: Int,
    reading: IntArray,
    shownLinks: IntArray,
    from: IntArray,
    to: IntArray,
    back: BooleanArray
): IntArray {
    val layer = IntArray(count) { -1 }
    val laying = shownLinks.filter { !back[it] }
    val waiting = IntArray(count)
    val outs = Array(count) { ArrayList<Int>() }
    laying.forEach {
        waiting[to[it]]++
        outs[from[it]] += to[it]
    }
    val ready = ArrayDeque<Int>()
    reading.forEach { node ->
        if (waiting[node] == 0) {
            layer[node] = 0
            ready += node
        }
    }
    while (ready.isNotEmpty()) {
        val node = ready.removeFirst()
        outs[node].forEach { child ->
            layer[child] = maxOf(layer[child], layer[node] + 1)
            if (--waiting[child] == 0) ready += child
        }
    }
    return layer
}

/** A node on the way down of the walk that finds the links that close a circle, and one the walk is done with. */
private const val ON_THE_WAY = 1
private const val DONE = 2
