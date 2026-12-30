package com.pantrixui.android.foundation.l10n

import com.pantrixui.android.foundation.date.PantrixTimeUnit
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Days
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Hours
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Minutes
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Seconds
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Weeks
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Years
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The phrases that count time, in each language: the unit in the form its number asks for, the direction, a tilde or
 * "about" for an approximate amount, and the language's own digits and word order.
 */
class PantrixTimeWordsTest {
    private val english = PantrixTimeWords.English
    private val turkish = PantrixTimeWords.Turkish
    private val arabic = PantrixTimeWords.Arabic

    @Test
    fun english_puts_an_s_on_every_count_but_one() {
        assertEquals("Last 15 minutes", english.last(15, Minutes))
        assertEquals("Last 1 hour", english.last(1, Hours))
        assertEquals("Next 2 days", english.next(2, Days))
        assertEquals("15 minutes ago", english.ago(15, Minutes, approximate = false))
        assertEquals("~ 2 hours ago", english.ago(2, Hours, approximate = true))
        assertEquals("in 3 weeks", english.fromNow(3, Weeks, approximate = false))
        assertEquals("~ in 1 year", english.fromNow(1, Years, approximate = true))
        assertEquals("minute" to "minutes", english.unit(Minutes, 1) to english.unit(Minutes, 0))
        assertEquals("seconds ago", english.unitAgo(Seconds, 30))
        assertEquals("second from now", english.unitFromNow(Seconds, 1))
        assertEquals("Round to the minute", english.roundTo(Minutes))
        assertEquals("Last 15 minutes, rounded to the minute", english.roundedTo(english.last(15, Minutes), Minutes))
        assertEquals("~ 2 hours ago to now", english.range(english.ago(2, Hours, approximate = true), english.now))
        assertEquals("PantrixTimeWords.English", english.toString())
    }

    @Test
    fun turkish_keeps_a_noun_as_it_is_after_a_number() {
        assertEquals("Son 15 dakika", turkish.last(15, Minutes))
        assertEquals("Son 1 saat", turkish.last(1, Hours))
        assertEquals("Önümüzdeki 2 gün", turkish.next(2, Days))
        assertEquals("15 dakika önce", turkish.ago(15, Minutes, approximate = false))
        assertEquals("~ 2 saat önce", turkish.ago(2, Hours, approximate = true))
        assertEquals("3 hafta sonra", turkish.fromNow(3, Weeks, approximate = false))
        assertEquals("dakika" to "dakika", turkish.unit(Minutes, 1) to turkish.unit(Minutes, 15))
        assertEquals("saniye önce" to "saniye sonra", turkish.unitAgo(Seconds, 30) to turkish.unitFromNow(Seconds, 1))
        assertEquals("Saate yuvarla", turkish.roundTo(Hours))
        assertEquals("Son 15 dakika, dakikaya yuvarlanmış", turkish.roundedTo(turkish.last(15, Minutes), Minutes))
        assertEquals("~ 2 saat önce – şimdi", turkish.range(turkish.ago(2, Hours, approximate = true), turkish.now))
    }

    /** Arabic's six forms: none, one and two by the noun, a few, many by the singular, and the hundreds again. */
    @Test
    fun arabic_says_a_count_in_the_form_it_asks_for() {
        assertEquals(
            listOf(
                ArabicPlural.Zero,
                ArabicPlural.One,
                ArabicPlural.Two,
                ArabicPlural.Few,
                ArabicPlural.Few,
                ArabicPlural.Many,
                ArabicPlural.Many,
                ArabicPlural.Other,
                ArabicPlural.Other,
                ArabicPlural.Few,
                ArabicPlural.Many
            ),
            listOf(0, 1, 2, 3, 10, 11, 99, 100, 102, 103, 111).map(::arabicPlural)
        )
        assertEquals("آخر دقيقة", arabic.last(1, Minutes))
        assertEquals("آخر دقيقتين", arabic.last(2, Minutes))
        assertEquals("آخر ٣ دقائق", arabic.last(3, Minutes))
        assertEquals("آخر ١٥ دقيقة", arabic.last(15, Minutes))
        assertEquals("آخر ١٠٠ دقيقة", arabic.last(100, Minutes))
        assertEquals("قبل ١٥ يومًا", arabic.ago(15, Days, approximate = false))
        assertEquals("قبل حوالي ساعتين", arabic.ago(2, Hours, approximate = true))
        assertEquals("بعد ٣ أسابيع", arabic.fromNow(3, Weeks, approximate = false))
        assertEquals("الساعة القادمة", arabic.next(1, Hours))
        assertEquals("اليوم القادم", arabic.next(1, Days))
        assertEquals("الساعتين القادمتين", arabic.next(2, Hours))
        assertEquals("اليومين القادمين", arabic.next(2, Days))
        assertEquals("الـ٥ أيام القادمة", arabic.next(5, Days))
        assertEquals("الـ١٢ ساعة القادمة", arabic.next(12, Hours))
        assertEquals("الـ٢٠٠ يوم القادمة", arabic.next(200, Days))
        assertEquals("دقيقتان" to "دقائق", arabic.unit(Minutes, 2) to arabic.unit(Minutes, 5))
        assertEquals("يومًا" to "يوم", arabic.unit(Days, 15) to arabic.unit(Days, 0))
        assertEquals("ثوانٍ قبل الآن", arabic.unitAgo(Seconds, 3))
        assertEquals("ساعة من الآن", arabic.unitFromNow(Hours, 1))
        assertEquals("التقريب إلى الدقيقة", arabic.roundTo(Minutes))
        assertEquals("آخر ١٥ دقيقة، مقرّبًا إلى الدقيقة", arabic.roundedTo(arabic.last(15, Minutes), Minutes))
        assertEquals("من قبل ساعتين إلى الآن", arabic.range(arabic.ago(2, Hours, approximate = false), arabic.now))
    }

    /** Every unit has words of its own in every language, and none of them is left empty. */
    @Test
    fun every_unit_has_words_of_its_own() {
        listOf(english, turkish, arabic).forEach { words ->
            listOf(1, 2, 5, 15, 100).forEach { count ->
                val units = PantrixTimeUnit.entries.map { words.unit(it, count) }
                assertEquals(units.size, units.toSet().size, "$words: $units")
                val agos = PantrixTimeUnit.entries.map { words.unitAgo(it, count) }
                val ahead = PantrixTimeUnit.entries.map { words.unitFromNow(it, count) }
                assertTrue((agos + ahead).toSet().size == agos.size * 2, "$words: $agos $ahead")
            }
            val rounds = PantrixTimeUnit.entries.map(words::roundTo)
            assertEquals(rounds.size, rounds.toSet().size, "$words: $rounds")
            assertFalse(words.now.isBlank())
        }
    }

    /** Each pack carries the words of its language. */
    @Test
    fun each_pack_carries_its_language_s_words() {
        assertEquals(english, PantrixStrings.English.timeWords)
        assertEquals(turkish, PantrixStrings.Turkish.timeWords)
        assertEquals(arabic, PantrixStrings.Arabic.timeWords)
    }

    /** A pack given other digits counts time in those as well: a screen has one kind of number. */
    @Test
    fun a_pack_counts_time_in_its_own_digits() {
        val pack = PantrixStrings.Arabic.copy { digits = PantrixStrings.English.digits }
        val words = pack.timeWords
        assertEquals("آخر 15 دقيقة", words.last(15, Minutes))
        assertEquals("الـ12 ساعة القادمة", words.next(12, Hours))
        assertEquals("قبل حوالي 5 أيام", words.ago(5, Days, approximate = true))
        assertEquals("بعد 3 أسابيع", words.fromNow(3, Weeks, approximate = false))
        assertEquals(arabic.ago(2, Hours, approximate = false), words.ago(2, Hours, approximate = false), "no number")
        assertEquals(arabic.now to arabic.unit(Days, 15), words.now to words.unit(Days, 15), "no phrase that counts")
        val turkish = PantrixStrings.Turkish.copy { digits = PantrixStrings.Arabic.digits }
        assertEquals("Son ١٥ dakika", turkish.timeWords.last(15, Minutes))
        // Two packs made alike say the same, and one given its language's digits back has the words themselves.
        assertEquals(words, PantrixStrings.Arabic.copy { digits = PantrixStrings.English.digits }.timeWords)
        assertEquals(arabic, pack.copy { digits = PantrixStrings.Arabic.digits }.timeWords)
    }

    /** How an app's own words write a number is the app's to say, whatever the digits of its pack. */
    @Test
    fun an_app_s_own_words_are_given_as_they_are() {
        val own = object : PantrixTimeWords by english {
            override fun last(
                amount: Int,
                unit: PantrixTimeUnit
            ): String = "Past $amount"
        }
        val words = PantrixStrings.Arabic.copy { timeWords = own }.timeWords
        assertEquals<PantrixTimeWords>(own, words)
        assertEquals("Past 15", words.last(15, Minutes))
    }
}
