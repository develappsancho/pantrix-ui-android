package com.pantrixui.android.foundation.adaptive

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/** What a node keeps clear of a hinge that hides a strip of the window, and what it does not. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class KeepClearOfFoldsTest {
    /** A hinge near the node's right edge leaves the rest of the node empty: from the strip's start on. */
    @Test
    fun a_hinge_near_an_edge_empties_that_side() {
        val node = Rect(0f, 0f, 300f, 100f)
        assertEquals(KeptClear(0f, 0f, 110f, 0f), keptClearOf(listOf(upright(190f, 210f)), node, LayoutDirection.Ltr))
        assertEquals(KeptClear(110f, 0f, 0f, 0f), keptClearOf(listOf(upright(90f, 110f)), node, LayoutDirection.Ltr))
    }

    /** The node's own place counts: a hinge is in the window's coordinates. */
    @Test
    fun the_hinge_is_measured_from_the_node() {
        val node = Rect(100f, 0f, 400f, 100f)
        assertEquals(KeptClear(0f, 0f, 110f, 0f), keptClearOf(listOf(upright(290f, 310f)), node, LayoutDirection.Ltr))
    }

    /** Through the middle the node keeps to its start side: the left one, and the right one right to left. */
    @Test
    fun through_the_middle_it_keeps_to_the_start() {
        val node = Rect(0f, 0f, 300f, 100f)
        val middle = listOf(upright(140f, 160f))
        assertEquals(KeptClear(0f, 0f, 160f, 0f), keptClearOf(middle, node, LayoutDirection.Ltr))
        assertEquals(KeptClear(160f, 0f, 0f, 0f), keptClearOf(middle, node, LayoutDirection.Rtl))
    }

    /** A hinge lying across empties the part above or below it, the smaller; at the middle the upper one stays. */
    @Test
    fun a_hinge_lying_across_empties_the_top_or_the_bottom() {
        val node = Rect(0f, 0f, 200f, 300f)
        assertEquals(KeptClear(0f, 0f, 0f, 60f), keptClearOf(listOf(across(240f, 250f)), node, LayoutDirection.Ltr))
        assertEquals(KeptClear(0f, 70f, 0f, 0f), keptClearOf(listOf(across(60f, 70f)), node, LayoutDirection.Ltr))
        assertEquals(KeptClear(0f, 0f, 0f, 160f), keptClearOf(listOf(across(140f, 160f)), node, LayoutDirection.Ltr))
    }

    /** A fold that hides nothing, and a hinge the node does not reach, leave it as it is. */
    @Test
    fun what_hides_nothing_or_misses_the_node_changes_nothing() {
        val node = Rect(0f, 0f, 300f, 100f)
        val seen = upright(190f, 210f).copy(isOccluding = false)
        assertEquals(KeptClear.None, keptClearOf(listOf(seen), node, LayoutDirection.Ltr))
        assertEquals(KeptClear.None, keptClearOf(listOf(upright(300f, 320f)), node, LayoutDirection.Ltr))
        assertEquals(KeptClear.None, keptClearOf(emptyList(), node, LayoutDirection.Ltr))
    }

    /** Two hinges: each side is left as empty as the hinge nearest it asks. */
    @Test
    fun two_hinges_each_empty_their_side() {
        val node = Rect(0f, 0f, 300f, 100f)
        val two = listOf(upright(20f, 40f), upright(250f, 270f))
        assertEquals(KeptClear(40f, 0f, 50f, 0f), keptClearOf(two, node, LayoutDirection.Ltr))
    }

    /** In a layout: what the node holds is laid out on its side of the hinge, and the node keeps its size. */
    @Test
    fun the_content_is_laid_out_beside_the_hinge() = runComposeUiTest {
        var at by mutableStateOf(0.dp)
        var node = Rect.Zero
        var content = Rect.Zero
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            PantrixWindowFrame(duo(density), Modifier.size(500.dp, 300.dp)) {
                Box(
                    Modifier
                        .offset { IntOffset(at.roundToPx(), 0) }
                        .size(300.dp, 100.dp)
                        .onGloballyPositioned { node = it.boundsInRoot() }
                        .keepClearOfFolds()
                ) {
                    Box(Modifier.fillMaxSize().onGloballyPositioned { content = it.boundsInRoot() })
                }
            }
        }
        waitForIdle()
        val px = with(density) { 1.dp.toPx() }
        // The hinge is 220 to 240dp in: the node from 0 to 300dp keeps to its left 220dp.
        assertEquals(Rect(0f, 0f, 300 * px, 100 * px), node)
        assertEquals(Rect(0f, 0f, 220 * px, 100 * px), content)
        // Moved to 160dp, the node mostly lies right of the hinge: what it holds starts after it.
        at = 160.dp
        waitForIdle()
        assertEquals(Rect(240 * px, 0f, 460 * px, 100 * px), content)
    }

    /**
     * A node as large as what it holds, crossed by a hinge, takes the room it is given across and keeps what it holds
     * on the side it then has more of: it does not grow at each pass.
     */
    @Test
    fun a_node_of_its_content_s_size_takes_its_room() = runComposeUiTest {
        var node = Rect.Zero
        var content = Rect.Zero
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            PantrixWindowFrame(duo(density, hingeAt = 60.dp), Modifier.size(500.dp, 300.dp)) {
                Column(Modifier.width(300.dp)) {
                    Box(Modifier.onGloballyPositioned { node = it.boundsInRoot() }.keepClearOfFolds()) {
                        Box(Modifier.size(100.dp, 50.dp).onGloballyPositioned { content = it.boundsInRoot() })
                    }
                }
            }
        }
        waitForIdle()
        val px = with(density) { 1.dp.toPx() }
        assertEquals(Rect(0f, 0f, 300 * px, 50 * px), node)
        assertEquals(Rect(80 * px, 0f, 180 * px, 50 * px), content)
    }

    /** A node no hinge crosses is measured as if this were not there: as large as what it holds, or its room. */
    @Test
    fun a_node_no_hinge_crosses_is_as_it_was() = runComposeUiTest {
        var small = Rect.Zero
        var wide = Rect.Zero
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            PantrixWindowFrame(duo(density, hingeAt = 400.dp), Modifier.size(500.dp, 300.dp)) {
                Column(Modifier.width(300.dp)) {
                    Box(Modifier.onGloballyPositioned { small = it.boundsInRoot() }.keepClearOfFolds()) {
                        Box(Modifier.size(100.dp, 50.dp))
                    }
                    Box(Modifier.keepClearOfFolds()) {
                        Box(Modifier.fillMaxWidth().height(50.dp).onGloballyPositioned { wide = it.boundsInRoot() })
                    }
                }
            }
        }
        waitForIdle()
        val px = with(density) { 1.dp.toPx() }
        assertEquals(Rect(0f, 0f, 100 * px, 50 * px), small)
        assertEquals(Rect(0f, 50 * px, 300 * px, 100 * px), wide)
    }

    /** In a row that scrolls there is no room to keep clear in across: what the node holds stays where it is. */
    @Test
    fun in_a_row_that_scrolls_it_keeps_clear_of_nothing() = runComposeUiTest {
        var content = Rect.Zero
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            PantrixWindowFrame(duo(density), Modifier.size(500.dp, 300.dp)) {
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    Box(Modifier.keepClearOfFolds()) {
                        Box(Modifier.size(300.dp, 50.dp).onGloballyPositioned { content = it.boundsInRoot() })
                    }
                }
            }
        }
        waitForIdle()
        val px = with(density) { 1.dp.toPx() }
        assertEquals(Rect(0f, 0f, 300 * px, 50 * px), content)
    }

    /** Right to left, a hinge through the middle keeps what the node holds on the right. */
    @Test
    fun right_to_left_it_keeps_to_the_right() = runComposeUiTest {
        var content = Rect.Zero
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                PantrixWindowFrame(duo(density, hingeAt = 340.dp), Modifier.size(500.dp, 300.dp)) {
                    Box(Modifier.size(300.dp, 100.dp).keepClearOfFolds()) {
                        Box(Modifier.fillMaxSize().onGloballyPositioned { content = it.boundsInRoot() })
                    }
                }
            }
        }
        waitForIdle()
        val px = with(density) { 1.dp.toPx() }
        // Right to left the 300dp node stands at the frame's right edge, from 200 to 500dp, and the hinge from 340 to
        // 360dp runs through its middle: what it holds keeps to the right of it.
        assertEquals(Rect(360 * px, 0f, 500 * px, 100 * px), content)
    }

    /** A hinge from [from] to [to] pixels across, upright and hiding its strip. */
    private fun upright(
        from: Float,
        to: Float
    ) = WindowFold(
        bounds = Rect(from, 0f, to, 1000f),
        orientation = FoldOrientation.Vertical,
        isHalfOpened = false,
        isSeparating = true,
        isOccluding = true
    )

    /** A hinge from [from] to [to] pixels down, lying across and hiding its strip. */
    private fun across(
        from: Float,
        to: Float
    ) = WindowFold(
        bounds = Rect(0f, from, 1000f, to),
        orientation = FoldOrientation.Horizontal,
        isHalfOpened = false,
        isSeparating = true,
        isOccluding = true
    )

    /** A window of two screens side by side, the hinge between them 20dp wide from [hingeAt]. */
    private fun duo(
        density: Density,
        hingeAt: Dp = 220.dp
    ): PantrixWindow = with(density) {
        val hinge = WindowFold(
            bounds = Rect(hingeAt.toPx(), 0f, (hingeAt + 20.dp).toPx(), 300.dp.toPx()),
            orientation = FoldOrientation.Vertical,
            isHalfOpened = false,
            isSeparating = true,
            isOccluding = true
        )
        PantrixWindow(DpSize(500.dp, 300.dp), posture = WindowPosture(listOf(hinge)))
    }
}
