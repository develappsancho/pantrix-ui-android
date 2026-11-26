package com.pantrixui.android.components.container.listdetail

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
private fun ListDetailScaffoldPreview() {
    ListDetailScaffoldSample(dark = false)
}

@Preview
@Composable
private fun ListDetailScaffoldDarkPreview() {
    ListDetailScaffoldSample(dark = true)
}

/**
 * A list and its detail: the list alone in a room with space for one pane, and the list beside the detail it opened
 * in a room with space for two.
 */
@Composable
private fun ListDetailScaffoldSample(dark: Boolean) {
    PreviewFrame(dark) {
        ListDetail(remember { ListDetailState() })
        PantrixWindowFrame(PREVIEW_TWO_PANE_WINDOW, Modifier.fillMaxWidth()) {
            ListDetail(remember { ListDetailState(initialSelectedKey = "a") })
        }
    }
}

/** A scaffold in [state] whose panes are outlined surfaces named after what they are. */
@Composable
private fun ListDetail(state: ListDetailState) {
    PantrixListDetailScaffold(
        state = state,
        list = { PreviewPane("List") },
        detail = { key -> PreviewPane("Detail $key") },
        modifier = Modifier.fillMaxWidth().height(PREVIEW_ROOM_HEIGHT),
        emptyDetail = { PreviewPane("Nothing open") },
        style = ListDetailScaffoldStyle(
            listWidth = 112.dp,
            minListWidth = 64.dp,
            minDetailWidth = 64.dp,
            gap = PantrixTheme.spacing.sm
        )
    )
}
