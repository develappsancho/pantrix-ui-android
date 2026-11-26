package com.pantrixui.android.components.navigation.navigationrail

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PreviewBox
import com.pantrixui.android.components.common.PreviewTheme
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.navigation.common.PREVIEW_DESTINATIONS
import com.pantrixui.android.foundation.icons.PantrixIcons

@Preview
@Composable
private fun NavigationRailPreview() {
    NavigationRailSample(dark = false)
}

@Preview
@Composable
private fun NavigationRailDarkPreview() {
    NavigationRailSample(dark = true)
}

/** Three destinations under a menu icon, the first the current one, a count on the second and the last disabled. */
@Composable
private fun NavigationRailSample(dark: Boolean) {
    PreviewTheme(dark) {
        PreviewBox(Modifier.height(RAIL_HEIGHT)) {
            PantrixNavigationRail(
                items = PREVIEW_DESTINATIONS,
                selected = "starred",
                onSelect = {},
                header = { PantrixIcon(imageVector = PantrixIcons.Menu, contentDescription = null) }
            )
        }
    }
}

/** Tall enough for a rail of three destinations under its header. */
private val RAIL_HEIGHT = 300.dp
