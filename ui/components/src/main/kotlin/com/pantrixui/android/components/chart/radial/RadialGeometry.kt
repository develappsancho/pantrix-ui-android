package com.pantrixui.android.components.chart.radial

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.PlacedWords
import com.pantrixui.android.components.chart.cartesian.PlotMetrics
import com.pantrixui.android.components.chart.cartesian.ValueScale
import com.pantrixui.android.components.chart.cartesian.marksFor
import com.pantrixui.android.components.chart.common.WHOLE_TURN
import com.pantrixui.android.components.chart.common.pointAbout
import com.pantrixui.android.components.chart.common.polarOf
import com.pantrixui.android.components.chart.common.shortenedTo
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * What is written about a round plot.
 *
 * @property places The places as they are written, in their order about the plot.
 * @property placeLabels Whether they are written, each past the rim where it stands.
 * @property valueLabels Whether the marked values are written, up from the plot's middle.
 * @property marks About how many values are marked, or nought for as many as have room.
 * @property banded Whether each place has a sector of the turn and stands in its middle, as a chart of bars gives
 *   it. Otherwise the places are spokes, the first at twelve o'clock.
 * @property round Whether its rings are round, and not straight from one spoke to the next.
 */
@Immutable
internal data class RadialWords(
    val places: List<String>,
    val placeLabels: Boolean = true,
    val valueLabels: Boolean = true,
    val marks: Int = 0,
    val banded: Boolean = false,
    val round: Boolean = true
)

/**
 * Where everything of a round chart is, in the box it has under or beside its legend.
 *
 * @property center The plot's middle: the middle of the box.
 * @property outer The radius of its rim, where the most of its axis stands.
 * @property inner The radius of its hole, where the least of its axis stands: nought for a plot with none.
 * @property scale The axis of values, from the middle out.
 * @property count How many places stand about the plot.
 * @property banded Whether each place has a sector of the turn and stands in its middle.
 * @property reach How far past the rim a pointer still points at the plot.
 * @property named How far past the rim the places' names reach, the widest of them and its gap: nought where none
 *   is written.
 * @property round Whether its rings are round, and not straight from one spoke to the next: a web, where it has
 *   places enough for one.
 * @property placeLabels The places as they are written, each past the rim.
 * @property valueLabels The marked values as they are written.
 */
@Immutable
@Suppress("LongParameterList") // Everything a layout pass works out, kept together for what draws and points.
internal class RadialGeometry(
    val center: Offset,
    val outer: Float,
    val inner: Float,
    val scale: ValueScale,
    val count: Int,
    val banded: Boolean,
    val reach: Float,
    val named: Float,
    val round: Boolean,
    val placeLabels: List<PlacedWords> = emptyList(),
    val valueLabels: List<PlacedWords> = emptyList()
) {
    /** This plot with what is written about it and in it. */
    fun written(
        places: List<PlacedWords>,
        values: List<PlacedWords>
    ): RadialGeometry = RadialGeometry(center, outer, inner, scale, count, banded, reach, named, round, places, values)

    /** How many degrees of the turn each place has. */
    val step: Float get() = WHOLE_TURN / count.coerceAtLeast(1)

    /**
     * The turn at which the place [index] stands, in degrees clockwise from twelve o'clock: on its spoke, the
     * first at twelve o'clock, or in the middle of its sector, the first of which begins there.
     */
    fun turn(index: Int): Float = step * (index + if (banded) HALF else 0f)

    /**
     * How far from the middle the ring [far] out lies at the turn [turn]: [far] itself where the rings are round. On a
     * web it is [far] at each spoke, where its corners are, and nearer the middle between two spokes, where its line
     * runs straight from one corner to the next.
     */
    fun ringAt(
        far: Float,
        turn: Float
    ): Float {
        if (round || count < FEWEST_CORNERS) return far
        val half = step / 2f
        return far * cos(half * PI.toFloat() / HALF_TURN) / cos((turn.mod(step) - half) * PI.toFloat() / HALF_TURN)
    }

    /** How far from the middle the value [value] stands: no nearer than the hole and no further than the rim. */
    fun far(value: Double): Float = inner + scale.share(value).coerceIn(0f, 1f) * (outer - inner)

    /** Where the value [value] of the place [index] stands. */
    fun point(
        index: Int,
        value: Double
    ): Offset = pointAbout(center, far(value), turn(index))

    /**
     * The place a pointer at [at] points at, counted from nought, or -1 where it points at none: in the hole, past
     * what the rim reaches, or in a plot with no places. It is the spoke nearest the pointer's turn, or the sector
     * the pointer is in. On a web, the hole and the rim are its straight lines where the pointer is.
     */
    fun placeAt(at: Offset): Int {
        val where = polarOf(center, at)
        val along = where.turn / step
        return when {
            count <= 0 || where.far < ringAt(inner, where.turn) || where.far > ringAt(outer, where.turn) + reach -> NONE
            banded -> along.toInt().coerceAtMost(count - 1)
            else -> along.roundToInt().mod(count)
        }
    }
}

/**
 * Lays a round plot out in a box of [size]: in the middle of it, as large as leaves room for the places' names
 * about it, the widest of them at each side and a line of writing over it and under it. A name takes a quarter of
 * the box's width at the most, cut short past it, and a name that would stand on one before it is left out.
 * [hole] of its radius is cut out of its middle. What is left of the radius decides how many values are marked,
 * and [scale] makes the axis for that many. Its rings stand half as far apart as the lines of a chart with axes
 * do, and there are no fewer than four of them: a radius is short, and with few steps to it an axis ends far past
 * its values. Where they stand nearer each other than a line of writing is tall, the value of every second is
 * written, or of every third, counted in from the outermost.
 *
 * @param measure how much room a piece of writing takes, in the type the chart writes in.
 * @param write a marked value as it is written.
 */
@Suppress("LongParameterList") // What a plot is laid out from: its box, its words, its measures and its axis.
internal fun radialGeometry(
    size: IntSize,
    words: RadialWords,
    metrics: PlotMetrics,
    hole: Float,
    measure: (String) -> IntSize,
    scale: (about: Int) -> ValueScale,
    write: (ValueScale, Double) -> String
): RadialGeometry {
    val line = measure(A_DIGIT).height.toFloat()
    val most = size.width * NAME_SHARE
    val texts = words.places.map { shortenedTo(it, most) { text -> measure(text).width.toFloat() }.orEmpty() }
    val widest = texts.maxOfOrNull { measure(it).width } ?: 0
    val named = if (words.placeLabels) widest + metrics.labelGap else 0f
    val aside = if (words.placeLabels) named else metrics.reach
    val above = if (words.placeLabels) line + metrics.labelGap else metrics.reach
    val outer = minOf(size.width / 2f - aside, size.height / 2f - above).coerceAtLeast(0f)
    val inner = outer * hole
    val center = Offset(size.width / 2f, size.height / 2f)
    val asMany = marksFor(outer - inner, metrics.tickSpacing * CLOSER).coerceAtLeast(FEWEST_RINGS)
    val values = scale(if (words.marks > 0) words.marks else asMany)
    val count = words.places.size
    val bare = RadialGeometry(center, outer, inner, values, count, words.banded, metrics.reach, named, words.round)
    val names = texts.takeIf { words.placeLabels }.orEmpty().mapIndexed { index, text ->
        bare.nameAt(text, measure(text), bare.turn(index), metrics.labelGap)
    }.clearOf(measure)
    // The least of the axis is the plot's middle, or the edge of its hole: a point, with no ring to write at. Beside
    // a spoke a value is written a gap from it: clear of a mark that stands on the spoke at that value.
    val rings = values.marks.filter { words.valueLabels && bare.far(it) > inner }
    val marked = bare.withRoom(rings, line).map { mark ->
        val text = write(values, mark)
        val wide = measure(text).width
        val x = if (words.banded) center.x - wide / 2f else center.x + metrics.labelGap
        PlacedWords(text, x, center.y - bare.far(mark) - line / 2f)
    }
    return bare.written(names, marked)
}

/**
 * Those of these names that have something to say and stand on no name before them as they go round: of two
 * that would touch, the later is left out. [measure] is how much room a piece of writing takes.
 */
private fun List<PlacedWords>.clearOf(measure: (String) -> IntSize): List<PlacedWords> {
    val kept = ArrayList<Rect>()
    return filter { name ->
        val size = measure(name.text)
        val box = Rect(name.x, name.y, name.x + size.width, name.y + size.height)
        val clear = name.text.isNotEmpty() && kept.none { it.overlaps(box) }
        if (clear) kept += box
        clear
    }
}

/**
 * Where the name [text], which takes [size] of room, is written for a place at [turn]: a [gap] past the rim, on
 * the side of the rim it stands at. Over the plot's middle it has its own middle over the rim's point, beside the
 * plot it begins or ends there, and in between it is as far along as the turn is.
 */
private fun RadialGeometry.nameAt(
    text: String,
    size: IntSize,
    turn: Float,
    gap: Float
): PlacedWords {
    val at = pointAbout(center, outer + gap, turn)
    val angle = turn * PI.toFloat() / HALF_TURN
    // One at the right of the plot, nought over and under it, minus one at its left; and the same down the plot.
    val across = sin(angle)
    val down = -cos(angle)
    return PlacedWords(text, at.x - size.width * (1f - across) / 2f, at.y - size.height * (1f - down) / 2f)
}

/**
 * Those of the values at [rings] that have room to be written, each taking a [line] of it: all of them where the
 * rings stand a line apart or more, and otherwise every second, every third, counted in from the outermost, which
 * is always written.
 */
private fun RadialGeometry.withRoom(
    rings: List<Double>,
    line: Float
): List<Double> {
    val apart = rings.zipWithNext { one, next -> far(next) - far(one) }.minOrNull() ?: return rings
    val every = ceil(line / apart).toInt().coerceAtLeast(1)
    return rings.asReversed().filterIndexed { index, _ -> index % every == 0 }.asReversed()
}

/** How much nearer each other the rings of a round plot stand than the lines of a chart with axes. */
private const val CLOSER = 0.5f

/** The fewest values a round plot marks where its axis does not say how many. */
private const val FEWEST_RINGS = 4

/** The most of the box's width a place's name takes. */
private const val NAME_SHARE = 0.25f

/** What a line of the chart's writing is as tall as. */
private const val A_DIGIT = "0"
private const val HALF = 0.5f
private const val HALF_TURN = 180f

/** What a pointer that points at no place is told its place is. */
private const val NONE = -1
