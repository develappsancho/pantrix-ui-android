package com.pantrixui.android.components.navigation.navigationbar

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewPage
import com.pantrixui.android.components.navigation.common.PREVIEW_DESTINATIONS

@Preview
@Composable
private fun NavigationBarPreview() {
    NavigationBarSample(dark = false)
}

@Preview
@Composable
private fun NavigationBarDarkPreview() {
    NavigationBarSample(dark = true)
}

/**
 * Three destinations, the first the current one, a count on the second and the last one that cannot be pressed; then
 * the same bar with the inbox current.
 */
@Composable
private fun NavigationBarSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixNavigationBar(items = PREVIEW_DESTINATIONS, selected = "starred", onSelect = {})
        PantrixNavigationBar(items = PREVIEW_DESTINATIONS, selected = "inbox", onSelect = {})
    }
}
