package com.pantrixui.android.components

import androidx.compose.ui.input.key.Key
import com.pantrixui.android.components.data.jsonview.JsonLine
import com.pantrixui.android.components.data.jsonview.JsonLineKind
import com.pantrixui.android.components.data.jsonview.NO_LINE
import com.pantrixui.android.components.data.jsonview.entryFor
import com.pantrixui.android.components.data.jsonview.isFoldedBy
import com.pantrixui.android.components.data.jsonview.lines
import com.pantrixui.android.components.data.jsonview.parseJson
import com.pantrixui.android.components.data.jsonview.rawLines
import com.pantrixui.android.components.data.jsonview.stopFor
import com.pantrixui.android.components.data.jsonview.walkTo
import com.pantrixui.android.components.data.jsonview.walksADocument
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Where a key takes the focus in a document and which line Tab stops on: what a JSON view works out before it draws
 * anything.
 */
@RunWith(RobolectricTestRunner::class)
class JsonViewWalkTest {
    /** Down and up are the line after and the line before; the line that closes a value is passed over. */
    @Test
    fun down_and_up_go_to_the_next_line_and_the_one_before_over_a_closing_line() {
        val lines = open()
        assertEquals(1, lines.walkTo(Key.DirectionDown, ROOT))
        assertEquals(TAGS, lines.walkTo(Key.DirectionDown, NAME))
        assertEquals(ADDRESS, lines.walkTo(Key.DirectionDown, TRUE), "down, over the bracket that closes the array")
        assertEquals(TRUE, lines.walkTo(Key.DirectionUp, ADDRESS), "up, over the bracket that closes the array")
        assertEquals(ROOT, lines.walkTo(Key.DirectionUp, 1))
        assertNull(lines.walkTo(Key.DirectionUp, ROOT), "up from the first line")
        assertNull(lines.walkTo(Key.DirectionDown, EMPTY), "down from the last line a value starts on")
    }

    @Test
    fun home_and_end_go_to_the_first_line_and_the_last_a_value_starts_on() {
        val lines = open()
        assertEquals(ROOT, lines.walkTo(Key.MoveHome, CITY))
        assertEquals(EMPTY, lines.walkTo(Key.MoveEnd, ROOT), "End, not the bracket that closes the document")
        assertNull(lines.walkTo(Key.MoveHome, ROOT), "Home on the first line")
        assertNull(lines.walkTo(Key.MoveEnd, EMPTY), "End on the last line")
    }

    /** The right arrow goes in: on an open line, to the first thing it holds. Elsewhere it goes nowhere. */
    @Test
    fun the_right_arrow_goes_in_to_the_first_thing_an_open_line_holds() {
        val lines = open()
        assertEquals(TAGS + 1, lines.walkTo(Key.DirectionRight, TAGS))
        assertEquals(1, lines.walkTo(Key.DirectionRight, ROOT))
        assertNull(lines.walkTo(Key.DirectionRight, NAME), "on a line that holds no other")
        val folded = folded()
        assertNull(folded.walkTo(Key.DirectionRight, TAGS), "on a folded line, which the arrow unfolds")
    }

    /** The left arrow goes out: to the line that opened what holds this one, however many lines back that is. */
    @Test
    fun the_left_arrow_goes_out_to_the_line_that_opened_what_holds_the_line() {
        val lines = open()
        assertEquals(TAGS, lines.walkTo(Key.DirectionLeft, TRUE))
        assertEquals(ADDRESS, lines.walkTo(Key.DirectionLeft, CITY))
        assertEquals(ROOT, lines.walkTo(Key.DirectionLeft, EMPTY), "over two values that were opened and closed")
        assertEquals(ROOT, lines.walkTo(Key.DirectionLeft, NAME))
        assertNull(lines.walkTo(Key.DirectionLeft, TAGS), "on an open line, which the arrow folds")
        assertNull(lines.walkTo(Key.DirectionLeft, ROOT), "on the document's own line")
        val folded = folded()
        assertEquals(ROOT, folded.walkTo(Key.DirectionLeft, TAGS), "on a folded line")
        // The line after the folded one is the address, four lines up in the list now.
        assertEquals(TAGS + 1, folded.walkTo(Key.DirectionLeft, TAGS + 2), "from what the next open line holds")
    }

    @Test
    fun another_key_goes_nowhere_and_no_key_goes_from_a_line_that_is_not_there() {
        val lines = open()
        listOf(Key.A, Key.Enter, Key.Spacebar, Key.Tab, Key.PageDown).forEach { key ->
            assertNull(lines.walkTo(key, NAME), "$key")
            assertFalse(key.walksADocument(), "$key")
        }
        assertNull(lines.walkTo(Key.DirectionDown, lines.size))
        assertNull(lines.walkTo(Key.DirectionUp, -1))
        val keys = listOf(
            Key.DirectionDown,
            Key.DirectionUp,
            Key.DirectionLeft,
            Key.DirectionRight,
            Key.MoveHome,
            Key.MoveEnd
        )
        keys.forEach { key -> assertTrue(key.walksADocument(), "$key") }
    }

    /** The right arrow unfolds and the left one folds, and neither does the other's work or a plain line's. */
    @Test
    fun the_right_arrow_unfolds_a_folded_line_and_the_left_one_folds_an_open_one() {
        val folded = folded()[TAGS]
        val open = open()[TAGS]
        val plain = open()[NAME]
        assertEquals(JsonLineKind.Folded to JsonLineKind.Open, folded.kind to open.kind)
        assertTrue(folded.isFoldedBy(Key.DirectionRight))
        assertFalse(folded.isFoldedBy(Key.DirectionLeft))
        assertTrue(open.isFoldedBy(Key.DirectionLeft))
        assertFalse(open.isFoldedBy(Key.DirectionRight))
        listOf(Key.DirectionLeft, Key.DirectionRight, Key.DirectionDown, Key.Enter).forEach { key ->
            assertFalse(plain.isFoldedBy(key), "$key on a line that holds no other")
        }
        assertFalse(open.isFoldedBy(Key.DirectionDown))
        assertFalse(folded.isFoldedBy(Key.Enter), "Enter presses the line, and is not asked about")
    }

    /**
     * Tab stops on the line the focus was on last. Where that line was folded away, on the nearest line before it,
     * which is what holds it; before the focus has been anywhere, on the first line.
     */
    @Test
    fun tab_stops_on_the_line_the_focus_was_on_last_or_on_what_folded_it_away() {
        val lines = open()
        assertEquals(1, lines.stopFor(NO_LINE), "before the focus was on any line")
        assertEquals(lines[CITY].number, lines.stopFor(lines[CITY].number))
        val gone = lines[TRUE].number
        assertEquals(lines[TAGS].number, folded().stopFor(gone), "the line that folded it away")
        assertEquals(1, lines.filter { it.level == 0 }.stopFor(gone), "with everything folded")
        val closing = lines[TRUE + 1]
        assertEquals(JsonLineKind.Close, closing.kind)
        assertEquals(lines[TRUE].number, lines.stopFor(closing.number), "never the bracket that closes a value")
        assertEquals(lines[EMPTY].number, lines.stopFor(1000), "past the document's end")
        assertEquals(NO_LINE, rawLines("not json").stopFor(NO_LINE), "a text that is not JSON has no stop")
        assertEquals(NO_LINE, emptyList<JsonLine>().stopFor(3))
    }

    /**
     * Tab comes to the stop while it is on the screen or the focus is in the document, and otherwise to the first
     * line on the screen that can hold the focus: not the bracket that closes a value, and not the note.
     */
    @Test
    fun tab_comes_to_the_stop_or_to_the_first_line_on_the_screen() {
        val lines = open()
        val numbers = lines.map { it.number }
        val close = lines.indexOfFirst { it.kind == JsonLineKind.Close }
        assertEquals(numbers[NAME], lines.entryFor(numbers[NAME], inside = false, onScreen = numbers), "on the screen")
        val below = listOf<Any>("fault") + numbers.drop(close)
        val entered = lines.entryFor(numbers[NAME], inside = false, onScreen = below)
        assertEquals(numbers[close + 1], entered, "scrolled away")
        assertEquals(numbers[NAME], lines.entryFor(numbers[NAME], inside = true, onScreen = below), "the focus is in")
        assertEquals(numbers[NAME], lines.entryFor(numbers[NAME], inside = false, onScreen = emptyList()), "no screen")
        val closing = listOf<Any>(numbers[close])
        val kept = lines.entryFor(numbers[NAME], inside = false, onScreen = closing)
        assertEquals(numbers[NAME], kept, "no line to stop on")
        assertEquals(NO_LINE, rawLines("a\nb").entryFor(NO_LINE, inside = false, onScreen = listOf(1, 2)), "no JSON")
    }

    private fun open(): List<JsonLine> = assertNotNull(parseJson(PERSON).root).lines { _, _ -> true }

    private fun folded(): List<JsonLine> = assertNotNull(parseJson(PERSON).root).lines { path, _ -> path != "/tags" }

    private companion object {
        const val PERSON =
            """{"id":42,"name":"Ada","tags":["a",true],"address":{"city":"London","zip":null},"none":{},"empty":[]}"""

        // Where the lines of the open document are.
        const val ROOT = 0
        const val NAME = 2
        const val TAGS = 3
        const val TRUE = 5
        const val ADDRESS = 7
        const val CITY = 8
        const val EMPTY = 12
    }
}
