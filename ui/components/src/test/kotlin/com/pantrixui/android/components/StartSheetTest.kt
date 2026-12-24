package com.pantrixui.android.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.sheet.PantrixSheet
import com.pantrixui.android.components.overlay.sheet.SheetEdge
import com.pantrixui.android.components.overlay.sheet.SheetStyle
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A sheet along the start edge: an app's menu in a narrow window. It is the end edge's sheet the other way round: as
 * tall as the window and as wide as the style says, square where it meets its edge, with a strip of scrim kept on the
 * side away from it, and closed by a drag towards it. What the side sheets share is held by [SideSheetTest].
 *
 * The test window is 1024dp wide, at a pixel to a dp.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class StartSheetTest {
    @Test
    fun it_lies_along_the_start_edge_as_tall_as_the_window() = runComposeUiTest {
        setContent { TestTheme { MenuSheet() } }
        untilShown()
        assertEquals(window().left, sheet().left)
        assertEquals(window().top, sheet().top)
        assertEquals(window().bottom, sheet().bottom)
        assertEquals(dp(SIDE_WIDTH), sheet().width)
    }

    @Test
    fun in_a_right_to_left_layout_it_lies_along_the_right_edge() = runComposeUiTest {
        setContent { TestTheme(locale = PantrixLocale.Arabic) { MenuSheet() } }
        untilShown()
        assertEquals(window().right, sheet().right)
        assertEquals(dp(SIDE_WIDTH), sheet().width)
    }

    /** The corners at the window's edge are square, and the two that face the app are round. */
    @Test
    fun only_the_corners_that_face_the_app_are_round() = runComposeUiTest {
        setContent { TestTheme { MenuSheet() } }
        untilShown()
        val drawn = drawnAs(SHEET)
        assertClose(LIGHT_THEME.surface, drawn[0, 0], "the top start corner")
        assertClose(LIGHT_THEME.surface, drawn[0, drawn.height - 1], "the bottom start corner")
        assertTrue(!drawn[drawn.width - 1, 0].isCloseTo(LIGHT_THEME.surface), "the top end corner is round")
        assertTrue(!drawn[drawn.width - 1, drawn.height - 1].isCloseTo(LIGHT_THEME.surface), "the bottom end one is")
    }

    /** Too wide for its window, it keeps a strip of scrim at its end, where a press closes it. */
    @Test
    fun a_sheet_wider_than_its_window_leaves_a_strip_of_scrim_at_its_end() = runComposeUiTest {
        var dismissed = 0
        setContent {
            TestTheme { MenuSheet(style = SheetStyle(sideWidth = 2_000.dp), onDismissRequest = { dismissed++ }) }
        }
        untilShown()
        val strip = window().right - sheet().right
        assertEquals(window().left, sheet().left)
        assertTrue(strip > 0f, "a strip of scrim at the end: $strip")
        onNode(isDialog()).performTouchInput { click(Offset(right - strip / 2f, centerY)) }
        assertEquals(1, dismissed)
    }

    @Test
    fun a_drag_past_half_its_width_towards_its_edge_asks_to_close() = runComposeUiTest {
        var dismissed = 0
        setContent { TestTheme { MenuSheet(onDismissRequest = { dismissed++ }) } }
        untilShown()
        val before = sheet()
        // Away from its edge, to the right, it stays where it is.
        onNodeWithText(TITLE).performTouchInput { slowDrag(Offset(300f, 0f)) }
        waitForIdle()
        assertEquals(0, dismissed)
        assertEquals(before, sheet())

        // Held under the finger part of the way, it has moved to the left with it, and settles back when let go.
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

    /** Towards its edge is to the right there. */
    @Test
    fun in_a_right_to_left_layout_a_drag_to_the_right_closes_it() = runComposeUiTest {
        var dismissed = 0
        setContent { TestTheme(locale = PantrixLocale.Arabic) { MenuSheet(onDismissRequest = { dismissed++ }) } }
        untilShown()
        onNodeWithText(TITLE).performTouchInput { slowDrag(Offset(-300f, 0f)) }
        waitForIdle()
        assertEquals(0, dismissed)
        onNodeWithText(TITLE).performTouchInput { slowDrag(Offset(SIDE_WIDTH / 2 + 20f, 0f)) }
        waitForIdle()
        assertEquals(1, dismissed)
    }

    /** It comes in from its edge: on the way, it starts left of where it rests, and ends there. */
    @Test
    fun it_slides_in_from_the_start_edge() = runComposeUiTest {
        var visible by mutableStateOf(false)
        mainClock.autoAdvance = false
        setContent { TestTheme { MenuSheet(visible = visible) } }
        untilShown()
        visible = true
        untilShown()
        val lefts = edgesFrameByFrame(SHEET) { it.left }
        assertTrue(lefts.size > 2, "it moves over several frames: $lefts")
        assertTrue(lefts.first() < 0f, "it starts past the start edge: ${lefts.first()}")
        assertEquals(0f, lefts.last())
        assertEquals(lefts, lefts.sorted(), "it moves one way only")
    }

    @Test
    fun the_close_button_closes_it() = runComposeUiTest {
        var dismissed = 0
        setContent { TestTheme { MenuSheet(onDismissRequest = { dismissed++ }) } }
        untilShown()
        onNodeWithTag(CLOSE).performClick()
        assertEquals(1, dismissed)
    }

    private fun ComposeUiTest.sheet(): Rect = onNodeWithTag(SHEET).fetchSemanticsNode().boundsInRoot
}

@Composable
private fun MenuSheet(
    visible: Boolean = true,
    style: SheetStyle? = null,
    onDismissRequest: () -> Unit = {}
) {
    PantrixSheet(
        visible = visible,
        onDismissRequest = onDismissRequest,
        title = TITLE,
        edge = SheetEdge.Start,
        style = style,
        tagKey = "menu"
    ) {
        PantrixText("Installation")
        PantrixText("Theming")
    }
}

private const val TITLE = "Docs"
private const val SHEET = "Sheet_menu"
private const val CLOSE = "SheetClose_menu"

/** Every platform's preset, in dp, and so in the test's pixels: how wide a side sheet is. */
private const val SIDE_WIDTH = 400
