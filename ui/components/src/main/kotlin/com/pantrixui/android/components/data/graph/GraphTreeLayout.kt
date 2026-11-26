package com.pantrixui.android.components.data.graph

/**
 * Lays a graph out as a tree, where no shown node has two links coming to it: each parent across from the middle of
 * its children, and each subtree as close to the one before it as their outlines allow, a layer at a time, with
 * [Sides.siblingGap] between them. A tree of cards of one size comes out as Reingold and Tilford drew theirs; cards of
 * different sizes keep their room.
 *
 * It goes from the deepest nodes up, so a node's children are laid out before it is, without recursion: a tree as
 * deep as a document can be lays out on the main thread's stack.
 */
internal fun treeLayout(
    shape: GraphShape,
    sides: Sides
): Laid {
    val count = shape.nodes.size
    val children = Array(count) { IntArrayBuilder() }
    shape.reading.forEach { node -> shape.parent[node].takeIf { it >= 0 }?.let { children[it] += node } }
    // Where each node starts across its subtree's own frame, and where each subtree's frame starts across its
    // parent's.
    val own = FloatArray(count)
    val shift = FloatArray(count)
    val outlines = arrayOfNulls<Outline>(count)
    // The reading order turned round has every node after all its children.
    for (at in shape.reading.indices.reversed()) {
        val node = shape.reading[at]
        val kids = children[node]
        val size = sides.breadth[node]
        if (kids.size == 0) {
            outlines[node] = Outline().apply { addTop(0f, size) }
            continue
        }
        val joined = side(kids, outlines, shift, sides.siblingGap)
        val first = kids[0]
        val last = kids[kids.size - 1]
        val span = shift[first] + own[first] to shift[last] + own[last] + sides.breadth[last]
        own[node] = (span.first + span.second) / 2f - size / 2f
        joined.addTop(own[node], own[node] + size)
        outlines[node] = joined
    }
    val roots = shape.reading.filter { shape.parent[it] < 0 }
    val rootList = IntArrayBuilder().apply { roots.forEach { this += it } }
    if (roots.isNotEmpty()) side(rootList, outlines, shift, sides.siblingGap)
    val start = startsOf(shape, shift, own)
    val layers = List(shape.layers) { ArrayList<Int>() }
    shape.reading.forEach { layers[shape.layer[it]] += it }
    val layerOrder = layers.map { layer -> layer.sortedBy { start[it] }.toIntArray() }
    return Laid(start, emptyMap(), layerOrder)
}

/**
 * Where each shown node of [shape] starts across its layer, down from the roots: each subtree's frame where its
 * parent's puts it, [shift], and each node where it stands in its own frame, [own]; the least of them nought.
 */
private fun startsOf(
    shape: GraphShape,
    shift: FloatArray,
    own: FloatArray
): FloatArray {
    val frame = FloatArray(shape.nodes.size)
    val start = FloatArray(shape.nodes.size)
    shape.reading.forEach { node ->
        val parent = shape.parent[node]
        frame[node] = shift[node] + if (parent >= 0) frame[parent] else 0f
        start[node] = frame[node] + own[node]
    }
    val least = shape.reading.minOfOrNull { start[it] } ?: 0f
    shape.reading.forEach { start[it] -= least }
    return start
}

/**
 * Sets the subtrees of [nodes] side by side, each as close to those before it as their outlines allow with [gap]
 * between, and writes where each starts into [shift]. Gives the outline they make together, in which the outlines of
 * the subtrees are used up.
 */
private fun side(
    nodes: IntArrayBuilder,
    outlines: Array<Outline?>,
    shift: FloatArray,
    gap: Float
): Outline {
    var joined = checkNotNull(outlines[nodes[0]])
    shift[nodes[0]] = 0f
    for (at in 1 until nodes.size) {
        val next = checkNotNull(outlines[nodes[at]])
        val apart = joined.apartFrom(next, gap)
        shift[nodes[at]] = apart
        next.offset += apart
        joined = joined.joinedWith(next)
        outlines[nodes[at]] = null
    }
    outlines[nodes[0]] = null
    return joined
}

/**
 * The outline of a subtree across its layers: how far across each of its layers it reaches at its least and at its
 * most, from its top layer down.
 *
 * The layers are kept from the deepest up, so a parent's layer goes on at the end; and every value is kept less
 * [offset], so the whole outline moves across by a sum. Joining two outlines goes into the deeper one, and costs the
 * shallower one's depth: a tree of any shape is outlined in time about its size.
 */
internal class Outline {
    private var least = FloatArray(INITIAL)
    private var most = FloatArray(INITIAL)

    /** How many layers the outline has. */
    var depth: Int = 0
        private set

    /** What every value of the outline is moved across by. */
    var offset: Float = 0f

    /** How far across the outline reaches at its least in [layer], counted from its top. */
    fun least(layer: Int): Float = least[depth - 1 - layer] + offset

    /** How far across it reaches at its most in [layer], counted from its top. */
    fun most(layer: Int): Float = most[depth - 1 - layer] + offset

    /** Puts a layer over the top one, from [from] across to [to]. */
    fun addTop(
        from: Float,
        to: Float
    ) {
        if (depth == least.size) {
            least = least.copyOf(depth * 2)
            most = most.copyOf(depth * 2)
        }
        least[depth] = from - offset
        most[depth] = to - offset
        depth++
    }

    /**
     * How far across [other] is to move, from where it is, to stand [gap] after this outline in every layer the two
     * share.
     */
    fun apartFrom(
        other: Outline,
        gap: Float
    ): Float {
        var apart = Float.NEGATIVE_INFINITY
        for (layer in 0 until minOf(depth, other.depth)) {
            apart = maxOf(apart, most(layer) + gap - other.least(layer))
        }
        return apart
    }

    /** This outline and [other] as one, which either is used up for. */
    fun joinedWith(other: Outline): Outline {
        val (deep, shallow) = if (depth >= other.depth) this to other else other to this
        for (layer in 0 until shallow.depth) {
            val at = deep.depth - 1 - layer
            deep.least[at] = minOf(deep.least[at] + deep.offset, shallow.least(layer)) - deep.offset
            deep.most[at] = maxOf(deep.most[at] + deep.offset, shallow.most(layer)) - deep.offset
        }
        return deep
    }

    private companion object {
        const val INITIAL = 4
    }
}

/** A list of whole numbers that grows, without boxing them. */
internal class IntArrayBuilder {
    private var values = IntArray(INITIAL)

    /** How many numbers the list holds. */
    var size: Int = 0
        private set

    operator fun get(at: Int): Int = values[at]

    operator fun plusAssign(value: Int) {
        if (size == values.size) values = values.copyOf(size * 2)
        values[size++] = value
    }

    private companion object {
        const val INITIAL = 4
    }
}
