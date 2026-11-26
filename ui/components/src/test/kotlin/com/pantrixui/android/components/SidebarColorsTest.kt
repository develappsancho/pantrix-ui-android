package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.navigation.sidebar.PantrixSidebar
import com.pantrixui.android.components.navigation.sidebar.SidebarColors
import com.pantrixui.android.components.navigation.sidebar.SidebarGroup
import com.pantrixui.android.components.navigation.sidebar.SidebarItem
import com.pantrixui.android.components.navigation.sidebar.SidebarPaint
import com.pantrixui.android.components.navigation.sidebar.SidebarStyle
import com.pantrixui.android.components.navigation.sidebar.orTheme
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.contentcolor.ProvidePantrixContentColor
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A sidebar's colours. One that is set is drawn on its part of the sidebar and what follows from it follows, one that
 * is left out stays the theme's, and a row that cannot be pressed is drawn in the theme's disabled colours whatever
 * the sidebar is given.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SidebarColorsTest {
    /**
     * In [TOLD_APART], where a text's colour, the secondary text's, the disabled text's, the surface's and the
     * divider's are each a colour no other role has. The light theme gives each of them another role's colour, and a
     * sidebar that took that role would be the same sidebar there.
     */
    @Test
    fun a_sidebar_given_no_colours_is_drawn_in_the_theme_s() = runComposeUiTest {
        lateinit var none: SidebarPaint
        lateinit var empty: SidebarPaint
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: SidebarColors? = null
                none = nothing.orTheme()
                empty = SidebarColors().orTheme()
            }
        }
        assertEquals(THEME, none)
        assertEquals(THEME, empty)
    }

    @Test
    fun a_colour_that_is_set_is_used_and_what_follows_from_it_follows() = runComposeUiTest {
        lateinit var painted: List<SidebarPaint>
        setContent { TestTheme(colors = TOLD_APART) { painted = GIVEN.map { it.orTheme() } } }
        val text = TOLD_APART.textPrimary
        val expected = listOf(
            // A fill no role has: the rows keep a text's colour, and the quiet and the disabled ones are told by it,
            // and so are the lines and the rail's mark: nothing says that the theme's line or the brand's own colour
            // reads there.
            THEME.copy(container = OWN_PURPLE).written(text),
            // A colour for the rows on the theme's own ground: what the header and the footer hold is given it too.
            THEME.copy(content = OWN_AMBER, slots = OWN_AMBER),
            // A fill of the caller's for the current row: the theme's ring is not known to read on it.
            THEME.copy(selectedContainer = OWN_TEAL, selectedRing = Color.Unspecified),
            THEME.copy(selectedContent = OWN_ORANGE),
            THEME.copy(divider = OWN_BROWN),
            THEME.copy(marker = OWN_PINK)
        )
        assertEquals(expected, painted)
        assertEquals(GIVEN.size + 1, (painted + THEME).toSet().size, "every change shows")
    }

    /**
     * On a fill of the caller's a row that cannot be pressed keeps a share of the rows' colour, and of how solid that
     * colour is: a colour that is see-through already is not made more solid for it. Neither is it for a line.
     */
    @Test
    fun a_disabled_row_on_a_fill_keeps_a_share_of_a_colour_that_is_see_through_already() = runComposeUiTest {
        val veiled = OWN_AMBER.copy(alpha = 0.5f)
        lateinit var painted: SidebarPaint
        setContent {
            TestTheme(colors = TOLD_APART) {
                painted = SidebarColors(container = OWN_PURPLE, content = veiled).orTheme()
            }
        }
        assertEquals(veiled, painted.content)
        assertNotEquals(OWN_AMBER.faint(), veiled.faint(), "a see-through colour's share is a solid one's")
        assertEquals(veiled.faint(), painted.disabled, "a disabled row in a see-through colour")
        assertNotEquals(OWN_AMBER.asALine(), veiled.asALine(), "a see-through colour's line is a solid one's")
        assertEquals(veiled.asALine(), painted.divider, "a line on a fill written in a see-through colour")
    }

    /**
     * A fill that is a role's brings what the role pairs with it, for the rows and for the current destination, and
     * what is given goes before the pair: a colour for the rows, and a line. The theme's own grounds, given, are
     * grounds still, with the theme's line.
     */
    @Test
    fun a_fill_that_is_a_role_s_brings_its_pair_and_a_ground_stays_a_ground() = runComposeUiTest {
        val primary = TOLD_APART.primary
        val success = TOLD_APART.success
        val given = listOf(
            SidebarColors(container = primary.color),
            SidebarColors(container = primary.color, content = OWN_AMBER),
            SidebarColors(container = primary.color, divider = OWN_BROWN),
            SidebarColors(container = TOLD_APART.surface),
            SidebarColors(container = TOLD_APART.surface, content = OWN_AMBER),
            SidebarColors(container = TOLD_APART.background),
            SidebarColors(selectedContainer = success.container),
            SidebarColors(selectedContainer = success.color, selectedContent = OWN_PINK),
            SidebarColors(selectedContainer = primary.container)
        )
        lateinit var painted: List<SidebarPaint>
        setContent { TestTheme(colors = TOLD_APART) { painted = given.map { it.orTheme() } } }
        val on = primary.onColor
        val own = OWN_AMBER
        val expected = listOf(
            ON_PRIMARY.written(on),
            ON_PRIMARY.written(own),
            ON_PRIMARY.written(on).copy(divider = OWN_BROWN),
            THEME,
            // A colour for the rows on a ground that is given: the theme's line reads there still.
            THEME.copy(content = own, slots = own),
            THEME.copy(container = TOLD_APART.background),
            THEME.copy(
                selectedContainer = success.container,
                selectedContent = success.onContainer,
                selectedRing = Color.Unspecified
            ),
            THEME.copy(selectedContainer = success.color, selectedContent = OWN_PINK, selectedRing = Color.Unspecified),
            THEME
        )
        assertEquals(expected, painted)
    }

    /** A destination that cannot be pressed has the theme's disabled colours: a fill too where it is the current. */
    @Test
    fun a_destination_is_painted_by_whether_it_is_the_current_one_and_can_be_pressed() {
        val paint = THEME.copy(container = OWN_PURPLE, selectedContainer = OWN_TEAL, selectedContent = OWN_ORANGE)
        assertEquals(OWN_TEAL to OWN_ORANGE, paint.destination(current = true, enabled = true))
        assertEquals(Color.Transparent to paint.quiet, paint.destination(current = false, enabled = true))
        assertEquals(Color.Transparent to paint.disabled, paint.destination(current = false, enabled = false))
        val disabled = TOLD_APART.disabledContainer to TOLD_APART.disabledContent
        assertEquals(disabled, paint.destination(current = true, enabled = false))
    }

    /** On the theme's own ground: each kind of row in its own text colour, and each icon in its row's. */
    @Test
    fun each_row_is_written_and_marked_in_its_own_colour() = runComposeUiTest {
        setContent { Page(colors = TOLD_APART) { Console(selected = "crashes") } }
        val theme = TOLD_APART
        assertEquals(theme.textPrimary, inkOf("Quality"), "a section")
        assertEquals(theme.textSecondary, inkOf("Overview"), "a destination that is not the current one")
        assertEquals(theme.primary.onContainer, inkOf("Crashes"), "the current destination")
        assertEquals(theme.textDisabled, inkOf("Archive"), "a destination that cannot be pressed")
        assertEquals(theme.textDisabled, inkOf("Billing"), "a section that cannot be pressed")
        val section = drawnAs("$SIDEBAR.Section_quality")
        assertNotNull(section.boundsOf(theme.textPrimary, within = section.iconsPlace()), "the section's icon")
        assertNotNull(section.boundsOf(theme.textSecondary, within = section.chevronsPlace()), "the chevron")
        assertNull(section.boundsOf(theme.textPrimary, within = section.chevronsPlace()), "the chevron as the name is")
        val quiet = drawnAs("$SIDEBAR.Item_overview")
        assertNotNull(quiet.boundsOf(theme.textSecondary, within = quiet.iconsPlace()), "a destination's icon")
        val closed = drawnAs("$SIDEBAR.Section_billing")
        assertNotNull(closed.boundsOf(theme.textDisabled, within = closed.iconsPlace()), "a disabled section's icon")
        assertNotNull(closed.boundsOf(theme.textDisabled, within = closed.chevronsPlace()), "its chevron")
    }

    /**
     * On a fill the theme's line would not read: the line between two groups and the one down a section's
     * destinations are a share of what is written there, drawn over the fill.
     */
    @Test
    fun on_a_fill_the_lines_are_a_share_of_what_is_written_there() = runComposeUiTest {
        val primary = TOLD_APART.primary
        val filled = SidebarColors(container = primary.color)
        setContent { Page(colors = TOLD_APART) { Console(selected = "crashes", colors = filled) } }
        val sidebar = drawnAs(SIDEBAR)
        val all = bounds(SIDEBAR)
        val shared = primary.onColor.asALine().compositeOver(primary.color)
        val line = (bounds("$SIDEBAR.Item_projects").bottom - all.top).toInt() + GAP_PX
        assertClose(shared, sidebar[sidebar.width / 2, line], "the line between the groups, on the brand's fill")
        assertEquals(primary.color, sidebar[sidebar.width / 2, line - 1], "over the line")
        assertEquals(primary.color, sidebar[sidebar.width / 2, line + HAIRLINE_PX], "under the line")
        val beside = (bounds("$SIDEBAR.Item_networks").top - all.top).toInt() + 2
        assertClose(shared, sidebar[GUIDE_PX, beside], "the line down the section's destinations")
        assertFalse(sidebar.shows(TOLD_APART.divider), "the theme's line on a fill")
    }

    @Test
    fun each_colour_is_drawn_on_its_own_part_of_the_sidebar() = runComposeUiTest {
        setContent { Page { Console(selected = "crashes", colors = OWN) } }
        val sidebar = drawnAs(SIDEBAR)
        val all = bounds(SIDEBAR)
        assertEquals(OWN.container, sidebar[2, sidebar.height - 2], "the sidebar's fill")
        val current = drawnAs("$SIDEBAR.Item_crashes")
        assertEquals(OWN.selectedContainer, current[2, 2], "the current destination's fill")
        assertEquals(OWN.selectedContent, inkOf("Crashes"))
        assertEquals(OWN.content, inkOf("Quality"))
        // On a fill of the caller's a destination that is not the current one is told by the rows' own colour.
        assertEquals(OWN.content, inkOf("Overview"))
        assertEquals(OWN.content.faint(), inkOf("Archive"))
        // The line between the two groups, the room of a row's gap under the first group's last row.
        val line = (bounds("$SIDEBAR.Item_projects").bottom - all.top).toInt() + GAP_PX
        assertEquals(OWN.divider, sidebar[sidebar.width / 2, line], "the line between the groups")
        assertEquals(OWN.container, sidebar[sidebar.width / 2, line - 1], "over the line")
        assertEquals(OWN.container, sidebar[sidebar.width / 2, line + HAIRLINE_PX], "under the line")
        val theme = LIGHT_THEME
        assertFalse(sidebar.shows(theme.surface) || sidebar.shows(theme.divider), "the theme's fill or its line")
        assertFalse(sidebar.shows(theme.primary.container), "the theme's fill for the current destination")
    }

    /**
     * The line down an open section's destinations is at the middle of where the section's icon is, with a tick from
     * it to each destination, at the middle of the destination's row. The current destination's fill covers its piece.
     */
    @Test
    fun an_open_section_has_a_line_down_its_destinations_and_a_tick_to_each() = runComposeUiTest {
        setContent { Page { Console(selected = "crashes", colors = OWN) } }
        val sidebar = drawnAs(SIDEBAR)
        val all = bounds(SIDEBAR)
        val other = bounds("$SIDEBAR.Item_networks")
        val middle = (other.center.y - all.top).toInt()
        val top = (other.top - all.top).toInt()
        assertEquals(OWN.divider, sidebar[GUIDE_PX, top + 2], "the line beside a destination, over its tick")
        assertEquals(OWN.divider, sidebar[GUIDE_PX + TICK_PX / 2, middle], "the tick")
        assertEquals(OWN.divider, sidebar[GUIDE_PX + TICK_PX - 2, middle], "the tick's end")
        assertEquals(OWN.container, sidebar[GUIDE_PX + TICK_PX + 2, middle], "past the tick")
        assertEquals(OWN.container, sidebar[GUIDE_PX + TICK_PX / 2, top + 2], "beside the line, over the tick")
        // The line is a hairline: a pixel a side of its middle at this page's two pixels to a dp, and no more.
        assertEquals(OWN.container, sidebar[GUIDE_PX - 2, top + 2], "before the line")
        assertEquals(OWN.container, sidebar[GUIDE_PX + 2, top + 2], "after the line")
        val current = (bounds("$SIDEBAR.Item_crashes").center.y - all.top).toInt()
        assertEquals(OWN.selectedContainer, sidebar[GUIDE_PX, current], "the line under the current destination's fill")
        // A top-level row has neither: the line starts under its section. Over the section's icon, which is there.
        val section = (bounds("$SIDEBAR.Section_quality").top - all.top).toInt()
        assertEquals(OWN.container, sidebar[GUIDE_PX, section + OVER_THE_ICON_PX], "the line beside a section's row")
        // It runs to the foot of the section's last destination and no further.
        val foot = (bounds("$SIDEBAR.Item_archive").bottom - all.top).toInt()
        assertEquals(OWN.divider, sidebar[GUIDE_PX, foot - 2], "the line at the last destination's foot")
        val next = (bounds("$SIDEBAR.Section_billing").top - all.top).toInt()
        assertEquals(OWN.container, sidebar[GUIDE_PX, next + OVER_THE_ICON_PX], "the line beside the row under it")
    }

    @Test
    fun right_to_left_the_line_and_the_ticks_are_at_the_right() = runComposeUiTest {
        setContent {
            Page {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Console(selected = "crashes", colors = OWN)
                }
            }
        }
        val sidebar = drawnAs(SIDEBAR)
        val all = bounds(SIDEBAR)
        val other = bounds("$SIDEBAR.Item_networks")
        val middle = (other.center.y - all.top).toInt()
        val guide = sidebar.width - GUIDE_PX
        assertEquals(OWN.divider, sidebar[guide, (other.top - all.top).toInt() + 2], "the line")
        assertEquals(OWN.divider, sidebar[guide - TICK_PX / 2, middle], "the tick, towards the left")
        assertEquals(OWN.container, sidebar[guide + TICK_PX / 2, middle], "the other side of the line")
        assertEquals(OWN.container, sidebar[GUIDE_PX, middle], "the left, where the line is left to right")
    }

    /**
     * A current destination that cannot be pressed is on the theme's disabled fill, in what the theme draws on it,
     * whatever the sidebar's own colours are. [TOLD_APART] tells both from the roles the light theme gives the same.
     */
    @Test
    fun a_current_destination_that_cannot_be_pressed_is_the_theme_s_disabled_pair() = runComposeUiTest {
        setContent { Page(colors = TOLD_APART) { Console(selected = "archive", colors = OWN) } }
        val row = drawnAs("$SIDEBAR.Item_archive")
        assertEquals(TOLD_APART.disabledContainer, row[2, 2], "its fill")
        assertEquals(TOLD_APART.disabledContent, inkOf("Archive"))
        assertFalse(row.shows(OWN.selectedContainer), "the sidebar's own fill for the current destination")
    }

    /**
     * The header and the footer are given no colour on the theme's own ground, where a text and an icon have their
     * own, whatever is around the sidebar; on a fill of the caller's, and where the caller gave one, the rows' colour.
     */
    @Test
    fun the_header_and_the_footer_are_given_the_rows_colour_on_a_fill_and_none_on_a_ground() = runComposeUiTest {
        val given = mutableMapOf<String, Color>()
        val sidebars = mapOf(
            "ground" to null,
            "filled" to SidebarColors(container = TOLD_APART.primary.color),
            "written" to SidebarColors(content = OWN_AMBER)
        )
        setContent {
            TestTheme(colors = TOLD_APART) {
                ProvidePantrixContentColor(OWN_PINK) {
                    sidebars.forEach { (name, colors) ->
                        Console(
                            colors = colors,
                            header = { given["$name header"] = LocalPantrixContentColor.current },
                            footer = { given["$name footer"] = LocalPantrixContentColor.current }
                        )
                    }
                }
            }
        }
        val onPrimary = TOLD_APART.primary.onColor
        val expected = mapOf(
            "ground header" to Color.Unspecified,
            "ground footer" to Color.Unspecified,
            "filled header" to onPrimary,
            "filled footer" to onPrimary,
            "written header" to OWN_AMBER,
            "written footer" to OWN_AMBER
        )
        assertEquals(expected, given)
    }

    /**
     * The line under the header, the one over the pinned destinations and the one over the footer are the divider's,
     * as the line between two groups is: four lines across the sidebar, a hairline each, and none in the theme's.
     */
    @Test
    fun the_lines_at_the_header_the_pinned_destinations_and_the_footer_are_the_divider_s() = runComposeUiTest {
        setContent {
            Page {
                Console(
                    colors = OWN,
                    header = { Box(Modifier.fillMaxWidth().height(SLOT)) },
                    footerItems = listOf(SidebarItem("settings", "Settings", PantrixIcons.Menu)),
                    footer = { Box(Modifier.fillMaxWidth().height(SLOT)) }
                )
            }
        }
        val sidebar = drawnAs(SIDEBAR)
        val all = bounds(SIDEBAR)
        val middle = sidebar.width / 2
        val lines = (0 until sidebar.height).filter { y -> sidebar[middle, y] == OWN.divider }
        val pinned = (bounds("$SIDEBAR.Item_settings").top - all.top).toInt()
        val footer = (bounds("$SIDEBAR.Item_settings").bottom - all.top).toInt() + GAP_PX
        val expected = listOf(SLOT_PX, pinned - GAP_PX - HAIRLINE_PX, footer).flatMap { it until it + HAIRLINE_PX }
        // The line between the two groups is among them, wherever the rows' room has left it.
        assertEquals(expected, lines.filter { it in expected }, "the lines under the header and over the two below")
        assertEquals(expected.size + HAIRLINE_PX, lines.size, "the lines across the sidebar: $lines")
        assertFalse(sidebar.shows(LIGHT_THEME.divider), "a line in the theme's colour")
    }

    /** One group has no line to draw, and neither has a sidebar without a header, pinned destinations and a footer. */
    @Test
    fun a_sidebar_of_one_group_draws_no_line() = runComposeUiTest {
        setContent {
            Page(colors = TOLD_APART) {
                Console(groups = listOf(SidebarGroup(OVERVIEW, PROJECTS)), key = "one")
                Console(groups = listOf(SidebarGroup(OVERVIEW), SidebarGroup(), SidebarGroup(PROJECTS)), key = "two")
            }
        }
        assertFalse(drawnAs("Sidebar_one").shows(TOLD_APART.divider), "a line in a sidebar of one group")
        val two = drawnAs("Sidebar_two")
        val lines = assertNotNull(two.boundsOf(TOLD_APART.divider), "no line between two groups")
        // A group that holds nothing is no group: one line between the two that hold something, a hairline tall.
        assertEquals(HAIRLINE_PX, lines.height, "the lines between the groups")
        assertEquals(two.width, lines.width, "the line's width")
    }

    private fun ComposeUiTest.bounds(tag: String): Rect = onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot
}

/** A sidebar of two groups, the second with an open section and a closed one that cannot be pressed. */
@Composable
private fun Console(
    selected: String? = "overview",
    colors: SidebarColors? = null,
    groups: List<SidebarGroup> = GROUPS,
    header: (@Composable ColumnScope.() -> Unit)? = null,
    footerItems: List<SidebarItem> = emptyList(),
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    key: String = "main"
) {
    Box(Modifier.height(SCENE_HEIGHT)) {
        PantrixSidebar(
            groups = groups,
            selected = selected,
            onSelect = {},
            expanded = setOf("quality"),
            onExpandedChange = {},
            adaptive = false,
            style = SQUARE,
            colors = colors,
            header = header,
            footerItems = footerItems,
            footer = footer,
            tagKey = key
        )
    }
}

private val OVERVIEW = SidebarItem("overview", "Overview", PantrixIcons.Star)
private val PROJECTS = SidebarItem("projects", "Projects", PantrixIcons.Folder)
private val QUALITY = SidebarItem(
    key = "quality",
    label = "Quality",
    icon = PantrixIcons.Search,
    children = listOf(
        SidebarItem("crashes", "Crashes"),
        SidebarItem("networks", "Networks"),
        SidebarItem("archive", "Archive", enabled = false)
    )
)
private val BILLING = SidebarItem(
    key = "billing",
    label = "Billing",
    icon = PantrixIcons.Calendar,
    children = listOf(SidebarItem("invoices", "Invoices")),
    enabled = false
)
private val GROUPS = listOf(SidebarGroup(OVERVIEW, PROJECTS), SidebarGroup(QUALITY, BILLING))

private const val SIDEBAR = "Sidebar_main"

/** Tall enough for every row of [GROUPS] with one section open, and lower than the test's window on [Page]. */
private val SCENE_HEIGHT = 376.dp

/**
 * A page for looking at what a sidebar is drawn in: [COLOR_PAGE] behind it and two pixels to a dp, so that a hairline
 * covers whole pixels and a whole sidebar is inside the test's window, with sidebars side by side.
 */
@Composable
private fun Page(
    colors: PantrixColors = LIGHT_THEME,
    content: @Composable RowScope.() -> Unit
) {
    TestTheme(colors = colors) {
        CompositionLocalProvider(LocalDensity provides Density(PAGE_PIXELS)) {
            Row(modifier = Modifier.background(COLOR_PAGE), content = content)
        }
    }
}

private const val PAGE_PIXELS = 2f

/** A header's and a footer's height in the lines' test, and in the page's pixels. */
private val SLOT = 40.dp
private const val SLOT_PX = 80

/** What the theme's colours make of a sidebar that is given none, in [TOLD_APART]. */
private val THEME = SidebarPaint(
    container = TOLD_APART.surface,
    content = TOLD_APART.textPrimary,
    quiet = TOLD_APART.textSecondary,
    selectedContainer = TOLD_APART.primary.container,
    selectedContent = TOLD_APART.primary.onContainer,
    disabled = TOLD_APART.textDisabled,
    divider = TOLD_APART.divider,
    slots = Color.Unspecified,
    disabledContainer = TOLD_APART.disabledContainer,
    disabledContent = TOLD_APART.disabledContent,
    marker = TOLD_APART.primary.color,
    // The theme's ring, on the theme's ground and on its own fill of the current row.
    ring = TOLD_APART.focusRing,
    selectedRing = TOLD_APART.focusRing
)

/** The same on the brand's own fill, before what is written on it. */
private val ON_PRIMARY = THEME.copy(container = TOLD_APART.primary.color)

/**
 * [this] with what follows from the rows' colour on a fill that is no ground of the theme's, where the rows are
 * written in [content]: the quiet rows and the rail's mark in it, and a disabled row and the lines in a share of it.
 */
private fun SidebarPaint.written(content: Color): SidebarPaint = copy(
    content = content,
    quiet = content,
    disabled = content.faint(),
    divider = content.asALine(),
    slots = content,
    marker = content,
    // No ring is named on such a fill: a row's ring is its own ink.
    ring = Color.Unspecified,
    selectedRing = Color.Unspecified
)

/** A colour for each part of a sidebar, every one unlike the others and unlike the theme's. */
private val OWN = SidebarColors(
    container = OWN_PURPLE,
    content = OWN_AMBER,
    selectedContainer = OWN_TEAL,
    selectedContent = OWN_ORANGE,
    divider = OWN_BROWN,
    marker = OWN_PINK
)

/** Each colour given by itself. */
private val GIVEN = listOf(
    SidebarColors(container = OWN.container),
    SidebarColors(content = OWN.content),
    SidebarColors(selectedContainer = OWN.selectedContainer),
    SidebarColors(selectedContent = OWN.selectedContent),
    SidebarColors(divider = OWN.divider),
    SidebarColors(marker = OWN.marker)
)

/** Square corners, so that a row's fill reaches the row's own corners. */
private val SQUARE = SidebarStyle(shape = ShapeSpec.Fixed(RectangleShape))

/** How much of the rows' colour a disabled row keeps on a fill of the caller's. */
private const val DISABLED_SHARE = 0.38f

private fun Color.faint(): Color = copy(alpha = alpha * DISABLED_SHARE)

/**
 * The Android preset on [Page], at two pixels to a dp: a 12dp padding outside a row's fill and again inside it, a
 * 20dp icon, a 12dp gap between an icon and a label, which is also how far a tick reaches, and an 8dp room over and
 * under the line between two groups.
 */
private const val PADDING_PX = 24
private const val ICON_PX = 40
private const val TICK_PX = 24
private const val GAP_PX = 16
private const val HAIRLINE_PX = 2

/** The line down a section's destinations, from the sidebar's start: the two paddings and half an icon. */
private const val GUIDE_PX = PADDING_PX * 2 + ICON_PX / 2

/** Under a row's top and over the icon in its middle. */
private const val OVER_THE_ICON_PX = 6

/** Where a row's icon is, in the row as it is drawn: its padding in, in the middle of its height. */
private fun PixelMap.iconsPlace(): IntRect =
    IntRect(PADDING_PX, (height - ICON_PX) / 2, PADDING_PX + ICON_PX, (height + ICON_PX) / 2)

/** Where a section's chevron is: an icon wide, its padding in from the row's end. */
private fun PixelMap.chevronsPlace(): IntRect =
    IntRect(width - PADDING_PX - ICON_PX, (height - ICON_PX) / 2, width - PADDING_PX, (height + ICON_PX) / 2)
