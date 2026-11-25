package com.pantrixui.android.components

import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.pantrixui.android.components.elements.autotext.largestThatFits
import com.pantrixui.android.components.elements.autotext.lineShare
import com.pantrixui.android.components.elements.autotext.smallestShare
import com.pantrixui.android.components.elements.autotext.withALineOfItsSize
import com.pantrixui.android.components.inputs.textfield.FitLines
import com.pantrixui.android.components.inputs.textfield.fittedSize
import com.pantrixui.android.components.inputs.textfield.lowEnough
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * The size a text is set in to fit its room: the largest that fits, from its own size down to the smallest it may
 * get. On one line it is found from the widths of the text, whatever they do between the two sizes. On several it is
 * found by asking whether the text fits, and the lines are made as much closer as the text is smaller.
 */
@RunWith(RobolectricTestRunner::class)
class TextFitTest {
    @Test
    fun a_text_that_fits_keeps_its_size() {
        assertEquals(LARGEST, sizeFor(room = WIDTH_AT_LARGEST))
        assertEquals(LARGEST, sizeFor(room = WIDTH_AT_LARGEST * 2))
    }

    @Test
    fun a_text_too_wide_is_set_in_the_size_that_makes_it_as_wide_as_its_room() {
        assertEquals(LARGEST * 0.75f, sizeFor(room = WIDTH_AT_LARGEST * 3 / 4))
        assertEquals(LARGEST * HALF, sizeFor(room = WIDTH_AT_LARGEST / 2))
    }

    @Test
    fun a_text_too_long_for_its_smallest_size_is_set_in_the_smallest() {
        assertEquals(LARGEST * HALF, sizeFor(room = WIDTH_AT_LARGEST / 4))
        assertEquals(LARGEST * HALF, sizeFor(room = 1))
    }

    /** A box that was not measured yet, or has no end, has no room to fit a text to. */
    @Test
    fun with_no_room_to_go_by_a_text_keeps_its_size() {
        assertEquals(LARGEST, sizeFor(room = -1))
        assertEquals(LARGEST, sizeFor(room = 0))
    }

    /**
     * Letters are whole pixels wide in some sizes and not in others, and have room between them that does not shrink
     * with them: a text in half its size can be more than half as wide. The size is taken down until the text fits.
     */
    @Test
    fun a_text_wider_than_its_size_calls_for_is_taken_down_until_it_fits() {
        val room = WIDTH_AT_LARGEST / 2
        val stubborn = { size: TextUnit -> ceil(PIXELS_PER_SP * size.value) + ROOM_THAT_DOES_NOT_SHRINK }
        val size = fittedSize(LARGEST, HALF / 2, room, stubborn(LARGEST), stubborn)
        assertTrue(stubborn(size) <= room, "the text is ${stubborn(size)} wide at $size, in a room of $room")
        assertTrue(size.value > LARGEST.value * NEARLY_HALF, "the text is set in $size, smaller than it need be")
    }

    /**
     * Where each letter is a whole number of pixels wide, a text gets narrower a letter's pixel at a time, and no size
     * makes it exactly as wide as its room. The first size that fits is the one: the text is short of its room in it,
     * and is not made larger again to fill the room, which would put it past the room's end.
     */
    @Test
    fun letters_that_are_whole_pixels_wide_leave_a_text_short_of_its_room_and_never_past_it() {
        val inWholePixels = { size: TextUnit -> LETTERS * floor(PIXELS_PER_LETTER_PER_SP * size.value) }
        val size = fittedSize(LARGEST, HALF / 2, HALF_ROOM, inWholePixels(LARGEST), inWholePixels)
        val width = inWholePixels(size)
        assertTrue(width <= HALF_ROOM, "the text is $width wide at $size, in a room of $HALF_ROOM")
        assertTrue(width > HALF_ROOM - LETTERS, "the text is $width wide at $size, more than a pixel a letter short")
    }

    /** The sizes that are tried are few, and the last of them is not under the smallest either. */
    @Test
    fun a_text_that_no_size_makes_fit_is_not_set_under_its_smallest() {
        val smallest = HALF - A_LITTLE
        val size = fittedSize(LARGEST, smallest, HALF_ROOM, WIDTH_AT_LARGEST.toFloat()) { HALF_ROOM + 1f }
        assertTrue(size.value >= LARGEST.value * smallest, "the text is set in $size, under its smallest")
        assertTrue(size.value < LARGEST.value * HALF, "the text is set in $size, and no smaller size was tried")
    }

    /**
     * A text that wraps fits or does not, and says nothing of how far off it is: the sizes between its smallest and
     * its largest are halved until the largest that fits is near enough.
     */
    @Test
    fun the_largest_size_that_fits_is_found_between_the_smallest_and_the_largest() {
        listOf(0.26f, HALF, 0.731f, 0.99f).forEach { share ->
            val limit = LARGEST.value * share
            val size = largestThatFits(LARGEST, QUARTER) { it.value <= limit }.value
            assertTrue(size <= limit, "a text that fits up to $limit is set in $size")
            assertTrue(size > limit - NEAR_ENOUGH, "a text that fits up to $limit is set in $size, too small")
        }
    }

    @Test
    fun a_text_that_fits_in_its_largest_size_is_asked_about_no_other() {
        val asked = mutableListOf<TextUnit>()
        assertEquals(LARGEST, largestThatFits(LARGEST, HALF) { asked.add(it) })
        assertEquals(listOf(LARGEST), asked)
    }

    /** A smallest size that is the largest, or more, leaves no smaller size to try: the text is not even asked. */
    @Test
    fun a_text_that_may_not_shrink_keeps_its_size_and_is_not_asked() {
        listOf(1f, 2f).forEach { share ->
            var asked = 0
            val size = largestThatFits(LARGEST, share) {
                asked++
                false
            }
            assertEquals(LARGEST, size)
            assertEquals(0, asked, "how often a text that may get no smaller than $share of its size was asked")
        }
    }

    @Test
    fun a_text_that_fits_in_no_size_is_set_in_its_smallest() {
        assertEquals(LARGEST * HALF, largestThatFits(LARGEST, HALF) { false })
    }

    /**
     * No smallest size is no end to the shrinking: a size that fits is found however small it is. Where none of
     * those tried fits, the text is in the smallest that was tried, and not in a size of nothing.
     */
    @Test
    fun a_text_with_no_smallest_size_is_set_as_small_as_it_takes() {
        listOf(0f, -1f).forEach { none ->
            val size = largestThatFits(LARGEST, none) { it.value <= 1f }.value
            assertTrue(size <= 1f && size > 1f - NEAR_ENOUGH, "a text that fits up to 1 sp is set in $size")
            val asked = mutableListOf<TextUnit>()
            val smallest = largestThatFits(LARGEST, none) {
                asked.add(it)
                false
            }
            assertTrue(smallest.value > 0f, "a text that fits in no size is set in $smallest")
            assertEquals(asked.minOf { it.value }, smallest.value)
        }
    }

    /**
     * The smallest size is a share of the largest: one in em is the share, and one in sp is taken against a largest
     * in sp. It is never more than all of it, and against a size in no unit of its own there is no share to take.
     */
    @Test
    fun the_smallest_size_is_a_share_of_the_largest() {
        assertEquals(HALF, smallestShare(16.sp, LARGEST))
        assertEquals(HALF, smallestShare(HALF.em, LARGEST))
        assertEquals(1f, smallestShare(64.sp, LARGEST))
        assertEquals(1f, smallestShare(2.em, LARGEST))
        assertEquals(1f, smallestShare(16.sp, 2.em))
        assertEquals(1f, smallestShare(TextUnit.Unspecified, LARGEST))
        assertEquals(0f, smallestShare(0.sp, LARGEST))
        assertTrue(smallestShare((-1).sp, LARGEST) < 0f)
    }

    /**
     * A line's height as a share of its size is never a hair over the line: Android rounds a line's height up to a
     * whole pixel, and a hair over 42 pixels would be 43. It is the same line once rounded, in every role of the
     * theme's type and at the densities phones have.
     */
    @Test
    fun a_line_s_share_of_its_size_is_never_more_than_the_line() {
        TYPE.forEach { (size, line) ->
            DENSITIES.forEach { density ->
                val sizePx = size * density
                val linePx = line * density
                val set = lineShare(linePx, sizePx) * sizePx
                assertTrue(set <= linePx, "a line of $linePx is set $set tall, in a size of $sizePx")
                assertEquals(ceil(linePx), ceil(set), "a line of $linePx in a size of $sizePx, in whole pixels")
                assertTrue(linePx - set < A_HAIR, "a line of $linePx is set $set tall, in a size of $sizePx")
            }
        }
    }

    @Test
    fun a_line_height_in_sp_becomes_a_share_of_the_size_and_any_other_is_left_as_it_is() {
        with(Density(UNEVEN_DENSITY)) {
            val lined = withALineOfItsSize(TextStyle(fontSize = 12.sp, lineHeight = 16.sp))
            assertTrue(lined.lineHeight.isEm, "the line height is ${lined.lineHeight}")
            assertEquals(12.sp, lined.fontSize)
            assertEquals(ceil(16.sp.toPx()), ceil(lined.lineHeight.value * 12.sp.toPx()))
            val left = listOf(
                TextStyle(fontSize = 12.sp),
                TextStyle(fontSize = 12.sp, lineHeight = 1.5.em),
                TextStyle(fontSize = 2.em, lineHeight = 16.sp),
                TextStyle(fontSize = 0.sp, lineHeight = 16.sp),
                TextStyle(lineHeight = 16.sp)
            )
            left.forEach { style -> assertEquals(style, withALineOfItsSize(style)) }
        }
    }

    /**
     * Where fonts are scaled up, Android keeps the share of its size that a style gives its line, and not the height
     * the scale gives a line height in sp: the share is then the style's own, its line height over its size.
     */
    @Test
    fun where_fonts_are_scaled_up_the_line_s_share_is_the_style_s_own() {
        val style = TextStyle(fontSize = 9.sp, lineHeight = 10.sp)
        val shareAt = { density: Density -> with(density) { withALineOfItsSize(style).lineHeight.value } }
        val atItsSize = shareAt(Density(THREE_TO_THE_DP))
        val scaledUp = shareAt(Density(THREE_TO_THE_DP, fontScale = 1.3f))
        // The pixels' own share is a hair under the style's in this style, at three pixels to the dp.
        assertEquals(lineShare(30f, 27f), atItsSize)
        assertEquals(10f / 9f, scaledUp, A_HAIR)
        assertTrue(atItsSize < scaledUp, "the share at the style's size is $atItsSize, and scaled up $scaledUp")
    }

    /**
     * A field's lines are one, or from a least to a most, whichever of its overloads names them. Foundation's text
     * field is told of one line or of no limit: it would count a limit in the size the text is set in, so the limit
     * is kept by the text's place.
     */
    @Test
    fun a_field_s_lines_are_one_or_from_a_least_to_a_most() {
        assertEquals(FitLines.One, FitLines.of(TextFieldLineLimits.SingleLine))
        assertEquals(FitLines(single = false, min = 2, max = 5), FitLines.of(TextFieldLineLimits.MultiLine(2, 5)))
        assertEquals(FitLines(single = false, min = 1, max = Int.MAX_VALUE), FitLines.of(TextFieldLineLimits.Default))
        assertEquals(FitLines(single = false, min = 2, max = 5), FitLines.of(singleLine = false, 2, 5))
        // One line is one line, whatever else is said of its lines.
        assertEquals(FitLines.One, FitLines.of(singleLine = true, minLines = 3, maxLines = 2))
        assertEquals(TextFieldLineLimits.SingleLine, FitLines.One.limits)
        val told = FitLines.of(TextFieldLineLimits.MultiLine(2, 5)).limits as TextFieldLineLimits.MultiLine
        assertEquals(1 to Int.MAX_VALUE, told.minHeightInLines to told.maxHeightInLines)
    }

    @Test
    fun the_least_of_several_lines_is_at_least_one_and_no_more_than_the_most() {
        assertFailsWith<IllegalArgumentException> { FitLines.of(singleLine = false, minLines = 3, maxLines = 2) }
        assertFailsWith<IllegalArgumentException> { FitLines.of(singleLine = false, minLines = 0, maxLines = 2) }
        assertEquals(FitLines(single = false, min = 2, max = 2), FitLines.of(singleLine = false, 2, 2))
    }

    /**
     * A line that fits its width is set smaller still where its place is lower than it: in the largest size in which
     * it is no taller than the place. A line that is no taller than its place keeps the size its width called for,
     * one that is exactly as tall among them.
     */
    @Test
    fun a_line_is_as_low_as_its_place_and_no_lower() {
        assertEquals(LARGEST, lowEnough(LARGEST, LARGEST, QUARTER, LINE_AT_LARGEST + 1, ::lineAt))
        assertEquals(LARGEST, lowEnough(LARGEST, LARGEST, QUARTER, LINE_AT_LARGEST, ::lineAt))
        listOf(LINE_AT_LARGEST - 1, LINE_AT_LARGEST * 3 / 4, LINE_AT_LARGEST / 2).forEach { height ->
            val size = lowEnough(LARGEST, LARGEST, QUARTER, height, ::lineAt)
            assertTrue(lineAt(size) <= height, "a line in $size is ${lineAt(size)} tall in a place of $height")
            assertTrue(lineAt(size * A_LITTLE_LARGER) > height, "a line in $size could be larger in a place of $height")
        }
    }

    /** A place with no end to its height asks nothing of its line. */
    @Test
    fun a_line_in_a_place_with_no_end_keeps_its_size_and_is_not_measured() {
        var asked = 0
        val size = lowEnough(LARGEST * HALF, LARGEST, QUARTER, Constraints.Infinity) {
            asked++
            LINE_AT_LARGEST
        }
        assertEquals(LARGEST * HALF, size)
        assertEquals(0, asked, "how often a line with any height to itself was measured")
    }

    /**
     * The smallest size is a share of the text's largest, and not of the size its width called for: a line that was
     * set smaller for its width gets no smaller than any other in a place too low for it. A size of nothing is left
     * as it is.
     */
    @Test
    fun a_line_too_tall_at_its_smallest_size_is_set_in_the_smallest() {
        val smallest = LARGEST * QUARTER
        assertEquals(smallest, lowEnough(LARGEST, LARGEST, QUARTER, 1, ::lineAt))
        assertEquals(smallest.value, lowEnough(LARGEST * HALF, LARGEST, QUARTER, 1, ::lineAt).value, A_HAIR)
        assertEquals(smallest, lowEnough(smallest, LARGEST, QUARTER, 1, ::lineAt))
        assertEquals(0.sp, lowEnough(0.sp, 0.sp, QUARTER, 0) { 1 })
    }

    /** How tall a line is in a size: as much taller as its letters are larger, in whole pixels. */
    private fun lineAt(size: TextUnit): Int = ceil(size.value * LINE_PER_SP).toInt()

    /** The size of a text whose letters are exactly as much narrower as they are smaller, in [room]. */
    private fun sizeFor(room: Int): TextUnit =
        fittedSize(LARGEST, HALF, room, WIDTH_AT_LARGEST.toFloat()) { size -> PIXELS_PER_SP * size.value }
}

/** A text's largest size, how wide it is in it, and the room half of that. */
private val LARGEST = 32.sp
private const val PIXELS_PER_SP = 20f
private const val WIDTH_AT_LARGEST = 640
private const val HALF_ROOM = 320

/** A text of fourteen letters, each a whole number of pixels wide: 45 of them in the largest size. */
private const val LETTERS = 14
private const val PIXELS_PER_LETTER_PER_SP = 1.43f

/** How tall a line is for each sp of its size, in pixels, and how tall that makes a line in the largest size. */
private const val LINE_PER_SP = 1.25f
private const val LINE_AT_LARGEST = 40

/** A size a little larger than one that fits: the next one that could be tried. */
private const val A_LITTLE_LARGER = 1.02f

/** The smallest a text may get, as a share of its largest size. */
private const val HALF = 0.5f
private const val QUARTER = 0.25f

/** How far under the largest size that fits the size found may be, in sp: a 256th of what lies above a quarter. */
private const val NEAR_ENOUGH = 0.1f

/**
 * The sizes and the line heights of the theme's type, in sp, a size and a line whose plain quotient is a hair over
 * the line at three pixels to the dp, and the densities of phones and of a desktop.
 */
private val TYPE = listOf(44f to 48f, 32f to 38f, 24f to 30f, 18f to 26f, 16f to 24f, 14f to 20f, 12f to 16f, 9f to 10f)
private val DENSITIES = listOf(1f, 1.5f, 2f, 2.625f, 2.75f, 3f, 3.5f)
private const val UNEVEN_DENSITY = 2.625f
private const val THREE_TO_THE_DP = 3f

/** Less than this of a pixel is what a line gives up to stay no taller than it is. */
private const val A_HAIR = 0.001f

/**
 * How far under half the smallest size is, for a text that is a pixel too wide in every size: less than the sizes
 * that are tried take off between them, and more than all but the last of them do.
 */
private const val A_LITTLE = 0.0055f

/**
 * What a text keeps of its width however small its letters are: enough that the size its width calls for is too wide
 * three times over. And the share of its size it ends up in, which is just over this.
 */
private const val ROOM_THAT_DOES_NOT_SHRINK = 60f
private const val NEARLY_HALF = 0.4f
