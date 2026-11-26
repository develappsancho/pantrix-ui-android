package com.pantrixui.android.components.container.twopane

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PREVIEW_ROOM_HEIGHT
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.components.common.PreviewPane
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun TwoPanePreview() {
    TwoPaneSample(dark = false)
}

@Preview
@Composable
private fun TwoPaneDarkPreview() {
    TwoPaneSample(dark = true)
}

/**
 * Two panes sharing the room half and half, then one above the other, the first a third of the room, with the handle
 * that makes it taller and shorter between them.
 */
@Composable
private fun TwoPaneSample(dark: Boolean) {
    PreviewFrame(dark) {
        PantrixTwoPane(
            first = { PreviewPane("Half") },
            second = { PreviewPane("Half") },
            modifier = Modifier.fillMaxWidth().height(PREVIEW_ROOM_HEIGHT),
            gap = PantrixTheme.spacing.sm
        )
        PantrixTwoPane(
            first = { PreviewPane("Above") },
            second = { PreviewPane("Below") },
            modifier = Modifier.fillMaxWidth().height(PREVIEW_ROOM_HEIGHT * 2),
            orientation = TwoPaneOrientation.Stacked,
            firstSize = PaneSize.Fraction(1f / 3),
            gap = PantrixTheme.spacing.sm,
            onFirstSizeChange = {}
        )
    }
}
