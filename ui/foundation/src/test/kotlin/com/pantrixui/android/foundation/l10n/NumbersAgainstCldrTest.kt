package com.pantrixui.android.foundation.l10n

import java.text.NumberFormat
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The marks the packs write numbers with, against Unicode's own data of the languages (CLDR), which the JDK a test runs
 * on carries and formats by: the mark of a fraction and of a group, the digits, the sign of a share of a hundred and of
 * a number below nought, and the short names of a thousand to a trillion.
 */
class NumbersAgainstCldrTest {
    @Test
    fun a_number_is_written_as_unicode_s_data_of_the_language_has_it() {
        listOf(
            PantrixStrings.English to "en",
            PantrixStrings.Turkish to "tr",
            // Arabic as Egypt and Saudi Arabia write it, with the Arabic digits; the Gulf and the Maghreb use others.
            PantrixStrings.Arabic to "ar-EG"
        ).forEach { (strings, tag) ->
            val locale = Locale.forLanguageTag(tag)
            val plain = NumberFormat.getInstance(locale).apply { maximumFractionDigits = 2 }
            val short = compactIn(locale).apply { maximumFractionDigits = 1 }
            val share = NumberFormat.getPercentInstance(locale)
            listOf(0, 7, 1_234.5, 1_234_567.89, -42).forEach { value ->
                assertEquals(plain.format(value), strings.decimal(value), "$value in $tag")
            }
            listOf(1_200L, 25_000L, 1_200_000L, 3_400_000_000L, 1_200_000_000_000L).forEach { value ->
                assertEquals(short.format(value), strings.compact(value), "$value in short, in $tag")
            }
            listOf(0.05, 0.72, 1.0).forEach { value ->
                assertEquals(share.format(value), strings.percent(value), "$value of a whole in $tag")
            }
        }
    }

    /** The JDK's short form of a number, which Android's own `java.text` has not. */
    private fun compactIn(locale: Locale): NumberFormat {
        val style = Class.forName("java.text.NumberFormat\$Style")
        val short = style.enumConstants.first { "$it" == "SHORT" }
        val method = NumberFormat::class.java.getMethod("getCompactNumberInstance", Locale::class.java, style)
        return method.invoke(null, locale, short) as NumberFormat
    }
}
