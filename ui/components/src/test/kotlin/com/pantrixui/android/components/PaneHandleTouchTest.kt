package com.pantrixui.android.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.pantrixui.android.components.container.listdetail.ListDetailScaffoldStyle
import com.pantrixui.android.components.container.listdetail.ListDetailState
import com.pantrixui.android.components.container.listdetail.PantrixListDetailScaffold
import com.pantrixui.android.components.container.supportingpane.PantrixSupportingPaneScaffold
import com.pantrixui.android.components.container.supportingpane.SupportingPaneScaffoldStyle
import com.pantrixui.android.components.container.supportingpane.SupportingPaneState
import com.pantrixui.android.components.container.twopane.PaneSize
import com.pantrixui.android.components.container.twopane.PantrixTwoPane
import com.pantrixui.android.components.container.twopane.TwoPaneOrientation
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A pane's handle is caught by a strip a finger wide, which lies over the panes' edges where the gap is narrower. A
 * tap there is the pane's, and a drag along the handle's way the handle's: the strip shares a pointer with what lies
 * under it. The strip is Android's touch target, 48dp wide.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PaneHandleTouchTest {
    @Test
    fun a_tap_on_the_strip_over_a_pane_s_edge_is_the_pane_s() = runComposeUiTest {
        var taps = 0
        val reported = mutableListOf<PaneSize>()
        setContent {
            TestTheme {
                PantrixTwoPane(
                    first = { Box(Modifier.testTag(PANE).fillMaxSize().clickable { taps++ }) },
                    second = { Box(Modifier.fillMaxSize()) },
                    modifier = Modifier.size(400.dp),
                    gap = 4.dp,
                    tagKey = KEY,
                    onFirstSizeChange = { reported += it }
                )
            }
        }
        // The first pane ends at 198dp, and the handle's strip runs from 176 to 224.
        onNodeWithTag(PANE).performTouchInput { click(Offset(width - 6.dp.toPx(), centerY)) }
        waitForIdle()
        assertEquals(1, taps, "the pane under the strip is tapped")
        assertEquals(emptyList(), reported, "a tap does not move the handle")
    }

    /** A drag along the split that starts on the strip over a pane that scrolls the same way moves the handle. */
    @Test
    fun a_drag_from_the_strip_over_a_pane_moves_the_handle_and_not_the_pane() = runComposeUiTest {
        var taps = 0
        var size by mutableStateOf<PaneSize>(PaneSize.Fixed(240.dp))
        val scroll = ScrollState(0)
        setContent {
            TestTheme {
                PantrixTwoPane(
                    first = {
                        Box(Modifier.testTag(PANE).fillMaxSize()) {
                            Column(Modifier.fillMaxSize().verticalScroll(scroll).clickable { taps++ }) {
                                Box(Modifier.fillMaxWidth().height(1000.dp))
                            }
                        }
                    },
                    second = { Box(Modifier.fillMaxSize()) },
                    modifier = Modifier.size(400.dp),
                    orientation = TwoPaneOrientation.Stacked,
                    firstSize = size,
                    gap = 4.dp,
                    tagKey = KEY,
                    onFirstSizeChange = { size = it }
                )
            }
        }
        // The pane above ends at 240dp, and the strip runs from 218 to 266: up would scroll the pane.
        onNodeWithTag(PANE).performTouchInput {
            down(Offset(centerX, height - 6.dp.toPx()))
            moveBy(Offset(0f, -40.dp.toPx()))
            moveBy(Offset(0f, -40.dp.toPx()))
            up()
        }
        waitForIdle()
        val height = onNodeWithTag(PANE).getUnclippedBoundsInRoot().height
        assertTrue(height < 220.dp, "the handle moved up: the pane above is $height tall")
        assertEquals(0, scroll.value, "the pane did not scroll")
        assertEquals(0, taps, "a drag is no tap")
    }

    /**
     * A mouse on the strip is the handle's alone: a pane told it is under the mouse too would keep its own pointer
     * icon over the handle, or lose it as the mouse goes on into the pane. The strip learns that the pointer is a mouse
     * from the first move it hears, and the pane under it is let go at the next.
     */
    @Test
    fun a_mouse_over_the_strip_is_not_over_the_pane_under_it() = runComposeUiTest {
        val pane = MutableInteractionSource()
        var hovered = false
        setContent {
            TestTheme {
                hovered = pane.collectIsHoveredAsState().value
                PantrixTwoPane(
                    first = { Box(Modifier.testTag(PANE).fillMaxSize().hoverable(pane)) },
                    second = { Box(Modifier.fillMaxSize()) },
                    modifier = Modifier.size(400.dp),
                    gap = 4.dp,
                    tagKey = KEY,
                    onFirstSizeChange = {}
                )
            }
        }
        // The first pane ends at 198dp, and the handle's strip runs from 176 to 224.
        onNodeWithTag(PANE).performMouseInput {
            moveTo(Offset(width - 30.dp.toPx(), centerY))
            moveTo(Offset(width - 4.dp.toPx(), centerY))
            moveTo(Offset(width - 3.dp.toPx(), centerY))
        }
        waitForIdle()
        assertFalse(hovered, "the pane is not under the mouse on the strip")
        onNodeWithTag(PANE).performMouseInput { moveTo(Offset(width - 30.dp.toPx(), centerY)) }
        waitForIdle()
        assertTrue(hovered, "the pane is under the mouse past the strip")
    }

    @Test
    fun a_tap_on_the_strip_over_the_detail_s_edge_is_the_detail_s() = runComposeUiTest {
        var taps = 0
        setContent {
            TestTheme {
                PantrixListDetailScaffold(
                    state = remember { ListDetailState(initialSelectedKey = "a") },
                    list = { Box(Modifier.fillMaxSize()) },
                    detail = { Box(Modifier.testTag(PANE).fillMaxSize().clickable { taps++ }) },
                    modifier = Modifier.wrapContentSize(Alignment.TopStart, unbounded = true).size(900.dp, 600.dp),
                    resizable = true,
                    style = ListDetailScaffoldStyle(gap = 16.dp),
                    tagKey = KEY
                )
            }
        }
        // The detail starts at 376dp, past a list of 360 and the gap, and the handle's strip runs from 344 to 392.
        onNodeWithTag(PANE).performTouchInput { click(Offset(8.dp.toPx(), centerY)) }
        waitForIdle()
        assertEquals(1, taps, "the detail under the strip is tapped")
    }

    @Test
    fun a_tap_on_the_strip_over_the_main_content_s_edge_is_the_main_content_s() = runComposeUiTest {
        var taps = 0
        setContent {
            TestTheme {
                PantrixSupportingPaneScaffold(
                    state = remember { SupportingPaneState() },
                    main = { Box(Modifier.testTag(PANE).fillMaxSize().clickable { taps++ }) },
                    supporting = { Box(Modifier.fillMaxSize()) },
                    modifier = Modifier.wrapContentSize(Alignment.TopStart, unbounded = true).size(900.dp, 600.dp),
                    resizable = true,
                    style = SupportingPaneScaffoldStyle(gap = 16.dp),
                    tagKey = KEY
                )
            }
        }
        // The main content ends at 524dp, before the gap and a supporting pane of 360, and the strip starts at 508.
        onNodeWithTag(PANE).performTouchInput { click(Offset(width - 8.dp.toPx(), centerY)) }
        waitForIdle()
        assertEquals(1, taps, "the main content under the strip is tapped")
    }

    private companion object {
        const val KEY = "workspace"
        const val PANE = "pane"
    }
}
