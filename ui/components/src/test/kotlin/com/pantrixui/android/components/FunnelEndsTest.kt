package com.pantrixui.android.components

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.funnel.FunnelShape
import com.pantrixui.android.components.chart.funnel.FunnelStage
import com.pantrixui.android.components.chart.funnel.PantrixFunnelChart
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * What a funnel's caller puts at a stage's two ends stands outside the plot: over and under the stage's column where
 * the stages stand side by side, before and after its row where they go down, and the plot gives it room.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class FunnelEndsTest {
    /** Over each column its head, in the middle of the column; under it its foot; in the chart's label colour. */
    @Test
    fun side_by_side_a_stage_s_head_is_over_its_column_and_its_foot_under_it() = runComposeUiTest {
        val inks = mutableListOf<Color>()
        setContent {
            TestTheme {
                Box(Modifier.size(400.dp, 300.dp)) {
                    PantrixFunnelChart(
                        stages = STAGES,
                        modifier = Modifier.size(400.dp, 300.dp),
                        tooltip = null,
                        shape = FunnelShape.Steps,
                        orientation = Orientation.Horizontal,
                        stageHead = { stage ->
                            inks += LocalPantrixContentColor.current
                            PantrixText("Head ${stage.key}")
                        },
                        stageFoot = { stage -> PantrixText("Foot ${stage.key}") },
                        tagKey = "steps"
                    )
                }
            }
        }
        val chart = onNodeWithTag("Funnel_steps").fetchSemanticsNode().boundsInRoot
        STAGES.forEachIndexed { place, stage ->
            val column = onNodeWithTag("Funnel_steps.Stage_${place + 1}").fetchSemanticsNode().boundsInRoot
            val head = textBounds("Head ${stage.key}")
            val foot = textBounds("Foot ${stage.key}")
            assertTrue(head.bottom <= column.top, "the head of ${stage.key} over its column: $head, $column")
            assertTrue(foot.top >= column.bottom, "the foot of ${stage.key} under its column: $foot, $column")
            assertTrue(abs(head.center.x - column.center.x) <= 1f, "the head in the column's middle")
            assertTrue(abs(foot.center.x - column.center.x) <= 1f, "the foot in the column's middle")
            assertTrue(head.top >= chart.top && foot.bottom <= chart.bottom, "both inside the chart")
        }
        assertTrue(inks.isNotEmpty() && inks.distinct().size == 1, "one colour for the heads: $inks")
    }

    /** Down the chart, a head stands before its row and a foot after it, each in the middle of the row's height. */
    @Test
    fun down_the_chart_a_stage_s_head_is_before_its_row_and_its_foot_after_it() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixFunnelChart(
                    stages = STAGES,
                    modifier = Modifier.size(400.dp, 300.dp),
                    tooltip = null,
                    shape = FunnelShape.Bars,
                    stageHead = { stage -> PantrixText("${stage.key}:") },
                    stageFoot = { stage -> PantrixText("of ${stage.key}") },
                    tagKey = "down"
                )
            }
        }
        STAGES.forEachIndexed { place, stage ->
            val row = onNodeWithTag("Funnel_down.Stage_${place + 1}").fetchSemanticsNode().boundsInRoot
            val head = textBounds("${stage.key}:")
            val foot = textBounds("of ${stage.key}")
            assertTrue(head.right <= row.left, "the head of ${stage.key} before its row")
            assertTrue(foot.left >= row.right, "the foot of ${stage.key} after its row")
            assertEquals(row.center.y, head.center.y, 1f, "the head in the row's middle")
        }
    }

    private fun ComposeUiTest.textBounds(text: String): Rect =
        onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    private fun assertEquals(
        expected: Float,
        actual: Float,
        within: Float,
        what: String
    ) {
        assertTrue(abs(expected - actual) <= within, "$what: $actual, not $expected")
    }

    private companion object {
        val STAGES = listOf(
            FunnelStage("open", "App open", 1200),
            FunnelStage("cart", "Add to cart", 640),
            FunnelStage("paid", "Paid", 210)
        )
    }
}
