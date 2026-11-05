package com.pantrixui.android.foundation.adaptive

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.assertTopPositionInRootIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.onNodeWithTag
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
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * `BoxWithPantrixWindow` tells its content the room the box is given, as a window is told: a component asks its own
 * box and not the window, since inside a narrow pane the window is still wide.
 *
 * The box is classed by the bounds the window in effect is classed by, so a product's own breakpoints reach its
 * components. A reader of the box's class is composed again only when the class changes, as a reader of the window's.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class BoxWithPantrixWindowTest {
    @Test
    fun the_content_is_told_the_room_of_the_box_and_not_the_window() = runComposeUiTest {
        var size: DpSize? = null
        var widthClass: WindowWidthClass? = null
        var heightClass: WindowHeightClass? = null
        setContent {
            PantrixTheme(window = WIDE_WINDOW) {
                BoxWithPantrixWindow(Modifier.size(320.dp, 500.dp)) { box ->
                    size = box.size
                    widthClass = box.widthClass
                    heightClass = box.heightClass
                }
            }
        }
        assertEquals(DpSize(320.dp, 500.dp), size)
        assertEquals(WindowWidthClass.Compact, widthClass)
        assertEquals(WindowHeightClass.Medium, heightClass)
    }

    /**
     * The room is the most the box may take, not the least and not what its content ends up taking: a box that may
     * be anything up to 700dp wide has a room of 700dp.
     */
    @Test
    fun the_room_is_the_most_the_box_may_take() = runComposeUiTest {
        var told: Told? = null
        setContent {
            PantrixTheme(window = WIDE_WINDOW) {
                BoxWithPantrixWindow(Modifier.widthIn(max = 700.dp).heightIn(max = 500.dp)) { box ->
                    told = box.told()
                    Box(Modifier.testTag("content").size(100.dp, 50.dp))
                }
            }
        }
        assertEquals(DpSize(700.dp, 500.dp), told?.size)
        assertEquals(WindowWidthClass.Medium, told?.widthClass)
        onNodeWithTag("content").assertWidthIsEqualTo(100.dp)
    }

    /**
     * One box in each class, and one on each side of a bound: the box is classed as a window of its size is. The
     * rooms are whole pixels, as a box is laid out in.
     */
    @Test
    fun a_box_has_the_classes_of_a_window_of_its_size() = runComposeUiTest {
        val rooms = listOf(
            DpSize(400.dp, 400.dp),
            DpSize(599.dp, 479.dp),
            DpSize(600.dp, 480.dp),
            DpSize(900.dp, 1000.dp),
            DpSize(1300.dp, 899.dp),
            DpSize(1700.dp, 900.dp)
        )
        val told = mutableMapOf<DpSize, Told>()
        setContent {
            PantrixTheme(window = WIDE_WINDOW) {
                rooms.forEach { room ->
                    // A required size is taken whatever room the test's own window has.
                    BoxWithPantrixWindow(Modifier.requiredSize(room)) { box -> told[room] = box.told() }
                }
            }
        }
        assertEquals(rooms.map { PantrixWindow(it).told() }, rooms.map { told[it] })
        assertEquals(
            listOf(
                "Compact Compact",
                "Compact Compact",
                "Medium Medium",
                "Expanded Expanded",
                "Large Medium",
                "ExtraLarge Expanded"
            ),
            rooms.map { "${told.getValue(it).widthClass} ${told.getValue(it).heightClass}" }
        )
    }

    @Test
    fun the_box_follows_the_room_as_it_changes() = runComposeUiTest {
        var width by mutableStateOf(320.dp)
        val told = mutableListOf<WindowWidthClass>()
        setContent {
            PantrixTheme(window = WIDE_WINDOW) {
                BoxWithPantrixWindow(Modifier.requiredWidth(width)) { box -> WidthClassReader(box) { told += it } }
            }
        }
        for (next in listOf(700.dp, 900.dp, 1300.dp, 1700.dp, 599.dp, 600.dp)) {
            width = next
            waitForIdle()
        }
        assertEquals(
            listOf(
                WindowWidthClass.Compact,
                WindowWidthClass.Medium,
                WindowWidthClass.Expanded,
                WindowWidthClass.Large,
                WindowWidthClass.ExtraLarge,
                WindowWidthClass.Compact,
                WindowWidthClass.Medium
            ),
            told
        )
    }

    /**
     * What the box is for beside `BoxWithConstraints`, whose content is composed again at every size: a reader of the
     * class is composed again only when the class changes.
     */
    @Test
    fun a_reader_of_the_class_is_composed_again_only_when_the_class_changes() = runComposeUiTest {
        var width by mutableStateOf(610.dp)
        val composed = mutableListOf<WindowWidthClass>()
        setContent {
            PantrixTheme(window = WIDE_WINDOW) {
                BoxWithPantrixWindow(Modifier.resizedTo { width }) { box -> WidthClassReader(box) { composed += it } }
            }
        }
        waitForIdle()
        assertEquals(listOf(WindowWidthClass.Medium), composed)

        for (next in 611..839 step 19) {
            width = next.dp
            waitForIdle()
        }
        assertEquals(listOf(WindowWidthClass.Medium), composed, "composed again while the class stood")

        width = 840.dp
        waitForIdle()
        assertEquals(listOf(WindowWidthClass.Medium, WindowWidthClass.Expanded), composed)
    }

    /**
     * The content itself is left alone as well while the class it read stands: it is not composed at every size, as
     * the content of `BoxWithConstraints` is.
     */
    @Test
    fun the_content_is_not_composed_again_while_the_class_it_read_stands() = runComposeUiTest {
        var width by mutableStateOf(610.dp)
        val composed = mutableListOf<WindowWidthClass>()
        setContent {
            PantrixTheme(window = WIDE_WINDOW) {
                BoxWithPantrixWindow(Modifier.resizedTo { width }) { box ->
                    val widthClass = box.widthClass
                    SideEffect { composed += widthClass }
                }
            }
        }
        waitForIdle()
        assertEquals(listOf(WindowWidthClass.Medium), composed)

        for (next in 611..839 step 19) {
            width = next.dp
            waitForIdle()
        }
        assertEquals(listOf(WindowWidthClass.Medium), composed, "composed again while the class stood")

        width = 500.dp
        waitForIdle()
        assertEquals(listOf(WindowWidthClass.Medium, WindowWidthClass.Compact), composed)
    }

    @Test
    fun a_reader_of_the_size_follows_every_change() = runComposeUiTest {
        var width by mutableStateOf(610.dp)
        val widths = mutableListOf<Dp>()
        setContent {
            PantrixTheme(window = WIDE_WINDOW) {
                BoxWithPantrixWindow(Modifier.resizedTo { width }) { box -> WidthReader(box) { widths += it } }
            }
        }
        for (next in listOf(620.dp, 630.dp)) {
            width = next
            waitForIdle()
        }
        assertEquals(listOf(610.dp, 620.dp, 630.dp), widths)
    }

    /** The box stays one object as its room changes, as the theme's window does: what is keyed by it stays keyed. */
    @Test
    fun the_box_is_one_window_while_its_room_changes() = runComposeUiTest {
        var width by mutableStateOf(320.dp)
        val boxes = mutableListOf<PantrixWindow>()
        val classes = mutableListOf<WindowWidthClass>()
        setContent {
            PantrixTheme(window = WIDE_WINDOW) {
                BoxWithPantrixWindow(Modifier.resizedTo { width }) { box ->
                    val widthClass = box.widthClass
                    SideEffect {
                        boxes += box
                        classes += widthClass
                    }
                }
            }
        }
        width = 900.dp
        waitForIdle()
        assertEquals(listOf(WindowWidthClass.Compact, WindowWidthClass.Expanded), classes)
        assertSame(boxes[0], boxes[1])
    }

    /** A product that classes its window by bounds of its own has its components classed by the same. */
    @Test
    fun the_box_is_classed_by_the_breakpoints_of_the_window_in_effect() = runComposeUiTest {
        val own = PantrixBreakpoints(medium = 400.dp, heightMedium = 300.dp)
        val told = mutableMapOf<String, Told>()
        setContent {
            // A window given to the theme, and the system's window classed by the same bounds.
            PantrixTheme(window = PantrixWindow(DpSize(1300.dp, 900.dp), breakpoints = own)) {
                BoxWithPantrixWindow(Modifier.size(450.dp, 350.dp)) { box -> told["given"] = box.told() }
            }
            PantrixTheme(window = rememberPantrixWindow(breakpoints = own)) {
                BoxWithPantrixWindow(Modifier.size(450.dp, 350.dp)) { box -> told["system"] = box.told() }
            }
            PantrixTheme(window = WIDE_WINDOW) {
                BoxWithPantrixWindow(Modifier.size(450.dp, 350.dp)) { box -> told["default"] = box.told() }
            }
        }
        for (themed in listOf("given", "system")) {
            assertEquals(WindowWidthClass.Medium, told.getValue(themed).widthClass, themed)
            assertEquals(WindowHeightClass.Medium, told.getValue(themed).heightClass, themed)
            assertEquals(own, told.getValue(themed).breakpoints, themed)
        }
        assertEquals(WindowWidthClass.Compact, told.getValue("default").widthClass)
        assertEquals(WindowHeightClass.Compact, told.getValue("default").heightClass)
        assertEquals(PantrixBreakpoints.Default, told.getValue("default").breakpoints)
    }

    @Test
    fun breakpoints_that_change_reach_the_box() = runComposeUiTest {
        var breakpoints by mutableStateOf(PantrixBreakpoints.Default)
        val told = mutableListOf<WindowWidthClass>()
        setContent {
            PantrixTheme(window = PantrixWindow(DpSize(1300.dp, 900.dp), breakpoints = breakpoints)) {
                BoxWithPantrixWindow(Modifier.size(450.dp, 350.dp)) { box -> WidthClassReader(box) { told += it } }
            }
        }
        breakpoints = PantrixBreakpoints(medium = 400.dp)
        waitForIdle()
        assertEquals(listOf(WindowWidthClass.Compact, WindowWidthClass.Medium), told)
    }

    /** A component whose layouts change at widths of its own gives the box those. */
    @Test
    fun the_box_can_be_classed_by_breakpoints_of_its_own() = runComposeUiTest {
        var widthClass: WindowWidthClass? = null
        var breakpoints: PantrixBreakpoints? = null
        val own = PantrixBreakpoints(medium = 300.dp)
        setContent {
            PantrixTheme(window = WIDE_WINDOW) {
                BoxWithPantrixWindow(Modifier.size(320.dp, 500.dp), breakpoints = own) { box ->
                    widthClass = box.widthClass
                    breakpoints = box.breakpoints
                }
            }
        }
        assertEquals(WindowWidthClass.Medium, widthClass)
        assertEquals(own, breakpoints)
    }

    /**
     * Inside a page that scrolls a box is given no end to its height: it is as tall as a window can be, and never
     * short. A component asks its box about the width and the window about the height.
     */
    @Test
    fun a_box_in_a_scrolling_page_has_no_end_to_its_height() = runComposeUiTest {
        var told: Told? = null
        var short: Boolean? = null
        setContent {
            PantrixTheme(window = PantrixWindow(DpSize(874.dp, 402.dp))) {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    BoxWithPantrixWindow(Modifier.requiredWidth(320.dp)) { box ->
                        told = box.told()
                        short = box.isShort
                    }
                }
            }
        }
        assertEquals(Dp.Infinity, told?.size?.height)
        assertEquals(WindowHeightClass.Expanded, told?.heightClass)
        assertEquals(false, short)
    }

    /** A box given no room is Compact, whatever the window around it is. */
    @Test
    fun a_box_given_no_room_is_narrow() = runComposeUiTest {
        var narrow: Boolean? = null
        setContent {
            PantrixTheme(window = WIDE_WINDOW) {
                BoxWithPantrixWindow(Modifier.size(0.dp)) { box -> narrow = box.isNarrow }
            }
        }
        assertEquals(true, narrow)
    }

    /** The fold is the window's: where it crosses the box is not known to the box, which is flat. */
    @Test
    fun the_box_is_flat_whatever_the_posture_of_the_window() = runComposeUiTest {
        val book = WindowPosture(
            listOf(
                WindowFold(
                    bounds = Rect(left = 650f, top = 0f, right = 650f, bottom = 900f),
                    orientation = FoldOrientation.Vertical,
                    isHalfOpened = true,
                    isSeparating = true,
                    isOccluding = false
                )
            )
        )
        var posture: WindowPosture? = null
        var windowIsBook: Boolean? = null
        setContent {
            PantrixTheme(window = PantrixWindow(DpSize(1300.dp, 900.dp), posture = book)) {
                BoxWithPantrixWindow(Modifier.size(320.dp, 500.dp)) { box ->
                    posture = box.posture
                    windowIsBook = PantrixTheme.window.posture.isBook
                }
            }
        }
        assertEquals(WindowPosture.Flat, posture)
        assertEquals(true, windowIsBook)
    }

    /** The box is the content's to ask; the window in effect stays the theme's, for `responsive` as well. */
    @Test
    fun the_window_in_effect_inside_the_box_is_still_the_theme_s() = runComposeUiTest {
        var ofWindow: String? = null
        var ofBox: String? = null
        var inEffect: PantrixWindow? = null
        setContent {
            PantrixTheme(window = WIDE_WINDOW) {
                BoxWithPantrixWindow(Modifier.size(320.dp, 500.dp)) { box ->
                    ofWindow = responsive(compact = "compact", large = "large")
                    ofBox = box.byWidth(compact = "compact", large = "large")
                    inEffect = PantrixTheme.window
                }
            }
        }
        assertEquals("large", ofWindow)
        assertEquals("compact", ofBox)
        assertEquals(WIDE_WINDOW, inEffect)
    }

    /** Handed on as the window in effect, the box is what everything inside asks, and a box inside takes its bounds. */
    @Test
    fun a_box_handed_on_is_the_window_its_content_asks() = runComposeUiTest {
        val own = PantrixBreakpoints(medium = 300.dp, expanded = 400.dp)
        var asked: String? = null
        var inner: WindowWidthClass? = null
        setContent {
            PantrixTheme(window = PantrixWindow(DpSize(1300.dp, 900.dp), breakpoints = own)) {
                BoxWithPantrixWindow(Modifier.size(320.dp, 500.dp)) { box ->
                    CompositionLocalProvider(LocalPantrixWindow provides box) {
                        asked = responsive(compact = "compact", medium = "medium", expanded = "expanded")
                        BoxWithPantrixWindow(Modifier.size(310.dp, 500.dp)) { innerBox -> inner = innerBox.widthClass }
                    }
                }
            }
        }
        assertEquals("medium", asked)
        assertEquals(WindowWidthClass.Medium, inner)
    }

    /** With no theme around, the box is classed by the default bounds, as the window is. */
    @Test
    fun outside_a_theme_the_box_is_classed_by_the_default_breakpoints() = runComposeUiTest {
        val info = ResizableWindowInfo(DpSize(1300.dp, 900.dp))
        var told: Told? = null
        setContent {
            CompositionLocalProvider(LocalWindowInfo provides info) {
                BoxWithPantrixWindow(Modifier.size(700.dp, 500.dp)) { box -> told = box.told() }
            }
        }
        assertEquals(WindowWidthClass.Medium, told?.widthClass)
        assertEquals(PantrixBreakpoints.Default, told?.breakpoints)
    }

    /** It is a box: it takes its modifier, and lays its content out by the alignment it is given. */
    @Test
    fun the_box_takes_its_modifier_and_aligns_its_content() = runComposeUiTest {
        setContent {
            PantrixTheme(window = WIDE_WINDOW) {
                BoxWithPantrixWindow(
                    modifier = Modifier.testTag("box").size(300.dp, 200.dp),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Box(Modifier.testTag("content").size(100.dp, 50.dp))
                }
            }
        }
        onNodeWithTag("box").assertWidthIsEqualTo(300.dp).assertHeightIsEqualTo(200.dp)
        onNodeWithTag("content")
            .assertLeftPositionInRootIsEqualTo(200.dp)
            .assertTopPositionInRootIsEqualTo(150.dp)
    }

    @Test
    fun the_least_size_of_the_box_reaches_its_content_when_asked() = runComposeUiTest {
        setContent {
            PantrixTheme(window = WIDE_WINDOW) {
                BoxWithPantrixWindow(Modifier.size(300.dp, 200.dp), propagateMinConstraints = true) {
                    Box(Modifier.testTag("filled"))
                }
                BoxWithPantrixWindow(Modifier.size(300.dp, 200.dp)) {
                    Box(Modifier.testTag("own"))
                }
            }
        }
        onNodeWithTag("filled").assertWidthIsEqualTo(300.dp).assertHeightIsEqualTo(200.dp)
        onNodeWithTag("own").assertWidthIsEqualTo(0.dp).assertHeightIsEqualTo(0.dp)
    }

    @Test
    fun a_window_tells_the_breakpoints_it_is_classed_by() {
        val own = PantrixBreakpoints(medium = 640.dp)
        assertEquals(own, PantrixWindow(DpSize(700.dp, 900.dp), breakpoints = own).breakpoints)
        assertEquals(PantrixBreakpoints.Default, PantrixWindow(DpSize(700.dp, 900.dp)).breakpoints)
        // The use of it: a size classed by hand, by the bounds of another window.
        val window = PantrixWindow(DpSize(1300.dp, 900.dp), breakpoints = own)
        assertFalse(PantrixWindow(DpSize(620.dp, 900.dp)).isNarrow)
        assertTrue(PantrixWindow(DpSize(620.dp, 900.dp), breakpoints = window.breakpoints).isNarrow)
    }

    @Test
    fun the_theme_s_window_tells_the_breakpoints_it_was_given() = runComposeUiTest {
        val own = PantrixBreakpoints(medium = 640.dp)
        val told = mutableMapOf<String, PantrixBreakpoints>()
        setContent {
            PantrixTheme { told["theme"] = PantrixTheme.window.breakpoints }
            PantrixTheme(window = rememberPantrixWindow(breakpoints = own)) {
                told["own"] = PantrixTheme.window.breakpoints
            }
            told["no theme"] = PantrixTheme.window.breakpoints
        }
        assertEquals(
            mapOf("theme" to PantrixBreakpoints.Default, "own" to own, "no theme" to PantrixBreakpoints.Default),
            told
        )
    }
}

/**
 * As wide as [width] says, whatever room there is, and read while measuring: a change of it lays the box out again
 * and composes nothing around it. That is how a box meets a window that is resized: its caller is not composed
 * again, the box is measured again.
 */
private fun Modifier.resizedTo(width: () -> Dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints.copy(minWidth = width().roundToPx(), maxWidth = width().roundToPx()))
    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
}

/** A window wider than every box in these tests: the box is told its own room, not this. */
private val WIDE_WINDOW = PantrixWindow(DpSize(1300.dp, 900.dp))

/**
 * What a window answers at this moment, each answer its own: the box goes on changing, and a window made again from
 * its size would class that size itself and hide a class the box had got wrong.
 */
private data class Told(
    val size: DpSize,
    val widthClass: WindowWidthClass,
    val heightClass: WindowHeightClass,
    val posture: WindowPosture,
    val breakpoints: PantrixBreakpoints
)

private fun PantrixWindow.told(): Told = Told(size, widthClass, heightClass, posture, breakpoints)

/** Tells [onComposed] the box's width class each time it is composed. */
@Composable
private fun WidthClassReader(
    box: PantrixWindow,
    onComposed: (WindowWidthClass) -> Unit
) {
    val widthClass = box.widthClass
    SideEffect { onComposed(widthClass) }
}

/** Tells [onComposed] the box's width each time it is composed. */
@Composable
private fun WidthReader(
    box: PantrixWindow,
    onComposed: (Dp) -> Unit
) {
    val width = box.size.width
    SideEffect { onComposed(width) }
}
