package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.checkbox.PantrixCheckbox
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.foundation.diagnostics.PantrixCheck
import com.pantrixui.android.foundation.diagnostics.PantrixFinding
import com.pantrixui.android.foundation.diagnostics.PantrixFindings
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import com.pantrixui.android.testing.advanceTimeBy
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * What a theme's diagnostics find in Pantrix's own components: nothing in Pantrix's own colours, and each check where
 * a call breaks what it looks for.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ComponentDiagnosticsTest {
    @Test
    fun controls_in_pantrix_s_own_colours_are_no_finding_in_either_mode() = runComposeUiTest {
        val findings = PantrixFindings()
        var dark by mutableStateOf(false)
        setContent {
            TestTheme(dark = dark, diagnostics = findings) {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    PantrixButton(text = "Save", onClick = {}, tagKey = "save")
                    PantrixButton(text = "Cancel", onClick = {}, variant = ButtonVariant.Outline, tagKey = "cancel")
                    PantrixIconButton(PantrixIcons.Close, contentDescription = "Close", onClick = {}, tagKey = "close")
                    PantrixCheckbox(checked = true, onCheckedChange = {}, label = "Remember me", tagKey = "remember")
                    PantrixTextField(state = rememberTextFieldState(), label = "Name", tagKey = "name")
                }
            }
        }
        advanceTimeBy(LONG_ENOUGH)
        assertEquals(emptyList(), findings.all, "light")
        dark = true
        advanceTimeBy(LONG_ENOUGH)
        assertEquals(emptyList(), findings.all, "dark")
    }

    @Test
    fun a_button_in_colours_that_do_not_read_is_found_by_its_tag() = runComposeUiTest {
        val findings = PantrixFindings()
        val pale = ButtonColors(container = Color(0xFFEEEEEE), content = Color(0xFFDDDDDD))
        setContent {
            TestTheme(diagnostics = findings) {
                PantrixButton(text = "Save", onClick = {}, colors = pale, tagKey = "save")
            }
        }
        advanceTimeBy(LONG_ENOUGH)
        val finding = findings.all.single()
        assertEquals(listOf(PantrixCheck.LowContrast, "Button", "Button_save"), finding.where())
    }

    @Test
    fun a_button_with_no_fill_on_a_fill_of_another_colour_is_not_measured_on_the_page() = runComposeUiTest {
        val findings = PantrixFindings()
        // White words and no fill of their own: on the dark card they are drawn on they read, and on the page, which
        // is not what they are drawn on, they would not.
        val onTheCard = ButtonColors(container = Color.Transparent, content = Color.White)
        setContent {
            TestTheme(diagnostics = findings) {
                Box(Modifier.background(DARK_CARD)) {
                    ProvidePantrixContentColor(Color.White) {
                        PantrixButton(text = "More", onClick = {}, colors = onTheCard, tagKey = "more")
                    }
                }
            }
        }
        advanceTimeBy(LONG_ENOUGH)
        assertEquals(emptyList(), findings.all)
    }

    @Test
    fun an_icon_button_with_a_blank_name_and_a_field_with_no_name_at_all_are_found() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent {
            TestTheme(diagnostics = findings) {
                Column {
                    PantrixIconButton(PantrixIcons.Close, contentDescription = " ", onClick = {}, tagKey = "close")
                    PantrixTextField(state = rememberTextFieldState(), tagKey = "query")
                }
            }
        }
        advanceTimeBy(LONG_ENOUGH)
        assertEquals(
            listOf(
                listOf(PantrixCheck.MissingName, "IconButton", "IconButton_close"),
                listOf(PantrixCheck.MissingName, "TextField", "TextField_query")
            ),
            findings.all.map { it.where() }
        )
    }

    @Test
    fun two_buttons_of_one_key_and_a_checkbox_its_parent_squeezes_are_found() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent {
            TestTheme(diagnostics = findings) {
                Column {
                    PantrixButton(text = "Save", onClick = {}, tagKey = "save")
                    PantrixButton(text = "Save", onClick = {}, tagKey = "save")
                    Box(Modifier.size(SQUEEZED)) {
                        PantrixCheckbox(checked = true, onCheckedChange = {}, label = "Terms", tagKey = "terms")
                    }
                }
            }
        }
        advanceTimeBy(LONG_ENOUGH)
        assertEquals(
            setOf(
                listOf(PantrixCheck.DuplicateTestTag, "Button", "Button_save"),
                listOf(PantrixCheck.SmallTouchTarget, "Checkbox", "Checkbox_terms")
            ),
            findings.all.map { it.where() }.toSet()
        )
    }

    /** The check, the component and the tag of a finding: where it is, and what was found there. */
    private fun PantrixFinding.where(): List<Any?> = listOf(check, component, testTag)

    private companion object {
        /** Longer than any finding waits: a tag carried twice waits a second and a half. */
        const val LONG_ENOUGH = 2_000L
        val SQUEEZED = 24.dp

        /** A card as dark as gives white words a reading. */
        val DARK_CARD = Color(0xFF202020)
    }
}
