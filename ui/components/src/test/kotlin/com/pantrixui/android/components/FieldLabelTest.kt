package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.inputs.securetextfield.PantrixSecureTextField
import com.pantrixui.android.components.inputs.textarea.PantrixTextArea
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.token.typography.TypeRole
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A field's label: the theme's word at its end for a field that may stay empty, heard after the label, and the type and
 * the room under it that the field's style gives.
 */
@RunWith(RobolectricTestRunner::class)
class FieldLabelTest {
    /** The word stands at the label's end, as wide as the box, and a screen reader hears it after the label. */
    @Test
    fun a_field_that_may_stay_empty_says_so_at_its_label_s_end() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixTextField(
                    state = rememberTextFieldState(),
                    modifier = Modifier.width(FIELD),
                    label = "Description",
                    optional = true,
                    tagKey = "about"
                )
            }
        }
        val field = onNodeWithTag("TextField_about").fetchSemanticsNode().boundsInRoot
        val label = textBounds("Description")
        val word = textBounds("Optional")
        assertEquals(field.right, word.right, HALF_A_PIXEL, "at the label's end")
        assertEquals(label.bottom, word.bottom, ONE_PIXEL, "on the label's line")
        val texts = onNodeWithTag("TextField_about").fetchSemanticsNode().config[SemanticsProperties.Text]
        val said = texts.map { it.text }
        assertTrue(said.indexOf("Description") < said.indexOf("Optional"), "heard after the label: $said")
    }

    @Test
    fun the_word_is_the_theme_s_language_s() = runComposeUiTest {
        setContent {
            TestTheme(locale = PantrixLocale.Turkish) {
                Column {
                    PantrixTextField(
                        state = rememberTextFieldState(),
                        label = "Açıklama",
                        optional = true,
                        tagKey = "a"
                    )
                    PantrixTextArea(state = rememberTextFieldState(), label = "Not", optional = true, tagKey = "b")
                    PantrixSecureTextField(
                        state = rememberTextFieldState(),
                        label = "Parola",
                        optional = true,
                        tagKey = "c"
                    )
                }
            }
        }
        assertEquals(3, onAllWords("İsteğe bağlı"))
    }

    /** A field that may not stay empty writes no word, and its label is as it was. */
    @Test
    fun a_field_that_may_not_stay_empty_writes_no_word() = runComposeUiTest {
        setContent { TestTheme { PantrixTextField(state = rememberTextFieldState(), label = "Name", tagKey = "name") } }
        assertEquals(0, onAllWords("Optional"))
    }

    /** The style's label type and weight set the label, and its gap is the room between the label and the box. */
    @Test
    fun the_style_sets_the_label_s_type_its_weight_and_the_room_under_it() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixTextField(
                    state = rememberTextFieldState(),
                    label = "Name",
                    style = TextFieldStyle(
                        labelRole = TypeRole.Footnote,
                        labelWeight = FontWeight.Bold,
                        labelGap = GAP
                    ),
                    tagKey = "styled"
                )
            }
        }
        val label = onNodeWithText("Name", useUnmergedTree = true).fetchSemanticsNode()
        val layout = mutableListOf<TextLayoutResult>()
        val read = label.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layout)
        assertEquals(true, read, "the label gave its layout")
        assertEquals(FontWeight.Bold, layout.single().layoutInput.style.fontWeight, "the label's weight")
        // The field is its label, the gap and its box: what is under the label is the gap and the box's height.
        val field = onNodeWithTag("TextField_styled").fetchSemanticsNode().boundsInRoot
        val under = with(density) { (GAP + TextFieldStyle.preset.height).toPx() }
        assertEquals(under, field.bottom - label.boundsInRoot.bottom, ONE_PIXEL, "the room under the label")
    }

    private fun ComposeUiTest.textBounds(text: String): Rect =
        onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    private fun ComposeUiTest.onAllWords(text: String): Int =
        onAllNodes(hasText(text), useUnmergedTree = true).fetchSemanticsNodes().size
}

private val FIELD = 320.dp
private val GAP = 10.dp
private const val HALF_A_PIXEL = 0.5f
private const val ONE_PIXEL = 1f
