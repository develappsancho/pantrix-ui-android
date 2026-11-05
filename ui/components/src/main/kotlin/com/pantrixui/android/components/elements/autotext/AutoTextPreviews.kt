package com.pantrixui.android.components.elements.autotext

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun AutoTextPreview() {
    AutoTextSample(dark = false)
}

@Preview
@Composable
private fun AutoTextDarkPreview() {
    AutoTextSample(dark = true)
}

/**
 * Texts that shrink to fit, each as wide as the frame: an amount at its size, the same style around an amount too
 * long for a line, which is set smaller, and under it the text that does not shrink and is cut.
 */
@Composable
private fun AutoTextSample(dark: Boolean) {
    PreviewFrame(dark) {
        val display = PantrixTheme.typography.display
        PantrixAutoText(text = "1.250,00 TL", modifier = Modifier.fillMaxWidth(), style = display)
        PantrixAutoText(text = LONG_AMOUNT, modifier = Modifier.fillMaxWidth(), style = display)
        PantrixText(text = LONG_AMOUNT, style = display, maxLines = 1)
    }
}

/** An amount too long for a line in the display style. */
private const val LONG_AMOUNT = "1.250.000.000.000,00 TL"
