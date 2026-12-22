package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.ButtonColors
import com.pantrixui.android.components.elements.button.ButtonStyle
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.divider.DividerDash
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * A button's edge broken into dashes, as a button that offers to add something is drawn: its top edge is line and gap
 * in turn where a solid one is line all along, inside the button in both.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class ButtonDashedEdgeTest {
    @Test
    fun a_dashed_edge_breaks_the_line_a_solid_one_draws_whole() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Button(dash = DividerDash(dash = 4.dp), tag = "dashed")
                    Button(dash = null, tag = "solid")
                }
            }
        }

        val dashed = onNodeWithTag("Button_dashed").captureToImage().toPixelMap().topEdge()
        val solid = onNodeWithTag("Button_solid").captureToImage().toPixelMap().topEdge()

        assertTrue(dashed.any { it } && dashed.any { !it }, "the dashed edge has line and gaps: $dashed")
        assertTrue(solid.all { it }, "the solid edge is line all along: $solid")
    }

    @Composable
    private fun Button(
        dash: DividerDash?,
        tag: String
    ) {
        PantrixButton(
            text = "Add step with room for its dashes",
            onClick = {},
            variant = ButtonVariant.Outline,
            style = ButtonStyle(borderDash = dash),
            colors = ButtonColors(container = Color.White, content = Color.Black, border = EDGE),
            tagKey = tag
        )
    }

    /**
     * Whether each pixel of the button's top edge, in its middle third, is the edge's colour. The edge's row is the
     * first that has its colour: the button stands inside the touch target it reserves.
     */
    private fun PixelMap.topEdge(): List<Boolean> {
        val row = assertNotNull((0 until height).firstOrNull { y -> (0 until width).any { x -> this[x, y].isEdge() } })
        return (width / 3 until width * 2 / 3).map { x -> this[x, row].isEdge() }
    }

    private fun Color.isEdge(): Boolean = red > 0.8f && green < 0.3f && blue < 0.3f

    private companion object {
        val EDGE = Color(0xFFFF0000)
    }
}
