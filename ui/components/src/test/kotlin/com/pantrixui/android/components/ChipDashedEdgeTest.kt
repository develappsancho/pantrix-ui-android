package com.pantrixui.android.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.chip.ChipColors
import com.pantrixui.android.components.elements.chip.ChipStyle
import com.pantrixui.android.components.elements.chip.PantrixChip
import com.pantrixui.android.components.elements.divider.DividerDash
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * A chip's edge broken into dashes, as a chip that offers to add something is drawn: its top edge is line and gap in
 * turn where a solid one is line all along, inside the chip in both.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class ChipDashedEdgeTest {
    @Test
    fun a_dashed_edge_breaks_the_line_a_solid_one_draws_whole() = runComposeUiTest {
        setContent {
            TestTheme {
                androidx.compose.foundation.layout.Column {
                    Chip(dash = DividerDash(dash = 4.dp), tag = "dashed")
                    Chip(dash = null, tag = "solid")
                }
            }
        }

        val dashed = onNodeWithTag("Chip_dashed").captureToImage().toPixelMap().topEdge()
        val solid = onNodeWithTag("Chip_solid").captureToImage().toPixelMap().topEdge()

        assertTrue(dashed.any { it } && dashed.any { !it }, "the dashed edge has line and gaps: $dashed")
        assertTrue(solid.all { it }, "the solid edge is line all along: $solid")
    }

    @androidx.compose.runtime.Composable
    private fun Chip(dash: DividerDash?, tag: String) {
        PantrixChip(
            label = "Add rule with room for its dashes",
            onClick = {},
            style = ChipStyle(borderWidth = 2.dp, borderDash = dash, reservesTouchTarget = false),
            colors = ChipColors(container = Color.White, border = EDGE),
            tagKey = tag
        )
    }

    /** Whether each pixel of the top row's middle third, inside the edge's width, is the edge's colour. */
    private fun PixelMap.topEdge(): List<Boolean> {
        return (width / 3 until width * 2 / 3).map { x -> this[x, 1].isEdge() }
    }

    private fun Color.isEdge(): Boolean = red > 0.8f && green < 0.3f && blue < 0.3f

    private companion object {
        val EDGE = Color(0xFFFF0000)
    }
}
