package com.pantrixui.android.foundation.l10n

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * How a quantity is written: with a language's own marks and digits, and rounded as it was written and not as a
 * Double holds it.
 */
class PantrixNumbersTest {
    private val english = PantrixStrings.English
    private val turkish = PantrixStrings.Turkish
    private val arabic = PantrixStrings.Arabic

    @Test
    fun a_quantity_is_written_with_its_language_s_marks_and_digits() {
        assertEquals("1,234,567.89", english.decimal(1234567.891))
        assertEquals("1.234.567,89", turkish.decimal(1234567.891))
        assertEquals("١\u066C٢٣٤\u066C٥٦٧\u066B٨٩", arabic.decimal(1234567.891))
        assertEquals("0", english.decimal(0))
        assertEquals("5", english.decimal(5))
        assertEquals("999", english.decimal(999))
        assertEquals("1,000", english.decimal(1000))
        assertEquals("12,345", english.decimal(12345L))
        assertEquals("0.1", english.decimal(0.1f))
        assertEquals("0,5", turkish.decimal(0.5))
    }

    /** Each three digits of the whole are set apart, counted from its end, and a caller may ask for one run. */
    @Test
    fun the_whole_is_grouped_by_three_from_its_end() {
        val wholes = listOf(1, 12, 123, 1234, 12345, 123456, 1234567, 12345678, 123456789)
        val grouped = listOf("1", "12", "123", "1,234", "12,345", "123,456", "1,234,567", "12,345,678", "123,456,789")
        assertEquals(grouped, wholes.map { english.decimal(it) })
        assertEquals("1234567.5", english.decimal(1234567.5, grouped = false))
        assertEquals("1234567,5", turkish.decimal(1234567.5, grouped = false))
        // A language that writes its digits in one run says so with no mark between groups.
        assertEquals("1234567.5", PantrixStrings.English.copy { groupSeparator = "" }.decimal(1234567.5))
        // A mark of more than one sign goes between the groups whole.
        assertEquals("1 . 234 . 567", PantrixStrings.English.copy { groupSeparator = " . " }.decimal(1234567))
    }

    /**
     * A fraction is rounded to the digits asked for, and the noughts that end it are left out down to the fewest
     * asked for.
     */
    @Test
    fun a_fraction_has_as_many_digits_as_it_is_asked_and_no_noughts_at_its_end() {
        assertEquals("2.5", english.decimal(2.50))
        assertEquals("2", english.decimal(2.0))
        assertEquals("2.50", english.decimal(2.5, minFractionDigits = 2))
        assertEquals("2.00", english.decimal(2, minFractionDigits = 2))
        assertEquals("3.14159", english.decimal(3.14159265, fractionDigits = 5))
        assertEquals("3", english.decimal(3.14159265, fractionDigits = 0))
        assertEquals("0.00001235", english.decimal(0.000012345, fractionDigits = 8))
        assertEquals("0.05", english.decimal(0.05))
        assertEquals("0.3", english.decimal(0.1 + 0.2))
        // The fewest alone, where they are more than the quantity has: the rest are noughts.
        assertEquals("1.500", english.decimal(1.5, fractionDigits = 3, minFractionDigits = 3))
    }

    /** A half goes away from nought, as it is taught: up for what is over nought, down for what is under. */
    @Test
    fun a_half_is_rounded_away_from_nought() {
        assertEquals(listOf("1", "2", "3", "4"), listOf(0.5, 1.5, 2.5, 3.5).map { english.decimal(it, 0) })
        assertEquals(listOf("-1", "-2", "-3"), listOf(-0.5, -1.5, -2.5).map { english.decimal(it, 0) })
        assertEquals("0", english.decimal(0.49, fractionDigits = 0))
        assertEquals("1,000", english.decimal(999.995))
        assertEquals("1,000,000", english.decimal(999999.999))
        assertEquals("1", english.decimal(0.999, fractionDigits = 2))
    }

    /**
     * What is rounded is the quantity as it was written. A Double holds `1.005` as a little less than it, and
     * `0.615` as a little less than it too: both are a half in the third place to whoever wrote them, and go up.
     */
    @Test
    fun a_quantity_is_rounded_as_it_was_written_and_not_as_a_double_holds_it() {
        assertEquals("1.01", english.decimal(1.005))
        assertEquals("0.62", english.decimal(0.615))
        assertEquals("1.26", english.decimal(1.255))
        assertEquals("8.35", english.decimal(8.345))
        assertEquals("4.4", english.decimal(4.35, fractionDigits = 1))
        assertEquals("25,000,000,000.01", english.decimal(25000000000.005))
        // What is under the half stays under it: by a digit a Double holds, however far along.
        assertEquals("1", english.decimal(1.0049))
        assertEquals("0.61", english.decimal(0.6149))
        assertEquals("100", english.decimal(100.49999999999993, fractionDigits = 0))
    }

    /** Every hundredth is written back as it is, and a half in the place after it takes it up to the next. */
    @Test
    fun every_hundredth_is_written_back_and_every_half_after_it_goes_up() {
        for (hundredths in 0..HUNDREDTHS step STEP) {
            val written = "${hundredths / PER_WHOLE}.${(hundredths % PER_WHOLE).toString().padStart(2, '0')}"
            val next = hundredths + 1
            val above = "${next / PER_WHOLE}.${(next % PER_WHOLE).toString().padStart(2, '0')}"
            assertEquals(written, english.decimal(written.toDouble(), 2, 2, grouped = false))
            assertEquals(above, english.decimal("${written}5".toDouble(), 2, 2, grouped = false), "${written}5")
            assertEquals(written, english.decimal("${written}49".toDouble(), 2, 2, grouped = false), "${written}49")
        }
    }

    /** A quantity under nought has a minus before it, and one that rounds to nought has none. */
    @Test
    fun what_is_under_nought_has_a_minus_and_what_rounds_to_nought_has_none() {
        assertEquals("-1,234.5", english.decimal(-1234.5))
        assertEquals("-1.234,5", turkish.decimal(-1234.5))
        assertEquals("\u061C-١٢\u066B٥", arabic.decimal(-12.5))
        assertEquals("-0.01", english.decimal(-0.006))
        // A nought among its digits does not make a quantity nought: before the mark, or after it.
        assertEquals("-10", english.decimal(-10))
        assertEquals("-100.5", english.decimal(-100.5))
        assertEquals("-0.05", english.decimal(-0.05))
        assertEquals("-10K", english.compact(-10_000))
        assertEquals("-10%", english.percent(-0.1))
        assertEquals("0", english.decimal(-0.004))
        assertEquals("0", english.decimal(-0.0))
        assertEquals("0.00", english.decimal(-0.004, minFractionDigits = 2))
    }

    /**
     * A Double holds fifteen digits that can be trusted. Digits asked for past them are not written, and of a
     * quantity of more digits than that the fifteen are written with noughts after them.
     */
    @Test
    fun what_a_double_does_not_hold_is_not_written() {
        assertEquals("123,456,789,012,346", english.decimal(123456789012345.678))
        assertEquals("123,456,789,012.35", english.decimal(123456789012.345))
        assertEquals("0.333333333333333", english.decimal(1.0 / 3, fractionDigits = 20))
        assertEquals("1,000,000,000,000,000", english.decimal(1e15))
        assertEquals("9,007,199,254,740,990", english.decimal(9007199254740992.0))
        assertEquals("1,234,500,000,000,000,000,000,000,000,000", english.decimal(1.2345e30))
        assertEquals("250,000,000,000,000", english.decimal(250000000000000.2, fractionDigits = 0))
        assertEquals("0", english.decimal(Double.MIN_VALUE))
        // The digits a quantity under fifteen has after its mark are cut to the fifteen, and rounded there.
        assertEquals("12,345.6789012346", english.decimal(12345.678901234567, fractionDigits = 15))
        assertEquals("12,345.678901234600", english.decimal(12345.678901234567, 15, minFractionDigits = 12))
        // The largest quantities there are have their fifteen digits and nothing after the mark, whatever is asked.
        val largest = english.decimal(1.5e300, fractionDigits = 15, grouped = false)
        assertEquals("15" + "0".repeat(LARGEST_NOUGHTS), largest)
        assertEquals("1" + ",000".repeat(LARGEST_GROUPS), english.decimal(1e300, minFractionDigits = 0))
        // The largest Double there is has no room for a digit more, and is written all the same.
        assertEquals("179769313486232" + "0".repeat(MOST_NOUGHTS), english.decimal(Double.MAX_VALUE, grouped = false))
    }

    /** What is no number, and what has no end, have no digits: each is written as a sign of its own. */
    @Test
    fun what_has_no_digits_is_written_as_what_it_is() {
        assertEquals("NaN", english.decimal(Double.NaN))
        assertEquals("\u221E", english.decimal(Double.POSITIVE_INFINITY))
        assertEquals("\u061C-\u221E", arabic.decimal(Double.NEGATIVE_INFINITY))
        assertEquals("NaN", turkish.compact(Double.NaN))
        assertEquals("\u221E", english.compact(Double.POSITIVE_INFINITY))
        assertEquals("-\u221E", english.percent(Double.NEGATIVE_INFINITY))
        assertEquals("NaN", english.percent(Float.NaN))
    }

    /** A quantity written short is counted in the largest thousands it has one of, to a digit after the mark. */
    @Test
    fun a_quantity_is_written_short_by_the_thousand() {
        val quantities = listOf(0, 7, 999, 1000, 1234, 12_500, 125_000, 1_000_000, 2_500_000, 12_000_000)
        val short = listOf("0", "7", "999", "1K", "1.2K", "12.5K", "125K", "1M", "2.5M", "12M")
        assertEquals(short, quantities.map { english.compact(it) })
        assertEquals("3.4B", english.compact(3.4e9))
        assertEquals("7.8T", english.compact(7.8e12))
        // Past the last kind that has a name there is no next one: it is counted in that.
        assertEquals("1,500T", english.compact(1.5e15))
        assertEquals("-1.2K", english.compact(-1234))
        assertEquals("999.9", english.compact(999.94))
        assertEquals("0.4", english.compact(0.4))
    }

    /** A number that rounds up to a thousand of its kind is one of the next: a million, not a thousand thousands. */
    @Test
    fun a_short_quantity_that_rounds_to_a_thousand_is_one_of_the_next_kind() {
        assertEquals("999.9K", english.compact(999_949))
        assertEquals("1M", english.compact(999_950))
        assertEquals("1K", english.compact(999.96))
        assertEquals("1B", english.compact(999_999_999))
        assertEquals("1T", english.compact(999.96e9))
        assertEquals("1,000T", english.compact(999.96e12))
    }

    @Test
    fun a_short_quantity_has_the_digits_after_the_mark_that_it_is_asked() {
        assertEquals("1.25M", english.compact(1_250_000, fractionDigits = 2))
        assertEquals("1.3M", english.compact(1_250_000))
        assertEquals("2K", english.compact(1500, fractionDigits = 0))
        assertEquals("1K", english.compact(1499, fractionDigits = 0))
        assertEquals("0", english.compact(0.4, fractionDigits = 0))
        assertEquals("0", english.compact(-0.04))
    }

    /** A short quantity keeps the noughts that end its fraction down to the least it is asked, as a column does. */
    @Test
    fun a_short_quantity_keeps_its_noughts_down_to_the_least_it_is_asked() {
        assertEquals("319K", english.compact(319_000))
        assertEquals("319.0K", english.compact(319_000, minFractionDigits = 1))
        assertEquals("1.50M", english.compact(1_500_000, fractionDigits = 2, minFractionDigits = 2))
        assertEquals("1.0M", english.compact(999_950, minFractionDigits = 1))
        assertEquals("319,0\u00A0B", turkish.compact(319_000, minFractionDigits = 1))
    }

    /**
     * Each language counts in its own short words, after a space no line breaks at: Turkish in `B`, `Mn`, `Mr` and
     * `Tn`, Arabic in its words and its digits.
     */
    @Test
    fun each_language_writes_short_in_its_own_words() {
        val quantities = listOf(1234.0, 2.5e6, 3.4e9, 7.8e12)
        assertEquals(listOf("1.2K", "2.5M", "3.4B", "7.8T"), quantities.map { english.compact(it) })
        assertEquals(
            listOf("1,2\u00A0B", "2,5\u00A0Mn", "3,4\u00A0Mr", "7,8\u00A0Tn"),
            quantities.map { turkish.compact(it) }
        )
        assertEquals(
            listOf("١\u066B٢\u00A0ألف", "٢\u066B٥\u00A0مليون", "٣\u066B٤\u00A0مليار", "٧\u066B٨\u00A0ترليون"),
            quantities.map { arabic.compact(it) }
        )
        assertEquals("-1,2\u00A0B", turkish.compact(-1234))
        assertEquals("999,9", turkish.compact(999.94))
    }

    /** A share of a whole is written as a share of a hundred, with the sign where the language has it. */
    @Test
    fun a_share_is_written_as_a_share_of_a_hundred() {
        assertEquals("26%", english.percent(0.256))
        assertEquals("25.6%", english.percent(0.256, fractionDigits = 1))
        assertEquals("100%", english.percent(1))
        assertEquals("7%", english.percent(0.07))
        assertEquals("0%", english.percent(0))
        assertEquals("1,250%", english.percent(12.5))
        assertEquals("-5%", english.percent(-0.05))
        assertEquals("0%", english.percent(-0.001))
        assertEquals("%26", turkish.percent(0.256))
        assertEquals("%25,6", turkish.percent(0.256, fractionDigits = 1))
        // The minus stands before the sign, as Turkish writes it.
        assertEquals("-%5", turkish.percent(-0.05))
        assertEquals("٥٠\u066A\u061C", arabic.percent(0.5))
    }

    /** A share keeps the noughts that end its fraction down to the least it is asked, as a change by a figure does. */
    @Test
    fun a_share_keeps_its_noughts_down_to_the_least_it_is_asked() {
        assertEquals("5%", english.percent(0.05, fractionDigits = 1))
        assertEquals("5.0%", english.percent(0.05, fractionDigits = 1, minFractionDigits = 1))
        assertEquals("-5.0%", english.percent(-0.05, fractionDigits = 1, minFractionDigits = 1))
        assertEquals("0.0%", english.percent(-0.0001, fractionDigits = 1, minFractionDigits = 1))
        assertEquals("%5,0", turkish.percent(0.05, fractionDigits = 1, minFractionDigits = 1))
    }

    /** A pack of an app's own writes with the marks, the digits and the words it is given. */
    @Test
    fun a_pack_writes_with_the_marks_and_the_words_it_is_given() {
        val swiss = PantrixStrings.English.copy {
            decimalSeparator = "."
            groupSeparator = "'"
            percentTemplate = "{number} %"
        }
        assertEquals("1'234'567.5", swiss.decimal(1234567.5))
        assertEquals("26 %", swiss.percent(0.256))
        val own = PantrixStrings.English.copy { digits = "abcdefghij" }
        assertEquals("bca.f", own.decimal(120.5))
        assertEquals("b.cK", own.compact(1234))
        val german = PantrixStrings.English.copy {
            decimalSeparator = ","
            groupSeparator = "."
            thousandsTemplate = "{number} Tsd."
            millionsTemplate = "{number} Mio."
        }
        assertEquals("1,2 Tsd.", german.compact(1234))
        assertEquals("2,5 Mio.", german.compact(2.5e6))
        // What it has no word of its own for is said as English says it.
        assertEquals("3,4B", german.compact(3.4e9))
    }

    /** A fraction of fewer digits than none, or of more at the least than at the most, is refused by name. */
    @Test
    fun digits_that_cannot_be_are_refused() {
        val refusals = listOf(
            assertFailsWith<IllegalArgumentException> { english.decimal(1.5, fractionDigits = -1) },
            assertFailsWith<IllegalArgumentException> {
                english.decimal(1.5, fractionDigits = 1, minFractionDigits = 2)
            },
            assertFailsWith<IllegalArgumentException> { english.decimal(1.5, minFractionDigits = -1) },
            assertFailsWith<IllegalArgumentException> { english.compact(1500, fractionDigits = -1) },
            assertFailsWith<IllegalArgumentException> { english.percent(0.5, fractionDigits = -2) },
            assertFailsWith<IllegalArgumentException> {
                english.compact(1500, fractionDigits = 1, minFractionDigits = 2)
            },
            assertFailsWith<IllegalArgumentException> {
                english.percent(0.5, fractionDigits = 0, minFractionDigits = 1)
            }
        )
        refusals.forEach { refused ->
            assertTrue(" to " in refused.message.orEmpty(), "the refusal names the digits: ${refused.message}")
            assertTrue("fraction" in refused.message.orEmpty(), "and says what they are of: ${refused.message}")
        }
        assertTrue("0 to -1" in refusals.first().message.orEmpty(), refusals.first().message)
        assertTrue("2 to 1" in refusals[1].message.orEmpty(), refusals[1].message)
    }

    /**
     * A pack whose mark before a fraction is none, or is its mark between groups, could not be read back, and a
     * template that does not say where its number goes would lose the number: each is refused by what it was given.
     */
    @Test
    fun marks_and_templates_that_cannot_be_read_are_refused() {
        val none = assertFailsWith<IllegalArgumentException> { PantrixStrings.English.copy { decimalSeparator = "" } }
        assertTrue("fraction" in none.message.orEmpty(), none.message)
        val same = assertFailsWith<IllegalArgumentException> { PantrixStrings.English.copy { decimalSeparator = "," } }
        assertTrue("\",\"" in same.message.orEmpty(), same.message)
        // The Turkish marks the other way round are a pack like any other.
        assertEquals(
            "1.234,5",
            PantrixStrings.English.copy {
                decimalSeparator = ","
                groupSeparator = "."
            }.decimal(1234.5)
        )
        listOf<(String) -> PantrixStrings>(
            { PantrixStrings.English.copy { percentTemplate = it } },
            { PantrixStrings.English.copy { thousandsTemplate = it } },
            { PantrixStrings.English.copy { millionsTemplate = it } },
            { PantrixStrings.English.copy { billionsTemplate = it } },
            { PantrixStrings.English.copy { trillionsTemplate = it } }
        ).forEach { pack ->
            val refused = assertFailsWith<IllegalArgumentException> { pack("no number") }
            assertTrue("\"no number\"" in refused.message.orEmpty(), "it names the template: ${refused.message}")
        }
    }

    private companion object {
        /** How many hundredths the round trip goes through, and by what step: every seventh up to 20,000.00. */
        const val HUNDREDTHS = 2_000_000
        const val STEP = 7
        const val PER_WHOLE = 100

        /** The noughts after the two digits of `1.5e300`, and the groups of three after the one of `1e300`. */
        const val LARGEST_NOUGHTS = 299
        const val LARGEST_GROUPS = 100

        /** The noughts after the fifteen digits of the largest Double. */
        const val MOST_NOUGHTS = 294
    }
}
