package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.input.ImeAction
import com.pantrixui.android.components.inputs.common.forActions
import com.pantrixui.android.components.inputs.textarea.PantrixTextArea
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** What Enter does in a field of a value given a handler and no action, and where a field of several lines is named. */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class FieldActionsAndNamesTest {
    /** A field of one line that names no action runs the one handler it was given, whichever it is of. */
    @Test
    fun enter_runs_the_handler_of_a_field_of_a_value_that_names_no_action() = runComposeUiTest {
        var searched = 0
        var done = 0
        var text by mutableStateOf("ada")
        setContent {
            TestTheme {
                Column {
                    PantrixTextField(
                        value = text,
                        onValueChange = { text = it },
                        label = "Search",
                        keyboardActions = KeyboardActions(onSearch = { searched++ }),
                        tagKey = "search"
                    )
                    PantrixTextField(
                        value = text,
                        onValueChange = { text = it },
                        label = "Name",
                        keyboardActions = KeyboardActions(onAny = { done++ }),
                        tagKey = "name"
                    )
                }
            }
        }
        onNodeWithTag("TextField_search").requestFocus()
        onNodeWithTag("TextField_search").performKeyInput { pressKey(Key.Enter) }
        onNodeWithTag("TextField_name").requestFocus()
        onNodeWithTag("TextField_name").performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        assertEquals(1 to 1, searched to done)
        assertEquals("ada", text)
    }

    /** An action that is named is kept, and so are the options of a field of several lines or with no handler. */
    @Test
    fun an_action_is_chosen_only_where_none_is_named_and_a_handler_waits_for_one() {
        val none = KeyboardOptions.Default
        val send = KeyboardActions(onSend = {})
        assertEquals(ImeAction.Send, none.forActions(send, singleLine = true).imeAction)
        assertEquals(none, none.forActions(send, singleLine = false))
        assertEquals(none, none.forActions(KeyboardActions.Default, singleLine = true))
        val go = KeyboardOptions(imeAction = ImeAction.Go)
        assertEquals(go, go.forActions(send, singleLine = true))
        assertEquals(ImeAction.Done, none.forActions(KeyboardActions(onAny = {}), singleLine = true).imeAction)
        assertEquals(none, none.forActions(KeyboardActions(onNext = {}, onPrevious = {}), singleLine = true))
    }

    /**
     * The name of a text area with no label is inside it and merged into it: on the area's own node Android would
     * give a screen reader no steps by the line. A field of one line keeps it on its own node.
     */
    @Test
    fun a_text_area_is_named_inside_and_a_field_of_one_line_on_itself() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixTextArea(value = "a", onValueChange = {}, contentDescription = "Note", tagKey = "note")
                    PantrixTextField(value = "a", onValueChange = {}, contentDescription = "Name", tagKey = "name")
                }
            }
        }

        fun own(tag: String): List<String>? = onNodeWithTag(tag, useUnmergedTree = true)
            .fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription)
        onNodeWithTag("TextArea_note").assertContentDescriptionEquals("Note")
        assertNull(own("TextArea_note"), "the area's own node")
        onNodeWithTag("TextField_name").assertContentDescriptionEquals("Name")
        assertEquals(listOf("Name"), own("TextField_name"))
    }
}
