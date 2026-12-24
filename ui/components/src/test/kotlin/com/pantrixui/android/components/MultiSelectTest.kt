package com.pantrixui.android.components

import android.annotation.SuppressLint
import android.view.KeyEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.FormState
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.overlay.multiselect.PantrixMultiSelect
import com.pantrixui.android.components.overlay.select.SelectColors
import com.pantrixui.android.components.overlay.select.SelectOption
import com.pantrixui.android.components.overlay.select.SelectStyle
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.RecordingHaptics
import com.pantrixui.android.testing.leaveTouchModeAsAKeyDoes
import com.pantrixui.android.testing.pressAsTheWindowDoes
import com.pantrixui.android.testing.pressOutsideThePopup
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A multi select: several choices out of a list that a text field's box opens under itself. It is a select's engine
 * with another kind of row, so here is what differs: every option is a check box, a press ticks it or clears it and
 * the list stays open, the caller is asked for the whole new set, and the box shows what is ticked.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class MultiSelectTest {
    /** A press ticks an option: the caller is asked for the set with its value in, and the list stays for the next. */
    @Test
    fun a_press_ticks_an_option_and_the_list_stays_open() = runComposeUiTest {
        val asked = mutableListOf<Set<String>>()
        setContent {
            TestTheme { OnThePage { ProjectSelect(selected = setOf("android"), onChange = { asked += it }) } }
        }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(UIKIT).performClick()
        assertEquals(listOf(setOf("android", "uikit")), asked)
        onNodeWithTag(LIST).assertIsDisplayed()
    }

    @Test
    fun a_press_on_a_ticked_option_clears_it() = runComposeUiTest {
        val asked = mutableListOf<Set<String>>()
        setContent {
            TestTheme { OnThePage { ProjectSelect(selected = setOf("android", "uikit"), onChange = { asked += it }) } }
        }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(ANDROID).performClick()
        assertEquals(listOf(setOf("uikit")), asked)
        onNodeWithTag(LIST).assertExists()
    }

    /** What is ticked is the caller's: several presses each ask from the set the control was last given. */
    @Test
    fun the_set_is_the_caller_s_and_grows_as_it_is_handed_back() = runComposeUiTest {
        var chosen by mutableStateOf(emptySet<String>())
        setContent { TestTheme { OnThePage { ProjectSelect(selected = chosen, onChange = { chosen = it }) } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(SWIFTUI).performClick()
        onNodeWithTag(COMPOSE).performClick()
        onNodeWithTag(SWIFTUI).performClick()
        onNodeWithTag(ANDROID).performClick()
        assertEquals(setOf("compose", "android"), chosen)
        onNodeWithTag(COMPOSE).assertIsOn()
        onNodeWithTag(SWIFTUI).assertIsOff()
    }

    /** A value that no option has is ticked nowhere, and is still in the set the caller is asked for. */
    @Test
    fun a_value_no_option_has_stays_in_the_set() = runComposeUiTest {
        val asked = mutableListOf<Set<String>>()
        setContent { TestTheme { OnThePage { ProjectSelect(selected = setOf("gone"), onChange = { asked += it }) } } }
        onNodeWithText(PLACEHOLDER, useUnmergedTree = true).assertExists()
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(ANDROID).performClick()
        assertEquals(listOf(setOf("gone", "android")), asked)
    }

    @Test
    fun escape_and_a_press_outside_close_the_list() = runComposeUiTest {
        setContent { TestTheme { OnThePage { ProjectSelect() } } }
        onNodeWithTag(SELECT).performClick()
        pressAsTheWindowDoes(LIST, KeyEvent.KEYCODE_ESCAPE)
        onNodeWithTag(LIST).assertDoesNotExist()

        onNodeWithTag(SELECT).performClick()
        pressOutsideThePopup()
        onNodeWithTag(LIST).assertDoesNotExist()
    }

    @Test
    fun an_option_that_cannot_be_chosen_is_not_ticked_by_a_press() = runComposeUiTest {
        val asked = mutableListOf<Set<String>>()
        val options = PROJECTS.map { if (it.value == "uikit") it.disabled() else it }
        setContent { TestTheme { OnThePage { ProjectSelect(options = options, onChange = { asked += it }) } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(UIKIT).assertIsNotEnabled()
        onNodeWithTag(UIKIT).performTouchInput { click() }
        assertEquals(emptyList(), asked)
    }

    // What the box shows.

    /** The box shows what is ticked: the labels in the options' own order, whichever was ticked first. */
    @Test
    fun the_box_shows_the_ticked_labels_in_the_options_order() = runComposeUiTest {
        setContent { TestTheme { OnThePage { ProjectSelect(selected = linkedSetOf("swiftui", "compose")) } } }
        onNodeWithText("Rorty Compose Android, Rorty SwiftUI iOS", useUnmergedTree = true).assertExists()
        onNodeWithText(PLACEHOLDER, useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun the_box_shows_its_placeholder_while_nothing_is_ticked() = runComposeUiTest {
        setContent { TestTheme { OnThePage { ProjectSelect() } } }
        onNodeWithText(PLACEHOLDER, useUnmergedTree = true).assertExists()
    }

    /**
     * A caller's own words take the labels' place while something is ticked. With nothing ticked they are not shown:
     * the placeholder is what an empty box says.
     */
    @Test
    fun a_caller_s_summary_stands_for_the_labels_only_while_something_is_ticked() = runComposeUiTest {
        var chosen by mutableStateOf(setOf("compose", "android"))
        setContent {
            TestTheme { OnThePage { ProjectSelect(selected = chosen, valueText = "${chosen.size} projects") } }
        }
        onNodeWithText("2 projects", useUnmergedTree = true).assertExists()
        onNodeWithText("Rorty Compose Android, Rorty Android", useUnmergedTree = true).assertDoesNotExist()

        chosen = emptySet()
        waitForIdle()
        onNodeWithText("0 projects", useUnmergedTree = true).assertDoesNotExist()
        onNodeWithText(PLACEHOLDER, useUnmergedTree = true).assertExists()
    }

    /** Labels too long for a box that is given its width are cut at one line: the box is no taller for them. */
    @Test
    fun ticked_labels_too_long_for_the_box_are_cut_at_one_line() = runComposeUiTest {
        val all = PROJECTS.map { it.value }.toSet()
        setContent { TestTheme { OnThePage { ProjectSelect(selected = all, modifier = Modifier.width(300.dp)) } } }
        assertEquals(dp(value = 300), bounds(SELECT).width)
        val text = PROJECTS.joinToString(", ") { it.label }
        val layout = onNodeWithText(text, useUnmergedTree = true).textLayout()
        assertEquals(1, layout.lineCount)
        assertTrue(layout.getLineEnd(lineIndex = 0, visibleEnd = true) < text.length, "the labels are not cut")
    }

    // The rows.

    /** Every option is a check box that says whether it is ticked, named by its label alone. */
    @Test
    fun every_option_is_a_check_box_that_says_whether_it_is_ticked() = runComposeUiTest {
        setContent { TestTheme { OnThePage { ProjectSelect(selected = setOf("android")) } } }
        onNodeWithTag(SELECT).performClick()
        listOf(COMPOSE, ANDROID, SWIFTUI, UIKIT).forEach { tag ->
            onNodeWithTag(tag).assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox))
        }
        onNodeWithTag(ANDROID).assertIsOn()
        onNodeWithTag(COMPOSE).assertIsOff()
        val said = onNodeWithTag(ANDROID).fetchSemanticsNode().config[SemanticsProperties.Text].map { it.text }
        assertEquals(listOf("Rorty Android"), said)
        // A list of several is no group of which one is selected.
        onNodeWithTag(ANDROID).assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Selected))
    }

    /** A row starts with its check box, then its icon, then its label, the style's gap between them. */
    @Test
    fun a_row_is_a_check_box_an_icon_and_a_label() = runComposeUiTest {
        val own = SelectStyle(iconSize = IconSizeSpec.Fixed(30.dp), iconGap = 6.dp)
        setContent { TestTheme { OnThePage { ProjectSelect(style = own) } } }
        onNodeWithTag(SELECT).performClick()
        val start = bounds(LIST).left + dp(ANDROID_PADDING)
        val label = onNodeWithText("Rorty Android", useUnmergedTree = true).fetchSemanticsNode().boundsOnTheScreen
        assertEquals(start + dp(ANDROID_CHECK_BOX) + dp(value = 6) + dp(value = 30) + dp(value = 6), label.left)
    }

    /**
     * A ticked option's box is filled in the theme's primary colour, and one that is not ticked has no fill. No row
     * is filled: a list of several marks its choices by their boxes.
     */
    @Test
    fun a_ticked_option_is_marked_by_its_box_and_not_by_its_row() = runComposeUiTest {
        val own = SelectColors(selectedContainer = OWN_PURPLE, selectedContent = OWN_AMBER)
        setContent {
            ColorPage {
                ProjectSelect(
                    selected = setOf("compose"),
                    valueText = "One project",
                    style = SelectStyle(elevation = 0.dp),
                    colors = own
                )
            }
        }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        val ticked = drawnAs(COMPOSE)
        assertTrue(ticked.shows(LIGHT_THEME.primary.color), "the ticked option's box is not filled")
        assertFalse(ticked.shows(OWN_PURPLE), "a ticked row is filled as a select's chosen row is")
        assertEquals(LIGHT_THEME.textPrimary, inkOf("Rorty Compose Android"))
        assertFalse(drawnAs(ANDROID).shows(LIGHT_THEME.primary.color), "an option that is not ticked has a filled box")
    }

    /**
     * The box of an option that cannot be ticked is drawn as a check box that cannot be, and not as the boxes of the
     * options beside it. Once the option can be ticked, its box is drawn as theirs are.
     */
    @Test
    fun the_box_of_an_option_that_cannot_be_ticked_is_drawn_as_one_that_cannot() = runComposeUiTest {
        val oneCannot = PROJECTS.mapIndexed { place, option -> if (place == 1) option.disabled() else option }
        var options by mutableStateOf(oneCannot)
        setContent { ColorPage { ProjectSelect(options = options, style = SelectStyle(elevation = 0.dp)) } }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        // The third row, and not the first: the press that opened the list is still over that one, and a row under
        // a pointer has a fill of its own.
        val canBeTicked = boxOf(SWIFTUI)
        assertTrue(boxOf(ANDROID) != canBeTicked, "the box of an option that cannot be ticked is drawn as the others")

        options = PROJECTS
        waitForIdle()
        assertEquals(canBeTicked, boxOf(ANDROID), "the box of an option that can be ticked again")
    }

    // The keyboard.

    /** Opened by the keyboard the list starts on the first ticked option, in the options' order. */
    @Test
    fun opened_by_the_keyboard_the_focus_is_on_the_first_ticked_option() = runComposeUiTest {
        setContent { TestTheme { OnThePage { ProjectSelect(selected = linkedSetOf("uikit", "android")) } } }
        openByKeyboard()
        onNodeWithTag(ANDROID).assertIsFocused()
    }

    /** The space bar and Enter tick and clear the option with the focus, which stays where it is for the next. */
    @Test
    fun the_space_bar_ticks_the_option_with_the_focus_and_the_focus_stays() = runComposeUiTest {
        var chosen by mutableStateOf(emptySet<String>())
        setContent { TestTheme { OnThePage { ProjectSelect(selected = chosen, onChange = { chosen = it }) } } }
        openByKeyboard()
        onNodeWithTag(COMPOSE).assertIsFocused()
        press(Key.Spacebar)
        press(Key.DirectionDown)
        press(Key.Enter)
        assertEquals(setOf("compose", "android"), chosen)
        onNodeWithTag(ANDROID).assertIsFocused()
        onNodeWithTag(LIST).assertExists()

        press(Key.Spacebar)
        assertEquals(setOf("compose"), chosen)
        press(Key.Escape)
        onNodeWithTag(LIST).assertDoesNotExist()
        onNodeWithTag(SELECT).assertIsFocused()
    }

    /** In a list that is searched the keyboard's action ticks the marked option, and the search stays for the next. */
    @Test
    fun in_a_searched_list_the_keyboard_s_action_ticks_the_marked_option() = runComposeUiTest {
        var chosen by mutableStateOf(emptySet<String>())
        setContent {
            TestTheme { OnThePage { ProjectSelect(selected = chosen, onChange = { chosen = it }, searchable = true) } }
        }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(SEARCH).performTextInput("ios")
        waitForIdle()
        onNodeWithTag(SEARCH).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        assertEquals(setOf("swiftui"), chosen)
        onNodeWithTag(LIST).assertExists()
        onNodeWithTag(COMPOSE).assertDoesNotExist()

        onNodeWithTag(SEARCH).performKeyInput { pressKey(Key.DirectionDown) }
        onNodeWithTag(SEARCH).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        assertEquals(setOf("swiftui", "uikit"), chosen)
    }

    // What automation and the app's reports are told.

    @Test
    fun the_control_its_list_and_its_options_are_tagged_by_its_own_name() = runComposeUiTest {
        setContent { TestTheme { OnThePage { ProjectSelect(searchable = true) } } }
        onNodeWithTag("MultiSelect_projects").performClick()
        onNodeWithTag("MultiSelectList_projects").assertExists()
        onNodeWithTag("MultiSelectSearch_projects").assertExists()
        onNodeWithTag("MultiSelect_projects.MultiSelectOption_android").assertExists()
        onNodeWithTag("Select_projects.SelectOption_android").assertDoesNotExist()
    }

    /**
     * It reports that its list opened, and each tick and each clearing by the option's key with what the option
     * became. A tick is felt as a box that is ticked, and a clearing as one that is cleared.
     */
    @Test
    fun opening_ticking_and_clearing_are_reported_and_felt() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val haptics = RecordingHaptics()
        var chosen by mutableStateOf(setOf("android"))
        setContent {
            TestTheme(analytics = analytics, haptics = haptics) {
                OnThePage { ProjectSelect(selected = chosen, onChange = { chosen = it }) }
            }
        }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(UIKIT).performClick()
        onNodeWithTag(ANDROID).performClick()
        assertEquals(
            listOf(
                Told("MultiSelect", "open", SELECT, emptyMap()),
                Told("MultiSelect", "toggle", SELECT, mapOf("option" to "uikit", "selected" to "true")),
                Told("MultiSelect", "toggle", SELECT, mapOf("option" to "android", "selected" to "false"))
            ),
            analytics.events.map { Told(it.component, it.action, it.testTag, it.props) }
        )
        assertEquals(listOf(HapticType.ToggleOn, HapticType.ToggleOff), haptics.played)
    }

    // Bound to a form's field.

    /**
     * A field's set is what is ticked, a tick changes the field and marks it touched, and the field's error takes the
     * help's place. The field's id is the control's key.
     */
    @Test
    fun bound_to_a_field_a_tick_changes_it_and_its_error_is_shown() = runComposeUiTest {
        lateinit var field: FormField<Set<String>>
        setContent {
            TestTheme {
                val form = rememberFormState()
                field = form.projects()
                OnThePage { PantrixMultiSelect(field = field, options = PROJECTS, supportingText = "Any of them") }
            }
        }
        onNodeWithText("Any of them", useUnmergedTree = true).assertExists()
        assertFalse(field.touched)

        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(ANDROID).performClick()
        assertEquals(setOf("android"), field.value)
        assertTrue(field.touched)
        assertNull(field.error)

        onNodeWithTag(ANDROID).performClick()
        waitForIdle()
        assertEquals(emptySet(), field.value)
        assertEquals(REQUIRED, field.error)
        onNodeWithText(REQUIRED, useUnmergedTree = true).assertExists()
        onNodeWithText("Any of them", useUnmergedTree = true).assertDoesNotExist()
        onNodeWithTag(SELECT).assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, REQUIRED))
    }

    /** A form that is submitted with the field in error can send the focus to the control. */
    @Test
    fun a_form_can_send_the_focus_to_the_field_in_error() = runComposeUiTest {
        lateinit var form: FormState
        setKeyboardContent {
            TestTheme {
                form = rememberFormState()
                OnThePage { PantrixMultiSelect(field = form.projects(), options = PROJECTS) }
            }
        }
        runOnIdle {
            assertFalse(form.validateAll())
            assertTrue(form.focusFirstError())
        }
        waitForIdle()
        onNodeWithTag(SELECT).assertIsFocused()
    }

    /** A row that is ticked and then cleared is reported as each in its turn: by what it is now, not as it began. */
    @Test
    fun a_row_ticked_and_then_cleared_is_reported_as_each_in_its_turn() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var chosen by mutableStateOf(emptySet<String>())
        setContent {
            TestTheme(analytics = analytics) {
                OnThePage { ProjectSelect(selected = chosen, onChange = { chosen = it }) }
            }
        }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(UIKIT).performClick()
        waitForIdle()
        onNodeWithTag(UIKIT).performClick()
        assertEquals(
            listOf("true", "false"),
            analytics.events.filter { it.action == "toggle" }.map { it.props["selected"] }
        )
    }

    /** The rows of a list of several are no group of which one is selected: each is ticked by itself. */
    @Test
    fun a_list_of_several_is_no_group_of_which_one_is_selected() = runComposeUiTest {
        setContent { TestTheme { OnThePage { ProjectSelect() } } }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        onNodeWithTag(COMPOSE).assertExists()
        onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup)).assertCountEquals(0)
    }

    private fun ComposeUiTest.bounds(tag: String): Rect = onNodeWithTag(tag).fetchSemanticsNode().boundsOnTheScreen

    /** What the check box of the row tagged [tag] looks like on the colour page: its pixels, row by row. */
    private fun ComposeUiTest.boxOf(tag: String): List<Int> {
        val row = drawnAs(tag)
        return (0 until row.height).flatMap { y -> (BOX_START_PX until BOX_END_PX).map { x -> row[x, y].toArgb() } }
    }

    private fun ComposeUiTest.dp(value: Int): Float = with(density) { value.dp.toPx() }

    /** Opens the list as a keyboard does: the field takes the focus, and Enter is pressed on it. */
    private fun ComposeUiTest.openByKeyboard() {
        leaveTouchModeAsAKeyDoes()
        onNodeWithTag(SELECT).requestFocus()
        onNodeWithTag(SELECT).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
    }

    /** Presses [key] in the list: it goes to whatever has the focus there. */
    private fun ComposeUiTest.press(key: Key) {
        onNodeWithTag(LIST).performKeyInput { pressKey(key) }
        waitForIdle()
    }
}

/** The window as a page, with [content] placed at a point of it that has room for a list on every side. */
@Composable
private fun OnThePage(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().testTag(PAGE)) {
        Box(Modifier.offset(x = 300.dp, y = 200.dp)) { content() }
    }
}

/** The multi select under test: four projects, each with a folder before its name. */
@SuppressLint("ModifierParameter") // The helper's own modifier, given by name where a test needs it.
@Composable
private fun ProjectSelect(
    selected: Set<String> = emptySet(),
    onChange: (Set<String>) -> Unit = {},
    options: List<SelectOption<String>> = PROJECTS,
    modifier: Modifier = Modifier,
    valueText: String? = null,
    searchable: Boolean = false,
    style: SelectStyle? = null,
    colors: SelectColors? = null
) {
    PantrixMultiSelect(
        options = options,
        selected = selected,
        onSelectionChange = onChange,
        modifier = modifier,
        placeholder = PLACEHOLDER,
        valueText = valueText,
        searchable = searchable,
        style = style,
        colors = colors,
        contentDescription = "Projects",
        tagKey = "projects"
    )
}

/** A field of projects of which one at the least has to be ticked. */
@Composable
private fun FormState.projects(): FormField<Set<String>> =
    field("projects", initial = emptySet(), Rules.satisfies(REQUIRED) { it.isNotEmpty() })

private fun <T> SelectOption<T>.disabled(): SelectOption<T> =
    SelectOption(value = value, label = label, icon = icon, enabled = false, tagKey = tagKey)

private val PROJECTS = listOf(
    SelectOption(value = "compose", label = "Rorty Compose Android", icon = PantrixIcons.Folder, tagKey = "compose"),
    SelectOption(value = "android", label = "Rorty Android", icon = PantrixIcons.Folder, tagKey = "android"),
    SelectOption(value = "swiftui", label = "Rorty SwiftUI iOS", icon = PantrixIcons.Folder, tagKey = "swiftui"),
    SelectOption(value = "uikit", label = "Rorty UIKIT iOS", icon = PantrixIcons.Folder, tagKey = "uikit")
)

private const val PAGE = "page"
private const val SELECT = "MultiSelect_projects"
private const val LIST = "MultiSelectList_projects"
private const val SEARCH = "MultiSelectSearch_projects"
private const val COMPOSE = "$SELECT.MultiSelectOption_compose"
private const val ANDROID = "$SELECT.MultiSelectOption_android"
private const val SWIFTUI = "$SELECT.MultiSelectOption_swiftui"
private const val UIKIT = "$SELECT.MultiSelectOption_uikit"
private const val PLACEHOLDER = "All projects (4)"
private const val REQUIRED = "Choose a project"

/** Android's presets, the platform the tests' theme is on: the list's padding, and a check box's size. */
private const val ANDROID_PADDING = 14
private const val ANDROID_CHECK_BOX = 18

/**
 * Where a row's check box is in the row's picture on the colour page, at four pixels to a dp: after the padding, the
 * panel's hairline left out of it, and as wide as the box.
 */
private const val BOX_START_PX = (ANDROID_PADDING - 1) * 4
private const val BOX_END_PX = BOX_START_PX + ANDROID_CHECK_BOX * 4
