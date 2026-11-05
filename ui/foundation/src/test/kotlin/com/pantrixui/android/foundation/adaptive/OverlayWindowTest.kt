package com.pantrixui.android.foundation.adaptive

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

/**
 * The window an overlay opened here is shown over: the app's or a frame's, never a pane's room; where it is, drawn
 * smaller or not; its folds there; and where the overlay is opened from.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class OverlayWindowTest {
    /** The last press in the window is where an overlay opens from, in the window's pixels. */
    @Test
    fun a_press_is_where_an_overlay_opens_from() = runComposeUiTest {
        lateinit var overlay: OverlayWindow
        setContent {
            PantrixTheme {
                Box(Modifier.size(400.dp, 300.dp)) { overlay = rememberOverlayWindow() }
            }
        }
        waitForIdle()
        assertNull(overlay.openedFrom())
        onRoot().performTouchInput {
            down(Offset(120f, 80f))
            up()
        }
        assertEquals(Offset(120f, 80f), overlay.openedFrom())
        onRoot().performTouchInput {
            down(Offset(30f, 200f))
            up()
        }
        assertEquals(Offset(30f, 200f), overlay.openedFrom())
    }

    /** A key pressed after the press says the user is at the control that has the focus: its middle. */
    @Test
    fun after_a_key_it_is_the_focused_control() = runComposeUiTest {
        lateinit var overlay: OverlayWindow
        lateinit var density: Density
        val control = FocusRequester()
        setContent {
            density = LocalDensity.current
            PantrixTheme {
                Box(Modifier.size(400.dp, 300.dp)) {
                    overlay = rememberOverlayWindow()
                    Box(
                        Modifier
                            .offset(x = 200.dp, y = 100.dp)
                            .size(60.dp, 40.dp)
                            .testTag(CONTROL)
                            .focusRequester(control)
                            .focusable()
                    )
                }
            }
        }
        onRoot().performTouchInput {
            down(Offset(10f, 10f))
            up()
        }
        runOnIdle { control.requestFocus() }
        onRoot().performKeyInput { pressKey(Key.ShiftLeft) }
        val middle = with(density) { Offset(230.dp.toPx(), 120.dp.toPx()) }
        assertEquals(middle, overlay.openedFrom())
        // A press after the key is where the next one opens from again.
        onRoot().performTouchInput {
            down(Offset(15f, 25f))
            up()
        }
        assertEquals(Offset(15f, 25f), overlay.openedFrom())
    }

    /** Inside a frame the overlay's window is the frame: its window, its bounds in the app's window, its fold. */
    @Test
    fun in_a_frame_it_is_the_frame() = runComposeUiTest {
        lateinit var overlay: OverlayWindow
        lateinit var given: PantrixWindow
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            given = bookWindow(density)
            PantrixTheme {
                Box(Modifier.padding(start = 30.dp, top = 40.dp)) {
                    PantrixWindowFrame(given, Modifier.size(400.dp, 300.dp)) { overlay = rememberOverlayWindow() }
                }
            }
        }
        waitForIdle()
        val px = with(density) { 1.dp.toPx() }
        assertSame(given, overlay.window)
        assertEquals(Rect(30 * px, 40 * px, 430 * px, 340 * px), overlay.frame)
        assertEquals(1f, overlay.scale)
        assertEquals(Rect(230 * px, 40 * px, 230 * px, 340 * px), overlay.folds.single().bounds)
    }

    /** A frame drawn smaller draws its overlays as much smaller, and its fold where it is drawn. */
    @Test
    fun a_frame_drawn_smaller_tells_its_scale() = runComposeUiTest {
        lateinit var overlay: OverlayWindow
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            val smaller = Modifier.graphicsLayer {
                scaleX = 0.5f
                scaleY = 0.5f
                transformOrigin = TransformOrigin(0f, 0f)
            }
            PantrixTheme {
                PantrixWindowFrame(bookWindow(density), Modifier.size(400.dp, 300.dp).then(smaller)) {
                    overlay = rememberOverlayWindow()
                }
            }
        }
        waitForIdle()
        val px = with(density) { 1.dp.toPx() }
        assertEquals(0.5f, overlay.scale)
        assertEquals(Rect(0f, 0f, 200 * px, 150 * px), overlay.frame)
        assertEquals(Rect(100 * px, 0f, 100 * px, 150 * px), overlay.folds.single().bounds)
    }

    /**
     * A press, then a key at a control that lets the focus go before the overlay opens: with nothing focused, the press
     * is where it opens from.
     */
    @Test
    fun a_key_with_nothing_focused_now_leaves_the_press() = runComposeUiTest {
        lateinit var overlay: OverlayWindow
        lateinit var focusManager: FocusManager
        val control = FocusRequester()
        setContent {
            focusManager = LocalFocusManager.current
            PantrixTheme {
                Box(Modifier.size(400.dp, 300.dp)) {
                    overlay = rememberOverlayWindow()
                    Box(Modifier.size(60.dp).focusRequester(control).focusable())
                }
            }
        }
        onRoot().performTouchInput {
            down(Offset(40f, 60f))
            up()
        }
        runOnIdle { control.requestFocus() }
        onRoot().performKeyInput { pressKey(Key.ShiftLeft) }
        runOnIdle { focusManager.clearFocus() }
        waitForIdle()
        assertEquals(Offset(40f, 60f), overlay.openedFrom())
    }

    /** A control focused by the app, with nothing pressed and no key, is not where the user is. */
    @Test
    fun a_focus_no_one_gave_is_not_where_it_opens_from() = runComposeUiTest {
        lateinit var overlay: OverlayWindow
        val control = FocusRequester()
        setContent {
            PantrixTheme {
                Box(Modifier.size(400.dp, 300.dp)) {
                    overlay = rememberOverlayWindow()
                    Box(Modifier.size(60.dp).focusRequester(control).focusable())
                }
            }
        }
        runOnIdle { control.requestFocus() }
        waitForIdle()
        assertNull(overlay.openedFrom())
    }

    /** Over the app's window the folds are the window's own, where they are in it. */
    @Test
    fun over_the_app_s_window_the_folds_are_its_own() = runComposeUiTest {
        lateinit var overlay: OverlayWindow
        lateinit var book: PantrixWindow
        setContent {
            book = bookWindow(LocalDensity.current)
            PantrixTheme(window = book) { overlay = rememberOverlayWindow() }
        }
        waitForIdle()
        assertNull(overlay.frame)
        assertEquals(book.posture.folds, overlay.folds)
    }

    /**
     * A frame partly out of view is the part in view, and its folds stay where they are in the frame: a fold that lies
     * across is moved down by where the frame's top is.
     */
    @Test
    fun a_frame_partly_out_of_view_is_the_part_in_view() = runComposeUiTest {
        lateinit var overlay: OverlayWindow
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            PantrixTheme {
                // A page 120dp tall that scrolls, the frame 300dp tall in it.
                Column(Modifier.padding(top = 40.dp).size(400.dp, 120.dp).verticalScroll(rememberScrollState())) {
                    PantrixWindowFrame(tableWindow(density), Modifier.size(400.dp, 300.dp)) {
                        overlay = rememberOverlayWindow()
                    }
                }
            }
        }
        waitForIdle()
        val px = with(density) { 1.dp.toPx() }
        assertEquals(Rect(0f, 40 * px, 400 * px, 160 * px), overlay.frame)
        assertEquals(Rect(0f, 190 * px, 400 * px, 190 * px), overlay.folds.single().bounds)
    }

    /** A frame wholly out of view is where it is, all of it: there is no part in view to keep to. */
    @Test
    fun a_frame_wholly_out_of_view_is_where_it_is() = runComposeUiTest {
        lateinit var overlay: OverlayWindow
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            PantrixTheme {
                // A page 100dp tall that scrolls, the frame below what it shows.
                Column(Modifier.size(400.dp, 100.dp).verticalScroll(rememberScrollState())) {
                    Box(Modifier.size(400.dp, 200.dp))
                    PantrixWindowFrame(bookWindow(density), Modifier.size(400.dp, 300.dp)) {
                        overlay = rememberOverlayWindow()
                    }
                }
            }
        }
        waitForIdle()
        val px = with(density) { 1.dp.toPx() }
        assertEquals(Rect(0f, 200 * px, 400 * px, 500 * px), overlay.frame)
    }

    /** The room a layout tells a pane as its window is not an overlay's: it is shown over the app's window. */
    @Test
    fun a_pane_s_room_is_not_its_window() = runComposeUiTest {
        lateinit var overlay: OverlayWindow
        lateinit var themes: PantrixWindow
        setContent {
            PantrixTheme {
                themes = PantrixTheme.window
                val pane = PantrixWindow(DpSize(200.dp, 300.dp))
                CompositionLocalProvider(LocalPantrixWindow provides pane) { overlay = rememberOverlayWindow() }
            }
        }
        waitForIdle()
        assertSame(themes, overlay.window)
        assertNull(overlay.frame)
        assertEquals(emptyList(), overlay.folds)
    }

    /**
     * A layout that splits at a fold, in a dialog opened inside a frame, finds the fold by the screen: the dialog's
     * nodes are in no layout the frame is in.
     */
    @Test
    fun a_dialog_over_a_frame_finds_the_frame_s_fold() = runComposeUiTest {
        var folds: List<WindowFold> = emptyList()
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            PantrixWindowFrame(bookWindow(density), Modifier.size(400.dp, 300.dp)) {
                Dialog(onDismissRequest = {}, properties = DialogProperties(usePlatformDefaultWidth = false)) {
                    val inNode = rememberFoldsInNode()
                    Box(Modifier.fillMaxSize().then(inNode.modifier)) { folds = inNode.folds }
                }
            }
        }
        waitForIdle()
        // The dialog fills the window, and the frame is at its corner: the fold is where it is in the frame.
        assertEquals(with(density) { 200.dp.toPx() }, folds.single().bounds.left)
    }

    /** A window of 400 by 300dp on a table, its fold 150dp down. */
    private fun tableWindow(density: Density): PantrixWindow = with(density) {
        val y = 150.dp.toPx()
        val fold = WindowFold(
            bounds = Rect(0f, y, 400.dp.toPx(), y),
            orientation = FoldOrientation.Horizontal,
            isHalfOpened = true,
            isSeparating = true,
            isOccluding = false
        )
        PantrixWindow(DpSize(400.dp, 300.dp), posture = WindowPosture(listOf(fold)))
    }

    /** A window of 400 by 300dp held like a book, its fold 200dp in. */
    private fun bookWindow(density: Density): PantrixWindow = with(density) {
        val x = 200.dp.toPx()
        val bottom = 300.dp.toPx()
        val fold = WindowFold(
            bounds = Rect(x, 0f, x, bottom),
            orientation = FoldOrientation.Vertical,
            isHalfOpened = true,
            isSeparating = true,
            isOccluding = false
        )
        PantrixWindow(DpSize(400.dp, 300.dp), posture = WindowPosture(listOf(fold)))
    }

    private companion object {
        const val CONTROL = "control"
    }
}
