package com.pantrixui.android.components.navigation.sidebar

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import com.pantrixui.android.components.elements.badge.ItemBadge

/**
 * One row of a [PantrixSidebar]: a destination, or a section with the destinations inside it.
 *
 * @property key What the sidebar's `selected` holds and its `onSelect` reports, and what its `expanded` holds for a
 *   section. It is the same in every language, so a translated screen still knows where it is.
 * @property label The visible text, and the row's name for TalkBack.
 * @property icon Drawn before the label, in the label's colour, or null for none. TalkBack passes over it. On the
 *   rail, where the icon is the row, a row without one shows the first letter of its label.
 * @property children The destinations inside this row. A row that has any is a section and no destination itself:
 *   a press opens and closes it. A sidebar is two levels and no more, so a child's own children are not drawn.
 * @property detail A number or a state beside the label, "87 open", "48.2M requests", or null for none. It is drawn
 *   in what a rail's section opens, where there is room for it, and nowhere for a destination that is in no section.
 *   The column is a list of places to go, and a run of figures down its side would read as data.
 * @property enabled Whether the row can be pressed. One that cannot is written in the disabled text's colour. A
 *   section that cannot be pressed stays open or closed as the sidebar's `expanded` has it, and each destination
 *   inside it follows its own.
 * @property badge A count or a dot on the row, "Crashes 87", or null for none: at the row's end in the column, and on
 *   the icon's corner on a rail. It is drawn as a navigation bar's badge is, and a screen reader hears its
 *   `contentDescription` with the row. Unlike [detail] it is a mark to be seen at a glance: what waits for the reader.
 * @property tagKey The row's automation key, the same in every language, where it is to be another than [key]: a
 *   destination is `Item_<tagKey>` and a section `Section_<tagKey>`, inside the tag of a sidebar that has a key, as
 *   `Sidebar_main.Item_crashes`.
 */
@Immutable
public class SidebarItem(
    public val key: String,
    public val label: String,
    public val icon: ImageVector? = null,
    public val children: List<SidebarItem> = emptyList(),
    public val detail: String? = null,
    public val enabled: Boolean = true,
    public val badge: ItemBadge? = null,
    public val tagKey: String? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is SidebarItem &&
            key == other.key && label == other.label && icon == other.icon && children == other.children &&
            detail == other.detail && enabled == other.enabled && badge == other.badge && tagKey == other.tagKey
    }

    override fun hashCode(): Int =
        arrayOf(key, label, icon, children, detail, enabled, badge, tagKey).contentHashCode()

    override fun toString(): String = "SidebarItem(key=$key, label=$label, children=${children.size}, " +
        "detail=$detail, enabled=$enabled, badge=${badge != null}, tagKey=$tagKey)"
}

/**
 * A run of a [PantrixSidebar]'s rows, with a line between it and the next, or its [title] over it.
 *
 * Groups are how a sidebar says which destinations belong together, what the app is above and what it measures
 * below. A group without a title is set apart by a line alone, and a sidebar of one such group draws no line at all.
 * A group with a title opens with it, in small capitals in the quiet colour, as a documentation's "Getting started"
 * and "Guides" do; a rail has no room for words, and draws the line there instead.
 *
 * @property items The group's rows, in order.
 * @property title What the group is called, over its rows in the column, or null for a line alone. It is written in
 *   capitals by the rules of the theme's language, and TalkBack hears it as a heading.
 */
@Immutable
public class SidebarGroup(
    public val items: List<SidebarItem>,
    public val title: String? = null
) {
    /** A group of [items], in the order they are given, without a title. */
    public constructor(vararg items: SidebarItem) : this(items.toList())

    override fun equals(other: Any?): Boolean =
        this === other || (other is SidebarGroup && items == other.items && title == other.title)

    override fun hashCode(): Int = arrayOf(items, title).contentHashCode()

    override fun toString(): String = "SidebarGroup(${items.size} items, title=$title)"
}

/**
 * The key of the section that holds the destination [key], or null where [key] is no destination inside a section:
 * a top-level one, a section itself, null, or not here at all.
 */
internal fun List<SidebarGroup>.sectionOf(key: String?): String? {
    val holds: (SidebarItem) -> Boolean = { item -> item.children.any { it.key == key } }
    return firstNotNullOfOrNull { group -> group.items.firstOrNull(holds) }?.key
}

/** Refuses pinned destinations that are sections: under the rows, a section has nowhere to open what it holds. */
internal fun requireNoSections(pinned: List<SidebarItem>) {
    val sections = pinned.filter { it.children.isNotEmpty() }
    require(sections.isEmpty()) { "A pinned destination is no section and has no children: ${sections.map { it.key }}" }
}
