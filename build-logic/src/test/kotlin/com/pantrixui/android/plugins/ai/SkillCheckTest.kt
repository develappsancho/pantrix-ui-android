package com.pantrixui.android.plugins.ai

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** What [SkillCheck] finds wrong in a skill, against a library of a few declarations written here by hand. */
class SkillCheckTest {
    private val button = aiDeclaration(
        id = "com.pantrixui.android.components.button.PantrixButton",
        name = "PantrixButton",
        kind = "function",
        description = "A button.",
        parameters = listOf(
            aiParameter("text", "String", "Its label."),
            aiParameter("onClick", "() -> Unit", "What a press does."),
            aiParameter("variant", "ButtonVariant", "How prominent it is."),
            aiParameter("tagKey", "String?", "Its key.")
        ),
        module = "components",
        packageName = "com.pantrixui.android.components.button"
    )

    private val variant = aiDeclaration(
        id = "com.pantrixui.android.components.button.ButtonVariant",
        name = "ButtonVariant",
        kind = "enum",
        signature = "enum class ButtonVariant",
        description = "How prominent a button is.",
        entries = listOf(AiEntry("Solid", "The main one."), AiEntry("Outline", "A second one.")),
        module = "components",
        packageName = "com.pantrixui.android.components.button"
    )

    private val style = aiDeclaration(
        id = "com.pantrixui.android.components.button.ButtonStyle",
        name = "ButtonStyle",
        kind = "class",
        signature = "class ButtonStyle(\n    val shape: Shape,\n    val onPress: () -> Unit\n) : PantrixStyle<ButtonStyle>",
        description = "A button's style.",
        parameters = listOf(aiParameter("shape", "Shape", "Its corners."), aiParameter("onPress", "() -> Unit", "A call.")),
        module = "components",
        packageName = "com.pantrixui.android.components.button"
    )

    private val theme = aiDeclaration(
        id = "com.pantrixui.android.foundation.theme.PantrixTheme",
        name = "PantrixTheme",
        kind = "object",
        signature = "data object PantrixTheme",
        description = "The theme's values.",
        members = listOf(
            aiDeclaration(name = "colors", kind = "property", type = "PantrixColors", description = "The colours.")
        ),
        module = "foundation",
        packageName = "com.pantrixui.android.foundation.theme"
    )

    private val colors = aiDeclaration(
        id = "com.pantrixui.android.foundation.color.PantrixColors",
        name = "PantrixColors",
        kind = "class",
        signature = "data class PantrixColors(\n    val primary: PantrixColor\n)",
        description = "The colour roles.",
        parameters = listOf(aiParameter("primary", "PantrixColor", "The brand's role.")),
        module = "foundation",
        packageName = "com.pantrixui.android.foundation.color",
        modifiers = listOf("data")
    )

    private val light = aiDeclaration(
        id = "com.pantrixui.android.foundation.color.PantrixColors.Companion.Light",
        name = "Light",
        kind = "property",
        type = "PantrixColors",
        description = "The light set.",
        module = "foundation",
        packageName = "com.pantrixui.android.foundation.color",
        receiver = "PantrixColors.Companion"
    )

    private val rules = aiDeclaration(
        id = "com.pantrixui.android.components.form.Rules",
        name = "Rules",
        kind = "object",
        signature = "object Rules",
        description = "The common rules.",
        members = listOf(
            aiDeclaration(
                name = "minLength",
                kind = "function",
                description = "At least so long.",
                parameters = listOf(aiParameter("length", "Int", "How long."), aiParameter("message", "String", "What."))
            )
        ),
        module = "components",
        packageName = "com.pantrixui.android.components.form"
    )

    private val field = aiDeclaration(
        id = "com.pantrixui.android.components.form.FormState.field",
        name = "field",
        kind = "function",
        description = "A field of the form.",
        parameters = listOf(aiParameter("id", "String", "Its name."), aiParameter("initial", "T", "Its value.")),
        module = "components",
        packageName = "com.pantrixui.android.components.form",
        receiver = "FormState"
    )

    private val check = SkillCheck(
        catalog = AiCatalog(
            version = "1.2.3",
            modules = emptyList(),
            categories = emptyList(),
            pages = emptyList(),
            components = emptyList(),
            declarations = listOf(button, variant, style, theme, colors, light, rules, field),
            icons = emptyList()
        ),
        artifacts = setOf("com.pantrixui.android:components", "com.pantrixui.android:testing")
    )

    private val skill =
        """
        ---
        name: pantrix-ui
        description: Builds screens with Pantrix UI. Use when writing code that uses com.pantrixui.android.
        ---

        # Pantrix UI Android

        Read [the theme](references/theme.md). A button is `PantrixButton`, the main one `ButtonVariant.Solid`.
        """.trimIndent()

    private val reference =
        """
        # The theme

        `PantrixTheme.colors.primary` is the brand's colour; `PantrixColors.Light` the light set. Depend on
        `com.pantrixui.android:components:1.2.3`, from `com.pantrixui.android.components.button`.

        ```kotlin
        import com.pantrixui.android.components.button.PantrixButton
        import com.pantrixui.android.foundation.theme.PantrixTheme

        @Composable
        fun Save(onSave: () -> Unit) {
            PantrixTheme {
                PantrixButton(text = "Save", onClick = onSave, tagKey = "save")
            }
        }
        ```
        """.trimIndent()

    private fun problemsOf(vararg files: Pair<String, String>): List<String> =
        check.problemsOf("pantrix-ui", mapOf("SKILL.md" to skill, "references/theme.md" to reference) + files)

    private fun problemsInKotlin(code: String): List<String> = check.problemsInKotlin(code.trimIndent()).map { (line, problem) ->
        "$line: $problem"
    }

    @Test
    fun a_skill_that_names_the_library_as_it_is_has_no_problems() {
        assertEquals(emptyList(), problemsOf())
    }

    @Test
    fun the_front_matter_names_the_skill_by_its_folder_and_says_what_it_does_briefly() {
        val renamed = skill.replace("name: pantrix-ui", "name: Pantrix")
        val long = skill.replace("Builds screens", "x".repeat(1100))
        assertEquals(
            listOf(
                "pantrix-ui/SKILL.md:2: the skill's name is its folder's, `pantrix-ui`, in at most 64 small letters, " +
                    "digits and hyphens; it says `Pantrix`"
            ),
            problemsOf("SKILL.md" to renamed)
        )
        assertTrue(problemsOf("SKILL.md" to long).single().startsWith("pantrix-ui/SKILL.md:3: the description says"))
        assertTrue(problemsOf("SKILL.md" to skill.removePrefix("---")).single().contains("opens with its front matter"))
        val longSkill = skill + "\n" + "A line.\n".repeat(500)
        assertTrue(problemsOf("SKILL.md" to longSkill).single().contains("is to stay under 500"))
    }

    @Test
    fun every_reference_is_linked_from_the_skill_and_every_link_leads_to_a_file_of_it() {
        assertEquals(
            listOf(
                "pantrix-ui/references/forms.md: no link of SKILL.md leads to it; a reference is read from there",
                "pantrix-ui/references/forms.md:3: `missing.md` is no file of the skill"
            ),
            problemsOf("references/forms.md" to "# Forms\n\nSee [what is not there](missing.md) and [the web](https://x.y).")
        )
    }

    @Test
    fun a_long_reference_lists_its_sections_at_its_top() {
        val sections = "## One\n\nText.\n\n## Two\n\n" + "Text.\n".repeat(100)
        val none = "# Long\n\nWhat it is.\n\n$sections"
        val wrong = "# Long\n\nWhat it is.\n\nContents: One · Three\n\n$sections"
        val right = "# Long\n\nWhat it is.\n\nContents: One\n· Two\n\n$sections"
        val back = "\n\nBack to [the skill](../SKILL.md)."
        val files = { text: String -> problemsOf("references/theme.md" to text + back) }
        val count = (none + back).trimEnd().lines().size
        assertEquals(
            listOf(
                "pantrix-ui/references/theme.md:1: a reference of $count lines lists its sections before the first: " +
                    "`Contents: One · Two`"
            ),
            files(none)
        )
        assertEquals(
            listOf("pantrix-ui/references/theme.md:5: the contents list One · Three, and the sections are One · Two"),
            files(wrong)
        )
        assertEquals(emptyList(), files(right))
    }

    @Test
    fun a_name_between_backticks_is_one_the_library_has() {
        val prose = "# Names\n\n`PantrixSlider`, `ButtonVariant.Primary`, `PantrixTheme.colours`, " +
            "`PantrixTheme.colors.primary.tone`, `com.pantrixui.android.components.button.PantrixBadge` and " +
            "`ButtonStyle.override(all = …)`, which a supertype may give."
        assertEquals(
            listOf(
                "pantrix-ui/references/theme.md:3: `PantrixSlider` is no name the library declares",
                "pantrix-ui/references/theme.md:3: `ButtonVariant` has no `Primary`",
                "pantrix-ui/references/theme.md:3: `PantrixTheme` has no `colours`",
                "pantrix-ui/references/theme.md:3: `PantrixBadge` is no name the library declares",
                "pantrix-ui/references/theme.md:3: `com.pantrixui.android.components.button.PantrixBadge` is no declaration " +
                    "of the library"
            ),
            problemsOf("references/theme.md" to prose)
        )
    }

    @Test
    fun a_chain_is_followed_through_the_types_of_its_members() {
        assertEquals(
            listOf("1: `PantrixTheme.colors` has no `primry`"),
            problemsInKotlin(
                """
                val brand = PantrixTheme.colors.primry
                """
            ).filter { "primry" in it }
        )
        // A data class's copy and a member Kotlin gives every type are no one's documents' to list.
        assertEquals(emptyList(), problemsInKotlin("val c = PantrixColors.Light.copy(primary = x)").filter { "has no" in it })
    }

    @Test
    fun a_block_of_kotlin_imports_what_it_uses_of_the_library_and_nothing_it_does_not_have() {
        val problems = problemsInKotlin(
            """
            import com.pantrixui.android.components.button.PantrixLabel
            import com.pantrixui.android.foundation.theme.PantrixTheme

            @Composable
            fun Form(form: FormState) {
                val email = form.field("email", initial = "")
                PantrixTheme { PantrixButton(text = "Save", onClick = {}, variant = ButtonVariant.Solid) }
                val light = PantrixColors.Light
            }
            """
        )
        assertEquals(
            listOf(
                "1: `com.pantrixui.android.components.button.PantrixLabel` is no declaration of the library",
                "1: `PantrixLabel` is no name the library declares",
                "6: `field` is the library's, and the code does not import it: `import com.pantrixui.android.components.form.field`",
                "7: `PantrixButton` is the library's, and the code does not import it: " +
                    "`import com.pantrixui.android.components.button.PantrixButton`",
                "7: `ButtonVariant` is the library's, and the code does not import it: " +
                    "`import com.pantrixui.android.components.button.ButtonVariant`",
                "8: `PantrixColors` is the library's, and the code does not import it: " +
                    "`import com.pantrixui.android.foundation.color.PantrixColors`",
                "8: `Light` is the library's, and the code does not import it: `import com.pantrixui.android.foundation.color.Light`"
            ),
            problems
        )
    }

    /** An import of the Compose Multiplatform library's packages is none of this library's, even of a name it has. */
    @Test
    fun an_import_of_the_compose_multiplatform_library_is_none_of_this_library_s() {
        val problems = problemsInKotlin(
            """
            import com.pantrixui.foundation.theme.PantrixTheme

            @Composable
            fun Screen() {
                PantrixTheme { }
            }
            """
        )
        assertEquals(
            listOf(
                "1: `com.pantrixui.foundation.theme.PantrixTheme` is the Compose Multiplatform library's; this " +
                    "library's packages start with `com.pantrixui.android.`"
            ),
            problems
        )
    }

    @Test
    fun what_the_code_declares_itself_needs_no_import() {
        val problems = problemsInKotlin(
            """
            fun Rules() = Unit
            class ButtonVariant
            fun show(field: Int): ButtonVariant? = Rules().let { null }
            """
        )
        assertEquals(emptyList(), problems)
    }

    @Test
    fun an_argument_is_one_a_form_of_what_it_is_given_to_has() {
        val problems = problemsInKotlin(
            """
            import com.pantrixui.android.components.button.PantrixButton
            import com.pantrixui.android.components.form.Rules
            import com.pantrixui.android.components.form.field

            fun x() {
                PantrixButton(label = "Save", onClick = {})
                Rules.minLength(length = 8, text = "Too short")
                form.field("email", start = "")
            }
            """
        )
        assertEquals(
            listOf(
                "6: `label` is given to PantrixButton, and no form of PantrixButton has a parameter of that name",
                "7: `text` is given to Rules.minLength, and no form of Rules.minLength has a parameter of that name",
                "8: `start` is given to field, and no form of field has a parameter of that name"
            ),
            problems
        )
    }

    @Test
    fun a_coordinate_names_what_is_published_in_the_library_s_version() {
        val build =
            """
            dependencies {
                implementation("com.pantrixui.android:components:1.2.3")
                implementation("com.pantrixui.android:components:0.9.0")
                implementation("com.pantrixui.android:core:1.2.3")
            }
            """
        assertEquals(
            listOf(
                "3: `com.pantrixui.android:components:0.9.0` is not the version the library is published in, 1.2.3",
                "4: `com.pantrixui.android:core` is not published; what is: com.pantrixui.android:components, com.pantrixui.android:testing"
            ),
            problemsInKotlin(build)
        )
        val prose = "# Testing\n\nAdd `com.pantrixui.android:testing` to `commonTest`.\n\n" +
            "```toml\npantrix = \"com.pantrixui.android:mcp\"\n```"
        assertEquals(
            listOf(
                "pantrix-ui/references/theme.md:6: `com.pantrixui.android:mcp` is not published; what is: " +
                    "com.pantrixui.android:components, com.pantrixui.android:testing"
            ),
            problemsOf("references/theme.md" to prose)
        )
    }
}
