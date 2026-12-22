package com.pantrixui.android.components.data.diffview

import androidx.compose.runtime.Immutable

/** Which of a line's two sides a row of one column shows. */
internal enum class DiffSide {
    /** Both: an unchanged line, shown once. */
    Both,

    /** The line of the text before. */
    Before,

    /** The line of the text after. */
    After
}

/** One row of a view's list. */
@Immutable
internal sealed interface DiffRow {
    /** What names the row among the others, as long as the lines are the same: a list's key. */
    val key: String

    /**
     * A line of the comparison, or one side of it.
     *
     * @property at The line's place among the comparison's lines.
     * @property side Which of it the row shows: both sides, side by side or once, or one of them in one column.
     * @property change The place among the changes of the change the line belongs to, or null for an unchanged line.
     */
    class Line(
        val at: Int,
        val line: DiffLine,
        val side: DiffSide,
        val change: Int?
    ) : DiffRow {
        override val key: String get() = "$at$side"
    }

    /**
     * Unchanged lines folded into one row, which a press opens.
     *
     * @property from The place among the comparison's lines of the first line it holds.
     * @property count How many lines it holds.
     */
    class Fold(
        val from: Int,
        val count: Int
    ) : DiffRow {
        override val key: String get() = "fold$from"
    }
}

/**
 * The rows a view shows of these lines: the unchanged lines that stand further than [context] from every change and
 * every marked line folded into one row each run, unless the run's first line is in [opened], or [context] is null;
 * and in one column, [unified], each change's lines of the text before first and then its lines of the text after.
 *
 * A marked line is never folded: it stands with [context] lines before and after it, as a change does. A run that
 * would fold no more than one line is shown: a row that says one line is folded takes the line's room.
 */
internal fun List<DiffLine>.rows(
    context: Int?,
    opened: Set<Int>,
    unified: Boolean
): List<DiffRow> {
    val rows = ArrayList<DiffRow>(size)
    var at = 0
    var change = 0
    while (at < size) {
        val start = at
        if (this[at].kind == DiffKind.Unchanged) {
            while (at < size && this[at].kind == DiffKind.Unchanged) at++
            unchangedRun(start, at, context, opened, rows)
        } else {
            while (at < size && this[at].kind != DiffKind.Unchanged) at++
            changeRun(start, at, change++, unified, rows)
        }
    }
    return rows
}

/**
 * The rows of the unchanged lines from [start] to [end]: each marked line, and between them, and between them and the
 * changes, those near either and the rest folded where they fold.
 */
private fun List<DiffLine>.unchangedRun(
    start: Int,
    end: Int,
    context: Int?,
    opened: Set<Int>,
    rows: MutableList<DiffRow>
) {
    var from = start
    for (at in start until end) {
        if (this[at].marked) {
            foldedRun(from, at, context, opened, rows)
            rows += DiffRow.Line(at, this[at], DiffSide.Both, null)
            from = at + 1
        }
    }
    foldedRun(from, end, context, opened, rows)
}

/**
 * The rows of the unchanged lines from [start] to [end], none of them marked: those near what stands before and after
 * them, a change or a marked line, and the rest folded where they fold.
 */
private fun List<DiffLine>.foldedRun(
    start: Int,
    end: Int,
    context: Int?,
    opened: Set<Int>,
    rows: MutableList<DiffRow>
) {
    val keep = context?.coerceAtLeast(0)
    // Near what stands before it and after it: a run at the comparison's start or end has nothing there.
    val head = if (keep == null || start == 0) 0 else keep
    val tail = if (keep == null || end == size) 0 else keep
    val folded = (end - start) - head - tail
    val folds = keep != null && folded > 1 && start + head !in opened
    val unchanged = { at: Int -> rows += DiffRow.Line(at, this[at], DiffSide.Both, null) }
    if (folds) {
        for (at in start until start + head) unchanged(at)
        rows += DiffRow.Fold(start + head, folded)
        for (at in end - tail until end) unchanged(at)
    } else {
        for (at in start until end) unchanged(at)
    }
}

/**
 * The rows of the change from [start] to [end], the [change]th: a row to a line side by side, and in one column the
 * lines of the text before and then those of the text after.
 */
private fun List<DiffLine>.changeRun(
    start: Int,
    end: Int,
    change: Int,
    unified: Boolean,
    rows: MutableList<DiffRow>
) {
    val run = start until end
    if (!unified) {
        for (at in run) rows += DiffRow.Line(at, this[at], DiffSide.Both, change)
    } else {
        run.filter { this[it].before != null }.forEach { rows += DiffRow.Line(it, this[it], DiffSide.Before, change) }
        run.filter { this[it].after != null }.forEach { rows += DiffRow.Line(it, this[it], DiffSide.After, change) }
    }
}

/** For each change, the places among these rows of the rows it is drawn on. */
internal fun List<DiffRow>.rowsOfChanges(count: Int): List<IntRange> {
    val first = IntArray(count) { -1 }
    val last = IntArray(count) { -1 }
    forEachIndexed { at, row ->
        val change = (row as? DiffRow.Line)?.change ?: return@forEachIndexed
        if (first[change] < 0) first[change] = at
        last[change] = at
    }
    return List(count) { first[it]..last[it] }
}
