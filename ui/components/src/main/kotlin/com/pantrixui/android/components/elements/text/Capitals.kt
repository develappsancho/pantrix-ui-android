package com.pantrixui.android.components.elements.text

import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.util.fastRoundToInt

/**
 * How far under its top this one line of text draws its baseline, in whole pixels, so that a text placed on a whole
 * pixel has its letters standing on one. It is for a text a component draws itself at a place it works out: an
 * avatar's initials, a badge's count.
 *
 * It is worked out from what lies between a letter's box and the baseline: the height the letters' face rises to, of
 * which the tallest of the faces sets it.
 */
internal fun TextLayoutResult.drawnBaseline(): Int {
    val top = layoutInput.text.indices.minOf { getBoundingBox(it).top }
    return (firstBaseline - top).fastRoundToInt()
}

/**
 * Half the height of a capital letter, as a fraction of the size it is set in. A capital, and a digit, is between 0.70
 * and 0.75 of its size in the faces interfaces are set in: 0.745 in Pantrix's own, 0.71 in Roboto. A face tells its
 * line's height and not its capitals', so the middle of that range stands for all of them, and is off by a hundredth
 * of the size at most.
 *
 * Letters put with their baseline this far under the middle of a shape have their capitals in the middle of it. A
 * line has more room above its letters than below them, and letters centred by their line sit low.
 */
internal const val HALF_A_CAPITAL = 0.36f
