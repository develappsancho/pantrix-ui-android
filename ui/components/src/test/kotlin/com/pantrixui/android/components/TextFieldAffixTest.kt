package com.pantrixui.android.components

import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.inputs.textfield.FieldLook
import com.pantrixui.android.components.inputs.textfield.FieldParts
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.inputs.textfield.TextFieldColors
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.inputs.textfield.outlinedFieldPairs
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The words a text field of one line shows before its text and after it: drawn on either side of it, heard with it,
 * never typed into it, left out of a field of several lines, and held to the placeholder's contrast.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class TextFieldAffixTest {
    @Test
    fun a_prefix_and_a_suffix_stand_on_either_side_of_the_text_and_are_heard_with_it_but_not_typed() =
        runComposeUiTest {
            var text by mutableStateOf("")
            setContent {
                TestTheme {
                    PantrixTextField(
                        value = text,
                        onValueChange = { text = it },
                        label = "Address",
                        prefix = "pantrix.app/w/",
                        suffix = "/home",
                        tagKey = "address"
                    )
                }
            }

            field("address").performTextInput("acme")

            assertEquals("acme", text)
            field("address").assert(hasText("pantrix.app/w/")).assert(hasText("/home")).assert(hasText("acme"))
            val before = onNodeWithText("pantrix.app/w/", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            val after = onNodeWithText("/home", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            val box = field("address").fetchSemanticsNode().boundsInRoot
            assertTrue(before.right < after.left, "the prefix stands before the suffix")
            assertTrue(before.left >= box.left && after.right <= box.right, "both stand in the field")
        }

    @Test
    fun a_field_on_a_state_and_one_of_a_form_take_them_too() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixTextField(state = rememberTextFieldState("5000"), suffix = "events", tagKey = "kept")
                val form = rememberFormState()
                val handle = form.field("handle", initial = "acme", Rules.required("Required"))
                PantrixTextField(field = handle, form = form, prefix = "@")
            }
        }

        field("kept").assert(hasText("5000")).assert(hasText("events"))
        field("handle").assert(hasText("@")).assert(hasText("acme"))
    }

    @Test
    fun a_field_of_several_lines_shows_neither() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixTextField(
                    state = rememberTextFieldState("A note"),
                    lineLimits = TextFieldLineLimits.MultiLine(),
                    prefix = "Re:",
                    tagKey = "note"
                )
            }
        }

        onNodeWithText("Re:", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun the_words_are_held_to_the_contrast_of_text_on_the_field_s_fill() {
        val colors = TextFieldColors(container = Color.White, placeholder = Color.Gray)
        val look = FieldLook(
            TextFieldStyle(),
            colors,
            enabled = true,
            editable = true,
            error = false,
            singleLine = true
        )
        val parts = FieldParts(
            label = null,
            placeholder = null,
            supportingText = null,
            leadingIcon = null,
            trailingIcon = null,
            showClearButton = false,
            counterLimit = null,
            contentDescription = null,
            suffix = "events"
        )

        val pair = ContrastPair("prefix and suffix on container", Color.Gray, Color.White, ContrastNeed.Text)
        assertTrue(pair in outlinedFieldPairs(look, parts))
        assertTrue(outlinedFieldPairs(look, parts.withoutWords()).none { it.what == pair.what })
    }

    private fun FieldParts.withoutWords(): FieldParts = FieldParts(
        label = label,
        placeholder = placeholder,
        supportingText = supportingText,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        showClearButton = showClearButton,
        counterLimit = counterLimit,
        contentDescription = contentDescription
    )

    private fun ComposeUiTest.field(key: String): SemanticsNodeInteraction = onNodeWithTag("TextField_$key")
}
