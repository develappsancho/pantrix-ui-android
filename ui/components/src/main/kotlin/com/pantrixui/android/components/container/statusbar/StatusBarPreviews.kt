package com.pantrixui.android.components.container.statusbar

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.components.data.tag.PantrixTag
import com.pantrixui.android.components.data.tag.TagTone

@Preview
@Composable
private fun StatusBarPreview() {
    StatusBarSample(dark = false)
}

@Preview
@Composable
private fun StatusBarDarkPreview() {
    StatusBarSample(dark = true)
}

/** A document's status in a bar wide enough for it all, and in a narrow one, which folds its end into the menu. */
@Composable
private fun StatusBarSample(dark: Boolean) {
    PreviewFrame(dark) {
        DocumentStatus(Modifier.width(520.dp))
        DocumentStatus(Modifier.width(240.dp))
    }
}

@Composable
private fun DocumentStatus(modifier: Modifier) {
    PantrixStatusBar(
        start = {
            item(key = "valid", label = "Valid", priority = 3) { PantrixTag(text = "Valid", tone = TagTone.Success) }
            button(key = "size", text = "742 B", onClick = {}, selected = true, priority = 2)
        },
        end = {
            text(key = "caret", text = "Ln 12, Col 4", priority = 1)
            text(key = "layout", text = "UTF-8 · LF")
        },
        modifier = modifier
    )
}
