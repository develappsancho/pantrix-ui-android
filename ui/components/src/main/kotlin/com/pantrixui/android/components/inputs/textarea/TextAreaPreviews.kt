package com.pantrixui.android.components.inputs.textarea

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun TextAreaPreview() {
    TextAreaSample(dark = false)
}

@Preview
@Composable
private fun TextAreaDarkPreview() {
    TextAreaSample(dark = true)
}

/**
 * Text areas, none of them with the focus: empty under its label at its three least lines, holding a comment with
 * its count, and disabled.
 */
@Composable
private fun TextAreaSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixTextArea(
            state = rememberTextFieldState(),
            modifier = Modifier.fillMaxWidth(),
            label = "Comment",
            placeholder = "What did you think of it?"
        )
        PantrixTextArea(
            state = rememberTextFieldState(COMMENT),
            modifier = Modifier.fillMaxWidth(),
            label = "Comment",
            supportingText = "Seen by the whole team",
            maxLength = 500
        )
        PantrixTextArea(
            state = rememberTextFieldState(COMMENT),
            modifier = Modifier.fillMaxWidth(),
            enabled = false,
            label = "Disabled",
            minLines = 2
        )
    }
}

private const val COMMENT = "The new checkout reads well. Could the total stay in view while it scrolls?"
