package com.pantrixui.android.components

import android.annotation.SuppressLint
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.SemanticsPropertiesAndroid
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
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.overlay.multiselect.PantrixMultiSelect
import com.pantrixui.android.components.overlay.select.PantrixSelect
import com.pantrixui.android.components.overlay.select.SelectColors
import com.pantrixui.android.components.overlay.select.SelectOption
import com.pantrixui.android.components.overlay.select.SelectStyle
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.RecordingHaptics
import com.pantrixui.android.testing.advanceTimeByFrame
import com.pantrixui.android.testing.leaveTouchModeAsAKeyDoes
import com.pantrixui.android.testing.pressAsTheWindowDoes
import com.pantrixui.android.testing.pressOutsideThePopup
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A select: one choice out of a list that a text field's box opens under itself. Here is what the control does: how
 * its list opens and closes, what its box shows, how the keyboard walks its options from the chosen one, how the list
 * and its rows are laid out against the box, and what a screen reader, automation and the app's reports are told.
 * How the list is placed in the window and how it enters and leaves are its shell's, tested with the popover, and its
 * search is in a file of its own.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every behaviour of the select, in the app's window and in its list's own.
class SelectTest {
    // Opening, choosing and closing.

    @Test
    fun a_select_shows_no_list_until_it_is_opened() = runComposeUiTest {
        setContent { TestTheme { OnThePage { CountrySelect() } } }
        onNodeWithTag(SELECT).assertExists()
        onNodeWithTag(LIST).assertDoesNotExist()
        onNodeWithTag(TURKIYE).assertDoesNotExist()
    }

    @Test
    fun a_press_on_the_field_opens_its_list() = runComposeUiTest {
        setContent { TestTheme { OnThePage { CountrySelect() } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(LIST).assertIsDisplayed()
        listOf(TURKIYE, KINGDOM, JAPAN, GERMANY).forEach { onNodeWithTag(it).assertIsDisplayed() }
    }

    /** Choosing an option asks for it by its value and closes the list: there is nothing more to do in it. */
    @Test
    fun choosing_an_option_asks_for_its_value_and_closes_the_list() = runComposeUiTest {
        val asked = mutableListOf<String>()
        setContent { TestTheme { OnThePage { CountrySelect(onSelect = { asked += it }) } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(KINGDOM).performClick()
        assertEquals(listOf("gb"), asked)
        onNodeWithTag(LIST).assertDoesNotExist()
    }

    /** What is chosen is the caller's: the select shows what it is given, and not what was pressed. */
    @Test
    fun the_box_shows_what_it_is_given_and_not_what_was_pressed() = runComposeUiTest {
        setContent { TestTheme { OnThePage { CountrySelect(selected = "tr", onSelect = {}) } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(KINGDOM).performClick()
        onNodeWithText("Türkiye", useUnmergedTree = true).assertExists()
        onNodeWithText("United Kingdom", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun escape_and_a_press_outside_close_the_list_and_choose_nothing() = runComposeUiTest {
        val asked = mutableListOf<String>()
        setContent { TestTheme { OnThePage { CountrySelect(onSelect = { asked += it }) } } }
        onNodeWithTag(SELECT).performClick()
        pressAsTheWindowDoes(LIST, KeyEvent.KEYCODE_ESCAPE)
        onNodeWithTag(LIST).assertDoesNotExist()

        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(LIST).assertExists()
        pressOutsideThePopup()
        onNodeWithTag(LIST).assertDoesNotExist()
        assertEquals(emptyList(), asked)
    }

    @Test
    fun an_option_that_cannot_be_chosen_takes_no_press_and_keeps_the_list_open() = runComposeUiTest {
        val asked = mutableListOf<String>()
        setContent { TestTheme { OnThePage { CountrySelect(onSelect = { asked += it }) } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(JAPAN).assertIsNotEnabled()
        onNodeWithTag(JAPAN).performTouchInput { click() }
        assertEquals(emptyList(), asked)
        onNodeWithTag(LIST).assertExists()
    }

    @Test
    fun a_select_that_is_disabled_does_not_open() = runComposeUiTest {
        setContent { TestTheme { OnThePage { CountrySelect(enabled = false) } } }
        onNodeWithTag(SELECT).assertIsNotEnabled()
        onNodeWithTag(SELECT).performTouchInput { click() }
        onNodeWithTag(LIST).assertDoesNotExist()
    }

    /** Disabled while its list is open, a select closes it, and does not open it again by itself once enabled. */
    @Test
    fun a_select_that_is_disabled_while_open_closes_and_stays_closed() = runComposeUiTest {
        var enabled by mutableStateOf(true)
        setContent { TestTheme { OnThePage { CountrySelect(enabled = enabled) } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(LIST).assertExists()

        enabled = false
        waitForIdle()
        onNodeWithTag(LIST).assertDoesNotExist()
        enabled = true
        waitForIdle()
        onNodeWithTag(LIST).assertDoesNotExist()
    }

    /** What the list says while it has no options is said in the type of the options it has none of. */
    @Test
    fun a_select_with_no_options_says_so_in_its_list() = runComposeUiTest {
        var label = 0f
        setContent {
            TestTheme {
                label = PantrixTheme.typography.label.fontSize.value
                OnThePage { CountrySelect(options = emptyList()) }
            }
        }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(LIST).assertIsDisplayed()
        onNodeWithText("No options").assertIsDisplayed()
        val said = onNodeWithText("No options", useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(label, said.fontSize.value, "what an empty list says, in the type of an option")
    }

    /** An option is a control's label, and set in that type. */
    @Test
    fun an_option_is_set_in_the_label_type() = runComposeUiTest {
        var label = 0f
        setContent {
            TestTheme {
                label = PantrixTheme.typography.label.fontSize.value
                OnThePage { CountrySelect() }
            }
        }
        onNodeWithTag(SELECT).performClick()
        val option = onNodeWithText(COUNTRIES.first().label, useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(label, option.fontSize.value, "an option's label")
    }

    // What the box shows.

    @Test
    fun the_box_shows_the_placeholder_until_something_is_chosen_and_the_choice_after() = runComposeUiTest {
        var selected by mutableStateOf<String?>(null)
        setContent { TestTheme { OnThePage { CountrySelect(selected = selected) } } }
        onNodeWithText("Choose a country", useUnmergedTree = true).assertExists()

        selected = "de"
        waitForIdle()
        onNodeWithText("Germany", useUnmergedTree = true).assertExists()
        onNodeWithText("Choose a country", useUnmergedTree = true).assertDoesNotExist()
    }

    /** A value no option has is nothing chosen: the box shows its placeholder, and no row is marked. */
    @Test
    fun a_value_that_no_option_has_is_nothing_chosen() = runComposeUiTest {
        setContent { TestTheme { OnThePage { CountrySelect(selected = "xx") } } }
        onNodeWithText("Choose a country", useUnmergedTree = true).assertExists()
        onNodeWithTag(SELECT).performClick()
        listOf(TURKIYE, KINGDOM, GERMANY).forEach { onNodeWithTag(it).assertIsNotSelected() }
    }

    /**
     * What is chosen is told by its value alone, as a radio group's is: an option that stands for null, as one that
     * says "none" does, is the chosen one while null is given.
     */
    @Test
    fun an_option_whose_value_is_null_is_the_chosen_one_while_null_is_given() = runComposeUiTest {
        val options = listOf(
            SelectOption<String?>(value = null, label = "No country", tagKey = "none"),
            SelectOption<String?>(value = "tr", label = "Türkiye", tagKey = "tr")
        )
        setContent {
            TestTheme { OnThePage { PantrixSelect(options, selected = null, onSelect = {}, tagKey = "country") } }
        }
        onNodeWithText("No country", useUnmergedTree = true).assertExists()
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag("$SELECT.SelectOption_none").assertIsSelected()
        onNodeWithTag(TURKIYE).assertIsNotSelected()
    }

    /** Two options of one value are one choice, which is shown on the first of them. */
    @Test
    fun of_two_options_with_one_value_the_first_is_the_chosen_one() = runComposeUiTest {
        val options = listOf(
            SelectOption(value = "tr", label = "Türkiye", tagKey = "first"),
            SelectOption(value = "tr", label = "Turkey", tagKey = "second")
        )
        setContent {
            TestTheme { OnThePage { PantrixSelect(options, selected = "tr", onSelect = {}, tagKey = "country") } }
        }
        onNodeWithText("Türkiye", useUnmergedTree = true).assertExists()
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag("$SELECT.SelectOption_first").assertIsSelected()
        onNodeWithTag("$SELECT.SelectOption_second").assertIsNotSelected()
    }

    // The keyboard.

    /** Enter and the space bar open the list from the field, and the list starts on the chosen option. */
    @Test
    fun enter_opens_the_list_with_the_focus_on_the_chosen_option() = runComposeUiTest {
        setContent { TestTheme { OnThePage { CountrySelect(selected = "gb") } } }
        openByKeyboard()
        onNodeWithTag(KINGDOM).assertIsFocused()
    }

    @Test
    fun the_space_bar_opens_the_list_too_and_with_nothing_chosen_it_starts_on_the_first() = runComposeUiTest {
        setContent { TestTheme { OnThePage { CountrySelect() } } }
        openByKeyboard(Key.Spacebar)
        onNodeWithTag(TURKIYE).assertIsFocused()
    }

    /**
     * An arrow down goes to the next option and an arrow up to the previous one, past one that cannot be chosen, and
     * round: from the last down to the first, and from the first up to the last.
     */
    @Test
    fun the_arrows_walk_the_options_from_the_chosen_one_and_go_round() = runComposeUiTest {
        setContent { TestTheme { OnThePage { CountrySelect(selected = "gb") } } }
        openByKeyboard()
        press(Key.DirectionDown)
        onNodeWithTag(GERMANY).assertIsFocused()
        press(Key.DirectionDown)
        onNodeWithTag(TURKIYE).assertIsFocused()
        press(Key.DirectionUp)
        onNodeWithTag(GERMANY).assertIsFocused()
        press(Key.DirectionUp)
        onNodeWithTag(KINGDOM).assertIsFocused()
    }

    @Test
    fun home_and_end_go_to_the_first_option_and_the_last() = runComposeUiTest {
        setContent { TestTheme { OnThePage { CountrySelect(selected = "gb") } } }
        openByKeyboard()
        press(Key.MoveEnd)
        onNodeWithTag(GERMANY).assertIsFocused()
        press(Key.MoveHome)
        onNodeWithTag(TURKIYE).assertIsFocused()
    }

    @Test
    fun enter_chooses_the_option_with_the_focus_and_the_focus_is_back_on_the_field() = runComposeUiTest {
        val asked = mutableListOf<String>()
        setContent { TestTheme { OnThePage { CountrySelect(selected = "tr", onSelect = { asked += it }) } } }
        openByKeyboard()
        press(Key.DirectionDown)
        press(Key.Enter)
        assertEquals(listOf("gb"), asked)
        onNodeWithTag(LIST).assertDoesNotExist()
        onNodeWithTag(SELECT).assertIsFocused()
    }

    @Test
    fun escape_puts_the_focus_back_on_the_field() = runComposeUiTest {
        setContent { TestTheme { OnThePage { CountrySelect(selected = "tr") } } }
        openByKeyboard()
        press(Key.Escape)
        onNodeWithTag(LIST).assertDoesNotExist()
        onNodeWithTag(SELECT).assertIsFocused()
    }

    /**
     * A list that a touch or a click opened shows the focus on no option. The first arrow brings the keyboard into
     * use, and moves on from the chosen option as if it had had the focus all along.
     */
    @Test
    fun opened_by_a_touch_no_option_has_the_focus_and_an_arrow_moves_on_from_the_chosen_one() = runComposeUiTest {
        setContent {
            TestTheme {
                InTouchMode()
                OnThePage { CountrySelect(selected = "gb") }
            }
        }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        listOf(TURKIYE, KINGDOM, GERMANY).forEach { onNodeWithTag(it).assertIsNotFocused() }

        press(Key.DirectionDown)
        onNodeWithTag(GERMANY).assertIsFocused()
    }

    @Test
    fun opened_by_a_touch_an_arrow_up_moves_back_from_the_chosen_one() = runComposeUiTest {
        setContent {
            TestTheme {
                InTouchMode()
                OnThePage { CountrySelect(selected = "gb") }
            }
        }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        press(Key.DirectionUp)
        onNodeWithTag(TURKIYE).assertIsFocused()
    }

    @Test
    fun opened_by_a_touch_with_nothing_chosen_an_arrow_down_starts_at_the_first_option() = runComposeUiTest {
        setContent {
            TestTheme {
                InTouchMode()
                OnThePage { CountrySelect() }
            }
        }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        press(Key.DirectionDown)
        onNodeWithTag(TURKIYE).assertIsFocused()
    }

    @Test
    fun opened_by_a_touch_with_nothing_chosen_an_arrow_up_starts_at_the_last_option() = runComposeUiTest {
        setContent {
            TestTheme {
                InTouchMode()
                OnThePage { CountrySelect() }
            }
        }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        press(Key.DirectionUp)
        onNodeWithTag(GERMANY).assertIsFocused()
    }

    /**
     * Tab walks the options as well, the rows being the only stops in the list, and never leaves it: from the last it
     * comes round to the first, and not to the chosen one the list started on.
     */
    @Test
    fun tab_walks_the_options_and_stays_in_the_list() = runComposeUiTest {
        setContent { TestTheme { OnThePage { CountrySelect(selected = "gb") } } }
        openByKeyboard()
        press(Key.Tab)
        onNodeWithTag(GERMANY).assertIsFocused()
        press(Key.Tab)
        onNodeWithTag(TURKIYE).assertIsFocused()
        onNodeWithTag(TURKIYE).performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Tab) } }
        onNodeWithTag(GERMANY).assertIsFocused()
    }

    /**
     * After a touch or a click opened the list, Tab brings the keyboard into use on the chosen option, where the
     * list's keyboard starts, and the panel itself is no stop from then on.
     */
    @Test
    fun opened_by_a_touch_tab_brings_the_keyboard_to_the_chosen_option() = runComposeUiTest {
        setContent {
            TestTheme {
                InTouchMode()
                OnThePage { CountrySelect(selected = "gb") }
            }
        }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        pressAsTheWindowDoes(LIST, KeyEvent.KEYCODE_TAB)
        onNodeWithTag(KINGDOM).assertIsFocused()
        press(Key.Tab)
        onNodeWithTag(GERMANY).assertIsFocused()
        press(Key.Tab)
        onNodeWithTag(TURKIYE).assertIsFocused()
    }

    /**
     * At a compact density the box's style is shorter than the platform's touch target, and the box still takes up
     * the target's room: what is under it is no closer to the finger.
     */
    @Test
    fun at_a_compact_density_the_box_keeps_the_room_of_the_touch_target() = runComposeUiTest {
        setContent {
            TestTheme(density = PantrixDensity.Compact) {
                Column {
                    CountrySelect(label = null)
                    Box(Modifier.size(10.dp).testTag(PAGE))
                }
            }
        }
        // What stands under the select starts no higher than a touch target under the window's top.
        assertTrue(page().top >= dp(ANDROID_ROW), "what is under the box starts at ${page().top} px")
    }

    /** A row is taller than its label, and the label stands in the row's middle. */
    @Test
    fun an_option_s_label_stands_in_the_middle_of_its_row() = runComposeUiTest {
        setContent { TestTheme { OnThePage { CountrySelect() } } }
        onNodeWithTag(SELECT).performClick()
        val off = abs(shown("Germany").center.y - row(GERMANY).center.y)
        assertTrue(off <= 1f, "the label is $off px from the middle of its row")
    }

    /** A choice is reported by the key its option has now, and not by the one it had as the select was first drawn. */
    @Test
    fun a_choice_is_reported_by_the_key_its_option_has_now() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var key by mutableStateOf("first")
        setContent {
            TestTheme(analytics = analytics) {
                OnThePage {
                    val options = listOf(SelectOption(value = "tr", label = "Türkiye", tagKey = key))
                    PantrixSelect(options = options, selected = null, onSelect = {}, tagKey = "country")
                }
            }
        }
        key = "second"
        waitForIdle()
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag("$SELECT.SelectOption_second").performClick()
        assertEquals("second", analytics.events.last { it.action == "select" }.props["option"])
    }

    /** A chosen option that cannot be chosen is not where the keyboard starts: it starts at the first that can. */
    @Test
    fun a_chosen_option_that_cannot_be_chosen_is_not_where_the_keyboard_starts() = runComposeUiTest {
        setContent { TestTheme { OnThePage { CountrySelect(selected = "jp") } } }
        openByKeyboard()
        onNodeWithTag(TURKIYE).assertIsFocused()
    }

    /** A list is not opened at a chosen option that cannot be chosen: it opens at its top. */
    @Test
    fun a_long_list_whose_choice_cannot_be_chosen_opens_at_its_top() = runComposeUiTest {
        val disabled = SelectOption(value = "n$FAR", label = "Option $FAR", enabled = false, tagKey = "n$FAR")
        val options = MANY.mapIndexed { index, option -> if (index == FAR) disabled else option }
        setContent {
            TestTheme {
                InTouchMode()
                OnThePage(at = NEAR_THE_TOP) { CountrySelect(selected = "n$FAR", options = options) }
            }
        }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        onNodeWithTag(numbered(0)).assertIsDisplayed()
    }

    /**
     * The list is brought to its choice once, as it opens. A choice that changes while it is open does not move the
     * rows under the hand again.
     */
    @Test
    fun a_choice_that_changes_while_the_list_is_open_does_not_scroll_it_again() = runComposeUiTest {
        var selected by mutableStateOf("n5")
        setContent {
            TestTheme {
                InTouchMode()
                OnThePage(at = NEAR_THE_TOP) { CountrySelect(selected = selected, options = MANY) }
            }
        }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        val before = row(numbered(number = 6)).top

        selected = "n3"
        waitForIdle()
        assertEquals(before, row(numbered(number = 6)).top)
    }

    /** A long list opens with its choice in the middle of the rows it shows, and not at their edge. */
    @Test
    fun a_long_list_opens_with_its_choice_in_the_middle() = runComposeUiTest {
        setContent {
            TestTheme {
                InTouchMode()
                OnThePage(at = NEAR_THE_TOP) { CountrySelect(selected = "n$FAR", options = MANY) }
            }
        }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        val off = abs(row(numbered(FAR)).center.y - list().center.y)
        assertTrue(off <= dp(ANDROID_ROW) / 2, "the chosen option is $off px from the middle of the list")
    }

    // The list against the box.

    /** The list is the box's own: under it, the style's gap away, and exactly as wide. */
    @Test
    fun the_list_hangs_under_the_box_and_is_as_wide_as_it() = runComposeUiTest {
        setContent { TestTheme { OnThePage { CountrySelect(label = null) } } }
        onNodeWithTag(SELECT).performClick()
        val box = field()
        val list = list()
        assertEquals(box.bottom + dp(ANDROID_GAP), list.top)
        assertEquals(box.left, list.left)
        assertEquals(box.width, list.width)
    }

    @Test
    fun the_list_is_as_wide_as_a_field_that_is_given_its_width() = runComposeUiTest {
        var width by mutableStateOf(360.dp)
        setContent { TestTheme { OnThePage { CountrySelect(modifier = Modifier.width(width), label = null) } } }
        onNodeWithTag(SELECT).performClick()
        assertEquals(dp(value = 360), field().width)
        assertEquals(dp(value = 360), list().width)

        width = 420.dp
        waitForIdle()
        assertEquals(dp(value = 420), list().width)
    }

    /** The box's width is counted in pixels, and the list is as wide at a density where a dp is two of them. */
    @Test
    fun at_another_density_the_list_is_as_wide_as_the_box_all_the_same() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalDensity provides Density(density = 2f)) {
                    OnThePage(at = DpOffset(100.dp, 50.dp)) { CountrySelect(label = null) }
                }
            }
        }
        onNodeWithTag(SELECT).performClick()
        assertEquals(field().width, list().width)
        assertEquals(field().left, list().left)
    }

    /** A list whose options change while it is open shows them as they are now, and is as tall as they are. */
    @Test
    fun a_list_whose_options_change_while_it_is_open_is_as_tall_as_they_are_now() = runComposeUiTest {
        var options by mutableStateOf(COUNTRIES)
        setContent { TestTheme { OnThePage { CountrySelect(options = options, label = null) } } }
        onNodeWithTag(SELECT).performClick()
        assertEquals(dp(value = COUNTRIES.size * ANDROID_ROW + 2 * ANDROID_VERTICAL_PADDING), list().height)

        options = COUNTRIES.take(2)
        waitForIdle()
        onNodeWithTag(GERMANY).assertDoesNotExist()
        assertEquals(dp(value = 2 * ANDROID_ROW + 2 * ANDROID_VERTICAL_PADDING), list().height)
    }

    /**
     * The list hangs from the box and not from the field: under a box with help written under it the list covers the
     * help, the style's gap from the box, and is not pushed down by it.
     */
    @Test
    fun under_a_field_with_help_the_list_hangs_from_the_box_and_covers_the_help() = runComposeUiTest {
        val own = SelectStyle(gap = 10.dp)
        setContent { TestTheme { OnThePage { CountrySelect(supportingText = HELP, style = own) } } }
        onNodeWithTag(SELECT).performClick()
        val help = shown(HELP)
        // The help stands a step of the theme's spacing under the box.
        val boxBottom = help.top - dp(HELP_GAP)
        assertEquals(boxBottom + dp(value = 10), list().top)
        assertTrue(list().top < field().bottom, "the list hangs from the field's bottom, under its help")
    }

    @Test
    fun it_goes_above_the_box_where_the_window_has_no_room_below() = runComposeUiTest {
        setContent { TestTheme { OnThePage(at = LOW_IN_THE_WINDOW) { CountrySelect(label = null) } } }
        onNodeWithTag(SELECT).performClick()
        assertEquals(field().top - dp(ANDROID_GAP), list().bottom)
    }

    /** A list too tall for the room under its box stays under it: it is as tall as that room, and its rows scroll. */
    @Test
    fun a_list_too_tall_for_the_room_under_its_box_is_as_tall_as_that_room() = runComposeUiTest {
        setContent {
            TestTheme { OnThePage(at = ABOVE_THE_MIDDLE) { CountrySelect(options = MANY, label = null, style = TALL) } }
        }
        onNodeWithTag(SELECT).performClick()
        assertEquals(field().bottom + dp(ANDROID_GAP), list().top)
        assertEquals(page().bottom - dp(ANDROID_MARGIN), list().bottom)
        onNodeWithTag(numbered(MANY.lastIndex)).performScrollTo().assertIsDisplayed()
    }

    /** It stays under its box though there is more room above the box: a list hangs from its box. */
    @Test
    fun a_list_stays_under_its_box_though_there_is_more_room_above_it() = runComposeUiTest {
        setContent {
            TestTheme { OnThePage(at = BELOW_THE_MIDDLE) { CountrySelect(options = MANY, label = null, style = TALL) } }
        }
        onNodeWithTag(SELECT).performClick()
        assertEquals(field().bottom + dp(ANDROID_GAP), list().top)
        assertEquals(page().bottom - dp(ANDROID_MARGIN), list().bottom)
    }

    /**
     * Under its box a list shows three of its rows at the least. With exactly that room under the box it stays
     * there, as tall as the room, and with a pixel less it goes above the box, where it has room for all it holds.
     */
    @Test
    fun with_room_for_fewer_than_three_rows_under_its_box_a_list_goes_above_it() = runComposeUiTest {
        // Three rows and the padding above and below them: what the room under a box 48dp tall at 548dp is, the
        // window's 768 less the margin, the gap and the 596dp the box ends at.
        val threeRows = 3 * ANDROID_ROW + 2 * ANDROID_VERTICAL_PADDING
        var at by mutableStateOf(DpOffset(300.dp, 548.dp))
        setContent { TestTheme { OnThePage(at = at) { CountrySelect(options = MANY, label = null) } } }
        onNodeWithTag(SELECT).performClick()
        assertEquals(field().bottom + dp(ANDROID_GAP), list().top)
        assertEquals(dp(threeRows), list().height)

        press(Key.Escape)
        at = DpOffset(300.dp, 549.dp)
        onNodeWithTag(SELECT).performClick()
        assertEquals(field().top - dp(ANDROID_GAP), list().bottom)
        assertEquals(dp(ANDROID_MAX_HEIGHT), list().height)
    }

    /**
     * A list of fewer than three rows needs the room of the rows it has: two options hang under a box that has room
     * for the two of them there, and go above it with a pixel less. A list with no options has one line to show.
     */
    @Test
    fun a_list_of_fewer_than_three_rows_needs_room_for_the_rows_it_has() = runComposeUiTest {
        // Two rows and the padding: what the room under a box 48dp tall at 596dp is, 768 less 8, 4 and 644.
        val twoRows = 2 * ANDROID_ROW + 2 * ANDROID_VERTICAL_PADDING
        var at by mutableStateOf(DpOffset(300.dp, 596.dp))
        var options by mutableStateOf(COUNTRIES.take(2))
        setContent { TestTheme { OnThePage(at = at) { CountrySelect(options = options, label = null) } } }
        onNodeWithTag(SELECT).performClick()
        assertEquals(field().bottom + dp(ANDROID_GAP), list().top)
        assertEquals(dp(twoRows), list().height)

        press(Key.Escape)
        at = DpOffset(300.dp, 597.dp)
        onNodeWithTag(SELECT).performClick()
        assertEquals(field().top - dp(ANDROID_GAP), list().bottom)
        assertEquals(dp(twoRows), list().height)

        // One line and the padding, 64dp: what there is under a box at 644dp, and not under one a pixel lower.
        press(Key.Escape)
        options = emptyList()
        at = DpOffset(300.dp, 644.dp)
        onNodeWithTag(SELECT).performClick()
        assertEquals(field().bottom + dp(ANDROID_GAP), list().top)
        press(Key.Escape)
        at = DpOffset(300.dp, 645.dp)
        onNodeWithTag(SELECT).performClick()
        assertEquals(field().top - dp(ANDROID_GAP), list().bottom)
    }

    /**
     * Once it is open a list stays on the side of its box it opened on while one of its rows has room there: where
     * the room gets less under an open list, as it does when the keyboard comes up, the list gets shorter where it
     * is. With less than a row it goes to the other side, and stays there in its turn.
     */
    @Test
    fun once_open_a_list_stays_on_its_side_while_one_row_has_room_there() = runComposeUiTest {
        val oneRow = ANDROID_ROW + 2 * ANDROID_VERTICAL_PADDING
        var at by mutableStateOf(DpOffset(300.dp, 200.dp))
        setContent { TestTheme { OnThePage(at = at) { CountrySelect(options = MANY, label = null) } } }
        onNodeWithTag(SELECT).performClick()
        assertEquals(field().bottom + dp(ANDROID_GAP), list().top)

        // Under a box at 644dp there are 64dp, one row's: fewer than the three it takes to open there.
        at = DpOffset(300.dp, 644.dp)
        waitForIdle()
        assertEquals(field().bottom + dp(ANDROID_GAP), list().top)
        assertEquals(dp(oneRow), list().height)

        // A pixel less, and it goes above the box.
        at = DpOffset(300.dp, 645.dp)
        waitForIdle()
        assertEquals(field().top - dp(ANDROID_GAP), list().bottom)
        assertEquals(dp(ANDROID_MAX_HEIGHT), list().height)

        // It stays above a box that has all the room under it again: 76dp less the gap and the margin is one row's.
        at = DpOffset(300.dp, 76.dp)
        waitForIdle()
        assertEquals(field().top - dp(ANDROID_GAP), list().bottom)
        assertEquals(dp(oneRow), list().height)

        at = DpOffset(300.dp, 75.dp)
        waitForIdle()
        assertEquals(field().bottom + dp(ANDROID_GAP), list().top)
        assertEquals(dp(ANDROID_MAX_HEIGHT), list().height)
    }

    /**
     * A list that its style lets be no taller than two rows needs no room for three: with room for all it can be
     * under its box it hangs there, and with a pixel less it goes above.
     */
    @Test
    fun a_list_needs_no_more_room_than_the_tallest_its_style_lets_it_be() = runComposeUiTest {
        // Under a box 48dp tall at 608dp there are 100dp: 768 less 8, 4 and 656.
        val own = SelectStyle(maxHeight = 100.dp)
        var at by mutableStateOf(DpOffset(300.dp, 608.dp))
        setContent { TestTheme { OnThePage(at = at) { CountrySelect(options = MANY, label = null, style = own) } } }
        onNodeWithTag(SELECT).performClick()
        assertEquals(field().bottom + dp(ANDROID_GAP), list().top)
        assertEquals(dp(value = 100), list().height)

        press(Key.Escape)
        at = DpOffset(300.dp, 609.dp)
        onNodeWithTag(SELECT).performClick()
        assertEquals(field().top - dp(ANDROID_GAP), list().bottom)
        assertEquals(dp(value = 100), list().height)
    }

    /**
     * Where the room under an open list gets too short for it, as it does when the keyboard comes up, the page the
     * select stands in is scrolled to make the room: the list stays under its box, as tall as it was. A page that
     * scrolls only a part of the way leaves the list that much shorter.
     */
    @Test
    fun a_page_that_scrolls_makes_room_under_the_box_of_an_open_list() = runComposeUiTest {
        val scroll = ScrollState(initial = 0)
        var over by mutableStateOf(100.dp)
        var under by mutableStateOf(1000.dp)
        setContent {
            TestTheme {
                Column(Modifier.fillMaxSize().testTag(PAGE).verticalScroll(scroll).padding(start = 300.dp)) {
                    Spacer(Modifier.height(over))
                    CountrySelect(options = MANY, label = null)
                    Spacer(Modifier.height(under))
                }
            }
        }
        onNodeWithTag(SELECT).performClick()
        assertEquals(dp(ANDROID_MAX_HEIGHT), list().height)

        // The box goes 400dp down: under it there are 208dp of the window's 768, and the list is 320dp tall.
        over = 500.dp
        waitForIdle()
        assertEquals(dp(value = 112), scroll.value.toFloat())
        assertEquals(field().bottom + dp(ANDROID_GAP), list().top)
        assertEquals(dp(ANDROID_MAX_HEIGHT), list().height)
        assertEquals(page().bottom - dp(ANDROID_MARGIN), list().bottom)

        // 100dp further down, in a page with only 60dp more to scroll: the list is 40dp shorter, and still there.
        under = 292.dp
        over = 600.dp
        waitForIdle()
        assertEquals(dp(value = 172), scroll.value.toFloat())
        assertEquals(field().bottom + dp(ANDROID_GAP), list().top)
        assertEquals(dp(ANDROID_MAX_HEIGHT) - dp(value = 40), list().height)
    }

    /**
     * A room that comes to hold less than one row at a stroke, as it does where the keyboard comes up at once, does
     * not send the list above its box before the page has been asked: the page scrolls, and the list is where it was.
     */
    @Test
    fun a_page_that_scrolls_keeps_the_list_under_its_box_though_no_row_had_room_there() = runComposeUiTest {
        val scroll = ScrollState(initial = 0)
        var over by mutableStateOf(100.dp)
        setContent {
            TestTheme {
                Column(Modifier.fillMaxSize().testTag(PAGE).verticalScroll(scroll).padding(start = 300.dp)) {
                    Spacer(Modifier.height(over))
                    CountrySelect(options = MANY, label = null)
                    Spacer(Modifier.height(1000.dp))
                }
            }
        }
        onNodeWithTag(SELECT).performClick()
        // The list is placed in its window, from the main looper, before the box moves.
        waitForIdle()
        // Under a box at 680dp there are 28dp of the window's 768: less than a row and its padding.
        over = 680.dp
        waitForIdle()
        assertEquals(dp(value = 292), scroll.value.toFloat())
        assertEquals(field().bottom + dp(ANDROID_GAP), list().top)
        assertEquals(dp(ANDROID_MAX_HEIGHT), list().height)
    }

    /** A list that opens above its box asks nothing of the page: a page is scrolled to keep a list under its box. */
    @Test
    fun a_list_above_its_box_leaves_the_page_where_it_is() = runComposeUiTest {
        val scroll = ScrollState(initial = 0)
        setContent {
            TestTheme {
                Column(Modifier.fillMaxSize().testTag(PAGE).verticalScroll(scroll).padding(start = 300.dp)) {
                    Spacer(Modifier.height(640.dp))
                    CountrySelect(options = MANY, label = null)
                    Spacer(Modifier.height(1000.dp))
                }
            }
        }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        assertEquals(field().top - dp(ANDROID_GAP), list().bottom)
        assertEquals(0, scroll.value)
    }

    /**
     * The page is asked to scroll the box no further up than the box stays in the window, the gap and the margin
     * under its top: a list taller than the room that leaves is as tall as the room, and its box is still in view.
     */
    @Test
    fun a_page_is_not_asked_to_scroll_the_box_out_of_the_window() = runComposeUiTest {
        val scroll = ScrollState(initial = 0)
        var over by mutableStateOf(8.dp)
        val tall = SelectStyle(maxHeight = 700.dp)
        setContent {
            TestTheme {
                Column(Modifier.fillMaxSize().testTag(PAGE).verticalScroll(scroll).padding(start = 300.dp)) {
                    Spacer(Modifier.height(over))
                    CountrySelect(options = MANY, label = null, style = tall)
                    Spacer(Modifier.height(1000.dp))
                }
            }
        }
        onNodeWithTag(SELECT).performClick()
        // Under a box that ends at 56dp there are the 700dp the list may be.
        assertEquals(dp(value = 700), list().height)

        // 100dp further down the list is 100dp short, and its box can go up 96dp: to the gap and the margin.
        over = 108.dp
        waitForIdle()
        assertEquals(dp(value = 96), scroll.value.toFloat())
        assertEquals(dp(ANDROID_GAP + ANDROID_MARGIN), field().top)
        assertEquals(field().bottom + dp(ANDROID_GAP), list().top)
        assertEquals(dp(value = 696), list().height)
    }

    /** The room under a box is counted in pixels: a list is as tall as it at a density where a dp is two of them. */
    @Test
    fun at_another_density_a_list_too_tall_for_its_room_is_as_tall_as_the_room() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalDensity provides Density(density = 2f)) {
                    OnThePage(at = DpOffset(100.dp, 150.dp)) { CountrySelect(options = MANY, label = null) }
                }
            }
        }
        onNodeWithTag(SELECT).performClick()
        // In pixels: the window's 768 less the margin's 16, the gap's 8 and the 396 the box ends at.
        assertEquals(field().bottom + 8f, list().top)
        assertEquals(page().bottom - 16f, list().bottom)
        assertEquals(348f, list().height)
    }

    /** A list that is closed and opened again takes its side anew: what it was on the time before is not kept. */
    @Test
    fun a_list_that_opens_again_takes_its_side_by_the_room_it_has_then() = runComposeUiTest {
        var at by mutableStateOf(DpOffset(300.dp, 200.dp))
        setContent { TestTheme { OnThePage(at = at) { CountrySelect(options = MANY, label = null) } } }
        onNodeWithTag(SELECT).performClick()
        // Room for one row under it, where the list stays while it is open.
        at = DpOffset(300.dp, 644.dp)
        waitForIdle()
        assertEquals(field().bottom + dp(ANDROID_GAP), list().top)

        press(Key.Escape)
        onNodeWithTag(LIST).assertDoesNotExist()
        onNodeWithTag(SELECT).performClick()
        assertEquals(field().top - dp(ANDROID_GAP), list().bottom)
    }

    /**
     * Beside its box a list is never shorter than three of its rows and its padding. With exactly that room under the
     * box it is beside it. A pixel short of it, where the room above the box is no better, the list keeps its height
     * and goes over the box, inside the window's margins.
     */
    @Test
    fun a_list_with_room_for_fewer_than_three_rows_beside_its_box_goes_over_it() = runComposeUiTest {
        // Under a box 48dp tall at 302dp: 768 less the 8dp margin, the 4dp gap and the 350dp the box ends at.
        val under = 406
        val threeRows = (under - 2 * ANDROID_VERTICAL_PADDING) / 3
        var style by mutableStateOf(TALL.merge(SelectStyle(itemHeight = threeRows.dp)))
        setContent { TestTheme { OnThePage(at = ABOVE_THE_MIDDLE) { CountrySelect(label = null, style = style) } } }
        onNodeWithTag(SELECT).performClick()
        assertEquals(dp(under), page().bottom - dp(ANDROID_MARGIN) - dp(ANDROID_GAP) - field().bottom)
        assertEquals(field().bottom + dp(ANDROID_GAP), list().top)
        assertEquals(dp(under), list().height)

        press(Key.Escape)
        style = TALL.merge(SelectStyle(itemHeight = (threeRows + 1).dp))
        onNodeWithTag(SELECT).performClick()
        assertTrue(list().top < field().top, "the list is not over its box: it starts at ${list().top}")
        assertEquals(page().bottom - dp(ANDROID_MARGIN), list().bottom)
        // All four rows and the padding: it kept its height.
        assertEquals(dp(value = COUNTRIES.size * (threeRows + 1) + 2 * ANDROID_VERTICAL_PADDING), list().height)
    }

    @Test
    fun in_a_right_to_left_layout_the_list_is_under_the_box_and_a_row_starts_at_the_right() = runComposeUiTest {
        setContent {
            TestTheme(locale = PantrixLocale.Arabic) { OnThePage { CountrySelect(selected = "tr", label = null) } }
        }
        onNodeWithTag(SELECT).performClick()
        assertEquals(field().right, list().right)
        assertEquals(field().width, list().width)
        val row = row(KINGDOM)
        val label = onNodeWithText("United Kingdom", useUnmergedTree = true).fetchSemanticsNode().boundsOnTheScreen
        assertEquals(row.right - (dp(ANDROID_PADDING) - dp(HAIRLINE)), label.right)
    }

    /**
     * An option's label starts where the box's text does: the list's padding is the text field's own, so the choice
     * in the box and the same option in the list stand one over the other.
     */
    @Test
    fun an_option_s_label_starts_where_the_box_s_text_does() = runComposeUiTest {
        setContent { TestTheme { OnThePage { CountrySelect(selected = "de") } } }
        onNodeWithTag(SELECT).performClick()
        val inTheBox = onAllNodesWithText("Germany", useUnmergedTree = true)[0].fetchSemanticsNode().boundsOnTheScreen
        val inTheList = onAllNodesWithText("Germany", useUnmergedTree = true)[1].fetchSemanticsNode().boundsOnTheScreen
        assertEquals(inTheBox.left, inTheList.left)
        assertEquals(list().left + dp(ANDROID_PADDING), inTheList.left)
    }

    /**
     * The rows reach from one edge of the panel to the other, inside its hairline, with the style's padding over the
     * first and under the last.
     */
    @Test
    fun the_rows_reach_across_the_panel_inside_its_hairline_and_its_padding() = runComposeUiTest {
        setContent { TestTheme { OnThePage { CountrySelect() } } }
        onNodeWithTag(SELECT).performClick()
        val list = list()
        listOf(TURKIYE, KINGDOM, JAPAN, GERMANY).forEach { tag ->
            assertEquals(list.left + dp(HAIRLINE), row(tag).left, "where $tag starts")
            assertEquals(list.right - dp(HAIRLINE), row(tag).right, "where $tag ends")
        }
        assertEquals(list.top + dp(ANDROID_VERTICAL_PADDING), row(TURKIYE).top)
        assertEquals(list.bottom - dp(ANDROID_VERTICAL_PADDING), row(GERMANY).bottom)
    }

    /** A row is as tall as the preset says, which is Android's touch target. */
    @Test
    fun a_row_is_as_tall_as_the_preset_s() = runComposeUiTest {
        setContent { TestTheme { OnThePage { CountrySelect() } } }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        assertEquals(dp(ANDROID_ROW), row(TURKIYE).height)
    }

    /**
     * A row is never shorter than the platform's touch target, in a denser theme too, which tightens what is in a row
     * and around it, and it grows with a reader's larger type.
     */
    @Test
    fun a_row_is_no_shorter_than_the_touch_target_and_grows_with_larger_type() = runComposeUiTest {
        var large by mutableStateOf(false)
        setContent {
            TestTheme(density = PantrixDensity.Compact) {
                CompositionLocalProvider(LocalDensity provides Density(1f, fontScale = if (large) LARGE_TYPE else 1f)) {
                    OnThePage(at = NEAR_THE_TOP) { CountrySelect() }
                }
            }
        }
        onNodeWithTag(SELECT).performClick()
        assertEquals(dp(ANDROID_ROW), row(TURKIYE).height, "in a denser theme")

        large = true
        waitForIdle()
        val label = shown("Türkiye")
        assertTrue(label.height > dp(ANDROID_ROW), "a label in large type is ${label.height} tall")
        assertEquals(label.height, row(TURKIYE).height, absoluteTolerance = 0.5f)
    }

    @Test
    fun a_label_longer_than_the_box_is_wide_is_cut_at_one_line() = runComposeUiTest {
        val options = listOf(SelectOption(value = "long", label = LONG_LABEL, tagKey = "long"))
        setContent { TestTheme { OnThePage { CountrySelect(options = options) } } }
        onNodeWithTag(SELECT).performClick()
        val label = onNodeWithText(LONG_LABEL, useUnmergedTree = true).textLayout()
        assertEquals(1, label.lineCount)
        assertTrue(label.getLineEnd(lineIndex = 0, visibleEnd = true) < LONG_LABEL.length, "the label is not cut")
        assertEquals(field().width, list().width)
    }

    /**
     * More options than fit the style's tallest height scroll, and the list opens with the chosen one in view, at
     * the first frame it is drawn: a list that opened at its top and then moved would be seen moving.
     */
    @Test
    fun a_long_list_opens_with_the_chosen_option_in_view_at_its_first_frame() = runComposeUiTest {
        setContent {
            TestTheme {
                InTouchMode()
                OnThePage(at = NEAR_THE_TOP) { CountrySelect(selected = "n$FAR", options = MANY) }
            }
        }
        mainClock.autoAdvance = false
        onNodeWithTag(SELECT).performClick()
        advanceTimeByFrame()
        advanceTimeByFrame()
        onNodeWithTag(numbered(FAR)).assertIsDisplayed()
        onNodeWithTag(numbered(0)).assertIsNotDisplayed()
        assertEquals(dp(ANDROID_MAX_HEIGHT), list().height)
    }

    /**
     * Rows taller than the style says, as larger type makes them, are further down than the list reckons: the chosen
     * one asks to be in view once it is laid out.
     */
    @Test
    fun the_chosen_option_is_in_view_where_the_rows_are_taller_than_the_style_says() = runComposeUiTest {
        setContent {
            TestTheme {
                InTouchMode()
                CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = LARGE_TYPE)) {
                    OnThePage(at = NEAR_THE_TOP) { CountrySelect(selected = "n$FAR", options = MANY) }
                }
            }
        }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        onNodeWithTag(numbered(FAR)).assertIsDisplayed()
    }

    @Test
    fun a_call_s_own_style_goes_over_the_theme_s() = runComposeUiTest {
        val own = SelectStyle(gap = 20.dp, itemHeight = 60.dp, horizontalPadding = 30.dp, verticalPadding = 2.dp)
        setContent { TestTheme { OnThePage { CountrySelect(label = null, style = own) } } }
        onNodeWithTag(SELECT).performClick()
        assertEquals(field().bottom + dp(value = 20), list().top)
        assertEquals(dp(value = 60), row(TURKIYE).height)
        assertEquals(list().top + dp(value = 2), row(TURKIYE).top)
        assertEquals(list().left + dp(value = 30), shown("Türkiye").left)
    }

    /** The box is the text field's: a call's own field style changes it, and the list is as wide as what it becomes. */
    @Test
    fun the_box_is_drawn_with_the_field_s_style() = runComposeUiTest {
        val own = TextFieldStyle(height = 64.dp, minWidth = 300.dp)
        setContent { TestTheme { OnThePage { CountrySelect(label = null, fieldStyle = own) } } }
        assertEquals(dp(value = 64), field().height)
        assertEquals(dp(value = 300), field().width)
        onNodeWithTag(SELECT).performClick()
        assertEquals(dp(value = 300), list().width)
    }

    /** An icon stands before its option's label, the style's size and the style's gap from it. */
    @Test
    fun an_option_s_icon_stands_before_its_label() = runComposeUiTest {
        val own = SelectStyle(iconSize = IconSizeSpec.Fixed(30.dp), iconGap = 6.dp)
        val options = listOf(
            SelectOption(value = "docs", label = "Documents", icon = PantrixIcons.Folder, tagKey = "docs"),
            SelectOption(value = "none", label = "No folder", tagKey = "none")
        )
        setContent { TestTheme { OnThePage { CountrySelect(options = options, style = own) } } }
        onNodeWithTag(SELECT).performClick()
        val start = list().left + dp(ANDROID_PADDING)
        assertEquals(start + dp(value = 30 + 6), shown("Documents").left)
        assertEquals(start, shown("No folder").left)
    }

    // What a screen reader and automation are told.

    /**
     * The whole field is one control: a drop-down list, named by its label, that says what is chosen, with its help,
     * and can be expanded.
     */
    @Test
    fun the_field_is_a_drop_down_list_named_by_its_label_that_says_its_choice() = runComposeUiTest {
        setContent { TestTheme { OnThePage { CountrySelect(selected = "tr", supportingText = HELP) } } }
        onNodeWithTag(SELECT).assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.DropdownList))
        onNodeWithTag(SELECT).assertIsEnabled()
        assertEquals(listOf("Country", "Türkiye", HELP), said(SELECT))
        onNodeWithTag(SELECT).assert(SemanticsMatcher.keyIsDefined(SemanticsActions.Expand))
        onNodeWithTag(SELECT).assert(SemanticsMatcher.keyNotDefined(SemanticsActions.Collapse))
    }

    @Test
    fun a_screen_reader_can_expand_the_list_and_is_told_its_name() = runComposeUiTest {
        setContent { TestTheme { OnThePage { CountrySelect() } } }
        onNodeWithTag(SELECT).performSemanticsAction(SemanticsActions.Expand)
        waitForIdle()
        onNodeWithTag(LIST).assert(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "Country"))
    }

    /** A select that is in error says so, with the message that says what to put right. */
    @Test
    fun a_select_in_error_announces_its_message() = runComposeUiTest {
        var message by mutableStateOf<String?>("Choose a country to go on")
        setContent { TestTheme { OnThePage { CountrySelect(supportingText = message, error = true) } } }
        onNodeWithTag(SELECT).assert(
            SemanticsMatcher.expectValue(SemanticsProperties.Error, "Choose a country to go on")
        )

        message = null
        waitForIdle()
        onNodeWithTag(SELECT).assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Invalid input"))
    }

    /** With no label, the field is named by its content description, and so is its list. */
    @Test
    fun without_a_label_the_field_and_its_list_are_named_by_the_description() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage {
                    PantrixSelect(
                        options = COUNTRIES,
                        selected = "tr",
                        onSelect = {},
                        contentDescription = "Country of residence",
                        tagKey = "country"
                    )
                }
            }
        }
        onNodeWithTag(SELECT).assert(
            SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf("Country of residence"))
        )
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(LIST).assert(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "Country of residence"))
    }

    /** With a label and a description both, the list is announced by the label: the name that is on the screen. */
    @Test
    fun a_list_with_a_label_is_announced_by_it_whatever_the_description() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage {
                    PantrixSelect(
                        options = COUNTRIES,
                        selected = "tr",
                        onSelect = {},
                        label = "Country",
                        contentDescription = "Country of residence",
                        tagKey = "country"
                    )
                }
            }
        }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(LIST).assert(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "Country"))
    }

    /**
     * A select that cannot be opened is not opened by a screen reader either, and does not open by itself once it
     * can be: what was asked of it while it was disabled is not kept.
     */
    @Test
    fun a_disabled_select_that_is_asked_to_expand_stays_closed_once_it_is_enabled() = runComposeUiTest {
        var enabled by mutableStateOf(false)
        setContent { TestTheme { OnThePage { CountrySelect(enabled = enabled) } } }
        onNodeWithTag(SELECT).performSemanticsAction(SemanticsActions.Expand)
        waitForIdle()
        onNodeWithTag(LIST).assertDoesNotExist()

        enabled = true
        waitForIdle()
        onNodeWithTag(LIST).assertDoesNotExist()
    }

    /** A screen reader collapses an open list as it expands a closed one. */
    @Test
    fun a_screen_reader_can_collapse_an_open_list() = runComposeUiTest {
        setContent { TestTheme { OnThePage { CountrySelect() } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(LIST).assertExists()
        onNodeWithTag(SELECT).performSemanticsAction(SemanticsActions.Collapse)
        waitForIdle()
        onNodeWithTag(LIST).assertDoesNotExist()
    }

    /** The options of a select are a group of which one is selected, and there is one such group. */
    @Test
    fun the_options_are_one_group_of_which_one_is_selected() = runComposeUiTest {
        setContent { TestTheme { OnThePage { CountrySelect(selected = "gb") } } }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup)).assertCountEquals(1)
    }

    /** An option is one of a group in which one is selected: the chosen one says that it is, the others that not. */
    @Test
    fun an_option_is_a_radio_button_and_the_chosen_one_is_selected() = runComposeUiTest {
        setContent { TestTheme { OnThePage { CountrySelect(selected = "gb") } } }
        onNodeWithTag(SELECT).performClick()
        listOf(TURKIYE, KINGDOM, JAPAN, GERMANY).forEach { tag ->
            onNodeWithTag(tag).assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
        }
        onNodeWithTag(KINGDOM).assertIsSelected()
        onNodeWithTag(TURKIYE).assertIsNotSelected()
        assertEquals(listOf("United Kingdom"), said(KINGDOM))
        // The tick is a picture of what "selected" says: the row has no description of its own.
        onNodeWithTag(KINGDOM).assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))
    }

    /**
     * A select with a key of its own is the place its options are named in. Without one an option is named by its own
     * key alone, and an option without a key by its place in the list.
     */
    @Test
    fun an_option_is_named_inside_its_select_s_tag() = runComposeUiTest {
        var keyed by mutableStateOf(true)
        val options = COUNTRIES + SelectOption(value = "fr", label = "France")
        setContent {
            TestTheme { OnThePage { CountrySelect(options = options, tagKey = if (keyed) "country" else null) } }
        }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag("Select_country.SelectOption_tr").assertExists()
        onNodeWithTag("Select_country.SelectOption_4").assertExists()
        pressAsTheWindowDoes(LIST, KeyEvent.KEYCODE_ESCAPE)

        keyed = false
        waitForIdle()
        onNodeWithText("Choose a country", useUnmergedTree = true).performClick()
        onNodeWithTag("SelectOption_tr").assertExists()
        onNodeWithTag("Select_country.SelectOption_tr").assertDoesNotExist()
    }

    /**
     * The select reports that its list opened and that an option was chosen, by the option's key and never by its
     * label, and the choice is felt. A list that is closed without a choice, and an option that cannot be chosen,
     * report nothing.
     */
    @Test
    fun opening_and_choosing_are_reported_and_a_choice_is_felt() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val haptics = RecordingHaptics()
        setContent {
            TestTheme(analytics = analytics, haptics = haptics) { OnThePage { CountrySelect() } }
        }
        assertEquals(emptyList(), analytics.events)

        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(JAPAN).performTouchInput { click() }
        pressAsTheWindowDoes(LIST, KeyEvent.KEYCODE_ESCAPE)
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(GERMANY).performClick()
        assertEquals(
            listOf(
                Told("Select", "open", SELECT, emptyMap()),
                Told("Select", "open", SELECT, emptyMap()),
                Told("Select", "select", SELECT, mapOf("option" to "de"))
            ),
            analytics.events.map { Told(it.component, it.action, it.testTag, it.props) }
        )
        assertEquals(listOf(HapticType.Selection), haptics.played)
    }

    /** An option with no key is reported by its place in the list. */
    @Test
    fun an_option_with_no_key_is_reported_by_its_place() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val options = listOf(SelectOption(value = 1, label = "One"), SelectOption(value = 2, label = "Two"))
        setContent {
            TestTheme(analytics = analytics) {
                OnThePage { PantrixSelect(options = options, selected = null, onSelect = {}, tagKey = "country") }
            }
        }
        onNodeWithTag(SELECT).performClick()
        onNodeWithText("Two").performClick()
        assertEquals(mapOf("option" to "1"), analytics.events.last().props)
    }

    /** The select asks as its caller says now, and not as it said when the list opened. */
    @Test
    fun a_choice_is_asked_of_the_caller_as_it_is_now() = runComposeUiTest {
        val asked = mutableListOf<String>()
        var later by mutableStateOf(false)
        setContent {
            TestTheme {
                OnThePage {
                    CountrySelect(onSelect = if (later) ({ asked += "later $it" }) else ({ asked += "first $it" }))
                }
            }
        }
        onNodeWithTag(SELECT).performClick()
        later = true
        waitForIdle()
        onNodeWithTag(GERMANY).performClick()
        assertEquals(listOf("later de"), asked)
    }

    /** A pointer over an option fills its row faintly, and the row it has left is as it was. */
    @Test
    fun an_option_under_a_pointer_is_told_from_the_others() = runComposeUiTest {
        setContent { ColorPage { CountrySelect(style = SelectStyle(elevation = 0.dp)) } }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        val before = drawnAs(GERMANY)
        onNodeWithTag(GERMANY).performMouseInput { moveTo(center) }
        waitForIdle()
        val x = before.width - PROBE_FROM_THE_END
        val y = before.height / 2
        assertTrue(drawnAs(GERMANY)[x, y] != before[x, y], "an option under a pointer looks as it did")

        onNodeWithTag(TURKIYE).performMouseInput { moveTo(center) }
        waitForIdle()
        assertEquals(before[x, y], drawnAs(GERMANY)[x, y], "an option the pointer has left is still filled")
    }

    /**
     * A list whose field is thrown away while the window is measured goes with it in the next composition: its layer
     * is composed at the root.
     */
    @Test
    fun a_list_whose_field_is_thrown_away_while_the_window_is_measured_goes_with_it() = runComposeUiTest {
        var width by mutableStateOf(600.dp)
        setContent { TestTheme { WhileItHasRoom(width) { CountrySelect() } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(LIST).assertExists()

        width = 400.dp
        waitForIdle()
        onNodeWithText(NO_ROOM_FOR_IT).assertExists()
        onNodeWithTag(LIST).assertDoesNotExist()
    }

    /** The field's bounds: with no label and no help it is the box alone. */
    private fun ComposeUiTest.field(): Rect = onNodeWithTag(SELECT).fetchSemanticsNode().boundsOnTheScreen

    private fun ComposeUiTest.list(): Rect = onNodeWithTag(LIST).fetchSemanticsNode().boundsOnTheScreen

    /** The page, which fills the window. */
    private fun ComposeUiTest.page(): Rect = onNodeWithTag(PAGE).fetchSemanticsNode().boundsOnTheScreen

    private fun ComposeUiTest.row(tag: String): Rect = onNodeWithTag(tag).fetchSemanticsNode().boundsOnTheScreen

    /** Where [text] is drawn in the window. */
    private fun ComposeUiTest.shown(text: String): Rect =
        onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsOnTheScreen

    /** What the node tagged [tag] says: its texts, in the order a screen reader is told them. */
    private fun ComposeUiTest.said(tag: String): List<String> =
        onNodeWithTag(tag).fetchSemanticsNode().config[SemanticsProperties.Text].map { it.text }

    private fun ComposeUiTest.dp(value: Int): Float = with(density) { value.dp.toPx() }

    /** Opens the list as a keyboard does: the field takes the focus, and [key] is pressed on it. */
    private fun ComposeUiTest.openByKeyboard(key: Key = Key.Enter) {
        leaveTouchModeAsAKeyDoes()
        onNodeWithTag(SELECT).requestFocus()
        onNodeWithTag(SELECT).performKeyInput { pressKey(key) }
        waitForIdle()
    }

    /** Presses [key] in the list: it goes to whatever has the focus there. */
    private fun ComposeUiTest.press(key: Key) {
        onNodeWithTag(LIST).performKeyInput { pressKey(key) }
        waitForIdle()
    }

    // What a select's list is on Android: a popup window of its own, under its box and as wide as it, which back
    // and Escape close, which a press outside closes, and whose options' test tags are shown to automation. On a
    // phone's screen, 400 by 800dp at a pixel to a dp.

    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun its_window_hangs_under_the_box_and_is_as_wide_as_it() = runComposeUiTest {
        setContent { Themed { OnAPhone { OwnCountrySelect() } } }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        val box = bounds(SELECT)
        assertEquals(IntOffset(box.left.toInt(), box.bottom.toInt() + GAP), listsWindow().attributes())
        assertEquals(box.width, bounds(LIST).width)
    }

    /**
     * A list too tall for the room under its box and for the room above it stays beside the box, in the taller of the
     * two rooms: its window starts under the box and ends at the margin from the screen's edge.
     */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun a_list_too_tall_for_either_side_is_as_tall_as_the_room_under_its_box() = runComposeUiTest {
        val tall = SelectStyle(maxHeight = 700.dp)
        setContent { Themed { OnAPhone { OwnCountrySelect(options = MANY, style = tall) } } }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        val box = bounds(SELECT)
        assertEquals(IntOffset(box.left.toInt(), box.bottom.toInt() + GAP), listsWindow().attributes())
        assertEquals(SCREEN_HEIGHT - MARGIN - GAP - box.bottom, bounds(LIST).height)
    }

    /**
     * Above its box, where there is no room for three rows under it, a searched list has its field at its bottom
     * edge, next to the box, and its rows over the field: the window tells the list where it stands.
     */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun above_its_box_a_searched_list_has_its_field_next_to_the_box() = runComposeUiTest {
        setContent { Themed { OnAPhone(y = LOW) { OwnCountrySelect(searchable = true) } } }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        val box = bounds(SELECT)
        val list = bounds(LIST)
        assertEquals(box.top.toInt() - GAP - list.height.toInt(), listsWindow().attributes().y)
        assertEquals(list.bottom - HAIRLINE_PX, bounds(SEARCH).bottom)
        assertEquals(true, bounds(TURKIYE).bottom <= bounds(SEARCH).top)
    }

    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun a_press_on_an_option_chooses_it_and_the_window_is_gone() = runComposeUiTest {
        val told = mutableListOf<String>()
        setContent { Themed { OnAPhone { OwnCountrySelect(told = told) } } }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        onNodeWithTag(GERMANY).performClick()
        waitForIdle()
        assertEquals(listOf("de"), told)
        onNode(isPopup()).assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun a_press_on_an_option_of_a_multi_select_ticks_it_and_the_window_stays() = runComposeUiTest {
        setContent { Themed { OnAPhone { CountriesSelect() } } }
        onNodeWithTag(MULTI).performClick()
        waitForIdle()
        onNodeWithTag(MULTI_GERMANY).assertIsOff()
        onNodeWithTag(MULTI_GERMANY).performClick()
        waitForIdle()
        onNodeWithTag(MULTI_GERMANY).assertIsOn()
        onNode(isPopup()).assertExists()
    }

    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun back_closes_the_list_and_so_does_escape_and_neither_chooses() = runComposeUiTest {
        val told = mutableListOf<String>()
        setContent { Themed { OnAPhone { OwnCountrySelect(told = told) } } }
        listOf(KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_ESCAPE).forEach { key ->
            onNodeWithTag(SELECT).performClick()
            waitForIdle()
            runOnUiThread { listsWindow().press(key) }
            waitForIdle()
            onNode(isPopup()).assertDoesNotExist()
        }
        assertEquals(emptyList<String>(), told)
    }

    /** The platform tells a window that takes the keyboard of a press outside it, and gives the press to no one. */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun a_press_outside_closes_the_list() = runComposeUiTest {
        setContent { Themed { OnAPhone { OwnCountrySelect() } } }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        runOnUiThread { listsWindow().pressOutside() }
        waitForIdle()
        onNode(isPopup()).assertDoesNotExist()
    }

    /**
     * A window is in touch mode until a key says otherwise, so a list that a press opened shows the focus on no
     * option. A key of the pad that its window is handed moves on from the chosen option, over one that cannot be
     * chosen, and round from the last to the first.
     */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun the_pad_walks_the_options_from_the_chosen_one_and_goes_round() = runComposeUiTest {
        setContent { Themed { OnAPhone { OwnCountrySelect(selected = "gb") } } }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        onNodeWithTag(KINGDOM).assertIsNotFocused()

        runOnUiThread { listsWindow().press(KeyEvent.KEYCODE_DPAD_DOWN) }
        waitForIdle()
        onNodeWithTag(GERMANY).assertIsFocused()
        runOnUiThread { listsWindow().press(KeyEvent.KEYCODE_DPAD_DOWN) }
        waitForIdle()
        onNodeWithTag(TURKIYE).assertIsFocused()
        runOnUiThread { listsWindow().press(KeyEvent.KEYCODE_DPAD_UP) }
        waitForIdle()
        onNodeWithTag(GERMANY).assertIsFocused()
    }

    /**
     * What is typed in the search field narrows the options in the list's window. That the field waits for a tap on
     * a phone, and raises no keyboard as its list opens, is what a device shows: this runner gives the focus to a
     * window's first field by itself.
     */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun what_is_typed_in_the_search_field_narrows_the_options() = runComposeUiTest {
        setContent { Themed { OnAPhone { OwnCountrySelect(searchable = true) } } }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        onNodeWithTag(SEARCH).performTextInput("ger")
        waitForIdle()
        onNodeWithTag(GERMANY).assertExists()
        onNodeWithTag(TURKIYE).assertDoesNotExist()
    }

    /**
     * The theme marks the root of the app's window so that UI Automator sees the test tags as resource ids. A list
     * is another window: the tags of its options are seen because the list's layer marks its own root.
     */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun the_tags_of_its_options_are_shown_to_automation() = runComposeUiTest {
        setContent { Themed { OnAPhone { OwnCountrySelect() } } }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        onAllNodes(SHOWS_TAGS_TO_AUTOMATION and hasAnyAncestor(isPopup()), useUnmergedTree = true).assertCountEquals(1)
        onNodeWithTag(TURKIYE).assertExists()
        onNodeWithTag(GERMANY).assertExists()
    }

    /** The node tagged [tag] in its own window: the box in the app's, the list and its options in the list's. */
    private fun ComposeUiTest.bounds(tag: String): Rect = onNodeWithTag(tag).fetchSemanticsNode().boundsInWindow

    /** The list's own window: the view Android's window manager was handed, which holds what the list draws. */
    private fun ComposeUiTest.listsWindow(): View {
        val root = onNode(isPopup()).fetchSemanticsNode().root as ViewRootForTest
        return root.view.parent as View
    }

    /** Where the window manager was told to put the window, from the corner of the app's window. */
    private fun View.attributes(): IntOffset {
        val params = layoutParams as WindowManager.LayoutParams
        return IntOffset(params.x, params.y)
    }

    private fun View.press(keyCode: Int) {
        dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
    }

    private fun View.pressOutside() {
        val outside = MotionEvent.obtain(0L, 0L, MotionEvent.ACTION_OUTSIDE, 0f, 0f, 0)
        onTouchEvent(outside)
        outside.recycle()
    }
}

/** The window as a page, with [content] placed [at] a point of it: a field with room around it on every side. */
@Composable
private fun OnThePage(
    at: DpOffset = DpOffset(300.dp, 200.dp),
    content: @Composable () -> Unit
) {
    Box(Modifier.fillMaxSize().testTag(PAGE)) {
        Box(Modifier.offset(at.x, at.y)) { content() }
    }
}

/** The select under test: four countries, one of which cannot be chosen. */
@SuppressLint("ModifierParameter") // The helper's own modifier, given by name where a test needs it.
@Composable
private fun CountrySelect(
    selected: String? = null,
    onSelect: (String) -> Unit = {},
    options: List<SelectOption<String>> = COUNTRIES,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String? = "Country",
    supportingText: String? = null,
    error: Boolean = false,
    style: SelectStyle? = null,
    fieldStyle: TextFieldStyle? = null,
    colors: SelectColors? = null,
    tagKey: String? = "country"
) {
    PantrixSelect(
        options = options,
        selected = selected,
        onSelect = onSelect,
        modifier = modifier,
        enabled = enabled,
        label = label,
        placeholder = "Choose a country",
        supportingText = supportingText,
        error = error,
        style = style,
        fieldStyle = fieldStyle,
        colors = colors,
        tagKey = tagKey
    )
}

/**
 * Puts the window in touch mode, as it is after a press of a finger or a mouse: a list that opens then gives no
 * option the focus. A test scene starts in keyboard mode.
 */
@Composable
private fun InTouchMode() {
    val inputModeManager = LocalInputModeManager.current
    SideEffect { inputModeManager.requestInputMode(InputMode.Touch) }
}

private val COUNTRIES = listOf(
    SelectOption(value = "tr", label = "Türkiye", tagKey = "tr"),
    SelectOption(value = "gb", label = "United Kingdom", tagKey = "gb"),
    SelectOption(value = "jp", label = "Japan", enabled = false, tagKey = "jp"),
    SelectOption(value = "de", label = "Germany", tagKey = "de")
)

/** More options than a list shows at once, keyed by their numbers. */
private val MANY = List(size = 40) { number ->
    SelectOption(value = "n$number", label = "Option $number", tagKey = "n$number")
}

private fun numbered(number: Int): String = "$SELECT.SelectOption_n$number"

/** An option so far down the list that a list at its top does not show it. */
private const val FAR = 30

private const val HELP = "Where your card was issued"
private const val LONG_LABEL = "The United Kingdom of Great Britain and Northern Ireland, and its dependencies overseas"

/** Android's presets, the platform the tests' theme is on: the list's, and the step the help stands under the box. */
private const val ANDROID_GAP = 4
private const val ANDROID_MARGIN = 8
private const val ANDROID_MAX_HEIGHT = 320
private const val ANDROID_VERTICAL_PADDING = 8
private const val ANDROID_ROW = 48
private const val ANDROID_PADDING = 14
private const val HELP_GAP = 4

/** The hairline around the panel, which the rows stand inside. */
private const val HAIRLINE = 1

/** How far from a row's end its fill is read: clear of what is written in it. */
private const val PROBE_FROM_THE_END = 12

/** A reader's larger type: a label three times as large is taller than any platform's row. */
private const val LARGE_TYPE = 3f

/** A field high in the window, so that a list as tall as it may be has room under it. */
private val NEAR_THE_TOP = DpOffset(300.dp, 20.dp)

/** A field with too little room under it for its list. */
private val LOW_IN_THE_WINDOW = DpOffset(300.dp, 640.dp)

/** A field with more room under it than above it, and one with more above it: no side has room for [TALL]. */
private val ABOVE_THE_MIDDLE = DpOffset(300.dp, 302.dp)
private val BELOW_THE_MIDDLE = DpOffset(300.dp, 420.dp)

/** A list that may be taller than the window has room for on either side of a field in the middle of it. */
private val TALL = SelectStyle(maxHeight = 600.dp)

private const val PAGE = "page"
private const val SELECT = "Select_country"
private const val LIST = "SelectList_country"
private const val TURKIYE = "$SELECT.SelectOption_tr"
private const val KINGDOM = "$SELECT.SelectOption_gb"
private const val JAPAN = "$SELECT.SelectOption_jp"
private const val GERMANY = "$SELECT.SelectOption_de"

/** Pantrix's light theme with motion off, so that the list is there at once. */
@Composable
private fun Themed(content: @Composable () -> Unit) {
    PantrixTheme(
        darkTheme = false,
        motion = PantrixMotion(reduceMotion = true),
        content = content
    )
}

/** The window as a page, with [content] placed [y] dp down it: by itself, where it has room for a list under it. */
@Composable
private fun OnAPhone(
    y: Int = 200,
    content: @Composable () -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.offset(x = 40.dp, y = y.dp)) { content() }
    }
}

/** A select of four countries, one of which cannot be chosen, that holds its own choice and adds it to [told]. */
@Composable
private fun OwnCountrySelect(
    selected: String? = null,
    options: List<SelectOption<String>> = COUNTRIES,
    searchable: Boolean = false,
    style: SelectStyle? = null,
    told: MutableList<String>? = null
) {
    var chosen by remember { mutableStateOf(selected) }
    PantrixSelect(
        options = options,
        selected = chosen,
        onSelect = {
            chosen = it
            told?.add(it)
        },
        searchable = searchable,
        style = style,
        contentDescription = "Country",
        tagKey = "country"
    )
}

/** A multi select of the same countries, which holds its own set. */
@Composable
private fun CountriesSelect() {
    var chosen by remember { mutableStateOf(emptySet<String>()) }
    PantrixMultiSelect(
        options = COUNTRIES,
        selected = chosen,
        onSelectionChange = { chosen = it },
        contentDescription = "Countries",
        tagKey = "country"
    )
}

/** A node that shows the test tags under it to Android's automation, as resource ids. */
@OptIn(ExperimentalComposeUiApi::class)
private val SHOWS_TAGS_TO_AUTOMATION =
    SemanticsMatcher.expectValue(SemanticsPropertiesAndroid.TestTagsAsResourceId, true)

private const val SEARCH = "SelectSearch_country"

private const val MULTI = "MultiSelect_country"

private const val MULTI_GERMANY = "$MULTI.MultiSelectOption_de"

/** Android's presets, in dp and so in the test's pixels, and the screen's height. */
private const val GAP = 4

private const val MARGIN = 8

private const val SCREEN_HEIGHT = 800f

/** The hairline around a list's panel, which its field stands inside. */
private const val HAIRLINE_PX = 1f

/** So far down the screen that a box there has no room for three rows under it. */
private const val LOW = 660
