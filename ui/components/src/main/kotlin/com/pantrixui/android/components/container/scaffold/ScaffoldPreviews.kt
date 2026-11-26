package com.pantrixui.android.components.container.scaffold

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PREVIEW_WIDTH
import com.pantrixui.android.components.common.PreviewColumn
import com.pantrixui.android.components.common.PreviewTheme
import com.pantrixui.android.components.container.topbar.PantrixTopBar
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.navigation.common.PREVIEW_DESTINATIONS
import com.pantrixui.android.components.navigation.navigationbar.PantrixNavigationBar
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun ScaffoldPreview() {
    ScaffoldSample(dark = false)
}

@Preview
@Composable
private fun ScaffoldDarkPreview() {
    ScaffoldSample(dark = true)
}

/**
 * A phone's screen: a top bar, a list, and the destinations along the bottom, the bars' surfaces reaching behind a
 * status bar and a system navigation bar that are drawn in as insets.
 */
@Composable
private fun ScaffoldSample(dark: Boolean) {
    PreviewTheme(dark) {
        PantrixScaffold(
            modifier = Modifier.size(PREVIEW_WIDTH, PHONE_HEIGHT),
            topBar = { insets -> PantrixTopBar(title = "Inbox", insets = insets) },
            bottomBar = { insets ->
                PantrixNavigationBar(items = PREVIEW_DESTINATIONS, selected = "inbox", onSelect = {}, insets = insets)
            },
            windowInsets = PHONE_SYSTEM_BARS
        ) { padding ->
            PreviewColumn(
                modifier = Modifier.padding(padding).padding(PantrixTheme.spacing.lg),
                verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
            ) {
                repeat(CONVERSATIONS) { index -> PantrixText(text = "Conversation ${index + 1}") }
            }
        }
    }
}

/** A phone's window, and the status bar and the system navigation bar drawn into it. */
private val PHONE_HEIGHT = 480.dp

private val PHONE_SYSTEM_BARS = WindowInsets(top = 24.dp, bottom = 16.dp)

private const val CONVERSATIONS = 6
