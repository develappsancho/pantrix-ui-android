package com.pantrixui.android.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.popover.PantrixPopover
import com.pantrixui.android.components.overlay.select.PantrixSelect
import com.pantrixui.android.components.overlay.select.SelectOption
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * An overlay beside its anchor goes where the page takes the anchor, and closes once nothing of the anchor is in
 * view: past the edge of what scrolls it there is nothing for it to be beside.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class AnchorOutOfViewTest {
    private val scroll = ScrollState(0)

    @Test
    fun a_popover_closes_once_its_anchor_is_out_of_view() = runComposeUiTest {
        var asked = 0
        setContent {
            Page {
                PantrixPopover(
                    visible = true,
                    onDismissRequest = { asked++ },
                    anchor = { PantrixText("Anchor", Modifier.height(40.dp)) }
                ) {
                    PantrixText("Held")
                }
            }
        }
        onNodeWithText("Held").assertExists()
        // The anchor is 40dp at the page's top: half of it is still in view, and then none.
        runOnIdle { scroll.dispatchRawDelta(20 * PX_PER_DP) }
        runOnIdle { assertEquals(0, asked, "while a part of the anchor is in view") }
        runOnIdle { scroll.dispatchRawDelta(40 * PX_PER_DP) }
        runOnIdle { assertEquals(1, asked, "once it is out of view") }
    }

    @Test
    fun a_popover_that_nothing_outside_closes_stays() = runComposeUiTest {
        var asked = 0
        setContent {
            Page {
                PantrixPopover(
                    visible = true,
                    onDismissRequest = { asked++ },
                    anchor = { PantrixText("Anchor", Modifier.height(40.dp)) },
                    dismissible = false
                ) {
                    PantrixText("Held")
                }
            }
        }
        runOnIdle { scroll.dispatchRawDelta(200 * PX_PER_DP) }
        onNodeWithText("Held").assertExists()
        runOnIdle { assertEquals(0, asked) }
    }

    @Test
    fun the_list_of_a_select_closes_once_its_box_is_out_of_view() = runComposeUiTest {
        setContent {
            Page {
                PantrixSelect(
                    options = listOf(SelectOption("free", "Free"), SelectOption("pro", "Pro")),
                    selected = null,
                    onSelect = {},
                    label = "Plan",
                    tagKey = "plan"
                )
            }
        }
        onNodeWithTag("Select_plan").performClick()
        onNodeWithText("Pro").assertExists()
        runOnIdle { scroll.dispatchRawDelta(300 * PX_PER_DP) }
        onNodeWithText("Pro").assertDoesNotExist()
    }

    /** A page that scrolls, as tall as a phone's half, with [content] at its top. */
    @Composable
    private fun Page(content: @Composable () -> Unit) {
        TestTheme {
            Column(Modifier.width(300.dp).height(300.dp).verticalScroll(scroll)) {
                content()
                Spacer(Modifier.height(1200.dp))
            }
        }
    }

    private companion object {
        /** The tests' screen has one pixel to a dp. */
        const val PX_PER_DP = 1f
    }
}
