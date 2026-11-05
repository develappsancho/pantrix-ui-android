package com.pantrixui.android.foundation.adaptive

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * How many panes a window has room for, and where a window's folds are in a node: in the window the app is in, in a
 * frame that draws a window of its own, and in a frame drawn smaller.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PanesTest {
    /** One pane up to Medium, two from Expanded on, three from Large on, and never more than the layout has. */
    @Test
    fun the_width_says_how_many_panes() {
        assertEquals(1, window(width = 400).paneCount())
        assertEquals(1, window(width = 700).paneCount())
        assertEquals(2, window(width = 900).paneCount())
        assertEquals(2, window(width = 1300).paneCount())
        assertEquals(3, window(width = 1300).paneCount(maxPanes = 3))
        assertEquals(3, window(width = 1700).paneCount(maxPanes = 3))
        assertEquals(2, window(width = 900).paneCount(maxPanes = 3))
        assertEquals(1, window(width = 1700).paneCount(maxPanes = 1))
    }

    /** A fold held like a book gives two panes at any width; one lying across, and one that divides nothing, none. */
    @Test
    fun an_upright_fold_that_divides_the_window_gives_two() {
        val upright = fold(FoldOrientation.Vertical, halfOpened = true, separating = true)
        assertEquals(2, window(width = 400, upright).paneCount())
        assertEquals(1, window(width = 400, upright).paneCount(maxPanes = 1))
        assertEquals(3, window(width = 1300, upright).paneCount(maxPanes = 3))
        // A hinge between two screens divides the window opened flat too.
        val hinge = fold(FoldOrientation.Vertical, halfOpened = false, separating = true)
        assertEquals(2, window(width = 400, hinge).paneCount())
        // On a table the fold lies across: the panes beside each other go by the width.
        val across = fold(FoldOrientation.Horizontal, halfOpened = true, separating = true)
        assertEquals(1, window(width = 700, across).paneCount())
        // Opened flat, a fold divides nothing.
        val flat = fold(FoldOrientation.Vertical, halfOpened = false, separating = false)
        assertEquals(1, window(width = 400, flat).paneCount())
    }

    @Test
    fun a_layout_has_at_least_one_pane() {
        assertFailsWith<IllegalArgumentException> { window(width = 400).paneCount(maxPanes = 0) }
    }

    /** The content of a frame is told the frame's window, and its folds are where they are in the frame. */
    @Test
    fun a_frame_is_a_window_of_its_own() = runComposeUiTest {
        var told: PantrixWindow? = null
        var folds: List<WindowFold> = emptyList()
        lateinit var given: PantrixWindow
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            given = bookWindow(density, width = 400, height = 300, foldAt = 200)
            Box(Modifier.padding(start = 30.dp, top = 40.dp)) {
                PantrixWindowFrame(given, Modifier.size(400.dp, 300.dp)) {
                    told = LocalPantrixWindow.current
                    val inNode = rememberFoldsInNode()
                    Box(Modifier.offset(x = 50.dp, y = 20.dp).size(300.dp, 100.dp).then(inNode.modifier)) {
                        folds = inNode.folds
                    }
                }
            }
        }
        waitForIdle()
        assertSame(given, told)
        // The frame's padding outside it is not counted: the fold is 150dp into the node, which starts 50dp in.
        val px = with(density) { 1.dp.toPx() }
        assertEquals(Rect(150 * px, -20 * px, 150 * px, 280 * px), folds.single().bounds)
    }

    /** A node the fold runs past has none, and so has one whose edge the fold runs along. */
    @Test
    fun a_node_the_fold_does_not_cross_has_none() = runComposeUiTest {
        var past: List<WindowFold>? = null
        var along: List<WindowFold>? = null
        var through: WindowFold? = null
        setContent {
            val book = bookWindow(LocalDensity.current, width = 400, height = 300, foldAt = 200)
            PantrixWindowFrame(book, Modifier.size(400.dp, 300.dp)) {
                val first = rememberFoldsInNode()
                Box(Modifier.size(150.dp, 100.dp).then(first.modifier)) { past = first.folds }
                val second = rememberFoldsInNode()
                Box(Modifier.size(200.dp, 100.dp).then(second.modifier)) { along = second.folds }
                val third = rememberFoldsInNode()
                Box(Modifier.size(201.dp, 100.dp).then(third.modifier)) { through = third.separatingFold }
            }
        }
        waitForIdle()
        assertEquals(emptyList(), past)
        assertEquals(emptyList(), along)
        assertTrue(through?.isSeparating == true)
    }

    /** A frame with no window of its own leaves the content in the window, and the folds where they were. */
    @Test
    fun a_frame_with_no_window_passes_the_one_it_is_in() = runComposeUiTest {
        var folds: List<WindowFold> = emptyList()
        var told: PantrixWindow? = null
        lateinit var outer: PantrixWindow
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            outer = bookWindow(density, width = 400, height = 300, foldAt = 200)
            PantrixWindowFrame(outer, Modifier.size(400.dp, 300.dp)) {
                PantrixWindowFrame(window = null, modifier = Modifier.padding(start = 100.dp)) {
                    told = LocalPantrixWindow.current
                    val inNode = rememberFoldsInNode()
                    Box(Modifier.size(200.dp, 100.dp).then(inNode.modifier)) { folds = inNode.folds }
                }
            }
        }
        waitForIdle()
        assertSame(outer, told)
        // Measured from the outer frame: the node starts 100dp into it.
        assertEquals(with(density) { 100.dp.toPx() }, folds.single().bounds.left)
    }

    /**
     * A frame drawn smaller, as a catalogue draws a wide window in a narrow card, keeps the folds where they are in
     * its content: the layer scales the fold with what is drawn.
     */
    @Test
    fun a_frame_drawn_smaller_keeps_the_folds_in_its_content() = runComposeUiTest {
        var folds: List<WindowFold> = emptyList()
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            val book = bookWindow(density, width = 400, height = 300, foldAt = 200)
            val smaller = Modifier.graphicsLayer {
                scaleX = 0.5f
                scaleY = 0.5f
                transformOrigin = TransformOrigin(0f, 0f)
            }
            PantrixWindowFrame(book, Modifier.size(400.dp, 300.dp).then(smaller)) {
                val inNode = rememberFoldsInNode()
                Box(Modifier.offset(x = 100.dp).size(200.dp, 100.dp).then(inNode.modifier)) { folds = inNode.folds }
            }
        }
        waitForIdle()
        assertEquals(with(density) { 100.dp.toPx() }, folds.single().bounds.left)
    }

    /** Outside a frame the folds are the app's window's, measured from where the node is in that window. */
    @Test
    fun in_the_app_s_window_the_folds_follow_the_node() = runComposeUiTest {
        var at by mutableStateOf(40)
        var folds: List<WindowFold> = emptyList()
        var left = 0f
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            val book = bookWindow(density, width = 400, height = 300, foldAt = 200)
            val inNode = rememberFoldsInNode(book)
            Box(
                Modifier
                    .offset { IntOffset(at.dp.roundToPx(), 0) }
                    .size(300.dp, 100.dp)
                    .then(inNode.modifier)
                    .onGloballyPositioned { left = it.positionInWindow().x }
            ) {
                folds = inNode.folds
            }
        }
        waitForIdle()
        val fold = with(density) { 200.dp.toPx() }
        assertEquals(fold - left, folds.single().bounds.left)
        val before = left
        at = 120
        waitForIdle()
        assertEquals(with(density) { 80.dp.toPx() }, left - before)
        assertEquals(fold - left, folds.single().bounds.left)
    }

    /** A window with no fold has no fold in any node, and none divides it. */
    @Test
    fun a_flat_window_has_no_fold_in_a_node() = runComposeUiTest {
        var separating: WindowFold? = WindowFold(Rect.Zero, FoldOrientation.Vertical, true, true, false)
        setContent {
            PantrixWindowFrame(window(width = 400), Modifier.size(400.dp, 300.dp)) {
                val inNode = rememberFoldsInNode()
                Box(Modifier.size(300.dp, 100.dp).then(inNode.modifier)) { separating = inNode.separatingFold }
            }
        }
        waitForIdle()
        assertNull(separating)
    }

    private fun window(
        width: Int,
        vararg folds: WindowFold
    ): PantrixWindow = PantrixWindow(DpSize(width.dp, 800.dp), posture = WindowPosture(folds.toList()))

    private fun fold(
        orientation: FoldOrientation,
        halfOpened: Boolean,
        separating: Boolean
    ) = WindowFold(
        bounds = Rect(200f, 0f, 200f, 800f),
        orientation = orientation,
        isHalfOpened = halfOpened,
        isSeparating = separating,
        isOccluding = false
    )

    /** A window of [width] by [height] dp held like a book, its fold [foldAt] dp in. */
    private fun bookWindow(
        density: Density,
        width: Int,
        height: Int,
        foldAt: Int
    ): PantrixWindow = with(density) {
        val x = foldAt.dp.toPx()
        val bottom = height.dp.toPx()
        val fold = WindowFold(
            bounds = Rect(x, 0f, x, bottom),
            orientation = FoldOrientation.Vertical,
            isHalfOpened = true,
            isSeparating = true,
            isOccluding = false
        )
        PantrixWindow(DpSize(width.dp, height.dp), posture = WindowPosture(listOf(fold)))
    }
}
