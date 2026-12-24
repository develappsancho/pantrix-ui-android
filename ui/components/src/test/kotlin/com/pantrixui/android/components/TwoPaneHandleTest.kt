package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.container.twopane.PaneSize
import com.pantrixui.android.components.container.twopane.PantrixTwoPane
import com.pantrixui.android.components.container.twopane.TwoPaneOrientation
import com.pantrixui.android.foundation.platform.PantrixPointerIcons
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * A pair of panes given `onFirstSizeChange` has a handle in its gap, which a mouse, a keyboard and TalkBack make the
 * first pane larger and smaller by, and which reports the first pane's size in the kind it was given in. The handle
 * is a strip as wide as Android's touch target, 48dp, on the gap's middle.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TwoPaneHandleTest {
    @Test
    fun a_pair_has_a_handle_only_where_its_size_is_asked_for() = runComposeUiTest {
        var resizable by mutableStateOf(false)
        setContent {
            TestTheme {
                Panes(PaneSize.Fraction(0.5f), onChange = if (resizable) ({ _: PaneSize -> }) else null)
            }
        }
        assertFalse(exists(HANDLE), "no handle without onFirstSizeChange")
        resizable = true
        waitForIdle()
        // The gap is 16dp past a first pane of 192: the handle is 48dp thick, on the gap's middle at 200.
        assertBounds(HANDLE, start = 176.dp, length = 48.dp)
        assertTrue(onNodeWithTag(HANDLE).showsPointer(PantrixPointerIcons.ResizeHorizontal), "a pointer that resizes")
        assertTrue(onNodeWithTag(HANDLE).showsStylusPointer(PantrixPointerIcons.ResizeHorizontal), "a stylus")
    }

    @Test
    fun a_share_is_reported_as_a_share_of_the_room_past_the_gap() = runComposeUiTest {
        val reported = mutableListOf<PaneSize>()
        setContent {
            TestTheme { Kept(PaneSize.Fraction(0.5f), reported) }
        }
        onNodeWithTag(HANDLE).performMouseInput {
            moveTo(center)
            press()
            moveBy(Offset(24f, 0f))
            moveBy(Offset(24f, 0f))
            release()
        }
        waitForIdle()
        val share = assertIs<PaneSize.Fraction>(reported.last(), "a share given, a share reported")
        assertClose(240f / 384f, share.fraction, "dragged 48 wider than the pane of 192")
        assertClose(240.dp, width(FIRST), "and laid out")
        onNodeWithTag(HANDLE).performMouseInput {
            moveTo(center)
            press()
            moveBy(Offset(100f, 0f))
            release()
        }
        waitForIdle()
        assertClose(264.dp, width(FIRST), "no further than leaves the second pane 120")
    }

    @Test
    fun a_size_of_its_own_is_reported_as_one_and_a_key_moves_it_a_step() = runComposeUiTest {
        val reported = mutableListOf<PaneSize>()
        setContent {
            TestTheme { Kept(PaneSize.Fixed(160.dp), reported) }
        }
        onNodeWithTag(HANDLE).requestFocus()
        onNodeWithTag(HANDLE).performKeyInput { pressKey(Key.DirectionRight) }
        waitForIdle()
        assertEquals(PaneSize.Fixed(176.dp), reported.last(), "a step wider")
        onNodeWithTag(HANDLE).performKeyInput { pressKey(Key.DirectionLeft) }
        onNodeWithTag(HANDLE).performKeyInput { pressKey(Key.DirectionLeft) }
        waitForIdle()
        assertEquals(PaneSize.Fixed(144.dp), reported.last(), "two steps narrower")
    }

    /** Home leaves the first pane its least, 120dp, and End leaves the second as much. */
    @Test
    fun home_and_end_take_the_first_pane_to_the_least_and_the_most_it_may_be() = runComposeUiTest {
        val reported = mutableListOf<PaneSize>()
        setContent {
            TestTheme { Kept(PaneSize.Fixed(160.dp), reported) }
        }
        onNodeWithTag(HANDLE).requestFocus()
        onNodeWithTag(HANDLE).performKeyInput { pressKey(Key.MoveHome) }
        waitForIdle()
        assertEquals(PaneSize.Fixed(120.dp), reported.last())
        onNodeWithTag(HANDLE).performKeyInput { pressKey(Key.MoveEnd) }
        waitForIdle()
        assertEquals(PaneSize.Fixed(264.dp), reported.last(), "400 less the gap and the second pane's 120")
    }

    @Test
    fun talkback_is_told_the_first_pane_s_share_and_sets_it() = runComposeUiTest {
        val reported = mutableListOf<PaneSize>()
        setContent {
            TestTheme { Kept(PaneSize.Fixed(160.dp), reported) }
        }
        val node = onNodeWithTag(HANDLE).fetchSemanticsNode()
        assertEquals(listOf("Pane size"), node.config[SemanticsProperties.ContentDescription])
        assertEquals(120f..264f, node.config[SemanticsProperties.ProgressBarRangeInfo].range)
        assertEquals("40%", node.config[SemanticsProperties.StateDescription], "160 of the room's 400")
        onNodeWithTag(HANDLE).performSemanticsAction(SemanticsActions.SetProgress) { assertTrue(it(200f)) }
        waitForIdle()
        assertEquals(PaneSize.Fixed(200.dp), reported.last())
        assertClose(200.dp, width(FIRST), "set by TalkBack")
    }

    /** One above the other the handle lies across the gap: down makes the pane above taller, up shorter. */
    @Test
    fun stacked_the_handle_lies_across_and_down_makes_the_first_taller() = runComposeUiTest {
        val reported = mutableListOf<PaneSize>()
        setContent {
            TestTheme {
                Kept(PaneSize.Fixed(160.dp), reported, orientation = TwoPaneOrientation.Stacked)
            }
        }
        val bounds = onNodeWithTag(HANDLE).getUnclippedBoundsInRoot()
        assertClose(144.dp, bounds.top, "on the gap's middle below the first pane, at 168")
        assertClose(48.dp, bounds.height, "as thick as Android's touch target")
        assertClose(400.dp, bounds.width, "across the room")
        assertTrue(onNodeWithTag(HANDLE).showsPointer(PantrixPointerIcons.ResizeVertical), "a pointer that resizes")
        onNodeWithTag(HANDLE).requestFocus()
        onNodeWithTag(HANDLE).performKeyInput { pressKey(Key.DirectionDown) }
        waitForIdle()
        assertEquals(PaneSize.Fixed(176.dp), reported.last(), "a step taller")
        onNodeWithTag(HANDLE).performKeyInput { pressKey(Key.DirectionUp) }
        waitForIdle()
        assertEquals(PaneSize.Fixed(160.dp), reported.last(), "a step shorter")
        onNodeWithTag(HANDLE).performMouseInput {
            moveTo(center)
            press()
            moveBy(Offset(0f, 40f))
            release()
        }
        waitForIdle()
        assertClose(200.dp, height(FIRST), "dragged 40 down")
    }

    /** Read from right to left the first pane is on the right: the arrow pointing left, to the second, widens it. */
    @Test
    fun right_to_left_the_arrow_that_points_to_the_second_pane_widens_the_first() = runComposeUiTest {
        val reported = mutableListOf<PaneSize>()
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Kept(PaneSize.Fixed(160.dp), reported)
                }
            }
        }
        // The first pane is on the right, from 240; the gap's middle is at 232.
        assertBounds(HANDLE, start = 208.dp, length = 48.dp)
        onNodeWithTag(HANDLE).requestFocus()
        onNodeWithTag(HANDLE).performKeyInput { pressKey(Key.DirectionLeft) }
        waitForIdle()
        assertEquals(PaneSize.Fixed(176.dp), reported.last())
    }

    /** A caller that keeps its size leaves the panes where they are: the handle only reports. */
    @Test
    fun a_caller_that_keeps_its_size_keeps_the_panes_where_they_are() = runComposeUiTest {
        val reported = mutableListOf<PaneSize>()
        setContent {
            TestTheme { Panes(PaneSize.Fixed(160.dp), onChange = { reported += it }) }
        }
        onNodeWithTag(HANDLE).requestFocus()
        onNodeWithTag(HANDLE).performKeyInput { pressKey(Key.DirectionRight) }
        waitForIdle()
        assertEquals(listOf<PaneSize>(PaneSize.Fixed(176.dp)), reported)
        assertClose(160.dp, width(FIRST), "the caller kept 160")
    }

    /** A pair whose size the composition keeps, which reports each size to [reported]. */
    @Composable
    private fun Kept(
        initial: PaneSize,
        reported: MutableList<PaneSize>,
        orientation: TwoPaneOrientation = TwoPaneOrientation.SideBySide
    ) {
        var size by remember { mutableStateOf(initial) }
        Panes(size, orientation = orientation) {
            reported += it
            size = it
        }
    }

    /** Two panes in a room 400 by 400, with a gap of 16. */
    @Composable
    private fun Panes(
        size: PaneSize,
        orientation: TwoPaneOrientation = TwoPaneOrientation.SideBySide,
        onChange: ((PaneSize) -> Unit)?
    ) {
        PantrixTwoPane(
            first = { Box(Modifier.testTag(FIRST).fillMaxSize()) },
            second = { Box(Modifier.fillMaxSize()) },
            modifier = Modifier.size(400.dp),
            orientation = orientation,
            firstSize = size,
            gap = 16.dp,
            tagKey = KEY,
            onFirstSizeChange = onChange
        )
    }

    private fun ComposeUiTest.exists(tag: String): Boolean =
        onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()

    private fun ComposeUiTest.width(tag: String): Dp = onNodeWithTag(tag).getUnclippedBoundsInRoot().width

    private fun ComposeUiTest.height(tag: String): Dp = onNodeWithTag(tag).getUnclippedBoundsInRoot().height

    private fun ComposeUiTest.assertBounds(
        tag: String,
        start: Dp,
        length: Dp
    ) {
        val bounds = onNodeWithTag(tag).getUnclippedBoundsInRoot()
        assertClose(start, bounds.left, "$tag's left")
        assertClose(length, bounds.width, "$tag's width")
    }

    private fun assertClose(
        expected: Dp,
        actual: Dp,
        what: String
    ) {
        assertTrue(abs((expected - actual).value) <= SLOP, "$what: expected $expected, was $actual")
    }

    private fun assertClose(
        expected: Float,
        actual: Float,
        what: String
    ) {
        assertTrue(abs(expected - actual) <= SHARE_SLOP, "$what: expected $expected, was $actual")
    }

    private companion object {
        const val KEY = "workspace"
        const val HANDLE = "TwoPaneHandle_$KEY"
        const val FIRST = "first"
        const val SLOP = 2f
        const val SHARE_SLOP = 0.01f
    }
}
