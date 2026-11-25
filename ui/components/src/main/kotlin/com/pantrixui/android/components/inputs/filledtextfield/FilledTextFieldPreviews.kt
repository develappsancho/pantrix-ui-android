package com.pantrixui.android.components.inputs.filledtextfield

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun FilledTextFieldPreview() {
    FilledTextFieldSample(dark = false)
}

@Preview
@Composable
private fun FilledTextFieldDarkPreview() {
    FilledTextFieldSample(dark = true)
}

/**
 * Filled text fields, none of them with the focus: empty with its label at rest in the text's place, holding a text
 * under its label, in error, and disabled.
 */
@Composable
private fun FilledTextFieldSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixFilledTextField(state = rememberTextFieldState(), modifier = Modifier.fillMaxWidth(), label = "Label")
        PantrixFilledTextField(
            state = rememberTextFieldState("Input text"),
            modifier = Modifier.fillMaxWidth(),
            label = "Label"
        )
        PantrixFilledTextField(
            state = rememberTextFieldState("ada@"),
            modifier = Modifier.fillMaxWidth(),
            label = "Email",
            supportingText = "Enter a valid email",
            error = true
        )
        PantrixFilledTextField(
            state = rememberTextFieldState("Input text"),
            modifier = Modifier.fillMaxWidth(),
            enabled = false,
            label = "Disabled"
        )
    }
}
