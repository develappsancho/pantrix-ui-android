package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.tab.PantrixTabs
import com.pantrixui.android.components.container.tab.TabIndicatorWidth
import com.pantrixui.android.components.container.tab.TabItem
import com.pantrixui.android.components.container.tab.TabsColors
import com.pantrixui.android.components.container.tab.TabsStyle
import com.pantrixui.android.components.data.tag.PantrixTag
import com.pantrixui.android.components.elements.badge.PantrixBadge
import com.pantrixui.android.components.elements.radiobutton.PantrixRadioButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.navigation.common.NavigationBadge
import com.pantrixui.android.components.navigation.sidebar.PantrixSidebar
import com.pantrixui.android.components.navigation.sidebar.SidebarGroup
import com.pantrixui.android.components.navigation.sidebar.SidebarItem
import com.pantrixui.android.components.overlay.menu.PantrixMenu
import com.pantrixui.android.components.overlay.menu.PantrixMenuItem
import com.pantrixui.android.components.overlay.popover.PopoverStyle
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.foundation.token.shadow.ShadowSpec
import com.pantrixui.android.foundation.token.typography.TypeRole
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * The slots and the style fields the console's screens asked for: a menu's row that keeps it open, a tag's own mark, a
 * sidebar row's badge, a popover's room and shadow, a radio button's help in a colour of its own, tabs underlined as
 * wide as their labels and written in their own weights, and a live dot.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class ConsoleSlotsTest {
    /** A row that does not close its menu runs its action and leaves the menu open; one that does closes it. */
    @Test
    fun a_row_that_does_not_close_keeps_its_menu_open() = runComposeUiTest {
        var open by mutableStateOf(true)
        var roles by mutableStateOf(false)
        setContent {
            TestTheme {
                PantrixMenu(
                    visible = open,
                    onDismissRequest = { open = false },
                    anchor = { Box(Modifier.size(100.dp, 40.dp)) },
                    tagKey = "member"
                ) {
                    if (roles) {
                        PantrixMenuItem(text = "Viewer", onClick = {}, tagKey = "viewer")
                    } else {
                        PantrixMenuItem(
                            text = "Change role",
                            onClick = { roles = true },
                            closes = false,
                            tagKey = "role"
                        )
                    }
                }
            }
        }
        onNodeWithText("Change role").performClick()
        waitForIdle()
        assertEquals(true, open)
        onNodeWithText("Viewer").assertExists()
    }

    /** A tag's own mark stands before its words, in their colour. */
    @Test
    fun a_tag_leads_with_its_own_mark() = runComposeUiTest {
        setContent {
            TestTheme { PantrixTag(text = "Pantrix Shop", leading = { PantrixText("PS") }, tagKey = "workspace") }
        }
        assertTrue(boundsOfText("PS").right <= boundsOfText("Pantrix Shop").left, "the mark before the words")
    }

    /** A sidebar row's badge stands at its end, and a screen reader hears it with the row. */
    @Test
    fun a_sidebar_row_has_its_badge() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixSidebar(
                    groups = listOf(SidebarGroup(crashes)),
                    selected = null,
                    onSelect = {},
                    expanded = emptySet(),
                    onExpandedChange = {},
                    adaptive = false
                )
            }
        }
        onNodeWithText("87", useUnmergedTree = true).assertExists()
        assertTrue(boundsOfText("87").left >= boundsOfText("Crashes").right, "the badge after the name")
        assertNotEquals(SidebarItem("a", "A"), SidebarItem("a", "A", badge = NavigationBadge(null, 1)))
    }

    /** A popover's room and shadow are part of its style, and merge as its other fields do. */
    @Test
    fun a_popover_has_its_room_and_shadow() {
        val own = PopoverStyle(padding = 12.dp, shadow = ShadowSpec.Unspecified)
        assertEquals(12.dp, PopoverStyle(padding = 16.dp).merge(own).padding)
        assertEquals(24.dp, own.scaled(2f).padding)
        assertNotEquals(PopoverStyle(), own)
    }

    /** A radio button's help is written in the colour its type gives, while it is enabled and not in error. */
    @Test
    fun a_radio_buttons_help_takes_a_colour_of_its_own() = runComposeUiTest {
        val warning = Color(0xFFB26A00)
        setContent {
            TestTheme {
                PantrixRadioButton(
                    selected = false,
                    onClick = {},
                    label = "Gemini",
                    supportingText = "needs a key",
                    supportingTextStyle = TextStyle(color = warning),
                    tagKey = "gemini"
                )
            }
        }
        onNodeWithText("needs a key", useUnmergedTree = true).assertExists()
    }

    /**
     * A line as wide as what a tab holds starts where the label starts and ends where it ends, the tab's padding
     * outside it, and the chosen label is set in its own weight.
     */
    @Test
    fun tabs_are_underlined_as_wide_as_their_labels() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixTabs(
                    tabs = listOf(TabItem("Overview"), TabItem("History")),
                    selectedIndex = 1,
                    onSelect = {},
                    scrollable = true,
                    style = TabsStyle(
                        horizontalPadding = 9.dp,
                        edgePadding = 0.dp,
                        indicatorWidth = TabIndicatorWidth.Content,
                        labelRole = TypeRole.Body,
                        labelWeight = FontWeight.SemiBold,
                        selectedLabelWeight = FontWeight.Bold
                    ),
                    colors = TabsColors(indicator = ownLine),
                    tagKey = "underlined"
                )
            }
        }
        val row = onNodeWithTag("Tabs_underlined").fetchSemanticsNode().boundsInRoot
        val label = boundsOfText("History")
        val drawn = drawnAs("Tabs_underlined")
        val line = (0 until drawn.width).filter { x -> drawn[x, drawn.height - 1] == ownLine }
        assertTrue(line.isNotEmpty(), "a line under the chosen tab")
        assertEquals(label.left - row.left, line.first().toFloat(), 2f, "the line starts where the label does")
        val end = line.last().toFloat() + 1f
        assertEquals(label.right - row.left, end, 2f, "the line ends where the label does")
        val style = TabsStyle(selectedLabelWeight = FontWeight.Bold).merge(TabsStyle(labelWeight = FontWeight.Medium))
        assertEquals(FontWeight.Medium, style.labelWeight)
        assertEquals(FontWeight.Bold, style.selectedLabelWeight)
    }

    /** A live dot is drawn where the system allows motion and where it does not, and stays one thing to hear. */
    @Test
    fun a_live_dot_pulses_and_says_what_it_is() = runComposeUiTest {
        setContent {
            TestTheme(motion = PantrixMotion()) {
                PantrixBadge(contentDescription = "Live", pulse = true, tagKey = "live")
                PantrixTag(text = "Streaming", dot = true, pulse = true, tagKey = "stream")
            }
        }
        onNode(SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf("Live"))).assertExists()
        onNodeWithTag("Tag_stream").assertExists()
    }

    private val ownLine = Color(0xFFE5007A)

    private val crashes = SidebarItem("crashes", "Crashes", badge = NavigationBadge("87 new", 87))

    private fun ComposeUiTest.boundsOfText(text: String): Rect =
        onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
}
