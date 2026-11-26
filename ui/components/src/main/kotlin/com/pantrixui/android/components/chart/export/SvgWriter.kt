package com.pantrixui.android.components.chart.export

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/**
 * This picture as an SVG file: its lines and shapes as paths, its words as text. The file is as large as the
 * picture is in the units its [VectorPicture.scale] gives, and whatever opens it draws it sharp at any size.
 *
 * Words are written as text, in a sans-serif typeface of whatever opens the file, which is not the typeface they
 * were measured in where the picture was drawn: each line stands in the middle of the room it had there, as wide
 * as that typeface makes it.
 */
internal fun VectorPicture.toSvg(): String {
    val out = SvgText()
    val wide = num(width / scale)
    val tall = num(height / scale)
    out.line(
        "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"$wide\" height=\"$tall\" viewBox=\"0 0 $wide $tall\">"
    )
    out.line("<g transform=\"scale(${num(1f / scale, places = SCALE_PLACES)})\">")
    // What is cut off and what is turned lasts until the save before it is undone: a group for each, closed there.
    val open = ArrayList<Int>().apply { add(0) }
    steps.forEach { step ->
        when (step) {
            Save -> {
                open += 0
            }

            Restore -> {
                if (open.size > 1) repeat(open.removeAt(open.lastIndex)) { out.line("</g>") }
            }

            is Turn -> {
                out.line("<g transform=\"matrix(${step.written()})\">")
                open[open.lastIndex]++
            }

            is Cut -> {
                val id = out.define { name -> "<clipPath id=\"$name\"><path d=\"${step.path.written()}\"/></clipPath>" }
                out.line("<g clip-path=\"url(#$id)\">")
                open[open.lastIndex]++
            }

            is Filled -> {
                out.line(step.written(out))
            }

            is Stroked -> {
                out.line(step.written())
            }

            is Words -> {
                out.line(step.written())
            }
        }
    }
    repeat(open.sum()) { out.line("</g>") }
    out.line("</g>")
    out.line("</svg>")
    return out.whole()
}

/** The lines of an SVG file, and what they refer to by a name: kept apart, and written before them. */
private class SvgText {
    private val body = StringBuilder()
    private val named = ArrayList<String>()

    fun line(text: String) {
        body.append(text).append('\n')
    }

    /** Keeps what [make] writes for a name of this file's own, and gives the name. */
    fun define(make: (String) -> String): String {
        val name = "p${named.size + 1}"
        named += make(name)
        return name
    }

    /** The file: its first line, what the rest refers to, and the rest. */
    fun whole(): String {
        val lines = body.toString()
        if (named.isEmpty()) return lines
        val first = lines.indexOf('\n') + 1
        val told = "<defs>\n" + named.joinToString("\n") + "\n</defs>\n"
        return lines.substring(0, first) + told + lines.substring(first)
    }
}

private fun Turn.written(): String = listOf(a, b, c, d, e, f).joinToString(" ") { num(it, places = SCALE_PLACES) }

private fun Filled.written(out: SvgText): String {
    val rule = if (evenOdd) " fill-rule=\"evenodd\"" else ""
    val paint = when (ink) {
        is Flat -> {
            ink.color.written("fill")
        }

        is Fade -> {
            val id = out.define { name -> ink.written(name) }
            "fill=\"url(#$id)\""
        }
    }
    return "<path d=\"${path.written()}\" $paint$rule/>"
}

/** A run of colours as a gradient along a line, with a stop at each colour. */
private fun Fade.written(name: String): String {
    val spread = if (mirrored) "reflect" else "pad"
    val stops = colors.mapIndexed { index, color ->
        val at = if (colors.size > 1) index.toFloat() / (colors.size - 1) else 0f
        "<stop offset=\"${num(at)}\" ${color.written("stop")}/>"
    }
    val line = "x1=\"${num(from.x)}\" y1=\"${num(from.y)}\" x2=\"${num(to.x)}\" y2=\"${num(to.y)}\""
    return "<linearGradient id=\"$name\" gradientUnits=\"userSpaceOnUse\" $line spreadMethod=\"$spread\">" +
        stops.joinToString("") + "</linearGradient>"
}

private fun Stroked.written(): String {
    val ends = when (cap) {
        StrokeCap.Round -> " stroke-linecap=\"round\""
        StrokeCap.Square -> " stroke-linecap=\"square\""
        else -> ""
    }
    val corners = when (join) {
        StrokeJoin.Round -> " stroke-linejoin=\"round\""
        StrokeJoin.Bevel -> " stroke-linejoin=\"bevel\""
        else -> ""
    }
    val broken = dash?.let { " stroke-dasharray=\"${it.joinToString(" ") { part -> num(part) }}\"" }.orEmpty()
    return "<path d=\"${path.written()}\" fill=\"none\" ${color.written("stroke")} " +
        "stroke-width=\"${num(width)}\"$ends$corners$broken/>"
}

private fun Words.written(): String {
    val heavy = if (bold) " font-weight=\"600\"" else ""
    val type = "font-family=\"$TYPEFACE\" font-size=\"${num(size)}\"$heavy text-anchor=\"middle\""
    val middle = num(x + width / 2f)
    return "<text x=\"$middle\" y=\"${num(baseline)}\" $type ${color.written("fill")}>${escaped(text)}</text>"
}

/** A path as SVG writes one: a letter for each step, and the points it goes by. */
internal fun VectorPath.written(): String = steps.joinToString(" ") { step ->
    when (step) {
        is MoveTo -> "M${num(step.x)} ${num(step.y)}"
        is LineTo -> "L${num(step.x)} ${num(step.y)}"
        is CurveTo -> "C" + listOf(step.x1, step.y1, step.x2, step.y2, step.x, step.y).joinToString(" ") { num(it) }
        ClosePath -> "Z"
    }
}

/**
 * This colour as the attribute [what] of an SVG element (`fill`, `stroke`, or `stop` for a gradient's stop), with
 * how much of it there is where it is not all there.
 */
private fun Color.written(what: String): String {
    val hex = listOf(red, green, blue).joinToString("") { part ->
        (part * BYTE).roundToInt().coerceIn(0, BYTE).toString(HEX).padStart(2, '0')
    }
    val name = if (what == "stop") "stop-color" else what
    val faint = if (alpha < 1f) " $what-opacity=\"${num(alpha, places = SCALE_PLACES)}\"" else ""
    return "$name=\"#$hex\"$faint"
}

/** [text] with the five signs that mean something to XML written as what stands for them. */
internal fun escaped(text: String): String = buildString {
    text.forEach { letter ->
        when (letter) {
            '&' -> append("&amp;")
            '<' -> append("&lt;")
            '>' -> append("&gt;")
            '"' -> append("&quot;")
            '\'' -> append("&apos;")
            else -> append(letter)
        }
    }
}

/**
 * [value] as a file writes a number: with [places] digits after the point at the most, no noughts at its end, no
 * point with nothing after it, and never as a power of ten. Kotlin's own writing of a float has all three, five as
 * `5.0` and a millionth as `1.0E-6`.
 */
internal fun num(
    value: Float,
    places: Int = 2
): String {
    if (value.isNaN() || value.isInfinite()) return "0"
    var unit = 1L
    repeat(places) { unit *= TEN }
    val whole = (abs(value.toDouble()) * unit).roundToLong()
    val before = whole / unit
    val after = (whole % unit).toString().padStart(places, '0').trimEnd('0')
    val sign = if (value < 0f && whole != 0L) "-" else ""
    return if (after.isEmpty()) "$sign$before" else "$sign$before.$after"
}

/** What an SVG's words are written in: the reader's own sans-serif. */
private const val TYPEFACE = "Helvetica, Arial, sans-serif"

/** How many digits after the point a scale and a share of a colour keep: more than a place on the page needs. */
private const val SCALE_PLACES = 5
private const val BYTE = 255
private const val HEX = 16
private const val TEN = 10L
