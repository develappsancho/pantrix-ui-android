package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.badge.BadgeColors
import com.pantrixui.android.components.elements.badge.ItemBadge
import com.pantrixui.android.components.elements.badge.PantrixBadge
import com.pantrixui.android.components.elements.badge.PantrixBadgedBox
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.navigation.sidebar.PantrixSidebar
import com.pantrixui.android.components.navigation.sidebar.SidebarGroup
import com.pantrixui.android.components.navigation.sidebar.SidebarItem
import com.pantrixui.android.foundation.icons.PantrixIcons
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** A badge on a small control's icon is drawn whole: the control's fill is cut to its shape, and the badge is not. */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class BadgeOnAControlTest {
    /** A round icon button's badge is as large on the button as it is on its own, whatever its count. */
    @Test
    fun a_badge_on_an_icon_button_is_whole() = runComposeUiTest {
        val counts = listOf(3, 12, 120)
        setContent {
            TestTheme {
                Column {
                    counts.forEach { count ->
                        Row(Modifier.testTag("$PAGE$count").background(COLOR_PAGE).padding(24.dp)) {
                            PantrixIconButton(contentDescription = "Inbox", onClick = {}) {
                                PantrixBadgedBox(badge = { PantrixBadge(count = count, colors = onIt) }) {
                                    PantrixIcon(PantrixIcons.Inbox, contentDescription = null)
                                }
                            }
                            PantrixBadge(count = count, modifier = Modifier.padding(start = 40.dp), colors = byItself)
                        }
                    }
                }
            }
        }
        counts.forEach { count ->
            assertEquals(drawn("$PAGE$count", byItself).size, drawn("$PAGE$count", onIt).size, "$count")
        }
    }

    /** What a pointer lays on a round icon button is still cut to the circle. */
    @Test
    fun a_pointer_s_cover_keeps_to_the_button_s_shape() = runComposeUiTest {
        setContent {
            ColorPage {
                PantrixIconButton(
                    imageVector = PantrixIcons.Close,
                    contentDescription = "Close",
                    onClick = {},
                    tagKey = "close"
                )
            }
        }
        onNodeWithTag("IconButton_close").performMouseInput { moveTo(center) }
        waitForIdle()
        val button = drawnAs("IconButton_close")
        assertNotEquals(COLOR_PAGE, button[button.width / 2, button.height / 6], "inside the circle")
        assertEquals(COLOR_PAGE, button[2, 2], "the square's corner, outside the circle")
    }

    /** A rail's badge is whole, and one with a long count stands inside the rail rather than over its edge. */
    @Test
    fun a_badge_on_the_rail_is_whole_and_inside_the_rail() = runComposeUiTest {
        val counts = listOf(7L, 87L, 884_400L)
        setContent {
            TestTheme {
                Row {
                    counts.forEach { count ->
                        Row(Modifier.testTag("$PAGE$count").background(COLOR_PAGE).height(200.dp)) {
                            PantrixSidebar(
                                groups = listOf(SidebarGroup(listOf(crashes(count)))),
                                selected = null,
                                onSelect = {},
                                expanded = emptySet(),
                                onExpandedChange = {},
                                collapsed = true,
                                adaptive = false,
                                tagKey = "of_$count"
                            )
                            PantrixBadge(
                                count = count,
                                modifier = Modifier.padding(start = 40.dp),
                                colors = byItself,
                                compact = true
                            )
                        }
                    }
                }
            }
        }
        counts.forEach { count ->
            val badge = drawn("$PAGE$count", onIt)
            assertEquals(drawn("$PAGE$count", byItself).size, badge.size, "$count on the rail")
            // The page starts where its rail does, so the two are measured from one place.
            val rail = onNodeWithTag("Sidebar_of_$count").fetchSemanticsNode().size.width
            assertTrue(badge.right <= rail, "$count ends at ${badge.right}, the rail at $rail")
        }
    }

    private fun crashes(count: Long): SidebarItem = SidebarItem(
        key = "crashes",
        label = "Crashes",
        icon = PantrixIcons.Warning,
        badge = ItemBadge("$count new", count, colors = onIt, compact = true)
    )

    /** Where on the page tagged [tag] the badge in [colors] is drawn, its number in the colour of its fill. */
    private fun ComposeUiTest.drawn(
        tag: String,
        colors: BadgeColors
    ): IntRect = assertNotNull(drawnAs(tag).boundsOf(colors.container), "no badge on $tag")

    private companion object {
        const val PAGE = "page_"
        val onIt = BadgeColors(container = Color(0xFFD500F9), content = Color(0xFFD500F9))
        val byItself = BadgeColors(container = Color(0xFF2962FF), content = Color(0xFF2962FF))
    }
}
