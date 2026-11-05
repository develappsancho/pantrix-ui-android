package com.pantrixui.android.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.scrollbar.BarGeometry
import com.pantrixui.android.components.elements.scrollbar.ScrollBar
import com.pantrixui.android.components.elements.scrollbar.ScrollSpan
import com.pantrixui.android.components.elements.scrollbar.scrolledBy
import com.pantrixui.android.components.elements.scrollbar.span
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame

/**
 * The scroll bars the views of data share: how far a scroller is along what it holds, where a thumb stands for that
 * and how long it is, how far a dragged thumb scrolls, and which bar a mouse catches.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ScrollBarsTest {
    /** A thumb is as long as the share of the document on the screen, and stands where that share is. */
    @Test
    fun a_thumb_is_as_long_as_the_share_on_the_screen_and_stands_where_it_is() {
        val quarter = ScrollSpan(shown = 0.25f, before = 0.5f, hidden = 300f)
        assertEquals(75f to 50f, quarter.thumb(track = 200f, least = 24f))
        assertEquals(0f to 50f, quarter.copy(before = 0f).thumb(track = 200f, least = 24f))
        assertEquals(150f to 50f, quarter.copy(before = 1f).thumb(track = 200f, least = 24f))
        // A long document's thumb is still long enough to be caught, and ends where the track does.
        val long = ScrollSpan(shown = 0.01f, before = 1f, hidden = 9900f)
        assertEquals(176f to 24f, long.thumb(track = 200f, least = 24f))
        assertEquals(0f to 10f, long.thumb(track = 10f, least = 24f), "a track shorter than the shortest thumb")
        assertEquals(0f to 200f, ScrollSpan(1.5f, 0.5f, 0f).thumb(200f, 24f), "no longer than its track")
    }

    /** The thumb goes from one end of its track to the other while the document goes from its start to its end. */
    @Test
    fun a_thumb_dragged_along_its_track_scrolls_the_document_by_its_share() {
        val quarter = ScrollSpan(shown = 0.25f, before = 0f, hidden = 300f)
        assertEquals(30f, quarter.scrolledBy(along = 15f, track = 200f, least = 24f))
        assertEquals(-300f, quarter.scrolledBy(along = -150f, track = 200f, least = 24f), "from end to start")
        assertEquals(0f, ScrollSpan(1f, 0f, 0f).scrolledBy(along = 15f, track = 200f, least = 24f), "nowhere to go")
    }

    /**
     * A mouse catches a bar by the strip along its edge: the side's under what stands in the corner, the foot's
     * along the bottom, the side's where the two meet, and neither where it has nothing to scroll.
     */
    @Test
    fun a_bar_is_caught_by_the_strip_along_its_edge_while_it_has_something_to_scroll() {
        val span = ScrollSpan(shown = 0.5f, before = 0f, hidden = 100f)
        val down = ScrollBar(span = { span }, scrollBy = {}, moving = { false })
        val across = ScrollBar(span = { span }, scrollBy = {}, moving = { false })
        val still = ScrollBar(span = { null }, scrollBy = {}, moving = { false })
        val bars = BarGeometry(Size(300f, 200f), top = 32f, least = 24f, room = 12f)
        assertSame(down, bars.barAt(Offset(295f, 100f), down, across))
        assertSame(down, bars.barAt(Offset(288f, 32f), down, across), "the strip's own edges")
        assertNull(bars.barAt(Offset(287f, 100f), down, across), "a pixel before the strip")
        assertNull(bars.barAt(Offset(295f, 31f), down, across), "over the bar, in the corner")
        assertSame(across, bars.barAt(Offset(100f, 195f), down, across))
        assertSame(across, bars.barAt(Offset(0f, 188f), down, across))
        assertNull(bars.barAt(Offset(100f, 187f), down, across))
        assertSame(down, bars.barAt(Offset(295f, 195f), down, across), "where the two strips meet")
        assertNull(bars.barAt(Offset(295f, 100f), still, across), "a side with nothing to scroll")
        assertSame(across, bars.barAt(Offset(295f, 195f), still, across), "the foot's, where the side has none")
        assertNull(bars.barAt(Offset(100f, 195f), down, still))
        assertNull(bars.barAt(Offset(100f, 195f), down, null), "a view that does not scroll sideways")
        assertEquals(168f, bars.track(vertical = true), "the side's track, under the corner")
        assertEquals(300f, bars.track(vertical = false))
        assertEquals(0f, BarGeometry(Size(300f, 20f), 32f, 24f, 12f).track(vertical = true), "a view lower than it")
        assertEquals(42f to 84f, bars.thumb(span.copy(before = 0.5f), vertical = true))
    }

    /**
     * How far a list is along its lines is read from the lines on its screen: here twenty of fifty pixels each with
     * ten pixels of padding before and after them, in a viewport of two hundred. 1020 pixels, 820 of them hidden.
     */
    @Test
    fun a_list_s_span_is_the_share_on_its_screen_and_the_share_before_it() = runComposeUiTest {
        val state = LazyListState()
        assertNull(state.span(), "a list that was not laid out")
        var count by mutableStateOf(LINES)
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                LazyColumn(
                    modifier = Modifier.size(100.dp, VIEWPORT.dp),
                    state = state,
                    contentPadding = PaddingValues(vertical = PADDING.dp)
                ) {
                    items(count) { Box(Modifier.fillMaxWidth().height(LINE.dp)) }
                }
            }
        }
        val hidden = LINES * LINE + PADDING * 2 - VIEWPORT
        val shown = VIEWPORT / (VIEWPORT + hidden)
        assertSpan(ScrollSpan(shown, before = 0f, hidden), state.span(), "at the start")
        runOnIdle { state.dispatchRawDelta(hidden / 2) }
        waitForIdle()
        assertSpan(ScrollSpan(shown, before = 0.5f, hidden), state.span(), "half way")
        runOnIdle { state.dispatchRawDelta(hidden / 4) }
        waitForIdle()
        assertSpan(ScrollSpan(shown, before = 0.75f, hidden), state.span(), "three quarters of the way")
        runOnIdle { state.dispatchRawDelta(hidden) }
        waitForIdle()
        assertSpan(ScrollSpan(shown, before = 1f, hidden), state.span(), "at the end")
        // Three lines and their padding fit in the viewport: there is nothing to scroll.
        count = 3
        waitForIdle()
        assertNull(state.span(), "a list whose lines all fit")
    }

    /** A scroller knows how much it hides: five hundred pixels in a viewport of two hundred hide three hundred. */
    @Test
    fun a_scroller_s_span_is_the_share_on_its_screen_and_the_share_before_it() = runComposeUiTest {
        val state = ScrollState(0)
        assertNull(state.span(), "a scroller that was not laid out")
        var wide by mutableStateOf(WIDE.dp)
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                Box(Modifier.size(VIEWPORT.dp, LINE.dp).horizontalScroll(state)) { Box(Modifier.size(wide, LINE.dp)) }
            }
        }
        val hidden = WIDE - VIEWPORT
        val shown = VIEWPORT / WIDE
        assertSpan(ScrollSpan(shown, before = 0f, hidden), state.span(), "at the start")
        runOnIdle { state.dispatchRawDelta(hidden / 4) }
        waitForIdle()
        assertSpan(ScrollSpan(shown, before = 0.25f, hidden), state.span(), "a quarter of the way")
        runOnIdle { state.dispatchRawDelta(hidden) }
        waitForIdle()
        assertSpan(ScrollSpan(shown, before = 1f, hidden), state.span(), "at the end")
        wide = VIEWPORT.dp
        waitForIdle()
        assertNull(state.span(), "a scroller whose content fits")
    }

    /** Two spans are the same to a thousandth: a share is a division, and is not the same number on every target. */
    private fun assertSpan(
        expected: ScrollSpan,
        actual: ScrollSpan?,
        what: String
    ) {
        val span = assertNotNull(actual, what)
        assertEquals(expected.shown, span.shown, A_THOUSANDTH, "$what, the share on the screen")
        assertEquals(expected.before, span.before, A_THOUSANDTH, "$what, the share before it")
        assertEquals(expected.hidden, span.hidden, A_THOUSANDTH * expected.hidden, "$what, what is hidden")
    }

    private companion object {
        // A list of known sizes, in pixels, for reading a span.
        const val LINES = 20
        const val LINE = 50f
        const val PADDING = 10f
        const val VIEWPORT = 200f
        const val WIDE = 500f
        const val A_THOUSANDTH = 0.001f
    }
}
