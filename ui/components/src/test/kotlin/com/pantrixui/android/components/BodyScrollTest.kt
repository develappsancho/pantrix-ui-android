package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.dialog.PantrixDialog
import com.pantrixui.android.components.overlay.popover.PantrixPopover
import com.pantrixui.android.components.overlay.sheet.PantrixSheet
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * What an overlay holds scrolls, and a scroll cuts what is drawn past its edges: the focus ring of a control that
 * stands first in the body, or last, is drawn past the content's. It is drawn whole all the same, and what the body
 * holds stands where it would without that room.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class BodyScrollTest {
    @Test
    fun a_dialog_shows_the_whole_ring_of_its_body_s_first_control_and_its_last() = runComposeUiTest {
        setKeyboardContent {
            TestTheme(colors = TOLD_APART) {
                PantrixDialog(true, onDismissRequest = {}, actions = {}, title = "Times", tagKey = KEY) { Controls() }
            }
        }
        assertRingsAreWhole("Dialog_$KEY")
    }

    @Test
    fun a_sheet_shows_the_whole_ring_of_its_body_s_first_control_and_its_last() = runComposeUiTest {
        setKeyboardContent {
            TestTheme(colors = TOLD_APART) {
                PantrixSheet(visible = true, onDismissRequest = {}, title = "Times", tagKey = KEY) {
                    // A sheet's body runs to its sides: what is in it keeps clear of them itself.
                    Column(Modifier.padding(horizontal = 16.dp)) { Controls() }
                }
            }
        }
        assertRingsAreWhole("Sheet_$KEY")
    }

    @Test
    fun a_popover_shows_the_whole_ring_of_its_body_s_first_control_and_its_last() = runComposeUiTest {
        setKeyboardContent {
            TestTheme(colors = TOLD_APART) {
                PantrixPopover(
                    visible = true,
                    onDismissRequest = {},
                    anchor = { Box(Modifier.size(40.dp)) },
                    title = "Times",
                    tagKey = KEY
                ) { Controls() }
            }
        }
        assertRingsAreWhole("Popover_$KEY")
    }

    /**
     * The room of the rings is no part of the layout: the first control stands the theme's `lg` under the title, and
     * the last its `xl` over the actions, which are none here, and the card's padding over its foot.
     */
    @Test
    fun the_rings_room_moves_nothing_in_a_dialog() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixDialog(true, onDismissRequest = {}, actions = {}, title = "Times", tagKey = KEY) { Controls() }
            }
        }
        untilShown()
        val dialog = boundsOf("Dialog_$KEY")
        val title = onNodeWithText("Times").getUnclippedBoundsInRoot().bottom
        assertEquals(16f, (boundsOf(FIRST).top - title).value, HALF_A_PIXEL, "under the title")
        assertEquals(48f, (dialog.bottom - boundsOf(LAST).bottom).value, HALF_A_PIXEL, "over the card's foot")
    }

    /** Focused in turn, each control's ring reaches as far past it over it and under it as at its sides. */
    private fun ComposeUiTest.assertRingsAreWhole(overlay: String) {
        untilShown()
        val stand = onNodeWithTag(overlay).fetchSemanticsNode()
        val reach = with(stand.layoutInfo.density) { REACH.toPx() }
        listOf(FIRST, LAST).forEach { control ->
            onNodeWithTag(control).requestFocus()
            waitForIdle()
            val node = onNodeWithTag(control).fetchSemanticsNode()
            val corner = node.positionInRoot - stand.positionInRoot
            val ring = assertNotNull(drawnAs(overlay).boundsOf(TOLD_APART.focusRing), "no ring on $control")
            val sides = listOf(
                corner.x - ring.left,
                corner.y - ring.top,
                ring.right - (corner.x + node.size.width),
                ring.bottom - (corner.y + node.size.height)
            )
            assertTrue(sides.all { it in reach - 1.5f..reach + 1.5f }, "the ring of $control in $overlay: $sides")
        }
    }
}

/** Two plain controls, with a text between them, each with the focus ring a control of the library has. */
@Composable
private fun Controls() {
    Control(FIRST)
    PantrixText("Between them")
    Control(LAST)
}

@Composable
private fun Control(tag: String) {
    val source = remember { MutableInteractionSource() }
    Box(
        Modifier
            .testTag(tag)
            .size(80.dp, 40.dp)
            .focusRing(source, RectangleShape, TOLD_APART.focusRing, 2.dp)
            .background(OWN_TEAL)
            .focusable(interactionSource = source)
    )
}

private const val KEY = "times"
private const val FIRST = "first"
private const val LAST = "last"

/** A ring two dp thick stands two dp clear of its control. */
private val REACH = 4.dp

private const val HALF_A_PIXEL = 0.5f
