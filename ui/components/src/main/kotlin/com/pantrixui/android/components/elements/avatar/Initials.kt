package com.pantrixui.android.components.elements.avatar

/**
 * The letters an avatar draws of this text: its first two, as they are written, without the spaces around and
 * between them.
 *
 * A letter is what a reader counts as one, and not one `Char`: a letter with the marks written on it, a character that
 * takes two `Char`s, an emoji with the tone, the look or the other emoji joined to it, a flag. Cutting by `Char`s cut
 * such a letter in half: `"A🚀"` came out as an `A` and a box, and a flag as one boxed letter.
 *
 * It is not a full rule of where letters end (Unicode's, UAX #29). Android's character break iterator has one, but one
 * that changes with the version of Android, and the oldest versions this library runs on cut an emoji from the emoji
 * joined to it and from its skin tone. This keeps together what an avatar is given, the same on every version: marks,
 * pairs, emoji and flags. Syllables written in separate Hangul jamo and conjuncts of Indic consonants are counted by
 * their parts.
 */
internal fun String.firstLetters(): String {
    val written = filterNot { it.isWhitespace() }
    var end = 0
    repeat(MOST_LETTERS) { end = written.endOfTheLetterAt(end) }
    return written.substring(0, end)
}

/** Where the letter that starts at [start] ends: after the marks, the looks and the joined emoji that belong to it. */
private fun String.endOfTheLetterAt(start: Int): Int {
    if (start >= length) return length
    val first = codePointAt(start)
    var end = start + first.charCount()
    // A flag is two regional indicators, each of them two chars.
    if (first in REGIONAL_INDICATORS && end < length && codePointAt(end) in REGIONAL_INDICATORS) {
        end += REGIONAL_INDICATOR_CHARS
    }
    var joined = true
    while (joined && end < length) {
        val next = codePointAt(end)
        joined = next == ZERO_WIDTH_JOINER || next.belongsToTheLetterBeforeIt()
        if (joined) end += next.charCount()
        // A joiner takes what follows it into the letter as well: a person and a laptop are one emoji.
        if (next == ZERO_WIDTH_JOINER && end < length) end += codePointAt(end).charCount()
    }
    return end
}

/**
 * Whether this code point is drawn on or with the letter before it: a mark, a choice of how the letter looks, a skin
 * tone, a part of a flag's tag.
 */
private fun Int.belongsToTheLetterBeforeIt(): Boolean = if (this < SUPPLEMENTARY) {
    toChar().category in MARKS
} else {
    this in SKIN_TONES || this in TAGS || this in LOOKS
}

/** The code point at [index]: two chars where they are a pair, and the one char otherwise. */
private fun String.codePointAt(index: Int): Int {
    val high = this[index]
    val low = getOrNull(index + 1)
    return if (high.isHighSurrogate() && low != null && low.isLowSurrogate()) {
        SUPPLEMENTARY + ((high - Char.MIN_HIGH_SURROGATE) shl HIGH_SHIFT) + (low - Char.MIN_LOW_SURROGATE)
    } else {
        high.code
    }
}

/** How many chars this code point is written in. */
private fun Int.charCount(): Int = if (this >= SUPPLEMENTARY) 2 else 1

/** More than two letters do not fit an avatar at the size its style sets them in. */
private const val MOST_LETTERS = 2

/** The first code point that is written in two chars. */
private const val SUPPLEMENTARY = 0x10000
private const val HIGH_SHIFT = 10

/** Joins the emoji on its two sides into one: U+200D. */
private const val ZERO_WIDTH_JOINER = 0x200D
private const val REGIONAL_INDICATOR_CHARS = 2

/** The letters two of which make a flag: the regional indicators, from A to Z. */
private const val FIRST_REGIONAL_INDICATOR = 0x1F1E6
private const val LAST_REGIONAL_INDICATOR = 0x1F1FF
private val REGIONAL_INDICATORS = FIRST_REGIONAL_INDICATOR..LAST_REGIONAL_INDICATOR

/** The skin tones an emoji of a person or a hand is followed by, from the lightest to the darkest. */
private const val LIGHTEST_SKIN_TONE = 0x1F3FB
private const val DARKEST_SKIN_TONE = 0x1F3FF
private val SKIN_TONES = LIGHTEST_SKIN_TONE..DARKEST_SKIN_TONE

/** The invisible letters a flag of a part of a country is spelled in, after a black flag, and what ends them. */
private const val FIRST_TAG = 0xE0020
private const val LAST_TAG = 0xE007F
private val TAGS = FIRST_TAG..LAST_TAG

/** The variation selectors past the first sixteen, which are marks and covered by [MARKS]. */
private const val FIRST_LOOK = 0xE0100
private const val LAST_LOOK = 0xE01EF
private val LOOKS = FIRST_LOOK..LAST_LOOK

/**
 * What is written on or around a letter: accents and dots, the box of a keycap, and the selectors that say whether a
 * character is drawn as text or as an emoji.
 */
private val MARKS = setOf(
    CharCategory.NON_SPACING_MARK,
    CharCategory.ENCLOSING_MARK,
    CharCategory.COMBINING_SPACING_MARK
)
