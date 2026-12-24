package com.pantrixui.android.components.navigation.sidebar

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.max
import com.pantrixui.android.components.common.ControlFill
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.badge.PantrixBadgedBox
import com.pantrixui.android.components.elements.divider.PantrixDivider
import com.pantrixui.android.components.elements.divider.PantrixVerticalDivider
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.scrollbar.pantrixVerticalScroll
import com.pantrixui.android.components.elements.selection.disclosure
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.components.navigation.common.walkedByArrows
import com.pantrixui.android.components.overlay.anchored.PantrixAnchoredLabel
import com.pantrixui.android.components.overlay.anchored.PantrixAnchoredOverlay
import com.pantrixui.android.components.overlay.popover.PopoverAlignment
import com.pantrixui.android.components.overlay.popover.PopoverSide
import com.pantrixui.android.components.overlay.popover.PopoverStyle
import com.pantrixui.android.components.overlay.tooltip.TaggedTooltip
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.overlay.PantrixTransient
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.style.toShape
import kotlinx.coroutines.delay
import java.util.Locale

/**
 * A destination on the rail: its icon in a square as tall as a row, with the bar on the rail's edge while it is
 * where the app is. Its name is not written, so the icon carries it, and a tooltip shows it.
 */
@Composable
internal fun RailDestination(
    item: SidebarItem,
    current: Boolean,
    look: SidebarLook,
    onSelect: (String) -> Unit
) {
    val (fill, ink) = look.paint.destination(current, item.enabled)
    val source = remember { MutableInteractionSource() }
    val pressed = Modifier.selectable(
        selected = current,
        interactionSource = source,
        indication = null,
        enabled = item.enabled,
        role = Role.Tab,
        onClick = { onSelect(item.key) }
    )
    TaggedTooltip(text = item.label, tag = look.tagOf("Tooltip", item), side = PopoverSide.End) {
        RailRow(item, look.tagOf("Item", item), look, source, pressed, RailMarks(fill, ink, marked = current))
    }
}

/**
 * A section on the rail, which opens what it holds beside the rail, as the sidebar's flyout says: a card, or a
 * column of its own. It wears the bar on the rail's edge while it holds the current destination.
 */
@Composable
internal fun RailSection(
    item: SidebarItem,
    place: SidebarPlace,
    look: SidebarLook,
    actions: SidebarActions
) {
    val holds = item.key == place.holding
    if (place.flyout == SidebarFlyout.Panel) {
        PanelSection(item, holds, open = place.panel == item.key, look, actions)
    } else {
        PopupSection(item, holds, place.selected, look, actions)
    }
}

/**
 * A section whose destinations open in a column beside the rail. While that column is open the section wears the
 * current row's fill, so that the column reads as its; the bar on the edge stays where the app is. Its name is in a
 * tooltip, as a destination's is: a pointer that passes opens nothing here.
 */
@Composable
private fun PanelSection(
    item: SidebarItem,
    holds: Boolean,
    open: Boolean,
    look: SidebarLook,
    actions: SidebarActions
) {
    val (fill, ink) = look.paint.destination(holds || open, item.enabled)
    val source = remember { MutableInteractionSource() }
    val focus = remember { FocusRequester() }
    FocusBackOnceClosed(open, focus)
    val pressed = Modifier.focusRequester(focus).opening(item, source, open) {
        actions.told(item.key, !open)
        actions.panel(item.key)
    }
    TaggedTooltip(text = item.label, tag = look.tagOf("Tooltip", item), side = PopoverSide.End) {
        RailRow(item, look.tagOf("Section", item), look, source, pressed, RailMarks(fill, ink, marked = holds))
    }
}

/**
 * Hands the focus back to the section's row once its column has closed: the column took the focus as a keyboard
 * opened it. A touch leaves the focus where it was.
 *
 * Where another section's column opened in its place the focus is that column's in the end: the rail is composed
 * before the column, so this row asks first and the column after it.
 */
@Composable
private fun FocusBackOnceClosed(
    open: Boolean,
    row: FocusRequester
) {
    val inputMode = LocalInputModeManager.current
    val was = remember { WasOpen() }
    LaunchedEffect(open) {
        val closed = was.open && !open
        was.open = open
        if (closed && inputMode.inputMode == InputMode.Keyboard) row.requestFocus()
    }
}

/** Whether a section's column was open, as the effect that hands the focus back last saw it. Nothing draws it. */
private class WasOpen {
    var open: Boolean = false
}

/**
 * A section whose destinations open in a card beside the rail.
 *
 * A mouse pointer that rests on the section brings the card up, and it stays while the pointer is on the section or
 * on the card. It is no one's then: it takes no focus, a press beside it is the app's, and Escape and the next
 * section's card put it away ([PantrixTransient]). A press without a pointer on the section, a finger's, the
 * keyboard's or TalkBack's, opens the card with the keyboard in it, and it stays until it is dismissed.
 */
@Composable
private fun PopupSection(
    item: SidebarItem,
    holds: Boolean,
    selected: String?,
    look: SidebarLook,
    actions: SidebarActions
) {
    val (fill, ink) = look.paint.destination(holds, item.enabled)
    val source = remember { MutableInteractionSource() }
    val card = remember { MutableInteractionSource() }
    val state = remember { FlyoutState() }
    val overTheRow by source.collectIsHoveredAsState()
    val overTheCard by card.collectIsHoveredAsState()
    UpWhileAPointerRests(overTheRow || overTheCard, state)
    val popover = PantrixTheme.style(PopoverStyle)
    val choose: (String) -> Unit = { key ->
        state.close()
        actions.select(key)
    }
    val pressed = Modifier
        .onPreviewKeyEvent { event -> false.also { if (event.presses()) state.byKey = true } }
        // The card a press opened has the pointer and the keyboard: only TalkBack reaches the section under it, and
        // what it asks of an open one is to close it.
        .opening(item, source, open = state.pinned, onClose = {
            state.pinned = false
            actions.told(item.key, false)
        }) {
            if (state.press(pointerRests = overTheRow)) actions.told(item.key, true)
        }
    PantrixAnchoredOverlay(
        visible = state.pinned,
        onDismissRequest = { state.pinned = false },
        side = PopoverSide.End,
        alignment = PopoverAlignment.Start,
        gap = popover.gap,
        margin = popover.margin,
        dismissible = true,
        paneTitle = item.label,
        anchor = {
            PantrixAnchoredLabel(
                visible = state.hovering && !state.pinned,
                // A press beside the card puts it away. One on the section itself is beside the card as well, and
                // is the pointer's that brought the card up: it changes nothing.
                onPressOutside = { if (!overTheRow) state.putAway(pointerIsOver = false) },
                onWindowResized = state::close,
                side = PopoverSide.End,
                alignment = PopoverAlignment.Start,
                gap = popover.gap,
                margin = popover.margin,
                modifier = Modifier.hoverable(card),
                anchor = {
                    val marks = RailMarks(fill, ink, marked = holds)
                    RailRow(item, look.tagOf("Section", item), look, source, pressed, marks)
                }
            ) {
                FlyoutCard(item, selected, look, choose, popover)
            }
        }
    ) { scroll ->
        FlyoutCard(item, selected, look, choose, popover, scroll)
    }
}

/** What a rail's section shows beside it, and why: for a pointer that rests on it, or for a press. */
@Stable
private class FlyoutState {
    /** Up because a pointer is on the section or on its card. */
    var hovering: Boolean by mutableStateOf(false)

    /** Up because it was pressed for: it has the keyboard, and stays until it is dismissed. */
    var pinned: Boolean by mutableStateOf(false)

    /** A key that presses is down on the row: the press that follows is no pointer's. Nothing draws it. */
    var byKey: Boolean = false

    /** Whether a pointer is on the section or on its card, as it was last believed. Nothing draws it. */
    var rests: Boolean = false

    /**
     * A press on the section. A pointer that rests on it has brought the card up already, and its click changes
     * nothing; a key, a finger and TalkBack had none, and open the card for themselves. Whether it opened it.
     */
    fun press(pointerRests: Boolean): Boolean {
        val opens = byKey || !pointerRests
        if (opens) {
            pinned = true
            hovering = false
        }
        byKey = false
        return opens
    }

    /**
     * Puts the pointer's card away. Put away while the pointer is elsewhere, the pointer has left: it brings the
     * card up again as it comes back, without the moment a pointer that crosses the gap is given.
     */
    fun putAway(pointerIsOver: Boolean) {
        hovering = false
        if (!pointerIsOver) rests = false
    }

    fun close() {
        hovering = false
        pinned = false
    }
}

/**
 * Brings a section's card up as a pointer comes [over] the section, keeps it while the pointer is on the section or
 * on the card, and puts it away a moment after the pointer has left both: it crosses the gap between the rail and
 * the card, and is over neither for those few pixels. While it is up for a pointer it is the window's one transient:
 * Escape puts it away, and so does the next one.
 *
 * A layer that comes over the rail takes the pointer from the section, and gives it back as it goes, though the
 * pointer has not moved: the card a key pressed for does so. That is no pointer leaving and coming back. Nothing is
 * believed of the pointer while the section is under such a layer, and the one it gives back brings no card up.
 */
@Composable
private fun UpWhileAPointerRests(
    over: Boolean,
    state: FlyoutState
) {
    val heard = !PantrixTheme.isUnderModal
    LaunchedEffect(over, heard) {
        // Under a layer nothing is believed, and a pointer that was on the section already has not come.
        if (!heard || (over && state.rests)) return@LaunchedEffect
        if (!over) delay(FLYOUT_GRACE_MS)
        state.rests = over
        state.hovering = over
    }
    PantrixTransient(shown = state.hovering && !state.pinned, onDismiss = { state.putAway(pointerIsOver = over) })
}

/** Whether this key, going down, is one that presses what has the focus. */
private fun KeyEvent.presses(): Boolean =
    type == KeyEventType.KeyDown && (key == Key.Enter || key == Key.NumPadEnter || key == Key.Spacebar)

/**
 * A section's press on the rail: a button that says to TalkBack whether what it opens is [open], and offers to open
 * it or to close it. One that cannot be pressed offers neither. Closing is a press too unless [onClose] says what it
 * is.
 */
@Composable
private fun Modifier.opening(
    item: SidebarItem,
    source: MutableInteractionSource,
    open: Boolean,
    onClose: (() -> Unit)? = null,
    onPress: () -> Unit
): Modifier = this
    .clickable(source, indication = null, item.enabled, role = Role.Button, onClick = onPress)
    .disclosure(open = open, enabled = item.enabled, onExpand = onPress, onCollapse = onClose ?: onPress)

/**
 * How a rail's row is marked: its [fill] and what is drawn on it, and whether the bar on the rail's edge stands
 * beside it.
 */
@Immutable
private class RailMarks(
    val fill: Color,
    val ink: Color,
    val marked: Boolean
)

/**
 * A row of the rail: the icon in a square as tall as a row and never smaller than Android's touch target, with
 * the focus ring, the pointer's mark and the press's inside the square, and the bar on the rail's edge beside it.
 * The row is taller than its square by a gap, so that two filled rows never touch.
 *
 * The square's fill is cut to its shape and the icon is not: a badge on the icon's corner reaches past the square,
 * and a count too long for the rail stands as much nearer the icon's start.
 *
 * @param pressed the row's press, without an indication: the fill draws it.
 */
@SuppressLint("ModifierParameter") // What a press on the row does: the row takes no modifier of its own.
@Composable
private fun RailRow(
    item: SidebarItem,
    tag: String?,
    look: SidebarLook,
    source: MutableInteractionSource,
    pressed: Modifier,
    marks: RailMarks
) {
    val style = look.style
    val platform = PantrixTheme.platform
    val shape = style.shape.toShape()
    val square = max(style.rowHeight, platform.minTouchTarget)
    val ring = look.paint.ringOn(marks.fill, marks.ink)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(square + PantrixTheme.spacing.xs)
            .marker(if (marks.marked) look.paint.marker else Color.Transparent, style),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .pantrixTestTag(tag)
                .checkContrast("Sidebar") {
                    if (!item.enabled) return@checkContrast emptyList()
                    val ground = look.paint.container
                    val fill = if (marks.fill.alpha > 0f) marks.fill.compositeOver(ground) else ground
                    listOfNotNull(
                        ContrastPair("icon on its fill", marks.ink, fill, ContrastNeed.Mark),
                        ContrastPair("marker on container", look.paint.marker, ground, ContrastNeed.Mark)
                            .takeIf { marks.marked }
                    )
                }
                .size(square)
                .focusRing(source, shape, ring, platform.focusRingWidth, inset = true)
                .then(pressed),
            contentAlignment = Alignment.Center
        ) {
            ControlFill(source, shape, marks.ink, fill = Modifier.background(marks.fill, shape))
            val iconSize = style.collapsedIconSize.toDp()
            val besideTheIcon = (style.collapsedWidth - iconSize) / 2
            // The name is not written on the rail: the icon carries it for TalkBack.
            PantrixBadgedBox(badge = { SidebarBadge(item.badge, Modifier.keptInTheRail(besideTheIcon)) }) {
                if (item.icon == null) {
                    Initial(item.label, iconSize, marks.ink)
                } else {
                    PantrixIcon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        size = iconSize,
                        tint = marks.ink
                    )
                }
            }
        }
    }
}

/**
 * What stands on the rail for a row without an icon: the first letter of its [label], in the [size] of an icon, which
 * the reader's text size does not change as it does not an icon's. It is read out as the whole label.
 */
@Composable
private fun Initial(
    label: String,
    size: Dp,
    ink: Color
) {
    val type = PantrixTheme.typography.label
    val tall = with(LocalDensity.current) { (size * INITIAL_SCALE).toSp() }
    Box(
        modifier = Modifier.size(size).clearAndSetSemantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        PantrixText(
            text = initialOf(label, PantrixTheme.locale),
            style = type.copy(fontSize = tall, lineHeight = tall, fontWeight = FontWeight.SemiBold),
            color = ink,
            maxLines = 1
        )
    }
}

/** The first letter of [label] as a capital of [locale]'s, whole where it takes two characters: an emoji does. */
internal fun initialOf(
    label: String,
    locale: PantrixLocale
): String {
    val written = label.trimStart()
    val first = if (written.firstOrNull()?.isHighSurrogate() == true) written.take(2) else written.take(1)
    return first.uppercase(Locale.forLanguageTag(locale.languageTag))
}

/** How tall the letter of a row without an icon is set, of the icon's size: a capital then stands as an icon does. */
private const val INITIAL_SCALE = 0.8f

/**
 * Keeps a badge on the corner of a rail's icon inside the rail, which has [room] past the icon's end: a badged box
 * puts the badge's round end on the corner, and a count so long that it would run over the rail's edge from there is
 * drawn nearer the icon's start by as much.
 */
private fun Modifier.keptInTheRail(room: Dp): Modifier = layout { measurable, constraints ->
    val badge = measurable.measure(constraints)
    val reach = badge.width - minOf(badge.width, badge.height) / 2
    val over = (reach - room.roundToPx()).coerceAtLeast(0)
    layout(badge.width, badge.height) { badge.placeRelative(-over, 0) }
}

/**
 * The bar on the sidebar's leading edge beside the row the app is at, the rail's and, where its style asks, the
 * column's: outside the row's fill, which would cover a mark inside it, and shorter than the row by half the style's
 * padding at each end.
 */
internal fun Modifier.marker(
    color: Color,
    style: SidebarStyle
): Modifier = drawBehind {
    val width = style.markerSize.toPx()
    val inset = style.horizontalPadding.toPx() / 2
    val left = if (layoutDirection == LayoutDirection.Rtl) size.width - width else 0f
    drawRoundRect(
        color = color,
        topLeft = Offset(left, inset),
        size = Size(width, size.height - inset * 2),
        cornerRadius = CornerRadius(width / 2)
    )
}

/**
 * The card a rail's section opens: the section's name, a line, and its destinations, each with its detail. It is the
 * sidebar's own fill carried out beside it, floating as a popover does and as wide as what it holds, between a
 * popover's narrowest and the sidebar's column. What it holds scrolls by [scroll] where the window is too short.
 */
@Composable
internal fun FlyoutCard(
    section: SidebarItem,
    selected: String?,
    look: SidebarLook,
    onSelect: (String) -> Unit,
    popover: PopoverStyle = PantrixTheme.style(PopoverStyle),
    scroll: ScrollState = rememberScrollState()
) {
    val spacing = PantrixTheme.spacing
    PantrixSurface(
        modifier = Modifier
            .pantrixTestTag(look.tagOf("Flyout", section))
            .widthIn(min = popover.minWidth, max = look.style.width)
            .width(IntrinsicSize.Max),
        color = look.paint.container,
        shape = popover.shape.toShape(),
        border = look.paint.divider,
        elevation = popover.elevation
    ) {
        Column(modifier = Modifier.padding(vertical = spacing.xs)) {
            FlyoutHeader(section, look)
            PantrixDivider(modifier = Modifier.padding(vertical = spacing.xs), color = look.paint.divider)
            Column(
                modifier = Modifier
                    .pantrixVerticalScroll(scroll, color = look.paint.quiet)
                    .walkedByArrows(Orientation.Vertical)
            ) {
                section.children.forEach { child ->
                    Destination(child, child.key == selected, look, onSelect, detail = true)
                }
            }
        }
    }
}

/** The first row of what a rail's section opens: the section's name, and its detail where it has one. */
@Composable
private fun FlyoutHeader(
    section: SidebarItem,
    look: SidebarLook
) {
    val spacing = PantrixTheme.spacing
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = look.style.horizontalPadding * 2, vertical = spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(spacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixText(
            text = section.label,
            modifier = Modifier.weight(1f),
            style = look.text,
            color = look.paint.content,
            maxLines = 1,
            role = TextRole.Label
        )
        Detail(section.detail, look.paint.quiet)
    }
}

/**
 * The column a rail's section opens with [SidebarFlyout.Panel]: its destinations against the rail's edge, the
 * column's width and the rail's height, with the section's name at the top as the card has it. It opens out from the
 * rail and closes back into it, and the page beside the sidebar moves over as it does. [section] is the one that is
 * open, or null while none is: the one last shown stays through the closing, so the column does not empty as it
 * goes.
 *
 * Opened by the keyboard, it takes the focus to its first destination. Escape closes it, and the section it belongs
 * to has the focus again ([FocusBackOnceClosed]).
 */
@Composable
internal fun SectionPanel(
    section: SidebarItem?,
    selected: String?,
    look: SidebarLook,
    insets: PaddingValues,
    onClose: () -> Unit,
    onSelect: (String) -> Unit
) {
    val shown = remember { ShownSection() }
    if (section != null) shown.item = section
    val focus = remember { FocusRequester() }
    val inputMode = LocalInputModeManager.current
    LaunchedEffect(section?.key) {
        if (section != null && inputMode.inputMode == InputMode.Keyboard) {
            // One frame first: which destination comes first is decided once the column has been laid out.
            withFrameNanos {}
            focus.requestFocus(FocusDirection.Enter)
        }
    }
    AnimatedVisibility(visible = section != null, enter = panelEnter(), exit = panelExit()) {
        val item = shown.item ?: return@AnimatedVisibility
        Row(modifier = Modifier.fillMaxHeight()) {
            // The rail's edge, drawn as the lines between the sidebar's own groups are.
            PantrixVerticalDivider(color = look.paint.divider)
            PanelColumn(item, selected, look, insets, focus, onClose, onSelect)
        }
    }
}

/** The section a panel last showed. Written while composing and read nowhere else: it is no state. */
private class ShownSection {
    var item: SidebarItem? = null
}

/** A panel's own column: the section's name, a line, and its destinations, which scroll where there are many. */
@Composable
private fun PanelColumn(
    section: SidebarItem,
    selected: String?,
    look: SidebarLook,
    insets: PaddingValues,
    focus: FocusRequester,
    onClose: () -> Unit,
    onSelect: (String) -> Unit
) {
    val spacing = PantrixTheme.spacing
    Column(
        modifier = Modifier
            .pantrixTestTag(look.tagOf("Panel", section))
            .width(look.style.width)
            .fillMaxHeight()
            .background(look.paint.container)
            // The rail keeps the inset at the window's start. The column keeps the ones above and below.
            .padding(top = insets.calculateTopPadding(), bottom = insets.calculateBottomPadding())
            .onKeyEvent { event -> event.closes().also { if (it) onClose() } }
            .focusRequester(focus)
            .focusGroup()
            .semantics {
                isTraversalGroup = true
                paneTitle = section.label
            }
            .padding(vertical = spacing.xs)
    ) {
        FlyoutHeader(section, look)
        PantrixDivider(modifier = Modifier.padding(vertical = spacing.xs), color = look.paint.divider)
        Column(
            modifier = Modifier
                .weight(1f)
                .pantrixVerticalScroll(rememberScrollState(), color = look.paint.quiet)
                .walkedByArrows(Orientation.Vertical)
        ) {
            section.children.forEach { child ->
                Destination(child, child.key == selected, look, onSelect, detail = true)
            }
        }
    }
}

/** Whether this key, going down, closes a panel. */
private fun KeyEvent.closes(): Boolean = type == KeyEventType.KeyDown && key == Key.Escape

/** A panel opens out from the rail's edge over the theme's normal time, and is in view over the fast one. */
@Composable
private fun panelEnter(): EnterTransition {
    val motion = PantrixTheme.motion
    return fadeIn(tween(motion.duration(motion.fast), easing = motion.standardEasing.curve)) + expandHorizontally(
        animationSpec = tween(motion.duration(motion.normal), easing = motion.emphasizedEasing.curve),
        expandFrom = Alignment.Start
    )
}

/** A panel closes back into the rail's edge over the theme's fast time. */
@Composable
private fun panelExit(): ExitTransition {
    val motion = PantrixTheme.motion
    return fadeOut(tween(motion.duration(motion.fast), easing = motion.standardEasing.curve)) + shrinkHorizontally(
        animationSpec = tween(motion.duration(motion.fast), easing = motion.standardEasing.curve),
        shrinkTowards = Alignment.Start
    )
}

/** Long enough for a pointer to cross the gap between the rail and a card, and short enough not to feel stuck. */
private const val FLYOUT_GRACE_MS = 140L
