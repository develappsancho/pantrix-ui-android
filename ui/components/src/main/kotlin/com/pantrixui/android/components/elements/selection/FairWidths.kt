package com.pantrixui.android.components.elements.selection

import androidx.compose.ui.unit.Constraints

/**
 * The width of each of the parts a control lays side by side, a segment button's segments or a button group's buttons,
 * given their [natural] widths and the [room] the control has.
 *
 * With [equal] and a room that has an end, the parts share it equally. Otherwise each is as wide as it is by itself,
 * as long as they all fit; in a room too narrow for that, the parts that fit in an equal share keep their width and
 * the others share what is left equally, so that a short label is never cut for a long one's sake. A room without an
 * end, whose width is `Constraints.Infinity`, leaves every part its own width.
 */
internal fun fairWidths(
    natural: List<Int>,
    room: Int,
    equal: Boolean
): List<Int> = when {
    room == Constraints.Infinity -> natural
    equal -> shares(room, natural.size)
    natural.sum() <= room -> natural
    else -> fairShares(natural, room)
}

/** [natural] widths squeezed into [room]: the ones that fit an equal share keep their width, and the rest share. */
private fun fairShares(
    natural: List<Int>,
    room: Int
): List<Int> {
    val widths = IntArray(natural.size) { UNSET }
    var left = room
    var growing = true
    while (growing) {
        val open = widths.count { it == UNSET }
        val share = if (open == 0) 0 else left / open
        val fitting = natural.indices.filter { widths[it] == UNSET && natural[it] <= share }
        fitting.forEach { index ->
            widths[index] = natural[index]
            left -= natural[index]
        }
        growing = fitting.isNotEmpty()
    }
    val rest = natural.indices.filter { widths[it] == UNSET }
    shares(left, rest.size).forEachIndexed { position, width -> widths[rest[position]] = width }
    return widths.toList()
}

/** [total] split into [count] parts that differ by a pixel at most, the larger ones first. */
private fun shares(
    total: Int,
    count: Int
): List<Int> = List(count) { index -> total / count + if (index < total % count) 1 else 0 }

/** A part whose width has not been worked out yet. */
private const val UNSET = -1
