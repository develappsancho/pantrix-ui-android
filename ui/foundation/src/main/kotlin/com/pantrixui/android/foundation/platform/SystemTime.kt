package com.pantrixui.android.foundation.platform

import java.util.TimeZone
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

/**
 * How far the device's clock is ahead of UTC at [moment]: three hours in Istanbul, and less than nought west of
 * Greenwich. It is asked for a moment, since it changes where clocks are put forward for the summer: the device's
 * time zone at that moment.
 *
 * What a day and a time of day are worked out with: a moment and this give the day and the hour the device's own
 * clock shows. It is the offset of `PantrixClock.System`, the clock a screen is read by unless a test or a preview
 * gives another.
 */
public fun systemUtcOffset(moment: Instant): Duration =
    TimeZone.getDefault().getOffset(moment.toEpochMilliseconds()).milliseconds
