package com.pantrixui.android.plugins.democatalog

import kotlin.test.Test
import kotlin.test.assertEquals

/** The library's components are counted by their `@PantrixComponent` marks, and by nothing that only names it. */
class LibraryComponentsTest {
    @Test
    fun each_mark_is_a_component_and_a_name_in_a_comment_or_a_string_is_not() {
        val button = KotlinSource(
            "Button.kt",
            """
            /** A button. Its primary overload carries `@PantrixComponent`. */
            @PantrixComponent(name = "Button", category = "elements", description = "A button.")
            @PantrixExample(title = "One", code = "@PantrixComponent(name = \"Fake\")")
            @Composable
            public fun PantrixButton() {}

            // @PantrixComponent on the overload above, and not on this one.
            @Composable
            public fun PantrixButton(text: String) {}
            """.trimIndent()
        )
        val chip = KotlinSource(
            "Chip.kt",
            """
            @PantrixComponent(name = "Chip", category = "elements", description = "A chip.")
            public fun PantrixChip() {}

            @PantrixComponents
            public fun NotAComponent() {}
            """.trimIndent()
        )
        assertEquals(2, componentCountOf(listOf(button, chip)))
        assertEquals(0, componentCountOf(emptyList()))
    }
}
