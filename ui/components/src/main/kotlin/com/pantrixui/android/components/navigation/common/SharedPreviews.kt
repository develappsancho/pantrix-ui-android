package com.pantrixui.android.components.navigation.common

import com.pantrixui.android.components.elements.badge.ItemBadge
import com.pantrixui.android.foundation.icons.PantrixIcons

/**
 * Three destinations, which the previews of the navigation bar, the rail and the scaffold go between: the second with a
 * count, and the last one that cannot be pressed.
 */
internal val PREVIEW_DESTINATIONS = listOf(
    NavigationItem(key = "starred", label = "Starred", icon = PantrixIcons.Star),
    NavigationItem(
        key = "inbox",
        label = "Inbox",
        icon = PantrixIcons.Inbox,
        badge = ItemBadge(contentDescription = "3 unread", count = 3)
    ),
    NavigationItem(key = "profile", label = "Profile", icon = PantrixIcons.Person, enabled = false)
)
