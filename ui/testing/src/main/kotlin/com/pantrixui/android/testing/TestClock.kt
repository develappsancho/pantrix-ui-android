package com.pantrixui.android.testing

import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * A clock of the test's own: it shows the moment the test sets, and moves only when the test moves it.
 * [PantrixTestTheme] gives it to the screen as the screen's clock, at the offset from UTC that [utcOffset] gives: the
 * screen reads its today, the hour a time picker opens at and a chart's moments by it.
 *
 * It is the time the screen reads, and not the frames of the test: a screen that waits until midnight waits on the
 * test's own clock as well, `mainClock.advanceTimeBy(…)`. On Robolectric that clock runs what is due before the end of
 * its step and not at its end, so a test that waits for midnight moves it a moment past.
 *
 * ```
 * val clock = TestClock(Instant.parse("2026-10-17T21:59:00Z")) { 3.hours }
 * setContent { PantrixTestTheme(clock = clock) { BookingScreen() } }
 * clock.advanceBy(1.minutes)
 * mainClock.advanceTimeBy(61_000)
 * ```
 *
 * @param now the moment the clock shows at first.
 * @property utcOffset how far the clock is ahead of UTC at a moment: three hours in Istanbul, less than nought west of
 *   Greenwich; by default none, the clock of UTC.
 */
public class TestClock(
    now: Instant,
    public val utcOffset: (Instant) -> Duration = { Duration.ZERO }
) : Clock {
    /** The moment the clock shows, which the test may set. */
    public var now: Instant = now

    override fun now(): Instant = now

    /** Moves the clock on by [duration], or back where [duration] is less than nought. */
    public fun advanceBy(duration: Duration) {
        now += duration
    }
}
