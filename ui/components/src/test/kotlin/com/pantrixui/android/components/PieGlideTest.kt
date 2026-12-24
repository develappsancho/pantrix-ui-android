package com.pantrixui.android.components

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartDataLabelPosition
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.pie.GlidingLabels
import com.pantrixui.android.components.chart.pie.OutsideLabel
import com.pantrixui.android.components.chart.pie.PantrixPieChart
import com.pantrixui.android.components.chart.pie.PieArc
import com.pantrixui.android.components.chart.pie.PieGeometry
import com.pantrixui.android.components.chart.pie.PieSlice
import com.pantrixui.android.components.chart.pie.leadTo
import com.pantrixui.android.components.chart.pie.outsideLabels
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.round
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * The words outside a pie while something about it moves: they go with the slices as the values change, and the line to
 * those of the slice that is pulled out starts at the rim it has there.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class PieGlideTest {
    private fun words(
        index: Int,
        left: Float,
        top: Float
    ): OutsideLabel = OutsideLabel(index, Rect(Offset(left, top), SIZE), emptyList())

    /**
     * Words go from where they were to where they will be by the share of the way the values are; a change on the way
     * takes them from where they are, one that is not set out on leaves them, and words that were not there stand in
     * their place.
     */
    @Test
    fun words_go_from_where_they_were() {
        val gliding = GlidingLabels()
        assertEquals(mapOf(0 to Offset(10f, 0f)), gliding.at(listOf(words(0, 10f, 0f)), share = null), "at first")
        val moved = listOf(words(0, 110f, 40f), words(1, 50f, 50f))
        val new = Offset(50f, 50f)
        assertEquals(mapOf(0 to Offset(10f, 0f), 1 to new), gliding.at(moved, share = null), "not set out")
        assertEquals(mapOf(0 to Offset(10f, 0f), 1 to new), gliding.at(moved, share = 0f))
        assertEquals(mapOf(0 to Offset(60f, 20f), 1 to new), gliding.at(moved, share = 0.5f))
        val again = listOf(words(0, 60f, 120f))
        assertEquals(mapOf(0 to Offset(60f, 20f)), gliding.at(again, share = 0f), "from where they are")
        assertEquals(mapOf(0 to Offset(60f, 70f)), gliding.at(again, share = 0.5f))
        assertEquals(mapOf(0 to Offset(60f, 120f)), gliding.at(again, share = 1f))
    }

    /**
     * The line leaves the rim, and of a slice that is pulled out the rim it has there, no further than its first leg
     * goes; it ends halfway up the words at their side that faces the pie, also while they cross over it.
     */
    @Test
    fun the_line_leaves_the_rim_of_a_slice_where_it_is() {
        val pie = PieGeometry(Offset(200f, 200f), outer = 100f, inner = 0f, gap = 0f, reach = 6f)
        val arc = PieArc(0, 45f, 90f)
        val label = pie.outsideLabels(listOf(arc), { IntSize(40, 10) }, IntSize(400, 400), lead = 8f).single()
        val line = { at: Offset, pulled: Boolean -> pie.leadTo(label, at, arc, 8f, pulled).map(::rounded) }
        val still = label.box.topLeft
        assertEquals(label.lead.map(::rounded), line(still, false))
        assertEquals(listOf(Offset(306f, 200f), Offset(308f, 200f), Offset(316f, 200f)), line(still, true))
        val far = PieGeometry(Offset(200f, 200f), outer = 100f, inner = 0f, gap = 0f, reach = 20f)
        val past = far.leadTo(label, still, arc, 8f, pulled = true).map(::rounded)
        assertEquals(Offset(308f, 200f), past.first(), "no further than the leg")
        // Coming from the pie's other side the words are met at their right.
        assertEquals(Offset(84f, 200f), line(Offset(44f, 195f), false).last())
        assertEquals(Offset(216f, 200f), line(Offset(216f, 195f), false).last())
    }

    /**
     * The words of a slice whose middle goes over to the pie's other side do not jump there: half-way through the
     * change they are written neither where they were nor where they will be.
     */
    @Test
    fun words_do_not_jump_as_the_values_change() = runComposeUiTest {
        var first by mutableStateOf(1)
        val motion = PantrixMotion()
        setContent {
            ColorPage(colors = TOLD_APART, motion = motion) {
                PantrixPieChart(
                    slices = listOf(
                        PieSlice("a", " ", first, color = Color.Transparent),
                        PieSlice("b", "WW", 1, color = Color.Transparent),
                        PieSlice("c", " ", 3, color = Color.Transparent)
                    ),
                    modifier = Modifier.width(320.dp).height(200.dp),
                    legend = null,
                    tooltip = null,
                    labels = ChartDataLabels(format = { " " }, position = ChartDataLabelPosition.Outside),
                    colors = ChartColors(label = INK),
                    tagKey = "glide"
                )
            }
        }
        mainClock.advanceTimeBy(SETTLED)
        waitForIdle()
        mainClock.autoAdvance = false
        val before = assertNotNull(drawnAs(PLOT).boundsOf(INK), "no words")
        // The first slice takes nine parts of thirteen: the second goes past six o'clock, from the right to the left.
        first = 9
        mainClock.advanceTimeByFrame()
        mainClock.advanceTimeByFrame()
        mainClock.advanceTimeByFrame()
        val leaving = assertNotNull(drawnAs(PLOT).boundsOf(INK), "no words as they leave")
        assertTrue(leaving.near(before, by = 60), "they leave from where they were: $leaving from $before")
        mainClock.advanceTimeBy(motion.duration(motion.slow) / 2L)
        val halfway = assertNotNull(drawnAs(PLOT).boundsOf(INK), "no words halfway")
        mainClock.advanceTimeBy(SETTLED)
        val after = assertNotNull(drawnAs(PLOT).boundsOf(INK), "no words after")
        assertTrue(after.right < before.left, "from the right to the left: $before, $after")
        assertTrue(halfway.left < before.left && halfway.left > after.left, "$before, $halfway, $after")
    }

    private fun IntRect.near(
        other: IntRect,
        by: Int
    ): Boolean = abs(left - other.left) <= by && abs(top - other.top) <= by

    private fun rounded(at: Offset): Offset = Offset(round(at.x), round(at.y))

    private companion object {
        val SIZE = Size(20f, 10f)
        val INK = Color(red = 0.1f, green = 0.5f, blue = 0.3f)
        const val PLOT = "PieChart_glide.Plot"
        const val SETTLED = 3000L
    }
}
