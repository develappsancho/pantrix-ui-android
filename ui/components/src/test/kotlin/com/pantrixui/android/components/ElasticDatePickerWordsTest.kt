package com.pantrixui.android.components

import androidx.compose.runtime.saveable.SaverScope
import com.pantrixui.android.components.date.elasticdatepicker.PantrixQuickRange
import com.pantrixui.android.components.date.elasticdatepicker.PantrixRecentRanges
import com.pantrixui.android.components.date.elasticdatepicker.TimeWording
import com.pantrixui.android.components.date.elasticdatepicker.humanized
import com.pantrixui.android.components.date.elasticdatepicker.inUnit
import com.pantrixui.android.components.date.elasticdatepicker.quickOf
import com.pantrixui.android.components.date.elasticdatepicker.quickRange
import com.pantrixui.android.components.date.elasticdatepicker.readMoment
import com.pantrixui.android.foundation.date.PantrixTimePoint.Absolute
import com.pantrixui.android.foundation.date.PantrixTimePoint.Now
import com.pantrixui.android.foundation.date.PantrixTimePoint.Relative
import com.pantrixui.android.foundation.date.PantrixTimeRange
import com.pantrixui.android.foundation.date.PantrixTimeUnit
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Days
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Hours
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Minutes
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Months
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Seconds
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Weeks
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Years
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/**
 * An elastic date picker's words and lists apart from its screen: a range in words in Elastic UI's order, a distance in
 * the unit that reads best, what a quick select starts at, the ranges offered by name and those used lately.
 */
@RunWith(RobolectricTestRunner::class)
class ElasticDatePickerWordsTest {
    private val now = Instant.parse("2026-10-17T11:25:30.250Z")
    private val istanbul: (Instant) -> Duration = { 3.hours }
    private val english = PantrixStrings.English
    private val named = PantrixQuickRange.commonlyUsed(english)

    private fun wording(
        round: Boolean = true,
        is24Hour: Boolean = true,
        strings: PantrixStrings = english
    ) = TimeWording(strings, now, istanbul, firstDayOfWeek = 1, roundRelativeUnits = round, is24Hour = is24Hour)

    /** A named range by its name; one that ends or starts now as the last or the next amount; any other by its ends. */
    @Test
    fun a_range_is_said_in_elastic_order() {
        val words = wording()
        assertEquals("Today", words.range(PantrixTimeRange(Relative(0, Days, Days), Relative(0, Days, Days)), named))
        assertEquals("Last 15 minutes", words.range(PantrixTimeRange(Relative(-15, Minutes), Now), named))
        assertEquals("Next 2 hours", words.range(PantrixTimeRange(Now, Relative(2, Hours)), named))
        assertEquals(
            "Last 15 minutes, rounded to the minute",
            words.range(PantrixTimeRange(Relative(-15, Minutes, Minutes), Now), named)
        )
        assertEquals(
            "Next 1 day, rounded to the day",
            words.range(PantrixTimeRange(Now, Relative(1, Days, Days)), named)
        )
        assertEquals(
            "~ 2 hours ago to ~ 30 minutes ago",
            words.range(PantrixTimeRange(Relative(-90, Minutes), Relative(-30, Minutes)), named)
        )
        // A range that starts later than now and ends now is no "last": its ends are said.
        assertEquals("~ in 2 hours to now", words.range(PantrixTimeRange(Relative(2, Hours), Now), named))
        assertEquals(
            "Last 15 minutes",
            words.range(PantrixTimeRange(Relative(-15, Minutes), Now), emptyList()),
            "no name is needed for a last amount"
        )
        assertEquals(
            "~ 14 hours ago to ~ in 10 hours",
            words.range(PantrixTimeRange(Relative(0, Days, Days), Relative(0, Days, Days)), emptyList()),
            "today without its name is its two ends"
        )
    }

    /** An end is a moment on the reader's clock, now, or a distance from now. */
    @Test
    fun an_end_is_a_moment_now_or_a_distance() {
        val moment = Absolute(Instant.parse("2026-10-17T11:15:00Z"))
        assertEquals("Oct 17, 2026 14:15", wording().end(moment, asEnd = false))
        assertEquals("Oct 17, 2026 2:15 PM", wording(is24Hour = false).end(moment, asEnd = false))
        assertEquals("now", wording().end(Now, asEnd = true))
        assertEquals("now", wording().end(Relative(0, Seconds), asEnd = true), "no move is now")
        assertEquals("now", wording().end(Relative(0, Seconds, Seconds), asEnd = false), "rounded to no distance")
        assertEquals("~ 15 minutes ago", wording().end(Relative(-15, Minutes), asEnd = false))
        assertEquals("~ in 2 hours", wording().end(Relative(2, Hours), asEnd = true))
        // The end of a rounded unit is its last millisecond: today ends in about ten hours, at 23:59:59.999.
        assertEquals("~ in 10 hours", wording().end(Relative(0, Days, Days), asEnd = true))
        assertEquals("~ 14 hours ago", wording().end(Relative(0, Days, Days), asEnd = false))
        val turkish = wording(strings = PantrixStrings.Turkish, round = false)
        assertEquals("15 dakika önce", turkish.end(Relative(-15, Minutes), asEnd = false))
    }

    /** With no rounding of units, a relative end keeps its own unit: exactly where it is not rounded, roughly where. */
    @Test
    fun an_end_keeps_its_unit_where_units_are_not_rounded() {
        val words = wording(round = false)
        assertEquals("90 minutes ago", words.end(Relative(-90, Minutes), asEnd = false))
        assertEquals("in 2 hours", words.end(Relative(2, Hours), asEnd = true))
        assertEquals("~ 2 days ago", words.end(Relative(-1, Days, Days), asEnd = false), "yesterday's start, in days")
        assertEquals("~ 2 hours ago", wording().end(Relative(-90, Minutes), asEnd = false))
    }

    /** moment.js's bounds: seconds under 45, minutes under 45, hours under 22, days under 26, months under 11. */
    @Test
    fun a_distance_takes_the_unit_that_reads_best() {
        assertEquals(0 to Seconds, humanized(0))
        assertEquals(44 to Seconds, humanized(44))
        assertEquals(1 to Minutes, humanized(45))
        assertEquals(44 to Minutes, humanized(44 * 60 + 29))
        assertEquals(1 to Hours, humanized(44 * 60 + 30))
        assertEquals(2 to Hours, humanized(90 * 60))
        assertEquals(21 to Hours, humanized(21 * 3_600 + 1_799))
        assertEquals(1 to Days, humanized(21 * 3_600 + 1_800))
        assertEquals(25 to Days, humanized(25 * 86_400 + 43_199))
        assertEquals(1 to Months, humanized(25 * 86_400 + 43_200))
        assertEquals(10 to Months, humanized(10 * 30 * 86_400 + 15 * 86_400 - 1))
        assertEquals(1 to Years, humanized(10 * 30 * 86_400 + 15 * 86_400))
        assertEquals(3 to Years, humanized(3 * 365 * 86_400))
        assertEquals(9, inUnit(9, Seconds))
        assertEquals(1, inUnit(7 * 86_400, Weeks))
        assertEquals(1, inUnit(30 * 86_400, Months))
        assertEquals(1, inUnit(365 * 86_400, Years))
        assertEquals(Int.MAX_VALUE, inUnit(Long.MAX_VALUE / 2, Seconds), "a count past an Int stops at the largest")
    }

    /**
     * A quick select starts at the range on show where it is the last or the next amount, and at 15 minutes where not.
     */
    @Test
    fun a_quick_select_starts_at_the_range_on_show() {
        quickOf(PantrixTimeRange(Relative(-2, Hours), Now)).let {
            assertEquals(listOf(true, 2, Hours), listOf(it.last, it.amount, it.unit))
        }
        quickOf(PantrixTimeRange(Now, Relative(3, Days))).let {
            assertEquals(listOf(false, 3, Days), listOf(it.last, it.amount, it.unit))
        }
        for (other in listOf(
            PantrixTimeRange(Relative(-2, Hours, Hours), Now),
            PantrixTimeRange(Now, Relative(3, Days, Days)),
            PantrixTimeRange(Relative(2, Hours), Now),
            PantrixTimeRange(Now, Relative(-3, Days)),
            PantrixTimeRange(Relative(-2, Hours), Relative(-1, Hours))
        )) {
            quickOf(other).let {
                assertEquals(listOf(true, 15, Minutes), listOf(it.last, it.amount, it.unit), "$other")
            }
        }
        assertEquals(PantrixTimeRange(Relative(-5, Weeks), Now), quickRange(last = true, amount = 5, unit = Weeks))
        assertEquals(PantrixTimeRange(Now, Relative(5, Years)), quickRange(last = false, amount = 5, unit = Years))
    }

    /** Elastic UI's eight in the strings' language, each from the start of its unit, the last three to now. */
    @Test
    fun the_ranges_offered_by_name_are_elastic_eight() {
        val turkish = PantrixQuickRange.commonlyUsed(PantrixStrings.Turkish)
        assertEquals(
            listOf(
                "Today",
                "This week",
                "This month",
                "This year",
                "Yesterday",
                "Week to date",
                "Month to date",
                "Year to date"
            ),
            named.map { it.label }
        )
        assertEquals("Bugün", turkish.first().label)
        val whole = { unit: PantrixTimeUnit ->
            PantrixTimeRange(Relative(0, unit, unit), Relative(0, unit, unit))
        }
        assertEquals(
            listOf(
                whole(Days),
                whole(Weeks),
                whole(Months),
                whole(Years),
                PantrixTimeRange(Relative(-1, Days, Days), Relative(-1, Days, Days)),
                PantrixTimeRange(Relative(0, Weeks, Weeks), Now),
                PantrixTimeRange(Relative(0, Months, Months), Now),
                PantrixTimeRange(Relative(0, Years, Years), Now)
            ),
            named.map { it.range }
        )
        assertEquals(PantrixQuickRange("Today", whole(Days)), named.first())
        assertEquals(PantrixQuickRange("Today", whole(Days)).hashCode(), named.first().hashCode())
        assertNotEquals(PantrixQuickRange("Bugün", whole(Days)), named.first())
        assertNotEquals(PantrixQuickRange("Today", whole(Weeks)), named.first())
        assertEquals("PantrixQuickRange(Today, ${whole(Days)})", named.first().toString())
    }

    /** A range applied goes first, once, and the oldest past the most kept is dropped. */
    @Test
    fun ranges_used_lately_keep_the_latest_first() {
        val lastHour = PantrixTimeRange(Relative(-1, Hours), Now)
        val today = named.first().range
        val week = named[1].range
        val recent = PantrixRecentRanges(initial = listOf(lastHour, lastHour, today, week), max = 2)
        assertEquals(listOf(lastHour, today), recent.ranges, "the initial ones once each, as many as are kept")
        recent.record(week)
        assertEquals(listOf(week, lastHour), recent.ranges)
        recent.record(lastHour)
        assertEquals(listOf(lastHour, week), recent.ranges, "one used again moves to the front")
        recent.clear()
        assertEquals(emptyList(), recent.ranges)
        assertEquals(10, PantrixRecentRanges().max)
        assertFailsWith<IllegalArgumentException> { PantrixRecentRanges(max = 0) }
    }

    /** The ranges are saved as date math, a moment in UTC to the fraction of its second, and come back as they were. */
    @Test
    fun ranges_used_lately_are_saved_as_date_math() {
        val moment = Absolute(Instant.parse("2026-10-17T11:10:30.250Z"))
        val ranges = listOf(
            PantrixTimeRange(moment, Absolute(Instant.parse("2026-10-17T11:25:30.250Z"))),
            PantrixTimeRange(Relative(-1, Days, Days), Relative(-1, Days, Days)),
            PantrixTimeRange(Relative(-15, Minutes), Now)
        )
        val saver = PantrixRecentRanges.Saver
        val saved = with(saver) { SaverScope { true }.save(PantrixRecentRanges(ranges, max = 4)) }
        assertEquals(
            listOf(
                4,
                "2026-10-17T11:10:30.250+00:00",
                "2026-10-17T11:25:30.250+00:00",
                "now-1d/d",
                "now-1d/d",
                "now-15m",
                "now"
            ),
            saved
        )
        val restored = saver.restore(saved!!)!!
        assertEquals(ranges, restored.ranges)
        assertEquals(4, restored.max)
        // A pair with an end that cannot be read is dropped, and the rest kept.
        val damaged = saver.restore(listOf(3, "now-15m", "now", "yesterday", "now"))!!
        assertEquals(listOf(PantrixTimeRange(Relative(-15, Minutes), Now)), damaged.ranges)
        assertEquals(3, damaged.max)
    }

    /** A range's name is its name among the named, or the last or the next amount; any other range has none. */
    @Test
    fun a_range_has_a_name_or_none() {
        val words = wording()
        assertEquals("Today", words.name(PantrixTimeRange(Relative(0, Days, Days), Relative(0, Days, Days)), named))
        assertEquals("Last 15 minutes", words.name(PantrixTimeRange(Relative(-15, Minutes), Now), named))
        assertEquals("Next 2 hours", words.name(PantrixTimeRange(Now, Relative(2, Hours)), named))
        assertEquals(null, words.name(PantrixTimeRange(Relative(-90, Minutes), Relative(-30, Minutes)), named))
        assertEquals(null, words.name(PantrixTimeRange(Relative(2, Hours), Now), named))
        assertEquals(null, words.name(PantrixTimeRange(Now, Now), named))
        // No move is no "last" and no "next": today so far and the rest of today are said by their ends.
        assertEquals(null, words.name(PantrixTimeRange(Relative(0, Days, Days), Now), emptyList()))
        assertEquals(null, words.name(PantrixTimeRange(Now, Relative(0, Days, Days)), emptyList()))
    }

    /** A moment is written with its seconds where it has any, and read back in the language's words or as ISO 8601. */
    @Test
    fun a_moment_is_written_and_read_back() {
        val words = wording()
        assertEquals("Oct 17, 2026 14:15", words.end(Absolute(Instant.parse("2026-10-17T11:15:00Z")), asEnd = false))
        assertEquals(
            "Oct 17, 2026 14:15:30",
            words.end(Absolute(Instant.parse("2026-10-17T11:15:30.900Z")), asEnd = false),
            "the seconds, and no fraction of them"
        )
        val turkish = PantrixStrings.Turkish
        val arabic = PantrixStrings.Arabic
        val read = listOf(
            "Oct 17, 2026 14:15" to english,
            "  oct 17, 2026 2:15 pm " to english,
            "October 17, 2026 14:15:00" to english,
            "Oct 17, 2026 02:15 PM" to english,
            "2026-10-17T14:15" to english,
            "2026-10-17 14:15:00" to english,
            "2026-10-17T11:15:00Z" to english,
            "2026-10-17T13:15:00+02:00" to english,
            "17 Eki 2026 14:15" to turkish,
            "17 Ekim 2026 ÖS 2:15" to turkish,
            "١٧ أكتوبر ٢٠٢٦ ١٤:١٥" to arabic
        )
        for ((text, strings) in read) {
            assertEquals(Instant.parse("2026-10-17T11:15:00Z"), readMoment(text, strings, istanbul), text)
        }
        assertEquals(Instant.parse("2026-10-17T11:15:09Z"), readMoment("Oct 17, 2026 14:15:09", english, istanbul))
        val january = readMoment("Jan 5, 2026 10:00", english, istanbul)
        assertEquals(Instant.parse("2026-01-05T07:00:00Z"), january, "January")
        assertEquals(Instant.parse("2026-12-31T20:59:00Z"), readMoment("December 31, 2026 23:59", english, istanbul))
        assertEquals(Instant.parse("2026-10-16T21:15:00Z"), readMoment("Oct 17, 2026 12:15 AM", english, istanbul))
        assertEquals(Instant.parse("2026-10-17T09:15:00Z"), readMoment("Oct 17, 2026 12:15 PM", english, istanbul))
        assertEquals(Instant.parse("2026-10-17T10:15:00Z"), readMoment("Oct 17, 2026 1:15 PM", english, istanbul))
        for (text in listOf(
            "",
            "the day after",
            "Oct 32, 2026 14:15",
            "Oct 17, 2026 25:00",
            "Oct 17, 2026 13:15 PM",
            "Oct 17, 2026 0:15 AM",
            "Oct 17 2026 14:15",
            "Foo 17, 2026 14:15",
            "Oct 17, 2026",
            "2026-13-01T10:00"
        )) {
            assertEquals(null, readMoment(text, english, istanbul), text)
        }
    }
}
