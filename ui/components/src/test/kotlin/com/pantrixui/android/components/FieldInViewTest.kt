package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.pantrixui.android.components.inputs.securetextfield.PantrixSecureTextField
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * A field that is typed in is in view with its label, its box and its help: as the keyboard comes up and what scrolls
 * gets shorter, and as the focus comes to a field that is partly out of view.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class FieldInViewTest {
    @Test
    fun a_field_stays_whole_in_view_as_the_page_gets_shorter() = runComposeUiTest {
        staysWholeAsThePageGetsShorter {
            PantrixTextField(
                state = rememberTextFieldState("ada@"),
                label = "Email",
                supportingText = HELP,
                tagKey = "field"
            )
        }
    }

    @Test
    fun a_field_of_a_value_stays_whole_in_view_as_the_page_gets_shorter() = runComposeUiTest {
        staysWholeAsThePageGetsShorter {
            PantrixTextField(
                value = "ada@",
                onValueChange = {},
                label = "Email",
                supportingText = HELP,
                tagKey = "field"
            )
        }
    }

    @Test
    fun a_password_field_stays_whole_in_view_as_the_page_gets_shorter() = runComposeUiTest {
        staysWholeAsThePageGetsShorter(tag = "SecureTextField_field") {
            PantrixSecureTextField(
                state = rememberTextFieldState("secret"),
                label = "Password",
                supportingText = HELP,
                tagKey = "field"
            )
        }
    }

    /** The page is short already, as with the keyboard up, and the next field stands at its edge. */
    @Test
    fun the_focus_brings_a_field_whole_into_view() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.testTag(PAGE).height(200.dp).verticalScroll(rememberScrollState())) {
                    // The box is in view and the help under it is not.
                    Spacer(Modifier.height(130.dp))
                    PantrixTextField(
                        state = rememberTextFieldState(),
                        label = "Email",
                        supportingText = HELP,
                        tagKey = "field"
                    )
                    Spacer(Modifier.height(600.dp))
                }
            }
        }
        onNodeWithTag(FIELD).requestFocus()
        waitForIdle()
        assertWhole(FIELD)
    }

    /** The field stands low in a tall page with the focus in it, and the page then gets too short for its help. */
    private fun ComposeUiTest.staysWholeAsThePageGetsShorter(
        tag: String = FIELD,
        field: @Composable () -> Unit
    ) {
        var tall: Dp by mutableStateOf(500.dp)
        setContent {
            TestTheme {
                Column(Modifier.testTag(PAGE).height(tall).verticalScroll(rememberScrollState())) {
                    Spacer(Modifier.height(300.dp))
                    field()
                    Spacer(Modifier.height(600.dp))
                }
            }
        }
        onNodeWithTag(tag).requestFocus()
        waitForIdle()
        val before = onNodeWithTag(tag).getUnclippedBoundsInRoot()
        assertTrue(before.top >= 300.dp && before.height > 80.dp, "the field at first is at $before")
        // The caret's line is over the new edge, and the help is under it.
        tall = before.bottom - 16.dp
        waitForIdle()
        assertWhole(tag)
    }

    private fun ComposeUiTest.assertWhole(tag: String) {
        val page = onNodeWithTag(PAGE).getUnclippedBoundsInRoot()
        val field = onNodeWithTag(tag).getUnclippedBoundsInRoot()
        assertTrue(field.top >= page.top && field.bottom <= page.bottom + 0.5.dp, "$field in $page")
    }

    private companion object {
        const val PAGE = "page"
        const val FIELD = "TextField_field"
        const val HELP = "We write to it once a month"
    }
}
