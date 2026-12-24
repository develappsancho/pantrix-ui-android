package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.navigation.sidebar.PantrixSidebar
import com.pantrixui.android.components.navigation.sidebar.SidebarColors
import com.pantrixui.android.components.navigation.sidebar.SidebarFlyout
import com.pantrixui.android.components.navigation.sidebar.SidebarGroup
import com.pantrixui.android.components.navigation.sidebar.SidebarItem
import com.pantrixui.android.components.navigation.sidebar.SidebarSlotScope
import com.pantrixui.android.components.navigation.sidebar.SidebarStyle
import com.pantrixui.android.components.navigation.sidebar.initialOf
import com.pantrixui.android.foundation.a11y.PantrixPlatform
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import com.pantrixui.android.testing.pressAsTheWindowDoes
import com.pantrixui.android.testing.pressOutsideThePopup
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A sidebar that is collapsed is a rail of icons: destinations that carry their names, and sections that open what
 * they hold beside the rail, in a card or in a column of their own. An adaptive sidebar takes the rail by itself
 * where its column would crowd the page.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every behaviour of the rail: its cards, its flyouts, its keys and its widths.
class SidebarRailTest {
    /**
     * The rail is as wide as its style says, and a row is a square as tall as a top-level row and no smaller than
     * Android's touch target, in the middle of the rail's width, a gap between it and the next.
     */
    @Test
    fun a_rail_is_as_wide_as_the_style_says_and_its_rows_are_squares_in_its_middle() = runComposeUiTest {
        setContent { TestTheme { Rail(selected = "crashes", footerItems = listOf(SETTINGS)) } }
        run {
            val style = SidebarStyle.preset
            val square = dp(max(style.rowHeight, PantrixPlatform().minTouchTarget))
            val all = bounds(SIDEBAR)
            assertEquals(dp(style.collapsedWidth) to dp(HEIGHT), all.width to all.height, "the rail")
            val first = bounds(item("overview"))
            assertEquals(square to square, first.width to first.height, "a row's square")
            val beside = (dp(style.collapsedWidth) - square) / 2
            assertEquals(beside, first.left - all.left, HALF_A_PIXEL, "beside a row's square")
            val over = dp(ROOM_OVER_THE_ROWS) + dp(GAP) / 2
            assertEquals(over, first.top - all.top, HALF_A_PIXEL, "over the first row")
            val second = bounds(item("projects"))
            assertEquals(dp(GAP), second.top - first.bottom, HALF_A_PIXEL, "between two rows")
            val section = bounds(section("quality"))
            assertEquals(first.size, section.size, "a section's square")
            assertEquals(first.left, section.left, "a section's place across the rail")
            // A pinned destination is a row of the rail as the others are, at the rail's foot.
            val pinned = bounds(item("settings"))
            assertEquals(first.size, pinned.size, "a pinned destination's square")
            assertEquals(over, all.bottom - pinned.bottom, HALF_A_PIXEL, "under the pinned destination")
        }
    }

    /**
     * A row's icon is the rail's own size, in the row's colour, in the middle of its square. A top-level row that has
     * no icon shows the first letter of its label there, which is read out as the whole label.
     */
    @Test
    fun a_row_s_icon_is_the_rail_s_size_and_a_row_without_one_is_its_first_letter() = runComposeUiTest {
        val plain = SidebarItem("plain", "inbox")
        setContent {
            TestTheme(locale = PantrixLocale.Turkish) {
                Row {
                    Rail(groups = listOf(SidebarGroup(OVERVIEW, PROJECTS, plain)))
                    REFERENCES.forEach { (name, icon) ->
                        Box(
                            modifier = Modifier.testTag(name).size(SQUARE).background(LIGHT_THEME.surface),
                            contentAlignment = Alignment.Center
                        ) {
                            PantrixIcon(icon, contentDescription = null, size = ICON, tint = LIGHT_THEME.textSecondary)
                        }
                    }
                }
            }
        }
        assertSamePixels(drawnAs("folder"), drawnAs(item("projects")), "a row's icon")
        onNodeWithTag(item("plain")).assertContentDescriptionEquals("inbox")
        val letter = assertNotNull(drawnAs(item("plain")).boundsOf(LIGHT_THEME.textSecondary), "the letter")
        assertEquals(SQUARE.value / 2, letter.center.x.toFloat(), 1.5f, "the letter's middle")
        assertTrue(letter.height > ICON.value / 2 && letter.height <= ICON.value, "the letter is $letter")
    }

    /** The letter is a capital of the theme's language, and what takes two characters to write is not cut in two. */
    @Test
    fun a_row_s_first_letter_is_a_capital_of_the_language() {
        assertEquals("İ", initialOf("istekler", PantrixLocale.Turkish))
        assertEquals("I", initialOf("issues", PantrixLocale.English))
        assertEquals("R", initialOf("  Reports", PantrixLocale.English))
        assertEquals("\uD83D\uDE80", initialOf("\uD83D\uDE80 Launch", PantrixLocale.English))
        assertEquals("", initialOf(" ", PantrixLocale.English))
    }

    /**
     * A section of the rail offers TalkBack to open what it holds, and to close it once it is open: the action says
     * whether it is open, and the section adds no words to that.
     */
    @Test
    fun a_section_of_the_rail_offers_to_open_and_to_close_what_it_opens() = runComposeUiTest {
        setContent { TestTheme { Rail() } }

        fun said(): String? = onNodeWithTag(section("quality"))
            .fetchSemanticsNode().config.getOrElseNullable(SemanticsProperties.StateDescription) { null }
        onNodeWithTag(section("quality")).assert(SemanticsMatcher.keyIsDefined(SemanticsActions.Expand))
        assertEquals(null, said())
        onNodeWithTag(section("quality")).performSemanticsAction(SemanticsActions.Expand)
        untilShown()
        onNodeWithTag(section("quality")).assert(SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse))
        assertEquals(null, said())
    }

    /**
     * No name is written on the rail: the icon carries it for a screen reader. A destination is a tab that says
     * whether it is the current one, and a section a button that offers to open what it holds.
     */
    @Test
    fun a_row_of_the_rail_is_named_by_its_icon_and_says_what_it_is() = runComposeUiTest {
        setContent { TestTheme { Rail() } }
        val tab = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)
        val button = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)
        val expands = SemanticsMatcher.keyIsDefined(SemanticsActions.Expand)
        onNodeWithTag(item("overview")).assert(tab).assertIsSelected().assertContentDescriptionEquals("Overview")
        onNodeWithTag(item("projects")).assert(tab).assertIsNotSelected().assertContentDescriptionEquals("Projects")
        onNodeWithTag(section("quality")).assert(button).assert(expands).assertContentDescriptionEquals("Quality")
        onNodeWithTag(section("quality")).assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Selected))
        onNodeWithTag(section("billing")).assertIsNotEnabled().assert(!expands)
        onNodeWithText("Overview", useUnmergedTree = true).assertDoesNotExist()
        onNodeWithText("Quality", useUnmergedTree = true).assertDoesNotExist()
        // What a section holds is nowhere until it is opened.
        onNodeWithTag(item("crashes")).assertDoesNotExist()
    }

    /**
     * The row the app is at has the current row's fill and a bar on the rail's edge beside it: a destination of the
     * top level, or the section that holds the current destination. The bar is as wide as the style says, shorter
     * than the row by half the style's padding at each end, and no other row has one.
     */
    @Test
    fun the_row_the_app_is_at_is_filled_and_has_a_bar_on_the_rail_s_edge() = runComposeUiTest {
        setContent {
            TestTheme(colors = TOLD_APART) {
                Row {
                    Rail(selected = "overview")
                    Rail(selected = "crashes", key = "inside")
                    Rail(selected = null, key = "nowhere")
                }
            }
        }
        val surface = TOLD_APART.surface
        val current = TOLD_APART.primary.container
        assertEquals(current, drawnAs(item("overview"))[INSIDE, INSIDE], "the current destination's fill")
        assertEquals(surface, drawnAs(item("projects"))[INSIDE, INSIDE], "another destination")
        assertEquals(surface, drawnAs(section("quality"))[INSIDE, INSIDE], "a section that does not hold it")
        assertEquals(barBeside(item("overview")), barOf(SIDEBAR), "the bar beside the current destination")
        // As wide as the style says, in the brand's colour, and the rail's own fill after it.
        val rail = drawnAs(SIDEBAR)
        val middle = bounds(item("overview")).center.y.roundToInt()
        assertEquals(0 until MARKER_PX, rail.columnsOf(TOLD_APART.primary.color, y = middle), "the bar's width")
        val end = barBeside(item("overview")).first
        assertFalse(rail[0, end].isCloseTo(TOLD_APART.primary.color), "the bar's end is square")
        assertClose(TOLD_APART.primary.color, rail[0, end + MARKER_PX], "the bar, past its round end")

        val holding = "Sidebar_inside.Section_quality"
        assertEquals(current, drawnAs(holding)[INSIDE, INSIDE], "the section that holds the current destination")
        assertEquals(surface, drawnAs("Sidebar_inside.Item_overview")[INSIDE, INSIDE], "a destination beside it")
        assertEquals(barBeside(holding, "Sidebar_inside"), barOf("Sidebar_inside"), "the bar beside that section")
        assertNull(barOf("Sidebar_nowhere"), "a bar where the app is at none of the rows")
    }

    @Test
    fun right_to_left_the_bar_is_on_the_rail_s_right_edge() = runComposeUiTest {
        setContent { TestTheme(locale = PantrixLocale.Arabic, colors = TOLD_APART) { Rail() } }
        val rail = drawnAs(SIDEBAR)
        val middle = bounds(item("overview")).center.y.roundToInt()
        val columns = rail.columnsOf(TOLD_APART.primary.color, y = middle)
        assertEquals(rail.width - MARKER_PX until rail.width, columns, "the bar, at the right edge")
        assertEquals(barBeside(item("overview")), barOf(SIDEBAR, x = rail.width - MARKER_PX / 2), "the bar's rows")
        assertNull(barOf(SIDEBAR), "a bar at the left edge")
    }

    /**
     * The column draws no bar unless its style asks: then the bar is on its edge beside the row the app is at, as long
     * as the row and shorter by half the padding at each end.
     */
    @Test
    fun a_column_draws_the_bar_where_its_style_asks() = runComposeUiTest {
        var marked by mutableStateOf<Boolean?>(null)
        setContent {
            TestTheme(colors = TOLD_APART) { Rail(collapsed = false, style = SidebarStyle(columnMarker = marked)) }
        }
        assertNull(barOf(SIDEBAR), "a bar on a column that asks for none")
        marked = true
        waitForIdle()
        val row = bounds(item("overview"))
        val top = row.top - bounds(SIDEBAR).top
        val ends = dp(PADDING) / 2
        assertEquals((top + ends).roundToInt() until (top + row.height - ends).roundToInt(), barOf(SIDEBAR))
    }

    /** The bar is the marker's colour where the sidebar has one of its own. */
    @Test
    fun a_marker_of_the_sidebar_s_own_is_the_bar_s_colour() = runComposeUiTest {
        setContent { TestTheme(colors = TOLD_APART) { Rail(colors = SidebarColors(marker = OWN_PINK)) } }
        val rail = drawnAs(SIDEBAR)
        assertTrue(rail.shows(OWN_PINK), "the bar is not in the marker's colour")
        assertTrue(!rail.shows(TOLD_APART.primary.color), "the bar is in the brand's colour as well")
    }

    /**
     * A destination's name is in a tooltip, and so is a section's where a pointer that passes opens nothing: beside a
     * rail whose sections open a column. A section that opens a card has its name in the card.
     */
    @Test
    fun a_row_s_name_is_in_a_tooltip_unless_a_card_says_it() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                Row {
                    Rail()
                    Rail(flyout = SidebarFlyout.Panel, key = "panel")
                }
            }
        }
        onNodeWithTag(item("projects")).requestFocus()
        waitForIdle()
        onNodeWithTag("$SIDEBAR.Tooltip_projects").assertIsDisplayed()
        assertTrue(bounds("$SIDEBAR.Tooltip_projects").left >= bounds(SIDEBAR).right, "the tooltip is over the rail")
        onNodeWithTag(section("quality")).requestFocus()
        waitForIdle()
        onNodeWithTag("$SIDEBAR.Tooltip_quality").assertDoesNotExist()
        onNodeWithTag("Sidebar_panel.Section_quality").requestFocus()
        waitForIdle()
        onNodeWithTag("Sidebar_panel.Tooltip_quality").assertIsDisplayed()
    }

    /**
     * A press without a pointer opens a section's card beside the rail, level with the section's row: the section's
     * name and its detail, and under a line its destinations with theirs. Nothing is asked of the caller for it:
     * which card is up is the rail's own.
     */
    @Test
    fun a_press_opens_a_section_s_card_beside_the_rail() = runComposeUiTest {
        val asked = mutableListOf<String>()
        val opened = mutableListOf<Set<String>>()
        setContent {
            TestTheme { Rail(selected = "crashes", onSelect = { asked += it }, onExpandedChange = { opened += it }) }
        }
        onNodeWithTag(flyout("quality")).assertDoesNotExist()
        onNodeWithTag(section("quality")).performTouchInput { click() }
        val card = bounds(flyout("quality"))
        val rail = bounds(SIDEBAR)
        val row = bounds(section("quality"))
        assertEquals(rail.right + dp(POPOVER_GAP), card.left, HALF_A_PIXEL, "the card's start, a gap from the rail")
        assertEquals(row.top - dp(GAP) / 2, card.top, HALF_A_PIXEL, "the card's top, level with the section's row")
        assertTrue(card.width >= dp(POPOVER_NARROWEST) && card.width <= dp(COLUMN), "the card is ${card.width} wide")
        // The name starts where the rows' names do, the style's padding twice in, under the card's own room and
        // the header's; the rows start under the header, a line and its room between.
        val name = textBounds("Quality")
        assertEquals(dp(PADDING) * 2, name.left - card.left, HALF_A_PIXEL, "the section's name, from the card's start")
        assertEquals(dp(GAP) * 2, name.top - card.top, ONE_PIXEL, "the section's name, from the card's top")
        val under = dp(GAP) * 3 + dp(HAIRLINE)
        assertEquals(under, bounds(item("crashes")).top - name.bottom, ONE_PIXEL, "the rows, under the section's name")
        onNodeWithText("3 alerts", useUnmergedTree = true).assertIsDisplayed()
        onNodeWithText("87 open", useUnmergedTree = true).assertIsDisplayed()
        onNodeWithTag(item("crashes")).assertIsSelected()
        onNodeWithTag(item("networks")).assertIsNotSelected()
        onNodeWithTag(item("archive")).assertIsNotEnabled()
        onNode(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "Quality")).assertExists()
        // The section says that what it opened is open, and offers to close it: a screen reader's way to it.
        val section = onNodeWithTag(section("quality"))
        section.assert(SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse))
        section.assert(SemanticsMatcher.keyNotDefined(SemanticsActions.Expand))
        section.performSemanticsAction(SemanticsActions.Collapse)
        waitForIdle()
        onNodeWithTag(flyout("quality")).assertDoesNotExist()
        section.assert(SemanticsMatcher.keyIsDefined(SemanticsActions.Expand))
        assertEquals(emptyList(), asked)
        assertEquals(emptyList(), opened)
    }

    /** A card is as wide as what it holds, and no wider than the sidebar's column: a long name is cut in it. */
    @Test
    fun a_card_is_no_wider_than_the_column_and_no_narrower_than_a_popover() = runComposeUiTest {
        val long = SidebarItem("long", "Long", PantrixIcons.Folder, listOf(SidebarItem("report", LONG_NAME)))
        val short = SidebarItem("short", "S", PantrixIcons.Star, listOf(SidebarItem("a", "A")))
        setContent { TestTheme { Rail(groups = listOf(SidebarGroup(long, short))) } }
        onNodeWithTag(section("long")).performTouchInput { click() }
        assertEquals(dp(COLUMN), bounds(flyout("long")).width, "a card that holds a long name")
        pressAsTheWindowDoes(item("report"), android.view.KeyEvent.KEYCODE_ESCAPE)
        onNodeWithTag(section("short")).performTouchInput { click() }
        assertEquals(dp(POPOVER_NARROWEST), bounds(flyout("short")).width, "a card that holds a letter")
    }

    /** Chosen, the destination is shown: the card has done what it was opened for. */
    @Test
    fun choosing_a_destination_in_a_card_asks_for_it_and_closes_the_card() = runComposeUiTest {
        val asked = mutableListOf<String>()
        val analytics = RecordingAnalytics()
        setContent { TestTheme(analytics = analytics) { Rail(onSelect = { asked += it }) } }
        onNodeWithTag(section("quality")).performTouchInput { click() }
        onNodeWithTag(item("networks")).performTouchInput { click() }
        assertEquals(listOf("networks"), asked)
        onNodeWithTag(flyout("quality")).assertDoesNotExist()
        // The section holds where the app is now, and wears the fill for it.
        assertEquals(LIGHT_THEME.primary.container, drawnAs(section("quality"))[INSIDE, INSIDE])
        val told = mapOf("destination" to "networks", "collapsed" to "true")
        val opened = Told("Sidebar", "expand", SIDEBAR, mapOf("section" to "quality"))
        assertEquals(listOf(opened, Told("Sidebar", "select", SIDEBAR, told)), analytics.events.map { it.told() })
    }

    /**
     * A card that a press opened has the keyboard: the focus is on its first destination, Escape closes it, and the
     * section that opened it has the focus again.
     */
    @Test
    fun a_card_opened_by_the_keyboard_has_the_focus_and_escape_hands_it_back() = runComposeUiTest {
        setKeyboardContent { TestTheme { Rail() } }
        onNodeWithTag(section("quality")).requestFocus()
        onNodeWithTag(section("quality")).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        onNodeWithTag(item("crashes")).assertIsFocused()
        pressAsTheWindowDoes(item("crashes"), android.view.KeyEvent.KEYCODE_ESCAPE)
        waitForIdle()
        onNodeWithTag(flyout("quality")).assertDoesNotExist()
        onNodeWithTag(section("quality")).assertIsFocused()
    }

    /** While a pressed card is up the first press beside it only closes it: it is no press on what it landed on. */
    @Test
    fun a_press_beside_a_pressed_card_closes_it_and_is_no_press_on_the_app() = runComposeUiTest {
        val asked = mutableListOf<String>()
        setContent { TestTheme { Rail(onSelect = { asked += it }) } }
        onNodeWithTag(section("quality")).performTouchInput { click() }
        onNodeWithTag(flyout("quality")).assertIsDisplayed()
        // The card's window is touch modal: Android gives a press beside it to that window alone, which closes it. A
        // test's press reaches no window but its node's, so the card is told of it here.
        pressOutsideThePopup()
        onNodeWithTag(flyout("quality")).assertDoesNotExist()
        assertEquals(emptyList(), asked)
        onNodeWithTag(item("projects")).performTouchInput { click() }
        assertEquals(listOf("projects"), asked)
    }

    /** A section that cannot be pressed opens nothing, at a press or under a pointer. */
    @Test
    fun a_section_that_cannot_be_pressed_opens_no_card() = runComposeUiTest {
        setContent { TestTheme { Rail() } }
        onNodeWithTag(section("billing")).performTouchInput { click() }
        onNodeWithTag(section("billing")).performMouseInput { moveTo(center) }
        waitForIdle()
        onNodeWithTag(flyout("billing")).assertDoesNotExist()
        onNodeWithTag(item("invoices")).assertDoesNotExist()
    }

    /**
     * A pointer that rests on a section brings its card up without a press, and the card takes nothing: the focus
     * stays where it was. It stays up while the pointer is on the section or on the card, through the moment the
     * pointer is over neither on its way across the gap, and goes a moment after the pointer has left both.
     */
    @Test
    fun a_pointer_on_a_section_brings_its_card_up_and_one_that_leaves_takes_it_away() = runComposeUiTest {
        val asked = mutableListOf<String>()
        setContent { TestTheme { Rail(selected = "crashes", onSelect = { asked += it }) } }
        onNodeWithTag(PAGE).requestFocus()
        mainClock.autoAdvance = false
        onNodeWithTag(section("quality")).performMouseInput { moveTo(center) }
        advanceTimeBy(A_MOMENT_MS)
        onNodeWithTag(flyout("quality")).assertIsDisplayed()
        onNodeWithTag(PAGE).assertIsFocused()
        // It is the card a press opens: the current destination is the selected one in it.
        onNodeWithTag(item("crashes")).assertIsSelected()
        onNodeWithTag(item("networks")).assertIsNotSelected()
        val card = bounds(flyout("quality"))
        assertEquals(bounds(SIDEBAR).right + dp(POPOVER_GAP), card.left, HALF_A_PIXEL, "the card's start")
        assertEquals(bounds(section("quality")).top - dp(GAP) / 2, card.top, HALF_A_PIXEL, "the card's top")
        // Across the gap and onto the card: over neither for a moment, and the card is still there.
        val row = bounds(section("quality")).center.y
        assertTrue(bounds(flyout("quality")).left > bounds(PAGE).left + IN_THE_GAP, "no gap beside the rail")
        onNodeWithTag(PAGE).performMouseInput { moveTo(Offset(IN_THE_GAP, row)) }
        advanceTimeBy(WITHIN_THE_GRACE_MS)
        onNodeWithTag(flyout("quality")).assertIsDisplayed()
        onNodeWithTag(flyout("quality")).performMouseInput { moveTo(center) }
        advanceTimeBy(LONG_MS)
        onNodeWithTag(flyout("quality")).assertIsDisplayed()
        // Off both, it goes once the moment has passed. The card is a window of its own, which Android tells that the
        // pointer has left it; a test's pointer moves in the window of the node it names alone.
        onNodeWithTag(flyout("quality")).performMouseInput { exit() }
        onNodeWithTag(PAGE).performMouseInput { moveTo(bottomRight - Offset(IN_THE_GAP, IN_THE_GAP)) }
        advanceTimeBy(WITHIN_THE_GRACE_MS)
        onNodeWithTag(flyout("quality")).assertIsDisplayed()
        advanceTimeBy(LONG_MS)
        onNodeWithTag(flyout("quality")).assertDoesNotExist()
        assertEquals(emptyList(), asked)
    }

    /**
     * A card that a pointer brought up is no one's: a click on its section changes nothing, and a press beside it is
     * the app's own and puts the card away. A destination in it is chosen with a click.
     */
    @Test
    fun a_card_under_a_pointer_takes_no_press_from_the_app_and_its_destinations_are_chosen() = runComposeUiTest {
        val asked = mutableListOf<String>()
        setContent { TestTheme { Rail(onSelect = { asked += it }) } }
        onNodeWithTag(section("quality")).performMouseInput { moveTo(center) }
        waitForIdle()
        onNodeWithTag(section("quality")).performMouseInput { click() }
        waitForIdle()
        onNodeWithTag(flyout("quality")).assertIsDisplayed()
        // The pointer goes to another row first, as a hand moves it: the card is still up when the press comes, in
        // the moment it waits for a pointer that left, and the press puts it away at once.
        onNodeWithTag(item("projects")).performMouseInput { moveTo(center) }
        waitForIdle()
        onNodeWithTag(flyout("quality")).assertIsDisplayed()
        // The card's window passes presses: Android gives this one to the app, and tells the card it was outside.
        onNodeWithTag(item("projects")).performMouseInput { click() }
        pressOutsideThePopup()
        assertEquals(listOf("projects"), asked, "the press beside the card was not the app's")
        onNodeWithTag(flyout("quality")).assertDoesNotExist()

        onNodeWithTag(section("quality")).performMouseInput { moveTo(center) }
        waitForIdle()
        onNodeWithTag(item("networks")).performMouseInput { click() }
        waitForIdle()
        assertEquals(listOf("projects", "networks"), asked)
        onNodeWithTag(flyout("quality")).assertDoesNotExist()
    }

    /**
     * With a pointer resting on the section, a key that presses it still opens the card for the keyboard, and Escape
     * closes that card as it closes any.
     */
    @Test
    fun a_key_opens_the_card_for_the_keyboard_while_a_pointer_rests_on_the_section() = runComposeUiTest {
        setKeyboardContent { TestTheme { Rail() } }
        onNodeWithTag(PAGE).requestFocus()
        onNodeWithTag(section("quality")).performMouseInput { moveTo(center) }
        waitForIdle()
        // Escape puts the pointer's card away, and the pointer rests where it was: it is still believed there.
        onNodeWithTag(PAGE).performKeyInput { pressKey(Key.Escape) }
        waitForIdle()
        onNodeWithTag(flyout("quality")).assertDoesNotExist()
        listOf(Key.Spacebar, Key.Enter).forEach { key ->
            onNodeWithTag(section("quality")).requestFocus()
            onNodeWithTag(section("quality")).performKeyInput { pressKey(key) }
            waitForIdle()
            onNodeWithTag(item("crashes")).assertIsFocused()
            pressAsTheWindowDoes(item("crashes"), android.view.KeyEvent.KEYCODE_ESCAPE)
            waitForIdle()
            onNodeWithTag(section("quality")).assertIsFocused()
            // Closed is closed: the pointer that still rests on the section brings no card of its own back.
            onNodeWithTag(flyout("quality")).assertDoesNotExist()
        }
    }

    /**
     * A pointer that left while a pressed card had it is gone: once that card has closed, the pointer brings the
     * section's card up again as it comes back, as any pointer that comes does.
     */
    @Test
    fun a_pointer_that_comes_back_after_a_pressed_card_brings_the_card_up_again() = runComposeUiTest {
        setKeyboardContent { TestTheme { Rail() } }
        mainClock.autoAdvance = false
        onNodeWithTag(section("quality")).performMouseInput { moveTo(center) }
        advanceTimeBy(A_MOMENT_MS)
        onNodeWithTag(section("quality")).requestFocus()
        onNodeWithTag(section("quality")).performKeyInput { pressKey(Key.Enter) }
        advanceTimeBy(LONG_MS)
        onNodeWithTag(item("crashes")).assertIsFocused()
        // The pointer goes off the section while the pressed card has it, and the card is closed by the keyboard.
        onNodeWithTag(PAGE).performMouseInput { moveTo(bottomRight - Offset(IN_THE_GAP, IN_THE_GAP)) }
        pressAsTheWindowDoes(item("crashes"), android.view.KeyEvent.KEYCODE_ESCAPE)
        advanceTimeBy(LONG_MS)
        onNodeWithTag(flyout("quality")).assertDoesNotExist()
        onNodeWithTag(section("quality")).performMouseInput { moveTo(center) }
        advanceTimeBy(A_MOMENT_MS)
        onNodeWithTag(flyout("quality")).assertIsDisplayed()
    }

    /**
     * One card is up for a pointer at a time: the next section's puts the first away at once, without waiting for
     * the pointer to have been gone a moment. Escape puts a card away while the pointer rests where it was.
     */
    @Test
    fun the_next_section_s_card_and_escape_put_a_card_under_a_pointer_away() = runComposeUiTest {
        setContent { TestTheme { Rail() } }
        onNodeWithTag(PAGE).requestFocus()
        mainClock.autoAdvance = false
        onNodeWithTag(section("quality")).performMouseInput { moveTo(center) }
        advanceTimeBy(A_MOMENT_MS)
        onNodeWithTag(flyout("quality")).assertIsDisplayed()
        onNodeWithTag(section("analytics")).performMouseInput { moveTo(center) }
        advanceTimeBy(A_MOMENT_MS)
        onNodeWithTag(flyout("quality")).assertDoesNotExist()
        onNodeWithTag(flyout("analytics")).assertIsDisplayed()

        // Back on the first section before the moment a pointer is given has passed: it left, and it has come back.
        onNodeWithTag(section("quality")).performMouseInput { moveTo(center) }
        advanceTimeBy(A_MOMENT_MS)
        onNodeWithTag(flyout("quality")).assertIsDisplayed()
        onNodeWithTag(flyout("analytics")).assertDoesNotExist()

        onNodeWithTag(PAGE).performKeyInput { pressKey(Key.Escape) }
        advanceTimeBy(A_MOMENT_MS)
        onNodeWithTag(flyout("quality")).assertDoesNotExist()
        advanceTimeBy(LONG_MS)
        onNodeWithTag(flyout("quality")).assertDoesNotExist()
    }

    /** A card is the sidebar's own fill carried out beside it, with the divider's colour along its edge. */
    @Test
    fun a_card_is_drawn_in_the_sidebar_s_colours() = runComposeUiTest {
        val own = SidebarColors(container = OWN_PURPLE, content = OWN_AMBER, divider = OWN_BROWN)
        setContent {
            TestTheme(colors = TOLD_APART) {
                Row {
                    Rail(selected = "crashes")
                    Rail(selected = "crashes", colors = own, key = "own")
                }
            }
        }
        onNodeWithTag(section("quality")).performTouchInput { click() }
        assertEquals(TOLD_APART.textPrimary, inkOf("Quality"), "the section's name")
        assertEquals(TOLD_APART.textSecondary, inkOf("3 alerts"), "the section's detail")
        assertEquals(TOLD_APART.textSecondary, inkOf("Networks"), "a destination")
        assertEquals(TOLD_APART.primary.onContainer, inkOf("Crashes"), "the current destination")
        assertEquals(TOLD_APART.primary.onContainer, inkOf("87 open"), "its detail")
        assertEquals(TOLD_APART.textDisabled, inkOf("Archive"), "a destination that cannot be pressed")
        val card = drawnAs(flyout("quality"))
        assertEquals(TOLD_APART.surface, card[card.width / 2, 2], "the card's fill")
        assertEquals(TOLD_APART.divider, card[card.width / 2, 0], "the card's edge")
        pressAsTheWindowDoes(item("crashes"), android.view.KeyEvent.KEYCODE_ESCAPE)
        waitForIdle()

        onNodeWithTag("Sidebar_own.Section_quality").performTouchInput { click() }
        val coloured = drawnAs("Sidebar_own.Flyout_quality")
        assertEquals(OWN_PURPLE, coloured[coloured.width / 2, 2], "a card's fill, of the sidebar's own")
        assertEquals(OWN_BROWN, coloured[coloured.width / 2, 0], "its edge")
        assertEquals(OWN_AMBER, inkOf("Quality"))
    }

    /**
     * With [SidebarFlyout.Panel] a press opens the section's destinations in a column against the rail, as wide as
     * the sidebar's column and as tall as the rail, a line between the two. The sidebar is wider by it, so what
     * stands beside the sidebar moves over. The section wears the current row's fill while its column is open.
     */
    @Test
    fun a_press_opens_a_section_s_column_beside_the_rail_and_the_page_moves_over() = runComposeUiTest {
        val opened = mutableListOf<Set<String>>()
        setContent {
            TestTheme { Rail(selected = "crashes", flyout = SidebarFlyout.Panel, onExpandedChange = { opened += it }) }
        }
        val before = bounds(PAGE).left
        assertEquals(dp(RAIL), before, "the page, beside the rail")
        onNodeWithTag(section("quality")).performTouchInput { click() }
        waitForIdle()
        val all = bounds(SIDEBAR)
        val column = bounds(panel("quality"))
        assertEquals(dp(COLUMN) to dp(HEIGHT), column.width to column.height, "the column")
        assertEquals(dp(RAIL) + dp(HAIRLINE), column.left, "the column's start, a line from the rail")
        assertEquals(dp(RAIL) + dp(HAIRLINE) + dp(COLUMN), all.width, "the sidebar, with its column")
        assertEquals(all.right, bounds(PAGE).left, "the page, moved over")
        assertEquals(LIGHT_THEME.divider, drawnAs(SIDEBAR)[RAIL_PX, HEIGHT_PX / 2], "the line between the two")
        assertEquals(LIGHT_THEME.surface, drawnAs(SIDEBAR)[RAIL_PX + 2, HEIGHT_PX - 2], "the column's fill")
        onNodeWithText("3 alerts", useUnmergedTree = true).assertIsDisplayed()
        onNodeWithText("87 open", useUnmergedTree = true).assertIsDisplayed()
        onNodeWithTag(item("crashes")).assertIsSelected()
        onNodeWithTag(item("networks")).assertIsNotSelected()
        // The name is under the column's own room and the header's, and the rows under a line and its room.
        val name = textBounds("Quality")
        assertEquals(dp(GAP) * 2, name.top - column.top, ONE_PIXEL, "the section's name, from the column's top")
        assertEquals(dp(PADDING) * 2, name.left - column.left, HALF_A_PIXEL, "and from its start")
        val under = dp(GAP) * 3 + dp(HAIRLINE)
        assertEquals(under, bounds(item("crashes")).top - name.bottom, ONE_PIXEL, "the rows, under the name")
        onNodeWithTag(panel("quality"))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "Quality"))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.IsTraversalGroup, true))
        assertEquals(emptyList(), opened)
    }

    /**
     * A section wears the current row's fill while its column is open, so that the column reads as its, and the bar
     * on the rail's edge stays where the app is: beside the section that holds the current destination, which is
     * filled for that.
     */
    @Test
    fun an_open_section_is_filled_and_the_bar_stays_where_the_app_is() = runComposeUiTest {
        setContent { TestTheme(colors = TOLD_APART) { Rail(selected = "crashes", flyout = SidebarFlyout.Panel) } }
        val current = TOLD_APART.primary.container
        assertEquals(current, drawnAs(section("quality"))[INSIDE, INSIDE], "the section that holds the destination")
        assertEquals(TOLD_APART.surface, drawnAs(section("analytics"))[INSIDE, INSIDE], "a section that is closed")
        assertEquals(barBeside(section("quality")), barOf(SIDEBAR), "the bar, before a column is open")
        onNodeWithTag(section("analytics")).performTouchInput { click() }
        waitForIdle()
        assertEquals(current, drawnAs(section("analytics"))[INSIDE, INSIDE], "the section whose column is open")
        assertEquals(current, drawnAs(section("quality"))[INSIDE, INSIDE], "the section that holds the destination")
        assertEquals(barBeside(section("quality")), barOf(SIDEBAR), "the bar, beside a column that is another's")
    }

    /** A column is drawn in the sidebar's own colours: its fill, and the line between it and the rail. */
    @Test
    fun a_column_is_drawn_in_the_sidebar_s_colours() = runComposeUiTest {
        val own = SidebarColors(container = OWN_PURPLE, content = OWN_AMBER, divider = OWN_BROWN)
        setContent { TestTheme { Rail(flyout = SidebarFlyout.Panel, colors = own) } }
        onNodeWithTag(section("quality")).performTouchInput { click() }
        waitForIdle()
        val sidebar = drawnAs(SIDEBAR)
        assertEquals(OWN_BROWN, sidebar[RAIL_PX, HEIGHT_PX / 2], "the line between the rail and the column")
        assertEquals(OWN_PURPLE, sidebar[RAIL_PX + 2, HEIGHT_PX - 2], "the column's fill")
        assertEquals(OWN_AMBER, inkOf("Quality"), "the section's name")
    }

    /**
     * A finger moves no focus: a column it opens takes none to its first destination, and one that closes under it,
     * a destination in it chosen, hands none back to its section.
     */
    @Test
    fun a_column_opened_by_a_finger_moves_no_focus() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalInputModeManager provides UnderAFinger) {
                    Rail(flyout = SidebarFlyout.Panel)
                }
            }
        }
        onNodeWithTag(section("quality")).performTouchInput { click() }
        waitForIdle()
        onNodeWithTag(item("crashes")).assertIsDisplayed().assertIsNotFocused()
        onNodeWithTag(item("networks")).performTouchInput { click() }
        waitForIdle()
        onNodeWithTag(panel("quality")).assertDoesNotExist()
        onNodeWithTag(section("quality")).assertIsNotFocused()
    }

    /**
     * One column is open at a time: pressing its section again closes it, pressing another section shows that
     * one's, and choosing a destination closes it and asks for the destination.
     */
    @Test
    fun a_column_closes_at_its_section_another_section_and_a_destination() = runComposeUiTest {
        val asked = mutableListOf<String>()
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) { Rail(flyout = SidebarFlyout.Panel, onSelect = { asked += it }) }
        }
        val collapses = SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse)
        val expands = SemanticsMatcher.keyIsDefined(SemanticsActions.Expand)
        onNodeWithTag(section("quality")).assert(expands).assert(!collapses).performTouchInput { click() }
        onNodeWithTag(section("quality")).assert(collapses).assert(!expands).performTouchInput { click() }
        waitForIdle()
        onNodeWithTag(panel("quality")).assertDoesNotExist()
        assertEquals(dp(RAIL), bounds(SIDEBAR).width, "the sidebar, its column closed")

        onNodeWithTag(section("quality")).performSemanticsAction(SemanticsActions.Expand)
        onNodeWithTag(section("analytics")).performTouchInput { click() }
        waitForIdle()
        onNodeWithTag(panel("quality")).assertDoesNotExist()
        onNodeWithTag(panel("analytics")).assertIsDisplayed()
        onNodeWithTag(item("events")).assertIsDisplayed()
        onNodeWithTag(item("crashes")).assertDoesNotExist()

        onNodeWithTag(item("funnels")).performTouchInput { click() }
        waitForIdle()
        assertEquals(listOf("funnels"), asked)
        onNodeWithTag(panel("analytics")).assertDoesNotExist()
        val told = mapOf("destination" to "funnels", "collapsed" to "true")
        val events = analytics.events.map { it.told() }
        assertEquals(Told("Sidebar", "select", SIDEBAR, told), events.last())
        // Every press of a section says what it did, whoever pressed it: a finger, or a screen reader's own action.
        val quality = mapOf("section" to "quality")
        assertEquals(Told("Sidebar", "expand", SIDEBAR, quality), events[0])
        assertEquals(Told("Sidebar", "collapse", SIDEBAR, quality), events[1])
        assertEquals(Told("Sidebar", "expand", SIDEBAR, quality), events[2])
    }

    /**
     * Opened by the keyboard, a column takes the focus to its first destination. Escape closes it, and its section
     * has the focus again.
     */
    @Test
    fun a_column_opened_by_the_keyboard_has_the_focus_and_escape_hands_it_back() = runComposeUiTest {
        setKeyboardContent { TestTheme { Rail(flyout = SidebarFlyout.Panel) } }
        // Nothing has the focus for being drawn: no section's row takes it before its column has been open.
        listOf("quality", "analytics").forEach { onNodeWithTag(section(it)).assertIsNotFocused() }
        onNodeWithTag(section("quality")).requestFocus()
        onNodeWithTag(section("quality")).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        onNodeWithTag(item("crashes")).assertIsFocused()
        onNodeWithTag(item("crashes")).performKeyInput { pressKey(Key.Escape) }
        waitForIdle()
        onNodeWithTag(panel("quality")).assertDoesNotExist()
        onNodeWithTag(section("quality")).assertIsFocused()
    }

    /** From one section's column to another's by the keyboard, the focus is in the column that is open now. */
    @Test
    fun the_focus_goes_to_the_column_that_opened_and_not_back_to_the_one_that_closed() = runComposeUiTest {
        setKeyboardContent { TestTheme { Rail(flyout = SidebarFlyout.Panel) } }
        onNodeWithTag(section("quality")).performSemanticsAction(SemanticsActions.Expand)
        waitForIdle()
        onNodeWithTag(section("analytics")).requestFocus()
        onNodeWithTag(section("analytics")).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        onNodeWithTag(panel("analytics")).assertIsDisplayed()
        onNodeWithTag(item("events")).assertIsFocused()
    }

    /** A pointer that passes over a section opens no column: it would move the page under the pointer. */
    @Test
    fun a_pointer_that_passes_opens_no_column() = runComposeUiTest {
        setContent { TestTheme { Rail(flyout = SidebarFlyout.Panel) } }
        onNodeWithTag(section("quality")).performMouseInput { moveTo(center) }
        waitForIdle()
        onNodeWithTag(panel("quality")).assertDoesNotExist()
        onNodeWithTag(flyout("quality")).assertDoesNotExist()
        assertEquals(dp(RAIL), bounds(SIDEBAR).width)
    }

    /**
     * A column is the rail's: it goes when the sidebar is its column again, and is not there when the rail comes
     * back. It goes with the flyout that asked for it as well.
     */
    @Test
    fun a_column_goes_with_the_rail_and_does_not_come_back_with_it() = runComposeUiTest {
        var collapsed by mutableStateOf(true)
        var flyout by mutableStateOf(SidebarFlyout.Panel)
        setContent { TestTheme { Rail(collapsed = collapsed, flyout = flyout) } }
        onNodeWithTag(section("quality")).performTouchInput { click() }
        onNodeWithTag(panel("quality")).assertIsDisplayed()
        collapsed = false
        waitForIdle()
        onNodeWithTag(panel("quality")).assertDoesNotExist()
        assertEquals(dp(COLUMN), bounds(SIDEBAR).width, "the sidebar, as its column")
        collapsed = true
        waitForIdle()
        onNodeWithTag(panel("quality")).assertDoesNotExist()
        assertEquals(dp(RAIL), bounds(SIDEBAR).width, "the sidebar, as its rail again")

        onNodeWithTag(section("quality")).performTouchInput { click() }
        onNodeWithTag(panel("quality")).assertIsDisplayed()
        flyout = SidebarFlyout.Popup
        waitForIdle()
        onNodeWithTag(panel("quality")).assertDoesNotExist()
        flyout = SidebarFlyout.Panel
        waitForIdle()
        onNodeWithTag(panel("quality")).assertDoesNotExist()
    }

    /**
     * The rail keeps the inset at the window's start, and its rows the ones above and below. A column beside it
     * keeps those above and below, and stands against the rail.
     */
    @Test
    fun the_rail_and_its_column_stand_clear_of_the_insets() = runComposeUiTest {
        val insets = PaddingValues(start = INSET_AT_THE_SIDE, top = INSET_AT_THE_TOP, bottom = INSET_AT_THE_BOTTOM)
        setContent { TestTheme { Rail(flyout = SidebarFlyout.Panel, insets = insets) } }
        val all = bounds(SIDEBAR)
        assertEquals(dp(RAIL) + dp(INSET_AT_THE_SIDE), all.width, "the rail's width")
        val first = bounds(item("overview"))
        assertEquals(dp(INSET_AT_THE_SIDE) + (dp(RAIL) - dp(SQUARE)) / 2, first.left, HALF_A_PIXEL, "a row's start")
        val over = dp(INSET_AT_THE_TOP) + dp(ROOM_OVER_THE_ROWS) + dp(GAP) / 2
        assertEquals(over, first.top - all.top, HALF_A_PIXEL, "over the first row")
        onNodeWithTag(section("quality")).performTouchInput { click() }
        waitForIdle()
        val column = bounds(panel("quality"))
        assertEquals(dp(COLUMN), column.width, "the column's width, with no inset at its start")
        val name = textBounds("Quality")
        assertTrue(name.top >= column.top + dp(INSET_AT_THE_TOP), "the section's name is at $name, in the top inset")
        assertTrue(name.top < column.top + dp(INSET_AT_THE_TOP) + dp(SQUARE), "the name is far from the top: $name")
    }

    /**
     * A column opens out from the rail's edge over the theme's time, the page moving over with it, and is there at
     * once with reduced motion.
     */
    @Test
    fun a_column_opens_over_the_theme_s_time_and_at_once_with_reduced_motion() = runComposeUiTest {
        var reduced by mutableStateOf(false)
        setContent { TestTheme(motion = PantrixMotion(reduceMotion = reduced)) { Rail(flyout = SidebarFlyout.Panel) } }
        val closed = bounds(PAGE).left
        val open = closed + dp(HAIRLINE) + dp(COLUMN)
        mainClock.autoAdvance = false
        onNodeWithTag(section("quality")).performSemanticsAction(SemanticsActions.Expand)
        advanceTimeBy(PART_OF_THE_WAY_MS)
        val midway = bounds(PAGE).left
        assertTrue(midway > closed && midway < open, "the page is at $midway, from $closed to $open")
        advanceTimeBy(LONG_MS)
        assertEquals(open, bounds(PAGE).left, "the page, once the column is open")

        mainClock.autoAdvance = true
        onNodeWithTag(section("quality")).performSemanticsAction(SemanticsActions.Collapse)
        reduced = true
        waitForIdle()
        assertEquals(closed, bounds(PAGE).left, "the page, once the column is closed again")
        mainClock.autoAdvance = false
        onNodeWithTag(section("quality")).performSemanticsAction(SemanticsActions.Expand)
        advanceTimeByFrame()
        advanceTimeByFrame()
        assertEquals(open, bounds(PAGE).left, "the page, a frame after a press with reduced motion")
        onNodeWithTag(section("quality")).performSemanticsAction(SemanticsActions.Collapse)
        advanceTimeByFrame()
        advanceTimeByFrame()
        assertEquals(closed, bounds(PAGE).left, "the page, a frame after the column was closed with reduced motion")
    }

    /**
     * An adaptive sidebar is its rail where its column would leave the page less than the expanded breakpoint, and
     * its column with that much or more, by the room it is given and not by the window. The header and the footer
     * are told which it is. Turned off, the shape is the caller's alone.
     */
    @Test
    fun an_adaptive_sidebar_is_the_rail_in_a_narrow_room_and_the_column_in_a_wide_one() = runComposeUiTest {
        var room by mutableStateOf(JUST_TOO_NARROW)
        val told = mutableMapOf<String, Boolean>()
        setContent {
            TestTheme {
                InARoom(room) {
                    Sidebar(header = { told["header"] = collapsed }, footer = { told["footer"] = collapsed })
                }
            }
        }
        assertEquals(dp(RAIL), bounds(SIDEBAR).width, "in a room a pixel too narrow")
        assertEquals(mapOf("header" to true, "footer" to true), told)
        onNodeWithTag(item("overview")).assertContentDescriptionEquals("Overview")

        room = JUST_WIDE_ENOUGH
        waitForIdle()
        assertEquals(dp(COLUMN), bounds(SIDEBAR).width, "in a room just wide enough")
        assertEquals(mapOf("header" to false, "footer" to false), told)
        onNodeWithText("Overview", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun the_caller_s_word_goes_over_the_room_and_a_sidebar_that_is_not_adaptive_asks_no_room() = runComposeUiTest {
        var room by mutableStateOf(JUST_TOO_NARROW)
        val told = mutableMapOf<String, Boolean>()
        setContent {
            TestTheme {
                Row {
                    InARoom(room) { Sidebar(adaptive = false, header = { told["column"] = collapsed }) }
                    InARoom(room) { Sidebar(collapsed = true, header = { told["rail"] = collapsed }, key = "rail") }
                    InARoom(room) { Sidebar(style = SidebarStyle(width = WIDER_COLUMN), key = "wider") }
                }
            }
        }
        assertEquals(dp(COLUMN), bounds(SIDEBAR).width, "a sidebar that is not adaptive, in a narrow room")
        assertEquals(dp(RAIL), bounds("Sidebar_rail").width, "a collapsed sidebar, in a narrow room")
        room = JUST_WIDE_ENOUGH
        waitForIdle()
        assertEquals(dp(COLUMN), bounds(SIDEBAR).width, "a sidebar that is not adaptive, in a wide room")
        assertEquals(dp(RAIL), bounds("Sidebar_rail").width, "a collapsed sidebar, in a wide room")
        assertEquals(mapOf("column" to false, "rail" to true), told)
        // A wider column leaves the page less: the same room is too narrow for it.
        assertEquals(dp(RAIL), bounds("Sidebar_wider").width, "a wider column, in a room wide enough for the usual")
        room = JUST_WIDE_ENOUGH + (WIDER_COLUMN - COLUMN)
        waitForIdle()
        assertEquals(dp(WIDER_COLUMN), bounds("Sidebar_wider").width, "a wider column, in a room wide enough for it")
    }

    /**
     * A room that widens across the line while a card is up throws the card's anchor away inside a measuring pass.
     * The card goes with it, and the sidebar is its column.
     */
    @Test
    fun a_card_whose_rail_becomes_a_column_while_the_window_is_measured_goes_with_it() = runComposeUiTest {
        var room by mutableStateOf(JUST_TOO_NARROW)
        setContent { TestTheme { InARoom(room) { Sidebar() } } }
        onNodeWithTag(section("quality")).performTouchInput { click() }
        onNodeWithTag(flyout("quality")).assertIsDisplayed()

        room = JUST_WIDE_ENOUGH
        waitForIdle()
        onNodeWithTag(flyout("quality")).assertDoesNotExist()
        assertEquals(dp(COLUMN), bounds(SIDEBAR).width)
        onNodeWithText("Quality", useUnmergedTree = true).assertIsDisplayed()
    }

    /**
     * A row is told apart by its key and not by its place: when a section comes in above an open one, the open one
     * keeps what it had open, all of it at once, and the new one shows nothing of what it holds.
     */
    @Test
    fun a_row_keeps_what_it_remembers_when_a_row_comes_in_above_it() = runComposeUiTest {
        val reports = SidebarItem("reports", "Reports", PantrixIcons.Inbox, listOf(SidebarItem("weekly", "Weekly")))
        var groups by mutableStateOf(listOf(SidebarGroup(OVERVIEW), SidebarGroup(QUALITY, ANALYTICS)))
        setContent {
            TestTheme(motion = PantrixMotion()) {
                Box(Modifier.height(HEIGHT)) {
                    PantrixSidebar(
                        groups = groups,
                        selected = "overview",
                        onSelect = {},
                        expanded = setOf("quality"),
                        onExpandedChange = {},
                        adaptive = false,
                        tagKey = "main"
                    )
                }
            }
        }
        val row = bounds(item("crashes")).height
        mainClock.autoAdvance = false
        groups = listOf(SidebarGroup(OVERVIEW), SidebarGroup(reports, QUALITY, ANALYTICS))
        advanceTimeByFrame()
        advanceTimeByFrame()
        onNodeWithTag(item("weekly")).assertDoesNotExist()
        assertEquals(row, bounds(item("crashes")).height, "a destination of the section that was open already")
        assertEquals(bounds(item("archive")).bottom, bounds(section("analytics")).top, "the section under it")
    }

    /**
     * The shape changes at once and the width follows it over the theme's time, the page beside the sidebar moving
     * with it. What the sidebar holds is laid out as wide as it is going to be, from the start edge, and cut where the
     * width has not come yet: the rail's squares stand where they will stay while the width closes on them, and the
     * column's rows are whole behind the edge that uncovers them. With reduced motion the width is there at once.
     */
    @Test
    fun the_width_follows_the_shape_over_the_theme_s_time_and_at_once_with_reduced_motion() = runComposeUiTest {
        var collapsed by mutableStateOf(false)
        var reduced by mutableStateOf(false)
        val told = mutableListOf<Boolean>()
        setContent {
            TestTheme(motion = PantrixMotion(reduceMotion = reduced)) {
                Rail(collapsed = collapsed, header = { told += this.collapsed })
            }
        }
        assertEquals(dp(COLUMN), bounds(SIDEBAR).width, "the column")
        mainClock.autoAdvance = false
        collapsed = true
        advanceTimeBy(PART_OF_THE_WAY_MS)
        val closing = bounds(SIDEBAR).width
        assertTrue(closing > dp(RAIL) && closing < dp(COLUMN), "the sidebar is $closing wide, on its way to the rail")
        assertEquals(closing, bounds(PAGE).left, "the page, moving with the sidebar")
        assertEquals(true, told.last(), "the header is told the shape at once")
        onNodeWithText("Overview", useUnmergedTree = true).assertDoesNotExist()
        val square = onNodeWithTag(item("overview")).fetchSemanticsNode()
        assertEquals((dp(RAIL) - dp(SQUARE)) / 2, square.positionInRoot.x, HALF_A_PIXEL, "a square, where it will stay")
        assertEquals(dp(SQUARE), square.size.width.toFloat(), "a square's width")
        advanceTimeBy(LONG_MS)
        assertEquals(dp(RAIL), bounds(SIDEBAR).width, "the rail")

        collapsed = false
        advanceTimeBy(PART_OF_THE_WAY_MS)
        val opening = bounds(SIDEBAR).width
        assertTrue(opening > dp(RAIL) && opening < dp(COLUMN), "the sidebar is $opening wide, on its way to the column")
        assertEquals(false, told.last(), "the header is told the shape at once")
        val row = onNodeWithTag(item("overview")).fetchSemanticsNode()
        assertEquals(dp(COLUMN) - dp(PADDING) * 2, row.size.width.toFloat(), "a row, as wide as it is going to be")
        assertEquals(dp(PADDING), row.positionInRoot.x, HALF_A_PIXEL, "a row's start, where it will stay")
        assertEquals(opening, row.boundsInRoot.right, HALF_A_PIXEL, "a row is cut where the width has not come yet")
        advanceTimeBy(LONG_MS)
        assertEquals(dp(COLUMN), bounds(SIDEBAR).width, "the column again")

        reduced = true
        advanceTimeBy(LONG_MS)
        collapsed = true
        advanceTimeByFrame()
        advanceTimeByFrame()
        assertEquals(dp(RAIL), bounds(SIDEBAR).width, "the rail, a frame after it was asked for with reduced motion")
    }

    /** An adaptive sidebar measures by the column it has now: one that gets wider can come to crowd the page. */
    @Test
    fun an_adaptive_sidebar_follows_a_column_that_gets_wider() = runComposeUiTest {
        var wider by mutableStateOf(false)
        setContent {
            TestTheme {
                InARoom(JUST_WIDE_ENOUGH) { Sidebar(style = SidebarStyle(width = WIDER_COLUMN).takeIf { wider }) }
            }
        }
        assertEquals(dp(COLUMN), bounds(SIDEBAR).width)
        wider = true
        waitForIdle()
        assertEquals(dp(RAIL), bounds(SIDEBAR).width, "the room is too narrow for the wider column")
    }

    /** The caller's modifier is the sidebar's own, adaptive or not: once, on what a parent lays out. */
    @Test
    fun the_caller_s_modifier_is_on_the_sidebar_itself_adaptive_or_not() = runComposeUiTest {
        setContent {
            TestTheme {
                Row(Modifier.height(HEIGHT)) {
                    listOf("adaptive" to true, "fixed" to false).forEach { (name, adaptive) ->
                        PantrixSidebar(
                            groups = GROUPS,
                            selected = null,
                            onSelect = {},
                            expanded = emptySet(),
                            onExpandedChange = {},
                            modifier = Modifier.testTag(name),
                            collapsed = true,
                            adaptive = adaptive
                        )
                    }
                }
            }
        }
        assertEquals(dp(RAIL) to dp(HEIGHT), bounds("adaptive").let { it.width to it.height })
        assertEquals(dp(RAIL) to dp(HEIGHT), bounds("fixed").let { it.width to it.height })
        assertEquals(bounds("adaptive").right, bounds("fixed").left, "the two, side by side")
    }

    /** A press is reported with the shape the sidebar has when it is pressed: its column, then its rail. */
    @Test
    fun a_press_is_reported_with_the_shape_the_sidebar_has_now() = runComposeUiTest {
        var collapsed by mutableStateOf(false)
        val analytics = RecordingAnalytics()
        setContent { TestTheme(analytics = analytics) { Rail(collapsed = collapsed) } }
        onNodeWithTag(item("projects")).performTouchInput { click() }
        collapsed = true
        waitForIdle()
        onNodeWithTag(item("overview")).performTouchInput { click() }
        val told = analytics.events.map { it.props.getValue("destination") to it.props.getValue("collapsed") }
        assertEquals(listOf("projects" to "false", "overview" to "true"), told)
    }

    /** The column is a list of places to go: a row's detail is written beside a rail, and not in the column. */
    @Test
    fun the_column_writes_no_detail() = runComposeUiTest {
        setContent { TestTheme { Rail(collapsed = false, expanded = setOf("quality")) } }
        onNodeWithText("Crashes", useUnmergedTree = true).assertIsDisplayed()
        onNodeWithText("87 open", useUnmergedTree = true).assertDoesNotExist()
        onNodeWithText("3 alerts", useUnmergedTree = true).assertDoesNotExist()
    }

    /**
     * A row of the rail shows the keyboard's focus by the theme's ring inside its square, and a pointer over it by a
     * faint fill that stops at the square's round corners.
     */
    @Test
    fun a_row_of_the_rail_shows_the_focus_and_a_pointer_inside_its_square() = runComposeUiTest {
        setKeyboardContent { TestTheme { Rail(flyout = SidebarFlyout.Panel) } }
        val ring = LIGHT_THEME.focusRing
        assertFalse(drawnAs(SIDEBAR).shows(ring), "a ring where nothing has the focus")
        onNodeWithTag(item("projects")).requestFocus()
        waitForIdle()
        val square = bounds(item("projects"))
        val all = bounds(SIDEBAR)
        val drawn = drawnAs(SIDEBAR).boundsOf(ring)
        val expected = IntRect(
            left = (square.left - all.left).roundToInt(),
            top = (square.top - all.top).roundToInt(),
            right = (square.right - all.left).roundToInt(),
            bottom = (square.bottom - all.top).roundToInt()
        )
        assertEquals(expected, drawn, "where the ring is on the rail")
        val row = drawnAs(item("projects"))
        assertClose(ring, row[RING_PX - 1, row.height / 2], "the ring's inner edge")
        assertFalse(row[RING_PX, row.height / 2].isCloseTo(ring), "the ring is wider than the platform's")

        val surface = LIGHT_THEME.surface
        assertEquals(surface, drawnAs(section("analytics"))[INSIDE, INSIDE], "a row at rest")
        onNodeWithTag(section("analytics")).performMouseInput { moveTo(center) }
        waitForIdle()
        val marked = LIGHT_THEME.textSecondary.copy(alpha = HOVER_SHARE).compositeOver(surface)
        assertClose(marked, drawnAs(section("analytics"))[INSIDE, INSIDE], "a row under a pointer")
        assertEquals(surface, drawnAs(section("analytics"))[0, 0], "the mark runs past the square's round corner")
    }

    /**
     * Where the node tagged [tag] is on the screen, uncut by the window's edge: a card is a popup, a window of its own
     * placed over the app's.
     */
    private fun ComposeUiTest.bounds(tag: String): Rect = onNodeWithTag(tag).fetchSemanticsNode().onTheScreen()

    private fun ComposeUiTest.textBounds(text: String): Rect =
        onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().onTheScreen()

    /** This node's bounds in its root, moved to where its window was told to go on the screen. */
    private fun SemanticsNode.onTheScreen(): Rect = boundsInRoot.translate(positionOnTheScreen - positionInWindow)

    /**
     * The rows of the picture of the sidebar tagged [sidebar] in which the rail's bar is drawn, soft ends and all, or
     * null where there is none: down the column [x], the bar's middle at the left edge unless told. The rail's own
     * [fill] is no bar, and neither is a [line] between two groups, which runs from edge to edge.
     */
    private fun ComposeUiTest.barOf(
        sidebar: String,
        x: Int = MARKER_PX / 2,
        line: Color = TOLD_APART.divider,
        fill: Color = TOLD_APART.surface
    ): IntRange? {
        val rail = drawnAs(sidebar)
        val rows = (0 until rail.height).filter { y -> !rail[x, y].isCloseTo(fill) && !rail[x, y].isCloseTo(line) }
        return if (rows.isEmpty()) null else rows.first()..rows.last()
    }

    /** The rows the bar beside the row tagged [row] is to be drawn in, in the picture of the sidebar [sidebar]. */
    private fun ComposeUiTest.barBeside(
        row: String,
        sidebar: String = SIDEBAR
    ): IntRange {
        val square = bounds(row)
        val top = square.top - bounds(sidebar).top
        // The row is taller than its square by the gap, and the bar shorter than the row by half the padding twice.
        val ends = dp(PADDING) / 2 - dp(GAP) / 2
        return (top + ends).roundToInt() until (top + square.height - ends).roundToInt()
    }

    /** A length in pixels, at the test's density. */
    private fun ComposeUiTest.dp(value: Dp): Float = with(density) { value.toPx() }
}

/**
 * A rail that keeps where it is, as an app does, in a row [height] tall with a page beside it: what moves over when a
 * section's column opens, and what can hold the focus while a card comes and goes.
 */
@Composable
private fun Rail(
    selected: String? = "overview",
    flyout: SidebarFlyout = SidebarFlyout.Popup,
    collapsed: Boolean = true,
    groups: List<SidebarGroup> = GROUPS,
    footerItems: List<SidebarItem> = emptyList(),
    expanded: Set<String> = emptySet(),
    header: (@Composable SidebarSlotScope.() -> Unit)? = null,
    colors: SidebarColors? = null,
    style: SidebarStyle? = null,
    insets: PaddingValues = PaddingValues(),
    height: Dp = HEIGHT,
    key: String = "main",
    onSelect: (String) -> Unit = {},
    onExpandedChange: (Set<String>) -> Unit = {}
) {
    var where by remember { mutableStateOf(selected) }
    Row(Modifier.height(height).background(COLOR_PAGE)) {
        PantrixSidebar(
            groups = groups,
            selected = where,
            onSelect = {
                where = it
                onSelect(it)
            },
            expanded = expanded,
            onExpandedChange = onExpandedChange,
            collapsed = collapsed,
            adaptive = false,
            flyout = flyout,
            style = style,
            colors = colors,
            header = header,
            footerItems = footerItems,
            insets = insets,
            tagKey = key
        )
        Box(Modifier.testTag("Page_$key").width(PAGE_WIDTH).fillMaxHeight().focusable())
    }
}

/** A sidebar that is adaptive unless it is told otherwise, as tall as the tests' sidebars are. */
@Composable
private fun Sidebar(
    collapsed: Boolean = false,
    adaptive: Boolean = true,
    style: SidebarStyle? = null,
    header: (@Composable SidebarSlotScope.() -> Unit)? = null,
    footer: (@Composable SidebarSlotScope.() -> Unit)? = null,
    key: String = "main"
) {
    PantrixSidebar(
        groups = GROUPS,
        selected = "overview",
        onSelect = {},
        expanded = emptySet(),
        onExpandedChange = {},
        collapsed = collapsed,
        adaptive = adaptive,
        style = style,
        header = header,
        footer = footer,
        tagKey = key
    )
}

/**
 * A room [width] wide and as tall as the tests' sidebars, whatever the test's window is: what is in it is offered
 * that width, and starts at the room's start.
 */
@Composable
private fun InARoom(
    width: Dp,
    content: @Composable () -> Unit
) {
    Box(Modifier.height(HEIGHT).wrapContentWidth(align = Alignment.Start, unbounded = true).width(width)) { content() }
}

private fun PantrixUiEvent.told(): Told = Told(component, action, testTag, props)

/** A window that is being touched, and stays so whatever is asked of it. */
private object UnderAFinger : InputModeManager {
    override val inputMode: InputMode get() = InputMode.Touch

    override fun requestInputMode(inputMode: InputMode): Boolean = false
}

private fun item(key: String): String = "$SIDEBAR.Item_$key"

private fun section(key: String): String = "$SIDEBAR.Section_$key"

private fun flyout(key: String): String = "$SIDEBAR.Flyout_$key"

private fun panel(key: String): String = "$SIDEBAR.Panel_$key"

private val OVERVIEW = SidebarItem("overview", "Overview", PantrixIcons.Star)
private val PROJECTS = SidebarItem("projects", "Projects", PantrixIcons.Folder)
private val QUALITY = SidebarItem(
    key = "quality",
    label = "Quality",
    icon = PantrixIcons.Search,
    children = listOf(
        SidebarItem("crashes", "Crashes", detail = "87 open"),
        SidebarItem("networks", "Networks"),
        SidebarItem("archive", "Archive", enabled = false)
    ),
    detail = "3 alerts"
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
private val GROUPS = listOf(SidebarGroup(OVERVIEW, PROJECTS), SidebarGroup(QUALITY, ANALYTICS, BILLING))

/** A row's icon, to draw beside a rail and compare with its row. */
private val REFERENCES = listOf("folder" to PantrixIcons.Folder)

private const val SIDEBAR = "Sidebar_main"
private const val PAGE = "Page_main"
private const val LONG_NAME = "The reports of the third quarter, as they were sent to the board in the spring"

private val HEIGHT = 600.dp
private const val HEIGHT_PX = 600
private val PAGE_WIDTH = 200.dp

/** The Android preset, which the tests that name no platform run in, and a popover's gap and narrowest width there. */
private val RAIL = 76.dp
private const val RAIL_PX = 76
private val COLUMN = 248.dp
private val SQUARE = 48.dp
private val ICON = 24.dp
private val PADDING = 12.dp
private const val MARKER_PX = 4
private val POPOVER_GAP = 8.dp
private val POPOVER_NARROWEST = 112.dp

/** The room over the first row, the gap a row is taller than its square by, and a line. */
private val ROOM_OVER_THE_ROWS = 8.dp
private val GAP = 4.dp
private val HAIRLINE = 1.dp

private val INSET_AT_THE_SIDE = 20.dp
private val INSET_AT_THE_TOP = 30.dp
private val INSET_AT_THE_BOTTOM = 10.dp

/** A room a pixel too narrow for the column beside a page of the expanded breakpoint's 840dp, and one just as wide. */
private val JUST_TOO_NARROW = 1087.dp
private val JUST_WIDE_ENOUGH = 1088.dp
private val WIDER_COLUMN = 300.dp

/** Inside a row's fill, clear of its round corner. */
private const val INSIDE = 6

/** How far into the page, from its start, is still between the rail and a card: the card stands a gap of 8 away. */
private const val IN_THE_GAP = 3f

/**
 * Enough for what a pointer did to be drawn; less than the 140 milliseconds a card waits for a pointer that left;
 * and long enough for anything that was waiting to have happened.
 */
private const val A_MOMENT_MS = 50L
private const val WITHIN_THE_GRACE_MS = 100L
private const val LONG_MS = 400L

/** Part of the way through the theme's 200 milliseconds. */
private const val PART_OF_THE_WAY_MS = 100L
private const val HALF_A_PIXEL = 0.5f
private const val ONE_PIXEL = 1f

/** The platform's focus ring on Android, 2dp at the tests' one pixel to a dp, and a pointer's share of a row's ink. */
private const val RING_PX = 2
private const val HOVER_SHARE = 0.08f
