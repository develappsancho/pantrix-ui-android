package com.pantrixui.android.components.chart.sankey

import androidx.compose.runtime.Immutable

/**
 * A part of a flow, from what stands in one column to what stands in the next.
 *
 * @property flow The flow it is of, by its place among the chart's flows.
 * @property from What it comes from: the flow's own node, or a stop of the flow in the column before.
 * @property to What it goes to: the flow's own node, or its stop in the next column.
 * @property amount How much flows.
 */
@Immutable
internal data class Leg(
    val flow: Int,
    val from: Int,
    val to: Int,
    val amount: Double
)

/**
 * A sankey's columns with the way each of its flows takes through them. A flow between two columns that stand side by
 * side goes straight across. One that goes past a column has a stop in it: room of its own among the column's nodes, as
 * tall as what flows, that it goes through, so that it passes beside the nodes and not behind one of them, where it
 * would look as if it came to it.
 *
 * What stands in a column is known by a number: a node by its place among the chart's nodes, and a stop by its place
 * among the stops, counted after the nodes.
 *
 * @property lanes What stands in each column, from the first column to the last and in each from the top down.
 * @property stops The flow each stop is of.
 * @property legs The parts the flows are in, flow by flow and in each from where it leaves on.
 */
@Immutable
internal class SankeyLanes(
    val lanes: List<List<Int>>,
    val stops: List<Int>,
    val legs: List<Leg>
)

/**
 * The [columns] of [count] nodes with the way [flows] take through them. The nodes of a column, and the stops among
 * them, are put in the order that keeps the flows level where they are to be [untangled]; otherwise the nodes stay as
 * they are, and each stop stands where its flow is levelest.
 */
internal fun sankeyLanes(
    count: Int,
    columns: List<List<Int>>,
    flows: List<Flow>,
    untangled: Boolean
): SankeyLanes {
    val columnOf = HashMap<Int, Int>()
    columns.forEachIndexed { place, column -> column.forEach { columnOf[it] = place } }
    val stops = ArrayList<Int>()
    val legs = ArrayList<Leg>()
    val passed = columns.map { ArrayList<Int>() }
    flows.forEachIndexed { place, flow ->
        var from = flow.from
        for (column in columnOf.getValue(flow.from) + 1 until columnOf.getValue(flow.to)) {
            val stop = count + stops.size
            stops += place
            passed[column] += stop
            legs += Leg(place, from, stop, flow.amount)
            from = stop
        }
        legs += Leg(place, from, flow.to, flow.amount)
    }
    val lanes = if (untangled) {
        untangled(columns.mapIndexed { place, column -> column + passed[place] }, legs)
    } else {
        val heights = columns.heights()
        columns.mapIndexed { place, column ->
            column.withStops(passed[place], heights) { stop ->
                val flow = flows[stops[stop - count]]
                (heights.getValue(flow.from) + heights.getValue(flow.to)) / 2.0
            }
        }
    }
    return SankeyLanes(lanes, stops, legs)
}

/** How far down its column each node stands, nought at the top and one at the foot. */
private fun List<List<Int>>.heights(): Map<Int, Double> = flatMap { column ->
    column.mapIndexed { place, node -> node to (place + HALF) / column.size }
}.toMap()

/**
 * This column with [stops] among its nodes, each over the first node that stands lower than [levelOf] says it would.
 */
private fun List<Int>.withStops(
    stops: List<Int>,
    heights: Map<Int, Double>,
    levelOf: (Int) -> Double
): List<Int> {
    val levels = stops.associateWith(levelOf)
    val waiting = ArrayDeque(stops.sortedBy(levels::getValue))
    val stood = ArrayList<Int>(size + stops.size)
    forEach { node ->
        while (waiting.isNotEmpty() && levels.getValue(waiting.first()) < heights.getValue(node)) {
            stood += waiting.removeFirst()
        }
        stood += node
    }
    return stood + waiting
}

/**
 * [lanes] with what stands in each in the order that keeps the flows level: a node goes where what it flows from, or
 * flows to, stands on average, weighed by how much flows. The columns are gone through four times, from the first to
 * the last by what flows in and back by what flows out, each time from the order before. Nodes that would stand at the
 * same height keep the order they had.
 */
private fun untangled(
    lanes: List<List<Int>>,
    legs: List<Leg>
): List<List<Int>> {
    val order = lanes.map { it.toMutableList() }
    repeat(SWEEPS) { sweep ->
        val forwards = sweep % 2 == 0
        val turns = if (forwards) order.indices else order.indices.reversed()
        turns.forEach { column ->
            val at = order.heights()
            val sorted = order[column].sortedBy { node ->
                val joined = legs.filter { if (forwards) it.to == node else it.from == node }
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
