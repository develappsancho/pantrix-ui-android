package com.pantrixui.android.foundation.token.typography

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

/**
 * An `i` after an `f` keeps its dot in a language where one without it is another letter: the typeface's own letter for
 * the two, which has none, is not drawn there.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class LettersApartTest {
    /**
     * What is drawn, by its width: the typeface's one letter for the two is narrower than an `f` and an `i` beside each
     * other. Android sets a text in the device's language, English here, and not in the theme's: in an English theme
     * the one letter stands, so that a typeface without one would not pass.
     */
    @Test
    @Config(qualifiers = "en-rUS")
    fun a_turkish_theme_on_a_device_in_english_draws_an_f_and_an_i_apart() = runComposeUiTest {
        lateinit var measurer: TextMeasurer
        val bodies = mutableMapOf<PantrixLocale, TextStyle>()
        setContent {
            measurer = rememberTextMeasurer()
            listOf(PantrixLocale.Turkish, PantrixLocale.English).forEach { locale ->
                PantrixTheme(locale = locale) { bodies[locale] = PantrixTheme.typography.body }
            }
        }
        waitForIdle()
        val joined = bodies.mapValues { (_, body) -> measurer.joins(body) }
        assertEquals(mapOf(PantrixLocale.Turkish to false, PantrixLocale.English to true), joined)
    }

    /** Every role but the code's asks for the letters apart, and the base text with them; nothing else changes. */
    @Test
    fun every_role_but_code_asks_for_the_letters_apart() = runComposeUiTest {
        lateinit var written: PantrixTypography
        lateinit var base: TextStyle
        setContent {
            PantrixTheme(typography = OWN, locale = PantrixLocale.Turkish) {
                written = PantrixTheme.typography
                base = LocalPantrixTextStyle.current
            }
        }
        waitForIdle()
        TypeRole.entries.forEach { role ->
            assertEquals(if (role == TypeRole.Code) null else APART, written[role].fontFeatureSettings, "$role")
            assertEquals(OWN[role], written[role].copy(fontFeatureSettings = null), "$role")
        }
        assertEquals(written.label, base)
    }

    /** The languages with both letters ask for it, whatever the region and the case of their tag, and no others do. */
    @Test
    fun only_a_language_with_both_letters_asks_for_it() {
        val asking = listOf("tr", "tr-TR", "TR", "az-Latn-AZ", "crh", "gag", "kk", "tt")
        val others = listOf("en", "de", "ar", "ro", "id")
        val asked = (asking + others).filter { tag ->
            OWN.writtenIn(PantrixLocale.forLanguageTag(tag)).body.fontFeatureSettings == APART
        }
        assertEquals(asking, asked)
        assertSame(OWN, OWN.writtenIn(PantrixLocale.English), "a scale nothing is asked of is the same one")
    }

    /** What a style asks of its typeface stays beside it, and one that speaks of its ligatures itself is let be. */
    @Test
    fun what_a_style_asks_for_itself_is_kept() {
        val written = OWN.copy(
            title = OWN.title.copy(fontFeatureSettings = "tnum, ss01"),
            body = OWN.body.copy(fontFeatureSettings = "liga 1"),
            label = OWN.label.copy(fontFeatureSettings = " ")
        ).writtenIn(PantrixLocale.Turkish)
        assertEquals("tnum, ss01, $APART", written.title.fontFeatureSettings)
        assertEquals("liga 1", written.body.fontFeatureSettings)
        assertEquals(APART, written.label.fontFeatureSettings)
    }

    /** A part in another language is written in it: English in a Turkish page, and Turkish in an English one. */
    @Test
    fun a_theme_inside_another_is_written_in_its_own_language() = runComposeUiTest {
        val seen = mutableMapOf<String, PantrixTypography>()

        @Composable
        fun See(name: String) {
            seen[name] = PantrixTheme.typography
        }
        setContent {
            PantrixTheme(typography = OWN, locale = PantrixLocale.Turkish) {
                PantrixTheme(locale = PantrixLocale.English) {
                    See("english in turkish")
                    PantrixTheme(locale = PantrixLocale.Turkish) { See("turkish again") }
                }
                PantrixTheme { See("the same language") }
            }
            PantrixTheme(typography = OWN, locale = PantrixLocale.English) {
                PantrixTheme(locale = PantrixLocale.Turkish) { See("turkish in english") }
            }
        }
        waitForIdle()
        val turkish = OWN.writtenIn(PantrixLocale.Turkish)
        val expected = mapOf(
            "english in turkish" to OWN,
            "turkish again" to turkish,
            "the same language" to turkish,
            "turkish in english" to turkish
        )
        assertEquals(expected, seen)
    }

    /** A type scale provided between two themes is what the one inside takes, as it was before. */
    @Test
    fun a_scale_provided_between_two_themes_reaches_the_one_inside() = runComposeUiTest {
        var body: TextStyle? = null
        val between = OWN.copy(body = OWN.body.copy(fontSize = 40.sp))
        setContent {
            PantrixTheme(typography = OWN, locale = PantrixLocale.Turkish) {
                CompositionLocalProvider(LocalPantrixTypography provides between) {
                    PantrixTheme(locale = PantrixLocale.English) { body = PantrixTheme.typography.body }
                }
            }
        }
        waitForIdle()
        assertEquals(between.body, body)
    }

    /** Whether the two letters are narrower together than each by itself, a thousand pixels large. */
    private fun TextMeasurer.joins(style: TextStyle): Boolean {
        val large = style.copy(fontSize = 1000.sp, letterSpacing = 0.sp)

        fun width(text: String): Int = measure(text, large, density = Density(1f)).size.width
        return width("f") + width("i") - width("fi") > JOINED
    }

    private companion object {
        /** The typeface's letter for the two is 38 of a thousand units narrower than they are apart, at weight 500. */
        const val JOINED = 30

        /** What a style asks its typeface for. */
        const val APART = "liga 0"

        val OWN = buildPantrixTypography()
    }
}
