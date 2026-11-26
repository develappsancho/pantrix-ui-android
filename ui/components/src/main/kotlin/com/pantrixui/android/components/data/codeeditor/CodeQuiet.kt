package com.pantrixui.android.components.data.codeeditor

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.snapshots.Snapshot
import com.pantrixui.android.components.data.codeblock.CodeToken
import com.pantrixui.android.components.data.codeblock.CodeTokenKind

/**
 * What tells the places in an editor's text that are in a string or a comment, where a bracket or a quote is not
 * closed and not paired: the runs the highlighter finds there, read as the lines are now and not again when the
 * reading in the background gets further.
 */
@Immutable
internal class CodeQuiet(
    private val syntax: CodeSyntax,
    private val highlights: CodeHighlights<Any>?
) {
    /** Whether the character at [place] is in a string or a comment. */
    fun at(
        document: CodeDocument,
        place: Int
    ): Boolean = runs(document, place) { column, token, _ -> column >= token.start && column < token.end }

    /**
     * Whether a caret at [place] is in a string or a comment: between two of its characters, or after the last of
     * one that runs to the line's end without being closed.
     */
    fun inside(
        document: CodeDocument,
        place: Int
    ): Boolean = runs(document, place) { column, token, text ->
        column > token.start && (column < token.end || (column == token.end && !token.closedIn(text, syntax)))
    }

    /** The columns of the strings and the comments of the line at [line], whose text is [text]. */
    fun runsOn(
        line: Int,
        text: String
    ): List<IntRange> = tokensOn(line, text).map { it.start until it.end }

    /** Whether one of the string and comment runs of the line [place] is on holds it, as [holds] says. */
    private fun runs(
        document: CodeDocument,
        place: Int,
        holds: (column: Int, token: CodeToken, text: String) -> Boolean
    ): Boolean {
        if (highlights == null || place !in 0..document.length) return false
        val line = document.lineOf(place)
        val column = place - document.lineStart(line)
        val text = document.line(line)
        return column < LONG_LINE && tokensOn(line, text.take(LONG_LINE)).any { holds(column, it, text) }
    }

    /** The strings and the comments of the line at [line], as the highlighter reads it now. */
    private fun tokensOn(
        line: Int,
        text: String
    ): List<CodeToken> {
        val highlights = highlights ?: return emptyList()
        return Snapshot.withoutReadObservation { highlights.tokensOf(line, text) }.filter { it.kind in QUIET }
    }
}

/**
 * Whether this run of [text] is closed where it ends: a string that ends with the quote it opens with, a comment that
 * ends with what closes one in [syntax]. A run that ends before the line does is closed.
 */
private fun CodeToken.closedIn(
    text: String,
    syntax: CodeSyntax
): Boolean {
    val run = text.substring(start, end)
    val closer = syntax.blockCommentEnd
    val lineComment = syntax.lineComment?.let(run::startsWith) == true
    val quoted = run.length >= 2 && run.first() in syntax.quotes && run.last() == run.first()
    return when {
        end < text.length -> true
        kind == CodeTokenKind.StringLiteral -> quoted
        else -> closer != null && run.endsWith(closer) && !lineComment
    }
}

/** The kinds of token in which nothing is closed or paired. */
private val QUIET = setOf(CodeTokenKind.StringLiteral, CodeTokenKind.Comment)
