package com.pantrixui.android.components.container.emptystate

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewPage
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.foundation.icons.PantrixIcons

@Preview
@Composable
private fun EmptyStatePreview() {
    EmptyStateSample(dark = false)
}

@Preview
@Composable
private fun EmptyStateDarkPreview() {
    EmptyStateSample(dark = true)
}

/** An empty list with its icon and its description, a search that found nothing with an action, and a title alone. */
@Composable
private fun EmptyStateSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixEmptyState(
            title = "Nothing opened yet",
            description = "Paste a document, or open a file, and it is kept here.",
            icon = PantrixIcons.Folder
        )
        PantrixEmptyState(
            title = "No orders match",
            description = "Try another word, or clear the filter.",
            icon = PantrixIcons.Search,
            action = { PantrixButton(text = "Clear the filter", onClick = {}, variant = ButtonVariant.Outline) }
        )
        PantrixEmptyState(title = "No messages")
    }
}
