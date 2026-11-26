package com.pantrixui.android.components.data.codeeditor

import androidx.compose.ui.text.TextRange
import com.pantrixui.android.components.data.common.TAB_SPACES

/**
 * The lines the selection is on: from the line of its start to the line of its end, but for a last line that it
 * only reaches the start of.
 */
internal fun CodeEditorState.selectedLines(): IntRange {
    val selection = selection
    val first = lineOf(selection.min)
    val last = lineOf(selection.max)
    return if (last > first && selection.max == lineStart(last)) first until last else first..last
}

/**
 * Indents by one step of [unit]: each line the selection is on where it spans lines, its empty ones left as they
 * are; else in place of the selection, as far as the next step of spaces where [unit] is spaces.
 */
internal fun CodeEditorState.indent(unit: String) {
    val selection = selection
    val lines = selectedLines()
    if (lineOf(selection.min) == lineOf(selection.max)) {
        val column = selection.min - lineStart(lines.first)
        val step = if (unit == TAB) unit else " ".repeat(unit.length - column % unit.length)
        replace(selection.min, selection.max, step)
        return
    }
    edit {
        for (line in lines.reversed()) {
            if (line(line).isNotEmpty()) replace(lineStart(line), lineStart(line), unit)
        }
    }
}

/**
 * Takes one step of indent out of each line the selection is on: a tab where a line starts with one, else its
 * spaces back to the step before, a step being as many spaces as [unit] holds or, where it is a tab, four.
 */
internal fun CodeEditorState.outdent(unit: String) {
    val step = if (unit == TAB) TAB_SPACES else unit.length
    edit {
        for (line in selectedLines().reversed()) {
            val text = line(line)
            val spaces = text.takeWhile { it == ' ' }.length
            val leading = when {
                text.startsWith(TAB) -> 1
                spaces % step == 0 -> minOf(step, spaces)
                else -> spaces % step
            }
            if (leading > 0) replace(lineStart(line), lineStart(line) + leading, "")
        }
    }
}

/** Moves the lines the selection is on a line up, or [down], and the selection with them. */
internal fun CodeEditorState.moveLines(down: Boolean) {
    val lines = selectedLines()
    val atTheEnd = if (down) lines.last == lineCount - 1 else lines.first == 0
    if (atTheEnd) return
    val selection = selection
    val document = document
    val block = document.substring(lineStart(lines.first), document.lineEnd(lines.last))
    edit {
        if (down) {
            val other = line(lines.last + 1)
            replace(lineStart(lines.first), document.lineEnd(lines.last + 1), "$other\n$block")
            this.selection = selection.shifted(other.length + 1)
        } else {
            val other = line(lines.first - 1)
            replace(lineStart(lines.first - 1), document.lineEnd(lines.last), "$block\n$other")
            this.selection = selection.shifted(-other.length - 1)
        }
    }
}

/**
 * Puts a copy of the lines the selection is on under them, and the selection on the copy; or, not [down], over
 * them, and the selection stays where it is in the text, on the copy.
 */
internal fun CodeEditorState.duplicateLines(down: Boolean) {
    val lines = selectedLines()
    val selection = selection
    val document = document
    val block = document.substring(lineStart(lines.first), document.lineEnd(lines.last))
    edit {
        if (down) {
            replace(document.lineEnd(lines.last), document.lineEnd(lines.last), "\n$block")
            this.selection = selection.shifted(block.length + 1)
        } else {
            replace(lineStart(lines.first), lineStart(lines.first), "$block\n")
            this.selection = selection
        }
    }
}

/**
 * Takes out the lines the selection is on, line feeds and all, and puts the caret on the line that comes up in
 * their place, at the column it was at where that line is long enough.
 */
internal fun CodeEditorState.deleteLines() {
    val lines = selectedLines()
    val column = selection.end - lineStart(lineOf(selection.end))
    val document = document
    val (from, to) = when {
        lines.last < lineCount - 1 -> lineStart(lines.first) to lineStart(lines.last + 1)
        lines.first > 0 -> document.lineEnd(lines.first - 1) to length
        else -> 0 to length
    }
    edit {
        replace(from, to, "")
        val under = minOf(lines.first, lineCount - 1)
        selection = TextRange(lineStart(under) + minOf(column, line(under).length))
    }
}

/** This range moved [by] characters along the text. */
private fun TextRange.shifted(by: Int): TextRange = TextRange(start + by, end + by)

/** A tab, as the step of indent. */
internal const val TAB = "\t"
