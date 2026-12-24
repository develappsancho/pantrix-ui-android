package com.pantrixui.android.foundation.token.typography

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * How wide the library's own typeface writes: its letters come from the file the library carries. In the fallback face
 * each width here is another.
 *
 * The widths are the font's own: its `n` is 580 of a thousand units wide at weight 500 and 593 at 700, and two of them
 * are not kerned. They are measured a thousand pixels large, where a unit is a pixel, and to a pixel a letter.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class PantrixTypefaceMeasureTest {
    @Test
    fun a_text_is_as_wide_as_the_library_s_font_says() = runComposeUiTest {
        var typography: PantrixTypography? = null
        var measurer: TextMeasurer? = null
        setContent {
            typography = rememberPantrixTypography()
            measurer = rememberTextMeasurer()
        }
        waitForIdle()
        val body = checkNotNull(typography).body
        checkNotNull(measurer).assertWidth(MEDIUM_WIDTH, body.copy(fontWeight = FontWeight.Medium))
        checkNotNull(measurer).assertWidth(BOLD_WIDTH, body.copy(fontWeight = FontWeight.Bold))
    }

    /** [LETTERS] in [style], a thousand pixels large, are [expected] pixels wide, to a pixel a letter. */
    private fun TextMeasurer.assertWidth(
        expected: Int,
        style: TextStyle
    ) {
        val large = style.copy(fontSize = 1000.sp, letterSpacing = 0.sp)
        val width = measure(LETTERS, large, density = Density(1f)).size.width
        assertTrue(abs(width - expected) <= LETTERS.length, "$width pixels wide, not $expected")
    }

    private companion object {
        const val LETTERS = "nnnnnnnnnn"
        const val MEDIUM_WIDTH = 5800
        const val BOLD_WIDTH = 5930
    }
}
