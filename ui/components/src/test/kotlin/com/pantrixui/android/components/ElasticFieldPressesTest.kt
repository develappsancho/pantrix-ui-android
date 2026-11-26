package com.pantrixui.android.components

import androidx.compose.runtime.mutableStateOf
import com.pantrixui.android.components.date.elasticdatepicker.ElasticOpen
import com.pantrixui.android.components.date.elasticdatepicker.FieldPresses
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * A press outside an elastic date picker's open panel, without a window: closed at once where it is not on the field,
 * and after the press where it is, in either order the popover and the field hear it in. On the desktop, the web and
 * iOS the popover hears it first; on Android each of the two windows hears it on its own.
 */
@RunWith(RobolectricTestRunner::class)
class ElasticFieldPressesTest {
    private val open = mutableStateOf<ElasticOpen?>(ElasticOpen.Start)
    private val presses = FieldPresses(open)

    /** Escape, back, or a press somewhere else in the app: the panel closes at once. */
    @Test
    fun a_dismissal_with_no_press_on_the_field_closes_the_panel_at_once() {
        presses.dismiss(ElasticOpen.Start)
        assertEquals(null, open.value)
    }

    /** The popover hears the press first: the panel is opened again under the press, and closes when it is done. */
    @Test
    fun a_press_the_popover_heard_first_keeps_the_panel_until_it_is_done() {
        presses.dismiss(ElasticOpen.Start)
        presses.pressed()
        assertEquals(ElasticOpen.Start, open.value, "under the press")
        presses.released()
        assertEquals(null, open.value)
    }

    /** The field hears the press first, as Android's two windows may: the panel closes when the press is done. */
    @Test
    fun a_press_the_field_heard_first_keeps_the_panel_until_it_is_done() {
        presses.pressed()
        presses.dismiss(ElasticOpen.Start)
        assertEquals(ElasticOpen.Start, open.value, "under the press")
        presses.released()
        assertEquals(null, open.value)
    }

    /** What the press opened stays open: the other end's panel, opened by the end's own button. */
    @Test
    fun a_panel_the_press_opened_stays_open() {
        presses.dismiss(ElasticOpen.Start)
        presses.pressed()
        open.value = ElasticOpen.End
        presses.released()
        assertEquals(ElasticOpen.End, open.value)
    }

    /** A panel closed before the picker was composed again was not closed by a later press on the field. */
    @Test
    fun a_press_after_the_picker_was_composed_again_opens_nothing_closed_before() {
        presses.dismiss(ElasticOpen.Start)
        presses.composed()
        presses.pressed()
        assertEquals(null, open.value)
        presses.released()
        assertEquals(null, open.value)
    }
}
