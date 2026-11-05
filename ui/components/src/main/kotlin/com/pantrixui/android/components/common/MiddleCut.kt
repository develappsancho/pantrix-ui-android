package com.pantrixui.android.components.common

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import com.pantrixui.android.components.elements.text.PantrixText

/**
 * [text] on one line, cut in its middle where the room ends, so that its start and its end both show: a file's name
 * keeps its extension, `Quarterly rep…2026.pdf`. A screen reader hears the whole of it.
 *
 * The cut is made here, by measuring, where Pantrix's design puts it: as many characters as fit, the larger half from
 * the start, and a pair of characters that writes one is never parted.
 */
@Composable
internal fun MiddleCutText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier
) {
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier.clearAndSetSemantics { this.text = AnnotatedString(text) }) {
        val room = constraints.maxWidth
        val shown = remember(text, style, room, measurer) {
            middleCut(text, room) { measurer.measure(it, style, maxLines = 1, softWrap = false).size.width }
        }
        // Cut to the room already: an end of its own is left for a pixel the drawing measures otherwise.
        PantrixText(text = shown, style = style, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * [text] as it fits in [room] pixels, [widthOf] each try: whole where it fits, and otherwise as many of its
 * characters as fit, half from its start and half from its end, with an ellipsis between. A pair of characters that
 * writes one is never parted.
 */
internal fun middleCut(
    text: String,
    room: Int,
    widthOf: (String) -> Int
): String {
    if (room == Constraints.Infinity || widthOf(text) <= room) return text
    var fits = 0
    var fitsNot = text.length
    while (fitsNot - fits > 1) {
        val kept = (fits + fitsNot) / 2
        if (widthOf(cutTo(text, kept)) <= room) fits = kept else fitsNot = kept
    }
    return cutTo(text, fits)
}

/** [text] with [kept] of its characters, the larger half from its start, and an ellipsis between them. */
private fun cutTo(
    text: String,
    kept: Int
): String {
    var head = (kept + 1) / 2
    var tail = kept / 2
    if (head in 1..text.lastIndex && text[head - 1].isHighSurrogate()) head--
    if (tail in 1..text.lastIndex && text[text.length - tail].isLowSurrogate()) tail--
    return text.take(head) + ELLIPSIS + text.takeLast(tail)
}

private const val ELLIPSIS = "\u2026"
