package com.pantrixui.android.foundation.adaptive

import android.app.Activity
import android.content.Context
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import androidx.window.layout.WindowLayoutInfo
import androidx.window.testing.layout.FoldingFeature
import androidx.window.testing.layout.TestWindowLayoutInfo
import androidx.window.testing.layout.WindowLayoutInfoPublisherRule
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import android.graphics.Rect as AndroidRect

/**
 * The postures a layout is written for: a half-opened fold standing upright is a book, one lying across is a table,
 * and a fold opened flat is a screen like any other. The theme's posture comes from the folds Jetpack WindowManager
 * tells.
 *
 * Those folds are published by the test, as a foldable would report them: the inner screen of a book-like foldable,
 * 2208 pixels by 1840, with its fold down the middle, and the same screen turned.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class WindowPostureTest {
    @get:Rule
    val layouts = WindowLayoutInfoPublisherRule()

    @Test
    fun a_window_with_no_fold_is_flat() {
        val posture = WindowPosture.Flat
        assertEquals(WindowPosture(), posture)
        assertTrue(posture.folds.isEmpty())
        assertFalse(posture.isBook)
        assertFalse(posture.isTabletop)
        assertNull(posture.separatingFold)
    }

    @Test
    fun a_half_opened_fold_standing_upright_is_a_book() {
        val hinge = fold(FoldOrientation.Vertical, isHalfOpened = true)
        val posture = WindowPosture(listOf(hinge))
        assertTrue(posture.isBook)
        assertFalse(posture.isTabletop)
        assertEquals(hinge, posture.separatingFold)
    }

    @Test
    fun a_half_opened_fold_lying_across_is_a_table() {
        val hinge = fold(FoldOrientation.Horizontal, isHalfOpened = true)
        val posture = WindowPosture(listOf(hinge))
        assertTrue(posture.isTabletop)
        assertFalse(posture.isBook)
        assertEquals(hinge, posture.separatingFold)
    }

    /** Opened flat, the screen is one piece whichever way its fold runs: nothing has to keep clear of it. */
    @Test
    fun a_fold_opened_flat_is_neither_and_separates_nothing() {
        for (orientation in FoldOrientation.entries) {
            val posture = WindowPosture(listOf(fold(orientation, isHalfOpened = false)))
            assertFalse(posture.isBook, "$orientation")
            assertFalse(posture.isTabletop, "$orientation")
            assertNull(posture.separatingFold, "$orientation")
            assertEquals(1, posture.folds.size)
        }
    }

    /** Two screens joined by a hinge are two pieces even when the device lies flat. */
    @Test
    fun a_hinge_between_two_screens_separates_them_even_when_flat() {
        val hinge = fold(FoldOrientation.Vertical, isHalfOpened = false, isSeparating = true, isOccluding = true)
        val posture = WindowPosture(listOf(hinge))
        assertFalse(posture.isBook)
        assertEquals(hinge, posture.separatingFold)
    }

    @Test
    fun postures_with_the_same_folds_are_equal() {
        val one = WindowPosture(listOf(fold(FoldOrientation.Horizontal, isHalfOpened = true)))
        val other = WindowPosture(listOf(fold(FoldOrientation.Horizontal, isHalfOpened = true)))
        assertEquals(one, other)
        assertEquals(one.hashCode(), other.hashCode())
    }

    @Test
    fun a_device_that_tells_no_fold_is_flat() = runComposeUiTest {
        var posture: WindowPosture? = null
        setContent {
            PantrixTheme(darkTheme = false) { posture = PantrixTheme.window.posture }
        }
        waitForIdle()
        assertEquals(WindowPosture.Flat, posture)
    }

    @Test
    fun the_posture_follows_the_device_as_it_is_folded() = runComposeUiTest {
        var posture: WindowPosture? = null
        setContent {
            PantrixTheme(darkTheme = false) { posture = PantrixTheme.window.posture }
        }
        waitForIdle()

        layouts.overrideWindowLayoutInfo(TestWindowLayoutInfo(listOf(foldUpright(FoldingFeature.State.HALF_OPENED))))
        waitForIdle()
        assertTrue(posture?.isBook == true, "half open with the fold upright is a book: $posture")
        assertEquals(Rect(1104f, 0f, 1104f, 1840f), posture?.separatingFold?.bounds)

        layouts.overrideWindowLayoutInfo(TestWindowLayoutInfo(listOf(foldUpright(FoldingFeature.State.FLAT))))
        waitForIdle()
        assertFalse(posture?.isBook == true, "opened flat is no book: $posture")
        assertNull(posture?.separatingFold, "a fold opened flat separates nothing")
        assertEquals(1, posture?.folds?.size)

        layouts.overrideWindowLayoutInfo(TestWindowLayoutInfo(emptyList()))
        waitForIdle()
        assertEquals(WindowPosture.Flat, posture)
    }

    @Test
    fun a_half_opened_fold_lying_across_as_the_device_tells_it_is_a_table() {
        val feature = FoldingFeature(
            windowBounds = AndroidRect(0, 0, 1840, 2208),
            state = FoldingFeature.State.HALF_OPENED,
            orientation = FoldingFeature.Orientation.HORIZONTAL
        )
        val posture = TestWindowLayoutInfo(listOf(feature)).toWindowPosture()
        assertTrue(posture.isTabletop)
        assertFalse(posture.isBook)
        assertEquals(
            WindowFold(
                bounds = Rect(0f, 1104f, 1840f, 1104f),
                orientation = FoldOrientation.Horizontal,
                isHalfOpened = true,
                isSeparating = true,
                isOccluding = false
            ),
            posture.separatingFold
        )
    }

    /** Two screens joined by a hinge: the hinge hides a strip, and separates the window at any angle. */
    @Test
    fun a_hinge_between_two_screens_separates_them_when_flat_too() {
        val hinge = FoldingFeature(
            windowBounds = AndroidRect(0, 0, 2784, 1800),
            size = 84,
            state = FoldingFeature.State.FLAT,
            orientation = FoldingFeature.Orientation.VERTICAL
        )
        val fold = hinge.toWindowFold()
        assertEquals(Rect(1350f, 0f, 1434f, 1800f), fold.bounds)
        assertEquals(FoldOrientation.Vertical, fold.orientation)
        assertFalse(fold.isHalfOpened)
        assertTrue(fold.isSeparating)
        assertTrue(fold.isOccluding)
    }

    /** From window extensions 9 on a device tells its folds at once, and the first composition is laid out by them. */
    @Test
    fun the_fold_is_told_at_once_where_the_device_can_tell_it() {
        val tracker = TellsAtOnce(TestWindowLayoutInfo(listOf(foldUpright(FoldingFeature.State.HALF_OPENED))))
        val posture = tracker.currentWindowPosture(RuntimeEnvironment.getApplication(), extensionVersion = 9)
        assertTrue(posture.isBook, "the fold told at once is a book: $posture")
    }

    /** What the device tells at once is what the first composition reads; what it reports later follows. */
    @Test
    fun the_first_composition_has_the_fold_told_at_once() = runComposeUiTest {
        val book = TestWindowLayoutInfo(listOf(foldUpright(FoldingFeature.State.HALF_OPENED))).toWindowPosture()
        val flat = TestWindowLayoutInfo(listOf(foldUpright(FoldingFeature.State.FLAT))).toWindowPosture()
        val changes = MutableSharedFlow<WindowPosture>(extraBufferCapacity = 1)
        val source = WindowPostureSource(current = book, changes = changes)
        val composed = mutableListOf<WindowPosture>()
        setContent { composed += source.collectPosture() }
        waitForIdle()
        assertEquals(listOf(book), composed)

        changes.tryEmit(flat)
        waitForIdle()
        assertEquals(listOf(book, flat), composed)
    }

    @Test
    fun an_older_device_is_not_asked_and_starts_flat() {
        val tracker = TellsAtOnce(TestWindowLayoutInfo(listOf(foldUpright(FoldingFeature.State.HALF_OPENED))))
        val posture = tracker.currentWindowPosture(RuntimeEnvironment.getApplication(), extensionVersion = 8)
        assertEquals(WindowPosture.Flat, posture)
        assertEquals(0, tracker.asked, "a device below extensions 9 throws when asked")
    }

    /** A tracker a test puts in place answers with an error, and a device may refuse: neither stops the content. */
    @Test
    fun a_tracker_with_no_answer_starts_flat() {
        val context = RuntimeEnvironment.getApplication()
        assertEquals(WindowPosture.Flat, TellsLater().currentWindowPosture(context, extensionVersion = 9))
        assertEquals(WindowPosture.Flat, Refuses().currentWindowPosture(context, extensionVersion = 9))
    }

    /** The fold of the inner screen, held upright in [state], as the device tells it. */
    private fun foldUpright(state: FoldingFeature.State): FoldingFeature = FoldingFeature(
        windowBounds = AndroidRect(0, 0, 2208, 1840),
        state = state,
        orientation = FoldingFeature.Orientation.VERTICAL
    )

    /**
     * A fold through the middle of a foldable's inner screen, 2208 pixels by 1840, and of the same screen turned. One
     * that is half opened separates the window.
     */
    private fun fold(
        orientation: FoldOrientation,
        isHalfOpened: Boolean,
        isSeparating: Boolean = isHalfOpened,
        isOccluding: Boolean = false
    ): WindowFold = WindowFold(
        bounds = when (orientation) {
            FoldOrientation.Vertical -> Rect(left = 1104f, top = 0f, right = 1104f, bottom = 1840f)
            FoldOrientation.Horizontal -> Rect(left = 0f, top = 1104f, right = 1840f, bottom = 1104f)
        },
        orientation = orientation,
        isHalfOpened = isHalfOpened,
        isSeparating = isSeparating,
        isOccluding = isOccluding
    )
}

/** A tracker that answers at once with [layout], and counts how often it is asked. */
private class TellsAtOnce(private val layout: WindowLayoutInfo) : WindowInfoTracker {
    var asked = 0
        private set

    override fun windowLayoutInfo(activity: Activity): Flow<WindowLayoutInfo> = emptyFlow()

    override fun getCurrentWindowLayoutInfo(context: Context): WindowLayoutInfo {
        asked++
        return layout
    }
}

/** A tracker that reports through its flow only: asked for an answer at once, the interface's own is an error. */
private class TellsLater : WindowInfoTracker {
    override fun windowLayoutInfo(activity: Activity): Flow<WindowLayoutInfo> = emptyFlow()
}

/** A tracker on a device that turns out not to answer at once. */
private class Refuses : WindowInfoTracker {
    override fun windowLayoutInfo(activity: Activity): Flow<WindowLayoutInfo> = emptyFlow()

    override fun getCurrentWindowLayoutInfo(context: Context): WindowLayoutInfo =
        throw UnsupportedOperationException("This API requires extension version 9")
}
