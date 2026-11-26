package com.pantrixui.android.components.chart.cartesian

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartFill
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartMissing
import com.pantrixui.android.components.chart.common.ChartPaint
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.Swatch
import com.pantrixui.android.components.chart.common.dashOf
import com.pantrixui.android.components.chart.common.markerOf
import com.pantrixui.android.components.chart.common.patternOf

/**
 * Whether the series is drawn as bars: a chart that has any gives each place a band of its width, and each series
 * of bars a bar of the band.
 */
internal val ChartSeries.hasBars: Boolean
    get() = when (this) {
        is LineSeries<*> -> false
        is BarSeries<*>, is WaterfallSeries<*>, is CandlestickSeries<*> -> true
        is RangeSeries<*> -> kind == RangeKind.Bar
    }

/**
 * Whether what the series draws stands on nought, so that its axis takes nought in where it says nothing else: the
 * length of a bar and the height of a filled area are read as amounts. A range stands on its own lower values, and
 * a candle on its own opening.
 */
internal val ChartSeries.standsOnNought: Boolean
    get() = when (this) {
        is LineSeries<*> -> fill != ChartFill.None
        is BarSeries<*>, is WaterfallSeries<*> -> true
        is RangeSeries<*>, is CandlestickSeries<*> -> false
    }

/** Whether the series' bars stand behind those of the others, as wide as all of them: drawn first, read last. */
internal val ChartSeries.standsBehind: Boolean
    get() = this is BarSeries<*> && behind

/** Whether the series' marks start where its rows say: at the lower value of a range, at the opening of a candle. */
internal val ChartSeries.startsWhereItsRowsSay: Boolean
    get() = when (this) {
        is RangeSeries<*>, is CandlestickSeries<*> -> true
        is LineSeries<*>, is BarSeries<*>, is WaterfallSeries<*> -> false
    }

/** Whether a row of the series with no value is taken to have nought. */
internal val ChartSeries.takesNoneForNought: Boolean
    get() = this is LineSeries<*> && missing == ChartMissing.Zero

/**
 * The sample of the run's series in the legend and in the tooltip of a chart drawn as [look] says: a run of its line,
 * or a patch of its fill, with its dashes, its mark and its texture.
 */
internal fun SeriesRun.swatchIn(look: ChartLook): Swatch = when (val series = series) {
    is LineSeries<*> -> {
        Swatch(series.fill != ChartFill.None, dashIn(look), markerIn(look), pattern = patternIn(look))
    }

    is BarSeries<*>, is RangeSeries<*>, is WaterfallSeries<*>, is CandlestickSeries<*> -> {
        Swatch(patch = true, pattern = patternIn(look))
    }
}

/**
 * The texture of the run's fills: its series' own, and where it names none, its turn by its place where the chart
 * draws patterns. A waterfall and candles name none, and have none of their own: what tells their ways apart is
 * [fallingPattern].
 */
internal fun SeriesRun.patternIn(look: ChartLook): ChartPattern {
    val own = when (val series = series) {
        is LineSeries<*> -> series.pattern
        is BarSeries<*> -> series.pattern
        is RangeSeries<*> -> series.pattern
        is WaterfallSeries<*>, is CandlestickSeries<*> -> ChartPattern.None
    }
    return patternOf(place, own, look.patterns)
}

/** The dashes of the run's line: its series' own, and where it names none, its turn where the chart draws patterns. */
internal fun SeriesRun.dashIn(look: ChartLook): ChartDash {
    val own = when (val series = series) {
        is LineSeries<*> -> series.dash
        is RangeSeries<*> -> series.dash
        else -> ChartDash.Solid
    }
    return dashOf(place, own, look.patterns)
}

/** The mark on the points of the run's line: its series' own, and its turn where that is none and patterns are on. */
internal fun SeriesRun.markerIn(look: ChartLook): ChartMarker {
    val own = when (val series = series) {
        is LineSeries<*> -> series.marker
        is RangeSeries<*> -> series.marker
        else -> ChartMarker.None
    }
    return markerOf(place, own, look.patterns)
}

/**
 * The texture of a step of a waterfall that takes away and of a candle that closes under its opening, where the
 * chart draws patterns: so that what goes down is told from what goes up by more than its colour.
 */
internal fun fallingPattern(look: ChartLook): ChartPattern = patternOf(1, null, look.patterns)

/**
 * The texture the mark of the value at the place [index] is cut with, in a chart drawn as [look] says: the way down's
 * where the value goes down, and otherwise its series'.
 */
internal fun RunLevels.patternAt(
    index: Int,
    look: ChartLook
): ChartPattern = if (falls(index)) fallingPattern(look) else run.patternIn(look)

/** Whether the value of [levels] at the place [index] goes down: a step that takes away, a candle that falls. */
internal fun RunLevels.falls(index: Int): Boolean {
    val to = to.getOrNull(index)
    val from = from.getOrNull(index)
    val goes = run.highs != null || run.tallies?.getOrNull(index) == Tally.Step
    return goes && to != null && from != null && to < from
}

/**
 * The colour the value of [levels] at the place [index] is drawn in: its series', and for a step of a waterfall
 * and for a candle the colour of the way it goes, up or down. A candle that closes where it opened goes neither
 * way, and is drawn in its series' colour. A candle that has a colour of its own is drawn in that.
 */
internal fun ChartPaint.at(
    levels: RunLevels,
    index: Int
): Color {
    val run = levels.run
    val to = levels.to.getOrNull(index)
    val from = levels.from.getOrNull(index)
    val own = of(run.place, run.series.color)
    val step = run.tallies?.getOrNull(index) == Tally.Step
    val mine = run.colors?.getOrNull(index) ?: Color.Unspecified
    return when {
        mine.isSpecified -> mine
        to == null || from == null -> own
        run.highs != null && to != from -> if (to > from) rising else falling
        step -> if (to >= from) rising else falling
        else -> own
    }
}
