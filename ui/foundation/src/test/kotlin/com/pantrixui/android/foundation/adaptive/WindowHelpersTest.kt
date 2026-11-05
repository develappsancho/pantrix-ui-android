package com.pantrixui.android.foundation.adaptive

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The window's helpers: the questions and the picks a screen writes most often, each one a name for something the
 * window already tells.
 *
 * - `isNarrow` and `isShort` are the two states of a phone, held upright and on its side.
 * - `byPosture` picks a value by how the device is folded, as `byWidth` and `byHeight` pick one by the classes.
 * - `responsive` is `byWidth` of the theme's window in one word.
 * - `rememberWindowIsAtLeast` asks about a width of the screen's own, and its reader is composed again only when the
 *   window crosses that width.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class WindowHelpersTest {
    @Test
    fun a_phone_held_upright_is_narrow_and_one_on_its_side_is_short() {
        val upright = PantrixWindow(DpSize(402.dp, 874.dp))
        assertTrue(upright.isNarrow)
        assertFalse(upright.isShort)

        val onItsSide = PantrixWindow(DpSize(874.dp, 402.dp))
        assertFalse(onItsSide.isNarrow)
        assertTrue(onItsSide.isShort)

        val wide = PantrixWindow(DpSize(1300.dp, 900.dp))
        assertFalse(wide.isNarrow)
        assertFalse(wide.isShort)
    }

    /** Narrow is the Compact width and short the Compact height, by the breakpoints the window is classed with. */
    @Test
    fun narrow_ends_where_the_medium_width_begins_and_short_where_the_medium_height_does() {
        assertTrue(windowOf(width = 599.9.dp).isNarrow)
        assertFalse(windowOf(width = 600.dp).isNarrow)
        assertTrue(windowOf(height = 479.9.dp).isShort)
        assertFalse(windowOf(height = 480.dp).isShort)

        val own = PantrixBreakpoints(medium = 640.dp, heightMedium = 400.dp)
        val window = PantrixWindow(DpSize(620.dp, 402.dp), breakpoints = own)
        assertTrue(window.isNarrow)
        assertFalse(window.isShort)
    }

    /** A window of no size is Compact both ways, so it reads as narrow and short: the size says so. */
    @Test
    fun a_window_of_no_size_reads_as_narrow_and_short() {
        for (none in listOf(DpSize.Zero, DpSize.Unspecified)) {
            val window = PantrixWindow(none)
            assertTrue(window.isNarrow, "$none")
            assertTrue(window.isShort, "$none")
        }
    }

    @Test
    fun a_value_is_picked_by_the_posture() {
        val flat = windowOf()
        val openedFlat = windowOf(posture = WindowPosture(listOf(fold(FoldOrientation.Vertical, isHalfOpened = false))))
        val book = windowOf(posture = WindowPosture(listOf(fold(FoldOrientation.Vertical))))
        val table = windowOf(posture = WindowPosture(listOf(fold(FoldOrientation.Horizontal))))
        assertEquals(
            listOf("flat", "flat", "book", "table"),
            listOf(flat, openedFlat, book, table).map { it.byPosture(flat = "flat", book = "book", tabletop = "table") }
        )
    }

    @Test
    fun a_posture_left_out_takes_the_flat_value() {
        val book = windowOf(posture = WindowPosture(listOf(fold(FoldOrientation.Vertical))))
        val table = windowOf(posture = WindowPosture(listOf(fold(FoldOrientation.Horizontal))))
        assertEquals(1, book.byPosture(flat = 1))
        assertEquals(1, table.byPosture(flat = 1))
        assertEquals(1, table.byPosture(flat = 1, book = 2))
        assertEquals(2, book.byPosture(flat = 1, book = 2))
        assertEquals(1, book.byPosture(flat = 1, tabletop = 3))
        assertEquals(3, table.byPosture(flat = 1, tabletop = 3))
    }

    /** A device with two folds, one each way, is held both like a book and like a laptop: it is taken as a book. */
    @Test
    fun a_window_folded_both_ways_is_taken_as_a_book() {
        val both = WindowPosture(listOf(fold(FoldOrientation.Horizontal), fold(FoldOrientation.Vertical)))
        assertEquals("book", windowOf(posture = both).byPosture(flat = "flat", book = "book", tabletop = "table"))
    }

    @Test
    fun responsive_is_the_value_of_the_width_of_the_theme_s_window() = runComposeUiTest {
        val picked = mutableMapOf<Dp, String>()
        val margins = mutableMapOf<Dp, Int>()
        val panes = mutableMapOf<Dp, Int>()
        setContent {
            widths.forEach { width ->
                PantrixTheme(window = windowOf(width = width)) {
                    picked[width] = responsive("compact", "medium", "expanded", "large", "extraLarge")
                    margins[width] = responsive(compact = 16, medium = 24, large = 32)
                    panes[width] = responsive(compact = 1, expanded = 2)
                }
            }
        }
        assertEquals(listOf("compact", "medium", "expanded", "large", "extraLarge"), widths.map { picked[it] })
        // A class left out takes the value of the class below it.
        assertEquals(listOf(16, 24, 24, 32, 32), widths.map { margins[it] })
        assertEquals(listOf(1, 1, 2, 2, 2), widths.map { panes[it] })
    }

    @Test
    fun a_reader_of_responsive_is_composed_again_only_when_the_class_changes() = runComposeUiTest {
        val info = ResizableWindowInfo(DpSize(700.dp, 800.dp))
        val composed = mutableListOf<Int>()
        setContent {
            CompositionLocalProvider(LocalWindowInfo provides info) {
                PantrixTheme { ResponsiveReader(onComposed = { composed += it }) }
            }
        }
        waitForIdle()
        assertEquals(listOf(4), composed)

        for (width in 701..839 step 23) {
            info.size = DpSize(width.dp, 800.dp)
            waitForIdle()
        }
        assertEquals(listOf(4), composed, "composed again while the class stood")

        info.size = DpSize(500.dp, 800.dp)
        waitForIdle()
        assertEquals(listOf(4, 2), composed)
    }

    @Test
    fun responsive_answers_outside_a_theme_too() = runComposeUiTest {
        val info = ResizableWindowInfo(DpSize(1300.dp, 800.dp))
        var columns: Int? = null
        setContent {
            CompositionLocalProvider(LocalWindowInfo provides info) {
                columns = responsive(compact = 2, medium = 4, large = 6)
            }
        }
        assertEquals(6, columns)
    }

    @Test
    fun the_window_is_at_least_a_width_from_that_width_on() = runComposeUiTest {
        val answers = mutableMapOf<Dp, Boolean>()
        val asked = listOf(999.9.dp, 1000.dp, 1000.1.dp, 1700.dp)
        setContent {
            asked.forEach { width ->
                PantrixTheme(window = windowOf(width = width)) { answers[width] = rememberWindowIsAtLeast(1000.dp) }
            }
        }
        assertEquals(listOf(false, true, true, true), asked.map { answers[it] })
    }

    /**
     * What the helper is for: `window.size.width >= 1000.dp` asks the same and its reader is composed again at every
     * size. This reader is composed again only as the window crosses the width, either way.
     */
    @Test
    fun the_reader_is_composed_again_only_as_the_window_crosses_the_width() = runComposeUiTest {
        val info = ResizableWindowInfo(DpSize(900.dp, 800.dp))
        val composed = mutableListOf<Boolean>()
        setContent {
            CompositionLocalProvider(LocalWindowInfo provides info) {
                PantrixTheme { AtLeastReader(width = 1000.dp, onComposed = { composed += it }) }
            }
        }
        waitForIdle()
        assertEquals(listOf(false), composed)

        for (width in listOf(930, 960, 999)) {
            info.size = DpSize(width.dp, 800.dp)
            waitForIdle()
        }
        assertEquals(listOf(false), composed, "composed again below the width")

        info.size = DpSize(1000.dp, 800.dp)
        waitForIdle()
        assertEquals(listOf(false, true), composed)

        for (width in listOf(1001, 1200, 1700)) {
            info.size = DpSize(width.dp, 800.dp)
            waitForIdle()
        }
        assertEquals(listOf(false, true), composed, "composed again above the width")

        info.size = DpSize(999.dp, 800.dp)
        waitForIdle()
        assertEquals(listOf(false, true, false), composed)
    }

    /** An unspecified width is NaN, which `Dp` compares as equal to every width: it must not pass for a wide window. */
    @Test
    fun a_window_of_no_known_size_is_at_least_no_width() = runComposeUiTest {
        val answers = mutableListOf<Boolean>()
        setContent {
            for (unknown in listOf(DpSize.Unspecified, DpSize.Zero)) {
                PantrixTheme(window = PantrixWindow(unknown)) { answers += rememberWindowIsAtLeast(1000.dp) }
            }
        }
        assertEquals(listOf(false, false), answers)
    }

    /** A window given to the theme and then replaced, as a preview that steps through sizes does. */
    @Test
    fun the_answer_follows_a_window_that_is_replaced() = runComposeUiTest {
        var window by mutableStateOf(windowOf(width = 900.dp))
        var atLeast: Boolean? = null
        setContent {
            PantrixTheme(window = window) { atLeast = rememberWindowIsAtLeast(1000.dp) }
        }
        assertEquals(false, atLeast)

        window = windowOf(width = 1100.dp)
        waitForIdle()
        assertEquals(true, atLeast)
    }

    @Test
    fun the_width_asked_about_can_change() = runComposeUiTest {
        var width by mutableStateOf(1000.dp)
        var atLeast: Boolean? = null
        setContent {
            PantrixTheme(window = windowOf(width = 900.dp)) { atLeast = rememberWindowIsAtLeast(width) }
        }
        assertEquals(false, atLeast)

        width = 800.dp
        waitForIdle()
        assertEquals(true, atLeast)
    }

    /** One width in each class, narrowest first. */
    private val widths = listOf(400.dp, 700.dp, 900.dp, 1300.dp, 1700.dp)

    private fun windowOf(
        width: Dp = 700.dp,
        height: Dp = 700.dp,
        posture: WindowPosture = WindowPosture.Flat
    ): PantrixWindow = PantrixWindow(DpSize(width, height), posture)

    /** A fold through the middle of a window 700 pixels each way; half opened unless told, it separates the window. */
    private fun fold(
        orientation: FoldOrientation,
        isHalfOpened: Boolean = true
    ): WindowFold = WindowFold(
        bounds = when (orientation) {
            FoldOrientation.Vertical -> Rect(left = 350f, top = 0f, right = 350f, bottom = 700f)
            FoldOrientation.Horizontal -> Rect(left = 0f, top = 350f, right = 700f, bottom = 350f)
        },
        orientation = orientation,
        isHalfOpened = isHalfOpened,
        isSeparating = isHalfOpened,
        isOccluding = false
    )
}

/** Tells [onComposed] the columns it picked each time it is composed: two in a narrow window, four from Medium on. */
@Composable
private fun ResponsiveReader(onComposed: (Int) -> Unit) {
    val columns = responsive(compact = 2, medium = 4)
    SideEffect { onComposed(columns) }
}

/** Tells [onComposed] whether the window is at least [width] wide each time it is composed. */
@Composable
private fun AtLeastReader(
    width: Dp,
    onComposed: (Boolean) -> Unit
) {
    val atLeast = rememberWindowIsAtLeast(width)
    SideEffect { onComposed(atLeast) }
}
