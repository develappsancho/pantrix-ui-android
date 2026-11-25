package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.pantrixui.android.components.inputs.autoresizetextfield.PantrixAutoResizeTextField
import com.pantrixui.android.components.inputs.filledtextfield.FilledTextFieldStyle
import com.pantrixui.android.components.inputs.filledtextfield.PantrixFilledTextField
import com.pantrixui.android.components.inputs.filledtextfield.typed
import com.pantrixui.android.components.inputs.securetextfield.PantrixSecureTextField
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.inputs.textfield.typed
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.typography.TypeRole
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * What a field is typed in, by its style's text role: the body's 16sp, as Material 3 types a field. The placeholder, a
 * filled field's resting label and a field that shrinks its text are set in it as well.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class FieldTextRoleTest {
    @Test
    fun a_field_is_typed_in_the_body() = runComposeUiTest { typesIn(16.sp) }

    /** A style of the call's own names another role. */
    @Test
    fun a_style_names_a_role_of_its_own() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixTextField(
                        value = "Callout",
                        onValueChange = {},
                        style = TextFieldStyle(textRole = TypeRole.Callout),
                        tagKey = "callout"
                    )
                    PantrixFilledTextField(
                        value = "Filled callout",
                        onValueChange = {},
                        style = FilledTextFieldStyle(textRole = TypeRole.Callout),
                        tagKey = "filled_callout"
                    )
                }
            }
        }
        assertEquals(18.sp, onNodeWithTag("TextField_callout").textLayout().layoutInput.style.fontSize)
        assertEquals(18.sp, onNodeWithTag("FilledTextField_filled_callout").textLayout().layoutInput.style.fontSize)
    }

    /** A style that names no role, as one made in place does, types in the body. */
    @Test
    fun a_style_that_names_no_role_types_in_the_body() = runComposeUiTest {
        var typed: TextStyle? = null
        var filled: TextStyle? = null
        var body: TextStyle? = null
        setContent {
            TestTheme {
                typed = TextFieldStyle().typed()
                filled = FilledTextFieldStyle().typed()
                body = PantrixTheme.typography.body
            }
        }
        waitForIdle()
        assertEquals(body, typed)
        assertEquals(body, filled)
    }

    private fun ComposeUiTest.typesIn(size: TextUnit) {
        setContent {
            TestTheme {
                Column {
                    PantrixTextField(value = "Typed", onValueChange = {}, tagKey = "typed")
                    PantrixTextField(state = rememberTextFieldState("Stated"), tagKey = "stated")
                    PantrixSecureTextField(state = rememberTextFieldState("secret"), tagKey = "secret")
                    PantrixTextField(value = "", onValueChange = {}, placeholder = "Placeholder", tagKey = "empty")
                    PantrixFilledTextField(value = "Filled", onValueChange = {}, label = "Raised", tagKey = "filled")
                    PantrixFilledTextField(value = "", onValueChange = {}, label = "Resting", tagKey = "resting")
                    PantrixAutoResizeTextField(value = "Shrinks", onValueChange = {}, tagKey = "shrinks")
                }
            }
        }
        assertEquals(size, onNodeWithTag("TextField_typed").textLayout().layoutInput.style.fontSize, "typed")
        assertEquals(size, onNodeWithTag("TextField_stated").textLayout().layoutInput.style.fontSize, "on a state")
        assertEquals(size, onNodeWithTag("SecureTextField_secret").textLayout().layoutInput.style.fontSize, "secure")
        assertEquals(size, sizeOf("Placeholder"), "the placeholder")
        assertEquals(size, onNodeWithTag("FilledTextField_filled").textLayout().layoutInput.style.fontSize, "filled")
        assertEquals(size, sizeOf("Resting"), "a filled field's label at rest, in the text's place")
        assertEquals(12.sp, sizeOf("Raised"), "a raised label, in the footnote's size")
        // The label's line and the text's stand in the middle of the box: the footnote's 16 and the body's line, 24,
        // in a box 56 tall leave 8 above, and the raised label's middle is 16 under the box's top.
        val box = onNodeWithTag("FilledTextField_filled").getUnclippedBoundsInRoot()
        val raised = onNode(hasText("Raised"), useUnmergedTree = true).getUnclippedBoundsInRoot()
        val middle = (raised.top + raised.bottom) / 2 - box.top
        assertTrue(abs(middle.value - 16f) <= 1f, "the raised label's middle is $middle under the top")
        assertEquals(size, onNodeWithTag("AutoResizeTextField_shrinks").textLayout().layoutInput.style.fontSize)
    }

    private fun ComposeUiTest.sizeOf(words: String): TextUnit = onNode(
        hasText(words) and SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult),
        useUnmergedTree = true
    ).textLayout().layoutInput.style.fontSize
}
