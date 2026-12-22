package com.pantrixui.android.components.navigation.common

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import com.pantrixui.android.components.elements.badge.BadgeColors
import com.pantrixui.android.components.elements.badge.BadgeTone
import com.pantrixui.android.components.elements.badge.DEFAULT_MAX_COUNT

/**
 * A badge on a destination of a navigation bar or a navigation rail: a count, or a dot where there is nothing to
 * count.
 *
 * The badge is on the destination's icon, at the corner where lines end, with its top level with the icon's: it stays
 * inside a bar. It is a `PantrixBadge`, as large as that is and in its colours, on a destination of any state.
 *
 * TalkBack hears [contentDescription] after the destination's label, as a part of the destination: "Inbox, 3 unread".
 * The badge is over the label, and the destination says the two itself so that the name comes first. A number alone
 * would say nothing of what it counts, so the badge is silent without a description, which is right only where the
 * label says it already. It has no default for that reason: null is a decision.
 *
 * @property contentDescription What TalkBack says of the badge, after the destination's label, or null to say
 *   nothing.
 * @property count The number to show, or null for a dot. Above [maxCount] it reads that number and a plus, as a
 *   badge's does: `99+` unless told. A Long, as a queue's jobs can pass what an Int holds; the constructor that takes
 *   an Int makes the same badge. A count below zero is drawn as `0`.
 * @property tone The colour role the badge is filled from.
 * @property colors The badge's own colours, in place of its tone's: the ones it sets, with the tone's for the rest.
 * @property maxCount The largest number that is written out, as a `PantrixBadge`'s: a destination whose count runs
 *   into the hundreds, as a queue's jobs, raises it to `999` and reads `186` where `99+` would hide how many. It has to
 *   be positive, and a [compact] badge has none. A bar's destination is narrow: a count of three digits is as wide as
 *   its icon.
 * @property compact Whether the count is written short, by the thousand, as a card writes its figure: `884.4K` and
 *   `1.2M`, in the theme's language as `PantrixStrings.compact` writes it, `884,4 B` in Turkish. Below a thousand it
 *   is written whole, and [maxCount] does not cut it. TalkBack still hears [contentDescription].
 */
@Immutable
public class NavigationBadge(
    public val contentDescription: String?,
    public val count: Long? = null,
    public val tone: BadgeTone = BadgeTone.Danger,
    public val colors: BadgeColors? = null,
    public val maxCount: Int = DEFAULT_MAX_COUNT,
    public val compact: Boolean = false
) {
    init {
        require(maxCount > 0) { "maxCount must be positive, was $maxCount" }
    }

    /**
     * The badge of a count that is an Int, as most are: the same badge as the one of that count as a Long.
     *
     * @param contentDescription what a screen reader says of the badge, as [NavigationBadge.contentDescription].
     * @param count the number to show, or null for a dot, as [NavigationBadge.count].
     * @param tone the colour role the badge is filled from.
     * @param colors the badge's own colours, in place of its tone's.
     * @param maxCount the largest number that is written out, as [NavigationBadge.maxCount].
     * @param compact whether the count is written short, by the thousand, as [NavigationBadge.compact].
     */
    public constructor(
        contentDescription: String?,
        count: Int?,
        tone: BadgeTone = BadgeTone.Danger,
        colors: BadgeColors? = null,
        maxCount: Int = DEFAULT_MAX_COUNT,
        compact: Boolean = false
    ) : this(contentDescription, count?.toLong(), tone, colors, maxCount, compact)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is NavigationBadge &&
            contentDescription == other.contentDescription && count == other.count && tone == other.tone &&
            colors == other.colors && maxCount == other.maxCount && compact == other.compact
    }

    override fun hashCode(): Int =
        arrayOf(contentDescription, count, tone, colors, maxCount, compact).contentHashCode()

    override fun toString(): String = "NavigationBadge(contentDescription=$contentDescription, count=$count, " +
        "tone=$tone, colors=$colors, maxCount=$maxCount, compact=$compact)"
}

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
    public val badge: NavigationBadge? = null,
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
