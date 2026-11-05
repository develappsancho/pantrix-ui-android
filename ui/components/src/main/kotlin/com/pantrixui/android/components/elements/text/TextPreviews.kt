package com.pantrixui.android.components.elements.text

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun TextPreview() {
    TextSample(dark = false)
}

@Preview
@Composable
private fun TextDarkPreview() {
    TextSample(dark = true)
}

/** Each type role by name, then the secondary colour, a line cut short, and a heading. */
@Composable
private fun TextSample(dark: Boolean) {
    PreviewFrame(dark) {
        val typography = PantrixTheme.typography
        listOf(
            "Display" to typography.display,
            "Headline" to typography.headline,
            "Title" to typography.title,
            "Callout" to typography.callout,
            "Body" to typography.body,
            "Label" to typography.label,
            "Footnote" to typography.footnote,
            "Caption" to typography.caption,
            "Code" to typography.code
        ).forEach { (name, style) -> PantrixText(text = name, style = style) }
        PantrixText(text = "Supporting text in the secondary colour", color = PantrixTheme.colors.textSecondary)
        PantrixText(text = "A line too long for its width ends in an ellipsis instead of wrapping", maxLines = 1)
        PantrixText(text = "A section heading", style = typography.title, role = TextRole.Heading(level = 2))
    }
}
