package com.pantrixui.android.components

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.overlay.commandpalette.PantrixCommand
import com.pantrixui.android.components.overlay.commandpalette.PantrixCommandPalette
import com.pantrixui.android.foundation.analytics.PantrixAnalytics
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.keyboard.PantrixShortcut
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A command palette: it opens with its field focused and its first command highlighted, narrows the list as what is
 * typed changes, walks it by the keys and the mouse, runs a command by Enter, the keyboard's action or a press, asks to
 * close by Escape and the scrim, starts empty each time, reports what it does and nothing typed, and tells a screen
 * reader what it shows.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CommandPaletteTest {
    @Test
    fun it_opens_with_the_field_focused_and_the_first_command_that_can_be_run_highlighted() = runComposeUiTest {
        setContent { Palette() }
        untilShown()
        onNodeWithTag(FIELD).assertIsFocused()
        assertEquals("new", highlighted())
        onNode(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "Commands")).assertExists()
    }

    /** What is typed narrows the list, and the highlight starts again at its first command. */
    @Test
    fun typing_narrows_the_list_and_starts_the_highlight_again() = runComposeUiTest {
        setContent { Palette() }
        untilShown()
        press(Key.DirectionDown)
        assertEquals("open", highlighted())
        onNodeWithTag(FIELD).performTextInput("zoom")
        waitForIdle()
        assertEquals(listOf("zoom_in", "zoom_out"), listed())
        assertEquals("zoom_in", highlighted())
    }

    /** The arrows move the highlight over the commands that can be run, and stop at the ends. */
    @Test
    fun the_arrows_pass_by_what_cannot_be_run_and_stop_at_the_ends() = runComposeUiTest {
        setContent { Palette() }
        untilShown()
        press(Key.DirectionUp)
        assertEquals("new", highlighted(), "at the first, up stays")
        listOf("open", "rename", "zoom_in", "zoom_out", "appearance", "search", "search").forEach { next ->
            press(Key.DirectionDown)
            assertEquals(next, highlighted(), "delete cannot be run, and the last stays")
        }
        press(Key.DirectionUp)
        assertEquals("appearance", highlighted())
    }

    /** Page Down and Page Up move the highlight by what the list shows less one, and stop at the ends. */
    @Test
    fun the_page_keys_move_a_page_at_a_time() = runComposeUiTest {
        setContent { Palette(commands = MANY) }
        untilShown()
        val lastShown = MANY.indexOfLast { shown(rowOf(it.key)) }
        assertTrue(lastShown > 1, "the list shows more than two rows: $lastShown")
        press(Key.PageDown)
        assertEquals(MANY[lastShown].key, highlighted(), "a page on: the last row the list showed")
        repeat(PAGES) { press(Key.PageDown) }
        assertEquals(MANY.last().key, highlighted(), "and no farther than the last")
        onNodeWithTag(rowOf(MANY.last().key)).assertIsDisplayed()
        repeat(PAGES) { press(Key.PageUp) }
        assertEquals(MANY.first().key, highlighted())
        onNodeWithTag(rowOf(MANY.first().key)).assertIsDisplayed()
    }

    /** The highlight a key moves is brought into view, row by row. */
    @Test
    fun the_highlight_is_brought_into_view() = runComposeUiTest {
        setContent { Palette(commands = MANY) }
        untilShown()
        repeat(MANY.size - 1) { press(Key.DirectionDown) }
        assertEquals(MANY.last().key, highlighted())
        onNodeWithTag(rowOf(MANY.last().key)).assertIsDisplayed()
    }

    /** Enter and the keyboard's action run the highlighted command; the palette reports it, by the key. */
    @Test
    fun enter_and_the_keyboard_s_action_run_the_highlighted_command() = runComposeUiTest {
        val ran = mutableListOf<String>()
        val analytics = RecordingAnalytics()
        setContent { Palette(onRun = { ran += it.key }, analytics = analytics) }
        untilShown()
        press(Key.DirectionDown)
        press(Key.Enter)
        onNodeWithTag(FIELD).performImeAction()
        assertEquals(listOf("open", "open"), ran)
        val runs = analytics.events.filter { it.action == "run" }
        assertEquals(listOf(mapOf("command" to "open", "via" to "key")), runs.map { it.props }.distinct())
        assertEquals(PALETTE, runs.first().testTag)
    }

    /** A press runs a row; a row that cannot be run is not run. */
    @Test
    fun a_press_runs_a_row_and_not_one_that_cannot_be_run() = runComposeUiTest {
        val ran = mutableListOf<String>()
        val analytics = RecordingAnalytics()
        setContent { Palette(onRun = { ran += it.key }, analytics = analytics) }
        untilShown()
        onNodeWithTag(rowOf("zoom_out")).performClick()
        onNodeWithTag(rowOf("delete")).performClick()
        assertEquals(listOf("zoom_out"), ran)
        val runs = analytics.events.filter { it.action == "run" }.map { it.props }
        assertEquals(listOf(mapOf("command" to "zoom_out", "via" to "click")), runs)
    }

    /** Escape and a click on the scrim ask to close, each reported by its way; the palette stays until it is closed. */
    @Test
    fun escape_and_the_scrim_ask_to_close() = runComposeUiTest {
        var dismissed = 0
        val analytics = RecordingAnalytics()
        setContent { Palette(onDismiss = { dismissed++ }, analytics = analytics) }
        untilShown()
        press(Key.Escape)
        onNode(isDialog()).performTouchInput { click(Offset(1f, bottom - 1f)) }
        assertEquals(2, dismissed)
        assertEquals(
            listOf("back", "scrim"),
            analytics.events.filter { it.action == "dismiss" }.map { it.props["via"] }
        )
        onNodeWithTag(FIELD).assertExists()
    }

    /** Each time it opens the field is empty and the highlight is on the first; each opening is reported once. */
    @Test
    fun each_opening_starts_empty() = runComposeUiTest {
        var visible by mutableStateOf(true)
        val analytics = RecordingAnalytics()
        setContent { Palette(visible = visible, analytics = analytics) }
        untilShown()
        onNodeWithTag(FIELD).performTextInput("zoom")
        press(Key.DirectionDown)
        visible = false
        waitForIdle()
        onNodeWithTag(FIELD).assertDoesNotExist()
        visible = true
        untilShown()
        waitForIdle()
        assertEquals("", onNodeWithTag(FIELD).fetchSemanticsNode().config[SemanticsProperties.EditableText].text)
        assertEquals("new", highlighted())
        assertEquals(2, analytics.events.count { it.action == "open" })
    }

    /**
     * A query the app gives holds what is typed, and is emptied as the palette closes; what the app puts in it before
     * the palette opens is what the field opens with.
     */
    @Test
    fun a_query_given_holds_what_is_typed_and_is_emptied_as_the_palette_closes() = runComposeUiTest {
        var visible by mutableStateOf(true)
        val query = TextFieldState()
        setContent { Palette(visible = visible, query = query) }
        untilShown()
        onNodeWithTag(FIELD).performTextInput("zoom")
        waitForIdle()
        assertEquals("zoom", query.text.toString())
        visible = false
        waitForIdle()
        assertEquals("", query.text.toString())
        query.setTextAndPlaceCursorAtEnd("ren")
        visible = true
        untilShown()
        assertEquals("ren", onNodeWithTag(FIELD).fetchSemanticsNode().config[SemanticsProperties.EditableText].text)
        assertEquals(listOf("rename"), listed())
    }

    /**
     * A command the app found itself is listed whatever is typed, first in its group and in the order it was given,
     * and the commands that change under the same text leave the highlight where it was moved to.
     */
    @Test
    fun what_the_app_found_is_listed_whatever_is_typed_and_leaves_the_highlight_where_it_was() = runComposeUiTest {
        var found by mutableStateOf(emptyList<PantrixCommand>())
        setContent { Palette(commands = COMMANDS + found) }
        untilShown()
        onNodeWithTag(FIELD).performTextInput("zoom")
        waitForIdle()
        press(Key.DirectionDown)
        assertEquals("zoom_out", highlighted())
        found = listOf(
            PantrixCommand(key = "issue_1", label = "Token in a log line", group = "Issues", alwaysListed = true),
            PantrixCommand(key = "issue_2", label = "A zoom that leaks", group = "Issues", alwaysListed = true)
        )
        waitForIdle()
        assertEquals(listOf("zoom_in", "zoom_out", "issue_1", "issue_2"), listed())
        assertEquals("zoom_out", highlighted(), "the answer of a search moves no highlight")
        onNodeWithTag(FIELD).performTextReplacement("zzz")
        waitForIdle()
        assertEquals(listOf("issue_1", "issue_2"), listed())
        assertEquals("issue_1", highlighted(), "typing starts it again")
        press(Key.DirectionDown)
        found = found.take(1)
        waitForIdle()
        assertEquals("issue_1", highlighted(), "a command that goes takes the highlight back to the first")
    }

    /**
     * While the app searches a spinner stands at the field's end, and a list with nothing in it says that it is being
     * searched, to the eye and to a screen reader, where it would say that nothing matches.
     */
    @Test
    fun while_the_app_searches_an_empty_list_says_so_and_a_spinner_stands_in_the_field() = runComposeUiTest {
        var searching by mutableStateOf(true)
        setContent { Palette(searching = searching, emptyText = "Nothing here") }
        untilShown()
        onNodeWithTag(FIELD).performTextInput("zzz")
        waitForIdle()
        onNodeWithText("Searching").assertIsDisplayed()
        assertEquals("Searching", liveWords(), "the list says it, and the spinner is for the eye")
        onNodeWithTag(SPINNER, useUnmergedTree = true).assertIsDisplayed()
        searching = false
        waitForIdle()
        onNodeWithText("Nothing here").assertIsDisplayed()
        assertEquals("Nothing here", liveWords())
        onNodeWithTag(SPINNER, useUnmergedTree = true).assertDoesNotExist()
    }

    /** What is typed is in no event: a run carries the command's key and the way it was run, and nothing else. */
    @Test
    fun what_is_typed_is_never_reported() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setContent { Palette(analytics = analytics) }
        untilShown()
        onNodeWithTag(FIELD).performTextInput("secret zoom")
        onNodeWithTag(FIELD).performTextReplacement("zoom")
        press(Key.Enter)
        assertTrue(analytics.events.isNotEmpty())
        assertTrue(
            analytics.events.none { event -> event.props.values.any { "secret" in it || "zoom" == it } },
            "${analytics.events}"
        )
    }

    /**
     * A screen reader hears a row as its label, with its shortcut as its state, written out, the highlighted row as
     * selected, the groups as headings, and, once something is typed, how many commands are left.
     */
    @Test
    fun a_screen_reader_hears_the_rows_the_headings_and_what_is_left() = runComposeUiTest {
        setContent { Palette() }
        untilShown()
        val row = onNodeWithTag(rowOf("new")).fetchSemanticsNode().config
        assertEquals(listOf("New file"), row[SemanticsProperties.Text].map { it.text })
        assertEquals("Ctrl+N", row[SemanticsProperties.StateDescription])
        assertEquals(true, row[SemanticsProperties.Selected])
        assertEquals(false, onNodeWithTag(rowOf("open")).fetchSemanticsNode().config[SemanticsProperties.Selected])
        val plain = onNodeWithTag(rowOf("rename")).fetchSemanticsNode().config
        assertNull(plain.getOrNull(SemanticsProperties.StateDescription), "a row with no shortcut has no state")
        val heading = onNodeWithText("File", useUnmergedTree = true).fetchSemanticsNode().config
        assertTrue(SemanticsProperties.Heading in heading, "a group is a heading")
        assertTrue(liveWords() == null, "nothing is said before anything is typed")
        onNodeWithTag(FIELD).performTextInput("zoom")
        waitForIdle()
        assertEquals("Items: 2", liveWords())
        onNodeWithTag(FIELD).performTextReplacement("zzz")
        waitForIdle()
        assertEquals("No matches", liveWords())
    }

    /**
     * A command's supporting text stands under its label, and a screen reader hears it after the label as the row's
     * text.
     */
    @Test
    fun a_command_s_supporting_text_stands_under_its_label_and_is_heard_after_it() = runComposeUiTest {
        val commands =
            listOf(PantrixCommand(key = "install", label = "Installation", supportingText = "Getting started"))
        setContent { Palette(commands = commands) }
        untilShown()
        val row = onNodeWithTag(rowOf("install")).fetchSemanticsNode().config
        assertEquals(listOf("Installation", "Getting started"), row[SemanticsProperties.Text].map { it.text })
        val label = onNodeWithText("Installation", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val second = onNodeWithText("Getting started", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertTrue(label.bottom <= second.top, "the second line is under the label")
        assertEquals(label.left, second.left, "the two start together")
    }

    /** While nothing matches, the theme's words, or the caller's, stand in the list's place. */
    @Test
    fun the_words_for_nothing_found_stand_in_the_list_s_place() = runComposeUiTest {
        var empty by mutableStateOf<String?>(null)
        setContent { Palette(emptyText = empty) }
        untilShown()
        onNodeWithTag(FIELD).performTextInput("zzz")
        waitForIdle()
        onAllNodesWithText("No matches", useUnmergedTree = true)[0].assertExists()
        empty = "Nothing here"
        waitForIdle()
        onAllNodesWithText("Nothing here", useUnmergedTree = true)[0].assertExists()
        press(Key.Enter)
    }

    /** A mouse that moves over a row that can be run highlights it; one that cannot be run it passes by. */
    @Test
    fun a_mouse_that_moves_over_a_row_highlights_it() = runComposeUiTest {
        setContent { Palette() }
        untilShown()
        onNodeWithTag(rowOf("zoom_out")).performMouseInput {
            moveTo(center)
            moveBy(Offset(2f, 0f))
        }
        waitForIdle()
        assertEquals("zoom_out", highlighted())
        onNodeWithTag(rowOf("delete")).performMouseInput {
            moveTo(center)
            moveBy(Offset(2f, 0f))
        }
        waitForIdle()
        assertEquals("zoom_out", highlighted(), "a row that cannot be run is not highlighted")
    }

    /** A list that scrolls under a mouse that stays where it is leaves the highlight to the keys. */
    @Test
    fun a_list_that_scrolls_under_a_still_mouse_keeps_the_keys_highlight() = runComposeUiTest {
        setContent { Palette(commands = MANY) }
        untilShown()
        onNodeWithTag(rowOf("c2")).performMouseInput {
            moveTo(center)
            moveBy(Offset(2f, 0f))
        }
        waitForIdle()
        assertEquals("c2", highlighted())
        repeat(STEPS) { press(Key.DirectionDown) }
        assertEquals("c${2 + STEPS}", highlighted())
        onNodeWithTag(rowOf("c${2 + STEPS}")).assertIsDisplayed()
    }

    /** A row is Android's list row, never lower than a finger's target. */
    @Test
    fun a_row_is_android_s_list_row() = runComposeUiTest {
        setContent { Palette() }
        untilShown()
        assertEquals(48.dp, onNodeWithTag(rowOf("rename")).getUnclippedBoundsInRoot().height)
    }

    /** Where one command has an icon, every label starts where its label does. */
    @Test
    fun the_labels_start_in_one_place_where_a_command_has_an_icon() = runComposeUiTest {
        setContent { Palette() }
        untilShown()
        val withIcon = onNodeWithText("New file", useUnmergedTree = true).getUnclippedBoundsInRoot().left
        val without = onNodeWithText("Rename", useUnmergedTree = true).getUnclippedBoundsInRoot().left
        assertEquals(withIcon, without)
    }

    /** From the right, the icon stands at a row's right, the shortcut at its left, and the field reads that way. */
    @Test
    fun from_the_right_a_row_is_mirrored() = runComposeUiTest {
        setContent { Palette(direction = LayoutDirection.Rtl) }
        untilShown()
        val row = onNodeWithTag(rowOf("new")).getUnclippedBoundsInRoot()
        val label = onNodeWithText("New file", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertNear(16.dp + 24.dp + 12.dp, row.right - label.right, "the label starts at the right, past the icon")
        val start = onNodeWithText("Rename", useUnmergedTree = true).getUnclippedBoundsInRoot().right
        assertEquals(label.right, start, "and the labels start in one place")
        val keycaps = onNodeWithText("New file", useUnmergedTree = true).getUnclippedBoundsInRoot().left - row.left
        assertTrue(keycaps > 16.dp + 24.dp, "the shortcut stands at the left, before the label: $keycaps")
    }

    @Test
    fun two_commands_with_one_key_are_refused_as_the_palette_is_composed() = runComposeUiTest {
        val twice = COMMANDS + PantrixCommand(key = "new", label = "New window")
        val refused = assertFailsWith<IllegalArgumentException> { setContent { Palette(commands = twice) } }
        assertEquals("No two commands of a palette have one key: [new]", refused.message)
    }

    /**
     * The field shows the theme's words for searching commands, or the caller's, and a screen reader hears it named by
     * them, once: a placeholder alone names nothing. Its clear button empties it.
     */
    @Test
    fun the_field_is_named_by_its_words_and_clears() = runComposeUiTest {
        var placeholder by mutableStateOf<String?>(null)
        setContent { Palette(placeholder = placeholder) }
        untilShown()
        onNodeWithTag(FIELD).assert(named("Search commands"))
        val all = listed()
        placeholder = "Find a command"
        waitForIdle()
        onNodeWithTag(FIELD).assert(named("Find a command"))
        assertTrue(onAllNodesWithText("Find a command", useUnmergedTree = true).fetchSemanticsNodes().isEmpty())
        onNodeWithTag(FIELD).performTextInput("zoom")
        waitForIdle()
        assertEquals(listOf("zoom_in", "zoom_out"), listed())
        onNodeWithTag("$PALETTE.TextFieldClear_query").performClick()
        waitForIdle()
        assertEquals(all, listed(), "the list is as it was before anything was typed")
    }

    /** The number pad's Enter runs the highlighted command; an arrow held with Control is the field's. */
    @Test
    fun the_number_pad_s_enter_runs_and_a_held_arrow_is_the_field_s() = runComposeUiTest {
        val ran = mutableListOf<String>()
        setContent { Palette(onRun = { ran += it.key }) }
        untilShown()
        onNodeWithTag(FIELD).performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.DirectionDown) } }
        waitForIdle()
        assertEquals("new", highlighted(), "Control and down does not move the highlight")
        press(Key.NumPadEnter)
        assertEquals(listOf("new"), ran)
    }

    /** The letters a search found are set in the heavier weight, where they are in the label. */
    @Test
    fun the_letters_found_are_set_heavier() = runComposeUiTest {
        setContent { Palette() }
        untilShown()
        onNodeWithTag(FIELD).performTextInput("ou")
        waitForIdle()
        val label = onNodeWithText("Zoom out", useUnmergedTree = true).fetchSemanticsNode()
            .config[SemanticsProperties.Text].single()
        assertEquals(listOf(5 until 7), label.spanStyles.map { it.start until it.end })
        assertEquals(FontWeight.SemiBold, label.spanStyles.single().item.fontWeight)
    }

    /**
     * A row is as wide as the list, its label starts past the room, the icon and the gap, and where no command has
     * an icon, past the room alone.
     */
    @Test
    fun a_row_s_label_starts_past_the_room_the_icon_and_the_gap() = runComposeUiTest {
        var commands by mutableStateOf(COMMANDS)
        setContent { Palette(commands = commands) }
        untilShown()
        val panel = onNodeWithTag(PALETTE).getUnclippedBoundsInRoot()
        val row = onNodeWithTag(rowOf("rename")).getUnclippedBoundsInRoot()
        assertEquals(panel.width, row.width, "as wide as the list")
        val label = onNodeWithText("Rename", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertNear(16.dp + 24.dp + 12.dp, label.left - row.left, "the room, an icon's room and the gap")
        commands = COMMANDS.map { PantrixCommand(it.key, it.label, it.group, enabled = it.enabled) }
        waitForIdle()
        val bare = onNodeWithText("Rename", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertNear(16.dp, bare.left - onNodeWithTag(rowOf("rename")).getUnclippedBoundsInRoot().left, "no icon")
    }

    /** A palette with few commands is no taller than they are. */
    @Test
    fun a_palette_is_as_tall_as_what_it_lists() = runComposeUiTest {
        setContent { Palette(commands = COMMANDS.take(2)) }
        untilShown()
        val panel = onNodeWithTag(PALETTE).getUnclippedBoundsInRoot()
        val last = onNodeWithTag(rowOf("open")).getUnclippedBoundsInRoot()
        assertTrue(panel.bottom - last.bottom < 8.dp, "the list ends at its last row, ${panel.bottom - last.bottom}")
    }

    /**
     * The first command of no group stands at the top of the list, under the line beneath the field: no line parts
     * it from a group before it, where there is none.
     */
    @Test
    fun the_first_command_of_no_group_stands_at_the_top() = runComposeUiTest {
        setContent { Palette(commands = MANY.take(3)) }
        untilShown()
        val field = onNodeWithTag(FIELD).getUnclippedBoundsInRoot()
        val first = onNodeWithTag(rowOf("c0")).getUnclippedBoundsInRoot()
        assertNear(SPACING_MD + LINE + SPACING_XS, first.top - field.bottom, "the field's room, the line, the list's")
    }

    /** A line parts the commands of no group from the group before them, the first one too. */
    @Test
    fun a_line_parts_the_commands_of_no_group_from_a_group_before_them() = runComposeUiTest {
        setContent { Palette(commands = COMMANDS.take(1) + COMMANDS.last()) }
        untilShown()
        val grouped = onNodeWithTag(rowOf("new")).getUnclippedBoundsInRoot()
        val after = onNodeWithTag(rowOf("search")).getUnclippedBoundsInRoot()
        assertNear(SPACING_XS + LINE + SPACING_XS, after.top - grouped.bottom, "the line and the room around it")
    }

    /** The highlight a key moves is brought into view by as little scrolling as shows it, from below and above. */
    @Test
    fun the_highlight_is_shown_by_as_little_scrolling_as_shows_it() = runComposeUiTest {
        setContent { Palette(commands = MANY) }
        untilShown()
        val panel = onNodeWithTag(PALETTE).getUnclippedBoundsInRoot()
        val top = onNodeWithTag(FIELD).getUnclippedBoundsInRoot().bottom + SPACING_MD + LINE + SPACING_XS
        repeat(STEPS) { press(Key.DirectionDown) }
        val below = onNodeWithTag(rowOf("c$STEPS")).getUnclippedBoundsInRoot()
        assertNear(panel.bottom - SPACING_XS, below.bottom, "at the list's foot")
        repeat(STEPS) { press(Key.DirectionUp) }
        assertNear(top, onNodeWithTag(rowOf("c0")).getUnclippedBoundsInRoot().top, "and at its head")
    }

    /** Moving up to the first command of a group shows the group's heading too. */
    @Test
    fun the_first_command_of_a_group_is_shown_with_its_heading() = runComposeUiTest {
        setContent { Palette(commands = GROUPED) }
        untilShown()
        repeat(PAGES) { press(Key.PageDown) }
        repeat(PAGES) { press(Key.PageUp) }
        assertEquals("g0c0", highlighted())
        onNodeWithText("G0", useUnmergedTree = true).assertIsDisplayed()
    }

    /** One page down from the first command stays on what the list shows: it does not pass the page by. */
    @Test
    fun a_page_down_goes_to_what_the_list_shows() = runComposeUiTest {
        setContent { Palette(commands = MANY) }
        untilShown()
        press(Key.PageDown)
        onNodeWithTag(rowOf("c0")).assertIsDisplayed()
    }

    /** A mouse near a row's foot points at that row, not at the next. */
    @Test
    fun a_mouse_near_a_row_s_foot_points_at_that_row() = runComposeUiTest {
        setContent { Palette() }
        untilShown()
        onNodeWithTag(rowOf("zoom_out")).performMouseInput {
            moveTo(Offset(centerX, bottom - 2f))
            moveBy(Offset(2f, 0f))
        }
        waitForIdle()
        assertEquals("zoom_out", highlighted())
    }

    @Composable
    private fun Palette(
        visible: Boolean = true,
        commands: List<PantrixCommand> = COMMANDS,
        onRun: (PantrixCommand) -> Unit = {},
        onDismiss: () -> Unit = {},
        emptyText: String? = null,
        placeholder: String? = null,
        query: TextFieldState? = null,
        searching: Boolean = false,
        analytics: PantrixAnalytics = PantrixAnalytics.NoOp,
        direction: LayoutDirection = LayoutDirection.Ltr
    ) {
        TestTheme(analytics = analytics) {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                PantrixCommandPalette(
                    visible = visible,
                    onDismissRequest = onDismiss,
                    commands = commands,
                    onRun = onRun,
                    placeholder = placeholder,
                    emptyText = emptyText,
                    query = query ?: rememberTextFieldState(),
                    searching = searching,
                    tagKey = KEY
                )
            }
        }
    }

    private fun ComposeUiTest.press(key: Key) {
        onNodeWithTag(FIELD).performKeyInput { pressKey(key) }
        waitForIdle()
    }

    /** Whether the node tagged [tag] is placed and shows some of itself. */
    private fun ComposeUiTest.shown(tag: String): Boolean = onAllNodesWithTag(tag).fetchSemanticsNodes().any {
        it.layoutInfo.isPlaced && it.boundsInRoot.height > 0f
    }

    /** The key of the highlighted command, read off the rows' semantics. */
    private fun ComposeUiTest.highlighted(): String? = onAllNodes(
        SemanticsMatcher.expectValue(SemanticsProperties.Selected, true)
    ).fetchSemanticsNodes().map { it.config[SemanticsProperties.TestTag].substringAfterLast("Command_") }.singleOrNull()

    /** A node a screen reader hears by [name] alone. */
    private fun named(name: String) = SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf(name))

    /** The keys of the rows listed, in order. */
    private fun ComposeUiTest.listed(): List<String> = onAllNodes(
        SemanticsMatcher("a row") {
            it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("$PALETTE.Command_") == true
        }
    ).fetchSemanticsNodes()
        .sortedBy { it.boundsInRoot.top }
        .map { it.config[SemanticsProperties.TestTag].substringAfterLast("Command_") }

    /** What the palette says politely, or null where it says nothing. */
    private fun ComposeUiTest.liveWords(): String? = onAllNodes(
        SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite),
        useUnmergedTree = true
    ).fetchSemanticsNodes().singleOrNull()?.config?.getOrNull(SemanticsProperties.ContentDescription)?.singleOrNull()
}

private const val KEY = "c"
private const val PALETTE = "CommandPalette_c"
private const val FIELD = "$PALETTE.TextField_query"
private const val SPINNER = "$PALETTE.Spinner_searching"
private const val PAGES = 20
private const val STEPS = 25

private fun rowOf(key: String): String = "$PALETTE.Command_$key"

private val COMMANDS = listOf(
    PantrixCommand(
        key = "new",
        label = "New file",
        group = "File",
        icon = PantrixIcons.Plus,
        shortcut = PantrixShortcut(Key.N, ctrl = true)
    ),
    PantrixCommand(key = "open", label = "Open file", group = "File"),
    PantrixCommand(key = "rename", label = "Rename", group = "File"),
    PantrixCommand(key = "delete", label = "Delete", group = "File", enabled = false),
    PantrixCommand(key = "zoom_in", label = "Zoom in", group = "View"),
    PantrixCommand(key = "zoom_out", label = "Zoom out", group = "View"),
    PantrixCommand(key = "appearance", label = "Appearance", group = "View", keywords = listOf("theme", "dark")),
    PantrixCommand(key = "search", label = "Search files")
)

private val MANY = List(40) { PantrixCommand(key = "c$it", label = "Command $it") }

private val GROUPED = List(40) {
    PantrixCommand(key = "g${it / 10}c${it % 10}", label = "Command $it", group = "G${it / 10}")
}

/** The room around the field, the line under it and the list's own room. */
private val SPACING_MD = 12.dp
private val LINE = 1.dp
private val SPACING_XS = 4.dp

/** [actual] within a dp of [expected]: bounds fall between pixels. */
private fun assertNear(
    expected: Dp,
    actual: Dp,
    message: String
) {
    assertTrue(abs((expected - actual).value) <= 1f, "$message: $actual, not $expected")
}
