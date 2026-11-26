package com.pantrixui.android.components.overlay.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewColumn
import com.pantrixui.android.components.common.PreviewPage
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.divider.PantrixDivider
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun MenuPreview() {
    MenuSample(dark = false)
}

@Preview
@Composable
private fun MenuDarkPreview() {
    MenuSample(dark = true)
}

/**
 * A menu's panel as it is drawn under the control that opens it, the style's gap from it: rows with an icon and a
 * shortcut, one that cannot be chosen and, under a divider, one that deletes. A menu opens in a layer of its own,
 * which a preview does not draw: here its panel is drawn in its place.
 */
@Composable
private fun MenuSample(dark: Boolean) {
    PreviewPage(dark) {
        PreviewColumn(verticalArrangement = Arrangement.spacedBy(PantrixTheme.style(MenuStyle).gap)) {
            PantrixButton(text = "File", onClick = {}, variant = ButtonVariant.Outline)
            MenuPanel(style = PantrixTheme.style(MenuStyle), paint = (null as MenuColors?).orTheme()) {
                PantrixMenuItem(text = "Search", onClick = {}, icon = PantrixIcons.Search, shortcut = "Ctrl+F")
                PantrixMenuItem(text = "Refresh", onClick = {}, icon = PantrixIcons.Refresh, shortcut = "F5")
                PantrixMenuItem(text = "Move to a folder", onClick = {}, icon = PantrixIcons.Folder, enabled = false)
                PantrixDivider()
                PantrixMenuItem(text = "Delete", onClick = {}, icon = PantrixIcons.Close, destructive = true)
            }
        }
    }
}
