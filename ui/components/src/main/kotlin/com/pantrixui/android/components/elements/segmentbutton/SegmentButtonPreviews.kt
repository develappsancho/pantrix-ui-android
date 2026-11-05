package com.pantrixui.android.components.elements.segmentbutton

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.foundation.icons.PantrixIcons

@Preview
@Composable
private fun SegmentButtonPreview() {
    SegmentButtonSample(dark = false)
}

@Preview
@Composable
private fun SegmentButtonDarkPreview() {
    SegmentButtonSample(dark = true)
}

/** Three segments sharing the frame's width with the middle one chosen; segments with icons; and a disabled control. */
@Composable
private fun SegmentButtonSample(dark: Boolean) {
    PreviewFrame(dark) {
        PantrixSegmentButton(options = SORTS, selected = "cheapest", onSelect = {})
        PantrixSegmentButton(
            options = listOf(
                SegmentOption("list", "List", icon = PantrixIcons.Menu),
                SegmentOption("search", "Search", icon = PantrixIcons.Search)
            ),
            selected = "list",
            onSelect = {}
        )
        PantrixSegmentButton(options = SORTS, selected = "nearest", onSelect = {}, enabled = false)
    }
}

private val SORTS = listOf(
    SegmentOption("newest", "Newest"),
    SegmentOption("cheapest", "Cheapest"),
    SegmentOption("nearest", "Nearest")
)
