package com.pantrixui.android.plugins.democatalog

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The English twin of a file of examples: the same code in a package of its own, with the words a person reads in
 * English. Which strings are words is decided here, and a wrong guess either leaves Turkish on an English page or
 * breaks the example: a key that is translated in one place and not in another no longer finds itself.
 */
class SampleTwinTest {
    private val path = "app/src/main/kotlin/com/pantrixui/android/demo/samples/MenuSamples.kt"
    private val file = "samples/MenuSamples.md"

    private val source =
        """
        package com.pantrixui.android.demo.samples

        import com.pantrixui.android.demo.catalog.DemoExample

        /** Türkçe bir açıklama: ikizde olduğu gibi kalır, kimse okumaz. */
        @DemoExample(DemoComponent.Menu, "Dosya menüsü", uses = ["ROWS"])
        @Composable
        internal fun MenuOfAFile() {
            var chosen by remember { mutableStateOf("rename") }
            val report = LocalExampleEvents.current
            // YANLIŞ: satırın adı iki yerde yazılı.
            MenuItem(text = "Yeniden adlandır", onClick = { report("Yeniden adlandır seçildi") }, tagKey = "rename")
            MenuItem(text = "Sil", key = "sil", onClick = { chosen = "sil" }) // sonda bir not
            PantrixText(text = "${'$'}{ROWS.size} satır, seçili: ${'$'}chosen")
            PantrixText(text = "${'$'}count")
            PantrixText(text = "48,2")
        }

        private val ROWS = listOf("Yeniden adlandır", "Sil")
        """.trimIndent() + "\n"

    private val memory =
        """
        > "Yeniden adlandır"
        "Rename"

        > "Yeniden adlandır seçildi"
        "Rename was chosen"

        > "Sil"
        "Delete"

        > "${'$'}{ROWS.size} satır, seçili: ${'$'}chosen"
        "${'$'}{ROWS.size} rows, chosen: ${'$'}chosen"

        > // YANLIŞ: satırın adı iki yerde yazılı.
        // WRONG: the row's name is written in two places.
        """.trimIndent()

    private fun twin(memory: String = this.memory): Pair<SampleTwin, Translations> {
        val english = Translations(mapOf(file to memory), under = Translations.DEMO)
        return SampleTwin(KotlinSource(path, source), english) to english
    }

    @Test
    fun the_twin_is_the_same_code_in_a_package_of_its_own() {
        val (twin, _) = twin()
        assertEquals("com.pantrixui.android.demo.samples.en", twin.packageName)
        assertTrue(twin.text.startsWith("package com.pantrixui.android.demo.samples.en\n"), twin.text)
        // Nothing but its package and its words differs: what it imports and what it declares is as it was.
        assertTrue("import com.pantrixui.android.demo.catalog.DemoExample\n" in twin.text)
        assertEquals(source.lines().size, twin.text.lines().size)
        assertEquals(listOf("MenuOfAFile", "ROWS"), twin.read.declarations.map { it.name })
    }

    @Test
    fun the_words_a_person_reads_are_in_english_wherever_they_stand() {
        val (twin, english) = twin()
        val text = twin.text
        assertTrue("MenuItem(text = \"Rename\", onClick = { report(\"Rename was chosen\") }" in text, text)
        // The same text has the same English in a constant under the example as in the example.
        assertTrue("private val ROWS = listOf(\"Rename\", \"Delete\")" in text, text)
        // What is put in a string stays as it is, wherever the English moves it.
        assertTrue("PantrixText(text = \"\${ROWS.size} rows, chosen: \$chosen\")" in text, text)
        assertTrue("// WRONG: the row's name is written in two places." in text, text)
        assertFalse("YANLIŞ" in text, text)
        // A comment nothing was written for stays, and is reported.
        assertTrue("// sonda bir not" in text, text)
        assertTrue("// sonda bir not" in english.untranslated.getValue(file))
    }

    @Test
    fun a_key_stays_itself_everywhere_in_its_file() {
        val (twin, english) = twin()
        val text = twin.text
        // Given to `tagKey` or `key`, a string names something: it is not asked for.
        assertTrue("tagKey = \"rename\")" in text, text)
        // And the same text elsewhere in the file is the same key: what is compared with it has to stay itself. The
        // label beside it is another text, with a capital, and is a word.
        assertTrue("var chosen by remember { mutableStateOf(\"rename\") }" in text, text)
        assertTrue("MenuItem(text = \"Delete\", key = \"sil\", onClick = { chosen = \"sil\" })" in text, text)
        val asked = english.asIsWanted().getValue(file).lines()
        assertFalse("> \"sil\"" in asked, asked.toString())
        assertFalse("> \"rename\"" in asked, asked.toString())
    }

    /**
     * A string names something by where it stands, and not only by the name of the parameter it is given to: a test
     * tag, the key of an index, a string that is compared, what a parameter that names something is where nothing is
     * given, and an argument given by its place to such a parameter, of what the file declares or of what is declared
     * outside it. None is asked for: translated by mistake, a tag or a field's id would change in English only.
     */
    @Test
    fun a_string_that_names_something_by_where_it_stands_is_not_asked_for() {
        val keyed =
            """
            package com.pantrixui.android.demo.samples

            @Composable
            internal fun Keyed(tagKey: String = "orders") {
                val form = rememberFormState()
                val plan = form.field<String?>("plan", initial = null, Rules.required("Bir plan seçin"))
                val external = event.props["external"]
                val other = if (locale.language == "en") "İngilizce" else "Türkçe"
                Line("Bütçe", "row_budget")
                Box(modifier = Modifier.testTag("list_files"))
                SidebarItem(
                    "projects",
                    "Projeler"
                )
                Sum("ab" + "cd", listOf("Toplam"))
            }

            @Composable
            private fun Line(
                text: String,
                tag: String
            ) {
            }
            """.trimIndent() + "\n"
        val outside = mapOf(
            "field" to listOf(listOf("id", "initial", "rules")),
            "SidebarItem" to listOf(listOf("key", "label"))
        )
        val english = Translations(emptyMap(), under = Translations.DEMO)
        SampleTwin(KotlinSource(path, keyed), english) { name -> outside[name].orEmpty() }.text
        assertEquals(
            listOf(
                "\"Bir plan seçin\"",
                "\"İngilizce\"",
                "\"Türkçe\"",
                "\"Bütçe\"",
                "\"Projeler\"",
                // A part of an expression is no argument on its own, and what a list is given names nothing.
                "\"ab\"",
                "\"cd\"",
                "\"Toplam\""
            ),
            english.untranslated.getValue(file)
        )
    }

    @Test
    fun what_is_no_word_is_not_asked_for() {
        val (_, english) = twin().also { it.first.text }
        val asked = english.asIsWanted().getValue(file).lines().filter { it.startsWith("> ") }
        // An annotation's arguments are read by the build, not drawn: the title has its own entry, as a text.
        assertFalse("> \"Dosya menüsü\"" in asked, asked.toString())
        assertFalse("> \"ROWS\"" in asked, asked.toString())
        // A string that is only a value put in says nothing in any language. A number is written in one, 48.2 here.
        assertFalse("> \"\$count\"" in asked, asked.toString())
        assertEquals(
            listOf(
                "> \"Yeniden adlandır\"",
                "> \"Yeniden adlandır seçildi\"",
                "> \"Sil\"",
                "> \"\${ROWS.size} satır, seçili: \$chosen\"",
                "> \"48,2\"",
                "> // YANLIŞ: satırın adı iki yerde yazılı.",
                "> // sonda bir not"
            ),
            asked
        )
    }

    /**
     * A text of the data that the code compares is translated in both places at once, so that the comparison still
     * holds. One that is only compared is a key, and so is one that names something elsewhere.
     */
    @Test
    fun a_text_that_is_compared_is_translated_with_the_data_it_is_compared_with() {
        val compared =
            """
            package com.pantrixui.android.demo.samples

            private val ORDERS = listOf("Teslim edildi", "Yolda")

            internal fun left() = ORDERS.count { it != "Teslim edildi" }

            internal fun isTurkish() = locale.language == "tr"
            """.trimIndent()
        val english = Translations(mapOf(file to "> \"Teslim edildi\"\n\"Delivered\""), under = Translations.DEMO)
        val text = SampleTwin(KotlinSource(path, compared), english).text
        assertTrue("listOf(\"Delivered\", \"Yolda\")" in text, text)
        assertTrue("it != \"Delivered\"" in text, text)
        assertEquals(mapOf(file to listOf("\"Yolda\"")), english.untranslated)
    }

    @Test
    fun without_its_english_the_twin_is_its_source_in_another_package() {
        val (twin, english) = twin(memory = "")
        assertEquals(source.replace("demo.samples\n", "demo.samples.en\n"), twin.text)
        assertEquals(7, english.untranslated.getValue(file).size)
    }
}
