package com.pantrixui.android.components.data.codeeditor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.scrollbar.SCROLLBAR_ROOM
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield

/**
 * The matches of the find bar's search in a document, as the editor marks them: the first few thousand of them, kept
 * by their places, the lines they are on, and how many there are in all.
 *
 * @property document The text the matches are in.
 * @property search What was looked for.
 * @property count How many matches the text has, the ones not kept among them.
 */
@Immutable
internal class CodeMatches(
    val document: CodeDocument,
    val search: CodeSearch,
    private val starts: IntArray,
    private val ends: IntArray,
    private val lines: IntArray,
    val count: Int
) {
    /** Calls [each] with the start and the end of every kept match that starts on the line from [from] to [to]. */
    fun forEachOn(
        from: Int,
        to: Int,
        each: (start: Int, end: Int) -> Unit
    ) {
        var index = firstFrom(from)
        while (index < starts.size && starts[index] <= to) {
            each(starts[index], ends[index])
            index++
        }
    }

    /** The place, counted from one, of the match that [selection] is, or nothing where it is none of the kept ones. */
    fun positionOf(selection: TextRange): Int? {
        val index = firstFrom(selection.min)
        val found = index < starts.size && starts[index] == selection.min && ends[index] == selection.max
        return if (found) index + 1 else null
    }

    /** Calls [each] with every line a kept match is on, once each, in order. */
    fun forEachLine(each: (line: Int) -> Unit) {
        for (line in lines) each(line)
    }

    /** The index of the first kept match that starts at [from] or after it: the number kept where there is none. */
    fun firstFrom(from: Int): Int {
        var low = 0
        var high = starts.size
        while (low < high) {
            val middle = (low + high) ushr 1
            if (starts[middle] < from) low = middle + 1 else high = middle
        }
        return low
    }

    companion object {
        /** The matches of [search] in [document], or nothing where it cannot be looked for. */
        fun of(
            document: CodeDocument,
            search: CodeSearch
        ): CodeMatches? {
            val finder = search.finder() ?: return null
            val gathered = Gathered()
            for (index in 0 until document.lineCount) {
                finder.eachOn(document, index) { start, end -> gathered.take(index, start, end) }
            }
            return gathered.matchesOf(document, search)
        }

        /**
         * The matches of [search] in [document], read a few thousand lines at a time with a pause between: the
         * reading stops at a pause once it is no longer wanted, as when the search is typed on.
         */
        suspend fun found(
            document: CodeDocument,
            search: CodeSearch
        ): CodeMatches? {
            val finder = search.finder() ?: return null
            val gathered = Gathered()
            var from = 0
            while (from < document.lineCount) {
                val to = minOf(document.lineCount, from + PAUSE_EVERY)
                for (index in from until to) {
                    finder.eachOn(document, index) { start, end -> gathered.take(index, start, end) }
                }
                from = to
                yield()
            }
            return gathered.matchesOf(document, search)
        }
    }
}

/** The matches found so far: the first ones by their places and their lines, and how many in all. */
private class Gathered {
    private val starts = IntArrayList()
    private val ends = IntArrayList()
    private val lines = IntArrayList()
    private var count = 0

    /** Takes the match from [start] up to [end], on the line at [line]. */
    fun take(
        line: Int,
        start: Int,
        end: Int
    ) {
        if (count < MATCH_LIMIT) {
            starts += start
            ends += end
            if (lines.last != line) lines += line
        }
        count++
    }

    /** The matches gathered, of [search] in [document]. */
    fun matchesOf(
        document: CodeDocument,
        search: CodeSearch
    ): CodeMatches = CodeMatches(document, search, starts.toArray(), ends.toArray(), lines.toArray(), count)
}

/**
 * The find bar's matches as the editor has them now, while it is open: those of a short text read at once, those of a
 * long one as they were last found away from the main thread, while they are of the text and the search as they are.
 */
internal fun CodeEditorEngine.matchesNow(): CodeMatches? {
    val find = state.find
    val document = state.document
    val search = find.search
    return when {
        !find.isOpen -> null
        document.length <= QUICK_SEARCH -> CodeMatches.of(document, search)
        else -> matchesFound?.takeIf { it.document === document && it.search == search }
    }
}

/**
 * Looks for the find bar's matches in a long text away from the main thread while the bar is open, and selects the
 * first match from the selection on each time the search changes: as it is typed, and as its switches are turned.
 */
@Composable
internal fun FollowsTheSearch(engine: CodeEditorEngine) {
    val state = engine.state
    val find = state.find
    LaunchedEffect(engine) {
        snapshotFlow {
            val long = state.document.length > QUICK_SEARCH
            if (find.isOpen && long) state.document to find.search else null
        }
            .collectLatest { asked ->
                engine.matchesFound = asked?.let { (document, search) ->
                    withContext(Dispatchers.Default) { CodeMatches.found(document, search) }
                }
            }
    }
    LaunchedEffect(engine) {
        snapshotFlow { if (find.isOpen) find.search else null }
            .distinctUntilChanged()
            .collectLatest { search ->
                if (search != null && search.text.isNotEmpty() && search.isValid) {
                    state.selection = TextRange(state.selection.min)
                    state.findNext(search)
                }
            }
    }
}

/**
 * Draws a fill behind each of [matches] on the line [row] holds, laid out in [layout]: the line's own text or the
 * field's.
 */
internal fun DrawScope.drawFound(
    matches: CodeMatches?,
    row: MarkedRow,
    layout: TextLayoutResult?,
    look: EditorLook,
    scroll: Float
) {
    if (matches == null || layout == null) return
    val codeStart = look.codeStart.toPx()
    val origin = codeStart - scroll
    val lineEnd = matches.document.lineEnd(row.line)
    matches.forEachOn(row.lineStart, lineEnd) { start, end ->
        val from = row.fieldStart + start - row.lineStart
        val to = row.fieldStart + end - row.lineStart
        // A match over a line that wraps is filled on each row it lies on.
        layout.forEachRowOf(row, from, to) { along, until, top ->
            val left = maxOf(origin + along, codeStart)
            val right = origin + until
            if (right > left) {
                drawRect(look.paint.match, Offset(left, top), Size(right - left, look.rowPx.toFloat()))
            }
        }
    }
}

/**
 * Marks the lines the find bar's matches are on along the side's scroll bar, under its thumb: a tick where each
 * stands in the whole text.
 */
internal fun Modifier.matchTicks(
    engine: CodeEditorEngine,
    look: EditorLook
): Modifier = drawWithContent {
    drawContent()
    val matches = engine.matches ?: return@drawWithContent
    val lineCount = matches.document.lineCount
    val tick = TICK_HEIGHT.toPx()
    val width = TICK_WIDTH.toPx()
    val x = size.width - (SCROLLBAR_ROOM.toPx() + width) / 2
    val color = look.paint.match.copy(alpha = 1f)
    var last = -1
    matches.forEachLine { line ->
        val y = (line.toFloat() / lineCount * (size.height - tick)).toInt()
        // Lines that fall on the same pixel take one tick.
        if (y != last) drawRect(color, Offset(x, y.toFloat()), Size(width, tick))
        last = y
    }
}

/** A list of numbers that grows, without a box for each. */
private class IntArrayList {
    private var values = IntArray(INITIAL)
    private var size = 0

    /** The last number put in, or one below nought where there is none. */
    val last: Int get() = if (size == 0) -1 else values[size - 1]

    operator fun plusAssign(value: Int) {
        if (size == values.size) values = values.copyOf(size * 2)
        values[size++] = value
    }

    fun toArray(): IntArray = values.copyOf(size)

    private companion object {
        const val INITIAL = 16
    }
}

/** How many matches the editor keeps to mark: past them, it only counts. */
private const val MATCH_LIMIT = 20_000

/** How many lines are read between two pauses of a search away from the main thread. */
private const val PAUSE_EVERY = 4_096

/** How many characters a text has at most for its matches to be read at once, on the main thread. */
private const val QUICK_SEARCH = 256 * 1024

/** How tall and how wide the tick of a matched line is on the scroll bar. */
private val TICK_HEIGHT = 2.dp
private val TICK_WIDTH = 6.dp
