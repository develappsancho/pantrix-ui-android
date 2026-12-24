package com.pantrixui.android.components.container.toolbar

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.container.common.FoldEntry
import com.pantrixui.android.components.container.common.FoldPlan
import com.pantrixui.android.components.container.common.FoldingRow
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonStyle
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.LabelledButton
import com.pantrixui.android.components.elements.button.colors
import com.pantrixui.android.components.elements.divider.PantrixDivider
import com.pantrixui.android.components.elements.divider.PantrixVerticalDivider
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.iconbutton.IconOnlyButton
import com.pantrixui.android.components.elements.iconbutton.asIconButtonStyle
import com.pantrixui.android.components.elements.selection.walkingShowsTheFocus
import com.pantrixui.android.components.overlay.menu.MenuRow
import com.pantrixui.android.components.overlay.menu.PantrixMenu
import com.pantrixui.android.components.overlay.popover.PopoverAlignment
import com.pantrixui.android.components.overlay.tooltip.PantrixTooltip
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.derivedTagKey
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.pantrixTestTagOf
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.style.toShape

/**
 * A row of what a screen or a part of it can do, as a document's: buttons with words, buttons with an icon, buttons
 * that open a menu, and lines between their groups, which keeps what has no room in a menu behind a "…" button at its
 * end.
 *
 * [start] stands at the bar's start and [end] at its end, the "…" button after it. Where the bar is too narrow for all
 * of them, the items give way one at a time, the lowest [ToolbarItem.priority] first and of two alike the later one: a
 * button with words and an icon is drawn as its icon, a tooltip and TalkBack saying its words, and where even that has
 * no room it goes into the menu, before the next item gives up anything. An item of a higher priority so keeps its
 * words while one of a lower priority has room to give. In the menu each is a row with its words and icon, in the
 * order the items are given, over [menuItems], the rows the menu holds whatever the room; a [ToolbarItem.Menu] is one
 * row there, which shows its own rows in the menu's place. Where nothing has folded and the menu has no rows of its
 * own, there is no "…" button. A line between two groups is drawn only where something stands on either side of it.
 *
 * The bar is one stop of Tab: the arrows move between its buttons, the "…" one with them, and Home and End go to the
 * first and the last; Tab comes back to the one last left. TalkBack hears it as one group, named by
 * [contentDescription].
 *
 * The bar has no fill of its own, and is as tall as its buttons: it stands in a bar or over a pane, which gives it its
 * height and its fill. Where [end] has items it is as wide as it may be; where not, as wide as what it shows.
 *
 * ```
 * PantrixToolbar(
 *     start = listOf(
 *         ToolbarItem.Button(key = "format", label = "Format", onClick = onFormat, variant = ButtonVariant.Solid,
 *             priority = 3),
 *         ToolbarItem.Button(key = "minify", label = "Minify", onClick = onMinify, icon = PantrixIcons.Minus),
 *         ToolbarItem.Divider(key = "made"),
 *         ToolbarItem.Button(key = "convert", label = "Convert", onClick = onConvert, icon = PantrixIcons.Code)
 *     ),
 *     end = listOf(
 *         ToolbarItem.IconButton(key = "copy", icon = PantrixIcons.Copy, label = "Copy", onClick = onCopy,
 *             priority = 5)
 *     ),
 *     menuItems = listOf(ToolbarMenuItem(key = "close", label = "Close the document", onClick = onClose)),
 *     contentDescription = "Document",
 *     tagKey = "document"
 * )
 * ```
 *
 * @param start the items at the bar's start, in order.
 * @param modifier the bar's modifier.
 * @param end the items at the bar's end, before the "…" button, in order.
 * @param menuItems the rows the "…" menu holds whatever the room, under the items that had none.
 * @param buttonSize how large the bar's buttons are: [ButtonSize.Medium] by default.
 * @param contentDescription what TalkBack calls the bar, or null for a bar it hears only the buttons of.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this call's own colours, where they are not the theme's.
 * @param tagKey the bar's automation key: it is `Toolbar_<tagKey>`, and its items, in the bar and in the menu alike,
 *   are `Action_<key>` inside it; its "…" button is `More_actions`.
 */
@PantrixComponent(
    name = "Toolbar",
    category = "container",
    description = "A row of buttons with words, icons, menus and lines between groups that turns its buttons into " +
        "their icons and folds them into a \"…\" menu, one at a time by their priority, where it has no room.",
    keywords = ["toolbar", "action bar", "overflow menu", "more actions", "command bar", "button row"]
)
@PantrixExample(
    title = "A document's actions, folding into the menu",
    code = """
PantrixToolbar(
    start = listOf(
        ToolbarItem.Button(
            key = "format",
            label = stringResource(R.string.format),
            onClick = onFormat,
            variant = ButtonVariant.Solid,
            priority = 3
        ),
        ToolbarItem.Button(key = "minify", label = stringResource(R.string.minify), onClick = onMinify),
        ToolbarItem.Divider(key = "made"),
        ToolbarItem.Button(
            key = "convert",
            label = stringResource(R.string.convert),
            onClick = onConvert,
            icon = PantrixIcons.Code
        )
    ),
    end = listOf(
        ToolbarItem.IconButton(
            key = "copy",
            icon = PantrixIcons.Copy,
            label = stringResource(R.string.copy),
            onClick = onCopy,
            priority = 5
        )
    ),
    contentDescription = stringResource(R.string.document),
    tagKey = "document"
)
"""
)
@PantrixExample(
    title = "A choice that opens a menu, and rows the menu always has",
    code = """
PantrixToolbar(
    start = listOf(
        ToolbarItem.Menu(
            key = "format",
            label = format.name,
            items = Format.entries.map { each ->
                ToolbarMenuItem(
                    key = each.key,
                    label = each.name,
                    onClick = { format = each },
                    selected = each == format
                )
            },
            priority = 2
        )
    ),
    menuItems = listOf(
        ToolbarMenuItem(
            key = "close",
            label = stringResource(R.string.close_document),
            onClick = onClose,
            destructive = true
        )
    ),
    tagKey = "editor"
)
"""
)
@Composable
public fun PantrixToolbar(
    start: List<ToolbarItem>,
    modifier: Modifier = Modifier,
    end: List<ToolbarItem> = emptyList(),
    menuItems: List<ToolbarMenuItem> = emptyList(),
    buttonSize: ButtonSize = ButtonSize.Medium,
    contentDescription: String? = null,
    style: ToolbarStyle? = null,
    colors: ToolbarColors? = null,
    tagKey: String? = null
) {
    val items = start + end
    val keys = items.map { it.key }
    require(keys.toSet().size == keys.size) {
        "No two items of a toolbar have one key: ${keys.groupBy { it }.filterValues { it.size > 1 }.keys}"
    }
    val tag = rememberPantrixTestTag("Toolbar", tagKey = tagKey)
    val look = ToolbarLook(
        style = PantrixTheme.style(ToolbarStyle, style),
        colors = colors.orTheme(),
        size = buttonSize,
        tag = tag,
        tagKey = tagKey,
        // The items are tagged inside the bar where it has a key, and where it has none inside what it stands in.
        scope = if (tagKey != null) tag else LocalTestScope.current
    )
    val walk = remember { ToolbarWalk() }
    walk.items = items
    val ltr = LocalLayoutDirection.current == LayoutDirection.Ltr
    FoldingRow(
        start = start.map { entryOf(it, look, walk) },
        end = end.map { entryOf(it, look, walk) },
        gap = look.style.gap,
        more = { folded, probe ->
            if (probe) {
                MoreButton(look, onClick = {}, tag = null, modifier = Modifier)
            } else {
                ToolbarMore(items.filter { it.key in folded }, menuItems, look, walk)
            }
        },
        modifier = modifier
            .pantrixTestTag(tag)
            .semantics {
                isTraversalGroup = true
                if (contentDescription != null) this.contentDescription = contentDescription
            }
            .walkingShowsTheFocus()
            .onPreviewKeyEvent { event -> event.type == KeyEventType.KeyDown && walk.keyed(event.key, ltr) },
        ownMenu = menuItems.isNotEmpty(),
        onPlan = { walk.plan = it }
    )
}

/** What a toolbar's items are drawn with: its style, its colours, its buttons' size, and its tag and its items'. */
private class ToolbarLook(
    val style: ToolbarStyle,
    val colors: ToolbarColors,
    val size: ButtonSize,
    val tag: String?,
    val tagKey: String?,
    val scope: String?
) {
    /** The tag of an item, in the bar and in the menu alike. */
    fun tagOf(item: ToolbarItem): String = pantrixTestTagOf("Action", item.tagKey ?: item.key, scope)
}

/** [item] as a row that folds holds it: its priority, and the forms it can be drawn in. */
private fun entryOf(
    item: ToolbarItem,
    look: ToolbarLook,
    walk: ToolbarWalk
): FoldEntry {
    val narrows = when (item) {
        is ToolbarItem.Button -> item.icon != null
        is ToolbarItem.Menu -> item.icon != null
        else -> false
    }
    return FoldEntry(
        key = item.key,
        priority = item.priority,
        forms = if (narrows) 2 else 1,
        divider = item is ToolbarItem.Divider
    ) { form, probe -> ToolbarEntry(item, form, probe, look, walk) }
}

/**
 * One item in the bar, in its [form]: `0` with its words, `1` its icon alone. A [probe] is a copy only measured: it
 * has no tag and takes no focus.
 */
@Composable
private fun ToolbarEntry(
    item: ToolbarItem,
    form: Int,
    probe: Boolean,
    look: ToolbarLook,
    walk: ToolbarWalk
) {
    val tag = if (probe) null else look.tagOf(item)
    val stop = if (probe) Modifier else walk.stopModifier(item.key)
    when (item) {
        is ToolbarItem.Divider -> PantrixVerticalDivider(
            modifier = Modifier.height(look.style.dividerHeight),
            color = look.colors.divider
        )

        is ToolbarItem.Button -> if (form == 0 || item.icon == null) {
            WordedButton(
                item.label,
                item.icon,
                item.drawnAs(),
                item.enabled,
                item.onClick,
                look,
                tag,
                stop.chosenIf(item.selected),
                described = item.contentDescription
            )
        } else {
            IconFormButton(
                item.icon,
                item.label,
                item.drawnAs(),
                item.enabled,
                item.onClick,
                look,
                tag,
                stop.chosenIf(item.selected),
                described = item.contentDescription
            )
        }

        is ToolbarItem.IconButton -> IconFormButton(
            item.icon,
            item.label,
            ButtonVariant.Text,
            item.enabled,
            item.onClick,
            look,
            tag,
            stop
        )

        is ToolbarItem.Menu -> MenuButton(item, form, probe, look, tag, stop)
    }
}

/**
 * A button with its words, and its icon before them where it has one; [described] is what TalkBack calls it where its
 * words alone do not say, and null for its words.
 */
@Composable
private fun WordedButton(
    label: String,
    icon: ImageVector?,
    variant: ButtonVariant,
    enabled: Boolean,
    onClick: () -> Unit,
    look: ToolbarLook,
    tag: String?,
    modifier: Modifier,
    trailingIcon: ImageVector? = null,
    described: String? = null
) {
    val style = PantrixTheme.style(ButtonStyle)
    LabelledButton(
        text = label,
        onClick = onClick,
        modifier = modifier,
        variant = variant,
        size = look.size,
        enabled = enabled,
        loading = false,
        fullWidth = false,
        leadingIcon = icon?.let { { PantrixIcon(imageVector = it, contentDescription = null) } },
        trailingIcon = trailingIcon?.let { { PantrixIcon(imageVector = it, contentDescription = null) } },
        style = style,
        shape = style.shape.toShape(),
        colors = variant.colors(),
        contentDescription = described,
        form = null,
        tag = tag,
        touchTarget = PantrixTheme.platform.minTouchTarget,
        interactionSource = null
    )
}

/** A button with its icon alone: its words for a tooltip, and for TalkBack where it is not told [described]. */
@Composable
private fun IconFormButton(
    icon: ImageVector,
    label: String,
    variant: ButtonVariant,
    enabled: Boolean,
    onClick: () -> Unit,
    look: ToolbarLook,
    tag: String?,
    modifier: Modifier,
    described: String? = null
) {
    PantrixTooltip(text = label) {
        IconOnlyButton(
            imageVector = icon,
            contentDescription = described ?: label,
            onClick = onClick,
            modifier = modifier,
            variant = variant,
            size = look.size,
            enabled = enabled,
            shape = PantrixTheme.shapes.full,
            colors = variant.colors(),
            tag = tag,
            touchTarget = PantrixTheme.platform.minTouchTarget,
            interactionSource = null,
            insetRing = false,
            style = PantrixTheme.style(ButtonStyle).asIconButtonStyle()
        )
    }
}

/** How a button is drawn in the bar: in [ButtonVariant.Soft]'s pale fill while it is selected, in its own otherwise. */
private fun ToolbarItem.Button.drawnAs(): ButtonVariant = if (selected) ButtonVariant.Soft else variant

/** Tells TalkBack that a bar's button is the one in effect, where [selected]; adds nothing where it is not. */
private fun Modifier.chosenIf(selected: Boolean): Modifier = if (selected) semantics { this.selected = true } else this

/** A [ToolbarItem.Menu] in the bar: its button, with a chevron after its words, and the menu it opens. */
@Composable
private fun MenuButton(
    item: ToolbarItem.Menu,
    form: Int,
    probe: Boolean,
    look: ToolbarLook,
    tag: String?,
    modifier: Modifier
) {
    var open by remember { mutableStateOf(false) }
    val anchor: @Composable () -> Unit = {
        if (form == 0 || item.icon == null) {
            WordedButton(
                item.label,
                item.icon,
                item.variant,
                item.enabled,
                { open = true },
                look,
                tag,
                modifier,
                trailingIcon = PantrixIcons.ChevronDown,
                described = item.contentDescription
            )
        } else {
            IconFormButton(
                item.icon,
                item.label,
                item.variant,
                item.enabled,
                { open = true },
                look,
                tag,
                modifier,
                described = item.contentDescription
            )
        }
    }
    if (probe) {
        anchor()
        return
    }
    PantrixMenu(
        visible = open,
        onDismissRequest = { open = false },
        anchor = anchor,
        tagKey = look.tagKey?.let { derivedTagKey(it, item.tagKey ?: item.key) }
    ) {
        item.items.forEach { MenuItemRow(it) }
    }
}

/** A row of a toolbar's menu. */
@Composable
private fun MenuItemRow(row: ToolbarMenuItem) {
    MenuRow(
        text = row.label,
        onClick = row.onClick,
        icon = row.icon,
        enabled = row.enabled,
        destructive = row.destructive,
        selected = row.selected,
        tagKey = row.tagKey ?: row.key
    )
}

/**
 * The "…" button and its menu: the items that had no room, in the order they are given, each with its tag in the bar,
 * and [own], the rows the menu holds whatever the room, under a line. A [ToolbarItem.Menu] is a row there that shows
 * its own rows in the menu's place, under a row that goes back.
 */
@Composable
private fun ToolbarMore(
    folded: List<ToolbarItem>,
    own: List<ToolbarMenuItem>,
    look: ToolbarLook,
    walk: ToolbarWalk
) {
    var open by remember { mutableStateOf(false) }
    var opened by remember { mutableStateOf<String?>(null) }
    val close = {
        open = false
        opened = null
    }
    PantrixMenu(
        visible = open,
        onDismissRequest = close,
        anchor = {
            MoreButton(
                look = look,
                onClick = { open = true },
                tag = pantrixTestTagOf("More", MORE_KEY, look.scope),
                modifier = walk.stopModifier(MORE_KEY)
            )
        },
        alignment = PopoverAlignment.End,
        tagKey = look.tagKey?.let { derivedTagKey(it, MORE_KEY) }
    ) {
        val sub = folded.firstOrNull { it.key == opened } as? ToolbarItem.Menu
        if (sub == null) {
            folded.filter { it !is ToolbarItem.Divider }.forEach { item -> FoldedRow(item, look) { opened = it } }
            if (folded.any { it !is ToolbarItem.Divider } && own.isNotEmpty()) PantrixDivider()
            own.forEach { MenuItemRow(it) }
        } else {
            val back = remember { FocusRequester() }
            MenuRow(
                text = sub.label,
                onClick = { opened = null },
                modifier = Modifier.focusRequester(back),
                icon = PantrixIcons.ChevronBack,
                closes = false,
                tagKey = BACK_KEY
            )
            PantrixDivider()
            sub.items.forEach { MenuItemRow(it) }
            // The rows the menu showed are gone: the focus goes to the row that brings them back.
            LaunchedEffect(sub.key) { runCatching { back.requestFocus() } }
        }
    }
}

/** An item that had no room in the bar, as a row of its menu, by the tag it has in the bar. */
@Composable
private fun FoldedRow(
    item: ToolbarItem,
    look: ToolbarLook,
    onOpen: (String) -> Unit
) {
    val tag = look.tagOf(item)
    when (item) {
        is ToolbarItem.Button -> MenuRow(
            text = item.label,
            onClick = item.onClick,
            icon = item.icon,
            enabled = item.enabled,
            destructive = item.variant == ButtonVariant.Destructive,
            selected = item.selected,
            ownTag = tag,
            contentDescription = item.contentDescription
        )

        is ToolbarItem.IconButton -> MenuRow(
            text = item.label,
            onClick = item.onClick,
            icon = item.icon,
            enabled = item.enabled,
            ownTag = tag
        )

        is ToolbarItem.Menu -> MenuRow(
            text = item.label,
            onClick = { onOpen(item.key) },
            icon = item.icon,
            enabled = item.enabled,
            closes = false,
            trailingIcon = PantrixIcons.ChevronForward,
            ownTag = tag,
            contentDescription = item.contentDescription
        )

        is ToolbarItem.Divider -> Unit
    }
}

/** The "…" button that opens what had no room, and the menu's own rows. */
@Composable
private fun MoreButton(
    look: ToolbarLook,
    onClick: () -> Unit,
    tag: String?,
    modifier: Modifier
) {
    val name = PantrixTheme.strings.moreActions
    PantrixTooltip(text = name) {
        IconOnlyButton(
            imageVector = PantrixIcons.MoreHorizontal,
            contentDescription = name,
            onClick = onClick,
            modifier = modifier,
            variant = ButtonVariant.Text,
            size = look.size,
            enabled = true,
            shape = PantrixTheme.shapes.full,
            colors = ButtonVariant.Text.colors(),
            tag = tag,
            touchTarget = PantrixTheme.platform.minTouchTarget,
            interactionSource = null,
            insetRing = false,
            style = PantrixTheme.style(ButtonStyle).asIconButtonStyle()
        )
    }
}

/**
 * Where the keyboard stands in a toolbar: the one button of it that Tab stops at, the last one the focus was on, and
 * the arrows and Home and End that move it among the buttons shown, the "…" one last.
 */
private class ToolbarWalk {
    /** The bar's items, as they were last given. */
    var items: List<ToolbarItem> = emptyList()

    /** What the bar showed when it was last laid out. */
    var plan: FoldPlan? = null

    /** The key of the button Tab stops at, or null for the first that can take the focus. */
    var stop: String? = null

    private val requesters = mutableMapOf<String, FocusRequester>()

    /** The keys of the buttons shown that can take the focus, in the order they stand, the "…" button last. */
    private fun order(): List<String> {
        val shown = plan ?: return emptyList()
        val buttons = items.filter { item -> item.key in shown.forms && item.pressable }
        return buttons.map { it.key } + listOfNotNull(MORE_KEY.takeIf { shown.menu })
    }

    private fun currentStop(): String? = order().let { keys -> stop?.takeIf { it in keys } ?: keys.firstOrNull() }

    /** What makes the button of [key] one the walk moves the focus to, and Tab stops at only while it is the stop. */
    @SuppressLint("ModifierFactoryExtensionFunction") // Made of the walk's own requesters and stop.
    fun stopModifier(key: String): Modifier = Modifier
        .focusRequester(requesters.getOrPut(key) { FocusRequester() })
        .focusProperties { canFocus = currentStop() == key }
        .onFocusChanged { if (it.isFocused) stop = key }

    /** Moves the focus by [key], an arrow, Home or End, where it is one; true where it was. */
    fun keyed(key: Key, ltr: Boolean): Boolean {
        val keys = order()
        val at = keys.indexOf(currentStop()).coerceAtLeast(0)
        val next = when (key) {
            Key.DirectionRight -> at + if (ltr) 1 else -1
            Key.DirectionLeft -> at + if (ltr) -1 else 1
            Key.MoveHome -> 0
            Key.MoveEnd -> keys.lastIndex
            else -> null
        }?.takeIf { keys.isNotEmpty() }?.coerceIn(0, keys.lastIndex)
        if (next != null) {
            stop = keys[next]
            runCatching { requesters[keys[next]]?.requestFocus() }
        }
        return next != null
    }
}

/** Whether an item can be pressed now. A line between groups cannot. */
private val ToolbarItem.pressable: Boolean
    get() = when (this) {
        is ToolbarItem.Button -> enabled
        is ToolbarItem.IconButton -> enabled
        is ToolbarItem.Menu -> enabled
        is ToolbarItem.Divider -> false
    }

/** The key the "…" button is known by, among the items' keys and in its tag. */
private const val MORE_KEY = "actions"

/** The key of the row that goes back from a menu's rows to the bar's. */
private const val BACK_KEY = "back"
