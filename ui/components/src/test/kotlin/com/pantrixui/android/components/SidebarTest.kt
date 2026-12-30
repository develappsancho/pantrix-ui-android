package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.navigation.sidebar.PantrixSidebar
import com.pantrixui.android.components.navigation.sidebar.SidebarColors
import com.pantrixui.android.components.navigation.sidebar.SidebarGroup
import com.pantrixui.android.components.navigation.sidebar.SidebarItem
import com.pantrixui.android.components.navigation.sidebar.SidebarStyle
import com.pantrixui.android.components.navigation.sidebar.stepHeavier
import com.pantrixui.android.foundation.a11y.PantrixPlatform
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.foundation.token.typography.PantrixTypography
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * A sidebar is the column of an app's destinations: tabs of which one is the current, sections that open in place,
 * a line between its groups, and a header, pinned destinations and a footer around the rows that scroll. Where the
 * app is and which sections are open are the caller's, and a press only asks.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every behaviour of the sidebar: its groups, its rows, its children, its keys.
class SidebarTest {
    /** A titled group opens with its title, over its first row, in capitals by the rules of the theme's language. */
    @Test
    fun a_titled_group_opens_with_its_title_over_its_rows_in_the_language_s_capitals() = runComposeUiTest {
        setContent {
            TestTheme(locale = PantrixLocale.Turkish) {
                Console(
                    groups = listOf(
                        SidebarGroup(listOf(OVERVIEW, PROJECTS), title = "Başlarken"),
                        SidebarGroup(listOf(QUALITY, ANALYTICS), title = "Bileşenler")
                    )
                )
            }
        }
        val first = onNodeWithText("BAŞLARKEN").assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        // A Turkish "i" is a dotted capital.
        val second = onNodeWithText("BİLEŞENLER").assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        val firstTitle = first.fetchSemanticsNode().boundsInRoot
        val secondTitle = second.fetchSemanticsNode().boundsInRoot
        assertTrue(firstTitle.bottom <= bounds(item("overview")).top, "the first title is over its first row")
        assertTrue(bounds(item("projects")).bottom <= secondTitle.top, "the second is under the rows before it")
        assertTrue(secondTitle.bottom <= bounds(section("quality")).top, "and over its own first row")
        // The title starts where a row's content does, inside its fill.
        assertEquals(bounds(item("overview")).left + dp(PADDING), firstTitle.left, HALF_A_PIXEL)
    }

    /** A rail has no room for a title: it draws the line between the groups there, and no words. */
    @Test
    fun a_rail_draws_no_title() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixSidebar(
                    groups = listOf(
                        SidebarGroup(listOf(OVERVIEW, PROJECTS), title = "Workspace"),
                        SidebarGroup(listOf(ANALYTICS), title = "Insights")
                    ),
                    selected = "overview",
                    onSelect = {},
                    expanded = emptySet(),
                    onExpandedChange = {},
                    collapsed = true,
                    adaptive = false,
                    tagKey = "main"
                )
            }
        }
        onNodeWithTag(item("overview")).assertExists()
        onAllNodesWithText("WORKSPACE").assertCountEquals(0)
        onAllNodesWithText("INSIGHTS").assertCountEquals(0)
    }

    @Test
    fun destinations_are_tabs_that_say_which_is_the_current_one() = runComposeUiTest {
        setContent { TestTheme { Console(selected = "crashes", open = setOf("quality")) } }
        val tab = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)
        onNodeWithTag(item("overview")).assert(tab).assertIsNotSelected().assertTextEquals("Overview")
        onNodeWithTag(item("crashes")).assert(tab).assertIsSelected()
        onNodeWithTag(item("networks")).assert(tab).assertIsNotSelected()
        onNodeWithTag(section("quality")).assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        onNodeWithTag(section("quality")).assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Selected))
    }

    /** Navigation is the app's: a press says where to go, and the sidebar shows what it is told. */
    @Test
    fun a_press_asks_for_a_destination_and_changes_nothing_by_itself() = runComposeUiTest {
        val asked = mutableListOf<String>()
        val opened = mutableListOf<Set<String>>()
        setContent {
            TestTheme {
                Box(Modifier.height(HEIGHT)) {
                    PantrixSidebar(
                        groups = GROUPS,
                        selected = "overview",
                        onSelect = { asked += it },
                        expanded = emptySet(),
                        onExpandedChange = { opened += it },
                        adaptive = false,
                        tagKey = "main"
                    )
                }
            }
        }
        onNodeWithTag(item("projects")).performClick()
        assertEquals(listOf("projects"), asked)
        onNodeWithTag(item("overview")).assertIsSelected()
        onNodeWithTag(item("projects")).assertIsNotSelected()
        onNodeWithTag(section("quality")).performClick()
        assertEquals(listOf(setOf("quality")), opened)
        assertEquals(listOf("projects"), asked, "a section is no destination")
        onNodeWithTag(item("crashes")).assertDoesNotExist()
    }

    @Test
    fun a_section_opens_and_closes_in_place_and_a_closed_one_composes_nothing_of_what_it_holds() = runComposeUiTest {
        setContent { TestTheme { Console() } }
        onNodeWithTag(item("crashes")).assertDoesNotExist()
        onNodeWithText("Crashes", useUnmergedTree = true).assertDoesNotExist()
        val under = bounds(section("analytics")).top
        onNodeWithTag(section("quality")).performClick()
        // Its destinations are under it, in their order, and the rows after it move down by them.
        val quality = bounds(section("quality"))
        val rows = listOf("crashes", "networks", "archive").map { bounds(item(it)) }
        assertEquals(quality.bottom, rows.first().top, "the first destination's top")
        assertEquals(rows.map { it.top }.sorted(), rows.map { it.top }, "the destinations' order")
        assertEquals(rows.last().bottom, bounds(section("analytics")).top, "the next section's top")
        onNodeWithTag(section("quality")).performClick()
        onNodeWithTag(item("crashes")).assertDoesNotExist()
        assertEquals(under, bounds(section("analytics")).top, "the next section, after the one over it closed")
    }

    @Test
    fun opening_a_section_closes_the_one_that_was_open_unless_told_otherwise() = runComposeUiTest {
        var single by mutableStateOf(true)
        val asked = mutableListOf<Set<String>>()
        setContent { TestTheme { Console(singleExpanded = single, onExpandedChange = { asked += it }) } }
        onNodeWithTag(section("quality")).performClick()
        onNodeWithTag(section("analytics")).performClick()
        assertEquals(listOf(setOf("quality"), setOf("analytics")), asked)
        onNodeWithTag(item("crashes")).assertDoesNotExist()
        onNodeWithTag(item("events")).assertIsDisplayed()

        single = false
        waitForIdle()
        onNodeWithTag(section("quality")).performClick()
        assertEquals(setOf("analytics", "quality"), asked.last())
        onNodeWithTag(item("crashes")).assertIsDisplayed()
        onNodeWithTag(item("events")).assertIsDisplayed()
        onNodeWithTag(section("analytics")).performClick()
        assertEquals(setOf("quality"), asked.last(), "closing one leaves the other open")
    }

    /** A screen reader is told that a section can be opened, or closed, and does either without a press. */
    @Test
    fun a_section_says_whether_it_is_open_and_a_screen_reader_can_open_and_close_it() = runComposeUiTest {
        setContent { TestTheme { Console() } }
        val expands = SemanticsMatcher.keyIsDefined(SemanticsActions.Expand)
        val collapses = SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse)
        onNodeWithTag(section("quality")).assert(expands).assert(!collapses)
        onNodeWithTag(section("quality")).performSemanticsAction(SemanticsActions.Expand)
        onNodeWithTag(item("crashes")).assertIsDisplayed()
        onNodeWithTag(section("quality")).assert(collapses).assert(!expands)
        val said = onNodeWithTag(section("quality")).fetchSemanticsNode().config[SemanticsActions.Collapse].action
        assertTrue(runOnUiThread { checkNotNull(said)() }, "the action says that nothing was done")
        waitForIdle()
        onNodeWithTag(item("crashes")).assertDoesNotExist()
        // One that cannot be pressed offers neither.
        onNodeWithTag(section("billing")).assert(!expands).assert(!collapses)
    }

    /** The action a section offers tells TalkBack whether it is open, and the section adds no words to that. */
    @Test
    fun a_section_adds_no_words_to_what_its_action_says() = runComposeUiTest {
        setContent { TestTheme { Console(open = setOf("quality")) } }
        val said = listOf("quality", "analytics").map { key ->
            onNodeWithTag(section(key)).fetchSemanticsNode().config
                .getOrElseNullable(SemanticsProperties.StateDescription) { null }
        }
        assertEquals(listOf(null, null), said, "what the sections say")
    }

    @Test
    fun a_row_that_cannot_be_pressed_says_so_and_does_nothing() = runComposeUiTest {
        val asked = mutableListOf<String>()
        val opened = mutableListOf<Set<String>>()
        setContent {
            TestTheme {
                Row {
                    Console(open = setOf("quality"), onSelect = { asked += it }, onExpandedChange = { opened += it })
                    Console(open = setOf("billing"), key = "open", onExpandedChange = { opened += it })
                }
            }
        }
        onNodeWithTag(item("archive")).assertIsNotEnabled().performClick()
        onNodeWithTag(section("billing")).assertIsNotEnabled().performClick()
        assertEquals(emptyList(), asked)
        assertEquals(emptyList(), opened)
        onNodeWithTag(item("invoices")).assertDoesNotExist()
        onNodeWithTag(item("crashes")).assertIsEnabled()
        onNodeWithTag(section("quality")).assertIsEnabled()
        // A section that cannot be pressed stays as the caller has it: open here, with its destination to press.
        onNodeWithTag("Sidebar_open.Section_billing").assertIsNotEnabled().performClick()
        assertEquals(emptyList(), opened)
        onNodeWithTag("Sidebar_open.Item_invoices").assertIsDisplayed().assertIsEnabled()
    }

    @Test
    fun the_keyboard_moves_from_row_to_row_and_presses_the_one_it_is_on() = runComposeUiTest {
        val asked = mutableListOf<String>()
        setKeyboardContent { TestTheme { Console(onSelect = { asked += it }) } }
        onNodeWithTag(item("overview")).requestFocus()
        onNodeWithTag(item("overview")).performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag(item("projects")).assertIsFocused().performKeyInput { pressKey(Key.Enter) }
        assertEquals(listOf("projects"), asked)
        onNodeWithTag(item("projects")).performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag(section("quality")).assertIsFocused().performKeyInput { pressKey(Key.Spacebar) }
        onNodeWithTag(item("crashes")).assertIsDisplayed()
        onNodeWithTag(section("quality")).performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag(item("crashes")).assertIsFocused()
    }

    @Test
    fun rows_are_named_inside_the_sidebar_s_tag_and_by_their_keys_alone_without_one() = runComposeUiTest {
        val reports = SidebarItem("reports", "Reports", tagKey = "monthly")
        setContent {
            TestTheme {
                Row {
                    Console(open = setOf("quality"), groups = GROUPS + SidebarGroup(reports))
                    Console(open = setOf("quality"), key = null)
                }
            }
        }
        onNodeWithTag("Sidebar_main").assertIsDisplayed()
        onNodeWithTag("Sidebar_main.Item_overview").assertIsDisplayed()
        onNodeWithTag("Sidebar_main.Section_quality").assertIsDisplayed()
        onNodeWithTag("Sidebar_main.Item_crashes").assertIsDisplayed()
        // An item's own key for automation goes before its key.
        onNodeWithTag("Sidebar_main.Item_monthly").assertIsDisplayed()
        onNodeWithTag("Sidebar_main.Item_reports").assertDoesNotExist()
        onNodeWithTag("Item_overview").assertIsDisplayed()
        onNodeWithTag("Section_quality").assertIsDisplayed()
        onNodeWithTag("Item_crashes").assertIsDisplayed()
    }

    @Test
    fun a_press_is_reported_by_the_row_s_key_and_never_by_its_label() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setContent { TestTheme(analytics = analytics) { Console() } }
        assertTrue(analytics.events.isEmpty(), "a sidebar that was only shown reported ${analytics.events}")
        onNodeWithTag(item("projects")).performClick()
        onNodeWithTag(section("quality")).performClick()
        onNodeWithTag(section("quality")).performClick()
        assertEquals(listOf("Sidebar"), analytics.events.map { it.component }.distinct())
        assertEquals(listOf("Sidebar_main"), analytics.events.map { it.testTag }.distinct())
        assertEquals(
            listOf(
                "select" to mapOf("destination" to "projects", "collapsed" to "false"),
                "expand" to mapOf("section" to "quality"),
                "collapse" to mapOf("section" to "quality")
            ),
            analytics.events.map { it.action to it.props }
        )
    }

    /** What the caller asks for can change, and so can what is open, under rows that stay as they are. */
    @Test
    fun a_press_calls_what_the_caller_asks_for_now_and_reads_the_sections_that_are_open_now() = runComposeUiTest {
        val asked = mutableListOf<String>()
        var later by mutableStateOf(false)
        setContent {
            val first: (String) -> Unit = { asked += "first $it" }
            val second: (String) -> Unit = { asked += "second $it" }
            val firstOpen: (Set<String>) -> Unit = { asked += "first $it" }
            val secondOpen: (Set<String>) -> Unit = { asked += "second ${it.sorted()}" }
            TestTheme {
                Box(Modifier.height(HEIGHT)) {
                    PantrixSidebar(
                        groups = GROUPS,
                        selected = "overview",
                        onSelect = if (later) second else first,
                        expanded = if (later) setOf("quality") else emptySet(),
                        onExpandedChange = if (later) secondOpen else firstOpen,
                        adaptive = false,
                        singleExpanded = !later,
                        tagKey = "main"
                    )
                }
            }
        }
        later = true
        waitForIdle()
        onNodeWithTag(item("projects")).performClick()
        onNodeWithTag(section("analytics")).performClick()
        assertEquals(listOf("second projects", "second [analytics, quality]"), asked)
    }

    /** Where the theme reports to can change under a sidebar that stays as it is: a press goes there. */
    @Test
    fun a_press_is_reported_to_where_the_theme_reports_now() = runComposeUiTest {
        val before = RecordingAnalytics()
        val after = RecordingAnalytics()
        var moved by mutableStateOf(false)
        setContent { TestTheme(analytics = if (moved) after else before) { Console() } }
        moved = true
        waitForIdle()
        onNodeWithTag(item("projects")).performClick()
        assertTrue(before.events.isEmpty(), "reported to where the theme reported before: ${before.events}")
        assertEquals(listOf("select"), after.events.map { it.action })
    }

    /**
     * The sidebar is as wide as its style says and as tall as it is given; a row's fill is the style's padding in from
     * both edges whatever the row's level, and as tall as its level's rows are or as Android's touch target, whichever
     * is more; a top-level name starts after the icon, and one inside a section the style's indent in.
     */
    @Test
    fun a_sidebar_and_its_rows_are_as_large_as_the_style_and_the_touch_target_say() = runComposeUiTest {
        setContent { TestTheme { Console(open = setOf("quality")) } }
        run {
            val style = SidebarStyle.preset
            val target = PantrixPlatform().minTouchTarget
            val padding = dp(style.horizontalPadding)
            val all = bounds(SIDEBAR)
            assertEquals(dp(style.width) to dp(HEIGHT), all.width to all.height, "the sidebar")
            val top = bounds(item("overview"))
            assertEquals(padding, top.left - all.left, HALF_A_PIXEL, "a row's start")
            assertEquals(padding, all.right - top.right, HALF_A_PIXEL, "a row's end")
            assertEquals(dp(max(style.rowHeight, target)), top.height, HALF_A_PIXEL, "a row's height")
            assertEquals(dp(ROOM_OVER_THE_ROWS), top.top - all.top, HALF_A_PIXEL, "over the first row")
            val name = dp(style.horizontalPadding * 2 + style.iconSize.onOwnScale + style.iconGap)
            assertEquals(name, textBounds("Overview").left - all.left, HALF_A_PIXEL, "a name's start")
            assertEquals(top.center.y, textBounds("Overview").center.y, ONE_PIXEL, "a name's line")
            val section = bounds(section("quality"))
            assertEquals(top.left to top.right, section.left to section.right, "a section's row")
            assertEquals(top.height, section.height, HALF_A_PIXEL, "a section's height")
            val inside = bounds(item("crashes"))
            assertEquals(top.left to top.right, inside.left to inside.right, "a row inside a section")
            assertEquals(dp(max(style.childRowHeight, target)), inside.height, HALF_A_PIXEL, "its height")
            val indented = dp(style.horizontalPadding * 2 + style.childIndent)
            assertEquals(indented, textBounds("Crashes").left - all.left, HALF_A_PIXEL, "its name")
        }
    }

    @Test
    fun groups_have_a_line_and_its_room_between_them_and_the_rows_of_a_group_stand_together() = runComposeUiTest {
        setContent { TestTheme { Console() } }
        assertEquals(bounds(item("overview")).bottom, bounds(item("projects")).top, "two rows of a group")
        val between = bounds(section("quality")).top - bounds(item("projects")).bottom
        assertEquals(dp(ROOM_AROUND_A_LINE) * 2 + dp(HAIRLINE), between, HALF_A_PIXEL, "between two groups")
    }

    /**
     * The header and the footer are the sidebar's ends and stay there, a line under the one and over the other. The
     * rows between them scroll: one that is out of sight is brought in, and the header has not moved.
     */
    @Test
    fun the_header_and_the_footer_stay_and_the_rows_between_them_scroll() = runComposeUiTest {
        setContent {
            TestTheme {
                Console(
                    open = setOf("quality"),
                    header = { Box(Modifier.fillMaxWidth().height(SLOT).testTag("header")) },
                    footer = { Box(Modifier.fillMaxWidth().height(SLOT).testTag("footer")) },
                    height = SHORT
                )
            }
        }
        val all = bounds(SIDEBAR)
        val header = unmergedBounds("header")
        val footer = unmergedBounds("footer")
        assertEquals(all.top to all.bottom, header.top to footer.bottom, "the sidebar's two ends")
        assertEquals(all.width, header.width, "the header's width")
        val first = bounds(item("overview"))
        assertEquals(dp(HAIRLINE) + dp(ROOM_OVER_THE_ROWS), first.top - header.bottom, HALF_A_PIXEL, "under the header")
        // The last row is past the footer's line until it is scrolled to.
        assertTrue(topOf(section("billing")) >= footer.top - dp(HAIRLINE), "the last row is in sight already")
        onNodeWithTag(section("billing")).assertIsNotDisplayed().performScrollTo()
        waitForIdle()
        // It stops at the footer's line: the room over and under the rows scrolls with them.
        val last = bounds(section("billing"))
        assertEquals(dp(TOUCH_TARGET), last.height, "the last row, scrolled to, is cut")
        assertEquals(footer.top - dp(HAIRLINE), last.bottom, HALF_A_PIXEL, "where the last row stops")
        assertEquals(header, unmergedBounds("header"), "the header, after the rows were scrolled")
        assertEquals(footer, unmergedBounds("footer"), "the footer")
        assertTrue(topOf(item("overview")) < first.top, "the first row has not moved")
        onNodeWithTag(item("overview")).assertIsNotDisplayed()
    }

    /** A style that says so leaves the line under the header out, on the column and on the rail, and no other line. */
    @Test
    fun a_style_leaves_out_the_line_under_the_header() = runComposeUiTest {
        var collapsed by mutableStateOf(false)
        var divider by mutableStateOf<Boolean?>(null)
        setContent {
            TestTheme {
                Console(
                    collapsed = collapsed,
                    header = { Box(Modifier.fillMaxWidth().height(SLOT).testTag("header")) },
                    footer = { Box(Modifier.fillMaxWidth().height(SLOT).testTag("footer")) },
                    footerItems = listOf(SETTINGS),
                    style = SidebarStyle(headerDivider = divider)
                )
            }
        }

        fun rooms(): Pair<Float, Float> {
            waitForIdle()
            val under = bounds(item("overview")).top - unmergedBounds("header").bottom
            return under to unmergedBounds("footer").top - bounds(item("settings")).bottom
        }
        listOf(false, true).forEach { rail ->
            collapsed = rail
            divider = null
            val (under, over) = rooms()
            divider = false
            assertEquals(under - dp(HAIRLINE) to over, rooms(), "the header's line alone, on the rail: $rail")
        }
    }

    /**
     * Pinned destinations are under the rows and over the footer, a line over them, and stay there as the rows
     * scroll. They are destinations as the others are.
     */
    @Test
    fun pinned_destinations_stand_under_the_rows_and_are_destinations() = runComposeUiTest {
        val asked = mutableListOf<String>()
        setContent {
            TestTheme {
                Console(
                    open = setOf("quality"),
                    footerItems = listOf(SETTINGS, HELP),
                    footer = { Box(Modifier.fillMaxWidth().height(SLOT).testTag("footer")) },
                    height = SHORT,
                    onSelect = { asked += it }
                )
            }
        }
        val footer = unmergedBounds("footer")
        val settings = bounds(item("settings"))
        val help = bounds(item("help"))
        assertEquals(settings.bottom, help.top, "the two pinned destinations")
        val room = dp(ROOM_OVER_THE_ROWS)
        assertEquals(room + dp(HAIRLINE), footer.top - help.bottom, HALF_A_PIXEL, "between them and the footer")
        assertEquals(bounds(item("overview")).left to bounds(item("overview")).right, settings.left to settings.right)
        onNodeWithTag(item("help")).assertIsNotSelected().performClick().assertIsSelected()
        assertEquals(listOf("help"), asked)
        onNodeWithTag(section("billing")).performScrollTo()
        waitForIdle()
        assertEquals(settings, bounds(item("settings")), "a pinned destination, after the rows were scrolled")
        assertTrue(bounds(section("billing")).bottom <= settings.top - room, "the last row is under the pinned ones")
    }

    /**
     * A scaffold gives its side bar the window's insets at its edges. The rows stand clear of them and keep the
     * style's width beside one at the side; the sidebar's fill runs behind them.
     */
    @Test
    fun the_rows_stand_clear_of_the_insets_and_keep_their_width_and_the_fill_runs_behind_them() = runComposeUiTest {
        val insets = PaddingValues(start = INSET_AT_THE_SIDE, top = INSET_AT_THE_TOP, bottom = INSET_AT_THE_BOTTOM)
        setContent {
            TestTheme {
                Box(Modifier.background(COLOR_PAGE)) {
                    Console(
                        insets = insets,
                        footer = { Box(Modifier.fillMaxWidth().height(SLOT).testTag("footer")) }
                    )
                }
            }
        }
        val all = bounds(SIDEBAR)
        val row = bounds(item("overview"))
        assertEquals(dp(WIDTH) + dp(INSET_AT_THE_SIDE), all.width, HALF_A_PIXEL, "the sidebar's width")
        assertEquals(dp(INSET_AT_THE_SIDE) + dp(PADDING), row.left - all.left, HALF_A_PIXEL, "a row's start")
        assertEquals(dp(WIDTH) - dp(PADDING) * 2, row.width, HALF_A_PIXEL, "a row's width")
        assertEquals(dp(INSET_AT_THE_TOP) + dp(ROOM_OVER_THE_ROWS), row.top - all.top, HALF_A_PIXEL, "the first row")
        assertEquals(dp(INSET_AT_THE_BOTTOM), all.bottom - unmergedBounds("footer").bottom, HALF_A_PIXEL, "the footer")
        val drawn = drawnAs(SIDEBAR)
        assertEquals(LIGHT_THEME.surface, drawn[1, 1], "behind the insets at the top and the side")
        assertEquals(LIGHT_THEME.surface, drawn[drawn.width - 2, drawn.height - 2], "behind the inset at the bottom")
    }

    @Test
    fun right_to_left_a_row_starts_at_the_right() = runComposeUiTest {
        setContent { TestTheme(locale = PantrixLocale.Arabic) { Console(open = setOf("quality")) } }
        val all = bounds(SIDEBAR)
        val name = dp(PADDING * 2 + ICON + ICON_GAP)
        assertEquals(name, all.right - textBounds("Overview").right, HALF_A_PIXEL, "a name's start")
        assertEquals(dp(PADDING * 2 + CHILD_INDENT), all.right - textBounds("Crashes").right, HALF_A_PIXEL, "inside")
        // The chevron is at the row's other end: the left.
        val section = drawnAs(section("quality"))
        val chevron = section.region(dp(PADDING).toInt(), dp(ICON).toInt())
        assertNotEquals(setOf(LIGHT_THEME.surface), chevron.toSet(), "nothing is drawn at the row's left end")
    }

    /** A row is as tall as its name needs in a larger type, and a name too long for it is cut on its one line. */
    @Test
    fun a_larger_type_makes_a_row_taller_and_a_long_name_is_cut_on_one_line() = runComposeUiTest {
        val long = SidebarItem("long", LONG_NAME, PantrixIcons.Folder)
        setContent {
            TestTheme {
                Row {
                    CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = LARGE_TYPE)) {
                        Console(key = "large")
                    }
                    Console(groups = listOf(SidebarGroup(long)), key = "long")
                }
            }
        }
        val row = bounds("Sidebar_large.Item_overview")
        assertTrue(row.height > dp(TOUCH_TARGET), "a row in a type three times as large is $row")
        val name = onNodeWithText(LONG_NAME, useUnmergedTree = true)
        assertEquals(1, name.textLayout().lineCount, "the lines of a long name")
        assertTrue(name.textLayout().getLineEnd(0, visibleEnd = true) < LONG_NAME.length, "a long name is not cut")
        val place = name.fetchSemanticsNode().boundsInRoot
        val end = bounds("Sidebar_long.Item_long").right - dp(PADDING)
        assertEquals(end, place.right, HALF_A_PIXEL, "where a long name ends")
        assertEquals(dp(TOUCH_TARGET), bounds("Sidebar_long.Item_long").height, HALF_A_PIXEL, "its row")
    }

    /**
     * The current destination is written heavier than the others, and so is the section that holds it, open or
     * closed: a closed section still says where the app is. The size of the type is the label's for all of them.
     */
    @Test
    fun the_current_destination_and_the_section_that_holds_it_are_written_heavier() = runComposeUiTest {
        lateinit var typography: PantrixTypography
        setContent {
            TestTheme {
                typography = PantrixTheme.typography
                Row {
                    Console(selected = "crashes", open = setOf("quality"))
                    Console(selected = "crashes", key = "closed")
                    Console(selected = "overview", key = "top")
                }
            }
        }
        val label = typography.label
        assertNotEquals(FontWeight.SemiBold, label.fontWeight, "the label's own weight is the heavier one")
        val heavier = label.fontSize to FontWeight.SemiBold
        val plain = label.fontSize to label.fontWeight
        assertEquals(heavier, typeOf("Crashes"), "the current destination")
        assertEquals(heavier, typeOf("Quality"), "the section that holds it")
        assertEquals(plain, typeOf("Networks"), "another destination of that section")
        assertEquals(plain, typeOf("Analytics"), "a section that does not hold it")
        assertEquals(plain, typeOf("Overview"), "a top-level destination")
        assertEquals(heavier, typeOf("Quality", "Sidebar_closed"), "the section that holds it, closed")
        assertEquals(plain, typeOf("Analytics", "Sidebar_closed"), "another section beside it")
        // A top-level destination is in no section: none is written heavier for it.
        assertEquals(heavier, typeOf("Overview", "Sidebar_top"))
        assertEquals(plain, typeOf("Quality", "Sidebar_top"), "a section while the app is at the top level")
    }

    /**
     * A sidebar given types sets its rows' names and its groups' titles in them, the current destination and the
     * section that holds it a step heavier than the others. A colour in a type is not the text's: a name is in its
     * row's colour and a title in the quiet one.
     */
    @Test
    fun a_sidebar_given_types_sets_its_names_and_titles_in_them_the_current_one_a_step_heavier() = runComposeUiTest {
        lateinit var typography: PantrixTypography
        setContent {
            TestTheme {
                typography = PantrixTheme.typography
                Box(Modifier.height(HEIGHT)) {
                    PantrixSidebar(
                        groups = listOf(
                            SidebarGroup(listOf(OVERVIEW, PROJECTS), title = "Workspace"),
                            SidebarGroup(listOf(QUALITY, ANALYTICS), title = "Insights")
                        ),
                        selected = "crashes",
                        onSelect = {},
                        expanded = setOf("quality"),
                        onExpandedChange = {},
                        adaptive = false,
                        tagKey = "main",
                        textStyle = typography.body.copy(fontWeight = FontWeight.SemiBold, color = Color.Magenta),
                        titleTextStyle = typography.footnote.copy(fontWeight = FontWeight.ExtraBold)
                    )
                }
            }
        }
        val size = typography.body.fontSize
        assertEquals(size to FontWeight.Bold, typeOf("Crashes"), "the current destination")
        assertEquals(size to FontWeight.Bold, typeOf("Quality"), "the section that holds it")
        assertEquals(size to FontWeight.SemiBold, typeOf("Projects"), "another destination")
        val name = onNodeWithText("Projects", useUnmergedTree = true).textLayout().layoutInput.style
        assertNotEquals(Color.Magenta, name.color, "a name is in its row's colour")
        val title = onNodeWithText("WORKSPACE", useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(typography.footnote.fontSize to FontWeight.ExtraBold, title.fontSize to title.fontWeight)
    }

    @Test
    fun a_step_heavier_is_a_hundred_more_from_the_normal_weight_up_to_the_heaviest() {
        assertEquals(FontWeight.Medium, TextStyle().stepHeavier(), "a type of no weight is the normal one")
        assertEquals(FontWeight.SemiBold, TextStyle(fontWeight = FontWeight.Medium).stepHeavier())
        assertEquals(FontWeight.Bold, TextStyle(fontWeight = FontWeight.SemiBold).stepHeavier())
        assertEquals(FontWeight.Black, TextStyle(fontWeight = FontWeight.Black).stepHeavier(), "none is heavier")
    }

    /**
     * Rows that do not fit scroll, with Pantrix's scroll bar along the sidebar's end: a mouse that drags its thumb
     * scrolls them.
     */
    @Test
    fun rows_that_do_not_fit_scroll_and_a_mouse_that_drags_the_bar_s_thumb_scrolls_them() = runComposeUiTest {
        setContent { TestTheme { Console(open = setOf("quality"), height = 160.dp) } }
        val before = topOf(item("overview"))
        onNodeWithTag(SIDEBAR).performMouseInput {
            moveTo(Offset(width - THUMB_FROM_THE_EDGE_PX, THUMB_FROM_THE_TOP_PX))
            press()
            moveBy(Offset(0f, THUMB_DRAG_PX))
            moveBy(Offset(0f, THUMB_DRAG_PX))
            release()
        }
        waitForIdle()
        assertTrue(topOf(item("overview")) < before, "dragging the thumb scrolled the rows")
    }

    /**
     * Density scales the rows and the room in them: a spacious sidebar's rows are taller and further in. A call's own
     * style goes over the theme's, a field at a time.
     */
    @Test
    fun density_scales_the_rows_and_a_call_s_own_style_goes_over_the_theme_s() = runComposeUiTest {
        val spacious = PantrixDensity.Spacious
        setContent {
            TestTheme(density = spacious) {
                Row {
                    Console(open = setOf("quality"))
                    Console(open = setOf("quality"), style = OWN_STYLE, key = "own")
                }
            }
        }
        val style = SidebarStyle.preset
        val target = PantrixPlatform().scaled(spacious).minTouchTarget
        val all = bounds(SIDEBAR)
        val row = bounds(item("overview"))
        // A length of half a pixel is laid out as a whole one.
        val padding = (dp(style.horizontalPadding) * spacious.scale).roundToInt().toFloat()
        assertTrue(padding > dp(style.horizontalPadding), "a spacious density scales nothing")
        assertEquals(padding, row.left - all.left, HALF_A_PIXEL, "a row's start")
        assertEquals(dp(max(style.rowHeight * spacious.scale, target)), row.height, HALF_A_PIXEL, "a row's height")
        val inside = bounds(item("crashes")).height
        assertEquals(dp(max(style.childRowHeight * spacious.scale, target)), inside, HALF_A_PIXEL, "inside a section")
        assertEquals(dp(style.width), all.width, "the width, which is no air")
        val own = bounds("Sidebar_own")
        assertEquals(dp(OWN_WIDTH), own.width, "a width of the call's own")
        val text = unmergedTextIn("Sidebar_own.Item_crashes")
        assertEquals(padding * 2 + dp(OWN_INDENT), text.left - own.left, ONE_PIXEL, "an indent of the call's own")
        assertEquals(padding, bounds("Sidebar_own.Item_crashes").left - own.left, "the rest stays the theme's")
    }

    @Test
    fun the_sidebar_is_one_thing_to_walk_through() = runComposeUiTest {
        setContent { TestTheme { Console() } }
        onNodeWithTag(SIDEBAR).assert(SemanticsMatcher.expectValue(SemanticsProperties.IsTraversalGroup, true))
    }

    /**
     * The chevron is the theme's, an icon large, at the row's end: pointing down while the section is closed, and up
     * while it is open. The two sections are told to be so, for a press would leave a pointer over the row.
     */
    @Test
    fun a_section_s_chevron_points_down_and_turns_up_when_the_section_is_open() = runComposeUiTest {
        setContent {
            TestTheme {
                Row {
                    Console(key = "closed")
                    Console(open = setOf("quality"), key = "open")
                    listOf("down" to 0f, "up" to HALF_A_TURN).forEach { (name, turned) ->
                        Box(Modifier.testTag(name).background(LIGHT_THEME.surface)) {
                            PantrixIcon(
                                imageVector = PantrixIcons.ChevronDown,
                                contentDescription = null,
                                modifier = Modifier.rotate(turned),
                                size = ICON,
                                tint = LIGHT_THEME.textSecondary
                            )
                        }
                    }
                }
            }
        }
        val down = drawnAs("down").all()
        val up = drawnAs("up").all()
        assertNotEquals(down, up, "a chevron turned half round is the same chevron")
        assertAlike(down, drawnAs("Sidebar_closed.Section_quality").chevron(), "the chevron of a closed section")
        assertAlike(up, drawnAs("Sidebar_open.Section_quality").chevron(), "the chevron of an open section")
        assertAlike(down, drawnAs("Sidebar_open.Section_analytics").chevron(), "the one under it, which is closed")
    }

    /**
     * The two pictures are of one icon, pixel by pixel: Android draws an icon's soft edge in a row's layer a step of
     * one 255th apart from the same icon on its own.
     */
    private fun assertAlike(
        expected: List<Color>,
        actual: List<Color>,
        what: String
    ) {
        assertEquals(expected.size, actual.size, what)
        assertTrue(expected.indices.all { expected[it].isCloseTo(actual[it]) }, what)
    }

    /** The row under a pointer says which a press would choose; one that cannot be pressed says nothing. */
    @Test
    fun a_row_under_a_pointer_is_marked_and_one_that_cannot_be_pressed_is_not() = runComposeUiTest {
        setContent { TestTheme { Console(open = setOf("quality")) } }
        val surface = LIGHT_THEME.surface
        assertEquals(surface, drawnAs(item("projects"))[INSIDE, INSIDE], "a row at rest")
        onNodeWithTag(item("projects")).performMouseInput { moveTo(center) }
        waitForIdle()
        val marked = LIGHT_THEME.textSecondary.copy(alpha = HOVER_SHARE).compositeOver(surface)
        assertClose(marked, drawnAs(item("projects"))[INSIDE, INSIDE], "a row under a pointer")
        assertEquals(surface, drawnAs(item("projects"))[0, 0], "the mark runs past the row's round corner")
        assertEquals(surface, drawnAs(item("networks"))[INSIDE, INSIDE], "a row the pointer is not over")
        onNodeWithTag(item("archive")).performMouseInput { moveTo(center) }
        waitForIdle()
        assertEquals(surface, drawnAs(item("archive"))[INSIDE, INSIDE], "a row that cannot be pressed")
        assertEquals(surface, drawnAs(item("projects"))[INSIDE, INSIDE], "the row the pointer left")
    }

    /**
     * The row with the focus shows it by the theme's ring inside its own edges, as wide as the platform's: the rows
     * stand one under another, and a ring around one would go under the fill of the next and be cut where the rows
     * scroll.
     */
    @Test
    fun the_row_with_the_focus_has_a_ring_inside_its_edges() = runComposeUiTest {
        setKeyboardContent { TestTheme { Console() } }
        val ring = LIGHT_THEME.focusRing
        assertFalse(drawnAs(SIDEBAR).shows(ring), "a ring where nothing has the focus")
        onNodeWithTag(item("projects")).requestFocus()
        waitForIdle()
        val row = drawnAs(item("projects"))
        val middle = row.height / 2
        assertEquals(0 until row.width, row.columnsOf(ring, y = middle), "the ring at the row's two ends")
        assertClose(ring, row[RING_PX - 1, middle], "the ring's inner edge at the start")
        assertFalse(row[RING_PX, middle].isCloseTo(ring), "the ring is wider at the start than the platform's")
        assertClose(ring, row[row.width / 2, 0], "the ring at the top")
        assertClose(ring, row[row.width / 2, row.height - 1], "the ring at the bottom")
        assertFalse(row[row.width / 2, RING_PX].isCloseTo(ring), "the ring is wider at the top than the platform's")
        // Nothing of it is outside the row: the row over it and the one under it show none.
        assertFalse(drawnAs(item("overview")).shows(ring), "a ring on the row over the one with the focus")
        assertFalse(drawnAs(section("quality")).shows(ring), "a ring on the row under it")
        val all = bounds(SIDEBAR)
        val place = bounds(item("projects"))
        val drawn = checkNotNull(drawnAs(SIDEBAR).boundsOf(ring)) { "no ring in the sidebar" }
        val expected = IntRect(
            left = (place.left - all.left).roundToInt(),
            top = (place.top - all.top).roundToInt(),
            right = (place.right - all.left).roundToInt(),
            bottom = (place.bottom - all.top).roundToInt()
        )
        assertEquals(expected, drawn, "where the ring is in the sidebar")
    }

    /**
     * With the theme's motion a section's destinations come in over the theme's time, the rows under them move down
     * with them and the chevron turns; with reduced motion all of it is there at once. The section is opened as a
     * screen reader opens it: a press would leave a pointer over the row.
     */
    @Test
    fun a_section_opens_over_the_theme_s_time_and_at_once_with_reduced_motion() = runComposeUiTest {
        var reduced by mutableStateOf(false)
        setContent {
            TestTheme(motion = PantrixMotion(reduceMotion = reduced)) {
                Row {
                    Console()
                    Console(open = setOf("quality"), key = "open")
                }
            }
        }
        val closed = bounds(section("analytics")).top
        val down = drawnAs(section("quality")).chevron()
        val up = drawnAs("Sidebar_open.Section_quality").chevron()
        mainClock.autoAdvance = false
        onNodeWithTag(section("quality")).performSemanticsAction(SemanticsActions.Expand)
        advanceTimeBy(PART_OF_THE_WAY_MS)
        val midway = bounds(section("analytics")).top
        val turning = drawnAs(section("quality")).chevron()
        assertTrue(turning != down && turning != up, "the chevron is not on its way round")
        advanceTimeBy(THE_REST_MS)
        val open = bounds(section("analytics")).top
        assertTrue(midway > closed && midway < open, "the next row is at $midway, from $closed to $open")
        assertEquals(bounds(item("archive")).bottom, open, "the next row, once the section is open")
        assertEquals(up, drawnAs(section("quality")).chevron(), "the chevron, once the section is open")

        mainClock.autoAdvance = true
        onNodeWithTag(section("quality")).performSemanticsAction(SemanticsActions.Collapse)
        reduced = true
        waitForIdle()
        assertEquals(closed, bounds(section("analytics")).top, "the next row, once the section is closed again")
        mainClock.autoAdvance = false
        onNodeWithTag(section("quality")).performSemanticsAction(SemanticsActions.Expand)
        advanceTimeByFrame()
        advanceTimeByFrame()
        assertEquals(open, bounds(section("analytics")).top, "the next row, a frame after a press with reduced motion")
        assertEquals(up, drawnAs(section("quality")).chevron(), "the chevron, a frame after it")
    }

    /**
     * A sidebar is drawn as it is told now. Other colours, another style and another key each reach its rows, one
     * after another: each is a thing the rows are built from, and a change of one alone has to build them again.
     */
    @Test
    fun a_sidebar_told_other_colours_another_style_or_another_key_follows_each() = runComposeUiTest {
        var step by mutableStateOf(0)
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                Box(Modifier.height(HEIGHT)) {
                    PantrixSidebar(
                        groups = GROUPS,
                        selected = "overview",
                        onSelect = {},
                        expanded = setOf("quality"),
                        onExpandedChange = {},
                        adaptive = false,
                        style = if (step >= STYLE_STEP) OWN_STYLE else null,
                        colors = if (step >= COLOURS_STEP) OWN_COLOURS else null,
                        tagKey = if (step >= KEY_STEP) "other" else "main"
                    )
                }
            }
        }
        assertEquals(LIGHT_THEME.textSecondary, inkOf("Projects"), "a row, in the theme's colours")

        step = COLOURS_STEP
        waitForIdle()
        assertEquals(OWN_INK, inkOf("Projects"), "a row is written in the colour it is told now")
        assertEquals(OWN_FILL, drawnAs(SIDEBAR)[1, 1], "the fill it is told now")

        step = STYLE_STEP
        waitForIdle()
        val all = bounds(SIDEBAR)
        assertEquals(dp(OWN_WIDTH), all.width, "the width of the style it is told now")
        val name = unmergedTextIn(item("crashes"))
        assertEquals(dp(PADDING * 2 + OWN_INDENT), name.left - all.left, "the indent of the style it is told now")

        step = KEY_STEP
        waitForIdle()
        onNodeWithTag(item("crashes")).assertDoesNotExist()
        onNodeWithTag("Sidebar_other.Item_crashes").assertIsDisplayed()
        onNodeWithTag("Sidebar_other.Item_projects").performClick()
        assertEquals(
            listOf("Sidebar_other"),
            analytics.events.map { it.testTag },
            "a press is reported with the tag it has now"
        )
    }

    /** Pinned destinations are no sections: a sidebar that is given one with children is refused. */
    @Test
    fun a_sidebar_with_a_pinned_section_is_refused() = runComposeUiTest {
        val refused = assertFailsWith<IllegalArgumentException> {
            setContent { TestTheme { Console(footerItems = listOf(SETTINGS, QUALITY)) } }
        }
        assertEquals("A pinned destination is no section and has no children: [quality]", refused.message)
    }

    /** A group without rows is no group: it takes no room, and no line is drawn for it. */
    @Test
    fun a_group_without_rows_takes_no_room_and_draws_no_line() = runComposeUiTest {
        val groups = listOf(SidebarGroup(), SidebarGroup(OVERVIEW), SidebarGroup(), SidebarGroup(PROJECTS))
        setContent { TestTheme { Console(groups = groups) } }
        val all = bounds(SIDEBAR)
        assertEquals(dp(ROOM_OVER_THE_ROWS), bounds(item("overview")).top - all.top, "over the first row")
        val between = bounds(item("projects")).top - bounds(item("overview")).bottom
        assertEquals(dp(ROOM_AROUND_A_LINE) * 2 + dp(HAIRLINE), between, "between the two groups that have rows")
    }

    private fun ComposeUiTest.bounds(tag: String): Rect = onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot

    /** Where the top of the row tagged [tag] is, in sight or not: what scrolls a row away cuts nothing of this. */
    private fun ComposeUiTest.topOf(tag: String): Float = onNodeWithTag(tag).fetchSemanticsNode().positionInRoot.y

    /** The size and the weight the name [name] is written in, in the sidebar tagged [sidebar]. */
    private fun ComposeUiTest.typeOf(
        name: String,
        sidebar: String = SIDEBAR
    ): Pair<TextUnit, FontWeight?> {
        val text = onNode(hasText(name) and hasAnyAncestor(hasTestTag(sidebar)), useUnmergedTree = true)
        return text.textLayout().layoutInput.style.let { it.fontSize to it.fontWeight }
    }

    private fun ComposeUiTest.unmergedBounds(tag: String): Rect =
        onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    private fun ComposeUiTest.textBounds(text: String): Rect =
        onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    /** Where the name is written in the row tagged [tag], where the page has the same name twice. */
    private fun ComposeUiTest.unmergedTextIn(tag: String): Rect {
        val row = onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()
        return row.children.first { SemanticsProperties.Text in it.config }.boundsInRoot
    }

    /** A length in pixels, at the test's density. */
    private fun ComposeUiTest.dp(value: Dp): Float = with(density) { value.toPx() }
}

/**
 * A sidebar that keeps where it is and what is open, as an app does: two groups, the second of two sections and one
 * that cannot be pressed, in a box [height] tall.
 */
@Composable
private fun Console(
    selected: String? = "overview",
    open: Set<String> = emptySet(),
    singleExpanded: Boolean = true,
    groups: List<SidebarGroup> = GROUPS,
    footerItems: List<SidebarItem> = emptyList(),
    header: (@Composable ColumnScope.() -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    style: SidebarStyle? = null,
    insets: PaddingValues = PaddingValues(),
    height: Dp = HEIGHT,
    key: String? = "main",
    collapsed: Boolean = false,
    onSelect: (String) -> Unit = {},
    onExpandedChange: (Set<String>) -> Unit = {}
) {
    var where by remember { mutableStateOf(selected) }
    var expanded by remember { mutableStateOf(open) }
    Box(Modifier.height(height)) {
        PantrixSidebar(
            groups = groups,
            selected = where,
            onSelect = {
                where = it
                onSelect(it)
            },
            expanded = expanded,
            onExpandedChange = {
                expanded = it
                onExpandedChange(it)
            },
            collapsed = collapsed,
            adaptive = false,
            singleExpanded = singleExpanded,
            style = style,
            header = header,
            footerItems = footerItems,
            footer = footer,
            insets = insets,
            tagKey = key
        )
    }
}

private fun item(key: String): String = "$SIDEBAR.Item_$key"

private fun section(key: String): String = "$SIDEBAR.Section_$key"

/** The pixels of an image, row by row. */
private fun PixelMap.all(): List<Color> = (0 until height).flatMap { y -> (0 until width).map { x -> this[x, y] } }

/** The pixels [size] wide and tall that start [left] in from a row's left, in the middle of its height. */
private fun PixelMap.region(
    left: Int,
    size: Int
): List<Color> = ((height - size) / 2 until (height + size) / 2).flatMap { y ->
    (left until left + size).map { x -> this[x, y] }
}

/** The pixels where a section's row of the Android preset has its chevron: an icon large, its padding from the end. */
private fun PixelMap.chevron(): List<Color> = region(left = width - ANDROID_PADDING_PX - ICON_PX, size = ICON_PX)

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
private val ANALYTICS = SidebarItem(
    key = "analytics",
    label = "Analytics",
    icon = PantrixIcons.Calendar,
    children = listOf(SidebarItem("events", "Events"), SidebarItem("funnels", "Funnels"))
)
private val BILLING = SidebarItem(
    key = "billing",
    label = "Billing",
    icon = PantrixIcons.Inbox,
    children = listOf(SidebarItem("invoices", "Invoices")),
    enabled = false
)
private val SETTINGS = SidebarItem("settings", "Settings", PantrixIcons.Menu)
private val HELP = SidebarItem("help", "Help", PantrixIcons.Info)
private val GROUPS = listOf(SidebarGroup(OVERVIEW, PROJECTS), SidebarGroup(QUALITY, ANALYTICS, BILLING))

private const val SIDEBAR = "Sidebar_main"

/**
 * Where a mouse takes the scroll bar's thumb, in from the sidebar's end and down from its top, and how far a move
 * drags it.
 */
private const val THUMB_FROM_THE_EDGE_PX = 4f
private const val THUMB_FROM_THE_TOP_PX = 12f
private const val THUMB_DRAG_PX = 30f
private const val LONG_NAME = "The reports of the third quarter, as they were sent to the board in the spring"

/** Tall enough for every row with a section open, and a height too low for them. */
private val HEIGHT = 600.dp
private val SHORT = 320.dp
private val SLOT = 40.dp

/** The Android preset, which the tests that name no platform run in. */
private val WIDTH = 248.dp
private val PADDING = 12.dp
private val ICON = 20.dp
private val ICON_GAP = 12.dp
private val CHILD_INDENT = 32.dp
private val TOUCH_TARGET = 48.dp
private const val ANDROID_PADDING_PX = 12
private const val ICON_PX = 20

/** The room over the first row and under the last, and over and under the line between two groups. */
private val ROOM_OVER_THE_ROWS = 8.dp
private val ROOM_AROUND_A_LINE = 8.dp
private val HAIRLINE = 1.dp

private val INSET_AT_THE_SIDE = 20.dp
private val INSET_AT_THE_TOP = 30.dp
private val INSET_AT_THE_BOTTOM = 10.dp
private val OWN_WIDTH = 300.dp
private val OWN_INDENT = 40.dp
private val OWN_STYLE = SidebarStyle(width = OWN_WIDTH, childIndent = OWN_INDENT)

/** A fill and a colour to write on it that no theme has. */
private val OWN_FILL = Color(0xFF4A148C)
private val OWN_INK = Color(0xFFFFD54F)
private val OWN_COLOURS = SidebarColors(container = OWN_FILL, content = OWN_INK)

/** The steps of a sidebar that is told one thing after another. */
private const val COLOURS_STEP = 1
private const val STYLE_STEP = 2
private const val KEY_STEP = 3

private const val LARGE_TYPE = 3f
private const val HALF_A_TURN = 180f
private const val HOVER_SHARE = 0.08f

/** Inside a row's fill, clear of its round corner. */
private const val INSIDE = 6

/** Part of the way through the theme's 200 milliseconds, and enough more to be past their end. */
private const val PART_OF_THE_WAY_MS = 100L
private const val THE_REST_MS = 300L
private const val HALF_A_PIXEL = 0.5f

/** The platform's focus ring on Android, 2dp at the tests' one pixel to a dp. */
private const val RING_PX = 2
private const val ONE_PIXEL = 1f
