package com.pantrixui.android.components.container.page

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PREVIEW_WIDTH
import com.pantrixui.android.components.common.PreviewTheme
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun PageScaffoldPreview() {
    PageScaffoldSample(dark = false)
}

@Preview
@Composable
private fun PageScaffoldDarkPreview() {
    PageScaffoldSample(dark = true)
}

/**
 * A page of an app's admin on a phone: its bar with a back button, its title, its subtitle, an action as an icon and
 * another in the "…" menu, then a line of what the page is for and a few orders under it.
 */
@Composable
private fun PageScaffoldSample(dark: Boolean) {
    PreviewTheme(dark) {
        PantrixSurface(modifier = Modifier.size(PREVIEW_WIDTH, PAGE_HEIGHT), shape = RectangleShape) {
            PantrixPageScaffold(
                title = "Orders",
                subtitle = "12 open",
                onBack = {},
                actions = listOf(
                    PageAction(key = "new", label = "New order", icon = PantrixIcons.Plus, primary = true),
                    PageAction(key = "archive", label = "Archive")
                ),
                header = { PantrixText("Orders of the last 30 days", color = PantrixTheme.colors.textSecondary) }
            ) {
                repeat(ORDERS) { index -> PantrixText(text = "Order #${FIRST_ORDER + index}") }
            }
        }
    }
}

/** How tall the page is, how many orders it lists, and the number of the first. */
private val PAGE_HEIGHT = 360.dp

private const val ORDERS = 4

private const val FIRST_ORDER = 1040
