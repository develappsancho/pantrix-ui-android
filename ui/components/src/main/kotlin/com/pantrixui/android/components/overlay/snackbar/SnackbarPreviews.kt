package com.pantrixui.android.components.overlay.snackbar

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PreviewBox
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun SnackbarHostPreview() {
    SnackbarHostSample(dark = false)
}

@Preview
@Composable
private fun SnackbarHostDarkPreview() {
    SnackbarHostSample(dark = true)
}

/** A snackbar with its action, and one in the danger tone, each in its host, at the middle of its bottom edge. */
@Composable
private fun SnackbarHostSample(dark: Boolean) {
    PreviewPage(dark) {
        TONES.forEach { (tone, message, action) ->
            val state = rememberPantrixSnackbarState()
            LaunchedEffect(state) { state.show(message = message, actionLabel = action, tone = tone) }
            PreviewBox(Modifier.fillMaxWidth().height(SLOT)) { PantrixSnackbarHost(state) }
        }
    }
}

/** Room for a snackbar whose message takes two lines, and its margin above and below. */
private val SLOT = 104.dp

/** A tone, a message it fits and an action. */
private val TONES = listOf(
    Triple(SnackbarTone.Neutral, "Conversation archived", "Undo"),
    Triple(SnackbarTone.Danger, "The upload failed", "Retry")
)
