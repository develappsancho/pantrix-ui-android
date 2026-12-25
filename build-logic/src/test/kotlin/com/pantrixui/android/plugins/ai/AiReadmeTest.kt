package com.pantrixui.android.plugins.ai

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AiReadmeTest {
    @Test
    fun what_the_library_is_comes_after_the_title_the_other_language_and_the_badges() {
        val readme = listOf(
            "# Pantrix UI Android",
            "",
            "Türkçesi: [README.tr.md](./README.tr.md)",
            "",
            "[![Version](https://img.shields.io/version)](https://example.org/releases/latest)",
            "![Kotlin 2.5+](https://img.shields.io/kotlin)",
            "",
            "A design system on Google's Compose,",
            "with no Material dependency.",
            "",
            "Which library to take depends on the project."
        ).joinToString("\n")
        val expected = "A design system on Google's Compose, with no Material dependency."
        assertEquals(expected, AiReadme.firstParagraphOf(readme))
        assertEquals(expected, AiReadme.firstParagraphOf(readme.lines().filterNot { "shields" in it }.joinToString("\n")))
    }

    @Test
    fun the_smallest_app_is_the_first_block_of_kotlin() {
        val readme = listOf("Text", "```bash", "ls", "```", "```kotlin", "PantrixTheme { }", "```", "```kotlin", "b", "```")
        assertEquals("PantrixTheme { }", AiReadme.firstKotlinOf(readme.joinToString("\n")))
        assertNull(AiReadme.firstKotlinOf("# A title\n\nNo code."))
    }
}
