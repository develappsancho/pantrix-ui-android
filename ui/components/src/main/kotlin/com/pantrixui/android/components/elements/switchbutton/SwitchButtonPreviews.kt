package com.pantrixui.android.components.elements.switchbutton

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFrame

@Preview
@Composable
private fun SwitchButtonPreview() {
    SwitchButtonSample(dark = false)
}

@Preview
@Composable
private fun SwitchButtonDarkPreview() {
    SwitchButtonSample(dark = true)
}

/** Switches off, on with help under its label, in error, and disabled. */
@Composable
private fun SwitchButtonSample(dark: Boolean) {
    PreviewFrame(dark) {
        PantrixSwitchButton(checked = false, onCheckedChange = {}, label = "Off")
        PantrixSwitchButton(
            checked = true,
            onCheckedChange = {},
            label = "On",
            supportingText = "With a line of help under its label"
        )
        PantrixSwitchButton(checked = false, onCheckedChange = {}, label = "Two-step sign-in", error = true)
        PantrixSwitchButton(checked = true, onCheckedChange = {}, enabled = false, label = "Disabled")
    }
}
