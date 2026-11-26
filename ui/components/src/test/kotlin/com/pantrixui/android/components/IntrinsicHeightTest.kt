package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.listitem.PantrixListItem
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.checkbox.PantrixCheckbox
import com.pantrixui.android.components.elements.radiobutton.PantrixRadioButton
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.inputs.textarea.PantrixTextArea
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * A row as tall as its tallest child asks each child how tall it is before it measures it
 * (`Modifier.height(IntrinsicSize.Min)`): a control that answered less than it draws would be squashed there, its
 * text cut. Each control of a form answers what it draws.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class IntrinsicHeightTest {
    @Test
    fun a_control_is_as_tall_in_a_row_of_intrinsic_height_as_on_its_own() = runComposeUiTest {
        setContent {
            TestTheme {
                // Scrolled, so that every control has all the height it asks for below the window's edge too.
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    CONTROLS.forEach { (key, control) ->
                        Box(Modifier.testTag("alone_$key")) { control() }
                        Row(Modifier.height(IntrinsicSize.Min)) {
                            Box(Modifier.width(8.dp).fillMaxHeight())
                            Box(Modifier.testTag("in_a_row_$key")) { control() }
                        }
                    }
                }
            }
        }
        val squashed = CONTROLS.map { it.first }.filter { heightOf("alone_$it") != heightOf("in_a_row_$it") }
        assertEquals(emptyList(), squashed, "squashed in a row of intrinsic height")
    }

    private fun ComposeUiTest.heightOf(tag: String): Int = onNodeWithTag(tag).fetchSemanticsNode().size.height

    private companion object {
        /** The controls of a form, each by a key. */
        val CONTROLS: List<Pair<String, @Composable () -> Unit>> = listOf(
            "button" to { PantrixButton("Not now", onClick = {}) },
            "button_of_a_height" to { PantrixButton("Not now", onClick = {}, modifier = Modifier.height(44.dp)) },
            "text_field" to { PantrixTextField("Ada", onValueChange = {}, label = "Name") },
            "text_area" to { PantrixTextArea("A line", onValueChange = {}, label = "Notes") },
            "switch" to { PantrixSwitchButton(true, {}, label = "Notify me") },
            "checkbox" to { PantrixCheckbox(true, {}, label = "Agree") },
            "radio" to { PantrixRadioButton(true, {}, label = "Daily") },
            "segments" to {
                PantrixSegmentButton(listOf(SegmentOption(1, "Day"), SegmentOption(2, "Week")), 1, {})
            },
            "list_item" to { PantrixListItem("Inbox", supportingText = "Three new", onClick = {}) }
        )
    }
}
