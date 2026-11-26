package com.pantrixui.android.components.chart.cartesian

import com.pantrixui.android.foundation.l10n.PantrixStrings
import kotlin.math.abs

/** A value at its mark, written in the theme's language: short from ten thousand on. */
internal fun PantrixStrings.plain(value: Double): String = when {
    abs(value) >= SHORT_LABEL_FROM -> compact(value)
    else -> decimal(value)
}

/**
 * A share of a stack, [share], as a share of a hundred: whole, and without its sign, for it is a part of what the
 * stack comes to.
 */
internal fun PantrixStrings.shareOf(share: Double): String = percent(abs(share))

/**
 * [share] as a share of a hundred beside an axis whose marks are written with [digits] after the mark: with as many
 * after it as they have past the first two, and with its sign.
 */
internal fun PantrixStrings.signedShare(
    share: Double,
    digits: Int
): String = percent(share, (digits - PERCENT_DIGITS).coerceAtLeast(0))

/** [text], a value of a stack that stands as shares, with its [share] after it in brackets. */
internal fun PantrixStrings.withShare(
    text: String,
    share: Double
): String = "$text (${shareOf(share)})"

/** From here on a value written at its mark is written short, where nothing says how it is written. */
private const val SHORT_LABEL_FROM = 10_000.0

/** The digits after the mark of a fraction that a share of a hundred writes before its mark. */
private const val PERCENT_DIGITS = 2
