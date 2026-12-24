package com.pantrixui.android.foundation.a11y

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A scroller brings what takes the focus into view as far as its own edge. Where the content scrolls beneath a bar,
 * that edge is behind the bar. Content that says what it keeps free at its ends ([scrollPadding]) has what takes the
 * focus shown inside that: above the bar.
 *
 * Six items of 40dp in a scroller that shows 100dp of them; a bar of 30dp covers an end of it, and the content is
 * padded by as much there.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ScrollPaddingTest {
    @Test
    fun what_takes_the_focus_is_shown_above_what_covers_the_foot_of_a_column() = runComposeUiTest {
        val scroll = ScrollState(initial = 0)
        val handedOn = mutableListOf<Offset>()
        setContent { Box(Modifier.nestedScroll(recording(handedOn))) { Items(scroll, PaddingValues(bottom = BAR)) } }
        // The fourth item ends at 160dp. By itself the column would stop with it at its edge, 60dp scrolled: behind
        // the bar. It goes 30dp further.
        onNodeWithTag(item(3)).requestFocus()
        waitForIdle()
        assertNear(px(ITEM * 4 + BAR - SHOWN), scroll.value, "the fourth item, above the bar")
        assertNear(px(SHOWN - BAR), boundsOf(item(3)).bottom, "where the fourth item ends")

        // The last one has the content's own padding after it and nothing else: the column is at its end.
        onNodeWithTag(item(COUNT - 1)).requestFocus()
        waitForIdle()
        assertNear(scroll.maxValue, scroll.value, "the last item, at the column's end")
        assertNear(px(SHOWN - BAR), boundsOf(item(COUNT - 1)).bottom, "where the last item ends")

        // Back up to the second: nothing covers the head, and it comes to the edge as it does by itself.
        onNodeWithTag(item(1)).requestFocus()
        waitForIdle()
        assertNear(px(ITEM), scroll.value, "back to the second item")
        assertEquals(emptyList(), handedOn, "nothing is handed on to what the column stands in")
    }

    @Test
    fun what_takes_the_focus_is_shown_under_what_covers_the_head_of_a_column() = runComposeUiTest {
        val scroll = ScrollState(initial = 0)
        val handedOn = mutableListOf<Offset>()
        setContent { Box(Modifier.nestedScroll(recording(handedOn))) { Items(scroll, PaddingValues(top = BAR)) } }
        onNodeWithTag(item(COUNT - 1)).requestFocus()
        waitForIdle()
        assertNear(scroll.maxValue, scroll.value, "the last item: nothing covers the foot")

        // The third item starts 110dp into the content: 30dp of padding and two items. It is shown 30dp down.
        onNodeWithTag(item(2)).requestFocus()
        waitForIdle()
        assertNear(px(ITEM * 2), scroll.value, "back to the third item, under the bar")
        assertNear(px(BAR), boundsOf(item(2)).top, "where the third item starts")

        onNodeWithTag(item(0)).requestFocus()
        waitForIdle()
        assertEquals(0, scroll.value)
        assertEquals(emptyList(), handedOn, "nothing is handed on to what the column stands in")
    }

    /** A row is as a column is: what covers its start and its end, each on the side the layout's direction says. */
    @Test
    fun a_row_keeps_what_takes_the_focus_clear_of_its_start_and_of_its_end() = runComposeUiTest {
        var direction by mutableStateOf(LayoutDirection.Ltr)
        val scroll = ScrollState(initial = 0)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                Items(scroll, PaddingValues(start = BAR, end = EDGE), upAndDown = false)
            }
        }
        // The fourth item ends 190dp into the content, after 30dp of padding: shown with 10dp after it.
        onNodeWithTag(item(3)).requestFocus()
        waitForIdle()
        assertNear(px(SHOWN - EDGE), boundsOf(item(3)).right, "left to right, clear of the end")
        onNodeWithTag(item(1)).requestFocus()
        waitForIdle()
        assertNear(px(BAR), boundsOf(item(1)).left, "left to right, clear of the start")

        // Read from the right, the start is on the right and the end on the left.
        direction = LayoutDirection.Rtl
        waitForIdle()
        onNodeWithTag(item(3)).requestFocus()
        waitForIdle()
        assertNear(px(EDGE), boundsOf(item(3)).left, "right to left, clear of the end")
        onNodeWithTag(item(1)).requestFocus()
        waitForIdle()
        assertNear(px(SHOWN - BAR), boundsOf(item(1)).right, "right to left, clear of the start")
    }

    /**
     * A scroller asked for more than it holds hands the rest on as a drag of the user's. Content that is said to
     * keep more free than it does is asked for no more than it reaches: the last item comes to the edge, the first
     * stays where it is, and nothing is handed on.
     */
    @Test
    fun no_more_is_asked_for_than_what_is_scrolled_reaches() = runComposeUiTest {
        val scroll = ScrollState(initial = 0)
        val handedOn = mutableListOf<Offset>()
        setContent {
            Box(Modifier.nestedScroll(recording(handedOn))) {
                Column(modifier = Modifier.height(SHOWN).verticalScroll(scroll).scrollPadding(PaddingValues(BAR))) {
                    repeat(COUNT) { index -> Plain(tag = item(index)) }
                }
            }
        }
        // Between the two ends there is content to go to: the fourth item is shown 30dp from the edge.
        onNodeWithTag(item(3)).requestFocus()
        waitForIdle()
        assertNear(px(ITEM * 4 + BAR - SHOWN), scroll.value, "the fourth item")
        listOf(COUNT - 1, 0).forEach { index ->
            onNodeWithTag(item(index)).requestFocus()
            waitForIdle()
        }
        assertEquals(0, scroll.value)
        assertEquals(emptyList(), handedOn, "at the ends of what is scrolled")
    }

    /** What is clear of the padding already moves nothing: the scroller is where the focus found it. */
    @Test
    fun what_is_inside_the_padding_already_moves_nothing() = runComposeUiTest {
        val scroll = ScrollState(initial = 0)
        setContent { Items(scroll, PaddingValues(bottom = BAR)) }
        // The first item ends at 40dp and the bar starts at 70dp. The second ends at 80dp: 10dp behind the bar.
        onNodeWithTag(item(0)).requestFocus()
        waitForIdle()
        assertEquals(0, scroll.value)
        onNodeWithTag(item(1)).requestFocus()
        waitForIdle()
        assertNear(px(ITEM * 2 + BAR - SHOWN), scroll.value, "the second item, from behind the bar")
    }

    /** The padding is read as an asking is answered: a bar that grows is the one the next focus keeps clear of. */
    @Test
    fun a_padding_that_changes_is_the_one_in_force() = runComposeUiTest {
        var bar by mutableStateOf(0.dp)
        val scroll = ScrollState(initial = 0)
        setContent { Items(scroll, PaddingValues(bottom = bar)) }
        onNodeWithTag(item(3)).requestFocus()
        waitForIdle()
        assertNear(px(ITEM * 4 - SHOWN), scroll.value, "with nothing covering the foot")

        bar = BAR
        waitForIdle()
        onNodeWithTag(item(4)).requestFocus()
        waitForIdle()
        assertNear(px(ITEM * 5 + BAR - SHOWN), scroll.value, "with a bar over the foot")
    }

    /**
     * What is asked for is where the element is, and not the part of it a clipping parent leaves showing: the
     * padding is kept under the foot the element has. Here a window of 40dp shows the lower half of an item that
     * starts 20dp above it.
     */
    @Test
    fun an_element_its_parent_clips_is_asked_for_where_it_is() = runComposeUiTest {
        val scroll = ScrollState(initial = 0)
        val bar = PaddingValues(bottom = BAR)
        setContent {
            Column(modifier = Modifier.height(SHOWN).verticalScroll(scroll).scrollPadding(bar).padding(bar)) {
                Box(Modifier.size(ITEM * 2))
                Box(modifier = Modifier.size(ITEM).clipToBounds()) {
                    Plain(tag = item(0), modifier = Modifier.offset(y = -(ITEM / 2)))
                }
                Box(Modifier.size(SHOWN))
            }
        }
        // The item is 60dp to 100dp down the content; what shows of it is the 20dp from 80dp on.
        onNodeWithTag(item(0)).requestFocus()
        waitForIdle()
        assertNear(px(ITEM * 2 + ITEM / 2 + BAR - SHOWN), scroll.value, "to the item's own foot and the bar's height")
    }

    /**
     * An asking is answered for as long as its scroller is scrolling for it, which can be after the content has
     * stopped saying its padding. It is answered with nothing then: the scroller stops where it is, and nothing
     * fails.
     */
    @Test
    fun a_padding_taken_away_while_a_scroller_is_scrolling_for_it_asks_for_no_more() = runComposeUiTest {
        var said by mutableStateOf(true)
        val scroll = ScrollState(initial = 0)
        val bar = PaddingValues(bottom = BAR)
        setContent {
            val saying = if (said) Modifier.scrollPadding(bar) else Modifier
            Column(modifier = Modifier.height(SHOWN).verticalScroll(scroll).then(saying).padding(bar)) {
                repeat(COUNT) { index -> Plain(tag = item(index)) }
            }
        }
        mainClock.autoAdvance = false
        onNodeWithTag(item(COUNT - 1)).requestFocus()
        repeat(UNDER_WAY) { mainClock.advanceTimeByFrame() }
        val underWay = scroll.value
        assertTrue(underWay in 1 until scroll.maxValue, "the column is on its way: $underWay of ${scroll.maxValue}")

        said = false
        repeat(SETTLED) { mainClock.advanceTimeByFrame() }
        mainClock.autoAdvance = true
        waitForIdle()
        assertTrue(scroll.value in underWay until scroll.maxValue, "the column stopped at ${scroll.value}")
    }

    /**
     * A scroller inside is not touched: a row that scrolls sideways in the column shows its item at its own edge,
     * as it does by itself, and the column shows the row's item above the bar.
     */
    @Test
    fun a_scroller_inside_shows_its_own_as_it_does_by_itself() = runComposeUiTest {
        val outer = ScrollState(initial = 0)
        val inner = ScrollState(initial = 0)
        val bar = PaddingValues(bottom = BAR)
        setContent {
            Column(modifier = Modifier.size(SHOWN).verticalScroll(outer).scrollPadding(bar).padding(bar)) {
                Box(Modifier.size(ITEM * 2))
                Row(modifier = Modifier.width(SHOWN).horizontalScroll(inner)) {
                    repeat(COUNT) { index -> Plain(tag = item(index)) }
                }
                Box(Modifier.size(ITEM * 2))
            }
        }
        // The row is 80dp down the column and its fifth item ends 200dp along it.
        onNodeWithTag(item(4)).requestFocus()
        waitForIdle()
        assertNear(px(ITEM * 5 - SHOWN), inner.value, "the row, to its fifth item's edge")
        assertNear(px(ITEM * 3 + BAR - SHOWN), outer.value, "the column, to the row and the bar's height more")
    }

    /**
     * A lazy list shows what takes the focus at its own edge whatever its content padding is: the padding is under
     * the bar, and so is the item. An item that says what the list keeps free is shown inside it, in the middle of
     * the list and at its end, and the list hands nothing on.
     */
    @Test
    fun an_item_of_a_lazy_list_is_shown_inside_the_content_padding_it_tells_of() = runComposeUiTest {
        var told by mutableStateOf(false)
        val handedOn = mutableListOf<Offset>()
        val bar = PaddingValues(bottom = BAR)
        setContent {
            val around = Modifier.nestedScroll(recording(handedOn)).testTag(LIST).height(SHOWN)
            LazyColumn(modifier = around, contentPadding = bar) {
                items(COUNT) { index ->
                    Plain(tag = item(index), modifier = if (told) Modifier.scrollPadding(bar) else Modifier)
                }
            }
        }
        // The third item is half in view. By itself the list brings it to its edge: behind the bar.
        onNodeWithTag(item(2)).requestFocus()
        waitForIdle()
        assertNear(px(SHOWN), boundsOf(item(2)).bottom, "an item that says nothing, at the list's edge")

        // A lazy list has an item only where it is in view: the second at the top leaves the fourth half in view.
        told = true
        onNodeWithTag(LIST).performScrollToIndex(1)
        waitForIdle()
        onNodeWithTag(item(3)).requestFocus()
        waitForIdle()
        assertNear(px(SHOWN - BAR), boundsOf(item(3)).bottom, "an item that tells of the padding, above the bar")

        // The next comes into view with it. The last one has the padding after it and nothing else: the list is at
        // its end, and is asked for no more.
        listOf(COUNT - 2, COUNT - 1).forEach { index ->
            onNodeWithTag(item(index)).requestFocus()
            waitForIdle()
            assertNear(px(SHOWN - BAR), boundsOf(item(index)).bottom, "item $index, above the bar")
        }
        assertEquals(emptyList(), handedOn, "by a lazy list whose content padding is what its items tell of")
    }

    /** A lazy row is as a lazy column is, at its start and at its end. */
    @Test
    fun an_item_of_a_lazy_row_is_shown_inside_the_content_padding_it_tells_of() = runComposeUiTest {
        val handedOn = mutableListOf<Offset>()
        val ends = PaddingValues(start = BAR, end = EDGE)
        setContent {
            val around = Modifier.nestedScroll(recording(handedOn)).testTag(LIST).width(SHOWN)
            LazyRow(modifier = around, contentPadding = ends) {
                items(COUNT) { index -> Plain(tag = item(index), modifier = Modifier.scrollPadding(ends)) }
            }
        }
        // The second item starts 70dp along, after 30dp of padding, and is 10dp out of view.
        onNodeWithTag(item(1)).requestFocus()
        waitForIdle()
        assertNear(px(SHOWN - EDGE), boundsOf(item(1)).right, "the second item, clear of the end")

        // The fourth where the padding ends leaves the fifth 10dp out of view, and the last one after it.
        onNodeWithTag(LIST).performScrollToIndex(COUNT - 3)
        waitForIdle()
        listOf(COUNT - 2, COUNT - 1).forEach { index ->
            onNodeWithTag(item(index)).requestFocus()
            waitForIdle()
            assertNear(px(SHOWN - EDGE), boundsOf(item(index)).right, "item $index, clear of the end")
        }

        // Back the other way: the one before the last, and from the second at the padding's end the first.
        onNodeWithTag(item(COUNT - 2)).requestFocus()
        waitForIdle()
        assertNear(px(BAR), boundsOf(item(COUNT - 2)).left, "the one before the last, clear of the start")
        onNodeWithTag(LIST).performScrollToIndex(1)
        waitForIdle()
        onNodeWithTag(item(0)).requestFocus()
        waitForIdle()
        assertNear(px(BAR), boundsOf(item(0)).left, "the first item, clear of the start")
        assertEquals(emptyList(), handedOn, "by a lazy row whose content padding is what its items tell of")
    }

    /** A grid's cells are as a list's items are: each row of them stands clear of the bar. */
    @Test
    fun a_cell_of_a_lazy_grid_is_shown_inside_the_content_padding_it_tells_of() = runComposeUiTest {
        val bar = PaddingValues(bottom = BAR)
        setContent {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.testTag(LIST).height(SHOWN).width(ITEM * 2),
                contentPadding = bar
            ) {
                items(COUNT * 2) { index -> Plain(tag = item(index), modifier = Modifier.scrollPadding(bar)) }
            }
        }
        // The third row is half in view: its second cell brings it above the bar, and so does the last row's.
        onNodeWithTag(item(5)).requestFocus()
        waitForIdle()
        assertNear(px(SHOWN - BAR), boundsOf(item(5)).bottom, "a cell of the third row, above the bar")
        onNodeWithTag(LIST).performScrollToIndex(COUNT * 2 - 1)
        waitForIdle()
        onNodeWithTag(item(COUNT * 2 - 1)).requestFocus()
        waitForIdle()
        assertNear(px(SHOWN - BAR), boundsOf(item(COUNT * 2 - 1)).bottom, "the last cell, above the bar")
    }

    /** A list that starts at its foot, as a conversation does, keeps what goes up clear of what covers its head. */
    @Test
    fun an_item_of_a_list_from_the_foot_up_is_shown_inside_the_padding() = runComposeUiTest {
        val bar = PaddingValues(top = BAR)
        setContent {
            LazyColumn(
                modifier = Modifier.testTag(LIST).height(SHOWN),
                contentPadding = bar,
                reverseLayout = true
            ) {
                items(COUNT) { index -> Plain(tag = item(index), modifier = Modifier.scrollPadding(bar)) }
            }
        }
        // The first stands at the foot; the third is half in view at the head, behind the bar.
        onNodeWithTag(item(2)).requestFocus()
        waitForIdle()
        assertNear(px(BAR), boundsOf(item(2)).top, "the third item, under the bar")
    }

    /** What is in a page of a pager is a page's own, and asks its own scroller: the pager does not turn for it. */
    @Test
    fun what_takes_the_focus_in_a_page_does_not_turn_the_pager() = runComposeUiTest {
        val bar = PaddingValues(bottom = BAR)
        val pager = PagerState(currentPage = 1) { 3 }
        setContent {
            HorizontalPager(state = pager, modifier = Modifier.width(SHOWN)) { page ->
                Column(Modifier.height(SHOWN).verticalScroll(rememberScrollState()).scrollPadding(bar).padding(bar)) {
                    repeat(COUNT) { index -> Plain(tag = "page_${page}_${item(index)}") }
                }
            }
        }
        onNodeWithTag("page_1_${item(3)}").requestFocus()
        waitForIdle()
        assertNear(px(SHOWN - BAR), boundsOf("page_1_${item(3)}").bottom, "in its page, above the bar")
        assertEquals(1, pager.currentPage)
        assertEquals(0f, pager.currentPageOffsetFraction)
    }

    /**
     * A focus ring asks for its own room, and the padding is asked for around that: in a column the ring is whole
     * above the bar. In a lazy list the ring cannot ask, and its room is in the content padding the items tell of.
     */
    @Test
    fun a_focus_ring_is_whole_inside_the_padding() = runComposeUiTest {
        val scroll = ScrollState(initial = 0)
        val bar = PaddingValues(bottom = BAR)
        var lazy by mutableStateOf(false)
        setKeyboardContent {
            PantrixTheme {
                if (lazy) {
                    val withRing = PaddingValues(bottom = BAR + REACH)
                    LazyColumn(modifier = Modifier.height(SHOWN), contentPadding = withRing) {
                        items(COUNT) { index -> Ringed(item(index), Modifier.scrollPadding(withRing)) }
                    }
                } else {
                    Column(modifier = Modifier.height(SHOWN).verticalScroll(scroll).scrollPadding(bar).padding(bar)) {
                        repeat(COUNT) { index -> Ringed(item(index)) }
                    }
                }
            }
        }
        onNodeWithTag(item(3)).requestFocus()
        waitForIdle()
        assertNear(px(SHOWN - BAR - REACH), boundsOf(item(3)).bottom, "in a column: the ring ends at the bar")

        lazy = true
        waitForIdle()
        onNodeWithTag(item(2)).requestFocus()
        waitForIdle()
        assertNear(px(SHOWN - BAR - REACH), boundsOf(item(2)).bottom, "in a lazy list: the ring ends at the bar")
    }

    private fun ComposeUiTest.px(length: Dp): Int = with(density) { length.roundToPx() }

    private fun ComposeUiTest.boundsOf(tag: String): Rect = onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot

    /**
     * To the pixel or one short of it: a scroll's last step can end a share of a pixel before its end, which a
     * scroller that counts whole pixels shows as one.
     */
    private fun assertNear(
        expected: Int,
        actual: Number,
        what: String
    ) {
        assertTrue(abs(actual.toFloat() - expected) <= 1f, "$what: expected $expected, was $actual")
    }

    /** What a scroller hands on to what it stands in once it has scrolled what it could, written down. */
    private fun recording(handedOn: MutableList<Offset>): NestedScrollConnection = object : NestedScrollConnection {
        override fun onPostScroll(
            consumed: Offset,
            available: Offset,
            source: NestedScrollSource
        ): Offset {
            if (available != Offset.Zero) handedOn += available
            return Offset.Zero
        }
    }

    private fun item(index: Int): String = "item_$index"

    /**
     * The items in a column, or in a row, that shows [SHOWN] of them and scrolls. Its content is padded by [bars]
     * and says so.
     */
    @Composable
    private fun Items(
        scroll: ScrollState,
        bars: PaddingValues,
        upAndDown: Boolean = true
    ) {
        if (upAndDown) {
            Column(modifier = Modifier.height(SHOWN).verticalScroll(scroll).scrollPadding(bars).padding(bars)) {
                repeat(COUNT) { index -> Plain(tag = item(index)) }
            }
        } else {
            Row(modifier = Modifier.width(SHOWN).horizontalScroll(scroll).scrollPadding(bars).padding(bars)) {
                repeat(COUNT) { index -> Plain(tag = item(index)) }
            }
        }
    }

    /** What takes the focus: a square of [ITEM]. */
    @Composable
    private fun Plain(
        tag: String,
        modifier: Modifier = Modifier
    ) {
        Box(modifier = modifier.testTag(tag).size(ITEM).focusable())
    }

    /** What takes the focus with the library's ring around it. */
    @Composable
    private fun Ringed(
        tag: String,
        modifier: Modifier = Modifier
    ) {
        val source = remember { MutableInteractionSource() }
        Box(
            modifier = modifier
                .testTag(tag)
                .size(ITEM)
                .focusRing(source, RectangleShape, Color.Red, RING)
                .focusable(interactionSource = source)
        )
    }

    private companion object {
        const val COUNT = 6
        const val LIST = "list"
        val ITEM = 40.dp
        val SHOWN = 100.dp

        /** What covers an end of the scroller, and what its content is padded by there. */
        val BAR = 30.dp

        /** A smaller padding at the other end, so that the two are told apart. */
        val EDGE = 10.dp
        val RING = 2.dp

        /** How far a ring reaches past its element: the gap and the ring, each as wide as the ring. */
        val REACH = 4.dp

        /** Frames into a scroll that is still on its way, and frames after which it has ended. */
        const val UNDER_WAY = 4
        const val SETTLED = 60
    }
}
