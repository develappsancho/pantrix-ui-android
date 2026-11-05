package com.pantrixui.android.foundation.platform

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/** How far the device's clock is from UTC, on whatever device the tests run. */
class SystemTimeTest {
    /**
     * No clock on earth is more than fourteen hours ahead of UTC or twelve behind it, and every one is a whole
     * number of seconds from it; asked twice for one moment, the device says the same.
     */
    @Test
    fun the_device_s_clock_is_within_a_day_of_utc() {
        val moments = listOf(0L, 1_000_000_000_000L, 1_790_000_000_000L, -86_400_000L)
        moments.map(Instant::fromEpochMilliseconds).forEach { moment ->
            val offset = systemUtcOffset(moment)
            assertTrue(offset >= (-12).hours && offset <= 14.hours, "at $moment the clock is $offset from UTC")
            assertEquals(0L, offset.inWholeMilliseconds % 1000, "a whole number of seconds: $offset")
            assertEquals(offset, systemUtcOffset(moment))
        }
    }
}
