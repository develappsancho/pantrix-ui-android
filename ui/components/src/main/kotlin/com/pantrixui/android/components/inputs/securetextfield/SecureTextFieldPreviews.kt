package com.pantrixui.android.components.inputs.securetextfield

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun SecureTextFieldPreview() {
    SecureTextFieldSample(dark = false)
}

@Preview
@Composable
private fun SecureTextFieldDarkPreview() {
    SecureTextFieldSample(dark = true)
}

/**
 * Secure text fields, each with the button that shows its text: empty under its label with a placeholder, holding a
 * password as dots, in error, and disabled, which has no button.
 */
@Composable
private fun SecureTextFieldSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixSecureTextField(
            state = rememberTextFieldState(),
            modifier = Modifier.fillMaxWidth(),
            label = "Password",
            placeholder = "At least 8 characters"
        )
        PantrixSecureTextField(
            state = rememberTextFieldState(PASSWORD),
            modifier = Modifier.fillMaxWidth(),
            label = "Password",
            supportingText = "Drawn as dots, kept as typed"
        )
        PantrixSecureTextField(
            state = rememberTextFieldState("horse"),
            modifier = Modifier.fillMaxWidth(),
            label = "Password",
            supportingText = "Use at least 8 characters",
            error = true
        )
        PantrixSecureTextField(
            state = rememberTextFieldState(PASSWORD),
            modifier = Modifier.fillMaxWidth(),
            enabled = false,
            label = "Disabled"
        )
    }
}

private const val PASSWORD = "correct horse"
