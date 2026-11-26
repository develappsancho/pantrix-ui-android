package com.pantrixui.android.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLinkStyles
import com.pantrixui.android.components.elements.text.pantrixTextLinkStyles
import com.pantrixui.android.components.navigation.breadcrumb.BreadcrumbItem
import com.pantrixui.android.components.navigation.breadcrumb.PantrixBreadcrumb
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

/**
 * A breadcrumb under a mouse and a keyboard, as a tablet or a Chromebook with both has it: a mouse over a link, a
 * click, and the whole trail and its menu of folded pages by the keyboard alone.
 */
@OptIn(ExperimentalTestApi::class, ExperimentalComposeUiApi::class)
@RunWith(RobolectricTestRunner::class)
class BreadcrumbMouseAndKeyboardTest {
    /** The pointer over a link is shown by the link's tint under it, and no longer once it has left. */
    @Test
    fun a_pointer_over_a_link_is_shown_by_the_link_s_tint() = runComposeUiTest {
        lateinit var styles: TextLinkStyles
        setContent {
            ColorPage {
                styles = pantrixTextLinkStyles()
                // Three short names: the colour page is a quarter of the window wide, and a longer trail folds.
                Trail(items = listOf(PAGES[0], PAGES[1], PAGES[4]))
            }
        }
        val tint = styles.hoveredStyle!!.background.compositeOver(COLOR_PAGE)
        assertNotEquals(COLOR_PAGE, tint, "the tint cannot be told from the page")
        assertEquals(COLOR_PAGE, behind("home"), "a tint under a link the pointer is not over")
        link("home").performMouseInput { moveTo(center) }
        waitForIdle()
        assertClose(tint, behind("home"), "under the link the pointer is over")
        assertEquals(COLOR_PAGE, behind("library"), "a tint under the link beside it")
        link("home").performMouseInput { moveTo(FAR) }
        waitForIdle()
        assertEquals(COLOR_PAGE, behind("home"), "the tint stays once the pointer has left")
    }

    /** A click of the mouse on a link follows it, and one on the page on screen does nothing. */
    @Test
    fun a_click_of_the_mouse_follows_a_link() = runComposeUiTest {
        val pressed = mutableListOf<String>()
        setContent { TestTheme { Trail(onSelect = { pressed += it }) } }
        link("library").performMouseInput { click() }
        onNodeWithTag(item("rail")).performMouseInput { click() }
        assertEquals(listOf("library"), pressed)
    }

    /**
     * A click of the mouse on the button opens the folded pages, wherever on the button it lands: the button is
     * larger than the room it takes in the row, and a mouse has no reach beyond what it points at. A click on a row
     * of the menu chooses it.
     */
    @Test
    fun a_click_of_the_mouse_opens_the_folded_pages_and_chooses_among_them() = runComposeUiTest {
        val pressed = mutableListOf<String>()
        setContent {
            TestTheme { Trail(onSelect = { pressed += it }, maxItems = 3) }
        }
        onNodeWithTag(MORE).performMouseInput { click() }
        waitForIdle()
        onNodeWithTag("$MENU.MenuItem_components").assertExists().performMouseInput { click() }
        waitForIdle()
        assertEquals(listOf("components"), pressed)
        onNodeWithTag("$MENU.MenuItem_components").assertDoesNotExist()
        // At the button's edge, outside the room it takes in the row: it is 24dp, in a mark's 16dp.
        onNodeWithTag(MORE).performMouseInput { click(Offset(1f, centerY)) }
        waitForIdle()
        onNodeWithTag("$MENU.MenuItem_library").assertExists()
    }

    /**
     * The keyboard alone: Tab goes from link to link and to the button that stands for the folded pages, Enter
     * follows a link and opens the menu, the arrows walk the menu, Enter chooses in it, and Escape closes it and
     * gives the focus back to the button.
     */
    @Test
    fun the_trail_and_its_menu_are_walked_by_the_keyboard() = runComposeUiTest {
        val pressed = mutableListOf<String>()
        setKeyboardContent {
            TestTheme { Trail(onSelect = { pressed += it }, maxItems = 3) }
        }
        link("home").requestFocus()
        focused().performKeyInput { pressKey(Key.Enter) }
        assertEquals(listOf("home"), pressed)
        focused().performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag(MORE).assertIsFocused()
        focused().performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        // The menu has the focus in its first row, and the arrow goes to the second. The button keeps its own focus
        // in the window under the menu, so the rows are named here.
        val first = "$MENU.MenuItem_library"
        val second = "$MENU.MenuItem_components"
        onNodeWithTag(first).assertIsFocused().performKeyInput { pressKey(Key.DirectionDown) }
        onNodeWithTag(second).assertIsFocused().performKeyInput { pressKey(Key.Escape) }
        waitForIdle()
        onNodeWithTag(second).assertDoesNotExist()
        onNodeWithTag(MORE).assertIsFocused()
        assertEquals(listOf("home"), pressed, "a menu that is closed chose nothing")
        onNodeWithTag(MORE).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        onNodeWithTag(first).performKeyInput { pressKey(Key.DirectionDown) }
        onNodeWithTag(second).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        assertEquals(listOf("home", "components"), pressed)
        // From the button Tab goes on to the link after it.
        onNodeWithTag(MORE).requestFocus()
        focused().performKeyInput { pressKey(Key.Tab) }
        onNode(isFocused() and hasAnyAncestor(hasTestTag(item("navigation")))).assertExists()
    }

    /** The link of the page [key]: what is pressed and takes the focus inside the page's text. */
    private fun ComposeUiTest.link(key: String): SemanticsNodeInteraction =
        onNode(hasClickAction() and hasAnyAncestor(hasTestTag(item(key))))

    private fun ComposeUiTest.focused(): SemanticsNodeInteraction = onNode(isFocused())

    /** What is drawn behind the name of the page [key]: at the top of its line, over its letters. */
    private fun ComposeUiTest.behind(key: String): Color {
        val name = drawnAs(item(key))
        return name[name.width / 2, 1]
    }
}

@Composable
private fun Trail(
    items: List<BreadcrumbItem> = PAGES,
    onSelect: (String) -> Unit = {},
    maxItems: Int = Int.MAX_VALUE
) {
    PantrixBreadcrumb(items = items, onSelect = onSelect, maxItems = maxItems, tagKey = "docs")
}

private fun item(key: String): String = "Breadcrumb_docs.Item_$key"

private const val MORE = "Breadcrumb_docs.More_pages"
private const val MENU = "Menu_docs_more"

/** Far from the trail, inside the window: where a pointer that has left a link is. */
private val FAR = Offset(600f, 600f)

private val PAGES = listOf(
    BreadcrumbItem(key = "home", label = "Home"),
    BreadcrumbItem(key = "library", label = "Library"),
    BreadcrumbItem(key = "components", label = "Components"),
    BreadcrumbItem(key = "navigation", label = "Navigation"),
    BreadcrumbItem(key = "rail", label = "Rail")
)
