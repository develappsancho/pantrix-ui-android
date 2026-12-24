package com.pantrixui.android.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.data.codeblock.CodeBlockColors
import com.pantrixui.android.components.data.codeblock.CodeBlockStyle
import com.pantrixui.android.components.data.codeblock.CodeLine
import com.pantrixui.android.components.data.codeblock.CodeMark
import com.pantrixui.android.components.data.codeblock.CodeTone
import com.pantrixui.android.components.data.codeblock.PantrixCodeBlock
import com.pantrixui.android.components.data.codeblock.codeLines
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.platform.ClipboardTraits
import com.pantrixui.android.foundation.platform.LocalClipboardTraits
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.advanceTimeBy
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A code block: its lines one under another under a header, numbers that stay while the code scrolls sideways,
 * lines that go on under themselves when asked, marks with their messages, and a height it scrolls in.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every behaviour of the block: its lines, its header, its marks, its button and its sizes.
class CodeBlockTest {
    /**
     * The lines stand one under another under the button that copies, each from one side of the block to the other,
     * and the words of each start a side's room in.
     */
    @Test
    fun the_code_is_set_out_a_line_to_a_line_under_its_button() = runComposeUiTest {
        setContent { TestTheme { Box(Modifier.width(300.dp)) { Code() } } }
        val block = codeBlock()
        assertEquals(300.dp, block.width)
        assertEquals(CODE_UNDER_STRIP + CODE_LINE * 3 + CODE_OVER + CODE_EDGE, block.height)
        val lines = (1..3).map { codeLineAt(it) }
        assertEquals(List(3) { block.top + CODE_UNDER_STRIP + CODE_LINE * it }, lines.map { it.top })
        lines.forEach { line ->
            assertEquals(block.left + CODE_EDGE, line.left)
            assertEquals(block.width - CODE_EDGE * 2, line.width)
            assertEquals(CODE_LINE, line.height)
        }
        val words = codeWords("val two = 2")
        assertEquals(block.left + CODE_EDGE + CODE_SIDE, words.left)
        assertEquals(lines[1].top + CODE_LINE_ROOM, words.top)
        assertEquals(CODE_TEXT_LINE, words.height)
    }

    /** Given its text alone, a block breaks no line, numbers none, and has the button that copies over its code. */
    @Test
    fun a_block_given_only_its_code_breaks_no_line_carries_no_numbers_and_has_the_button() = runComposeUiTest {
        setContent { TestTheme { Box(Modifier.width(200.dp)) { PantrixCodeBlock(code = LONG, tagKey = "code") } } }
        assertEquals(CODE_LINE, codeLineAt(1).height, "the long line is on one line")
        assertEquals(0, codeNumbersOn(1), "the line carries a number")
        onNodeWithTag(CODE_COPY).assertIsDisplayed()
        assertEquals(codeBlock().top + CODE_UNDER_STRIP, codeLineAt(1).top)
    }

    /** Given its lines alone, a block is as one given its text alone: numbered from one where it is numbered. */
    @Test
    fun a_block_given_only_its_lines_breaks_none_carries_no_numbers_and_has_the_button() = runComposeUiTest {
        var numbered by mutableStateOf(false)
        setContent {
            TestTheme {
                Box(Modifier.width(200.dp)) {
                    if (numbered) {
                        PantrixCodeBlock(lines = codeLines("$LONG\nshort"), lineNumbers = true, tagKey = "code")
                    } else {
                        PantrixCodeBlock(lines = codeLines("$LONG\nshort"), tagKey = "code")
                    }
                }
            }
        }
        assertEquals(CODE_LINE, codeLineAt(1).height, "the long line is on one line")
        assertEquals(0, codeNumbersOn(1), "the line carries a number")
        onNodeWithTag(CODE_COPY).assertIsDisplayed()
        assertEquals(codeBlock().top + CODE_UNDER_STRIP, codeLineAt(1).top)
        numbered = true
        waitForIdle()
        assertEquals(listOf(1, 1), listOf(codeNumbersOn(1), codeNumbersOn(2)), "the lines numbered one and two")
    }

    /**
     * A block with nothing to say over its code has no header: its button stands alone in a strip no taller than
     * itself and what is between it and the block's top, at the block's end, and the first line starts under it. In
     * an app read from the right the strip's end is at the left.
     */
    @Test
    fun a_button_with_nothing_else_over_the_code_stands_in_a_strip_of_its_own() = runComposeUiTest {
        var locale by mutableStateOf(PantrixLocale.English)
        setContent { TestTheme(locale = locale) { Box(Modifier.width(300.dp)) { Code() } } }
        val block = codeBlock()
        val button = onNodeWithTag(CODE_COPY).getUnclippedBoundsInRoot()
        assertEquals(block.top + CODE_EDGE + COPY_INSET, button.top)
        assertEquals(block.right - CODE_EDGE - COPY_INSET, button.right)
        assertEquals(COPY_SIZE to COPY_SIZE, button.width to button.height)
        assertEquals(button.bottom, codeLineAt(1).top, "the first line starts under the button")
        locale = PantrixLocale.Arabic
        waitForIdle()
        assertEquals(block.left + CODE_EDGE + COPY_INSET, onNodeWithTag(CODE_COPY).getUnclippedBoundsInRoot().left)
        assertEquals(button.bottom, codeLineAt(1).top)
    }

    /** A block with nothing to stand in its header has none: its first line starts under its edge. */
    @Test
    fun a_block_with_nothing_to_stand_in_its_header_has_none() = runComposeUiTest {
        var language by mutableStateOf<String?>(null)
        setContent { TestTheme { Code(language = language, copyable = false) } }
        assertEquals(codeBlock().top + CODE_EDGE + CODE_OVER, codeLineAt(1).top)
        onNodeWithTag(CODE_COPY).assertDoesNotExist()
        // One thing is enough for a header, and a block that is not copyable still has no button in it.
        language = "Kotlin"
        waitForIdle()
        onNodeWithText("Kotlin").assertIsDisplayed()
        assertEquals(codeBlock().top + CODE_UNDER_HEADER, codeLineAt(1).top)
        onNodeWithTag(CODE_COPY).assertDoesNotExist()
    }

    /**
     * Each of the things a header can say is enough for the block to have one. The button that copies says nothing:
     * alone, it has its strip and the block no header.
     */
    @Test
    fun any_one_thing_to_say_is_enough_for_a_header_and_the_button_alone_is_not() = runComposeUiTest {
        var which by mutableStateOf(0)
        setContent {
            TestTheme {
                Code(
                    title = "A.kt".takeIf { which == 1 },
                    language = "Kotlin".takeIf { which == 2 },
                    icon = PantrixIcons.Folder.takeIf { which == 3 },
                    copyable = which == 4,
                    trailing = if (which == 5) ({ PantrixText(text = "3 lines") }) else null
                )
            }
        }
        assertEquals(codeBlock().top + CODE_EDGE + CODE_OVER, codeLineAt(1).top, "with nothing in it")
        (1..5).forEach { thing ->
            which = thing
            waitForIdle()
            val under = if (thing == BUTTON_ALONE) CODE_UNDER_STRIP else CODE_UNDER_HEADER
            assertEquals(codeBlock().top + under, codeLineAt(1).top, "with thing $thing alone")
        }
    }

    /**
     * The header starts with the icon, the title and the language, a gap between them, and ends with what the screen
     * put there and the button that copies, which stands as far from the block's edge as from the header's top.
     */
    @Test
    fun the_header_holds_its_icon_title_and_language_at_its_start_and_ends_with_the_button() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.width(400.dp)) {
                    Code(
                        title = "Greeting.kt",
                        language = "Kotlin",
                        icon = PantrixIcons.Folder,
                        trailing = { Box(Modifier.testTag(TRAILING).size(20.dp)) }
                    )
                }
            }
        }
        val block = codeBlock()
        val title = onNodeWithText("Greeting.kt").getUnclippedBoundsInRoot()
        val language = onNodeWithText("Kotlin").getUnclippedBoundsInRoot()
        val trailing = onNodeWithTag(TRAILING).getUnclippedBoundsInRoot()
        val button = onNodeWithTag(CODE_COPY).getUnclippedBoundsInRoot()
        assertEquals(block.left + CODE_EDGE + CODE_SIDE + CODE_ICON + CODE_BETWEEN, title.left, "after the icon")
        assertEquals(title.right + CODE_BETWEEN, language.left)
        // The title is as wide as its words, and the language follows them: the room that is left is after both.
        assertTrue(title.width < 120.dp, "the title is ${title.width} wide")
        assertEquals(block.right - CODE_EDGE - COPY_INSET, button.right)
        assertEquals(COPY_SIZE to COPY_SIZE, button.width to button.height)
        assertEquals(button.left - CODE_BETWEEN, trailing.right)
        val middle = block.top + CODE_EDGE + CODE_HEADER / 2
        assertEquals(middle, button.top + button.height / 2, "the button is half way up the header")
        assertEquals(middle, trailing.top + trailing.height / 2, "what the screen put there is half way up")
        assertEquals(middle, title.top + title.height / 2, "the title is half way up")
        assertEquals(middle.value, (language.top + language.height / 2).value, 0.5f, "the language is half way up")
    }

    /**
     * What the screen puts at the header's start stands before the title, at the header's own room from the side,
     * written in the header's colour: the tabs of one file in two forms.
     */
    @Test
    fun what_the_screen_puts_at_the_header_s_start_stands_before_the_title() = runComposeUiTest {
        var written = Color.Unspecified
        setContent {
            TestTheme {
                Box(Modifier.width(400.dp)) {
                    Code(
                        title = "settings.gradle.kts",
                        leading = {
                            written = LocalPantrixContentColor.current
                            Box(Modifier.testTag(LEADING).size(60.dp, 20.dp))
                        },
                        style = CodeBlockStyle(headerHorizontalPadding = 6.dp),
                        colors = CodeBlockColors(text = HEADER_INK)
                    )
                }
            }
        }
        val block = codeBlock()
        val leading = onNodeWithTag(LEADING).getUnclippedBoundsInRoot()
        val title = onNodeWithText("settings.gradle.kts").getUnclippedBoundsInRoot()
        assertEquals(block.left + CODE_EDGE + 6.dp, leading.left, "at the header's own room")
        assertEquals(leading.right + CODE_BETWEEN, title.left, "the title after it")
        assertEquals(HEADER_INK, written, "in the header's colour")
        // The lines keep the block's own room from the side.
        assertEquals(block.left + CODE_EDGE + CODE_SIDE, codeWords("val one = 1").left)
    }

    /** A block given a text style sets its code in it: its lines are that style's line high. */
    @Test
    fun a_block_given_a_text_style_sets_its_code_in_it() = runComposeUiTest {
        setContent {
            TestTheme {
                Code(textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp, lineHeight = 30.sp))
            }
        }
        assertEquals(30.dp + CODE_LINE_ROOM * 2, codeLineAt(1).height)
    }

    /** The line under the header is the edge's width unless it is given its own: a block with no edge can have one. */
    @Test
    fun the_line_under_the_header_is_the_edge_s_unless_it_has_a_width_of_its_own() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Code(title = "Ruled", style = CodeBlockStyle(borderWidth = 0.dp, headerLineWidth = 2.dp))
                }
            }
        }
        val block = codeBlock()
        // Without an edge, the header is its height and the line its own two dp over the first line's room.
        assertEquals(block.top + CODE_HEADER + 2.dp + CODE_OVER, codeLineAt(1).top)
    }

    /**
     * A short block tells its height before its lines are built, so a row sized by what its children ask for makes
     * room for all of them: a step's line beside its code is as tall as the code.
     */
    @Test
    fun a_short_block_asks_for_the_height_of_its_lines_in_a_row_sized_by_its_children() = runComposeUiTest {
        setContent {
            TestTheme {
                Row(Modifier.height(IntrinsicSize.Min)) {
                    Box(Modifier.testTag(BESIDE).width(2.dp).fillMaxHeight())
                    Code(modifier = Modifier.width(300.dp), copyable = false)
                }
            }
        }
        val block = codeBlock()
        // The three lines are all there, not a slice of them in a row the block was squeezed into.
        assertEquals(block.bottom - CODE_EDGE - CODE_OVER, codeLineAt(3).bottom)
        assertEquals(block.height, onNodeWithTag(BESIDE).getUnclippedBoundsInRoot().height)
    }

    /** The language is a name, and stays on one line however long it is. */
    @Test
    fun the_language_stays_on_one_line() = runComposeUiTest {
        val long = "A language whose name is far longer than any header of a block this narrow"
        setContent { TestTheme { Box(Modifier.width(200.dp)) { Code(language = long) } } }
        val language = onNodeWithText(long).getUnclippedBoundsInRoot()
        assertTrue(language.height <= CODE_TEXT_LINE, "the language is ${language.height} tall")
        assertEquals(codeBlock().top + CODE_UNDER_HEADER, codeLineAt(1).top, "the header is no taller for it")
    }

    /** A header grows with what stands in it, and the lines start under it. */
    @Test
    fun a_header_is_as_tall_as_the_tallest_thing_in_it() = runComposeUiTest {
        setContent { TestTheme { Code(trailing = { Box(Modifier.size(TALL)) }) } }
        assertEquals(codeBlock().top + CODE_EDGE + TALL + CODE_EDGE + CODE_OVER, codeLineAt(1).top)
    }

    /** A title too long for the header is cut short, and what comes after it keeps its place. */
    @Test
    fun a_title_too_long_for_the_header_is_cut_and_the_rest_keeps_its_place() = runComposeUiTest {
        val long = "AVeryLongNameOfAFileThatNoHeaderHasRoomFor.kt"
        setContent { TestTheme { Box(Modifier.width(200.dp)) { Code(title = long, language = "Kotlin") } } }
        val block = codeBlock()
        val title = onNodeWithText(long).getUnclippedBoundsInRoot()
        val language = onNodeWithText("Kotlin").getUnclippedBoundsInRoot()
        val button = onNodeWithTag(CODE_COPY).getUnclippedBoundsInRoot()
        assertTrue(title.height <= CODE_TEXT_LINE, "the title is ${title.height} tall: more than a line")
        assertTrue(title.width > 60.dp, "the title is ${title.width} wide: it gave way to more than it had to")
        assertEquals(title.right + CODE_BETWEEN, language.left)
        assertEquals(button.left - CODE_BETWEEN, language.right, "the language ends before the button")
        assertEquals(block.right - CODE_EDGE - COPY_INSET, button.right)
    }

    /**
     * Numbered lines carry their number before the code: counted from the first line's number, ending under one
     * another where the widest ends, with the gap between them and the code.
     */
    @Test
    fun lines_are_numbered_from_the_first_number_and_the_numbers_end_under_one_another() = runComposeUiTest {
        var numbered by mutableStateOf(false)
        setContent { TestTheme { Code(code = FOUR, lineNumbers = numbered, firstLineNumber = 98) } }
        val block = codeBlock()
        val plain = codeWords("three").left
        assertEquals(block.left + CODE_EDGE + CODE_SIDE, plain)
        assertEquals(0, codeNumbersOn(98))
        numbered = true
        waitForIdle()
        val numbers = (98..101).map { codeNumberOf(it) }
        assertEquals(List(4) { numbers[0].right }, numbers.map { it.right }, "the numbers end under one another")
        assertTrue(numbers[0].left > numbers[3].left, "98 starts at ${numbers[0].left} and 101 at ${numbers[3].left}")
        assertEquals(block.left + CODE_EDGE + CODE_SIDE, numbers[3].left, "the widest number starts at the side's room")
        assertEquals(numbers[0].right + CODE_GAP, codeWords("three").left, "the code starts after the gap")
        assertEquals(codeLineAt(100).top + CODE_LINE_ROOM, numbers[2].top, "a number stands on its line's words")
        assertEquals(CODE_TEXT_LINE, numbers[2].height)
        onNodeWithTag(codeLine(1)).assertDoesNotExist()
    }

    /** The numbers' room is as wide as the last line's number: a block of ten lines leaves a digit more than nine. */
    @Test
    fun the_room_of_the_numbers_is_as_wide_as_the_last_number() = runComposeUiTest {
        var count by mutableStateOf(9)
        var first by mutableStateOf(1)
        setContent {
            TestTheme {
                Code(code = List(count) { "line" }.joinToString("\n"), lineNumbers = true, firstLineNumber = first)
            }
        }

        fun room(): Dp = codeWordsOf(first) - codeBlock().left
        val one = room() - CODE_EDGE - CODE_SIDE - CODE_GAP
        assertTrue(one > 4.dp, "a digit is $one wide")
        count = 10
        waitForIdle()
        val two = room() - CODE_EDGE - CODE_SIDE - CODE_GAP
        assertTrue((two - one * 2).value in -1f..1f, "a digit is $one wide, and two are $two")
        // The last number is the first and the lines after it: 995 and nine more is four digits.
        first = 995
        waitForIdle()
        val four = room() - CODE_EDGE - CODE_SIDE - CODE_GAP
        assertTrue((four - one * 4).value in -2f..2f, "a digit is $one wide, and four are $four")
    }

    /**
     * A line too long for the block stays on one line and the code scrolls sideways: as far as a screen reader or a
     * test asks, and no further than its end. The numbers stay where they are.
     */
    @Test
    fun a_long_line_is_not_broken_and_the_code_scrolls_sideways_under_numbers_that_stay() = runComposeUiTest {
        setContent { TestTheme { Box(Modifier.width(240.dp)) { Code(code = "$LONG\nshort", lineNumbers = true) } } }
        assertEquals(CODE_LINE, codeLineAt(1).height, "the long line is on one line")
        val words = codeWords(LONG)
        val short = codeWords("short")
        val number = codeNumberOf(1)
        val (at, range) = assertNotNull(codeSideways())
        assertEquals(0f, at)
        // The code goes as far as brings the end of its widest line a side's room from the block's right edge.
        val window = codeBlock().right - CODE_EDGE - words.left
        assertEquals(with(density) { (words.width + CODE_SIDE - window).toPx() }, range, 1f)
        val far = with(density) { FAR.toDp() }
        onNode(scrollsSideways).performSemanticsAction(SemanticsActions.ScrollBy) { assertTrue(it(FAR, 0f)) }
        waitForIdle()
        assertEquals(FAR to range, codeSideways())
        assertEquals(words.left - far, codeWords(LONG).left, "the long line went with the code")
        assertEquals(short.left - far, codeWords("short").left, "a short line went with the code")
        assertEquals(number, codeNumberOf(1), "the number stays")
        onNode(scrollsSideways).performSemanticsAction(SemanticsActions.ScrollBy) { assertTrue(it(range * 2, 0f)) }
        waitForIdle()
        assertEquals(range to range, codeSideways())
        val end = codeWords(LONG).right
        assertEquals((codeBlock().right - CODE_EDGE - CODE_SIDE).value, end.value, 1f)
    }

    /** Code that fits has nowhere to go sideways, and says nothing of scrolling so. */
    @Test
    fun code_that_fits_does_not_scroll_sideways() = runComposeUiTest {
        setContent { TestTheme { Box(Modifier.width(400.dp)) { Code() } } }
        assertNull(codeSideways())
    }

    /**
     * With soft wrap a line too long for the block goes on under itself, ends a side's room before the block's
     * edge, and nothing scrolls sideways. The line after it starts under all of it.
     */
    @Test
    fun with_soft_wrap_a_long_line_goes_on_under_itself_and_nothing_scrolls_sideways() = runComposeUiTest {
        var wraps by mutableStateOf(true)
        setContent {
            TestTheme {
                Box(Modifier.width(240.dp)) { Code(code = "$LONG\nshort", lineNumbers = true, softWrap = wraps) }
            }
        }
        val block = codeBlock()
        val words = codeWords(LONG)
        assertTrue(words.height >= CODE_TEXT_LINE * 3, "the long line is ${words.height} tall")
        assertTrue(words.right <= block.right - CODE_EDGE - CODE_SIDE, "the long line ends at ${words.right}")
        assertEquals(words.height + CODE_LINE_ROOM * 2, codeLineAt(1).height)
        assertEquals(codeLineAt(1).bottom, codeLineAt(2).top)
        assertNull(codeSideways())
        // The number stands on the first line of the words it numbers.
        assertEquals(words.top, codeNumberOf(1).top)
        wraps = false
        waitForIdle()
        assertEquals(CODE_LINE, codeLineAt(1).height)
        assertTrue(assertNotNull(codeSideways()).second > 0f)
        // Code that was scrolled sideways is back at its start when its lines go on under themselves again.
        onNode(scrollsSideways).performSemanticsAction(SemanticsActions.ScrollBy) { assertTrue(it(FAR, 0f)) }
        waitForIdle()
        wraps = true
        waitForIdle()
        assertEquals(words.left, codeWords(LONG).left)
    }

    /**
     * The widest line counts before it is on the screen and after it has left it: the code scrolls as far sideways
     * from its first lines as from its widest.
     */
    @Test
    fun the_widest_line_counts_while_it_is_not_on_the_screen() = runComposeUiTest {
        val code = (List(FAR_DOWN) { "short" } + LONG + List(FAR_DOWN) { "short" }).joinToString("\n")
        setContent {
            TestTheme { Box(Modifier.width(240.dp)) { Code(code = code, modifier = Modifier.height(200.dp)) } }
        }
        onNodeWithText(LONG, useUnmergedTree = true).assertDoesNotExist()
        val before = assertNotNull(codeSideways(), "nothing scrolls before the long line is built").second
        assertTrue(before > 100f, "the code scrolls $before before its long line is built")
        onNode(CODE_LIST).performScrollToNode(hasTestTag(codeLine(FAR_DOWN + 1)))
        waitForIdle()
        onNodeWithText(LONG, useUnmergedTree = true).assertExists()
        val built = assertNotNull(codeSideways()).second
        assertEquals(before, built, 2f)
        onNode(CODE_LIST).performScrollToNode(hasTestTag(codeLine(FAR_DOWN * 2 + 1)))
        waitForIdle()
        onNodeWithText(LONG, useUnmergedTree = true).assertDoesNotExist()
        assertEquals(built, assertNotNull(codeSideways()).second)
    }

    /**
     * The code is as wide as its widest line, which is not always the one of the most letters: where the code type
     * is not one whose letters are all one width, as in a browser that has none, a line of fewer wide letters is the
     * wider. The code scrolls as far as that line needs.
     */
    @Test
    fun the_code_is_as_wide_as_its_widest_line_whichever_has_the_most_letters() = runComposeUiTest {
        val narrow = "i".repeat(MOST_LETTERS)
        val wide = "W".repeat(MOST_LETTERS - 10)
        setContent { TestTheme { Box(Modifier.width(240.dp)) { Code(code = "$narrow\n$wide", copyable = false) } } }
        val widest = maxOf(codeWords(narrow).width, codeWords(wide).width)
        val window = codeBlock().right - CODE_EDGE - codeWords(wide).left
        val range = assertNotNull(codeSideways()).second
        assertEquals(with(density) { (widest + CODE_SIDE - window).toPx() }, range, 1f)
    }

    /** Other code starts again from its own width: a block whose long line is gone no longer scrolls sideways. */
    @Test
    fun other_code_is_as_wide_as_its_own_lines() = runComposeUiTest {
        var code by mutableStateOf("$LONG\nshort")
        setContent { TestTheme { Box(Modifier.width(240.dp)) { Code(code = code) } } }
        assertTrue(assertNotNull(codeSideways()).second > 0f)
        onNode(scrollsSideways).performSemanticsAction(SemanticsActions.ScrollBy) { assertTrue(it(FAR, 0f)) }
        waitForIdle()
        code = "brief\nshort"
        waitForIdle()
        assertNull(codeSideways())
        assertEquals(codeBlock().left + CODE_EDGE + CODE_SIDE, codeWords("short").left, "the code is at its start")
    }

    /**
     * A mark's message stands under its line, from where the code starts to the side's room before the block's
     * edge: the tone's icon, the message, and what said so at its end. The next line starts under it.
     */
    @Test
    fun a_mark_s_message_stands_under_its_line_where_the_code_starts() = runComposeUiTest {
        val lines = codeLines(CODE_SNIPPET).marked(1, CodeMark(CodeTone.Danger, "It may be null.", "rule:42"))
        setContent { TestTheme { Box(Modifier.width(400.dp)) { Marked(lines, lineNumbers = true) } } }
        val block = codeBlock()
        val note = onNodeWithTag(codeNote(2)).getUnclippedBoundsInRoot()
        val message = onNodeWithText("It may be null.", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val source = onNodeWithText("rule:42", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val start = codeWords("val two = 2").left
        assertEquals(codeLineAt(2).bottom, note.top)
        assertEquals(block.left + CODE_EDGE to block.width - CODE_EDGE * 2, note.left to note.width)
        assertEquals(start + CODE_ICON + CODE_BETWEEN, message.left, "the message starts after the icon")
        assertEquals(block.right - CODE_EDGE - CODE_SIDE, source.right)
        assertEquals(source.left - CODE_BETWEEN, message.right, "the message has the room up to what said so")
        // A message has half the block's own room over it and all of it under: it belongs to the line over it. The
        // icon is the tallest thing of a message of one line, and the words are half way up it.
        assertEquals(CODE_OVER / 2 + CODE_ICON + CODE_OVER, note.height)
        val middle = note.top + CODE_OVER / 2 + CODE_ICON / 2
        assertEquals(middle.value, (message.top + message.height / 2).value, 0.5f)
        assertEquals(middle.value, (source.top + source.height / 2).value, 0.5f)
        assertEquals(note.bottom, codeLineAt(3).top)
        // The other lines have nothing under them.
        onNodeWithTag(codeNote(1)).assertDoesNotExist()
        assertEquals(codeLineAt(1).bottom, codeLineAt(2).top)
    }

    /** What said so is a name, and stays on one line however long it is. */
    @Test
    fun what_said_so_stays_on_one_line() = runComposeUiTest {
        val long = "a.rule.with.a.very.long.name:" + "S2259".repeat(12)
        val lines = codeLines(CODE_SNIPPET).marked(0, CodeMark(CodeTone.Info, "Look.", long))
        setContent { TestTheme { Box(Modifier.width(240.dp)) { Marked(lines) } } }
        val source = onNodeWithText(long, useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue(source.height <= CODE_TEXT_LINE, "what said so is ${source.height} tall")
        assertTrue(source.right <= codeBlock().right - CODE_EDGE - CODE_SIDE, "it ends at ${source.right}")
    }

    /** A mark that says nothing has no message under its line, and a mark's source is written only with a message. */
    @Test
    fun a_mark_without_a_message_has_nothing_under_its_line() = runComposeUiTest {
        val lines = codeLines(CODE_SNIPPET).marked(1, CodeMark(CodeTone.Success, source = "rule:42"))
        setContent { TestTheme { Marked(lines) } }
        onNodeWithTag(codeNote(2)).assertDoesNotExist()
        onNodeWithText("rule:42", useUnmergedTree = true).assertDoesNotExist()
        assertEquals(codeLineAt(2).bottom, codeLineAt(3).top)
    }

    /** A mark's description is the state of its line, read with the line's words and never drawn. */
    @Test
    fun a_mark_s_description_is_read_with_its_line() = runComposeUiTest {
        val lines = codeLines(CODE_SNIPPET).marked(1, CodeMark(CodeTone.Warning, gutter = "~", description = "Changed"))
        setContent { TestTheme { Marked(lines) } }
        onNodeWithTag(codeLine(2))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Changed"))
        onNodeWithTag(codeLine(1)).assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.StateDescription))
        onNodeWithText("Changed", useUnmergedTree = true).assertDoesNotExist()
    }

    /**
     * The tones that judge have an alert's icon before their message. The brand's tone and the one without a
     * judgement have none, and their message starts where the code does.
     */
    @Test
    fun the_tones_that_judge_have_an_icon_before_their_message() = runComposeUiTest {
        var tone by mutableStateOf(CodeTone.Primary)
        setContent { TestTheme { Marked(codeLines(CODE_SNIPPET).marked(0, CodeMark(tone, "Look here."))) } }
        val start = codeWords("val one = 1").left
        val lefts = CodeTone.entries.associateWith { each ->
            tone = each
            waitForIdle()
            onNodeWithText("Look here.", useUnmergedTree = true).getUnclippedBoundsInRoot().left - start
        }
        val iconed = CODE_ICON + CODE_BETWEEN
        assertEquals(
            mapOf(
                CodeTone.Primary to 0.dp,
                CodeTone.Info to iconed,
                CodeTone.Success to iconed,
                CodeTone.Warning to iconed,
                CodeTone.Danger to iconed,
                CodeTone.Neutral to 0.dp
            ),
            lefts
        )
    }

    /** A message is said about the code and is no part of it: it stays where it is while the code scrolls sideways. */
    @Test
    fun a_message_does_not_scroll_sideways_with_the_code() = runComposeUiTest {
        val lines = codeLines("$LONG\nshort").marked(0, CodeMark(CodeTone.Warning, "Too long."))
        setContent { TestTheme { Box(Modifier.width(240.dp)) { Marked(lines) } } }
        val message = onNodeWithText("Too long.", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val words = codeWords(LONG).left
        onNode(scrollsSideways).performSemanticsAction(SemanticsActions.ScrollBy) { assertTrue(it(FAR, 0f)) }
        waitForIdle()
        assertEquals(words - with(density) { FAR.toDp() }, codeWords(LONG).left)
        assertEquals(message, onNodeWithText("Too long.", useUnmergedTree = true).getUnclippedBoundsInRoot())
    }

    /** A screen reader comes to a message as one thing, with what said so, after the line it is about. */
    @Test
    fun a_message_is_one_thing_to_a_screen_reader() = runComposeUiTest {
        val lines = codeLines(CODE_SNIPPET).marked(1, CodeMark(CodeTone.Danger, "It may be null.", "rule:42"))
        setContent { TestTheme { Marked(lines) } }
        onNodeWithTag(codeNote(2)).assert(hasText("It may be null.") and hasText("rule:42"))
        // The lines are read one at a time, each as it is written.
        onNodeWithText("val one = 1").assertIsDisplayed()
        onNodeWithText("val two = 2").assertIsDisplayed()
    }

    /**
     * Code is written from the left in every language: in an app read from the right its lines and their numbers
     * start at the left, while the header is laid out as the app is and a message is read as the app is.
     */
    @Test
    fun code_is_laid_out_from_the_left_in_an_app_read_from_the_right_and_its_header_is_not() = runComposeUiTest {
        var locale by mutableStateOf(PantrixLocale.English)
        val lines = codeLines(CODE_SNIPPET).marked(1, CodeMark(CodeTone.Info, "Look here.", "rule:42"))
        setContent {
            TestTheme(locale = locale) {
                Box(Modifier.width(400.dp)) {
                    PantrixCodeBlock(lines = lines, title = "A.kt", lineNumbers = true, tagKey = "code")
                }
            }
        }

        fun code(): List<Dp> = listOf(
            codeNumberOf(1).left,
            codeWords("val one = 1").left,
            onNodeWithText("Look here.", useUnmergedTree = true).getUnclippedBoundsInRoot().left,
            onNodeWithText("rule:42", useUnmergedTree = true).getUnclippedBoundsInRoot().right
        )

        fun direction(text: String): LayoutDirection =
            onNodeWithText(text, useUnmergedTree = true).textLayout().layoutInput.layoutDirection
        val leftToRight = code()
        val block = codeBlock()
        assertEquals(block.left + CODE_EDGE + CODE_SIDE, onNodeWithText("A.kt").getUnclippedBoundsInRoot().left)
        assertEquals(LayoutDirection.Ltr, direction("Look here."))
        locale = PantrixLocale.Arabic
        waitForIdle()
        assertEquals(leftToRight, code(), "the code, its numbers and the place of a message")
        assertEquals(block.right - CODE_EDGE - CODE_SIDE, onNodeWithText("A.kt").getUnclippedBoundsInRoot().right)
        assertEquals(block.left + CODE_EDGE + COPY_INSET, onNodeWithTag(CODE_COPY).getUnclippedBoundsInRoot().left)
        assertEquals(LayoutDirection.Rtl, direction("Look here."), "a message is read as the app is")
        assertEquals(LayoutDirection.Ltr, direction("val one = 1"), "a line of code is read from the left")
    }

    /** Given a height, the code scrolls in it under a header that stays, and builds the lines on its screen alone. */
    @Test
    fun in_a_height_the_code_scrolls_under_a_header_that_stays() = runComposeUiTest {
        setContent { TestTheme { Code(code = MANY_LINES, modifier = Modifier.height(200.dp), title = "A.kt") } }
        assertEquals(200.dp, codeBlock().height)
        val title = onNodeWithText("A.kt").getUnclippedBoundsInRoot()
        onNodeWithTag(codeLine(1)).assertIsDisplayed()
        onNodeWithTag(codeLine(150)).assertDoesNotExist()
        onNode(CODE_LIST).performScrollToNode(hasTestTag(codeLine(150)))
        onNodeWithTag(codeLine(150)).assertIsDisplayed()
        onNodeWithTag(codeLine(1)).assertDoesNotExist()
        assertEquals(title, onNodeWithText("A.kt").getUnclippedBoundsInRoot(), "the header stays")
        assertEquals(200.dp, codeBlock().height)
    }

    @Test
    fun a_finger_scrolls_code_that_has_a_height() = runComposeUiTest {
        setContent { TestTheme { Code(code = MANY_LINES, modifier = Modifier.height(200.dp)) } }
        val before = codeLineAt(4).top
        onNodeWithTag(CODE_BLOCK).performTouchInput { swipeUp(startY = bottom - 10f, endY = top + 70f) }
        waitForIdle()
        val moved = runCatching { codeLineAt(4).top }.getOrNull()
        assertTrue(moved == null || moved < before, "the fourth line is at $moved, and was at $before")
    }

    /**
     * In a page that scrolls the block is told no height. It is then as tall as its lines, which are all built, and
     * takes no drag: the page scrolls under a finger that is put on the code.
     */
    @Test
    fun in_a_page_that_scrolls_the_block_is_as_tall_as_its_lines_and_the_page_scrolls() = runComposeUiTest {
        val page = ScrollState(0)
        setContent {
            TestTheme {
                Column(Modifier.testTag(PAGE).verticalScroll(page)) {
                    Code(code = MANY_LINES)
                    Box(Modifier.size(40.dp))
                }
            }
        }
        assertEquals(CODE_UNDER_STRIP + CODE_LINE * LINES + CODE_OVER + CODE_EDGE, codeBlock().height)
        onNodeWithTag(codeLine(LINES)).assertExists()
        onNodeWithTag(PAGE).performTouchInput { swipeUp(startY = centerY, endY = centerY - 300f) }
        waitForIdle()
        assertTrue(page.value > 0, "the page did not scroll")
        assertEquals(codeBlock().top + CODE_UNDER_STRIP, codeLineAt(1).top, "the lines stay where they are")
    }

    /**
     * Code of more than three hundred lines is not built whole where it is told no height: its lines take the
     * window's height and scroll in it. Code of three hundred lines is still as tall as its lines.
     */
    @Test
    fun code_of_many_lines_is_no_taller_than_the_window_in_a_page_that_scrolls() = runComposeUiTest {
        var count by mutableStateOf(THREE_HUNDRED)
        var window = 0.dp
        setContent {
            window = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() }
            TestTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Code(code = List(count) { "line" }.joinToString("\n"), copyable = false)
                }
            }
        }
        assertEquals(CODE_LINE * THREE_HUNDRED + (CODE_EDGE + CODE_OVER) * 2, codeBlock().height)
        onNodeWithTag(codeLine(THREE_HUNDRED)).assertExists()
        count = THREE_HUNDRED + 1
        waitForIdle()
        assertEquals(window, codeBlock().height, "a line more than three hundred")
        onNodeWithTag(codeLine(THREE_HUNDRED)).assertDoesNotExist()
        onNode(CODE_LIST).performScrollToNode(hasTestTag(codeLine(THREE_HUNDRED + 1)))
        onNodeWithTag(codeLine(THREE_HUNDRED + 1)).assertIsDisplayed()
    }

    /**
     * Told no width, as in a row that scrolls sideways, a block is as wide as its widest line and the room at its
     * two sides, and has nothing to scroll sideways itself.
     */
    @Test
    fun told_no_width_a_block_is_as_wide_as_its_widest_line() = runComposeUiTest {
        setContent {
            TestTheme {
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    Code(code = "$LONG\nshort", lineNumbers = true, copyable = false)
                }
            }
        }
        val words = codeWords(LONG)
        val block = codeBlock()
        assertTrue(words.width > 1000.dp, "the long line is ${words.width} wide")
        assertEquals(words.right + CODE_SIDE + CODE_EDGE, block.right, "the block ends a side's room after its line")
        assertEquals(block.width - CODE_EDGE * 2, codeLineAt(1).width)
        assertEquals(codeLineAt(1).width, codeLineAt(2).width, "a short line is as wide as the block")
        assertNull(codeSideways())
    }

    /** Code of nothing is one empty line: the block is as tall as a line and its frame. */
    @Test
    fun code_of_nothing_is_one_empty_line() = runComposeUiTest {
        setContent { TestTheme { Code(code = "", copyable = false) } }
        assertEquals(CODE_LINE + (CODE_EDGE + CODE_OVER) * 2, codeBlock().height)
        assertEquals(CODE_LINE, codeLineAt(1).height)
    }

    /** A text and its own lines are one block: the two ways of giving the code set it out alike. */
    @Test
    fun a_text_is_set_out_as_its_lines_are() = runComposeUiTest {
        var asLines by mutableStateOf(false)
        val code = "one\r\ntwo\n\nfour\n"
        setContent { TestTheme { if (asLines) Marked(codeLines(code)) else Code(code = code) } }

        fun tops(): List<Dp> = (1..4).map { codeLineAt(it).top }
        val ofAText = tops()
        onNodeWithTag(codeLine(5)).assertDoesNotExist()
        onNodeWithText("four", useUnmergedTree = true).assertExists()
        asLines = true
        waitForIdle()
        assertEquals(ofAText, tops())
    }

    /**
     * Copied again while the button still says that it was, the button has its own name for a moment and says it once
     * more: a screen reader is told of a change of words, and not of the same ones.
     */
    @Test
    fun a_second_copy_is_said_again() = runComposeUiTest {
        val clipboard = CountingClipboard()
        setContent { TestTheme { OnA(clipboard) { Code() } } }
        mainClock.autoAdvance = false
        onNodeWithTag(CODE_COPY).performSemanticsAction(SemanticsActions.OnClick)
        mainClock.advanceTimeBy(A_MOMENT)
        onNodeWithTag(CODE_COPY).assertContentDescriptionEquals("Copied")
        onNodeWithTag(CODE_COPY).performSemanticsAction(SemanticsActions.OnClick)
        mainClock.advanceTimeBy(A_MOMENT)
        assertEquals(2, clipboard.writes)
        onNodeWithTag(CODE_COPY).assertContentDescriptionEquals("Copy")
        mainClock.advanceTimeBy(300)
        onNodeWithTag(CODE_COPY).assertContentDescriptionEquals("Copied")
    }

    /** The button is an icon alone: a pointer that rests on it is told what it does. */
    @Test
    fun a_tooltip_names_the_button_that_copies() = runComposeUiTest {
        setContent { TestTheme { Code() } }
        onNodeWithTag(CODE_COPY).performMouseInput { moveTo(center) }
        waitUntil(timeoutMillis = 3_000) { onAllNodesWithText("Copy").fetchSemanticsNodes().isNotEmpty() }
    }

    /** The button copies the code, tells the caller, and says that it did, in the theme's words. */
    @Test
    fun the_button_copies_the_code_and_says_that_it_did() = runComposeUiTest {
        val clipboard = CountingClipboard()
        val heard = mutableListOf<Boolean>()
        setContent { TestTheme { OnA(clipboard) { Code(onCopy = { heard += it }) } } }
        onNodeWithTag(CODE_COPY).assertContentDescriptionEquals("Copy")
        mainClock.autoAdvance = false
        onNodeWithTag(CODE_COPY).performClick()
        advanceTimeBy(A_MOMENT)
        assertEquals(1, clipboard.writes)
        assertEquals(listOf(true), heard)
        onNodeWithTag(CODE_COPY).assertContentDescriptionEquals("Copied")
        clipboard.refuses = true
        onNodeWithTag(CODE_COPY).performSemanticsAction(SemanticsActions.OnClick)
        advanceTimeBy(A_MOMENT)
        assertEquals(listOf(true, false), heard)
    }

    /** A copy is reported as the block's, with whether it got there and nothing of the code. */
    @Test
    fun a_copy_is_reported_as_the_block_s_with_whether_it_got_there() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val clipboard = CountingClipboard()
        setContent {
            TestTheme(analytics = analytics) { OnA(clipboard) { TestScope("orders") { Code(title = "A.kt") } } }
        }
        onNodeWithTag("orders.$CODE_COPY").performClick()
        waitForIdle()
        clipboard.refuses = true
        onNodeWithTag("orders.$CODE_COPY").performClick()
        waitForIdle()
        assertEquals(
            listOf(
                Told("CodeBlock", "copy", "orders.$CODE_BLOCK", mapOf("copied" to "true")),
                Told("CodeBlock", "copy", "orders.$CODE_BLOCK", mapOf("copied" to "false"))
            ),
            analytics.events.map { Told(it.component, it.action, it.testTag, it.props) }
        )
        assertEquals(listOf("orders", "orders"), analytics.events.map { it.screen })
    }

    /** A block is tagged by its key, and its lines by their numbers, which start at the first line's. */
    @Test
    fun a_block_and_its_parts_are_tagged_by_the_block_s_key() = runComposeUiTest {
        val lines = codeLines(CODE_SNIPPET).marked(0, CodeMark(CodeTone.Info, "Look here."))
        setContent { TestTheme { Marked(lines, firstLineNumber = 7) } }
        listOf(CODE_BLOCK, CODE_COPY, codeLine(7), codeLine(8), codeLine(9), codeNote(7)).forEach { tag ->
            onNodeWithTag(tag).assertExists()
        }
        onNodeWithTag(codeLine(1)).assertDoesNotExist()
        onNodeWithTag(codeLine(10)).assertDoesNotExist()
        // A screen reader walks the block as one group: its header, then its lines.
        val said = onNodeWithTag(CODE_BLOCK).fetchSemanticsNode().config
        assertEquals(true, said.getOrNull(SemanticsProperties.IsTraversalGroup))
    }

    /** A call's own style changes what it names, and leaves the rest as the platform has it. */
    @Test
    fun a_call_s_own_style_changes_what_it_names() = runComposeUiTest {
        var style by mutableStateOf<CodeBlockStyle?>(null)
        val lines = codeLines(CODE_SNIPPET).marked(0, CodeMark(CodeTone.Info, "Look here."))
        setContent {
            TestTheme {
                Box(Modifier.width(400.dp)) {
                    PantrixCodeBlock(lines = lines, title = "A.kt", lineNumbers = true, style = style, tagKey = "code")
                }
            }
        }

        fun first(): Dp = codeLineAt(1).top - codeBlock().top

        fun words(): Dp = codeWords("val one = 1").left - codeNumberOf(1).right
        assertEquals(CODE_UNDER_HEADER, first())
        style = CodeBlockStyle(headerHeight = 70.dp)
        waitForIdle()
        assertEquals(CODE_EDGE + 70.dp + CODE_EDGE + CODE_OVER, first())
        style = CodeBlockStyle(verticalPadding = 20.dp)
        waitForIdle()
        assertEquals(CODE_EDGE + CODE_HEADER + CODE_EDGE + 20.dp, first())
        assertEquals(codeLineAt(3).bottom + 20.dp + CODE_EDGE, codeBlock().bottom)
        style = CodeBlockStyle(linePadding = 10.dp)
        waitForIdle()
        assertEquals(CODE_TEXT_LINE + 20.dp, codeLineAt(2).height)
        style = CodeBlockStyle(horizontalPadding = 30.dp)
        waitForIdle()
        assertEquals(codeBlock().left + CODE_EDGE + 30.dp, codeNumberOf(1).left)
        assertEquals(codeBlock().left + CODE_EDGE + 30.dp, onNodeWithText("A.kt").getUnclippedBoundsInRoot().left)
        style = CodeBlockStyle(gutterGap = 30.dp)
        waitForIdle()
        assertEquals(30.dp, words())
        style = CodeBlockStyle(iconSize = IconSizeSpec.Fixed(30.dp))
        waitForIdle()
        val message = onNodeWithText("Look here.", useUnmergedTree = true).getUnclippedBoundsInRoot().left
        assertEquals(codeWords("val one = 1").left + 30.dp + CODE_BETWEEN, message)
    }

    /** A style with no edge leaves no room for one, and has no line under the header. */
    @Test
    fun a_style_with_no_edge_leaves_no_room_for_one_and_no_line_under_the_header() = runComposeUiTest {
        setContent { TestTheme { Code(title = "A.kt", style = CodeBlockStyle(borderWidth = 0.dp)) } }
        assertEquals(codeBlock().top + CODE_HEADER + CODE_OVER, codeLineAt(1).top)
        assertEquals(codeBlock().left, codeLineAt(1).left)
        assertEquals(codeBlock().width, codeLineAt(1).width)
    }

    /** The lines stand close, 24dp each, under a header of 44dp. */
    @Test
    fun the_lines_stand_close_under_a_header_of_44dp() = runComposeUiTest {
        setContent { TestTheme { Code(title = "A.kt") } }
        val line = codeLineAt(1)
        assertEquals(24.dp to 44.dp, line.height to line.top - codeBlock().top - CODE_EDGE * 2 - CODE_OVER)
    }

    @Test
    fun density_scales_the_room_around_the_lines() = runComposeUiTest {
        var density by mutableStateOf(PantrixDensity.Comfortable)
        setContent { TestTheme(density = density) { Code(copyable = false) } }
        assertEquals(CODE_LINE, codeLineAt(1).height)
        PantrixDensity.entries.forEach { each ->
            density = each
            waitForIdle()
            val room = CODE_LINE_ROOM * each.scale
            assertEquals((CODE_TEXT_LINE + room * 2).value, codeLineAt(1).height.value, 1f, "a line at $each")
        }
    }

    /** Where the words of the line numbered [number] start. */
    private fun ComposeUiTest.codeWordsOf(number: Int): Dp {
        val words = hasText("line") and hasAnyAncestor(hasTestTag(codeLine(number)))
        return onNode(words, useUnmergedTree = true).getUnclippedBoundsInRoot().left
    }

    /**
     * A page whose clipboard is [clipboard], which can be written to whatever the machine of the tests has. It stands
     * inside the test theme, whose own clipboard it takes the place of.
     */
    @Composable
    private fun OnA(
        clipboard: Clipboard,
        content: @Composable () -> Unit
    ) {
        CompositionLocalProvider(
            LocalClipboard provides clipboard,
            LocalClipboardTraits provides ClipboardTraits(),
            content = content
        )
    }

    /** A clipboard that counts what is put on it, and can refuse. What a clip holds is each platform's to read. */
    private class CountingClipboard : Clipboard {
        var writes = 0
        var refuses = false

        override suspend fun getClipEntry(): ClipEntry? = null

        override suspend fun setClipEntry(clipEntry: ClipEntry?) {
            check(!refuses) { "the clipboard refused" }
            writes++
        }
    }

    private companion object {
        /** A line far too long for any block of the tests. */
        val LONG = "word ".repeat(40).trim()

        const val FOUR = "one\ntwo\nthree\nfour"

        /** How many letters the line of the most letters has, in the test of the widest line. */
        const val MOST_LETTERS = 60

        /** How many lines the long code of the tests has: far more than a window shows. */
        const val LINES = 200

        val MANY_LINES = List(LINES) { "line ${it + 1}" }.joinToString("\n")

        /** The most lines a block builds at once where it is told no height. */
        const val THREE_HUNDRED = 300

        /** A line far enough down for the first lines to be off the screen of a block 200dp tall. */
        const val FAR_DOWN = 40

        /** How far a test scrolls the code sideways, in pixels. */
        const val FAR = 60f

        val TALL = 80.dp
        val COPY_SIZE = 28.dp
        val COPY_INSET = 4.dp

        /** Long enough for a press to be taken and what it changed to be drawn. */
        const val A_MOMENT = 100L

        const val PAGE = "page"

        /** The place of the button that copies among the things a block can have over its code. */
        const val BUTTON_ALONE = 4
        const val TRAILING = "trailing"
        const val LEADING = "leading"
        const val BESIDE = "beside"

        /** The header's colour of the test's own, which what stands at its start is written in. */
        val HEADER_INK = Color(0xFF7A3FD1)

        /** The lazy list the lines are in. */
        val CODE_LIST = hasScrollToNodeAction() and hasAnyAncestor(hasTestTag(CODE_BLOCK))
    }
}

/** These lines with [mark] on the one at [index]. */
internal fun List<CodeLine>.marked(
    index: Int,
    mark: CodeMark
): List<CodeLine> = mapIndexed { at, line -> if (at == index) line.copy(mark = mark) else line }
