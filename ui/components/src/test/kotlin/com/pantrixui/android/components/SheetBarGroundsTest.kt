package com.pantrixui.android.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.modal.LocalModalBarGrounds
import com.pantrixui.android.components.overlay.modal.ModalBarGrounds
import com.pantrixui.android.components.overlay.sheet.PantrixSheet
import com.pantrixui.android.components.overlay.sheet.SheetColors
import com.pantrixui.android.components.overlay.sheet.SheetEdge
import com.pantrixui.android.components.overlay.sheet.SheetStyle
import com.pantrixui.android.components.overlay.sheet.SheetWidths
import com.pantrixui.android.components.overlay.sheet.coverTheNavigationHandle
import com.pantrixui.android.components.overlay.sheet.spanTheStatusBar
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * What a sheet tells its window that it draws under the system bars. Android chooses a bar's icons by it, so the sheet
 * says it only for a bar whose icons stand on the sheet: the status bar's are at its two ends, the navigation bar's
 * handle is in its middle.
 *
 * A test scene has no status bar, so a sheet along the bottom edge never lies under one here; a side sheet reaches the
 * top of its window and shows the rule for both bars. The test window is 1024dp wide, at a pixel to a dp.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SheetBarGroundsTest {
    @Test
    fun a_sheet_as_wide_as_its_window_stands_under_both_ends_of_the_status_bar() {
        assertTrue(SheetWidths(sheet = WINDOW, window = WINDOW).spanTheStatusBar(strip = STRIP))
    }

    @Test
    fun the_strip_of_scrim_a_sheet_keeps_clear_does_not_count_against_it() {
        assertTrue(SheetWidths(sheet = WINDOW - STRIP, window = WINDOW).spanTheStatusBar(strip = STRIP))
        assertFalse(SheetWidths(sheet = WINDOW - STRIP - 1, window = WINDOW).spanTheStatusBar(strip = STRIP))
    }

    @Test
    fun a_sheet_that_has_not_been_placed_stands_under_no_bar() {
        assertFalse(SheetWidths.Unknown.spanTheStatusBar(strip = STRIP))
        assertFalse(SheetWidths.Unknown.coverTheNavigationHandle(handleReach = 0))
    }

    @Test
    fun a_side_sheet_covers_the_navigation_handle_once_it_reaches_past_the_middle_by_the_handle_s_reach() {
        val past = WINDOW / 2 + HANDLE_REACH
        assertTrue(SheetWidths(sheet = past, window = WINDOW).coverTheNavigationHandle(HANDLE_REACH))
        assertFalse(SheetWidths(sheet = past - 1, window = WINDOW).coverTheNavigationHandle(HANDLE_REACH))
    }

    /** It lies in the middle of the bottom edge, under the handle; nothing here has a status bar for it to reach. */
    @Test
    fun a_sheet_along_the_bottom_edge_tells_the_navigation_bar_its_fill() = runComposeUiTest {
        val grounds = groundsOf { told -> NoteSheet(edge = SheetEdge.Bottom, told = told) }
        assertEquals(LIGHT_THEME.surface, grounds.navigationBar)
        assertEquals(Color.Unspecified, grounds.statusBar)
    }

    /** However narrow, it is in the middle of its edge: a sheet too narrow for a side sheet's rule still tells. */
    @Test
    fun a_narrow_sheet_along_the_bottom_edge_still_tells_the_navigation_bar() = runComposeUiTest {
        val grounds = groundsOf { told -> NoteSheet(edge = SheetEdge.Bottom, maxWidth = SIDE_WIDTH, told = told) }
        assertEquals(LIGHT_THEME.surface, grounds.navigationBar)
    }

    /** As wide as its window it would stand under the status bar's icons, were it under the bar: it is not. */
    @Test
    fun a_sheet_along_the_bottom_edge_that_does_not_reach_the_status_bar_does_not_tell_it() = runComposeUiTest {
        val grounds = groundsOf { told -> NoteSheet(edge = SheetEdge.Bottom, maxWidth = WINDOW * 2, told = told) }
        assertEquals(Color.Unspecified, grounds.statusBar)
        assertEquals(LIGHT_THEME.surface, grounds.navigationBar)
    }

    @Test
    fun a_side_sheet_across_its_window_tells_both_bars_its_fill() = runComposeUiTest {
        val grounds = groundsOf { told -> NoteSheet(edge = SheetEdge.End, sideWidth = WINDOW * 2, told = told) }
        assertEquals(LIGHT_THEME.surface, grounds.statusBar)
        assertEquals(LIGHT_THEME.surface, grounds.navigationBar)
    }

    /** The app shows beside it, under the scrim, and the bars' icons stand on that. */
    @Test
    fun a_side_sheet_beside_the_app_tells_neither_bar() = runComposeUiTest {
        val grounds = groundsOf { told ->
            NoteSheet(edge = SheetEdge.End, sideWidth = WINDOW / 2 + HANDLE_REACH - 1, told = told)
        }
        assertEquals(Color.Unspecified, grounds.statusBar)
        assertEquals(Color.Unspecified, grounds.navigationBar)
    }

    @Test
    fun a_side_sheet_over_the_middle_of_its_window_tells_the_navigation_bar_only() = runComposeUiTest {
        val grounds = groundsOf { told ->
            NoteSheet(edge = SheetEdge.End, sideWidth = WINDOW / 2 + HANDLE_REACH, told = told)
        }
        assertEquals(Color.Unspecified, grounds.statusBar)
        assertEquals(LIGHT_THEME.surface, grounds.navigationBar)
    }

    @Test
    fun a_side_sheet_one_pixel_short_of_its_strip_does_not_tell_the_status_bar() = runComposeUiTest {
        val grounds = groundsOf { told ->
            NoteSheet(edge = SheetEdge.End, sideWidth = WINDOW - STRIP - 1, told = told)
        }
        assertEquals(Color.Unspecified, grounds.statusBar)
        assertEquals(LIGHT_THEME.surface, grounds.navigationBar)
    }

    @Test
    fun the_fill_told_is_the_sheet_s_own() = runComposeUiTest {
        val grounds = groundsOf { told ->
            NoteSheet(edge = SheetEdge.End, sideWidth = WINDOW * 2, container = Color.Black, told = told)
        }
        assertEquals(Color.Black, grounds.statusBar)
        assertEquals(Color.Black, grounds.navigationBar)
    }

    /** Shows [sheet], which says which grounds its window was given, and gives them once the sheet is in place. */
    private fun ComposeUiTest.groundsOf(
        sheet: @Composable (told: (ModalBarGrounds?) -> Unit) -> Unit
    ): ModalBarGrounds {
        var grounds: ModalBarGrounds? = null
        setContent { TestTheme { sheet { grounds = it } } }
        untilShown()
        waitForIdle()
        return checkNotNull(grounds) { "The sheet's content was not shown in a modal window" }
    }
}

/** A sheet whose content tells the test the grounds of the window it is shown in: what a sheet writes to. */
@Composable
private fun NoteSheet(
    edge: SheetEdge,
    told: (ModalBarGrounds?) -> Unit,
    sideWidth: Int = SIDE_WIDTH,
    maxWidth: Int = MAX_WIDTH,
    container: Color = Color.Unspecified
) {
    PantrixSheet(
        visible = true,
        onDismissRequest = {},
        title = "Add a note",
        edge = edge,
        style = SheetStyle(maxWidth = maxWidth.dp, sideWidth = sideWidth.dp, margin = STRIP.dp),
        colors = SheetColors(container = container),
        tagKey = "note"
    ) {
        val grounds = LocalModalBarGrounds.current
        SideEffect { told(grounds) }
        PantrixText(text = "It is kept with the file.")
    }
}

private const val WINDOW = 1024
private const val STRIP = 48
private const val SIDE_WIDTH = 400
private const val MAX_WIDTH = 640

/** Half of Android's gesture handle, in dp and so in the test's pixels. */
private const val HANDLE_REACH = 54
