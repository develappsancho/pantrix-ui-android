package com.pantrixui.android.foundation.l10n

import androidx.compose.ui.unit.LayoutDirection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** A language's direction and the day its calendars start a week on. */
class PantrixLocaleTest {
    /** Each language starts its weeks on its own day, as ISO 8601 numbers the days: 1 is Monday and 7 is Sunday. */
    @Test
    fun a_language_s_week_starts_on_its_own_day() {
        assertEquals(
            listOf(7, 1, 6),
            listOf(PantrixLocale.English, PantrixLocale.Turkish, PantrixLocale.Arabic).map { it.firstDayOfWeek }
        )
        assertEquals(1, PantrixLocale.forLanguageTag("tr-TR").firstDayOfWeek)
        assertEquals(6, PantrixLocale.forLanguageTag("ar-EG").firstDayOfWeek)
        assertEquals(7, PantrixLocale.forLanguageTag("en-GB").firstDayOfWeek)
        assertEquals(7, PantrixLocale.forLanguageTag("de").firstDayOfWeek, "a language Pantrix has no words for")
    }

    /** An app can give a locale a first day of its own. */
    @Test
    fun a_locale_can_be_given_its_first_day() {
        val german = PantrixLocale("de", LayoutDirection.Ltr, firstDayOfWeek = 1)
        assertEquals(1, german.firstDayOfWeek)
        assertEquals(7, PantrixLocale("tr", LayoutDirection.Ltr, firstDayOfWeek = 7).firstDayOfWeek)
    }

    /** A week that starts on no day is refused, and the refusal names the day it was given. */
    @Test
    fun a_week_that_starts_on_no_day_is_refused() {
        listOf(0, 8).forEach { day ->
            assertFailsWith<IllegalArgumentException> { PantrixLocale("en", LayoutDirection.Ltr, firstDayOfWeek = day) }
        }
        val refusal = assertFailsWith<IllegalArgumentException> {
            PantrixLocale("en", LayoutDirection.Ltr, firstDayOfWeek = 9)
        }
        assertTrue("9" in refusal.message.orEmpty(), "the refusal names the day: ${refusal.message}")
    }

    /** A text is folded a letter for a letter, the dotted and the dotless I as the language has them. */
    @Test
    fun a_text_is_folded_as_its_language_writes_its_small_letters() {
        assertEquals("izmir ısparta", PantrixLocale.Turkish.fold("İzmir ISPARTA"))
        assertEquals("izmir isparta", PantrixLocale.English.fold("İzmir ISPARTA"))
        assertEquals("ısparta", PantrixLocale.forLanguageTag("az").fold("ISPARTA"))
        assertEquals("İzmir".length, PantrixLocale.Turkish.fold("İzmir").length)
    }

    /** One text holds another where their folded letters do. */
    @Test
    fun a_text_holds_another_as_its_language_compares_their_letters() {
        assertTrue(PantrixLocale.Turkish.contains("İzmir", "izm"))
        assertFalse(PantrixLocale.Turkish.contains("Isparta", "is"))
        assertTrue(PantrixLocale.English.contains("Isparta", "is"))
        assertTrue(PantrixLocale.English.contains("anything", ""))
    }
}
