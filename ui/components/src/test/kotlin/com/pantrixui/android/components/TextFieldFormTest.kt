package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.input.ImeAction
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.FormState
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.foundation.testing.TestScope
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * A text field bound to a form's field takes the field's text, error and name: typing reaches the field, a change in
 * code reaches the screen, the error shows once the user has left, and the keyboard's action key submits the form
 * through its button.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TextFieldFormTest {
    @Test
    fun typing_reaches_the_field_and_a_reset_reaches_the_screen() = runComposeUiTest {
        lateinit var name: FormField<String>
        setContent {
            TestTheme {
                name = rememberFormState().field("name", initial = "")
                PantrixTextField(field = name, label = "Name")
            }
        }
        field("name").performTextInput("Ada")
        waitForIdle()
        assertEquals("Ada", name.value)

        name.reset("Grace")
        field("name").assert(hasText("Grace"))
    }

    @Test
    fun the_field_starts_with_the_value_its_form_gave_it() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixTextField(field = rememberFormState().field("city", initial = "Ankara"), label = "City")
            }
        }
        field("city").assert(hasText("Ankara")).assert(hasText("City"))
    }

    /** Not while the user is still in the field: an error before they have done anything is noise. */
    @Test
    fun leaving_the_field_shows_its_error_in_place_of_its_help() = runComposeUiTest {
        lateinit var name: FormField<String>
        setContent {
            TestTheme {
                val form = rememberFormState()
                name = form.field("name", initial = "", Rules.notBlank("Enter your name"))
                Column {
                    PantrixTextField(field = name, label = "Name", supportingText = "As it is on your card")
                    PantrixTextField(field = form.field("email", initial = ""), label = "Email")
                }
            }
        }
        field("name").performClick()
        field("name").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
        field("name").assert(hasText("As it is on your card"))
        field("email").performClick()
        field("name").assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Enter your name"))
        // The message takes the help's place: two lines under one box would both ask to be read first.
        field("name").assert(hasText("Enter your name")).assert(!hasText("As it is on your card"))
        // Putting it right takes the message away and brings the help back.
        field("name").performTextInput("Ada")
        waitForIdle()
        assertNull(name.error)
        field("name").assert(hasText("As it is on your card")).assert(!hasText("Enter your name"))
    }

    @Test
    fun a_failed_submit_focuses_the_first_field_in_error() = runComposeUiTest {
        var saved = false
        setContent {
            TestTheme {
                val form = rememberFormState()
                Column {
                    PantrixTextField(field = form.field("email", initial = "ada@example.com", Rules.notBlank("Email")))
                    PantrixTextField(field = form.field("name", initial = "", Rules.notBlank("Enter your name")))
                    PantrixTextField(field = form.field("city", initial = "", Rules.notBlank("Enter your city")))
                    PantrixButton(text = "Save", onClick = { saved = true }, form = form, tagKey = "save")
                }
            }
        }
        onNodeWithTag("Button_save").performClick()
        field("name").assertIsFocused()
        // Every error at once, and not one for each attempt.
        field("city").assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Enter your city"))
        assertEquals(false, saved)
    }

    @Test
    fun the_keyboard_action_submits_the_form() = runComposeUiTest {
        var saved = 0
        setContent {
            TestTheme {
                val form = rememberFormState()
                Column {
                    PantrixTextField(
                        field = form.field("name", initial = "", Rules.notBlank("Enter your name")),
                        form = form,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                    )
                    PantrixButton(text = "Save", onClick = { saved++ }, form = form, tagKey = "save")
                }
            }
        }
        // The action comes straight after the last letter, and the form still sees the letter.
        field("name").performTextInput("Ada")
        field("name").performImeAction()
        assertEquals(1, saved)
    }

    @Test
    fun the_keyboard_action_on_an_invalid_form_focuses_the_error_and_submits_nothing() = runComposeUiTest {
        var saved = 0
        setContent {
            TestTheme {
                val form = rememberFormState()
                Column {
                    PantrixTextField(field = form.field("name", initial = "", Rules.notBlank("Enter your name")))
                    PantrixTextField(
                        field = form.field("city", initial = ""),
                        form = form,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                    )
                    PantrixButton(text = "Save", onClick = { saved++ }, form = form, tagKey = "save")
                }
            }
        }
        field("city").performImeAction()
        field("name").assertIsFocused()
        assertEquals(0, saved)
    }

    @Test
    fun next_moves_the_focus_on_and_submits_nothing() = runComposeUiTest {
        var saved = 0
        setContent {
            TestTheme {
                val form = rememberFormState()
                Column {
                    PantrixTextField(
                        field = form.field("first", initial = ""),
                        form = form,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )
                    PantrixTextField(field = form.field("last", initial = ""), form = form)
                    PantrixButton(text = "Save", onClick = { saved++ }, form = form, tagKey = "save")
                }
            }
        }
        field("first").performTextInput("Ada")
        field("first").performImeAction()
        field("last").assertIsFocused()
        assertEquals(0, saved)
    }

    /**
     * Foundation keeps the default action to itself and never hands it to a handler, so a field of one line that
     * names none is given Done: the action that means the user has finished. A field of several lines is left
     * alone, since there Enter starts a new line, and so is a field that submits no form.
     */
    @Test
    fun a_field_of_one_line_that_names_no_action_gets_done_to_submit_with() = runComposeUiTest {
        var saved = 0
        setContent {
            TestTheme {
                val form = rememberFormState()
                Column {
                    PantrixTextField(field = form.field("name", initial = "Ada"), form = form)
                    PantrixTextField(
                        field = form.field("notes", initial = ""),
                        form = form,
                        lineLimits = TextFieldLineLimits.MultiLine()
                    )
                    PantrixTextField(field = form.field("alone", initial = ""))
                    PantrixButton(text = "Save", onClick = { saved++ }, form = form, tagKey = "save")
                }
            }
        }
        field("name").assert(SemanticsMatcher.expectValue(SemanticsProperties.ImeAction, ImeAction.Done))
        field("notes").assert(SemanticsMatcher.expectValue(SemanticsProperties.ImeAction, ImeAction.Default))
        field("alone").assert(SemanticsMatcher.expectValue(SemanticsProperties.ImeAction, ImeAction.Default))
        field("name").performImeAction()
        assertEquals(1, saved)
    }

    @Test
    fun a_keyboard_action_of_the_caller_s_own_takes_the_place_of_the_submit() = runComposeUiTest {
        var saved = 0
        var searched = ""
        lateinit var query: FormField<String>
        setContent {
            TestTheme {
                val form = rememberFormState()
                query = form.field("query", initial = "")
                Column {
                    PantrixTextField(
                        field = query,
                        form = form,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        onKeyboardAction = { searched = query.value }
                    )
                    PantrixButton(text = "Save", onClick = { saved++ }, form = form, tagKey = "save")
                }
            }
        }
        field("query").performTextInput("ada")
        field("query").performImeAction()
        // The caller's action sees the last letter too.
        assertEquals("ada", searched)
        assertEquals(0, saved)
    }

    @Test
    fun the_form_sends_the_focus_to_a_field_in_error() = runComposeUiTest {
        lateinit var form: FormState
        setContent {
            TestTheme {
                form = rememberFormState()
                Column {
                    PantrixTextField(field = form.field("first", initial = "Ada"))
                    PantrixTextField(field = form.field("name", initial = "", Rules.notBlank("Enter your name")))
                }
            }
        }
        runOnIdle { form.validateAll() }
        runOnIdle { form.focusFirstError() }
        field("name").assertIsFocused()
    }

    @Test
    fun the_field_s_id_is_the_tag_inside_its_scope() = runComposeUiTest {
        setContent {
            TestTheme {
                TestScope("Signup") {
                    PantrixTextField(
                        field = rememberFormState().field("email", initial = "ada@example.com"),
                        showClearButton = true
                    )
                }
            }
        }
        onNodeWithTag("Signup.TextField_email").assertExists()
        onNodeWithTag("Signup.TextFieldClear_email").assertExists()
    }

    /** The field bound to the form's field [id]. */
    private fun ComposeUiTest.field(id: String): SemanticsNodeInteraction = onNodeWithTag("TextField_$id")
}
