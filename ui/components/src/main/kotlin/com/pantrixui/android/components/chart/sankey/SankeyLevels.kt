package com.pantrixui.android.components.chart.sankey

import kotlin.math.abs

/**
 * How tall everything in a sankey's columns is, how far apart two things of a column stand, and the box they stand in.
 *
 * @property talls How tall each thing is, by its number.
 * @property widths How wide the band of each leg is, by its place among them.
 * @property gap Between two things of a column.
 * @property room How tall the box is.
 */
internal class LaneRoom(
    val talls: FloatArray,
    val widths: FloatArray,
    val gap: Float,
    val room: Float
)

/**
 * How far down the box everything in a sankey's columns starts, by its number: as level with what it is tied to as the
 * columns let it be. A column keeps its order and the gaps between its things, and nothing leaves the box.
 *
 * Every column starts in the middle of the box, its things under one another. Then they are drawn level: a thing goes
 * where the bands that come to it and leave it would be level, weighed by how wide they are, and those of a column that
 * would then stand in one another share the way between them. The columns are gone through to and fro, each by where
 * the others stand by then, until that is no matter of a pixel. A column that fills the box has nowhere to go: the
 * others settle by it.
 */
internal fun SankeyLanes.levels(room: LaneRoom): FloatArray {
    val tops = inTheMiddle(room)
    val leaves = offsets(room.widths, end = Leg::from, other = Leg::to)
    val comes = offsets(room.widths, end = Leg::to, other = Leg::from)
    val into = legs.indices.groupBy { legs[it].to }
    val out = legs.indices.groupBy { legs[it].from }
    repeat(MOST_ROUNDS) { round ->
        val turns = if (round % 2 == 0) lanes.indices else lanes.indices.reversed()
        var moved = 0f
        turns.forEach { place ->
            val lane = lanes[place]
            val wanted = FloatArray(lane.size)
            val weights = FloatArray(lane.size)
            lane.forEachIndexed { at, thing ->
                var pull = 0f
                into[thing].orEmpty().forEach { leg ->
                    pull += room.widths[leg] * (tops[legs[leg].from] + leaves[leg] - comes[leg])
                    weights[at] += room.widths[leg]
                }
                out[thing].orEmpty().forEach { leg ->
                    pull += room.widths[leg] * (tops[legs[leg].to] + comes[leg] - leaves[leg])
                    weights[at] += room.widths[leg]
                }
                wanted[at] = if (weights[at] > 0f) pull / weights[at] else tops[thing]
            }
            fitted(lane, wanted, weights, room).forEachIndexed { at, top ->
                moved = maxOf(moved, abs(tops[lane[at]] - top))
                tops[lane[at]] = top
            }
        }
        if (moved < STILL) return tops
    }
    return tops
}

/** Where everything starts in columns that stand in the middle of the box, their things under one another. */
private fun SankeyLanes.inTheMiddle(room: LaneRoom): FloatArray {
    val tops = FloatArray(room.talls.size)
    lanes.forEach { lane ->
        val filled = lane.sumOf { room.talls[it].toDouble() }.toFloat() + room.gap * (lane.size - 1)
        var top = (room.room - filled) / 2f
        lane.forEach { thing ->
            tops[thing] = top
            top += room.talls[thing] + room.gap
        }
    }
    return tops
}

/**
 * How far down the side of the thing at its [end] each leg starts: under the bands there that lead to things higher in
 * the next column, or come from things higher in the column before, whichever the [other] end is in.
 */
internal fun SankeyLanes.offsets(
    widths: FloatArray,
    end: (Leg) -> Int,
    other: (Leg) -> Int
): FloatArray {
    val place = HashMap<Int, Int>()
    lanes.forEach { lane -> lane.forEachIndexed { at, thing -> place[thing] = at } }
    val taken = HashMap<Int, Float>()
    val offsets = FloatArray(legs.size)
    legs.indices.sortedBy { place.getValue(other(legs[it])) }.forEach { leg ->
        val thing = end(legs[leg])
        offsets[leg] = taken[thing] ?: 0f
        taken[thing] = offsets[leg] + widths[leg]
    }
    return offsets
}

/**
 * Where the things of [lane] start that would start at [wanted], weighed by [weights]: as near it as they can be, all
 * together, with none in another, a gap between two of them and all in the box. Those that would stand in one another
 * go together, to the middle of what they want.
 */
private fun fitted(
    lane: List<Int>,
    wanted: FloatArray,
    weights: FloatArray,
    room: LaneRoom
): FloatArray {
    // What stands over each: with it taken off, the things only have to stand in order, which blocks of one level do.
    val over = FloatArray(lane.size)
    for (at in 1 until lane.size) over[at] = over[at - 1] + room.talls[lane[at - 1]] + room.gap
    val slack = (room.room - over.last() - room.talls[lane.last()]).coerceAtLeast(0f)
    val blocks = ArrayList<Block>()
    lane.indices.forEach { at ->
        var block = Block(from = at, level = wanted[at] - over[at], weight = weights[at].coerceAtLeast(LIGHTEST))
        while (blocks.isNotEmpty() && blocks.last().level > block.level) {
            block = blocks.removeAt(blocks.lastIndex) + block
        }
        blocks += block
    }
    val tops = FloatArray(lane.size)
    blocks.forEachIndexed { place, block ->
        val to = blocks.getOrNull(place + 1)?.from ?: lane.size
        for (at in block.from until to) tops[at] = block.level.coerceIn(0f, slack) + over[at]
    }
    return tops
}

/**
 * Things of a column that stand a gap apart, from the place [from] on, at one [level] once what is over them is off.
 */
private class Block(
    val from: Int,
    val level: Float,
    val weight: Float
) {
    /** The two blocks as one, at the level between theirs that their weights say. */
    operator fun plus(next: Block): Block {
        val both = weight + next.weight
        return Block(from, (level * weight + next.level * next.weight) / both, both)
    }
}

/** How many times the columns are gone through at the most, and how far a thing moves in a round that is the last. */
private const val MOST_ROUNDS = 64
private const val STILL = 0.05f

/** What a thing of no flow weighs: next to nothing, and not nothing. */
private const val LIGHTEST = 1e-3f
