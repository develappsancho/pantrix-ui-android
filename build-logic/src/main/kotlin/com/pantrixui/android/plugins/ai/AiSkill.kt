package com.pantrixui.android.plugins.ai

/**
 * What the generator adds to the skill `pantrix-ui-android` beside what is written of it by hand: the references a
 * hand would let fall behind the library, written from the catalogue at every build. Today one,
 * `references/components.md`: every component under the group of its page, with its import, what it is for, the words
 * it is also known by, the names its automation tags start with and the key of its page, and the icons of
 * `PantrixIcons`.
 *
 * @param catalog what the references say.
 */
internal class AiSkill(private val catalog: AiCatalog) {
    /** The references written here, by their paths in the skill's folder. */
    fun references(): Map<String, String> = mapOf(COMPONENTS to components())

    /** `references/components.md`: every component by the group of its page, and then the icons. */
    fun components(): String = buildString {
        val pageCategory = catalog.pages.associate { it.key to it.category }
        val groups = catalog.categories.mapNotNull { category ->
            val components = catalog.components.filter { pageCategory[it.page] == category.key }
            if (components.isEmpty()) null else category to components
        }
        val names = catalog.declarations.associate { it.id to it.name }
        appendLine("# Components")
        appendLine()
        appendLine(
            "Every component of Pantrix UI Android ${catalog.version}, under the group of its page: its composable, " +
                "the package it is imported from, what it is for, the words it is also known by, the names its " +
                "automation tags start with, and the key of its page. A component is imported by its package and its " +
                "name: `import com.pantrixui.android.components.elements.button.PantrixButton`. This file is written " +
                "from the library's sources at every build."
        )
        appendLine()
        appendLine("Contents: " + (groups.map { it.first.title } + ICONS).joinToString(" · "))
        groups.forEach { (category, components) ->
            appendLine()
            appendLine("## ${category.title}")
            appendLine()
            components.forEach { component -> appendLine(lineOf(component, names)) }
        }
        if (catalog.icons.isNotEmpty()) {
            appendLine()
            appendLine("## $ICONS")
            appendLine()
            appendLine(
                "`PantrixIcons`, in `com.pantrixui.android.foundation.icons`, has ${catalog.icons.size} icons, each " +
                    "drawn in one colour: `PantrixIcon(imageVector = PantrixIcons.Star, contentDescription = null)`. " +
                    "One marked \"mirrored\" is drawn the other way round in a language read from right to left. An " +
                    "icon the set does not have comes from the app's own drawables: " +
                    "`ImageVector.vectorResource(R.drawable.…)`."
            )
            appendLine()
            catalog.icons.forEach { icon ->
                val mirrored = if (icon.mirrored) " Mirrored." else ""
                appendLine("- `${icon.name}`: ${icon.description}$mirrored")
            }
        }
    }

    private fun lineOf(
        component: AiComponent,
        names: Map<String?, String>
    ): String = buildString {
        append("- **`${component.function}`**, `${component.packageName}`: ${component.description}")
        if (component.keywords.isNotEmpty()) append(" Also known as: ${component.keywords.joinToString(", ")}.")
        val parts = component.parts.mapNotNull { names[it] }
        if (parts.isNotEmpty()) append(" Parts: ${parts.joinToString(", ") { "`$it`" }}.")
        val tags = component.tags.joinToString(", ") { "`${it}_<tagKey>`" }
        append(if (tags.isEmpty()) " No tag of its own." else " Tags: $tags.")
        append(" Page: `${component.page}`.")
    }

    companion object {
        /** The skill the references are written into, the one of the library. */
        const val NAME = "pantrix-ui-android"

        /** The file that is a skill, in its folder. */
        const val FILE = "SKILL.md"

        /** The reference of the components, in the skill's folder. */
        const val COMPONENTS = "references/components.md"

        private const val ICONS = "Icons"

        /** The heading of the section of a skill's `SKILL.md` that holds the library's rules. */
        private const val CORE_RULES = "## Core rules"

        /**
         * The section "Core rules" of [skill], a `SKILL.md`, without its heading: the library's rules, written once,
         * which the index and the MCP server tell as the skill does. Null for a skill that has no such section.
         */
        fun coreRulesOf(skill: String): String? {
            val lines = skill.lines()
            val heading = lines.indexOfFirst { it.trim() == CORE_RULES }
            if (heading < 0) return null
            val section = lines.drop(heading + 1).takeWhile { !it.startsWith("## ") }
            return section.joinToString("\n").trim().ifEmpty { null }
        }
    }
}
