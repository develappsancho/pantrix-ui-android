package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.pantrixui.android.components.elements.autotext.PantrixAutoText
import com.pantrixui.android.components.elements.link.PantrixLink
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.token.typography.ProvidePantrixTextStyle
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * A text, a link and a text that shrinks, given no style, are set in the base text: the theme's label, or what the
 * part of the screen around them provides.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TextBaseStyleTest {
    @Test
    fun given_no_style_a_text_is_set_in_the_label() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixText(text = "A text")
                    PantrixLink(text = "A link", onClick = {})
                    PantrixAutoText(text = "An auto text")
                }
            }
        }
        listOf("A text", "A link", "An auto text").forEach { words ->
            assertEquals(14.sp, sizeOf(words), words)
        }
    }

    /** A part that provides its own base text has its texts in it, the fields it leaves out the label's. */
    @Test
    fun a_text_takes_the_base_text_the_part_around_it_provides() = runComposeUiTest {
        setContent {
            TestTheme {
                ProvidePantrixTextStyle(TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold)) {
                    Column {
                        PantrixText(text = "A text")
                        PantrixLink(text = "A link", onClick = {})
                        PantrixAutoText(text = "An auto text")
                    }
                }
            }
        }
        listOf("A text", "A link", "An auto text").forEach { words ->
            val style = styleOf(words)
            assertEquals(30.sp, style.fontSize, words)
            assertEquals(FontWeight.Bold, style.fontWeight, words)
            assertEquals(20.sp, style.lineHeight, "$words: the label's line height still")
        }
    }

    /** The other forms take it too: a text and a text that shrinks of an annotated string, a link to an address. */
    @Test
    fun the_other_forms_take_the_base_text_too() = runComposeUiTest {
        setContent {
            TestTheme {
                ProvidePantrixTextStyle(TextStyle(fontSize = 30.sp)) {
                    Column {
                        PantrixText(text = AnnotatedString("An annotated text"))
                        PantrixLink(text = "A link to an address", url = "https://example.com")
                        PantrixAutoText(text = AnnotatedString("An annotated auto text"))
                    }
                }
            }
        }
        listOf("An annotated text", "A link to an address", "An annotated auto text").forEach { words ->
            assertEquals(30.sp, sizeOf(words), words)
        }
    }

    /** A style given wins over the base text. */
    @Test
    fun a_style_given_wins_over_the_base_text() = runComposeUiTest {
        setContent {
            TestTheme {
                ProvidePantrixTextStyle(TextStyle(fontSize = 30.sp)) {
                    PantrixText(text = "A text", style = TextStyle(fontSize = 11.sp))
                }
            }
        }
        assertEquals(11.sp, sizeOf("A text"))
    }

    private fun ComposeUiTest.styleOf(words: String): TextStyle = onNode(
        hasText(words) and SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult),
        useUnmergedTree = true
    ).textLayout().layoutInput.style

    private fun ComposeUiTest.sizeOf(words: String): TextUnit = styleOf(words).fontSize
}
