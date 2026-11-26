package com.pantrixui.android.components.data.codeeditor

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextRange

/**
 * What is looked for in a code editor's text: [text], as it is written or as a regular expression, within a line.
 *
 * A match never runs over the end of a line, and a match of no characters is passed over.
 *
 * ```
 * val search = CodeSearch("\"name\":\\s*\"(\\w+)\"", regex = true)
 * state.findNext(search)
 * state.replaceAll(search, replacement = "\"name\": \"$1-copy\"")
 * ```
 *
 * @property text What is looked for. Nothing is found for an empty one.
 * @property matchCase Whether a capital matches only a capital, and a small letter only a small one.
 * @property wholeWord Whether a match stands only where no letter, digit or underscore is beside it.
 * @property regex Whether [text] is a regular expression, read as Java's regular expressions read it.
 */
@Immutable
public data class CodeSearch(
    public val text: String = "",
    public val matchCase: Boolean = false,
    public val wholeWord: Boolean = false,
    public val regex: Boolean = false
) {
    /** Whether [text] can be looked for: it is not a regular expression, or it is one that can be read. */
    public val isValid: Boolean
        get() = !regex || runCatching { Regex(text) }.isSuccess
}

/**
 * Selects the first match of [search] after the selection, or the last one before it where the search goes
 * [backwards], going on from the other end of the text where there is none, and returns it. Nothing is selected, and
 * nothing returned, where the text has no match or [search] cannot be looked for.
 */
public fun CodeEditorState.findNext(
    search: CodeSearch,
    backwards: Boolean = false
): TextRange? {
    val finder = search.finder() ?: return null
    val found = if (backwards) finder.before(document, selection.min) else finder.after(document, selection.max)
    found?.let { selection = it }
    return found
}

/** The matches of [search] in the text, in their order, as many as [limit] at most. */
public fun CodeEditorState.findAll(
    search: CodeSearch,
    limit: Int = Int.MAX_VALUE
): List<TextRange> {
    val finder = search.finder() ?: return emptyList()
    val found = ArrayList<TextRange>()
    finder.each(document) { _, start, end ->
        found += TextRange(start, end)
        found.size < limit
    }
    return found
}

/**
 * Puts [replacement] in place of the selection where it is a match of [search], and selects the next match; selects
 * the next match alone where the selection is none. Returns the match selected, or nothing where there is none.
 *
 * In a regular expression's [replacement], `$1` stands for what its first group matched, `$0` for the whole match,
 * and `$$` for a dollar sign.
 */
public fun CodeEditorState.replaceNext(
    search: CodeSearch,
    replacement: String
): TextRange? {
    val finder = search.finder() ?: return null
    val selected = selection
    val line = lineOf(selected.min)
    val start = lineStart(line)
    val match = finder.at(line(line), selected.min - start)
    if (match != null && !selected.collapsed && selected.max == start + match.end) {
        replace(selected.min, selected.max, match.replacedBy(replacement))
    }
    return findNext(search)
}

/**
 * Puts [replacement] in place of every match of [search], as one step of the history, and returns how many were
 * replaced. In a regular expression's [replacement], `$1` stands for what its first group matched, as in
 * [replaceNext].
 */
public fun CodeEditorState.replaceAll(
    search: CodeSearch,
    replacement: String
): Int {
    val finder = search.finder() ?: return 0
    val document = document
    val lines = ArrayList<Int>()
    finder.each(document) { line, _, _ ->
        if (lines.lastOrNull() != line) lines += line
        true
    }
    var count = 0
    edit {
        // A run of lines near one another is written again at once, from the last run to the first, so that a text of
        // many matches is not rebuilt a line at a time.
        for (run in lines.inRuns().asReversed()) {
            val from = document.lineStart(run.first)
            val to = document.lineEnd(run.last)
            val written = (run.first..run.last).joinToString("\n") { index ->
                val (text, replaced) = finder.replaceIn(document.line(index), replacement)
                count += replaced
                text
            }
            replace(from, to, written)
        }
    }
    return count
}

/** What looks for a [CodeSearch] a line at a time, or nothing where it finds nothing. */
internal fun CodeSearch.finder(): Finder? = if (text.isEmpty() || !isValid) null else Finder(this)

/**
 * Looks for a search's matches a line at a time.
 *
 * @property search What is looked for: a text that is not empty, or a regular expression that can be read.
 */
internal class Finder(private val search: CodeSearch) {
    private val pattern: Regex? = if (search.regex) {
        Regex(search.text, if (search.matchCase) emptySet() else setOf(RegexOption.IGNORE_CASE))
    } else {
        null
    }

    /** The first match in [line] that starts at [from] or after it, or nothing. */
    fun next(
        line: String,
        from: Int
    ): Found? {
        var at = from
        var found: Found? = null
        while (found == null && at <= line.length) {
            val raw = raw(line, at) ?: break
            if (raw.end > raw.start && (!search.wholeWord || line.isWordAt(raw.start, raw.end))) found = raw
            at = raw.start + 1
        }
        return found
    }

    /** The match in [line] that starts at [column], or nothing. */
    fun at(
        line: String,
        column: Int
    ): Found? = next(line, column)?.takeIf { it.start == column }

    /** Every match in [document], in order, with the line it is on, handed to [take] until it says to stop. */
    fun each(
        document: CodeDocument,
        take: (line: Int, start: Int, end: Int) -> Boolean
    ) {
        var going = true
        var index = 0
        while (going && index < document.lineCount) {
            val text = document.line(index)
            val start = document.lineStart(index)
            var found = next(text, 0)
            while (going && found != null) {
                going = take(index, start + found.start, start + found.end)
                found = next(text, found.end)
            }
            index++
        }
    }

    /** Every match on the line at [index] of [document], in order, handed to [take]. */
    fun eachOn(
        document: CodeDocument,
        index: Int,
        take: (start: Int, end: Int) -> Unit
    ) {
        val text = document.line(index)
        val start = document.lineStart(index)
        var found = next(text, 0)
        while (found != null) {
            take(start + found.start, start + found.end)
            found = next(text, found.end)
        }
    }

    /** The first match that starts at [from] or after it, going on from the text's start where there is none. */
    fun after(
        document: CodeDocument,
        from: Int
    ): TextRange? {
        val first = document.lineOf(from)
        val count = document.lineCount
        for (step in 0..count) {
            val index = (first + step) % count
            val start = document.lineStart(index)
            val line = document.line(index)
            // The line the search starts on is read from the caret on, and once more at the end up to the caret.
            val found = when (step) {
                0 -> next(line, from - start)
                count -> next(line, 0)?.takeIf { it.start < from - start }
                else -> next(line, 0)
            }
            if (found != null) return TextRange(start + found.start, start + found.end)
        }
        return null
    }

    /** The last match that ends at [to] or before it, going on from the text's end where there is none. */
    fun before(
        document: CodeDocument,
        to: Int
    ): TextRange? {
        val first = document.lineOf(to)
        for (step in 0..document.lineCount) {
            val index = (first - step).mod(document.lineCount)
            val start = document.lineStart(index)
            val limit = if (step == 0) to - start else Int.MAX_VALUE
            val found = lastIn(document.line(index), limit)
            if (found != null) return TextRange(start + found.start, start + found.end)
        }
        return null
    }

    /** [line] with every match in it replaced by [replacement], and how many there were. */
    fun replaceIn(
        line: String,
        replacement: String
    ): Pair<String, Int> {
        var count = 0
        val written = StringBuilder()
        var copied = 0
        var found = next(line, 0)
        while (found != null) {
            written.append(line, copied, found.start).append(found.replacedBy(replacement))
            copied = found.end
            count++
            found = next(line, found.end)
        }
        written.append(line, copied, line.length)
        return written.toString() to count
    }

    /** The last match in [line] that ends at [limit] or before it. */
    private fun lastIn(
        line: String,
        limit: Int
    ): Found? {
        var last: Found? = null
        var found = next(line, 0)
        while (found != null && found.end <= limit) {
            last = found
            found = next(line, found.end)
        }
        return last
    }

    /** The first run of [line] at [from] or after it that the text or the expression matches, whole word or not. */
    private fun raw(
        line: String,
        from: Int
    ): Found? = if (pattern != null) {
        pattern.find(line, from)?.let { Found(it.range.first, it.range.last + 1, it) }
    } else {
        line.indexOf(search.text, from, ignoreCase = !search.matchCase)
            .takeIf { it >= 0 }
            ?.let { Found(it, it + search.text.length, null) }
    }
}

/**
 * A match in a line: from [start] up to [end], and what the regular expression found there, where it is one.
 */
internal class Found(
    val start: Int,
    val end: Int,
    private val result: MatchResult?
) {
    /** What is put in place of this match for [replacement]: as it is, or with a regular expression's groups in it. */
    fun replacedBy(replacement: String): String {
        val groups = result?.groupValues ?: return replacement
        val written = StringBuilder()
        var at = 0
        while (at < replacement.length) {
            val character = replacement[at]
            val next = replacement.getOrNull(at + 1)
            when {
                character == '$' && next == '$' -> {
                    written.append('$')
                    at += 2
                }

                character == '$' && next != null && next.isDigit() && next.digitToInt() < groups.size -> {
                    written.append(groups[next.digitToInt()])
                    at += 2
                }

                else -> {
                    written.append(character)
                    at++
                }
            }
        }
        return written.toString()
    }
}

/** Whether no letter, digit or underscore stands just before [start] or at [end] of this line. */
private fun String.isWordAt(
    start: Int,
    end: Int
): Boolean = getOrNull(start - 1)?.isWordPart() != true && getOrNull(end)?.isWordPart() != true

private fun Char.isWordPart(): Boolean = isLetterOrDigit() || this == '_'

/** These lines, in order, as runs of lines no further than a few hundred apart from first to last. */
private fun List<Int>.inRuns(): List<IntRange> {
    val runs = ArrayList<IntRange>()
    var first = -1
    var last = -1
    for (line in this) {
        if (first >= 0 && line - first < RUN_LINES) {
            last = line
        } else {
            if (first >= 0) runs += first..last
            first = line
            last = line
        }
    }
    if (first >= 0) runs += first..last
    return runs
}

/** How many lines at most a run of matched lines spans, written again at once by a replace of every match. */
private const val RUN_LINES = 256
