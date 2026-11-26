package com.pantrixui.android.components.container.toolbar

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import com.pantrixui.android.components.elements.button.ButtonVariant

/**
 * One thing a [PantrixToolbar] holds: a button with words, a button with an icon alone, a button that opens a menu, or
 * a line between two groups.
 *
 * Where the bar is too narrow for all of them, the items give way one at a time, the lowest [priority] first and of
 * two alike the later one: a button with words and an icon is drawn as its icon, and where even that has no room it
 * goes into the menu behind the bar's "…" button, before the next item gives up anything. In the menu it is a row with
 * the same words, icon and tag.
 *
 * @property key What names the item in the bar and in the menu: the same in every language, one to a bar.
 * @property priority How long the item stays in the bar as room runs short: the lowest folds first.
 * @property tagKey The item's automation key where it is to be another than [key]: the item is `Action_<tagKey>`, in
 *   the bar and in the menu alike, inside the tag of a bar that has a key, as `Toolbar_document.Action_format`.
 */
@Immutable
public sealed class ToolbarItem {
    public abstract val key: String
    public abstract val priority: Int
    public abstract val tagKey: String?

    /**
     * A button with words, and an [icon] before them where it has one: the icon alone, its words for a tooltip and
     * TalkBack, where the bar has no room for the words.
     *
     * @property label What the button does: its words, and its name for TalkBack.
     * @property onClick Called when the button is pressed, in the bar or in the menu.
     * @property icon What stands before the words, and for the button where they have no room; null for a button that
     *   is only ever written, which goes into the menu where its words have no room.
     * @property variant How the button is drawn in the bar: [ButtonVariant.Text] by default; a
     *   [ButtonVariant.Destructive] one is drawn in the menu's destructive colour there.
     * @property enabled Whether the button can be pressed now.
     * @property contentDescription What TalkBack calls the button, in the bar and as a row of the menu, where its
     *   words alone do not say what it does; null for its [label].
     * @property selected Whether the button is the one in effect among buttons that each show one view, as a tab is:
     *   drawn in [ButtonVariant.Soft]'s pale fill whatever its [variant], told to TalkBack as selected, and checked as
     *   a row of the menu. A button that is not selected is read as any other.
     */
    @Immutable
    @Suppress("LongParameterList") // What a bar's button shows and does, each by its name.
    public class Button(
        override val key: String,
        public val label: String,
        public val onClick: () -> Unit,
        public val icon: ImageVector? = null,
        public val variant: ButtonVariant = ButtonVariant.Text,
        public val enabled: Boolean = true,
        override val priority: Int = 0,
        public val contentDescription: String? = null,
        public val selected: Boolean = false,
        override val tagKey: String? = null
    ) : ToolbarItem()

    /**
     * A button with an icon alone, its [label] for a tooltip and TalkBack, and the row's words in the menu.
     *
     * @property icon What stands for what the button does.
     * @property label What the button does, in a word or two.
     * @property onClick Called when the button is pressed, in the bar or in the menu.
     * @property enabled Whether the button can be pressed now.
     */
    @Immutable
    public class IconButton(
        override val key: String,
        public val icon: ImageVector,
        public val label: String,
        public val onClick: () -> Unit,
        public val enabled: Boolean = true,
        override val priority: Int = 0,
        override val tagKey: String? = null
    ) : ToolbarItem()

    /**
     * A button that opens a menu of [items]: a choice among several, as a document's format, with a chevron after its
     * words. In the bar's menu it is one row, which shows the items in the menu's place, under a row that goes back.
     *
     * @property label What the button says: the choice in effect, or what the menu is for.
     * @property items The rows of its menu, in order.
     * @property icon What stands for the button where its words have no room; null for a button that goes into the
     *   bar's menu then.
     * @property variant How the button is drawn in the bar: [ButtonVariant.Text] by default.
     * @property enabled Whether the button can be pressed now.
     * @property contentDescription What TalkBack calls the button, in the bar and as a row of the menu: the choice in
     *   effect and what pressing changes, `Format: JSON. Change the format`, where its words say the choice alone;
     *   null for its [label].
     */
    @Immutable
    @Suppress("LongParameterList") // What a bar's menu shows and holds, each by its name.
    public class Menu(
        override val key: String,
        public val label: String,
        public val items: List<ToolbarMenuItem>,
        public val icon: ImageVector? = null,
        public val variant: ButtonVariant = ButtonVariant.Text,
        public val enabled: Boolean = true,
        override val priority: Int = 0,
        public val contentDescription: String? = null,
        override val tagKey: String? = null
    ) : ToolbarItem()

    /**
     * A line between two groups of a bar. It is drawn only where something stands on either side of it, and never goes
     * into the menu.
     */
    @Immutable
    public class Divider(override val key: String) : ToolbarItem() {
        override val priority: Int get() = 0
        override val tagKey: String? get() = null
    }
}

/**
 * A row of a menu a [PantrixToolbar] opens: of a [ToolbarItem.Menu], or of the bar's own "…" menu, which holds it
 * whatever the room.
 *
 * @property key What names the row: the same in every language, one to a menu.
 * @property label What the row does, in a word or two.
 * @property onClick Called when the row is chosen, after the menu has been asked to close.
 * @property icon What stands before the words.
 * @property enabled Whether the row can be chosen now.
 * @property selected Whether the row is the choice in effect among rows that each choose one thing: a check stands at
 *   its end, and TalkBack is told it is selected.
 * @property destructive Whether the row deletes or undoes something that cannot be had back: drawn in the menu's
 *   destructive colour.
 * @property tagKey The row's automation key where it is to be another than [key]: the row is `MenuItem_<tagKey>`
 *   inside the menu's tag.
 */
@Immutable
public class ToolbarMenuItem(
    public val key: String,
    public val label: String,
    public val onClick: () -> Unit,
    public val icon: ImageVector? = null,
    public val enabled: Boolean = true,
    public val selected: Boolean = false,
    public val destructive: Boolean = false,
    public val tagKey: String? = null
)
