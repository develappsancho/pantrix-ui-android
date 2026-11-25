package com.pantrixui.android.components

import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.checkbox.CheckboxColors
import com.pantrixui.android.components.elements.checkbox.CheckboxStyle
import com.pantrixui.android.components.elements.checkbox.PantrixCheckbox
import com.pantrixui.android.components.elements.chip.ChipColors
import com.pantrixui.android.components.elements.chip.ChipStyle
import com.pantrixui.android.components.elements.chip.PantrixChip
import com.pantrixui.android.components.elements.radiobutton.PantrixRadioButton
import com.pantrixui.android.components.elements.radiobutton.RadioColors
import com.pantrixui.android.components.elements.radiobutton.RadioStyle
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.inputs.textfield.TextFieldColors
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * An edge, a ring or a line whose style gives it no width is not drawn: Compose draws a line of no width a hairline
 * wide. Each component is drawn twice, its edge in two colours, and the two pictures are the same: an edge drawn a
 * hairline wide would differ, though it lie on a pixel's border at half its strength.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class EdgeOfNoWidthTest {
    private var edge by mutableStateOf(OWN_BROWN)

    @Test
    fun a_chip_s_edge_of_no_width_is_not_drawn() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixChip(
                    label = "Kotlin",
                    onClick = {},
                    style = ChipStyle(borderWidth = 0.dp),
                    colors = ChipColors(border = edge),
                    tagKey = "kotlin"
                )
            }
        }
        assertDrawnTheSameIn("Chip_kotlin")
    }

    @Test
    fun a_text_field_s_edge_of_no_width_is_not_drawn() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixTextField(
                    state = rememberTextFieldState("Ada"),
                    style = TextFieldStyle(borderWidth = 0.dp, focusedBorderWidth = 0.dp),
                    colors = TextFieldColors(border = edge),
                    tagKey = "name"
                )
            }
        }
        assertDrawnTheSameIn("TextField_name")
    }

    @Test
    fun a_radio_button_s_ring_of_no_width_is_not_drawn() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixRadioButton(
                    selected = false,
                    onClick = {},
                    style = RadioStyle(strokeWidth = 0.dp),
                    colors = RadioColors(unselected = edge),
                    tagKey = "one"
                )
            }
        }
        assertDrawnTheSameIn("RadioButton_one")
    }

    @Test
    fun a_checkbox_s_edge_of_no_width_is_not_drawn() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixCheckbox(
                    checked = false,
                    onCheckedChange = {},
                    style = CheckboxStyle(strokeWidth = 0.dp),
                    colors = CheckboxColors(border = edge),
                    tagKey = "terms"
                )
            }
        }
        assertDrawnTheSameIn("Checkbox_terms")
    }

    /** The node tagged [tag] drawn with its edge in one colour and then another, and the two pictures the same. */
    private fun ComposeUiTest.assertDrawnTheSameIn(tag: String) {
        edge = OWN_BROWN
        waitForIdle()
        val brown = drawnAs(tag)
        edge = OWN_TEAL
        waitForIdle()
        val teal = drawnAs(tag)
        assertTrue(brown.sameAs(teal), "an edge of no width drawn in its colour in $tag")
    }

    private fun PixelMap.sameAs(other: PixelMap): Boolean = width == other.width &&
        height == other.height &&
        (0 until height).all { y -> (0 until width).all { x -> this[x, y] == other[x, y] } }
}
