package com.pantrixui.android.components.chart.scatter

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartMark
import com.pantrixui.android.components.chart.cartesian.ChartReferenceBand
import com.pantrixui.android.components.chart.cartesian.ChartReferenceLine
import com.pantrixui.android.components.chart.cartesian.Extent
import com.pantrixui.android.components.chart.cartesian.PlotLines
import com.pantrixui.android.components.chart.cartesian.ValueScale
import com.pantrixui.android.components.chart.cartesian.windowed
import com.pantrixui.android.components.chart.cartesian.written
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartWindow
import com.pantrixui.android.components.chart.common.LegendEntry
import com.pantrixui.android.components.chart.common.Swatch
import com.pantrixui.android.components.chart.common.ValuesInMotion
import com.pantrixui.android.components.chart.common.WHOLE
import com.pantrixui.android.components.chart.common.patternOf
import com.pantrixui.android.foundation.l10n.PantrixStrings

/**
 * How a scatter chart writes what it shows: each of a point's values as the axis it is read by says, or in the
 * theme's language, and what each of them is called.
 *
 * @property xName What the values along the chart are called: their axis' title, or the letter they go by.
 * @property yName The same of the values up it.
 * @property sizeName The same of the points' sizes.
 */
@Immutable
internal class ScatterReading(
    private val axes: ScatterAxesGiven,
    private val tooltip: ((Double) -> String)?,
    private val strings: PantrixStrings
) {
    val xName: String = axes.x?.title ?: "x"
    val yName: String = axes.y?.title ?: "y"
    val sizeName: String = axes.size?.title ?: "z"

    /** A value along the chart as it is written in the tooltip and to a screen reader. */
    fun x(value: Double): String = axes.x?.format?.invoke(value) ?: strings.decimal(value)

    /** A value up the chart as it is written there: as the tooltip says, or else as its axis. */
    fun y(value: Double): String = tooltip?.invoke(value) ?: axes.y?.format?.invoke(value) ?: strings.decimal(value)

    /** A size as it is written there. */
    fun size(value: Double): String = axes.size?.format?.invoke(value) ?: strings.decimal(value)

    /** A value as it is written beside the axis along the chart: short where the axis is of large numbers. */
    fun markX(
        scale: ValueScale,
        value: Double
    ): String = axes.x?.format?.invoke(value) ?: scale.written(value, strings)

    /** The same beside the axis up the chart. */
    fun markY(
        scale: ValueScale,
        value: Double
    ): String = axes.y?.format?.invoke(value) ?: scale.written(value, strings)
}

/**
 * A scatter chart's axes, as its caller gave them: null for one that is not drawn.
 *
 * @property x The axis along the chart.
 * @property y The axis up it.
 * @property size What the points' sizes are called, how they are written and what the largest stands for.
 */
@Immutable
internal data class ScatterAxesGiven(
    val x: ChartAxis?,
    val y: ChartAxis?,
    val size: ChartAxis?
) {
    /** Which of the plot's lines are drawn: both grids and a line under the plot, unless the axes say otherwise. */
    val lines: PlotLines
        get() = PlotLines(
            valueGrid = y != null && y.grid ?: true,
            placeGrid = x != null && x.grid ?: true,
            placeLine = x != null && x.line ?: true,
            valueLine = y != null && y.line ?: false
        )

    /** What is written around the plot. */
    val words: ScatterWords
        get() = ScatterWords(
            xLabels = x?.labels ?: false,
            yLabels = y?.labels ?: false,
            xTitle = x?.title,
            yTitle = y?.title,
            xMarks = x?.ticks ?: 0,
            yMarks = y?.ticks ?: 0
        )
}

/**
 * What a scatter chart is drawn from, once its series are read and its words are known.
 *
 * @property model The series, by their keys.
 * @property shown The series that are drawn: all but those the legend has taken out.
 * @property reading How its values are written.
 * @property look The style, the colours and the tag.
 * @property sizes How large its points are drawn.
 * @property marks The lines and the bands drawn besides the series.
 */
@Stable
internal class ScatterParts(
    val model: ScatterModel,
    val shown: List<ScatterRun>,
    val reading: ScatterReading,
    val look: ChartLook,
    val sizes: DotSizes,
    val marks: List<ChartMark> = emptyList()
) {
    /**
     * The points a screen reader is given a stop for, in the order it goes through them: series by series, each
     * along the chart. None for a chart of more points than [MOST_TOLD]: that many stops are no way to read one.
     */
    val told: List<ScatterAt> = shown.flatMap { run -> run.along.map { ScatterAt(run, it) } }
        .takeIf { it.size <= MOST_TOLD }.orEmpty()

    private var placedIn: ScatterGeometry? = null
    private var placed: List<DrawnDot> = emptyList()

    /** The colour of [run]: its own, or the chart colour of its place among the series. */
    fun colorOf(run: ScatterRun): Color = look.paint.of(run.place, run.series.color)

    /** The point of the series that are drawn which [selection] points at, or null where it points at none. */
    fun find(selection: ChartSelection?): ScatterAt? = shown.at(selection)

    /** The point [at] as it stands in [geometry]. */
    fun place(
        at: ScatterAt,
        geometry: ScatterGeometry
    ): DrawnDot = DrawnDot(at, geometry.at(at.dot.x, at.dot.y), sizes.across(at.run.sized, at.dot.size) / 2f)

    /**
     * The points that are drawn, as they stand in [geometry], the largest first: a small bubble lies on a large one
     * and not under it. Kept for the geometry they were worked out for.
     */
    fun dotsIn(geometry: ScatterGeometry): List<DrawnDot> {
        if (placedIn !== geometry) {
            val every = shown.flatMap { run -> run.dots.map { place(ScatterAt(run, it), geometry) } }
            placed = every.sortedByDescending { it.radius }
            placedIn = geometry
        }
        return placed
    }

    /**
     * The point [at] as it is handed to a press: its series' key and name, its place among its series' rows for
     * its `x`, what it is called for its label, and its value up the chart.
     */
    fun point(at: ScatterAt): ChartPoint = row(at, at.run.series.name, at.dot.y, reading.y(at.dot.y))

    /**
     * The rows of the tooltip of the point [at]: its value along the chart, its value up it, and its size where it
     * has one, each under what it is called.
     */
    fun rows(at: ScatterAt): List<ChartPoint> = listOfNotNull(
        row(at, reading.xName, at.dot.x, reading.x(at.dot.x)),
        row(at, reading.yName, at.dot.y, reading.y(at.dot.y)),
        at.dot.size?.let { row(at, reading.sizeName, it, reading.size(it)) }
    )

    private fun row(
        at: ScatterAt,
        name: String,
        value: Double,
        text: String
    ): ChartPoint = ChartPoint(
        series = at.run.series.key,
        name = name,
        x = at.dot.index,
        label = at.dot.label ?: at.run.series.name,
        value = value,
        text = text,
        color = colorOf(at.run)
    )

    /**
     * The heading of the tooltip of the point [at]: what the point is called, with its series' name after it where
     * the chart has more series than one, and the series' name alone for a point that is called nothing.
     */
    fun heading(at: ScatterAt): String {
        val series = at.run.series.name
        val own = at.dot.label
        return if (own == null || model.runs.size <= 1) own ?: series else "$own$BETWEEN$series"
    }

    /** What the point [at] is to a screen reader: its series, what it is called, and each of its values by name. */
    fun said(at: ScatterAt): String {
        val whose = listOfNotNull(at.run.series.name, at.dot.label).joinToString(", ")
        return "$whose: " + rows(at).joinToString(", ") { "${it.name} ${it.text}" }
    }

    /** The legend's entries: every series with its mark in its colour, and faint where it is taken out. */
    fun entries(hidden: Set<String>): List<LegendEntry> = model.runs.map { run ->
        val swatch = run.swatchIn(look.patterns)
        LegendEntry(run.series.key, run.series.name, colorOf(run), swatch, shown = run.series.key !in hidden)
    }
}

/**
 * The points that are drawn, as they stand in [geometry] at this moment, the largest first: with the values that
 * are on their way where they are changing, and as much of their size as the chart has come in.
 */
internal fun ScatterParts.dotsNow(
    geometry: ScatterGeometry,
    moving: ValuesInMotion
): List<DrawnDot> {
    val shown = moving.shown.value
    return this.shown.flatMap { run ->
        val key = run.series.key
        val xs = moving.valuesOf("$key$ALONG", run.dots.map { it.x })
        val ys = moving.valuesOf("$key$UP", run.dots.map { it.y })
        val large = moving.valuesOf("$key$LARGE", run.dots.map { it.size })
        run.dots.mapIndexed { place, dot ->
            val across = sizes.across(run.sized, large[place]) * shown
            DrawnDot(ScatterAt(run, dot), geometry.at(xs[place] ?: dot.x, ys[place] ?: dot.y), across / 2f)
        }
    }.sortedByDescending { it.radius }
}

/** These series' values as they are kept while they are on their way: each series' three runs of them. */
internal fun List<ScatterRun>.values(): Map<String, List<Double?>> = flatMap { run ->
    val key = run.series.key
    listOf(
        "$key$ALONG" to run.dots.map { it.x },
        "$key$UP" to run.dots.map { it.y },
        "$key$LARGE" to run.dots.map { it.size }
    )
}.toMap()

/**
 * What these series' points are told apart by, to what keeps their values on their way: a series' points go from
 * where they were to where they are while the series has as many of them as it had.
 */
internal fun List<ScatterRun>.places(): List<Any> = map { it.series.key to it.dots.size }

/** What a series' values are kept under while they are on their way, after its key. */
private const val ALONG = "/x"
private const val UP = "/y"
private const val LARGE = "/size"

/**
 * The sample of a scatter series in the legend and in the tooltip, where the chart draws [patterns] or not: its mark,
 * with no line through it, and a bubble's texture.
 */
internal fun ScatterRun.swatchIn(patterns: Boolean): Swatch =
    Swatch(patch = false, marker = shapeIn(patterns), line = false, pattern = patternIn(patterns))

/**
 * The mark the points of this series are drawn as: a bubble is a circle, and so is a point that names no mark or
 * none; where the chart draws [patterns], a point that names none is the mark of its turn by its place.
 */
internal fun ScatterRun.shapeIn(patterns: Boolean): ChartMarker {
    val own = series.marker?.takeUnless { it == ChartMarker.None }
    return when {
        sized -> ChartMarker.Circle
        own != null -> own
        patterns -> SHAPES[place % SHAPES.size]
        else -> ChartMarker.Circle
    }
}

/** The texture of this series' bubbles: its own, or its turn where the chart draws [patterns]. A mark has none. */
internal fun ScatterRun.patternIn(patterns: Boolean): ChartPattern =
    if (sized) patternOf(place, series.pattern, patterns) else ChartPattern.None

/** The marks the points of a chart's series take in turn where it draws patterns. */
private val SHAPES = ChartMarker.entries.drop(1)

/** Where a scatter chart was last laid out: what the drawing, the pointer and the keys go by. */
@Stable
internal class ScatterHolder {
    var geometry: ScatterGeometry? by mutableStateOf(null)

    /** How large the box the plot was laid out in is. */
    var box: IntSize = IntSize.Zero
}

/**
 * What a screen reader is told the chart is: its [description], and after it each mark that has a label, with the
 * value it stands at, or the two it goes between.
 */
internal fun ScatterParts.told(description: String): String = (listOf(description) + marks.mapNotNull(::said))
    .joinToString(". ")

/** What [mark] is to a screen reader: its label and where it stands. Null for a mark with no label. */
private fun ScatterParts.said(mark: ChartMark): String? = mark.label?.let { label ->
    val along = when (mark) {
        is ChartReferenceLine -> listOf(mark.x)
        is ChartReferenceBand -> listOf(mark.x1, mark.x2)
    }
    val at = mark.levels.map(reading::y) + along.mapNotNull { (it as? Number)?.toDouble() }.map(reading::x)
    if (at.isEmpty()) label else "$label: " + at.joinToString(DASH)
}

/**
 * The two axes for the points that are drawn and the marks that stand at their values, with room at their ends for
 * what the largest of the points reaches past what the plot keeps free about itself, which is [free] pixels. Of a
 * chart looked at closer, the parts in view: [across] of the one along the foot, and [up] of the one up the side.
 */
internal fun ScatterParts.axesFor(
    axes: ScatterAxesGiven,
    free: Float,
    across: ChartWindow = WHOLE,
    up: ChartWindow = WHOLE
): ScatterAxes {
    val dots = shown.flatMap { it.dots }
    val reach = shown.flatMap { run -> run.dots.map { sizes.across(run.sized, it.size) / 2f } }.maxOrNull() ?: 0f
    val inset = (reach - free).coerceAtLeast(0f)
    val along = marks.filter { it.levels.isEmpty() }.flatMap { mark ->
        when (mark) {
            is ChartReferenceLine -> listOf(mark.x)
            is ChartReferenceBand -> listOf(mark.x1, mark.x2)
        }
    }
    val xs = extentOf(dots.map { it.x } + along.mapNotNull { (it as? Number)?.toDouble() })
    val ys = extentOf(dots.map { it.y } + marks.flatMap { it.levels })
    return ScatterAxes(
        x = { about, length -> dotScale(xs, axes.x, about, length, inset).windowed(across, about) },
        y = { about, length -> dotScale(ys, axes.y, about, length, inset).windowed(up, about) },
        writeX = reading::markX,
        writeY = reading::markY
    )
}

/** The least and the most of [values], or null where there are none. */
private fun extentOf(values: List<Double>): Extent? =
    if (values.isEmpty()) null else Extent(values.min(), values.max())

/** How many points a chart can have and still give a screen reader a stop for each. */
internal const val MOST_TOLD = 200

/** What stands between a point's name and its series' in a tooltip's heading: a dot at mid height. */
private const val BETWEEN = " \u00B7 "

/** What stands between the two ends of a band as they are said: a dash, with room about it. */
private const val DASH = " \u2013 "
