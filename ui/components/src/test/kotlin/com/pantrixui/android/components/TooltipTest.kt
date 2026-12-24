package com.pantrixui.android.components

import android.annotation.SuppressLint
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsPropertiesAndroid
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.overlay.dialog.PantrixDialog
import com.pantrixui.android.components.overlay.popover.PantrixPopover
import com.pantrixui.android.components.overlay.popover.PopoverSide
import com.pantrixui.android.components.overlay.tooltip.PantrixTooltip
import com.pantrixui.android.components.overlay.tooltip.PantrixTooltipState
import com.pantrixui.android.components.overlay.tooltip.TOOLTIP_GRACE_MILLIS
import com.pantrixui.android.components.overlay.tooltip.TooltipColors
import com.pantrixui.android.components.overlay.tooltip.TooltipStyle
import com.pantrixui.android.components.overlay.tooltip.rememberPantrixTooltipState
import com.pantrixui.android.foundation.a11y.PantrixModalLayer
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.foundation.testing.TestTagPolicy
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.testing.RecordingHaptics
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import com.pantrixui.android.testing.pressAsTheWindowDoes
import com.pantrixui.android.testing.pressOutsideThePopup
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A tooltip: a label beside the control it names. A pointer that rests on the control brings it up and one that
 * leaves takes it away, the keyboard's focus brings it up at once, and a tap brings it up until something else is
 * pressed. It takes no focus, no key and no press from the app, and it is put away while its control is under a modal
 * layer and when its control scrolls out of view. When each of those happens to the millisecond is
 * [TooltipTriggersTest]'s; here is that the control and the label tell them.
 *
 * The control of the placing tests is 100 by 40dp, and the test window 1024 by 768 at a pixel to a dp on the desktop.
 * A pointer rests 400 milliseconds before a tooltip comes up: the preset's rest.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every way a tooltip comes up and goes, in the app's window and in its own.
class TooltipTest {
    @Test
    fun nothing_of_it_is_composed_until_something_asks_for_it() = runComposeUiTest {
        setContent { TestTheme { Toolbar() } }
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        onNodeWithText(NAME).assertDoesNotExist()
    }

    @Test
    fun a_pointer_that_rests_on_the_control_brings_it_up_and_one_that_leaves_takes_it_away() = runComposeUiTest {
        setContent { TestTheme { Toolbar() } }
        mainClock.autoAdvance = false
        onNodeWithTag(REFRESH).performMouseInput { moveTo(center) }
        after(REST - EARLY)
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        after(EARLY * 2)
        onNodeWithTag(TOOLTIP).assertExists()

        onNodeWithTag(ELSEWHERE).performMouseInput { moveTo(center) }
        after(TOOLTIP_GRACE_MILLIS - EARLY)
        onNodeWithTag(TOOLTIP).assertExists()
        after(EARLY * 2)
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
    }

    @Test
    fun the_style_says_how_long_the_pointer_rests() = runComposeUiTest {
        val patient = TooltipStyle(pointerRestMillis = REST.toInt() * 4)
        setContent { TestTheme { Toolbar(style = patient) } }
        mainClock.autoAdvance = false
        onNodeWithTag(REFRESH).performMouseInput { moveTo(center) }
        after(REST * 2)
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        after(REST * 2 + EARLY)
        onNodeWithTag(TOOLTIP).assertExists()
    }

    /** The pause after a pointer leaves is what lets it cross onto the label, and the label stays under it. */
    @Test
    fun a_pointer_may_cross_onto_the_label_and_rest_there() = runComposeUiTest {
        setContent { TestTheme { Toolbar() } }
        hoverUntilItIsUp()
        crossOntoTheLabel()
        after(TOOLTIP_GRACE_MILLIS * 4)
        onNodeWithTag(TOOLTIP).assertExists()

        leaveTheLabelFor(ELSEWHERE)
        after(TOOLTIP_GRACE_MILLIS * 2)
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
    }

    /**
     * A label that leaves the screen from under a pointer tells nothing of the pointer's leaving: it is gone. The
     * pointer is not taken to be on it still, and the next tooltip goes as the pointer leaves the control.
     */
    @Test
    fun a_label_that_left_from_under_the_pointer_does_not_keep_the_next_one_up() = runComposeUiTest {
        lateinit var state: PantrixTooltipState
        setContent {
            TestTheme {
                state = rememberPantrixTooltipState()
                Toolbar(state = state)
            }
        }
        hoverUntilItIsUp()
        crossOntoTheLabel()
        after(TOOLTIP_GRACE_MILLIS * 2)
        onNodeWithTag(TOOLTIP).assertExists()
        // The screen puts it away, with the pointer on it.
        runOnIdle { state.dismiss() }
        after(SETTLE)
        onNodeWithTag(TOOLTIP).assertDoesNotExist()

        hoverUntilItIsUp()
        onNodeWithTag(ELSEWHERE).performMouseInput { moveTo(center) }
        after(TOOLTIP_GRACE_MILLIS * 2)
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
    }

    /**
     * Only a pointer on the control rests towards a tooltip. One that came onto the label of a tooltip the screen
     * brought up, and stays where the label was once the screen has put it away, brings nothing back.
     */
    @Test
    fun a_pointer_on_the_label_alone_brings_nothing_back() = runComposeUiTest {
        lateinit var state: PantrixTooltipState
        setContent {
            TestTheme {
                state = rememberPantrixTooltipState(initiallyVisible = true)
                Toolbar(state = state)
            }
        }
        onNodeWithTag(TOOLTIP).performMouseInput { moveTo(center) }
        after(SETTLE)
        runOnIdle { state.dismiss() }
        after(REST * 2)
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
    }

    /** Who presses a control knows what it is. The press is the control's all the same. */
    @Test
    fun a_mouse_button_on_the_control_puts_it_away_and_presses_the_control() = runComposeUiTest {
        var pressed = 0
        setContent { TestTheme { Toolbar(onRefresh = { pressed++ }) } }
        hoverUntilItIsUp()
        mainClock.autoAdvance = false
        onNodeWithTag(REFRESH).performMouseInput { press() }
        // With the button still down, and sooner than a press somewhere else would have put it away.
        after(SETTLE)
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        onNodeWithTag(REFRESH).performMouseInput { release() }
        after(SETTLE)
        assertEquals(1, pressed)

        // The pointer is still on the control, and the click left the focus there: neither is asking for its name.
        after(REST * 2)
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
    }

    /**
     * A layer that comes over the page takes the pointer from the control under it, and gives it back as it goes,
     * though the pointer has not moved. That is no pointer leaving and coming back: the tooltip that the press put
     * away stays away when the popover the press opened has closed, until the pointer has moved off and returned.
     */
    @Test
    fun a_pointer_a_layer_took_and_gave_back_has_not_left_and_come_back() = runComposeUiTest {
        var open by mutableStateOf(false)
        setContent { TestTheme { ToolbarWithAPopover(open = open, onOpen = { open = it }) } }
        hoverUntilItIsUp()
        onNodeWithTag(REFRESH).performMouseInput { click() }
        after(SETTLE)
        onNodeWithTag(POPOVER).assertExists()
        onNodeWithTag(TOOLTIP).assertDoesNotExist()

        // Escape, or a press that only closes it: the pointer is where it was.
        open = false
        after(REST * 2)
        onNodeWithTag(POPOVER).assertDoesNotExist()
        onNodeWithTag(TOOLTIP).assertDoesNotExist()

        onNodeWithTag(ELSEWHERE).performMouseInput { moveTo(center) }
        after(TOOLTIP_GRACE_MILLIS * 2)
        hoverUntilItIsUp()
    }

    /**
     * A tap is the control's alone. Where it opens a popover, a dialog or a sheet, the control is under that from then
     * on, and a tooltip that came with the tap would be seen for the frame before it is: there is none, in any frame.
     */
    @Test
    fun a_tap_that_opens_a_layer_over_the_control_brings_no_tooltip_up() = runComposeUiTest {
        var open by mutableStateOf(false)
        setContent { TestTheme { ToolbarWithAPopover(open = open, onOpen = { open = it }, touch = true) } }
        mainClock.autoAdvance = false
        onNodeWithTag(REFRESH).performTouchInput { click() }
        repeat(times = FRAMES_TO_OPEN) {
            advanceTimeByFrame()
            onNodeWithTag(TOOLTIP).assertDoesNotExist()
        }
        onNodeWithTag(POPOVER).assertExists()
    }

    /** A control that is pressed before its tooltip has come up is one whose name no one waited for. */
    @Test
    fun a_mouse_button_before_the_pointer_has_rested_keeps_the_tooltip_from_coming() = runComposeUiTest {
        setContent { TestTheme { Toolbar() } }
        mainClock.autoAdvance = false
        onNodeWithTag(REFRESH).performMouseInput { moveTo(center) }
        after(REST / 2)
        onNodeWithTag(REFRESH).performMouseInput { click() }
        after(REST * 2)
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
    }

    @Test
    fun the_keyboard_s_focus_brings_it_up_at_once_and_takes_it_away_as_it_leaves() = runComposeUiTest {
        setKeyboardContent { TestTheme { Toolbar() } }
        onNodeWithTag(REFRESH).requestFocus()
        onNodeWithTag(TOOLTIP).assertExists()

        onNodeWithTag(ELSEWHERE).requestFocus()
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
    }

    /** A control of several parts is named while any of them has the focus: a field with a button in it. */
    @Test
    fun a_control_that_is_a_group_is_named_while_any_part_of_it_has_the_focus() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                OnThePage {
                    PantrixTooltip(text = NAME, tagKey = "refresh") {
                        Row(Modifier.focusGroup()) {
                            PantrixButton(text = "First", onClick = {}, tagKey = "first")
                            PantrixButton(text = "Second", onClick = {}, tagKey = "second")
                        }
                    }
                }
            }
        }
        onNodeWithTag(SECOND).requestFocus()
        onNodeWithTag(TOOLTIP).assertExists()

        onNodeWithTag(SECOND).performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag(FIRST).assertIsFocused()
        onNodeWithTag(TOOLTIP).assertExists()
    }

    /** A field takes the focus from a touch, and a click leaves it on a button on the desktop: no one asked a name. */
    @Test
    fun a_focus_the_keyboard_did_not_give_brings_nothing_up() = runComposeUiTest {
        lateinit var inputMode: InputModeManager
        setContent {
            inputMode = LocalInputModeManager.current
            TestTheme {
                OnThePage {
                    PantrixTooltip(text = NAME, tagKey = "refresh") {
                        PantrixTextField(state = rememberTextFieldState(), tagKey = "iban")
                    }
                }
            }
        }
        runOnIdle { inputMode.requestInputMode(InputMode.Touch) }
        onNodeWithTag(FIELD).requestFocus()
        waitForIdle()
        onNodeWithTag(FIELD).assertIsFocused()
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
    }

    /**
     * Escape puts the tooltip away and is the tooltip's then: it goes no further, to a host that would hear it as
     * back. With no tooltip up it is not the tooltip's.
     */
    @Test
    fun escape_puts_it_away_while_the_control_keeps_the_focus_and_goes_no_further() = runComposeUiTest {
        val passedOn = mutableListOf<Key>()
        setKeyboardContent { TestTheme { Box(Modifier.hearingKeys(passedOn)) { Toolbar() } } }
        onNodeWithTag(REFRESH).requestFocus()
        onNodeWithTag(TOOLTIP).assertExists()

        onNodeWithTag(REFRESH).performKeyInput { pressKey(Key.Escape) }
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        onNodeWithTag(REFRESH).assertIsFocused()
        assertEquals(emptyList(), passedOn)

        onNodeWithTag(REFRESH).performKeyInput { pressKey(Key.Escape) }
        assertEquals(listOf(Key.Escape), passedOn)
    }

    /**
     * Escape puts the tooltip away wherever the focus is: a pointer rests on its control, and the focus is on another
     * (WCAG 1.4.13). The key was pressed for the tooltip and goes no further, and the tooltip is not back for a
     * pointer that has not moved.
     */
    @Test
    fun escape_puts_it_away_while_the_focus_is_on_another_control() = runComposeUiTest {
        val passedOn = mutableListOf<Key>()
        setKeyboardContent { TestTheme { Box(Modifier.hearingKeys(passedOn)) { Toolbar() } } }
        onNodeWithTag(ELSEWHERE).requestFocus()
        hoverUntilItIsUp()

        onNodeWithTag(ELSEWHERE).performKeyInput { pressKey(Key.Escape) }
        after(SETTLE)
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        assertEquals(emptyList(), passedOn)
        onNodeWithTag(ELSEWHERE).assertIsFocused()

        after(REST * 2)
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
    }

    /**
     * And with no focus anywhere in the window: who has only moved a mouse has given the focus to nothing, and a key
     * reaches no control then. Escape puts the tooltip away all the same.
     */
    @Test
    fun escape_puts_it_away_with_no_focus_anywhere_in_the_window() = runComposeUiTest {
        setKeyboardContent { TestTheme { Toolbar() } }
        hoverUntilItIsUp()
        onNodeWithTag(REFRESH).assertIsNotFocused()
        onNodeWithTag(ELSEWHERE).assertIsNotFocused()

        pressAsTheWindowDoes(PAGE, KeyEvent.KEYCODE_ESCAPE)
        after(SETTLE)
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        onNodeWithTag(REFRESH).assertIsNotFocused()
        onNodeWithTag(ELSEWHERE).assertIsNotFocused()
    }

    /**
     * One tooltip in a window at a time. The one the keyboard's focus brought up goes as a pointer brings up another,
     * and the one a pointer brought up goes as the focus brings up another: neither has moved, and neither is asked
     * about any more.
     */
    @Test
    fun a_tooltip_that_comes_up_takes_the_place_of_the_one_that_was_up() = runComposeUiTest {
        setKeyboardContent { TestTheme { TwoNamedButtons() } }
        onNodeWithTag(FIRST).requestFocus()
        onNodeWithTag(TOOLTIP_OF_FIRST).assertExists()

        onNodeWithTag(SECOND).performMouseInput { moveTo(center) }
        after(REST + EARLY)
        onNodeWithTag(TOOLTIP_OF_SECOND).assertExists()
        onNodeWithTag(TOOLTIP_OF_FIRST).assertDoesNotExist()
        onNodeWithTag(FIRST).assertIsFocused()

        // The pointer stays where it is. The focus leaves the first control and comes back to it.
        onNodeWithTag(PAGE).requestFocus()
        onNodeWithTag(FIRST).requestFocus()
        after(SETTLE)
        onNodeWithTag(TOOLTIP_OF_FIRST).assertExists()
        onNodeWithTag(TOOLTIP_OF_SECOND).assertDoesNotExist()
    }

    /**
     * A popover takes the keyboard, and a key pressed in it reaches nothing of the app under it. Its window takes
     * Escape as it takes back, before anything it shows is asked: the popover closes at once, and the tooltip that a
     * pointer brought up in it goes with it.
     */
    @Test
    fun in_a_popover_escape_closes_it_at_once_and_the_tooltip_up_in_it_goes_with_it() =
        inAPopoverEscapeClosesItAtOnce(focusInIt = true)

    /** A popover that a touch opened, with no control in it focused, closes on Escape at once as well. */
    @Test
    fun in_a_popover_with_no_focus_in_it_escape_closes_it_at_once_as_well() =
        inAPopoverEscapeClosesItAtOnce(focusInIt = false)

    private fun inAPopoverEscapeClosesItAtOnce(focusInIt: Boolean) = runComposeUiTest {
        var open by mutableStateOf(true)
        val scene: @Composable () -> Unit = {
            TestTheme {
                OnThePage {
                    PantrixPopover(
                        visible = open,
                        onDismissRequest = { open = false },
                        anchor = { Box(Modifier.size(width = 100.dp, height = 40.dp)) },
                        tagKey = "more"
                    ) {
                        PantrixButton(text = "Elsewhere", onClick = {}, tagKey = "elsewhere")
                        NamedIconButton()
                    }
                }
            }
        }
        if (focusInIt) setKeyboardContent(scene) else setContent(scene)
        waitForIdle()
        onNodeWithTag(ELSEWHERE).assert(if (focusInIt) isFocused() else isFocused().not())
        hoverUntilItIsUp()

        pressAsTheWindowDoes(ELSEWHERE, KeyEvent.KEYCODE_ESCAPE)
        after(SETTLE)
        assertFalse(open, "Escape did not close the popover")
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
    }

    /** A dialog is a window of its own in the same way: the tooltip first, and the dialog at the next Escape. */
    @Test
    fun in_a_dialog_escape_puts_the_tooltip_away_before_it_closes_the_dialog() = runComposeUiTest {
        var open by mutableStateOf(true)
        setKeyboardContent {
            TestTheme {
                PantrixDialog(
                    visible = open,
                    onDismissRequest = { open = false },
                    title = "Delete the file?",
                    actions = { PantrixButton(text = "Elsewhere", onClick = {}, tagKey = "elsewhere") },
                    tagKey = "delete"
                ) {
                    NamedIconButton()
                }
            }
        }
        untilShown()
        waitForIdle()
        onNodeWithTag(REFRESH).requestFocus()
        onNodeWithTag(ELSEWHERE).requestFocus()
        after(SETTLE)
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        hoverUntilItIsUp()

        pressAsTheWindowDoes(ELSEWHERE, KeyEvent.KEYCODE_ESCAPE)
        after(SETTLE)
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        assertTrue(open, "the Escape that put the tooltip away closed the dialog as well")

        pressAsTheWindowDoes(ELSEWHERE, KeyEvent.KEYCODE_ESCAPE)
        after(SETTLE)
        assertFalse(open, "with no tooltip up, Escape did not close the dialog")
    }

    /**
     * A dialog that a touch opened gives no control the focus. Its window asks the listeners for a key nothing took
     * before it takes Escape for itself: the tooltip goes, and the dialog stays.
     */
    @Test
    fun in_a_dialog_with_no_focus_in_it_escape_still_puts_the_tooltip_away_first() = runComposeUiTest {
        var open by mutableStateOf(true)
        setContent {
            TestTheme {
                PantrixDialog(
                    visible = open,
                    onDismissRequest = { open = false },
                    title = "Delete the file?",
                    actions = { PantrixButton(text = "Elsewhere", onClick = {}, tagKey = "elsewhere") },
                    tagKey = "delete"
                ) {
                    NamedIconButton()
                }
            }
        }
        untilShown()
        waitForIdle()
        onNodeWithTag(ELSEWHERE).assertIsNotFocused()
        hoverUntilItIsUp()

        pressAsTheWindowDoes(ELSEWHERE, KeyEvent.KEYCODE_ESCAPE)
        after(SETTLE)
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        assertTrue(open, "the Escape that put the tooltip away closed the dialog as well")
    }

    /**
     * A tooltip's label is composed at the window's root, and so is the popover its control is in. The label is
     * placed beside its control all the same: above it by the gap, and centred on it.
     */
    @Test
    fun in_a_popover_it_is_placed_beside_its_control() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage {
                    PantrixPopover(
                        visible = true,
                        onDismissRequest = {},
                        anchor = { Box(Modifier.size(width = 100.dp, height = 40.dp)) },
                        tagKey = "more"
                    ) {
                        PantrixButton(text = "Elsewhere", onClick = {}, tagKey = "elsewhere")
                        NamedBox()
                    }
                }
            }
        }
        waitForIdle()
        assertEquals(control().top - dp(GAP), tooltip().bottom)
        assertEquals(control().center.x, tooltip().center.x, absoluteTolerance = 1f)
    }

    /** In a dialog, a window of its own over the app's, it is placed beside its control in the same way. */
    @Test
    fun in_a_dialog_it_is_placed_beside_its_control() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                PantrixDialog(
                    visible = true,
                    onDismissRequest = {},
                    title = "Delete the file?",
                    actions = { PantrixButton(text = "Elsewhere", onClick = {}, tagKey = "elsewhere") },
                    tagKey = "delete"
                ) {
                    NamedBox()
                }
            }
        }
        untilShown()
        waitForIdle()
        assertEquals(control().top - dp(GAP), tooltip().bottom)
        assertEquals(control().center.x, tooltip().center.x, absoluteTolerance = 1f)
    }

    /**
     * An overlay of the app's own that takes the keyboard has no root where Escape is heard for the window. There
     * Escape still puts the tooltip away while its own control has the focus, and goes no further; with no tooltip up
     * it is not the tooltip's.
     */
    @Test
    fun in_an_overlay_of_the_app_s_own_escape_reaches_the_tooltip_through_its_control() = runComposeUiTest {
        val passedOn = mutableListOf<Key>()
        setKeyboardContent {
            TestTheme {
                Popup(properties = PopupProperties(focusable = true)) {
                    Box(Modifier.hearingKeys(passedOn)) { NamedIconButton() }
                }
            }
        }
        onNodeWithTag(REFRESH).requestFocus()
        onNodeWithTag(TOOLTIP).assertExists()

        onNodeWithTag(REFRESH).performKeyInput { pressKey(Key.Escape) }
        after(SETTLE)
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        onNodeWithTag(REFRESH).assertIsFocused()
        assertEquals(emptyList(), passedOn)

        onNodeWithTag(REFRESH).performKeyInput { pressKey(Key.Escape) }
        assertEquals(listOf(Key.Escape), passedOn)
    }

    /** Escape is the key going down. Its lifting is not a second Escape: a tooltip that is up by then stays. */
    @Test
    fun escape_s_lifting_puts_nothing_away() = runComposeUiTest {
        lateinit var state: PantrixTooltipState
        setContent {
            TestTheme {
                state = rememberPantrixTooltipState()
                Toolbar(state = state)
            }
        }
        onNodeWithTag(REFRESH).requestFocus()
        onNodeWithTag(REFRESH).performKeyInput { keyDown(Key.Escape) }
        onNodeWithTag(TOOLTIP).assertDoesNotExist()

        runOnIdle { state.show() }
        waitForIdle()
        onNodeWithTag(REFRESH).performKeyInput { keyUp(Key.Escape) }
        waitForIdle()
        onNodeWithTag(TOOLTIP).assertExists()
    }

    @Test
    fun a_key_that_is_not_escape_leaves_it_up_and_is_passed_on() = runComposeUiTest {
        val passedOn = mutableListOf<Key>()
        setKeyboardContent { TestTheme { Box(Modifier.hearingKeys(passedOn)) { Toolbar() } } }
        onNodeWithTag(REFRESH).requestFocus()
        onNodeWithTag(REFRESH).performKeyInput { pressKey(Key.A) }
        onNodeWithTag(TOOLTIP).assertExists()
        assertEquals(listOf(Key.A), passedOn)
    }

    /**
     * Who holds a press on a control is asking what it is. The tooltip comes up under the finger, with the bump a long
     * press gives, and it stays when the finger lifts. That press asked a question and presses nothing.
     */
    @Test
    fun a_press_held_on_the_control_brings_it_up_and_presses_nothing() = runComposeUiTest {
        var pressed = 0
        val haptics = RecordingHaptics()
        setContent {
            TestTheme(haptics = haptics) { Toolbar(touch = true, onRefresh = { pressed++ }) }
        }
        mainClock.autoAdvance = false
        onNodeWithTag(REFRESH).performTouchInput { down(center) }
        after(longPress() - EARLY)
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        after(EARLY * 2)
        onNodeWithTag(TOOLTIP).assertExists()
        assertEquals(listOf(HapticType.LongPress), haptics.played)

        onNodeWithTag(REFRESH).performTouchInput { up() }
        after(REST * 10)
        onNodeWithTag(TOOLTIP).assertExists()
        assertEquals(0, pressed, "the press that asked for the tooltip pressed the control")
    }

    /**
     * What is left of a press that was held is taken to its end: every move and the lifting, and not the first of them
     * alone. Nothing under the tooltip is left half a press to make something of.
     */
    @Test
    fun what_is_left_of_a_held_press_is_taken_to_its_lifting() = runComposeUiTest {
        val taken = mutableListOf<Boolean>()
        setContent { TestTheme { OnThePage { NamedBox(state = rememberPantrixTooltipState(), heard = taken) } } }
        var longPress = 0L
        onNodeWithTag(CONTROL).performTouchInput { longPress = viewConfiguration.longPressTimeoutMillis }
        mainClock.autoAdvance = false
        onNodeWithTag(CONTROL).performTouchInput { down(center) }
        after(longPress + EARLY)
        onNodeWithTag(TOOLTIP).assertExists()

        // The going down reached the control as its own. From the moment the tooltip came, nothing does.
        taken.clear()
        onNodeWithTag(CONTROL).performTouchInput {
            moveBy(Offset(1f, 0f))
            moveBy(Offset(1f, 0f))
            up()
        }
        after(SETTLE)
        assertEquals(listOf(true, true, true), taken)
    }

    /** A tap is a press on the control and nothing else: the control is pressed and no tooltip comes. */
    @Test
    fun a_tap_presses_the_control_and_brings_nothing_up() = runComposeUiTest {
        var pressed = 0
        val haptics = RecordingHaptics()
        setContent {
            TestTheme(haptics = haptics) { Toolbar(touch = true, onRefresh = { pressed++ }) }
        }
        onNodeWithTag(REFRESH).performTouchInput { click() }
        after(REST * 2)
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        assertEquals(1, pressed)
        assertEquals(emptyList(), haptics.played)
    }

    /** A mouse asks by resting on a control. A button held down on it is a slow click, and no question. */
    @Test
    fun a_mouse_button_held_on_the_control_brings_nothing_up_and_presses_it() = runComposeUiTest {
        var pressed = 0
        setContent { TestTheme { Toolbar(onRefresh = { pressed++ }) } }
        mainClock.autoAdvance = false
        onNodeWithTag(REFRESH).performMouseInput {
            moveTo(center)
            press()
        }
        after(longPress() * 2)
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        onNodeWithTag(REFRESH).performMouseInput { release() }
        after(REST * 2)
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        assertEquals(1, pressed)
    }

    /** Putting a tooltip away is never a press the app loses: what the press landed on is pressed. */
    @Test
    fun a_tap_somewhere_else_puts_it_away_and_presses_what_it_landed_on() = runComposeUiTest {
        var elsewhere = 0
        setContent { TestTheme { Toolbar(touch = true, onElsewhere = { elsewhere++ }) } }
        holdUntilItIsUp()

        // The label's window passes the press to the app, and Android tells it the press was outside.
        onNodeWithTag(ELSEWHERE).performTouchInput { click() }
        pressOutsideThePopup()
        after(SETTLE)
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        assertEquals(1, elsewhere)
    }

    /**
     * A press on nothing at all: no control takes the focus from the tooltip's, as the button of the test above does
     * on the desktop, so it is the press itself the tooltip has heard.
     */
    @Test
    fun a_tap_on_an_empty_part_of_the_page_puts_it_away() = runComposeUiTest {
        setContent { TestTheme { Toolbar(touch = true) } }
        holdUntilItIsUp()

        onNodeWithTag(PAGE).performTouchInput { click(percentOffset(x = EMPTY_PART, y = EMPTY_PART)) }
        pressOutsideThePopup()
        after(SETTLE)
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
    }

    /** A tap on the control whose tooltip is up is a press like any other: the tooltip goes, the control is pressed. */
    @Test
    fun a_tap_on_its_own_control_puts_it_away_and_presses_the_control() = runComposeUiTest {
        var pressed = 0
        setContent { TestTheme { Toolbar(touch = true, onRefresh = { pressed++ }) } }
        holdUntilItIsUp()
        assertEquals(0, pressed)

        onNodeWithTag(REFRESH).performTouchInput { click() }
        after(SETTLE)
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        assertEquals(1, pressed)
    }

    /** However long it is held afterwards: a press that has travelled is a drag, and asks nothing. */
    @Test
    fun a_press_that_travels_is_the_start_of_a_scroll_and_brings_nothing_up() = runComposeUiTest {
        setContent { TestTheme { Toolbar(touch = true) } }
        mainClock.autoAdvance = false
        onNodeWithTag(REFRESH).performTouchInput {
            down(center)
            moveBy(Offset(0f, TRAVEL))
        }
        after(longPress() * 2)
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        onNodeWithTag(REFRESH).performTouchInput { up() }
        after(REST * 2)
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
    }

    /** The label is beside the control and not over it: a press on the label is the label's, and does nothing. */
    @Test
    fun a_press_on_the_label_does_nothing() = runComposeUiTest {
        var pressed = 0
        lateinit var state: PantrixTooltipState
        setContent {
            TestTheme {
                state = rememberPantrixTooltipState(initiallyVisible = true)
                Toolbar(touch = true, state = state, onRefresh = { pressed++ }, onElsewhere = { pressed++ })
            }
        }
        onNodeWithTag(TOOLTIP).performTouchInput { click() }
        after(TOOLTIP_GRACE_MILLIS * 2)
        onNodeWithTag(TOOLTIP).assertExists()
        assertEquals(0, pressed)
    }

    @Test
    fun the_screen_shows_and_hides_it_without_anyone_touching_the_control() = runComposeUiTest {
        lateinit var state: PantrixTooltipState
        setContent {
            TestTheme {
                state = rememberPantrixTooltipState()
                Toolbar(state = state)
            }
        }
        onNodeWithTag(TOOLTIP).assertDoesNotExist()

        runOnIdle { state.show() }
        waitForIdle()
        onNodeWithTag(TOOLTIP).assertExists()
        runOnIdle { state.dismiss() }
        waitForIdle()
        onNodeWithTag(TOOLTIP).assertDoesNotExist()

        runOnIdle { state.toggle() }
        waitForIdle()
        onNodeWithTag(TOOLTIP).assertExists()
        runOnIdle { state.toggle() }
        waitForIdle()
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
    }

    /** The state is the one switch: what the control hears is read off it as well as what the screen says. */
    @Test
    fun the_state_says_whether_it_is_up_whoever_brought_it_up() = runComposeUiTest {
        lateinit var state: PantrixTooltipState
        setKeyboardContent {
            TestTheme {
                state = rememberPantrixTooltipState()
                Toolbar(state = state)
            }
        }
        assertFalse(state.visible)
        onNodeWithTag(REFRESH).requestFocus()
        waitForIdle()
        assertTrue(state.visible, "the focus brought it up and the state does not say so")

        runOnIdle { state.dismiss() }
        waitForIdle()
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
    }

    @Test
    fun a_state_that_starts_visible_shows_it_from_the_first_frame() = runComposeUiTest {
        setContent { TestTheme { OnThePage { NamedBox() } } }
        onNodeWithTag(TOOLTIP).assertExists()
        onNodeWithText(NAME).assertExists()
    }

    /** Turned off it hears nothing, and what the screen asks of it is undone: it is not up, and is not said to be. */
    @Test
    fun a_tooltip_that_is_turned_off_never_appears_and_one_that_is_up_goes() = runComposeUiTest {
        var enabled by mutableStateOf(false)
        lateinit var state: PantrixTooltipState
        var pressed = 0
        setContent {
            TestTheme {
                state = rememberPantrixTooltipState()
                Toolbar(touch = true, enabled = enabled, state = state, onRefresh = { pressed++ })
            }
        }
        // A press held on it asks for nothing here, and is the control's to the end: its lifting presses the control.
        onNodeWithTag(REFRESH).performTouchInput { longClick() }
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        assertEquals(1, pressed)

        // What the screen asks of it is not shown for a frame and then undone: it is never there.
        mainClock.autoAdvance = false
        state.show()
        repeat(times = SETTLE_FRAMES * 2) {
            advanceTimeByFrame()
            onNodeWithTag(TOOLTIP).assertDoesNotExist()
        }
        mainClock.autoAdvance = true
        waitForIdle()
        assertFalse(state.visible, "turned off, it is still said to be up")

        enabled = true
        waitForIdle()
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        runOnIdle { state.show() }
        waitForIdle()
        onNodeWithTag(TOOLTIP).assertExists()

        enabled = false
        waitForIdle()
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        assertFalse(state.visible, "turned off while it was up, it is still said to be up")
    }

    /**
     * Under a dialog, a sheet or an open popover the app shows no focus, and a control there is not named either. The
     * tooltip is put away and not kept for later: when the layer goes no one is asking about that control any more.
     */
    @Test
    fun it_is_put_away_while_its_control_is_under_a_modal_layer_and_is_not_back_when_the_layer_goes() =
        runComposeUiTest {
            var modal by mutableStateOf(false)
            lateinit var state: PantrixTooltipState
            setKeyboardContent {
                TestTheme {
                    state = rememberPantrixTooltipState()
                    Toolbar(state = state)
                    if (modal) PantrixModalLayer { Box(Modifier.size(10.dp)) }
                }
            }
            onNodeWithTag(REFRESH).requestFocus()
            onNodeWithTag(TOOLTIP).assertExists()

            modal = true
            waitForIdle()
            onNodeWithTag(TOOLTIP).assertDoesNotExist()
            assertFalse(state.visible, "under a modal layer it is still said to be up")
            runOnIdle { state.show() }
            waitForIdle()
            onNodeWithTag(TOOLTIP).assertDoesNotExist()

            modal = false
            waitForIdle()
            onNodeWithTag(TOOLTIP).assertDoesNotExist()
            assertFalse(state.visible)
        }

    /** What a modal layer holds is not under it: a control in a dialog is named as any other. */
    @Test
    fun a_control_in_a_modal_layer_s_own_content_is_named_as_any_other() = runComposeUiTest {
        setKeyboardContent { TestTheme { PantrixModalLayer { Toolbar() } } }
        onNodeWithTag(REFRESH).requestFocus()
        onNodeWithTag(TOOLTIP).assertExists()
    }

    /** The control speaks and the label shows: a screen reader passes the label over, and reads the control's name. */
    @Test
    fun a_screen_reader_reads_the_control_and_passes_the_label_over() = runComposeUiTest {
        setKeyboardContent { TestTheme { Toolbar() } }
        onNodeWithTag(REFRESH).requestFocus()
        onNodeWithText(NAME).assert(hiddenFromScreenReaders)
        onNodeWithTag(REFRESH).assertContentDescriptionEquals(NAME)
    }

    /**
     * It takes no focus and no key, and the app under it is under no layer: the control keeps the focus and is still
     * what a key reaches, and Tab goes on to the app's next control.
     */
    @Test
    fun it_takes_no_focus_and_puts_the_app_under_no_layer() = runComposeUiTest {
        var under: Boolean? = null
        setKeyboardContent {
            TestTheme {
                Toolbar()
                under = PantrixTheme.isUnderModal
            }
        }
        onNodeWithTag(REFRESH).requestFocus()
        onNodeWithTag(TOOLTIP).assertExists()
        onNodeWithTag(REFRESH).assertIsFocused()
        assertEquals(false, under)

        onNodeWithTag(REFRESH).performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag(ELSEWHERE).assertIsFocused()
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
    }

    @Test
    fun it_sits_above_its_control_with_the_style_s_gap_between_them_and_centred_on_it() = runComposeUiTest {
        setContent { TestTheme { OnThePage { NamedBox() } } }
        assertEquals(control().top - dp(GAP), tooltip().bottom)
        assertEquals(control().center.x, tooltip().center.x, absoluteTolerance = 0.5f)
    }

    @Test
    fun it_sits_on_the_side_it_is_asked_for() = runComposeUiTest {
        var side by mutableStateOf(PopoverSide.Bottom)
        setContent { TestTheme { OnThePage { NamedBox(side = side) } } }
        assertEquals(control().bottom + dp(GAP), tooltip().top)

        side = PopoverSide.End
        waitForIdle()
        assertEquals(control().right + dp(GAP), tooltip().left)
        assertEquals(control().center.y, tooltip().center.y, absoluteTolerance = 0.5f)

        side = PopoverSide.Start
        waitForIdle()
        assertEquals(control().left - dp(GAP), tooltip().right)
    }

    @Test
    fun in_a_right_to_left_layout_the_start_side_is_the_right() = runComposeUiTest {
        setContent {
            TestTheme(locale = PantrixLocale.Arabic) { OnThePage { NamedBox(side = PopoverSide.Start) } }
        }
        assertEquals(control().right + dp(GAP), tooltip().left)
    }

    @Test
    fun at_the_top_of_the_window_it_goes_below_its_control() = runComposeUiTest {
        setContent { TestTheme { OnThePage(at = DpOffset(400.dp, 0.dp)) { NamedBox() } } }
        assertEquals(control().bottom + dp(GAP), tooltip().top)
    }

    /** The margin is the style's own, and not its gap: here they are not the same. */
    @Test
    fun at_the_window_s_edge_it_keeps_the_style_s_margin() = runComposeUiTest {
        setContent { TestTheme { OnThePage(at = DpOffset(0.dp, 300.dp)) { NamedBox(text = LONG_NAME) } } }
        // Centred on a control at the window's start it would begin outside the window.
        assertEquals(page().left + dp(MARGIN), tooltip().left)
        assertEquals(control().top - dp(GAP), tooltip().bottom)
    }

    /** A name is as wide as it is, up to the style's widest: a longer one wraps there and the label grows down. */
    @Test
    fun it_is_as_wide_as_its_text_up_to_the_style_s_widest_and_wraps_there() = runComposeUiTest {
        var text by mutableStateOf(NAME)
        setContent { TestTheme { OnThePage { NamedBox(text = text) } } }
        val short = tooltip()
        assertTrue(short.width < dp(MAX_WIDTH), "a short name is as wide as the widest label")

        text = LONG_NAME
        waitForIdle()
        val long = tooltip()
        assertEquals(dp(MAX_WIDTH), long.width)
        assertTrue(long.height > short.height, "a long name did not wrap")
    }

    @Test
    fun it_pads_its_text_by_the_style() = runComposeUiTest {
        setContent { TestTheme { OnThePage { NamedBox() } } }
        val label = tooltip()
        val text = onNodeWithText(NAME).fetchSemanticsNode().boundsOnTheScreen
        assertEquals(label.left + dp(HORIZONTAL_PADDING), text.left)
        assertEquals(label.right - dp(HORIZONTAL_PADDING), text.right)
        assertEquals(label.top + dp(VERTICAL_PADDING), text.top)
        assertEquals(label.bottom - dp(VERTICAL_PADDING), text.bottom)
    }

    @Test
    fun its_text_is_set_in_the_theme_s_caption() = runComposeUiTest {
        lateinit var caption: TextStyle
        setContent {
            TestTheme {
                caption = PantrixTheme.typography.caption
                OnThePage { NamedBox() }
            }
        }
        val text = onNodeWithText(NAME).textLayout().layoutInput.style
        assertEquals(caption.fontSize, text.fontSize)
        assertEquals(caption.fontWeight, text.fontWeight)
        assertEquals(caption.lineHeight, text.lineHeight)
    }

    /**
     * It is cut to the shape its style names. A dp in from a corner is inside a corner of 2dp and outside one of 8dp,
     * on a page of four pixels to a dp.
     */
    @Test
    fun it_is_cut_to_the_style_s_shape() = runComposeUiTest {
        var shape by mutableStateOf(ShapeRole.ExtraSmall)
        setContent { ColorPage { PurpleLabel(style = TooltipStyle(shape = shape, elevation = 0.dp)) } }
        assertClose(OWN_PURPLE, drawnAs(TOOLTIP)[CORNER_PROBE_PX, CORNER_PROBE_PX], "in at a corner of 2dp")

        shape = ShapeRole.Medium
        waitForIdle()
        assertClose(COLOR_PAGE, drawnAs(TOOLTIP)[CORNER_PROBE_PX, CORNER_PROBE_PX], "in at a corner of 8dp")
    }

    /**
     * The tag is on the label as it is drawn, and a caller's modifier on the control's place, as Compose's own
     * modifiers are on what a call lays out: an alignment there places the control, and the label goes with it.
     */
    @Test
    fun the_tag_is_on_the_label_and_a_caller_s_modifier_on_the_control_s_place() = runComposeUiTest {
        var measured = IntSize.Zero
        setContent {
            TestTheme {
                Box(Modifier.fillMaxSize().testTag(PAGE)) {
                    NamedBox(modifier = Modifier.align(Alignment.BottomEnd).onSizeChanged { measured = it })
                }
            }
        }
        val control = onNodeWithTag(CONTROL).fetchSemanticsNode().boundsOnTheScreen
        assertEquals(IntSize(control.width.roundToInt(), control.height.roundToInt()), measured)
        val page = onNodeWithTag(PAGE).fetchSemanticsNode().boundsOnTheScreen
        assertEquals(page.bottomRight, control.bottomRight, "the control placed by the caller's alignment")
        val label = tooltip()
        val text = onNodeWithText(NAME).fetchSemanticsNode().boundsOnTheScreen
        assertTrue(label.contains(text.center), "the label's text is not in what is tagged")
        assertTrue(label.bottom <= control.top, "the label above its control, where the control was placed")
    }

    /** The label is placed against its control wherever that is: it goes along when the control moves. */
    @Test
    fun it_follows_its_control_as_the_content_moves() = runComposeUiTest {
        var at by mutableStateOf(DpOffset(200.dp, 300.dp))
        setContent { TestTheme { OnThePage(at = at) { NamedBox() } } }
        val before = tooltip()

        at = DpOffset(260.dp, 330.dp)
        waitForIdle()
        assertEquals(before.translate(dp(60), dp(30)), tooltip())
    }

    /**
     * A control that scrolls out of view takes its tooltip with it: the label would stand at the edge of the window,
     * beside nothing. While any of the control is in view the label goes along with it.
     *
     * The column stands 200dp down by a padding and not by an offset: what an offset moves is outside the bounds of
     * what moved it, and is never told to be in view.
     */
    @Test
    fun it_goes_when_its_control_scrolls_out_of_view() = runComposeUiTest {
        val scroll = ScrollState(initial = 0)
        setContent {
            TestTheme {
                Column(Modifier.padding(top = 200.dp).size(width = 400.dp, height = 200.dp).verticalScroll(scroll)) {
                    Spacer(Modifier.height(80.dp))
                    NamedBox()
                    Spacer(Modifier.height(SCROLL_ROOM.dp))
                }
            }
        }
        val before = tooltip()

        runOnIdle { scroll.dispatchRawDelta(dp(60)) }
        waitForIdle()
        assertEquals(before.translate(0f, -dp(60)), tooltip())

        // The control is 40dp high and stood 80dp down: 60 more and its last row has left the top of the column.
        runOnIdle { scroll.dispatchRawDelta(dp(60)) }
        waitForIdle()
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
    }

    /** The label is a layer of its own: beside its control in the window, it takes no room where the control is. */
    @Test
    fun it_takes_no_room_in_the_layout_of_its_control() = runComposeUiTest {
        lateinit var state: PantrixTooltipState
        var row = IntSize.Zero
        setContent {
            TestTheme {
                OnThePage {
                    state = rememberPantrixTooltipState()
                    Row(Modifier.onSizeChanged { row = it }) {
                        NamedBox(state = state)
                        Box(Modifier.size(20.dp).testTag(NEXT))
                    }
                }
            }
        }
        val away = row
        val next = onNodeWithTag(NEXT).fetchSemanticsNode().boundsOnTheScreen

        runOnIdle { state.show() }
        waitForIdle()
        onNodeWithTag(TOOLTIP).assertExists()
        assertEquals(away, row)
        assertEquals(next, onNodeWithTag(NEXT).fetchSemanticsNode().boundsOnTheScreen)
    }

    /** The control is laid out as its place asks: a width its place gives reaches it through the tooltip's boxes. */
    @Test
    fun the_control_is_given_the_constraints_of_its_place() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.width(240.dp), propagateMinConstraints = true) {
                    PantrixTooltip(text = NAME) { Box(Modifier.testTag(CONTROL)) }
                }
            }
        }
        // Its size as it was laid out: a box with nothing in it has no height, and no bounds in the window.
        assertEquals(dp(240).roundToInt(), onNodeWithTag(CONTROL).fetchSemanticsNode().size.width)
    }

    /** With motion on, the label is still there while it fades away, and gone once the exit has run. */
    @Test
    fun it_stays_composed_until_its_exit_has_finished() = runComposeUiTest {
        lateinit var state: PantrixTooltipState
        setContent {
            TestTheme(motion = SLOW_TO_LEAVE) {
                state = rememberPantrixTooltipState(initiallyVisible = true)
                OnThePage { NamedBox(state = state) }
            }
        }
        waitForIdle()

        mainClock.autoAdvance = false
        state.dismiss()
        advanceTimeBy(LONG_MILLIS / 2L)
        onNodeWithText(NAME).assertExists()

        advanceTimeBy(LONG_MILLIS * 2L)
        onNodeWithText(NAME).assertDoesNotExist()
    }

    /**
     * A lazy list throws a row away while it measures, once the row has scrolled out of it. A tooltip that is up in
     * that row goes with the row: its layer is thrown away inside a measuring pass and nothing breaks.
     */
    @Test
    fun a_tooltip_whose_row_a_lazy_list_throws_away_goes_with_the_row() = runComposeUiTest {
        setContent {
            TestTheme {
                LazyColumn(Modifier.offset(y = 200.dp).size(width = 400.dp, height = 200.dp).testTag(LIST)) {
                    items(count = ROWS_IN_THE_LIST) { row ->
                        Box(Modifier.height(50.dp)) { if (row == 0) NamedBox() else PantrixText(text = "Row $row") }
                    }
                }
            }
        }
        onNodeWithTag(TOOLTIP).assertExists()

        onNodeWithTag(LIST).performScrollToIndex(ROWS_IN_THE_LIST - 1)
        waitForIdle()
        onNodeWithText("Row ${ROWS_IN_THE_LIST - 1}").assertExists()
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
    }

    /**
     * A layout that composes while it measures, as `BoxWithConstraints` and the adaptive box do, throws its content
     * away inside a measuring pass when its room crosses a line. A label thrown away with it there is what Compose
     * Desktop and the web do not survive. A window that changes size is what moves that line most often, so the
     * tooltip is dropped as the window changes, in the composition before that pass, and is not back by itself.
     */
    @Test
    fun a_window_that_changes_size_drops_it_before_a_layout_that_composes_while_it_measures_can() = runComposeUiTest {
        val window = ResizableWindow(IntSize(width = 1024, height = 768))
        var width by mutableStateOf(600.dp)
        lateinit var state: PantrixTooltipState
        setContent {
            CompositionLocalProvider(LocalWindowInfo provides window) {
                TestTheme {
                    state = rememberPantrixTooltipState(initiallyVisible = true)
                    Box(Modifier.requiredWidth(width)) {
                        BoxWithConstraints {
                            if (maxWidth > 500.dp) NamedBox(state = state) else PantrixText(text = "Narrow")
                        }
                    }
                }
            }
        }
        onNodeWithTag(TOOLTIP).assertExists()

        Snapshot.withMutableSnapshot {
            window.containerSize = IntSize(width = 400, height = 768)
            width = 400.dp
        }
        waitForIdle()
        onNodeWithText("Narrow").assertExists()
        onNodeWithTag(TOOLTIP).assertDoesNotExist()

        // A third size, and not the first one back: the size the window has now is the one it is known by.
        Snapshot.withMutableSnapshot {
            window.containerSize = IntSize(width = 1100, height = 768)
            width = 600.dp
        }
        waitForIdle()
        onNodeWithTag(CONTROL).assertExists()
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        assertFalse(state.visible, "dropped with the window's size, it is still said to be up")

        // The window has its new size now: a tooltip asked for in it is shown as any other.
        runOnIdle { state.show() }
        waitForIdle()
        onNodeWithTag(TOOLTIP).assertExists()
    }

    /**
     * The size a window has now is the size it is known by. A tooltip that was dropped as the window changed, and has
     * stayed composed, is shown as any other when it is asked for in the new size.
     */
    @Test
    fun a_tooltip_asked_for_in_the_window_s_new_size_is_shown() = runComposeUiTest {
        val window = ResizableWindow(IntSize(width = 1024, height = 768))
        lateinit var state: PantrixTooltipState
        setContent {
            CompositionLocalProvider(LocalWindowInfo provides window) {
                TestTheme {
                    state = rememberPantrixTooltipState(initiallyVisible = true)
                    OnThePage { NamedBox(state = state) }
                }
            }
        }
        onNodeWithTag(TOOLTIP).assertExists()

        Snapshot.withMutableSnapshot { window.containerSize = IntSize(width = 900, height = 768) }
        waitForIdle()
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        assertFalse(state.visible, "dropped with the window's size, it is still said to be up")

        runOnIdle { state.show() }
        waitForIdle()
        onNodeWithTag(TOOLTIP).assertExists()
    }

    /**
     * The window is what it was, and the room of a layout that composes while it measures narrows across a line: a
     * pane that is dragged, a sidebar that slides in. The tooltip is thrown away with its control inside a measuring
     * pass, and goes in the next composition: the scene is never asked to close its layer while it measures.
     */
    @Test
    fun a_room_that_narrows_in_the_same_window_takes_the_tooltip_with_its_control() = runComposeUiTest {
        var width by mutableStateOf(600.dp)
        setContent { TestTheme { WhileItHasRoom(width) { NamedBox() } } }
        onNodeWithTag(TOOLTIP).assertExists()

        width = 400.dp
        waitForIdle()
        onNodeWithText(NO_ROOM_FOR_IT).assertExists()
        onNodeWithTag(TOOLTIP).assertDoesNotExist()

        width = 600.dp
        waitForIdle()
        onNodeWithTag(TOOLTIP).assertExists()
    }

    @Test
    fun a_call_s_own_style_goes_over_the_theme_s() = runComposeUiTest {
        val own = TooltipStyle(gap = 20.dp, maxWidth = 120.dp)
        setContent { TestTheme { OnThePage { NamedBox(text = LONG_NAME, style = own) } } }
        assertEquals(control().top - dp(20), tooltip().bottom)
        assertEquals(dp(120), tooltip().width)
    }

    /** The gap and the padding are air, and a denser theme has less of it. */
    @Test
    fun a_denser_theme_brings_it_closer_to_its_control() = runComposeUiTest {
        setContent { TestTheme(density = PantrixDensity.Compact) { OnThePage { NamedBox() } } }
        val compact = TooltipStyle.resolve(density = PantrixDensity.Compact)
        assertTrue(compact.gap < GAP.dp, "the gap is ${compact.gap} at the compact density")
        assertEquals(control().top - with(density) { compact.gap.toPx() }, tooltip().bottom, absoluteTolerance = 0.5f)
    }

    private fun ComposeUiTest.control(): Rect = onNodeWithTag(CONTROL).fetchSemanticsNode().boundsOnTheScreen

    private fun ComposeUiTest.tooltip(): Rect = onNodeWithTag(TOOLTIP).fetchSemanticsNode().boundsOnTheScreen

    private fun ComposeUiTest.page(): Rect = onNodeWithTag(PAGE).fetchSemanticsNode().boundsOnTheScreen

    private fun ComposeUiTest.dp(value: Int): Float = with(density) { value.dp.toPx() }

    /** Lets [millis] pass and what they led to be composed, whether or not the clock runs by itself. */
    private fun ComposeUiTest.after(millis: Long) {
        advanceTimeBy(millis)
        repeat(times = SETTLE_FRAMES) { advanceTimeByFrame() }
        waitForIdle()
    }

    /** How long Android takes a long press to be, as the named control is told it. */
    private fun ComposeUiTest.longPress(): Long {
        var millis = 0L
        onNodeWithTag(REFRESH).performTouchInput { millis = viewConfiguration.longPressTimeoutMillis }
        return millis
    }

    /**
     * Moves the pointer from the control onto its label. The label is a window of its own: Android tells the app's
     * window that the pointer has left it, over the label, which a test's pointer, the window's own, is not told.
     */
    private fun ComposeUiTest.crossOntoTheLabel() = cross(from = REFRESH, to = TOOLTIP)

    /** Moves the pointer from the label back into the app's window, onto the node tagged [tag]. */
    private fun ComposeUiTest.leaveTheLabelFor(tag: String) = cross(from = TOOLTIP, to = tag)

    /** Moves the pointer from the node tagged [from] onto the node tagged [to], in a window of its own. */
    private fun ComposeUiTest.cross(
        from: String,
        to: String
    ) {
        val there = onNodeWithTag(to).fetchSemanticsNode().boundsOnTheScreen.center
        val here = onNodeWithTag(from).fetchSemanticsNode().boundsOnTheScreen.topLeft
        // The window left sees the pointer go where it went, over the window it went to.
        onNodeWithTag(from).performMouseInput { exit(there - here) }
        onNodeWithTag(to).performMouseInput { moveTo(center) }
    }

    /** A finger held on the named control until its tooltip is up, and lifted. */
    private fun ComposeUiTest.holdUntilItIsUp() {
        onNodeWithTag(REFRESH).performTouchInput { longClick() }
        after(SETTLE)
        onNodeWithTag(TOOLTIP).assertExists()
    }

    private fun ComposeUiTest.hoverUntilItIsUp() {
        onNodeWithTag(REFRESH).performMouseInput { moveTo(center) }
        after(REST + EARLY)
        onNodeWithTag(TOOLTIP).assertExists()
    }

    // What a tooltip is on Android: a window of its own that takes neither the keyboard nor back, and whose test
    // tags are shown to automation. On a phone's screen, 400 by 800dp at a pixel to a dp.

    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun its_window_is_put_above_the_control_and_centred_on_it() = runComposeUiTest {
        setContent { Themed { OnAPhone { NamedControl() } } }
        waitForIdle()
        val control = control()
        val window = tooltipsWindow()
        val params = window.layoutParams as WindowManager.LayoutParams
        assertEquals(control.top.toInt() - GAP - window.height, params.y)
        // In whole pixels, as it is placed: half of what the control is wider than the label, from the control's left.
        assertEquals(control.left.toInt() + (control.width.toInt() - window.width) / 2, params.x)
    }

    /** The window is never the one with the keyboard: the app's focus and its keys stay the app's. */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun its_window_does_not_take_the_keyboard() = runComposeUiTest {
        setContent { Themed { OnAPhone { NamedControl() } } }
        waitForIdle()
        assertEquals(
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            tooltipsWindow().flags() and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        )
    }

    /**
     * A popup that has the back button asks to be dismissed by it. A tooltip does not have it: handed the keys all the
     * same, it asks for nothing.
     */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun back_and_escape_are_not_the_tooltip_s() = runComposeUiTest {
        lateinit var state: PantrixTooltipState
        setContent {
            Themed {
                state = rememberPantrixTooltipState(initiallyVisible = true)
                OnAPhone { NamedControl(state) }
            }
        }
        waitForIdle()
        runOnUiThread {
            tooltipsWindow().press(KeyEvent.KEYCODE_BACK)
            tooltipsWindow().press(KeyEvent.KEYCODE_ESCAPE)
        }
        settle()
        assertTrue(state.visible, "back or Escape put the tooltip away")
        onNodeWithTag(TOOLTIP).assertExists()
    }

    /**
     * The platform tells a window that is watching of a press outside it, and gives the press to the window it landed
     * in all the same. The tooltip goes, and takes nothing of that press.
     */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun a_press_the_platform_says_was_outside_it_puts_it_away() = runComposeUiTest {
        lateinit var state: PantrixTooltipState
        setContent {
            Themed {
                state = rememberPantrixTooltipState(initiallyVisible = true)
                OnAPhone { NamedControl(state) }
            }
        }
        waitForIdle()
        assertTrue(state.visible, "the tooltip is not up to begin with")
        runOnUiThread { tooltipsWindow().pressOutside() }
        settle()
        assertFalse(state.visible, "a press outside left the tooltip up")
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
    }

    /**
     * The theme marks the root of the app's window so that UI Automator sees the test tags as resource ids. A tooltip
     * is another window: its tag is seen because the tooltip marks its own root.
     */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun the_test_tags_in_the_tooltip_are_shown_to_automation() = runComposeUiTest {
        setContent { Themed { OnAPhone { NamedControl() } } }
        onAllNodes(SHOWS_TAGS_TO_AUTOMATION and hasAnyAncestor(isPopup()), useUnmergedTree = true).assertCountEquals(1)
    }

    /** Where the theme shows no tags, the tooltip shows none either. */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun a_tooltip_in_a_theme_that_shows_no_tags_shows_none() = runComposeUiTest {
        setContent { Themed(testTagPolicy = TestTagPolicy.Off) { OnAPhone { NamedControl() } } }
        onNode(isPopup()).assertExists()
        onAllNodes(SHOWS_TAGS_TO_AUTOMATION, useUnmergedTree = true).assertCountEquals(0)
    }

    /** The tooltip's own window: the view Android's window manager was handed, which holds what the label draws. */
    private fun ComposeUiTest.tooltipsWindow(): View {
        val root = onNode(isPopup()).fetchSemanticsNode().root as ViewRootForTest
        return root.view.parent as View
    }

    /**
     * Lets what was asked be composed and the window be told: a frame and a look at the tree, a few times over. Here a
     * frame alone does not run the work it set going.
     */
    private fun ComposeUiTest.settle() {
        repeat(times = FRAMES_TO_SETTLE) {
            mainClock.advanceTimeByFrame()
            onNodeWithTag(CONTROL).assertExists()
        }
    }

    private fun View.flags(): Int = (layoutParams as WindowManager.LayoutParams).flags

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

/** The window as a page, with [content] placed [at] a point of it: a control with room around it on every side. */
@Composable
private fun OnThePage(
    at: DpOffset = DpOffset(400.dp, 300.dp),
    content: @Composable () -> Unit
) {
    Box(Modifier.fillMaxSize().testTag(PAGE)) {
        Box(Modifier.offset(at.x, at.y)) { content() }
    }
}

/**
 * A page with two controls far apart: an icon button that a tooltip names, in the middle of the window, and a button
 * at the window's corner for what happens somewhere else.
 *
 * With [touch] the window is in touch mode, as it is under a finger on a phone. A test scene starts in keyboard mode
 * and a finger does not take it out, and there a press that leaves the focus on the button is the keyboard's focus.
 */
@Composable
private fun Toolbar(
    touch: Boolean = false,
    enabled: Boolean = true,
    state: PantrixTooltipState = rememberPantrixTooltipState(),
    style: TooltipStyle? = null,
    onRefresh: () -> Unit = {},
    onElsewhere: () -> Unit = {}
) {
    if (touch) {
        val inputModeManager = LocalInputModeManager.current
        SideEffect { inputModeManager.requestInputMode(InputMode.Touch) }
    }
    Box(Modifier.fillMaxSize().testTag(PAGE)) {
        PantrixButton(text = "Elsewhere", onClick = onElsewhere, tagKey = "elsewhere")
        Box(Modifier.offset(x = 400.dp, y = 300.dp)) {
            PantrixTooltip(text = NAME, enabled = enabled, state = state, style = style, tagKey = "refresh") {
                PantrixIconButton(
                    imageVector = PantrixIcons.Refresh,
                    contentDescription = NAME,
                    onClick = onRefresh,
                    tagKey = "refresh"
                )
            }
        }
    }
}

/** The icon button of [Toolbar] with its tooltip, for a place of the test's own. */
@Composable
private fun NamedIconButton() {
    PantrixTooltip(text = NAME, tagKey = "refresh") {
        PantrixIconButton(
            imageVector = PantrixIcons.Refresh,
            contentDescription = NAME,
            onClick = {},
            tagKey = "refresh"
        )
    }
}

/** Two buttons side by side in the middle of the page, each with a tooltip of its own. */
@Composable
private fun TwoNamedButtons() {
    Box(Modifier.fillMaxSize().testTag(PAGE).focusable()) {
        Row(
            modifier = Modifier.offset(x = 300.dp, y = 300.dp),
            horizontalArrangement = Arrangement.spacedBy(40.dp)
        ) {
            PantrixTooltip(text = "One", tagKey = "first") {
                PantrixButton(text = "First", onClick = {}, tagKey = "first")
            }
            PantrixTooltip(text = "Two", tagKey = "second") {
                PantrixButton(text = "Second", onClick = {}, tagKey = "second")
            }
        }
    }
}

/** The page of [Toolbar] with a popover that the named icon button opens, as a button for more does. */
@Composable
private fun ToolbarWithAPopover(
    open: Boolean,
    onOpen: (Boolean) -> Unit,
    touch: Boolean = false
) {
    if (touch) {
        val inputModeManager = LocalInputModeManager.current
        SideEffect { inputModeManager.requestInputMode(InputMode.Touch) }
    }
    Box(Modifier.fillMaxSize().testTag(PAGE)) {
        PantrixButton(text = "Elsewhere", onClick = {}, tagKey = "elsewhere")
        Box(Modifier.offset(x = 400.dp, y = 300.dp)) {
            PantrixPopover(
                visible = open,
                onDismissRequest = { onOpen(false) },
                anchor = {
                    PantrixTooltip(text = NAME, tagKey = "refresh") {
                        PantrixIconButton(
                            imageVector = PantrixIcons.Refresh,
                            contentDescription = NAME,
                            onClick = { onOpen(true) },
                            tagKey = "refresh"
                        )
                    }
                },
                tagKey = "more"
            ) {
                PantrixText(text = "Rename, move or delete.")
            }
        }
    }
}

/**
 * A tooltip that is up from the start unless a test gives its state, on a plain control of 100 by 40dp, which adds
 * what reaches it to [heard] where a test gives one.
 */
@SuppressLint("ModifierParameter") // The helper's own modifier, given by name where a test needs it.
@Composable
private fun NamedBox(
    text: String = NAME,
    side: PopoverSide = PopoverSide.Top,
    state: PantrixTooltipState = rememberPantrixTooltipState(initiallyVisible = true),
    style: TooltipStyle? = null,
    modifier: Modifier = Modifier,
    heard: MutableList<Boolean>? = null
) {
    PantrixTooltip(text = text, modifier = modifier, side = side, state = state, style = style, tagKey = "refresh") {
        Box(Modifier.size(width = 100.dp, height = 40.dp).testTag(CONTROL).hearingPresses(heard))
    }
}

/**
 * Every pointer event that reaches this modifier is added to [heard], where there is one, as whether it came already
 * taken: consumed by something above it before this heard of it.
 */
private fun Modifier.hearingPresses(heard: MutableList<Boolean>?): Modifier = if (heard == null) {
    this
} else {
    pointerInput(heard) {
        awaitPointerEventScope {
            while (true) {
                heard += awaitPointerEvent().changes.all { it.isConsumed }
            }
        }
    }
}

/** A tooltip that is up below its control, filled with a colour no theme has: for looking at how it is drawn. */
@Composable
private fun PurpleLabel(style: TooltipStyle) {
    Box(Modifier.padding(start = 40.dp)) {
        PantrixTooltip(
            text = NAME,
            side = PopoverSide.Bottom,
            state = rememberPantrixTooltipState(initiallyVisible = true),
            style = style,
            colors = TooltipColors(container = OWN_PURPLE),
            tagKey = "refresh"
        ) {
            Box(Modifier.size(width = 40.dp, height = 24.dp))
        }
    }
}

/** A window whose size the test sets, as Android sets the real one's. */
private class ResizableWindow(size: IntSize) : WindowInfo {
    override var containerSize: IntSize by mutableStateOf(size)

    override val isWindowFocused: Boolean get() = true
}

/** Every key that goes down and reaches this modifier is added to [heard]: the keys the tooltip did not take. */
private fun Modifier.hearingKeys(heard: MutableList<Key>): Modifier = onKeyEvent { event ->
    if (event.type == KeyEventType.KeyDown) heard += event.key
    false
}

private const val PAGE = "page"
private const val LIST = "list"
private const val CONTROL = "control"
private const val NEXT = "next"
private const val TOOLTIP = "Tooltip_refresh"
private const val TOOLTIP_OF_FIRST = "Tooltip_first"
private const val TOOLTIP_OF_SECOND = "Tooltip_second"
private const val POPOVER = "Popover_more"
private const val REFRESH = "IconButton_refresh"
private const val ELSEWHERE = "Button_elsewhere"
private const val FIELD = "TextField_iban"
private const val FIRST = "Button_first"
private const val SECOND = "Button_second"
private const val NAME = "Refresh"
private const val LONG_NAME = "Refresh the list of everything that was delivered to this address since last Tuesday"
private const val ROWS_IN_THE_LIST = 60

/** A point of the page with nothing on it, as a share of the page's width and height: towards its far corner. */
private const val EMPTY_PART = 0.9f

/** How far a finger travels in the test of a press that is no tap: well past any touch slop. */
private const val TRAVEL = 200f

/** How far past its end the scrolling column's content runs, in dp. */
private const val SCROLL_ROOM = 600

/** Android's preset, in dp and milliseconds. */
private const val GAP = 4
private const val MARGIN = 8
private const val MAX_WIDTH = 200
private const val HORIZONTAL_PADDING = 8
private const val VERTICAL_PADDING = 4
private const val REST = 400L

/** How long before a moment a test looks, to see that what is due then has not happened yet. */
private const val EARLY = 80L

/** Long enough for what a press led to at once to be composed. */
private const val SETTLE = 50L

/** How far in from a corner, along both axes, the shape is looked at: a dp on a page of four pixels to a dp. */
private const val CORNER_PROBE_PX = 4

/** More frames than a press takes to open a popover, and its tooltip to come and go if it came at all. */
private const val FRAMES_TO_OPEN = 12

/** The frames a layer takes to show what it holds once it is asked for. */
private const val SETTLE_FRAMES = 2

private const val LONG_MILLIS = 400
private val SLOW_TO_LEAVE = PantrixMotion(fast = LONG_MILLIS, normal = 30, slow = 30)

/** Pantrix's light theme with motion off, so that the tooltip is there at once. */
@Composable
private fun Themed(
    testTagPolicy: TestTagPolicy = TestTagPolicy.Stable,
    content: @Composable () -> Unit
) {
    PantrixTheme(
        darkTheme = false,
        motion = PantrixMotion(reduceMotion = true),
        testTagPolicy = testTagPolicy,
        content = content
    )
}

/** The window as a page, with [content] placed at a point of it that has room on every side. */
@Composable
private fun OnAPhone(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.offset(x = 150.dp, y = 200.dp)) { content() }
    }
}

/** A tooltip that is up from the start, on a control of 100 by 40dp. */
@Composable
private fun NamedControl(state: PantrixTooltipState = rememberPantrixTooltipState(initiallyVisible = true)) {
    PantrixTooltip(text = "Refresh", state = state, tagKey = "refresh") {
        Box(Modifier.size(width = 100.dp, height = 40.dp).testTag(CONTROL))
    }
}

/** A node that shows the test tags under it to Android's automation, as resource ids. */
@OptIn(ExperimentalComposeUiApi::class)
private val SHOWS_TAGS_TO_AUTOMATION =
    SemanticsMatcher.expectValue(SemanticsPropertiesAndroid.TestTagsAsResourceId, true)

private const val FRAMES_TO_SETTLE = 4
