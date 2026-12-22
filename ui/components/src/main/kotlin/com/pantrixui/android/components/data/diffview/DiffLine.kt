package com.pantrixui.android.components.data.diffview

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextRange
import com.pantrixui.android.components.data.codeblock.CodeMark

/** What a [DiffLine] is in the comparison of two texts. */
public enum class DiffKind {
    /** The line is in both texts, as it is. */
    Unchanged,

    /** The line is in the text before alone: the text after took it out. */
    Removed,

    /** The line is in the text after alone: it was put in. */
    Added,

    /** A line of the text before that the text after wrote otherwise: the two stand side by side. */
    Changed
}

/**
 * One line of a comparison of two texts, as a [PantrixDiffView] shows it: on one row, the line of the text before and
 * the line of the text after that stands for it, or only one of them.
 *
 * Each side can carry what is said about it, as a line of a code block does: a finding a review reports on a line a
 * change put in, the line a reader was sent to. An app marks the lines [diffLines] gives it with [copy].
 *
 * ```
 * // What an app's own comparison found, as a view's lines.
 * DiffLine(DiffKind.Changed, before = "\"total\": 1", after = "\"total\": 2", beforeNumber = 4, afterNumber = 4)
 * // A finding on the line the text after has at 22.
 * line.copy(afterMark = CodeMark(CodeTone.Danger, message = "This trusts every certificate.", source = "lint"))
 * ```
 *
 * @property kind What the line is: in both texts, taken out, put in, or written otherwise.
 * @property before The line as the text before writes it, without its line feed: null for a line that was put in.
 * @property after The line as the text after writes it: null for a line that was taken out.
 * @property beforeNumber The line's number in the text before, from one: null where [before] is.
 * @property afterNumber The line's number in the text after: null where [after] is.
 * @property beforeMarks The stretches of [before] that the text after does not have, the changed words of a
 *   [DiffKind.Changed] line: each by the characters it starts at and ends before. None by default.
 * @property afterMarks The stretches of [after] that the text before does not have.
 * @property beforeMark What is said about [before]: drawn as a code block draws a line's mark, a bar down the side's
 *   start and the mark's message and its actions under the line, and on an unchanged line its band behind it too. A
 *   line that was taken out or put in keeps its side's fill. A marked line is never folded away. Nothing by default.
 * @property afterMark What is said about [after]. In one column an unchanged line is shown once, with its [afterMark],
 *   or its [beforeMark] where it has no other.
 */
@Immutable
@Suppress("LongParameterList") // A line of each text, with its number, its changed words and its mark.
public class DiffLine(
    public val kind: DiffKind,
    public val before: String?,
    public val after: String?,
    public val beforeNumber: Int? = null,
    public val afterNumber: Int? = null,
    public val beforeMarks: List<TextRange> = emptyList(),
    public val afterMarks: List<TextRange> = emptyList(),
    public val beforeMark: CodeMark? = null,
    public val afterMark: CodeMark? = null
) {
    /**
     * This line with what is given in place of its own: each of [kind], [before], [after], [beforeNumber],
     * [afterNumber], [beforeMarks], [afterMarks], [beforeMark] and [afterMark] is this line's unless it is given. An
     * app marks the lines of a comparison with it.
     *
     * @return the line.
     */
    @Suppress("LongParameterList") // Each of the line's properties, as a data class's copy takes them.
    public fun copy(
        kind: DiffKind = this.kind,
        before: String? = this.before,
        after: String? = this.after,
        beforeNumber: Int? = this.beforeNumber,
        afterNumber: Int? = this.afterNumber,
        beforeMarks: List<TextRange> = this.beforeMarks,
        afterMarks: List<TextRange> = this.afterMarks,
        beforeMark: CodeMark? = this.beforeMark,
        afterMark: CodeMark? = this.afterMark
    ): DiffLine =
        DiffLine(kind, before, after, beforeNumber, afterNumber, beforeMarks, afterMarks, beforeMark, afterMark)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is DiffLine && kind == other.kind && before == other.before && after == other.after &&
            beforeNumber == other.beforeNumber && afterNumber == other.afterNumber &&
            beforeMarks == other.beforeMarks && afterMarks == other.afterMarks &&
            beforeMark == other.beforeMark && afterMark == other.afterMark
    }

    override fun hashCode(): Int =
        listOf(kind, before, after, beforeNumber, afterNumber, beforeMarks, afterMarks, beforeMark, afterMark)
            .hashCode()

    override fun toString(): String =
        "DiffLine(kind=$kind, before=$before, after=$after, beforeNumber=$beforeNumber, afterNumber=$afterNumber, " +
            "beforeMarks=$beforeMarks, afterMarks=$afterMarks, beforeMark=$beforeMark, afterMark=$afterMark)"
}

/** Whether something is said about either side of this line: it is never folded away. */
internal val DiffLine.marked: Boolean get() = beforeMark != null || afterMark != null

/**
 * One change of a comparison: the lines that stand together between two runs of unchanged ones, which a
 * [DiffViewState] scrolls to and shows.
 *
 * @property firstLine The place of the change's first line among the comparison's [DiffLine]s.
 * @property lineCount How many of those lines the change takes: one for each row of a view that shows the two texts
 *   side by side.
 * @property beforeLines The numbers of the lines of the text before that the change takes out or writes otherwise,
 *   from one. Where it takes none, an empty range that starts at the line it comes after: `5..4` for a change that
 *   puts lines in after the fourth.
 * @property afterLines The numbers of the lines of the text after that the change puts in or writes otherwise; an
 *   empty range where it puts none.
 */
@Immutable
public class DiffChange(
    public val firstLine: Int,
    public val lineCount: Int,
    public val beforeLines: IntRange,
    public val afterLines: IntRange
) {
    /** How many lines of the text before the change takes out, those it writes otherwise among them. */
    public val removed: Int get() = beforeLines.count()

    /** How many lines of the text after the change puts in, those it writes otherwise among them. */
    public val added: Int get() = afterLines.count()

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is DiffChange && firstLine == other.firstLine && lineCount == other.lineCount &&
            beforeLines == other.beforeLines && afterLines == other.afterLines
    }

    override fun hashCode(): Int = listOf(firstLine, lineCount, beforeLines, afterLines).hashCode()

    override fun toString(): String =
        "DiffChange(firstLine=$firstLine, lineCount=$lineCount, beforeLines=$beforeLines, afterLines=$afterLines)"
}

/**
 * The lines of [before] and [after] compared one with another: the shortest edit that makes the one the other, a line
 * at a time, as the [DiffLine]s a [PantrixDiffView] shows.
 *
 * The lines that stand between two runs of unchanged ones are a change. Of the lines it takes out and puts in, the
 * ones most alike stand side by side as [DiffKind.Changed] lines, the words that differ marked in each; between those
 * the rest stand side by side from the first, and what one side has more of stands alone, [DiffKind.Removed] or
 * [DiffKind.Added].
 *
 * The edit is Myers'. Its time grows with the length of the texts times how much they differ: two texts of thousands
 * of lines that differ by a few are compared at once, and two that differ in every line take longer. The view that is
 * given two long texts compares them away from the main thread; a screen that compares in its own place, as a model,
 * gives the view what this returns.
 *
 * ```
 * val lines = withContext(Dispatchers.Default) { diffLines(saved, edited) }
 * ```
 *
 * @param before the text before, a line to each line feed; a carriage return before one is no part of the line, and a
 *   line feed at the text's end starts no line after it.
 * @param after the text after.
 * @param ignoreWhitespace whether two lines that differ only in their spaces are the same: at their ends, and in how
 *   many stand together between their words. Each is shown as it is written all the same, and a changed line marks no
 *   space.
 * @return the lines, in the order the texts have them.
 */
public fun diffLines(
    before: String,
    after: String,
    ignoreWhitespace: Boolean = false
): List<DiffLine> {
    val a = before.splitLines()
    val b = after.splitLines()
    val compared = if (ignoreWhitespace) Pair(a.map { it.squeezed() }, b.map { it.squeezed() }) else Pair(a, b)
    val (aIds, bIds) = ids(compared.first, compared.second)
    val kept = KeptItems(aIds, bIds)
    return LineWriter(a, b, kept, ignoreWhitespace).lines
}

/** The changes among these lines: each run of lines that are not [DiffKind.Unchanged]. */
internal fun List<DiffLine>.changes(): List<DiffChange> {
    val found = ArrayList<DiffChange>()
    var at = 0
    // The line each side has come to: what a change that takes none of one side comes after.
    var beforeLine = 0
    var afterLine = 0
    while (at < size) {
        if (this[at].kind == DiffKind.Unchanged) {
            beforeLine = this[at].beforeNumber ?: beforeLine
            afterLine = this[at].afterNumber ?: afterLine
            at++
        } else {
            val first = at
            while (at < size && this[at].kind != DiffKind.Unchanged) at++
            val run = subList(first, at)
            val befores = run.mapNotNull { it.beforeNumber }
            val afters = run.mapNotNull { it.afterNumber }
            found += DiffChange(
                firstLine = first,
                lineCount = at - first,
                beforeLines = befores.rangeAfter(beforeLine),
                afterLines = afters.rangeAfter(afterLine)
            )
            beforeLine = befores.lastOrNull() ?: beforeLine
            afterLine = afters.lastOrNull() ?: afterLine
        }
    }
    return found
}

/** These numbers as a range, or the empty range after [line] where there are none. */
private fun List<Int>.rangeAfter(line: Int): IntRange = if (isEmpty()) line + 1..line else first()..last()

/**
 * Writes the lines of a comparison from what its edit kept: each kept line where both texts have it, and the lines
 * between two kept ones as a change.
 */
private class LineWriter(
    private val a: List<String>,
    private val b: List<String>,
    private val kept: KeptItems,
    private val ignoreWhitespace: Boolean
) {
    val lines = ArrayList<DiffLine>(maxOf(a.size, b.size))
    private var i = 0
    private var j = 0

    init {
        while (i < a.size || j < b.size) {
            if (keptHere()) {
                lines += DiffLine(DiffKind.Unchanged, a[i], b[j], i + 1, j + 1)
                i++
                j++
            } else {
                change()
            }
        }
    }

    /** Whether the lines the two have come to are each kept, the one standing for the other. */
    private fun keptHere(): Boolean = i < a.size && j < b.size && kept.before[i] && kept.after[j]

    /**
     * The lines from where the two are up to the next kept line of each: taken out and put in. The lines of the two
     * that are most alike stand side by side; between those, the rest stand side by side from the first, and what one
     * side has more of stands alone.
     */
    private fun change() {
        val removed = i
        while (i < a.size && !kept.before[i]) i++
        val added = j
        while (j < b.size && !kept.after[j]) j++
        var x = removed
        var y = added
        alikePairs(removed until i, added until j).forEach { (from, to) ->
            inOrder(x until from, y until to)
            lines += changed(from, to)
            x = from + 1
            y = to + 1
        }
        inOrder(x until i, y until j)
    }

    /** These lines of the two side by side from the first, and the rest of the longer alone. */
    private fun inOrder(
        removed: IntRange,
        added: IntRange
    ) {
        val pairs = minOf(removed.count(), added.count())
        repeat(pairs) { n -> lines += changed(removed.first + n, added.first + n) }
        for (at in removed.first + pairs..removed.last) {
            lines += DiffLine(DiffKind.Removed, a[at], null, beforeNumber = at + 1)
        }
        for (at in added.first + pairs..added.last) lines += DiffLine(DiffKind.Added, null, b[at], afterNumber = at + 1)
    }

    /**
     * The lines of [removed] and of [added] that are alike enough to be one line written otherwise, two by two in
     * the order of both: the pairs whose likeness adds up to the most, of those at least [ALIKE] alike. None for a
     * change too large to weigh every pair of, which stands its lines side by side from the first.
     */
    private fun alikePairs(
        removed: IntRange,
        added: IntRange
    ): List<Pair<Int, Int>> {
        val k = removed.count()
        val m = added.count()
        if (k == 0 || m == 0 || k * m > MOST_PAIRS) return emptyList()
        val like = Array(k) { x -> DoubleArray(m) { y -> likeness(a[removed.first + x], b[added.first + y]) } }
        // The most likeness the lines from x and y on can add up to, and whether it is had by pairing those two.
        val best = Array(k + 1) { DoubleArray(m + 1) }
        for (x in k - 1 downTo 0) {
            for (y in m - 1 downTo 0) {
                val paired = if (like[x][y] >= ALIKE) like[x][y] + best[x + 1][y + 1] else -1.0
                best[x][y] = maxOf(paired, best[x + 1][y], best[x][y + 1])
            }
        }
        val pairs = ArrayList<Pair<Int, Int>>()
        var x = 0
        var y = 0
        while (x < k && y < m) {
            when (best[x][y]) {
                best[x + 1][y] -> {
                    x++
                }

                best[x][y + 1] -> {
                    y++
                }

                else -> {
                    pairs += removed.first + x to added.first + y
                    x++
                    y++
                }
            }
        }
        return pairs
    }

    /** How alike two lines are, from nought to one: the share of their words they have in common, in their order. */
    private fun likeness(
        before: String,
        after: String
    ): Double {
        val (marksBefore, marksAfter) = changedWords(before, after, ignoreWhitespace)
        val total = before.length + after.length
        val changedLetters = marksBefore.sumOf { it.length } + marksAfter.sumOf { it.length }
        return if (total == 0) 1.0 else (total - changedLetters).toDouble() / total
    }

    /** The line at [x] of the text before, written otherwise as the line at [y] of the text after. */
    private fun changed(
        x: Int,
        y: Int
    ): DiffLine {
        val (beforeMarks, afterMarks) = changedWords(a[x], b[y], ignoreWhitespace)
        return DiffLine(DiffKind.Changed, a[x], b[y], x + 1, y + 1, beforeMarks, afterMarks)
    }
}

/**
 * The stretches of [before] and of [after] that the other does not have, word by word: a word is a run of letters
 * and digits, a run of spaces is one too, and each other character is one by itself. Stretches that touch are one.
 * Where spaces are ignored, no run of spaces is marked.
 */
internal fun changedWords(
    before: String,
    after: String,
    ignoreWhitespace: Boolean = false
): Pair<List<TextRange>, List<TextRange>> {
    val a = before.words()
    val b = after.words()
    // Where spaces are ignored, every run of them is the same word.
    val word = { text: String, range: TextRange ->
        text.substring(range.min, range.max).let { if (ignoreWhitespace && it.isBlank()) " " else it }
    }
    val (aIds, bIds) = ids(a.map { word(before, it) }, b.map { word(after, it) })
    val kept = KeptItems(aIds, bIds)
    return a.marked(kept.before, before, ignoreWhitespace) to b.marked(kept.after, after, ignoreWhitespace)
}

/** The stretches of these words that were not [kept], those that touch made one. */
private fun List<TextRange>.marked(
    kept: BooleanArray,
    text: String,
    ignoreWhitespace: Boolean
): List<TextRange> {
    val marks = ArrayList<TextRange>()
    forEachIndexed { at, word ->
        val blank = text.substring(word.min, word.max).isBlank()
        if (!kept[at] && !(ignoreWhitespace && blank)) {
            val last = marks.lastOrNull()
            if (last != null && last.max == word.min) {
                marks[marks.lastIndex] = TextRange(last.min, word.max)
            } else {
                marks += word
            }
        }
    }
    return marks
}

/** This line's words, each by where it starts and ends: runs of letters and digits, of spaces, other characters. */
private fun String.words(): List<TextRange> {
    val words = ArrayList<TextRange>()
    var at = 0
    while (at < length) {
        val start = at
        val kind = this[at].wordKind()
        at++
        if (kind != OTHER) while (at < length && this[at].wordKind() == kind) at++
        words += TextRange(start, at)
    }
    return words
}

/** What a character is to a word: a letter or a digit, a space, or something else, each a word by itself. */
private fun Char.wordKind(): Int = when {
    isLetterOrDigit() || this == '_' -> LETTERS
    isWhitespace() -> SPACES
    else -> OTHER
}

/**
 * The text's lines, a line to each line feed, a carriage return before one taken off. A line feed at the text's end
 * ends its last line and starts none, and an empty text has no line.
 */
internal fun String.splitLines(): List<String> =
    if (isEmpty()) emptyList() else removeSuffix("\n").split('\n').map { it.removeSuffix("\r") }

/** This line as it is compared where spaces are ignored: its ends trimmed, each run of spaces in it one space. */
private fun String.squeezed(): String = trim().replace(SPACE_RUN, " ")

private val SPACE_RUN = Regex("\\s+")

/** How alike two lines are to stand side by side as one written otherwise, rather than each alone. */
private const val ALIKE = 0.5

/** How many pairs of a change's lines are weighed at the most: a change of more stands its lines side by side. */
private const val MOST_PAIRS = 1_600
private const val LETTERS = 0
private const val SPACES = 1
private const val OTHER = 2
