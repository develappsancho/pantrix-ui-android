package com.pantrixui.android.components.elements.checkbox

import androidx.compose.runtime.Composable
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFrame

@Preview
@Composable
private fun CheckboxPreview() {
    CheckboxSample(dark = false)
}

@Preview
@Composable
private fun CheckboxDarkPreview() {
    CheckboxSample(dark = true)
}

@Preview
@Composable
private fun TriStateCheckboxPreview() {
    TriStateCheckboxSample(dark = false)
}

@Preview
@Composable
private fun TriStateCheckboxDarkPreview() {
    TriStateCheckboxSample(dark = true)
}

/** A box not checked, a checked one with its supporting text, one in error with its message, and one disabled. */
@Composable
private fun CheckboxSample(dark: Boolean) {
    PreviewFrame(dark) {
        PantrixCheckbox(checked = false, onCheckedChange = {}, label = "Not checked")
        PantrixCheckbox(
            checked = true,
            onCheckedChange = {},
            label = "Checked",
            supportingText = "With a line of help under its label"
        )
        PantrixCheckbox(
            checked = false,
            onCheckedChange = {},
            label = "I accept the terms",
            supportingText = "Accept the terms to go on",
            error = true
        )
        PantrixCheckbox(checked = true, onCheckedChange = {}, enabled = false, label = "Disabled")
    }
}

/** The three states of a box that stands for several, and the one between them turned off. */
@Composable
private fun TriStateCheckboxSample(dark: Boolean) {
    PreviewFrame(dark) {
        ToggleableState.entries.forEach { state ->
            PantrixTriStateCheckbox(state = state, onClick = {}, label = state.name)
        }
        PantrixTriStateCheckbox(
            state = ToggleableState.Indeterminate,
            onClick = {},
            label = "Disabled",
            enabled = false
        )
    }
}
