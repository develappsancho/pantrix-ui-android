package com.pantrixui.android.components

import android.view.WindowManager
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.overlay.modal.ModalDismissal
import com.pantrixui.android.components.overlay.modal.ModalHost
import com.pantrixui.android.components.overlay.modal.ModalPlacement
import com.pantrixui.android.components.overlay.modal.ModalPointer
import com.pantrixui.android.components.overlay.modal.fillingTheWindow
import com.pantrixui.android.components.overlay.modal.placedAt
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowDialog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * What every modal overlay takes from [ModalHost], on Compose's `Dialog` underneath it, a window of its own.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ModalTest {
    @Test
    fun nothing_is_composed_while_hidden() = runComposeUiTest {
        setContent { Harness(visible = false) }
        untilShown()
        onNode(isDialog()).assertDoesNotExist()
        onNodeWithTag(FIRST).assertDoesNotExist()
    }

    @Test
    fun the_content_is_a_dialog_with_its_pane_title() = runComposeUiTest {
        setContent { Harness(visible = true) }
        untilShown()
        onNode(isDialog()).assertExists()
        onNode(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, PANE_TITLE)).assertExists()
    }

    @Test
    fun a_modal_given_no_title_announces_none() = runComposeUiTest {
        setContent { Harness(visible = true, paneTitle = null) }
        untilShown()
        onNodeWithTag(FIRST).assertExists()
        onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.PaneTitle)).assertDoesNotExist()
    }

    /** The content sits in the middle of the window, which is the whole scene. */
    @Test
    fun the_content_sits_in_the_middle_of_the_window() = runComposeUiTest {
        setContent { Harness(visible = true) }
        untilShown()
        val window = onNode(isDialog()).getUnclippedBoundsInRoot()
        val content = onNodeWithTag(CONTENT).getUnclippedBoundsInRoot()
        assertEquals((window.left + window.right) / 2, (content.left + content.right) / 2)
        assertEquals((window.top + window.bottom) / 2, (content.top + content.bottom) / 2)
    }

    /** Content that would fill the window stops the margin short of each of its edges. */
    @Test
    fun the_margin_is_kept_clear_around_content_as_large_as_the_window() = runComposeUiTest {
        setContent { Harness(visible = true, fill = true) }
        untilShown()
        val window = onNode(isDialog()).getUnclippedBoundsInRoot()
        val content = onNodeWithTag(CONTENT).getUnclippedBoundsInRoot()
        assertEquals(window.left + MARGIN, content.left)
        assertEquals(window.top + MARGIN, content.top)
        assertEquals(window.right - MARGIN, content.right)
        assertEquals(window.bottom - MARGIN, content.bottom)
    }

    /**
     * A window with no size yet measures what it holds with no bound. The modal's room then reaches the far corner of
     * its part, and the part is where it is.
     */
    @Test
    fun a_window_with_no_size_yet_holds_the_room_to_its_part_s_far_corner() = runComposeUiTest {
        var room = IntSize.Zero
        setContent {
            Layout(content = { Box(Modifier.placedAt(PART).testTag(CONTENT)) }) { measurables, _ ->
                val placeable = measurables.single().measure(Constraints())
                room = IntSize(placeable.width, placeable.height)
                layout(placeable.width, placeable.height) { placeable.place(0, 0) }
            }
        }
        untilShown()
        assertEquals(IntSize(PART.right, PART.bottom), room)
        assertEquals(
            Rect(PART.left.toFloat(), PART.top.toFloat(), PART.right.toFloat(), PART.bottom.toFloat()),
            onNodeWithTag(CONTENT).fetchSemanticsNode().boundsInRoot
        )
    }

    /** In a window with no size the modal is as large as the window, and elsewhere as large as the room it is given. */
    @Test
    fun a_modal_in_a_window_with_no_size_is_as_large_as_the_window() = runComposeUiTest {
        val sizes = mutableListOf<IntSize>()
        setContent {
            Layout(content = { repeat(2) { Box(Modifier.fillingTheWindow(WINDOW)) } }) { measurables, _ ->
                val rooms = listOf(Constraints(), Constraints(maxWidth = ROOM.width, maxHeight = ROOM.height))
                val sized = measurables.zip(rooms) { measurable, room -> measurable.measure(room) }
                sizes.clear()
                sized.forEach { sizes += IntSize(it.width, it.height) }
                layout(0, 0) {}
            }
        }
        untilShown()
        assertEquals(listOf(WINDOW, ROOM), sizes)
    }

    /** The scrim is laid over all of the window in the colour it is given, the corner farthest from the content too. */
    @Test
    fun the_scrim_covers_the_window_in_its_colour() = runComposeUiTest {
        setContent { Harness(visible = true, scrimColor = OWN_PURPLE) }
        untilShown()
        val drawn = onNode(isDialog()).captureToImage().toPixelMap()
        assertEquals(OWN_PURPLE, drawn[1, 1])
        assertEquals(OWN_PURPLE, drawn[drawn.width - 2, drawn.height - 2])
    }

    @Test
    fun a_click_on_the_scrim_asks_to_dismiss() = runComposeUiTest {
        val reasons = mutableListOf<ModalDismissal>()
        setContent { Harness(visible = true, onDismissRequest = { reasons += it }) }
        untilShown()
        onNode(isDialog()).performTouchInput { click(Offset(1f, 1f)) }
        assertEquals(listOf(ModalDismissal.Scrim), reasons)
    }

    @Test
    fun a_click_in_the_margin_right_beside_the_content_asks_to_dismiss() = runComposeUiTest {
        val reasons = mutableListOf<ModalDismissal>()
        setContent { Harness(visible = true, onDismissRequest = { reasons += it }) }
        untilShown()
        // A few pixels left of the content: inside the margin, which is scrim and not content.
        onNodeWithTag(CONTENT).performTouchInput { click(Offset(-4f, centerY)) }
        assertEquals(listOf(ModalDismissal.Scrim), reasons)
    }

    @Test
    fun a_click_on_the_content_does_not_dismiss() = runComposeUiTest {
        var dismissed = 0
        setContent { Harness(visible = true, onDismissRequest = { dismissed++ }) }
        untilShown()
        onNodeWithTag(CONTENT).performTouchInput { click(centerRight) }
        assertEquals(0, dismissed)
    }

    @Test
    fun a_click_on_the_scrim_does_nothing_when_the_scrim_does_not_dismiss() = runComposeUiTest {
        var dismissed = 0
        setContent { Harness(visible = true, dismissOnScrimClick = false, onDismissRequest = { dismissed++ }) }
        untilShown()
        onNode(isDialog()).performTouchInput { click(Offset(1f, 1f)) }
        assertEquals(0, dismissed)
    }

    /** One action, called by the theme's word for closing, and reached after the content has been read. */
    @Test
    fun the_scrim_is_one_close_action_for_a_screen_reader() = runComposeUiTest {
        var dismissed = 0
        setContent { Harness(visible = true, onDismissRequest = { dismissed++ }) }
        untilShown()
        val close = onNode(hasContentDescription("Close") and hasClickAction())
        close.assert(SemanticsMatcher.expectValue(SemanticsProperties.TraversalIndex, 1f))
        close.performSemanticsAction(SemanticsActions.OnClick)
        assertEquals(1, dismissed)
    }

    @Test
    fun the_scrim_s_action_is_named_in_the_theme_s_language() = runComposeUiTest {
        setContent { Harness(visible = true, locale = PantrixLocale.Turkish) }
        untilShown()
        onNode(hasContentDescription("Kapat") and hasClickAction()).assertExists()
    }

    @Test
    fun a_scrim_that_does_not_dismiss_is_hidden_from_a_screen_reader() = runComposeUiTest {
        setContent { Harness(visible = true, dismissOnScrimClick = false) }
        untilShown()
        onNode(hasContentDescription("Close")).assertDoesNotExist()
    }

    @Test
    fun escape_asks_to_dismiss() = runComposeUiTest {
        val reasons = mutableListOf<ModalDismissal>()
        setKeyboardContent { Harness(visible = true, onDismissRequest = { reasons += it }) }
        untilShown()
        onNodeWithTag(FIRST).requestFocus()
        onNodeWithTag(FIRST).performKeyInput { pressKey(Key.Escape) }
        assertEquals(listOf(ModalDismissal.Back), reasons)
    }

    /** Another key is the content's own: it closes nothing. */
    @Test
    fun a_key_that_is_not_escape_does_not_dismiss() = runComposeUiTest {
        var dismissed = 0
        setContent { Harness(visible = true, onDismissRequest = { dismissed++ }) }
        untilShown()
        onNodeWithTag(FIRST).performKeyInput { pressKey(Key.A) }
        assertEquals(0, dismissed)
    }

    @Test
    fun a_keyboard_user_starts_on_the_first_control() = runComposeUiTest {
        setKeyboardContent { Harness(visible = true) }
        untilShown()
        onNodeWithTag(FIRST).assertIsFocused()
    }

    /**
     * The first control is the first as the content is laid out, which need not be the first it composes: where the
     * one composed second stands above the other, that one is where a keyboard user starts.
     */
    @Test
    fun the_first_control_is_the_first_as_they_are_placed() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                ModalHost(
                    visible = true,
                    onDismissRequest = {},
                    scrimColor = Color.Black,
                    placement = ModalPlacement.Center,
                    margin = PaddingValues(MARGIN),
                    dismissOnScrimClick = true,
                    dismissOnBack = true,
                    paneTitle = null
                ) {
                    Box(Modifier.size(width = 48.dp, height = 120.dp)) {
                        Box(Modifier.offset(y = 72.dp).size(48.dp).testTag(SECOND).clickable {})
                        Box(Modifier.size(48.dp).testTag(FIRST).clickable {})
                    }
                }
            }
        }
        untilShown()
        onNodeWithTag(FIRST).assertIsFocused()
        onNodeWithTag(SECOND).assertIsNotFocused()
    }

    /**
     * By touch the focus stays where it was: focus on a text field would raise the software keyboard. A phone starts
     * in touch mode; a test scene starts in the keyboard's, so the test asks for the other.
     */
    @Test
    fun a_modal_opened_by_touch_takes_no_focus() = runComposeUiTest {
        var byTouch: Boolean? = null
        setContent {
            val inputMode = LocalInputModeManager.current
            SideEffect { byTouch = inputMode.requestInputMode(InputMode.Touch) }
            Harness(visible = true)
        }
        untilShown()
        assertEquals(true, byTouch, "the scene is in touch mode")
        onNodeWithTag(FIRST).assertIsNotFocused()
        onNodeWithTag(SECOND).assertIsNotFocused()
    }

    @Test
    fun escape_right_after_opening_asks_to_dismiss() = runComposeUiTest {
        var dismissed = 0
        setKeyboardContent { Harness(visible = true, onDismissRequest = { dismissed++ }) }
        untilShown()
        onNodeWithTag(CONTENT).performKeyInput { pressKey(Key.Escape) }
        assertEquals(1, dismissed)
    }

    @Test
    fun escape_does_nothing_when_back_does_not_dismiss() = runComposeUiTest {
        var dismissed = 0
        setContent { Harness(visible = true, dismissOnBack = false, onDismissRequest = { dismissed++ }) }
        untilShown()
        onNodeWithTag(FIRST).requestFocus()
        onNodeWithTag(FIRST).performKeyInput { pressKey(Key.Escape) }
        assertEquals(0, dismissed)
    }

    @Test
    fun tab_cycles_through_the_content_and_never_reaches_the_app() = runComposeUiTest {
        setKeyboardContent { Harness(visible = true) }
        untilShown()
        onNodeWithTag(FIRST).requestFocus()
        onNodeWithTag(FIRST).performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag(SECOND).assertIsFocused()
        onNodeWithTag(SECOND).performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag(FIRST).assertIsFocused()
        onNodeWithTag(APP).assertIsNotFocused()
    }

    /**
     * The app behind takes no click while the modal is shown: the modal's window lies over the whole of the app's and
     * takes every touch on it, as a dialog's window does. A test hands a touch to the window of the node it names, past
     * any window over it, so what is held here is the window: as large as the screen, touchable and touch modal.
     */
    @Test
    fun the_app_behind_takes_no_click_while_the_modal_is_shown() = runComposeUiTest {
        setContent { Harness(visible = true) }
        untilShown()
        val window = checkNotNull(ShadowDialog.getLatestDialog().window)
        val flags = window.attributes.flags
        assertEquals(0, flags and WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, "a touch outside it is its own")
        assertEquals(0, flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE, "it takes touches")
        val screen = InstrumentationRegistry.getInstrumentation().targetContext.resources.displayMetrics
        val covered = onNode(isDialog()).fetchSemanticsNode().size
        val whole = IntSize(screen.widthPixels, screen.heightPixels)
        assertEquals(whole, covered, "the modal's window is the whole screen")
    }

    @Test
    fun the_modal_leaves_once_hidden() = runComposeUiTest {
        var visible by mutableStateOf(true)
        setContent { Harness(visible = visible) }
        untilShown()
        onNodeWithTag(FIRST).assertExists()
        visible = false
        waitForIdle()
        onNodeWithTag(FIRST).assertDoesNotExist()
        onNode(isDialog()).assertDoesNotExist()
    }

    /** The modal never hides itself: asked to close, it stays until the caller says it is no longer visible. */
    @Test
    fun a_modal_asked_to_close_stays_until_it_is_hidden() = runComposeUiTest {
        var asked = 0
        setContent { Harness(visible = true, onDismissRequest = { asked++ }) }
        untilShown()
        onNode(isDialog()).performTouchInput { click(Offset(1f, 1f)) }
        waitForIdle()
        assertEquals(1, asked)
        onNodeWithTag(FIRST).assertExists()
    }

    /**
     * With motion on, the content is still there while it fades away, and gone once the exit has run: hidden and
     * shown again within one exit, the same modal comes back.
     */
    @Test
    fun the_content_stays_composed_until_its_exit_has_finished() = runComposeUiTest {
        var visible by mutableStateOf(true)
        setContent { Harness(visible = visible, motion = SLOW_TO_LEAVE) }
        untilShown()
        waitForIdle()
        onNodeWithTag(FIRST).assertExists()

        mainClock.autoAdvance = false
        visible = false
        advanceTimeBy(EXIT_MILLIS / 2L)
        onNodeWithTag(FIRST).assertExists()

        advanceTimeBy(EXIT_MILLIS * 2L)
        onNodeWithTag(FIRST).assertDoesNotExist()
    }

    /**
     * The scrim fades in over the theme's normal duration: half way through it the app still shows through, and at
     * the end the scrim's colour alone is there.
     */
    @Test
    fun the_scrim_fades_in_over_the_theme_s_normal_duration() = runComposeUiTest {
        var visible by mutableStateOf(false)
        setContent { Harness(visible = visible, scrimColor = OWN_PURPLE, motion = SLOW_TO_ENTER) }
        untilShown()
        waitForIdle()

        mainClock.autoAdvance = false
        visible = true
        untilShown()
        // The window's first frames, and then half of the enter.
        repeat(times = FIRST_FRAMES) { advanceTimeByFrame() }
        advanceTimeBy(ENTER_MILLIS / 2L)
        val halfWay = onNode(isDialog()).captureToImage().toPixelMap()[1, 1]
        assertTrue(halfWay != OWN_PURPLE, "the scrim is all there half way through its enter")

        advanceTimeBy(ENTER_MILLIS * 2L)
        assertEquals(OWN_PURPLE, onNode(isDialog()).captureToImage().toPixelMap()[1, 1])
    }

    /** With motion reduced nothing moves: the modal is all there in its first frames. */
    @Test
    fun with_motion_reduced_the_modal_is_there_at_once() = runComposeUiTest {
        var visible by mutableStateOf(false)
        val still = SLOW_TO_ENTER.copy(reduceMotion = true)
        setContent { Harness(visible = visible, scrimColor = OWN_PURPLE, motion = still) }
        untilShown()
        waitForIdle()

        mainClock.autoAdvance = false
        visible = true
        untilShown()
        repeat(times = FIRST_FRAMES) { advanceTimeByFrame() }
        assertEquals(OWN_PURPLE, onNode(isDialog()).captureToImage().toPixelMap()[1, 1])
    }

    @Test
    fun focus_returns_to_the_app_once_the_modal_closes() = runComposeUiTest {
        var visible by mutableStateOf(false)
        setKeyboardContent { Harness(visible = visible) }
        untilShown()
        onNodeWithTag(APP).requestFocus()
        visible = true
        untilShown()
        waitForIdle()
        onNodeWithTag(FIRST).requestFocus()
        visible = false
        waitForIdle()
        onNodeWithTag(APP).assertIsFocused()
    }

    /**
     * Under a modal the focus stays where it was, so that it is there again when the modal closes. But what lies under
     * one takes no key, and does not look as if it did: the ring around it is not drawn until the modal has closed.
     */
    @Test
    fun the_focus_ring_of_what_lies_under_a_modal_is_not_drawn() = runComposeUiTest {
        var visible by mutableStateOf(false)
        setKeyboardContent { AppWithAButton(modal = visible) }
        untilShown()
        onNodeWithTag(OPENER).requestFocus()
        assertTrue(drawnAs(PAGE).shows(LIGHT_THEME.focusRing), "no ring around the focused button")

        visible = true
        untilShown()
        waitForIdle()
        onNodeWithTag(OPENER).assertIsFocused()
        assertFalse(drawnAs(PAGE).shows(LIGHT_THEME.focusRing), "a ring under the modal")

        visible = false
        waitForIdle()
        assertTrue(drawnAs(PAGE).shows(LIGHT_THEME.focusRing), "no ring once the modal has closed")
    }

    @Test
    fun a_control_in_the_modal_shows_its_focus_ring() = runComposeUiTest {
        setKeyboardContent { AppWithAButton(modal = true) { ButtonInAModal() } }
        untilShown()
        onNodeWithTag(IN_THE_MODAL).assertIsFocused()
        assertTrue(drawnAs(AROUND_IT).shows(LIGHT_THEME.focusRing), "no ring around the modal's first control")
    }

    /**
     * A text field shows the focus by its border and its caret, and not by a ring: under a modal it shows neither,
     * and both are back when the modal has closed.
     */
    @Test
    fun a_text_field_under_a_modal_is_drawn_at_rest() = runComposeUiTest {
        var visible by mutableStateOf(false)
        setContent {
            TestTheme {
                Box(Modifier.size(400.dp).testTag(PAGE)) {
                    PantrixTextField(state = rememberTextFieldState("Ada"), tagKey = "name")
                    ModalThatDrawsNothing(visible = visible) { Box(Modifier.size(48.dp)) }
                }
            }
        }
        untilShown()
        onNodeWithTag(FIELD).requestFocus()
        waitForIdle()
        assertTrue(drawnAs(FIELD).shows(LIGHT_THEME.primary.color), "the field with the focus is drawn at rest")

        visible = true
        untilShown()
        waitForIdle()
        onNodeWithTag(FIELD).assertIsFocused()
        assertFalse(drawnAs(FIELD).shows(LIGHT_THEME.primary.color), "the focus's colour under the modal")

        visible = false
        waitForIdle()
        assertTrue(drawnAs(FIELD).shows(LIGHT_THEME.primary.color), "no focus once the modal has closed")
    }

    /** A modal opened from a modal lies over it, and the first one's ring is not drawn under the second. */
    @Test
    fun a_modal_under_another_shows_no_focus_ring_either() = runComposeUiTest {
        var second by mutableStateOf(false)
        setKeyboardContent {
            AppWithAButton(modal = true) {
                ButtonInAModal()
                ModalThatDrawsNothing(visible = second) { Box(Modifier.size(48.dp)) }
            }
        }
        untilShown()
        assertTrue(drawnAs(AROUND_IT).shows(LIGHT_THEME.focusRing), "no ring around the modal's first control")

        second = true
        waitForIdle()
        assertFalse(drawnAs(AROUND_IT).shows(LIGHT_THEME.focusRing), "a ring under the second modal")

        second = false
        waitForIdle()
        assertTrue(drawnAs(AROUND_IT).shows(LIGHT_THEME.focusRing), "no ring once the second modal has closed")
    }

    /**
     * What a component tags is the content itself. Its bounds end where the content does: the margin around it is
     * scrim, and no part of the tagged node, so a press at the node's very edge is a press on the content.
     */
    @Test
    fun a_modifier_is_the_content_s_own_inside_its_margin() = runComposeUiTest {
        var dismissed = 0
        setContent {
            TestTheme {
                ModalHost(
                    visible = true,
                    onDismissRequest = { dismissed++ },
                    scrimColor = Color.Black,
                    placement = ModalPlacement.Center,
                    margin = PaddingValues(MARGIN),
                    dismissOnScrimClick = true,
                    dismissOnBack = true,
                    paneTitle = PANE_TITLE,
                    modifier = Modifier.testTag(TAGGED)
                ) {
                    Box(Modifier.size(200.dp).testTag(CONTENT))
                }
            }
        }
        untilShown()
        waitForIdle()
        val content = onNodeWithTag(CONTENT).getUnclippedBoundsInRoot()
        assertEquals(content, onNodeWithTag(TAGGED).getUnclippedBoundsInRoot())
        onNodeWithTag(TAGGED).performTouchInput { click(Offset(1f, 1f)) }
        assertEquals(0, dismissed)
        // The node that is tagged is the one that carries the modal's name: one node for a screen reader.
        onNodeWithTag(TAGGED).assert(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, PANE_TITLE))
    }

    /**
     * Content that follows the finger does not see it move, so the window measures how fast it lifts: a pointer that
     * crosses 150 pixels in 150ms lifts at 1000 a second, and one that rests before it lifts at none.
     */
    @Test
    fun the_window_measures_how_fast_a_pointer_is_moving_as_it_lifts() = runComposeUiTest {
        val pointer = ModalPointer()
        setContent {
            TestTheme { ModalThatDrawsNothing(pointer = pointer) { Box(Modifier.size(300.dp).testTag(CONTENT)) } }
        }
        untilShown()
        waitForIdle()
        onNodeWithTag(CONTENT).performTouchInput {
            swipe(start = center, end = center + Offset(0f, FLICK), durationMillis = FLICK_MILLIS)
        }
        assertEquals(FLICK_SPEED, pointer.releaseVelocity.y, absoluteTolerance = FLICK_SPEED / 20)
        assertEquals(0f, pointer.releaseVelocity.x, absoluteTolerance = 1f)

        onNodeWithTag(CONTENT).performTouchInput {
            swipe(start = center, end = center - Offset(FLICK, 0f), durationMillis = FLICK_MILLIS)
        }
        assertEquals(-FLICK_SPEED, pointer.releaseVelocity.x, absoluteTolerance = FLICK_SPEED / 20)

        onNodeWithTag(CONTENT).performTouchInput { slowDrag(Offset(0f, FLICK)) }
        assertEquals(Velocity.Zero, pointer.releaseVelocity)
    }

    /** The speed is the lift's: from the moment the next press starts it is none, whatever the last one lifted at. */
    @Test
    fun the_speed_of_the_last_lift_is_gone_once_a_pointer_goes_down_again() = runComposeUiTest {
        val pointer = ModalPointer()
        setContent {
            TestTheme { ModalThatDrawsNothing(pointer = pointer) { Box(Modifier.size(300.dp).testTag(CONTENT)) } }
        }
        untilShown()
        waitForIdle()
        onNodeWithTag(CONTENT).performTouchInput {
            swipe(start = center, end = center + Offset(0f, FLICK), durationMillis = FLICK_MILLIS)
        }
        assertTrue(pointer.releaseVelocity.y > 0f, "the flick lifted at ${pointer.releaseVelocity}")
        onNodeWithTag(CONTENT).performTouchInput { down(center) }
        assertEquals(Velocity.Zero, pointer.releaseVelocity)
        onNodeWithTag(CONTENT).performTouchInput { up() }
    }
}

/** An app of one control, and over it a modal of two controls and a part that is none. */
@Composable
private fun Harness(
    visible: Boolean,
    dismissOnScrimClick: Boolean = true,
    dismissOnBack: Boolean = true,
    paneTitle: String? = PANE_TITLE,
    scrimColor: Color = Color.Black,
    fill: Boolean = false,
    locale: PantrixLocale = PantrixLocale.English,
    motion: PantrixMotion = PantrixMotion(reduceMotion = true),
    onDismissRequest: (ModalDismissal) -> Unit = {},
    onAppClick: () -> Unit = {}
) {
    TestTheme(locale = locale, motion = motion) {
        Box(Modifier.size(400.dp)) {
            Box(Modifier.size(48.dp).testTag(APP).clickable(onClick = onAppClick))
            ModalHost(
                visible = visible,
                onDismissRequest = onDismissRequest,
                scrimColor = scrimColor,
                placement = ModalPlacement.Center,
                margin = PaddingValues(MARGIN),
                dismissOnScrimClick = dismissOnScrimClick,
                dismissOnBack = dismissOnBack,
                paneTitle = paneTitle
            ) {
                Row(Modifier.testTag(CONTENT).then(if (fill) Modifier.fillMaxSize() else Modifier)) {
                    Box(Modifier.size(48.dp).testTag(FIRST).clickable {})
                    Box(Modifier.size(48.dp).testTag(SECOND).clickable {})
                    // A part of the content that is not a control.
                    Box(Modifier.size(48.dp))
                }
            }
        }
    }
}

/** An app of one button, and over it a modal whose scrim is no colour: what the app draws under it is seen as it is. */
@Composable
private fun AppWithAButton(
    modal: Boolean,
    content: @Composable () -> Unit = {}
) {
    TestTheme {
        Box(Modifier.size(400.dp).testTag(PAGE)) {
            PantrixButton(text = "Open", onClick = {}, modifier = Modifier.padding(MARGIN), tagKey = "open")
            ModalThatDrawsNothing(visible = modal, content = content)
        }
    }
}

@Composable
private fun ModalThatDrawsNothing(
    visible: Boolean = true,
    pointer: ModalPointer = remember { ModalPointer() },
    content: @Composable () -> Unit
) {
    ModalHost(
        visible = visible,
        onDismissRequest = {},
        scrimColor = Color.Transparent,
        placement = ModalPlacement.Center,
        margin = PaddingValues(MARGIN),
        dismissOnScrimClick = false,
        dismissOnBack = false,
        paneTitle = null,
        pointer = pointer,
        content = content
    )
}

/** A button with room around it for its ring, which is drawn outside it. */
@Composable
private fun ButtonInAModal() {
    Box(Modifier.testTag(AROUND_IT).padding(MARGIN)) {
        PantrixButton(text = "Close", onClick = {}, tagKey = "close")
    }
}

private const val APP = "app"
private const val PAGE = "page"
private const val OPENER = "Button_open"
private const val IN_THE_MODAL = "Button_close"
private const val AROUND_IT = "around the button"
private const val CONTENT = "content"
private const val FIELD = "TextField_name"
private const val TAGGED = "modal"
private const val FIRST = "first"
private const val SECOND = "second"
private const val PANE_TITLE = "Delete file?"
private const val EXIT_MILLIS = 400
private const val ENTER_MILLIS = 400
private const val FIRST_FRAMES = 4
private val MARGIN = 24.dp

/** A window, and a room smaller than it, in pixels. */
private val WINDOW = IntSize(width = 400, height = 300)
private val ROOM = IntSize(width = 120, height = 80)

/** A modal's part of its room, in pixels. */
private val PART = IntRect(left = 10, top = 20, right = 110, bottom = 220)

/** A flick of 150 pixels in 150ms: 1000 pixels a second. */
private const val FLICK = 150f
private const val FLICK_MILLIS = 150L
private const val FLICK_SPEED = 1_000f

/** A theme whose exit alone takes long: the other durations are over before half of it has passed. */
private val SLOW_TO_LEAVE = PantrixMotion(fast = EXIT_MILLIS, normal = 40, slow = 40)

/** A theme whose enter alone takes long. */
private val SLOW_TO_ENTER = PantrixMotion(fast = 40, normal = ENTER_MILLIS, slow = 40)
