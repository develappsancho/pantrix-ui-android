package com.pantrixui.android.components.data.codeeditor

import androidx.compose.runtime.Immutable
import com.pantrixui.android.components.data.codeblock.CodeToken

/**
 * Reads the code of a language a line at a time and says what each run of a line is, for a code editor to colour
 * it by.
 *
 * A line is read from the state the line before it ended in: inside a comment of several lines, inside a string,
 * in a table of a file that has tables, whatever the language carries from one line to the next. The first line is
 * read from [initialState]. The editor keeps the state each line ended in, and reads a line again only when the line
 * changed or the state before it did: after an edit it reads on from the edited line until a line ends in the state
 * it ended in before, and keeps what follows as it was.
 *
 * States are told apart by `equals`: a state is a value, an enum, an object or a data class, and two states that read
 * the next line alike are equal. A state that holds more than the next line needs, a count of the lines read or the
 * text of the line, is never equal to the one before, and an edit is then read on to the text's end.
 *
 * The editor reads the lines away from the main thread, some thousands at a time from the first, and a line that
 * comes on the screen before its turn is read from [initialState] until its turn comes. [highlight] is called from
 * any thread, and keeps nothing from one call to the next: what one line hands the next is in the state.
 *
 * ```
 * object IniHighlighter : CodeHighlighter<Unit> {
 *     override val initialState = Unit
 *
 *     override fun highlight(line: String, state: Unit): CodeHighlight<Unit> {
 *         val tokens = when {
 *             line.startsWith(";") -> listOf(CodeToken(0, line.length, CodeTokenKind.Comment))
 *             line.startsWith("[") -> listOf(CodeToken(0, line.length, CodeTokenKind.Type))
 *             else -> listOf(CodeToken(0, line.indexOf('=').coerceAtLeast(0), CodeTokenKind.Property))
 *         }
 *         return CodeHighlight(tokens, state)
 *     }
 * }
 * ```
 *
 * @param S what one line hands the next.
 */
public interface CodeHighlighter<S : Any> {
    /** The state the first line is read from. */
    public val initialState: S

    /**
     * The runs of [line] that have a colour, and the state the line ends in.
     *
     * @param line the line, without the line feed that ends it, and whole however long it is.
     * @param state the state the line before ended in, or [initialState] for the first line.
     */
    public fun highlight(
        line: String,
        state: S
    ): CodeHighlight<S>
}

/**
 * What a [CodeHighlighter] read in a line: the runs that have a colour, and the state the line ends in.
 *
 * @property tokens The runs of the line that have a colour, placed by the line's own characters. Where two lie over
 *   the same characters the later one colours them.
 * @property state What the line hands the next.
 */
@Immutable
public data class CodeHighlight<S : Any>(
    public val tokens: List<CodeToken>,
    public val state: S
)
