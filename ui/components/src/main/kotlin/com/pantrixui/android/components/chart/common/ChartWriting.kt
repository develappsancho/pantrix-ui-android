package com.pantrixui.android.components.chart.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.StyledName
import com.pantrixui.android.components.chart.cartesian.styledName
import com.pantrixui.android.components.chart.common.drawNoData
import com.pantrixui.android.components.chart.common.shortenedTo
import com.pantrixui.android.components.chart.export.drawWords
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.math.roundToInt

/**
 * What a chart writes in what it draws, laid out once and kept: a place's name is measured where the chart is laid
 * out and drawn where it is drawn, and is the same writing both times.
 *
 * Made anew when the type, the density or the fonts change, with the measurer it is given.
 */
internal class ChartWriting(
    private val measurer: TextMeasurer,
    private val type: TextStyle
) {
    private val laid = LatelyUsed<String, TextLayoutResult>(MOST_KEPT)
    private val styled = LatelyUsed<Triple<String, FontWeight?, Boolean>, TextLayoutResult>(MOST_KEPT)

    /** [text] on one line, in the type the chart writes in. */
    fun layout(text: String): TextLayoutResult =
        laid.of(text) { measurer.measure(text, type, softWrap = false, maxLines = 1) }

    /**
     * [text] on one line in the chart's type at [weight], or the axis' own where that is null: [smaller], as the
     * second line of a place's name is written.
     */
    fun layout(
        text: String,
        weight: FontWeight?,
        smaller: Boolean
    ): TextLayoutResult = styled.of(Triple(text, weight, smaller)) {
        val size = if (smaller) type.fontSize * SECOND_LINE_SHARE else type.fontSize
        val own = type.merge(TextStyle(fontWeight = weight ?: type.fontWeight, fontSize = size))
        measurer.measure(text, own, softWrap = false, maxLines = 1)
    }

    /**
     * The lines of [name], each as it is laid out: the name's, and the second under it in a smaller type where it has
     * one.
     */
    fun lines(name: StyledName): List<TextLayoutResult> =
        name.lines.mapIndexed { index, line -> layout(line, name.weight, smaller = index > 0) }

    /**
     * How much room [text] takes: a place's name that is more than its words as wide as the wider of its lines and as
     * tall as both.
     */
    fun size(text: String): IntSize {
        val name = styledName(text) ?: return layout(text).size
        val sizes = lines(name).map { it.size }
        return IntSize(sizes.maxOf { it.width }, sizes.sumOf { it.height })
    }
}

/**
 * What was made for the last keys that were asked for, at least [most] of them and at most twice as many: a chart whose
 * places change all the time keeps no heap of what it wrote, and what it writes now is never let go of with what it
 * wrote before.
 *
 * It is kept in two halves. What is asked for goes into the newer; once that is full it becomes the older, and what was
 * in the older and has not been asked for since is gone.
 */
internal class LatelyUsed<K, V : Any>(private val most: Int) {
    private var newer = HashMap<K, V>()
    private var older = HashMap<K, V>()

    /** What is kept for [key], or what [make] makes where nothing is. */
    fun of(
        key: K,
        make: () -> V
    ): V {
        newer[key]?.let { return it }
        val value = older[key] ?: make()
        if (newer.size >= most) {
            older = newer
            newer = HashMap()
        }
        newer[key] = value
        return value
    }
}

/** What a chart writes in what it draws, in the type its axes and its labels are written in. */
@Composable
internal fun rememberChartWriting(): ChartWriting {
    // Made anew when the density, the font scale, the layout's direction or the fonts change, and the writing with
    // it: what was laid out before is not kept past any of them.
    val measurer = rememberTextMeasurer(cacheSize = 0)
    val type = PantrixTheme.typography.caption
    return remember(measurer, type) { ChartWriting(measurer, type) }
}

/** Black or white, whichever reads better on [fill]: the one that is further from it in lightness. */
internal fun inkOn(fill: Color): Color = if (fill.luminance() > AS_FAR_FROM_BOTH) Color.Black else Color.White

/** The lightness that black and white read equally well on, by the contrast between each and it. */
private const val AS_FAR_FROM_BOTH = 0.179f

/** How large the second line of a place's name is written, of the chart's type. */
private const val SECOND_LINE_SHARE = 0.85f

/** How many pieces of writing are kept at the least: the names of the places, and the values written at their marks. */
private const val MOST_KEPT = 2048

/**
 * What a screen reader is told a chart is, where its caller says nothing: "Chart" and the names of what it shows,
 * as "Chart: Desktop, Mobile", and "Chart" alone where it shows nothing.
 */
internal fun PantrixStrings.chartOf(names: List<String>): String =
    if (names.isEmpty()) chart else named(chart, names.joinToString(listSeparator))

/** What a chart with no value to show writes: [said], in [ink], in the middle of the chart at [middle]. */
internal fun DrawScope.drawNoData(
    writing: ChartWriting,
    said: String,
    ink: Color,
    middle: Offset
) {
    val laid = writing.layout(said)
    val left = (middle.x - laid.size.width / 2f).roundToInt().toFloat()
    val top = (middle.y - laid.size.height / 2f).roundToInt().toFloat()
    drawWords(laid, ink, Offset(left, top))
}

/**
 * [text] as it is written [across] a room, [wide] being how wide a piece of writing is: itself where it fits, and
 * otherwise as many of its first letters as fit with three dots after them, never half of a letter that is written
 * with two. Null where not one letter fits.
 */
internal fun shortenedTo(
    text: String,
    across: Float,
    wide: (String) -> Float
): String? {
    if (wide(text) <= across) return text
    // The most letters that fit: the more of them, the wider, so the first count that fits going down.
    val kept = (text.length - 1 downTo 1).asSequence()
        .map { if (text[it - 1].isHighSurrogate()) it - 1 else it }
        .firstOrNull { it > 0 && wide(text.take(it).trimEnd() + ELLIPSIS) <= across }
    return kept?.let { text.take(it).trimEnd() + ELLIPSIS }
}

/**
 * The words [laid], written at [at] in [ink] on a plate of [fill], most of it: so that they read on a mark of any
 * colour and over a line. The plate reaches a little past the words at their two sides.
 */
internal fun DrawScope.drawOnPlate(
    laid: TextLayoutResult,
    at: Offset,
    ink: Color,
    fill: Color
) {
    drawPlate(laid, at, fill.copy(alpha = PLATE))
    drawWords(laid, ink, at)
}

/**
 * The words [laid], written at [at] in [ink] inside [shape], a fill of [fill] that is cut with a texture: on a patch
 * of the fill's colour, whole, as large as a plate and no larger than the fill, so that the texture's grooves, which
 * are in the colour of what the chart stands on and so often in the words' own, do not cross them.
 */
internal fun DrawScope.drawOnPatch(
    laid: TextLayoutResult,
    at: Offset,
    ink: Color,
    fill: Color,
    shape: Path
) {
    clipPath(shape) { drawPlate(laid, at, fill) }
    drawWords(laid, ink, at)
}

/** A plate of [color] behind the words [laid] written at [at], reaching a little past them at their two sides. */
private fun DrawScope.drawPlate(
    laid: TextLayoutResult,
    at: Offset,
    color: Color
) {
    val pad = PLATE_PAD.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(at.x - pad, at.y),
        size = Size(laid.size.width + pad * 2f, laid.size.height.toFloat()),
        cornerRadius = CornerRadius(pad)
    )
}

/** How much of its fill a plate behind words has, and the room it keeps at their two sides. */
private const val PLATE = 0.8f
private val PLATE_PAD = 3.dp

/** Three dots in one letter: what a name that is cut short ends in. */
private const val ELLIPSIS = "\u2026"
