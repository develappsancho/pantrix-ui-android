package com.pantrixui.android.components.elements.radiobutton

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFrame

@Preview
@Composable
private fun RadioButtonPreview() {
    RadioButtonSample(dark = false)
}

@Preview
@Composable
private fun RadioButtonDarkPreview() {
    RadioButtonSample(dark = true)
}

@Preview
@Composable
private fun RadioGroupPreview() {
    RadioGroupSample(dark = false)
}

@Preview
@Composable
private fun RadioGroupDarkPreview() {
    RadioGroupSample(dark = true)
}

/** Radio buttons not selected and selected, one with help under its label, one in error and one disabled. */
@Composable
private fun RadioButtonSample(dark: Boolean) {
    PreviewFrame(dark) {
        PantrixRadioButton(selected = false, onClick = {}, label = "Not selected")
        PantrixRadioButton(
            selected = true,
            onClick = {},
            label = "Selected",
            supportingText = "With a line of help under its label"
        )
        PantrixRadioButton(selected = false, onClick = {}, label = "In error", error = true)
        PantrixRadioButton(selected = true, onClick = {}, enabled = false, label = "Disabled")
    }
}

/** A radio group under its label, with help under its options and one of them that cannot be chosen. */
@Composable
private fun RadioGroupSample(dark: Boolean) {
    PreviewFrame(dark) {
        PantrixRadioGroup(
            options = DELIVERIES,
            selected = "standard",
            onSelect = {},
            label = "Delivery",
            supportingText = "You can change it until the order ships"
        )
    }
}

/** Ways to deliver an order, each with what it means under its label, and one that cannot be chosen. */
private val DELIVERIES = listOf(
    RadioOption("standard", "Standard", supportingText = "Three to five working days"),
    RadioOption("express", "Express", supportingText = "The next working day"),
    RadioOption("pickup", "Pick up in store", supportingText = "Not in your city yet", enabled = false)
)
