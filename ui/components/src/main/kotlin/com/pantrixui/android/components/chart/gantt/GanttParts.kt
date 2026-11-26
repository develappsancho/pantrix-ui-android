package com.pantrixui.android.components.chart.gantt

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.ChartTimeUnit
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartWindow
import com.pantrixui.android.components.chart.common.WHOLE
import com.pantrixui.android.components.chart.common.patternOf
import com.pantrixui.android.components.chart.tile.NONE
import com.pantrixui.android.components.chart.tile.TileGeometry
import com.pantrixui.android.components.chart.tile.TileParts
import com.pantrixui.android.components.chart.tile.TileRoom
import com.pantrixui.android.components.chart.time.ChartClock
import com.pantrixui.android.components.chart.time.MILLISECONDS
import com.pantrixui.android.components.chart.time.SECONDS_IN_A_DAY
import com.pantrixui.android.components.chart.time.TimeWords
import com.pantrixui.android.foundation.l10n.PantrixStrings

/**
 * The tasks of a Gantt chart as they are counted: each from its earlier moment to its later, in milliseconds from
 * the start of 1970, and the stretch of time that holds them all.
 *
 * @property tasks The tasks, in the order of their rows.
 */
@Immutable
internal class GanttModel(val tasks: List<GanttTask>) {
    init {
        val twice = tasks.groupingBy { it.key }.eachCount().filterValues { it > 1 }.keys
        require(twice.isEmpty()) { "Each task of a Gantt chart has a key of its own: $twice" }
        val keys = tasks.map { it.key }.toSet()
        tasks.forEach { task ->
            require(task.key !in task.after) { "A task of a Gantt chart follows another, not itself: ${task.key}" }
            val unknown = task.after.filterNot { it in keys }
            require(unknown.isEmpty()) { "A task of a Gantt chart follows its tasks: ${task.key} after $unknown" }
        }
        val round = roundIn(tasks)
        require(round == null) { "No task of a Gantt chart follows what follows it: ${round?.joinToString(" after ")}" }
    }

    /** When each task starts: the earlier of its two moments. */
    val starts: List<Long> = tasks.map { minOf(it.start, it.end).toEpochMilliseconds() }

    /** When each task ends: the later of its two moments. */
    val ends: List<Long> = tasks.map { maxOf(it.start, it.end).toEpochMilliseconds() }

    /** When the first of the tasks starts, or null for a chart with none. */
    val from: Long? = starts.minOrNull()

    /** When the last of them ends. */
    val to: Long? = ends.maxOrNull()

    private val places: Map<String, Int> = tasks.withIndex().associate { (place, task) -> task.key to place }

    /** The task whose key is [key], counted from nought, or -1 where there is none. */
    fun indexOf(key: Any?): Int = places[key] ?: NONE

    /** Whether the task [index] is a moment and not a stretch: it starts when it ends. */
    fun isMoment(index: Int): Boolean = starts[index] == ends[index]

    /** How much of the task [index] is done, nought to one, or null where it is not said or is no number. */
    fun doneOf(index: Int): Float? = tasks[index].progress?.takeIf { !it.isNaN() }?.coerceIn(0f, 1f)

    /** How long the task [index] is, in days. */
    fun daysOf(index: Int): Double = (ends[index] - starts[index]).toDouble() / MILLISECONDS / SECONDS_IN_A_DAY

    /** The rows of the chart, from the top down: a group's header over its tasks' rows, and the rows of tasks. */
    val rows: List<GanttRow> = rowsOf(tasks)

    /** The row each task stands in, counted from nought among [rows]. */
    val rowOf: List<Int> = IntArray(tasks.size).also { at ->
        rows.forEachIndexed { place, row -> if (!row.header) row.tasks.forEach { at[it] = place } }
    }.toList()

    /**
     * The lane each task stands in among those of its row, counted from nought: the tasks that share a row and whose
     * times overlap stand one under another, each in the first lane that is free when it starts. Two moments at one
     * moment overlap; a task that starts when another ends does not.
     */
    val laneOf: List<Int>

    /** How many lanes each of [rows] has: one, or as many as the tasks that share it need. */
    val lanes: List<Int>

    init {
        val lane = IntArray(tasks.size)
        lanes = rows.map { row -> if (row.header) 1 else laneTasks(row.tasks, lane) }
        laneOf = lane.toList()
    }

    /** Where each of [rows] starts, in lanes down from the top: the lanes of the rows above it; and last, all lanes. */
    val laneStarts: List<Int> = lanes.runningFold(0) { above, count -> above + count }

    /** The task each task follows, by the place in [tasks] of each: the arrows from one to the other. */
    val follows: List<Pair<Int, Int>> = tasks.indices.flatMap { index ->
        tasks[index].after.map { key -> places.getValue(key) to index }
    }
}

/**
 * Puts each of [members], the tasks of one row, in the first lane of it that is free when the task starts, into
 * [lane] by its place among the tasks, and says how many lanes they took.
 */
private fun GanttModel.laneTasks(
    members: List<Int>,
    lane: IntArray
): Int {
    // Where the last task of each lane ends, and whether it is a moment.
    val until = ArrayList<Long>()
    val moments = ArrayList<Boolean>()
    members.sortedBy { starts[it] }.forEach { task ->
        val start = starts[task]
        val free = until.indices.firstOrNull { at ->
            until[at] < start || (until[at] == start && !(moments[at] && isMoment(task)))
        }
        if (free == null) {
            until += ends[task]
            moments += isMoment(task)
        } else {
            until[free] = ends[task]
            moments[free] = isMoment(task)
        }
        lane[task] = free ?: until.lastIndex
    }
    return until.size.coerceAtLeast(1)
}

/**
 * A round of [tasks] each of which follows the next, the last following the first again, by their keys; or null
 * where none follows what follows it. The tasks that follow nothing, or only what is already counted, are counted
 * off one after another; any that are left wait on one another round a ring.
 */
private fun roundIn(tasks: List<GanttTask>): List<String>? {
    val waits = tasks.associate { it.key to it.after.toSet().size }.toMutableMap()
    val followers = tasks.flatMap { task -> task.after.toSet().map { it to task.key } }
        .groupBy({ it.first }, { it.second })
    val free = ArrayDeque(waits.filterValues { it == 0 }.keys)
    while (free.isNotEmpty()) {
        val key = free.removeFirst()
        waits.remove(key)
        followers[key].orEmpty().forEach { next ->
            val left = waits.getValue(next) - 1
            waits[next] = left
            if (left == 0) free += next
        }
    }
    if (waits.isEmpty()) return null
    // Each task left follows one that is left too: going back along them comes round to one already gone by.
    val after = tasks.associate { it.key to it.after }
    val path = mutableListOf(waits.keys.first())
    while (path.count { it == path.last() } < 2) path += after.getValue(path.last()).first { it in waits }
    return path.drop(path.indexOf(path.last()))
}

/**
 * A row of a Gantt chart.
 *
 * @property name What is written beside it: the group's name, the row's own, or its one task's.
 * @property tasks The tasks of it: those of the group a header sums up, or those that stand in the row.
 * @property header Whether it is the header of a group, whose bar runs from the earliest of its tasks to the latest.
 * @property grouped Whether it lies in a group, under its header.
 */
@Immutable
internal class GanttRow(
    val name: String,
    val tasks: List<Int>,
    val header: Boolean,
    val grouped: Boolean
)

/**
 * The rows [tasks] stand in, from the top down. A group's header comes in the place of its first task, and its
 * tasks' rows under it, in their order; the tasks that name the same row share it, in the place of the first of
 * them, among the tasks of their group or among those of none.
 */
private fun rowsOf(tasks: List<GanttTask>): List<GanttRow> {
    val rows = ArrayList<GanttRow>()
    val placed = HashSet<Int>()

    // The row of the task [index] among [members]: its own, or the one it shares with those that name its row.
    fun rowOf(
        index: Int,
        members: List<Int>,
        grouped: Boolean
    ) {
        val named = tasks[index].row
        val same = if (named == null) listOf(index) else members.filter { tasks[it].row == named }
        rows += GanttRow(named ?: tasks[index].name, same, header = false, grouped = grouped)
        placed += same
    }

    tasks.indices.forEach { index ->
        if (index in placed) return@forEach
        val group = tasks[index].group
        val members = tasks.indices.filter { tasks[it].group == group }
        if (group != null) rows += GanttRow(group, members, header = true, grouped = true)
        // A task of no group comes alone, with those that share its row; a group comes whole, under its header.
        val coming = if (group == null) listOf(index) else members
        coming.forEach { member -> if (member !in placed) rowOf(member, members, grouped = group != null) }
    }
    return rows
}

/**
 * How a Gantt chart writes its moments and its tasks.
 *
 * @property strings The theme's language: how a share of a hundred is written, and what today is called.
 * @property time How a moment is written.
 * @property unit The finest unit the chart's moments are told apart by: what a task's start and end are written
 *   down to.
 * @property names Whether the tasks' names are written beside their rows.
 * @property clock The clock the chart's moments are read by: what its days and its weekends are.
 */
@Stable
internal class GanttWords(
    val strings: PantrixStrings,
    val time: TimeWords,
    val unit: ChartTimeUnit,
    val names: Boolean,
    val clock: ChartClock
)

/**
 * What a Gantt chart is drawn from, once its tasks are counted and its words are known.
 *
 * @property model The tasks and when they are.
 * @property look The style, the colours and the tag.
 * @property words How its moments are written.
 * @property today The moment the chart is read at, where a line is drawn at it.
 * @property weekends Whether the weekends are shaded.
 * @property window The part of the chart's time in view, read as the chart is laid out: all of it, unless the
 *   chart is looked at closer.
 */
@Stable
internal class GanttParts(
    val model: GanttModel,
    override val look: ChartLook,
    val words: GanttWords,
    val today: Long?,
    val weekends: Boolean,
    val window: () -> ChartWindow = { WHOLE }
) : TileParts {
    override val indexes: List<Int> = model.tasks.indices.toList()

    /** The colour of the task [index]: its own, or the first of the chart's colours. */
    fun colorOf(index: Int): Color = look.paint.of(0, model.tasks[index].color)

    /** The colours of the tasks, in the order they first come: what a task's texture takes its turn among. */
    private val colors: List<Color> = model.tasks.map { it.color }.distinct()

    /** The texture of the task [index]: its own, or the turn of its colour where the chart draws patterns. */
    override fun patternOf(index: Int): ChartPattern {
        val task = model.tasks[index]
        return patternOf(colors.indexOf(task.color), task.pattern, look.patterns)
    }

    /**
     * When the task [index] is, as it is written: its start and its end with a dash between them, or its one
     * moment, and after it how much of it is done, where that is said.
     */
    fun textOf(index: Int): String {
        val start = words.time.place(model.starts[index], words.unit)
        val end = words.time.place(model.ends[index], words.unit)
        val whole = if (model.isMoment(index)) start else start + BETWEEN + end
        val done = model.doneOf(index)?.let { words.strings.percent(it) }
        return if (done == null) whole else "$whole ($done)"
    }

    /** The task [index] as it is handed to a tooltip and to a press: its length in days, and when it is. */
    override fun pointAt(index: Int): ChartPoint? {
        val task = model.tasks.getOrNull(index) ?: return null
        return ChartPoint(task.key, task.name, task.key, task.name, model.daysOf(index), textOf(index), colorOf(index))
    }

    /**
     * What the task [index] lies in, as the heading of its tooltip: its group, and the row it shares with other
     * tasks, called by its own name. Null for a task in neither: its name is in its row of the tooltip.
     */
    override fun headingOf(index: Int): String? = model.tasks.getOrNull(index)?.let { task ->
        listOfNotNull(task.group, task.row).joinToString(", ").ifEmpty { null }
    }

    override fun said(index: Int): String? = pointAt(index)?.let { point ->
        listOfNotNull(headingOf(index), point.name).joinToString(", ") + ": " + point.text
    }

    override fun reported(index: Int): String = model.tasks[index].key

    override fun selectionOf(index: Int): ChartSelection = ChartSelection(model.tasks[index].key)

    override fun indexOf(selection: ChartSelection?): Int = model.indexOf(selection?.x)

    override fun lay(
        size: IntSize,
        room: TileRoom
    ): TileGeometry = layTasks(size, room)
}

/** What stands between a task's start and its end as they are written: a dash, with room about it. */
private const val BETWEEN = " \u2013 "
