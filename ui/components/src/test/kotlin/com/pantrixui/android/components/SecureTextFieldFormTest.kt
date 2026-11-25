package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.input.key.Key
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
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.input.ImeAction
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.inputs.securetextfield.PantrixSecureTextField
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.testing.advanceTimeBy
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * A secure text field bound to a form's field takes the field's text, error and name, as a text field does, and
 * submits the form from the keyboard. The button that shows its text is part of it: the focus has not left the field
 * while it is on that button.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SecureTextFieldFormTest {
    @Test
    fun typing_reaches_the_field_and_a_reset_reaches_the_screen() = runComposeUiTest {
        lateinit var password: FormField<String>
        setContent {
            TestTheme {
                TestScope("Login") {
                    password = rememberFormState().field("password", initial = "")
                    PantrixSecureTextField(field = password, label = "Password", showClearButton = true)
                }
            }
        }
        // The field's id is the tag, inside its scope.
        val node = onNodeWithTag("Login.SecureTextField_password")
        node.performTextInput("secret")
        waitForIdle()
        assertEquals("secret", password.value)
        onNodeWithTag("Login.SecureTextFieldClear_password").assertExists()
        onNodeWithTag("Login.SecureTextFieldReveal_password").assertExists()
        password.reset("another")
        waitForIdle()
        advanceTimeBy(A_MOMENT_MS)
        assertEquals(DOT.repeat("another".length), node.textLayout().layoutInput.text.text)
    }

    /**
     * An error shows when the user has left the field, and not before. The button that shows the text is inside the
     * field, so going to it is not leaving: an error would otherwise show to someone who only meant to check what
     * they had typed.
     */
    @Test
    fun leaving_the_field_shows_its_error_and_going_to_its_own_button_does_not() = runComposeUiTest {
        lateinit var password: FormField<String>
        setKeyboardContent {
            TestTheme {
                val form = rememberFormState()
                password = form.field("password", initial = "", Rules.notBlank("Enter your password"))
                Column {
                    PantrixSecureTextField(
                        field = password,
                        label = "Password",
                        supportingText = "At least 8 characters"
                    )
                    PantrixTextField(field = form.field("email", initial = ""), label = "Email")
                }
            }
        }
        field("password").performClick()
        field("password").performKeyInput { pressKey(Key.Tab) }
        reveal("password").assertIsFocused()
        waitForIdle()
        assertNull(password.error)
        field("password").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
        // On from the button, the focus is out of the field.
        reveal("password").performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag("TextField_email").assertIsFocused()
        field("password").assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Enter your password"))
        field("password").assert(hasText("Enter your password")).assert(!hasText("At least 8 characters"))
        field("password").performTextInput("secret")
        waitForIdle()
        assertNull(password.error)
        field("password").assert(hasText("At least 8 characters")).assert(!hasText("Enter your password"))
    }

    @Test
    fun the_keyboard_action_submits_the_form_or_sends_the_focus_to_its_first_error() = runComposeUiTest {
        var signedIn = 0
        setContent {
            TestTheme {
                val form = rememberFormState()
                Column {
                    PantrixTextField(
                        field = form.field("email", initial = "", Rules.notBlank("Enter your email")),
                        label = "Email"
                    )
                    // No action is named: a secure field that submits a form is given Done.
                    PantrixSecureTextField(
                        field = form.field("password", initial = ""),
                        form = form,
                        label = "Password"
                    )
                    PantrixButton(text = "Sign in", onClick = { signedIn++ }, form = form, tagKey = "sign_in")
                }
            }
        }
        field("password").assert(SemanticsMatcher.expectValue(SemanticsProperties.ImeAction, ImeAction.Done))
        field("password").performImeAction()
        onNodeWithTag("TextField_email").assertIsFocused()
        assertEquals(0, signedIn)
        onNodeWithTag("TextField_email").performTextInput("ada@example.com")
        field("password").performImeAction()
        assertEquals(1, signedIn)
    }

    /**
     * `Next` in a form moves the focus on and submits nothing, as it does from a text field: on to the next field,
     * past the button that shows this one's text.
     */
    @Test
    fun next_moves_the_focus_past_the_button_and_submits_nothing() = runComposeUiTest {
        var signedIn = 0
        setContent {
            TestTheme {
                val form = rememberFormState()
                Column {
                    PantrixSecureTextField(
                        field = form.field("current", initial = "secret"),
                        form = form,
                        label = "Current password",
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )
                    PantrixSecureTextField(field = form.field("new", initial = ""), form = form, label = "New password")
                    PantrixButton(text = "Change", onClick = { signedIn++ }, form = form, tagKey = "change")
                }
            }
        }
        field("current").performClick()
        field("current").performImeAction()
        field("new").assertIsFocused()
        assertEquals(0, signedIn)
    }

    /** The field bound to [id]. */
    private fun ComposeUiTest.field(id: String): SemanticsNodeInteraction = onNodeWithTag("SecureTextField_$id")

    /** The button that shows the text of the field bound to [id]. */
    private fun ComposeUiTest.reveal(id: String): SemanticsNodeInteraction =
        onNodeWithTag("SecureTextFieldReveal_$id")
}

/** The character a hidden character is drawn as. */
private const val DOT = "•"

/** Longer than the moment the last character typed is shown for, where the platform shows it. */
private const val A_MOMENT_MS = 2_000L
