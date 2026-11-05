package com.pantrixui.android.components.elements.selection

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag

/**
 * The automation tag of one part of a control: a tab of a row of tabs, an option of a radio group, a segment of a
 * segment button.
 *
 * A control with a key of its own is the place its parts are named in, as a `TestScope` is: the segment `newest` of
 * the segment button `sort` is `SegmentButton_sort.Segment_newest`, after the scope the control is in. Two controls
 * with the same options on one screen tag their parts apart that way, each by its own key.
 *
 * A control without a key leaves its parts tagged by their own keys alone, `Segment_newest`: the tag of such a control
 * is the place it was called from, which changes with the code around it, and a test could not name a part by it.
 *
 * @param control the control's tag, or null for a control that has none: the part is then tagged by its own key alone.
 * @param controlKey the control's own key, or null when it has none.
 * @param part the part's name, as `Segment`.
 * @param key the part's own key, or its place among the parts.
 */
@Composable
internal fun rememberPartTestTag(
    control: String?,
    controlKey: String?,
    part: String,
    key: String
): String {
    val own = rememberPantrixTestTag(part, tagKey = key)
    return remember(control, controlKey, own) {
        // The part's own tag starts with the scope the control is in, and so does the control's.
        if (controlKey == null || control == null) own else "$control.${own.substringAfterLast('.')}"
    }
}

/**
 * The automation tag of a part whose key is not a developer's but the data's own: a line of a JSON view, which is
 * named by where its value is in the document.
 *
 * Such a key is taken as it is written. A developer's key is written in the small letters and the digits of ASCII
 * and no longer than a tag can be read; a name out of a document may be in any letters and of any length, and two of
 * them would become one tag if they were written so.
 *
 * @param control the control's tag, or null for a control that has none, whose parts then have none either.
 * @param controlKey the control's own key, or null when it has none.
 * @param part the part's name, as `Row`.
 * @param key the part's own key, kept as it is.
 */
@Composable
internal fun rememberPartTestTagAsWritten(
    control: String?,
    controlKey: String?,
    part: String,
    key: String
): String? {
    val scope = LocalTestScope.current
    return remember(control, controlKey, scope, part, key) {
        when {
            // A control with no tag gives its parts none.
            control == null -> null

            controlKey != null -> "$control.${part}_$key"

            else -> listOfNotNull(scope, "${part}_$key").joinToString(".")
        }
    }
}
