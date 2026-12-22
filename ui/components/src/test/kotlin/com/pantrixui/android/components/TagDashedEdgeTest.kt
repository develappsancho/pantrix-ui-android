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
import com.pantrixui.android.components.data.tag.PantrixTag
import com.pantrixui.android.components.data.tag.TagColors
import com.pantrixui.android.components.data.tag.TagStyle
import com.pantrixui.android.components.elements.divider.DividerDash
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * A tag's edge broken into dashes, as a tag that marks what is not quite the real thing is drawn: its top edge is line
 * and gap in turn where a solid one is line all along, inside the tag in both.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class TagDashedEdgeTest {
    @Test
    fun a_dashed_edge_breaks_the_line_a_solid_one_draws_whole() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Tag(dash = DividerDash(dash = 4.dp), tag = "dashed")
                    Tag(dash = null, tag = "solid")
                }
            }
        }

        val dashed = onNodeWithTag("Tag_dashed").captureToImage().toPixelMap().topEdge()
        val solid = onNodeWithTag("Tag_solid").captureToImage().toPixelMap().topEdge()

        assertTrue(dashed.any { it } && dashed.any { !it }, "the dashed edge has line and gaps: $dashed")
        assertTrue(solid.all { it }, "the solid edge is line all along: $solid")
    }

    @Composable
    private fun Tag(dash: DividerDash?, tag: String) {
        PantrixTag(
            text = "Emulator, with room for its dashes",
            style = TagStyle(borderWidth = 2.dp, borderDash = dash),
            colors = TagColors(container = Color.White, border = EDGE),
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
