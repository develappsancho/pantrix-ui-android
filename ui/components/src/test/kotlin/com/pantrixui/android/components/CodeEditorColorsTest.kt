package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.codeblock.CodeBlockColors
import com.pantrixui.android.components.data.codeblock.CodeBlockPaint
import com.pantrixui.android.components.data.codeblock.CodeMark
import com.pantrixui.android.components.data.codeblock.CodeToken
import com.pantrixui.android.components.data.codeblock.CodeTokenKind
import com.pantrixui.android.components.data.codeblock.CodeTone
import com.pantrixui.android.components.data.codeblock.of
import com.pantrixui.android.components.data.codeblock.orTheme
import com.pantrixui.android.components.data.codeeditor.CodeEditorColors
import com.pantrixui.android.components.data.codeeditor.CodeEditorPaint
import com.pantrixui.android.components.data.codeeditor.CodeEditorState
import com.pantrixui.android.components.data.codeeditor.CodeHighlight
import com.pantrixui.android.components.data.codeeditor.CodeHighlighter
import com.pantrixui.android.components.data.codeeditor.CodeRangeMark
import com.pantrixui.android.components.data.codeeditor.CodeRangeStyle
import com.pantrixui.android.components.data.codeeditor.CodeSearch
import com.pantrixui.android.components.data.codeeditor.PantrixCodeEditor
import com.pantrixui.android.components.data.codeeditor.orTheme
import com.pantrixui.android.components.elements.button.PantrixButton
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * What a code editor is drawn in, in [TOLD_APART]: the theme's colours where it is given none, its own where it is,
 * a disabled editor's code, the edge with and without the focus; a line's band and bar in its tone's role, a
 * stretch's wavy line and the dot before its line in the role's own colour, on the lines the editor draws and on the
 * window's.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CodeEditorColorsTest {
    /**
     * A line with a mark is drawn on the soft fill of its tone's role from one side to the other, with a bar in the
     * role's colour down its left edge; the lines without one are not.
     */
    @Test
    fun a_marked_line_is_drawn_on_its_tone_s_fill_with_a_bar() = runComposeUiTest {
        var tone by mutableIntStateOf(0)
        val state = CodeEditorState("one\ntwo\nthree")
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixCodeEditor(
                    state = state,
                    modifier = Modifier.width(240.dp).height(120.dp),
                    lineMarks = mapOf(1 to CodeMark(CodeTone.entries[tone])),
                    tagKey = "marked"
                )
            }
        }
        CodeTone.entries.forEachIndexed { index, each ->
            tone = index
            waitForIdle()
            val role = each.of(TOLD_APART)
            val lines = drawnAs(LINES)
            val second = rowOf(1)
            assertClose(role.color, lines[1, second.center.y], "the bar of $each, at the line's left")
            assertClose(role.container, lines[lines.width - 4, second.center.y], "the band of $each, at its right")
            assertNull(lines.boundsOf(role.container, within = rowOf(2).copy(left = 0, right = 8)), "the next line")
        }
    }

    /** A stretch is underlined by a wavy line in its tone's colour, and its line carries a dot before the code. */
    @Test
    fun a_stretch_is_underlined_in_its_tone_s_colour_and_its_line_carries_a_dot() = runComposeUiTest {
        val state = CodeEditorState("one\ntwo words here\nthree")
        val stretch = CodeRangeMark(state.lineStart(1) + 4, state.lineStart(1) + 9, CodeMark(CodeTone.Danger))
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixCodeEditor(
                    state = state,
                    modifier = Modifier.width(240.dp).height(120.dp),
                    rangeMarks = listOf(stretch),
                    tagKey = "marked"
                )
            }
        }
        val danger = TOLD_APART.danger.color
        val lines = drawnAs(LINES)
        val row = rowOf(1)
        // The code starts some 33dp in: the line number, and the gap the dot stands in.
        val code = row.copy(left = CODE_FROM)
        val wave = assertNotNull(lines.boundsOf(danger, within = code), "the wavy line")
        assertTrue(wave.top >= row.top + row.height / 2, "the wavy line is under the words, at ${wave.top} in $row")
        val dot = assertNotNull(lines.boundsOf(danger, within = row.copy(right = CODE_FROM)), "the dot")
        assertTrue(dot.center.y in row.top until row.bottom, "the dot stands on the line")
        assertNull(lines.boundsOf(danger, within = rowOf(0)), "something in the danger colour on the line before")
        assertNull(lines.boundsOf(danger, within = rowOf(2)), "something in the danger colour on the line after")
    }

    /**
     * A marked line is written in the one colour the theme pairs with its band, whatever its parts are, the first line
     * as any other. The lines beside it keep their parts' colours.
     */
    @Test
    fun a_marked_line_is_written_in_the_one_colour_of_its_band() = runComposeUiTest {
        var marked by mutableIntStateOf(1)
        val state = CodeEditorState("WWW WWW\nWWW WWW\nWWW WWW")
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixCodeEditor(
                    state = state,
                    modifier = Modifier.width(240.dp).height(120.dp),
                    highlighter = SecondWordAString,
                    lineMarks = mapOf(marked to CodeMark(CodeTone.Warning)),
                    colors = CodeEditorColors(string = OWN_TEAL),
                    tagKey = "marked"
                )
            }
        }
        for (line in listOf(1, 0)) {
            marked = line
            waitForIdle()
            val lines = drawnAs(LINES)
            val code = rowOf(line).copy(left = CODE_FROM)
            assertNull(lines.boundsOf(OWN_TEAL, within = code), "a part's own colour on the marked line $line")
            val written = assertNotNull(lines.boundsOf(TOLD_APART.warning.onContainer, within = code), "line $line")
            val part = assertNotNull(lines.boundsOf(OWN_TEAL, within = rowOf(2)), "a part of the line beside it")
            assertTrue(written.width > part.width, "the whole line: $written, a part of which is $part")
        }
    }

    /**
     * The caret's band lies under a stretch's wavy line and its line's dot, in a colour of the test's own, solid,
     * which would cover them: with the caret in the stretch, both are drawn in its tone's colour.
     */
    @Test
    fun the_caret_s_band_lies_under_a_stretch_s_wavy_line_and_its_dot() = runComposeUiTest {
        val state = CodeEditorState("one\ntwo words here\nthree", initialSelection = TextRange(10))
        val stretch = CodeRangeMark(state.lineStart(1) + 4, state.lineStart(1) + 9, CodeMark(CodeTone.Danger))
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixCodeEditor(
                    state = state,
                    modifier = Modifier.width(240.dp).height(120.dp),
                    rangeMarks = listOf(stretch),
                    colors = CodeEditorColors(currentLine = OWN_TEAL),
                    tagKey = "marked"
                )
            }
        }
        onNodeWithTag("CodeEditor_marked").requestFocus()
        waitForIdle()
        val lines = drawnAs(LINES)
        val row = rowOf(1)
        assertClose(OWN_TEAL, lines[lines.width - BAR, row.center.y], "the caret's band")
        assertNotNull(lines.boundsOf(TOLD_APART.danger.color, within = row.copy(left = CODE_FROM)), "the wavy line")
        assertNotNull(lines.boundsOf(TOLD_APART.danger.color, within = row.copy(right = CODE_FROM)), "the dot")
    }

    /**
     * The caret's line is on its band only while the editor has the focus and its caret is drawn, whether the text
     * can be written or only read; without the focus no line is.
     */
    @Test
    fun the_caret_s_line_is_on_its_band_only_with_the_focus() = runComposeUiTest {
        var readOnly by mutableStateOf(false)
        val state = CodeEditorState("one\ntwo\nthree")
        setKeyboardContent {
            ColorPage(colors = TOLD_APART) {
                Column {
                    PantrixCodeEditor(
                        state = state,
                        modifier = Modifier.width(240.dp).height(120.dp),
                        readOnly = readOnly,
                        colors = CodeEditorColors(currentLine = OWN_TEAL),
                        tagKey = "marked"
                    )
                    PantrixButton(text = "Away", onClick = {}, tagKey = "away")
                }
            }
        }
        for (only in listOf(false, true)) {
            readOnly = only
            onNodeWithTag("Button_away").requestFocus()
            waitForIdle()
            assertNull(drawnAs(LINES).boundsOf(OWN_TEAL), "the caret's band without the focus, read only: $only")
            onNodeWithTag("CodeEditor_marked").requestFocus()
            waitForIdle()
            val lines = drawnAs(LINES)
            assertClose(OWN_TEAL, lines[lines.width - BAR, rowOf(0).center.y], "with the focus, read only: $only")
        }
    }

    /** Without line numbers, the dot of a stretch's line stands in the room before the code, and not over it. */
    @Test
    fun without_numbers_the_dot_stands_before_the_code() = runComposeUiTest {
        val state = CodeEditorState("one\ntwo words here\nthree")
        val stretch = CodeRangeMark(state.lineStart(1) + 4, state.lineStart(1) + 9, CodeMark(CodeTone.Danger))
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixCodeEditor(
                    state = state,
                    modifier = Modifier.width(240.dp).height(120.dp),
                    rangeMarks = listOf(stretch),
                    lineNumbers = false,
                    tagKey = "marked"
                )
            }
        }
        val row = rowOf(1)
        // The code starts 12dp in, past the side's room.
        val room = row.copy(right = 12 * PIXELS)
        val dot = assertNotNull(drawnAs(LINES).boundsOf(TOLD_APART.danger.color, within = room), "the dot")
        assertTrue(dot.right <= 12 * PIXELS, "the dot reaches into the code: $dot")
        assertTrue(dot.center.y in row.top until row.bottom, "the dot stands on the line")
    }

    /**
     * A marked line stays on its mark's band with the caret on it, with the focus and without; the caret's band is
     * drawn on a line without a mark of its own. The caret's band is a colour of the test's own, solid, which would
     * cover the mark's. The editor is one to be read, as a comparison's is, and shows no row of keys with the focus.
     */
    @Test
    fun a_marked_line_stays_on_its_band_with_the_caret_on_it() = runComposeUiTest {
        val state = CodeEditorState("one\ntwo\nthree", initialSelection = TextRange(5))
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixCodeEditor(
                    state = state,
                    modifier = Modifier.width(240.dp).height(120.dp),
                    lineMarks = mapOf(1 to CodeMark(CodeTone.Warning)),
                    readOnly = true,
                    colors = CodeEditorColors(currentLine = OWN_TEAL),
                    tagKey = "marked"
                )
            }
        }
        val band = TOLD_APART.warning.container
        val unfocused = drawnAs(LINES)
        assertClose(band, unfocused[unfocused.width - BAR, rowOf(1).center.y], "the mark's band under the caret")
        assertNull(unfocused.boundsOf(OWN_TEAL), "the caret's band over a marked line")
        onNodeWithTag("CodeEditor_marked").requestFocus()
        waitForIdle()
        assertNull(drawnAs(LINES).boundsOf(OWN_TEAL), "the caret's band over a marked line, with the focus")
        state.selection = TextRange(state.lineStart(2))
        waitForIdle()
        val plain = drawnAs(LINES)
        // Clear of the edge, which is wider with the focus and covers the lines' outermost pixels.
        assertClose(OWN_TEAL, plain[plain.width - BAR, rowOf(2).center.y], "the caret's band on a line without a mark")
        assertClose(band, plain[plain.width - BAR, rowOf(1).center.y], "the mark's band")
    }

    /** A mark that gives its bar a tone of its own is drawn on its own tone's band, with the bar in the other. */
    @Test
    fun a_mark_s_bar_is_drawn_in_its_own_tone_on_the_mark_s_band() = runComposeUiTest {
        val state = CodeEditorState("one\ntwo\nthree")
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixCodeEditor(
                    state = state,
                    modifier = Modifier.width(240.dp).height(120.dp),
                    lineMarks = mapOf(1 to CodeMark(CodeTone.Warning, bar = CodeTone.Primary)),
                    tagKey = "marked"
                )
            }
        }
        val lines = drawnAs(LINES)
        val y = rowOf(1).center.y
        assertClose(TOLD_APART.primary.color, lines[1, y], "the bar, in its own tone")
        assertClose(TOLD_APART.warning.container, lines[lines.width - 4, y], "the band, in the mark's")
        assertNull(lines.boundsOf(TOLD_APART.warning.color, within = rowOf(1)), "the mark's own colour on the line")
    }

    /**
     * A mark that shows no bar is drawn on its band alone, from the line's left edge: neither its tone's colour nor
     * the one given to its bar is drawn on the line, where a mark beside it still has its bar.
     */
    @Test
    fun a_mark_without_a_bar_is_drawn_on_its_band_alone() = runComposeUiTest {
        val state = CodeEditorState("one\ntwo\nthree")
        val bare = CodeMark(CodeTone.Warning, bar = CodeTone.Primary, showBar = false)
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixCodeEditor(
                    state = state,
                    modifier = Modifier.width(240.dp).height(120.dp),
                    lineMarks = mapOf(1 to bare, 2 to CodeMark(CodeTone.Warning)),
                    tagKey = "marked"
                )
            }
        }
        val lines = drawnAs(LINES)
        assertClose(TOLD_APART.warning.container, lines[1, rowOf(1).center.y], "the band, at the line's left edge")
        assertNull(lines.boundsOf(TOLD_APART.primary.color, within = rowOf(1)), "the bar's tone on the line")
        assertNull(lines.boundsOf(TOLD_APART.warning.color, within = rowOf(1)), "the mark's own colour on the line")
        assertClose(TOLD_APART.warning.color, lines[1, rowOf(2).center.y], "the bar of the mark that shows one")
    }

    /**
     * A highlighted stretch is drawn on a fill of its tone's colour, three tenths of it over the editor's own, from
     * where it starts and as tall as the words; it has no wavy line, and its line no dot.
     */
    @Test
    fun a_highlighted_stretch_is_filled_with_no_wavy_line_and_no_dot() = runComposeUiTest {
        val state = CodeEditorState("one\ntwo words here\nthree")
        val start = state.lineStart(1) + 4
        val stretch = CodeRangeMark(start, start + 5, CodeMark(CodeTone.Danger), style = CodeRangeStyle.Highlight)
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixCodeEditor(
                    state = state,
                    modifier = Modifier.width(240.dp).height(120.dp),
                    rangeMarks = listOf(stretch),
                    tagKey = "marked"
                )
            }
        }
        val danger = TOLD_APART.danger.color
        val fill = danger.copy(alpha = HIGHLIGHT).compositeOver(TOLD_APART.surface)
        val lines = drawnAs(LINES)
        val row = rowOf(1)
        val filled = assertNotNull(lines.boundsOf(fill, within = row), "the fill")
        val before = row.copy(left = CODE_FROM, right = filled.left)
        assertNotNull(lines.boundsOf(TOLD_APART.textPrimary, within = before), "the line's words before the fill")
        assertTrue(filled.height >= row.height * 3 / 4, "the fill is as tall as the words: $filled in $row")
        assertNull(lines.boundsOf(danger), "a wavy line or a dot in the danger colour")
        assertNull(lines.boundsOf(fill, within = rowOf(0)), "the fill on the line before")
    }

    /**
     * The current stretch is drawn on a highlighted stretch's fill, with a frame round it in its tone's colour: the
     * one among several alike that the screen is at. Its line has no dot.
     */
    @Test
    fun the_current_stretch_is_framed_in_its_tone_s_colour() = runComposeUiTest {
        val state = CodeEditorState("one\ntwo words here\nthree")
        val start = state.lineStart(1) + 4
        val stretch = CodeRangeMark(start, start + 5, CodeMark(CodeTone.Danger), style = CodeRangeStyle.Current)
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixCodeEditor(
                    state = state,
                    modifier = Modifier.width(240.dp).height(120.dp),
                    rangeMarks = listOf(stretch),
                    tagKey = "marked"
                )
            }
        }
        val danger = TOLD_APART.danger.color
        val fill = danger.copy(alpha = HIGHLIGHT).compositeOver(TOLD_APART.surface)
        val lines = drawnAs(LINES)
        val row = rowOf(1)
        val filled = assertNotNull(lines.boundsOf(fill, within = row), "the fill")
        val frame = assertNotNull(lines.boundsOf(danger, within = row), "the frame")
        // A browser rounds the frame's edge and the fill's a pixel apart.
        assertTrue(
            frame.left <= filled.left + 1 && frame.right >= filled.right - 1 && frame.top <= filled.top + 1,
            "the frame round the fill: $frame, $filled"
        )
        assertTrue(frame.height >= row.height * 3 / 4, "the frame is as tall as the words: $frame in $row")
        assertNull(lines.boundsOf(danger, within = row.copy(right = CODE_FROM)), "a dot before the line")
        assertNull(lines.boundsOf(danger, within = rowOf(0)), "the frame on the line before")
    }

    /**
     * A mark's sign stands at the start of the room before the code, before its line's number, in what the theme
     * pairs with the band; every line's code moves on by the room the signs take, and back once no mark has one.
     */
    @Test
    fun a_sign_stands_before_the_number_and_the_code_makes_room_for_it() = runComposeUiTest {
        var sign by mutableStateOf<String?>(null)
        val state = CodeEditorState("one\ntwo\nthree")
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixCodeEditor(
                    state = state,
                    modifier = Modifier.width(240.dp).height(120.dp),
                    lineMarks = mapOf(1 to CodeMark(CodeTone.Success, gutter = sign)),
                    tagKey = "marked"
                )
            }
        }
        val words = { lines: PixelMap ->
            assertNotNull(lines.boundsOf(TOLD_APART.textPrimary, within = rowOf(0)), "the first line's words").left
        }
        val unsigned = words(drawnAs(LINES))
        sign = "+"
        waitForIdle()
        val lines = drawnAs(LINES)
        val row = rowOf(1)
        val number = assertNotNull(lines.boundsOf(TOLD_APART.textSecondary, within = row), "the marked line's number")
        val drawn = lines.boundsOf(TOLD_APART.success.onContainer, within = row.copy(right = number.left))
        val mark = assertNotNull(drawn, "the sign, before the number")
        assertTrue(mark.left >= SIDE, "the sign stands past the side's room: $mark")
        assertTrue(words(lines) > unsigned, "the code moves on by the signs' room")
        sign = null
        waitForIdle()
        assertEquals(unsigned, words(drawnAs(LINES)), "the code is back where it was")
    }

    /** A line outside the window carries its mark's sign and its bar's own tone, as a line of the window does. */
    @Test
    fun a_drawn_line_carries_its_sign_and_its_bar_s_tone() = runComposeUiTest {
        val state = CodeEditorState((1..300).joinToString("\n") { "line $it" })
        val mark = CodeMark(CodeTone.Success, bar = CodeTone.Primary, gutter = "+")
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixCodeEditor(
                    state = state,
                    modifier = Modifier.width(240.dp).height(120.dp),
                    lineMarks = mapOf(200 to mark),
                    tagKey = "marked"
                )
            }
        }
        state.revealLines(200..200)
        waitForIdle()
        val line = drawnAs("CodeEditor_marked.Line_201")
        assertClose(TOLD_APART.primary.color, line[1, line.height / 2], "the bar, in its own tone")
        assertClose(TOLD_APART.success.container, line[line.width - 4, line.height / 2], "the band, in the mark's")
        val sign = line.boundsOf(TOLD_APART.success.onContainer, within = IntRect(0, 0, SIDE + SIGN, line.height))
        assertNotNull(sign, "the sign, at the start of the room before the code")
    }

    /**
     * While the editor has the focus, the bracket by the caret and the one it pairs with are drawn round, and no other
     * character is.
     */
    @Test
    fun the_bracket_by_the_caret_and_its_pair_are_drawn_round() = runComposeUiTest {
        val state = CodeEditorState("one\nf(x, y)\nthree", initialSelection = TextRange(6))
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixCodeEditor(
                    state = state,
                    modifier = Modifier.width(240.dp).height(120.dp),
                    // No row of keys under the lines once the editor has the focus: its room is the lines'.
                    keyRow = emptyList(),
                    colors = CodeEditorColors(matchingBracket = EDGE),
                    tagKey = "marked"
                )
            }
        }
        assertNull(drawnAs(LINES).boundsOf(EDGE), "an edge before the editor has the focus")
        onNodeWithTag("CodeEditor_marked").requestFocus()
        waitForIdle()
        val lines = drawnAs(LINES)
        val row = rowOf(1)
        val edges = assertNotNull(lines.boundsOf(EDGE, within = row.copy(left = CODE_FROM)), "the edges")
        val open = assertNotNull(lines.boundsOf(EDGE, within = row.copy(right = edges.left + 2 * PIXELS)), "the first")
        assertTrue(edges.width > open.width * 4, "the second edge stands further on, past the words: $edges, $open")
        assertNull(lines.boundsOf(EDGE, within = rowOf(0)), "an edge on the line before")
        assertNull(lines.boundsOf(EDGE, within = rowOf(2)), "an edge on the line after")
    }

    /**
     * While the find bar is open, each match is drawn on a fill, and the line it is on carries a tick on the scroll
     * bar; once it is closed, neither is drawn.
     */
    @Test
    fun the_matches_are_filled_and_ticked_on_the_scroll_bar() = runComposeUiTest {
        val state = CodeEditorState("one\ntwo one\nthree")
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixCodeEditor(
                    state = state,
                    modifier = Modifier.width(240.dp).height(180.dp),
                    colors = CodeEditorColors(match = EDGE),
                    tagKey = "marked"
                )
            }
        }
        state.find.search = CodeSearch("one")
        state.find.open()
        waitForIdle()
        val lines = drawnAs(LINES)
        val code = { line: Int -> IntRect(CODE_FROM, OVER + ROW * line, lines.width - BAR, OVER + ROW * (line + 1)) }
        // The first match is selected, and drawn under the selection: the second is the match's fill alone.
        assertNotNull(lines.boundsOf(EDGE, within = code(1)), "the fill of the second match")
        val strip = IntRect(lines.width - BAR, 0, lines.width, lines.height)
        val ticks = assertNotNull(lines.boundsOf(EDGE, within = strip), "the ticks")
        assertTrue(ticks.top < lines.height / 2, "the ticks of the first two of three lines stand high: $ticks")
        state.find.close()
        waitForIdle()
        assertNull(drawnAs(LINES).boundsOf(EDGE), "a match drawn after the bar was closed")
    }

    /**
     * An editor given no colours of its own is drawn in the theme's: its code as a code block's, its edge as a
     * field's, the edge with the focus, the caret and the selection in the primary role, the band of the caret's line
     * and the edge round a bracket a share of the text's colour, and the fill of a match a share of the warning role's.
     */
    @Test
    fun an_editor_given_no_colours_is_drawn_in_the_theme_s() = runComposeUiTest {
        lateinit var none: CodeEditorPaint
        lateinit var empty: CodeEditorPaint
        lateinit var code: CodeBlockPaint
        var faint = 0f
        setContent {
            TestTheme(colors = TOLD_APART) {
                none = (null as CodeEditorColors?).orTheme()
                empty = CodeEditorColors().orTheme()
                code = CodeBlockColors().orTheme()
                faint = LocalTextSelectionColors.current.backgroundColor.alpha
            }
        }
        val primary = TOLD_APART.primary.color
        val expected = CodeEditorPaint(
            code = code,
            border = TOLD_APART.border,
            focusedBorder = primary,
            currentLine = code.text.copy(alpha = code.text.alpha * 0.06f),
            cursor = primary,
            selection = primary.copy(alpha = faint),
            matchingBracket = code.text.copy(alpha = code.text.alpha * 0.5f),
            match = TOLD_APART.warning.color.copy(alpha = 0.3f)
        )
        assertEquals(expected, none)
        assertEquals(expected, empty)
    }

    /** A colour that is set is used, and the rest stay the theme's: the selection follows a caret given its own. */
    @Test
    fun a_colour_that_is_set_is_used_and_the_rest_stay_the_theme_s() = runComposeUiTest {
        val given = listOf(
            CodeEditorColors(keyword = OWN_ORANGE),
            CodeEditorColors(border = OWN_BROWN),
            CodeEditorColors(focusedBorder = OWN_PINK),
            CodeEditorColors(currentLine = OWN_TEAL),
            CodeEditorColors(cursor = OWN_PURPLE),
            CodeEditorColors(selection = OWN_AMBER),
            CodeEditorColors(matchingBracket = OWN_TEAL),
            CodeEditorColors(match = OWN_PINK)
        )
        lateinit var theme: CodeEditorPaint
        lateinit var keyword: CodeBlockPaint
        lateinit var painted: List<CodeEditorPaint>
        var faint = 0f
        setContent {
            TestTheme(colors = TOLD_APART) {
                theme = (null as CodeEditorColors?).orTheme()
                keyword = CodeBlockColors(keyword = OWN_ORANGE).orTheme()
                painted = given.map { it.orTheme() }
                faint = LocalTextSelectionColors.current.backgroundColor.alpha
            }
        }
        val expected = listOf(
            theme.copy(code = keyword),
            theme.copy(border = OWN_BROWN),
            theme.copy(focusedBorder = OWN_PINK),
            theme.copy(currentLine = OWN_TEAL),
            theme.copy(cursor = OWN_PURPLE, selection = OWN_PURPLE.copy(alpha = faint)),
            theme.copy(selection = OWN_AMBER),
            theme.copy(matchingBracket = OWN_TEAL),
            theme.copy(match = OWN_PINK)
        )
        assertEquals(expected, painted)
    }

    /** A disabled editor writes all its code and its line numbers in the theme's colour for what cannot be used. */
    @Test
    fun a_disabled_editor_is_written_in_the_disabled_colour() = runComposeUiTest {
        lateinit var disabled: CodeEditorPaint
        setContent {
            ColorPage(colors = TOLD_APART) {
                disabled = (null as CodeEditorColors?).orTheme(enabled = false)
                PantrixCodeEditor(
                    state = CodeEditorState("val total = 1"),
                    modifier = Modifier.width(240.dp).height(120.dp),
                    enabled = false,
                    tagKey = "marked"
                )
            }
        }
        val code = disabled.code
        val written = CodeTokenKind.entries.map { code.of(it) } + code.text + code.lineNumber
        assertEquals(setOf(TOLD_APART.textDisabled), written.toSet())
        val lines = drawnAs(LINES)
        assertTrue(lines.shows(TOLD_APART.textDisabled), "the code in the disabled colour")
        assertFalse(lines.shows(TOLD_APART.textPrimary), "the code in the text's colour")
    }

    /** The edge round an editor is the theme's border, and its primary role while the editor has the focus. */
    @Test
    fun the_edge_is_the_border_and_the_primary_role_while_the_editor_has_the_focus() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixCodeEditor(
                    state = CodeEditorState("one"),
                    modifier = Modifier.width(240.dp).height(120.dp),
                    keyRow = emptyList(),
                    tagKey = "marked"
                )
            }
        }
        val before = onRoot().captureToImage().toPixelMap()
        assertTrue(before.shows(TOLD_APART.border), "the edge in the border's colour")
        assertFalse(before.shows(TOLD_APART.primary.color), "the primary role before the focus")
        onNodeWithTag("CodeEditor_marked").requestFocus()
        waitForIdle()
        assertTrue(onRoot().captureToImage().toPixelMap().shows(TOLD_APART.primary.color), "the edge with the focus")
    }

    private companion object {
        /** The edge round a bracket, in a colour nothing else is drawn in. */
        val EDGE = Color(0xFF00C2FF)

        const val LINES = "CodeEditor_marked.Lines_window"

        /** The page has four pixels to a dp. */
        const val PIXELS = 4

        /** The strip along the lines' right edge that the scroll bar stands in: 12dp. */
        const val BAR = 12 * PIXELS

        /** The room over the first line: Android's 8dp. */
        const val OVER = 8 * PIXELS

        /** A line of the code type on Android: 20dp of words and 2dp over and under them. */
        const val ROW = 24 * PIXELS

        /** Past the line number and the gap of a text of no more than nine lines: 40dp. */
        const val CODE_FROM = 40 * PIXELS

        /** The room at the lines' left side: 12dp. */
        const val SIDE = 12 * PIXELS

        /** As wide as a sign of one character of the code type, and some. */
        const val SIGN = 12 * PIXELS

        /** How strong a highlighted stretch's fill is: a share of its tone's colour. */
        const val HIGHLIGHT = 0.28f

        /** The pixels of the line at [index], across the lines' whole width. */
        fun rowOf(index: Int): IntRect = IntRect(0, OVER + ROW * index, 240 * PIXELS - 8, OVER + ROW * (index + 1))
    }
}

/** Colours each line from its fifth letter on, its second word, as a string. */
private object SecondWordAString : CodeHighlighter<Unit> {
    override val initialState = Unit

    override fun highlight(
        line: String,
        state: Unit
    ): CodeHighlight<Unit> {
        val word = CodeToken(SECOND_WORD, line.length, CodeTokenKind.StringLiteral)
        return CodeHighlight(listOf(word).filter { it.start < it.end }, state)
    }
}

private const val SECOND_WORD = 4
