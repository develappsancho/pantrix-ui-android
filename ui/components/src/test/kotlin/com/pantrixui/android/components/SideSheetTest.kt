package com.pantrixui.android.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.sheet.PantrixSheet
import com.pantrixui.android.components.overlay.sheet.SheetEdge
import com.pantrixui.android.components.overlay.sheet.SheetStyle
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A sheet along the end edge: a side sheet. It is as tall as the window and as wide as the style says, it has a
 * button to close it where a sheet along the bottom edge has a handle, and a drag towards its edge closes it. What
 * the two kinds share is held by [SheetTest].
 *
 * The test window is 1024dp wide, at a pixel to a dp.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SideSheetTest {
    @Test
    fun it_lies_along_the_end_edge_as_tall_as_the_window() = runComposeUiTest {
        setContent { TestTheme { DetailsSheet() } }
        untilShown()
        assertEquals(window().right, sheet().right)
        assertEquals(window().top, sheet().top)
        assertEquals(window().bottom, sheet().bottom)
    }

    @Test
    fun it_is_as_wide_as_the_style_says() = runComposeUiTest {
        setContent { TestTheme { DetailsSheet() } }
        untilShown()
        assertEquals(dp(SIDE_WIDTH), sheet().width)
        assertEquals(window().right, sheet().right)
    }

    @Test
    fun the_call_s_own_style_goes_over_the_theme_s() = runComposeUiTest {
        setContent { TestTheme { DetailsSheet(style = SheetStyle(sideWidth = 320.dp)) } }
        untilShown()
        assertEquals(dp(320), sheet().width)
    }

    /**
     * In a window too narrow for the sheet's width, the sheet leaves a strip of scrim at its start: Android's touch
     * target, 48dp, for a tap that closes the sheet.
     */
    @Test
    fun a_sheet_wider_than_its_window_leaves_a_touch_target_of_scrim_at_its_start() = runComposeUiTest {
        val strip = 48
        var dismissed = 0
        setContent {
            TestTheme {
                DetailsSheet(style = SheetStyle(sideWidth = 2_000.dp), onDismissRequest = { dismissed++ })
            }
        }
        untilShown()
        val before = dismissed
        assertEquals(window().right, sheet().right)
        assertEquals(window().left + strip, sheet().left)
        onNode(isDialog()).performTouchInput { click(Offset(strip / 2f, centerY)) }
        assertEquals(before + 1, dismissed)
    }

    /**
     * The tagged sheet is the sheet as it is drawn. The strip of scrim at its start is no part of it: a press at its
     * very start is a press on the sheet, and closes nothing.
     */
    @Test
    fun the_tagged_sheet_is_the_sheet_itself() = runComposeUiTest {
        var dismissed = 0
        setContent {
            TestTheme { DetailsSheet(style = SheetStyle(sideWidth = 2_000.dp), onDismissRequest = { dismissed++ }) }
        }
        untilShown()
        waitForIdle()
        val drawn = drawnAs(SHEET)
        assertEquals(IntRect(0, 0, drawn.width, drawn.height), drawn.boundsOf(LIGHT_THEME.surface))
        onNodeWithTag(SHEET).performTouchInput { click(Offset(1f, centerY)) }
        assertEquals(0, dismissed)
    }

    @Test
    fun in_a_right_to_left_layout_it_lies_along_the_left_edge() = runComposeUiTest {
        setContent { TestTheme(locale = PantrixLocale.Arabic) { DetailsSheet() } }
        untilShown()
        assertEquals(window().left, sheet().left)
        assertEquals(dp(SIDE_WIDTH), sheet().width)
    }

    /** The corners at the window's edge are square, and the two that face the app are round. */
    @Test
    fun only_the_corners_that_face_the_app_are_round() = runComposeUiTest {
        setContent { TestTheme { DetailsSheet() } }
        untilShown()
        val drawn = drawnAs(SHEET)
        assertTrue(!drawn[0, 0].isCloseTo(LIGHT_THEME.surface), "the top start corner is round")
        assertTrue(!drawn[0, drawn.height - 1].isCloseTo(LIGHT_THEME.surface), "the bottom start one is")
        assertClose(LIGHT_THEME.surface, drawn[drawn.width - 1, 0], "the top end corner")
        assertClose(LIGHT_THEME.surface, drawn[drawn.width - 1, drawn.height - 1], "the bottom end corner")
    }

    /**
     * No handle: the title stands at the sheet's padding from the start and from the top, and the close icon ends at
     * the same padding from the end, on the title's line, the padding again after the title. The room around the icon
     * inside its button, the button's own and its touch target's, takes no room in the header and moves nothing. The
     * button is still a medium one, as large as it is drawn.
     */
    @Test
    fun the_title_and_the_close_icon_stand_at_the_sheet_s_padding() = runComposeUiTest {
        setContent { TestTheme { DetailsSheet() } }
        untilShown()
        val sheet = sheet()
        val title = onNodeWithText(TITLE).fetchSemanticsNode().boundsInRoot
        val close = onNodeWithTag(CLOSE).fetchSemanticsNode().boundsInRoot
        assertEquals(dp(PADDING), title.left - sheet.left, HALF_A_PIXEL, "the title")
        assertEquals(dp(PADDING), title.top - sheet.top, HALF_A_PIXEL, "its top")
        // The icon is 24dp, in the middle of its button: it ends at the padding, its middle 12dp further in.
        val iconsMiddle = dp(PADDING) + dp(CLOSE_ICON) / 2
        assertEquals(iconsMiddle, sheet.right - close.center.x, HALF_A_PIXEL, "the icon")
        assertEquals(title.center.y, close.center.y, HALF_A_PIXEL, "the icon's line")
        val iconsStart = close.center.x - dp(CLOSE_ICON) / 2
        assertEquals(dp(PADDING), iconsStart - title.right, HALF_A_PIXEL, "after the title")
        assertEquals(dp(CLOSE_BUTTON), close.width, "the button")
        // What hangs over the padding stays on the sheet.
        assertTrue(close.right <= sheet.right && close.top >= sheet.top, "$close is not on $sheet")
    }

    /** In a right-to-left layout the header is its own mirror: the title from the right, the icon from the left. */
    @Test
    fun in_a_right_to_left_layout_the_title_and_the_close_icon_change_sides() = runComposeUiTest {
        setContent { TestTheme(locale = PantrixLocale.Arabic) { DetailsSheet() } }
        untilShown()
        val sheet = sheet()
        val title = onNodeWithText(TITLE).fetchSemanticsNode().boundsInRoot
        val close = onNodeWithTag(CLOSE).fetchSemanticsNode().boundsInRoot
        assertEquals(dp(PADDING), sheet.right - title.right, HALF_A_PIXEL, "the title")
        assertEquals(dp(PADDING) + dp(CLOSE_ICON) / 2, close.center.x - sheet.left, HALF_A_PIXEL, "the icon")
        assertEquals(title.center.y, close.center.y, HALF_A_PIXEL, "the icon's line")
        assertEquals(dp(PADDING), title.left - (close.center.x + dp(CLOSE_ICON) / 2), HALF_A_PIXEL, "between them")
    }

    @Test
    fun the_title_is_the_sheet_s_heading() = runComposeUiTest {
        setContent { TestTheme { DetailsSheet() } }
        untilShown()
        onNodeWithText(TITLE).assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
    }

    @Test
    fun the_close_button_asks_to_close_and_says_how() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var dismissed = 0
        setContent { TestTheme(analytics = analytics) { DetailsSheet(onDismissRequest = { dismissed++ }) } }
        untilShown()
        onNodeWithTag(CLOSE).assert(hasContentDescription("Close")).performClick()
        assertEquals(1, dismissed)
        val dismissals = analytics.events.filter { it.component == "Sheet" && it.action == "dismiss" }
        assertEquals(listOf("close"), dismissals.map { it.props["via"] })
        assertEquals(SHEET, dismissals.single().testTag)
        // The button is the sheet's own: its press is reported under the name the sheet gives it.
        assertEquals(listOf(CLOSE), analytics.eventsOf("IconButton").map { it.testTag })
    }

    /**
     * The button takes its icon's room in the header and no more, and is still as large as it is drawn: a press near
     * its edge, on the part that hangs over the padding, presses it.
     */
    @Test
    fun a_press_near_the_close_button_s_edge_still_presses_it() = runComposeUiTest {
        var dismissed = 0
        setContent { TestTheme { DetailsSheet(onDismissRequest = { dismissed++ }) } }
        untilShown()
        onNodeWithTag(CLOSE).performTouchInput { click(Offset(width - 2f, centerY)) }
        assertEquals(1, dismissed)
        onNodeWithTag(CLOSE).performTouchInput { click(Offset(centerX, 2f)) }
        assertEquals(2, dismissed)
    }

    @Test
    fun the_close_button_is_named_in_the_theme_s_language() = runComposeUiTest {
        setContent { TestTheme(locale = PantrixLocale.Turkish) { DetailsSheet() } }
        untilShown()
        onNodeWithTag(CLOSE).assert(hasContentDescription("Kapat"))
    }

    @Test
    fun a_sheet_that_is_not_dismissible_has_no_close_button_and_ignores_a_drag_the_scrim_and_escape() =
        runComposeUiTest {
            var dismissed = 0
            setContent { TestTheme { DetailsSheet(dismissible = false, onDismissRequest = { dismissed++ }) } }
            untilShown()
            onNodeWithTag(CLOSE).assertDoesNotExist()
            val before = sheet()
            onNodeWithText(TITLE).performTouchInput { slowDrag(Offset(300f, 0f)) }
            onNode(isDialog()).performTouchInput { click(Offset(1f, 1f)) }
            onNodeWithTag(APPLY).performKeyInput { pressKey(Key.Escape) }
            waitForIdle()
            assertEquals(0, dismissed)
            assertEquals(before, sheet())
        }

    /** The sheet is a wide panel, and a drag across it is rarely meant to close it: half its width, as a drawer. */
    @Test
    fun a_drag_past_half_its_width_towards_the_edge_asks_to_close_and_says_how() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var dismissed = 0
        setContent { TestTheme(analytics = analytics) { DetailsSheet(onDismissRequest = { dismissed++ }) } }
        untilShown()
        onNodeWithText(TITLE).performTouchInput { slowDrag(Offset(SIDE_WIDTH / 2 + 20f, 0f)) }
        waitForIdle()
        assertEquals(1, dismissed)
        assertEquals(listOf("drag"), analytics.events.filter { it.action == "dismiss" }.map { it.props["via"] })
    }

    @Test
    fun a_drag_short_of_half_its_width_moves_it_and_it_settles_back() = runComposeUiTest {
        var dismissed = 0
        setContent { TestTheme { DetailsSheet(onDismissRequest = { dismissed++ }) } }
        untilShown()
        val before = sheet()
        onNodeWithText(TITLE).performTouchInput {
            down(center)
            // Slowly, in small steps, so that lifting is not a fling.
            repeat(times = 8) { moveBy(Offset(20f, 0f), delayMillis = 100) }
        }
        waitForIdle()
        assertTrue(sheet().left > before.left, "the sheet follows the finger: ${sheet().left} > ${before.left}")
        onNodeWithText(TITLE).performTouchInput { up() }
        waitForIdle()
        assertEquals(0, dismissed)
        assertEquals(before, sheet())
    }

    /** As a sheet along the bottom edge does: every move of a finger that moves in whole pixels is taken. */
    @Test
    fun it_follows_a_finger_that_moves_in_whole_pixels_all_the_way() = runComposeUiTest {
        setContent { TestTheme { DetailsSheet() } }
        untilShown()
        val before = sheet().left
        var slop = 0f
        onNodeWithText(TITLE).performTouchInput {
            slop = viewConfiguration.touchSlop
            down(center)
            repeat(times = 10) { moveBy(Offset(10f, 0f), delayMillis = 30) }
        }
        waitForIdle()
        assertEquals(100f - slop, sheet().left - before, absoluteTolerance = 1f)
    }

    /**
     * Short of half the sheet's width, and fast: 150 pixels in a tenth of a second, where 400 a second close it. The
     * flick is long enough for its speed to be told.
     */
    @Test
    fun a_quick_flick_towards_the_edge_asks_to_close() = runComposeUiTest {
        var dismissed = 0
        setContent { TestTheme { DetailsSheet(onDismissRequest = { dismissed++ }) } }
        untilShown()
        onNodeWithText(TITLE).performTouchInput {
            swipe(start = center, end = center + Offset(150f, 0f), durationMillis = 100)
        }
        waitForIdle()
        assertEquals(1, dismissed)
    }

    /**
     * 400dp a second, and a pixel is a dp here: more than three times what closes a sheet along the bottom edge, so
     * the slower of these two tells the two speeds apart. Both drags end short of half the sheet's width.
     */
    @Test
    fun a_drag_short_of_half_its_width_closes_only_when_it_is_let_go_faster_than_the_closing_speed() =
        runComposeUiTest {
            var dismissed = 0
            setContent { TestTheme { DetailsSheet(onDismissRequest = { dismissed++ }) } }
            untilShown()
            onNodeWithText(TITLE).performTouchInput {
                swipe(start = center, end = center + Offset(SHORT_DRAG, 0f), durationMillis = 750)
            }
            waitForIdle()
            assertEquals(0, dismissed, "let go at 200 pixels a second")
            onNodeWithText(TITLE).performTouchInput {
                swipe(start = center, end = center + Offset(SHORT_DRAG, 0f), durationMillis = 150)
            }
            waitForIdle()
            assertEquals(1, dismissed, "let go at 1000 pixels a second")
        }

    @Test
    fun a_drag_away_from_the_edge_leaves_it_where_it_is() = runComposeUiTest {
        var dismissed = 0
        setContent { TestTheme { DetailsSheet(onDismissRequest = { dismissed++ }) } }
        untilShown()
        val before = sheet()
        onNodeWithText(TITLE).performTouchInput { slowDrag(Offset(-300f, 0f)) }
        waitForIdle()
        assertEquals(0, dismissed)
        assertEquals(before, sheet())
    }

    /** Towards the edge is to the left there, and a drag to the right is a drag away from it. */
    @Test
    fun in_a_right_to_left_layout_a_drag_to_the_left_closes_it() = runComposeUiTest {
        var dismissed = 0
        setContent { TestTheme(locale = PantrixLocale.Arabic) { DetailsSheet(onDismissRequest = { dismissed++ }) } }
        untilShown()
        val before = sheet()
        onNodeWithText(TITLE).performTouchInput { slowDrag(Offset(300f, 0f)) }
        waitForIdle()
        assertEquals(0, dismissed)
        assertEquals(before, sheet())

        // Held under the finger half way there, it has moved to the left with it.
        onNodeWithText(TITLE).performTouchInput {
            down(center)
            repeat(times = 8) { moveBy(Offset(-10f, 0f), delayMillis = 100) }
        }
        waitForIdle()
        assertTrue(sheet().left < before.left, "the sheet follows the finger: ${sheet().left} < ${before.left}")
        onNodeWithText(TITLE).performTouchInput { up() }
        waitForIdle()
        assertEquals(before, sheet())

        onNodeWithText(TITLE).performTouchInput { slowDrag(Offset(-(SIDE_WIDTH / 2 + 20f), 0f)) }
        waitForIdle()
        assertEquals(1, dismissed)
    }

    /** A flick counts the same way round: to the left it is towards the edge, to the right away from it. */
    @Test
    fun in_a_right_to_left_layout_a_quick_flick_to_the_left_asks_to_close() = runComposeUiTest {
        var dismissed = 0
        setContent { TestTheme(locale = PantrixLocale.Arabic) { DetailsSheet(onDismissRequest = { dismissed++ }) } }
        untilShown()
        onNodeWithText(TITLE).performTouchInput {
            swipe(start = center, end = center + Offset(SHORT_DRAG, 0f), durationMillis = 150)
        }
        waitForIdle()
        assertEquals(0, dismissed, "a flick to the right")
        onNodeWithText(TITLE).performTouchInput {
            swipe(start = center, end = center - Offset(SHORT_DRAG, 0f), durationMillis = 150)
        }
        waitForIdle()
        assertEquals(1, dismissed, "a flick to the left")
    }

    /** What belongs to a sheet along the bottom edge changes nothing here: the side sheet has the one stop. */
    @Test
    fun half_open_full_screen_and_the_status_bar_change_nothing_along_the_end_edge() = runComposeUiTest {
        var plain by mutableStateOf(true)
        setContent { TestTheme { DetailsSheet(rows = LONG_ROWS, touch = true, plain = plain) } }
        untilShown()
        waitForIdle()
        val before = sheet()
        plain = false
        waitForIdle()
        assertEquals(before, sheet())
        onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.Expand)).assertDoesNotExist()
        onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse)).assertDoesNotExist()
        onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.Dismiss)).assertDoesNotExist()
    }

    /**
     * A side sheet wider than half its window is what a half-open stop would take hold of. It has none: asked for
     * everything a sheet along the bottom edge can be, it still opens all the way.
     */
    @Test
    fun a_side_sheet_as_wide_as_its_window_still_opens_all_the_way() = runComposeUiTest {
        setContent {
            TestTheme {
                DetailsSheet(rows = LONG_ROWS, touch = true, plain = false, style = SheetStyle(sideWidth = 2_000.dp))
            }
        }
        untilShown()
        waitForIdle()
        assertEquals(window().left + STRIP, sheet().left)
        assertEquals(window().right, sheet().right)
    }

    /** Whether content past its top moves the sheet is asked of the bottom edge: a side sheet is always dragged. */
    @Test
    fun a_side_sheet_is_dragged_whatever_is_asked_about_overscroll() = runComposeUiTest {
        var dismissed = 0
        setContent { TestTheme { DetailsSheet(overscrollMovesSheet = false, onDismissRequest = { dismissed++ }) } }
        untilShown()
        onNodeWithTag(APPLY).performTouchInput { slowDrag(Offset(SIDE_WIDTH / 2 + 20f, 0f)) }
        waitForIdle()
        assertEquals(1, dismissed)
    }

    @Test
    fun it_slides_in_from_the_end_edge_and_back_to_it_over_several_frames() = runComposeUiTest {
        var visible by mutableStateOf(false)
        setContent { TestTheme(motion = PantrixMotion()) { DetailsSheet(visible = visible, touch = true) } }
        untilShown()
        waitForIdle()
        mainClock.autoAdvance = false
        visible = true
        untilShown()
        val entering = edgesFrameByFrame(SHEET) { it.left }
        assertTrue(entering.distinct().size >= MIN_MOVING_FRAMES, "the sheet slides in over several frames: $entering")
        assertEquals(entering.min(), entering.last(), "and rests at the place nearest the start it reached: $entering")
        assertEquals(entering.max(), entering.first(), "having come from the end: $entering")
        visible = false
        val leaving = edgesFrameByFrame(SHEET) { it.left }
        assertTrue(leaving.distinct().size >= MIN_MOVING_FRAMES, "the sheet slides out over several frames: $leaving")
        assertEquals(leaving.max(), leaving.last(), "towards the end: $leaving")
        assertTrue(onAllNodes(hasTestTag(SHEET)).fetchSemanticsNodes().isEmpty(), "and has left")
    }

    /** As a sheet along the bottom edge: in over the theme's slow duration, out over its normal one. */
    @Test
    fun it_enters_over_the_slow_duration_and_leaves_over_the_normal_one() = runComposeUiTest {
        var visible by mutableStateOf(false)
        val slowIsLong = PantrixMotion(fast = 30, normal = 30, slow = 400)
        setContent { TestTheme(motion = slowIsLong) { DetailsSheet(visible = visible, touch = true) } }
        untilShown()
        waitForIdle()
        mainClock.autoAdvance = false
        visible = true
        untilShown()
        val enter = edgesFrameByFrame(SHEET) { it.left }.distinct().size
        visible = false
        val leave = edgesFrameByFrame(SHEET) { it.left }.distinct().size
        assertTrue(enter >= LONG_FRAMES, "the enter took $enter frames of a long slow duration")
        assertTrue(leave <= SHORT_FRAMES, "the leave took $leave frames of a short normal duration")
    }

    @Test
    fun a_long_content_scrolls_under_the_title_and_the_close_button() = runComposeUiTest {
        setContent { TestTheme { DetailsSheet(rows = LONG_ROWS) } }
        untilShown()
        onNodeWithText("Row $LONG_ROWS").assertIsNotDisplayed()
        onNodeWithText("Row $LONG_ROWS").performScrollTo()
        onNodeWithText("Row $LONG_ROWS").assertIsDisplayed()
        onNodeWithText(TITLE).assertIsDisplayed()
        onNodeWithTag(CLOSE).assertIsDisplayed()
        assertEquals(window().bottom, sheet().bottom)
    }

    @Test
    fun with_scroll_content_off_a_lazy_column_gets_the_height_under_the_title() = runComposeUiTest {
        setContent { TestTheme { DetailsSheet(lazyRows = LONG_LAZY_ROWS) } }
        untilShown()
        onNodeWithText("Row $LONG_LAZY_ROWS").assertDoesNotExist()
        val list = onNode(hasScrollToIndexAction()).fetchSemanticsNode().boundsInRoot
        assertEquals(window().bottom, list.bottom)
        assertTrue(list.top >= onNodeWithText(TITLE).fetchSemanticsNode().boundsInRoot.bottom, "the list is at $list")
        onNode(hasScrollToIndexAction()).performScrollToIndex(LONG_LAZY_ROWS)
        onNodeWithText("Row $LONG_LAZY_ROWS").assertIsDisplayed()
    }

    /**
     * The first control is the one nearest where reading starts: the first of what the sheet holds, and not the close
     * button at the far end of the title's line.
     */
    @Test
    fun a_keyboard_user_starts_on_the_first_control_of_what_the_sheet_holds() = runComposeUiTest {
        setKeyboardContent { TestTheme { DetailsSheet() } }
        untilShown()
        onNodeWithTag(APPLY).assertIsFocused()
    }

    @Test
    fun the_scrim_and_escape_ask_to_close_and_say_how() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var dismissed = 0
        setKeyboardContent { TestTheme(analytics = analytics) { DetailsSheet(onDismissRequest = { dismissed++ }) } }
        untilShown()
        onNode(isDialog()).performTouchInput { click(Offset(1f, 1f)) }
        onNodeWithTag(APPLY).performKeyInput { pressKey(Key.Escape) }
        assertEquals(2, dismissed)
        assertEquals(
            listOf("scrim", "back"),
            analytics.events.filter { it.action == "dismiss" }.map { it.props["via"] }
        )
    }

    /** The tagged sheet: the sheet itself, as it is drawn. The strip of scrim at its start is no part of it. */
    private fun ComposeUiTest.sheet(): Rect = onNodeWithTag(SHEET).fetchSemanticsNode().boundsInRoot
}

/**
 * The side sheet under test: an Apply button, then [rows] more rows in the sheet's own scroll area, or with [lazyRows]
 * above zero, all of them in a `LazyColumn` with the sheet's scrolling off. Not [plain], it is asked for everything a
 * sheet along the bottom edge can be.
 */
@Composable
private fun DetailsSheet(
    visible: Boolean = true,
    dismissible: Boolean = true,
    touch: Boolean = false,
    plain: Boolean = true,
    overscrollMovesSheet: Boolean = true,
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
        edge = SheetEdge.End,
        dismissible = dismissible,
        halfOpen = !plain,
        fullScreen = !plain,
        coverStatusBar = !plain,
        overscrollMovesSheet = overscrollMovesSheet,
        scrollContent = lazyRows == 0,
        style = style,
        tagKey = "details"
    ) {
        if (lazyRows > 0) {
            LazyColumn(Modifier.fillMaxWidth()) {
                item { PantrixButton(text = "Apply", onClick = {}, tagKey = "apply") }
                items(lazyRows) { PantrixText("Row ${it + 1}") }
            }
        } else {
            PantrixButton(text = "Apply", onClick = {}, tagKey = "apply")
            repeat(rows) { PantrixText("Row ${it + 1}") }
        }
    }
}

private const val TITLE = "Details"
private const val SHEET = "Sheet_details"
private const val CLOSE = "SheetClose_details"
private const val APPLY = "Button_apply"
private const val LONG_ROWS = 80
private const val LONG_LAZY_ROWS = 500
private const val MIN_MOVING_FRAMES = 5
private const val LONG_FRAMES = 15
private const val SHORT_FRAMES = 4

/** The preset, in dp, and so in the test's pixels: how wide a side sheet is. */
private const val SIDE_WIDTH = 400

/** Android's strip of scrim at the start of a side sheet as wide as its window. */
private const val STRIP = 48

/** Short of half the sheet's width, less what a touch moves before it is a drag. */
private const val SHORT_DRAG = 150f

/** The sheet's own padding: around the title, and between the close icon and the end. */
private const val PADDING = 16

/** A medium icon button, which the close button is, and its icon. */
private const val CLOSE_BUTTON = 40
private const val CLOSE_ICON = 24

/** Where a middle falls between two pixels, it is half a pixel from either. */
private const val HALF_A_PIXEL = 0.5f
