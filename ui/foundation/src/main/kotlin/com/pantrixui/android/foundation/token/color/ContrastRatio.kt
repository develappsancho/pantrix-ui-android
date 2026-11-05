package com.pantrixui.android.foundation.token.color

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.luminance

/**
 * How far [foreground] stands out from [background], as WCAG 2.2 measures it: the relative luminance of the lighter
 * of the two over that of the darker, each plus 0.05. It runs from 1, for a colour on itself, to 21, for black on
 * white. Text is read at 4.5 and more; large text and the mark of a control, as a checkbox's box, at 3 and more.
 *
 * A [foreground] that lets the background through is measured as it is drawn: laid over [background]. The
 * [background] is measured as it is given; one that lets through what is under it is laid over that first.
 */
public fun contrastRatio(
    foreground: Color,
    background: Color
): Float {
    require(foreground.isSpecified && background.isSpecified) { "An unspecified colour has no contrast." }
    val drawn = if (foreground.alpha < 1f) foreground.compositeOver(background) else foreground
    val one = drawn.luminance() + LUMINANCE_OFFSET
    val other = background.luminance() + LUMINANCE_OFFSET
    return maxOf(one, other) / minOf(one, other)
}

/** What WCAG adds to each luminance before it divides them, so that black is not nothing. */
private const val LUMINANCE_OFFSET = 0.05f
