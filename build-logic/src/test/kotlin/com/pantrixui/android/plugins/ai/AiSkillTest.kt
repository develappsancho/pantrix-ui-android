package com.pantrixui.android.plugins.ai

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** The references [AiSkill] writes into the skill, from a catalogue written here by hand. */
class AiSkillTest {
    private val menuItem = aiDeclaration(
        id = "com.pantrixui.android.components.menu.PantrixMenuItem",
        name = "PantrixMenuItem",
        kind = "function",
        description = "A row of a menu.",
        module = "components",
        packageName = "com.pantrixui.android.components.menu"
    )

    private fun page(
        key: String,
        category: String
    ) = AiPage(key, key, category, "", emptyList(), emptyList(), emptyList())

    private fun component(
        name: String,
        packageName: String,
        page: String,
        tags: List<String>,
        keywords: List<String> = emptyList(),
        parts: List<String> = emptyList()
    ) = AiComponent(
        name = name,
        function = "Pantrix$name",
        category = "elements",
        description = "The $name.",
        keywords = keywords,
        module = "components",
        packageName = packageName,
        declaration = "$packageName.Pantrix$name",
        overloads = emptyList(),
        parts = parts,
        page = page,
        tags = tags,
        snippets = emptyList()
    )

    private val catalog = AiCatalog(
        version = "1.2.3",
        modules = emptyList(),
        categories = listOf(
            AiCategory("elements", "Elements", ""),
            AiCategory("form", "Form", ""),
            AiCategory("overlays", "Overlays", "")
        ),
        pages = listOf(page("button", "elements"), page("menu", "overlays"), page("divider", "elements")),
        components = listOf(
            component("Button", "com.pantrixui.android.components.button", "button", listOf("Button"), listOf("action", "cta")),
            component("Divider", "com.pantrixui.android.components.divider", "divider", emptyList()),
            component("Menu", "com.pantrixui.android.components.menu", "menu", listOf("Menu"), parts = listOf(menuItem.id!!))
        ),
        declarations = listOf(menuItem),
        icons = listOf(AiIcon("Check", "A tick.", mirrored = false), AiIcon("ArrowBack", "Back.", mirrored = true))
    )

    @Test
    fun the_components_are_listed_under_the_groups_of_their_pages_with_the_icons_after_them() {
        val expected =
            """
            # Components

            Every component of Pantrix UI Android 1.2.3, under the group of its page: its composable, the package it is imported from, what it is for, the words it is also known by, the names its automation tags start with, and the key of its page. A component is imported by its package and its name: `import com.pantrixui.android.components.elements.button.PantrixButton`. This file is written from the library's sources at every build.

            Contents: Elements · Overlays · Icons

            ## Elements

            - **`PantrixButton`**, `com.pantrixui.android.components.button`: The Button. Also known as: action, cta. Tags: `Button_<tagKey>`. Page: `button`.
            - **`PantrixDivider`**, `com.pantrixui.android.components.divider`: The Divider. No tag of its own. Page: `divider`.

            ## Overlays

            - **`PantrixMenu`**, `com.pantrixui.android.components.menu`: The Menu. Parts: `PantrixMenuItem`. Tags: `Menu_<tagKey>`. Page: `menu`.

            ## Icons

            `PantrixIcons`, in `com.pantrixui.android.foundation.icons`, has 2 icons, each drawn in one colour: `PantrixIcon(imageVector = PantrixIcons.Star, contentDescription = null)`. One marked "mirrored" is drawn the other way round in a language read from right to left. An icon the set does not have comes from the app's own drawables: `ImageVector.vectorResource(R.drawable.…)`.

            - `Check`: A tick.
            - `ArrowBack`: Back. Mirrored.

            """.trimIndent()
        assertEquals(expected, AiSkill(catalog).components())
        assertEquals(setOf(AiSkill.COMPONENTS), AiSkill(catalog).references().keys)
    }

    @Test
    fun the_core_rules_are_the_section_of_their_heading_alone() {
        val skill = "# Skill\n\nIntro.\n\n## Core rules\n\n1. **One.** A rule.\n2. **Two.** Another.\n\n## Next\n\nMore."
        assertEquals("1. **One.** A rule.\n2. **Two.** Another.", AiSkill.coreRulesOf(skill))
        assertEquals("1. Last.", AiSkill.coreRulesOf("## Core rules\n1. Last.\n"))
        assertNull(AiSkill.coreRulesOf("# Skill\n\n## Rules\n\n1. Elsewhere."))
    }
}
