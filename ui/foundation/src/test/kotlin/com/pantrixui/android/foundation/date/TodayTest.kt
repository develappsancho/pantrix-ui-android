package com.pantrixui.android.foundation.date

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

/** Today as a screen that stays open has it: the day its clock shows, which turns at that clock's midnight. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TodayTest {
    /** A clock that shows what it is set to. */
    private class SetClock(
        var now: Instant
    ) : Clock {
        override fun now(): Instant = now
    }

    private val istanbul: (Instant) -> Duration = { 3.hours }

    /** The wait is until midnight of the clock's own time, a second at the least. */
    @Test
    fun the_wait_is_until_the_clock_s_midnight() {
        val clock = SetClock(Instant.parse("2026-10-17T20:59:59Z"))
        assertEquals(1.seconds, clock.untilTomorrow(istanbul), "a second before midnight in Istanbul")
        assertEquals(3.hours + 1.seconds, clock.untilTomorrow { 0.hours })
        clock.now = Instant.parse("2026-10-17T21:00:00Z")
        assertEquals(24.hours, clock.untilTomorrow(istanbul), "midnight itself waits for the next one")
        clock.now = Instant.parse("2026-10-17T20:59:59.600Z")
        assertEquals(1.seconds, clock.untilTomorrow(istanbul), "never less than a second")
        clock.now = Instant.parse("1969-12-31T23:00:00Z")
        assertEquals(1.hours, clock.untilTomorrow { 0.hours }, "before 1970 too")
    }

    /** What reads today is drawn again when the clock passes midnight, and shows the new day. */
    @Test
    fun today_turns_at_midnight() = runComposeUiTest {
        val clock = SetClock(Instant.parse("2026-10-17T20:59:00Z"))
        var shown: PantrixDate? = null
        setContent { shown = rememberToday(clock, istanbul) }
        waitForIdle()
        assertEquals(PantrixDate(2026, 10, 17), shown)
        clock.now = Instant.parse("2026-10-17T20:59:30Z")
        mainClock.advanceTimeBy(30_000)
        assertEquals(PantrixDate(2026, 10, 17), shown, "not yet midnight")
        // The device slept through the day: it wakes a second before the next midnight.
        clock.now = Instant.parse("2026-10-18T20:59:59Z")
        mainClock.advanceTimeBy(31_000)
        assertEquals(PantrixDate(2026, 10, 18), shown)
        clock.now = Instant.parse("2026-10-18T21:00:00Z")
        mainClock.advanceTimeBy(1_000)
        assertEquals(PantrixDate(2026, 10, 19), shown, "and every midnight after it")
    }

    @Test
    fun today_is_the_day_the_device_s_clock_shows() {
        val before = PantrixDate.today()
        val now = PantrixDate.of(Clock.System.now())
        val after = PantrixDate.today()
        // Midnight may pass between the three.
        assertEquals(true, now >= before && now <= after, "$before, $now, $after")
    }
}
