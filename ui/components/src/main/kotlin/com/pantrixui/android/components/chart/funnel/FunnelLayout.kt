package com.pantrixui.android.components.chart.funnel

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.PlacedWords
import com.pantrixui.android.components.chart.tile.Tile
import com.pantrixui.android.components.chart.tile.TileFoot
import com.pantrixui.android.components.chart.tile.TileGeometry
import com.pantrixui.android.components.chart.tile.TileMark
import com.pantrixui.android.components.chart.tile.TileRoom
import com.pantrixui.android.components.chart.tile.TileRule
import kotlin.math.roundToInt

/**
 * A stage as it stands in the funnel: its row of the box, and how far across the row it reaches at the row's start
 * and at its end. A funnel that goes down has its rows one under another, and a stage reaches across from side to
 * side; one turned on its side has them side by side, and a stage reaches up and down.
 *
 * @property row The stage's row: as wide as the box, or as tall as it on its side, whatever the stage's own size.
 * @property start How far across the stage reaches where its row starts: at its top, or at its side where lines
 *   start on its side.
 * @property end How far it reaches where the row ends.
 * @property turned Whether the funnel is on its side.
 * @property standing Whether the stage is a bar that stands on the box's edge, its bottom on its side and where
 *   lines start down it, and not in the middle of its row.
 * @property rtl Whether lines start at the right, where a standing bar stands down the box.
 */
internal class Stage(
    val row: Rect,
    val start: Float,
    val end: Float,
    val turned: Boolean,
    val standing: Boolean = false,
    val rtl: Boolean = false
) {
    /** A box [reach] across, standing as the stage stands: on the box's edge, or in the middle of its row. */
    fun boxOf(reach: Float): Rect {
        val middle = row.center
        return when {
            !standing && turned -> Rect(row.left, middle.y - reach / 2f, row.right, middle.y + reach / 2f)
            !standing -> Rect(middle.x - reach / 2f, row.top, middle.x + reach / 2f, row.bottom)
            turned -> Rect(row.left, row.bottom - reach, row.right, row.bottom)
            rtl -> Rect(row.right - reach, row.top, row.right, row.bottom)
            else -> Rect(row.left, row.top, row.left + reach, row.bottom)
        }
    }

    /** The bar a standing stage is drawn as, and null for one drawn by its outline. */
    val bar: Rect? get() = if (standing) boxOf(start) else null

    /** The side a standing bar stands on, whose corners are square, and null for a stage that stands on none. */
    val foot: TileFoot?
        get() = when {
            !standing -> null
            turned -> TileFoot.Bottom
            rtl -> TileFoot.Right
            else -> TileFoot.Left
        }

    /** How long the row is the way the funnel goes: its height, or its width on its side. */
    private val long: Float get() = if (turned) row.width else row.height

    /** The four corners of the stage, from where its row starts around to where it ends: none for a standing bar. */
    val outline: List<Offset>
        get() {
            val middle = row.center
            return if (standing) {
                emptyList()
            } else if (turned) {
                listOf(
                    Offset(row.left, middle.y - start / 2f),
                    Offset(row.right, middle.y - end / 2f),
                    Offset(row.right, middle.y + end / 2f),
                    Offset(row.left, middle.y + start / 2f)
                )
            } else {
                listOf(
                    Offset(middle.x - start / 2f, row.top),
                    Offset(middle.x + start / 2f, row.top),
                    Offset(middle.x + end / 2f, row.bottom),
                    Offset(middle.x - end / 2f, row.bottom)
                )
            }
        }

    /**
     * How far across the stage reaches over what is written in the middle of its row and is [along] long the way
     * the funnel goes: where that is narrowest, and where it is widest. A stage narrows or widens evenly from its
     * row's start to its end.
     */
    fun across(along: Float): Pair<Float, Float> {
        val half = if (long > 0f) (along / long / 2f).coerceAtMost(HALF) else HALF
        val near = start + (end - start) * (HALF - half)
        val far = start + (end - start) * (HALF + half)
        return minOf(near, far) to maxOf(near, far)
    }

    /**
     * Whether a block of words [wide] by [high] has room in the middle of the stage, a [pad] in from its sides: across
     * the way the funnel goes, and along it.
     */
    fun holds(
        wide: Float,
        high: Float,
        pad: Float
    ): Boolean = if (turned) {
        wide + pad * 2f <= row.width && high <= across(wide + pad * 2f).first
    } else {
        high <= row.height && wide + pad * 2f <= across(high).first
    }
}

/**
 * Lays the stages out in a box of [size] as they are [drawn]: one under another, or side by side where the funnel
 * is [horizontal], from where lines start; each row as long as the others and a gap from the next, on whole pixels.
 * A stage reaches as far across its row as it counts for, the largest across the whole box. A funnel's stage
 * narrows or widens to the size of the stage after it, and the last keeps its size; a bar keeps its size all along
 * its row. The stages stand in the middle of the box across it, so that the funnel narrows from both sides.
 *
 * A stage drawn as a standing bar ([FunnelDrawn.standing]) stands on the box's edge instead: its bottom on its side,
 * where lines start down the box. Its corners are rounded at its free end alone, and the bars stand on a line of the
 * axis' colour along that edge. A funnel drawn as bars with a loss ([FunnelDrawn.loss]) has, behind each stage
 * after the first that lost any, a box as large as the stage before it, with how many were lost written in what the
 * bar leaves of it where that has room and the stage wrote nothing beside itself.
 *
 * A stage's name and its value are written in it where it has room for them: the name over the value, or the two
 * on one line where it has room for that alone. One that is too small has them beside it, on one line: at the side
 * lines go on to, or under it on its side, where the box has room there; under a stage on its side whose column is
 * too narrow for the line, the name over the value. Where they have room in none of these places, the name is
 * written by itself, in the stage or beside it; and a stage with no room for that has nothing written. The tooltip
 * and a screen reader always have both.
 */
internal fun FunnelParts.layStages(
    size: IntSize,
    room: TileRoom
): TileGeometry {
    val count = model.stages.size
    val turned = drawn.horizontal
    val (along, across) = if (turned) size.width to size.height else size.height to size.width
    val long = ((along - room.gap * (count - 1)) / count.coerceAtLeast(1)).coerceAtLeast(0f)
    val reach = model.amounts.map { if (model.most > 0.0) (across * it / model.most).toFloat() else 0f }
    val tiles = ArrayList<Tile>(count)
    val beside = ArrayList<PlacedWords>()
    val marks = ArrayList<TileMark>()
    for (index in 0 until count) {
        // On its side, the first stage is where lines start: at the right in a language read from the right.
        val place = if (turned && room.rtl) count - 1 - index else index
        val from = (place * (long + room.gap)).roundToInt().toFloat()
        val to = (place * (long + room.gap) + long).roundToInt().toFloat()
        val row = if (turned) Rect(from, 0f, to, across.toFloat()) else Rect(0f, from, across.toFloat(), to)
        val next = if (drawn.bars) reach[index] else reach.getOrElse(index + 1) { reach[index] }
        val stage = Stage(row, reach[index], next, turned, drawn.standing, room.rtl)
        val written = words.labels?.let { stage.write(model.stages[index].name, textOf(index, it.format), room) }
        val loss = lossOf(index, stage, reach.getOrNull(index - 1), quiet = written?.beside.isNullOrEmpty(), room)
        tiles += Tile(
            index = index,
            rect = stage.row,
            color = colorOf(index),
            lines = written?.inside.orEmpty(),
            outline = stage.outline,
            shape = stage.bar,
            foot = stage.foot,
            // A standing bar with its loss standing on it is square: the loss is rounded at the free end instead.
            round = loss == null || stage.foot == null
        )
        beside += written?.beside.orEmpty()
        loss?.let {
            marks += it.first
            beside += it.second
        }
    }
    // Standing bars stand on a line of the axis' colour, across the box at their feet.
    val rules = if (drawn.standing) listOf(footLine(size, turned, room.rtl)) else emptyList()
    return TileGeometry(tiles, words = beside, marks = marks, rules = rules)
}

/** The line standing bars stand on, along the edge of a box of [size] that their feet are at. */
private fun footLine(
    size: IntSize,
    turned: Boolean,
    rtl: Boolean
): TileRule {
    val width = size.width.toFloat()
    val height = size.height.toFloat()
    return when {
        turned -> TileRule(Offset(0f, height), Offset(width, height), over = true, axis = true)
        rtl -> TileRule(Offset(width, 0f), Offset(width, height), over = true, axis = true)
        else -> TileRule(Offset(0f, 0f), Offset(0f, height), over = true, axis = true)
    }
}

/**
 * How a funnel's stages are drawn: as the funnel's stages or as bars, and the way they follow one another.
 *
 * @property bars Whether each stage is a bar as large as it counts for, and not a stage that narrows to the next.
 * @property horizontal Whether the stages follow one another from where lines start, and not down.
 * @property standing Whether each bar stands on the box's edge, and not in the middle of its row.
 * @property loss How what each stage lost against the one before it is shown, or null for not at all.
 */
internal class FunnelDrawn(
    val bars: Boolean,
    val horizontal: Boolean,
    val standing: Boolean = false,
    val loss: LossPaint? = null
)

/**
 * What is written at a stage, and where.
 *
 * @property inside The lines written in it, one under another. None for a stage with nothing in it.
 * @property beside What is written beside it, a line each. None for a stage with nothing beside it.
 */
private class Written(
    val inside: List<String> = emptyList(),
    val beside: List<PlacedWords> = emptyList()
)

/**
 * A stage's [name] and its [value] where they have room, tried in turn: in the stage one over the other, in it on
 * one line, beside it on one line, and under a stage on its side one over the other; then the name alone, in the
 * stage or beside it; then as much of the name as the stage has room for. Nothing where none of these has room.
 */
private fun Stage.write(
    name: String,
    value: String,
    room: TileRoom
): Written {
    val both = name + BETWEEN + value
    return linesIn(listOf(name, value), room)?.let { Written(it) }
        ?: linesIn(listOf(both), room)?.let { Written(it) }
        ?: wordsOutside(listOf(both), room)?.let { Written(beside = it) }
        ?: wordsOutside(listOf(name, value), room)?.takeIf { turned }?.let { Written(beside = it) }
        ?: linesIn(listOf(name), room)?.let { Written(it) }
        ?: wordsOutside(listOf(name), room)?.let { Written(beside = it) }
        ?: Written(shortIn(name, room).orEmpty())
}

/** As much of [name] as the stage has room for on a line, cut short: null where it has room for too little. */
private fun Stage.shortIn(
    name: String,
    room: TileRoom
): List<String>? {
    val wide = if (turned) row.width - room.pad * 2f else across(room.line).first - room.pad * 2f
    val short = room.shortened(name, wide) ?: return null
    return listOf(short).takeIf { holds(room.wide(short), room.line, room.pad) }
}

/**
 * [lines] where they have room in the stage, and null where they have none: under one another in the middle of its
 * row, the widest of them a pad in from the stage's sides where the stage is narrowest across them.
 */
private fun Stage.linesIn(
    lines: List<String>,
    room: TileRoom
): List<String>? = lines.takeIf { holds(lines.maxOf { room.wide(it) }, lines.size * room.line, room.pad) }

/**
 * [lines] beside the stage, one under another: a gap past where the stage reaches furthest across them, halfway
 * along its row, at the side lines go on to; under it on its side, each in the middle of its column. Null where the
 * box has no room for them there, or the row has none.
 */
private fun Stage.wordsBeside(
    lines: List<String>,
    room: TileRoom
): List<PlacedWords>? {
    val wide = lines.maxOf { room.wide(it) }
    val high = lines.size * room.line
    if (turned) {
        val y = row.center.y + across(wide).second / 2f + room.labelGap
        val fits = wide <= row.width && y + high <= row.bottom
        return lines.takeIf { fits }?.mapIndexed { place, line ->
            PlacedWords(line, row.center.x - room.wide(line) / 2f, y + place * room.line)
        }
    }
    val edge = across(high).second / 2f + room.labelGap
    val x = if (room.rtl) row.center.x - edge - wide else row.center.x + edge
    val fits = x >= row.left && x + wide <= row.right && high <= row.height
    return lines.takeIf { fits }?.mapIndexed { place, line ->
        PlacedWords(line, x, row.center.y - high / 2f + place * room.line)
    }
}

/** [lines] outside the stage: past a standing bar's end, or beside a stage in the middle of its row. */
private fun Stage.wordsOutside(
    lines: List<String>,
    room: TileRoom
): List<PlacedWords>? {
    val wide = lines.maxOf { room.wide(it) }
    val high = lines.size * room.line
    val bar = bar
    return if (bar != null) wordsPast(bar, lines, wide, high, room) else wordsBeside(lines, room)
}

/**
 * [lines] past the end of a standing [bar], one under another: over it, each in the middle of its column, where the
 * stages stand side by side, and a gap past its end, halfway down its row, where they go down. Null where the row has
 * no room for them there.
 */
private fun Stage.wordsPast(
    bar: Rect,
    lines: List<String>,
    wide: Float,
    high: Float,
    room: TileRoom
): List<PlacedWords>? {
    if (turned) {
        val y = bar.top - room.labelGap - high
        val fits = wide <= row.width && y >= row.top
        return lines.takeIf { fits }?.mapIndexed { place, line ->
            PlacedWords(line, row.center.x - room.wide(line) / 2f, y + place * room.line)
        }
    }
    val x = if (rtl) bar.left - room.labelGap - wide else bar.right + room.labelGap
    val fits = x >= row.left && x + wide <= row.right && high <= row.height
    return lines.takeIf { fits }?.mapIndexed { place, line ->
        PlacedWords(line, x, row.center.y - high / 2f + place * room.line)
    }
}

/** What stands between a stage's name and its value where they are written on one line. */
private const val BETWEEN = "  "

/** Halfway along a stage's row. */
private const val HALF = 0.5f
