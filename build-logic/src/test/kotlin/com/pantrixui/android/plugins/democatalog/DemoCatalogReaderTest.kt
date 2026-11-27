package com.pantrixui.android.plugins.democatalog

import org.gradle.api.GradleException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The catalogue as [DemoCatalogReader] reads it from an app's samples and a library's sources, both written here as
 * they are written in the repository. The sample app's own tests check what the reader makes of the real sources;
 * these check what it does with each shape by itself, the wrong ones among them, which the real sources do not have.
 */
class DemoCatalogReaderTest {
    private val badgePath = "ui/components/src/main/kotlin/com/pantrixui/android/components/elements/badge/Badge.kt"

    private val library =
        """
        package com.pantrixui.android.components.elements.badge

        private const val DEFAULT_MAX_COUNT = 99
        private val Indent = 4.dp
        private val Computed = Indent * 2

        /**
         * A count or a status dot.
         *
         * - Above [maxCount] it reads `99+`.
         *
         * @param count the number to show, or null for a dot.
         * @param maxCount the largest number that is written out.
         */
        @Composable
        public fun PantrixBadge(
            modifier: Modifier = Modifier,
            count: Int? = null,
            maxCount: Int = DEFAULT_MAX_COUNT,
            inset: Dp = Indent,
            outset: Dp = Computed,
            limit: Int = Int.DEFAULT_MAX_COUNT,
            icon: ImageVector? = tone.icon(),
            colors: BadgeColors = rememberColors(tone, dark = isDark()),
            shape: Shape = shapeOf(tone)
        ) {
        }

        /** The same badge, with a label. */
        @Composable
        public fun PantrixBadge(
            label: String,
            modifier: Modifier = Modifier
        ) {
        }

        /** The tone's own icon; a neutral badge has none. */
        private fun BadgeTone.icon(): ImageVector? = null

        /** The colours of [tone], dark where asked: what a badge inside a dark theme takes. */
        internal fun rememberColors(
            tone: BadgeTone,
            dark: Boolean
        ): BadgeColors = BadgeColors()

        /** The colours of [tone] as the system is. */
        public fun rememberColors(tone: BadgeTone): BadgeColors = BadgeColors()

        private fun isDark(): Boolean = false

        /** The shape a badge of [tone] has. */
        public fun shapeOf(tone: BadgeTone): Shape = CircleShape

        /** The colour role a badge is filled from. */
        public enum class BadgeTone {
            /** The brand's. */
            Primary,
            Neutral
        }

        /**
         * What a badge is painted with.
         *
         * @property container the fill.
         * @return nothing: a class gives nothing back.
         */
        public class BadgeColors(
            public val container: Color = Color.Unspecified,
            /** What is written on the fill. */
            public val content: Color = Color.Unspecified
        ) {
            /**
             * Whether nothing is set.
             *
             * @return nothing a property is shown with.
             */
            public val isEmpty: Boolean
                get() = container == Color.Unspecified

            /**
             * These colours with [other]'s over them.
             *
             * @param other the colours laid over these.
             * @return colours of their own: neither these
             *   nor [other] are changed.
             */
            public fun merge(
                other: BadgeColors,
                steps: Int = DEFAULT_MAX_COUNT
            ): BadgeColors = other

            /** The colours the library names itself. */
            public companion object {
                /** Nothing set: every colour is the theme's. */
                public val None: BadgeColors = BadgeColors()

                /**
                 * The colours of a badge on [ground].
                 *
                 * @param ground what the badge sits on.
                 * @return colours that are read on it.
                 */
                public fun on(ground: Color): BadgeColors = BadgeColors()

                internal val Kept: BadgeColors = BadgeColors()
            }
        }

        /**
         * The colours of this tone.
         *
         * @return the colours a badge of this tone is painted with.
         */
        public fun BadgeTone.colors(): BadgeColors = BadgeColors()

        internal fun hiddenFromCallers() {}
        """.trimIndent()

    private val otherFile =
        """
        package com.pantrixui.android.components.elements.chip

        /** Another file's own icon: no badge's default means this one. */
        private fun icon(): ImageVector? = null

        /** Whether the theme around the call is dark. */
        internal fun isDark(): Boolean = false
        """.trimIndent()

    private val samples =
        """
        package com.pantrixui.android.demo.samples

        /**
         * Bir şeyin üstünde duran küçük bir işaret.
         *
         * İkinci paragraf.
         *
         * - **Sayı ya da nokta.** `count` verilmezse nokta.
         * - **Tonlar.** Her renk rolü.
         */
        @DemoPage(DemoComponent.Badge, api = ["PantrixBadge", "BadgeTone", "BadgeColors", "BadgeTone.colors"])
        internal object BadgeDemo

        /** Tek başına bir rozet. */
        @DemoExample(DemoComponent.Badge, "Nokta ve sayı")
        @Composable
        internal fun BadgeDotAndCount() {
            Row {
                PantrixBadge(count = 3)
            }
        }

        /**
         * Olan biteni kartına bildirir.
         */
        @DemoExample(DemoComponent.Badge, "Basılan rozet", uses = ["BadgeRow"], windowed = true, folds = true)
        @Composable
        internal fun BadgePressed() {
            val report = LocalExampleEvents.current
            BadgeRow(onClick = { report("Basıldı") })
        }

        @Composable
        private fun BadgeRow(onClick: () -> Unit) {
            PantrixBadge(count = 1)
        }
        """.trimIndent()

    private val samplesPath = "app/src/main/kotlin/com/pantrixui/android/demo/samples/BadgeSamples.kt"

    private fun reader(
        samples: String = this.samples,
        turkish: Translations = Translations(emptyMap()),
        english: Translations = Translations(emptyMap(), under = Translations.DEMO)
    ) = DemoCatalogReader(
        samples = listOf(KotlinSource(samplesPath, samples)),
        library = listOf(KotlinSource(badgePath, library), KotlinSource("ui/com/pantrixui/chip/Chip.kt", otherFile)),
        turkish = turkish,
        english = english
    )

    private fun read(
        samples: String = this.samples,
        translations: Translations = Translations(emptyMap())
    ): List<PageSpec> = reader(samples, turkish = translations).read()

    private fun badge(translations: Translations = Translations(emptyMap())) =
        read(translations = translations).single()

    /**
     * A component's description and keywords are asked for in Turkish although no page shows them: the documents for
     * coding assistants say them, so a file the report writes keeps them and one left out is counted.
     */
    @Test
    fun a_component_s_words_are_asked_for_in_turkish() {
        val annotated = library.replaceFirst(
            "@Composable\npublic fun PantrixBadge(",
            "@PantrixComponent(name = \"Badge\", category = \"elements\", description = \"A count or a dot.\", " +
                "keywords = [\"count\", \"dot\"])\n@Composable\npublic fun PantrixBadge("
        )
        val file = "components/elements/badge/Badge.md"
        val turkish = Translations(mapOf(file to "# components/elements/badge/Badge.kt\n\n> count, dot\nsayı, nokta\n"))
        DemoCatalogReader(
            samples = listOf(KotlinSource(samplesPath, samples)),
            library = listOf(KotlinSource(badgePath, annotated)),
            turkish = turkish
        ).read()
        assertEquals("A count or a dot.", turkish.untranslated.getValue(file).first())
        assertTrue(turkish.asIsWanted().getValue(file).contains("> count, dot\nsayı, nokta"))
    }

    private fun PageSpec.api(name: String) = api.first { it.name == name }

    private fun ApiSpec.parameter(name: String) = parameters.single { it.name == name }

    @Test
    fun a_page_is_its_summary_its_features_and_its_examples_in_the_order_they_are_written() {
        val page = badge()
        assertEquals("Badge", page.component)
        assertEquals("Bir şeyin üstünde duran küçük bir işaret.\n\nİkinci paragraf.", page.summary.tr)
        assertEquals(
            listOf("**Sayı ya da nokta.** `count` verilmezse nokta.", "**Tonlar.** Her renk rolü."),
            page.features.map { it.tr }
        )
        // What has no English yet is the same in both languages: the app shows it as it is written.
        assertEquals(page.summary.tr, page.summary.en)
        assertEquals(listOf("BadgeDotAndCount", "BadgePressed"), page.examples.map { it.name })
    }

    @Test
    fun an_example_is_its_title_what_is_said_above_it_and_its_body_as_code() {
        val example = badge().examples.first()
        assertEquals("Nokta ve sayı", example.title.tr)
        assertEquals("Tek başına bir rozet.", example.description.tr)
        assertEquals("Row {\n    PantrixBadge(count = 3)\n}", example.code.tr)
        assertEquals("com.pantrixui.android.demo.samples.BadgeDotAndCount", example.function)
        // Its twin stands in a package of its own, under the same name.
        assertEquals("com.pantrixui.android.demo.samples.en.BadgeDotAndCount", example.english)
        assertFalse(example.events)
        assertFalse(example.windowed)
        assertFalse(example.folds)
    }

    @Test
    fun what_an_example_uses_stands_under_its_code_and_what_it_reports_is_read_from_its_code() {
        val example = badge().examples.last()
        val code = example.code.tr
        assertTrue(code.startsWith("val report = LocalExampleEvents.current\n"), code)
        // A blank line parts what it uses from its own code.
        val helper = "\n\n@Composable\nprivate fun BadgeRow(onClick: () -> Unit) {\n    PantrixBadge(count = 1)\n}"
        assertTrue(code.endsWith(helper), code)
        assertTrue(example.events)
        assertTrue(example.windowed)
        assertTrue(example.folds)
    }

    @Test
    fun the_api_is_looked_up_by_name_once_for_each_form_and_an_extension_by_what_it_is_declared_on() {
        val page = badge()
        assertEquals(
            listOf("PantrixBadge", "PantrixBadge", "BadgeTone", "BadgeColors", "BadgeTone.colors"),
            page.api.map { it.name }
        )
        assertEquals(listOf("fun", "fun", "enum", "class", "fun"), page.api.map { it.kind })
        assertEquals("fun BadgeTone.colors(): BadgeColors", page.api.last().signature)
        val composable = page.api.first()
        val opening = "@Composable\nfun PantrixBadge(\n    modifier: Modifier = Modifier,"
        assertTrue(composable.signature.startsWith(opening), composable.signature)
        assertEquals("A count or a status dot.\n\n- Above `maxCount` it reads `99+`.", composable.description.en)
        assertEquals("the number to show, or null for a dot.", composable.parameter("count").description.en)
        assertEquals("Int?", composable.parameter("count").type)
        assertEquals("null", composable.parameter("count").default)
        // A parameter nothing is said of has an empty text, not a missing one.
        assertTrue(composable.parameter("modifier").description.isEmpty)
    }

    @Test
    fun an_enum_lists_its_entries_and_a_class_its_properties_and_what_it_declares() {
        val page = badge()
        val tone = page.api("BadgeTone")
        assertEquals(listOf("Primary", "Neutral"), tone.parameters.map { it.name })
        assertEquals("The brand's.", tone.parameter("Primary").description.en)
        assertTrue(tone.parameters.all { it.type.isEmpty() && it.default == null })

        val colors = page.api("BadgeColors")
        val merge = "fun merge( other: BadgeColors, steps: Int = 99 ): BadgeColors"
        val onTheType = listOf("BadgeColors.None", "BadgeColors.on(ground: Color): BadgeColors")
        assertEquals(listOf("container", "content", "isEmpty", merge) + onTheType, colors.parameters.map { it.name })
        // Said in a tag of the class's comment, and said above the property itself.
        assertEquals("the fill.", colors.parameter("container").description.en)
        assertEquals("What is written on the fill.", colors.parameter("content").description.en)
        assertEquals("Boolean", colors.parameter("isEmpty").type)
        assertEquals("Whether nothing is set.", colors.parameter("isEmpty").description.en)
    }

    /**
     * A function of a type has no rows for its own parameters: what is said of each stands under what the function
     * does, as an item. One that nothing is said of has no item.
     */
    @Test
    fun a_function_of_a_type_says_what_is_said_of_its_parameters() {
        val merge = badge().api("BadgeColors").parameters.single { it.name.startsWith("fun merge(") }
        assertEquals(
            "These colours with `other`'s over them.\n\n- `other`: the colours laid over these.",
            merge.description.en
        )
    }

    /**
     * What a type's companion declares is called on the type's name, and is listed as it is called: a value by that
     * name and its type, a function without the word it is declared with. What callers cannot see is left out.
     */
    @Test
    fun what_a_companion_declares_is_listed_as_it_is_called_on_the_type() {
        val colors = badge().api("BadgeColors")
        val none = colors.parameter("BadgeColors.None")
        assertEquals("BadgeColors", none.type)
        assertEquals("Nothing set: every colour is the theme's.", none.description.en)
        val on = colors.parameter("BadgeColors.on(ground: Color): BadgeColors")
        assertEquals("The colours of a badge on `ground`.\n\n- `ground`: what the badge sits on.", on.description.en)
        assertTrue(colors.parameters.none { "Kept" in it.name }, colors.parameters.map { it.name }.toString())
    }

    /** The Turkish of what is said of a parameter is found by the words said, as any paragraph's is. */
    @Test
    fun what_is_said_of_a_function_s_parameter_has_its_turkish_beside_it() {
        val pair = "> the colours laid over these.\nbunların üstüne konan renkler.\n"
        val turkish = Translations(mapOf("components/elements/badge/Badge.md" to pair))
        val merge = badge(turkish).api("BadgeColors").parameters.single { it.name.startsWith("fun merge(") }
        assertEquals(
            "These colours with `other`'s over them.\n\n- `other`: bunların üstüne konan renkler.",
            merge.description.tr
        )
    }

    /**
     * What a function gives back is said in a tag of its own. It is read for a function a page names and for a
     * function of a type alike, the one called on the type's name among them, and is kept beside what the function
     * does: the app says it under the function's parameters, in words of its own.
     */
    @Test
    fun what_a_function_gives_back_is_read_for_a_function_and_for_a_function_of_a_type() {
        val page = badge()
        assertEquals("the colours a badge of this tone is painted with.", page.api("BadgeTone.colors").returns.en)
        val colors = page.api("BadgeColors")
        val merge = colors.parameters.single { it.name.startsWith("fun merge(") }
        // Written over two lines, it is one line, and a link in it is the name as code.
        assertEquals("colours of their own: neither these nor `other` are changed.", merge.returns.en)
        // What the function does and what is said of its parameters stay as they are without it.
        assertEquals(
            "These colours with `other`'s over them.\n\n- `other`: the colours laid over these.",
            merge.description.en
        )
        val on = colors.parameter("BadgeColors.on(ground: Color): BadgeColors")
        assertEquals("colours that are read on it.", on.returns.en)
    }

    /**
     * A function that says nothing of what it gives back has no such text. The tag is a function's: a class and a
     * property that write one are shown without it.
     */
    @Test
    fun what_is_no_function_and_a_function_that_does_not_say_it_give_nothing_back() {
        val page = badge()
        assertTrue(page.api.first().returns.isEmpty)
        assertTrue(page.api.first().parameters.all { it.returns.isEmpty })
        val colors = page.api("BadgeColors")
        assertTrue(colors.returns.isEmpty)
        assertTrue(colors.parameter("isEmpty").returns.isEmpty)
        assertEquals("Whether nothing is set.", colors.parameter("isEmpty").description.en)
        assertTrue(colors.parameter("container").returns.isEmpty)
        assertTrue(colors.parameter("BadgeColors.None").returns.isEmpty)
        assertTrue(page.api("BadgeTone").returns.isEmpty)
    }

    /**
     * The Turkish of what a function gives back is found by the words said, as a parameter's is, and one that has
     * none is asked for. What is not shown is not asked for.
     */
    @Test
    fun what_a_function_gives_back_has_its_turkish_beside_it() {
        val pairs = "> the colours a badge of this tone is painted with.\nbu tondaki bir rozetin renkleri.\n\n" +
            "> colours that are read on it.\nüstünde okunan renkler.\n"
        val turkish = Translations(mapOf("components/elements/badge/Badge.md" to pairs))
        val page = badge(turkish)
        val ofATone = page.api("BadgeTone.colors").returns
        assertEquals("bu tondaki bir rozetin renkleri.", ofATone.tr)
        assertEquals("the colours a badge of this tone is painted with.", ofATone.en)
        val colors = page.api("BadgeColors")
        val on = colors.parameter("BadgeColors.on(ground: Color): BadgeColors")
        assertEquals("üstünde okunan renkler.", on.returns.tr)
        // One with no Turkish yet is given as the library has it, in both languages, and is asked for.
        val merge = colors.parameters.single { it.name.startsWith("fun merge(") }
        assertEquals(merge.returns.en, merge.returns.tr)
        val missing = turkish.untranslated.getValue("components/elements/badge/Badge.md")
        assertTrue("colours of their own: neither these nor `other` are changed." in missing, missing.toString())
        assertFalse("the colours a badge of this tone is painted with." in missing, missing.toString())
        assertFalse(missing.any { it.startsWith("nothing") }, missing.toString())
        assertEquals(0, turkish.unused)
    }

    @Test
    fun a_constant_a_caller_cannot_see_is_shown_as_its_value() {
        val composable = badge().api.first()
        assertEquals("99", composable.parameter("maxCount").default)
        assertEquals("4.dp", composable.parameter("inset").default)
        assertTrue("maxCount: Int = 99," in composable.signature, composable.signature)
        assertFalse("maxCount: Int = DEFAULT_MAX_COUNT" in composable.signature, composable.signature)
        // One that is given by more than a value written out says more by its name than by what it is given by.
        assertEquals("Computed", composable.parameter("outset").default)
        // A name after a dot is a member's, whatever a constant of the file is called.
        assertEquals("Int.DEFAULT_MAX_COUNT", composable.parameter("limit").default)
    }

    @Test
    fun a_default_that_calls_what_a_caller_cannot_see_says_what_the_library_says_of_it() {
        val composable = badge().api.first()
        // Its own file's, and not the one another file keeps to itself under the same name.
        assertEquals(
            "`icon`: The tone's own icon; a neutral badge has none.",
            composable.parameter("icon").defaultNote.en
        )
        // The hidden form of a name that has a public one too, told apart by what the call gives, and beside it a
        // function of another file that is internal. One nothing is said of adds nothing: this file's `isDark`.
        assertEquals(
            "`rememberColors`: The colours of `tone`, dark where asked: what a badge inside a dark theme takes.",
            composable.parameter("colors").defaultNote.en
        )
        // A function a caller can see needs no note: it has a page of its own to be read on.
        assertTrue(composable.parameter("shape").defaultNote.isEmpty)
        assertTrue(composable.parameter("count").defaultNote.isEmpty)
    }

    @Test
    fun what_the_library_says_is_given_in_turkish_where_there_is_one() {
        val turkish =
            """
            > A count or a status dot.
            Bir sayı ya da bir durum noktası.

            > the number to show, or null for a dot.
            Gösterilecek sayı; nokta için null.

            > The brand's.
            Markanın.

            > The tone's own icon; a neutral badge has none.
            Tonun kendi ikonu; nötr bir rozetin yoktur.
            """.trimIndent()
        val translations = Translations(mapOf("components/elements/badge/Badge.md" to turkish))
        val page = badge(translations)
        val composable = page.api.first()
        // The item under the paragraph has no Turkish yet and stays as the library has it.
        assertEquals(
            "Bir sayı ya da bir durum noktası.\n\n- Above `maxCount` it reads `99+`.",
            composable.description.tr
        )
        assertEquals("Gösterilecek sayı; nokta için null.", composable.parameter("count").description.tr)
        assertEquals("the number to show, or null for a dot.", composable.parameter("count").description.en)
        assertEquals("Markanın.", page.api("BadgeTone").parameter("Primary").description.tr)
        val note = composable.parameter("icon").defaultNote
        assertEquals("`icon`: Tonun kendi ikonu; nötr bir rozetin yoktur.", note.tr)
        val missing = translations.untranslated.getValue("components/elements/badge/Badge.md")
        assertTrue("Above `maxCount` it reads `99+`." in missing, missing.toString())
        assertFalse("The brand's." in missing)
    }

    /**
     * The app's own words are Turkish in its sources and their English is kept beside the app: what a page and an
     * example say, and the words in an example's code, which its English twin is compiled with.
     */
    @Test
    fun the_app_s_own_words_are_given_in_english_where_there_is_one() {
        val memory =
            """
            > Bir şeyin üstünde duran küçük bir işaret.
            A small mark that sits on something.

            > **Tonlar.** Her renk rolü.
            **Tones.** Every colour role.

            > Basılan rozet
            A badge that is pressed

            > Olan biteni kartına bildirir.
            It reports what happens to its card.

            > "Basıldı"
            "Pressed"
            """.trimIndent()
        val english = Translations(mapOf("samples/BadgeSamples.md" to memory), under = Translations.DEMO)
        val page = reader(english = english).read().single()
        // A paragraph without English stays as it is written, beside one that has it.
        assertEquals("A small mark that sits on something.\n\nİkinci paragraf.", page.summary.en)
        assertEquals("**Sayı ya da nokta.** `count` verilmezse nokta.", page.features[0].en)
        assertEquals("**Tones.** Every colour role.", page.features[1].en)
        val pressed = page.examples.last()
        assertEquals("A badge that is pressed", pressed.title.en)
        assertEquals("Basılan rozet", pressed.title.tr)
        assertEquals("It reports what happens to its card.", pressed.description.en)
        // The code in English is the twin's: the same code, with the string a person reads in English.
        assertTrue("BadgeRow(onClick = { report(\"Pressed\") })" in pressed.code.en, pressed.code.en)
        assertTrue("BadgeRow(onClick = { report(\"Basıldı\") })" in pressed.code.tr, pressed.code.tr)
        assertTrue(pressed.code.en.endsWith("PantrixBadge(count = 1)\n}"), pressed.code.en)
        val missing = english.untranslated.getValue("samples/BadgeSamples.md")
        assertTrue("İkinci paragraf." in missing && "Nokta ve sayı" in missing, missing.toString())
        assertFalse("\"Basıldı\"" in missing || "Basılan rozet" in missing, missing.toString())
    }

    @Test
    fun a_page_that_documents_what_the_library_does_not_declare_for_its_callers_fails() {
        val wrong = samples.replace("\"BadgeTone.colors\"]", "\"hiddenFromCallers\"]")
        val failure = assertFailsWith<GradleException> { read(wrong) }
        assertTrue("declares no public hiddenFromCallers" in failure.message.orEmpty(), failure.message)
        assertTrue("BadgeSamples.kt:12" in failure.message.orEmpty(), failure.message)
    }

    @Test
    fun an_example_that_is_not_one_fails_with_where_it_is() {
        fun failureOf(
            from: String,
            to: String
        ) = assertFailsWith<GradleException> { read(samples.replace(from, to)) }.message.orEmpty()

        val first = "@DemoExample(DemoComponent.Badge, \"Nokta ve sayı\")"
        val private = failureOf("internal fun BadgeDotAndCount()", "private fun BadgeDotAndCount()")
        val notOne = "BadgeSamples.kt:17: an example is a function without parameters that is not private"
        assertTrue(notOne in private, private)
        val parameters = failureOf("fun BadgeDotAndCount()", "fun BadgeDotAndCount(count: Int)")
        assertTrue("without parameters" in parameters, parameters)
        val title = failureOf(first, "@DemoExample(DemoComponent.Badge)")
        assertTrue("an example has a title" in title, title)
        val uses = failureOf("uses = [\"BadgeRow\"]", "uses = [\"Missing\"]")
        assertTrue("uses Missing, which its file does not declare" in uses, uses)
        val component = failureOf(first, "@DemoExample(title = \"Nokta\")")
        assertTrue("@DemoExample names its component first" in component, component)
    }

    /**
     * What an example names of its file's own is shown under its code without being asked for: a list it reads, a
     * helper it draws with, and what those name in turn. What it does not name is not shown, and a word in one of its
     * strings is no naming.
     */
    @Test
    fun what_an_example_names_of_its_file_s_own_is_shown_under_its_code() {
        val more = "\n\n/** Sayılar. */\nprivate val COUNTS = listOf(1, 2)\n\n@Composable\n" +
            "private fun BadgeOf(count: Int) {\n    PantrixBadge(count = count, maxCount = LIMIT)\n}\n\n" +
            "private const val LIMIT = 9\n\nprivate val UNUSED = 0\n"
        val body = "COUNTS.forEach { BadgeOf(it) }\n        Text(\"UNUSED\")"
        val naming = samples.replace("PantrixBadge(count = 3)", body)
        val code = read(naming + more).single().examples.first().code.tr
        assertEquals(
            "Row {\n    COUNTS.forEach { BadgeOf(it) }\n    Text(\"UNUSED\")\n}\n\n" +
                "private val COUNTS = listOf(1, 2)\n\n@Composable\nprivate fun BadgeOf(count: Int) {\n" +
                "    PantrixBadge(count = count, maxCount = LIMIT)\n}\n\nprivate const val LIMIT = 9",
            code
        )
    }

    /**
     * What an example calls of the app itself is no part of the library, and nobody who copies its code has it: the
     * names are read, so that the app can say so beside the code. They are what the file imports from a package of
     * the app that holds no example, where the code calls them by themselves, and that the app declares: Android's
     * `R`, which the build writes for every app, is not one of them.
     */
    @Test
    fun what_an_example_calls_of_the_app_itself_is_named() {
        val imports = "package com.pantrixui.android.demo.samples\n\n" +
            "import com.pantrixui.android.demo.page.LocalExampleEvents\n" +
            "import com.pantrixui.android.demo.theme.ownColors\n" +
            "import com.pantrixui.android.demo.shell.title\n" +
            "import com.pantrixui.android.demo.R\n" +
            "import com.pantrixui.android.components.elements.badge.PantrixBadge\n"
        val calling = samples
            .replace("package com.pantrixui.android.demo.samples\n", imports)
            .replace(
                "PantrixBadge(count = 1)",
                "PantrixBadge(count = 1, colors = ownColors(), title = tone.title, icon = R.drawable.mark)"
            )
        val root = "app/src/main/kotlin/com/pantrixui/android/demo"
        val events = "package com.pantrixui.android.demo.page\n\n" +
            "/**\n * Bir örneğin olanı bildirdiği yer.\n *\n * İkinci paragraf.\n */\n" +
            "internal val LocalExampleEvents = staticCompositionLocalOf { {} }\n"
        val app = listOf(
            KotlinSource("$root/page/ExampleEvents.kt", events),
            KotlinSource("$root/theme/OwnColors.kt", "package com.pantrixui.android.demo.theme\n\nfun ownColors() = 1\n"),
            KotlinSource("$root/shell/Settings.kt", "package com.pantrixui.android.demo.shell\n"),
            KotlinSource("$root/App.kt", "package com.pantrixui.android.demo\n\nfun App() = Unit\n")
        )
        val said = "> Bir örneğin olanı bildirdiği yer.\nWhere an example tells what happened.\n"
        val english = Translations(mapOf("page/ExampleEvents.md" to said), under = Translations.DEMO)
        val reader = DemoCatalogReader(
            samples = listOf(KotlinSource(samplesPath, calling)) + app,
            library = listOf(KotlinSource(badgePath, library)),
            english = english
        )
        val examples = reader.read().single().examples
        // The first example calls nothing of the app. The second reports, and the helper it shows calls a colour;
        // `title` is imported too, but the code names it as an argument and as a member, never by itself; `R` is
        // called by itself, from the app's own package, and no source of the app declares it.
        assertEquals(emptyList(), examples.first().appNames)
        assertEquals(listOf("LocalExampleEvents", "ownColors"), examples.last().appNames.map { it.name })
        // Each comes with the first paragraph of what the app says where it is declared, in both languages; one the
        // app says nothing of comes with nothing.
        val reported = examples.last().appNames.first().description
        assertEquals("Bir örneğin olanı bildirdiği yer.", reported.tr)
        assertEquals("Where an example tells what happened.", reported.en)
        assertTrue(examples.last().appNames.last().description.isEmpty)
        // The library is not the app, and a file that says nothing of where a name is from names none.
        assertEquals(listOf(emptyList(), emptyList()), read().single().examples.map { it.appNames })
    }

    /** What is asked for by name comes first, in the order it is asked for; what the code names besides comes after. */
    @Test
    fun what_is_asked_for_stands_before_what_is_found() {
        val more = "\n\nprivate val FIRST = 1\n\nprivate val LAST = 2\n"
        val asking = samples
            .replace("report(\"Basıldı\")", "report(\"$" + "FIRST $" + "LAST\")")
            .replace("uses = [\"BadgeRow\"]", "uses = [\"LAST\", \"BadgeRow\"]")
        val code = read(asking + more).single().examples.last().code.tr
        val shown = listOf("private val LAST", "private fun BadgeRow", "private val FIRST").map { code.indexOf(it) }
        assertTrue(shown.all { it > 0 } && shown == shown.sorted(), "$shown in\n$code")
        assertEquals(1, Regex("private val LAST").findAll(code).count())
    }

    /**
     * The card draws the line for an example whose code names the events. A helper the file keeps to itself is shown
     * with the example that calls it, so its naming of the events turns the line on. One the rest of the app can
     * see is not shown unasked: an example that reports through it would compile, report, and have no line, and the
     * build says so in its place.
     */
    @Test
    fun an_example_that_reports_through_a_helper_its_code_does_not_show_fails() {
        val through = samples
            .replace("val report = LocalExampleEvents.current\n", "")
            .replace("    BadgeRow(onClick = { report(\"Basıldı\") })", "BadgeRow()")
            .replace("uses = [\"BadgeRow\"], ", "")
            .replace("BadgeRow(onClick: () -> Unit) {", "BadgeRow() {\n    LocalExampleEvents.current(\"Basıldı\")")
        // The file's own helper is shown without being asked for, and the line is on.
        assertTrue(read(through).single().examples.last().events)

        val hidden = through.replace("private fun BadgeRow()", "internal fun BadgeRow()")
        val failure = assertFailsWith<GradleException> { read(hidden) }.message.orEmpty()
        assertTrue("BadgeSamples.kt:28: reports what happens in it through BadgeRow" in failure, failure)
        assertTrue("name BadgeRow in uses" in failure, failure)

        // Asked for, the helper is shown, and its own naming of the events turns the line on.
        val shown = hidden.replace("\"Basılan rozet\", ", "\"Basılan rozet\", uses = [\"BadgeRow\"], ")
        assertTrue(read(shown).single().examples.last().events)
    }

    @Test
    fun two_pages_for_one_component_and_an_example_of_a_component_without_a_page_fail() {
        val twice = samples + "\n\n@DemoPage(DemoComponent.Badge)\ninternal object BadgeAgain\n"
        val repeated = assertFailsWith<GradleException> { read(twice) }.message.orEmpty()
        assertEquals("More than one @DemoPage for: Badge", repeated)

        val first = "@DemoExample(DemoComponent.Badge, \"Nokta ve sayı\")"
        val stray = samples.replace(first, "@DemoExample(DemoComponent.Chip, \"Nokta\")")
        val orphan = assertFailsWith<GradleException> { read(stray) }.message.orEmpty()
        assertEquals(
            "com.pantrixui.android.demo.samples.BadgeDotAndCount is an example of Chip, which has no @DemoPage",
            orphan
        )
    }

    /** The app tags an example's card by its name, and a tag keeps the first characters of a key only. */
    @Test
    fun two_examples_of_a_page_whose_names_start_alike_too_far_fail() {
        val long = samples
            .replace("fun BadgeDotAndCount()", "fun BadgeWithAVeryLongNameThatGoesOnFirst()")
            .replace("fun BadgePressed()", "fun BadgeWithAVeryLongNameThatGoesOnSecond()")
        val failure = assertFailsWith<GradleException> { read(long) }.message.orEmpty()
        val names = "BadgeWithAVeryLongNameThatGoesOnFirst and BadgeWithAVeryLongNameThatGoesOnSecond"
        assertTrue(failure.startsWith(names), failure)
        assertTrue("would share a test tag on the page of Badge" in failure, failure)

        // Names that differ within what a tag keeps are two tags.
        val apart = samples.replace("fun BadgeDotAndCount()", "fun BadgeWithAVeryLongNameFirstAndThenTheRest()")
        assertEquals(2, read(apart).single().examples.size)
    }

    @Test
    fun a_page_without_examples_and_without_api_is_a_page() {
        val alone = "/** Yalnızca bir özet. */\n@DemoPage(DemoComponent.Empty)\ninternal object EmptyDemo\n"
        val page = read(alone).single()
        assertEquals("Yalnızca bir özet.", page.summary.tr)
        assertTrue(page.features.isEmpty() && page.examples.isEmpty() && page.api.isEmpty())
        assertNull(page.examples.firstOrNull())
    }
}
