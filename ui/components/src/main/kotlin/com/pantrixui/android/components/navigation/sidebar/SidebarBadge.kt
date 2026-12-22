package com.pantrixui.android.components.navigation.sidebar

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pantrixui.android.components.elements.badge.PantrixBadge
import com.pantrixui.android.components.navigation.common.NavigationBadge

/** A row's [badge], as a navigation bar draws one: nothing where the row has none. */
@Composable
internal fun SidebarBadge(
    badge: NavigationBadge?,
    modifier: Modifier = Modifier
) {
    if (badge != null) {
        PantrixBadge(
            count = badge.count,
            modifier = modifier,
            maxCount = badge.maxCount,
            tone = badge.tone,
            colors = badge.colors,
            contentDescription = badge.contentDescription,
            compact = badge.compact
        )
    }
}
