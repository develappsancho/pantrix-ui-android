package com.pantrixui.android.components.data.codeeditor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.Snapshot
import com.pantrixui.android.components.data.codeblock.CodeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.withContext

/**
 * What a [CodeHighlighter] found in an editor's text: the state each line ended in, from the first line on, as far as
 * it has read.
 *
 * Only the states are kept, one a line, and not the runs of colour: the runs of a text of many megabytes would weigh
 * many times the text. A line is read again for its runs when it is drawn, from the state before it.
 *
 * After an edit the lines from the first one it changed are read again, and the reading stops at the first line, from
 * the last one the changes since touched, that ends in the state that place ended in before: the lines after it are
 * the lines they were, read from the same state, and their states are kept.
 *
 * Everything here is done on the thread that draws. The reading itself is handed out by [work] and done anywhere;
 * [take] keeps what it found, unless the text changed meanwhile.
 */
@Stable
internal class CodeHighlights<S : Any>(
    private val highlighter: CodeHighlighter<S>
) {
    /** The document the states are of. */
    private var document: CodeDocument? = null

    /** The state each line ended in: found, kept from before an edit, or nothing where neither. */
    private val after = ArrayList<S?>()

    /**
     * How many lines, from the first, end in the states [after] has for them: a state, for the lines that wait for
     * their turn on the screen.
     */
    var known: Int by mutableIntStateOf(0)
        private set

    /** The runs last read for each line, by its place: what [tokensOf] gives again for a line drawn unchanged. */
    private val read = HashMap<Int, ReadLine<S>>()

    /**
     * How many times the text the states are of has changed: each change takes back states that lines the reading
     * had passed were drawn with.
     */
    private var changes by mutableIntStateOf(0)

    /**
     * How far the states found before the last edits reach: the lines from [known] up to here have their states from
     * then, moved along with the lines, except the ones those edits changed.
     */
    private var found = 0

    /**
     * Where the lines the edits since [known] changed end. The reading does not stop before the last of them, whose
     * place holds the state that the line before the kept ones ended in.
     */
    private var changedUntil = 0

    /**
     * The state the line at [index] is read from: the one the line before ended in, or nothing yet.
     *
     * Whoever draws a line hears of each change of the text, which can take its state back. A line the reading has
     * passed keeps its state until then; only a line the reading has not come to waits for each share of lines read.
     * The window's text field, whose lines are all read in the first share, would otherwise be coloured and laid out
     * again for every share of a long text.
     */
    fun stateBefore(index: Int): S? {
        if (index == 0) return highlighter.initialState
        changes
        return when {
            index <= Snapshot.withoutReadObservation { known } -> after[index - 1]
            index <= known -> after[index - 1]
            else -> null
        }
    }

    /**
     * The runs of colour of [line], the text of the line at [index]: read from the state before it, or from the
     * first line's state where that is not found yet.
     *
     * The runs last read for a line are kept with what they were read from: a line drawn again with the same text
     * and the same state before it is not read again. The window's text field is coloured whole after each
     * keystroke, and a keystroke changes one line of it.
     */
    fun tokensOf(
        index: Int,
        line: String
    ): List<CodeToken> {
        val before = stateBefore(index) ?: highlighter.initialState
        val kept = read[index]
        if (kept != null && kept.before == before && kept.line == line) return kept.tokens
        val tokens = highlighter.highlight(line, before).tokens
        if (read.size >= READ_LINES) read.clear()
        read[index] = ReadLine(line, before, tokens)
        return tokens
    }

    /**
     * Takes [now] as the text the states are of: the lines an edit changed lose theirs, and the reading goes back to
     * the first of them.
     */
    fun follow(now: CodeDocument) {
        val before = document
        document = now
        if (before == null) {
            after.clear()
            repeat(now.lineCount) { after += null }
            known = 0
            found = 0
            changedUntil = 0
            changes++
            return
        }
        val change = now.changedSince(before) ?: return
        changes++
        // What the line before the kept ones ended in, kept at the place of the last new line: where the reading
        // finds it again, the kept lines are read from the state they were read from.
        val carried = if (change.before > change.first) after[change.before - 1] else null
        val replaced = after.subList(change.first, change.before)
        replaced.clear()
        replaced.addAll(List(change.after - change.first) { null })
        if (change.after > change.first) after[change.after - 1] = carried
        found = when {
            found >= change.before -> found + change.grown
            found > change.first -> change.first
            else -> found
        }
        // Only the changes the reading has not passed are still to be read.
        val pending = if (changedUntil > known) changedUntil else 0
        changedUntil = if (pending >= change.before) maxOf(pending + change.grown, change.after) else change.after
        known = minOf(known, change.first)
    }

    /**
     * The next lines to read, no more than [lines] of them or of [characters] all together: nothing where every line
     * is read.
     */
    fun work(
        lines: Int = WORK_LINES,
        characters: Int = WORK_CHARACTERS
    ): HighlightWork<S>? {
        val text = document
        val from = known
        val start = stateBefore(from)
        if (text == null || start == null || from >= text.lineCount) return null
        var to = from
        var weight = 0
        while (to < text.lineCount && to - from < lines && weight < characters) {
            weight += text.line(to).length + 1
            to++
        }
        val stop = HighlightStop(from = changedUntil - 1, until = found, states = after.subList(from, to).toList())
        return HighlightWork(text, from, to, start, highlighter, stop)
    }

    /**
     * Keeps the states [work] found, where its text is still the one the states are of. Where it stopped at a line
     * that ends as that place did before, the states found before are kept from there.
     */
    fun take(work: HighlightWork<S>) {
        if (work.document !== document || work.from != known) return
        work.states.forEachIndexed { offset, state -> after[work.from + offset] = state }
        known = if (work.stopped) found else work.from + work.states.size
        if (known > found) found = known
    }

    /** Reads every line that is left, here: for a test. */
    fun readAll() {
        while (true) {
            val next = work() ?: return
            take(next.apply { run() })
        }
    }
}

/** The runs of [line], read from the state [before] it. */
private class ReadLine<S : Any>(
    val line: String,
    val before: S,
    val tokens: List<CodeToken>
)

/**
 * Where a reading may stop: at a line from [from] and before [until] that ends in the state [states] has for it, the
 * state that place ended in before.
 *
 * @property states What the lines of the work ended in before, one for each, or nothing: a copy, taken on the thread
 *   that draws.
 */
internal class HighlightStop<S : Any>(
    val from: Int,
    val until: Int,
    val states: List<S?>
)

/**
 * Lines of [document] to read, from [from] up to [to], the first from [start]: what is read away from the main
 * thread, into [states]. The reading stops early at a line where [stop] says it may.
 */
internal class HighlightWork<S : Any>(
    val document: CodeDocument,
    val from: Int,
    val to: Int,
    private val start: S,
    private val highlighter: CodeHighlighter<S>,
    private val stop: HighlightStop<S>
) {
    /** The state each line ended in, once [run] has read them: up to the one it stopped at, where it stopped. */
    var states: List<S> = emptyList()
        private set

    /** Whether the reading stopped at a line that ends as that place did before. */
    var stopped: Boolean = false
        private set

    /** Reads the lines. */
    fun run() {
        var state = start
        val read = ArrayList<S>(to - from)
        for (line in document.lines(from, to)) {
            state = highlighter.highlight(line, state).state
            read += state
            val index = from + read.size - 1
            if (index >= stop.from && index < stop.until && stop.states[read.size - 1] == state) {
                stopped = true
                break
            }
        }
        states = read
    }
}

/**
 * What [highlighter] finds in [state]'s text, kept up with each change of it: the lines are read in the background,
 * a share of them at a time, and a change starts the reading again where it changed. Nothing without a highlighter.
 */
@Composable
internal fun <S : Any> rememberHighlights(
    state: CodeEditorState,
    highlighter: CodeHighlighter<S>?
): CodeHighlights<S>? {
    val highlights = remember(highlighter) { highlighter?.let { CodeHighlights(it) } } ?: return null
    LaunchedEffect(highlights, state) {
        snapshotFlow { state.document }.collectLatest { document ->
            highlights.follow(document)
            // The few lines an edit leaves to read are read here, at once: the text is coloured again once for the
            // edit, and not once with the states taken back and again when they are found.
            highlights.work(lines = AT_ONCE_LINES, characters = AT_ONCE_CHARACTERS)?.let { first ->
                first.run()
                highlights.take(first)
            }
            while (true) {
                val next = highlights.work() ?: break
                withContext(Dispatchers.Default) { next.run() }
                highlights.take(next)
            }
        }
    }
    return highlights
}

/** How many lines' runs are kept at most: a few windows of them. */
private const val READ_LINES = 1024

/** How many lines, and characters, an edit's first reading reads at once on the main thread, at most. */
private const val AT_ONCE_LINES = 32
private const val AT_ONCE_CHARACTERS = 4 * 1024

/** How many lines the background reads at a time, at most. */
private const val WORK_LINES = 2000

/** How many characters the background reads at a time, at most: a line longer than that is read alone. */
private const val WORK_CHARACTERS = 256 * 1024
