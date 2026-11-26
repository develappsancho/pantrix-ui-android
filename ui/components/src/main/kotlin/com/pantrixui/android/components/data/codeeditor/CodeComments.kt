package com.pantrixui.android.components.data.codeeditor

/**
 * Comments the lines the selection is on out, or, where they all are, in again: with the language's line comment
 * before each, at the column of the least indented, or with its comment that closes round them all.
 */
internal fun CodeEditorState.toggleComment(syntax: CodeSyntax) {
    val line = syntax.lineComment
    val open = syntax.blockCommentStart
    val close = syntax.blockCommentEnd
    when {
        line != null -> toggleLineComment(line)
        open != null && close != null -> toggleBlockComment(open, close)
    }
}

/** Puts [prefix] and a space before the lines the selection is on that hold more than spaces, or takes them out. */
private fun CodeEditorState.toggleLineComment(prefix: String) {
    val lines = selectedLines()
    val written = lines.filter { line(it).isNotBlank() }.ifEmpty { lines.toList() }
    val commented = written.all { line(it).trimStart().startsWith(prefix) }
    val column = written.minOf { line(it).leadingSpaces() }
    edit {
        for (index in written.asReversed()) {
            val text = line(index)
            val start = lineStart(index)
            if (commented) {
                val at = text.leadingSpaces()
                val space = if (text.getOrNull(at + prefix.length) == ' ') 1 else 0
                replace(start + at, start + at + prefix.length + space, "")
            } else {
                replace(start + column, start + column, "$prefix ")
            }
        }
    }
}

/**
 * Puts [open] before what the lines the selection is on hold and [close] after it, each a space away, or takes
 * them out where that already starts and ends with them.
 */
private fun CodeEditorState.toggleBlockComment(
    open: String,
    close: String
) {
    val lines = selectedLines()
    val document = document
    val from = lineStart(lines.first) + line(lines.first).leadingSpaces()
    val to = document.lineEnd(lines.last) - line(lines.last).let { it.length - it.trimEnd().length }
    val inner = if (to > from) document.substring(from, to) else ""
    val commented = inner.length >= open.length + close.length && inner.startsWith(open) && inner.endsWith(close)
    edit {
        if (commented) {
            val body = inner.substring(open.length, inner.length - close.length)
            val trailing = if (body.endsWith(' ')) 1 else 0
            val leading = if (body.length > trailing && body.startsWith(' ')) 1 else 0
            replace(to - close.length - trailing, to, "")
            replace(from, from + open.length + leading, "")
        } else {
            replace(to.coerceAtLeast(from), to.coerceAtLeast(from), " $close")
            replace(from, from, "$open ")
        }
    }
}

/** How many spaces and tabs this line starts with. */
private fun String.leadingSpaces(): Int = length - trimStart(' ', '\t').length
