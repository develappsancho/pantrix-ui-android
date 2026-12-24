package com.pantrixui.android.components

import android.app.Activity
import android.view.View
import androidx.activity.ComponentDialog
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.modal.LocalModalBarGrounds
import com.pantrixui.android.components.overlay.modal.ModalHost
import com.pantrixui.android.components.overlay.modal.ModalPlacement
import com.pantrixui.android.components.overlay.sheet.PantrixSheet
import com.pantrixui.android.components.overlay.sheet.SheetColors
import com.pantrixui.android.components.overlay.sheet.SheetEdge
import com.pantrixui.android.components.overlay.sheet.SheetStyle
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.advanceTimeByFrame
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A sheet along the bottom edge. What it has from the modal it is shown in is held by [ModalTest], and a sheet along
 * the end edge by [SideSheetTest]; here is what a sheet adds, and the drags that move it.
 *
 * A drag settles in a coroutine once the finger lifts, so every test that drags waits for idle before it looks at the
 * result.
 *
 * The test scene starts in keyboard input mode, where the first control takes focus on opening, and focus opens a
 * half-open sheet fully; the tests of the half-open stop switch to touch mode, as a phone starts.
 *
 * The test scene has no status bar either, so a sheet over the status bar is only as tall as a full-screen one here;
 * what it keeps clear under the bar is [SheetStatusBarTest]'s.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every behaviour of the sheet along each edge, in its own window.
class SheetTest {
    @Test
    fun nothing_is_composed_while_hidden() = runComposeUiTest {
        setContent { TestTheme { SortSheet(visible = false) } }
        untilShown()
        onNode(isDialog()).assertDoesNotExist()
        onNodeWithTag(SHEET).assertDoesNotExist()
    }

    @Test
    fun the_title_names_the_sheet_and_is_its_heading() = runComposeUiTest {
        setContent { TestTheme { SortSheet() } }
        untilShown()
        onNode(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, TITLE)).assertExists()
        onNodeWithText(TITLE).assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        assertEquals(TITLE_SIZE_SP, onNodeWithText(TITLE).textLayout().layoutInput.style.fontSize.value)
    }

    @Test
    fun the_sheet_meets_the_bottom_edge_of_the_window() = runComposeUiTest {
        setContent { TestTheme { SortSheet() } }
        untilShown()
        assertEquals(window().bottom, sheet().bottom)
        assertTrue(sheet().top > window().center.y, "a short sheet is as tall as what it holds")
    }

    /**
     * A layout that composes while it measures throws its content away inside a measuring pass when its room crosses a
     * line. An open sheet that is thrown away there goes with it, its window too, and comes back with the room.
     */
    @Test
    fun a_sheet_whose_call_is_thrown_away_while_the_window_is_measured_goes_with_it() = runComposeUiTest {
        var width by mutableStateOf(600.dp)
        setContent { TestTheme { WhileItHasRoom(width) { SortSheet() } } }
        untilShown()
        onNodeWithTag(SHEET).assertExists()

        width = 400.dp
        waitForIdle()
        onNodeWithText(NO_ROOM_FOR_IT).assertExists()
        onNodeWithTag(SHEET).assertDoesNotExist()

        width = 600.dp
        untilShown()
        onNodeWithTag(SHEET).assertExists()
    }

    /** The test window is 1024dp wide: wider than the widest a sheet gets. */
    @Test
    fun in_a_wide_window_the_sheet_is_as_wide_as_the_style_says_and_stands_in_the_middle() = runComposeUiTest {
        setContent { TestTheme { SortSheet() } }
        untilShown()
        assertEquals(dp(MAX_WIDTH), sheet().width)
        assertEquals(window().center.x, sheet().center.x, absoluteTolerance = 1f)
    }

    @Test
    fun the_call_s_own_style_goes_over_the_theme_s() = runComposeUiTest {
        setContent { TestTheme { SortSheet(style = SheetStyle(maxWidth = 480.dp)) } }
        untilShown()
        assertEquals(dp(480), sheet().width)
    }

    @Test
    fun the_sheet_slides_in_and_out_over_several_frames() = runComposeUiTest {
        var visible by mutableStateOf(false)
        setContent { TestTheme(motion = PantrixMotion()) { SortSheet(visible = visible, touch = true) } }
        untilShown()
        waitForIdle()
        mainClock.autoAdvance = false
        visible = true
        untilShown()
        val entering = sheetEdgesFrameByFrame { it.top }
        assertTrue(entering.distinct().size >= MIN_MOVING_FRAMES, "the sheet slides in over several frames: $entering")
        assertEquals(entering.min(), entering.last(), "and rests at the highest place it reached: $entering")
        visible = false
        val leaving = sheetEdgesFrameByFrame { it.top }
        assertTrue(leaving.distinct().size >= MIN_MOVING_FRAMES, "the sheet slides out over several frames: $leaving")
        assertEquals(leaving.min(), leaving.first(), "back down to the edge it came from: $leaving")
        assertTrue(onAllNodes(hasTestTag(SHEET)).fetchSemanticsNodes().isEmpty(), "and has left")
    }

    /** With motion reduced the theme's durations are nothing: the sheet is in its place as soon as it is there. */
    @Test
    fun with_motion_reduced_the_sheet_does_not_slide() = runComposeUiTest {
        var visible by mutableStateOf(false)
        setContent {
            TestTheme(motion = PantrixMotion(reduceMotion = true)) { SortSheet(visible = visible, touch = true) }
        }
        untilShown()
        waitForIdle()
        mainClock.autoAdvance = false
        visible = true
        untilShown()
        val entering = sheetEdgesFrameByFrame { it.top }
        assertTrue(entering.distinct().size <= AT_ONCE_FRAMES, "the sheet slid in: $entering")
        visible = false
        val leaving = sheetEdgesFrameByFrame { it.top }
        assertTrue(leaving.distinct().size <= AT_ONCE_FRAMES, "the sheet slid out: $leaving")
    }

    @Test
    fun with_motion_reduced_the_scrim_does_not_fade() = runComposeUiTest {
        var visible by mutableStateOf(false)
        setContent {
            TestTheme(motion = PantrixMotion(reduceMotion = true)) { SortSheet(visible = visible, touch = true) }
        }
        untilShown()
        waitForIdle()
        mainClock.autoAdvance = false
        visible = true
        untilShown()
        val coming = scrimFrameByFrame().distinct()
        assertTrue(coming.size <= AT_ONCE_FRAMES, "the scrim faded in: $coming")
        visible = false
        val going = scrimFrameByFrame().distinct()
        assertTrue(going.size <= AT_ONCE_FRAMES, "the scrim faded out: $going")
    }

    @Test
    fun a_long_drag_down_asks_to_close_and_says_how() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var dismissed = 0
        setContent { TestTheme(analytics = analytics) { SortSheet(onDismissRequest = { dismissed++ }) } }
        untilShown()
        onNodeWithText(TITLE).performTouchInput { slowDrag(Offset(0f, 200f)) }
        waitForIdle()
        assertEquals(1, dismissed)
        val dismissals = analytics.events.filter { it.action == "dismiss" }
        assertEquals(listOf("drag"), dismissals.map { it.props["via"] })
        assertEquals(SHEET, dismissals.single().testTag)
    }

    @Test
    fun a_short_drag_moves_the_sheet_and_it_settles_back() = runComposeUiTest {
        var dismissed = 0
        setContent { TestTheme { SortSheet(onDismissRequest = { dismissed++ }) } }
        untilShown()
        val before = onNodeWithText(TITLE).fetchSemanticsNode().boundsInRoot
        onNodeWithText(TITLE).performTouchInput {
            down(center)
            // Slowly, in small steps, so that lifting is not a fling.
            repeat(times = 8) { moveBy(Offset(0f, 5f), delayMillis = 100) }
        }
        waitForIdle()
        val dragged = onNodeWithText(TITLE).fetchSemanticsNode().boundsInRoot
        assertTrue(dragged.top > before.top, "the sheet follows the finger: ${dragged.top} > ${before.top}")
        onNodeWithText(TITLE).performTouchInput { up() }
        waitForIdle()
        assertEquals(0, dismissed)
        assertEquals(before, onNodeWithText(TITLE).fetchSemanticsNode().boundsInRoot)
    }

    /**
     * A sheet under a finger stands still as the finger sees it, and Compose leaves out a move that no part of the
     * press sees as a change of place. Where a touch moves in whole pixels, as it does here, every other move would be
     * left out and the sheet would follow at half the finger's speed. The modal's window is a part of every press that
     * stands still, so every move is taken.
     */
    @Test
    fun the_sheet_follows_a_finger_that_moves_in_whole_pixels_all_the_way() = runComposeUiTest {
        setContent { TestTheme { SortSheet() } }
        untilShown()
        val before = sheet().top
        var slop = 0f
        onNodeWithText(TITLE).performTouchInput {
            slop = viewConfiguration.touchSlop
            down(center)
            repeat(times = 10) { moveBy(Offset(0f, 10f), delayMillis = 30) }
        }
        waitForIdle()
        // As far as the finger went, less what a touch has to move before it is a drag.
        assertEquals(100f - slop, sheet().top - before, absoluteTolerance = 1f)
    }

    @Test
    fun a_quick_short_flick_down_asks_to_close() = runComposeUiTest {
        var dismissed = 0
        setContent { TestTheme { SortSheet(onDismissRequest = { dismissed++ }) } }
        untilShown()
        onNodeWithText(TITLE).performTouchInput {
            swipeDown(startY = centerY, endY = centerY + 40f, durationMillis = 50)
        }
        waitForIdle()
        assertEquals(1, dismissed)
    }

    /**
     * A drag too short to close the sheet by how far it went closes it only if the finger is still moving fast enough
     * as it lifts: 125dp a second, and a pixel is a dp here. A side sheet takes 400, so the faster of these two tells
     * the two speeds apart as well.
     */
    @Test
    fun a_short_drag_closes_only_when_it_is_let_go_faster_than_the_closing_speed() = runComposeUiTest {
        var dismissed = 0
        setContent { TestTheme { SortSheet(onDismissRequest = { dismissed++ }) } }
        untilShown()
        onNodeWithText(TITLE).performTouchInput {
            swipeDown(startY = centerY, endY = centerY + SHORT_DRAG, durationMillis = 900)
        }
        waitForIdle()
        assertEquals(0, dismissed, "let go at 67 pixels a second")
        onNodeWithText(TITLE).performTouchInput {
            swipeDown(startY = centerY, endY = centerY + SHORT_DRAG, durationMillis = 200)
        }
        waitForIdle()
        assertEquals(1, dismissed, "let go at 300 pixels a second")
    }

    /**
     * The same on what the sheet holds: content at its top passes the drag on to the sheet, and its fling settles the
     * sheet by how fast the finger lifted.
     */
    @Test
    fun a_short_drag_on_content_at_its_top_closes_only_when_it_is_let_go_fast_enough() = runComposeUiTest {
        var dismissed = 0
        setContent { TestTheme { SortSheet(touch = true, onDismissRequest = { dismissed++ }) } }
        untilShown()
        onNodeWithText(FIRST_OPTION).performTouchInput {
            swipeDown(startY = centerY, endY = centerY + SHORT_DRAG, durationMillis = 900)
        }
        waitForIdle()
        assertEquals(0, dismissed, "let go at 67 pixels a second")
        onNodeWithText(FIRST_OPTION).performTouchInput {
            swipeDown(startY = centerY, endY = centerY + SHORT_DRAG, durationMillis = 200)
        }
        waitForIdle()
        assertEquals(1, dismissed, "let go at 300 pixels a second")
    }

    /** The sheet never hides itself: a caller that keeps it open after a drag gets it back where it was. */
    @Test
    fun a_sheet_that_is_kept_open_after_a_drag_down_comes_back_up() = runComposeUiTest {
        var dismissed = 0
        setContent { TestTheme { SortSheet(onDismissRequest = { dismissed++ }) } }
        untilShown()
        val before = sheet()
        onNodeWithText(TITLE).performTouchInput { slowDrag(Offset(0f, 200f)) }
        waitForIdle()
        assertEquals(1, dismissed)
        assertEquals(before, sheet())
    }

    @Test
    fun with_overscroll_off_a_drag_down_on_content_at_its_top_leaves_the_sheet_where_it_is() = runComposeUiTest {
        var dismissed = 0
        setContent {
            TestTheme {
                SortSheet(
                    rows = LONG_ROWS,
                    overscrollMovesSheet = false,
                    touch = true,
                    onDismissRequest = { dismissed++ }
                )
            }
        }
        untilShown()
        val before = sheet()
        onNodeWithText(FIRST_OPTION).performTouchInput {
            swipeDown(startY = centerY, endY = centerY + 500f, durationMillis = 400)
        }
        waitForIdle()
        assertEquals(0, dismissed)
        assertEquals(before, sheet())
    }

    @Test
    fun with_overscroll_off_the_title_still_drags_the_sheet_closed() = runComposeUiTest {
        var dismissed = 0
        setContent {
            TestTheme { SortSheet(rows = LONG_ROWS, overscrollMovesSheet = false, onDismissRequest = { dismissed++ }) }
        }
        untilShown()
        onNodeWithText(TITLE).performTouchInput { slowDrag(Offset(0f, 200f)) }
        waitForIdle()
        assertEquals(1, dismissed)
    }

    /**
     * With the sheet's own scroll area off, what it holds may not scroll at all. A drag on it is then a drag on the
     * sheet, and moves it, unless the content must not move the sheet down: then only the handle and the title do.
     */
    @Test
    fun a_drag_on_content_that_does_not_scroll_moves_the_sheet_unless_overscroll_is_off() = runComposeUiTest {
        var overscrollMovesSheet by mutableStateOf(true)
        var dismissed = 0
        setContent {
            TestTheme { PlainSheet(overscrollMovesSheet = overscrollMovesSheet, onDismissRequest = { dismissed++ }) }
        }
        untilShown()
        onNodeWithText(PLAIN_TEXT).performTouchInput { slowDrag(Offset(0f, 200f)) }
        waitForIdle()
        assertEquals(1, dismissed)

        overscrollMovesSheet = false
        waitForIdle()
        val before = sheet()
        onNodeWithText(PLAIN_TEXT).performTouchInput { slowDrag(Offset(0f, 200f)) }
        waitForIdle()
        assertEquals(1, dismissed)
        assertEquals(before, sheet())
        onNodeWithText(TITLE).performTouchInput { slowDrag(Offset(0f, 200f)) }
        waitForIdle()
        assertEquals(2, dismissed)
    }

    @Test
    fun a_half_open_sheet_opens_with_its_top_at_the_middle_of_the_window() = runComposeUiTest {
        setContent { TestTheme { SortSheet(rows = LONG_ROWS, halfOpen = true, touch = true) } }
        untilShown()
        waitForIdle()
        assertEquals(window().center.y, sheet().top, absoluteTolerance = 1f)
    }

    @Test
    fun a_drag_up_opens_a_half_open_sheet_fully_and_a_drag_down_brings_it_back() = runComposeUiTest {
        var dismissed = 0
        setContent {
            TestTheme { SortSheet(rows = LONG_ROWS, halfOpen = true, touch = true, onDismissRequest = { dismissed++ }) }
        }
        untilShown()
        waitForIdle()
        onNodeWithText(TITLE).performTouchInput { slowDrag(Offset(0f, -300f)) }
        waitForIdle()
        assertEquals(margin(), sheet().top, absoluteTolerance = 1f)
        onNodeWithText(TITLE).performTouchInput { slowDrag(Offset(0f, 150f)) }
        waitForIdle()
        assertEquals(window().center.y, sheet().top, absoluteTolerance = 1f)
        assertEquals(0, dismissed)
    }

    @Test
    fun from_half_open_a_drag_down_asks_to_close() = runComposeUiTest {
        var dismissed = 0
        setContent {
            TestTheme { SortSheet(rows = LONG_ROWS, halfOpen = true, touch = true, onDismissRequest = { dismissed++ }) }
        }
        untilShown()
        waitForIdle()
        onNodeWithText(TITLE).performTouchInput { slowDrag(Offset(0f, 150f)) }
        waitForIdle()
        assertEquals(1, dismissed)
    }

    @Test
    fun a_drag_up_on_the_content_opens_a_half_open_sheet_even_with_overscroll_off() = runComposeUiTest {
        setContent {
            TestTheme { SortSheet(rows = LONG_ROWS, halfOpen = true, overscrollMovesSheet = false, touch = true) }
        }
        untilShown()
        waitForIdle()
        onNodeWithText(FIRST_OPTION).performTouchInput {
            swipeUp(startY = centerY, endY = centerY - 300f, durationMillis = 400)
        }
        waitForIdle()
        assertEquals(margin(), sheet().top, absoluteTolerance = 1f)
    }

    @Test
    fun a_short_content_has_no_half_open_stop() = runComposeUiTest {
        setContent { TestTheme { SortSheet(halfOpen = true, touch = true) } }
        untilShown()
        waitForIdle()
        assertEquals(window().bottom, sheet().bottom)
        assertTrue(sheet().top > window().center.y, "the sheet is as tall as what it holds: ${sheet().top}")
        onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.Expand)).assertDoesNotExist()
        onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse)).assertDoesNotExist()
    }

    /** Keyboard input mode: the first control takes focus as the sheet opens. */
    @Test
    fun focus_moving_into_a_half_open_sheet_opens_it_fully() = runComposeUiTest {
        setKeyboardContent { TestTheme { SortSheet(rows = LONG_ROWS, halfOpen = true) } }
        untilShown()
        waitForIdle()
        assertEquals(margin(), sheet().top, absoluteTolerance = 1f)
    }

    @Test
    fun a_screen_reader_opens_a_half_open_sheet_fully_and_brings_it_back() = runComposeUiTest {
        setContent { TestTheme { SortSheet(rows = LONG_ROWS, halfOpen = true, touch = true) } }
        untilShown()
        waitForIdle()
        val expand = SemanticsMatcher.keyIsDefined(SemanticsActions.Expand)
        val collapse = SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse)
        onNode(collapse).assertDoesNotExist()
        onNode(expand).performSemanticsAction(SemanticsActions.Expand)
        waitForIdle()
        assertEquals(margin(), sheet().top, absoluteTolerance = 1f)
        onNode(expand).assertDoesNotExist()
        onNode(collapse).performSemanticsAction(SemanticsActions.Collapse)
        waitForIdle()
        assertEquals(window().center.y, sheet().top, absoluteTolerance = 1f)
    }

    /** The stop a sheet was left on belongs to that opening: the next one starts half open again. */
    @Test
    fun a_half_open_sheet_that_was_opened_fully_and_closed_opens_half_open_again() = runComposeUiTest {
        var visible by mutableStateOf(true)
        setContent { TestTheme { SortSheet(visible = visible, rows = LONG_ROWS, halfOpen = true, touch = true) } }
        untilShown()
        waitForIdle()
        onNodeWithText(TITLE).performTouchInput { slowDrag(Offset(0f, -300f)) }
        waitForIdle()
        assertEquals(margin(), sheet().top, absoluteTolerance = 1f)

        visible = false
        waitForIdle()
        visible = true
        untilShown()
        waitForIdle()
        assertEquals(window().center.y, sheet().top, absoluteTolerance = 1f)
    }

    /** A screen reader's action moves the sheet as a drag would have: over the theme's motion, not in one step. */
    @Test
    fun the_expand_action_moves_the_sheet_there_over_several_frames() = runComposeUiTest {
        setContent {
            TestTheme(motion = PantrixMotion()) { SortSheet(rows = LONG_ROWS, halfOpen = true, touch = true) }
        }
        untilShown()
        waitForIdle()
        mainClock.autoAdvance = false
        onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.Expand)).performSemanticsAction(SemanticsActions.Expand)
        val rising = sheetEdgesFrameByFrame { it.top }
        assertTrue(rising.distinct().size >= MIN_MOVING_FRAMES, "the sheet rises over several frames: $rising")
        assertEquals(margin(), rising.last(), absoluteTolerance = 1f)
    }

    @Test
    fun a_full_screen_sheet_fills_the_window_however_short_its_content() = runComposeUiTest {
        setContent { TestTheme { SortSheet(fullScreen = true) } }
        untilShown()
        // No strip of scrim is kept above it: the sheet starts where the window does.
        assertEquals(window().top, sheet().top)
        assertEquals(window().bottom, sheet().bottom)
    }

    /**
     * In a sheet as tall as the window, what it holds has all the height under the title, however short it is: a drag
     * anywhere under the last row is still a drag on the scroll area.
     */
    @Test
    fun in_a_full_screen_sheet_the_scroll_area_reaches_the_bottom_of_the_window() = runComposeUiTest {
        setContent { TestTheme { SortSheet(fullScreen = true) } }
        untilShown()
        val scrollArea = onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
        assertEquals(window().bottom, scrollArea.fetchSemanticsNode().boundsInRoot.bottom)
    }

    @Test
    fun a_full_screen_sheet_over_the_status_bar_fills_the_whole_window() = runComposeUiTest {
        setContent { TestTheme { SortSheet(fullScreen = true, coverStatusBar = true) } }
        untilShown()
        assertEquals(window().top, sheet().top)
        assertEquals(window().bottom, sheet().bottom)
    }

    @Test
    fun a_half_open_sheet_over_the_status_bar_opens_fully_to_the_top_of_the_window() = runComposeUiTest {
        setContent {
            TestTheme {
                SortSheet(rows = LONG_ROWS, halfOpen = true, fullScreen = true, coverStatusBar = true, touch = true)
            }
        }
        untilShown()
        waitForIdle()
        assertEquals(window().center.y, sheet().top, absoluteTolerance = 1f)
        onNodeWithText(TITLE).performTouchInput { slowDrag(Offset(0f, -500f)) }
        waitForIdle()
        assertEquals(window().top, sheet().top, absoluteTolerance = 1f)
    }

    @Test
    fun covering_the_status_bar_does_nothing_without_full_screen() = runComposeUiTest {
        setContent { TestTheme { SortSheet(coverStatusBar = true) } }
        untilShown()
        assertEquals(window().bottom, sheet().bottom)
        assertTrue(sheet().top > window().center.y, "the sheet stays as tall as its content: ${sheet().top}")
    }

    @Test
    fun with_scroll_content_off_a_lazy_column_composes_the_rows_in_view_and_scrolls_to_the_rest() = runComposeUiTest {
        setContent { TestTheme { SortSheet(lazyRows = LONG_LAZY_ROWS) } }
        untilShown()
        onNodeWithText("Row $LONG_LAZY_ROWS").assertDoesNotExist()
        onNode(hasScrollToIndexAction()).performScrollToIndex(ITEMS_BEFORE_LAZY_ROWS + LONG_LAZY_ROWS - 1)
        onNodeWithText("Row $LONG_LAZY_ROWS").assertIsDisplayed()
        assertTrue(sheet().top >= window().top, "the sheet stays inside the window: ${sheet().top}")
    }

    @Test
    fun a_short_lazy_column_keeps_the_sheet_as_short_as_its_rows() = runComposeUiTest {
        setContent { TestTheme { SortSheet(lazyRows = SHORT_LAZY_ROWS) } }
        untilShown()
        assertEquals(window().bottom, sheet().bottom)
        assertTrue(sheet().top > window().center.y, "a few rows make a short sheet: ${sheet().top}")
    }

    @Test
    fun a_long_drag_down_on_a_lazy_column_at_its_top_asks_to_close() = runComposeUiTest {
        var dismissed = 0
        setContent { TestTheme { SortSheet(lazyRows = LONG_LAZY_ROWS, onDismissRequest = { dismissed++ }) } }
        untilShown()
        onNodeWithText(FIRST_OPTION).performTouchInput {
            swipeDown(startY = centerY, endY = centerY + 500f, durationMillis = 500)
        }
        waitForIdle()
        assertEquals(1, dismissed)
    }

    @Test
    fun with_overscroll_off_a_drag_down_on_a_lazy_column_at_its_top_leaves_the_sheet_where_it_is() = runComposeUiTest {
        var dismissed = 0
        setContent {
            TestTheme {
                SortSheet(lazyRows = LONG_LAZY_ROWS, overscrollMovesSheet = false, onDismissRequest = { dismissed++ })
            }
        }
        untilShown()
        val before = sheet()
        onNodeWithText(FIRST_OPTION).performTouchInput {
            swipeDown(startY = centerY, endY = centerY + 500f, durationMillis = 500)
        }
        waitForIdle()
        assertEquals(0, dismissed)
        assertEquals(before, sheet())
    }

    @Test
    fun a_drag_up_on_a_lazy_column_opens_a_half_open_sheet_fully_before_it_scrolls() = runComposeUiTest {
        setContent { TestTheme { SortSheet(lazyRows = LONG_LAZY_ROWS, halfOpen = true, touch = true) } }
        untilShown()
        waitForIdle()
        assertEquals(window().center.y, sheet().top, absoluteTolerance = 1f)
        onNodeWithText(FIRST_OPTION).performTouchInput {
            swipeUp(startY = centerY, endY = centerY - 300f, durationMillis = 400)
        }
        waitForIdle()
        assertEquals(margin(), sheet().top, absoluteTolerance = 1f)
        onNodeWithText(FIRST_OPTION).assertIsDisplayed()
    }

    /**
     * A quick flick down: the finger lifts well below the top, and the fling carries the list back past its first row.
     * Only a drag that moved the sheet closes it.
     */
    @Test
    fun a_fling_that_takes_a_lazy_column_back_past_its_top_leaves_the_sheet_open() = runComposeUiTest {
        var dismissed = 0
        setContent {
            TestTheme { SortSheet(lazyRows = LONG_LAZY_ROWS, touch = true, onDismissRequest = { dismissed++ }) }
        }
        untilShown()
        onNode(hasScrollToIndexAction()).performScrollToIndex(index = 20)
        waitForIdle()
        val before = sheet()
        onNode(hasScrollToIndexAction()).performTouchInput {
            swipeDown(startY = centerY, endY = centerY + 150f, durationMillis = 30)
        }
        waitForIdle()
        onNodeWithText(FIRST_OPTION).assertIsDisplayed()
        assertEquals(0, dismissed)
        assertEquals(before, sheet())
    }

    /**
     * The scroll area spans the sheet. As wide as its widest row, it would miss a drag beside the rows, and the
     * content would never scroll from there.
     */
    @Test
    fun a_drag_beside_short_rows_still_scrolls_the_content() = runComposeUiTest {
        setContent { TestTheme { SortSheet(rows = LONG_ROWS, touch = true) } }
        untilShown()
        val before = onNodeWithText("Row 1").fetchSemanticsNode().boundsInRoot.top
        onNodeWithTag(SHEET).performTouchInput {
            val beside = right - 20f
            swipe(start = Offset(beside, bottom - 100f), end = Offset(beside, bottom - 400f), durationMillis = 300)
        }
        waitForIdle()
        val after = onNodeWithText("Row 1").fetchSemanticsNode().boundsInRoot.top
        assertTrue(after < before, "the content scrolled: $after < $before")
    }

    @Test
    fun a_sheet_that_is_not_dismissible_ignores_drags_the_scrim_and_escape() = runComposeUiTest {
        var dismissed = 0
        setContent { TestTheme { SortSheet(dismissible = false, onDismissRequest = { dismissed++ }) } }
        untilShown()
        val before = sheet()
        onNodeWithText(TITLE).performTouchInput {
            swipeDown(startY = centerY, endY = centerY + 300f, durationMillis = 200)
        }
        onNode(isDialog()).performTouchInput { click(Offset(1f, 1f)) }
        onNodeWithTag(APPLY).performKeyInput { pressKey(Key.Escape) }
        waitForIdle()
        assertEquals(0, dismissed)
        assertEquals(before, sheet())
    }

    @Test
    fun a_half_open_sheet_that_is_not_dismissible_moves_between_its_stops_but_never_closes() = runComposeUiTest {
        var dismissed = 0
        setContent {
            TestTheme {
                SortSheet(
                    rows = LONG_ROWS,
                    halfOpen = true,
                    dismissible = false,
                    touch = true,
                    onDismissRequest = { dismissed++ }
                )
            }
        }
        untilShown()
        waitForIdle()
        onNodeWithText(TITLE).performTouchInput { slowDrag(Offset(0f, 200f)) }
        waitForIdle()
        assertEquals(window().center.y, sheet().top, absoluteTolerance = 1f)
        onNodeWithText(TITLE).performTouchInput { slowDrag(Offset(0f, -300f)) }
        waitForIdle()
        assertEquals(margin(), sheet().top, absoluteTolerance = 1f)
        assertEquals(0, dismissed)
    }

    /** It cannot be dragged away either: under a finger that goes on down, it stops at its half-open place. */
    @Test
    fun a_half_open_sheet_that_is_not_dismissible_stops_at_its_half_open_place_under_the_finger() = runComposeUiTest {
        setContent { TestTheme { SortSheet(rows = LONG_ROWS, halfOpen = true, dismissible = false, touch = true) } }
        untilShown()
        waitForIdle()
        onNodeWithText(TITLE).performTouchInput {
            down(center)
            repeat(times = 10) { moveBy(Offset(0f, 20f), delayMillis = 30) }
        }
        waitForIdle()
        assertEquals(window().center.y, sheet().top, absoluteTolerance = 1f)
        onNodeWithText(TITLE).performTouchInput { up() }
    }

    /** Down is down in every layout: only a side sheet turns its drag around where reading starts at the right. */
    @Test
    fun in_a_right_to_left_layout_a_drag_down_moves_the_sheet_down() = runComposeUiTest {
        setContent { TestTheme(locale = PantrixLocale.Arabic) { SortSheet() } }
        untilShown()
        val before = sheet().top
        var slop = 0f
        onNodeWithText(TITLE).performTouchInput {
            slop = viewConfiguration.touchSlop
            down(center)
            repeat(times = 10) { moveBy(Offset(0f, 10f), delayMillis = 30) }
        }
        waitForIdle()
        assertEquals(100f - slop, sheet().top - before, absoluteTolerance = 1f)
        onNodeWithText(TITLE).performTouchInput { up() }
    }

    /**
     * The handle says that a drag does something: close the sheet, or move it between its stops. It stands in the
     * middle of a row of its own over the title. A sheet a drag cannot move has none, and its title stands at the
     * sheet's own padding from the top. Either way the title's line keeps that padding to both sides.
     */
    @Test
    fun a_sheet_a_drag_can_move_has_a_handle_over_its_title_and_one_it_cannot_has_none() = runComposeUiTest {
        var dismissible by mutableStateOf(true)
        setContent { TestTheme { SortSheet(dismissible = dismissible) } }
        untilShown()

        fun titleBelowTheTop(): Float {
            val title = onNodeWithText(TITLE).fetchSemanticsNode().boundsInRoot
            return title.top - sheet().top
        }
        assertEquals(dp(HANDLE_ROW + GAP_UNDER_HANDLE), titleBelowTheTop(), absoluteTolerance = 1f)
        val title = onNodeWithText(TITLE).fetchSemanticsNode().boundsInRoot
        assertEquals(dp(PADDING), title.left - sheet().left, "the title's start")
        assertEquals(dp(PADDING), sheet().right - title.right, "the title's end")
        val handle = assertNotNull(handle(), "no handle on a sheet a drag closes")
        assertEquals(HANDLE_HEIGHT, handle.height)
        // A pill: its round ends are soft, and a pixel or two of each is not the handle's colour.
        assertTrue(handle.width in HANDLE_WIDTH - 4..HANDLE_WIDTH, "the handle is ${handle.width} wide")
        assertEquals(HANDLE_ROOM, handle.top)
        assertTrue(abs(drawnAs(SHEET).width / 2 - handle.center.x) <= 1, "the handle is not in the middle: $handle")

        dismissible = false
        waitForIdle()
        assertEquals(dp(PADDING), titleBelowTheTop(), absoluteTolerance = 1f)
        assertNull(handle(), "a handle on a sheet no drag moves")
    }

    /**
     * A tall sheet stops short of the top of the window: the strip left over it is scrim, and Android's touch target,
     * 48dp, for a tap that closes the sheet.
     */
    @Test
    fun the_strip_above_a_tall_sheet_is_as_tall_as_a_touch_target() = runComposeUiTest {
        val strip = 48
        setContent { TestTheme { SortSheet(rows = LONG_ROWS, touch = true) } }
        untilShown()
        assertEquals(window().top + strip, sheet().top)
    }

    /** The corners at the window's edge are square, and the two that face the app are round. */
    @Test
    fun only_the_top_corners_are_round() = runComposeUiTest {
        setContent { TestTheme { SortSheet() } }
        untilShown()
        val drawn = drawnAs(SHEET)
        assertTrue(!drawn[0, 0].isCloseTo(LIGHT_THEME.surface), "the top start corner is square")
        assertTrue(!drawn[drawn.width - 1, 0].isCloseTo(LIGHT_THEME.surface), "the top end corner is")
        assertClose(LIGHT_THEME.surface, drawn[0, drawn.height - 1], "the bottom start corner")
        assertClose(LIGHT_THEME.surface, drawn[drawn.width - 1, drawn.height - 1], "the bottom end corner")
    }

    /**
     * A sheet that floats over the scrim casts a shadow on it, and one with no elevation casts none: the scrim right
     * above the sheet is stronger under the first. How much stronger differs from one renderer to the next.
     */
    @Test
    fun the_sheet_casts_a_shadow_on_the_scrim_where_its_style_floats_it() = runComposeUiTest {
        var elevation by mutableStateOf(SHADOW_ELEVATION.dp)
        setContent { TestTheme { SortSheet(style = SheetStyle(elevation = elevation)) } }
        untilShown()

        // The window is drawn over nothing here, so the scrim and a shadow on it are a black of some strength.
        fun scrimRightAboveTheSheet(): Float {
            val sheet = sheet()
            val window = onNode(isDialog()).captureToImage().toPixelMap()
            val above = window[sheet.center.x.roundToInt(), sheet.top.roundToInt() - 2]
            return above.compositeOver(Color.White).luminance()
        }
        val shaded = scrimRightAboveTheSheet()
        elevation = 0.dp
        waitForIdle()
        val plain = scrimRightAboveTheSheet()
        assertTrue(shaded < plain, "no shadow over the sheet: the scrim is $shaded light there, and $plain without one")
    }

    /** A handle is what a sheet along the bottom edge is closed by; the button is the side sheet's. */
    @Test
    fun a_sheet_along_the_bottom_edge_has_no_close_button() = runComposeUiTest {
        setContent { TestTheme { SortSheet() } }
        untilShown()
        onNodeWithTag(CLOSE).assertDoesNotExist()
    }

    /**
     * A sheet travels its whole height, so it enters over the theme's slow duration and leaves over its normal one,
     * and its scrim fades with it. Each theme here has one long duration, and the others are over in two frames.
     */
    @Test
    fun the_sheet_enters_over_the_slow_duration_and_leaves_over_the_normal_one() = runComposeUiTest {
        var motion by mutableStateOf(SLOW_IS_LONG)
        var visible by mutableStateOf(false)
        setContent { TestTheme(motion = motion) { SortSheet(visible = visible, touch = true) } }
        untilShown()
        waitForIdle()
        mainClock.autoAdvance = false
        visible = true
        untilShown()
        val slowEnter = sheetEdgesFrameByFrame { it.top }.distinct().size
        visible = false
        val quickLeave = sheetEdgesFrameByFrame { it.top }.distinct().size
        assertTrue(slowEnter >= LONG_FRAMES, "the enter took $slowEnter frames of a long slow duration")
        assertTrue(quickLeave <= SHORT_FRAMES, "the leave took $quickLeave frames of a short normal duration")

        motion = NORMAL_IS_LONG
        advanceTimeByFrame()
        visible = true
        untilShown()
        val quickEnter = sheetEdgesFrameByFrame { it.top }.distinct().size
        visible = false
        val slowLeave = sheetEdgesFrameByFrame { it.top }.distinct().size
        assertTrue(quickEnter <= SHORT_FRAMES, "the enter took $quickEnter frames of a short slow duration")
        assertTrue(slowLeave >= LONG_FRAMES, "the leave took $slowLeave frames of a long normal duration")
    }

    /**
     * A sheet leaves as it was last asked for: a caller that uses one sheet for several things, and forgets which it
     * was as it closes, sees it go back to its own side and not to the bottom.
     */
    @Test
    fun a_sheet_leaves_by_the_edge_it_was_last_given() = runComposeUiTest {
        var kind by mutableStateOf<SheetEdge?>(SheetEdge.End)
        setContent {
            TestTheme(motion = NORMAL_IS_LONG) {
                PantrixSheet(
                    visible = kind != null,
                    onDismissRequest = { kind = null },
                    title = TITLE,
                    edge = kind ?: SheetEdge.Bottom,
                    fullScreen = kind == null,
                    tagKey = "sort"
                ) { PantrixText("One") }
            }
        }
        untilShown()
        mainClock.autoAdvance = false
        val before = onNodeWithTag(SHEET).fetchSemanticsNode().boundsInRoot
        kind = null
        val lefts = sheetEdgesFrameByFrame { it.left }
        assertTrue(lefts.last() > before.left + before.width / 2, "it went to its side: from ${before.left} to $lefts")
    }

    /**
     * The scrim fades for as long as the sheet slides: in over the slow duration, out over the normal one. Its
     * strength is read off a corner of the window, where nothing else is drawn, frame by frame. Each theme here has
     * one long duration, and the others are over in two frames.
     */
    @Test
    fun the_scrim_fades_in_over_the_slow_duration() = runComposeUiTest {
        var visible by mutableStateOf(false)
        setContent { TestTheme(motion = SLOW_IS_LONG) { SortSheet(visible = visible, touch = true) } }
        untilShown()
        waitForIdle()
        mainClock.autoAdvance = false
        visible = true
        untilShown()
        val coming = scrimFrameByFrame().distinct().size
        visible = false
        val going = scrimFrameByFrame().distinct().size
        assertTrue(coming >= LONG_FRAMES, "the scrim came in $coming steps over a long slow duration")
        assertTrue(going <= SHORT_FRAMES, "the scrim went in $going steps over a short normal duration")
    }

    @Test
    fun the_scrim_fades_out_over_the_normal_duration() = runComposeUiTest {
        var visible by mutableStateOf(false)
        setContent { TestTheme(motion = NORMAL_IS_LONG) { SortSheet(visible = visible, touch = true) } }
        untilShown()
        waitForIdle()
        mainClock.autoAdvance = false
        visible = true
        untilShown()
        val coming = scrimFrameByFrame().distinct().size
        visible = false
        val going = scrimFrameByFrame().distinct().size
        assertTrue(coming <= SHORT_FRAMES, "the scrim came in $coming steps over a short slow duration")
        assertTrue(going >= LONG_FRAMES, "the scrim went in $going steps over a long normal duration")
    }

    @Test
    fun the_scrim_and_escape_ask_to_close_and_say_how() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var dismissed = 0
        setKeyboardContent { TestTheme(analytics = analytics) { SortSheet(onDismissRequest = { dismissed++ }) } }
        untilShown()
        onNode(isDialog()).performTouchInput { click(Offset(1f, 1f)) }
        onNodeWithTag(APPLY).performKeyInput { pressKey(Key.Escape) }
        assertEquals(2, dismissed)
        assertEquals(
            listOf("scrim", "back"),
            analytics.events.filter { it.action == "dismiss" }.map { it.props["via"] }
        )
    }

    /**
     * The tagged sheet is the sheet as it is drawn: all of it is the sheet's fill, and the strip of scrim above a tall
     * one is no part of it. A press at its very top is a press on the sheet, and closes nothing.
     */
    @Test
    fun the_tagged_sheet_is_the_sheet_itself() = runComposeUiTest {
        var dismissed = 0
        setContent { TestTheme { SortSheet(rows = LONG_ROWS, touch = true, onDismissRequest = { dismissed++ }) } }
        untilShown()
        waitForIdle()
        val drawn = drawnAs(SHEET)
        assertEquals(IntRect(0, 0, drawn.width, drawn.height), drawn.boundsOf(LIGHT_THEME.surface))
        onNodeWithTag(SHEET).performTouchInput { click(Offset(centerX, 1f)) }
        assertEquals(0, dismissed)
    }

    /**
     * What a caller's modifier measures is the sheet too, and not the sheet with the strip above it. The tag stands
     * inside that modifier: where a caller pads the sheet, the tagged sheet is still the sheet as it is drawn.
     */
    @Test
    fun a_caller_s_modifier_is_on_the_sheet_itself() = runComposeUiTest {
        var measured = IntSize.Zero
        setContent {
            TestTheme {
                PantrixSheet(
                    visible = true,
                    onDismissRequest = {},
                    title = TITLE,
                    modifier = Modifier.padding(horizontal = CALLERS_PADDING.dp).onSizeChanged { measured = it },
                    tagKey = "sort"
                ) {
                    repeat(LONG_ROWS) { PantrixText("Row ${it + 1}") }
                }
            }
        }
        untilShown()
        waitForIdle()
        assertEquals(window().top + margin(), sheet().top)
        assertEquals(IntSize(sheet().width.roundToInt(), sheet().height.roundToInt()), measured)
        assertEquals(dp(MAX_WIDTH), sheet().width)
        val drawn = drawnAs(SHEET)
        assertEquals(IntRect(0, 0, drawn.width, drawn.height), drawn.boundsOf(LIGHT_THEME.surface))
    }

    /** The strip kept clear above a tall sheet is scrim: a click there, right over the sheet, asks to close. */
    @Test
    fun a_click_in_the_strip_above_a_tall_sheet_asks_to_close() = runComposeUiTest {
        var dismissed = 0
        setContent { TestTheme { SortSheet(rows = LONG_ROWS, onDismissRequest = { dismissed++ }) } }
        untilShown()
        waitForIdle()
        assertEquals(window().top + margin(), sheet().top)
        onNode(isDialog()).performTouchInput { click(Offset(centerX, margin() / 2)) }
        assertEquals(1, dismissed)
    }

    /**
     * Fully open over the status bar, the sheet covers the whole scrim, and Android's screen reader skips a covered
     * node: the scrim's close action is out of its reach there.
     */
    @Test
    fun a_screen_reader_closes_a_full_screen_sheet_from_the_sheet_and_it_says_how() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var dismissed = 0
        setContent {
            TestTheme(analytics = analytics) {
                SortSheet(fullScreen = true, coverStatusBar = true, onDismissRequest = { dismissed++ })
            }
        }
        untilShown()
        onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.Dismiss)).performSemanticsAction(SemanticsActions.Dismiss)
        assertEquals(1, dismissed)
        assertEquals(listOf("back"), analytics.events.filter { it.action == "dismiss" }.map { it.props["via"] })
    }

    /** Above a sheet that is not full screen the scrim stays in view, and the scrim's close action with it. */
    @Test
    fun only_a_full_screen_sheet_that_may_close_offers_a_dismiss_action_of_its_own() = runComposeUiTest {
        var fullScreen by mutableStateOf(false)
        var dismissible by mutableStateOf(true)
        setContent { TestTheme { SortSheet(fullScreen = fullScreen, dismissible = dismissible) } }
        untilShown()
        val dismissAction = SemanticsMatcher.keyIsDefined(SemanticsActions.Dismiss)
        onNode(dismissAction).assertDoesNotExist()
        fullScreen = true
        dismissible = false
        waitForIdle()
        onNode(dismissAction).assertDoesNotExist()
        dismissible = true
        waitForIdle()
        onNode(dismissAction).assertExists()
    }

    @Test
    fun a_keyboard_user_starts_on_the_first_control() = runComposeUiTest {
        setKeyboardContent { TestTheme { SortSheet() } }
        untilShown()
        onNodeWithTag(APPLY).assertIsFocused()
    }

    @Test
    fun opening_is_reported_once_each_time_it_opens() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var visible by mutableStateOf(true)
        setContent { TestTheme(analytics = analytics) { SortSheet(visible = visible) } }
        untilShown()
        waitForIdle()
        assertEquals(listOf("Sheet" to "open"), analytics.events.map { it.component to it.action })
        assertEquals(SHEET, analytics.events.single().testTag)

        visible = false
        waitForIdle()
        visible = true
        untilShown()
        waitForIdle()
        assertEquals(2, analytics.events.count { it.action == "open" })
    }

    @Test
    fun the_sheet_is_named_in_the_scope_it_is_called_in() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setContent { TestTheme(analytics = analytics) { TestScope("Files") { SortSheet() } } }
        untilShown()
        waitForIdle()
        onNodeWithTag("Files.$SHEET").assertExists()
        assertEquals("Files", analytics.events.single().screen)
    }

    /** The strip of scrim is a target for a tap, and a denser theme keeps all of it above a tall sheet. */
    @Test
    fun a_denser_theme_keeps_the_strip_above_a_tall_sheet() = runComposeUiTest {
        setContent { TestTheme(density = PantrixDensity.Compact) { SortSheet(rows = LONG_ROWS, touch = true) } }
        untilShown()
        waitForIdle()
        assertEquals(MARGIN.toFloat(), sheet().top - window().top)
    }

    /** A sheet opened from a dark part of a light screen is called inside that part's theme, and is dark. */
    @Test
    fun a_sheet_in_a_dark_part_of_a_light_screen_is_dark() = runComposeUiTest {
        setContent { TestTheme { PantrixTheme(darkTheme = true) { SortSheet() } } }
        untilShown()
        assertEquals(PantrixColors.Dark.textPrimary, inkOf(TITLE))
    }

    // What a sheet is on Android: a window of its own, along its edge of the screen, which back closes and whose
    // system bars show the icons that read on what lies under them.

    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun a_sheet_along_the_bottom_edge_meets_the_bottom_of_the_screen_across_its_width() = runComposeUiTest {
        setContent { TestTheme { NoteSheet() } }
        untilShown()
        val sheet = onNodeWithTag(NOTE_SHEET).getUnclippedBoundsInRoot()
        val window = onNode(isDialog()).getUnclippedBoundsInRoot()
        assertEquals(PHONE.width, sheet.right - sheet.left)
        assertEquals(window.bottom, sheet.bottom)
    }

    /** A phone's screen is narrower than a side sheet and its strip of scrim: the sheet takes what the strip leaves. */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun a_side_sheet_fills_a_phone_s_screen_but_for_the_strip_of_scrim_at_its_start() = runComposeUiTest {
        setContent { TestTheme { NoteSheet(edge = SheetEdge.End) } }
        untilShown()
        val sheet = onNodeWithTag(NOTE_SHEET).getUnclippedBoundsInRoot()
        val close = onNodeWithTag(NOTE_CLOSE).getUnclippedBoundsInRoot()
        assertEquals(PHONE_STRIP, sheet.left)
        assertEquals(PHONE.width, sheet.right)
        assertEquals(0.dp, sheet.top)
        assertTrue(close.left > PHONE_STRIP, "the close button stands on the sheet")
    }

    /** Where the screen is wider than the sheet and its strip, the sheet is the style's 400dp, beside the app. */
    @Test
    @Config(qualifiers = WIDE_QUALIFIERS)
    fun on_a_wide_screen_a_side_sheet_is_as_wide_as_its_style_says() = runComposeUiTest {
        setContent { TestTheme { NoteSheet(edge = SheetEdge.End) } }
        untilShown()
        val sheet = onNodeWithTag(NOTE_SHEET).getUnclippedBoundsInRoot()
        val window = onNode(isDialog()).getUnclippedBoundsInRoot()
        assertEquals(SIDE_SHEET_WIDTH, sheet.right - sheet.left)
        assertEquals(window.right, sheet.right)
    }

    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun back_asks_to_close_and_says_so() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var dismissed = 0
        setContent { TestTheme(analytics = analytics) { NoteSheet(onDismissRequest = { dismissed++ }) } }
        waitForIdle()
        runOnUiThread { (ShadowDialog.getLatestDialog() as ComponentDialog).onBackPressedDispatcher.onBackPressed() }
        waitForIdle()
        assertEquals(1, dismissed)
        assertEquals(listOf("back"), analytics.events.filter { it.action == "dismiss" }.map { it.props["via"] })
    }

    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun back_does_nothing_to_a_sheet_that_may_not_close() = runComposeUiTest {
        var dismissed = 0
        setContent { TestTheme { NoteSheet(dismissible = false, onDismissRequest = { dismissed++ }) } }
        untilShown()
        runOnUiThread { (ShadowDialog.getLatestDialog() as ComponentDialog).onBackPressedDispatcher.onBackPressed() }
        waitForIdle()
        assertEquals(0, dismissed)
        onNodeWithTag(NOTE_SHEET).assertExists()
    }

    /**
     * A sheet along the bottom edge reaches under the navigation bar, so the bar's icons stand on the sheet's own fill
     * and are chosen by it, whatever the app shows there: light ones on a dark sheet in a light app.
     */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun the_navigation_bar_shows_the_icons_that_read_on_a_dark_sheet_in_a_light_app() = runComposeUiTest {
        val shown = iconsOverAnApp(app = DARK_ICONS) { NoteSheet(colors = SheetColors(container = Color.Black)) }
        assertEquals(BarIcons(darkInStatusBar = true, darkInNavigationBar = false), shown)
    }

    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun the_navigation_bar_shows_the_icons_that_read_on_a_light_sheet_in_a_dark_app() = runComposeUiTest {
        val shown = iconsOverAnApp(app = LIGHT_ICONS) { NoteSheet(colors = SheetColors(container = Color.White)) }
        assertEquals(BarIcons(darkInStatusBar = false, darkInNavigationBar = true), shown)
    }

    /** In the middle of a wide screen's bottom edge it still lies under the navigation bar's handle. */
    @Test
    @Config(qualifiers = WIDE_QUALIFIERS)
    fun on_a_wide_screen_the_navigation_bar_still_shows_the_icons_that_read_on_the_sheet() = runComposeUiTest {
        val shown = iconsOverAnApp(app = DARK_ICONS) { NoteSheet(colors = SheetColors(container = Color.Black)) }
        assertEquals(BarIcons(darkInStatusBar = true, darkInNavigationBar = false), shown)
    }

    /**
     * A side sheet reaches the top and the bottom of its window. On a phone it is as wide as the screen but for its
     * strip of scrim, so the icons of both bars stand on it and are the ones that read on it.
     */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun across_a_phone_s_screen_both_bars_show_the_icons_that_read_on_a_side_sheet() = runComposeUiTest {
        val shown = iconsOverAnApp(app = DARK_ICONS) {
            NoteSheet(edge = SheetEdge.End, colors = SheetColors(container = Color.Black))
        }
        assertEquals(LIGHT_ICONS, shown)
    }

    /**
     * On a wide screen the app shows beside a side sheet: the status bar's icons at its start and the navigation
     * bar's handle in its middle stand on the scrim, and both bars go on showing what the app shows.
     */
    @Test
    @Config(qualifiers = WIDE_QUALIFIERS)
    fun beside_the_app_on_a_wide_screen_a_side_sheet_leaves_both_bars_the_icons_the_app_shows() = runComposeUiTest {
        val shown = iconsOverAnApp(app = DARK_ICONS) {
            NoteSheet(edge = SheetEdge.End, colors = SheetColors(container = Color.Black))
        }
        assertEquals(DARK_ICONS, shown)
    }

    /**
     * A sheet that fills the window lies under the status bar too, and says so to its window while it does: the bar's
     * icons are then the ones that read on the sheet. Robolectric's screen has no status bar for a sheet to lie under,
     * so this is a modal's content saying what it draws there.
     */
    @Test
    @Config(qualifiers = PHONE_QUALIFIERS)
    fun the_status_bar_shows_the_icons_that_read_on_what_the_content_draws_under_it() = runComposeUiTest {
        var under by mutableStateOf(Color.Unspecified)
        val shown = iconsOverAnApp(app = DARK_ICONS) { ModalThatDrawsUnderTheStatusBar(under) }
        assertEquals(DARK_ICONS, shown)

        under = Color.Black
        untilShown()
        assertEquals(BarIcons(darkInStatusBar = false, darkInNavigationBar = true), theSheetsWindow().icons())

        under = Color.White
        untilShown()
        assertEquals(DARK_ICONS, theSheetsWindow().icons())
    }

    /**
     * Shows [sheet] over an app whose window shows the icons [app] in its system bars, and gives the icons the sheet's
     * own window shows.
     */
    private fun ComposeUiTest.iconsOverAnApp(
        app: BarIcons,
        sheet: @Composable () -> Unit
    ): BarIcons {
        lateinit var view: View
        var open by mutableStateOf(false)
        setContent {
            view = LocalView.current
            TestTheme { if (open) sheet() }
        }
        runOnUiThread { (view.context as Activity).window.show(app) }
        open = true
        untilShown()
        return theSheetsWindow().icons()
    }

    private fun theSheetsWindow() = checkNotNull(ShadowDialog.getLatestDialog().window)
}

/**
 * The sheet under test: an Apply button and three options, then [rows] more rows in the sheet's own scroll area, or
 * with [lazyRows] above zero, all of them in a `LazyColumn` with the sheet's scrolling off.
 */
@Composable
private fun SortSheet(
    visible: Boolean = true,
    dismissible: Boolean = true,
    halfOpen: Boolean = false,
    fullScreen: Boolean = false,
    coverStatusBar: Boolean = false,
    overscrollMovesSheet: Boolean = true,
    touch: Boolean = false,
    rows: Int = 0,
    lazyRows: Int = 0,
    style: SheetStyle? = null,
    onDismissRequest: () -> Unit = {}
) {
    if (touch) {
        val inputModeManager = LocalInputModeManager.current
        SideEffect { inputModeManager.requestInputMode(InputMode.Touch) }
    }
    PantrixSheet(
        visible = visible,
        onDismissRequest = onDismissRequest,
        title = TITLE,
        dismissible = dismissible,
        halfOpen = halfOpen,
        fullScreen = fullScreen,
        coverStatusBar = coverStatusBar,
        overscrollMovesSheet = overscrollMovesSheet,
        scrollContent = lazyRows == 0,
        style = style,
        tagKey = "sort"
    ) {
        if (lazyRows > 0) {
            LazyColumn(Modifier.fillMaxWidth()) {
                item { PantrixButton(text = "Apply", onClick = {}, tagKey = "apply") }
                items(OPTIONS.size) { PantrixText(OPTIONS[it]) }
                items(lazyRows) { PantrixText("Row ${it + 1}") }
            }
        } else {
            PantrixButton(text = "Apply", onClick = {}, tagKey = "apply")
            OPTIONS.forEach { PantrixText(it) }
            repeat(rows) { PantrixText("Row ${it + 1}") }
        }
    }
}

/** A sheet with its own scroll area off whose content does not scroll either: two lines of text. */
@Composable
private fun PlainSheet(
    overscrollMovesSheet: Boolean,
    onDismissRequest: () -> Unit
) {
    PantrixSheet(
        visible = true,
        onDismissRequest = onDismissRequest,
        title = TITLE,
        overscrollMovesSheet = overscrollMovesSheet,
        scrollContent = false,
        tagKey = "sort"
    ) {
        Column(Modifier.fillMaxWidth()) {
            PantrixText(PLAIN_TEXT)
            PantrixText("It can be changed later.")
        }
    }
}

/** A drag in small steps that holds still before lifting, so that it is judged by how far it went and not how fast. */
internal fun TouchInjectionScope.slowDrag(by: Offset) {
    down(center)
    repeat(DRAG_STEPS) { moveBy(by / DRAG_STEPS.toFloat(), delayMillis = 30) }
    advanceEventTime(durationMillis = 500)
    up()
}

/**
 * [edge] of the node tagged [tag] on each frame of the next [millis] of test time, for as long as the node is there:
 * where a sheet is as it slides.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.edgesFrameByFrame(
    tag: String,
    millis: Long = 1_500,
    edge: (Rect) -> Float
): List<Float> {
    val edges = mutableListOf<Float>()
    var elapsed = 0L
    while (elapsed < millis) {
        advanceTimeByFrame()
        elapsed += FRAME_MILLIS
        onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().singleOrNull()?.let { edges += edge(it.boundsInRoot) }
    }
    return edges
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.sheetEdgesFrameByFrame(edge: (Rect) -> Float): List<Float> =
    edgesFrameByFrame(SHEET, edge = edge)

/**
 * The colour at a corner of the sheet's window, where only the scrim is drawn, on each of the next frames: how strong
 * the scrim is as it fades. It reads the one pixel, and stops once the fade is over, when the window has gone or the
 * strength has stayed the same for a few frames after it changed: a test cannot spare the time for more.
 */
@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.scrimFrameByFrame(): List<Color> {
    val strengths = mutableListOf<Color>()
    var frames = 0
    var settled = 0
    while (frames < FRAMES_OF_A_LONG_ENTER && settled < SETTLED_FRAMES) {
        advanceTimeByFrame()
        frames++
        // Before the window comes there is nothing to read, and once it has gone the fade is over.
        val shown = onAllNodes(isDialog()).fetchSemanticsNodes().isNotEmpty()
        if (!shown && strengths.isNotEmpty()) break
        if (shown) {
            val corner = onNode(isDialog()).captureToImage().toPixelMap(startX = 1, startY = 1, width = 1, height = 1)
            val changedBefore = strengths.distinct().size > 1
            settled = if (changedBefore && corner[0, 0] == strengths.last()) settled + 1 else 0
            strengths += corner[0, 0]
        }
    }
    return strengths
}

/** The window the sheet is shown in. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.window(): Rect = onNode(isDialog()).fetchSemanticsNode().boundsInRoot

/** The tagged sheet: the sheet itself, as it is drawn. The strip of scrim above it is no part of it. */
@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.sheet(): Rect = onNodeWithTag(SHEET).fetchSemanticsNode().boundsInRoot

/** The drag handle as it is drawn, within the tagged sheet, and null where there is none over the title. */
@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.handle(): IntRect? {
    val drawn = drawnAs(SHEET)
    // Where a handle stands: in the middle of the top of the sheet. The title's own letters are far from there.
    val place = IntRect(
        left = drawn.width / 2 - HANDLE_WIDTH,
        top = 0,
        right = drawn.width / 2 + HANDLE_WIDTH,
        bottom = HANDLE_ROW
    )
    return drawn.boundsOf(HANDLE_ON_WHITE, within = place)
}

/** Android's strip of scrim above a sheet along the bottom edge, in pixels. */
@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.margin(): Float = dp(MARGIN)

/** [value] dp in the test's pixels. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.dp(value: Int): Float = with(density) { value.dp.toPx() }

private const val TITLE = "Sort by"
private const val SHEET = "Sheet_sort"
private const val CLOSE = "SheetClose_sort"
private const val APPLY = "Button_apply"
private const val FIRST_OPTION = "Name"
private const val LONG_ROWS = 80
private const val LONG_LAZY_ROWS = 500
private const val SHORT_LAZY_ROWS = 2

/** The Apply button and the three options come before a lazy sheet's rows. */
private const val ITEMS_BEFORE_LAZY_ROWS = 4
private const val DRAG_STEPS = 20
private const val FRAME_MILLIS = 16L
private const val MIN_MOVING_FRAMES = 5

/** A theme whose slow duration alone is long, and one whose normal duration alone is: 400ms is 25 frames. */
private val SLOW_IS_LONG = PantrixMotion(fast = 30, normal = 30, slow = 400)
private val NORMAL_IS_LONG = PantrixMotion(fast = 30, normal = 400, slow = 30)
private const val LONG_FRAMES = 15
private const val SHORT_FRAMES = 4
private const val FRAMES_OF_A_LONG_ENTER = 40

/** A strength that has stayed the same this many frames is where a fade ended. */
private const val SETTLED_FRAMES = 6

/** With no duration at all a sheet and its scrim are there on the frame they appear, or on the one after it. */
private const val AT_ONCE_FRAMES = 2

/** Short of the 56dp that close a sheet at any speed, less what a touch moves before it is a drag. */
private const val SHORT_DRAG = 60f

/** High enough for its shadow to reach over the sheet's top edge on every renderer. */
private const val SHADOW_ELEVATION = 24
private const val PLAIN_TEXT = "It is kept with the file."
private val OPTIONS = listOf(FIRST_OPTION, "Date modified", "Size")

/**
 * Android's preset, in dp, and so in the test's pixels: the widest a sheet gets, the strip above it, and the handle
 * of 32 by 4 in a row of 10 + 4 + 10.
 */
private const val MAX_WIDTH = 640
private const val MARGIN = 48
private const val HANDLE_WIDTH = 32
private const val HANDLE_HEIGHT = 4
private const val HANDLE_ROOM = 10
private const val HANDLE_ROW = 24

/** Under the handle's row, and over the title of a sheet without a handle. */
private const val GAP_UNDER_HANDLE = 8
private const val PADDING = 16

/** A padding a caller gives the sheet with its modifier, in dp. */
private const val CALLERS_PADDING = 10

/** The theme's title size, in sp. */
private const val TITLE_SIZE_SP = 22f

/** The handle as it is drawn on the light theme's white surface: the secondary text's colour at 40%. */
private val HANDLE_ON_WHITE = LIGHT_THEME.textSecondary.copy(alpha = 0.4f).compositeOver(Color.White)

@Composable
private fun NoteSheet(
    edge: SheetEdge = SheetEdge.Bottom,
    dismissible: Boolean = true,
    colors: SheetColors? = null,
    onDismissRequest: () -> Unit = {}
) {
    PantrixSheet(
        visible = true,
        onDismissRequest = onDismissRequest,
        title = "Add a note",
        edge = edge,
        dismissible = dismissible,
        colors = colors,
        tagKey = "note"
    ) {
        PantrixText(text = "It is kept with the file.")
    }
}

/** A modal whose content tells its window that it draws [under] under the status bar, as a sheet there does. */
@Composable
private fun ModalThatDrawsUnderTheStatusBar(under: Color) {
    ModalHost(
        visible = true,
        onDismissRequest = {},
        scrimColor = PantrixTheme.colors.scrim,
        placement = ModalPlacement.BottomUnderStatusBar,
        margin = PaddingValues(0.dp),
        dismissOnScrimClick = true,
        dismissOnBack = true,
        paneTitle = null
    ) {
        val grounds = LocalModalBarGrounds.current
        SideEffect { grounds?.statusBar = under }
        Box(Modifier.size(48.dp))
    }
}

private const val NOTE_SHEET = "Sheet_note"
private const val NOTE_CLOSE = "SheetClose_note"

/** Android's strip of scrim beside a sheet, which is its touch target. */
private val PHONE_STRIP: Dp = 48.dp

/** How wide Android's side sheet is where the screen has the room. */
private val SIDE_SHEET_WIDTH: Dp = 400.dp

/** A phone's screen, at a pixel to a dp. */
private val PHONE = DpSize(400.dp, 800.dp)

/** A screen wider than twice a side sheet: an unfolded phone, or a tablet. */
private const val WIDE_QUALIFIERS = "w900dp-h800dp-mdpi"
