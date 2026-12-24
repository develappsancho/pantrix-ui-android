package com.pantrixui.android.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import com.pantrixui.android.components.data.graph.GraphDirection
import com.pantrixui.android.components.data.graph.GraphLink
import com.pantrixui.android.components.data.graph.GraphNode
import com.pantrixui.android.components.data.graph.GraphPlan
import com.pantrixui.android.components.data.graph.GraphRoom
import com.pantrixui.android.components.data.graph.GraphState
import com.pantrixui.android.components.data.graph.graphShape
import com.pantrixui.android.components.data.graph.layOut
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A graph's state: the zoom kept to its range, a fit asked for before the graph is laid out done once it is, the
 * ground kept within its edges and moved only along a way it is larger than its view, and a card brought into view
 * by the shorter way.
 */
@RunWith(RobolectricTestRunner::class)
class GraphStateTest {
    @Test
    fun the_zoom_steps_within_its_range() {
        val state = GraphState(initialZoom = 3f, zoomRange = 0.5f..2f)
        assertEquals(2f, state.zoom, "an initial zoom past the range starts at its end")
        assertFalse(state.canZoomIn)
        state.zoomOut()
        assertEquals(2f / GraphState.STEP, state.zoom, 1e-4f)
        state.zoomTo(0.1f)
        assertEquals(0.5f, state.zoom)
        assertFalse(state.canZoomOut)
        assertTrue(state.canZoomIn)
    }

    /** A fit asked for before the layout is done when it comes: a wide graph at less than its size, in the middle. */
    @Test
    fun a_fit_waits_for_the_layout_and_sets_the_graph_in_the_middle() {
        val state = GraphState()
        state.fit()
        state.padding = PADDING
        state.laidOut(plan(WIDE), VIEW)
        val plan = plan(WIDE)
        assertEquals((VIEW.width - PADDING * 2) / plan.width, state.zoom, 1e-4f)
        assertEquals((VIEW.height - plan.height * state.zoom) / 2f, state.pan.y, 0.5f)
        // A graph smaller than its view is fitted at its own size.
        val small = GraphState()
        small.padding = PADDING
        small.laidOut(plan(2), VIEW)
        small.fit()
        assertEquals(1f, small.zoom)
    }

    /**
     * The graph's own zoom buttons take the view's foot: a fit sets the cards over them, and a graph taller than what
     * is left is moved until its last card is out from under them. A view that is hardly taller than the buttons is the
     * cards' whole.
     */
    @Test
    fun the_cards_are_fitted_over_the_zoom_buttons_and_come_out_from_under_them() {
        val state = GraphState(initialZoom = 1f, zoomRange = 1f..2f)
        state.padding = PADDING
        val plan = plan(2)
        state.laidOut(plan, VIEW, foot = FOOT)
        state.fit()
        assertEquals((VIEW.height - FOOT - plan.height) / 2f, state.pan.y, 0.5f)
        state.zoomTo(2f)
        state.panBy(Offset(0f, -10_000f))
        val foot = state.pan.y + plan.height * 2f
        assertTrue(foot <= VIEW.height - FOOT - PADDING + 0.5f, "the last card ends at $foot")
        val low = GraphState()
        low.padding = PADDING
        val lowView = Size(VIEW.width, FOOT + PADDING)
        low.laidOut(plan, lowView, foot = FOOT)
        low.fit()
        val whole = GraphState()
        whole.padding = PADDING
        whole.laidOut(plan, lowView)
        whole.fit()
        assertEquals(whole.pan to whole.zoom, low.pan to low.zoom)
    }

    /** The ground goes no further than its edge, and along a way it fits it does not move. */
    @Test
    fun the_ground_stays_within_its_edges() {
        val state = GraphState()
        state.padding = PADDING
        state.laidOut(plan(WIDE), VIEW)
        assertEquals(Offset(PADDING, PADDING), state.pan, "the start at the view's start")
        assertEquals(Offset.Zero, state.panBy(Offset(100f, 0f)), "nothing before the start")
        val moved = state.panBy(Offset(-100_000f, 50f))
        val end = VIEW.width - plan(WIDE).width - PADDING
        assertEquals(Offset(end - PADDING, 0f), moved, "to the end and not down: the graph fits the view's height")
    }

    /** A card is brought into view by the shorter way, with the room around it; one in view stays where it is. */
    @Test
    fun a_card_is_brought_into_view_by_the_shorter_way() {
        val state = GraphState()
        state.padding = PADDING
        val plan = plan(WIDE)
        state.laidOut(plan, VIEW)
        val first = plan.boxOf(0)
        assertEquals(state.pan, state.panShowing(first), "in view already")
        val last = plan.boxOf(WIDE - 1)
        val shown = state.panShowing(last)
        assertEquals(VIEW.width - PADDING, last.right + shown.x, 0.5f)
        // From the right, a card larger than the view shows its right side, where it starts.
        state.rtl = true
        val large = Rect(0f, 0f, VIEW.width * 2, 10f)
        assertEquals(VIEW.width - PADDING, large.right + state.panShowing(large).x, 0.5f)
    }

    private fun plan(count: Int): GraphPlan = layOut(
        graphShape(
            List(count) { GraphNode("n$it", "n$it") },
            List(count - 1) { GraphLink("n$it", "n${it + 1}") },
            expanded = null
        ),
        GraphRoom(GraphDirection.StartToEnd, layerGap = 64f, siblingGap = 16f, rtl = false)
    ) { 100f to 40f }

    private companion object {
        const val WIDE = 6
        const val PADDING = 16f
        const val FOOT = 44f
        val VIEW = Size(600f, 400f)
    }
}
