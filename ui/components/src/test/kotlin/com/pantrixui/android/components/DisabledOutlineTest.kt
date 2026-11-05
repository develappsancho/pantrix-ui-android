package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.Light
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/**
 * A disabled button keeps its outline and draws it in the disabled colour, as it does its label, whichever kind of
 * button it is. It is filled in the disabled colour only where it has a fill: a text or an outlined button does not
 * turn into a grey shape.
 *
 * Each button sits on white with square corners, so going in from the left along its middle, the first pixel that is
 * not white is the outline. The colours are [TOLD_APART]: the light theme gives the disabled content the colour of a
 * disabled text, and the disabled fill a divider's.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class DisabledOutlineTest {
    @Test
    fun a_disabled_button_draws_its_outline_in_the_disabled_colour() = runComposeUiTest {
        setContent {
            OnWhite {
                PantrixButton(
                    text = "Save",
                    onClick = {},
                    variant = ButtonVariant.Outline,
                    enabled = false,
                    shape = RectangleShape
                )
            }
        }
        assertClose(TOLD_APART.disabledContent, outline(), "the button's outline")
    }

    @Test
    fun a_disabled_icon_button_draws_its_outline_in_the_disabled_colour() = runComposeUiTest {
        setContent {
            OnWhite {
                PantrixIconButton(
                    contentDescription = null,
                    onClick = {},
                    variant = ButtonVariant.Outline,
                    enabled = false,
                    shape = RectangleShape,
                    content = {}
                )
            }
        }
        assertClose(TOLD_APART.disabledContent, outline(), "the icon button's outline")
    }

    @Test
    fun a_disabled_button_is_filled_only_where_it_has_a_fill() = runComposeUiTest {
        setContent {
            OnWhite {
                Column(verticalArrangement = Arrangement.spacedBy(GAP)) {
                    ButtonVariant.entries.forEach { variant ->
                        PantrixButton(
                            text = "",
                            onClick = {},
                            variant = variant,
                            enabled = false,
                            shape = RectangleShape,
                            tagKey = variant.name
                        )
                    }
                }
            }
        }
        ButtonVariant.entries.forEach { variant -> assertFill(variant, "Button_${variant.name.lowercase()}") }
    }

    @Test
    fun a_disabled_icon_button_is_filled_only_where_it_has_a_fill() = runComposeUiTest {
        setContent {
            OnWhite {
                Column(verticalArrangement = Arrangement.spacedBy(GAP)) {
                    ButtonVariant.entries.forEach { variant ->
                        PantrixIconButton(
                            contentDescription = null,
                            onClick = {},
                            variant = variant,
                            enabled = false,
                            shape = RectangleShape,
                            tagKey = variant.name,
                            content = {}
                        )
                    }
                }
            }
        }
        ButtonVariant.entries.forEach { variant -> assertFill(variant, "IconButton_${variant.name.lowercase()}") }
    }

    /** Inside the edge of the disabled button [tag]: white, for a [variant] without a fill, and the disabled fill. */
    private fun ComposeUiTest.assertFill(
        variant: ButtonVariant,
        tag: String
    ) {
        val pixels = onNodeWithTag(tag).captureToImage().toPixelMap()
        val fill = if (variant in UNFILLED) Color.White else TOLD_APART.disabledContainer
        assertClose(fill, pixels[INSIDE, pixels.height / 2], "inside a disabled ${variant.name} button")
    }

    @Composable
    private fun OnWhite(content: @Composable () -> Unit) {
        PantrixTheme(darkTheme = false, colors = TOLD_APART) {
            Box(Modifier.background(Color.White).padding(8.dp).testTag(TAG)) { content() }
        }
    }

    private fun ComposeUiTest.outline(): Color {
        val pixels = onNodeWithTag(TAG).captureToImage().toPixelMap()
        val middle = pixels.height / 2
        return (0 until pixels.width).map { pixels[it, middle] }.first { it != Color.White }
    }

    private companion object {
        const val TAG = "on-white"

        /** The variants without a fill of their own. */
        val UNFILLED = setOf(ButtonVariant.Outline, ButtonVariant.Text)

        /** Inside a button's edge, which is a pixel wide where a dp is one. */
        const val INSIDE = 4
        val GAP = 4.dp
    }
}
