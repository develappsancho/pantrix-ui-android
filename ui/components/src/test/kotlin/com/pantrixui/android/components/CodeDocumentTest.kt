package com.pantrixui.android.components

import com.pantrixui.android.components.data.codeeditor.CHUNK_LINES
import com.pantrixui.android.components.data.codeeditor.CodeDocument
import com.pantrixui.android.components.data.codeeditor.normalized
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** How a code editor keeps its text: its lines in chunks, the places in it, and an edit that makes a new document. */
@RunWith(RobolectricTestRunner::class)
class CodeDocumentTest {
    /** Every line feed starts a line, the one at the end too: the caret can stand on the line after it. */
    @Test
    fun every_line_feed_starts_a_line() {
        assertEquals(listOf("one", "two"), lines("one\ntwo"))
        assertEquals(listOf("one", "two", ""), lines("one\ntwo\n"))
        assertEquals(listOf("", ""), lines("\n"))
        assertEquals(listOf(""), lines(""))
        assertEquals(1, CodeDocument.of("").lineCount)
        assertEquals(0, CodeDocument.of("").length)
    }

    /** A carriage return, alone or before a line feed, is kept as a line feed. */
    @Test
    fun a_carriage_return_is_kept_as_a_line_feed() {
        assertEquals("a\nb\nc\n\nd", normalized("a\r\nb\rc\n\rd"))
        assertEquals(listOf("a", "b", "c"), lines("a\r\nb\rc"))
        val text = "no breaks of that kind"
        assertTrue(normalized(text) === text, "A text with no carriage return is the same string")
    }

    /** A place at a line's end is on that line, the one after its line feed on the next. */
    @Test
    fun each_place_is_on_the_line_that_holds_it() {
        val text = "ab\n\ncde\nf"
        val document = CodeDocument.of(text)
        assertEquals(listOf(0, 3, 4, 8), (0 until document.lineCount).map(document::lineStart))
        assertEquals(listOf(2, 3, 7, 9), (0 until document.lineCount).map(document::lineEnd))
        val expected = listOf(0, 0, 0, 1, 2, 2, 2, 2, 3, 3)
        assertEquals(expected, (0..text.length).map(document::lineOf))
        assertFailsWith<IllegalArgumentException> { document.lineOf(text.length + 1) }
        assertFailsWith<IllegalArgumentException> { document.line(4) }
    }

    @Test
    fun a_part_of_the_text_is_read_across_its_lines() {
        val text = "first\nsecond\n\nfourth"
        val document = CodeDocument.of(text)
        for (start in 0..text.length) {
            for (end in start..text.length) assertEquals(text.substring(start, end), document.substring(start, end))
        }
        assertEquals(text, document.text())
    }

    /** An edit is made in a new document; the one it was made in stays as it was. */
    @Test
    fun an_edit_gives_a_new_document_and_leaves_the_old_one() {
        val before = CodeDocument.of("val a = 1\nval b = 2")
        val after = before.replace(4, 5, "first")
        assertEquals("val first = 1\nval b = 2", after.text())
        assertEquals("val a = 1\nval b = 2", before.text())
        // Line feeds put in start lines; taken out, they join them.
        assertEquals(listOf("val a = 1", "", "val b = 2"), before.replace(9, 9, "\n").all())
        assertEquals(listOf("val a = 1val b = 2"), before.replace(9, 10, "").all())
        assertEquals(listOf("x"), before.replace(0, before.length, "x").all())
    }

    /** A long text is many chunks, and an edit anywhere in it gives what the same edit of the string gives. */
    @Test
    fun edits_of_a_long_text_agree_with_the_same_edits_of_its_string() {
        val random = Random(seed = 7)
        var text = (1..CHUNK_LINES * 6).joinToString("\n") { "line $it" }
        var document = CodeDocument.of(text)
        assertTrue(document.chunkCount >= 6, "A text of ${document.lineCount} lines is in several chunks")
        repeat(400) {
            val start = random.nextInt(text.length + 1)
            val end = (start + random.nextInt(CHUNK_LINES * 4)).coerceAtMost(text.length)
            val put = when (random.nextInt(4)) {
                0 -> ""
                1 -> "x"
                2 -> "\n"
                else -> List(random.nextInt(CHUNK_LINES)) { "new $it" }.joinToString("\n")
            }
            text = text.substring(0, start) + put + text.substring(end)
            document = document.replace(start, end, put)
        }
        assertEquals(text, document.text())
        assertEquals(text.count { it == '\n' } + 1, document.lineCount)
        assertEquals(text.length, document.length)
        val lines = text.split('\n')
        for (index in lines.indices step 37) {
            assertEquals(lines[index], document.line(index))
            assertEquals(index, document.lineOf(document.lineStart(index)))
        }
        // Edits leave no trail of small chunks: no more than one chunk for each half chunk of lines, and one more.
        assertTrue(document.chunkCount <= document.lineCount / (CHUNK_LINES / 2) + 1, "${document.chunkCount} chunks")
    }

    @Test
    fun lines_are_read_across_the_chunks_that_hold_them() {
        val all = (0 until CHUNK_LINES * 3).map { "line $it" }
        val document = CodeDocument.of(all.joinToString("\n"))
        val from = CHUNK_LINES - 2
        val to = CHUNK_LINES * 2 + 3
        assertEquals(all.subList(from, to), document.lines(from, to))
        assertEquals(emptyList(), document.lines(5, 5))
        assertEquals(all, document.lines(0, document.lineCount))
    }

    /**
     * A text of more than a million lines is cut into chunks too: where a chunk starts is the line count times its
     * index, which passes an `Int`'s top at about 1,048,000 lines of 512-line chunks, and is worked out in a `Long`.
     */
    @Test
    fun a_text_of_more_than_a_million_lines_is_read() {
        val count = 1_100_000
        val document = CodeDocument.of(List(count) { if (it % 100_000 == 0) "line $it" else "" }.joinToString("\n"))
        assertEquals(count, document.lineCount)
        assertEquals("line 1000000", document.line(1_000_000))
        assertEquals("", document.line(count - 1))
        assertEquals(1_000_000, document.lineOf(document.lineStart(1_000_000)))
    }

    private fun lines(text: String): List<String> = CodeDocument.of(text).all()

    private fun CodeDocument.all(): List<String> = lines(0, lineCount)
}
