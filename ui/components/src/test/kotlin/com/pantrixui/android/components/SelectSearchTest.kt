package com.pantrixui.android.components

import android.annotation.SuppressLint
import android.view.KeyEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.platform.app.InstrumentationRegistry
import com.pantrixui.android.components.overlay.select.MarkedRow
import com.pantrixui.android.components.overlay.select.PantrixSelect
import com.pantrixui.android.components.overlay.select.SelectOption
import com.pantrixui.android.components.overlay.select.SelectStyle
import com.pantrixui.android.components.overlay.select.actionThatChooses
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.testing.leaveTouchModeAsAKeyDoes
import com.pantrixui.android.testing.pressAsTheWindowDoes
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A select whose list is searched: a field over the options narrows them to those whose label holds what is typed.
 * The focus stays in that field while the list is open, so here is what the keyboard does from there: the arrows move
 * a mark among the options that match, and the keyboard's action chooses the marked one.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SelectSearchTest {
    @Test
    fun a_list_that_is_searched_has_a_field_over_its_options() = runComposeUiTest {
        setContent { TestTheme { OnThePage { LanguageSelect() } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(SEARCH).assertIsDisplayed()
        val field = bounds(SEARCH)
        assertTrue(field.bottom <= bounds(KOTLIN).top, "the field is not over the first option")
        assertEquals(bounds(LIST).width, field.width + 2 * dp(HAIRLINE))
    }

    @Test
    fun a_list_that_is_not_searched_has_no_field() = runComposeUiTest {
        setContent { TestTheme { OnThePage { LanguageSelect(searchable = false) } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(KOTLIN).assertExists()
        onNodeWithTag(SEARCH).assertDoesNotExist()
    }

    /** What is typed narrows the options to those whose label holds it, anywhere in it, whatever its capitals. */
    @Test
    fun typing_narrows_the_options_whatever_the_capitals() = runComposeUiTest {
        setContent { TestTheme { OnThePage { LanguageSelect() } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(SEARCH).performTextInput("SCRIPT")
        waitForIdle()
        listOf(TYPESCRIPT, JAVASCRIPT).forEach { onNodeWithTag(it).assertIsDisplayed() }
        listOf(KOTLIN, JAVA, SWIFT, COBOL, PYTHON).forEach { onNodeWithTag(it).assertDoesNotExist() }
    }

    /**
     * The search is typed as the box's field is: in its role, Android's body, and in its colour, not a faint one.
     */
    @Test
    fun the_search_is_typed_as_the_box_s_field_is() = runComposeUiTest {
        var text = Color.Unspecified
        setContent {
            TestTheme {
                text = PantrixTheme.colors.textPrimary
                OnThePage { LanguageSelect() }
            }
        }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(SEARCH).performTextInput("ja")
        waitForIdle()
        val style = onNodeWithTag(SEARCH).textLayout().layoutInput.style
        assertEquals(16.sp, style.fontSize)
        assertEquals(text, style.color)
    }

    /** Spaces around what is typed are no part of the search. */
    @Test
    fun spaces_around_what_is_typed_are_not_searched_for() = runComposeUiTest {
        setContent { TestTheme { OnThePage { LanguageSelect() } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(SEARCH).performTextInput("  swift ")
        waitForIdle()
        onNodeWithTag(SWIFT).assertIsDisplayed()
        onNodeWithTag(KOTLIN).assertDoesNotExist()
    }

    /**
     * Letters are compared as the theme's language writes them small. In Turkish a dotless ı is I's small letter and
     * a dotted i İ's: "i" finds İzmir and not Isparta, and "ı" finds Isparta and Iğdır. In English I's small letter
     * is i.
     */
    @Test
    fun a_search_compares_letters_as_the_theme_s_language_writes_them_small() = runComposeUiTest {
        val cities = mapOf("isparta" to "Isparta", "izmir" to "İzmir", "igdir" to "Iğdır", "ankara" to "Ankara")
        val options = cities.map { (key, name) -> SelectOption(value = key, label = name, tagKey = key) }
        var locale by mutableStateOf(PantrixLocale.Turkish)
        setContent { TestTheme(locale = locale) { OnThePage { LanguageSelect(options = options) } } }

        fun found(letter: String): List<String> {
            onNodeWithTag(SEARCH).performTextReplacement(letter)
            waitForIdle()
            return cities.keys.filter {
                onAllNodesWithTag("$SELECT.SelectOption_$it").fetchSemanticsNodes().isNotEmpty()
            }
        }
        onNodeWithTag(SELECT).performClick()
        assertEquals(listOf("izmir"), found("i"), "a dotted i in Turkish")
        assertEquals(listOf("izmir"), found("İ"), "a capital dotted İ in Turkish")
        assertEquals(listOf("isparta", "igdir"), found("ı"), "a dotless ı in Turkish")
        assertEquals(listOf("isparta", "igdir"), found("I"), "a capital I in Turkish")
        onNodeWithTag(SEARCH).performTextReplacement("")
        locale = PantrixLocale.English
        waitForIdle()
        assertEquals(listOf("isparta", "izmir", "igdir"), found("i"), "an i in English")
        assertEquals(listOf("isparta", "izmir", "igdir"), found("I"), "a capital I in English")
    }

    @Test
    fun a_search_that_matches_nothing_says_so_and_an_emptied_one_brings_every_option_back() = runComposeUiTest {
        setContent { TestTheme { OnThePage { LanguageSelect() } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(SEARCH).performTextInput("fortran")
        waitForIdle()
        onNodeWithText("No matches").assertIsDisplayed()
        onNodeWithTag(KOTLIN).assertDoesNotExist()

        onNodeWithTag(CLEAR).performClick()
        waitForIdle()
        onNodeWithText("No matches").assertDoesNotExist()
        listOf(KOTLIN, JAVA, PYTHON).forEach { onNodeWithTag(it).assertExists() }
    }

    /** A select with no options says that, and not that nothing matches. */
    @Test
    fun a_searched_list_with_no_options_says_that_it_has_none() = runComposeUiTest {
        setContent { TestTheme { OnThePage { LanguageSelect(options = emptyList()) } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithText("No options").assertIsDisplayed()
    }

    /**
     * As soon as something is typed the first option that matches is marked, so the keyboard's action takes what was
     * typed for: it chooses that option and closes the list.
     */
    @Test
    fun the_keyboard_s_action_chooses_the_first_match_of_what_was_typed() = runComposeUiTest {
        val asked = mutableListOf<String>()
        setContent { TestTheme { OnThePage { LanguageSelect(onSelect = { asked += it }) } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(SEARCH).performTextInput("java")
        waitForIdle()
        onNodeWithTag(SEARCH).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        assertEquals(listOf("java"), asked)
        onNodeWithTag(LIST).assertDoesNotExist()
    }

    /** The mark starts on the first match that can be chosen: one that cannot is passed over. */
    @Test
    fun what_is_typed_marks_the_first_match_that_can_be_chosen() = runComposeUiTest {
        val asked = mutableListOf<String>()
        setContent { TestTheme { OnThePage { LanguageSelect(onSelect = { asked += it }) } } }
        onNodeWithTag(SELECT).performClick()
        // COBOL cannot be chosen, and is the first label with a "c" in it. TypeScript is the next.
        onNodeWithTag(SEARCH).performTextInput("c")
        waitForIdle()
        onNodeWithTag(COBOL).assertExists()
        onNodeWithTag(SEARCH).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        assertEquals(listOf("typescript"), asked)
    }

    /** With nothing typed no option is marked, and the keyboard's action chooses nothing. */
    @Test
    fun with_nothing_marked_the_keyboard_s_action_chooses_nothing() = runComposeUiTest {
        val asked = mutableListOf<String>()
        setContent { TestTheme { OnThePage { LanguageSelect(onSelect = { asked += it }) } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(SEARCH).requestFocus()
        onNodeWithTag(SEARCH).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        assertEquals(emptyList(), asked)
        onNodeWithTag(LIST).assertExists()
    }

    /**
     * Where no row is marked the keyboard's action is the keyboard's own, which puts the keyboard away. A marked row
     * takes the action instead: it is chosen, and the keyboard is asked nothing, so that it stays up in a list that
     * stays open for the next tick.
     *
     * A list's layer has the scene's own keyboard, which a test cannot stand in for: the two halves are tested where
     * they are decided.
     */
    @Test
    fun the_keyboard_s_action_is_the_keyboard_s_own_only_where_nothing_was_chosen() {
        var ownActions = 0
        actionThatChooses { false }.onKeyboardAction { ownActions++ }
        assertEquals(1, ownActions)
        actionThatChooses { true }.onKeyboardAction { ownActions++ }
        assertEquals(1, ownActions, "the action that chose a row was the keyboard's as well")
    }

    @Test
    fun choosing_the_marked_row_says_whether_there_was_one() {
        val picked = mutableListOf<Int>()
        val marked = MarkedRow({ LANGUAGES }, { null })
        assertFalse(marked.choose { picked += it }, "nothing is marked, and something was chosen")
        assertEquals(emptyList(), picked)

        marked.row = 2
        assertTrue(marked.choose { picked += it }, "a row is marked, and nothing was chosen")
        assertEquals(listOf(2), picked)
    }

    /** A search that is emptied has no mark: the keyboard's action chooses nothing then. */
    @Test
    fun an_emptied_search_has_no_mark() = runComposeUiTest {
        val asked = mutableListOf<String>()
        setContent { TestTheme { OnThePage { LanguageSelect(onSelect = { asked += it }) } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(SEARCH).performTextInput("ja")
        waitForIdle()
        onNodeWithTag(CLEAR).performClick()
        waitForIdle()
        onNodeWithTag(PYTHON).assertExists()
        search(Key.Enter)
        assertEquals(emptyList(), asked)
        onNodeWithTag(LIST).assertExists()
    }

    /**
     * An arrow that moves the mark is not the field's as well: in a field of one line it would send the caret to an
     * end of what is typed.
     */
    @Test
    fun an_arrow_that_moves_the_mark_leaves_the_caret_where_it_is() = runComposeUiTest {
        setContent { TestTheme { OnThePage { LanguageSelect() } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(SEARCH).performTextInput("ja")
        waitForIdle()
        search(Key.DirectionUp)
        assertEquals(TextRange("ja".length), caret())
        search(Key.DirectionDown)
        assertEquals(TextRange("ja".length), caret())
    }

    /**
     * A search that is emptied is back at the top of the list, wherever the mark of what was typed had taken it: here
     * the first options cannot be chosen, so the mark was on one further down.
     */
    @Test
    fun an_emptied_search_is_back_at_the_top_of_the_list() = runComposeUiTest {
        val options = MANY.mapIndexed { place, option ->
            if (place < FIRST_THAT_CAN_BE_CHOSEN) option.thatCannotBeChosen() else option
        }
        setContent { TestTheme { OnThePage(at = NEAR_THE_TOP) { LanguageSelect(options = options) } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(SEARCH).performTextInput("Option")
        waitForIdle()
        onNodeWithTag(numbered(FIRST_THAT_CAN_BE_CHOSEN)).assertIsDisplayed()
        onNodeWithTag(numbered(0)).assertIsNotDisplayed()

        onNodeWithTag(CLEAR).performClick()
        waitForIdle()
        onNodeWithTag(numbered(0)).assertIsDisplayed()
    }

    /**
     * The arrows move the mark among the options that are listed, past one that cannot be chosen and round from the
     * last to the first, while the focus stays in the field.
     */
    @Test
    fun the_arrows_move_the_mark_and_go_round_and_the_focus_stays_in_the_field() = runComposeUiTest {
        val asked = mutableListOf<String>()
        setContent { TestTheme { OnThePage { LanguageSelect(onSelect = { asked += it }) } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(SEARCH).requestFocus()
        // Down from no mark is the first option, and once more the second.
        search(Key.DirectionDown)
        search(Key.DirectionDown)
        onNodeWithTag(SEARCH).assertIsFocused()
        search(Key.Enter)
        assertEquals(listOf("java"), asked)

        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(SEARCH).requestFocus()
        // Up from no mark is the last option, and down from the last is the first again.
        search(Key.DirectionUp)
        search(Key.DirectionDown)
        search(Key.Enter)
        assertEquals(listOf("java", "kotlin"), asked)
    }

    /** An arrow up moves the mark back by one, and from the first option round to the last. */
    @Test
    fun an_arrow_up_moves_the_mark_back_and_goes_round() = runComposeUiTest {
        val asked = mutableListOf<String>()
        setContent { TestTheme { OnThePage { LanguageSelect(onSelect = { asked += it }) } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(SEARCH).requestFocus()
        // Kotlin, Java, Swift: back from Swift is Java.
        search(Key.DirectionDown)
        search(Key.DirectionDown)
        search(Key.DirectionDown)
        search(Key.DirectionUp)
        search(Key.Enter)
        assertEquals(listOf("java"), asked)

        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(SEARCH).requestFocus()
        // Back from the first option is the last.
        search(Key.DirectionDown)
        search(Key.DirectionUp)
        search(Key.Enter)
        assertEquals(listOf("java", "python"), asked)
    }

    @Test
    fun an_arrow_passes_over_an_option_that_cannot_be_chosen() = runComposeUiTest {
        val asked = mutableListOf<String>()
        setContent { TestTheme { OnThePage { LanguageSelect(onSelect = { asked += it }) } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(SEARCH).performTextInput("o")
        waitForIdle()
        // Kotlin, COBOL, which cannot be chosen, and Python have an "o": down from Kotlin is Python.
        search(Key.DirectionDown)
        search(Key.Enter)
        assertEquals(listOf("python"), asked)
    }

    /** With nothing typed the first arrow moves on from the chosen option, as the arrows do in a list of rows. */
    @Test
    fun with_nothing_typed_the_first_arrow_moves_on_from_the_chosen_option() = runComposeUiTest {
        val asked = mutableListOf<String>()
        setContent { TestTheme { OnThePage { LanguageSelect(selected = "swift", onSelect = { asked += it }) } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(SEARCH).requestFocus()
        search(Key.DirectionDown)
        search(Key.Enter)
        assertEquals(listOf("typescript"), asked)
    }

    /** And the first arrow up moves back from it. */
    @Test
    fun with_nothing_typed_the_first_arrow_up_moves_back_from_the_chosen_option() = runComposeUiTest {
        val asked = mutableListOf<String>()
        setContent { TestTheme { OnThePage { LanguageSelect(selected = "swift", onSelect = { asked += it }) } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(SEARCH).requestFocus()
        search(Key.DirectionUp)
        search(Key.Enter)
        assertEquals(listOf("java"), asked)
    }

    /** The marked option shows the focus ring inside its row, and no other row does. */
    @Test
    fun the_marked_option_shows_a_ring() = runComposeUiTest {
        setContent { ColorPage { LanguageSelect(style = SelectStyle(elevation = 0.dp)) } }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        assertFalse(drawnAs(KOTLIN).shows(LIGHT_THEME.focusRing), "a ring before anything is typed")

        onNodeWithTag(SEARCH).performTextInput("k")
        waitForIdle()
        val row = drawnAs(KOTLIN)
        assertClose(LIGHT_THEME.focusRing, row[RING_PX - 1, row.height / 2], "the ring's inner edge at the start")
        assertClose(LIGHT_THEME.focusRing, row[row.width / 2, RING_PX - 1], "the ring's inner edge at the top")
        val inside = row[RING_PX, row.height / 2]
        assertFalse(inside.isCloseTo(LIGHT_THEME.focusRing), "the ring is wider than the platform's")
    }

    /** The options are no stops while the list is searched: Tab finds the field again, and no row takes the focus. */
    @Test
    fun the_options_are_no_stops_while_the_list_is_searched() = runComposeUiTest {
        setContent { TestTheme { OnThePage { LanguageSelect() } } }
        openByKeyboard()
        onNodeWithTag(SEARCH).assertIsFocused()
        search(Key.Tab)
        onNodeWithTag(SEARCH).assertIsFocused()
        listOf(KOTLIN, JAVA, SWIFT).forEach { onNodeWithTag(it).assertIsNotFocused() }
    }

    /**
     * Opened by a finger the field waits for a press of its own: the focus would bring the keyboard up over a list that
     * may be short enough to choose from as it is.
     *
     * On Android 12L: from 13 on a new window asks the window manager for touch mode, and Robolectric's says there is
     * none, so that Android gives the window's first control the focus as it does for a keyboard.
     */
    @Test
    @Config(sdk = [32])
    fun opened_by_a_finger_the_field_waits_for_a_press() = runComposeUiTest {
        InstrumentationRegistry.getInstrumentation().setInTouchMode(true)
        setContent { TestTheme { OnThePage { LanguageSelect() } } }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        onNodeWithTag(SEARCH).assertIsNotFocused()
        onNodeWithTag(SEARCH).performClick()
        waitForIdle()
        onNodeWithTag(SEARCH).assertIsFocused()
    }

    /** Opened by the keyboard, the list puts the focus in its field: the keyboard is in use. */
    @Test
    fun opened_by_the_keyboard_the_focus_is_in_the_field() = runComposeUiTest {
        setContent { TestTheme { OnThePage { LanguageSelect(selected = "swift") } } }
        openByKeyboard()
        onNodeWithTag(SEARCH).assertIsFocused()
        onNodeWithTag(SWIFT).assertIsNotFocused()
    }

    @Test
    fun escape_in_the_field_closes_the_list_and_the_focus_is_back_on_the_select() = runComposeUiTest {
        setContent { TestTheme { OnThePage { LanguageSelect() } } }
        openByKeyboard()
        onNodeWithTag(SEARCH).performTextInput("ko")
        search(Key.Escape)
        onNodeWithTag(LIST).assertDoesNotExist()
        onNodeWithTag(SELECT).assertIsFocused()
    }

    /** What was typed is gone with the list: one that opens again starts with every option. */
    @Test
    fun a_list_that_opens_again_starts_with_an_empty_search() = runComposeUiTest {
        setContent { TestTheme { OnThePage { LanguageSelect() } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(SEARCH).performTextInput("ko")
        waitForIdle()
        onNodeWithTag(JAVA).assertDoesNotExist()
        pressAsTheWindowDoes(SEARCH, KeyEvent.KEYCODE_ESCAPE)
        waitForIdle()

        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        onNodeWithTag(JAVA).assertExists()
        onNodeWithTag(SEARCH).assert(
            SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString(""))
        )
    }

    /**
     * A long list opens with the chosen option in view, under the field, and a search that is typed starts at the top
     * of what it leaves.
     */
    @Test
    fun a_long_list_opens_at_its_choice_and_a_search_starts_at_the_top() = runComposeUiTest {
        setContent {
            TestTheme {
                InTouchMode()
                OnThePage(at = NEAR_THE_TOP) { LanguageSelect(selected = "n$FAR", options = MANY) }
            }
        }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        onNodeWithTag(numbered(FAR)).assertIsDisplayed()
        onNodeWithTag(numbered(1)).assertIsNotDisplayed()
        assertTrue(bounds(numbered(FAR)).top >= bounds(SEARCH).bottom, "the chosen option is under the field")

        onNodeWithTag(SEARCH).performTextInput("Option 1")
        waitForIdle()
        onNodeWithTag(numbered(1)).assertIsDisplayed()
    }

    /**
     * A search makes the list as short as the rows it leaves: two rows, one row, and the line that says nothing
     * matches, which is as tall as a row. Under its box the list hangs from its top edge, where its field is: the
     * field that is typed in stays where it is, and the list's bottom edge comes up.
     */
    @Test
    fun a_list_is_as_short_as_the_rows_a_search_leaves_it() = runComposeUiTest {
        setContent { TestTheme { OnThePage { LanguageSelect() } } }
        onNodeWithTag(SELECT).performClick()
        val opened = bounds(LIST)
        val field = bounds(SEARCH)
        val firstRow = bounds(KOTLIN).top
        onNodeWithTag(SEARCH).performTextInput("java")
        waitForIdle()
        // Java and JavaScript, and the padding under the last row.
        assertEquals(firstRow, bounds(JAVA).top)
        assertEquals(firstRow + 2 * dp(ANDROID_ROW) + dp(ANDROID_VERTICAL_PADDING), bounds(LIST).bottom)
        assertEquals(opened.top, bounds(LIST).top)
        assertEquals(field, bounds(SEARCH))

        onNodeWithTag(SEARCH).performTextReplacement("kotlin")
        waitForIdle()
        val oneRow = firstRow + dp(ANDROID_ROW) + dp(ANDROID_VERTICAL_PADDING)
        assertEquals(oneRow, bounds(LIST).bottom)

        onNodeWithTag(SEARCH).performTextReplacement("zzz")
        waitForIdle()
        assertEquals(oneRow, bounds(LIST).bottom)
        assertEquals(field, bounds(SEARCH))
    }

    /**
     * Above its box a list hangs from its bottom edge, and its field is at that edge, next to the box, with the rows
     * over it. The rows a search leaves make the list shorter from its top, and the field that is typed in stays
     * where it is.
     */
    @Test
    fun above_its_box_the_field_is_next_to_the_box_and_stays_there_while_a_search_narrows_the_list() =
        runComposeUiTest {
            setContent { TestTheme { OnThePage(at = LOW_IN_THE_WINDOW) { LanguageSelect() } } }
            onNodeWithTag(SELECT).performClick()
            waitForIdle()
            val opened = bounds(LIST)
            val field = bounds(SEARCH)
            assertTrue(opened.bottom < bounds(SELECT).bottom, "the list is not above its box")
            assertEquals(opened.bottom - dp(HAIRLINE), field.bottom)
            assertTrue(bounds(KOTLIN).bottom <= field.top, "the rows are not over the field")
            assertEquals(opened.top + dp(ANDROID_VERTICAL_PADDING), bounds(KOTLIN).top)

            onNodeWithTag(SEARCH).performTextInput("java")
            waitForIdle()
            assertEquals(field, bounds(SEARCH))
            assertEquals(opened.bottom, bounds(LIST).bottom)
            // Java and JavaScript over the line, the field and the hairline at the panel's edge.
            assertEquals(bounds(LIST).top + dp(ANDROID_VERTICAL_PADDING), bounds(JAVA).top)
            val underTheRows = bounds(JAVA).top + 2 * dp(ANDROID_ROW) + dp(ANDROID_VERTICAL_PADDING)
            assertEquals(underTheRows + dp(HAIRLINE), field.top)
        }

    /**
     * A list with room for three of its rows on neither side of its box keeps its height and lies over the box, as
     * low as the window lets it. A search that makes it short enough for the room above the box does not send it
     * there: it stays as low as it can be, and hangs under its box once it is short enough for that.
     */
    @Test
    fun a_list_that_lies_over_its_box_comes_down_under_it_and_does_not_go_above_as_a_search_narrows_it() =
        runComposeUiTest {
            // Rows of 131dp under a box 48dp tall at 420dp: 408dp above it and 288dp under it, the gap and the
            // margin left out, and three rows with the field are more than either.
            val style = SelectStyle(maxHeight = 600.dp, itemHeight = 131.dp)
            setContent { TestTheme { OnThePage(at = DpOffset(300.dp, 420.dp)) { LanguageSelect(style = style) } } }
            onNodeWithTag(SELECT).performClick()
            waitForIdle()
            val box = bounds(SELECT)
            val lowest = bounds(PAGE).bottom - dp(ANDROID_MARGIN)
            assertEquals(dp(value = 600), bounds(LIST).height)
            assertEquals(lowest, bounds(LIST).bottom)

            // Java and JavaScript: short enough for the room above the box, and too tall for the room under it.
            onNodeWithTag(SEARCH).performTextInput("java")
            waitForIdle()
            assertTrue(bounds(LIST).height < dp(value = 408), "two rows are taller than the room above the box")
            assertTrue(bounds(LIST).height > dp(value = 288), "two rows have room under the box")
            assertEquals(lowest, bounds(LIST).bottom)
            assertEquals(bounds(LIST).top + dp(HAIRLINE), bounds(SEARCH).top)

            // Kotlin alone has room under the box.
            onNodeWithTag(SEARCH).performTextReplacement("kotlin")
            waitForIdle()
            assertEquals(box.bottom + dp(ANDROID_GAP), bounds(LIST).top)
        }

    /** A list with a field is no taller than its style lets a list be: the field is counted in. */
    @Test
    fun a_searched_list_is_no_taller_than_its_style_lets_it_be() = runComposeUiTest {
        var style by mutableStateOf(SelectStyle())
        setContent { TestTheme { OnThePage { LanguageSelect(style = style) } } }
        onNodeWithTag(SELECT).performClick()
        assertEquals(dp(ANDROID_MAX_HEIGHT), bounds(LIST).height)

        style = SelectStyle(maxHeight = 200.dp)
        waitForIdle()
        assertEquals(dp(value = 200), bounds(LIST).height)
    }

    /** Options that change while a search is typed are searched as they are now. */
    @Test
    fun options_that_change_while_the_list_is_open_are_the_ones_searched() = runComposeUiTest {
        var options by mutableStateOf(LANGUAGES)
        setContent { TestTheme { OnThePage { LanguageSelect(options = options) } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(SEARCH).performTextInput("ja")
        waitForIdle()
        onNodeWithTag(JAVA).assertExists()
        onNodeWithText("Jade", useUnmergedTree = true).assertDoesNotExist()

        options = LANGUAGES + SelectOption(value = "jade", label = "Jade", tagKey = "jade")
        waitForIdle()
        onNodeWithText("Jade", useUnmergedTree = true).assertExists()
        onNodeWithTag(KOTLIN).assertDoesNotExist()
    }

    /** In a list narrower than a field is by itself, the search field is as narrow as the list. */
    @Test
    fun in_a_narrow_list_the_field_is_as_narrow_as_the_list() = runComposeUiTest {
        setContent { TestTheme { OnThePage { LanguageSelect(modifier = Modifier.width(NARROW.dp)) } } }
        onNodeWithTag(SELECT).performClick()
        assertEquals(dp(NARROW), bounds(LIST).width)
        assertEquals(dp(NARROW), bounds(SEARCH).width + 2 * dp(HAIRLINE))
    }

    /** A list that is opened again is as tall as its rows are then, and not as it was the time before. */
    @Test
    fun a_list_that_opens_again_is_as_tall_as_its_options_are_then() = runComposeUiTest {
        var options by mutableStateOf(LANGUAGES)
        setContent { TestTheme { OnThePage { LanguageSelect(options = options) } } }
        onNodeWithTag(SELECT).performClick()
        val tall = bounds(LIST).height
        onNodeWithTag(SEARCH).requestFocus()
        search(Key.Escape)
        onNodeWithTag(LIST).assertDoesNotExist()

        options = LANGUAGES.take(2)
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        assertTrue(bounds(LIST).height < tall, "the list is as tall as it was with seven options")
    }

    /**
     * A long list that is searched opens with its choice in the middle of its rows, as one that is not searched
     * does: the search it opens with, which is empty, does not send it back to its top.
     */
    @Test
    fun a_long_searched_list_opens_with_its_choice_in_the_middle_of_its_rows() = runComposeUiTest {
        setContent {
            TestTheme {
                InTouchMode()
                OnThePage(at = NEAR_THE_TOP) { LanguageSelect(selected = "n$FAR", options = MANY) }
            }
        }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        // The rows have what the field leaves of the list, from under the field to over the list's lower padding.
        val middle = (bounds(SEARCH).bottom + bounds(LIST).bottom - dp(ANDROID_VERTICAL_PADDING)) / 2
        val off = abs(bounds(numbered(FAR)).center.y - middle)
        assertTrue(off <= dp(ANDROID_ROW) / 2, "the chosen option is $off px from the middle of the rows")
    }

    /**
     * A mark that an arrow moves under what is shown comes into view at the bottom of the rows: the list scrolls no
     * further than it has to, and the rows the mark came from stay in view over it.
     */
    @Test
    fun a_mark_that_moves_under_what_is_shown_comes_in_at_the_bottom() = runComposeUiTest {
        setContent { TestTheme { OnThePage(at = NEAR_THE_TOP) { LanguageSelect(options = MANY) } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(SEARCH).requestFocus()
        // Eight arrows put the mark on the eighth row, which a list of some five rows does not show as it opens.
        repeat(times = 8) { search(Key.DirectionDown) }
        waitForIdle()
        onNodeWithTag(numbered(number = 7)).assertIsDisplayed()
        onNodeWithTag(numbered(number = 8)).assertIsNotDisplayed()
        onNodeWithTag(numbered(number = 4)).assertIsDisplayed()

        // Seven arrows back the mark is on the first row again, which had gone over what is shown.
        repeat(times = 7) { search(Key.DirectionUp) }
        waitForIdle()
        onNodeWithTag(numbered(number = 0)).assertIsDisplayed()
    }

    /** The mark that an arrow moves out of view comes into view with it. */
    @Test
    fun the_marked_option_comes_into_view() = runComposeUiTest {
        setContent { TestTheme { OnThePage(at = NEAR_THE_TOP) { LanguageSelect(options = MANY) } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(SEARCH).requestFocus()
        onNodeWithTag(numbered(MANY.lastIndex)).assertIsNotDisplayed()
        search(Key.DirectionUp)
        onNodeWithTag(numbered(MANY.lastIndex)).assertIsDisplayed()
    }

    /**
     * The field is called by the words its caller gives it, which it also shows while it is empty, and by the theme's
     * word for a search, in the theme's language, where it is given none.
     */
    @Test
    fun the_field_is_called_what_its_caller_says_or_search_in_the_theme_s_language() = runComposeUiTest {
        var own by mutableStateOf<String?>("Find a language")
        setContent {
            TestTheme(locale = PantrixLocale.Turkish) { OnThePage { LanguageSelect(searchPlaceholder = own) } }
        }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(SEARCH).assert(
            SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf("Find a language"))
        )

        own = null
        waitForIdle()
        onNodeWithTag(SEARCH).assert(
            SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf("Ara"))
        )
    }

    private fun ComposeUiTest.bounds(tag: String): Rect = onNodeWithTag(tag).fetchSemanticsNode().boundsOnTheScreen

    /** Where the caret stands in the search field. */
    private fun ComposeUiTest.caret(): TextRange =
        onNodeWithTag(SEARCH).fetchSemanticsNode().config[SemanticsProperties.TextSelectionRange]

    private fun ComposeUiTest.dp(value: Int): Float = with(density) { value.dp.toPx() }

    /** Opens the list as a keyboard does: the select takes the focus, and Enter is pressed on it. */
    private fun ComposeUiTest.openByKeyboard() {
        leaveTouchModeAsAKeyDoes()
        onNodeWithTag(SELECT).requestFocus()
        onNodeWithTag(SELECT).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
    }

    /** Presses [key] in the search field. */
    private fun ComposeUiTest.search(key: Key) {
        onNodeWithTag(SEARCH).performKeyInput { pressKey(key) }
        waitForIdle()
    }
}

/** The window as a page, with [content] placed [at] a point of it. */
@Composable
private fun OnThePage(
    at: DpOffset = DpOffset(300.dp, 100.dp),
    content: @Composable () -> Unit
) {
    Box(Modifier.fillMaxSize().testTag(PAGE)) {
        Box(Modifier.offset(at.x, at.y)) { content() }
    }
}

/** The select under test: seven languages, one of which cannot be chosen, in a list that is searched. */
@SuppressLint("ModifierParameter") // The helper's own modifier, given by name where a test needs it.
@Composable
private fun LanguageSelect(
    selected: String? = null,
    onSelect: (String) -> Unit = {},
    options: List<SelectOption<String>> = LANGUAGES,
    modifier: Modifier = Modifier,
    searchable: Boolean = true,
    searchPlaceholder: String? = null,
    style: SelectStyle? = null
) {
    PantrixSelect(
        options = options,
        selected = selected,
        onSelect = onSelect,
        modifier = modifier,
        label = "Language",
        searchable = searchable,
        searchPlaceholder = searchPlaceholder,
        style = style,
        tagKey = "language"
    )
}

/** Puts the window in touch mode, as it is after a press of a finger or a mouse. */
@Composable
private fun InTouchMode() {
    val inputModeManager = LocalInputModeManager.current
    SideEffect { inputModeManager.requestInputMode(InputMode.Touch) }
}

private val LANGUAGES = listOf(
    SelectOption(value = "kotlin", label = "Kotlin", tagKey = "kotlin"),
    SelectOption(value = "java", label = "Java", tagKey = "java"),
    SelectOption(value = "swift", label = "Swift", tagKey = "swift"),
    SelectOption(value = "cobol", label = "COBOL", enabled = false, tagKey = "cobol"),
    SelectOption(value = "typescript", label = "TypeScript", tagKey = "typescript"),
    SelectOption(value = "javascript", label = "JavaScript", tagKey = "javascript"),
    SelectOption(value = "python", label = "Python", tagKey = "python")
)

/** More options than a list shows at once, keyed by their numbers. */
private val MANY = List(size = 40) { number ->
    SelectOption(value = "n$number", label = "Option $number", tagKey = "n$number")
}

private fun numbered(number: Int): String = "$SELECT.SelectOption_n$number"

private fun <T> SelectOption<T>.thatCannotBeChosen(): SelectOption<T> =
    SelectOption(value = value, label = label, icon = icon, enabled = false, tagKey = tagKey)

/** In the long list, the first option that can be chosen where those before it cannot: out of view at the top. */
private const val FIRST_THAT_CAN_BE_CHOSEN = 12

/** Narrower than a text field is at the least by itself. */
private const val NARROW = 200

/** An option so far down the list that a list at its top does not show it. */
private const val FAR = 30

/** A select with too little room under it for its list, which goes above it. */
private val LOW_IN_THE_WINDOW = DpOffset(300.dp, 640.dp)

/** Android's presets, the platform the tests' theme is on: the list's gap, margin, tallest, rows and padding. */
private const val ANDROID_GAP = 4
private const val ANDROID_MARGIN = 8
private const val ANDROID_MAX_HEIGHT = 320
private const val ANDROID_ROW = 48
private const val ANDROID_VERTICAL_PADDING = 8

private const val PAGE = "page"
private const val SELECT = "Select_language"
private const val LIST = "SelectList_language"
private const val SEARCH = "SelectSearch_language"
private const val CLEAR = "SelectSearchClear_language"
private const val KOTLIN = "$SELECT.SelectOption_kotlin"
private const val JAVA = "$SELECT.SelectOption_java"
private const val SWIFT = "$SELECT.SelectOption_swift"
private const val COBOL = "$SELECT.SelectOption_cobol"
private const val TYPESCRIPT = "$SELECT.SelectOption_typescript"
private const val JAVASCRIPT = "$SELECT.SelectOption_javascript"
private const val PYTHON = "$SELECT.SelectOption_python"

/** The hairline around the panel, which the field stands inside. */
private const val HAIRLINE = 1

/** The focus ring on the colour page: 2dp, at four pixels to the dp. */
private const val RING_PX = 8

/** A select high in the window, so that a list as tall as it may be has room under it. */
private val NEAR_THE_TOP = DpOffset(300.dp, 20.dp)
