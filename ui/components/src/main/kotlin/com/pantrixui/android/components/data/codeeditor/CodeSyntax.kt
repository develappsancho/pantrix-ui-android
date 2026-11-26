package com.pantrixui.android.components.data.codeeditor

import androidx.compose.runtime.Immutable

/**
 * What a [PantrixCodeEditor] knows of the language it shows, for the help it gives while the code is written: the
 * brackets that open and close, the quotes a string stands between, and how a comment is written.
 *
 * A bracket or a quote that is typed is closed at once where what follows the caret is a space, the line's end or a
 * closing bracket, and a closing one the editor put in is typed over. Typed over a selection, the two go round it. A
 * line feed typed after an opening bracket indents the new line one step more than the line it was typed in, and
 * puts the closing bracket that followed the caret on a line of its own. The caret by a bracket marks the one it
 * pairs with, and Ctrl+Shift+\ goes there.
 *
 * Ctrl+/ comments the selection's lines out, or in again: with [lineComment] before each, or, where the language has
 * only comments that close, as XML has, with [blockCommentStart] before the first and [blockCommentEnd] after the
 * last.
 *
 * A bracket or a quote in a string or a comment, as the editor's highlighter reads them, is not closed and not paired.
 *
 * ```
 * val jsonc = CodeSyntax(lineComment = "//")
 * val yaml = CodeSyntax(lineComment = "#")
 * val xml = CodeSyntax(brackets = "", blockCommentStart = "<!--", blockCommentEnd = "-->")
 * ```
 *
 * @property brackets The language's brackets, each opening one followed by the one that closes it: round, square and
 *   curly ones by default.
 * @property quotes The characters a string stands between, each closing what it opens: double and single quotes by
 *   default. One typed after a letter or a digit, as an apostrophe is, is not closed.
 * @property lineComment What starts a comment that runs to the line's end, or nothing where the language has none.
 * @property blockCommentStart What opens a comment that is closed, or nothing: given with [blockCommentEnd].
 * @property blockCommentEnd What closes a comment that [blockCommentStart] opened.
 * @throws IllegalArgumentException when [brackets] holds an opening bracket without its closing one, or only one of
 *   [blockCommentStart] and [blockCommentEnd] is given.
 */
@Immutable
public data class CodeSyntax(
    public val brackets: String = "()[]{}",
    public val quotes: String = "\"'",
    public val lineComment: String? = null,
    public val blockCommentStart: String? = null,
    public val blockCommentEnd: String? = null
) {
    init {
        require(brackets.length % 2 == 0) { "Each opening bracket in \"$brackets\" is followed by its closing one." }
        require((blockCommentStart == null) == (blockCommentEnd == null)) {
            "A comment that is opened is closed: give blockCommentStart and blockCommentEnd together."
        }
    }

    /** The bracket that closes [open], or nothing where it opens none. */
    internal fun closerOf(open: Char): Char? {
        val at = brackets.indexOf(open)
        return if (at >= 0 && at % 2 == 0) brackets[at + 1] else null
    }

    /** The bracket that [close] closes, or nothing where it closes none. */
    internal fun openerOf(close: Char): Char? {
        val at = brackets.lastIndexOf(close)
        return if (at >= 0 && at % 2 == 1) brackets[at - 1] else null
    }

    /** What closes [open]: its closing bracket, the quote itself, or nothing where it opens nothing. */
    internal fun closingOf(open: Char): Char? = closerOf(open) ?: open.takeIf { it in quotes }

    /** Whether the language has a way of writing a comment. */
    internal val comments: Boolean get() = lineComment != null || blockCommentStart != null
}
