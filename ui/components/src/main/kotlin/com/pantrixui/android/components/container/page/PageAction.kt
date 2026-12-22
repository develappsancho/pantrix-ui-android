package com.pantrixui.android.components.container.page

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Something a page can do, shown at its top: export, filter, a new order.
 *
 * A page lays its actions out by the room it has. In a wide one each is a button with its [label], the [primary] one
 * filled; in a narrow one each is its [icon], with its label as what TalkBack and a tooltip say. What has no room, and
 * in a narrow page what has no icon, is in a menu behind a "…" button, in the order the actions are given: the first
 * one given is the last to fold away.
 *
 * @property key What the page's `onAction` reports when the action is pressed. It is the same in every language, and
 *   the same action has the same key wherever it is shown.
 * @property label What the action is called: the button's text, and its name for TalkBack.
 * @property icon What stands for the action where there is room for its icon alone, and before its label in the
 *   menu; null for an action that is only ever written, and in a narrow page is in the menu.
 * @property primary Whether this is what the page is mostly for: a filled button in a wide page. One action of a page
 *   is primary at most.
 * @property enabled Whether the action can be pressed now. One that cannot is drawn in the disabled text's colour.
 * @property destructive Whether the action deletes or undoes something that cannot be had back: drawn in the danger
 *   colour.
 * @property tagKey The action's automation key, the same in every language, where it is to be another than [key]:
 *   the action is `Action_<tagKey>`, inside the tag of a page that has a key, as `PageScaffold_orders.Action_export`.
 */
@Immutable
public class PageAction(
    public val key: String,
    public val label: String,
    public val icon: ImageVector? = null,
    public val primary: Boolean = false,
    public val enabled: Boolean = true,
    public val destructive: Boolean = false,
    public val tagKey: String? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is PageAction &&
            key == other.key && label == other.label && icon == other.icon && primary == other.primary &&
            enabled == other.enabled && destructive == other.destructive && tagKey == other.tagKey
    }

    override fun hashCode(): Int = arrayOf(key, label, icon, primary, enabled, destructive, tagKey).contentHashCode()

    override fun toString(): String = "PageAction(key=$key, label=$label, primary=$primary, enabled=$enabled, " +
        "destructive=$destructive, tagKey=$tagKey)"
}

/** Where a [PantrixPageScaffold] writes its title, its subtitle and its actions. */
public enum class PageTitlePlacement {
    /** In the page's top bar, whatever its width. */
    Bar,

    /**
     * In the top bar while the page is narrower than Expanded, and from Expanded on as a heading at the top of its
     * content, in a large type, with no bar: the way a page of an app's admin reads on a tablet or a wide window.
     */
    Adaptive,

    /**
     * As a heading at the top of its content at every width, with no bar of the page's own: a page inside a shell that
     * draws its own bar, of the app's name and its documents' tabs, where a second bar would stand under the first.
     */
    Content
}

/** How wide a [PantrixPageScaffold]'s content is. */
public enum class PageWidth {
    /**
     * At most the content width, from the start: the page style's `maxContentWidth`, or else the theme's,
     * `PantrixTheme.layout.maxContentWidth`. A page that is read, since a line that runs across a whole wide window
     * is not.
     */
    Content,

    /** As wide as the page, the default: a page of cards, a table or a dashboard uses all the room there is. */
    Full,

    /**
     * At most the content width, as [Content], but in the middle of the page, its heading with it: a start screen,
     * a form whose column is narrower than the theme's pages, or a page that is read in a wide window, whose one
     * column stands where the eye is. A bar of the page's own stays across the whole page.
     */
    Centered
}

/** What scrolls in a [PantrixPageScaffold]. */
public enum class PageScroll {
    /** The page: its heading, its header and its content scroll together under the bar. */
    Page,

    /**
     * Nothing of the page's own: the content fills the room under the bar and scrolls itself, a table, a map or a list
     * the page does not hold, and is given the room it is to keep with [PageScaffoldScope.contentPadding].
     */
    None
}

/** What a [PantrixPageScaffold]'s content is given: a column to lay itself out in, and the room it is to keep. */
@Stable
public interface PageScaffoldScope : ColumnScope {
    /**
     * The room the content keeps clear itself: zero where the page scrolls, since the page keeps it then. With
     * [PageScroll.None] it is the page's margins at the sides, its room above and below, and the room of a bar along
     * the bottom, which a list scrolls its last rows clear of with its own `contentPadding`.
     */
    public val contentPadding: PaddingValues
}

/**
 * What a [PantrixLazyPageScaffold]'s content is given: the list to add its rows to, and the room the list keeps at its
 * ends.
 */
@Stable
public interface LazyPageScope : LazyListScope {
    /**
     * The room the list keeps at its ends: the page's margins at the sides, its room above and below, and the room of a
     * bar along the bottom, under which the list scrolls. A list brings a row that takes the focus no further than its
     * own edge, which is behind that bar: each row says what the list keeps with `Modifier.scrollPadding`, and is
     * shown above the bar. A row's own scope cannot read this one's (the scopes of a list are a DSL's): it is read
     * before the rows, `val shown = Modifier.scrollPadding(contentPadding)`, and given to each,
     * `items(orders) { OrderRow(it, shown) }`.
     */
    public val contentPadding: PaddingValues
}

/** Refuses actions that share a key: the page could not say which of them was pressed. */
internal fun requireOneKeyEach(actions: List<PageAction>) {
    val twice = actions.groupingBy { it.key }.eachCount().filterValues { it > 1 }.keys
    require(twice.isEmpty()) { "An action's key is its own among a page's actions: $twice" }
}
