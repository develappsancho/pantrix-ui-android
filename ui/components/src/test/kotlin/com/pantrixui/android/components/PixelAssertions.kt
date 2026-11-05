package com.pantrixui.android.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.IntRect
import com.pantrixui.android.testing.advanceTimeBy
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** [actual] is [expected] up to what rounding to 8 bits and antialiasing leave in each channel. */
internal fun assertClose(
    expected: Color,
    actual: Color,
    where: String
) {
    assertTrue(actual.isCloseTo(expected), "$where is $actual, not $expected")
}

/** Whether this colour is [other] up to what rounding to 8 bits and antialiasing leave in each channel. */
internal fun Color.isCloseTo(other: Color): Boolean = abs(red - other.red) <= TOLERANCE &&
    abs(green - other.green) <= TOLERANCE &&
    abs(blue - other.blue) <= TOLERANCE

/**
 * [actual] is [expected], pixel for pixel, up to what rounding leaves in a channel: the two are drawn alike. [what]
 * names what was drawn, for the message. The columns [except] are left out: a part only one of the two has.
 */
internal fun assertSamePixels(
    expected: PixelMap,
    actual: PixelMap,
    what: String,
    except: IntRange = IntRange.EMPTY
) {
    assertEquals(expected.width to expected.height, actual.width to actual.height, "the sizes of the two, $what")
    val different = (0 until expected.height).flatMap { y ->
        (0 until expected.width).filter { x -> x !in except && !actual[x, y].isCloseTo(expected[x, y]) }
            .map { x -> x to y }
    }
    assertTrue(different.isEmpty(), "$what, ${different.size} pixels differ, the first at ${different.firstOrNull()}")
}

/**
 * The columns [color] covers along the pixel row [y], from its first pixel there to its last, or null when the row
 * has none of it: where a line in that colour runs.
 */
internal fun PixelMap.columnsOf(
    color: Color,
    y: Int
): IntRange? {
    val columns = (0 until width).filter { x -> this[x, y].isCloseTo(color) }
    return if (columns.isEmpty()) null else columns.first()..columns.last()
}

/**
 * The smallest rectangle that holds every pixel drawn in [color], or null when there is none: where a shape in that
 * colour is, and how large. Its right and bottom edges are one past the last pixel, so its width and height are the
 * shape's. [within] narrows the search to a part of the image, for a colour the backdrop has too.
 */
internal fun PixelMap.boundsOf(
    color: Color,
    within: IntRect = IntRect(0, 0, width, height)
): IntRect? = boundsWhere(within) { it.isCloseTo(color) }

/**
 * The smallest rectangle that holds every pixel that is not [backdrop], or null when there is none: where something is
 * drawn on it, whatever its colour. It takes in the soft edge of a round shape, which is in a colour between the
 * shape's and the backdrop's, so it measures a circle as large as it is drawn.
 */
internal fun PixelMap.boundsOfAnythingBut(
    backdrop: Color,
    within: IntRect = IntRect(0, 0, width, height)
): IntRect? = boundsWhere(within) { !it.isCloseTo(backdrop) }

/** The smallest rectangle that holds every pixel of [within] that [matches], or null when none does. */
private fun PixelMap.boundsWhere(
    within: IntRect,
    matches: (Color) -> Boolean
): IntRect? {
    var left = Int.MAX_VALUE
    var top = Int.MAX_VALUE
    var right = Int.MIN_VALUE
    var bottom = Int.MIN_VALUE
    for (y in within.top until within.bottom) {
        for (x in within.left until within.right) {
            if (matches(this[x, y])) {
                left = minOf(left, x)
                top = minOf(top, y)
                right = maxOf(right, x + 1)
                bottom = maxOf(bottom, y + 1)
            }
        }
    }
    return if (right == Int.MIN_VALUE) null else IntRect(left, top, right, bottom)
}

/**
 * Whether anything is drawn in [color] inside the node tagged [tag], [inset] pixels in from its edges, at any time in
 * the next second: a caret's whole blink, so that a caret which is off when one picture is taken is not missed. The
 * inset leaves out an edge in the same colour.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.drawsInside(
    tag: String,
    color: Color,
    inset: Int
): Boolean {
    repeat(BLINK_SAMPLES) {
        val drawn = onNodeWithTag(tag).captureToImage().toPixelMap()
        val inside = IntRect(inset, inset, drawn.width - inset, drawn.height - inset)
        if (drawn.boundsOf(color, within = inside) != null) return true
        advanceTimeBy(BLINK_SAMPLE_MILLIS)
    }
    return false
}

private const val TOLERANCE = 0.02f

/** A caret is on for half a second and off for half a second: five pictures, a quarter of a second apart. */
private const val BLINK_SAMPLES = 5
private const val BLINK_SAMPLE_MILLIS = 250L
