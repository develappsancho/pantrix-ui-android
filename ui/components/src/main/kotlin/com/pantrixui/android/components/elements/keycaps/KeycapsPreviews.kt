package com.pantrixui.android.components.elements.keycaps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.components.common.PreviewRow
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.keyboard.PantrixShortcut
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun KeycapsPreview() {
    KeycapsSample(dark = false)
}

@Preview
@Composable
private fun KeycapsDarkPreview() {
    KeycapsSample(dark = true)
}

/** A command's shortcut at the end of its row, a shortcut of four keys, and the small caps in a sentence. */
@Composable
private fun KeycapsSample(dark: Boolean) {
    PreviewFrame(dark) {
        PreviewRow(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PantrixText(text = "Command palette")
            PantrixKeycaps(shortcut = PALETTE)
        }
        PreviewRow(verticalAlignment = Alignment.CenterVertically) {
            PantrixKeycaps(shortcut = FORMAT)
        }
        PreviewRow {
            PantrixText(text = "or press ", modifier = Modifier.alignByBaseline())
            PantrixKeycaps(shortcut = PASTE, modifier = Modifier.alignByBaseline(), size = KeycapsSize.Small)
            PantrixText(text = " anywhere", modifier = Modifier.alignByBaseline())
        }
    }
}

/** Ctrl and K. */
private val PALETTE = PantrixShortcut(Key.K, ctrl = true)

/** Ctrl, Alt, Shift and F. */
private val FORMAT = PantrixShortcut(Key.F, ctrl = true, shift = true, alt = true)

/** Ctrl and V. */
private val PASTE = PantrixShortcut(Key.V, ctrl = true)
