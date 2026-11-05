package com.pantrixui.android.components

import com.pantrixui.android.components.elements.avatar.firstLetters
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The letters an avatar keeps of what it is given: two, counted as a reader counts them and not by chars, as they are
 * written, without the spaces around and between them.
 */
@RunWith(RobolectricTestRunner::class)
class InitialsTest {
    @Test
    fun two_letters_are_kept_as_they_are_written() {
        assertEquals("ik", "ik".firstLetters())
        assertEquals("Ad", "Ada".firstLetters())
        assertEquals("A", "A".firstLetters())
        assertEquals("", "".firstLetters())
    }

    @Test
    fun spaces_are_not_letters() {
        assertEquals("Ad", " Ada Lovelace ".firstLetters())
        assertEquals("AL", "A L".firstLetters())
        assertEquals("AL", "A\tL".firstLetters())
        assertEquals("AL", "A${NO_BREAK_SPACE}L".firstLetters())
        assertEquals("AL", " \n A \n L \n ".firstLetters())
        assertEquals("", "   ".firstLetters())
    }

    /** A letter and its marks can be written apart: Vietnamese names often are, and Turkish ones at times. */
    @Test
    fun a_letter_with_the_marks_written_on_it_is_one_letter() {
        val s = "S$CEDILLA"
        val u = "u$DIAERESIS"
        assertEquals(s + u, "$s${u}z".firstLetters())
        assertEquals("${s}A", "${s}AB".firstLetters())
        // Two marks on one letter, as a vowel with a tone has.
        val e = "e$CIRCUMFLEX$ACUTE"
        assertEquals("${e}n", "${e}ng".firstLetters())
        // A mark that takes room of its own beside its letter, as the vowels of Devanagari do.
        val ka = text(DEVANAGARI_KA, DEVANAGARI_AA)
        assertEquals("${ka}A", "${ka}AB".firstLetters())
    }

    @Test
    fun a_character_written_in_two_chars_is_one_letter() {
        val a = text(SCRIPT_A)
        val b = text(SCRIPT_A + 1)
        assertEquals(a + b, (a + b + a).firstLetters())
        assertEquals("A$ROCKET", "A${ROCKET}x".firstLetters())
        assertEquals("${ROCKET}A", "${ROCKET}Ax".firstLetters())
        assertEquals(ROCKET + ROCKET, (ROCKET + ROCKET + ROCKET).firstLetters())
    }

    @Test
    fun an_emoji_joined_to_another_is_one_letter() {
        val technologist = text(WOMAN, JOINER, LAPTOP)
        val family = text(MAN, JOINER, WOMAN, JOINER, GIRL)
        assertEquals("${technologist}x", "${technologist}xy".firstLetters())
        assertEquals("x$technologist", "x${technologist}y".firstLetters())
        assertEquals(family + technologist, (family + technologist + family).firstLetters())
    }

    @Test
    fun an_emoji_with_a_skin_tone_or_a_look_is_one_letter() {
        val thumb = text(THUMBS_UP, MEDIUM_SKIN)
        val light = text(THUMBS_UP, LIGHTEST_SKIN)
        val dark = text(THUMBS_UP, DARKEST_SKIN)
        assertEquals(light + dark, (light + dark + thumb).firstLetters())
        // The emoji before the lightest tone and the one after the darkest are emoji of their own.
        val amphora = text(LIGHTEST_SKIN - 1)
        val rat = text(DARKEST_SKIN + 1)
        assertEquals(text(THUMBS_UP) + amphora, (text(THUMBS_UP) + amphora + "A").firstLetters())
        assertEquals(text(THUMBS_UP) + rat, (text(THUMBS_UP) + rat + "A").firstLetters())
        val heart = text(HEAVY_HEART, EMOJI_LOOK)
        val keycap = text('1'.code, EMOJI_LOOK, KEYCAP)
        assertEquals("${thumb}o", "${thumb}ok".firstLetters())
        assertEquals("${heart}a", "${heart}ab".firstLetters())
        assertEquals("${keycap}2", "${keycap}23".firstLetters())
        // A technologist with a skin tone: a person, a tone, a joiner and a laptop, seven chars and one letter.
        val technologist = text(WOMAN, MEDIUM_SKIN, JOINER, LAPTOP)
        assertEquals(technologist + thumb, (technologist + thumb + heart).firstLetters())
    }

    /** A selector past the first sixteen picks one of the forms an ideograph is written in: names are written so. */
    @Test
    fun an_ideograph_with_a_chosen_form_is_one_letter() {
        val chosen = text(IDEOGRAPH, FIRST_FORM)
        val other = text(IDEOGRAPH, LAST_FORM)
        assertEquals("${chosen}A", "${chosen}AB".firstLetters())
        assertEquals(chosen + other, (chosen + other + chosen).firstLetters())
        // What comes before the selectors in Unicode, and after them, is a character of its own.
        listOf(FIRST_FORM - 1, LAST_FORM + 1).forEach { codePoint ->
            val beside = text(codePoint)
            assertEquals(text(IDEOGRAPH) + beside, (text(IDEOGRAPH) + beside + "A").firstLetters())
        }
    }

    /** Cut by chars, a flag was half of one of its two letters: an empty box. Cut by code points, one boxed letter. */
    @Test
    fun a_flag_is_one_letter() {
        val turkey = text(INDICATOR_T, INDICATOR_R)
        val germany = text(INDICATOR_D, INDICATOR_E)
        assertEquals(turkey, turkey.firstLetters())
        assertEquals(turkey + germany, (turkey + germany + turkey).firstLetters())
        assertEquals("${turkey}A", "${turkey}AB".firstLetters())
        // The first and the last of the letters a flag is made of, at either end of one.
        val azerbaijan = text(INDICATOR_A, INDICATOR_Z)
        val southAfrica = text(INDICATOR_Z, INDICATOR_A)
        assertEquals("${azerbaijan}A", "${azerbaijan}AB".firstLetters())
        assertEquals("${southAfrica}A", "${southAfrica}AB".firstLetters())
        // A flag of a part of a country: a black flag and the invisible letters of its name.
        val england = text(BLACK_FLAG, TAG_G, TAG_B, TAG_E, TAG_N, TAG_G, TAG_END)
        assertEquals("${england}A", "${england}AB".firstLetters())
        // The first of those letters is a space, and what comes before it or after the last is no letter of a flag.
        val spaced = text(BLACK_FLAG, FIRST_TAG, TAG_END)
        assertEquals("${spaced}A", "${spaced}AB".firstLetters())
        listOf(FIRST_TAG - 1, TAG_END + 1).forEach { codePoint ->
            val beside = text(codePoint)
            assertEquals(text(BLACK_FLAG) + beside, (text(BLACK_FLAG) + beside + "A").firstLetters())
        }
    }

    /** Text that follows no rule is kept as it is, to the char: nothing is dropped and nothing fails. */
    @Test
    fun what_is_not_well_formed_is_cut_without_failing() {
        val half = text(HIGH_HALF)
        val tail = text(LOW_HALF)
        assertEquals("A$half", "A$half".firstLetters())
        assertEquals("${half}A", "${half}AB".firstLetters())
        assertEquals("${tail}A", "${tail}AB".firstLetters())
        // The second half of a pair after a character that is no first half: two characters, and not a pair.
        val wide = text(FULLWIDTH_A)
        assertEquals(wide + tail, "$wide${tail}B".firstLetters())
        // A mark with no letter before it is a letter by itself, and a joiner with nothing after it joins nothing.
        assertEquals("${CEDILLA}A", "${CEDILLA}AB".firstLetters())
        val joiner = text(JOINER)
        assertEquals("A$joiner", "A$joiner".firstLetters())
        assertEquals("A${joiner}BC", "A${joiner}BCD".firstLetters())
        // One letter of a flag, and then a letter that is not the other.
        val indicator = text(INDICATOR_T)
        assertEquals("${indicator}A", "${indicator}AB".firstLetters())
        val flagAndAHalf = text(INDICATOR_T, INDICATOR_R, INDICATOR_D)
        assertEquals(flagAndAHalf, "${flagAndAHalf}A".firstLetters())
        assertEquals("A$indicator", "A$indicator".firstLetters())
        // A letter takes no part of a flag that comes after it.
        assertEquals("A$indicator", "A${indicator}B".firstLetters())
        assertEquals(indicator + ROCKET, "$indicator${ROCKET}A".firstLetters())
        // The character before the first of a flag's letters, and the one after the last of them.
        val before = text(INDICATOR_A - 1)
        val after = text(INDICATOR_Z + 1)
        assertEquals(before + after, "$before${after}A".firstLetters())
        assertEquals(indicator + before, "$indicator${before}A".firstLetters())
        assertEquals(indicator + after, "$indicator${after}A".firstLetters())
    }
}

/** The text these code points spell, each of them in one char or in two. */
private fun text(vararg codePoints: Int): String = buildString {
    codePoints.forEach { codePoint ->
        if (codePoint < SUPPLEMENTARY) {
            append(Char(codePoint))
        } else {
            val offset = codePoint - SUPPLEMENTARY
            append(Char.MIN_HIGH_SURROGATE + (offset shr HALF_BITS))
            append(Char.MIN_LOW_SURROGATE + (offset and LOW_MASK))
        }
    }
}

private const val SUPPLEMENTARY = 0x10000
private const val HALF_BITS = 10
private const val LOW_MASK = 0x3FF

private val NO_BREAK_SPACE = Char(0xA0)

/** Marks that are written after the letter they belong on. */
private val CEDILLA = Char(0x327)
private val DIAERESIS = Char(0x308)
private val CIRCUMFLEX = Char(0x302)
private val ACUTE = Char(0x301)

/** A consonant of Devanagari, and the vowel that is written after it and belongs to it. */
private const val DEVANAGARI_KA = 0x915
private const val DEVANAGARI_AA = 0x93E

/** A capital A as wide as an ideograph: a character past the halves of pairs, in one char. */
private const val FULLWIDTH_A = 0xFF21

/** A mathematical script capital A: the letter after it is a B. */
private const val SCRIPT_A = 0x1D49C
private val ROCKET = text(0x1F680)

private const val JOINER = 0x200D
private const val MAN = 0x1F468
private const val WOMAN = 0x1F469
private const val GIRL = 0x1F467
private const val LAPTOP = 0x1F4BB
private const val THUMBS_UP = 0x1F44D
private const val LIGHTEST_SKIN = 0x1F3FB
private const val MEDIUM_SKIN = 0x1F3FD
private const val DARKEST_SKIN = 0x1F3FF
private const val HEAVY_HEART = 0x2764

/** The selector that asks for a character's emoji look, and the box a keycap is drawn in. */
private const val EMOJI_LOOK = 0xFE0F
private const val KEYCAP = 0x20E3

/** Regional indicators: two of them are a country's flag. */
private const val INDICATOR_A = 0x1F1E6
private const val INDICATOR_D = 0x1F1E9
private const val INDICATOR_E = 0x1F1EA
private const val INDICATOR_R = 0x1F1F7
private const val INDICATOR_T = 0x1F1F9
private const val INDICATOR_Z = 0x1F1FF

/** An ideograph of a name, and the first and the last of the selectors that pick one of its forms. */
private const val IDEOGRAPH = 0x845B
private const val FIRST_FORM = 0xE0100
private const val LAST_FORM = 0xE01EF

private const val BLACK_FLAG = 0x1F3F4
private const val FIRST_TAG = 0xE0020
private const val TAG_B = 0xE0062
private const val TAG_E = 0xE0065
private const val TAG_G = 0xE0067
private const val TAG_N = 0xE006E
private const val TAG_END = 0xE007F

/** The two halves of a character of two chars, each without the other. */
private const val HIGH_HALF = 0xD83D
private const val LOW_HALF = 0xDE80
