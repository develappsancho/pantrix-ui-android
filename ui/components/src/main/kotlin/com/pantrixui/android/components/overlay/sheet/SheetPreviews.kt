package com.pantrixui.android.components.overlay.sheet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PREVIEW_WIDTH
import com.pantrixui.android.components.common.PreviewBox
import com.pantrixui.android.components.common.PreviewTheme
import com.pantrixui.android.components.elements.radiobutton.PantrixRadioGroup
import com.pantrixui.android.components.elements.radiobutton.RadioOption
import com.pantrixui.android.components.overlay.modal.ModalPointer
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun SheetPreview() {
    SheetSample(dark = false)
}

@Preview
@Composable
private fun SheetDarkPreview() {
    SheetSample(dark = true)
}

/**
 * A sheet along the bottom edge, with its handle over its title, on the theme's scrim where it lies in a window. A
 * sheet opens in a window of its own, which a preview does not draw: here its surface is drawn in its place.
 */
@Composable
private fun SheetSample(dark: Boolean) {
    PreviewTheme(dark) {
        PreviewBox(
            modifier = Modifier
                .width(PREVIEW_WIDTH)
                .background(PantrixTheme.colors.scrim)
                .padding(top = PantrixTheme.spacing.xl),
            contentAlignment = Alignment.BottomCenter
        ) {
            SheetSurface(
                title = "Sort by",
                style = PantrixTheme.style(SheetStyle),
                colors = (null as SheetColors?).orTheme(),
                traits = sheetTraits(edge = SheetEdge.Bottom, dismissible = true),
                drag = rememberSheetDragState(
                    visible = true,
                    edge = SheetEdge.Bottom,
                    pointer = remember { ModalPointer() },
                    halfOpen = false,
                    dismissible = true,
                    overscrollMovesSheet = true,
                    onDismiss = {}
                ),
                onClose = null,
                onScreenReaderDismiss = null,
                closeTag = null
            ) {
                PantrixRadioGroup(
                    options = OPTIONS,
                    selected = "name",
                    onSelect = {},
                    modifier = Modifier.padding(horizontal = PantrixTheme.spacing.lg)
                )
            }
        }
    }
}

/** What the sheet lets its reader sort by. */
private val OPTIONS = listOf(
    RadioOption(value = "name", label = "Name"),
    RadioOption(value = "date", label = "Date modified"),
    RadioOption(value = "size", label = "Size")
)
