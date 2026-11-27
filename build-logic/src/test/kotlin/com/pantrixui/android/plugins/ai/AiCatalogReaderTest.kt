package com.pantrixui.android.plugins.ai

import com.pantrixui.android.plugins.democatalog.KotlinSource
import com.pantrixui.android.plugins.democatalog.Translations
import org.gradle.api.GradleException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The catalogue as [AiCatalogReader] reads it from a library and a sample app, both written here as they are written
 * in the repository. `:ai:mcp`'s tests check what it makes of the real sources; these check each shape by itself, and
 * the wrong ones, which the real sources do not have.
 */
class AiCatalogReaderTest {
    private val button = source(
        """
        package com.pantrixui.android.components.elements.button

        private const val DEFAULT_SIZE = 40

        /**
         * A button that starts an action.
         *
         * @param text what it says.
         * @param onClick called at a press.
         * @param modifier its modifier.
         * @param variant how much it stands out.
         * @param icon what it shows before its text.
         * @param size how tall it is.
         * @param tagKey its automation key: the button is `Button_<tagKey>`, its spinner `ButtonSpinner_<tagKey>`.
         */
        @PantrixComponent(
            name = "Button",
            category = "elements",
            description = "The primary action trigger.",
            keywords = ["action", "submit"]
        )
        @PantrixExample(title = "Saving", code = "PantrixButton(text = stringResource(Res.string.save), onClick = onSave)")
        @PantrixExample(
            title = "A count",
            code = <Q>
        PantrixButton(text = "<D>{'<D>'}count", onClick = {}, variant = ButtonVariant.Text)
        <Q>
        )
        @Composable
        public fun PantrixButton(
            text: String,
            onClick: () -> Unit,
            modifier: Modifier = Modifier,
            variant: ButtonVariant = ButtonVariant.Primary,
            icon: (@Composable () -> Unit)? = null,
            size: Int = DEFAULT_SIZE,
            tagKey: String? = null
        ) {
        }

        /** The same button, with [content] in place of its text, and [onClick] at a press. */
        @Composable
        public fun PantrixButton(
            onClick: () -> Unit,
            content: @Composable RowScope.() -> Unit
        ) {
        }

        /** How much a button stands out. */
        public enum class ButtonVariant(internal val weight: Int) {
            /** The main action. */
            Primary(2),

            /** A quiet one. */
            Text(0)
        }

        /** The colours this variant draws a button in. */
        public fun ButtonVariant.colors(): Long = 0
        """
    )

    private val chart = source(
        """
        package com.pantrixui.android.components.chart

        /** What a series of a chart is. */
        public sealed interface ChartSeries {
            /** What the series is called, which its legend writes. */
            public val name: String
        }

        /**
         * A line through points.
         *
         * @property points where the line goes, in order.
         */
        public class LineSeries(
            override val name: String,
            public val points: List<ChartPoint>
        ) : ChartSeries

        /**
         * A point of a chart.
         *
         * @property x across.
         * @property y up.
         */
        public class ChartPoint(
            public val x: Float,
            public val y: Float
        ) {
            /**
             * The point a text names.
             *
             * @param text two numbers and a comma.
             */
            public constructor(text: String) : this(0f, 0f)

            /** What a point is. */
            public enum class Kind {
                /** A plain one. */
                Plain
            }
        }

        /**
         * A chart.
         *
         * ```
         * PantrixChart(series = listOf(line))
         * ```
         *
         * @param series what it draws.
         * @param kind what its points are.
         * @param tagKey its automation key.
         */
        @PantrixComponent(name = "Chart", category = "chart", description = "Draws series.", keywords = ["graph", "plot"])
        @Composable
        public fun PantrixChart(
            series: List<ChartSeries>,
            kind: ChartPoint.Kind = ChartPoint.Kind.Plain,
            tagKey: String? = null
        ) {
        }
        """
    )

    private val files = source(
        """
        package com.pantrixui.android.foundation.files

        /** The file's address. */
        public val PantrixFile.uri: String get() = ""
        """
    )

    private val navigation = source(
        """
        package com.pantrixui.android.demo.navigation

        enum class DemoCategory(
            val title: Bilingual,
            val summary: Bilingual
        ) {
            Elements(
                title = Bilingual(tr = "Öğeler", en = "Elements"),
                summary = Bilingual(tr = "En küçük parçalar.", en = "The smallest " + "parts.")
            ),
            Charts(
                title = Bilingual(tr = "Grafikler", en = "Charts"),
                summary = Bilingual(tr = "Sayılar.", en = "Numbers.")
            );
        }

        enum class DemoComponent(
            title: String,
            val category: DemoCategory,
            english: String = title
        ) {
            Chart(title = "Grafik", category = DemoCategory.Charts, english = "Chart"),
            Button(title = "Button", category = DemoCategory.Elements);
        }
        """
    )

    private val buttonSamples = source(
        """
        package com.pantrixui.android.demo.samples

        import androidx.compose.foundation.layout.Row
        import androidx.compose.runtime.Composable
        import androidx.compose.runtime.getValue
        import androidx.compose.runtime.mutableStateOf
        import androidx.compose.runtime.remember
        import androidx.compose.runtime.setValue
        import com.pantrixui.android.demo.catalog.DemoExample
        import com.pantrixui.android.demo.catalog.DemoPage
        import com.pantrixui.android.demo.navigation.DemoComponent
        import com.pantrixui.android.demo.theme.ownColor
        import com.pantrixui.android.components.elements.button.ButtonVariant
        import com.pantrixui.android.components.elements.button.PantrixButton

        /**
         * Bir eylemi başlatan düğme.
         *
         * - **Türler.** `variant` ne kadar öne çıktığını söyler.
         */
        @DemoPage(DemoComponent.Button, api = ["PantrixButton", "ButtonVariant", "ButtonVariant.colors"])
        internal object ButtonDemo

        /** Basınca sayar. */
        @DemoExample(DemoComponent.Button, "Sayaç")
        @Composable
        internal fun ButtonCounter() {
            var count by remember { mutableStateOf(0) }
            // Her basış bir artırır
            PantrixButton(text = "Basıldı: <D>count", onClick = { count++ }, tagKey = "counter")
        }

        /** Siparişleri sırayla gösterir. */
        @DemoExample(DemoComponent.Button, "Siparişler")
        @Composable
        internal fun ButtonOrders() {
            Row {
                sampleOrders.forEach { order -> OrderButton(order) }
            }
        }

        @Composable
        private fun OrderButton(order: String) {
            val tint = ownColor()
            PantrixButton(text = order, onClick = {}, variant = ButtonVariant.Text)
        }
        """
    )

    private val sampleData = source(
        """
        package com.pantrixui.android.demo.samples

        /** Örneklerin siparişleri. */
        internal val sampleOrders = listOf("Kitap", "Kalem")
        """
    )

    private val chartSamples = source(
        """
        package com.pantrixui.android.demo.samples

        import androidx.compose.runtime.Composable
        import com.pantrixui.android.demo.catalog.DemoExample
        import com.pantrixui.android.demo.catalog.DemoPage
        import com.pantrixui.android.demo.navigation.DemoComponent
        import com.pantrixui.android.components.chart.ChartPoint
        import com.pantrixui.android.components.chart.LineSeries
        import com.pantrixui.android.components.chart.PantrixChart

        /** Sayıları çizer. */
        @DemoPage(DemoComponent.Chart, api = ["PantrixChart", "ChartSeries", "LineSeries", "ChartPoint"])
        internal object ChartDemo

        /** Tek bir çizgi. */
        @DemoExample(DemoComponent.Chart, "Bir çizgi")
        @Composable
        internal fun ChartLine() {
            PantrixChart(series = listOf(LineSeries(name = "Satış", points = listOf(ChartPoint(1f, 2f)))), tagKey = "sales")
        }
        """
    )

    private val ownColor = source(
        """
        package com.pantrixui.android.demo.theme

        /** Örneklerin kendi rengi: temanın hiçbir rolünde olmayan bir mor. */
        fun ownColor(): Long = 0
        """
    )

    private val english = mapOf(
        "samples/ButtonSamples.md" to listOf(
            "Bir eylemi başlatan düğme." to "A button that starts an action.",
            "**Türler.** `variant` ne kadar öne çıktığını söyler." to "**Variants.** `variant` says how much it stands out.",
            "Sayaç" to "A counter",
            "Basınca sayar." to "Counts at a press.",
            "Siparişler" to "Orders",
            "Siparişleri sırayla gösterir." to "Shows the orders in turn.",
            "\"Basıldı: \$count\"" to "\"Pressed: \$count\"",
            "// Her basış bir artırır" to "// Each press adds one"
        ),
        "samples/SampleData.md" to listOf("\"Kitap\"" to "\"Book\"", "\"Kalem\"" to "\"Pen\""),
        "samples/ChartSamples.md" to listOf(
            "Sayıları çizer." to "Draws numbers.",
            "Bir çizgi" to "One line",
            "Tek bir çizgi." to "A single line.",
            "\"Satış\"" to "\"Sales\""
        ),
        "theme/OwnColor.md" to listOf(
            "Örneklerin kendi rengi: temanın hiçbir rolünde olmayan bir mor." to
                "The examples' own colour: a purple in none of the theme's roles."
        )
    )

    private fun read(
        button: String = this.button,
        chartSamples: String = this.chartSamples,
        english: Map<String, List<Pair<String, String>>> = this.english,
        language: AiLanguage = AiLanguage.English,
        turkish: Map<String, List<Pair<String, String>>> = emptyMap()
    ): AiCatalog {
        val library = "ui/%s/src/main/kotlin/com/pantrixui/android/%s"
        val demo = "app/src/main/kotlin/com/pantrixui/android/demo"
        return AiCatalogReader(
            version = "1.2.3",
            modules = listOf(
                ModuleSources(
                    name = "components",
                    description = "The components.",
                    sources = listOf(
                        KotlinSource(library.format("components", "components/elements/button/Button.kt"), button),
                        KotlinSource(library.format("components", "components/chart/Chart.kt"), chart)
                    )
                ),
                ModuleSources(
                    name = "foundation",
                    description = "The theme.",
                    sources = listOf(
                        KotlinSource(library.format("foundation", "foundation/files/File.kt"), files)
                    )
                )
            ),
            samples = listOf(
                KotlinSource("$demo/navigation/DemoComponent.kt", navigation),
                KotlinSource("$demo/samples/ButtonSamples.kt", buttonSamples),
                KotlinSource("$demo/samples/ChartSamples.kt", chartSamples),
                KotlinSource("$demo/samples/SampleData.kt", sampleData),
                KotlinSource("$demo/theme/OwnColor.kt", ownColor)
            ),
            english = Translations(
                english.mapValues { (_, pairs) -> pairs.joinToString("\n\n") { (tr, en) -> "> $tr\n$en" } },
                under = Translations.DEMO
            ),
            catalogued = setOf("components", "foundation"),
            language = language,
            turkish = Translations(
                turkish.mapValues { (_, pairs) -> pairs.joinToString("\n\n") { (en, tr) -> "> $en\n$tr" } },
                under = Translations.LIBRARY
            )
        ).read()
    }

    private val catalog by lazy { read() }

    private fun declaration(id: String) = catalog.declarations.single { it.id == id }

    private fun AiDeclaration.parameter(name: String) = parameters.single { it.name == name }

    @Test
    fun the_pages_are_in_the_menu_s_order_with_their_english() {
        assertEquals(listOf("chart", "button"), catalog.pages.map { it.key })
        val button = catalog.pages.last()
        assertEquals("Button", button.title)
        assertEquals("elements", button.category)
        assertEquals("A button that starts an action.", button.summary)
        assertEquals(listOf("**Variants.** `variant` says how much it stands out."), button.features)
        assertEquals(listOf("Button"), button.components)
        assertEquals(listOf("A counter", "Orders"), button.examples.map { it.title })
        assertEquals("Chart", catalog.pages.first().title)
        assertEquals(listOf("elements", "charts"), catalog.categories.map { it.key })
        assertEquals("The smallest parts.", catalog.categories.first().summary)
    }

    /** The Turkish of each component's annotation, which every one has in a catalogue read in Turkish. */
    private val buttonWords = listOf(
        "The primary action trigger." to "Asıl eylemi başlatan düğme.",
        "action, submit" to "eylem, gönder, düğme"
    )
    private val chartWords = "components/chart/Chart.md" to listOf(
        "Draws series." to "Serileri çizer.",
        "graph, plot" to "grafik, çizim"
    )

    /**
     * Read in Turkish, the pages are as the sample app writes them, their examples' code among them and what it calls
     * of the other files, and the library's documentation is in its Turkish where it has one, and in English where it
     * does not. The sample app's words want no English then. A component's description and keywords are in Turkish.
     */
    @Test
    fun a_catalogue_read_in_turkish_has_the_app_s_own_words_and_the_library_s_turkish() {
        val turkish = read(
            english = emptyMap(),
            language = AiLanguage.Turkish,
            turkish = mapOf(
                "components/elements/button/Button.md" to buttonWords + listOf(
                    "A button that starts an action." to "Bir eylemi başlatan düğme.",
                    "what it says." to "ne yazdığı."
                ),
                chartWords
            )
        )
        val component = turkish.components.first { it.name == "Button" }
        assertEquals("Asıl eylemi başlatan düğme.", component.description)
        assertEquals(listOf("eylem", "gönder", "düğme"), component.keywords)
        val (chart, button) = turkish.pages
        assertEquals("Grafik", chart.title)
        assertEquals("Bir eylemi başlatan düğme.", button.summary)
        assertEquals(listOf("**Türler.** `variant` ne kadar öne çıktığını söyler."), button.features)
        assertEquals(listOf("Sayaç", "Siparişler"), button.examples.map { it.title })
        val (counter, orders) = button.examples
        assertEquals("Basınca sayar.", counter.description)
        assertTrue("\"Basıldı: \$count\"" in counter.code && "// Her basış bir artırır" in counter.code)
        assertTrue("\"Kitap\"" in orders.code, "what the example calls of another file, as the app writes it")
        val pantrixButton = turkish.declarations.first { it.name == "PantrixButton" }
        assertEquals("Bir eylemi başlatan düğme.", pantrixButton.description)
        assertEquals("ne yazdığı.", pantrixButton.parameters.single { it.name == "text" }.description)
        assertEquals("called at a press.", pantrixButton.parameters.single { it.name == "onClick" }.description)
    }

    /**
     * A component without the Turkish of its description or of its keywords stops a catalogue read in Turkish, which a
     * search in Turkish would not find it by; the English catalogue wants none.
     */
    @Test
    fun a_component_without_its_turkish_words_stops_a_catalogue_read_in_turkish() {
        val failure = assertFailsWith<GradleException> {
            read(
                english = emptyMap(),
                language = AiLanguage.Turkish,
                turkish = mapOf("components/elements/button/Button.md" to buttonWords.take(1), chartWords)
            )
        }
        assertTrue("components/elements/button/Button.md: Button" in failure.message.orEmpty(), failure.message)
        assertEquals(listOf("action", "submit"), catalog.components.first { it.name == "Button" }.keywords)
    }

    /** A keyword in Turkish is a lower case word of any letter, and the build stops on one that is not. */
    @Test
    fun a_turkish_keyword_is_a_lower_case_word_of_any_letter() {
        val failure = assertFailsWith<GradleException> {
            read(
                english = emptyMap(),
                language = AiLanguage.Turkish,
                turkish = mapOf(
                    "components/elements/button/Button.md" to listOf(
                        "The primary action trigger." to "Asıl eylemi başlatan düğme.",
                        "action, submit" to "eylem, Gönder"
                    ),
                    chartWords
                )
            )
        }
        assertTrue("not lower case words: Gönder" in failure.message.orEmpty(), failure.message)
    }

    @Test
    fun an_overloaded_function_s_id_has_its_parameters_types_and_a_page_names_every_form() {
        val first = "com.pantrixui.android.components.elements.button.PantrixButton(String, () -> Unit, Modifier, ButtonVariant, " +
            "(@Composable () -> Unit)?, Int, String?)"
        val second = "com.pantrixui.android.components.elements.button.PantrixButton(() -> Unit, @Composable RowScope.() -> Unit)"
        assertEquals(
            listOf(
                first,
                second,
                "com.pantrixui.android.components.elements.button.ButtonVariant",
                "com.pantrixui.android.components.elements.button.ButtonVariant.colors"
            ),
            catalog.pages.last().api
        )
        assertEquals(listOf("button"), declaration(first).pages)
        assertEquals("ButtonVariant", declaration("com.pantrixui.android.components.elements.button.ButtonVariant.colors").receiver)
    }

    @Test
    fun a_parameter_says_what_its_type_asks_and_what_its_default_is() {
        val button = catalog.declarations.first { it.component == "Button" }
        val variant = button.parameter("variant")
        assertEquals("enum", variant.kind)
        assertEquals("com.pantrixui.android.components.elements.button.ButtonVariant", variant.ref)
        assertEquals("ButtonVariant.Primary", variant.default)
        assertEquals("how much it stands out.", variant.description)
        assertEquals("composable", button.parameter("icon").kind)
        assertTrue(button.parameter("icon").nullable)
        // The constant a caller cannot see is written as its value.
        assertEquals("40", button.parameter("size").default)
        assertNull(button.parameter("text").default)
        assertTrue(button.composable)
        assertTrue(button.signature.startsWith("@Composable\nfun PantrixButton("))
        // A parameter the text describes by its name has no words of its own.
        val content = catalog.declarations.last { it.name == "PantrixButton" }.parameter("content")
        assertEquals("composable", content.kind)
        assertEquals("", content.description)
    }

    @Test
    fun a_type_lists_its_entries_members_and_constructors_and_a_type_inside_it_has_an_id() {
        val variant = declaration("com.pantrixui.android.components.elements.button.ButtonVariant")
        assertEquals("enum", variant.kind)
        assertEquals(listOf("Primary", "Text"), variant.entries.map { it.name })
        assertEquals("The main action.", variant.entries.first().description)
        // The enum's constructor is the enum's own business.
        assertEquals(emptyList(), variant.parameters)
        val point = declaration("com.pantrixui.android.components.chart.ChartPoint")
        assertEquals(listOf("across.", "up."), point.parameters.map { it.description })
        // What it calls is no part of what a caller writes.
        assertEquals("constructor(text: String)", point.constructors.single().signature)
        assertEquals("two numbers and a comma.", point.constructors.single().parameters.single().description)
        val kind = point.members.single()
        assertEquals("com.pantrixui.android.components.chart.ChartPoint.Kind", kind.id)
        assertEquals("enum", kind.kind)
        val chart = catalog.declarations.first { it.component == "Chart" }
        assertEquals("com.pantrixui.android.components.chart.ChartPoint.Kind", chart.parameter("kind").ref)
        assertEquals("enum", chart.parameter("kind").kind)
        assertEquals("com.pantrixui.android.components.chart.ChartSeries", chart.parameter("series").ref)
    }

    @Test
    fun an_overriding_property_is_described_by_what_it_overrides() {
        val line = declaration("com.pantrixui.android.components.chart.LineSeries")
        assertEquals("What the series is called, which its legend writes.", line.parameter("name").description)
        assertEquals("com.pantrixui.android.components.chart.ChartPoint", line.parameter("points").ref)
        assertEquals("list", line.parameter("points").kind)
    }

    @Test
    fun a_top_level_declaration_says_its_module_its_package_and_its_file() {
        val uri = declaration("com.pantrixui.android.foundation.files.PantrixFile.uri")
        assertEquals("String", uri.type)
        assertEquals("foundation", uri.module)
        assertEquals("com.pantrixui.android.foundation.files", uri.packageName)
        assertEquals("ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/files/File.kt", uri.source?.path)
    }

    @Test
    fun a_component_has_its_page_its_forms_its_tags_and_its_snippets() {
        val button = catalog.components.single { it.name == "Button" }
        assertEquals("PantrixButton", button.function)
        assertEquals("button", button.page)
        assertEquals(2, button.overloads.size)
        assertEquals(button.declaration, button.overloads.first())
        assertEquals(listOf("Button", "ButtonSpinner"), button.tags)
        assertEquals(listOf("action", "submit"), button.keywords)
        assertEquals("components", button.module)
        // An annotation's raw string writes a dollar sign as a template.
        assertEquals(
            listOf(
                "PantrixButton(text = stringResource(Res.string.save), onClick = onSave)",
                "PantrixButton(text = \"\$count\", onClick = {}, variant = ButtonVariant.Text)"
            ),
            button.snippets.map { it.code }
        )
        assertEquals(listOf("Chart", "Button"), catalog.components.map { it.name })
        assertEquals(emptyList(), catalog.components.first().tags)
    }

    @Test
    fun an_example_is_its_english_code_with_the_imports_it_needs() {
        val counter = catalog.pages.last().examples.first()
        assertEquals("Counts at a press.", counter.description)
        assertTrue("\"Pressed: \$count\"" in counter.code)
        assertTrue("// Each press adds one" in counter.code)
        assertEquals(
            listOf(
                "androidx.compose.runtime.getValue",
                "androidx.compose.runtime.mutableStateOf",
                "androidx.compose.runtime.remember",
                "androidx.compose.runtime.setValue",
                "com.pantrixui.android.components.elements.button.PantrixButton"
            ),
            counter.imports
        )
    }

    @Test
    fun an_example_brings_what_it_calls_of_the_other_files_of_the_examples() {
        val orders = catalog.pages.last().examples.last()
        // Its own file's helper, which the app shows too, and the list another file keeps for every example.
        assertTrue("private fun OrderButton(order: String)" in orders.code)
        assertTrue("internal val sampleOrders = listOf(\"Book\", \"Pen\")" in orders.code)
        assertTrue("androidx.compose.foundation.layout.Row" in orders.imports)
        assertTrue("com.pantrixui.android.components.elements.button.ButtonVariant" in orders.imports)
        assertFalse(orders.imports.any { it.startsWith("com.pantrixui.android.demo") })
        assertEquals(
            listOf("ownColor" to "The examples' own colour: a purple in none of the theme's roles."),
            orders.appNames.map { it.name to it.description }
        )
    }

    @Test
    fun a_component_no_page_documents_stops_the_build() {
        val samples = chartSamples.replace("\"PantrixChart\", ", "")
        val failure = assertFailsWith<GradleException> { read(chartSamples = samples) }
        assertTrue("no page of the sample app documents PantrixChart" in failure.message.orEmpty(), failure.message)
    }

    @Test
    fun a_component_a_search_would_not_find_by_its_keywords_stops_the_build() {
        fun failure(keywords: String): String = assertFailsWith<GradleException> {
            read(button = button.replace("keywords = [\"action\", \"submit\"]", "keywords = $keywords"))
        }.message.orEmpty()
        assertTrue("the @PantrixComponent of Button gives no keywords" in failure("[]"))
        assertTrue("has keywords that are not lower case words: Submit" in failure("[\"action\", \"Submit\"]"))
        assertTrue("gives a keyword twice" in failure("[\"action\", \"action\"]"))
    }

    @Test
    fun a_snippet_that_calls_a_component_as_it_is_not_stops_the_build() {
        val wrong = button.replace("onClick = onSave)", "label = onSave)")
        val failure = assertFailsWith<GradleException> { read(button = wrong) }
        assertTrue(
            "PantrixButton, \"Saving\": `label` is given to PantrixButton" in failure.message.orEmpty(),
            failure.message
        )
        // A call after a dot is read against the library's extensions and the members of its types too.
        val dotted = button.replace("variant = ButtonVariant.Text)", "variant = ButtonVariant.Text)\nButtonVariant.Text.colors(alpha = 1)")
        val extension = assertFailsWith<GradleException> { read(button = dotted) }
        assertTrue(
            "PantrixButton, \"A count\": `alpha` is given to colors, and no form of colors" in extension.message.orEmpty(),
            extension.message
        )
    }

    @Test
    fun a_text_of_the_sample_app_without_its_english_stops_the_build() {
        val missing = english + ("samples/ChartSamples.md" to english.getValue("samples/ChartSamples.md").drop(1))
        val failure = assertFailsWith<GradleException> { read(english = missing) }
        assertTrue("These texts of the sample app have no English" in failure.message.orEmpty(), failure.message)
        assertTrue("(1 in all)" in failure.message.orEmpty(), failure.message)
        assertTrue("samples/ChartSamples.md: Sayıları çizer." in failure.message.orEmpty(), failure.message)
    }

    /** [text] with `<D>` for a dollar sign and `<Q>` for three quotes, which a raw string cannot hold as they are. */
    private fun source(text: String): String = text.trimIndent().replace("<D>", "\$").replace("<Q>", "\"\"\"")
}
