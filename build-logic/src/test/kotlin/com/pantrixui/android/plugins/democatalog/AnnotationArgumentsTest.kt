package com.pantrixui.android.plugins.democatalog

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The arguments of `@DemoPage` and `@DemoExample`, read from how they are written. */
class AnnotationArgumentsTest {
    @Test
    fun an_annotation_without_arguments_has_none() {
        val arguments = AnnotationArguments.read(null)
        assertNull(arguments.string("title", 1))
        assertNull(arguments.entry("component", 0))
        assertTrue(arguments.strings("uses", 2).isEmpty())
        assertFalse(arguments.flag("windowed", 3))
    }

    @Test
    fun an_argument_is_found_by_its_place_or_by_its_name() {
        val byPlace = AnnotationArguments.read("""DemoComponent.Badge, "Nokta ve sayı", ["Helper", "Other"], true""")
        assertEquals("Badge", byPlace.entry("component", 0))
        assertEquals("Nokta ve sayı", byPlace.string("title", 1))
        assertEquals(listOf("Helper", "Other"), byPlace.strings("uses", 2))
        assertTrue(byPlace.flag("windowed", 3))

        val byName = AnnotationArguments.read(
            """windowed = true, title = "Başlık", component = DemoComponent.Button, uses = ["Helper"]"""
        )
        assertEquals("Button", byName.entry("component", 0))
        assertEquals("Başlık", byName.string("title", 1))
        assertEquals(listOf("Helper"), byName.strings("uses", 2))
        assertTrue(byName.flag("windowed", 3))
    }

    @Test
    fun an_argument_given_by_name_after_the_ones_given_by_place_is_found() {
        val arguments = AnnotationArguments.read("""DemoComponent.Sheet, "Başlık", windowed = true""")
        assertEquals("Sheet", arguments.entry("component", 0))
        assertTrue(arguments.strings("uses", 2).isEmpty())
        assertTrue(arguments.flag("windowed", 3))
        val off = AnnotationArguments.read("""DemoComponent.Sheet, "Başlık", windowed = false""")
        assertFalse(off.flag("windowed", 3))
    }

    @Test
    fun a_string_is_read_with_its_escapes_and_joined_where_it_is_written_in_parts() {
        val arguments = AnnotationArguments.read(
            """
            DemoComponent.Text,
            "Uzun bir \"başlık\", " + // a note between the parts
                "iki satırda\tA",
            api = [
                "PantrixText",
                "TextRole"
            ]
            """.trimIndent()
        )
        assertEquals("Uzun bir \"başlık\", iki satırda\tA", arguments.string("title", 1))
        assertEquals(listOf("PantrixText", "TextRole"), arguments.strings("api", 1))
    }

    @Test
    fun a_comma_or_a_bracket_inside_a_string_parts_nothing() {
        val arguments = AnnotationArguments.read("""DemoComponent.Menu, "Bir, iki [üç] = dört", ["a, b"]""")
        assertEquals("Bir, iki [üç] = dört", arguments.string("title", 1))
        assertEquals(listOf("a, b"), arguments.strings("uses", 2))
    }

    @Test
    fun what_is_asked_for_as_another_kind_than_it_is_written_is_not_there() {
        val arguments = AnnotationArguments.read("""DemoComponent.Menu, "Başlık"""")
        assertNull(arguments.string("component", 0))
        assertNull(arguments.entry("title", 1))
        assertTrue(arguments.strings("title", 1).isEmpty())
    }
}
