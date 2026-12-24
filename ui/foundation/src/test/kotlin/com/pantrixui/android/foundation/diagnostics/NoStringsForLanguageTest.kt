package com.pantrixui.android.foundation.diagnostics

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.foundation.advanceTimeBy
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/** A theme whose language Pantrix has no strings in, and whose components therefore speak English. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class NoStringsForLanguageTest {
    @Test
    fun a_theme_in_a_language_without_strings_of_its_own_is_a_finding() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent { PantrixTheme(diagnostics = findings, locale = GERMAN) { } }
        advanceTimeBy(A_SECOND)
        val finding = findings.all.single()
        assertEquals(PantrixCheck.NoStringsForLanguage, finding.check)
        assertEquals(mapOf("language" to "de"), finding.values)
    }

    @Test
    fun the_languages_pantrix_has_strings_in_are_no_finding() = runComposeUiTest {
        val findings = PantrixFindings()
        setContent {
            PantrixTheme(diagnostics = findings, locale = PantrixLocale.English) {
                PantrixTheme(locale = PantrixLocale.Turkish) { }
                PantrixTheme(locale = PantrixLocale.Arabic) { }
                PantrixTheme(locale = PantrixLocale.forLanguageTag("en-GB")) { }
            }
        }
        advanceTimeBy(A_SECOND)
        assertEquals(emptyList(), findings.all)
    }

    @Test
    fun a_language_an_app_gives_strings_of_its_own_is_no_finding() = runComposeUiTest {
        val findings = PantrixFindings()
        val german = PantrixStrings.English.copy { close = "Schließen" }
        setContent { PantrixTheme(diagnostics = findings, locale = GERMAN, strings = german) { } }
        advanceTimeBy(A_SECOND)
        assertEquals(emptyList(), findings.all)
    }

    private companion object {
        const val A_SECOND = 1_000L
        val GERMAN = PantrixLocale.forLanguageTag("de")
    }
}
