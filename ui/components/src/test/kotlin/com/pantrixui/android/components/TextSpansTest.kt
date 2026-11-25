package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * A span's size in em is a share of the size around it, once: half the size is half the size, wherever the span
 * starts.
 *
 * Each letter is held to a letter of a text that is set in the size the share comes to. The layouts are the ones the
 * texts are drawn from, which each text tells of itself: what a screen reader is given of a plain string is laid out
 * again, in a style that has not been given its font.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TextSpansTest {
    /** Every text as it was last laid out, by its key. */
    private val layouts = mutableMapOf<String, TextLayoutResult>()

    /** How wide a letter is at the text's size, at half of it and at a quarter, as texts in those sizes have it. */
    private var whole = 0f
    private var half = 0f
    private var quarter = 0f

    @Test
    fun a_span_of_half_the_size_is_half_the_size_wherever_it_starts() = runComposeUiTest {
        val cases = mapOf(
            "from the start" to (0 until 4) to spans { addStyle(HALF, 0, 4) },
            "from the middle" to (4 until 8) to spans { addStyle(HALF, 4, 8) },
            "to the end" to (8 until 12) to spans { addStyle(HALF, 8, 12) },
            "where a span before it ends" to (4 until 8) to spans {
                addStyle(MARK, 0, 4)
                addStyle(HALF, 4, 8)
            },
            "where a span after it ends" to (4 until 8) to spans {
                addStyle(HALF, 4, 8)
                addStyle(MARK, 0, 4)
            },
            "where a span before it starts" to (4 until 8) to spans {
                addStyle(MARK, 4, 8)
                addStyle(HALF, 4, 8)
            },
            "where a span after it starts" to (4 until 8) to spans {
                addStyle(HALF, 4, 8)
                addStyle(MARK, 4, 8)
            },
            "inside a span that sets no size" to (4 until 8) to spans {
                addStyle(MARK, 2, 10)
                addStyle(HALF, 4, 8)
            },
            "one letter" to (5 until 6) to spans { addStyle(HALF, 5, 6) }
        )
        val keys = cases.keys.withIndex().associate { (index, case) -> case to "case$index" }
        setContent {
            TestTheme {
                Column {
                    References()
                    cases.forEach { (case, text) ->
                        PantrixText(text = text, style = LARGE, onTextLayout = seen(keys.getValue(case)))
                    }
                }
            }
        }
        measureTheReferences()
        cases.forEach { (case, _) ->
            val (name, halved) = case
            assertLetters(layoutOf(keys.getValue(case)), name) { if (it in halved) half else whole }
        }
    }

    /** Two spans in a row, each of half the size, are each half the size: the second starts where the first ends. */
    @Test
    fun spans_that_follow_one_another_and_one_in_another_each_take_their_share() = runComposeUiTest {
        val inARow = spans {
            addStyle(HALF, 2, 5)
            addStyle(HALF, 5, 9)
        }
        val nested = spans {
            addStyle(HALF, 2, 10)
            addStyle(HALF, 4, 8)
        }
        setContent {
            TestTheme {
                Column {
                    References()
                    PantrixText(text = inARow, style = LARGE, onTextLayout = seen("row"))
                    PantrixText(text = nested, style = LARGE, onTextLayout = seen("nested"))
                }
            }
        }
        measureTheReferences()
        assertLetters(layoutOf("row"), "two spans in a row") { if (it in 2 until 9) half else whole }
        assertLetters(layoutOf("nested"), "a span in a span") {
            when (it) {
                in 4 until 8 -> quarter
                in 2 until 10 -> half
                else -> whole
            }
        }
    }

    /** A paragraph of a text is laid out by itself, with the spans that reach into it starting where it does. */
    @Test
    fun a_span_keeps_its_share_in_each_paragraph_it_runs_through() = runComposeUiTest {
        val paragraphs = spans {
            addStyle(ParagraphStyle(textAlign = TextAlign.Start), 0, 6)
            addStyle(ParagraphStyle(textAlign = TextAlign.Start), 6, 12)
            // From the middle of the first paragraph to the middle of the second, and one within the second.
            addStyle(HALF, 3, 9)
            addStyle(HALF, 10, 11)
        }
        setContent {
            TestTheme {
                Column {
                    References()
                    PantrixText(text = paragraphs, style = LARGE, onTextLayout = seen("paragraphs"))
                }
            }
        }
        measureTheReferences()
        val layout = layoutOf("paragraphs")
        assertEquals(2, layout.lineCount, "the lines of two paragraphs")
        assertLetters(layout, "two paragraphs") { if (it in 3 until 9 || it == 10) half else whole }
    }

    /**
     * The room between letters, in em, is a share of its own span's size. With a size counted twice it was the share
     * of the wrong size.
     */
    @Test
    fun the_room_between_letters_follows_the_size_of_its_span() = runComposeUiTest {
        val spaced = spans { addStyle(SpanStyle(fontSize = 0.5.em, letterSpacing = 0.5.em), 4, 8) }
        setContent {
            TestTheme {
                Column {
                    References()
                    PantrixText(text = spaced, style = LARGE, onTextLayout = seen("spaced"))
                    // Half the size, and half of that between the letters.
                    PantrixText(
                        text = LETTERS,
                        style = LARGE.copy(fontSize = LARGE.fontSize / 2, letterSpacing = LARGE.fontSize / 4),
                        onTextLayout = seen("spacing")
                    )
                }
            }
        }
        measureTheReferences()
        val expected = layoutOf("spacing").getBoundingBox(1).width
        assertTrue(expected > half, "the letters of the reference are not spaced, which tests nothing")
        assertLetters(layoutOf("spaced"), "spaced letters") { if (it in 4 until 8) expected else whole }
    }

    /**
     * A link's style is laid over the link's letters after the link, so a link in a smaller size is a span that
     * starts in the middle of a text: in the style it always has, and in the one it has under a pointer.
     */
    @Test
    fun a_link_s_size_is_a_share_of_the_text_s_at_rest_and_under_a_pointer() = runComposeUiTest {
        val smaller = TextLinkStyles(style = SpanStyle(fontSize = 0.5.em))
        val smallerUnderAPointer = TextLinkStyles(hoveredStyle = SpanStyle(fontSize = 0.5.em))
        val atRest = spans { addLink(LinkAnnotation.Url("https://example.org", smaller), 4, 8) }
        val hovered = spans { addLink(LinkAnnotation.Url("https://example.org", smallerUnderAPointer), 4, 8) }
        setContent {
            TestTheme {
                Column {
                    References()
                    PantrixText(text = atRest, style = LARGE, onTextLayout = seen("rest"))
                    PantrixText(text = hovered, style = LARGE, onTextLayout = seen("hovered"), tagKey = "hovered")
                }
            }
        }
        measureTheReferences()
        assertLetters(layoutOf("rest"), "a smaller link") { if (it in 4 until 8) half else whole }
        assertLetters(layoutOf("hovered"), "a link with no pointer over it") { whole }
        // Over the fifth letter, which is the link's first and stays under the pointer when the link gets smaller.
        val height = layoutOf("hovered").size.height
        onNodeWithTag("Text_hovered").performMouseInput { moveTo(Offset(whole * 4 + half / 2, height / 2f)) }
        waitForIdle()
        assertLetters(layoutOf("hovered"), "a link under a pointer") { if (it in 4 until 8) half else whole }
    }

    /** What a field of a value shows is a text of spans as well, when its caller's transformation makes it one. */
    @Test
    fun a_span_in_what_a_field_of_a_value_shows_is_counted_once_too() = runComposeUiTest {
        val halved = VisualTransformation { text ->
            TransformedText(
                buildAnnotatedString {
                    append(text.text)
                    addStyle(HALF, 4, 8)
                },
                OffsetMapping.Identity
            )
        }
        setContent {
            TestTheme {
                Column {
                    PantrixTextField(value = LETTERS, onValueChange = {}, visualTransformation = halved, tagKey = "one")
                    PantrixTextField(
                        value = LETTERS,
                        onValueChange = {},
                        singleLine = false,
                        visualTransformation = halved,
                        tagKey = "several"
                    )
                }
            }
        }
        listOf("one", "several").forEach { key ->
            val layout = onNodeWithTag("TextField_$key").textLayout()
            val share = layout.getBoundingBox(5).width / layout.getBoundingBox(1).width
            assertEquals(0.5f, share, SHARE_SLACK, "the share of a letter a halved one is, in a field of $key")
        }
    }

    /** The texts the letters of the others are held to: one in the text's size, one in half of it, one in a quarter. */
    @Composable
    private fun References() {
        PantrixText(text = LETTERS, style = LARGE, onTextLayout = seen("whole"))
        PantrixText(text = LETTERS, style = LARGE.copy(fontSize = LARGE.fontSize / 2), onTextLayout = seen("half"))
        PantrixText(text = LETTERS, style = LARGE.copy(fontSize = LARGE.fontSize / 4), onTextLayout = seen("quarter"))
    }

    /** Keeps the last layout of the text [key]. */
    private fun seen(key: String): (TextLayoutResult) -> Unit = { layouts[key] = it }

    private fun ComposeUiTest.measureTheReferences() {
        waitForIdle()
        whole = layoutOf("whole").getBoundingBox(1).width
        half = layoutOf("half").getBoundingBox(1).width
        quarter = layoutOf("quarter").getBoundingBox(1).width
        assertTrue(quarter > 0f && half - quarter > SLACK * 2 && whole - half > SLACK * 2, "$whole, $half and $quarter")
    }

    /** The text [key] as it was last laid out. */
    private fun layoutOf(key: String): TextLayoutResult = layouts.getValue(key)

    /** Every letter of [layout] is as wide as [expected] says of its place. */
    private fun assertLetters(
        layout: TextLayoutResult,
        what: String,
        expected: (Int) -> Float
    ) {
        LETTERS.indices.forEach { index ->
            assertNear(expected(index), layout.getBoundingBox(index).width, "letter $index of $what")
        }
    }

    private fun assertNear(
        expected: Float,
        actual: Float,
        what: String
    ) {
        assertTrue(abs(actual - expected) <= SLACK, "$what is $actual wide, not $expected")
    }

    /**
     * Android counts a span's size in em once wherever the span starts: half the size is half the size, and a text is
     * handed to Android as it was written, with nothing added to it.
     */
    @Test
    @Config(qualifiers = QUALIFIERS)
    fun a_text_with_a_size_in_em_is_laid_out_as_it_was_written() = runComposeUiTest {
        val layouts = mutableMapOf<String, TextLayoutResult>()
        setContent {
            PantrixTheme(darkTheme = false) {
                Column {
                    PantrixText(text = LETTERS, style = LARGE, onTextLayout = { layouts["whole"] = it })
                    PantrixText(text = LETTERS, style = HALVED, onTextLayout = { layouts["half"] = it })
                    PantrixText(text = SIZED, style = LARGE, onTextLayout = { layouts["sized"] = it })
                    PantrixText(text = LINKED, style = LARGE, onTextLayout = { layouts["linked"] = it })
                }
            }
        }
        waitForIdle()
        val whole = layouts.getValue("whole").getBoundingBox(1).width
        val half = layouts.getValue("half").getBoundingBox(1).width
        listOf("sized", "linked").forEach { key ->
            val layout = layouts.getValue(key)
            LETTERS.indices.forEach { index ->
                val expected = if (index in SMALLER) half else whole
                assertEquals(
                    expected,
                    layout.getBoundingBox(index).width,
                    PIXEL_SLACK,
                    "letter $index of the $key text"
                )
            }
        }
        assertSame(SIZED, layouts.getValue("sized").layoutInput.text, "what is laid out")
    }
}

/** Twelve of one letter with [spans] over them. */
private fun spans(spans: AnnotatedString.Builder.() -> Unit): AnnotatedString = buildAnnotatedString {
    append(LETTERS)
    spans()
}

private const val LETTERS = "000000000000"

/** A size large enough for a quarter of it to be told from half of it by a letter's width. */
private val LARGE = TextStyle(fontSize = 48.sp, lineHeight = 56.sp)

/** Half the size around it, and a span that sets no size. */
private val HALF = SpanStyle(fontSize = 0.5.em)
private val MARK = SpanStyle(color = Color.Red)

/** What two layouts of the same letter in the same size may differ by, in pixels. */
private const val SLACK = 0.5f

private val HALVED = TextStyle(fontSize = 24.sp, lineHeight = 56.sp)

/** The letters that are set in half the size: a span and a link that start in the middle of the text. */
private val SMALLER = 4 until 8
private val SIZED: AnnotatedString = buildAnnotatedString {
    append(LETTERS)
    addStyle(HALF, SMALLER.first, SMALLER.last + 1)
}
private val LINKED: AnnotatedString = buildAnnotatedString {
    append(LETTERS)
    addLink(LinkAnnotation.Url("https://example.org", TextLinkStyles(style = HALF)), SMALLER.first, SMALLER.last + 1)
}

/** What whole pixels leave of a letter's width. */
private const val PIXEL_SLACK = 1f

/** The window of the test, and the SDK Robolectric draws natively, as the screenshot tests have them. */
private const val QUALIFIERS = "w400dp-h800dp-mdpi"

/** What whole pixels leave of a share, where letters are whole pixels wide. */
private const val SHARE_SLACK = 0.07f
