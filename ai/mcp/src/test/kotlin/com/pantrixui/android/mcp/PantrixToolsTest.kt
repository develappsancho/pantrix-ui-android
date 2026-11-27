package com.pantrixui.android.mcp

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** What each tool answers from the documents the jar carries, as an assistant asks it. */
class PantrixToolsTest {
    private val docs = PantrixDocuments.fromJar()
    private val tools = PantrixTools(docs)

    @Test
    fun a_component_is_found_by_what_another_design_system_calls_it() {
        assertTrue(firstHit(tools.searchComponents("toast", null, 5)).startsWith("- **Snackbar**"))
        assertTrue(firstHit(tools.searchComponents("bottom sheet", null, 5)).startsWith("- **Sheet**"))
        assertTrue(firstHit(tools.searchComponents("dropdown", null, 5)).startsWith("- **Select**"))
        val all = tools.searchComponents(null, null, 1000)
        assertEquals(docs.data.components.size, all.text.lines().count { it.startsWith("- **") })
        val charts = tools.searchComponents(null, "chart", 1000).text.lines().count { it.startsWith("- **") }
        assertEquals(docs.data.components.count { it.category == "chart" }, charts)
        assertTrue(tools.searchComponents(null, "no-such", 5).isError)
    }

    /**
     * A component is found by a sentence, by the most of its words that it holds and by a keyword the sentence names,
     * and by Turkish words, typed with Turkish letters or without them, and with an ending on them.
     */
    @Test
    fun a_component_is_found_by_a_sentence_and_in_turkish() {
        mapOf(
            "a comment box with several lines" to "TextArea",
            "pick a range of dates" to "DatePicker",
            "bildirim" to "Snackbar",
            "geri al" to "Snackbar",
            "tarih seçici" to "DatePicker",
            "tarih secici" to "DatePicker",
            "takvimden tarih seçmek" to "DatePicker",
            "çok satırlı yorum kutusu" to "TextArea",
            "açılır liste" to "Select",
            "parola" to "SecureTextField",
            "onay kutusu" to "Checkbox",
            "kenar çubuğu" to "Sidebar",
            "DÜĞME" to "Button",
            "İKON DÜĞMESİ" to "IconButton"
        ).forEach { (query, component) ->
            assertTrue(firstHit(tools.searchComponents(query, null, 5)).startsWith("- **$component**"), query)
        }
        assertEquals(
            listOf("ArrowBack", "ArrowForward"),
            Regex("""PantrixIcons\.(\w+)""").findAll(tools.searchIcons("arrow", 2).text).map { it.groupValues[1] }.toList()
        )
        assertFalse("Mirrored in a language" in tools.searchIcons("arrow", 2).text, "an icon says it mirrors once")
        assertTrue(tools.searchIcons("kapat", 1).text.startsWith("- `PantrixIcons.Close`"))
        assertTrue("Kapatmak" in tools.searchIcons("close", 1, Language.Turkish).text)
    }

    /**
     * In Turkish an answer says what it describes in Turkish: a component's words, its page, a guide, an example as
     * the demo writes it, a declaration's documentation. A reference of the skill is written in English alone.
     */
    @Test
    fun an_answer_in_turkish_is_in_the_documents_turkish() {
        val turkish = Language.Turkish
        val found = tools.searchComponents("toast", null, 1, turkish).text
        assertTrue("Uygulamanın az önce yaptığı" in found, found)
        assertEquals(docs.text("tr/pages/snackbar.md"), tools.getComponent("Snackbar", turkish).text)
        assertEquals(docs.text("tr/guides/testing.md"), tools.getDocumentationPage("guide/testing", turkish).text)
        assertEquals(docs.text("tr/pages/colors.md"), tools.getDocumentationPage("Renkler", turkish).text)
        assertEquals(
            docs.text("skills/pantrix-ui-android/references/theming.md"),
            tools.getDocumentationPage("skill/theming", turkish).text
        )
        val gauge = docs.data(turkish).pages.first { it.key == "gauge" }.examples.first { it.name == "GaugePlain" }
        assertTrue(tools.getExample("GaugePlain", turkish).text.startsWith("# ${gauge.title}"))
        assertTrue("snackbar'ın ne kadar kaldığı" in tools.getApi("SnackbarDuration", turkish).text)
        assertTrue(tools.getChangelog(null, turkish).text.substringAfter("\n\n").startsWith("# "))
        val pages = tools.searchDocumentation("katlanabilir", 5, turkish).text
        assertTrue("(`adaptive-" in pages, pages)
    }

    @Test
    fun a_component_is_given_by_its_name_its_composable_or_its_page() {
        val page = docs.text("pages/date-picker.md")
        listOf("DatePicker", "PantrixDatePicker", "date-picker", "date picker").forEach { name ->
            assertEquals(page, tools.getComponent(name).text, name)
        }
        val unknown = tools.getComponent("Buton")
        assertTrue(unknown.isError)
        assertTrue("Did you mean: `Button`" in unknown.text, unknown.text)
    }

    @Test
    fun a_component_s_metadata_is_its_annotation_and_its_overloads_as_data() {
        val metadata = Json.parseToJsonElement(tools.getComponentMetadata("Button").text).jsonObject
        assertEquals("com.pantrixui.android.components.elements.button.PantrixButton", metadata.getValue("import").jsonPrimitive.content)
        assertEquals("com.pantrixui.android:components", metadata.getValue("artifact").jsonPrimitive.content)
        val overloads = metadata.getValue("overloadDeclarations").jsonArray
        assertTrue(overloads.isNotEmpty())
        val parameters = overloads.first().jsonObject.getValue("parameters").jsonArray.map {
            it.jsonObject.getValue("name").jsonPrimitive.content
        }
        assertTrue("text" in parameters && "tagKey" in parameters, parameters.toString())
    }

    @Test
    fun a_declaration_is_found_and_given_in_full() {
        assertTrue("`PantrixSnackbarState`" in tools.searchApi("snackbar state", null, null, 5).text)
        assertTrue("`PantrixSnackbarState.show`" in tools.searchApi("show a snackbar", null, "function", 20).text)
        val variant = tools.getApi("ButtonVariant").text
        assertTrue(variant.startsWith("### ButtonVariant"), variant.take(200))
        assertTrue("enum class ButtonVariant" in variant)
        // Every overload of a function, and a member of a type by the type.
        val buttons = tools.getApi("PantrixButton").text
        assertTrue(Regex("""^### PantrixButton$""", RegexOption.MULTILINE).findAll(buttons).count() >= 2)
        assertTrue(tools.getApi("PantrixSnackbarState.show").text.startsWith("### PantrixSnackbarState"))
        assertTrue(tools.getApi("com.pantrixui.android.foundation.theme.PantrixTheme").text.startsWith("### PantrixTheme"))
        assertTrue(tools.getApi("NoSuchThing").isError)
    }

    @Test
    fun icons_pages_examples_the_changelog_and_the_rules_are_given() {
        assertTrue("`PantrixIcons.Close`" in tools.searchIcons("close", 5).text)
        assertEquals(docs.data.icons.size, tools.searchIcons(null, 1000).text.lines().size)
        val fold = tools.searchDocumentation("fold", 5).text
        assertTrue("(`adaptive-" in fold, fold)
        assertTrue(tools.getDocumentationPage("colors").text.startsWith("# Colours"))
        assertTrue(tools.getDocumentationPage("no-such-page").isError)
        assertTrue("`GaugePlain`" in tools.listExamples("Gauge", null).text)
        assertTrue("- `gauge` (Gauge): " in tools.listExamples(null, null).text)
        val example = tools.getExample("GaugePlain").text
        assertTrue("import com.pantrixui.android.components.chart.gauge.PantrixGauge" in example, example)
        assertTrue("PantrixGauge(" in example)
        assertEquals(example, tools.getExample("gauge/GaugePlain").text)
        val changelog = tools.getChangelog(null).text
        assertTrue(changelog.startsWith("Answered by the MCP server of Pantrix UI Android "), changelog.take(LISTED))
        assertTrue(changelog.substringAfter("\n\n").startsWith("# Changelog"))
        // The newest part by its name, whatever it is: Unreleased between releases, the version's own in its release.
        val newest = docs.text(PantrixDocuments.CHANGELOG).lines().first { it.startsWith("## [") }
        val name = newest.substringAfter('[').substringBefore(']')
        assertTrue(tools.getChangelog(name.lowercase()).text.substringAfter("\n\n").startsWith(newest), name)
        assertTrue(tools.getChangelog("9.9.9").isError)
        val rules = tools.getRules().text
        assertTrue(rules.startsWith("# Pantrix UI Android"), rules.take(LISTED))
        listOf("## Core rules", "**No Material.**", "## Material's names, Pantrix's components", "## References")
            .forEach { assertTrue(it in rules, it) }
        // The front matter is the skill's to an assistant that installs it, and says nothing to one that asks here.
        assertFalse("name: pantrix-ui-android" in rules)
        assertEquals(rules, tools.getDocumentationPage("skill").text)
    }

    @Test
    fun the_skill_s_references_are_searched_and_given_by_their_keys_and_by_the_skill_s_links() {
        val theming = docs.text("skills/pantrix-ui-android/references/theming.md")
        listOf("skill/theming", "references/theming.md", "theming.md", "theming", "Theming").forEach { key ->
            assertEquals(theming, tools.getDocumentationPage(key).text, key)
        }
        // A bare key is a page's first: the page of accessibility is not the reference of it.
        assertEquals(docs.text("pages/accessibility.md"), tools.getDocumentationPage("accessibility").text)
        assertEquals(
            docs.text("skills/pantrix-ui-android/references/accessibility.md"),
            tools.getDocumentationPage("skill/accessibility").text
        )
        val unknown = tools.getDocumentationPage("skill/no-such")
        assertTrue(unknown.isError)
        assertTrue("`skill/forms`" in unknown.text && "`skill` the skill itself" in unknown.text, unknown.text)
        // A reference is found as a page is: by its title first, by what its text says after.
        val forms = tools.searchDocumentation("forms and inputs", 3).text
        assertTrue(forms.startsWith("- **Forms and inputs** (`skill/forms`): "), forms)
        val testing = tools.searchDocumentation("testing a screen with doubles", 5).text
        assertTrue("(`skill/testing`)" in testing, testing)
        // Every reference the skill links is one the documentation gives.
        Regex("""]\((references/[\w-]+\.md)\)""").findAll(docs.text(PantrixDocuments.SKILL)).forEach { link ->
            assertFalse(tools.getDocumentationPage(link.groupValues[1]).isError, link.value)
        }
    }

    @Test
    fun the_skill_is_a_resource_whole_and_its_references_are_listed_with_the_pages() {
        val resources = PantrixResources(docs)
        val skill = resources.read("pantrix://skill").orEmpty()
        assertTrue(skill.startsWith("---\nname: pantrix-ui-android\n"), skill.take(LISTED))
        docs.references.forEach { assertTrue(docs.text(it.path).trimEnd() in skill, it.key) }
        val listed = Json.parseToJsonElement(resources.read("pantrix://documentation").orEmpty()).jsonArray
        val references = listed.map { it.jsonObject }.filter { it.getValue("category").jsonPrimitive.content == "skill" }
        assertEquals(docs.references.map { it.key }, references.map { it.getValue("key").jsonPrimitive.content })
        assertEquals(docs.data.pages.size + docs.guides.size + docs.references.size, listed.size)
    }

    @Test
    fun the_guides_are_searched_listed_and_given_by_their_keys_their_paths_and_their_titles() {
        assertEquals(GUIDES, docs.guides.size)
        val testing = docs.text("guides/testing.md")
        assertTrue(testing.startsWith("# Guide to Testing a Screen\n\nThis document explains"), testing.take(LISTED))
        listOf("guide/testing", "guides/testing.md", "Guide to Testing a Screen").forEach { key ->
            assertEquals(testing, tools.getDocumentationPage(key).text, key)
        }
        // A bare name is a reference's before it is a guide's.
        assertEquals(docs.text("skills/pantrix-ui-android/references/testing.md"), tools.getDocumentationPage("testing").text)
        val unknown = tools.getDocumentationPage("guide/no-such")
        assertTrue(unknown.isError)
        assertTrue("`guide/date-time`" in unknown.text, unknown.text)
        val found = tools.searchDocumentation("the clipboard's traits announced by the system", 5).text
        assertTrue("(`guide/clipboard`)" in found, found)
        val listed = Json.parseToJsonElement(PantrixResources(docs).read("pantrix://documentation").orEmpty()).jsonArray
        val guides = listed.map { it.jsonObject }.filter { it.getValue("category").jsonPrimitive.content == "guide" }
        assertEquals(docs.guides.map { it.key }, guides.map { it.getValue("key").jsonPrimitive.content })
        // A guide leads to another guide among the documents, and to any other file of the repository on its site.
        Regex("""]\(\.\./(guides/[\w-]+\.md)(#[^)]*)?\)""").findAll(docs.guides.joinToString("\n") { docs.text(it.path) })
            .forEach { link -> assertTrue(link.groupValues[1] in docs.files, link.value) }
        docs.guides.forEach { guide -> assertFalse("Türkçesi:" in docs.text(guide.path), guide.key) }
    }

    private fun firstHit(answer: Answer): String = answer.text.lines().first { it.startsWith("- ") }

    private companion object {
        /** How much of a long answer a failure shows. */
        const val LISTED = 200

        /** The guides for apps, in English: each guide under docs/guide that has its `.en.md`, these documents' too. */
        const val GUIDES = 26
    }
}
