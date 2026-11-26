package com.pantrixui.android.components.container.topbar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.components.common.PreviewPage
import com.pantrixui.android.components.common.PreviewRow
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun TopBarPreview() {
    TopBarSample(dark = false)
}

@Preview
@Composable
private fun TopBarDarkPreview() {
    TopBarSample(dark = true)
}

@Preview
@Composable
private fun BackButtonPreview() {
    BackButtonSample(dark = false)
}

@Preview
@Composable
private fun BackButtonDarkPreview() {
    BackButtonSample(dark = true)
}

/**
 * Top bars as a screen draws them, from edge to edge: a title alone; a back button, a title and two actions, over the
 * line a bar has while content is scrolled under it; and a button that opens a drawer and a subtitle.
 */
@Composable
private fun TopBarSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixTopBar(title = "Inbox")
        PantrixTopBar(
            title = "Conversation",
            navigationIcon = { PantrixBackButton(onClick = {}) },
            actions = {
                PantrixIconButton(imageVector = PantrixIcons.Search, contentDescription = "Search", onClick = {})
                PantrixIconButton(imageVector = PantrixIcons.MoreHorizontal, contentDescription = "More", onClick = {})
            },
            scrolled = true
        )
        PantrixTopBar(
            title = "Projects",
            subtitle = "12 open",
            navigationIcon = {
                PantrixIconButton(imageVector = PantrixIcons.Menu, contentDescription = "Menu", onClick = {})
            }
        )
    }
}

/** The back button, and the same button turned off. */
@Composable
private fun BackButtonSample(dark: Boolean) {
    PreviewFrame(dark) {
        PreviewRow(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
            PantrixBackButton(onClick = {})
            PantrixBackButton(onClick = {}, enabled = false)
        }
    }
}
