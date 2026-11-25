package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.checkbox.PantrixCheckbox
import com.pantrixui.android.components.elements.chip.ChipColors
import com.pantrixui.android.components.elements.chip.PantrixChip
import com.pantrixui.android.components.elements.link.PantrixLink
import com.pantrixui.android.components.elements.radiobutton.PantrixRadioButton
import com.pantrixui.android.components.elements.radiobutton.PantrixRadioGroup
import com.pantrixui.android.components.elements.radiobutton.RadioOption
import com.pantrixui.android.components.elements.segmentbutton.PantrixSegmentButton
import com.pantrixui.android.components.elements.segmentbutton.SegmentOption
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.autoresizetextfield.PantrixAutoResizeTextField
import com.pantrixui.android.components.inputs.filledautoresizetextfield.PantrixFilledAutoResizeTextField
import com.pantrixui.android.components.inputs.filledsecuretextfield.PantrixFilledSecureTextField
import com.pantrixui.android.components.inputs.filledtextfield.PantrixFilledTextField
import com.pantrixui.android.components.inputs.securetextfield.PantrixSecureTextField
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * What a text is drawn in where it is given no colour.
 *
 * On the theme's own grounds, the background and a surface, it is a text token: `textPrimary`, and `textDisabled`
 * for the text of what cannot be used. On a fill it is the colour that reads on the fill: a role's `onColor`, a
 * card's own content colour, the disabled content on the disabled container.
 *
 * The built-in themes give `onSurface` and `textPrimary` one colour, and `disabledContent` and
 * `textDisabled` another, so a test in them cannot say which of them a text took. These run in [TOLD_APART], where
 * each is a colour of its own.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TextColorTest {
    @Test
    fun the_colours_these_tests_tell_apart_are_each_their_own() {
        val colors = TOLD_APART
        val told = listOf(
            colors.onSurface,
            colors.textPrimary,
            colors.textSecondary,
            colors.textDisabled,
            colors.disabledContent,
            colors.primary.onColor,
            colors.primary.onContainer,
            colors.neutral.onContainer
        )
        assertEquals(told.size, told.toSet().size, "two of them are one colour: $told")
    }

    @Test
    fun what_is_typed_in_a_field_is_the_primary_text_colour() = runComposeUiTest {
        setContent {
            TestTheme(colors = TOLD_APART) {
                Column {
                    PantrixTextField(state = rememberTextFieldState("Ada"), tagKey = "a")
                    PantrixFilledTextField(state = rememberTextFieldState("Ada"), tagKey = "a")
                    PantrixSecureTextField(state = rememberTextFieldState("Ada"), tagKey = "a")
                    PantrixFilledSecureTextField(state = rememberTextFieldState("Ada"), tagKey = "a")
                    PantrixAutoResizeTextField(state = rememberTextFieldState("Ada"), tagKey = "a")
                    PantrixFilledAutoResizeTextField(state = rememberTextFieldState("Ada"), tagKey = "a")
                }
            }
        }
        FIELDS.forEach { field -> assertEquals(TOLD_APART.textPrimary, typedIn("${field}_a"), field) }
    }

    @Test
    fun a_chip_s_label_is_the_primary_text_colour_and_on_a_fill_the_fill_s_pair() = runComposeUiTest {
        setContent {
            TestTheme(colors = TOLD_APART) {
                val colors = PantrixTheme.colors
                Column {
                    PantrixChip(label = "Plain", onClick = {})
                    PantrixChip(
                        label = "Given the surface",
                        onClick = {},
                        colors = ChipColors(container = colors.surface)
                    )
                    PantrixChip(
                        label = "Given the brand",
                        onClick = {},
                        colors = ChipColors(container = colors.primary.color)
                    )
                    PantrixChip(label = "Chosen", selected = true, onSelectedChange = {})
                }
            }
        }
        val colors = TOLD_APART
        val expected = mapOf(
            "Plain" to colors.textPrimary,
            "Given the surface" to colors.textPrimary,
            "Given the brand" to colors.primary.onColor,
            "Chosen" to colors.primary.onContainer
        )
        assertEquals(expected, expected.mapValues { (text, _) -> inkOf(text) })
    }

    /** On a surface they took the surface's content colour: the label of a control is a text like any other. */
    @Test
    fun the_labels_of_controls_on_a_surface_are_the_primary_text_colour() = runComposeUiTest {
        setContent {
            TestTheme(colors = TOLD_APART) {
                PantrixSurface {
                    Column {
                        PantrixCheckbox(checked = false, onCheckedChange = {}, label = "Terms")
                        PantrixRadioButton(selected = false, onClick = {}, label = "Card")
                        PantrixSwitchButton(checked = false, onCheckedChange = {}, label = "Wi-Fi")
                        PantrixRadioGroup(options = PLANS, selected = null, onSelect = {}, label = "Plan")
                        PantrixTextField(state = rememberTextFieldState(), label = "Name")
                    }
                }
            }
        }
        listOf("Terms", "Card", "Wi-Fi", "Plan", "Monthly", "Name").forEach { text ->
            assertEquals(TOLD_APART.textPrimary, inkOf(text), text)
        }
    }

    /** The colour of what was typed in the field tagged [tag]. */
    private fun ComposeUiTest.typedIn(tag: String): Color = onNodeWithTag(tag).textLayout().layoutInput.style.color

    private companion object {
        /** Room for a scaffold, which fills what it is given. */
        val PAGE = 120.dp

        /** Every field there is, by the name its tag starts with. */
        val FIELDS = listOf(
            "TextField",
            "FilledTextField",
            "SecureTextField",
            "FilledSecureTextField",
            "AutoResizeTextField",
            "FilledAutoResizeTextField"
        )
        val PLANS = listOf(RadioOption(value = "monthly", label = "Monthly", supportingText = "Billed each month"))

        /** The buttons that have no fill, each with the label it is given here: a disabled one has none either. */
        val DISABLED_WITHOUT_A_FILL = listOf("Skip" to ButtonVariant.Text, "Cancel" to ButtonVariant.Outline)
        val DAYS = listOf(SegmentOption(value = "day", label = "Day"), SegmentOption(value = "week", label = "Week"))
    }
}
