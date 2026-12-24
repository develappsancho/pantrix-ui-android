package com.pantrixui.android.components.chart.cartesian

import androidx.compose.ui.geometry.Rect
import kotlin.math.roundToInt

/**
 * The room a turned plot keeps around it.
 *
 * @property names How wide the column of the places' names is: nought where none is written.
 * @property near At the side lines start at: the names, a gap, and their title.
 * @property over Over the plot: a second axis' values and its title, or half a line for the first name.
 * @property under Under it: the values and their title.
 */
internal class TurnedSides(
    val names: Float,
    val near: Float,
    val over: Float,
    val under: Float
)

/** The room a turned plot of [words] keeps around it, with a second axis of values where it [hasSecond]. */
internal fun Room.sidesOf(
    words: PlotWords,
    hasSecond: Boolean
): TurnedSides {
    val gap = metrics.labelGap
    val named = words.placeLabels && words.places.isNotEmpty()
    val title = { said: Boolean -> if (said) line + gap else 0f }
    val secondRoom = if (hasSecond && words.secondLabels) line + gap else 0f
    val over = maxOf(metrics.reach, if (named) line / 2f else 0f, secondRoom + title(words.secondTitle != null))
    val under = (if (words.valueLabels) line + gap else metrics.reach) + title(words.valueTitle != null)
    val names = if (named) {
        minOf(widestOf(besidePlaces(words, over, under), measure).toFloat(), size.width / NAMES_SHARE)
    } else {
        0f
    }
    val near = (if (names > 0f) names + gap else metrics.reach) + title(words.placeTitle != null)
    return TurnedSides(names, near, over, under)
}

/**
 * What is written beside the places of [words], in a plot with [over] and [under] kept free: their names, or, where
 * they stand by their values, what is written at their marks. Which marks have room goes by how tall the plot is, and
 * not by how wide, which the column of what is written is still to say.
 */
private fun Room.besidePlaces(
    words: PlotWords,
    over: Float,
    under: Float
): List<String> {
    // Beside a turned plot a name of two lines is written on one.
    val names = { words.places.map(::nameOnOneLine) }
    if (words.along == null) return names()
    val bottom = (size.height - under).coerceAtLeast(over)
    val screen = Rect(0f, over.roundToInt().toFloat(), size.width.toFloat(), bottom.roundToInt().toFloat())
    val plot = PlotTurn(screen, rtl).plot
    val laid = turnedPlaces(words, plot, plot.stretchedFor(words.window, rtl = false))
    return if (laid.along == null) names() else laid.labels.map { it.text }
}

/** How much of the box's width the column of the places' names takes at the most: a third. */
private const val NAMES_SHARE = 3f
