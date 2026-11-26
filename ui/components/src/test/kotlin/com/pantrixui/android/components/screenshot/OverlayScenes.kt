package com.pantrixui.android.components.screenshot

import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.card.CardColors
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.container.tab.PantrixTabs
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.checkbox.PantrixCheckbox
import com.pantrixui.android.components.elements.divider.PantrixDivider
import com.pantrixui.android.components.elements.filedrop.orTheme
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.link.PantrixLink
import com.pantrixui.android.components.elements.radiobutton.PantrixRadioGroup
import com.pantrixui.android.components.elements.radiobutton.RadioOption
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.TextFieldColors
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.inputs.textfield.orTheme
import com.pantrixui.android.components.navigation.sidebar.orTheme
import com.pantrixui.android.components.overlay.commandpalette.CommandPaletteColors
import com.pantrixui.android.components.overlay.commandpalette.CommandPaletteStyle
import com.pantrixui.android.components.overlay.commandpalette.CommandPanel
import com.pantrixui.android.components.overlay.commandpalette.PaletteLook
import com.pantrixui.android.components.overlay.commandpalette.PaletteWords
import com.pantrixui.android.components.overlay.commandpalette.PantrixCommand
import com.pantrixui.android.components.overlay.commandpalette.orTheme
import com.pantrixui.android.components.overlay.dialog.DialogCard
import com.pantrixui.android.components.overlay.dialog.DialogColors
import com.pantrixui.android.components.overlay.dialog.DialogStyle
import com.pantrixui.android.components.overlay.dialog.orTheme
import com.pantrixui.android.components.overlay.inspector.PantrixDiagnosticsInspector
import com.pantrixui.android.components.overlay.menu.LocalOpenMenu
import com.pantrixui.android.components.overlay.menu.MenuColors
import com.pantrixui.android.components.overlay.menu.MenuPanel
import com.pantrixui.android.components.overlay.menu.MenuStyle
import com.pantrixui.android.components.overlay.menu.OpenMenu
import com.pantrixui.android.components.overlay.menu.PantrixMenuItem
import com.pantrixui.android.components.overlay.menu.orTheme
import com.pantrixui.android.components.overlay.modal.ModalPointer
import com.pantrixui.android.components.overlay.multiselect.PantrixMultiSelect
import com.pantrixui.android.components.overlay.popover.PopoverColors
import com.pantrixui.android.components.overlay.popover.PopoverStyle
import com.pantrixui.android.components.overlay.popover.PopoverSurface
import com.pantrixui.android.components.overlay.popover.orTheme
import com.pantrixui.android.components.overlay.select.PantrixSelect
import com.pantrixui.android.components.overlay.select.SelectColors
import com.pantrixui.android.components.overlay.select.SelectKind
import com.pantrixui.android.components.overlay.select.SelectList
import com.pantrixui.android.components.overlay.select.SelectListSpec
import com.pantrixui.android.components.overlay.select.SelectOption
import com.pantrixui.android.components.overlay.select.SelectSearch
import com.pantrixui.android.components.overlay.select.SelectStyle
import com.pantrixui.android.components.overlay.select.orTheme
import com.pantrixui.android.components.overlay.sheet.SheetColors
import com.pantrixui.android.components.overlay.sheet.SheetEdge
import com.pantrixui.android.components.overlay.sheet.SheetStyle
import com.pantrixui.android.components.overlay.sheet.SheetSurface
import com.pantrixui.android.components.overlay.sheet.orTheme
import com.pantrixui.android.components.overlay.sheet.rememberSheetDragState
import com.pantrixui.android.components.overlay.sheet.sheetTraits
import com.pantrixui.android.components.overlay.snackbar.PantrixSnackbarHost
import com.pantrixui.android.components.overlay.snackbar.SnackbarTone
import com.pantrixui.android.components.overlay.snackbar.rememberPantrixSnackbarState
import com.pantrixui.android.components.overlay.tooltip.TooltipColors
import com.pantrixui.android.components.overlay.tooltip.TooltipLabel
import com.pantrixui.android.components.overlay.tooltip.TooltipStyle
import com.pantrixui.android.components.overlay.tooltip.orTheme
import com.pantrixui.android.foundation.diagnostics.PantrixCheck
import com.pantrixui.android.foundation.diagnostics.PantrixFinding
import com.pantrixui.android.foundation.diagnostics.PantrixFindings
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.keyboard.PantrixShortcut
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * A host for each tone, one under the other, each showing a snackbar with an action and a close button, where
 * Android puts it: at the bottom, in the middle.
 */
@Composable
internal fun SnackbarHostScene() {
    Column(modifier = Modifier.testTag(FRAME).width(FRAME_WIDTH).background(PantrixTheme.colors.background)) {
        SNACKBAR_TONES.forEach { (tone, message, action) ->
            val state = rememberPantrixSnackbarState()
            LaunchedEffect(state) { state.show(message = message, actionLabel = action, tone = tone) }
            Box(Modifier.fillMaxWidth().height(SNACKBAR_SLOT)) { PantrixSnackbarHost(state) }
        }
    }
}

/**
 * A dialog as it is drawn, without the window it is shown in: the card on the theme's scrim over the page. Once as a
 * question with a safe and a destructive action, as narrow as its text asks, and once with an icon over a centred
 * title, content of its own under the message, and three actions that take two lines.
 */
@Composable
internal fun DialogScene() {
    val style = PantrixTheme.style(DialogStyle)
    val colors = (null as DialogColors?).orTheme()
    Column(modifier = Modifier.testTag(FRAME).width(FRAME_WIDTH).background(PantrixTheme.colors.background)) {
        DialogOnScrim {
            DialogCard(
                title = "Delete this file?",
                message = "It is removed from every device.",
                icon = null,
                style = style,
                colors = colors,
                actions = {
                    PantrixButton(text = "Cancel", onClick = {}, variant = ButtonVariant.Text)
                    PantrixButton(text = "Delete", onClick = {}, variant = ButtonVariant.Destructive)
                },
                content = null
            )
        }
        DialogOnScrim {
            DialogCard(
                title = "Replace the file?",
                message = "A file named Report.pdf is here already.",
                icon = PantrixIcons.Warning,
                style = style,
                colors = colors,
                actions = {
                    PantrixButton(text = "Cancel", onClick = {}, variant = ButtonVariant.Text)
                    PantrixButton(text = "Keep both", onClick = {}, variant = ButtonVariant.Outline)
                    PantrixButton(text = "Replace", onClick = {})
                },
                content = { PantrixCheckbox(checked = true, onCheckedChange = {}, label = "Do this for every file") }
            )
        }
    }
}

/**
 * A command palette's panel as it is drawn, without the window it is shown in, on the theme's scrim: two groups under
 * their headings, the first command highlighted, one that cannot be run, the room of an icon kept for a command that
 * has none, the shortcuts in keycaps as Android writes them, and a command of no group parted from the group before it.
 */
@Composable
internal fun CommandPaletteScene() {
    val paint = (null as CommandPaletteColors?).orTheme()
    val look = PaletteLook(PantrixTheme.style(CommandPaletteStyle), paint, tag = null, tagKey = null)
    Column(modifier = Modifier.testTag(FRAME).width(FRAME_WIDTH).background(PantrixTheme.colors.background)) {
        DialogOnScrim {
            CommandPanel(
                commands = PALETTE_COMMANDS,
                words = PaletteWords(placeholder = null, emptyText = null),
                look = look,
                onRun = { _, _ -> },
                takesFocus = false
            )
        }
    }
}

/**
 * The app's own modal as it is drawn, without the window it is shown in: content of the app's own on the theme's
 * scrim over the page. Once near the top, the margin over it, as a search of the app's is, and once in the middle,
 * as a card of the app's is. The modal gives its content no fill: the content draws its own.
 */
@Composable
internal fun ModalScene() {
    Column(modifier = Modifier.testTag(FRAME).width(FRAME_WIDTH).background(PantrixTheme.colors.background)) {
        ModalOnScrim(Alignment.TopCenter) {
            PantrixSurface(shape = PantrixTheme.shapes.lg, elevation = PantrixTheme.elevation.lg) {
                Column(Modifier.padding(PantrixTheme.spacing.sm)) {
                    // Two rows of a list stand in for PantrixListItem, which comes with the data components.
                    ModalRow("Installation")
                    ModalRow("Themes")
                }
            }
        }
        ModalOnScrim(Alignment.Center) {
            PantrixSurface(shape = PantrixTheme.shapes.lg) {
                PantrixText(
                    text = "Accept the terms of use to go on.",
                    modifier = Modifier.padding(PantrixTheme.spacing.lg)
                )
            }
        }
    }
}

/** The theme's scrim over the page, and content of the app's own where [alignment] puts it, the margin round it. */
@Composable
private fun ModalOnScrim(
    alignment: Alignment,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(MODAL_ROOM)
            .background(PantrixTheme.colors.scrim)
            .padding(PantrixTheme.spacing.xl),
        contentAlignment = alignment
    ) {
        content()
    }
}

/** A row of the modal's list: a file's icon and its name, until PantrixListItem is written. */
@Composable
private fun ModalRow(name: String) {
    Row(
        modifier = Modifier.padding(PantrixTheme.spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixIcon(PantrixIcons.File, null)
        PantrixText(name)
    }
}

/** How tall the window a modal is drawn in is, in the modal's scene. */
private val MODAL_ROOM = 200.dp

/** The commands of a command palette's scene. */
private val PALETTE_COMMANDS = listOf(
    PantrixCommand(
        key = "new",
        label = "New file",
        group = "File",
        icon = PantrixIcons.Plus,
        shortcut = PantrixShortcut(Key.N, ctrl = true)
    ),
    PantrixCommand(key = "delete", label = "Delete", group = "File", enabled = false),
    PantrixCommand(
        key = "zoom",
        label = "Zoom in",
        group = "View",
        icon = PantrixIcons.ZoomIn,
        shortcut = PantrixShortcut(Key.Equals, ctrl = true)
    ),
    PantrixCommand(
        key = "search",
        label = "Search files",
        icon = PantrixIcons.Search,
        shortcut = PantrixShortcut(Key.F, ctrl = true, shift = true)
    )
)

/** The theme's scrim over the page, and a dialog's card in the middle of it with the room its shadow takes. */
@Composable
private fun DialogOnScrim(card: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(PantrixTheme.colors.scrim)
            .padding(PantrixTheme.spacing.lg),
        contentAlignment = Alignment.Center
    ) {
        card()
    }
}

/**
 * The three sheets, each on the theme's scrim where it lies in a window: one along the bottom edge, with its handle
 * over its title, a side sheet along the end edge, with its close button and the strip of scrim at its start, and an
 * app's menu along the start edge, square at its start and with the strip at its end.
 */
@Composable
internal fun SheetScene() {
    val style = PantrixTheme.style(SheetStyle)
    val colors = (null as SheetColors?).orTheme()
    val spacing = PantrixTheme.spacing
    Column(modifier = Modifier.testTag(FRAME).width(FRAME_WIDTH).background(PantrixTheme.colors.background)) {
        Box(
            modifier = Modifier.fillMaxWidth().background(PantrixTheme.colors.scrim).padding(top = spacing.xl),
            contentAlignment = Alignment.BottomCenter
        ) {
            SheetOnItsEdge(title = "Sort by", edge = SheetEdge.Bottom, style = style, colors = colors) {
                PantrixRadioGroup(
                    options = SHEET_OPTIONS,
                    selected = "name",
                    onSelect = {},
                    modifier = Modifier.padding(horizontal = spacing.lg)
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(SIDE_SHEET_HEIGHT)
                .background(PantrixTheme.colors.scrim)
                .padding(start = style.margin),
            contentAlignment = Alignment.CenterEnd
        ) {
            SheetOnItsEdge(title = "Report.pdf", edge = SheetEdge.End, style = style, colors = colors) {
                PantrixText(text = "PDF document, 2.4 MB", modifier = Modifier.padding(horizontal = spacing.lg))
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(SIDE_SHEET_HEIGHT)
                .background(PantrixTheme.colors.scrim)
                .padding(end = style.margin),
            contentAlignment = Alignment.CenterStart
        ) {
            SheetOnItsEdge(title = "Docs", edge = SheetEdge.Start, style = style, colors = colors) {
                PantrixText(text = "Installation", modifier = Modifier.padding(horizontal = spacing.lg))
            }
        }
    }
}

/** A sheet's surface as it lies along [edge], which a drag can move and a side sheet's button can close. */
@Composable
private fun SheetOnItsEdge(
    title: String,
    edge: SheetEdge,
    style: SheetStyle,
    colors: SheetColors,
    content: @Composable ColumnScope.() -> Unit
) {
    val drag = rememberSheetDragState(
        visible = true,
        edge = edge,
        pointer = remember { ModalPointer() },
        halfOpen = false,
        dismissible = true,
        overscrollMovesSheet = true,
        onDismiss = {}
    )
    SheetSurface(
        title = title,
        style = style,
        colors = colors,
        traits = sheetTraits(edge = edge, dismissible = true),
        drag = drag,
        onClose = if (edge == SheetEdge.Bottom) null else ({}),
        onScreenReaderDismiss = null,
        closeTag = null,
        content = content
    )
}

/**
 * A popover as it is drawn, without the layer it is shown in, under the control it belongs to and the style's gap
 * from it. Once on the page, with a title, a text and a link; and once with a text alone on a surface of its own
 * colour, where the hairline around it is what tells the two apart.
 */
@Composable
internal fun PopoverScene() {
    val style = PantrixTheme.style(PopoverStyle)
    val colors = (null as PopoverColors?).orTheme()
    val spacing = PantrixTheme.spacing
    Column(
        modifier = Modifier
            .testTag(FRAME)
            .width(FRAME_WIDTH)
            .background(PantrixTheme.colors.background)
            .padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(style.gap)
    ) {
        PantrixButton(text = "Details", onClick = {}, variant = ButtonVariant.Outline)
        PopoverSurface(title = "Delivery", style = style, colors = colors) {
            PantrixText(text = "Arrives on Tuesday between 9 and 12.")
            PantrixLink(text = "Track the parcel", onClick = {})
        }
        PantrixSurface(modifier = Modifier.padding(top = spacing.lg).fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(spacing.lg),
                verticalArrangement = Arrangement.spacedBy(style.gap)
            ) {
                PantrixIconButton(imageVector = PantrixIcons.Info, contentDescription = "The payment", onClick = {})
                PopoverSurface(title = null, style = style, colors = colors) {
                    PantrixText(text = "Paid on 3 October with the card ending in 4242.")
                }
            }
        }
    }
}

/**
 * A tooltip's label as it is drawn, without the layer it is shown in, over the control it names and the style's gap
 * from it. A short name over an icon button; a name too long for one line over the label it is the whole of, wrapped
 * at the style's widest; and a name on a surface, where the label's opposite tone tells it from what is under it.
 */
@Composable
internal fun TooltipScene() {
    val style = PantrixTheme.style(TooltipStyle)
    val colors = (null as TooltipColors?).orTheme()
    val spacing = PantrixTheme.spacing
    Column(
        modifier = Modifier
            .testTag(FRAME)
            .width(FRAME_WIDTH)
            .background(PantrixTheme.colors.background)
            .padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(style.gap)
    ) {
        TooltipLabel(text = "Refresh", style = style, colors = colors)
        PantrixIconButton(imageVector = PantrixIcons.Refresh, contentDescription = "Refresh", onClick = {})
        TooltipLabel(
            text = TOOLTIP_LONG_NAME,
            style = style,
            colors = colors,
            modifier = Modifier.padding(top = spacing.lg)
        )
        PantrixText(text = TOOLTIP_LONG_NAME, maxLines = 1)
        PantrixSurface(modifier = Modifier.padding(top = spacing.lg).fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(spacing.lg),
                verticalArrangement = Arrangement.spacedBy(style.gap)
            ) {
                TooltipLabel(text = "Search", style = style, colors = colors)
                PantrixIconButton(imageVector = PantrixIcons.Search, contentDescription = "Search", onClick = {})
            }
        }
    }
}

/**
 * A menu's panel as it is drawn, without the layer it is shown in, under the control that opens it and the style's
 * gap from it. Once on the page, as wide as its longest row: rows with an icon and a shortcut, one that cannot be
 * chosen and, under a divider, one that deletes. And once on a surface of its own colour, where the hairline around
 * it is what tells the two apart: labels alone, in a panel as narrow as the style lets one be.
 */
@Composable
internal fun MenuScene() {
    val style = PantrixTheme.style(MenuStyle)
    val paint = (null as MenuColors?).orTheme()
    val spacing = PantrixTheme.spacing
    Column(
        modifier = Modifier
            .testTag(FRAME)
            .width(FRAME_WIDTH)
            .background(PantrixTheme.colors.background)
            .padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(style.gap)
    ) {
        PantrixButton(text = "File", onClick = {}, variant = ButtonVariant.Outline)
        MenuPanel(style = style, paint = paint) {
            PantrixMenuItem(text = "Search", onClick = {}, icon = PantrixIcons.Search, shortcut = "Ctrl+F")
            PantrixMenuItem(text = "Refresh", onClick = {}, icon = PantrixIcons.Refresh, shortcut = "F5")
            PantrixMenuItem(
                text = "Share",
                onClick = {},
                icon = PantrixIcons.Upload,
                supportingText = "Anyone with the link can view"
            )
            PantrixMenuItem(text = "Move to a folder", onClick = {}, icon = PantrixIcons.Folder, enabled = false)
            PantrixDivider()
            PantrixMenuItem(text = "Delete", onClick = {}, icon = PantrixIcons.Close, destructive = true)
        }
        PantrixSurface(modifier = Modifier.padding(top = spacing.lg).fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(spacing.lg),
                verticalArrangement = Arrangement.spacedBy(style.gap)
            ) {
                PantrixIconButton(imageVector = PantrixIcons.MoreHorizontal, contentDescription = "More", onClick = {})
                MenuPanel(style = style, paint = paint) {
                    PantrixMenuItem(text = "Edit", onClick = {})
                    PantrixMenuItem(text = "Share", onClick = {})
                }
            }
        }
    }
}

/**
 * A select's field as it is while its list is closed: with nothing chosen, with a choice, in error, and disabled. And
 * its list as it is drawn, without the layer it is shown in, under the box it hangs from, the style's gap from it and
 * as wide: an icon in every row, the chosen row filled and ticked, and one row that cannot be chosen.
 */
@Composable
internal fun SelectScene() {
    val style = PantrixTheme.style(SelectStyle)
    val spacing = PantrixTheme.spacing
    Column(
        modifier = Modifier
            .testTag(FRAME)
            .width(FRAME_WIDTH)
            .background(PantrixTheme.colors.background)
            .padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.lg)
    ) {
        PantrixSelect(
            options = SELECT_PLANS,
            selected = null,
            onSelect = {},
            modifier = Modifier.fillMaxWidth(),
            label = "Plan",
            placeholder = "Choose a plan",
            supportingText = "You can change it later."
        )
        Column(verticalArrangement = Arrangement.spacedBy(style.gap)) {
            PantrixSelect(
                options = SELECT_FOLDERS,
                selected = "pictures",
                onSelect = {},
                modifier = Modifier.fillMaxWidth(),
                label = "Folder"
            )
            SelectList(spec = listSpec(SELECT_FOLDERS, chosen = setOf(1)), onPick = {})
        }
        PantrixSelect(
            options = SELECT_PLANS,
            selected = null,
            onSelect = {},
            modifier = Modifier.fillMaxWidth(),
            label = "Plan",
            placeholder = "Choose a plan",
            supportingText = "Choose a plan to go on.",
            error = true
        )
        PantrixSelect(
            options = SELECT_PLANS,
            selected = "team",
            onSelect = {},
            modifier = Modifier.fillMaxWidth(),
            enabled = false,
            label = "Plan"
        )
    }
}

/**
 * A multi select's field while nothing is ticked, where it shows its placeholder, with two options ticked, where it
 * shows their labels, and with a summary of its caller's in their place. And its list as it is drawn under its box:
 * a check box, an icon and a label in every row, two of them ticked and one that cannot be. Last, a list that is
 * searched: the field it is searched by over its rows, and a line between the two.
 */
@Composable
internal fun MultiSelectScene() {
    val style = PantrixTheme.style(SelectStyle)
    val spacing = PantrixTheme.spacing
    Column(
        modifier = Modifier
            .testTag(FRAME)
            .width(FRAME_WIDTH)
            .background(PantrixTheme.colors.background)
            .padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.lg)
    ) {
        PantrixMultiSelect(
            options = MULTI_PROJECTS,
            selected = emptySet(),
            onSelectionChange = {},
            modifier = Modifier.fillMaxWidth(),
            placeholder = "All projects (4)",
            contentDescription = "Projects"
        )
        Column(verticalArrangement = Arrangement.spacedBy(style.gap)) {
            PantrixMultiSelect(
                options = MULTI_PROJECTS,
                selected = setOf("compose", "swiftui"),
                onSelectionChange = {},
                modifier = Modifier.fillMaxWidth(),
                label = "Projects"
            )
            SelectList(spec = listSpec(MULTI_PROJECTS, chosen = setOf(0, 2), several = true), onPick = {})
        }
        PantrixMultiSelect(
            options = MULTI_PROJECTS,
            selected = setOf("compose", "android", "swiftui"),
            onSelectionChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = "Projects",
            supportingText = "The lists below show these alone.",
            valueText = "3 projects"
        )
        // The search field is refused the focus here, so that the picture has no caret in it whatever the list does as
        // it opens.
        Box(modifier = Modifier.focusProperties { onEnter = { cancelFocusChange() } }.focusGroup()) {
            SelectList(
                spec = listSpec(MULTI_LANGUAGES, chosen = setOf(1), several = true, searchWords = "Search a language"),
                onPick = {}
            )
        }
    }
}

/**
 * What draws a line or an edge, each on a fill that is no ground of the theme's: a menu in the brand's colour with a
 * line between its groups, a list with the field it is searched by on a role's soft fill, a popover on another with a
 * line in it, and an outlined card on a third that holds a row of tabs and a divider with a label. Every line and
 * edge is a share of what is written on its fill, and none is the theme's own.
 */
@Composable
internal fun LinesOnAFillScene() {
    val colors = PantrixTheme.colors
    val menu = PantrixTheme.style(MenuStyle)
    val brand = MenuColors(container = colors.primary.color).orTheme()
    PageFrame {
        // A row is drawn in its menu's colours, which the menu tells it of: here the panel stands without its menu.
        val open = OpenMenu(menu, brand, tag = null, tagKey = null, inASheet = false, close = {})
        CompositionLocalProvider(LocalOpenMenu provides open) {
            MenuPanel(style = menu, paint = brand) {
                PantrixMenuItem(text = "Search", onClick = {}, icon = PantrixIcons.Search, shortcut = "Ctrl+F")
                PantrixDivider()
                PantrixMenuItem(text = "Move to a folder", onClick = {}, icon = PantrixIcons.Folder, enabled = false)
            }
        }
        // The search field is refused the focus here, so that the picture has no caret in it whatever the list does as
        // it opens.
        Box(modifier = Modifier.focusProperties { onEnter = { cancelFocusChange() } }.focusGroup()) {
            SelectList(
                spec = listSpec(
                    options = MULTI_LANGUAGES.take(2),
                    chosen = emptySet(),
                    searchWords = "Search a language",
                    colors = SelectColors(container = colors.info.container)
                ),
                onPick = {}
            )
        }
        PopoverSurface(
            title = "Delivery",
            style = PantrixTheme.style(PopoverStyle),
            colors = PopoverColors(container = colors.warning.container).orTheme()
        ) {
            PantrixText(text = "Arrives on Tuesday between 9 and 12.")
            PantrixDivider()
            PantrixText(text = "Paid with the card ending in 4242.")
        }
        PantrixCard(variant = CardVariant.Outlined, colors = CardColors(container = colors.success.container)) {
            PantrixTabs(tabs = TABS_VIEWS, selectedIndex = 0, onSelect = {})
            PantrixText(text = "Three projects were opened this week.")
            PantrixDivider(label = "Or")
            PantrixText(text = "Nothing was closed.")
        }
    }
}

/**
 * What a list is told where it is drawn by itself: [options] with those at the places in [chosen] chosen, in the
 * theme's style, and in the theme's colours unless [colors] are given. A list of [several] has a check box in every
 * row, and one with [searchWords] the field it is searched by.
 */
@Composable
private fun <T> listSpec(
    options: List<SelectOption<T>>,
    chosen: Set<Int>,
    several: Boolean = false,
    searchWords: String? = null,
    colors: SelectColors? = null
): SelectListSpec<T> = SelectListSpec(
    kind = SelectKind(if (several) "MultiSelect" else "Select", several, searchWords != null, searchWords),
    options = options,
    chosen = chosen,
    style = PantrixTheme.style(SelectStyle),
    paint = colors.orTheme(),
    tag = null,
    tagKey = null,
    search = searchWords?.let { words ->
        SelectSearch(words, PantrixTheme.style(TextFieldStyle), (null as TextFieldColors?).orTheme())
    }
)

/** The window a side sheet is as tall as, in the sheets' scene. */
private val SIDE_SHEET_HEIGHT = 200.dp

/** The options of the sheets' scene. */
private val SHEET_OPTIONS = listOf(
    RadioOption(value = "name", label = "Name"),
    RadioOption(value = "date", label = "Date modified"),
    RadioOption(value = "size", label = "Size")
)

/** Room for a snackbar whose message takes two lines, and its margin above and below. */
private val SNACKBAR_SLOT = 104.dp

private val SELECT_PLANS = listOf(
    SelectOption(value = "free", label = "Free"),
    SelectOption(value = "pro", label = "Pro"),
    SelectOption(value = "team", label = "Team")
)

/** Folders with an icon each, of which the last cannot be chosen. */
private val SELECT_FOLDERS = listOf(
    SelectOption(value = "documents", label = "Documents", icon = PantrixIcons.Folder),
    SelectOption(value = "pictures", label = "Pictures", icon = PantrixIcons.Star),
    SelectOption(value = "archive", label = "Archive", icon = PantrixIcons.Inbox, enabled = false)
)

/** Few enough to stand in a list with its search field without scrolling. */
private val MULTI_LANGUAGES = listOf("Kotlin", "Swift", "Dart").map { name ->
    SelectOption(value = name.lowercase(), label = name)
}

/** Four projects with a folder each, of which the last cannot be ticked. */
private val MULTI_PROJECTS = listOf(
    SelectOption(value = "compose", label = "Rorty Compose Android", icon = PantrixIcons.Folder),
    SelectOption(value = "android", label = "Rorty Android", icon = PantrixIcons.Folder),
    SelectOption(value = "swiftui", label = "Rorty SwiftUI iOS", icon = PantrixIcons.Folder),
    SelectOption(value = "uikit", label = "Rorty UIKIT iOS", icon = PantrixIcons.Folder, enabled = false)
)

/** A tone, a message it fits and an action. */
private val SNACKBAR_TONES = listOf(
    Triple(SnackbarTone.Neutral, "Conversation archived", "Undo"),
    Triple(SnackbarTone.Primary, "A new version is ready", "Update"),
    Triple(SnackbarTone.Info, "Syncing pauses on mobile data", "Settings"),
    Triple(SnackbarTone.Success, "Changes saved", "View"),
    Triple(SnackbarTone.Warning, "Storage is almost full", "Manage"),
    Triple(SnackbarTone.Danger, "The upload failed", "Retry")
)

/** A file's name too long for a line of the frame: what a tooltip shows in full over a label that is cut. */
private const val TOOLTIP_LONG_NAME = "Quarterly report for the northern region, second draft with the notes.pdf"

/**
 * A diagnostics inspector over a screen with two findings: its button with their number, at the end of the screen's
 * bottom, where it is put unless told otherwise.
 */
@Composable
internal fun DiagnosticsInspectorScene() {
    ScreenshotFrame {
        val findings = remember { PantrixFindings().apply { INSPECTOR_FINDINGS.forEach(::report) } }
        PantrixDiagnosticsInspector(findings, modifier = Modifier.fillMaxWidth().height(INSPECTOR_HEIGHT)) {
            PantrixCard(modifier = Modifier.fillMaxSize(), variant = CardVariant.Outlined) {
                PantrixText(text = "Orders", style = PantrixTheme.typography.headline)
                PantrixText(text = "Three orders wait to be sent.")
            }
        }
    }
}

private val INSPECTOR_HEIGHT = 160.dp

private val INSPECTOR_FINDINGS = listOf(
    PantrixFinding(PantrixCheck.LowContrast, "Button", "Button_send", null, "The content of Button reads at 2.10:1."),
    PantrixFinding(PantrixCheck.MissingName, "IconButton", "IconButton_more", null, "IconButton has a blank name.")
)
