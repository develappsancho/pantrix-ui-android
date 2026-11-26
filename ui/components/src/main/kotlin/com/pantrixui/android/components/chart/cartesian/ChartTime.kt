package com.pantrixui.android.components.chart.cartesian

import androidx.compose.runtime.Immutable
import kotlin.time.Duration
import kotlin.time.Instant

/** What a chart's axis of time counts in, where it writes a moment: from the finest to the coarsest. */
public enum class ChartTimeUnit {
    /** Seconds, the finest unit the axis counts in. */
    Second,

    /** Minutes. */
    Minute,

    /** Hours. */
    Hour,

    /** Days. */
    Day,

    /** Months. */
    Month,

    /** Years, the coarsest unit the axis counts in. */
    Year
}

/**
 * How a chart whose places are moments writes them, and by which clock: what its axis of places is given as its
 * `time`.
 *
 * A chart's places are moments where every one of them is a `kotlin.time.Instant`. Such a chart sets its places
 * out where their moments are, in the order of time, whatever the order of its rows: two days apart are twice as
 * far from each other as one, and a day with no row is a gap. Its axis is marked at round moments, each hour, each
 * day, each month, as many as have room, and each mark is written by what it counts in.
 *
 * ```
 * PantrixLineChart(
 *     data = readings,
 *     x = { it.at },
 *     series = listOf(ChartValue("temperature", "Temperature") { it.degrees }),
 *     xAxis = ChartAxis(time = ChartTime(offset = { Duration.ZERO }))
 * )
 * ```
 *
 * Nothing needs to be given: left out, moments are written in the theme's language and read by the screen's clock
 * (`LocalPantrixClock`), the device's unless a test or a preview gives another.
 *
 * A market is open on some days and not on others, and a chart of its prices has gaps where it is closed. Places that
 * are [gapless] stand at even steps instead, one after another in the order of time as names would, and the axis is
 * marked at the first place of each round stretch of time, each day, each week, each month, as many as have room.
 *
 * @property format How a moment is written, given the moment and what it is written to: a mark of the axis to the
 *   unit its marks are apart by, and a place, in the tooltip and to a screen reader, to the finest unit the chart's
 *   places are told apart by. Left out, a mark is written short, an hour as `14:00`, a day as `Oct 13`, a month by
 *   its name and a January by its year, and a place in full, `Oct 13, 2026 14:00`, all in the theme's language. An
 *   axis' `label` is asked before this for how a place is written.
 * @property offset How far the clock the chart is read by is ahead of UTC at a moment: what says which day a
 *   moment belongs to, and where a day starts. Left out, it is the screen's clock (`LocalPantrixClock`), the
 *   device's unless a test or a preview gives another. For rows that are days of UTC it is `{ Duration.ZERO }`; an
 *   app that has a library of time zones asks it for the zone it shows.
 * @property gapless Whether the places stand at even steps, with no gap for the time between two of them where the
 *   rows have none: the days a market is closed. A mark of the chart at a moment between two places stands between
 *   them, as far from each as it is in time; one before the first place or after the last is not drawn.
 */
@Immutable
public class ChartTime(
    public val format: ((Instant, ChartTimeUnit) -> String)? = null,
    public val offset: ((Instant) -> Duration)? = null,
    public val gapless: Boolean = false
) {
    /** Everything a way of writing moments is: two that agree in all of it are one. */
    private val all: List<Any?> get() = listOf(format, offset, gapless)

    override fun equals(other: Any?): Boolean = this === other || (other is ChartTime && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String =
        "ChartTime(format=${format != null}, offset=${offset != null}, gapless=$gapless)"
}
