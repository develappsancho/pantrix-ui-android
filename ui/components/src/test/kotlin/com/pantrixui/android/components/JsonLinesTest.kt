package com.pantrixui.android.components

import com.pantrixui.android.components.data.jsonview.JsonKind
import com.pantrixui.android.components.data.jsonview.JsonLine
import com.pantrixui.android.components.data.jsonview.JsonLineKind
import com.pantrixui.android.components.data.jsonview.MAX_DEPTH
import com.pantrixui.android.components.data.jsonview.asText
import com.pantrixui.android.components.data.jsonview.foldingPaths
import com.pantrixui.android.components.data.jsonview.holds
import com.pantrixui.android.components.data.jsonview.jsonViewPaths
import com.pantrixui.android.components.data.jsonview.jsonViewSearchPaths
import com.pantrixui.android.components.data.jsonview.lines
import com.pantrixui.android.components.data.jsonview.parseJson
import com.pantrixui.android.components.data.jsonview.pathsHolding
import com.pantrixui.android.components.data.jsonview.rawLines
import com.pantrixui.android.components.data.jsonview.wayTo
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The lines a JSON view shows: a value to a line as a pretty-printer writes it, what is not open folded onto one line
 * with the number of things it holds, and a path for every line that a caller can name it by.
 */
@RunWith(RobolectricTestRunner::class)
class JsonLinesTest {
    @Test
    fun an_open_document_is_written_a_value_to_a_line() {
        val written = listOf(
            "{",
            "  \"id\": 42,",
            "  \"name\": \"Ada\",",
            "  \"tags\": [",
            "    \"a\",",
            "    true",
            "  ],",
            "  \"address\": {",
            "    \"city\": \"London\",",
            "    \"zip\": null",
            "  },",
            "  \"none\": {},",
            "  \"empty\": []",
            "}"
        )
        assertEquals(written, linesOf(PERSON).map { it.asWritten() })
    }

    @Test
    fun each_line_says_what_it_is_of_its_value() {
        val kinds = linesOf(PERSON).map { it.kind }
        val expected = listOf(
            JsonLineKind.Open,
            JsonLineKind.Leaf,
            JsonLineKind.Leaf,
            JsonLineKind.Open,
            JsonLineKind.Leaf,
            JsonLineKind.Leaf,
            JsonLineKind.Close,
            JsonLineKind.Open,
            JsonLineKind.Leaf,
            JsonLineKind.Leaf,
            JsonLineKind.Close,
            JsonLineKind.Leaf,
            JsonLineKind.Leaf,
            JsonLineKind.Close
        )
        assertEquals(expected, kinds)
    }

    /** What a value is, which is what it is coloured by: a bracket is none of the three. */
    @Test
    fun a_line_says_what_its_value_is_where_it_holds_no_other() {
        val scalars = linesOf(PERSON).map { it.scalar }
        val expected = listOf(
            null,
            JsonKind.Number,
            JsonKind.String,
            null,
            JsonKind.String,
            JsonKind.Literal,
            null,
            null,
            JsonKind.String,
            JsonKind.Literal,
            null,
            null,
            null,
            null
        )
        assertEquals(expected, scalars)
    }

    @Test
    fun what_is_not_open_is_one_line_that_says_how_many_things_it_holds() {
        val lines = linesOf(PERSON) { path, _ -> path != "/tags" && path != "/address" }
        val written = listOf(
            "{",
            "  \"id\": 42,",
            "  \"name\": \"Ada\",",
            "  \"tags\": [ … ],",
            "  \"address\": { … },",
            "  \"none\": {},",
            "  \"empty\": []",
            "}"
        )
        assertEquals(written, lines.map { it.asWritten() })
        val tags = lines.single { it.path == "/tags" }
        assertEquals(JsonLineKind.Folded to 2, tags.kind to tags.count)
        val address = lines.single { it.path == "/address" }
        assertEquals(JsonLineKind.Folded to 2, address.kind to address.count)
        assertEquals(listOf(0, 0, 0, 0, 0, 0), (lines - tags - address).map { it.count }, "a line that is not folded")
    }

    @Test
    fun a_document_whose_own_value_is_folded_is_one_line() {
        val lines = linesOf(PERSON) { _, _ -> false }
        assertEquals(listOf("{ … }"), lines.map { it.asWritten() })
        assertEquals(6, lines.single().count)
        assertEquals(listOf("[ … ]"), linesOf("[1,2,3]") { _, _ -> false }.map { it.asWritten() })
    }

    /** What holds nothing has nothing to fold: it is written whole whatever is open, and nobody is asked about it. */
    @Test
    fun what_holds_nothing_is_written_whole_and_never_asked_about() {
        val asked = mutableListOf<String>()
        val lines = linesOf("""{"a":{},"b":[],"c":[{}]}""") { path, _ -> false.also { asked += path } }
        assertEquals(listOf("{ … }"), lines.map { it.asWritten() })
        asked.clear()
        val open = linesOf("""{"a":{},"b":[],"c":[{}]}""") { path, _ -> true.also { asked += path } }
        assertEquals(listOf("", "/c"), asked)
        assertEquals(
            listOf("{", "  \"a\": {},", "  \"b\": [],", "  \"c\": [", "    {}", "  ]", "}"),
            open.map { it.asWritten() }
        )
        assertEquals(listOf("{}"), linesOf("{}") { _, _ -> false }.map { it.asWritten() })
        assertEquals(JsonLineKind.Leaf, linesOf("[]") { _, _ -> false }.single().kind)
    }

    /** RFC 6901: a slash before every step, a member by its name and an item by its place. */
    @Test
    fun a_line_s_path_is_a_json_pointer() {
        val paths = linesOf(PERSON).map { it.path }
        val expected = listOf(
            "",
            "/id",
            "/name",
            "/tags",
            "/tags/0",
            "/tags/1",
            "/tags",
            "/address",
            "/address/city",
            "/address/zip",
            "/address",
            "/none",
            "/empty",
            ""
        )
        assertEquals(expected, paths)
    }

    /** A slash and a tilde in a name are written so that a slash stays the separator, the tilde first. */
    @Test
    fun a_name_with_a_slash_or_a_tilde_is_escaped_in_a_path() {
        val lines = linesOf("""{"a/b":[1],"m~n":{"~/":2},"":3,"~1":4}""")
        val paths = lines.filter { it.kind != JsonLineKind.Close }.map { it.path }
        assertEquals(listOf("", "/a~1b", "/a~1b/0", "/m~0n", "/m~0n/~0~1", "/", "/~01"), paths)
    }

    /** The level is how deep a line is set in: the closing bracket stands under the name that opened it. */
    @Test
    fun a_line_is_as_deep_as_the_values_that_hold_it() {
        assertEquals(listOf(0, 1, 1, 1, 2, 2, 1, 1, 2, 2, 1, 1, 1, 0), linesOf(PERSON).map { it.level })
    }

    /**
     * What is said of a line is its member's name as it is: without the quotes and the escapes it is written in, and
     * without what a path does to a slash and a tilde. An item of an array and the text's own value have none.
     */
    @Test
    fun a_line_is_called_by_its_name_as_it_is() {
        val lines = linesOf("""{"a/b":[1],"m~n":2,"say \"hi\"\t":3,"~1":4,"":5}""")
        // The array's own name is on the line that opens it and on the one that closes it; its item has none.
        val names = listOf("a/b", null, "a/b", "m~n", "say \"hi\"\t", "~1", "")
        assertEquals(listOf(null) + names + null, lines.map { it.said })
        assertEquals("\"say \\\"hi\\\"\\t\"", lines.single { it.said == "say \"hi\"\t" }.name, "as it is written")
    }

    @Test
    fun whether_a_value_is_open_is_asked_with_its_path_and_its_level() {
        val asked = mutableListOf<Pair<String, Int>>()
        linesOf("""{"a":[[1]],"b":{"c":{"d":1}}}""") { path, level -> true.also { asked += path to level } }
        assertEquals(listOf("" to 0, "/a" to 1, "/a/0" to 2, "/b" to 1, "/b/c" to 2), asked)
    }

    /** A comma ends every line but the last of what holds it, and stands after the bracket that closes a value. */
    @Test
    fun a_comma_ends_a_line_that_another_value_follows() {
        val lines = linesOf("""[[1,2],{"a":3},4]""")
        assertEquals(
            listOf("[", "  [", "    1,", "    2", "  ],", "  {", "    \"a\": 3", "  },", "  4", "]"),
            lines.map { it.asWritten() }
        )
        assertEquals(listOf(false, false), lines.filter { it.kind == JsonLineKind.Open }.drop(1).map { it.comma })
        assertEquals("  [ … ],", linesOf("""[[1],2]""") { path, _ -> path.isEmpty() }[1].asWritten())
    }

    /** The line that closes a value carries no name: the name stands where the value opens. */
    @Test
    fun the_closing_line_has_its_value_s_path_and_no_name() {
        val lines = linesOf("""{"a":{"b":1}}""")
        val closing = lines.filter { it.kind == JsonLineKind.Close }
        assertEquals(listOf("/a" to 1, "" to 0), closing.map { it.path to it.level })
        assertEquals(listOf(null, null), closing.map { it.name })
        assertEquals(listOf("}", "}"), closing.map { it.value })
        assertEquals("]", linesOf("[1]").last().value)
    }

    /** A name is written as JSON writes it, in its quotes and with its escapes, and an item of an array has none. */
    @Test
    fun a_name_is_written_in_its_quotes() {
        val lines = linesOf("{\"plain\":1,\"with \\\"quotes\\\"\":[2]}")
        assertEquals(listOf(null, "\"plain\"", "\"with \\\"quotes\\\"\"", null, null, null), lines.map { it.name })
    }

    /**
     * A line's number is its place in the document when all of it is open, from one. Folding changes no number: a
     * folded value is the line it opens with, and the line after it goes on from where its lines would have ended.
     */
    @Test
    fun a_line_carries_its_number_in_the_open_document_whatever_is_folded() {
        assertEquals((1..14).toList(), linesOf(PERSON).map { it.number })
        val folded = linesOf(PERSON) { path, _ -> path != "/tags" && path != "/address" }
        assertEquals(listOf(1, 2, 3, 4, 8, 12, 13, 14), folded.map { it.number })
        assertEquals(listOf(1), linesOf(PERSON) { _, _ -> false }.map { it.number })
        val nested = linesOf("""[[1,[2,3]],4]""") { path, _ -> path != "/0/1" }
        assertEquals(listOf(1, 2, 3, 4, 8, 9, 10), nested.map { it.number })
    }

    /**
     * A number is a line's alone: two members of one name share a path and are two lines, and a list keys its rows by
     * the number. A value's own count of lines is what the numbers are made of.
     */
    @Test
    fun no_two_lines_have_one_number() {
        val text = """{"a":[1,1],"a":[1,1],"b":{"a":{}}}"""
        val open = linesOf(text)
        assertEquals((1..open.size).toList(), open.map { it.number })
        assertEquals(2, open.count { it.path == "/a" && it.kind == JsonLineKind.Open })
        val folded = linesOf(text) { path, _ -> path != "/a" }
        assertEquals(folded.size, folded.map { it.number }.toSet().size)
        assertEquals(open.size, assertNotNull(parseJson(text).root).lineCount, "the lines of the open document")
        assertEquals(1, assertNotNull(parseJson("{}").root).lineCount)
        assertEquals(1, assertNotNull(parseJson("7").root).lineCount)
    }

    @Test
    fun a_line_folds_where_it_opens_a_value_or_holds_a_folded_one() {
        val lines = linesOf(PERSON) { path, _ -> path != "/tags" }
        val folding = lines.filter { it.folds }.map { it.path to it.kind }
        assertEquals(
            listOf("" to JsonLineKind.Open, "/tags" to JsonLineKind.Folded, "/address" to JsonLineKind.Open),
            folding
        )
    }

    /** The reader's limit is the deepest a document goes, and its lines are written without a call for each level. */
    @Test
    fun a_document_as_deep_as_the_limit_is_written() {
        val deep = "[".repeat(MAX_DEPTH) + "1" + "]".repeat(MAX_DEPTH)
        val lines = linesOf(deep)
        assertEquals(2 * MAX_DEPTH + 1, lines.size)
        assertEquals(MAX_DEPTH, lines[MAX_DEPTH].level)
        assertEquals("/0".repeat(MAX_DEPTH), lines[MAX_DEPTH].path)
    }

    @Test
    fun a_text_that_is_not_json_is_shown_line_by_line_as_it_is() {
        val lines = rawLines("{\n  \"a\": 1,\r\n}\n")
        assertEquals(listOf("{", "  \"a\": 1,", "}", ""), lines.map { it.value })
        assertTrue(lines.all { it.kind == JsonLineKind.Raw && it.level == 0 && it.name == null && !it.folds })
        assertEquals(listOf(1, 2, 3, 4), lines.map { it.number }, "the numbers of the lines")
        assertTrue(lines.none { it.walked }, "the focus can stand on a line of a text that is not JSON")
        assertEquals(listOf(""), rawLines("").map { it.value }, "an empty text is one empty line")
        assertEquals(listOf(false, false, false, false), lines.map { it.comma })
    }

    @Test
    fun the_paths_of_a_text_are_those_of_what_it_can_fold_down_to_a_depth() {
        assertEquals(emptySet(), jsonViewPaths(PERSON, depth = 0))
        assertEquals(emptySet(), jsonViewPaths(PERSON, depth = -1))
        assertEquals(setOf(""), jsonViewPaths(PERSON, depth = 1))
        assertEquals(setOf("", "/tags", "/address"), jsonViewPaths(PERSON, depth = 2))
        assertEquals(setOf("", "/tags", "/address"), jsonViewPaths(PERSON))
        val nested = """{"a":[[1]],"b":{"c":{"d":1}}}"""
        assertEquals(setOf("", "/a", "/b"), jsonViewPaths(nested, depth = 2))
        assertEquals(setOf("", "/a", "/a/0", "/b", "/b/c"), jsonViewPaths(nested, depth = 3))
        assertEquals(listOf("", "/a", "/a/0", "/b", "/b/c"), jsonViewPaths(nested).toList(), "in the text's order")
    }

    @Test
    fun a_text_with_nothing_to_fold_has_no_paths() {
        assertEquals(emptySet(), jsonViewPaths("42"))
        assertEquals(emptySet(), jsonViewPaths("{}"))
        assertEquals(emptySet(), jsonViewPaths("[]"))
        assertEquals(emptySet(), jsonViewPaths("[1,"), "a text that is not JSON")
        assertEquals(setOf(""), jsonViewPaths("[{}]"), "what holds nothing is not among them")
    }

    /** Given to the view as what is open, the paths of a depth show exactly the lines of that depth. */
    @Test
    fun the_paths_of_a_depth_open_the_document_so_far() {
        val root = assertNotNull(parseJson(PERSON).root)
        val paths = root.foldingPaths(1)
        val lines = root.lines { path, _ -> path in paths }
        assertEquals(
            listOf("{", "  \"id\": 42,", "  \"name\": \"Ada\",", "  \"tags\": [ … ],", "  \"address\": { … },"),
            lines.take(5).map { it.asWritten() }
        )
        assertFalse(lines.any { it.level > 1 })
        assertNull(lines.firstOrNull { it.path == "/tags/0" })
    }

    /** Where the focus can stand: on every line where a value starts, and on no line that closes one. */
    @Test
    fun the_focus_can_stand_on_a_line_where_a_value_starts() {
        val lines = linesOf(PERSON) { path, _ -> path != "/tags" }
        val walked = lines.filter { it.walked }.map { it.kind }.toSet()
        assertEquals(setOf(JsonLineKind.Open, JsonLineKind.Folded, JsonLineKind.Leaf), walked)
        assertEquals(listOf(JsonLineKind.Close, JsonLineKind.Close), lines.filterNot { it.walked }.map { it.kind })
    }

    /** What a view's button copies: the document as a pretty-printer writes it, every line of it, open. */
    @Test
    fun a_document_is_written_out_whole_two_spaces_a_level() {
        val root = assertNotNull(parseJson("""{"a":[1,{"b":null}],"c":{}}""").root)
        val written = listOf(
            "{",
            "  \"a\": [",
            "    1,",
            "    {",
            "      \"b\": null",
            "    }",
            "  ],",
            "  \"c\": {}",
            "}"
        )
        assertEquals(written.joinToString("\n"), root.asText())
        assertEquals("7", assertNotNull(parseJson(" 7 ").root).asText())
        // What a view adds to a folded line is not the document's: the count is left out of a line's own text.
        val folded = root.lines { path, _ -> path.isEmpty() }.single { it.path == "/a" }
        assertEquals("  \"a\": [ \u2026 ],", folded.asText())
    }

    /** A search looks in names and in values, in capitals or in small letters, and a search of nothing finds none. */
    @Test
    fun a_text_holds_what_a_search_looks_for_whatever_its_capitals() {
        assertTrue("\"Ada Lovelace\"".holds("love"))
        assertTrue("\"Ada Lovelace\"".holds("ADA"))
        assertTrue("42".holds("4"))
        assertFalse("\"Ada\"".holds("eve"))
        assertFalse("\"Ada\"".holds(""))
        assertFalse("\"Ada \"".holds(" "), "a search of nothing but space")
    }

    /**
     * Letters are compared as the language writes them small: in Turkish a dotless ı is I's small letter, and a dotted
     * i İ's. With no language, I's small letter is i.
     */
    @Test
    fun a_search_compares_letters_as_its_language_writes_them_small() {
        assertTrue("\"İstanbul\"".holds("i", "tr"))
        assertTrue("\"Irmak\"".holds("ı", "tr"))
        assertFalse("\"Irmak\"".holds("i", "tr"), "a dotless I in Turkish found by a dotted i")
        assertFalse("\"İstanbul\"".holds("ı", "tr"), "a dotted İ in Turkish found by a dotless ı")
        assertTrue("\"Irmak\"".holds("i"))
        val root = assertNotNull(parseJson("""{"şehir":{"ad":"Iğdır"}}""").root)
        assertEquals(setOf("", "/şehir"), root.pathsHolding("ığ", "tr"))
        assertEquals(emptySet(), root.pathsHolding("iğ", "tr"))
        assertEquals(setOf("", "/şehir"), jsonViewSearchPaths("""{"şehir":{"ad":"Iğdır"}}""", "IĞ", "tr"))
    }

    /**
     * The values a search opens: every object and array that holds what is looked for somewhere inside it, by a
     * name or by a value. A value's own name counts for what holds it, where its line is, and not for itself.
     */
    @Test
    fun the_values_that_hold_what_a_search_looks_for_are_those_around_it() {
        val root = assertNotNull(parseJson(TEAM).root)
        assertEquals(setOf("", "/lead", "/members", "/members/1"), root.pathsHolding("ada"))
        assertEquals(setOf("", "/members", "/members/0"), root.pathsHolding("grace"))
        // "lead" is the name of a member of the text's own value: that value holds it, and what "lead" names does not.
        assertEquals(setOf(""), root.pathsHolding("lead"))
        assertEquals(setOf("", "/lead", "/members", "/members/0", "/members/1"), root.pathsHolding("NAME"))
        assertEquals(emptySet(), root.pathsHolding("nobody"))
        assertEquals(emptySet(), root.pathsHolding(""))
        assertEquals(emptySet(), root.pathsHolding("  "))
        assertEquals(setOf("", "/lead"), root.pathsHolding("true"), "a value that is no string is looked in too")
        assertEquals(emptySet(), assertNotNull(parseJson("\"ada\"").root).pathsHolding("ada"), "nothing holds it")
        assertEquals(root.pathsHolding("ada"), jsonViewSearchPaths(TEAM, "ada"))
        assertEquals(emptySet(), jsonViewSearchPaths("[\"ada\",", "ada"), "a text that is not JSON")
        // A search of nothing but blanks looks for nothing, though a value has a blank in it.
        assertEquals(emptySet(), jsonViewSearchPaths("""{"a":{"b":"x y"}}""", " "), "a search of blanks")
    }

    /** A folded value says that it holds something that was found; an open one shows it, and says nothing. */
    @Test
    fun a_folded_line_says_that_it_holds_what_was_found() {
        val root = assertNotNull(parseJson(TEAM).root)
        val holding = root.pathsHolding("ada")
        val lines = root.lines(holding) { path, _ -> path.isEmpty() }
        assertEquals(
            listOf("/lead" to true, "/members" to true, "/tags" to false),
            lines.filter { it.kind == JsonLineKind.Folded }.map { it.path to it.holdsMatch }
        )
        assertTrue(root.lines(holding) { _, _ -> true }.none { it.holdsMatch }, "an open line holds a match")
    }

    /** Whether a line shows something that was found: in its name, in its value, or folded away in it. */
    @Test
    fun a_line_matches_by_its_name_by_its_value_and_by_what_is_folded_in_it() {
        val root = assertNotNull(parseJson(TEAM).root)
        val lines = root.lines(root.pathsHolding("ada")) { path, _ -> path != "/members" }
        val matching = lines.filter { it.matches("ada") }.map { it.path to it.kind }
        assertEquals(
            listOf("/lead/name" to JsonLineKind.Leaf, "/members" to JsonLineKind.Folded),
            matching
        )
        val byName = root.lines { _, _ -> true }.filter { it.matches("lead") }.map { it.path to it.kind }
        assertEquals(listOf("/lead" to JsonLineKind.Open), byName, "a name is looked in, and a bracket is not")
        // Lines that were written for no search hold nothing that was found: they match by what they say alone.
        val open = root.lines { _, _ -> true }
        assertTrue(open.none { it.matches("") }, "a search of nothing")
        assertTrue(open.none { it.matches("{") }, "a bracket is nothing to look for")
        assertEquals(listOf(2), rawLines("{\n ada,\n}").filter { it.matches("ADA") }.map { it.number })
    }

    /**
     * The way to a value is the paths of what holds it, from the text's own value in: none for that value, and
     * nothing where a path leads nowhere. A name is a path's step as RFC 6901 writes it, an item its place as a view
     * writes it, and of two members of one name the first is the one a path leads to.
     */
    @Test
    fun the_way_to_a_value_is_the_paths_of_what_holds_it() {
        val root = assertNotNull(parseJson(WAYS).root)
        assertEquals(emptySet(), root.wayTo(""))
        assertEquals(setOf(""), root.wayTo("/id"))
        assertEquals(setOf("", "/user", "/user/tags"), root.wayTo("/user/tags/1"))
        assertEquals(setOf("", "/a~1b"), root.wayTo("/a~1b/c~0d"))
        assertEquals(setOf(""), root.wayTo("/twice"), "of two members of one name")
        assertEquals(setOf(""), root.wayTo("/none"), "a value that holds nothing is found")
        listOf("/missing", "/user/tags/2", "/user/tags/01", "/user/tags/-1", "/id/x", "user", "/user/").forEach {
            assertNull(root.wayTo(it), "a way to $it")
        }
    }

    private fun linesOf(
        text: String,
        isOpen: (String, Int) -> Boolean = { _, _ -> true }
    ): List<JsonLine> = assertNotNull(parseJson(text).root, "$text was not read").lines(isOpen = isOpen)

    /** The line as a pretty-printer writes it: two spaces a level, the name, the value and the comma. */
    private fun JsonLine.asWritten(): String = asText()

    private companion object {
        const val PERSON =
            """{"id":42,"name":"Ada","tags":["a",true],"address":{"city":"London","zip":null},"none":{},"empty":[]}"""

        /** A document of ways: values in an object in an object, names with a slash and a tilde, a name twice. */
        const val WAYS =
            """{"id":1,"user":{"tags":["a","b"]},"a/b":{"c~d":2},"twice":1,"twice":2,"none":{}}"""

        /** A document to search: a name in two places and two levels deep, and a value that holds none of it. */
        const val TEAM =
            """{"lead":{"name":"Ada","active":true},"members":[{"name":"Grace"},{"name":"ADA B."}],"tags":["x"]}"""
    }
}
