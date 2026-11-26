package com.pantrixui.android.components.chart.common

import androidx.compose.runtime.Composable
import com.pantrixui.android.foundation.platform.systemDifferentiatesWithoutColor

/**
 * A texture a chart's fill is drawn with besides its colour: what tells two series apart for a reader who cannot tell
 * their colours apart, on a screen, in the legend, in the tooltip and in a file the chart is exported as.
 *
 * The texture is cut into the fill in the colour of what the chart stands on, as grooves are: a bar stays its colour,
 * with lines or dots across it.
 *
 * Where a chart's style turns patterns on (`ChartStyle.patterns`), each series, slice or tile that names none takes
 * one in turn: the first none, and the next ones in the order these are declared, from [Diagonal]. One that names a
 * pattern has it, whether the chart's patterns are on or off; [None] keeps a fill plain.
 */
public enum class ChartPattern {
    /** No texture: the fill is its colour alone. */
    None,

    /** Lines that rise from the left, a slash's way. */
    Diagonal,

    /** Dots in rows, every other row set half a step along. */
    Dots,

    /** Lines across. */
    HorizontalLines,

    /** Lines that rise from the left and lines that fall, crossing. */
    Crosshatch,

    /** Lines that fall from the left, a backslash's way. */
    DiagonalReverse,

    /** Lines up and down. */
    VerticalLines,

    /** Lines across and lines up and down. */
    Grid,

    /** Rows of zigzags. */
    Zigzag
}

/**
 * The pattern of what stands in the place [index] among its chart's series, slices or tiles, which names [own] or
 * none: its own, and where it names none, its turn where the chart [draws] patterns. The first has none, and each one
 * after it the next of [ChartPattern] in turn, starting again after the last.
 */
internal fun patternOf(
    index: Int,
    own: ChartPattern?,
    draws: Boolean
): ChartPattern = own ?: if (draws && index > 0) TEXTURES[(index - 1) % TEXTURES.size] else ChartPattern.None

/**
 * The dashes of the line in the place [index] among its chart's lines, which names [own] or none: its own, and where
 * it names none, its turn where the chart [draws] patterns, whole, dashed and dotted, starting again after the third.
 * A line of a chart that does not draws whole.
 */
internal fun dashOf(
    index: Int,
    own: ChartDash?,
    draws: Boolean
): ChartDash = own ?: if (draws) DASHES[index.mod(DASHES.size)] else ChartDash.Solid

/**
 * The mark on the points of the line in the place [index] among its chart's lines, which names [own]: its own where
 * it is one, and where it is none, where the chart [draws] patterns and the dashes have gone round once, a mark in
 * turn: from the fourth line on, a circle on the fourth to the sixth, a square on the next three, and so on.
 */
internal fun markerOf(
    index: Int,
    own: ChartMarker,
    draws: Boolean
): ChartMarker {
    val round = index / DASHES.size
    return if (own != ChartMarker.None || !draws || round == 0) own else MARKS[(round - 1) % MARKS.size]
}

/**
 * Whether a chart of this style draws its fills with textures and its lines with dashes in turn: as the style says,
 * and where it says nothing, as the system is set to tell things apart without colour.
 */
@Composable
internal fun ChartStyle.drawsPatterns(): Boolean = patterns ?: systemDifferentiatesWithoutColor()

/** The textures a series takes in turn, after the first's none. */
private val TEXTURES = ChartPattern.entries.drop(1)

/** The dashes a line takes in turn. */
private val DASHES = ChartDash.entries

/** The marks a line takes in turn, once the dashes have gone round. */
private val MARKS = ChartMarker.entries.drop(1)
