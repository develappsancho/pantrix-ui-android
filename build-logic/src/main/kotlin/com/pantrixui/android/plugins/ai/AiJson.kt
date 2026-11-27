package com.pantrixui.android.plugins.ai

import com.pantrixui.android.plugins.utils.JsonObject
import com.pantrixui.android.plugins.utils.jsonObject

/**
 * The catalogue as the JSON document `pantrix-ui-android.json`, which `pantrix-ui-android.schema.json` describes. A
 * field that would say nothing is left out, and the schema says what it is where it is missing: no parameters, not
 * composable.
 *
 * @param description what the library is, as its README says it first.
 * @param schema where the document's schema is, for the `$schema` an editor reads.
 * @param folder the folder of the documents in the catalogue's language, which a page's path starts with: none for
 *   English, `tr/` for Turkish.
 */
internal class AiJson(
    private val description: String,
    private val schema: String,
    private val folder: String = ""
) {
    fun of(catalog: AiCatalog): JsonObject = jsonObject {
        put("\$schema", schema)
        put(
            "library",
            jsonObject {
                put("name", NAME)
                put("group", GROUP)
                put("version", catalog.version)
                put("description", description)
                putObjectsIfAny("modules", catalog.modules, ::moduleOf)
            }
        )
        putObjectsIfAny("categories", catalog.categories, ::categoryOf)
        putObjectsIfAny("pages", catalog.pages, ::pageOf)
        putObjectsIfAny("components", catalog.components, ::componentOf)
        putObjectsIfAny("declarations", catalog.declarations, ::declarationOf)
        putObjectsIfAny("icons", catalog.icons, ::iconOf)
    }

    private fun moduleOf(module: AiModule): JsonObject = jsonObject {
        put("name", module.name)
        put("artifact", module.artifact)
        put("description", module.description)
        putStrings("packages", module.packages)
    }

    private fun categoryOf(category: AiCategory): JsonObject = jsonObject {
        put("key", category.key)
        put("title", category.title)
        put("summary", category.summary)
    }

    private fun pageOf(page: AiPage): JsonObject = jsonObject {
        put("key", page.key)
        put("title", page.title)
        put("category", page.category)
        put("path", "$folder$PAGES/${page.key}.md")
        put("summary", page.summary)
        putStringsIfAny("features", page.features)
        putStringsIfAny("components", page.components)
        putStringsIfAny("api", page.api)
        putObjectsIfAny("examples", page.examples, ::exampleOf)
    }

    private fun exampleOf(example: AiExample): JsonObject = jsonObject {
        put("name", example.name)
        put("title", example.title)
        putIfAny("description", example.description)
        putStrings("imports", example.imports)
        put("code", example.code)
        putObjectsIfAny("appNames", example.appNames) { name ->
            jsonObject {
                put("name", name.name)
                put("description", name.description)
            }
        }
        putIfAny("windowed", example.windowed)
        putIfAny("folds", example.folds)
    }

    private fun componentOf(component: AiComponent): JsonObject = jsonObject {
        put("name", component.name)
        put("function", component.function)
        put("category", component.category)
        put("description", component.description)
        putStrings("keywords", component.keywords)
        put("module", component.module)
        put("package", component.packageName)
        put("declaration", component.declaration)
        putStrings("overloads", component.overloads)
        putStringsIfAny("parts", component.parts)
        put("page", component.page)
        putStringsIfAny("tags", component.tags)
        putObjectsIfAny("snippets", component.snippets) { snippet ->
            jsonObject {
                put("title", snippet.title)
                put("code", snippet.code)
            }
        }
    }

    private fun declarationOf(declaration: AiDeclaration): JsonObject = jsonObject {
        putIfAny("id", declaration.id)
        put("name", declaration.name)
        put("kind", declaration.kind)
        putIfAny("module", declaration.module)
        putIfAny("package", declaration.packageName)
        putStringsIfAny("modifiers", declaration.modifiers)
        putIfAny("composable", declaration.composable)
        putIfAny("receiver", declaration.receiver)
        put("signature", declaration.signature)
        putIfAny("type", declaration.type)
        putIfAny("value", declaration.value)
        put("description", declaration.description)
        putIfAny("returns", declaration.returns)
        putIfAny("deprecated", declaration.deprecated)
        putObjectsIfAny("parameters", declaration.parameters, ::parameterOf)
        putObjectsIfAny("constructors", declaration.constructors) { constructor ->
            jsonObject {
                put("signature", constructor.signature)
                put("description", constructor.description)
                putObjectsIfAny("parameters", constructor.parameters, ::parameterOf)
            }
        }
        putObjectsIfAny("entries", declaration.entries) { entry ->
            jsonObject {
                put("name", entry.name)
                put("description", entry.description)
            }
        }
        putObjectsIfAny("members", declaration.members, ::declarationOf)
        putObjectsIfAny("companion", declaration.companion, ::declarationOf)
        putIfAny("component", declaration.component)
        putIfAny("partOf", declaration.partOf)
        putStringsIfAny("pages", declaration.pages)
        declaration.source?.let { source ->
            put(
                "source",
                jsonObject {
                    put("path", source.path)
                    put("line", source.line)
                }
            )
        }
    }

    private fun parameterOf(parameter: AiParameter): JsonObject = jsonObject {
        put("name", parameter.name)
        put("type", parameter.type)
        put("kind", parameter.kind)
        putIfAny("nullable", parameter.nullable)
        putIfAny("vararg", parameter.vararg)
        putIfAny("default", parameter.default)
        putIfAny("defaultNote", parameter.defaultNote)
        putIfAny("ref", parameter.ref)
        put("description", parameter.description)
    }

    private fun iconOf(icon: AiIcon): JsonObject = jsonObject {
        put("name", icon.name)
        put("description", icon.description)
        putIfAny("mirrored", icon.mirrored)
    }

    companion object {
        /** The document's file name. */
        const val FILE = "pantrix-ui-android.json"

        const val NAME = "Pantrix UI Android"
        const val GROUP = "com.pantrixui.android"

        /** The folder the pages' Markdown is written in, beside the document. */
        const val PAGES = "pages"
    }
}
