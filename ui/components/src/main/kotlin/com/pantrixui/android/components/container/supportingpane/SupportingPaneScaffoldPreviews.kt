package com.pantrixui.android.components.container.supportingpane

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PREVIEW_ROOM_HEIGHT
import com.pantrixui.android.components.common.PREVIEW_TWO_PANE_WINDOW
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.components.common.PreviewPane
import com.pantrixui.android.foundation.adaptive.PantrixWindowFrame
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun SupportingPaneScaffoldPreview() {
    SupportingPaneScaffoldSample(dark = false)
}

@Preview
@Composable
private fun SupportingPaneScaffoldDarkPreview() {
    SupportingPaneScaffoldSample(dark = true)
}

/**
 * Main content and its supporting pane: beside each other with the handle between them in a room with space for
 * both, and in a sheet over the main content in a room without.
 */
@Composable
private fun SupportingPaneScaffoldSample(dark: Boolean) {
    PreviewFrame(dark) {
        PantrixWindowFrame(PREVIEW_TWO_PANE_WINDOW, Modifier.fillMaxWidth()) {
            Supporting(remember { SupportingPaneState() }, Modifier.fillMaxWidth().height(PREVIEW_ROOM_HEIGHT))
        }
        Supporting(remember { SupportingPaneState().apply { show() } }, Modifier.fillMaxWidth().height(SHEET_HEIGHT))
    }
}

/** A scaffold in [state], laid out by [modifier], whose panes are outlined surfaces named after what they are. */
@Composable
private fun Supporting(
    state: SupportingPaneState,
    modifier: Modifier
) {
    PantrixSupportingPaneScaffold(
        state = state,
        main = { PreviewPane("Main") },
        supporting = { PreviewPane("Supporting") },
        modifier = modifier,
        supportingTitle = "Comments",
        resizable = true,
        style = SupportingPaneScaffoldStyle(
            supportingWidth = 112.dp,
            minSupportingWidth = 64.dp,
            minMainWidth = 64.dp,
            gap = PantrixTheme.spacing.sm
        )
    )
}

/** How tall the room with the sheet is: the sheet's margin of scrim above it, its header and some of what it holds. */
private val SHEET_HEIGHT = 168.dp
