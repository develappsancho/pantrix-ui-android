package com.pantrixui.android.components.elements.badge

import androidx.compose.runtime.Immutable

/**
 * A badge on an item of a component that draws its items itself: a tab, a destination of a navigation bar, a rail or a
 * sidebar. It is a count, or a dot where there is nothing to count.
 *
 * Where it stands is the component's: after a tab's label, taking its room from the label where the tab is narrow, or
 * on a destination's icon, at the corner where lines end. It is a [PantrixBadge] in every one of them, as large as that
 * is and in its colours, on an item of any state.
 *
 * A screen reader hears [contentDescription] after the item's label, as a part of the item: "Inbox, 3 unread". A number
 * alone would say nothing of what it counts, so the badge is silent without a description, which is right only where
 * the label says it already. It has no default for that reason: null is a decision.
 *
 * ```
 * TabItem(label = "Inbox", badge = ItemBadge(contentDescription = "3 unread", count = 3))
 * ```
 *
 * @property contentDescription What a screen reader says of the badge, after the item's label, or null to say nothing.
 * @property count The number to show, or null for a dot. Above [maxCount] it reads that number and a plus, as a
 *   badge's does: `99+` unless told. A Long, as a log's entries can pass what an Int holds; the constructor that takes
 *   an Int makes the same badge. A count below zero is drawn as `0`.
 * @property tone The colour role the badge is filled from.
 * @property colors The badge's own colours, in place of its tone's: the ones it sets, with the tone's for the rest.
 * @property maxCount The largest number that is written out, as a [PantrixBadge]'s: an item whose count runs into the
 *   hundreds, as a queue's jobs, raises it to `999` and reads `186` where `99+` would hide how many. It has to be
 *   positive, and a [compact] badge has none. A bar's destination is narrow: a count of three digits is as wide as its
 *   icon.
 * @property compact Whether the count is written short, by the thousand, as a card writes its figure: `884.4K` and
 *   `1.2M`, in the theme's language as `PantrixStrings.compact` writes it, `884,4 B` in Turkish. Below a thousand it
 *   is written whole, and [maxCount] does not cut it. A screen reader still hears [contentDescription].
 */
@Immutable
public class ItemBadge(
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
     * @param contentDescription what a screen reader says of the badge, as [ItemBadge.contentDescription].
     * @param count the number to show, or null for a dot, as [ItemBadge.count].
     * @param tone the colour role the badge is filled from.
     * @param colors the badge's own colours, in place of its tone's.
     * @param maxCount the largest number that is written out, as [ItemBadge.maxCount].
     * @param compact whether the count is written short, by the thousand, as [ItemBadge.compact].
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
        return other is ItemBadge &&
            contentDescription == other.contentDescription && count == other.count && tone == other.tone &&
            colors == other.colors && maxCount == other.maxCount && compact == other.compact
    }

    override fun hashCode(): Int =
        arrayOf(contentDescription, count, tone, colors, maxCount, compact).contentHashCode()

    override fun toString(): String = "ItemBadge(contentDescription=$contentDescription, count=$count, " +
        "tone=$tone, colors=$colors, maxCount=$maxCount, compact=$compact)"
}
