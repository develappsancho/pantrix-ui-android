package com.pantrixui.android.plugins.democatalog

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** The Kotlin [DemoCatalogWriter] writes for the sample app: a file for each page and one that knows them all. */
class DemoCatalogWriterTest {
    private val directory: File = createTempDirectory("demo-catalog").toFile()
    private val folder = File(directory, "com/pantrixui/android/demo/catalog")

    @AfterTest
    fun clean() {
        directory.deleteRecursively()
    }

    private fun page(
        component: String,
        examples: List<ExampleSpec> = emptyList(),
        api: List<ApiSpec> = emptyList()
    ) = PageSpec(
        component = component,
        summary = Bilingual(tr = "Özet of $component", en = "Summary of $component"),
        features = listOf(Bilingual(tr = "Bir", en = "One"), Bilingual(tr = "İki", en = "İki")),
        examples = examples,
        api = api
    )

    private fun write(
        pages: List<PageSpec>,
        untranslated: List<String> = emptyList(),
        twins: List<SampleTwin> = emptyList(),
        components: Int = 0,
        coverage: Int = 0
    ) = DemoCatalogWriter("com.pantrixui.android.demo.catalog", "com.pantrixui.android.demo.navigation.DemoComponent")
        .write(pages, twins, untranslated, components, coverage, directory)

    @Test
    fun every_page_has_a_file_and_the_index_knows_them_by_their_component_in_one_order() {
        write(listOf(page("Chip"), page("Badge")), untranslated = listOf("components/Badge.md: A count"))
        assertEquals(
            listOf("GeneratedBadgePage.kt", "GeneratedCatalog.kt", "GeneratedChipPage.kt"),
            folder.list().orEmpty().sorted()
        )
        val index = File(folder, "GeneratedCatalog.kt").readText()
        val head = "package com.pantrixui.android.demo.catalog\n\nimport com.pantrixui.android.demo.navigation.DemoComponent\n"
        assertTrue(head in index, index)
        val badge = index.indexOf("    DemoComponent.Badge to ::generatedBadgePage,")
        val chip = index.indexOf("    DemoComponent.Chip to ::generatedChipPage,")
        assertTrue(badge in 0 until chip, index)
        val left = "val generatedUntranslated: List<String> = listOf(\n    \"components/Badge.md: A count\",\n)"
        assertTrue(left in index, index)
    }

    /** The index says how many components the library has, for the overview's figures. */
    @Test
    fun the_index_says_how_many_components_the_library_has() {
        write(listOf(page("Badge")), components = 93)
        val index = File(folder, "GeneratedCatalog.kt").readText()
        assertTrue("internal const val generatedComponentCount: Int = 93\n" in index, index)
    }

    /** The index says the line coverage of the library's tests, in tenths of a percent, for the overview's figures. */
    @Test
    fun the_index_says_the_line_coverage_of_the_library_s_tests() {
        write(listOf(page("Badge")), coverage = 981)
        val index = File(folder, "GeneratedCatalog.kt").readText()
        assertTrue("internal const val generatedLineCoverage: Int = 981\n" in index, index)
    }

    /** A long list of what is left is built from parts, so that no method outgrows the JVM's 64 KB. */
    @Test
    fun a_long_list_left_to_translate_is_built_from_parts_in_its_order() {
        val left = (1..2_500).map { "components/Badge.md: Entry $it" }
        write(listOf(page("Badge")), untranslated = left)
        val index = File(folder, "GeneratedCatalog.kt").readText()
        val sum = "internal val generatedUntranslated: List<String> = " +
            "untranslatedPart0() + untranslatedPart1() + untranslatedPart2()\n"
        assertTrue(sum in index, index.take(2_000))
        val part1 = index.substringAfter("private fun untranslatedPart1(): List<String> = listOf(\n")
            .substringBefore("\n)")
        assertEquals((1_001..2_000).map { "    \"components/Badge.md: Entry $it\"," }, part1.lines())
        assertFalse("private fun untranslatedPart3()" in index)
    }

    @Test
    fun nothing_left_to_translate_is_an_empty_list() {
        write(listOf(page("Badge")))
        val index = File(folder, "GeneratedCatalog.kt").readText()
        assertTrue("internal val generatedUntranslated: List<String> = listOf(\n)" in index, index)
    }

    @Test
    fun an_example_is_written_with_its_code_as_a_string_and_its_composable_as_a_call() {
        val example = ExampleSpec(
            name = "BadgeDot",
            function = "com.pantrixui.android.demo.samples.BadgeDot",
            english = "com.pantrixui.android.demo.samples.en.BadgeDot",
            title = Bilingual(tr = "Nokta \"ve\" sayı", en = "Dot \"and\" count"),
            description = Bilingual(tr = "İlk paragraf.\n\nİkinci.", en = "First paragraph.\n\nSecond."),
            code = Bilingual(tr = "Text(\"\$count \\ adet\")\n\tRow {}\r\n", en = "Text(\"\$count \\ items\")"),
            events = true,
            windowed = false,
            appNames = listOf(
                AppNameSpec("LocalExampleEvents", Bilingual(tr = "Bildirdiği yer.", en = "Where it tells.")),
                AppNameSpec("ownColors")
            ),
            folds = true
        )
        write(listOf(page("Badge", examples = listOf(example))))
        val written = File(folder, "GeneratedBadgePage.kt").readText()
        assertTrue("internal fun generatedBadgePage(): PageContent = PageContent(" in written, written)
        assertTrue("    summary = Bilingual(tr = \"Özet of Badge\", en = \"Summary of Badge\")," in written, written)
        val features = "    features = listOf(\n        Bilingual(tr = \"Bir\", en = \"One\"),\n" +
            "        Bilingual(tr = \"İki\", en = \"İki\"),\n    ),"
        assertTrue(features in written, written)
        assertTrue("            key = \"BadgeDot\"," in written, written)
        val title = "title = Bilingual(tr = \"Nokta \\\"ve\\\" sayı\", en = \"Dot \\\"and\\\" count\"),"
        assertTrue(title in written, written)
        assertTrue("tr = \"İlk paragraf.\\n\\nİkinci.\", en = \"First paragraph.\\n\\nSecond.\")," in written, written)
        // What a string would read as a template, an escape or the end of itself is written out; a carriage return
        // is no part of a line.
        assertTrue("tr = \"Text(\\\"\\\$count \\\\ adet\\\")\\n\\tRow {}\\n\"," in written, written)
        assertTrue("en = \"Text(\\\"\\\$count \\\\ items\\\")\")," in written, written)
        assertTrue("            events = true,\n            windowed = false,\n            folds = true," in written, written)
        val names = "            appNames = listOf(\n" +
            "                AppName(\"LocalExampleEvents\", " +
            "Bilingual(tr = \"Bildirdiği yer.\", en = \"Where it tells.\")),\n" +
            "                AppName(\"ownColors\", Bilingual.None),\n            ),"
        assertTrue(names in written, written)
        // The example as it is written, and its twin with its words in English.
        assertTrue("            content = { com.pantrixui.android.demo.samples.BadgeDot() }," in written, written)
        assertTrue("            english = { com.pantrixui.android.demo.samples.en.BadgeDot() }" in written, written)
    }

    @Test
    fun a_twin_is_written_in_its_own_package_under_its_source_s_name() {
        val source = KotlinSource(
            "app/src/com/pantrixui/android/demo/samples/BadgeSamples.kt",
            "package com.pantrixui.android.demo.samples\n\ninternal fun BadgeDot() = PantrixText(\"Yeni\")\n"
        )
        val english = Translations(
            mapOf("samples/BadgeSamples.md" to "> \"Yeni\"\n\"New\"\n"),
            under = Translations.DEMO
        )
        write(listOf(page("Badge")), twins = listOf(SampleTwin(source, english)))
        val twin = File(directory, "com/pantrixui/android/demo/samples/en/BadgeSamples.kt").readText()
        assertTrue(twin.startsWith("// Written by the generateDemoCatalog task"), twin)
        assertTrue("package com.pantrixui.android.demo.samples.en\n" in twin, twin)
        assertTrue("internal fun BadgeDot() = PantrixText(\"New\")" in twin, twin)
    }

    @Test
    fun the_api_is_written_in_both_languages_and_a_text_that_says_nothing_as_the_empty_one() {
        val api = ApiSpec(
            name = "PantrixBadge",
            kind = "fun",
            description = Bilingual(en = "A badge.", tr = "Bir rozet."),
            signature = "@Composable\nfun PantrixBadge(count: Int? = null)",
            parameters = listOf(
                ApiParameterSpec("count", "Int?", "null", Bilingual(en = "the number.", tr = "Sayı.")),
                ApiParameterSpec("modifier", "Modifier", null, Bilingual.None),
                ApiParameterSpec(
                    name = "icon",
                    type = "ImageVector?",
                    default = "tone.icon()",
                    description = Bilingual.None,
                    defaultNote = Bilingual(en = "`icon`: its own.", tr = "`icon`: kendi ikonu.")
                )
            )
        )
        write(listOf(page("Badge", api = listOf(api))))
        val written = File(folder, "GeneratedBadgePage.kt").readText()
        assertTrue("            description = Bilingual(tr = \"Bir rozet.\", en = \"A badge.\")," in written, written)
        assertTrue("signature = \"@Composable\\nfun PantrixBadge(count: Int? = null)\"," in written, written)
        assertTrue(
            "ApiParameter(\"count\", \"Int?\", \"null\", Bilingual(tr = \"Sayı.\", en = \"the number.\"))," in written,
            written
        )
        // A parameter the caller gives has no default, and one nothing is said of the app's own empty text.
        assertTrue("ApiParameter(\"modifier\", \"Modifier\", null, Bilingual.None)," in written, written)
        assertTrue(
            "ApiParameter(\"icon\", \"ImageVector?\", \"tone.icon()\", Bilingual.None, " +
                "Bilingual(tr = \"`icon`: kendi ikonu.\", en = \"`icon`: its own.\"))," in written,
            written
        )
        // Nothing says what it gives back: its parameters close it, and nothing is written of that.
        assertTrue(written.endsWith("            )\n        ),\n    )\n)\n"), written)
        assertFalse("returns" in written, written)
    }

    /**
     * What a function gives back is written where its documentation says it: after the parameters of a function a
     * page names, and by its name for a function of a type, which stands among a type's parameters.
     */
    @Test
    fun what_a_function_gives_back_is_written_after_its_parameters_in_both_languages() {
        val paths = ApiSpec(
            name = "jsonViewPaths",
            kind = "fun",
            description = Bilingual(en = "The paths.", tr = "Yollar."),
            signature = "fun jsonViewPaths(json: String): Set<String>",
            parameters = listOf(ApiParameterSpec("json", "String", null, Bilingual.None)),
            returns = Bilingual(en = "the paths, in their order.", tr = "Yollar, sıralarıyla.")
        )
        val colors = ApiSpec(
            name = "BadgeColors",
            kind = "class",
            description = Bilingual.None,
            signature = "class BadgeColors",
            parameters = listOf(
                ApiParameterSpec(
                    name = "fun merge(other: BadgeColors): BadgeColors",
                    type = "",
                    default = null,
                    description = Bilingual(en = "These with `other`'s.", tr = "Bunlar, `other`'ınkilerle."),
                    returns = Bilingual(en = "colours of their own.", tr = "Kendi renkleri.")
                )
            )
        )
        write(listOf(page("Badge", api = listOf(paths, colors))))
        val written = File(folder, "GeneratedBadgePage.kt").readText()
        val ofTheFunction = "                ApiParameter(\"json\", \"String\", null, Bilingual.None),\n" +
            "            ),\n" +
            "            returns = Bilingual(tr = \"Yollar, sıralarıyla.\", en = \"the paths, in their order.\")\n" +
            "        ),\n"
        assertTrue(ofTheFunction in written, written)
        val ofTheMember = "ApiParameter(\"fun merge(other: BadgeColors): BadgeColors\", \"\", null, " +
            "Bilingual(tr = \"Bunlar, `other`'ınkilerle.\", en = \"These with `other`'s.\"), " +
            "returns = Bilingual(tr = \"Kendi renkleri.\", en = \"colours of their own.\")),\n"
        assertTrue(ofTheMember in written, written)
        // The class itself gives nothing back, and is closed by its parameters.
        assertEquals(2, Regex("returns = ").findAll(written).count(), written)
        assertTrue(written.endsWith("),\n            )\n        ),\n    )\n)\n"), written)
    }
}
