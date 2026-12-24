package com.pantrixui.android.components

import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.navigation.sidebar.PantrixSidebar
import com.pantrixui.android.components.navigation.sidebar.SidebarFlyout
import com.pantrixui.android.components.navigation.sidebar.SidebarGroup
import com.pantrixui.android.components.navigation.sidebar.SidebarItem
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The card a section of a sidebar's rail opens is a window of its own on Android, and there are two of them. A press
 * opens one that has the keyboard: Escape, back and a press beside it reach that window, and put it away. A pointer
 * that rests on the section brings up one that never has the keyboard: Escape is pressed in the app's window, and
 * Android tells the card's of a press beside it. The keys and the presses come by the windows here, where the other
 * tests hand them to Compose itself.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = QUALIFIERS)
class SidebarCardWindowTest {
    @Test
    fun escape_in_the_window_of_a_pressed_card_puts_it_away() = runComposeUiTest {
        val chosen = mutableListOf<String>()
        setContent { Themed { Rail(chosen) } }
        openByAPress()
        assertTakesTheKeyboard(true)

        runOnUiThread { cardsWindow().press(KeyEvent.KEYCODE_ESCAPE) }
        assertNoCard()
        assertEquals(emptyList<String>(), chosen)
    }

    @Test
    fun back_in_the_window_of_a_pressed_card_puts_it_away() = runComposeUiTest {
        setContent { Themed { Rail() } }
        openByAPress()
        runOnUiThread { cardsWindow().press(KeyEvent.KEYCODE_BACK) }
        assertNoCard()
    }

    /** The platform tells the window of a press outside it, and gives the press to no one: nothing is chosen. */
    @Test
    fun a_press_beside_a_pressed_card_puts_it_away_and_chooses_nothing() = runComposeUiTest {
        val chosen = mutableListOf<String>()
        setContent { Themed { Rail(chosen) } }
        openByAPress()
        runOnUiThread { cardsWindow().pressOutside() }
        assertNoCard()
        assertEquals(emptyList<String>(), chosen)

        // The card that was put away comes again for the next press.
        openByAPress()
    }

    @Test
    fun a_destination_in_a_pressed_card_is_chosen_and_closes_it() = runComposeUiTest {
        val chosen = mutableListOf<String>()
        setContent { Themed { Rail(chosen) } }
        openByAPress()
        onNodeWithTag(CRASHES).performClick()
        assertNoCard()
        assertEquals(listOf("crashes"), chosen)
    }

    /** The card under a pointer is no window the keys go to: the app has them, and Escape in the app puts it away. */
    @Test
    fun escape_in_the_app_s_window_puts_a_card_under_a_pointer_away() = runComposeUiTest {
        setContent { Themed { Rail() } }
        bringUpByAPointer()
        assertTakesTheKeyboard(false)

        onNodeWithTag(PAGE).requestFocus()
        val app = (onNodeWithTag(PAGE).fetchSemanticsNode().root as ViewRootForTest).view
        runOnUiThread { app.press(KeyEvent.KEYCODE_ESCAPE) }
        assertNoCard()
    }

    /** A press beside the card is the app's own, and the card goes as the platform tells its window of it. */
    @Test
    fun a_press_beside_a_card_under_a_pointer_puts_it_away() = runComposeUiTest {
        setContent { Themed { Rail() } }
        bringUpByAPointer()
        onNodeWithTag(SECTION).performMouseInput { exit() }
        runOnUiThread { cardsWindow().pressOutside() }
        assertNoCard()
    }

    private fun ComposeUiTest.openByAPress() {
        onNodeWithTag(SECTION).performClick()
        settle()
        onNodeWithTag(CARD).assert(hasAnyAncestor(isPopup()))
    }

    private fun ComposeUiTest.bringUpByAPointer() {
        onNodeWithTag(SECTION).performMouseInput { moveTo(center) }
        settle()
        onNodeWithTag(CARD).assert(hasAnyAncestor(isPopup()))
    }

    private fun ComposeUiTest.assertNoCard() {
        settle()
        onNodeWithTag(CARD).assertDoesNotExist()
        onAllNodes(isPopup()).assertCountEquals(0)
    }

    private fun ComposeUiTest.assertTakesTheKeyboard(takes: Boolean) {
        val flags = (cardsWindow().layoutParams as WindowManager.LayoutParams).flags
        assertEquals(takes, flags and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE == 0)
    }

    /** The card's own window: the view Android's window manager was handed, which holds what the card draws. */
    private fun ComposeUiTest.cardsWindow(): View {
        val root = onNodeWithTag(CARD).fetchSemanticsNode().root as ViewRootForTest
        return root.view.parent as View
    }

    /** Lets what was asked be composed and the windows be told: here a frame alone does not run what it set going. */
    private fun ComposeUiTest.settle() {
        repeat(times = FRAMES_TO_SETTLE) {
            advanceTimeByFrame()
            waitForIdle()
        }
    }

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

/** Pantrix's light theme with motion off, so that a card is there at once. */
@Composable
private fun Themed(content: @Composable () -> Unit) {
    PantrixTheme(
        darkTheme = false,
        motion = PantrixMotion(reduceMotion = true),
        content = content
    )
}

/** A rail with a destination and a section of two, its card beside it, and a page; what is chosen goes to [chosen]. */
@Composable
private fun Rail(chosen: MutableList<String> = mutableListOf()) {
    Row {
        PantrixSidebar(
            groups = GROUPS,
            selected = "overview",
            onSelect = { chosen += it },
            expanded = emptySet(),
            onExpandedChange = {},
            collapsed = true,
            adaptive = false,
            flyout = SidebarFlyout.Popup,
            tagKey = "main"
        )
        Box(Modifier.testTag(PAGE).width(200.dp).fillMaxHeight().focusable())
    }
}

private val GROUPS = listOf(
    SidebarGroup(
        items = listOf(
            SidebarItem("overview", "Overview", PantrixIcons.Star),
            SidebarItem(
                key = "quality",
                label = "Quality",
                icon = PantrixIcons.Warning,
                children = listOf(SidebarItem("crashes", "Crashes"), SidebarItem("anrs", "ANRs"))
            )
        )
    )
)

private const val PAGE = "page"
private const val SECTION = "Sidebar_main.Section_quality"
private const val CARD = "Sidebar_main.Flyout_quality"
private const val CRASHES = "Sidebar_main.Item_crashes"

private const val FRAMES_TO_SETTLE = 4

private const val QUALIFIERS = "w400dp-h800dp-mdpi"
