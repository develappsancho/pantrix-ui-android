package com.pantrixui.android.components.overlay.common

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.pantrixui.android.foundation.a11y.PantrixPlatform
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Scrolls what an overlay holds by [state], and draws the whole focus ring of a control that stands first in it, or
 * last. A ring is drawn past its control ([PantrixPlatform.focusRingReach]), and a scroll cuts what is drawn past its
 * own edges.
 *
 * So the scroll reaches that much further than its place, into what stands over it and under it, and has the same room
 * inside it at its ends: what it holds stands where it would without either, and the overlay is no taller.
 *
 * @param atFoot whether it reaches out at its foot too: not where what it holds has room of its own there.
 */
@Composable
@ReadOnlyComposable
internal fun Modifier.bodyScroll(
    state: ScrollState,
    atFoot: Boolean = true
): Modifier {
    val head = PantrixTheme.platform.focusRingReach
    val foot = if (atFoot) head else 0.dp
    return this
        .reachingOut(head, foot)
        .verticalScroll(state)
        .padding(top = head, bottom = foot)
}

/** Lays out what this is put on [head] higher and [foot] lower than the place it takes. */
private fun Modifier.reachingOut(
    head: Dp,
    foot: Dp
): Modifier = layout { measurable, constraints ->
    val over = head.roundToPx()
    val room = over + foot.roundToPx()
    val body = measurable.measure(constraints.offset(vertical = room))
    layout(body.width, (body.height - room).coerceAtLeast(0)) { body.place(0, -over) }
}
