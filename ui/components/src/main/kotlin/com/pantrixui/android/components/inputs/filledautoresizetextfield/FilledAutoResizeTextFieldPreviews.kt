package com.pantrixui.android.components.inputs.filledautoresizetextfield

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewPage
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun FilledAutoResizeTextFieldPreview() {
    FilledAutoResizeTextFieldSample(dark = false)
}

@Preview
@Composable
private fun FilledAutoResizeTextFieldDarkPreview() {
    FilledAutoResizeTextFieldSample(dark = true)
}

/**
 * Filled text fields that shrink their text, none of them with the focus: an amount at its size under its label, the
 * same box around an amount too long for it, which is drawn smaller, and an amount in error.
 */
@Composable
private fun FilledAutoResizeTextFieldSample(dark: Boolean) {
    PreviewPage(dark) {
        val large = PantrixTheme.typography.headline
        PantrixFilledAutoResizeTextField(
            state = rememberTextFieldState("1250"),
            modifier = Modifier.fillMaxWidth(),
            label = "Amount",
            trailingIcon = { PantrixText(text = "TL") },
            textStyle = large
        )
        PantrixFilledAutoResizeTextField(
            state = rememberTextFieldState(LONG_AMOUNT),
            modifier = Modifier.fillMaxWidth(),
            label = "Amount",
            supportingText = "The same box, and a text drawn smaller",
            trailingIcon = { PantrixText(text = "TL") },
            textStyle = large
        )
        PantrixFilledAutoResizeTextField(
            state = rememberTextFieldState(LONG_AMOUNT),
            modifier = Modifier.fillMaxWidth(),
            label = "Amount",
            supportingText = "More than the account holds",
            error = true,
            textStyle = large
        )
    }
}

/** An amount too long for a box in the headline style. */
private const val LONG_AMOUNT = "1250000000000000,00"
