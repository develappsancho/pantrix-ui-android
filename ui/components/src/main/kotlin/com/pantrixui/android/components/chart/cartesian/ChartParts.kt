package com.pantrixui.android.components.chart.cartesian

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection

/**
 * What a chart is drawn from, once its series are set out and its words are known.
 *
 * @property model The series along their places.
 * @property shown The series that are drawn: all but those the legend has taken out.
 * @property reading How places and values are written.
 * @property look The style, the colours and the tag.
 * @property marks The lines and the bands drawn besides the series.
 * @property percent Whether the series of a stack stand as their shares of it: see [ChartStacking.Percent].
 */
@Stable
internal class ChartParts(
    val model: CartesianModel,
    val shown: List<SeriesRun>,
    val reading: ChartReading,
    val look: ChartLook,
    val marks: List<ChartMark> = emptyList(),
    val percent: Boolean = false
) {
    /** The series that are drawn, as they stand in the plot with the values they have. */
    val stand: Stand = standOf(shown, percent = percent)

    /** Whether the chart has no value to draw: no series, no place, or no value at any place of any series. */
    val empty: Boolean = model.runs.none { run -> run.values.any { it != null } }

    /**
     * Whether the chart has a second axis of values: where a series is read by it, whether or not the legend has
     * taken that series out, or a mark stands at a value of it.
     */
    val twoAxes: Boolean = model.runs.any { it.series.axis == ChartYAxis.Second } ||
        marks.any { it.axis == ChartYAxis.Second && it.levels.isNotEmpty() }

    /**
     * Whether a series of the chart writes its values at its marks, whether or not the legend has taken it out:
     * the room their labels have over the plot stays while it is out of sight.
     */
    val labelled: Boolean = model.runs.any { it.series.labels != null }

    /**
     * Whether each place has a band of the plot's width: in a chart that has bars, whether or not the legend has
     * taken them out, so that its lines stay where they are.
     */
    val banded: Boolean = model.runs.any { it.series.hasBars }

    /**
     * The values at the place [index], as they are handed to a tooltip and to a press: of every series that is
     * drawn and has one there, or of the one whose key is [series]. None for a place the chart does not have.
     */
    fun pointsAt(
        index: Int,
        series: String?
    ): List<ChartPoint> = if (index in model.places.indices) {
        pointsAt(index, series, model, stand, reading, look.paint, percent)
    } else {
        emptyList()
    }

    /**
     * The rows of the tooltip of the place [index], and what a screen reader is told of it: its values as
     * [pointsAt] hands them over, but a stack's from the top down as it is seen, and after a stack of more than one
     * value there what it comes to; and for a candle a row for each of its four values.
     */
    fun rowsAt(
        index: Int,
        series: String?
    ): List<ChartPoint> = withTotals(stand.inStackOrder(pointsAt(index, series), index) { it.series }, index)
        .flatMap(reading::rowsOf)

    /**
     * [points], in the order a stack shows them at the place [index], with what each stack of more than one of them
     * comes to after its last: a row of no series, called the theme's word for a total, in no colour of its own.
     */
    private fun withTotals(
        points: List<ChartPoint>,
        index: Int
    ): List<ChartPoint> {
        val pileOf = shown.associate { it.series.key to it.series.pile }
        val rows = ArrayList<ChartPoint>(points.size + 1)
        points.forEachIndexed { at, point ->
            rows += point
            val pile = pileOf[point.series]
            if (pile != null && pileOf[points.getOrNull(at + 1)?.series] != pile) {
                val together = points.filter { pileOf[it.series] == pile }
                if (together.size > 1) rows += totalOf(together, index, pile.first)
            }
        }
        return rows
    }

    /**
     * What the values of [points], the values of one stack at the place [index], come to, as a row of their own,
     * written as [axis], the stack's, writes its values.
     */
    private fun totalOf(
        points: List<ChartPoint>,
        index: Int,
        axis: ChartYAxis
    ): ChartPoint {
        val sum = points.sumOf { it.value }
        return ChartPoint(
            series = "",
            name = reading.total,
            x = model.places[index],
            label = reading.places[index],
            value = sum,
            text = reading.value(sum, axis),
            color = Color.Unspecified
        )
    }

    /**
     * The levels the values at the place [index] reach in the plot, each with the axis it is read by: of every
     * series that is drawn and has one there, or of the one whose key is [series]. A mark that starts somewhere of
     * its own, a range or a step of a waterfall, has two: where it ends and where it starts. A candle has the two
     * ends of its wick besides.
     */
    fun levelsAt(
        index: Int,
        series: String?
    ): List<Level> = stand.levels
        .filter { series == null || it.run.series.key == series }
        .flatMap { levels ->
            val to = levels.to.getOrNull(index)
            val from = levels.from.getOrNull(index).takeIf { levels.floats }
            val wick = listOf(levels.run.highs, levels.run.lows).map { it?.getOrNull(index) }
            (listOf(to, from) + wick).filterNotNull().takeIf { to != null }.orEmpty()
                .map { Level(it, levels.run.series.axis) }
        }

    /**
     * What is drawn at the place [index], each as the levels it goes between: a bar, a range, a step or a candle
     * from where it starts to where it ends, and a point of a line at its value alone.
     */
    fun drawnAt(index: Int): List<List<Level>> = stand.levels.mapNotNull { levels ->
        levels.to.getOrNull(index)?.let { to ->
            val from = levels.from.getOrNull(index).takeIf { levels.run.series.hasBars || levels.floats }
            val wick = listOf(levels.run.highs, levels.run.lows).mapNotNull { it?.getOrNull(index) }
            (listOfNotNull(to, from) + wick).map { Level(it, levels.run.series.axis) }
        }
    }

    /**
     * The value [value] of [series] at the place [index] as it is written at its mark: of a stack that stands as
     * shares, its share there, which its own format is given where it has one.
     */
    fun labelOf(
        series: ChartSeries,
        index: Int,
        value: Double
    ): String {
        val share = shareOf(series, index)
        return reading.label(share ?: value, series.axis, series.labels?.format, share = share != null)
    }

    /**
     * The share [series] has of its stack at the place [index], in a chart whose stacks stand as their shares: how
     * high its mark is there. Null for a series in no stack, a place it has no value at, and any other chart.
     */
    fun shareOf(
        series: ChartSeries,
        index: Int
    ): Double? = stand.levels.takeIf { percent && series.pile != null }
        ?.firstOrNull { it.run.series.key == series.key }
        ?.let { levels -> levels.to.getOrNull(index)?.minus(levels.from[index]) }

    /**
     * What a stack of [series] comes to at a place, [sum], as it is written past the stack's end: as the labels of
     * [series] say, and in a stack that stands as shares in the theme's language.
     */
    fun totalOf(
        series: ChartSeries,
        sum: Double
    ): String = if (percent) reading.strings.plain(sum) else reading.label(sum, series.axis, series.labels?.format)

    /** How the values of the chart's series are written at their marks, and the totals of its stacks. */
    val labelWords: LabelWords = LabelWords(::labelOf, ::totalOf)

    /**
     * What a screen reader is told the chart is: its [description], that it has no data where it has none and it
     * [saysNoData], and after it each mark that has a label, with the value or the place it stands at.
     */
    fun told(
        description: String,
        saysNoData: Boolean
    ): String {
        val first = listOfNotNull(description, reading.noData.takeIf { empty && saysNoData })
        return (first + marks.mapNotNull(reading::said)).joinToString(reading.strings.sentenceSeparator)
    }
}

/**
 * A chart's axes, as its caller gave them: null for one that is not drawn; and which way they go: the places along
 * the chart's foot, or down its side.
 */
@Stable
internal class ChartAxes(
    val places: ChartAxis?,
    val values: ChartAxis?,
    val second: ChartAxis? = null,
    val orientation: ChartOrientation = ChartOrientation.Vertical
) {
    /** Whether the places go down the chart's side: the plot is turned onto the screen. */
    val turned: Boolean get() = orientation == ChartOrientation.Horizontal

    /**
     * Which of the plot's lines are drawn: the grid across it and a line under it, unless the axes say otherwise.
     * The second axis of values has its say where the chart has one, which [twoAxes] tells.
     */
    fun lines(twoAxes: Boolean): PlotLines {
        val other = second.takeIf { twoAxes }
        // One grid serves both axes of values. The first has it unless it says otherwise, and the second, at its own
        // marks, where it asks for it while the first has none, or where it is the only one of the two that is drawn.
        val ofFirst = values?.let { it.grid ?: true } ?: false
        val ofSecond = other?.let { it.grid ?: (values == null) } ?: false
        return PlotLines(
            valueGrid = ofFirst,
            secondGrid = ofSecond && !ofFirst,
            placeGrid = places != null && places.grid ?: false,
            placeLine = places != null && places.line ?: true,
            valueLine = values != null && values.line ?: false,
            secondLine = other?.line == true
        )
    }
}

/** Where a chart's plot was last laid out: what the drawing, the pointer and the keys go by. */
@Stable
internal class PlotHolder {
    var geometry: PlotGeometry? by mutableStateOf(null)

    /** How large the box is that the plot was laid out in: what a picture of the chart is as wide as. */
    var box: IntSize = IntSize.Zero
}

/** What is written around this chart's plot: its places, and what its axes say of their labels and titles. */
internal fun ChartParts.words(axes: ChartAxes): PlotWords = PlotWords(
    places = reading.placeNames,
    placeLabels = axes.places?.labels ?: false,
    valueLabels = axes.values?.labels ?: false,
    placeTitle = axes.places?.title,
    valueTitle = axes.values?.title,
    marks = axes.values?.ticks ?: 0,
    banded = banded,
    secondLabels = twoAxes && axes.second?.labels ?: false,
    secondTitle = axes.second?.title.takeIf { twoAxes },
    headroom = labelled,
    past = if (axes.orientation == ChartOrientation.Horizontal) pastWords() else emptyList(),
    along = reading.along?.let { places -> places.takingIn(marks.flatMap { it.places.mapNotNull(places.read) }) }
)

/**
 * The place [selection] points at, as the tooltip is stood by it: which place it is, and the levels its values
 * reach there, of the one series it names where the tooltip tells the series apart. Null where nothing is pointed
 * at, or a place this chart does not have.
 */
internal fun ChartParts.pointedBy(
    selection: ChartSelection?,
    shared: Boolean
): PointedLevels? {
    val index = selection?.let { model.indexOf(it.x) } ?: -1
    return if (index < 0) null else PointedLevels(index, levelsAt(index, selection?.series.takeUnless { shared }))
}

/**
 * The axis of values for the series that are drawn and read by it, for about so many marks: for their values at
 * the places [within], where it names some, and at all of them otherwise. It takes nought in where the axis says
 * so, and where it says nothing, for a chart that has bars or a filled series: the length of a bar and the height of
 * a filled area are read as amounts. It goes as far as the marks that stand at its values.
 */
internal fun ChartParts.scaleFor(
    axes: ChartAxes,
    within: IntRange? = null
): (Int) -> ValueScale = { about ->
    val own = ChartYAxis.First
    val extent = extentOf(runsOn(own), own, levelsOn(own), percent, within)
    valueScale(extent, axes.values, about, fromNought(own, axes.values))
}

/**
 * The series [axis] is made for: those that are drawn and read by it, and where the legend has taken them all out,
 * all that are read by it, so that the axis keeps its scale while nothing is drawn by it.
 */
internal fun ChartParts.runsOn(axis: ChartYAxis): List<SeriesRun> =
    shown.filter { it.series.axis == axis }.ifEmpty { model.runs.filter { it.series.axis == axis } }

/**
 * The second axis of values, for a chart that has one: made beside the first, for the series and the marks that are
 * read by it, at the places [within] where it names some, and written as it says.
 */
internal fun ChartParts.secondFor(
    axes: ChartAxes,
    within: IntRange? = null
): SecondValues? {
    val own = ChartYAxis.Second
    return SecondValues(
        scale = { first ->
            val extent = extentOf(runsOn(own), own, levelsOn(own), percent, within)
            valueScaleBeside(first, extent, axes.second, fromNought(own, axes.second))
        },
        write = { scale, value -> reading.mark(scale, value, own) }
    ).takeIf { twoAxes }
}

/** The values of [axis] that the chart's marks stand at. */
internal fun ChartParts.levelsOn(axis: ChartYAxis): List<Double> =
    marks.filter { it.axis == axis }.flatMap { it.levels }

/**
 * Whether [axis] takes nought in: as [said] says, and where that says nothing, where a series it is made for stands
 * on nought: bars, a filled line, a waterfall. A range stands on its own lower values.
 */
internal fun ChartParts.fromNought(
    axis: ChartYAxis,
    said: ChartAxis?
): Boolean = said?.startFromZero ?: runsOn(axis).any { it.series.standsOnNought }
