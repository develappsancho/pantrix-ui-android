package com.pantrixui.android.components.inputs.filledsecuretextfield

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun FilledSecureTextFieldPreview() {
    FilledSecureTextFieldSample(dark = false)
}

@Preview
@Composable
private fun FilledSecureTextFieldDarkPreview() {
    FilledSecureTextFieldSample(dark = true)
}

/**
 * Filled secure text fields, none of them with the focus: empty with its label at rest in the text's place, holding a
 * password as dots under its label, in error, and disabled.
 */
@Composable
private fun FilledSecureTextFieldSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixFilledSecureTextField(
            state = rememberTextFieldState(),
            modifier = Modifier.fillMaxWidth(),
            label = "Password"
        )
        PantrixFilledSecureTextField(
            state = rememberTextFieldState(PASSWORD),
            modifier = Modifier.fillMaxWidth(),
            label = "Password",
            supportingText = "Drawn as dots, kept as typed"
        )
        PantrixFilledSecureTextField(
            state = rememberTextFieldState("horse"),
            modifier = Modifier.fillMaxWidth(),
            label = "Password",
            supportingText = "Use at least 8 characters",
            error = true
        )
        PantrixFilledSecureTextField(
            state = rememberTextFieldState(PASSWORD),
            modifier = Modifier.fillMaxWidth(),
            enabled = false,
            label = "Disabled"
        )
    }
}

private const val PASSWORD = "correct horse"
