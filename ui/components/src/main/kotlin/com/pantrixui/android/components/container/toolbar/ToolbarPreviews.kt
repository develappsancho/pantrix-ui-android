package com.pantrixui.android.components.container.toolbar

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.foundation.icons.PantrixIcons

@Preview
@Composable
private fun ToolbarPreview() {
    ToolbarSample(dark = false)
}

@Preview
@Composable
private fun ToolbarDarkPreview() {
    ToolbarSample(dark = true)
}

/** A document's actions in a bar wide enough for them all, and the same in a narrow one, which folds most of them. */
@Composable
private fun ToolbarSample(dark: Boolean) {
    PreviewFrame(dark) {
        PantrixToolbar(start = ITEMS, end = END, modifier = Modifier.width(560.dp))
        PantrixToolbar(start = ITEMS, end = END, modifier = Modifier.width(240.dp))
    }
}

private val ITEMS = listOf(
    ToolbarItem.Menu(
        key = "kind",
        label = "JSON",
        items = listOf(
            ToolbarMenuItem(key = "json", label = "JSON", onClick = {}, selected = true),
            ToolbarMenuItem(key = "yaml", label = "YAML", onClick = {})
        ),
        priority = 2
    ),
    ToolbarItem.Divider(key = "kind_line"),
    ToolbarItem.Button(key = "format", label = "Format", onClick = {}, variant = ButtonVariant.Solid, priority = 3),
    ToolbarItem.Button(key = "minify", label = "Minify", onClick = {}, icon = PantrixIcons.Minus),
    ToolbarItem.Divider(key = "made_line"),
    ToolbarItem.Button(key = "convert", label = "Convert", onClick = {}, icon = PantrixIcons.Code, enabled = false)
)

private val END = listOf(
    ToolbarItem.IconButton(key = "copy", icon = PantrixIcons.Copy, label = "Copy", onClick = {}, priority = 5)
)
