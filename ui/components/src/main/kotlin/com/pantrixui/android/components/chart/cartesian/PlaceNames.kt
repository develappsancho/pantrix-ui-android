package com.pantrixui.android.components.chart.cartesian

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.common.ChartWriting
import com.pantrixui.android.components.chart.common.shortenedTo
import com.pantrixui.android.components.chart.export.drawWords
import com.pantrixui.android.foundation.l10n.PantrixStrings
import kotlin.math.roundToInt

/**
 * A place's name that is more than its words, as the plot lays it out and draws it: a [ChartPlaceLabel] written into
 * the name itself, so that the name is measured, cut short, turned and kept apart from its neighbours as any other
 * name is, and drawn in its own colour and weight wherever it ends up.
 *
 * The name begins with a mark no text has, then what it is written in, then a second mark, then its [body]: the
 * label's text and, on a line of its own, its second line.
 *
 * @property body What is written: a line, or two parted by a line break, the second in a smaller type.
 * @property ink What it is written in, or unspecified for the axis' own colour.
 * @property weight How heavy it is written, or null for the axis' own weight.
 */
@Immutable
internal class StyledName(
    val body: String,
    val ink: Color,
    val weight: FontWeight?
) {
    /** The lines of [body]: the name's, and the second line where it has one. */
    val lines: List<String> get() = body.split(SECOND_LINE)

    /** This name written as it is laid out. */
    fun coded(): String =
        "$OPEN${weight?.weight ?: 0}$PART${if (ink.isSpecified) ink.value.toString(HEX) else ""}$CLOSE$body"

    /** This name on one line, where names are turned or stand beside a turned plot: the second follows the first. */
    fun onOneLine(): StyledName = StyledName(body.replace(SECOND_LINE, ' '), ink, weight)

    /** This name with its [body] in the place of what it had, as it is cut short. */
    fun saying(body: String): StyledName = StyledName(body, ink, weight)
}

/** How this label is laid out as a name: the words of a place, with what they are written in. */
internal fun ChartPlaceLabel.asName(): String {
    val second = secondLine?.let { SECOND_LINE + cleaned(it) }.orEmpty()
    return StyledName(cleaned(text) + second, color, weight).coded()
}

/**
 * What this label is said as in the language of [strings], in a tooltip's heading and to a screen reader: both its
 * lines, and not its colour.
 */
internal fun ChartPlaceLabel.said(strings: PantrixStrings): String =
    listOfNotNull(text, secondLine).joinToString(strings.listSeparator)

/** The name [text] as a [StyledName] where it is one, and null for a name of words alone. */
internal fun styledName(text: String): StyledName? {
    val close = text.indexOf(CLOSE)
    val part = text.indexOf(PART)
    // A name that only begins as one, cut short through its marks, is words alone.
    if (!text.startsWith(OPEN) || close < 0 || part !in 1 until close) return null
    val weight = text.substring(1, part).toIntOrNull()?.takeIf { it > 0 }?.let(::FontWeight)
    val ink = text.substring(part + 1, close).takeIf { it.isNotEmpty() }?.toULongOrNull(HEX)?.let(::Color)
    return StyledName(text.substring(close + 1), ink ?: Color.Unspecified, weight)
}

/** [text] on one line where it is a name of two, where names are turned or stand beside a turned plot. */
internal fun nameOnOneLine(text: String): String = styledName(text)?.onOneLine()?.coded() ?: text

/**
 * [text] as it is written [across] a room, as [shortenedTo] cuts words, [wide] being how wide a name is: a
 * [StyledName]'s words alone are cut, and the name around them kept. Null where not one letter has room.
 */
internal fun shortenedName(
    text: String,
    across: Float,
    wide: (String) -> Float
): String? {
    val name = styledName(text) ?: return shortenedTo(text, across, wide)
    return shortenedTo(name.body, across) { wide(name.saying(it).coded()) }?.let { name.saying(it).coded() }
}

/** What a text of the caller's is written as in a name: with no line break, and none of the marks a name is made of. */
private fun cleaned(text: String): String =
    text.filterNot { it == OPEN || it == PART || it == CLOSE }.replace(SECOND_LINE, ' ')

/** The marks a [StyledName] is made of: no text a caller writes has them, as they are the private use of a font. */
private const val OPEN = '\uE000'
private const val PART = '\uE001'
private const val CLOSE = '\uE002'

/** What parts a name's line from its second. */
private const val SECOND_LINE = '\n'

/** The base a name's colour is written in. */
private const val HEX = 16

/**
 * A place's name that is more than its words, where [words] stand: in its own colour, or the axis' [ink], and its
 * own weight, each line with its middle under the middle of the widest, the second under the first. Each line is
 * drawn as one piece of writing, as a picture of the chart keeps it.
 */
internal fun DrawScope.drawName(
    words: PlacedWords,
    name: StyledName,
    ink: Color,
    writing: ChartWriting
) {
    val color = name.ink.takeOrElse { ink }
    val lines = writing.lines(name)
    val wide = lines.maxOf { it.size.width }
    val tall = lines.sumOf { it.size.height }

    fun drawLines(topLeft: Offset) {
        var top = topLeft.y
        lines.forEach { laid ->
            drawWords(laid, color, Offset((topLeft.x + (wide - laid.size.width) / 2f).roundToInt().toFloat(), top))
            top += laid.size.height
        }
    }
    if (words.turn == 0f) {
        drawLines(Offset(words.x.roundToInt().toFloat(), words.y))
    } else {
        rotate(degrees = words.turn, pivot = Offset(words.x, words.y)) { drawLines(words.start(IntSize(wide, tall))) }
    }
}
