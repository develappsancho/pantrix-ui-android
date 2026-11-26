package com.pantrixui.android.components.overlay.modal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PREVIEW_WIDTH
import com.pantrixui.android.components.common.PreviewBox
import com.pantrixui.android.components.common.PreviewTheme
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun ModalPreview() {
    ModalSample(dark = false)
}

@Preview
@Composable
private fun ModalDarkPreview() {
    ModalSample(dark = true)
}

/**
 * The app's own modal as it is drawn, without the window it is shown in: a card of the app's in the middle of the
 * theme's scrim over the page, the margin round it. The modal gives its content no fill: the content draws its own.
 */
@Composable
private fun ModalSample(dark: Boolean) {
    PreviewTheme(dark) {
        PreviewBox(
            modifier = Modifier
                .size(PREVIEW_WIDTH, ROOM_HEIGHT)
                .background(PantrixTheme.colors.scrim)
                .padding(PantrixTheme.spacing.xl),
            contentAlignment = Alignment.Center
        ) {
            PantrixSurface(shape = PantrixTheme.shapes.lg) {
                PantrixText(
                    text = "Accept the terms of use to go on.",
                    modifier = Modifier.padding(PantrixTheme.spacing.lg)
                )
            }
        }
    }
}

/** How tall the window the modal is drawn in is. */
private val ROOM_HEIGHT = 200.dp
