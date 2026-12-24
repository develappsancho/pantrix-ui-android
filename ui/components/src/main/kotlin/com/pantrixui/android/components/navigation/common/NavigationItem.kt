package com.pantrixui.android.components.navigation.common

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import com.pantrixui.android.components.elements.badge.ItemBadge

/**
 * One of the app's top-level destinations: an icon with its label under it. A navigation bar and a navigation rail
 * take the same destinations, so a screen can show one list of them along the bottom of a narrow window and down the
 * side of a wide one.
 *
 * @property key What the bar's or the rail's `selected` holds and its `onSelect` reports. It is the same in every
 *   language, so a translated screen still knows where it is, and the same destination has the same key wherever it
 *   is shown.
 * @property label The visible text under the icon, and the destination's name for TalkBack.
 * @property icon Drawn over the label, in the colour of what the destination is. TalkBack passes over it.
 * @property selectedIcon Drawn in place of [icon] while the app is at this destination, a filled form of it, or null
 *   for the same icon.
 * @property badge A count or a dot on the icon, or null for none.
 * @property enabled Whether the destination can be pressed. One that cannot is drawn in the disabled text's colour.
 * @property tagKey The destination's automation key, the same in every language, where it is to be another than
 *   [key]: the destination is `Item_<tagKey>`, inside the tag of a bar or a rail that has a key, as
 *   `NavigationBar_main.Item_inbox`.
 */
@Immutable
public class NavigationItem(
    public val key: String,
    public val label: String,
    public val icon: ImageVector,
    public val selectedIcon: ImageVector? = null,
    public val badge: ItemBadge? = null,
    public val enabled: Boolean = true,
    public val tagKey: String? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is NavigationItem &&
            key == other.key && label == other.label && icon == other.icon && selectedIcon == other.selectedIcon &&
            badge == other.badge && enabled == other.enabled && tagKey == other.tagKey
    }

    override fun hashCode(): Int = arrayOf(key, label, icon, selectedIcon, badge, enabled, tagKey).contentHashCode()

    override fun toString(): String =
        "NavigationItem(key=$key, label=$label, badge=$badge, enabled=$enabled, tagKey=$tagKey)"
}

/** Refuses destinations that share a key: a bar or a rail could not say which of them the app is at. */
internal fun requireOneKeyEach(items: List<NavigationItem>) {
    val twice = items.groupingBy { it.key }.eachCount().filterValues { it > 1 }.keys
    require(twice.isEmpty()) { "A destination's key is its own among the destinations: $twice" }
}
