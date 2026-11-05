package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.divider.DividerAlign
import com.pantrixui.android.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A labelled divider draws a line on each side of its label. Centred, the two lines are as long as each other; at the
 * start or the end, the line on the label's side is short: a tenth of the width the label leaves.
 *
 * The divider draws in red on white, so going along the middle of its line, the red runs are the two lines.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class DividerLabelTest {
    @Test
    fun a_centred_label_sits_between_two_equal_lines() = runComposeUiTest {
        val (left, right) = lines(DividerAlign.Center)
        assertTrue(abs(left - right) <= 1, "the lines are $left and $right pixels long")
    }

    @Test
    fun a_label_at_the_start_has_a_short_line_before_it() = runComposeUiTest {
        val (left, right) = lines(DividerAlign.Start)
        assertEquals(SHORT_SHARE, left.toFloat() / (left + right), SHARE_TOLERANCE)
    }

    @Test
    fun a_label_at_the_end_has_a_short_line_after_it() = runComposeUiTest {
        val (left, right) = lines(DividerAlign.End)
        assertEquals(SHORT_SHARE, right.toFloat() / (left + right), SHARE_TOLERANCE)
    }

    @Test
    fun right_to_left_the_start_is_on_the_right() = runComposeUiTest {
        val (left, right) = lines(DividerAlign.Start, PantrixLocale.forLanguageTag("ar"))
        assertEquals(SHORT_SHARE, right.toFloat() / (left + right), SHARE_TOLERANCE)
    }

    /** How long the divider's two lines are, in pixels: the left one, then the right one. */
    private fun ComposeUiTest.lines(
        align: DividerAlign,
        locale: PantrixLocale = PantrixLocale.forLanguageTag("en")
    ): Pair<Int, Int> {
        setContent {
            PantrixTheme(darkTheme = false, locale = locale) {
                Box(Modifier.width(400.dp).background(Color.White).testTag(TAG)) {
                    PantrixHorizontalDivider(label = "Or", align = align, color = Color.Red, thickness = 4.dp)
                }
            }
        }
        val pixels = onNodeWithTag(TAG).captureToImage().toPixelMap()
        val middle = pixels.height / 2
        val runs = mutableListOf<Int>()
        var previous = false
        for (x in 0 until pixels.width) {
            val red = pixels[x, middle].isRed()
            when {
                red && !previous -> runs += 1
                red -> runs[runs.lastIndex] += 1
            }
            previous = red
        }
        assertEquals(2, runs.size, "a line on each side of the label, not $runs")
        return runs[0] to runs[1]
    }

    private fun Color.isRed(): Boolean = red > 0.9f && green < 0.1f && blue < 0.1f

    private companion object {
        const val TAG = "divider"
        const val SHORT_SHARE = 0.1f
        const val SHARE_TOLERANCE = 0.01f
    }
}
