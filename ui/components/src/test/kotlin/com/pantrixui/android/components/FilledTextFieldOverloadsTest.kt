package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.inputs.filledtextfield.PantrixFilledTextField
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * The filled text field's other two ways to hold its text. Held as a `String`, it shows what its caller holds and
 * asks for each change, and is drawn as the field on a state is. Bound to a form's field, it takes the field's text,
 * error and name, and submits the form from the keyboard.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class FilledTextFieldOverloadsTest {
    @Test
    fun a_field_of_a_value_asks_for_each_change_and_shows_what_comes_back() = runComposeUiTest {
        var digits by mutableStateOf("")
        val asked = mutableListOf<String>()
        setContent {
            TestTheme {
                PantrixFilledTextField(
                    value = digits,
                    onValueChange = {
                        asked += it
                        if (it.all(Char::isDigit)) digits = it
                    },
                    label = "Amount",
                    maxLength = 4,
                    tagKey = "amount"
                )
            }
        }
        field("amount").performTextInput("12")
        // A change the caller does not take is not shown, and one past the limit is not asked for.
        field("amount").performTextInput("a")
        field("amount").performTextInput("34")
        field("amount").performTextInput("5")
        assertEquals("1234", digits)
        assertEquals(listOf("12", "12a", "1234"), asked)
        field("amount")
            .assert(hasText("1234"))
            .assert(hasText("Amount"))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.MaxTextLength, 4))
    }

    @Test
    fun a_field_of_a_value_runs_its_keyboard_action_and_shows_a_password_as_dots() = runComposeUiTest {
        var password by mutableStateOf("")
        var done = 0
        setContent {
            TestTheme {
                PantrixFilledTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = "Password",
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { done++ }),
                    visualTransformation = PasswordVisualTransformation(),
                    tagKey = "password"
                )
            }
        }
        field("password").performTextInput("secret")
        field("password").performImeAction()
        assertEquals("secret" to 1, password to done)
        field("password")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString(DOT.repeat(6))))
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Password))
    }

    /**
     * The overloads are one component: the same label, icon, clear button and help around the same text are the same
     * pixels, whichever text field is underneath, with the label at rest and with it above a text.
     */
    @Test
    fun a_field_of_a_value_is_drawn_as_the_field_on_a_state_is() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.background(PantrixTheme.colors.background)) {
                    PantrixFilledTextField(
                        state = rememberTextFieldState("Ada Lovelace"),
                        label = "Name",
                        supportingText = "As it is on your card",
                        leadingIcon = { PantrixIcon(PantrixIcons.Person, contentDescription = null) },
                        showClearButton = true,
                        maxLength = 40,
                        tagKey = "state"
                    )
                    PantrixFilledTextField(
                        value = "Ada Lovelace",
                        onValueChange = {},
                        label = "Name",
                        supportingText = "As it is on your card",
                        leadingIcon = { PantrixIcon(PantrixIcons.Person, contentDescription = null) },
                        showClearButton = true,
                        maxLength = 40,
                        tagKey = "value"
                    )
                    PantrixFilledTextField(state = rememberTextFieldState(), label = "Name", tagKey = "empty_state")
                    PantrixFilledTextField(value = "", onValueChange = {}, label = "Name", tagKey = "empty_value")
                }
            }
        }
        assertSamePixels(pixelsOf("state"), pixelsOf("value"), "with a text")
        assertSamePixels(pixelsOf("empty_state"), pixelsOf("empty_value"), "at rest")
    }

    @Test
    fun a_form_s_field_takes_what_is_typed_and_a_reset_reaches_the_screen() = runComposeUiTest {
        lateinit var name: FormField<String>
        setContent {
            TestTheme {
                TestScope("Signup") {
                    name = rememberFormState().field("name", initial = "")
                    PantrixFilledTextField(field = name, label = "Name", showClearButton = true)
                }
            }
        }
        // The field's id is the tag, inside its scope.
        val node = onNodeWithTag("Signup.FilledTextField_name")
        node.performTextInput("Ada")
        waitForIdle()
        assertEquals("Ada", name.value)
        onNodeWithTag("Signup.FilledTextFieldClear_name").assertExists()
        name.reset("Grace")
        node.assert(hasText("Grace"))
    }

    /** Not while the user is still in the field: an error before they have done anything is noise. */
    @Test
    fun leaving_a_form_s_field_shows_its_error_in_place_of_its_help() = runComposeUiTest {
        lateinit var name: FormField<String>
        setContent {
            TestTheme {
                val form = rememberFormState()
                name = form.field("name", initial = "", Rules.notBlank("Enter your name"))
                Column {
                    PantrixFilledTextField(field = name, label = "Name", supportingText = "As it is on your card")
                    PantrixFilledTextField(field = form.field("email", initial = ""), label = "Email")
                }
            }
        }
        field("name").performClick()
        field("name").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
        field("email").performClick()
        field("name").assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Enter your name"))
        field("name").assert(hasText("Enter your name")).assert(!hasText("As it is on your card"))
        field("name").performTextInput("Ada")
        waitForIdle()
        assertNull(name.error)
        field("name").assert(hasText("As it is on your card")).assert(!hasText("Enter your name"))
    }

    @Test
    fun the_keyboard_action_submits_the_form_or_sends_the_focus_to_its_first_error() = runComposeUiTest {
        var saved = 0
        setContent {
            TestTheme {
                val form = rememberFormState()
                Column {
                    PantrixFilledTextField(
                        field = form.field("name", initial = "", Rules.notBlank("Enter your name")),
                        label = "Name"
                    )
                    // No action is named: a field of one line that submits a form is given Done.
                    PantrixFilledTextField(field = form.field("city", initial = ""), form = form, label = "City")
                    PantrixButton(text = "Save", onClick = { saved++ }, form = form, tagKey = "save")
                }
            }
        }
        field("city").assert(SemanticsMatcher.expectValue(SemanticsProperties.ImeAction, ImeAction.Done))
        field("city").performImeAction()
        field("name").assertIsFocused()
        assertEquals(0, saved)
        field("name").performTextInput("Ada")
        field("city").performImeAction()
        assertEquals(1, saved)
    }

    /** The field bound to [key], or tagged with it. */
    private fun ComposeUiTest.field(key: String): SemanticsNodeInteraction = onNodeWithTag("FilledTextField_$key")

    /** The field [key] as it is drawn, with what is behind it. */
    private fun ComposeUiTest.pixelsOf(key: String): PixelMap = field(key).captureToImage().toPixelMap()
}

/** The character a password's letters are drawn as. */
private const val DOT = "•"
