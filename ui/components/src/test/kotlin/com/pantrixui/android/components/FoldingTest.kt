package com.pantrixui.android.components

import com.pantrixui.android.components.container.common.FoldEntry
import com.pantrixui.android.components.container.common.FoldPlan
import com.pantrixui.android.components.container.common.planFolding
import com.pantrixui.android.components.container.common.shownOf
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * How a row that folds chooses what it shows: everything in its widest form while it fits; then the entries give way
 * one at a time, the lowest priority first and the later of two alike, each in its narrower forms and then folded into
 * the menu before the next gives up anything, the menu listing them as they were given. A divider stands only between
 * two entries shown.
 */
@RunWith(RobolectricTestRunner::class)
class FoldingTest {
    @Test
    fun everything_stays_in_its_widest_form_while_it_fits() {
        val plan = plan(listOf(entry("a", forms = 2), entry("b")), room = 1000)
        assertEquals(mapOf("a" to 0, "b" to 0), plan.forms)
        assertEquals(emptyList(), plan.folded)
    }

    @Test
    fun the_lowest_priority_takes_its_narrower_form_first_then_the_next() {
        val entries = listOf(entry("a", priority = 2, forms = 2), entry("b", priority = 1, forms = 2))
        // 100 + 10 + 100 = 210 is too wide; b's icon form makes 100 + 10 + 40 = 150.
        assertEquals(mapOf("a" to 0, "b" to 1), plan(entries, room = 150).forms)
        // In 90 b folds, which brings the "…" button, before a takes its icon form: 40 + 10 + 40.
        val narrow = plan(entries, room = 90)
        assertEquals(mapOf("a" to 1), narrow.forms)
        assertEquals(listOf("b"), narrow.folded)
    }

    @Test
    fun of_two_alike_the_later_gives_way_first() {
        val entries = listOf(entry("a"), entry("b"), entry("c"))
        // Three of 100 do not fit in 260 with the "…" button; two and the button do.
        val plan = plan(entries, room = 260)
        assertEquals(setOf("a", "b"), plan.forms.keys)
        assertEquals(listOf("c"), plan.folded)
    }

    @Test
    fun what_folds_goes_into_the_menu_in_the_order_given() {
        val entries = listOf(entry("a", priority = 0), entry("b", priority = 5), entry("c", priority = 1))
        val plan = plan(entries, room = 150)
        assertEquals(setOf("b"), plan.forms.keys)
        assertEquals(listOf("a", "c"), plan.folded)
    }

    @Test
    fun the_lowest_priority_folds_before_a_higher_one_narrows() {
        val entries = listOf(entry("a", priority = 0), entry("b", priority = 1, forms = 2))
        // a has no narrower form and folds: b keeps its words beside the "…" button, 100 + 10 + 40.
        val plan = plan(entries, room = 150)
        assertEquals(mapOf("b" to 0), plan.forms)
        assertEquals(listOf("a"), plan.folded)
    }

    /**
     * A row of two with icons of a high priority and one without of a low: the low one gives way first, and the two
     * keep their words while it has room to give (Formatico's toolbar, where Schema kept its words while Convert and
     * Types lost theirs).
     */
    @Test
    fun an_entry_of_a_higher_priority_keeps_its_words_while_a_lower_one_has_room_to_give() {
        val entries = listOf(entry("convert", 6, forms = 2), entry("types", 4, forms = 2), entry("schema", 3))
        // 3 × 100 + 2 × 10 = 320 is too wide for 300; schema folds: 100 + 10 + 100 + 10 + 40 = 260.
        val plan = plan(entries, room = 300)
        assertEquals(mapOf("convert" to 0, "types" to 0), plan.forms)
        assertEquals(listOf("schema"), plan.folded)
    }

    @Test
    fun the_end_group_and_the_menu_s_own_rows_take_room_too() {
        val start = listOf(entry("a"), entry("b"))
        val end = listOf(entry("c", priority = 9))
        // 100 + 10 + 100 + 10 + 100 = 320 fits in 320, but the menu's own button takes 40 more: b folds.
        assertEquals(emptyList(), plan(start, room = 320, end = end).folded)
        assertEquals(listOf("b"), plan(start, room = 320, end = end, ownMenu = true).folded)
    }

    @Test
    fun a_divider_stands_only_between_two_entries_shown_and_once() {
        val group = listOf(
            divider("d0"),
            entry("a"),
            divider("d1"),
            divider("d2"),
            entry("b"),
            divider("d3"),
            entry("c"),
            divider("d4")
        )
        assertEquals(listOf("a", "d1", "b", "d3", "c"), shownOf(group, setOf("a", "b", "c")).map { it.key })
        assertEquals(listOf("a", "d1", "c"), shownOf(group, setOf("a", "c")).map { it.key })
        assertEquals(listOf("b"), shownOf(group, setOf("b")).map { it.key })
    }

    @Test
    fun an_entry_always_in_the_menu_is_folded_and_brings_the_button() {
        val entries = listOf(entry("a"), entry("b", alwaysFolded = true))
        val plan = plan(entries, room = 1000)
        assertEquals(setOf("a"), plan.forms.keys)
        assertEquals(listOf("b"), plan.folded)
    }

    private fun plan(
        start: List<FoldEntry>,
        room: Int,
        end: List<FoldEntry> = emptyList(),
        ownMenu: Boolean = false
    ): FoldPlan {
        val widths = (start + end).associate { entry ->
            entry.key to when {
                entry.divider -> listOf(DIVIDER)
                entry.forms == 2 -> listOf(WIDE, ICON)
                else -> listOf(WIDE)
            }
        }
        return planFolding(start, end, widths, room, GAP, MORE, ownMenu)
    }

    private fun entry(
        key: String,
        priority: Int = 0,
        forms: Int = 1,
        alwaysFolded: Boolean = false
    ) = FoldEntry(key = key, priority = priority, forms = forms, alwaysFolded = alwaysFolded) { _, _ -> }

    private fun divider(key: String) = FoldEntry(key = key, divider = true) { _, _ -> }

    private companion object {
        const val WIDE = 100
        const val ICON = 40
        const val DIVIDER = 1
        const val GAP = 10
        const val MORE = 40
    }
}
