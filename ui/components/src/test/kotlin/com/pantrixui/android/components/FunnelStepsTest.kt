package com.pantrixui.android.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.PlacedWords
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPaint
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.funnel.FunnelDrawn
import com.pantrixui.android.components.chart.funnel.FunnelLoss
import com.pantrixui.android.components.chart.funnel.FunnelModel
import com.pantrixui.android.components.chart.funnel.FunnelParts
import com.pantrixui.android.components.chart.funnel.FunnelStage
import com.pantrixui.android.components.chart.funnel.FunnelWords
import com.pantrixui.android.components.chart.funnel.LossPaint
import com.pantrixui.android.components.chart.funnel.paintedBy
import com.pantrixui.android.components.chart.tile.TileFoot
import com.pantrixui.android.components.chart.tile.TileRoom
import com.pantrixui.android.components.elements.divider.DividerDash
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * A funnel drawn as steps, bars standing on the chart's edge, and what each stage lost against the one before it: a
 * box as large as that stage behind the stage's bar, with how many were lost written where the bar leaves room. In a
 * writing of six pixels to a letter and ten to a line; two stages are two pixels apart, what is written beside a stage
 * stands four from it, and what is written in one three from its sides.
 */
@RunWith(RobolectricTestRunner::class)
class FunnelStepsTest {
    private val measure: (String) -> IntSize = { IntSize(it.length * 6, 10) }
    private val look = ChartLook(
        style = ChartStyle(),
        paint = ChartPaint(
            series = listOf(Color.Blue, Color.Red, Color.Green),
            grid = Color.Gray,
            axis = Color.Gray,
            label = Color.Black,
            crosshair = Color.Black,
            tooltipContainer = Color.White,
            tooltipBorder = Color.Gray,
            tooltipText = Color.Black,
            tooltipLabel = Color.Black,
            disabled = Color.Gray,
            ring = Color.Black
        ),
        tag = null
    )

    private fun room(rtl: Boolean = false): TileRoom = TileRoom(measure, gap = 2f, labelGap = 4f, pad = 3f, rtl = rtl)

    private fun funnel(
        vararg values: Number,
        horizontal: Boolean = true,
        standing: Boolean = true,
        loss: LossPaint? = LOSS,
        labels: ChartDataLabels? = ChartDataLabels()
    ): FunnelParts = FunnelParts(
        model = FunnelModel(values.mapIndexed { place, value -> FunnelStage("s$place", "S$place", value) }),
        look = look,
        words = FunnelWords(PantrixStrings.English, null, labels),
        drawn = FunnelDrawn(bars = true, horizontal = horizontal, standing = standing, loss = loss)
    )

    /**
     * Side by side, each stage is pointed at by its whole column and drawn as a bar on the column's bottom, as tall
     * as it counts for, its words on the bar.
     */
    @Test
    fun a_step_stands_on_the_bottom_of_its_column() {
        val geometry = funnel(100, 50, 20, loss = null).lay(IntSize(304, 100), room())
        val columns = listOf(0f to 100f, 102f to 202f, 204f to 304f).map { (from, to) -> Rect(from, 0f, to, 100f) }
        assertEquals(columns, geometry.tiles.map { it.rect })
        val bars = listOf(Rect(0f, 0f, 100f, 100f), Rect(102f, 50f, 202f, 100f), Rect(204f, 80f, 304f, 100f))
        assertEquals(bars, geometry.tiles.map { it.drawn })
        assertTrue(geometry.tiles.all { it.outline.isEmpty() }, "a bar is drawn as a rectangle")
        assertEquals(listOf("S1", "50 (50%)"), geometry.tiles[1].lines)
        assertTrue(geometry.marks.isEmpty(), "no loss is shown without one")
    }

    /**
     * Behind each stage that lost against the one before it stands a box as large as that one, in the loss's colours;
     * how many were lost is written at the top of what the bar leaves of it, a pad under it. The first stage has none.
     */
    @Test
    fun a_step_s_loss_stands_over_it_with_its_count() {
        val geometry = funnel(100, 50, 20).lay(IntSize(304, 100), room())
        val boxes = listOf(Rect(102f, 0f, 202f, 100f), Rect(204f, 50f, 304f, 100f))
        assertEquals(boxes.map { it.corners() }, geometry.marks.map { it.outline })
        assertTrue(geometry.marks.all { it.color == FILL && it.border == EDGE && it.dash == DASH })
        // Fifty were lost over the second bar, in the column's top half; thirty over the third, from 50 to 80.
        assertEquals(listOf(PlacedWords("50", 146f, 3f), PlacedWords("30", 248f, 53f)), geometry.words)
        val silent = funnel(100, 50, 20, loss = LOSS.let { LossPaint(it.fill, it.border, it.dash, false) })
        assertTrue(silent.lay(IntSize(304, 100), room()).words.isEmpty(), "no count where none is asked for")
    }

    /** A stage that lost nothing, or grew, has no box; nor has one in a part too small for its count, its words. */
    @Test
    fun a_stage_that_lost_nothing_has_no_box_and_a_small_loss_no_count() {
        val geometry = funnel(100, 100, 120, 95).lay(IntSize(406, 100), room())
        // Only the last lost: 25 of 120, from 79.17 to 100 of the column's height it stands in.
        assertEquals(1, geometry.marks.size)
        assertEquals(listOf("25"), geometry.words.map { it.text })
        val tight = funnel(100, 95).lay(IntSize(202, 100), room())
        assertEquals(1, tight.marks.size)
        assertTrue(tight.words.isEmpty(), "five pixels have no room for a line")
    }

    /** Down the chart, a step stands at the edge where lines start, at the right where they start at the right. */
    @Test
    fun down_the_chart_a_step_stands_where_lines_start() {
        val ltr = funnel(100, 50, horizontal = false, labels = null).lay(IntSize(100, 202), room())
        assertEquals(listOf(Rect(0f, 0f, 100f, 100f), Rect(0f, 102f, 50f, 202f)), ltr.tiles.map { it.drawn })
        assertEquals(listOf(Rect(0f, 102f, 100f, 202f).corners()), ltr.marks.map { it.outline })
        val rtl = funnel(100, 50, horizontal = false, labels = null).lay(IntSize(100, 202), room(rtl = true))
        assertEquals(Rect(50f, 102f, 100f, 202f), rtl.tiles[1].drawn)
    }

    /** Bars in the middle of their columns have the box on both of their sides, the count over the bar. */
    @Test
    fun a_bar_in_the_middle_has_its_loss_on_both_sides() {
        val geometry = funnel(100, 50, standing = false).lay(IntSize(202, 100), room())
        assertEquals(Rect(102f, 25f, 202f, 75f), geometry.tiles[1].outline.let { Rect(it[0], it[2]) })
        assertEquals(listOf(Rect(102f, 0f, 202f, 100f).corners()), geometry.marks.map { it.outline })
        assertEquals(listOf(PlacedWords("50", 146f, 7.5f)), geometry.words)
    }

    /**
     * A loss left in the theme's colours takes the danger role's soft fill and its colour for its edge; a loss is
     * what it was built from.
     */
    @Test
    fun a_loss_takes_the_danger_role_where_it_gives_no_colour() {
        val theme = PantrixColors.Light
        val painted = FunnelLoss().paintedBy(theme)
        assertEquals(theme.danger.container to theme.danger.color, painted.fill to painted.border)
        val own = FunnelLoss(color = FILL, border = Color.Transparent, dash = DASH).paintedBy(theme)
        assertEquals(FILL to Color.Transparent, own.fill to own.border)
        assertEquals(FunnelLoss(dash = DASH), FunnelLoss(dash = DASH))
        assertEquals(FunnelLoss(dash = DASH).hashCode(), FunnelLoss(dash = DASH).hashCode())
        assertNotEquals(FunnelLoss(), FunnelLoss(writesCount = false))
        assertEquals(
            "FunnelLoss(color=${Color.Unspecified}, border=${Color.Unspecified}, dash=null, writesCount=true, " +
                "countColor=${Color.Unspecified}, countWeight=null)",
            FunnelLoss().toString()
        )
    }

    /** A count of the loss's own is written its own way, in its colour and weight. */
    @Test
    fun a_loss_writes_its_count_its_own_way() {
        val own = LossPaint(FILL, EDGE, DASH, true, { "-" + it.toInt() }, countColor = EDGE, countWeight = BOLD)
        val words = funnel(100, 50, 20, loss = own).lay(IntSize(304, 100), room()).words
        assertEquals(listOf("-50", "-30"), words.map { it.text })
        assertTrue(words.all { it.color == EDGE && it.weight == BOLD }, "in the count's colour and weight")
    }

    /**
     * Standing bars are square where they stand and round at their free end, and stand on a line of the axis' colour:
     * along the bottom side by side, and along the edge lines start at down the chart.
     */
    @Test
    fun standing_bars_stand_on_a_line_and_are_round_at_their_free_end() {
        val across = funnel(100, 50, 20).lay(IntSize(304, 100), room())
        assertTrue(across.tiles.all { it.foot == TileFoot.Bottom }, "square at the bottom")
        val line = across.rules.single()
        assertTrue(line.axis && line.over, "the axis' line, over the bars")
        assertEquals(Offset(0f, 100f) to Offset(304f, 100f), line.from to line.to)
        val down = funnel(100, 50, horizontal = false).lay(IntSize(100, 202), room(rtl = true))
        assertTrue(down.tiles.all { it.foot == TileFoot.Right }, "square at the right where lines start there")
        assertEquals(Offset(100f, 0f) to Offset(100f, 202f), down.rules.single().let { it.from to it.to })
        val middle = funnel(100, 50, standing = false).lay(IntSize(304, 100), room())
        assertTrue(middle.rules.isEmpty(), "bars in the middle")
    }

    /** A loss's count is part of what the loss is. */
    @Test
    fun a_loss_s_count_is_part_of_it() {
        assertEquals(FunnelLoss(countColor = EDGE), FunnelLoss(countColor = EDGE))
        assertNotEquals(FunnelLoss(), FunnelLoss(countWeight = BOLD))
    }

    private fun Rect.corners(): List<Offset> = listOf(topLeft, topRight, bottomRight, bottomLeft)

    private companion object {
        val FILL = Color(0xFFFFE0E0)
        val EDGE = Color(0xFFD00000)
        val DASH = DividerDash(4.dp, 3.dp)
        val LOSS = LossPaint(FILL, EDGE, DASH, writesCount = true)
        val BOLD = FontWeight.Bold
    }
}
