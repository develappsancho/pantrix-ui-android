package com.pantrixui.android.components.inputs.textfield

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewPage
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.toDp

@Preview
@Composable
private fun TextFieldPreview() {
    TextFieldSample(dark = false)
}

@Preview
@Composable
private fun TextFieldDarkPreview() {
    TextFieldSample(dark = true)
}

/**
 * Text fields: empty under its label with a placeholder, filled with an icon and a clear button, in error, and
 * disabled.
 */
@Composable
private fun TextFieldSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixTextField(
            state = rememberTextFieldState(),
            modifier = Modifier.fillMaxWidth(),
            label = "Email",
            placeholder = "name@example.com"
        )
        PantrixTextField(
            state = rememberTextFieldState("Ada Lovelace"),
            modifier = Modifier.fillMaxWidth(),
            label = "Name",
            supportingText = "As it is on your card",
            leadingIcon = {
                PantrixIcon(
                    imageVector = PantrixIcons.Person,
                    contentDescription = null,
                    size = PantrixTheme.style(TextFieldStyle).iconSize.toDp()
                )
            },
            showClearButton = true
        )
        PantrixTextField(
            state = rememberTextFieldState("ada@"),
            modifier = Modifier.fillMaxWidth(),
            label = "Email",
            supportingText = "Enter a valid email",
            error = true
        )
        PantrixTextField(
            state = rememberTextFieldState("Pantrix Ltd"),
            modifier = Modifier.fillMaxWidth(),
            enabled = false,
            label = "Disabled"
        )
    }
}
