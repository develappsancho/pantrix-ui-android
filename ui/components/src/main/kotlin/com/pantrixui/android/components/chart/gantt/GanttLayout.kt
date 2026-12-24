package com.pantrixui.android.components.chart.gantt

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.PlacedWords
import com.pantrixui.android.components.chart.cartesian.SpanAlong
import com.pantrixui.android.components.chart.common.WHOLE
import com.pantrixui.android.components.chart.tile.Tile
import com.pantrixui.android.components.chart.tile.TileArrow
import com.pantrixui.android.components.chart.tile.TileGeometry
import com.pantrixui.android.components.chart.tile.TileMark
import com.pantrixui.android.components.chart.tile.TileRoom
import com.pantrixui.android.components.chart.tile.TileRule
import com.pantrixui.android.components.chart.tile.TileWindow
import com.pantrixui.android.components.chart.time.ChartClock
import com.pantrixui.android.components.chart.time.MILLISECONDS
import com.pantrixui.android.components.chart.time.SECONDS_IN_A_DAY
import com.pantrixui.android.components.chart.time.TimeMark
import com.pantrixui.android.components.chart.time.weekends
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/**
 * Lays the tasks out in a box of [size]: a row for each of the chart's rows, one under another, a group's header over
 * its tasks' rows; each row a lane tall, and one whose tasks overlap in time a lane for each, one under another. In
 * a task's lane its bar, from the moment it starts to the moment it ends along the time the tasks cover, which runs
 * from the box's start to its end, or from its right in a language read from there. A task that is a moment is a
 * diamond at it; a group's header has a bar from the earliest of its tasks to the latest, with a point down at each
 * end.
 *
 * Where lines start, the rows' names have a column as wide as the longest of them and no wider than a share of the
 * box, the names of a group's rows a gap in from its header's; a name too long for it is cut short. The time keeps
 * half a bar's thickness from the names and from the box's far side. Under the rows stand the marks of the time, at
 * round moments, as many as have room, with a line up the rows at each. Where the chart is read at a moment of its
 * time, a line is drawn over the bars there, and the word for today over the rows, on a line of its own. An arrow
 * leads from each task to each that follows it, and where the chart shades its weekends, they lie faint under all.
 *
 * A task is pointed at by its lane, name and all; the tasks of a lane share it, each from halfway to the one before
 * it to halfway to the one after. A group's header is pointed at by none.
 */
internal fun GanttParts.layTasks(
    size: IntSize,
    room: TileRoom
): TileGeometry {
    val from = model.from
    val to = model.to
    val noRoom = size.width <= 0 || size.height <= 0
    if (from == null || to == null || noRoom) return TileGeometry(emptyList())
    val now = today?.takeIf { it in from..to }
    // The word for today stands on a line of its own over the rows.
    val top = if (now == null) 0f else room.line + room.labelGap
    val foot = (size.height - room.line - room.labelGap).coerceAtLeast(top)
    val tall = (foot - top) / model.laneStarts.last()
    val thick = minOf(tall * BAR_SHARE, room.line * BAR_LINES).roundToInt().coerceAtLeast(1).toFloat()
    val rows = Rows(top, tall, thick, size.width.toFloat(), model.laneStarts)
    val column = if (words.names) columnFor(size.width, room) else 0f
    // Half a bar of room at each end of the time: a diamond at its very start or end is drawn whole.
    val inset = (thick / 2f).roundToInt().toFloat()
    val start = (if (room.rtl) 0f else column) + inset
    val end = (size.width - inset - if (room.rtl) column else 0f).coerceAtLeast(start)
    // The part of the time in view: all of it, unless the chart is looked at closer.
    val part = window()
    val length = (to - from).toDouble()
    val span = SpanAlong(from + part.start * length, from + part.endInclusive * length)
    val seenFrom = span.from.roundToLong()
    val seenTo = span.to.roundToLong()
    val box = Rect(start, top, end, foot)
    val time = Along(span, box, room.rtl)
    val marks = words.time.marksOf(seenFrom, seenTo, words.unit) { tried -> time.fit(tried, room) }
    // Its line and its word where today is in view; the line its word stands on is kept while it is out of view.
    val seen = now?.takeIf { it in seenFrom..seenTo }
    return TileGeometry(
        tiles = tilesOf(rows, time),
        words = namesIn(column, rows, room) + time.labels(marks, rows.wide, room) +
            listOfNotNull(seen?.let { time.today(it, words.strings.today, rows.wide, room) }),
        rules = marks.map { time.rule(it.moment) } + listOfNotNull(seen?.let { time.rule(it, over = true) }),
        shades = if (weekends) time.weekends(words.clock, seenFrom, seenTo) else emptyList(),
        marks = model.rows.indices.filter { model.rows[it].header }.map { summaryOf(it, rows, time) },
        arrows = model.follows.map { (before, after) -> arrowOf(before, after, rows, time) },
        window = TileWindow(
            box = box,
            cut = part != WHOLE,
            said = words.strings.takeIf { part != WHOLE }?.range(
                words.time.place(seenFrom, words.unit),
                words.time.place(seenTo, words.unit)
            )
        )
    )
}

/**
 * The rows of a Gantt chart, and their lanes.
 *
 * @property top Where the first of them starts: under the word for today, where it is written.
 * @property tall How tall a lane is: a row of one lane.
 * @property thick How thick a task's bar is: half its lane, and no more than a line and a half of writing.
 * @property wide How wide a row is: the box's width.
 * @property starts Where each row starts, in lanes from the top, and last how many lanes there are.
 */
private class Rows(
    val top: Float,
    val tall: Float,
    val thick: Float,
    val wide: Float,
    val starts: List<Int>
) {
    /** Where the lane [lane] of the row [place] starts, down from the box's top, on a whole pixel. */
    fun topOf(
        place: Int,
        lane: Int
    ): Float = (top + (starts[place] + lane) * tall).roundToInt().toFloat()

    /** Where the lane [lane] of the row [place] ends. */
    fun footOf(
        place: Int,
        lane: Int
    ): Float = topOf(place, lane + 1)

    /** Where the bars of the lane [lane] of the row [place] are halfway through their thickness. */
    fun middleOf(
        place: Int,
        lane: Int = 0
    ): Float = ((topOf(place, lane) + footOf(place, lane)) / 2f - thick / 2f).roundToInt() + thick / 2f

    /** Where the bar of the task [task] of [model] is halfway through its thickness, in its row's lane. */
    fun middleOf(
        model: GanttModel,
        task: Int
    ): Float = middleOf(model.rowOf[task], model.laneOf[task])

    /** Halfway down the row [place], all its lanes: where its name stands. */
    fun halfwayOf(place: Int): Float = top + (starts[place] + starts[place + 1]) / 2f * tall
}

/**
 * The room the rows' names have: as wide as the longest of them, those of a group's rows a gap more, no wider than
 * a share of [width], and a gap.
 */
private fun GanttParts.columnFor(
    width: Int,
    room: TileRoom
): Float {
    val widest = model.rows.maxOf { row -> room.wide(row.name) + if (row.indented) room.labelGap else 0f }
    return minOf(widest, width * NAMES_SHARE) + room.labelGap
}

/** Whether the row's name stands a gap in from its column's side: it lies in a group, under its header. */
private val GanttRow.indented: Boolean get() = grouped && !header

/**
 * The time of a Gantt chart laid along its plot.
 *
 * @property span The time the tasks cover.
 * @property plot Where the bars stand: beside the names, under the word for today, and over the marks of the time.
 * @property rtl Whether time runs from the right.
 */
private class Along(
    val span: SpanAlong,
    val plot: Rect,
    val rtl: Boolean
) {
    /** Where the moment [moment] stands along the plot. */
    fun at(moment: Long): Float {
        val along = span.along(moment.toDouble(), plot.width)
        return if (rtl) plot.right - along else plot.left + along
    }

    /** Whether the marks [tried] have room: the widest of them, and a gap, no wider than the way between two. */
    fun fit(
        tried: List<TimeMark>,
        room: TileRoom
    ): Boolean {
        val nearest = tried.map { at(it.moment) }.zipWithNext { one, next -> abs(next - one) }.minOrNull()
        return tried.maxOf { room.wide(it.text) } + room.labelGap <= (nearest ?: plot.width)
    }

    /** A line up the rows at [moment]. */
    fun rule(
        moment: Long,
        over: Boolean = false
    ): TileRule = TileRule(Offset(at(moment), plot.top), Offset(at(moment), plot.bottom), over)

    /**
     * The [marks] as they are written under the rows: each with its middle under where it stands, moved into a box
     * [width] wide, and left out where it would then stand on the one before it.
     */
    fun labels(
        marks: List<TimeMark>,
        width: Float,
        room: TileRoom
    ): List<PlacedWords> {
        val written = ArrayList<PlacedWords>()
        var free = Float.NEGATIVE_INFINITY
        marks.map { at(it.moment) to it.text }.sortedBy { it.first }.forEach { (place, text) ->
            val wide = room.wide(text)
            val x = (place - wide / 2f).coerceIn(0f, (width - wide).coerceAtLeast(0f))
            if (x >= free) {
                written += PlacedWords(text, x, plot.bottom + room.labelGap)
                free = x + wide + room.labelGap
            }
        }
        return written
    }

    /** The word for today, [word], over the rows: its middle over where [moment] stands, moved into [width]. */
    fun today(
        moment: Long,
        word: String,
        width: Float,
        room: TileRoom
    ): PlacedWords {
        val wide = room.wide(word)
        return PlacedWords(word, (at(moment) - wide / 2f).coerceIn(0f, (width - wide).coerceAtLeast(0f)), 0f)
    }

    /**
     * The weekends from [from] to [to] by [clock], each a stretch of the plot from the top of the rows to their
     * foot. None where a day is narrower than [THINNEST] pixels: so many stripes would be no help.
     */
    fun weekends(
        clock: ChartClock,
        from: Long,
        to: Long
    ): List<Rect> {
        val day = span.along(span.from + SECONDS_IN_A_DAY * MILLISECONDS, plot.width)
        if (day < THINNEST) return emptyList()
        return clock.weekends(from, to).map { (start, end) ->
            val (one, other) = at(start) to at(end)
            Rect(minOf(one, other), plot.top, maxOf(one, other), plot.bottom)
        }
    }
}

/**
 * The tasks, each pointed at by its lane; the tasks of a lane share it, each from halfway between where the one
 * before it ends and where it starts to halfway to the one after it, the first from the row's start and the last
 * to its end.
 */
private fun GanttParts.tilesOf(
    rows: Rows,
    time: Along
): List<Tile> {
    val spans = model.tasks.indices.map { index ->
        listOf(time.at(model.starts[index]), time.at(model.ends[index])).let { it.min() to it.max() }
    }
    return model.tasks.indices.map { index ->
        val lane = model.laneOf[index]
        val mates = model.rows[model.rowOf[index]].tasks
            .filter { model.laneOf[it] == lane }
            .sortedBy { spans[it].first }
        val place = mates.indexOf(index)
        val left = if (place == 0) 0f else (spans[mates[place - 1]].second + spans[index].first) / 2f
        val next = mates.getOrNull(place + 1)
        val right = if (next == null) rows.wide else (spans[index].second + spans[next].first) / 2f
        tileOf(index, rows, time, left, maxOf(left, right))
    }
}

/**
 * The task [index]: the part of its lane from [left] to [right], which it is pointed at by, and in it the bar it is
 * drawn as, on whole pixels and a pixel long at the least; or, for a task that is a moment, a diamond as tall as a
 * bar is thick.
 */
private fun GanttParts.tileOf(
    index: Int,
    rows: Rows,
    time: Along,
    left: Float,
    right: Float
): Tile {
    val place = model.rowOf[index]
    val lane = model.laneOf[index]
    val strip = Rect(left, rows.topOf(place, lane), right, rows.footOf(place, lane))
    val thick = rows.thick
    val top = rows.middleOf(place, lane) - thick / 2f
    val ends = listOf(time.at(model.starts[index]), time.at(model.ends[index])).map { it.roundToInt().toFloat() }
    return if (model.isMoment(index)) {
        val half = thick / 2f
        val middle = Offset(ends.first(), top + half)
        val around = listOf(Offset(0f, -half), Offset(half, 0f), Offset(0f, half), Offset(-half, 0f))
        Tile(index, strip, colorOf(index), outline = around.map { middle + it })
    } else {
        val start = ends.min()
        val bar = Rect(start, top, maxOf(ends.max(), start + 1f), top + thick)
        Tile(index, strip, colorOf(index), shape = bar, share = model.doneOf(index) ?: 1f)
    }
}

/**
 * The bar of the group whose header is the row [place]: from where the earliest of its tasks starts to where the
 * latest ends, half as thick as a task's, with a point down at each end, in the colour the chart writes in.
 */
private fun GanttParts.summaryOf(
    place: Int,
    rows: Rows,
    time: Along
): TileMark {
    val tasks = model.rows[place].tasks
    val ends = tasks.flatMap { listOf(time.at(model.starts[it]), time.at(model.ends[it])) }
    val left = ends.min().roundToInt().toFloat()
    val right = maxOf(ends.max().roundToInt().toFloat(), left + 1f)
    val thick = (rows.thick * SUMMARY_SHARE).roundToInt().coerceAtLeast(1).toFloat()
    val point = minOf(thick, (right - left) / 2f)
    val top = (rows.middleOf(place) - (thick + point) / 2f).roundToInt().toFloat()
    val outline = listOf(
        Offset(left, top),
        Offset(right, top),
        Offset(right, top + thick + point),
        Offset(right - point, top + thick),
        Offset(left + point, top + thick),
        Offset(left, top + thick + point)
    )
    return TileMark(outline, look.paint.label)
}

/**
 * The arrow from the task [before] to the task [after], which follows it: out of where [before] ends, the way time
 * runs, half a bar's thickness, then up or down to [after]'s row and on to where it starts, its head at its start.
 * Where [after] starts too soon for that, nearer than another half a bar past the turn, the arrow goes round: down or
 * up to the edge of [after]'s lane that faces [before], back to half a bar before where [after] starts, and in.
 * A diamond's arrows go from its point and to its point.
 */
private fun GanttParts.arrowOf(
    before: Int,
    after: Int,
    rows: Rows,
    time: Along
): TileArrow {
    val way = if (time.rtl) -1f else 1f
    val half = rows.thick / 2f
    val out = if (model.isMoment(before)) way * half else 0f
    val into = if (model.isMoment(after)) way * half else 0f
    val from = Offset(time.at(model.ends[before]).roundToInt() + out, rows.middleOf(model, before))
    val to = Offset(time.at(model.starts[after]).roundToInt() - into, rows.middleOf(model, after))
    val turn = from.x + way * half
    val points = if ((to.x - turn) * way >= half) {
        listOf(from, Offset(turn, from.y), Offset(turn, to.y), to)
    } else {
        // The edge of [after]'s lane that faces [before]: its foot where [before] is in the same lane.
        val row = model.rowOf[after]
        val lane = model.laneOf[after]
        val side = if (to.y <= from.y) rows.footOf(row, lane) else rows.topOf(row, lane)
        val back = to.x - way * half
        listOf(from, Offset(turn, from.y), Offset(turn, side), Offset(back, side), Offset(back, to.y), to)
    }
    return TileArrow(points, head = half)
}

/**
 * The rows' names, each halfway down its row, all its lanes, at the side lines start at, those of a group's rows a
 * gap in: cut short with three dots where it is longer than its column, and left out where not even a letter of it
 * has room. In a box too low for a line to each row, a name that would stand on another is left out as well: the
 * groups' are written before those of the rows between them.
 */
private fun GanttParts.namesIn(
    column: Float,
    rows: Rows,
    room: TileRoom
): List<PlacedWords> = placesOfNames(rows, room).mapNotNull { place ->
    val row = model.rows[place]
    val indent = if (row.indented) room.labelGap else 0f
    room.shortened(row.name, column - room.labelGap - indent)?.let { name ->
        val y = rows.halfwayOf(place) - room.line / 2f
        val x = if (room.rtl) rows.wide - indent - room.wide(name) else indent
        PlacedWords(name, x, y)
    }
}

/**
 * The rows whose names have a line of their own, from the top down: the groups' first, then those they leave room for.
 */
private fun GanttParts.placesOfNames(
    rows: Rows,
    room: TileRoom
): List<Int> {
    if (!words.names) return emptyList()

    fun apart(
        over: Int,
        under: Int
    ): Boolean = rows.halfwayOf(under) - rows.halfwayOf(over) >= room.line - SLACK

    val headers = ArrayList<Int>()
    model.rows.forEachIndexed { place, row ->
        if (row.header && (headers.isEmpty() || apart(headers.last(), place))) headers += place
    }
    val written = ArrayList<Int>()
    var next = 0
    model.rows.indices.forEach { place ->
        if (headers.getOrNull(next) == place) {
            written += place
            next++
        } else if (!model.rows[place].header) {
            val under = headers.getOrNull(next)
            val clear = (written.isEmpty() || apart(written.last(), place)) && (under == null || apart(place, under))
            if (clear) written += place
        }
    }
    return written
}

/** How much nearer than a line two names may stand, in pixels: rows a line tall are summed a hair off it. */
private const val SLACK = 0.5f

/** The most of the chart's width the rows' names take. */
private const val NAMES_SHARE = 0.4f

/** How much of its row's height a task's bar is thick, and how many lines of writing at the most. */
private const val BAR_SHARE = 0.5f
private const val BAR_LINES = 1.5f

/** How thick a group's bar is, of a task's. */
private const val SUMMARY_SHARE = 0.5f

/** How many pixels wide a day is at the least where the weekends are shaded. */
private const val THINNEST = 2f
