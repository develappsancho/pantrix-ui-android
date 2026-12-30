package com.pantrixui.android.components

import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.pantrixui.android.components.container.supportingpane.PantrixSupportingPaneScaffold
import com.pantrixui.android.components.container.supportingpane.SupportingPanePresentation
import com.pantrixui.android.components.container.supportingpane.SupportingPaneScaffoldStyle
import com.pantrixui.android.components.container.supportingpane.SupportingPaneScope
import com.pantrixui.android.components.container.supportingpane.SupportingPaneSide
import com.pantrixui.android.components.container.supportingpane.SupportingPaneState
import com.pantrixui.android.components.container.supportingpane.rememberSupportingPaneState
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.adaptive.FoldOrientation
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindowFrame
import com.pantrixui.android.foundation.adaptive.WindowFold
import com.pantrixui.android.foundation.adaptive.WindowPosture
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.platform.PantrixPointerIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.testing.leaveTouchModeAsAKeyDoes
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Main content and its supporting pane share the scaffold's room by the room's own class: side by side from Expanded
 * on, over the main content in a sheet or in its place where there is no room beside it, and on each side of a fold.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every behaviour of the scaffold: its panes, its sheet, its handle, its fold.
class SupportingPaneScaffoldTest {
    /**
     * From Expanded on the supporting pane is the style's width at the end and the main content takes the rest past
     * the gap. It stands there from the start; hidden, the main content takes the whole room.
     */
    @Test
    fun the_supporting_pane_stands_beside_the_main_content_until_it_is_hidden() = runComposeUiTest {
        val state = SupportingPaneState()
        setContent { TestTheme { Scaffold(state, DpSize(900.dp, 600.dp)) } }
        assertBounds(MAIN, left = 0.dp, width = 524.dp)
        assertBounds(SUPPORTING, left = 540.dp, width = 360.dp)
        assertAt(MAIN, left = 0.dp, top = 0.dp)
        assertAt(SUPPORTING, left = 540.dp, top = 0.dp)
        assertEquals("Beside true", onNodeWithTag(SCOPE).fetchText())
        assertFalse(exists(SCRIM), "no sheet beside it")
        state.hide()
        waitForIdle()
        assertBounds(MAIN, left = 0.dp, width = 900.dp)
        assertAt(MAIN, left = 0.dp, top = 0.dp)
        assertFalse(isPlaced(SUPPORTING), "hidden, it is not placed")
        assertEquals("Beside false", onNodeWithTag(SCOPE).fetchText())
        state.show()
        waitForIdle()
        assertBounds(SUPPORTING, left = 540.dp, width = 360.dp)
    }

    /** Read from the right, the supporting pane is at the left and the main content at its right. */
    @Test
    fun from_the_right_the_supporting_pane_is_at_the_left() = runComposeUiTest {
        val state = SupportingPaneState()
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Scaffold(state, DpSize(900.dp, 600.dp))
                }
            }
        }
        assertBounds(SUPPORTING, left = 0.dp, width = 360.dp)
        assertBounds(MAIN, left = 376.dp, width = 524.dp)
    }

    /**
     * In a Compact room the supporting pane is closed at first, and opens in a sheet from the bottom over a scrim: as
     * wide as the room and as tall as leaves the sheet's margin of scrim at the top.
     */
    @Test
    fun a_compact_room_opens_it_in_a_sheet_from_the_bottom() = runComposeUiTest {
        val state = SupportingPaneState()
        setContent { TestTheme { Scaffold(state, DpSize(400.dp, 600.dp)) } }
        assertBounds(MAIN, left = 0.dp, width = 400.dp)
        assertFalse(isPlaced(SUPPORTING), "closed at first")
        assertFalse(exists(SCRIM), "and no scrim")
        assertFalse(state.isShown)
        assertEquals("Sheet false", onNodeWithTag(SCOPE).fetchText())
        state.show()
        waitForIdle()
        assertTrue(state.isOpenOver)
        assertTrue(state.isShown)
        val sheet = onNodeWithTag(SUPPORTING).getUnclippedBoundsInRoot()
        assertClose(48.dp, sheet.top, "the margin of scrim at the top")
        assertClose(552.dp, sheet.height, "the rest of the room")
        assertClose(400.dp, sheet.width, "as wide as the room")
        assertBounds(SCRIM, left = 0.dp, width = 400.dp)
        assertAt(SCRIM, left = 0.dp, top = 0.dp)
        assertTrue(SemanticsProperties.HideFromAccessibility in onNodeWithTag(SCRIM).fetchSemanticsNode().config)
        assertEquals("Sheet true", onNodeWithTag(SCOPE).fetchText())
        assertTrue(exists(CLOSE), "a close button in its header")
    }

    /**
     * A supporting pane at the start stands before the main content, at the left, and at the right where the language
     * is read from there; its side sheet comes from the start too.
     */
    @Test
    fun a_supporting_pane_at_the_start_stands_before_the_main_content() = runComposeUiTest {
        val state = SupportingPaneState()
        var direction by mutableStateOf(LayoutDirection.Ltr)
        var size by mutableStateOf(DpSize(900.dp, 600.dp))
        val start = SupportingPaneScaffoldStyle(gap = 16.dp, side = SupportingPaneSide.Start)
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Scaffold(state, size, style = start)
                }
            }
        }
        assertBounds(SUPPORTING, left = 0.dp, width = 360.dp)
        assertBounds(MAIN, left = 376.dp, width = 524.dp)
        direction = LayoutDirection.Rtl
        waitForIdle()
        assertBounds(MAIN, left = 0.dp, width = 524.dp)
        assertBounds(SUPPORTING, left = 540.dp, width = 360.dp)
        direction = LayoutDirection.Ltr
        size = DpSize(700.dp, 600.dp)
        waitForIdle()
        state.show()
        waitForIdle()
        assertBounds(SUPPORTING, left = 0.dp, width = 360.dp)
    }

    /** A style that keeps the pane beside from Medium on stands it there in a Medium room that holds both. */
    @Test
    fun a_style_stands_the_pane_beside_from_a_narrower_class() = runComposeUiTest {
        val state = SupportingPaneState()
        val medium = SupportingPaneScaffoldStyle(
            gap = 16.dp,
            supportingWidth = 260.dp,
            minMainWidth = 360.dp,
            besideFrom = WindowWidthClass.Medium
        )
        setContent { TestTheme { Scaffold(state, DpSize(700.dp, 600.dp), style = medium) } }
        assertBounds(MAIN, left = 0.dp, width = 424.dp)
        assertBounds(SUPPORTING, left = 440.dp, width = 260.dp)
        assertEquals("Beside true", onNodeWithTag(SCOPE).fetchText())
    }

    /**
     * A style that names a wider class than Expanded keeps the pane over the main content until the room is of it. A
     * fold that divides the room stands it beside before that.
     */
    @Test
    fun a_style_keeps_the_pane_over_the_main_content_up_to_a_wider_class() = runComposeUiTest {
        val state = SupportingPaneState()
        val large = SupportingPaneScaffoldStyle(gap = 16.dp, besideFrom = WindowWidthClass.Large)
        var width by mutableStateOf(900.dp)
        var divided by mutableStateOf(false)
        setContent {
            TestTheme {
                val size = DpSize(width, 600.dp)
                if (divided) {
                    Folded(size, FoldOrientation.Vertical) { Scaffold(state, size, style = large) }
                } else {
                    Scaffold(state, size, style = large)
                }
            }
        }
        waitForIdle()
        assertFalse(isPlaced(SUPPORTING), "an Expanded room keeps it closed")
        width = 1200.dp
        waitForIdle()
        assertTrue(isPlaced(SUPPORTING), "a Large room stands it beside")
        width = 900.dp
        divided = true
        waitForIdle()
        assertTrue(isPlaced(SUPPORTING), "and so does a fold that divides a narrower one")
    }

    /** In a Medium room the sheet comes from the end, as wide as the style's supporting width. */
    @Test
    fun a_medium_room_opens_it_in_a_sheet_from_the_end() = runComposeUiTest {
        val state = SupportingPaneState()
        setContent { TestTheme { Scaffold(state, DpSize(700.dp, 600.dp)) } }
        state.show()
        waitForIdle()
        assertBounds(SUPPORTING, left = 340.dp, width = 360.dp)
        assertClose(0.dp, onNodeWithTag(SUPPORTING).getUnclippedBoundsInRoot().top, "as tall as the room")
    }

    /**
     * A room of Expanded width too narrow for both panes at their narrowest shows the supporting pane over the main
     * content, as a narrower room does.
     */
    @Test
    fun a_room_too_narrow_for_both_panes_shows_it_over_the_main_content() = runComposeUiTest {
        val state = SupportingPaneState()
        setContent {
            TestTheme {
                val style = SupportingPaneScaffoldStyle(gap = 16.dp, minMainWidth = 700.dp)
                Scaffold(state, DpSize(900.dp, 600.dp), style = style)
            }
        }
        assertFalse(isPlaced(SUPPORTING), "not beside: closed")
        state.show()
        waitForIdle()
        assertBounds(SUPPORTING, left = 540.dp, width = 360.dp)
        assertTrue(isPlaced(SCRIM))
    }

    /** A press on the scrim closes the sheet; so do back and the sheet's close button. */
    @SuppressLint("RememberReturnType") // Remembered for what it does once in the composition, not for a value.
    @Test
    fun the_scrim_back_and_the_close_button_close_the_sheet() = runComposeUiTest {
        val state = SupportingPaneState()
        val input = DirectNavigationEventInput()
        setContent {
            TestTheme {
                val dispatcher = LocalNavigationEventDispatcherOwner.current!!.navigationEventDispatcher
                remember(dispatcher) { dispatcher.addInput(input) }
                Scaffold(state, DpSize(400.dp, 600.dp))
            }
        }
        state.show()
        waitForIdle()
        onNodeWithTag(SCRIM).performTouchInput { click(Offset(200f, 10f)) }
        waitForIdle()
        assertFalse(state.isOpenOver, "a press on the scrim")
        state.show()
        waitForIdle()
        input.backCompleted()
        waitForIdle()
        assertFalse(state.isOpenOver, "back")
        state.show()
        waitForIdle()
        onNodeWithTag(CLOSE).performClick()
        waitForIdle()
        assertFalse(state.isOpenOver, "the close button")
        assertFalse(isPlaced(SUPPORTING))
    }

    /**
     * A drag down on the bottom sheet's handle pulls it with it. Let go a short way and slowly, it settles back; let
     * go far enough, or flung, it closes.
     */
    @Test
    fun a_drag_of_the_bottom_sheet_s_handle_pulls_it_closed() = runComposeUiTest {
        val state = SupportingPaneState()
        setContent { TestTheme { Scaffold(state, DpSize(400.dp, 600.dp)) } }
        state.show()
        waitForIdle()
        val top = onNodeWithTag(SUPPORTING).getUnclippedBoundsInRoot().top
        onNodeWithTag(SUPPORTING).performTouchInput {
            down(Offset(centerX, 8f))
            moveBy(Offset(0f, 12f), delayMillis = SLOW)
            moveBy(Offset(0f, 12f), delayMillis = SLOW)
        }
        waitForIdle()
        val pulled = onNodeWithTag(SUPPORTING).getUnclippedBoundsInRoot().top
        assertTrue(pulled > top + 4.dp, "it follows the finger down: from $top to $pulled")
        onNodeWithTag(SUPPORTING).performTouchInput { up() }
        waitForIdle()
        assertTrue(state.isOpenOver, "a short, slow pull leaves it open")
        assertClose(48.dp, onNodeWithTag(SUPPORTING).getUnclippedBoundsInRoot().top, "settled back")
        onNodeWithTag(SUPPORTING).performTouchInput {
            down(Offset(centerX, 8f))
            repeat(PULLS) { moveBy(Offset(0f, 40f), delayMillis = SLOW) }
            up()
        }
        waitForIdle()
        assertFalse(state.isOpenOver, "a long pull closes it")
        assertFalse(isPlaced(SUPPORTING))
        state.show()
        waitForIdle()
        assertExact(48.dp, onNodeWithTag(SUPPORTING).getUnclippedBoundsInRoot().top, "opened again, all the way")
        onNodeWithTag(SUPPORTING).performTouchInput {
            down(Offset(centerX, 8f))
            repeat(FLICKS) { moveBy(Offset(0f, 12f), delayMillis = FAST) }
            up()
        }
        waitForIdle()
        assertFalse(state.isOpenOver, "a short flick closes it")
    }

    /**
     * With the keyboard in the main content, the sheet takes the focus as it opens and keeps it: Tab does not leave
     * it, and the main content behind it is hidden from TalkBack. As it closes the focus is back where it was.
     */
    @Test
    fun the_sheet_takes_the_focus_and_gives_it_back() = runComposeUiTest {
        val state = SupportingPaneState()
        setContent {
            TestTheme {
                Column {
                    Scaffold(state, DpSize(700.dp, 600.dp))
                    // A control past the scaffold, where Tab would go from the sheet's last were it let out.
                    Box(Modifier.testTag(OUTSIDE).size(40.dp).focusable())
                }
            }
        }
        // A keyboard in use: in touch mode the header's close button would take no focus.
        leaveTouchModeAsAKeyDoes()
        onNodeWithTag(MAIN_CONTROL).requestFocus()
        state.show()
        waitForIdle()
        assertEquals(CLOSE, focused(), "the focus comes into the sheet at its header")
        assertTrue(SemanticsProperties.HideFromAccessibility in onNodeWithTag(MAIN).fetchSemanticsNode().config)
        repeat(TABS) {
            onNode(isFocused()).performKeyInput { pressKey(Key.Tab) }
            waitForIdle()
            assertTrue(focused() in IN_THE_SHEET, "Tab ${it + 1} stays in the sheet, on ${focused()}")
        }
        state.hide()
        waitForIdle()
        onNodeWithTag(MAIN_CONTROL).assertIsFocused()
        assertFalse(SemanticsProperties.HideFromAccessibility in onNodeWithTag(MAIN).fetchSemanticsNode().config)
    }

    /**
     * Shown in the main content's place, the supporting pane takes the whole room, and back brings the main content
     * back. A back gesture moves it towards the end as it goes, and the main content shows under it.
     */
    @SuppressLint("RememberReturnType") // Remembered for what it does once in the composition, not for a value.
    @Test
    fun the_pane_presentation_shows_it_in_the_main_content_s_place() = runComposeUiTest {
        val state = SupportingPaneState()
        val input = DirectNavigationEventInput()
        setContent {
            TestTheme {
                val dispatcher = LocalNavigationEventDispatcherOwner.current!!.navigationEventDispatcher
                remember(dispatcher) { dispatcher.addInput(input) }
                Scaffold(state, DpSize(400.dp, 600.dp), presentation = SupportingPanePresentation.Pane)
            }
        }
        assertEquals("InPlaceOfMain false", onNodeWithTag(SCOPE).fetchText())
        state.show()
        waitForIdle()
        assertBounds(SUPPORTING, left = 0.dp, width = 400.dp)
        assertAt(SUPPORTING, left = 0.dp, top = 0.dp)
        assertFalse(isPlaced(MAIN), "the main content is not placed under it")
        assertFalse(exists(SCRIM), "no sheet")
        input.backStarted(NavigationEvent(progress = 0f))
        input.backProgressed(NavigationEvent(progress = 0.25f))
        waitForIdle()
        assertBounds(SUPPORTING, left = 100.dp, width = 400.dp)
        assertTrue(isPlaced(MAIN), "the main content under it")
        input.backCancelled()
        waitForIdle()
        assertBounds(SUPPORTING, left = 0.dp, width = 400.dp)
        input.backCompleted()
        waitForIdle()
        assertFalse(state.isOpenOver)
        assertTrue(isPlaced(MAIN))
        assertFalse(isPlaced(SUPPORTING))
    }

    /** In the main content's place the focus follows the pane shown, in and back. */
    @Test
    fun the_focus_follows_the_pane_shown_in_place() = runComposeUiTest {
        val state = SupportingPaneState()
        setContent {
            TestTheme {
                Scaffold(state, DpSize(400.dp, 600.dp), presentation = SupportingPanePresentation.Pane)
            }
        }
        onNodeWithTag(MAIN_CONTROL).requestFocus()
        state.show()
        waitForIdle()
        assertTrue(focused() in IN_THE_PANE, "the focus went in, on ${focused()}")
        state.hide()
        waitForIdle()
        onNodeWithTag(MAIN_CONTROL).assertIsFocused()
    }

    /**
     * A window made narrower does not open the sheet over the main content; a supporting pane open over it stays in
     * view, beside, as the window is made wider, even after it was hidden beside.
     */
    @Test
    fun the_room_changing_neither_opens_nor_loses_the_supporting_pane() = runComposeUiTest {
        val state = SupportingPaneState()
        var width by mutableStateOf(900.dp)
        setContent { TestTheme { Scaffold(state, DpSize(width, 600.dp)) } }
        assertTrue(state.isShown)
        width = 400.dp
        waitForIdle()
        assertFalse(isPlaced(SUPPORTING), "narrowed: no sheet opens")
        assertFalse(state.isShown)
        assertTrue(state.isShownBeside, "beside is kept for a wider room")
        width = 900.dp
        waitForIdle()
        assertTrue(isPlaced(SUPPORTING), "beside again")
        state.hide()
        waitForIdle()
        width = 400.dp
        waitForIdle()
        state.show()
        waitForIdle()
        assertTrue(state.isOpenOver)
        width = 900.dp
        waitForIdle()
        assertBounds(SUPPORTING, left = 540.dp, width = 360.dp)
        assertTrue(state.isShownBeside, "open over the main content, it stays in view beside it")
        assertFalse(state.isOpenOver)
    }

    /**
     * What the supporting pane remembers is kept while it is hidden, and as it moves from beside the main content
     * into the sheet over it.
     */
    @Test
    fun the_supporting_pane_keeps_what_it_remembers() = runComposeUiTest {
        val state = SupportingPaneState()
        var width by mutableStateOf(900.dp)
        setContent { TestTheme { Scaffold(state, DpSize(width, 600.dp)) } }
        onNodeWithTag(COUNTER).performSemanticsAction(SemanticsActions.OnClick)
        waitForIdle()
        state.hide()
        waitForIdle()
        state.show()
        waitForIdle()
        assertEquals("1", onNodeWithTag(COUNTER).fetchText(), "kept while hidden")
        width = 400.dp
        waitForIdle()
        state.show()
        waitForIdle()
        assertEquals("1", onNodeWithTag(COUNTER).fetchText(), "kept in the sheet")
    }

    /**
     * A resizable supporting pane's handle stands in the middle of the gap, as wide as Android's touch target, and a
     * mouse over it shows a pointer that resizes. A drag towards the start widens the pane, the arrow that points to
     * the main content widens it a step, Home and End take it to its ends, and TalkBack sets it: each kept in the
     * state.
     */
    @Test
    fun the_handle_makes_the_supporting_pane_wider_and_narrower() = runComposeUiTest {
        val state = SupportingPaneState()
        setContent {
            TestTheme { Scaffold(state, DpSize(900.dp, 600.dp), resizable = true) }
        }
        assertBounds(HANDLE, left = 508.dp, width = 48.dp)
        assertTrue(onNodeWithTag(HANDLE).showsPointer(PantrixPointerIcons.ResizeHorizontal), "a pointer that resizes")
        onNodeWithTag(HANDLE).performMouseInput {
            moveTo(center)
            press()
            moveBy(Offset(-40f, 0f))
            moveBy(Offset(-40f, 0f))
            release()
        }
        waitForIdle()
        assertClose(440.dp, width(SUPPORTING), "dragged 80 wider")
        assertClose(440.dp, state.supportingWidth, "and kept")
        assertBounds(MAIN, left = 0.dp, width = 444.dp)
        assertEquals("49%", handleSays(), "the supporting pane's share of the room")
        onNodeWithTag(HANDLE).requestFocus()
        onNodeWithTag(HANDLE).performKeyInput { keyDown(Key.DirectionLeft) }
        waitForIdle()
        assertClose(456.dp, width(SUPPORTING), "the left arrow points to the main content: a step wider, going down")
        onNodeWithTag(HANDLE).performKeyInput { keyUp(Key.DirectionLeft) }
        waitForIdle()
        assertClose(456.dp, width(SUPPORTING), "and not again as it comes up")
        onNodeWithTag(HANDLE).performKeyInput { pressKey(Key.DirectionRight) }
        waitForIdle()
        assertClose(440.dp, width(SUPPORTING), "a step narrower")
        onNodeWithTag(HANDLE).performKeyInput { pressKey(Key.MoveEnd) }
        waitForIdle()
        assertClose(524.dp, width(SUPPORTING), "as wide as leaves the main content 360")
        onNodeWithTag(HANDLE).performKeyInput { pressKey(Key.MoveHome) }
        waitForIdle()
        assertClose(240.dp, width(SUPPORTING), "as narrow as it may be")
        onNodeWithTag(HANDLE).performSemanticsAction(SemanticsActions.SetProgress) { assertTrue(it(300f)) }
        waitForIdle()
        assertClose(300.dp, width(SUPPORTING), "set by TalkBack")
        val info = onNodeWithTag(HANDLE).fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo]
        assertEquals(240f..524f, info.range)
        val name = onNodeWithTag(HANDLE).fetchSemanticsNode().config[SemanticsProperties.ContentDescription]
        assertEquals(listOf("Supporting pane width"), name)
    }

    /** Read from the right, the right arrow points to the main content and widens the supporting pane. */
    @Test
    fun from_the_right_the_right_arrow_widens_the_supporting_pane() = runComposeUiTest {
        val state = SupportingPaneState()
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Scaffold(state, DpSize(900.dp, 600.dp), resizable = true)
                }
            }
        }
        onNodeWithTag(HANDLE).requestFocus()
        onNodeWithTag(HANDLE).performKeyInput { pressKey(Key.DirectionRight) }
        waitForIdle()
        assertBounds(SUPPORTING, left = 0.dp, width = 376.dp)
    }

    /**
     * A foldable held like a book shows both panes at any width, each on one side of the strip the fold keeps clear,
     * and there is no handle then.
     */
    @Test
    fun a_fold_held_like_a_book_shows_both_panes_at_it() = runComposeUiTest {
        val state = SupportingPaneState()
        setContent {
            TestTheme {
                Folded(DpSize(500.dp, 600.dp), FoldOrientation.Vertical) {
                    Scaffold(state, DpSize(500.dp, 600.dp), resizable = true)
                }
            }
        }
        assertBounds(MAIN, left = 0.dp, width = 240.dp)
        assertBounds(SUPPORTING, left = 260.dp, width = 240.dp)
        assertFalse(exists(HANDLE), "a fold places the panes itself")
        assertEquals("Beside true", onNodeWithTag(SCOPE).fetchText())
    }

    /** A foldable laid on a table shows the main content above the fold and the supporting pane below it. */
    @Test
    fun a_fold_laid_on_a_table_puts_the_supporting_pane_below() = runComposeUiTest {
        val state = SupportingPaneState()
        setContent {
            TestTheme {
                Folded(DpSize(600.dp, 800.dp), FoldOrientation.Horizontal) {
                    Scaffold(state, DpSize(600.dp, 800.dp))
                }
            }
        }
        val main = onNodeWithTag(MAIN).getUnclippedBoundsInRoot()
        val supporting = onNodeWithTag(SUPPORTING).getUnclippedBoundsInRoot()
        // Exactly where the fold's strip says, and not where an even split past the gap would be: 392dp.
        assertAt(MAIN, left = 0.dp, top = 0.dp)
        assertExact(390.dp, main.height, "down to the fold's strip")
        assertAt(SUPPORTING, left = 0.dp, top = 410.dp)
        assertExact(390.dp, supporting.height, "from the fold's strip down")
        assertClose(600.dp, supporting.width, "as wide as the room")
    }

    /** TalkBack is told each pane's name, and each pane is told its room as its window. */
    @Test
    fun the_panes_are_named_and_told_their_room() = runComposeUiTest {
        val state = SupportingPaneState()
        setContent { TestTheme { Scaffold(state, DpSize(900.dp, 600.dp)) } }

        fun named(tag: String) =
            onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.PaneTitle)
        assertEquals("Report", named(MAIN))
        assertEquals("Comments", named(SUPPORTING))
        listOf(MAIN, SUPPORTING).forEach { tag ->
            val group = onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.IsTraversalGroup)
            assertEquals(true, group, "$tag is read as one group")
        }
        assertEquals("Compact 524", onNodeWithTag(MAIN_WINDOW).fetchText())
        assertEquals("Compact 360", onNodeWithTag(SUPPORTING_WINDOW).fetchText())
    }

    /**
     * Shown before the scaffold has laid out its room, as at a screen's start, the supporting pane opens where the room
     * puts it: over the main content in a narrow room.
     */
    @Test
    fun an_early_show_opens_it_over_the_main_content_in_a_narrow_room() = runComposeUiTest {
        val state = SupportingPaneState().apply { show() }
        setContent { TestTheme { Scaffold(state, DpSize(400.dp, 600.dp)) } }
        assertTrue(state.isOpenOver)
        assertTrue(state.isShown)
        assertClose(48.dp, onNodeWithTag(SUPPORTING).getUnclippedBoundsInRoot().top, "in the sheet")
    }

    /**
     * In a wide room an early show leaves the supporting pane beside the main content, and nothing open over it for a
     * narrower room; an early hide puts it away beside.
     */
    @Test
    fun an_early_show_or_hide_acts_beside_in_a_wide_room() = runComposeUiTest {
        val shown = SupportingPaneState(initiallyShownBeside = false).apply { show() }
        val hidden = SupportingPaneState().apply { hide() }
        var which by mutableStateOf(shown)
        setContent { TestTheme { Scaffold(which, DpSize(900.dp, 600.dp)) } }
        assertTrue(isPlaced(SUPPORTING), "shown beside")
        assertTrue(shown.isShownBeside)
        assertFalse(shown.isOpenOver, "nothing left open over the main content")
        which = hidden
        waitForIdle()
        assertFalse(isPlaced(SUPPORTING), "hidden beside")
        assertFalse(hidden.isShown)
    }

    /** Without `resizable` there is no handle between the panes; a remembered state shows it beside at first. */
    @Test
    fun a_scaffold_is_not_resizable_unless_it_says_so() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixSupportingPaneScaffold(
                    state = rememberSupportingPaneState(),
                    main = { Box(Modifier.fillMaxSize()) },
                    supporting = { Box(Modifier.fillMaxSize()) },
                    modifier = Modifier.size(900.dp, 600.dp),
                    tagKey = KEY
                )
            }
        }
        assertTrue(isPlaced(SUPPORTING), "remembered as shown beside at first")
        assertFalse(exists(HANDLE))
    }

    /** Closed in a narrow room, the supporting pane leaves back to the app, in its place as in a sheet. */
    @SuppressLint("RememberReturnType") // Remembered for what it does once in the composition, not for a value.
    @Test
    fun closed_in_a_narrow_room_back_is_the_app_s() = runComposeUiTest {
        val state = SupportingPaneState()
        val input = DirectNavigationEventInput()
        var heard = 0
        setContent {
            TestTheme {
                val owner = LocalNavigationEventDispatcherOwner.current!!
                remember(owner) { owner.navigationEventDispatcher.addInput(input) }
                AppBack(onBack = { heard++ })
                Scaffold(state, DpSize(400.dp, 600.dp), presentation = SupportingPanePresentation.Pane)
            }
        }
        input.backCompleted()
        waitForIdle()
        assertEquals(1, heard, "the app's own handler heard it")
        state.show()
        waitForIdle()
        input.backCompleted()
        waitForIdle()
        assertFalse(state.isOpenOver, "open, back closed it")
        assertEquals(1, heard, "and the app did not hear it")
        input.backCompleted()
        waitForIdle()
        assertEquals(2, heard, "closed again, back is the app's again")
    }

    /** Hidden beside the main content with a keyboard's focus inside, the supporting pane gives the focus to it. */
    @Test
    fun hidden_with_the_focus_inside_it_gives_the_focus_to_the_main_content() = runComposeUiTest {
        val state = SupportingPaneState()
        setContent { TestTheme { Scaffold(state, DpSize(900.dp, 600.dp)) } }
        onNodeWithTag(SUPPORTING_CONTROL).requestFocus()
        onNodeWithTag(SUPPORTING_CONTROL).assertIsFocused()
        state.hide()
        waitForIdle()
        assertEquals(MAIN_CONTROL, focused(), "the focus in the main content")
    }

    /** With no keyboard's focus anywhere, as under a finger, the sheet opens and closes without taking any. */
    @Test
    fun the_sheet_leaves_the_focus_alone_where_no_keyboard_had_it() = runComposeUiTest {
        val state = SupportingPaneState()
        setContent { TestTheme { Scaffold(state, DpSize(400.dp, 600.dp)) } }
        state.show()
        waitForIdle()
        assertEquals(null, focused(), "nothing focused as it opened")
        state.hide()
        waitForIdle()
        assertEquals(null, focused(), "nothing focused as it closed")
    }

    /** The panes stand beside each other down to a room that leaves both their least widths, and not under it. */
    @Test
    fun the_panes_stand_beside_each_other_down_to_both_least_widths() = runComposeUiTest {
        val state = SupportingPaneState()
        var least by mutableStateOf(644.dp)
        setContent {
            TestTheme {
                val style = SupportingPaneScaffoldStyle(gap = 16.dp, minMainWidth = least)
                Scaffold(state, DpSize(900.dp, 600.dp), style = style)
            }
        }
        assertTrue(isPlaced(SUPPORTING), "900 less the gap and the 240 of the supporting pane leaves the main 644")
        least = 645.dp
        waitForIdle()
        assertFalse(isPlaced(SUPPORTING), "a dp short: over the main content, closed")
    }

    /** The room is to be bounded both ways: there is nothing to lay the panes out in otherwise. */
    @Test
    fun a_room_unbounded_in_height_is_refused() = runComposeUiTest {
        val refused = assertFailsWith<IllegalStateException> {
            setContent {
                TestTheme {
                    Box(Modifier.size(900.dp, 600.dp).verticalScroll(rememberScrollState())) {
                        PantrixSupportingPaneScaffold(
                            state = remember { SupportingPaneState() },
                            main = { Box(Modifier.size(10.dp)) },
                            supporting = { Box(Modifier.size(10.dp)) }
                        )
                    }
                }
            }
        }
        assertTrue("bounded room" in refused.message.orEmpty(), "said why: ${refused.message}")
    }

    /** Whether the supporting pane is shown beside and open over, and its width, are saved and come back. */
    @Test
    fun the_state_is_saved_and_restored() {
        val state = SupportingPaneState(initiallyShownBeside = false).apply { supportingWidth = 420.dp }

        @Suppress("UNCHECKED_CAST")
        val saver = SupportingPaneState.Saver as Saver<SupportingPaneState, Any>
        val restored = saver.restore(with(saver) { SaverScope { true }.save(state) }!!)!!
        assertFalse(restored.isShownBeside)
        assertFalse(restored.isOpenOver)
        assertEquals(420.dp, restored.supportingWidth)
        val unset = saver.restore(with(saver) { SaverScope { true }.save(SupportingPaneState()) }!!)!!
        assertTrue(unset.supportingWidth.value.isNaN(), "an unset width stays unset")
        assertTrue(unset.isShownBeside)
        assertFalse(SupportingPaneState().isShown, "before any layout, shown only where it is to be shown in both")
        assertTrue(SupportingPaneState().apply { show() }.isShown, "shown in both")
    }

    /** The scaffold in a room [size], tagged by [KEY], telling in [SCOPE] where the supporting pane is. */
    @Composable
    private fun Scaffold(
        state: SupportingPaneState,
        size: DpSize,
        presentation: SupportingPanePresentation = SupportingPanePresentation.Sheet,
        resizable: Boolean = false,
        style: SupportingPaneScaffoldStyle = SupportingPaneScaffoldStyle(gap = 16.dp)
    ) {
        PantrixSupportingPaneScaffold(
            state = state,
            main = {
                Column(Modifier.fillMaxSize()) {
                    Told(this@PantrixSupportingPaneScaffold)
                    Box(Modifier.testTag(MAIN_CONTROL).size(40.dp).focusable())
                    WindowTold(MAIN_WINDOW)
                }
            },
            supporting = {
                Column(Modifier.fillMaxSize()) {
                    Counter(COUNTER)
                    Box(Modifier.testTag(SUPPORTING_CONTROL).size(40.dp).focusable())
                    WindowTold(SUPPORTING_WINDOW)
                }
            },
            // The room may be larger than the test's window: it is the room the scaffold lays its panes out in.
            modifier = Modifier.wrapContentSize(Alignment.TopStart, unbounded = true).size(size),
            mainTitle = "Report",
            supportingTitle = "Comments",
            presentation = presentation,
            resizable = resizable,
            style = style,
            tagKey = KEY
        )
    }

    /** [content] in a window [size] that a fold of [orientation] divides in the middle, with 20dp clear each side. */
    @Composable
    private fun Folded(
        size: DpSize,
        orientation: FoldOrientation,
        content: @Composable () -> Unit
    ) {
        val density = LocalDensity.current
        val fold = with(density) {
            val upright = orientation == FoldOrientation.Vertical
            val middle = (if (upright) size.width else size.height).toPx() / 2
            val clear = 10.dp.toPx()
            val across = (if (upright) size.height else size.width).toPx()
            // A hinge 20dp wide, between two screens.
            WindowFold(
                bounds = if (upright) {
                    Rect(middle - clear, 0f, middle + clear, across)
                } else {
                    Rect(0f, middle - clear, across, middle + clear)
                },
                orientation = orientation,
                isHalfOpened = true,
                isSeparating = true,
                isOccluding = true
            )
        }
        val window = PantrixWindow(size, posture = WindowPosture(listOf(fold)))
        PantrixWindowFrame(window, Modifier.size(size), content = content)
    }

    /** Where the supporting pane is, and whether it is shown. */
    @Composable
    private fun Told(scope: SupportingPaneScope) {
        PantrixText(
            text = "${scope.supportingPlace} ${scope.isSupportingShown}",
            modifier = Modifier.testTag(SCOPE).width(200.dp)
        )
    }

    /** The window the content is told: its width class and its width in dp. */
    @Composable
    private fun WindowTold(tag: String) {
        val window = PantrixTheme.window
        val width = window.size.width.value.roundToInt()
        PantrixText(text = "${window.widthClass} $width", modifier = Modifier.testTag(tag))
    }

    /** A count kept with `remember`, raised by a click. */
    @Composable
    private fun Counter(tag: String) {
        var count by remember { mutableIntStateOf(0) }
        PantrixText(text = "$count", modifier = Modifier.testTag(tag).clickable { count++ })
    }

    /** A back handler of the app's own, registered before the scaffold's. */
    @Composable
    private fun AppBack(onBack: () -> Unit) {
        val navigation = rememberNavigationEventState(currentInfo = NavigationEventInfo.None)
        NavigationBackHandler(state = navigation, onBackCompleted = onBack)
    }

    /** Where [tag]'s node starts, to the dp: a layout puts a pane exactly where it is, with no drag's slip. */
    private fun ComposeUiTest.assertAt(
        tag: String,
        left: Dp,
        top: Dp
    ) {
        val bounds = onNodeWithTag(tag).getUnclippedBoundsInRoot()
        assertExact(left, bounds.left, "$tag's left")
        assertExact(top, bounds.top, "$tag's top")
    }

    private fun assertExact(
        expected: Dp,
        actual: Dp,
        what: String
    ) {
        assertTrue(abs((expected - actual).value) < EXACT, "$what: expected $expected, was $actual")
    }

    /** What TalkBack is told of the handle's value. */
    private fun ComposeUiTest.handleSays(): String? =
        onNodeWithTag(HANDLE).fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription)

    /** The test tag of the node with the focus, if there is one. */
    private fun ComposeUiTest.focused(): String? = onAllNodes(isFocused()).fetchSemanticsNodes().singleOrNull()
        ?.config?.getOrNull(SemanticsProperties.TestTag)

    private fun SemanticsNodeInteraction.fetchText(): String =
        fetchSemanticsNode().config[SemanticsProperties.Text].joinToString { it.text }

    private fun ComposeUiTest.isPlaced(tag: String): Boolean =
        onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().any { it.layoutInfo.isPlaced }

    private fun ComposeUiTest.exists(tag: String): Boolean =
        onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun ComposeUiTest.width(tag: String): Dp = onNodeWithTag(tag).getUnclippedBoundsInRoot().width

    private fun ComposeUiTest.assertBounds(
        tag: String,
        left: Dp,
        width: Dp
    ) {
        val bounds = onNodeWithTag(tag).getUnclippedBoundsInRoot()
        assertClose(left, bounds.left, "$tag's left")
        assertClose(width, bounds.width, "$tag's width")
    }

    private fun assertClose(
        expected: Dp,
        actual: Dp,
        what: String = ""
    ) {
        assertTrue(abs((expected - actual).value) <= SLOP, "$what: expected $expected, was $actual")
    }

    private companion object {
        const val KEY = "doc"
        const val MAIN = "SupportingPaneMain_$KEY"
        const val SUPPORTING = "SupportingPaneSupporting_$KEY"
        const val HANDLE = "SupportingPaneHandle_$KEY"
        const val SCRIM = "SupportingPaneScrim_$KEY"
        const val CLOSE = "SupportingPaneClose_$KEY"
        const val SCOPE = "scope"
        const val COUNTER = "counter"
        const val MAIN_CONTROL = "main_control"
        const val SUPPORTING_CONTROL = "supporting_control"
        const val MAIN_WINDOW = "main_window"
        const val SUPPORTING_WINDOW = "supporting_window"
        const val OUTSIDE = "outside"

        /** What takes the focus in the sheet: its close button and the supporting pane's two controls. */
        val IN_THE_SHEET = setOf(CLOSE, COUNTER, SUPPORTING_CONTROL)

        /** What takes the focus in the supporting pane where it is in the main content's place. */
        val IN_THE_PANE = setOf(COUNTER, SUPPORTING_CONTROL)

        /** More Tabs than the sheet has stops, to see the focus stay among them and not go out. */
        const val TABS = 4

        /** Moves of 40 pixels that pull the bottom sheet farther than it closes at. */
        const val PULLS = 5

        /** Moves of 12 pixels, a few milliseconds apart, that fling the bottom sheet a short way. */
        const val FLICKS = 3

        /** Milliseconds between the moves of a slow pull, and of a flick. */
        const val SLOW = 300L
        const val FAST = 8L

        /** A slip of a pixel or two in a drag, and of rounding to pixels. */
        const val SLOP = 2f

        /** Less than a pixel: where a layout places a pane. */
        const val EXACT = 0.5f
    }
}
