package com.pantrixui.android.mcp

/**
 * The server's prompts apart from how a client reaches them: each is the message a user sends an assistant, written
 * out with what the documents already say of the task, so that the assistant starts from the library's own words and
 * rules rather than from a guess.
 *
 * @param tools the tools the prompts take their answers from.
 */
internal class PantrixPrompts(private val tools: PantrixTools) {
    /** A use case, in a user's words, and the components whose words it shares, for an assistant to choose from. */
    fun findComponentForUseCase(useCase: String): String = buildString {
        appendLine("I am building an Android app on Jetpack Compose with Pantrix UI Android, and I need this: $useCase")
        appendLine()
        val found = tools.searchComponents(useCase, category = null, limit = CANDIDATES)
        if (found.text.startsWith("No component")) {
            appendLine(
                "No component of Pantrix UI Android shares a word with it, so look further with `search_components`."
            )
        } else {
            appendLine("These components of Pantrix UI Android share words with it, the closest first:")
            appendLine()
            appendLine(found.text.lines().filter { it.startsWith("- ") }.joinToString("\n"))
        }
        appendLine()
        appendLine(
            "Choose the component that fits, and say why in a sentence. Read its parameters with " +
                "`get_component_metadata` and its page with `get_component`, then show how to use it: the code, with " +
                "its imports, as the page's examples write them. Keep to Pantrix UI Android's rules:"
        )
        appendLine()
        append(tools.coreRules())
    }

    /** A screen to build, in a user's words, with the rules and the way of working that build it in the library. */
    fun implementScreen(description: String): String = buildString {
        appendLine("Build this screen with Pantrix UI Android, on Jetpack Compose: $description")
        appendLine()
        appendLine("Work in this order:")
        appendLine()
        appendLine("1. Find the component for each part of the screen with `search_components`.")
        appendLine("2. Read each one's parameters with `get_component_metadata`, its examples with `get_component`.")
        appendLine(
            "3. Read the skill's reference for what the screen holds, with `get_documentation_page`: `skill/layout` " +
                "for its layout and navigation, `skill/forms` for a form, `skill/overlays` for a dialog or a sheet, " +
                "`skill/theming` for its look. A guide says how a part is used across an app: " +
                "`guide/adaptive-usage` for a screen that fits the window."
        )
        appendLine(
            "4. Write the screen as a composable the activity draws inside `PantrixTheme`, with the imports the " +
                "examples give, and a `tagKey` on every control."
        )
        appendLine("5. Check every name and every parameter against the documents: `get_api` looks any of them up.")
        appendLine()
        appendLine("Keep to Pantrix UI Android's rules:")
        appendLine()
        append(tools.coreRules())
    }

    /**
     * A UI test of [component], with its automation tags and the helpers of `com.pantrixui.android:testing`, and
     * [behavior], what the test is to show, where it is given.
     */
    fun writeUiTest(
        component: String,
        behavior: String?
    ): String = buildString {
        val found = tools.componentNamed(component)
        val subject = found?.let { "`${it.function}`" } ?: component
        appendLine("Write a UI test of $subject with Pantrix UI Android's test helpers.")
        if (!behavior.isNullOrBlank()) {
            appendLine()
            appendLine("The test is to show this: $behavior")
        }
        appendLine()
        if (found == null) {
            appendLine(
                "No component of Pantrix UI Android is called \"$component\": find it first with `search_components`."
            )
        } else if (found.tags.isNotEmpty()) {
            val tags = found.tags.joinToString { "`${it}_<tagKey>`" }
            appendLine(
                "Its automation tags are $tags, the first its own: the screen gives the component a `tagKey`, " +
                    "and the test finds it as `onPantrixNode(\"${found.tags.first()}\", \"<tagKey>\")`, inside " +
                    "`TestScope(\"<name>\")` with `scope = \"<name>\"`."
            )
        } else {
            appendLine("Its documentation names no automation tag of its own: find it by what it says, or by its role.")
        }
        appendLine()
        appendLine(
            "Use `com.pantrixui.android:testing`: run the test on Robolectric with `runComposeUiTest`, draw the " +
                "screen in `PantrixTestTheme`, which is the same on every machine, and find nodes with " +
                "`onPantrixNode` or `hasPantrixTag`. `get_documentation_page` with `skill/testing` says how a test is " +
                "set up, `guide/testing` why a screen's test changes from machine to machine and what keeps it the " +
                "same, `get_api` gives each helper in full, and `get_component` gives the component's page."
        )
        appendLine()
        appendLine("Keep to Pantrix UI Android's rules:")
        appendLine()
        append(tools.coreRules())
    }

    private companion object {
        /** How many components a use case is given to choose from. */
        const val CANDIDATES = 5
    }
}
