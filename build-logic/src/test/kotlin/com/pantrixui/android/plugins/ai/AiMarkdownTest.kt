package com.pantrixui.android.plugins.ai

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The Markdown [AiMarkdown] writes of a page and of a module, from a catalogue written here by hand. */
class AiMarkdownTest {
    private val packageName = "com.pantrixui.android.components.elements.button"

    private val button = aiDeclaration(
        id = "$packageName.PantrixButton",
        module = "components",
        packageName = packageName,
        name = "PantrixButton",
        kind = "function",
        composable = true,
        signature = "@Composable\nfun PantrixButton(text: String, onClick: () -> Unit)",
        description = "A button that starts an action.\n\n```\nPantrixButton(text = \"Save\", onClick = {})\n```",
        parameters = listOf(
            aiParameter("text", "String", "what it says."),
            aiParameter("onClick", "() -> Unit", "called at a press.\n\nA press counts once.")
        )
    )

    private val style = aiDeclaration(
        id = "$packageName.ButtonStyle",
        module = "components",
        packageName = packageName,
        name = "ButtonStyle",
        kind = "class",
        signature = "class ButtonStyle(public val height: Dp)",
        description = "How a button is drawn.",
        parameters = listOf(aiParameter("height", "Dp", "how tall it is.")),
        members = listOf(
            aiDeclaration(name = "corner", kind = "property", type = "Dp", description = "How round its corners are."),
            aiDeclaration(
                name = "copy",
                kind = "function",
                signature = "fun copy(\n    height: Dp = this.height\n): ButtonStyle",
                description = "A copy.",
                parameters = listOf(aiParameter("height", "Dp", "its height.")),
                returns = "The copy."
            ),
            aiDeclaration(
                id = "$packageName.ButtonStyle.Size",
                name = "Size",
                kind = "enum",
                signature = "enum class Size",
                description = "A size.",
                entries = listOf(AiEntry("Small", "The small one."), AiEntry("Large", ""))
            )
        ),
        companion = listOf(
            aiDeclaration(name = "Default", kind = "property", type = "ButtonStyle", description = "The default."),
            aiDeclaration(
                name = "of",
                kind = "function",
                signature = "fun of(height: Dp): ButtonStyle",
                description = "A style of a height."
            )
        )
    )

    private val page = AiPage(
        key = "button",
        title = "Button",
        category = "elements",
        summary = "A button that starts an action.",
        features = listOf("**Variants.** It stands out or not."),
        api = listOf(button.id!!, style.id!!),
        examples = listOf(
            AiExample(
                name = "ButtonCounter",
                title = "A counter",
                description = "Counts at a press.",
                imports = listOf("$packageName.PantrixButton"),
                code = "PantrixButton(text = \"Pressed\", onClick = {})",
                appNames = listOf(AiAppName("ownColor", "The examples' own colour.")),
                windowed = false,
                folds = false
            )
        )
    )

    private val catalog = AiCatalog(
        version = "1.2.3",
        modules = listOf(AiModule("components", "com.pantrixui.android:components", "The components.", listOf(packageName))),
        categories = listOf(AiCategory("elements", "Elements", "")),
        pages = listOf(page),
        components = listOf(
            AiComponent(
                name = "Button",
                function = "PantrixButton",
                category = "elements",
                description = "The primary action trigger.",
                keywords = listOf("action", "submit"),
                module = "components",
                packageName = packageName,
                declaration = button.id!!,
                overloads = listOf(button.id!!),
                parts = emptyList(),
                page = "button",
                tags = listOf("Button"),
                snippets = listOf(AiSnippet("Saving", "PantrixButton(text = \"Save\", onClick = onSave)"))
            )
        ),
        declarations = listOf(button, style),
        icons = emptyList()
    ).also { catalog ->
        catalog.declarations.forEach { it.pages = listOf("button") }
        page.components = listOf("Button")
    }

    @Test
    fun a_page_is_its_summary_its_features_its_snippets_its_examples_and_its_api() {
        val expected =
            """
            # Button

            A button that starts an action.

            - `PantrixButton` (`$packageName`, `com.pantrixui.android:components`): The primary action trigger. Keywords: action, submit.

            ## Features

            - **Variants.** It stands out or not.

            ## Usage

            ### Saving

            ```kotlin
            PantrixButton(text = "Save", onClick = onSave)
            ```

            ## Examples

            ### A counter

            Counts at a press.

            ```kotlin
            import $packageName.PantrixButton

            PantrixButton(text = "Pressed", onClick = {})
            ```

            What the code calls of the demo app itself, which an app writes for itself:

            - `ownColor`: The examples' own colour.

            ## API

            ### PantrixButton

            `import $packageName.PantrixButton`, from `com.pantrixui.android:components`

            ```kotlin
            @Composable
            fun PantrixButton(text: String, onClick: () -> Unit)
            ```

            A button that starts an action.

            ```kotlin
            PantrixButton(text = "Save", onClick = {})
            ```

            Parameters:

            - `text: String`: what it says.
            - `onClick: () -> Unit`: called at a press.

              A press counts once.

            ### ButtonStyle

            `import $packageName.ButtonStyle`, from `com.pantrixui.android:components`

            ```kotlin
            class ButtonStyle(public val height: Dp)
            ```

            How a button is drawn.

            Parameters:

            - `height: Dp`: how tall it is.

            Members:

            - `corner: Dp`: How round its corners are.
            - `fun copy(height: Dp = this.height): ButtonStyle`: A copy.

              `height`: its height.

              Returns the copy.

            On the type:

            - `ButtonStyle.Default: ButtonStyle`: The default.
            - `ButtonStyle.of(height: Dp): ButtonStyle`: A style of a height.

            #### ButtonStyle.Size

            ```kotlin
            enum class Size
            ```

            A size.

            Entries:

            - `Small`: The small one.
            - `Large`

            """.trimIndent()
        assertEquals(expected, AiMarkdown(catalog).page(page))
    }

    @Test
    fun a_module_is_its_declarations_by_package_with_the_pages_that_document_them() {
        val markdown = AiMarkdown(catalog).module(catalog.modules.single())
        assertTrue(
            markdown.startsWith(
                "# com.pantrixui.android:components\n\nThe components.\n\n## Package $packageName\n\n### PantrixButton\n"
            ),
            markdown
        )
        assertTrue("Documented on: [Button](../pages/button.md)" in markdown, markdown)
        val served = AiMarkdown(catalog, baseUrl = "https://ui.example/").module(catalog.modules.single())
        assertTrue("Documented on: [Button](https://ui.example/pages/button.md)" in served, served)
        // The Turkish documents stand in a folder of their own, and lead to its pages.
        val turkish = AiMarkdown(catalog, baseUrl = "https://ui.example/", language = AiLanguage.Turkish)
            .module(catalog.modules.single())
        assertTrue("[Button](https://ui.example/tr/pages/button.md)" in turkish, turkish)
    }

    /**
     * A guide a documentation names by its file in the repository is a link: a guide for apps to its document, in the
     * documents' language, and a guide of the repository's own to its page in the repository. In a fence it is code.
     */
    @Test
    fun a_guide_named_by_its_file_is_a_link_to_its_document_or_to_its_page_in_the_repository() {
        val named = aiDeclaration(
            id = "$packageName.PantrixDate",
            module = "components",
            packageName = packageName,
            name = "PantrixDate",
            kind = "class",
            signature = "class PantrixDate(public val day: Int)",
            description = "A day. `docs/guide/date-time/DATE_TIME_GUIDE.md` turns it into an app's, and " +
                "docs/guide/ai/AI_GUIDE.md says what an assistant reads.\n\n" +
                "```\n// docs/guide/date-time/DATE_TIME_GUIDE.md\n```",
            parameters = listOf(aiParameter("day", "Int", "as `docs/guide/date-time/DATE_TIME_GUIDE.en.md` says."))
        )
        val dates = AiCatalog(
            version = "1.2.3",
            modules = catalog.modules,
            categories = catalog.categories,
            pages = emptyList(),
            components = emptyList(),
            declarations = listOf(named),
            icons = emptyList()
        )
        val repository = "https://git.example/blob/main/"
        val guides = mapOf("date-time" to "Date and Time Guide")
        val markdown = AiMarkdown(dates, guides = guides, repositoryUrl = repository).module(dates.modules.single())
        assertTrue("A day. [Date and Time Guide](../guides/date-time.md) turns it" in markdown, markdown)
        assertTrue("[docs/guide/ai/AI_GUIDE.md](${repository}docs/guide/ai/AI_GUIDE.md) says" in markdown, markdown)
        assertTrue("// docs/guide/date-time/DATE_TIME_GUIDE.md" in markdown, "a fence keeps its code:\n$markdown")
        assertTrue("as [Date and Time Guide](../guides/date-time.md) says." in markdown, markdown)
        val served = AiMarkdown(
            dates,
            baseUrl = "https://ui.example/",
            language = AiLanguage.Turkish,
            guides = mapOf("date-time" to "Tarih ve Saat Rehberi"),
            repositoryUrl = repository
        ).module(dates.modules.single())
        assertTrue("[Tarih ve Saat Rehberi](https://ui.example/tr/guides/date-time.md)" in served, served)
    }

    /** A page in Turkish says its own words in Turkish: its headings and what stands before a list. */
    @Test
    fun a_page_in_turkish_writes_its_own_words_in_turkish() {
        val markdown = AiMarkdown(catalog, language = AiLanguage.Turkish).page(page)
        listOf("## Özellikler", "## Kullanım", "## Örnekler", "## API", "Parametreler:", "Üyeleri:", "Değerleri:")
            .forEach { assertTrue(it in markdown, "$it in\n$markdown") }
        assertTrue("Anahtar sözcükler: action, submit." in markdown, markdown)
        assertTrue("`import $packageName.PantrixButton`, `com.pantrixui.android:components` içinden" in markdown, markdown)
        assertTrue("Döndürdüğü: the copy." in markdown, markdown)
        listOf("## Features", "Parameters:", "Keywords:").forEach { assertTrue(it !in markdown, "$it in\n$markdown") }
    }
}
