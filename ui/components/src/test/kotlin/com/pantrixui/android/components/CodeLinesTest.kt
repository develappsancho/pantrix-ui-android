package com.pantrixui.android.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import com.pantrixui.android.components.data.codeblock.CodeBlockPaint
import com.pantrixui.android.components.data.codeblock.CodeLine
import com.pantrixui.android.components.data.codeblock.CodeMark
import com.pantrixui.android.components.data.codeblock.CodeToken
import com.pantrixui.android.components.data.codeblock.CodeTokenKind
import com.pantrixui.android.components.data.codeblock.CodeTone
import com.pantrixui.android.components.data.codeblock.LineSpan
import com.pantrixui.android.components.data.codeblock.codeLines
import com.pantrixui.android.components.data.codeblock.icon
import com.pantrixui.android.components.data.codeblock.lineSpans
import com.pantrixui.android.components.data.codeblock.of
import com.pantrixui.android.components.data.codeblock.written
import com.pantrixui.android.components.data.common.CodeWidth
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * What a code block works out before it draws: the lines of a text and the runs of colour on each, a line as it is
 * written, the colours of a line with a mark, and how wide the code is.
 */
@RunWith(RobolectricTestRunner::class)
class CodeLinesTest {
    /** A line ends at a line feed, at a carriage return, or at the two together, which are one break. */
    @Test
    fun a_text_is_cut_into_its_lines_at_each_kind_of_break() {
        assertEquals(listOf("one", "two", "three", "four"), texts("one\ntwo\r\nthree\rfour"))
        assertEquals(listOf("", "", "x"), texts("\n\r\nx"))
        // A line feed before a carriage return is two breaks, with an empty line between them.
        assertEquals(listOf("a", "", "b"), texts("a\n\rb"))
        val spans = listOf(LineSpan(0, 3), LineSpan(5, 8), LineSpan(9, 9), LineSpan(10, 11))
        assertEquals(spans, "one\r\ntwo\n\nx".lineSpans())
    }

    /** A file ends with a break, and has no empty line after it: the break ends the last line and starts none. */
    @Test
    fun the_break_that_ends_a_text_starts_no_line() {
        assertEquals(listOf("one", "two"), texts("one\ntwo\n"))
        assertEquals(listOf("one", "two"), texts("one\r\ntwo\r\n"))
        assertEquals(listOf("one"), texts("one\r"))
        // Only the last break is the end's: a blank line before it is a line.
        assertEquals(listOf("one", ""), texts("one\n\n"))
        assertEquals(listOf(""), texts("\n"))
    }

    @Test
    fun a_text_of_nothing_is_one_empty_line_and_a_text_of_one_line_is_that_line() {
        assertEquals(listOf(CodeLine("")), codeLines(""))
        assertEquals(listOf(CodeLine("val a = 1")), codeLines("val a = 1"))
    }

    /** A caller counts the letters of the whole text; a line's runs count the letters of the line. */
    @Test
    fun a_token_is_placed_by_the_letters_of_its_own_line() {
        val code = "val a = 1\nval bb = 22"
        val word = CodeTokenKind.Keyword
        val number = CodeTokenKind.Number
        val first = listOf(CodeToken(0, 3, word), CodeToken(8, 9, number))
        val tokens = first + listOf(CodeToken(10, 13, word), CodeToken(19, 21, number))
        assertEquals(
            listOf(
                CodeLine("val a = 1", listOf(CodeToken(0, 3, word), CodeToken(8, 9, number))),
                CodeLine("val bb = 22", listOf(CodeToken(0, 3, word), CodeToken(9, 11, number)))
            ),
            codeLines(code, tokens)
        )
    }

    /** A comment of several lines is one run of the text, and a run of each of the lines it is on. */
    @Test
    fun a_token_that_goes_over_lines_is_cut_into_one_for_each() {
        val code = "a /* one\n two\r\n three */ b\nc"
        val comment = CodeToken(2, code.indexOf(" b"), CodeTokenKind.Comment)
        val lines = codeLines(code, listOf(comment))
        assertEquals(listOf("/* one", " two", " three */"), lines.take(3).map { it.text.cut(it.tokens.single()) })
        assertEquals(emptyList(), lines[3].tokens)
        // What ends a line is no part of it, and a run that holds nothing but that is no run of any line.
        val onTheBreak = codeLines("ab\ncd", listOf(CodeToken(2, 3, CodeTokenKind.Comment)))
        assertEquals(listOf(emptyList(), emptyList()), onTheBreak.map { it.tokens })
    }

    /** Where two runs lie over the same letters the later one colours them: they are kept in the order given. */
    @Test
    fun the_tokens_of_a_line_keep_the_order_they_were_given_in() {
        val whole = CodeToken(4, 16, CodeTokenKind.StringLiteral)
        val inside = CodeToken(8, 12, CodeTokenKind.Plain)
        val first = CodeToken(0, 3, CodeTokenKind.Keyword)
        val line = codeLines("val \"ab \${x} cd\"", listOf(whole, inside, first)).single()
        assertEquals(listOf(whole, inside, first), line.tokens)
    }

    /** A run past the text's end is cut there, and one that holds nothing is no run. */
    @Test
    fun a_token_past_the_text_is_cut_and_one_that_holds_nothing_is_dropped() {
        val code = "abc\ndef"

        fun runs(token: CodeToken): List<List<CodeToken>> = codeLines(code, listOf(token)).map { it.tokens }
        val kind = CodeTokenKind.Type
        assertEquals(listOf(emptyList(), listOf(CodeToken(1, 3, kind))), runs(CodeToken(5, 100, kind)))
        assertEquals(listOf(listOf(CodeToken(0, 2, kind)), emptyList()), runs(CodeToken(-3, 2, kind)))
        assertEquals(listOf(emptyList(), emptyList()), runs(CodeToken(2, 2, kind)))
        assertEquals(listOf(emptyList(), emptyList()), runs(CodeToken(6, 2, kind)))
        assertEquals(listOf(emptyList(), emptyList()), runs(CodeToken(40, 50, kind)))
        // To the very ends of a line, and no further.
        assertEquals(listOf(listOf(CodeToken(0, 3, kind)), listOf(CodeToken(0, 3, kind))), runs(CodeToken(0, 7, kind)))
        assertEquals(listOf(emptyList(), listOf(CodeToken(0, 1, kind))), runs(CodeToken(4, 5, kind)))
        assertEquals(listOf(listOf(CodeToken(2, 3, kind)), emptyList()), runs(CodeToken(2, 4, kind)))
    }

    /** A run is found on its line however many lines the text has: the first, the last, and one between. */
    @Test
    fun a_token_is_found_on_its_line_in_a_text_of_many_lines() {
        val code = List(MANY) { "line $it" }.joinToString("\n")
        val starts = code.lineSpans().map { it.start }
        listOf(0, 1, MANY / 2, MANY - 2, MANY - 1).forEach { line ->
            val token = CodeToken(starts[line], starts[line] + 4, CodeTokenKind.Keyword)
            val lines = codeLines(code, listOf(token))
            assertEquals(listOf(line), lines.indices.filter { lines[it].tokens.isNotEmpty() }, "the run of line $line")
            assertEquals(CodeToken(0, 4, CodeTokenKind.Keyword), lines[line].tokens.single())
        }
    }

    @Test
    fun a_line_without_tokens_is_written_as_its_text_alone() {
        val written = CodeLine("val a = 1").written(PAINT)
        assertEquals("val a = 1", written.text)
        assertEquals(emptyList(), written.spanStyles)
    }

    /** Each run takes the colour of what it is, over the letters it holds, and the text is there once. */
    @Test
    fun each_token_colours_its_letters_in_the_colour_of_its_kind() {
        val text = "@A val b: C = \"d\" + 1; // e"
        val tokens = listOf(
            CodeToken(0, 2, CodeTokenKind.Annotation),
            CodeToken(3, 6, CodeTokenKind.Keyword),
            CodeToken(10, 11, CodeTokenKind.Type),
            CodeToken(14, 17, CodeTokenKind.StringLiteral),
            CodeToken(20, 21, CodeTokenKind.Number),
            CodeToken(21, 22, CodeTokenKind.Punctuation),
            CodeToken(23, 27, CodeTokenKind.Comment),
            CodeToken(7, 8, CodeTokenKind.Plain)
        )
        val written = CodeLine(text, tokens).written(PAINT)
        assertEquals(text, written.text)
        assertEquals(
            listOf(
                "@A" to PAINT.annotation,
                "val" to PAINT.keyword,
                "C" to PAINT.type,
                "\"d\"" to PAINT.string,
                "1" to PAINT.number,
                ";" to PAINT.punctuation,
                "// e" to PAINT.comment,
                "b" to PAINT.text
            ),
            written.spanStyles.map { text.substring(it.start, it.end) to it.item.color }
        )
        assertEquals(KINDS, CodeTokenKind.entries.map { PAINT.of(it) }.toSet().size, "two kinds are written alike")
    }

    /** A comment's colour is a quiet one: it is slanted as well. Nothing else is, a run over a part of one neither. */
    @Test
    fun a_comment_is_slanted_and_a_later_token_over_a_part_of_it_is_upright() {
        val line = CodeLine(
            text = "// see Thing",
            tokens = listOf(CodeToken(0, 12, CodeTokenKind.Comment), CodeToken(7, 12, CodeTokenKind.Type))
        )
        val slants = line.written(PAINT).spanStyles.map { it.item.fontStyle }
        assertEquals(listOf(FontStyle.Italic, FontStyle.Normal), slants)
        val others = CodeTokenKind.entries - CodeTokenKind.Comment
        others.forEach { kind ->
            val style = CodeLine("word", listOf(CodeToken(0, 4, kind))).written(PAINT).spanStyles.single().item
            assertEquals(FontStyle.Normal, style.fontStyle, "a run of $kind")
        }
    }

    @Test
    fun a_token_past_its_line_is_cut_at_the_line_s_end() {
        val kind = CodeTokenKind.Keyword

        fun spans(token: CodeToken): List<Pair<Int, Int>> =
            CodeLine("abcdef", listOf(token)).written(PAINT).spanStyles.map { it.start to it.end }
        assertEquals(listOf(4 to 6), spans(CodeToken(4, 90, kind)))
        assertEquals(listOf(0 to 2), spans(CodeToken(-4, 2, kind)))
        assertEquals(emptyList(), spans(CodeToken(3, 3, kind)))
        assertEquals(emptyList(), spans(CodeToken(5, 1, kind)))
        assertEquals(emptyList(), spans(CodeToken(9, 12, kind)))
        assertEquals(listOf(0 to 6), spans(CodeToken(0, 6, kind)))
    }

    /**
     * A line with a mark is drawn on the soft fill of a role, and nothing but the role's pair is known to read on it:
     * the whole line is written in that. What the line stands in keeps its own colours.
     */
    @Test
    fun a_marked_line_is_written_in_the_pair_of_its_fill() {
        val role = PantrixColors.Light.warning
        val marked = PAINT.on(role)
        val written = CodeTokenKind.entries.map { marked.of(it) } + marked.lineNumber
        assertEquals(List(KINDS + 1) { role.onContainer }, written)
        val kept = Triple(marked.container, marked.border, marked.ring)
        assertEquals(Triple(PAINT.container, PAINT.border, PAINT.ring), kept)
    }

    /** A tone is a role of the theme, each its own, and has the icon an alert of that tone has. */
    @Test
    fun each_tone_is_drawn_in_its_own_role_and_with_an_alert_s_icon() {
        val theme = PantrixColors.Light
        assertEquals(
            listOf(theme.primary, theme.info, theme.success, theme.warning, theme.danger, theme.neutral),
            CodeTone.entries.map { it.of(theme) }
        )
        assertEquals(
            listOf(null, PantrixIcons.Info, PantrixIcons.Success, PantrixIcons.Warning, PantrixIcons.Error, null),
            CodeTone.entries.map { it.icon() }
        )
    }

    @Test
    fun a_mark_has_no_message_and_no_source_until_it_is_given_them() {
        val mark = CodeMark(CodeTone.Info)
        assertNull(mark.message)
        assertNull(mark.source)
        assertEquals(CodeLine(text = "x", tokens = emptyList(), mark = null), CodeLine("x"))
    }

    /** The code is as wide as the widest line that was seen, and a narrower one seen later takes nothing off it. */
    @Test
    fun the_code_s_width_is_the_widest_line_seen_and_no_less_than_it_started_at() {
        val width = CodeWidth(least = 200)
        assertEquals(200, width.pixels)
        width.seen(120)
        assertEquals(200, width.pixels)
        width.seen(260)
        assertEquals(260, width.pixels)
        width.seen(259)
        assertEquals(260, width.pixels)
        width.seen(261)
        assertEquals(261, width.pixels)
        assertEquals(0, CodeWidth(least = 0).pixels)
    }

    private fun texts(code: String): List<String> = codeLines(code).map { it.text }

    private fun String.cut(token: CodeToken): String = substring(token.start, token.end)

    private companion object {
        /** More lines than a search by halves finds in a step or two. */
        const val MANY = 37

        /** How many kinds of token there are. */
        const val KINDS = 10

        /** Colours each told from the others, so that a kind written in another's is seen. */
        val PAINT = CodeBlockPaint(
            container = Color(0xFF000001),
            text = Color(0xFF000002),
            comment = Color(0xFF000003),
            keyword = Color(0xFF000004),
            type = Color(0xFF000005),
            string = Color(0xFF000006),
            number = Color(0xFF000007),
            punctuation = Color(0xFF000008),
            annotation = Color(0xFF000009),
            lineNumber = Color(0xFF00000A),
            border = Color(0xFF00000B),
            ring = Color(0xFF00000C),
            property = Color(0xFF00000D),
            tag = Color(0xFF00000E)
        )
    }
}
