package com.pantrixui.android.components.chart.sankey

import androidx.compose.runtime.Immutable
import com.pantrixui.android.components.chart.tile.NONE

/**
 * A flow of a sankey as it is counted: from one node to another, by their places among the chart's nodes.
 *
 * @property from The node it leaves.
 * @property to The node it reaches.
 * @property amount How much flows: over nought.
 */
@Immutable
internal data class Flow(
    val from: Int,
    val to: Int,
    val amount: Double
)

/**
 * A sankey's nodes and links as they are counted and set out, before anything is measured: what flows between
 * which nodes, what each node counts for, and which column each stands in, from the nodes nothing flows into to
 * the nodes nothing flows out of.
 *
 * Links that name the same two nodes are one flow, of what they come to together; a link whose value is no number,
 * has no end or is not over nought is no flow. A link has to name two nodes the chart has, and two different ones,
 * and the links have to lead one way: a flow that came back to where it started would have no column to stand in.
 *
 * @property nodes The nodes, as the chart was given them.
 * @param align Which column a node stands in: see [SankeyAlign].
 * @param order Whether the nodes of a column are put in the order that keeps their flows level, or stay in the
 *   order they were given.
 */
@Immutable
internal class SankeyModel(
    val nodes: List<SankeyNode>,
    links: List<SankeyLink>,
    align: SankeyAlign = SankeyAlign.Justify,
    order: SankeyOrder = SankeyOrder.Untangled
) {
    private val places: Map<String, Int> = nodes.withIndex().associate { (place, node) -> node.key to place }

    init {
        val twice = nodes.groupingBy { it.key }.eachCount().filterValues { it > 1 }.keys
        require(twice.isEmpty()) { "Each node of a sankey has a key of its own: $twice" }
    }

    /** What flows, each pair of nodes once, in the order the links first name them. */
    val flows: List<Flow> = flowsOf(links, places)

    /**
     * What each node counts for: the greater of what flows into it and what flows out of it. Nought for a node
     * that no flow names: it has no place in the chart.
     */
    val totals: List<Double> = nodes.indices.map { node ->
        maxOf(flows.filter { it.to == node }.sumOf { it.amount }, flows.filter { it.from == node }.sumOf { it.amount })
    }

    /**
     * The nodes of each column, from the first column to the last and in each from the top down: in the column
     * [align] says, and in a column in the order that keeps their flows from crossing where that can be helped, or
     * in the order they were given where [order] says so.
     */
    val columns: List<List<Int>> = columnsOf(nodes.size, flows, nodes.map { it.key }, align).let { columns ->
        if (order == SankeyOrder.Untangled) untangled(columns, flows) else columns
    }

    /** The node whose key is [key] and that has a place in the chart, or -1 where there is none. */
    fun indexOf(key: Any?): Int = places[key]?.takeIf { totals[it] > 0.0 } ?: NONE
}

/** The flows [links] come to between the nodes whose keys have the [places]. */
private fun flowsOf(
    links: List<SankeyLink>,
    places: Map<String, Int>
): List<Flow> {
    val amounts = LinkedHashMap<Pair<Int, Int>, Double>()
    links.forEach { link ->
        val from = requireNotNull(places[link.from]) { "A link of a sankey leads from a node of it: ${link.from}" }
        val to = requireNotNull(places[link.to]) { "A link of a sankey leads to a node of it: ${link.to}" }
        require(from != to) { "A link of a sankey leads from one node to another: ${link.from}" }
        val amount = link.value.toDouble().takeIf { it.isFinite() && it > 0.0 }
        if (amount != null) amounts[from to to] = (amounts[from to to] ?: 0.0) + amount
    }
    return amounts.map { (ends, amount) -> Flow(ends.first, ends.second, amount) }
}

/**
 * The columns [count] nodes stand in, given what [flows] between them, as [align] says; in each, the nodes in the
 * order they were given. A node no flow names stands in none. [keys] name the nodes where the flows are found to
 * lead back to where they came from, which is refused.
 */
private fun columnsOf(
    count: Int,
    flows: List<Flow>,
    keys: List<String>,
    align: SankeyAlign
): List<List<Int>> {
    val (depth, height) = reachOf(count, flows, keys)
    val linked = (0 until count).filter { node -> flows.any { it.from == node || it.to == node } }
    val last = linked.maxOfOrNull { depth[it] } ?: return emptyList()
    val columnOf = { node: Int ->
        val into = flows.any { it.to == node }
        val out = flows.filter { it.from == node }
        when (align) {
            SankeyAlign.Justify -> if (out.isEmpty()) last else depth[node]
            SankeyAlign.Left -> depth[node]
            SankeyAlign.Right -> last - height[node]
            SankeyAlign.Center -> if (into || out.isEmpty()) depth[node] else out.minOf { depth[it.to] } - 1
        }
    }
    return (0..last).map { column -> linked.filter { columnOf(it) == column } }
}

/**
 * How far each of [count] nodes is from the ends of what [flows] between them: how many columns past the first it
 * can stand, the longest way to it from a node nothing flows into, and how many it has after it, the longest way
 * from it to a node nothing flows out of. [keys] name the nodes where the flows lead back to where they came from,
 * which is refused.
 */
private fun reachOf(
    count: Int,
    flows: List<Flow>,
    keys: List<String>
): Pair<IntArray, IntArray> {
    val waiting = IntArray(count) { node -> flows.count { it.to == node } }
    val depth = IntArray(count)
    val height = IntArray(count)
    val ready = ArrayDeque((0 until count).filter { waiting[it] == 0 })
    val sorted = ArrayList<Int>(count)
    while (ready.isNotEmpty()) {
        val node = ready.removeFirst()
        sorted += node
        flows.filter { it.from == node }.forEach { flow ->
            depth[flow.to] = maxOf(depth[flow.to], depth[node] + 1)
            waiting[flow.to]--
            if (waiting[flow.to] == 0) ready += flow.to
        }
    }
    require(sorted.size == count) {
        val back = (0 until count).filter { waiting[it] > 0 }.map(keys::get)
        "The links of a sankey lead one way, and these lead back to where they came from: $back"
    }
    sorted.asReversed().forEach { node ->
        height[node] = flows.filter { it.from == node }.maxOfOrNull { height[it.to] + 1 } ?: 0
    }
    return depth to height
}

/**
 * [columns] with the nodes of each in the order that keeps their flows level: a node goes where the nodes it
 * flows from, or flows to, stand on average, weighed by how much flows. The columns are gone through four times,
 * from the first to the last by what flows in and back by what flows out, each time from the order before. Nodes
 * that would stand at the same height keep the order they had.
 */
private fun untangled(
    columns: List<List<Int>>,
    flows: List<Flow>
): List<List<Int>> {
    val order = columns.map { it.toMutableList() }

    /** How far down its column each node stands, nought at the top and one at the foot. */
    fun heights(): Map<Int, Double> = order.flatMap { column ->
        column.mapIndexed { place, node -> node to (place + HALF) / column.size }
    }.toMap()

    repeat(SWEEPS) { sweep ->
        val forwards = sweep % 2 == 0
        val turns = if (forwards) order.indices else order.indices.reversed()
        turns.forEach { column ->
            val at = heights()
            val sorted = order[column].sortedBy { node ->
                val joined = flows.filter { if (forwards) it.to == node else it.from == node }
                val weight = joined.sumOf { it.amount }
                val pull = joined.sumOf { it.amount * at.getValue(if (forwards) it.from else it.to) }
                if (weight > 0.0) pull / weight else at.getValue(node)
            }
            order[column].clear()
            order[column] += sorted
        }
    }
    return order
}

/** How many times the columns are gone through to put their nodes in order. */
private const val SWEEPS = 4

/** The middle of a node's own share of its column. */
private const val HALF = 0.5
