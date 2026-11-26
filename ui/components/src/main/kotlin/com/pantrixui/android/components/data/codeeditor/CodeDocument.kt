package com.pantrixui.android.components.data.codeeditor

/**
 * A text of code as the editor keeps it: its lines, a few hundred to a chunk, so that an edit makes new chunks of the
 * lines it touched and keeps every other as it was.
 *
 * A document is never changed: an edit gives a new one, which shares the chunks the edit did not touch. A document
 * handed to work done away from the screen, as a highlighter's is, stays as it was while the user types on, and an
 * edit costs the lines of the chunks it touches and not the length of the text.
 *
 * A line ends at a line feed, and every line feed starts a line: a text that ends with one has an empty line after
 * it, where the caret can stand. A place in the document counts its characters from nought, a line feed counting one.
 *
 * @property lineCount How many lines the text has: one at least, for a text of nothing.
 * @property length How many characters the text has, its line feeds among them.
 */
internal class CodeDocument private constructor(
    private val chunks: List<Chunk>
) {
    /** The place of the first line of each chunk, in the document's lines. */
    private val firstLines = IntArray(chunks.size)

    /** The place of the first character of each chunk, in the document's text. */
    private val firstOffsets = IntArray(chunks.size)

    val lineCount: Int
    val length: Int

    /** How many chunks the lines are in. */
    val chunkCount: Int get() = chunks.size

    init {
        var lines = 0
        var offset = 0
        chunks.forEachIndexed { index, chunk ->
            firstLines[index] = lines
            firstOffsets[index] = offset
            lines += chunk.lines.size
            offset += chunk.length
        }
        lineCount = lines
        // Each line of a chunk is counted with the break after it, and the last line of the text has none.
        length = offset - 1
    }

    /** The line at [index], without the line feed that ends it. */
    fun line(index: Int): String {
        val chunk = chunkOfLine(index)
        return chunks[chunk].lines[index - firstLines[chunk]]
    }

    /** The place of the first character of the line at [index]. */
    fun lineStart(index: Int): Int {
        val chunk = chunkOfLine(index)
        return firstOffsets[chunk] + chunks[chunk].starts[index - firstLines[chunk]]
    }

    /** The place after the last character of the line at [index]: where its line feed is, if it has one. */
    fun lineEnd(index: Int): Int = lineStart(index) + line(index).length

    /**
     * The place of the line that [offset] is on. A place at a line's end, before its line feed, is on that line; the
     * one after the line feed is on the next.
     */
    fun lineOf(offset: Int): Int {
        require(offset in 0..length) { "The place $offset is outside a text of $length characters." }
        val chunk = lastAtOrBefore(firstOffsets, offset)
        val inChunk = lastAtOrBefore(chunks[chunk].starts, offset - firstOffsets[chunk])
        return firstLines[chunk] + inChunk
    }

    /** The lines from [from] up to [to], each without the line feed that ends it. */
    fun lines(
        from: Int,
        to: Int
    ): List<String> {
        require(from in 0..to && to <= lineCount) { "The lines $from to $to are outside a text of $lineCount." }
        val taken = ArrayList<String>(to - from)
        var line = from
        while (line < to) {
            val chunk = chunkOfLine(line)
            val first = line - firstLines[chunk]
            val own = chunks[chunk].lines
            val last = minOf(own.size, first + (to - line))
            taken.addAll(own.subList(first, last))
            line += last - first
        }
        return taken
    }

    /** The characters from [start] up to [end]. */
    fun substring(
        start: Int,
        end: Int
    ): String {
        require(start in 0..end && end <= length) { "The range $start to $end is outside a text of $length." }
        val first = lineOf(start)
        val last = lineOf(end)
        if (first == last) return line(first).substring(start - lineStart(first), end - lineStart(first))
        return buildString(end - start) {
            append(line(first), start - lineStart(first), line(first).length)
            for (line in lines(first + 1, last)) append(LINE_FEED).append(line)
            append(LINE_FEED).append(line(last), 0, end - lineStart(last))
        }
    }

    /** The whole text, its lines joined by line feeds. */
    fun text(): String = buildString(length) {
        chunks.forEachIndexed { index, chunk ->
            chunk.lines.forEachIndexed { at, line ->
                if (index > 0 || at > 0) append(LINE_FEED)
                append(line)
            }
        }
    }

    /**
     * This document with the characters from [start] up to [end] taken out and [text] put in their place. [text] holds
     * line feeds alone, as [normalized] leaves a text.
     *
     * The chunks the edit touches are made again, with the next or the one before where too few lines are left in
     * them; every other is the one this document has.
     */
    fun replace(
        start: Int,
        end: Int,
        text: String
    ): CodeDocument {
        require(start in 0..end && end <= length) { "The range $start to $end is outside a text of $length." }
        val firstLine = lineOf(start)
        val lastLine = lineOf(end)
        val head = line(firstLine).substring(0, start - lineStart(firstLine))
        val tail = line(lastLine).substring(end - lineStart(lastLine))
        var firstChunk = chunkOfLine(firstLine)
        var lastChunk = chunkOfLine(lastLine)
        val gathered = ArrayList<String>()
        gathered.addAll(chunks[firstChunk].lines.subList(0, firstLine - firstLines[firstChunk]))
        (head + text + tail).splitLinesInto(gathered)
        gathered.addAll(chunks[lastChunk].lines.subList(lastLine - firstLines[lastChunk] + 1, chunks[lastChunk].size))
        // A chunk left with few lines takes its neighbours', so that edits do not leave a trail of small ones.
        while (gathered.size < CHUNK_LINES / 2 && lastChunk + 1 < chunks.size) {
            lastChunk++
            gathered.addAll(chunks[lastChunk].lines)
        }
        if (gathered.size < CHUNK_LINES / 2 && firstChunk > 0) {
            firstChunk--
            gathered.addAll(0, chunks[firstChunk].lines)
        }
        val made = ArrayList<Chunk>(chunks.size + gathered.size / CHUNK_LINES)
        made.addAll(chunks.subList(0, firstChunk))
        made.addAll(gathered.inChunks())
        made.addAll(chunks.subList(lastChunk + 1, chunks.size))
        return CodeDocument(made)
    }

    /**
     * Which lines are not those of [before], a document this one was made from by edits: nothing where it is the same
     * document.
     *
     * A line an edit did not touch is the very string it was, in a chunk that is the very chunk it was where the edit
     * did not touch the chunk: whole chunks are passed by that, and the lines of the others one by one. A line that
     * reads as it did and is not the same string is changed, as an edit that put the same text back changed it.
     */
    fun changedSince(before: CodeDocument): LineChange? {
        if (before === this) return null
        val most = minOf(lineCount, before.lineCount)
        var first = 0
        var chunk = 0
        while (chunk < chunks.size && chunk < before.chunks.size && chunks[chunk] === before.chunks[chunk]) {
            first += chunks[chunk].size
            chunk++
        }
        while (first < most && line(first) === before.line(first)) first++
        var same = 0
        var mine = chunks.size - 1
        var theirs = before.chunks.size - 1
        while (mine >= 0 && theirs >= 0 && chunks[mine] === before.chunks[theirs]) {
            same += chunks[mine].size
            mine--
            theirs--
        }
        // The lines kept at the end are counted after the ones kept at the start, and never among them.
        same = minOf(same, most - first)
        while (same < most - first && line(lineCount - 1 - same) === before.line(before.lineCount - 1 - same)) same++
        return LineChange(first, before = before.lineCount - same, after = lineCount - same)
    }

    /** The place of the chunk that holds the line at [index]. */
    private fun chunkOfLine(index: Int): Int {
        require(index in 0 until lineCount) { "There is no line $index in a text of $lineCount lines." }
        return lastAtOrBefore(firstLines, index)
    }

    /**
     * Lines a few hundred to a list, with where each starts.
     *
     * @property starts Where each line starts, counted from the chunk's first character.
     * @property length The characters of all its lines, each with the break after it.
     */
    private class Chunk(val lines: List<String>) {
        val starts = IntArray(lines.size)
        val length: Int

        val size: Int get() = lines.size

        init {
            var offset = 0
            lines.forEachIndexed { index, line ->
                starts[index] = offset
                offset += line.length + 1
            }
            length = offset
        }
    }

    internal companion object {
        /** A document of [text], read as [normalized] reads it. */
        fun of(text: String): CodeDocument {
            val lines = ArrayList<String>()
            normalized(text).splitLinesInto(lines)
            return CodeDocument(lines.inChunks())
        }

        /**
         * These lines in chunks of no more than [CHUNK_LINES], of as many lines each as can be. Where a chunk starts is
         * worked out in a `Long`: the line count times a chunk's index passes an `Int`'s top past a million lines.
         */
        private fun List<String>.inChunks(): List<Chunk> {
            if (size <= CHUNK_LINES) return listOf(Chunk(this))
            val count = (size + CHUNK_LINES - 1) / CHUNK_LINES

            fun start(index: Int): Int = (size.toLong() * index / count).toInt()
            return List(count) { index -> Chunk(subList(start(index), start(index + 1)).toList()) }
        }

        /** Adds this text's lines to [lines]: what is between its line feeds, and a line after the last of them. */
        private fun String.splitLinesInto(lines: MutableList<String>) {
            var start = 0
            while (true) {
                val feed = indexOf(LINE_FEED, start)
                if (feed < 0) break
                lines += substring(start, feed)
                start = feed + 1
            }
            lines += substring(start)
        }

        /** The place of the last of these ascending numbers that is no more than [value]. */
        private fun lastAtOrBefore(
            numbers: IntArray,
            value: Int
        ): Int {
            var low = 0
            var high = numbers.size - 1
            while (low < high) {
                val middle = (low + high + 1) / 2
                if (numbers[middle] <= value) low = middle else high = middle - 1
            }
            return low
        }
    }
}

/**
 * The lines one document has in place of another's: from [first] up to [after] in the new one, where the old one had
 * the lines from [first] up to [before]. The lines before [first] are the same in both, and so are the ones after.
 */
internal data class LineChange(
    val first: Int,
    val before: Int,
    val after: Int
) {
    /** How many lines the change added: fewer than none where it took lines out. */
    val grown: Int get() = after - before
}

/**
 * This text with its line breaks as the editor keeps them: a carriage return before a line feed is taken out, and
 * one alone is a line feed. Every other character stays.
 */
internal fun normalized(text: String): String =
    if (text.indexOf(CARRIAGE_RETURN) < 0) text else text.replace("\r\n", "\n").replace(CARRIAGE_RETURN, LINE_FEED)

/** How many lines a chunk holds at most: few enough to be made again at each keystroke. */
internal const val CHUNK_LINES = 512

private const val LINE_FEED = '\n'
private const val CARRIAGE_RETURN = '\r'
