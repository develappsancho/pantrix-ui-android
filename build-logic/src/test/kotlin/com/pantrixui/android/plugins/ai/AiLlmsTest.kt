package com.pantrixui.android.plugins.ai

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** `llms.txt` and `llms-full.txt` as [AiLlms] writes them, from a catalogue written here by hand. */
class AiLlmsTest {
    private val button = aiDeclaration(
        id = "com.pantrixui.android.components.PantrixButton",
        name = "PantrixButton",
        kind = "function",
        signature = "fun PantrixButton(text: String)",
        description = "A button.",
        module = "components",
        packageName = "com.pantrixui.android.components"
    )

    private val testTheme = aiDeclaration(
        id = "com.pantrixui.android.testing.PantrixTestTheme",
        name = "PantrixTestTheme",
        kind = "function",
        signature = "fun PantrixTestTheme(content: @Composable () -> Unit)",
        description = "The theme of a test.",
        module = "testing",
        packageName = "com.pantrixui.android.testing"
    )

    private val buttonPage = AiPage(
        key = "button",
        title = "Button",
        category = "elements",
        summary = "The button that starts an action: save. It has variants.\n\nA second paragraph.",
        features = emptyList(),
        api = listOf(button.id!!),
        examples = emptyList()
    )

    private val tagsPage = AiPage(
        key = "test-tags",
        title = "Test tags",
        category = "platform",
        summary = "The tag automation finds a component by: `Section.Component_key`. More of it.",
        features = emptyList(),
        api = emptyList(),
        examples = emptyList()
    )

    private val catalog = AiCatalog(
        version = "1.2.3",
        modules = listOf(
            AiModule("components", "com.pantrixui.android:components", "The components.", listOf("com.pantrixui.android.components")),
            AiModule("testing", "com.pantrixui.android:testing", "Test helpers.", listOf("com.pantrixui.android.testing"))
        ),
        categories = listOf(
            AiCategory("elements", "Elements", ""),
            AiCategory("platform", "Platform & services", ""),
            AiCategory("adaptive", "Adaptive", "")
        ),
        pages = listOf(buttonPage, tagsPage),
        components = listOf(
            AiComponent(
                name = "Button",
                function = "PantrixButton",
                category = "elements",
                description = "The primary action trigger.",
                keywords = listOf("action", "submit"),
                module = "components",
                packageName = "com.pantrixui.android.components",
                declaration = button.id!!,
                overloads = listOf(button.id!!),
                parts = emptyList(),
                page = "button",
                tags = listOf("Button"),
                snippets = emptyList()
            )
        ),
        declarations = listOf(button, testTheme),
        icons = emptyList()
    ).also {
        button.pages = listOf("button")
        buttonPage.components = listOf("Button")
    }

    private val guides = AiGuides(
        texts = mapOf(
            "docs/guide/testing/TESTING_GUIDE.en.md" to
                "# 🧪 Guide to Testing a Screen\n\nTürkçesi: [TESTING_GUIDE.md](./TESTING_GUIDE.md)\n\n" +
                "This document explains how a screen is tested. More of it.\n\n## 1. The Problem\n\n" +
                "See the [date guide](../date-time/DATE_TIME_GUIDE.en.md).\n",
            "docs/guide/date-time/DATE_TIME_GUIDE.en.md" to
                "# 📅 Date and Time Guide\n\nTürkçesi: [DATE_TIME_GUIDE.md](./DATE_TIME_GUIDE.md)\n\nA day and a time.\n"
        ),
        repositoryUrl = "https://code.example/blob/main/"
    )

    private fun llms(
        baseUrl: String = "",
        skill: Boolean = true,
        guides: Boolean = true,
        tools: Boolean = true
    ): AiLlms = AiLlms(
        catalog = catalog,
        markdown = AiMarkdown(catalog, baseUrl),
        description = "A library.",
        example = "PantrixTheme { }",
        schema = "pantrix-ui-android.schema.json",
        baseUrl = baseUrl,
        rules = "1. **No Material.** Write Pantrix's components.\n2. **Tags.** Every control a key.".takeIf { skill },
        skill = "skills/pantrix-ui-android/SKILL.md".takeIf { skill },
        guides = this.guides.takeIf { guides },
        tools = mapOf("com.pantrixui.android:detekt-rules" to "The rules.", "com.pantrixui.android:mcp" to "The server.")
            .takeIf { tools }
            .orEmpty()
    )

    @Test
    fun the_index_says_what_the_library_is_and_where_each_document_is() {
        val expected =
            """
            # Pantrix UI Android

            > A library.

            Version `1.2.3`, under the Maven group `com.pantrixui.android`:

            - `com.pantrixui.android:components`: The components.
            - `com.pantrixui.android:testing`: Test helpers.

            For an app's tools, in the same version:

            - `com.pantrixui.android:detekt-rules`: The rules.
            - `com.pantrixui.android:mcp`: The server.

            ```kotlin
            PantrixTheme { }
            ```

            Code that uses Pantrix UI Android keeps to these rules:

            1. **No Material.** Write Pantrix's components.
            2. **Tags.** Every control a key.

            Each page below is a page of the demo app as Markdown: what it is for, what it can do, examples whose code the demo compiles, with their imports, and the API it documents. A guide tells how a part of the library is used across an app: the problem every Android app with Jetpack Compose has there, the library's answer, its pitfalls and how it is tested. A module's API reference has every public declaration of the module, and `llms-full.txt` all of it in one file.

            An assistant given Pantrix UI Android's MCP server, `pantrix-ui-android`, asks these same documents through its tools, and one given the skill `pantrix-ui-android` has these rules, how a screen is built and how the parts of the library fit together.

            ## Elements

            - [Button](pages/button.md): The button that starts an action: save. Composable: `PantrixButton`.

            ## Platform & services

            - [Test tags](pages/test-tags.md): The tag automation finds a component by: `Section.Component_key`.

            ## Guides

            - [Date and Time Guide](guides/date-time.md): A day and a time.
            - [Guide to Testing a Screen](guides/testing.md): This document explains how a screen is tested.

            ## API reference

            - [com.pantrixui.android:components](api/components.md): The components.
            - [com.pantrixui.android:testing](api/testing.md): Test helpers.

            ## Optional

            - [pantrix-ui-android.json](pantrix-ui-android.json): The library as data, for tools: its pages with their examples, its components and every public declaration with its parameters.
            - [pantrix-ui-android.schema.json](pantrix-ui-android.schema.json): The JSON Schema that says what pantrix-ui-android.json holds.
            - [llms-full.txt](llms-full.txt): Every page, every guide and the rest of the API in one file.
            - [CHANGELOG.md](CHANGELOG.md): What changed in each version, for someone who uses the library.
            - [skills/pantrix-ui-android/SKILL.md](skills/pantrix-ui-android/SKILL.md): The skill `pantrix-ui-android`: these rules, how a screen is built, and references on how the parts of the library fit together, for an assistant to install.

            """.trimIndent()
        assertEquals(expected, llms().index())
    }

    @Test
    fun without_the_skill_the_index_tells_of_neither_its_rules_nor_its_file() {
        val index = llms(skill = false).index()
        assertFalse("keeps to these rules" in index, index)
        assertFalse("skills/" in index, index)
        assertFalse("MCP server" in index, index)
    }

    @Test
    fun without_guides_the_index_tells_of_none() {
        val index = llms(guides = false).index()
        assertFalse("## Guides" in index, index)
        assertFalse("A guide tells" in index, index)
        assertTrue("- [llms-full.txt](llms-full.txt): Every page and the rest of the API in one file." in index, index)
    }

    @Test
    fun without_tools_the_opening_goes_from_the_modules_to_the_smallest_app() {
        val index = llms(tools = false).index()
        assertFalse("For an app's tools" in index, index)
        assertTrue("- `com.pantrixui.android:testing`: Test helpers.\n\n```kotlin\n" in index, index)
    }

    @Test
    fun the_index_of_a_site_links_its_documents_by_their_addresses() {
        val index = llms(baseUrl = "https://ui.example/").index()
        assertTrue("- [Button](https://ui.example/pages/button.md): " in index, index)
        assertTrue("- [com.pantrixui.android:testing](https://ui.example/api/testing.md): " in index, index)
        assertTrue("- [llms-full.txt](https://ui.example/llms-full.txt): " in index, index)
        assertTrue("- [Guide to Testing a Screen](https://ui.example/guides/testing.md): " in index, index)
    }

    @Test
    fun the_full_file_is_every_page_and_then_the_api_no_page_documents() {
        val markdown = AiMarkdown(catalog)
        val full = llms().full()
        assertTrue(full.startsWith("# Pantrix UI Android\n\n> A library.\n"), full)
        assertTrue("keeps to these rules:\n\n1. **No Material.** Write Pantrix's components.\n" in full, full)
        assertTrue("This file holds every page of the demo app as Markdown, in the order of its menu" in full, full)
        val pages = full.indexOf(markdown.page(buttonPage))
        assertTrue(pages > 0, full)
        val lastPage = full.indexOf(markdown.page(tagsPage))
        assertTrue(lastPage > pages, full)
        // The guides come after the pages, in the order of their keys, and with their links as their texts.
        val dates = full.indexOf("# Date and Time Guide\n\nA day and a time.\n")
        val testing = full.indexOf(guides.plain(guides.guides.last()))
        assertTrue(dates > lastPage && testing > dates, full)
        assertTrue("See the date guide.\n" in full, full)
        assertTrue(full.indexOf("# com.pantrixui.android:testing: the API no page documents") > testing, full)
        // The button is written on its page, and only the test theme, which no page documents, after the pages.
        assertTrue("# com.pantrixui.android:testing: the API no page documents\n\nTest helpers.\n" in full, full)
        assertTrue("### PantrixTestTheme" in full, full)
        assertFalse("# com.pantrixui.android:components: the API no page documents" in full, full)
        assertEquals(1, Regex("""^### PantrixButton$""", RegexOption.MULTILINE).findAll(full).count())
    }

    @Test
    fun a_note_is_the_first_sentence_of_a_summary_and_a_full_stop_in_code_ends_none() {
        assertEquals("One.", AiLlms.firstSentenceOf("One. Two."))
        assertEquals("Read `a.b`, then `c. d`.", AiLlms.firstSentenceOf("Read `a.b`, then `c. d`. More."))
        assertEquals("No full stop", AiLlms.firstSentenceOf("No full stop\n\nA paragraph."))
        assertEquals("Version 1.2 is out.", AiLlms.firstSentenceOf("Version 1.2 is out. More."))
    }
}
