package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isNotFocused
import androidx.compose.ui.test.isNotSelected
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.FormState
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.elements.radiobutton.PantrixRadioGroup
import com.pantrixui.android.components.elements.radiobutton.RadioOption
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.typography.PantrixTypography
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.RecordingHaptics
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
 * A radio group is a choice of one: its options are radio buttons in one group, of which the selected one is the
 * group's one stop for Tab, and the arrow keys move the selection and the focus with it. It reports a choice once, by
 * the option's place, names itself by its label, says when it is in error, and bound to a form's field it takes the
 * field's value, error and name.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class RadioGroupTest {
    @Test
    fun the_options_are_radio_buttons_in_one_group_that_say_which_is_selected() = runComposeUiTest {
        setContent { TestTheme { Plans(initial = "pro") } }
        onNodeWithTag("RadioGroup_plan").assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup))
        PLANS.forEach { plan ->
            val option = onNodeWithTag("RadioGroup_$GROUP.RadioButton_${plan.tagKey}")
                .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
                .assertTextEquals(plan.label)
                .assert(if (plan.value == "pro") isSelected() else isNotSelected())
            // Straight under the group, which is how a screen reader counts them: "2 of 3".
            val parent = option.fetchSemanticsNode().parent?.config?.getOrNull(SemanticsProperties.TestTag)
            assertEquals("RadioGroup_plan", parent, "the group ${plan.label} is in")
        }
    }

    @Test
    fun a_press_selects_an_option_and_reports_its_place_once_and_never_its_label() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val haptics = RecordingHaptics()
        val chosen = mutableListOf<String>()
        setContent {
            TestTheme(analytics = analytics, haptics = haptics) {
                TestScope("Billing") { Plans(onSelect = { chosen += it }) }
            }
        }
        onNodeWithTag("Billing.RadioGroup_$GROUP.RadioButton_pro").performClick()
        onNodeWithTag("Billing.RadioGroup_$GROUP.RadioButton_pro").assertIsSelected()
        onNodeWithTag("Billing.RadioGroup_$GROUP.RadioButton_free").assertIsNotSelected()
        assertEquals(listOf("pro"), chosen)
        // Once, by the group: an option reports nothing of its own, so that a choice is not counted twice.
        assertEquals(
            listOf(
                PantrixUiEvent(
                    component = "RadioGroup",
                    action = "select",
                    testTag = "Billing.RadioGroup_plan",
                    screen = "Billing",
                    props = mapOf("index" to "1")
                )
            ),
            analytics.events
        )
        assertEquals(listOf(HapticType.Selection), haptics.played)
    }

    /** A group with a key names its options inside its own tag: the same options twice are told apart. */
    @Test
    fun two_groups_with_the_same_options_tag_their_options_apart() = runComposeUiTest {
        val chosen = mutableListOf<String>()
        setContent {
            TestTheme {
                Column {
                    PantrixRadioGroup(options = PLANS, selected = "free", onSelect = { chosen += it }, tagKey = GROUP)
                    PantrixRadioGroup(options = PLANS, selected = "team", onSelect = {}, tagKey = "upgrade")
                }
            }
        }
        onNodeWithTag("RadioGroup_plan.RadioButton_pro").performClick()
        assertEquals(listOf("pro"), chosen)
        onNodeWithTag("RadioGroup_upgrade.RadioButton_pro").assertIsNotSelected()
        onNodeWithTag("RadioGroup_upgrade.RadioButton_team").assertIsSelected()
    }

    /** The group only asks, as a radio button does: what a press on the selected option means is the app's to say. */
    @Test
    fun a_press_on_the_selected_option_asks_again_and_leaves_it_selected() = runComposeUiTest {
        val chosen = mutableListOf<String>()
        setContent { TestTheme { Plans(initial = "pro", onSelect = { chosen += it }) } }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_pro").performClick()
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_pro").assertIsSelected()
        assertEquals(listOf("pro"), chosen)
    }

    @Test
    fun an_option_without_a_key_is_tagged_by_its_place_in_the_group() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixRadioGroup(
                    options = listOf(RadioOption(1, "One"), RadioOption(2, "Two")),
                    selected = 2,
                    onSelect = {}
                )
            }
        }
        onNodeWithTag("RadioButton_0").assertIsNotSelected().assertTextEquals("One")
        onNodeWithTag("RadioButton_1").assertIsSelected().assertTextEquals("Two")
    }

    @Test
    fun an_option_that_is_disabled_cannot_be_selected_and_reports_nothing() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val haptics = RecordingHaptics()
        setContent {
            TestTheme(analytics = analytics, haptics = haptics) { Plans(disabled = setOf("team")) }
        }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_team").assertIsNotEnabled().performClick()
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_team").assertIsNotSelected()
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_free").assertIsSelected()
        assertTrue(
            analytics.events.isEmpty() && haptics.played.isEmpty(),
            "a disabled option reported ${analytics.events} and played ${haptics.played}"
        )
    }

    @Test
    fun a_group_that_is_disabled_disables_every_option() = runComposeUiTest {
        val chosen = mutableListOf<String>()
        setContent {
            TestTheme {
                PantrixRadioGroup(
                    options = PLANS,
                    selected = "free",
                    onSelect = { chosen += it },
                    enabled = false,
                    tagKey = GROUP
                )
            }
        }
        PLANS.forEach { plan ->
            onNodeWithTag("RadioGroup_$GROUP.RadioButton_${plan.tagKey}").assertIsNotEnabled().performClick()
        }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_free").assertIsSelected()
        assertTrue(chosen.isEmpty(), "a disabled group chose $chosen")
    }

    @Test
    fun a_value_that_is_no_option_s_selects_none() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    TestScope("Nothing") { Plans(initial = null) }
                    TestScope("Unknown") { Plans(initial = "enterprise") }
                }
            }
        }
        listOf("Nothing", "Unknown").forEach { scope ->
            PLANS.forEach { plan ->
                onNodeWithTag("$scope.RadioGroup_$GROUP.RadioButton_${plan.tagKey}").assertIsNotSelected()
            }
        }
    }

    /**
     * The arrows choose, and do not only move: an option a screen reader is on and has not chosen would be read out
     * as the one that is not selected, while the group still shows another.
     */
    @Test
    fun the_arrow_keys_select_the_next_and_the_previous_option_and_the_focus_goes_with_it() = runComposeUiTest {
        setKeyboardContent { TestTheme { Plans() } }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_free")
            .requestFocus()
            .performKeyInput { pressKey(Key.DirectionDown) }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_pro").assertIsSelected().assertIsFocused()
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_pro").performKeyInput { pressKey(Key.DirectionRight) }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_team").assertIsSelected().assertIsFocused()
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_team").performKeyInput { pressKey(Key.DirectionUp) }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_pro").assertIsSelected().assertIsFocused()
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_pro").performKeyInput { pressKey(Key.DirectionLeft) }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_free").assertIsSelected().assertIsFocused()
    }

    /** Left and right run with the reading direction. Up and down do not turn. */
    @Test
    fun right_to_left_the_left_arrow_moves_to_the_next_option() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Plans(orientation = Orientation.Horizontal)
                }
            }
        }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_free")
            .requestFocus()
            .performKeyInput { pressKey(Key.DirectionLeft) }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_pro").assertIsSelected().assertIsFocused()
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_pro").performKeyInput { pressKey(Key.DirectionRight) }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_free").assertIsSelected().assertIsFocused()
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_free").performKeyInput { pressKey(Key.DirectionDown) }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_pro").assertIsSelected().assertIsFocused()
    }

    @Test
    fun the_arrows_wrap_around_and_skip_an_option_that_is_disabled() = runComposeUiTest {
        setKeyboardContent { TestTheme { Plans(initial = "team", disabled = setOf("free")) } }
        // Past the last option to the first, which is disabled, and so on to the next.
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_team")
            .requestFocus()
            .performKeyInput { pressKey(Key.DirectionDown) }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_pro").assertIsSelected().assertIsFocused()
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_pro").performKeyInput { pressKey(Key.DirectionUp) }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_team").assertIsSelected().assertIsFocused()
    }

    @Test
    fun with_one_option_that_can_be_selected_the_arrows_stay_on_it_and_report_nothing() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val haptics = RecordingHaptics()
        setKeyboardContent {
            TestTheme(analytics = analytics, haptics = haptics) {
                Plans(initial = "pro", disabled = setOf("free", "team"))
            }
        }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_pro").requestFocus()
        listOf(Key.DirectionDown, Key.DirectionUp, Key.DirectionLeft, Key.DirectionRight).forEach { key ->
            onNodeWithTag("RadioGroup_$GROUP.RadioButton_pro").performKeyInput { pressKey(key) }
            onNodeWithTag("RadioGroup_$GROUP.RadioButton_pro").assertIsSelected().assertIsFocused()
        }
        assertTrue(
            analytics.events.isEmpty() && haptics.played.isEmpty(),
            "keys that chose nothing reported ${analytics.events}, played ${haptics.played}"
        )
    }

    /**
     * A group is one stop for Tab, on the option that is selected, as the radio group pattern of WAI-ARIA has it: Tab
     * goes on to what comes after the group, and the arrows are what move inside it. A stop on every option makes a
     * form with three groups of five a form of fifteen stops.
     */
    @Test
    fun tab_stops_once_in_a_group_on_the_selected_option() = runComposeUiTest {
        setKeyboardContent { TestTheme { BetweenButtons { Plans(initial = "pro") } } }
        onNodeWithTag("Button_before").requestFocus().performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_pro").assertIsFocused().performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag("Button_after").assertIsFocused().performKeyInput {
            withKeyDown(Key.ShiftLeft) { pressKey(Key.Tab) }
        }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_pro").assertIsFocused()
    }

    @Test
    fun with_nothing_selected_tab_stops_on_the_first_option_that_can_be_selected() = runComposeUiTest {
        setKeyboardContent { TestTheme { BetweenButtons { Plans(initial = null, disabled = setOf("free")) } } }
        onNodeWithTag("Button_before").requestFocus().performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_pro")
            .assertIsFocused()
            .assertIsNotSelected()
            .performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag("Button_after").assertIsFocused()
        // Space chooses the option the focus is on.
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_pro").requestFocus().performKeyInput { pressKey(Key.Spacebar) }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_pro").assertIsSelected().assertIsFocused()
    }

    /** A selected option that cannot hold the focus must not take the group's only stop with it. */
    @Test
    fun a_group_whose_selected_option_is_disabled_can_still_be_reached() = runComposeUiTest {
        setKeyboardContent { TestTheme { BetweenButtons { Plans(initial = "free", disabled = setOf("free")) } } }
        onNodeWithTag("Button_before").requestFocus().performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_pro").assertIsFocused().performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag("Button_after").assertIsFocused()
    }

    /**
     * A press on an option takes the focus to it where an option can take the focus: on a phone while a keyboard is
     * in use, as it is in this test. The option was not the group's stop
     * when it was pressed, and cannot take the focus by itself. The arrow keys then carry on from the option the
     * pointer chose, and not from wherever the focus was left.
     */
    @Test
    fun a_press_on_an_option_takes_the_focus_to_it() = runComposeUiTest {
        setKeyboardContent { TestTheme { BetweenButtons { Plans() } } }
        onNodeWithTag("Button_before").requestFocus().assertIsFocused()
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_team").performClick()
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_team").assertIsSelected().assertIsFocused()
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_team").performKeyInput { pressKey(Key.DirectionUp) }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_pro").assertIsSelected().assertIsFocused()
    }

    /** A press the app turns down leaves the focus on the option that is selected, the group's stop. */
    @Test
    fun a_press_the_app_turned_down_leaves_the_focus_on_the_selected_option() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                BetweenButtons { PantrixRadioGroup(options = PLANS, selected = "free", onSelect = {}, tagKey = GROUP) }
            }
        }
        onNodeWithTag("Button_before").requestFocus().assertIsFocused()
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_team").performClick()
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_team").assertIsNotSelected().assert(isNotFocused())
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_free").assertIsSelected().assertIsFocused()
    }

    /**
     * An app whose state lives in a holder answers a choice after the event, not during it. The focus waits for the
     * option to be selected, since an option that is not selected cannot hold it.
     */
    @Test
    fun the_focus_goes_with_a_selection_the_app_makes_a_frame_later() = runComposeUiTest {
        var selected by mutableStateOf("free")
        var asked: String? = null
        setKeyboardContent {
            TestTheme {
                PantrixRadioGroup(options = PLANS, selected = selected, onSelect = { asked = it }, tagKey = GROUP)
            }
        }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_free")
            .requestFocus()
            .performKeyInput { pressKey(Key.DirectionDown) }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_free").assertIsSelected().assertIsFocused()
        selected = assertNotNull(asked)
        waitForIdle()
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_pro").assertIsSelected().assertIsFocused()
    }

    /**
     * A key asks for the next option, and the app may say no. The focus then stays on the option that is selected:
     * moved on by itself, it would be on one option while the group shows another. When that option is selected
     * later, by anything, the focus stays where the user has since put it.
     */
    @Test
    fun a_selection_the_app_turned_down_leaves_the_focus_on_the_selected_option() = runComposeUiTest {
        var selected by mutableStateOf("free")
        setKeyboardContent {
            TestTheme {
                Column {
                    PantrixRadioGroup(options = PLANS, selected = selected, onSelect = {}, tagKey = GROUP)
                    PantrixButton(text = "After", onClick = {}, tagKey = "after")
                }
            }
        }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_free")
            .requestFocus()
            .performKeyInput { pressKey(Key.DirectionDown) }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_free").assertIsSelected().assertIsFocused()
        onNodeWithTag("Button_after").requestFocus().assertIsFocused()
        selected = "pro"
        waitForIdle()
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_pro").assertIsSelected()
        onNodeWithTag("Button_after").assertIsFocused()
    }

    /**
     * The selected option is the group's one stop. When the selection moves while an option has the focus, as when
     * the app chooses for the user, the focus moves along: left behind, it would be on an option that can no longer
     * hold it, and the keyboard would have lost its place.
     */
    @Test
    fun the_focus_follows_a_selection_made_from_outside_while_the_group_has_it() = runComposeUiTest {
        var selected by mutableStateOf("free")
        setKeyboardContent {
            TestTheme { PantrixRadioGroup(options = PLANS, selected = selected, onSelect = {}, tagKey = GROUP) }
        }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_free").requestFocus().assertIsFocused()
        selected = "team"
        waitForIdle()
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_team").assertIsSelected().assertIsFocused()
    }

    @Test
    fun a_selection_made_from_outside_takes_no_focus_from_elsewhere() = runComposeUiTest {
        var selected by mutableStateOf("free")
        setKeyboardContent {
            TestTheme {
                Column {
                    PantrixRadioGroup(options = PLANS, selected = selected, onSelect = {}, tagKey = GROUP)
                    PantrixButton(text = "After", onClick = {}, tagKey = "after")
                }
            }
        }
        onNodeWithTag("Button_after").requestFocus().assertIsFocused()
        selected = "team"
        waitForIdle()
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_team").assertIsSelected()
        onNodeWithTag("Button_after").assertIsFocused()
    }

    @Test
    fun the_group_s_label_names_it_and_is_written_over_its_options() = runComposeUiTest {
        lateinit var colors: PantrixColors
        lateinit var typography: PantrixTypography
        setContent {
            // In `TOLD_APART`, which tells the secondary text from the neutral role.
            TestTheme(colors = TOLD_APART) {
                colors = PantrixTheme.colors
                typography = PantrixTheme.typography
                PantrixRadioGroup(
                    options = PLANS,
                    selected = "free",
                    onSelect = {},
                    label = "Plan",
                    supportingText = "You can change it later",
                    tagKey = GROUP
                )
            }
        }
        onNodeWithTag("RadioGroup_plan")
            .assertContentDescriptionEquals("Plan")
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
        val label = onNodeWithText("Plan", useUnmergedTree = true)
        assertEquals(typography.label.fontSize, label.textLayout().layoutInput.style.fontSize)
        assertEquals(colors.textPrimary, colorOfText("Plan"))
        assertEquals(colors.textSecondary, colorOfText("You can change it later"))
        // The label, the options and the help, one under another.
        val first = placeOf(PLANS.first())
        val last = placeOf(PLANS.last())
        assertTrue(boundsOfText("Plan").bottom <= first.top, "the label over the first option")
        assertTrue(boundsOfText("You can change it later").top >= last.bottom, "the help under the last option")
    }

    /**
     * An error is said once, by the group, and seen on every ring and on the group's message. What is written under
     * an option says what the option is, not what is wrong, and keeps its colour.
     */
    @Test
    fun an_error_is_announced_by_the_group_and_colours_its_rings_and_its_message() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                Column(Modifier.background(colors.surface)) {
                    PantrixRadioGroup(
                        options = PAYMENTS,
                        selected = null,
                        onSelect = {},
                        label = "Payment",
                        supportingText = "Choose how to pay",
                        error = true,
                        tagKey = "payment"
                    )
                }
            }
        }
        onNodeWithTag("RadioGroup_payment")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Invalid input"))
        PAYMENTS.forEach { payment ->
            val option = onNodeWithTag("RadioGroup_payment.RadioButton_${payment.tagKey}")
            option.assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
            val pixels = option.captureToImage().toPixelMap()
            assertNotNull(pixels.boundsOf(colors.danger.color), "the ring of ${payment.label}, in a group in error")
            assertNull(pixels.boundsOf(colors.borderStrong), "the border colour in the ring of ${payment.label}")
        }
        assertEquals(colors.danger.color, colorOfText("Choose how to pay"), "the group's message")
        assertEquals(colors.textSecondary, colorOfText("Charged at once"), "what is written under an option")
        assertEquals(colors.textPrimary, colorOfText("Payment"), "the group's label")
    }

    @Test
    fun a_disabled_group_is_written_in_the_disabled_colours() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            // In `TOLD_APART`, which tells the roles apart that the light theme gives one colour.
            TestTheme(colors = TOLD_APART) {
                colors = PantrixTheme.colors
                PantrixRadioGroup(
                    options = PAYMENTS,
                    selected = "card",
                    onSelect = {},
                    enabled = false,
                    label = "Payment",
                    supportingText = "Ask your admin to change it",
                    tagKey = "payment"
                )
            }
        }
        val texts = listOf("Payment", "Card", "Charged at once", "Bank transfer", "Ask your admin to change it")
        texts.forEach { text -> assertEquals(colors.textDisabled, colorOfText(text), "\"$text\"") }
    }

    @Test
    fun the_options_stand_under_one_another_or_side_by_side() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    TestScope("Down") { Plans() }
                    TestScope("Across") { Plans(orientation = Orientation.Horizontal) }
                }
            }
        }
        val down = PLANS.map { placeOf(it, scope = "Down") }
        down.zipWithNext().forEach { (above, below) ->
            assertTrue(below.top >= above.bottom && below.left == above.left, "$below, under $above")
        }
        val across = PLANS.map { placeOf(it, scope = "Across") }
        across.zipWithNext().forEach { (before, after) ->
            assertTrue(after.left >= before.right && after.top == before.top, "$after, beside $before")
        }
    }

    @Test
    fun right_to_left_the_options_run_from_the_right() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(Modifier.width(WIDE)) { Plans(orientation = Orientation.Horizontal) }
                }
            }
        }
        val (free, pro, team) = PLANS.map { placeOf(it) }
        assertTrue(pro.right <= free.left && team.right <= pro.left, "the options are at $free, $pro and $team")
    }

    /**
     * Side by side as far as the width goes, and then on the next line. In a row that does not wrap, the last option
     * of a narrow screen is squeezed into what is left, or cut off.
     */
    @Test
    fun a_horizontal_group_runs_on_to_the_next_line_when_its_width_runs_out() = runComposeUiTest {
        var width by mutableStateOf(Dp.Unspecified)
        setContent {
            TestTheme {
                Box(if (width.isSpecified) Modifier.width(width) else Modifier) {
                    Plans(orientation = Orientation.Horizontal)
                }
            }
        }
        val wide = PLANS.map { placeOf(it) }
        assertTrue(wide.all { it.top == wide.first().top }, "with room for them all, the options are at $wide")
        // Room for two of them and half of the third.
        width = with(density) { (wide[1].right + wide[2].width / 2).toDp() }
        waitForIdle()
        val (free, pro, team) = PLANS.map { placeOf(it) }
        assertEquals(free.top, pro.top, "the first two, side by side")
        assertTrue(team.top >= free.bottom && team.left == free.left, "the third, on the next line: $team")
        // Each as wide as it is with room to spare.
        assertEquals(wide.map { it.width }, listOf(free, pro, team).map { it.width })
    }

    /**
     * A group that turns, as a form does when its window is made narrow, keeps its options as they are: the one that
     * has the focus has it still.
     */
    @Test
    fun a_group_that_turns_keeps_the_focus_where_it_is() = runComposeUiTest {
        var orientation by mutableStateOf(Orientation.Vertical)
        setKeyboardContent { TestTheme { Plans(orientation = orientation) } }
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_free").requestFocus().assertIsFocused()
        orientation = Orientation.Horizontal
        waitForIdle()
        assertTrue(placeOf(PLANS[1]).left >= placeOf(PLANS[0]).right, "the group has not turned")
        onNodeWithTag("RadioGroup_$GROUP.RadioButton_free").assertIsFocused()
    }

    @Test
    fun what_is_written_under_an_option_is_part_of_it() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            // In `TOLD_APART`, which tells the roles apart that the light theme gives one colour.
            TestTheme(colors = TOLD_APART) {
                colors = PantrixTheme.colors
                PantrixRadioGroup(options = PAYMENTS, selected = "card", onSelect = {}, tagKey = "payment")
            }
        }
        onNodeWithTag("RadioGroup_payment.RadioButton_card").assertTextEquals("Card", "Charged at once")
        assertEquals(colors.textSecondary, colorOfText("Charged at once"))
        val label = boundsOfText("Card")
        val help = boundsOfText("Charged at once")
        assertTrue(help.top >= label.bottom && help.left == label.left, "the help at $help, the label at $label")
        // A press on it chooses the option, as a press on the label does.
        onNodeWithTag("RadioGroup_payment.RadioButton_transfer").assertTextEquals("Bank transfer")
    }

    /**
     * Side by side, the rings are on one line, the line of the labels, whether or not something is written under a
     * label: an option with help under it is taller, and in the middle of its own height its ring would be lower.
     */
    @Test
    fun side_by_side_the_labels_are_on_one_line_whatever_is_written_under_them() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixRadioGroup(
                    options = PAYMENTS,
                    selected = "card",
                    onSelect = {},
                    orientation = Orientation.Horizontal,
                    tagKey = "payment"
                )
            }
        }
        val card = boundsOfText("Card")
        val transfer = boundsOfText("Bank transfer")
        assertTrue(transfer.left > card.right, "the options are not side by side: $card and $transfer")
        assertEquals(card.top, transfer.top, "the first lines of the two labels")
    }

    @Test
    fun a_form_s_group_takes_its_value_and_its_name_from_the_field() = runComposeUiTest {
        lateinit var plan: FormField<String?>
        setContent {
            TestTheme {
                TestScope("Signup") {
                    val form = rememberFormState()
                    plan = form.field<String?>("plan", initial = "free")
                    PantrixRadioGroup(field = plan, options = PLANS, label = "Plan")
                }
            }
        }
        // The field's id is the group's key: a form's field needs no tag of its own.
        onNodeWithTag("Signup.RadioGroup_plan").assertContentDescriptionEquals("Plan")
        onNodeWithTag("Signup.RadioGroup_plan.RadioButton_free").assertIsSelected()
        onNodeWithTag("Signup.RadioGroup_plan.RadioButton_pro").performClick()
        onNodeWithTag("Signup.RadioGroup_plan.RadioButton_pro").assertIsSelected()
        assertEquals("pro" to true, plan.value to plan.touched)
    }

    /**
     * A rule's message takes the place of the supporting text rather than standing beside it, and only once the form
     * is sent: "choose a plan" on a form nobody has touched yet is a telling-off for nothing. The form sends the
     * focus to the group, which takes it on its one stop, and a choice puts the field right.
     */
    @Test
    fun a_form_that_is_sent_shows_the_message_and_sends_the_focus_to_the_group() = runComposeUiTest {
        lateinit var form: FormState
        setKeyboardContent { TestTheme { PlanForm(onForm = { form = it }) } }
        onNodeWithText("You can change it later", useUnmergedTree = true).assertExists()
        onNodeWithTag("RadioGroup_plan").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
        runOnIdle { assertFalse(form.validateAll(), "a form without a plan is valid") }
        onNodeWithTag("RadioGroup_plan")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Invalid input"))
        onNodeWithText("Choose a plan to go on", useUnmergedTree = true).assertExists()
        onNodeWithText("You can change it later", useUnmergedTree = true).assertDoesNotExist()
        runOnIdle { assertTrue(form.focusFirstError(), "the form found no field in error to focus") }
        // Nothing is selected, so the group's one stop is its first option.
        onNodeWithTag("RadioGroup_plan.RadioButton_free").assertIsFocused()
        onNodeWithTag("RadioGroup_plan.RadioButton_pro").performClick()
        onNodeWithTag("RadioGroup_plan").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
        onNodeWithText("You can change it later", useUnmergedTree = true).assertExists()
    }

    @Test
    fun options_with_the_same_values_are_equal_and_name_their_fields() {
        val option = RadioOption("pro", "Pro", supportingText = "Teams", enabled = false, tagKey = "pro")
        val same = RadioOption("pro", "Pro", supportingText = "Teams", enabled = false, tagKey = "pro")
        assertEquals(option, same)
        assertEquals(option.hashCode(), same.hashCode())
        assertNotEquals(option, RadioOption("free", "Pro", supportingText = "Teams", enabled = false, tagKey = "pro"))
        assertNotEquals(option, RadioOption("pro", "Free", supportingText = "Teams", enabled = false, tagKey = "pro"))
        assertNotEquals(option, RadioOption("pro", "Pro", supportingText = null, enabled = false, tagKey = "pro"))
        assertNotEquals(option, RadioOption("pro", "Pro", supportingText = "Teams", enabled = true, tagKey = "pro"))
        assertNotEquals(option, RadioOption("pro", "Pro", supportingText = "Teams", enabled = false, tagKey = null))
        assertNotEquals<Any>(option, "pro")
        assertEquals(
            "RadioOption(value=pro, label=Pro, supportingText=Teams, enabled=false, tagKey=pro)",
            option.toString()
        )
        // An option of a value is an option of what the value is a kind of: a field of `String?` takes these.
        val nullable: List<RadioOption<String?>> = PLANS
        assertEquals(PLANS, nullable)
    }

    /** Where the option [option] is, in the root: its ring and what is written beside it. */
    private fun ComposeUiTest.placeOf(
        option: RadioOption<String>,
        scope: String? = null
    ): Rect {
        val tag = "RadioGroup_$GROUP.RadioButton_${option.tagKey}"
        return onNodeWithTag(if (scope == null) tag else "$scope.$tag").fetchSemanticsNode().boundsInRoot
    }

    /** Where the text [text] is, in the root. */
    private fun ComposeUiTest.boundsOfText(text: String): Rect =
        onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    /** The colour the text [text] is drawn in. */
    private fun ComposeUiTest.colorOfText(text: String): Color =
        onNodeWithText(text, useUnmergedTree = true).textLayout().layoutInput.style.color
}

/**
 * Three plans in the group `RadioGroup_plan`, which keeps its own selection, starting at [initial]. The plans in
 * [disabled] cannot be selected, and [onSelect] hears each choice.
 */
@Composable
private fun Plans(
    initial: String? = "free",
    disabled: Set<String> = emptySet(),
    orientation: Orientation = Orientation.Vertical,
    onSelect: (String) -> Unit = {}
) {
    var selected by remember { mutableStateOf(initial) }
    PantrixRadioGroup(
        options = PLANS.map { plan ->
            RadioOption(plan.value, plan.label, enabled = plan.value !in disabled, tagKey = plan.tagKey)
        },
        selected = selected,
        onSelect = { plan ->
            selected = plan
            onSelect(plan)
        },
        orientation = orientation,
        tagKey = GROUP
    )
}

/** A form whose one field is a plan that has to be chosen, bound to the group `RadioGroup_plan`. */
@Composable
private fun PlanForm(onForm: (FormState) -> Unit) {
    val form = rememberFormState()
    onForm(form)
    PantrixRadioGroup(
        field = form.field<String?>("plan", initial = null, Rules.required("Choose a plan to go on")),
        options = PLANS,
        label = "Plan",
        supportingText = "You can change it later"
    )
}

/** [content] between two buttons, `Button_before` and `Button_after`: what Tab comes from and goes on to. */
@Composable
private fun BetweenButtons(content: @Composable () -> Unit) {
    Column {
        PantrixButton(text = "Before", onClick = {}, tagKey = "before")
        content()
        PantrixButton(text = "After", onClick = {}, tagKey = "after")
    }
}

private const val GROUP = "plan"

/** Wide enough for the three plans side by side, with room to spare. */
private val WIDE = 480.dp

private val PLANS = listOf(
    RadioOption("free", "Free", tagKey = "free"),
    RadioOption("pro", "Pro", tagKey = "pro"),
    RadioOption("team", "Team", tagKey = "team")
)

/** Two ways to pay, the first with a line of help under its label. */
private val PAYMENTS = listOf(
    RadioOption("card", "Card", supportingText = "Charged at once", tagKey = "card"),
    RadioOption("transfer", "Bank transfer", tagKey = "transfer")
)
