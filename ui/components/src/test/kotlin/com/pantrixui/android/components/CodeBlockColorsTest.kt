package com.pantrixui.android.components

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.codeblock.CodeBlockColors
import com.pantrixui.android.components.data.codeblock.CodeBlockPaint
import com.pantrixui.android.components.data.codeblock.CodeBlockStyle
import com.pantrixui.android.components.data.codeblock.CodeMark
import com.pantrixui.android.components.data.codeblock.CodeToken
import com.pantrixui.android.components.data.codeblock.CodeTokenKind
import com.pantrixui.android.components.data.codeblock.CodeTone
import com.pantrixui.android.components.data.codeblock.codeLines
import com.pantrixui.android.components.data.codeblock.of
import com.pantrixui.android.components.data.codeblock.orTheme
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * What a code block is drawn in: the theme's colours where it is given none, its own where it is, the one colour
 * that reads on a fill, and the soft fill and the bar of a mark. The colours are worked out first and looked for in
 * the drawing after: each test of a drawing says which part it is for.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CodeBlockColorsTest {
    /**
     * In [TOLD_APART], where a text's colour, the second text's and the divider's are each a colour no other role
     * has: what no token colours is a text, comments, punctuation and the line numbers the second text, and each
     * other kind of token one of the roles.
     */
    @Test
    fun a_block_given_no_colours_is_drawn_in_the_theme_s() = runComposeUiTest {
        lateinit var none: CodeBlockPaint
        lateinit var empty: CodeBlockPaint
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: CodeBlockColors? = null
                none = nothing.orTheme()
                empty = CodeBlockColors().orTheme()
            }
        }
        assertEquals(THEME, none)
        assertEquals(THEME, empty)
        // The quiet colour is the comments', the punctuation's and the numbers'; a property is drawn as a type and a
        // tag as a keyword. No other two parts share one.
        val told = CodeTokenKind.entries.map { THEME.of(it) } + THEME.lineNumber + THEME.border + THEME.container
        assertEquals(told.size - 4, told.toSet().size, "two parts of the theme's paint are one colour")
        assertEquals(THEME.type, THEME.property)
        assertEquals(THEME.keyword, THEME.tag)
    }

    @Test
    fun a_colour_that_is_set_is_used_and_the_rest_stay_the_theme_s() = runComposeUiTest {
        val given = listOf(
            CodeBlockColors(text = OWN_PURPLE),
            CodeBlockColors(comment = OWN_TEAL),
            CodeBlockColors(keyword = OWN_ORANGE),
            CodeBlockColors(type = OWN_PINK),
            CodeBlockColors(string = OWN_AMBER),
            CodeBlockColors(number = OWN_BROWN),
            CodeBlockColors(punctuation = OWN_PINK),
            CodeBlockColors(annotation = OWN_TEAL),
            CodeBlockColors(lineNumber = OWN_ORANGE),
            CodeBlockColors(border = OWN_BROWN),
            CodeBlockColors(property = OWN_PURPLE),
            CodeBlockColors(tag = OWN_AMBER)
        )
        lateinit var painted: List<CodeBlockPaint>
        setContent { TestTheme(colors = TOLD_APART) { painted = given.map { it.orTheme() } } }
        val expected = listOf(
            THEME.copy(text = OWN_PURPLE),
            THEME.copy(comment = OWN_TEAL),
            // A tag is drawn as a keyword until it is given a colour of its own, and a property as a type.
            THEME.copy(keyword = OWN_ORANGE, tag = OWN_ORANGE),
            THEME.copy(type = OWN_PINK, property = OWN_PINK),
            THEME.copy(string = OWN_AMBER),
            THEME.copy(number = OWN_BROWN),
            THEME.copy(punctuation = OWN_PINK),
            THEME.copy(annotation = OWN_TEAL),
            THEME.copy(lineNumber = OWN_ORANGE),
            THEME.copy(border = OWN_BROWN),
            THEME.copy(property = OWN_PURPLE),
            THEME.copy(tag = OWN_AMBER)
        )
        assertEquals(expected, painted)
    }

    /**
     * On a fill the theme's colours for the kinds are not known to read. A fill that is a role's writes all the code
     * in what the role pairs with it; one no role has writes it in the theme's text colour. The theme's own grounds,
     * given, are grounds still.
     */
    @Test
    fun a_fill_writes_the_code_in_the_one_colour_that_reads_on_it() = runComposeUiTest {
        val primary = TOLD_APART.primary
        val given = listOf(
            CodeBlockColors(container = primary.color),
            CodeBlockColors(container = primary.container),
            CodeBlockColors(container = OWN_TEAL),
            CodeBlockColors(container = TOLD_APART.surface),
            CodeBlockColors(container = TOLD_APART.background),
            // A colour that is given is used on a fill too, and a text colour of the block's own is the one the
            // rest is written in.
            CodeBlockColors(container = primary.color, keyword = OWN_AMBER),
            CodeBlockColors(container = primary.color, text = OWN_PINK)
        )
        lateinit var painted: List<CodeBlockPaint>
        setContent { TestTheme(colors = TOLD_APART) { painted = given.map { it.orTheme() } } }
        val expected = listOf(
            THEME.written(primary.onColor).copy(container = primary.color),
            THEME.written(primary.onContainer).copy(container = primary.container),
            THEME.written(TOLD_APART.textPrimary).copy(container = OWN_TEAL),
            THEME,
            THEME.copy(container = TOLD_APART.background),
            THEME.written(primary.onColor).copy(container = primary.color, keyword = OWN_AMBER, tag = OWN_AMBER),
            THEME.written(OWN_PINK).copy(container = primary.color)
        )
        assertEquals(expected, painted)
    }

    /**
     * A block with a transparent fill stands on what is behind it. On a fill that gives what stands on it a colour,
     * it is written in that colour; on a ground it keeps the theme's colours. A block with its own fill covers what
     * is behind it, and is the theme's wherever it stands.
     */
    @Test
    fun without_a_fill_of_its_own_a_block_is_written_as_what_stands_around_it_is() = runComposeUiTest {
        val bare = CodeBlockColors(container = Color.Transparent)
        lateinit var onAGround: CodeBlockPaint
        lateinit var onAFill: CodeBlockPaint
        lateinit var covered: CodeBlockPaint
        lateinit var told: CodeBlockPaint
        setContent {
            TestTheme(colors = TOLD_APART) {
                onAGround = bare.orTheme()
                ProvidePantrixContentColor(OWN_PINK) {
                    val nothing: CodeBlockColors? = null
                    onAFill = bare.orTheme()
                    covered = nothing.orTheme()
                    told = bare.copy(string = OWN_AMBER).orTheme()
                }
            }
        }
        assertEquals(THEME.copy(container = Color.Transparent), onAGround)
        val around = THEME.written(OWN_PINK).copy(container = Color.Transparent)
        assertEquals(around, onAFill)
        assertEquals(THEME, covered)
        assertEquals(around.copy(string = OWN_AMBER), told)
    }

    /** The tokens a block is given are written in the colours the block has for their kinds, and a comment slanted. */
    @Test
    fun the_tokens_of_a_block_are_written_in_its_colours() = runComposeUiTest {
        var colors by mutableStateOf<CodeBlockColors?>(null)
        setContent { ColorPage(colors = TOLD_APART) { Code(code = KINDS, tokens = TOKENS, colors = colors) } }
        listOf(null to THEME, OWN to OWN.asPaint()).forEach { (given, paint) ->
            colors = given
            waitForIdle()
            val written = onNodeWithText(KINDS, useUnmergedTree = true).textLayout().layoutInput
            assertEquals(paint.text, written.style.color, "what no token colours")
            assertEquals(
                listOf(
                    "@A" to paint.annotation,
                    "val" to paint.keyword,
                    "C" to paint.type,
                    "\"d\"" to paint.string,
                    "1" to paint.number,
                    ";" to paint.punctuation,
                    "p" to paint.property,
                    "t" to paint.tag,
                    "//e" to paint.comment
                ),
                written.text.spanStyles.map { KINDS.substring(it.start, it.end) to it.item.color }
            )
            assertEquals(FontStyle.Italic, written.text.spanStyles.last().item.fontStyle)
        }
    }

    /**
     * The fill behind the header and the lines, the edge around them and the line under the header; the title in the
     * text's colour; the language, the header's icon, the button's icon and the line numbers in the quiet one.
     */
    @Test
    fun the_fill_the_edge_the_header_and_the_numbers_are_drawn_in_their_colours() = runComposeUiTest {
        var colors by mutableStateOf<CodeBlockColors?>(null)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Code(
                    code = "a",
                    title = "A",
                    language = "K",
                    icon = PantrixIcons.Folder,
                    lineNumbers = true,
                    colors = colors
                )
            }
        }
        listOf(null to THEME, OWN to OWN.asPaint()).forEach { (given, paint) ->
            colors = given
            waitForIdle()
            val block = drawnAs(CODE_BLOCK)
            assertClose(paint.border, block[block.width / 2, 1], "the edge, at the middle of the top")
            assertClose(paint.border, block[1, block.height / 2], "the edge, at the middle of the left")
            assertClose(paint.container, block[block.width / 2, px(CODE_EDGE) + 4], "the fill, in the header")
            val middle = block.width / 2
            assertClose(paint.container, block[middle, block.height - px(CODE_EDGE) - 4], "the fill, under the lines")
            assertClose(paint.border, block[middle, px(CODE_EDGE + CODE_HEADER) + 1], "the line under the header")
            // The fill ends at the edge's own corners: outside them the page shows.
            assertClose(COLOR_PAGE, block[0, 0], "outside the corner at the top")
            assertEquals(paint.text, inkOf("A"), "the title")
            assertEquals(paint.lineNumber, inkOf("K"), "the language")
            val left = px(CODE_EDGE + CODE_SIDE)
            val icon = IntRect(left, px(CODE_EDGE), left + px(CODE_ICON), px(CODE_HEADER))
            assertNotNull(block.boundsOf(paint.lineNumber, within = icon), "the header's icon")
            assertTrue(drawnAs(CODE_COPY).shows(paint.lineNumber), "the icon of the button that copies")
            val line = drawnAs(codeLine(1))
            val number = IntRect(px(CODE_SIDE), 0, px(CODE_SIDE) + px(DIGIT), line.height)
            assertNotNull(line.boundsOf(paint.lineNumber, within = number), "the number of the line")
            assertNull(line.boundsOf(paint.text, within = number), "something of the code where the number is")
        }
    }

    /** A block without an edge has no line under its header either, and one with no fill shows what is behind it. */
    @Test
    fun a_block_with_no_fill_and_no_edge_shows_what_is_behind_it() = runComposeUiTest {
        val bare = CodeBlockColors(container = Color.Transparent, border = Color.Transparent)
        setContent { ColorPage(colors = TOLD_APART) { Code(code = "a", title = "A", colors = bare) } }
        val block = drawnAs(CODE_BLOCK)
        assertClose(COLOR_PAGE, block[block.width / 2, 1], "the edge")
        assertClose(COLOR_PAGE, block[block.width / 2, px(CODE_EDGE + CODE_HEADER) + 1], "the line under the header")
        assertClose(COLOR_PAGE, block[block.width / 2, block.height - px(CODE_EDGE) - 4], "the fill")
        assertTrue(!block.shows(TOLD_APART.divider), "the theme's line is drawn")
    }

    /** An edge of no width is not drawn, not even a hairline wide: the fill reaches the block's own sides. */
    @Test
    fun a_block_with_an_edge_of_no_width_draws_none() = runComposeUiTest {
        val square = CodeBlockStyle(shape = ShapeSpec.Fixed(RectangleShape), borderWidth = 0.dp)
        setContent { ColorPage(colors = TOLD_APART) { Code(code = "a", title = "A", style = square) } }
        val block = drawnAs(CODE_BLOCK)
        assertClose(TOLD_APART.surface, block[block.width / 2, 0], "the block's top")
        assertClose(TOLD_APART.surface, block[0, block.height / 2], "the block's left")
        assertTrue(!block.shows(TOLD_APART.divider), "the theme's line is drawn")
    }

    /** The strip of a button that stands alone is no header: no line is drawn under it. */
    @Test
    fun the_strip_of_a_button_that_stands_alone_has_no_line_under_it() = runComposeUiTest {
        var title by mutableStateOf<String?>("A")
        setContent { ColorPage(colors = TOLD_APART) { Code(code = "a", title = title) } }
        // The edge around the block is the theme's line too, and turns in at its corners: the line is looked for in
        // the middle half of the block, between its top and its foot.

        fun lines(): Int {
            val block = drawnAs(CODE_BLOCK)
            val inside = IntRect(block.width / 4, px(CODE_EDGE) + 4, block.width * 3 / 4, block.height - 8)
            return if (block.boundsOf(TOLD_APART.divider, within = inside) == null) 0 else 1
        }
        assertEquals(1, lines(), "the line under a header")
        title = null
        waitForIdle()
        assertEquals(0, lines(), "a line under the strip of a button that stands alone")
    }

    /** On a fill the edge is a share of what is written there, since the theme's line is for its own grounds. */
    @Test
    fun on_a_fill_the_edge_is_a_share_of_what_is_written_there() = runComposeUiTest {
        val success = TOLD_APART.success
        val filled = CodeBlockColors(container = success.container)
        setContent { ColorPage(colors = TOLD_APART) { Code(code = "a", title = "A", colors = filled) } }
        val block = drawnAs(CODE_BLOCK)
        val edge = success.onContainer.asALine().compositeOver(success.container)
        assertClose(edge, block[block.width / 2, 1], "the edge, at the middle of the top")
        assertClose(edge, block[block.width / 2, px(CODE_EDGE + CODE_HEADER) + 1], "the line under the header")
        assertClose(success.container, block[block.width / 2, px(CODE_EDGE) + 4], "the fill")
        assertTrue(!block.shows(TOLD_APART.divider), "the theme's line is drawn on a fill")
    }

    /**
     * A line with a mark is drawn on the soft fill of its tone's role, from one side of the block to the other, with
     * a bar in the role's colour down its left edge, and all of it is written in what the theme pairs with the fill:
     * its number, its words, whatever their tokens are, and its message. The lines without a mark stay as they are.
     */
    @Test
    fun a_marked_line_is_drawn_on_its_tone_s_fill_with_a_bar_and_written_in_the_fill_s_pair() = runComposeUiTest {
        var tone by mutableStateOf(CodeTone.Primary)
        setContent {
            ColorPage(colors = TOLD_APART) {
                val words = listOf(CodeToken(0, 3, CodeTokenKind.Keyword), CodeToken(6, 9, CodeTokenKind.Keyword))
                val lines = codeLines("val a\nval b", words).marked(0, CodeMark(tone, "m", "s"))
                Marked(lines, lineNumbers = true, copyable = false)
            }
        }
        CodeTone.entries.forEach { each ->
            tone = each
            waitForIdle()
            val role = each.of(TOLD_APART)
            val line = drawnAs(codeLine(1))
            val bar = px(CODE_BAR)
            val middle = line.height / 2
            assertClose(role.color, line[0, middle], "the bar of $each, at the line's left")
            assertClose(role.color, line[bar - 1, middle], "the bar of $each, at its last pixel")
            assertClose(role.container, line[bar + 1, middle], "the fill of $each, after the bar")
            assertClose(role.container, line[line.width - 2, middle], "the fill of $each, at the line's right")
            assertClose(role.container, line[bar + 1, 1], "the fill of $each, at the line's top")
            val words = onNodeWithText("val a", useUnmergedTree = true).textLayout().layoutInput
            assertEquals(role.onContainer, words.style.color, "the words of a line marked $each")
            assertEquals(listOf(role.onContainer), words.text.spanStyles.map { it.item.color }, "a token of that line")
            val number = IntRect(px(CODE_SIDE), 0, px(CODE_SIDE) + px(DIGIT), line.height)
            assertNotNull(line.boundsOf(role.onContainer, within = number), "the number of a line marked $each")
            val note = drawnAs(codeNote(1))
            assertClose(role.color, note[0, note.height / 2], "the bar of $each, beside the message")
            assertClose(role.container, note[note.width - 2, note.height - 2], "the fill of $each, under the message")
            assertEquals(role.onContainer, inkOf("m"), "the message of $each")
            assertEquals(role.onContainer, inkOf("s"), "what said so, of $each")
            // The line under it has no mark, and is the block's own.
            val plain = drawnAs(codeLine(2))
            assertClose(THEME.container, plain[0, plain.height / 2], "the left of a line with no mark")
            assertEquals(THEME.keyword, onNodeWithText("val b", useUnmergedTree = true).textLayout().spanColor())
        }
    }

    /** The tones that judge have their icon before the message, in the role's colour; the other two have none. */
    @Test
    fun a_message_s_icon_is_drawn_in_the_role_s_colour() = runComposeUiTest {
        var tone by mutableStateOf(CodeTone.Primary)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Marked(codeLines("a").marked(0, CodeMark(tone, "m")), copyable = false, style = NO_BAR)
            }
        }
        val iconed = CodeTone.entries.filter { each ->
            tone = each
            waitForIdle()
            val note = drawnAs(codeNote(1))
            val icon = IntRect(px(CODE_SIDE), 0, px(CODE_SIDE + CODE_ICON), note.height)
            note.boundsOf(each.of(TOLD_APART).color, within = icon) != null
        }
        assertEquals(listOf(CodeTone.Info, CodeTone.Success, CodeTone.Warning, CodeTone.Danger), iconed)
    }

    /** A bar of no width is not drawn: the fill reaches the line's left. */
    @Test
    fun a_bar_of_no_width_draws_none() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                Marked(codeLines("a").marked(0, CodeMark(CodeTone.Danger)), copyable = false, style = NO_BAR)
            }
        }
        val line = drawnAs(codeLine(1))
        assertClose(TOLD_APART.danger.container, line[0, line.height / 2], "the line's left")
        assertTrue(!line.shows(TOLD_APART.danger.color), "a bar is drawn")
    }

    /** Code starts at the left in every language, and so does the bar of a mark. */
    @Test
    fun the_bar_of_a_mark_is_at_the_left_in_an_app_read_from_the_right() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                TestTheme(locale = PantrixLocale.Arabic, colors = TOLD_APART) {
                    Marked(codeLines("a").marked(0, CodeMark(CodeTone.Danger)), copyable = false)
                }
            }
        }
        val line = drawnAs(codeLine(1))
        val role = TOLD_APART.danger
        assertClose(role.color, line[0, line.height / 2], "the line's left")
        assertClose(role.container, line[line.width - 1, line.height / 2], "the line's right")
    }

    /** A mark that gives its bar a tone of its own is drawn on its own tone's band, with the bar in the other. */
    @Test
    fun a_mark_s_bar_is_drawn_in_its_own_tone_on_the_mark_s_band() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                val mark = CodeMark(CodeTone.Warning, bar = CodeTone.Primary)
                Marked(codeLines("a\nb").marked(0, mark), copyable = false)
            }
        }
        val line = drawnAs(codeLine(1))
        val middle = line.height / 2
        assertClose(TOLD_APART.primary.color, line[0, middle], "the bar, in its own tone")
        assertClose(TOLD_APART.warning.container, line[px(CODE_BAR) + 1, middle], "the band, in the mark's tone")
        assertTrue(!line.shows(TOLD_APART.warning.color), "the mark's own colour is drawn")
    }

    /** A mark that shows no bar is drawn on its band alone, from the line's left edge, with nothing in its tones. */
    @Test
    fun a_mark_without_a_bar_is_drawn_on_its_band_alone() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                val mark = CodeMark(CodeTone.Warning, bar = CodeTone.Primary, showBar = false)
                Marked(codeLines("a\nb").marked(0, mark), copyable = false)
            }
        }
        val line = drawnAs(codeLine(1))
        assertClose(TOLD_APART.warning.container, line[0, line.height / 2], "the band, at the line's left edge")
        assertTrue(!line.shows(TOLD_APART.primary.color), "the bar's tone is drawn")
        assertTrue(!line.shows(TOLD_APART.warning.color), "the mark's own colour is drawn")
    }

    /**
     * A mark's sign stands at the start of the room before the code, in what the theme pairs with the band, and the
     * numbers and the code of every line stand past it and a gap.
     */
    @Test
    fun a_sign_stands_before_the_number_and_every_line_makes_room_for_it() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                val words = listOf(CodeToken(0, 3, CodeTokenKind.Keyword), CodeToken(6, 9, CodeTokenKind.Keyword))
                val lines = codeLines("val a\nval b", words).marked(0, CodeMark(CodeTone.Success, gutter = "+"))
                Marked(lines, lineNumbers = true, copyable = false)
            }
        }
        val marked = drawnAs(codeLine(1))
        val sign = IntRect(px(CODE_SIDE), 0, px(CODE_SIDE + DIGIT), marked.height)
        assertNotNull(marked.boundsOf(TOLD_APART.success.onContainer, within = sign), "the sign")
        val plain = drawnAs(codeLine(2))
        val number = assertNotNull(plain.boundsOf(THEME.lineNumber), "the next line's number")
        assertTrue(number.left >= px(CODE_SIDE + DIGIT + CODE_GAP) - 1, "the number stands past the sign: $number")
        val code = assertNotNull(plain.boundsOf(THEME.keyword), "the next line's words")
        val start = px(CODE_SIDE + DIGIT + CODE_GAP + DIGIT + CODE_GAP) - 1
        assertTrue(code.left >= start, "the code stands past the sign and the number: $code")
    }

    /** Without numbers, a mark's sign stands alone before the code, which every line starts past. */
    @Test
    fun without_numbers_a_sign_stands_alone_before_the_code() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                val words = listOf(CodeToken(6, 9, CodeTokenKind.Keyword))
                val lines = codeLines("val a\nval b", words).marked(0, CodeMark(CodeTone.Danger, gutter = "−"))
                Marked(lines, copyable = false)
            }
        }
        val marked = drawnAs(codeLine(1))
        val sign = IntRect(px(CODE_SIDE), 0, px(CODE_SIDE + DIGIT), marked.height)
        assertNotNull(marked.boundsOf(TOLD_APART.danger.onContainer, within = sign), "the sign")
        val code = assertNotNull(drawnAs(codeLine(2)).boundsOf(THEME.keyword), "the next line's words")
        assertTrue(code.left >= px(CODE_SIDE + DIGIT + CODE_GAP) - 1, "the code stands past the sign: $code")
    }

    /**
     * Scrolled sideways, the code goes as far back as it was scrolled, under a number that stays, and what of it has
     * passed the numbers is cut off there. Scrolled to its end, its last letter stands a side's room before the
     * block's right edge.
     */
    @Test
    fun scrolled_code_passes_under_the_numbers_and_is_cut_where_they_end() = runComposeUiTest {
        val own = CodeBlockColors(keyword = OWN_PURPLE, string = OWN_AMBER, lineNumber = OWN_TEAL)
        val last = CodeToken(ENDS.length - 2, ENDS.length, CodeTokenKind.StringLiteral)
        val tokens = listOf(CodeToken(0, 2, CodeTokenKind.Keyword), last)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Code(code = ENDS, tokens = tokens, lineNumbers = true, copyable = false, colors = own)
            }
        }

        fun line(): PixelMap = drawnAs(codeLine(1))
        // Where the code starts in its line, in the page's pixels: after the number's room and the gap.
        val start = ((codeWords(ENDS).left - codeLineAt(1).left).value * PIXELS).roundToInt()
        assertTrue(start > px(CODE_SIDE + CODE_GAP), "the code starts $start pixels in")
        val number = assertNotNull(line().boundsOf(OWN_TEAL), "the number")
        val first = assertNotNull(line().boundsOf(OWN_PURPLE), "the first letters of the code")
        assertTrue(first.left in start..start + SLACK, "the code starts at ${first.left}, and its place is $start")
        assertNull(line().boundsOf(OWN_AMBER), "the end of the code is on the screen before it is scrolled")
        scrollBy(NEAR)
        val moved = assertNotNull(line().boundsOf(OWN_PURPLE), "the first letters, scrolled a little")
        // The first letters have gone past the place the code starts at, and what has passed it is cut off there.
        assertTrue(first.left - NEAR < start, "the first letters started at ${first.left}: too far in to be cut")
        assertTrue(moved.left in start..start + SLACK, "the first letters are drawn from ${moved.left}, before $start")
        assertEquals(first.right - NEAR.toInt(), moved.right, "how far the first letters went")
        assertEquals(number, line().boundsOf(OWN_TEAL), "the number, which stays")
        scrollBy(FAR)
        assertNull(line().boundsOf(OWN_PURPLE), "the first letters, which have passed under the number")
        assertEquals(number, line().boundsOf(OWN_TEAL), "the number, which stays")
        val ends = assertNotNull(line().boundsOf(OWN_AMBER), "the last letters, at the code's end")
        val end = line().width - px(CODE_SIDE)
        assertTrue(ends.right in end - SLACK..end, "the code ends at ${ends.right}, and its place is $end")
    }

    /** Under a finger a block that scrolls shows no thumb, along its side or its foot, while the code is at rest. */
    @Test
    fun a_block_that_scrolls_shows_no_thumb_at_rest_under_a_finger() = runComposeUiTest {
        val code = (listOf(ENDS) + List(SHORT_LINES) { "x" }).joinToString("\n")
        setContent {
            ColorPage(colors = TOLD_APART) {
                Code(code = code, modifier = Modifier.height(120.dp), copyable = false)
            }
        }
        val thumb = TOLD_APART.textSecondary.copy(alpha = AT_REST).compositeOver(TOLD_APART.surface)
        val edge = px(CODE_EDGE)

        fun side(): List<Int> {
            val block = drawnAs(CODE_BLOCK)
            val x = block.width - edge - THUMB_MIDDLE_PX
            return (0 until block.height).filter { y -> block[x, y].isCloseTo(thumb) }
        }

        fun foot(): IntRange? = drawnAs(CODE_BLOCK).let { it.columnsOf(thumb, y = it.height - edge - THUMB_MIDDLE_PX) }
        assertEquals(emptyList(), side(), "a thumb along the side, at rest under a finger")
        assertNull(foot(), "a thumb along the foot, at rest under a finger")
    }

    private fun ComposeUiTest.scrollBy(pixels: Float) {
        onNode(scrollsSideways).performSemanticsAction(SemanticsActions.ScrollBy) { it(pixels, 0f) }
        waitForIdle()
    }

    /** The colour of the one token of this text. */
    private fun TextLayoutResult.spanColor(): Color = layoutInput.text.spanStyles.single().item.color

    /** These colours with everything that is written in [colour], as on a fill: all but the fill itself. */
    private fun CodeBlockPaint.written(colour: Color): CodeBlockPaint = copy(
        text = colour,
        comment = colour,
        keyword = colour,
        type = colour,
        string = colour,
        number = colour,
        punctuation = colour,
        annotation = colour,
        lineNumber = colour,
        border = colour.asALine(),
        ring = colour,
        property = colour,
        tag = colour
    )

    /** The paint a block given [this] is drawn in on the theme's grounds: its own colours, and the theme's ring. */
    private fun CodeBlockColors.asPaint(): CodeBlockPaint = CodeBlockPaint(
        container = container,
        text = text,
        comment = comment,
        keyword = keyword,
        type = type,
        string = string,
        number = number,
        punctuation = punctuation,
        annotation = annotation,
        lineNumber = lineNumber,
        border = border,
        ring = TOLD_APART.focusRing,
        property = property,
        tag = tag
    )

    private companion object {
        /** What a block is drawn in when it is given no colours, in [TOLD_APART]. */
        val THEME = CodeBlockPaint(
            container = TOLD_APART.surface,
            text = TOLD_APART.textPrimary,
            comment = TOLD_APART.textSecondary,
            keyword = TOLD_APART.primary.color,
            type = TOLD_APART.info.color,
            string = TOLD_APART.success.color,
            number = TOLD_APART.warning.color,
            punctuation = TOLD_APART.textSecondary,
            annotation = TOLD_APART.danger.color,
            lineNumber = TOLD_APART.textSecondary,
            border = TOLD_APART.divider,
            ring = TOLD_APART.focusRing,
            property = TOLD_APART.info.color,
            tag = TOLD_APART.primary.color
        )

        /** Colours of a block's own, each told from the others and from the theme's. */
        val OWN = CodeBlockColors(
            container = Color(0xFFE1F5FE),
            text = OWN_PURPLE,
            comment = Color(0xFF455A64),
            keyword = OWN_ORANGE,
            type = OWN_PINK,
            string = OWN_TEAL,
            number = OWN_BROWN,
            punctuation = Color(0xFF283593),
            annotation = Color(0xFF558B2F),
            lineNumber = OWN_AMBER,
            border = Color(0xFF4E342E),
            property = Color(0xFF00695C),
            tag = Color(0xFFAD1457)
        )

        /** A line with a token of every kind but the plain one. */
        const val KINDS = "@A val b: C = \"d\" + 1; p <t> //e"

        val TOKENS = listOf(
            CodeToken(0, 2, CodeTokenKind.Annotation),
            CodeToken(3, 6, CodeTokenKind.Keyword),
            CodeToken(10, 11, CodeTokenKind.Type),
            CodeToken(14, 17, CodeTokenKind.StringLiteral),
            CodeToken(20, 21, CodeTokenKind.Number),
            CodeToken(21, 22, CodeTokenKind.Punctuation),
            CodeToken(23, 24, CodeTokenKind.Property),
            CodeToken(26, 27, CodeTokenKind.Tag),
            CodeToken(29, 32, CodeTokenKind.Comment)
        )

        /** A line wider than the page, with letters at its two ends that a test colours to find them by. */
        val ENDS = "MM" + "-".repeat(70) + "WW"

        val NO_BAR = CodeBlockStyle(barWidth = 0.dp)

        /** How many short lines follow the long one: more than a block 120dp tall shows. */
        const val SHORT_LINES = 40

        /** How strongly a bar is drawn at rest. */
        const val AT_REST = 0.4f

        /** How far a thumb's middle is from the edge it runs along, in pixels. */
        const val THUMB_MIDDLE_PX = 16

        /** How far in the round end of a thumb is drawn in its full colour, in pixels. */
        const val SOFT_END_PX = 3

        /** The page has four pixels to a dp. */
        const val PIXELS = 4

        /** No narrower than a digit of the code type is drawn, and no wider than its room. */
        val DIGIT = 8.dp

        /** How far a test scrolls the code at first, in pixels: less than its first letters are wide. */
        const val NEAR = 24f

        /** Further than any code of the tests goes. */
        const val FAR = 100_000f

        /** What a letter leaves free at its sides, in pixels, and a little more. */
        const val SLACK = 12

        fun px(dp: Dp): Int = (dp.value * PIXELS).toInt()
    }
}
