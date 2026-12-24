package com.pantrixui.android.components.overlay.menu

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixComponentPart
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.focus.focusRingWhereItStands
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.selection.rememberPartTestTag
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.anchored.PantrixAnchoredOverlay
import com.pantrixui.android.components.overlay.common.OverlayPresentation
import com.pantrixui.android.components.overlay.common.shownAs
import com.pantrixui.android.components.overlay.popover.PopoverAlignment
import com.pantrixui.android.components.overlay.popover.PopoverSide
import com.pantrixui.android.components.overlay.sheet.PantrixSheet
import com.pantrixui.android.components.overlay.sheet.SheetColors
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.shadow.ShadowSpec
import com.pantrixui.android.foundation.token.shadow.toShadow
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.style.toShape
import com.pantrixui.android.foundation.token.typography.ProvidePantrixTextStyle
import kotlinx.coroutines.flow.first

/**
 * A list of actions for one element, in a panel beside it: what a "more" button opens, or the actions of a row.
 *
 * It is anchored, not modal: nothing is dimmed, the app stays in view around it, and the panel follows its anchor as
 * the content moves. It sits on [side] of the anchor, lined up as [alignment] says, while the window has room for it
 * there, and takes the opposite side otherwise, never closer than the style's margin to the edges of the window, its
 * system bars or the keyboard. It is as wide as its longest row, between the style's narrowest and widest, and more
 * rows than fit its tallest height scroll.
 *
 * The menu never hides itself. A press outside it, Escape and back call [onDismissRequest], and so does the choosing
 * of a row, before the row's own `onClick`: a row says what it does and nothing about the menu. The caller sets
 * [visible] to false. The first press outside only asks to close: what is under it is not pressed.
 *
 * Opened by the keyboard it takes the focus on its first row. The arrows walk the rows and go round from the last to
 * the first, Home and End go to the first and the last, and Tab walks them as well, the rows being the only stops in
 * the panel. Enter and the space bar choose the row, and Escape closes the menu. Opened by a touch or a click no row
 * shows the focus, and the first of those keys brings the keyboard into use: an arrow down or Home on the first row,
 * an arrow up or End on the last. Once the menu has closed the focus is on the anchor, on the control that opened it.
 * While it is shown the app under it shows no focus, as under a dialog.
 *
 * Its corners, its widths, its shadow and its rows' height are its style's ([MenuStyle]).
 *
 * **In a narrow window it is a sheet** ([presentation]): on a phone a panel beside a button is small under a finger,
 * and a sheet from the bottom edge is within the thumb's reach. The rows are as wide as the sheet and as tall as
 * Android's touch target, the sheet's title is the menu's [title], and a drag down or a press on the scrim closes it
 * as anything outside the panel does. A destructive row keeps its colour; a shortcut is not written in the sheet, which
 * a finger uses and has no keys to press. The keyboard walks the rows as in the panel.
 *
 * @param visible whether the menu is shown. It enters and leaves with the theme's motion.
 * @param onDismissRequest called for a press outside, Escape, back, a row that is chosen and an anchor that is scrolled
 *   out of view. The menu stays until [visible] is false.
 * @param anchor the control the menu belongs to, laid out where this is called and as that place asks: usually the
 *   button that opens it.
 * @param modifier applied to the panel, inside its layer. Not to the anchor.
 * @param side the side of the anchor the panel prefers. [PopoverSide.Start] and [PopoverSide.End] follow the layout
 *   direction.
 * @param alignment how the panel lines up with the anchor along that side: from its start edge unless told
 *   otherwise, as a menu hangs from what opened it.
 * @param style this call's own style, which its rows are drawn with too: over every enclosing one and under the
 *   density. Only the fields it sets change.
 * @param colors this call's own colours, its rows' among them. Only the ones it sets change; the rest stay the
 *   theme's.
 * @param presentation how the menu is shown: a sheet in a narrow window and a panel beside its anchor in a wider one,
 *   by default; always the panel, or always the sheet. Chosen as the menu opens, it stays until it has closed.
 * @param title what the menu's rows are for, `Copy the path of createdAt as`: a line over them in the panel, in the
 *   rows' quieter colour, which is not pressed and takes no focus, and the sheet's title in a narrow window. A screen
 *   reader hears it as the menu's name as it opens. Null for none, as the panel and the sheet have by default.
 * @param titleTrailing what stands at the end of [title]'s line, in the title's type and colour, which it may set
 *   otherwise for itself: how many there are of what the rows choose from, `5 domains`. It is drawn only with a
 *   [title], on the panel's line and on the sheet's alike, and a screen reader hears it after the title. Null for
 *   nothing there.
 * @param tagKey a locale-independent key for automation: the panel's tag is `Menu_<tagKey>`, and its rows are named
 *   inside it, `Menu_<tagKey>.MenuItem_<row's key>`. A menu shown as a sheet has the same tags, on the sheet.
 * @param content the rows: [PantrixMenuItem]s, with a `PantrixDivider` between groups of them. Given no colour, that
 *   line is told by the rows' colour on a fill, as the panel's hairline is.
 */
@PantrixComponent(
    name = "Menu",
    category = "overlay",
    description = "A list of actions for one element, in a panel beside it; the arrows walk its rows, a row that is " +
        "chosen asks it to close, and so do a press outside, Escape and back.",
    keywords = ["dropdown menu", "context menu", "overflow menu", "more actions", "popup menu", "kebab menu"]
)
@PantrixExample(
    title = "The actions of a row, from a more button",
    code = """
var open by rememberSaveable { mutableStateOf(false) }
PantrixMenu(
    visible = open,
    onDismissRequest = { open = false },
    anchor = {
        PantrixIconButton(
            imageVector = PantrixIcons.MoreHorizontal,
            contentDescription = stringResource(R.string.more),
            onClick = { open = true },
            tagKey = "more"
        )
    },
    tagKey = "row_actions"
) {
    PantrixMenuItem(text = stringResource(R.string.rename), onClick = onRename, tagKey = "rename")
    PantrixMenuItem(text = stringResource(R.string.duplicate), onClick = onDuplicate, tagKey = "duplicate")
    PantrixDivider()
    PantrixMenuItem(
        text = stringResource(R.string.delete),
        onClick = onDelete,
        destructive = true,
        tagKey = "delete"
    )
}
"""
)
@PantrixExample(
    title = "Icons and shortcuts, hanging from the end of a button",
    code = """
PantrixMenu(
    visible = open,
    onDismissRequest = { open = false },
    anchor = { PantrixButton(text = stringResource(R.string.file), onClick = { open = true }, tagKey = "file") },
    alignment = PopoverAlignment.End,
    tagKey = "file"
) {
    PantrixMenuItem(
        text = stringResource(R.string.search),
        onClick = onSearch,
        icon = PantrixIcons.Search,
        shortcut = "Ctrl+F",
        tagKey = "search"
    )
    PantrixMenuItem(
        text = stringResource(R.string.refresh),
        onClick = onRefresh,
        icon = PantrixIcons.Refresh,
        shortcut = "F5",
        enabled = online,
        tagKey = "refresh"
    )
}
"""
)
@Composable
public fun PantrixMenu(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    anchor: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    side: PopoverSide = PopoverSide.Bottom,
    alignment: PopoverAlignment = PopoverAlignment.Start,
    style: MenuStyle? = null,
    colors: MenuColors? = null,
    presentation: OverlayPresentation = OverlayPresentation.Adaptive,
    title: String? = null,
    titleTrailing: (@Composable () -> Unit)? = null,
    tagKey: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val resolved = PantrixTheme.style(MenuStyle, style)
    val paint = colors.orTheme()
    val analytics = PantrixTheme.analytics
    val tag = rememberPantrixTestTag("Menu", tagKey = tagKey)
    val screen = LocalTestScope.current
    val currentOnDismissRequest by rememberUpdatedState(onDismissRequest)
    val inASheet = presentation.shownAs(visible) == OverlayPresentation.Sheet
    val menu = remember(resolved, paint, tag, tagKey, inASheet) {
        // A row that is chosen is no dismissal: the menu is asked to close and nothing is reported of it but the row.
        OpenMenu(resolved, paint, tag, tagKey, inASheet, close = { currentOnDismissRequest() })
    }
    val dismiss = {
        analytics.track(PantrixUiEvent(component = "Menu", action = "dismiss", testTag = tag, screen = screen))
        onDismissRequest()
    }

    LaunchedEffect(visible) {
        if (visible) {
            analytics.track(PantrixUiEvent(component = "Menu", action = "open", testTag = tag, screen = screen))
        }
    }
    // The anchor stands in the overlay's place whichever way the menu is shown: it keeps its state from one to the
    // other.
    PantrixAnchoredOverlay(
        visible = visible && !inASheet,
        onDismissRequest = dismiss,
        side = side,
        alignment = alignment,
        gap = resolved.gap,
        margin = resolved.margin,
        dismissible = true,
        paneTitle = title,
        modifier = modifier.pantrixTestTag(tag).checkedAsAMenu(paint),
        anchor = anchor
    ) { scroll ->
        CompositionLocalProvider(LocalOpenMenu provides menu) {
            MenuPanel(resolved, paint, scroll, title, titleTrailing, content)
        }
    }
    PantrixSheet(
        visible = visible && inASheet,
        onDismissRequest = dismiss,
        title = title,
        modifier = modifier,
        // What the panel would be drawn on; the rows bring their own colours.
        colors = SheetColors(container = paint.container),
        tagKey = tagKey,
        paneTitle = null,
        component = "Menu",
        titleTrailing = titleTrailing.takeIf { title != null }
    ) {
        CompositionLocalProvider(LocalOpenMenu provides menu) {
            Column(Modifier.fillMaxWidth().walkedByTheKeyboard(), content = content)
        }
    }
}

/**
 * One action in a [PantrixMenu]: a label, an optional icon before it and an optional shortcut after it. Among rows
 * that each choose one thing, a language or an order, the one in effect is [selected], with a check at its end.
 *
 * Choosing it asks the menu to close, where it [closes] it, and then calls [onClick]. It is at least as tall as the
 * style's row and as Android's touch target, and its label is cut at one line where the panel is at its widest.
 *
 * @param text what the action does, in a word or two.
 * @param onClick called when the row is chosen, after the menu has been asked to close where the row [closes] it.
 * @param modifier applied to the row.
 * @param icon drawn before the label, at the style's icon size and in the label's colour. A picture of what the label
 *   says: a screen reader is told the label alone.
 * @param shortcut the keys that do the same thing, such as "Ctrl+K", after the label. It is shown and read out,
 *   never bound: binding the keys is the app's.
 * @param enabled whether the row can be chosen. One that cannot takes no press and no focus, and reports nothing.
 * @param destructive draws the label and the icon in the menu's destructive colour, for an action that deletes or
 *   cannot be undone.
 * @param selected whether the row is the choice in effect among rows that each choose one thing: a check stands at
 *   its end, in the label's colour, and a screen reader is told it is selected.
 * @param supportingText a second line under the label, smaller and in the shortcut's quieter colour: what the choice
 *   leads to, as a language's address under its name. The row grows to hold it, and a screen reader hears it after
 *   the label. It is cut at two lines.
 * @param supportingTextStyle the type [supportingText] is set in: the theme's `footnote` unless given. Its colour stays
 *   the row's, quieter than the label and the disabled colour on a row that cannot be chosen.
 * @param trailingText a word or two at the row's end, in the shortcut's quieter colour: what the choice gives, as the
 *   path a way of copying writes beside its name. Unlike a shortcut it is written in a sheet too, and a screen reader
 *   hears it after the label. It is set in [trailingTextStyle].
 * @param trailingTextStyle the type [trailingText] is set in: the theme's `footnote` unless given, the code's for a
 *   path.
 * @param leading what leads the row in place of [icon]: a mark of the app's own, as a workspace's logo or its
 *   initials on a tile. It is given the label's colour as its content colour, and is a picture to a screen reader as
 *   the icon is, unless it says something of its own.
 * @param trailing what stands after [trailingText] and before the shortcut and the check: a count on a badge, as the
 *   invitations waiting for the reader. It is given the shortcut's quieter colour as its content colour.
 * @param textStyle the type the label is set in: the style's (`MenuStyle.labelRole` and `labelWeight`) unless given,
 *   as a chosen workspace written heavier than the others. A colour in it writes the label of a row that can be
 *   chosen and is neither chosen nor destructive, as a quieter action under a list of choices; the row's own colour
 *   is kept otherwise, and for its icon and its check.
 * @param closes whether choosing the row asks the menu to close. A row that opens a part of the menu in its place,
 *   as the roles a member may be given under a "Change role" row with a way back, keeps it open: its [onClick]
 *   changes what the menu's content draws.
 * @param tagKey a locale-independent key for automation: the row's tag is `MenuItem_<tagKey>`, inside the tag of a
 *   menu that has a key of its own.
 */
@PantrixComponentPart(of = "Menu")
@Composable
public fun PantrixMenuItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    shortcut: String? = null,
    enabled: Boolean = true,
    destructive: Boolean = false,
    selected: Boolean = false,
    supportingText: String? = null,
    supportingTextStyle: TextStyle = PantrixTheme.typography.footnote,
    trailingText: String? = null,
    trailingTextStyle: TextStyle = PantrixTheme.typography.footnote,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    textStyle: TextStyle? = null,
    closes: Boolean = true,
    tagKey: String? = null
) {
    MenuRow(
        text = text,
        onClick = onClick,
        modifier = modifier,
        icon = icon,
        shortcut = shortcut,
        enabled = enabled,
        destructive = destructive,
        selected = selected,
        supportingText = supportingText,
        supportingTextStyle = supportingTextStyle,
        tagKey = tagKey,
        trailingText = trailingText,
        trailingTextStyle = trailingTextStyle,
        leading = leading,
        trailing = trailing,
        textStyle = textStyle,
        closes = closes
    )
}

/**
 * A row of a menu, as [PantrixMenuItem] draws it, and the two rows a menu of a component's own has besides: one that
 * does not close the menu when chosen ([closes] false), as a row that opens a part of the menu in its place, with
 * [trailingIcon] at its end; and one that says something and is not pressed ([onClick] null), as a status bar's text
 * that had no room in the bar. A row of a component's own may carry the tag it has outside the menu ([ownTag]): a
 * toolbar's action is the same action, by the same tag, in the bar and in its menu; and the name a screen reader calls
 * it in place of its words ([contentDescription]), the name it has outside.
 */
@Suppress("LongParameterList", "LongMethod", "CyclomaticComplexMethod") // PantrixMenuItem's own, and the two rows.
@Composable
internal fun MenuRow(
    text: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    shortcut: String? = null,
    enabled: Boolean = true,
    destructive: Boolean = false,
    selected: Boolean = false,
    supportingText: String? = null,
    supportingTextStyle: TextStyle = PantrixTheme.typography.footnote,
    tagKey: String? = null,
    closes: Boolean = true,
    trailingIcon: ImageVector? = null,
    ownTag: String? = null,
    contentDescription: String? = null,
    trailingText: String? = null,
    trailingTextStyle: TextStyle = PantrixTheme.typography.footnote,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    textStyle: TextStyle? = null
) {
    val menu = LocalOpenMenu.current
    // A row outside a menu is drawn as the theme draws a menu's, and has no menu to close.
    val style = menu?.style ?: PantrixTheme.style(MenuStyle)
    val inASheet = menu?.inASheet == true
    val paint = menu?.paint ?: (null as MenuColors?).orTheme()
    val platform = PantrixTheme.platform
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    val tag = rememberRowTag(menu, tagKey).let { ownTag ?: it }
    val source = remember { MutableInteractionSource() }
    val content = when {
        !enabled -> paint.disabled
        destructive -> paint.destructive
        selected -> paint.selectedContent
        else -> paint.content
    }
    val shape = if (style.itemShape == ShapeSpec.Unspecified) RectangleShape else style.itemShape.toShape()

    Row(
        modifier = modifier
            .pantrixTestTag(tag)
            .checkName("MenuItem", contentDescription ?: text)
            .then(if (selected) Modifier.semantics { this.selected = true } else Modifier)
            .thenIf(contentDescription != null) { semantics { this.contentDescription = contentDescription.orEmpty() } }
            .heightIn(min = max(style.itemHeight, platform.minTouchTarget))
            // The chosen row's fill, and its fill under a pointer and pressed, end at its corners.
            .thenIf(shape != RectangleShape) { clip(shape) }
            .thenIf(selected && paint.selectedContainer.isSpecified) { background(paint.selectedContainer) }
            // Inside the row: the rows may meet the panel's edges, and a ring around one would be cut by the panel.
            .then(
                if (onClick == null) {
                    // Words alone: nothing to press, and one thing for a screen reader to read.
                    Modifier.semantics(mergeDescendants = true) {}
                } else {
                    val ring = platform.focusRingWidth
                    Modifier
                        .focusRing(source, shape, focusRingWhereItStands(), ring, inset = true)
                        .underAPointer(source, content)
                        .clickable(
                            interactionSource = source,
                            indication = pantrixPressIndicationWithColor(content),
                            enabled = enabled,
                            role = Role.Button,
                            onClick = {
                                analytics.track(menuItemClick(tag, screen, destructive))
                                if (closes) menu?.close?.invoke()
                                onClick()
                            }
                        )
                }
            )
            // In a sheet the row reaches the sheet's edges, and what it says stands as far in as a sheet's content.
            .padding(horizontal = if (inASheet) PantrixTheme.spacing.lg else style.itemHorizontalPadding)
            // Two lines are given room over and under them, as one line is by the row's height.
            .padding(vertical = if (supportingText != null) PantrixTheme.spacing.xs else 0.dp),
        horizontalArrangement = Arrangement.spacedBy(style.iconGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leading != null) {
            ProvidePantrixContentColor(content) { leading() }
        } else if (icon != null) {
            PantrixIcon(imageVector = icon, contentDescription = null, size = style.iconSize.toDp(), tint = content)
        }
        // The label takes the room that is left, which makes the row as wide as the panel and puts a shortcut at
        // the row's end.
        RowLabel(
            text = text,
            color = textStyle?.color?.takeIf { it.isSpecified && enabled && !destructive && !selected } ?: content,
            style = textStyle ?: style.label(),
            supportingText = supportingText,
            supportingColor = if (enabled) paint.shortcut else paint.disabled,
            supportingStyle = supportingTextStyle
        )
        if (trailingText != null) {
            PantrixText(
                text = trailingText,
                style = trailingTextStyle,
                color = if (enabled) paint.shortcut else paint.disabled,
                maxLines = 1
            )
        }
        trailing?.let { end -> ProvidePantrixContentColor(if (enabled) paint.shortcut else paint.disabled) { end() } }
        // A sheet is a finger's: its rows have no keys to tell of.
        RowEnd(
            shortcut = shortcut?.takeUnless { inASheet },
            shortcutColor = if (enabled) paint.shortcut else paint.disabled,
            selected = selected && style.checksSelected != false,
            checkColor = content,
            iconSize = style.iconSize.toDp()
        )
        if (trailingIcon != null) {
            PantrixIcon(
                imageVector = trailingIcon,
                contentDescription = null,
                size = style.iconSize.toDp(),
                tint = content
            )
        }
    }
}

/** The event a press of a row reports: the row's [tag], the [screen] it is on and whether it is [destructive]. */
private fun menuItemClick(
    tag: String?,
    screen: String?,
    destructive: Boolean
): PantrixUiEvent = PantrixUiEvent(
    component = "MenuItem",
    action = "click",
    testTag = tag,
    screen = screen,
    props = mapOf("destructive" to destructive.toString())
)

/**
 * What stands at a row's end, after its label: the [shortcut] in [shortcutColor], and a check in [checkColor], at
 * [iconSize], where the row is [selected].
 */
@Composable
private fun RowEnd(
    shortcut: String?,
    shortcutColor: Color,
    selected: Boolean,
    checkColor: Color,
    iconSize: Dp
) {
    if (shortcut != null) {
        PantrixText(
            text = shortcut,
            style = PantrixTheme.typography.footnote,
            color = shortcutColor,
            maxLines = 1
        )
    }
    if (selected) {
        PantrixIcon(imageVector = PantrixIcons.Check, contentDescription = null, size = iconSize, tint = checkColor)
    }
}

/**
 * The menu itself, without the layer it is shown in: the panel, and in it the rows, which scroll by [scroll] where
 * they are taller than the panel may be. It is as wide as its widest row, between the style's two widths, and the
 * rows reach from one of its edges to the other, inside the hairline around it.
 */
@Composable
internal fun MenuPanel(
    style: MenuStyle,
    paint: MenuPaint,
    scroll: ScrollState = rememberScrollState(),
    title: String? = null,
    titleTrailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    PantrixSurface(
        modifier = Modifier.heightIn(max = style.maxHeight),
        color = paint.container,
        // A line between two groups of rows is given no colour by who puts it there: on a fill it takes the rows'.
        contentColor = paint.amongTheRows,
        shape = style.shape.toShape(),
        border = paint.border,
        elevation = if (style.shadow == ShadowSpec.Unspecified) style.elevation else 0.dp,
        shadow = style.shadow.toShadow()
    ) {
        Column(
            modifier = Modifier
                .walkedByTheKeyboard()
                .widthIn(min = style.minWidth, max = style.maxWidth)
                // The rows stand inside the hairline around the panel and not under it, which is drawn over what the
                // panel holds: a row's ring and its fill under a pointer end where the edge begins.
                .padding(
                    horizontal = Hairline + style.horizontalPadding.takeOrElse { 0.dp },
                    vertical = style.verticalPadding
                )
                // As wide as the widest row asks to be, and every row as wide as that.
                .width(IntrinsicSize.Max)
                .verticalScroll(scroll)
        ) {
            if (title != null) MenuTitle(title, titleTrailing, style, paint)
            content()
        }
    }
}

/**
 * The menu a row is in: what its rows are drawn with and named in, whether it is shown as a sheet, and how a row that
 * is chosen asks it to close.
 */
@Immutable
internal class OpenMenu(
    val style: MenuStyle,
    val paint: MenuPaint,
    val tag: String?,
    val tagKey: String?,
    val inASheet: Boolean,
    val close: () -> Unit
)

/** The menu the rows of the content are in, and null where no menu is around them. */
internal val LocalOpenMenu: ProvidableCompositionLocal<OpenMenu?> = staticCompositionLocalOf { null }

/**
 * A row's tag: named inside its menu's where both have a key, as a part of a control is, and by its own key or by
 * the place it was called from otherwise.
 */
@Composable
private fun rememberRowTag(
    menu: OpenMenu?,
    tagKey: String?
): String? = if (tagKey == null) {
    rememberPantrixTestTag("MenuItem", tagKey = null)
} else {
    rememberPartTestTag(control = menu?.tag, controlKey = menu?.tagKey, part = "MenuItem", key = tagKey)
}

/**
 * Has the keyboard walk the rows under this: an arrow down and an arrow up go to the next row and the previous one,
 * round from the last to the first, and Home and End to the first and the last. Android moves the focus for an arrow by
 * itself, and stops at the ends.
 *
 * A panel that a touch or a click opened shows no focus, and a key reaches nothing where nothing has the focus. So
 * while the keyboard is not in use the panel holds the focus itself, and the first of those keys brings the keyboard
 * into use on a row. In keyboard mode the panel is no stop: Tab finds the rows alone.
 *
 * However the focus first comes into the rows, it is on the row the walk starts from: the window of a panel that opens
 * out of touch mode gives its first row the focus by itself as it is first laid out, and not the chosen one.
 *
 * It is a menu's walk, and that of every list of rows in a panel: a select's options.
 *
 * @param start the row the walk starts from, where the rows have one: a select's chosen option. The focus goes there
 *   as it comes into the panel, and the first arrow after a touch or a click opened the panel moves on from there, as
 *   if that row had the focus all along. Null where the walk starts at the panel's ends, as a menu's does.
 */
internal fun Modifier.walkedByTheKeyboard(start: FocusRequester? = null): Modifier = composed {
    val inputMode = LocalInputModeManager.current
    val focusManager = LocalFocusManager.current
    val walk = remember(inputMode, focusManager) { RowWalk(inputMode, focusManager) }
    walk.start = start
    LaunchedEffect(walk) {
        // Not in keyboard mode: there the shell puts the focus on a row, once the rows are laid out.
        if (walk.holdsTheFocus) walk.panel.requestFocus()
    }
    LaunchedEffect(walk) {
        snapshotFlow { walk.focusInside }.first { it }
        if (!walk.panelHasTheFocus) walk.start?.requestFocus()
    }
    onKeyEvent { event -> event.type == KeyEventType.KeyDown && walk.on(event.key) }
        .focusRequester(walk.panel)
        .onFocusChanged {
            walk.panelHasTheFocus = it.isFocused
            walk.focusInside = it.hasFocus
        }
        .focusProperties {
            canFocus = walk.holdsTheFocus
            onEnter = { walk.comingIn(requestedFocusDirection) }
        }
        // The panel's own focus, whatever the scroll under it does about a focus of its own.
        .focusTarget()
}

/** How the keyboard walks a panel's rows: where the focus goes for a key, and when the panel itself may hold it. */
private class RowWalk(
    private val inputMode: InputModeManager,
    private val focusManager: FocusManager
) {
    val panel = FocusRequester()

    /** The row the walk starts from, or null where it starts at the panel's ends. */
    var start: FocusRequester? = null

    /** Whether the focus is on the panel itself and on none of its rows. */
    var panelHasTheFocus = false

    /** Whether the focus is on the panel or on one of its rows. */
    var focusInside by mutableStateOf(false)

    /** Set while the panel is entered anew, for Home and End. */
    private var entered = false

    /** Set while a key moves the focus: the move is the key's, and is sent nowhere else. */
    private var walking = false

    /** The panel holds the focus while the keyboard is not in use, and for the moment it is entered anew. */
    val holdsTheFocus: Boolean
        get() = entered || inputMode.inputMode != InputMode.Keyboard

    /** Moves the focus as [key] asks, and says whether the key was one that walks the rows. */
    fun on(key: Key): Boolean {
        val forward = when (key) {
            Key.DirectionDown, Key.MoveHome -> true
            Key.DirectionUp, Key.MoveEnd -> false
            else -> return false
        }
        // The keyboard has come into use: the row the key lands on shows its focus, and the panel holds it no more.
        inputMode.requestInputMode(InputMode.Keyboard)
        walking = true
        try {
            if (key == Key.MoveHome || key == Key.MoveEnd) {
                enter()
            } else if (panelHasTheFocus) {
                // No row has shown the focus yet: the arrow moves on from the row the walk starts at.
                start?.requestFocus()
            }
            // By the order of the rows, which goes round: forward from the panel is its first row, and back from it
            // its last. A row that is scrolled out of the panel is found as any other, and comes into view as it is
            // focused.
            focusManager.moveFocus(if (forward) FocusDirection.Next else FocusDirection.Previous)
        } finally {
            walking = false
        }
        return true
    }

    /**
     * The focus is coming to a row from outside the rows. Where it was sent into the panel, as a panel that opens is
     * sent it, or goes on from the panel itself, as at the first Tab after a touch opened it, it goes to the row the
     * walk starts at. A key of the walk's own goes where the key says, and so does a Tab that has come round from the
     * last row to the first: the rows were left by their end, and are come into by the other.
     */
    fun comingIn(direction: FocusDirection) {
        if (!walking && (direction == FocusDirection.Enter || panelHasTheFocus)) start?.requestFocus()
    }

    /** Puts the focus on the panel itself, from whichever row has it: where a panel that has just opened starts. */
    private fun enter() {
        entered = true
        panel.requestFocus()
        entered = false
    }
}

/**
 * The label of a row of choices, a menu's or a list's: on one line, in the room the row has left, in [style], a
 * control's label unless the row's style or its caller says another.
 *
 * A [supportingText] stands under it, in [supportingStyle] and [supportingColor], on two lines at the most.
 */
@Composable
internal fun RowScope.RowLabel(
    text: String,
    color: Color,
    style: TextStyle = PantrixTheme.typography.label,
    supportingText: String? = null,
    supportingColor: Color = Color.Unspecified,
    supportingStyle: TextStyle = PantrixTheme.typography.footnote
) {
    if (supportingText == null) {
        PantrixText(
            text = text,
            modifier = Modifier.weight(1f),
            style = style,
            color = color,
            maxLines = 1
        )
    } else {
        Column(modifier = Modifier.weight(1f)) {
            PantrixText(text = text, style = style, color = color, maxLines = 1)
            PantrixText(
                text = supportingText,
                style = supportingStyle,
                color = supportingColor,
                maxLines = SUPPORTING_LINES,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * A menu's [title], over its rows: their quieter colour and the footnote type, standing as far in as their words and
 * as tall as their text with the panel's room over it. It is read and not pressed: no stop for the keys.
 *
 * What [trailing] holds stands at the line's end, in the same type and colour, and takes its room before the title,
 * which is cut where the panel is at its widest.
 */
@Composable
private fun MenuTitle(
    title: String,
    trailing: (@Composable () -> Unit)?,
    style: MenuStyle,
    paint: MenuPaint
) {
    val type = PantrixTheme.typography.footnote
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = style.itemHorizontalPadding, vertical = style.verticalPadding),
        horizontalArrangement = Arrangement.spacedBy(style.iconGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixText(
            text = title,
            modifier = Modifier.weight(1f),
            style = type,
            color = paint.shortcut,
            maxLines = SUPPORTING_LINES,
            overflow = TextOverflow.Ellipsis
        )
        trailing?.let { end ->
            ProvidePantrixContentColor(paint.shortcut) { ProvidePantrixTextStyle(type, end) }
        }
    }
}

/** Tells the theme's diagnostics how a menu's rows read on its panel: its labels and its destructive rows. */
private fun Modifier.checkedAsAMenu(paint: MenuPaint): Modifier = checkContrast("Menu") {
    listOf(
        ContrastPair("content on container", paint.content, paint.container, ContrastNeed.Text),
        ContrastPair("destructive on container", paint.destructive, paint.container, ContrastNeed.Text)
    )
}

/** The hairline a surface draws along its edges, over what it holds. */
internal val Hairline = 1.dp

/** The most lines a row's supporting text takes before it is cut. */
private const val SUPPORTING_LINES = 2
