package com.pantrixui.android.plugins.democatalog

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** A documentation comment as the sample app shows it: paragraphs, list items, code, and what its tags name. */
class DocumentationTest {
    private fun of(comment: String) = Documentation.of(comment.trimIndent())

    @Test
    fun no_comment_says_nothing() {
        val said = Documentation.of(null)
        assertTrue(said.blocks.isEmpty())
        assertTrue(said.named.isEmpty())
        assertEquals("", said.text)
        assertEquals("", said.returns)
    }

    @Test
    fun a_paragraph_over_several_lines_is_one_line_and_a_blank_line_parts_two() {
        val said = of(
            """
            /**
             * A count or a status dot,
             * usually put on another element.
             *
             * Without a count the badge is a dot.
             */
            """
        )
        assertEquals(
            listOf("A count or a status dot, usually put on another element.", "Without a count the badge is a dot."),
            said.blocks
        )
        assertEquals(said.blocks.joinToString("\n\n"), said.text)
    }

    @Test
    fun a_comment_on_one_line_is_read_too() {
        assertEquals(listOf("The fill."), Documentation.of("/** The fill. */").blocks)
    }

    @Test
    fun a_list_item_goes_on_in_indented_lines_and_ends_at_a_line_that_is_not() {
        val said = of(
            """
            /**
             * What it does:
             * - **First.** It is written
             *   over two lines.
             * - Second.
             * After the list.
             */
            """
        )
        assertEquals(listOf("What it does:", "After the list."), said.paragraphs)
        assertEquals(listOf("**First.** It is written over two lines.", "Second."), said.bullets)
        // In the text an item keeps its mark, which the app draws as a dot.
        assertEquals("- Second.", said.blocks[2])
    }

    @Test
    fun a_fenced_block_is_kept_line_by_line_with_its_indent_and_its_blank_lines() {
        val said = of(
            """
            /**
             * Before.
             * ```
             * Row {
             *     Text("[a]")
             *
             *     Text("b")
             * }
             * ```
             * After.
             */
            """
        )
        assertEquals(3, said.blocks.size)
        // A blank line inside the fence keeps a space: an empty one would part the block in the app.
        assertEquals("```\nRow {\n    Text(\"[a]\")\n \n    Text(\"b\")\n}\n```", said.blocks[1])
        assertEquals("After.", said.blocks[2])
    }

    /**
     * A line of code may start as a tag does: an annotation at the head of a sample. Inside a fence it is the
     * sample's, and what the comment says goes on after it; the tags start at the first such line outside one.
     */
    @Test
    fun a_line_in_a_fence_that_starts_as_a_tag_does_is_code_and_no_tag() {
        val said = of(
            """
            /**
             * Draws it.
             *
             * ```
             * @Composable
             * fun Sample() = Unit
             * ```
             *
             * After the sample.
             *
             * @param name what it is called.
             * @return nothing.
             */
            """
        )
        val sample = "```\n@Composable\nfun Sample() = Unit\n```"
        assertEquals(listOf("Draws it.", sample, "After the sample."), said.blocks)
        assertEquals(mapOf("name" to "what it is called."), said.named)
        assertEquals("nothing.", said.returns)
    }

    /** A fence that is never closed takes the rest of the comment: what stands under it is code, tags and all. */
    @Test
    fun a_fence_that_is_not_closed_holds_everything_under_it() {
        val said = of(
            """
            /**
             * Draws it.
             * ```
             * @Composable
             * @param name not a tag here.
             */
            """
        )
        assertEquals(emptyMap(), said.named)
        assertEquals("Draws it.", said.blocks.first())
        assertEquals(2, said.blocks.size)
    }

    @Test
    fun a_link_becomes_the_name_as_code_and_what_is_code_already_is_left_alone() {
        assertEquals("See `PantrixBadge`, `Badge.count`.", Documentation.inline("See [PantrixBadge], [Badge.count]."))
        assertEquals("the style", Documentation.inline("[the style][ButtonStyle]"))
        assertEquals("the guide", Documentation.inline("[the guide](https://example.com/a)"))
        // A target named with its package is shown by its name: the package says nothing the app can use.
        assertEquals(
            "In `PantrixText` and `PantrixWindow.isSizeKnown`.",
            Documentation.inline(
                "In [com.pantrixui.android.components.elements.text.PantrixText] and " +
                    "[com.pantrixui.android.foundation.adaptive.PantrixWindow.isSizeKnown]."
            )
        )
        // What is already written as code keeps its package, and a member of a value is no package.
        assertEquals("`androidx.compose.ui.Modifier`", Documentation.inline("`androidx.compose.ui.Modifier`"))
        assertEquals("`window.isNarrow`", Documentation.inline("[window.isNarrow]"))
        // An index between backticks is no link, and an empty pair of brackets is none either.
        assertEquals("`items[0]` of `List`", Documentation.inline("`items[0]` of [List]"))
        assertEquals("a [ ] box", Documentation.inline("a [ ] box"))
    }

    @Test
    fun what_a_tag_names_is_kept_by_the_name_and_goes_on_in_the_lines_under_it() {
        val said = of(
            """
            /**
             * A badge.
             *
             * @param count the number to show,
             *   or null for a dot.
             * @property tone the colour role of [PantrixBadge].
             * @return nothing a parameter is said by.
             *   Nor this line.
             * @param empty
             */
            """
        )
        assertEquals(listOf("A badge."), said.blocks)
        assertEquals(
            mapOf(
                "count" to "the number to show, or null for a dot.",
                "tone" to "the colour role of `PantrixBadge`.",
                "empty" to ""
            ),
            said.named
        )
    }

    /**
     * What a function gives back is said in a tag that names nothing: its text starts right after the tag, and goes
     * on in the lines under it as any tag's does. It is kept by itself, and is no parameter's text and no paragraph.
     */
    @Test
    fun what_a_function_gives_back_is_read_from_its_tag_over_the_lines_it_is_written_on() {
        val said = of(
            """
            /**
             * The paths of a document.
             *
             * @param depth how many levels are counted.
             * @return the paths [PantrixJsonView] can fold,
             *   in the order the text writes them.
             * @param json the text.
             */
            """
        )
        assertEquals("the paths `PantrixJsonView` can fold, in the order the text writes them.", said.returns)
        assertEquals(mapOf("depth" to "how many levels are counted.", "json" to "the text."), said.named)
        assertEquals(listOf("The paths of a document."), said.blocks)
        // On one line with the comment's own marks, and with nothing but the tag on its line.
        assertEquals("whether it is open.", Documentation.of("/** @return whether it is open. */").returns)
        assertEquals("the paths.", of("/**\n * @return\n *   the paths.\n */").returns)
    }

    @Test
    fun a_comment_without_the_tag_says_nothing_of_what_is_given_back() {
        assertEquals("", of("/**\n * A badge.\n *\n * @param count the number to show.\n */").returns)
        // The tag by itself says nothing, and a word of a sentence is no tag.
        assertEquals("", of("/**\n * A badge.\n *\n * @return\n */").returns)
        assertEquals("", Documentation.of("/** What `@return` says is read. */").returns)
    }

    /** A tag the app shows nothing of says nothing, and neither do the lines under it: they are no part of the last. */
    @Test
    fun a_tag_of_another_kind_and_the_lines_under_it_are_left_out() {
        val said = of(
            """
            /**
             * A badge.
             *
             * @return the badge.
             * @throws IllegalArgumentException when the count is negative,
             *   which no badge shows.
             * @returns nothing: no tag is written so.
             * @param count the number to show.
             * @see PantrixBadge
             *   and what stands under it.
             */
            """
        )
        assertEquals("the badge.", said.returns)
        assertEquals(mapOf("count" to "the number to show."), said.named)
        assertEquals(listOf("A badge."), said.blocks)
    }

    /** What is thrown is kept apart from what the parameters are, each with its type as code. */
    @Test
    fun what_is_thrown_is_read_with_its_type() {
        val said = of(
            """
            /**
             * A span of days.
             *
             * @param end its last day.
             * @throws IllegalArgumentException where [end] comes before
             *   the first.
             * @return the span.
             */
            """
        )
        assertEquals(listOf("`IllegalArgumentException` where `end` comes before the first."), said.throws)
        assertEquals(mapOf("end" to "its last day."), said.named)
        assertEquals("the span.", said.returns)
        assertEquals(listOf("`ILLEGALARGUMENTEXCEPTION` WHERE `END` COMES BEFORE THE FIRST."), said.translated(String::uppercase).throws)
    }
}
