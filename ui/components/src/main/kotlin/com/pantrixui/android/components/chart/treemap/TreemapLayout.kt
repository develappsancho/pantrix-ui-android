package com.pantrixui.android.components.chart.treemap

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.PlacedWords
import com.pantrixui.android.components.chart.tile.Tile
import com.pantrixui.android.components.chart.tile.TileGeometry
import com.pantrixui.android.components.chart.tile.TileRoom
import kotlin.math.roundToInt

/**
 * Lays the tiles out in a box of [size]: a block for each item the treemap was given, the largest first, and
 * in each group's block its name over its tiles where the block is tall enough for it, cut short where it is
 * too narrow. Two tiles are a gap apart, on whole pixels, and a tile has its name written in it where it has
 * room, cut short where it is too narrow, and its value under the name where that has room too. With lines that
 * start at the right, the largest lies at the right.
 */
internal fun TreemapParts.layTiles(
    size: IntSize,
    room: TileRoom
): TileGeometry {
    val box = Rect(0f, 0f, size.width.toFloat(), size.height.toFloat())
    val line = room.line
    val blocks = squarify(model.groups.map { it.total }, box)
    val tiles = ArrayList<Tile>(model.leaves.size)
    val names = ArrayList<PlacedWords>()
    model.groups.forEachIndexed { place, group ->
        val block = blocks[place]
        val name = group.name.takeIf { group.headed && block.height >= line * ROWS_UNDER_A_NAME }
            ?.let { room.shortened(it, block.width - room.gap) }
        val inside = if (name == null) block else block.copy(top = block.top + line + room.gap)
        if (name != null) names += headOf(name, block, size.width, room)
        val rects = squarify(group.leaves.map { model.leaves[it].value }, inside)
        group.leaves.forEachIndexed { at, leaf ->
            tiles += tileOf(leaf, rects[at].flipped(size.width, room.rtl), line, room)
        }
    }
    return TileGeometry(tiles, words = names, centred = false)
}

/** A group's [name] over its block, where the block's lines start. */
private fun headOf(
    name: String,
    block: Rect,
    width: Int,
    room: TileRoom
): PlacedWords {
    val flipped = block.flipped(width, room.rtl)
    val wide = room.wide(name)
    val x = if (room.rtl) flipped.right - room.gap / 2f - wide else flipped.left + room.gap / 2f
    return PlacedWords(name, x, block.top)
}

/**
 * The tile [index] in [rect], half a gap in from each of its sides and on whole pixels, with its name written
 * in it where it has a line of room, cut short to its width, and its value under the name where that has room
 * too.
 */
private fun TreemapParts.tileOf(
    index: Int,
    rect: Rect,
    line: Float,
    room: TileRoom
): Tile {
    val leaf = model.leaves[index]
    val half = room.gap / 2f
    val inset = Rect(
        (rect.left + half).roundToInt().toFloat(),
        (rect.top + half).roundToInt().toFloat(),
        (rect.right - half).roundToInt().toFloat(),
        (rect.bottom - half).roundToInt().toFloat()
    )
    val across = inset.width - room.pad * 2f
    val down = inset.height - room.pad * 2f
    val value = words.labels?.let { it.format?.invoke(leaf.value) ?: words.strings.compact(leaf.value) }
    // A value with no name over it says nothing: where the name has no room, neither is written.
    val name = leaf.name.takeIf { words.labels != null && line <= down }?.let { room.shortened(it, across) }
    val under = value?.takeIf { name != null && room.wide(it) <= across && line * 2 <= down }
    val written = listOfNotNull(name, under)
    val tile = if (inset.width > 0f && inset.height > 0f) inset else Rect(inset.topLeft, inset.topLeft)
    return Tile(index, tile, colorOf(index), written)
}

/** This rectangle as it lies in a box [width] wide that is laid out from the right, where [rtl] says it is. */
private fun Rect.flipped(
    width: Int,
    rtl: Boolean
): Rect = if (rtl) Rect(width - right, top, width - left, bottom) else this

/** How many lines a group's block is tall at the least to have its name over its tiles. */
private const val ROWS_UNDER_A_NAME = 3f
