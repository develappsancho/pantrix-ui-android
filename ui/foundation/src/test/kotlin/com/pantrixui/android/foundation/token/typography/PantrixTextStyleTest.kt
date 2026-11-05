package com.pantrixui.android.foundation.token.typography

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The base text: what a text of no style of its own is set in. A theme starts it at its scale's label, a part of the
 * screen sets its own over the one around it, and a theme inside another starts it again.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PantrixTextStyleTest {
    @Test
    fun a_theme_starts_the_base_text_at_its_label() = runComposeUiTest {
        var base: TextStyle? = null
        var label: TextStyle? = null
        setContent {
            PantrixTheme {
                base = LocalPantrixTextStyle.current
                label = PantrixTheme.typography.label
            }
        }
        waitForIdle()
        assertEquals(label, base)
    }

    /** Outside a theme it is Compose's own default, as a `BasicText` of no style has it. */
    @Test
    fun outside_a_theme_it_is_compose_s_default() = runComposeUiTest {
        var base: TextStyle? = null
        setContent { base = LocalPantrixTextStyle.current }
        waitForIdle()
        assertEquals(TextStyle.Default, base)
    }

    /** What a part provides wins, and what it leaves out stays: one inside another adds to it. */
    @Test
    fun a_style_provided_goes_over_the_one_around_it() = runComposeUiTest {
        var inner: TextStyle? = null
        var label: TextStyle? = null
        setContent {
            PantrixTheme {
                label = PantrixTheme.typography.label
                ProvidePantrixTextStyle(TextStyle(fontWeight = FontWeight.Bold)) {
                    ProvidePantrixTextStyle(TextStyle(letterSpacing = 1.sp)) { inner = LocalPantrixTextStyle.current }
                }
            }
        }
        waitForIdle()
        val style = checkNotNull(inner)
        assertEquals(FontWeight.Bold, style.fontWeight)
        assertEquals(1.sp, style.letterSpacing)
        assertEquals(label?.fontSize, style.fontSize, "the label's size still")
        assertEquals(label?.lineHeight, style.lineHeight)
        assertEquals(label?.fontFamily, style.fontFamily)
    }

    /** A theme inside another starts its content on its own scale's label, whatever the part around it provided. */
    @Test
    fun a_theme_inside_another_starts_again_at_its_label() = runComposeUiTest {
        val serif = buildPantrixTypography(FontFamily.Serif)
        var base: TextStyle? = null
        setContent {
            PantrixTheme {
                ProvidePantrixTextStyle(TextStyle(fontSize = 30.sp)) {
                    PantrixTheme(typography = serif) { base = LocalPantrixTextStyle.current }
                }
            }
        }
        waitForIdle()
        assertEquals(serif.label, base)
    }
}
