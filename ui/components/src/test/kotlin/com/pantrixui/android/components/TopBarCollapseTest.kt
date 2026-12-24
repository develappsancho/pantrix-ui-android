package com.pantrixui.android.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.ScrollWheel
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toSize
import com.pantrixui.android.components.container.topbar.PantrixTopBar
import com.pantrixui.android.components.container.topbar.PantrixTopBarState
import com.pantrixui.android.components.container.topbar.TopBarStyle
import com.pantrixui.android.components.container.topbar.TopBarTitleAlignment
import com.pantrixui.android.components.container.topbar.bandTitleAlpha
import com.pantrixui.android.components.container.topbar.rememberPantrixTopBarState
import com.pantrixui.android.components.container.topbar.rowTitleAlpha
import com.pantrixui.android.components.container.topbar.topBarScroll
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.foundation.token.style.ProvidePantrixStyles
import com.pantrixui.android.foundation.token.style.pantrixStyles
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A top bar with a state has a collapsing title: large in a band under the row while the bar is open, and in the row
 * once the content under it has scrolled the band shut. The bar collapses before the content moves, opens again only
 * at the content's top, and goes on to the nearer of its two heights when a scroll leaves it between them.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every way the bar collapses: by a scroll, a fling, its state and its large title.
class TopBarCollapseTest {
    @Test
    fun a_state_starts_open_and_keeps_its_fraction_between_none_and_all() {
        assertEquals(0f, PantrixTopBarState().collapsedFraction, "a state that is told nothing")
        assertEquals(listOf(0.4f, 1f, 0f), listOf(0.4f, 2f, -1f).map { PantrixTopBarState(it).collapsedFraction })
        val state = PantrixTopBarState()
        state.collapsedFraction = 0.25f
        assertEquals(0.25f, state.collapsedFraction)
        state.collapsedFraction = 1.5f
        assertEquals(1f, state.collapsedFraction, "set past all of it")
        state.collapsedFraction = -0.5f
        assertEquals(0f, state.collapsedFraction, "set under none of it")
    }

    /** Content on its way up closes the band first, and is given only what the band could not take. */
    @Test
    fun content_going_up_collapses_the_bar_before_it_moves() {
        val state = PantrixTopBarState().apply { collapseRange = RANGE }
        assertEquals(Offset(0f, -30f), state.before(-30f), "what the bar takes of a first move")
        assertEquals(0.3f, state.collapsedFraction, TINY)
        assertEquals(-70f, state.before(-100f).y, TINY, "what it takes of a move past its range")
        assertEquals(1f, state.collapsedFraction)
        assertEquals(Offset.Zero, state.before(-10f), "what a collapsed bar takes")
    }

    /**
     * Content on its way down keeps all of its scroll: the bar opens with what is left over, which content has only
     * at its top, so a large title does not come back in the middle of a list.
     */
    @Test
    fun content_going_down_opens_the_bar_only_with_what_the_content_leaves() {
        val state = PantrixTopBarState(collapsedFraction = 1f).apply { collapseRange = RANGE }
        assertEquals(Offset.Zero, state.before(40f), "what the bar takes before the content has moved")
        assertEquals(Offset.Zero, state.after(left = 0f), "what it takes when the content used all of the scroll")
        assertEquals(1f, state.collapsedFraction)
        assertEquals(Offset(0f, 25f), state.after(left = 25f), "what it takes of what the content left")
        assertEquals(0.75f, state.collapsedFraction, TINY)
        assertEquals(75f, state.after(left = 100f).y, TINY, "what it takes of more than it has left to open")
        assertEquals(0f, state.collapsedFraction)
        assertEquals(Offset.Zero, state.after(left = 20f), "what an open bar takes")
        // What is left of a scroll up is the content's end, and none of the bar's.
        state.collapsedFraction = 0.5f
        assertEquals(Offset.Zero, state.after(left = -20f))
        assertEquals(0.5f, state.collapsedFraction)
    }

    /**
     * A scroll the bar takes all of is said as it was given, to the last digit, whatever the band's height and
     * wherever the bar is. Worked back from the fraction it comes out a hair short now and then, and content that is
     * told a hair of its scroll is left over takes itself to be at its end: its overscroll stretches it by the rest
     * of the pull, and hands the bar no more of it.
     */
    @Test
    fun a_scroll_the_bar_takes_all_of_is_said_as_it_was_given() {
        val moves = listOf(-12f, -7.3333335f, -1.6666666f, -0.33333334f, -20f, -3f, -9.666667f, -5f)
        listOf(190f, 144f, 126f, 100f, 62f * 2.625f).forEach { range ->
            val state = PantrixTopBarState().apply { collapseRange = range }
            // What is given and what is said are both read out of an offset: a target that counts in doubles keeps
            // a float's digits there alone.
            moves.forEach { move ->
                val given = Offset(0f, move).y
                assertEquals(given, state.before(move).y, "what the bar says it took going up, of a band of $range")
            }
            // All of the way back but the last move: at its end the bar takes what it has left to go, and no more.
            moves.reversed().dropLast(1).forEach { move ->
                val given = Offset(0f, -move).y
                assertEquals(given, state.after(left = -move).y, "what it says it took going down, of $range")
            }
            assertTrue(state.collapsedFraction > 0f, "the bar is back at its end: the last move was no test of this")
        }
    }

    @Test
    fun a_scroll_sideways_is_none_of_the_bar_s() {
        val state = PantrixTopBarState().apply { collapseRange = RANGE }
        val connection = state.nestedScrollConnection
        assertEquals(Offset.Zero, connection.onPreScroll(Offset(-50f, 0f), NestedScrollSource.UserInput))
        assertEquals(Offset(0f, -20f), connection.onPreScroll(Offset(-50f, -20f), NestedScrollSource.UserInput))
        assertEquals(0.2f, state.collapsedFraction, TINY)
    }

    /** Before a bar has measured its band, and under a bar that has none, the scroll is all the content's. */
    @Test
    fun a_state_with_no_range_takes_nothing_of_a_scroll() {
        val state = PantrixTopBarState(collapsedFraction = 0.5f)
        assertEquals(0f, state.collapseRange, "the range of a state no bar has measured")
        assertEquals(Offset.Zero, state.before(-30f))
        assertEquals(Offset.Zero, state.after(left = 30f))
        assertEquals(0.5f, state.collapsedFraction)
    }

    @Test
    fun the_saver_keeps_how_far_the_bar_had_collapsed() {
        val saver = PantrixTopBarState.Saver
        val saved = with(saver) { SaverScope { true }.save(PantrixTopBarState(collapsedFraction = 0.6f)) }
        assertEquals(0.6f, saved)
        assertEquals(0.6f, saver.restore(0.6f)?.collapsedFraction)
    }

    /**
     * The title in the row is not there for the first half of a collapse and comes in over the second; the one in
     * the band is whole for the first third and gone before the last. A bar with no band has its title in the row.
     */
    @Test
    fun the_two_titles_cross_over_as_the_bar_collapses() {
        val state = PantrixTopBarState().apply { collapseRange = RANGE }
        val shown = listOf(0f, 0.3f, 0.5f, 0.6f, 0.7f, 0.75f, 1f).map { fraction ->
            state.collapsedFraction = fraction
            state.rowTitleAlpha() to state.bandTitleAlpha()
        }
        val expected = listOf(0f to 1f, 0f to 1f, 0f to 0.5f, 0.2f to 0.25f, 0.4f to 0f, 0.5f to 0f, 1f to 0f)
        shown.zip(expected).forEachIndexed { index, (actual, wanted) ->
            assertEquals(wanted.first, actual.first, TINY, "the row's title, step $index")
            assertEquals(wanted.second, actual.second, TINY, "the band's title, step $index")
        }
        val flat = PantrixTopBarState()
        assertEquals(1f, flat.rowTitleAlpha(), "the title of a bar with no band")
    }

    /** With no motion to go by, a state is at the nearer height at once: half-way and past it is collapsed. */
    @Test
    fun a_bar_left_between_its_heights_goes_on_to_the_nearer() = runComposeUiTest {
        val ends = listOf(0f, 0.3f, 0.49f, 0.5f, 0.7f, 1f).map { from ->
            val state = PantrixTopBarState(collapsedFraction = from).apply { collapseRange = RANGE }
            state.settle()
            state.collapsedFraction
        }
        assertEquals(listOf(0f, 0f, 0f, 1f, 1f, 1f), ends)
    }

    @Test
    fun a_bar_with_a_state_is_as_tall_as_its_style_s_expanded_height() = runComposeUiTest {
        val state = PantrixTopBarState()
        setContent { Screen { Inbox(state) } }
        val (row, open) = BAR_ROW to BAR_ROW + BAR_BAND
        assertEquals(open, placeOf(BAR).height, "the open bar's height")
        assertEquals(open - row, state.collapseRange, "what the bar has to collapse")
        // The row is where it is in a bar of one height: over the band, and no taller for it.
        assertEquals(row / 2, placeOf(NAVIGATION).center.y, "the middle of the navigation icon")
        assertEquals(row / 2, placeOfText(TITLE).center.y, HALF_A_PIXEL, "the row's title")
        state.collapsedFraction = 1f
        waitForIdle()
        assertEquals(row, placeOf(BAR).height, "the collapsed bar's height")
    }

    /**
     * Where nothing bounds its width, in a row that scrolls sideways, a bar that collapses is as wide as what it holds,
     * and its band is open under the row as in a bar of a width of its own, with the large title in it.
     */
    @Test
    fun in_a_row_that_scrolls_sideways_the_band_is_open_under_the_row() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Row(Modifier.horizontalScroll(rememberScrollState())) { Collapsing(KEY) }
                    Box(Modifier.width(WIDTH)) { Collapsing(BOUNDED) }
                }
            }
        }
        val bar = placeOf(BAR)
        assertEquals(placeOf("TopBar_$BOUNDED").height, bar.height, "the open bar's height")
        val large = placeOf(LARGE)
        assertTrue(large.left >= bar.left && large.right <= bar.right, "the large title $large in the bar $bar")
    }

    /**
     * The large title is at the bar's start, in a bar whose row's title is in the middle too, in the middle of the
     * band's height, and written in the headline's type.
     */
    @Test
    fun the_large_title_stands_at_the_start_in_the_middle_of_its_band() = runComposeUiTest {
        val state = PantrixTopBarState()
        var headline = 0f
        var look by mutableStateOf<TopBarStyle?>(null)
        setContent {
            Screen(look) {
                Column {
                    Inbox(state)
                    Box(modifier = Modifier.testTag(REFERENCE)) {
                        PantrixText(text = TITLE, style = PantrixTheme.typography.headline)
                    }
                }
            }
        }
        listOf(null, TopBarStyle(titleAlignment = TopBarTitleAlignment.Center)).forEach { next ->
            look = next
            waitForIdle()
            val large = placeOf(LARGE)
            headline = placeOf(REFERENCE).height
            assertEquals(16f, large.left, "the large title's start, under $next")
            assertEquals(headline, large.height, "the large title's height, under $next")
            assertEquals(placeOf(REFERENCE).width, large.width, "the large title's width, under $next")
            val band = Rect(0f, BAR_ROW, WIDTH.value, placeOf(BAR).bottom)
            assertEquals(band.center.y, large.center.y, HALF_A_PIXEL, "the large title's middle, under $next")
        }
        assertTrue(headline > 0f, "the headline was never measured")
    }

    /**
     * The band's large title is the theme's headline whatever type the row's title is given: it is the band's own.
     * Its subtitle is the row's, in the type the row's is given.
     */
    @Test
    fun the_band_s_title_stays_the_headline_and_its_subtitle_takes_the_type_it_is_given() = runComposeUiTest {
        val state = PantrixTopBarState()
        var sizes = emptyList<Float>()
        setContent {
            Screen {
                val type = PantrixTheme.typography
                sizes = listOf(type.headline, type.caption, type.callout, type.footnote).map { it.fontSize.value }
                PantrixTopBar(
                    title = TITLE,
                    subtitle = SUBTITLE,
                    titleStyle = type.callout,
                    subtitleStyle = type.caption,
                    state = state,
                    tagKey = KEY
                )
            }
        }

        // The band's lines say nothing to TalkBack, and are found where nothing is merged.
        fun inTheBand(text: String): Float =
            onNode(hasText(text) and hasAnyAncestor(hasTestTag(LARGE)), useUnmergedTree = true)
                .textLayout().layoutInput.style.fontSize.value

        @Suppress("DestructuringDeclarationWithTooManyEntries") // The four types, by name.
            val (headline, caption, callout, footnote) = sizes
        assertEquals(headline to caption, inTheBand(TITLE) to inTheBand(SUBTITLE), "the band's two lines")
        assertTrue(headline != callout && caption != footnote, "the types given are the ones the bar has by itself")
    }

    /** As the band closes the lines keep their place over its bottom edge, and go up under the row with it. */
    @Test
    fun the_large_title_goes_up_with_the_band_s_bottom_edge() = runComposeUiTest {
        val state = PantrixTopBarState()
        setContent { Screen { Inbox(state) } }
        val under = placeOf(BAR).bottom - placeOf(LARGE).bottom
        listOf(0.25f, 0.5f, 0.75f).forEach { fraction ->
            state.collapsedFraction = fraction
            waitForIdle()
            val bar = placeOf(BAR)
            assertEquals(BAR_ROW + BAR_BAND * (1f - fraction), bar.height, "the bar's height at $fraction")
            assertEquals(under, bar.bottom - placeOf(LARGE).bottom, "the room under the large title at $fraction")
        }
    }

    /**
     * TalkBack meets the title once, in the row, where it is the screen's heading all the time: in the tree
     * it reads, the band's lines say nothing.
     */
    @Test
    fun the_title_is_read_once_whatever_the_bar_s_height() = runComposeUiTest {
        val state = PantrixTopBarState()
        setContent { Screen { Inbox(state, subtitle = SUBTITLE) } }
        listOf(0f, 0.5f, 1f).forEach { fraction ->
            state.collapsedFraction = fraction
            waitForIdle()
            onAllNodesWithText(TITLE).assertCountEquals(1)
            onAllNodesWithText(SUBTITLE).assertCountEquals(1)
            onNodeWithText(TITLE).assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        }
        // The band's lines are hidden from it as well as cleared: a place it could stop at and say nothing.
        onNodeWithTag(LARGE, useUnmergedTree = true)
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.HideFromAccessibility))
    }

    /** The band has the subtitle under the large title, where both start, and is as tall as the two need. */
    @Test
    fun the_band_holds_the_subtitle_under_the_large_title_and_grows_to_hold_both() = runComposeUiTest {
        val state = PantrixTopBarState()
        var subtitle by mutableStateOf<String?>(null)
        setContent {
            Screen {
                Column {
                    Inbox(state, subtitle = subtitle)
                    Box(modifier = Modifier.testTag(REFERENCE)) {
                        PantrixText(text = SUBTITLE, style = PantrixTheme.typography.footnote)
                    }
                }
            }
        }
        val one = placeOf(LARGE)
        assertEquals(BAR_ROW + BAR_BAND, placeOf(BAR).height, "the bar with one line in its band")
        subtitle = SUBTITLE
        waitForIdle()
        val two = placeOf(LARGE)
        assertEquals(placeOf(REFERENCE).height, two.height - one.height, "the subtitle's height, in its own type")
        // Android: its band is too low for the two lines and the room over and under them.
        val band = maxOf(BAR_BAND, two.height + 8f)
        assertTrue(band > BAR_BAND, "the two lines fit the band: this is no test of its growing")
        assertEquals(BAR_ROW + band, placeOf(BAR).height, "the bar with two lines in its band")
        assertEquals(band, state.collapseRange, "what the bar has to collapse")
        assertEquals(16f, two.left, "the two lines' start")
    }

    /** A large title in a larger type makes its band taller, and all of the band is what the bar collapses by. */
    @Test
    fun a_larger_type_makes_the_band_as_tall_as_its_title_needs() = runComposeUiTest {
        val state = PantrixTopBarState()
        setContent { Screen(fontScale = LARGE_TYPE) { Inbox(state) } }
        val large = placeOf(LARGE)
        assertTrue(large.height + 8f > BAR_BAND, "the large title at this size fits the band: ${large.height}")
        val row = maxOf(BAR_ROW, placeOfText(TITLE).height + 8f)
        assertEquals(row + large.height + 8f, placeOf(BAR).height, "the bar's height")
        assertEquals(large.height + 8f, state.collapseRange, "what the bar has to collapse")
        state.collapsedFraction = 1f
        waitForIdle()
        assertEquals(row, placeOf(BAR).height, "the collapsed bar's height")
    }

    @Test
    fun the_band_is_inside_the_bar_s_insets_and_right_to_left_its_title_is_at_the_right() = runComposeUiTest {
        var direction by mutableStateOf(LayoutDirection.Ltr)
        val state = PantrixTopBarState()
        setContent {
            Screen(direction = direction) { Inbox(state, insets = PaddingValues(start = 10.dp, top = 24.dp)) }
        }
        assertEquals(24f + BAR_ROW + BAR_BAND, placeOf(BAR).height, "the bar's height")
        assertEquals(10f + 16f, placeOf(LARGE).left, "the large title's start, after the inset")
        direction = LayoutDirection.Rtl
        waitForIdle()
        assertEquals(WIDTH.value - 10f - 16f, placeOf(LARGE).right, "the large title's start, right to left")
    }

    /** A large title too long for the bar is cut short in it, on one line, as far from the end as from the start. */
    @Test
    fun a_large_title_too_long_for_the_bar_is_cut_short_inside_its_insets() = runComposeUiTest {
        val state = PantrixTopBarState()
        setContent { Screen { Inbox(state, title = LONG) } }
        val large = placeOf(LARGE)
        assertEquals(16f, large.left, "the large title's start")
        assertEquals(WIDTH.value - 16f, large.right, "the large title's end")
        assertEquals(BAR_ROW + BAR_BAND, placeOf(BAR).height, "the bar's height: the title is on more lines than one")
    }

    /**
     * A style whose expanded height is no more than its height leaves no band: the bar is of one height with a
     * state as without, its title is in the row, and the content has all of its scroll.
     */
    @Test
    fun a_style_that_leaves_no_band_gives_a_bar_of_one_height() = runComposeUiTest {
        val state = PantrixTopBarState()
        val list = LazyListState()
        var expanded by mutableStateOf(BAR_ROW.dp)
        setContent { Screen { Inbox(state, list, style = TopBarStyle(expandedHeight = expanded)) } }
        assertEquals(BAR_ROW, placeOf(BAR).height, "the bar's height")
        assertEquals(0f, state.collapseRange, "what the bar has to collapse")
        assertEquals(1f, state.rowTitleAlpha(), "how solid the row's title is")
        dragUp(FIRST)
        waitForIdle()
        assertEquals(0f, state.collapsedFraction, "how far a bar with no band collapsed")
        assertTrue(list.scrolled() > 0, "the content did not have the scroll")
        // An expanded height under the height is no band either, and no band of less than nothing.
        expanded = 40.dp
        waitForIdle()
        assertEquals(BAR_ROW, placeOf(BAR).height, "the bar whose expanded height is under its height")
        assertEquals(0f, state.collapseRange)
    }

    /**
     * A finger takes the content up: the band closes by as much as the finger moves, the list under it going up with
     * the bar and not scrolling. Once the band is shut the rest of the move scrolls the list.
     */
    @Test
    fun a_scroll_up_closes_the_band_first_and_then_scrolls_the_content() = runComposeUiTest {
        val state = PantrixTopBarState()
        val list = LazyListState()
        setContent { Screen { Inbox(state, list, style = TALL_BAND) } }
        assertEquals(BAND, state.collapseRange, "what the bar has to collapse")
        dragUp(FIRST, lift = false)
        waitForIdle()
        val first = state.collapsed()
        assertTrue(first > 0f && first < BAND / 2, "the first move closed $first of the band")
        onNodeWithTag(LIST).performTouchInput { moveBy(Offset(0f, -10f)) }
        waitForIdle()
        assertEquals(first + 10f, state.collapsed(), TINY, "the band closes by what the finger moves")
        assertEquals(0, list.scrolled(), "the content scrolled while the band was still open")
        assertEquals(BAR_ROW + BAND - first - 10f, placeOf(BAR).height, HALF_A_PIXEL, "the bar's height")
        assertEquals(placeOf(BAR).bottom, placeOf(LIST).top, "the content's top, under the bar")
        onNodeWithTag(LIST).performTouchInput { moveBy(Offset(0f, -FAR)) }
        waitForIdle()
        assertEquals(1f, state.collapsedFraction, "how far the bar collapsed")
        assertEquals(BAR_ROW, placeOf(BAR).height, "the collapsed bar's height")
        val left = FAR - (BAND - first - 10f)
        assertEquals(left, list.scrolled().toFloat(), ONE_PIXEL, "the content scrolls by what the band left")
    }

    /**
     * Content on its way down scrolls back under a bar that stays collapsed. The bar opens once the content is at
     * its top, with what the content had no use for.
     */
    @Test
    fun a_scroll_down_opens_the_bar_only_once_the_content_is_at_its_top() = runComposeUiTest {
        val state = PantrixTopBarState()
        val list = LazyListState()
        setContent { Screen { Inbox(state, list, style = TALL_BAND) } }
        onNodeWithTag(LIST).performTouchInput {
            down(center)
            moveBy(Offset(0f, -FIRST))
            moveBy(Offset(0f, -FAR))
        }
        waitForIdle()
        val down = list.scrolled()
        assertTrue(down > 50, "the content scrolled $down, which is too little to scroll back by")
        assertEquals(1f, state.collapsedFraction)
        onNodeWithTag(LIST).performTouchInput { moveBy(Offset(0f, 50f)) }
        waitForIdle()
        assertEquals(down - 50, list.scrolled(), "the content scrolls back")
        assertEquals(1f, state.collapsedFraction, "the bar opened in the middle of the content")
        onNodeWithTag(LIST).performTouchInput { moveBy(Offset(0f, down - 50f + 30f)) }
        waitForIdle()
        assertEquals(0, list.scrolled(), "the content is back at its top")
        assertEquals(BAND - 30f, state.collapsed(), TINY, "the bar opens by what the content left")
    }

    /**
     * Let go between its two heights, with no motion to go by, the bar is at the nearer at once: open where less
     * than half of the band was shut, and collapsed where half or more was.
     */
    @Test
    fun a_bar_let_go_between_its_heights_is_at_the_nearer() = runComposeUiTest {
        lateinit var state: PantrixTopBarState
        setContent {
            Screen {
                state = rememberPantrixTopBarState()
                Inbox(state, style = TALL_BAND)
            }
        }
        dragUp(FIRST, lift = false)
        waitForIdle()
        val under = state.collapsedFraction
        assertTrue(under > 0f && under < 0.5f, "the first move closed $under of the band, which is not under half")
        onNodeWithTag(LIST).performTouchInput { letGo() }
        waitForIdle()
        assertEquals(0f, state.collapsedFraction, "a bar let go under half-way")
        onNodeWithTag(LIST).performTouchInput {
            down(center)
            moveBy(Offset(0f, -FIRST))
            moveBy(Offset(0f, -BAND / 2))
        }
        waitForIdle()
        val over = state.collapsedFraction
        assertTrue(over > 0.5f && over < 1f, "the moves closed $over of the band, which is not over half")
        onNodeWithTag(LIST).performTouchInput { letGo() }
        waitForIdle()
        assertEquals(1f, state.collapsedFraction, "a bar let go past half-way")
        assertEquals(BAR_ROW, placeOf(BAR).height, "the collapsed bar's height")
    }

    /** With the theme's motion the bar goes on to the nearer height over its time, and is not there at once. */
    @Test
    fun a_bar_let_go_goes_on_to_the_nearer_height_over_the_theme_s_motion() = runComposeUiTest {
        lateinit var state: PantrixTopBarState
        setContent {
            Screen(motion = PantrixMotion()) {
                state = rememberPantrixTopBarState()
                Inbox(state, style = TALL_BAND)
            }
        }
        dragUp(FIRST, lift = false)
        waitForIdle()
        val held = state.collapsedFraction
        mainClock.autoAdvance = false
        onNodeWithTag(LIST).performTouchInput { letGo() }
        advanceTimeBy(HALF_THE_MOTION)
        val under = state.collapsedFraction
        assertTrue(under > 0f && under < held, "half-way through, the bar is at $under of $held")
        advanceTimeBy(THE_MOTION)
        assertEquals(0f, state.collapsedFraction, "once the motion is over")
    }

    /** A finger back on the content takes over from a bar that is still on its way: the bar stays where it is put. */
    @Test
    fun a_new_scroll_takes_over_from_a_bar_that_is_still_on_its_way() = runComposeUiTest {
        lateinit var state: PantrixTopBarState
        setContent {
            Screen(motion = PantrixMotion()) {
                state = rememberPantrixTopBarState()
                Inbox(state, style = TALL_BAND)
            }
        }
        dragUp(FIRST, lift = false)
        waitForIdle()
        mainClock.autoAdvance = false
        onNodeWithTag(LIST).performTouchInput { letGo() }
        advanceTimeBy(HALF_THE_MOTION)
        onNodeWithTag(LIST).performTouchInput {
            down(center)
            moveBy(Offset(0f, -FIRST))
        }
        advanceTimeByFrame()
        val put = state.collapsedFraction
        assertTrue(put > 0f, "the finger closed none of the band")
        advanceTimeBy(THE_MOTION)
        assertEquals(put, state.collapsedFraction, "the bar went on while a finger held it")
    }

    /**
     * A bar at one of its heights has nowhere to go when it is let go, and does not go back to it: what the app
     * sets next stays.
     */
    @Test
    fun a_bar_let_go_at_one_of_its_heights_is_left_alone() = runComposeUiTest {
        lateinit var state: PantrixTopBarState
        setContent {
            Screen(motion = PantrixMotion()) {
                state = rememberPantrixTopBarState()
                Inbox(state, style = TALL_BAND)
            }
        }
        onNodeWithTag(LIST).performTouchInput {
            down(center)
            moveBy(Offset(0f, -FIRST))
            moveBy(Offset(0f, -FAR))
        }
        waitForIdle()
        assertEquals(1f, state.collapsedFraction, "how far the bar collapsed")
        mainClock.autoAdvance = false
        onNodeWithTag(LIST).performTouchInput { letGo() }
        advanceTimeByFrame()
        state.collapsedFraction = 0.2f
        advanceTimeBy(THE_MOTION)
        assertEquals(0.2f, state.collapsedFraction, "the bar went back to where it was let go")
    }

    /**
     * Each line is drawn only where the bar's height has it. The row's are not drawn while the band holds them; the
     * band's are cut where the row begins as they go up under it, and are gone before the band is. In [TOLD_APART],
     * where a title's colour and a subtitle's are each no other part's.
     */
    @Test
    fun each_line_is_drawn_only_where_the_bar_s_height_has_it() = runComposeUiTest {
        val state = PantrixTopBarState()
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixTopBar(title = TITLE, subtitle = SUBTITLE, state = state, tagKey = KEY)
            }
        }
        val title = TOLD_APART.textPrimary
        val second = TOLD_APART.textSecondary
        // The row is as tall as the collapsed bar: Android's height, or what its two lines need where that is more.
        state.collapsedFraction = 1f
        waitForIdle()
        val rowPx = drawnAs(BAR).height
        assertTrue(rowPx >= ROW_PX, "the collapsed bar is lower than its row: $rowPx")
        state.collapsedFraction = 0f
        waitForIdle()
        val open = drawnAs(BAR)
        val row = IntRect(0, 0, open.width, rowPx)
        val band = IntRect(0, rowPx, open.width, open.height)
        assertNull(open.boundsOf(title, within = row), "the row's title in an open bar")
        assertNull(open.boundsOf(second, within = row), "the row's subtitle in an open bar")
        assertNotNull(open.boundsOf(title, within = band), "the band's title in an open bar")
        assertNotNull(open.boundsOf(second, within = band), "the band's subtitle in an open bar")
        // A third closed, the band's lines are whole yet, and have gone up to where the row is: it cuts them.
        state.collapsedFraction = 0.3f
        waitForIdle()
        val closing = drawnAs(BAR)
        assertNull(closing.boundsOf(title, within = row), "the band's title over the row, a third closed")
        val left = IntRect(0, rowPx, closing.width, closing.height)
        assertNotNull(closing.boundsOf(second, within = left), "the band's subtitle, a third closed")
        // Past two thirds the band's lines are gone before the band is, and the row's are not all in.
        state.collapsedFraction = 0.7f
        waitForIdle()
        val late = drawnAs(BAR)
        assertTrue(late.height > rowPx, "the band is shut already: this is no test of its lines")
        assertFalse(late.shows(title) || late.shows(second), "a line drawn whole, most of the way closed")
        state.collapsedFraction = 1f
        waitForIdle()
        val shut = drawnAs(BAR)
        assertEquals(rowPx, shut.height, "the collapsed bar's height")
        assertTrue(shut.shows(title) && shut.shows(second), "the row's lines in a collapsed bar")
    }

    /**
     * Turning a phone makes its screen anew, and what was saved comes back: a remembered state is as far collapsed
     * as it was, and so is its bar.
     */
    @Test
    fun a_remembered_state_comes_back_as_it_was_when_its_screen_is_made_anew() = runComposeUiTest {
        var registry by mutableStateOf(SaveableStateRegistry(restoredValues = null, canBeSaved = { true }))
        var shown by mutableStateOf(true)
        lateinit var state: PantrixTopBarState
        setContent {
            CompositionLocalProvider(LocalSaveableStateRegistry provides registry) {
                if (shown) {
                    Screen {
                        state = rememberPantrixTopBarState()
                        Inbox(state)
                    }
                }
            }
        }
        val first = state
        state.collapsedFraction = 0.75f
        waitForIdle()
        val saved = runOnIdle { registry.performSave() }
        shown = false
        waitForIdle()
        registry = SaveableStateRegistry(restoredValues = saved, canBeSaved = { true })
        shown = true
        waitForIdle()
        assertTrue(state !== first, "the screen was not made anew")
        assertEquals(0.75f, state.collapsedFraction, "how far the state that came back is collapsed")
        assertEquals(BAR_ROW + BAR_BAND * 0.25f, placeOf(BAR).height, "the height of the bar that came back")
    }

    /**
     * A mouse wheel has no finger to lift, and nothing says that its scroll is over. Once the content has handed the
     * bar nothing for a moment, a bar left between its heights goes on the way the wheel was turned: down to
     * collapsed, however little of the band the wheel closed. How far one turn scrolls is each platform's own.
     */
    @Test
    fun a_wheel_turned_down_takes_the_bar_on_to_collapsed_once_it_is_quiet() = runComposeUiTest {
        val state = PantrixTopBarState()
        val list = LazyListState()
        setContent { Screen { Inbox(state, list, style = TALL_BAND) } }
        mainClock.autoAdvance = false
        wheel(TURN)
        // A platform may take a few frames to start the scroll of a turn, and scroll it over a few more.
        var frames = 0
        while (state.collapsedFraction == 0f && frames < FRAMES_TO_START) {
            advanceTimeByFrame()
            frames++
        }
        val turned = state.collapsedFraction
        assertTrue(turned > 0f && turned < 1f, "a turn of the wheel left $turned of the band closed")
        advanceTimeBy(LONG_QUIET)
        assertEquals(1f, state.collapsedFraction, "the bar once the wheel is quiet")
        assertEquals(0, list.scrolled(), "the content scrolled before the band was shut")
    }

    /**
     * A turn of the wheel is over once the content has handed the bar nothing for a moment: a scroll that is still
     * coming, as the smooth scroll of a wheel does after the turn, puts the moment off.
     */
    @Test
    fun a_scroll_that_is_still_coming_puts_off_what_follows_a_turn_of_the_wheel() = runComposeUiTest {
        val state = PantrixTopBarState().apply { collapseRange = RANGE }
        lateinit var scope: CoroutineScope
        setContent { scope = rememberCoroutineScope() }
        mainClock.autoAdvance = false
        state.before(-10f)
        scope.launch { state.afterTheWheel(up = false, atOnce = false) }
        advanceTimeBy(ALMOST_QUIET)
        state.before(-10f)
        advanceTimeBy(ALMOST_QUIET)
        assertEquals(0.2f, state.collapsedFraction, TINY, "the bar went on while the scroll was still coming")
        advanceTimeBy(QUIET)
        assertEquals(1f, state.collapsedFraction, "the bar once the scroll has come to rest")
    }

    /** A bar with no band has nowhere to go: a wheel over its content leaves its state as it was. */
    @Test
    fun a_wheel_over_the_content_of_a_bar_with_no_band_leaves_its_state_alone() = runComposeUiTest {
        val state = PantrixTopBarState()
        val list = LazyListState()
        setContent {
            // As tall open as collapsed: the band has no room.
            Screen { Inbox(state, list, style = TopBarStyle(expandedHeight = BAR_ROW.dp)) }
        }
        mainClock.autoAdvance = false
        wheel(TURN)
        advanceTimeBy(LONG_QUIET)
        assertTrue(list.scrolled() > 0, "the content did not have the wheel")
        assertEquals(0f, state.collapsedFraction, "the state of a bar with no band, after a turn down")
    }

    /**
     * Content at its top has no use for a wheel turned up, and hands the bar none of it. The bar takes such a turn
     * itself and opens, and nothing around the content scrolls by it too. An open bar leaves the turn to what is
     * around.
     */
    @Test
    fun a_wheel_turned_up_at_the_content_s_top_opens_the_bar() = runComposeUiTest {
        val state = PantrixTopBarState(collapsedFraction = 1f)
        val list = LazyListState()
        val page = ScrollState(initial = PAGE_SCROLLED)
        setContent {
            Screen {
                Column(modifier = Modifier.height(SCREEN).verticalScroll(page)) {
                    Box(modifier = Modifier.fillMaxWidth().height(OVER_THE_SCREEN))
                    Inbox(state, list)
                }
            }
        }
        mainClock.autoAdvance = false
        wheel(-TURN)
        advanceTimeBy(LONG_QUIET)
        assertEquals(0f, state.collapsedFraction, "the bar after a turn up at the content's top")
        assertEquals(PAGE_SCROLLED, page.value, "the page scrolled by the turn that opened the bar")
        wheel(-TURN)
        advanceTimeBy(LONG_QUIET)
        assertTrue(page.value < PAGE_SCROLLED, "an open bar kept the turn from the page: ${page.value}")
        assertEquals(0f, state.collapsedFraction)
    }

    /** A wheel turned up in the middle of the content scrolls it back, and leaves the bar collapsed. */
    @Test
    fun a_wheel_turned_up_in_the_middle_of_the_content_leaves_the_bar_collapsed() = runComposeUiTest {
        val state = PantrixTopBarState()
        val list = LazyListState()
        setContent { Screen { Inbox(state, list) } }
        mainClock.autoAdvance = false
        wheel(FAR_TURN)
        advanceTimeBy(LONG_QUIET)
        val down = list.scrolled()
        assertEquals(1f, state.collapsedFraction, "the bar after a long turn down")
        assertTrue(down > 0, "a long turn down did not reach the content")
        wheel(-2 * TURN)
        advanceTimeBy(LONG_QUIET)
        assertTrue(list.scrolled() < down, "the content did not scroll back")
        assertTrue(list.scrolled() > 0, "a small turn up took the content to its top: this is no test of its middle")
        assertEquals(1f, state.collapsedFraction, "the bar opened in the middle of the content")
    }

    /** A wheel turned sideways is none of the bar's: a bar between its heights stays where it is. */
    @Test
    fun a_wheel_turned_sideways_leaves_the_bar_where_it_is() = runComposeUiTest {
        val state = PantrixTopBarState(collapsedFraction = 0.3f)
        setContent { Screen { Inbox(state, style = TALL_BAND) } }
        mainClock.autoAdvance = false
        onNodeWithTag(LIST).performMouseInput {
            moveTo(center)
            scroll(TURN, ScrollWheel.Horizontal)
        }
        advanceTimeBy(LONG_QUIET)
        assertEquals(0.3f, state.collapsedFraction, "the bar after a turn sideways")
    }

    /** The app can open and collapse the bar itself, as a screen that goes back to its top does. */
    @Test
    fun the_app_can_open_and_collapse_the_bar_itself() = runComposeUiTest {
        val state = PantrixTopBarState(collapsedFraction = 1f)
        setContent { Screen { Inbox(state) } }
        assertEquals(BAR_ROW, placeOf(BAR).height, "a bar that starts collapsed")
        state.collapsedFraction = 0f
        waitForIdle()
        assertEquals(BAR_ROW + BAR_BAND, placeOf(BAR).height, "the bar once the app opened it")
    }

    /**
     * The large title is set in the type it is given: the band is as tall as its line needs, its colour is the type's
     * where it has one, and the title in the row keeps its own.
     */
    @Test
    fun the_large_title_is_set_in_the_type_it_is_given() = runComposeUiTest {
        var type by mutableStateOf<TextStyle?>(null)
        setContent {
            Screen {
                val state = rememberPantrixTopBarState()
                PantrixTopBar(
                    title = TITLE,
                    state = state,
                    expandedTitleStyle = type ?: PantrixTheme.typography.headline,
                    tagKey = KEY
                )
            }
        }
        val usual = onNodeWithTag(LARGE).getUnclippedBoundsInRoot().height
        type = TextStyle(fontSize = 60.sp, lineHeight = 72.sp)
        waitForIdle()
        val large = onNodeWithTag(LARGE).getUnclippedBoundsInRoot().height
        // The line is as tall as it is told to be, less what a browser rounds its face to.
        assertEquals(72f, large.value, absoluteTolerance = 3f)
        assertTrue(large > usual, "$large is not taller than $usual")
    }

    /** A remembered state is open, and has the theme's motion to go by, or none where motion is reduced. */
    @Test
    fun a_remembered_state_starts_open_and_goes_by_the_theme_s_motion() = runComposeUiTest {
        var motion by mutableStateOf(PantrixMotion(reduceMotion = true))
        lateinit var state: PantrixTopBarState
        setContent { TestTheme(motion = motion) { state = rememberPantrixTopBarState() } }
        waitForIdle()
        assertEquals(0f, state.collapsedFraction)
        assertEquals(null, state.settleSpec, "what a state goes by where motion is reduced")
        motion = PantrixMotion()
        waitForIdle()
        assertFalse(state.settleSpec == null, "a state has nothing to go by in a theme that moves")
    }

    /** A first move far enough to be a scroll on any platform, whatever it takes a finger to start one there. */
    private fun ComposeUiTest.dragUp(
        by: Float,
        lift: Boolean = true
    ) {
        onNodeWithTag(LIST).performTouchInput {
            down(center)
            moveBy(Offset(0f, -by))
            if (lift) letGo()
        }
    }

    /**
     * A turn of the mouse wheel over the content: down where [turn] is over nothing, and up where it is under.
     *
     * A test that turns the wheel moves its clock by hand, with `autoAdvance` off before the first turn: in a
     * browser a test that waits to be idle after a wheel never is, and the whole run stops with it.
     */
    private fun ComposeUiTest.wheel(turn: Float) {
        onNodeWithTag(LIST).performMouseInput {
            moveTo(center)
            scroll(turn)
        }
    }

    /** A bar that collapses, with its title and subtitle, as [key] tags it. */
    @Composable
    private fun Collapsing(key: String) {
        PantrixTopBar(title = TITLE, subtitle = SUBTITLE, state = PantrixTopBarState(), tagKey = key)
    }

    private fun ComposeUiTest.placeOf(tag: String): Rect {
        val node = onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()
        return Rect(node.positionInRoot, node.size.toSize())
    }

    /** Where the text TalkBack reads is: the row's, since the band's lines say nothing to it. */
    private fun ComposeUiTest.placeOfText(text: String): Rect {
        val node = onNodeWithText(text).fetchSemanticsNode()
        return Rect(node.positionInRoot, node.size.toSize())
    }
}

/** A screen [WIDTH] wide at a pixel to a dp, so that a place in pixels is the place in dp. */
@Composable
private fun Screen(
    look: TopBarStyle? = null,
    direction: LayoutDirection = LayoutDirection.Ltr,
    fontScale: Float = 1f,
    motion: PantrixMotion = PantrixMotion(reduceMotion = true),
    content: @Composable () -> Unit
) {
    TestTheme(motion = motion) {
        val screen: @Composable () -> Unit = {
            CompositionLocalProvider(
                LocalDensity provides Density(density = 1f, fontScale = fontScale),
                LocalLayoutDirection provides direction
            ) {
                Box(modifier = Modifier.width(WIDTH)) { content() }
            }
        }
        if (look == null) screen() else ProvidePantrixStyles(pantrixStyles(TopBarStyle.override(look)), screen)
    }
}

/** A screen as an app has it: a bar with a collapsing title, and under it a list that hands the bar its scroll. */
@Composable
private fun Inbox(
    state: PantrixTopBarState,
    list: LazyListState = rememberLazyListState(),
    title: String = TITLE,
    subtitle: String? = null,
    style: TopBarStyle? = null,
    insets: PaddingValues = PaddingValues()
) {
    Column(modifier = Modifier.height(SCREEN)) {
        PantrixTopBar(
            title = title,
            subtitle = subtitle,
            navigationIcon = { Box(modifier = Modifier.testTag(NAVIGATION).width(40.dp).height(40.dp)) },
            state = state,
            style = style,
            insets = insets,
            tagKey = KEY
        )
        LazyColumn(
            modifier = Modifier.testTag(LIST).fillMaxWidth().weight(1f).topBarScroll(state),
            state = list
        ) {
            items(ROWS) { Box(modifier = Modifier.fillMaxWidth().height(ROW)) }
        }
    }
}

/** What content going up by [delta] hands the bar before it moves, and what the bar takes of it. */
private fun PantrixTopBarState.before(delta: Float): Offset =
    nestedScrollConnection.onPreScroll(Offset(0f, delta), NestedScrollSource.UserInput)

/** What the bar takes of the [left] that content had no use for. */
private fun PantrixTopBarState.after(left: Float): Offset =
    nestedScrollConnection.onPostScroll(Offset.Zero, Offset(0f, left), NestedScrollSource.UserInput)

/** How much of the band is shut, in pixels. */
private fun PantrixTopBarState.collapsed(): Float = collapsedFraction * collapseRange

/** How far the list has scrolled, in pixels. */
private fun LazyListState.scrolled(): Int = firstVisibleItemIndex * ROW.value.toInt() + firstVisibleItemScrollOffset

/** Lifts a finger that has stood still for a while, so that letting go is no fling. */
private fun TouchInjectionScope.letGo() {
    advanceEventTime(durationMillis = 500)
    up()
}

private const val KEY = "inbox"
private const val BOUNDED = "bounded"
private const val BAR = "TopBar_inbox"
private const val LARGE = "TopBar_inbox.Title_large"
private const val NAVIGATION = "navigation"
private const val LIST = "list"
private const val REFERENCE = "reference"
private const val TITLE = "Inbox"
private const val SUBTITLE = "3 unread"
private const val LONG = "The reports of the third quarter, as they were sent to the board in the spring"

private val WIDTH = 320.dp
private val SCREEN = 480.dp
private val ROW = 50.dp
private const val ROWS = 40

/** Android's preset: the bar's row, and the band under it. */
private const val BAR_ROW = 54f
private const val BAR_BAND = 52f

/** A range for a state no bar has measured, in pixels. */
private const val RANGE = 100f

/** A band taller than the first move of any platform's scroll, so that a finger is still closing it after that. */
private const val BAND = 200f
private val TALL_BAND = TopBarStyle(expandedHeight = 254.dp)

/** A first move that is a scroll wherever a scroll takes a move of some length to start. */
private const val FIRST = 60f
private const val FAR = 300f
private const val LARGE_TYPE = 2f
private const val TINY = 0.001f
private const val HALF_A_PIXEL = 0.5f
private const val ONE_PIXEL = 1f

/** Android's row on the colour page, which has four pixels to a dp. */
private const val ROW_PX = 216

/**
 * One turn of the wheel, and enough of them to shut a band and scroll on. How far a turn scrolls is Android's own: its
 * scroll factor times the turn.
 */
private const val TURN = 1f
private const val FAR_TURN = 60f

/** A wheel's scroll is over once the content has handed the bar nothing for 150 milliseconds. */
private const val ALMOST_QUIET = 100L
private const val QUIET = 400L
private const val LONG_QUIET = 1_500L
private const val FRAMES_TO_START = 60

/** How far the page around the content is scrolled, and the room over the screen that lets it. */
private const val PAGE_SCROLLED = 100
private val OVER_THE_SCREEN = 150.dp

/** The theme's normal motion is 200 milliseconds. */
private const val HALF_THE_MOTION = 100L
private const val THE_MOTION = 400L
