package com.pantrixui.android.components.chart.export

/**
 * The byte Helvetica is asked for [letter] by: its own code for the letters of ASCII and of Latin-1, the code this
 * file gives the six letters Turkish adds, a few signs of punctuation, and null for any other letter.
 */
internal fun helveticaCode(letter: Char): Int? = when (letter.code) {
    in ASCII_FROM..ASCII_TO, in LATIN_FROM..LATIN_TO -> letter.code
    else -> OTHER_LETTERS[letter]
}

/** How wide Helvetica draws [letter], in thousandths of the type's size. */
internal fun helveticaWidth(letter: Char): Int = when (val code = letter.code) {
    in ASCII_FROM..ASCII_TO -> ASCII_WIDTHS[code - ASCII_FROM]
    in LATIN_FROM..LATIN_TO -> LATIN_WIDTHS[code - LATIN_FROM]
    else -> OTHER_WIDTHS[letter] ?: USUAL_WIDTH
}

/** How wide Helvetica writes [text] at the size [size], in its bold where [bold] says so. */
internal fun helveticaWide(
    text: String,
    size: Float,
    bold: Boolean = false
): Float = text.sumOf { helveticaWidth(it) } * size / EM * (if (bold) BOLDER else 1f)

/** The six letters Turkish adds to Latin-1, at codes Windows' encoding leaves empty or gives to a rare sign. */
internal const val TURKISH_LETTERS = "129 /Gbreve 136 /scedilla 141 /gbreve 143 /Idotaccent /dotlessi 157 /Scedilla"

@Suppress("MagicNumber") // The codes of an encoding.
private val OTHER_LETTERS: Map<Char, Int> = mapOf(
    '\u011E' to 129,
    '\u015F' to 136,
    '\u011F' to 141,
    '\u0130' to 143,
    '\u0131' to 144,
    '\u015E' to 157,
    '\u20AC' to 128,
    '\u2026' to 133,
    '\u2018' to 145,
    '\u2019' to 146,
    '\u201C' to 147,
    '\u201D' to 148,
    '\u2022' to 149,
    '\u2013' to 150,
    '\u2014' to 151,
    '\u2122' to 153
)

@Suppress("MagicNumber") // The widths of a typeface.
private val OTHER_WIDTHS: Map<Char, Int> = mapOf(
    '\u011E' to 778,
    '\u015F' to 500,
    '\u011F' to 556,
    '\u0130' to 278,
    '\u0131' to 278,
    '\u015E' to 667,
    '\u20AC' to 556,
    '\u2026' to 1000,
    '\u2018' to 222,
    '\u2019' to 222,
    '\u201C' to 333,
    '\u201D' to 333,
    '\u2022' to 350,
    '\u2013' to 556,
    '\u2014' to 1000,
    '\u2122' to 1000
)

/**
 * Helvetica's widths for the letters from the space to the tilde, as its metrics give them: sixteen to a line, in
 * the order of their codes.
 *
 * These and the widths under them were compared with another Helvetica's: all but three are the same. The plus and
 * minus, the micro sign and the division sign are 549, 576 and 549 there; here they are as wide as Adobe's metrics
 * have them.
 */
private val ASCII_WIDTHS: List<Int> = widths(
    "278 278 355 556 556 889 667 191 333 333 389 584 278 333 278 278 " +
        "556 556 556 556 556 556 556 556 556 556 278 278 584 584 584 556 " +
        "1015 667 667 722 722 667 611 778 722 278 500 667 556 833 722 778 " +
        "667 778 722 667 611 722 667 944 667 667 611 278 278 278 469 556 " +
        "333 556 556 500 556 556 278 556 556 222 222 500 222 833 556 556 " +
        "556 556 333 500 278 556 500 722 500 500 500 334 260 334 584"
)

/** And for the letters of Latin-1, from the space that does not break to the y with two dots. */
private val LATIN_WIDTHS: List<Int> = widths(
    "278 333 556 556 556 556 260 556 333 737 370 556 584 333 737 333 " +
        "400 584 333 333 333 556 537 278 333 333 365 556 834 834 834 611 " +
        "667 667 667 667 667 667 1000 722 667 667 667 667 278 278 278 278 " +
        "722 722 778 778 778 778 778 584 778 722 722 722 722 667 667 611 " +
        "556 556 556 556 556 556 889 500 556 556 556 556 278 278 278 278 " +
        "556 556 556 556 556 556 556 584 611 556 556 556 556 500 556 500"
)

/** A row of widths as it is written: numbers with a space between them. */
private fun widths(written: String): List<Int> = written.split(' ').map(String::toInt)

private const val ASCII_FROM = 32
private const val ASCII_TO = 126
private const val LATIN_FROM = 160
private const val LATIN_TO = 255

/** What a letter with no width of its own is taken to be as wide as: a digit. */
private const val USUAL_WIDTH = 556

/** A type's widths are told in thousandths of its size. */
private const val EM = 1000f

/** How much wider than Helvetica its bold is, on the whole: measured over its letters and its digits. */
private const val BOLDER = 1.04f
