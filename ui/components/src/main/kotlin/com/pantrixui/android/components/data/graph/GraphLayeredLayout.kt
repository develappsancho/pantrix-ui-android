package com.pantrixui.android.components.data.graph

/**
 * Lays a graph out in layers, where a shown node has two links coming to it, as Sugiyama, Tagawa and Toda set out:
 * each node in the layer after the deepest node that links to it; a link that passes layers on its way goes through
 * each of them at a point of its own, which stands in that layer as a card of no breadth would; the order across each
 * layer swept down and up, each node to the middle of the places of the nodes it links with, keeping the order that
 * crosses the fewest links; and each layer then set across, down and up a few times, where its nodes come nearest to
 * the middles of the nodes they link with, which brings the whole to where its links are as short as that order
 * allows.
 */
internal fun layeredLayout(
    shape: GraphShape,
    sides: Sides
): Laid {
    val slots = Slots(shape, sides)
    val order = slots.ordered()
    val start = slots.placed(order, sides.siblingGap)
    val least = (0 until slots.count).filter { slots.layer[it] >= 0 }.minOfOrNull { start[it] } ?: 0f
    val nodeStart = FloatArray(shape.nodes.size)
    shape.reading.forEach { nodeStart[it] = start[it] - least }
    val passes = slots.points.mapValues { (_, points) -> FloatArray(points.size) { start[points[it]] - least } }
    val layerOrder = order.map { layer -> layer.filter { it < shape.nodes.size }.toIntArray() }
    return Laid(nodeStart, passes, layerOrder)
}

/**
 * What a layered layout places: the shown nodes, each at its own index, and after them the points the links that pass
 * layers go through, each with the layer it stands in, its breadth, and the slots it links with in the layer before
 * it and in the one after.
 */
private class Slots(
    shape: GraphShape,
    sides: Sides
) {
    private val nodes = shape.nodes.size
    private val layerOf = ArrayList<Int>()
    private val breadthOf = ArrayList<Float>()
    private val ups = ArrayList<ArrayList<Int>>()
    private val downs = ArrayList<ArrayList<Int>>()
    private val keyOf = ArrayList<Float>()

    /** The points each link that passes layers goes through, by the link's index, from its start down. */
    val points = HashMap<Int, IntArray>()

    init {
        repeat(nodes) { node ->
            layerOf += shape.layer[node]
            breadthOf += sides.breadth[node]
            ups += ArrayList<Int>()
            downs += ArrayList<Int>()
            keyOf += shape.readingIndex[node].toFloat()
        }
        shape.shownLinks.filter { !shape.back[it] }.forEach { link ->
            val from = shape.from[link]
            val to = shape.to[link]
            val span = shape.layer[to] - shape.layer[from]
            var before = from
            val through = IntArray(maxOf(span - 1, 0))
            for (step in 1 until span) {
                val point = layerOf.size
                layerOf += shape.layer[from] + step
                breadthOf += 0f
                ups += arrayListOf(before)
                downs += ArrayList<Int>()
                // A link's points start just before the node it goes to, until the sweeps find them their places.
                keyOf += shape.readingIndex[to] - HALF
                downs[before] += point
                through[step - 1] = point
                before = point
            }
            downs[before] += to
            ups[to] += before
            if (through.isNotEmpty()) points[link] = through
        }
    }

    /** How many slots there are, the nodes that are not shown among them, standing in no layer. */
    val count: Int get() = layerOf.size

    /** Each slot's layer, or -1 for a node that is not shown. */
    val layer: IntArray by lazy { layerOf.toIntArray() }

    private val layers = (layerOf.maxOrNull() ?: -1) + 1

    /**
     * The slots of each layer in the order that crosses the fewest links of the sweeps tried: first by the reader's
     * order, then down and up again a few times, each slot to the middle of the places of those it links with.
     */
    fun ordered(): List<IntArray> {
        val byLayer = List(layers) { ArrayList<Int>() }
        for (slot in 0 until count) if (layerOf[slot] >= 0) byLayer[layerOf[slot]] += slot
        val order = byLayer.map { layer -> layer.sortedBy { keyOf[it] }.toIntArray() }
        val place = IntArray(count)

        fun placeAll() = order.forEach { layer -> layer.forEachIndexed { at, slot -> place[slot] = at } }
        placeAll()
        var best = order.map { it.copyOf() }
        var fewest = crossings(order, place)
        repeat(SWEEPS) {
            for (layer in 1 until layers) sortBy(order, layer, place, ups)
            for (layer in layers - 2 downTo 0) sortBy(order, layer, place, downs)
            val crossed = crossings(order, place)
            if (crossed < fewest) {
                fewest = crossed
                best = order.map { it.copyOf() }
            }
        }
        return best
    }

    /** Orders [layer] by the middle of the places of each slot's [neighbours], a slot with none keeping its place. */
    private fun sortBy(
        order: List<IntArray>,
        layer: Int,
        place: IntArray,
        neighbours: List<List<Int>>
    ) {
        val slots = order[layer]
        val key = FloatArray(count)
        slots.forEach { slot ->
            val near = neighbours[slot]
            key[slot] = if (near.isEmpty()) place[slot].toFloat() else near.sumOf { place[it] }.toFloat() / near.size
        }
        val sorted = slots.sortedBy { key[it] }
        sorted.forEachIndexed { at, slot ->
            slots[at] = slot
            place[slot] = at
        }
    }

    /** How many links cross between each layer and the next in [order], counted a pair of layers at a time. */
    private fun crossings(
        order: List<IntArray>,
        place: IntArray
    ): Long {
        var total = 0L
        for (layer in 0 until layers - 1) {
            val pairs = ArrayList<Long>()
            order[layer].forEach { slot -> downs[slot].forEach { pairs += place[slot].toLong() * count + place[it] } }
            pairs.sort()
            // Pairs in the order of their upper end: a link crosses each before it whose lower end lies after its own.
            val counts = Fenwick(order[layer + 1].size)
            pairs.forEachIndexed { seen, pair ->
                val lower = (pair % count).toInt()
                total += seen - counts.upTo(lower)
                counts.add(lower)
            }
        }
        return total
    }

    /**
     * Where each slot starts across its layer: first one after another, then, layer by layer down and up a few times,
     * each layer as near as its order and its gaps allow to where the slots it links with want it, all of them
     * weighed together: each slot towards the middle of the slots it links with in the layers before and after it.
     * Each layer is set where those wishes cost the least, by their squares, so a layer that two slots want the same
     * place in shares it between them, and the whole comes to rest where every link is as short as the order allows.
     */
    fun placed(
        order: List<IntArray>,
        gap: Float
    ): FloatArray {
        val start = FloatArray(count)
        order.forEach { layer ->
            var at = 0f
            layer.forEach { slot ->
                start[slot] = at
                at += breadthOf[slot] + gap
            }
        }
        repeat(PLACINGS) {
            for (layer in 0 until layers) settle(order[layer], start, gap)
            for (layer in layers - 1 downTo 0) settle(order[layer], start, gap)
        }
        return start
    }

    /**
     * Sets [layer] where its slots' wishes cost the least: each slot's middle as near the weighed middle of the slots
     * it links with as the order across the layer and the gaps allow, a link through a point weighing twice, so a long
     * link runs straight. A slot that links with none wishes to stay where it is.
     */
    private fun settle(
        layer: IntArray,
        start: FloatArray,
        gap: Float
    ) {
        val size = layer.size
        val wish = FloatArray(size)
        val weight = FloatArray(size)
        var before = 0f
        layer.forEachIndexed { at, slot ->
            var sum = 0f
            var weights = 0f
            (ups[slot] + downs[slot]).forEach { other ->
                val heavy = if (slot >= nodes || other >= nodes) 2f else 1f
                sum += (start[other] + breadthOf[other] / 2f) * heavy
                weights += heavy
            }
            val want = if (weights == 0f) start[slot] else sum / weights - breadthOf[slot] / 2f
            // Less what the slots before it need, the wishes only have to keep their order.
            wish[at] = want - before
            weight[at] = if (weights == 0f) 1f else weights
            before += breadthOf[slot] + gap
        }
        val kept = inOrder(wish, weight)
        before = 0f
        layer.forEachIndexed { at, slot ->
            start[slot] = kept[at] + before
            before += breadthOf[slot] + gap
        }
    }

    private companion object {
        /** How many times the order is swept down and up. */
        const val SWEEPS = 6

        /** How many times the layers are set down and up. */
        const val PLACINGS = 8

        const val HALF = 0.5f
    }
}

/** Counts of the places across a layer up to each: how many lower ends have been seen up to a place. */
private class Fenwick(size: Int) {
    private val tree = IntArray(size + 1)

    fun add(place: Int) {
        var at = place + 1
        while (at < tree.size) {
            tree[at]++
            at += at and -at
        }
    }

    /** How many places up to [place], itself among them, have been added. */
    fun upTo(place: Int): Int {
        var at = place + 1
        var sum = 0
        while (at > 0) {
            sum += tree[at]
            at -= at and -at
        }
        return sum
    }
}

/**
 * The values nearest [wish] that never go down, by the sum of their squared distances, each weighing [weight]: pools
 * of neighbours that are out of order are set at their weighed mean, as Ayer and his fellows did it.
 */
internal fun inOrder(
    wish: FloatArray,
    weight: FloatArray
): FloatArray {
    val sums = FloatArray(wish.size)
    val weights = FloatArray(wish.size)
    val lengths = IntArray(wish.size)
    var pools = 0
    wish.indices.forEach { at ->
        sums[pools] = wish[at] * weight[at]
        weights[pools] = weight[at]
        lengths[pools] = 1
        pools++
        while (pools > 1 && sums[pools - 2] / weights[pools - 2] > sums[pools - 1] / weights[pools - 1]) {
            sums[pools - 2] += sums[pools - 1]
            weights[pools - 2] += weights[pools - 1]
            lengths[pools - 2] += lengths[pools - 1]
            pools--
        }
    }
    val values = FloatArray(wish.size)
    var at = 0
    for (pool in 0 until pools) {
        val mean = sums[pool] / weights[pool]
        repeat(lengths[pool]) { values[at++] = mean }
    }
    return values
}
