package com.pantrixui.android.components.date.elasticdatepicker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.pantrixui.android.foundation.date.PantrixTimePoint
import com.pantrixui.android.foundation.date.PantrixTimePoint.Now
import com.pantrixui.android.foundation.date.PantrixTimePoint.Relative
import com.pantrixui.android.foundation.date.PantrixTimeRange
import com.pantrixui.android.foundation.date.PantrixTimeUnit
import com.pantrixui.android.foundation.l10n.PantrixStrings
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * A range an elastic date picker's quick menu offers by its name: "Today", "This week". A range the picker shows that
 * is one of these is called by the name too.
 *
 * @property label The range's name, in the reader's language.
 * @property range The range.
 */
@Immutable
public class PantrixQuickRange(
    public val label: String,
    public val range: PantrixTimeRange
) {
    override fun equals(other: Any?): Boolean =
        other is PantrixQuickRange && label == other.label && range == other.range

    override fun hashCode(): Int = label.hashCode() * HASH_STEP + range.hashCode()

    override fun toString(): String = "PantrixQuickRange($label, $range)"

    /** The ranges Elastic UI offers by name. */
    public companion object {
        /**
         * Elastic UI's eight, named in [strings]' language: today, this week, this month and this year, from the start
         * of each to its end; yesterday; and the week, the month and the year to now.
         */
        public fun commonlyUsed(strings: PantrixStrings): List<PantrixQuickRange> = listOf(
            PantrixQuickRange(strings.today, whole(PantrixTimeUnit.Days)),
            PantrixQuickRange(strings.thisWeek, whole(PantrixTimeUnit.Weeks)),
            PantrixQuickRange(strings.thisMonth, whole(PantrixTimeUnit.Months)),
            PantrixQuickRange(strings.thisYear, whole(PantrixTimeUnit.Years)),
            PantrixQuickRange(strings.yesterday, Relative(-1, PantrixTimeUnit.Days, PantrixTimeUnit.Days).both()),
            PantrixQuickRange(strings.weekToDate, PantrixTimeRange(startOf(PantrixTimeUnit.Weeks), Now)),
            PantrixQuickRange(strings.monthToDate, PantrixTimeRange(startOf(PantrixTimeUnit.Months), Now)),
            PantrixQuickRange(strings.yearToDate, PantrixTimeRange(startOf(PantrixTimeUnit.Years), Now))
        )
    }
}

/**
 * The ranges a reader chose lately, the latest first, as many as [max]: what an elastic date picker given these lists
 * under its quick menu's "Recently used", and records each range the reader applies in. A range the app sets is not
 * recorded. [rememberRecentRanges] keeps one across a configuration change.
 *
 * @param initial the ranges it starts with, the latest first.
 */
@Stable
public class PantrixRecentRanges(
    initial: List<PantrixTimeRange> = emptyList(),
    public val max: Int = DEFAULT_MAX
) {
    init {
        require(max > 0) { "Recently used ranges are one at the least: $max" }
    }

    /** The ranges, the latest first. */
    public var ranges: List<PantrixTimeRange> by mutableStateOf(initial.distinct().take(max))
        private set

    /** Puts [range] first, and drops it where it was before and the oldest past [max]. */
    public fun record(range: PantrixTimeRange) {
        ranges = (listOf(range) + ranges.filter { it != range }).take(max)
    }

    /** Forgets every range. */
    public fun clear() {
        ranges = emptyList()
    }

    /** How ranges are saved: as date math, a moment in UTC. */
    internal companion object {
        val Saver = listSaver<PantrixRecentRanges, Any>(
            save = { recent -> listOf<Any>(recent.max) + recent.ranges.flatMap { it.toDateMath(UTC).toList() } },
            restore = { saved ->
                val points = saved.drop(1).map { PantrixTimePoint.parseDateMath(it as String) }
                val ranges = points.chunked(2).mapNotNull { (start, end) ->
                    if (start != null && end != null) PantrixTimeRange(start, end) else null
                }
                PantrixRecentRanges(ranges, saved[0] as Int)
            }
        )
    }
}

/** Ranges recently used, kept across a configuration change: as many as [max], the latest first. */
@Composable
public fun rememberRecentRanges(max: Int = DEFAULT_MAX): PantrixRecentRanges =
    rememberSaveable(max, saver = PantrixRecentRanges.Saver) { PantrixRecentRanges(max = max) }

/** The whole of the [unit] now is in: from its start to its end. */
private fun whole(unit: PantrixTimeUnit): PantrixTimeRange = startOf(unit).both()

private fun startOf(unit: PantrixTimeUnit): PantrixTimePoint = Relative(0, unit, unit)

/** A range from this point to itself: a rounded point's whole unit. */
private fun PantrixTimePoint.both(): PantrixTimeRange = PantrixTimeRange(this, this)

private val UTC: (Instant) -> Duration = { Duration.ZERO }

/** Elastic UI's advice: about ten. */
private const val DEFAULT_MAX = 10
private const val HASH_STEP = 31
