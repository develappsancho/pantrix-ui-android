package com.pantrixui.android.components

import com.pantrixui.android.components.chart.cartesian.ChartTime
import com.pantrixui.android.components.chart.cartesian.ChartTimeUnit
import com.pantrixui.android.components.chart.time.ChartClock
import com.pantrixui.android.components.chart.time.CivilTime
import com.pantrixui.android.components.chart.time.MOST_MARKS
import com.pantrixui.android.components.chart.time.TIME_STEPS
import com.pantrixui.android.components.chart.time.TimeMark
import com.pantrixui.android.components.chart.time.TimeStep
import com.pantrixui.android.components.chart.time.TimeWords
import com.pantrixui.android.components.chart.time.civilOf
import com.pantrixui.android.components.chart.time.dateOf
import com.pantrixui.android.components.chart.time.daysTo
import com.pantrixui.android.components.chart.time.marks
import com.pantrixui.android.components.chart.time.seconds
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/**
 * Time with no library of dates: the calendar counted from the start of 1970, a clock that is some way ahead of
 * UTC, the round moments an axis is marked at, and how a moment is written.
 */
@RunWith(RobolectricTestRunner::class)
class ChartTimeTest {
    private val utc = ChartClock { Duration.ZERO }
    private val istanbul = ChartClock { 3.hours }

    /** The moment [text] names, in milliseconds from the start of 1970. */
    private fun at(text: String): Long = Instant.parse(text).toEpochMilliseconds()

    /** The moments as they are written by the standard library, to the second: what a test reads. */
    private fun List<Long>.written(): List<String> = map { Instant.fromEpochMilliseconds(it).toString() }

    /** The marks of so many of [unit] from [from] to [to] by this clock, as the standard library writes them. */
    private fun ChartClock.marked(
        from: String,
        to: String,
        unit: ChartTimeUnit,
        count: Int
    ): List<String> = marks(at(from), at(to), TimeStep(unit, count)).written()

    /** Two times of a chart that are given the same are one, and one says what it was given. */
    @Test
    fun a_chart_s_time_is_what_it_is_given() {
        val format: (Instant, ChartTimeUnit) -> String = { _, _ -> "t" }
        val offset: (Instant) -> Duration = { Duration.ZERO }
        assertEquals(ChartTime(format, offset), ChartTime(format, offset))
        assertEquals(ChartTime(format, offset).hashCode(), ChartTime(format, offset).hashCode())
        assertNotEquals(ChartTime(format, offset), ChartTime(format))
        assertNotEquals(ChartTime(format), ChartTime(offset = offset))
        assertNotEquals(ChartTime(format), ChartTime(format, gapless = true))
        assertEquals(ChartTime(gapless = true).hashCode(), ChartTime(gapless = true).hashCode())
        assertEquals("ChartTime(format=true, offset=false, gapless=false)", ChartTime(format).toString())
        val gapless = ChartTime(offset = offset, gapless = true)
        assertEquals("ChartTime(format=false, offset=true, gapless=true)", gapless.toString())
    }

    /** A moment's seconds from the start of 1970 are its day and its time of day, before 1970 as after it. */
    @Test
    fun a_count_of_seconds_is_a_day_and_a_time_of_day() {
        assertEquals(CivilTime(1970, 1, 1), civilOf(0))
        assertEquals(CivilTime(1970, 1, 1, 23, 59, 59), civilOf(86_399))
        assertEquals(CivilTime(1970, 1, 2), civilOf(86_400))
        assertEquals(CivilTime(1969, 12, 31, 23, 59, 59), civilOf(-1))
        assertEquals(CivilTime(2026, 10, 13, 14, 5, 9), civilOf(Instant.parse("2026-10-13T14:05:09Z").epochSeconds))
        assertEquals(CivilTime(2024, 2, 29, 12), civilOf(Instant.parse("2024-02-29T12:00:00Z").epochSeconds))
        assertEquals(CivilTime(1900, 3, 1), civilOf(Instant.parse("1900-03-01T00:00:00Z").epochSeconds))
        assertEquals(CivilTime(1600, 2, 29, 0, 0, 1), civilOf(Instant.parse("1600-02-29T00:00:01Z").epochSeconds))
        // And back.
        assertEquals(Instant.parse("2026-10-13T14:05:09Z").epochSeconds, CivilTime(2026, 10, 13, 14, 5, 9).seconds())
        assertEquals(0L, CivilTime(1970, 1, 1).seconds())
        assertEquals(-1L, CivilTime(1969, 12, 31, 23, 59, 59).seconds())
    }

    /**
     * The days are counted through leap years and centuries alike: every day from long before 1970 to long after
     * it is the day after the one before, and its date leads back to its number.
     */
    @Test
    fun the_days_are_counted_through_leap_years_and_centuries() {
        assertEquals(0L, daysTo(1970, 1, 1))
        assertEquals(Triple(1970, 1, 1), dateOf(0))
        assertEquals(Triple(2000, 2, 29), dateOf(daysTo(2000, 2, 29)))
        // 1900 was no leap year: its twenty-ninth of February is the first of March.
        assertEquals(Triple(1900, 3, 1), dateOf(daysTo(1900, 2, 29)))
        assertEquals(366L, daysTo(2025, 1, 1) - daysTo(2024, 1, 1))
        assertEquals(365L, daysTo(2026, 1, 1) - daysTo(2025, 1, 1))
        assertEquals(146_097L, daysTo(2400, 1, 1) - daysTo(2000, 1, 1))
        var before = dateOf(-150_000L)
        for (day in -149_999L..150_000L) {
            val date = dateOf(day)
            assertEquals(day, daysTo(date.first, date.second, date.third), "the date of day $day leads back to it")
            val next = when {
                date.third != 1 -> Triple(before.first, before.second, before.third + 1)
                date.second != 1 -> Triple(before.first, before.second + 1, 1)
                else -> Triple(before.first + 1, 1, 1)
            }
            assertEquals(next, date, "the day after $before")
            before = date
        }
    }

    /** A month past the twelfth runs on into the next year, and one before the first back into the year before. */
    @Test
    fun a_month_past_the_twelfth_is_of_the_next_year() {
        assertEquals(daysTo(2027, 1, 1), daysTo(2026, 13, 1))
        assertEquals(daysTo(2028, 3, 1), daysTo(2026, 27, 1))
        assertEquals(daysTo(2025, 12, 1), daysTo(2026, 0, 1))
        assertEquals(daysTo(2025, 1, 1), daysTo(2026, -11, 1))
        assertEquals(CivilTime(2027, 2, 1).seconds(), CivilTime(2026, 14, 1).seconds())
    }

    /**
     * A clock shows a moment as far on as it is ahead of UTC, and a time it shows is the moment that far back; a
     * clock that is put forward is asked at the moment itself.
     */
    @Test
    fun a_clock_shows_a_moment_as_far_on_as_it_is_ahead() {
        val noon = at("2026-10-13T12:00:00Z")
        assertEquals(CivilTime(2026, 10, 13, 12), utc.civil(noon))
        assertEquals(CivilTime(2026, 10, 13, 15), istanbul.civil(noon))
        assertEquals(CivilTime(2026, 10, 14, 1, 30), ChartClock { 13.hours + 30.minutes }.civil(noon))
        assertEquals(CivilTime(2026, 10, 12, 23), ChartClock { (-13).hours }.civil(noon))
        assertEquals(noon, istanbul.moment(istanbul.shows(noon)))
        assertEquals(noon, utc.moment(noon / 1000))
        // A moment a little before a whole second is of the second before, before 1970 too.
        assertEquals(-1L, utc.shows(-1L))
        assertEquals(0L, utc.shows(999L))
        // An hour ahead until the change, two from then on: the time is taken back by what the clock is ahead by
        // at the moment it leads to.
        val change = at("2026-03-29T01:00:00Z")
        val berlin = ChartClock { if (it.toEpochMilliseconds() < change) 1.hours else 2.hours }
        assertEquals(at("2026-03-28T23:00:00Z"), berlin.moment(CivilTime(2026, 3, 29).seconds()))
        assertEquals(at("2026-03-29T10:00:00Z"), berlin.moment(CivilTime(2026, 3, 29, 12).seconds()))
        assertEquals(CivilTime(2026, 3, 29, 3), berlin.civil(change))
        assertEquals(CivilTime(2026, 3, 29, 1, 59, 59), berlin.civil(change - 1000))
        // Half past two is never shown that night: it is taken for the moment an hour and a half past the
        // clock's last hour before the change, when the clock shows half past three.
        assertEquals(at("2026-03-29T01:30:00Z"), berlin.moment(CivilTime(2026, 3, 29, 2, 30).seconds()))
        assertEquals(CivilTime(2026, 3, 29, 3, 30), berlin.civil(at("2026-03-29T01:30:00Z")))
    }

    /**
     * The marks of a step are the moments at which the clock shows a round time of it, the two ends taken in:
     * hours counted from midnight, weeks from a Monday, and quarters and decades from the start of a year.
     */
    @Test
    fun the_marks_of_a_step_stand_at_the_clock_s_round_times() {
        val day = at("2026-10-13T01:00:00Z") to at("2026-10-13T13:00:00Z")
        val threes = utc.marks(day.first, day.second, TimeStep(ChartTimeUnit.Hour, 3)).written()
        val hours = listOf("03", "06", "09", "12").map { "2026-10-13T$it:00:00Z" }
        assertEquals(hours, threes)
        // By a clock three hours ahead the round times are three hours earlier by UTC: here the same moments.
        assertEquals(hours, istanbul.marks(day.first, day.second, TimeStep(ChartTimeUnit.Hour, 3)).written())
        val sixes = istanbul.marks(day.first, day.second, TimeStep(ChartTimeUnit.Hour, 6)).written()
        assertEquals(listOf("2026-10-13T03:00:00Z", "2026-10-13T09:00:00Z"), sixes)
        // Both ends are marks where they are round.
        val whole = utc.marks(at("2026-10-13T00:00:00Z"), at("2026-10-13T12:00:00Z"), TimeStep(ChartTimeUnit.Hour, 6))
        assertEquals(listOf("2026-10-13T00:00:00Z", "2026-10-13T06:00:00Z", "2026-10-13T12:00:00Z"), whole.written())
        val quarter = utc.marked("2026-10-13T14:07:00Z", "2026-10-13T14:50:00Z", ChartTimeUnit.Minute, 15)
        assertEquals(listOf("14:15", "14:30", "14:45").map { "2026-10-13T$it:00Z" }, quarter)
        val fives = utc.marked("2026-10-13T14:07:02Z", "2026-10-13T14:07:16Z", ChartTimeUnit.Second, 5)
        assertEquals(listOf("05", "10", "15").map { "2026-10-13T14:07:${it}Z" }, fives)
        // A day starts at the clock's midnight, and a week on a Monday: the twelfth of October 2026 is one.
        val week = at("2026-10-10T00:00:00Z") to at("2026-10-27T00:00:00Z")
        val days = istanbul.marked("2026-10-13T00:00:00Z", "2026-10-15T00:00:00Z", ChartTimeUnit.Day, 1)
        assertEquals(listOf("2026-10-13T21:00:00Z", "2026-10-14T21:00:00Z"), days)
        val mondays = utc.marks(week.first, week.second, TimeStep(ChartTimeUnit.Day, 7)).written()
        assertEquals(listOf("12", "19", "26").map { "2026-10-${it}T00:00:00Z" }, mondays)
        val fortnights = utc.marks(week.first, week.second, TimeStep(ChartTimeUnit.Day, 14)).written()
        assertEquals(1, fortnights.size)
        assertTrue(fortnights.single() in mondays, "every other Monday: $fortnights")
        val year = at("2026-01-15T00:00:00Z") to at("2026-12-15T00:00:00Z")
        val quarters = utc.marks(year.first, year.second, TimeStep(ChartTimeUnit.Month, 3)).written()
        assertEquals(listOf("04", "07", "10").map { "2026-$it-01T00:00:00Z" }, quarters)
        val months = utc.marked("2026-11-15T00:00:00Z", "2027-02-15T00:00:00Z", ChartTimeUnit.Month, 1)
        assertEquals(listOf("2026-12", "2027-01", "2027-02").map { "$it-01T00:00:00Z" }, months)
        val fiveYears = utc.marked("2019-06-01T00:00:00Z", "2031-06-01T00:00:00Z", ChartTimeUnit.Year, 5)
        assertEquals(listOf("2020", "2025", "2030").map { "$it-01-01T00:00:00Z" }, fiveYears)
        // A stretch that starts on a round year has it for its first mark, at the first moment of its January.
        val fromRound = utc.marked("2020-01-01T00:00:00Z", "2031-06-01T00:00:00Z", ChartTimeUnit.Year, 5)
        assertEquals(fiveYears, fromRound)
        // A quarter starts in January, April, July or October, whichever month the stretch starts in.
        val fromFebruary = utc.marked("2026-02-15T00:00:00Z", "2026-12-15T00:00:00Z", ChartTimeUnit.Month, 3)
        assertEquals(quarters, fromFebruary)
        val fromMay = utc.marked("2026-05-15T00:00:00Z", "2026-12-15T00:00:00Z", ChartTimeUnit.Month, 3)
        assertEquals(quarters.drop(1), fromMay)
        // The marks are looked for from the round time just before the stretch, not from a year before it: three
        // months are found in the turns three marks are given.
        val winter = at("2026-11-15T00:00:00Z") to at("2027-02-15T00:00:00Z")
        assertEquals(3, utc.marks(winter.first, winter.second, TimeStep(ChartTimeUnit.Month, 1), most = 3).size)
        val decades = at("2019-06-01T00:00:00Z") to at("2031-06-01T00:00:00Z")
        assertEquals(3, utc.marks(decades.first, decades.second, TimeStep(ChartTimeUnit.Year, 5), most = 3).size)
    }

    /**
     * A step far too fine for its stretch has no marks, and neither has a stretch that ends before it starts; and
     * whatever a clock says, the marks are worked out in a number of turns that is known.
     */
    @Test
    fun a_step_too_fine_for_its_stretch_has_no_marks() {
        val from = at("2026-10-13T00:00:00Z")
        val to = at("2026-10-14T00:00:00Z")
        assertEquals(emptyList(), utc.marks(from, to, TimeStep(ChartTimeUnit.Second, 1)))
        assertEquals(emptyList(), utc.marks(from, to, TimeStep(ChartTimeUnit.Minute, 15)))
        assertEquals(25, utc.marks(from, to, TimeStep(ChartTimeUnit.Hour, 1)).size)
        assertEquals(emptyList(), utc.marks(to, from, TimeStep(ChartTimeUnit.Hour, 1)))
        assertEquals(listOf(from), utc.marks(from, from, TimeStep(ChartTimeUnit.Hour, 1)))
        // No more than are asked for: five where four are let be are none.
        assertEquals(emptyList(), utc.marks(from, to, TimeStep(ChartTimeUnit.Hour, 6), most = 4))
        assertEquals(5, utc.marks(from, to, TimeStep(ChartTimeUnit.Hour, 6), most = 5).size)
        // A stretch just as long as four steps, with four marks in it, has the four.
        val shifted = utc.marked("2026-10-13T00:30:00Z", "2026-10-14T00:30:00Z", ChartTimeUnit.Hour, 6)
        assertEquals(listOf("13T06", "13T12", "13T18", "14T00").map { "2026-10-$it:00:00Z" }, shifted)
        val later = at("2026-10-13T00:30:00Z") to at("2026-10-14T00:30:00Z")
        assertEquals(4, utc.marks(later.first, later.second, TimeStep(ChartTimeUnit.Hour, 6), most = 4).size)
        assertEquals(emptyList(), utc.marks(later.first, later.second, TimeStep(ChartTimeUnit.Hour, 6), most = 3))
        // Hours before 1970 are counted back from it: round all the same.
        val before = utc.marked("1969-12-31T19:30:00Z", "1970-01-01T01:00:00Z", ChartTimeUnit.Hour, 3)
        assertEquals(listOf("1969-12-31T21:00:00Z", "1970-01-01T00:00:00Z"), before)
        // A clock that says something else each time it is asked.
        var turn = 0L
        val mad = ChartClock { (turn++ % 7 * 5 - 15).hours }
        TIME_STEPS.forEach { step -> assertTrue(mad.marks(from, to, step).size <= MOST_MARKS, "ends for $step") }
    }

    /**
     * The steps go from the finest to the coarsest, and no two of them are as long: seconds and minutes by one,
     * five, fifteen and thirty, hours by one, three, six and twelve, days by one, two, a week and two, months by
     * one, a quarter and a half year, and years by ones, twos and fives of each power of ten.
     */
    @Test
    fun the_steps_go_from_the_finest_to_the_coarsest() {
        val lengths = TIME_STEPS.map { it.seconds }
        assertEquals(lengths.sorted(), lengths)
        assertEquals(lengths.size, lengths.toSet().size)
        val counts = TIME_STEPS.groupBy({ it.unit }, { it.count })
        val expected = mapOf(
            ChartTimeUnit.Second to listOf(1, 5, 15, 30),
            ChartTimeUnit.Minute to listOf(1, 5, 15, 30),
            ChartTimeUnit.Hour to listOf(1, 3, 6, 12),
            ChartTimeUnit.Day to listOf(1, 2, 7, 14),
            ChartTimeUnit.Month to listOf(1, 3, 6),
            ChartTimeUnit.Year to listOf(1, 2, 5, 10, 20, 50, 100, 200, 500, 1000)
        )
        assertEquals(expected, counts)
        assertEquals(ChartTimeUnit.entries, TIME_STEPS.map { it.unit }.distinct())
        // A step is so many of its unit long, a month taken for thirty days and a year for three hundred and
        // sixty-five.
        val day = 86_400L
        val units = listOf(1L, 60L, 3600L, day, 30 * day, 365 * day)
        assertEquals(units, ChartTimeUnit.entries.map { TimeStep(it, 1).seconds })
        assertEquals(7 * day, TimeStep(ChartTimeUnit.Day, 7).seconds)
        assertEquals(15 * 60L, TimeStep(ChartTimeUnit.Minute, 15).seconds)
    }

    /**
     * A mark is written short, by what its axis counts in: a time of day, a day, a month by its name, a year; a
     * midnight among hours as its day, and a January among months as its year.
     */
    @Test
    fun a_mark_is_written_by_what_its_axis_counts_in() {
        val english = TimeWords(utc, PantrixStrings.English, format = null)
        val moment = at("2026-10-13T14:05:09Z")
        val written = ChartTimeUnit.entries.map { english.mark(moment, it) }
        assertEquals(listOf("14:05:09", "14:05", "14:05", "Oct 13", "Oct", "2026"), written)
        val midnight = at("2026-10-13T00:00:00Z")
        val atMidnight = ChartTimeUnit.entries.map { english.mark(midnight, it) }
        assertEquals(listOf("00:00:00", "Oct 13", "Oct 13", "Oct 13", "Oct", "2026"), atMidnight)
        assertEquals("00:30", english.mark(at("2026-10-13T00:30:00Z"), ChartTimeUnit.Minute))
        assertEquals("2027", english.mark(at("2027-01-01T00:00:00Z"), ChartTimeUnit.Month))
        assertEquals("Feb", english.mark(at("2027-02-01T00:00:00Z"), ChartTimeUnit.Month))
        // By the clock the chart is read by, and in the theme's language.
        val turkish = TimeWords(istanbul, PantrixStrings.Turkish, format = null)
        assertEquals("17:05", turkish.mark(moment, ChartTimeUnit.Hour))
        assertEquals("14 Eki", turkish.mark(at("2026-10-13T21:00:00Z"), ChartTimeUnit.Hour))
        assertEquals("14 Eki", turkish.mark(at("2026-10-13T22:00:00Z"), ChartTimeUnit.Day))
        // As the caller writes it, where the caller does, told the moment and the unit.
        val own = TimeWords(utc, PantrixStrings.English) { at, unit -> "${at.epochSeconds % 60} $unit" }
        assertEquals("9 Hour", own.mark(moment, ChartTimeUnit.Hour))
        assertEquals("9 Day", own.place(moment, ChartTimeUnit.Day))
    }

    /**
     * A place is written in full, down to the finest unit the chart's places are told apart by: seconds, minutes,
     * days, months or years.
     */
    @Test
    fun a_place_is_written_in_full_down_to_what_tells_the_places_apart() {
        val english = TimeWords(utc, PantrixStrings.English, format = null)
        val moment = at("2026-10-13T14:05:09Z")
        val written = ChartTimeUnit.entries.map { english.place(moment, it) }
        val full = listOf("Oct 13, 2026 14:05:09", "Oct 13, 2026 14:05", "Oct 13, 2026 14:05")
        assertEquals(full + listOf("Oct 13, 2026", "Oct 2026", "2026"), written)
        val turkish = TimeWords(istanbul, PantrixStrings.Turkish, format = null)
        assertEquals("13 Eki 2026 17:05", turkish.place(moment, ChartTimeUnit.Minute))

        fun unit(vararg moments: String): ChartTimeUnit = english.unitOf(moments.map(::at))
        assertEquals(ChartTimeUnit.Second, unit("2026-10-13T00:00:00Z", "2026-10-14T00:00:01Z"))
        assertEquals(ChartTimeUnit.Minute, unit("2026-10-13T00:00:00Z", "2026-10-14T00:01:00Z"))
        assertEquals(ChartTimeUnit.Minute, unit("2026-10-13T00:00:00Z", "2026-10-14T05:00:00Z"))
        assertEquals(ChartTimeUnit.Day, unit("2026-10-01T00:00:00Z", "2026-10-14T00:00:00Z"))
        assertEquals(ChartTimeUnit.Month, unit("2026-01-01T00:00:00Z", "2026-10-01T00:00:00Z"))
        assertEquals(ChartTimeUnit.Year, unit("2026-01-01T00:00:00Z", "2027-01-01T00:00:00Z"))
        assertEquals(ChartTimeUnit.Year, english.unitOf(emptyList()))
        // Midnights of UTC are no midnights of a clock three hours ahead.
        assertEquals(ChartTimeUnit.Minute, turkish.unitOf(listOf(at("2026-10-13T00:00:00Z"))))
        assertEquals(ChartTimeUnit.Day, turkish.unitOf(listOf(at("2026-10-13T21:00:00Z"))))
    }

    /**
     * An axis is marked by the finest step whose marks fit, each written by that step's unit; a stretch with no
     * time in it has the one mark, written as a place is; and where no step's marks fit there are none.
     */
    @Test
    fun an_axis_is_marked_by_the_finest_step_that_fits() {
        val english = TimeWords(utc, PantrixStrings.English, format = null)
        val from = at("2026-10-13T00:00:00Z")
        val to = at("2026-10-14T00:00:00Z")
        val tried = ArrayList<Int>()
        val three = english.marksOf(from, to, ChartTimeUnit.Minute) { marks ->
            tried += marks.size
            marks.size <= 3
        }
        assertEquals(listOf("Oct 13", "12:00", "Oct 14"), three.map { it.text })
        assertEquals(listOf(from, at("2026-10-13T12:00:00Z"), to), three.map { it.moment })
        // Half hours, hours, three hours and six were tried before twelve, and nothing finer or coarser.
        assertEquals(listOf(49, 25, 9, 5, 3), tried)
        val five = english.marksOf(from, to, ChartTimeUnit.Minute) { it.size <= 5 }
        assertEquals(listOf("Oct 13", "06:00", "12:00", "18:00", "Oct 14"), five.map { it.text })
        assertEquals(emptyList(), english.marksOf(from, to, ChartTimeUnit.Minute) { false })
        assertEquals(listOf(TimeMark(from, "Oct 13, 2026")), english.marksOf(from, from, ChartTimeUnit.Day) { false })
        assertEquals(listOf(TimeMark(from, "2026")), english.marksOf(from, from - 5, ChartTimeUnit.Year) { true })
        // Ten years by their Januaries: each written as its year.
        val decade = at("2016-03-01T00:00:00Z") to at("2026-03-01T00:00:00Z")
        val years = english.marksOf(decade.first, decade.second, ChartTimeUnit.Day) { it.size <= 12 }
        assertEquals((2017..2026).map { it.toString() }, years.map { it.text })
    }
}
