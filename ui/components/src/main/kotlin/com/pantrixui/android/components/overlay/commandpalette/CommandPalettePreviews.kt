package com.pantrixui.android.components.overlay.commandpalette

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PREVIEW_WIDTH
import com.pantrixui.android.components.common.PreviewBox
import com.pantrixui.android.components.common.PreviewTheme
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.keyboard.PantrixShortcut
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun CommandPalettePreview() {
    CommandPaletteSample(dark = false)
}

@Preview
@Composable
private fun CommandPaletteDarkPreview() {
    CommandPaletteSample(dark = true)
}

/**
 * A command palette's panel as it is drawn, without the window it is shown in, on the theme's scrim: two groups under
 * their headings, the first command highlighted, one that cannot be run, and the shortcuts in keycaps. A palette opens
 * in a window of its own, which a preview does not draw: here its panel is drawn in its place.
 */
@Composable
private fun CommandPaletteSample(dark: Boolean) {
    PreviewTheme(dark) {
        PreviewBox(
            modifier = Modifier
                .width(PREVIEW_WIDTH)
                .background(PantrixTheme.colors.scrim)
                .padding(PantrixTheme.spacing.lg),
            contentAlignment = Alignment.Center
        ) {
            CommandPanel(
                commands = COMMANDS,
                words = PaletteWords(placeholder = null, emptyText = null),
                look = PaletteLook(
                    PantrixTheme.style(CommandPaletteStyle),
                    (null as CommandPaletteColors?).orTheme(),
                    tag = null,
                    tagKey = null
                ),
                onRun = { _, _ -> },
                takesFocus = false
            )
        }
    }
}

/** The commands of the palette, in two groups. */
private val COMMANDS = listOf(
    PantrixCommand(
        key = "new",
        label = "New file",
        group = "File",
        icon = PantrixIcons.Plus,
        shortcut = PantrixShortcut(Key.N, ctrl = true)
    ),
    PantrixCommand(key = "delete", label = "Delete", group = "File", enabled = false),
    PantrixCommand(
        key = "zoom",
        label = "Zoom in",
        group = "View",
        icon = PantrixIcons.ZoomIn,
        shortcut = PantrixShortcut(Key.Equals, ctrl = true)
    )
)
