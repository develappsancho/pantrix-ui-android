package com.pantrixui.android.plugins.ai

import kotlin.test.Test
import kotlin.test.assertEquals

/** What [SnippetCheck] finds wrong in the code of an annotation's example. */
class SnippetCheckTest {
    private val check = SnippetCheck { name ->
        when (name) {
            "PantrixButton" -> listOf(listOf("text", "onClick", "modifier", "tagKey"), listOf("onClick", "content"))
            "NavigationItem" -> listOf(listOf("key", "label"))
            else -> null
        }
    }

    @Test
    fun an_argument_one_form_has_is_right() {
        val code =
            """
            PantrixButton(
                text = stringResource(Res.string.save),
                onClick = { scope.launch { form.submit { save() } } },
                tagKey = "save"
            )
            PantrixButton(onClick = onClick) { PantrixText("Save") }
            """.trimIndent()
        assertEquals(emptyList(), check.problemsIn(code))
    }

    @Test
    fun an_argument_no_form_has_is_named() {
        val code =
            """
            PantrixButton(
                label = "Save",
                onClick = onSave,
                items = listOf(NavigationItem(key = "home", title = "Home"))
            )
            """.trimIndent()
        assertEquals(
            listOf(
                "`label` is given to PantrixButton, and no form of PantrixButton has a parameter of that name",
                "`items` is given to PantrixButton, and no form of PantrixButton has a parameter of that name",
                "`title` is given to NavigationItem, and no form of NavigationItem has a parameter of that name"
            ),
            check.problemsIn(code)
        )
    }

    @Test
    fun a_call_after_a_dot_is_asked_for_by_its_type_and_its_name_or_by_its_name_alone() {
        val asked = mutableListOf<String>()
        val dotted = SnippetCheck { name ->
            asked += name
            when (name) {
                "Rules.minLength" -> listOf(listOf("length", "message"))
                ".field" -> listOf(listOf("id", "initial"))
                else -> null
            }
        }
        val code =
            """
            Rules.minLength(length = 8, text = "Too short")
            val email = form.field("email", start = "")
            Modifier
                .padding(horizontal = 8.dp)
            """.trimIndent()
        assertEquals(
            listOf(
                "`text` is given to Rules.minLength, and no form of Rules.minLength has a parameter of that name",
                "`start` is given to field, and no form of field has a parameter of that name"
            ),
            dotted.problemsIn(code)
        )
        assertEquals(listOf("Rules.minLength", ".field", "Modifier.padding"), asked)
        assertEquals(listOf(6, 65), dotted.findingsIn(code).map { it.first })
    }

    @Test
    fun a_call_of_what_is_not_the_library_s_and_what_a_string_says_are_left_alone() {
        val code =
            """
            Modifier.padding(horizontal = 8.dp)
            form.field(id = "email", initial = "")
            remember { mutableStateOf(enabled == true) }
            PantrixButton(text = "label = c, items = d", onClick = {})
            """.trimIndent()
        assertEquals(emptyList(), check.problemsIn(code))
    }
}
