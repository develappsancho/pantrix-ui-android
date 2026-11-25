package com.pantrixui.android.components.inputs.filledtextarea

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun FilledTextAreaPreview() {
    FilledTextAreaSample(dark = false)
}

@Preview
@Composable
private fun FilledTextAreaDarkPreview() {
    FilledTextAreaSample(dark = true)
}

/**
 * Filled text areas, none of them with the focus: empty with its label at rest in the first line's place, holding a
 * comment under its label with its count, and disabled.
 */
@Composable
private fun FilledTextAreaSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixFilledTextArea(state = rememberTextFieldState(), modifier = Modifier.fillMaxWidth(), label = "Comment")
        PantrixFilledTextArea(
            state = rememberTextFieldState(COMMENT),
            modifier = Modifier.fillMaxWidth(),
            label = "Comment",
            supportingText = "Seen by the whole team",
            maxLength = 500
        )
        PantrixFilledTextArea(
            state = rememberTextFieldState(COMMENT),
            modifier = Modifier.fillMaxWidth(),
            enabled = false,
            label = "Disabled",
            minLines = 2
        )
    }
}

private const val COMMENT = "The new checkout reads well. Could the total stay in view while it scrolls?"
