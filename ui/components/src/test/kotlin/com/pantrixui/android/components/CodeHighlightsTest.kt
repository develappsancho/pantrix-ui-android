package com.pantrixui.android.components

import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.snapshots.SnapshotStateObserver
import com.pantrixui.android.components.data.codeblock.CodeToken
import com.pantrixui.android.components.data.codeblock.CodeTokenKind
import com.pantrixui.android.components.data.codeeditor.CodeDocument
import com.pantrixui.android.components.data.codeeditor.CodeHighlight
import com.pantrixui.android.components.data.codeeditor.CodeHighlighter
import com.pantrixui.android.components.data.codeeditor.CodeHighlights
import com.pantrixui.android.components.data.codeeditor.LineChange
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * How an editor keeps what a highlighter found: the state each line ends in, read again after an edit only as far as
 * the edit changed something, and the runs of a line read when it is drawn.
 */
@RunWith(RobolectricTestRunner::class)
class CodeHighlightsTest {
    @Test
    fun every_line_is_read_from_the_state_the_line_before_ended_in() {
        val highlights = CodeHighlights(Comments())
        highlights.follow(CodeDocument.of("val a\n/* one\ntwo */ val b\nval c"))
        highlights.readAll()
        assertEquals(listOf(Mode.Code, Mode.Code, Mode.Comment, Mode.Code, Mode.Code), states(highlights, 4))
        assertEquals(listOf(CodeToken(0, 3, CodeTokenKind.Keyword)), highlights.tokensOf(0, "val a"))
        assertEquals(listOf(CodeToken(0, 6, CodeTokenKind.Comment)), highlights.tokensOf(1, "/* one"))
        val inside = highlights.tokensOf(2, "two */ val b")
        assertEquals(listOf(CodeToken(0, 6, CodeTokenKind.Comment), CodeToken(7, 10, CodeTokenKind.Keyword)), inside)
    }

    /** An edit that leaves the state its line ends in as it was is read alone: the lines after it keep theirs. */
    @Test
    fun an_edit_that_changes_no_state_is_read_alone() {
        val counted = Comments()
        val highlights = CodeHighlights(counted)
        var document = CodeDocument.of(List(5000) { "val line$it" }.joinToString("\n"))
        highlights.follow(document)
        highlights.readAll()
        counted.reads = 0
        document = document.replace(document.lineStart(2500), document.lineStart(2500), "x")
        highlights.follow(document)
        highlights.readAll()
        assertEquals(1, counted.reads, "lines read after one keystroke")
    }

    /** An edit that opens a comment is read on until the comment closes, and no further. */
    @Test
    fun an_edit_that_changes_a_state_is_read_on_until_a_line_ends_as_it_did() {
        val counted = Comments()
        val highlights = CodeHighlights(counted)
        val lines = List(100) { if (it == 60) "*/" else "val line$it" }
        var document = CodeDocument.of(lines.joinToString("\n"))
        highlights.follow(document)
        highlights.readAll()
        counted.reads = 0
        document = document.replace(document.lineStart(50), document.lineStart(50), "/*")
        highlights.follow(document)
        highlights.readAll()
        // Lines 50 to 59 are now in the comment, and line 60 closes it and ends as it did: the reading stops there.
        assertEquals(11, counted.reads, "lines read after the comment was opened")
        assertEquals(Mode.Comment, highlights.stateBefore(55))
        assertEquals(Mode.Code, highlights.stateBefore(70))
    }

    /** A line that comes on the screen before its turn is read from the first line's state until its turn comes. */
    @Test
    fun a_line_not_reached_yet_is_read_from_the_first_line_s_state() {
        val highlights = CodeHighlights(Comments())
        highlights.follow(CodeDocument.of("/*\nval a"))
        assertNull(highlights.stateBefore(1))
        assertEquals(listOf(CodeToken(0, 3, CodeTokenKind.Keyword)), highlights.tokensOf(1, "val a"))
        highlights.readAll()
        assertEquals(listOf(CodeToken(0, 5, CodeTokenKind.Comment)), highlights.tokensOf(1, "val a"))
    }

    /** What was read for a text that has changed since is not kept: the reading goes on from the new text. */
    @Test
    fun work_done_on_a_text_that_has_changed_since_is_not_kept() {
        val highlights = CodeHighlights(Comments())
        val first = CodeDocument.of("val a\nval b")
        highlights.follow(first)
        val stale = highlights.work()!!.apply { run() }
        highlights.follow(first.replace(0, 0, "/*"))
        highlights.take(stale)
        assertEquals(0, highlights.known)
        highlights.readAll()
        assertEquals(Mode.Comment, highlights.stateBefore(2))
    }

    /**
     * Edits made while the reading is part of the way, before the edits and after them, leave the states a reading
     * of the edited text from its first line finds.
     */
    @Test
    fun edits_made_while_the_reading_is_under_way_end_as_a_fresh_reading_does() {
        val random = Random(seed = 11)
        val words = listOf("val x", "/*", "*/", "a */ b /* c", "", "\n", "val\nval", "/* x\ny */")
        val highlights = CodeHighlights(Comments())
        var document = CodeDocument.of(List(3000) { words[it % words.size] }.joinToString("\n"))
        highlights.follow(document)
        repeat(300) {
            val start = random.nextInt(document.length + 1)
            val end = (start + random.nextInt(40)).coerceAtMost(document.length)
            document = document.replace(start, end, words.random(random))
            highlights.follow(document)
            // Some of the reading is done between the edits, and some is not.
            repeat(random.nextInt(3)) {
                highlights.work(lines = 300)?.let { work -> highlights.take(work.apply { run() }) }
            }
        }
        highlights.readAll()
        val fresh = CodeHighlights(Comments())
        fresh.follow(document)
        fresh.readAll()
        assertEquals(document.lineCount, highlights.known)
        assertEquals(states(fresh, document.lineCount), states(highlights, document.lineCount))
    }

    @Test
    fun the_lines_an_edit_changed_are_told_from_the_ones_it_kept() {
        val before = CodeDocument.of(List(2000) { "line $it" }.joinToString("\n"))
        assertNull(before.changedSince(before))
        val typed = before.replace(before.lineStart(700) + 2, before.lineStart(700) + 2, "x")
        assertEquals(LineChange(700, 701, 701), typed.changedSince(before))
        // Two lines put in before line 10: the old line 10 is a new string after them, which a platform whose strings
        // that read alike are one (JavaScript) counts as kept.
        val added = before.replace(before.lineStart(10), before.lineStart(10), "a\nb\n")
        val change = added.changedSince(before)!!
        assertEquals(10, change.first)
        assertEquals(2, change.grown)
        val rebuilt = before.lines(0, change.first) + added.lines(change.first, change.after) +
            before.lines(change.before, before.lineCount)
        assertEquals(added.lines(0, added.lineCount), rebuilt)
        val joined = before.replace(before.lineEnd(1999 - 1), before.lineStart(1999), "")
        assertEquals(LineChange(1998, 2000, 1999), joined.changedSince(before))
        val first = before.replace(0, 0, "x")
        assertEquals(LineChange(0, 1, 1), first.changedSince(before))
    }

    /** A line drawn again with the same text and the same state before it is not read again. */
    @Test
    fun a_line_drawn_again_unchanged_is_not_read_again() {
        val counted = Comments()
        val highlights = CodeHighlights(counted)
        highlights.follow(CodeDocument.of("val a\nval b"))
        highlights.readAll()
        counted.reads = 0
        val first = highlights.tokensOf(1, "val b")
        assertEquals(first, highlights.tokensOf(1, "val b"))
        assertEquals(1, counted.reads)
        highlights.tokensOf(1, "val bc")
        assertEquals(2, counted.reads)
    }

    /**
     * Whoever draws a line the reading has passed does not hear of the reading going on past it; whoever draws one it
     * has not come to hears of each share it reads; and both hear of an edit, which can take their states back.
     */
    @Test
    fun a_line_hears_of_the_reading_until_it_is_read_and_of_every_edit() {
        val highlights = CodeHighlights(Comments())
        var document = CodeDocument.of(List(5000) { "val line$it" }.joinToString("\n"))
        highlights.follow(document)

        fun readAShare() = highlights.take(highlights.work(lines = 1000)!!.apply { run() })
        readAShare()
        var passed = 0
        var waiting = 0
        val observer = SnapshotStateObserver { it() }
        observer.start()
        observer.observeReads("passed", { passed++ }) { highlights.stateBefore(5) }
        observer.observeReads("waiting", { waiting++ }) { highlights.stateBefore(4000) }
        readAShare()
        Snapshot.sendApplyNotifications()
        assertEquals(0, passed, "a line read already, told of the reading going on")
        assertEquals(1, waiting, "a line not read yet, not told")
        document = document.replace(0, 0, "/* ")
        highlights.follow(document)
        Snapshot.sendApplyNotifications()
        assertEquals(1, passed, "a line read already, not told of the edit")
        observer.stop()
    }

    private fun <S : Any> states(
        highlights: CodeHighlights<S>,
        last: Int
    ): List<S?> = (0..last).map(highlights::stateBefore)

    private enum class Mode { Code, Comment }

    /**
     * A language of comments that run over lines, from `/*` to `*/`, and of the word `val` outside them; it counts
     * the lines it reads.
     */
    private class Comments : CodeHighlighter<Mode> {
        var reads = 0

        override val initialState = Mode.Code

        override fun highlight(
            line: String,
            state: Mode
        ): CodeHighlight<Mode> {
            reads++
            val tokens = mutableListOf<CodeToken>()
            var mode = state
            var at = 0
            while (at < line.length) {
                if (mode == Mode.Comment) {
                    val close = line.indexOf("*/", at)
                    val end = if (close < 0) line.length else close + 2
                    tokens += CodeToken(at, end, CodeTokenKind.Comment)
                    if (close >= 0) mode = Mode.Code
                    at = end
                } else if (line.startsWith("/*", at)) {
                    mode = Mode.Comment
                } else {
                    if (line.startsWith("val", at)) {
                        tokens += CodeToken(at, at + 3, CodeTokenKind.Keyword)
                        at += 2
                    }
                    at++
                }
            }
            return CodeHighlight(tokens, mode)
        }
    }
}
