package com.pantrixui.android.components.screenshot

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.painter.BrushPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.accordion.AccordionColors
import com.pantrixui.android.components.container.accordion.AccordionSection
import com.pantrixui.android.components.container.accordion.AccordionVariant
import com.pantrixui.android.components.container.accordion.PantrixAccordion
import com.pantrixui.android.components.container.alert.AlertTone
import com.pantrixui.android.components.container.alert.AlertVariant
import com.pantrixui.android.components.container.alert.PantrixAlert
import com.pantrixui.android.components.container.card.CardVariant
import com.pantrixui.android.components.container.card.PantrixCard
import com.pantrixui.android.components.container.card.PantrixCardSkeleton
import com.pantrixui.android.components.container.emptystate.PantrixEmptyState
import com.pantrixui.android.components.container.listdetail.ListDetailScaffoldStyle
import com.pantrixui.android.components.container.listdetail.ListDetailState
import com.pantrixui.android.components.container.listdetail.PantrixListDetailScaffold
import com.pantrixui.android.components.container.page.PageAction
import com.pantrixui.android.components.container.page.PantrixPageScaffold
import com.pantrixui.android.components.container.scaffold.PantrixScaffold
import com.pantrixui.android.components.container.scaffold.ScaffoldNavigationPlacement
import com.pantrixui.android.components.container.showcase.PantrixShowcaseScaffold
import com.pantrixui.android.components.container.showcase.ShowcaseScaffoldStyle
import com.pantrixui.android.components.container.statusbar.PantrixStatusBar
import com.pantrixui.android.components.container.supportingpane.PantrixSupportingPaneScaffold
import com.pantrixui.android.components.container.supportingpane.SupportingPanePresentation
import com.pantrixui.android.components.container.supportingpane.SupportingPaneScaffoldStyle
import com.pantrixui.android.components.container.supportingpane.SupportingPaneState
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.container.tab.PantrixTabs
import com.pantrixui.android.components.container.tab.TabBadge
import com.pantrixui.android.components.container.tab.TabIndicator
import com.pantrixui.android.components.container.tab.TabItem
import com.pantrixui.android.components.container.tab.TabsStyle
import com.pantrixui.android.components.container.tabletop.PantrixTabletopLayout
import com.pantrixui.android.components.container.tabletop.TabletopControls
import com.pantrixui.android.components.container.toolbar.PantrixToolbar
import com.pantrixui.android.components.container.toolbar.ToolbarItem
import com.pantrixui.android.components.container.toolbar.ToolbarMenuItem
import com.pantrixui.android.components.container.topbar.PantrixBackButton
import com.pantrixui.android.components.container.topbar.PantrixTopBar
import com.pantrixui.android.components.container.topbar.PantrixTopBarState
import com.pantrixui.android.components.container.topbar.TopBarColors
import com.pantrixui.android.components.container.topbar.TopBarStyle
import com.pantrixui.android.components.container.topbar.TopBarTitleAlignment
import com.pantrixui.android.components.container.twopane.PaneSize
import com.pantrixui.android.components.container.twopane.PantrixTwoPane
import com.pantrixui.android.components.container.twopane.TwoPaneOrientation
import com.pantrixui.android.components.elements.badge.BadgeTone
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.button.buttonColors
import com.pantrixui.android.components.elements.divider.PantrixDivider
import com.pantrixui.android.components.elements.divider.PantrixVerticalDivider
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.image.PantrixImage
import com.pantrixui.android.components.elements.link.PantrixLink
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.overlay.snackbar.rememberPantrixSnackbarState
import com.pantrixui.android.foundation.adaptive.FoldOrientation
import com.pantrixui.android.foundation.adaptive.PantrixBreakpoints
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindowFrame
import com.pantrixui.android.foundation.adaptive.WindowFold
import com.pantrixui.android.foundation.adaptive.WindowPosture
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Two panes four ways: sharing the room half and half, the first as wide as its own size, one above the other, and in
 * a window held like a book, meeting at its fold with the strip it keeps clear between them.
 */
@Composable
internal fun TwoPaneScene() {
    ScreenshotFrame {
        val gap = PantrixTheme.spacing.sm
        val row = Modifier.fillMaxWidth().height(TWO_PANE_HEIGHT)
        PantrixTwoPane(first = { Pane("Half") }, second = { Pane("Half") }, modifier = row, gap = gap)
        PantrixTwoPane(
            first = { Pane("96dp") },
            second = { Pane("The rest") },
            modifier = row,
            firstSize = PaneSize.Fixed(96.dp),
            gap = gap
        )
        PantrixTwoPane(
            first = { Pane("Above") },
            second = { Pane("Below") },
            modifier = Modifier.fillMaxWidth().height(TWO_PANE_HEIGHT * 2),
            orientation = TwoPaneOrientation.Stacked,
            firstSize = PaneSize.Fraction(TWO_PANE_ABOVE),
            gap = gap
        )
        val density = LocalDensity.current
        val book = remember(density) { foldedInHalf(density) }
        PantrixWindowFrame(book, Modifier.fillMaxWidth()) {
            PantrixTwoPane(first = { Pane("Left") }, second = { Pane("Right") }, modifier = row, gap = gap)
        }
    }
}

/**
 * A list and its detail, as the scaffold lays them out in rooms of six kinds: one pane with the list, one pane with
 * the detail in its place, two panes with the handle between them, three with the extra pane at the end, two with the
 * extra pane in the scaffold's side sheet over the detail, and two that meet at a fold. The rooms are narrow, and
 * classed by bounds of their own to have two and three panes in them.
 */
@Composable
internal fun ListDetailScaffoldScene() {
    ScreenshotFrame {
        val style = ListDetailScaffoldStyle(
            listWidth = 112.dp,
            minListWidth = 64.dp,
            minDetailWidth = 64.dp,
            extraWidth = 88.dp,
            gap = PantrixTheme.spacing.sm
        )
        val room = Modifier.fillMaxWidth().height(LIST_DETAIL_HEIGHT)
        ListDetail(state = remember { ListDetailState() }, modifier = room, style = style)
        ListDetail(state = remember { ListDetailState(initialSelectedKey = "a") }, modifier = room, style = style)
        PantrixWindowFrame(narrowRoom(LIST_DETAIL_EXPANDED), Modifier.fillMaxWidth()) {
            val opened = remember { ListDetailState(initialSelectedKey = "a") }
            ListDetail(state = opened, modifier = room, style = style, resizable = true)
        }
        PantrixWindowFrame(narrowRoom(LIST_DETAIL_LARGE), Modifier.fillMaxWidth()) {
            val opened = remember { ListDetailState(initialSelectedKey = "a").apply { showExtra() } }
            ListDetail(state = opened, modifier = room, style = style, withExtra = true)
        }
        PantrixWindowFrame(narrowRoom(LIST_DETAIL_EXPANDED), Modifier.fillMaxWidth()) {
            val opened = remember { ListDetailState(initialSelectedKey = "a").apply { showExtra() } }
            ListDetail(
                state = opened,
                modifier = Modifier.fillMaxWidth().height(LIST_DETAIL_SHEET_HEIGHT),
                style = style.merge(ListDetailScaffoldStyle(extraWidth = LIST_DETAIL_SHEET_WIDTH)),
                withExtra = true,
                extraTitle = "History"
            )
        }
        val density = LocalDensity.current
        val book = remember(density) { foldedInHalf(density) }
        PantrixWindowFrame(book, Modifier.fillMaxWidth()) {
            val opened = remember { ListDetailState(initialSelectedKey = "a") }
            ListDetail(state = opened, modifier = room, style = style, resizable = true)
        }
    }
}

/** A scaffold of [ListDetailScaffoldScene] whose panes are outlined surfaces named after what they are. */
@Composable
private fun ListDetail(
    state: ListDetailState,
    modifier: Modifier,
    style: ListDetailScaffoldStyle,
    resizable: Boolean = false,
    withExtra: Boolean = false,
    extraTitle: String? = null
) {
    PantrixListDetailScaffold(
        state = state,
        list = { Pane("List") },
        detail = { key -> Pane("Detail $key") },
        modifier = modifier,
        emptyDetail = { Pane("Nothing open") },
        extra = if (withExtra) ({ Pane("Extra") }) else null,
        extraTitle = extraTitle,
        resizable = resizable,
        style = style
    )
}

/**
 * Main content and its supporting pane, as the scaffold lays them out in rooms of six kinds: beside each other with
 * the handle between them, in a sheet from the bottom of a Compact room, in a sheet from the end of a Medium one, in
 * the main content's place, and on each side of a fold, held like a book and laid on a table. The rooms are narrow,
 * and classed by bounds of their own to have two panes in them.
 */
@Composable
internal fun SupportingPaneScaffoldScene() {
    ScreenshotFrame {
        val style = SupportingPaneScaffoldStyle(
            supportingWidth = 112.dp,
            minSupportingWidth = 64.dp,
            minMainWidth = 64.dp,
            gap = PantrixTheme.spacing.sm
        )
        val room = Modifier.fillMaxWidth().height(LIST_DETAIL_HEIGHT)
        val sheet = Modifier.fillMaxWidth().height(SUPPORTING_SHEET_HEIGHT)
        PantrixWindowFrame(narrowRoom(LIST_DETAIL_EXPANDED), Modifier.fillMaxWidth()) {
            Supporting(state = remember { SupportingPaneState() }, modifier = room, style = style, resizable = true)
        }
        Supporting(state = rememberOpenOver(), modifier = sheet, style = style, title = "Comments")
        PantrixWindowFrame(narrowRoom(SUPPORTING_MEDIUM_EXPANDED), Modifier.fillMaxWidth()) {
            Supporting(
                state = rememberOpenOver(),
                modifier = sheet,
                style = style.merge(SupportingPaneScaffoldStyle(supportingWidth = LIST_DETAIL_SHEET_WIDTH)),
                title = "Comments"
            )
        }
        Supporting(
            state = rememberOpenOver(),
            modifier = room,
            style = style,
            presentation = SupportingPanePresentation.Pane
        )
        val density = LocalDensity.current
        val book = remember(density) { foldedInHalf(density) }
        PantrixWindowFrame(book, Modifier.fillMaxWidth()) {
            Supporting(state = remember { SupportingPaneState() }, modifier = room, style = style, resizable = true)
        }
        val table = remember(density) { foldedAcross(density) }
        PantrixWindowFrame(table, Modifier.fillMaxWidth()) {
            Supporting(
                state = remember { SupportingPaneState() },
                modifier = Modifier.fillMaxWidth().height(SUPPORTING_TABLE_HEIGHT),
                style = style
            )
        }
    }
}

/** A supporting pane state shown before its scaffold is laid out: over the main content where there is no room. */
@Composable
private fun rememberOpenOver(): SupportingPaneState = remember { SupportingPaneState().apply { show() } }

/** A scaffold of [SupportingPaneScaffoldScene] whose panes are outlined surfaces named after what they are. */
@Composable
private fun Supporting(
    state: SupportingPaneState,
    modifier: Modifier,
    style: SupportingPaneScaffoldStyle,
    resizable: Boolean = false,
    presentation: SupportingPanePresentation = SupportingPanePresentation.Sheet,
    title: String? = null
) {
    PantrixSupportingPaneScaffold(
        state = state,
        main = { Pane("Main") },
        supporting = { Pane("Supporting") },
        modifier = modifier,
        supportingTitle = title,
        presentation = presentation,
        resizable = resizable,
        style = style
    )
}

/**
 * A window as wide as the scene's room and [SUPPORTING_TABLE_HEIGHT] tall, laid on a table: its fold across the middle
 * with 20dp kept clear above and below it.
 */
private fun foldedAcross(density: Density): PantrixWindow = with(density) {
    val width = TWO_PANE_ROOM.toPx()
    val height = SUPPORTING_TABLE_HEIGHT.toPx()
    val clear = TWO_PANE_CLEAR.toPx()
    val fold = WindowFold(
        // The strip the panes keep clear of is the fold's bounds on Android.
        bounds = Rect(0f, height / 2 - clear, width, height / 2 + clear),
        orientation = FoldOrientation.Horizontal,
        isHalfOpened = true,
        isSeparating = true,
        isOccluding = false
    )
    PantrixWindow(DpSize(TWO_PANE_ROOM, SUPPORTING_TABLE_HEIGHT), posture = WindowPosture(listOf(fold)))
}

/**
 * Content and its controls, as the layout lays them out in four rooms: flat with the controls below the content and
 * with them over it, on each side of a fold laid on a table, and at each side of a fold held like a book.
 */
@Composable
internal fun TabletopLayoutScene() {
    ScreenshotFrame {
        val room = Modifier.fillMaxWidth().height(LIST_DETAIL_HEIGHT * 2)
        Tabletop(modifier = room)
        Tabletop(modifier = room, flatControls = TabletopControls.Overlay)
        val density = LocalDensity.current
        val table = remember(density) { foldedAcross(density) }
        PantrixWindowFrame(table, Modifier.fillMaxWidth()) {
            Tabletop(modifier = Modifier.fillMaxWidth().height(SUPPORTING_TABLE_HEIGHT))
        }
        val book = remember(density) { foldedInHalf(density) }
        PantrixWindowFrame(book, Modifier.fillMaxWidth()) {
            Tabletop(modifier = Modifier.fillMaxWidth().height(TWO_PANE_HEIGHT))
        }
    }
}

/** A layout of [TabletopLayoutScene]: an outlined content and a strip of controls, each named after what it is. */
@Composable
private fun Tabletop(
    modifier: Modifier,
    flatControls: TabletopControls = TabletopControls.Below
) {
    PantrixTabletopLayout(
        content = { Pane("Content") },
        controls = {
            PantrixSurface(
                modifier = Modifier.fillMaxWidth().heightIn(min = TABLETOP_CONTROLS_HEIGHT),
                color = PantrixTheme.colors.primary.container,
                border = PantrixTheme.colors.border
            ) {
                PantrixText(text = "Controls", modifier = Modifier.align(Alignment.Center))
            }
        },
        modifier = modifier,
        flatControls = flatControls
    )
}

/** A window as wide as the scene's room, whose rooms are Expanded from [expanded] on and Large from half more. */
private fun narrowRoom(expanded: Dp): PantrixWindow = PantrixWindow(
    size = DpSize(TWO_PANE_ROOM, LIST_DETAIL_HEIGHT),
    breakpoints = PantrixBreakpoints(
        medium = expanded / 2,
        expanded = expanded,
        large = expanded * 1.5f,
        extraLarge = expanded * 2
    )
)

/**
 * Two panes with the handle between them that makes the first larger and smaller: beside each other, its bar upright
 * in the gap, and one above the other, lying across it.
 */
@Composable
internal fun TwoPaneHandleScene() {
    ScreenshotFrame {
        val gap = PantrixTheme.spacing.md
        PantrixTwoPane(
            first = { Pane("Start") },
            second = { Pane("End") },
            modifier = Modifier.fillMaxWidth().height(TWO_PANE_HEIGHT),
            gap = gap,
            onFirstSizeChange = {}
        )
        PantrixTwoPane(
            first = { Pane("Text") },
            second = { Pane("Tree") },
            modifier = Modifier.fillMaxWidth().height(TWO_PANE_HEIGHT * 2),
            orientation = TwoPaneOrientation.Stacked,
            firstSize = PaneSize.Fraction(TWO_PANE_ABOVE),
            gap = gap,
            onFirstSizeChange = {}
        )
    }
}

/** One pane of [TwoPaneScene]: an outlined surface with its name in the middle. */
@Composable
private fun Pane(name: String) {
    PantrixSurface(modifier = Modifier.fillMaxSize(), border = PantrixTheme.colors.border) {
        PantrixText(text = name, modifier = Modifier.align(Alignment.Center))
    }
}

/** A window as wide as the scene's room, held like a book, its fold in the middle with 20dp kept clear on each side. */
private fun foldedInHalf(density: Density): PantrixWindow = with(density) {
    val width = TWO_PANE_ROOM.toPx()
    val height = TWO_PANE_HEIGHT.toPx()
    val clear = TWO_PANE_CLEAR.toPx()
    val fold = WindowFold(
        // The strip the panes keep clear of is the fold's bounds on Android.
        bounds = Rect(width / 2 - clear, 0f, width / 2 + clear, height),
        orientation = FoldOrientation.Vertical,
        isHalfOpened = true,
        isSeparating = true,
        isOccluding = false
    )
    PantrixWindow(DpSize(TWO_PANE_ROOM, TWO_PANE_HEIGHT), posture = WindowPosture(listOf(fold)))
}

/**
 * A phone's screen: a top bar and the navigation along the bottom, their surfaces reaching behind a status bar and a
 * system navigation bar that are drawn in as insets; a list between them; and a snackbar where Android puts it,
 * clear of both bars.
 */
@Composable
internal fun ScaffoldScene() {
    InboxScaffold(width = FRAME_WIDTH, height = PHONE_HEIGHT, windowInsets = PHONE_SYSTEM_BARS)
}

/**
 * A window wide enough for the same navigation to run along the start edge, with the top bar and the snackbar beside
 * it. It has no insets, as a window in a desktop mode may have none.
 */
@Composable
internal fun ScaffoldWideScene() {
    InboxScaffold(width = WIDE_WIDTH, height = WIDE_HEIGHT, windowInsets = WindowInsets(0, 0, 0, 0))
}

/**
 * A document's toolbar of small buttons, as wide as the frame: a menu's button, a line, a filled button, two buttons
 * with an icon, drawn as their icons for the room, one of them disabled, and a copy button at its end; narrower, the
 * same with the lowest folded into its "…" menu; and narrower still, with only the copy button left.
 */
@Composable
internal fun ToolbarScene() {
    ScreenshotFrame {
        for (width in listOf(Dp.Unspecified, 220.dp, 110.dp)) {
            PantrixToolbar(
                start = TOOLBAR_ITEMS,
                end = TOOLBAR_END,
                modifier = if (width == Dp.Unspecified) Modifier.fillMaxWidth() else Modifier.width(width),
                buttonSize = ButtonSize.Small
            )
        }
    }
}

/**
 * A document's status bar as wide as the frame: a tag, a selected button with its size, its lines, and the caret at
 * its end, the text's layout folded into the "…" menu; and a narrower one, which folds its end too.
 */
@Composable
internal fun StatusBarScene() {
    ScreenshotFrame {
        StatusBarSample(Modifier.fillMaxWidth())
        StatusBarSample(Modifier.width(220.dp))
    }
}

@Composable
private fun StatusBarSample(modifier: Modifier) {
    PantrixStatusBar(
        start = {
            // A text in the success colour stands in for PantrixTag, which comes with the data components.
            item(key = "valid", label = "Valid", priority = 3) {
                PantrixText(text = "Valid", color = PantrixTheme.colors.success.color)
            }
            button(key = "size", text = "742 B", onClick = {}, selected = true, priority = 2)
            button(key = "lines", text = "41 lines", onClick = {}, priority = 2)
        },
        end = {
            text(key = "caret", text = "Ln 12, Col 4", priority = 1)
            text(key = "layout", text = "UTF-8 · LF")
        },
        modifier = modifier
    )
}

/**
 * A page of an app's admin in a phone's shell: its bar with a back button, its title, its subtitle and two actions as
 * icons, the third one in the "…" menu; tabs that stay under the bar; a line of what the page is for, and a few
 * orders under it. The shell's bottom bar is under the page, and the system's bars around both.
 */
@Composable
internal fun PageScaffoldScene() {
    Box(Modifier.testTag(FRAME).size(FRAME_WIDTH, PHONE_HEIGHT)) {
        PantrixScaffold(bottomBar = { insets -> InboxBottomBar(insets) }, windowInsets = PHONE_SYSTEM_BARS) {
            PantrixPageScaffold(
                title = "Orders",
                subtitle = "12 open",
                onBack = {},
                actions = listOf(
                    PageAction(key = "new", label = "New order", icon = PantrixIcons.Plus, primary = true),
                    PageAction(key = "export", label = "Export", icon = PantrixIcons.Download),
                    PageAction(key = "archive", label = "Archive")
                ),
                header = { PantrixText("Orders of the last 30 days", color = PantrixTheme.colors.textSecondary) },
                stickyHeader = {
                    PantrixTabs(
                        tabs = listOf(TabItem("All"), TabItem("Open"), TabItem("Shipped")),
                        selectedIndex = 0,
                        onSelect = {}
                    )
                },
                tagKey = "orders"
            ) {
                repeat(ORDER_ROWS) { index ->
                    PantrixCard(modifier = Modifier.fillMaxWidth().padding(top = PantrixTheme.spacing.sm)) {
                        PantrixText(
                            text = "Order #${FIRST_ORDER + index}",
                            modifier = Modifier.padding(PantrixTheme.spacing.lg)
                        )
                    }
                }
            }
        }
    }
}

/**
 * A sign-in screen in two rooms: one its own bounds class as Expanded, the showcase beside the form, a quote and a
 * figure on the brand's fill; and a Compact one, the form alone between its bars, each parted from it by a line: the
 * name the showcase carried at the top bar's start, and a line of copyright in the bottom bar.
 */
@Composable
internal fun ShowcaseScaffoldScene() {
    Column(Modifier.testTag(FRAME).width(FRAME_WIDTH).background(PantrixTheme.colors.background)) {
        PantrixWindowFrame(SHOWCASE_WIDE_ROOM, Modifier.size(FRAME_WIDTH, SHOWCASE_ROOM_HEIGHT)) { SignInScreen() }
        PantrixWindowFrame(SHOWCASE_NARROW_ROOM, Modifier.size(FRAME_WIDTH, SHOWCASE_ROOM_HEIGHT)) { SignInScreen() }
    }
}

/** The sign-in screen of [ShowcaseScaffoldScene]: its showcase, its bars and a short form. */
@Composable
private fun SignInScreen() {
    PantrixShowcaseScaffold(
        showcase = {
            Column(Modifier.fillMaxSize()) {
                PantrixText("Pantrix", style = PantrixTheme.typography.title)
                Spacer(Modifier.weight(1f))
                PantrixText("“It changed how we read our users.”", style = PantrixTheme.typography.callout)
                Spacer(Modifier.weight(1f))
                PantrixText("10M+", style = PantrixTheme.typography.headline)
                PantrixText("events tracked", style = PantrixTheme.typography.footnote)
            }
        },
        topBar = {
            if (!showcaseShown) PantrixText("Pantrix", style = PantrixTheme.typography.title)
            Spacer(Modifier.weight(1f))
            PantrixButton(text = "EN", onClick = {}, variant = ButtonVariant.Text, size = ButtonSize.Small)
        },
        footer = {
            PantrixLink(
                text = "Create an account",
                onClick = {},
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        },
        bottomBar = {
            if (!showcaseShown) {
                PantrixText(
                    text = "© 2026 Pantrix",
                    style = PantrixTheme.typography.footnote,
                    color = PantrixTheme.colors.textSecondary
                )
            }
        },
        windowInsets = WindowInsets(0),
        style = ShowcaseScaffoldStyle(formPadding = 12.dp, showcasePadding = 16.dp, sectionGap = 12.dp),
        tagKey = "sign_in"
    ) {
        PantrixText(
            text = "Welcome back",
            modifier = Modifier.align(Alignment.CenterHorizontally),
            style = PantrixTheme.typography.title,
            role = TextRole.Heading(level = 1)
        )
        PantrixTextField(
            state = rememberTextFieldState("ada@example.com"),
            modifier = Modifier.fillMaxWidth().padding(top = PantrixTheme.spacing.sm),
            label = "Email"
        )
        PantrixButton(
            text = "Sign in",
            onClick = {},
            modifier = Modifier.padding(top = PantrixTheme.spacing.md),
            fullWidth = true
        )
    }
}

/** An inbox in a scaffold of [width] by [height], which is the frame the screenshot takes. */
@Composable
private fun InboxScaffold(
    width: Dp,
    height: Dp,
    windowInsets: WindowInsets
) {
    val snackbars = rememberPantrixSnackbarState()
    LaunchedEffect(snackbars) { snackbars.show(message = "Conversation archived", actionLabel = "Undo") }
    Box(Modifier.testTag(FRAME).size(width, height)) {
        PantrixScaffold(
            navigation = { placement, insets ->
                when (placement) {
                    ScaffoldNavigationPlacement.Bottom -> InboxBottomBar(insets)
                    ScaffoldNavigationPlacement.Start -> InboxSideBar(insets)
                }
            },
            topBar = { insets -> InboxTopBar(insets) },
            snackbars = snackbars,
            windowInsets = windowInsets
        ) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(PantrixTheme.spacing.lg),
                verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
            ) {
                repeat(CONVERSATIONS) { index -> PantrixText(text = "Conversation ${index + 1}") }
            }
        }
    }
}

/** A title on a surface that reaches behind the status bar, and a line under it. */
@Composable
private fun InboxTopBar(insets: PaddingValues) {
    Column {
        PantrixSurface(modifier = Modifier.fillMaxWidth(), shape = RectangleShape) {
            Box(
                modifier = Modifier.padding(insets).height(BAR_HEIGHT).padding(horizontal = PantrixTheme.spacing.lg),
                contentAlignment = Alignment.CenterStart
            ) {
                PantrixText(text = "Inbox", style = PantrixTheme.typography.title)
            }
        }
        PantrixDivider()
    }
}

/** The destinations in a row, on a surface that reaches behind the system navigation bar, under a line. */
@Composable
private fun InboxBottomBar(insets: PaddingValues) {
    Column {
        PantrixDivider()
        PantrixSurface(modifier = Modifier.fillMaxWidth(), shape = RectangleShape) {
            Row(
                modifier = Modifier.padding(insets).fillMaxWidth().height(BAR_HEIGHT),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                InboxDestinations()
            }
        }
    }
}

/** The destinations in a column on a surface the scaffold's full height, with a line along its end. */
@Composable
private fun InboxSideBar(insets: PaddingValues) {
    Row {
        PantrixSurface(modifier = Modifier.fillMaxHeight(), shape = RectangleShape) {
            Column(
                modifier = Modifier.padding(insets).width(SIDEBAR_WIDTH).padding(PantrixTheme.spacing.lg),
                verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg)
            ) {
                InboxDestinations()
            }
        }
        PantrixVerticalDivider()
    }
}

/** Each destination as an icon and its name, the first in the brand's colour as the one that is open. */
@Composable
private fun InboxDestinations() {
    val colors = PantrixTheme.colors
    DESTINATIONS.forEachIndexed { index, (icon, name) ->
        val color = if (index == 0) colors.primary.color else colors.textSecondary
        Row(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PantrixIcon(imageVector = icon, contentDescription = null, tint = color)
            PantrixText(text = name, style = PantrixTheme.typography.label, color = color)
        }
    }
}

/**
 * An elevated card with a header and two actions, a filled card, an outlined card that is a button, one that cannot
 * be pressed, whose text says so, and a card with media edge to edge.
 */
@Composable
internal fun CardScene() {
    PageFrame {
        val typography = PantrixTheme.typography
        val wide = Modifier.fillMaxWidth()
        PantrixCard(
            modifier = wide,
            header = {
                PantrixText(text = "Order #1042", style = typography.title, role = TextRole.Heading(level = 3))
            },
            footer = {
                PantrixButton(text = "Details", onClick = {}, variant = ButtonVariant.Text)
                PantrixButton(text = "Track", onClick = {})
            }
        ) { PantrixText(text = "Two items, arriving on Thursday") }
        PantrixCard(modifier = wide, variant = CardVariant.Filled) {
            PantrixText(text = "Filled", style = typography.title)
            PantrixText(text = "Tinted rather than lifted")
        }
        PantrixCard(modifier = wide, variant = CardVariant.Outlined, onClick = {}) {
            PantrixText(text = "Outlined", style = typography.title)
            PantrixText(text = "The whole card is one button", color = PantrixTheme.colors.textSecondary)
        }
        PantrixCard(modifier = wide, variant = CardVariant.Outlined, onClick = {}, enabled = false) {
            PantrixText(text = "Unavailable", style = typography.title)
            PantrixText(text = "A card that cannot be pressed")
        }
        PantrixCard(modifier = wide, media = { CardMedia() }) {
            PantrixText(text = "With media", style = typography.title)
        }
    }
}

/**
 * Still, as it is under reduced motion: a card, the skeleton that stands in for it, and the skeleton of an outlined
 * card with media and two actions.
 */
@Composable
internal fun CardSkeletonScene() {
    PageFrame {
        val wide = Modifier.fillMaxWidth()
        PantrixCard(
            modifier = wide,
            header = { PantrixText(text = "Loaded", style = PantrixTheme.typography.title) }
        ) {
            PantrixText(text = "Two lines of text that the skeleton\nbelow stands in for.")
        }
        PantrixCardSkeleton(modifier = wide, lines = 2)
        PantrixCardSkeleton(
            modifier = wide,
            variant = CardVariant.Outlined,
            lines = 2,
            footerButtons = 2,
            mediaHeight = CARD_MEDIA_HEIGHT
        )
    }
}

/**
 * An empty list with its icon in the neutral circle and a description that runs to a second line, a search that found
 * nothing with an outlined action under it, and a title alone.
 */
@Composable
internal fun EmptyStateScene() {
    PageFrame {
        PantrixEmptyState(
            title = "Nothing opened yet",
            description = "Paste a document, or open a file, and it is kept here.",
            icon = PantrixIcons.Folder
        )
        PantrixEmptyState(
            title = "No orders match",
            description = "Try another word.",
            icon = PantrixIcons.Search,
            action = { PantrixButton(text = "Clear the filter", onClick = {}, variant = ButtonVariant.Outline) }
        )
        PantrixEmptyState(title = "No messages")
    }
}

/**
 * The six tones in the pale fill, the last two without an icon; then an outlined note with a title, an accented one,
 * an accented warning with two actions and a close button, and a failure with a title, a message that runs to a
 * second line with a link in it, underlined in what the alert writes in, and a close button.
 */
@Composable
internal fun AlertScene() {
    PageFrame {
        PantrixAlert(message = "A new version is ready to install")
        PantrixAlert(message = "Your changes were saved", tone = AlertTone.Success)
        PantrixAlert(message = "Your storage is almost full", tone = AlertTone.Warning)
        PantrixAlert(message = "The message could not be sent", tone = AlertTone.Danger)
        PantrixAlert(message = "Try the new editor", tone = AlertTone.Primary)
        PantrixAlert(message = "Last opened yesterday", tone = AlertTone.Neutral)
        PantrixAlert(
            message = "Archived records cannot be changed",
            variant = AlertVariant.Outline,
            title = "Read only"
        )
        PantrixAlert(message = "The backup finished", tone = AlertTone.Success, variant = AlertVariant.Accent)
        PantrixAlert(
            message = "Your storage is almost full",
            tone = AlertTone.Warning,
            variant = AlertVariant.Accent,
            action = {
                WarningAction(text = "Later")
                WarningAction(text = "Manage")
            },
            onDismiss = {}
        )
        PantrixAlert(
            message = buildAnnotatedString {
                append("Check the address, or read ")
                withLink(LinkAnnotation.Clickable(tag = "help") {}) { append("the help page") }
                append(", and try again")
            },
            tone = AlertTone.Danger,
            variant = AlertVariant.Outline,
            title = "Not sent",
            onDismiss = {}
        )
    }
}

/**
 * An action of a warning: a small text button in the tone's own colour, which reads on the tone's fill. A text
 * button's own colour is the brand's.
 */
@Composable
private fun WarningAction(text: String) {
    PantrixButton(
        text = text,
        onClick = {},
        variant = ButtonVariant.Text,
        size = ButtonSize.Small,
        colors = PantrixTheme.colors.warning.buttonColors(ButtonVariant.Text)
    )
}

/**
 * Top bars as a screen draws them, from edge to edge: a title alone; a back button, a title and two actions, over the
 * line a bar has while content is scrolled under it; a button that opens a drawer and a subtitle; a title too long
 * for its room; a title in the middle, where Android does not put it; and a bar in the brand's colour, its button and
 * its action in the colour that reads there.
 */
@Composable
internal fun TopBarScene() {
    Column(
        modifier = Modifier.testTag(FRAME).width(FRAME_WIDTH).background(PantrixTheme.colors.background),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ) {
        PantrixTopBar(title = "Inbox")
        PantrixTopBar(
            title = "Conversation",
            navigationIcon = { PantrixBackButton(onClick = {}) },
            actions = {
                TopBarAction(icon = PantrixIcons.Search, name = "Search")
                TopBarAction(icon = PantrixIcons.MoreHorizontal, name = "More")
            },
            scrolled = true
        )
        PantrixTopBar(
            title = "Projects",
            subtitle = "12 open",
            navigationIcon = { TopBarAction(icon = PantrixIcons.Menu, name = "Menu") }
        )
        PantrixTopBar(
            title = "The reports of the third quarter",
            navigationIcon = { PantrixBackButton(onClick = {}) },
            actions = { TopBarAction(icon = PantrixIcons.Star, name = "Favourite") }
        )
        TopBarWithItsTitleElsewhere()
        TopBarInTheBrandsColour()
    }
}

/**
 * A bar with a collapsing title at three moments of a scroll: all open, the title large in its band with the subtitle
 * under it; closing, the band lower and its lines going; and collapsed, the two lines in the row, over the line a
 * bar has while content is scrolled under it.
 */
@Composable
internal fun TopBarCollapsingScene() {
    Column(
        modifier = Modifier.testTag(FRAME).width(FRAME_WIDTH).background(PantrixTheme.colors.background),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ) {
        listOf(0f, TOP_BAR_CLOSING, 1f).forEach { collapsed ->
            PantrixTopBar(
                title = "Inbox",
                subtitle = "3 unread",
                navigationIcon = { PantrixBackButton(onClick = {}) },
                actions = { TopBarAction(icon = PantrixIcons.Search, name = "Search") },
                scrolled = collapsed == 1f,
                state = remember { PantrixTopBarState(collapsedFraction = collapsed) }
            )
        }
    }
}

/**
 * Accordions as a page draws them. Sections told apart by lines: the first open under a header that holds all a
 * header can, the last one that cannot be pressed. Two inside one edge, the upper one open. Two as cards of their
 * own, both closed. Last, a card in the brand's soft fill, written in the colour the theme pairs with it.
 */
@Composable
internal fun AccordionScene() {
    val spacing = PantrixTheme.spacing
    val (delivery, returns, invoices) = ACCORDION_SECTIONS
    Column(
        modifier = Modifier
            .testTag(FRAME)
            .width(FRAME_WIDTH)
            .background(PantrixTheme.colors.background)
            .padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.lg)
    ) {
        PantrixAccordion(sections = ACCORDION_SECTIONS, expanded = setOf("delivery"), onExpandedChange = {})
        PantrixAccordion(
            sections = listOf(returns, invoices),
            expanded = setOf("returns"),
            onExpandedChange = {},
            variant = AccordionVariant.Bordered
        )
        PantrixAccordion(
            sections = listOf(delivery, returns),
            expanded = emptySet(),
            onExpandedChange = {},
            variant = AccordionVariant.Separated
        )
        PantrixAccordion(
            sections = listOf(delivery),
            expanded = setOf("delivery"),
            onExpandedChange = {},
            variant = AccordionVariant.Separated,
            colors = AccordionColors(container = PantrixTheme.colors.primary.container)
        )
    }
}

/** The sections of the accordion scene: one with all a header can hold, a plain one, and one that is not open yet. */
private val ACCORDION_SECTIONS = listOf(
    AccordionSection(
        key = "delivery",
        title = "When will it arrive?",
        subtitle = "Two working days",
        icon = PantrixIcons.Calendar,
        trailing = { PantrixText(text = "3", style = PantrixTheme.typography.footnote) }
    ) { PantrixText(text = "Within two working days.") },
    AccordionSection(key = "returns", title = "How do I return it?") {
        PantrixText(text = "Within thirty days, in its box.")
    },
    AccordionSection(key = "invoices", title = "Invoices", enabled = false) { PantrixText(text = "Not open yet.") }
)

/** A bar whose title is in the middle where the theme has it at the start, and at the start where it has not. */
@Composable
private fun TopBarWithItsTitleElsewhere() {
    val elsewhere = when (PantrixTheme.style(TopBarStyle).titleAlignment) {
        TopBarTitleAlignment.Center -> TopBarTitleAlignment.Start
        TopBarTitleAlignment.Start, null -> TopBarTitleAlignment.Center
    }
    PantrixTopBar(
        title = "Settings",
        navigationIcon = { PantrixBackButton(onClick = {}) },
        style = TopBarStyle(titleAlignment = elsewhere)
    )
}

/**
 * A bar on the brand's own colour. The back button takes the colour the bar gives what it holds; an icon button has
 * colours of its own, and is given the one that reads there.
 */
@Composable
private fun TopBarInTheBrandsColour() {
    val primary = PantrixTheme.colors.primary
    PantrixTopBar(
        title = "Inbox",
        subtitle = "3 unread",
        navigationIcon = { PantrixBackButton(onClick = {}) },
        actions = {
            PantrixIconButton(
                imageVector = PantrixIcons.Search,
                contentDescription = "Search",
                onClick = {},
                colors = ButtonColors(container = Color.Transparent, content = primary.onColor)
            )
        },
        scrolled = true,
        colors = TopBarColors(container = primary.color)
    )
}

/** An action of a bar: an icon button as it is by itself, in the brand's colour. */
@Composable
private fun TopBarAction(
    icon: ImageVector,
    name: String
) {
    PantrixIconButton(imageVector = icon, contentDescription = name, onClick = {})
}

/**
 * A row with a line along its top edge, which comes first so that the line is not taken for one under the row above;
 * a row with the line under the selected tab, the default; one with icons and a tab that is disabled; a pill; no mark
 * but the colour; a row that scrolls, its selected tab in the middle; and a row with a badge after each label: a
 * count past the most that is written out, a count, and a dot.
 */
@Composable
internal fun TabsScene() {
    ScreenshotFrame {
        PantrixTabs(
            tabs = TABS_VIEWS,
            selectedIndex = TABS_VIEWS.lastIndex,
            onSelect = {},
            style = TabsStyle(indicator = TabIndicator.Top)
        )
        PantrixTabs(tabs = TABS_VIEWS, selectedIndex = 0, onSelect = {})
        PantrixTabs(tabs = TABS_WITH_ICONS, selectedIndex = 1, onSelect = {})
        PantrixTabs(
            tabs = TABS_PERIODS,
            selectedIndex = 1,
            onSelect = {},
            style = TabsStyle(indicator = TabIndicator.Pill)
        )
        PantrixTabs(
            tabs = TABS_VIEWS,
            selectedIndex = 1,
            onSelect = {},
            style = TabsStyle(indicator = TabIndicator.None)
        )
        PantrixTabs(tabs = TABS_CATEGORIES, selectedIndex = TABS_SCROLLED_TO, onSelect = {}, scrollable = true)
        PantrixTabs(tabs = TABS_WITH_BADGES, selectedIndex = 1, onSelect = {})
    }
}

/** A gradient with no size of its own, as tall as a card's media: the card makes it as wide as itself. */
@Composable
private fun CardMedia() {
    val colors = PantrixTheme.colors
    val gradient = remember(colors) {
        BrushPainter(Brush.linearGradient(listOf(colors.primary.color, colors.danger.color)))
    }
    PantrixImage(painter = gradient, modifier = Modifier.height(CARD_MEDIA_HEIGHT), contentScale = ContentScale.Crop)
}

private val TWO_PANE_HEIGHT = 56.dp

/** How tall each room of [ListDetailScaffoldScene] is, and the room with the side sheet, which has a header. */
private val LIST_DETAIL_HEIGHT = 72.dp

private val LIST_DETAIL_SHEET_HEIGHT = 128.dp

/** How wide the side sheet of [ListDetailScaffoldScene] is: wide enough for its title. */
private val LIST_DETAIL_SHEET_WIDTH = 200.dp

/**
 * How tall the rooms of [SupportingPaneScaffoldScene] with a sheet are: the sheet's margin of scrim above a sheet
 * from the bottom, its header and some of what it holds. And the room laid on a table, two panes and the fold's strip.
 */
private val SUPPORTING_SHEET_HEIGHT = 168.dp

private val SUPPORTING_TABLE_HEIGHT = 136.dp

/** How tall the controls of [TabletopLayoutScene] are where they are as tall as they are. */
private val TABLETOP_CONTROLS_HEIGHT = 40.dp

/** Bounds that class the scene's room of 328dp as Medium: a sheet from the end. */
private val SUPPORTING_MEDIUM_EXPANDED = 400.dp

/** Bounds that class the scene's room of 328dp as Expanded, and as Large: two panes, and three. */
private val LIST_DETAIL_EXPANDED = 300.dp

private val LIST_DETAIL_LARGE = 200.dp

/** The room inside [ScreenshotFrame]: its width less the padding on each side. */
private val TWO_PANE_ROOM = 328.dp

/** How tall each room of [ShowcaseScaffoldScene] is: enough for the form and the name above it. */
private val SHOWCASE_ROOM_HEIGHT = 344.dp

/** A room as wide as the scene's frame that its own bounds class as Expanded, and not yet as Large. */
private val SHOWCASE_WIDE_ROOM = PantrixWindow(
    size = DpSize(FRAME_WIDTH, SHOWCASE_ROOM_HEIGHT),
    breakpoints = PantrixBreakpoints(medium = 160.dp, expanded = 240.dp, large = 900.dp, extraLarge = 1200.dp)
)

/** The same room with the usual bounds: Compact. */
private val SHOWCASE_NARROW_ROOM = PantrixWindow(size = DpSize(FRAME_WIDTH, SHOWCASE_ROOM_HEIGHT))

private val TWO_PANE_CLEAR = 20.dp

/** The share of the room the upper pane takes in [TwoPaneScene]. */
private const val TWO_PANE_ABOVE = 0.4f

/** How far the middle bar of the collapsing top bars' scene has collapsed: its large title is still there. */
private const val TOP_BAR_CLOSING = 0.4f

private val CARD_MEDIA_HEIGHT = 96.dp

/** A phone's window, and the status bar and the system navigation bar the scaffold's phone scene draws in. */
private val PHONE_HEIGHT = 640.dp

/** How many orders the page's scene lists, and the number of the first. */
private const val ORDER_ROWS = 4

private const val FIRST_ORDER = 1040

private val PHONE_SYSTEM_BARS = WindowInsets(top = 24.dp, bottom = 16.dp)

/** A window past the 600dp at which a scaffold's navigation moves to the start edge. */
private val WIDE_WIDTH = 840.dp

private val WIDE_HEIGHT = 480.dp

private val BAR_HEIGHT = 56.dp

private val SIDEBAR_WIDTH = 200.dp

private const val CONVERSATIONS = 10

internal val TABS_VIEWS = listOf(TabItem("Overview"), TabItem("Activity"), TabItem("Settings"))

private val TABS_PERIODS = listOf(TabItem("Day"), TabItem("Week"), TabItem("Month"))

/** Labels short enough to stand whole beside an icon in a third of the frame, at Android's wider padding too. */
private val TABS_WITH_ICONS = listOf(
    TabItem("Mail", icon = PantrixIcons.Inbox),
    TabItem("Files", icon = PantrixIcons.Folder),
    TabItem("Team", icon = PantrixIcons.Person, enabled = false)
)

/** A count past the most a badge writes out, a count of one digit, and a dot. */
private const val TABS_MANY = 128

private const val TABS_FEW = 3

private val TABS_WITH_BADGES = listOf(
    TabItem("Inbox", badge = TabBadge(contentDescription = null, count = TABS_MANY)),
    TabItem("Unread", badge = TabBadge(contentDescription = null, count = TABS_FEW)),
    TabItem("Flagged", badge = TabBadge(contentDescription = null, tone = BadgeTone.Primary))
)

/** More tabs than the frame is wide, with the one in their middle selected: the row has scrolled to show it there. */
private const val TABS_CATEGORY_COUNT = 9

private val TABS_CATEGORIES = List(TABS_CATEGORY_COUNT) { index -> TabItem("Category ${index + 1}") }

private const val TABS_SCROLLED_TO = TABS_CATEGORY_COUNT / 2

/** The scaffold scenes' destinations: an icon and a name. */
private val DESTINATIONS: List<Pair<ImageVector, String>> = listOf(
    PantrixIcons.Inbox to "Inbox",
    PantrixIcons.Star to "Starred",
    PantrixIcons.Folder to "Folders"
)

private val TOOLBAR_ITEMS = listOf(
    ToolbarItem.Menu(
        key = "kind",
        label = "JSON",
        items = listOf(
            ToolbarMenuItem(key = "json", label = "JSON", onClick = {}, selected = true),
            ToolbarMenuItem(key = "yaml", label = "YAML", onClick = {})
        ),
        priority = 2
    ),
    ToolbarItem.Divider(key = "kind_line"),
    ToolbarItem.Button(key = "format", label = "Format", onClick = {}, variant = ButtonVariant.Solid, priority = 3),
    ToolbarItem.Button(key = "minify", label = "Minify", onClick = {}, icon = PantrixIcons.Minus),
    ToolbarItem.Divider(key = "made_line"),
    ToolbarItem.Button(key = "convert", label = "Convert", onClick = {}, icon = PantrixIcons.Code, enabled = false)
)

private val TOOLBAR_END = listOf(
    ToolbarItem.IconButton(key = "copy", icon = PantrixIcons.Copy, label = "Copy", onClick = {}, priority = 5)
)
