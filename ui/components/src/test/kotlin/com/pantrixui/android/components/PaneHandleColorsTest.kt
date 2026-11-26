package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.common.PaneHandleColors
import com.pantrixui.android.components.container.common.orTheme
import com.pantrixui.android.components.container.listdetail.ListDetailState
import com.pantrixui.android.components.container.listdetail.PantrixListDetailScaffold
import com.pantrixui.android.components.container.supportingpane.PantrixSupportingPaneScaffold
import com.pantrixui.android.components.container.supportingpane.SupportingPaneState
import com.pantrixui.android.components.container.twopane.PaneSize
import com.pantrixui.android.components.container.twopane.PantrixTwoPane
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The colours of a pane's handle. One that is set is what the bar is drawn in, and one that is left out stays the
 * theme's: the secondary text's colour at 40% while nothing holds it, the secondary text's own under the pointer and
 * in a drag, and the focus ring's in the focus.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PaneHandleColorsTest {
    @Test
    fun a_colour_that_is_left_out_stays_the_theme_s_and_one_that_is_set_changes_only_itself() = runComposeUiTest {
        lateinit var none: PaneHandleColors
        lateinit var changed: List<PaneHandleColors>
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: PaneHandleColors? = null
                none = nothing.orTheme()
                changed = CHANGES.map { change -> change(PaneHandleColors()).orTheme() }
            }
        }
        val theme = PaneHandleColors(
            bar = TOLD_APART.textSecondary.copy(alpha = BAR_ALPHA),
            hoveredBar = TOLD_APART.textSecondary,
            focusedBar = TOLD_APART.focusRing
        )
        assertEquals(theme, none)
        assertEquals(CHANGES.map { change -> change(theme) }, changed)
    }

    @Test
    fun left_to_the_theme_the_bar_is_faint_and_darkens_under_the_pointer_and_in_the_focus() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Panes(colors = null) } }
        val faint = TOLD_APART.textSecondary.copy(alpha = BAR_ALPHA).compositeOver(COLOR_PAGE)
        assertTrue(drawnAs(HANDLE).shows(faint), "faint while nothing holds it")
        onNodeWithTag(HANDLE).performMouseInput { moveTo(center) }
        waitForIdle()
        assertTrue(drawnAs(HANDLE).shows(TOLD_APART.textSecondary), "the secondary text's under the pointer")
        onNodeWithTag(HANDLE).performMouseInput { exit() }
        onNodeWithTag(HANDLE).requestFocus()
        waitForIdle()
        val focused = drawnAs(HANDLE)
        assertTrue(focused.shows(TOLD_APART.focusRing), "the focus ring's in the focus")
        assertFalse(focused.shows(TOLD_APART.textSecondary), "only the focus ring's in the focus")
    }

    @Test
    fun the_bar_is_drawn_in_its_own_colours_at_rest_in_a_drag_and_in_the_focus() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Panes(colors = OWN) } }
        assertTrue(drawnAs(HANDLE).shows(OWN_TEAL), "its own at rest")
        onNodeWithTag(HANDLE).performTouchInput {
            down(center)
            moveBy(Offset(40.dp.toPx(), 0f))
        }
        waitForIdle()
        val dragged = drawnAs(HANDLE)
        assertTrue(dragged.shows(OWN_AMBER), "its own in a drag")
        assertFalse(dragged.shows(OWN_TEAL), "not the one at rest in a drag")
        onNodeWithTag(HANDLE).performTouchInput { up() }
        onNodeWithTag(HANDLE).requestFocus()
        waitForIdle()
        assertTrue(drawnAs(HANDLE).shows(OWN_PURPLE), "its own in the focus")
    }

    @Test
    fun a_list_and_detail_scaffold_draws_its_handle_in_its_own_colours() = runComposeUiTest {
        setContent {
            TestTheme(colors = TOLD_APART) {
                PantrixListDetailScaffold(
                    state = remember { ListDetailState(initialSelectedKey = "a") },
                    list = { Box(Modifier.fillMaxSize()) },
                    detail = { Box(Modifier.fillMaxSize()) },
                    modifier = Modifier.wrapContentSize(Alignment.TopStart, unbounded = true).size(900.dp, 600.dp),
                    resizable = true,
                    tagKey = KEY,
                    handleColors = OWN
                )
            }
        }
        assertTrue(drawnAs("ListDetailHandle_$KEY").shows(OWN_TEAL))
    }

    @Test
    fun a_supporting_pane_scaffold_draws_its_handle_in_its_own_colours() = runComposeUiTest {
        setContent {
            TestTheme(colors = TOLD_APART) {
                PantrixSupportingPaneScaffold(
                    state = remember { SupportingPaneState() },
                    main = { Box(Modifier.fillMaxSize()) },
                    supporting = { Box(Modifier.fillMaxSize()) },
                    modifier = Modifier.wrapContentSize(Alignment.TopStart, unbounded = true).size(900.dp, 600.dp),
                    resizable = true,
                    tagKey = KEY,
                    handleColors = OWN
                )
            }
        }
        assertTrue(drawnAs("SupportingPaneHandle_$KEY").shows(OWN_TEAL))
    }

    /** Two panes in a room 120 by 60, with a handle between them in [colors]. */
    @Composable
    private fun Panes(colors: PaneHandleColors?) {
        PantrixTwoPane(
            first = { Box(Modifier.fillMaxSize()) },
            second = { Box(Modifier.fillMaxSize()) },
            modifier = Modifier.size(120.dp, 60.dp),
            firstSize = PaneSize.Fraction(0.5f),
            gap = 16.dp,
            tagKey = KEY,
            onFirstSizeChange = {},
            handleColors = colors
        )
    }

    private companion object {
        const val KEY = "workspace"
        const val HANDLE = "TwoPaneHandle_$KEY"

        /** How faint the bar is while nothing holds it. */
        const val BAR_ALPHA = 0.4f

        /** Every colour of the handle, each one no theme has. */
        val OWN = PaneHandleColors(bar = OWN_TEAL, hoveredBar = OWN_AMBER, focusedBar = OWN_PURPLE)

        /** One colour set at a time, each to a colour of the tests' own. */
        val CHANGES: List<(PaneHandleColors) -> PaneHandleColors> = listOf(
            { it.copy(bar = OWN_TEAL) },
            { it.copy(hoveredBar = OWN_AMBER) },
            { it.copy(focusedBar = OWN_PURPLE) }
        )
    }
}
