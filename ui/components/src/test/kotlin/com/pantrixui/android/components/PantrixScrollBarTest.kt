package com.pantrixui.android.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.scrollbar.pantrixScrollBar
import com.pantrixui.android.components.elements.scrollbar.pantrixVerticalScroll
import com.pantrixui.android.components.elements.text.PantrixText
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A screen's own content with Pantrix's scroll bar: a column that scrolls with it, and a lazy list that takes it on its
 * own modifier. How the bar itself is measured and caught is held by [ScrollBarsTest].
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PantrixScrollBarTest {
    @Test
    fun a_column_with_the_bar_scrolls_as_a_scrolling_column_does() = runComposeUiTest {
        lateinit var state: ScrollState
        setContent {
            TestTheme {
                state = rememberScrollState()
                Page(state)
            }
        }
        onNodeWithTag(PAGE).performTouchInput { swipeUp() }
        waitForIdle()
        assertTrue(state.value > 0, "the column scrolled: ${state.value}")
    }

    /**
     * The thumb stands at the top of the window while the column is at its top, and at the bottom once it is at its
     * end: it is drawn over the window, and does not scroll away with the content. A mouse over the bar's strip shows
     * the thumb while the column is still.
     */
    @Test
    fun the_thumb_stands_in_the_window_where_the_share_on_the_screen_is() = runComposeUiTest {
        lateinit var state: ScrollState
        setContent {
            TestTheme(colors = LIGHT_THEME) {
                state = rememberScrollState()
                Page(state)
            }
        }
        onNodeWithTag(PAGE).performMouseInput { moveTo(Offset(width - THUMB_FROM_THE_EDGE_PX.toFloat(), centerY)) }
        waitForIdle()
        val atTop = drawnAs(PAGE)
        val bar = atTop.width - THUMB_FROM_THE_EDGE_PX
        assertTrue(!atTop[bar, 4].isCloseTo(LIGHT_THEME.background), "the thumb is at the top")
        assertClose(LIGHT_THEME.background, atTop[bar, atTop.height - 4], "under the thumb")
        runOnIdle { state.dispatchRawDelta(state.maxValue.toFloat()) }
        waitForIdle()
        val atEnd = drawnAs(PAGE)
        assertClose(LIGHT_THEME.background, atEnd[bar, 4], "over the thumb at the end")
        assertTrue(!atEnd[bar, atEnd.height - 4].isCloseTo(LIGHT_THEME.background), "the thumb is at the bottom")
    }

    /** A mouse that drags the thumb scrolls the column by the share it was dragged. */
    @Test
    fun a_mouse_that_drags_the_thumb_scrolls_the_column() = runComposeUiTest {
        lateinit var state: ScrollState
        setContent {
            TestTheme {
                state = rememberScrollState()
                Page(state)
            }
        }
        dragTheThumb(PAGE)
        assertTrue(state.value > 0, "dragging the thumb scrolled the column: ${state.value}")
    }

    @Test
    fun a_lazy_list_takes_the_bar_on_its_own_modifier_and_a_drag_of_the_thumb_scrolls_it() = runComposeUiTest {
        lateinit var state: LazyListState
        setContent {
            TestTheme {
                state = rememberLazyListState()
                LazyColumn(Modifier.size(200.dp, 300.dp).testTag(LIST).pantrixScrollBar(state), state = state) {
                    items(ROWS) { Row(it) }
                }
            }
        }
        assertEquals(0, state.firstVisibleItemIndex)
        dragTheThumb(LIST)
        val first = state.firstVisibleItemIndex
        assertTrue(first > 0, "dragging the thumb scrolled the list: $first")
    }

    /**
     * A far drag of a long list's thumb puts the list where the thumb is and builds the rows on the screen there: a
     * list scrolled by pixels builds every row it passes, tens of thousands in a frame for one drag of this one.
     */
    @Test
    fun a_far_drag_of_a_long_list_s_thumb_puts_it_there_and_builds_only_the_rows_on_the_screen() = runComposeUiTest {
        lateinit var state: LazyListState
        val built = mutableSetOf<Int>()
        setContent {
            TestTheme {
                state = rememberLazyListState()
                LazyColumn(Modifier.size(200.dp, 300.dp).testTag(LIST).pantrixScrollBar(state), state = state) {
                    items(LONG) { index ->
                        SideEffect { built += index }
                        Row(index)
                    }
                }
            }
        }
        waitForIdle()
        built.clear()
        onNodeWithTag(LIST).performMouseInput {
            moveTo(Offset(width - THUMB_FROM_THE_EDGE_PX.toFloat(), 8f))
            press()
            moveBy(Offset(0f, height / 2f))
            release()
        }
        waitForIdle()
        val first = state.firstVisibleItemIndex
        assertTrue(first in LONG * 4 / 10..LONG * 6 / 10, "half way down the track, half way down the list: $first")
        assertTrue(built.size < 40, "the rows built on the way: ${built.size}")
    }

    /** Presses the thumb near the top of the node tagged [tag], at its end, and drags it down. */
    private fun ComposeUiTest.dragTheThumb(tag: String) {
        onNodeWithTag(tag).performMouseInput {
            moveTo(Offset(width - THUMB_FROM_THE_EDGE_PX.toFloat(), 8f))
            press()
            moveBy(Offset(0f, 30f))
            moveBy(Offset(0f, 30f))
            release()
        }
        waitForIdle()
    }
}

/** A column 300 tall of [ROWS] rows, each 40 tall, that scrolls by [state] with the bar. */
@Composable
private fun Page(state: ScrollState) {
    Column(
        Modifier
            .size(200.dp, 300.dp)
            .testTag(PAGE)
            .background(LIGHT_THEME.background)
            .pantrixVerticalScroll(state)
    ) {
        repeat(ROWS) { Row(it) }
    }
}

@Composable
private fun Row(index: Int) {
    PantrixText("Row $index", Modifier.fillMaxWidth().height(40.dp), color = Color.Transparent)
}

private const val PAGE = "page"
private const val LIST = "list"
private const val ROWS = 30

/** The rows of a list too long to scroll by pixels across. */
private const val LONG = 100_000

/** Where the thumb is drawn, in pixels from the window's end: its inset and half its width. */
private const val THUMB_FROM_THE_EDGE_PX = 4
