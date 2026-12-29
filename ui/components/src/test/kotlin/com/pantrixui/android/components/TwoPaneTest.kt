package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.assertTopPositionInRootIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.common.FirstPane
import com.pantrixui.android.components.container.common.PaneSpans
import com.pantrixui.android.components.container.common.Span
import com.pantrixui.android.components.container.common.clearStrip
import com.pantrixui.android.components.container.common.twoPaneSpans
import com.pantrixui.android.components.container.twopane.PaneSize
import com.pantrixui.android.components.container.twopane.PantrixTwoPane
import com.pantrixui.android.components.container.twopane.TwoPaneOrientation
import com.pantrixui.android.foundation.adaptive.FoldOrientation
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindowFrame
import com.pantrixui.android.foundation.adaptive.WindowFold
import com.pantrixui.android.foundation.adaptive.WindowPosture
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/**
 * Two panes share their room by a share or a size of the first's own with a gap between them, and meet at a fold
 * that divides the room the way they stand, each on one side of the strip it keeps clear. Beside each other in a
 * language read from right to left, the first is at the end.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TwoPaneTest {
    @Test
    fun a_share_is_of_the_room_past_the_gap() {
        assertEquals(
            PaneSpans(first = Span(0, 192), second = Span(208, 400)),
            twoPaneSpans(length = 400, firstSize = FirstPane.Share(0.5f), gap = 16, fold = null, reversed = false)
        )
        assertEquals(
            PaneSpans(first = Span(0, 115), second = Span(131, 400)),
            twoPaneSpans(length = 400, firstSize = FirstPane.Share(0.3f), gap = 16, fold = null, reversed = false)
        )
    }

    /** A size of its own larger than the room gives the first pane all there is past the gap, and the second none. */
    @Test
    fun a_size_of_its_own_is_kept_to_the_room() {
        assertEquals(
            PaneSpans(first = Span(0, 120), second = Span(136, 400)),
            twoPaneSpans(length = 400, firstSize = FirstPane.Pixels(120), gap = 16, fold = null, reversed = false)
        )
        assertEquals(
            PaneSpans(first = Span(0, 384), second = Span(400, 400)),
            twoPaneSpans(length = 400, firstSize = FirstPane.Pixels(900), gap = 16, fold = null, reversed = false)
        )
    }

    @Test
    fun reversed_the_first_is_at_the_end() {
        assertEquals(
            PaneSpans(first = Span(280, 400), second = Span(0, 264)),
            twoPaneSpans(length = 400, firstSize = FirstPane.Pixels(120), gap = 16, fold = null, reversed = true)
        )
    }

    /** A fold says where the panes meet, whatever the first was to take; reversed, the first is past it. */
    @Test
    fun a_fold_is_where_they_meet() {
        val fold = Span(140, 160)
        assertEquals(
            PaneSpans(first = Span(0, 140), second = Span(160, 400)),
            twoPaneSpans(length = 400, firstSize = FirstPane.Pixels(300), gap = 16, fold = fold, reversed = false)
        )
        assertEquals(
            PaneSpans(first = Span(160, 400), second = Span(0, 140)),
            twoPaneSpans(length = 400, firstSize = FirstPane.Share(0.2f), gap = 16, fold = fold, reversed = true)
        )
        // A strip reaching past the room's end is kept to it.
        assertEquals(
            PaneSpans(first = Span(0, 390), second = Span(400, 400)),
            twoPaneSpans(
                length = 400,
                firstSize = FirstPane.Share(0.5f),
                gap = 0,
                fold = Span(390, 420),
                reversed = false
            )
        )
    }

    /**
     * A strip that ends inside a pixel keeps that pixel clear: a fold in the middle of a window of an odd width leaves
     * its two sides as wide as each other, and neither reaches into the strip.
     */
    @Test
    fun a_strip_keeps_clear_every_pixel_it_covers() {
        assertEquals(Span(455, 496), clearStrip(455.5f, 495.5f))
        assertEquals(Span(140, 160), clearStrip(140f, 160f))
        val fold = clearStrip(455.5f, 495.5f)
        val spans =
            twoPaneSpans(length = 951, firstSize = FirstPane.Share(0.5f), gap = 0, fold = fold, reversed = false)
        assertEquals(spans.first.length, spans.second.length)
    }

    @Test
    fun the_panes_share_the_room_beside_each_other() = runComposeUiTest {
        setContent {
            TestTheme {
                Panes(Modifier.size(400.dp, 200.dp), firstSize = PaneSize.Fraction(0.5f), gap = 16.dp)
            }
        }
        onNodeWithTag("first").assertLeftPositionInRootIsEqualTo(0.dp).assertWidthIsEqualTo(192.dp)
            .assertHeightIsEqualTo(200.dp)
        onNodeWithTag("second").assertLeftPositionInRootIsEqualTo(208.dp).assertWidthIsEqualTo(192.dp)
            .assertHeightIsEqualTo(200.dp)
    }

    @Test
    fun stacked_the_first_is_above() = runComposeUiTest {
        setContent {
            TestTheme {
                Panes(
                    Modifier.size(300.dp, 400.dp),
                    orientation = TwoPaneOrientation.Stacked,
                    firstSize = PaneSize.Fixed(60.dp),
                    gap = 16.dp
                )
            }
        }
        onNodeWithTag("first").assertTopPositionInRootIsEqualTo(0.dp).assertHeightIsEqualTo(60.dp)
            .assertWidthIsEqualTo(300.dp)
        onNodeWithTag("second").assertTopPositionInRootIsEqualTo(76.dp).assertHeightIsEqualTo(324.dp)
    }

    /** Read from right to left, the first pane is on the right; one above the other, nothing changes. */
    @Test
    fun right_to_left_the_first_is_on_the_right() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Column {
                        Panes(Modifier.size(400.dp, 100.dp), firstSize = PaneSize.Fixed(100.dp), gap = 20.dp)
                        Panes(
                            Modifier.size(400.dp, 100.dp),
                            orientation = TwoPaneOrientation.Stacked,
                            firstSize = PaneSize.Fixed(30.dp),
                            gap = 10.dp,
                            tags = "stacked"
                        )
                    }
                }
            }
        }
        onNodeWithTag("first").assertLeftPositionInRootIsEqualTo(300.dp).assertWidthIsEqualTo(100.dp)
        onNodeWithTag("second").assertLeftPositionInRootIsEqualTo(0.dp).assertWidthIsEqualTo(280.dp)
        onNodeWithTag("stacked_first").assertTopPositionInRootIsEqualTo(100.dp).assertLeftPositionInRootIsEqualTo(0.dp)
        onNodeWithTag("stacked_second").assertTopPositionInRootIsEqualTo(140.dp)
    }

    /** Held like a book, the panes meet at the fold, the strip kept clear between them; the share is not used. */
    @Test
    fun beside_each_other_they_meet_at_an_upright_fold() = runComposeUiTest {
        setContent {
            TestTheme {
                Book(foldAt = 150.dp, margin = 10.dp) {
                    Panes(Modifier.size(400.dp, 200.dp), firstSize = PaneSize.Fraction(0.8f), gap = 16.dp)
                }
            }
        }
        onNodeWithTag("first").assertLeftPositionInRootIsEqualTo(0.dp).assertWidthIsEqualTo(140.dp)
        onNodeWithTag("second").assertLeftPositionInRootIsEqualTo(160.dp).assertWidthIsEqualTo(240.dp)
    }

    /** A fold places the panes itself: a pair that asks for its size has no handle where one divides the room. */
    @Test
    fun a_fold_that_divides_the_room_leaves_no_handle() = runComposeUiTest {
        setContent {
            TestTheme {
                Book(foldAt = 150.dp, margin = 10.dp) {
                    Panes(Modifier.size(400.dp, 200.dp), gap = 16.dp, tags = "book", onChange = {})
                }
            }
        }
        onNodeWithTag("book_first").assertWidthIsEqualTo(140.dp)
        assertEquals(0, onAllNodes(hasTestTag("TwoPaneHandle_book")).fetchSemanticsNodes().size)
    }

    /** The fold stays where it is on the screen: read from right to left, the first pane is on its other side. */
    @Test
    fun right_to_left_the_first_is_past_the_fold() = runComposeUiTest {
        setContent {
            TestTheme {
                Book(foldAt = 150.dp, margin = 10.dp) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Panes(Modifier.size(400.dp, 200.dp), gap = 16.dp)
                    }
                }
            }
        }
        onNodeWithTag("first").assertLeftPositionInRootIsEqualTo(160.dp).assertWidthIsEqualTo(240.dp)
        onNodeWithTag("second").assertLeftPositionInRootIsEqualTo(0.dp).assertWidthIsEqualTo(140.dp)
    }

    /**
     * A fold lying across divides panes one above the other, measured from where the pair is: here 100dp below the
     * window's top. It does not divide panes beside each other.
     */
    @Test
    fun one_above_the_other_they_meet_at_a_fold_lying_across() = runComposeUiTest {
        setContent {
            TestTheme {
                Book(foldAt = 250.dp, margin = 0.dp, orientation = FoldOrientation.Horizontal) {
                    Box {
                        Panes(
                            Modifier.offset(y = 100.dp).size(400.dp, 300.dp),
                            orientation = TwoPaneOrientation.Stacked,
                            gap = 16.dp,
                            tags = "stacked"
                        )
                        Panes(Modifier.size(400.dp, 300.dp), gap = 16.dp)
                    }
                }
            }
        }
        onNodeWithTag("stacked_first").assertTopPositionInRootIsEqualTo(100.dp).assertHeightIsEqualTo(150.dp)
        onNodeWithTag("stacked_second").assertTopPositionInRootIsEqualTo(250.dp).assertHeightIsEqualTo(150.dp)
        onNodeWithTag("first").assertWidthIsEqualTo(192.dp)
    }

    /** A fold opened flat divides nothing, and one past the pair's room is not in it: the share goes. */
    @Test
    fun a_fold_that_divides_nothing_here_is_not_used() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Book(foldAt = 150.dp, margin = 10.dp, separating = false) {
                        Panes(Modifier.size(400.dp, 100.dp), gap = 16.dp, tags = "flat")
                    }
                    Book(foldAt = 450.dp, margin = 10.dp) {
                        Panes(Modifier.size(400.dp, 100.dp), gap = 16.dp, tags = "past")
                    }
                }
            }
        }
        onNodeWithTag("flat_first").assertWidthIsEqualTo(192.dp)
        onNodeWithTag("past_first").assertWidthIsEqualTo(192.dp)
    }

    /** In a room of no bounded height, the pair is as tall as the taller pane. */
    @Test
    fun an_unbounded_height_takes_the_taller_pane() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.size(400.dp, 600.dp).verticalScroll(rememberScrollState())) {
                    PantrixTwoPane(
                        first = { Box(Modifier.testTag("first").fillMaxWidth().height(80.dp)) },
                        second = { Box(Modifier.testTag("second").fillMaxWidth().height(120.dp)) },
                        modifier = Modifier.fillMaxWidth(),
                        gap = 0.dp,
                        tagKey = "pair"
                    )
                }
            }
        }
        onNodeWithTag("TwoPane_pair").assertHeightIsEqualTo(120.dp)
        onNodeWithTag("first").assertHeightIsEqualTo(80.dp)
    }

    /** Along the split the room is to be bounded: there is nothing to share otherwise. */
    @Test
    fun a_room_unbounded_along_the_split_is_refused() = runComposeUiTest {
        assertFailsWith<IllegalStateException> {
            setContent {
                TestTheme {
                    Box(Modifier.size(400.dp, 300.dp).verticalScroll(rememberScrollState())) {
                        PantrixTwoPane(
                            first = { Box(Modifier.size(10.dp)) },
                            second = { Box(Modifier.size(10.dp)) },
                            orientation = TwoPaneOrientation.Stacked
                        )
                    }
                }
            }
        }
    }

    /** The gap is the layout's gutter unless given. */
    @Test
    fun the_gap_is_the_layout_s_gutter() = runComposeUiTest {
        var gutter = 0.dp
        setContent {
            TestTheme {
                gutter = PantrixTheme.layout.gutter
                PantrixTwoPane(
                    first = { Box(Modifier.testTag("first").fillMaxSize()) },
                    second = { Box(Modifier.testTag("second").fillMaxSize()) },
                    modifier = Modifier.size(400.dp, 100.dp),
                    firstSize = PaneSize.Fixed(100.dp)
                )
            }
        }
        onNodeWithTag("second").assertLeftPositionInRootIsEqualTo(100.dp + gutter)
    }

    @Test
    fun a_share_is_between_0_and_1() {
        assertFailsWith<IllegalArgumentException> { PaneSize.Fraction(1.5f) }
        assertFailsWith<IllegalArgumentException> { PaneSize.Fraction(-0.1f) }
    }

    /**
     * What a pane holds is told the pane as its window, as in the scaffolds of panes: what lays itself out by the
     * window's class goes by the room it has. The posture stays the window's.
     */
    @Test
    fun each_pane_is_told_its_room_as_its_window() = runComposeUiTest {
        val told = mutableMapOf<String, String>()
        setContent {
            TestTheme {
                Book(foldAt = 100.dp, margin = 0.dp, separating = false) {
                    PantrixTwoPane(
                        first = { WindowTold { told["first"] = it } },
                        second = { WindowTold { told["second"] = it } },
                        modifier = Modifier.requiredSize(1000.dp, 300.dp),
                        firstSize = PaneSize.Fixed(300.dp),
                        gap = 0.dp
                    )
                }
            }
        }
        waitForIdle()
        assertEquals(mapOf("first" to "Compact 300 1", "second" to "Medium 700 1"), told)
    }

    /** A pair that fills the window tells its panes the rooms they get from the first on, and no others before. */
    @Test
    fun a_pair_that_fills_the_window_tells_its_panes_their_rooms_at_once() = runComposeUiTest {
        val told = mutableListOf<String>()
        setContent {
            TestTheme {
                Book(foldAt = 200.dp, margin = 0.dp, separating = false) {
                    PantrixTwoPane(
                        first = { WindowTold { told += "first $it" } },
                        second = { WindowTold { told += "second $it" } },
                        modifier = Modifier.size(400.dp),
                        firstSize = PaneSize.Fixed(120.dp),
                        gap = 20.dp
                    )
                }
            }
        }
        waitForIdle()
        assertEquals(listOf("first Compact 120 1", "second Compact 260 1"), told)
    }

    /** So does a pair that meets at the window's fold, whichever side of it the first pane is on. */
    @Test
    fun a_pair_that_meets_at_a_fold_tells_its_panes_their_rooms_at_once() = runComposeUiTest {
        val told = mutableListOf<String>()
        setContent {
            TestTheme {
                Book(foldAt = 150.dp, margin = 10.dp) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        PantrixTwoPane(
                            first = { WindowTold { told += "first $it" } },
                            second = { WindowTold { told += "second $it" } },
                            modifier = Modifier.size(400.dp),
                            gap = 16.dp
                        )
                    }
                }
            }
        }
        waitForIdle()
        assertEquals(listOf("first Compact 240 1", "second Compact 140 1"), told)
    }

    /**
     * As the window is made larger and the handle is dragged, a pane of a pair as wide as the window is never laid out
     * by another width than its own, though the pair is not as tall as the window: a bar stands over it.
     */
    @Test
    fun a_pair_as_wide_as_the_window_follows_it_with_no_frame_between() = runComposeUiTest {
        var window by mutableStateOf(DpSize(500.dp, 400.dp))
        var share by mutableStateOf(0.5f)
        val laidOut = mutableListOf<Pair<Int, Int>>()
        setContent {
            TestTheme {
                PantrixWindowFrame(PantrixWindow(window), Modifier.requiredSize(window)) {
                    PantrixTwoPane(
                        first = { LaidOutByTheWindow { told, room -> laidOut += told to room } },
                        second = {},
                        modifier = Modifier.fillMaxWidth().height(300.dp),
                        firstSize = PaneSize.Fraction(share),
                        gap = 0.dp
                    )
                }
            }
        }
        waitForIdle()
        window = DpSize(1400.dp, 400.dp)
        waitForIdle()
        share = 0.25f
        waitForIdle()
        assertEquals(listOf(250, 700, 350), laidOut.map { it.second }.distinct())
        assertEquals(emptyList(), laidOut.filter { (told, room) -> told != room })
    }

    /** A pane of a pair that takes a part of the window is told each room it gets, where no size is known either. */
    @Test
    fun a_pane_made_larger_is_told_its_new_room() = runComposeUiTest {
        var window by mutableStateOf(DpSize(400.dp, 400.dp))
        var firstSize by mutableStateOf(120.dp)
        var told = ""
        setContent {
            TestTheme {
                key(window) {
                    PantrixWindowFrame(PantrixWindow(window)) {
                        PantrixTwoPane(
                            first = {},
                            second = { WindowTold { told = it } },
                            modifier = Modifier.requiredSize(1000.dp, 300.dp),
                            firstSize = PaneSize.Fixed(firstSize),
                            gap = 0.dp
                        )
                    }
                }
            }
        }
        for (size in listOf(window, DpSize.Zero, DpSize.Unspecified, DpSize(400.dp, Dp.Infinity))) {
            window = size
            firstSize = 120.dp
            waitForIdle()
            assertEquals("Expanded 880 0", told, "$size")
            firstSize = 700.dp
            waitForIdle()
            assertEquals("Compact 300 0", told, "$size")
        }
    }

    /** In a page that scrolls a pane has no end to its height, as a box in it has none. */
    @Test
    fun in_a_room_of_no_bounded_height_a_pane_is_told_none() = runComposeUiTest {
        var told: DpSize? = null
        setContent {
            TestTheme {
                Box(Modifier.size(400.dp, 600.dp).verticalScroll(rememberScrollState())) {
                    PantrixTwoPane(
                        first = {
                            val size = PantrixTheme.window.size
                            SideEffect { told = size }
                            Box(Modifier.height(80.dp))
                        },
                        second = {},
                        gap = 0.dp
                    )
                }
            }
        }
        waitForIdle()
        assertEquals(DpSize(200.dp, Dp.Infinity), told)
    }

    /**
     * A pair asked how tall it would be before it is laid out, as in a row that makes what it holds one height, answers
     * with its taller pane, and its panes are told the rooms they are laid out in and not the one it was asked in.
     */
    @Test
    fun a_pair_asked_its_height_before_it_is_laid_out_answers() = runComposeUiTest {
        var told: DpSize? = null
        setContent {
            TestTheme {
                Box(Modifier.width(300.dp).height(IntrinsicSize.Min)) {
                    PantrixTwoPane(
                        first = { Box(Modifier.fillMaxWidth().height(80.dp)) },
                        second = {
                            val size = PantrixTheme.window.size
                            SideEffect { told = size }
                            Box(Modifier.testTag("second").fillMaxSize())
                        },
                        gap = 0.dp
                    )
                }
            }
        }
        onNodeWithTag("second").assertHeightIsEqualTo(80.dp).assertWidthIsEqualTo(150.dp)
        assertEquals(DpSize(150.dp, 80.dp), told)
    }

    /** A pair asked how tall it would be in another room, once it is measured, goes on telling the room it is in. */
    @Test
    fun a_pair_asked_its_height_in_another_room_tells_the_one_it_is_in() = runComposeUiTest {
        var told = 0.dp
        setContent {
            TestTheme {
                // Inside the size, which would answer by itself and leave the pair unasked.
                val asked = Modifier.size(300.dp, 80.dp).layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    measurable.minIntrinsicHeight(100.dp.roundToPx())
                    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
                }
                PantrixTwoPane(
                    first = {
                        val width = PantrixTheme.window.size.width
                        SideEffect { told = width }
                    },
                    second = {},
                    modifier = asked,
                    gap = 0.dp
                )
            }
        }
        waitForIdle()
        assertEquals(150.dp, told)
    }

    /** Lays itself out by the window it is told: says the width it was told and the one it is measured in, in dp. */
    @Composable
    private fun LaidOutByTheWindow(say: (told: Int, room: Int) -> Unit) {
        val told = PantrixTheme.window.size.width.value.roundToInt()
        Box(
            Modifier.fillMaxSize().layout { measurable, constraints ->
                say(told, constraints.maxWidth.toDp().value.roundToInt())
                val placeable = measurable.measure(constraints)
                layout(placeable.width, placeable.height) { placeable.place(0, 0) }
            }
        )
    }

    /** Says the width class, the width and the number of folds of the window as it is told here. */
    @Composable
    private fun WindowTold(say: (String) -> Unit) {
        val window = PantrixTheme.window
        val words = "${window.widthClass} ${window.size.width.value.toInt()} ${window.posture.folds.size}"
        SideEffect { say(words) }
    }

    /** Two panes tagged `<tags>_first` and `<tags>_second`, or `first` and `second`, each filling its pane. */
    @Composable
    private fun Panes(
        modifier: Modifier,
        orientation: TwoPaneOrientation = TwoPaneOrientation.SideBySide,
        firstSize: PaneSize = PaneSize.Fraction(0.5f),
        gap: Dp,
        tags: String? = null,
        onChange: ((PaneSize) -> Unit)? = null
    ) {
        val prefix = tags?.let { "${it}_" }.orEmpty()
        PantrixTwoPane(
            first = { Box(Modifier.testTag("${prefix}first").fillMaxSize()) },
            second = { Box(Modifier.testTag("${prefix}second").fillMaxSize()) },
            modifier = modifier,
            orientation = orientation,
            firstSize = firstSize,
            gap = gap,
            tagKey = tags,
            onFirstSizeChange = onChange
        )
    }

    /**
     * A 400 by 400 dp window with a fold [foldAt] in, half open and dividing the window unless not [separating], with
     * [margin] kept clear on each side; the frame starts where it is placed.
     */
    @Composable
    private fun Book(
        foldAt: Dp,
        margin: Dp,
        orientation: FoldOrientation = FoldOrientation.Vertical,
        separating: Boolean = true,
        content: @Composable () -> Unit
    ) {
        val density = LocalDensity.current
        val window = foldedWindow(density, foldAt, margin, orientation, separating)
        PantrixWindowFrame(window, Modifier.width(400.dp), content)
    }

    private fun foldedWindow(
        density: Density,
        foldAt: Dp,
        margin: Dp,
        orientation: FoldOrientation,
        separating: Boolean
    ): PantrixWindow = with(density) {
        val at = foldAt.toPx()
        val side = 400.dp.toPx()
        val clear = margin.toPx()
        val vertical = orientation == FoldOrientation.Vertical
        // A fold in one screen is a line; a hinge between two screens is as wide as the strip it hides.
        val bounds = if (vertical) Rect(at - clear, 0f, at + clear, side) else Rect(0f, at - clear, side, at + clear)
        val fold = WindowFold(
            bounds = bounds,
            orientation = orientation,
            isHalfOpened = true,
            isSeparating = separating,
            isOccluding = clear > 0f
        )
        PantrixWindow(DpSize(400.dp, 400.dp), posture = WindowPosture(listOf(fold)))
    }
}
