package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pantrixui.android.components.elements.autotext.PantrixAutoText
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A text that shrinks is given its line's height as a share of its size, so that its lines follow it. At its own size
 * its lines have to be where the text's are, and on Android that does not come of itself: a line's height is rounded
 * up to a whole pixel there, so a share a hair too large is a line a pixel taller, and where fonts are scaled up a
 * line height in sp is taken as the share of the size the style says and not as the height the scale gives it.
 *
 * This test lays the two texts out with Android's own text, on Robolectric, at the densities of phones and at the
 * font scales a user can set.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = QUALIFIERS)
class AutoTextLinesTest {
    @Test
    fun at_its_size_a_text_that_shrinks_has_its_lines_where_the_text_has_them() = runComposeUiTest {
        val plain = mutableMapOf<String, TextLayoutResult>()
        val auto = mutableMapOf<String, TextLayoutResult>()
        setContent {
            PantrixTheme(darkTheme = false) {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    DENSITIES.forEach { density ->
                        FONT_SCALES.forEach { scale ->
                            CompositionLocalProvider(LocalDensity provides Density(density, scale)) {
                                TYPE.forEach { (size, line) ->
                                    val key = "$size sp on $line sp at $density pixels to the dp, scaled by $scale"
                                    val style = TextStyle(fontSize = size.sp, lineHeight = line.sp)
                                    val width = Modifier.width((WIDTH_PX / density).dp)
                                    PantrixText(
                                        text = SENTENCE,
                                        modifier = width,
                                        style = style,
                                        maxLines = LINES,
                                        onTextLayout = { plain[key] = it }
                                    )
                                    PantrixAutoText(
                                        text = SENTENCE,
                                        modifier = width,
                                        style = style,
                                        // The text is not to shrink: its own size is what is compared.
                                        minFontSize = size.sp,
                                        maxLines = LINES,
                                        onTextLayout = { auto[key] = it }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        waitForIdle()
        val wrapped = plain.filterValues { it.lineCount > 1 }
        assertTrue(wrapped.size > ENOUGH, "only ${wrapped.size} of the texts took a second line, which tests nothing")
        val different = wrapped.filter { (key, text) -> !text.hasItsLinesWhere(auto.getValue(key)) }
        assertEquals(emptySet<String>(), different.keys, "the texts whose lines are not where the text's are")
    }

    /** Whether this text and [other] are as tall, and have their second lines and their ends at the same height. */
    private fun TextLayoutResult.hasItsLinesWhere(other: TextLayoutResult): Boolean = size == other.size &&
        lineCount == other.lineCount &&
        getLineTop(1) == other.getLineTop(1) &&
        getLineBottom(lineCount - 1) == other.getLineBottom(other.lineCount - 1)
}

/**
 * The sizes and the line heights of the theme's type, in sp, and a size and a line whose plain quotient comes out a
 * hair over the line at three pixels to the dp.
 */
private val TYPE = listOf(44 to 48, 32 to 38, 24 to 30, 18 to 26, 16 to 24, 14 to 20, 12 to 16, 9 to 10)

/** The densities of phones, and the font scales a user can set: under and over the one Android scales by a table. */
private val DENSITIES = listOf(1f, 2f, 2.625f, 2.75f, 3f)
private val FONT_SCALES = listOf(1f, 1.3f, 2f)

/** A sentence that takes more lines than one in every size, the width it is laid out in, and the lines it may take. */
private const val SENTENCE = "word word word word word word word word word word word word"
private const val WIDTH_PX = 300
private const val LINES = 3

/** How many of the texts have to take a second line for the comparison to mean something. */
private const val ENOUGH = 100

/** The window of the test, and the SDK Robolectric draws natively, as the screenshot tests have them. */
private const val QUALIFIERS = "w400dp-h800dp-mdpi"
