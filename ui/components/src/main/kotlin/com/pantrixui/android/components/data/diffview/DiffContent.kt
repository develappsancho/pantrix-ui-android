package com.pantrixui.android.components.data.diffview

import androidx.compose.runtime.Immutable
import com.pantrixui.android.components.data.codeblock.CodeToken
import com.pantrixui.android.components.data.codeeditor.CodeHighlighter

/**
 * A comparison as a view draws it: its lines, the tokens a highlighter gave each side of each, and its changes.
 *
 * @property before For each line, the tokens of its side of the text before; none where it has no such side.
 * @property after For each line, the tokens of its side of the text after.
 */
@Immutable
internal class DiffContent(
    val lines: List<DiffLine>,
    val before: List<List<CodeToken>>,
    val after: List<List<CodeToken>>
) {
    /** The changes: each run of lines that are not unchanged. */
    val changes: List<DiffChange> = lines.changes()

    /** The widest number either text gives a line: what the room of the numbers is measured by. */
    val lastNumber: Int = lines.maxOfOrNull { maxOf(it.beforeNumber ?: 0, it.afterNumber ?: 0) } ?: 0

    companion object {
        /**
         * The comparison of [lines], each text's lines read by [highlighter] in their order: the text before's on the
         * lines that have a side of it, and the text after's.
         */
        fun of(
            lines: List<DiffLine>,
            highlighter: CodeHighlighter<*>?
        ): DiffContent {
            @Suppress("UNCHECKED_CAST") // A highlighter reads and hands on only the states it made itself.
            val reader = highlighter as CodeHighlighter<Any>?
            return DiffContent(
                lines = lines,
                before = reader?.tokensOf(lines.map { it.before }) ?: List(lines.size) { emptyList() },
                after = reader?.tokensOf(lines.map { it.after }) ?: List(lines.size) { emptyList() }
            )
        }
    }
}

/**
 * The tokens of these lines, read one after another as a text's lines are, each from the state the one before it
 * ended in; a null line is passed over, and has none.
 */
private fun CodeHighlighter<Any>.tokensOf(lines: List<String?>): List<List<CodeToken>> {
    var state = initialState
    return lines.map { line ->
        if (line == null) {
            emptyList()
        } else {
            val read = highlight(line, state)
            state = read.state
            read.tokens
        }
    }
}
