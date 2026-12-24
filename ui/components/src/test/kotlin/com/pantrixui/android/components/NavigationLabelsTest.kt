package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.navigation.common.NavigationColors
import com.pantrixui.android.components.navigation.common.NavigationItem
import com.pantrixui.android.components.navigation.common.NavigationLabels
import com.pantrixui.android.components.navigation.navigationbar.PantrixNavigationBar
import com.pantrixui.android.components.navigation.navigationrail.PantrixNavigationRail
import com.pantrixui.android.foundation.icons.PantrixIcons
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Which destinations of a bar and a rail write their label, and where a rail's destinations and what it holds at its
 * two ends stand.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class NavigationLabelsTest {
    /**
     * Only the destination the app is at writes its label, in the colour labels are told by here, and the label goes
     * with the selection. Every destination is as large as before: the room of a label is kept.
     */
    @Test
    fun a_bar_told_so_writes_the_label_of_the_destination_the_app_is_at_alone() = runComposeUiTest {
        var where by mutableStateOf("home")
        setContent { ColorPage { Bar(NavigationLabels.Selected, where) } }
        val before = KEYS.map { bounds(item(it)) }
        assertTrue(writes("home") && !writes("search"), "the label at the start")
        where = "search"
        waitForIdle()
        assertTrue(writes("search") && !writes("home"), "the label once the app has moved on")
        assertEquals(before, KEYS.map { bounds(item(it)) })
    }

    @Test
    fun a_bar_writes_every_label_or_none_as_it_is_told() = runComposeUiTest {
        var labels by mutableStateOf(NavigationLabels.Always)
        setContent { ColorPage { Bar(labels, "home") } }
        assertTrue(KEYS.all { writes(it) }, "every label")
        labels = NavigationLabels.Never
        waitForIdle()
        assertFalse(KEYS.any { writes(it) }, "no label")
    }

    /** A label that is not written is the destination's name, and one that comes and goes is as well. */
    @Test
    fun a_destination_that_writes_no_label_is_named_by_it() = runComposeUiTest {
        setContent { TestTheme { Bar(NavigationLabels.Selected, "home") } }
        onNodeWithTag(item("home")).assertContentDescriptionEquals("Home")
        onNodeWithTag(item("search")).assertContentDescriptionEquals("Search")
    }

    /** A pointer that rests on an icon alone is told its name, and one on a destination that writes it is not. */
    @Test
    fun a_tooltip_names_the_destinations_that_write_no_label() = runComposeUiTest {
        setContent { TestTheme { Bar(NavigationLabels.Selected, "home") } }
        onNodeWithTag(item("search")).performMouseInput { moveTo(center) }
        waitUntil(timeoutMillis = WAIT_MS) { onAllNodesWithText("Search").fetchSemanticsNodes().isNotEmpty() }
        onNodeWithTag(item("search")).performMouseInput { exit() }
        waitUntil(timeoutMillis = WAIT_MS) { onAllNodesWithText("Search").fetchSemanticsNodes().isEmpty() }
        onNodeWithTag(item("home")).performMouseInput { moveTo(center) }
        mainClock.advanceTimeBy(WAIT_MS)
        assertEquals(1, onAllNodes(isRoot()).fetchSemanticsNodes().size, "a tooltip repeats a label that is written")
    }

    /** The destinations stand at the top of what the header and the footer leave, in its middle or at its bottom. */
    @Test
    fun a_rail_s_destinations_stand_where_it_says_between_its_header_and_its_footer() = runComposeUiTest {
        var alignment by mutableStateOf(Alignment.Top)
        setContent { TestTheme { Rail(alignment) } }
        val header = bounds(HEADER)
        val footer = bounds(FOOTER)
        val rail = bounds(RAIL)
        val top = bounds(item("home", RAIL)).top
        assertTrue(top >= header.bottom, "the first destination is under the header")
        assertTrue(footer.bottom <= rail.bottom && footer.top > bounds(item("inbox", RAIL)).bottom, "the footer")
        alignment = Alignment.Bottom
        waitForIdle()
        assertTrue(bounds(item("inbox", RAIL)).bottom <= footer.top, "the last destination is over the footer")
        val low = bounds(item("home", RAIL)).top
        alignment = Alignment.CenterVertically
        waitForIdle()
        assertEquals((top.value + low.value) / 2, bounds(item("home", RAIL)).top.value, absoluteTolerance = 1f)
        assertEquals(header to footer, bounds(HEADER) to bounds(FOOTER))
    }

    /** Destinations taller than the room scroll between the header and the footer, which stay where they are. */
    @Test
    fun a_rail_too_low_for_its_destinations_keeps_its_footer() = runComposeUiTest {
        setContent { TestTheme { Rail(Alignment.CenterVertically, height = 180.dp) } }
        val rail = bounds(RAIL)
        assertEquals(180.dp, rail.height)
        assertTrue(bounds(FOOTER).bottom <= rail.bottom, "the footer is in the rail")
        assertTrue(bounds(HEADER).bottom <= bounds(item("home", RAIL)).top, "the first destination is under the header")
    }

    @Test
    fun a_rail_told_so_writes_the_label_of_the_destination_the_app_is_at_alone() = runComposeUiTest {
        setContent {
            ColorPage {
                Box(Modifier.height(ROOM)) {
                    PantrixNavigationRail(
                        items = DESTINATIONS,
                        selected = "search",
                        onSelect = {},
                        colors = INKS,
                        labels = NavigationLabels.Selected,
                        tagKey = "main"
                    )
                }
            }
        }
        assertEquals(listOf(false, true), listOf("home", "search").map { writes(it, RAIL) })
    }

    private fun ComposeUiTest.bounds(tag: String): DpRect = onNodeWithTag(tag).getUnclippedBoundsInRoot()

    /** Whether anything is drawn in a destination's ink under its icon's room: its label. */
    private fun ComposeUiTest.writes(
        key: String,
        control: String = BAR
    ): Boolean {
        val drawn = drawnAs(item(key, control))
        val from = drawn.height * 3 / 4
        return (from until drawn.height).any { y -> (0 until drawn.width).any { x -> drawn[x, y].isNear(OWN_AMBER) } }
    }

    private fun Color.isNear(other: Color): Boolean =
        listOf(red - other.red, green - other.green, blue - other.blue).all { it in -NEAR..NEAR }
}

@Composable
private fun Bar(
    labels: NavigationLabels,
    selected: String
) {
    PantrixNavigationBar(
        items = DESTINATIONS,
        selected = selected,
        onSelect = {},
        labels = labels,
        colors = INKS,
        tagKey = "main"
    )
}

@Composable
private fun Rail(
    alignment: Alignment.Vertical,
    height: Dp = ROOM
) {
    Box(Modifier.height(height)) {
        PantrixNavigationRail(
            items = DESTINATIONS,
            selected = "home",
            onSelect = {},
            header = { Box(Modifier.testTag(HEADER).size(SLOT)) },
            footer = { Box(Modifier.testTag(FOOTER).size(SLOT)) },
            alignment = alignment,
            tagKey = "main"
        )
    }
}

private val DESTINATIONS = listOf(
    NavigationItem("home", "Home", PantrixIcons.Home, PantrixIcons.HomeFilled),
    NavigationItem("search", "Search", PantrixIcons.Search),
    NavigationItem("inbox", "Inbox", PantrixIcons.Inbox, PantrixIcons.InboxFilled)
)
private val KEYS = DESTINATIONS.map { it.key }

/** Every destination's icon and label in one ink no theme has, so that a label is told from what is behind it. */
private val INKS = NavigationColors(content = OWN_AMBER, selectedContent = OWN_AMBER)

private fun item(
    key: String,
    control: String = BAR
): String = "$control.Item_$key"

private const val BAR = "NavigationBar_main"
private const val RAIL = "NavigationRail_main"
private const val HEADER = "header"
private const val FOOTER = "footer"
private const val WAIT_MS = 3_000L
private const val NEAR = 0.2f
private val SLOT = 40.dp
private val ROOM = 500.dp
