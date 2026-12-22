package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.foundation.icons.PantrixIcons
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A button that is words in a line: as low as its label, with no room at its sides and no touch target in the layout,
 * and still pressed by a finger from the room around it.
 */
@RunWith(RobolectricTestRunner::class)
class InlineButtonTest {
    @Test
    fun an_inline_button_is_as_low_as_its_label_and_has_no_room_at_its_sides() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixButton(
                        text = "Resend",
                        onClick = {},
                        variant = ButtonVariant.Text,
                        size = ButtonSize.Small,
                        inline = true,
                        tagKey = "resend"
                    )
                }
            }
        }
        val button = bounds("Button_resend")
        val label = onNodeWithText("Resend", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        // As low as its label: no height of its size, and no touch target reserved around it in the layout.
        assertEquals(label.height, button.height, HALF_A_PIXEL, "as low as its label")
        assertEquals(button.left, label.left, HALF_A_PIXEL, "no room before the label")
        assertEquals(button.right, label.right, HALF_A_PIXEL, "no room after it")
    }

    /** Its icon is as it is beside a label of any button, and the button is as tall as the taller of the two. */
    @Test
    fun an_inline_button_with_an_icon_is_as_tall_as_its_icon_or_its_label() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixButton(
                    text = "Back",
                    onClick = {},
                    variant = ButtonVariant.Text,
                    size = ButtonSize.Small,
                    leadingIcon = { PantrixIcon(imageVector = PantrixIcons.ArrowBack, contentDescription = null) },
                    inline = true,
                    tagKey = "back"
                )
            }
        }
        val label = onNodeWithText("Back", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertTrue(bounds("Button_back").height >= label.height - HALF_A_PIXEL, "the label stands whole")
    }

    /** The platform matches a touch to a target smaller than a finger needs: one just under the words presses it. */
    @Test
    fun a_finger_just_under_an_inline_button_presses_it() = runComposeUiTest {
        var pressed = 0
        setContent {
            TestTheme {
                PantrixButton(
                    text = "Resend",
                    onClick = { pressed++ },
                    variant = ButtonVariant.Text,
                    size = ButtonSize.Small,
                    inline = true,
                    tagKey = "near"
                )
            }
        }
        onNodeWithTag("Button_near").performTouchInput { click(Offset(centerX, height + 4f)) }
        assertEquals(1, pressed)
    }

    private fun ComposeUiTest.bounds(tag: String): Rect = onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot
}

private const val HALF_A_PIXEL = 0.5f
