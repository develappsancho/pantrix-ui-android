package com.pantrixui.android.components.data.common

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot

/**
 * How wide the code of a code block or of a comparison is: the widest line that was measured, and no less than the
 * view took its longest line to be before any was. A line that is scrolled out stays counted, so the code scrolls as
 * far sideways from the first line as from the widest.
 *
 * @param least how wide the line of the most letters is, measured before the lines are built: a list builds the
 *   lines on the screen alone, and the widest of a long text is not among them at first.
 */
@Stable
internal class CodeWidth(least: Int) {
    /** The width, in pixels: a state the block's range is worked out from. */
    var pixels: Int by mutableIntStateOf(least)
        private set

    /** Takes the width a line was measured at. */
    fun seen(width: Int) {
        // Asked without being listened to: a line is not measured again because another was wider.
        if (width > Snapshot.withoutReadObservation { pixels }) pixels = width
    }
}
