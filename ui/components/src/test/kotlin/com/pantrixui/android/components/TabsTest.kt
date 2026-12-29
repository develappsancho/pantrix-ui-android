package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isNotFocused
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onParent
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.container.tab.PantrixTabs
import com.pantrixui.android.components.container.tab.TabIndicator
import com.pantrixui.android.components.container.tab.TabItem
import com.pantrixui.android.components.container.tab.TabsStyle
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.contrastRatio
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A row of tabs: each a tab that says whether it is selected, chosen by a press or by the arrow keys, with the
 * selected one the row's only stop for Tab. The mark of the selected tab is where that tab is, in every frame but
 * the ones it slides in. A tab is a touch target whatever its style says, and a row that scrolls keeps the selected
 * tab in its middle.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every behaviour of the tabs: their indicator, their scroll, their keys and their badges.
class TabsTest {
    @Test
    fun tabs_are_tabs_in_one_group_that_say_which_is_selected() = runComposeUiTest {
        setContent { TestTheme { MailTabs() } }
        onNodeWithTag("Tabs_$ROW.Tab_inbox")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
            .assertTextEquals("Inbox")
            .assertIsSelected()
        onNodeWithTag("Tabs_$ROW.Tab_sent").assertIsNotSelected()
        // One group, so that a screen reader can say "tab 1 of 4" where the platform does.
        onNodeWithTag("Tabs_$ROW.Tab_inbox")
            .onParent()
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup))
    }

    @Test
    fun a_press_selects_a_tab_and_reports_where_and_how_and_never_its_label() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setContent { TestTheme(analytics = analytics) { TestScope("Mail") { MailTabs() } } }
        onNodeWithTag("Mail.Tabs_$ROW.Tab_sent").performClick().assertIsSelected()
        assertEquals(
            PantrixUiEvent(
                component = "Tabs",
                action = "select",
                testTag = "Mail.Tabs_mail",
                screen = "Mail",
                props = mapOf("index" to "2", "via" to "click")
            ),
            analytics.events.single()
        )
    }

    /** A row with a key names its tabs inside its own tag: the same tabs twice are told apart. */
    @Test
    fun two_rows_with_the_same_tabs_tag_their_tabs_apart() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    MailTabs()
                    PantrixTabs(tabs = MAIL, selectedIndex = 3, onSelect = {}, tagKey = "archive")
                }
            }
        }
        onNodeWithTag("Tabs_mail.Tab_sent").performClick().assertIsSelected()
        onNodeWithTag("Tabs_archive.Tab_sent").assertIsNotSelected()
        onNodeWithTag("Tabs_archive.Tab_drafts").assertIsSelected()
    }

    @Test
    fun a_tab_without_a_key_is_tagged_by_its_place_in_the_row() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixTabs(tabs = listOf(TabItem("One"), TabItem("Two")), selectedIndex = 1, onSelect = {})
            }
        }
        onNodeWithTag("Tab_0").assertTextEquals("One").assertIsNotSelected()
        onNodeWithTag("Tab_1").assertTextEquals("Two").assertIsSelected()
    }

    @Test
    fun a_tab_that_is_disabled_cannot_be_selected_and_reports_nothing() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setContent { TestTheme(analytics = analytics) { MailTabs(disabled = "sent") } }
        onNodeWithTag("Tabs_$ROW.Tab_sent").assertIsNotEnabled().performClick().assertIsNotSelected()
        assertTrue(analytics.events.isEmpty(), "a disabled tab reported ${analytics.events}")
    }

    @Test
    fun an_index_outside_the_tabs_selects_none_and_draws_no_mark() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                Strip { MailTabs(initial = -1) }
            }
        }
        MAIL.forEach { tab -> onNodeWithTag("Tabs_$ROW.Tab_${tab.tagKey}").assertIsNotSelected() }
        assertNull(underline(colors), "a mark under no tab")
        // The row still has a stop for Tab: the first tab that can be selected.
        onNodeWithTag("Tabs_$ROW.Tab_inbox").requestFocus().assertIsFocused()
    }

    /** Tabs that are still on their way, as a list of categories is while it loads: no row, and no line under it. */
    @Test
    fun a_row_without_tabs_takes_no_room_and_draws_nothing() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                Box(Modifier.width(ROW_WIDTH).background(colors.surface).testTag("around")) {
                    Column {
                        Box(Modifier.width(ROW_WIDTH).height(EMPTY_MARGIN))
                        PantrixTabs(tabs = emptyList(), selectedIndex = 0, onSelect = {}, tagKey = "empty")
                        Box(Modifier.width(ROW_WIDTH).height(EMPTY_MARGIN))
                    }
                }
            }
        }
        assertEquals(0.dp, onNodeWithTag("Tabs_empty").getBoundsInRoot().height)
        val pixels = onNodeWithTag("around").captureToImage().toPixelMap()
        (0 until pixels.height).forEach { y ->
            assertClose(colors.surface, pixels[pixels.width / 2, y], "row $y around the empty tabs")
        }
    }

    @Test
    fun the_arrow_keys_move_the_selection_and_the_focus_goes_with_it() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setContent { TestTheme(analytics = analytics) { MailTabs() } }
        onNodeWithTag("Tabs_$ROW.Tab_inbox").requestFocus().performKeyInput { pressKey(Key.DirectionRight) }
        onNodeWithTag("Tabs_$ROW.Tab_starred").assertIsSelected().assertIsFocused()
        onNodeWithTag("Tabs_$ROW.Tab_starred").performKeyInput { pressKey(Key.DirectionLeft) }
        onNodeWithTag("Tabs_$ROW.Tab_inbox").assertIsSelected().assertIsFocused()
        assertEquals(listOf("1" to "key", "0" to "key"), analytics.events.map { it.props["index"] to it.props["via"] })
    }

    @Test
    fun right_to_left_the_left_arrow_moves_to_the_next_tab() = runComposeUiTest {
        setContent { TestTheme { Strip(direction = LayoutDirection.Rtl) { MailTabs() } } }
        onNodeWithTag("Tabs_$ROW.Tab_inbox").requestFocus().performKeyInput { pressKey(Key.DirectionLeft) }
        onNodeWithTag("Tabs_$ROW.Tab_starred").assertIsSelected().assertIsFocused()
        onNodeWithTag("Tabs_$ROW.Tab_starred").performKeyInput { pressKey(Key.DirectionRight) }
        onNodeWithTag("Tabs_$ROW.Tab_inbox").assertIsSelected()
    }

    @Test
    fun home_and_end_move_to_the_first_and_the_last_tab_that_can_be_selected() = runComposeUiTest {
        setContent { TestTheme { MailTabs(disabled = "drafts") } }
        onNodeWithTag("Tabs_$ROW.Tab_inbox").requestFocus().performKeyInput { pressKey(Key.MoveEnd) }
        onNodeWithTag("Tabs_$ROW.Tab_sent").assertIsSelected().assertIsFocused()
        onNodeWithTag("Tabs_$ROW.Tab_sent").performKeyInput { pressKey(Key.MoveHome) }
        onNodeWithTag("Tabs_$ROW.Tab_inbox").assertIsSelected().assertIsFocused()
    }

    @Test
    fun the_arrows_wrap_around_and_skip_a_tab_that_is_disabled() = runComposeUiTest {
        setContent { TestTheme { MailTabs(initial = 3, disabled = "starred") } }
        onNodeWithTag("Tabs_$ROW.Tab_drafts").requestFocus().performKeyInput { pressKey(Key.DirectionRight) }
        onNodeWithTag("Tabs_$ROW.Tab_inbox").assertIsSelected()
        onNodeWithTag("Tabs_$ROW.Tab_inbox").performKeyInput { pressKey(Key.DirectionRight) }
        onNodeWithTag("Tabs_$ROW.Tab_sent").assertIsSelected()
    }

    @Test
    fun with_one_tab_that_can_be_selected_the_arrows_stay_on_it_and_report_nothing() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                PantrixTabs(
                    tabs = MAIL.map { tab -> TabItem(tab.label, enabled = tab.tagKey == "sent", tagKey = tab.tagKey) },
                    selectedIndex = 2,
                    onSelect = {},
                    tagKey = ROW
                )
            }
        }
        onNodeWithTag("Tabs_$ROW.Tab_sent").requestFocus()
        listOf(Key.DirectionRight, Key.DirectionLeft, Key.MoveHome, Key.MoveEnd).forEach { key ->
            onNodeWithTag("Tabs_$ROW.Tab_sent").performKeyInput { pressKey(key) }
            onNodeWithTag("Tabs_$ROW.Tab_sent").assertIsSelected().assertIsFocused()
        }
        assertTrue(analytics.events.isEmpty(), "keys that moved nothing reported ${analytics.events}")
    }

    /** A selected tab that cannot be selected any more cannot hold the focus: the stop is the first tab that can. */
    @Test
    fun a_row_whose_selected_tab_is_disabled_can_still_be_reached() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixButton(text = "Before", onClick = {}, tagKey = "before")
                    MailTabs(initial = 2, disabled = "sent")
                }
            }
        }
        onNodeWithTag("Button_before").requestFocus().performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag("Tabs_$ROW.Tab_inbox").assertIsFocused()
    }

    @Test
    fun tab_stops_only_on_the_selected_tab() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                Column {
                    PantrixButton(text = "Before", onClick = {}, tagKey = "before")
                    MailTabs(initial = 1)
                    PantrixButton(text = "After", onClick = {}, tagKey = "after")
                }
            }
        }
        onNodeWithTag("Button_before").requestFocus().performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag("Tabs_$ROW.Tab_starred").assertIsFocused().performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag("Button_after").assertIsFocused()
    }

    /**
     * A press on a tab takes the focus to it wherever a tab can take the focus: while a keyboard is in use. The tab
     * was not the row's stop when it was pressed, and cannot take the focus by itself. The arrow keys then carry on
     * from the tab the pointer chose, and not from wherever the focus was left.
     */
    @Test
    fun a_press_on_a_tab_takes_the_focus_to_it() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                Column {
                    PantrixButton(text = "Before", onClick = {}, tagKey = "before")
                    MailTabs()
                }
            }
        }
        onNodeWithTag("Button_before").requestFocus().assertIsFocused()
        onNodeWithTag("Tabs_$ROW.Tab_sent").performClick()
        onNodeWithTag("Tabs_$ROW.Tab_sent").assertIsSelected().assertIsFocused()
        onNodeWithTag("Tabs_$ROW.Tab_sent").performKeyInput { pressKey(Key.DirectionLeft) }
        onNodeWithTag("Tabs_$ROW.Tab_starred").assertIsSelected().assertIsFocused()
    }

    /** A press the app turns down leaves the focus on the tab that is selected, the row's stop. */
    @Test
    fun a_press_the_app_turned_down_leaves_the_focus_on_the_selected_tab() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                Column {
                    PantrixButton(text = "Before", onClick = {}, tagKey = "before")
                    PantrixTabs(tabs = MAIL, selectedIndex = 0, onSelect = {}, tagKey = ROW)
                }
            }
        }
        onNodeWithTag("Button_before").requestFocus().assertIsFocused()
        onNodeWithTag("Tabs_$ROW.Tab_sent").performClick()
        onNodeWithTag("Tabs_$ROW.Tab_sent").assertIsNotSelected().assert(isNotFocused())
        onNodeWithTag("Tabs_$ROW.Tab_inbox").assertIsSelected().assertIsFocused()
    }

    /**
     * An app whose state lives in a holder answers a selection after the event, not during it. The focus waits for
     * the tab to be selected, since a tab that is not selected cannot hold it.
     */
    @Test
    fun the_focus_goes_with_a_selection_the_app_makes_a_frame_later() = runComposeUiTest {
        var selected by mutableIntStateOf(0)
        var asked: Int? = null
        setContent {
            TestTheme { PantrixTabs(tabs = MAIL, selectedIndex = selected, onSelect = { asked = it }, tagKey = ROW) }
        }
        onNodeWithTag("Tabs_$ROW.Tab_inbox").requestFocus().performKeyInput { pressKey(Key.DirectionRight) }
        onNodeWithTag("Tabs_$ROW.Tab_inbox").assertIsSelected().assertIsFocused()
        selected = assertNotNull(asked)
        waitForIdle()
        onNodeWithTag("Tabs_$ROW.Tab_starred").assertIsSelected().assertIsFocused()
    }

    /**
     * A key asks for the next tab, and the app may say no: unsaved changes, a view that is not ready. Nothing is left
     * waiting for it. When that tab is selected later, by anything, the focus stays where the user has since put it.
     */
    @Test
    fun a_selection_the_app_turned_down_takes_no_focus_later() = runComposeUiTest {
        var selected by mutableIntStateOf(0)
        setKeyboardContent {
            TestTheme {
                Column {
                    PantrixTabs(tabs = MAIL, selectedIndex = selected, onSelect = {}, tagKey = ROW)
                    PantrixButton(text = "After", onClick = {}, tagKey = "after")
                }
            }
        }
        onNodeWithTag("Tabs_$ROW.Tab_inbox").requestFocus().performKeyInput { pressKey(Key.DirectionRight) }
        onNodeWithTag("Tabs_$ROW.Tab_inbox").assertIsSelected().assertIsFocused()
        onNodeWithTag("Button_after").requestFocus().assertIsFocused()
        selected = 1
        waitForIdle()
        onNodeWithTag("Tabs_$ROW.Tab_starred").assertIsSelected()
        onNodeWithTag("Button_after").assertIsFocused()
    }

    /**
     * The selected tab is the row's one stop. When the selection moves while a tab has the focus, as a pager swiped
     * to the next view moves it, the focus moves along: left behind, it would be on a tab that can no longer hold
     * it, and the keyboard would have lost its place.
     */
    @Test
    fun the_focus_follows_a_selection_made_from_outside_while_the_tabs_have_it() = runComposeUiTest {
        var selected by mutableIntStateOf(0)
        setContent { TestTheme { PantrixTabs(tabs = MAIL, selectedIndex = selected, onSelect = {}, tagKey = ROW) } }
        onNodeWithTag("Tabs_$ROW.Tab_inbox").requestFocus().assertIsFocused()
        selected = 2
        waitForIdle()
        onNodeWithTag("Tabs_$ROW.Tab_sent").assertIsSelected().assertIsFocused()
    }

    @Test
    fun a_selection_made_from_outside_takes_no_focus_from_elsewhere() = runComposeUiTest {
        var selected by mutableIntStateOf(0)
        setKeyboardContent {
            TestTheme {
                Column {
                    PantrixTabs(tabs = MAIL, selectedIndex = selected, onSelect = {}, tagKey = ROW)
                    PantrixButton(text = "After", onClick = {}, tagKey = "after")
                }
            }
        }
        onNodeWithTag("Button_after").requestFocus().assertIsFocused()
        selected = 2
        waitForIdle()
        onNodeWithTag("Tabs_$ROW.Tab_sent").assertIsSelected()
        onNodeWithTag("Button_after").assertIsFocused()
    }

    @Test
    fun fixed_tabs_share_the_row_s_width() = runComposeUiTest {
        setContent { TestTheme { Strip { MailTabs() } } }
        MAIL.forEach { tab ->
            assertEquals(ROW_WIDTH / MAIL.size, onNodeWithTag("Tabs_$ROW.Tab_${tab.tagKey}").getBoundsInRoot().width)
        }
    }

    @Test
    fun scrollable_tabs_are_as_wide_as_their_labels_and_no_narrower_than_the_style_says() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixTabs(
                    tabs = listOf(TabItem("On", tagKey = "short"), TabItem("A far longer label", tagKey = "long")),
                    selectedIndex = 0,
                    onSelect = {},
                    scrollable = true
                )
            }
        }
        assertEquals(ANDROID_MIN_TAB_WIDTH, onNodeWithTag("Tab_short").getBoundsInRoot().width)
        val long = onNodeWithTag("Tab_long").getBoundsInRoot().width
        assertTrue(long > ANDROID_MIN_TAB_WIDTH, "the long label's tab is $long wide")
    }

    /**
     * A style may ask for short tabs, and a compact density does: 48dp times 0.85. A tab still takes Android's touch
     * target, because a finger has to hit it.
     */
    @Test
    fun a_tab_is_never_shorter_than_android_s_touch_target() = runComposeUiTest {
        setContent {
            Column {
                TestTheme {
                    TestScope("styled") { MailTabs(style = TabsStyle(height = SHORT_TAB)) }
                }
                TestTheme(density = PantrixDensity.Compact) {
                    TestScope("compact") { MailTabs() }
                }
            }
        }
        assertEquals(ANDROID_TOUCH_TARGET, onNodeWithTag("styled.Tabs_$ROW.Tab_inbox").getBoundsInRoot().height)
        assertEquals(ANDROID_TOUCH_TARGET, onNodeWithTag("compact.Tabs_$ROW.Tab_inbox").getBoundsInRoot().height)
    }

    @Test
    fun an_icon_sits_before_the_label_in_the_label_s_colour() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                Strip {
                    PantrixTabs(
                        tabs = listOf(
                            TabItem("Inbox", icon = PantrixIcons.Inbox, tagKey = "inbox"),
                            TabItem("Starred", icon = PantrixIcons.Star, tagKey = "starred")
                        ),
                        selectedIndex = 0,
                        onSelect = {},
                        tagKey = ROW
                    )
                }
            }
        }
        val pixels = rowPixels()
        val middle = pixels.height / 2
        listOf("Inbox" to colors.primary.color, "Starred" to colors.textSecondary).forEach { (label, color) ->
            val text = onNodeWithText(label, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            val tab = onNodeWithTag("Tabs_$ROW.Tab_${label.lowercase()}").fetchSemanticsNode().boundsInRoot
            val drawn = (tab.left.roundToInt() until text.left.roundToInt()).count { x ->
                (middle - ICON_REACH..middle + ICON_REACH).any { y -> pixels[x, y].isCloseTo(color) }
            }
            assertTrue(drawn > 0, "nothing in $label's colour is drawn before it")
        }
    }

    @Test
    fun a_label_is_coloured_by_what_its_tab_is() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                Column {
                    MailTabs(disabled = "drafts")
                    TestScope("pills") { MailTabs(style = TabsStyle(indicator = TabIndicator.Pill)) }
                }
            }
        }
        val labels = listOf("Inbox", "Starred", "Drafts").associateWith { labelColors(it) }
        assertEquals(colors.primary.color, labels.getValue("Inbox").first(), "selected")
        assertEquals(colors.textSecondary, labels.getValue("Starred").first(), "not selected")
        assertEquals(colors.textDisabled, labels.getValue("Drafts").first(), "disabled")
        // On a pill the label sits on the primary role's container, and takes the colour paired with it.
        assertEquals(colors.primary.onContainer, labels.getValue("Inbox").last(), "selected, on a pill")
        assertEquals(colors.textSecondary, labels.getValue("Starred").last(), "not selected, in a row of pills")
    }

    @Test
    fun the_labels_read_on_the_page_and_on_a_surface_in_the_light_theme_and_the_dark() {
        mapOf("light" to PantrixColors.Light, "dark" to PantrixColors.Dark).forEach { (theme, colors) ->
            listOf("the page" to colors.background, "a surface" to colors.surface).forEach { (name, fill) ->
                assertReads(colors.primary.color, fill, "$theme: the selected label on $name")
                assertReads(colors.textSecondary, fill, "$theme: a label that is not selected on $name")
            }
            assertReads(colors.primary.onContainer, colors.primary.container, "$theme: the label on a pill")
        }
    }

    @Test
    fun the_underline_runs_under_the_selected_tab_over_the_row_s_hairline() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                Strip { MailTabs(initial = 1) }
            }
        }
        val starred = columnsOfTab("starred")
        val pixels = rowPixels()
        assertSpansTab("starred", pixels.columnsOf(colors.primary.color, y = pixels.height - 1))
        // Three pixels thick on Android, and the hairline under the whole row beside it.
        val middle = (starred.first + starred.last) / 2
        assertClose(colors.primary.color, pixels[middle, pixels.height - ANDROID_LINE], "the top of the line")
        assertClose(colors.surface, pixels[middle, pixels.height - ANDROID_LINE - 1], "above the line")
        assertClose(colors.divider, pixels[starred.first - 1, pixels.height - 1], "before the line")
        assertClose(colors.divider, pixels[pixels.width - 1, pixels.height - 1], "at the row's end")
        onNodeWithTag("Tabs_$ROW.Tab_drafts").performClick()
        assertSpansTab("drafts", underline(colors))
    }

    /**
     * A tab opened and chosen at once has the mark slide to it; one that closes before the chosen one leaves the mark
     * under the chosen tab where it stands now; and a tab that did not move keeps its place for the mark to go to.
     */
    @Test
    fun the_mark_follows_the_selected_tab_when_one_before_it_closes() = runComposeUiTest {
        lateinit var colors: PantrixColors
        // Tabs as wide as their words, of one width each: the third takes the second's place as it was.
        mainClock.autoAdvance = false
        var numbers by mutableStateOf(listOf(1, 2, 3))
        var selected by mutableStateOf(0)
        setContent {
            TestTheme(motion = PantrixMotion()) {
                colors = PantrixTheme.colors
                Strip {
                    PantrixTabs(
                        tabs = numbers.map { TabItem(label = "Document $it", tagKey = "document$it") },
                        selectedIndex = selected,
                        onSelect = { selected = it },
                        scrollable = true,
                        tagKey = ROW
                    )
                }
            }
        }
        settle()
        assertSpansTab("document1", underline(colors))
        // A tab opened at the end and chosen at once.
        numbers = listOf(1, 2, 3, 4)
        selected = 3
        advanceTimeBy(SLIDE_MILLIS * 2)
        assertSpansTab("document4", underline(colors))
        selected = 2
        advanceTimeBy(SLIDE_MILLIS * 2)
        assertSpansTab("document3", underline(colors))
        numbers = listOf(1, 3, 4)
        selected = 1
        advanceTimeBy(SLIDE_MILLIS * 2)
        assertSpansTab("document3", underline(colors))
        onNodeWithTag("Tabs_$ROW.Tab_document1").performClick()
        advanceTimeBy(SLIDE_MILLIS * 2)
        assertSpansTab("document1", underline(colors))
    }

    @Test
    fun the_mark_slides_to_the_tab_selected_next_and_ends_under_it() = runComposeUiTest {
        mainClock.autoAdvance = false
        lateinit var colors: PantrixColors
        setContent {
            TestTheme(motion = PantrixMotion()) {
                colors = PantrixTheme.colors
                Strip { MailTabs() }
            }
        }
        settle()
        assertSpansTab("inbox", underline(colors))
        onNodeWithTag("Tabs_$ROW.Tab_sent").performClick()
        // It sets off from where it is: in the frame that selects the tab, the mark has not jumped to it.
        advanceTimeByFrame()
        onNodeWithTag("Tabs_$ROW.Tab_sent").assertIsSelected()
        assertSpansTab("inbox", underline(colors))
        advanceTimeBy(SLIDE_MILLIS / 2)
        val midway = assertNotNull(underline(colors), "the mark vanished on its way")
        assertTrue(
            midway.first > columnsOfTab("inbox").first + 1 && midway.last < columnsOfTab("sent").last - 1,
            "midway the mark is at $midway"
        )
        advanceTimeBy(SLIDE_MILLIS * 2)
        assertSpansTab("sent", underline(colors))
    }

    @Test
    fun a_selection_changed_on_the_way_slides_on_from_where_the_mark_has_got_to() = runComposeUiTest {
        mainClock.autoAdvance = false
        lateinit var colors: PantrixColors
        setContent {
            TestTheme(motion = PantrixMotion()) {
                colors = PantrixTheme.colors
                Strip { MailTabs() }
            }
        }
        settle()
        // A slide starts from where the mark was drawn last, and Robolectric draws a window only when it is captured.
        underline(colors)
        onNodeWithTag("Tabs_$ROW.Tab_drafts").performClick()
        advanceTimeBy(SLIDE_MILLIS / 2)
        // Back to the first tab, while the mark is on its way to the last. A press takes a few frames of its own, and
        // the mark is read once it has been made.
        onNodeWithTag("Tabs_$ROW.Tab_inbox").performClick()
        val turned = assertNotNull(underline(colors), "the mark vanished on its way")
        assertTrue(
            turned.first > columnsOfTab("inbox").first + 1 && turned.last < columnsOfTab("drafts").last - 1,
            "the mark was not on its way when the selection changed: $turned"
        )
        // It turns round where it is: it neither jumps on to the tab it was heading for, nor starts again from the
        // one it left.
        settle()
        val after = assertNotNull(underline(colors), "the mark vanished as it turned")
        assertTrue(
            abs(after.first - turned.first) <= TURN_REACH,
            "the mark was at $turned when the selection changed, and is at $after a few frames later"
        )
        advanceTimeBy(SLIDE_MILLIS / 2)
        val back = assertNotNull(underline(colors), "the mark vanished on its way back")
        assertTrue(back.first < turned.first, "the mark was at $turned, and is at $back on its way back")
        advanceTimeBy(SLIDE_MILLIS * 2)
        assertSpansTab("inbox", underline(colors))
    }

    /**
     * The mark belongs to its tab. When the row changes width, as a window does while it is dragged wider, the mark is
     * where the tab is in the frames that follow: it slides only when the selection changes. A mark that slid to
     * every new place would trail its tab for as long as the window was being resized.
     */
    @Test
    fun the_mark_stays_on_its_tab_when_the_row_changes_width() = runComposeUiTest {
        mainClock.autoAdvance = false
        var width by mutableStateOf(NARROW_ROW)
        lateinit var colors: PantrixColors
        setContent {
            TestTheme(motion = PantrixMotion()) {
                colors = PantrixTheme.colors
                Box(Modifier.width(width).background(colors.surface)) { MailTabs(initial = 2) }
            }
        }
        settle()
        assertSpansTab("sent", underline(colors))
        width = ROW_WIDTH
        settle()
        assertSpansTab("sent", underline(colors))
    }

    @Test
    fun the_mark_is_drawn_with_the_tabs_from_the_first_frame() = runComposeUiTest {
        mainClock.autoAdvance = false
        lateinit var colors: PantrixColors
        setContent {
            TestTheme(motion = PantrixMotion()) {
                colors = PantrixTheme.colors
                Strip { MailTabs(initial = 1) }
            }
        }
        advanceTimeByFrame()
        assertSpansTab("starred", underline(colors))
    }

    @Test
    fun a_top_line_runs_along_the_tab_s_top_edge_and_the_hairline_stays_under_the_row() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                Strip { MailTabs(initial = 2, style = TabsStyle(indicator = TabIndicator.Top)) }
            }
        }
        val pixels = rowPixels()
        assertSpansTab("sent", pixels.columnsOf(colors.primary.color, y = 0))
        assertEquals(0 until pixels.width, pixels.columnsOf(colors.divider, y = pixels.height - 1))
    }

    @Test
    fun a_pill_sits_behind_the_selected_tab_and_its_row_draws_no_hairline() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                Strip { MailTabs(initial = 1, style = TabsStyle(indicator = TabIndicator.Pill)) }
            }
        }
        val starred = columnsOfTab("starred")
        val pixels = rowPixels()
        val middle = (starred.first + starred.last) / 2
        // Inset by the style's padding, 4dp on Android: the pill starts below the row's top edge and ends above its
        // bottom one, and stops short of the tab's sides.
        assertClose(colors.primary.container, pixels[middle, ANDROID_PILL_INSET + 1], "inside the pill")
        assertClose(colors.surface, pixels[middle, ANDROID_PILL_INSET - 1], "above the pill")
        assertClose(colors.surface, pixels[starred.first + 1, pixels.height / 2], "beside the pill")
        assertNull(pixels.columnsOf(colors.divider, y = pixels.height - 1), "a hairline under a row of pills")
        val width = onNodeWithTag("Tabs_$ROW.Tab_starred").getBoundsInRoot().width
        assertEquals(TAB_WIDTH, width, "the tabs still share the row")
    }

    @Test
    fun without_an_indicator_only_its_colour_marks_the_tab() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                Strip { MailTabs(style = TabsStyle(indicator = TabIndicator.None)) }
            }
        }
        val pixels = rowPixels()
        assertEquals(0 until pixels.width, pixels.columnsOf(colors.divider, y = pixels.height - 1))
        assertNull(pixels.columnsOf(colors.primary.color, y = 0))
        assertEquals(colors.primary.color, labelColors("Inbox").single())
    }

    @Test
    fun right_to_left_the_first_tab_and_its_mark_are_at_the_right() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                Strip(direction = LayoutDirection.Rtl) { MailTabs() }
            }
        }
        val inbox = columnsOfTab("inbox")
        assertEquals(rowPixels().width - 1, inbox.last, "the first tab ends at the row's right edge")
        assertSpansTab("inbox", underline(colors))
    }

    /**
     * In a row that scrolls, the selected tab is brought to the middle, so the tabs on both sides of it can be seen
     * and pressed. Brought only just into view, it would sit at the row's edge with the next one still hidden, and
     * nothing would say there was a next one.
     */
    @Test
    fun a_row_that_scrolls_brings_the_selected_tab_to_its_middle() = runComposeUiTest {
        var selected by mutableIntStateOf(0)
        setContent { TestTheme { Strip { ManyTabs(selected) } } }
        selected = MIDDLE_TAB
        waitForIdle()
        assertEquals(0f, fromTheMiddle(MIDDLE_TAB), ONE_PIXEL)
        // The arrow keys bring the next one there in turn.
        selected = MIDDLE_TAB + 1
        waitForIdle()
        assertEquals(0f, fromTheMiddle(MIDDLE_TAB + 1), ONE_PIXEL)
    }

    /**
     * A tab that takes the focus is brought into view by the focus itself, and only just: to the row's edge. The row
     * still puts it in the middle, with motion and without.
     */
    @Test
    fun the_arrow_keys_bring_each_tab_to_the_middle_of_a_row_that_scrolls() = runComposeUiTest {
        var selected by mutableIntStateOf(MIDDLE_TAB - 2)
        var moving by mutableStateOf(false)
        setContent {
            TestTheme(motion = PantrixMotion(reduceMotion = !moving)) {
                Strip { ManyTabs(selected, onSelect = { selected = it }) }
            }
        }
        onNodeWithTag("Tabs_many.Tab_t${MIDDLE_TAB - 2}")
            .requestFocus()
            .performKeyInput { pressKey(Key.DirectionRight) }
        waitForIdle()
        onNodeWithTag("Tabs_many.Tab_t${MIDDLE_TAB - 1}").assertIsSelected().assertIsFocused()
        assertEquals(0f, fromTheMiddle(MIDDLE_TAB - 1), ONE_PIXEL)
        moving = true
        waitForIdle()
        onNodeWithTag("Tabs_many.Tab_t${MIDDLE_TAB - 1}").performKeyInput { pressKey(Key.DirectionRight) }
        waitForIdle()
        onNodeWithTag("Tabs_many.Tab_t$MIDDLE_TAB").assertIsSelected().assertIsFocused()
        assertEquals(0f, fromTheMiddle(MIDDLE_TAB), ONE_PIXEL)
        // End is far out of view: the focus alone would stop with the last tab against the row's edge.
        onNodeWithTag("Tabs_many.Tab_t$MIDDLE_TAB").performKeyInput { pressKey(Key.MoveEnd) }
        waitForIdle()
        onNodeWithTag("Tabs_many.Tab_t${MANY.lastIndex}").assertIsSelected().assertIsFocused()
        assertEquals(ROW_WIDTH - ANDROID_EDGE_PADDING, placeOf(MANY.lastIndex).second)
        onNodeWithTag("Tabs_many.Tab_t${MANY.lastIndex}").performKeyInput { pressKey(Key.MoveHome) }
        waitForIdle()
        onNodeWithTag("Tabs_many.Tab_t0").assertIsSelected().assertIsFocused()
        assertEquals(ANDROID_EDGE_PADDING, placeOf(0).first)
    }

    @Test
    fun the_first_and_the_last_tab_stay_the_edge_padding_from_the_row_s_ends() = runComposeUiTest {
        var selected by mutableIntStateOf(MIDDLE_TAB)
        setContent { TestTheme { Strip { ManyTabs(selected) } } }
        selected = MANY.lastIndex
        waitForIdle()
        assertEquals(ROW_WIDTH - ANDROID_EDGE_PADDING, placeOf(MANY.lastIndex).second)
        selected = 0
        waitForIdle()
        assertEquals(ANDROID_EDGE_PADDING, placeOf(0).first)
    }

    @Test
    fun right_to_left_the_selected_tab_is_brought_to_the_middle_too() = runComposeUiTest {
        var selected by mutableIntStateOf(0)
        setContent { TestTheme { Strip(direction = LayoutDirection.Rtl) { ManyTabs(selected) } } }
        // The first tab starts at the right, the edge padding from the row's end.
        assertEquals(ROW_WIDTH - ANDROID_EDGE_PADDING, placeOf(0).second)
        selected = MIDDLE_TAB
        waitForIdle()
        assertEquals(0f, fromTheMiddle(MIDDLE_TAB), ONE_PIXEL)
        selected = MANY.lastIndex
        waitForIdle()
        assertEquals(ANDROID_EDGE_PADDING, placeOf(MANY.lastIndex).first)
    }

    /** A row whose selected tab is far along it opens on that tab, with nothing gliding into place, motion or no. */
    @Test
    fun a_row_that_scrolls_opens_on_its_selected_tab() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent { TestTheme(motion = PantrixMotion()) { Strip { ManyTabs(selected = MIDDLE_TAB) } } }
        settle()
        assertEquals(0f, fromTheMiddle(MIDDLE_TAB), ONE_PIXEL)
    }

    @Test
    fun under_reduced_motion_the_row_is_at_the_selected_tab_at_once() = runComposeUiTest {
        mainClock.autoAdvance = false
        var selected by mutableIntStateOf(0)
        setContent { TestTheme { Strip { ManyTabs(selected) } } }
        settle()
        selected = MIDDLE_TAB
        settle()
        assertEquals(0f, fromTheMiddle(MIDDLE_TAB), ONE_PIXEL)
    }

    @Test
    fun with_motion_the_row_glides_to_the_selected_tab() = runComposeUiTest {
        mainClock.autoAdvance = false
        var selected by mutableIntStateOf(0)
        setContent { TestTheme(motion = PantrixMotion()) { Strip { ManyTabs(selected) } } }
        settle()
        val before = fromTheMiddle(MIDDLE_TAB)
        selected = MIDDLE_TAB
        advanceTimeBy(SLIDE_MILLIS / 2)
        val midway = fromTheMiddle(MIDDLE_TAB)
        assertTrue(midway > ONE_PIXEL && midway < before, "midway the tab is $midway from the middle, of $before")
        advanceTimeBy(SLIDE_MILLIS * 2)
        assertEquals(0f, fromTheMiddle(MIDDLE_TAB), ONE_PIXEL)
    }

    @Test
    fun tab_items_with_the_same_values_are_equal_and_name_their_fields() {
        val item = TabItem(label = "Inbox", icon = PantrixIcons.Inbox, enabled = false, tagKey = "inbox")
        val same = TabItem(label = "Inbox", icon = PantrixIcons.Inbox, enabled = false, tagKey = "inbox")
        assertEquals(item, same)
        assertEquals(item.hashCode(), same.hashCode())
        assertNotEquals(item, TabItem(label = "Sent", icon = PantrixIcons.Inbox, enabled = false, tagKey = "inbox"))
        assertNotEquals(item, TabItem(label = "Inbox", icon = PantrixIcons.Star, enabled = false, tagKey = "inbox"))
        assertNotEquals(item, TabItem(label = "Inbox", icon = PantrixIcons.Inbox, tagKey = "inbox"))
        assertNotEquals(item, TabItem(label = "Inbox", icon = PantrixIcons.Inbox, enabled = false))
        assertNotEquals<Any>(item, "Inbox")
        val named = "TabItem(label=Sent, icon=null, enabled=true, badge=null, closes=false, unsaved=false, " +
            "leading=null, trailing=null, tagKey=null)"
        assertEquals(named, TabItem("Sent").toString())
    }

    /**
     * A tab that can be closed is closed by its cross, which leaves the selection where it is, by Delete while it
     * has the focus, and by a screen reader's action; what trails the row stands right after its last tab.
     */
    @Test
    fun a_tab_is_closed_by_its_cross_by_delete_and_by_a_screen_reader() = runComposeUiTest {
        val closed = mutableListOf<String>()
        var selected by mutableStateOf(0)
        val tabs = listOf("a", "b").map { key -> TabItem("$key.json", onClose = { closed += key }, tagKey = key) }
        setContent {
            TestTheme {
                Box(Modifier.width(ROW_WIDTH)) {
                    PantrixTabs(
                        tabs,
                        selectedIndex = selected,
                        onSelect = { selected = it },
                        scrollable = true,
                        trailing = { Box(Modifier.size(24.dp).testTag("new")) },
                        tagKey = ROW
                    )
                }
            }
        }
        // The cross stands inside the tab's end, past its 12dp of room, and is 20dp wide.
        onNodeWithTag("Tabs_$ROW.Tab_b").performTouchInput { click(Offset(width - 22.dp.toPx(), height / 2f)) }
        waitForIdle()
        assertEquals(listOf("b"), closed)
        assertEquals(0, selected, "a press on the cross selects nothing")
        onNodeWithTag("Tabs_$ROW.Tab_a").requestFocus()
        onNodeWithTag("Tabs_$ROW.Tab_a").performKeyInput { pressKey(Key.Delete) }
        waitForIdle()
        assertEquals(listOf("b", "a"), closed)
        val actions = onNodeWithTag("Tabs_$ROW.Tab_b").fetchSemanticsNode().config[SemanticsActions.CustomActions]
        assertEquals(listOf("Close"), actions.map { it.label })
        assertTrue(actions.single().action())
        assertEquals(listOf("b", "a", "b"), closed)
        val last = onNodeWithTag("Tabs_$ROW.Tab_b").getUnclippedBoundsInRoot()
        val trailing = onNodeWithTag("new").getUnclippedBoundsInRoot()
        assertEquals(last.right.value, trailing.left.value, 0.5f, "right after the last tab")
    }

    /**
     * An unsaved tab says so to a screen reader after its label, one that can be closed or not, and its dot stands
     * where its cross is: a press on it closes the tab.
     */
    @Test
    fun an_unsaved_tab_says_so_and_a_press_on_its_dot_closes_it() = runComposeUiTest {
        val closed = mutableListOf<String>()
        setContent {
            TestTheme {
                Box(Modifier.width(ROW_WIDTH)) {
                    PantrixTabs(
                        listOf(
                            TabItem("a.json", onClose = { closed += "a" }, unsaved = true, tagKey = "a"),
                            TabItem("b.json", unsaved = true, tagKey = "b"),
                            TabItem("c.json", tagKey = "c")
                        ),
                        selectedIndex = 2,
                        onSelect = {},
                        scrollable = true,
                        tagKey = ROW
                    )
                }
            }
        }
        val said = { key: String ->
            val tab = onNodeWithTag("Tabs_$ROW.Tab_$key").fetchSemanticsNode()
            tab.config.getOrNull(SemanticsProperties.StateDescription)
        }
        assertEquals(listOf("Unsaved", "Unsaved", null), listOf("a", "b", "c").map(said))
        // The dot stands in the cross's room, past the tab's 12dp of room and 20dp wide.
        onNodeWithTag("Tabs_$ROW.Tab_a").performTouchInput { click(Offset(width - 22.dp.toPx(), height / 2f)) }
        waitForIdle()
        assertEquals(listOf("a"), closed)
    }

    /**
     * A row that gets narrower, or wider again, has its selected tab back in its middle at once, with nothing gliding,
     * and the last tab at its end: from whichever side the row is read.
     */
    @Test
    fun a_row_that_changes_its_width_keeps_the_selected_tab_in_sight() = runComposeUiTest {
        mainClock.autoAdvance = false
        var room by mutableStateOf(WIDE_ROOM)
        var selected by mutableIntStateOf(MIDDLE_TAB)
        var direction by mutableStateOf(LayoutDirection.Ltr)
        setContent {
            TestTheme(motion = PantrixMotion()) {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Box(Modifier.width(room)) { ManyTabs(selected) }
                }
            }
        }
        for (way in LayoutDirection.entries) {
            direction = way
            selected = MIDDLE_TAB
            room = WIDE_ROOM
            advanceTimeBy(SLIDE_MILLIS * 2)
            for (width in listOf(NARROW_ROOM, WIDE_ROOM, NARROW_ROOM)) {
                room = width
                settle()
                assertEquals(0f, fromTheMiddle(MIDDLE_TAB, width), ONE_PIXEL, "$way, $width wide")
            }
            selected = MANY.lastIndex
            advanceTimeBy(SLIDE_MILLIS * 2)
            room = NARROW_ROOM - 40.dp
            settle()
            val (left, right) = placeOf(MANY.lastIndex)
            val past = if (way == LayoutDirection.Ltr) room - right else left
            assertEquals(ANDROID_EDGE_PADDING.value, past.value, ONE_PIXEL, "$way, the last tab at the row's end")
        }
    }

    /** Where the width changes while the row glides to another tab, the glide ends at that tab, in the row as it is. */
    @Test
    fun a_width_that_changes_on_the_way_ends_the_glide_at_the_tab() = runComposeUiTest {
        mainClock.autoAdvance = false
        var room by mutableStateOf(WIDE_ROOM)
        var selected by mutableIntStateOf(0)
        setContent { TestTheme(motion = PantrixMotion()) { Box(Modifier.width(room)) { ManyTabs(selected) } } }
        settle()
        selected = MIDDLE_TAB
        advanceTimeBy(SLIDE_MILLIS / 2)
        room = NARROW_ROOM
        settle()
        assertEquals(0f, fromTheMiddle(MIDDLE_TAB, NARROW_ROOM), ONE_PIXEL)
        advanceTimeBy(SLIDE_MILLIS * 2)
        assertEquals(0f, fromTheMiddle(MIDDLE_TAB, NARROW_ROOM), ONE_PIXEL, "and it stays there")
    }

    /** Lets what was just set take place: a few frames, which is far less than any slide lasts. */
    private fun ComposeUiTest.settle() = repeat(SETTLE_FRAMES) { advanceTimeByFrame() }

    /** The mail tabs' row as it is drawn. */
    private fun ComposeUiTest.rowPixels(): PixelMap = onNodeWithTag("Tabs_$ROW").captureToImage().toPixelMap()

    /** The columns the underline covers along the row's bottom edge, or null when there is none. */
    private fun ComposeUiTest.underline(colors: PantrixColors): IntRange? {
        val pixels = rowPixels()
        return pixels.columnsOf(colors.primary.color, y = pixels.height - 1)
    }

    /**
     * [line] runs from one side of the tab [key] to the other. A pixel at either end may be missing: the line's
     * corners are round, and what they leave of that pixel is no longer the line's colour.
     */
    private fun ComposeUiTest.assertSpansTab(
        key: String,
        line: IntRange?
    ) {
        val tab = columnsOfTab(key)
        val found = assertNotNull(line, "there is no line at the tab $key")
        val spans = abs(found.first - tab.first) <= 1 && abs(found.last - tab.last) <= 1
        assertTrue(spans, "the line runs over $found, and the tab $key over $tab")
    }

    /** The columns of the row's image that the tab [key] covers. */
    private fun ComposeUiTest.columnsOfTab(key: String): IntRange {
        val row = onNodeWithTag("Tabs_$ROW").fetchSemanticsNode().boundsInRoot
        val tab = onNodeWithTag("Tabs_$ROW.Tab_$key").fetchSemanticsNode().boundsInRoot
        return (tab.left - row.left).roundToInt() until (tab.right - row.left).roundToInt()
    }

    /** The colour [label] is drawn in, in each row that has a tab of that name, top to bottom. */
    private fun ComposeUiTest.labelColors(label: String): List<Color> {
        val labels = onAllNodesWithText(label, useUnmergedTree = true)
        return List(labels.fetchSemanticsNodes().size) { index -> labels[index].textLayout().layoutInput.style.color }
    }

    /** Where the tab at [index] of the many starts and ends, measured from the row's left edge, hidden parts too. */
    private fun ComposeUiTest.placeOf(index: Int): Pair<Dp, Dp> {
        val row = onNodeWithTag("Tabs_many").getUnclippedBoundsInRoot()
        val tab = onNodeWithTag("Tabs_many.Tab_t$index").getUnclippedBoundsInRoot()
        return tab.left - row.left to tab.right - row.left
    }

    /** How far the middle of the tab at [index] of the many is from the middle of its row, [row] wide, in dp. */
    private fun ComposeUiTest.fromTheMiddle(
        index: Int,
        row: Dp = ROW_WIDTH
    ): Float {
        val (left, right) = placeOf(index)
        return abs(((left + right) / 2 - row / 2).value)
    }

    /** Text needs 4.5 to 1 against what it is on (WCAG 1.4.3). */
    private fun assertReads(
        text: Color,
        fill: Color,
        what: String
    ) {
        val contrast = contrastRatio(text, fill)
        assertTrue(contrast >= TEXT_CONTRAST, "$what is $contrast to 1")
    }
}

/** Four tabs of a mail app in the row `Tabs_mail`, which keeps its own selection, starting at [initial]. */
@Composable
private fun MailTabs(
    initial: Int = 0,
    disabled: String? = null,
    scrollable: Boolean = false,
    style: TabsStyle? = null
) {
    var selected by remember { mutableIntStateOf(initial) }
    PantrixTabs(
        tabs = MAIL.map { tab -> TabItem(label = tab.label, enabled = tab.tagKey != disabled, tagKey = tab.tagKey) },
        selectedIndex = selected,
        onSelect = { selected = it },
        scrollable = scrollable,
        style = style,
        tagKey = ROW
    )
}

/** Twelve tabs in the row `Tabs_many`, which scrolls, with [selected] chosen by the test. */
@Composable
private fun ManyTabs(
    selected: Int,
    onSelect: (Int) -> Unit = {}
) {
    PantrixTabs(tabs = MANY, selectedIndex = selected, onSelect = onSelect, scrollable = true, tagKey = "many")
}

/** A strip of the surface colour, [ROW_WIDTH] wide, laid out in [direction], with [content] on it. */
@Composable
private fun Strip(
    direction: LayoutDirection = LayoutDirection.Ltr,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        Box(Modifier.width(ROW_WIDTH).background(PantrixTheme.colors.surface)) { content() }
    }
}

private const val ROW = "mail"

private val MAIL = listOf(
    TabItem(label = "Inbox", tagKey = "inbox"),
    TabItem(label = "Starred", tagKey = "starred"),
    TabItem(label = "Sent", tagKey = "sent"),
    TabItem(label = "Drafts", tagKey = "drafts")
)

/** Labels short enough for every tab to be the least a scrollable tab is wide on Android, 90dp. */
private val MANY = List(12) { index -> TabItem(label = "T$index", tagKey = "t$index") }
private const val MIDDLE_TAB = 6

/** Four tabs share it evenly: 90 pixels each, where a dp is a pixel. */
private val ROW_WIDTH = 360.dp
private val TAB_WIDTH = 90.dp
private val NARROW_ROW = 320.dp
private val SHORT_TAB = 32.dp

/** The rooms the row of the many tabs goes between: an opened foldable's and a phone's. */
private val WIDE_ROOM = 700.dp
private val NARROW_ROOM = 300.dp
private val EMPTY_MARGIN = 8.dp

/** The Android preset: Material 3's primary tabs. */
private val ANDROID_MIN_TAB_WIDTH = 90.dp
private val ANDROID_EDGE_PADDING = 52.dp
private val ANDROID_TOUCH_TARGET = 48.dp
private const val ANDROID_LINE = 3
private const val ANDROID_PILL_INSET = 4

/** How far above and below the row's middle an icon reaches, in pixels: it is 24 tall on Android. */
private const val ICON_REACH = 10

/** The theme's normal duration, which the mark slides and the row glides for. */
private const val SLIDE_MILLIS = 200L
private const val SETTLE_FRAMES = 3

/** How far the mark gets in the few frames after it turns, in pixels, at the most. */
private const val TURN_REACH = 24
private const val ONE_PIXEL = 1f

private const val TEXT_CONTRAST = 4.5f
