package com.pantrixui.android.components.screenshot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.filedrop.orTheme
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.orTheme
import com.pantrixui.android.components.navigation.breadcrumb.BreadcrumbColors
import com.pantrixui.android.components.navigation.breadcrumb.BreadcrumbItem
import com.pantrixui.android.components.navigation.breadcrumb.BreadcrumbStyle
import com.pantrixui.android.components.navigation.breadcrumb.PantrixBreadcrumb
import com.pantrixui.android.components.navigation.common.NavigationBadge
import com.pantrixui.android.components.navigation.common.NavigationColors
import com.pantrixui.android.components.navigation.common.NavigationIndicator
import com.pantrixui.android.components.navigation.common.NavigationItem
import com.pantrixui.android.components.navigation.navigationbar.NavigationBarStyle
import com.pantrixui.android.components.navigation.navigationbar.PantrixNavigationBar
import com.pantrixui.android.components.navigation.navigationrail.NavigationRailStyle
import com.pantrixui.android.components.navigation.navigationrail.PantrixNavigationRail
import com.pantrixui.android.components.navigation.sidebar.FlyoutCard
import com.pantrixui.android.components.navigation.sidebar.PantrixSidebar
import com.pantrixui.android.components.navigation.sidebar.SectionPanel
import com.pantrixui.android.components.navigation.sidebar.SidebarColors
import com.pantrixui.android.components.navigation.sidebar.SidebarGroup
import com.pantrixui.android.components.navigation.sidebar.SidebarItem
import com.pantrixui.android.components.navigation.sidebar.SidebarLook
import com.pantrixui.android.components.navigation.sidebar.SidebarSlotScope
import com.pantrixui.android.components.navigation.sidebar.SidebarStyle
import com.pantrixui.android.components.navigation.sidebar.orTheme
import com.pantrixui.android.components.overlay.commandpalette.orTheme
import com.pantrixui.android.components.overlay.dialog.orTheme
import com.pantrixui.android.components.overlay.menu.orTheme
import com.pantrixui.android.components.overlay.popover.orTheme
import com.pantrixui.android.components.overlay.select.orTheme
import com.pantrixui.android.components.overlay.sheet.orTheme
import com.pantrixui.android.components.overlay.tooltip.orTheme
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * A navigation bar five ways, each as wide as the frame: three destinations, the first the current one and a count on
 * the second; five, the current one in the middle, with a dot, a count past the cap and one that cannot be pressed;
 * the current destination in a role's colours; a bar in the brand's own colour, written in what the theme pairs
 * with it; and one whose style marks the current destination by its colour alone.
 */
@Composable
internal fun NavigationBarScene() {
    val colors = PantrixTheme.colors
    Column(
        modifier = Modifier.testTag(FRAME).width(FRAME_WIDTH).background(colors.background),
        verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ) {
        PantrixNavigationBar(items = NAVIGATION_THREE, selected = "starred", onSelect = {})
        PantrixNavigationBar(items = NAVIGATION_FIVE, selected = "search", onSelect = {})
        PantrixNavigationBar(
            items = NAVIGATION_THREE,
            selected = "inbox",
            onSelect = {},
            colors = NavigationColors(selectedContainer = colors.success.container)
        )
        PantrixNavigationBar(
            items = NAVIGATION_THREE,
            selected = "profile",
            onSelect = {},
            colors = NavigationColors(container = colors.primary.color)
        )
        PantrixNavigationBar(
            items = NAVIGATION_THREE,
            selected = "inbox",
            onSelect = {},
            style = NavigationBarStyle(indicator = NavigationIndicator.None)
        )
    }
}

/**
 * A navigation rail four ways, side by side and each as tall as the frame: three destinations under a menu icon, the
 * first the current one and a count on the second; five, the current one in a role's colours, with a dot, a count
 * past the cap and one that cannot be pressed; a rail in the brand's own colour, written in what the theme pairs
 * with it, its header too; and one whose style marks the current destination by its colour alone.
 */
@Composable
internal fun NavigationRailScene() {
    val colors = PantrixTheme.colors
    Row(
        modifier = Modifier
            .testTag(FRAME)
            .width(FRAME_WIDTH)
            .height(NAVIGATION_RAIL_HEIGHT)
            .background(colors.background),
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        PantrixNavigationRail(
            items = NAVIGATION_THREE,
            selected = "starred",
            onSelect = {},
            header = { PantrixIcon(imageVector = PantrixIcons.Menu, contentDescription = null) }
        )
        PantrixNavigationRail(
            items = NAVIGATION_FIVE,
            selected = "search",
            onSelect = {},
            colors = NavigationColors(selectedContainer = colors.success.container)
        )
        PantrixNavigationRail(
            items = NAVIGATION_THREE,
            selected = "profile",
            onSelect = {},
            colors = NavigationColors(container = colors.primary.color),
            header = { PantrixIcon(imageVector = PantrixIcons.Menu, contentDescription = null) }
        )
        PantrixNavigationRail(
            items = NAVIGATION_THREE,
            selected = "inbox",
            onSelect = {},
            style = NavigationRailStyle(indicator = NavigationIndicator.None)
        )
    }
}

/**
 * A trail of pages seven ways: three pages, the last the one on screen; a deep one told to show three, its middle
 * behind a button; one with icons, the first page shown by its icon alone and the others with theirs before their
 * names; one too long for the row, which folds its middle page by itself and then cuts the long name that is left;
 * a folded one on the brand's colour, written in what the theme pairs with it; one in its own colours, a smaller
 * type and smaller marks further apart; a folded one read from the right, its marks turned; and one as low as a line
 * of its footnote type, its links underlined.
 */
@Composable
internal fun BreadcrumbScene() {
    val colors = PantrixTheme.colors
    PageFrame {
        PantrixBreadcrumb(items = TRAIL_THREE, onSelect = {})
        PantrixBreadcrumb(items = TRAIL_DEEP, onSelect = {}, maxItems = 3)
        PantrixBreadcrumb(items = TRAIL_ICONS, onSelect = {})
        PantrixBreadcrumb(items = TRAIL_LONG, onSelect = {})
        PantrixSurface(modifier = Modifier.fillMaxWidth(), color = colors.primary.color) {
            PantrixBreadcrumb(
                items = TRAIL_DEEP,
                onSelect = {},
                modifier = Modifier.padding(horizontal = PantrixTheme.spacing.md),
                maxItems = 3
            )
        }
        PantrixBreadcrumb(
            items = TRAIL_THREE,
            onSelect = {},
            textStyle = PantrixTheme.typography.footnote,
            style = BreadcrumbStyle(itemGap = 8.dp, separatorSize = 12.dp),
            colors = BreadcrumbColors(
                link = colors.success.color,
                current = colors.danger.color,
                separator = colors.warning.color
            )
        )
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(modifier = Modifier.fillMaxWidth()) {
                PantrixBreadcrumb(items = TRAIL_DEEP, onSelect = {}, maxItems = 3)
            }
        }
        PantrixBreadcrumb(
            items = TRAIL_THREE,
            onSelect = {},
            textStyle = PantrixTheme.typography.footnote,
            style = BreadcrumbStyle(minHeight = 20.dp)
        )
    }
}

/**
 * A sidebar as an app draws it: a header, two groups, the second under its name, an open section with the current
 * destination inside it and one that cannot be pressed, a destination that cannot be pressed, two pinned destinations
 * and a footer.
 */
@Composable
internal fun SidebarScene() {
    Box(Modifier.testTag(FRAME).height(SIDEBAR_SCENE_HEIGHT)) {
        PantrixSidebar(
            groups = SIDEBAR_GROUPS.mapIndexed { index, group ->
                if (index == 1) SidebarGroup(group.items, title = "Monitoring") else group
            },
            selected = "crashes",
            onSelect = {},
            expanded = setOf("quality"),
            onExpandedChange = {},
            adaptive = false,
            header = { SidebarWorkspace() },
            footerItems = SIDEBAR_PINNED,
            footer = { SidebarAccount() }
        )
    }
}

/**
 * A sidebar on a fill of the theme's neutral colour, written in what reads on it: its current destination at the top
 * level, in the brand's fill, its sections closed, and the row that cannot be pressed in a share of the rows' colour.
 */
@Composable
internal fun SidebarOnAFillScene() {
    val colors = PantrixTheme.colors
    Box(Modifier.testTag(FRAME).height(SIDEBAR_ON_A_FILL_HEIGHT)) {
        PantrixSidebar(
            groups = SIDEBAR_GROUPS,
            selected = "overview",
            onSelect = {},
            expanded = emptySet(),
            onExpandedChange = {},
            adaptive = false,
            colors = SidebarColors(container = colors.neutral.color, selectedContainer = colors.primary.color),
            header = { SidebarWorkspace() },
            footerItems = SIDEBAR_PINNED
        )
    }
}

/**
 * A sidebar as its rail: a header and a footer that are a letter each there, the bar on the rail's edge beside the
 * section that holds the current destination, which has the current row's fill, and beside the rail the card that
 * section opens: its name and its detail, and its destinations with theirs.
 */
@Composable
internal fun SidebarRailScene() {
    Row(Modifier.testTag(FRAME).height(SIDEBAR_RAIL_HEIGHT).background(PantrixTheme.colors.background)) {
        SidebarRail()
        val look = SidebarLook(
            PantrixTheme.style(SidebarStyle),
            NO_SIDEBAR_COLORS.orTheme(),
            tag = null,
            tagKey = null,
            text = PantrixTheme.typography.label,
            title = PantrixTheme.typography.caption
        )
        Box(Modifier.padding(PantrixTheme.spacing.md)) {
            FlyoutCard(section = SIDEBAR_QUALITY, selected = "crashes", look = look, onSelect = {})
        }
    }
}

/**
 * The same rail with the column a section opens beside it where sections open one: a line against the rail, the
 * section's name and its detail at the top, and its destinations under a line. The column is opened as a finger
 * opens it: one a keyboard opened takes the focus, and its ring is no part of how the column looks.
 */
@Composable
internal fun SidebarRailPanelScene() {
    Row(Modifier.testTag(FRAME).height(SIDEBAR_RAIL_HEIGHT)) {
        SidebarRail()
        val look = SidebarLook(
            PantrixTheme.style(SidebarStyle),
            NO_SIDEBAR_COLORS.orTheme(),
            tag = null,
            tagKey = null,
            text = PantrixTheme.typography.label,
            title = PantrixTheme.typography.caption
        )
        CompositionLocalProvider(LocalInputModeManager provides Touched) {
            SectionPanel(
                section = SIDEBAR_QUALITY,
                selected = "crashes",
                look = look,
                insets = PaddingValues(),
                onClose = {},
                onSelect = {}
            )
        }
    }
}

/** A window that is being touched, and stays so whatever is asked of it. */
private object Touched : InputModeManager {
    override val inputMode: InputMode get() = InputMode.Touch

    override fun requestInputMode(inputMode: InputMode): Boolean = false
}

/** The rail of the sidebars' scenes, the app at a destination inside a section. */
@Composable
private fun SidebarRail() {
    PantrixSidebar(
        groups = SIDEBAR_GROUPS,
        selected = "crashes",
        onSelect = {},
        expanded = emptySet(),
        onExpandedChange = {},
        collapsed = true,
        adaptive = false,
        header = { SidebarWorkspace() },
        footerItems = SIDEBAR_PINNED,
        footer = { SidebarAccount() }
    )
}

/**
 * A workspace's name and what it is, over a sidebar's rows, in the colour the sidebar gives its header. On the rail
 * it is the name's first letter alone.
 */
@Composable
private fun SidebarSlotScope.SidebarWorkspace() {
    if (collapsed) {
        SidebarLetter(letter = "A")
    } else {
        Column(Modifier.padding(PantrixTheme.spacing.lg)) {
            PantrixText(text = "Acme", style = PantrixTheme.typography.title)
            PantrixText(text = "Production", style = PantrixTheme.typography.caption)
        }
    }
}

/** Who is signed in, under a sidebar's rows. On the rail it is the first letters of the name alone. */
@Composable
private fun SidebarSlotScope.SidebarAccount() {
    if (collapsed) {
        SidebarLetter(letter = "AL")
    } else {
        Column(Modifier.padding(PantrixTheme.spacing.lg)) {
            PantrixText(text = "Ada Lovelace", style = PantrixTheme.typography.label)
            PantrixText(
                text = "ada@acme.example",
                style = PantrixTheme.typography.caption,
                color = PantrixTheme.colors.textSecondary
            )
        }
    }
}

/** What a header or a footer is on the rail: a letter or two in the middle of the rail's width. */
@Composable
private fun ColumnScope.SidebarLetter(letter: String) {
    PantrixText(
        text = letter,
        modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = PantrixTheme.spacing.lg),
        style = PantrixTheme.typography.label
    )
}

/** Tall enough for every row of a sidebar's scene. */
private val SIDEBAR_SCENE_HEIGHT = 760.dp

private val SIDEBAR_ON_A_FILL_HEIGHT = 520.dp

private val SIDEBAR_RAIL_HEIGHT = 600.dp

/** A sidebar that is given no colours of its own: the theme's. */
private val NO_SIDEBAR_COLORS: SidebarColors? = null

/** A section with a detail of its own, and one for the first of its destinations: what a rail's section opens. */
private val SIDEBAR_QUALITY = SidebarItem(
    key = "quality",
    label = "Quality",
    icon = PantrixIcons.Search,
    children = listOf(
        SidebarItem("crashes", "Crashes", detail = "87 open"),
        SidebarItem("networks", "Networks", detail = "48.2M"),
        SidebarItem("archive", "Archive", enabled = false)
    ),
    detail = "3 alerts"
)

/** What an app is above the line, and what it measures below it: two sections and a destination that is closed. */
private val SIDEBAR_GROUPS = listOf(
    SidebarGroup(
        SidebarItem("overview", "Overview", PantrixIcons.Star),
        SidebarItem("projects", "Projects", PantrixIcons.Folder),
        SidebarItem("inbox", "Inbox", PantrixIcons.Inbox)
    ),
    SidebarGroup(
        SIDEBAR_QUALITY,
        SidebarItem(
            key = "releases",
            label = "Releases",
            icon = PantrixIcons.Calendar,
            children = listOf(SidebarItem("planned", "Planned"), SidebarItem("shipped", "Shipped"))
        ),
        SidebarItem("billing", "Billing", PantrixIcons.Person, enabled = false)
    )
)

private val SIDEBAR_PINNED = listOf(
    SidebarItem("settings", "Settings", PantrixIcons.Menu),
    SidebarItem("help", "Help", PantrixIcons.Info)
)

/** Tall enough for a rail of five destinations, and inside the capture's window. */
private val NAVIGATION_RAIL_HEIGHT = 340.dp

private val TRAIL_THREE = listOf(
    BreadcrumbItem(key = "home", label = "Home"),
    BreadcrumbItem(key = "components", label = "Components"),
    BreadcrumbItem(key = "breadcrumb", label = "Breadcrumb")
)

private val TRAIL_DEEP = listOf(
    BreadcrumbItem(key = "home", label = "Home"),
    BreadcrumbItem(key = "library", label = "Library"),
    BreadcrumbItem(key = "components", label = "Components"),
    BreadcrumbItem(key = "navigation", label = "Navigation"),
    BreadcrumbItem(key = "breadcrumb", label = "Breadcrumb")
)

private val TRAIL_ICONS = listOf(
    BreadcrumbItem(key = "files", label = "Files", icon = PantrixIcons.Folder, iconOnly = true),
    BreadcrumbItem(key = "starred", label = "Starred", icon = PantrixIcons.Star),
    BreadcrumbItem(key = "schedule", label = "Schedule", icon = PantrixIcons.Calendar)
)

private val TRAIL_LONG = listOf(
    BreadcrumbItem(key = "home", label = "Home"),
    BreadcrumbItem(key = "systems", label = "Design systems and component libraries"),
    BreadcrumbItem(key = "navigation", label = "Navigation for wide and narrow windows")
)

private val NAVIGATION_THREE = listOf(
    NavigationItem(key = "starred", label = "Starred", icon = PantrixIcons.Star),
    NavigationItem(
        key = "inbox",
        label = "Inbox",
        icon = PantrixIcons.Inbox,
        badge = NavigationBadge(contentDescription = "3 unread", count = 3)
    ),
    NavigationItem(key = "profile", label = "Profile", icon = PantrixIcons.Person)
)

/** Five destinations: a dot on one, one that cannot be pressed, and a count past what a badge writes out. */
private val NAVIGATION_FIVE = listOf(
    NavigationItem(key = "starred", label = "Starred", icon = PantrixIcons.Star),
    NavigationItem(
        key = "folders",
        label = "Folders",
        icon = PantrixIcons.Folder,
        badge = NavigationBadge(contentDescription = "New files")
    ),
    NavigationItem(key = "search", label = "Search", icon = PantrixIcons.Search),
    NavigationItem(key = "calendar", label = "Calendar", icon = PantrixIcons.Calendar, enabled = false),
    NavigationItem(
        key = "profile",
        label = "Profile",
        icon = PantrixIcons.Person,
        badge = NavigationBadge(contentDescription = "128 notices", count = 128)
    )
)
