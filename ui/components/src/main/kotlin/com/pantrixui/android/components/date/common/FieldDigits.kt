package com.pantrixui.android.components.date.common

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.insert
import androidx.compose.ui.text.TextRange

/**
 * What an edit of one change put in; null for an edit of more. It comes from Foundation's list of changes, which is
 * experimental in Compose: it is the only way to tell a paste from what was there.
 */
@OptIn(ExperimentalFoundationApi::class)
internal fun TextFieldBuffer.inserted(): CharSequence? {
    if (changes.changeCount != 1) return null
    val range = changes.getRange(0)
    return asCharSequence().subSequence(range.min, range.max)
}

/**
 * Keeps the buffer's digits alone, in any script's digits and written as `0` to `9`: an edit that would make more
 * than [most] of them is turned down whole, and the caret stays after the digit it was after.
 */
internal fun TextFieldBuffer.keepTheDigits(most: Int) {
    val text = asCharSequence()
    val caret = selection.end
    val digits = StringBuilder()
    var beforeCaret = 0
    for (at in text.indices) {
        val value = text[at].digitToIntOrNull() ?: continue
        if (at < caret) beforeCaret++
        digits.append('0' + value)
    }
    when {
        digits.length > most -> {
            revertAllChanges()
        }

        !text.contentEquals(digits) -> {
            replace(0, length, digits)
            selection = TextRange(beforeCaret)
        }
    }
}

/**
 * Shows the buffer's digits, `0` to `9`, in the language's own [digits], with [mark] after the first [ends] digits
 * as soon as so many are typed: `18` shows as `18.` where a mark stands after two, and the next digit is the next
 * part's. The marks are not in the text, so a press on Backspace after one takes away the digit before it.
 */
internal fun TextFieldBuffer.showTheDigits(
    digits: String,
    mark: String,
    ends: List<Int>
) {
    val typed = length
    if (digits != WESTERN_DIGITS) {
        for (at in 0 until typed) {
            val value = asCharSequence()[at].digitToIntOrNull() ?: continue
            replace(at, at + 1, digits[value].toString())
        }
    }
    // The later marks first, so that they do not move the places of the earlier ones.
    ends.sortedDescending().forEach { end -> if (typed >= end) insert(end, mark) }
}

/** The runs of digits in [text], written as `0` to `9`, where it has no letter; null where it has one. */
internal fun digitRuns(text: CharSequence): List<String>? = if (text.any(Char::isLetter)) null else runsOf(text)

/** The runs of digits in [text], written as `0` to `9`, whatever stands between them. */
internal fun runsOf(text: CharSequence): List<String> {
    val runs = mutableListOf<StringBuilder>()
    var inRun = false
    for (char in text) {
        val value = char.digitToIntOrNull()
        if (value != null && !inRun) runs += StringBuilder()
        value?.let { runs.last().append('0' + it) }
        inRun = value != null
    }
    return runs.map(StringBuilder::toString)
}

private const val WESTERN_DIGITS = "0123456789"
