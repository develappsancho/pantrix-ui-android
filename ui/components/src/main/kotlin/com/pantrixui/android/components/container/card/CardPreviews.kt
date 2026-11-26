package com.pantrixui.android.components.container.card

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewPage
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun CardPreview() {
    CardSample(dark = false)
}

@Preview
@Composable
private fun CardDarkPreview() {
    CardSample(dark = true)
}

/** An elevated card with a header and two actions, a filled card, and an outlined card that is a button. */
@Composable
private fun CardSample(dark: Boolean) {
    PreviewPage(dark) {
        val typography = PantrixTheme.typography
        PantrixCard(
            modifier = Modifier.fillMaxWidth(),
            header = {
                PantrixText(text = "Order #1042", style = typography.title, role = TextRole.Heading(level = 3))
            },
            footer = {
                PantrixButton(text = "Details", onClick = {}, variant = ButtonVariant.Text)
                PantrixButton(text = "Track", onClick = {})
            }
        ) { PantrixText(text = "Two items, arriving on Thursday") }
        PantrixCard(modifier = Modifier.fillMaxWidth(), variant = CardVariant.Filled) {
            PantrixText(text = "Filled", style = typography.title)
            PantrixText(text = "Tinted rather than lifted")
        }
        PantrixCard(modifier = Modifier.fillMaxWidth(), variant = CardVariant.Outlined, onClick = {}) {
            PantrixText(text = "Outlined", style = typography.title)
            PantrixText(text = "The whole card is one button", color = PantrixTheme.colors.textSecondary)
        }
    }
}
