package com.pantrixui.android.components.container.statusbar

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.pressReach
import com.pantrixui.android.components.container.common.FoldEntry
import com.pantrixui.android.components.container.common.FoldingRow
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonStyle
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.LabelledButton
import com.pantrixui.android.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.iconbutton.IconOnlyButton
import com.pantrixui.android.components.elements.iconbutton.asIconButtonStyle
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.menu.MenuRow
import com.pantrixui.android.components.overlay.menu.PantrixMenu
import com.pantrixui.android.components.overlay.popover.PopoverAlignment
import com.pantrixui.android.components.overlay.popover.PopoverSide
import com.pantrixui.android.foundation.a11y.checkTouchTarget
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.derivedTagKey
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.pantrixTestTagOf
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.style.toShape

/**
 * What one end of a [PantrixStatusBar] holds, item by item, in the order they are given: words, buttons, and things
 * of the app's own. Each has a key, the same in every language and one to a bar, and a priority: where the bar is too
 * narrow, the lowest goes into the menu behind the bar's "…" button first, and of two alike the later one.
 *
 * An item is `Item_<tagKey>` inside the bar's tag, its [key] where it is given no tag key, in the bar and in the menu
 * alike.
 */
public interface StatusBarScope {
    /**
     * Words that say how something stands: a caret's line and column, a text's encoding. In the menu they are a row
     * that is read and not pressed.
     *
     * @param key what names the item.
     * @param text its words.
     * @param priority how long it stays in the bar as room runs short.
     * @param live whether TalkBack is told the words each time they change: for what the reader waits on, not for a
     *   caret's position, which changes with every key.
     * @param tagKey its automation key, where it is to be another than [key].
     */
    public fun text(
        key: String,
        text: String,
        priority: Int = 0,
        live: Boolean = false,
        tagKey: String? = null
    )

    /**
     * A button with words, and an [icon] before them: a document's size that shows its summary. It keeps the bar's
     * height and is pressed past it, up to Android's touch target.
     *
     * @param key what names the item.
     * @param text its words.
     * @param onClick called when it is pressed, in the bar or in the menu.
     * @param icon what stands before the words.
     * @param selected whether what it shows is shown now: its words are in the selected colour, and TalkBack is told
     *   it is selected.
     * @param enabled whether it can be pressed now.
     * @param contentDescription what TalkBack calls it, where its words alone do not say what it does.
     * @param priority how long it stays in the bar as room runs short.
     * @param tagKey its automation key, where it is to be another than [key].
     */
    @Suppress("LongParameterList") // A status bar's button is a button: its words, its press, its state and its key.
    public fun button(
        key: String,
        text: String,
        onClick: () -> Unit,
        icon: ImageVector? = null,
        selected: Boolean = false,
        enabled: Boolean = true,
        contentDescription: String? = null,
        priority: Int = 0,
        tagKey: String? = null
    )

    /**
     * Something of the app's own, as a tag that says a document is valid. In the menu it is a row with its [label],
     * read and not pressed.
     *
     * @param key what names the item.
     * @param label what it says, in words, where it is folded into the menu.
     * @param priority how long it stays in the bar as room runs short.
     * @param tagKey its automation key, where it is to be another than [key].
     * @param content what the bar draws.
     */
    public fun item(
        key: String,
        label: String,
        priority: Int = 0,
        tagKey: String? = null,
        content: @Composable () -> Unit
    )
}

/**
 * The bar at the bottom of a window or of a pane that says how things stand: a document's validity and size at its
 * start, the caret's line and column and the text's encoding at its end. Its buttons keep its height, short as it is,
 * and are pressed past it.
 *
 * [start] stands at the bar's start and [end] at its end, each written as the items of a [StatusBarScope], in order.
 * Where the bar is too narrow for them all, the lowest priority goes into the menu behind a "…" button at its end
 * first, and of two alike the later one; in the menu each is a row, a button's pressed as in the bar.
 *
 * The bar is 32dp tall, its buttons 24dp. A button narrower or shorter than Android's touch target is pressed past
 * what it draws, up to that target: above and under the bar, and into half of the room on either side of it. Its
 * press therefore reaches a few dp over what stands above the bar, which a press there gives to the button; the
 * diagnostics measure that reach, and report a button whose neighbours leave it less than the target
 * ([PantrixCheck.SmallTouchTarget][com.pantrixui.android.foundation.diagnostics.PantrixCheck]). The "…" button, an
 * icon alone, is drawn wide enough that half of the room on either side of it makes up the target: 32dp.
 *
 * TalkBack hears the bar as one group, named [contentDescription] or the theme's words for a status bar, and its
 * items one by one; words given `live` are said again each time they change.
 *
 * ```
 * PantrixStatusBar(
 *     start = {
 *         item(key = "valid", label = "Valid") { PantrixTag(text = "Valid", tone = TagTone.Success) }
 *         button(key = "size", text = "742 B", onClick = { showSummary() })
 *     },
 *     end = {
 *         text(key = "caret", text = "Ln 12, Col 4", priority = 2)
 *         text(key = "layout", text = "UTF-8 · LF")
 *     },
 *     tagKey = "document"
 * )
 * ```
 *
 * @param start the items at the bar's start.
 * @param modifier the bar's modifier. The bar is as wide as it may be.
 * @param end the items at the bar's end, before the "…" button.
 * @param contentDescription what TalkBack calls the bar, or null for the theme's words for a status bar.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this call's own colours, where they are not the theme's.
 * @param tagKey the bar's automation key: it is `StatusBar_<tagKey>`, its items `Item_<key>` inside it and its "…"
 *   button `More_items`.
 */
@PantrixComponent(
    name = "StatusBar",
    category = "container",
    description = "A short bar at the bottom of a window or a pane that says how things stand, in words, buttons " +
        "and things of the app's own, whose buttons are pressed past it and whose items fold into a menu.",
    keywords = ["status bar", "footer bar", "editor status", "caret position", "dense bar", "bottom bar"]
)
@PantrixExample(
    title = "A document's status: its validity, its size and the caret",
    code = """
PantrixStatusBar(
    start = {
        item(key = "valid", label = stringResource(R.string.valid)) {
            PantrixTag(text = stringResource(R.string.valid), tone = TagTone.Success, tagKey = "valid")
        }
        button(
            key = "size",
            text = stringResource(R.string.size, size),
            onClick = onSummary,
            selected = summaryShown,
            priority = 1
        )
    },
    end = {
        text(key = "caret", text = stringResource(R.string.line_column, line, column), priority = 2)
        text(key = "layout", text = "UTF-8 · LF")
    },
    tagKey = "document"
)
"""
)
@PantrixExample(
    title = "What a reader waits on, said when it changes",
    code = """
PantrixStatusBar(
    start = {
        text(key = "saved", text = stringResource(if (saved) R.string.saved else R.string.saving), live = true)
    },
    contentDescription = stringResource(R.string.editor_status),
    tagKey = "editor"
)
"""
)
@Composable
public fun PantrixStatusBar(
    start: StatusBarScope.() -> Unit,
    modifier: Modifier = Modifier,
    end: StatusBarScope.() -> Unit = {},
    contentDescription: String? = null,
    style: StatusBarStyle? = null,
    colors: StatusBarColors? = null,
    tagKey: String? = null
) {
    val head = StatusItems().apply(start).items
    val tail = StatusItems().apply(end).items
    val keys = (head + tail).map { it.key }
    require(keys.toSet().size == keys.size) {
        "No two items of a status bar have one key: ${keys.groupBy { it }.filterValues { it.size > 1 }.keys}"
    }
    val resolved = PantrixTheme.style(StatusBarStyle, style)
    val paint = colors.orTheme()
    val tag = rememberPantrixTestTag("StatusBar", tagKey = tagKey)
    val look = StatusLook(
        style = resolved,
        colors = paint,
        tagKey = tagKey,
        // The items are tagged inside the bar where it has a key, and where it has none inside what it stands in.
        scope = if (tagKey != null) tag else LocalTestScope.current
    )
    val name = contentDescription ?: PantrixTheme.strings.statusBar
    Column(
        modifier = modifier
            .fillMaxWidth()
            .pantrixTestTag(tag)
            .semantics {
                isTraversalGroup = true
                this.contentDescription = name
            }
            .background(paint.container)
    ) {
        PantrixHorizontalDivider(color = paint.line)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(resolved.height)
                .padding(horizontal = resolved.horizontalPadding),
            contentAlignment = Alignment.CenterStart
        ) {
            FoldingRow(
                start = head.map { entryOf(it, look) },
                end = tail.map { entryOf(it, look) },
                gap = resolved.gap,
                more = { folded, probe ->
                    if (probe) {
                        MoreButton(look, onClick = {}, tag = null, probe = true)
                    } else {
                        StatusMore((head + tail).filter { it.key in folded }, look)
                    }
                }
            )
        }
    }
}

/** An item of a status bar, as its scope was given it. */
private sealed class StatusItem {
    abstract val key: String
    abstract val priority: Int
    abstract val tagKey: String?

    class Words(
        override val key: String,
        val text: String,
        override val priority: Int,
        val live: Boolean,
        override val tagKey: String?
    ) : StatusItem()

    @Suppress("LongParameterList") // What the scope's button was given, kept as it was given.
    class Press(
        override val key: String,
        val text: String,
        val onClick: () -> Unit,
        val icon: ImageVector?,
        val selected: Boolean,
        val enabled: Boolean,
        val contentDescription: String?,
        override val priority: Int,
        override val tagKey: String?
    ) : StatusItem()

    class Own(
        override val key: String,
        val label: String,
        override val priority: Int,
        override val tagKey: String?,
        val content: @Composable () -> Unit
    ) : StatusItem()
}

/** The items one end of a bar was given, in order. */
private class StatusItems : StatusBarScope {
    val items = mutableListOf<StatusItem>()

    override fun text(
        key: String,
        text: String,
        priority: Int,
        live: Boolean,
        tagKey: String?
    ) {
        items += StatusItem.Words(key, text, priority, live, tagKey)
    }

    override fun button(
        key: String,
        text: String,
        onClick: () -> Unit,
        icon: ImageVector?,
        selected: Boolean,
        enabled: Boolean,
        contentDescription: String?,
        priority: Int,
        tagKey: String?
    ) {
        items += StatusItem.Press(key, text, onClick, icon, selected, enabled, contentDescription, priority, tagKey)
    }

    override fun item(
        key: String,
        label: String,
        priority: Int,
        tagKey: String?,
        content: @Composable () -> Unit
    ) {
        items += StatusItem.Own(key, label, priority, tagKey, content)
    }
}

/** What a status bar's items are drawn with: its style, its colours, and its tag and its items'. */
private class StatusLook(
    val style: StatusBarStyle,
    val colors: StatusBarColors,
    val tagKey: String?,
    val scope: String?
) {
    /** The tag of an item, in the bar and in the menu alike. */
    fun tagOf(item: StatusItem): String = pantrixTestTagOf("Item", item.tagKey ?: item.key, scope)

    /** How far a button is pressed past it on either side: half the room between two items, and up and down freely. */
    val beyond: DpSize get() = DpSize(style.gap / 2, style.height)
}

/** [item] as a row that folds holds it. */
private fun entryOf(
    item: StatusItem,
    look: StatusLook
): FoldEntry = FoldEntry(key = item.key, priority = item.priority) { _, probe ->
    val tag = if (probe) null else look.tagOf(item)
    when (item) {
        is StatusItem.Words -> PantrixText(
            text = item.text,
            modifier = Modifier
                .pantrixTestTag(tag)
                .then(if (item.live && !probe) Modifier.semantics { liveRegion = LiveRegionMode.Polite } else Modifier),
            style = PantrixTheme.typography.footnote.copy(fontWeight = FontWeight.Medium),
            color = look.colors.content,
            maxLines = 1
        )

        is StatusItem.Press -> StatusButton(item, look, tag, probe)

        is StatusItem.Own -> Box(Modifier.pantrixTestTag(tag)) { item.content() }
    }
}

/** A button of the bar: of the bar's height, its words in the bar's colour, and pressed past it. */
@Composable
private fun StatusButton(
    item: StatusItem.Press,
    look: StatusLook,
    tag: String?,
    probe: Boolean
) {
    val source = remember { MutableInteractionSource() }
    val click = rememberReachedClick(item.onClick, tag)
    val min = PantrixTheme.platform.minTouchTarget
    val style = PantrixTheme.style(ButtonStyle)
    LabelledButton(
        text = item.text,
        onClick = item.onClick,
        modifier = if (probe) {
            Modifier
        } else {
            Modifier
                .pressReach(min, look.beyond, item.enabled, source, click)
                .then(if (item.selected) Modifier.semantics { selected = true } else Modifier)
        },
        variant = ButtonVariant.Text,
        size = ButtonSize.ExtraSmall,
        enabled = item.enabled,
        loading = false,
        fullWidth = false,
        leadingIcon = item.icon?.let { { PantrixIcon(imageVector = it, contentDescription = null) } },
        trailingIcon = null,
        style = style,
        shape = style.shape.toShape(),
        colors = ButtonColors(
            container = Color.Transparent,
            content = if (item.selected) look.colors.selected else look.colors.content,
            border = Color.Transparent
        ),
        contentDescription = item.contentDescription,
        form = null,
        tag = tag,
        // The bar keeps its height: the target is reached past the button, not reserved around it.
        touchTarget = 0.dp,
        interactionSource = source,
        // Inside the button's tag, so that a finding is named after the button.
        inner = if (probe) Modifier else Modifier.checkTouchTarget(min, look.beyond)
    )
}

/**
 * What a press past a button runs: it is told to the analytics as the button's own click is, and then runs
 * [onClick].
 */
@Composable
private fun rememberReachedClick(
    onClick: () -> Unit,
    tag: String?
): () -> Unit {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    val current by rememberUpdatedState(onClick)
    return remember(analytics, screen, tag) {
        {
            analytics.track(
                PantrixUiEvent(
                    component = "Button",
                    action = "click",
                    testTag = tag,
                    screen = screen,
                    props = mapOf("variant" to ButtonVariant.Text.name)
                )
            )
            current()
        }
    }
}

/** The "…" button and the menu of what had no room, opened over the bar. */
@Composable
private fun StatusMore(
    folded: List<StatusItem>,
    look: StatusLook
) {
    var open by remember { mutableStateOf(false) }
    PantrixMenu(
        visible = open,
        onDismissRequest = { open = false },
        anchor = {
            MoreButton(look, onClick = { open = true }, tag = pantrixTestTagOf("More", MORE_KEY, look.scope))
        },
        side = PopoverSide.Top,
        alignment = PopoverAlignment.End,
        tagKey = look.tagKey?.let { derivedTagKey(it, MORE_KEY) }
    ) {
        folded.forEach { item ->
            val tag = look.tagOf(item)
            when (item) {
                is StatusItem.Words -> MenuRow(text = item.text, onClick = null, ownTag = tag)

                is StatusItem.Press -> MenuRow(
                    text = item.text,
                    onClick = item.onClick,
                    icon = item.icon,
                    enabled = item.enabled,
                    selected = item.selected,
                    ownTag = tag
                )

                is StatusItem.Own -> MenuRow(text = item.label, onClick = null, ownTag = tag)
            }
        }
    }
}

/**
 * The "…" button: of the bar's height, and pressed past it. It stands at the bar's end, with an item at one side
 * whose own press reaches into the room between them, and it is drawn as wide as reaches the touch target with half
 * that room on either side: a button of an icon alone is narrower than a finger.
 */
@Composable
private fun MoreButton(
    look: StatusLook,
    onClick: () -> Unit,
    tag: String?,
    probe: Boolean = false
) {
    val source = remember { MutableInteractionSource() }
    val min = PantrixTheme.platform.minTouchTarget
    IconOnlyButton(
        imageVector = PantrixIcons.MoreHorizontal,
        contentDescription = PantrixTheme.strings.moreActions,
        onClick = onClick,
        modifier = Modifier
            .widthIn(min = (min - look.beyond.width * 2).coerceAtLeast(0.dp))
            .thenIf(!probe) {
                pressReach(min, look.beyond, enabled = true, interactionSource = source, onClick = onClick)
            },
        variant = ButtonVariant.Text,
        size = ButtonSize.ExtraSmall,
        enabled = true,
        shape = PantrixTheme.shapes.full,
        colors = ButtonColors(container = Color.Transparent, content = look.colors.content, border = Color.Transparent),
        tag = tag,
        touchTarget = 0.dp,
        interactionSource = source,
        insetRing = false,
        style = PantrixTheme.style(ButtonStyle).asIconButtonStyle(),
        inner = if (probe) Modifier else Modifier.checkTouchTarget(min, look.beyond)
    )
}

/** The key the "…" button is known by in its tag. */
private const val MORE_KEY = "items"
