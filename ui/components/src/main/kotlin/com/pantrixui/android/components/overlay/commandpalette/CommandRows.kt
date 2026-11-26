package com.pantrixui.android.components.overlay.commandpalette

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import com.pantrixui.android.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.android.components.elements.divider.asLineOnAFill
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.keycaps.KeycapRow
import com.pantrixui.android.components.elements.keycaps.KeycapsColors
import com.pantrixui.android.components.elements.keycaps.KeycapsSize
import com.pantrixui.android.components.elements.keycaps.orTheme
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/** One line of a palette's list: a group's heading, or a command's row. */
@Immutable
private sealed class PaletteItem {
    abstract val key: String

    /** The heading of [group]. */
    class Heading(val group: String) : PaletteItem() {
        override val key: String = "heading:$group"
    }

    /** The row of [listed]'s command. */
    class Row(val listed: ListedCommand) : PaletteItem() {
        override val key: String = "command:${listed.command.key}"
    }

    /** A line that parts the commands of no group from the group before them, which have no heading to do it. */
    class Parting(index: Int) : PaletteItem() {
        override val key: String = "parting:$index"
    }
}

/**
 * The list of [list], one line to a heading or a command, the [highlighted] command filled.
 *
 * The highlight a key moves is brought into view, with its group's heading where it is the group's first command. A
 * mouse that moves over a row that can be run highlights it, by [onPoint]; a list that scrolls under a mouse that
 * stays where it is does not, so that the keys and the mouse do not take the highlight from each other.
 */
@Composable
internal fun CommandRows(
    list: CommandList,
    highlighted: String?,
    rows: LazyListState,
    look: PaletteLook,
    onPoint: (String) -> Unit,
    onRun: (PantrixCommand) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = remember(list) { itemsOf(list) }
    // Where one command has an icon, the labels of all of them start where its label does.
    val iconRoom = list.listed.any { it.command.icon != null }
    LaunchedEffect(highlighted, items) {
        val at = items.indexOfFirst { it is PaletteItem.Row && it.listed.command.key == highlighted }
        val heading = items.getOrNull(at - 1).let { it is PaletteItem.Heading || it is PaletteItem.Parting }
        if (at >= 0) rows.bringIntoView(first = if (heading) at - 1 else at, last = at)
    }
    val point by rememberUpdatedState(onPoint)
    LazyColumn(
        state = rows,
        modifier = modifier.followingTheMouse(rows, items) { point(it) },
        contentPadding = PaddingValues(vertical = PantrixTheme.spacing.xs)
    ) {
        items(items, key = { it.key }) { item ->
            when (item) {
                is PaletteItem.Heading -> Heading(item.group, look)

                is PaletteItem.Parting -> PantrixHorizontalDivider(
                    modifier = Modifier.padding(vertical = PantrixTheme.spacing.xs),
                    color = look.paint.line
                )

                is PaletteItem.Row -> CommandRow(
                    listed = item.listed,
                    highlighted = item.listed.command.key == highlighted,
                    iconRoom = iconRoom,
                    look = look,
                    onRun = onRun
                )
            }
        }
    }
}

/**
 * Tells [onPoint] the key of the command that can be run under a mouse that moves over the list. Where the mouse was
 * last is kept in the list's own place: a hover tells no place it moved from, and a list that scrolls, or appears,
 * under a still mouse is told of it as a move to where it already was.
 */
private fun Modifier.followingTheMouse(
    rows: LazyListState,
    items: List<PaletteItem>,
    onPoint: (String) -> Unit
): Modifier = pointerInput(items) {
    awaitPointerEventScope {
        var last: Offset? = null
        while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull()?.takeIf { it.type == PointerType.Mouse }
            val before = last
            if (change != null) last = change.position
            val moved = change != null && event.type == PointerEventType.Move && before != null &&
                before != change.position
            if (moved) rows.commandAt(change.position.y, items)?.let(onPoint)
        }
    }
}

/** The lines of [list]: each group's heading, or a line before a group of none after another, and its commands. */
private fun itemsOf(list: CommandList): List<PaletteItem> = list.sections.flatMapIndexed { index, section ->
    val head = when {
        section.group != null -> PaletteItem.Heading(section.group)
        index > 0 -> PaletteItem.Parting(index)
        else -> null
    }
    listOfNotNull(head) + section.commands.map { PaletteItem.Row(it) }
}

/** The key of the command that can be run whose row is at [y] in the list's own place, among [items], or null. */
private fun LazyListState.commandAt(
    y: Float,
    items: List<PaletteItem>
): String? {
    val offset = y.toInt() + layoutInfo.viewportStartOffset
    val under = layoutInfo.visibleItemsInfo.firstOrNull { offset in it.offset..<it.offset + it.size }
    val row = under?.let { items.getOrNull(it.index) } as? PaletteItem.Row
    return row?.listed?.command?.takeIf { it.enabled }?.key
}

/** Scrolls the list as little as shows the lines from [first] to [last], or as many of them as it holds. */
private suspend fun LazyListState.bringIntoView(
    first: Int,
    last: Int
) {
    val info = layoutInfo
    val top = info.visibleItemsInfo.firstOrNull { it.index == first }
    val bottom = info.visibleItemsInfo.firstOrNull { it.index == last }
    if (top == null || bottom == null) {
        scrollToItem(first)
        return
    }
    val start = info.viewportStartOffset + info.beforeContentPadding
    val end = info.viewportEndOffset - info.afterContentPadding
    when {
        top.offset < start -> {
            scrollBy((top.offset - start).toFloat())
        }

        // Down as far as shows the last, and no farther than keeps the first in view.
        bottom.offset + bottom.size > end -> {
            scrollBy(minOf(bottom.offset + bottom.size - end, top.offset - start).toFloat())
        }
    }
}

/** A group's heading: a heading for a screen reader, which can go from one to the next. */
@Composable
private fun Heading(
    group: String,
    look: PaletteLook
) {
    val spacing = PantrixTheme.spacing
    PantrixText(
        text = group,
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = look.style.itemHorizontalPadding,
                top = spacing.sm,
                end = look.style.itemHorizontalPadding,
                bottom = spacing.xs
            ),
        style = PantrixTheme.typography.footnote,
        color = look.paint.heading,
        maxLines = 1,
        role = TextRole.Heading(level = HEADING_LEVEL)
    )
}

/**
 * A command's row: its icon, or its room where [iconRoom] and the command has none, its label with the letters found
 * marked, and its shortcut in keycaps. The row is pressed and pointed at, and takes no focus: the field keeps it, and
 * the keys typed in it move the highlight.
 *
 * To a screen reader the row is one thing, its label, and its shortcut as its state, written out.
 */
@Composable
private fun CommandRow(
    listed: ListedCommand,
    highlighted: Boolean,
    iconRoom: Boolean,
    look: PaletteLook,
    onRun: (PantrixCommand) -> Unit
) {
    val command = listed.command
    val style = look.style
    val paint = look.paint
    val ink = when {
        !command.enabled -> paint.disabled
        highlighted -> paint.highlightedContent
        else -> paint.content
    }
    val quiet = when {
        !command.enabled -> paint.disabled
        highlighted -> paint.highlightedContent
        else -> paint.heading
    }
    val tag = rememberPartTestTag(look.tag, look.tagKey, part = "Command", key = command.tagKey ?: command.key)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pantrixTestTag(tag)
            .checkedAsACommand(command, paint.highlightedContent, paint.highlightedContainer, highlighted)
            .semantics(mergeDescendants = true) {
                selected = highlighted
                command.shortcut?.let { stateDescription = it.written() }
            }
            .heightIn(min = max(style.itemHeight, PantrixTheme.platform.minTouchTarget))
            .background(if (highlighted) paint.highlightedContainer else Color.Transparent)
            // Before the press, whose focus target it rules: the field keeps the focus, and the row takes none.
            .focusProperties { canFocus = false }
            .clickable(
                interactionSource = null,
                indication = pantrixPressIndicationWithColor(ink),
                enabled = command.enabled,
                onClick = { onRun(command) }
            )
            .padding(horizontal = style.itemHorizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(style.iconGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val icon = command.icon
        when {
            icon != null -> {
                PantrixIcon(imageVector = icon, contentDescription = null, size = style.iconSize, tint = ink)
            }

            iconRoom -> {
                Spacer(Modifier.size(style.iconSize))
            }
        }
        CommandLabel(listed, ink, quiet, Modifier.weight(1f))
        // On the highlight's fill the theme's line would not show: the keycaps' edges are a share of what is written.
        val edge = if (highlighted) paint.highlightedContent.asLineOnAFill() else paint.line
        // The keys on caps, told to no screen reader: the row says the shortcut as a whole.
        command.shortcut?.let { shortcut ->
            val caps = KeycapsColors(border = edge, content = quiet).orTheme()
            KeycapRow(shortcut.keys(), KeycapsSize.Medium, style = null, paint = caps)
        }
    }
}

/**
 * A command's label, with the places a search found in it marked, and its supporting text under it, cut at a line,
 * in [quiet]. Two lines are given room over and under them, as one line is by the row's height.
 */
@Composable
private fun CommandLabel(
    listed: ListedCommand,
    ink: Color,
    quiet: Color,
    modifier: Modifier
) {
    val twoLines = listed.command.supportingText != null
    Column(modifier.padding(vertical = if (twoLines) PantrixTheme.spacing.xs else 0.dp)) {
        PantrixText(
            text = marked(listed.command.label, listed.found),
            style = PantrixTheme.typography.body,
            color = ink,
            maxLines = 1,
            role = TextRole.Label
        )
        listed.command.supportingText?.let { text ->
            PantrixText(
                text = text,
                style = PantrixTheme.typography.footnote,
                color = quiet,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** [label] with the places in [found] set in a heavier weight. */
private fun marked(
    label: String,
    found: List<IntRange>
): AnnotatedString = buildAnnotatedString {
    append(label)
    found.forEach { place -> addStyle(SpanStyle(fontWeight = FontWeight.SemiBold), place.first, place.last + 1) }
}

/** What stands in the list's place while nothing matches. */
@Composable
internal fun Empty(
    words: String,
    look: PaletteLook
) {
    PantrixText(
        text = words,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = look.style.itemHorizontalPadding, vertical = PantrixTheme.spacing.lg),
        style = PantrixTheme.typography.body,
        color = look.paint.heading,
        textAlign = TextAlign.Center
    )
}

/** A group's heading is a heading of the palette's, under the pane's own. */
private const val HEADING_LEVEL = 3

/**
 * Tells the theme's diagnostics what a command is called and read by: its label, and while it is [highlighted] and can
 * be run, its words on the highlight.
 */
private fun Modifier.checkedAsACommand(
    command: PantrixCommand,
    content: Color,
    container: Color,
    highlighted: Boolean
): Modifier = checkName("Command", command.label).checkContrast("CommandPalette") {
    if (highlighted && command.enabled) {
        listOf(ContrastPair("highlightedContent on highlightedContainer", content, container, ContrastNeed.Text))
    } else {
        emptyList()
    }
}
