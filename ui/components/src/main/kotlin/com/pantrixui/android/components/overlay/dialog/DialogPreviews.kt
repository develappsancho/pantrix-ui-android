package com.pantrixui.android.components.overlay.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PREVIEW_WIDTH
import com.pantrixui.android.components.common.PreviewBox
import com.pantrixui.android.components.common.PreviewTheme
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun DialogPreview() {
    DialogSample(dark = false)
}

@Preview
@Composable
private fun DialogDarkPreview() {
    DialogSample(dark = true)
}

/**
 * A dialog as it is drawn, without the window it is shown in: the card on the theme's scrim over the page, as a
 * question with a safe and a destructive action. A dialog opens in a window of its own, which a preview does not
 * draw: here its card is drawn in its place.
 */
@Composable
private fun DialogSample(dark: Boolean) {
    PreviewTheme(dark) {
        PreviewBox(
            modifier = Modifier
                .width(PREVIEW_WIDTH)
                .background(PantrixTheme.colors.scrim)
                .padding(PantrixTheme.spacing.lg),
            contentAlignment = Alignment.Center
        ) {
            DialogCard(
                title = "Delete this file?",
                message = "It is removed from every device.",
                icon = null,
                style = PantrixTheme.style(DialogStyle),
                colors = (null as DialogColors?).orTheme(),
                actions = {
                    PantrixButton(text = "Cancel", onClick = {}, variant = ButtonVariant.Text)
                    PantrixButton(text = "Delete", onClick = {}, variant = ButtonVariant.Destructive)
                },
                content = null
            )
        }
    }
}
