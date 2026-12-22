package com.pantrixui.android.components

import androidx.compose.ui.text.TextRange
import com.pantrixui.android.components.data.codeblock.CodeMark
import com.pantrixui.android.components.data.codeblock.CodeTone
import com.pantrixui.android.components.data.diffview.DiffChange
import com.pantrixui.android.components.data.diffview.DiffKind
import com.pantrixui.android.components.data.diffview.DiffLine
import com.pantrixui.android.components.data.diffview.KeptItems
import com.pantrixui.android.components.data.diffview.changedWords
import com.pantrixui.android.components.data.diffview.changes
import com.pantrixui.android.components.data.diffview.diffLines
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The comparison of two texts: the shortest edit between their lines, kept lines in both and the rest a change, the
 * lines of a change side by side with their changed words marked, and the changes with the lines each takes.
 */
@RunWith(RobolectricTestRunner::class)
class DiffLinesTest {
    /**
     * Over many pairs of short lists drawn from few items, the edit keeps as many items as the longest run the two
     * have in common, and what it keeps is that run: the same items, in the same order, on both sides.
     */
    @Test
    fun the_edit_keeps_a_longest_common_run() {
        val random = Random(SEED)
        repeat(PAIRS) {
            val a = IntArray(random.nextInt(LONGEST)) { random.nextInt(ITEMS) }
            val b = IntArray(random.nextInt(LONGEST)) { random.nextInt(ITEMS) }
            val kept = KeptItems(a, b)
            val fromA = a.indices.filter { kept.before[it] }.map { a[it] }
            val fromB = b.indices.filter { kept.after[it] }.map { b[it] }
            assertEquals(fromA, fromB, "what is kept of ${a.toList()} and ${b.toList()}")
            assertEquals(longestCommon(a, b), fromA.size, "how much is kept of ${a.toList()} and ${b.toList()}")
        }
    }

    /** A line is copied with what is given in place of its own, its marks among them, and is told apart by them. */
    @Test
    fun a_line_is_copied_with_its_marks() {
        val line = DiffLine(DiffKind.Added, null, "c", afterNumber = 3)
        val finding = CodeMark(CodeTone.Danger, message = "Not here.")
        val marked = line.copy(afterMark = finding)
        assertEquals(DiffLine(DiffKind.Added, null, "c", afterNumber = 3, afterMark = finding), marked)
        assertEquals(marked.hashCode(), line.copy(afterMark = finding).hashCode())
        assertNotEquals(line, marked)
        assertNull(marked.beforeMark)
        assertEquals(line, marked.copy(afterMark = null))
        assertTrue("afterMark=$finding" in marked.toString(), marked.toString())
    }

    @Test
    fun two_texts_alike_are_all_unchanged_and_have_no_change() {
        val lines = diffLines("a\nb\nc", "a\nb\nc")
        assertEquals(listOf(DiffKind.Unchanged, DiffKind.Unchanged, DiffKind.Unchanged), lines.map { it.kind })
        assertEquals(listOf(1, 2, 3), lines.map { it.beforeNumber })
        assertEquals(emptyList(), lines.changes())
    }

    /** A line taken out, one put in and one written otherwise, each where the texts have it, numbered by each. */
    @Test
    fun what_was_taken_out_put_in_and_written_otherwise_is_told_apart() {
        val lines = diffLines("one\ntwo\nthree\nfour", "one\nTWO\nthree\nthree and a half\nfour")
        assertEquals(
            listOf(
                DiffLine(DiffKind.Unchanged, "one", "one", 1, 1),
                DiffLine(DiffKind.Changed, "two", "TWO", 2, 2, listOf(TextRange(0, 3)), listOf(TextRange(0, 3))),
                DiffLine(DiffKind.Unchanged, "three", "three", 3, 3),
                DiffLine(DiffKind.Added, null, "three and a half", afterNumber = 4),
                DiffLine(DiffKind.Unchanged, "four", "four", 4, 5)
            ),
            lines
        )
        val removed = diffLines("a\nb\nc", "a\nc")
        assertEquals(DiffLine(DiffKind.Removed, "b", null, beforeNumber = 2), removed[1])
    }

    /**
     * Of a change that takes out more lines than it puts in, the first ones stand side by side with what was put in,
     * and the rest are taken out alone.
     */
    @Test
    fun a_change_stands_its_lines_side_by_side_from_the_first() {
        val lines = diffLines("x\na1\na2\na3\ny", "x\nb1\ny")
        assertEquals(
            listOf(DiffKind.Unchanged, DiffKind.Changed, DiffKind.Removed, DiffKind.Removed, DiffKind.Unchanged),
            lines.map { it.kind }
        )
        assertEquals(listOf("a1", "a2", "a3"), lines.subList(1, 4).map { it.before })
        assertEquals("b1", lines[1].after)
    }

    /**
     * Of a change's lines, the ones most alike stand side by side, a line taken out between them alone and a line put
     * in after them alone, rather than each beside whatever stands at its count.
     */
    @Test
    fun the_lines_most_alike_stand_side_by_side() {
        val before = "{\n  \"age\": 36,\n  \"city\": \"London\",\n  \"active\": true\n}"
        val after = "{\n  \"age\": 37,\n  \"active\": true,\n  \"team\": \"engines\"\n}"
        val change = diffLines(before, after).filter { it.kind != DiffKind.Unchanged }
        assertEquals(
            listOf(DiffKind.Changed, DiffKind.Removed, DiffKind.Changed, DiffKind.Added),
            change.map { it.kind }
        )
        assertEquals(listOf(2, 3, 4, null), change.map { it.beforeNumber })
        assertEquals(listOf(2, null, 3, 4), change.map { it.afterNumber })
    }

    /** The changes, each with its lines in the comparison and in each text; one taking none of a text says where. */
    @Test
    @Suppress("InvalidRange") // A side that takes no line has an empty range of them.
    fun the_changes_say_which_lines_each_takes() {
        val lines = diffLines("a\nb\nc\nd\ne", "a\nB\nc\nd\nd2\ne")
        assertEquals(
            listOf(
                DiffChange(firstLine = 1, lineCount = 1, beforeLines = 2..2, afterLines = 2..2),
                DiffChange(firstLine = 4, lineCount = 1, beforeLines = 5..4, afterLines = 5..5)
            ),
            lines.changes()
        )
        assertEquals(listOf(1 to 1, 0 to 1), lines.changes().map { it.removed to it.added })
        val added = diffLines("", "first\nsecond")
        assertEquals(listOf(DiffChange(0, 2, 1..0, 1..2)), added.changes())
    }

    /** The words that differ are marked, a run of words that touch as one; the words both lines have are not. */
    @Test
    fun a_changed_line_marks_the_words_that_differ() {
        val (before, after) = changedWords("val total = price * count", "val total = price * amount + tax")
        assertEquals(listOf(TextRange(20, 25)), before)
        assertEquals(listOf(TextRange(20, 32)), after)
        val (same, alike) = changedWords("a b", "a b")
        assertTrue(same.isEmpty() && alike.isEmpty())
    }

    /**
     * Where spaces are ignored, lines that differ only in them are unchanged and shown as written, and a changed line
     * marks no space; where they are not, they differ.
     */
    @Test
    fun spaces_can_be_ignored() {
        val before = "if (ok) {\n  run()\n}"
        val after = "if (ok)  {\n    run()\n}"
        assertEquals(DiffKind.Changed, diffLines(before, after)[1].kind)
        val ignoring = diffLines(before, after, ignoreWhitespace = true)
        assertEquals(listOf(DiffKind.Unchanged, DiffKind.Unchanged, DiffKind.Unchanged), ignoring.map { it.kind })
        assertEquals("    run()", ignoring[1].after)
        val (words, _) = changedWords("a  b c", "a b d", ignoreWhitespace = true)
        assertEquals(listOf(TextRange(5, 6)), words)
    }

    /**
     * A line feed ends a line; one at a text's end starts none, a carriage return before a line feed is no part of
     * the line, and an empty text has no line.
     */
    @Test
    fun lines_are_read_as_a_text_writes_them() {
        assertEquals(emptyList(), diffLines("", ""))
        assertEquals(listOf("a", "b"), diffLines("a\r\nb\n", "a\nb").map { it.after })
        assertEquals(listOf(DiffKind.Unchanged, DiffKind.Unchanged), diffLines("a\r\nb\n", "a\nb").map { it.kind })
    }

    /** Two long texts that differ in a few lines are compared at once, the changes where they are. */
    @Test
    fun long_texts_with_few_changes_are_compared() {
        val before = List(LONG_TEXT) { "line $it" }
        val after = before.toMutableList().apply {
            set(LONG_TEXT / 2, "changed")
            add(LONG_TEXT / 4, "new")
            removeAt(LONG_TEXT - 2)
        }
        val changes = diffLines(before.joinToString("\n"), after.joinToString("\n")).changes()
        assertEquals(3, changes.size)
        // The line taken out near the end puts none in: its range is empty, after the line before it.
        assertEquals(listOf(LONG_TEXT / 4 + 1, LONG_TEXT / 2 + 2, LONG_TEXT - 1), changes.map { it.afterLines.first })
    }

    /** How long the longest run two lists have in common is, by the table every pair of their places makes. */
    private fun longestCommon(
        a: IntArray,
        b: IntArray
    ): Int {
        val table = Array(a.size + 1) { IntArray(b.size + 1) }
        for (i in a.indices.reversed()) {
            for (j in b.indices.reversed()) {
                table[i][j] = if (a[i] == b[j]) table[i + 1][j + 1] + 1 else maxOf(table[i + 1][j], table[i][j + 1])
            }
        }
        return table[0][0]
    }

    private companion object {
        const val SEED = 331
        const val PAIRS = 400
        const val LONGEST = 24
        const val ITEMS = 4
        const val LONG_TEXT = 4000
    }
}
