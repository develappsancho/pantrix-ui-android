package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.date.datetextfield.PantrixDateTextField
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.common.OverlayPresentation
import com.pantrixui.android.components.overlay.menu.PantrixMenu
import com.pantrixui.android.components.overlay.menu.PantrixMenuItem
import com.pantrixui.android.components.overlay.multiselect.PantrixMultiSelect
import com.pantrixui.android.components.overlay.popover.PantrixPopover
import com.pantrixui.android.components.overlay.select.PantrixSelect
import com.pantrixui.android.components.overlay.select.SelectOption
import com.pantrixui.android.components.overlay.sheet.PantrixSheet
import com.pantrixui.android.components.overlay.sheet.SheetEdge
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindowFrame
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Overlays that are shown by the window's width: a sheet in a narrow window, beside their control in a wider one,
 * chosen as they open and kept until they close; and the control stands where it is either way.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class OverlayPresentationTest {
    /** A menu in a phone's window is a sheet as wide as the window, at its bottom. */
    @Test
    fun a_menu_in_a_narrow_window_is_a_sheet() = runComposeUiTest {
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            TestTheme { InWindow(NARROW) { Menu(open = true) } }
        }
        untilShown()
        waitForIdle()
        val px = with(density) { 1.dp.toPx() }
        val menu = boundsOf("Menu_more")
        assertEquals(0f, menu.left, TOLERANCE)
        assertEquals(360 * px, menu.right, TOLERANCE)
        assertEquals(640 * px, menu.bottom, TOLERANCE)
        // Rows as wide as the sheet and as tall as Android's touch target.
        val row = boundsOf("Menu_more.MenuItem_copy")
        assertEquals(360 * px, row.width, TOLERANCE)
        assertTrue(row.height >= 48 * px - TOLERANCE, "$row")
    }

    /**
     * A menu shown as a sheet is reported as the menu, as it is beside its anchor: its opening, the row that is chosen
     * and its dismissal, and nothing of a sheet.
     */
    @Test
    fun a_menu_in_a_sheet_is_reported_as_the_menu() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var open by mutableStateOf(true)
        setContent {
            TestTheme(analytics = analytics) {
                InWindow(NARROW) { Menu(open = open, onDismiss = { open = false }) }
            }
        }
        untilShown()
        waitForIdle()
        onNodeWithTag("Menu_more.MenuItem_copy").performClick()
        waitForIdle()
        open = true
        untilShown()
        onNodeWithTag("Menu_more.MenuItem_copy").performKeyInput { pressKey(Key.Escape) }
        waitForIdle()
        assertEquals(
            listOf(
                "Menu open Menu_more",
                "MenuItem click Menu_more.MenuItem_copy",
                "Menu open Menu_more",
                "Menu dismiss Menu_more"
            ),
            analytics.events.map { "${it.component} ${it.action} ${it.testTag}" }
        )
        assertEquals(false, open)
    }

    /** In a wider window the same menu is a panel beside its anchor, narrower than the window. */
    @Test
    fun a_menu_in_a_wide_window_is_a_panel() = runComposeUiTest {
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            TestTheme { InWindow(WIDE) { Menu(open = true) } }
        }
        untilShown()
        waitForIdle()
        val px = with(density) { 1.dp.toPx() }
        val menu = boundsOf("Menu_more")
        assertTrue(menu.width < 400 * px, "$menu")
        assertTrue(menu.top < 200 * px, "$menu")
    }

    /**
     * A shortcut is not written in a sheet, which a finger uses and has no keys to press, and choosing a row closes the
     * menu and does what it says.
     */
    @Test
    fun in_a_sheet_a_shortcut_is_not_written() = runComposeUiTest {
        var open by mutableStateOf(true)
        var copied = 0
        setContent {
            TestTheme {
                InWindow(NARROW) {
                    Menu(open = open, onDismiss = { open = false }, onCopy = { copied++ })
                }
            }
        }
        untilShown()
        waitForIdle()
        onNodeWithText("Ctrl+C").assertDoesNotExist()
        onNodeWithTag("Menu_more.MenuItem_copy").performClick()
        waitForIdle()
        assertEquals(1, copied)
        assertEquals(false, open)
    }

    /**
     * What an overlay is shown as is chosen as it opens: an open sheet stays a sheet as the window widens, and the
     * next opening is a panel. The control it belongs to keeps its state from one to the other.
     */
    @Test
    fun chosen_as_it_opens_and_the_anchor_keeps_its_state() = runComposeUiTest {
        var window by mutableStateOf(NARROW)
        var open by mutableStateOf(true)
        var counted = -1
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            TestTheme {
                InWindow(window) {
                    PantrixMenu(
                        visible = open,
                        onDismissRequest = { open = false },
                        anchor = {
                            var presses by remember { mutableIntStateOf(0) }
                            counted = presses
                            PantrixButton(text = "More", onClick = { presses++ }, tagKey = "more")
                        },
                        tagKey = "more"
                    ) {
                        PantrixMenuItem(text = "Copy", onClick = {}, tagKey = "copy")
                    }
                }
            }
        }
        untilShown()
        waitForIdle()
        val px = with(density) { 1.dp.toPx() }
        window = WIDE
        waitForIdle()
        // Still a sheet along the bottom of the window, as wide as a sheet's widest in the wider one.
        assertEquals(640 * px, boundsOf("Menu_more").bottom, TOLERANCE)
        assertEquals(640 * px, boundsOf("Menu_more").width, TOLERANCE)
        open = false
        waitForIdle()
        onNodeWithTag("Button_more").performClick()
        waitForIdle()
        assertEquals(1, counted)
        open = true
        untilShown()
        assertTrue(boundsOf("Menu_more").width < 400 * px, "${boundsOf("Menu_more")}")
        assertEquals(1, counted)
    }

    /** A popover asked to be a sheet is one, with its title as the sheet's and what it holds under it. */
    @Test
    fun a_popover_can_be_a_sheet() = runComposeUiTest {
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            TestTheme {
                InWindow(WIDE) {
                    PantrixPopover(
                        visible = true,
                        onDismissRequest = {},
                        anchor = { Box(Modifier.size(40.dp)) },
                        title = "Delivery",
                        tagKey = "info",
                        presentation = OverlayPresentation.Sheet
                    ) {
                        PantrixText("Arrives on Tuesday")
                    }
                }
            }
        }
        untilShown()
        waitForIdle()
        val px = with(density) { 1.dp.toPx() }
        val sheet = boundsOf("Popover_info")
        assertEquals(640 * px, sheet.bottom, TOLERANCE)
        onNodeWithText("Delivery").assertExists()
        onNodeWithText("Arrives on Tuesday").assertExists()
    }

    /**
     * A select's list as a sheet: its rows reach the sheet's edges, with no panel of their own; a choice closes it, and
     * so does Escape; a multi-select's stays open as its options are ticked.
     */
    @Test
    fun a_select_s_list_can_be_a_sheet() = runComposeUiTest {
        var fruit by mutableStateOf<String?>(null)
        var fruits by mutableStateOf(emptySet<String>())
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            TestTheme {
                InWindow(NARROW) {
                    Column {
                        Selects(fruit = fruit, onFruit = { fruit = it }, fruits = fruits, onFruits = { fruits = it })
                    }
                }
            }
        }
        untilShown()
        onNodeWithTag("Select_fruit").performClick()
        untilShown()
        val px = with(density) { 1.dp.toPx() }
        val list = boundsOf("SelectList_fruit")
        assertEquals(360 * px, list.width, TOLERANCE)
        val row = boundsOf("Select_fruit.SelectOption_pear")
        assertEquals(0f, row.left, TOLERANCE)
        assertEquals(360 * px, row.right, TOLERANCE)
        onNodeWithTag("Select_fruit.SelectOption_pear").performClick()
        waitForIdle()
        assertEquals("pear", fruit)
        onNodeWithTag("SelectList_fruit").assertDoesNotExist()
        onNodeWithTag("Select_fruit").performClick()
        untilShown()
        onNodeWithTag("Select_fruit.SelectOption_apple").performKeyInput { pressKey(Key.Escape) }
        waitForIdle()
        onNodeWithTag("SelectList_fruit").assertDoesNotExist()
        assertEquals("pear", fruit)
        onNodeWithTag("MultiSelect_fruits").performClick()
        untilShown()
        onNodeWithTag("MultiSelect_fruits.MultiSelectOption_apple").performClick()
        waitForIdle()
        assertEquals(setOf("apple"), fruits)
        onNodeWithTag("MultiSelectList_fruits").assertExists()
    }

    /** A select of one fruit, its list by the window, and a select of several, its list a sheet. */
    @Composable
    private fun Selects(
        fruit: String?,
        onFruit: (String) -> Unit,
        fruits: Set<String>,
        onFruits: (Set<String>) -> Unit
    ) {
        val options = listOf(
            SelectOption(value = "apple", label = "Apple", tagKey = "apple"),
            SelectOption(value = "pear", label = "Pear", tagKey = "pear")
        )
        PantrixSelect(
            options = options,
            selected = fruit,
            onSelect = onFruit,
            label = "Fruit",
            tagKey = "fruit",
            presentation = OverlayPresentation.Adaptive
        )
        PantrixMultiSelect(
            options = options,
            selected = fruits,
            onSelectionChange = onFruits,
            label = "Fruits",
            tagKey = "fruits",
            presentation = OverlayPresentation.Sheet
        )
    }

    /** An adaptive sheet is a full-screen one from the bottom in a narrow window, and a side sheet in a wider one. */
    @Test
    fun an_adaptive_sheet_is_full_screen_or_at_the_side() = runComposeUiTest {
        var window by mutableStateOf(NARROW)
        var open by mutableStateOf(true)
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            TestTheme {
                InWindow(window) {
                    PantrixSheet(
                        visible = open,
                        onDismissRequest = { open = false },
                        title = "Details",
                        edge = SheetEdge.Adaptive,
                        tagKey = "details"
                    ) {
                        PantrixText("Order 1042")
                    }
                }
            }
        }
        untilShown()
        waitForIdle()
        val px = with(density) { 1.dp.toPx() }
        val full = boundsOf("Sheet_details")
        assertEquals(0f, full.top, TOLERANCE)
        assertEquals(360 * px, full.width, TOLERANCE)
        open = false
        window = WIDE
        waitForIdle()
        open = true
        untilShown()
        val side = boundsOf("Sheet_details")
        assertEquals(900 * px, side.right, TOLERANCE)
        assertTrue(side.left > 400 * px, "$side")
    }

    /** A date field's calendar is a sheet in a narrow window and a popover in a wider one, by default. */
    @Test
    fun a_date_field_s_calendar_is_shown_by_the_window() = runComposeUiTest {
        var window by mutableStateOf(NARROW)
        setContent {
            TestTheme {
                InWindow(window) {
                    PantrixDateTextField(value = null, onValueChange = {}, tagKey = "day")
                }
            }
        }
        untilShown()
        onNodeWithTag("DateTextFieldCalendar_day").performClick()
        untilShown()
        onNodeWithTag("Sheet_day").assertExists()
        onNodeWithTag("Popover_day").assertDoesNotExist()
        window = WIDE
        waitForIdle()
        // Still the sheet while it is open; the next opening is the popover.
        onNodeWithTag("Sheet_day").assertExists()
        onNode(hasContentDescription("Close") and hasClickAction()).performSemanticsAction(SemanticsActions.OnClick)
        waitForIdle()
        onNodeWithTag("DateTextFieldCalendar_day").performClick()
        untilShown()
        onNodeWithTag("Popover_day").assertExists()
        onNodeWithTag("Sheet_day").assertDoesNotExist()
    }

    @Composable
    private fun Menu(
        open: Boolean,
        onDismiss: () -> Unit = {},
        onCopy: () -> Unit = {}
    ) {
        PantrixMenu(
            visible = open,
            onDismissRequest = onDismiss,
            anchor = { PantrixButton(text = "More", onClick = {}, tagKey = "more") },
            tagKey = "more"
        ) {
            PantrixMenuItem(text = "Copy", onClick = onCopy, shortcut = "Ctrl+C", tagKey = "copy")
            PantrixMenuItem(text = "Delete", onClick = {}, destructive = true, tagKey = "delete")
        }
    }

    /** A frame drawn as a window of [size], at the corner of the test's window. */
    @Composable
    private fun InWindow(
        size: DpSize,
        content: @Composable () -> Unit
    ) {
        PantrixWindowFrame(PantrixWindow(size), Modifier.size(size)) { content() }
    }

    /** Where the node tagged [tag] is, in the pixels of the window it is drawn in. */
    private fun ComposeUiTest.boundsOf(tag: String): Rect = onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot

    private companion object {
        val NARROW = DpSize(360.dp, 640.dp)
        val WIDE = DpSize(900.dp, 640.dp)
        const val TOLERANCE = 0.5f
    }
}
