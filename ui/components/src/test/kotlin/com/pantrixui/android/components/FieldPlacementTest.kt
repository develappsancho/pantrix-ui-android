package com.pantrixui.android.components

import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.inputs.textarea.PantrixTextArea
import com.pantrixui.android.components.inputs.textfield.FieldCountPlacement
import com.pantrixui.android.components.inputs.textfield.FieldLabelPlacement
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Where a field's style puts its count and its label: at the label's end over the box, and beside the box. */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class FieldPlacementTest {
    /** A count at the label stands over the box, at the label's end, and none is written under the box. */
    @Test
    fun a_count_at_the_label_stands_over_the_box() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixTextField(
                    state = rememberTextFieldState(),
                    label = "Name",
                    placeholder = "Pantrix Shop",
                    maxLength = 100,
                    style = TextFieldStyle(countPlacement = FieldCountPlacement.Label),
                    tagKey = "name"
                )
            }
        }
        val count = boundsOfText("0/100")
        val inside = boundsOfText("Pantrix Shop")
        val label = boundsOfText("Name")
        assertTrue(count.bottom <= inside.top, "the count over the box")
        assertTrue(count.left >= label.right, "the count after the label")
    }

    /** A label at the start stands beside the box, in its column, and the box starts after it. */
    @Test
    fun a_label_at_the_start_stands_beside_the_box() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixTextArea(
                    state = rememberTextFieldState(),
                    label = "Description",
                    placeholder = "What the project is for",
                    optional = true,
                    style = TextFieldStyle(labelPlacement = FieldLabelPlacement.Start, labelWidth = 120.dp),
                    tagKey = "about"
                )
            }
        }
        val label = boundsOfText("Description")
        val optional = boundsOfText("Optional")
        val inside = boundsOfText("What the project is for")
        assertTrue(label.right <= inside.left, "the label before the box")
        assertTrue(optional.top >= label.bottom, "the word for an empty field under the label")
        assertTrue(label.top < inside.bottom, "the label beside the box, not over it")
    }

    /** A style's placements are part of what it is, and merge as its other fields do. */
    @Test
    fun the_placements_are_part_of_the_style() {
        val own = TextFieldStyle(countPlacement = FieldCountPlacement.Label, labelWidth = 120.dp)
        val merged = TextFieldStyle(labelPlacement = FieldLabelPlacement.Start).merge(own)
        assertEquals(FieldCountPlacement.Label, merged.countPlacement)
        assertEquals(FieldLabelPlacement.Start, merged.labelPlacement)
        assertEquals(120.dp, merged.labelWidth)
        assertEquals(240.dp, own.scaled(2f).labelWidth)
    }

    private fun ComposeUiTest.boundsOfText(text: String): Rect =
        onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
}
