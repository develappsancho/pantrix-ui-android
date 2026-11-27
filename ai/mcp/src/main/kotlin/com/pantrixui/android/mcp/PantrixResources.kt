package com.pantrixui.android.mcp

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * One of the server's resources: what a client reads all at once, where a tool answers one question.
 *
 * @property uri its address, `pantrix://components`.
 * @property name what a client lists it as.
 * @property description what it holds.
 * @property mimeType what its text is.
 */
internal class PantrixResource(
    val uri: String,
    val name: String,
    val description: String,
    val mimeType: String
)

/**
 * The server's resources apart from how a client reaches them: the lists of the documents as JSON, a line of data for
 * each component, declaration, example, page, reference of the skill and icon, and the documents a client reads whole,
 * the skill among them.
 *
 * @param docs the documents the resources come from.
 */
internal class PantrixResources(private val docs: PantrixDocuments) {
    val all: List<PantrixResource> = listOf(
        PantrixResource(
            uri = "pantrix://components",
            name = "Components",
            description = "Every component of Pantrix UI Android: its name, composable, import, description, " +
                "keywords, page and automation tags.",
            mimeType = JSON_TYPE
        ),
        PantrixResource(
            uri = "pantrix://api",
            name = "API",
            description = "Every public declaration of the library: its id, kind, module, package, the first " +
                "paragraph of its description and the pages that document it.",
            mimeType = JSON_TYPE
        ),
        PantrixResource(
            uri = "pantrix://examples",
            name = "Examples",
            description = "Every example of the demo app, by its page: its name and its title.",
            mimeType = JSON_TYPE
        ),
        PantrixResource(
            uri = "pantrix://documentation",
            name = "Documentation",
            description = "Every page of the documents, every guide (its group is \"guide\") and every reference " +
                "of the skill pantrix-ui-android (its group is \"skill\"): its key, title, group, path and the first " +
                "paragraph of its summary.",
            mimeType = JSON_TYPE
        ),
        PantrixResource(
            uri = "pantrix://icons",
            name = "Icons",
            description = "Every icon of PantrixIcons: its name, what it shows, and whether it is mirrored in a " +
                "language read from right to left.",
            mimeType = JSON_TYPE
        ),
        PantrixResource(
            uri = "pantrix://llms.txt",
            name = "llms.txt",
            description = "The index of the documents, in the format of llmstxt.org.",
            mimeType = MARKDOWN_TYPE
        ),
        PantrixResource(
            uri = "pantrix://llms-full.txt",
            name = "llms-full.txt",
            description = "Every page and the rest of the API in one file: some one million tokens.",
            mimeType = MARKDOWN_TYPE
        ),
        PantrixResource(
            uri = "pantrix://schema",
            name = "pantrix-ui-android.json",
            description = "The library as data: its modules, pages with their examples, components, and every public " +
                "declaration with its parameters, which the JSON Schema pantrix-ui-android.schema.json describes.",
            mimeType = JSON_TYPE
        ),
        PantrixResource(
            uri = "pantrix://skill",
            name = "The skill pantrix-ui-android",
            description = "The skill pantrix-ui-android whole: its SKILL.md, with the rules, Pantrix's counterparts " +
                "of Material's names and the steps of building a screen, and then each of its references.",
            mimeType = MARKDOWN_TYPE
        )
    )

    /** The text of the resource at [uri], or null for an address the server has no resource at. */
    fun read(uri: String): String? = when (uri) {
        "pantrix://components" -> json(
            docs.data.components.map { component ->
                buildJsonObject {
                    put("name", component.name)
                    put("function", component.function)
                    put("import", "${component.packageName}.${component.function}")
                    put("description", component.description)
                    put("keywords", strings(component.keywords))
                    put("page", component.page)
                    put("tags", strings(component.tags))
                }
            }
        )

        "pantrix://api" -> json(
            docs.data.declarations.map { declaration ->
                buildJsonObject {
                    put("id", declaration.id)
                    put("title", declaration.title)
                    put("kind", declaration.kind)
                    put("module", declaration.module)
                    put("package", declaration.packageName)
                    put("description", firstParagraphOf(declaration.description))
                    put("pages", strings(declaration.pages))
                }
            }
        )

        "pantrix://examples" -> json(
            docs.data.pages.flatMap { page ->
                page.examples.map { example ->
                    buildJsonObject {
                        put("page", page.key)
                        put("name", example.name)
                        put("title", example.title)
                    }
                }
            }
        )

        "pantrix://documentation" -> json(
            docs.data.pages.map { page ->
                buildJsonObject {
                    put("key", page.key)
                    put("title", page.title)
                    put("category", page.category)
                    put("path", page.path)
                    put("summary", firstParagraphOf(page.summary))
                }
            } + docs.guides.map { guide ->
                buildJsonObject {
                    put("key", guide.key)
                    put("title", guide.title)
                    put("category", GUIDE)
                    put("path", guide.path)
                    put("summary", guide.summary)
                }
            } + docs.references.map { reference ->
                buildJsonObject {
                    put("key", reference.key)
                    put("title", reference.title)
                    put("category", SKILL)
                    put("path", reference.path)
                    put("summary", reference.summary)
                }
            }
        )

        "pantrix://icons" -> json(
            docs.data.icons.map { icon ->
                buildJsonObject {
                    put("name", icon.name)
                    put("description", icon.description)
                    put("mirrored", icon.mirrored)
                }
            }
        )

        "pantrix://llms.txt" -> docs.text(PantrixDocuments.INDEX)

        "pantrix://llms-full.txt" -> docs.text(PantrixDocuments.FULL)

        "pantrix://schema" -> docs.text(PantrixDocuments.DATA)

        "pantrix://skill" -> (listOf(PantrixDocuments.SKILL) + docs.references.map { it.path })
            .joinToString("\n\n") { docs.text(it).trimEnd() } + "\n"

        else -> null
    }

    private fun json(items: List<JsonElement>): String = Json.encodeToString(JsonElement.serializer(), JsonArray(items))

    private fun strings(values: List<String>): JsonArray = JsonArray(values.map(::JsonPrimitive))

    companion object {
        const val JSON_TYPE = "application/json"
        const val MARKDOWN_TYPE = "text/markdown"

        /** The group a guide stands in among the documentation. */
        private const val GUIDE = "guide"

        /** The group a reference of the skill stands in among the documentation. */
        private const val SKILL = "skill"
    }
}
