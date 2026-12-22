package com.pantrixui.android.components.chart.cartesian

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * Lays a plot out in a box of [size] for a chart whose places go down its side and whose values go along its foot:
 * the plot as it stands on the screen, turned onto it from a frame of its own (see [PlotTurn]), with what is written
 * around it upright.
 *
 * Beside the plot, at the side lines start at, go the places' names, each in the middle of its place, in a column
 * as wide as the widest of them and no wider than a third of the box, a longer one cut short; and at the box's edge
 * their title, turned to read up the side. Every place has its name where a line has room for each; where not, every
 * second, or third, and so on from the first, and the last always. Places that stand by their values, moments or
 * numbers, are written at the round values they are marked at, as many as have room one under another.
 *
 * Under the plot go the marked values, each with its middle under its mark, as many as have room side by side, and
 * their title; over it the second axis' values and its title, where the chart has one. Where values are written at
 * their marks, the far side keeps room for the widest of what may be written past a mark's end, past the longest
 * bar.
 *
 * Looked at closer, the part of the places in view fills the plot's height, and the names written are of the places
 * in view: of every so many, the same ones wherever the view is moved to. Where the axes of values are made for the
 * places in view, [overall] has them as all the places have them.
 */
@Suppress("LongParameterList") // What a plot is laid out from: its box, its words, its measures and its axes.
internal fun turnedPlotGeometry(
    size: IntSize,
    words: PlotWords,
    metrics: PlotMetrics,
    rtl: Boolean,
    measure: (String) -> IntSize,
    scale: (about: Int) -> ValueScale,
    write: (ValueScale, Double) -> String,
    second: SecondValues? = null,
    overall: Pair<ValueScale, ValueScale?>? = null
): PlotGeometry {
    val room = Room(size, metrics, rtl, measure)
    val sides = room.sidesOf(words, second != null)
    val values = room.valuesAcross(size.width - sides.near - metrics.reach, words, scale, write)
    val marked = if (words.valueLabels) values.marks.map { write(values, it) } else emptyList()
    val other = second?.scale?.invoke(values)
    val markedOther = other?.takeIf { words.secondLabels }?.marks?.map { second.write(other, it) }.orEmpty()
    // At the far side, what reaches past the last value: its mark, or half of what is written under it; and where
    // the values are written at their marks, room for the widest of what may be written past a mark's end.
    val widest = (marked + markedOther).maxOfOrNull { room.wide(it).toFloat() } ?: 0f
    val written = if (words.past.isEmpty()) 0f else widestOf(words.past, measure) + metrics.labelGap
    val far = maxOf(metrics.reach, widest / 2f, written)
    val left = (if (rtl) far else sides.near).roundToInt().toFloat()
    val right = (size.width - if (rtl) sides.near else far).roundToInt().toFloat().coerceAtLeast(left)
    val top = sides.over.roundToInt().toFloat()
    val bottom = (size.height - sides.under).roundToInt().toFloat().coerceAtLeast(top)
    val turn = PlotTurn(Rect(left, top, right, bottom), rtl)
    val plot = turn.plot
    // In its own frame, the plot as long as all the places need for the part in view to fill it.
    val whole = plot.stretchedFor(words.window, rtl = false)
    val places = room.turnedPlaces(words, plot, whole)
    val (all, allSecond) = overall ?: (values to other)
    return PlotGeometry(
        plot = plot,
        xs = places.xs,
        scale = values,
        valueLabels = room.marksUnder(values, marked, turn.screen),
        placeLabels = room.sideNames(words, places, turn.screen, sides.names),
        // Flat under the plot is the values' title; turned up the side, the places'.
        placeTitle = words.valueTitle?.let { room.placeTitle(it, turn.screen) },
        valueTitle = words.placeTitle?.let { room.valueTitle(it, turn.screen) },
        rtl = false,
        metrics = metrics,
        banded = words.banded,
        second = other,
        secondLabels = room.marksOver(other, markedOther, turn.screen) +
            listOfNotNull(words.secondTitle?.takeIf { other != null }?.let { room.titleOver(it, turn.screen) }),
        along = places.along,
        whole = whole,
        overall = all,
        overallSecond = allSecond,
        turn = turn
    )
}

/**
 * The room a turned plot keeps around it.
 *
 * @property names How wide the column of the places' names is: nought where none is written.
 * @property near At the side lines start at: the names, a gap, and their title.
 * @property over Over the plot: a second axis' values and its title, or half a line for the first name.
 * @property under Under it: the values and their title.
 */
private class TurnedSides(
    val names: Float,
    val near: Float,
    val over: Float,
    val under: Float
)

/** The room a turned plot of [words] keeps around it, with a second axis of values where it [hasSecond]. */
private fun Room.sidesOf(
    words: PlotWords,
    hasSecond: Boolean
): TurnedSides {
    val gap = metrics.labelGap
    val names = if (words.placeLabels && words.places.isNotEmpty()) {
        // Beside a turned plot a name of two lines is written on one.
        minOf(widestOf(words.places.map(::nameOnOneLine), measure).toFloat(), size.width / NAMES_SHARE)
    } else {
        0f
    }
    val title = { said: Boolean -> if (said) line + gap else 0f }
    val near = (if (names > 0f) names + gap else metrics.reach) + title(words.placeTitle != null)
    val secondRoom = if (hasSecond && words.secondLabels) line + gap else 0f
    val over = maxOf(metrics.reach, if (names > 0f) line / 2f else 0f, secondRoom + title(words.secondTitle != null))
    val under = (if (words.valueLabels) line + gap else metrics.reach) + title(words.valueTitle != null)
    return TurnedSides(names, near, over, under)
}

/**
 * The axis of values for a plot about [width] wide: marked as the words say, or in as many steps as have room for
 * the marked values written side by side under it, a gap between each two. An axis marked at round values may have
 * more marks than it is asked for: it is asked for fewer until they have room, and for two at the fewest.
 */
private fun Room.valuesAcross(
    width: Float,
    words: PlotWords,
    scale: (about: Int) -> ValueScale,
    write: (ValueScale, Double) -> String
): ValueScale {
    if (words.marks > 0) return scale(words.marks)
    var about = marksFor(width, metrics.tickSpacing)
    var values = scale(about)
    var apart = apartOf(values, write)
    while (apart * (values.marks.size - 1).coerceAtLeast(1) > width && about > FEWEST_ACROSS) {
        about = minOf(about - 1, marksFor(width, apart))
        values = scale(about)
        apart = apartOf(values, write)
    }
    return values
}

/** How far apart the marked values of [values] stand written side by side: the widest of them, a gap at each side. */
private fun Room.apartOf(
    values: ValueScale,
    write: (ValueScale, Double) -> String
): Float = (values.marks.maxOfOrNull { wide(write(values, it)) } ?: 0) + metrics.labelGap * 2f

/**
 * Where the places of [words] stand along [whole], which is the turned [plot] or, where a part of the places is in
 * view, the plot as long as all of them need, in its frame; and, for places that stand by their values, what is
 * written at the round values they are marked at in the plot, there.
 */
private fun Room.turnedPlaces(
    words: PlotWords,
    plot: Rect,
    whole: Rect
): LaidPlaces {
    val along = words.along
    val span = along?.let { spanOf(it.at, words.banded, if (it.gapless) emptyList() else it.also) }
    // In the plot's own frame the places go from its left, whichever way lines go; and what is written at their marks
    // stands one under another on the screen, across the frame: in it as wide as a line is tall.
    val frame = Room(IntSize(plot.width.roundToInt(), plot.height.roundToInt()), metrics, rtl = false) { text ->
        measure(text).let { IntSize(it.height, it.width) }
    }
    return if (along != null && span != null) {
        frame.laidAlong(along, span, whole, plot, words.banded)
    } else {
        LaidPlaces(placesAlong(whole, words.places.size, rtl = false, banded = words.banded), emptyList(), along = null)
    }
}

/**
 * The names of the places in view, in a column [wide] wide beside [screen] at the side lines start at, each with its
 * middle where its place is on the screen and its end against the plot: every one where each place is as tall as a
 * line, and otherwise every so many from the first, the same ones wherever the view is moved to, with the last
 * where it is in view. A name too long for the column is cut short. Places that stand by their values have what is
 * written at their marks instead.
 */
private fun Room.sideNames(
    words: PlotWords,
    places: LaidPlaces,
    screen: Rect,
    wide: Float
): List<PlacedWords> {
    if (wide <= 0f) return emptyList()
    val named = if (places.along != null) {
        // Laid out in the frame, where a mark's words are as wide as they are tall: their middle is where the mark is.
        places.labels.map { it.text to it.x + measure(it.text).height / 2f }
    } else {
        val xs = places.xs
        val way = if (xs.size > 1) xs[1] - xs[0] else screen.height
        // Names stand one under another, each as tall as a line, which has the room a line of writing needs: on a
        // plot of no height, the first and the last alone.
        val every = if (way <= 0f) xs.size else ceil(line / way).toInt().coerceAtLeast(1)
        // In the frame the places go down from nought to the plot's height: those in view are found by halving.
        val first = firstIn(xs.size) { xs[it] >= -HAIR }
        val last = firstIn(xs.size) { xs[it] > screen.height + HAIR } - 1
        val chosen = ((first + every - 1) / every * every..last step every).toMutableList()
        // The last, for which the one before it, nearer than every so many, gives way: unless that is the first.
        if (xs.lastIndex in first..last && chosen.lastOrNull() != xs.lastIndex) {
            if ((chosen.lastOrNull() ?: 0) > 0) chosen.removeAt(chosen.lastIndex)
            chosen += xs.lastIndex
        }
        chosen.map { nameOnOneLine(words.places[it]) to xs[it] }
    }
    return named.mapNotNull { (text, along) ->
        shortenedName(text, wide) { wide(it).toFloat() }?.let { name ->
            val width = wide(name)
            val x = if (rtl) screen.right + metrics.labelGap else screen.left - metrics.labelGap - width
            PlacedWords(name, x, (screen.top + along - line / 2f).coerceIn(0f, (size.height - line).coerceAtLeast(0f)))
        }
    }
}

/** The marked values of [values], [marked] as they are written, under [screen]: each with its middle under its mark. */
private fun Room.marksUnder(
    values: ValueScale,
    marked: List<String>,
    screen: Rect
): List<PlacedWords> = marked.mapIndexed { index, text ->
    val width = wide(text)
    val x = acrossAt(values.share(values.marks[index]), screen)
    PlacedWords(text, (x - width / 2f).coerceIn(0f, farthest(width)), screen.bottom + metrics.labelGap)
}

/** The marked values of a second axis, [other], [marked] as they are written, over [screen]: each over its mark. */
private fun Room.marksOver(
    other: ValueScale?,
    marked: List<String>,
    screen: Rect
): List<PlacedWords> = if (other == null) {
    emptyList()
} else {
    marked.mapIndexed { index, text ->
        val width = wide(text)
        val x = acrossAt(other.share(other.marks[index]), screen)
        PlacedWords(text, (x - width / 2f).coerceIn(0f, farthest(width)), screen.top - metrics.labelGap - line)
    }
}

/** The title of a second axis of values, over its values in the middle of [screen], at the top of the box. */
private fun Room.titleOver(
    title: String,
    screen: Rect
): PlacedWords {
    val width = wide(title)
    return PlacedWords(title, (screen.center.x - width / 2f).coerceIn(0f, farthest(width)), 0f)
}

/** How far along [screen] a value [share] of the way along its axis stands: from the side lines start at. */
private fun Room.acrossAt(
    share: Float,
    screen: Rect
): Float = if (rtl) screen.right - share * screen.width else screen.left + share * screen.width

/** How much of the box's width the column of the places' names takes at the most: a third. */
private const val NAMES_SHARE = 3f

/** The fewest values an axis across a turned plot is asked to be marked at. */
private const val FEWEST_ACROSS = 2

/** How far past the plot's ends a place may stand and be in view: what a float is out by. */
private const val HAIR = 0.5f
