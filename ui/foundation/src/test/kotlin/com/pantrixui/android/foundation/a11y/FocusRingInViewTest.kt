package com.pantrixui.android.foundation.a11y

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A scroller brings what takes the focus into view as far as its own edge, and the ring is drawn past that edge. The
 * ring asks for its own room as it appears: the scroller goes that much further, and the ring is whole.
 *
 * Five items of 40dp in a row that shows 100dp of them and scrolls sideways; a ring of 2dp reaches 4dp past an item.
 * The window is in keyboard mode, where the ring is drawn.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class FocusRingInViewTest {
    @Test
    fun a_scroller_shows_the_ring_of_what_takes_the_focus_whole() = runComposeUiTest {
        val scroll = ScrollState(initial = 0)
        setKeyboardContent { Items(scroll) }
        // The fourth item ends at 160dp: 60dp scrolled shows it to its edge, and 4dp more shows its ring.
        onNodeWithTag(item(3)).requestFocus()
        waitForIdle()
        assertEquals(px(ITEM * 4 - SHOWN + REACH), scroll.value, "scrolled to the fourth item and its ring")

        // Back to the second, which starts at 40dp: its ring starts 4dp before that.
        onNodeWithTag(item(1)).requestFocus()
        waitForIdle()
        assertEquals(px(ITEM - REACH), scroll.value, "scrolled back to the second item and its ring")
    }

    /**
     * In touch mode a ring shown only to a keyboard is not drawn, and asks for no room: the scroller brings the item
     * to its edge and no further.
     */
    @Test
    fun in_touch_mode_the_ring_asks_for_no_room() = runComposeUiTest {
        val scroll = ScrollState(initial = 0)
        setContent { Items(scroll) }
        onNodeWithTag(item(3)).requestFocus()
        waitForIdle()
        assertEquals(px(ITEM * 4 - SHOWN), scroll.value, "scrolled to the fourth item's edge")
    }

    /** A ring that is in view already moves nothing: the scroller is where the focus found it. */
    @Test
    fun a_ring_that_is_in_view_moves_nothing() = runComposeUiTest {
        val scroll = ScrollState(initial = 0)
        setKeyboardContent { Items(scroll) }
        onNodeWithTag(item(1)).requestFocus()
        waitForIdle()
        assertEquals(0, scroll.value)
    }

    /** A ring drawn inside its element reaches nowhere past it, and asks for no more than the element has. */
    @Test
    fun a_ring_drawn_inside_asks_for_the_element_alone() = runComposeUiTest {
        val scroll = ScrollState(initial = 0)
        setKeyboardContent { Items(scroll, inset = true) }
        onNodeWithTag(item(3)).requestFocus()
        waitForIdle()
        assertEquals(px(ITEM * 4 - SHOWN), scroll.value)
    }

    /**
     * There is nothing to scroll to past the last item: the scroller goes to its end, and the ring's far side is
     * what the scroller's content has to leave room for.
     */
    @Test
    fun at_the_end_of_what_it_holds_a_scroller_goes_no_further_than_its_end() = runComposeUiTest {
        val scroll = ScrollState(initial = 0)
        setKeyboardContent { Items(scroll) }
        onNodeWithTag(item(COUNT - 1)).requestFocus()
        waitForIdle()
        assertEquals(scroll.maxValue, scroll.value)
        assertEquals(px(ITEM * COUNT - SHOWN), scroll.value)
    }

    /**
     * A scroller asked for more than it holds scrolls nothing, and hands what it could not scroll on to what it
     * stands in as a drag of the user's: a sheet would be moved by it. At both ends of what is scrolled, and in a
     * scroller whose content fits it, the ring asks for nothing that cannot be scrolled to, and nothing is handed on.
     */
    @Test
    fun a_ring_at_an_end_of_what_is_scrolled_hands_no_scroll_on() = runComposeUiTest {
        val scroll = ScrollState(initial = 0)
        var count by mutableStateOf(COUNT)
        val handedOn = mutableListOf<Offset>()
        setKeyboardContent { Box(Modifier.nestedScroll(recording(handedOn))) { Items(scroll, count = count) } }
        listOf(0, COUNT - 1, 0).forEach { index ->
            onNodeWithTag(item(index)).requestFocus()
            waitForIdle()
        }
        assertEquals(0, scroll.value)
        assertEquals(emptyList(), handedOn, "at the ends of what is scrolled")

        // Two items fit what the scroller shows: nothing is scrolled, and nothing is asked for.
        count = 2
        waitForIdle()
        listOf(1, 0).forEach { index ->
            onNodeWithTag(item(index)).requestFocus()
            waitForIdle()
        }
        assertEquals(emptyList(), handedOn, "where what is scrolled fits")
    }

    /** A column that scrolls is asked as a row is: for the ring over the item and under it. */
    @Test
    fun a_column_that_scrolls_shows_the_ring_over_and_under_what_takes_the_focus() = runComposeUiTest {
        val scroll = ScrollState(initial = 0)
        val handedOn = mutableListOf<Offset>()
        setKeyboardContent { Box(Modifier.nestedScroll(recording(handedOn))) { Items(scroll, upAndDown = true) } }
        onNodeWithTag(item(3)).requestFocus()
        waitForIdle()
        assertEquals(px(ITEM * 4 - SHOWN + REACH), scroll.value, "scrolled to the fourth item and its ring")
        onNodeWithTag(item(1)).requestFocus()
        waitForIdle()
        assertEquals(px(ITEM - REACH), scroll.value, "scrolled back to the second item and its ring")
        // At its two ends nothing is asked for that the column does not hold.
        listOf(0, COUNT - 1).forEach { index ->
            onNodeWithTag(item(index)).requestFocus()
            waitForIdle()
        }
        // To the pixel or one short of it: the scroll's last step can end a share of a pixel before its end, which a
        // scroller that counts whole pixels shows as one.
        assertTrue(scroll.maxValue - scroll.value <= 1, "scrolled to ${scroll.value} of ${scroll.maxValue}")
        assertEquals(emptyList(), handedOn, "at the ends of what the column scrolls")
    }

    /**
     * What scrolls both ways shows the ring on all four sides: each way is asked of what scrolls that way, and one
     * being found does not end the looking for the other.
     */
    @Test
    fun what_scrolls_both_ways_shows_the_ring_on_every_side() = runComposeUiTest {
        val sideways = ScrollState(initial = 0)
        val upAndDown = ScrollState(initial = 0)
        setKeyboardContent {
            PantrixTheme {
                Column(modifier = Modifier.size(SHOWN).horizontalScroll(sideways).verticalScroll(upAndDown)) {
                    repeat(COUNT) { row ->
                        Row { repeat(COUNT) { column -> Item(tag = "cell_${row}_$column") } }
                    }
                }
            }
        }
        onNodeWithTag("cell_3_3").requestFocus()
        waitForIdle()
        val there = px(ITEM * 4 - SHOWN + REACH)
        assertEquals(there to there, sideways.value to upAndDown.value)
        onNodeWithTag("cell_1_1").requestFocus()
        waitForIdle()
        val back = px(ITEM - REACH)
        assertEquals(back to back, sideways.value to upAndDown.value)
    }

    /**
     * A row that scrolls in a column that scrolls: the ring is asked of each the way it scrolls. The row is found
     * first, and the looking goes on for what scrolls up and down. The row ends where the column's view ends: its
     * items are in view, the foot of their rings is not, and the column goes that little further.
     */
    @Test
    fun a_row_in_a_column_that_scrolls_has_its_ring_shown_whole_both_ways() = runComposeUiTest {
        val outer = ScrollState(initial = 0)
        val inner = ScrollState(initial = 0)
        setKeyboardContent {
            PantrixTheme {
                Column(modifier = Modifier.size(SHOWN).verticalScroll(outer)) {
                    Box(Modifier.size(SHOWN - ITEM))
                    Row(modifier = Modifier.width(SHOWN).horizontalScroll(inner)) {
                        repeat(COUNT) { index -> Item(tag = item(index)) }
                    }
                    Box(Modifier.size(SHOWN))
                }
            }
        }
        onNodeWithTag(item(1)).requestFocus()
        waitForIdle()
        assertEquals(0 to px(REACH), inner.value to outer.value, "the second item: the column, by the ring's foot")
        onNodeWithTag(item(3)).requestFocus()
        waitForIdle()
        assertEquals(px(ITEM * 4 - SHOWN + REACH), inner.value, "the fourth item: the row, to it and its ring")
        assertEquals(px(REACH), outer.value)
    }

    /**
     * A row that scrolls inside another that scrolls the same way: the ring's room is what the nearer one holds. Its
     * first item has nothing before it there, though the outer row has: asked by the outer row's measure, the inner
     * one would be asked for what it cannot scroll to.
     */
    @Test
    fun of_two_scrollers_one_in_the_other_the_nearer_says_how_far_the_ring_is_shown() = runComposeUiTest {
        val outer = ScrollState(initial = 0)
        val inner = ScrollState(initial = 0)
        val handedOn = mutableListOf<Offset>()
        setKeyboardContent {
            PantrixTheme {
                Row(modifier = Modifier.nestedScroll(recording(handedOn)).width(SHOWN * 2).horizontalScroll(outer)) {
                    Box(Modifier.size(ITEM))
                    Row(modifier = Modifier.width(SHOWN).horizontalScroll(inner)) {
                        repeat(COUNT) { index -> Item(tag = item(index)) }
                    }
                    Box(Modifier.size(SHOWN * 2))
                }
            }
        }
        onNodeWithTag(item(0)).requestFocus()
        waitForIdle()
        assertEquals(0 to 0, outer.value to inner.value)
        assertEquals(emptyList(), handedOn, "from the first item of the inner row")
        onNodeWithTag(item(3)).requestFocus()
        waitForIdle()
        assertEquals(px(ITEM * 4 - SHOWN + REACH), inner.value, "the inner row, to its fourth item and its ring")
        assertEquals(0, outer.value)
    }

    /** The same of two columns, one in the other: the nearer one is what the ring's room is measured in. */
    @Test
    fun of_two_columns_one_in_the_other_the_nearer_says_how_far_the_ring_is_shown() = runComposeUiTest {
        val outer = ScrollState(initial = 0)
        val inner = ScrollState(initial = 0)
        val handedOn = mutableListOf<Offset>()
        setKeyboardContent {
            PantrixTheme {
                val around = Modifier.nestedScroll(recording(handedOn))
                Column(modifier = around.height(SHOWN * 2).verticalScroll(outer)) {
                    Box(Modifier.size(ITEM))
                    Column(modifier = Modifier.height(SHOWN).verticalScroll(inner)) {
                        repeat(COUNT) { index -> Item(tag = item(index)) }
                    }
                    Box(Modifier.size(SHOWN * 2))
                }
            }
        }
        onNodeWithTag(item(0)).requestFocus()
        waitForIdle()
        assertEquals(0 to 0, outer.value to inner.value)
        assertEquals(emptyList(), handedOn, "from the first item of the inner column")
        onNodeWithTag(item(3)).requestFocus()
        waitForIdle()
        assertEquals(px(ITEM * 4 - SHOWN + REACH), inner.value, "the inner column, to its fourth item and its ring")
    }

    /**
     * A lazy list places its items one by one in a place of its own size: nothing in it is larger than where it
     * stands, and how far its items go on cannot be told. It is asked for the item alone, as Compose asks it, at its
     * two ends and between them, whichever way it scrolls.
     */
    @Test
    fun a_lazy_list_is_asked_for_the_item_alone() = runComposeUiTest {
        var upAndDown by mutableStateOf(false)
        val handedOn = mutableListOf<Offset>()
        setKeyboardContent {
            PantrixTheme {
                val around = Modifier.nestedScroll(recording(handedOn)).testTag(LIST)
                if (upAndDown) {
                    LazyColumn(modifier = around.height(SHOWN)) { items(COUNT) { index -> Item(tag = item(index)) } }
                } else {
                    LazyRow(modifier = around.width(SHOWN)) { items(COUNT) { index -> Item(tag = item(index)) } }
                }
            }
        }
        listOf(false, true).forEach { column ->
            upAndDown = column
            waitForIdle()
            // The first item, and the third, which is half in view and is scrolled to.
            listOf(0, 2).forEach { index ->
                onNodeWithTag(item(index)).requestFocus()
                waitForIdle()
            }
            // The last: a lazy list has it only once it is scrolled to.
            onNodeWithTag(LIST).performScrollToIndex(COUNT - 1)
            waitForIdle()
            onNodeWithTag(item(COUNT - 1)).requestFocus()
            waitForIdle()
            assertEquals(emptyList(), handedOn, if (column) "by a lazy column" else "by a lazy row")
        }
    }

    private fun ComposeUiTest.px(length: Dp): Int = with(density) { length.roundToPx() }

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

    /** The items in a row, or with [upAndDown] in a column, that shows [SHOWN] of them and scrolls. */
    @Composable
    private fun Items(
        scroll: ScrollState,
        inset: Boolean = false,
        count: Int = COUNT,
        upAndDown: Boolean = false
    ) {
        PantrixTheme {
            if (upAndDown) {
                Column(modifier = Modifier.height(SHOWN).verticalScroll(scroll)) {
                    repeat(count) { index -> Item(tag = item(index), inset = inset) }
                }
            } else {
                Row(modifier = Modifier.width(SHOWN).horizontalScroll(scroll)) {
                    repeat(count) { index -> Item(tag = item(index), inset = inset) }
                }
            }
        }
    }

    /** What takes the focus: a square of [ITEM] with the library's ring around it, or inside it. */
    @Composable
    private fun Item(
        tag: String,
        inset: Boolean = false
    ) {
        val source = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .testTag(tag)
                .size(ITEM)
                .focusRing(source, RectangleShape, Color.Red, RING, inset = inset)
                .focusable(interactionSource = source)
        )
    }

    private companion object {
        const val COUNT = 5
        const val LIST = "list"
        val ITEM = 40.dp
        val SHOWN = 100.dp
        val RING = 2.dp

        /** How far a ring reaches past its element: the gap and the ring, each as wide as the ring. */
        val REACH = 4.dp
    }
}
