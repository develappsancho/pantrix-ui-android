package com.pantrixui.android.foundation.date

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertSame
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/** A screen's clock: the day and the time it shows, and where a screen reads it. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PantrixClockTest {
    /** A clock that shows what it is set to. */
    private class SetClock(
        var now: Instant
    ) : Clock {
        override fun now(): Instant = now
    }

    private val istanbul: (Instant) -> Duration = { 3.hours }

    private val newYork: (Instant) -> Duration = { (-4).hours }

    /** A clock shows the day and the time at its own offset from UTC. */
    @Test
    fun a_clock_shows_the_day_and_the_time_of_its_offset() {
        val moment = SetClock(Instant.parse("2026-10-23T21:30:15Z"))
        val inIstanbul = PantrixClock(moment, istanbul)
        assertEquals(PantrixDate(2026, 10, 24), inIstanbul.today())
        assertEquals(PantrixTime(0, 30, 15), inIstanbul.time())
        val inNewYork = PantrixClock(moment, newYork)
        assertEquals(PantrixDate(2026, 10, 23), inNewYork.today())
        assertEquals(PantrixTime(17, 30, 15), inNewYork.time())
    }

    /** The offset is the one at the moment the clock shows: summer time ends between two readings. */
    @Test
    fun a_clock_reads_its_offset_at_the_moment_it_shows() {
        val moment = SetClock(Instant.parse("2026-10-25T00:30:00Z"))
        val inLondon = PantrixClock(moment) { if (it < SUMMER_ENDS_IN_LONDON) 1.hours else Duration.ZERO }
        assertEquals(PantrixTime(1, 30), inLondon.time())
        moment.now = Instant.parse("2026-10-25T01:30:00Z")
        assertEquals(PantrixTime(1, 30), inLondon.time(), "the clocks went back an hour")
    }

    /** Two clocks are the same when they read the same moments at the same offsets. */
    @Test
    fun clocks_of_the_same_moments_and_offsets_are_equal() {
        val moment = SetClock(Instant.parse("2026-10-23T21:30:15Z"))
        assertEquals(PantrixClock(moment, istanbul), PantrixClock(moment, istanbul))
        assertEquals(PantrixClock(moment, istanbul).hashCode(), PantrixClock(moment, istanbul).hashCode())
        assertNotEquals(PantrixClock(moment, istanbul), PantrixClock(Clock.System, istanbul))
        assertNotEquals(PantrixClock(moment, istanbul), PantrixClock(moment) { 2.hours })
    }

    /** A screen given no clock reads the device's. */
    @Test
    fun a_screen_given_no_clock_reads_the_device_s() = runComposeUiTest {
        var read: PantrixClock? = null
        setContent { read = LocalPantrixClock.current }
        waitForIdle()
        assertSame(PantrixClock.System, read)
        assertSame(Clock.System, PantrixClock.System.clock)
    }

    /**
     * Today on a screen is the day the screen's clock shows, and it turns at that clock's midnight. The clock is
     * New York's, of a day in March: no device that runs the test shows the same.
     */
    @Test
    fun today_is_the_day_the_screen_s_clock_shows() = runComposeUiTest {
        val moment = SetClock(Instant.parse("2026-03-14T03:59:00Z"))
        val clock = PantrixClock(moment, newYork)
        var shown: PantrixDate? = null
        setContent {
            CompositionLocalProvider(LocalPantrixClock provides clock) { shown = rememberToday() }
        }
        waitForIdle()
        assertEquals(PantrixDate(2026, 3, 13), shown)
        moment.now = Instant.parse("2026-03-14T04:00:00Z")
        // A second past the minute: the test's clock runs what is due before the end of a step, and not at its end.
        mainClock.advanceTimeBy(61_000)
        assertEquals(PantrixDate(2026, 3, 14), shown, "midnight in New York")
    }

    /** A screen given another clock shows that clock's day, though the moment is the same. */
    @Test
    fun today_follows_the_clock_the_screen_is_given() = runComposeUiTest {
        val moment = SetClock(Instant.parse("2026-03-14T02:00:00Z"))
        var clock by mutableStateOf(PantrixClock(moment, istanbul))
        var shown: PantrixDate? = null
        setContent {
            CompositionLocalProvider(LocalPantrixClock provides clock) { shown = rememberToday() }
        }
        waitForIdle()
        assertEquals(PantrixDate(2026, 3, 14), shown)
        clock = PantrixClock(moment, newYork)
        waitForIdle()
        assertEquals(PantrixDate(2026, 3, 13), shown, "evening in New York")
    }

    private companion object {
        /** Summer time ends in London at one in the morning, UTC, on the last Sunday of October. */
        val SUMMER_ENDS_IN_LONDON = Instant.parse("2026-10-25T01:00:00Z")
    }
}
