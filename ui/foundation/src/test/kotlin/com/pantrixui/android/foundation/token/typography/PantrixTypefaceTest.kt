package com.pantrixui.android.foundation.token.typography

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontListFontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.pantrixui.android.foundation.R
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals

/**
 * A typeface as its font files: what a typeface is made of, the family it is registered as on each Android version,
 * and the scale set in it.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PantrixTypefaceTest {
    /** The font's weight axis runs from 200 to 800, and the family registers every hundred of it, each once. */
    @Test
    fun pantrix_s_own_typeface_is_one_file_in_every_weight_of_its_axis() {
        val fonts = PantrixTypeface.Default.fonts
        assertEquals(listOf(200, 300, 400, 500, 600, 700, 800), fonts.map { it.weight.weight })
        assertEquals(setOf(R.font.plus_jakarta_sans), fonts.map { it.resource }.toSet(), "one variable font")
        assertEquals(setOf(FontStyle.Normal), fonts.map { it.style }.toSet())
    }

    @Test
    fun a_typeface_is_made_of_at_least_one_font() {
        assertFailsWith<IllegalArgumentException> { PantrixTypeface(emptyList()) }
        assertFailsWith<IllegalArgumentException> { PantrixTypeface() }
    }

    /** Two typefaces of the same fonts are one typeface: a screen is not built again for the same thing said twice. */
    @Test
    fun a_typeface_is_its_fonts_however_they_are_given() {
        val regular = PantrixFont(FILE)
        val bold = PantrixFont(FILE, FontWeight.Bold)
        assertEquals(PantrixTypeface(listOf(regular, bold)), PantrixTypeface(regular, bold))
        assertEquals(PantrixFont(FILE, FontWeight.Normal, FontStyle.Normal), regular)
    }

    /**
     * A font is drawn at the place on its axes its weight and its style say, unless it is given another: a narrow cut
     * of a variable font is the same file at the same weight, and another font.
     */
    @Test
    fun a_font_is_on_the_axes_its_weight_and_style_say_unless_it_is_given_others() {
        val bold = PantrixFont(FILE, FontWeight.Bold)
        assertEquals(FontVariation.Settings(FontWeight.Bold, FontStyle.Normal), bold.variationSettings)
        val narrow = PantrixFont(
            resource = FILE,
            weight = FontWeight.Bold,
            variationSettings = FontVariation.Settings(FontWeight.Bold, FontStyle.Normal, FontVariation.width(75f))
        )
        assertNotEquals(bold, narrow)
        assertEquals(narrow, narrow.copy())
    }

    /** From API 26 Android draws a variable font at the weight it is registered for: each weight is a font. */
    @Test
    fun from_api_26_each_weight_of_a_variable_font_is_registered() = runComposeUiTest {
        var family: FontFamily? = null
        setContent { family = rememberPantrixFontFamily(PantrixTypeface.Default) }
        waitForIdle()
        val fonts = (family as FontListFontFamily).fonts
        assertEquals(PantrixTypeface.Default.fonts.map { it.weight }, fonts.map { it.weight })
    }

    /**
     * Below API 26 a variable font is drawn at its default weight, whatever it is registered for. Its file is then
     * registered once, at the normal weight, so that Android thickens it for SemiBold and heavier; a file given once,
     * a bold one of its own, stays as it is.
     */
    @Test
    @Config(sdk = [API_24])
    fun below_api_26_a_variable_font_is_registered_once_at_the_normal_weight() = runComposeUiTest {
        val brand = PantrixTypeface(PantrixTypeface.Default.fonts + PantrixFont(OTHER_FILE, FontWeight.Bold))
        var family: FontFamily? = null
        setContent { family = rememberPantrixFontFamily(brand) }
        waitForIdle()
        val fonts = (family as FontListFontFamily).fonts
        assertEquals(listOf(FontWeight.Normal, FontWeight.Bold), fonts.map { it.weight })
        assertEquals(listOf(FontStyle.Normal, FontStyle.Normal), fonts.map { it.style })
    }

    /** The scale is the same scale in every typeface: its sizes and weights do not come from the files. */
    @Test
    fun the_scale_in_a_typeface_of_an_app_s_own_is_pantrix_s_scale() = runComposeUiTest {
        var given: PantrixTypography? = null
        setContent { given = rememberPantrixTypography(ITALIC) }
        waitForIdle()
        val scale = buildPantrixTypography()
        val typography = checkNotNull(given)
        assertEquals(scale.display.fontSize, typography.display.fontSize)
        assertEquals(scale.title.fontWeight, typography.title.fontWeight)
        assertEquals(scale.body.lineHeight, typography.body.lineHeight)
    }

    /** A code typeface sets the scale's `code`, and nothing else; without one, `code` is the system's monospace. */
    @Test
    fun a_code_typeface_sets_the_code_and_only_the_code() = runComposeUiTest {
        var withCode: PantrixTypography? = null
        var without: PantrixTypography? = null
        setContent {
            withCode = rememberPantrixTypography(PantrixTypeface.Default, codeTypeface = ITALIC)
            without = rememberPantrixTypography(PantrixTypeface.Default)
        }
        waitForIdle()
        val code = checkNotNull(withCode)
        val plain = checkNotNull(without)
        assertEquals(FontFamily.Monospace, plain.code.fontFamily)
        assertNotEquals(FontFamily.Monospace, code.code.fontFamily)
        assertNotEquals(code.body.fontFamily, code.code.fontFamily)
        assertEquals(plain.body.fontFamily, code.body.fontFamily)
        // The scale's sizes are the code's own in either face.
        assertEquals(plain.code.fontSize, code.code.fontSize)
    }

    private companion object {
        /** A font file there is: the library's own. */
        val FILE = PantrixTypeface.Default.fonts.first().resource

        /** A font file the library does not carry: a test's own, which is never read. */
        const val OTHER_FILE = 0x7f0b0000

        /** A typeface of the test's own, of the same file. */
        val ITALIC = PantrixTypeface(PantrixFont(FILE, FontWeight.Normal, FontStyle.Italic))

        const val API_24 = 24
    }
}
