package com.pantrixui.android.components.date.elasticdatepicker

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput

/**
 * A press on the picker's field while one of its panels is open, which does what it presses and closes the panel in
 * one, as Elastic UI's does: one press on the other end opens that end's panel, one on Update takes the edit, and one
 * on the open end's button closes its panel and does not open it again.
 *
 * The panel's popover lets a press outside it through and asks to close ([dismiss]). Where the press is on the field,
 * the panel stays open until the press is done and what it pressed has acted, and closes then unless that opened
 * another panel or closed it already. Closed at once, the field would show a range's name again in the place of its
 * ends, and the end pressed would be gone before the press was done.
 *
 * The popover's window and the field's each hear the press on their own, in no order to count on. A panel closed by
 * a press that the field then hears is opened again before the picker is composed again, so nothing of it shows.
 */
@Stable
internal class FieldPresses(private val open: MutableState<ElasticOpen?>) {
    /** Whether a finger or a button is down on the field. */
    private var down = false

    /** The panel a press outside it closed since the picker was last composed: the press may yet reach the field. */
    private var justClosed: ElasticOpen? = null

    /** The panel that closes once the press on the field is done. */
    private var afterThePress: ElasticOpen? = null

    /** [panel]'s popover asks to close: by a press outside it, Escape or back. */
    fun dismiss(panel: ElasticOpen) {
        when {
            down -> {
                afterThePress = panel
            }

            open.value == panel -> {
                justClosed = panel
                open.value = null
            }
        }
    }

    /** A press on the field begins, before what it lands on hears it. */
    fun pressed() {
        down = true
        val panel = justClosed ?: return
        justClosed = null
        if (open.value == null) open.value = panel
        afterThePress = panel
    }

    /** The press on the field is done, and what it pressed has acted. */
    fun released() {
        down = false
        val panel = afterThePress ?: return
        afterThePress = null
        if (open.value == panel) open.value = null
    }

    /** The picker has been composed again: a panel closed before that was not closed by a press on the field. */
    fun composed() {
        justClosed = null
    }
}

/** Tells [presses] when a press on this begins, before what it lands on hears it, and when it is done, after. */
internal fun Modifier.tellingPresses(presses: FieldPresses): Modifier = pointerInput(presses) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        presses.pressed()
        try {
            do {
                val event = awaitPointerEvent(PointerEventPass.Final)
            } while (event.changes.any { it.pressed })
        } finally {
            presses.released()
        }
    }
}
