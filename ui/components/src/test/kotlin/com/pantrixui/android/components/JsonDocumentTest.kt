package com.pantrixui.android.components

import com.pantrixui.android.components.data.jsonview.JsonArray
import com.pantrixui.android.components.data.jsonview.JsonFault
import com.pantrixui.android.components.data.jsonview.JsonKind
import com.pantrixui.android.components.data.jsonview.JsonMember
import com.pantrixui.android.components.data.jsonview.JsonNode
import com.pantrixui.android.components.data.jsonview.JsonObject
import com.pantrixui.android.components.data.jsonview.JsonScalar
import com.pantrixui.android.components.data.jsonview.MAX_DEPTH
import com.pantrixui.android.components.data.jsonview.asJsonString
import com.pantrixui.android.components.data.jsonview.parseJson
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * How a JSON view reads its text: what RFC 8259 writes is read to its last letter, what it does not write is refused
 * at the character that cannot be there, and nothing of a value is lost on the way.
 */
@RunWith(RobolectricTestRunner::class)
class JsonDocumentTest {
    @Test
    fun a_value_that_holds_no_other_is_read_as_what_it_is() {
        assertEquals(string("\"Ada\""), read("\"Ada\""))
        assertEquals(number("42"), read("42"))
        assertEquals(literal("true"), read("true"))
        assertEquals(literal("false"), read("false"))
        assertEquals(literal("null"), read("null"))
        assertEquals(string("\"\""), read("\"\""))
    }

    /** A name that was written twice is there twice: the view shows the text, and does not choose between the two. */
    @Test
    fun an_object_keeps_its_members_as_they_were_written() {
        val read = read("""{"b":1,"a":"x","b":null}""")
        val members = listOf(
            JsonMember("b", number("1")),
            JsonMember("a", string("\"x\"")),
            JsonMember("b", literal("null"))
        )
        assertEquals(JsonObject(members), read)
    }

    @Test
    fun an_array_keeps_its_items_in_their_order() {
        assertEquals(JsonArray(listOf(number("3"), number("1"), string("\"2\""))), read("""[3,1,"2"]"""))
    }

    @Test
    fun objects_and_arrays_hold_one_another() {
        val read = read("""{"users":[{"id":1,"tags":[]},{}],"meta":{"next":null}}""")
        val first = JsonObject(listOf(JsonMember("id", number("1")), JsonMember("tags", JsonArray(emptyList()))))
        val users = JsonArray(listOf(first, JsonObject(emptyList())))
        val meta = JsonObject(listOf(JsonMember("next", literal("null"))))
        assertEquals(JsonObject(listOf(JsonMember("users", users), JsonMember("meta", meta))), read)
    }

    @Test
    fun an_object_and_an_array_of_nothing_are_read_with_space_inside_them_too() {
        assertEquals(JsonObject(emptyList()), read("{}"))
        assertEquals(JsonObject(emptyList()), read("{ \n }"))
        assertEquals(JsonArray(emptyList()), read("[]"))
        assertEquals(JsonArray(emptyList()), read("[\t]"))
    }

    /** The four characters JSON calls space, wherever a value, a name, a colon or a comma may stand. */
    @Test
    fun space_between_the_parts_of_a_text_is_passed_over() {
        val spaced = " \t\r\n{ \"a\" \n:\t[ 1 ,\r\n 2 ] , \"b\" : true } \n"
        assertEquals(read("""{"a":[1,2],"b":true}"""), read(spaced))
    }

    /** A view shows a number as its text wrote it: nothing is rounded, and nothing is spelled another way. */
    @Test
    fun a_number_is_kept_to_its_last_digit() {
        val written = listOf(
            "0",
            "-0",
            "1.0",
            "-12.50",
            "1e10",
            "1E+5",
            "2.5e-3",
            "0.1E0",
            "123456789012345678901234567890",
            "0.30000000000000004"
        )
        written.forEach { number -> assertEquals(number(number), read(number), number) }
    }

    @Test
    fun what_is_no_number_is_refused_where_it_stops_being_one() {
        assertEquals(1 to 2, placeOf("01"), "a zero before a digit")
        assertEquals(1 to 3, placeOf("-01"), "a zero before a digit, after a sign")
        assertEquals(1 to 3, placeOf("1."), "a point with no digit after it")
        assertEquals(1 to 3, placeOf("1.e3"), "a point with an exponent after it")
        assertEquals(1 to 1, placeOf(".5"), "a point with no digit before it")
        assertEquals(1 to 1, placeOf("+1"), "a plus sign")
        assertEquals(1 to 2, placeOf("-"), "a sign alone")
        assertEquals(1 to 2, placeOf("-x"), "a sign before a letter")
        assertEquals(1 to 3, placeOf("1e"), "an exponent with no digit")
        assertEquals(1 to 4, placeOf("1e+"), "an exponent with a sign and no digit")
        assertEquals(1 to 2, placeOf("0x10"), "a number in hex")
        assertEquals(1 to 1, placeOf("NaN"), "what is not a number")
        assertEquals(1 to 3, placeOf("1 2"), "two numbers")
    }

    /** The digits of other scripts are digits to Kotlin and none to JSON. */
    @Test
    fun a_number_is_written_in_the_digits_of_ascii_alone() {
        assertEquals(1 to 1, placeOf("\u0663"), "an Arabic-Indic three")
        assertEquals(1 to 2, placeOf("1\u0663"), "an Arabic-Indic three after a one")
    }

    @Test
    fun a_string_s_escapes_are_read() {
        assertEquals(string("\"a\\\"b\""), read("\"a\\\"b\""), "a quote")
        assertEquals(string("\"a\\\\b\""), read("\"a\\\\b\""), "a backslash")
        assertEquals(string("\"a/b\""), read("\"a\\/b\""), "a slash, which needs no escape")
        assertEquals(string("\"\\b\\f\\n\\r\\t\""), read("\"\\b\\f\\n\\r\\t\""), "the five control escapes")
        assertEquals(string("\"T\u00fcrk\u00e7e\""), read("\"T\\u00fcrk\\u00E7e\""), "letters written as their codes")
        assertEquals(string("\"\\u0001\""), read("\"\\u0001\""), "a control character written as its code")
        assertEquals(string("\"\uD83D\uDE00\""), read("\"\\ud83d\\ude00\""), "a pair of surrogates")
    }

    /** A member's name is a string too, and is kept as it is, not as it was spelled. */
    @Test
    fun a_name_s_escapes_are_read() {
        assertEquals(JsonObject(listOf(JsonMember("a\"b/c", number("1")))), read("{\"a\\\"b\\/c\":1}"))
    }

    @Test
    fun a_string_is_written_with_the_escapes_it_needs_and_no_other() {
        assertEquals("\"plain\"", "plain".asJsonString())
        assertEquals("\"\"", "".asJsonString())
        assertEquals("\"say \\\"hi\\\"\"", "say \"hi\"".asJsonString())
        assertEquals("\"C:\\\\tmp\"", "C:\\tmp".asJsonString())
        assertEquals("\"a\\nb\\rc\\td\\be\\ff\"", "a\nb\rc\td\be\u000Cf".asJsonString())
        assertEquals("\"\\u0000\\u001f\\u007f\"", "\u0000\u001F\u007F".asJsonString(), "what cannot be seen")
        assertEquals("\"\\u2028\\u2029\"", "\u2028\u2029".asJsonString(), "what would break the line")
        assertEquals("\"T\u00fcrk\u00e7e / \u65e5\u672c\"", "T\u00fcrk\u00e7e / \u65e5\u672c".asJsonString())
        assertEquals("\" ~\"", " ~".asJsonString(), "the first and the last character that can be seen")
    }

    @Test
    fun an_escape_json_does_not_have_is_refused_at_its_letter() {
        assertEquals(1 to 3, placeOf("\"\\x41\""), "an escape with an unknown letter")
        assertEquals(1 to 3, placeOf("\"\\'\""), "an escaped apostrophe")
        assertEquals(1 to 6, placeOf("\"\\u12G4\""), "a code with a letter that is no hex digit")
        assertEquals(1 to 6, placeOf("\"\\u12\""), "a code that is too short")
        assertEquals(1 to 4, placeOf("\"\\u\u0663\u0663\u0663\u0663\""), "a code in the digits of another script")
        assertEquals(1 to 3, placeOf("\"\\"), "a text that ends in a backslash")
    }

    /** A string holds a line break and a tab as their escapes: one written as it is ends the reading there. */
    @Test
    fun a_control_character_inside_a_string_is_refused() {
        assertEquals(1 to 3, placeOf("\"a\nb\""), "a line break")
        assertEquals(1 to 2, placeOf("\"\tb\""), "a tab")
        assertEquals(1 to 2, placeOf("\"\u0000\""), "a null character")
    }

    @Test
    fun a_text_that_ends_too_soon_is_refused_at_its_end() {
        assertEquals(1 to 2, placeOf("{"), "an object that is not closed")
        assertEquals(1 to 2, placeOf("["), "an array that is not closed")
        assertEquals(1 to 4, placeOf("[1,"), "an array that ends after a comma")
        assertEquals(1 to 3, placeOf("[1"), "an array that ends after an item")
        assertEquals(1 to 5, placeOf("\"abc"), "a string that is not closed")
        assertEquals(1 to 5, placeOf("{\"a\""), "an object that ends after a name")
        assertEquals(1 to 6, placeOf("{\"a\":"), "an object that ends after a colon")
        assertEquals(1 to 4, placeOf("tru"), "a word that is not finished")
    }

    @Test
    fun a_comma_after_the_last_item_is_refused_at_the_bracket() {
        assertEquals(1 to 4, placeOf("[1,]"))
        assertEquals(1 to 8, placeOf("{\"a\":1,}"))
        assertEquals(1 to 2, placeOf("[,1]"), "a comma before the first item")
        assertEquals(1 to 4, placeOf("[1,,2]"), "two commas")
    }

    @Test
    fun what_follows_the_text_s_value_is_refused() {
        assertEquals(1 to 4, placeOf("{} x"))
        assertEquals(1 to 5, placeOf("truefalse"))
        assertEquals(1 to 3, placeOf("[]]"))
        assertEquals(1 to 4, placeOf("\"a\"\"b\""))
    }

    @Test
    fun what_an_object_is_not_written_like_is_refused() {
        assertEquals(1 to 2, placeOf("{a:1}"), "a name without quotes")
        assertEquals(1 to 2, placeOf("{1:2}"), "a number for a name")
        assertEquals(1 to 6, placeOf("{\"a\" 1}"), "no colon after a name")
        assertEquals(1 to 5, placeOf("{\"a\"}"), "a name with no value")
        assertEquals(1 to 8, placeOf("{\"a\":1 \"b\":2}"), "no comma between two members")
        assertEquals(1 to 7, placeOf("{\"a\":1]"), "an object closed as an array")
        assertEquals(1 to 3, placeOf("[1}"), "an array closed as an object")
        assertEquals(1 to 4, placeOf("[1 2]"), "no comma between two items")
    }

    @Test
    fun a_word_is_only_itself() {
        assertEquals(1 to 4, placeOf("nul"), "a word cut short")
        assertEquals(1 to 4, placeOf("nulL"), "a word with a wrong letter, refused at that letter")
        assertEquals(1 to 1, placeOf("True"), "a word with a capital")
        assertEquals(1 to 2, placeOf("ture"), "a word that only starts as one")
        assertEquals(1 to 2, placeOf("fAlse"))
        assertEquals(1 to 1, placeOf("undefined"), "a word JSON does not have")
        assertEquals(1 to 1, placeOf("'a'"), "a string in apostrophes")
    }

    /** Comments are not JSON, however often a file of settings carries them. */
    @Test
    fun a_comment_is_refused() {
        assertEquals(1 to 1, placeOf("// note\n1"))
        assertEquals(2 to 3, placeOf("{\n  /* note */ \"a\": 1\n}"))
    }

    /** The place is what a reader looks for in their own text: a line and a column, both from one. */
    @Test
    fun a_fault_is_placed_by_its_line_and_its_column() {
        val text = "{\n  \"a\": 1,\n  \"b\": x\n}"
        assertEquals(JsonFault(line = 3, column = 8), parseJson(text).fault)
        assertEquals(2 to 1, placeOf("[1,\n]"), "the first character of a line")
        assertEquals(3 to 1, placeOf("[\n1,\n"), "the end of a text that ends with a line break")
        assertEquals(2 to 2, placeOf("[\r\n\"\n"), "a line that ends with a carriage return too")
    }

    @Test
    fun an_empty_text_is_refused_at_its_start_and_a_blank_one_at_its_end() {
        assertEquals(1 to 1, placeOf(""))
        assertEquals(1 to 4, placeOf("   "))
        assertEquals(2 to 1, placeOf("\n"))
    }

    /** Files carry a byte order mark; one before the text is not part of it, and one elsewhere is. */
    @Test
    fun a_byte_order_mark_before_the_text_is_passed_over() {
        assertEquals(number("1"), read("\uFEFF1"))
        assertEquals(JsonObject(emptyList()), read("\uFEFF {}"))
        assertEquals(1 to 2, placeOf(" \uFEFF1"), "a mark after the text's start")
        assertEquals(1 to 2, placeOf("\uFEFF\uFEFF1"), "a second mark")
        assertEquals(1 to 2, placeOf("\uFEFF"), "a mark and nothing else")
    }

    /** A text nests as deep as the limit, in arrays and in objects alike, and is refused at the bracket past it. */
    @Test
    fun a_text_nests_as_deep_as_the_limit_and_no_deeper() {
        assertNotNull(parseJson("[".repeat(MAX_DEPTH) + "1" + "]".repeat(MAX_DEPTH)).root, "as deep as the limit")
        assertNotNull(parseJson("{\"a\":".repeat(MAX_DEPTH) + "1" + "}".repeat(MAX_DEPTH)).root, "in objects")
        val deeper = "[".repeat(MAX_DEPTH + 1) + "]".repeat(MAX_DEPTH + 1)
        assertEquals(1 to MAX_DEPTH + 1, placeOf(deeper), "a level deeper, though it holds nothing")
        val objects = "{\"a\":".repeat(MAX_DEPTH + 1) + "1"
        assertEquals(1 to 5 * MAX_DEPTH + 1, placeOf(objects), "a level deeper, in objects")
    }

    /** The limit itself: deeper than any text written to be read, and far from where a line has no room left. */
    @Test
    fun a_text_may_nest_two_hundred_and_fifty_six_deep() {
        assertEquals(256, MAX_DEPTH)
    }

    /** What is beside the deepest value does not count: the limit is on what is open at once. */
    @Test
    fun the_limit_is_on_what_is_open_at_once() {
        val wide = "[" + List(MAX_DEPTH * 2) { "[[1]]" }.joinToString(",") + "]"
        assertNotNull(parseJson(wide).root)
    }

    /** A text is read whole or not at all: no half of a document is shown as if it were one. */
    @Test
    fun a_text_is_read_or_refused_and_never_both() {
        val fine = parseJson("[1]")
        assertNotNull(fine.root)
        assertNull(fine.fault)
        val broken = parseJson("[1,")
        assertNull(broken.root)
        assertNotNull(broken.fault)
    }

    private fun read(text: String): JsonNode {
        val document = parseJson(text)
        assertNull(document.fault, "$text was refused")
        return assertNotNull(document.root, "$text was not read")
    }

    /** The line and the column [text] is refused at. */
    private fun placeOf(text: String): Pair<Int, Int> {
        val document = parseJson(text)
        assertNull(document.root, "$text was read")
        val fault = assertNotNull(document.fault, "$text was not refused")
        return fault.line to fault.column
    }

    private fun string(text: String) = JsonScalar(JsonKind.String, text)

    private fun number(text: String) = JsonScalar(JsonKind.Number, text)

    private fun literal(text: String) = JsonScalar(JsonKind.Literal, text)
}
