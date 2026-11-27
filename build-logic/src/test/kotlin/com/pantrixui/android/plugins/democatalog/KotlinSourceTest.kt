package com.pantrixui.android.plugins.democatalog

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * [KotlinSource] reads Kotlin without a compiler, by the formatting ktlint holds the repository to. What it reads is
 * what the sample app shows as a component's signature and as an example's code, so what it gets wrong is shown
 * wrong: these are the shapes the library's sources and the app's examples are written in.
 */
class KotlinSourceTest {
    private fun source(text: String) = KotlinSource("com/pantrixui/Sample.kt", text.trimIndent() + "\n")

    private fun KotlinSource.named(name: String) = declarations.single { it.name == name }

    @Test
    fun a_comment_and_the_inside_of_a_string_are_no_code() {
        val read = source(
            """
            // fun inALineComment() {}
            /* fun inABlockComment() {} /* and one inside it */ still a comment */
            val text = "fun inAString() { }"
            val raw = ""${'"'}
            fun inARawString() {}
            ""${'"'}
            fun real() {}
            """
        )
        assertEquals(listOf("text", "raw", "real"), read.declarations.map { it.name })
        // A raw string's lines and its closing quotes stand in the first column, and are its property's.
        assertTrue(read.named("raw").text.endsWith("fun inARawString() {}\n\"\"\""), read.named("raw").text)
        // The quotes stay, so that the code still shows a string stands there.
        assertTrue("val text = \"" in read.code, read.code)
        assertFalse("inAString" in read.code, read.code)
        assertEquals(read.text.length, read.code.length)
    }

    /**
     * A property whose value is a raw string closed in the first column, with a call after its quotes, is its whole
     * declaration: an example's code shows all of it, and the next declaration is one of its own.
     */
    @Test
    fun a_raw_string_that_closes_in_the_first_column_is_its_property_s_whole_value() {
        val read = source(
            """
            private val TASKS = ""${'"'}
            TODO: write the changelog
            DONE: raise the version
            ""${'"'}.trimStart()

            fun next() {}
            """
        )
        assertEquals(listOf("TASKS", "next"), read.declarations.map { it.name })
        assertTrue(read.named("TASKS").text.endsWith("\"\"\".trimStart()"), read.named("TASKS").text)
    }

    @Test
    fun a_bracket_in_a_character_or_in_a_template_does_not_open_one() {
        val read = source(
            """
            val open = '{'
            val quote = '"'
            val escaped = '\''
            val told = "a ${'$'}{names.joinToString("}") { "(" + it }} b"
            fun after() {}
            """
        )
        assertEquals(listOf("open", "quote", "escaped", "told", "after"), read.declarations.map { it.name })
    }

    @Test
    fun a_declaration_is_read_with_its_kind_its_modifiers_and_its_annotations() {
        val read = source(
            """
            @Composable
            @Sampled("first", second = 2)
            internal fun Shown() {}

            private const val LIMIT = 3

            public data class Pair(val first: Int)

            fun interface Listener {
                fun heard()
            }

            typealias Slot = () -> Unit
            """
        )
        val shown = read.named("Shown")
        assertEquals("fun", shown.kind)
        assertEquals(setOf("internal"), shown.modifiers)
        assertEquals(listOf("Composable", "Sampled"), shown.annotations.map { it.name })
        assertEquals("\"first\", second = 2", shown.annotation("Sampled")?.arguments)
        assertNull(shown.annotation("Composable")?.arguments)
        assertFalse(shown.isPublic)

        assertEquals(setOf("private", "const"), read.named("LIMIT").modifiers)
        assertEquals("class", read.named("Pair").kind)
        assertTrue(read.named("Pair").isPublic)
        // `fun interface` is an interface, and `fun` its modifier.
        assertEquals("interface", read.named("Listener").kind)
        assertEquals("typealias", read.named("Slot").kind)
    }

    @Test
    fun an_annotation_s_name_is_read_without_its_package_and_its_use_site() {
        val read = source(
            """
            @androidx.compose.runtime.Composable
            @get:JvmName("named")
            fun Shown() {}
            """
        )
        assertEquals(listOf("Composable", "JvmName"), read.named("Shown").annotations.map { it.name })
    }

    @Test
    fun an_extension_is_read_with_what_it_is_declared_on() {
        val read = source(
            """
            fun ButtonVariant.colors(): ButtonColors = ButtonColors()
            val PantrixColor.soft: Color get() = container
            fun <T> List<T>.second(): T = this[1]
            fun plain() {}
            """
        )
        assertEquals("ButtonVariant", read.named("colors").receiver)
        assertEquals("PantrixColor", read.named("soft").receiver)
        assertEquals("List<T>", read.named("second").receiver)
        assertNull(read.named("plain").receiver)
    }

    @Test
    fun the_documentation_of_a_declaration_is_the_comment_right_above_it() {
        val read = source(
            """
            /** Said of the first. */
            fun first() {}

            /** Said of nothing: code stands between. */
            private val between = 1
            fun second() {}

            /* A note, not documentation. */
            fun third() {}

            /** Said of the fourth, over its annotation. */
            @Composable
            fun fourth() {}
            """
        )
        assertEquals("/** Said of the first. */", read.named("first").doc)
        assertNull(read.named("second").doc)
        assertNull(read.named("third").doc)
        assertEquals("/** Said of the fourth, over its annotation. */", read.named("fourth").doc)
    }

    @Test
    fun parameters_are_read_with_their_types_and_their_defaults_as_written() {
        val read = source(
            """
            @Composable
            fun Shown(
                text: String,
                modifier: Modifier = Modifier,
                // A note for whoever reads the source.
                shape: Shape = PantrixTheme.style(key = ButtonStyle, override = style)
                    .shape
                    .toShape(),
                colors: Map<String, List<Int>> = emptyMap(),
                enabled: Boolean = count >= 0 && limit != 3,
                noinline onClick: (index: Int, name: String) -> Unit = { _, _ -> },
                @StringRes label: Int? = null,
                vararg rest: String
            ) {}
            """
        )
        val parameters = read.named("Shown").parameters
        assertEquals(
            listOf("text", "modifier", "shape", "colors", "enabled", "onClick", "label", "rest"),
            parameters.map { it.name }
        )
        assertEquals(
            listOf(
                "String",
                "Modifier",
                "Shape",
                "Map<String, List<Int>>",
                "Boolean",
                "(index: Int, name: String) -> Unit",
                "Int?",
                "String"
            ),
            parameters.map { it.type }
        )
        assertNull(parameters[0].default)
        assertEquals("Modifier", parameters[1].default)
        // A default over several lines is one default, moved to the first column, and its commas part nothing.
        assertEquals(
            "PantrixTheme.style(key = ButtonStyle, override = style)\n    .shape\n    .toShape()",
            parameters[2].default
        )
        assertEquals("emptyMap()", parameters[3].default)
        // A comparison's `=` is not the default's.
        assertEquals("count >= 0 && limit != 3", parameters[4].default)
        assertEquals("{ _, _ -> }", parameters[5].default)
        assertEquals("null", parameters[6].default)
    }

    @Test
    fun a_default_over_several_lines_keeps_the_indent_it_has_from_its_parameter_s_line() {
        val read = source(
            """
            fun Shown(
                onClick: () -> Unit = {
                    first()
                    second()
                },
                overrides: Overrides =
                    inherited(Local) {
                        Overrides.None
                    },
                one: Int = 1, two: Int = 2
            ) {}
            """
        )
        val parameters = read.named("Shown").parameters
        assertEquals("{\n    first()\n    second()\n}", parameters[0].default)
        // One that starts on the line under its `=` is moved by the indent its lines share.
        assertEquals("inherited(Local) {\n    Overrides.None\n}", parameters[1].default)
        assertEquals(listOf("1", "2"), parameters.drop(2).map { it.default })
    }

    @Test
    fun a_signature_is_what_is_declared_without_what_it_does_and_without_the_notes_in_it() {
        val read = source(
            """
            @Composable
            public fun Shown(
                text: String, // what is shown
                /** Said above a parameter. */
                modifier: Modifier = Modifier
            ): Unit {
                body()
            }

            fun short(count: Int = 3): Int = count * 2
            """
        )
        assertEquals(
            "fun Shown(\n    text: String,\n    modifier: Modifier = Modifier\n): Unit",
            read.named("Shown").signature
        )
        assertEquals("fun short(count: Int = 3): Int", read.named("short").signature)
    }

    /**
     * The names a code mentions are what it calls and what its strings put in. A word that a string or a comment says
     * is no name of anything, though it be spelt as one.
     */
    @Test
    fun the_names_of_a_code_are_in_its_code_and_in_the_values_of_its_strings_not_in_their_words() {
        val read = source(
            """
            fun shown() {
                // Total is said in a comment
                val label = "Count: ${'$'}{ITEMS.size} of ${'$'}limit, not WORDS"
                draw(label)
            }
            """
        )
        val named = setOf("shown", "label", "ITEMS", "size", "limit", "draw")
        assertEquals(named, named intersect read.names)
        assertEquals(emptySet(), setOf("Total", "Count", "WORDS", "not", "of") intersect read.names)
    }

    /**
     * A name stands on its own where it is called by itself. After a dot it is a member of what stands before it, and
     * before a `=` it names an argument or something new: neither is a call of what the file imports by that name.
     */
    @Test
    fun a_name_stands_on_its_own_where_no_dot_is_before_it_and_no_equals_sign_after() {
        val read = source(
            """
            fun shown() {
                val own = ownColors()
                Row(title = style.title, modifier = Modifier.padding(4.dp)) {
                    Label("${'$'}{settings.title.here} of ${'$'}total")
                    if (count == limit) report?.invoke("done")
                }
            }
            """
        )
        val standing = listOf("ownColors", "Row", "style", "Modifier", "Label", "count", "limit", "report")
        assertEquals(standing, read.standing.filter { it in standing })
        // What a string puts in is read after the code, in the order it is written.
        assertEquals(listOf("settings", "total"), read.standing.toList().takeLast(2))
        val others = setOf("title", "here", "padding", "dp", "invoke", "own", "modifier")
        assertEquals(emptySet(), others intersect read.standing)
    }

    /** An import is known by the name the code calls it by, with the package it is of. */
    @Test
    fun an_import_is_read_by_the_name_the_code_calls_it_by() {
        val read = source(
            """
            package demo.samples

            import demo.page.LocalExampleEvents
            import demo.theme.ownColors as colours
            import Rootless

            // import demo.page.InAComment
            val text = "import demo.page.InAString"
            """
        )
        val imports = mapOf("LocalExampleEvents" to "demo.page", "colours" to "demo.theme", "Rootless" to "")
        assertEquals(imports, read.imports)
    }

    /**
     * What a type's companion declares for its callers is read apart from the type's own members: it is called on the
     * type's name. A companion callers cannot see declares nothing for them.
     */
    @Test
    fun what_a_companion_declares_is_read_apart_from_the_type_s_own() {
        val read = source(
            """
            public class Scale(public val steps: Int) {
                /** How many there are. */
                public val size: Int get() = steps

                /** The scales there are. */
                public companion object {
                    /** The usual one. */
                    public val Default: Scale = Scale(4)

                    /** A scale of [steps]. */
                    public fun of(steps: Int): Scale = Scale(steps)

                    internal val Hidden: Scale = Scale(0)

                    override fun toString(): String = "Scales"
                }
            }

            public class Closed {
                private companion object {
                    val Kept = 1
                }
            }

            public class Plain(public val value: Int)
            """
        )
        val scale = read.named("Scale")
        assertEquals(listOf("size"), scale.members.map { it.name })
        assertEquals(listOf("Default", "of"), scale.companionMembers.map { it.name })
        assertEquals("/** The usual one. */", scale.companionMembers.first().doc)
        assertEquals("fun of(steps: Int): Scale", scale.companionMembers.last().signature)
        assertEquals(emptyList(), read.named("Closed").companionMembers)
        assertEquals(emptyList(), read.named("Plain").companionMembers)
    }

    /** A caller does not write `public`: the signature shows what is called. */
    @Test
    fun a_signature_leaves_public_out() {
        val read = source(
            """
            public fun answer(): Boolean = true

            fun plain(count: Int): Int = count
            """
        )
        assertEquals("fun answer(): Boolean", read.named("answer").signature)
        assertEquals("fun plain(count: Int): Int", read.named("plain").signature)
    }

    @Test
    fun a_body_is_what_stands_between_the_braces_or_after_the_equals_at_the_first_column() {
        val read = source(
            """
            fun block() {
                Row(
                    modifier = Modifier
                ) {
                    Text("a { b }")
                }
            }

            fun expression(): Int = listOf(1, 2)
                .sum()

            fun under(): Int =
                compute(
                    1
                )

            private const val LIMIT = 99

            interface Declared {
                fun nothing()
            }
            """
        )
        assertEquals(
            "Row(\n    modifier = Modifier\n) {\n    Text(\"a { b }\")\n}",
            read.named("block").body
        )
        // What goes on under an `=` keeps the indent it has from the line it started on.
        assertEquals("listOf(1, 2)\n    .sum()", read.named("expression").body)
        assertEquals("compute(\n    1\n)", read.named("under").body)
        assertEquals("99", read.named("LIMIT").body)
        assertNull(read.named("Declared").members.single().body)
    }

    @Test
    fun a_class_lists_its_constructor_s_parameters_with_what_is_said_above_each() {
        val read = source(
            """
            class Colors(
                /** The fill. */
                val container: Color,
                val content: Color = Color.Unspecified,
                private val hidden: Int = 0,
                plain: Int = 1
            )
            """
        )
        val parameters = read.named("Colors").parameters
        assertEquals(listOf("container", "content", "hidden", "plain"), parameters.map { it.name })
        assertEquals("/** The fill. */", parameters[0].doc)
        assertNull(parameters[1].doc)
        assertEquals(listOf(true, true, false, false), parameters.map { it.isPublicProperty })
    }

    @Test
    fun a_constructor_callers_cannot_call_is_left_out_but_for_the_properties_it_declares() {
        val read = source(
            """
            class State<T> internal constructor(
                val value: T,
                internal val scope: Scope,
                seed: Int
            ) {
                fun show() {}
            }
            """
        )
        val state = read.named("State")
        assertEquals(listOf("value"), state.parameters.map { it.name })
        assertEquals("class State<T>", state.signature)
        assertEquals(listOf("show"), state.members.map { it.name })
    }

    @Test
    fun an_enum_lists_its_entries_with_what_is_said_above_each() {
        val read = source(
            """
            enum class Size { Small, Medium, Large }

            enum class Tone(val weight: Int) {
                /** The quiet one. */
                Soft(1),

                /** The loud one. */
                Strong(2) {
                    override fun toString() = "strong"
                };

                fun heavier(): Tone = Strong
            }
            """
        )
        assertEquals(listOf("Small", "Medium", "Large"), read.named("Size").enumEntries.map { it.first })
        val tone = read.named("Tone")
        assertEquals(listOf("Soft", "Strong"), tone.enumEntries.map { it.first })
        assertEquals(listOf("/** The quiet one. */", "/** The loud one. */"), tone.enumEntries.map { it.second })
        assertEquals(listOf("weight"), tone.parameters.map { it.name })
    }

    @Test
    fun a_type_s_members_are_what_it_declares_for_its_callers() {
        val read = source(
            """
            class Holder {
                /** Said of the property. */
                val shown: Boolean get() = true

                var count: Int by mutableStateOf(0)
                    private set

                fun show(
                    now: Boolean = true
                ) {}

                internal fun hidden() {}

                private val secret = 1

                override fun toString(): String = "holder"

                class Case

                companion object {
                    val None = Holder()
                }
            }

            fun top() {}
            """
        )
        val members = read.named("Holder").members
        assertEquals(listOf("shown", "count", "show", "Case"), members.map { it.name })
        assertEquals("/** Said of the property. */", members[0].doc)
        assertEquals("fun show(\n    now: Boolean = true\n)", members[2].signature)
        assertTrue(read.named("top").members.isEmpty())
    }

    @Test
    fun a_line_is_counted_from_one() {
        val read = source(
            """
            package com.pantrixui

            fun first() {}

            @Composable
            fun second() {}
            """
        )
        assertEquals("com.pantrixui", read.packageName)
        assertEquals(3, read.named("first").line)
        // The line of what is declared, past its annotations.
        assertEquals(6, read.named("second").line)
        assertEquals("", source("fun alone() {}").packageName)
    }

    @Test
    fun text_is_moved_to_the_first_column_by_the_indent_all_its_lines_share() {
        assertEquals("a\n    b\nc", "\n    a\n        b\n    c\n".atFirstColumn())
        // What stands on the line of an opening bracket has no indent, and does not count among the others'.
        assertEquals("a(\n    b\n)", "a(\n        b\n    )".atFirstColumn())
        assertEquals("", "\n   \n".atFirstColumn())
        assertEquals("a b c", "  a\n     b\n c ".oneLine())
    }
}
