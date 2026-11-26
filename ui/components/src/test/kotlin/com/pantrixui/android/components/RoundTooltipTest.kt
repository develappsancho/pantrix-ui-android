package com.pantrixui.android.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.common.roundTooltipAt
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Where the tooltip of a round chart stands: beside the chart where its box has room, and otherwise across the
 * chart's middle from the place it is about, which reaches from the middle to the rim, and past a ring's hole.
 *
 * The chart of these tests stands in the middle of a box of 400 by 300, and its card is 80 by 40: the box has room
 * for the card beside a chart whose rim and a gap end no further than 120 from its middle.
 */
@RunWith(RobolectricTestRunner::class)
class RoundTooltipTest {
    private val box = IntSize(400, 300)
    private val center = Offset(200f, 150f)
    private val card = IntSize(80, 40)

    private fun spoke(
        by: Offset,
        past: Float = LARGE,
        tooltip: IntSize = card,
        hole: Float = 0f
    ): IntOffset = roundTooltipAt(tooltip, by, center, past, GAP, box, hole)

    /**
     * Where the box has room beside the chart the card stands there, past the rim on the side the point is on,
     * with its middle at the point's height: to the right of a point on the upright through the chart's middle
     * too, which a point is on to half a pixel.
     */
    @Test
    fun the_card_stands_beside_the_chart_where_there_is_room() {
        assertEquals(IntOffset(300, 80), spoke(Offset(260f, 100f), SMALL), "to the right of a point on the right")
        assertEquals(IntOffset(20, 180), spoke(Offset(140f, 200f), SMALL), "to the left of one on the left")
        assertEquals(IntOffset(300, 80), spoke(Offset(200f, 100f), SMALL), "to the right of one in the middle")
        assertEquals(IntOffset(300, 80), spoke(Offset(199.5f, 100f), SMALL), "to half a pixel")
        assertEquals(IntOffset(20, 80), spoke(Offset(199.4f, 100f), SMALL), "and to the left of one past it")
        assertEquals(IntOffset(320, 80), spoke(Offset(260f, 100f), JUST), "with just the room at the right")
        assertEquals(IntOffset(0, 180), spoke(Offset(140f, 200f), JUST), "and at the left")
        assertEquals(IntOffset(300, 80), spoke(Offset(260f, 100f), SMALL, hole = 40f), "a hole changes nothing there")
        // A pixel short of the room, and the card is not beside the chart.
        assertEquals(IntOffset(220, 158), spoke(Offset(260f, 100f), JUST + 1f), "under the middle from a spoke")
        assertEquals(IntOffset(100, 102), spoke(Offset(140f, 200f), JUST + 1f), "and over it from another")
    }

    /**
     * A ring's card keeps a gap past its hole, over the middle for a slice under it and under it for one over it
     * or level with it, so that what the ring holds in its hole stays in sight.
     */
    @Test
    fun the_card_keeps_clear_of_a_ring_s_hole() {
        assertEquals(IntOffset(220, 72), spoke(Offset(260f, 200f), hole = 30f), "over the hole for a slice under it")
        assertEquals(IntOffset(220, 188), spoke(Offset(260f, 150f), hole = 30f), "under it for one level with it")
        assertEquals(IntOffset(100, 188), spoke(Offset(140f, 100f), hole = 30f), "and for one over it")
        assertEquals(IntOffset(220, 0), spoke(Offset(260f, 200f), hole = 110f), "the box's top before its hole")
        assertEquals(IntOffset(220, 260), spoke(Offset(260f, 100f), hole = 110f), "and its foot")
    }

    /**
     * Where there is none the card of a spoke stands across the chart's middle from it: over the middle for a
     * place under it, under the middle for a place over it or level with it, as far along as the place's heart. A
     * place is level with the middle to half a pixel, which is more than the arithmetic of a turn leaves.
     */
    @Test
    fun the_card_of_a_spoke_stands_across_the_middle_from_it() {
        assertEquals(IntOffset(220, 102), spoke(Offset(260f, 200f)), "over the middle for a place under it")
        assertEquals(IntOffset(220, 102), spoke(Offset(260f, 150.6f)), "however little under it")
        assertEquals(IntOffset(220, 158), spoke(Offset(260f, 150.5f)), "under the middle for a place level with it")
        assertEquals(IntOffset(220, 158), spoke(Offset(260f, 150f)), "to the pixel")
        assertEquals(IntOffset(100, 158), spoke(Offset(140f, 100f)), "and for a place over it")
    }

    /** Wherever it stands, the card stays inside the box: at a side, at the foot, and at the top of a small box. */
    @Test
    fun the_card_stays_inside_the_box() {
        assertEquals(IntOffset(320, 158), spoke(Offset(390f, 100f)), "a spoke's at the right side")
        assertEquals(IntOffset(0, 102), spoke(Offset(10f, 200f)), "and at the left")
        val tall = IntSize(80, 200)
        assertEquals(IntOffset(220, 0), spoke(Offset(260f, 200f), tooltip = tall), "at the top, over the middle")
        assertEquals(IntOffset(220, 100), spoke(Offset(260f, 100f), tooltip = tall), "at the foot, under it")
        val huge = IntSize(500, 400)
        assertEquals(IntOffset.Zero, spoke(Offset(260f, 100f), tooltip = huge), "at the box's corner")
    }

    private companion object {
        /** How far from its middle the rim and a gap of a chart end that leaves room beside it, and just leaves it. */
        const val SMALL = 100f
        const val JUST = 120f

        /** The same of a chart that fills its box from side to side. */
        const val LARGE = 130f

        /** Between the card and what it stands over or under. */
        const val GAP = 8
    }
}
